package com.elementalweapons.world.sky;

import java.util.List;

/** 원소 지역 일곱 마을의 설계도. 마을마다 땅 모양·길·집·상징물이 모두 다름 */
final class TownDesigns {
	private TownDesigns() {}

	static TownModel build(int cx, int Y, int cz, int rg, double[] gates, List<int[]> keep, List<int[]> gone) {
		TownModel m = new TownModel(cx, Y, cz, rg, gates);
		TownKit k = switch (rg) {
			case 0 -> new Elf(m); case 1 -> new Lake(m); case 2 -> new Storm(m); case 3 -> new Wind(m);
			case 4 -> new Forge(m); case 5 -> new Temple(m); default -> new Gothic(m);
		};
		k.design(keep, gone);
		m.finish();
		short[] before = m.copy();
		TownMineDesigns.of(m).mine();
		m.finish();
		m.fresh(before);
		return m;
	}

	// =====================================================================
	/** 꽃의 숲 — 엘프 수목 마을: 거대한 세계수, 나무 위 집과 출렁다리, 버섯집, 꽃밭 */
	private static final class Elf extends TownKit {
		Elf(TownModel m) { super(m); }
		static final String[] LEAF = {"cherry_leaves", "ew:blossom_leaves", "cherry_leaves", "flowering_azalea_leaves"};

		@Override void design(List<int[]> keep, List<int[]> gone) {
			for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) plan[TownModel.col(x, z)] = r(x, z) < 22 ? 0 : ri(2.4 * SkyLayout.vnoise(x / 15.0 + 40, z / 15.0 + 40, 5) * Math.min(1, (r(x, z) - 22) / 10));
			gatePaths(15, 1.8, 4); ring(15, 1.8); ring(38, 1.5);
			double a0 = 0.35;
			int[][] th = new int[4][];
			for (int i = 0; i < 4; i++) {   // 나무 위 집 자리
				double a = a0 + Math.toRadians(25 + i * 62);
				for (int t = 0; t < 30 && th[i] == null; t++) {
					double aa = a + (t % 6 - 2.5) * 0.05, q = 27 + t / 6;
					int x = ri(Math.cos(aa) * q), z = ri(Math.sin(aa) * q);
					if (free(x, z, 2)) { take(x, z, 2); th[i] = new int[]{x, z}; }
				}
			}
			List<Lot> shops = around(25, 5, 5, a0 + 0.15);
			List<Lot> homes = around(48, 12, 6, 0.2), small = around(59, 14, 4, 0.05);
			for (Lot l : shops) doorstep(l, 1.2);
			for (Lot l : homes) doorstep(l, 1.2);
			ground((x, z, q, p, e) -> p ? pick(h(x, 1, z) >> 2, "dirt_path", "dirt_path", "moss_block", "dirt_path", "coarse_dirt") : h(x, 2, z) % 11 == 0 ? "moss_block" : "ew:blossom_grass", keep, gone);
			worldTree(a0, th);
			for (int i = 0; i < 4; i++) if (th[i] != null) treeHouse(th[i][0], th[i][1], i);
			for (int i = 0; i < shops.size(); i++) if (i < 2) shop(shops.get(i), i == 1, "ew:blossom_log", "ew:blossom_planks", "stripped_cherry_log", LEAF[0], LEAF[1], "lantern", "cherry_fence"); else leafHut(shops.get(i));
			for (int i = 0; i < homes.size(); i++) if (i % 3 == 2) leafHut(homes.get(i)); else mushroom(homes.get(i), i % 3 == 0);
			for (int i = 0; i < small.size(); i++) { Lot l = small.get(i); int y = g(l.x(), l.z());
				if (i % 4 == 3) pond(l.x(), l.z()); else tree(l.x(), y, l.z(), 7 + h(l.x(), 1, l.z()) % 5, 4.6, "ew:blossom_log", LEAF); }
			gates(62, (cx, cz, tx, tz, i) -> {   // 살아 있는 나무 아치
				for (double t = -6; t <= 6; t += 0.4) { int x = ri(cx + tx * t), z = ri(cz + tz * t); double y = g(x, z) + 9 * Math.sqrt(Math.max(0, 1 - t * t / 38));
					ball(x, y, z, 1.1, 1.1, "ew:blossom_log"); if (y > g(x, z) + 5) leaves(x, y + 1, z, 2.4, 1.8, LEAF); }
				for (int s = -1; s <= 1; s += 2) { int x = ri(cx + tx * 5.5 * s), z = ri(cz + tz * 5.5 * s); col(x, g(x, z), g(x, z) + 4, z, "ew:blossom_log"); }
				int x = ri(cx), z = ri(cz), y = g(x, z); col(x, y + 6, y + 7, z, "iron_chain"); set(x, y + 5, z, "lantern[hanging=true]");
			});
			along(9, 14, 72, (x, y, z) -> {   // 휘어진 나무 가로등
				col(x, y + 1, y + 4, z, "cherry_fence"); int dx = isPath(x + 1, z) ? 1 : isPath(x - 1, z) ? -1 : 0, dz = dx != 0 ? 0 : isPath(x, z + 1) ? 1 : -1;
				set(x + dx, y + 4, z + dz, "cherry_fence"); set(x + dx, y + 3, z + dz, "lantern[hanging=true]");
			});
			for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) {   // 물결처럼 색이 바뀌는 꽃밭
				double q = r(x, z);
				if (q < 17 || q > RO || isPath(x, z) || isBusy(x, z) || m.ground[TownModel.col(x, z)] == Integer.MIN_VALUE || !m.empty(x, g(x, z) + 1, z)) continue;
				double n = SkyLayout.vnoise(x / 9.0, z / 9.0, 31); int k = h(x, 5, z) % 100;
				if (k > 55) continue;
				set(x, g(x, z), z, "grass_block");
				String[] f = n < 0.3 ? new String[]{"allium", "allium", "pink_tulip"} : n < 0.5 ? new String[]{"poppy", "oxeye_daisy", "pink_petals[flower_amount=4]"} : n < 0.7 ? new String[]{"pink_petals[flower_amount=4]", "wildflowers[flower_amount=4]", "short_grass"} : new String[]{"lily_of_the_valley", "azure_bluet", "white_tulip"};
				set(x, g(x, z) + 1, z, f[k % 3]);
			}
			welcome(PlaceNames.TOWN[0], PlaceNames.REGION[0], "세계수의 품", "상인 · 대장장이");
		}

		void worldTree(double a0, int[][] th) {
			for (int y = -2; y <= 34; y++) for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) {
				double q = r(x, z), a = Math.atan2(z, x), rad = (5 - y * 0.05 + 6 * Math.exp(-(y + 0.0) / 1.8) * Math.pow(Math.max(0, Math.cos(a * 3 + 0.4)), 2)) * (1 + 0.1 * Math.sin(a * 5 + y * 0.18));
				if (q <= rad) set(x, y, z, h(x, y, z) % 9 == 0 ? "moss_block" : "ew:blossom_log");
			}
			for (int i = 0; i < 8; i++) {   // 큰 가지 + 구름 같은 꽃잎 지붕
				double a = i * Math.PI / 4 + 0.2, len = 15 + (i % 3) * 2, y = 33 + (i % 2) * 4;
				line(Math.cos(a) * 3, 24 + i % 3 * 2, Math.sin(a) * 3, Math.cos(a) * len, y, Math.sin(a) * len, 1.3, "ew:blossom_log");
				leaves(Math.cos(a) * len, y + 2, Math.sin(a) * len, 9, 5.5, LEAF);
				for (int k = 0; k < 3; k++) { int x = ri(Math.cos(a + k * 0.22) * (len - k * 3)), z = ri(Math.sin(a + k * 0.22) * (len - k * 3)); int b = ri(y - 3); while (b < y + 6 && m.empty(x, b, z)) b++;
					if (b < y + 6) { for (int c = 1; c <= 3 + k * 2; c++) m.setIfEmpty(x, b - c, z, "iron_chain"); m.setIfEmpty(x, b - 4 - k * 2, z, "lantern[hanging=true]"); } }
			}
			leaves(0, 45, 0, 13, 9, LEAF); leaves(0, 38, 0, 15, 6, LEAF);
			// 나선 계단 (반 칸씩) + 전망대
			for (double t = 0; t <= 1; t += 0.002) {
				double a = a0 + t * Math.PI * 2; int hh = ri(t * 26); 
				for (double q = 5.2; q <= 9; q += 0.5) { int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q), y = hh / 2;
					for (int c = 1; c <= 4; c++) if (r(x, z) > 5.6) set(x, y + c + (hh % 2), z, "air");
					set(x, hh % 2 == 1 ? y + 1 : y, z, hh % 2 == 1 ? "cherry_slab[type=bottom]" : "cherry_planks"); }
			}
			for (double t = 0.03; t <= 0.98; t += 0.004) { double a = a0 + t * Math.PI * 2; int x = ri(Math.cos(a) * 9.8), z = ri(Math.sin(a) * 9.8), y = ri(t * 26) / 2; if (y > 1) { set(x, y, z, "cherry_planks"); m.setIfEmpty(x, y + 1, z, "cherry_fence"); } }
			for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) {
				double q = r(x, z), t = Math.floorMod((int) Math.toDegrees(Math.atan2(z, x) - a0), 360) / 360.0;
				if (q < 5 || q > 12.4 || t > 0.66 || !(m.get(x, 13, z) == null || m.empty(x, 13, z))) continue;
				set(x, 13, z, "cherry_planks"); if (q > 11.4 || t > 0.65) set(x, 14, z, "cherry_fence");
			}
			for (int[] p : th) if (p != null) rope(p[0], p[1]);
		}
		void rope(int hx, int hz) {
			double L = r(hx, hz), ux = hx / L, uz = hz / L;
			for (double s = 10.5; s <= L - 4; s += 0.25) { double t = (s - 10.5) / (L - 14.5); double y = 13 - 1.6 * Math.sin(t * Math.PI); int hh = ri(y * 2);
				for (int k = -2; k <= 2; k++) { int x = ri(ux * s - uz * k), z = ri(uz * s + ux * k);
					if (Math.abs(k) == 2) { if (s > 12.6 && s < L - 6.4) { set(x, (hh + 1) / 2, z, "cherry_planks"); set(x, (hh + 1) / 2 + 1, z, "cherry_fence"); } continue; }
					for (int c = 1; c <= 3; c++) set(x, 13 + c, z, "air");
					set(x, (hh + 1) / 2, z, hh % 2 == 1 ? "cherry_slab[type=bottom]" : "cherry_planks"); } }
		}
		void treeHouse(int x, int z, int i) {
			int g = g(x, z);
			for (int y = g; y <= 12; y++) disc(x, y, z, y < g + 3 ? 2.6 : 1.8, "ew:blossom_log");
			disc(x, 12, z, 4.5, "ew:blossom_planks"); 
			for (int a = -6; a <= 6; a++) for (int b = -6; b <= 6; b++) { double q = r(a, b); if (q > 6.3) continue; set(x + a, 13, z + b, "cherry_planks"); boolean door = a * -x + b * -z > 0 && Math.abs(a * z - b * x) / r(x, z) < 2; if (q > 5.4 && !door) set(x + a, 14, z + b, "cherry_fence"); }
			for (int y = 14; y <= 17; y++) for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { double q = r(a, b); if (q > 4.3) continue;
				boolean door = (a * -x + b * -z) / r(x, z) > 2.5 && Math.abs(a * z - b * x) / r(x, z) < 1.1 && y < 17;
				set(x + a, y, z + b, q <= 3.2 || door ? "air" : y == 15 && h(a, 1, b) % 3 == 0 ? "pink_stained_glass" : (a == 0 || b == 0) ? "stripped_cherry_log" : "birch_planks"); }
			cone(x, 18, z, 6.2, 8, "cherry_planks", "ew:blossom_planks", LEAF[0]);
			set(x, 17, z, "lantern[hanging=true]"); set(x, 18, z, "cherry_planks"); F f = new F(x, 13, z, new Lot(x, z, Math.abs(x) > Math.abs(z) ? (x > 0 ? 1 : 3) : (z > 0 ? 2 : 0), 1).f());
			f.b(1, 1, -1, "pink_bed[facing=back,part=foot]"); f.b(1, 1, -2, "pink_bed[facing=back,part=head]"); f.b(-1, 1, -2, "bookshelf"); f.b(-2, 1, -1, "barrel");
			double a = Math.atan2(z, x);
			line(x + Math.cos(a) * 4.6, 13, z + Math.sin(a) * 4.6, x + Math.cos(a) * 5, 28, z + Math.sin(a) * 5, 1.1, "ew:blossom_log");
			leaves(x + Math.cos(a) * 3, 29, z + Math.sin(a) * 3, 7.5, 4.5, LEAF);
			for (int k = 0; k < 4; k++) { int lx = x + ri(Math.cos(k * 1.57 + 0.78) * 5), lz = z + ri(Math.sin(k * 1.57 + 0.78) * 5); m.setIfEmpty(lx, 12, lz, "iron_chain"); m.setIfEmpty(lx, 11, lz, "lantern[hanging=true]"); }
		}
		void mushroom(Lot l, boolean red) {
			F f = new F(l); int y = f.y;
			tube(l.x(), y + 1, y + 6, l.z(), 4.3, "mushroom_stem"); disc(l.x(), y, l.z(), 4, "cherry_planks");
			String cap = red ? "red_mushroom_block" : "brown_mushroom_block";
			for (int c = 0; c <= 6; c++) { double rr = 7.2 * Math.sqrt(Math.max(0, 1 - c * c / 44.0)); for (int a = -8; a <= 8; a++) for (int b = -8; b <= 8; b++) { double q = r(a, b); if (q > rr) continue;
				boolean shell = q > rr - 1.5 || c >= 5; if (c == 0 && q <= 6.4) { if (q > 3.4) set(l.x() + a, y + 6, l.z() + b, "mushroom_stem"); continue; }
				if (shell) set(l.x() + a, y + 6 + c, l.z() + b, SkyLayout.vnoise((l.x() + a) / 2.2, (l.z() + b) / 2.2 + c, 9) > 0.74 ? "shroomlight" : cap); } }
			f.door(0, 1, 4, "cherry"); f.b(0, 3, 4, "shroomlight");
			for (int s = -1; s <= 1; s += 2) { f.b(s * 4, 2, 0, "pink_stained_glass"); f.b(s * 4, 3, 0, "pink_stained_glass"); }
			f.b(2, 1, -1, "red_bed[facing=back,part=foot]"); f.b(2, 1, -2, "red_bed[facing=back,part=head]"); f.b(-2, 1, -2, "crafting_table"); f.b(-3, 1, 0, "barrel"); f.b(0, 1, -3, "bookshelf");
			f.b(0, 5, 0, "lantern[hanging=true]"); f.b(0, 6, 0, "mushroom_stem"); f.b(-2, 1, 6, "potted_flowering_azalea_bush"); f.b(2, 1, 6, "potted_red_tulip");
		}
		void leafHut(Lot l) {
			F f = new F(l);
			f.room(3, -3, 3, 1, 4, "ew:blossom_log", "cherry_planks", "birch_planks"); f.fill(-3, 1, -3, 3, 1, 3, "mossy_cobblestone"); f.fill(-2, 1, -2, 2, 1, 2, "air");
			f.gable(4, -4, 4, 5, 1, "cherry", LEAF[0], "birch_planks");
			for (int s = 0; s < 4; s++) for (int d = -4; d <= 4; d++) for (int k = -1; k <= 1; k += 2) if (h(f.wx(s, d), k, f.wz(s, d)) % 3 != 0) f.b(k * (4 - s), 6 + s, d, LEAF[(s + d + 8) % 4]);
			f.door(0, 1, 3, "cherry"); f.b(-2, 2, 3, "glass_pane"); f.b(2, 2, 3, "glass_pane"); f.b(3, 2, 0, "glass_pane"); f.b(-3, 2, 0, "glass_pane");
			f.live(3, -3, 1, 4, "magenta", "cherry", "lantern");
		}
		void pond(int x, int z) {
			int y = g(x, z);
			for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { double q = r(a, b); if (q > 4.4) continue; set(x + a, y, z + b, q <= 3.2 ? "water" : "moss_block"); set(x + a, y - 1, z + b, q <= 2 ? "water" : "clay"); set(x + a, y - 2, z + b, "clay");
				if (q <= 3 && h(a, 3, b) % 4 == 0) set(x + a, y + 1, z + b, "lily_pad"); }
		}
	}

	// =====================================================================
	/** 푸른 숲 — 호수 마을: 큰 호수 위 원형 나무 길, 물 위 집, 가운데 섬의 등대 궁전, 배 */
	private static final class Lake extends TownKit {
		Lake(TownModel m) { super(m); }
		final boolean[] deck = new boolean[(2 * S + 1) * (2 * S + 1)];
		double shore(int x, int z) { double a = Math.atan2(z, x); return 50 + 2.6 * Math.sin(3 * a) + 1.8 * Math.sin(5 * a + 1); }
		void plank(double x0, double z0, double x1, double z1, double w) { int n = (int) (r(x1 - x0, z1 - z0) * 3) + 1; for (int i = 0; i <= n; i++) { double x = x0 + (x1 - x0) * i / n, z = z0 + (z1 - z0) * i / n;
			for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) if (r(ri(x) + a - x, ri(z) + b - z) <= w && TownModel.inside(ri(x) + a, ri(z) + b)) deck[TownModel.col(ri(x) + a, ri(z) + b)] = true; } }

		@Override void design(List<int[]> keep, List<int[]> gone) {
			for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) { double q = r(x, z), s = shore(x, z); plan[TownModel.col(x, z)] = q <= 12.5 ? 1 : q < s ? -Math.min(7, 1 + (int) Math.min((s - q) / 2.2, (q - 12.5) / 1.2)) : 0; }
			gatePaths(29, 2, 0);
			for (double a : m.gates) { plank(Math.cos(a) * (shore(ri(Math.cos(a) * 50), ri(Math.sin(a) * 50)) + 1), Math.sin(a) * (shore(ri(Math.cos(a) * 50), ri(Math.sin(a) * 50)) + 1), Math.cos(a) * 28, Math.sin(a) * 28, 2.2); }
			for (double a = 0; a < 6.3; a += 0.03) plank(Math.cos(a) * 29, Math.sin(a) * 29, Math.cos(a + 0.03) * 29, Math.sin(a + 0.03) * 29, 2.3);
			for (int i = 0; i < 4; i++) { double a = m.gates.length > 0 ? m.gates[0] + i * Math.PI / 2 : i; plank(Math.cos(a) * 28, Math.sin(a) * 28, Math.cos(a) * 11.5, Math.sin(a) * 11.5, 2.2); }
			boolean[] land = m.path.clone();
			for (int i = 0; i < deck.length; i++) if (deck[i]) m.path[i] = true;
			int[] p0 = plan.clone();
			List<Lot> homes = around(39, 12, 5, 0.12);
			System.arraycopy(p0, 0, plan, 0, plan.length);
			List<Lot> bank = around(58, 13, 5, 0.3);
			for (Lot l : bank) doorstep(l, 1.2);
			for (int i = 0; i < land.length; i++) if (deck[i] && plan[i] < 0) m.path[i] = false;
			ground((x, z, q, p, e) -> plan[TownModel.col(x, z)] < 0 ? pick(h(x, 1, z) >> 2, "sand", "clay", "prismarine", "sand", h(x, 4, z) % 5 == 0 ? "sea_lantern" : "gravel") : q < 13 ? (((int) q) % 3 == 0 ? "dark_prismarine" : "prismarine_bricks")
					: p ? pick(h(x, 1, z) >> 2, "prismarine_bricks", "stone_bricks", "stone_bricks", "prismarine") : q < shore(x, z) + 2.5 ? pick(h(x, 1, z) >> 3, "sand", "sand", "ew:azure_grass") : "ew:azure_grass", keep, gone);
			for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) { int c = TownModel.col(x, z); if (r(x, z) >= RI) continue;   // 물 채우기
				if (plan[c] < 0) { for (int y = plan[c] + 1; y <= 0; y++) set(x, y, z, "water"); if (plan[c] < -2 && h(x, 6, z) % 9 == 0) set(x, plan[c] + 1, z, "seagrass"); if (!deck[c] && !isBusy(x, z) && r(x, z) > 33 && h(x, 7, z) % 23 == 0) set(x, 1, z, "lily_pad"); }
				if (deck[c]) { set(x, 1, z, (h(x, 2, z) % 6 == 0) ? "ew:azure_planks" : "spruce_planks"); if (plan[c] < 0 && Math.floorMod(x, 6) == 0 && Math.floorMod(z, 6) == 0) col(x, plan[c], 0, z, "spruce_log"); } }
			for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) { int c = TownModel.col(x, z);   // 다리 끝 턱 없애기: 땅 쪽에 반 칸
				if (r(x, z) > RI || deck[c] || !land[c] || plan[c] != 0) continue;
				if (deck[TownModel.col(x + 1, z)] || deck[TownModel.col(x - 1, z)] || deck[TownModel.col(x, z + 1)] || deck[TownModel.col(x, z - 1)]) m.setIfEmpty(x, 1, z, "spruce_slab[type=bottom]"); }
			int k = 0;
			for (Lot l : homes) { k++;
				double L = r(l.x(), l.z()); for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { set(l.x() + x, 1, l.z() + z, "spruce_planks"); if (Math.abs(x) == 4 && Math.abs(z) == 4) { int c = TownModel.col(l.x() + x, l.z() + z); col(l.x() + x, plan[c], 0, l.z() + z, "spruce_log"); } }
				for (double s = 31; s < L; s += 0.3) for (int w = -1; w <= 1; w++) { int x = ri(l.x() / L * s - l.z() / L * w), z = ri(l.z() / L * s + l.x() / L * w); set(x, 1, z, "spruce_planks"); deck[TownModel.col(x, z)] = true; }
				if (k <= 2) { shopOnDeck(l, k == 2); continue; }
				stilt(l, 1, k); if (k % 2 == 0) boat(ri(l.x() / L * 46.5), ri(l.z() / L * 46.5), k);
			}
			for (int i = 0; i < bank.size(); i++) { Lot l = bank.get(i); if (i % 3 == 1) willow(l.x(), g(l.x(), l.z()), l.z()); else stilt(l, 0, i + 5); }
			railing(); palace();
			gates(62, (cx, cz, tx, tz, i) -> { for (int s = -1; s <= 1; s += 2) { int x = ri(cx + tx * 4.5 * s), z = ri(cz + tz * 4.5 * s), y = g(x, z); tube(x, y, y + 7, z, 1.6, "prismarine_bricks", "prismarine"); set(x, y + 4, z, "sea_lantern"); cone(x, y + 8, z, 2.4, 4, "dark_prismarine"); set(x, y + 12, z, "sea_lantern"); }
				for (double t = -4; t <= 4; t += 0.5) { int x = ri(cx + tx * t), z = ri(cz + tz * t); set(x, g(ri(cx), ri(cz)) + 7 + (Math.abs(t) < 2 ? 1 : 0), z, "dark_prismarine"); } });
			along(10, 52, 73, (x, y, z) -> { if (!m.empty(x, y + 1, z)) return; col(x, y + 1, y + 3, z, "prismarine_wall"); set(x, y + 4, z, "sea_lantern"); set(x, y + 5, z, "dark_prismarine_slab"); });
			scatter(6, 3, 53, 78, 1, (x, y, z) -> { if (!m.empty(x, y + 1, z)) return; if (h(x, 1, z) % 5 == 0 && r(x, z) > 64) { willow(x, y, z); return; } set(x, y, z, "grass_block"); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (h(x + a, 2, z + b) % 3 != 0 && g(x + a, z + b) == y && plan[TownModel.col(x + a, z + b)] >= 0) { set(x + a, y, z + b, "grass_block"); m.setIfEmpty(x + a, y + 1, z + b, pick(h(x + a, 1, z + b) >> 2, "blue_orchid", "cornflower", "azure_bluet", "fern")); } });
			welcome(PlaceNames.TOWN[1], PlaceNames.REGION[1], "물 위의 도시", "상인 · 대장장이");
		}
		void shopOnDeck(Lot l, boolean smith) { int c = TownModel.col(l.x(), l.z()), old = m.ground[c]; m.ground[c] = 1; shop(l, smith, "stripped_spruce_log", "spruce_planks", "dark_prismarine", smith ? "cyan_wool" : "blue_wool", "white_wool", "lantern", "spruce_fence"); m.ground[c] = old; }
		void railing() {
			for (int x = -52; x <= 52; x++) for (int z = -52; z <= 52; z++) { int c = TownModel.col(x, z); if (!deck[c] || plan[c] >= 0 || !m.empty(x, 2, z)) continue;
				boolean edge = false; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { var s = m.get(x + d[0], 1, z + d[1]); if ((s == null || s.isAir() || s == TownModel.st("lily_pad")) && plan[TownModel.col(x + d[0], z + d[1])] < 0) edge = true; }
				if (!edge) continue; set(x, 2, z, "spruce_fence"); if (Math.floorMod(x * 3 + z * 5, 17) == 0) { set(x, 3, z, "spruce_fence"); set(x, 4, z, "lantern"); } }
		}
		void stilt(Lot l, int up, int k) {
			F f = new F(l.x(), up == 1 ? 1 : g(l.x(), l.z()), l.z(), l.f());
			boolean two = k % 3 == 0; int top = two ? 7 : 4;
			f.room(3, -4, 2, 1, top, "ew:azure_log", "spruce_planks", k % 2 == 0 ? "white_terracotta" : "light_blue_terracotta"); if (two) { f.fill(-2, 4, -3, 2, 4, 1, "spruce_planks"); f.fill(-3, 4, -4, 3, 4, -4, "stripped_spruce_log[axis=w]"); f.fill(-3, 4, 2, 3, 4, 2, "stripped_spruce_log[axis=w]"); for (int q = 1; q <= 4; q++) f.b(-2, q, 1, "ladder[facing=back]"); }
			f.gable(4, -5, 3, top + 1, k % 2 == 0 ? 2 : 1, "dark_prismarine", "dark_prismarine", "spruce_planks");
			f.door(0, 1, 2, "spruce");
			for (int q = 2; q <= top; q += 4) for (int s = -1; s <= 1; s += 2) { f.b(s * 3, q, -1, "light_blue_stained_glass_pane"); f.b(s * 3, q, -2, "light_blue_stained_glass_pane"); f.b(s * 2, q, 2, "light_blue_stained_glass_pane"); f.b(s, q, -4, "light_blue_stained_glass_pane"); }
			f.live(3, -4, 1, two ? 3 : 4, "light_blue", "spruce", "lantern");
			f.b(3, 1, 4, "barrel"); f.b(-3, 1, 4, "spruce_fence"); f.b(-3, 2, 4, "lantern");
		}
		void boat(int x, int z, int k) {
			if (plan[TownModel.col(x, z)] > -2) return;
			F f = new F(x, 0, z, k % 4);
			for (int d = -3; d <= 3; d++) { int w = Math.abs(d) == 3 ? 0 : 1; for (int a = -w; a <= w; a++) if (plan[TownModel.col(f.wx(a, d), f.wz(a, d))] < 0) f.b(a, 0, d, "dark_oak_planks"); if (w == 1) { f.b(-1, 1, d, "dark_oak_slab"); f.b(1, 1, d, "dark_oak_slab"); } }
			f.b(0, 1, 3, "dark_oak_stairs[facing=back]"); f.b(0, 1, -3, "dark_oak_stairs[facing=front]");
			for (int q = 1; q <= 7; q++) f.b(0, q, 0, "spruce_fence");
			for (int q = 3; q <= 6; q++) for (int d = 1; d <= 7 - q; d++) f.b(0, q, -d, k % 4 < 2 ? "white_wool" : "light_blue_wool");
		}
		void willow(int x, int y, int z) {
			col(x, y + 1, y + 8, z, "ew:azure_log"); leaves(x, y + 9, z, 5, 3, "ew:azure_leaves");
			for (int i = 0; i < 16; i++) { double a = i * 0.393; int lx = x + ri(Math.cos(a) * 4.4), lz = z + ri(Math.sin(a) * 4.4), len = 3 + h(lx, 1, lz) % 4; for (int c = 0; c < len; c++) if (y + 8 - c > g(lx, lz) + 1) m.setIfEmpty(lx, y + 8 - c, lz, "ew:azure_leaves"); }
		}
		void palace() {
			String[] P = {"prismarine_bricks", "prismarine_bricks", "prismarine"};
			hoop(0, 1, 0, 11.6, 13, "dark_prismarine");
			tube(0, 2, 18, 0, 7, P); tube(0, 19, 29, 0, 5, P);
			hoop(0, 18, 0, 5, 8.6, "dark_prismarine"); hoop(0, 19, 0, 7.6, 8.6, "prismarine_wall"); hoop(0, 10, 0, 6, 7.6, "dark_prismarine"); disc(0, 10, 0, 6, "dark_prismarine"); disc(0, 1, 0, 6, "dark_prismarine");
			hoop(0, 29, 0, 3.4, 6.4, "dark_prismarine"); hoop(0, 30, 0, 5.4, 6.4, "prismarine_wall");
			for (int y = 30; y <= 34; y++) { disc(0, y, 0, 2, "sea_lantern"); for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3; set(ri(Math.cos(a) * 4), y, ri(Math.sin(a) * 4), "dark_prismarine"); } hoop(0, y, 0, 3.2, 4.2, "light_blue_stained_glass"); }
			cone(0, 35, 0, 6.4, 13, "dark_prismarine"); set(0, 48, 0, "sea_lantern"); set(0, 49, 0, "waxed_lightning_rod");
			for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4 + Math.PI / 8; for (int y = 5; y <= 25; y += y == 13 ? 8 : 4) { if (y == 17) continue; double q = y < 18 ? 6.6 : 4.6; int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q); for (int c = 0; c < 2; c++) if (!m.empty(x, y + c, z)) set(x, y + c, z, "light_blue_stained_glass"); } }
			double a0 = m.gates.length > 0 ? m.gates[0] : 0;
			for (int i = 0; i < 4; i++) { double a = a0 + i * Math.PI / 2;   // 문 네 곳
				for (double q = 5.4; q <= 7.6; q += 0.3) for (double w = -1; w <= 1; w += 0.5) for (int y = 2; y <= 5 - Math.abs(ri(w)); y++) set(ri(Math.cos(a) * q - Math.sin(a) * w), y, ri(Math.sin(a) * q + Math.cos(a) * w), "air");
				double b = a + Math.PI / 4; int tx = ri(Math.cos(b) * 9.4), tz = ri(Math.sin(b) * 9.4);   // 작은 탑 + 폭포
				tube(tx, 1, 13, tz, 2.4, P); cone(tx, 14, tz, 3.2, 7, "dark_prismarine"); set(tx, 21, tz, "sea_lantern"); set(tx, 8, tz, "sea_lantern");
				int fx = ri(Math.cos(b) * 15), fz = ri(Math.sin(b) * 15);
				for (double q = 11; q <= 14; q += 0.4) { int x = ri(Math.cos(b) * q), z = ri(Math.sin(b) * q); set(x, 11, z, "prismarine_bricks"); }
				if (plan[TownModel.col(fx, fz)] < 0) { set(fx, 12, fz, "water"); for (int y = 11; y >= 1; y--) set(fx, y, fz, "water[level=8]"); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { m.setIfEmpty(fx + d[0], 12, fz + d[1], "prismarine_bricks"); } }
			}
			for (int y = 2; y <= 18; y++) set(0, y, -5, "ladder[facing=south]"); for (int x = -1; x <= 1; x++) for (int y = 2; y <= 18; y++) set(x, y, -6, "prismarine_bricks"); set(0, 18, -5, "ladder[facing=south]");
			disc(0, 18, 0, 4, "dark_prismarine"); set(0, 9, 0, "sea_lantern"); set(3, 9, 0, "sea_lantern"); set(-3, 9, 0, "sea_lantern"); disc(0, 1, 0, 2, "sea_lantern");
			for (int c = -1; c <= 1; c++) for (int y = 19; y <= 21; y++) { set(5, y, c, "air"); set(-5, y, c, "air"); set(4, y, c, "air"); set(-4, y, c, "air"); }
		}
	}

	// =====================================================================
	/** 뇌운 고원 — 피뢰 요새: 팔각 성벽과 구리 탑, 가운데 거대한 번개 탑, 바둑판 공방 거리, 회로 무늬 바닥 */
	private static final class Storm extends TownKit {
		Storm(TownModel m) { super(m); rock = "deepslate"; }
		static final String[] D = {"deepslate_bricks", "deepslate_bricks", "deepslate_tiles", "cracked_deepslate_bricks"};
		static double oct(double x, double z) { double k = 0.70710678; return Math.max(Math.max(Math.abs(x), Math.abs(z)), Math.max(Math.abs(x + z), Math.abs(x - z)) * k); }

		@Override void design(List<int[]> keep, List<int[]> gone) {
			gatePaths(12, 2.4, 0);
			for (int x = -45; x <= 45; x++) for (int z = -45; z <= 45; z++) { double o = oct(x, z); if (o < 15 || o >= 35 && o < 39) m.path[TownModel.col(x, z)] = true; }
			List<Lot> shops = stores(24, 0.6), in = around(26, 8, 5, 0.2), out = around(47, 14, 6, 0.1);
			in.addAll(grid(5, 5, 20, 30)); out.addAll(grid(10, 6, 43, 47));
			for (Lot l : shops) doorstep(l, 1.5); for (Lot l : in) doorstep(l, 1); for (Lot l : out) doorstep(l, 1.5);
			ground((x, z, q, p, e) -> { double o = oct(x, z);
				if (q > RI) return p ? "deepslate_tiles" : "ew:storm_grass";
				if (p) return e ? "waxed_cut_copper" : o < 15 && (Math.abs(o - 12) < 0.6 || Math.abs(x) == Math.abs(z) || x == 0 || z == 0) ? "waxed_copper_block" : h(x, 3, z) % 29 == 0 ? "ochre_froglight" : pick(h(x, 1, z) >> 2, "polished_deepslate", "deepslate_tiles", "polished_deepslate");
				if (o < 55 && (Math.floorMod(x, 11) == 0 && Math.floorMod(z + x / 11 * 3, 13) > 4 || Math.floorMod(z, 11) == 0 && Math.floorMod(x, 13) > 7)) return Math.floorMod(x + z, 11) == 0 ? "ochre_froglight" : "waxed_exposed_cut_copper";   // 회로 무늬
				return o < 56 ? pick(h(x, 1, z) >> 2, "tuff", "cobbled_deepslate", "tuff_bricks", "ew:storm_grass") : "ew:storm_grass"; }, keep, gone);
			wall(); tesla();
			for (int i = 0; i < shops.size(); i++) shop(shops.get(i), i == 1, "deepslate_brick_wall", "polished_deepslate", "waxed_cut_copper", "yellow_wool", "gray_wool", "lantern", "iron_bars");
			for (int i = 0; i < in.size(); i++) if (i % 3 == 1) tank(in.get(i)); else hall(in.get(i), 4, 4, i);
			for (int i = 0; i < out.size(); i++) if (i % 4 == 2) tank(out.get(i)); else hall(out.get(i), 4, 5, i);
			along(9, 14, 74, (x, y, z) -> { if (!m.empty(x, y + 1, z)) return; col(x, y + 1, y + 3, z, "deepslate_tile_wall"); set(x, y + 4, z, "waxed_copper_bulb[lit=true]"); set(x, y + 5, z, "waxed_lightning_rod"); });
			scatter(9, 4, 40, 78, 2, (x, y, z) -> { if (!m.empty(x, y + 1, z) || Math.abs(oct(x, z) - 57) < 4) return; if (r(x, z) > 64) { int H = 3 + h(x, 1, z) % 6; for (int c = 0; c <= H; c++) disc(x, y + c, z, 1.6 - c * 1.4 / H, c % 3 == 2 ? "amethyst_block" : "deepslate"); set(x, y + H + 1, z, "amethyst_cluster"); } else { set(x, y + 1, z, "waxed_chiseled_copper"); set(x, y + 2, z, "waxed_lightning_rod"); set(x + 1, y + 1, z, "barrel"); } });
			welcome(PlaceNames.TOWN[2], PlaceNames.REGION[2], "번개를 모으는 도시", "상인 · 대장장이");
		}
		void wall() {
			for (int x = -64; x <= 64; x++) for (int z = -64; z <= 64; z++) { double o = oct(x, z); if (o < 55 || o >= 59 || r(x, z) > RI) continue; int y0 = g(x, z); boolean gate = isPath(x, z);
				for (int y = gate ? y0 + 7 : y0 + 1; y <= y0 + 9; y++) set(x, y, z, y == y0 + 8 ? "waxed_cut_copper" : pick(h(x, y, z) >> 2, D));
				boolean rim = o < 56 || o >= 58; if (rim) { set(x, y0 + 10, z, o < 56 ? "deepslate_brick_wall" : "deepslate_bricks"); if (o >= 58 && Math.floorMod(x + z, 4) < 2) set(x, y0 + 11, z, "deepslate_tile_slab"); } }
			for (int i = 0; i < 8; i++) { double a = Math.PI / 8 + i * Math.PI / 4; int x = ri(Math.cos(a) * 60), z = ri(Math.sin(a) * 60), y = g(x, z);
				if (isPath(x, z)) continue;
				tube(x, y, y + 16, z, 4.4, D); hoop(x, y + 6, z, 3.4, 4.8, "waxed_cut_copper"); hoop(x, y + 16, z, 3, 5.4, "waxed_cut_copper"); disc(x, y + 9, z, 3.4, "polished_deepslate"); for (int c = 11; c <= 13; c++) for (int k = 0; k < 4; k++) set(x + new int[]{4, 0, -4, 0}[k], y + c, z + new int[]{0, 4, 0, -4}[k], "yellow_stained_glass");
				set(x, y + 12, z, "ochre_froglight"); dome(x, y + 17, z, 4.4, 5, "waxed_copper_block", "waxed_cut_copper", "waxed_exposed_copper"); col(x, y + 23, y + 25, z, "waxed_copper_block"); set(x, y + 26, z, "waxed_lightning_rod");
				cable(x, y + 24, z, ri(Math.cos(a) * 7), 36, ri(Math.sin(a) * 7), 5, "waxed_copper_chain"); }
			gates(57, (cx, cz, tx, tz, i) -> { for (int s = -1; s <= 1; s += 2) { int x = ri(cx + tx * 5 * s), z = ri(cz + tz * 5 * s), y = g(x, z); tube(x, y, y + 13, z, 2.4, D); disc(x, y + 13, z, 2.6, "waxed_cut_copper"); set(x, y + 14, z, "waxed_copper_bulb[lit=true]"); set(x, y + 15, z, "waxed_lightning_rod"); } });
		}
		void tesla() {
			F f = new F(0, 0, 0, 0);
			for (int y = 1; y <= 7; y++) for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) { double o = oct(x, z); if (o > 7.3) continue; boolean door = (Math.abs(x) <= 1 || Math.abs(z) <= 1) && y <= 4; set(x, y, z, o <= 6 || door ? (y == 7 ? "polished_deepslate" : "air") : y == 5 ? "waxed_cut_copper" : pick(h(x, y, z) >> 2, D)); }
			for (int y = 8; y <= 34; y++) { double w = 6 - (y - 8) * 4.0 / 26; int q = ri(w);
				for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) { disc(sx * q, y, sz * q, q > 3 ? 1 : 0.6, "deepslate_bricks"); }
				int p = (y - 8) % 6; if (p == 0) for (int k = -q; k <= q; k++) { set(k, y, q, "waxed_cut_copper"); set(k, y, -q, "waxed_cut_copper"); set(q, y, k, "waxed_cut_copper"); set(-q, y, k, "waxed_cut_copper"); }
				else for (int k = ri(-q + 2.0 * q * (p - 1) / 6); k <= ri(-q + 2.0 * q * p / 6); k++) for (int s = -1; s <= 1; s += 2) { m.setIfEmpty(k * s, y, q * s, "waxed_copper_grate"); m.setIfEmpty(q * s, y, -k * s, "waxed_copper_grate"); }
			}
			for (int y = 1; y <= 38; y++) { set(0, y, 0, y % 3 == 0 ? "waxed_copper_bulb[lit=true]" : "yellow_stained_glass"); if (y > 7) for (int k = 0; k < 4; k++) set(new int[]{1, 0, -1, 0}[k], y, new int[]{0, 1, 0, -1}[k], y % 2 == 0 ? "waxed_copper_block" : "waxed_exposed_copper"); }
			for (int i = 0; i < 4; i++) { hoop(0, 20 + i * 5, 0, 7.4 - i * 0.7, 9.2 - i * 0.7, "waxed_copper_block"); hoop(0, 21 + i * 5, 0, 8.1 - i * 0.7, 9.2 - i * 0.7, "waxed_cut_copper"); for (int k = 0; k < 4; k++) { double a = k * Math.PI / 2; line(Math.cos(a) * 2, 20 + i * 5, Math.sin(a) * 2, Math.cos(a) * 8, 20 + i * 5, Math.sin(a) * 8, 0.5, "waxed_copper_grate"); } }
			ball(0, 43, 0, 6, 6, "waxed_copper_block", "waxed_cut_copper", "waxed_copper_block", "ochre_froglight"); 
			for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3; set(ri(Math.cos(a) * 7), 43, ri(Math.sin(a) * 7), "end_rod[facing=" + (Math.abs(Math.cos(a)) > 0.7 ? Math.cos(a) > 0 ? "east" : "west" : Math.sin(a) > 0 ? "south" : "north") + "]"); }
			col(0, 49, 53, 0, "waxed_copper_block"); set(0, 54, 0, "waxed_lightning_rod");
			for (int k = 0; k < 4; k++) { int x = (k < 2 ? 10 : -10), z = (k % 2 == 0 ? 10 : -10); if (r(x, z) < 15) { col(x, 1, 5, z, "deepslate_tile_wall"); set(x, 6, z, "waxed_copper_block"); set(x, 7, z, "waxed_copper_bulb[lit=true]"); set(x, 8, z, "waxed_lightning_rod"); } }
		}
		void hall(Lot l, int hw, int hd, int k) {   // 둥근 구리 지붕 공방
			F f = new F(l);
			f.room(hw, -hd, hd - 1, 1, 5, "polished_deepslate", "tuff_bricks", D); f.fill(-hw, 5, -hd, hw, 5, hd - 1, "waxed_cut_copper"); f.fill(-hw + 1, 5, -hd + 1, hw - 1, 5, hd - 2, "air");
			for (int a = -hw; a <= hw; a++) { int top = ri(Math.sqrt(hw * hw + 1 - a * a) * 0.95); int next = Math.abs(a) == hw ? 0 : ri(Math.sqrt(Math.max(0, hw * hw + 1 - (Math.abs(a) + 1.0) * (Math.abs(a) + 1))) * 0.95);
				for (int d = -hd - 1; d <= hd; d++) for (int q = 0; q <= top; q++) { boolean end = d == -hd || d == hd - 1; if (q >= Math.min(next, top)) f.b(a, 5 + q, d, k % 3 == 0 ? "waxed_oxidized_cut_copper" : (d & 1) == 0 ? "waxed_cut_copper" : "waxed_copper_block"); else if (end) f.b(a, 5 + q, d, q > 0 && Math.abs(a) <= 1 && q <= 2 ? "yellow_stained_glass" : "deepslate_tiles"); } }
			f.door(0, 1, hd - 1, "waxed_copper"); for (int s = -1; s <= 1; s += 2) { for (int d = -2; d <= 2; d += 2) for (int q = 2; q <= 3; q++) f.b(s * hw, q, d, "yellow_stained_glass_pane"); f.b(s * 2, 2, hd - 1, "yellow_stained_glass_pane"); f.b(s * 2, 3, hd, "copper_wall_torch[facing=front]"); }
			f.live(hw, -hd, 1, 5, "yellow", "dark_oak", "waxed_copper_lantern"); f.b(0, 6, 0, "waxed_copper_chain"); f.b(0, 7, 0, "waxed_copper_chain"); f.b(0, 8, 0, "waxed_copper_chain");
			f.b(hw - 1, 1, 1, "redstone_block"); f.b(hw - 1, 2, 1, "waxed_copper_bulb[lit=true]");
			for (int q = 9; q <= 13; q++) f.b(-hw + 2, q, -hd + 2, q == 13 ? "waxed_lightning_rod" : "waxed_copper_block");
		}
		void tank(Lot l) {   // 번개를 담는 유리 축전기
			int x = l.x(), z = l.z(), y = g(x, z);
			disc(x, y, z, 5, "polished_deepslate"); tube(x, y + 1, y + 11, z, 4.3, "waxed_copper_block");
			for (int c = 2; c <= 10; c++) if (c % 4 != 2) hoop(x, y + c, z, 3.3, 4.3, "yellow_stained_glass"); else hoop(x, y + c, z, 3.3, 5, "waxed_cut_copper");
			for (int c = 1; c <= 10; c++) set(x, y + c, z, c % 2 == 0 ? "ochre_froglight" : "waxed_copper_block"); 
			dome(x, y + 11, z, 4.3, 4, "waxed_exposed_copper", "waxed_cut_copper"); col(x, y + 16, y + 18, z, "waxed_copper_block"); set(x, y + 19, z, "waxed_lightning_rod");
		}
	}

	// =====================================================================
	/** 질풍 고원 — 바람의 언덕: 층층이 솟은 하얀 언덕, 파란 돔 집, 거대한 바람개비 탑, 풍차, 열기구 */
	private static final class Wind extends TownKit {
		Wind(TownModel m) { super(m); soil = "calcite"; rock = "calcite"; }
		static final double[] E = {15, 28, 40, 52};
		static int terrace(double q) { return q < E[0] ? 16 : q < E[1] ? 12 : q < E[2] ? 8 : q < E[3] ? 4 : 0; }
		/** 길 위 높이 (반 칸 단위) */
		static int slope(double q) { double v = 0; for (double e : E) v += Math.max(0, Math.min(8, 8 - Math.floor(q - e))); return q < E[0] ? 32 : (int) v; }

		@Override void design(List<int[]> keep, List<int[]> gone) {
			for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) plan[TownModel.col(x, z)] = terrace(r(x, z));
			gatePaths(12, 1.9, 0); boolean[] main = m.path.clone();
			List<Lot> shops = around(21.5, 6, 5, 0.4), mid = around(34, 10, 4, 0.1), low = around(46, 14, 4, 0.25), mills = around(59, 9, 5, 0.5);
			for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) { int c = TownModel.col(x, z); if (main[c] && r(x, z) < 62) plan[c] = slope(r(x, z)) / 2; }
			ground((x, z, q, p, e) -> p ? (e ? "polished_diorite" : pick(h(x, 1, z) >> 2, "smooth_stone", "calcite", "polished_diorite")) : q < 15 ? ((int) q % 4 == 0 ? "light_blue_concrete" : "smooth_quartz") : q < 52 && (h(x, 1, z) % 3 == 0) ? "calcite" : "ew:gale_grass", keep, gone);
			for (int x = -62; x <= 62; x++) for (int z = -62; z <= 62; z++) { double q = r(x, z); int c = TownModel.col(x, z); if (q >= 62) continue;
				if (main[c]) { if (slope(q) % 2 == 1) set(x, g(x, z) + 1, z, "smooth_quartz_slab[type=bottom]"); continue; }
				boolean rim = false; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (g(x + d[0], z + d[1]) < g(x, z) - 1) rim = true;   // 층 가장자리: 하얀 난간과 꽃 덩굴
				if (rim && !isBusy(x, z)) { set(x, g(x, z), z, "smooth_quartz"); int k = h(x, 1, z) % 9; set(x, g(x, z) + 1, z, k == 0 ? "cherry_leaves" : "diorite_wall"); }
			}
			pinwheel();
			for (int i = 0; i < shops.size(); i++) if (i < 2) shop(shops.get(i), i == 1, "quartz_pillar", "smooth_quartz", "warped_planks", "light_blue_wool", "white_wool", "lantern", "birch_fence"); else villa(shops.get(i), i);
			for (int i = 0; i < mid.size(); i++) villa(mid.get(i), i); for (int i = 0; i < low.size(); i++) villa(low.get(i), i + 1);
			for (int i = 0; i < mills.size(); i++) if (i % 2 == 0) mill(mills.get(i)); else { Lot l = mills.get(i); tree(l.x(), g(l.x(), l.z()), l.z(), 6, 4, "ew:gale_log", "ew:gale_leaves"); }
			for (int i = 0; i < 5; i++) { double a = 0.7 + i * 1.2566; balloon(ri(Math.cos(a) * (40 + i % 2 * 14)), 32 + (i * 7) % 15, ri(Math.sin(a) * (40 + i % 2 * 14)), i); }
			gates(62, (cx, cz, tx, tz, i) -> { for (int s = -1; s <= 1; s += 2) { int x = ri(cx + tx * 4 * s), z = ri(cz + tz * 4 * s), y = g(x, z); col(x, y + 1, y + 8, z, "quartz_pillar"); set(x, y + 9, z, "lantern");
				for (int k = 1; k <= 5; k++) for (int c = 0; c < 3 - k / 3; c++) set(ri(x + tx * s * k), y + 8 - c - k / 3, ri(z + tz * s * k), k % 2 == 0 ? "white_wool" : "light_blue_wool"); }
				int y = g(ri(cx), ri(cz)); for (double t = -4; t <= 4; t += 0.5) set(ri(cx + tx * t), y + 7 + (Math.abs(t) < 2.5 ? 1 : 0), ri(cz + tz * t), "smooth_quartz"); });
			along(9, 16, 74, (x, y, z) -> { if (isBusy(x, z)) return; set(x, y + 1, z, "diorite_wall"); set(x, y + 2, z, "diorite_wall"); set(x, y + 3, z, "lantern"); });
			scatter(5, 8, 16, 78, 0, (x, y, z) -> { if (!m.empty(x, y + 1, z) || !TownModel.st("ew:gale_grass").equals(m.get(x, y, z))) return; set(x, y, z, "grass_block"); set(x, y + 1, z, pick(h(x, 1, z) >> 2, "white_tulip", "cornflower", "oxeye_daisy", "short_grass", "azure_bluet")); });
			welcome(PlaceNames.TOWN[3], PlaceNames.REGION[3], "하늘에 닿은 하얀 마을", "상인 · 대장장이");
		}
		void pinwheel() {
			int b = 16; String[] W = {"smooth_quartz", "calcite", "white_concrete"};
			tube(0, b + 1, b + 22, 0, 4.4, W); hoop(0, b + 7, 0, 3.4, 5, "light_blue_concrete"); hoop(0, b + 15, 0, 3.4, 5, "light_blue_concrete"); hoop(0, b + 22, 0, 2, 6, "smooth_quartz"); hoop(0, b + 23, 0, 5, 6, "diorite_wall");
			for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3; col(ri(Math.cos(a) * 3.6), b + 23, b + 27, ri(Math.sin(a) * 3.6), "quartz_pillar"); } disc(0, b + 28, 0, 4.6, "smooth_quartz"); dome(0, b + 29, 0, 4.4, 5, "blue_concrete"); set(0, b + 35, 0, "gold_block"); set(0, b + 36, 0, "waxed_lightning_rod"); set(0, b + 27, 0, "bell[attachment=ceiling]");
			double a0 = m.gates.length > 0 ? m.gates[0] : 1.57; int f = Math.abs(Math.cos(a0)) > Math.abs(Math.sin(a0)) ? (Math.cos(a0) > 0 ? 3 : 1) : (Math.sin(a0) > 0 ? 0 : 2); F q = new F(0, b, 0, f);
			q.fill(0, 1, 4, 0, 3, 4, "air"); q.fill(-1, 1, 4, -1, 2, 4, "air"); q.fill(1, 1, 4, 1, 2, 4, "air"); for (int c = 1; c <= 22; c++) { q.b(0, c, -3, "ladder[facing=front]"); } q.b(0, 8, 0, "lantern[hanging=true]"); q.b(0, 9, 0, "smooth_quartz"); disc(0, b + 22, 0, 3, "smooth_quartz"); q.b(0, 22, -3, "ladder[facing=front]");
			int hy = 19;   // 큰 바람개비 날개
			for (int d = 4; d <= 6; d++) q.b(0, hy, d, "stripped_birch_log[axis=d]");
			for (int u = -12; u <= 12; u++) for (int v = -12; v <= 12; v++) { double p = r(u, v), a = Math.atan2(v, u); if (p > 12.3 || p < 1.5) continue; double t = Math.floorMod(ri(Math.toDegrees(a) - p * 2.5), 45); if (p < 3.3 || t < 20 + p * 0.4) q.b(u, hy + v, 7, Math.floorMod(ri((Math.toDegrees(a) - p * 2.5) - t), 90) == 0 ? "white_wool" : "light_blue_wool"); }
			for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) q.b(u, hy + v, 7, "gold_block");
		}
		void villa(Lot l, int k) {
			F f = new F(l); int t = Math.floorMod(k, 3); String door = k % 2 == 0 ? "warped" : "birch";
			f.room(3, -3, 2, 1, 4, "smooth_quartz", "birch_planks", "white_concrete", "calcite", "white_concrete"); f.fill(-3, 5, -3, 3, 5, 2, "smooth_quartz");
			f.door(0, 1, 2, door); for (int s = -1; s <= 1; s += 2) { f.b(s * 3, 2, 0, "light_blue_stained_glass_pane"); f.b(s * 3, 2, -1, "light_blue_stained_glass_pane"); f.b(s * 2, 2, 2, "light_blue_stained_glass_pane"); f.b(s * 2, 1, 3, "potted_azure_bluet"); }
			f.b(0, 3, 3, "warped_slab[type=top]"); f.b(-1, 3, 3, "warped_slab[type=top]"); f.b(1, 3, 3, "warped_slab[type=top]");
			f.live(3, -3, 1, 4, "light_blue", "birch", "lantern");
			if (t == 0) { int x = f.wx(0, 0), z = f.wz(0, 0); dome(x, f.y + 6, z, 3.3, 3, "blue_concrete"); set(x, f.y + 10, z, "gold_block"); }
			else if (t == 1) { for (int a = -3; a <= 3; a++) for (int d = -3; d <= 2; d++) if (Math.abs(a) == 3 || d == -3 || d == 2) f.b(a, 6, d, (a + d & 1) == 0 ? "smooth_quartz_slab" : "diorite_wall"); for (int a = -2; a <= 2; a += 4) for (int d = -2; d <= 1; d += 3) { f.b(a, 6, d, "birch_fence"); f.b(a, 7, d, "birch_fence"); f.b(a, 8, d, "birch_fence"); } for (int a = -2; a <= 2; a++) for (int d = -2; d <= 1; d++) if ((a & 1) == 0) f.b(a, 9, d, "birch_slab"); else if (h(l.x() + a, 1, d) % 2 == 0) f.b(a, 9, d, "cherry_leaves"); }
			else { for (int a = -3; a <= 1; a++) for (int d = -3; d <= 1; d++) { boolean e = a == -3 || a == 1 || d == -3 || d == 1; for (int q = 6; q <= 8; q++) f.b(a, q, d, e ? "white_concrete" : "air"); f.b(a, 9, d, "smooth_quartz"); } f.b(-1, 7, 1, "light_blue_stained_glass_pane"); f.b(-1, 7, -3, "light_blue_stained_glass_pane"); f.b(1, 6, -1, "air"); f.b(1, 7, -1, "air"); f.b(-1, 8, -1, "lantern[hanging=true]"); int x = f.wx(-1, -1), z = f.wz(-1, -1); dome(x, f.y + 10, z, 2.3, 2, "blue_concrete"); f.b(3, 6, 2, "potted_flowering_azalea_bush"); for (int d = -3; d <= 1; d++) f.b(3, 6, d, "diorite_wall"); }
		}
		void mill(Lot l) {
			F f = new F(l); int x = l.x(), z = l.z(), y = f.y;
			for (int c = 1; c <= 13; c++) { double q = 4.3 - c * 0.1; for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { double d = r(a, b); if (d <= q) set(x + a, y + c, z + b, d > q - 1 ? (c == 7 ? "light_blue_concrete" : "white_concrete") : "air"); } }
			cone(x, y + 14, z, 4.6, 6, "blue_concrete"); f.door(0, 1, 4, "birch"); f.b(0, 1, 4, "birch_door[facing=back,half=lower]"); f.b(0, 5, 4, "glass"); f.b(0, 3, 0, "lantern[hanging=true]"); f.b(0, 4, 0, "birch_planks"); f.b(-2, 1, -1, "hay_block"); f.b(2, 1, -1, "barrel");
			f.b(0, 11, 4, "stripped_birch_log[axis=d]"); f.b(0, 11, 5, "stripped_birch_log[axis=d]");
			for (int i = 1; i <= 8; i++) for (int s = 0; s < 4; s++) { int u = new int[]{i, 0, -i, 0}[s], v = new int[]{0, i, 0, -i}[s]; f.b(u, 11 + v, 5, "birch_fence"); if (i > 1) { f.b(u + (v != 0 ? Integer.signum(v) : 0), 11 + v - (u != 0 ? Integer.signum(u) : 0), 5, "white_wool"); if (i > 2) f.b(u + (v != 0 ? 2 * Integer.signum(v) : 0), 11 + v - (u != 0 ? 2 * Integer.signum(u) : 0), 5, i % 2 == 0 ? "light_blue_wool" : "white_wool"); } }
		}
		void balloon(int x, int y, int z, int k) {
			String c = pick(k, "light_blue_wool", "cyan_wool", "yellow_wool", "lime_wool", "orange_wool");
			for (int a = -6; a <= 6; a++) for (int b = -6; b <= 6; b++) for (int d = -7; d <= 6; d++) { double q = d < 0 ? 6 * Math.sqrt(Math.max(0, 1 - d * d / 56.0)) * (1 + d * 0.02) : 6 * Math.sqrt(Math.max(0, 1 - d * d / 40.0)); double p = r(a, b); if (p <= q && (p > q - 1.4 || d >= 5) && d > -7) set(x + a, y + 9 + d, z + b, Math.floorMod(ri(Math.toDegrees(Math.atan2(b, a)) / 30), 2) == 0 ? c : "white_wool"); }
			for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { set(x + a, y - 3, z + b, "spruce_planks"); if (a != 0 || b != 0) set(x + a, y - 2, z + b, "spruce_fence"); if (a * b != 0) col(x + a, y - 1, y + 3, z + b, "iron_chain"); } set(x, y - 2, z, "campfire"); 
		}
	}

	// =====================================================================
	/** 화산 평원 — 용광로 요새: 네모난 흑암 성채, 가운데 용암 화산과 해자, 굴뚝 대장간 거리 */
	private static final class Forge extends TownKit {
		Forge(TownModel m) { super(m); rock = "blackstone"; soil = "blackstone"; }
		static final int W = 45;
		static final String[] B = {"polished_blackstone_bricks", "polished_blackstone_bricks", "blackstone", "cracked_polished_blackstone_bricks"};

		boolean lava(int x, int z) { double q = r(x, z); if (isPath(x, z) || isBusy(x, z)) return false; return q > 19 && q < 23.5 || q >= 23 && q < 39 && Math.abs(Math.abs(x) - Math.abs(z)) <= 1; }

		@Override void design(List<int[]> keep, List<int[]> gone) {
			gatePaths(27, 2.2, 0); ring(27, 2.2);
			for (int x = -W + 4; x <= W - 4; x++) for (int z = -W + 4; z <= W - 4; z++) { int q = Math.max(Math.abs(x), Math.abs(z)); if (q >= W - 5) m.path[TownModel.col(x, z)] = true; }
			for (int k = -2; k <= 2; k++) for (int q = 16; q <= 27; q++) { m.path[TownModel.col(k, q)] = m.path[TownModel.col(k, -q)] = m.path[TownModel.col(q, k)] = m.path[TownModel.col(-q, k)] = true; }
			for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) if (r(x, z) >= 23 && r(x, z) < 41 && Math.abs(Math.abs(x) - Math.abs(z)) <= 2 && !isPath(x, z)) plan[TownModel.col(x, z)] = -1000;
			boolean[] block = m.busy.clone(); for (int i = 0; i < plan.length; i++) if (plan[i] == -1000) { plan[i] = 0; block[i] = true; m.busy[i] = true; }
			List<Lot> homes = new java.util.ArrayList<>(); int in = W - 6;
			for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) if (r(x, z) > 31 && Math.max(Math.abs(x), Math.abs(z)) <= in - 5 && free(x, z, 5)) homes.add(lot(x, z, 5));
			List<Lot> huts = new java.util.ArrayList<>();
			for (int x = -36; x <= 36; x++) for (int z = -36; z <= 36; z++) if (r(x, z) > 31 && Math.max(Math.abs(x), Math.abs(z)) <= in - 3 && free(x, z, 4)) huts.add(lot(x, z, 4));
			for (int i = 0; i < block.length; i++) if (block[i]) m.busy[i] = false;
			for (Lot l : homes) doorstep(l, 1.4);
			for (Lot l : huts) doorstep(l, 1);
			for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) if (lava(x, z)) plan[TownModel.col(x, z)] = -3;
			ground((x, z, q, p, e) -> { int o = Math.max(Math.abs(x), Math.abs(z)); if (plan[TownModel.col(x, z)] == -3) return "magma_block"; if (q > RI || o > W + 2) return p ? "polished_blackstone_bricks" : pick(h(x, 1, z) >> 2, "ew:ember_soil", "ew:ember_soil", "basalt", "blackstone");
				return p ? (e ? "gilded_blackstone" : pick(h(x, 1, z) >> 2, "polished_blackstone_bricks", "polished_blackstone", "cracked_polished_blackstone_bricks")) : q < 24 ? "polished_blackstone" : pick(h(x, 1, z) >> 2, "blackstone", "smooth_basalt", "ew:ember_soil", "blackstone"); }, keep, gone);
			for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) if (plan[TownModel.col(x, z)] == -3) { set(x, -2, z, "lava"); set(x, -1, z, "lava");
				for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { int a = x + d[0], b = z + d[1]; if (plan[TownModel.col(a, b)] == -3) continue; for (int y = -3; y < 0; y++) set(a, y, b, "polished_blackstone_bricks"); if (!isPath(a, b)) set(a, 1, b, h(a, 1, b) % 6 == 0 ? "polished_blackstone" : "polished_blackstone_brick_wall"); } }
			for (int k = 19; k <= 23; k++) for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) { set(3 * t, 0, k * s, "polished_blackstone_bricks"); set(k * s, 0, 3 * t, "polished_blackstone_bricks"); set(3 * t, 1, k * s, "polished_blackstone_brick_wall"); set(k * s, 1, 3 * t, "polished_blackstone_brick_wall"); }
			volcano(); wall();
			int k = 0; for (Lot l : homes) { k++; if (k == 3) shop(l, true, "polished_basalt", "polished_blackstone", "gilded_blackstone", "nether_bricks", "red_nether_bricks", "lantern", "nether_brick_fence"); else if (k == 6) shop(l, false, "polished_basalt", "polished_blackstone", "gilded_blackstone", "red_nether_bricks", "nether_bricks", "lantern", "nether_brick_fence"); else if (k % 4 == 0) furnace(l); else house(l, k); }
			k = 0; for (Lot l : huts) hut(l, k++);
			along(9, 24, 74, (x, y, z) -> { if (!m.empty(x, y + 1, z)) return; col(x, y + 1, y + 2, z, "polished_blackstone_wall"); set(x, y + 3, z, "chiseled_polished_blackstone"); set(x, y + 4, z, "lantern"); });
			scatter(7, 5, 40, 78, 2, (x, y, z) -> { int o = Math.max(Math.abs(x), Math.abs(z)); if (o < W + 4 || !m.empty(x, y + 1, z)) return;   // 성 밖: 현무암 가시
				int H = 3 + h(x, 1, z) % 7; for (int c = 0; c <= H; c++) disc(x, y + c, z, 1.7 - c * 1.5 / H, pick(h(x, c, z), "basalt", "smooth_basalt", "blackstone")); if (H > 6) set(x, y + H, z, "magma_block"); });
			welcome(PlaceNames.TOWN[4], PlaceNames.REGION[4], "불과 강철의 도시", "상인 · 대장장이");
		}
		void volcano() {
			for (int x = -18; x <= 18; x++) for (int z = -18; z <= 18; z++) { double q = r(x, z), a = Math.atan2(z, x); if (q > 17.6) continue;
				int top = (int) (27 * Math.pow(Math.max(0, 1 - q / 18.5), 0.85) + 2.5 * SkyLayout.vnoise(x / 3.0, z / 3.0, 4)); boolean crater = q < 4.6; if (crater) top = 19;
				for (int y = 1; y <= top; y++) set(x, y, z, pick(h(x, y, z) >> 2, "blackstone", "basalt", "smooth_basalt", "blackstone", y > 14 ? "magma_block" : "basalt"));
				if (crater) { set(x, 20, z, "lava"); set(x, 19, z, "lava"); } else if (q < 6.4) for (int y = 1; y <= 21; y++) set(x, y, z, pick(h(x, y, z) >> 2, "blackstone", "magma_block", "basalt")); }
			for (int i = 0; i < 4; i++) { double a = i * Math.PI / 2 + Math.PI / 4;   // 굳지 않은 용암 줄기 (빛나는 바위 띠)
				for (double q = 5; q <= 18.5; q += 0.3) for (int w = -1; w <= 1; w++) { int x = ri(Math.cos(a) * q - Math.sin(a) * w), z = ri(Math.sin(a) * q + Math.cos(a) * w), y = 24; while (y > 0 && m.empty(x, y, z)) y--; if (y > 0) set(x, y, z, w == 0 ? "shroomlight" : "magma_block"); } }
			for (int f = 0; f < 4; f++) { F q = new F(0, 0, 0, f);   // 네 방향 화로 동굴
				for (int d = 9; d <= 18; d++) for (int a = -3; a <= 3; a++) for (int y = 1; y <= 5; y++) { boolean arch = Math.abs(a) == 3 || y == 5 || y == 4 && Math.abs(a) == 2; if (arch) { if (d >= 13 && d <= 16) q.b(a, y, d, d == 16 ? "gilded_blackstone" : "polished_blackstone_bricks"); } else q.b(a, y, d, "air"); if (y == 1) q.b(a, 0, d, "polished_blackstone_bricks"); }
				q.fill(-2, 1, 8, 2, 4, 8, "magma_block", "polished_blackstone_bricks"); q.b(-1, 1, 9, "blast_furnace[facing=front,lit=true]"); q.b(1, 1, 9, "blast_furnace[facing=front,lit=true]"); q.b(0, 1, 11, "anvil[facing=front]"); q.b(-2, 1, 11, "lava_cauldron"); q.b(2, 1, 11, "smithing_table"); q.b(0, 4, 13, "lantern[hanging=true]"); }
		}
		void wall() {
			for (int x = -W - 1; x <= W + 1; x++) for (int z = -W - 1; z <= W + 1; z++) { int o = Math.max(Math.abs(x), Math.abs(z)); if (o < W - 1) continue; int y0 = g(x, z); boolean gate = isPath(x, z);
				for (int y = gate ? y0 + 7 : y0 + 1; y <= y0 + 10; y++) set(x, y, z, y == y0 + 9 ? "gilded_blackstone" : o == W + 1 && Math.floorMod(x + z, 6) == 0 && Math.min(Math.abs(x), Math.abs(z)) < W ? "polished_basalt" : pick(h(x, y, z) >> 2, B));
				if (o != W) { set(x, y0 + 11, z, B[0]); if (o == W + 1 && Math.floorMod(x + z, 4) < 2) set(x, y0 + 12, z, B[0]); } }
			for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) { int x = sx * W, z = sz * W, y = g(x, z);
				for (int c = 0; c <= 18; c++) for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) { int o = Math.max(Math.abs(a), Math.abs(b)); boolean cor = Math.abs(a) == 4 && Math.abs(b) == 4; set(x + a, y + c, z + b, o == 4 ? cor ? "polished_basalt" : c % 7 == 6 ? "gilded_blackstone" : c % 7 == 3 && (a == 0 || b == 0) ? "orange_stained_glass" : pick(h(x + a, c, z + b) >> 2, B) : c == 9 || c == 18 ? "polished_blackstone" : "air"); }
				set(x, y + 12, z, "shroomlight"); for (int s = 0; s <= 4; s++) for (int a = -5 + s; a <= 5 - s; a++) for (int b = -5 + s; b <= 5 - s; b++) for (int c = 0; c < 3; c++) set(x + a, y + 19 + s * 3 + c, z + b, "nether_bricks"); col(x, y + 34, y + 35, z, "polished_blackstone_wall"); set(x, y + 36, z, "campfire"); }
			gates(1, (cx, cz, tx, tz, i) -> { double a = m.gates[i], q = W / Math.max(Math.abs(Math.cos(a)), Math.abs(Math.sin(a))); boolean side = Math.abs(Math.cos(a)) > Math.abs(Math.sin(a));
				for (int s = -1; s <= 1; s += 2) { double w = 5.5 / Math.max(Math.abs(Math.cos(a)), Math.abs(Math.sin(a))); int x = ri(Math.cos(a) * q) + (side ? 0 : ri(w * s)), z = ri(Math.sin(a) * q) + (side ? ri(w * s) : 0), y = g(x, z); if (Math.min(Math.abs(x), Math.abs(z)) > W - 6) continue;
					for (int c = 0; c <= 14; c++) for (int e = -2; e <= 2; e++) for (int b = -2; b <= 2; b++) set(x + e, y + c, z + b, Math.abs(e) == 2 && Math.abs(b) == 2 ? "polished_basalt" : pick(h(x + e, c, z + b) >> 2, B)); for (int e = -1; e <= 1; e++) for (int b = -1; b <= 1; b++) set(x + e, y + 15, z + b, "netherrack"); set(x, y + 16, z, "campfire"); set(x, y + 15, z, "hay_block"); } });
		}
		void house(Lot l, int k) {
			F f = new F(l);
			f.room(4, -4, 3, 1, 5, "polished_basalt", "polished_blackstone", B); f.fill(-4, 5, -4, 4, 5, -4, "chiseled_polished_blackstone"); f.fill(-4, 5, 3, 4, 5, 3, "chiseled_polished_blackstone");
			f.gable(5, -5, 4, 6, k % 2 == 0 ? 2 : 1, k % 3 == 0 ? "red_nether_brick" : "nether_brick", k % 3 == 0 ? "red_nether_bricks" : "nether_bricks", "polished_blackstone_bricks");
			f.door(0, 1, 3, "crimson"); for (int s = -1; s <= 1; s += 2) { for (int q = 2; q <= 3; q++) { f.b(s * 4, q, -2, "orange_stained_glass"); f.b(s * 4, q, 1, "orange_stained_glass"); f.b(s * 2, q, 3, "orange_stained_glass"); } f.b(s * 2, 1, 5, "polished_blackstone_wall"); f.b(s * 2, 2, 5, "lantern"); }
			f.live(4, -4, 1, 5, "orange", "crimson", "lantern"); f.b(0, 6, 0, "iron_chain"); f.b(2, 1, 1, "anvil[facing=front]"); f.b(3, 1, 0, "furnace[facing=left,lit=true]");
			int H = 15 + k % 3 * 2; for (int q = 1; q <= H; q++) for (int a = 0; a <= 1; a++) for (int d = 0; d <= 1; d++) f.b(-4 + a, q, -4 + d, q == H ? "polished_blackstone_brick_slab" : q % 5 == 0 ? "magma_block" : "polished_blackstone_bricks"); f.b(-4, H, -4, "campfire");
		}
		void hut(Lot l, int k) {   // 작은 대장간: 앞이 트인 작업장
			F f = new F(l);
			f.room(3, -3, 2, 1, 4, "polished_basalt", "polished_blackstone", B); f.fill(-2, 1, 2, 2, 3, 2, "air"); f.hip(4, -4, 3, 5, k % 2 == 0 ? "red_nether_brick" : "nether_brick", k % 2 == 0 ? "red_nether_bricks" : "nether_bricks"); f.fill(-3, 5, -3, 3, 5, 2, "nether_bricks");
			f.b(-2, 1, -2, "blast_furnace[facing=front,lit=true]"); f.b(-1, 1, -2, "furnace[facing=front,lit=true]"); f.b(1, 1, -1, "anvil[facing=front]"); f.b(2, 1, -2, "barrel"); f.b(2, 2, -2, "barrel"); f.b(0, 4, 0, "lantern[hanging=true]"); f.b(-3, 2, 0, "orange_stained_glass"); f.b(3, 2, 0, "orange_stained_glass");
			for (int q = 1; q <= 9; q++) f.b(-2, q, -3, q % 4 == 0 ? "magma_block" : "polished_blackstone_bricks"); f.b(-2, 10, -3, "campfire");
		}
		void furnace(Lot l) {   // 큰 용광로 탑
			int x = l.x(), z = l.z(), y = g(x, z); F f = new F(l);
			for (int c = 1; c <= 17; c++) { double q = 4.8 - c * 0.11; for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) { double d = r(a, b); if (d <= q) set(x + a, y + c, z + b, d > q - 1.2 ? c % 6 == 5 ? "magma_block" : c % 6 == 0 ? "gilded_blackstone" : pick(h(x + a, c, z + b) >> 2, B) : c == 9 ? "polished_blackstone" : "air"); } }
			disc(x, y + 14, z, 2, "polished_blackstone"); disc(x, y + 15, z, 1.8, "magma_block"); disc(x, y + 16, z, 1.5, "shroomlight"); set(x, y + 17, z, "campfire");
			f.fill(-1, 1, 3, 1, 3, 5, "air"); f.b(0, 1, -2, "blast_furnace[facing=front,lit=true]"); f.b(-1, 1, -2, "blast_furnace[facing=front,lit=true]"); f.b(1, 1, -2, "blast_furnace[facing=front,lit=true]"); f.b(2, 1, 0, "anvil"); f.b(-2, 1, 0, "lava_cauldron"); f.b(0, 8, 0, "lantern[hanging=true]");
		}
	}

	// =====================================================================
	/** 광휘 평원 — 빛의 신전 도시: 금빛 돔 신전, 원형 기둥 회랑, 거울 연못, 오벨리스크, 안뜰 저택 */
	private static final class Temple extends TownKit {
		Temple(TownModel m) { super(m); rock = "sandstone"; soil = "sandstone"; }

		@Override void design(List<int[]> keep, List<int[]> gone) {
			gatePaths(22, 3, 0); ring(24.5, 2.6); ring(43, 1.8);
			List<Lot> shops = stores(33, 0.75), pools = around(34, 8, 4, 0.35), villas = around(53, 14, 6, 0.2);
			for (Lot l : shops) doorstep(l, 1.5); for (Lot l : villas) doorstep(l, 1.5);
			ground((x, z, q, p, e) -> q > RI ? p ? "smooth_sandstone" : "ew:radiant_grass" : p ? e ? "cut_sandstone" : (x + z & 1) == 0 ? "smooth_quartz" : "smooth_sandstone" : q < 28 ? "smooth_sandstone" : "ew:radiant_grass", keep, gone);
			temple();
			for (int i = 0; i < 40; i++) { double a = i * Math.PI / 20; int x = ri(Math.cos(a) * 40), z = ri(Math.sin(a) * 40); if (isPath(x, z) || isBusy(x, z)) continue; set(x, 1, z, "chiseled_quartz_block"); col(x, 2, 6, z, "quartz_pillar"); set(x, 7, z, "chiseled_quartz_block"); }
			for (int x = -42; x <= 42; x++) for (int z = -42; z <= 42; z++) { double q = r(x, z); if (Math.abs(q - 40) <= 1.1) { set(x, 8, z, "smooth_quartz"); if (Math.abs(q - 40) <= 0.5) set(x, 9, z, Math.floorMod(ri(Math.toDegrees(Math.atan2(z, x))), 18) == 0 ? "gold_block" : "smooth_quartz_slab"); } }
			for (int i = 0; i < shops.size(); i++) shop(shops.get(i), i == 1, "quartz_pillar", "smooth_sandstone", "chiseled_sandstone", "yellow_wool", "white_wool", "lantern", "birch_fence");
			for (int i = 0; i < pools.size(); i++) if (i % 2 == 0) pool(pools.get(i)); else obelisk(pools.get(i).x(), pools.get(i).z());
			for (int i = 0; i < villas.size(); i++) villa(villas.get(i), i);
			for (int x = -66; x <= 66; x++) for (int z = -66; z <= 66; z++) { double q = r(x, z); if (Math.abs(q - 63.5) > 1.1 || isBusy(x, z)) continue; int y = g(x, z); double t = Math.floorMod(ri(Math.toDegrees(Math.atan2(z, x)) * 63.5 * Math.PI / 180), 6);   // 하얀 아치 담
				boolean gate = isPath(x, z); if (!gate) { set(x, y + 1, z, "cut_sandstone"); if (t < 2) for (int c = 2; c <= 5; c++) set(x, y + c, z, "smooth_sandstone"); } if (!gate) { set(x, y + 6, z, "smooth_quartz"); if (t < 1) set(x, y + 7, z, "lantern"); } }
			gates(63, (cx, cz, tx, tz, i) -> { int gy = g(ri(cx), ri(cz)); for (int s = -1; s <= 1; s += 2) { int x = ri(cx + tx * 5 * s), z = ri(cz + tz * 5 * s), y = g(x, z); tube(x, y, y + 11, z, 2.2, "smooth_quartz", "quartz_bricks"); hoop(x, y + 11, z, 1, 3, "chiseled_quartz_block"); dome(x, y + 12, z, 2.4, 3, "gold_block"); set(x, y + 16, z, "end_rod"); }
				for (double t = -4.5; t <= 4.5; t += 0.4) for (int c = 0; c < 3; c++) set(ri(cx + tx * t), gy + 8 + c + (Math.abs(t) < 3 ? 1 : 0), ri(cz + tz * t), c == 2 ? "gold_block" : "smooth_quartz"); });
			along(10, 22, 74, (x, y, z) -> { if (!m.empty(x, y + 1, z) || !m.empty(x, y + 4, z)) return; set(x, y + 1, z, "chiseled_quartz_block"); set(x, y + 2, z, "quartz_pillar"); set(x, y + 3, z, "ochre_froglight"); });
			scatter(6, 6, 28, 78, 1, (x, y, z) -> { if (!m.empty(x, y + 1, z) || !m.empty(x, y + 6, z) || Math.abs(r(x, z) - 40) < 4 || Math.abs(r(x, z) - 63.5) < 4) return; if (h(x, 1, z) % 3 == 0) { for (int c = 1; c <= 8; c++) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (Math.abs(a) + Math.abs(b) <= (c > 1 && c < 6 ? 1 : 0)) m.setIfEmpty(x + a, y + c, z + b, a == 0 && b == 0 && c < 7 ? "ew:radiant_log" : "ew:radiant_leaves"); }
				else for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (g(x + a, z + b) == y && m.empty(x + a, y + 1, z + b)) { set(x + a, y, z + b, "grass_block"); set(x + a, y + 1, z + b, pick(h(x + a, 1, z + b) >> 2, "dandelion", "oxeye_daisy", "white_tulip", "torchflower")); } });
			welcome(PlaceNames.TOWN[5], PlaceNames.REGION[5], "황금 돔의 성소", "상인 · 대장장이");
		}
		void temple() {
			for (int s = 0; s < 4; s++) for (int x = -19 + s; x <= 19 - s; x++) for (int z = -19 + s; z <= 19 - s; z++) { if (r(x, z) > 21.5 - s) continue; boolean edge = r(x, z) > 20.5 - s || Math.max(Math.abs(x), Math.abs(z)) == 19 - s;
				set(x, s + 1, z, edge && s < 4 ? "smooth_quartz_slab[type=bottom]" : s == 3 ? ((Math.abs(x) + Math.abs(z)) % 4 == 0 ? "gold_block" : (x + z & 1) == 0 ? "smooth_quartz" : "quartz_bricks") : "smooth_quartz"); }
			for (int i = 0; i < 20; i++) { double a = i * Math.PI / 10 + 0.157; int x = ri(Math.cos(a) * 14.5), z = ri(Math.sin(a) * 14.5); disc(x, 5, z, 1, "chiseled_quartz_block"); col(x, 6, 14, z, "quartz_pillar"); disc(x, 15, z, 1, "chiseled_quartz_block"); }
			for (int y = 16; y <= 18; y++) hoop(0, y, 0, y == 17 ? 12.5 : 9, y == 18 ? 16.6 : 15.8, y == 17 ? "gold_block" : "smooth_quartz"); hoop(0, 19, 0, 15.4, 16.6, "smooth_quartz_slab");
			for (int y = 18; y <= 23; y++) for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) { double q = r(x, z); if (q > 10.4 || q <= 9.2) continue; set(x, y, z, Math.floorMod(ri(Math.toDegrees(Math.atan2(z, x))), 30) < 12 && y > 18 && y < 23 ? "yellow_stained_glass" : "smooth_quartz"); }
			hoop(0, 24, 0, 9, 11.6, "chiseled_quartz_block");
			for (int c = 0; c <= 11; c++) { double rr = 10.6 * Math.sqrt(Math.max(0, 1 - c * c / 132.0)); for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) { double q = r(x, z); if (q <= rr && q > Math.min(rr - 1.4, 10.6 * Math.sqrt(Math.max(0, 1 - (c + 1) * (c + 1) / 132.0)) - 0.4) && q > 2) set(x, 25 + c, z, Math.floorMod(ri(Math.toDegrees(Math.atan2(z, x))), 45) < 5 ? "smooth_quartz" : "gold_block"); } }
			for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; col(ri(Math.cos(a) * 2.6), 36, 39, ri(Math.sin(a) * 2.6), "quartz_pillar"); } hoop(0, 40, 0, 1.2, 3.4, "gold_block"); hoop(0, 41, 0, 0.9, 2, "gold_block");
			for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) set(x, 5, z, Math.max(Math.abs(x), Math.abs(z)) == 2 ? "smooth_quartz_slab" : "gold_block"); set(0, 6, 0, "beacon");
			for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3; int x = ri(Math.cos(a) * 7), z = ri(Math.sin(a) * 7); set(x, 5, z, "chiseled_quartz_block"); set(x, 6, z, "ochre_froglight"); }
		}
		void obelisk(int x, int z) { int y = g(x, z); for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { set(x + a, y, z + b, "cut_sandstone"); int o = Math.max(Math.abs(a), Math.abs(b)); if (o <= 2) set(x + a, y + 1, z + b, o == 2 ? "smooth_sandstone_slab" : "chiseled_sandstone"); }
			for (int c = 2; c <= 13; c++) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (c < 9 || Math.abs(a) + Math.abs(b) <= 1) set(x + a, y + c, z + b, c % 5 == 4 ? "chiseled_sandstone" : "smooth_sandstone"); set(x, y + 14, z, "gold_block"); set(x, y + 15, z, "gold_block"); set(x, y + 16, z, "end_rod"); }
		void pool(Lot l) { F f = new F(l); for (int a = -4; a <= 4; a++) for (int d = -4; d <= 4; d++) { boolean e = Math.abs(a) == 4 || Math.abs(d) == 4; f.b(a, 0, d, e ? "smooth_quartz" : "water"); f.b(a, -1, d, e ? "smooth_quartz" : Math.floorMod(a + d, 4) == 0 ? "sea_lantern" : "gold_block"); f.b(a, -2, d, "smooth_quartz"); if (Math.abs(a) == 4 && Math.abs(d) == 4) { f.b(a, 1, d, "quartz_pillar"); f.b(a, 2, d, "ochre_froglight"); } }
			f.b(0, 0, 0, "smooth_quartz"); f.b(0, 1, 0, "quartz_pillar"); f.b(0, 2, 0, "quartz_pillar"); f.b(0, 3, 0, "gold_block"); f.b(0, 4, 0, "end_rod"); }
		void villa(Lot l, int k) {
			F f = new F(l);
			f.room(5, -5, 0, 1, 5, "quartz_pillar", "birch_planks", "smooth_sandstone", "smooth_sandstone", "cut_sandstone"); f.fill(-5, 6, -5, 5, 6, 0, "smooth_quartz");
			for (int a = -5; a <= 5; a++) for (int d = -5; d <= 0; d++) if (Math.abs(a) == 5 || d == -5 || d == 0) f.b(a, 7, d, (a + d & 1) == 0 ? "sandstone_wall" : "smooth_quartz_slab");
			f.door(0, 1, 0, "birch"); for (int s = -1; s <= 1; s += 2) { for (int q = 2; q <= 3; q++) { f.b(s * 3, q, 0, "yellow_stained_glass_pane"); f.b(s * 5, q, -3, "yellow_stained_glass_pane"); f.b(s * 2, q, -5, "yellow_stained_glass_pane"); } }
			for (int a = -5; a <= 5; a++) for (int d = 1; d <= 5; d++) { boolean e = Math.abs(a) == 5 || d == 5; f.b(a, 0, d, e || a == 0 ? "smooth_sandstone" : "grass_block"); if (e && Math.abs(a) > 1) f.b(a, 1, d, "sandstone_wall"); else if (!e && Math.abs(a) > 1) f.b(a, 1, d, pick(h(l.x() + a, 1, l.z() + d) >> 2, "dandelion", "torchflower", "oxeye_daisy", "short_grass")); }   // 앞뜰
			for (int a = -4; a <= 4; a += 4) { if (a != 0) { for (int q = 1; q <= 4; q++) f.b(a, q, 2, "quartz_pillar"); } } f.fill(-5, 5, 1, 5, 5, 2, "smooth_quartz_slab[type=top]");
			f.live(5, -5, 1, 5, "yellow", "birch", "lantern");
			if (k % 2 == 0) { int x = f.wx(0, -2), z = f.wz(0, -2); dome(x, f.y + 7, z, 3.2, 3, "gold_block"); set(x, f.y + 11, z, "end_rod"); } else { f.room(2, -4, -1, 7, 9, "quartz_pillar", "smooth_quartz", "smooth_sandstone"); f.b(0, 8, -1, "yellow_stained_glass_pane"); f.b(0, 8, -4, "yellow_stained_glass_pane"); f.hip(3, -5, 0, 10, "sandstone", "sandstone"); }
		}
	}

	// =====================================================================
	/** 그림자 숲 — 망령 마을: 쌍둥이 첨탑 대성당, 비뚤어진 뾰족지붕 집, 구불구불한 골목, 묘지, 영혼 등불 */
	private static final class Gothic extends TownKit {
		Gothic(TownModel m) { super(m); rock = "deepslate"; }
		static final String[] W = {"deepslate_bricks", "polished_blackstone_bricks", "deepslate_bricks", "cracked_deepslate_bricks"};

		@Override void design(List<int[]> keep, List<int[]> gone) {
			for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) { double q = r(x, z); plan[TownModel.col(x, z)] = q < 27 ? 0 : ri(3.2 * SkyLayout.vnoise(x / 14.0 + 9, z / 14.0 + 9, 6) * Math.min(1, (q - 27) / 10)); }
			gatePaths(24, 1.7, 6); ring(24, 1.9);
			for (double a = 0; a < 6.29; a += 0.01) { double q = 43 + 3.5 * Math.sin(a * 4) + 2 * Math.sin(a * 7); spot(Math.cos(a) * q, Math.sin(a) * q, 1.4); }
			double a0 = m.gates.length > 0 ? m.gates[0] : 1.57; int f = Math.abs(Math.cos(a0)) > Math.abs(Math.sin(a0)) ? (Math.cos(a0) > 0 ? 3 : 1) : (Math.sin(a0) > 0 ? 0 : 2);
			List<Lot> shops = stores(32, 0.5), in = around(33, 9, 5, 0.2), out = around(55, 15, 5, 0.1);
			for (Lot l : shops) doorstep(l, 1.2); for (Lot l : in) doorstep(l, 1); for (Lot l : out) doorstep(l, 1);
			ground((x, z, q, p, e) -> p ? pick(h(x, 1, z) >> 2, "cobbled_deepslate", "deepslate_tiles", "polished_blackstone", "cobbled_deepslate", "gravel") : q < 22 ? pick(h(x, 1, z) >> 2, "deepslate_tiles", "polished_deepslate", "cracked_deepslate_tiles") : h(x, 2, z) % 7 == 0 ? "podzol" : h(x, 2, z) % 13 == 0 ? "soul_soil" : "ew:shadow_grass", keep, gone);
			cathedral(new F(0, 0, 0, f));
			for (int i = 0; i < shops.size(); i++) shop(shops.get(i), i == 1, "dark_oak_log", "dark_oak_planks", "polished_blackstone", "purple_wool", "black_wool", "soul_lantern", "dark_oak_fence");
			for (int i = 0; i < in.size(); i++) if (i % 4 == 1) graves(in.get(i)); else house(in.get(i), i); for (int i = 0; i < out.size(); i++) if (i % 4 == 2) graves(out.get(i)); else house(out.get(i), i + 3);
			for (int x = -66; x <= 66; x++) for (int z = -66; z <= 66; z++) { double q = r(x, z); if (Math.abs(q - 63) > 1 || isPath(x, z) || isBusy(x, z)) continue; int y = g(x, z), t = Math.floorMod(ri(Math.toDegrees(Math.atan2(z, x)) * 1.1), 8), H = ri(6 * SkyLayout.vnoise(x / 6.0, z / 6.0, 12));   // 무너진 성벽 + 쇠창살
				if (t < 2) for (int c = 1; c <= H + 2; c++) set(x, y + c, z, pick(h(x, c, z) >> 2, W)); else if (Math.abs(q - 63) < 0.5) { set(x, y + 1, z, W[0]); if (H > 1) { set(x, y + 2, z, "iron_bars"); set(x, y + 3, z, "iron_bars"); } } }
			gates(63, (cx, cz, tx, tz, i) -> { int gy = g(ri(cx), ri(cz)); for (double t = -5; t <= 5; t += 0.3) { int x = ri(cx + tx * t), z = ri(cz + tz * t); int top = gy + 12 - ri(Math.abs(t) * 0.5), low = Math.abs(t) > 3.4 ? g(x, z) : gy + 9 - ri(t * t * 0.42); for (int y = low; y <= top; y++) set(x, y, z, pick(h(x, y, z) >> 2, W)); }
				for (int s = -1; s <= 1; s += 2) { int x = ri(cx + tx * 5 * s), z = ri(cz + tz * 5 * s); for (int c = g(x, z); c <= gy + 13; c++) disc(x, c, z, 1.3, W[0]); cone(x, gy + 14, z, 1.8, 6, "deepslate_tiles"); } int x = ri(cx), z = ri(cz); set(x, gy + 8, z, "iron_chain"); set(x, gy + 7, z, "soul_lantern[hanging=true]"); });
			along(8, 22, 74, (x, y, z) -> { if (!m.empty(x, y + 1, z)) return; col(x, y + 1, y + 3, z, "polished_blackstone_wall"); set(x, y + 4, z, "soul_lantern"); });
			scatter(7, 7, 28, 78, 1, (x, y, z) -> { if (!m.empty(x, y + 1, z) || Math.abs(r(x, z) - 63) < 3) return; int k = h(x, 1, z) % 8;
				if (k < 3) dead(x, y, z); else if (k == 3) { set(x, y + 1, z, "jack_o_lantern[facing=" + pick(h(x, 3, z), "north", "south", "east", "west") + "]"); set(x + 1, y, z, m.get(x + 1, y, z) == null ? "podzol" : "podzol"); if (g(x + 1, z) == y) m.setIfEmpty(x + 1, y + 1, z, "pumpkin"); }
				else if (k == 4) { int H = 3 + h(x, 2, z) % 5; for (int c = 0; c <= H; c++) disc(x, y + c, z, 1.3 - c * 1.1 / H, "amethyst_block"); set(x, y + H + 1, z, "amethyst_cluster"); } else { set(x, y, z, "podzol"); set(x, y + 1, z, pick(k, "wither_rose", "allium", "fern", "dead_bush")); } });
			welcome(PlaceNames.TOWN[6], PlaceNames.REGION[6], "종소리가 멎은 거리", "상인 · 대장장이");
		}
		void dead(int x, int y, int z) {
			int H = 7 + h(x, 5, z) % 5; col(x, y + 1, y + H, z, "ew:shadow_log");
			for (int i = 0; i < 5; i++) { double a = i * 1.3 + h(x, 1, z) % 6, L = 2 + i % 3; int b = y + H - i; line(x, b, z, x + Math.cos(a) * L, b + 1.5, z + Math.sin(a) * L, 0.5, "ew:shadow_log"); if (i % 2 == 0) leaves(x + Math.cos(a) * L, b + 2, z + Math.sin(a) * L, 2, 1.3, "ew:shadow_leaves"); }
			int lx = x + ri(Math.cos(h(x, 1, z) % 6) * 2), lz = z + ri(Math.sin(h(x, 1, z) % 6) * 2); if (m.empty(lx, y + H, lz) && !m.empty(lx, y + H + 1, lz)) set(lx, y + H, lz, "soul_lantern[hanging=true]");
		}
		void graves(Lot l) {
			F f = new F(l); for (int a = -5; a <= 5; a++) for (int d = -5; d <= 5; d++) { f.b(a, 0, d, pick(h(l.x() + a, 1, l.z() + d) >> 2, "podzol", "coarse_dirt", "ew:shadow_grass")); boolean e = Math.abs(a) == 5 || Math.abs(d) == 5; if (e && !(d == 5 && Math.abs(a) <= 1)) { boolean c = Math.abs(a) == 5 && Math.abs(d) == 5; f.b(a, 1, d, c ? W[0] : "iron_bars"); if (c) f.b(a, 2, d, "soul_lantern"); } }
			for (int a = -3; a <= 3; a += 3) for (int d = -2; d <= 3; d += 3) { if (a == 0 && d > 0) continue; int k = h(l.x() + a, 2, l.z() + d) % 3; f.b(a, 1, d - 1, k == 0 ? "polished_blackstone_wall" : "chiseled_deepslate"); f.b(a, 2, d - 1, k == 0 ? "polished_blackstone_wall" : "deepslate_tile_slab"); f.b(a, 0, d, "soul_soil"); if (k == 1) f.b(a, 1, d, "wither_rose"); }
			f.fill(-1, 1, -4, 1, 3, -4, W); f.b(0, 1, -4, "air"); f.b(0, 2, -4, "soul_lantern"); f.b(0, 4, -4, "deepslate_tile_slab"); f.b(0, 1, -4, "chiseled_deepslate");
		}
		void house(Lot l, int k) {
			F f = new F(l); int lean = k % 2 == 0 ? 1 : -1;
			f.room(3, -3, 2, 1, 4, "dark_oak_log", "dark_oak_planks", W); f.room(4, -4, 3, 6, 9, "dark_oak_log", "dark_oak_planks", k % 3 == 0 ? "purple_terracotta" : k % 3 == 1 ? "gray_terracotta" : "brown_terracotta");   // 위층이 더 넓음
			f.fill(-4, 9, -4, 4, 9, -4, "stripped_dark_oak_log[axis=w]"); f.fill(-4, 9, 3, 4, 9, 3, "stripped_dark_oak_log[axis=w]"); for (int s = -1; s <= 1; s += 2) { f.fill(s * 4, 9, -3, s * 4, 9, 2, "stripped_dark_oak_log[axis=d]"); for (int q = 6; q <= 8; q++) { f.b(s, q, 3, "dark_oak_log"); f.b(s * 4, q, 0, "dark_oak_log"); } }
			f.gable(5, -5, 4, 10, 2, "deepslate_tile", "deepslate_tiles", "dark_oak_planks"); f.b(0, 13, 3, "purple_stained_glass"); f.b(0, 14, 3, "purple_stained_glass"); f.b(0, 21, 4, "polished_blackstone_wall"); f.b(0, 22, 4, "polished_blackstone_wall");
			f.door(0, 1, 2, "dark_oak"); for (int s = -1; s <= 1; s += 2) { f.b(s * 2, 2, 2, "purple_stained_glass_pane"); f.b(s * 3, 2, -1, "purple_stained_glass_pane"); for (int q = 7; q <= 8; q++) { f.b(s * 3, q, 3, "purple_stained_glass_pane"); f.b(s * 4, q, -2, "purple_stained_glass_pane"); f.b(s * 4, q, 2, "purple_stained_glass_pane"); } }
			for (int q = 1; q <= 5; q++) f.b(-2, q, 1, "ladder[facing=back]"); f.live(3, -3, 1, 4, "purple", "dark_oak", "soul_lantern"); f.b(-2, 1, 1, "ladder[facing=back]"); f.b(-2, 2, 1, "ladder[facing=back]"); f.b(0, 9, 0, "soul_lantern[hanging=true]"); f.b(0, 10, 0, "dark_oak_planks"); f.b(3, 6, -3, "bookshelf"); f.b(3, 7, -3, "candle[lit=true]"); f.b(-3, 6, -3, "barrel"); f.b(-3, 8, 2, "cobweb");
			for (int q = 1; q <= 19; q++) { int off = q > 15 ? lean : 0; f.b(lean * 3 + off, q, -4 + (q < 6 ? 0 : 1), q == 19 ? "deepslate_tile_wall" : "cobbled_deepslate"); } f.b(-3 * lean, 5, 3, "iron_chain"); f.b(-3 * lean, 4, 3, "soul_lantern[hanging=true]");
		}
		void cathedral(F f) {
			f.fill(-9, 0, -20, 9, 0, 18, "polished_deepslate"); f.room(6, -17, 14, 1, 14, "polished_blackstone", "deepslate_tiles", W); f.gable(7, -18, 15, 15, 2, "deepslate_tile", "deepslate_tiles", "deepslate_bricks");
			for (int d = -14; d <= 10; d += 4) for (int s = -1; s <= 1; s += 2) {   // 색유리 창 + 버팀벽
				for (int q = 4; q <= 11; q++) for (int e = 0; e <= 1; e++) f.b(s * 6, q, d + e, q == 11 ? "magenta_stained_glass" : (q + d) % 3 == 0 ? "magenta_stained_glass" : "purple_stained_glass");
				for (int q = 1; q <= 13; q++) for (int o = 7; o <= 9 - q / 5; o++) f.b(s * o, q, d - 2, W[0]); f.b(s * 7, 14, d - 2, "deepslate_tile_wall"); f.b(s * 7, 15, d - 2, "soul_lantern"); }
			for (int s = -1; s <= 1; s += 2) { int tx = s * 8;   // 쌍둥이 첨탑
				for (int q = 1; q <= 27; q++) for (int a = -3; a <= 3; a++) for (int d = 11; d <= 17; d++) { int o = Math.max(Math.abs(a), Math.abs(d - 14)); boolean c = Math.abs(a) == 3 && Math.abs(d - 14) == 3, win = o == 3 && (a == 0 || d == 14) && (q > 6 && q < 11 || q > 14 && q < 18); boolean bell = q >= 21 && q <= 25 && o == 3 && (Math.abs(a) <= 1 || Math.abs(d - 14) <= 1);
					f.b(tx + a, q, d, o < 3 ? q == 20 || q == 12 ? "deepslate_tiles" : "air" : bell ? "air" : win ? "purple_stained_glass" : c ? "polished_blackstone" : q % 7 == 6 ? "chiseled_deepslate" : pick(h(a, q, d) >> 2, W)); }
				f.b(tx, 26, 14, "deepslate_tiles"); f.b(tx, 25, 14, "bell[attachment=ceiling]"); f.b(tx, 21, 14, "soul_lantern");
				for (int q = 0; q < 17; q++) { double w = 3.9 * (1 - q / 17.0); for (int a = -4; a <= 4; a++) for (int d = 10; d <= 18; d++) if (Math.max(Math.abs(a), Math.abs(d - 14)) <= w) f.b(tx + a, 28 + q, d, q % 6 == 5 ? "crying_obsidian" : "deepslate_tiles"); } f.b(tx, 45, 14, "deepslate_tile_wall"); f.b(tx, 46, 14, "deepslate_tile_wall"); f.b(tx, 47, 14, "end_rod");
				for (int a = -3; a <= 3; a += 6) for (int d = 11; d <= 17; d += 6) { f.b(tx + a, 28, d, "polished_blackstone_wall"); f.b(tx + a, 29, d, "polished_blackstone_wall"); f.b(tx + a, 30, d, "soul_lantern"); } }
			f.fill(-4, 1, 14, 4, 20, 14, W);   // 정면: 장미창 + 뾰족 문
			for (int a = -4; a <= 4; a++) for (int q = 9; q <= 17; q++) { double p = r(a, q - 13); if (p <= 4.2) f.b(a, q, 14, p > 3.4 ? "polished_blackstone" : p < 1 ? "pearlescent_froglight" : Math.floorMod(ri(Math.toDegrees(Math.atan2(q - 13, a))), 60) < 30 ? "purple_stained_glass" : "magenta_stained_glass"); }
			for (int a = -2; a <= 2; a++) for (int q = 1; q <= 6 - Math.abs(a); q++) for (int d = 13; d <= 15; d++) f.b(a, q, d, "air"); f.b(-3, 3, 15, "soul_wall_torch[facing=front]"); f.b(3, 3, 15, "soul_wall_torch[facing=front]");
			for (int q = 0; q < 20; q++) { double w = 2.6 * (1 - q / 20.0); for (int a = -3; a <= 3; a++) for (int d = -9; d <= -3; d++) if (Math.max(Math.abs(a), Math.abs(d + 6)) <= w) f.b(a, 28 + q, d, "deepslate_tiles"); } f.b(0, 48, -6, "end_rod");
			for (int d = -8; d <= 9; d += 3) for (int s = -1; s <= 1; s += 2) for (int a = 2; a <= 4; a++) f.b(s * a, 1, d, "dark_oak_stairs[facing=front]"); for (int d = -11; d <= 13; d++) f.b(0, 1, d, "purple_carpet");
			f.fill(-4, 1, -16, 4, 1, -13, "polished_blackstone"); f.b(0, 2, -14, "chiseled_deepslate"); f.b(0, 3, -14, "soul_campfire"); f.b(-3, 2, -14, "candle[candles=4,lit=true]"); f.b(3, 2, -14, "candle[candles=4,lit=true]"); f.b(0, 2, -16, "amethyst_block"); for (int q = 3; q <= 9; q++) f.b(0, q, -16, q % 2 == 0 ? "crying_obsidian" : "amethyst_block");
			for (int a = -3; a <= 3; a++) for (int q = 4; q <= 11; q++) if (Math.abs(a) + Math.max(0, q - 8) <= 3) f.b(a, q, -17, (a + q & 1) == 0 ? "purple_stained_glass" : "magenta_stained_glass");
			for (int d = -10; d <= 10; d += 5) { for (int q = 15; q >= 11; q--) f.b(0, q, d, "iron_chain"); f.b(0, 10, d, "soul_lantern[hanging=true]"); f.fill(-5, 15, d, 5, 15, d, "dark_oak_log[axis=w]"); }
		}
	}
}
