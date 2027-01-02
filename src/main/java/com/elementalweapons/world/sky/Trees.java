package com.elementalweapons.world.sky;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import com.elementalweapons.ElementalWeaponsMod;

/**
 * 지역마다 생김새가 다른 나무.
 *  물 = 늘어진 버드나무 / 풀 = 층층이 구름처럼 펼친 벚나무 / 불 = 타오르는 불꽃 / 바람 = 바람에 누운 나무
 *  빛 = 고리를 두른 나무 / 어둠 = 갈고리 가지의 고목 / 전기 = 번개처럼 꺾인 나무
 *  잎은 통나무에서 여섯 칸 안에만 달아서 저절로 시들지 않고, 베면 8분 뒤 그 모양 그대로 다시 자람 (Regrow)
 */
public final class Trees {
	private Trees() {}

	/** 나무 이름 순서 = 모양 번호 */
	public static final String[] WOOD = {"azure", "blossom", "ember", "gale", "radiant", "shadow", "storm"};
	static final int SMALL = 0, MID = 1, GRAND = 2;

	/** 월드 생성용 */
	public record Region(String wood) implements Feature {
		public static final MapCodec<Region> CODEC = Codec.STRING.fieldOf("wood").xmap(Region::new, Region::wood);
		@Override public MapCodec<? extends Feature> codec() { return CODEC; }
		@Override public boolean place(WorldGenLevel level, ChunkGenerator gen, RandomSource random, BlockPos origin) {
			for (int k = 0; k < WOOD.length; k++) if (WOOD[k].equals(wood)) return grow(level, origin, k, random.nextInt() & 0x7fffffff, 2 | 16, p -> true);
			return false;
		}
	}

	static BlockState log(int kind) { return block("elementalweapons", WOOD[kind] + "_log"); }
	static BlockState leaves(int kind) { return block("elementalweapons", WOOD[kind] + "_leaves"); }
	private static BlockState block(String ns, String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(ns, id)).defaultBlockState(); }

	/** 마을과 보스 땅에는 가지를 뻗지 않음 */
	private static boolean keepOut(int x, int z) { return Outposts.townLand(x, z) || Arenas.near(x, z, Arenas.R + 3) != null; }

	/** at = 밑동이 설 자리(땅 바로 위). ok = 그 칸에 놓아도 되는지 */
	static boolean grow(WorldGenLevel l, BlockPos at, int kind, int seed, int flags, Predicate<BlockPos> ok) {
		if (keepOut(at.getX(), at.getZ()) || !l.getBlockState(at.below()).isSolid()) return false;
		BlockState log = log(kind), leaf = leaves(kind);
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int y = 1; y < 5; y++) { BlockState s = l.getBlockState(m.set(at.getX(), at.getY() + y, at.getZ())); if (!s.isAir() && !s.canBeReplaced() && !(s.is(BlockTags.LEAVES))) return false; }
		boolean crowded = false;   // 가까이 다른 나무가 있으면 작게
		for (int dx = -5; dx <= 5 && !crowded; dx++) for (int dz = -5; dz <= 5; dz++) if ((dx != 0 || dz != 0) && dx * dx + dz * dz <= 27 && l.getBlockState(m.set(at.getX() + dx, at.getY() + 2, at.getZ() + dz)).is(log.getBlock())) { crowded = true; break; }
		Shape s = new Shape(kind, crowded ? SMALL : seed / 7 % 9 == 0 ? GRAND : seed / 7 % 3 == 0 ? SMALL : MID, seed);
		Map<Long, Boolean> out = new HashMap<>();
		for (int pass = 0; pass < 2; pass++) for (var e : s.cells.entrySet()) {
			boolean wood = e.getValue() < 3; if (wood != (pass == 0)) continue;
			long k = e.getKey(); BlockPos p = at.offset(BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k));
			if (out.computeIfAbsent((long) p.getX() << 32 | p.getZ() & 0xffffffffL, q -> keepOut(p.getX(), p.getZ())) || !ok.test(p)) continue;
			BlockState now = l.getBlockState(p);
			if (wood ? now.isAir() || now.canBeReplaced() || now.is(BlockTags.LEAVES) : now.isAir())
				l.setBlock(p, wood ? axis(log, e.getValue()) : leaf.trySetValue(LeavesBlock.DISTANCE, e.getValue() - 2).trySetValue(LeavesBlock.PERSISTENT, false), flags);
		}
		return true;
	}
	static BlockState axis(BlockState log, int a) { return log.trySetValue(BlockStateProperties.AXIS, a == 0 ? Direction.Axis.X : a == 1 ? Direction.Axis.Y : Direction.Axis.Z); }

	// ================================================================ 모양
	/** cells: 자리 → 0·1·2 통나무(x·y·z로 누움), 3 이상 = 잎 (값 - 2 = 통나무까지 거리) */
	static final class Shape {
		final Map<Long, Integer> cells = new HashMap<>();
		private final int seed, turn; private int n;
		Shape(int kind, int size, int seed) {
			this.seed = seed; this.turn = kind == 3 ? 0 : seed / 3 % 4;   // 바람 나무는 모두 한쪽으로
			switch (kind) {
				case 0 -> willow(size); case 1 -> cloud(size); case 2 -> flame(size); case 3 -> swept(size);
				case 4 -> halo(size); case 5 -> claw(size); default -> bolt(size);
			}
			settle();
		}
		private double r() { int h = seed * 31 + ++n * 668265263; h = (h ^ h >>> 13) * 1274126177; return ((h ^ h >>> 16) & 0xFFFF) / 65536.0; }
		private static int ri(double v) { return (int) Math.floor(v + .5); }
		private long key(int x, int y, int z) { return switch (turn) { case 1 -> BlockPos.asLong(-z, y, x); case 2 -> BlockPos.asLong(-x, y, -z); case 3 -> BlockPos.asLong(z, y, -x); default -> BlockPos.asLong(x, y, z); }; }
		private void wood(int x, int y, int z, int a) { if (y >= 0) cells.put(key(x, y, z), a == 1 || turn % 2 == 0 ? a : 2 - a); }
		private void leaf(int x, int y, int z) { if (y >= 2) cells.putIfAbsent(key(x, y, z), 3); }
		/** 가지: 모서리로만 닿지 않게 한 칸씩 이어 감 */
		private void limb(double x0, double y0, double z0, double x1, double y1, double z1) {
			double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, L = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))); int a = Math.abs(dy) >= L - .01 ? 1 : Math.abs(dx) >= Math.abs(dz) ? 0 : 2;
			for (int i = 0; i <= Math.ceil(L); i++) { double t = L == 0 ? 0 : Math.min(1, i / L); wood(ri(x0 + dx * t), ri(y0 + dy * t), ri(z0 + dz * t), a); }
		}
		/** 잎 덩어리 (가장자리가 거칢) */
		private void puff(double x, double y, double z, double rx, double ry) {
			for (int a = ri(x - rx); a <= x + rx + .5; a++) for (int b = ri(z - rx); b <= z + rx + .5; b++) for (int c = ri(y - ry); c <= y + ry + .5; c++) {
				double d = ((a - x) * (a - x) + (b - z) * (b - z)) / (rx * rx) + (c - y) * (c - y) / (ry * ry); if (d <= 1 - .3 * r()) leaf(a, c, b);
			}
		}
		/** 통나무에서 여섯 칸 넘게 떨어진 잎은 덜어 내고, 나머지는 거리를 적음 */
		private void settle() {
			ArrayDeque<Long> q = new ArrayDeque<>(); Map<Long, Integer> dist = new HashMap<>();
			for (var e : cells.entrySet()) if (e.getValue() < 3) { q.add(e.getKey()); dist.put(e.getKey(), 0); }
			while (!q.isEmpty()) { long k = q.poll(); int d = dist.get(k); if (d >= 6) continue; for (Direction f : Direction.values()) { long o = BlockPos.offset(k, f); Integer c = cells.get(o); if (c != null && c >= 3 && !dist.containsKey(o)) { dist.put(o, d + 1); q.add(o); } } }
			cells.entrySet().removeIf(e -> e.getValue() >= 3 && !dist.containsKey(e.getKey())); cells.replaceAll((k, v) -> v < 3 ? v : dist.get(k) + 2);
		}

		/** 물: 휘어 오른 줄기 끝에서 사방으로 잎이 발처럼 늘어짐 */
		private void willow(int s) {
			int H = 5 + s * 2 + (int) (r() * 2), bend = H / 2, lx = 1 + (s > 0 ? 1 : 0); limb(0, 0, 0, 0, bend, 0); limb(0, bend, 0, lx, H, 0);
			double len = 2 + s * .9; int B = 5 + s; double a0 = r() * 6;
			for (int i = 0; i < B; i++) { double a = a0 + i * Math.PI * 2 / B; limb(lx, H - 1, 0, lx + Math.cos(a) * len, H + .4, Math.sin(a) * len); }
			puff(lx, H + 1, 0, len + 1.7, 1.9 + s * .2);
			int R = (int) Math.ceil(len + 2); for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { double d = Math.hypot(x, z); if (d < len - .2 || d > len + 1.5 || r() < .42) continue; int h = 2 + (int) (r() * (2.6 + s)); for (int k = 0; k <= h; k++) leaf(lx + x, H - k, z); }
		}
		/** 풀: 갈라진 가지마다 납작한 잎 구름을 층층이 얹음 */
		private void cloud(int s) {
			int H = 5 + s * 2 + (int) (r() * 2); double k = .8 + s * .28; limb(0, 0, 0, 0, 2, 0); limb(0, 2, 0, 1, H - 1, 0); limb(1, H - 1, 0, 0, H + 1, 1);
			pad(0, H + 1, 1, 2.9 * k); limb(0, 2 + s / 2, 0, 3.2 * k, H - 1.6, 1); pad(3.4 * k, H - 1.6, 1, 2.3 * k); limb(0, 2, 0, -3 * k, H - 2.4, -1); pad(-3.2 * k, H - 2.2, -1, 2.3 * k);
			if (s > 0) { limb(1, H - 3, 0, 0, H - .6, -3.4 * k); pad(0, H - .5, -3.6 * k, 2.1 * k); } if (s > 1) { limb(0, 3, 0, 0, H - 3, 4); pad(0, H - 3, 4.2, 2.5); }
		}
		private void pad(double x, double y, double z, double rad) { puff(x, y + .6, z, rad, 1.15); puff(x, y + 1.3, z, rad * .55, 1.1); }
		/** 불: 비틀린 줄기를 감싸고 위로 뾰족하게 타오르는 불꽃 */
		private void flame(int s) {
			int T = 2 + s, H = T + 7 + s * 2 + (int) (r() * 2), px = 0, pz = 0; double a0 = r() * 6, w = 2.1 + s * .5;
			for (int y = 0; y <= H - 2; y++) { double a = a0 + y * .7, k = y < 2 ? 0 : .9; int x = ri(Math.cos(a) * k), z = ri(Math.sin(a) * k); wood(x, y, z, 1); if (x != px && z != pz) wood(x, y, pz, 1); px = x; pz = z; }
			for (int y = T; y <= H + 1; y++) { double u = (y - T) / (double) (H + 1 - T), R = w * Math.pow(Math.sin(Math.PI * Math.pow(u * .94 + .06, .62)), .85), a = a0 + y * .55, cx = Math.cos(a) * .9 * u, cz = Math.sin(a) * .9 * u;
				for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double d = Math.hypot(x - cx, z - cz), q = Math.atan2(z - cz, x - cx); if (d <= Math.max(.5, R * (.84 + .24 * Math.sin(q * 3 + y * .9)))) leaf(x, y, z); } }
			for (int i = 0; i < 2 + s; i++) { double a = a0 + i * 2.1, R = w + .7; int x = ri(Math.cos(a) * R), z = ri(Math.sin(a) * R), y = T + i; limb(0, y - 1, 0, x, y, z); for (int j = 0; j < 3 + s; j++) leaf(x, y + 1 + j, z); leaf(x + 1, y + 1, z); leaf(x, y + 1, z + 1); leaf(x - 1, y + 1, z); leaf(x, y + 1, z - 1); }   // 곁불
		}
		/** 바람: 한쪽으로 휘어 누운 줄기와 깃발처럼 흩날리는 잎 */
		private void swept(int s) {
			int H = 5 + s + (int) (r() * 2), px = 0; double reach = 3 + s * 1.1, side = (r() - .5) * 2;
			for (int y = 0; y <= H; y++) { int x = ri(Math.pow(y / (double) H, 2.2) * reach); for (int q = px; q <= x; q++) wood(q, y, 0, q == x && x == px ? 1 : 0); px = x; }
			limb(px, H, 0, px + 2, H + .6, side); limb(1, H - 2, 0, 3, H - 1.4, -2); limb(1, H - 2, 0, 3.5, H - 2, 2);
			for (int i = 0; i < 3; i++) { double x = px - .6 + i * 1.9; puff(x, H + 1 + i * .25, side * i * .5, 2.5 + s * .25 - i * .55, 1.35 - i * .2); }
			puff(3.4, H - .9, -2.3, 1.8, 1.1); puff(4, H - 1.5, 2.3, 1.8, 1.1);
			for (int i = 0; i < 4 + s; i++) { int z = ri((r() - .5) * 4), y = ri(H + .6 + (r() - .5) * 1.6), x0 = px + 2 + (int) (r() * 2); for (int j = 0; j < 3; j++) leaf(Math.min(8, x0 + j), y, z); }   // 날리는 잎 가닥
		}
		/** 빛: 곧은 줄기 위에 잎으로 된 고리가 뜨고, 꼭대기에 둥근 봉오리 */
		private void halo(int s) {
			int H = 6 + s * 2 + (int) (r() * 2); double R = 3.3 + s * .6; limb(0, 0, 0, 0, H + 2, 0);
			for (int i = 0; i < 4; i++) { double a = i * Math.PI / 2; limb(Math.cos(a), H - 1, Math.sin(a), Math.cos(a) * (R - .2), H, Math.sin(a) * (R - .2)); }
			for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) for (int y = -1; y <= 2; y++) { double d = Math.hypot(Math.hypot(x, z) - R, (y - .3) * .95); if (d <= .98) leaf(x, H + y, z); }
			puff(0, H + 3.6, 0, 1.3 + s * .2, 1.6); leaf(0, H + 5, 0); leaf(0, H + 6, 0); if (s > 0) for (int i = 0; i < 4; i++) { double a = i * Math.PI / 2 + Math.PI / 4; for (int k = 0; k < 2; k++) leaf(ri(Math.cos(a) * R), H - 1 - k, ri(Math.sin(a) * R)); }
		}
		/** 어둠: 굵은 고목. 뿌리가 드러나고 가지가 갈고리처럼 굽어 내림 */
		private void claw(int s) {
			int H = 6 + s * 2 + (int) (r() * 2); boolean fat = s > 0; for (int y = 0; y <= H; y++) { wood(0, y, 0, 1); if (fat && y < H - 1) { wood(1, y, 0, 1); wood(0, y, 1, 1); if (y < H - 3) wood(1, y, 1, 1); } }
			for (int[] q : fat ? new int[][]{{-1, 0}, {2, 1}, {1, 2}, {0, -1}} : new int[][]{{-1, 0}, {0, 1}}) { wood(q[0], 0, q[1], q[0] < 0 || q[0] > 1 ? 0 : 2); if (r() < .5) wood(q[0], 1, q[1], 1); }   // 뿌리
			int B = 4 + s; double a0 = r() * 6; for (int i = 0; i < B; i++) {
				double a = a0 + i * Math.PI * 2 / B, L = 3 + s * .6 + r(), y = H - 1 - i % 3; double cx = Math.cos(a), cz = Math.sin(a); limb(0, y, 0, cx * L * .6, y + 1.5, cz * L * .6); limb(cx * L * .6, y + 1.5, cz * L * .6, cx * L, y + .6, cz * L); limb(cx * L, y + .6, cz * L, cx * L * 1.05, y - 1.2, cz * L * 1.05);
				puff(cx * L, y + 1.1, cz * L, 1.6, 1.1); int x = ri(cx * L * 1.05), z = ri(cz * L * 1.05); for (int k = 0; k < 2 + (int) (r() * 3); k++) leaf(x, ri(y - 2) - k, z);
			}
			puff(0, H + 1, 0, 2.1 + s * .3, 1.4);
		}
		/** 전기: 번개처럼 꺾여 오르고, 꺾일 때마다 얇은 잎 판이 달림 */
		private void bolt(int s) {
			int seg = 3 + s, y = 0, x = 0, z = 0, d = r() < .5 ? 1 : -1;
			for (int i = 0; i < seg; i++) {
				int up = i == 0 ? 3 : 2 + (int) (r() * 2); limb(x, y, z, x, y + up, z); y += up; double R = 2.9 + s * .35 - i * .42;
				if (i > 0 || s > 0) { puff(x, y, z, R, .8); if (i % 2 == 0) for (int k = -1; k <= 1; k += 2) leaf(x + ri(R) * k, y - 1, z); }
				if (i == seg - 1) break; int step = 2; boolean alongX = i % 3 != 2; for (int k = 0; k < step; k++) { if (alongX) x += d; else z += d; wood(x, y, z, alongX ? 0 : 2); } d = -d;
			}
			limb(x, y, z, x, y + 2, z); puff(x, y + 2, z, 1.5, 1.2); leaf(x, y + 4, z); leaf(x, y + 5, z);
		}
	}

	static void register() { net.minecraft.core.Registry.register(BuiltInRegistries.FEATURE_TYPE, ElementalWeaponsMod.id("region_tree"), Region.CODEC); }
}
