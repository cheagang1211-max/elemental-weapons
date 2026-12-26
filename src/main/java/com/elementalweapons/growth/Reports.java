package com.elementalweapons.growth;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.item.PlayerClass;

/**
 * 문제 제기: 메뉴에서 적은 글을 서버 폴더의 reports/ 에 남김 (밖으로 보내지 않음).
 * reports.json 은 게임이 읽는 것, 문제 제기.txt 는 사람이 읽는 것. 관리자는 게임 안에서도 목록을 보고 처리 상태를 바꿀 수 있음.
 */
public final class Reports {
	private Reports() {}

	public static final String[] KIND = {"버그", "전투·균형", "맵·건물", "하고 싶은 말", "다른 사람"};
	public static final String[] STATUS = {"접수됨", "확인 중", "해결됨"};
	public static final int MAX_TEXT = 400;
	/** 다시 보내기까지 (틱) · 한 사람이 처리 전으로 둘 수 있는 개수 · 화면에 보내는 개수 · 보관 개수 */
	private static final int COOL = 600, OPEN_LIMIT = 10, SHOW = 40, KEEP = 1000;

	/** 저장 형식 */
	static final class Entry { int id, kind, status; String time = "", name = "", uuid = "", text = "", where = ""; }
	private static List<Entry> list;
	private static final Map<UUID, Long> LAST = new HashMap<>();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	// ---------------- 주고받기
	public record Send(int kind, String text) implements CustomPacketPayload {
		public static final Type<Send> TYPE = new Type<>(ElementalWeaponsMod.id("report_send"));
		public static final StreamCodec<ByteBuf, Send> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Send::kind, ByteBufCodecs.stringUtf8(MAX_TEXT), Send::text, Send::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}
	public record Ask() implements CustomPacketPayload {
		public static final Ask INSTANCE = new Ask();
		public static final Type<Ask> TYPE = new Type<>(ElementalWeaponsMod.id("report_ask"));
		public static final StreamCodec<ByteBuf, Ask> CODEC = StreamCodec.unit(INSTANCE);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}
	public record Mark(int id, int status) implements CustomPacketPayload {
		public static final Type<Mark> TYPE = new Type<>(ElementalWeaponsMod.id("report_mark"));
		public static final StreamCodec<ByteBuf, Mark> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Mark::id, ByteBufCodecs.VAR_INT, Mark::status, Mark::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}
	public record Row(int id, int kind, int status, String time, String name, String text, String where) {
		static final StreamCodec<ByteBuf, Row> CODEC = StreamCodec.of((b, r) -> {
			ByteBufCodecs.VAR_INT.encode(b, r.id); ByteBufCodecs.VAR_INT.encode(b, r.kind); ByteBufCodecs.VAR_INT.encode(b, r.status);
			for (String s : new String[]{r.time, r.name, r.text, r.where}) ByteBufCodecs.STRING_UTF8.encode(b, s);
		}, b -> new Row(ByteBufCodecs.VAR_INT.decode(b), ByteBufCodecs.VAR_INT.decode(b), ByteBufCodecs.VAR_INT.decode(b),
				ByteBufCodecs.STRING_UTF8.decode(b), ByteBufCodecs.STRING_UTF8.decode(b), ByteBufCodecs.STRING_UTF8.decode(b), ByteBufCodecs.STRING_UTF8.decode(b)));
	}
	public record Listing(boolean admin, List<Row> rows) implements CustomPacketPayload {
		public static final Type<Listing> TYPE = new Type<>(ElementalWeaponsMod.id("report_list"));
		public static final StreamCodec<ByteBuf, Listing> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Listing::admin, Row.CODEC.apply(ByteBufCodecs.list(SHOW)), Listing::rows, Listing::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(Send.TYPE, Send.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Ask.TYPE, Ask.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Mark.TYPE, Mark.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Listing.TYPE, Listing.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Send.TYPE, (m, ctx) -> send(ctx.player(), m.kind(), m.text()));
		ServerPlayNetworking.registerGlobalReceiver(Ask.TYPE, (m, ctx) -> show(ctx.player()));
		ServerPlayNetworking.registerGlobalReceiver(Mark.TYPE, (m, ctx) -> mark(ctx.player(), m.id(), m.status()));
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> { list = null; LAST.clear(); });
		ServerPlayConnectionEvents.JOIN.register((h, sender, server) -> server.execute(() -> {
			if (!admin(h.getPlayer())) return;
			long n = all().stream().filter(e -> e.status == 0).count();
			if (n > 0) h.getPlayer().sendSystemMessage(Component.literal("✉ 새로 접수된 문제가 " + n + "건 있습니다. (ESC → 문제 제기 → 접수함)").withStyle(ChatFormatting.AQUA));
		}));
	}

	public static boolean admin(ServerPlayer p) { return p.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) || p.level().getServer().isSingleplayerOwner(p.nameAndId()); }

	/** 색 코드·보이지 않는 글자를 빼고 길이를 맞춤 */
	static String clean(String s) {
		StringBuilder b = new StringBuilder();
		s.codePoints().filter(c -> c == '\n' || c != '§' && !Character.isISOControl(c)).forEach(b::appendCodePoint);
		String t = b.toString().replaceAll("\n{3,}", "\n\n").strip();
		return t.length() > MAX_TEXT ? t.substring(0, MAX_TEXT) : t;
	}

	/** 접수. 받아들였으면 true */
	public static boolean send(ServerPlayer p, int kind, String raw) {
		String text = clean(raw);
		if (kind < 0 || kind >= KIND.length || text.length() < 5) { say(p, "내용을 다섯 글자 이상 적어 주세요.", ChatFormatting.GRAY); return false; }
		long now = p.level().getGameTime(), last = LAST.getOrDefault(p.getUUID(), Long.MIN_VALUE / 2);
		if (now - last < COOL) { say(p, "방금 보내셨어요. " + (COOL - (now - last) + 19) / 20 + "초 뒤에 다시 보낼 수 있습니다.", ChatFormatting.GRAY); return false; }
		String me = p.getUUID().toString();
		if (all().stream().filter(e -> e.uuid.equals(me) && e.status < 2).count() >= OPEN_LIMIT) { say(p, "아직 처리 중인 글이 " + OPEN_LIMIT + "개 있어요. 처리된 뒤에 보내 주세요.", ChatFormatting.GRAY); return false; }
		Entry e = new Entry();
		e.id = all().stream().mapToInt(x -> x.id).max().orElse(0) + 1;
		e.kind = kind; e.text = text; e.name = p.getGameProfile().name(); e.uuid = me;
		e.time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
		Growth g = ModGrowth.get(p);
		String ver = FabricLoader.getInstance().getModContainer(ElementalWeaponsMod.MOD_ID).map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("?");
		e.where = p.getBlockX() + ", " + p.getBlockY() + ", " + p.getBlockZ() + " · Lv " + g.level() + " " + PlayerClass.of(g.cls()).koName + " · " + ver;
		all().add(e);
		while (all().size() > KEEP) all().removeFirst();
		if (!save()) { all().remove(e); say(p, "저장하지 못했습니다. 잠시 뒤에 다시 보내 주세요.", ChatFormatting.RED); return false; }
		LAST.put(p.getUUID(), now);
		say(p, "✉ " + e.id + "번으로 접수했습니다. 고맙습니다!", ChatFormatting.GREEN);
		for (ServerPlayer q : p.level().getServer().getPlayerList().getPlayers()) if (q != p && admin(q)) say(q, "✉ " + e.name + " 님이 문제를 제기했습니다 [" + KIND[kind] + "]", ChatFormatting.AQUA);
		show(p);
		return true;
	}

	/** 관리자에게는 모두, 다른 사람에게는 자기가 보낸 것만 */
	static List<Row> rows(ServerPlayer p) {
		boolean ad = admin(p);
		String me = p.getUUID().toString();
		List<Row> out = new ArrayList<>();
		for (int pass = 0; pass < 2; pass++)   // 처리 전인 것부터, 새것부터
			for (int i = all().size() - 1; i >= 0 && out.size() < SHOW; i--) {
				Entry e = all().get(i);
				if (e.status == 2 == (pass == 1) && (ad || e.uuid.equals(me))) out.add(new Row(e.id, e.kind, e.status, e.time, e.name, e.text, e.where));
			}
		return out;
	}
	private static void show(ServerPlayer p) { ServerPlayNetworking.send(p, new Listing(admin(p), rows(p))); }

	static void mark(ServerPlayer p, int id, int status) {
		if (!admin(p) || status < 0 || status >= STATUS.length) return;
		for (Entry e : all()) if (e.id == id && e.status != status) {
			e.status = status; save();
			for (ServerPlayer q : p.level().getServer().getPlayerList().getPlayers()) if (q.getUUID().toString().equals(e.uuid)) say(q, "✉ 보내신 " + id + "번 글: " + STATUS[status], ChatFormatting.AQUA);
		}
		show(p);
	}

	private static void say(ServerPlayer p, String s, ChatFormatting c) { p.sendSystemMessage(Component.literal(s).withStyle(c)); }

	// ---------------- 파일
	public static Path folder() { return FabricLoader.getInstance().getGameDir().resolve("reports"); }

	private static List<Entry> all() {
		if (list != null) return list;
		list = new ArrayList<>();
		Path f = folder().resolve("reports.json");
		if (Files.exists(f)) try {
			Entry[] a = GSON.fromJson(Files.readString(f), Entry[].class);
			if (a != null) for (Entry e : a) if (e != null && e.text != null && e.uuid != null && e.kind >= 0 && e.kind < KIND.length && e.status >= 0 && e.status < STATUS.length) list.add(e);
		} catch (Exception ex) {
			ElementalWeaponsMod.LOGGER.error("[문제 제기] 읽지 못해 옆에 따로 보관하고 새로 시작", ex);
			try { Files.move(f, f.resolveSibling("reports-broken-" + System.currentTimeMillis() + ".json")); } catch (IOException ignored) {}
		}
		return list;
	}

	private static boolean save() {
		try {
			Files.createDirectories(folder());
			Path tmp = folder().resolve("reports.json.tmp");
			Files.writeString(tmp, GSON.toJson(all()));
			Files.move(tmp, folder().resolve("reports.json"), StandardCopyOption.REPLACE_EXISTING);
			StringBuilder b = new StringBuilder("문제 제기 모음 (새것이 위)\r\n\r\n");
			for (int i = all().size() - 1; i >= 0; i--) {
				Entry e = all().get(i);
				b.append("#").append(e.id).append("  [").append(STATUS[e.status]).append("] [").append(KIND[e.kind]).append("]  ").append(e.time).append("  ").append(e.name)
						.append("\r\n   ").append(e.where).append("\r\n   ").append(e.text.replace("\n", "\r\n   ")).append("\r\n\r\n");
			}
			Files.writeString(folder().resolve("문제 제기.txt"), "\uFEFF" + b);
			return true;
		} catch (IOException ex) { ElementalWeaponsMod.LOGGER.error("[문제 제기] 저장 실패", ex); return false; }
	}

	/** 자동 점검: 빈 문자열이면 정상 */
	public static String trial(ServerPlayer p) {
		StringBuilder bad = new StringBuilder();
		int n = all().size();
		LAST.remove(p.getUUID());
		if (send(p, 0, "  §c a ")) bad.append(" 짧은글");
		if (!send(p, 0, "점검용 글입니다 §c빨강\n둘째 줄")) bad.append(" 접수");
		if (send(p, 0, "바로 또 보내기 점검")) bad.append(" 연속");
		if (all().size() != n + 1 || all().getLast().text.contains("§")) bad.append(" 내용");
		int id = all().getLast().id;
		list = null;
		if (all().size() != n + 1 || all().getLast().id != id) bad.append(" 다시읽기");
		if (rows(p).stream().noneMatch(r -> r.id() == id)) bad.append(" 목록");
		all().removeIf(e -> e.id == id); save(); LAST.remove(p.getUUID());
		return bad.toString();
	}
}
