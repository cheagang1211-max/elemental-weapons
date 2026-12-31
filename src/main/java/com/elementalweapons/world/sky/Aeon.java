package com.elementalweapons.world.sky;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.skill.AeonArts;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;

/**
 * 에온 (그리스어로 '영겁'): 크로노스와 토포스 사이, 시간과 공간이 맞닿은 작은 섬 (설계는 AeonIsle).
 *  · 토포스를 다 지은 뒤 조용히 지어 넣음 (한 번만, 지금 세계에도 생김)
 *  · 전직 교관의 '시공술사 전직'에서만 갈 수 있고, 남쪽 문으로 천공성에 돌아옴
 *  · 가운데 제단에서 시공술사 전용 전직 시험 (chronos/AeonTrial, growth/Fusion)
 */
public final class Aeon {
	private Aeon() {}
	public static final int Y = 176, CX, CZ;
	static {
		double a = Math.atan2(SkyLayout.ABYSS_Z, SkyLayout.ABYSS_X) - Math.PI * .75;
		CX = (int) Math.round(Math.cos(a) * 2960 / 16) * 16 + 8; CZ = (int) Math.round(Math.sin(a) * 2960 / 16) * 16 + 8;
	}
	private static final int VERSION = 1;
	private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> BIOME = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, ElementalWeaponsMod.id("topos"));
	public static final AttachmentType<Integer> BUILT = AttachmentRegistry.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("aeon_built"));
	public static final BlockPos ALTAR = new BlockPos(CX, Y + 2, CZ);
	public static final Vec3 ARRIVE = new Vec3(CX + .5, Y + 1, CZ + AeonIsle.ARRIVE + .5);
	public static volatile boolean done;
	private static volatile AeonIsle design;
	private static ArrayDeque<int[]> queue;
	private static int total;

	public static boolean inside(double x, double z) { return Math.hypot(x - CX, z - CZ) < AeonIsle.R + 30; }
	public static int percent() { return done ? 100 : total == 0 || queue == null ? 0 : 100 - queue.size() * 100 / total; }

	public static void initialize() {
		com.elementalweapons.chronos.AeonTrial.initialize();
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ServerLevel ow = server.overworld(); done = false; design = null; queue = null; total = 0;
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) return;
			done = ow.getAttachedOrElse(BUILT, 0) >= VERSION; if (done) return;
			Thread t = new Thread(() -> { try { AeonIsle d = new AeonIsle(); d.build(); design = d; ElementalWeaponsMod.LOGGER.info("[AEON] 설계 준비 (자리 {} {})", CX, CZ); } catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[AEON] 설계 오류", e); } }, "elementalweapons-aeon");
			t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel ow = server.overworld(); if (!ModSky.active(ow) || ModSky.OLD_WORLD) return; int t = server.getTickCount();
			try {
				if (design != null && Topos.done) for (int i = 0; i < Math.max(1, Chronos.RUSH) && design != null; i++) if (Chronos.RUSH > 0 || t % 4 == 3) step(ow);
				if (!done) return;
				if (t % 4 == 2) door(ow, t);
				if (t % 100 == 57 && ow.getNearestPlayer(CX, Y, CZ, 160, false) != null) {
					BossGate.label(server, ow, new BlockPos(CX, Y + 16, CZ + AeonIsle.GATE), "ew_label_aeon_gate", "◈ 천공성으로", "#7FE0E8", "문을 지나면 천공성 7층");
					BossGate.label(server, ow, ALTAR.offset(0, 4, 0), "ew_label_aeon_altar", "∞ 시공의 제단", "#FFD87A", "우클릭: 시공술사 전직 · 시험");
				}
			} catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[AEON] 오류", e); }
		});
	}

	private static void step(ServerLevel ow) {
		AeonIsle d = design;
		if (queue == null) {
			List<int[]> all = new ArrayList<>(); for (int x = -AeonIsle.HALF; x < AeonIsle.HALF; x += 16) for (int z = -AeonIsle.HALF; z < AeonIsle.HALF; z += 16) all.add(new int[]{x, z});
			all.sort(java.util.Comparator.comparingDouble(c -> Math.hypot(c[0] + 8, c[1] + 8))); queue = new ArrayDeque<>(all); total = all.size();
		}
		int[] c = queue.poll();
		if (c != null) {
			var ch = ow.getChunk(CX + c[0] >> 4, CZ + c[1] >> 4); var sky = ow.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME).getOrThrow(BIOME);
			ch.fillBiomesFromNoise((x, y, z) -> sky); ch.markUnsaved(); ow.getChunkSource().chunkMap.resendBiomesForChunks(List.of(ch));
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
			d.chunk(c[0], c[1], (x, y, z, s) -> { p.set(CX + x, Y + y, CZ + z); if (!s.isAir() || !ow.isEmptyBlock(p)) ow.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE); });
		}
		if (!queue.isEmpty()) return;
		design = null; queue = null; ow.setAttached(BUILT, VERSION); done = true; ElementalWeaponsMod.LOGGER.info("[AEON] 에온 완성");
	}

	/** 남쪽 문: 지나면 천공성 7층으로 */
	private static void door(ServerLevel ow, int t) {
		Vec3 c = new Vec3(CX + .5, Y + 7.5, CZ + AeonIsle.GATE + .5); if (ow.getNearestPlayer(c.x, c.y, c.z, 60, false) == null) return;
		if (t % 20 == 2) for (int k = -1; k <= 1; k += 2) CombatFxNet.vfx(ow, new CombatFxNet.Vfx(AeonArts.GATE, (float) c.x, (float) c.y, (float) c.z + k * .2F, 0, 0, k, 3.6F, AeonArts.TEAL, 30, 0, 0));
		for (ServerPlayer p : ow.players()) if (!p.isSpectator() && p.isAlive() && Math.abs(p.getZ() - c.z) < 1 && Math.abs(p.getX() - c.x) < 5 && Math.abs(p.getY() - c.y) < 7.4) go(p, new Vec3(.5, Annex.Y7 + 1, Topos.HOME_GATE.getZ() - 5.5), 180);
	}
	/** 에온으로 (전직 교관에게서) */
	public static boolean enter(ServerPlayer p) {
		if (!done) { p.sendOverlayMessage(Component.literal("∞ 에온으로 가는 길이 아직 이어지는 중입니다… " + percent() + "% 잠시 뒤에 다시 와 주세요").withStyle(s -> s.withColor(AeonArts.TEAL))); return false; }
		if (p.level() != p.level().getServer().overworld()) return false;
		go(p, ARRIVE, 180);
		p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20)); p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("시간과 공간이 맞닿은 곳").withStyle(ChatFormatting.GRAY)));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("∞ 에온").withStyle(s -> s.withColor(AeonArts.TEAL).withBold(true)))); return true;
	}
	private static void go(ServerPlayer p, Vec3 to, float yaw) {
		ServerLevel l = (ServerLevel) p.level(); if (p.isPassenger()) p.stopRiding();
		p.teleportTo(to.x, to.y, to.z); p.setYRot(yaw); p.setYHeadRot(yaw); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance(); p.connection.teleport(to.x, to.y, to.z, yaw, 0);
		Fx.sound(l, to, SoundEvents.PLAYER_TELEPORT, 1F, 1.2F); Fx.sound(l, to, SoundEvents.BELL_RESONATE, .9F, 1.2F);
	}

	/** 점검: 모르는 블록, 다른 섬과의 거리, 문에서 제단까지 걸어갈 수 있는지 */
	public static String check() {
		StringBuilder bad = new StringBuilder(); AeonIsle d = new AeonIsle(); d.build();
		if (!TownModel.UNKNOWN.isEmpty()) bad.append(" 에온 모르는블록").append(TownModel.UNKNOWN);
		for (var o : SkyLayout.ISLANDS) if (Math.hypot(o.x - CX, o.z - CZ) < o.r + AeonIsle.R + 40) bad.append(" 에온 겹침").append((int) o.x).append(',').append((int) o.z);
		for (int z = AeonIsle.ARRIVE; z >= 5; z--) { BlockState f = d.get(1, 0, z); if (f == null || !f.isSolid() || !d.empty(1, 1, z) || !d.empty(1, 2, z)) { bad.append(" 에온 길막힘z").append(z); break; } }
		return bad.toString();
	}
}
