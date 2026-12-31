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
import com.elementalweapons.spell.Fx;

/**
 * 용의 무덤: 산만 한 용의 뼈가 누운 잿빛 섬 (설계는 DragonIsle).
 *  · 크로노스를 다 지은 뒤 조용히 지어 넣음 (한 번만, 지금 세계에도 생김)
 *  · 오가는 길: 천공성 7층 서쪽 길 끝의 '용의 문' ↔ 무덤 남쪽 야영지
 *  · 야영지는 안전, 밖에는 뼈 비룡·비늘 파수병·무덤 지룡. 원석에서 용의 비늘
 *  · 갈비뼈 안 제단에 비늘을 바치면 수호룡이 깨어남 (chronos/DragonAltar) → 레전더리 직업 '용제'
 */
public final class DragonGrave {
	private DragonGrave() {}

	public static final int Y = 170, CX, CZ;
	static {
		double a = Math.atan2(SkyLayout.ABYSS_Z, SkyLayout.ABYSS_X) + Math.PI / 2;
		CX = (int) Math.round(Math.cos(a) * 2960 / 16) * 16 + 8;
		CZ = (int) Math.round(Math.sin(a) * 2960 / 16) * 16 + 8;
	}
	private static final int VERSION = 1;
	private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> BIOME = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, ElementalWeaponsMod.id("dragon_grave"));
	public static final AttachmentType<Integer> BUILT = AttachmentRegistry.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("dragon_grave_built"));
	private static final AttachmentType<Integer> GATE_BUILT = AttachmentRegistry.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("dragon_gate_built"));

	/** 천공성 7층 서쪽 길 끝 */
	public static final BlockPos HOME_GATE = new BlockPos(-28, Annex.Y7, 0), ALTAR = at(0, 2, DragonIsle.ALTAR);
	public static final Vec3 ARRIVE = new Vec3(CX + .5, Y + 1, CZ + DragonIsle.ARRIVE + .5);
	public static final List<Capital.Npc> NPCS = List.of(new Capital.Npc("merchant", at(DragonIsle.STALL[0][0], 1, DragonIsle.STALL[0][1])), new Capital.Npc("blacksmith", at(DragonIsle.STALL[1][0], 1, DragonIsle.STALL[1][1])));
	public static volatile boolean done;
	private static volatile DragonIsle design;
	private static volatile List<int[]> ores = List.of();
	private static ArrayDeque<int[]> queue;
	private static int total;

	private static BlockPos at(int x, int y, int z) { return new BlockPos(CX + x, Y + y, CZ + z); }
	public static boolean inside(double x, double z) { return Math.hypot(x - CX, z - CZ) < DragonIsle.R + 30; }
	/** 야영지: {중심 x, 중심 z, 반지름} */
	static final double[] CAMP = {CX, CZ + DragonIsle.CAMP, DragonIsle.CAMP_R + 1};
	public static boolean camp(double x, double z) { return Math.hypot(x - CAMP[0], z - CAMP[1]) < CAMP[2]; }
	public static boolean isKeeper(BlockPos post) { return post != null && inside(post.getX(), post.getZ()); }
	static double facing(BlockPos p) { return p.getX() < CX ? -Math.PI / 2 : Math.PI / 2; }
	public static int percent() { return done ? 100 : total == 0 || queue == null ? 0 : 100 - queue.size() * 100 / total; }

	public static void initialize() {
		com.elementalweapons.chronos.DragonAltar.initialize();
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ServerLevel ow = server.overworld();
			done = false; design = null; queue = null; ores = List.of(); total = 0;
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) return;
			boolean built = ow.getAttachedOrElse(BUILT, 0) >= VERSION; done = built;
			Thread t = new Thread(() -> {
				try {
					DragonIsle d = new DragonIsle(); d.build(); ores = List.copyOf(d.ores);
					if (!built) design = d;
					ElementalWeaponsMod.LOGGER.info("[DRAGON] 설계 준비 (원석 {}곳, 자리 {} {})", d.ores.size(), CX, CZ);
					if (!TownModel.UNKNOWN.isEmpty()) ElementalWeaponsMod.LOGGER.warn("[DRAGON] 모르는 블록 {}", TownModel.UNKNOWN);
				} catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[DRAGON] 설계 오류", e); }
			}, "elementalweapons-dragongrave");
			t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel ow = server.overworld();
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) return;
			int t = server.getTickCount();
			try {
				if (design != null && Chronos.done && Chronos.isles) for (int i = 0; i < Math.max(1, Chronos.RUSH) && design != null; i++) if (Chronos.RUSH > 0 || t % 4 == 3) step(ow);
				if (t % 40 == 9 && Annex.done) homeGate(ow);
				if (t % 4 == 0) portals(ow, t);
				if (!done) return;
				if (t % 100 == 57) labels(server, ow);
				if (t % 40 == 7) for (ServerPlayer p : ow.players()) if (!p.isSpectator()) spawn(ow, p);
				if (t % 6000 == 4333) regrow(ow);
			} catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[DRAGON] 오류", e); }
		});
	}

	private static void step(ServerLevel ow) {
		DragonIsle d = design;
		if (queue == null) {
			List<int[]> all = new ArrayList<>();
			for (int x = -d.HALF; x < d.HALF; x += 16) for (int z = -d.HALF; z < d.HALF; z += 16) if (Math.hypot(x + 8, z + 8) < 150) all.add(new int[]{x, z});
			all.sort(java.util.Comparator.comparingDouble(c -> Math.hypot(c[0] + 8, c[1] + 8)));
			queue = new ArrayDeque<>(all); total = all.size();
			ElementalWeaponsMod.LOGGER.info("[DRAGON] 짓기 시작 (청크 {}개)", total);
		}
		int[] c = queue.poll();
		if (c != null) {
			var ch = ow.getChunk(CX + c[0] >> 4, CZ + c[1] >> 4);
			var sky = ow.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).getOrThrow(BIOME); ch.fillBiomesFromNoise((x, y, z) -> sky); ch.markUnsaved(); ow.getChunkSource().chunkMap.resendBiomesForChunks(List.of(ch));   // 잿빛 하늘, 저절로 생기는 몬스터 없음
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
			d.chunk(c[0], c[1], (x, y, z, s) -> { p.set(CX + x, Y + y, CZ + z); if (!s.isAir() || !ow.isEmptyBlock(p)) ow.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE); });
		}
		if (!queue.isEmpty()) return;
		design = null; queue = null; ow.setAttached(BUILT, VERSION); done = true;
		ElementalWeaponsMod.LOGGER.info("[DRAGON] 용의 무덤 완성");
		for (ServerPlayer p : ow.players()) p.sendSystemMessage(Component.literal("🐉 잿빛 하늘 너머에 '용의 무덤'이 드러났습니다. 천공성 7층 서쪽 '용의 문'으로 갈 수 있어요.").withStyle(s -> s.withColor(0xFF8A4A)));
	}

	private static void homeGate(ServerLevel ow) {
		if (ow.getAttachedOrElse(GATE_BUILT, 0) >= VERSION || !ow.isLoaded(HOME_GATE) || !ow.isLoaded(HOME_GATE.offset(2, 0, 9)) || !ow.isLoaded(HOME_GATE.offset(-2, 0, -9))) return;
		int f = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
		for (int y = 1; y <= 14; y++) for (int z = -8; z <= 8; z++) for (int x = -1; x <= 1; x++) if (Math.hypot(z, y - 6) < 8.4) ow.setBlock(HOME_GATE.offset(x, y, z), TownModel.st("air"), f);
		DragonIsle.gate((x, y, z, s) -> ow.setBlock(new BlockPos(x, y, z), TownModel.st(s), f), HOME_GATE.getX(), HOME_GATE.getY(), HOME_GATE.getZ(), true);
		ow.setAttached(GATE_BUILT, VERSION);
	}

	// ---------------- 용의 문 ----------------
	private static final Map<UUID, Long> COOL = new HashMap<>();
	private static void portals(ServerLevel ow, int t) {
		Vec3 home = Vec3.atBottomCenterOf(HOME_GATE).add(0, 6.5, 0), far = new Vec3(CX + .5, Y + 6.5, CZ + DragonIsle.GATE + .5);
		if (ow.getAttachedOrElse(GATE_BUILT, 0) >= VERSION) swirl(ow, home, true, t);
		if (done) swirl(ow, far, false, t);
		long now = ow.getGameTime();
		for (ServerPlayer p : ow.players()) {
			if (p.isSpectator() || !p.isAlive() || COOL.getOrDefault(p.getUUID(), 0L) > now) continue;
			if (Math.abs(p.getX() - home.x) < 1 && Math.abs(p.getZ() - home.z) < 4 && Math.abs(p.getY() - home.y) < 6.4) { COOL.put(p.getUUID(), now + 60); enter(p); }
			else if (done && Math.abs(p.getZ() - far.z) < 1 && Math.abs(p.getX() - far.x) < 4 && Math.abs(p.getY() - far.y) < 6.4) { COOL.put(p.getUUID(), now + 60); go(p, new Vec3(HOME_GATE.getX() + 5.5, Annex.Y7 + 1, .5), -90); }
		}
	}
	private static void swirl(ServerLevel l, Vec3 c, boolean alongX, int t) {
		if (l.getNearestPlayer(c.x, c.y, c.z, 48, false) == null) return;
		for (int k = 0; k < 21; k++) { double r = 4.4 - (t * .045 + k / 3 * .62) % 4.4, a = -t * .07 + k % 3 * Math.PI * 2 / 3, x = Math.cos(a - r) * r, y = Math.sin(a - r) * r; Fx.at(l, Fx.dust(k % 3 == 0 ? 0xFFC94A : k % 3 == 1 ? 0xFF7A2E : 0xE03020, (float) (1.2 + r * .35)), alongX ? c.add(0, y, x) : c.add(x, y, 0)); }
		if (t % 48 == 0) com.elementalweapons.spell.Vfx.circle(l, c, 3.9F, 0xFF5A2A, 66, true);
		if (t % 48 == 24) com.elementalweapons.spell.Vfx.circle(l, c, 2.2F, 0xFFC860, 66, true);
	}
	/** 용의 문을 지나 용의 무덤으로 */
	public static void enter(ServerPlayer p) {
		if (!done) { p.sendOverlayMessage(Component.literal(Chronos.done && Chronos.isles ? "🐉 용의 문이 아직 열리는 중입니다… " + percent() + "%" : "🐉 용의 문은 크로노스가 다 이어진 뒤에 열립니다").withStyle(s -> s.withColor(0xFF8A4A))); return; }
		go(p, ARRIVE, 180);
		com.elementalweapons.growth.Achieve.grant(p, "dragon/root", "start"); com.elementalweapons.growth.Achieve.grant(p, "dragon/arrive");
		p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("마지막 용왕이 잠든 잿빛 섬").withStyle(ChatFormatting.GRAY)));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("🐉 용의 무덤").withStyle(s -> s.withColor(0xFF7A3A).withBold(true))));
	}
	private static void go(ServerPlayer p, Vec3 to, float yaw) {
		ServerLevel l = (ServerLevel) p.level();
		if (p.isPassenger()) p.stopRiding();
		Fx.burst(l, Fx.dust(0xFF7A2E, 1.4F), p.position().add(0, 1, 0), 30, .6, .08);
		p.teleportTo(to.x, to.y, to.z); p.setYRot(yaw); p.setYHeadRot(yaw); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance();
		p.connection.teleport(to.x, to.y, to.z, yaw, 0);
		Fx.sound(l, to, SoundEvents.ENDERMAN_TELEPORT, .8F, .8F); Fx.sound(l, to, SoundEvents.ENDER_DRAGON_GROWL, .5F, 1.2F);
		Fx.burst(l, Fx.dust(0xFFC94A, 1.4F), to.add(0, 1, 0), 30, .6, .08);
	}

	private static void labels(net.minecraft.server.MinecraftServer server, ServerLevel ow) {
		BossGate.label(server, ow, HOME_GATE.offset(0, 16, 0), "ew_label_dragon", "🐉 용의 문", "#FF8A4A", "마지막 용왕이 잠든 '용의 무덤'");
		if (ow.getNearestPlayer(CX, Y, CZ, 220, false) == null) return;
		BossGate.label(server, ow, at(0, 16, DragonIsle.GATE), "ew_label_drg_gate", "🐉 천공성으로", "#FFC94A", "문을 지나면 천공성 7층");
		BossGate.label(server, ow, at(0, 13, 74), "ew_label_drg_mouth", "용왕의 입", "#FF7A3A", "입 안을 지나면 갈비뼈 제단");
		BossGate.label(server, ow, ALTAR.offset(0, 5, 0), "ew_label_drg_altar", "🐉 용왕의 제단", "#FF5A3A", "우클릭: 용의 비늘 12개를 바쳐 수호룡 깨우기");
		String[] n = {"비늘 상인", "뼈 대장간"}, s = {"용의 비늘로 물건 바꾸기", "장비 · 강화 재료"};
		for (int i = 0; i < 2; i++) BossGate.label(server, ow, at(DragonIsle.STALL[i][0], 8, DragonIsle.STALL[i][1]), "ew_label_drg_s" + i, n[i], "#FFD9A0", s[i]);
	}

	// ---------------- 몬스터 ----------------
	private static void spawn(ServerLevel l, ServerPlayer p) {
		if (!inside(p.getX(), p.getZ()) || p.getY() < Y - 30 || Math.hypot(p.getX() - CAMP[0], p.getZ() - CAMP[1]) < 18) return;
		if (com.elementalweapons.chronos.DragonAltar.fighting()) return;
		if (l.getEntitiesOfClass(ElementalMob.class, p.getBoundingBox().inflate(48, 24, 48)).size() >= 9) return;
		RandomSource r = l.getRandom();
		for (int i = 0; i < 5; i++) {
			double a = r.nextDouble() * Math.PI * 2, q = 14 + r.nextDouble() * 24;
			int x = (int) Math.floor(p.getX() + Math.cos(a) * q), z = (int) Math.floor(p.getZ() + Math.sin(a) * q);
			if (Math.hypot(x - CX, z - CZ) > DragonIsle.R - 8 || Math.hypot(x - CAMP[0], z - CAMP[1]) < CAMP[2] + 5 || Math.hypot(x - CX, z - CZ - DragonIsle.ALTAR) < 17 || !l.hasChunkAt(new BlockPos(x, 0, z))) continue;
			int y = (int) Math.floor(p.getY()) + 8; BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(x, y, z);
			for (int k = 0; k < 24 && !l.getBlockState(b).isSolid(); k++) b.move(0, -1, 0);   // 뼈 지붕 위가 아니라 사람이 선 높이의 땅
			if (!l.getBlockState(b).isSolid() || !l.getFluidState(b.above()).isEmpty() || !l.isEmptyBlock(b.above()) || !l.isEmptyBlock(b.above(2))) continue;
			var def = ModMobs.DRAGON.get(r.nextInt(ModMobs.DRAGON.size()));
			if (!(ModMobs.MOBS.get(def.id()).create(l, EntitySpawnReason.NATURAL) instanceof Mob m)) continue;
			m.snapTo(x + .5, b.getY() + 1, z + .5, r.nextFloat() * 360, 0);
			if (l.noCollision(m)) { l.addFreshEntity(m); return; }
		}
	}
	/** 5분마다 캐낸 원석이 다시 자람 */
	private static void regrow(ServerLevel l) {
		if (l.getNearestPlayer(CX, Y, CZ, 200, false) == null) return;
		for (int[] o : ores) { BlockPos p = at(o[0], o[1], o[2]); if (l.isLoaded(p) && l.getBlockState(p).isAir() && l.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty()) l.setBlock(p, TownModel.st("ew:dragon_ore"), Block.UPDATE_CLIENTS); }
	}

	/** 점검: 모르는 블록, 원석 수, 다른 섬과의 거리, 설 자리, 문에서 제단까지 걸어서 갈 수 있는지 */
	public static String check() {
		StringBuilder bad = new StringBuilder(); DragonIsle d = new DragonIsle(); d.build();
		if (!TownModel.UNKNOWN.isEmpty()) bad.append(" 모르는블록").append(TownModel.UNKNOWN);
		if (d.ores.size() < 60) bad.append(" 원석").append(d.ores.size());
		for (var o : SkyLayout.ISLANDS) if (Math.hypot(o.x - CX, o.z - CZ) < o.r + DragonIsle.R + 30) bad.append(" 겹침").append((int) o.x).append(',').append((int) o.z);
		for (int[] q : new int[][]{DragonIsle.STALL[0], DragonIsle.STALL[1], {0, DragonIsle.ARRIVE}}) if (!stand(d, q[0], d.g(q[0], q[1]), q[1])) bad.append(" 자리").append(q[0]).append(',').append(q[1]);
		int last = d.g(0, DragonIsle.ARRIVE);
		for (int z = DragonIsle.ARRIVE; z >= DragonIsle.ALTAR + 3; z--) {   // 야영지 모닥불은 옆으로 돌아감
			int x = Math.abs(z - DragonIsle.CAMP) < 8 ? 3 : 0, found = -99; for (int y = last + 1; y >= last - 2 && found == -99; y--) if (stand(d, x, y, z)) found = y;
			if (found == -99) { bad.append(" 길막힘z").append(z); break; } last = found;
		}
		return bad.toString();
	}
	private static boolean stand(DragonIsle d, int x, int y, int z) { return solid(d.get(x, y, z)) && !solid(d.get(x, y + 1, z)) && !solid(d.get(x, y + 2, z)); }
	private static boolean solid(BlockState b) { return b != null && b.isSolid(); }
}
