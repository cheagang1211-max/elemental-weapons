package com.elementalweapons.trial;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.ElementalBoss;
import com.elementalweapons.growth.Growth;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.mob.ElementalMob;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.spell.Fx;

/**
 * 오늘의 의뢰: 매일(한국 시각 자정) 사람마다 다른 의뢰 셋. J키로 보고, 끝낸 의뢰는 그 창에서 보상을 받음.
 * 셋을 모두 끝내면 덤 보상, 날마다 이어 가면 7일째마다 큰 보상.
 */
public final class DailyQuests {
	private DailyQuests() {}

	public enum Kind {
		KILL("원소 지역의 몬스터 처치", "마리", 0, 25, 60), ELEMENT("%s 속성 몬스터 처치", "마리", 0, 10, 25), MINE("원석 캐기", "개", 0, 12, 30),
		SKILL("Z·X·C 스킬 쓰기", "번", 10, 25, 50), GRAND("Shift+우클릭 대형 기술 쓰기", "번", 10, 5, 10), BOSS("보스 쓰러뜨리기", "마리", 25, 1, 2),
		TIME("크로노스의 시간 몬스터 처치", "마리", 30, 12, 25), SHARD("시간 결정 원석 캐기", "개", 30, 6, 14), TOWER("시련의 탑 층 돌파", "층", 30, 3, 6),
		RIFT("원소 균열 돌파", "번", 20, 1, 1), ENHANCE("강화의 제단에서 강화하기", "번", 20, 2, 4),
		EVENT("크로노스 들판의 사건 해결", "번", 30, 1, 2), HEART("태엽 심장 지키기 물결 막기", "번", 30, 3, 6), RACE("크로노스 시간 경주 완주", "번", 30, 1, 2);
		final String ko, unit; final int level, min, max;
		Kind(String ko, String unit, int level, int min, int max) { this.ko = ko; this.unit = unit; this.level = level; this.min = min; this.max = max; }
	}
	private static final Kind[] KINDS = Kind.values();

	/** day: 한국 날짜, q: 의뢰 셋 × {종류, 속성, 목표, 진행, 받음}, streak: 이어서 셋 다 끝낸 날수, last: 마지막으로 셋 다 끝낸 날 */
	public record Data(long day, List<Integer> q, int streak, long last) {
		static final Data NONE = new Data(0, List.of(), 0, 0);
		static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("day").forGetter(Data::day), Codec.INT.listOf().fieldOf("q").forGetter(Data::q),
				Codec.INT.fieldOf("streak").forGetter(Data::streak), Codec.LONG.fieldOf("last").forGetter(Data::last)).apply(i, Data::new));
		static final StreamCodec<ByteBuf, Data> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Data::day, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), Data::q,
				ByteBufCodecs.VAR_INT, Data::streak, ByteBufCodecs.VAR_LONG, Data::last, Data::new);
		public int count() { return q.size() / 5; }
		public Kind kind(int i) { return KINDS[Math.floorMod(q.get(i * 5), KINDS.length)]; }
		public int goal(int i) { return q.get(i * 5 + 2); }
		public int have(int i) { return q.get(i * 5 + 3); }
		public boolean done(int i) { return have(i) >= goal(i); }
		public boolean claimed(int i) { return q.get(i * 5 + 4) != 0; }
		public String text(int i) { Kind k = kind(i); return String.format(k.ko, Element.values()[Math.floorMod(q.get(i * 5 + 1), 7)].koName) + " " + goal(i) + k.unit; }
		Data with(int i, int field, int v) { List<Integer> n = new ArrayList<>(q); n.set(i * 5 + field, v); return new Data(day, List.copyOf(n), streak, last); }
	}
	public static final AttachmentType<Data> DATA = AttachmentRegistry.<Data>builder().persistent(Data.CODEC).copyOnDeath().initializer(() -> Data.NONE)
			.syncWith(Data.STREAM, AttachmentSyncPredicate.targetOnly()).buildAndRegister(ElementalWeaponsMod.id("daily_quests"));

	/** 클라 → 서버: idx번 의뢰의 보상 받기 */
	public record Claim(int idx) implements CustomPacketPayload {
		public static final Type<Claim> TYPE = new Type<>(ElementalWeaponsMod.id("quest_claim"));
		public static final StreamCodec<ByteBuf, Claim> CODEC = ByteBufCodecs.VAR_INT.map(Claim::new, Claim::idx);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	private static long today() { return java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul")).toEpochDay(); }

	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(Claim.TYPE, Claim.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Claim.TYPE, (c, ctx) -> claim(ctx.player(), c.idx()));
		ServerTickEvents.END_SERVER_TICK.register(server -> { if (server.getTickCount() % 40 == 31) for (ServerPlayer p : server.getPlayerList().getPlayers()) refresh(p, today()); });
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> {
			ServerPlayer p = src.getEntity() instanceof ServerPlayer a ? a : e.getKillCredit() instanceof ServerPlayer b ? b : null;
			if (p == null || !(e instanceof ElementalMob m) || m.def() == null) return;
			add(p, Kind.KILL, -1, 1); add(p, Kind.ELEMENT, m.element().ordinal(), 1);
			if (ModMobs.TIME.contains(m.def())) add(p, Kind.TIME, -1, 1);
		});
		PlayerBlockBreakEvents.AFTER.register((l, player, pos, state, be) -> {
			if (!(player instanceof ServerPlayer p) || p.isCreative()) return;
			String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
			if (!id.endsWith("_ore")) return;
			add(p, Kind.MINE, -1, 1);
			if (id.equals("chrono_ore")) add(p, Kind.SHARD, -1, 1);
		});
	}
	public static void bossKilled(ServerPlayer p) { add(p, Kind.BOSS, -1, 1); }

	/** 날이 바뀌었으면 새 의뢰 셋 */
	static void refresh(ServerPlayer p, long day) {
		Data d = p.getAttachedOrElse(DATA, Data.NONE);
		int lv = ModGrowth.get(p).level();
		if (d.day == day && d.count() == 3 || lv < 5) return;
		Random r = new Random(day * 7919L ^ p.getUUID().getLeastSignificantBits());
		List<Kind> pool = new ArrayList<>();
		for (Kind k : KINDS) if (lv >= k.level) pool.add(k);
		java.util.Collections.shuffle(pool, r);
		List<Integer> q = new ArrayList<>();
		for (int i = 0; i < 3; i++) { Kind k = pool.get(i); q.addAll(List.of(k.ordinal(), r.nextInt(7), k.min + r.nextInt(k.max - k.min + 1), 0, 0)); }
		p.setAttached(DATA, new Data(day, List.copyOf(q), d.last >= day - 1 ? d.streak : 0, d.last));
		p.sendSystemMessage(Component.literal("✉ 오늘의 의뢰 셋이 도착했습니다. [J] 키로 확인하세요").withStyle(ChatFormatting.AQUA));
	}

	public static void add(ServerPlayer p, Kind k, int element, int n) {
		Data d = p.getAttachedOrElse(DATA, Data.NONE);
		for (int i = 0; i < d.count(); i++) {
			if (d.kind(i) != k || d.done(i) || k == Kind.ELEMENT && Math.floorMod(d.q.get(i * 5 + 1), 7) != element) continue;
			d = d.with(i, 3, Math.min(d.goal(i), d.have(i) + n));
			p.setAttached(DATA, d);
			if (d.done(i)) {
				p.sendSystemMessage(Component.literal("✔ 의뢰 완료: " + d.text(i) + "  — [J] 키에서 보상을 받으세요").withStyle(ChatFormatting.GREEN));
				Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.PLAYER_LEVELUP, 0.7F, 1.6F);
			}
		}
	}

	static void claim(ServerPlayer p, int i) {
		Data d = p.getAttachedOrElse(DATA, Data.NONE);
		if (i < 0 || i >= d.count() || !d.done(i) || d.claimed(i)) return;
		d = d.with(i, 4, 1);
		boolean all = d.claimed(0) && d.claimed(1) && d.claimed(2);
		int streak = d.streak;
		if (all) { streak = d.last == d.day - 1 ? d.streak + 1 : 1; d = new Data(d.day, d.q, streak, d.day); }
		p.setAttached(DATA, d);
		int lv = Math.max(1, ModGrowth.get(p).level());
		long xp = Math.max(60, Math.round(Growth.need(Math.min(lv, Growth.MAX_LEVEL - 1)) * 0.25));
		ModGrowth.addXp(p, xp);
		List<ItemStack> get = new ArrayList<>(List.of(new ItemStack(ModItems.ENHANCE_STONE, 2), new ItemStack(com.elementalweapons.world.ModBlocks.item("element_dust"), 10)));
		if (all) {
			get.add(new ItemStack(ModItems.BLESS_STONE)); get.add(new ItemStack(com.elementalweapons.world.ModBlocks.item("orichalcum_ingot"), 2)); get.add(new ItemStack(ModItems.ELEMENT_ESSENCE));
			if (streak % 7 == 0) { get.add(new ItemStack(ModItems.ELEMENT_ESSENCE, 2)); get.add(new ItemStack(com.elementalweapons.rift.RiftItems.RIFT_KEY, 2)); }
		}
		p.sendSystemMessage(Component.literal((all ? "✉ 오늘의 의뢰를 모두 끝냈습니다! (" + streak + "일째) " : "✉ 의뢰 보상: ") + TrialTower.give(p, get) + ", 경험치 +" + xp).withStyle(all ? ChatFormatting.GOLD : ChatFormatting.AQUA));
		Fx.sound((ServerLevel) p.level(), p.position(), all ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8F, 1.2F);
		com.elementalweapons.growth.Achieve.grant(p, "time/quest");
		if (streak >= 7) com.elementalweapons.growth.Achieve.grant(p, "time/quest7");
	}

	/** 점검: 뽑기·진행·보상·이어하기 */
	public static String trial(ServerPlayer p) {
		StringBuilder bad = new StringBuilder();
		Data keep = p.getAttachedOrElse(DATA, Data.NONE);
		p.setAttached(DATA, Data.NONE);
		for (int day = 1000; day < 1008; day++) {
			refresh(p, day);
			Data d = p.getAttachedOrElse(DATA, Data.NONE);
			if (ModGrowth.get(p).level() < 5) { bad.append(" 레벨낮음"); break; }
			if (d.count() != 3 || d.day != day) { bad.append(" 뽑기").append(day); break; }
			if (d.kind(0) == d.kind(1) || d.kind(1) == d.kind(2) || d.kind(0) == d.kind(2)) bad.append(" 겹침");
			for (int i = 0; i < 3; i++) {
				claim(p, i);
				if (p.getAttached(DATA).claimed(i)) bad.append(" 미리받음");
				add(p, d.kind(i), d.q.get(i * 5 + 1), 999); claim(p, i);
				if (!p.getAttached(DATA).claimed(i)) bad.append(" 못받음").append(d.kind(i));
			}
			if (p.getAttached(DATA).streak != day - 999) bad.append(" 이어하기").append(day);
		}
		refresh(p, 1010); if (p.getAttached(DATA).streak != 0) bad.append(" 끊김");
		p.setAttached(DATA, keep); p.getInventory().clearContent();
		return bad.toString();
	}
}
