package com.elementalweapons.client.fx;

import static com.elementalweapons.client.fx.SkillVfx.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.skill.DragonArts;
import com.elementalweapons.spell.CombatFxNet;

/**
 * 용제 연출. 흑요석 비늘 · 녹은 금빛 결 · 금→진홍→자줏빛으로 식는 용염. 모두 색 사각형으로 그림
 *  도구: 불꽃 혀(tongue) · 뿔(horn) · 통 이어 붙이기(loft) · 날개(wing) · 용(dragon) · 용머리(head)
 */
public final class DragonFx {
	private DragonFx() {}

	private record Fx1(int kind, Vec3 a, Vec3 b, float size, int color, float life, int flags, long born) {}
	private static final List<Fx1> LIVE = new ArrayList<>();
	private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
	private static final int SCALE = 0x2A1A20, RIDGE = 0x120A0E, BELLY = 0xC8803C, BONE = 0xE8D8B4, HORN = 0xFFE2A0, EMBER = 0xFF6A24, CRIMSON = 0xE8222C, GOLD = 0xFFC24A, HOT = 0xFFF4D0, VIOLET = 0x8E1A5E, SMOKE = 0x1C1016, EYE = 0xFFE27A;
	private static final float TAU = (float) Math.PI * 2;

	static void receive(CombatFxNet.Vfx v, long now) {
		if (LIVE.size() > 160) LIVE.remove(0);
		LIVE.add(new Fx1(v.kind(), new Vec3(v.ax(), v.ay(), v.az()), new Vec3(v.bx(), v.by(), v.bz()), v.size(), v.color(), Math.max(1, v.life()), v.flags(), now + v.delay()));
	}
	static void clear() { LIVE.clear(); }
	static void tick(long now) { LIVE.removeIf(s -> now > s.born + s.life + 1 || now < s.born - 200); }

	static void render(Vec3 cam, float now, List<float[]> glow, List<float[]> solid) {
		for (Fx1 s : LIVE) {
			float t = now - s.born; if (t < 0 || t > s.life) continue;
			Vec3 a = s.a.subtract(cam);
			switch (s.kind) {
				case DragonArts.CLAW -> claw(s, a, t, glow, solid);
				case DragonArts.BREATH -> breath(s, cam, t, glow, solid);
				case DragonArts.SLAM -> slam(s, a, t, glow, solid);
				case DragonArts.WINGS -> wings(s, cam, t, glow, solid);
				case DragonArts.FANGS -> fangs(s, a, t, glow, solid);
				case DragonArts.DRAGON -> descent(s, a, t, glow, solid);
				case DragonArts.TWIN -> twins(s, cam, now, t, glow, solid);
				case DragonArts.ROAR -> roar(s, a, t, glow, solid);
				case DragonArts.BOLT -> bolt(s, a, s.b.subtract(cam), t, glow, solid);
				case DragonArts.RUSH -> rush(s, a, t, glow, solid);
				case DragonArts.SCALES -> scales(s, cam, t, glow, solid);
				default -> { }
			}
		}
	}

	/** 용제 강림 동안 3인칭 카메라가 물러나는 거리 */
	public static float zoom(int me, float now) {
		for (Fx1 s : LIVE) if (s.kind == DragonArts.DRAGON && (int) s.b.y == me) {
			float t = now - s.born, u = Mth.clamp(Math.min(t / 24F, (DragonArts.DESCENT - 8 - t) / 20F), 0, 1);
			if (u > 0) return 10 * u * u * (3 - 2 * u);
		}
		return 0;
	}

	// ================================================================ 그리기 도구
	/** 앞(f) · 위(u) · 오른쪽(r) 을 가진 자리 */
	private record Fr(Vec3 c, Vec3 f, Vec3 u, Vec3 r) {
		static Fr of(Vec3 c, Vec3 f) { f = f.lengthSqr() < 1e-8 ? Z : f.normalize(); Vec3 r = f.cross(Y); r = r.lengthSqr() < 1e-5 ? X : r.normalize(); return new Fr(c, f, r.cross(f), r); }
		static Fr yaw(Vec3 c, float yaw) { double q = Math.toRadians(yaw); return of(c, new Vec3(-Math.sin(q), 0, Math.cos(q))); }
		Vec3 at(double x, double y, double z) { return new Vec3(c.x + r.x * x + u.x * y + f.x * z, c.y + r.y * x + u.y * y + f.y * z, c.z + r.z * x + u.z * y + f.z * z); }
		Fr move(double x, double y, double z) { return new Fr(at(x, y, z), f, u, r); }
		/** 고개를 a만큼 숙임(+) */
		Fr pitch(double a) { double s = Math.sin(a), k = Math.cos(a); return new Fr(c, f.scale(k).subtract(u.scale(s)), u.scale(k).add(f.scale(s)), r); }
		Fr roll(double a) { double s = Math.sin(a), k = Math.cos(a); return new Fr(c, f, u.scale(k).add(r.scale(s)), r.scale(k).subtract(u.scale(s))); }
	}
	private static float h(int i, int k) { int n = i * 374761393 + k * 668265263; n = (n ^ n >>> 13) * 1274126177; return ((n ^ n >>> 16) & 0xFFFF) / 65535F; }
	private static int shade(int c, float k) { return k >= 1 ? mix(c, 0xFFFFFF, Math.min(1, k - 1)) : mix(0x000000, c, k); }
	/** 화면을 보는 둥근 불꽃 (여덟 모) */
	private static void puff(List<float[]> out, Vec3 c, float r, int col, float al) {
		Vec3 n = c.lengthSqr() < 1e-6 ? Z : c.normalize(), u = Y.cross(n); u = u.lengthSqr() < 1e-6 ? X : u.normalize(); Vec3 v = n.cross(u);
		Vec3 p = null, f = null;
		for (int i = 0; i <= 8; i += 2) { double a = i * Math.PI / 4; Vec3 q = c.add(u.scale(Math.cos(a) * r)).add(v.scale(Math.sin(a) * r)); if (p != null) { double b = (i - 1) * Math.PI / 4; quad(out, c, p, c.add(u.scale(Math.cos(b) * r)).add(v.scale(Math.sin(b) * r)), q, col, al, 0, 0, 0); } else f = q; p = q; }
	}
	/** 휘어진 뿔·송곳니: base에서 dir로 뻗으며 bend 쪽으로 휨 (밑동 어둡게, 끝 밝게) */
	private static void horn(List<float[]> o, Vec3 base, Vec3 dir, Vec3 bend, double len, double r, int c0, int c1, float al, int seg) {
		Vec3 p = base, d = dir.normalize(), w = d.cross(bend); w = w.lengthSqr() < 1e-6 ? d.cross(X) : w; w = w.normalize();
		Vec3[] last = null;
		for (int i = 0; i <= seg; i++) {
			double t = i / (double) seg, k = r * Math.pow(1 - t, .8); Vec3 pos = base.add(d.scale(len * t)).add(bend.scale(len * t * t)); Vec3 tan = d.add(bend.scale(2 * t)).normalize(), v = w.cross(tan);
			Vec3[] c = {pos.add(w.scale(k)), pos.add(v.scale(k)), pos.subtract(w.scale(k)), pos.subtract(v.scale(k))};
			if (last != null) for (int j = 0; j < 4; j++) quad(o, last[j], last[j + 1 & 3], c[j + 1 & 3], c[j], shade(mix(c0, c1, (float) t), j == 0 ? 1F : j == 1 ? .85F : j == 2 ? .68F : .8F), al);
			last = c;
		}
	}

	/** 용염의 색: 0 희게 달아오름 → 1 자줏빛으로 식음 */
	private static int heat(float u) { u = Mth.clamp(u, 0, 1); return u < .25F ? mix(HOT, GOLD, u / .25F) : u < .5F ? mix(GOLD, EMBER, (u - .25F) / .25F) : u < .78F ? mix(EMBER, CRIMSON, (u - .5F) / .28F) : mix(CRIMSON, VIOLET, (u - .78F) / .22F); }
	/** 가장자리로 갈수록 옅어지는 이음 띠. p = 지나는 점, w = 반폭, 화면을 향함 */
	private static void ribbon(List<float[]> o, Vec3[] p, float[] w, int[] c, float[] al) {
		Vec3 ls = null; for (int i = 0; i < p.length; i++) {
			Vec3 d = p[Math.min(p.length - 1, i + 1)].subtract(p[Math.max(0, i - 1)]), sd = d.cross(p[i]); sd = sd.lengthSqr() < 1e-8 ? X : sd.normalize(); if (ls != null && sd.dot(ls) < 0) sd = sd.scale(-1);
			if (ls != null) { Vec3 a = p[i - 1], b = p[i], sa = ls.scale(w[i - 1]), sb = sd.scale(w[i]); quad(o, a, a.add(sa), b.add(sb), b, c[i], al[i - 1], 0, 0, al[i]); quad(o, a.subtract(sa), a, b, b.subtract(sb), c[i], 0, al[i - 1], al[i], 0); }
			ls = sd;
		}
	}
	/** 불꽃 혀: 밑동이 넓고 끝이 가늘게 흔들리는 불길. 겉은 짙게, 속은 밝게 */
	private static void tongue(List<float[]> o, Vec3 a, Vec3 dir, Vec3 side, double len, float w, float ph, float hot, float al) {
		if (al <= .01F || len < .02) return; Vec3 d = dir.normalize(); final int N = 6; Vec3[] p = new Vec3[N + 1]; float[] w0 = new float[N + 1], w1 = new float[N + 1], a0 = new float[N + 1], a1 = new float[N + 1]; int[] c0 = new int[N + 1], c1 = new int[N + 1];
		for (int i = 0; i <= N; i++) {
			float u = i / (float) N; p[i] = a.add(d.scale(len * u)).add(side.scale(Mth.sin(ph + u * 5.2F) * u * .5F * w)); w0[i] = w * (u < .3F ? .45F + 1.7F * u : .96F * (float) Math.pow(Math.max(0, 1 - (u - .3F) / .7F), .8F)); w1[i] = w0[i] * .5F;
			float in = Math.min(1, u * 3.5F + .25F); a0[i] = al * .75F * in * (1 - u * .8F); a1[i] = al * .85F * in * (1 - u); c0[i] = heat(hot + .22F + u * .6F); c1[i] = heat(hot * .7F + .08F + u * .5F);
		}
		ribbon(o, p, w0, c0, a0); ribbon(o, p, w1, c1, a1);
	}
	/** 모난 막대 */
	private static void rod(List<float[]> o, Vec3 a, Vec3 b, double r0, double r1, int c0, int c1, float al) { Vec3 d = b.subtract(a); double L = d.length(); if (L < 1e-4) return; Vec3 w = d.cross(Y); w = w.lengthSqr() < 1e-6 ? X : w.normalize(); Vec3 v = w.cross(d).normalize();
		Vec3[] p = {a.add(w.scale(r0)), a.add(v.scale(r0)), a.subtract(w.scale(r0)), a.subtract(v.scale(r0))}, q = {b.add(w.scale(r1)), b.add(v.scale(r1)), b.subtract(w.scale(r1)), b.subtract(v.scale(r1))};
		for (int j = 0; j < 4; j++) quad(o, p[j], p[j + 1 & 3], q[j + 1 & 3], q[j], shade(j < 2 ? c1 : c0, j == 0 ? 1.08F : j == 1 ? .95F : .75F), al); }
	/** 단면을 이어 붙인 통. 단면 = {앞뒤 z, 반폭, 아래 y, 위 y}. 윗면은 등빛, 아랫면은 배빛 */
	private static void loft(List<float[]> o, Fr q, double[][] cut, float k, int top, int side, int bot, float al) {
		final int M = 10; Vec3[] last = null;
		for (int n = 0; n < cut.length; n++) {
			double[] s = cut[n]; double cy = (s[2] + s[3]) / 2, hy = (s[3] - s[2]) / 2; Vec3[] c = new Vec3[M];
			for (int j = 0; j < M; j++) { double a = (j + .5) * TAU / M, x = Math.cos(a), y = Math.sin(a), e = .72; c[j] = q.at(Math.signum(x) * Math.pow(Math.abs(x), e) * s[1] * k, (cy + Math.signum(y) * Math.pow(Math.abs(y), e) * hy) * k, s[0] * k); }
			if (last != null) for (int j = 0; j < M; j++) { double y = Math.sin((j + 1) * TAU / M); int col = y > .5 ? shade(top, 1 + (float) (y - .5) * .16F) : y > -.4 ? shade(side, .82F + .2F * (float) y) : bot; quad(o, last[j], last[(j + 1) % M], c[(j + 1) % M], c[j], col, al); }
			if (n == 0 || n == cut.length - 1) for (int j = 1; j < M - 1; j += 2) quad(o, c[0], c[j], c[j + 1], c[Math.min(M - 1, j + 2)], shade(side, n == 0 ? .6F : .9F), al);
			last = c;
		}
	}

	// ================================================================ 날개
	/**
	 * 용의 날개 한쪽. 어깨 → 팔꿈치 → 손목 → 다섯 손가락, 사이마다 부푸는 막
	 * open 0 접힘 ~ 1 활짝, beat 퍼덕임(-1~1), lag 한 박자 늦은 퍼덕임(끝이 늦게 따라옴)
	 */
	private static void wing(Fr q, int sd, float k, float open, float beat, float lag, float al, float t, List<float[]> glow, List<float[]> solid) {
		if (al <= .01F) return;
		double up = Mth.lerp(open, 1.25, .62) + beat * .42, fo = Mth.lerp(open, .95, .5) + beat * .3 + lag * .12;
		Vec3 sh = q.at(sd * .1 * k, 0, 0), el = sh.add(dir(q, sd, up, -.35)).scale(1), wr;
		el = sh.add(dir(q, sd, up, -.35).scale(.82 * k)); wr = el.add(dir(q, sd, fo, .12).scale(Mth.lerp(open, .85F, 1.12F) * k));
		double[] len = {2.75, 2.7, 2.35, 1.9, 1.45}; final int J = 5, F = 6; Vec3[][] f = new Vec3[F][J + 1];
		for (int i = 0; i < 5; i++) {
			double a = Mth.lerp(open, -1.15 - i * .1, .62 - i * .47) + beat * .22 + lag * .3, L = len[i] * k * Mth.lerp(open, .82F, 1F), back = Mth.lerp(open, -.5 - i * .1, -.16 - i * .09); Vec3 p = wr; f[i][0] = wr;
			for (int j = 1; j <= J; j++) { double u = j / (double) J, b = a - (.1 + .2 * open) * (u - .3) - lag * .28 * u + .02 * Math.sin(t * .13 + i + u * 3); p = p.add(dir(q, sd, b, back - .22 * u).scale(L / J)); f[i][j] = p; }
		}
		Vec3 hip = q.at(sd * .12 * k, -.95 * k, -.12 * k); for (int j = 0; j <= J; j++) { double u = j / (double) J; f[5][j] = j < 3 ? wr.lerp(el, u / .6 * .999) : el.lerp(hip, (u - .6) / .4).add(q.f.scale(-.12 * k * Math.sin((u - .6) / .4 * Math.PI))); }
		final int V = 4;
		for (int i = 0; i < 5; i++) {
			Vec3[] prev = null; double pull = i == 4 ? .3 : .24;
			for (int v = 0; v <= V; v++) {
				double x = v / (double) V, arch = Math.sin(Math.PI * x); Vec3[] c = new Vec3[J + 1];
				for (int j = 0; j <= J; j++) { double u = j / (double) J, in = 1 - pull * arch * u * u; Vec3 a = f[i][j].lerp(f[i + 1][j], x); if (i < 4) a = wr.lerp(a, in); else a = a.lerp(wr.lerp(el, x), pull * arch * u * u); c[j] = a.add(q.f.scale(-(.2 + .1 * lag) * k * arch * u * (.5 + .5 * open) + .03 * k * Math.sin(t * .3 + i * 1.7 + u * 5) * arch * u)); }
				if (prev != null) for (int j = 0; j < J; j++) {
					float u0 = j / (float) J, u1 = (j + 1) / (float) J, fold = .82F + .18F * (float) Math.cos((x - .125) * Math.PI * 2); int col = shade(mix(0x3A0E1A, 0x8A1620, u0 * .85F), fold * (i % 2 == 0 ? 1 : .9F));
					quad(solid, prev[j], prev[j + 1], c[j + 1], c[j], col, .96F * al, (.96F - .16F * u1) * al, (.96F - .16F * u1) * al, .96F * al);
					if (j >= 2) quad(glow, prev[j], prev[j + 1], c[j + 1], c[j], j == J - 1 ? EMBER : CRIMSON, .2F * al * (u0 - .3F), .5F * al * (u1 - .3F), .5F * al * (u1 - .3F), .2F * al * (u0 - .3F));   // 가장자리로 갈수록 달아오른 막
				}
				if (prev != null) strip(glow, prev[J], c[J], .045F * k, .045F * k, GOLD, .85F * al, .85F * al);
				if (v > 0 && v < V && v % 2 == 0) for (int j = 1; j < J; j++) strip(glow, c[j], c[j + 1], .03F * k, .015F * k, EMBER, .5F * al, .35F * al);   // 핏줄
				prev = c;
			}
		}
		for (int i = 0; i < 5; i++) { for (int j = 0; j < J; j++) rod(solid, f[i][j], f[i][j + 1], (.062 - j * .009) * k, (.053 - j * .009) * k, RIDGE, i == 0 ? 0x54303A : SCALE, al); Vec3 e = f[i][J].subtract(f[i][J - 1]); horn(solid, f[i][J], e, q.f.scale(.25), .3 * k, .04 * k, HORN, HOT, al, 2); }
		rod(solid, sh, el, .15 * k, .11 * k, RIDGE, 0x4A2A34, al); rod(solid, el, wr, .115 * k, .08 * k, RIDGE, 0x4A2A34, al);
		for (int i = 0; i < 5; i++) { Vec3 p = i < 2 ? sh.lerp(el, .4 + i * .4) : el.lerp(wr, .2 + (i - 2) * .3); horn(solid, p, q.u.scale(.8).add(q.f.scale(.5)).add(q.r.scale(sd * .3)), q.f.scale(-.5), (.3 - i * .025) * k, .055 * k, 0x6A4030, HORN, al, 2); }   // 팔등의 가시
		horn(solid, wr, q.u.add(q.f.scale(.7)), q.r.scale(sd * .5).add(q.f.scale(.35)), .55 * k, .075 * k, 0x7A5636, HOT, al, 3); horn(solid, wr, q.u.scale(.4).add(q.f.scale(1)), q.u.scale(-.5), .34 * k, .055 * k, 0x7A5636, HOT, al, 2);   // 엄지 발톱
		strip(glow, sh, el, .05F * k, .05F * k, GOLD, .5F * al, .5F * al); strip(glow, el, wr, .05F * k, .04F * k, GOLD, .5F * al, .6F * al);
	}
	private static Vec3 dir(Fr q, int sd, double a, double back) { return q.r.scale(sd * Math.cos(a)).add(q.u.scale(Math.sin(a))).add(q.f.scale(back)).normalize(); }

	// ================================================================ 용
	/** path(0) = 머리, path(i) = i번째 마디. 겹친 비늘 · 등뿔 · 배 비늘 · 앞뒷발 · 날개 · 꼬리 칼날 */
	private static void dragon(DoubleFunction<Vec3> path, int n, float k, float jaw, float al, float time, List<float[]> glow, List<float[]> solid) {
		Vec3[] p = new Vec3[n + 1]; for (int i = 0; i <= n; i++) p[i] = path.apply(i);
		final int M = 8; Vec3[] last = null; Fr lf = null; boolean big = n > 20; int at = big ? n * 2 / 9 : n / 4;
		for (int i = 0; i <= n; i++) {
			Vec3 d = i == 0 ? p[0].subtract(p[1]) : i == n ? p[n - 1].subtract(p[n]) : p[i - 1].subtract(p[i + 1]); Fr q = Fr.of(p[i], d);
			float t = i / (float) n, r = k * (t < .14F ? .56F + t * 3.3F : (float) Math.pow(1 - (t - .14F) / .86F, .7F) * 1.02F); if (i == n) r = .02F;
			Vec3[] c = new Vec3[M], w = new Vec3[M]; for (int j = 0; j < M; j++) { double a = (j + .5) * TAU / M; c[j] = q.at(Math.cos(a) * r * .9, Math.sin(a) * r, 0); w[j] = q.at(Math.cos(a) * r * 1.03, Math.sin(a) * r * 1.13, -.05 * r); }   // w = 다음 비늘 위로 벌어진 뒷자락
			if (last != null) {
				for (int j = 0; j < M; j++) { double y = Math.sin((j + 1) * TAU / M); boolean belly = y < -.6; int col = belly ? mix(BELLY, 0x7A2A1C, i % 2 * .4F + t * .3F) : shade(mix(SCALE, 0x4A1A22, i % 2 * .5F), .85F + .4F * (float) Math.max(0, y)); quad(solid, last[j], last[(j + 1) % M], w[(j + 1) % M], w[j], col, al); if (!belly && y > -.3 && (i + j) % 2 == 0) strip(glow, w[j], w[(j + 1) % M], .05F * k, .05F * k, GOLD, .55F * al * (1 - t * .6F), .55F * al * (1 - t * .6F)); }
				Vec3 top = q.at(0, r * .95, 0); horn(solid, top, q.u.subtract(q.f.scale(.9)), q.f.scale(-.35), r * (i % 2 == 0 ? 1.45 : .95), r * .2, 0x3A1A20, i % 2 == 0 ? HORN : EMBER, al, 2);
				if (i % 2 == 0 && i < n - 1) for (int s = -1; s <= 1; s += 2) strip(glow, lf.at(s * r * .8, -r * .45, 0), q.at(s * r * .8, -r * .45, 0), .11F * k, .11F * k, EMBER, .5F * al, .5F * al);
				if (big && (i == at + 2 || i == n * 5 / 9)) for (int s = -1; s <= 1; s += 2) {   // 앞발·뒷발
					Vec3 hip = q.at(s * r * .7, -r * .4, 0), knee = q.at(s * r * 1.9, -r * 1.2, -r * 1.0), paw = q.at(s * r * 1.6, -r * 2.2, r * .1 + Math.sin(time * .2 + i) * r * .3);
					rod(solid, hip, knee, r * .46, r * .26, RIDGE, 0x4A2028, al); rod(solid, knee, paw, r * .27, r * .16, RIDGE, 0x4A2028, al); horn(solid, knee, q.f.scale(-1).add(q.u.scale(.4)), q.u.scale(.4), r * .9, r * .13, 0x7A5636, HORN, al, 2);
					for (int f = -1; f <= 1; f++) horn(solid, paw, q.f.add(q.r.scale(f * .5)).add(q.u.scale(-.2)), q.u.scale(-.6), r * 1.0, r * .14, BONE, HOT, al, 3);
				}
				if (i == at) { float bt = Mth.sin(time * (big ? .2F : .5F)), lg = Mth.sin(time * (big ? .2F : .5F) - .9F); for (int s = -1; s <= 1; s += 2) wing(q.move(s * r * .6, r * .55, 0), s, k * (big ? 2.5F : 2.1F), .92F, bt, lg, al, time, glow, solid); }
			}
			last = c; lf = q;
		}
		Fr tail = Fr.of(p[n], p[n].subtract(p[n - 1])); for (int s = -1; s <= 1; s++) { horn(solid, p[n], tail.f.add(tail.r.scale(s * .7)), tail.r.scale(-s * .35), k * (s == 0 ? 2.2 : 1.5), k * .2, 0x5A1A20, HORN, al, 3); tongue(glow, p[n], tail.f.add(tail.r.scale(s * .5)), tail.u, k * 2.6, k * .7F, time * .5F + s, .2F, .7F * al); }
		head(Fr.of(p[0], p[0].subtract(p[1])).move(0, k * .1, k * .35), k, jaw, al, time, glow, solid);
	}

	// {z, 반폭, 아래, 위}
	private static final double[][] SKULL = {{-.75, .5, -.3, .42}, {-.35, .66, -.3, .62}, {.15, .68, -.2, .64}, {.55, .56, -.14, .54}, {.95, .4, -.1, .4}, {1.45, .33, -.08, .33}, {1.85, .33, -.09, .33}, {2.12, .24, -.06, .24}, {2.22, .1, .0, .15}},
			JAW = {{-.1, .54, -.3, -.02}, {.4, .5, -.32, -.02}, {1.0, .34, -.24, -.02}, {1.6, .27, -.2, .0}, {1.98, .18, -.14, .02}, {2.06, .08, -.08, .0}};
	/** 용의 머리. k = 크기, jaw = 벌린 정도(0~1) */
	private static void head(Fr q, float k, float jaw, float al, float time, List<float[]> glow, List<float[]> solid) {
		if (al <= .01F) return; Fr up = q.pitch(-jaw * .34), dn = q.move(0, -.12 * k, -.05 * k).pitch(jaw * .68);
		loft(solid, up, SKULL, k, 0x3A2028, SCALE, 0x5A1618, al); loft(solid, dn, JAW, k, 0x8A1C22, 0x2E181E, BELLY, al);
		if (jaw > .12F) { puff(glow, q.at(0, -.05 * k, .5 * k), k * (.55F + .55F * jaw), EMBER, .85F * jaw * al); puff(glow, q.at(0, -.05 * k, .35 * k), k * .38F, HOT, .8F * jaw * al); }
		for (int i = 0; i < 6; i++) { double z = 1.75 - i * .3; horn(solid, up.at(0, (.31 + i * .055) * k, z * k), up.u.scale(.9).subtract(up.f.scale(.9)), up.f.scale(-.4), (.2 + i * .07) * k, .06 * k, 0x5A3A30, HORN, al, 2); }   // 콧등을 따라 커지는 가시
		horn(solid, dn.at(0, -.16 * k, 1.75 * k), dn.f.scale(.3).subtract(dn.u), dn.f.scale(-.6), .42 * k, .08 * k, 0x5A3A30, HORN, al, 2);
		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 7; i++) {   // 이빨: 앞의 송곳니가 가장 김
				double z = (.55 + i * .235) * k, w = (.47 - i * .034) * k, L = (i == 5 ? .5 : i == 2 ? .34 : .2) * k; horn(solid, up.at(s * w, -.05 * k, z), up.u.scale(-1).add(up.r.scale(s * .12)), up.f.scale(-.25), L, .062 * k, BONE, HOT, al, 2);
				if (i < 6) horn(solid, dn.at(s * w * .84, -.02 * k, z + .1 * k), dn.u.add(dn.r.scale(s * .12)), dn.f.scale(-.25), L * .8, .055 * k, BONE, HOT, al, 2);
			}
			horn(solid, up.at(s * .52 * k, .5 * k, .72 * k), up.f.scale(-1).add(up.u.scale(.28)).add(up.r.scale(s * .3)), up.u.scale(.25), 1.0 * k, .15 * k, 0x4A2A2E, HORN, al, 3);   // 눈썹뼈
			Vec3 eye = up.at(s * .6 * k, .3 * k, .62 * k); strip(glow, up.at(s * .5 * k, .27 * k, .86 * k), up.at(s * .68 * k, .36 * k, .42 * k), .13F * k, .08F * k, EYE, al, al); puff(glow, eye, .3F * k, GOLD, .75F * al); tongue(glow, up.at(s * .66 * k, .36 * k, .42 * k), up.f.scale(-1).add(up.u.scale(.35)).add(up.r.scale(s * .3)), up.u, 1.2 * k, .2F * k, time * .6F + s, .05F, .85F * al);   // 눈에서 새는 불꽃
			strip(glow, up.at(s * .16 * k, .28 * k, 2.02 * k), up.at(s * .2 * k, .3 * k, 1.86 * k), .08F * k, .05F * k, EMBER, al, al);
			horn(solid, up.at(s * .38 * k, .5 * k, -.3 * k), up.f.scale(-1).add(up.u.scale(.5)).add(up.r.scale(s * .42)), up.u.scale(.7).add(up.f.scale(.3)), 2.5 * k, .23 * k, 0x3A2226, HORN, al, 7);   // 큰 뿔 · 아랫뿔
			horn(solid, up.at(s * .58 * k, .16 * k, -.42 * k), up.f.scale(-1).add(up.r.scale(s * .75)), up.f.scale(.7).add(up.u.scale(.1)), 1.5 * k, .16 * k, 0x3A2226, HORN, al, 5);
			for (int i = 0; i < 4; i++) { Vec3 b = q.at(s * .56 * k, (.12 - i * .16) * k, (-.42 - i * .05) * k), e = q.f.scale(-1).add(q.r.scale(s * (.95 - i * .16))).add(q.u.scale(.35 - .4 * i)); horn(solid, b, e, q.f.scale(-.3), (1.05 - i * .16) * k, .085 * k, 0x5A1A20, EMBER, al, 3); }   // 볼 갈기 가시
		}
		for (int i = 0; i < 9; i++) { double a = (i - 4) * .36; Vec3 out = q.r.scale(Math.sin(a)).add(q.u.scale(Math.cos(a))); tongue(glow, q.c.add(out.scale(.5 * k)).subtract(q.f.scale(.55 * k)), out.scale(.55).subtract(q.f), out, (1.7 + .5 * h(i, 61)) * k, .62F * k, time * .45F + i * 1.9F, .3F, .62F * al); }   // 불꽃 갈기
	}

	// ================================================================ 좌클릭: 발톱 자국 셋
	private static void claw(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		Fr q = Fr.yaw(a, (float) s.b.x).pitch(Math.toRadians(s.b.y)); q = q.roll(Math.toRadians(s.b.z));
		int fly = s.flags; if (fly > 0) q = q.move(0, 0, Math.min(fly, t * 1.4));
		float R = s.size, open = fly > 0 ? 1 : outCubic(t / 3F), fade = fly > 0 ? Math.min(1, (s.life - t) / 5F) : 1 - smooth((t - 3.5F) / (s.life - 3.5F));
		for (int k = -1; k <= 1; k++) {
			double off = k * R * .33, rr = R * (k == 0 ? 1.06 : .88); final int N = 18; Vec3 pi = null, po = null, pc = null; float pe = 0;
			for (int i = 0; i <= N * open + .01; i++) {   // 초승달: 바깥 활은 넓고 안쪽 활은 파임
				float u = i / (float) N; double th = (u - .5) * 2.5, belly = Math.pow(Math.sin(Math.PI * Math.min(1, u * .9 + .05)), 1.4) * .62 * R / 2.4 * (1.05 - .12 * k * k), y = off + Math.cos(th) * .12 * R * k, x = Math.sin(th), z = Math.cos(th) * .6;
				Vec3 out = q.at(x * rr, y, z * rr - .3 * R), in = q.at(x * (rr - belly), y - belly * .25, z * (rr - belly) - .3 * R), c = out.lerp(in, .22); float e = fade * (fly > 0 ? 1 : .25F + .75F * u);
				if (po != null) { quad(solid, pi, po, out, in, 0x2A060C, .75F * pe, .5F * pe, .5F * e, .75F * e); quad(glow, pi, pc, c, in, CRIMSON, 0, .9F * pe, .9F * e, 0); quad(glow, pc, po, out, c, EMBER, .95F * pe, .15F * pe, .15F * e, .95F * e); strip(glow, pc, c, .035F * R / 2.4F, .035F * R / 2.4F, HOT, .9F * pe, .9F * e); }
				pi = in; po = out; pc = c; pe = e;
				if (i % 4 == 2 && fly == 0) tongue(glow, in, q.f.scale(-.4).add(q.r.scale(-.9)), q.u, .5 * R / 2.4 * (1 + t * .15), .16F * R / 2.4F, t + i, .4F, .6F * e);   // 자국에 남은 불씨
			}
			if (po != null && (open < 1 || fly > 0)) horn(solid, pc, fly > 0 ? q.f : q.r, q.f.scale(-.5), .75 * R / 2.4, .09 * R / 2.4, SCALE, HOT, fade, 3);   // 앞서 가는 발톱 끝
			for (int i = 0; i < 6; i++) { double th = (h(i, k + 7) - .5) * 2.2; Vec3 c = q.at(Math.sin(th) * rr, off + (h(i, k + 40) - .5) * t * .14, Math.cos(th) * rr * .6 - .3 * R + t * (.05 + .1 * h(i, k + 20))); strip(glow, c, c.add(q.f.scale(.22)).add(0, .06, 0), .07F * fade, .01F, GOLD, fade, .2F); }
		}
		if (fly > 0) for (int i = 0; i < 6; i++) tongue(glow, q.at((h(i, 3) - .5) * R * 1.6, (h(i, 4) - .5) * R * .9, 0), q.f.scale(-1), q.u, 1.6 + h(i, 5), .4F, t * .8F + i, .2F, .7F * fade);
	}

	// ================================================================ 숨결: 어깨 위에 나타난 용의 머리가 함께 불을 뿜음
	private static void flame(Fr m, float t, float end, float range, float spread, int n, float k, List<float[]> glow, List<float[]> solid) {
		float grow = outCubic(t / 5F), cut = 1 - smooth((t - end) / 5F); final int L = 16;
		for (int b = 0; b < 4; b++) {   // 가운데 줄기와, 그것을 감아 도는 불의 띠 셋
			Vec3[] p = new Vec3[L + 1]; float[] w0 = new float[L + 1], w1 = new float[L + 1], a0 = new float[L + 1], a1 = new float[L + 1]; int[] c0 = new int[L + 1], c1 = new int[L + 1];
			for (int j = 0; j <= L; j++) {
				float u = j / (float) L * grow; double w = b * TAU / 3 + u * 6 - t * .55, r = b == 3 ? 0 : (.12 + spread * range * .5 * u) * k; p[j] = m.at(Math.cos(w) * r, Math.sin(w) * r, u * range * (b == 3 ? .85 : 1));
				float f = cut * Math.min(1, .25F + u * 4) * (1 - u * u); w0[j] = (.14F + (b == 3 ? .5F : .95F) * u) * k; w1[j] = w0[j] * .4F; a0[j] = .75F * f; a1[j] = .9F * f; c0[j] = heat(.3F + .7F * u); c1[j] = heat(.12F + .5F * u);
			}
			ribbon(glow, p, w0, c0, a0); ribbon(glow, p, w1, c1, a1);
		}
		for (int i = 0; i < n; i++) {   // 갈라져 흩날리는 불꽃 혀
			float life = 10 + 4 * h(i, 1), period = life + 1, b = h(i, 2) * period; float x = t - b; if (x < 0) continue; int loop = (int) (x / period); x -= loop * period; if (t - x > end || x > life) continue;
			float u = x / life, z = range * outCubic(u * .72F); double a = h(i + loop * 97, 3) * TAU, r = Math.sqrt(h(i + loop * 97, 4)) * spread * z; Vec3 out = m.r.scale(Math.cos(a)).add(m.u.scale(Math.sin(a))), p = m.at(0, u * u * .6, .3 + z).add(out.scale(r));
			tongue(glow, p, m.f.add(out.scale(spread * 1.2)).add(0, .12, 0), out, (1.0 + 2.1 * u) * k, k * (.26F + .8F * u), t * .7F + i * 2.1F, .1F + u * .55F, .75F * (1 - smooth((u - .5F) / .5F)));
			if (i % 5 == 0 && u > .5F) puff(solid, p.add(0, .5, 0), k * (.5F + u), SMOKE, .3F * (1 - smooth((u - .6F) / .4F)));
		}
	}
	private static void breath(Fx1 s, Vec3 cam, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (e == null) return;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false); boolean own = e == mc.player && mc.options.getCameraType().isFirstPerson(); Vec3 d = e.getViewVector(pt);
		Fr m = Fr.of(e.getEyePosition(pt).subtract(cam).add(0, own ? -.55 : -.1, 0), d); float end = DragonArts.BREATHE, in = outCubic(t / 6F), out = 1 - smooth((t - end) / 9F);
		if (!own) { float jaw = t < 5 ? .1F : smooth((t - 5) / 3F) * out; Fr hd = m.move(0, 1.45 + .06 * Math.sin(t * .4), -.7 + in * .8); head(hd, .8F * (.4F + .6F * in), jaw, in * out, t, glow, solid);   // 머리 위 용의 머리
			for (int i = 0; i < 5; i++) tongue(glow, hd.at((i - 2) * .18, -.1, -.45), hd.f.scale(-1).add(0, .25, 0), hd.u, 1.5 * in, .55F, t * .5F + i, .45F, .6F * out * in); }
		if (t < 7) { float u = t / 7; puff(glow, m.at(0, .2, 1), 1.1F * u, GOLD, .7F); for (int i = 0; i < 12; i++) { double a = i * TAU / 12 + t * .3, r = 2.6 * (1 - u); tongue(glow, m.at(Math.cos(a) * r, Math.sin(a) * r, 1 + r * .4), m.r.scale(-Math.cos(a)).add(m.u.scale(-Math.sin(a))), m.f, .9, .16F, t + i, .3F, .8F * u); } return; }
		Fr mouth = own ? m.move(0, -.1, 1.3) : m.move(0, 1.2, 1.3).pitch(.1); flame(mouth, t - 6, end - 6, s.size, .36F, 64, 1F, glow, solid);
	}

	// ================================================================ 날개 (용혈 각성 · 비룡 강하)
	private static void wings(Fx1 s, Vec3 cam, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (!(e instanceof net.minecraft.world.entity.LivingEntity le) || e.isInvisible()) return;
		if (e == mc.player && mc.options.getCameraType().isFirstPerson()) return;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), out = 1 - smooth((t - s.life + 10) / 10F), in = outCubic(t / 5F) * out; if (in <= .01F) return;
		Fr q = Fr.yaw(e.getPosition(pt).subtract(cam).add(0, e.isCrouching() ? 1.05 : 1.32, 0), Mth.rotLerp(pt, le.yBodyRotO, le.yBodyRot)).move(0, 0, -.2);
		Vec3 v = e.getDeltaMovement(); boolean air = !e.onGround(); float run = Mth.clamp((float) v.horizontalDistance() * 3.2F, 0, 1);
		float burst = smooth((t - 2) / 6F) * (1 - smooth((t - 16) / 14F)), rest = air ? (v.y < -.9 ? .3F : 1) : .5F + .12F * run, open = Mth.clamp(Math.max(rest, burst) * out, 0, 1);   // 펼쳐지며 나타났다가 반쯤 접어 쉼. 내리꽂을 때는 몸에 붙임
		float sp = air ? .62F : .13F + .1F * run, am = air ? (v.y < -.9 ? .15F : .85F) : .16F + .12F * run, beat = Mth.sin(t * sp) * am, lag = Mth.sin(t * sp - 1F) * am, k = s.size * (.45F + .55F * in);
		for (int sd = -1; sd <= 1; sd += 2) {
			wing(q, sd, k, open, beat, lag, in, t, glow, solid);
			for (int i = 0; i < 6; i++) { float x = (t * .045F + h(i, sd + 3)) % 1; double w = .7 + 2.5 * h(i, sd + 9) * (.4 + .6 * open); Vec3 p = q.at(sd * w * k, (1.2 - w * .35 - x * 1.6) * k, (-.7 - .5 * h(i, 13)) * k); strip(glow, p, p.add(0, .16 * k, 0), .07F * k * (1 - x), .01F, heat(.2F + x * .7F), .9F * in * (1 - x), 0); }   // 막에서 떨어지는 불티
		}
		if (t < 12) { float u = t / 12; for (int i = 0; i < 14; i++) { double a = i * TAU / 14; Vec3 d = q.r.scale(Math.cos(a)).add(q.u.scale(Math.sin(a))); tongue(glow, q.c.add(d.scale(.3 + 2.4 * u)).add(q.f.scale(-.4)), d, q.f, 1.3 * k, .45F * k, t + i, .15F + .5F * u, .8F * (1 - u)); } }
	}

	// ================================================================ 비룡 강하: 용의 발이 내리찍힌 자리
	private static void cracks(Vec3 c, float R, int n, float t, float fade, int seed, List<float[]> glow, List<float[]> solid) {
		float grow = outCubic(t / 5F);
		for (int i = 0; i < n; i++) {
			double a = (i + h(i, seed) * .6) * TAU / n; Vec3 p = c.add(Math.cos(a) * .4, 0, Math.sin(a) * .4); int seg = 6;
			for (int j = 1; j <= seg; j++) {
				float u = j / (float) seg; if (u > grow + .2F) break; a += (h(i * 7 + j, seed + 1) - .5) * .6; double r = R * (.75 + .35 * h(i, seed + 2)) * u; Vec3 q = c.add(Math.cos(a) * r, 0, Math.sin(a) * r); float w = .34F * (1 - u * .8F);
				flat(solid, p, q, w * 2F, 0x0E0608, .85F * fade); flat(glow, p.add(0, .01, 0), q.add(0, .01, 0), w, EMBER, .75F * fade); flat(glow, p.add(0, .02, 0), q.add(0, .02, 0), w * .35F, mix(GOLD, CRIMSON, Mth.clamp(t / 20F, 0, 1)), fade);
				if (j == 3) { double b = a + (h(i, seed + 5) > .5 ? .7 : -.7); Vec3 z = q.add(Math.cos(b) * R * .2, 0, Math.sin(b) * R * .2); flat(solid, q, z, w, 0x0E0608, .8F * fade); flat(glow, q.add(0, .01, 0), z.add(0, .01, 0), w * .5F, EMBER, .8F * fade); } p = q;
			}
		}
	}
	private static void flat(List<float[]> o, Vec3 a, Vec3 b, float w, int col, float al) { Vec3 d = b.subtract(a), s = new Vec3(-d.z, 0, d.x); if (s.lengthSqr() < 1e-8) return; s = s.normalize().scale(w / 2); quad(o, a.subtract(s), a.add(s), b.add(s), b.subtract(s), col, al); }
	/** 솟구치는 불기둥: 꼬이며 타오르는 혀 여럿 */
	private static void pillar(Vec3 c, float x, float life, float h, float r, int seed, List<float[]> glow) {
		if (x < 0 || x > life) return; float u = x / life, up = outCubic(u * 2.4F), al = 1 - smooth((u - .4F) / .6F);
		for (int i = 0; i < 5; i++) { double a = i * TAU / 5 + seed + x * .16; Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)); tongue(glow, c.add(d.scale(r * .45 * (1 + u))).add(0, h * .25 * u, 0), Y.add(d.scale(.12)), new Vec3(-d.z, 0, d.x), h * up * (.65 + .35 * h(i, seed + 3)), r * 1.15F, x * .55F + i * 1.7F, u * .45F, .8F * al); }
	}
	/** 땅에서 솟아 활짝 벌어지는 뿔의 고리 */
	private static void crown(Vec3 c, double r, int n, double len, double w, double lean, float up, float al, int seed, List<float[]> glow, List<float[]> solid) {
		if (up <= 0 || al <= .01F) return;
		for (int i = 0; i < n; i++) { double a = (i + .3 * h(i, seed)) * TAU / n; Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)); double L = len * (.7 + .5 * h(i, seed + 1)) * up; Vec3 b = c.add(d.scale(r)).add(0, -.3, 0); horn(solid, b, Y.add(d.scale(lean)), d.scale(lean * .6), L, w, 0x1A0E12, mix(EMBER, HORN, .5F), al, 4); strip(glow, b.add(0, .3, 0), b.add(d.scale(lean * L * .5)).add(0, L * .6, 0), (float) w * .8F, .02F, EMBER, .7F * al, 0); }
	}
	private static void slam(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		Vec3 c = a.add(0, .07, 0); float R = s.size, fade = 1 - smooth((t - 14) / (s.life - 14)); Fr q = Fr.yaw(c, (float) s.b.x);
		cracks(c, R * 1.2F, 11, t, fade, 3, glow, solid);
		float hit = outCubic(t / 2.5F), lift = smooth((t - 9) / 9F); if (lift < 1) for (int k = -1; k <= 1; k++) {   // 하늘에서 내리찍은 용의 발톱 셋 (+뒷발톱)
			Vec3 tip = q.at(k * R * .3, 0, R * (.62 - .12 * k * k)), root = q.at(k * R * .13, R * .75, -R * .1); double drop = (1 - hit) * 5 + lift * 3; tip = tip.add(0, drop, 0); root = root.add(0, drop, 0); Vec3 kn = root.lerp(tip, .5).add(0, R * .22, 0); float al = 1 - lift;
			rod(solid, root, kn, R * .03, R * .085, RIDGE, 0x4A2028, al * .9F); horn(solid, kn, tip.subtract(kn), Vec3.ZERO, tip.distanceTo(kn) * 1.12, R * .095, 0x3A2226, HOT, al, 4); strip(glow, kn, tip, R * .05F, .02F, GOLD, .8F * al, .3F * al); }
		for (int i = 0; i < 2; i++) { float x = t - i * 3; if (x < 0) continue; float r = R * (1.15F + i * .15F) * outCubic(x / 9F), al = 1 - smooth(x / 13F); gradRing(glow, c.add(0, .05 + i * .04, 0), X, Z, r * .7F, r, i == 1 ? GOLD : CRIMSON, 0, .85F * al, 44); }
		if (t < 8) { float u = t / 8; puff(glow, a.add(0, .8, 0), R * .5F * outCubic(u * 1.6F), GOLD, .8F * (1 - u)); for (int i = 0; i < 16; i++) { double w = i * TAU / 16; Vec3 d = new Vec3(Math.cos(w), .18 + .3 * h(i, 21), Math.sin(w)); tongue(glow, a.add(0, .3, 0).add(d.scale(R * .7 * outCubic(u * 1.5F))), d, Y, R * .5, .9F, t + i, .05F + .6F * u, 1 - u); } }
		crown(c, R * .82, 13, 2.5, .26, .55, outCubic((t - 2) / 4F) * (1 - smooth((t - 18) / 12F)), fade, 7, glow, solid);
		for (int i = 0; i < 8; i++) { double w = i * TAU / 8 + .3; pillar(c.add(Math.cos(w) * R * .58, 0, Math.sin(w) * R * .58), t - 1 - 3 * h(i, 5), 18, 3.4F + 2 * h(i, 6), .75F, i * 11, glow); }
		for (int i = 0; i < 24; i++) { double w = h(i, 11) * TAU; float v = .16F + .24F * h(i, 12), y = t * (.42F * h(i, 13) + .12F) - t * t * .018F; if (y < -.2F) continue; box(solid, a.add(Math.cos(w) * v * t * 1.3, y, Math.sin(w) * v * t * 1.3), .05F + .08F * h(i, 14), .05F, .06F, 0x3A2024, fade); }
	}

	// ================================================================ 용아 폭풍: 땅속의 용이 입을 벌렸다가 다묾
	private static void sigil(Vec3 c, float R, float t, float al, List<float[]> glow) {   // 바닥: 제 꼬리를 문 용 + 룬
		if (al <= .01F) return; double sp = t * .025;
		gradRing(glow, c, X, Z, 0, R, CRIMSON, .22F * al, .05F * al, 40); annulus(glow, c, X, Z, R * .97F, R, GOLD, .85F * al, 60); annulus(glow, c, X, Z, R * .56F, R * .575F, EMBER, .7F * al, 44);
		final int N = 40; for (int j = 0; j < N; j++) {   // 몸통이 점점 굵어지는 용의 고리
			double u = j / (double) N, a0 = sp + u * TAU * .94, a1 = sp + (u + 1.0 / N) * TAU * .94, w = R * (.02 + .075 * Math.pow(u, .6)), r = R * .78; Vec3 d0 = new Vec3(Math.cos(a0), 0, Math.sin(a0)), d1 = new Vec3(Math.cos(a1), 0, Math.sin(a1)); quad(glow, c.add(d0.scale(r - w)), c.add(d0.scale(r + w)), c.add(d1.scale(r + w)), c.add(d1.scale(r - w)), mix(CRIMSON, EMBER, (float) u), .3F * al, .85F * al, .85F * al, .3F * al);
			if (j % 2 == 0) quad(glow, c.add(d0.scale(r + w)), c.add(d1.scale(r + w)), c.add(d0.scale(r + w * 2.1)), c.add(d0.scale(r + w * 2.1)), GOLD, .9F * al);
		}
		double ha = sp + TAU * .945; Vec3 d = new Vec3(Math.cos(ha), 0, Math.sin(ha)), g = new Vec3(-d.z, 0, d.x), hc = c.add(d.scale(R * .78)); quad(glow, hc.add(d.scale(R * .12)), hc.subtract(d.scale(R * .12)), hc.subtract(d.scale(R * .05)).add(g.scale(R * .26)), hc.add(d.scale(R * .05)).add(g.scale(R * .26)), GOLD, .95F * al); for (int i = -1; i <= 1; i += 2) flat(glow, hc.add(d.scale(i * R * .08)), hc.add(d.scale(i * R * .19)).subtract(g.scale(R * .17)), R * .035F, HOT, al);
		for (int i = 0; i < 14; i++) { double a = i * TAU / 14 - sp * 1.6; Vec3 e = new Vec3(Math.cos(a), 0, Math.sin(a)), f = new Vec3(-e.z, 0, e.x), m = c.add(e.scale(R * .46)); int k = i % 3; flat(glow, m.subtract(e.scale(R * .05)), m.add(e.scale(R * .05)), R * .018F, GOLD, .9F * al); flat(glow, m.add(e.scale(R * (.05 - k * .04))), m.add(e.scale(R * (.01 - k * .02))).add(f.scale(R * .05)), R * .016F, GOLD, .9F * al); if (k > 0) flat(glow, m.subtract(e.scale(R * .03)), m.add(f.scale(-R * .045)), R * .016F, GOLD, .9F * al); }
	}
	private static void fangs(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float bite = t - DragonArts.BITE, out = 1 - smooth((bite - 7) / 11F); Vec3 c = a.add(0, .06, 0);
		sigil(c, s.size * 1.08F * outCubic(t / 7F), t, Math.min(1, t / 4F) * out, glow);
		for (int k = 0; k < 3; k++) {
			float x = t - DragonArts.FANG_T[k] + 2; if (x < 0) continue; float up = outCubic(x / 4F), close = bite < -4 ? 0 : smooth((bite + 4) / 5F); int n = 7 + k * 5; double r = 2.6 * (k + 1), len = 2.4 + k * .9;
			for (int i = 0; i < n; i++) {
				double w = (i + k * .5) * TAU / n; Vec3 d = new Vec3(Math.cos(w), 0, Math.sin(w)), e = new Vec3(-d.z, 0, d.x); boolean tusk = i % 3 == 0; double L = len * (tusk ? 1.2 : .72 + .2 * h(i, k)) * up; Vec3 b = c.add(d.scale(r)).add(0, -.35 - (1 - out) * 2.8, 0);
				Vec3 dr = Y.add(d.scale(.4 - close * .8)), bend = d.scale(-.4 - close * .5); float al = Math.min(1, out * 1.6F); horn(solid, b, dr, bend, L, (tusk ? .5 : .34) + k * .07, 0x7A4A30, 0xFFF6E0, al, 5);
				horn(solid, b, e.scale(.55).add(Y.scale(.5)), Vec3.ZERO, .95 * up, .3, 0x5A0E18, 0xA8242C, al, 1); horn(solid, b, e.scale(-.55).add(Y.scale(.5)), Vec3.ZERO, .95 * up, .3, 0x5A0E18, 0xA8242C, al, 1);   // 잇몸
				if (x < 8 && i % 2 == 0) tongue(glow, b.add(0, .4, 0), Y.add(d.scale(.3)), e, L * 1.5 + .4, .8F, t + i, .1F + x * .06F, 1 - x / 8);
				strip(glow, b.add(0, .3, 0), b.add(d.scale(.1)).add(0, L * .5, 0), .16F, .02F, EMBER, .55F * out * (1 - close), 0);
			}
		}
		if (bite > -15) {   // 땅을 뚫고 솟는 거대한 머리: 크게 벌리고 올라와 한입에 다묾
			float rise = outCubic((bite + 15) / 11F), jaw = bite < 0 ? smooth((bite + 14) / 8F) : 1 - smooth(bite / 2.5F), k = 4.1F; Fr hd = Fr.yaw(a.add(0, -10 + 8.6 * rise - (1 - out) * 9, 0), (float) s.b.x + 90).pitch(-1.42); float al = Math.min(1, out * 1.5F);
			head(hd, k, Math.max(.03F, jaw * 1.25F), al, t, glow, solid);
			for (int i = 0; i < 12; i++) { double w = i * TAU / 12 + t * .05; Vec3 d = new Vec3(Math.cos(w), 0, Math.sin(w)); tongue(glow, a.add(d.scale(2.9)), Y.add(d.scale(.5)), new Vec3(-d.z, 0, d.x), 4.5 * rise, 1.4F, t * .5F + i * 2, .2F, .65F * al); }
		}
		if (bite >= 0) { float u = bite / 12F; puff(glow, a.add(0, 6, 0), 2.2F, HOT, 1 - smooth(u * 2F)); for (int i = 0; i < 20; i++) { double w = i * TAU / 20; double z = 3 + bite * .7; Vec3 d = new Vec3(Math.cos(w), .35 + .5 * h(i, 8), Math.sin(w)); tongue(glow, a.add(0, 1.6, 0).add(d.scale(z)), d, Y, 2.8, .5F, t + i, .1F + u * .6F, 1 - smooth(u)); } }
	}

	// ================================================================ 용제 강림
	private static void descent(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float R = s.size, x = t - DragonArts.HIT, end = 1 - smooth((t - DragonArts.DESCENT + 24) / 24F); Vec3 c = a.add(0, .08, 0);
		sigil(c, R * outCubic(t / 14F), t * (1 + smooth((t - 60) / 40F)), Math.min(1, t / 6F) * (x < 0 ? 1 : 1 - smooth(x / 14F)), glow);
		if (t < DragonArts.RISE + 12) {   // 땅이 열리며 불길이 솟음
			float u = smooth(t / DragonArts.RISE), o = 1 - smooth((t - DragonArts.RISE) / 12F); strip(glow, a, a.add(0, 30 * u, 0), 1.6F * o, .5F * o, HOT, 1, .1F);
			for (int i = 0; i < 9; i++) { double w = i * TAU / 9 + t * .12; Vec3 d = new Vec3(Math.cos(w), 0, Math.sin(w)); tongue(glow, a.add(d.scale(1.6 + 1.4 * u)), Y.add(d.scale(-.12)), new Vec3(-d.z, 0, d.x), 15 * u * (.6 + .6 * h(i, 3)), 2.4F, t * .5F + i, .15F, .8F * o); }
			for (int i = 0; i < 24; i++) { float q = (t * .05F + h(i, 1)) % 1; double w = h(i, 2) * TAU + q * 2, r = R * .95 * (1 - q); Vec3 p = a.add(Math.cos(w) * r, .3 + q * 2.5, Math.sin(w) * r); strip(glow, p, p.add(Math.cos(w) * .8, -.2, Math.sin(w) * .8), .16F, .02F, heat(1 - q), .9F * o * q, 0); }
		}
		if (t > DragonArts.RISE - 4 && x < 26) {
			float jaw = t > DragonArts.DIVE - 6 ? smooth((t - DragonArts.DIVE + 6) / 8F) : .2F + .18F * Mth.sin(t * .22F); final float ft = t;
			dragon(i -> a.add(DragonArts.head(ft - i * .56)), 46, 1.85F, jaw, 1, t, glow, solid);
			for (int i = 0; i < 22; i++) { float lag = i * 1.2F + (t * .7F) % 1.2F; if (t - lag - 1 < DragonArts.RISE) break; Vec3 p = a.add(DragonArts.head(t - lag)), b = a.add(DragonArts.head(t - lag - 1)); float z = lag / 27F; Vec3 off = new Vec3((h(i, 3) - .5) * 2.6, (h(i, 4) - .5) * 2.6, (h(i, 5) - .5) * 2.6); tongue(glow, p.add(off), b.subtract(p).add(0, .15, 0), Y, 3.4, 1.0F, t * .5F + i, .1F + z * .7F, .7F * (1 - z)); }   // 몸을 따라 흐르는 용염
			if (t > DragonArts.DIVE && x < 0) { Vec3 p = a.add(DragonArts.head(t)), v = p.subtract(a.add(DragonArts.head(t - 1))); puff(glow, p, 2.6F, HOT, .8F); for (int i = 0; i < 12; i++) { double w = i * TAU / 12 + t * .4; Fr f = Fr.of(p, v.scale(-1)); tongue(glow, f.at(Math.cos(w) * 1.9, Math.sin(w) * 1.9, -1), f.f.add(f.r.scale(Math.cos(w) * .35)).add(f.u.scale(Math.sin(w) * .35)), f.r, 7, 1.6F, t + i, .1F, .85F); } }
			if (x < 0 && t > DragonArts.RISE + 8) for (int k = 0; k < 4; k++) for (int j = 0; j < 14; j++) {   // 땅 위 불 소용돌이
				double w = k * TAU / 4 + t * .17 + j * .17, w1 = w + .17, r = R * (.95 - j * .04), r1 = r - R * .04; Vec3 p = a.add(Math.cos(w) * r, .25 + j * .2, Math.sin(w) * r), q = a.add(Math.cos(w1) * r1, .45 + j * .2, Math.sin(w1) * r1); float al = .7F * (1 - j / 14F), wd = 1.1F * (1 - j / 15F); strip(glow, q, p, wd, wd, heat(.75F - j * .04F), al * .8F, al * .8F); strip(glow, q, p, wd * .35F, wd * .35F, heat(.3F), al, al); }
		}
		if (x < 0) return;
		// 내리꽂힘: 터지는 불의 돔 → 왕관처럼 솟는 뿔 → 불기둥 숲 → 갈라진 땅
		cracks(c, R * 1.25F, 18, x, end, 21, glow, solid);
		if (x < 22) { float u = x / 22F, r = R * .95F * outCubic(u * 1.8F), al = 1 - smooth(u); puff(glow, a.add(0, 3, 0), r * .7F, HOT, 1 - smooth(u * 1.6F)); dome(a, r, CRIMSON, .6F * al, glow); dome(a, r * .78F, EMBER, .5F * al, glow); dome(a, r * .5F, GOLD, .6F * al, glow);
			strip(glow, a, a.add(0, 40, 0), 5F * (1 - u), 1.5F * (1 - u), EMBER, .7F * al, .05F); strip(glow, a, a.add(0, 40, 0), 1.8F * (1 - u), .6F * (1 - u), HOT, al, .1F);
			for (int i = 0; i < 20; i++) { double w = i * TAU / 20; Vec3 d = new Vec3(Math.cos(w), .25 + .7 * h(i, 17), Math.sin(w)).normalize(); tongue(glow, a.add(d.scale(r * .75)).add(0, .5, 0), d, Y, R * .55, 1.7F, x * .6F + i, .1F + u * .6F, .9F * al); } }
		for (int i = 0; i < 4; i++) { float q = x - i * 3; if (q < 0) continue; float r = R * (1.35F + i * .12F) * outCubic(q / 13F), al = 1 - smooth(q / 17F); gradRing(glow, c.add(0, .1 + i * .3, 0), X, Z, r * .74F, r, i % 2 == 0 ? GOLD : CRIMSON, 0, .8F * al, 56); }
		float gone = 1 - smooth((x - 38) / 16F); crown(c, R * .5, 12, 5.5, .55, .35, outCubic((x - 2) / 5F) * gone, end, 41, glow, solid); crown(c, R * .85, 20, 4, .45, .7, outCubic((x - 5) / 5F) * gone, end, 47, glow, solid);
		for (int i = 0; i < 20; i++) { float ring = i < 7 ? .35F : i < 13 ? .68F : 1F; double w = i * 2.4 + h(i, 7); pillar(c.add(Math.cos(w) * R * ring, 0, Math.sin(w) * R * ring), x - ring * 7 - 14 * h(i, 9) * (i % 2), 24, 6 + 5 * h(i, 10), 1.5F, i * 13 + 5, glow); }
		for (int i = 0; i < 40; i++) { double w = h(i, 31) * TAU; float v = .25F + .42F * h(i, 32), y = x * (.75F * h(i, 33) + .25F) - x * x * .02F; if (y < -.3F) continue; Vec3 p = a.add(Math.cos(w) * v * x, y, Math.sin(w) * v * x); box(solid, p, .16F + .22F * h(i, 34), .15F, .18F, 0x1E1216, end); if (i % 2 == 0) tongue(glow, p, new Vec3(-Math.cos(w), .3 - y * .05, -Math.sin(w)), Y, 1.4, .4F, x + i, .3F, .7F * end); }
	}
	private static void dome(Vec3 c, float r, int col, float al, List<float[]> glow) {
		int N = 20, M = 5; for (int j = 0; j < M; j++) { double e0 = j * Math.PI / 2 / M, e1 = (j + 1) * Math.PI / 2 / M; for (int i = 0; i < N; i++) { double a0 = i * TAU / N, a1 = (i + 1) * TAU / N; float k = al * (1 - j / (float) M * .8F); quad(glow, sp(c, r, a0, e0), sp(c, r, a1, e0), sp(c, r, a1, e1), sp(c, r, a0, e1), col, k, k, k * .8F, k * .8F); } }
	}
	private static Vec3 sp(Vec3 c, double r, double a, double e) { return c.add(Math.cos(a) * Math.cos(e) * r, Math.sin(e) * r, Math.sin(a) * Math.cos(e) * r); }

	// ================================================================ R 화룡 질주
	private static void rush(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		final double v = DragonArts.RUSH_V, L = s.b.length(); float end = (float) (L / v), x = t - end, out = 1 - smooth((t - s.life + 12) / 12F); final int n = 30; Vec3 foot = a.add(0, -1.2, 0);
		if (t < 16) { cracks(foot, 3.2F, 9, t, 1 - smooth((t - 8) / 8F), 71, glow, solid); for (int i = 0; i < 9; i++) { double w = i * TAU / 9; Vec3 d = new Vec3(Math.cos(w), 0, Math.sin(w)); tongue(glow, foot.add(d.scale(1.3 + t * .06)), Y.add(d.scale(.5)), new Vec3(-d.z, 0, d.x), 2.6 * outCubic(t / 4F), .6F, t * .6F + i, .1F + t * .03F, .8F * (1 - smooth((t - 4) / 12F))); } }   // 땅이 갈라지며 솟음
		if (t * v - n * .5 < L + 7) {
			final double hd = t * v; dragon(i -> a.add(DragonArts.rush(s.b, hd - i * .5)), n, .95F, x < 0 ? .75F + .2F * Mth.sin(t * .9F) : .3F, 1, t, glow, solid);
			if (x < 0 && t > 1) { Vec3 p = a.add(DragonArts.rush(s.b, hd)); Fr f = Fr.of(p, DragonArts.rush(s.b, hd - 1).subtract(DragonArts.rush(s.b, hd))); for (int i = 0; i < 8; i++) { double w = i * TAU / 8 + t * .5; tongue(glow, f.at(Math.cos(w) * 1.0, Math.sin(w) * 1.0, -.6), f.f.add(f.r.scale(Math.cos(w) * .3)).add(f.u.scale(Math.sin(w) * .3)), f.r, 3.6, .8F, t + i, .12F, .75F); } }
		}
		for (int i = 0; i * 1.15 < L; i++) {   // 지나간 자리에 남는 불길
			double z = i * 1.15 + h(i, 73) * .8; float q = t - (float) (z / v) - 2; if (q < 0) continue; Vec3 p = a.add(DragonArts.rush(s.b, Math.min(z, L))).add((h(i, 74) - .5) * 1.7, -1.25, (h(i, 75) - .5) * 1.7); float fl = .75F * Math.min(1, q / 3F) * out * (.7F + .3F * Mth.sin(t * .4F + i));
			tongue(glow, p, Y, i % 2 == 0 ? X : Z, (1.1 + .9 * h(i, 76)) * (q < 8 ? 1.5 - q / 16 : 1), .5F, t * .45F + i * 2, .15F + Math.min(.5F, q * .012F), fl); if (i % 2 == 0) { Vec3 w = a.add(DragonArts.rush(s.b, Math.min(z + 1.6, L))).add(0, -1.22, 0); flat(glow, p.add(0, .03, 0), w, .22F, EMBER, .5F * out); }
		}
		if (x < 0) return;
		Vec3 c = a.add(s.b).add(0, -1.2, 0); cracks(c, 6, 11, x, out, 77, glow, solid); crown(c, 3.4, 11, 2.6, .28, .6, outCubic(x / 4F) * (1 - smooth((x - 22) / 12F)), out, 79, glow, solid);
		if (x < 16) { float u = x / 16F; dome(c, 5.5F * outCubic(u * 1.7F), EMBER, .5F * (1 - u), glow); puff(glow, c.add(0, 1.4, 0), 2.6F, HOT, 1 - smooth(u * 1.8F)); for (int i = 0; i < 14; i++) { double w = i * TAU / 14; Vec3 d = new Vec3(Math.cos(w), .4 + .5 * h(i, 81), Math.sin(w)).normalize(); tongue(glow, c.add(0, .4, 0).add(d.scale(4 * outCubic(u * 1.5F))), d, Y, 2.8, .8F, t + i, .1F + u * .6F, .9F * (1 - smooth(u))); } }
		for (int i = 0; i < 5; i++) { double w = i * TAU / 5; pillar(c.add(Math.cos(w) * 2.6, 0, Math.sin(w) * 2.6), x - 1 - 3 * h(i, 82), 18, 4.2F, .9F, i * 7 + 3, glow); }
	}

	// ================================================================ G 역린: 몸을 두른 비늘이 버티다가 터져 나감
	private static void scales(Fx1 s, Vec3 cam, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (e == null) return;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), x = t - DragonArts.GUARD; boolean own = e == mc.player && mc.options.getCameraType().isFirstPerson(); Vec3 c = e.getPosition(pt).subtract(cam).add(0, 1.0, 0), g = c.add(0, -.93, 0);
		final int ROW = 5; float pulse = .5F + .5F * Mth.sin(t * .55F), fade = x < 0 ? 1 : 1 - smooth((x - 6) / 14F);
		for (int r = 0; r < ROW; r++) { int N = 7 + (r < 3 ? r * 2 : (ROW - 1 - r) * 3 + 2); double el = -.5 + r * .46;
			if (own && x < 0 && r > 0 && r < 4) continue;   // 1인칭: 눈앞은 비워 둠
			for (int i = 0; i < N; i++) {
				float in = outCubic((t - r * 1.2F - h(i, r + 90) * 3) / 5F); if (in <= 0) continue;
				double an = (i + r % 2 * .5) * TAU / N + t * .018 * (r % 2 == 0 ? 1 : -1), fly = x < 0 ? (1 - in) * 2.2 : x * (.42 + .25 * h(i, r + 95)), R = s.size + fly; Vec3 d = new Vec3(Math.cos(an) * Math.cos(el), Math.sin(el), Math.sin(an) * Math.cos(el)), sd = new Vec3(-Math.sin(an), 0, Math.cos(an)), up = sd.cross(d).scale(-1);
				if (up.y < 0) up = up.scale(-1); Vec3 p = c.add(d.scale(R)); double W = .46, H = .72; if (x > 0) { double q = x * .35 + i; up = up.scale(Math.cos(q)).add(d.scale(Math.sin(q))); }
				Vec3 top = p.add(up.scale(H * .75)).subtract(d.scale(.14)), bot = p.subtract(up.scale(H)).add(d.scale(.16)), lf = p.add(sd.scale(W)).subtract(d.scale(.05)), rt = p.subtract(sd.scale(W)).subtract(d.scale(.05)), mid = p.add(d.scale(.14)); float al = in * fade;   // 가운데가 솟은 마름모 비늘
				quad(solid, top, lf, mid, top, 0x4A1E26, al); quad(solid, lf, bot, mid, lf, 0x2A1218, al); quad(solid, bot, rt, mid, bot, 0x1E0C12, al); quad(solid, rt, top, mid, rt, 0x38161E, al);
				float li = al * (x < 0 ? .45F + .4F * pulse : 1); strip(glow, lf, bot, .05F, .07F, GOLD, li, li); strip(glow, rt, bot, .05F, .07F, GOLD, li, li); strip(glow, mid, bot, .03F, .05F, EMBER, li, li);
				if (x > 0) tongue(glow, p, d.scale(-1), up, 1.5, .28F, t + i, .15F, .7F * al);
			}
		}
		if (x < 0) { float in = Math.min(1, t / 5F); annulus(glow, g, X, Z, s.size * .96F, s.size * 1.05F, GOLD, .7F * in, 44); gradRing(glow, g, X, Z, 0, s.size, CRIMSON, .05F, .3F * in, 36); for (int i = 0; i < 8; i++) { double w = i * TAU / 8 + t * .06; Vec3 d = new Vec3(Math.cos(w), 0, Math.sin(w)); if (!own) tongue(glow, g.add(d.scale(s.size)), Y, new Vec3(-d.z, 0, d.x), 1.1 + .4 * pulse, .35F, t * .5F + i, .3F, .6F * in); } return; }
		float u = x / 16F; if (u < 1) { dome(g, 7F * outCubic(u * 1.5F), GOLD, .3F * (1 - u), glow); if (!own) puff(glow, c, 2.2F, HOT, .9F * (1 - smooth(u * 2.4F))); }
		for (int i = 0; i < 2; i++) { float q = x - i * 3; if (q < 0) continue; float r = 7.5F * outCubic(q / 11F); gradRing(glow, g.add(0, .05 + i * .05, 0), X, Z, r * .7F, r, i == 0 ? GOLD : CRIMSON, 0, .8F * (1 - smooth(q / 15F)), 44); }
		cracks(g, 5.5F, 9, x, fade, 97, glow, solid); crown(g, 3.2, 12, 1.9, .2, .8, outCubic(x / 3F) * (1 - smooth((x - 9) / 9F)), fade, 99, glow, solid);
	}

	// ================================================================ V
	private static void twins(Fx1 s, Vec3 cam, float now, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (e == null) return;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), al = Math.min(1, Math.min(t / 10F, (s.life - t) / 10F)); Vec3 feet = e.getPosition(pt).subtract(cam); int n = Math.max(1, (int) s.b.x);
		for (int k = 0; k < n; k++) { final int fk = k; float fire = ((t + k * 6) % 14) / 14F; dragon(i -> DragonArts.orbit(feet, now - i * .95, fk, n), 15, .3F, fire > .8F || fire < .12F ? .9F : .12F, al, t + k * 9, glow, solid); }
	}
	private static void bolt(Fx1 s, Vec3 a, Vec3 b, float t, List<float[]> glow, List<float[]> solid) {
		float fly = s.flags; if (t < fly) { Vec3 d = b.subtract(a), p = a.add(d.scale(t / fly)), n = d.normalize().scale(-1); Fr f = Fr.of(p, n); puff(glow, p, .42F, HOT, 1); for (int i = 0; i < 4; i++) { double w = i * TAU / 4 + t * .9; tongue(glow, f.at(Math.cos(w) * .16, Math.sin(w) * .16, -.1), f.f.add(f.r.scale(Math.cos(w) * .2)), f.u, Math.min(2.4, .6 + t * 1.6), .5F, t + i, .1F, .9F); } return; }
		float x = (t - fly) / 10F; dome(b.add(0, -.6, 0), 1.9F * outCubic(x * 1.6F), s.color, .6F * (1 - x), glow); puff(glow, b, .9F, HOT, 1 - smooth(x * 1.6F)); for (int i = 0; i < 9; i++) { Vec3 d = new Vec3(h(i, 1) - .5, h(i, 2) - .15, h(i, 3) - .5).normalize(); tongue(glow, b.add(d.scale(.4 + x * 1.2)), d, Y, 1.3, .35F, t + i, .1F + x * .6F, 1 - x); }
	}
	private static void roar(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		if (s.flags == 1) {   // 각성: 몸에서 터져 나가는 고리와 불길
			for (int i = 0; i < 3; i++) { float x = t - i * 3; if (x < 0) continue; float r = s.size * outCubic(x / 12F), al = 1 - smooth(x / 15F); dome(a.add(0, -1.3, 0), r, i == 1 ? GOLD : CRIMSON, .2F * al, glow); gradRing(glow, a.add(0, -1.2 + i * .1, 0), X, Z, r * .75F, r * 1.15F, i == 1 ? GOLD : EMBER, 0, .8F * al, 40); }
			float al = 1 - smooth((t - 8) / 14F); for (int i = 0; i < 14; i++) { double w = i * TAU / 14 + t * .1; Vec3 d = new Vec3(Math.cos(w), 0, Math.sin(w)); tongue(glow, a.add(0, -1.3, 0).add(d.scale(.8 + t * .07)), Y.add(d.scale(.25)), new Vec3(-d.z, 0, d.x), 3.4 * outCubic(t / 5F) * (.6 + .5 * h(i, 3)), .6F, t * .6F + i * 2, .1F + t * .02F, .8F * al); }
			return;
		}
		Fr q = Fr.yaw(a, (float) s.b.x); float in = outCubic(t / 6F), out = 1 - smooth((t - 29) / 11F), jaw = smooth((t - 4) / 4F) * out;
		float shake = t > 7 && t < 28 ? .06F * Mth.sin(t * 5.1F) : 0; Fr hd = q.move(shake, 2.5 + shake, .8 + in * 2.6).pitch(.12); float al = Math.min(1, out * 1.3F) * in;
		Vec3 from = q.at(0, -1.0, .5), to = hd.at(0, -.1, -1.2);   // 등에서 솟아 휘어 오르는 불의 목
		for (int i = 0; i < 6; i++) {
			double u = i / 5.0; Vec3 p = from.lerp(to, u).add(0, Math.sin(u * Math.PI) * .7, 0).add(q.r.scale(Math.sin(u * Math.PI) * .5)), nx = from.lerp(to, u + .1).add(0, Math.sin((u + .1) * Math.PI) * .7, 0); Fr n = Fr.of(p, nx.subtract(p)); if (p.lengthSqr() < 5) continue; double r = .25 + .6 * u; float f = al * (float) (.1 + .9 * u * u);
			loft(solid, n, new double[][]{{-.1, r * 1.05, -r, r}, {.75, r * .9, -r * .85, r * .85}}, 1, 0x3A2028, SCALE, BELLY, f); horn(solid, n.at(0, r, .2), n.u.subtract(n.f), n.f.scale(-.4), .5 + r * .7, .16, 0x3A1A20, HORN, f, 2);
			for (int j = -1; j <= 1; j += 2) tongue(glow, n.at(j * r * .8, 0, 0), Y.add(n.r.scale(j * .8)), n.f, 1.5 + u, .7F, t * .4F + i + j, .35F, .5F * al);
		}
		head(hd, 1.75F * (.5F + .5F * in), jaw, al, t, glow, solid);
		for (int k = 0; k < 3; k++) for (int j = 0; j < 3; j++) {   // 앞으로 밀려가는 소리 고리
			float x = t - 8 - k * 8 - j * 1.6F; if (x < 0 || x > 13) continue; float z = 2 + s.size * outCubic(x / 13F), r = 1 + z * .5F, f = (1 - x / 13F) * (k == 2 ? 1 : .7F); Fr w = hd.move(0, -.8, z + 1.5); gradRing(glow, w.c, w.r, w.u, r * .8F, r, j == 0 ? HOT : j == 1 ? GOLD : CRIMSON, 0, .7F * f, 36);
			if (j == 0) for (int i = 0; i < 12; i++) { double g = i * TAU / 12 + k; tongue(glow, w.at(Math.cos(g) * r, Math.sin(g) * r, 0), w.f.scale(-1), w.r, 3.6, .6F, t + i, .25F, .75F * f); }
		}
	}
}
