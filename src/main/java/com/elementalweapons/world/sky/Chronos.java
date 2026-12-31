package com.elementalweapons.world.sky;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.mob.ElementalMob;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.spell.Fx;

/**
 * 하늘 끝의 시계 도시 '크로노스' — 원소의 심연 반대편, 아주 먼 하늘에 떠 있음.
 *  · 서버가 켜져 있는 동안 뒤에서 조금씩 지어 넣음 (한 번만, 지금 세계에도 생김)
 *  · 오가는 길: 천공성 7층 동쪽 길 끝의 '시간의 문' ↔ 크로노스 광장, 또는 용
 *  · 대시계탑의 바늘은 게임 속 시각을 가리킴. 탑 1층의 톱니 승강기로 종루와 지하 기관실을 오감
 *  · 성벽 밖 들판과 지하 기관실에는 시간의 몬스터, 광맥에서는 시간의 파편
 */
public final class Chronos {
	private Chronos() {}

	public static final int Y = 170, CAVE = ChronosDesign.CAVE_Y, CX, CZ;
	static {
		double a = Math.atan2(SkyLayout.ABYSS_Z, SkyLayout.ABYSS_X) + Math.PI;
		CX = (int) Math.round(Math.cos(a) * 2960 / 16) * 16 + 8;   // 구획이 청크와 맞도록
		CZ = (int) Math.round(Math.sin(a) * 2960 / 16) * 16 + 8;
	}
	private static final int VERSION = 1;
	public static final AttachmentType<Integer> BUILT = AttachmentRegistry.<Integer>builder()
			.persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("chronos_built"));
	private static final AttachmentType<Integer> GATE_BUILT = AttachmentRegistry.<Integer>builder()
			.persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("chronos_gate"));

	/** 놀이 장치(별자리·온실·각인·도서관·경주·심장)를 놓았는지 */
	private static final int LIFE_VERSION = 2;   // 2: 멈춘 시계
	private static final AttachmentType<Integer> LIFE_BUILT = AttachmentRegistry.<Integer>builder()
			.persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("chronos_life_built"));

	/** 천공성 7층 동쪽 길 끝 */
	public static final BlockPos HOME_GATE = new BlockPos(28, Annex.Y7, 0);
	public static final Vec3 ARRIVE = new Vec3(CX + 0.5, Y + 1, CZ + 22.5);
	public static final BlockPos ALTAR = new BlockPos(CX, Y + 2, CZ);
	public static final List<Capital.Npc> NPCS = new ArrayList<>();
	static {
		String[] t = {"merchant", "blacksmith", "alchemist", "enchanter"};
		for (int i = 0; i < 4; i++) NPCS.add(new Capital.Npc(t[i], at(ChronosDesign.SHOPS[i][0], 1, ChronosDesign.SHOPS[i][1])));
	}
	/** 용 발판 (설계가 끝나면 정해짐) */
	public static BlockPos pad;
	public static volatile boolean done;

	/** 지을 섬 하나: 설계도와 놓을 자리 */
	record Site(IsleKit kit, int dx, int dy, int dz, int index) {}
	static final java.util.concurrent.ConcurrentLinkedQueue<Site> SITES = new java.util.concurrent.ConcurrentLinkedQueue<>();
	private static volatile Site design;
	private static volatile List<int[]> ores = List.of();
	private static ArrayDeque<int[]> queue;
	private static int total;
	/** 시험용: 한 번에 짓는 청크 수 (0이면 보통 속도) */
	public static int RUSH;

	private static BlockPos at(int x, int y, int z) { return new BlockPos(CX + x, Y + y, CZ + z); }
	/** 크로노스 섬 안인지 */
	public static boolean inside(double x, double z) { return main(x, z) || isle(x, z) >= 0; }
	/** 가운데 시계 도시 섬 */
	public static boolean main(double x, double z) { return Math.hypot(x - CX, z - CZ) < ChronosDesign.R + 30; }
	/** 테마 섬 번호 (0 에오스, 1 헤스페리아, 2 닉스), 아니면 -1 */
	public static int isle(double x, double z) { for (int i = 0; i < 3; i++) if (Math.hypot(x - CX - ThemeIsle.AT[i][0], z - CZ - ThemeIsle.AT[i][2]) < 143) return i; return -1; }
	public static final String[] ISLE_KO = {"새벽 마을 에오스", "황혼 마을 헤스페리아", "자정 마을 닉스"}, ISLE_COLOR = {"#FFB7D0", "#FFB060", "#C9A6FF"};
	private static final String[] ISLE_SUB = {"해가 가장 먼저 닿는 곳", "저물녘에 멈춘 단풍 마을", "초승달이 지지 않는 밤"};
	private static final int ISLE_VERSION = 1;
	private static final AttachmentType<Integer> ISLES_BUILT = AttachmentRegistry.<Integer>builder()
			.persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("chronos_isles"));
	/** 테마 섬 셋이 다 지어졌는지 */
	public static volatile boolean isles;
	/** 테마 섬 i의 (a, d) 자리 → 세계 좌표 */
	public static BlockPos onIsle(int i, int a, int y, int d) { int[] q = ThemeIsle.spot(i, a, d); return at(ThemeIsle.AT[i][0] + q[0], ThemeIsle.AT[i][1] + y, ThemeIsle.AT[i][2] + q[1]); }
	public static final List<Capital.Npc> ISLE_NPCS = new ArrayList<>();
	static { for (int i = 0; i < 3; i++) for (int k = 0; k < 2; k++) ISLE_NPCS.add(new Capital.Npc(k == 0 ? "merchant" : "blacksmith", onIsle(i, ThemeIsle.STALL[k][0], 1, ThemeIsle.STALL[k][1]))); }
	/** 가게 주인은 자기 마을 광장을 봄 */
	static double facing(BlockPos p) { int i = isle(p.getX(), p.getZ()), x = CX + (i < 0 ? 0 : ThemeIsle.AT[i][0]), z = CZ + (i < 0 ? 0 : ThemeIsle.AT[i][2]); return Math.atan2(p.getX() - x, z - p.getZ()); }
	public static boolean isKeeper(BlockPos post) { return post != null && inside(post.getX(), post.getZ()); }
	public static int percent() { return done ? 100 : total == 0 || queue == null ? 0 : 100 - queue.size() * 100 / total; }

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ServerLevel ow = server.overworld();
			done = false; isles = false; design = null; SITES.clear(); queue = null; pad = null; ores = List.of();
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) return;
			boolean built = ow.getAttachedOrElse(BUILT, 0) >= VERSION;
			boolean had = ow.getAttachedOrElse(ISLES_BUILT, 0) >= ISLE_VERSION;
			done = built; isles = had;
			Thread t = new Thread(() -> {
				long t0 = System.nanoTime();
				try {
					ChronosDesign d = new ChronosDesign(); d.build();
					pad = at(0, d.g(0, 180) + 1, 180);
					List<int[]> all = new ArrayList<>(d.ores);
					if (!built) SITES.add(new Site(d, 0, 0, 0, -1));
					for (int i = 0; i < 3; i++) {
						ThemeIsle v = new ThemeIsle(i, d::g); v.build(); int[] c = ThemeIsle.AT[i];
						for (int[] o : v.ores) all.add(new int[]{o[0] + c[0], o[1] + c[1], o[2] + c[2]});
						if (!had) SITES.add(new Site(v, c[0], c[1], c[2], i));
					}
					ores = List.copyOf(all);
					ElementalWeaponsMod.LOGGER.info("[CHRONOS] 설계 준비 {}ms (광맥 {}곳)", (System.nanoTime() - t0) / 1_000_000, d.ores.size());
					if (!TownModel.UNKNOWN.isEmpty()) ElementalWeaponsMod.LOGGER.warn("[CHRONOS] 모르는 블록 {}", TownModel.UNKNOWN);
				} catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[CHRONOS] 설계 오류", e); }
			}, "elementalweapons-chronos");
			t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel ow = server.overworld();
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) return;
			int t = server.getTickCount();
			try {
				if (design == null) design = SITES.poll();
				if (design != null) for (int i = 0; i < Math.max(1, RUSH) && design != null; i++) if (RUSH > 0 || t % 4 == 1) step(ow);
				if (t % 40 == 29 && Annex.done) homeGate(ow);
				if (t % 4 == 2) portals(ow, t);
				if (!done) return;
				if (t % 100 == 41 && ow.getAttachedOrElse(LIFE_BUILT, 0) < LIFE_VERSION && ow.getNearestPlayer(CX, Y, CZ, 300, false) != null) { com.elementalweapons.chronos.TimeLife.build(ow); ow.setAttached(LIFE_BUILT, LIFE_VERSION); }
				if (t % 5 == 3) lifts(ow);
				if (t % 100 == 77) labels(server, ow);
				if (t % 20 == 9) hands(ow);
				if (t % 40 == 27) for (ServerPlayer p : ow.players()) if (!p.isSpectator()) spawn(ow, p);
				if (t % 6000 == 3333) regrow(ow);
			} catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[CHRONOS] 오류", e); }
		});
	}

	// ---------------- 짓기 ----------------
	private static void step(ServerLevel ow) {
		Site site = design; IsleKit d = site.kit;
		if (queue == null) {
			queue = new ArrayDeque<>();
			List<int[]> all = new ArrayList<>();
			for (int x = -d.HALF; x < d.HALF; x += 16) for (int z = -d.HALF; z < d.HALF; z += 16) if (d.any(x, z)) all.add(new int[]{x, z});
			all.sort(java.util.Comparator.comparingDouble(c -> Math.hypot(c[0] + 8, c[1] + 8)));
			queue.addAll(all); total = all.size();
			ElementalWeaponsMod.LOGGER.info("[CHRONOS] 짓기 시작 (청크 {}개)", total);
		}
		int[] c = queue.poll();
		if (c != null) {
			int X = CX + site.dx, H = Y + site.dy, Z = CZ + site.dz;
			ow.getChunk(X + c[0] >> 4, Z + c[1] >> 4);
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
			d.chunk(c[0], c[1], (x, y, z, s) -> { p.set(X + x, H + y, Z + z); if (!s.isAir() || !ow.isEmptyBlock(p)) ow.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE); });
		}
		if (queue.isEmpty()) {
			design = null; queue = null;
			if (site.index >= 0) { islesDone(ow, site.index); return; }
			ow.setAttached(BUILT, VERSION);
			done = true;
			ElementalWeaponsMod.LOGGER.info("[CHRONOS] 크로노스 완성");
			for (ServerPlayer p : ow.players()) p.sendSystemMessage(Component.literal("⌛ 하늘 끝에 시계 도시 '크로노스'가 나타났습니다. 천공성 7층 동쪽 '시간의 문'으로 갈 수 있어요.").withStyle(ChatFormatting.GOLD));
		}
	}

	private static void islesDone(ServerLevel ow, int i) {
		ElementalWeaponsMod.LOGGER.info("[CHRONOS] 테마 섬 {} 완성", i);
		if (i < 2) return;
		// 시계 도시 광장에 세 섬으로 가는 발판
		for (int k = 0; k < 3; k++) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
			BlockPos p = at(LIFT[4 + k * 2][0] + a, 0, LIFT[4 + k * 2][2] + b); ow.getChunk(p);
			ow.setBlock(p, TownModel.st(a == 0 && b == 0 ? new String[]{"ochre_froglight", "shroomlight", "pearlescent_froglight"}[k] : a == 0 || b == 0 ? "gold_block" : "waxed_cut_copper"), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			for (int y = 1; y <= 2; y++) if (!ow.isEmptyBlock(p.above(y))) ow.setBlock(p.above(y), TownModel.st("air"), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
		ow.setAttached(ISLES_BUILT, ISLE_VERSION); isles = true;
		for (ServerPlayer p : ow.players()) p.sendSystemMessage(Component.literal("⌛ 크로노스에 새벽 마을 '에오스', 황혼 마을 '헤스페리아', 자정 마을 '닉스'가 이어졌습니다. 성문 밖 다리를 건너거나 광장의 발판을 밟아 보세요.").withStyle(ChatFormatting.GOLD));
	}

	private static void homeGate(ServerLevel ow) {
		if (ow.getAttachedOrElse(GATE_BUILT, 0) >= VERSION || !ow.isLoaded(HOME_GATE) || !ow.isLoaded(HOME_GATE.offset(2, 0, 7)) || !ow.isLoaded(HOME_GATE.offset(-2, 0, -7))) return;
		for (int y = 1; y <= 11; y++) for (int z = -6; z <= 6; z++) for (int x = -1; x <= 1; x++) if (Math.hypot(z, y - 5) < 6.4) ow.setBlock(HOME_GATE.offset(x, y, z), TownModel.st("air"), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		ChronosDesign.portal((x, y, z, s) -> ow.setBlock(new BlockPos(x, y, z), TownModel.st(s), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE), HOME_GATE.getX(), HOME_GATE.getY(), HOME_GATE.getZ(), true);
		ow.setAttached(GATE_BUILT, VERSION);
	}

	// ---------------- 시간의 문 ----------------
	private static final Map<UUID, Long> COOL = new HashMap<>();

	private static void portals(ServerLevel ow, int t) {
		Vec3 home = Vec3.atBottomCenterOf(HOME_GATE).add(0, 5.5, 0), far = new Vec3(CX + .5, Y + 5.5, CZ + 28.5);
		if (ow.getAttachedOrElse(GATE_BUILT, 0) >= VERSION) swirl(ow, home, true, t);
		if (done) swirl(ow, far, false, t);
		long now = ow.getGameTime();
		for (ServerPlayer p : ow.players()) {
			if (p.isSpectator() || !p.isAlive() || COOL.getOrDefault(p.getUUID(), 0L) > now) continue;
			if (Math.abs(p.getX() - home.x) < 1 && Math.abs(p.getZ() - home.z) < 4 && Math.abs(p.getY() - home.y) < 5.6) { COOL.put(p.getUUID(), now + 60); enter(p); }
			else if (done && Math.abs(p.getZ() - far.z) < 1 && Math.abs(p.getX() - far.x) < 4 && Math.abs(p.getY() - far.y) < 5.6) { COOL.put(p.getUUID(), now + 60); go(p, new Vec3(HOME_GATE.getX() - 4.5, Annex.Y7 + 1, .5), 90); }
		}
	}
	private static void swirl(ServerLevel l, Vec3 c, boolean alongX, int t) {
		if (l.getNearestPlayer(c.x, c.y, c.z, 48, false) == null) return;
		for (int k = 0; k < 21; k++) {   // 세 갈래 소용돌이
			double r = 4.3 - (t * .04 + k / 3 * .62) % 4.3, a = t * .06 + k % 3 * Math.PI * 2 / 3, x = Math.cos(a + r) * r, y = Math.sin(a + r) * r;
			Fx.at(l, Fx.dust(k % 3 == 0 ? 0xFFD37A : 0x8FE8FF, (float) (1.2 + r * .35)), alongX ? c.add(0, y, x) : c.add(x, y, 0));
		}
		if (t % 20 == 2) Fx.burst(l, com.elementalweapons.fx.P.END_ROD, c, 6, 2, .02);
		if (t % 48 == 2) com.elementalweapons.spell.Vfx.circle(l, c, 3.9F, 0x6FD8FF, 66, true);   // 문 안에 도는 시계 마법진
		if (t % 48 == 26) com.elementalweapons.spell.Vfx.circle(l, c, 2.2F, 0xFFC860, 66, true);
	}
	/** 시간의 문을 지나 크로노스로 */
	public static void enter(ServerPlayer p) {
		if (!done) { p.sendOverlayMessage(Component.literal("⌛ 시간의 문이 아직 이어지는 중입니다… " + percent() + "%").withStyle(ChatFormatting.GOLD)); return; }
		go(p, ARRIVE, 180);
		com.elementalweapons.growth.Achieve.grant(p, "time/root", "start"); com.elementalweapons.growth.Achieve.grant(p, "time/arrive");
		p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("하늘 끝, 멈춘 시간의 도시").withStyle(ChatFormatting.GRAY)));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("⌛ 크로노스").withStyle(s -> s.withColor(0xFFD37A).withBold(true))));
	}
	private static void go(ServerPlayer p, Vec3 to, float yaw) {
		ServerLevel l = (ServerLevel) p.level();
		if (p.isPassenger()) p.stopRiding();
		Fx.burst(l, Fx.dust(0x8FE8FF, 1.4F), p.position().add(0, 1, 0), 30, .6, .08);
		p.teleportTo(to.x, to.y, to.z); p.setYRot(yaw); p.setYHeadRot(yaw); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance();
		p.connection.teleport(to.x, to.y, to.z, yaw, 0);
		Fx.sound(l, to, SoundEvents.ENDERMAN_TELEPORT, .8F, 1.4F); Fx.sound(l, to, SoundEvents.BELL_BLOCK, 1F, .6F);
		Fx.burst(l, Fx.dust(0xFFD37A, 1.4F), to.add(0, 1, 0), 30, .6, .08);
	}

	// ---------------- 톱니 승강기 ----------------
	private static final int[][] LIFT = {{-8, 0, -8, 1}, {-8, ChronosDesign.BELFRY - 1, -6, 0}, {8, 0, -8, 3}, {8, ChronosDesign.CAVE_Y, 30, 2},
			{28, 0, -7, 5}, pad(0, 4), {-28, 0, 7, 7}, pad(1, 6), {7, 0, -28, 9}, pad(2, 8)};
	private static int[] pad(int i, int to) { int[] q = ThemeIsle.spot(i, ThemeIsle.PAD[0], ThemeIsle.PAD[1]); return new int[]{ThemeIsle.AT[i][0] + q[0], ThemeIsle.AT[i][1], ThemeIsle.AT[i][2] + q[1], to}; }
	private static final String[] LIFT_KO = {"종루", "1층", "지하 태엽 기관실", "1층", "새벽 마을 에오스", "크로노스 광장", "황혼 마을 헤스페리아", "크로노스 광장", "자정 마을 닉스", "크로노스 광장"};
	private static final Map<UUID, int[]> ON = new HashMap<>();

	private static void lifts(ServerLevel ow) {
		for (ServerPlayer p : ow.players()) {
			int on = -1;
			if (inside(p.getX(), p.getZ()) && p.onGround()) for (int i = 0; i < (isles ? LIFT.length : 4); i++) if (Math.abs(p.getX() - CX - LIFT[i][0] - .5) < 1.5 && Math.abs(p.getZ() - CZ - LIFT[i][2] - .5) < 1.5 && Math.abs(p.getY() - Y - LIFT[i][1] - 1) < .6) on = i;
			int[] s = ON.get(p.getUUID());
			if (on < 0) { if (s != null) ON.remove(p.getUUID()); continue; }
			if (s == null || s[0] != on) { ON.put(p.getUUID(), s = new int[]{on, s == null ? 0 : -999}); }   // 막 도착한 발판에서는 다시 떠나지 않음
			if (++s[1] == 1) p.sendOverlayMessage(Component.literal("⚙ 톱니 승강기 → " + LIFT_KO[on]).withStyle(ChatFormatting.GOLD));
			if (s[1] < 5) continue;
			int[] to = LIFT[LIFT[on][3]];
			s[0] = LIFT[on][3]; s[1] = -999;
			go(p, new Vec3(CX + to[0] + .5, Y + to[1] + 1, CZ + to[2] + .5), p.getYRot());
		}
	}

	// ---------------- 이름표 ----------------
	private static void labels(MinecraftServer server, ServerLevel ow) {
		BossGate.label(server, ow, HOME_GATE.offset(0, 13, 0), "ew_label_chronos", "⌛ 시간의 문", "#FFD37A", "하늘 끝의 시계 도시 '크로노스'");
		if (isles) for (int i = 0; i < 3; i++) {
			BlockPos c = onIsle(i, 0, 0, 0); if (ow.getNearestPlayer(c.getX(), c.getY(), c.getZ(), 200, false) == null) continue;
			BossGate.label(server, ow, onIsle(i, 0, 20, 65), "ew_label_isle_g" + i, ISLE_KO[i], ISLE_COLOR[i], ISLE_SUB[i]);
			BossGate.label(server, ow, onIsle(i, 0, 9, 0), "ew_label_isle_r" + i, com.elementalweapons.chronos.IsleRest.NAME[i], ISLE_COLOR[i], com.elementalweapons.chronos.IsleRest.SUB[i]);
			BossGate.label(server, ow, onIsle(i, ThemeIsle.PAD[0], 4, ThemeIsle.PAD[1]), "ew_label_isle_p" + i, "⌛ 크로노스 광장으로", "#8FE8FF", "발판에 서 있으면 이동");
			for (int k = 0; k < 2; k++) BossGate.label(server, ow, onIsle(i, ThemeIsle.STALL[k][0], 8, ThemeIsle.STALL[k][1]), "ew_label_isle_s" + i + k, com.elementalweapons.chronos.IsleRest.SHOP[i][k], ISLE_COLOR[i], k == 0 ? "시간의 파편으로 특산품 바꾸기" : "장비 · 강화 재료");
		}
		if (ow.getNearestPlayer(CX, Y, CZ, 260, false) == null) return;
		if (isles) for (int i = 0; i < 3; i++) BossGate.label(server, ow, at(LIFT[4 + i * 2][0], 4, LIFT[4 + i * 2][2]), "ew_label_chr_i" + i, "⌛ " + ISLE_KO[i], ISLE_COLOR[i], "발판에 서 있으면 이동");
		BossGate.label(server, ow, at(0, 13, 28), "ew_label_chr_gate", "⌛ 천공성으로", "#8FE8FF", "문을 지나면 천공성 7층");
		BossGate.label(server, ow, ALTAR.offset(0, 4, 0), "ew_label_chr_tower", "⚔ 시련의 탑", "#FFD37A", "가운데 돌을 우클릭: 도전 · 30층");
		BossGate.label(server, ow, at(-8, 4, -8), "ew_label_chr_l1", "▲ 종루", "#8FE8FF", "발판에 서 있으면 올라감");
		BossGate.label(server, ow, at(8, 4, -8), "ew_label_chr_l2", "▼ 태엽 기관실", "#FF9A5A", "시간의 파편 광맥 · 몬스터");
		com.elementalweapons.chronos.TimeLife.labels(q -> { int i = Integer.parseInt(q[0]); BossGate.label(server, ow, com.elementalweapons.chronos.TimeLife.post(i).above(3), "ew_label_chr_t" + i, q[1], q[2], q[3]); });
		String[] n = {"시간 상인", "톱니 대장간", "시간의 약방", "시간의 책방"}, s = {"시간의 파편으로 물건 바꾸기", "장비 · 강화 재료", "물약", "마법이 깃든 책"};
		for (int i = 0; i < 4; i++) BossGate.label(server, ow, at(ChronosDesign.SHOPS[i][0], 7, ChronosDesign.SHOPS[i][1]), "ew_label_chr_s" + i, n[i], "#FFE9B0", s[i]);
	}

	// ---------------- 시계탑의 바늘: 게임 속 시각 ----------------
	private static int shown = -1;
	private static void hands(ServerLevel ow) {
		if (ow.getNearestPlayer(CX, Y + 40, CZ, 330, false) == null) { shown = -1; return; }
		long day = (ow.getOverworldClockTime() + 6000) % 24000;   // 0 = 자정
		int mark = (int) (day / 250);                            // 15분마다
		if (mark == shown) return;
		boolean strike = shown >= 0 && mark % 4 == 0;
		shown = mark;
		double hour = day / 1000.0 % 12, hx = Math.sin(hour * Math.PI / 6), hy = Math.cos(hour * Math.PI / 6), min = mark % 4 * Math.PI / 2, mx = Math.sin(min), my = Math.cos(min);
		int R = ChronosDesign.DIAL_R, D = ChronosDesign.DIAL_D;
		BlockState dark = TownModel.st("polished_blackstone"), gold = TownModel.st("gold_block"), air = TownModel.st("air");
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int a = -R + 1; a < R; a++) for (int b = -R + 1; b < R; b++) {
			if (Math.hypot(a, b) > R - .5) continue;
			double h = seg(a, b, hx * 4.6, hy * 4.6), m = seg(a, b, mx * 7.4, my * 7.4);
			BlockState s = Math.hypot(a, b) < 1.2 ? gold : h < .85 ? dark : m < .6 ? gold : air;
			// 면마다 보는 사람의 오른쪽이 시계 방향이 되게
			int[][] f = {{a, D}, {D, -a}, {-a, -D}, {-D, a}};
			for (int[] q : f) { p.set(CX + q[0], Y + ChronosDesign.DIAL_Y + b, CZ + q[1]); if (ow.isLoaded(p) && ow.getBlockState(p) != s) ow.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
		}
		if (strike) com.elementalweapons.chronos.ClockEvents.strike(ow, mark / 4);
		if (strike) for (ServerPlayer q : ow.players()) if (inside(q.getX(), q.getZ())) Fx.sound(ow, q.position().add(0, 20, 0), SoundEvents.BELL_BLOCK, 1.6F, .5F);
	}
	private static double seg(double x, double y, double ex, double ey) { double t = Math.max(0, Math.min(1, (x * ex + y * ey) / (ex * ex + ey * ey))); return Math.hypot(x - ex * t, y - ey * t); }

	// ---------------- 시간의 몬스터 ----------------
	private static final String[][] ISLE_MOB = {{"light_sentinel", "gale_hawk"}, {"magma_brute", "thorn_beast"}, {"shadow_stalker", "spark_wisp"}};
	private static void spawn(ServerLevel l, ServerPlayer p) {
		double d = Math.hypot(p.getX() - CX, p.getZ() - CZ);
		int isle = isles ? isle(p.getX(), p.getZ()) : -1;
		if (isle < 0 && d > ChronosDesign.R + 10) return;
		boolean cave = isle < 0 && p.getY() < Y - 20;
		if (!cave && d < 100) return;   // 도시는 안전 지대
		if (isle >= 0) { d = Math.hypot(p.getX() - CX - ThemeIsle.AT[isle][0], p.getZ() - CZ - ThemeIsle.AT[isle][2]); if (d < 48 || p.getY() < Y + ThemeIsle.AT[isle][1] - 20) return; }
		if (l.getEntitiesOfClass(ElementalMob.class, p.getBoundingBox().inflate(48, 24, 48)).size() >= (cave ? 12 : 9)) return;
		RandomSource r = l.getRandom();
		for (int i = 0; i < 4; i++) {
			double a = r.nextDouble() * Math.PI * 2, q = 14 + r.nextDouble() * 24;
			int x = (int) Math.floor(p.getX() + Math.cos(a) * q), z = (int) Math.floor(p.getZ() + Math.sin(a) * q), y;
			double c = Math.hypot(x - CX, z - CZ);
			if (isle >= 0) { double w = Math.hypot(x - CX - ThemeIsle.AT[isle][0], z - CZ - ThemeIsle.AT[isle][2]); if (w < 71 || w > ThemeIsle.R - 8 || !l.hasChunkAt(new BlockPos(x, 0, z))) continue; y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z); if (Math.abs(y - Y - ThemeIsle.AT[isle][1]) > 14) continue; }
			else if (cave) { if (c < 14 || c > 48) continue; y = Y + ChronosDesign.CAVE_Y + 1; }
			else { if (c < 122 || c > ChronosDesign.R - 6 || !l.hasChunkAt(new BlockPos(x, 0, z)) || pad != null && Math.hypot(x - pad.getX(), z - pad.getZ()) < 18) continue; y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z); if (Math.abs(y - Y) > 14) continue; }
			BlockPos b = new BlockPos(x, y, z);
			if (!l.hasChunkAt(b) || !l.getBlockState(b.below()).isSolid() || !l.isEmptyBlock(b) || !l.isEmptyBlock(b.above())) continue;
			var def = ModMobs.TIME.get(r.nextInt(ModMobs.TIME.size()));
			var kind = isle >= 0 && r.nextInt(5) < 2 ? ModMobs.sameElement(ISLE_MOB[isle][r.nextInt(2)], r) : ModMobs.MOBS.get(def.id());   // 섬마다 어울리는 몬스터도 섞임
			if (!(kind.create(l, EntitySpawnReason.NATURAL) instanceof Mob m)) continue;
			m.snapTo(x + .5, y, z + .5, r.nextFloat() * 360, 0);
			if (l.noCollision(m)) { l.addFreshEntity(m); return; }
		}
	}

	/** 점검: 모르는 블록, 광맥 수, 도착·승강기·상인 자리에 설 수 있는지 */
	public static String check(ChronosDesign d) {
		StringBuilder bad = new StringBuilder(checkIsles(d));
		if (!TownModel.UNKNOWN.isEmpty()) bad.append(" 모르는블록").append(TownModel.UNKNOWN);
		if (d.ores.size() < 60) bad.append(" 광맥").append(d.ores.size());
		Map<BlockPos, BlockState> m = new HashMap<>();
		for (int x = -ChronosDesign.HALF; x < ChronosDesign.HALF; x += 16) for (int z = -ChronosDesign.HALF; z < ChronosDesign.HALF; z += 16) if (Math.abs(x) < 64 && Math.abs(z) < 64) d.chunk(x, z, (a, y, c, s) -> { if (y > -62 && y < 125) m.put(new BlockPos(a, y, c), s); });
		List<int[]> stand = new ArrayList<>(List.of(new int[]{0, 0, 22}, new int[]{0, 0, 6}));
		for (int i = 0; i < 4; i++) stand.add(new int[]{LIFT[i][0], LIFT[i][1], LIFT[i][2]});
		for (int[] q : ChronosDesign.SHOPS) stand.add(new int[]{q[0], 0, q[1]});
		for (int[] q : stand) {
			BlockPos b = new BlockPos(q[0], q[1], q[2]); BlockState f = m.get(b), u = m.get(b.above()), h = m.get(b.above(2));
			if (f == null || !f.isSolid() || u != null && u.isSolid() || h != null && h.isSolid()) bad.append(" 자리").append(b.toShortString());
		}
		return bad.toString();
	}

	/** 테마 섬 점검: 발판·가게·문 앞에 설 수 있는지, 다리가 끊기지 않고 걸어서 오를 만한지, 양 끝이 땅과 이어지는지 */
	private static String checkIsles(ChronosDesign d) {
		StringBuilder bad = new StringBuilder();
		for (int i = 0; i < 3; i++) {
			ThemeIsle v = new ThemeIsle(i, d::g); v.build(); int before = bad.length();
			if (v.ores.size() < 60) bad.append(" 광맥").append(v.ores.size());
			for (int[] q : new int[][]{ThemeIsle.PAD, ThemeIsle.STALL[0], ThemeIsle.STALL[1], {0, 30}, {0, 64}}) { int[] s = ThemeIsle.spot(i, q[0], q[1]); int g = v.g(s[0], s[1]); if (!solid(v, s[0], g, s[1]) || solid(v, s[0], g + 1, s[1]) || solid(v, s[0], g + 2, s[1])) bad.append(" 자리").append(q[0]).append(',').append(q[1]); }
			double last = 0; int[] s = ThemeIsle.spot(i, 0, ThemeIsle.B0 - 1); last = v.g(s[0], s[1]);
			for (int q = ThemeIsle.B0; q <= ThemeIsle.B1; q++) { int[] nx = ThemeIsle.spot(i, 0, q); if (nx[0] >= ThemeIsle.HALF || nx[1] >= ThemeIsle.HALF) break; s = nx; double top = -99; for (int y = 40; y > -30 && top < -90; y--) { BlockState b = v.get(s[0], y, s[1]); if (b != null && !b.isAir()) top = b.getBlock() instanceof net.minecraft.world.level.block.SlabBlock ? y - .5 : y; } if (Math.abs(top - last) > 1.01) bad.append(" 다리").append(q).append(':').append(top - last); last = top; }
			double c = d.g(ThemeIsle.AT[i][0] + s[0], ThemeIsle.AT[i][2] + s[1]) - ThemeIsle.AT[i][1]; if (Math.abs(c - last) > 1.01) bad.append(" 끝").append(c - last);
			if (bad.length() > before) bad.append(" @").append(ISLE_KO[i]);
		}
		return bad.toString();
	}
	private static boolean solid(IsleKit v, int x, int y, int z) { BlockState b = v.get(x, y, z); return b != null && b.isSolid(); }

	/** 5분마다 캐낸 광맥이 다시 자람 */
	private static void regrow(ServerLevel l) {
		if (l.getNearestPlayer(CX, Y, CZ, 560, false) == null) return;
		int n = 0;
		for (int[] o : ores) {
			BlockPos p = at(o[0], o[1], o[2]);
			if (!l.isLoaded(p) || !l.getBlockState(p).isAir() || !l.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty()) continue;
			l.setBlock(p, TownModel.st("ew:chrono_ore"), Block.UPDATE_CLIENTS); n++;
		}
		if (n > 0) ElementalWeaponsMod.LOGGER.info("[CHRONOS] 광맥 {}곳 다시 자람", n);
	}
}
