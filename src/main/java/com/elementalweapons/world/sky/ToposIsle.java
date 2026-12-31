package com.elementalweapons.world.sky;

import java.util.ArrayList;
import java.util.List;

/**
 * 토포스: 공간이 네모난 조각으로 부서진 하늘. y 0 = 길바닥, +z = 남쪽.
 *  남쪽 끝 전망대(안전) → 빛나는 이음매가 난 판 위의 길 → 가운데 광장, 꼭짓점으로 선 거대한 테서랙트 아래의 제단.
 *  머리 위에는 거꾸로 매달린 도시. 동쪽은 위아래가 없는 계단, 남동쪽은 비틀리는 회랑, 북서쪽은 토막 나 어긋난 탑, 남서쪽은 입방체 숲
 */
final class ToposIsle extends IsleKit {
	static final int HALF = 144, CAMP = 96, CAMP_R = 23, ALTAR = -14, P = 12;
	static final double R = 122;
	/** 가게 둘 (x, z), 문, 도착 자리 */
	static final int[][] STALL = {{-14, 93}, {14, 93}};
	static final int GATE = 112, ARRIVE = 105;
	/** 거꾸로 선 도시의 바닥 높이 */
	private static final int SKY = 134;

	ToposIsle() { super(HALF, -80, 176); }

	private static final String[] WHITE = {"smooth_quartz", "quartz_block", "smooth_quartz", "calcite"}, LILAC = {"purpur_block", "purpur_block", "purpur_pillar", "amethyst_block"}, DEEP = {"deepslate", "polished_blackstone", "deepslate", "obsidian", "smooth_basalt"};
	private static final int[] TESS = {0, 31, ALTAR}, STAIR = {72, 23, -34}, HALL = {38, 0, 46}, TOWER = {-64, 0, -58};

	@Override void build() { plates(); road(); plaza(); monument(); escher(); hall(); tower(); camp(); city(); forest(); wild(); veins(); debris(); joinAll(); }

	private static double noise(double x, double z, double s, int k) { return SkyLayout.vnoise(x / s + 47, z / s + 11, 1700 + k); }

	// ================================================================ 땅: 네모 판
	private static int cell(int v) { return Math.floorDiv(v + P / 2, P); }
	private static boolean calm(double x, double z) { return r(x, z - CAMP) < CAMP_R + 9 || r(x, z - ALTAR) < 27 || Math.abs(x) < 8 && z > ALTAR && z < CAMP; }
	/** 판 (i, j)의 높이. -99면 없음 */
	private static int plate(int i, int j) {
		double x = i * P, z = j * P, q = r(x, z); int k = h(i, 77, j);
		if (calm(x, z)) return 0;
		if (q > R + 12) return -99;
		if (q > 100) return k % 100 < (q > 114 ? 58 : 26) ? -99 : (h(i, 78, j) % 27) - 12;   // 가장자리는 떨어져 나가 떠다님
		return ri(7.5 * SkyLayout.fbm(i / 4.2 + 9, j / 4.2 + 9, 1722) - 3.4);
	}
	private void plates() {
		for (int x = -HALF; x < HALF; x++) for (int z = -HALF; z < HALF; z++) {
			int c = (x + HALF) * 2 * HALF + z + HALF, i = cell(x), j = cell(z), top = plate(i, j); height[c] = -99; if (top < -90) continue;
			int lx = Math.floorMod(x + P / 2, P), lz = Math.floorMod(z + P / 2, P); boolean seam = lx == 0 || lz == 0; double q = r(i * P, j * P); height[c] = top;
			int deep = ri(7 + 44 * (1 - Math.pow(Math.min(1, q / (R + 8)), 1.5))) + h(i, 5, j) % 11, in = Math.min(Math.min(lx - 1, lz - 1), Math.min(P - 1 - lx, P - 1 - lz)), kind = kind(i, j);
			if (seam) { set(x, top, z, h(i, 9, j) % 3 == 0 ? "purple_stained_glass" : "light_blue_stained_glass"); set(x, top - 1, z, h(x, 1, z) % 3 == 0 ? "pearlescent_froglight" : "sea_lantern"); set(x, top - 2, z, "obsidian"); continue; }   // 빛나는 이음매
			for (int d = 1; d <= deep; d++) { if (in < d * 6 / (deep + 1)) break; int y = top - d; if (y <= BOT) break; int k = h(x >> 1, y >> 1, z >> 1) % 16; set(x, y, z, d < 3 ? pick(k, WHITE) : d % 9 == 0 && in < d * 6 / (deep + 1) + 1 ? "amethyst_block" : k == 3 ? "crying_obsidian" : k == 7 ? "amethyst_block" : pick(k, DEEP)); }   // 아래로 갈수록 계단처럼 좁아지는 뒤집힌 피라미드
			set(x, top, z, turf(kind, x, z, lx, lz));
			if (kind == 2 && in > 0) { set(x, top, z, "light_blue_stained_glass"); set(x, top - 1, z, (lx + lz) % 4 == 0 ? "sea_lantern" : "blue_concrete"); }
		}
	}
	private static int kind(int i, int j) { if (calm(i * P, j * P)) return 0; double n = SkyLayout.vnoise(i / 2.6 + 3, j / 2.6 + 3, 1731); int k = h(i, 21, j) % 10; return k == 0 ? 2 : k == 1 ? 4 : n > .62 ? 3 : n > .42 ? 0 : n > .25 ? 1 : 5; }
	private static String turf(int kind, int x, int z, int lx, int lz) {
		int edge = Math.min(Math.min(lx - 1, lz - 1), Math.min(P - 1 - lx, P - 1 - lz)), k = h(x, 3, z);
		if (edge == 0) return kind == 1 || kind == 4 ? "smooth_quartz" : "purpur_block";
		return switch (kind) { case 1 -> (lx / 2 + lz / 2) % 2 == 0 ? "purpur_block" : "purpur_pillar"; case 3 -> k % 7 == 0 ? "moss_block" : "warped_nylium"; case 4 -> k % 9 == 0 ? "amethyst_block" : pick(k, "obsidian", "crying_obsidian", "obsidian"); case 5 -> ((lx - 1) / 2 + (lz - 1) / 2) % 2 == 0 ? "black_concrete" : "white_concrete"; default -> edge == 3 ? "chiseled_quartz_block" : pick(k, "smooth_quartz", "quartz_bricks", "smooth_quartz", "calcite"); };
	}
	private boolean solidAt(int x, int z) { return g(x, z) > -90; }

	private void road() {
		for (int z = ALTAR; z < CAMP; z++) for (int x = -4; x <= 4; x++) { int ax = Math.abs(x); if (g(x, z) != 0) continue; set(x, 0, z, ax == 4 ? "purpur_block" : ax == 3 ? (Math.floorMod(z, 6) == 0 ? "pearlescent_froglight" : "smooth_quartz") : Math.floorMod(z, 6) < 3 == ax < 2 ? "quartz_bricks" : "polished_diorite"); }
		for (int z = 18; z <= 66; z += 12) for (int s = -1; s <= 1; s += 2) lamp(s * 6, z);
	}
	/** 떠 있는 등: 받침, 빈 허공, 빛나는 입방체 */
	private void lamp(int x, int z) { int y = g(x, z); if (y < -90) return; set(x, y + 1, z, "chiseled_quartz_block"); set(x, y + 2, z, "purpur_pillar"); set(x, y + 3, z, "end_rod"); solid(x, y + 6, z, 1, "purple_stained_glass"); set(x, y + 6, z, "pearlescent_froglight"); }
	private void solid(int x, int y, int z, int half, String... s) { for (int a = -half; a <= half; a++) for (int b = -half; b <= half; b++) for (int c = -half; c <= half; c++) set(x + a, y + b, z + c, pick(h(x + a, y + b, z + c) >> 2, s)); }

	// ---------------- 기울어진 입방체 틀
	private static double[] turn(double[] v, double ax, double ay, double az) {
		double x = v[0], y = v[1], z = v[2], c = Math.cos(az), s = Math.sin(az), t = x * c - y * s; y = x * s + y * c; x = t;
		c = Math.cos(ax); s = Math.sin(ax); t = y * c - z * s; z = y * s + z * c; y = t; c = Math.cos(ay); s = Math.sin(ay); t = x * c + z * s; z = -x * s + z * c; return new double[]{t, y, z};
	}
	private static final int[][] EDGE = {{0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
	private double[][] frame(double cx, double cy, double cz, double half, double w, double ax, double ay, double az, String... s) {
		double[][] v = new double[8][]; for (int i = 0; i < 8; i++) { double[] q = turn(new double[]{(i & 1) == 0 ? -half : half, (i & 2) == 0 ? -half : half, (i & 4) == 0 ? -half : half}, ax, ay, az); v[i] = new double[]{cx + q[0], cy + q[1], cz + q[2]}; }
		if (s.length > 0) for (int[] e : EDGE) bar(v[e[0]], v[e[1]], w, s); return v;
	}
	private void bar(double[] a, double[] b, double w, String... s) { double d = Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])); int n = (int) Math.ceil(d * 1.5); for (int i = 0; i <= n; i++) { double t = i / (double) n; ball(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t, w, w, s); } }

	// ================================================================ 광장과 제단
	private void plaza() {
		int cz = ALTAR;
		for (int x = -19; x <= 19; x++) for (int z = -19; z <= 19; z++) { if (g(x, z + cz) < -90) continue; int m = Math.max(Math.abs(x), Math.abs(z)), d = Math.abs(x) + Math.abs(z);   // 겹겹의 네모와 마름모
			String s = m == 19 ? "purpur_block" : m == 18 ? "chiseled_quartz_block" : d == 18 || d == 17 ? "amethyst_block" : m == 12 ? (d % 4 == 0 ? "pearlescent_froglight" : "crying_obsidian") : d == 10 ? "pearlescent_froglight" : m < 5 ? (m == 4 ? "purpur_pillar" : "smooth_quartz") : d < 17 ? (m % 2 == 0 ? "polished_blackstone" : "obsidian") : (x + z & 1) == 0 ? "smooth_quartz" : "quartz_bricks";
			set(x, 0, z + cz, s); set(x, -1, z + cz, "obsidian"); height[(x + HALF) * 2 * HALF + z + cz + HALF] = 0; for (int y = 1; y < 9; y++) set(x, y, z + cz, "air"); }
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) set(x, 1, z + cz, Math.max(Math.abs(x), Math.abs(z)) == 2 ? "purpur_slab" : "chiseled_quartz_block");
		set(0, 1, cz, "amethyst_block"); set(0, 2, cz, "lodestone");
		for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) { int x = s * 15, z = cz + t * 15; for (int k = 0; k < 5; k++) { solid(x - s * (k / 2), 2 + k * 4, z - t * (k / 2), 1, k % 2 == 0 ? new String[]{"smooth_quartz", "quartz_bricks"} : new String[]{"purpur_block", "amethyst_block"}); set(x - s * (k / 2), 4 + k * 4, z - t * (k / 2), "end_rod"); } }   // 토막 난 기둥이 테서랙트 쪽으로 기울어짐
	}
	/** 꼭짓점으로 선 네 겹 차원의 입방체 */
	private void monument() {
		double tilt = Math.atan(1 / Math.sqrt(2)), q = Math.PI / 4; int[] c = TESS;
		double[][] out = frame(c[0], c[1], c[2], 11.5, 1.35, tilt, .4, q, "smooth_quartz", "quartz_block", "smooth_quartz"), in = frame(c[0], c[1], c[2], 4.6, .85, tilt, .4, q, "pearlescent_froglight");
		for (int i = 0; i < 8; i++) { bar(in[i], out[i], .75, "purple_stained_glass", "magenta_stained_glass", "purple_stained_glass"); ball(out[i][0], out[i][1], out[i][2], 2.1, 2.1, "amethyst_block", "purpur_block"); }
		frame(c[0], c[1], c[2], 2, .6, tilt, 1.2, q, "light_blue_stained_glass"); ball(c[0], c[1], c[2], 1.6, 1.6, "sea_lantern");
		for (int i = 0; i < 28; i++) { double a = i * Math.PI / 14, y = c[1] + 5 * Math.sin(a * 2 + .5); int half = i % 3 == 0 ? 1 : 0; solid(ri(Math.cos(a) * 25), ri(y), c[2] + ri(Math.sin(a) * 25), half, i % 2 == 0 ? "amethyst_block" : "smooth_quartz", i % 2 == 0 ? "purpur_block" : "quartz_block"); }   // 둘레를 도는 고리
	}

	// ================================================================ 위아래가 없는 계단
	/** 한 줄기 계단: u 방향으로 나아가며 v 쪽으로 오름, 폭은 w 방향 */
	private void flight(int[] o, int[] u, int[] v, int[] w, int n, String step, String side) {
		for (int i = 0; i < n; i++) for (int k = -2; k <= 2; k++) for (int d = 0; d < 2; d++) put(o, u, v, w, i, i - d, k, Math.abs(k) == 2 ? side : step);
		for (int i = 0; i < n; i += 4) for (int k = -2; k <= 2; k += 4) put(o, u, v, w, i, i + 1, k, "end_rod");
	}
	private void deck(int[] o, int[] u, int[] v, int[] w, int half, String a, String b) {
		for (int i = -half; i <= half; i++) for (int k = -half; k <= half; k++) put(o, u, v, w, i, 0, k, Math.max(Math.abs(i), Math.abs(k)) == half ? b : a);
		for (int s = -1; s <= 1; s += 2) { for (int y = 1; y <= 5; y++) put(o, u, v, w, half, y, s * 2, b); }
		for (int k = -2; k <= 2; k++) put(o, u, v, w, half, 6, k, b); put(o, u, v, w, half, 5, 0, "sea_lantern");   // 어느 쪽으로든 서 있는 문
	}
	private void put(int[] o, int[] u, int[] v, int[] w, int a, int b, int c, String s) { set(o[0] + u[0] * a + v[0] * b + w[0] * c, o[1] + u[1] * a + v[1] * b + w[1] * c, o[2] + u[2] * a + v[2] * b + w[2] * c, s); }
	private void escher() {
		int[] c = STAIR; int[] X = {1, 0, 0}, x = {-1, 0, 0}, Y = {0, 1, 0}, y = {0, -1, 0}, Z = {0, 0, 1}, z = {0, 0, -1}; int H = 17;
		frame(c[0], c[1], c[2], H + 2, 1.2, 0, 0, 0, "smooth_quartz", "quartz_bricks", "smooth_quartz");
		for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) { int px = c[0] + s * (H + 2), pz = c[2] + t * (H + 2), gg = g(px, pz); if (gg > -90) col(px, gg, c[1] - H - 2, pz, "quartz_pillar"); for (int u = -1; u <= 1; u += 2) solid(px, c[1] + u * (H + 2), pz, 2, "amethyst_block", "purpur_block"); }
		int lo = c[1] - H - 1, gg = Math.max(g(c[0] - H - 2, c[2]), 0);
		for (int a = -H - 1; a <= H + 1; a++) for (int b = -H - 1; b <= H + 1; b++) if ((Math.floorMod(a, 6) < 3) == (Math.floorMod(b, 6) < 3) && Math.max(Math.abs(a), Math.abs(b)) > 6) set(c[0] + a, lo - 1, c[2] + b, "white_stained_glass");
		flight(new int[]{c[0] - H - 2 - (lo - gg), gg, c[2]}, X, Y, Z, lo - gg + 2, "smooth_quartz", "purpur_block");   // 땅에서 올라가는 길
		flight(new int[]{c[0] - 12, lo, c[2] - 12}, X, Y, Z, 16, "quartz_bricks", "purpur_block"); deck(new int[]{c[0] + 8, lo + 16, c[2] - 12}, X, Y, Z, 4, "polished_diorite", "purpur_block");
		flight(new int[]{c[0] + 10, lo + 17, c[2] - 7}, Z, Y, X, 14, "quartz_bricks", "purpur_block"); deck(new int[]{c[0] + 10, lo + 31, c[2] + 10}, x, Y, Z, 4, "polished_diorite", "purpur_block");
		flight(new int[]{c[0] + 12, c[1] + H, c[2] + 12}, x, y, Z, 16, "polished_blackstone", "amethyst_block"); deck(new int[]{c[0] - 8, c[1] + H - 16, c[2] + 12}, x, y, Z, 4, "obsidian", "amethyst_block");   // 천장에 붙은 거꾸로 계단
		flight(new int[]{c[0] - H, c[1] - 12, c[2] + 10}, Y, X, Z, 15, "light_blue_concrete", "smooth_quartz"); deck(new int[]{c[0] - H + 15, c[1] + 7, c[2] - 3}, Y, X, Z, 4, "blue_concrete", "smooth_quartz");   // 벽을 땅 삼은 옆 계단
		flight(new int[]{c[0] - 4, c[1] + 12, c[2] - H}, y, Z, X, 14, "purple_concrete", "smooth_quartz"); deck(new int[]{c[0] - 4, c[1] - 6, c[2] - H + 14}, y, Z, X, 4, "purple_concrete", "smooth_quartz");
		frame(c[0], c[1], c[2], 3.4, .8, .6, .7, .3, "pearlescent_froglight");
	}

	// ================================================================ 비틀리는 회랑 · 토막 난 탑
	private void hall() {
		for (int k = 0; k < 11; k++) { double x = HALL[0] + k * 5.4, z = HALL[2] + 7 * Math.sin(k * .42), a = k * .16; int gg = g(ri(x), ri(z)); if (gg < -90) continue; double y = Math.max(0, gg) + 10; String[] s = k % 2 == 0 ? new String[]{"smooth_quartz", "quartz_bricks"} : new String[]{"purpur_block", "purpur_pillar"};
			double[][] v = new double[4][]; for (int i = 0; i < 4; i++) { double q = a + Math.PI / 4 + i * Math.PI / 2; v[i] = new double[]{x, y + Math.sin(q) * 12, z + Math.cos(q) * 12}; }
			for (int i = 0; i < 4; i++) { bar(v[i], v[(i + 1) % 4], 1.15, s); ball(v[i][0], v[i][1], v[i][2], 1.7, 1.7, "amethyst_block"); double[] m = {x, (v[i][1] + v[(i + 1) % 4][1]) / 2, (v[i][2] + v[(i + 1) % 4][2]) / 2}; ball(m[0], m[1], m[2], .9, .9, "pearlescent_froglight"); }
			for (int w = -4; w <= 4; w++) for (int d = -2; d <= 3; d++) { int px = ri(x) + d, pz = ri(z) + w, q = g(px, pz); if (q > -90) { for (int u = 1; u < 6; u++) if (Math.abs(w) < 4) set(px, q + u, pz, "air"); set(px, q, pz, Math.abs(w) == 4 ? "purpur_block" : Math.floorMod(px, 4) == 0 ? "sea_lantern" : "quartz_bricks"); } } }
	}
	private void tower() {
		int gg = Math.max(0, g(TOWER[0], TOWER[2])), y = gg; double ox = 0, oz = 0;
		for (int k = 0; k < 8; k++) {
			int w = 8 - k / 3, tall = 9, cx = TOWER[0] + ri(ox), cz = TOWER[2] + ri(oz); String wall = k % 2 == 0 ? "quartz_bricks" : "smooth_quartz", trim = k % 2 == 0 ? "purpur_pillar" : "amethyst_block";
			for (int a = -w; a <= w; a++) for (int b = -w; b <= w; b++) for (int c = 0; c <= tall; c++) { int m = Math.max(Math.abs(a), Math.abs(b)); boolean corner = Math.abs(a) == w && Math.abs(b) == w, face = m == w; if (k == 0 && c == 0) { set(cx + a, y, cz + b, m == w ? trim : (a + b & 1) == 0 ? "smooth_quartz" : "purpur_block"); continue; }
				if (c == 0 || c == tall) set(cx + a, y + c, cz + b, m >= w - 1 ? trim : k == 0 || (a + b & 1) == 0 ? "smooth_quartz" : "light_blue_stained_glass"); else if (corner) set(cx + a, y + c, cz + b, trim); else if (face) { boolean door = k == 0 && c < 5 && Math.min(Math.abs(a), Math.abs(b)) <= 1; boolean win = c >= 3 && c <= 6 && Math.floorMod(Math.abs(a) == w ? b : a, 4) < 2; set(cx + a, y + c, cz + b, door ? "air" : win ? k % 3 == 0 ? "purple_stained_glass" : "light_blue_stained_glass" : wall); } else set(cx + a, y + c, cz + b, "air"); }
			set(cx, y + tall - 1, cz, "sea_lantern"); for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) if (k < 7) for (int d = 1; d <= 2; d++) set(cx + s * 3, y + tall + d, cz + t * 3, "purple_stained_glass");
			y += tall + 3; double a = k * 2.1 + .5; ox += Math.cos(a) * (3 + k * .4); oz += Math.sin(a) * (3 + k * .4);
		}
		int cx = TOWER[0] + ri(ox), cz = TOWER[2] + ri(oz); frame(cx, y + 9, cz, 6, .9, .62, .4, Math.PI / 4, "smooth_quartz"); frame(cx, y + 9, cz, 2.6, .7, .62, .9, Math.PI / 4, "pearlescent_froglight");
	}

	// ================================================================ 전망대 (안전한 곳)
	private void camp() {
		int cz = CAMP;
		for (int x = -CAMP_R; x <= CAMP_R; x++) for (int z = -CAMP_R; z <= CAMP_R; z++) { double q = r(x, z); if (q > CAMP_R - .5 || g(x, z + cz) < -90) continue; int m = Math.max(Math.abs(x), Math.abs(z)); set(x, 0, z + cz, q > CAMP_R - 2 ? "purpur_block" : m == 5 ? "amethyst_block" : m == 10 ? "purpur_pillar" : Math.floorMod(x, 5) == 0 || Math.floorMod(z, 5) == 0 ? "quartz_bricks" : (x + z & 1) == 0 ? "smooth_quartz" : "polished_diorite"); }
		for (int i = 0; i < 72; i++) { double a = i * Math.PI / 36; int x = ri(Math.cos(a) * CAMP_R), z = cz + ri(Math.sin(a) * CAMP_R); if (Math.abs(x) < 6 && z < cz || g(x, z) < -90) continue; if (i % 6 == 0) { col(x, 1, 3, z, "quartz_pillar"); solid(x, 6, z, 1, "purple_stained_glass"); set(x, 6, z, "pearlescent_froglight"); } else { set(x, 1, z, "smooth_quartz"); set(x, 2, z, "purple_stained_glass"); } }
		for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 4; k++) solid(s * (6 - k / 2), 2 + k * 3, cz - 22, 1, k % 2 == 0 ? "smooth_quartz" : "purpur_block"); for (int x = -4; x <= 4; x++) set(x, 13, cz - 22, Math.floorMod(x, 2) == 0 ? "amethyst_block" : "purpur_block");
		frame(0, 7, cz, 2.7, .55, .62, .3, Math.PI / 4, "smooth_quartz"); set(0, 7, cz, "pearlescent_froglight"); for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) set(a, 1, cz + b, Math.max(Math.abs(a), Math.abs(b)) == 2 ? "purpur_slab" : "light_blue_stained_glass"); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) set(a, 0, cz + b, "sea_lantern");   // 가운데 떠 있는 작은 테서랙트
		stall(-1, "purple_wool", "white_wool", "cartography_table", "barrel"); stall(1, "light_blue_wool", "white_wool", "smithing_table", "anvil");
		for (int[] t : new int[][]{{-13, 9}, {13, 9}, {-15, -12}, {15, -12}}) cherry(t[0], 0, cz + t[1]);
		for (int s = -1; s <= 1; s += 2) { for (int z = 3; z <= 6; z++) set(s * 7, 1, cz + z, "purpur_slab"); set(s * 7, 1, cz + 2, "lantern"); }
		gate((x, y, z, s) -> set(x, y, z, s), 0, 0, GATE);
	}
	/** 네모난 잎을 단 벚나무 */
	private void cherry(int x, int y, int z) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) set(x + a, y, z + b, "moss_block"); col(x, y + 1, y + 6, z, "cherry_log"); int[][] c = {{0, 8, 0, 2}, {2, 6, 1, 1}, {-2, 7, -1, 1}, {1, 10, -1, 1}}; for (int[] q : c) for (int a = -q[3]; a <= q[3]; a++) for (int b = -q[3]; b <= q[3]; b++) for (int d = -q[3]; d <= q[3]; d++) soft(x + q[0] + a, y + q[1] + b, z + q[2] + d, "cherry_leaves[persistent=true]"); }
	private void stall(int s, String c1, String c2, String... tools) {
		int cx = s * 14, cz = CAMP - 3;
		for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { set(cx + x, 0, cz + z, "smooth_quartz"); for (int y = 1; y < 6; y++) set(cx + x, y, cz + z, "air"); set(cx + x, 6 - (Math.max(Math.abs(x), Math.abs(z)) == 3 ? 1 : 0), cz + z, (Math.floorMod(x, 2) == 0) == (Math.floorMod(z, 2) == 0) ? c1 : c2); }
		for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) col(cx + x, 1, 4, cz + z, "purpur_pillar");
		for (int z = -2; z <= 2; z++) set(cx - s * 3, 1, cz + z, Math.abs(z) == 2 ? "amethyst_block" : "purpur_slab[type=top]"); set(cx - s * 3, 2, cz - 2, "lantern"); set(cx - s * 3, 2, cz + 2, "end_rod");
		set(cx + s * 2, 1, cz - 2, tools[0]); set(cx + s * 2, 1, cz + 2, tools[1]); set(cx, 5, cz, "lantern[hanging=true]");
	}
	/** 공간의 문: 네모와 마름모가 겹친 틀 */
	static void gate(ChronosDesign.Put3 out, int cx, int cy, int cz) {
		for (int a = -8; a <= 8; a++) for (int y = 0; y <= 15; y++) for (int d = -1; d <= 1; d++) {
			int b = y - 7, m = Math.max(Math.abs(a), Math.abs(b)), dia = Math.abs(a) + Math.abs(b); String s = null;
			if (y == 0) s = Math.abs(a) <= 6 ? d == 0 && Math.abs(a) < 5 ? "pearlescent_froglight" : "purpur_block" : null;
			else if (m == 6) s = d == 0 ? Math.abs(a) == 6 && Math.abs(b) == 6 ? "pearlescent_froglight" : (a + b & 1) == 0 ? "smooth_quartz" : "quartz_bricks" : Math.abs(a) == 6 && Math.abs(b) == 6 ? "amethyst_block" : null;
			else if (d == 0 && m > 6 && (dia == 8 || dia == 9)) s = "amethyst_block";
			else if (d == 0 && m == 5 && Math.abs(a) == 5 && Math.abs(b) == 5) s = "purple_stained_glass";
			if (s != null) out.set(cx + a, cy + y, cz + d, s);
		}
	}

	// ================================================================ 거꾸로 매달린 도시
	private void city() {
		for (int i = -8; i <= 8; i++) for (int j = -8; j <= 6; j++) {
			double q = r(i * P, j * P - ALTAR); if (q < 33 || q > 98 || h(i, 61, j) % 9 == 0) continue; int base = SKY + ri(5 * noise(i, j, 2.2, 5)), x0 = i * P, z0 = j * P, k = h(i, 62, j), tall = 7 + k % 9;
			for (int a = 1 - P / 2; a < P / 2; a++) for (int b = 1 - P / 2; b < P / 2; b++) { int in = Math.min(P / 2 - 1 - Math.abs(a), P / 2 - 1 - Math.abs(b)); for (int d = 0; d <= tall; d++) { if (in < d * 5 / (tall + 1)) break; set(x0 + a, base + d, z0 + b, d == 0 ? in == 0 ? "purpur_block" : (a + b & 1) == 0 ? "smooth_quartz" : "quartz_bricks" : d < 3 ? "calcite" : pick(h(x0 + a, base + d, z0 + b), DEEP)); } }
			int what = k / 9 % 8;
			if (what < 5) { int w = 3 + k % 2, len = 15 + h(i, 63, j) % 30; String wall = pick(k, "quartz_bricks", "smooth_quartz", "calcite"), trim = pick(k / 3, "purpur_pillar", "amethyst_block", "purpur_block"), glass = pick(k / 5, "light_blue_stained_glass", "purple_stained_glass", "yellow_stained_glass");   // 아래로 자라는 탑
				for (int d = 1; d <= len; d++) { int ww = d > len * .66 ? w - 1 : w, y = base - d; for (int a = -ww; a <= ww; a++) for (int b = -ww; b <= ww; b++) { int m = Math.max(Math.abs(a), Math.abs(b)); if (m < ww && d % 6 != 0) { if (m == 0 && d % 6 == 3) set(x0, y, z0, "sea_lantern"); continue; } boolean corner = Math.abs(a) == ww && Math.abs(b) == ww; set(x0 + a, y, z0 + b, m < ww || d % 6 == 0 || corner ? trim : d % 6 > 1 && d % 6 < 5 && Math.floorMod(Math.abs(a) == ww ? b : a, 2) == 0 ? glass : wall); } }
				for (int t = 0; t <= w; t++) for (int a = -w + 1 + t; a <= w - 1 - t; a++) for (int b = -w + 1 + t; b <= w - 1 - t; b++) set(x0 + a, base - len - 1 - t, z0 + b, "purpur_block"); set(x0, base - len - w - 1, z0, "end_rod[facing=down]"); }
			else if (what < 7) { col(x0, base - 6, base - 1, z0, "cherry_log"); for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) for (int d = 0; d < 4; d++) if (Math.abs(a) + Math.abs(b) + d < 7) soft(x0 + a, base - 5 - d, z0 + b, "cherry_leaves[persistent=true]"); }
			else { for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) set(x0 + a, base, z0 + b, "light_blue_stained_glass"); set(x0, base + 1, z0, "sea_lantern"); frame(x0, base - 7, z0, 2.4, .6, .6, .3, .78, "smooth_quartz"); set(x0, base - 7, z0, "pearlescent_froglight"); }
			if (h(i, 64, j) % 3 == 0) for (int a = P / 2; a < P + P / 2 && a < P; a++) set(x0 + a, base - 1, z0, "purpur_slab[type=top]");
		}
	}

	// ================================================================ 입방체 숲 · 들판
	private final List<int[]> used = new ArrayList<>();
	private boolean clear(int x, int z, double need) {
		if (!solidAt(x, z) || r(x, z) > R - 10 || r(x, z - CAMP) < CAMP_R + need || r(x, z - ALTAR) < 25 + need || Math.abs(x) < 7 + need && z > ALTAR) return false;
		if (Math.max(Math.abs(x - STAIR[0]), Math.abs(z - STAIR[2])) < 22 + need || Math.max(Math.abs(x - TOWER[0]), Math.abs(z - TOWER[2])) < 11 + need || x > HALL[0] - 8 && x < HALL[0] + 62 && Math.abs(z - HALL[2]) < 20 || x > 24 && x < 60 && Math.abs(z - STAIR[2]) < 5) return false;
		for (int[] u : used) if (r(u[0] - x, u[1] - z) < Math.max(need, u[2])) return false;
		return true;
	}
	private interface Piece { void at(int x, int y, int z, int i); }
	/** 판 한가운데 언저리에만 놓음 (이음매를 밟지 않게) */
	private void strew(int salt, int n, double need, int half, Piece p) { strew(salt, n, need, half, 0, 0, 999, p); }
	private void strew(int salt, int n, double need, int half, int ax, int az, double around, Piece p) {
		java.util.Random rn = new java.util.Random(salt); int got = 0;
		for (int t = 0; t < n * 80 && got < n; t++) { double a = rn.nextDouble() * Math.PI * 2, q = Math.sqrt(rn.nextDouble()) * (R - 10); int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q), lx = Math.floorMod(x + P / 2, P), lz = Math.floorMod(z + P / 2, P);
			if (lx <= half || lz <= half || lx >= P - half || lz >= P - half || r(x - ax, z - az) > around || !clear(x, z, need)) continue; used.add(new int[]{x, z, (int) need}); p.at(x, g(x, z), z, got++); }
	}
	private void forest() {
		strew(41, 46, 8, 2, -66, 34, 58, (x, y, z, i) -> {   // 유리 입방체 잎을 단 나무
			int t = 6 + h(i, 1, 1) % 8; String[] leaf = switch (i % 4) { case 0 -> new String[]{"purple_stained_glass", "magenta_stained_glass"}; case 1 -> new String[]{"light_blue_stained_glass", "cyan_stained_glass"}; case 2 -> new String[]{"amethyst_block", "purpur_block"}; default -> new String[]{"cherry_leaves[persistent=true]"}; };
			col(x, y + 1, y + t, z, i % 4 == 3 ? "cherry_log" : "purpur_pillar"); solid(x, y + t + 2, z, 2, leaf); set(x, y + t + 2, z, "pearlescent_froglight"); for (int k = 0; k < 3; k++) { double a = k * 2.1 + i; solid(x + ri(Math.cos(a) * 4), y + t - 1 + k * 2, z + ri(Math.sin(a) * 4), 1, leaf); } });
		strew(43, 22, 11, 2, (x, y, z, i) -> { int t = 5 + h(i, 1, 2) % 6; col(x, y + 1, y + t, z, "purpur_pillar"); solid(x, y + t + 2, z, 2, i % 2 == 0 ? "purple_stained_glass" : "light_blue_stained_glass"); set(x, y + t + 2, z, "sea_lantern"); solid(x + 3, y + t + 4, z - 2, 1, "magenta_stained_glass"); });
	}
	private void wild() {
		strew(57, 16, 13, 4, (x, y, z, i) -> { double s = 2.6 + i % 3 * .8; frame(x, y + s * 1.75 + 2, z, s, .8, .615, i * .7, Math.PI / 4, i % 2 == 0 ? "smooth_quartz" : "purpur_block"); solid(x, ri(y + s * 1.75 + 2), z, i % 2, i % 2 == 0 ? "pearlescent_froglight" : "amethyst_block"); set(x, y + 1, z, "amethyst_block"); });   // 떠 있는 입방체 틀
		strew(61, 18, 9, 3, (x, y, z, i) -> { int t = 7 + i % 6; for (int k = 0; k < t; k++) { int o = k > t / 2 ? 2 : 0; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (Math.abs(a) + Math.abs(b) < 2) set(x + a + (i % 2 == 0 ? o : 0), y + 1 + k + (o > 0 ? 1 : 0), z + b + (i % 2 == 1 ? o : 0), k == 0 || k == t - 1 ? "chiseled_quartz_block" : "quartz_pillar"); } });   // 중간이 어긋난 기둥
		strew(67, 9, 12, 4, (x, y, z, i) -> { for (int a = -3; a <= 3; a++) for (int k = 1; k <= 8; k++) { boolean rim = Math.abs(a) == 3 || k == 8; if (rim) set(x + a, y + k, z, k == 8 && a == 0 ? "sea_lantern" : "purpur_block"); else if (k > 1) set(x + a, y + k, z, i % 2 == 0 ? "purple_stained_glass" : "light_blue_stained_glass"); } });   // 유리로 막힌 문
		strew(71, 54, 4, 1, (x, y, z, i) -> { switch (i % 5) { case 0 -> solid(x, y + 1, z, 0, "amethyst_block"); case 1 -> set(x, y + 1, z, "amethyst_cluster"); case 2 -> { set(x, y + 1, z, "smooth_quartz"); set(x, y + 3, z, "purpur_block"); } case 3 -> set(x, y + 1, z, "end_rod"); default -> { set(x, y, z, "moss_block"); set(x, y + 1, z, "allium"); } } });
	}
	@Override void ore(int x, int y, int z) { if (!solidAt(x, z)) return; set(x, y, z, "ew:topos_ore"); ores.add(new int[]{x, y, z}); }
	private void veins() { strew(131, 46, 6, 2, (x, y, z, i) -> { solid(x, y + 1, z, 1, "obsidian", "crying_obsidian", "deepslate"); ore(x + 1, y + 2, z); ore(x - 1, y + 1, z + 1); if (i % 2 == 0) ore(x, y + 1, z - 1); set(x, y + 3, z, i % 3 == 0 ? "amethyst_cluster" : "purpur_slab"); }); }
	/** 섬 둘레와 하늘 사이를 떠도는 조각 */
	private void debris() {
		for (int i = 0; i < 230; i++) { double a = i * 2.39996, q = 26 + (h(i, 1, 41) % 1000) / 1000.0 * 112; int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q), y = 50 + h(i, 2, 41) % 46, half = i % 11 == 0 ? 2 : i % 3 == 0 ? 1 : 0; if (r(x, z - ALTAR) < 30 || Math.max(Math.abs(x - STAIR[0]), Math.abs(z - STAIR[2])) < 24 && y < 50 || Math.max(Math.abs(x - TOWER[0]), Math.abs(z - TOWER[2])) < 22 || !empty(x, y, z)) continue; solid(x, y, z, half, i % 4 == 0 ? new String[]{"obsidian", "crying_obsidian"} : i % 4 == 1 ? new String[]{"smooth_quartz", "calcite"} : i % 4 == 2 ? new String[]{"purpur_block"} : new String[]{"light_blue_stained_glass"}); }
		for (int i = 0; i < 90; i++) { double a = i * 2.39996, q = 118 + h(i, 3, 41) % 22; int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q), y = h(i, 4, 41) % 60 - 30; if (r(x, z - CAMP) < 34 || !empty(x, y, z)) continue; solid(x, y, z, i % 4 == 0 ? 2 : 1, i % 2 == 0 ? new String[]{"smooth_quartz", "purpur_block"} : new String[]{"obsidian", "amethyst_block"}); }
	}
}
