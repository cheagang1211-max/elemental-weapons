package com.elementalweapons.world.sky;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** 땅속을 파는 도구: 굴·동굴·나선길을 파고, 드러난 흙벽을 광산마다 다른 돌과 광맥으로 마감함 */
abstract class MineKit extends TownKit {
	/** 이보다 얕은 곳에는 광맥을 두지 않음 (마을 바로 밑이 헐리지 않게) */
	static final int ORE_TOP = -8;
	final String crystal;

	MineKit(TownModel m) { super(m); crystal = "ew:" + TownMines.ORE[m.rg]; }

	abstract void mine();

	// ---------------- 자리 ----------------
	private final List<int[]> used = new ArrayList<>();
	/** 가게가 아닌 집터 가운데 중심에서 rad 쯤 떨어진 곳을 골라 비움 */
	Lot claim(double rad, int want, int pad, int tall, String floor) {
		int[] best = null; double bs = 1e9;
		for (int[] l : m.lots) {
			if (shop(m.merchant, l) || shop(m.smith, l)) continue;
			double s = Math.abs(r(l[0], l[1]) - rad) + 4 * Math.abs(l[3] - want);
			for (int[] u : used) { double d = r(u[0] - l[0], u[1] - l[1]); if (d < 24) s += 200; }
			for (double a : m.gates) if (Math.abs(Math.IEEEremainder(Math.atan2(l[1], l[0]) - a, Math.PI * 2)) < 0.2) s += 6;
			if (s < bs) { bs = s; best = l; }
		}
		used.add(best);
		Lot l = new Lot(best[0], best[1], best[2], best[3]);
		int y = g(l.x(), l.z()), q = l.half() + pad;
		for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) {
			int x = l.x() + a, z = l.z() + b; boolean in = Math.max(Math.abs(a), Math.abs(b)) <= l.half();
			if (!in && (isPath(x, z) || isBusy(x, z))) continue;
			for (int c = 1; c <= tall; c++) if (m.get(x, y + c, z) != null) set(x, y + c, z, "air");
			if (in) set(x, y, z, floor);
		}
		for (int a = -q - 5; a <= q + 5; a++) for (int b = -q - 5; b <= q + 5; b++) for (int c = 3; c <= tall; c++) {   // 헌 버섯집의 넓은 갓이 남지 않게
			int x = l.x() + a, z = l.z() + b; BlockState s = m.get(x, y + c, z);
			if (s == null || s.isAir() || other(l, x, z)) continue;
			String id = s.getBlock().getDescriptionId();
			if (id.contains("mushroom_block") || id.contains("shroomlight") || id.endsWith("lantern") || id.endsWith("chain")) set(x, y + c, z, "air");
		}
		return l;
	}
	private boolean other(Lot l, int x, int z) { for (int[] o : m.lots) if ((o[0] != l.x() || o[1] != l.z()) && r(o[0] - x, o[1] - z) < r(l.x() - x, l.z() - z)) return true; return false; }
	private static boolean shop(BlockPos p, int[] l) { return p != null && Math.abs(p.getX() - l[0]) < 4 && Math.abs(p.getZ() - l[1]) < 4; }

	// ---------------- 파기 ----------------
	void dig(int x, int y, int z) { if (!TownModel.inside(x, z) || y <= TownModel.BOT + 2) return; set(x, y, z, "air"); m.dug.set(TownModel.cell(x, y, z)); }
	boolean dug(int x, int y, int z) { return TownModel.inside(x, z) && y > TownModel.BOT && y < TownModel.TOP && m.dug.get(TownModel.cell(x, y, z)); }

	/** 점들을 잇는 길: 반 칸씩 오르내려 뛰지 않고 걸을 수 있음. p = {x, y(발 딛는 블록), z} */
	void way(List<double[]> p, double w, int head, String slab, String... floor) {
		Map<Integer, List<double[]>> hit = new HashMap<>();
		int n = 0, q = (int) Math.ceil(w) + 1;
		for (int i = 0; i + 1 < p.size(); i++) {
			double[] a = p.get(i), b = p.get(i + 1); int k = Math.max(1, (int) Math.ceil(r(b[0] - a[0], b[2] - a[2]) * 3));
			for (int j = 0; j <= k; j++, n++) { double t = j / (double) k, x = a[0] + (b[0] - a[0]) * t, y = a[1] + (b[1] - a[1]) * t, z = a[2] + (b[2] - a[2]) * t;
				for (int c = ri(x) - q; c <= ri(x) + q; c++) for (int d = ri(z) - q; d <= ri(z) + q; d++) { double e = r(c - x, d - z); if (e <= w && TownModel.inside(c, d)) hit.computeIfAbsent(TownModel.col(c, d), o -> new ArrayList<>()).add(new double[]{n, e, y, c, d}); } }
		}
		List<int[]> cells = new ArrayList<>();
		for (List<double[]> l : hit.values()) {   // 같은 기둥을 여러 층으로 지나는 나선은 층마다 따로
			double[] best = l.get(0), last = best;
			for (double[] h : l) {
				if (h[0] - last[0] > 24 || Math.abs(h[2] - best[2]) > 2.4) { cells.add(new int[]{(int) best[3], ri(best[2] * 2), (int) best[4]}); best = h; }
				else if (h[1] < best[1]) best = h;
				last = h;
			}
			cells.add(new int[]{(int) best[3], ri(best[2] * 2), (int) best[4]});
		}
		for (int[] c : cells) { int y = Math.floorDiv(c[1], 2); for (int k = 1; k <= head + (c[1] & 1); k++) dig(c[0], y + k, c[2]); }
		for (int[] c : cells) { int y = Math.floorDiv(c[1], 2); set(c[0], y, c[2], pick(h(c[0], y, c[2]) >> 3, floor)); if ((c[1] & 1) == 1) set(c[0], y + 1, c[2], slab + "[type=bottom]"); }
	}
	static List<double[]> pts(double... v) { List<double[]> o = new ArrayList<>(); for (int i = 0; i < v.length; i += 3) o.add(new double[]{v[i], v[i + 1], v[i + 2]}); return o; }
	/** 나선: 각도 a0에서 turn 라디안만큼 돌며 반지름과 높이가 고르게 변함 */
	static List<double[]> spiral(double cx, double cz, double r0, double r1, double a0, double turn, double y0, double y1) {
		List<double[]> o = new ArrayList<>(); int n = (int) Math.ceil(Math.abs(turn) * 8);
		for (int i = 0; i <= n; i++) { double t = i / (double) n, a = a0 + turn * t, q = r0 + (r1 - r0) * t; o.add(new double[]{cx + Math.cos(a) * q, y0 + (y1 - y0) * t, cz + Math.sin(a) * q}); }
		return o;
	}
	/** 바위결: 가까운 칸끼리 같은 돌이 뭉치도록 고름 (앞뒤 끝에 적은 돌, 가운데에 바탕돌) */
	static String tone(int x, int y, int z, String... o) {
		double v = (SkyLayout.vnoise(x / 4.0 + y * 0.45, z / 4.0 - y * 0.38, 301) - 0.5) * 1.35 + 0.5 + (h(x, y, z) % 100 - 50) * 0.0016;
		return o[Math.max(0, Math.min(o.length - 1, (int) (v * o.length)))];
	}
	static double rough(int x, int y, int z, int s) { return SkyLayout.vnoise(x / 5.0 + y * 0.31, z / 5.0 - y * 0.27, s); }
	/** 울퉁불퉁한 동굴. floor = 바닥 블록 높이 */
	void cave(double cx, double cy, double cz, double rx, double ry, int floor, double bump, int seed) {
		for (int x = (int) (cx - rx * 1.2); x <= cx + rx * 1.2; x++) for (int z = (int) (cz - rx * 1.2); z <= cz + rx * 1.2; z++) for (int y = floor + 1; y <= cy + ry * 1.2; y++) {
			double d = ((x - cx) * (x - cx) + (z - cz) * (z - cz)) / (rx * rx) + (y - cy) * (y - cy) / (ry * ry);
			if (d < 1 + bump * (rough(x, y, z, seed) - 0.5)) dig(x, y, z);
		}
	}
	void hollow(int x, int z, double rad, int y0, int y1) { int q = (int) Math.ceil(rad); for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) if (r(a, b) <= rad) for (int y = y0; y <= y1; y++) dig(x + a, y, z + b); }

	// ---------------- 마감 ----------------
	interface Skin { String at(int x, int y, int z, int kind); }   // kind: -1 바닥, 0 벽, 1 천장
	private static final int[][] SIX = {{0, -1, 0}, {0, 1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};

	/** 드러난 자연 바위를 마감재로 덮고, 벽과 천장에 광맥을 박음. rich: 클수록 광맥이 드묾 */
	void seal(int rich, Skin s) {
		m.dug.stream().forEach(c -> {
			int x = TownModel.cellX(c), y = TownModel.cellY(c), z = TownModel.cellZ(c);
			for (int i = 0; i < 6; i++) {
				int a = x + SIX[i][0], b = y + SIX[i][1], d = z + SIX[i][2], kind = i == 0 ? -1 : i == 1 ? 1 : 0;
				if (!TownModel.inside(a, d) || m.get(a, b, d) != null || b > g(a, d)) continue;
				if (kind >= 0 && b < ORE_TOP && h(Math.floorDiv(a, 3), Math.floorDiv(b, 3) + 77, Math.floorDiv(d, 3)) % rich == 0 && h(a, b, d) % 4 != 0) vein(a, b, d);
				else set(a, b, d, s.at(a, b, d, kind));
			}
		});
	}
	/** 드러난 마을 땅(흙·모래·돌)을 마감재로 바꿈 */
	void reface(int y0, int y1, String... body) {
		m.dug.stream().forEach(c -> { for (int[] d : SIX) {
			int a = TownModel.cellX(c) + d[0], b = TownModel.cellY(c) + d[1], e = TownModel.cellZ(c) + d[2]; if (b < y0 || b > y1 || !TownModel.inside(a, e)) continue;
			BlockState s = m.get(a, b, e); if (s == null || !solid(s)) continue;
			String id = s.getBlock().getDescriptionId();
			if (!id.contains("prismarine") && !id.contains("glass") && !id.contains("lantern")) set(a, b, e, pick(h(a, b, e) >> 2, body));
		} });
	}
	void ore(int x, int y, int z, String id) { if (!TownModel.inside(x, z) || y <= TownModel.BOT) return; set(x, y, z, id); m.ores.put(TownModel.cell(x, y, z), TownModel.st(id)); }
	private void vein(int x, int y, int z) {
		int k = h(Math.floorDiv(x, 3) + 9, Math.floorDiv(y, 3), Math.floorDiv(z, 3)) % 20;
		ore(x, y, z, k < 13 ? crystal : k < 18 ? "ew:aether_ore" : "ew:orichalcum_ore");
	}
	/** 비스듬히 솟은 수정 기둥: 속은 빛나는 돌, 겉은 캘 수 있는 원석 */
	void spike(double x, double y, double z, double dx, double dy, double dz, int len, double rad, String... body) {
		for (int i = 0; i <= len * 2; i++) { double t = i / (len * 2.0), w = Math.max(0.45, rad * (1 - t * 0.85)), px = x + dx * len * t, py = y + dy * len * t, pz = z + dz * len * t; int q = (int) Math.ceil(w);
			for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) for (int c = -q; c <= q; c++) { int gx = ri(px) + a, gy = ri(py) + b, gz = ri(pz) + c; if (Math.sqrt((gx - px) * (gx - px) + (gy - py) * (gy - py) + (gz - pz) * (gz - pz)) > w + 0.2 || m.ores.containsKey(TownModel.inside(gx, gz) ? TownModel.cell(gx, gy, gz) : -1)) continue;
				if (h(gx, gy, gz) % 3 == 0) ore(gx, gy, gz, crystal); else set(gx, gy, gz, pick(h(gx, gy, gz) >> 3, body)); } }
	}
	void cluster(double x, int y, double z, int n, int len, double rad, String... body) { for (int i = 0; i < n; i++) { double a = i * 6.283 / n + h(ri(x), i, ri(z)) % 10 * 0.06, t = i == 0 ? 0.1 : 0.45 + (h(i, ri(x), 3) % 5) * 0.08; spike(x + Math.cos(a) * rad * 0.7, y, z + Math.sin(a) * rad * 0.7, Math.cos(a) * t, 1, Math.sin(a) * t, i == 0 ? len : len * (4 + h(i, 5, ri(z)) % 4) / 9, rad * (i == 0 ? 1 : 0.7), body); } }

	/** 판 자리의 바닥 / 천장 칸마다 (빈칸 좌표를 넘김). every 칸에 하나꼴 */
	void floors(int every, int salt, Put p) { edge(-1, every, salt, p); }
	void ceils(int every, int salt, Put p) { edge(1, every, salt, p); }
	private void edge(int dir, int every, int salt, Put p) {
		int[] all = m.dug.stream().filter(c -> { int x = TownModel.cellX(c), y = TownModel.cellY(c), z = TownModel.cellZ(c); if (h(x + salt, y, z) % every != 0 || y > ORE_TOP || !m.empty(x, y, z)) return false;
			BlockState s = m.get(x, y + dir, z); return s != null && solid(s); }).toArray();
		for (int c : all) p.at(TownModel.cellX(c), TownModel.cellY(c), TownModel.cellZ(c));
	}
	static boolean solid(BlockState s) { return s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); }
	/** 빈칸 (x, y, z)에서 위로 몇 칸이 비었는지 */
	int room(int x, int y, int z) { int n = 0; while (n < 40 && dug(x, y + n, z) && m.empty(x, y + n, z)) n++; return n; }

	/** 기술 장치와 특산품 장인 자리 */
	void tech(F f, String block, int a, int d, int na, int nd, String... sign) {
		f.b(a, 1, d, block); m.device = new BlockPos(f.wx(a, d), f.y + 1, f.wz(a, d));
		m.artisan = new BlockPos(f.wx(na, nd), f.y + 1, f.wz(na, nd));
		for (int c = 1; c <= 3; c++) f.b(na, c, nd, "air");
		sign(f, a + 1, d + 1, sign);
	}
	void sign(F f, int a, int d, String... text) { m.signs2.add(new TownModel.Sign(f.wx(a, d), f.y + 1, f.wz(a, d), new int[]{0, 4, 8, 12}[f.f], text)); }
}
