package com.elementalweapons.chronos;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Achieve;
import com.elementalweapons.growth.Growth;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.mob.ElementalMob;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.trial.TrialTower;
import com.elementalweapons.world.ModBlocks;
import com.elementalweapons.world.sky.Chronos;

/**
 * 크로노스에서 할 수 있는 일들 (시련의 탑 말고).
 *  · 천문대: 별자리 잇기 → 하루 한 번 별의 축복
 *  · 온실: 진짜 시간에 맞춰 자라는 시간 작물 (게임을 꺼도 자람)
 *  · 톱니 공방: 시간의 파편으로 몸에 새기는 태엽 각인 (계속 남는 능력)
 *  · 도서관: 도시 곳곳에 숨은 열두 시각의 조각과 크로노스 이야기
 *  · 경주: SkyRace, 태엽 심장 지키기: HeartDefense, 여섯 시간마다 들판에 생기는 일: ClockEvents
 */
public final class TimeLife {
	private TimeLife() {}

	public static final int STAR = 0, GARDEN = 1, WORKSHOP = 2, LIBRARY = 3, RACE = 4, HEART = 5, CLOCK = 6, CARDS = 7;
	/** 도시 중심 기준 장치 자리 (받침돌) */
	public static final int[][] POST = {{36, 1, -36}, {-32, 1, -32}, {36, 2, 36}, {-36, 1, 41}, {12, 1, 24}, {0, Chronos.CAVE + 1, 15}, {-12, 1, 24}};
	public static final String[] TOP = {"lodestone", "flowering_azalea", "smithing_table", "lectern", "target", "beacon", "end_portal_frame"};
	public static final String[] NAME = {"별자리 관측대", "시간의 화분", "태엽 각인대", "열두 시각의 책", "시간 경주", "태엽 심장 지키기", "멈춘 시계"};
	private static final String[] SUB = {"우클릭: 별자리를 이으면 하루 한 번 별의 축복", "우클릭: 게임을 꺼도 자라는 시간 작물", "우클릭: 시간의 파편으로 몸에 새기는 능력", "우클릭: 도시에 숨은 열두 조각 찾기", "우클릭: 경주 셋 · 서버 순위", "우클릭: 몰려오는 적에게서 심장 지키기", "우클릭: 되살리면 레전더리 직업 시간술사가 열려요"};
	private static final String[] COLOR = {"#A8C8FF", "#9CF08A", "#FFB060", "#E8C8FF", "#8FE8FF", "#FF8A7A", "#74F2CE"};

	// ---------------- 저장 ----------------
	private static final Codec<Map<String, Long>> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG);
	public static final AttachmentType<Map<String, Long>> DATA = AttachmentRegistry.<Map<String, Long>>builder().persistent(CODEC).copyOnDeath().initializer(Map::of)
			.syncWith(ByteBufCodecs.<ByteBuf, String, Long, Map<String, Long>>map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_LONG, 256), AttachmentSyncPredicate.targetOnly())
			.buildAndRegister(ElementalWeaponsMod.id("chronos_life"));
	public static long get(Player p, String k) { return p.getAttachedOrElse(DATA, Map.of()).getOrDefault(k, 0L); }
	public static void set(ServerPlayer p, String k, long v) {
		Map<String, Long> m = new HashMap<>(p.getAttachedOrElse(DATA, Map.of()));
		if (v == 0) m.remove(k); else m.put(k, v);
		p.setAttached(DATA, Map.copyOf(m));
	}
	/** 실제 시각(초). 온실과 축복은 이 시각을 씀 */
	public static long now() { return System.currentTimeMillis() / 1000; }
	public static long today() { return LocalDate.now(ZoneId.of("Asia/Seoul")).toEpochDay(); }

	// ---------------- 주고받기 ----------------
	/** 서버 → 클라: 장치 창 열기 */
	public record Open(int station, List<Integer> nums, List<String> lines) implements CustomPacketPayload {
		public static final Type<Open> TYPE = new Type<>(ElementalWeaponsMod.id("time_open"));
		public static final StreamCodec<ByteBuf, Open> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Open::station, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), Open::nums,
				ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(64)), Open::lines, Open::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}
	/** 클라 → 서버: 창에서 고른 것 */
	public record Act(int station, int a, int b) implements CustomPacketPayload {
		public static final Type<Act> TYPE = new Type<>(ElementalWeaponsMod.id("time_act"));
		public static final StreamCodec<ByteBuf, Act> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Act::station, ByteBufCodecs.VAR_INT, Act::a, ByteBufCodecs.VAR_INT, Act::b, Act::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public static BlockPos post(int i) { return new BlockPos(Chronos.CX + POST[i][0], Chronos.Y + POST[i][1], Chronos.CZ + POST[i][2]); }

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(Open.TYPE, Open.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Act.TYPE, Act.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Act.TYPE, (a, ctx) -> act(ctx.player(), a));
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			if (!(player instanceof ServerPlayer p) || !Chronos.done || p.level() != p.level().getServer().overworld()) return InteractionResult.PASS;
			BlockPos b = hit.getBlockPos();
			for (int i = 0; i < POST.length; i++) { BlockPos q = post(i); if (b.equals(q) || b.equals(q.above())) { if (hand == net.minecraft.world.InteractionHand.MAIN_HAND) open(p, i); return InteractionResult.SUCCESS; } }
			return InteractionResult.PASS;
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			int t = server.getTickCount();
			if (t % 40 == 13) for (ServerPlayer p : server.getPlayerList().getPlayers()) apply(p);
			if (Chronos.done && t % 5 == 1) for (ServerPlayer p : server.overworld().players()) if (!p.isSpectator() && Chronos.inside(p.getX(), p.getZ())) pieces((ServerLevel) p.level(), p, t);
			if (Chronos.done && t % 60 == 21) { Vec3 c = Vec3.atCenterOf(post(CLOCK)).add(0, 4.6, 0); if (server.overworld().getNearestPlayer(c.x, c.y, c.z, 40, false) != null) com.elementalweapons.skill.ChronoArts.face(server.overworld(), c, 1.5F, 0x74F2CE, 66, com.elementalweapons.skill.ChronoArts.STILL); }
			if (Chronos.done && t % 30 == 11) for (int i = 0; i < POST.length; i++) {
				Vec3 c = Vec3.atCenterOf(post(i)).add(0, 1.4, 0);
				if (server.overworld().getNearestPlayer(c.x, c.y, c.z, 30, false) != null) Fx.burst(server.overworld(), Fx.dust(Integer.parseInt(COLOR[i].substring(1), 16), 1.1F), c, 4, .35, .015);
			}
		});
		// 행운의 태엽: 시간의 몬스터가 파편을 하나 더
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> {
			if (!(e instanceof ElementalMob m) || m.def() == null || !ModMobs.TIME.contains(m.def()) || !(e.getKillCredit() instanceof ServerPlayer p) || !LegendGoods.timeHome(m.position())) return;
			if (p.getRandom().nextDouble() < value(p, 5)) m.spawnAtLocation((ServerLevel) p.level(), new ItemStack(shard()));
		});
		LegendGoods.initialize(); com.elementalweapons.world.EssenceDrops.initialize(); ClockEvents.initialize(); SkyRace.initialize(); HeartDefense.initialize(); IsleRest.initialize();
	}

	/** 받침돌 일곱 개 놓기 (이미 지어진 도시에도) */
	public static void build(ServerLevel l) {
		for (int i = 0; i < POST.length; i++) {
			BlockPos b = post(i); l.getChunk(b);
			l.setBlock(b, com.elementalweapons.world.sky.TownStates.of("chiseled_polished_blackstone"), 18);
			l.setBlock(b.above(), com.elementalweapons.world.sky.TownStates.of(TOP[i]), 18);
			for (int y = 2; y <= 3; y++) if (!l.isEmptyBlock(b.above(y))) l.setBlock(b.above(y), com.elementalweapons.world.sky.TownStates.of("air"), 18);
		}
	}
	public static void labels(java.util.function.Consumer<String[]> out) { for (int i = 0; i < POST.length; i++) out.accept(new String[]{"" + i, NAME[i], COLOR[i], SUB[i]}); }

	static Item shard() { return ModBlocks.item("time_shard"); }
	static Item dust() { return ModBlocks.item("element_dust"); }
	static int count(Player p, Item it) { int n = 0; for (int i = 0; i < p.getInventory().getContainerSize(); i++) { ItemStack s = p.getInventory().getItem(i); if (s.is(it)) n += s.getCount(); } return n; }
	static boolean take(ServerPlayer p, Item it, int n) {
		if (p.isCreative()) return true;
		if (count(p, it) < n) { say(p, new ItemStack(it).getHoverName().getString() + " " + n + "개가 필요합니다", ChatFormatting.RED); return false; }
		for (int i = 0; i < p.getInventory().getContainerSize() && n > 0; i++) { ItemStack s = p.getInventory().getItem(i); if (s.is(it)) { int k = Math.min(n, s.getCount()); s.shrink(k); n -= k; } }
		return true;
	}
	static void say(ServerPlayer p, String s, ChatFormatting c) { p.sendOverlayMessage(Component.literal(s).withStyle(c)); }
	static void reward(ServerPlayer p, String why, long xp, ItemStack... items) {
		if (xp > 0) ModGrowth.addXp(p, xp);
		String got = TrialTower.give(p, List.of(items));
		p.sendSystemMessage(Component.literal("⌛ " + why + (got.isEmpty() ? "" : ": " + got) + (xp > 0 ? (got.isEmpty() ? ": " : ", ") + "경험치 +" + xp : "")).withStyle(ChatFormatting.GOLD));
		Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.PLAYER_LEVELUP, .8F, 1.3F);
	}
	/** 지금 레벨에 맞춘 경험치 (다음 레벨까지 필요한 양의 k배) */
	static long xp(ServerPlayer p, double k) { return Math.max(60, Math.round(Growth.need(Math.min(Math.max(1, ModGrowth.get(p).level()), Growth.MAX_LEVEL - 1)) * k)); }

	public static void open(ServerPlayer p, int i) {
		List<Integer> n = new ArrayList<>(); List<String> s = new ArrayList<>();
		switch (i) {
			case STAR -> { n.add(sign()); n.add(p.getRandom().nextInt(1 << 20)); STARTED.put(p.getUUID(), p.level().getGameTime()); }
			case RACE -> SkyRace.info((ServerLevel) p.level(), n, s);
			case HEART -> HeartDefense.info((ServerLevel) p.level(), s);
			default -> { }
		}
		ServerPlayNetworking.send(p, new Open(i, n, s));
	}

	static void act(ServerPlayer p, Act a) {
		if (a.station == CARDS) { HeartDefense.pick(p, a.a); return; }
		if (a.station < 0 || a.station >= POST.length || !Chronos.done || p.level() != p.level().getServer().overworld() || !p.isAlive() || p.position().distanceToSqr(Vec3.atCenterOf(post(a.station))) > 10 * 10) return;
		switch (a.station) {
			case STAR -> stars(p, a.a);
			case GARDEN -> garden(p, a.a, a.b);
			case WORKSHOP -> engrave(p, a.a);
			case RACE -> SkyRace.start(p, a.a);
			case HEART -> HeartDefense.start(p);
			case CLOCK -> awaken(p);
			default -> { }
		}
	}

	// ---------------- 천문대: 별자리 ----------------
	public static final String[] SIGN = {"태엽 사자", "은빛 고래", "바람 매", "달 토끼"}, BLESS = {"공격력 +8%", "최대 체력 +12", "이동 속도 +10%", "공격 속도 +10%"};
	public static final int ROUNDS = 5;
	private static final Map<UUID, Long> STARTED = new HashMap<>();
	public static int sign() { return (int) Math.floorMod(today(), 4L); }
	static void stars(ServerPlayer p, int rounds) {
		Long t = STARTED.remove(p.getUUID());
		if (t == null || rounds < ROUNDS || p.level().getGameTime() - t < 200) return;   // 다섯 판을 하려면 적어도 10초
		boolean first = get(p, "starDay") != today();
		set(p, "starDay", today()); set(p, "bless", sign() + 1); set(p, "blessEnd", now() + 3600); apply(p);
		ServerLevel l = (ServerLevel) p.level();
		com.elementalweapons.spell.Vfx.circle(l, p.position().add(0, .1, 0), 4, 0xA8C8FF, 60, false); com.elementalweapons.spell.Vfx.beam(l, p.position(), p.position().add(0, 18, 0), 1.2F, 0xCFE0FF, 30, com.elementalweapons.spell.Vfx.GROW);
		if (first) reward(p, "별자리 '" + SIGN[sign()] + "' 완성! 한 시간 동안 " + BLESS[sign()], xp(p, .15), new ItemStack(shard(), 4), new ItemStack(ModItems.ENHANCE_STONE, 2));
		else p.sendSystemMessage(Component.literal("✦ 별의 축복을 다시 받았습니다: 한 시간 동안 " + BLESS[sign()]).withStyle(ChatFormatting.AQUA));
		Achieve.grant(p, "time/star");
	}

	// ---------------- 온실: 시간 작물 ----------------
	public static final int PLOTS = 4;
	public static final String[] CROP = {"모래시계꽃", "태엽 버섯", "영원의 장미"};
	/** 자라는 시간(분), 원소 가루 */
	public static final int[] GROW = {10, 60, 480}, SEED = {8, 12, 24};
	public static final String[] FRUIT = {"시간의 파편 2", "강화석 4 · 시간의 파편 3", "원소 정수 2 · 가호석 1 · 시간의 파편 8"};
	/** 남은 초 (0 = 거둘 수 있음, -1 = 빈 화분) */
	public static long left(Player p, int i) { long k = get(p, "crop" + i); return k == 0 ? -1 : Math.max(0, get(p, "due" + i) - now()); }
	static void garden(ServerPlayer p, int i, int seed) {
		if (i < 0 || i >= PLOTS) return;
		long left = left(p, i); ServerLevel l = (ServerLevel) p.level(); Vec3 c = Vec3.atCenterOf(post(GARDEN)).add(0, 1.2, 0);
		if (left < 0) {
			if (seed < 0 || seed > 2 || !take(p, dust(), SEED[seed])) return;
			set(p, "crop" + i, seed + 1); set(p, "due" + i, now() + GROW[seed] * 60L);
			Fx.burst(l, Fx.dust(0x9CF08A, 1.2F), c, 16, .5, .04); Fx.sound(l, c, SoundEvents.CROP_PLANTED, 1, 1);
		} else if (left == 0) {
			int k = (int) get(p, "crop" + i) - 1; set(p, "crop" + i, 0); set(p, "due" + i, 0);
			ItemStack[] get = switch (k) { case 0 -> new ItemStack[]{new ItemStack(shard(), 2)}; case 1 -> new ItemStack[]{new ItemStack(ModItems.ENHANCE_STONE, 4), new ItemStack(shard(), 3)};
				default -> new ItemStack[]{new ItemStack(ModItems.ELEMENT_ESSENCE, 2), new ItemStack(ModItems.BLESS_STONE), new ItemStack(shard(), 8)}; };
			reward(p, CROP[k] + "을(를) 거두었습니다".replace("을(를)", k == 1 ? "을" : "를").replace("모래시계꽃를", "모래시계꽃을"), xp(p, new double[]{.02, .06, .2}[k]), get);
			Fx.burst(l, Fx.dust(0xFFE08A, 1.5F), c, 24, .6, .08); Achieve.grant(p, "time/garden");
		} else if (get(p, "crop" + i) > 1 && take(p, shard(), 1)) {   // 파편 하나로 15분 앞당김
			set(p, "due" + i, get(p, "due" + i) - 900); Fx.burst(l, Fx.dust(0x8FE8FF, 1.2F), c, 16, .5, .04); Fx.sound(l, c, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.4F);
		}
	}

	// ---------------- 톱니 공방: 태엽 각인 ----------------
	public static final int MAX = 10;
	public static final String[] TRACK = {"힘의 태엽", "생명의 태엽", "방패 태엽", "잰걸음 태엽", "연격 태엽", "행운의 태엽"};
	public static final String[] EFFECT = {"공격력 +%s%%", "최대 체력 +%s", "방어 +%s", "이동 속도 +%s%%", "공격 속도 +%s%%", "시간 몬스터가 파편을 더 줄 확률 %s%%"};
	public static final double[] STEP = {1, 2, 1, .6, .8, 5};
	public static int cost(int lv) { return 2 + lv * 2; }
	public static double value(Player p, int i) { double v = get(p, "eng" + i) * STEP[i]; return i == 1 || i == 2 ? v : v / 100; }
	static void engrave(ServerPlayer p, int i) {
		if (i < 0 || i >= 6) return;
		int lv = (int) get(p, "eng" + i);
		if (lv >= MAX || !take(p, shard(), cost(lv))) return;
		set(p, "eng" + i, lv + 1); apply(p);
		ServerLevel l = (ServerLevel) p.level();
		com.elementalweapons.spell.Vfx.circle(l, p.position().add(0, .1, 0), 2.4F, 0xFFB060, 40, false); Fx.burst(l, Fx.dust(0xFFB060, 1.4F), p.position().add(0, 1, 0), 26, .5, .08);
		Fx.sound(l, p.position(), SoundEvents.ANVIL_USE, .7F, 1.3F); Fx.sound(l, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1, .8F + lv * .08F);
		if (lv + 1 == MAX) { Achieve.grant(p, "time/engrave"); p.sendSystemMessage(Component.literal("⚙ " + TRACK[i] + " 각인을 끝까지 새겼습니다!").withStyle(ChatFormatting.GOLD)); }
	}

	/** 각인과 별의 축복을 능력치에 반영 */
	public static void apply(Player p) {
		int b = get(p, "blessEnd") > now() ? (int) get(p, "bless") - 1 : -1;
		var mul = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL; var base = AttributeModifier.Operation.ADD_MULTIPLIED_BASE; var add = AttributeModifier.Operation.ADD_VALUE;
		mod(p, Attributes.ATTACK_DAMAGE, "attack", value(p, 0) + (b == 0 ? .08 : 0), mul); mod(p, Attributes.MAX_HEALTH, "health", value(p, 1) + (b == 1 ? 12 : 0), add);
		mod(p, Attributes.ARMOR, "armor", value(p, 2), add); mod(p, Attributes.MOVEMENT_SPEED, "speed", value(p, 3) + (b == 2 ? .1 : 0), base); mod(p, Attributes.ATTACK_SPEED, "attack_speed", value(p, 4) + (b == 3 ? .1 : 0), base);
	}
	static void mod(net.minecraft.world.entity.LivingEntity p, Holder<Attribute> a, String id, double v, AttributeModifier.Operation op) {
		var i = p.getAttribute(a); if (i == null) return;
		var key = ElementalWeaponsMod.id("chronos_" + id); var cur = i.getModifier(key);
		if (v == 0) { if (cur != null) i.removeModifier(key); } else if (cur == null || cur.amount() != v) i.addOrUpdateTransientModifier(new AttributeModifier(key, v, op));
	}

	// ---------------- 멈춘 시계: 레전더리 직업 시간술사 ----------------
	public static final int WAKE = 12;
	/** 시간술사를 고를 수 있는지 (한 번 열면 모든 캐릭터에 열림) */
	public static boolean chrono(Player p) { return get(p, "chronomancer") != 0; }
	/** 용제를 고를 수 있는지 (용의 무덤의 수호룡을 쓰러뜨리면 모든 캐릭터에 열림) */
	public static boolean dragon(Player p) { return get(p, "dragonlord") != 0; }
	/** 공간술사를 고를 수 있는지 (토포스의 파수자를 쓰러뜨리면 모든 캐릭터에 열림) */
	public static boolean space(Player p) { return get(p, "spatialist") != 0; }
	/** 시공술사가 된 적이 있는 캐릭터인지 (두 캐릭터를 합쳐야만 켜짐, 이 캐릭터에만) */
	public static boolean aeon(Player p) { return get(p, "aeonist") != 0; }
	public static boolean open(Player p, com.elementalweapons.item.PlayerClass c) { return !c.special() || (c == com.elementalweapons.item.PlayerClass.DRAGONLORD ? dragon(p) : c == com.elementalweapons.item.PlayerClass.SPATIALIST ? space(p) : c == com.elementalweapons.item.PlayerClass.AEONIST ? aeon(p) : chrono(p)); }
	static void awaken(ServerPlayer p) {
		if (chrono(p) || !take(p, shard(), WAKE)) return;
		set(p, "chronomancer", 1); Achieve.grant(p, "time/chronomancer");
		ServerLevel l = (ServerLevel) p.level(); Vec3 c = Vec3.atCenterOf(post(CLOCK));
		com.elementalweapons.skill.ChronoArts.face(l, c.add(0, 4.6, 0), 2.6F, 0x74F2CE, 70, 0); com.elementalweapons.skill.ChronoArts.face(l, c.add(0, -.4, 0), 6, 0xFFC860, 60, com.elementalweapons.skill.ChronoArts.FLAT);
		com.elementalweapons.spell.Vfx.beam(l, c, c.add(0, 24, 0), 1.4F, 0x74F2CE, 40, com.elementalweapons.spell.Vfx.GROW);
		Fx.sound(l, c, SoundEvents.BELL_BLOCK, 2, .6F); Fx.sound(l, c, SoundEvents.BEACON_ACTIVATE, 1.4F, 1.4F); Fx.sound(l, c, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
		p.sendSystemMessage(Component.literal("⌛ 멈춘 시계가 다시 움직입니다! 레전더리 직업 「시간술사」가 열렸습니다.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		p.sendSystemMessage(Component.literal(ModGrowth.get(p).cls() > 0 ? "이미 직업이 있다면 운명의 현자에게 초기화를 받은 뒤 다시 전직할 때 고를 수 있어요. (새 캐릭터도 가능)" : "10레벨 전직 때 고를 수 있어요.").withStyle(ChatFormatting.GRAY));
	}

	// ---------------- 도서관: 열두 시각의 조각 ----------------
	private static final int TOPY = 9999;
	/** 도시 중심 기준 자리. TOPY = 그 자리의 가장 높은 곳 */
	public static final int[][] PIECE = {{0, TOPY, 28}, {36, TOPY, -36}, {-36, TOPY, -36}, {36, TOPY, 36}, {-36, TOPY, 36}, {-8, 109, 2}, {0, Chronos.CAVE + 2, -48}, {0, TOPY, -115}, {-108, 15, 29}, {0, TOPY, 180}, {65, 0, 27}, {0, TOPY, 0}};
	public static final String[] HINT = {"시간의 문, 금빛 고리 꼭대기", "별을 보는 둥근 지붕 위", "꽃이 가득한 유리 지붕 위", "뜨거운 톱니 공방의 지붕", "책 냄새 나는 지붕 위", "종이 울리는 높은 방", "땅속, 용암 다리를 건너 북쪽 끝",
			"북쪽 성문 위", "서쪽 성벽 위를 걷다 만나는 탑", "용이 내려앉는 둥근 돌판", "동쪽으로 흐르는 시간의 강 속", "가장 높은 바늘 끝"};
	public static final String[] STORY = {"처음, 하늘 끝에는 바람과 고요뿐이었다. 사람들은 하루가 언제 끝나는지 몰랐다.", "별지기 라온이 별의 걸음을 세어 첫 시계를 그렸다.", "정원사 미르는 시계 소리를 들려주면 꽃이 제때 핀다는 것을 알아냈다.", "대장장이들은 구리를 두드려 산만 한 톱니를 만들었다.",
			"기록관은 모든 하루를 책에 적었다. 책이 늘수록 도시도 자랐다.", "종이 처음 울린 날, 흩어져 살던 이들이 모두 광장으로 모였다.", "땅속 깊은 곳에 태엽 심장이 놓였다. 도시는 스스로 숨 쉬기 시작했다.", "기사단장 에스카펠은 북문에서 맹세했다. '한순간도 잃지 않겠다.'",
			"그러나 누군가 시간을 멈추고 싶어 했다. 가장 행복한 하루에 영원히 머물기 위해.", "마지막 용이 떠나며 경고했다. 멈춘 시간은 반드시 부서진다고.", "강물이 거꾸로 흐르던 밤, 거신 크로노가 눈을 떴다.", "멈춘 바늘을 다시 돌린 것은 영웅이 아니라, 늦게 도착한 한 여행자였다. 바로 당신이다."};
	private static final Map<Integer, Vec3> SPOT = new HashMap<>();
	static Vec3 spot(ServerLevel l, int i) {
		int[] q = PIECE[i]; int x = Chronos.CX + q[0], z = Chronos.CZ + q[2];
		if (q[1] != TOPY) return new Vec3(x + .5, Chronos.Y + q[1] + .6, z + .5);
		return l.hasChunkAt(new BlockPos(x, 0, z)) ? new Vec3(x + .5, l.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + 1.2, z + .5) : null;
	}
	private static void pieces(ServerLevel l, ServerPlayer p, int t) {
		long have = get(p, "hours");
		if (have == 4095) return;
		for (int i = 0; i < 12; i++) {
			if ((have >> i & 1) != 0) continue;
			int[] q = PIECE[i]; double dx = p.getX() - Chronos.CX - q[0], dz = p.getZ() - Chronos.CZ - q[2];
			if (dx * dx + dz * dz > 50 * 50) continue;
			Vec3 c = spot(l, i); if (c == null) continue;
			double d = c.distanceTo(p.position().add(0, 1, 0));
			if (d > 60) continue;
			double a = t * .09;
			for (int k = 0; k < 3; k++) Fx.at(l, Fx.dust(k == 0 ? 0xFFD37A : 0xE8C8FF, 1.5F), c.add(Math.cos(a + k * 2.1) * .5, Math.sin(a * 1.3 + k) * .25, Math.sin(a + k * 2.1) * .5));
			if (t % 20 == 1) com.elementalweapons.spell.Vfx.sun(l, c, .55F, 0xFFD98A, 22);
			if (d < 2.6) found(p, i);
		}
	}
	public static void found(ServerPlayer p, int i) {
		long have = get(p, "hours") | 1L << i; set(p, "hours", have); int n = Long.bitCount(have);
		ServerLevel l = (ServerLevel) p.level();
		Fx.burst(l, Fx.dust(0xFFD37A, 1.6F), p.position().add(0, 1, 0), 40, .6, .1); Fx.sound(l, p.position(), SoundEvents.BELL_BLOCK, 1, .8F + i * .06F);
		p.sendSystemMessage(Component.literal("「" + (i + 1) + "시의 조각」 ").withStyle(ChatFormatting.GOLD).append(Component.literal(STORY[i]).withStyle(ChatFormatting.WHITE)).append(Component.literal(" (" + n + "/12)").withStyle(ChatFormatting.GRAY)));
		if (n < 12) reward(p, "시각의 조각을 찾았습니다", xp(p, .08), new ItemStack(shard(), 3));
		else { reward(p, "열두 시각의 조각을 모두 찾았습니다!", xp(p, 1), new ItemStack(shard(), 30), new ItemStack(ModItems.BLESS_STONE, 3), new ItemStack(ModItems.ELEMENT_ESSENCE, 5)); Achieve.grant(p, "time/hours"); }
	}

	// ---------------- 점검 ----------------
	public static String trial(ServerLevel l, ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); Map<String, Long> keep = p.getAttachedOrElse(DATA, Map.of());
		p.setAttached(DATA, Map.of()); p.getInventory().clearContent();
		// 온실
		garden(p, 0, 0); if (left(p, 0) != -1) bad.append(" 공짜씨앗");
		p.getInventory().add(new ItemStack(dust(), 64)); garden(p, 0, 2); if (left(p, 0) <= 0 || count(p, dust()) != 40) bad.append(" 심기");
		p.getInventory().add(new ItemStack(shard(), 1)); long due = get(p, "due0"); garden(p, 0, 0); if (get(p, "due0") != due - 900 || count(p, shard()) != 0) bad.append(" 앞당기기");
		set(p, "due0", 1); garden(p, 0, 0); if (left(p, 0) != -1 || count(p, shard()) != 8) bad.append(" 거두기");
		// 각인
		p.getInventory().add(new ItemStack(shard(), 64)); p.getInventory().add(new ItemStack(shard(), 64)); double hp = p.getMaxHealth();
		for (int i = 0; i < 12; i++) engrave(p, 1);
		if (get(p, "eng1") != MAX || Math.abs(p.getMaxHealth() - hp - 20) > .01) bad.append(" 각인").append(get(p, "eng1")).append('/').append(p.getMaxHealth() - hp);
		// 별자리
		stars(p, 5); if (get(p, "bless") != 0) bad.append(" 별 그냥받음");
		STARTED.put(p.getUUID(), l.getGameTime() - 400); stars(p, 5); if (get(p, "bless") != sign() + 1) bad.append(" 별");
		// 조각
		for (int i = 0; i < 12; i++) found(p, i);
		if (get(p, "hours") != 4095) bad.append(" 조각");
		// 멈춘 시계
		p.getInventory().clearContent(); awaken(p); if (chrono(p)) bad.append(" 공짜시계"); p.getInventory().add(new ItemStack(shard(), WAKE)); awaken(p); if (!chrono(p) || count(p, shard()) != 0) bad.append(" 시계");
		p.setAttached(DATA, keep); apply(p); p.getInventory().clearContent();
		return bad + HeartDefense.trial(l, p) + SkyRace.trial(l, p) + ClockEvents.trial(l, p);
	}
}
