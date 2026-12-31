package com.elementalweapons.world.sky;

import java.util.ArrayList;
import java.util.List;

/**
 * 용의 무덤: 산만 한 용의 뼈가 누운 잿빛 섬. y 0 = 길바닥, +z = 남쪽.
 *  남쪽 끝 야영지(안전) → 벌어진 용의 입 → 목뼈 밑 → 갈비뼈 성당 가운데의 제단.
 *  서북쪽은 용암이 흐르는 화산, 동쪽은 작은 용들의 묘지, 곳곳에 용 사냥꾼들이 남긴 거대한 검
 */
final class DragonIsle extends IsleKit {
	static final int HALF = 144, CAMP = 96, CAMP_R = 23, ALTAR = -14;
	static final double R = 122;
	/** 가게 둘 (x, z), 문, 도착 자리 */
	static final int[][] STALL = {{-14, 93}, {14, 93}};
	static final int GATE = 112, ARRIVE = 105;
	private static final int VX = -62, VZ = -58;   // 화산

	DragonIsle() { super(HALF, -80, 96); }

	private static final String[] BONE = {"bone_block", "bone_block", "calcite", "bone_block", "mushroom_stem"}, OLD = {"calcite", "bone_block", "smooth_sandstone", "mushroom_stem"}, HORN = {"polished_blackstone", "blackstone", "gray_terracotta"};

	@Override void build() { terrain(); volcano(); river(); road(); ribs(); neck(); skull(); wings(); tail(); altar(); camp(); graves(); swords(); wild(); veins(); under(); joinAll(); }

	private static double noise(double x, double z, double s, int k) { return SkyLayout.vnoise(x / s + 31, z / s + 17, 900 + k); }
	private static double smooth(double e0, double e1, double v) { double t = Math.max(0, Math.min(1, (v - e0) / (e1 - e0))); return t * t * (3 - 2 * t); }

	// ================================================================ 땅
	private void terrain() {
		for (int x = -HALF; x < HALF; x++) for (int z = -HALF; z < HALF; z++) {
			int c = (x + HALF) * 2 * HALF + z + HALF; double q = r(x, z), a = Math.atan2(z, x);
			double e = R + 10 * (SkyLayout.vnoise(Math.cos(a) * 4 + 20, Math.sin(a) * 4 + 20, 921) * 2 - 1) - q;
			height[c] = -99; if (e <= 0) continue;
			double body = smooth(20, 34, Math.min(r(x, Math.max(0, Math.abs(z + 8) - 46)), 999)), way = smooth(5, 15, Math.abs(x) + (z > 40 ? 0 : 99)), camp = smooth(CAMP_R, CAMP_R + 12, r(x, z - CAMP));
			double flat = Math.min(body, Math.min(z > 40 && z < CAMP ? way : 1, camp));
			double hh = flat * (15 * SkyLayout.fbm(x / 30.0 + 40, z / 30.0 + 40, 922) - 4.5 + 9 * Math.max(0, SkyLayout.fbm(x / 16.0, z / 16.0, 923) - .56) * 2.4) - (e < 8 ? (8 - e) * .7 * flat : 0);
			int top = ri(hh); height[c] = top;
			int bot = Math.max(BOT + 1, Math.min(-ri(8 + 58 * (1 - Math.pow(Math.min(1, q / R), 1.4)) + 9 * SkyLayout.vnoise(x / 8.0, z / 8.0, 924) + (h(x, 3, z) % 8 == 0 ? 4 : 0)), top - 5));
			double crack = Math.abs(SkyLayout.fbm(x / 26.0 + 5, z / 26.0 + 5, 925) - .5);
			for (int y = bot; y <= top; y++) { int k = h(x >> 1, y >> 1, z >> 1) % 14; set(x, y, z, y == top ? turf(x, z, crack) : y > top - 3 ? pick(h(x, y, z), "blackstone", "basalt", "tuff") : k < 5 ? "deepslate" : k < 9 ? "blackstone" : k < 11 ? "smooth_basalt" : k == 11 ? "magma_block" : k == 12 ? "bone_block" : "tuff"); }
		}
	}
	private String turf(int x, int z, double crack) {
		double n = noise(x, z, 13, 1); int k = h(x, 5, z);
		if (crack < .012 && r(x, z - CAMP) > CAMP_R + 4 && r(x, z + 8) > 26) return k % 3 == 0 ? "crying_obsidian" : "magma_block";
		if (crack < .03) return pick(k, "blackstone", "smooth_basalt", "blackstone");
		return n > .74 ? pick(k, "soul_soil", "coarse_dirt", "soul_soil") : n > .5 ? pick(k, "tuff", "tuff", "andesite", "smooth_basalt") : n > .26 ? pick(k, "basalt", "smooth_basalt", "blackstone") : pick(k, "gray_terracotta", "tuff", "cyan_terracotta");
	}
	/** 땅을 다시 고른 높이로 */
	private void lift(int x, int z, int top, String... s) {
		int c = (x + HALF) * 2 * HALF + z + HALF, was = height[c]; if (was < -90) return;
		if (top > was) for (int y = was; y <= top; y++) set(x, y, z, pick(h(x >> 1, y >> 1, z >> 1), s)); else for (int y = top + 1; y <= was; y++) set(x, y, z, "air");
		set(x, top, z, pick(h(x >> 1, top, z >> 1), s)); height[c] = top;
	}

	// ================================================================ 화산
	private void volcano() {
		for (int x = VX - 46; x <= VX + 46; x++) for (int z = VZ - 46; z <= VZ + 46; z++) {
			if (g(x, z) < -90) continue; double q = r(x - VX, z - VZ), w = q + 5 * (noise(x, z, 9, 4) - .5); if (w > 43) continue;
			double up = 50 * Math.pow(1 - w / 43, 1.25) + 3 * (noise(x, z, 5, 5) - .5); int top = ri(g(x, z) + up);
			if (w < 9) { lift(x, z, 31, "blackstone", "magma_block", "blackstone", "smooth_basalt"); if (q < 8) { set(x, 32, z, "lava"); set(x, 33, z, "lava"); set(x, 31, z, "magma_block"); } continue; }
			lift(x, z, Math.min(top, 40), "blackstone", "smooth_basalt", "basalt", "blackstone", "tuff");
			if (h(x, 2, z) % 23 == 0) set(x, g(x, z), z, "magma_block");
		}
		for (int i = 0; i < 26; i++) { double a = i * .7, q = 10 + i % 4; int x = VX + ri(Math.cos(a) * q), z = VZ + ri(Math.sin(a) * q), y = g(x, z); for (int k = 0; k < 3 + h(i, 1, 1) % 5; k++) set(x, y + k, z, "basalt"); }   // 분화구 이빨
		for (int i = 0; i < 40; i++) { double t = i / 39.0; puff(VX + 26 * t * t + 5 * Math.sin(t * 9), 40 + 40 * t, VZ - 14 * t, 3 + 9 * t, 2.4 + 4 * t, t < .25 ? "gray_wool" : "light_gray_wool", "gray_wool", "light_gray_wool"); }   // 굳은 연기
	}
	/** 분화구에서 흘러내린 용암 강 → 못 → 섬 끝 폭포 */
	private void river() {
		double x = VX - 6, z = VZ + 8; int low = 31;
		double[][] way = {{-62, -46}, {-72, -30}, {-66, -8}, {-78, 14}, {-74, 36}, {-88, 52}, {-104, 60}, {-124, 66}};
		for (double[] w : way) { double d = r(w[0] - x, w[1] - z), sx = (w[0] - x) / d, sz = (w[1] - z) / d;
			for (double t = 0; t < d; t += .5) { double px = x + sx * t, pz = z + sz * t; int gg = g(ri(px), ri(pz)); if (gg < -90) break; low = Math.min(low, gg - 1);
				for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) { int X = ri(px) + a, Z = ri(pz) + b; double q = r(a, b); if (q > 5 || g(X, Z) < -90) continue;
					if (q <= 2.6) { for (int y = low + 1; y <= g(X, Z); y++) set(X, y, Z, "air"); set(X, low, Z, "lava"); set(X, low - 1, Z, "magma_block"); set(X, low - 2, Z, "blackstone"); height[(X + HALF) * 2 * HALF + Z + HALF] = low; }
					else if (g(X, Z) < low + 1) lift(X, Z, low + 1, "blackstone", "magma_block", "smooth_basalt"); else if (g(X, Z) > low + 4 && q < 3.8) lift(X, Z, low + 3, "blackstone", "smooth_basalt"); } }
			x = w[0]; z = w[1]; }
		for (int[] p : new int[][]{{-48, 40, 8}, {66, 30, 7}, {54, -74, 9}, {-20, -98, 6}}) {   // 용암 못
			int low2 = 99; for (int a = -p[2] - 2; a <= p[2] + 2; a++) for (int b = -p[2] - 2; b <= p[2] + 2; b++) if (r(a, b) <= p[2] + 2 && g(p[0] + a, p[1] + b) > -90) low2 = Math.min(low2, g(p[0] + a, p[1] + b));
			for (int a = -p[2] - 2; a <= p[2] + 2; a++) for (int b = -p[2] - 2; b <= p[2] + 2; b++) { int X = p[0] + a, Z = p[1] + b; double q = r(a, b) + noise(X, Z, 4, 8) * 2; if (g(X, Z) < -90) continue;
				if (q <= p[2]) { lift(X, Z, low2 - 1, "magma_block", "blackstone"); set(X, low2, Z, "lava"); set(X, low2 - 2, Z, "blackstone"); } else if (q <= p[2] + 2) lift(X, Z, low2 + 1, "blackstone", "smooth_basalt", "magma_block"); } }
	}
	private boolean lava(int x, int z) { var s = get(x, g(x, z), z); var u = get(x, g(x, z) + 1, z); return s != null && !s.getFluidState().isEmpty() || u != null && !u.getFluidState().isEmpty(); }

	// ================================================================ 길
	private void road() {
		for (int z = -14; z < CAMP; z++) for (int x = -4; x <= 4; x++) {
			double w = Math.abs(x + 1.2 * Math.sin(z / 9.0)); if (w > 3.6 || h(x, 1, z) % 9 == 0 && w > 2) continue;
			set(x, g(x, z), z, w > 2.8 ? pick(h(x, 2, z), "polished_blackstone", "blackstone") : pick(h(x, 3, z), "polished_blackstone_bricks", "cracked_polished_blackstone_bricks", "deepslate_tiles", "polished_blackstone_bricks", "cracked_deepslate_tiles"));
		}
		for (int z : new int[]{-2, 8, 18, 28, 38}) for (int s = -1; s <= 1; s += 2) torch(s * 6, z);
	}
	private void torch(int x, int z) { int y = g(x, z); set(x, y + 1, z, "polished_blackstone"); col(x, y + 2, y + 3, z, "polished_blackstone_wall"); set(x, y + 4, z, "bone_block"); set(x, y + 5, z, "magma_block"); set(x, y + 6, z, "shroomlight"); for (int s = -1; s <= 1; s += 2) { set(x + s, y + 5, z, "bone_block[axis=x]"); set(x + s, y + 6, z, "polished_blackstone_wall"); } }

	// ================================================================ 뼈
	private void bone(double x, double y, double z, double w) { ball(x, y, z, w, w, BONE); }
	/** 굵기가 변하는 뼈 한 줄기 */
	private void limb(double[] a, double[] b, double w0, double w1, double sag, String... s) {
		double d = Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])); int n = (int) Math.ceil(d * 1.4);
		for (int i = 0; i <= n; i++) { double t = i / (double) n, end = 1 + .45 * Math.pow(Math.abs(t * 2 - 1), 6), w = (w0 + (w1 - w0) * t) * end; ball(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t + sag * Math.sin(t * Math.PI), a[2] + (b[2] - a[2]) * t, w, w, s); }
	}
	private static double spineY(double z) { return 25 + 4 * Math.sin((z + 46) / 74 * Math.PI) - (z > 24 ? (z - 24) * .15 : 0); }
	private void ribs() {
		for (int z = -48; z <= 28; z++) { double y = spineY(z); boolean joint = Math.floorMod(z, 5) == 0; ball(0, y, z, joint ? 3.1 : 2.2, joint ? 2.9 : 2, BONE);
			if (joint) { double tall = 8 + 4 * Math.sin((z + 48) / 76.0 * Math.PI); for (double t = 0; t < tall; t += .5) ball(0, y + 2 + t, z - t * .35, Math.max(.6, 1.6 - t * .1), Math.max(.6, 1.6 - t * .1), BONE); for (int s = -1; s <= 1; s += 2) limb(new double[]{s * 2, y, z}, new double[]{s * 6, y + 1.5, z}, 1.2, .8, 0, BONE); } }
		int i = 0;
		for (int z = 24; z >= -36; z -= 6, i++) for (int s = -1; s <= 1; s += 2) {
			double k = Math.sin((z + 50) / 88.0 * Math.PI), rx = 9 + 11 * k, y0 = spineY(z); boolean broken = i == 3 && s > 0 || i == 7 && s < 0;
			for (double a = 0; a <= (broken ? 1.35 : 2.75); a += .03) { double x = Math.sin(a) * rx * (a > 1.6 ? 1 - (a - 1.6) * .22 : 1), y = y0 / 2 + 1 + Math.cos(a) * (y0 / 2 + .5), w = 1.75 - a * .28; ball(s * x, y, z + a * 1.6, Math.max(.8, w), Math.max(.8, w), BONE); }
			if (broken) limb(new double[]{s * (rx + 3), g(s * ri(rx + 3), z) + 1, z - 5}, new double[]{s * (rx + 12), g(s * ri(rx + 12), z + 4) + 1.2, z + 5}, 1.5, .9, 1.4, OLD);   // 부러져 떨어진 갈비뼈
		}
		for (int s = -1; s <= 1; s += 2) {   // 골반과 뒷다리
			limb(new double[]{0, 25, -47}, new double[]{s * 14, 20, -52}, 3.4, 3, 2, BONE);
			limb(new double[]{s * 14, 20, -52}, new double[]{s * 27, 15, -36}, 2.8, 2.4, 2, BONE); limb(new double[]{s * 27, 15, -36}, new double[]{s * 31, 2, -52}, 2.4, 1.9, 0, BONE);
			for (int f = -1; f <= 1; f++) limb(new double[]{s * 31, 2, -52}, new double[]{s * (31 + f * 5), 1, -42 + Math.abs(f) * 2}, 1.6, .8, 1.6, BONE);
		}
	}
	private void neck() {
		for (double t = 0; t <= 1; t += .02) { double z = 28 + 18 * t, y = spineY(28) + (17 - spineY(28)) * t * t; boolean j = ri(t * 50) % 10 == 0; bone(0, y, z, j ? 3 : 2.1); if (j) for (double k = 0; k < 5; k += .5) bone(0, y + 2 + k, z - k * .4, Math.max(.6, 1.4 - k * .16)); }
	}
	/** 머리뼈: 길이 벌어진 입 안을 지나감 */
	private void skull() {
		for (int z = 43; z <= 78; z++) { double t = (z - 43) / 35.0, w = t < .4 ? 12.5 : t < .62 ? 12.5 - (t - .4) * 18 : 8.5 - (t - .62) * 3 - Math.max(0, t - .86) * 20, top = t < .38 ? 20 + 4 * Math.sin(t / .38 * Math.PI * .6) : t < .55 ? 23.8 - (t - .38) * 46 : 16 - (t - .55) * 6, roof = 9 - t * 1.4;
			for (int x = -14; x <= 14; x++) { double ax = Math.abs(x); if (ax > w) continue;
				double dome = top - Math.pow(ax / w, 3) * (t < .5 ? 6 : 3);
				for (int y = ri(roof); y <= dome; y++) {
					double ez = (z - 57.5) / 4.4, ey = (y - 16.5) / 3.6; boolean socket = ax > w - 6.5 && ez * ez + ey * ey < 1, nose = t > .9 && ax > 1 && ax < 3.6 && y > 10.4 && y < 12.6;
					if (socket || nose) continue;
					if (y > roof + 3 && y < dome - 2 && ax < w - 2.4) continue;   // 속은 빔
					set(x, y, z, pick(h(x, y, z) >> 3, BONE)); }
				if (t < .3 && ax > w - 2.4) for (int y = 1; y < roof; y++) if (y > 2 || t > .06) set(x, y, z, pick(h(x, y, z) >> 3, BONE));   // 턱 이음매
				if (ax > w - 2.2) { set(x, g(x, z) + 1, z, pick(h(x, 1, z) >> 3, OLD)); if (ax > w - 1.2) set(x, g(x, z) + 2, z, pick(h(x, 2, z) >> 3, OLD)); } }   // 아래턱
			if (t > .34 && z % 4 == 0) for (int s = -1; s <= 1; s += 2) { int x = s * ri(w - 1), big = z % 8 == 0 || t > .85 ? 5 : 3; for (int k = 0; k < big; k++) { double q = 1.1 * (1 - k / (double) big); ball(x, roof - k, z, Math.max(.5, q), .6, "smooth_quartz"); if (z % 8 != 0) ball(x, g(x, z) + 3 + k * .7, z + 2, Math.max(.5, q), .6, "smooth_quartz"); } }
		}
		for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 7; k++) ball(s * 5, 8 - k, 77 - k * .15, Math.max(.5, 1.5 - k * .2), .7, "smooth_quartz", "smooth_quartz", "calcite");   // 앞송곳니
		for (int i = 0; i < 3; i++) { double z = 74 - i * 5; for (double k = 0; k < 5 - i * .6; k += .5) ball(0, 13.5 + i * 1.4 + k, z - k * .7, Math.max(.5, 1.3 - k * .2), .7, HORN); }   // 콧등 뿔
		for (int s = -1; s <= 1; s += 2) limb(new double[]{s * 4, 17, 66}, new double[]{s * 11.5, 21, 54}, 1.5, 1.8, .6, BONE);   // 눈썹뼈
		for (int x = -6; x <= 6; x += 3) { for (int k = 0; k < 4; k++) if (Math.abs(x) > 1) set(x, 7 - k, 78, "smooth_quartz"); }
		for (int s = -1; s <= 1; s += 2) {
			ball(s * 9.5, 16.5, 57.5, 2.2, 2, "shroomlight", "magma_block", "shroomlight");   // 꺼지지 않은 눈
			limb(new double[]{s * 8, 21, 47}, new double[]{s * 17, 29, 36}, 3, 2.2, 1, HORN); limb(new double[]{s * 17, 29, 36}, new double[]{s * 19, 42, 27}, 2.2, .7, -1, HORN);
			limb(new double[]{s * 11, 15, 46}, new double[]{s * 21, 17, 37}, 2, .7, -1, HORN); limb(new double[]{s * 11, 21, 55}, new double[]{s * 13, 25, 50}, 1.4, .6, 0, HORN);
		}
		for (int z = 50; z <= 74; z += 8) set(0, 8, z, "shroomlight");
	}
	/** 펼친 채 무너진 두 날개: 뼈대와 찢긴 막 */
	private void wings() {
		for (int s = -1; s <= 1; s += 2) {
			double[] a = {s * 6, 25, 20}, e = {s * 34, 46, 30}, w = {s * 62, 36, 6};
			limb(a, e, 3.2, 2.6, 4, BONE); limb(e, w, 2.6, 2.1, 4, BONE); limb(w, new double[]{s * 66, 44, 12}, 1.4, .6, 0, HORN);
			double[][] tip = {{s * 100, 5, 44}, {s * 106, 4, 8}, {s * 96, 3, -28}, {s * 64, 3, -46}};
			for (double[] q : tip) { int gg = g(ri(q[0]), ri(q[2])); if (gg > -90) q[1] = gg + 1; limb(w, q, 1.7, .8, 7, BONE); }
			for (int f = 0; f < 3; f++) for (double u = .08; u < 1; u += .011) for (double v = 0; v <= 1; v += .02) {
				double sag = 7 * Math.sin(u * Math.PI), x = w[0] + (tip[f][0] + (tip[f + 1][0] - tip[f][0]) * v - w[0]) * u, z = w[2] + (tip[f][2] + (tip[f + 1][2] - tip[f][2]) * v - w[2]) * u, y = w[1] + (tip[f][1] + (tip[f + 1][1] - tip[f][1]) * v - w[1]) * u + sag * (1 - .3 * Math.sin(v * Math.PI));
				double rag = noise(x * 1.3, z * 1.3, 7, 20 + f); if (u > .52 + .3 * rag + .22 * Math.abs(v - .5) || rag < .24) continue;
				soft(ri(x), ri(y), ri(z), pick(h(ri(x), 1, ri(z)) >> 3, "red_terracotta", "brown_terracotta", "red_terracotta", "terracotta", "red_nether_bricks")); }
		}
	}
	private void tail() {
		double x = 0, z = -48, y = 24, a = -Math.PI / 2; int n = 0;
		for (int i = 0; i < 150; i++) { double t = i / 149.0; a += .0165 + .006 * t; x += Math.cos(a) * 1.05; z += Math.sin(a) * 1.05; double gy = g(ri(x), ri(z)); if (gy < -90) break; y += (Math.max(gy + 1.5, 24 * (1 - t * 5)) - y) * .16;
			double w = 2.8 * (1 - t * .8); boolean j = i % 6 == 0; bone(x, y, z, w * (j ? 1.25 : .85)); if (j) for (double k = 0; k < 6 * (1 - t); k += .5) bone(x, y + w + k, z, Math.max(.55, 1.2 - k * .14)); n = i; }
		for (int s = -1; s <= 1; s++) limb(new double[]{x, y, z}, new double[]{x + Math.cos(a + s * .6) * 9, y + 4 + Math.abs(s), z + Math.sin(a + s * .6) * 9}, 1.4, .5, 0, HORN);
	}

	// ================================================================ 제단
	private void altar() {
		int cz = ALTAR;
		for (int x = -15; x <= 15; x++) for (int z = -15; z <= 15; z++) { double q = r(x, z), deg = Math.toDegrees(Math.atan2(z, x)); if (q > 15) continue; int k = h(x, 7, z);
			String s = q > 14 ? "polished_blackstone" : q > 12.6 ? (Math.abs(Math.IEEEremainder(deg, 30)) * q < 70 ? "crying_obsidian" : "chiseled_polished_blackstone") : q > 6 && q < 7.4 ? "red_nether_bricks" : Math.abs(Math.IEEEremainder(deg - 90, 72)) * Math.PI / 180 * q < 1.2 && q > 2 ? "red_glazed_terracotta" : pick(k, "deepslate_tiles", "polished_blackstone_bricks", "cracked_deepslate_tiles");
			if (s.equals("red_glazed_terracotta")) s = q < 6 ? "magma_block" : "red_nether_bricks"; if (s.equals("magma_block")) s = "shroomlight";
			lift(x, z + cz, 0, "blackstone"); set(x, 0, z + cz, s); for (int y = 1; y < 6; y++) if (r(x, z) < 13) set(x, y, z + cz, "air"); }
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (r(x, z) < 2.5) set(x, 1, z + cz, r(x, z) < 1.5 ? "chiseled_polished_blackstone" : "polished_blackstone_brick_slab");
		set(0, 2, cz, "dragon_egg"); set(0, 1, cz, "crying_obsidian");
		for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) { int x = s * 10, z = cz + t * 10; limb(new double[]{x, 1, z}, new double[]{x - s * 3, 9, z - t * 3}, 1.3, .5, 0, "polished_blackstone", "blackstone"); set(x - s * 3, 8, z - t * 3, "iron_chain"); set(x - s * 3, 7, z - t * 3, "lantern[hanging=true]"); }   // 제단을 움켜쥔 발톱
	}

	// ================================================================ 야영지
	private void camp() {
		int cz = CAMP;
		for (int x = -CAMP_R; x <= CAMP_R; x++) for (int z = -CAMP_R; z <= CAMP_R; z++) { double q = r(x, z); if (q > CAMP_R - .5 || g(x, z + cz) < -90) continue; int k = h(x, 4, z); double n = noise(x, z, 5, 30);
			set(x, g(x, z + cz), z + cz, q < 8 ? pick(k, "polished_blackstone_bricks", "deepslate_tiles", "cracked_polished_blackstone_bricks") : n > .5 ? pick(k, "coarse_dirt", "packed_mud", "coarse_dirt") : pick(k, "tuff", "coarse_dirt", "gray_terracotta")); }
		for (int i = 0; i < 104; i++) { double a = i * Math.PI / 52; int x = ri(Math.cos(a) * CAMP_R), z = cz + ri(Math.sin(a) * CAMP_R); if (Math.abs(x) < 6 && z < cz || g(x, z) < -90) continue; int y = g(x, z), tall = 3 + h(i, 1, 2) % 3; col(x, y + 1, y + tall, z, i % 8 == 0 ? "bone_block" : pick(i, "dark_oak_log", "stripped_dark_oak_log", "spruce_log")); if (i % 8 == 0) set(x, y + tall + 1, z, "shroomlight"); else if (tall > 4) set(x, y + tall + 1, z, "dark_oak_fence"); }   // 울타리
		for (int s = -1; s <= 1; s += 2) { limb(new double[]{s * 6, 0, cz - 22}, new double[]{s * 1.4, 11, cz - 22}, 1.7, .7, 0, BONE); int y = 6; col(s * 5, y, y + 3, cz - 23, "red_wool"); }   // 엄니 문
		set(0, 8, cz - 22, "iron_chain"); set(0, 7, cz - 22, "lantern[hanging=true]");
		int[][] fire = {{0, 0}}; for (int[] f : fire) { for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (r(a, b) < 2.6) set(a, 0, cz + b, r(a, b) < 1.5 ? "netherrack" : "polished_blackstone"); set(0, 1, cz, "campfire"); for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3 + .5; set(ri(Math.cos(a) * 5), 1, cz + ri(Math.sin(a) * 5), "stripped_dark_oak_log[axis=" + (i % 3 == 0 ? "x" : "z") + "]"); } }
		stall(-1, "red_wool", "black_wool", "cartography_table", "barrel"); stall(1, "gray_wool", "red_wool", "smithing_table", "anvil");
		tent(-12, cz + 11, "red_wool", "black_wool", "red_bed"); tent(12, cz + 11, "gray_wool", "black_wool", "gray_bed"); tent(-15, cz - 13, "brown_wool", "red_wool", "brown_bed"); tent(15, cz - 13, "red_wool", "gray_wool", "red_bed");
		gate((x, y, z, s) -> set(x, y, z, s), 0, 0, GATE, false);
		for (int i = 0; i < 4; i++) { int x = i % 2 == 0 ? -19 : 19, z = cz + (i < 2 ? 2 : -4); set(x, 1, z, pick(i, "barrel", "hay_block", "bone_block", "barrel")); set(x, 2, z, pick(i, "bone_block", "barrel", "skeleton_skull", "lantern")); }
	}
	private void stall(int s, String c1, String c2, String... tools) {
		int cx = s * 14, cz = CAMP - 3;
		for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { set(cx + x, 0, cz + z, "dark_oak_planks"); for (int y = 1; y < 6; y++) set(cx + x, y, cz + z, "air"); int up = 5 + (Math.abs(z) < 2 ? 1 : 0); set(cx + x, up, cz + z, Math.floorMod(x, 2) == 0 ? c1 : c2); }
		for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) col(cx + x, 1, 4, cz + z, "stripped_dark_oak_log");
		for (int z = -2; z <= 2; z++) set(cx - s * 3, 1, cz + z, Math.abs(z) == 2 ? "bone_block" : "dark_oak_slab[type=top]"); set(cx - s * 3, 2, cz - 2, "lantern"); set(cx - s * 3, 2, cz + 2, "skeleton_skull");
		set(cx + s * 2, 1, cz - 2, tools[0]); set(cx + s * 2, 1, cz + 2, tools[1]); set(cx, 4, cz, "lantern[hanging=true]");
	}
	private void tent(int cx, int cz, String c1, String c2, String bed) {
		for (int z = -3; z <= 3; z++) for (int x = -4; x <= 4; x++) { int up = 5 - Math.abs(x), y = 0; if (up < 1) continue; set(cx + x, y + up, cz + z, Math.floorMod(z, 3) == 0 ? c2 : c1); if (Math.abs(z) == 3 && (cz > CAMP) == (z > 0)) for (int k = 1; k < up; k++) set(cx + x, k, cz + z, c1); }
		int in = cz > CAMP ? 1 : -1; set(cx - 1, 1, cz + in * 2, bed + "[facing=" + (in > 0 ? "south" : "north") + ",part=head]"); set(cx - 1, 1, cz + in, bed + "[facing=" + (in > 0 ? "south" : "north") + ",part=foot]"); set(cx + 1, 1, cz + in * 2, "barrel"); set(cx + 1, 2, cz + in * 2, "lantern"); col(cx, 1, 4, cz - in * 3, "dark_oak_fence");
	}
	/** 용의 문: 뼈와 흑암의 고리, 바깥으로 뻗은 발톱 */
	static void gate(ChronosDesign.Put3 out, int cx, int cy, int cz, boolean alongX) {
		for (int a = -8; a <= 8; a++) for (int y = 0; y <= 14; y++) for (int d = -1; d <= 1; d++) {
			double q = r(a, y - 6), deg = Math.toDegrees(Math.atan2(y - 6, a)); String s = null; double c = Math.abs(Math.IEEEremainder(deg - 30, 60)) * Math.PI / 180 * q;
			if (y == 0) s = Math.abs(a) <= 5 ? d == 0 && Math.abs(a) < 4 ? "crying_obsidian" : "polished_blackstone" : null;
			else if (q <= 6.2 && q > 4.8) s = d == 0 ? c < 1 ? "shroomlight" : "red_nether_bricks" : q > 5.2 && c >= 1.4 ? "bone_block" : null;
			else if (d == 0 && q > 6.2 && q < 9 && c < 1.3 - (q - 6.2) * .42 && y > 2) s = "bone_block";
			if (s != null) out.set(alongX ? cx + d : cx + a, cy + y, alongX ? cz + a : cz + d, s);
		}
	}

	// ================================================================ 묘지 · 거대한 검 · 들판
	private final List<int[]> used = new ArrayList<>();
	private boolean clear(int x, int z, double need) {
		if (g(x, z) < -90 || r(x, z) > R - 12 || r(x, z - CAMP) < CAMP_R + need || Math.abs(x) < 9 + need * .5 && z > 30 || Math.abs(x) < 24 + need * .4 && z > -58 && z <= 34 || r(x - VX, z - VZ) < 24 || lava(x, z)) return false;
		for (int[] u : used) if (r(u[0] - x, u[1] - z) < Math.max(need, u[2])) return false;
		return true;
	}
	private int flat(int x, int z, int half) { int lo = 99, hi = -99; for (int a = -half; a <= half; a += half) for (int b = -half; b <= half; b += half) { int q = g(x + a, z + b); lo = Math.min(lo, q); hi = Math.max(hi, q); } return lo < -90 ? 99 : hi - lo; }
	private interface Piece { void at(int x, int y, int z, int i); }
	private void strew(int salt, int n, double need, int half, int rough, Piece p) {
		java.util.Random rn = new java.util.Random(salt); int got = 0;
		for (int t = 0; t < n * 60 && got < n; t++) { double a = rn.nextDouble() * Math.PI * 2, q = Math.sqrt(rn.nextDouble()) * (R - 12); int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q); if (!clear(x, z, need) || flat(x, z, half) > rough) continue; used.add(new int[]{x, z, (int) need}); p.at(x, g(x, z), z, got++); }
	}
	private void graves() {
		strew(41, 9, 17, 5, 4, (x, y, z, i) -> {   // 작은 용의 무덤: 돌무더기, 비석, 드러난 뼈
			double a = h(i, 3, 3) % 628 / 100.0, c = Math.cos(a), s = Math.sin(a);
			for (double t = -6; t <= 6; t += .5) ball(x + c * t, y + .4, z + s * t, 2.6 - Math.abs(t) * .22, 1.6, "tuff", "blackstone", "cobbled_deepslate", "soul_soil");
			for (double t = -5; t <= 4; t += 2) for (int k = -1; k <= 1; k += 2) limb(new double[]{x + c * t, y + 3.4, z + s * t}, new double[]{x + c * t - s * k * 3.4, y + .6, z + s * t + c * k * 3.4}, .8, .6, 1.6, BONE);
			limb(new double[]{x - c * 6, y + 2.6, z - s * 6}, new double[]{x + c * 6, y + 3.2, z + s * 6}, 1, .8, 1, BONE);
			ball(x + c * 8.6, y + 1.8, z + s * 8.6, 2, 1.5, BONE); limb(new double[]{x + c * 8.6, y + 1.2, z + s * 8.6}, new double[]{x + c * 11.4, y + .9, z + s * 11.4}, 1.2, .7, 0, BONE);
			int gx = ri(x - c * 9), gz = ri(z - s * 9), gy = g(gx, gz); if (gy > -90) { for (int w = -1; w <= 1; w++) for (int k = 0; k < 5 - Math.abs(w); k++) set(ri(gx - s * w), gy + k, ri(gz + c * w), k == 3 && w == 0 ? "shroomlight" : pick(h(w, k, i), "polished_blackstone_bricks", "cracked_polished_blackstone_bricks", "chiseled_polished_blackstone")); }
			ore(ri(x - s * 4), g(ri(x - s * 4), ri(z + c * 4)) + 1, ri(z + c * 4));
		});
	}
	private void swords() {
		strew(57, 11, 15, 3, 6, (x, y, z, i) -> {
			double lean = .12 + h(i, 5, 5) % 30 / 100.0, a = h(i, 6, 6) % 628 / 100.0, tall = 15 + h(i, 7, 7) % 9, ux = Math.cos(a) * lean, uz = Math.sin(a) * lean, sx = -Math.sin(a), sz = Math.cos(a);
			for (double t = -2; t <= tall; t += .4) { double X = x + ux * t, Z = z + uz * t; for (double w = -1.5; w <= 1.5; w += .5) set(ri(X + sx * w), ri(y + t), ri(Z + sz * w), Math.abs(w) > 1 ? "light_gray_concrete" : t > tall - 6 && Math.abs(w) < .6 && i % 2 == 0 ? "red_nether_bricks" : pick(h(ri(X), ri(t), ri(Z)) >> 2, "iron_block", "polished_andesite", "iron_block", "waxed_weathered_cut_copper")); }
			double X = x + ux * tall, Z = z + uz * tall, Y = y + tall; for (double w = -4.5; w <= 4.5; w += .5) ball(X + sx * w, Y + Math.abs(w) * .22, Z + sz * w, .9, .9, "gold_block", "waxed_cut_copper"); for (double t = 1; t <= 6; t += .5) set(ri(X + ux * t), ri(Y + t), ri(Z + uz * t), t < 5 ? "stripped_dark_oak_log" : "gold_block"); ball(X + ux * 7, Y + 7, Z + uz * 7, 1.2, 1.2, "gold_block");
			for (int k = 0; k < 9; k++) { int bx = x + h(i, k, 1) % 7 - 3, bz = z + h(i, k, 2) % 7 - 3; if (g(bx, bz) > -90) soft(bx, g(bx, bz) + 1, bz, pick(k, "cobbled_deepslate", "blackstone", "tuff")); }
		});
	}
	private void wild() {
		strew(71, 26, 9, 2, 5, (x, y, z, i) -> { int n = 5 + h(i, 1, 9) % 5; for (int k = 0; k < n; k++) { int a = h(i, k, 11) % 7 - 3, b = h(i, k, 12) % 7 - 3, t = 9 - ri(r(a, b) * 1.6) + h(i, k, 13) % 4; if (g(x + a, z + b) > -90) col(x + a, g(x + a, z + b), g(x + a, z + b) + t, z + b, "basalt"); } });   // 주상절리
		strew(83, 34, 7, 1, 4, (x, y, z, i) -> {   // 타 버린 나무
			int t = 6 + h(i, 2, 9) % 6; col(x, y + 1, y + t, z, i % 3 == 0 ? "stripped_dark_oak_log" : "dark_oak_log"); for (int k = 0; k < 4; k++) { double a = k * 1.7 + i, l = 2.5 + h(i, k, 4) % 3; line(x, y + t - k, z, x + Math.cos(a) * l, y + t + 2 - k * .6, z + Math.sin(a) * l, .5, "dark_oak_wood"); } if (i % 4 == 0) set(x, y + t + 1, z, "shroomlight"); });
		strew(97, 16, 7, 1, 5, (x, y, z, i) -> { for (double t = 0; t < 7 + i % 4; t += .5) ball(x + t * .25, y + t, z + t * .15 * (i % 3 - 1), Math.max(.6, 1.9 - t * .2), .8, i % 2 == 0 ? "red_stained_glass" : "orange_stained_glass", "red_stained_glass"); set(x, y + 1, z, "shroomlight"); });   // 용의 피가 굳은 결정
		strew(103, 60, 4, 1, 4, (x, y, z, i) -> { switch (i % 4) { case 0 -> { set(x, y + 1, z, "bone_block[axis=x]"); set(x + 1, g(x + 1, z) + 1, z, "bone_block[axis=x]"); } case 1 -> ball(x, y + .6, z, 1.6, 1.3, "cobbled_deepslate", "blackstone"); case 2 -> set(x, y + 1, z, "skeleton_skull"); default -> { set(x, y, z, "soul_soil"); set(x, y + 1, z, "crimson_roots"); } } });
	}
	@Override void ore(int x, int y, int z) { if (g(x, z) < -90) return; set(x, y, z, "ew:dragon_ore"); ores.add(new int[]{x, y, z}); }
	private void veins() {
		strew(131, 34, 6, 1, 6, (x, y, z, i) -> { ball(x, y + .8, z, 2, 1.7, "blackstone", "smooth_basalt", "cobbled_deepslate"); for (int k = 0; k < 3; k++) { double a = k * 2.1 + i; ore(x + ri(Math.cos(a) * 1.6), y + 1 + k % 2, z + ri(Math.sin(a) * 1.6)); } });
		for (int i = 0; i < 22; i++) { double a = i * 2.4, q = 17 + i % 5 * 4.6; int x = VX + ri(Math.cos(a) * q), z = VZ + ri(Math.sin(a) * q); if (g(x, z) > -90 && !lava(x, z)) ore(x, g(x, z), z); }   // 화산 비탈
	}
	/** 섬 아래로 매달린 뼈와 용암 줄기 */
	private void under() {
		for (int i = 0; i < 40; i++) { double a = i * 2.39996, q = 14 + i * 2.4; int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q); if (g(x, z) < -90) continue; int y = BOT; while (y < 0 && empty(x, y, z)) y++; if (y >= 0) continue; int n = 5 + i % 9; for (int k = 0; k < n; k++) ball(x, y - k, z, Math.max(.5, 1.7 * (1 - k / (double) n)), .6, i % 3 == 0 ? new String[]{"magma_block", "blackstone"} : i % 3 == 1 ? BONE : new String[]{"blackstone", "basalt"}); }
	}
}
