package com.elementalweapons.world.sky;

import java.util.LinkedHashSet;
import java.util.Set;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import com.elementalweapons.ElementalWeaponsMod;

/**
 * 이미 만들어진 세계의 나무도 새 모양으로 바꿈. 땅이 불릴 때 옛 모양(곧은 줄기 + 둥근 잎)만 찾아서 그 자리에 새 나무를 세움.
 * 사람이 놓은 통나무·잎과 건물은 건드리지 않음.
 */
public final class TreeChange {
	private TreeChange() {}

	static final int LIVE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	/** 천공성 땅의 나무를 바꾸었는지 */
	public static final AttachmentType<Integer> CITADEL = AttachmentRegistry.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("capital_trees"));
	private static final Set<Long> QUEUE = new LinkedHashSet<>();
	/** 이번에 새로 놓은 자리: 옆 나무를 지울 때 함께 지우지 않게 */
	private static final LongOpenHashSet FRESH = new LongOpenHashSet();
	static int changed;

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> { QUEUE.clear(); FRESH.clear(); changed = 0; });
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, isNew) -> {
			if (!ModSky.active(level)) return;
			int x = chunk.getPos().getMinBlockX(), z = chunk.getPos().getMinBlockZ();
			if (Math.abs(x) > 6000 || Math.abs(z) > 6000) return;
			if (castle(x, z)) { if (isNew) chunk.setAttached(CITADEL, 1); else if (chunk.getAttached(CITADEL) == null) QUEUE.add(key(x >> 4, z >> 4)); }
			else if (!isNew) QUEUE.add(key(x >> 4, z >> 4));
		});
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> { if (!QUEUE.isEmpty() && level == level.getServer().overworld()) QUEUE.remove(key(chunk.getPos().getMinBlockX() >> 4, chunk.getPos().getMinBlockZ() >> 4)); });
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (QUEUE.isEmpty()) return;
			ServerLevel ow = server.overworld();
			if (!ModSky.active(ow) || ModSky.OLD_WORLD) { QUEUE.clear(); return; }
			try { long t0 = System.nanoTime(); for (int i = 0; i < 24 && System.nanoTime() - t0 < 2_000_000L && step(ow); i++); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[TREE] 나무 바꾸기 오류", t); }
		});
	}
	private static boolean castle(int x, int z) { return Math.abs(x + 8) <= 128 && Math.abs(z + 8) <= 128; }
	private static long key(int cx, int cz) { return (long) cx << 32 | cz & 0xffffffffL; }

	/** 플레이어와 가까운 땅부터 한 조각. 둘레 땅이 모두 불려 있어야 함 */
	private static boolean step(ServerLevel ow) {
		long best = 0; double bd = Double.MAX_VALUE; LevelChunk c = null;
		for (long k : QUEUE) {
			int cx = (int) (k >> 32), cz = (int) k; double x = cx * 16 + 8, z = cz * 16 + 8, d = 1e12;
			for (ServerPlayer p : ow.players()) d = Math.min(d, (p.getX() - x) * (p.getX() - x) + (p.getZ() - z) * (p.getZ() - z));
			if (d >= bd) continue;
			boolean all = true; for (int a = -1; a <= 1 && all; a++) for (int b = -1; b <= 1; b++) if (ow.getChunkSource().getChunkNow(cx + a, cz + b) == null) { all = false; break; }
			if (!all) continue;
			bd = d; best = k; c = ow.getChunkSource().getChunkNow(cx, cz);
		}
		if (c == null) return false;
		QUEUE.remove(best); int x0 = (int) (best >> 32) << 4, z0 = (int) best << 4;
		if (castle(x0, z0)) { new Capital(ow, x0, z0).retree(); c.setAttached(CITADEL, 1); return true; }
		for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
			int top = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1; if (top < 40) continue;
			BlockState s = ow.getBlockState(new BlockPos(x, top, z));
			for (int k = 0; k < Trees.WOOD.length; k++) if (s.is(Trees.log(k).getBlock())) { if (k == EMBER) { fork(ow, new BlockPos(x, top, z)); break; } int base = old(ow, x, top, z, k); if (base > Integer.MIN_VALUE) swap(ow, new BlockPos(x, base, z), top, k); break; }
		}
		if (FRESH.size() > 400_000) FRESH.clear();
		return true;
	}

	/** 옛 모양이면 밑동 높이. 곧은 외줄기(4~13칸) + 꼭대기에 저절로 자란 잎 + 둘레에 다른 통나무 없음 */
	private static int old(ServerLevel l, int x, int top, int z, int kind) {
		Block log = Trees.log(kind).getBlock(), leaf = Trees.leaves(kind).getBlock(); BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(); int y = top;
		for (; top - y < 15; y--) {
			BlockState s = l.getBlockState(m.set(x, y, z)); if (!s.is(log)) break;
			if (s.getValueOrElse(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Y) != net.minecraft.core.Direction.Axis.Y || Regrow.isPlaced(l, m)) return Integer.MIN_VALUE;
			for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if ((a != 0 || b != 0) && l.getBlockState(m.set(x + a, y, z + b)).is(net.minecraft.tags.BlockTags.LOGS)) return Integer.MIN_VALUE;
		}
		int n = top - y; if (n < 4 || n > 13 || !l.getBlockState(m.set(x, y, z)).isSolid()) return Integer.MIN_VALUE;
		for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (l.getBlockState(m.set(x + a, top + 1, z + b)).is(net.minecraft.tags.BlockTags.LOGS)) return Integer.MIN_VALUE;   // 이어지는 가지가 있으면 새 나무
		int near = 0; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) for (int k = -2; k <= 1; k++) { BlockState s = l.getBlockState(m.set(x + a, top + k, z + b)); if (s.is(leaf) && !s.getValueOrElse(LeavesBlock.PERSISTENT, false)) near++; }
		return near >= 12 ? y + 1 : Integer.MIN_VALUE;
	}

	private static final int EMBER = 2;
	/** 불 지역의 옛 나무는 줄기가 갈라짐: 이어진 통나무를 모아서 모두 세로이고 밑동이 하나면 옛 나무 */
	private static void fork(ServerLevel l, BlockPos at) {
		Block log = Trees.log(EMBER).getBlock(), leaf = Trees.leaves(EMBER).getBlock();
		java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>(); Set<BlockPos> all = new java.util.HashSet<>(); q.add(at); all.add(at); BlockPos base = at;
		while (!q.isEmpty()) {
			BlockPos p = q.poll(); if (all.size() > 18 || Regrow.isPlaced(l, p) || l.getBlockState(p).getValueOrElse(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Y) != net.minecraft.core.Direction.Axis.Y) return;
			if (p.getY() < base.getY()) base = p;
			for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) for (int c = -1; c <= 1; c++) { BlockPos n = p.offset(a, c, b); if (!all.contains(n) && l.getBlockState(n).is(log)) { all.add(n); q.add(n); } }
		}
		if (all.size() < 4 || !l.getBlockState(base.below()).isSolid()) return;
		int near = 0, top = base.getY(); for (BlockPos p : all) { if (p.getY() == base.getY() && !p.equals(base)) return; top = Math.max(top, p.getY()); if (l.getBlockState(p.above()).is(leaf)) near++; }
		if (near == 0 || Outposts.townLand(base.getX(), base.getZ())) return;
		for (BlockPos p : all) clear(l, p);
		for (BlockPos p : all) if (p.getY() >= base.getY() + 2) for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) for (int c = -1; c <= 2; c++) { BlockPos n = p.offset(a, c, b); if (l.getBlockState(n).is(leaf) && !FRESH.contains(n.asLong())) clear(l, n); }
		plant(l, base, EMBER);
	}
	/** 지우고, 그 위에 쌓인 눈도 함께 */
	private static void clear(ServerLevel l, BlockPos p) { if (l.getBlockState(p.above()).is(Blocks.SNOW)) l.setBlock(p.above(), Blocks.AIR.defaultBlockState(), LIVE); l.setBlock(p, Blocks.AIR.defaultBlockState(), LIVE); }

	private static void swap(ServerLevel l, BlockPos base, int top, int kind) {
		if (Outposts.townLand(base.getX(), base.getZ())) return;
		Block leaf = Trees.leaves(kind).getBlock(); BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int y = base.getY(); y <= top; y++) clear(l, new BlockPos(base.getX(), y, base.getZ()));
		for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) for (int y = top - 5; y <= top + 3; y++) {
			BlockState s = l.getBlockState(m.set(base.getX() + a, y, base.getZ() + b));
			if (s.is(leaf) && !s.getValueOrElse(LeavesBlock.PERSISTENT, false) && !FRESH.contains(m.asLong())) clear(l, m.immutable());
		}
		plant(l, base, kind);
	}

	private static void plant(ServerLevel l, BlockPos base, int kind) {
		var people = l.getEntitiesOfClass(ServerPlayer.class, new AABB(base).inflate(12, 20, 12)).stream().map(p -> p.getBoundingBox().inflate(.3)).toList();   // 사람이 선 자리에는 놓지 않음
		int seed = base.getX() * 73856093 ^ base.getZ() * 83492791; seed = (seed ^ seed >>> 13) * 0x5bd1e995; seed = (seed ^ seed >>> 15) & 0x7fffffff;
		Trees.grow(l, base, kind, seed, LIVE, p -> { AABB box = new AABB(p); for (AABB q : people) if (q.intersects(box)) return false; FRESH.add(p.asLong()); return true; });
		changed++;
	}

	// ================================================================ 시험
	/** 나무 모양이 땅 조각 경계를 넘지 않는지, 옛 나무만 찾아서 한 번만 바꾸는지 (문제 글, 없으면 빈 글) */
	public static String check(ServerLevel l) {
		StringBuilder bad = new StringBuilder();
		for (int k = 0; k < Trees.WOOD.length; k++) for (int size = 0; size < 3; size++) for (int seed = 0; seed < 60; seed++) {
			int wide = 0, high = 0, logs = 0; var cells = new Trees.Shape(k, size, seed * 7919 + 13).cells;
			for (var e : cells.entrySet()) { long q = e.getKey(); wide = Math.max(wide, Math.max(Math.abs(BlockPos.getX(q)), Math.abs(BlockPos.getZ(q)))); high = Math.max(high, BlockPos.getY(q)); if (e.getValue() < 3) logs++; }
			if (wide > 12 || high > 24 || logs < 6 || cells.size() - logs < 25 || cells.getOrDefault(0L, 9) > 2) { bad.append(" 모양:").append(Trees.WOOD[k]).append(size).append('/').append(wide).append('/').append(high).append('/').append(cells.size()); break; }
		}
		BlockPos at = new BlockPos(60, 292, 60); java.util.Map<BlockPos, BlockState> before = new java.util.HashMap<>();
		for (BlockPos p : BlockPos.betweenClosed(at.offset(-14, -1, -14), at.offset(14, 26, 14))) before.put(p.immutable(), l.getBlockState(p));
		for (int k = 0; k < Trees.WOOD.length; k++) {
			for (BlockPos p : before.keySet()) l.setBlock(p, p.getY() < at.getY() ? Blocks.DIRT.defaultBlockState() : Blocks.AIR.defaultBlockState(), LIVE);
			int top = at.getY() + 5; BlockState log = Trees.log(k), leaf = Trees.leaves(k); BlockPos tip = new BlockPos(at.getX() + (k == EMBER ? 1 : 0), top, at.getZ());
			for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int c = -2; c <= 1; c++) l.setBlock(tip.offset(a, c, b), leaf, LIVE);
			for (int y = at.getY(); y <= top; y++) l.setBlock(new BlockPos(y > at.getY() + 3 ? tip.getX() : at.getX(), y, at.getZ()), log, LIVE);
			int was = changed;
			if (k == EMBER) fork(l, tip); else { int base = old(l, tip.getX(), top, tip.getZ(), k); if (base != at.getY()) { bad.append(" 못찾음:").append(Trees.WOOD[k]); continue; } swap(l, at, top, k); }
			if (changed != was + 1) { bad.append(" 안바뀜:").append(Trees.WOOD[k]); continue; }
			int again = changed;   // 새 나무는 다시 바꾸지 않아야 함
			for (BlockPos p : before.keySet()) if (l.getBlockState(p).is(log.getBlock()) && !l.getBlockState(p.above()).is(log.getBlock())) { if (k == EMBER) fork(l, p); else if (old(l, p.getX(), p.getY(), p.getZ(), k) > Integer.MIN_VALUE) changed++; }
			if (changed != again || !l.getBlockState(at).is(log.getBlock())) bad.append(" 또바뀜:").append(Trees.WOOD[k]);
		}
		before.forEach((p, st) -> l.setBlock(p, st, LIVE)); changed = 0;
		return bad.toString();
	}
}
