package com.elementalweapons.world.sky;

import java.util.HashSet;
import java.util.Set;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.elementalweapons.ElementalWeaponsMod;

/** 균열 결투장(지역 본섬의 원형 무대) 안으로 뻗어 들어온 나무·잎·덩굴을 치움. 이미 만들어진 세계에도 적용되고, 다시 자라지도 않음 */
public final class ArenaSweep {
	private ArenaSweep() {}

	private static final double RAD = Arenas.R + 3.5;
	private static final int UP = 40;
	private static final Set<Long> SWEPT = new HashSet<>();
	public static int removed;

	/** 결투장 안쪽 공간인지 */
	public static boolean inside(int x, int y, int z) {
		Arenas.Arena a = Arenas.near(x, z, RAD);
		return a != null && y > a.floor() && y <= a.floor() + UP;
	}

	private static boolean litter(BlockState s) {
		if (s.isAir()) return false;
		if (s.getBlock() instanceof LeavesBlock || s.getBlock() instanceof VegetationBlock || s.is(Blocks.VINE)) return true;
		String id = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
		return id.equals("leaf_litter") || id.equals("bee_nest") || s.is(BlockTags.LOGS) && !id.startsWith("stripped_");   // 껍질 벗긴 통나무는 무대 기둥
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(ArenaSweep::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> SWEPT.clear());
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 10 != 3) return;
		ServerLevel ow = server.overworld();
		if (!ModSky.active(ow)) return;
		for (ServerPlayer p : ow.players()) {
			Arenas.Arena a = Arenas.near(p.getX(), p.getZ(), 220);
			if (a != null) sweep(ow, a, 2);
		}
	}

	/** 점검: 무대 위에 나뭇잎을 놓고 치워지는지 */
	public static String trial(ServerLevel l) {
		Arenas.Arena a = Arenas.near(SkyLayout.REGION_CENTER[0][0], SkyLayout.REGION_CENTER[0][1], 600); if (a == null) return " 결투장 없음";
		BlockPos b = new BlockPos(a.x(), a.floor() + 6, a.z()); l.getChunk(b); SWEPT.remove((long) (b.getX() >> 4) << 32 | (b.getZ() >> 4) & 0xFFFFFFFFL);
		l.setBlock(b, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), Block.UPDATE_CLIENTS); sweep(l, a, 99);
		return l.getBlockState(b).isAir() ? "" : " 결투장 나뭇잎";
	}

	/** 불러온 청크마다 한 번씩만 (한 번에 max개) */
	public static void sweep(ServerLevel ow, Arenas.Arena a, int max) {
		int r = (int) Math.ceil(RAD);
		for (int cx = a.x() - r >> 4; cx <= a.x() + r >> 4; cx++) for (int cz = a.z() - r >> 4; cz <= a.z() + r >> 4; cz++) {
			long key = (long) cx << 32 | cz & 0xFFFFFFFFL;
			if (SWEPT.contains(key) || ow.getChunkSource().getChunkNow(cx, cz) == null) continue;
			SWEPT.add(key);
			int n = 0;
			BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
			BlockState ground = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(SkyPainter.ARENA_PAL[a.region()][1])).defaultBlockState();
			for (int x = cx << 4; x < (cx << 4) + 16; x++) for (int z = cz << 4; z < (cz << 4) + 16; z++) {
				if (Math.hypot(x - a.x(), z - a.z()) > RAD) continue;
				for (int y = a.floor() + UP; y > a.floor(); y--) {
					if (!litter(ow.getBlockState(m.set(x, y, z)))) continue;
					ow.setBlock(m, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
					n++;
				}
				BlockState f = ow.getBlockState(m.set(x, a.floor(), z));   // 나무가 무대 바닥을 흙으로 바꿔 놓은 자리
				if (f.is(Blocks.DIRT) || f.is(Blocks.GRASS_BLOCK) || f.is(Blocks.ROOTED_DIRT) || f.is(Blocks.PODZOL)) ow.setBlock(m, ground, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			}
			if (n > 0) { removed += n; ElementalWeaponsMod.LOGGER.info("[SKY] 균열 결투장 {} 나뭇잎·나무 {}칸 치움", a.boss(), n); }
			if (--max <= 0) return;
		}
	}
}
