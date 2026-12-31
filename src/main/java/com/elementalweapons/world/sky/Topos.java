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
import com.elementalweapons.skill.SpaceArts;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;

/**
 * 토포스 (그리스어로 '공간'): 하늘이 네모난 조각으로 부서진 곳 (설계는 ToposIsle).
 *  · 용의 무덤을 다 지은 뒤 조용히 지어 넣음 (한 번만, 지금 세계에도 생김)
 *  · 오가는 길: 천공성 7층 남쪽 길 끝의 '공간의 문' ↔ 토포스 남쪽 전망대
 *  · 전망대는 안전, 밖에는 관측안·접힌 추적자·공허 거신. 원석에서 공간의 조각
 *  · 가운데 제단에 조각을 바치면 파수자가 깨어남 (chronos/SpaceAltar) → 레전더리 직업 '공간술사'
 */
public final class Topos {
	private Topos() {}

	public static final int Y = 170, CX, CZ;
	static {
		double a = Math.atan2(SkyLayout.ABYSS_Z, SkyLayout.ABYSS_X) + Math.PI / -2;
		CX = (int) Math.round(Math.cos(a) * 2960 / 16) * 16 + 8;
		CZ = (int) Math.round(Math.sin(a) * 2960 / 16) * 16 + 8;
	}
	private static final int VERSION = 1;
	private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> BIOME = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, ElementalWeaponsMod.id("topos"));
	public static final AttachmentType<Integer> BUILT = AttachmentRegistry.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("topos_built"));
	private static final AttachmentType<Integer> GATE_BUILT = AttachmentRegistry.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("topos_gate_built"));

	/** 천공성 7층 남쪽 길 끝 */
	public static final BlockPos HOME_GATE = new BlockPos(0, Annex.Y7, 28), ALTAR = at(0, 2, ToposIsle.ALTAR);
	public static final Vec3 ARRIVE = new Vec3(CX + .5, Y + 1, CZ + ToposIsle.ARRIVE + .5);
	public static final List<Capital.Npc> NPCS = List.of(new Capital.Npc("merchant", at(ToposIsle.STALL[0][0], 1, ToposIsle.STALL[0][1])), new Capital.Npc("blacksmith", at(ToposIsle.STALL[1][0], 1, ToposIsle.STALL[1][1])));
	public static volatile boolean done;
	private static volatile ToposIsle design;
	private static volatile List<int[]> ores = List.of();
	private static ArrayDeque<int[]> queue;
	private static int total;

	private static BlockPos at(int x, int y, int z) { return new BlockPos(CX + x, Y + y, CZ + z); }
	public static boolean inside(double x, double z) { return Math.hypot(x - CX, z - CZ) < ToposIsle.R + 30; }
	/** 전망대: {중심 x, 중심 z, 반지름} */
	static final double[] CAMP = {CX, CZ + ToposIsle.CAMP, ToposIsle.CAMP_R + 1};
	public static boolean camp(double x, double z) { return Math.hypot(x - CAMP[0], z - CAMP[1]) < CAMP[2]; }
	public static boolean isKeeper(BlockPos post) { return post != null && inside(post.getX(), post.getZ()); }
	static double facing(BlockPos p) { return p.getX() < CX ? -Math.PI / 2 : Math.PI / 2; }
	public static int percent() { return done ? 100 : total == 0 || queue == null ? 0 : 100 - queue.size() * 100 / total; }

	public static void initialize() {
		com.elementalweapons.chronos.SpaceAltar.initialize();
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ServerLevel ow = server.overworld();
			done = false; design = null; queue = null; ores = List.of(); total = 0;
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) return;
			boolean built = ow.getAttachedOrElse(BUILT, 0) >= VERSION; done = built;
			Thread t = new Thread(() -> {
				try {
					ToposIsle d = new ToposIsle(); d.build(); ores = List.copyOf(d.ores);
					if (!built) design = d;
					ElementalWeaponsMod.LOGGER.info("[TOPOS] 설계 준비 (원석 {}곳, 자리 {} {})", d.ores.size(), CX, CZ);
					if (!TownModel.UNKNOWN.isEmpty()) ElementalWeaponsMod.LOGGER.warn("[TOPOS] 모르는 블록 {}", TownModel.UNKNOWN);
				} catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[TOPOS] 설계 오류", e); }
			}, "elementalweapons-topos");
			t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel ow = server.overworld();
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) return;
			int t = server.getTickCount();
			try {
				if (design != null && Chronos.done && Chronos.isles && DragonGrave.done) for (int i = 0; i < Math.max(1, Chronos.RUSH) && design != null; i++) if (Chronos.RUSH > 0 || t % 4 == 1) step(ow);
				if (t % 40 == 19 && Annex.done) homeGate(ow);
				if (t % 4 == 0) portals(ow, t);
				if (!done) return;
				if (t % 100 == 77) labels(server, ow);
				if (t % 40 == 27) for (ServerPlayer p : ow.players()) if (!p.isSpectator()) spawn(ow, p);
				if (t % 6000 == 5333) regrow(ow);
			} catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[TOPOS] 오류", e); }
		});
	}

	private static void step(ServerLevel ow) {
		ToposIsle d = design;
		if (queue == null) {
			List<int[]> all = new ArrayList<>();
			for (int x = -d.HALF; x < d.HALF; x += 16) for (int z = -d.HALF; z < d.HALF; z += 16) if (Math.hypot(x + 8, z + 8) < 150) all.add(new int[]{x, z});
			all.sort(java.util.Comparator.comparingDouble(c -> Math.hypot(c[0] + 8, c[1] + 8)));
			queue = new ArrayDeque<>(all); total = all.size();
			ElementalWeaponsMod.LOGGER.info("[TOPOS] 짓기 시작 (청크 {}개)", total);
		}
		int[] c = queue.poll();
		if (c != null) {
			var ch = ow.getChunk(CX + c[0] >> 4, CZ + c[1] >> 4);
			var sky = ow.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).getOrThrow(BIOME); ch.fillBiomesFromNoise((x, y, z) -> sky); ch.markUnsaved(); ow.getChunkSource().chunkMap.resendBiomesForChunks(List.of(ch));   // 보랏빛 하늘, 저절로 생기는 몬스터 없음
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
			d.chunk(c[0], c[1], (x, y, z, s) -> { p.set(CX + x, Y + y, CZ + z); if (!s.isAir() || !ow.isEmptyBlock(p)) ow.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE); });
		}
		if (!queue.isEmpty()) return;
		design = null; queue = null; ow.setAttached(BUILT, VERSION); done = true;
		ElementalWeaponsMod.LOGGER.info("[TOPOS] 토포스 완성");
		for (ServerPlayer p : ow.players()) p.sendSystemMessage(Component.literal("◈ 하늘 한쪽이 갈라지고 '토포스'가 드러났습니다. 천공성 7층 남쪽 '공간의 문'으로 갈 수 있어요.").withStyle(s -> s.withColor(0xB48CFF)));
	}

	private static void homeGate(ServerLevel ow) {
		if (ow.getAttachedOrElse(GATE_BUILT, 0) >= VERSION || !ow.isLoaded(HOME_GATE) || !ow.isLoaded(HOME_GATE.offset(9, 0, 2)) || !ow.isLoaded(HOME_GATE.offset(-9, 0, -2))) return;
		int f = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
		for (int y = 1; y <= 15; y++) for (int x = -8; x <= 8; x++) for (int z = -1; z <= 1; z++) if (Math.max(Math.abs(x), Math.abs(y - 7)) < 7) ow.setBlock(HOME_GATE.offset(x, y, z), TownModel.st("air"), f);
		ToposIsle.gate((x, y, z, s) -> ow.setBlock(new BlockPos(x, y, z), TownModel.st(s), f), HOME_GATE.getX(), HOME_GATE.getY(), HOME_GATE.getZ());
		ow.setAttached(GATE_BUILT, VERSION);
	}

	// ---------------- 공간의 문 ----------------
	private static final Map<UUID, Long> COOL = new HashMap<>();
	private static void portals(ServerLevel ow, int t) {
		Vec3 home = Vec3.atBottomCenterOf(HOME_GATE).add(0, 7.5, 0), far = new Vec3(CX + .5, Y + 7.5, CZ + ToposIsle.GATE + .5);
		if (ow.getAttachedOrElse(GATE_BUILT, 0) >= VERSION) swirl(ow, home, t);
		if (done) swirl(ow, far, t);
		long now = ow.getGameTime();
		for (ServerPlayer p : ow.players()) {
			if (p.isSpectator() || !p.isAlive() || COOL.getOrDefault(p.getUUID(), 0L) > now) continue;
			if (Math.abs(p.getZ() - home.z) < 1 && Math.abs(p.getX() - home.x) < 4 && Math.abs(p.getY() - home.y) < 7.4) { COOL.put(p.getUUID(), now + 60); enter(p); }
			else if (done && Math.abs(p.getZ() - far.z) < 1 && Math.abs(p.getX() - far.x) < 4 && Math.abs(p.getY() - far.y) < 7.4) { COOL.put(p.getUUID(), now + 60); go(p, new Vec3(.5, Annex.Y7 + 1, HOME_GATE.getZ() - 5.5), 180); }
		}
	}
	private static void swirl(ServerLevel l, Vec3 c, int t) {
		if (l.getNearestPlayer(c.x, c.y, c.z, 48, false) == null) return;
		if (t % 20 == 0) for (int k = 0; k < 3; k++) CombatFxNet.vfx(l, new CombatFxNet.Vfx(SpaceArts.PORTAL, (float) c.x, (float) c.y, (float) (c.z + (k - 1) * .5), 0, 0, k == 0 ? -1 : 1, 4.4F - k * .5F, k == 1 ? SpaceArts.CYAN : SpaceArts.VIOLET, 30, 0, 0));
		for (int k = 0; k < 8; k++) { double u = (t * .02 + k / 8.0) % 1 * 4, w = 4.6 - (t * .05 + k * .6) % 4.6; int e = (int) u; double f = (u - e) * 2 - 1, x = e == 0 ? f : e == 1 ? 1 : e == 2 ? -f : -1, y = e == 0 ? -1 : e == 1 ? f : e == 2 ? 1 : -f; Fx.at(l, Fx.dust(k % 2 == 0 ? 0x9A6CFF : 0x8FE4FF, 1.3F), c.add(x * w, y * w, 0)); }   // 네모를 그리며 빨려드는 빛
	}
	/** 공간의 문을 지나 토포스로 */
	public static void enter(ServerPlayer p) {
		if (!done) { p.sendOverlayMessage(Component.literal(DragonGrave.done ? "◈ 공간의 문이 아직 열리는 중입니다… " + percent() + "%" : "◈ 공간의 문은 용의 무덤이 드러난 뒤에 열립니다").withStyle(s -> s.withColor(0xB48CFF))); return; }
		go(p, ARRIVE, 180);
		com.elementalweapons.growth.Achieve.grant(p, "space/root", "start"); com.elementalweapons.growth.Achieve.grant(p, "space/arrive");
		p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("위와 아래가 부서진 공간의 하늘").withStyle(ChatFormatting.GRAY)));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("◈ 토포스").withStyle(s -> s.withColor(0xB48CFF).withBold(true))));
	}
	private static void go(ServerPlayer p, Vec3 to, float yaw) {
		ServerLevel l = (ServerLevel) p.level();
		if (p.isPassenger()) p.stopRiding();
		Fx.burst(l, Fx.dust(0x9A6CFF, 1.4F), p.position().add(0, 1, 0), 30, .6, .08);
		p.teleportTo(to.x, to.y, to.z); p.setYRot(yaw); p.setYHeadRot(yaw); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance();
		p.connection.teleport(to.x, to.y, to.z, yaw, 0);
		Fx.sound(l, to, SoundEvents.ENDERMAN_TELEPORT, .8F, .8F); Fx.sound(l, to, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, .7F);
		Fx.burst(l, Fx.dust(0x8FE4FF, 1.4F), to.add(0, 1, 0), 30, .6, .08);
	}

	private static void labels(net.minecraft.server.MinecraftServer server, ServerLevel ow) {
		BossGate.label(server, ow, HOME_GATE.offset(0, 17, 0), "ew_label_topos", "◈ 공간의 문", "#B48CFF", "공간이 부서진 하늘 '토포스'");
		if (ow.getNearestPlayer(CX, Y, CZ, 220, false) == null) return;
		BossGate.label(server, ow, at(0, 17, ToposIsle.GATE), "ew_label_tps_gate", "◈ 천공성으로", "#8FE4FF", "문을 지나면 천공성 7층");
		BossGate.label(server, ow, ALTAR.offset(0, 4, 0), "ew_label_tps_altar", "◈ 공간의 제단", "#D0A8FF", "우클릭: 공간의 조각 12개를 바쳐 파수자 깨우기");
		BossGate.label(server, ow, at(50, 12, -34), "ew_label_tps_stair", "위아래가 없는 계단", "#D0A8FF", "어느 쪽이 바닥일까요?");
		String[] n = {"조각 상인", "차원 대장간"}, s = {"공간의 조각으로 물건 바꾸기", "장비 · 강화 재료"};
		for (int i = 0; i < 2; i++) BossGate.label(server, ow, at(ToposIsle.STALL[i][0], 8, ToposIsle.STALL[i][1]), "ew_label_tps_s" + i, n[i], "#D8F4FF", s[i]);
	}

	// ---------------- 몬스터 ----------------
	private static void spawn(ServerLevel l, ServerPlayer p) {
		if (!inside(p.getX(), p.getZ()) || p.getY() < Y - 30 || Math.hypot(p.getX() - CAMP[0], p.getZ() - CAMP[1]) < 18) return;
		if (com.elementalweapons.chronos.SpaceAltar.fighting()) return;
		if (l.getEntitiesOfClass(ElementalMob.class, p.getBoundingBox().inflate(48, 24, 48)).size() >= 9) return;
		RandomSource r = l.getRandom();
		for (int i = 0; i < 5; i++) {
			double a = r.nextDouble() * Math.PI * 2, q = 14 + r.nextDouble() * 24;
			int x = (int) Math.floor(p.getX() + Math.cos(a) * q), z = (int) Math.floor(p.getZ() + Math.sin(a) * q);
			if (Math.hypot(x - CX, z - CZ) > ToposIsle.R - 8 || Math.hypot(x - CAMP[0], z - CAMP[1]) < CAMP[2] + 5 || Math.hypot(x - CX, z - CZ - ToposIsle.ALTAR) < 17 || !l.hasChunkAt(new BlockPos(x, 0, z))) continue;
			int y = (int) Math.floor(p.getY()) + 8; BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(x, y, z);
			for (int k = 0; k < 24 && !l.getBlockState(b).isSolid(); k++) b.move(0, -1, 0);   // 높은 구조물 위가 아니라 사람이 선 높이의 땅
			if (!l.getBlockState(b).isSolid() || !l.getFluidState(b.above()).isEmpty() || !l.isEmptyBlock(b.above()) || !l.isEmptyBlock(b.above(2))) continue;
			var def = ModMobs.SPACE.get(r.nextInt(ModMobs.SPACE.size()));
			if (!(ModMobs.MOBS.get(def.id()).create(l, EntitySpawnReason.NATURAL) instanceof Mob m)) continue;
			m.snapTo(x + .5, b.getY() + 1, z + .5, r.nextFloat() * 360, 0);
			if (l.noCollision(m)) { l.addFreshEntity(m); return; }
		}
	}
	/** 5분마다 캐낸 원석이 다시 자람 */
	private static void regrow(ServerLevel l) {
		if (l.getNearestPlayer(CX, Y, CZ, 200, false) == null) return;
		for (int[] o : ores) { BlockPos p = at(o[0], o[1], o[2]); if (l.isLoaded(p) && l.getBlockState(p).isAir() && l.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty()) l.setBlock(p, TownModel.st("ew:topos_ore"), Block.UPDATE_CLIENTS); }
	}

	/** 점검: 모르는 블록, 원석 수, 다른 섬과의 거리, 설 자리, 문에서 제단까지 걸어서 갈 수 있는지 */
	public static String check() {
		StringBuilder bad = new StringBuilder(); ToposIsle d = new ToposIsle(); d.build();
		if (!TownModel.UNKNOWN.isEmpty()) bad.append(" 모르는블록").append(TownModel.UNKNOWN);
		if (d.ores.size() < 60) bad.append(" 원석").append(d.ores.size());
		for (var o : SkyLayout.ISLANDS) if (Math.hypot(o.x - CX, o.z - CZ) < o.r + ToposIsle.R + 30) bad.append(" 겹침").append((int) o.x).append(',').append((int) o.z);
		for (int[] q : new int[][]{ToposIsle.STALL[0], ToposIsle.STALL[1], {0, ToposIsle.ARRIVE}}) if (!stand(d, q[0], d.g(q[0], q[1]), q[1])) bad.append(" 자리").append(q[0]).append(',').append(q[1]);
		int last = d.g(0, ToposIsle.ARRIVE);
		for (int z = ToposIsle.ARRIVE; z >= ToposIsle.ALTAR + 3; z--) {   // 야영지 가운데 조각은 옆으로 돌아감
			int x = Math.abs(z - ToposIsle.CAMP) < 8 ? 3 : 0, found = -99; for (int y = last + 1; y >= last - 2 && found == -99; y--) if (stand(d, x, y, z)) found = y;
			if (found == -99) { bad.append(" 길막힘z").append(z); break; } last = found;
		}
		return bad.toString();
	}
	private static boolean stand(ToposIsle d, int x, int y, int z) { return solid(d.get(x, y, z)) && !solid(d.get(x, y + 1, z)) && !solid(d.get(x, y + 2, z)); }
	private static boolean solid(BlockState b) { return b != null && b.isSolid(); }
}
