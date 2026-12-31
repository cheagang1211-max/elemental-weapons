package com.elementalweapons.growth;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.chronos.AeonTrial;
import com.elementalweapons.chronos.TimeLife;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.Enhancement;
import com.elementalweapons.item.PlayerClass;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.skill.AeonArts;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.trial.TrialTower;
import com.elementalweapons.world.sky.Aeon;
import com.elementalweapons.world.sky.ArenaDuel;

/**
 * 시공술사 전용 전직: 시간술사 캐릭터와 공간술사 캐릭터를 하나로 합침 (에온의 제단, 두 그림자의 시험을 넘은 뒤).
 *  · 레벨은 더함. 200을 넘으면 넘친 만큼 초월 레벨로
 *  · 힘·마력 같은 능력치와 초월 능력치는 처음으로 돌리고 점수를 모두 돌려줌
 *  · 보스 핵·태엽 각인은 더하고(최대까지), 전직 단계·탑 기록·도전과제는 더 나은 쪽을 이어받음
 *  · 두 무기는 시공의 열쇠 하나가 되고 강화는 높은 쪽. 다른 캐릭터의 물건은 꾸러미 상자에 담아 줌
 *  · 합친 칸은 비고, 두 캐릭터의 예전 모습은 월드 폴더에 따로 보관
 */
public final class Fusion {
	private Fusion() {}

	public record Cand(int slot, int level, int cls, String job) {
		static final StreamCodec<ByteBuf, Cand> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Cand::slot, ByteBufCodecs.VAR_INT, Cand::level, ByteBufCodecs.VAR_INT, Cand::cls, ByteBufCodecs.STRING_UTF8, Cand::job, Cand::new);
	}
	/** 서버 → 클라. here: 에온의 제단 앞인지, won: 시험을 넘었는지 */
	public record State(boolean here, boolean won, int slot, List<Cand> list) implements CustomPacketPayload {
		public static final Type<State> TYPE = new Type<>(ElementalWeaponsMod.id("fusion_state"));
		public static final StreamCodec<ByteBuf, State> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, State::here, ByteBufCodecs.BOOL, State::won, ByteBufCodecs.VAR_INT, State::slot, Cand.CODEC.apply(ByteBufCodecs.list(32)), State::list, State::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}
	/** 클라 → 서버. 0 창 열기, 1 에온으로, 2 시험 시작, 3 합치기(arg 칸) */
	public record Act(int action, int arg) implements CustomPacketPayload {
		public static final Type<Act> TYPE = new Type<>(ElementalWeaponsMod.id("fusion_act"));
		public static final StreamCodec<ByteBuf, Act> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Act::action, ByteBufCodecs.VAR_INT, Act::arg, Act::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(State.TYPE, State.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Act.TYPE, Act.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Act.TYPE, (a, ctx) -> act(ctx.player(), a.action(), a.arg()));
	}

	private static int other(int cls) { return cls == PlayerClass.CHRONOMANCER.ordinal() ? PlayerClass.SPATIALIST.ordinal() : cls == PlayerClass.SPATIALIST.ordinal() ? PlayerClass.CHRONOMANCER.ordinal() : -1; }
	/** 합칠 수 있는 다른 캐릭터들 (레벨 높은 순) */
	public static List<Cand> partners(ServerPlayer p) {
		int want = Evolution.element(p) < 0 ? -1 : other(ModGrowth.get(p).cls()); List<Cand> out = new ArrayList<>(); if (want < 0) return out;
		var r = Characters.roster(p);
		for (int i = 0; i < r.slots().size(); i++) { CompoundTag t = r.slots().get(i); if (i == r.active() || t.isEmpty()) continue; CompoundTag s = t.getCompoundOrEmpty("sum"); if (s.getIntOr("cls", 0) == want && s.getIntOr("el", -1) >= 0) out.add(new Cand(i, s.getIntOr("lv", 1), want, s.getStringOr("job", ""))); }
		out.sort((a, b) -> b.level() - a.level()); return out;
	}
	/** 지금 할 수 있는 시험: 1 합치기, 2·3 시공술사의 2차·3차, 0 없음 */
	public static int trialOf(ServerPlayer p) {
		if (ModGrowth.get(p).playerClass() == PlayerClass.AEONIST && Evolution.element(p) >= 0) { int st = Jobs.get(p).stage(); return st < 3 && ModGrowth.get(p).level() >= (st < 2 ? Jobs.LV2 : Jobs.LV3) ? Math.max(1, st) + 1 : 0; }
		return partners(p).isEmpty() || TimeLife.get(p, "aeonWon") != 0 ? 0 : 1;
	}
	public static boolean near(ServerPlayer p) { return p.level() == p.level().getServer().overworld() && p.position().distanceTo(Vec3.atCenterOf(Aeon.ALTAR)) < 12; }
	public static void open(ServerPlayer p) {
		if (ServerPlayNetworking.canSend(p, State.TYPE)) ServerPlayNetworking.send(p, new State(near(p), TimeLife.get(p, "aeonWon") != 0, Characters.roster(p).active(), partners(p)));
	}
	static void say(ServerPlayer p, String s) { p.sendSystemMessage(Component.literal("∞ " + s).withStyle(q -> q.withColor(AeonArts.TEAL))); }

	private static void act(ServerPlayer p, int action, int arg) {
		int cls = ModGrowth.get(p).cls(); boolean key = cls == PlayerClass.AEONIST.ordinal(); if (!key && other(cls) < 0 || Evolution.element(p) < 0 || Characters.choosing(p) || !p.isAlive()) return;
		switch (action) {
			case 0 -> open(p);
			case 1 -> { if (!key && partners(p).isEmpty()) { say(p, "시간술사와 공간술사를 모두 키운 사람만 갈 수 있습니다."); return; } String no = Characters.cannot(p); if (no != null) say(p, "지금은 갈 수 없습니다. 싸움이나 탑이 끝난 뒤에 다시 해 주세요."); else Aeon.enter(p); }
			case 2 -> AeonTrial.start(p);
			case 3 -> { if (!near(p)) say(p, "에온의 제단 앞에서만 합칠 수 있습니다."); else merge(p, arg); }
			default -> {}
		}
	}

	// ------------------------------------------------------------------ 합치기
	private static <T> T read(CompoundTag att, AttachmentType<T> t, Codec<T> c, T def) {
		Tag v = att.get(t.identifier().toString()); return v == null ? def : c.parse(NbtOps.INSTANCE, v).resultOrPartial(e -> ElementalWeaponsMod.LOGGER.warn("[AEON] {} 읽기: {}", t.identifier(), e)).orElse(def);
	}
	/** 레벨 더하기: 200을 넘는 만큼은 초월 레벨 */
	public static int[] levels(int a, int b, int pa, int pb) { int s = a + b; return new int[]{Math.min(Growth.MAX_LEVEL, s), pa + pb + Math.max(0, s - Growth.MAX_LEVEL)}; }
	static Map<String, Long> life(Map<String, Long> a, Map<String, Long> b) {
		Map<String, Long> m = new HashMap<>(a);
		b.forEach((k, v) -> {
			if (k.startsWith("crop") || k.startsWith("due") || k.startsWith("bless")) return;   // 화분·축복은 지금 캐릭터 것
			long o = m.getOrDefault(k, 0L);
			m.put(k, k.startsWith("eng") ? Math.min(TimeLife.MAX, o + v) : k.equals("hours") || k.equals("isles") ? o | v : k.matches("race\\d") && o != 0 ? Math.min(o, v) : k.equals("event") ? o + v : Math.max(o, v));
		});
		m.put("chronomancer", 1L); m.put("spatialist", 1L); m.put("aeonist", 1L); m.remove("aeonWon"); return m;
	}

	/** 저장본에 든 물건 (가방·몸에 걸친 것·엔더 상자) */
	private static List<ItemStack> items(ServerPlayer p, CompoundTag data) {
		var ops = p.registryAccess().createSerializationContext(NbtOps.INSTANCE); List<ItemStack> out = new ArrayList<>(); List<Tag> raw = new ArrayList<>();
		raw.addAll(data.getListOrEmpty("Inventory")); CompoundTag eq = data.getCompoundOrEmpty("equipment"); for (String k : eq.keySet()) raw.add(eq.get(k)); raw.addAll(data.getListOrEmpty("EnderItems"));
		for (Tag t : raw) { ItemStack s = ItemStack.CODEC.parse(ops, t).getOrThrow(e -> new IllegalStateException("물건을 읽지 못함: " + e + " / " + t)); if (!s.isEmpty()) out.add(s); }   // 하나라도 못 읽으면 합치지 않음
		return out;
	}
	private static boolean old(ItemStack s) { return s.getItem() instanceof ElementalWeaponItem w && (w.type() == WeaponType.CLOCK || w.type() == WeaponType.TESSERACT); }
	private static ItemStack better(ItemStack a, ItemStack b) {
		if (a.isEmpty()) return b; if (b.isEmpty()) return a; int d = Enhancement.level(a) - Enhancement.level(b);
		return d > 0 || d == 0 && Enhancement.fails(a) >= Enhancement.fails(b) ? a : b;
	}

	/** 합치기. 문제가 있으면 아무것도 바꾸지 않고 까닭을 알려 줌 */
	public static boolean merge(ServerPlayer p, int slot) {
		Growth g = ModGrowth.get(p); String no = Characters.cannot(p);
		if (no != null) { say(p, no); return false; }
		if (TimeLife.get(p, "aeonWon") == 0) { say(p, "먼저 두 그림자의 시험을 넘어야 합니다."); return false; }
		if (partners(p).stream().noneMatch(c -> c.slot() == slot)) { say(p, "합칠 캐릭터를 찾지 못했습니다."); return false; }
		var r = Characters.roster(p); CompoundTag mine = Characters.snapshot(p), his = r.slots().get(slot), data = his.getCompoundOrEmpty("data"), att = data.getCompoundOrEmpty(Characters.ATTACH_KEY);
		List<ItemStack> goods; Growth g2; ItemStack best = ItemStack.EMPTY;
		try {
			g2 = read(att, ModGrowth.GROWTH, Growth.CODEC, null); if (g2 == null || g2.cls() != other(g.cls())) throw new IllegalStateException("성장 기록이 없음");
			goods = new ArrayList<>(); for (ItemStack s : items(p, data)) if (old(s)) best = better(best, s); else goods.add(s);
		} catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[AEON] 저장본 읽기 실패", ex); say(p, "다른 캐릭터의 저장을 읽지 못해 합치지 않았습니다. 두 캐릭터 모두 그대로입니다."); return false; }
		// 꾸러미: 상자에 못 들어가는 물건은 낱개로
		List<ItemStack> loose = new ArrayList<>(), pack = new ArrayList<>(); for (ItemStack s : goods) (s.getItem().canFitInsideContainerItems() ? pack : loose).add(s);
		Paragon a1 = ModGrowth.paragon(p), a2 = read(att, ModGrowth.PARAGON, Paragon.CODEC, Paragon.DEFAULT);
		List<Integer> c1 = p.getAttachedOrElse(CoreForge.DATA, List.of()), c2 = read(att, CoreForge.DATA, Codec.INT.listOf(), List.of()), core = new ArrayList<>();
		for (int i = 0; i < Math.max(c1.size(), c2.size()); i++) { int x = i < c1.size() ? c1.get(i) : 0, y = i < c2.size() ? c2.get(i) : 0, cap = CoreForge.MAX, back = x * (x + 1) / 2 + y * (y + 1) / 2 - cap * (cap + 1) / 2; core.add(Math.min(cap, x + y)); for (; x + y > cap && back > 0; back -= 64) pack.add(new ItemStack(CoreForge.core(i), Math.min(64, back))); }   // 최대를 넘긴 만큼은 핵으로
		int n = (pack.size() + 26) / 27; List<ItemStack> give = new ArrayList<>(loose);
		for (int i = 0; i < n; i++) { ItemStack box = new ItemStack(Items.DYED_SHULKER_BOX.pick(g2.cls() == PlayerClass.CHRONOMANCER.ordinal() ? net.minecraft.world.item.DyeColor.YELLOW : net.minecraft.world.item.DyeColor.PURPLE)); box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(pack.subList(i * 27, Math.min(pack.size(), i * 27 + 27)))); final int k = i + 1; box.set(DataComponents.CUSTOM_NAME, Component.literal(PlayerClass.of(g2.cls()).koName + "의 꾸러미 " + k).withStyle(s -> s.withColor(AeonArts.TEAL).withItalic(false))); give.add(box); }
		var inv = p.getInventory(); int free = 0; for (int i = 0; i < 36; i++) if (inv.getItem(i).isEmpty()) free++;
		if (free < give.size()) { say(p, "다른 캐릭터의 물건을 받을 자리가 모자랍니다. 가방을 " + give.size() + "칸 비워 주세요. (지금 " + free + "칸)"); return false; }
		Path adv = ((com.elementalweapons.mixin.common.PlayerAdvancementsAccessor) p.getAdvancements()).elementalweapons$path(), adv2 = adv.resolveSibling(adv.getFileName().toString().replace(".json", "") + ".slot" + slot + ".json"), keep;
		try { p.getAdvancements().save(); keep = backup(p, mine, his, adv, adv2); } catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[AEON] 보관 실패", ex); say(p, "예전 모습을 보관하지 못해 합치지 않았습니다. 두 캐릭터 모두 그대로입니다."); return false; }

		try {
			p.closeContainer(); int[] lv = levels(g.level(), g2.level(), a1.level(), a2.level()); long xp = lv[0] >= Growth.MAX_LEVEL ? 0 : Math.min(g.xp() + g2.xp(), Growth.need(lv[0]) - 1);
			for (int i = 0; i < inv.getContainerSize(); i++) if (old(inv.getItem(i))) { best = better(inv.getItem(i), best); inv.setItem(i, ItemStack.EMPTY); }
			var ender = p.getEnderChestInventory(); for (int i = 0; i < ender.getContainerSize(); i++) if (old(ender.getItem(i))) { best = better(best, ender.getItem(i)); ender.setItem(i, ItemStack.EMPTY); }
			p.setAttached(TimeLife.DATA, Map.copyOf(life(p.getAttachedOrElse(TimeLife.DATA, Map.of()), read(att, TimeLife.DATA, Codec.unboundedMap(Codec.STRING, Codec.LONG), Map.of()))));
			ModGrowth.set(p, new Growth(lv[0], xp, Growth.totalPoints(lv[0]), 0, 0, 0, 0, 0)); ModGrowth.setParagon(p, new Paragon(lv[1], Math.min(a1.xp() + a2.xp(), Paragon.need(lv[1]) - 1), lv[1], 0, 0, 0, 0, Math.max(a1.best(), a2.best())));
			p.setAttached(CoreForge.DATA, List.copyOf(core)); int stage = Math.max(Jobs.get(p).stage(), read(att, Jobs.DATA, Jobs.Data.CODEC, Jobs.Data.DEFAULT).stage());
			p.setAttached(TrialTower.BEST, Math.max(TrialTower.best(p), read(att, TrialTower.BEST, Codec.INT, 0)));
			Map<String, Integer> wins = new HashMap<>(p.getAttachedOrElse(ArenaDuel.WINS, Map.of())); read(att, ArenaDuel.WINS, Codec.unboundedMap(Codec.STRING, Codec.INT), Map.<String, Integer>of()).forEach((k, v) -> wins.merge(k, v, Math::max)); if (!wins.isEmpty()) p.setAttached(ArenaDuel.WINS, wins);
			mergeAdvancements(p, adv, adv2);
			Evolution.reset(p); Evolution.choose(p, PlayerClass.AEONIST.ordinal(), Element.LIGHT.ordinal());
			if (ModGrowth.get(p).playerClass() != PlayerClass.AEONIST) throw new IllegalStateException("전직이 되지 않음");
			p.setAttached(Jobs.DATA, stage < 2 ? Jobs.Data.DEFAULT : new Jobs.Data(stage, 1, 0, 0, 0));
			for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.KEY) { ItemStack s = inv.getItem(i); if (!best.isEmpty()) { if (Enhancement.level(best) > 0 || Enhancement.fails(best) > 0) Enhancement.apply(s, Enhancement.level(best), Enhancement.fails(best)); var en = best.get(DataComponents.ENCHANTMENTS); if (en != null && !en.isEmpty()) s.set(DataComponents.ENCHANTMENTS, en); } break; }
			for (ItemStack s : give) if (!inv.add(s)) p.spawnAtLocation((ServerLevel) p.level(), s);
			p.giveExperienceLevels(data.getIntOr("XpLevel", 0));
			List<CompoundTag> slots = new ArrayList<>(r.slots()); slots.set(slot, new CompoundTag()); p.setAttached(Characters.ROSTER, new Characters.Roster(r.active(), slots));
			Characters.resync(p); Jobs.updateTeam(p); p.setHealth(p.getMaxHealth());
			ElementalWeaponsMod.LOGGER.info("[AEON] {} 합침: Lv {} + {} -> {} (초월 {}), 칸 {} 비움, 보관 {}", p.getScoreboardName(), g.level(), g2.level(), lv[0], lv[1], slot + 1, keep);
			show(p, g.level(), g2.level(), lv, give.size()); return true;
		} catch (Throwable ex) {
			ElementalWeaponsMod.LOGGER.error("[AEON] 합치기 실패 — 되돌림", ex);
			try { restoreFile(keep.resolve("advancements.json"), adv); restoreFile(keep.resolve("advancements_other.json"), adv2); p.getAdvancements().reload(p.level().getServer().getAdvancements()); p.getAdvancements().flushDirty(p, false); } catch (Throwable e2) { ElementalWeaponsMod.LOGGER.error("[AEON] 도전과제 되돌리기 실패", e2); }
			Characters.restore(p, mine.getCompoundOrEmpty("data")); p.setAttached(Characters.ROSTER, r); Characters.resync(p);
			say(p, "합치지 못했습니다. 두 캐릭터 모두 예전 그대로 돌려놓았습니다."); return false;
		}
	}

	private static Path backup(ServerPlayer p, CompoundTag mine, CompoundTag his, Path adv, Path adv2) throws java.io.IOException {
		Path dir = p.level().getServer().getWorldPath(LevelResource.ROOT).resolve("elementalweapons_fusion").resolve(p.getUUID() + "-" + System.currentTimeMillis()); Files.createDirectories(dir);
		NbtIo.writeCompressed(mine, dir.resolve("character.dat")); NbtIo.writeCompressed(his, dir.resolve("character_other.dat"));
		if (Files.exists(adv)) Files.copy(adv, dir.resolve("advancements.json")); if (Files.exists(adv2)) Files.copy(adv2, dir.resolve("advancements_other.json")); return dir;
	}
	private static void restoreFile(Path from, Path to) throws java.io.IOException { if (Files.exists(from)) Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING); }

	/** 두 도전과제 기록을 한데 모음 (이미 받은 보상은 다시 나오지 않음). 빈 칸이 옛 기록을 물려받지 않게 다른 쪽 파일은 치움 */
	private static void mergeAdvancements(ServerPlayer p, Path adv, Path adv2) throws java.io.IOException {
		if (!Files.exists(adv2)) return;
		JsonObject a = Files.exists(adv) ? JsonParser.parseString(Files.readString(adv)).getAsJsonObject() : new JsonObject(), b = JsonParser.parseString(Files.readString(adv2)).getAsJsonObject();
		Files.writeString(adv, union(a, b).toString()); Files.delete(adv2);
		p.getAdvancements().reload(p.level().getServer().getAdvancements()); p.getAdvancements().flushDirty(p, false);
	}
	static JsonObject union(JsonObject a, JsonObject b) {
		for (Map.Entry<String, JsonElement> e : b.entrySet()) {
			if (!a.has(e.getKey())) { a.add(e.getKey(), e.getValue()); continue; }
			if (!e.getValue().isJsonObject() || !a.get(e.getKey()).isJsonObject()) continue;
			JsonObject x = a.getAsJsonObject(e.getKey()), y = e.getValue().getAsJsonObject(); if (!x.has("criteria")) x.add("criteria", new JsonObject());
			if (y.has("criteria")) for (var c : y.getAsJsonObject("criteria").entrySet()) if (!x.getAsJsonObject("criteria").has(c.getKey())) x.getAsJsonObject("criteria").add(c.getKey(), c.getValue());
			x.addProperty("done", x.has("done") && x.get("done").getAsBoolean() || y.has("done") && y.get("done").getAsBoolean());
		}
		return a;
	}

	private static void show(ServerPlayer p, int a, int b, int[] lv, int boxes) {
		ServerLevel l = (ServerLevel) p.level(); Vec3 c = p.position();
		CombatFxNet.vfx(l, new CombatFxNet.Vfx(AeonArts.RIFT, (float) c.x, (float) c.y + 1.4F, (float) c.z, 0, 0, 1, 4, AeonArts.TEAL, 50, 0, 0)); CombatFxNet.vfx(l, new CombatFxNet.Vfx(AeonArts.BURST, (float) c.x, (float) c.y + 1, (float) c.z, 0, 0, 0, 7, AeonArts.GOLD, 34, 0, 14));
		com.elementalweapons.spell.Vfx.beam(l, c, c.add(0, 90, 0), 5, AeonArts.TEAL, 90, com.elementalweapons.spell.Vfx.GROW); CombatFxNet.shake(l, c, 40, 1.2F);
		Fx.sound(l, c, SoundEvents.BELL_RESONATE, 2F, .7F); Fx.sound(l, c, SoundEvents.GLASS_BREAK, 1.6F, .5F); Fx.sound(l, c, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.2F, .8F);
		if (p.connection != null) {
			p.connection.send(new ClientboundSetTitlesAnimationPacket(12, 90, 24)); p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Lv " + a + " + Lv " + b + " → Lv " + lv[0] + (lv[1] > 0 ? " · 초월 " + lv[1] : "")).withStyle(ChatFormatting.WHITE)));
			p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("∞ 시공술사").withStyle(s -> s.withColor(AeonArts.TEAL).withBold(true))));
		}
		say(p, "시간술사와 공간술사가 하나가 되었습니다. 능력치 점수를 모두 돌려받았으니 [K] 성장 창에서 다시 찍어 주세요."); if (boxes > 0) say(p, "다른 캐릭터의 물건은 '꾸러미' 상자에 담아 가방에 넣어 두었습니다.");
		for (ServerPlayer q : l.getServer().getPlayerList().getPlayers()) if (q != p) q.sendSystemMessage(Component.literal("∞ " + p.getScoreboardName() + "님이 시간과 공간을 하나로 합쳐 「시공술사」가 되었습니다!").withStyle(s -> s.withColor(AeonArts.GOLD)));
		Achieve.grant(p, "aeon/root", "start"); Achieve.grant(p, "aeon/fusion");
	}

	/** 점검: 레벨 더하기 · 능력치 초기화 · 물건 보존 · 강화 물려받기 · 칸 비우기 · 다시 합칠 수 없음 */
	public static String trial(ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); int CH = PlayerClass.CHRONOMANCER.ordinal(), SPA = PlayerClass.SPATIALIST.ordinal(); var before = p.getAttached(Characters.ROSTER); var mode = p.gameMode();
		p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setPos(Vec3.atCenterOf(Aeon.ALTAR).add(3, -.5, 0));
		// 다른 캐릭터: 공간술사 Lv 130 (+9 테서랙트, 다이아몬드 40, 엔더 상자에 금)
		p.getInventory().clearContent(); p.getEnderChestInventory().clearContent(); p.setAttached(TimeLife.DATA, Map.of("spatialist", 1L, "eng1", 3L, "race0", 900L, "hours", 5L)); ModGrowth.set(p, new Growth(130, 0, 0, 0, 0, 0, 0, 0)); Evolution.reset(p); Evolution.choose(p, SPA, 6);
		ModGrowth.set(p, new Growth(130, 10, 3, 50, 60, 10, 5, SPA)); ModGrowth.setParagon(p, new Paragon(4, 0, 0, 4, 0, 0, 0, 12)); p.setAttached(CoreForge.DATA, List.of(8, 2)); p.setAttached(Jobs.DATA, new Jobs.Data(3, 2, 0, 0, 0)); p.setAttached(TrialTower.BEST, 15);
		for (int i = 0; i < 36; i++) if (old(p.getInventory().getItem(i))) Enhancement.apply(p.getInventory().getItem(i), 9, 1);
		p.getInventory().add(new ItemStack(Items.DIAMOND, 40)); p.getEnderChestInventory().setItem(5, new ItemStack(Items.GOLD_INGOT, 7)); p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); CompoundTag his = Characters.snapshot(p);
		// 지금 캐릭터: 시간술사 Lv 90 (+4)
		p.getInventory().clearContent(); p.getEnderChestInventory().clearContent(); p.setAttached(TimeLife.DATA, Map.of("chronomancer", 1L, "eng1", 2L, "race0", 1200L, "hours", 2L)); ModGrowth.set(p, new Growth(90, 0, 0, 0, 0, 0, 0, 0)); ModGrowth.setParagon(p, Paragon.DEFAULT); Evolution.reset(p); Evolution.choose(p, CH, 6);
		ModGrowth.set(p, new Growth(90, 5, 0, 90, 80, 7, 1, CH)); p.setAttached(CoreForge.DATA, List.of(6)); p.setAttached(Jobs.DATA, new Jobs.Data(2, 1, 0, 0, 0)); p.setAttached(TrialTower.BEST, 5); for (int i = 0; i < 36; i++) if (old(p.getInventory().getItem(i))) Enhancement.apply(p.getInventory().getItem(i), 4, 0);
		p.getInventory().add(new ItemStack(Items.EMERALD, 11)); Characters.Roster r = Characters.Roster.fresh(); r.slots().set(3, his); p.setAttached(Characters.ROSTER, r); Characters.calm(p);
		if (partners(p).size() != 1 || partners(p).get(0).slot() != 3) bad.append(" 짝찾기"); if (merge(p, 3)) bad.append(" 시험없이 합쳐짐"); TimeLife.set(p, "aeonWon", 1); if (merge(p, 5)) bad.append(" 빈칸과 합쳐짐");
		for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).isEmpty()) p.getInventory().setItem(i, new ItemStack(Items.STICK)); if (merge(p, 3) || ModGrowth.get(p).level() != 90) bad.append(" 가득찬 가방"); for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).is(Items.STICK)) p.getInventory().setItem(i, ItemStack.EMPTY);
		if (!merge(p, 3)) bad.append(" 합치기 실패");
		Growth g = ModGrowth.get(p); Paragon q = ModGrowth.paragon(p); int dia = 0, gold = 0, helm = 0, core = 0, keys = 0, elder = 0, up = -1;
		for (int i = 0; i < p.getInventory().getContainerSize(); i++) { ItemStack s = p.getInventory().getItem(i); if (old(s)) elder++; if (s.getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.KEY) { keys++; up = Enhancement.level(s); } var box = s.get(DataComponents.CONTAINER); if (box != null) for (ItemStack t : box.nonEmptyItemCopyStream().toList()) { if (t.is(Items.DIAMOND)) dia += t.getCount(); if (t.is(Items.GOLD_INGOT)) gold += t.getCount(); if (t.is(Items.IRON_HELMET)) helm++; if (t.is(CoreForge.core(0))) core += t.getCount(); if (old(t)) elder++; } }
		if (g.level() != 200 || g.cls() != PlayerClass.AEONIST.ordinal() || g.str() + g.mag() + g.vit() + g.agi() != 0 || g.points() != Growth.totalPoints(200)) bad.append(" 성장").append(g); if (q.level() != 24 || q.points() != 24 || q.pow() != 0 || q.best() != 12) bad.append(" 초월").append(q);
		if (dia != 40 || gold != 7 || helm != 1 || p.getInventory().countItem(Items.EMERALD) != 11) bad.append(" 물건 ").append(dia).append('/').append(gold).append('/').append(helm); if (keys != 1 || up != 9 || elder != 0) bad.append(" 무기 ").append(keys).append('/').append(up).append('/').append(elder); if (CoreForge.level(p, 0) != 10 || CoreForge.level(p, 1) != 2 || core != 2) bad.append(" 핵 ").append(core);
		if (Jobs.get(p).stage() != 3 || TrialTower.best(p) != 15 || TimeLife.get(p, "eng1") != Math.min(5, TimeLife.MAX) || TimeLife.get(p, "race0") != 900 || TimeLife.get(p, "hours") != 7 || !TimeLife.aeon(p)) bad.append(" 기록"); if (!Characters.roster(p).slots().get(3).isEmpty()) bad.append(" 칸이 안 비워짐"); if (merge(p, 3)) bad.append(" 두 번 합쳐짐");
		JsonObject u = union(JsonParser.parseString("{\"x\":{\"criteria\":{\"a\":\"1\"},\"done\":false},\"DataVersion\":1}").getAsJsonObject(), JsonParser.parseString("{\"x\":{\"criteria\":{\"b\":\"2\"},\"done\":true},\"y\":{\"done\":true},\"DataVersion\":1}").getAsJsonObject()); if (!u.toString().equals("{\"x\":{\"criteria\":{\"a\":\"1\",\"b\":\"2\"},\"done\":true},\"DataVersion\":1,\"y\":{\"done\":true}}")) bad.append(" 도전과제 ").append(u);
		if (before == null) p.removeAttached(Characters.ROSTER); else p.setAttached(Characters.ROSTER, before); p.setGameMode(mode); p.getInventory().clearContent(); p.getEnderChestInventory().clearContent(); p.setAttached(Jobs.DATA, Jobs.Data.DEFAULT); ModGrowth.setParagon(p, Paragon.DEFAULT); p.setAttached(CoreForge.DATA, List.of()); p.setAttached(TimeLife.DATA, Map.of());
		return bad.toString();
	}
}
