package com.elementalweapons.world.sky;

/**
 * 에온: 시간과 공간이 맞닿은 작은 섬. 서쪽 절반은 크로노스의 황동 톱니, 동쪽 절반은 토포스의 부서진 판, 그 사이를 빛나는 틈이 가름.
 *  남쪽 끝 문 → 틈을 따라 난 길 → 가운데 광장(반은 시계판, 반은 겹친 네모)과 시공의 제단. 위에는 반은 톱니·반은 입방체 틀인 거대한 고리
 */
final class AeonIsle extends IsleKit {
	static final int HALF = 80, ARRIVE = 46, GATE = 53; static final double R = 58;
	AeonIsle() { super(HALF, -64, 96); }
	private static final String[] WHITE = {"smooth_quartz", "quartz_block", "smooth_quartz", "calcite"}, DEEP = {"deepslate", "polished_blackstone", "deepslate", "smooth_basalt"};

	@Override void build() { land(); under(); plaza(); road(); halo(); west(); east(); gate(); joinAll(); }

	private static double edge(int x, int z) { double a = Math.atan2(z, x); return R - 7 + 3.5 * Math.sin(a * 5 + 1) + 2 * Math.sin(a * 11); }
	private static int lift(int x, int z) { double q = r(x, z); if (q < 26 || Math.abs(x) < 9 && z > 0) return 0; double k = Math.min(1, (q - 26) / 12); return x < 0 ? ri(k * 4 * SkyLayout.vnoise(x / 11.0 + 5, z / 11.0 + 5, 1801)) : ri(k * (h(Math.floorDiv(x, 8), 61, Math.floorDiv(z, 8)) % 6 - 1)); }
	private void land() {
		for (int x = -HALF; x < HALF; x++) for (int z = -HALF; z < HALF; z++) {
			int c = (x + HALF) * 2 * HALF + z + HALF; height[c] = -99; double q = r(x, z), e = edge(x, z); boolean pier = Math.abs(x) <= 7 && z > 0 && z <= GATE + 3; if (q > e && !pier) continue;
			if (x > 0 && !pier && q > 34 && h(Math.floorDiv(x, 8), 62, Math.floorDiv(z, 8)) % 100 < (q - 34) * 2.6) continue;   // 동쪽 가장자리는 조각나 떨어져 나감
			int y = lift(x, z), deep = pier && q > e ? 3 : ri(4 + 38 * Math.pow(1 - Math.min(1, q / (R + 4)), .8)) + h(x >> 2, 7, z >> 2) % 4; height[c] = y; boolean rift = Math.abs(x) < 1;
			for (int d = 1; d <= deep; d++) { int k = h(x >> 1, y - d >> 1, z >> 1); set(x, y - d, z, rift ? "sea_lantern" : x < 0 ? d < 3 ? pick(k, BRASS) : k % 11 == 0 ? "raw_gold_block" : pick(k, DEEP) : d < 3 ? pick(k, WHITE) : k % 9 == 0 ? "amethyst_block" : pick(k, DEEP)); }
			int lx = Math.floorMod(x, 8), lz = Math.floorMod(z, 8);
			set(x, y, z, x < 0 ? h(x, 3, z) % 5 == 0 ? "moss_block" : q % 9 < 1 ? "waxed_cut_copper" : h(x, 4, z) % 3 == 0 ? "smooth_sandstone" : "polished_diorite" : lx == 0 || lz == 0 ? (h(x, 5, z) % 6 == 0 ? "pearlescent_froglight" : "purpur_block") : (lx + lz) % 7 == 0 ? "chiseled_quartz_block" : "smooth_quartz");
		}
		for (int i = 0; i < 46; i++) { double a = -1.45 + 2.9 * (h(i, 1, 9) % 1000) / 1000, q = R - 6 + h(i, 2, 9) % 20; int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q), y = h(i, 3, 9) % 26 - 9; if (Math.abs(x) < 12) continue; solid(x, y, z, h(i, 4, 9) % 5 == 0 ? 2 : 1, i % 3 == 0 ? new String[]{"purpur_block", "amethyst_block"} : WHITE); }   // 떠다니는 조각
	}
	private void under() {
		mountGear(-9, 46, 37, 26, 4, 3); gear(-14, -24, 0, 'y', 17, 2, "gold_block", "waxed_cut_copper", "sea_lantern", true);
		double[][] v = frame(16, -26, 6, 10, 1.1, .7, .5, .3, "smooth_quartz", "purpur_block"); for (double[] q : v) ball(q[0], q[1], q[2], 1.8, 1.8, "amethyst_block"); frame(16, -26, 6, 4, .8, .7, 1, .3, "pearlescent_froglight");
	}
	private void plaza() {
		for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) {
			double q = r(x, z); if (q > 24.4) continue; int m = Math.max(Math.abs(x), Math.abs(z)), d = Math.abs(x) + Math.abs(z); String s;
			if (Math.abs(x) < 1) s = "pearlescent_froglight";
			else if (q > 23) s = x < 0 ? "gold_block" : "purpur_block";
			else if (x < 0) { double a = Math.atan2(z, x), t = Math.floorMod(ri(Math.toDegrees(a)), 30); boolean tick = t < 4 || t > 26; s = q > 18 && q < 22 && tick ? "gold_block" : q > 17 && q <= 18 || q > 22 ? "waxed_cut_copper" : q > 9 && q <= 10 ? "gold_block" : q < 9 && (ri(q) % 3 == 0) ? "waxed_exposed_cut_copper" : (x + z & 1) == 0 ? "smooth_sandstone" : "cut_sandstone"; }
			else s = m == 17 || d == 24 ? "amethyst_block" : m == 11 ? "pearlescent_froglight" : d == 15 ? "crying_obsidian" : m == 6 ? "purpur_pillar" : (m % 2 == 0) ? "smooth_quartz" : "quartz_bricks";
			set(x, 0, z, s); set(x, -1, z, "obsidian"); height[(x + HALF) * 2 * HALF + z + HALF] = 0; for (int y = 1; y < 14; y++) set(x, y, z, "air");
		}
		for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { int m = Math.max(Math.abs(x), Math.abs(z)); if (m == 3) set(x, 1, z, x < 0 ? "waxed_cut_copper_slab" : x == 0 ? "smooth_quartz_slab" : "purpur_slab"); else set(x, 1, z, m == 2 ? x < 0 ? "gold_block" : x == 0 ? "sea_lantern" : "amethyst_block" : "chiseled_quartz_block"); }
		set(0, 2, 0, "lodestone");
		for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) { int x = s * 16, z = t * 14; if (s < 0) { col(x, 1, 9, z, "waxed_cut_copper"); col(x, 3, 3, z, "gold_block"); gear(x, 12, z, 'z', 3, 1, "gold_block", "waxed_copper_block", "sea_lantern", false); } else for (int k = 0; k < 4; k++) { solid(x - k / 2, 2 + k * 4, z - t * (k / 2), 1, k % 2 == 0 ? "smooth_quartz" : "purpur_block"); set(x - k / 2, 4 + k * 4, z - t * (k / 2), "end_rod"); } }
	}
	private void road() {
		for (int z = 25; z <= GATE + 3; z++) for (int x = -4; x <= 4; x++) set(x, 0, z, x == 0 ? "pearlescent_froglight" : x < 0 ? x == -4 ? "gold_block" : (z & 1) == 0 ? "waxed_cut_copper" : "smooth_sandstone" : x == 4 ? "purpur_block" : (z & 1) == 0 ? "quartz_bricks" : "smooth_quartz");
		for (int z = 28; z <= GATE - 4; z += 6) { col(-6, 1, 3, z, "waxed_cut_copper"); set(-6, 4, z, "lantern"); set(6, 1, z, "chiseled_quartz_block"); set(6, 2, z, "purpur_pillar"); set(6, 4, z, "pearlescent_froglight"); for (int k = -1; k <= 1; k++) { if (g(-6, z) > -90) set(-6, 0, z + k, "waxed_cut_copper"); if (g(6, z) > -90) set(6, 0, z + k, "purpur_block"); } }
	}
	/** 하늘의 고리: 서쪽 반은 톱니 시계, 동쪽 반은 입방체 */
	private void halo() {
		int cy = 34; double RR = 21;
		for (int x = -26; x <= 26; x++) for (int y = -26; y <= 26; y++) { double q = r(x, y), a = Math.atan2(y, x), t = (a / (Math.PI * 2) * 24 % 1 + 1) % 1; if (x > 0) continue;
			for (int d = -1; d <= 1; d++) if (q <= RR && q > RR - 3 || q > RR && q < RR + 2.4 && t < .5) set(x, cy + y, d, d == 0 && q < RR - 1 && q > RR - 2 ? "gold_block" : pick(h(x, y, d) >> 2, BRASS)); else if (d == 0 && q > 15 && q < 17.2 && Math.floorMod(ri(Math.toDegrees(a)), 30) < 5) set(x, cy + y, 0, "pearlescent_froglight"); }
		for (int i = 0; i < 13; i++) { double a = -Math.PI / 2 + i * Math.PI / 12; solid(ri(Math.cos(a) * RR), cy + ri(Math.sin(a) * RR), i % 2 == 0 ? 0 : i % 4 == 1 ? 1 : -1, i % 3 == 0 ? 2 : 1, i % 2 == 0 ? WHITE : new String[]{"purpur_block", "amethyst_block"}); }
		double tilt = Math.atan(1 / Math.sqrt(2)); double[][] out = frame(0, cy, 0, 7.2, 1, tilt, .4, Math.PI / 4, "smooth_quartz", "gold_block", "smooth_quartz"), in = frame(0, cy, 0, 3, .7, tilt, .4, Math.PI / 4, "pearlescent_froglight");
		for (int i = 0; i < 8; i++) { bar(in[i], out[i], .6, "light_blue_stained_glass", "purple_stained_glass"); ball(out[i][0], out[i][1], out[i][2], 1.6, 1.6, i % 2 == 0 ? "gold_block" : "amethyst_block"); } ball(0, cy, 0, 1.4, 1.4, "sea_lantern");
		bar(new double[]{0, cy + 9, 0}, new double[]{0, cy + 19, 0}, .9, "gold_block"); bar(new double[]{-9, cy - 3, 0}, new double[]{-14, cy - 6, 0}, .9, "gold_block");   // 멈춘 바늘 둘
	}
	/** 서쪽: 맞물린 톱니와 시계탑 */
	private void west() {
		int tx = -38, tz = -14, y = g(tx, tz) < -90 ? 0 : g(tx, tz);
		for (int k = 0; k <= 30; k++) for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { int m = Math.max(Math.abs(a), Math.abs(b)); boolean corner = Math.abs(a) == 4 && Math.abs(b) == 4; if (m < 4 && k % 10 != 0) continue; if (corner && k % 10 == 0) continue; set(tx + a, y + k, tz + b, corner ? "waxed_cut_copper" : k % 10 == 0 ? "gold_block" : m == 4 && k < 4 && b == 0 && a == 4 ? "air" : Math.floorMod(k, 10) > 3 && Math.floorMod(k, 10) < 8 && Math.min(Math.abs(a), Math.abs(b)) < 2 ? "light_blue_stained_glass" : (k + a + b & 1) == 0 ? "smooth_sandstone" : "cut_sandstone"); }
		for (int k = 0; k <= 9; k++) for (int a = -5 + k / 2; a <= 5 - k / 2; a++) for (int b = -5 + k / 2; b <= 5 - k / 2; b++) if (Math.max(Math.abs(a), Math.abs(b)) == 5 - k / 2 || k == 9) set(tx + a, y + 31 + k, tz + b, "waxed_oxidized_cut_copper"); col(tx, y + 41, y + 45, tz, "gold_block");
		for (int a = -3; a <= 3; a++) for (int c = -3; c <= 3; c++) { double q = r(a, c); if (q < 3.4) { String s = q > 2.6 ? "gold_block" : a == 0 && c >= 0 || c == 0 && a >= 0 && a < 2 ? "black_concrete" : "pearlescent_froglight"; set(tx + 5, y + 25 + c, tz + a, s); set(tx + a, y + 25 + c, tz + 5, s); } }
		int gz = 22, gx = -36; gear(gx, 12, gz, 'z', 9, 2, "gold_block", "waxed_cut_copper", "sea_lantern", true); gear(gx + 13, 6, gz + 1, 'z', 4, 2, "waxed_cut_copper", "waxed_exposed_cut_copper", "gold_block", false); gear(gx - 3, 26, gz, 'z', 5, 2, "waxed_oxidized_cut_copper", "waxed_copper_block", "gold_block", true); col(gx, g(gx, gz) < -90 ? 0 : g(gx, gz), 11, gz - 1, "polished_deepslate");
		for (int[] t : new int[][]{{-28, -30}, {-48, 6}, {-26, 34}, {-20, -40}}) if (g(t[0], t[1]) > -90) tree2(t[0], g(t[0], t[1]), t[1], 6, 3.4, "stripped_birch_log", "azalea_leaves[persistent=true]", "flowering_azalea_leaves[persistent=true]", "honey_block");
	}
	/** 동쪽: 기울어 뜬 입방체 틀과 허공의 계단 */
	private void east() {
		double[][] q = {{38, 16, -18, 8, .6, .4, .2}, {42, 13, 20, 6, .9, .2, .6}, {27, 26, -36, 4.5, .3, .8, .5}, {30, 30, 34, 4, .5, .1, .9}};
		for (double[] f : q) { double[][] v = frame(f[0], f[1], f[2], f[3], .8, f[4], f[5], f[6], "smooth_quartz", "quartz_bricks"); for (double[] p : v) ball(p[0], p[1], p[2], 1.3, 1.3, "amethyst_block", "purpur_block"); frame(f[0], f[1], f[2], f[3] * .4, .6, f[4], f[5] + .5, f[6], "pearlescent_froglight"); }
		for (int i = 0; i < 22; i++) for (int k = -1; k <= 1; k++) { double a = -.9 + i * .085; int x = ri(Math.cos(a) * (31 + i * .2)), z = ri(Math.sin(a) * (31 + i * .2)); set(x, 2 + i, z + k, i % 4 == 0 ? "purpur_block" : "smooth_quartz"); if (k == 0 && i % 5 == 0) set(x, 3 + i, z + 1, "end_rod"); }
		for (int i = 0; i < 7; i++) { int x = 24 + h(i, 81, 1) % 22, z = h(i, 82, 1) % 70 - 35; if (r(x, z) < 27 || g(x, z) < -90) continue; crystal2(x, g(x, z), z); }
	}
	/** 돌아가는 문: 왼쪽은 톱니, 오른쪽은 네모 틀 */
	private void gate() {
		for (int x = -7; x <= 7; x++) for (int y = 0; y <= 13; y++) for (int d = -1; d <= 1; d++) { int b = y - 6; double q = r(x, b); int m = Math.max(Math.abs(x), Math.abs(b)); boolean on = x < 0 ? q > 5 && q < 6.8 : x == 0 ? m == 6 : m == 6; if (on && (d == 0 || m == 6 && x > 0 && Math.abs(b) == 6 || x < 0 && Math.floorMod(ri(Math.toDegrees(Math.atan2(b, x))), 45) < 14)) set(x, y + 1, GATE + d, x < 0 ? pick(h(x, y, d), BRASS) : x == 0 ? "gold_block" : (x + y & 1) == 0 ? "smooth_quartz" : "purpur_block"); }
	}
}
