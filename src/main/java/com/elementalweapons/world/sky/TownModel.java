package com.elementalweapons.world.sky;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * 마을 하나를 통째로 메모리에 설계해 두는 모형. 좌표는 마을 중심 기준(x, z)과 광장 바닥 기준 높이(y, 0 = 땅 블록).
 * 청크마다 여기서 필요한 만큼만 찍어 내므로 새로 만들어지는 땅과 이미 있는 땅에 똑같은 마을이 나옴.
 */
final class TownModel {
	/** 마을 안쪽 / 자연 지형과 이어지는 바깥 테두리 / 모형 한 변의 절반 */
	static final int RI = 66, RO = 78, S = 90;
	static final int BOT = -46, TOP = 90;
	private static final int N = 2 * S + 1, H = TOP - BOT;

	final int cx, Y, cz, rg;
	/** 길이 들어오는 방향들 (라디안) */
	final double[] gates;
	private final short[] cells = new short[N * N * H];
	private final List<BlockState> palette = new ArrayList<>();
	private final Map<BlockState, Short> ids = new HashMap<>();
	/** 기둥마다 땅 높이 (Integer.MIN_VALUE = 마을이 아님) 와 비워야 할 높이 */
	final int[] ground = new int[N * N], natural = new int[N * N];
	private final int[] clear = new int[N * N];
	/** 길·집터 표시 (겹쳐 짓지 않게) */
	final boolean[] path = new boolean[N * N], busy = new boolean[N * N];
	record Sign(int x, int y, int z, int rot, String[] text) {}
	final List<Sign> signs = new ArrayList<>();
	BlockPos merchant, smith;   // 모형 좌표
	/** 집터 {x, z, 문 방향, 반지름} */
	final List<int[]> lots = new ArrayList<>();
	/** 광산: 판 자리, 광맥(칸 → 원석), 기술 장치·장인 자리, 상승기류 {x, z, 아래, 위} */
	final java.util.BitSet dug = new java.util.BitSet();
	final Map<Integer, BlockState> ores = new HashMap<>();
	final List<Sign> signs2 = new ArrayList<>();
	BlockPos device, artisan;
	int[] lift;
	/** 광산과 장치를 더하며 바뀐 칸: 이미 마을이 들어선 땅에는 이것만 찍음 (사람들이 고쳐 지은 곳을 지키려고) */
	private java.util.BitSet fresh = new java.util.BitSet();

	TownModel(int cx, int Y, int cz, int rg, double[] gates) {
		this.cx = cx; this.Y = Y; this.cz = cz; this.rg = rg; this.gates = gates;
		palette.add(null); palette.add(Blocks.AIR.defaultBlockState()); ids.put(palette.get(1), (short) 1);
		Arrays.fill(ground, Integer.MIN_VALUE);
		for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) {
			int s = SkyLayout.surfaceTop(cx + x, cz + z);
			natural[col(x, z)] = s == Integer.MIN_VALUE ? Integer.MIN_VALUE : s - Y;
		}
	}

	// ---------------- 칸 ----------------
	static boolean inside(int x, int z) { return x >= -S && x <= S && z >= -S && z <= S; }
	static int col(int x, int z) { return (x + S) * N + z + S; }
	static int cell(int x, int y, int z) { return ((x + S) * N + z + S) * H + y - BOT; }
	static int cellX(int c) { return c / H / N - S; }
	static int cellY(int c) { return c % H + BOT; }
	static int cellZ(int c) { return c / H % N - S; }
	short[] copy() { return cells.clone(); }
	void fresh(short[] before) { for (int i = 0; i < cells.length; i++) if (cells[i] != before[i]) fresh.set(i); }
	private static boolean ok(int x, int y, int z) { return inside(x, z) && y >= BOT && y < TOP; }

	BlockState get(int x, int y, int z) { return ok(x, y, z) ? palette.get(cells[cell(x, y, z)]) : null; }
	boolean empty(int x, int y, int z) { BlockState s = get(x, y, z); return s == null || s.isAir(); }
	void set(int x, int y, int z, BlockState s) {
		if (!ok(x, y, z)) return;
		Short id = ids.get(s);
		if (id == null) { id = (short) palette.size(); palette.add(s); ids.put(s, id); }
		cells[cell(x, y, z)] = id;
	}
	void set(int x, int y, int z, String spec) { set(x, y, z, st(spec)); }
	void setIfEmpty(int x, int y, int z, String spec) { if (empty(x, y, z)) set(x, y, z, spec); }
	int g(int x, int z) { return inside(x, z) && ground[col(x, z)] != Integer.MIN_VALUE ? ground[col(x, z)] : 0; }

	static int h(int x, int y, int z) { int n = x * 73856093 ^ y * 19349663 ^ z * 83492791; n ^= n >>> 13; n *= 0x5bd1e995; return (n ^ n >>> 15) & 0x7fffffff; }

	private static final Map<String, BlockState> SPECS = new ConcurrentHashMap<>();
	static final java.util.Set<String> UNKNOWN = ConcurrentHashMap.newKeySet();

	/** "oak_stairs[facing=north,half=top]" 같은 글을 블록 상태로. "ew:" 로 시작하면 이 모드의 블록 */
	static BlockState st(String spec) { return SPECS.computeIfAbsent(spec, TownModel::parse); }

	private static BlockState parse(String spec) {
		int b = spec.indexOf('[');
		String id = b < 0 ? spec : spec.substring(0, b);
		boolean mod = id.startsWith("ew:");
		BlockState s = BuiltInRegistries.BLOCK.getValue(mod ? Identifier.fromNamespaceAndPath("elementalweapons", id.substring(3)) : Identifier.fromNamespaceAndPath("minecraft", id)).defaultBlockState();
		if (s.isAir() && !id.equals("air")) { UNKNOWN.add(id); return mod ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.STONE.defaultBlockState(); }
		if (s.getBlock() instanceof LeavesBlock) s = s.setValue(BlockStateProperties.PERSISTENT, true);
		if (b >= 0) for (String kv : spec.substring(b + 1, spec.length() - 1).split(",")) {
			int e = kv.indexOf('=');
			Property<?> p = s.getBlock().getStateDefinition().getProperty(kv.substring(0, e));
			if (p == null) { UNKNOWN.add(spec); continue; }
			s = with(s, p, kv.substring(e + 1), spec);
		}
		return s;
	}
	private static <T extends Comparable<T>> BlockState with(BlockState s, Property<T> p, String v, String spec) {
		var o = p.getValue(v);
		if (o.isEmpty()) { UNKNOWN.add(spec); return s; }
		return s.setValue(p, o.get());
	}

	// ---------------- 마무리: 울타리·담·창살·계단 잇기 ----------------
	private static boolean full(BlockState s) { return s != null && !(s.getBlock() instanceof LeavesBlock) && s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); }
	private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

	void finish() {
		hang();
		for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) {
			int top = BOT;
			for (int y = TOP - 1; y >= BOT; y--) if (cells[cell(x, y, z)] > 1) { top = y; break; }
			int c = col(x, z);
			// 예전 마을(높이 34까지)과 자연 언덕·나무를 모두 비움
			clear[c] = Math.max(top, Math.max(34, natural[c] == Integer.MIN_VALUE ? 0 : natural[c] + 36));
			for (int y = BOT; y <= top; y++) {
				BlockState s = palette.get(cells[cell(x, y, z)]);
				if (s == null) continue;
				BlockState r = join(s, x, y, z);
				if (r != s) set(x, y, z, r);
			}
		}
	}

	/** 허공에 뜬 등불을 천장까지 사슬로 이음 */
	private void hang() {
		BlockState chain = st("iron_chain");
		for (int x = -S + 1; x < S; x++) for (int z = -S + 1; z < S; z++) for (int y = BOT + 1; y < TOP - 16; y++) {
			BlockState s = get(x, y, z);
			if (s == null || !(s.getBlock() instanceof net.minecraft.world.level.block.LanternBlock && s.getValue(BlockStateProperties.HANGING) || s.is(Blocks.BELL) && !empty(x, y + 1, z) && empty(x, y - 1, z) || s.is(Blocks.OCHRE_FROGLIGHT) && alone(x, y, z) && empty(x, y - 1, z))) continue;
			int a = y + 1;
			if (!empty(x, a, z)) { if (!alone(x, a, z) || !empty(x, a + 1, z)) continue; }   // 등을 단 받침까지 떠 있을 때만
			int top = a + 1;
			while (top < a + 14 && empty(x, top, z)) top++;
			if (empty(x, top, z)) continue;
			for (int q = a; q < top; q++) set(x, q, z, chain);
		}
	}
	private boolean alone(int x, int y, int z) { return empty(x + 1, y, z) && empty(x - 1, y, z) && empty(x, y, z + 1) && empty(x, y, z - 1); }

	interface Look { BlockState at(int x, int y, int z); }
	private BlockState join(BlockState s, int x, int y, int z) { return join(this::get, s, x, y, z); }
	static BlockState join(Look m, BlockState s, int x, int y, int z) {
		Block b = s.getBlock();
		if (b instanceof FenceBlock || b instanceof IronBarsBlock) {
			for (Direction d : SIDES) {
				BlockState o = m.at(x + d.getStepX(), y, z + d.getStepZ());
				boolean link = o != null && (b instanceof FenceBlock ? o.getBlock() instanceof FenceBlock : o.getBlock() instanceof IronBarsBlock || o.getBlock() instanceof WallBlock) || full(o);
				s = s.setValue(switch (d) { case NORTH -> BlockStateProperties.NORTH; case EAST -> BlockStateProperties.EAST; case SOUTH -> BlockStateProperties.SOUTH; default -> BlockStateProperties.WEST; }, link);
			}
		} else if (b instanceof WallBlock) {
			BlockState up = m.at(x, y + 1, z);
			boolean covered = up != null && !up.isAir();
			boolean[] l = new boolean[4];
			for (int i = 0; i < 4; i++) {
				BlockState o = m.at(x + SIDES[i].getStepX(), y, z + SIDES[i].getStepZ());
				l[i] = o != null && (o.getBlock() instanceof WallBlock || o.getBlock() instanceof IronBarsBlock) || full(o);
				s = s.setValue(WallBlock.PROPERTY_BY_DIRECTION.get(SIDES[i]), !l[i] ? WallSide.NONE : covered && full(up) ? WallSide.TALL : WallSide.LOW);
			}
			boolean straight = l[0] && l[2] && !l[1] && !l[3] || l[1] && l[3] && !l[0] && !l[2];
			s = s.setValue(WallBlock.UP, !straight || covered && !full(up));
		} else if (b instanceof StairBlock) {
			s = s.setValue(BlockStateProperties.STAIRS_SHAPE, shape(m, s, x, y, z));
		}
		return s;
	}

	private static StairsShape shape(Look m, BlockState s, int x, int y, int z) {
		Direction f = s.getValue(BlockStateProperties.HORIZONTAL_FACING);
		BlockState b = m.at(x + f.getStepX(), y, z + f.getStepZ());
		if (same(b, s)) {
			Direction o = b.getValue(BlockStateProperties.HORIZONTAL_FACING);
			if (o.getAxis() != f.getAxis() && turn(m, s, x, y, z, o.getOpposite())) return o == f.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
		}
		BlockState a = m.at(x - f.getStepX(), y, z - f.getStepZ());
		if (same(a, s)) {
			Direction o = a.getValue(BlockStateProperties.HORIZONTAL_FACING);
			if (o.getAxis() != f.getAxis() && turn(m, s, x, y, z, o)) return o == f.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
		}
		return StairsShape.STRAIGHT;
	}
	private static boolean same(BlockState o, BlockState s) { return o != null && o.getBlock() instanceof StairBlock && o.getValue(BlockStateProperties.HALF) == s.getValue(BlockStateProperties.HALF); }
	private static boolean turn(Look m, BlockState s, int x, int y, int z, Direction d) {
		BlockState o = m.at(x + d.getStepX(), y, z + d.getStepZ());
		return !same(o, s) || o.getValue(BlockStateProperties.HORIZONTAL_FACING) != s.getValue(BlockStateProperties.HORIZONTAL_FACING);
	}

	// ---------------- 청크에 찍기 ----------------
	boolean touches(int minX, int minZ) { return minX + 15 >= cx - S && minX <= cx + S && minZ + 15 >= cz - S && minZ <= cz + S; }

	/** 이 마을이 바꾸는 기둥인지 (세계 좌표) */
	boolean owns(int wx, int wz) { int x = wx - cx, z = wz - cz; return inside(x, z) && ground[col(x, z)] != Integer.MIN_VALUE; }

	/** 마을이 들어서며 줄기를 잃고 둘레에 떠 있게 된 나뭇잎을 걷어 냄 */
	void tidy(net.minecraft.server.level.ServerLevel l, int minX, int minZ) {
		java.util.Set<BlockPos> safe = new java.util.HashSet<>();
		for (int wx = minX; wx < minX + 16; wx++) for (int wz = minZ; wz < minZ + 16; wz++) {
			double r = Math.hypot(wx - cx, wz - cz);
			if (r > RO + 12 || !inside(wx - cx, wz - cz) || owns(wx, wz)) continue;
			int hi = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, wx, wz), lo = Math.max(natural[col(wx - cx, wz - cz)] + Y, hi - 40);
			for (int y = hi; y > lo; y--) {
				BlockPos p = new BlockPos(wx, y, wz);
				if (l.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.LanternBlock) { lamp(l, p); continue; }
				if (safe.contains(p) || !l.getBlockState(p).is(net.minecraft.tags.BlockTags.LEAVES)) continue;
				java.util.Set<BlockPos> part = new java.util.LinkedHashSet<>();
				java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>();
				part.add(p); q.add(p);
				boolean held = false;
				while (!q.isEmpty() && !held) {
					BlockPos c = q.poll();
					for (BlockPos n : BlockPos.betweenClosed(c.offset(-1, -1, -1), c.offset(1, 1, 1))) {
						if (owns(n.getX(), n.getZ()) || part.contains(n)) continue;
						if (part.size() > 500 || safe.contains(n) || !l.isLoaded(n)) { held = true; break; }
						BlockState s = l.getBlockState(n);
						if (s.is(net.minecraft.tags.BlockTags.LEAVES)) { BlockPos k = n.immutable(); part.add(k); q.add(k); }
						else if (s.is(net.minecraft.tags.BlockTags.LOGS) || full(s)) { held = true; break; }   // 줄기나 땅에 붙어 있음
					}
				}
				if (held) safe.addAll(part);
				else for (BlockPos k : part) {
					l.setBlock(k, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
					if (l.getBlockState(k.above()).is(Blocks.SNOW)) l.setBlock(k.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);   // 잎 위에 쌓였던 눈
				}
			}
		}
	}

	/** 기둥이 마을 안쪽에 있어서 끝만 남은 길가 등불을 치움 */
	private void lamp(net.minecraft.server.level.ServerLevel l, BlockPos p) {
		java.util.Set<BlockPos> part = new java.util.LinkedHashSet<>(java.util.List.of(p));
		java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>(part);
		while (!q.isEmpty()) { BlockPos c = q.poll(); for (Direction f : Direction.values()) {
			BlockPos n = c.relative(f);
			if (owns(n.getX(), n.getZ()) || part.contains(n)) continue;
			if (!l.isLoaded(n)) return;
			if (l.getBlockState(n).isAir()) continue;
			part.add(n); q.add(n);
			if (part.size() > 4) return;   // 어딘가에 제대로 붙어 있음
		} }
		for (BlockPos k : part) l.setBlock(k, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
	}

	void stamp(Outposts.W w, boolean part) {
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int wx = Math.max(w.minX, cx - S); wx <= Math.min(w.maxX, cx + S); wx++) for (int wz = Math.max(w.minZ, cz - S); wz <= Math.min(w.maxZ, cz + S); wz++) {
			int x = wx - cx, z = wz - cz, c = col(x, z), g = ground[c];
			if (g == Integer.MIN_VALUE) continue;
			if (part) {
				int k = cell(x, BOT, z);
				for (int i = fresh.nextSetBit(k); i >= 0 && i < k + H; i = fresh.nextSetBit(i + 1)) { BlockState s = palette.get(cells[i]); if (s != null && w.get(wx, Y + cellY(i), wz) != s) w.set(wx, Y + cellY(i), wz, s); }
				continue;
			}
			for (int y = BOT; y <= clear[c]; y++) {
				BlockState s = y < TOP ? palette.get(cells[cell(x, y, z)]) : null;
				if (s == null) { if (y <= g) continue; s = air; }
				if (w.get(wx, Y + y, wz) != s) w.set(wx, Y + y, wz, s);
			}
		}
		if (!part) for (Sign s : signs) w.sign(cx + s.x, Y + s.y, cz + s.z, s.rot, s.text);
		for (Sign s : signs2) w.sign(cx + s.x, Y + s.y, cz + s.z, s.rot, s.text);
	}
}
