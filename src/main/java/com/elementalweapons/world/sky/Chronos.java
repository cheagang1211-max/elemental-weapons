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

	private static volatile ChronosDesign design;
	private static volatile List<int[]> ores = List.of();
	private static ArrayDeque<int[]> queue;
	private static int total;
	/** 시험용: 한 번에 짓는 청크 수 (0이면 보통 속도) */
	public static int RUSH;

	private static BlockPos at(int x, int y, int z) { return new BlockPos(CX + x, Y + y, CZ + z); }
	/** 크로노스 섬 안인지 */
	public static boolean inside(double x, double z) { return Math.hypot(x - CX, z - CZ) < ChronosDesign.R + 30; }
	public static boolean isKeeper(BlockPos post) { return post != null && inside(post.getX(), post.getZ()); }
	public static int percent() { return done ? 100 : total == 0 || queue == null ? 0 : 100 - queue.size() * 100 / total; }

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ServerLevel ow = server.overworld();
			done = false; design = null; queue = null; pad = null; ores = List.of();
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) return;
			boolean built = ow.getAttachedOrElse(BUILT, 0) >= VERSION;
			done = built;
			Thread t = new Thread(() -> {
				long t0 = System.nanoTime();
				try {
					ChronosDesign d = new ChronosDesign(); d.build();
					pad = at(0, d.g(0, 180) + 1, 180);
					ores = List.copyOf(d.ores);
					if (!built) design = d;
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
		ChronosDesign d = design;
		if (queue == null) {
			queue = new ArrayDeque<>();
			List<int[]> all = new ArrayList<>();
			for (int x = -ChronosDesign.HALF; x < ChronosDesign.HALF; x += 16) for (int z = -ChronosDesign.HALF; z < ChronosDesign.HALF; z += 16) if (d.any(x, z)) all.add(new int[]{x, z});
			all.sort(java.util.Comparator.comparingDouble(c -> Math.hypot(c[0] + 8, c[1] + 8)));
			queue.addAll(all); total = all.size();
			ElementalWeaponsMod.LOGGER.info("[CHRONOS] 짓기 시작 (청크 {}개)", total);
		}
		int[] c = queue.poll();
		if (c != null) {
			ow.getChunk(CX + c[0] >> 4, CZ + c[1] >> 4);
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
			d.chunk(c[0], c[1], (x, y, z, s) -> { p.set(CX + x, Y + y, CZ + z); if (!s.isAir() || !ow.isEmptyBlock(p)) ow.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); });
		}
		if (queue.isEmpty()) {
			ow.setAttached(BUILT, VERSION);
			design = null; done = true;
			ElementalWeaponsMod.LOGGER.info("[CHRONOS] 크로노스 완성");
			for (ServerPlayer p : ow.players()) p.sendSystemMessage(Component.literal("⌛ 하늘 끝에 시계 도시 '크로노스'가 나타났습니다. 천공성 7층 동쪽 '시간의 문'으로 갈 수 있어요.").withStyle(ChatFormatting.GOLD));
		}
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
	private static final int[][] LIFT = {{-8, 0, -8, 1}, {-8, ChronosDesign.BELFRY - 1, -6, 0}, {8, 0, -8, 3}, {8, ChronosDesign.CAVE_Y, 30, 2}};
	private static final String[] LIFT_KO = {"종루", "1층", "지하 태엽 기관실", "1층"};
	private static final Map<UUID, int[]> ON = new HashMap<>();

	private static void lifts(ServerLevel ow) {
		for (ServerPlayer p : ow.players()) {
			int on = -1;
			if (inside(p.getX(), p.getZ()) && p.onGround()) for (int i = 0; i < 4; i++) if (Math.abs(p.getX() - CX - LIFT[i][0] - .5) < 1.5 && Math.abs(p.getZ() - CZ - LIFT[i][2] - .5) < 1.5 && Math.abs(p.getY() - Y - LIFT[i][1] - 1) < .6) on = i;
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
		if (ow.getNearestPlayer(CX, Y, CZ, 260, false) == null) return;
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
	private static void spawn(ServerLevel l, ServerPlayer p) {
		double d = Math.hypot(p.getX() - CX, p.getZ() - CZ);
		if (d > ChronosDesign.R + 10) return;
		boolean cave = p.getY() < Y - 20;
		if (!cave && d < 100) return;   // 도시는 안전 지대
		if (l.getEntitiesOfClass(ElementalMob.class, p.getBoundingBox().inflate(48, 24, 48)).size() >= (cave ? 12 : 9)) return;
		RandomSource r = l.getRandom();
		for (int i = 0; i < 4; i++) {
			double a = r.nextDouble() * Math.PI * 2, q = 14 + r.nextDouble() * 24;
			int x = (int) Math.floor(p.getX() + Math.cos(a) * q), z = (int) Math.floor(p.getZ() + Math.sin(a) * q), y;
			double c = Math.hypot(x - CX, z - CZ);
			if (cave) { if (c < 14 || c > 48) continue; y = Y + ChronosDesign.CAVE_Y + 1; }
			else { if (c < 122 || c > ChronosDesign.R - 6 || !l.hasChunkAt(new BlockPos(x, 0, z)) || pad != null && Math.hypot(x - pad.getX(), z - pad.getZ()) < 18) continue; y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z); if (Math.abs(y - Y) > 14) continue; }
			BlockPos b = new BlockPos(x, y, z);
			if (!l.hasChunkAt(b) || !l.getBlockState(b.below()).isSolid() || !l.isEmptyBlock(b) || !l.isEmptyBlock(b.above())) continue;
			var def = ModMobs.TIME.get(r.nextInt(ModMobs.TIME.size()));
			if (!(ModMobs.MOBS.get(def.id()).create(l, EntitySpawnReason.NATURAL) instanceof Mob m)) continue;
			m.snapTo(x + .5, y, z + .5, r.nextFloat() * 360, 0);
			if (l.noCollision(m)) { l.addFreshEntity(m); return; }
		}
	}

	/** 점검: 모르는 블록, 광맥 수, 도착·승강기·상인 자리에 설 수 있는지 */
	public static String check(ChronosDesign d) {
		StringBuilder bad = new StringBuilder();
		if (!TownModel.UNKNOWN.isEmpty()) bad.append(" 모르는블록").append(TownModel.UNKNOWN);
		if (d.ores.size() < 60) bad.append(" 광맥").append(d.ores.size());
		Map<BlockPos, BlockState> m = new HashMap<>();
		for (int x = -ChronosDesign.HALF; x < ChronosDesign.HALF; x += 16) for (int z = -ChronosDesign.HALF; z < ChronosDesign.HALF; z += 16) if (Math.abs(x) < 64 && Math.abs(z) < 64) d.chunk(x, z, (a, y, c, s) -> { if (y > -62 && y < 125) m.put(new BlockPos(a, y, c), s); });
		List<int[]> stand = new ArrayList<>(List.of(new int[]{0, 0, 22}, new int[]{0, 0, 6}));
		for (int[] q : LIFT) stand.add(new int[]{q[0], q[1], q[2]});
		for (int[] q : ChronosDesign.SHOPS) stand.add(new int[]{q[0], 0, q[1]});
		for (int[] q : stand) {
			BlockPos b = new BlockPos(q[0], q[1], q[2]); BlockState f = m.get(b), u = m.get(b.above()), h = m.get(b.above(2));
			if (f == null || !f.isSolid() || u != null && u.isSolid() || h != null && h.isSolid()) bad.append(" 자리").append(b.toShortString());
		}
		return bad.toString();
	}

	/** 5분마다 캐낸 광맥이 다시 자람 */
	private static void regrow(ServerLevel l) {
		if (l.getNearestPlayer(CX, Y, CZ, 300, false) == null) return;
		int n = 0;
		for (int[] o : ores) {
			BlockPos p = at(o[0], o[1], o[2]);
			if (!l.isLoaded(p) || !l.getBlockState(p).isAir() || !l.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty()) continue;
			l.setBlock(p, TownModel.st("ew:chrono_ore"), Block.UPDATE_CLIENTS); n++;
		}
		if (n > 0) ElementalWeaponsMod.LOGGER.info("[CHRONOS] 광맥 {}곳 다시 자람", n);
	}
}
