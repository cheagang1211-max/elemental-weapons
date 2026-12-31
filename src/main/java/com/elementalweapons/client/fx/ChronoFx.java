package com.elementalweapons.client.fx;

import static com.elementalweapons.client.fx.SkillVfx.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.skill.ChronoArts;
import com.elementalweapons.spell.CombatFxNet;

/** 시간술사 연출: 시계판·장식 바늘·톱니·모래·시간의 균열. 모두 색 사각형으로 그림 */
public final class ChronoFx {
	private ChronoFx() {}

	private record Fx1(int kind, Vec3 a, Vec3 b, float size, int color, float life, int flags, long born) {}
	private static final List<Fx1> LIVE = new ArrayList<>();
	private static final Map<Integer, ArrayDeque<double[]>> TRAIL = new HashMap<>();
	private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
	private static final int GREEN = 0x3CFFB4, PALE = 0xCFFFEA, IVORY = 0xFFF1D2, GOLD = 0xFFC24A, DEEP = 0x9A6420, ORANGE = 0xFF8A2A;

	static void receive(CombatFxNet.Vfx v, long now) {
		if (LIVE.size() > 160) LIVE.remove(0);
		LIVE.add(new Fx1(v.kind(), new Vec3(v.ax(), v.ay(), v.az()), new Vec3(v.bx(), v.by(), v.bz()), v.size(), v.color(), Math.max(1, v.life()), v.flags(), now + v.delay()));
	}
	static void clear() { LIVE.clear(); TRAIL.clear(); }
	static void tick(Minecraft mc, long now) {
		LIVE.removeIf(s -> now > s.born + s.life + 1 || now < s.born - 200);
		boolean any = false;
		for (Fx1 s : LIVE) if (s.kind == ChronoArts.GHOST) {
			any = true; Entity e = mc.level.getEntity(s.flags); if (e == null) continue;
			ArrayDeque<double[]> q = TRAIL.computeIfAbsent(s.flags, k -> new ArrayDeque<>());
			if (q.isEmpty() || q.peekLast()[4] != now) q.addLast(new double[]{e.getX(), e.getY(), e.getZ(), e.getVisualRotationYInDegrees(), now});
			while (q.size() > 44) q.removeFirst();
		}
		if (!any) TRAIL.clear();
	}

	static void render(Vec3 cam, float now, List<float[]> glow, List<float[]> solid) {
		for (Fx1 s : LIVE) {
			float t = now - s.born; if (t < 0 || t > s.life) continue;
			Vec3 a = s.a.subtract(cam);
			switch (s.kind) {
				case ChronoArts.HAND -> shot(s, a, s.b.subtract(cam), t, glow, solid);
				case ChronoArts.GOLDEN -> golden(s, a, t, glow, solid);
				case ChronoArts.ULT -> doom(s, a, t, glow, solid);
				case ChronoArts.DOME -> dome(s, a, t, glow, solid);
				case ChronoArts.FACE -> face(s, a, t, glow, solid);
				case ChronoArts.SHARDS -> shards(a, t, s.life, s.size, s.color, 60, 5, glow, solid);
				case ChronoArts.HASTE -> haste(s, cam, t, glow, solid);
				case ChronoArts.GHOST -> ghosts(s, cam, t, glow, solid);
				case ChronoArts.GLASS -> glass(s, a, t, glow, solid);
				default -> { }
			}
		}
	}

	/** 궁극기 동안 3인칭 카메라가 물러나는 거리: 화면을 그릴 때마다 계산해서 끊기지 않음 */
	public static float zoom(int me, float now) {
		for (Fx1 s : LIVE) if (s.kind == ChronoArts.ULT && (int) s.b.y == me) {
			float t = now - s.born, u = Mth.clamp(Math.min(t / 26F, (ChronoArts.DOOM - 8 - t) / 16F), 0, 1);
			if (u > 0) return 9 * u * u * (3 - 2 * u);
		}
		return 0;
	}

	// ================================================================ 화면 어둡게 (궁극기): [검정 0~1, 빛줄 0~1, 하양 0~1]
	public static float[] veil(Vec3 cam, float now) {
		for (Fx1 s : LIVE) if (s.kind == ChronoArts.ULT && s.a.distanceToSqr(cam) < 44 * 44) {
			float t = now - s.born, d0 = ChronoArts.DARK0, br = ChronoArts.BREAK;
			if (t < d0 || t > br + 9) continue;
			return t < br ? new float[]{.97F * smooth((t - d0) / 4F), outCubic((t - d0 - 2) / 9F), 0} : new float[]{0, 0, .75F * (1 - outCubic((t - br) / 9F))};
		}
		return null;
	}

	// ================================================================ 그리기 도구
	/** 평면: 가운데 c, 오른쪽 u, 위(12시) v, 앞면 방향 n */
	private record Pl(Vec3 c, Vec3 u, Vec3 v, Vec3 n) {
		static Pl flat(Vec3 c, float yaw) { double r = Math.toRadians(yaw); Vec3 f = new Vec3(-Math.sin(r), 0, Math.cos(r)); return new Pl(c, new Vec3(-f.z, 0, f.x), f, Y); }
		static Pl wall(Vec3 c, float yaw) { double r = Math.toRadians(yaw); Vec3 f = new Vec3(-Math.sin(r), 0, Math.cos(r)); return new Pl(c, new Vec3(-f.z, 0, f.x), Y, f.scale(-1)); }
		static Pl board(Vec3 c) { Vec3 n = c.lengthSqr() < 1e-6 ? Z : c.scale(-1).normalize(); Vec3 u = Y.cross(n); u = u.lengthSqr() < 1e-6 ? X : u.normalize(); return new Pl(c, u, n.cross(u).normalize(), n); }
		Vec3 at(double x, double y) { return at(x, y, 0); }
		Vec3 at(double x, double y, double z) { return new Vec3(c.x + u.x * x + v.x * y + n.x * z, c.y + u.y * x + v.y * y + n.y * z, c.z + u.z * x + v.z * y + n.z * z); }
		Pl move(double x, double y, double z) { return new Pl(at(x, y, z), u, v, n); }
		/** 시계 방향으로 a만큼 돌림 */
		Pl spin(double a) { double cs = Math.cos(a), sn = Math.sin(a); return new Pl(c, u.scale(cs).subtract(v.scale(sn)), u.scale(sn).add(v.scale(cs)), n); }
		/** u축으로 기울임 */
		Pl tilt(double a) { double cs = Math.cos(a), sn = Math.sin(a); return new Pl(c, u, v.scale(cs).add(n.scale(sn)), n.scale(cs).subtract(v.scale(sn))); }
	}
	private static float hash(int i) { double s = Math.sin(i * 127.1 + 311.7) * 43758.5453; return (float) (s - Math.floor(s)); }
	private static float back(float x) { x = Mth.clamp(x, 0, 1); float u = x - 1; return 1 + 2.4F * u * u * u + 1.4F * u * u; }

	/** 평면 위 선분 (폭 w0→w1) */
	private static void line(List<float[]> o, Pl p, double x0, double y0, double x1, double y1, double w0, double w1, double z, int col, float a0, float a1) {
		double dx = x1 - x0, dy = y1 - y0, L = Math.hypot(dx, dy); if (L < 1e-5) return;
		double px = -dy / L / 2, py = dx / L / 2;
		quad(o, p.at(x0 - px * w0, y0 - py * w0, z), p.at(x0 + px * w0, y0 + py * w0, z), p.at(x1 + px * w1, y1 + py * w1, z), p.at(x1 - px * w1, y1 - py * w1, z), col, a0, a0, a1, a1);
	}
	/** 12시에서 시계 방향 각도의 살 (r0→r1) */
	private static void ray(List<float[]> o, Pl p, double ang, double r0, double r1, double w0, double w1, double z, int col, float a0, float a1) {
		double s = Math.sin(ang), c = Math.cos(ang); line(o, p, s * r0, c * r0, s * r1, c * r1, w0, w1, z, col, a0, a1);
	}
	/** 고리 (일부만도 가능: from→to 라디안) */
	private static void ring(List<float[]> o, Pl p, double r0, double r1, double z, int col, float a0, float a1, double from, double to, int seg) {
		double px0 = 0, py0 = 0;
		for (int i = 0; i <= seg; i++) {
			double a = from + (to - from) * i / seg, s = Math.sin(a), c = Math.cos(a);
			if (i > 0) quad(o, p.at(px0 * r0, py0 * r0, z), p.at(s * r0, c * r0, z), p.at(s * r1, c * r1, z), p.at(px0 * r1, py0 * r1, z), col, a0, a0, a1, a1);
			px0 = s; py0 = c;
		}
	}
	private static void ring(List<float[]> o, Pl p, double r0, double r1, double z, int col, float al, int seg) { ring(o, p, r0, r1, z, col, al, al, 0, Math.PI * 2, seg); }
	private static final double TAU = Math.PI * 2;

	// ---------------- 로마 숫자 (획으로)
	private static final String[] ROMAN = {"XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"};
	/** (ang, r) 자리에 바깥을 위로 하는 숫자. h = 글자 높이 */
	private static void roman(List<float[]> o, Pl p, int n, double ang, double r, double h, double z, int col, float al) {
		String s = ROMAN[n]; double wI = .34, wX = .72, tot = 0; for (char ch : s.toCharArray()) tot += ch == 'I' ? wI : wX;
		Pl q = p.spin(ang).move(0, r, z); double x = -tot / 2 * h, t = h * .13;
		for (char ch : s.toCharArray()) {
			double w = (ch == 'I' ? wI : wX) * h, m = x + w / 2, e = w * .36;
			if (ch == 'I') line(o, q, m, -h / 2, m, h / 2, t, t, 0, col, al, al);
			else if (ch == 'V') { line(o, q, m - e, h / 2, m, -h / 2, t * 1.25, t * .8, 0, col, al, al); line(o, q, m + e, h / 2, m, -h / 2, t * .7, t * .6, 0, col, al, al); }
			else { line(o, q, m - e, h / 2, m + e, -h / 2, t * 1.25, t * 1.25, 0, col, al, al); line(o, q, m + e, h / 2, m - e, -h / 2, t * .65, t * .65, 0, col, al, al); }
			x += w;
		}
		line(o, q, -tot / 2 * h, h * .54, tot / 2 * h, h * .54, t * .55, t * .55, 0, col, al, al); line(o, q, -tot / 2 * h, -h * .54, tot / 2 * h, -h * .54, t * .55, t * .55, 0, col, al, al);
	}

	// ---------------- 장식 시계바늘: 길이 1 기준 [거리, 반폭]
	private static final double[][] LEAF = {{-.16, .012}, {-.13, .045}, {-.09, .018}, {0, .03}, {.06, .022}, {.30, .02}, {.36, .05}, {.42, .02}, {.52, .03}, {.60, .085}, {.68, .10}, {.76, .06}, {.86, .02}, {1, 0}};
	/** 0시 방향으로 뻗은 바늘. solid면 테두리·속 두 겹 + 두께, 아니면 빛 */
	private static void hand(List<float[]> glow, List<float[]> solid, Pl p, double L, double wide, int in, int rim, float al, float shine) {
		for (int k = 0; k < LEAF.length - 1; k++) {
			double y0 = LEAF[k][0] * L, y1 = LEAF[k + 1][0] * L, w0 = LEAF[k][1] * L * wide, w1 = LEAF[k + 1][1] * L * wide, b = .014 * L, z = .02 * L;
			if (solid != null) for (int sd = -1; sd <= 1; sd += 2) {
				quad(solid, p.at(-w0 - b, y0, 0), p.at(0, y0, sd * z), p.at(0, y1, sd * z), p.at(-w1 - b, y1, 0), mix(rim, 0, .22F), al);
				quad(solid, p.at(w0 + b, y0, 0), p.at(0, y0, sd * z), p.at(0, y1, sd * z), p.at(w1 + b, y1, 0), rim, al);
				quad(solid, p.at(-w0 * .7, y0, sd * z * .8), p.at(0, y0, sd * z * 1.6), p.at(0, y1, sd * z * 1.6), p.at(-w1 * .7, y1, sd * z * .8), mix(in, 0, .12F), al);
				quad(solid, p.at(w0 * .7, y0, sd * z * .8), p.at(0, y0, sd * z * 1.6), p.at(0, y1, sd * z * 1.6), p.at(w1 * .7, y1, sd * z * .8), in, al);
			}
			if (shine > 0) line(glow, p, 0, y0, 0, y1, w0 * 2.4 + b, w1 * 2.4 + b, z * 2, solid != null ? rim : in, shine, shine);
		}
		// 속이 빈 고리 장식
		List<float[]> o = solid != null ? solid : glow; float a = solid != null ? al : shine;
		for (int sd = -1; sd <= 1; sd += 2) { Pl q = p.move(0, L * .19, sd * .012 * L); ring(o, q, L * .042 * wide, L * .072 * wide, 0, rim, a, 14); for (int s2 = -1; s2 <= 1; s2 += 2) ring(o, p.move(s2 * L * .05 * wide, L * .47, sd * .012 * L), L * .024 * wide, L * .04 * wide, 0, rim, a, a, s2 > 0 ? 0 : Math.PI, s2 > 0 ? Math.PI * 1.4 : Math.PI * 2.4, 9); if (solid == null) break; }
	}

	// ---------------- 톱니바퀴 (두께 있음)
	/** 금속처럼 보이게 각도에 따라 밝기를 바꿈 */
	private static int metal(int col, double a, int hi) { double k = .5 + .5 * Math.sin(a * 2 + .7); return mix(mix(col, 0x000000, (float) (.38 * (1 - k))), hi, (float) (.42 * k * k)); }
	private static void gear(List<float[]> o, Pl p, double r, int teeth, double hole, double th, int spokes, int col, int hi, float al) {
		int seg = teeth * 4; double in = r * .74;
		for (int i = 0; i < seg; i++) {
			double a0 = TAU * i / seg, a1 = TAU * (i + 1) / seg; int q = i & 3;
			double r0 = q == 0 ? r * 1.13 : q == 1 ? r * 1.13 : r * .97, rr0 = q == 1 ? r * 1.13 : q == 0 ? r * .97 : r * .97, rr1 = q == 1 ? r * .97 : q == 0 ? r * 1.13 : r * .97;
			if (q == 0) { rr0 = r * 1.13; rr1 = r * 1.13; } else if (q == 1) { rr0 = r * 1.13; rr1 = r * .97; } else if (q == 3) { rr0 = r * .97; rr1 = r * 1.13; } else { rr0 = rr1 = r * .97; }
			double s0 = Math.sin(a0), c0 = Math.cos(a0), s1 = Math.sin(a1), c1 = Math.cos(a1); int m = metal(col, Math.atan2(p.u.x * s0 + p.v.x * c0, p.u.y * s0 + p.v.y * c0), hi);
			for (int sd = -1; sd <= 1; sd += 2) { double z = sd * th / 2;
				quad(o, p.at(s0 * in, c0 * in, z), p.at(s1 * in, c1 * in, z), p.at(s1 * rr1, c1 * rr1, z), p.at(s0 * rr0, c0 * rr0, z), m, al);
				quad(o, p.at(s0 * in, c0 * in, z * 1.25), p.at(s1 * in, c1 * in, z * 1.25), p.at(s1 * r * .8, c1 * r * .8, z * 1.25), p.at(s0 * r * .8, c0 * r * .8, z * 1.25), mix(m, hi, .4F), al);
			}
			quad(o, p.at(s0 * rr0, c0 * rr0, -th / 2), p.at(s1 * rr1, c1 * rr1, -th / 2), p.at(s1 * rr1, c1 * rr1, th / 2), p.at(s0 * rr0, c0 * rr0, th / 2), mix(m, 0, .45F), al);
			quad(o, p.at(s0 * in, c0 * in, -th / 2), p.at(s1 * in, c1 * in, -th / 2), p.at(s1 * in, c1 * in, th / 2), p.at(s0 * in, c0 * in, th / 2), mix(m, 0, .6F), al);
		}
		for (int i = 0; i < spokes; i++) { double a = TAU * i / spokes; int m = metal(col, a, hi); for (int sd = -1; sd <= 1; sd += 2) ray(o, p, a, hole, in * 1.01, r * .17, r * .11, sd * th * .4, m, al, al); }
		for (int sd = -1; sd <= 1; sd += 2) { ring(o, p, hole * .55, hole * 1.6, sd * th * .62, mix(col, hi, .3F), al, 14); ring(o, p, 0, hole * .55, sd * th * .55, mix(col, 0, .6F), al, 8); }
	}

	private static void rock(List<float[]> o, Vec3 c, double s, double rot, int col, float al) {
		Vec3 x = new Vec3(Math.cos(rot), .35 * Math.sin(rot * 1.3), Math.sin(rot)).normalize().scale(s), z = x.cross(new Vec3(.2, 1, .1)).normalize().scale(s * .8), y = z.cross(x).normalize().scale(s * .65);
		Vec3[] v = new Vec3[8]; for (int i = 0; i < 8; i++) v[i] = c.add(x.scale((i & 1) == 0 ? -1 : 1)).add(y.scale((i & 2) == 0 ? -1 : 1)).add(z.scale((i & 4) == 0 ? -1 : 1));
		int[][] f = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}}; float[] k = {.25F, .3F, .5F, 0, .15F, .35F};
		for (int i = 0; i < 6; i++) quad(o, v[f[i][0]], v[f[i][1]], v[f[i][2]], v[f[i][3]], mix(col, 0, k[i]), al);
	}

	/** 깨져 흩어지는 조각들 */
	private static void shards(Vec3 c, float t, float life, float R, int col, int n, int seed, List<float[]> glow, List<float[]> solid) {
		float u = t / life, fade = 1 - smooth((u - .55F) / .45F), go = outCubic(u * 1.15F);
		for (int i = 0; i < n; i++) {
			double a = hash(i * 7 + seed) * TAU, e = (hash(i * 11 + seed) - .3) * 2.1, d = R * (.35 + .95 * hash(i * 13 + seed)) * go, s = R * (.02 + .05 * hash(i * 17 + seed)) * (1 - .5F * u);
			Vec3 p = c.add(Math.cos(a) * Math.cos(e) * d, Math.sin(e) * d - 1.6 * u * u * R * .25, Math.sin(a) * Math.cos(e) * d);
			double r = t * (.1 + .3 * hash(i + seed)) + i; Vec3 x = new Vec3(Math.cos(r), Math.sin(r * 1.3), Math.sin(r)).normalize().scale(s), y = x.cross(new Vec3(Math.sin(i), 1, Math.cos(i * 2))).normalize().scale(s * (1.2 + hash(i * 3)));
			int k = i % 3 == 0 ? IVORY : i % 3 == 1 ? col : mix(col, 0xFFFFFF, .5F);
			quad(solid, p.subtract(x), p.subtract(y.scale(.6)), p.add(x), p.add(y), mix(k, 0, .15F), .85F * fade); quad(glow, p.subtract(x), p.subtract(y.scale(.6)), p.add(x), p.add(y), k, .3F * fade);
			if (u < .5F && i % 2 == 0) strip(glow, c.lerp(p, .72), p, .01F, (float) s * .5F, col, 0, .5F * (1 - u * 2));
		}
	}

	// ================================================================ 좌클릭: 날아가는 시계바늘
	private static void shot(Fx1 s, Vec3 a, Vec3 b, float t, List<float[]> glow, List<float[]> solid) {
		int fly = s.flags & 255; boolean fin = (s.flags & 256) != 0; Vec3 d = b.subtract(a); double L = d.length(); if (L < .01) return; d = d.scale(1 / L);
		if (t < fly + 1) {
			Vec3 at = a.lerp(b, Mth.clamp(t / fly, 0, 1)); Vec3 u = d.cross(at.scale(-1)); u = u.lengthSqr() < 1e-6 ? X : u.normalize(); Pl p = new Pl(at.subtract(d.scale(1.1 * s.size)), u, d, u.cross(d)).spin(0);
			double r = t * .9; Vec3 u2 = p.u.scale(Math.cos(r)).add(p.n.scale(Math.sin(r))); p = new Pl(p.c, u2, d, u2.cross(d));
			hand(glow, solid, p, 1.5 * s.size, 1.7, IVORY, s.color, 1, .55F);
			if (fin) hand(glow, solid, p.spin(.42), 1.1 * s.size, 1.9, IVORY, GOLD, 1, .55F);
			Vec3 tail = at.subtract(d.scale(Math.min(L * t / fly, 4.5 * s.size))); glowLine(glow, at, tail, .3F * s.size, s.color, .75F, true, false);
			for (int k = 0; k < 3; k++) { double q = Math.floor(t * 2) / 2 - k * .8; if (q < 0) continue; Vec3 h = a.lerp(b, Math.min(1, q / fly)); Pl r2 = new Pl(h, u, d.cross(u), d); float al = .5F - k * .15F; ring(glow, r2, .3 * s.size, .36 * s.size, 0, s.color, al, 16); for (int i = 0; i < 12; i++) ray(glow, r2, i * TAU / 12, .36 * s.size, .46 * s.size, .03, .03, 0, PALE, al, al); }
		}
		if (t >= fly) {
			float u = (t - fly) / 12F, al = 1 - smooth(u), r = (fin ? 2.2F : .8F) * outCubic(u * 1.6F); Pl p = Pl.board(b);
			ring(glow, p, r * .9, r, 0, s.color, al, 32); for (int i = 0; i < 12; i++) ray(glow, p, i * TAU / 12, r * (i % 3 == 0 ? .6 : .75), r * .88, r * .05, r * .05, 0, PALE, al, al);
			ray(glow, p, u * 5, 0, r * .7, r * .07, .01, 0, IVORY, al, al); ray(glow, p, u * 1.4 + 2, 0, r * .45, r * .09, .01, 0, IVORY, al, al);
			if (fin) { for (int i = 0; i < 12; i++) roman(glow, p, i, i * TAU / 12, r * 1.14, r * .2, 0, GOLD, al); ring(glow, p, r * 1.27, r * 1.32, 0, GOLD, al, 36); ring(glow, p, 0, r, 0, s.color, .28F * al, 0, 0, TAU, 28); }
		}
	}

	// ================================================================ 우클릭: 황금 시계 (영상 B)
	private static void golden(Fx1 s, Vec3 c, float t, List<float[]> glow, List<float[]> solid) {
		float R = s.size, open = back(t / 7F), end = 1 - smooth((t - s.life + 12) / 12F); Pl g = Pl.flat(c.add(0, .07, 0), (float) s.b.x); double top = 3.3 + Math.sin(t * .12) * .1;
		int k = t < ChronoArts.BEAT0 ? -1 : Math.min(ChronoArts.BEATS - 1, (int) ((t - ChronoArts.BEAT0) / ChronoArts.BEAT)); float w = k < 0 ? 0 : t - ChronoArts.BEAT0 - k * ChronoArts.BEAT;
		// 공중의 뾰족한 황금 시계 구슬
		Vec3 o = c.add(0, top, 0); float hot = k < 0 ? 0 : Math.max(0, 1 - w / 9F), sz = .62F * open * (1 + .22F * hot) * end;
		Pl v = Pl.board(o); gradRing(glow, o, v.u, v.v, 0, sz * 3.2F, GOLD, .5F * end, 0, 28); gradRing(glow, o, v.u, v.v, 0, sz * .75F, 0xFFF6D8, 1, .5F, 20);
		for (int q = 0; q < 3; q++) { Pl r = new Pl(o, X, Y, Z).tilt(q * TAU / 6 + t * .05).spin(t * .07 * (q % 2 == 0 ? 1 : -1)); ring(solid, r, sz * .98, sz * 1.12, 0, q == 0 ? GOLD : DEEP, end, 28); ring(glow, r, sz * .98, sz * 1.14, 0, GOLD, .7F * end, 28);
			for (int i = 0; i < 12; i++) ray(glow, r, i * TAU / 12, sz * 1.12, sz * (i % 3 == 0 ? 2.0 : 1.45) * (1 + .25 * hot), sz * .13, .005, 0, i % 3 == 0 ? 0xFFF0C0 : GOLD, .95F * end, .5F * end); }
		hand(glow, null, v.move(0, 0, sz * .3).spin(t * .3), sz * .95, 1.6, IVORY, IVORY, 1, .9F * end); hand(glow, null, v.move(0, 0, sz * .3).spin(t * .06), sz * .7, 1.8, IVORY, IVORY, 1, .9F * end);
		// 쏟아지는 모래
		for (int i = 0; i < 64; i++) {
			float f = (t * (.045F + .03F * hash(i)) + hash(i * 3)) % 1F; if (t < 5) continue;
			double a = i * 2.4 + f * 3.2 + t * .04, rr = (.1 + .28 * hash(i * 5)) + f * f * (.35 + 1.1 * hash(i * 7)), y = top - sz * .4 - f * (top - .15); Vec3 p = c.add(Math.cos(a) * rr, y, Math.sin(a) * rr);
			strip(glow, p, p.add(0, .16 + .3 * f, 0), .05F, .01F, i % 4 == 0 ? 0xFFF4CC : GOLD, .95F * end, .1F);
		}
		glowLine(glow, c.add(0, top - sz * .5, 0), c, .16F * end, GOLD, .6F * end, false, false);
		// 바닥 시계: 박자마다 금빛 눈금이 터져 나감
		if (k >= 0) shade(solid, g, R * 1.12 * (k > 0 ? 1 : outCubic(w / 6F)), 0x1C0F04, .74F * end);
		for (int q = Math.max(0, k - 1); q <= k; q++) {
			float x = t - ChronoArts.BEAT0 - q * ChronoArts.BEAT, fade = (1 - smooth(x / 21F)) * end; if (fade <= .01F) continue;
			float r = R * outCubic(x / 6.5F); int col = mix(GOLD, ORANGE, smooth(x / 16F)); boolean last = q == ChronoArts.BEATS - 1; if (last) r *= 1.18F;
			for (int i = 0; i < 60; i++) {
				boolean big = i % 5 == 0; double a = i * TAU / 60, r1 = r * (big ? 1 : .80 + .1 * hash(i + q * 60)), r0 = r * (big ? .42 : .60); float sp = .65F + .35F * Mth.sin(t * 1.7F + i * 2.3F);
				ray(solid, g, a, r0, r1, big ? .10 : .05, big ? .24 : .10, -.01, mix(col, 0xFFB020, .3F), .2F * fade, .9F * fade); ray(glow, g, a, r0, r1, big ? .10 : .05, big ? .26 : .11, 0, col, .25F * fade, .6F * fade * sp); ray(glow, g, a, (r0 + r1) / 2, r1, big ? .04 : .02, big ? .09 : .04, .01, 0xFFF6D6, .1F * fade, .8F * fade * sp);
				if (big) { Vec3 e = g.at(Math.sin(a) * r1, Math.cos(a) * r1, 0); float h = (last ? 1.6F : .8F) * (1 - x / 21F); quad(glow, e.add(g.u.scale(-.1)), e.add(g.u.scale(.1)), e.add(g.u.scale(.02)).add(0, h, 0), e.add(g.u.scale(-.02)).add(0, h, 0), col, .7F * fade, .7F * fade, 0, 0); }
				else if (x < 14) { double rr = r1 + .12 + x * .09 * hash(i * 3 + q); Vec3 e = g.at(Math.sin(a + .05) * rr, Math.cos(a + .05) * rr, .05 + x * .05 * hash(i * 9 + q)); strip(glow, e, e.add(0, .1, 0), .09F, .02F, 0xFFE9A8, fade * sp, fade * .3F); }
			}
			ring(solid, g, r * .76, r * .79, -.01, col, .8F * fade, 64); ring(glow, g, r * .55, r, 0, col, 0, .20F * fade, 0, TAU, 48); ring(glow, g, r * .40, r * .42, .01, col, .7F * fade, 40);
			for (int b = 0; b < 3; b++) for (int i = 0; i < 16; i++) { double f0 = i / 16.0, f1 = (i + 1) / 16.0, sw = x * .16 + b * TAU / 3; double a0 = sw + f0 * 2.6, a1 = sw + f1 * 2.6, q0 = r * (.12 + .86 * f0), q1 = r * (.12 + .86 * f1);   // 소용돌이
				line(glow, g, Math.sin(a0) * q0, Math.cos(a0) * q0, Math.sin(a1) * q1, Math.cos(a1) * q1, .35 * f0, .35 * f1, .015, 0xFFDC90, .42F * fade * (float) (1 - f0 * .5), .42F * fade * (float) (1 - f1 * .5)); }
			if (x < 7) ring(glow, g, r * 1.02, r * 1.02 + .9 * (1 - x / 7), .02, 0xFFF0C8, .8F * (1 - x / 7), 0, 0, TAU, 56);
		}
		// 박자마다 한 칸씩 튀는 하얀 바늘 두 개
		if (k >= 0) {
			float j = back(w / 5F); double m = (k - 1 + j) * TAU / 5 + .3, h = (k - 1 + j) * TAU / 12 + 3.6; float sc = Math.min(1, t / 9F) * end; Pl p = g.move(0, 0, .10);
			hand(glow, solid, p.spin(m), R * .93 * sc, .9, 0xFFFFFF, 0xFFE9B8, end, .30F + .5F * hot); hand(glow, solid, p.move(0, 0, .06).spin(h), R * .62 * sc, 1.25, 0xFFFFFF, 0xFFE9B8, end, .30F + .5F * hot);
			ring(solid, p.move(0, 0, .14), 0, R * .05 * sc, 0, GOLD, end, 14);
		}
	}

	// ================================================================ 시계판 하나 (세움·눕힘)
	private static void face(Fx1 s, Vec3 c, float t, List<float[]> glow, List<float[]> solid) {
		boolean flat = (s.flags & ChronoArts.FLAT) != 0, still = (s.flags & ChronoArts.STILL) != 0, back = (s.flags & ChronoArts.BACK) != 0; float in = still ? 1 : back(t / 7F), al = still ? Math.min(1, Math.min(t / 6F, (s.life - t) / 6F)) : Math.min(1, t / 3F) * (1 - smooth((t - s.life * .55F) / (s.life * .45F))), R = s.size * in;
		Pl p = flat ? Pl.flat(c.add(0, .06, 0), 0) : Pl.board(c); double sp = still ? 0 : t * (back ? -.55 : .4);
		if (flat || still) shade(solid, p, R, 0x062024, .62F * al);
		dial(glow, p, R, sp * .08, s.color, al, still ? .35F : .8F);
		hand(glow, still ? solid : null, p.move(0, 0, .03).spin(still ? .7 : sp), R * .8, 1.3, IVORY, still ? 0xB8A888 : IVORY, al, still ? .1F : .8F * al); hand(glow, still ? solid : null, p.move(0, 0, .06).spin(still ? -1 : sp / 12 + 1), R * .55, 1.6, IVORY, still ? 0xB8A888 : IVORY, al, still ? .1F : .8F * al);
		if (still) { for (int i = 0; i < 5; i++) { double a0 = .5 + i * .16 * (i % 2 == 0 ? 1 : -1.3), a1 = .5 + (i + 1) * .16 * (i % 2 == 1 ? 1 : -1.3); line(glow, p, Math.sin(a0) * R * (1 - i * .19), Math.cos(a0) * R * (1 - i * .19), Math.sin(a1) * R * (1 - (i + 1) * .19), Math.cos(a1) * R * (1 - (i + 1) * .19), .04, .03, .08, 0xE8FFF6, .8F * al, .8F * al); } }
		if (back) for (int i = 0; i < 26; i++) { float f = (t / 14F + hash(i)) % 1F; double a = i * 1.7 - f * 2.6, r = R * (2.1 - 1.8 * f); line(glow, p, Math.sin(a) * r, Math.cos(a) * r, Math.sin(a + .22) * (r + .28), Math.cos(a + .22) * (r + .28), .07, .005, .02, i % 3 == 0 ? GOLD : s.color, al * f, 0); }
	}
	/** 밝은 곳에서도 빛이 보이게 까는 어두운 바탕 */
	private static void shade(List<float[]> solid, Pl p, double r, int col, float al) { ring(solid, p, 0, r * .8, -.03, col, al, al, 0, TAU, 40); ring(solid, p, r * .8, r * 1.06, -.03, col, al, 0, 0, TAU, 40); }
	/** 눈금·숫자·고리로 된 빛 시계판 */
	private static void dial(List<float[]> glow, Pl p, double R, double rot, int col, float al, float bright) {
		int pale = mix(col, 0xFFFFFF, .6F); float b = al * bright;
		ring(glow, p, R * .965, R, 0, pale, b, 56); ring(glow, p, R * .90, R * .915, 0, col, b, 56); ring(glow, p, R * .60, R * .615, 0, col, b, 44); ring(glow, p, R * .28, R * .30, 0, col, b, 28); ring(glow, p, R * .30, R, 0, col, .02F * b, .26F * b, 0, TAU, 44);
		for (int i = 0; i < 60; i++) ray(glow, p, i * TAU / 60, R * (i % 5 == 0 ? .84 : .88), R * .96, R * (i % 5 == 0 ? .022 : .009), R * (i % 5 == 0 ? .022 : .009), .005, pale, b, b);
		for (int i = 0; i < 12; i++) { roman(glow, p, i, i * TAU / 12, R * .735, R * .15, .01, pale, b); ray(glow, p, rot + i * TAU / 12, R * .32, R * .58, R * .012, R * .03, 0, col, .5F * b, .1F * b); }
	}

	// ================================================================ C: 시간 정지 막
	private static void dome(Fx1 s, Vec3 c, float t, List<float[]> glow, List<float[]> solid) {
		int dur = s.flags; float R = s.size * outCubic(t / 6F), al = t < dur ? 1 : 1 - (t - dur) / 10F; if (t > dur) return;
		float tense = smooth((t - dur + 16) / 16F), fl = tense * (.5F + .5F * Mth.sin(t * 2.4F)); int col = mix(s.color, 0xFFFFFF, .5F * fl);
		Pl g = Pl.flat(c.add(0, .07, 0), (float) s.b.x); shade(solid, g, R, 0x041A20, .66F); dial(glow, g, R, 0, col, al, .75F);
		hand(glow, solid, g.move(0, 0, .08).spin(.52), R * .82, 1, IVORY, 0xCDB98A, 1, .15F + .4F * fl); hand(glow, solid, g.move(0, 0, .14).spin(-1.05), R * .55, 1.3, IVORY, 0xCDB98A, 1, .15F + .4F * fl);
		int la = 9, lo = 24; Vec3[][] v = new Vec3[la + 1][lo + 1];
		for (int i = 0; i <= la; i++) for (int j = 0; j <= lo; j++) { double e = Math.PI / 2 * i / la, a = TAU * j / lo; v[i][j] = c.add(Math.cos(a) * Math.cos(e) * R, Math.sin(e) * R, Math.sin(a) * Math.cos(e) * R); }
		for (int i = 0; i < la; i++) for (int j = 0; j < lo; j++) {   // 가장자리로 갈수록 밝은 막
			Vec3 m = v[i][j].add(v[i + 1][j + 1]).scale(.5), n = m.subtract(c).normalize(); float edge = 1 - (float) Math.abs(n.dot(m.normalize())); float f = .05F + .42F * edge * edge * edge + .2F * fl; if (hash(i * 31 + j) > .86F) f += .08F;
			quad(glow, v[i][j], v[i][j + 1], v[i + 1][j + 1], v[i + 1][j], col, f);
		}
		for (int i = 0; i < la; i += 3) for (int j = 0; j < lo; j++) strip(glow, v[i][j], v[i][j + 1], .05F, .05F, PALE, .55F, .55F);
		for (int j = 0; j < lo; j += 2) for (int i = 0; i < la; i++) strip(glow, v[i][j], v[i + 1][j], .035F, .035F, col, .32F, .32F);
		for (int i = 0; i < 12; i++) { double a = i * TAU / 12; Vec3 at = c.add(g.u.scale(Math.sin(a) * R * .98)).add(g.v.scale(Math.cos(a) * R * .98)).add(0, 1.5, 0), f = at.subtract(c).multiply(1, 0, 1).normalize(); if (f.dot(at) < 0) f = f.scale(-1); roman(glow, new Pl(at, new Vec3(-f.z, 0, f.x), Y, f), i, 0, 0, 1.0, .03, PALE, .8F); }
		for (int i = 0; i < 70; i++) { double a = hash(i) * TAU, r = R * Math.sqrt(hash(i * 3)) * .92, h = Math.sqrt(Math.max(0, R * R - r * r)) * hash(i * 5); Vec3 p = c.add(Math.cos(a) * r, h + .2, Math.sin(a) * r); float z = .05F + .06F * hash(i * 7); strip(glow, p.subtract(0, z, 0), p.add(0, z, 0), z, z, i % 4 == 0 ? GOLD : PALE, .8F, .8F); }
		if (t < 9) { float u = t / 9F; ring(glow, g, R, R + 2.5 * u, .02, PALE, .9F * (1 - u), 0, 0, TAU, 56); }
	}

	// ================================================================ X: 몸을 도는 빠른 시계
	private static Vec3 pos(int id, float now) { Minecraft mc = Minecraft.getInstance(); Entity e = mc.level.getEntity(id); return e == null || e == mc.player && mc.options.getCameraType().isFirstPerson() && false ? null : e.getPosition(now - (float) Math.floor(now)); }
	private static void haste(Fx1 s, Vec3 cam, float t, List<float[]> glow, List<float[]> solid) {
		Vec3 at = pos(s.flags, s.born + t); if (at == null) return; Vec3 c = at.subtract(cam); float al = Math.min(1, t / 6F) * Math.min(1, (s.life - t) / 14F), R = 1.15F * s.size; boolean mine = Minecraft.getInstance().player != null && Minecraft.getInstance().player.getId() == s.flags && Minecraft.getInstance().options.getCameraType().isFirstPerson();
		Pl g = Pl.flat(c.add(0, .06, 0), 0); shade(solid, g, R, 0x062024, .6F * al); ring(glow, g, R * .95, R, 0, s.color, al, 32); for (int i = 0; i < 12; i++) ray(glow, g, i * TAU / 12, R * .78, R * .93, .05, .05, 0, PALE, al, al);
		for (int k = 0; k < 4; k++) { ray(glow, g, t * .9 - k * .16, .1, R * .9, .05, .1, .01, IVORY, al * (.9F - k * .22F), al * (.9F - k * .22F)); } ray(glow, g, t * .075, .1, R * .6, .07, .12, .02, IVORY, al, al);
		if (mine) return;
		for (int q = 0; q < 2; q++) { Pl p = Pl.flat(c.add(0, .75 + q * .55, 0), 0).tilt(.32 * (q == 0 ? 1 : -1)); double r = R * (.82 - q * .12), rot = t * (q == 0 ? .38 : -.5); for (int i = 0; i < 3; i++) { ring(glow, p, r, r + .05, 0, s.color, 0, al, rot + i * TAU / 3, rot + i * TAU / 3 + 1.5, 14); } for (int i = 0; i < 12; i++) ray(glow, p, rot + i * TAU / 12, r - .09, r, .03, .03, 0, PALE, .8F * al, .8F * al); }
		for (int i = 0; i < 9; i++) { float f = (t * .07F + hash(i)) % 1F; double a = i * 2.1 + t * .1; Vec3 p = c.add(Math.cos(a) * R * .8, f * 2.1, Math.sin(a) * R * .8); strip(glow, p, p.add(0, .3, 0), .05F, .005F, i % 3 == 0 ? GOLD : s.color, al * (1 - f), 0); }
	}

	// ================================================================ V: 과거의 나
	private static void ghosts(Fx1 s, Vec3 cam, float t, List<float[]> glow, List<float[]> solid) {
		ArrayDeque<double[]> q = TRAIL.get(s.flags); if (q == null || q.isEmpty()) return; List<double[]> h = new ArrayList<>(q); float al = Math.min(1, t / 8F) * Math.min(1, (s.life - t) / 14F);
		Vec3 me = pos(s.flags, s.born + t); if (me == null) return; float pt = t - (float) Math.floor(t);
		for (int k = 1; k <= (int) s.b.x; k++) {
			double want = h.size() - 1 - k * s.b.y - 1 + pt; int i = (int) Math.floor(Mth.clamp(want, 0, h.size() - 1)); double f = Mth.clamp(want - i, 0, 1); double[] a = h.get(i), b = h.get(Math.min(h.size() - 1, i + 1));
			Vec3 p = new Vec3(Mth.lerp(f, a[0], b[0]), Mth.lerp(f, a[1], b[1]), Mth.lerp(f, a[2], b[2])); float yaw = Mth.rotLerp((float) f, (float) a[3], (float) b[3]);
			double near = p.distanceTo(me); if (near < 1.3) { double w = Math.toRadians(yaw), sd = k % 2 == 1 ? 1 : -1; p = p.add(new Vec3(-Math.cos(w) * sd, 0, -Math.sin(w) * sd).scale((1.3 - near) * (k == 3 ? .1 : 1))).add(new Vec3(Math.sin(w), 0, -Math.cos(w)).scale((1.3 - near) * (k == 3 ? 1.1 : .55))); }   // 서 있을 때는 양옆 뒤에 섬
			Vec3 c = p.subtract(cam); float x = al * (.62F - k * .1F); CombatFx.ghost(c, yaw, 0x4FC8B8, x * .7F, solid); CombatFx.ghost(c, yaw, s.color, x * .55F, glow);
			Pl w = Pl.wall(c.add(0, 1.62, 0), yaw).move(0, 0, .32); ring(glow, w, .36, .40, 0, GOLD, x, 24); for (int j = 0; j < 12; j++) ray(glow, w, j * TAU / 12, .29, .36, .025, .025, 0, GOLD, x, x); ray(glow, w, -t * .2, 0, .28, .03, .01, 0, IVORY, x, x); ray(glow, w, -t * .02, 0, .2, .04, .01, 0, IVORY, x, x);
			ring(glow, Pl.flat(c.add(0, .05, 0), 0), .4, .55, 0, s.color, .8F * x, 0, 0, TAU, 20);
		}
	}

	// ================================================================ V: 모래시계 붕괴
	private static double bulb(double y) { double k = Math.abs(y); return .10 + .95 * Math.pow(Math.sin(Math.min(1, k * 1.05) * Math.PI * .5), 1.25) * (k > .86 ? 1 - (k - .86) * 1.2 : 1); }
	private static void glass(Fx1 s, Vec3 c, float t, List<float[]> glow, List<float[]> solid) {
		float R = s.size, pour = s.flags; Pl g = Pl.flat(c.add(0, .06, 0), (float) s.b.x);
		if (t >= pour) { shards(c.add(0, 3.6, 0), t - pour, s.life - pour, R * 1.1F, GOLD, 110, 3, glow, solid); float u = (t - pour) / 16F; if (u < 1) { double r = R * 1.15 * outCubic(u); for (int i = 0; i < 48; i++) { double a0 = i * TAU / 48, a1 = (i + 1) * TAU / 48; double h = 2.4 * (1 - u) * (.7 + .5 * hash(i)); quad(solid, g.at(Math.sin(a0) * r, Math.cos(a0) * r), g.at(Math.sin(a1) * r, Math.cos(a1) * r), g.at(Math.sin(a1) * (r - .8), Math.cos(a1) * (r - .8), h), g.at(Math.sin(a0) * (r - .8), Math.cos(a0) * (r - .8), h), mix(0xE8B860, 0xFFF0C0, hash(i * 3)), .75F * (1 - u), .75F * (1 - u), .1F, .1F); } } return; }
		float in = back(t / 9F), f = Mth.clamp((t - 8) / (pour - 10), 0, 1), crack = smooth((t - pour + 14) / 14F); double H = 3.3 * in, W = 1.75 * in, sh = crack * .07 * Math.sin(t * 5.3); Vec3 m = c.add(sh, H + .35, sh * .6);
		shade(solid, g, R * outCubic(t / 9F), 0x241404, .66F); dial(glow, g, R * outCubic(t / 9F), t * .02, GOLD, 1, .5F + .3F * crack); for (int k = 0; k < 2; k++) hand(glow, null, g.move(0, 0, .04).spin(k == 0 ? t * t * .006 : t * .03), R * (k == 0 ? .85 : .55), 1.1, IVORY, IVORY, 1, .6F);
		// 유리
		int seg = 20, st = 16; for (int i = -st; i < st; i++) for (int j = 0; j < seg; j++) {
			double y0 = i / (double) st, y1 = (i + 1) / (double) st, r0 = bulb(y0) * W, r1 = bulb(y1) * W, a0 = TAU * j / seg, a1 = TAU * (j + 1) / seg; Vec3 p0 = m.add(Math.cos(a0) * r0, y0 * H, Math.sin(a0) * r0), p1 = m.add(Math.cos(a1) * r0, y0 * H, Math.sin(a1) * r0), p2 = m.add(Math.cos(a1) * r1, y1 * H, Math.sin(a1) * r1), p3 = m.add(Math.cos(a0) * r1, y1 * H, Math.sin(a0) * r1);
			Vec3 q = p0.add(p2).scale(.5), n = new Vec3(Math.cos(a0), 0, Math.sin(a0)); float e = 1 - (float) Math.abs(n.dot(q.normalize())); quad(glow, p0, p1, p2, p3, 0xBFE8E0, .05F + .30F * e * e * e + .15F * crack);
		}
		// 모래: 위는 줄고 아래는 쌓임
		double topY = Mth.lerp(f, .78, .06), lowY = Mth.lerp(f, -.97, -.34); int s0 = 0xE9B95A, s1 = 0xC98A34;
		for (int side = 0; side < 2; side++) for (int k = 0; k < 7; k++) { double b0 = side == 0 ? .03 : -.97, b1 = side == 0 ? topY : lowY; if (b1 - b0 < .02) continue; double y0 = Mth.lerp(k / 7.0, b0, b1), y1 = Mth.lerp((k + 1) / 7.0, b0, b1), w0 = bulb(y0) * W * .93, w1 = bulb(y1) * W * .93;
			for (int j = 0; j < 14; j++) { double a0 = TAU * j / 14, a1 = TAU * (j + 1) / 14; int col = mix(s1, s0, .4F + .6F * hash(j * 5 + k)); quad(solid, m.add(Math.cos(a0) * w0, y0 * H, Math.sin(a0) * w0), m.add(Math.cos(a1) * w0, y0 * H, Math.sin(a1) * w0), m.add(Math.cos(a1) * w1, y1 * H, Math.sin(a1) * w1), m.add(Math.cos(a0) * w1, y1 * H, Math.sin(a0) * w1), col, 1); if (k == 6) quad(solid, m.add(Math.cos(a0) * w1, y1 * H, Math.sin(a0) * w1), m.add(Math.cos(a1) * w1, y1 * H, Math.sin(a1) * w1), m.add(0, y1 * H + (side == 0 ? -.4 : .5), 0), m.add(0, y1 * H + (side == 0 ? -.4 : .5), 0), mix(s0, 0xFFF0C0, .3F), 1); } }
		if (f > 0 && f < 1) glowLine(glow, m, m.add(0, lowY * H, 0), .16F, 0xFFE090, .9F, false, false);
		// 위아래 금테와 기둥
		for (int k = -1; k <= 1; k += 2) { Pl p = Pl.flat(m.add(0, k * H * 1.02, 0), t * k * 1.5F); gear(solid, p, W * 1.12, 14, W * .3, .32, 6, 0xC98E36, 0xFFE9A8, 1); ring(solid, p.move(0, 0, -k * .1), 0, W * .9, 0, 0x7A5220, 1, 24); }
		for (int j = 0; j < 4; j++) { double a = TAU * j / 4 + .4, r = W * 1.02; Vec3 p = m.add(Math.cos(a) * r, 0, Math.sin(a) * r); strip(solid, p.add(0, -H, 0), p.add(0, H, 0), .17F, .17F, 0xB07A2C, 1, 1); strip(solid, p.add(0, -H, 0), p.add(0, H, 0), .06F, .06F, 0xFFE2A0, 1, 1); }
		if (crack > 0) for (int i = 0; i < 9; i++) { Vec3 p = m.add(Math.cos(i * 2.1) * W * .9, (hash(i) - .5) * 1.6 * H, Math.sin(i * 2.1) * W * .9); for (int k = 0; k < 3; k++) { Vec3 n = p.add((hash(i * 7 + k) - .5) * 1.1, (hash(i * 9 + k) - .4) * 1.2, (hash(i * 11 + k) - .5) * 1.1); strip(glow, p, n, .07F, .03F, 0xFFF6DC, crack, crack); p = n; } }
		for (int i = 0; i < 60; i++) { float q = (t * .025F + hash(i)) % 1F; double r = R * (1 - q) * (.4 + .6 * hash(i * 3)), a = i * 2.4 + q * 3.5; Vec3 p = c.add(Math.cos(a) * r, .15 + 1.4 * q * hash(i * 5), Math.sin(a) * r); strip(glow, p, p.add(Math.sin(a) * .3, .03, -Math.cos(a) * .3), .07F, .01F, GOLD, .8F * q, 0); }
	}

	// ================================================================ 궁극기: 크로노스의 종언 (영상 A)
	/** 톱니 부품: x, y, z(앞뒤), 반지름, 톱니 수, 살 수, 도는 속도, 색, 빛깔 */
	private static final double[][] PART = {{-3.9, 2.0, .3, 1.55, 14, 5, -.05, 0xB0643A, 0xFFC8A0}, {0, .1, -.25, 3.7, 28, 6, .02, 0xC8923A, 0xFFF0B8}, {3.7, 1.7, .35, 2.0, 18, 5, -.04, 0x9AA6B4, 0xFFFFFF},
			{0, 0, .75, 0, 0, 0, 0, 0, 0}, {-2.7, -2.7, .55, 1.35, 0, 0, .05, 0x3A78D8, 0xC0E4FF}, {2.8, -2.8, .5, 1.55, 14, 5, .05, 0xC8923A, 0xFFF0B8}, {0, 0, 1.05, 0, 0, 0, 0, 0, 0}};
	private static void doom(Fx1 s, Vec3 c, float t, List<float[]> glow, List<float[]> solid) {
		float R = s.size, yaw = (float) s.b.x, br = ChronoArts.BREAK; Pl g = Pl.flat(c.add(0, .08, 0), yaw);
		// ① 거대한 상아빛 바늘이 땅을 훑음
		if (t < 30) {
			float u = Mth.clamp((t - 2) / 21F, 0, 1), e = u * u * (3 - 2 * u), al = 1 - smooth((t - 22) / 8F); double a = -2.7 + e * TAU * 1.06; Pl p = g.move(0, 0, .55).spin(a);
			hand(glow, solid, p, R * 1.02 * outCubic(t / 5F), .95, 0xFFF6E2, 0xD8A84C, al, .22F * al); ring(solid, p.move(0, 0, .3), 0, .75, 0, 0xD8A84C, al, 18); ring(solid, p.move(0, 0, .34), .2, .5, 0, 0xFFF6E2, al, 18);
			if (u > 0) { double tr = Math.min(1.9, a + 2.7); for (int k = 0; k < 14; k++) { double x0 = a - tr * k / 14, x1 = a - tr * (k + 1) / 14; float q0 = al * .6F * (1 - k / 14F), q1 = al * .6F * (1 - (k + 1) / 14F); double s0 = Math.sin(x0), c0 = Math.cos(x0), s1 = Math.sin(x1), c1 = Math.cos(x1); quad(glow, g.at(s0 * 1.2, c0 * 1.2, .4), g.at(s1 * 1.2, c1 * 1.2, .4), g.at(s1 * R, c1 * R, .4), g.at(s0 * R, c0 * R, .4), GREEN, q0 * .2F, q1 * .2F, q1, q0); } }
			for (int i = 0; i < 40; i++) { double q = a - hash(i) * 1.4, r = R * (.3 + .7 * hash(i * 3)); Vec3 v = g.at(Math.sin(q) * r, Math.cos(q) * r, .3 + hash(i * 5) * 1.6 * u); strip(glow, v, v.add(0, .25, 0), .1F, .01F, i % 3 == 0 ? GOLD : PALE, al * (1 - hash(i)), 0); }
		}
		float show = t < 14 ? 0 : outCubic((t - 14) / 14F), hold = t < br ? 1 : 0;
		// ② 바닥 시계
		if (show > 0 && t < br + 26) {
			float al = t < br ? Math.min(1, (t - 14) / 8F) : (1 - smooth((t - br) / 26F)) * (t < br + 5 ? 1.6F : 1), r = R * show * (t < br ? 1 : 1 + .25F * outCubic((t - br) / 26F));
			shade(solid, g, r * 1.02, 0x03110F, .86F * Math.min(1, al)); dial(glow, g, r, t * .02, GREEN, al, .95F); ring(glow, g, 0, r, 0, 0x18C890, .05F * al, .20F * al, 0, TAU, 56); ring(glow, g, r * 1.0, r * 1.09, 0, GREEN, .5F * al, 0, 0, TAU, 72);
			for (int i = 0; i < 48; i++) { Pl q = g.spin(i * TAU / 48 - t * .012).move(0, r * .52, .02); double h = r * .045; for (int k = 0; k < 3; k++) line(glow, q, (hash(i * 5 + k) - .5) * h * 1.4, (hash(i * 7 + k) - .5) * 2 * h, (hash(i * 11 + k) - .5) * h * 1.4, (hash(i * 13 + k) - .5) * 2 * h, .06, .06, 0, PALE, .85F * al, .85F * al); }
			ring(glow, g, r * .455, r * .465, .01, GREEN, .8F * al, 48); for (int i = 0; i < 2; i++) for (int k = 0; k < 4; k++) { double a0 = k * TAU / 4 + i * TAU / 8 + t * .015, a1 = a0 + TAU / 4; line(glow, g, Math.sin(a0) * r * .455, Math.cos(a0) * r * .455, Math.sin(a1) * r * .455, Math.cos(a1) * r * .455, .1, .1, .02, GREEN, .7F * al, .7F * al); }
			for (int i = 0; i < 90 && t < br; i++) { float f = (t * .02F + hash(i)) % 1F; double a = hash(i * 3) * TAU, q = r * Math.sqrt(hash(i * 7)); Vec3 v = c.add(Math.cos(a) * q, f * 5.5, Math.sin(a) * q); strip(glow, v, v.add(0, .22, 0), .07F, .01F, i % 5 == 0 ? 0xFFE9A8 : PALE, al * (1 - f), 0); }
		}
		// 떠오르는 돌
		if (t > 18 && t < br + 30) for (int i = 0; i < 34; i++) { float u = smooth((t - 18 - i * .4F) / 45F), out = t > br ? outCubic((t - br) / 26F) : 0; double a = hash(i * 3 + 1) * TAU + t * .004, r = R * (.35 + .75 * hash(i * 5 + 1)) * (1 + out * .8), h = (1 + 6 * hash(i * 7 + 1)) * u + Math.sin(t * .05 + i) * .25 + out * 3; float z = (float) (.12 + .33 * hash(i * 11 + 1)) * Math.min(1, u * 5) * (t > br ? 1 - (t - br) / 30F : 1); if (z > .01) rock(solid, c.add(Math.cos(a) * r, h, Math.sin(a) * r), z, t * .03 + i, i % 5 == 0 ? 0xB8A070 : 0x35504E, 1); }
		// ③ 녹색 빛 띠와 숫자 고리
		if (t > 30 && t < br) for (int k = 0; k < 3; k++) {
			float in = smooth((t - 30 - k * 7) / 22F); if (in <= 0) continue; double r = R * (1.02 - k * .10), y = 2.0 + k * 3.9, dir = k % 2 == 0 ? 1 : -1, rot = t * .014 * dir, amp = .75 + k * .45; int n = 80, wave = 5 - k; double span = TAU * in;
			// 물결치는 빛 띠: 두 가닥 사이를 가는 실이 엮음
			for (int w = 0; w < 7; w++) { double ph = w * .24 + t * .07 * dir, a2 = amp * (1 - w * .10), wd = w == 0 || w == 6 ? .15 : .05; Vec3 pv = null; for (int i = 0; i <= n; i++) { double a = rot + span * i / n * dir; Vec3 v = c.add(Math.cos(a) * (r - w * .05), y + a2 * Math.sin(a * wave + ph) + .25 * Math.sin(a * 2 - ph), Math.sin(a) * (r - w * .05)); if (pv != null) { strip(glow, pv, v, (float) wd, (float) wd, w == 6 ? 0x9CFFDC : GREEN, w == 0 || w == 6 ? .95F : .6F, w == 0 || w == 6 ? .95F : .6F); if (w == 0 || w == 6) strip(glow, pv, v, .6F, .6F, GREEN, .13F, .13F); } pv = v; } }
			for (int i = 0; i < n; i++) { double a0 = rot + span * i / n * dir, a1 = rot + span * (i + 1) / n * dir, p0 = t * .07 * dir, p6 = 6 * .24 + p0, z0 = .25 * Math.sin(a0 * 2 - p0), z1 = .25 * Math.sin(a1 * 2 - p0); quad(glow, c.add(Math.cos(a0) * r, y + amp * Math.sin(a0 * wave + p0) + z0, Math.sin(a0) * r), c.add(Math.cos(a1) * r, y + amp * Math.sin(a1 * wave + p0) + z1, Math.sin(a1) * r), c.add(Math.cos(a1) * r, y + amp * .4 * Math.sin(a1 * wave + p6) + z1, Math.sin(a1) * r), c.add(Math.cos(a0) * r, y + amp * .4 * Math.sin(a0 * wave + p6) + z0, Math.sin(a0) * r), 0x20E898, .20F); }
			// 띠 사이에 떠 있는 녹색 시계들
			for (int i = 0; i < 3; i++) { float q = smooth((t - 36 - k * 6 - i * 4) / 12F); if (q <= 0) continue; double a = rot * .7 + i * TAU / 3 + k * .9; Vec3 f = new Vec3(Math.cos(a), 0, Math.sin(a)), at = c.add(f.scale(r * 1.02)).add(0, y + .9 + .3 * Math.sin(t * .05 + i), 0); if (f.dot(at) < 0) f = f.scale(-1); double z = (1.5 + .5 * ((i + k) % 2)) * q; Pl p = new Pl(at, new Vec3(-f.z, 0, f.x), Y, f.scale(-1));
				ring(glow, p, z * .95, z, 0, PALE, .9F, 32); ring(glow, p, z * .58, z * .62, 0, GREEN, .8F, 28); for (int m = 0; m < 12; m++) roman(glow, p, m, m * TAU / 12, z * .78, z * .22, 0, PALE, .85F); ray(glow, p, t * .12 * dir, 0, z * .52, z * .07, .01, 0, PALE, .9F, .9F); ray(glow, p, t * .01 * dir + i, 0, z * .36, z * .09, .01, 0, PALE, .9F, .9F); }
		}
		// ④ 톱니 시계가 하나씩 조립됨
		if (t > ChronoArts.GEAR[0] - 10 && t < br + 34) clock(t, Pl.wall(c.add(0, 8.4, 0), yaw), glow, solid);
		// ⑤ 부서진 뒤: 균열 기둥
		if (t >= br) rift(t - br, c, R, g, glow, solid);
	}
	private static void clock(float t, Pl w, List<float[]> glow, List<float[]> solid) {
		float br = ChronoArts.BREAK, x = t - br, wind = smooth((t - 106) / 30F), fade = x < 0 ? 1 : 1 - smooth((x - 14) / 20F); double run = t + wind * wind * 90;
		if (t > 58 && x < 0) { Pl b = w.move(0, 0, -1.2); ring(glow, b, 0, 8.5, 0, 0x18C890, .22F * Math.min(1, (t - 58) / 30F), 0, 0, TAU, 40); }
		for (int i = 0; i < PART.length; i++) {
			float in = (t - ChronoArts.GEAR[i] + 10) / 10F; if (in <= 0) continue; double[] q = PART[i]; float k = Mth.clamp(in, 0, 1), far = (1 - k) * (1 - k), hit = Math.max(0, 1 - Math.max(0, t - ChronoArts.GEAR[i]) / 8F) * (in >= 1 ? 1 : 0);
			double ox = q[0], oy = q[1] + far * 15, oz = q[2] + far * 3;
			Pl p = w.move(ox, oy, oz);
			if (x >= 0) { double a = i * 1.9 + .6, d = 13 * outCubic(x / 30F); p = w.move(ox * 1.4 + Math.sin(a) * d, oy + Math.cos(a) * d * .8 - x * x * .006, oz + (i % 2 == 0 ? 1 : -1) * d * .5).tilt(x * (.05 + .02 * i)).spin(x * .08); }
			if (i == 3) {   // 별이 박힌 남색 반달판
				for (int sd = -1; sd <= 1; sd += 2) { ring(solid, p, 3.95, 5.0, sd * .1, 0x16285E, fade, fade, -2.1, 2.1, 30); ring(solid, p, 3.88, 4.0, sd * .14, 0xD8E4F4, fade, fade, -2.1, 2.1, 30); ring(solid, p, 4.95, 5.07, sd * .14, 0xD8E4F4, fade, fade, -2.1, 2.1, 30); }
				for (int j = 0; j < 22; j++) { double a = -2 + 4.0 * (j + .5) / 22, r = 4.18 + .6 * hash(j * 3); float z = .05F + .08F * hash(j * 5), tw = .6F + .4F * Mth.sin(t * .4F + j); Pl m = p.move(Math.sin(a) * r, Math.cos(a) * r, .2); for (int d = 0; d < 2; d++) ray(glow, m, d * Math.PI / 2, -z * 2, z * 2, z * .5, z * .5, 0, 0xFFF6D0, tw * fade, tw * fade); }
			} else if (i == 4) {   // 푸른 태엽
				for (int j = 0; j < 54; j++) { double a0 = j * .42 + run * .05, a1 = a0 + .42, r0 = .15 + j * .024 * (1 + .1 * Math.sin(t * .2)), r1 = r0 + .024; for (int sd = -1; sd <= 1; sd += 2) line(solid, p, Math.sin(a0) * r0, Math.cos(a0) * r0, Math.sin(a1) * r1, Math.cos(a1) * r1, .10, .10, sd * .08, metal(0x3A78D8, a0, 0xD0ECFF), fade, fade); }
				ring(solid, p, 1.45, 1.66, .02, 0xC8923A, fade, 26); ring(solid, p, 1.45, 1.66, -.02, 0xC8923A, fade, 26);
			} else if (i == 6) {   // 깨진 로마 숫자 시계판 (두 쪽이 양옆에서 맞물림)
				for (int h = -1; h <= 1; h += 2) { Pl r = w.move(h * far * 13 + (x >= 0 ? h * outCubic(x / 30F) * 11 : 0), x >= 0 ? -x * x * .008 : 0, q[2] + (x >= 0 ? x * .1 : 0)); if (x >= 0) r = r.spin(h * x * .05).tilt(h * x * .03); double f0 = h > 0 ? .06 : Math.PI + .06, f1 = f0 + Math.PI - .12;
					for (int sd = -1; sd <= 1; sd += 2) { ring(solid, r, 5.35, 7.15, sd * .13, 0xF2E3BE, fade, fade, f0, f1, 30); ring(solid, r, 5.2, 5.4, sd * .2, 0xC8923A, fade, fade, f0, f1, 30); ring(solid, r, 7.1, 7.5, sd * .2, 0xC8923A, fade, fade, f0, f1, 30); ring(solid, r, 7.44, 7.56, sd * .24, 0xFFEFB8, fade, fade, f0, f1, 30); }
					ring(glow, r, 7.4, 8.1, 0, GREEN, .5F * fade, 0, f0, f1, 30);
					for (int n = 0; n < 12; n++) { double a = n * TAU / 12; boolean right = n > 0 && n < 6; if (n == 0 || n == 6 ? h < 0 : right != h > 0) continue; for (int sd = -1; sd <= 1; sd += 2) roman(solid, r, n, a, 6.28, 1.15, sd * .22, 0x0E6A50, fade); roman(glow, r, n, a, 6.28, 1.15, .26, GREEN, .8F * fade); }
					for (int n = 0; n < 60; n++) { double a = n * TAU / 60; if (Math.sin(a) * h <= 0) continue; ray(solid, r, a, 7.12, 7.4, n % 5 == 0 ? .13 : .05, n % 5 == 0 ? .13 : .05, .24, 0x3A2A14, fade, fade); }
					if (h > 0) { for (int n = -2; n <= 2; n++) { double a = n * .15; for (int sd = -1; sd <= 1; sd += 2) ray(solid, r, a, 7.4, 8.5 + (n == 0 ? .8 : Math.abs(n) == 1 ? .2 : .55), .5, .06, sd * .15, metal(0xC8923A, a * 3, 0xFFF0B8), fade, fade); } }   // 왕관
				}
				p = w.move(0, 0, 1.3); if (x < 0 && k >= 1) {   // 바늘이 열두 시로
					double m = -TAU * 3.2 * (1 - wind) * (1 - wind), hh = -2.4 * (1 - wind); hand(glow, solid, p.spin(hh), 4.1, 1.35, 0xFFF6E2, 0xC8923A, 1, .15F + .5F * wind); hand(glow, solid, p.move(0, 0, .2).spin(m), 6.0, 1, 0xFFF6E2, 0xC8923A, 1, .15F + .5F * wind); ring(solid, p.move(0, 0, .3), 0, .42, 0, 0xC8923A, 1, 16);
				} else if (x >= 0) for (int j = 0; j < 2; j++) { double d = 10 * outCubic(x / 30F); hand(glow, solid, w.move((j == 0 ? -.5 : .6) * d, d * (j == 0 ? .6 : .2), 1.3 + d * .7).tilt(x * .09).spin(x * .13 + j), j == 0 ? 6 : 4.1, 1.1, 0xFFF6E2, 0xC8923A, fade, .3F * fade); }
			} else gear(solid, p.spin(run * q[6] * (x >= 0 ? 0 : 1)), q[3], (int) q[4], q[3] * .17, .34, (int) q[5], (int) q[7], (int) q[8], fade);
			if (hit > 0) { double r = (i == 6 ? 8 : i == 3 ? 5 : q[3]) * (1.05 + .5 * (1 - hit)); ring(glow, w.move(q[0], q[1], q[2] + .3), r * .8, r, 0, PALE, 0, hit, 0, TAU, 36); for (int j = 0; j < 14; j++) ray(glow, w.move(q[0], q[1], q[2] + .3), j * TAU / 14 + i, r * .9, r * (1.1 + .5 * hash(j + i * 14)), .12, .01, 0, i % 2 == 0 ? 0xFFE9A8 : PALE, hit, 0); }
			else if (in < 1) { Vec3 a = w.at(ox, oy, oz); strip(glow, a, a.add(0, 7 * far + 1, 0), 1.2F, .1F, PALE, .4F, 0); }
		}
	}
	private static void rift(float x, Vec3 c, float R, Pl g, List<float[]> glow, List<float[]> solid) {
		shards(c.add(0, 7.5, 0), x, 36, R * 1.35F, GREEN, 150, 9, glow, solid);
		if (x < 14) { float u = x / 14F; double r = R * (.3 + 1.5 * outCubic(u)); ring(glow, g, r * .8, r, .1, PALE, 0, 1 - u, 0, TAU, 72); ring(glow, Pl.board(c.add(0, 8.4, 0)), r * .7, r * .95, 0, GREEN, 0, .9F * (1 - u), 0, TAU, 56); Pl b = Pl.board(c.add(0, 8.4, 0)); ring(glow, b, 0, 9 * (1 - u * .5), 0, 0xFFFFFF, .9F * (1 - u), 0, 0, TAU, 36); }
		float len = ChronoArts.RIFT - ChronoArts.BREAK, w = smooth(x / 5F) * (1 - smooth((x - len + 9) / 9F)); if (w <= 0) return;
		// 검보라 기둥: 카메라 쪽을 보는 들쭉날쭉한 띠
		Vec3 side = Y.cross(c); side = side.lengthSqr() < 1e-6 ? X : side.normalize(); int n = 18; double top = 26; int tick = (int) (x / 2);
		for (int l = 0; l < 3; l++) { double wd = (l == 0 ? 2.3 : l == 1 ? 1.6 : .8) * w; int col = l == 0 ? 0x2A0E44 : l == 1 ? 0x140422 : 0x040008; Vec3 pa = null, pb = null;
			for (int i = 0; i <= n; i++) { double y = top * i / n, j0 = .55 + .9 * hash(i * 7 + tick * 3 + l), j1 = .55 + .9 * hash(i * 11 + tick * 5 + l), tp = 1 - .55 * Math.pow(i / (double) n, 2); Vec3 fw = c.multiply(1, 0, 1).normalize().scale(-.05 * l), a = c.add(fw).add(side.scale(-wd * j0 * tp)).add(0, y, 0), b = c.add(fw).add(side.scale(wd * j1 * tp)).add(0, y, 0); if (pa != null) { quad(solid, pa, pb, b, a, col, .95F * Math.min(1, w * 1.5F)); if (l == 0) { strip(glow, pa, a, .22F, .22F, 0xE03CFF, .9F * w, .9F * w); strip(glow, pb, b, .22F, .22F, 0xFF3CB8, .9F * w, .9F * w); } } pa = a; pb = b; } }
		for (int i = 0; i < 9; i++) { Vec3 p = c.add(side.scale((hash(i) - .5) * 1.6 * w)).add(0, i * 2.6 + .6, 0); for (int k = 0; k < 4; k++) { double sd = i % 2 == 0 ? 1 : -1; Vec3 q = p.add(side.scale(sd * (.5 + hash(i * 5 + k + tick)) * w)).add(0, (hash(i * 9 + k + tick) - .45) * 1.8, 0); strip(glow, p, q, .16F, .08F, k < 2 ? 0xFF6CF0 : 0xB03CFF, w, w * (1 - k / 5F)); p = q; } }
		ring(glow, g, 0, 6.5 * w, .12, 0xC03CFF, .8F * w, 0, 0, TAU, 40);
		for (int i = 0; i < 11; i++) { double a = i * TAU / 11 + .3, r = .8; for (int k = 0; k < 5; k++) { double a1 = a + (hash(i * 3 + k) - .5) * .45, r1 = r + 1.1 + hash(i * 5 + k) * 1.2; line(glow, g, Math.sin(a) * r, Math.cos(a) * r, Math.sin(a1) * r1, Math.cos(a1) * r1, .26 - k * .04, .22 - k * .04, .13, 0xFF4CE0, w, w * .8F); a = a1; r = r1; } }   // 바닥 금
		for (int i = 0; i < 54; i++) { float f = (x * .055F + hash(i * 3)) % 1F; double a = hash(i * 5) * TAU, e = (hash(i * 7) - .15) * 1.0; Vec3 d = new Vec3(Math.cos(a) * Math.cos(e), Math.sin(e), Math.sin(a) * Math.cos(e)), o = c.add(0, 5, 0); double r0 = 2 + f * R * 1.4; strip(glow, o.add(d.scale(r0)), o.add(d.scale(r0 + 1.4 + 2.2 * f)), .02F, .13F, i % 4 == 0 ? 0xFF8CF4 : 0x4CF0E0, 0, w * (1 - f)); }   // 사방으로 뻗는 청록 빛살
	}
}
