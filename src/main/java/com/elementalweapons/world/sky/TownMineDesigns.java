package com.elementalweapons.world.sky;

import java.util.List;

/** 일곱 마을의 땅속 광산과 기술 장치 설계도. 광산마다 들어가는 방법·굴 모양·재료가 모두 다름 */
final class TownMineDesigns {
	private TownMineDesigns() {}

	static MineKit of(TownModel m) {
		return switch (m.rg) { case 0 -> new Roots(m); case 1 -> new Sea(m); case 2 -> new Volt(m); case 3 -> new Gale(m); case 4 -> new Magma(m); case 5 -> new Sun(m); default -> new Crypt(m); };
	}

	private abstract static class Kit extends MineKit {
		Kit(TownModel m) { super(m); }
		@Override void design(List<int[]> keep, List<int[]> gone) {}
		double A, R0; int y0;
		void face(Lot l) { A = Math.atan2(l.z(), l.x()); R0 = r(l.x(), l.z()); y0 = g(l.x(), l.z()); }
		/** 중심에서 q, 입구 방향에서 옆으로 t */
		double X(double q, double t) { return Math.cos(A) * q - Math.sin(A) * t; }
		double Z(double q, double t) { return Math.sin(A) * q + Math.cos(A) * t; }
	}

	// =====================================================================
	/** 꽃의 숲 — 세계수 뿌리 광산: 속 빈 그루터기로 내려가면 세계수 뿌리가 늘어진 이끼 동굴 */
	private static final class Roots extends Kit {
		Roots(TownModel m) { super(m); }
		static final String LOG = "ew:blossom_log";
		static final String[] LEAF = {"cherry_leaves", "ew:blossom_leaves", "flowering_azalea_leaves"};
		@Override void mine() {
			Lot l = claim(48, 6, 1, 24, "moss_block"); face(l); int x = l.x(), z = l.z();
			for (int y = y0; y <= y0 + 9; y++) for (int a = -8; a <= 8; a++) for (int b = -8; b <= 8; b++) {   // 거대한 그루터기
				double q = r(a, b), an = Math.atan2(b, a), out = 6 + 1.6 * Math.exp(-(y - y0) / 1.6) * Math.max(0, Math.cos(an * 5));
				if (y > y0 + 6 + 3 * SkyLayout.vnoise(a / 2.0, b / 2.0, 3) || q > out || q < 4.7) continue;
				boolean door = q < 9 && Math.cos(an - A - Math.PI) > 0.93 && y > y0 && y <= y0 + 4;
				set(x + a, y, z + b, door ? "air" : h(a, y, b) % 7 == 0 ? "moss_block" : LOG);
			}
			hollow(x, z, 4.6, -22, y0);
			double back = A + Math.PI;
			way(spiral(x, z, 3.2, 3.2, back, Math.PI * 2 * 4, y0, -22), 1.5, 4, "cherry_slab", "cherry_planks", "ew:blossom_planks");
			for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (r(a, b) < 1.2) col(x + a, -23, y0 + 8, z + b, LOG);
			for (int y = -20; y < y0; y += 5) { set(x + 1, y, z + 1, "shroomlight"); set(x - 1, y, z - 1, "shroomlight"); }
			leaves(x, y0 + 9, z, 4, 2.2, LEAF); for (int i = 0; i < 5; i++) leaves(x + Math.cos(i * 1.26) * 6, y0 + 7 + i % 2, z + Math.sin(i * 1.26) * 6, 2.4, 1.6, LEAF);
			// 큰 동굴 + 뿌리
			cave(0, -25, 0, 24, 10, -33, 0.7, 41);
			way(pts(X(R0 - 3, 0), -22, Z(R0 - 3, 0), X(R0 - 12, 4), -23, Z(R0 - 12, 4), X(22, -1), -27, Z(22, -1)), 2.2, 4, "mossy_cobblestone_slab", "moss_block", "rooted_dirt", "moss_block");
			way(spiral(0, 0, 21.5, 16, A, 1.3, -27, -33), 2, 4, "mossy_cobblestone_slab", "moss_block", "rooted_dirt");
			for (int i = 0; i < 3; i++) { double a = A + 1.9 + i * 1.25, ex = Math.cos(a) * 35, ez = Math.sin(a) * 35;   // 곁굴 세 곳
				cave(ex, -30, ez, 7.5, 5, -33, 0.6, 50 + i);
				way(pts(Math.cos(a) * 17, -33, Math.sin(a) * 17, Math.cos(a + 0.12) * 26, -33, Math.sin(a + 0.12) * 26, ex, -33, ez), 2.1, 4, "mossy_cobblestone_slab", "moss_block", "rooted_dirt"); }
			seal(13, (a, b, c, k) -> k < 0 ? tone(a, b, c, "rooted_dirt", "moss_block", "moss_block", "ew:blossom_grass") : SkyLayout.vnoise(a / 3.0, c / 3.0 + b, 8) > 0.86 ? "shroomlight" : tone(a, b, c, "mossy_cobblestone", "rooted_dirt", "moss_block", "ew:elemental_dirt", "mossy_cobblestone"));
			for (int y = -33; y <= -9; y++) { double w = 2.4 + 2.2 * Math.pow((y + 33) / 24.0, 2) + 1.4 * Math.exp(-(y + 33) / 2.0); for (int a = -8; a <= 8; a++) for (int b = -8; b <= 8; b++) if (r(a, b) <= w * (1 + 0.16 * Math.sin(Math.atan2(b, a) * 4 + y * 0.3))) set(a, y, b, h(a, y, b) % 8 == 0 ? "moss_block" : LOG); }
			for (int i = 0; i < 7; i++) { double a = i * 0.9 + 0.2, q = 13 + i % 3 * 3;   // 천장에서 바닥까지 휘어 내린 뿌리
				for (double t = 0; t <= 1; t += 0.02) { double rr = 3 + (q - 3) * Math.sin(t * Math.PI / 2); ball(Math.cos(a + t * 0.5) * rr, -13 - 20 * t * t, Math.sin(a + t * 0.5) * rr, 1.35 - t * 0.6, 1.35 - t * 0.6, LOG, LOG, LOG, "moss_block"); } }
			for (int a = -10; a <= 10; a++) for (int b = -10; b <= 10; b++) { double q = r(a, b); if (q > 5 && q < 9 && Math.sin(Math.atan2(b, a) + 1) > -0.2 && m.empty(a, -32, b)) { set(a, -33, b, "water"); set(a, -34, b, h(a, 1, b) % 6 == 0 ? "shroomlight" : "clay"); if (h(a, 2, b) % 5 == 0) set(a, -32, b, "lily_pad"); } }
			for (int i = 0; i < 3; i++) { double a = A + 1.9 + i * 1.25; cluster(Math.cos(a) * 37.5, -33, Math.sin(a) * 37.5, 5, 6, 1.4, "verdant_froglight", "moss_block"); }
			cluster(Math.cos(A + 3) * 13, -33, Math.sin(A + 3) * 13, 4, 6, 1.2, "verdant_froglight", "moss_block");
			ceils(7, 3, (a, b, c) -> { int n = Math.min(room(a, b - 6, c) >= 6 ? 6 : 1, 1 + h(a, 9, c) % 6); for (int i = 0; i < n; i++) if (m.empty(a, b - i, c)) set(a, b - i, c, (i == n - 1 ? "cave_vines" : "cave_vines_plant") + "[berries=" + (h(a, b - i, c) % 3 != 0) + "]"); });
			floors(6, 5, (a, b, c) -> { if (r(a - x, c - z) < 6) return; set(a, b - 1, c, "moss_block"); set(a, b, c, pick(h(a, 3, c) >> 2, "moss_carpet", "azalea", "short_grass", "flowering_azalea", "fern", "pink_petals[flower_amount=4]", "moss_carpet")); });
			sign(new F(l), 3, 8, "세계수 뿌리 광산", "그루터기 속", "나선 계단으로", "내려가세요");
			still();
		}
		/** 세계수 수액 증류기 */
		void still() {
			Lot l = claim(48, 6, 1, 24, "cherry_planks"); F f = new F(l); int x = l.x(), z = l.z(), y = f.y;
			for (int i = 0; i < 5; i++) { double a = i * 1.2566 + 0.3; line(x + Math.cos(a) * 5, y + 1, z + Math.sin(a) * 5, x + Math.cos(a) * 3, y + 8, z + Math.sin(a) * 3, 0.8, LOG); }
			ball(x, y + 11, z, 4.6, 4.6, "pink_stained_glass", "pink_stained_glass", "magenta_stained_glass"); ball(x, y + 10.4, z, 3.4, 3.4, "honey_block", "honey_block", "shroomlight");
			for (int c = 15; c <= 17; c++) disc(x, y + c, z, 1.3, "waxed_cut_copper"); for (int i = 0; i < 8; i++) { double a = i * 0.785; ball(x + Math.cos(a) * 3, y + 18.5, z + Math.sin(a) * 3, 1.7, 0.9, i % 2 == 0 ? "cherry_leaves" : "pink_wool"); } ball(x, y + 19, z, 1.5, 1.2, "ochre_froglight");
			col(x, y + 1, y + 7, z, "waxed_copper_block"); f.b(0, 1, 0, "waxed_copper_block"); f.b(0, 2, 1, "waxed_copper_block"); f.b(0, 2, 2, "waxed_cut_copper"); f.fill(-1, 1, 1, 1, 1, 1, "stripped_cherry_log[axis=w]");
			for (int s = -1; s <= 1; s += 2) { f.b(s * 2, 1, 0, "barrel"); f.b(s * 3, 1, -2, "honeycomb_block"); f.b(s * 3, 2, -2, "lantern"); }
			tech(f, "bee_nest[facing=front,honey_level=5]", 0, 2, 3, 3, "수액 증류기", "우클릭:", "세계수의 치유", "특산품은 장인에게");
		}
	}

	// =====================================================================
	/** 푸른 숲 — 심해 수정 광산: 물기둥 나선 계단 → 호수 바닥이 올려다보이는 유리 회랑 → 물이 고인 대공동 */
	private static final class Sea extends Kit {
		Sea(TownModel m) { super(m); }
		static final String[] P = {"prismarine_bricks", "prismarine", "prismarine_bricks", "dark_prismarine"};
		@Override void mine() {
			Lot l = claim(58, 5, 1, 20, "dark_prismarine"); face(l); int x = l.x(), z = l.z(); double back = A + Math.PI;
			hoop(x, y0, z, 4.6, 6.4, "prismarine_bricks"); hoop(x, y0 + 7, z, 4, 6.4, "dark_prismarine");
			for (int i = 0; i < 10; i++) { double a = back + (i + 0.5) * 0.6283; int px = x + ri(Math.cos(a) * 5.4), pz = z + ri(Math.sin(a) * 5.4); col(px, y0 + 1, y0 + 6, pz, "prismarine_wall"); set(px, y0 + 8, pz, "sea_lantern"); }
			dome(x, y0 + 8, z, 4.6, 4.4, "light_blue_stained_glass", "light_blue_stained_glass", "cyan_stained_glass"); set(x, y0 + 13, z, "sea_lantern"); set(x, y0 + 14, z, "waxed_lightning_rod");
			hollow(x, z, 4.6, -13, y0);
			way(pts(X(R0 - 3, 0), -13, Z(R0 - 3, 0), X(26, 0), -13, Z(26, 0)), 2.2, 4, "prismarine_slab", P);
			way(spiral(x, z, 3.2, 3.2, back, Math.PI * 2 * 3, y0, -13), 1.5, 4, "dark_prismarine_slab", "dark_prismarine", "prismarine_bricks");
			for (int y = -13; y <= y0 + 6; y++) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) set(x + a, y, z + b, a == 0 && b == 0 ? y == -13 || y == y0 + 6 ? "sea_lantern" : "water" : y == -13 || y == y0 + 6 ? "prismarine_bricks" : "light_blue_stained_glass");
			way(spiral(0, 0, 26, 26, A, Math.PI * 2, -13, -13), 2.5, 4, "prismarine_slab", P);
			cave(0, -25, 0, 21, 9, -34, 0.5, 61);
			way(spiral(0, 0, 25, 16, back, Math.PI * 2.4, -13, -34), 2, 4, "prismarine_slab", "prismarine_bricks", "dark_prismarine");
			for (int i = 0; i < 3; i++) { double a = back + Math.PI * 2.4 + 1.2 + i * 1.5; cave(Math.cos(a) * 32, -31, Math.sin(a) * 32, 7, 4.6, -34, 0.6, 64 + i); way(pts(Math.cos(a) * 16, -34, Math.sin(a) * 16, Math.cos(a) * 31, -34, Math.sin(a) * 31), 2, 4, "prismarine_slab", "dark_prismarine", "prismarine"); }
			for (int a = -46; a <= 46; a++) for (int b = -46; b <= 46; b++) { double q = r(a, b);   // 유리 천장: 위로 호수가 보임
				if (!dug(a, -9, b) || dug(a, -8, b) || g(a, b) != -7 || m.get(a, -6, b) != TownModel.st("water")) continue;
				boolean rib = Math.floorMod(ri(q < 30 ? Math.toDegrees(Math.atan2(b, a)) * 26 / 57.3 : q), 6) == 0;
				set(a, -7, b, rib ? "dark_prismarine" : "glass"); set(a, -8, b, rib ? "sea_lantern" : "glass"); }
			reface(-14, -8, P);   // 호수 바닥 흙이 드러난 회랑 벽
			seal(13, (a, b, c, k) -> k < 0 ? tone(a, b, c, "dark_prismarine", "prismarine_bricks", "prismarine") : h(a, b, c) % 31 == 0 ? "sea_lantern" : b > -20 ? pick(h(a, b, c) >> 2, P) : tone(a, b, c, "blue_ice", "dark_prismarine", "prismarine", "dark_prismarine", "calcite"));
			for (int a = -13; a <= 13; a++) for (int b = -13; b <= 13; b++) { double q = r(a, b); if (q > 12.4 || q < 4.5 || Math.abs(a) <= 1 || Math.abs(b) <= 1 || !m.empty(a, -33, b)) continue; set(a, -34, b, "water"); set(a, -35, b, h(a, 1, b) % 5 == 0 ? "sea_lantern" : "prismarine"); if (h(a, 4, b) % 11 == 0) set(a, -33, b, "lily_pad"); }
			cluster(0, -34, 0, 7, 13, 2.2, "sea_lantern", "light_blue_stained_glass", "blue_ice");
			for (int i = 0; i < 6; i++) { double a = back + Math.PI * 2.4 + 0.75 + (i / 2) * 1.5 + (i % 2) * 0.9; int px = ri(Math.cos(a) * 14), pz = ri(Math.sin(a) * 14); for (int y = -33; y < -12 && (dug(px, y, pz) || y < -30); y++) disc(px, y, pz, y < -31 ? 1.5 : 1, y % 5 == 0 ? "sea_lantern" : "prismarine_bricks"); }
			for (int i = 0; i < 3; i++) { double a = back + Math.PI * 2.4 + 1.2 + i * 1.5; cluster(Math.cos(a) * 34.5, -34, Math.sin(a) * 34.5, 5, 6, 1.3, "sea_lantern", "blue_ice"); }
			ceils(17, 3, (a, b, c) -> { if (b > -16) return; int n = 1 + h(a, 2, c) % 4; if (room(a, b - 6, c) < 6) return; for (int i = 0; i < n; i++) set(a, b - i, c, i == n - 1 ? "prismarine_wall" : "dark_prismarine"); });
			sign(new F(l), 2, 7, "심해 수정 광산", "물기둥을 돌아", "호수 밑으로", "내려가세요");
			wheel();
		}
		/** 조류 수차 + 조류 구슬 */
		void wheel() {
			Lot l = claim(58, 5, 1, 20, "prismarine_bricks"); F f = new F(l);
			for (int u = -7; u <= 7; u++) for (int v = -7; v <= 7; v++) { double q = r(u, v), a = Math.toDegrees(Math.atan2(v, u)); if (8 + v < 1 || q > 7.3) continue;
				if (q > 5.6 && q <= 6.6) for (int d = -4; d <= -2; d++) f.b(u, 8 + v, d, d == -3 ? "dark_prismarine" : "spruce_planks"); else if (q > 6.6 && Math.floorMod(ri(a), 30) < 12) for (int d = -4; d <= -2; d++) f.b(u, 8 + v, d, "stripped_spruce_log[axis=d]");
				else if (q <= 5.6 && q > 0.5 && Math.floorMod(ri(a), 45) < 90 / q * 0.7) f.b(u, 8 + v, -3, "stripped_spruce_log[axis=w]"); }
			for (int d = -5; d <= -1; d++) f.b(0, 8, d, d == -5 || d == -1 ? "prismarine_bricks" : "sea_lantern"); for (int q = 1; q <= 7; q++) { f.b(0, q, -5, "prismarine_bricks"); f.b(0, q, -1, "prismarine_bricks"); }
			for (int a = -4; a <= 4; a++) for (int d = -4; d <= -2; d++) f.b(a, 0, d, "water"); for (int a = -5; a <= 5; a++) { f.b(a, -1, -3, "prismarine"); for (int d = -4; d <= -2; d++) f.b(a, -1, d, "prismarine"); }
			f.fill(-1, 1, 1, 1, 1, 3, "dark_prismarine"); f.b(0, 1, 2, "dark_prismarine"); int x = f.wx(0, 1), z = f.wz(0, 1); ball(x, f.y + 5, z, 2.3, 2.3, "light_blue_stained_glass"); ball(x, f.y + 5, z, 1.3, 1.3, "sea_lantern"); f.b(0, 2, 1, "prismarine_wall");
			tech(f, "sea_lantern", 0, 3, 4, 3, "조류 수차", "우클릭:", "바다의 가호", "특산품은 장인에게");
		}
	}

	// =====================================================================
	/** 뇌운 고원 — 축전 갱도: 철탑 아래 네모난 수직갱과 3층 격자 갱도, 가장 깊은 곳에 축전 대전당 */
	private static final class Volt extends Kit {
		Volt(TownModel m) { super(m); }
		@Override void mine() {
			Lot l = claim(47, 6, 0, 24, "polished_deepslate"); face(l); F f = new F(l); int x = l.x(), z = l.z();
			for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) for (int y = -32; y <= y0; y++) dig(x + a, y, z + b);
			double[][] c = {{0, 3}, {3, 3}, {3, -3}, {-3, -3}, {-3, 3}}; List<double[]> p = new java.util.ArrayList<>(); double turn = (y0 + 32) / 32.0 * 8;   // 한 바퀴에 8칸
			double y = y0; for (int k = 0; k < 4; k++) for (int i = 0; i < 5; i++) { p.add(new double[]{f.wx((int) c[i][0], (int) c[i][1]), y, f.wz((int) c[i][0], (int) c[i][1])}); y -= turn * (i == 0 || i == 4 ? 3 : 6) / 24; }
			p.add(new double[]{f.wx(0, 3), -32, f.wz(0, 3)});
			way(p, 1.2, 4, "polished_deepslate_slab", "polished_deepslate", "deepslate_tiles");
			int[] lv = {y0 - (int) turn * 2, y0 - (int) turn * 3, -32}; String[] cu = {"waxed_cut_copper", "waxed_exposed_cut_copper", "waxed_oxidized_cut_copper"};
			int[] far = {40, 27, 32};
			for (int i = 0; i < 3; i++) { hall(f, lv[i], 0, 3, far[i], true); for (int d = 13; d < far[i]; d += 13) hall(f, lv[i], d, -20, 20, false); }
			for (int a = -9; a <= 9; a++) for (int d = 31; d <= 49; d++) if (Math.abs(a) + Math.abs(d - 40) < 15) for (int q = -31; q <= -20; q++) dig(f.wx(a, d), q, f.wz(a, d));   // 축전 대전당
			seal(11, (a, b, e, k) -> h(a, b, e) % 41 == 0 && k >= 0 ? "ochre_froglight" : k < 0 ? pick(h(a, b, e) >> 2, "polished_deepslate", "deepslate_tiles", "tuff_bricks") : tone(a, b, e, "tuff", "deepslate", "cobbled_deepslate", "tuff"));
			for (int i = 0; i < 3; i++) { ribs(f, lv[i], 0, 8, far[i], true, cu[i]); for (int d = 13; d < far[i]; d += 13) { ribs(f, lv[i], d, 5, 20, false, cu[i]); ribs(f, lv[i], d, -20, -5, false, cu[i]); }
				for (int d = 6; d <= far[i] - 1; d++) f.b(0, lv[i] - f.y + 1, d, "rail[shape=" + (f.f % 2 == 0 ? "north_south" : "east_west") + "]");
				for (int s = -1; s <= 1; s += 2) { int d = far[i] > 26 ? 26 : 13; cluster(f.wx(s * 19, d), lv[i], f.wz(s * 19, d), 3, 3, 1, "ochre_froglight", "amethyst_block"); } }
			int hx = f.wx(0, 41), hz = f.wz(0, 41);   // 거대한 축전 코일
			disc(hx, -31, hz, 4, "waxed_cut_copper"); disc(hx, -30, hz, 3, "waxed_copper_block"); for (int q = -29; q <= -20; q++) { disc(hx, q, hz, 1.4, q % 2 == 0 ? "ochre_froglight" : "waxed_copper_block"); if (q % 3 == 0) hoop(hx, q, hz, 2.2, 3.4, "waxed_oxidized_cut_copper"); }
			for (int i = 0; i < 4; i++) { double a = i * 1.5708 + 0.785; cluster(hx + Math.cos(a) * 7.2, -32, hz + Math.sin(a) * 7.2, 4, 5, 1.1, "ochre_froglight", "amethyst_block"); }
			// 수직갱 가운데의 전선과 철탑
			for (int q = -31; q <= y0 + 15; q++) set(x, q, z, q == y0 + 15 ? "waxed_cut_copper" : Math.floorMod(q, 6) == 0 ? "waxed_copper_bulb[lit=true]" : "waxed_copper_chain");
			for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) line(x + s * 5, y0 + 1, z + t * 5, x + s * 2, y0 + 15, z + t * 2, 0.5, "waxed_cut_copper");
			for (int q = 5; q <= 11; q += 6) { int w = q == 5 ? 4 : 3; for (int a = -w; a <= w; a++) { set(x + a, y0 + q, z + w, "waxed_copper_grate"); set(x + a, y0 + q, z - w, "waxed_copper_grate"); set(x + w, y0 + q, z + a, "waxed_copper_grate"); set(x - w, y0 + q, z + a, "waxed_copper_grate"); } }
			for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) set(x + a, y0 + 15, z + b, "waxed_cut_copper"); set(x, y0 + 15, z, "waxed_copper_block");
			for (int u = -4; u <= 4; u++) for (int v = -4; v <= 4; v++) { double q = r(u, v); if (q <= 4.3 && (q > 3.2 || u == 0 || v == 0)) f.b(u, 20 + v, 0, q < 1 ? "ochre_froglight" : q > 3.2 ? "waxed_copper_block" : "waxed_copper_grate"); }
			f.b(0, 25, 0, "waxed_lightning_rod");
			for (int a = -5; a <= 5; a++) for (int d = -5; d <= 5; d++) if (Math.max(Math.abs(a), Math.abs(d)) == 5 && !(d == 5 && Math.abs(a) <= 2) && Math.abs(a) + Math.abs(d) < 10) f.b(a, 1, d, "iron_bars");
			sign(f, 3, 6, "축전 갱도", "철탑 아래", "계단으로 3층까지", "내려가세요");
			battery();
		}
		/** 갱도 한 줄: 중심축을 따라(along) 또는 가로로 */
		void hall(F f, int y, int at, int from, int to, boolean along) { for (int i = from; i <= to; i++) for (int s = -2; s <= 2; s++) for (int q = 1; q <= 4; q++) { if (q == 4 && Math.abs(s) == 2) continue; int a = along ? s : i, d = along ? i : at + s; dig(f.wx(a, d), y + q, f.wz(a, d)); } }
		void ribs(F f, int y, int at, int from, int to, boolean along, String cu) { for (int i = from; i <= to; i += 6) for (int s = -3; s <= 3; s++) for (int q = 1; q <= 5; q++) { boolean edge = Math.abs(s) == 3 && q < 4 || q == 5 && Math.abs(s) < 2 || q == 4 && Math.abs(s) == 2; if (!edge) continue; int a = along ? s : i, d = along ? i : at + s; f.b(a, y - f.y + q, d, q == 5 && s == 0 ? "waxed_copper_bulb[lit=true]" : cu); } }
		/** 번개 축전기 */
		void battery() {
			Lot l = claim(47, 6, 0, 24, "polished_deepslate"); F f = new F(l); int x = l.x(), z = l.z(), y = f.y;
			for (int s = -1; s <= 1; s += 2) { int px = f.wx(s * 3, -2), pz = f.wz(s * 3, -2); disc(px, y + 1, pz, 2.3, "polished_deepslate"); for (int c = 2; c <= 13; c++) { hoop(px, y + c, pz, 1.2, 2.3, c % 4 == 1 ? "waxed_cut_copper" : "yellow_stained_glass"); disc(px, y + c, pz, 1, c % 3 == 0 ? "waxed_copper_block" : "ochre_froglight"); } disc(px, y + 14, pz, 2.3, "waxed_exposed_copper"); disc(px, y + 15, pz, 1.3, "waxed_copper_block"); col(px, y + 16, y + 18, pz, "waxed_copper_block"); set(px, y + 19, pz, "waxed_lightning_rod"); }
			for (int t = -14; t <= 14; t++) { double a = t * Math.PI / 28; f.b(ri(Math.sin(a) * 3), 16 + ri(Math.cos(a) * 4), -2, "waxed_copper_grate"); } ball(f.wx(0, -2), y + 20, f.wz(0, -2), 1.6, 1.6, "ochre_froglight", "waxed_copper_block");
			f.fill(-2, 1, 1, 2, 1, 1, "waxed_cut_copper"); f.fill(-2, 2, 1, 2, 2, 1, "waxed_copper_bulb[lit=true]", "waxed_copper_grate"); f.b(0, 3, 1, "waxed_lightning_rod");
			tech(f, "waxed_copper_bulb[lit=true]", 0, 2, 4, 3, "번개 축전기", "우클릭:", "번개 충전", "특산품은 장인에게");
		}
	}

	// =====================================================================
	/** 질풍 고원 — 풍혈 채석장: 하늘로 뚫린 바람구멍(솟는 바람을 타고 올라옴)과 층층이 깎은 줄무늬 채석장 */
	private static final class Gale extends Kit {
		Gale(TownModel m) { super(m); }
		static String strata(int y) { return pick(Math.floorDiv(y, 2), "calcite", "white_terracotta", "diorite", "light_blue_terracotta", "calcite", "tuff", "smooth_quartz", "cyan_terracotta"); }
		@Override void mine() {
			Lot l = claim(59, 5, 3, 26, "smooth_quartz"); face(l); int x = l.x(), z = l.z(); double back = A + Math.PI;
			hollow(x, z, 5.9, -24, y0 + 1);
			for (int i = 0; i < 24; i++) { double a = back + (i + 0.5) * 0.2618; if (Math.cos(a - back) > 0.93) continue; set(x + ri(Math.cos(a) * 6.8), y0 + 1, z + ri(Math.sin(a) * 6.8), "diorite_wall"); }
			for (int i = 0; i < 4; i++) { double a = back + 0.785 + i * 1.5708; int px = x + ri(Math.cos(a) * 7), pz = z + ri(Math.sin(a) * 7); set(px, y0, pz, "smooth_quartz"); col(px, y0 + 1, y0 + 9, pz, "quartz_pillar"); set(px, y0 + 10, pz, "lantern");
				for (int k = 1; k <= 6; k++) for (int c = 0; c < 3 - k / 3; c++) set(px + ri(Math.cos(a) * k * 0.7 - Math.sin(a) * k * 0.7), y0 + 9 - c + k / 4, pz + ri(Math.sin(a) * k * 0.7 + Math.cos(a) * k * 0.7), k % 2 == 0 ? "white_wool" : "light_blue_wool"); }   // 바람 자루
			way(spiral(x, z, 4.6, 4.6, back, Math.PI * 2 * 3, y0, -22), 1.4, 4, "smooth_quartz_slab", "smooth_quartz", "calcite");
			// 층층 채석장
			double hx = X(27, 0), hz = Z(27, 0);
			for (int a = -26; a <= 26; a++) for (int b = -26; b <= 26; b++) { double u = r(a, b) + 2.2 * (SkyLayout.vnoise((hx + a) / 6, (hz + b) / 6, 71) - 0.5); if (u > 23) continue; int px = ri(hx) + a, pz = ri(hz) + b, fl = u < 5 ? -36 : -36 + 3 * (1 + (int) ((u - 5) / 4.4)); for (int y = fl + 1; y <= -11 - (int) (7 * u * u / 529); y++) dig(px, y, pz); }
			way(pts(X(R0 - 3, 0), -22, Z(R0 - 3, 0), X(47, 0), -22, Z(47, 0)), 2.4, 5, "smooth_quartz_slab", "smooth_quartz", "calcite");
			way(spiral(hx, hz, 20.5, 3, A, Math.PI * 2.3, -22, -36), 2, 5, "smooth_quartz_slab", "smooth_quartz", "polished_diorite");
			for (int i = 0; i < 3; i++) { double a = A + 1.7 + i * 1.45;   // 둥근 바람굴
				for (double q = 17; q <= 37; q += 0.5) { double sx = hx + Math.cos(a + Math.sin(q / 5) * 0.09) * q, sz = hz + Math.sin(a + Math.sin(q / 5) * 0.09) * q; for (int c = -4; c <= 4; c++) for (int d = -4; d <= 4; d++) for (int e = -3; e <= 3; e++) if (Math.sqrt(c * c + d * d + e * e) <= 3.3 && e > -3) dig(ri(sx) + c, -21 + e, ri(sz) + d); } }
			seal(12, (a, b, c, k) -> h(a, b, c) % 43 == 0 && k >= 0 ? "sea_lantern" : k < 0 ? pick(h(a, b, c) >> 2, "calcite", "smooth_quartz", "polished_diorite") : strata(b + ri(2 * SkyLayout.vnoise(a / 9.0, c / 9.0, 72))));
			for (int i = 0; i < 3; i++) { double a = A + 1.7 + i * 1.45; int ex = ri(hx + Math.cos(a) * 34), ez = ri(hz + Math.sin(a) * 34); cluster(ex, -24, ez, 4, 5, 1.2, "sea_lantern", "calcite"); }
			cluster(hx, -36, hz, 5, 9, 1.6, "sea_lantern", "light_blue_stained_glass", "calcite");
			for (int i = 0; i < 5; i++) { double a = A + 0.7 + i * 1.2566; double pr = 20.5 - 17.5 * (0.7 + i * 1.2566) / 7.22, q = pr > 14 ? pr - 5.5 : pr + 7; int px = ri(hx + Math.cos(a) * q), pz = ri(hz + Math.sin(a) * q), py = -11 - 5; while (py > -36 && m.empty(px, py, pz)) py--;   // 채석 기중기
				if (i % 2 == 0) { col(px, py + 1, py + 7, pz, "stripped_birch_log"); for (int k = 1; k <= 5; k++) set(px - ri(Math.cos(a) * k), py + 7, pz - ri(Math.sin(a) * k), "birch_planks"); int cx = px - ri(Math.cos(a) * 5), cz = pz - ri(Math.sin(a) * 5); for (int c = 6; c >= 4; c--) set(cx, py + c, cz, "iron_chain"); set(cx, py + 3, cz, "smooth_quartz"); }
				else for (int c = 0; c < 2; c++) for (int u = -1; u <= 1 - c; u++) for (int v = -1; v <= 1 - c; v++) set(px + u, py + 1 + c, pz + v, "chiseled_quartz_block"); }
			for (int i = 0; i < 4; i++) { double a = A + 1.05 + i * 1.45; double w = 21.5; int px = ri(hx + Math.cos(a) * w), pz = ri(hz + Math.sin(a) * w);   // 벽에 달린 바람개비
				for (int u = -3; u <= 3; u++) for (int v = -3; v <= 3; v++) { double q = r(u, v); if (q > 3.4) continue; int bx = ri(px - Math.sin(a) * u), bz = ri(pz + Math.cos(a) * u); if (q < 1) set(bx, -18 + v, bz, "gold_block"); else if (Math.floorMod(ri(Math.toDegrees(Math.atan2(v, u)) + q * 12), 60) < 32) set(bx, -18 + v, bz, u + v > 0 ? "white_wool" : "light_blue_wool"); } }
			for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (r(a, b) < 2.6) { set(x + a, -25, z + b, r(a, b) < 1.5 ? "sea_lantern" : "light_blue_concrete"); dig(x + a, -24, z + b); }
			for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) if (r(a, b) <= 5.9 && r(a, b) >= 2.6 && dug(x + a, -24, z + b)) for (int c = -24; c <= -23; c++) set(x + a, c, z + b, "smooth_quartz");
			for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) if (r(a, b) <= 5.9 && r(a, b) >= 2.6 && m.empty(x + a, -22, z + b)) set(x + a, -22, z + b, "smooth_quartz");
			m.lift = new int[]{x, z, -25, y0 + 1};
			sign(new F(l), 3, 8, "풍혈 채석장", "가운데 바람을 타면", "위로 떠오릅니다", "Shift: 내려가기");
			launcher();
		}
		/** 상승기류 발사대 */
		void launcher() {
			Lot l = claim(59, 5, 3, 26, "smooth_quartz"); F f = new F(l); int x = l.x(), z = l.z(), y = f.y;
			for (int i = 0; i < 3; i++) { int hy = y + 5 + i * 5; double q = 4.8 - i * 0.6; hoop(x, hy, z, q - 1, q + 0.4, i % 2 == 0 ? "light_blue_concrete" : "smooth_quartz"); for (int k = 0; k < 4; k++) { double a = k * 1.5708 + 0.785; set(x + ri(Math.cos(a) * q), hy + 1, z + ri(Math.sin(a) * q), "sea_lantern"); } }
			for (int k = 0; k < 4; k++) { double a = k * 1.5708 + 0.785; line(x + Math.cos(a) * 5.6, y + 1, z + Math.sin(a) * 5.6, x + Math.cos(a) * 3.6, y + 16, z + Math.sin(a) * 3.6, 0.5, "quartz_pillar"); }
			for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { double q = r(a, b); if (q <= 3.4) set(x + a, y, z + b, q < 1 ? "gold_block" : Math.floorMod(ri(Math.toDegrees(Math.atan2(b, a)) + q * 20), 90) < 45 ? "light_blue_concrete" : "white_concrete"); }
			tech(f, "chiseled_quartz_block", 4, 1, -4, 3, "상승기류 발사대", "가운데에 서면", "하늘로 발사!", "특산품은 장인에게");
			m.device = new net.minecraft.core.BlockPos(x, y, z);
		}
	}

	// =====================================================================
	/** 화산 평원 — 용암 심층 갱: 가마 문에서 요새 밑을 크게 돌아 내려가면 용암 호수 위의 다리와 대장간 섬 */
	private static final class Magma extends Kit {
		Magma(TownModel m) { super(m); }
		static final String[] B = {"polished_blackstone_bricks", "polished_blackstone_bricks", "blackstone", "cracked_polished_blackstone_bricks"};
		@Override void mine() {
			Lot l = claim(42, 5, 0, 24, "polished_blackstone"); face(l); F f = new F(l);
			for (int q = 1; q <= 8; q++) { int w = 5 - (q - 1) / 3; for (int a = -w; a <= w; a++) for (int d = -w; d <= w; d++) { boolean e = Math.abs(a) == w || Math.abs(d) == w; f.b(a, q, d, q == 8 || e || q > 6 ? q % 4 == 0 ? "gilded_blackstone" : pick(h(a, q, d) >> 2, B) : "air"); } }
			for (int a = -2; a <= 2; a++) for (int q = 1; q <= 4; q++) { if (Math.abs(a) + q <= 5) for (int d = 4; d <= 5; d++) f.b(a, q, d, "air"); } f.fill(-3, 5, 5, 3, 5, 5, "magma_block"); f.b(-3, 3, 6, "shroomlight"); f.b(3, 3, 6, "shroomlight"); f.b(-3, 2, 6, "polished_blackstone_wall"); f.b(3, 2, 6, "polished_blackstone_wall"); f.b(-3, 1, 6, "polished_blackstone_wall"); f.b(3, 1, 6, "polished_blackstone_wall");
			for (int s = -1; s <= 1; s += 2) { for (int q = 9; q <= 17; q++) for (int a = 0; a <= 1; a++) for (int d = 0; d <= 1; d++) f.b(s * 2 + a, q, -2 + d, q % 4 == 0 ? "magma_block" : "polished_blackstone_bricks"); f.b(s * 2, 18, -2, "campfire"); f.b(s * 2 + 1, 18, -1, "campfire"); }
			// 문 → 뒤로 내려가며 요새 밑을 크게 도는 굴
			double bx = f.wx(0, -5), bz = f.wz(0, -5), sg = 1; for (double a : m.gates) if (Math.abs(Math.IEEEremainder(a - A - 0.6, 6.2832)) < 0.4) sg = -1;
			List<double[]> p = pts(f.wx(0, 3), y0, f.wz(0, 3), bx, y0 - 3, bz); double q0 = r(bx, bz), a0 = Math.atan2(bz, bx);
			p.addAll(spiral(0, 0, q0 + 2, 26, a0 + sg * 0.12, sg * 1.9, y0 - 4.5, -27));
			way(p, 2.2, 5, "polished_blackstone_brick_slab", "polished_blackstone_bricks", "polished_blackstone", "cracked_polished_blackstone_bricks");
			cave(0, -25, 0, 26, 12, -39, 0.35, 81);
			for (int i = 0; i < 4; i++) { double a = a0 + 0.4 + i * 1.5708; cave(Math.cos(a) * 37, -24, Math.sin(a) * 37, 7, 5, -27, 0.5, 84 + i); way(pts(Math.cos(a) * 24, -27, Math.sin(a) * 24, Math.cos(a) * 36, -27, Math.sin(a) * 36), 2.2, 5, "polished_blackstone_slab", "polished_blackstone", "basalt"); }
			seal(11, (a, b, c, k) -> k > 0 && h(a, b, c) % 29 == 0 ? "shroomlight" : k < 0 ? tone(a, b, c, "smooth_basalt", "blackstone", "polished_blackstone") : tone(a, b, c, "magma_block", "smooth_basalt", "blackstone", "basalt", "gilded_blackstone"));
			for (int c : m.dug.stream().filter(c -> TownModel.cellY(c) <= -32 && r(TownModel.cellX(c), TownModel.cellZ(c)) < 32).toArray()) set(TownModel.cellX(c), TownModel.cellY(c), TownModel.cellZ(c), "lava");
			// 둘레 길, 다리 넷, 가운데 대장간 섬
			for (int a = -32; a <= 32; a++) for (int b = -32; b <= 32; b++) { double q = r(a, b), an = Math.atan2(b, a); boolean ring = q > 21 && q <= 25.6, isle = q <= 8.3; double side = 99; for (int i = 0; i < 4; i++) { double c = a0 + 0.4 + i * 1.5708; if (a * Math.cos(c) + b * Math.sin(c) > 0) side = Math.min(side, Math.abs(-a * Math.sin(c) + b * Math.cos(c))); }
				boolean bridge = side <= 2.3 && q < 23; if (!ring && !isle && !bridge) continue;
				for (int y = -26; y <= -23; y++) dig(a, y, b);
				set(a, -27, b, isle ? q > 7.3 ? "gilded_blackstone" : pick(h(a, 1, b) >> 2, "polished_blackstone", "polished_blackstone_bricks") : pick(h(a, 1, b) >> 2, B)); if (m.empty(a, -28, b)) set(a, -28, b, "polished_blackstone_bricks");
				boolean open = side <= 1.5; if (isle && q > 7.3 && !open || ring && q < 22 && side > 2.3 || bridge && !ring && !isle && side > 1.5) set(a, -26, b, Math.floorMod(ri(an * 12), 5) == 0 ? "shroomlight" : "polished_blackstone_brick_wall");
			}
			for (int y = -40; y <= -29; y++) disc(0, y, 0, 7.4 - 3.4 * Math.sin((y + 40) / 11.0 * Math.PI), "blackstone"); set(0, -26, 0, "magma_block");
			for (int i = 0; i < 4; i++) { double a = a0 + 0.4 + 0.785 + i * 1.5708; int x = ri(Math.cos(a) * 5), z = ri(Math.sin(a) * 5); set(x, -26, z, pick(i, "anvil", "blast_furnace[lit=true]", "smithing_table", "lava_cauldron")); }
			for (int y = -26; y <= -20; y++) hoop(0, y, 0, y > -23 ? 1.6 : 0.4, y > -23 ? 3 : 1.4, y == -20 ? "gilded_blackstone" : "polished_basalt"); disc(0, -22, 0, 1.6, "shroomlight"); disc(0, -21, 0, 1.6, "shroomlight"); for (int i = 0; i < 4; i++) { double a = i * 1.5708; int x = ri(Math.cos(a) * 3), z = ri(Math.sin(a) * 3); for (int y = -19; y < -8 && m.empty(x, y, z) && dug(x, y, z); y++) set(x, y, z, "iron_chain"); }
			for (int i = 0; i < 9; i++) { double a = a0 + 0.12 + i * 0.698, q = 14 + i % 3 * 2; int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q); double side = 99; for (int k = 0; k < 4; k++) side = Math.min(side, Math.abs(-x * Math.sin(a0 + 0.4 + k * 1.5708) + z * Math.cos(a0 + 0.4 + k * 1.5708))); if (side < 4) continue;   // 용암에서 천장까지 솟은 현무암 기둥
				for (int b = -2; b <= 2; b++) for (int c = -2; c <= 2; c++) if (r(b, c) < 2.3) { int top = i % 2 == 0 ? -8 : -28 + h(x + b, 1, z + c) % 6; for (int y = -39; y <= top && (dug(x + b, y, z + c)); y++) if (h(x + b, y, z + c) % 7 == 0 && y > -35) ore(x + b, y, z + c, crystal); else set(x + b, y, z + c, "polished_basalt"); } }
			for (int i = 0; i < 4; i++) { double a = a0 + 0.4 + i * 1.5708; cluster(Math.cos(a) * 40, -27, Math.sin(a) * 40, 5, 5, 1.3, "magma_block", "shroomlight", "basalt"); }
			ceils(23, 3, (a, b, c) -> { if (room(a, b - 9, c) < 9) return; int n = 2 + h(a, 1, c) % 5; for (int i = 0; i < n; i++) set(a, b - i, c, i == n - 1 ? "lantern[hanging=true]" : "iron_chain"); });
			sign(f, 4, 7, "용암 심층 갱", "가마 문 뒤로", "내려가세요", "용암 조심!");
			smelter();
		}
		/** 마그마 제련로 */
		void smelter() {
			Lot l = claim(38, 5, 0, 24, "polished_blackstone"); F f = new F(l); int x = f.wx(0, -1), z = f.wz(0, -1), y = f.y;
			for (int s = -1; s <= 1; s += 2) { f.fill(s * 5, 1, -2, s * 5, 13, 0, B); f.fill(s * 5, 14, -2, s * 5, 14, 0, "gilded_blackstone"); f.b(s * 5, 15, -1, "campfire"); }
			f.fill(-5, 13, -1, 5, 13, -1, "polished_basalt[axis=w]"); for (int c = 10; c <= 12; c++) { f.b(-3, c, -1, "iron_chain"); f.b(3, c, -1, "iron_chain"); }
			for (int c = 5; c <= 9; c++) { double q = 2 + (c - 5) * 0.45; for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { double d = r(a, b); if (d <= q + 0.2) set(x + a, y + c, z + b, c == 5 || d > q - 0.9 ? c == 9 ? "gilded_blackstone" : "polished_blackstone" : c == 9 ? "air" : c == 8 ? "shroomlight" : "magma_block"); } }
			for (int c = 2; c <= 7; c++) f.b(0, c, 1, c > 5 ? "magma_block" : "shroomlight"); f.b(0, 7, 2, "magma_block"); f.fill(-2, 1, 0, 2, 1, 1, B); f.b(0, 1, 1, "magma_block"); f.b(-2, 2, 1, "blast_furnace[facing=front,lit=true]"); f.b(2, 2, 1, "blast_furnace[facing=front,lit=true]");
			tech(f, "blast_furnace[facing=front,lit=true]", 0, 2, 4, 3, "마그마 제련로", "원석을 들고 우클릭", "주괴가 절반 더!", "특산품은 장인에게");
		}
	}

	// =====================================================================
	/** 광휘 평원 — 태양 성소 광산: 곧게 뻗은 대계단, 발코니에서 양쪽으로 갈라지는 계단, 빛기둥이 떨어지는 돔 전당 */
	private static final class Sun extends Kit {
		Sun(TownModel m) { super(m); }
		static final String[] W = {"smooth_sandstone", "cut_sandstone", "smooth_sandstone", "sandstone"};
		@Override void mine() {
			Lot l = claim(53, 6, 0, 22, "smooth_sandstone"); face(l); F f = new F(l);
			for (int s = -1; s <= 1; s += 2) for (int d = -5; d <= 5; d += 2) { f.b(s * 5, 1, d, "chiseled_quartz_block"); f.fill(s * 5, 2, d, s * 5, 6, d, "quartz_pillar"); }
			for (int a = -4; a <= 4; a++) for (int q = 1; q <= 6; q++) f.b(a, q, -5, q == 6 || Math.abs(a) == 4 ? "smooth_quartz" : pick(h(a, q, 1) >> 2, W)); f.fill(-6, 7, -6, 6, 7, 6, "smooth_quartz"); f.gable(6, -6, 6, 8, 1, "smooth_quartz", "smooth_quartz", "smooth_sandstone"); ball(f.wx(0, 5), f.y + 10, f.wz(0, 5), 1.4, 1.4, "gold_block");
			f.b(0, 6, 0, "lantern[hanging=true]");
			// 안쪽에서 마을 한가운데를 향해 곧게 내려감
			double sx = f.wx(0, -3), sz = f.wz(0, -3), sq = r(sx, sz), sa = Math.atan2(sz, sx), len = sq - 16;
			way(pts(sx, y0, sz, Math.cos(sa) * 16, -18, Math.sin(sa) * 16), 2.4, 5, "smooth_quartz_slab", "smooth_quartz", "smooth_sandstone");
			for (int d = -3; d <= 6; d++) for (int s = -1; s <= 1; s += 2) if (m.empty(f.wx(s * 3, d), y0 + 1, f.wz(s * 3, d)) && !dug(f.wx(s * 3, d), y0, f.wz(s * 3, d)) && d > -3) f.b(s * 3, 1, d, "sandstone_wall");
			for (int a = -17; a <= 17; a++) for (int b = -17; b <= 17; b++) { double q = r(a, b); if (q <= 17.3) for (int y = -31; y <= -9 - (int) (8 * q * q / 299); y++) dig(a, y, b); }
			way(spiral(0, 0, 15, 15, sa - 0.4, 0.8, -18, -18), 2.2, 5, "smooth_quartz_slab", "smooth_quartz");
			for (int s = -1; s <= 1; s += 2) way(spiral(0, 0, 15, 15, sa + s * 0.3, s * 2.75, -18, -32), 1.9, 5, "smooth_quartz_slab", "smooth_quartz", "smooth_quartz", "quartz_bricks");
			for (int i = 0; i < 4; i++) { double a = sa + new double[]{0.75, 1.7, -0.75, -1.7}[i]; cave(Math.cos(a) * 31, -28, Math.sin(a) * 31, 8, 6, -32, 0.5, 91 + i); way(pts(Math.cos(a) * 13, -32, Math.sin(a) * 13, Math.cos(a) * 30, -32, Math.sin(a) * 30), 2.1, 4, "smooth_quartz_slab", "smooth_sandstone", "cut_sandstone"); }
			seal(10, (a, b, c, k) -> { double q = r(a, c); if (q < 19) return k < 0 ? q < 17 && (Math.floorMod(ri(Math.toDegrees(Math.atan2(c, a))), 45) < 6 || Math.abs(q - 8) < 0.6) ? "gold_block" : (a + c & 1) == 0 ? "smooth_quartz" : "smooth_sandstone" : k > 0 ? q < 3 ? "ochre_froglight" : (int) q % 5 == 0 ? "gold_block" : "smooth_quartz" : Math.floorMod(b, 6) == 0 ? "chiseled_sandstone" : pick(h(a, b, c) >> 2, W);
				return h(a, b, c) % 31 == 0 && k >= 0 ? "ochre_froglight" : tone(a, b, c, "calcite", "sandstone", "smooth_sandstone", "cut_sandstone"); });
			for (double q = 19; q < sq - 8; q += 5) for (int s = -1; s <= 1; s += 2) { int px = ri(Math.cos(sa) * q - Math.sin(sa) * 3.2 * s), pz = ri(Math.sin(sa) * q + Math.cos(sa) * 3.2 * s), py = ri(-18 + (q - 16) / len * (18 + y0)); if (py > -5) continue; col(px, py + 1, py + 4, pz, "quartz_pillar"); set(px, py + 5, pz, "ochre_froglight"); }
			for (int i = 0; i < 8; i++) { double a = sa + 0.3927 + i * 0.7854; int px = ri(Math.cos(a) * 11), pz = ri(Math.sin(a) * 11); set(px, -31, pz, "chiseled_quartz_block"); for (int y = -30; y < -8 && dug(px, y, pz); y++) set(px, y, pz, Math.floorMod(y, 9) == 0 ? "gold_block" : "quartz_pillar"); }
			for (int c = 0; c < 2; c++) disc(0, -31 + c, 0, 4.4 - c * 1.6, c == 0 ? "smooth_quartz" : "gold_block"); cluster(0, -30, 0, 7, 11, 1.9, "ochre_froglight", "yellow_stained_glass", "gold_block");
			for (int i = 0; i < 4; i++) { double a = sa + new double[]{0.75, 1.7, -0.75, -1.7}[i]; cluster(Math.cos(a) * 34, -32, Math.sin(a) * 34, 6, 6, 1.4, "ochre_froglight", "calcite", "yellow_stained_glass"); }
			for (double a = sa - 0.32; a <= sa + 0.32; a += 0.03) { int px = ri(Math.cos(a) * 12.6), pz = ri(Math.sin(a) * 12.6); if (m.empty(px, -17, pz) && !m.empty(px, -18, pz)) set(px, -17, pz, "sandstone_wall"); }
			sign(f, 4, 7, "태양 성소 광산", "안쪽 대계단으로", "내려가세요", "");
			mirror();
		}
		/** 태양 거울 */
		void mirror() {
			Lot l = claim(53, 6, 0, 22, "smooth_sandstone"); F f = new F(l); int y = f.y;
			f.fill(-2, 1, -4, 2, 1, 0, "chiseled_sandstone"); f.fill(-1, 2, -3, 1, 7, -1, "smooth_quartz", "quartz_bricks"); f.fill(-1, 8, -3, 1, 8, -1, "gold_block");
			for (int u = -6; u <= 6; u++) for (int v = -6; v <= 6; v++) { double q = r(u, v); if (q > 6.4) continue; int d = -2 - ri(v * 0.55) + ri(q * q / 18); f.b(u, 13 + ri(v * 0.85), d, q > 5.4 ? "gold_block" : q < 1.2 ? "ochre_froglight" : (u + v & 1) == 0 ? "yellow_stained_glass" : "white_stained_glass"); f.b(u, 13 + ri(v * 0.85), d - 1, q > 5.4 ? "gold_block" : "smooth_quartz"); }
			for (int c = 9; c <= 12; c++) f.b(0, c, -2, "quartz_pillar"); for (int q = 1; q <= 4; q++) f.b(0, 13 - q, 1 + q / 2, "end_rod[facing=down]");
			for (int s = -1; s <= 1; s += 2) { f.b(s * 4, 1, 2, "chiseled_quartz_block"); f.b(s * 4, 2, 2, "ochre_froglight"); f.b(s * 5, 1, -4, "quartz_pillar"); f.b(s * 5, 2, -4, "lantern"); }
			f.b(0, 1, 2, "gold_block"); tech(f, "gold_block", 0, 2, 3, 4, "태양 거울", "우클릭:", "정화의 빛", "특산품은 장인에게"); f.b(0, 2, 2, "end_rod");
		}
	}

	// =====================================================================
	/** 그림자 숲 — 망자의 납골 광산: 영묘 지하의 좁은 카타콤 미로, 한가운데 영혼이 타오르는 깊은 구덩이 */
	private static final class Crypt extends Kit {
		Crypt(TownModel m) { super(m); }
		static final String[] W = {"deepslate_bricks", "polished_blackstone_bricks", "deepslate_bricks", "cracked_deepslate_bricks"};
		@Override void mine() {
			Lot l = claim(55, 5, 1, 26, "deepslate_tiles"); face(l); F f = new F(l); int x = l.x(), z = l.z(); double back = A + Math.PI;
			f.room(5, -5, 5, 1, 7, "polished_blackstone", "deepslate_tiles", W); f.gable(6, -6, 6, 8, 2, "deepslate_tile", "deepslate_tiles", "deepslate_bricks"); for (int a = -1; a <= 1; a++) for (int q = 1; q <= 4 - Math.abs(a); q++) f.b(a, q, 5, "air");
			for (int s = -1; s <= 1; s += 2) { for (int q = 2; q <= 5; q++) { f.b(s * 5, q, -2, "iron_bars"); f.b(s * 5, q, 2, "iron_bars"); f.b(s * 3, q, 5, "purple_stained_glass"); } f.b(s * 3, 1, 7, "polished_blackstone_wall"); f.b(s * 3, 2, 7, "soul_lantern"); f.b(s * 5, 8, 5, "polished_blackstone_wall"); f.b(s * 5, 9, 5, "soul_lantern"); }
			for (int q = 20; q <= 24; q++) f.b(0, q, 5, "polished_blackstone_wall"); f.b(-1, 22, 5, "polished_blackstone_wall"); f.b(1, 22, 5, "polished_blackstone_wall");
			hollow(x, z, 3.9, -14, y0);
			int n = Math.max(3, ri((y0 + 14) / 5.0)); way(spiral(x, z, 2.7, 2.7, back, Math.PI * 2 * n, y0, -14), 1.3, 3, "deepslate_brick_slab", "deepslate_bricks", "deepslate_tiles");
			for (int y = -14; y <= y0 + 1; y++) set(x, y, z, Math.floorMod(y, 5) == 0 ? "pearlescent_froglight" : "polished_blackstone_bricks"); set(x, y0 + 2, z, "soul_lantern");
			// 카타콤: 구덩이를 둘러싼 방들과 구불구불한 통로
			double[][] nd = new double[8][]; for (int i = 0; i < 8; i++) { double a = A + i * 0.7854, q = 28 + (i % 2) * 7; nd[i] = new double[]{Math.cos(a) * q, Math.sin(a) * q}; }
			tunnel(X(R0 - 2, 0), Z(R0 - 2, 0), nd[0][0], nd[0][1], 3);
			for (int i = 0; i < 8; i++) { int j = (i + 1) % 8; tunnel(nd[i][0], nd[i][1], nd[j][0], nd[j][1], i % 2 == 0 ? 2.5 : -2.5); if (i % 2 == 0) { double a = A + i * 0.7854; tunnel(nd[i][0], nd[i][1], Math.cos(a) * 14, Math.sin(a) * 14, 1.5); } int w = i % 2 == 0 ? 4 : 3; for (int a = -w; a <= w; a++) for (int b = -w; b <= w; b++) for (int y = -13; y <= -9 - (Math.max(Math.abs(a), Math.abs(b)) == w ? 1 : 0); y++) dig(ri(nd[i][0]) + a, y, ri(nd[i][1]) + b); }
			for (int a = -17; a <= 17; a++) for (int b = -17; b <= 17; b++) for (int y = -40; y <= -9; y++) if (r(a, b) <= 13.4 + 2.4 * (rough(a, y, b, 101) - 0.5) - (y > -11 ? 2 * (y + 11) : 0)) dig(a, y, b);
			way(spiral(0, 0, 14.6, 14.6, A, Math.PI * 2, -14, -14), 1.8, 4, "deepslate_brick_slab", "deepslate_tiles", "polished_blackstone_bricks");
			way(spiral(0, 0, 13, 12, A + 0.35, Math.PI * 3.3, -14, -41), 1.6, 4, "deepslate_brick_slab", "deepslate_bricks", "cobbled_deepslate");
			for (int i = 0; i < 2; i++) { double a = A + 0.35 + Math.PI * 3.3 + 1.6 + i * 1.8; cave(Math.cos(a) * 24, -38, Math.sin(a) * 24, 7, 5, -41, 0.6, 105 + i); way(pts(Math.cos(a) * 10, -41, Math.sin(a) * 10, Math.cos(a) * 23, -41, Math.sin(a) * 23), 2, 4, "deepslate_brick_slab", "sculk", "cobbled_deepslate"); }
			seal(10, (a, b, c, k) -> b < -18 ? h(a, b, c) % 37 == 0 && k >= 0 ? "pearlescent_froglight" : k < 0 ? tone(a, b, c, "sculk", "cobbled_deepslate", "soul_soil") : tone(a, b, c, "sculk", "deepslate", "cobbled_deepslate", "polished_blackstone", "sculk")
					: k < 0 ? pick(h(a, b, c) >> 2, "deepslate_tiles", "cracked_deepslate_tiles", "gravel", "deepslate_tiles") : k == 0 && Math.floorMod(b, 2) == 0 && h(a, 1, c) % 3 == 0 ? "bone_block" : pick(h(a, b, c) >> 2, W));
			for (int i = 0; i < 8; i++) { int cx = ri(nd[i][0]), cz = ri(nd[i][1]), w = i % 2 == 0 ? 3 : 2;   // 방: 석관과 촛불
				for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) { col(cx + s * w, -13, -11, cz + t * w, "polished_blackstone_wall"); set(cx + s * w, -10, cz + t * w, "soul_lantern"); }
				if (i % 2 == 1) { for (int k = -1; k <= 1; k++) set(cx + k, -13, cz, "chiseled_deepslate"); set(cx, -12, cz, "skeleton_skull"); set(cx - 1, -12, cz, "candle[candles=3,lit=true]"); set(cx + 1, -12, cz, "candle[candles=4,lit=true]"); } else { set(cx, -9, cz, "iron_chain"); set(cx, -10, cz, "soul_lantern[hanging=true]"); } }
			// 구덩이 위의 출렁다리와 매달린 영혼 화로
			for (int k = 0; k < 2; k++) { double a = A + k * 1.5708; for (double q = -14; q <= 14; q += 0.3) for (double s = -2; s <= 2; s += 0.5) { int px = ri(Math.cos(a) * q - Math.sin(a) * s), pz = ri(Math.sin(a) * q + Math.cos(a) * s); if (r(px, pz) > 13) continue; if (Math.abs(s) <= 1.2) { set(px, -14, pz, "dark_oak_planks"); for (int y = -13; y <= -11; y++) set(px, y, pz, "air"); } else if (m.empty(px, -13, pz) && m.empty(px, -14, pz) && r(px, pz) > 4) { set(px, -14, pz, "dark_oak_planks"); set(px, -13, pz, "dark_oak_fence"); } } }
			for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { double q = r(a, b); if (q > 4.2) continue; set(a, -14, b, q < 1.5 ? "soul_soil" : "polished_blackstone_bricks"); for (int y = -13; y <= -11; y++) set(a, y, b, "air"); } set(0, -13, 0, "soul_campfire"); for (int s = -1; s <= 1; s += 2) { set(s * 2, -13, s * 2, "polished_blackstone_wall"); set(s * 2, -12, s * 2, "soul_lantern"); set(s * 2, -13, -s * 2, "polished_blackstone_wall"); set(s * 2, -12, -s * 2, "soul_lantern"); }
			for (int i = 0; i < 6; i++) { int px = ri(Math.cos(i * 1.047 + 0.4) * 3), pz = ri(Math.sin(i * 1.047 + 0.4) * 3); int len = 5 + h(i, 1, 1) % 12; for (int y = -15; y > -15 - len; y--) set(px, y, pz, "iron_chain"); set(px, -15 - len, pz, "soul_lantern[hanging=true]"); }
			disc(0, -41, 0, 5, "soul_soil"); hoop(0, -41, 0, 4, 5.4, "crying_obsidian"); cluster(0, -41, 0, 6, 9, 1.6, "pearlescent_froglight", "amethyst_block", "crying_obsidian"); for (int i = 0; i < 6; i++) { int px = ri(Math.cos(i * 1.047) * 7), pz = ri(Math.sin(i * 1.047) * 7); set(px, -41, pz, "soul_soil"); if (m.empty(px, -40, pz)) set(px, -40, pz, "soul_campfire"); }
			for (int i = 0; i < 2; i++) { double a = A + 0.35 + Math.PI * 3.3 + 1.6 + i * 1.8; cluster(Math.cos(a) * 27, -41, Math.sin(a) * 27, 5, 6, 1.3, "pearlescent_froglight", "amethyst_block"); }
			sign(f, 4, 7, "망자의 납골 광산", "영묘 안 계단으로", "내려가세요", "발밑 조심...");
			bell();
		}
		void tunnel(double x0, double z0, double x1, double z1, double bend) {
			double dx = x1 - x0, dz = z1 - z0, L = r(dx, dz); List<double[]> p = new java.util.ArrayList<>();
			for (int i = 0; i <= 12; i++) { double t = i / 12.0, o = Math.sin(t * Math.PI * 2) * bend; p.add(new double[]{x0 + dx * t - dz / L * o, -14, z0 + dz * t + dx / L * o}); }
			way(p, 1.45, 3, "deepslate_tile_slab", "deepslate_tiles", "cracked_deepslate_tiles", "polished_blackstone_bricks", "gravel");
		}
		/** 영혼의 종 */
		void bell() {
			Lot l = claim(55, 5, 1, 26, "polished_deepslate"); F f = new F(l); int y = f.y;
			for (int s = -1; s <= 1; s += 2) { for (int q = 1; q <= 14; q++) { int o = q > 9 ? (q - 9) / 2 : 0; f.b(s * (4 - o), q, -1, "polished_blackstone_bricks"); f.b(s * (5 - o), q, -1, W[q % 4]); if (q < 6) f.b(s * 4, q, -2, W[0]); if (q < 4) f.b(s * 4, q, 0, W[0]); } f.b(s * 5, 11, -1, "polished_blackstone_wall"); f.b(s * 5, 12, -1, "soul_lantern"); }
			f.fill(-3, 14, -1, 3, 14, -1, "polished_blackstone_bricks"); f.fill(-1, 15, -1, 1, 15, -1, "deepslate_tiles"); for (int q = 16; q <= 20; q++) f.b(0, q, -1, q == 20 ? "end_rod" : "polished_blackstone_wall"); f.b(0, 13, -1, "iron_chain"); f.b(0, 12, -1, "iron_chain");
			int x = f.wx(0, -1), z = f.wz(0, -1); for (int c = 6; c <= 11; c++) { double w = c == 6 ? 2.9 : c == 11 ? 1.1 : 2.3 - (c - 7) * 0.2; hoop(x, y + c, z, c == 11 ? -1 : w - 1, w, c == 6 ? "gilded_blackstone" : c == 9 ? "crying_obsidian" : "gold_block"); } f.b(0, 7, -1, "pearlescent_froglight"); f.b(0, 6, -1, "pearlescent_froglight"); f.b(0, 8, -1, "iron_chain"); f.b(0, 9, -1, "iron_chain"); f.b(0, 10, -1, "iron_chain");
			f.b(-3, 1, 3, "soul_campfire"); f.b(-3, 0, 3, "soul_soil"); for (int s = -1; s <= 1; s += 2) { f.b(s, 1, -3, "chiseled_deepslate"); f.b(s, 2, -3, "candle[candles=4,lit=true]"); }
			tech(f, "bell[attachment=floor,facing=front]", 0, 2, 3, 3, "영혼의 종", "울리면 근처의", "적이 드러납니다", "특산품은 장인에게");
		}
	}
}
