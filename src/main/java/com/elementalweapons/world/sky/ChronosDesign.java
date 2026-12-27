package com.elementalweapons.world.sky;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.level.block.state.BlockState;

/**
 * 하늘 끝의 시계 도시 '크로노스' 설계도 (좌표는 도시 중심 기준, y 0 = 광장 바닥).
 * 커다란 톱니바퀴 위에 얹힌 섬: 가운데 시계탑 → 광장 → 관공서 넷 → 고리 수로 → 집들 → 열두 시각의 탑이 선 성벽 → 멈춘 시간의 들판.
 * 땅 밑에는 태엽 기관실.
 */
public final class ChronosDesign extends TownKit {
	static final int HALF = 232, BOT = -96, TOP = 180;
	static final double R = 196, WALL = 114.5, PLAZA = 34;
	/** 탑 시계판: 가운데 높이, 중심에서 거리, 반지름 */
	static final int DIAL_Y = 92, DIAL_D = 13, DIAL_R = 9;
	public static final int CAVE_Y = -58, CAVE_R = 58, BELFRY = 108;

	private final Map<Integer, short[]> secs = new HashMap<>();
	private final List<BlockState> palette = new ArrayList<>();
	private final Map<BlockState, Short> ids = new HashMap<>();
	private final int[] height = new int[(2 * HALF) * (2 * HALF)];
	/** 광맥 자리 (다시 자람) */
	final List<int[]> ores = new ArrayList<>();

	public ChronosDesign() { super(null); palette.add(null); }

	private static boolean ok(int x, int y, int z) { return x >= -HALF && x < HALF && z >= -HALF && z < HALF && y >= BOT && y < TOP; }
	private static int key(int x, int y, int z) { return (x + HALF >> 4) << 12 | (z + HALF >> 4) << 6 | (y - BOT >> 4); }
	private static int in(int x, int y, int z) { return (x + HALF & 15) << 8 | (z + HALF & 15) << 4 | (y - BOT & 15); }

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
	private boolean empty(int x, int y, int z) { BlockState s = get(x, y, z); return s == null || s.isAir(); }
	private void soft(int x, int y, int z, String s) { if (empty(x, y, z)) set(x, y, z, s); }
	@Override int g(int x, int z) { return x >= -HALF && x < HALF && z >= -HALF && z < HALF ? height[(x + HALF) * 2 * HALF + z + HALF] : -999; }

	@Override void design(List<int[]> keep, List<int[]> gone) { build(); }

	public void build() {
		terrain();
		mountGear(-13, R + 12, R - 26, 36, 6, 9);
		mountGear(-42, 150, 96, 28, 4, 8);
		streets();
		tower();
		civic();
		houses();
		wall();
		market();
		gate();
		fields();
		cavern();
		debris();
		joinAll();
	}

	// ================================================================ 땅
	private static double rim(int x, int z) {
		double a = Math.atan2(z, x);
		return R + 11 * (SkyLayout.vnoise(Math.cos(a) * 5 + 20, Math.sin(a) * 5 + 20, 71) * 2 - 1);
	}
	private static double depth(double q) { return 9 + 74 * (1 - Math.pow(Math.min(1, q / R), 1.6)); }

	private void terrain() {
		for (int x = -HALF; x < HALF; x++) for (int z = -HALF; z < HALF; z++) {
			int c = (x + HALF) * 2 * HALF + z + HALF; double q = r(x + .5, z + .5), e = rim(x, z) - q;
			height[c] = -999;
			if (e <= 0) continue;
			double out = Math.min(1, Math.max(0, (q - 121) / 14));
			int top = ri(out * (9 * SkyLayout.fbm(x / 38.0 + 9, z / 38.0 + 9, 61) - 3 + 9 * Math.max(0, SkyLayout.fbm(x / 26.0, z / 26.0, 66) - .58) * 2.6) - (e < 8 ? (8 - e) * .7 : 0));
			if (Math.abs(x) <= 4 && q > 120 || Math.abs(z) <= 4 && q > 120) top = ri(top * .35);   // 큰길 연장
			height[c] = top;
			int bot = -ri(depth(q) + 9 * SkyLayout.vnoise(x / 11.0, z / 11.0, 77) + (h(x, 3, z) % 9 == 0 ? 2 : 0));
			bot = Math.max(BOT + 1, Math.min(bot, top - 5));
			for (int y = bot; y <= top; y++) {
				String s;
				if (y == top) s = field(x, z, q);
				else if (y > top - 4) s = "ew:elemental_dirt";
				else { int k = h(x >> 1, y >> 1, z >> 1) % 13; s = y < -30 ? k < 2 ? "tuff" : "deepslate" : k < 3 ? "tuff" : k < 5 ? "calcite" : k == 5 ? "deepslate" : "stone"; }
				set(x, y, z, s);
			}
		}
	}
	private String field(int x, int z, double q) {
		if (q < 118) return "moss_block";
		double n = SkyLayout.vnoise(x / 13.0, z / 13.0, 91);
		int k = h(x, 5, z);
		return n > .74 ? pick(k, "calcite", "calcite", "diorite", "pale_moss_block") : n < .18 ? pick(k, "coarse_dirt", "podzol", "pale_moss_block") : pick(k, "pale_moss_block", "pale_moss_block", "pale_moss_block", "moss_block");
	}

	// ================================================================ 톱니바퀴
	private static final String[] BRASS = {"waxed_cut_copper", "waxed_cut_copper", "waxed_copper_block", "waxed_exposed_cut_copper"};
	/** 섬을 받치는 눕힌 톱니바퀴 */
	private void mountGear(int y, double out, double in, int teeth, int tooth, int thick) {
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
	/** 세운(axis x/z) 또는 눕힌(axis y) 톱니바퀴 */
	private void gear(int cx, int cy, int cz, char axis, double rad, int thick, String rim, String body, String hub, boolean spokes) {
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

	// ================================================================ 길 · 수로
	private static boolean avenue(int x, int z) { return Math.abs(x) <= 4 || Math.abs(z) <= 4; }
	private void streets() {
		for (int x = -119; x <= 119; x++) for (int z = -119; z <= 119; z++) {
			double q = r(x + .5, z + .5), deg = Math.toDegrees(Math.atan2(z + .5, x + .5));
			String s = null; int k = h(x, 9, z);
			if (q <= PLAZA) {   // 광장 = 시계판
				double hour = Math.abs(Math.IEEEremainder(deg, 30)) * Math.PI / 180 * q, five = Math.abs(Math.IEEEremainder(deg, 6)) * Math.PI / 180 * q;
				boolean quarter = Math.abs(Math.IEEEremainder(deg, 90)) < 14;
				if (q > PLAZA - 1.2 || Math.abs(q - 18) < .6) s = "gold_block";
				else if (q > 24 && q < 31 && hour < (quarter ? 1.6 : 1)) s = quarter ? "waxed_oxidized_cut_copper" : "polished_blackstone";
				else if (q > 31 && q < 33 && five < .55) s = "polished_blackstone";
				else if (q > 31) s = "smooth_quartz";
				else s = (int) (q / 3) % 2 == 0 ? pick(k, "quartz_bricks", "smooth_quartz") : pick(k, "polished_diorite", "calcite", "polished_diorite");
			} else if (q < 116 && avenue(x, z)) {
				int m = Math.min(Math.abs(x), Math.abs(z));
				s = m == 4 ? "waxed_cut_copper" : m == 0 ? (Math.floorMod(x + z, 6) == 0 ? "gold_block" : "polished_deepslate") : pick(k, "deepslate_tiles", "polished_deepslate", "deepslate_bricks");
			} else if (q >= 59 && q <= 64 || q >= 90 && q <= 95) s = q < 60 || q > 63.2 && q < 65 || q < 91 || q > 94 ? "waxed_exposed_cut_copper" : pick(k, "deepslate_tiles", "polished_deepslate", "cobbled_deepslate");
			else if (q >= 67 && q <= 73) {   // 고리 수로 '시간의 강'
				boolean side = q < 68 || q > 72;
				set(x, -2, z, k % 7 == 0 ? "sea_lantern" : "prismarine_bricks"); set(x, -1, z, side ? "quartz_bricks" : "water"); set(x, 0, z, side ? "quartz_bricks" : "water");
				if (side && k % 3 != 0) set(x, 1, z, "smooth_quartz_slab");
				continue;
			} else if (q > 110 && q < 119) s = "polished_deepslate";
			else if (q < 118 && k % 5 == 0) { set(x, 1, z, pick(k / 5, "short_grass", "short_grass", "azure_bluet", "oxeye_daisy", "cornflower", "white_tulip")); continue; }
			if (s != null) set(x, 0, z, s);
		}
		// 수로를 건너는 다리 난간
		for (int s = -1; s <= 1; s += 2) for (int w = -5; w <= 5; w += 10) for (int q = 66; q <= 74; q++) { set(s * q, 1, w, "polished_deepslate_wall"); set(w, 1, s * q, "polished_deepslate_wall"); if (q % 4 == 2) { set(s * q, 2, w, "lantern"); set(w, 2, s * q, "lantern"); } }
		for (int s = -1; s <= 1; s += 2) for (int q = 66; q <= 74; q++) for (int w = -4; w <= 4; w++) { set(s * q, 0, w, "deepslate_tiles"); set(w, 0, s * q, "deepslate_tiles"); set(s * q, 1, w, "air"); set(w, 1, s * q, "air"); }
		// 비스듬한 작은 다리 넷
		for (int i = 0; i < 4; i++) { double a = Math.PI / 4 + i * Math.PI / 2; for (double q = 65; q <= 75; q += .4) for (double w = -2; w <= 2; w += .5) { int x = ri(Math.cos(a) * q - Math.sin(a) * w), z = ri(Math.sin(a) * q + Math.cos(a) * w); set(x, 1, z, Math.abs(w) == 2 ? "waxed_cut_copper" : "spruce_planks"); set(x, 2, z, "air"); } 
			for (double q = 57; q < 90; q += .4) for (double w = -1.5; w <= 1.5; w += .5) { int x = ri(Math.cos(a) * q - Math.sin(a) * w), z = ri(Math.sin(a) * q + Math.cos(a) * w); if (q < 66 || q > 74) { set(x, 0, z, "polished_deepslate"); if (q > 75) set(x, 1, z, "air"); } } }
		// 가로등: 작은 시계 기둥
		for (int s = -1; s <= 1; s += 2) for (int w = -5; w <= 5; w += 10) for (int q = 40; q <= 104; q += 9) if (q < 57 || q > 76) { lamp(s * q, w); lamp(w, s * q); }
		for (int i = 0; i < 24; i++) { double a = (i + .5) * Math.PI / 12; lamp(ri(Math.cos(a) * 57.5), ri(Math.sin(a) * 57.5)); }
		for (int i = 0; i < 12; i++) { double a = (i + .5) * Math.PI / 6; int x = ri(Math.cos(a) * 31.8), z = ri(Math.sin(a) * 31.8); set(x, 1, z, "waxed_chiseled_copper"); col(x, 2, 4, z, "polished_blackstone_wall"); set(x, 5, z, "waxed_cut_copper"); set(x, 6, z, "ochre_froglight"); set(x, 7, z, "waxed_cut_copper_slab"); }
	}
	private void lamp(int x, int z) {
		set(x, 0, z, "polished_deepslate"); set(x, 1, z, "polished_deepslate"); col(x, 2, 4, z, "polished_deepslate_wall"); set(x, 5, z, "waxed_copper_block"); set(x, 6, z, "sea_lantern"); set(x, 7, z, "deepslate_tile_slab");
	}

	// ================================================================ 대시계탑
	private void box(int w, int y0, int y1, String... s) { for (int x = -w; x <= w; x++) for (int z = -w; z <= w; z++) for (int y = y0; y <= y1; y++) if (Math.max(Math.abs(x), Math.abs(z)) == w) set(x, y, z, pick(h(x, y, z) >> 3, s)); }
	private void slab(int w, int y, String... s) { for (int x = -w; x <= w; x++) for (int z = -w; z <= w; z++) set(x, y, z, pick(h(x, y, z) >> 3, s)); }
	private void hollow(int w, int y0, int y1) { for (int x = -w; x <= w; x++) for (int z = -w; z <= w; z++) for (int y = y0; y <= y1; y++) set(x, y, z, "air"); }
	/** 네 면에 같은 것을 새김: a = 옆으로, w = 중심에서 거리 */
	private void four(int a, int y, int w, String s) { set(a, y, w, s); set(-a, y, -w, s); set(w, y, -a, s); set(-w, y, a, s); }

	private void tower() {
		String[] iv = {"quartz_bricks", "smooth_quartz", "quartz_bricks", "calcite"};
		// 밑단 (0..26)
		hollow(13, 1, 26); box(13, 1, 26, iv); box(12, 1, 26, "smooth_quartz");
		for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) { double q = r(x, z); set(x, 0, z, q < 2 ? "gold_block" : q < 5 ? "polished_blackstone" : Math.abs(q - 6) < .7 ? "gold_block" : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2)) % 2 == 0 ? "polished_deepslate" : "smooth_quartz"); }
		for (int c = -1; c <= 1; c += 2) for (int d = -1; d <= 1; d += 2) for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) {   // 모서리 버팀벽
			int hh = 34 - Math.max(x, z) * 5; int wx = c * (11 + x), wz = d * (11 + z);
			for (int y = 0; y <= hh; y++) set(wx, y, wz, y % 9 == 8 ? "waxed_cut_copper" : pick(h(wx, y, wz) >> 3, iv));
			set(wx, hh + 1, wz, "waxed_oxidized_cut_copper_slab");
		}
		for (int a = -5; a <= 5; a++) for (int y = 1; y <= 13; y++) {   // 아치 문 넷
			double q = y <= 7 ? Math.abs(a) : r(a, y - 7);
			if (q <= 3.5) for (int w = 12; w <= 14; w++) four(a, y, w, "air");
			else if (q <= 5.2) { four(a, y, 14, q > 4.4 ? "waxed_cut_copper" : "gold_block"); }
		}
		for (int a = -9; a <= 9; a++) { four(a, 0, 13, "waxed_cut_copper"); four(a, 0, 14, "waxed_cut_copper"); four(a, 17, 14, "waxed_cut_copper"); four(a, 24, 14, "gold_block"); if (Math.abs(a) % 4 == 3) for (int y = 18; y <= 23; y++) four(a, y, 14, "quartz_pillar"); }
		for (int a = -9; a <= 9; a++) for (int y = 19; y <= 22; y++) if (Math.abs(a) % 4 < 3 && Math.abs(a) % 4 != 1 || a == 1 || a == -1) four(a, y, 13, "cyan_stained_glass");
		slab(12, 26, "polished_deepslate"); box(14, 26, 26, "waxed_oxidized_cut_copper"); box(14, 27, 27, "polished_deepslate_wall");
		// 몸통 (27..76): 속이 비고 톱니바퀴가 보임
		hollow(9, 27, 78); box(9, 27, 78, iv);
		for (int y = 27; y <= 78; y++) {
			for (int c = -1; c <= 1; c += 2) { four(9 * c, y, 10, "polished_deepslate"); four(8 * c, y, 10, y % 8 == 0 ? "gold_block" : "waxed_cut_copper"); }
			for (int a = -6; a <= 6; a++) { boolean mull = a == 0 || Math.abs(a) == 6; if (y % 16 > 1 && y % 16 < 14) four(a, y, 9, mull ? "waxed_oxidized_copper" : "light_blue_stained_glass"); else if (y % 16 == 0) { four(a, y, 10, "gold_block"); four(a, y, 9, "sea_lantern"); } }
		}
		for (int y = 32; y <= 74; y += 14) { gear(0, y, 0, 'y', 6, 1, "gold_block", "waxed_cut_copper", "sea_lantern", true); gear(0, y + 5, 0, y % 28 == 4 ? 'x' : 'z', 5, 1, "waxed_exposed_copper", "waxed_copper_block", "gold_block", true); }
		col(0, 27, 78, 0, "waxed_lightning_rod");
		// 머리 (79..105): 시계판 넷
		for (int s = 0; s < 4; s++) box(9 + s, 76 + s, 76 + s, "waxed_cut_copper");
		hollow(11, 80, 105); box(12, 80, 105, iv); slab(12, 79, "polished_deepslate"); slab(12, 106, "polished_deepslate");
		for (int y = 80; y <= 105; y++) for (int c = -1; c <= 1; c += 2) { four(12 * c, y, 13, "waxed_oxidized_cut_copper"); four(11 * c, y, 13, "gold_block"); }
		for (int a = -11; a <= 11; a++) for (int b = -11; b <= 11; b++) {
			double q = r(a, b); int y = DIAL_Y + b;
			if (q <= DIAL_R + .5) { double t = Math.abs(Math.IEEEremainder(Math.toDegrees(Math.atan2(b, a)), 30)) * Math.PI / 180 * q; boolean tick = q > 6.6 && t < .62;
				four(a, y, 12, tick ? "polished_blackstone" : q < 6.4 && Math.floorMod(a * 3 + b * 5, 7) == 0 ? "sea_lantern" : "smooth_quartz"); }
			else if (q <= DIAL_R + 2.1) four(a, y, 13, q > DIAL_R + 1.4 ? "waxed_cut_copper" : "gold_block");
		}
		for (int s = 0; s < 3; s++) box(13 + s, 105 + s, 105 + s, s == 2 ? "gold_block" : "waxed_cut_copper");
		// 종루 (107..122)
		slab(14, BELFRY - 1, "polished_deepslate"); box(15, BELFRY, BELFRY, "polished_deepslate_wall");
		hollow(12, BELFRY, 122);
		for (int c = -1; c <= 1; c += 2) for (int d = -1; d <= 1; d += 2) for (int x = 8; x <= 11; x++) for (int z = 8; z <= 11; z++) for (int y = BELFRY; y <= 122; y++) set(c * x, y, d * z, y % 5 == 0 ? "waxed_cut_copper" : "quartz_bricks");
		for (int a = -8; a <= 8; a++) for (int y = 116; y <= 122; y++) if (r(a, y - 114) > 7.4) for (int w = 9; w <= 11; w++) four(a, y, w, w == 11 ? "smooth_quartz" : "calcite");
		for (int y = 113; y <= 119; y++) { double rr = 1.5 + (119 - y) * .45; for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { double q = r(x, z); if (q <= rr && q > rr - 1.3) set(x, y, z, y == 113 ? "raw_gold_block" : "gold_block"); } }   // 큰 종
		col(0, 119, 123, 0, "gold_block"); col(0, 111, 116, 0, "iron_chain"); set(0, 110, 0, "gold_block");
		// 첨탑 (123..165)
		for (int s = 0; s < 3; s++) box(12 + s, 123 + s, 123 + s, s == 1 ? "gold_block" : "waxed_cut_copper"); slab(12, 123, "polished_deepslate");
		for (int y = 124; y <= 164; y++) { double w = 13.5 * Math.pow(1 - (y - 124) / 42.0, 1.15); int q = (int) Math.ceil(w); for (int x = -q; x <= q; x++) for (int z = -q; z <= q; z++) { int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z)); if (m > w) continue; if (m > w - 1.6 || y > 158) set(x, y, z, m == n && w > 1 ? "gold_block" : (y - 124) % 10 == 9 ? "waxed_cut_copper" : pick(h(x, y, z) >> 3, "waxed_oxidized_cut_copper", "waxed_oxidized_cut_copper", "waxed_weathered_cut_copper")); } }
		for (int c = -1; c <= 1; c += 2) for (int d = -1; d <= 1; d += 2) { col(c * 13, 124, 131, d * 13, "quartz_pillar"); cone(c * 13, 132, d * 13, 2, 7, "waxed_oxidized_cut_copper"); set(c * 13, 139, d * 13, "end_rod"); }
		gear(0, 170, 0, 'z', 4, 1, "gold_block", "gold_block", "sea_lantern", true); col(0, 164, 176, 0, "gold_block"); set(0, 170, 0, "sea_lantern"); set(0, 177, 0, "end_rod");
		// 1층 홀: 시련의 제단 + 톱니 승강기 두 곳
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(x) + Math.abs(z) <= 3) set(x, 1, z, Math.abs(x) + Math.abs(z) == 3 ? "polished_blackstone_slab" : "polished_blackstone");
		set(0, 2, 0, "lodestone"); for (int c = -1; c <= 1; c += 2) for (int d = -1; d <= 1; d += 2) { set(c * 2, 1, d * 2, "polished_blackstone_wall"); set(c * 2, 2, d * 2, "soul_lantern"); }
		pad(-8, 0, -8, "sea_lantern"); pad(8, 0, -8, "ochre_froglight"); pad(-8, BELFRY - 1, -6, "sea_lantern");
		for (int c = -1; c <= 1; c += 2) for (int d = -1; d <= 1; d += 2) { col(c * 6, 1, 24, d * 11, "waxed_oxidized_copper"); col(c * 11, 1, 24, d * 6, "waxed_oxidized_copper"); }
		gear(0, 22, 0, 'y', 8, 1, "gold_block", "waxed_cut_copper", "ochre_froglight", true); col(0, 23, 25, 0, "iron_chain");
		for (int c = -1; c <= 1; c += 2) for (int d = -1; d <= 1; d += 2) { col(c * 5, 19, 21, d * 5, "iron_chain"); set(c * 5, 18, d * 5, "lantern[hanging=true]"); }
	}
	/** 톱니 승강기 발판 */
	private void pad(int x, int y, int z, String light) {
		for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) set(x + a, y, z + b, a == 0 && b == 0 ? light : a == 0 || b == 0 ? "gold_block" : "waxed_cut_copper");
	}

	// ================================================================ 관공서 넷
	private void civic() {
		// 북동: 천문대
		int x = 36, z = -36;
		tube(x, 1, 13, z, 10.5, "quartz_bricks", "smooth_quartz", "quartz_bricks"); disc(x, 0, z, 10.5, "polished_deepslate"); disc(x, 13, z, 10, "spruce_planks");
		for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6 + .26; int px = ri(x + Math.cos(a) * 10.6), pz = ri(z + Math.sin(a) * 10.6); col(px, 1, 13, pz, "waxed_cut_copper"); }
		for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6; int px = ri(x + Math.cos(a) * 10), pz = ri(z + Math.sin(a) * 10); for (int y = 4; y <= 9; y++) set(px, y, pz, "light_blue_stained_glass"); }
		hoop(x, 14, z, 9, 11.6, "gold_block"); dome(x, 14, z, 10, 10, "waxed_oxidized_cut_copper", "waxed_oxidized_copper");
		for (double t = -1; t <= 15; t += .4) ball(x - 3 - t * .62, 18 + t * .7, z + 3 + t * .62, 1.6, 1.6, t > 12 ? "gold_block" : t > 10 ? "waxed_copper_block" : "polished_deepslate");   // 큰 망원경
		ball(x - 3 - 15.4 * .62, 18 + 15.4 * .7, z + 3 + 15.4 * .62, 1.2, 1.2, "light_blue_stained_glass");
		door(x, z, 10); disc(x, 1, z, 3, "blue_carpet"); set(x, 1, z, "waxed_copper_block"); set(x, 2, z, "waxed_lightning_rod"); ball(x, 8, z, 2.2, 2.2, "sea_lantern", "light_blue_stained_glass"); for (int y = 11; y <= 12; y++) set(x, y, z, "iron_chain");
		for (int i = 0; i < 10; i++) { double a = i * .63 + .9; set(ri(x + Math.cos(a) * 8.6), 1, ri(z + Math.sin(a) * 8.6), i % 2 == 0 ? "bookshelf" : "cartography_table"); }
		// 북서: 시간의 온실
		x = -36; disc(x, 0, z, 11.5, "moss_block"); hoop(x, 0, z, 10, 11.5, "waxed_cut_copper"); hoop(x, 1, z, 10, 11.4, "quartz_bricks"); 
		for (int y = 2; y <= 17; y++) { double rr = y < 6 ? 11 : 11 * Math.sqrt(Math.max(0, 1 - (y - 6) * (y - 6) / 132.0)); for (int a = -12; a <= 12; a++) for (int b = -12; b <= 12; b++) { double q = r(a, b); if (q <= rr + .4 && q > rr - (y > 14 ? 3 : 1)) { boolean rib = Math.abs(Math.IEEEremainder(Math.toDegrees(Math.atan2(b, a)), 45)) < 6 || y % 5 == 1; set(x + a, y, z + b, rib ? "waxed_oxidized_copper" : "glass"); } } }
		set(x, 18, z, "gold_block"); set(x, 19, z, "end_rod");
		tree2(x, 0, z, 8, 4.4, "cherry_log", "cherry_leaves", "flowering_azalea_leaves", "cherry_leaves");
		for (int a = -9; a <= 9; a++) for (int b = -9; b <= 9; b++) { double q = r(a, b); if (q > 2 && q < 9.6 && h(a, 1, b) % 3 != 0) soft(x + a, 1, z + b, pick(h(a, 2, b), "allium", "blue_orchid", "lily_of_the_valley", "pink_tulip", "fern", "azalea")); }
		door(x, z, 11);
		// 남동: 톱니 공방
		z = 36; x = 36; F f = new F(x, 0, z, 2);
		for (int a = -11; a <= 11; a++) for (int d = -10; d <= 8; d++) f.b(a, 0, d, "polished_andesite");
		f.room(10, -9, 7, 1, 12, "waxed_cut_copper", "polished_andesite", "bricks", "bricks", "bricks", "granite"); f.gable(11, -10, 8, 13, 1, "waxed_cut_copper", "waxed_cut_copper", "bricks");
		for (int s = -1; s <= 1; s += 2) for (int d = -6; d <= 4; d += 5) for (int a = 0; a < 3; a++) for (int y = 4; y <= 8; y++) f.b(s * 10, y, d + a, "orange_stained_glass_pane");
		for (int a = -2; a <= 2; a++) for (int y = 1; y <= 5; y++) f.b(a, y, 7, Math.abs(a) == 2 || y == 5 ? "waxed_oxidized_copper" : "air");
		int[] gz = {f.wx(0, 9), f.wz(0, 9)}; gear(gz[0], 14, gz[1], 'z', 6, 1, "gold_block", "waxed_copper_block", "polished_blackstone", true); f.b(0, 14, 8, "waxed_copper_block");
		for (int s = -1; s <= 1; s += 2) { int px = f.wx(s * 7, -7), pz = f.wz(s * 7, -7); for (int y = 1; y <= 28; y++) hoop(px, y, pz, .9, 2.3, y % 7 == 0 ? "waxed_cut_copper" : "bricks"); disc(px, 27, pz, 1, "netherrack"); set(px, 28, pz, "campfire[signal_fire=true]"); }
		for (int i = -7; i <= 7; i += 2) { f.b(i, 1, -8, pick(i + 8, "blast_furnace[facing=front,lit=true]", "smithing_table", "anvil", "crafting_table")); f.b(i, 9, -1, "lantern[hanging=true]"); f.b(i, 10, -1, "iron_chain"); f.b(i, 11, -1, "iron_chain"); f.b(i, 12, -1, "iron_chain"); }
		gear(x, 1, z, 'y', 4, 1, "waxed_cut_copper", "waxed_exposed_copper", "gold_block", true);
		// 남서: 시간의 도서관
		x = -36; f = new F(x, 0, z, 2);
		for (int a = -11; a <= 11; a++) for (int d = -10; d <= 9; d++) f.b(a, 0, d, "polished_deepslate");
		f.room(10, -9, 6, 1, 14, "quartz_pillar", "dark_oak_planks", "smooth_quartz", "quartz_bricks", "smooth_quartz"); f.hip(11, -10, 7, 15, "deepslate_tile", "deepslate_tiles");
		for (int s = -1; s <= 1; s += 2) for (int d = -7; d <= 4; d += 4) for (int y = 3; y <= 11; y++) { f.b(s * 10, y, d, "blue_stained_glass"); f.b(s * 10, y, d + 1, "blue_stained_glass"); }
		for (int a = -9; a <= 9; a += 3) for (int y = 1; y <= 13; y++) f.b(a, y, 9, y == 1 || y == 13 ? "chiseled_quartz_block" : "quartz_pillar");
		for (int a = -11; a <= 11; a++) { f.b(a, 14, 8, "smooth_quartz"); f.b(a, 14, 9, "gold_block"); f.b(a, 14, 7, "smooth_quartz"); f.b(a, 15, 8, "smooth_quartz_slab"); }
		for (int a = -1; a <= 1; a++) for (int y = 1; y <= 5; y++) f.b(a, y, 6, "air");
		for (int d = -7; d <= 3; d += 2) for (int s = -1; s <= 1; s += 2) for (int a = 3; a <= 8; a++) for (int y = 1; y <= 4; y++) f.b(s * a, y, d, "bookshelf");
		for (int d = -6; d <= 3; d += 3) { f.b(0, 14, d, "iron_chain"); f.b(0, 13, d, "iron_chain"); f.b(0, 12, d, "lantern[hanging=true]"); } f.b(0, 1, -7, "enchanting_table"); for (int d = -8; d <= 5; d++) if (d != -7) f.b(0, 1, d, "blue_carpet");
	}
	/** 광장 쪽(중심 방향)으로 둥근 건물에 문을 냄 */
	private void door(int x, int z, double rad) {
		double q = r(x, z), ux = -x / q, uz = -z / q;
		for (double t = rad - 2; t <= rad + 2; t += .4) for (double w = -1.6; w <= 1.6; w += .4) for (int y = 1; y <= 4; y++) set(ri(x + ux * t - uz * w), y, ri(z + uz * t + ux * w), "air");
		for (double t = rad; t <= 26; t += .4) for (double w = -1.6; w <= 1.6; w += .4) { int a = ri(x + ux * t - uz * w), b = ri(z + uz * t + ux * w); if (r(a, b) > PLAZA) { set(a, 0, b, "polished_deepslate"); set(a, 1, b, "air"); } }
	}
	private void tree2(int x, int y, int z, int tall, double rad, String log, String... lv) {
		for (int i = 0; i < 5; i++) { double a = i * 1.26 + h(x, 1, z) % 7; puff(x + Math.cos(a) * rad * .5, y + tall - 1 + i % 2, z + Math.sin(a) * rad * .5, rad * .72, rad * .55, lv); }
		puff(x, y + tall + rad * .35, z, rad * .8, rad * .65, lv); col(x, y + 1, y + tall, z, log);
	}
	private void puff(double x, double y, double z, double rx, double ry, String... s) {
		for (int a = (int) Math.floor(x - rx); a <= Math.ceil(x + rx); a++) for (int b = (int) Math.floor(z - rx); b <= Math.ceil(z + rx); b++) for (int c = (int) Math.floor(y - ry); c <= Math.ceil(y + ry); c++) {
			double d = ((a - x) * (a - x) + (b - z) * (b - z)) / (rx * rx) + (c - y) * (c - y) / (ry * ry);
			if (d <= 1 - (h(a, c, b) % 5) * .08) soft(a, c, b, pick(h(a, c + 50, b) >> 4, s));
		}
	}

	// ================================================================ 집
	private static final String[][] WALLS = {{"calcite", "smooth_quartz", "calcite"}, {"white_terracotta", "white_terracotta", "calcite"}, {"quartz_bricks", "smooth_quartz"}, {"cut_sandstone", "smooth_sandstone"}, {"light_gray_terracotta", "white_terracotta"}, {"bricks", "bricks", "granite"}};
	private static final String[][] ROOFS = {{"deepslate_tile", "deepslate_tiles"}, {"waxed_oxidized_cut_copper", "waxed_oxidized_cut_copper"}, {"waxed_cut_copper", "waxed_cut_copper"}, {"dark_prismarine", "dark_prismarine"}, {"waxed_exposed_cut_copper", "waxed_exposed_cut_copper"}};
	private static final String[] POST = {"stripped_dark_oak_log", "polished_deepslate", "waxed_cut_copper", "stripped_spruce_log"}, BED = {"blue", "red", "cyan", "yellow", "white"};

	private void houses() {
		int n = 0;
		for (int i = 0; i < 28; i++) { double a = (i + .5) * Math.PI / 14; n += plot(ri(Math.cos(a) * 81.5), ri(Math.sin(a) * 81.5), 6, true, i) ? 1 : 0; }
		for (int i = 0; i < 44; i++) { double a = (i + .5) * Math.PI / 22; n += plot(ri(Math.cos(a) * 103), ri(Math.sin(a) * 103), 5, false, i + 40) ? 1 : 0; }
		com.elementalweapons.ElementalWeaponsMod.LOGGER.info("[CHRONOS] 집 {}채", n);
	}
	private final java.util.Set<Long> used = new java.util.HashSet<>();
	private boolean plot(int x, int z, int half, boolean out, int k) {
		if (Math.min(Math.abs(x), Math.abs(z)) < half + 6) return false;
		double diag = Math.abs(Math.abs(x) - Math.abs(z)) / 1.414; if (out && diag < half + 2) return false;   // 비스듬한 길
		for (int a = -half; a <= half; a++) for (int b = -half; b <= half; b++) { double q = r(x + a, z + b); if (q < 74.5 || q > 89 && q < 96 && Math.abs(a) < half && Math.abs(b) < half || q > 112 || used.contains((long) (x + a) << 32 | z + b & 0xffffffffL)) return tight(x, z, half, k, out); }
		for (int a = -half; a <= half; a++) for (int b = -half; b <= half; b++) used.add((long) (x + a) << 32 | z + b & 0xffffffffL);
		house(new F(x, 0, z, facing(x, z, out)), half, k);
		return true;
	}
	/** 넓은 자리가 안 나면 작은 집이라도 */
	private boolean tight(int x, int z, int half, int k, boolean out) {
		if (half <= 4) return false;
		int h2 = half - 1;
		for (int a = -h2; a <= h2; a++) for (int b = -h2; b <= h2; b++) { double q = r(x + a, z + b); if (q < 73.5 || q > 89.6 && q < 95.6 || q > 112.4 || used.contains((long) (x + a) << 32 | z + b & 0xffffffffL)) return h2 > 4 && tight(x, z, h2, k, out); }
		for (int a = -h2; a <= h2; a++) for (int b = -h2; b <= h2; b++) used.add((long) (x + a) << 32 | z + b & 0xffffffffL);
		house(new F(x, 0, z, facing(x, z, out)), h2, k);
		return true;
	}
	private static int facing(int x, int z, boolean out) {
		int f = Math.abs(x) > Math.abs(z) ? (x > 0 ? 1 : 3) : (z > 0 ? 2 : 0);   // 문은 중심 쪽
		return out ? (f + 2) % 4 : f;
	}
	private void house(F f, int half, int k) {
		int v = h(f.x, 17, f.z); String[] wall = WALLS[v % WALLS.length], roof = ROOFS[(v >> 4) % ROOFS.length]; String post = POST[(v >> 8) % POST.length], wood = v % 2 == 0 ? "dark_oak" : "spruce";
		int hw = half - 1, d0 = -half + 1, d1 = half - 2, floors = 1 + (v >> 6) % 3 % 2 + (half > 5 ? 1 : 0);
		for (int a = -half; a <= half; a++) for (int d = -half; d <= half; d++) { f.b(a, 1, d, "air"); f.b(a, 0, d, d > d1 && Math.abs(a) > 1 ? "moss_block" : "polished_deepslate"); }
		if (k % 7 == 3) { roundHouse(f, half, wall, roof, wood, v); return; }
		int top = floors * 5;
		f.room(hw, d0, d1, 1, top, post, wood + "_planks", wall);
		for (int s = 1; s < floors; s++) {
			for (int a = -hw; a <= hw; a++) for (int d = d0; d <= d1; d++) f.b(a, s * 5, d, Math.abs(a) == hw || d == d0 || d == d1 ? post.contains("log") ? post + (Math.abs(a) == hw ? "[axis=d]" : "[axis=w]") : post : wood + "_planks");
			f.b(-hw + 1, s * 5, d0 + 1, "air"); for (int y = 1; y <= s * 5; y++) f.b(-hw + 1, y, d0 + 1, "ladder[facing=front]");
		}
		// 창
		for (int s = 0; s < floors; s++) { int y = s * 5 + 2;
			for (int d = d0 + 2; d <= d1 - 2; d += 3) for (int sd = -1; sd <= 1; sd += 2) { f.b(sd * hw, y, d, "light_blue_stained_glass_pane"); f.b(sd * hw, y + 1, d, "light_blue_stained_glass_pane"); }
			for (int sd = -1; sd <= 1; sd += 2) if (hw >= 3) { int a = sd * Math.max(2, hw - 2); f.b(a, y, d1, "light_blue_stained_glass_pane"); f.b(a, y + 1, d1, "light_blue_stained_glass_pane"); f.b(a, y - 1, d1 + 1, wood + "_trapdoor[facing=front,half=top,open=false]"); if (s > 0) f.b(a, y, d1 + 1, pick(v + a, "potted_red_tulip", "potted_azure_bluet", "potted_fern")); }
		}
		f.door(0, 1, d1, wood); f.b(0, 3, d1 + 1, roof[0] + "_stairs[facing=back]"); f.b(-1, 3, d1 + 1, roof[0] + "_slab"); f.b(1, 3, d1 + 1, roof[0] + "_slab"); f.b(1, 2, d1 + 1, "wall_torch[facing=front]");
		for (int d = d1 + 1; d <= half; d++) f.b(0, 0, d, "polished_andesite");
		boolean hip = (v >> 10) % 3 == 0;
		if (hip) { f.hip(hw + 1, d0 - 1, d1 + 1, top + 1, roof[0], roof[1]); f.b(0, top + 1 + Math.min(hw + 1, (d1 - d0 + 2) / 2) + 1, (d0 + d1) / 2, "waxed_lightning_rod"); }
		else { int rise = (v >> 12) % 3 == 0 && hw < 5 ? 2 : 1; f.gable(hw + 1, d0 - 1, d1 + 1, top + 1, rise, roof[0], roof[1], wall[0]);
			if (k % 2 == 0) { int y = top + 1 + rise * hw / 2; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) f.b(a, y + b, d1 + 1, a == 0 && b == 0 ? "polished_blackstone" : a == 0 || b == 0 ? "smooth_quartz" : "waxed_cut_copper"); }   // 박공의 작은 시계
			else f.b(0, top + 1 + rise * hw / 2, d1, "light_blue_stained_glass"); }
		if ((v >> 3) % 3 != 0) { int cy = top + hw + 5; for (int y = 1; y <= cy; y++) f.b(hw + 1, y, d0 + 2, y % 5 == 0 ? "waxed_cut_copper" : "bricks"); f.b(hw + 1, cy + 1, d0 + 2, "campfire[signal_fire=false]"); }
		f.live(hw, d0, 1, 4, BED[v % BED.length], wood, "lantern"); f.b(0, 4, 0, "lantern[hanging=true]");
		if (floors > 1) f.b(1, 9, 0, "lantern[hanging=true]");
		for (int sd = -1; sd <= 1; sd += 2) for (int a = 2; a <= half; a++) { f.b(sd * a, 1, half, a == 2 || a == half ? "polished_deepslate_wall" : wood + "_fence"); if (a > 2 && a < half) f.b(sd * a, 1, half - 1, pick(v + a, "blue_orchid", "allium", "azure_bluet", "short_grass")); }
	}
	private void roundHouse(F f, int half, String[] wall, String[] roof, String wood, int v) {
		double rad = half - .6; int t = 11 + v % 5;
		disc(f.x, 0, f.z, rad, wood + "_planks"); tube(f.x, 1, t, f.z, rad, wall); disc(f.x, 6, f.z, rad - 1, wood + "_planks"); hoop(f.x, 6, f.z, rad - 1, rad + .2, "waxed_cut_copper"); hoop(f.x, t + 1, f.z, rad - 1.2, rad + 1, "gold_block"); cone(f.x, t + 2, f.z, rad + 1, 11, roof[1]); set(f.x, t + 13, f.z, "end_rod");
		for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4 + .39; for (int y : new int[]{2, 3, 8, 9}) set(ri(f.x + Math.cos(a) * (rad - .4)), y, ri(f.z + Math.sin(a) * (rad - .4)), "light_blue_stained_glass"); }
		int d = (int) Math.floor(rad); for (int q = d - 1; q <= d + 1; q++) for (int y = 1; y <= 2; y++) f.b(0, y, q, "air"); f.b(0, 0, d, "polished_andesite"); f.door(0, 1, d, wood);
		f.b(0, 5, 0, "lantern[hanging=true]"); f.b(-2, 1, -1, "crafting_table"); f.b(2, 1, -1, "bookshelf"); f.b(0, 1, -2, "barrel");
	}

	// ================================================================ 성벽과 열두 시각의 탑
	private void wall() {
		for (int x = -122; x <= 122; x++) for (int z = -122; z <= 122; z++) {
			double q = r(x + .5, z + .5); if (Math.abs(q - WALL) > 2.4) continue;
			boolean edge = Math.abs(q - WALL) > 1.5; double deg = Math.toDegrees(Math.atan2(z + .5, x + .5));
			for (int y = 0; y <= 12; y++) set(x, y, z, y == 11 ? "waxed_cut_copper" : y == 5 ? "waxed_exposed_cut_copper" : edge && Math.abs(Math.IEEEremainder(deg, 6)) < .7 ? "polished_deepslate" : pick(h(x, y, z) >> 3, "quartz_bricks", "calcite", "quartz_bricks", "smooth_quartz"));
			if (edge) set(x, 13, z, Math.floorMod(ri(deg * 1.1), 3) == 0 ? "polished_deepslate" : "polished_deepslate_wall");
		}
		for (int i = 0; i < 12; i++) {   // 열두 탑
			double a = Math.toRadians(i * 30 + 15); int x = ri(Math.cos(a) * WALL), z = ri(Math.sin(a) * WALL);
			tube(x, 0, 25, z, 6.4, "quartz_bricks", "smooth_quartz", "calcite"); for (int y : new int[]{0, 13, 25}) disc(x, y, z, 5.4, "polished_deepslate");
			for (int y : new int[]{5, 11, 18, 25}) hoop(x, y, z, 5.4, 6.9, y == 18 ? "gold_block" : "waxed_cut_copper"); hoop(x, 26, z, 5.6, 7.6, "waxed_cut_copper"); hoop(x, 27, z, 6.6, 7.6, "polished_deepslate_wall");
			tube(x, 27, 32, z, 4.6, "smooth_quartz", "quartz_bricks"); for (int b = 0; b < 8; b++) { double w = b * Math.PI / 4; for (int y = 28; y <= 31; y++) set(ri(x + Math.cos(w) * 4.2), y, ri(z + Math.sin(w) * 4.2), i % 3 == 1 ? "orange_stained_glass" : "light_blue_stained_glass"); }
			set(x, 29, z, "sea_lantern"); hoop(x, 33, z, 3.6, 6, "gold_block"); cone(x, 34, z, 5.6, 14, "waxed_oxidized_cut_copper", "waxed_oxidized_cut_copper", "waxed_weathered_cut_copper"); col(x, 47, 49, z, "gold_block"); set(x, 50, z, "end_rod");
			int hour = (i + 4) % 12 + 1;   // 광장 쪽 면의 빛 점 = 시각
			for (int d = 0; d < hour; d++) { double w = a + Math.PI + (d % 4 - Math.min(3, hour - 1) / 2.0) * .32; int y = 22 - d / 4 * 2; set(ri(x + Math.cos(w) * 6.1), y, ri(z + Math.sin(w) * 6.1), "ochre_froglight"); }
			for (int y = 1; y <= 24; y++) if (y != 13) { double w = a + Math.PI; set(ri(x + Math.cos(w) * 4.6), y, ri(z + Math.sin(w) * 4.6), "air"); }
			for (int y = 1; y <= 3; y++) for (double t = 4; t <= 8; t += .4) for (double b = -.6; b <= .6; b += .6) set(ri(x - Math.cos(a) * t - Math.sin(a) * b), y, ri(z - Math.sin(a) * t + Math.cos(a) * b), "air");
			for (int y = 14; y <= 16; y++) for (int s = -1; s <= 1; s += 2) for (double t = 3; t <= 8; t += .4) set(ri(x - Math.sin(a) * t * s), y, ri(z + Math.cos(a) * t * s), "air");
			spiral(x, z, 1, 26, 4.2);
		}
		for (int s = 0; s < 4; s++) {   // 성문 넷
			F f = new F(new int[]{0, -115, 0, 115}[s], 0, new int[]{115, 0, -115, 0}[s], s);
			for (int a = -12; a <= 12; a++) for (int d = -5; d <= 5; d++) { int t = Math.abs(a);
				for (int y = 1; y <= 24; y++) { boolean leg = t >= 6; double q = y <= 8 ? t : r(t, y - 8); String m;
					if (leg) { if (y > (t > 10 ? 18 : 22)) continue; m = (t == 6 || t == 12) && Math.abs(d) == 5 ? "polished_deepslate" : y % 7 == 0 ? "waxed_cut_copper" : pick(h(a, y, d) >> 3, "quartz_bricks", "smooth_quartz", "calcite"); }
					else { if (Math.abs(d) > 3) continue; if (q <= 5.4) m = "air"; else if (y > 17) continue; else m = Math.abs(d) == 3 && q < 6.6 ? "gold_block" : "quartz_bricks"; }
					f.b(a, y, d, m); }
				if (t >= 6 && t <= 10) f.b(a, 23, d, "waxed_oxidized_cut_copper_slab"); else if (t < 6 && Math.abs(d) <= 3) f.b(a, 18, d, Math.abs(d) == 3 ? "polished_deepslate_wall" : "polished_deepslate"); }
			for (int o = -1; o <= 1; o += 2) { int px = f.wx(o * 8, 0), pz = f.wz(o * 8, 0); cone(px, 23, pz, 4.4, 12, "waxed_oxidized_cut_copper"); set(px, 35, pz, "end_rod"); f.b(o * 5, 6, 4, "lantern[hanging=true]"); f.b(o * 5, 7, 4, "iron_chain"); }
			int[] g = {f.wx(0, 5), f.wz(0, 5)}; gear(g[0], 20, g[1], s % 2 == 0 ? 'z' : 'x', 4, 1, "gold_block", "waxed_cut_copper", "sea_lantern", true); f.b(0, 20, 4, "waxed_cut_copper"); f.b(0, 19, 4, "waxed_cut_copper"); f.b(0, 20, 3, "waxed_cut_copper"); f.b(0, 19, 3, "waxed_cut_copper");
			for (int a = -5; a <= 5; a++) for (int y = 1; y <= 13; y++) { double q = y <= 8 ? Math.abs(a) : r(a, y - 8); if (q <= 5.4) for (int d = -5; d <= 5; d++) f.b(a, y, d, "air"); }
		}
	}
	/** 탑 안 돌림 계단 */
	private void spiral(int x, int z, int y0, int y1, double rad) {
		for (int i = 0; y0 + i / 2 <= y1; i++) { double a = i * .42; for (double q = 1; q <= rad; q += .5) { int px = ri(x + Math.cos(a) * q), pz = ri(z + Math.sin(a) * q), y = y0 + i / 2; set(px, y, pz, "spruce_slab" + (i % 2 == 0 ? "[type=bottom]" : "[type=top]")); for (int u = 1; u <= 3; u++) set(px, y + u, pz, "air"); } }
		col(x, y0, y1 - 1, z, "polished_deepslate");
	}

	// ================================================================ 장터 · 관문
	static final int[][] SHOPS = {{22, 12}, {-22, 12}, {22, -12}, {-22, -12}};
	private void market() {
		String[][] cloth = {{"yellow_wool", "white_wool"}, {"gray_wool", "orange_wool"}, {"cyan_wool", "white_wool"}, {"blue_wool", "light_blue_wool"}};
		for (int i = 0; i < 4; i++) { int x = SHOPS[i][0], z = SHOPS[i][1]; F f = new F(x, 0, z, x > 0 ? 1 : 3);
			for (int a = -3; a <= 3; a++) for (int d = -3; d <= 3; d++) { String c = cloth[i][Math.floorMod(a, 2)]; f.b(a, d == 3 ? 4 : d == -3 ? 4 : 5, d, c); if (Math.abs(a) == 3 && Math.abs(d) == 3) { for (int y = 1; y <= 3; y++) f.b(a, y, d, "stripped_dark_oak_log"); } if (d == 2 && a != 0 && Math.abs(a) < 3) { f.b(a, 1, d, "waxed_cut_copper"); } if (d == -3 && Math.abs(a) < 3) f.b(a, 1, d, pick(a + 5, "barrel", "chiseled_bookshelf[facing=front]", "barrel", "decorated_pot")); }
			f.b(-2, 2, 2, "lantern"); f.b(2, 2, 2, pick(i, "potted_azure_bluet", "potted_fern", "brewing_stand", "potted_allium")); }
	}
	/** 돌아가는 시간의 문 (광장 남쪽) */
	private void gate() { portal(this::set, 0, 0, 28, false); }
	interface Put3 { void set(int x, int y, int z, String s); }
	/** 시간의 문 틀: 금 고리 + 열두 눈금. alongX = 고리가 남북으로 놓임(동서로 통과) */
	static void portal(Put3 out, int cx, int cy, int cz, boolean alongX) {
		for (int a = -6; a <= 6; a++) for (int y = 0; y <= 11; y++) for (int d = -1; d <= 1; d++) {
			double q = r(a, y - 5); int x = alongX ? cx + d : cx + a, z = alongX ? cz + a : cz + d; String s = null;
			if (y == 0) s = Math.abs(a) <= 3 ? d == 0 ? "sea_lantern" : "gold_block" : "polished_blackstone";
			else if (q <= 6.2 && q > 4.6) { double deg = Math.abs(Math.IEEEremainder(Math.toDegrees(Math.atan2(y - 5, a)), 30)); if (d == 0) s = deg < 7 ? "ochre_froglight" : "gold_block"; else if (q > 5 && q < 5.9) s = "waxed_cut_copper"; }
			if (s != null) out.set(x, cy + y, z, s);
		}
	}

	// ================================================================ 멈춘 시간의 들판
	private void fields() {
		// 성문 밖 길: 깨진 구리 포장
		for (int s = 0; s < 4; s++) for (int q = 118; q < R - 6; q++) for (int w = -3; w <= 3; w++) { int x = s == 0 ? w : s == 1 ? q : s == 2 ? w : -q, z = s == 0 ? q : s == 1 ? w : s == 2 ? -q : w; if (g(x, z) < -90 || h(x, 1, z) % 10 < (q - 118) / 12) continue; set(x, g(x, z), z, Math.abs(w) == 3 ? "waxed_exposed_cut_copper" : pick(h(x, 2, z), "polished_deepslate", "deepslate_tiles", "cracked_deepslate_tiles", "cobbled_deepslate")); }
		disc(0, g(0, 180), 180, 9, "polished_deepslate"); hoop(0, g(0, 180), 180, 7.6, 9, "gold_block"); hoop(0, g(0, 180), 180, 3, 4, "waxed_cut_copper"); int py = g(0, 180);   // 용 발판
		for (int x = -10; x <= 10; x++) for (int z = 170; z <= 190; z++) if (r(x, z - 180) <= 9.6) for (int y = py + 1; y < py + 14; y++) set(x, y, z, "air");
		for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4 + .39; int x = ri(Math.cos(a) * 8.6), z = 180 + ri(Math.sin(a) * 8.6); col(x, py + 1, py + 3, z, "polished_deepslate_wall"); set(x, py + 4, z, "sea_lantern"); }
		List<int[]> spots = new ArrayList<>(); java.util.Random rn = new java.util.Random(12);
		for (int t = 0; t < 6000 && spots.size() < 130; t++) {
			double a = rn.nextDouble() * Math.PI * 2, q = 127 + rn.nextDouble() * (R - 141); int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q); double need = spots.size() < 12 ? 22 : spots.size() < 34 ? 13 : 7;
			if (g(x, z) < -90 || Math.min(Math.abs(x), Math.abs(z)) < (spots.size() < 12 ? 16 : 8) || spots.stream().anyMatch(p -> r(p[0] - x, p[1] - z) < Math.max(need, p[2]))) continue;
			spots.add(new int[]{x, z, spots.size() < 12 ? 20 : spots.size() < 34 ? 10 : 6});
		}
		for (int i = 0; i < spots.size(); i++) { int x = spots.get(i)[0], z = spots.get(i)[1], y = g(x, z);
			if (i < 12) switch (i % 3) {
				case 0 -> { double rad = 10 + i % 4 * 1.5; gear(x, y + (int) (rad * .35), z, i % 2 == 0 ? 'x' : 'z', rad, 3, i % 4 == 0 ? "waxed_weathered_cut_copper" : "waxed_cut_copper", "waxed_exposed_cut_copper", "gold_block", true); }   // 반쯤 묻힌 톱니
				case 1 -> hourglass(x, y, z);
				default -> ruin(x, y, z, i);
			}
			else if (i < 34) crystal(x, y, z, 5 + i % 6, i);
			else if (i < 104) copperTree(x, y, z, 6 + i % 4, i);
			else { double cy = y + 7 + i % 5 * 3; ball(x, cy, z, 2.2 + i % 3 * .6, 1.8, "calcite", "stone", "tuff"); for (int k = 0; k < 5; k++) set(x + h(i, k, 1) % 5 - 2, (int) cy - 3 - h(i, k, 2) % 3, z + h(i, k, 3) % 5 - 2, pick(k, "calcite", "stone", "light_blue_stained_glass")); }   // 떨어지다 멈춘 바위
		}
		for (int x = -HALF; x < HALF; x++) for (int z = -HALF; z < HALF; z++) { double q = r(x, z); int y = g(x, z); if (y < -90 || q < 122) continue; BlockState t = get(x, y, z); if (t == null || !empty(x, y + 1, z)) continue; String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(t.getBlock()).getPath(); if (!id.contains("moss") && !id.equals("podzol")) continue; int k = h(x, 21, z) % 100; if (k < 9) set(x, y + 1, z, "short_grass"); else if (k < 13) set(x, y + 1, z, "pale_moss_carpet"); else if (k < 15) set(x, y + 1, z, pick(k + x, "open_eyeblossom", "azure_bluet", "blue_orchid")); }
	}
	private void crystal(int x, int y, int z, int tall, int seed) {
		for (int i = 0; i < 5; i++) { double a = i * 1.256 + seed, lean = i == 0 ? 0 : .5; int hh = i == 0 ? tall : tall / 2 + h(seed, i, 1) % 3;
			for (double t = -1; t <= hh; t += .5) { double w = (i == 0 ? 1.7 : 1.1) * (1 - t / (hh + 1.5)); ball(x + Math.cos(a) * (i == 0 ? 0 : 1.4 + t * lean), y + t, z + Math.sin(a) * (i == 0 ? 0 : 1.4 + t * lean), Math.max(.55, w), Math.max(.55, w), t < hh * .3 ? "sea_lantern" : "light_blue_stained_glass", "light_blue_stained_glass", "cyan_stained_glass"); } }
		for (int i = 0; i < 7; i++) { int a = x + h(seed, i, 5) % 7 - 3, b = z + h(seed, i, 6) % 7 - 3; if (g(a, b) > -90) ore(a, g(a, b), b); }
	}
	private void ore(int x, int y, int z) { set(x, y, z, "ew:chrono_ore"); ores.add(new int[]{x, y, z}); }
	private void copperTree(int x, int y, int z, int tall, int seed) {
		String log = seed % 3 == 0 ? "stripped_dark_oak_log" : "stripped_pale_oak_log"; col(x, y + 1, y + tall + 1, z, log);
		for (int i = 0; i < 3; i++) { double a = i * 2.1 + seed; line(x, y + tall - 2, z, x + Math.cos(a) * 2.6, y + tall + 1, z + Math.sin(a) * 2.6, .5, log); }
		double rad = 3 + seed % 3 * .5; String[] lv = seed % 4 == 0 ? new String[]{"waxed_oxidized_copper_grate", "waxed_weathered_copper_grate", "waxed_oxidized_copper_grate"} : new String[]{"waxed_copper_grate", "waxed_exposed_copper_grate", "waxed_copper_grate", "waxed_copper_grate", "ochre_froglight"};
		for (int i = 0; i < 3; i++) { double a = i * 2.1 + seed; puff(x + Math.cos(a) * 2.4, y + tall + 2, z + Math.sin(a) * 2.4, rad * .75, rad * .55, lv); } puff(x, y + tall + 3.4, z, rad, rad * .6, lv);
	}
	private void hourglass(int x, int y, int z) {
		for (int s = 0; s < 2; s++) { disc(x, y + (s == 0 ? 1 : 22), z, 6.5, "waxed_cut_copper"); disc(x, y + (s == 0 ? 0 : 23), z, 7.2, "gold_block"); hoop(x, y + (s == 0 ? 2 : 21), z, 4.8, 5.8, "waxed_oxidized_cut_copper"); }
		for (int i = 0; i < 4; i++) { double a = i * Math.PI / 2 + .78; col(ri(x + Math.cos(a) * 6), y + 1, y + 22, ri(z + Math.sin(a) * 6), "waxed_cut_copper"); }
		for (int k = 2; k <= 21; k++) { double w = Math.abs(k - 11.5) / 9.5, rr = .9 + 4.2 * Math.pow(w, .75); for (int a = -6; a <= 6; a++) for (int b = -6; b <= 6; b++) { double q = r(a, b); if (q > rr) continue; boolean shell = q > rr - 1.1; String s = shell ? "light_blue_stained_glass" : k < 6 ? "smooth_sandstone" : k > 13 && k < 18 ? "sandstone" : "air"; if (k >= 10 && k <= 13 && q < .6) s = "sandstone"; set(x + a, y + k, z + b, s); } }
		for (int k = 6; k <= 9; k++) set(x, y + k, z, "sandstone");
	}
	private void ruin(int x, int y, int z, int seed) {
		for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) { boolean e = Math.max(Math.abs(a), Math.abs(b)) == 5; int gy = g(x + a, z + b); if (gy < -90) continue; set(x + a, gy, z + b, pick(h(a, seed, b), "polished_deepslate", "cracked_deepslate_bricks", "mossy_stone_bricks")); if (!e) continue; int hh = 4 + (int) (15 * SkyLayout.vnoise((x + a) / 4.0, (z + b) / 4.0, 33 + seed)) + (Math.abs(a) == 5 && Math.abs(b) == 5 ? 5 : 0);
			for (int k = 1; k <= hh; k++) if (h(a, k, b) % 11 != 0 && !(Math.abs(a) <= 1 && k < 4)) set(x + a, gy + k, z + b, k % 6 == 0 ? "waxed_weathered_cut_copper" : pick(h(a, k, b) >> 3, "quartz_bricks", "calcite", "mossy_stone_bricks", "cracked_stone_bricks")); }
		int dx = x + 9, dz = z + 2;   // 떨어진 시계판
		for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { double q = r(a, b); int gy = g(dx + a, dz + b); if (q > 4.4 || gy < -90) continue; set(dx + a, gy + 1, dz + b, q > 3.5 ? "waxed_cut_copper" : a == 0 && b <= 0 || b == 0 && a > 0 && a < 3 ? "polished_blackstone" : "smooth_quartz"); }
		set(x, g(x, z) + 1, z, "barrel"); set(x + 2, g(x + 2, z) + 1, z, "soul_lantern");
	}

	// ================================================================ 땅 밑 태엽 기관실
	private void cavern() {
		int Y = CAVE_Y;
		for (int x = -CAVE_R - 1; x <= CAVE_R + 1; x++) for (int z = -CAVE_R - 1; z <= CAVE_R + 1; z++) {
			double q = r(x + .5, z + .5), a = Math.atan2(z + .5, x + .5), lim = CAVE_R - 4 + 4 * SkyLayout.vnoise(Math.cos(a) * 6 + 9, Math.sin(a) * 6 + 9, 41); if (q > lim) continue;
			int hh = 6 + (int) (30 * Math.sqrt(Math.max(0, 1 - q * q / (lim * lim))) + 2 * SkyLayout.vnoise(x / 6.0, z / 6.0, 44)); boolean lava = q > 38 && q < 43, bridge = Math.min(Math.abs(x), Math.abs(z)) <= 3;
			for (int y = Y + 1; y <= Y + hh; y++) set(x, y, z, "air");
			int k = h(x, 31, z);
			set(x, Y, z, lava ? bridge ? "waxed_copper_grate" : "lava" : bridge ? (Math.min(Math.abs(x), Math.abs(z)) == 3 ? "gold_block" : "polished_deepslate") : Math.abs(q - 37.4) < .7 || Math.abs(q - 43.6) < .7 ? "waxed_cut_copper" : pick(k, "deepslate_tiles", "polished_deepslate", "deepslate_tiles", "waxed_oxidized_cut_copper"));
			set(x, Y - 1, z, "polished_deepslate"); set(x, Y - 2, z, "deepslate");
			set(x, Y + hh + 1, z, k % 41 == 0 ? "ochre_froglight" : k % 17 == 0 ? "waxed_oxidized_copper" : "deepslate");
			if (k % 61 == 0 && hh > 12 && q > 20) { int n = 3 + k % 5; col(x, Y + hh - n + 1, Y + hh, z, "iron_chain"); set(x, Y + hh - n, z, "lantern[hanging=true]"); }
			if (q > lim - 1.6) for (int y = Y + 1; y < Y + hh; y += 2) if (h(x, y, z) % 6 == 0) ore(x, y, z);
		}
		// 태엽 심장
		for (int s = 0; s < 3; s++) disc(0, Y + 1 + s, 0, 12 - s * 2, s == 1 ? "waxed_cut_copper" : "polished_deepslate"); hoop(0, Y + 3, 0, 7, 8, "gold_block");
		for (int y = Y + 4; y <= Y + 34; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double q = r(x, z); if (q > 4.3) continue; boolean band = y % 8 == 0; set(x, y, z, q > 3.4 ? band ? "gold_block" : Math.abs(x) == Math.abs(z) ? "waxed_oxidized_copper" : "light_blue_stained_glass" : q < 1.6 ? "sea_lantern" : "air"); }
		gear(0, Y + 17, 0, 'y', 17, 2, "waxed_cut_copper", "waxed_exposed_cut_copper", "gold_block", true); gear(0, Y + 27, 0, 'y', 10, 2, "gold_block", "waxed_copper_block", "gold_block", true);
		for (int y = Y + 4; y <= Y + 34; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) set(x, y, z, "sea_lantern");
		for (int i = 0; i < 8; i++) {   // 벽 톱니 + 실린더
			double a = i * Math.PI / 4 + .39; int x = ri(Math.cos(a) * 49), z = ri(Math.sin(a) * 49); gear(x, Y + 9, z, Math.abs(Math.cos(a)) > .7 ? 'x' : 'z', 6 + i % 2, 2, i % 2 == 0 ? "waxed_cut_copper" : "waxed_weathered_cut_copper", "waxed_exposed_copper", "gold_block", true);
			x = ri(Math.cos(a) * 28); z = ri(Math.sin(a) * 28); for (int y = Y + 1; y <= Y + 30; y++) hoop(x, y, z, -1, y > Y + 8 + i % 3 * 3 ? 1.3 : 2.4, y % 6 == 0 ? "gold_block" : y > Y + 8 + i % 3 * 3 ? "iron_block" : "waxed_cut_copper");
		}
		for (int i = 0; i < 10; i++) { double a = i * .628 + .2; int x = ri(Math.cos(a) * (18 + i % 3 * 3)), z = ri(Math.sin(a) * (18 + i % 3 * 3)); for (int y = Y + 1; y <= Y + 3 + i % 3; y++) for (int p = 0; p < 2; p++) for (int o = 0; o < 2; o++) if (h(x + p, y, z + o) % 3 == 0) ore(x + p, y, z + o); else set(x + p, y, z + o, "deepslate"); }
		pad(8, Y, 30, "ochre_froglight"); for (int x = 6; x <= 10; x++) for (int z = 28; z <= 32; z++) for (int y = Y + 1; y <= Y + 4; y++) set(x, y, z, "air");
	}

	// ================================================================ 둘레에 뜬 조각 섬
	private void debris() {
		for (int i = 0; i < 20; i++) { double a = i * .314 + h(i, 1, 1) % 10 * .02, q = 208 + h(i, 2, 1) % 14, y = 8 + h(i, 3, 1) % 46; int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q); double w = 2.5 + h(i, 4, 1) % 4;
			for (int c = 0; c < w * 1.4; c++) disc(x, (int) y - c, z, w - c * .72, c == 0 ? "pale_moss_block" : c < 2 ? "ew:elemental_dirt" : "stone");
			switch (i % 4) { case 0 -> gear(x, (int) y + 5, z, i % 8 == 0 ? 'x' : 'z', 4, 1, "gold_block", "waxed_cut_copper", "sea_lantern", true); case 1 -> crystal2(x, (int) y, z); case 2 -> copperTree(x, (int) y, z, 5, i * 3); default -> { col(x, (int) y + 1, (int) y + 5, z, "quartz_pillar"); set(x, (int) y + 6, z, "sea_lantern"); } }
		}
	}
	private void crystal2(int x, int y, int z) { for (double t = 0; t <= 6; t += .5) { double w = 1.5 * (1 - t / 7.5); ball(x, y + 1 + t, z, Math.max(.55, w), Math.max(.55, w), "light_blue_stained_glass", "cyan_stained_glass"); } set(x, y + 1, z, "sea_lantern"); }

	private void joinAll() {
		for (var e : secs.entrySet()) { int bx = (e.getKey() >> 12) * 16 - HALF, bz = (e.getKey() >> 6 & 63) * 16 - HALF, by = (e.getKey() & 63) * 16 + BOT; short[] s = e.getValue();
			for (int i = 0; i < 4096; i++) { if (s[i] == 0) continue; BlockState b = palette.get(s[i]), n = TownModel.join(this::get, b, bx + (i >> 8), by + (i & 15), bz + (i >> 4 & 15)); if (n != b) set(bx + (i >> 8), by + (i & 15), bz + (i >> 4 & 15), n); } }
	}

	interface Out { void at(int x, int y, int z, BlockState s); }
	/** 청크 하나(왼쪽 위 모서리, 모형 좌표)에 든 블록을 아래에서 위로 */
	void chunk(int x0, int z0, Out out) {
		for (int y0 = BOT; y0 < TOP; y0 += 16) { short[] s = secs.get(key(x0, y0, z0)); if (s == null) continue; for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) { BlockState b = palette.get(s[x << 8 | z << 4 | y]); if (b != null) out.at(x0 + x, y0 + y, z0 + z, b); } }
	}
	boolean any(int x0, int z0) { for (int y0 = BOT; y0 < TOP; y0 += 16) if (secs.containsKey(key(x0, y0, z0))) return true; return false; }
}
