package com.elementalweapons.world.sky;

import java.util.LinkedHashSet;
import java.util.Set;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import com.elementalweapons.ElementalWeaponsMod;

/**
 * 이미 만들어진 세계의 원소 마을을 새 설계로 바꿈.
 * 마을 근처 청크가 불릴 때 청크마다 딱 한 번만 다시 짓고 표시를 남김.
 * 물건이 든 상자·통은 그대로 남겨 둠.
 */
public final class TownRebuild {
	private TownRebuild() {}

	private static final int VERSION = 2;
	public static final AttachmentType<Integer> BUILT = AttachmentRegistry.<Integer>builder()
			.persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("town_built"));

	private static final Set<Long> QUEUE = new LinkedHashSet<>();
	private static int rebuilt, kept;

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			if (!ModSky.active(server.overworld())) return;
			Thread t = new Thread(() -> {   // 설계도를 미리 그려 둠 (게임을 멈추지 않게 뒤에서)
				long t0 = System.nanoTime();
				try { for (int k = 0; k < 7; k++) Outposts.town(k); ElementalWeaponsMod.LOGGER.info("[TOWN] 원소 마을 설계 준비 {}ms", (System.nanoTime() - t0) / 1_000_000); }
				catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[TOWN] 설계 오류", e); }
			}, "elementalweapons-towns");
			t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> { QUEUE.clear(); rebuilt = kept = 0; });
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, isNew) -> {   // 새 땅도 한 번 더 훑음: 나중에 생긴 옆 땅의 나뭇잎이 넘어와 있을 수 있음
			if (!ModSky.active(level) || !Outposts.townChunk(chunk.getPos().getMinBlockX(), chunk.getPos().getMinBlockZ())) return;
			Integer v = chunk.getAttached(BUILT);
			if (v == null || v < VERSION) QUEUE.add(key(chunk.getPos().getMinBlockX() >> 4, chunk.getPos().getMinBlockZ() >> 4));
		});
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> { if (!QUEUE.isEmpty() && level == level.getServer().overworld()) QUEUE.remove(key(chunk.getPos().getMinBlockX() >> 4, chunk.getPos().getMinBlockZ() >> 4)); });
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (QUEUE.isEmpty()) return;
			ServerLevel ow = server.overworld();
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) { QUEUE.clear(); return; }
			try { step(ow); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[TOWN] 다시 짓기 오류", t); }
		});
	}

	private static long key(int cx, int cz) { return (long) cx << 32 | cz & 0xffffffffL; }

	/** 플레이어와 가장 가까운 청크부터, 한 번에 하나씩 */
	private static void step(ServerLevel ow) {
		long best = 0; double bd = Double.MAX_VALUE; boolean found = false;
		LevelChunk c = null;
		for (long k : QUEUE) {
			double x = (int) (k >> 32) * 16 + 8, z = (int) k * 16 + 8, d = 1e9;
			for (ServerPlayer p : ow.players()) d = Math.min(d, (p.getX() - x) * (p.getX() - x) + (p.getZ() - z) * (p.getZ() - z));
			if (found && d >= bd) continue;
			LevelChunk now = ow.getChunkSource().getChunkNow((int) (k >> 32), (int) k);
			if (now == null) continue;   // 아직 덜 불렸거나 내려가는 중: 목록에 두고 기다림
			bd = d; best = k; found = true; c = now;
		}
		int cx = (int) (best >> 32), cz = (int) best, minX = cx << 4, minZ = cz << 4;
		if (c == null) return;
		if (!Outposts.townsReady(minX, minZ)) return;
		QUEUE.remove(best);
		Outposts.W w = new Outposts.W(ow, minX, minZ);
		w.live = true;
		Integer had = c.getAttached(BUILT);
		if (had != null && had == 1) Outposts.stampTowns(w, true);   // 새 마을은 이미 있음: 광산과 장치만 더함
		else {
			Regrow.forget(ow, minX, minZ);
			Outposts.stampTowns(w, false);
			Outposts.tidyTowns(ow, minX, minZ);
		}
		c.setAttached(BUILT, VERSION);
		c.markUnsaved();
		rebuilt++; kept += w.kept;
		for (ServerPlayer p : ow.players()) {   // 벽 속에 끼지 않게
			if (p.isSpectator() || p.getX() < minX - 1 || p.getX() > minX + 17 || p.getZ() < minZ - 1 || p.getZ() > minZ + 17 || ow.noCollision(p)) continue;
			p.teleportTo(p.getX(), ow.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ()) + 0.1, p.getZ());
		}
		if (QUEUE.isEmpty()) ElementalWeaponsMod.LOGGER.info("[TOWN] 마을 청크 확인·정리 {}개 (물건이 들어 있어 남겨 둔 상자 {}개)", rebuilt, kept);
	}
}
