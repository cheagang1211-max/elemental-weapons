package com.elementalweapons.world.sky;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.level.block.state.BlockState;

/** 떠 있는 섬 하나를 통째로 설계하는 도구: 듬성듬성한 큰 저장소 + 톱니·나무·수정 같은 조각 */
abstract class IsleKit extends TownKit {
	private final Map<Integer, short[]> secs = new HashMap<>();
	private final List<BlockState> palette = new ArrayList<>();
	private final Map<BlockState, Short> ids = new HashMap<>();
	final int HALF, BOT, TOP;
	final int[] height;
	/** 광맥 자리 (다시 자람) */
	final List<int[]> ores = new ArrayList<>();

	IsleKit(int half, int bot, int top) { super(null); HALF = half; BOT = bot; TOP = top; height = new int[(2 * HALF) * (2 * HALF)]; palette.add(null); }

	private boolean ok(int x, int y, int z) { return x >= -HALF && x < HALF && z >= -HALF && z < HALF && y >= BOT && y < TOP; }
	private int key(int x, int y, int z) { return (x + HALF >> 4) << 12 | (z + HALF >> 4) << 6 | (y - BOT >> 4); }
	private int in(int x, int y, int z) { return (x + HALF & 15) << 8 | (z + HALF & 15) << 4 | (y - BOT & 15); }
	BlockState get(int x, int y, int z) {
		if (!ok(x, y, z)) return null;
		short[] s = secs.get(key(x, y, z));
		return s == null ? null : palette.get(s[in(x, y, z)]);
	}
	void set(int x, int y, int z, BlockState s) {
		if (!ok(x, y, z)) return;
		Short id = ids.get(s);
		if (id == null) { id = (short) palette.size(); palette.add(s); ids.put(s, id); }
		secs.computeIfAbsent(key(x, y, z), k -> new short[4096])[in(x, y, z)] = id;
	}
	@Override void set(int x, int y, int z, String s) { set(x, y, z, TownModel.st(s)); }
	boolean empty(int x, int y, int z) { BlockState s = get(x, y, z); return s == null || s.isAir(); }
	void soft(int x, int y, int z, String s) { if (empty(x, y, z)) set(x, y, z, s); }
	@Override int g(int x, int z) { return x >= -HALF && x < HALF && z >= -HALF && z < HALF ? height[(x + HALF) * 2 * HALF + z + HALF] : -999; }
	@Override void design(List<int[]> keep, List<int[]> gone) { build(); }
	abstract void build();

	/** 세운(axis x/z) 또는 눕힌(axis y) 톱니바퀴 */
	void gear(int cx, int cy, int cz, char axis, double rad, int thick, String rim, String body, String hub, boolean spokes) {
		int q = (int) Math.ceil(rad + 2), n = Math.max(8, ri(rad * 1.5));
		for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) {
			double d = r(a, b), t = (Math.atan2(b, a) / (Math.PI * 2) * n % 1 + 1) % 1;
			String s = null;
			if (d <= 1.6) s = hub;
			else if (d > rad && d <= rad + 1.7 && t < .5) s = rim;
			else if (d <= rad && d > rad - 2.2) s = rim;
			else if (d <= rad - 2.2) { double w = (Math.atan2(b, a) / (Math.PI / 3) % 1 + 1) % 1 * (Math.PI / 3); boolean sp = Math.min(w, Math.PI / 3 - w) * d < 1.1; if (!spokes || sp || d < rad * .32) s = body; }
			if (s == null) continue;
			for (int k = 0; k < thick; k++) switch (axis) { case 'x' -> set(cx + k, cy + a, cz + b, s); case 'z' -> set(cx + a, cy + b, cz + k, s); default -> set(cx + a, cy + k, cz + b, s); }
		}
	}
	/** 톱니 승강기 발판 */
	void pad(int x, int y, int z, String light) {
		for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) set(x + a, y, z + b, a == 0 && b == 0 ? light : a == 0 || b == 0 ? "gold_block" : "waxed_cut_copper");
	}
	void tree2(int x, int y, int z, int tall, double rad, String log, String... lv) {
		for (int i = 0; i < 5; i++) { double a = i * 1.26 + h(x, 1, z) % 7; puff(x + Math.cos(a) * rad * .5, y + tall - 1 + i % 2, z + Math.sin(a) * rad * .5, rad * .72, rad * .55, lv); }
		puff(x, y + tall + rad * .35, z, rad * .8, rad * .65, lv); col(x, y + 1, y + tall, z, log);
	}
	void puff(double x, double y, double z, double rx, double ry, String... s) {
		for (int a = (int) Math.floor(x - rx); a <= Math.ceil(x + rx); a++) for (int b = (int) Math.floor(z - rx); b <= Math.ceil(z + rx); b++) for (int c = (int) Math.floor(y - ry); c <= Math.ceil(y + ry); c++) {
			double d = ((a - x) * (a - x) + (b - z) * (b - z)) / (rx * rx) + (c - y) * (c - y) / (ry * ry);
			if (d <= 1 - (h(a, c, b) % 5) * .08) soft(a, c, b, pick(h(a, c + 50, b) >> 4, s));
		}
	}
	void ore(int x, int y, int z) { set(x, y, z, "ew:chrono_ore"); ores.add(new int[]{x, y, z}); }
	/** 탑 안 돌림 계단 */
	void spiral(int x, int z, int y0, int y1, double rad) {
		for (int i = 0; y0 + i / 2 <= y1; i++) { double a = i * .42; for (double q = 1; q <= rad; q += .5) { int px = ri(x + Math.cos(a) * q), pz = ri(z + Math.sin(a) * q), y = y0 + i / 2; set(px, y, pz, "spruce_slab" + (i % 2 == 0 ? "[type=bottom]" : "[type=top]")); for (int u = 1; u <= 3; u++) set(px, y + u, pz, "air"); } }
		col(x, y0, y1 - 1, z, "polished_deepslate");
	}
	void crystal2(int x, int y, int z) { for (double t = 0; t <= 6; t += .5) { double w = 1.5 * (1 - t / 7.5); ball(x, y + 1 + t, z, Math.max(.55, w), Math.max(.55, w), "light_blue_stained_glass", "cyan_stained_glass"); } set(x, y + 1, z, "sea_lantern"); }
	void joinAll() {
		for (var e : secs.entrySet()) { int bx = (e.getKey() >> 12) * 16 - HALF, bz = (e.getKey() >> 6 & 63) * 16 - HALF, by = (e.getKey() & 63) * 16 + BOT; short[] s = e.getValue();
			for (int i = 0; i < 4096; i++) { if (s[i] == 0) continue; BlockState b = palette.get(s[i]), n = TownModel.join(this::get, b, bx + (i >> 8), by + (i & 15), bz + (i >> 4 & 15)); if (n != b) set(bx + (i >> 8), by + (i & 15), bz + (i >> 4 & 15), n); } }
	}
	interface Out { void at(int x, int y, int z, BlockState s); }
	/** 청크 하나(왼쪽 위 모서리, 모형 좌표)에 든 블록을 아래에서 위로 */
	void chunk(int x0, int z0, Out out) {
		for (int y0 = BOT; y0 < TOP; y0 += 16) { short[] s = secs.get(key(x0, y0, z0)); if (s == null) continue; for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) { BlockState b = palette.get(s[x << 8 | z << 4 | y]); if (b != null) out.at(x0 + x, y0 + y, z0 + z, b); } }
	}
	boolean any(int x0, int z0) { for (int y0 = BOT; y0 < TOP; y0 += 16) if (secs.containsKey(key(x0, y0, z0))) return true; return false; }

	// ---------------- 기울어진 입방체 틀
	static double[] turn(double[] v, double ax, double ay, double az) {
		double x = v[0], y = v[1], z = v[2], c = Math.cos(az), s = Math.sin(az), t = x * c - y * s; y = x * s + y * c; x = t;
		c = Math.cos(ax); s = Math.sin(ax); t = y * c - z * s; z = y * s + z * c; y = t; c = Math.cos(ay); s = Math.sin(ay); t = x * c + z * s; z = -x * s + z * c; return new double[]{t, y, z};
	}
	static final int[][] EDGE = {{0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
	double[][] frame(double cx, double cy, double cz, double half, double w, double ax, double ay, double az, String... s) {
		double[][] v = new double[8][]; for (int i = 0; i < 8; i++) { double[] q = turn(new double[]{(i & 1) == 0 ? -half : half, (i & 2) == 0 ? -half : half, (i & 4) == 0 ? -half : half}, ax, ay, az); v[i] = new double[]{cx + q[0], cy + q[1], cz + q[2]}; }
		if (s.length > 0) for (int[] e : EDGE) bar(v[e[0]], v[e[1]], w, s); return v;
	}
	void bar(double[] a, double[] b, double w, String... s) { double d = Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])); int n = (int) Math.ceil(d * 1.5); for (int i = 0; i <= n; i++) { double t = i / (double) n; ball(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t, w, w, s); } }

	void solid(int x, int y, int z, int half, String... s) { for (int a = -half; a <= half; a++) for (int b = -half; b <= half; b++) for (int c = -half; c <= half; c++) set(x + a, y + b, z + c, pick(h(x + a, y + b, z + c) >> 2, s)); }

	static final String[] BRASS = {"waxed_cut_copper", "waxed_cut_copper", "waxed_copper_block", "waxed_exposed_cut_copper"};
	/** 섬을 받치는 눕힌 톱니바퀴 */
	void mountGear(int y, double out, double in, int teeth, int tooth, int thick) {
		int q = (int) Math.ceil(out + tooth + 1);
		for (int x = -q; x <= q; x++) for (int z = -q; z <= q; z++) {
			double d = r(x, z), a = Math.atan2(z, x), t = (a / (Math.PI * 2) * teeth % 1 + 1) % 1;
			boolean body = d <= out && d >= in, tt = d > out && d <= out + tooth && t > .22 && t < .78;
			if (!body && !tt) continue;
			for (int k = 0; k < thick; k++) {
				if (tt && (k == 0 || k == thick - 1)) continue;
				boolean edge = k == 0 || k == thick - 1, band = Math.abs(d - (out - 3)) < .8;
				String s = band && edge ? "gold_block" : band && Math.floorMod(ri(a * 180 / Math.PI), 10) < 2 ? "sea_lantern" : tt && d > out + tooth - 1.2 ? "waxed_oxidized_cut_copper" : pick(h(x, k, z) >> 3, BRASS);
				soft(x, y + k, z, s);
			}
		}
	}
}
