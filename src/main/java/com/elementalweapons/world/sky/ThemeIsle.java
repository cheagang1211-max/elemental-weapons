package com.elementalweapons.world.sky;

import java.util.function.IntBinaryOperator;

import net.minecraft.world.level.block.state.BlockState;

/**
 * 크로노스와 다리로 이어진 테마 섬. 가운데는 마을(안전), 둘레는 몬스터가 사는 들판.
 *  0 새벽 '에오스' (동) — 흰 벽과 분홍 돔, 물 위로 떠오르는 해
 *  1 황혼 '헤스페리아' (서) — 목조 집과 커다란 단풍나무, 풍차와 밀밭
 *  2 자정 '닉스' (북) — 뾰족지붕의 검은 마을, 초승달을 인 탑
 * 좌표 (a, d): d가 크로노스 쪽(+)을 향하고 a는 옆. y 0 = 마을 바닥.
 */
final class ThemeIsle extends IsleKit {
	static final int EOS = 0, HESPERIA = 1, NYX = 2;
	static final int HALF = 184, DIST = 368;
	static final double R = 116, TOWN = 64;
	/** 섬 중심 (크로노스 기준), 마을 바닥 높이 */
	static final int[][] AT = {{DIST, 8, 0}, {-DIST, -5, 0}, {0, 14, -DIST}};
	/** 가게 둘과 순간이동 발판 자리 (a, d) */
	static final int[][] STALL = {{-19, 7}, {19, 7}};
	static final int[] PAD = {-9, 9};

	final int kind; final F m; private final IntBinaryOperator center;
	private final boolean[] busy = new boolean[(2 * HALF) * (2 * HALF)];

	ThemeIsle(int kind, IntBinaryOperator centerHeight) { super(HALF, -80, 112); this.kind = kind; center = centerHeight; m = new F(0, 0, 0, face(kind)); }
	private static int face(int kind) { return kind == EOS ? 1 : kind == HESPERIA ? 3 : 0; }
	/** (a, d) → 섬 중심 기준 x, z */
	static int[] spot(int kind, int a, int d) { return switch (face(kind)) { case 1 -> new int[]{-d, a}; case 3 -> new int[]{d, -a}; default -> new int[]{a, d}; }; }

	private int x(int a, int d) { return m.wx(a, d); }
	private int z(int a, int d) { return m.wz(a, d); }
	private int gy(int a, int d) { return g(x(a, d), z(a, d)); }
	private void p(double a, int y, double d, String s) { m.b(ri(a), y, ri(d), s); }
	private String t(String... s) { return s[kind]; }
	private void hold(int a, int d, int half) { for (int i = -half; i <= half; i++) for (int j = -half; j <= half; j++) if (Math.abs(a + i) < HALF && Math.abs(d + j) < HALF) busy[(a + i + HALF) * 2 * HALF + d + j + HALF] = true; }
	private boolean isFree(int a, int d, int half) { for (int i = -half; i <= half; i++) for (int j = -half; j <= half; j++) if (Math.abs(a + i) >= HALF || Math.abs(d + j) >= HALF || busy[(a + i + HALF) * 2 * HALF + d + j + HALF]) return false; return true; }
	/** 문이 (ta, td)쪽을 보는 틀 */
	private F frame(int a, int d, int half, double ta, double td) {
		int q = Math.abs(ta) > Math.abs(td) ? ta > 0 ? 3 : 1 : td > 0 ? 0 : 2;   // m 안에서의 방향
		int[] w = {0, 1, 2, 3}; return new F(x(a, d), 0, z(a, d), w[(q + m.f) % 4]);
	}

	@Override void build() {
		terrain();
		mountGear(-22, 88, 62, 24, 5, 7);
		streets();
		switch (kind) { case EOS -> { sunrise(); } case HESPERIA -> { maple(); windmill(43, -24); farm(); } default -> { moonTower(); starPond(); } }
		plaza();
		stalls();
		houses();
		border();
		wild();
		bridge();
		joinAll();
	}

	// ================================================================ 땅
	private void terrain() {
		int salt = 200 + kind * 31;
		for (int x = -128; x < 128; x++) for (int z = -128; z < 128; z++) {
			int c = (x + HALF) * 2 * HALF + z + HALF; double q = r(x + .5, z + .5), a = Math.atan2(z, x);
			double e = R + 9 * (SkyLayout.vnoise(Math.cos(a) * 4 + 20, Math.sin(a) * 4 + 20, salt) * 2 - 1) - q;
			if (e <= 0) continue;
			double out = Math.min(1, Math.max(0, (q - 67) / 14)), amp = kind == NYX ? 15 : kind == EOS ? 9 : 11;
			double hh = out * (amp * SkyLayout.fbm(x / 34.0 + 9, z / 34.0 + 9, salt + 1) - amp * .32 + (kind == NYX ? 14 : 8) * Math.max(0, SkyLayout.fbm(x / 22.0, z / 22.0, salt + 2) - .56) * 2.6) - (e < 7 ? (7 - e) * .7 : 0);
			int[] ad = local(x, z); if (Math.abs(ad[0]) <= 7 && ad[1] > 60) hh *= Math.abs(ad[0]) <= 4 ? .15 : .5;   // 다리로 가는 길
			int top = ri(hh); height[c] = top;
			int bot = Math.max(BOT + 1, Math.min(-ri(7 + 56 * (1 - Math.pow(Math.min(1, q / R), 1.5)) + 8 * SkyLayout.vnoise(x / 9.0, z / 9.0, salt + 3) + (h(x, 3, z) % 9 == 0 ? 3 : 0)), top - 5));
			for (int y = bot; y <= top; y++) set(x, y, z, y == top ? turf(x, z) : y > top - 4 ? "ew:elemental_dirt" : rock(h(x >> 1, y >> 1, z >> 1) % 13));
		}
	}
	private int[] local(int x, int z) { return switch (m.f) { case 1 -> new int[]{z, -x}; case 3 -> new int[]{-z, x}; default -> new int[]{x, z}; }; }
	private String turf(int x, int z) {
		double n = SkyLayout.vnoise(x / 12.0, z / 12.0, 91 + kind); int k = h(x, 5, z);
		return switch (kind) {
			case EOS -> n > .78 ? pick(k, "calcite", "ew:blossom_grass") : "ew:blossom_grass";
			case HESPERIA -> n > .74 ? pick(k, "podzol", "ew:radiant_grass") : n < .2 ? pick(k, "coarse_dirt", "podzol", "ew:radiant_grass") : "ew:radiant_grass";
			default -> n > .78 ? pick(k, "blackstone", "ew:shadow_grass") : "ew:shadow_grass";
		};
	}
	private String rock(int k) {
		return switch (kind) { case EOS -> k < 6 ? "calcite" : k < 9 ? "diorite" : k < 11 ? "smooth_quartz" : k == 11 ? "pink_terracotta" : "stone"; case HESPERIA -> k < 5 ? "granite" : k < 8 ? "terracotta" : k < 10 ? "stone" : k == 10 ? "orange_terracotta" : "brown_terracotta";
			default -> k < 5 ? "deepslate" : k < 9 ? "blackstone" : k == 9 ? "amethyst_block" : k == 10 ? "obsidian" : "tuff"; };
	}

	// ================================================================ 길
	private String road(int k) { return switch (kind) { case EOS -> pick(k, "smooth_quartz", "calcite", "polished_diorite", "calcite"); case HESPERIA -> pick(k, "mud_bricks", "packed_mud", "bricks", "mud_bricks"); default -> pick(k, "deepslate_tiles", "polished_blackstone", "deepslate_bricks", "cracked_deepslate_tiles"); }; }
	private String curb() { return t("pink_terracotta", "stripped_dark_oak_wood", "purpur_block"); }
	private String accent() { return t("gold_block", "waxed_cut_copper", "amethyst_block"); }
	private void streets() {
		for (int a = -64; a <= 64; a++) for (int d = -64; d <= 112; d++) {
			double q = r(a, d); int k = h(a, 9, d); String s = null;
			if (q <= 15) { hold(a, d, 0); continue; }
			boolean main = Math.abs(a) <= 4 && d > 0, side = Math.abs(d) <= 3 && q < 62, ring = q >= 35 && q <= 39;
			if (!main && !side && !ring || !main && q > 64) continue;
			boolean edge = main ? Math.abs(a) == 4 : ring && !side ? q < 35.9 || q > 38.1 : Math.abs(d) == 3 && !(q >= 35 && q <= 39);
			if (main && (Math.abs(d) <= 2 || q >= 36 && q <= 38)) edge = false;
			s = edge ? curb() : main && a == 0 && d % 6 == 0 ? accent() : road(k);
			int y = gy(a, d); if (y < -70) continue;
			p(a, y, d, s); hold(a, d, 0);
		}
		for (int d = 19; d <= 108; d += 11) for (int s = -1; s <= 1; s += 2) if (Math.abs(d - 37) > 3) lamp(s * 6, d);
		for (int a = 27; a <= 60; a += 11) for (int s = -1; s <= 1; s += 2) for (int o = -1; o <= 1; o += 2) if (a != 38) lamp(s * a, o * 5);
	}
	private void lamp(int a, int d) {
		int y = gy(a, d); if (y < -70) return; hold(a, d, 0);
		switch (kind) {
			case EOS -> { p(a, y, d, "smooth_quartz"); for (int i = 1; i <= 3; i++) p(a, y + i, d, "quartz_pillar"); p(a, y + 4, d, "ochre_froglight"); p(a, y + 5, d, "gold_block"); p(a, y + 6, d, "smooth_quartz_slab"); }
			case HESPERIA -> { for (int i = 1; i <= 4; i++) p(a, y + i, d, i == 1 ? "stripped_dark_oak_log" : "dark_oak_fence"); p(a, y + 5, d, "dark_oak_slab"); int s = a > 0 ? -1 : 1; p(a + s, y + 5, d, "dark_oak_slab"); p(a + s, y + 4, d, "lantern[hanging=true]"); p(a - s, y + 5, d, "dark_oak_slab"); p(a - s, y + 4, d, "lantern[hanging=true]"); }
			default -> { p(a, y + 1, d, "chiseled_polished_blackstone"); for (int i = 2; i <= 4; i++) p(a, y + i, d, "polished_blackstone_brick_wall"); p(a, y + 5, d, "purple_stained_glass"); p(a, y + 6, d, "pearlescent_froglight"); p(a, y + 7, d, "polished_blackstone_slab"); }
		}
	}

	// ================================================================ 광장: 쉼터와 발판
	private void plaza() {
		for (int a = -15; a <= 15; a++) for (int d = -15; d <= 15; d++) {
			double q = r(a, d), deg = Math.toDegrees(Math.atan2(d, a)); if (q > 15) continue; String s; int k = h(a, 7, d);
			boolean ray = Math.abs(Math.IEEEremainder(deg, 45)) * Math.PI / 180 * q < (q < 11 ? 2.2 - q * .18 : 0), thin = Math.abs(Math.IEEEremainder(deg - 22.5, 45)) * Math.PI / 180 * q < .6 && q < 9;
			if (q > 14) s = accent(); else if (q > 11.4 && q <= 12.4) s = t("pink_terracotta", "red_terracotta", "purpur_block");
			else if (ray) s = t("yellow_terracotta", "orange_terracotta", "calcite"); else if (thin) s = t("gold_block", "waxed_cut_copper", "amethyst_block");
			else s = switch (kind) { case EOS -> q > 12 ? "smooth_quartz" : pick(k, "pink_concrete", "white_terracotta", "white_terracotta"); case HESPERIA -> pick(k, "bricks", "mud_bricks", "bricks", "granite"); default -> pick(k, "polished_blackstone", "polished_blackstone", "black_concrete", "blue_terracotta"); };
			p(a, 0, d, s);
		}
		// 쉼터
		switch (kind) {
			case EOS -> { ring(0, 0, 1, 3.4, 4.5, "smooth_quartz"); ring(0, 0, 1, -1, 3.4, "water"); ring(0, 0, 0, -1, 4.5, "smooth_quartz"); for (int y = 1; y <= 2; y++) ring(0, 0, y, -1, 1.2, "quartz_pillar"); ring(0, 0, 3, -1, 2.3, "smooth_quartz"); p(0, 4, 0, "gold_block"); for (int i = 0; i < 4; i++) { int[] o = {2, 0, -2, 0}; p(o[i], 2, o[(i + 1) % 4], "ochre_froglight"); } p(0, 5, 0, "pink_stained_glass"); p(0, 6, 0, "end_rod"); }
			case HESPERIA -> { ring(0, 0, 1, 2.6, 3.6, "polished_granite"); ring(0, 0, 1, -1, 2.6, "coarse_dirt"); for (int i = 0; i < 8; i++) { double w = i * Math.PI / 4; line2(Math.cos(w) * 2.2, 2, Math.sin(w) * 2.2, Math.cos(w) * .4, 5, Math.sin(w) * .4, "dark_oak_log"); } p(0, 1, 0, "netherrack"); p(0, 2, 0, "campfire[signal_fire=true]"); for (int s = -1; s <= 1; s += 2) for (int i = -1; i <= 1; i++) { p(s * 6, 1, i, "spruce_stairs[facing=" + (s > 0 ? "right" : "left") + "]"); } }
			default -> { ring(0, 0, 1, 3.4, 4.4, "polished_blackstone_bricks"); ring(0, 0, 0, -1, 3.4, "black_concrete"); ring(0, 0, 1, -1, 3.4, "water"); for (int i = 0; i < 9; i++) p(h(i, 1, 1) % 5 - 2, 0, h(i, 2, 1) % 5 - 2, "sea_lantern"); p(0, 1, 0, "polished_blackstone"); p(0, 2, 0, "crying_obsidian"); p(0, 3, 0, "pearlescent_froglight"); p(0, 4, 0, "amethyst_cluster"); for (int i = 0; i < 4; i++) { int[] o = {4, 0, -4, 0}; p(o[i], 2, o[(i + 1) % 4], "soul_lantern"); } }
		}
		int px = x(PAD[0], PAD[1]), pz = z(PAD[0], PAD[1]); pad(px, 0, pz, t("ochre_froglight", "shroomlight", "pearlescent_froglight"));
	}
	private void ring(int ca, int cd, int y, double in, double out, String... s) { int q = (int) Math.ceil(out); for (int a = -q; a <= q; a++) for (int d = -q; d <= q; d++) { double w = r(a, d); if (w <= out && w > in) p(ca + a, y, cd + d, pick(h(a, y, d) >> 2, s)); } }
	private void line2(double a0, double y0, double d0, double a1, double y1, double d1, String... s) { int n = (int) (Math.max(Math.max(Math.abs(a1 - a0), Math.abs(y1 - y0)), Math.abs(d1 - d0)) * 2) + 1; for (int i = 0; i <= n; i++) { double t = i / (double) n; p(a0 + (a1 - a0) * t, ri(y0 + (y1 - y0) * t), d0 + (d1 - d0) * t, pick(i, s)); } }

	private void stalls() {
		String[][] cl = {{"pink_wool", "white_wool"}, {"orange_wool", "yellow_wool"}, {"purple_wool", "black_wool"}};
		for (int i = 0; i < 2; i++) {
			int a = STALL[i][0], d = STALL[i][1]; F f = frame(a, d, 4, -a, 0); hold(a, d, 5);
			String post = t("quartz_pillar", "stripped_dark_oak_log", "polished_blackstone_brick_wall"), counter = t("cherry_planks", "barrel", "polished_blackstone_bricks");
			for (int u = -4; u <= 4; u++) for (int v = -4; v <= 4; v++) {
				f.b(u, 0, v, t("smooth_quartz", "spruce_planks", "polished_deepslate"));
				if (Math.abs(u) == 4 && Math.abs(v) == 4) for (int y = 1; y <= 4; y++) f.b(u, y, v, post);
				f.b(u, v >= 3 ? 4 : v >= 0 ? 5 : v >= -3 ? 6 : 5, v, cl[kind][Math.floorMod(u, 4) < 2 ? 0 : 1]);
				if (v == 2 && u != 0 && Math.abs(u) <= 3) f.b(u, 1, v, counter);
				if (v == -3 && Math.abs(u) <= 3) { f.b(u, 1, v, i == 0 ? pick(u + 9, "barrel", "chiseled_bookshelf[facing=front]", "decorated_pot") : pick(u + 9, "smithing_table", "blast_furnace[facing=front,lit=true]", "anvil")); }
			}
			for (int s = -1; s <= 1; s += 2) { f.b(s * 4, 5, -4, post); f.b(s * 4, 5, 0, post); for (int y = 1; y <= 4; y++) f.b(s * 4, y, -1, y == 1 || y == 4 ? post : "air"); f.b(s * 2, 5, 0, t("lantern", "lantern", "soul_lantern") + "[hanging=true]"); f.b(s * 2, 6, 0, cl[kind][0]); }
		}
	}

	// ================================================================ 집
	private void houses() {
		int n = 0;
		// 큰 집부터 자리를 찾고, 남은 틈은 작은 집으로 채움 (안쪽은 바깥을, 바깥쪽은 광장을 봄)
		for (int half = 7; half >= 5; half--) for (int i = 0; i < 360; i++) { double w = i * 2.399963 + kind, q = i % 3 == 0 ? 21 + i % 7 : 44 + i % 13; if (n > (half == 7 ? 9 : half == 6 ? 17 : 40)) break; n += lot(ri(Math.cos(w) * q), ri(Math.sin(w) * q), half, q < 36, i + half * 400); }
		com.elementalweapons.ElementalWeaponsMod.LOGGER.info("[CHRONOS] 테마 마을 {} 집 {}채", kind, n);
	}
	private int lot(int a, int d, int half, boolean outward, int k) {
		if (r(Math.abs(a) + half - 1, Math.abs(d) + half - 1) > TOWN - 1 || !isFree(a, d, half)) return 0;
		hold(a, d, half); double s = outward ? 1 : -1; F f = frame(a, d, half, a * s, d * s); int v = h(a, 17 + kind, d);
		switch (kind) { case EOS -> white(f, half - 1, v); case HESPERIA -> timber(f, half - 1, v); default -> gothic(f, half - 1, v); }
		return 1;
	}
	/** 새벽: 흰 상자를 쌓고 둥근 분홍 지붕을 얹은 집 */
	private void white(F f, int hw, int v) {
		String[] wall = {"smooth_quartz", "white_concrete", "calcite", "smooth_quartz"}; String dome = pick(v, "pink_concrete", "cherry_planks", "light_blue_concrete", "pink_concrete", "yellow_terracotta"), trim = pick(v >> 3, "pink_terracotta", "cherry_planks");
		int d0 = -hw, d1 = hw - 2; boolean two = hw > 4;
		f.room(hw, d0, d1, 1, 5, "smooth_quartz", "birch_planks", wall);
		f.fill(-hw, 6, d0, hw, 6, d1, "smooth_quartz"); for (int a = -hw; a <= hw; a++) for (int d = d0; d <= d1; d++) if (Math.abs(a) == hw || d == d0 || d == d1) f.b(a, 7, d, (a + d) % 2 == 0 ? "smooth_quartz_slab" : "smooth_quartz");
		for (int s = -1; s <= 1; s += 2) for (int d = d0 + 2; d <= d1 - 2; d += 3) { f.b(s * hw, 2, d, "light_blue_stained_glass_pane"); f.b(s * hw, 3, d, "light_blue_stained_glass_pane"); f.b(s * hw, 4, d, trim); }
		for (int s = -1; s <= 1; s += 2) { f.b(s * 3, 2, d1, "light_blue_stained_glass_pane"); f.b(s * 3, 3, d1, "light_blue_stained_glass_pane"); f.b(s * 3, 4, d1, trim); f.b(s * 3, 1, d1 + 1, "cherry_trapdoor[facing=front,half=top,open=false]"); f.b(s * 3, 2, d1 + 1, pick(v + s, "potted_pink_tulip", "potted_allium", "potted_azure_bluet")); }
		f.door(0, 1, d1, "cherry"); for (int a = -1; a <= 1; a++) { f.b(a, 3, d1, a == 0 ? trim : "smooth_quartz"); f.b(a, 4, d1 + 1, "cherry_slab"); } f.b(-1, 1, d1, trim); f.b(1, 1, d1, trim); f.b(-1, 2, d1, trim); f.b(1, 2, d1, trim);
		f.live(hw, d0, 1, 5, pick(v, "pink", "white", "light_blue"), "birch", "lantern");
		if (two) {   // 위층은 뒤쪽 절반, 앞은 테라스
			f.room(hw - 1, d0, 0, 7, 11, "smooth_quartz", "smooth_quartz", wall); f.fill(-hw + 1, 12, d0, hw - 1, 12, 0, "smooth_quartz");
			f.door(0, 7, 0, "cherry"); for (int s = -1; s <= 1; s += 2) { f.b(s * 2, 8, 0, "light_blue_stained_glass_pane"); f.b(s * 2, 9, 0, "light_blue_stained_glass_pane"); f.b(s * (hw - 1), 8, d0 + 2, "light_blue_stained_glass_pane"); f.b(s * (hw - 1), 9, d0 + 2, "light_blue_stained_glass_pane"); }
			for (int a = -hw + 2; a <= hw - 2; a += 2) f.b(a, 10, 2, "cherry_fence"); for (int a = -hw + 1; a <= hw - 1; a++) { if (h(a, v, 3) % 3 != 0) f.b(a, 11, 2, "cherry_leaves"); if (h(a, v, 4) % 3 != 0) f.b(a, 11, 1, "cherry_leaves"); } for (int s = -1; s <= 1; s += 2) for (int y = 7; y <= 10; y++) f.b(s * (hw - 1), y, 2, "cherry_fence");
			f.b(-hw + 1, 6, d0 + 1, "air"); for (int y = 1; y <= 6; y++) f.b(-hw + 1, y, d0 + 1, "ladder[facing=front]"); f.b(0, 11, -2, "lantern[hanging=true]");
			dome(f.wx(0, d0 / 2), 13, f.wz(0, d0 / 2), hw - 1.8, 4, dome); f.b(0, 18, d0 / 2, "gold_block"); f.b(0, 19, d0 / 2, "end_rod");
		} else { int c = (d0 + d1) / 2; dome(f.wx(0, c), 7, f.wz(0, c), hw - .9, hw - .5, dome); f.b(0, 6 + hw, c, "gold_block"); f.b(0, 7 + hw, c, "end_rod"); }
		for (int d = d1 + 1; d <= hw + 1; d++) f.b(0, 0, d, "smooth_quartz");
		for (int s = -1; s <= 1; s += 2) for (int a = 2; a <= hw; a++) f.b(s * a, 1, hw, a % 2 == 0 ? "flowering_azalea" : "pink_tulip");
	}
	/** 황혼: 위층이 튀어나온 목조 집, 가파른 지붕 */
	private void timber(F f, int hw, int v) {
		String[][] ws = {{"white_terracotta", "white_terracotta", "smooth_sandstone"}, {"mud_bricks", "packed_mud"}, {"yellow_terracotta", "smooth_sandstone"}, {"bricks", "bricks", "granite"}}; String[] wall = ws[v % 4]; String log = "stripped_dark_oak_log", roof = pick(v >> 4, "acacia", "mangrove", "acacia", "brick"), full = roof.equals("brick") ? "bricks" : roof + "_planks";
		int w = hw - 1, d0 = -hw + 1, d1 = hw - 3;
		f.room(w - 1, d0 + 1, d1 - 1, 1, 4, log, "spruce_planks", "cobblestone", "stone_bricks", "cobblestone", "mossy_cobblestone");
		f.room(w, d0, d1, 6, 10, log, "dark_oak_planks", wall);   // 튀어나온 위층
		for (int a = -w; a <= w; a++) for (int d = d0; d <= d1; d++) if (Math.abs(a) == w || d == d0 || d == d1) { f.b(a, 5, d, log + (Math.abs(a) == w ? "[axis=d]" : "[axis=w]")); f.b(a, 10, d, log + (Math.abs(a) == w ? "[axis=d]" : "[axis=w]")); }
		for (int s = -1; s <= 1; s += 2) { for (int y = 6; y <= 9; y++) { f.b(s * w, y, 0, log); if (w > 3) f.b(s * 2, y, d1, log); }
			for (int d = -2; d <= 2; d += 4) if (d > d0 && d < d1) { f.b(s * w, 7, d, "yellow_stained_glass_pane"); f.b(s * w, 8, d, "yellow_stained_glass_pane"); f.b(s * (w - 1), 2, d, "glass_pane"); f.b(s * (w - 1), 3, d, "glass_pane"); }
			f.b(s * (w - 1), 4, d1, "lantern[hanging=true]"); if (w > 3) { f.b(s * 3, 2, d1 - 1, "yellow_stained_glass_pane"); f.b(s * 3, 7, d1, "yellow_stained_glass_pane"); f.b(s * 3, 8, d1, "yellow_stained_glass_pane"); } }
		f.b(0, 7, d1, "yellow_stained_glass_pane"); f.b(0, 8, d1, "yellow_stained_glass_pane"); f.b(-1, 7, d1, "yellow_stained_glass_pane"); f.b(1, 7, d1, "yellow_stained_glass_pane");
		f.gable(w + 1, d0 - 1, d1 + 1, 11, w > 3 ? 2 : 2, roof, full, wall[0]); f.b(0, 13, d1, "yellow_stained_glass"); f.b(0, 12, d1, log + "[axis=w]");
		f.door(0, 1, d1 - 1, "dark_oak"); f.live(w - 1, d0 + 1, 1, 4, pick(v, "orange", "red", "yellow"), "spruce", "lantern"); f.b(-w + 2, 5, d0 + 2, "air"); for (int y = 1; y <= 5; y++) f.b(-w + 2, y, d0 + 2, "ladder[facing=front]"); f.b(1, 9, -1, "lantern"); f.b(1, 10, -1, "dark_oak_planks"); f.b(1, 9, -1, "lantern[hanging=true]");
		int ch = 11 + w * 2 + 2; for (int y = 1; y <= ch; y++) f.b(w + (y < 6 ? 0 : 1), y, d0 + 2, "bricks"); for (int y = 1; y < 7; y++) f.b(w + 1, y, d0 + 2, "bricks"); f.b(w + 1, ch + 1, d0 + 2, "campfire[signal_fire=true]");
		for (int d = d1; d <= hw; d++) f.b(0, 0, d, "mud_bricks");
		for (int s = -1; s <= 1; s += 2) { f.b(s * 2, 1, d1 + 1, pick(v + s, "hay_block", "barrel", "pumpkin", "jack_o_lantern[facing=front]")); f.b(s * 3, 1, d1 + 1, pick(v + s + 1, "pumpkin", "barrel", "hay_block")); for (int a = 2; a <= hw; a++) f.b(s * a, 1, hw, a == 2 || a == hw ? "dark_oak_log" : "dark_oak_fence"); }
	}
	/** 자정: 좁고 높은 집, 뾰족 지붕과 보랏빛 긴 창 */
	private void gothic(F f, int hw, int v) {
		String[][] ws = {{"polished_blackstone_bricks", "polished_blackstone_bricks", "cracked_polished_blackstone_bricks"}, {"deepslate_bricks", "deepslate_tiles"}, {"blue_terracotta", "deepslate_bricks"}}; String[] wall = ws[v % 3]; String roof = pick(v >> 3, "purpur", "deepslate_tile", "purpur", "dark_prismarine"), full = roof.equals("purpur") ? "purpur_block" : roof.equals("dark_prismarine") ? "dark_prismarine" : "deepslate_tiles", post = "polished_blackstone";
		int w = Math.max(3, hw - 2), d0 = -hw + 1, d1 = hw - 3, top = 10 + v % 4;
		f.room(w, d0, d1, 1, top, post, "dark_oak_planks", wall); for (int a = -w + 1; a < w; a++) for (int d = d0 + 1; d < d1; d++) f.b(a, 6, d, "dark_oak_planks");
		String gl = pick(v >> 5, "purple", "magenta", "blue") + "_stained_glass";
		for (int s = -1; s <= 1; s += 2) for (int d = d0 + 2; d <= d1 - 2; d += 2) for (int fl = 0; fl < 2; fl++) { int y = 2 + fl * 5; for (int k = 0; k < 3; k++) f.b(s * w, y + k, d, gl); }
		for (int y = 7; y <= top - 1; y++) for (int a = -1; a <= 1; a++) if (y < top - 1 || a == 0) f.b(a, y, d1, y == 7 ? "polished_blackstone_brick_slab" : gl);   // 장미창
		for (int a = -w; a <= w; a += w) for (int d = d0; d <= d1; d += d1 - d0) for (int y = top + 1; y <= top + 4; y++) if (a != 0) f.b(a > 0 ? a + 1 : a - 1, y - 1, d, y == top + 4 ? "amethyst_cluster" : "polished_blackstone_brick_wall");
		f.gable(w + 1, d0 - 1, d1 + 1, top + 1, 2, roof, full, wall[0]); int peak = top + 1 + (w + 1) * 2; f.b(0, peak, d1 + 1, "polished_blackstone_wall"); f.b(0, peak + 1, d1 + 1, "end_rod"); f.b(0, top + 3, d1, "pearlescent_froglight");
		f.door(0, 1, d1, "dark_oak"); for (int s = -1; s <= 1; s += 2) { f.b(s, 1, d1, post); f.b(s, 2, d1, post); f.b(s, 3, d1 + 1, "polished_blackstone_stairs[facing=" + (s > 0 ? "left" : "right") + "]"); f.b(s * 2, 1, d1 + 1, "polished_blackstone_brick_wall"); f.b(s * 2, 2, d1 + 1, "soul_lantern"); } f.b(0, 3, d1, "chiseled_polished_blackstone"); f.b(0, 4, d1 + 1, "polished_blackstone_slab");
		f.live(w, d0, 1, 5, pick(v, "purple", "black", "blue"), "dark_oak", "soul_lantern"); f.b(-w + 1, 6, d0 + 2, "air"); f.b(-w + 1, 2, d0 + 2, "air"); for (int y = 1; y <= 6; y++) f.b(-w + 1, y, d0 + 1, "ladder[facing=front]"); f.b(-w + 1, 6, d0 + 1, "ladder[facing=front]"); f.b(0, top, 0, "dark_oak_planks"); f.b(0, top - 1, 0, "soul_lantern[hanging=true]");
		for (int d = d1 + 1; d <= hw + 1; d++) f.b(0, 0, d, "polished_blackstone");
		for (int s = -1; s <= 1; s += 2) for (int a = 2; a <= hw; a++) f.b(s * a, 1, hw, a == 2 || a == hw ? "polished_blackstone_brick_wall" : "iron_bars");
	}

	// ================================================================ 새벽의 상징: 물 위로 떠오르는 해
	private void sunrise() {
		int cd = -36; for (int a = -22; a <= 22; a++) for (int d = cd - 17; d <= cd + 17; d++) { double q = Math.hypot(a / 21.0, (d - cd) / 16.0); if (q > 1.03) continue; hold(a, d, 0); boolean e = q > .93;
			p(a, -2, d, "smooth_quartz"); p(a, -1, d, e ? "smooth_quartz" : h(a, 1, d) % 9 == 0 ? "sea_lantern" : "pink_concrete"); p(a, 0, d, e ? "smooth_quartz" : "water"); if (e && h(a, 2, d) % 4 != 0) p(a, 1, d, "smooth_quartz_slab"); }
		int sd = cd - 5, sy = 7;
		for (int a = -27; a <= 27; a++) for (int y = -1; y <= 38; y++) {
			double q = Math.hypot(a, y - sy), w = Math.toDegrees(Math.atan2(y - sy, a)); String s = null;
			if (q <= 15) s = q > 13.8 ? "gold_block" : q > 12.6 ? "orange_stained_glass" : Math.abs(q - 8.4) < .7 ? "gold_block" : q < 3 ? "sea_lantern" : (h(a, y, 3) % 4 == 0) ? "ochre_froglight" : q < 8 ? "yellow_stained_glass" : "orange_stained_glass";
			else if (y > sy - 4 && q < 27) { double e = Math.abs(Math.IEEEremainder(w, 20)); boolean lng = Math.floorMod(ri(w / 20), 2) == 0; double len = lng ? 26.5 : 21.5; if (q > 16.6 && q < len && e * Math.PI / 180 * q < 1.9 * (1 - (q - 16.6) / (len - 15.6))) s = q < 19 ? "gold_block" : lng ? "pink_concrete" : "yellow_concrete"; }
			if (s != null) { p(a, y, sd, s); if (q <= 15) p(a, y, sd - 1, q > 13.8 || Math.abs(q - 8.4) < .7 ? "gold_block" : "ochre_froglight"); }
		}
		for (int i = -4; i <= 4; i++) {   // 뒤를 두른 기둥
			double w = Math.toRadians(-90 + i * 19); int a = ri(Math.cos(w) * 23), d = cd + 2 + ri(Math.sin(w) * 19); if (r(a, d) > 61) continue; hold(a, d, 2);
			ring(a, d, 0, -1, 2.3, "smooth_quartz"); for (int y = 1; y <= 13 - Math.abs(i); y++) ring(a, d, y, -1, 1.2, "quartz_pillar"); ring(a, d, 14 - Math.abs(i), -1, 2.3, "gold_block"); dome(x(a, d), 15 - Math.abs(i), z(a, d), 1.8, 2, "pink_concrete");
		}
		for (int s = -1; s <= 1; s += 2) {   // 새벽 종탑 둘
			int a = s * 25, d = cd + 11, X = x(a, d), Z = z(a, d); hold(a, d, 5);
			tube(X, 1, 24, Z, 4.4, "smooth_quartz", "calcite", "white_concrete"); disc(X, 0, Z, 5.2, "smooth_quartz"); for (int y : new int[]{8, 16, 24}) hoop(X, y, Z, 3.4, 5, y == 24 ? "gold_block" : "pink_terracotta");
			for (int i = 0; i < 6; i++) for (int y = 4; y <= 20; y += 8) { double w = i * Math.PI / 3; for (int k = 0; k < 3; k++) set(ri(X + Math.cos(w) * 4), y + k, ri(Z + Math.sin(w) * 4), "pink_stained_glass"); }
			disc(X, 25, Z, 4.6, "smooth_quartz"); for (int i = 0; i < 6; i++) { double w = i * Math.PI / 3; col(ri(X + Math.cos(w) * 3.6), 26, 30, ri(Z + Math.sin(w) * 3.6), "quartz_pillar"); } set(X, 30, Z, "iron_chain"); set(X, 29, Z, "gold_block"); hoop(X, 28, Z, -1, 1.4, "gold_block"); disc(X, 31, Z, 4.8, "smooth_quartz"); hoop(X, 32, Z, 3, 4.8, "gold_block"); dome(X, 32, Z, 4.2, 6, "pink_concrete", "cherry_planks"); col(X, 39, 41, Z, "gold_block"); set(X, 42, Z, "end_rod");
			int[] in = {x(a, d + 4), z(a, d + 4)}; for (int y = 1; y <= 3; y++) set(in[0], y, in[1], "air"); set(X, 1, Z, "sea_lantern");
		}
	}

	// ================================================================ 황혼의 상징: 등불 단 큰 단풍나무
	private static final String[] FIRE = {"ew:ember_leaves", "ew:ember_leaves", "orange_wool", "ew:ember_leaves", "red_wool", "ew:radiant_leaves"};
	private void maple() {
		int cd = -34, X = x(0, cd), Z = z(0, cd); for (int a = -17; a <= 17; a++) for (int d = -17; d <= 17; d++) if (r(a, d) <= 17) { hold(a, cd + d, 0); if (r(a, d) > 15.6) { p(a, 1, cd + d, "mossy_cobblestone_slab"); p(a, 0, cd + d, "mossy_cobblestone"); } else if (h(a, 5, d) % 3 == 0) p(a, 0, cd + d, "podzol"); }
		for (int i = 0; i < 9; i++) { double w = i * .698 + .2; line(X + Math.cos(w) * 3, 5, Z + Math.sin(w) * 3, X + Math.cos(w) * (9 + i % 3 * 2), 0, Z + Math.sin(w) * (9 + i % 3 * 2), 1.5, "dark_oak_wood", "spruce_wood"); }
		for (int y = 0; y <= 38; y++) { double rr = 5.2 - y * .085 + (y < 6 ? (6 - y) * .35 : 0), ox = Math.sin(y * .1) * 1.6; ball(X + ox, y, Z, rr, 1, "dark_oak_wood", "dark_oak_wood", "spruce_wood"); }
		java.util.List<double[]> tips = new java.util.ArrayList<>();
		for (int i = 0; i < 11; i++) { double w = i * 2.4, y0 = 18 + i * 1.7, len = 15 - i * .55, y1 = y0 + 6 + i % 3 * 2; double ex = X + Math.cos(w) * len, ez = Z + Math.sin(w) * len; line(X, y0, Z, ex, y1, ez, 1.35, "dark_oak_wood", "spruce_wood"); tips.add(new double[]{ex, y1, ez}); }
		tips.add(new double[]{X, 42, Z});
		for (double[] e : tips) { for (int k = 0; k < 4; k++) { double w = k * 1.7 + e[0]; puff(e[0] + Math.cos(w) * 4, e[1] + 1 + k % 2 * 2, e[2] + Math.sin(w) * 4, 5.6, 3.8, FIRE); } puff(e[0], e[1] + 3.5, e[2], 6, 4, FIRE); }
		for (int i = 0; i < 70; i++) { double w = i * 2.399, q = 5 + Math.sqrt(i / 70.0) * 15; int a = ri(X + Math.cos(w) * q), b = ri(Z + Math.sin(w) * q), y = 14; while (y < 44 && empty(a, y, b)) y++; if (y >= 44 || y < 16) continue; int n = 2 + i % 4; for (int k = 1; k <= n; k++) soft(a, y - k, b, k == n ? "lantern[hanging=true]" : "iron_chain"); }   // 늘어뜨린 등불
		// 나무를 감는 계단과 전망대
		for (int i = 0; i < 90; i++) { double w = i * .16, y = 1 + i * .2, rr = 6.6 - y * .05; for (double q = rr - 1; q <= rr + 1.4; q += .5) { int a = ri(X + Math.cos(w) * q), b = ri(Z + Math.sin(w) * q); set(a, (int) y, b, "spruce_slab" + (y % 1 < .5 ? "[type=bottom]" : "[type=top]")); for (int u = 1; u <= 3; u++) if (!empty(a, (int) y + u, b) && q > rr - .6) set(a, (int) y + u, b, "air"); } if (i % 6 == 3) { int a = ri(X + Math.cos(w) * (rr + 1.9)), b = ri(Z + Math.sin(w) * (rr + 1.9)); set(a, (int) y + 1, b, "spruce_fence"); set(a, (int) y, b, "spruce_planks"); } }
		for (int a = -10; a <= 10; a++) for (int b = -10; b <= 10; b++) { double q = r(a, b); if (q > 10 || q < 3.6) continue; double w = Math.toDegrees(Math.atan2(b, a)); boolean hole = q < 8.2 && Math.abs(Math.IEEEremainder(w - Math.toDegrees(14.2), 360)) < 48; if (!hole) set(X + a, 19, Z + b, q > 9 ? "stripped_dark_oak_wood" : "spruce_planks"); for (int u = 20; u <= 22; u++) if (!empty(X + a, u, Z + b) && q > 5.5) set(X + a, u, Z + b, "air"); if (q > 9) set(X + a, 20, Z + b, h(a, 1, b) % 7 == 0 ? "jack_o_lantern" : "spruce_fence"); }
	}
	private void windmill(int a, int d) {
		int X = x(a, d), Z = z(a, d); hold(a, d, 7);
		for (int y = 0; y <= 20; y++) { double rr = 6 - y * .11; hoop(X, y, Z, rr - 1.2, rr, y < 4 ? "cobblestone" : y % 7 == 0 ? "stripped_dark_oak_wood" : "white_terracotta"); if (y > 0) disc(X, y, Z, rr - 1.2, "air"); } disc(X, 0, Z, 6, "spruce_planks"); disc(X, 7, Z, 4, "spruce_planks"); disc(X, 14, Z, 3.4, "spruce_planks"); hoop(X, 21, Z, 2, 5.2, "stripped_dark_oak_wood"); cone(X, 22, Z, 5.2, 8, "acacia_planks", "mangrove_planks");
		F f = frame(a, d, 6, -a, 0); for (int y = 1; y <= 3; y++) for (int u = -1; u <= 1; u++) f.b(u, y, 5, Math.abs(u) == 1 || y == 3 ? "stripped_dark_oak_log" : "air"); f.b(0, 1, 6, "air"); f.b(0, 2, 6, "air"); f.b(0, 0, 6, "mud_bricks");
		f.b(0, 17, 4, "stripped_dark_oak_log[axis=d]"); f.b(0, 17, 5, "stripped_dark_oak_log[axis=d]"); f.b(0, 17, 6, "waxed_cut_copper");
		for (int i = 0; i < 4; i++) { double w = i * Math.PI / 2 + .4; for (double q = 1; q <= 13; q += .4) { double u = Math.cos(w) * q, v = Math.sin(w) * q; f.b(ri(u), 17 + ri(v), 6, "stripped_dark_oak_wood"); if (q > 3) for (double o = .7; o <= 3; o += .5) f.b(ri(u - Math.sin(w) * o), 17 + ri(v + Math.cos(w) * o), 6, ((int) q + (int) o) % 4 == 0 ? "orange_wool" : "white_wool"); } }
		for (int y : new int[]{3, 10}) for (int s = -1; s <= 1; s += 2) f.b(s * (y < 5 ? 5 : 4), y, 0, "yellow_stained_glass"); f.b(0, 6, 0, "lantern[hanging=true]"); f.b(-2, 1, -2, "hay_block"); f.b(2, 1, -2, "barrel"); f.b(2, 1, 1, "grindstone[face=floor]");
	}
	private void farm() {
		for (int s = 0; s < 2; s++) { int ca = s == 0 ? -43 : 40, cd = s == 0 ? -24 : 25; if (s == 1) { ca = -42; cd = 26; } if (!isFree(ca, cd, 8)) continue; hold(ca, cd, 8);
			for (int a = -8; a <= 8; a++) for (int d = -7; d <= 7; d++) { boolean e = Math.abs(a) == 8 || Math.abs(d) == 7; if (e) { p(ca + a, 0, cd + d, "coarse_dirt"); p(ca + a, 1, cd + d, Math.abs(a) == 8 && Math.abs(d) == 7 ? "dark_oak_log" : Math.abs(a) <= 0 ? "air" : "dark_oak_fence"); } else if (a % 5 == 0) p(ca + a, 0, cd + d, "water"); else { p(ca + a, 0, cd + d, "farmland[moisture=7]"); p(ca + a, 1, cd + d, a < 0 ? "wheat[age=7]" : a % 3 == 0 ? "pumpkin" : "carrots[age=7]"); } }
			scarecrow(ca, cd, 0); }
	}
	private void scarecrow(int a, int d, int y) { p(a, y, d, "coarse_dirt"); p(a, y + 1, d, "dark_oak_fence"); p(a, y + 2, d, "hay_block"); p(a - 1, y + 2, d, "dark_oak_fence"); p(a + 1, y + 2, d, "dark_oak_fence"); p(a, y + 3, d, "carved_pumpkin[facing=" + new String[]{"south", "west", "north", "east"}[m.f] + "]"); }

	// ================================================================ 자정의 상징: 초승달을 인 탑
	private void moonTower() {
		int cd = -36, X = x(0, cd), Z = z(0, cd); for (int a = -17; a <= 17; a++) for (int d = -17; d <= 17; d++) { double q = r(a, d); if (q > 17) continue; hold(a, cd + d, 0); p(a, 0, cd + d, q > 16 ? "purpur_block" : q > 14 ? "polished_blackstone" : pick(h(a, 3, d), "polished_deepslate", "deepslate_tiles", "polished_blackstone")); }
		for (int s = 0; s < 4; s++) { double rr = 12.5 - s * 1.4; disc(X, 1 + s, Z, rr, s % 2 == 0 ? "polished_blackstone_bricks" : "polished_deepslate"); }
		tube(X, 5, 50, Z, 7.4, "polished_blackstone_bricks", "deepslate_bricks", "polished_blackstone_bricks", "polished_blackstone"); disc(X, 4, Z, 6.4, "polished_deepslate");
		for (int y = 5; y <= 50; y++) for (int i = 0; i < 8; i++) { double w = i * Math.PI / 4, o = w + Math.PI / 8; int a = ri(X + Math.cos(w) * 7.9), b = ri(Z + Math.sin(w) * 7.9); set(a, y, b, y % 9 == 0 ? "amethyst_block" : "polished_blackstone"); if (y % 15 > 3 && y % 15 < 13) for (double e = -.12; e <= .13; e += .12) if (y % 15 < 12 || e == 0) set(ri(X + Math.cos(o + e) * 7), y, ri(Z + Math.sin(o + e) * 7), y % 15 == 8 ? "magenta_stained_glass" : "purple_stained_glass"); }
		for (int y : new int[]{19, 34}) { disc(X, y, Z, 6.6, "dark_oak_planks"); hoop(X, y, Z, 6.6, 8.6, "purpur_block"); }
		for (int i = 0; i < 8; i++) {   // 공중 버팀벽과 작은 첨탑
			double w = i * Math.PI / 4; int a = ri(X + Math.cos(w) * 13.5), b = ri(Z + Math.sin(w) * 13.5); if (i == 6 && m.f == 0) { }
			for (int y = 1; y <= 17; y++) for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) if (Math.abs(u) + Math.abs(v) < 2 || y < 5) set(a + u, y, b + v, y % 6 == 0 ? "purpur_block" : "polished_blackstone_bricks"); cone(a, 18, b, 1.8, 6, "purpur_block"); set(a, 24, b, "end_rod");
			line(a, 15, b, X + Math.cos(w) * 7.5, 26, Z + Math.sin(w) * 7.5, .5, "polished_blackstone"); line(a, 14, b, X + Math.cos(w) * 7.5, 25, Z + Math.sin(w) * 7.5, .5, "polished_blackstone_bricks");
		}
		for (int k = 0; k < 3; k++) hoop(X, 51 + k, Z, 6 - k, 9 + k, k == 1 ? "amethyst_block" : "polished_blackstone_bricks"); disc(X, 51, Z, 9, "polished_blackstone"); hoop(X, 54, Z, 10, 11.4, "polished_blackstone_brick_wall"); disc(X, 53, Z, 10.8, "polished_deepslate");
		for (int i = 0; i < 8; i++) { double w = i * Math.PI / 4 + .39; int a = ri(X + Math.cos(w) * 9.6), b = ri(Z + Math.sin(w) * 9.6); col(a, 54, 58, b, "polished_blackstone_brick_wall"); set(a, 59, b, "soul_lantern"); }
		cone(X, 54, Z, 6.5, 16, "purpur_block", "purpur_block", "purpur_pillar"); col(X, 66, 78, Z, "polished_blackstone");
		for (int a = -17; a <= 17; a++) for (int y = -17; y <= 17; y++) {   // 초승달
			double q = Math.hypot(a, y), in = Math.hypot(a - 5.5, y - 5.5); if (q > 16 || in < 12.6) continue; boolean e = q > 14.9 || in < 13.6; String s = e ? "smooth_quartz" : h(a, y, 9) % 5 == 0 ? "sea_lantern" : "pearlescent_froglight";
			int yy = 90 + y; if (yy > 110) continue; p(a, yy, cd, s); p(a, yy, cd - 1, e ? "smooth_quartz" : "pearlescent_froglight"); if (!e && q < 14) p(a, yy, cd + 1, "white_stained_glass");
		}
		for (int i = 0; i < 9; i++) { int a = h(i, 1, 8) % 11 - 1, y = 86 + h(i, 2, 8) % 14; p(a + 3, y, cd, "sea_lantern"); }   // 달 곁의 별
		for (int y = 1; y <= 9; y++) for (int a = -3; a <= 3; a++) for (int d = 4; d <= 14; d++) { double q = y <= 5 ? Math.abs(a) : r(a, y - 5) ; if (q <= 2.2 && y > Math.max(0, 14 - d - 4)) { if (y > 4 || d > 7) p(a, y, cd + d, "air"); } }
		for (int s = 0; s < 5; s++) for (int a = -3; a <= 3; a++) { for (int y = 1; y <= 4 - s; y++) p(a, y, cd + 9 + s, "polished_blackstone_bricks"); if (4 - s >= 0) for (int y = 5 - s; y <= 9; y++) if (Math.abs(a) <= 2) p(a, y, cd + 9 + s, "air"); if (s < 4) p(a, 4 - s, cd + 10 + s - 1, "polished_blackstone_brick_stairs[facing=back]"); }
		spiral(X, Z, 5, 53, 5.6); set(X, 5, Z, "pearlescent_froglight");
	}
	private void starPond() {
		int ca = 42, cd = -26; if (!isFree(ca, cd, 8)) return; hold(ca, cd, 9);
		for (int a = -9; a <= 9; a++) for (int d = -9; d <= 9; d++) { double q = r(a, d) + SkyLayout.vnoise(a / 3.0, d / 3.0, 4) * 1.5; if (q > 9.6) continue; boolean e = q > 8.2; p(a + ca, 0, cd + d, e ? "polished_blackstone" : "water"); if (!e) { p(a + ca, -1, cd + d, "water"); p(a + ca, -2, cd + d, h(a, 2, d) % 6 == 0 ? "sea_lantern" : h(a, 2, d) % 6 == 1 ? "pearlescent_froglight" : "black_concrete"); } else if (h(a, 4, d) % 5 == 0) p(a + ca, 1, cd + d, "amethyst_cluster"); }
	}

	// ================================================================ 마을 울타리와 문
	private void border() {
		for (int a = -68; a <= 68; a++) for (int d = -68; d <= 68; d++) {
			double q = r(a, d); if (q < 63 || q > 65.4 || Math.abs(a) <= 6 && d > 0) continue; int k = h(a, 13, d), y = gy(a, d); if (y < -70) continue; double deg = Math.toDegrees(Math.atan2(d, a)); boolean post = Math.abs(Math.IEEEremainder(deg, 9)) < 1;
			switch (kind) {
				case EOS -> { p(a, y + 1, d, "smooth_quartz"); if (q > 64.2 || q < 63.6) { } else { p(a, y + 2, d, pick(k, "flowering_azalea_leaves", "cherry_leaves", "azalea_leaves")); if (k % 3 != 0) p(a, y + 3, d, pick(k, "cherry_leaves", "flowering_azalea_leaves")); } if (post) { p(a, y + 2, d, "smooth_quartz"); p(a, y + 3, d, "smooth_quartz"); p(a, y + 4, d, "pink_terracotta"); if (q > 63.6 && q < 64.2) p(a, y + 5, d, "ochre_froglight"); } }
				case HESPERIA -> { p(a, y + 1, d, pick(k, "cobblestone", "mossy_cobblestone", "stone_bricks")); if (q > 63.5 && q < 64.6) for (int i = 2; i <= 3 + k % 2; i++) p(a, y + i, d, i == 3 + k % 2 ? "dark_oak_fence" : "stripped_spruce_log"); if (post && q > 63.5 && q < 64.6) { for (int i = 2; i <= 5; i++) p(a, y + i, d, "dark_oak_log"); p(a, y + 6, d, "jack_o_lantern"); } }
				default -> { p(a, y + 1, d, "polished_blackstone_bricks"); if (q > 63.5 && q < 64.6) for (int i = 2; i <= 4; i++) p(a, y + i, d, i == 2 ? "polished_blackstone_bricks" : "iron_bars"); if (post) { for (int i = 2; i <= 6; i++) p(a, y + i, d, "polished_blackstone"); p(a, y + 7, d, q > 63.6 && q < 64.6 ? "amethyst_block" : "polished_blackstone_slab"); } }
			}
		}
		for (int s = -1; s <= 1; s += 2) {   // 문 기둥
			int a = s * 8, d = 64, X = x(a, d), Z = z(a, d); hold(a, d, 4);
			String[] w = switch (kind) { case EOS -> new String[]{"smooth_quartz", "calcite"}; case HESPERIA -> new String[]{"stone_bricks", "cobblestone", "mossy_stone_bricks"}; default -> new String[]{"polished_blackstone_bricks", "deepslate_bricks"}; };
			tube(X, 0, 15, Z, 3.4, w); disc(X, 15, Z, 3.4, w[0]); hoop(X, 15, Z, 2.4, 4.3, accent()); hoop(X, 7, Z, 2.4, 3.9, curb());
			if (kind == EOS) { dome(X, 16, Z, 3.2, 4, "pink_concrete"); set(X, 21, Z, "gold_block"); set(X, 22, Z, "end_rod"); } else { cone(X, 16, Z, 4.2, kind == NYX ? 13 : 8, kind == NYX ? new String[]{"purpur_block"} : new String[]{"acacia_planks", "mangrove_planks"}); set(X, kind == NYX ? 29 : 24, Z, "end_rod"); }
		}
		for (int a = -5; a <= 5; a++) for (int y = 8; y <= 15; y++) { double q = r(a, (y - 7) * .9); for (int d = 63; d <= 65; d++) if (q > 4.8 && y <= 13 || y == 13 || y == 14 && d == 64) p(a, y, d, y == 13 ? accent() : y == 14 ? curb() : t("smooth_quartz", "stripped_dark_oak_wood", "polished_blackstone_bricks")); }
		p(0, 15, 64, accent()); p(0, 16, 64, t("ochre_froglight", "jack_o_lantern", "pearlescent_froglight")); p(0, 17, 64, t("end_rod", "lightning_rod", "amethyst_cluster"));
	}

	// ================================================================ 들판 (몬스터가 사는 곳)
	private void wild() {
		java.util.Random rn = new java.util.Random(77 + kind); java.util.List<int[]> spots = new java.util.ArrayList<>();
		for (int i = 0; i < 5000 && spots.size() < 92; i++) {
			double w = rn.nextDouble() * Math.PI * 2, q = 72 + rn.nextDouble() * 38; int a = ri(Math.cos(w) * q), d = ri(Math.sin(w) * q), n = spots.size(); double need = n < 8 ? 17 : n < 22 ? 10 : 7;
			if (gy(a, d) < -70 || Math.abs(a) < (n < 8 ? 13 : 8) && d > 0 || n < 8 && q < 80 || spots.stream().anyMatch(s -> r(s[0] - a, s[1] - d) < Math.max(need, s[2]))) continue; spots.add(new int[]{a, d, n < 8 ? 15 : n < 22 ? 8 : 6});
		}
		for (int i = 0; i < spots.size(); i++) { int a = spots.get(i)[0], d = spots.get(i)[1], y = gy(a, d);
			if (i < 8) switch (kind) { case EOS -> { if (i % 2 == 0) blossom(a, y, d, i); else arch(a, y, d, i); } case HESPERIA -> { if (i % 2 == 0) bigMaple(a, y, d, i); else cart(a, y, d, i); } default -> { if (i % 2 == 0) crater(a, y, d); else spikes(a, y, d, i); } }
			else if (i < 22) shard(a, y, d, 4 + i % 5, i);
			else if (i < 74) tree(a, y, d, i);
			else small(a, y, d, i);
		}
		for (int x = -128; x < 128; x++) for (int z = -128; z < 128; z++) { double q = r(x, z); int y = g(x, z); if (y < -70 || q < 16) continue; BlockState b = get(x, y, z); if (b == null || !empty(x, y + 1, z)) continue; String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath(); if (!id.contains("grass") && !id.equals("podzol") || id.equals("short_grass")) continue; int k = h(x, 21, z) % 100, f = q < 66 ? 2 : 1;
			switch (kind) { case EOS -> { if (k < 16 * f) set(x, y + 1, z, "pink_petals[flower_amount=" + (1 + k % 4) + "]"); else if (k < 40) set(x, y + 1, z, pick(k + x, "short_grass", "pink_tulip", "white_tulip", "allium", "short_grass")); } case HESPERIA -> { if (k < 22 * f) set(x, y + 1, z, "leaf_litter[segment_amount=" + (1 + k % 4) + "]"); else if (k < 38) set(x, y + 1, z, pick(k + x, "short_grass", "orange_tulip", "dandelion", "fern")); else if (k == 40) set(x, y + 1, z, "pumpkin"); }
				default -> { if (k < 9) set(x, y + 1, z, "short_grass"); else if (k < 13) set(x, y + 1, z, pick(k + x, "open_eyeblossom", "blue_orchid", "allium")); else if (k < 15) set(x, y + 1, z, "pale_moss_carpet"); } }
		}
	}
	private void shard(int a, int y, int d, int tall, int seed) {
		int X = x(a, d), Z = z(a, d); String[] c = switch (kind) { case EOS -> new String[]{"pink_stained_glass", "magenta_stained_glass", "ochre_froglight"}; case HESPERIA -> new String[]{"orange_stained_glass", "yellow_stained_glass", "shroomlight"}; default -> new String[]{"purple_stained_glass", "blue_stained_glass", "pearlescent_froglight"}; };
		for (int i = 0; i < 5; i++) { double w = i * 1.256 + seed; int hh = i == 0 ? tall : tall / 2 + h(seed, i, 1) % 3; for (double t = -1; t <= hh; t += .5) { double rr = (i == 0 ? 1.7 : 1.1) * (1 - t / (hh + 1.5)), o = i == 0 ? 0 : 1.4 + t * .5; ball(X + Math.cos(w) * o, y + t, Z + Math.sin(w) * o, Math.max(.55, rr), Math.max(.55, rr), t < hh * .3 ? c[2] : c[0], c[0], c[1]); } }
		for (int i = 0; i < 8; i++) { int u = X + h(seed, i, 5) % 7 - 3, v = Z + h(seed, i, 6) % 7 - 3; if (g(u, v) > -70) ore(u, g(u, v), v); }
	}
	private void tree(int a, int y, int d, int i) {
		int X = x(a, d), Z = z(a, d);
		switch (kind) {
			case EOS -> tree2(X, y, Z, 5 + i % 3, 3.6 + i % 3 * .5, "cherry_log", i % 3 == 0 ? new String[]{"ew:blossom_leaves", "cherry_leaves"} : new String[]{"cherry_leaves", "cherry_leaves", "flowering_azalea_leaves"});
			case HESPERIA -> tree2(X, y, Z, 6 + i % 4, 3.6 + i % 3 * .5, i % 2 == 0 ? "dark_oak_log" : "spruce_log", i % 3 == 0 ? new String[]{"ew:radiant_leaves", "ew:ember_leaves"} : FIRE);
			default -> { if (i % 3 == 0) { col(X, y + 1, y + 8, Z, "ew:shadow_log"); for (int k = 0; k < 5; k++) { double w = k * 1.3 + i; line(X, y + 4 + k, Z, X + Math.cos(w) * 3.5, y + 7 + k, Z + Math.sin(w) * 3.5, .5, "ew:shadow_log"); } soft(X + 2, y + 5, Z, "soul_lantern"); } else tree2(X, y, Z, 6 + i % 4, 3.4 + i % 3 * .5, "ew:shadow_log", "ew:shadow_leaves", "ew:shadow_leaves", "ew:shadow_leaves", "purple_stained_glass"); }
		}
	}
	private void small(int a, int y, int d, int i) {
		int X = x(a, d), Z = z(a, d);
		switch (kind) {
			case EOS -> { double cy = y + 11 + i % 5 * 3; for (int k = 0; k < 4; k++) puff(X + k * 2.6 - 4, cy + (k % 2) * .8, Z + h(i, k, 1) % 3 - 1, 2.8, 1.7, "white_wool", "white_stained_glass", "white_wool", "pink_wool"); }   // 낮게 뜬 새벽 구름
			case HESPERIA -> { if (i % 2 == 0) { for (int k = 0; k < 3; k++) p(a + k % 2, y + 1 + k / 2, d + k, "hay_block"); p(a - 1, y + 1, d, "pumpkin"); } else scarecrow(a, d, y); }
			default -> { p(a, y + 1, d, "stone_brick_stairs[facing=back]"); p(a, y + 2, d - 1, "chiseled_stone_bricks"); p(a, y + 1, d - 1, "mossy_stone_bricks"); p(a, y, d + 1, "podzol"); p(a, y, d + 2, "podzol"); if (i % 3 == 0) p(a + 1, y + 1, d, "soul_lantern"); }
		}
	}
	/** 사람보다 훨씬 큰 꽃 */
	private void blossom(int a, int y, int d, int seed) {
		int X = x(a, d), Z = z(a, d), t = 13 + seed % 3 * 3; String pe = seed % 4 == 0 ? "pink_concrete" : "magenta_terracotta", pe2 = seed % 4 == 0 ? "pink_terracotta" : "pink_concrete";
		for (int k = 0; k <= t; k++) { double o = Math.sin(k * .16) * 1.6; ball(X + o, y + k, Z, 1, 1, "lime_terracotta", "green_terracotta"); } double ox = X + Math.sin(t * .16) * 1.6;
		for (int k = 0; k < 7; k++) { double w = k * Math.PI * 2 / 7; for (double q = 1; q <= 7; q += .5) { double e = 1.9 * Math.sin(Math.PI * Math.min(1, q / 7.6)) + .4; ball(ox + Math.cos(w) * q, y + t + 1 + 2.6 * Math.sin(q / 7 * 2.2) - (q > 5 ? (q - 5) * .7 : 0), Z + Math.sin(w) * q, e, .8, q < 3 ? "yellow_terracotta" : pe, pe, pe2); } } ball(ox, y + t + 2, Z, 1.9, 1.5, "ochre_froglight", "yellow_concrete");
		for (int s = -1; s <= 1; s += 2) for (double q = 0; q <= 5; q += .5) ball(X + s * q, y + 4 + Math.sin(q / 5 * Math.PI) * 2, Z + q * .3, 1.1, .7, "lime_terracotta");
	}
	private void arch(int a, int y, int d, int seed) {
		for (int s = -1; s <= 1; s += 2) for (int k = -1; k <= 10; k++) for (int u = 0; u < 2; u++) for (int v = 0; v < 2; v++) p(a + s * 6 + u, y + k, d + v, k == 10 ? "gold_block" : "quartz_bricks"); for (double w = 0; w <= Math.PI * (seed % 4 == 1 ? 1 : .68); w += .06) for (int v = 0; v < 2; v++) for (double q = 5.6; q <= 7.4; q += .6) p(a + .5 + Math.cos(w) * q, y + 10 + ri(Math.sin(w) * q), d + v, "smooth_quartz");
		for (int k = 0; k < 9; k++) { int u = a + h(seed, k, 1) % 13 - 6, v = d + h(seed, k, 2) % 9 - 4; if (gy(u, v) > -70) p(u, gy(u, v) + 1, v, pick(k, "quartz_pillar", "smooth_quartz_slab", "calcite")); } p(a, y + 1, d, "barrel");
	}
	private void bigMaple(int a, int y, int d, int seed) {
		int X = x(a, d), Z = z(a, d), t = 13 + seed % 3 * 2; for (int k = -1; k <= t; k++) ball(X, y + k, Z, 1.9 - k * .05, .9, "dark_oak_wood", "spruce_wood"); for (int i = 0; i < 6; i++) { double w = i * 1.05 + seed; double ex = X + Math.cos(w) * 6, ez = Z + Math.sin(w) * 6, ey = y + t + i % 3; line(X, y + t - 5, Z, ex, ey, ez, .8, "dark_oak_wood"); puff(ex, ey + 1.5, ez, 4.2, 2.8, FIRE); } puff(X, y + t + 4, Z, 5.4, 3.4, FIRE);
	}
	private void cart(int a, int y, int d, int seed) {
		for (int u = -3; u <= 3; u++) for (int v = -1; v <= 1; v++) { p(a + u, y + 2, d + v, "spruce_planks"); if (Math.abs(v) == 1 || Math.abs(u) == 3) p(a + u, y + 3, d + v, "spruce_fence"); else p(a + u, y + 3, d + v, pick(u + seed, "hay_block", "pumpkin", "barrel")); } for (int s = -1; s <= 1; s += 2) for (int v = -2; v <= 2; v += 4) for (int i = -1; i <= 1; i++) for (int j = 0; j <= 2; j++) if (Math.abs(i) + Math.abs(j - 1) <= 1) p(a + s * 2 + i, y + 1 + j, d + v, i == 0 && j == 1 ? "waxed_copper_block" : "stripped_dark_oak_wood"); p(a + 4, y + 2, d, "spruce_fence"); p(a + 5, y + 1, d, "spruce_fence"); p(a - 4, y + 1, d + 2, "lantern");
	}
	/** 별이 떨어진 자리 */
	private void crater(int a, int y, int d) {
		for (int u = -8; u <= 8; u++) for (int v = -8; v <= 8; v++) { double q = r(u, v); if (q > 8) continue; int gg = gy(a + u, d + v); if (gg < -70) continue; int to = ri(gg + (q < 6 ? -(6 - q) * .8 : (1 - Math.abs(q - 7)) * 1.6)); for (int k = gg; k > to; k--) p(a + u, k, d + v, "air"); for (int k = Math.min(gg, to); k <= to; k++) p(a + u, k, d + v, pick(h(u, k, v), "obsidian", "crying_obsidian", "blackstone", "blackstone")); }
		ball(x(a, d), y - 2, z(a, d), 2.4, 2.2, "sea_lantern", "pearlescent_froglight", "amethyst_block"); for (int i = 0; i < 6; i++) ore(x(a + h(i, 1, a) % 5 - 2, d + h(i, 2, a) % 5 - 2), y - 3, z(a + h(i, 1, a) % 5 - 2, d + h(i, 2, a) % 5 - 2));
	}
	private void spikes(int a, int y, int d, int seed) { for (int i = 0; i < 7; i++) { double w = i * .9 + seed, q = i == 0 ? 0 : 3 + i % 3; int hh = i == 0 ? 17 : 6 + h(seed, i, 2) % 7; for (double t = -2; t <= hh; t += .5) { double rr = (i == 0 ? 2.6 : 1.6) * (1 - t / (hh + 1)); ball(x(a, d) + Math.cos(w) * (q + t * .22), y + t, z(a, d) + Math.sin(w) * (q + t * .22), Math.max(.5, rr), .8, "obsidian", "blackstone", "crying_obsidian", "obsidian"); } } }

	// ================================================================ 크로노스로 이어진 다리
	static final int B0 = 104, B1 = DIST - 184;
	private void bridge() {
		int[] c = spot(kind, 0, B1); double y0 = gy(0, B0), y1 = center.applyAsInt(AT[kind][0] + c[0], AT[kind][2] + c[1]) - AT[kind][1], top = 0;
		String deck = t("smooth_quartz", "spruce_planks", "polished_deepslate"), slab = t("smooth_quartz_slab", "spruce_slab", "polished_deepslate_slab"), rail = t("waxed_oxidized_cut_copper", "waxed_cut_copper", "waxed_weathered_cut_copper");
		for (int d = B0; d <= B1 + 1; d++) {
			double t = Math.min(1, (d - B0) / (double) (B1 - B0)), y = y0 + (y1 - y0) * t + 5 * Math.sin(Math.PI * t); int h2 = ri(y * 2), f = Math.floorDiv(h2, 2); boolean half = Math.floorMod(h2, 2) == 1;
			for (int a = -5; a <= 5; a++) {
				int q = Math.abs(a); for (int k = 1; k <= 9; k++) if (q <= 4 && !empty(x(a, d), f + k, z(a, d))) p(a, f + k, d, "air");
				p(a, f, d, q == 5 ? "waxed_cut_copper" : q == 4 ? rail : q == 0 && d % 6 == 0 ? "gold_block" : pick(h(a, 3, d), deck, deck, road(h(a, 4, d)))); p(a, f - 1, d, q == 5 ? "gold_block" : "waxed_cut_copper"); if (q <= 3) p(a, f - 2, d, "waxed_oxidized_cut_copper");
				if (half && q <= 4) p(a, f + 1, d, slab); if (q == 5) { p(a, f + 1, d, rail); p(a, f + 2, d, "waxed_copper_grate"); if (half) p(a, f + 2, d, rail); }
			}
			if ((d - B0) % 13 == 6) for (int s = -1; s <= 1; s += 2) { for (int k = 1; k <= 5; k++) p(s * 5, f + k, d, k == 5 ? "gold_block" : "polished_deepslate"); p(s * 5, f + 6, d, t("ochre_froglight", "shroomlight", "pearlescent_froglight")); p(s * 5, f + 7, d, "waxed_cut_copper_slab"); int X = x(s * 6, d), Z = z(s * 6, d); gear(X, f - 3, Z, m.f % 2 == 0 ? 'x' : 'z', 4, 1, "gold_block", "waxed_cut_copper", "sea_lantern", true); }
			if (d > B0 + 6 && d < B1 - 6) { double u = Math.abs((d - B0) % 26 - 13) / 13.0; for (int k = 3; k <= 3 + ri(7 * u * u); k++) for (int s = -1; s <= 1; s += 2) p(s * 3, f - k, d, k % 4 == 0 ? "gold_block" : "waxed_exposed_cut_copper"); }
		}
	}
}
