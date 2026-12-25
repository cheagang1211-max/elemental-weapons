package com.elementalweapons.world.sky;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;

/** 마을 설계 도구: 길, 집터, 땅, 그리고 어느 방향으로든 돌려 지을 수 있는 건물 조각들 */
abstract class TownKit {
	static final int RI = TownModel.RI, RO = TownModel.RO, S = TownModel.S;
	final TownModel m;
	/** 설계한 땅 높이 (자연 지형과 섞기 전) */
	final int[] plan = new int[(2 * S + 1) * (2 * S + 1)];
	String soil = "ew:elemental_dirt", rock = "stone";

	TownKit(TownModel m) { this.m = m; }

	static int h(int x, int y, int z) { return TownModel.h(x, y, z); }
	static double r(double x, double z) { return Math.hypot(x, z); }
	static int ri(double v) { return (int) Math.round(v); }
	static String pick(int k, String... a) { return a[Math.floorMod(k, a.length)]; }
	void set(int x, int y, int z, String s) { m.set(x, y, z, s); }
	int g(int x, int z) { return m.g(x, z); }
	boolean isPath(int x, int z) { return TownModel.inside(x, z) && m.path[TownModel.col(x, z)]; }
	boolean isBusy(int x, int z) { return TownModel.inside(x, z) && m.busy[TownModel.col(x, z)]; }

	// ---------------- 길 ----------------
	void trace(double x0, double z0, double x1, double z1, double w) {
		int n = Math.max(1, (int) (r(x1 - x0, z1 - z0) * 3));
		for (int i = 0; i <= n; i++) spot(x0 + (x1 - x0) * i / n, z0 + (z1 - z0) * i / n, w);
	}
	void spot(double x, double z, double w) {
		for (int a = (int) Math.floor(x - w); a <= Math.ceil(x + w); a++) for (int b = (int) Math.floor(z - w); b <= Math.ceil(z + w); b++)
			if (TownModel.inside(a, b) && r(a - x, b - z) <= w) m.path[TownModel.col(a, b)] = true;
	}
	void ring(double rad, double w) { for (double a = 0; a < Math.PI * 2; a += 0.3 / rad) spot(Math.cos(a) * rad, Math.sin(a) * rad, w); }
	/** 성문마다 안쪽 r0까지 이어지는 길. wiggle > 0 이면 구불구불 */
	void gatePaths(double r0, double w, double wiggle) {
		for (int i = 0; i < m.gates.length; i++) {
			double a = m.gates[i], px = Math.cos(a) * RO, pz = Math.sin(a) * RO;
			for (double q = RO; q >= r0; q -= 1) {
				double off = wiggle * Math.sin((RO - q) / 9.0 + i) * Math.min(1, (RO - q) / 12);
				double x = Math.cos(a) * q - Math.sin(a) * off, z = Math.sin(a) * q + Math.cos(a) * off;
				trace(px, pz, x, z, w); px = x; pz = z;
			}
		}
	}

	// ---------------- 집터 ----------------
	record Lot(int x, int z, int f, int half) {}

	boolean free(int x, int z, int half) {
		for (int a = -half; a <= half; a++) for (int b = -half; b <= half; b++) if (r(x + a, z + b) > RI - 1 || isPath(x + a, z + b) || isBusy(x + a, z + b)) return false;
		return true;
	}
	void take(int x, int z, int half) { for (int a = -half; a <= half; a++) for (int b = -half; b <= half; b++) if (TownModel.inside(x + a, z + b)) m.busy[TownModel.col(x + a, z + b)] = true; }

	/** 둘레 rad에 집터 n곳 (길과 겹치면 조금씩 비켜 봄) */
	List<Lot> around(double rad, int n, int half, double a0) {
		List<Lot> out = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			double a = a0 + i * Math.PI * 2 / n;
			search:
			for (int t = 0; t < 40; t++) {
				double aa = a + ((t % 8 + 1) / 2) * (t % 2 == 0 ? 1 : -1) * 2.2 / rad, rr = rad + new int[]{0, 1, -1, 2, -2}[t / 8];
				int x = ri(Math.cos(aa) * rr), z = ri(Math.sin(aa) * rr);
				if (!free(x, z, half)) continue;
				out.add(lot(x, z, half));
				break search;
			}
		}
		return out;
	}
	/** 가게 두 곳: 되도록 서로 반대쪽, 자리가 없으면 조금씩 바깥으로 */
	List<Lot> stores(double rad, double a0) {
		List<Lot> out = new ArrayList<>();
		for (double q = rad; q < rad + 16 && out.size() < 2; q += 1)
			for (int i = 0; i < 90 && out.size() < 2; i++) {
				double a = a0 + (out.isEmpty() ? 0 : Math.PI) + (i % 2 == 0 ? 1 : -1) * i * 0.035;
				int x = ri(Math.cos(a) * q), z = ri(Math.sin(a) * q);
				if (free(x, z, 5)) out.add(lot(x, z, 5));
			}
		return out;
	}
	/** 바둑판처럼 빈자리를 채움 */
	List<Lot> grid(int step, int half, double rMin, double rMax) {
		List<Lot> out = new ArrayList<>();
		for (int x = -step * 5; x <= step * 5; x += 2) for (int z = -step * 5; z <= step * 5; z += 2) {
			double q = r(x, z);
			if (q < rMin || q > rMax || !free(x, z, half)) continue;
			out.add(lot(x, z, half));
		}
		return out;
	}
	Lot lot(int x, int z, int half) {
		take(x, z, half);
		int f = Math.abs(x) > Math.abs(z) ? (x > 0 ? 1 : 3) : (z > 0 ? 2 : 0);   // 문은 광장 쪽
		int lv = plan[TownModel.col(x, z)];
		for (int a = -half; a <= half; a++) for (int b = -half; b <= half; b++) plan[TownModel.col(x + a, z + b)] = lv;
		m.lots.add(new int[]{x, z, f, half});
		return new Lot(x, z, f, half);
	}
	/** 집 문 앞에서 가장 가까운 길까지 작은 길 */
	void doorstep(Lot l, double w) {
		int dx = new int[]{0, -1, 0, 1}[l.f], dz = new int[]{1, 0, -1, 0}[l.f];
		int x = l.x + dx * (l.half + 1), z = l.z + dz * (l.half + 1), bx = 0, bz = 0; double best = 1e9;
		for (int a = -20; a <= 20; a++) for (int b = -20; b <= 20; b++) if (isPath(x + a, z + b) && r(a, b) < best) { best = r(a, b); bx = x + a; bz = z + b; }
		if (best < 20) {
			int n = Math.max(1, (int) (best * 3));
			for (int i = 0; i <= n; i++) { double px = x + (bx - x) * (double) i / n, pz = z + (bz - z) * (double) i / n; if (!isBusy(ri(px), ri(pz))) spotFree(px, pz, w); }
		}
	}
	private void spotFree(double x, double z, double w) {
		for (int a = (int) Math.floor(x - w); a <= Math.ceil(x + w); a++) for (int b = (int) Math.floor(z - w); b <= Math.ceil(z + w); b++)
			if (TownModel.inside(a, b) && r(a - x, b - z) <= w && !isBusy(a, b)) m.path[TownModel.col(a, b)] = true;
	}

	// ---------------- 땅 ----------------
	interface Top { String at(int x, int z, double r, boolean path, boolean edge); }

	/** 설계 높이 → 테두리에서 자연 지형과 부드럽게 이음. keep: 남겨 둘 이웃 시설, gone: 치울 옛 시설 (모형 좌표) */
	void ground(Top top, List<int[]> keep, List<int[]> gone) {
		for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) {
			int c = TownModel.col(x, z), nat = m.natural[c];
			if (nat == Integer.MIN_VALUE) continue;
			double q = r(x, z);
			boolean old = false, stay = false;
			for (int[] p : gone) if (Math.abs(p[0] - x) <= 9 && Math.abs(p[1] - z) <= 9) old = true;
			for (int[] p : keep) if (Math.abs(p[0] - x) <= 8 && Math.abs(p[1] - z) <= 8) stay = true;
			if (q > RO && !old || q > RI && stay) continue;
			double t = Math.max(0, Math.min(1, (q - RI) / (RO - RI))); t = t * t * (3 - 2 * t);
			int gy = Math.max(-18, slope(x, z, q, ri(plan[c] + (nat - plan[c]) * t)));
			m.ground[c] = gy;
			boolean p = isPath(x, z);
			boolean edge = p && !(isPath(x + 1, z) && isPath(x - 1, z) && isPath(x, z + 1) && isPath(x, z - 1));
			set(x, gy, z, top.at(x, z, q, p, edge));
			int low = Math.max(-19, Math.min(gy, nat) - 5);
			for (int y = gy - 1; y >= low; y--) set(x, y, z, y >= gy - 3 ? soil : rock);
		}
	}

	/** 마을 어귀 길: 산이나 골짜기와 만나도 한 칸에 한 칸씩만 오르내리게 함 */
	private int slope(int x, int z, double q, int gy) {
		if (q > RO || q < 40) return gy;
		for (double a : m.gates) {
			double cs = Math.cos(a), sn = Math.sin(a), run = x * cs + z * sn, side = Math.abs(z * cs - x * sn);
			if (run <= 0 || side > 14) continue;
			int n = m.natural[TownModel.col(ri(cs * RO), ri(sn * RO))];
			if (n == Integer.MIN_VALUE) continue;
			double room = 0.9 * Math.max(0, RO - run) + 2 * Math.max(0, side - 4);
			gy = (int) Math.max(Math.ceil(n - room), Math.min(Math.floor(n + room), gy));
		}
		return gy;
	}

	/** 길가를 따라 간격을 두고 무언가를 세움 */
	interface Put { void at(int x, int y, int z); }
	void along(int gap, double rMin, double rMax, Put put) {
		List<int[]> done = new ArrayList<>();
		for (int x = -S; x <= S; x++) for (int z = -S; z <= S; z++) {
			double q = r(x, z);
			if (q < rMin || q > rMax || isPath(x, z) || isBusy(x, z)) continue;
			if (!(isPath(x + 1, z) || isPath(x - 1, z) || isPath(x, z + 1) || isPath(x, z - 1))) continue;
			boolean near = false;
			for (int[] d : done) if (r(d[0] - x, d[1] - z) < gap) { near = true; break; }
			if (near) continue;
			done.add(new int[]{x, z});
			put.at(x, g(x, z), z);
		}
	}
	/** 빈 땅에 흩뿌림 */
	void scatter(int cell, int salt, double rMin, double rMax, int half, Put put) {
		for (int a = -S / cell - 1; a <= S / cell; a++) for (int b = -S / cell - 1; b <= S / cell; b++) {
			int k = h(a, salt + m.rg * 7, b), x = a * cell + k % cell, z = b * cell + (k / 97) % cell;
			double q = r(x, z);
			if (q < rMin || q > rMax || !TownModel.inside(x, z) || m.ground[TownModel.col(x, z)] == Integer.MIN_VALUE) continue;
			boolean bad = false;
			for (int i = -half; i <= half && !bad; i++) for (int j = -half; j <= half; j++) if (isPath(x + i, z + j) || isBusy(x + i, z + j)) { bad = true; break; }
			if (!bad) put.at(x, g(x, z), z);
		}
	}

	// ---------------- 덩어리 ----------------
	void disc(int x, int y, int z, double rad, String s) { int q = (int) Math.ceil(rad); for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) if (r(a, b) <= rad) set(x + a, y, z + b, s); }
	void hoop(int x, int y, int z, double in, double out, String s) { int q = (int) Math.ceil(out); for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) { double d = r(a, b); if (d <= out && d > in) set(x + a, y, z + b, s); } }
	void col(int x, int y0, int y1, int z, String s) { for (int y = y0; y <= y1; y++) set(x, y, z, s); }
	void tube(int x, int y0, int y1, int z, double rad, String... s) {
		int q = (int) Math.ceil(rad);
		for (int y = y0; y <= y1; y++) for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) { double d = r(a, b); if (d <= rad) set(x + a, y, z + b, d > rad - 1 ? pick(h(x + a, y, z + b) >> 3, s) : "air"); }
	}
	void ball(double x, double y, double z, double rx, double ry, String... s) {
		for (int a = (int) Math.floor(x - rx); a <= Math.ceil(x + rx); a++) for (int b = (int) Math.floor(z - rx); b <= Math.ceil(z + rx); b++) for (int c = (int) Math.floor(y - ry); c <= Math.ceil(y + ry); c++) {
			double d = ((a - x) * (a - x) + (b - z) * (b - z)) / (rx * rx) + (c - y) * (c - y) / (ry * ry);
			if (d <= 1) set(a, c, b, pick(h(a, c, b) >> 4, s));
		}
	}
	/** 잎 뭉치: 가장자리가 거칠고, 이미 있는 블록은 건드리지 않음 */
	void leaves(double x, double y, double z, double rx, double ry, String... s) {
		for (int a = (int) Math.floor(x - rx); a <= Math.ceil(x + rx); a++) for (int b = (int) Math.floor(z - rx); b <= Math.ceil(z + rx); b++) for (int c = (int) Math.floor(y - ry); c <= Math.ceil(y + ry); c++) {
			double d = ((a - x) * (a - x) + (b - z) * (b - z)) / (rx * rx) + (c - y) * (c - y) / (ry * ry);
			if (d <= 1 - (h(a, c, b) % 5) * 0.07) m.setIfEmpty(a, c, b, pick(h(a, c + 50, b) >> 4, s));
		}
	}
	void dome(int x, int y, int z, double rad, double tall, String... s) {
		int q = (int) Math.ceil(rad);
		for (int c = 0; c <= tall; c++) { double rr = rad * Math.sqrt(Math.max(0, 1 - (c / (tall + 0.6)) * (c / (tall + 0.6))));
			for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) { double d = r(a, b); if (d <= rr + 0.3) set(x + a, y + c, z + b, d > rr - 1.2 || c >= tall - 0.5 ? pick(h(x + a, y + c, z + b) >> 3, s) : "air"); } }
	}
	void cone(int x, int y, int z, double rad, int tall, String... s) {
		int q = (int) Math.ceil(rad);
		for (int c = 0; c < tall; c++) { double rr = rad * (1 - c / (double) tall);
			for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) { double d = r(a, b); if (d <= rr + 0.2) set(x + a, y + c, z + b, d > rr - 1.4 ? pick(h(x + a, y + c, z + b) >> 3, s) : "air"); } }
	}
	void line(double x0, double y0, double z0, double x1, double y1, double z1, double w, String... s) {
		int n = (int) Math.ceil(Math.max(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)), Math.abs(z1 - z0)) * 2) + 1;
		for (int i = 0; i <= n; i++) { double t = i / (double) n, x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t, z = z0 + (z1 - z0) * t;
			if (w <= 0.6) set(ri(x), ri(y), ri(z), pick(h(ri(x), ri(y), ri(z)) >> 3, s)); else ball(x, y, z, w, w, s); }
	}
	/** 늘어진 사슬 */
	void cable(int x0, int y0, int z0, int x1, int y1, int z1, double sag, String chain) {
		int n = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0));
		String ax = Math.abs(x1 - x0) >= Math.abs(z1 - z0) ? "x" : "z";
		for (int i = 0; i <= n; i++) { double t = i / (double) n; m.setIfEmpty(ri(x0 + (x1 - x0) * t), ri(y0 + (y1 - y0) * t - sag * 4 * t * (1 - t)), ri(z0 + (z1 - z0) * t), chain + "[axis=" + ax + "]"); }
	}
	void tree(int x, int y, int z, int tall, double rad, String log, String... lv) {
		for (int i = 0; i < 4; i++) { double a = i * 1.6 + h(x, 1, z) % 7; leaves(x + Math.cos(a) * rad * 0.5, y + tall - 1 + i % 2, z + Math.sin(a) * rad * 0.5, rad * 0.75, rad * 0.6, lv); }
		leaves(x, y + tall + rad * 0.4, z, rad * 0.8, rad * 0.7, lv);
		col(x, y + 1, y + tall, z, log);
	}

	// ---------------- 돌려 짓는 틀: 문이 +z(앞) ----------------
	final class F {
		final int x, y, z, f;
		F(int x, int y, int z, int f) { this.x = x; this.y = y; this.z = z; this.f = f; }
		F(Lot l) { this(l.x, g(l.x, l.z), l.z, l.f); }
		int wx(int a, int b) { return switch (f) { case 1 -> x - b; case 2 -> x - a; case 3 -> x + b; default -> x + a; }; }
		int wz(int a, int b) { return switch (f) { case 1 -> z + a; case 2 -> z - b; case 3 -> z - a; default -> z + b; }; }
		String turn(String s) {
			if (s.indexOf('[') < 0) return s;
			String[] o = {"south", "west", "north", "east"};
			return s.replace("=front", "=" + o[f]).replace("=back", "=" + o[(f + 2) % 4]).replace("=left", "=" + o[(f + 1) % 4]).replace("=right", "=" + o[(f + 3) % 4])
					.replace("axis=w", f % 2 == 0 ? "axis=x" : "axis=z").replace("axis=d", f % 2 == 0 ? "axis=z" : "axis=x");
		}
		void b(int a, int h, int d, String s) { TownKit.this.set(wx(a, d), y + h, wz(a, d), turn(s)); }
		void fill(int a0, int h0, int d0, int a1, int h1, int d1, String... s) { for (int a = a0; a <= a1; a++) for (int d = d0; d <= d1; d++) for (int q = h0; q <= h1; q++) b(a, q, d, pick(TownKit.h(wx(a, d), q, wz(a, d)) >> 3, s)); }
		/** 빈 방: 벽 + 네 귀퉁이 기둥 + 바닥 */
		void room(int hw, int d0, int d1, int h0, int h1, String corner, String floor, String... wall) {
			for (int a = -hw; a <= hw; a++) for (int d = d0; d <= d1; d++) {
				boolean ea = Math.abs(a) == hw, ed = d == d0 || d == d1;
				b(a, h0 - 1, d, floor);
				for (int q = h0; q <= h1; q++) b(a, q, d, ea && ed ? corner : ea || ed ? pick(TownKit.h(wx(a, d), q, wz(a, d)) >> 3, wall) : "air");
			}
		}
		void door(int a, int h, int d, String wood) { b(a, h, d, wood + "_door[facing=back,half=lower]"); b(a, h + 1, d, wood + "_door[facing=back,half=upper]"); }
		/** 박공 지붕: 용마루가 앞뒤로 뻗음. rise 2 = 가파른 지붕 */
		void gable(int hw, int d0, int d1, int h, int rise, String mat, String full, String wall) {
			for (int s = 0; s <= hw; s++) for (int d = d0; d <= d1; d++) {
				int q = h + s * rise;
				if (s == hw) { for (int k = 0; k < rise; k++) b(0, q + k, d, k == rise - 1 ? mat + "_slab" : full); }
				else {
					for (int k = 0; k < rise - 1; k++) { b(-hw + s, q + k, d, full); b(hw - s, q + k, d, full); }
					b(-hw + s, q + rise - 1, d, mat + "_stairs[facing=right]"); b(hw - s, q + rise - 1, d, mat + "_stairs[facing=left]");
				}
				if (d == d0 + 1 || d == d1 - 1) for (int a = -hw + s + 1; a < hw - s; a++) for (int k = 0; k < rise; k++) b(a, q + k, d, wall);
				else if (d > d0 && d < d1) for (int a = -hw + s + 1; a < hw - s; a++) for (int k = 0; k < rise; k++) b(a, q + k, d, "air");
			}
		}
		/** 사방으로 기운 지붕 */
		void hip(int hw, int d0, int d1, int h, String mat, String full) {
			for (int s = 0; hw - s >= 0 && d0 + s <= d1 - s; s++) for (int a = -hw + s; a <= hw - s; a++) for (int d = d0 + s; d <= d1 - s; d++) {
				String v = hw - s == 0 || d0 + s == d1 - s ? mat + "_slab" : d == d1 - s ? mat + "_stairs[facing=back]" : d == d0 + s ? mat + "_stairs[facing=front]" : a == -hw + s ? mat + "_stairs[facing=right]" : a == hw - s ? mat + "_stairs[facing=left]" : null;
				if (v != null) b(a, h + s, d, v);
			}
		}
		/** 살림살이: 침대, 작업대, 통, 식탁, 천장 등불 */
		void live(int hw, int d0, int h, int ceil, String bed, String wood, String lamp) {
			b(hw - 1, h, d0 + 2, bed + "_bed[facing=back,part=foot]"); b(hw - 1, h, d0 + 1, bed + "_bed[facing=back,part=head]");
			b(-hw + 1, h, d0 + 1, "crafting_table"); b(-hw + 2, h, d0 + 1, "bookshelf"); b(-hw + 1, h, d0 + 2, "barrel");
			b(-hw + 1, h, 1, wood + "_fence"); b(-hw + 1, h + 1, 1, wood + "_pressure_plate");
			b(0, ceil, 0, lamp + "[hanging=true]");
		}
	}

	/** 상인(원소 상인) · 대장장이 가게. 주인은 가운데(0,0)에 섬 */
	void shop(Lot l, boolean smith, String post, String floor, String counter, String cloth1, String cloth2, String lamp, String fence) {
		F f = new F(l);
		for (int a = -4; a <= 4; a++) for (int d = -4; d <= 4; d++) {
			f.b(a, 0, d, floor);
			for (int q = 1; q <= 6; q++) f.b(a, q, d, "air");
			if (Math.abs(a) == 4 && Math.abs(d) == 4) for (int q = 1; q <= 4; q++) f.b(a, q, d, post);
			String c = Math.floorMod(a, 4) < 2 ? cloth1 : cloth2;
			f.b(a, d >= 3 ? 4 : d >= 0 ? 5 : d >= -3 ? 6 : 5, d, c);   // 앞으로 기운 차양
			if (d == -4 && Math.abs(a) < 4) for (int q = 1; q <= 4; q++) f.b(a, q, d, floor);
			if (d == 2 && a != 0 && Math.abs(a) <= 3) f.b(a, 1, d, counter);
			if (d == -3 && Math.abs(a) <= 3) f.b(a, 1, d, "barrel");
		}
		for (int s = -1; s <= 1; s += 2) { f.b(s * 4, 5, -4, post); f.b(s * 4, 5, 0, post); f.b(s * 4, 4, 0, post); }
		if (smith) { f.b(-2, 1, -3, "anvil"); f.b(2, 1, -3, "blast_furnace[facing=front,lit=true]"); f.b(0, 1, -3, "smithing_table"); f.b(3, 1, -2, "grindstone[face=floor]"); f.b(-3, 1, 0, "lava_cauldron"); }
		else { f.b(-2, 2, 2, "potted_red_tulip"); f.b(2, 2, 2, "potted_cornflower"); f.b(-1, 2, -3, "decorated_pot"); f.b(3, 1, -1, "chiseled_bookshelf[facing=left]"); }
		f.b(0, 4, 0, "air"); f.b(-2, 5, -1, lamp + "[hanging=true]"); f.b(2, 5, -1, lamp + "[hanging=true]");
		f.b(4, 1, 5, fence);
		m.signs.add(new TownModel.Sign(f.wx(4, 5), f.y + 2, f.wz(4, 5), new int[]{0, 4, 8, 12}[f.f], smith ? new String[]{"대장장이", "강화 재료 · 갑옷"} : new String[]{"상인", "원소 상인"}));
		BlockPos p = new BlockPos(l.x, f.y + 1, l.z);
		if (smith) m.smith = p; else m.merchant = p;
	}

	/** 성문 자리마다 (중심에서 q만큼, 길에 수직으로) */
	interface Gate { void at(double cx, double cz, double tx, double tz, int i); }
	void gates(double q, Gate gt) { for (int i = 0; i < m.gates.length; i++) { double a = m.gates[i]; gt.at(Math.cos(a) * q, Math.sin(a) * q, -Math.sin(a), Math.cos(a), i); } }

	void welcome(String... text) {   // 첫 성문 안쪽 안내판
		double a = m.gates.length > 0 ? m.gates[0] : 0;
		for (int off = 4; off < 9; off++) {
			int x = ri(Math.cos(a) * 60 - Math.sin(a) * off), z = ri(Math.sin(a) * 60 + Math.cos(a) * off);
			if (isPath(x, z) || isBusy(x, z) || !m.empty(x, g(x, z) + 1, z)) continue;
			int rot = Math.floorMod(ri(Math.toDegrees(Math.atan2(-Math.cos(a), Math.sin(a))) / 22.5), 16);
			m.signs.add(new TownModel.Sign(x, g(x, z) + 1, z, rot, text));
			return;
		}
	}
	abstract void design(List<int[]> keep, List<int[]> gone);
}
