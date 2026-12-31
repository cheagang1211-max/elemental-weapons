package com.elementalweapons.client.fx;

import static com.elementalweapons.client.fx.ChronoFx.*;
import static com.elementalweapons.client.fx.SkillVfx.*;
import static com.elementalweapons.client.fx.SpaceFx.*;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.skill.AeonArts;
import com.elementalweapons.spell.CombatFxNet;

/** 시공술사 연출: 시간술사의 시계판·바늘·톱니와 공간술사의 균열·입방체·문을 하나로 엮음 */
public final class AeonFx {
	private AeonFx() {}

	private record Fx1(int kind, Vec3 a, Vec3 b, float size, int color, float life, int flags, long born) {}
	private static final List<Fx1> LIVE = new ArrayList<>();
	private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
	private static final int TEAL = AeonArts.TEAL, GOLD = 0xFFC24A, IVORY = 0xFFF1D2, MINT = AeonArts.MINT, VIOLET = AeonArts.VIOLET, WHITE = 0xF6F2FF, DEEP = 0x140E3C, VOID = 0x080518, PINK = 0xF0A0FF, BRASS = 0xC8923A, SHINE = 0xFFF0B8;
	private static final double TAU = Math.PI * 2;

	static void receive(CombatFxNet.Vfx v, long now) {
		if (LIVE.size() > 260) LIVE.remove(0);
		Vec3 b = new Vec3(v.bx(), v.by(), v.bz()); if (v.kind() == AeonArts.LEAP && v.color() == AeonArts.GOLD) LIVE.removeIf(s -> s.kind == AeonArts.MARK && s.a.distanceToSqr(b) < 9);   // 되돌아왔으면 닻을 지움
		LIVE.add(new Fx1(v.kind(), new Vec3(v.ax(), v.ay(), v.az()), b, v.size(), v.color(), Math.max(1, v.life()), v.flags(), now + v.delay()));
	}
	static void clear() { LIVE.clear(); }
	static void tick(Minecraft mc, long now) { LIVE.removeIf(s -> now > s.born + s.life + 1 || now < s.born - 200); }

	static void render(Vec3 cam, float now, List<float[]> glow, List<float[]> solid) {
		for (Fx1 s : LIVE) {
			float t = now - s.born; if (t < 0 || t > s.life) continue;
			Vec3 a = s.a.subtract(cam);
			switch (s.kind) {
				case AeonArts.RIFT -> rift(s, a, t, glow, solid);
				case AeonArts.BURST -> burst(s, a, t, glow, solid);
				case AeonArts.LEAP -> leap(s, a, s.b.subtract(cam), t, glow, solid);
				case AeonArts.MARK -> mark(s, a, t, glow, solid);
				case AeonArts.FIELD -> field(s, a, t, glow, solid);
				case AeonArts.ETERNITY -> eternity(s, a, t, glow, solid);
				case AeonArts.SELVES -> selves(s, cam, now, t, glow, solid);
				case AeonArts.GATE -> gate(a, s.b, s.size, t, s.life, s.color, glow, solid);
				case AeonArts.NEEDLE -> needle(s, a, s.b.subtract(cam), t, glow, solid);
				case AeonArts.RECUR -> recur(s, a, t, glow, solid);
				case AeonArts.CHIME -> chime(s, cam, t, glow, solid);
				case AeonArts.END -> end(s, a, t, glow, solid);
				default -> { }
			}
		}
	}

	/** 궁극기 동안 3인칭 카메라가 물러나는 거리 */
	public static float zoom(int me, float now) {
		for (Fx1 s : LIVE) if (s.kind == AeonArts.END && (int) s.b.y == me) {
			float t = now - s.born, u = Mth.clamp(Math.min(t / 26F, (AeonArts.DUR - 8 - t) / 20F), 0, 1);
			if (u > 0) return 11 * u * u * (3 - 2 * u);
		}
		return 0;
	}
	/** 화면 덮개 (궁극기): [검정, 하양] 0~1 */
	public static float[] veil(Vec3 cam, float now) {
		for (Fx1 s : LIVE) if (s.kind == AeonArts.END && s.a.distanceToSqr(cam) < 50 * 50) {
			float t = now - s.born, f = AeonArts.FOLD, b = AeonArts.BREAK; if (t < f || t > b + 12) continue;
			return t < b ? new float[]{.55F * smooth((t - f) / (b - f)), 0} : new float[]{0, .8F * (1 - outCubic((t - b) / 12F))};
		}
		return null;
	}

	// ================================================================ 도구
	/** 방향 d를 바라보는 세운 시계판 자리 */
	private static Pl facing(Vec3 c, Vec3 d) { Vec3 n = d.lengthSqr() < 1e-8 ? Z : d.normalize(), u = Y.cross(n); u = u.lengthSqr() < 1e-5 ? X : u.normalize(); return new Pl(c, u, n.cross(u), n); }
	/** 가벼운 시계판: 고리 둘 · 눈금 열둘 · 숫자(선택) · 바늘 둘 */
	private static void clock(List<float[]> glow, Pl p, double r, double turn, int col, float al, boolean num) {
		if (al <= .01F) return; int pale = mix(col, 0xFFFFFF, .6F);
		ring(glow, p, r * .95, r, 0, pale, al, 36); ring(glow, p, r * .60, r * .625, 0, col, .8F * al, 28); ring(glow, p, r * .2, r * .97, -.005, col, 0, .22F * al, 0, TAU, 28);
		for (int i = 0; i < 12; i++) { if (num) roman(glow, p, i, i * TAU / 12, r * .76, r * .17, .01, pale, al); ray(glow, p, i * TAU / 12, r * (num ? .87 : .78), r * .95, r * .03, r * .03, .005, pale, al, al); }
		ray(glow, p, turn, -r * .12, r * .82, r * .06, r * .012, .02, IVORY, al, al); ray(glow, p, turn / 12 + 2, -r * .1, r * .5, r * .08, r * .015, .02, GOLD, al, al);
	}
	private static int hue(int i) { return switch (i & 3) { case 0 -> TEAL; case 1 -> GOLD; case 2 -> VIOLET; default -> MINT; }; }
	private static void rays(List<float[]> glow, Vec3 c, int n, double len, float w, int seed, float al) { for (int i = 0; i < n; i++) { double a = i * TAU / n + h(i, seed), e = (h(i, seed + 1) - .5) * 2.6; glowLine(glow, c, c.add(Math.cos(a) * Math.cos(e) * len, Math.sin(e) * len, Math.sin(a) * Math.cos(e) * len), w, hue(i), al, true, false); } }
	/** 사방으로 튀는 톱니바퀴와 숫자 */
	private static void debris(Vec3 c, float x, float life, double R, int gears, int nums, int seed, List<float[]> glow, List<float[]> solid) {
		float u = x / life, al = 1 - smooth((u - .5F) / .5F); if (al <= .01F) return;
		for (int i = 0; i < gears + nums; i++) {
			double a = h(i, seed) * TAU, e = (h(i, seed + 1) - .35) * 2, d = R * (.3 + .9 * h(i, seed + 2)) * outCubic(u * 1.2F); Vec3 p = c.add(Math.cos(a) * Math.cos(e) * d, Math.sin(e) * d - x * x * .005, Math.sin(a) * Math.cos(e) * d);
			if (i < gears) gear(solid, new Pl(p, X, Y, Z).tilt(i + x * .13).spin(x * .1 + i), R * (.05 + .05 * h(i, seed + 3)), 8, R * .014, R * .02, 4, i % 3 == 0 ? 0x9AA6D8 : BRASS, SHINE, al);
			else roman(glow, Pl.board(p).spin(x * .05 * (i % 2 == 0 ? 1 : -1)), i % 12, 0, 0, R * .13, .02, i % 2 == 0 ? GOLD : TEAL, al);
		}
	}

	// ================================================================ 시공 절단: 시계가 박힌 틈
	private static void rift(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float len = s.size, u = t / s.life, al = 1 - smooth((u - .3F) / .6F); Fr q = Fr.look(a, (float) s.b.x, (float) s.b.y).roll(Math.toRadians(s.b.z));
		cut(a, q, len, Math.min(t, 15 * u), 15, s.color, glow, solid);
		Pl p = new Pl(a, q.r(), q.u(), q.f().scale(-1)); double r = len * .30 * outCubic(t / 4F);
		// 베인 자리에 맞춰 돌아가는 시계 조각 (절반은 이미 지워짐)
		double from = -.9 + u * 2.4; ring(glow, p, r * .93, r, -.03, mix(s.color, 0xFFFFFF, .5F), .9F * al, .9F * al, from, from + 4.2, 22); ring(glow, p, r * 1.12, r * 1.15, -.03, GOLD, .7F * al, .1F * al, from + 2, from + 5.4, 20);
		for (int i = 0; i < 12; i++) if (h(i, 7) > .35F) { ray(glow, p, i * TAU / 12, r * .8, r * .93, len * .012, len * .012, -.03, WHITE, .9F * al, .9F * al); if (i % 2 == 0) roman(glow, p, i, i * TAU / 12, r * 1.3, len * .06, -.03, GOLD, .9F * al); }
		ray(glow, p, -1.8 + 3.6 * outCubic(t / 6F), -r * .1, r * .9, len * .022, .005, -.05, IVORY, al, al);
	}

	// ================================================================ ① 시공 파열: 여섯 면이 시계판인 입방체
	private static void burst(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float H = s.size, C = AeonArts.BREAK0; Fr q = Fr.look(a, (float) s.b.x, 0);
		if (t < C) {
			float in = outCubic(t / 7F), press = smooth((t - C + 7) / 7F), hit = 0; int struck = 0; for (int k : AeonArts.STRIKE) if (t >= k) { struck++; hit = Math.max(0, 1 - (t - k) / 6F); }
			double hs = H * (1 + .9 * (1 - in)) * (1 - .9 * press * press) * (1 + .05 * hit); Fr k = q.spin((1 - in) * 1.3 + press * press * 3).pitch(press * press * 1.4); int col = mix(TEAL, 0xFFFFFF, hit);
			cube(k, hs, .2F, col, in, DEEP, .15F * in + .25F * press, glow, solid); tesseract(a, hs * .62, t * .09, .1F, in, GOLD, VIOLET, glow, solid);
			double turn = -(1 - outCubic((t - 2) / 6F)) * 2 + struck * TAU / 3 - (1 - outCubic(1 - hit)) * TAU / 3;
			for (int f = 0; f < 6; f++) {   // 여섯 면의 시계가 종이 칠 때마다 한 칸씩 넘어감
				Vec3 n = switch (f) { case 0 -> k.f(); case 1 -> k.f().scale(-1); case 2 -> k.r(); case 3 -> k.r().scale(-1); case 4 -> k.u(); default -> k.u().scale(-1); }, up = f < 4 ? k.u() : k.f(), side = up.cross(n);
				Pl p = new Pl(a.add(n.scale(hs * 1.01)), side, up, n); int c = f % 2 == 0 ? GOLD : MINT; clock(glow, p, hs * .9, turn, mix(c, 0xFFFFFF, .5F * hit), in * (.75F + .5F * hit), true);
				hand(glow, solid, p.move(0, 0, .04).spin(turn), hs * .78, 1.2, IVORY, GOLD, in, .2F + .5F * hit);
			}
			for (int i = 0; i < 20; i++) { float x = (t * .08F + h(i, 3)) % 1; double an = h(i, 4) * TAU, r = H * 2.1 * (1 - x); puff(glow, a.add(Math.cos(an) * r, (h(i, 5) - .5) * H * 1.8 * (1 - x), Math.sin(an) * r), .14F, hue(i), x * in); }
			if (hit > 0) ring(glow, Pl.board(a), H * (1.2 + (1 - hit) * .8), H * (1.35 + (1 - hit) * .8), 0, GOLD, 0, hit, 0, TAU, 40);
			puff(glow, a, .5F + 2.2F * press, WHITE, press); return;
		}
		float x = t - C, L = s.life - C, u = x / L;
		if (x < 8) { float f = 1 - x / 8; puff(glow, a, H * (.8F + x * .26F), WHITE, f); puff(glow, a, H * (1.4F + x * .25F), VIOLET, .8F * f); rays(glow, a, 16, H * (1.2 + x * .32), .3F * f, 60, f); Pl b = Pl.board(a); ring(glow, b, x * 1.1, x * 1.1 + .6, 0, GOLD, 0, f, 0, TAU, 44); }
		cube(q.spin(u * 1.4), H * (.4 + 1.5 * outCubic(u * 1.4F)), .13F * (1 - u), TEAL, 1 - smooth(u * 1.4F), DEEP, 0, glow, solid);
		shatter(a, H * 1.4F, 40, x, L, 17, TEAL, glow, solid); debris(a, x, L, H * 1.8, 9, 12, 140, glow, solid);
	}

	// ================================================================ ② 시공 도약
	private static void leap(Fx1 s, Vec3 a, Vec3 b, float t, List<float[]> glow, List<float[]> solid) {
		float u = t / s.life, al = 1 - smooth((u - .3F) / .7F); Vec3 d = new Vec3(b.x - a.x, 0, b.z - a.z), dir = d.lengthSqr() < 1e-6 ? Z : d.normalize(); int c0 = s.color, c1 = s.color == GOLD ? TEAL : GOLD;
		for (int e = 0; e < 2; e++) {
			Vec3 c = e == 0 ? a : b; Fr q = Fr.of(c, dir); float open = e == 0 ? 1 - .8F * smooth(u * 1.6F) : outCubic(u * 3.2F);
			for (int i = 0; i < 9; i++) { double y = -.95 + i * .23, off = (h(i, e + 3) - .5) * 3 * (e == 0 ? u : 1 - outCubic(u * 3)), w = .38 * open; Vec3 l0 = q.at(off - w, y, 0), r0 = q.at(off + w, y, 0), r1 = q.at(off + w, y + .19, 0), l1 = q.at(off - w, y + .19, 0); quad(solid, l0, r0, r1, l1, i % 2 == 0 ? DEEP : 0x1E5A66, .7F * al); quad(glow, l0, r0, r1, l1, i % 2 == 0 ? c0 : c1, .6F * al); }
			Pl p = facing(c, dir.scale(e == 0 ? 1 : -1)); clock(glow, p, 1.55 * open, t * (e == 0 ? -.5 : .5), e == 0 ? c0 : c1, al, true); cube(q.spin(t * .13 * (e == 0 ? 1 : -1)), 1.35 * open, .08F, e == 0 ? VIOLET : c0, al, DEEP, .1F * al, glow, solid);
			shatter(c, 2.3F, 12, t, s.life, 50 + e * 20, e == 0 ? VIOLET : c0, glow, solid);
		}
		glowLine(glow, a, b, .34F * (1 - u) * (1 - u), c0, al, false, true); double len = a.distanceTo(b); int n = Math.min(10, (int) (len / 2));
		for (int i = 1; i < n; i++) { Vec3 m = a.lerp(b, i / (double) n); Pl p = facing(m, dir).spin(t * .15 + i); double r = .5 + .35 * u; ring(glow, p, r, r + .06, 0, i % 2 == 0 ? c0 : c1, al, 20); for (int k = 0; k < 4; k++) ray(glow, p, k * TAU / 4, r * .7, r, .05, .05, 0, WHITE, al, al); }
	}
	/** 떠난 자리에 남은 시간의 닻: 줄어드는 시계와 굳어 버린 나 */
	private static void mark(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float in = Math.min(outCubic(t / 6F), Mth.clamp((s.life - t) / 5F, 0, 1)), left = 1 - t / s.life; Pl g = Pl.flat(a.add(0, .06, 0), (float) s.b.x);
		shade(solid, g, 1.5 * in, 0x1A1204, .5F * in); ring(glow, g, 1.3, 1.45, 0, GOLD, in, in, 0, TAU * left, 40); ring(glow, g, .95, .98, 0, TEAL, .8F * in, 28); for (int i = 0; i < 12; i++) ray(glow, g, i * TAU / 12, 1.05, 1.25, .04, .04, 0, i < 12 * left ? 0xFFF0C0 : 0x604A20, in, in);
		ray(glow, g, TAU * left, 0, 1.2, .07, .02, .01, IVORY, in, in); float f = .3F + .1F * Mth.sin(t * .3F); CombatFx.ghost(a, (float) s.b.x, 0x7A5A1E, f * .8F * in, solid); CombatFx.ghost(a, (float) s.b.x, GOLD, f * in, glow);
		Fr q = Fr.look(a.add(0, 1, 0), (float) s.b.x, 0).spin(t * .05); cube(q, 1.15 * in, .05F, TEAL, .55F * in, DEEP, 0, glow, solid);
	}

	// ================================================================ ③ 정지된 차원
	private static void field(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float D = AeonArts.HOLD, R = s.size * outCubic(t / 7F), x = t - D; Pl g = Pl.flat(a.add(0, .07, 0), (float) s.b.x); int rows = 5, cols = 18;
		if (x < 0) {
			float tense = smooth((t - D + 16) / 16F), fl = tense * (.5F + .5F * Mth.sin(t * 2.4F)), slow = Math.min(t, 10);
			shade(solid, g, R, 0x060A24, .7F); dial(glow, g, R, 0, TEAL, 1, .75F); for (int k = 0; k < 2; k++) for (int i = 0; i < 4; i++) { double a0 = i * TAU / 4 + k * TAU / 8, a1 = a0 + TAU / 4; line(glow, g, Math.sin(a0) * R * .98, Math.cos(a0) * R * .98, Math.sin(a1) * R * .98, Math.cos(a1) * R * .98, .1, .1, .02, k == 0 ? VIOLET : GOLD, .8F, .8F); }
			hand(glow, solid, g.move(0, 0, .1).spin(slow * .12), R * .8, 1, IVORY, BRASS, 1, .2F + .4F * fl); hand(glow, solid, g.move(0, 0, .16).spin(-1.05), R * .54, 1.3, IVORY, BRASS, 1, .2F + .4F * fl);
			for (int j = 0; j < rows; j++) for (int i = 0; i < cols; i++) {   // 격자 유리벽: 칸마다 멈춘 하늘
				double a0 = i * TAU / cols, a1 = (i + 1) * TAU / cols, e0 = j * Math.PI / 2 / rows, e1 = (j + 1) * Math.PI / 2 / rows; int id = j * cols + i; Vec3 p0 = dome(a, R, a0, e0), p1 = dome(a, R, a1, e0), p2 = dome(a, R, a1, e1), p3 = dome(a, R, a0, e1); int col = id % 5 == 0 ? GOLD : id % 2 == 0 ? VIOLET : TEAL;
				float lit = h(id, 9) > .8F ? .2F : .05F; quad(glow, p0, p1, p2, p3, col, lit + .15F * fl, lit * .4F, lit + .15F * fl, lit * .4F); strip(glow, p0, p1, .07F, .07F, mix(col, 0xFFFFFF, .4F), .6F, .6F); strip(glow, p0, p3, .05F, .05F, col, .45F, .45F);
				if (h(id, 17) < tense) { Vec3 m = p0.add(p2).scale(.5); strip(glow, m, p0.lerp(p1, h(id, 11)), .1F, .03F, WHITE, tense, tense * .5F); strip(glow, m, p2.lerp(p3, h(id, 12)), .1F, .03F, WHITE, tense, tense * .5F); strip(glow, m, p3.lerp(p0, h(id, 13)), .1F, .03F, WHITE, tense, tense * .5F); }
			}
			tesseract(a.add(0, R * .62, 0), 1.7 * outCubic((t - 3) / 8F), .6 + slow * .05, .1F, 1, GOLD, TEAL, glow, solid);
			for (int i = 0; i < 6; i++) { double an = i * TAU / 6 + .3, r = R * .72, y = 1.6 + 1.5 * h(i, 21); Vec3 c = a.add(Math.cos(an) * r, y, Math.sin(an) * r); clock(glow, facing(c, a.add(0, y, 0).subtract(c)).tilt(.3 * (h(i, 23) - .5)), (.7 + .4 * h(i, 24)) * outCubic((t - i) / 7F), 1 + i * 1.3, hue(i), .9F, true); }   // 저마다 다른 시각에 멈춘 시계
			for (int i = 0; i < 70; i++) { double an = h(i, 31) * TAU, r = R * Math.sqrt(h(i, 32)) * .92, y = Math.sqrt(Math.max(0, R * R - r * r)) * h(i, 33); Vec3 p = a.add(Math.cos(an) * r, y + .2, Math.sin(an) * r); float z = .05F + .06F * h(i, 34); if (i % 6 == 0) shard(glow, solid, p, .22F, i, 0, hue(i), .9F); else strip(glow, p.subtract(0, z, 0), p.add(0, z, 0), z, z, hue(i), .85F, .85F); }
			if (t < 10) ring(glow, g, R, R + 3 * t / 10, .02, WHITE, 1 - t / 10, 0, 0, TAU, 56); return;
		}
		float L = s.life - D, u = x / L; for (int j = 0; j < rows; j++) for (int i = 0; i < cols; i++) { int id = j * cols + i; double a0 = (i + .5) * TAU / cols, e0 = (j + .5) * Math.PI / 2 / rows; Vec3 m = dome(a, s.size, a0, e0), d = m.subtract(a).normalize(); shard(glow, solid, m.add(d.scale(x * (.2 + .25 * h(id, 41)))).add(0, .04 * x - .009 * x * x, 0), .95F, id, x, id % 5 == 0 ? GOLD : id % 2 == 0 ? VIOLET : TEAL, 1 - smooth(u * 1.1F)); }
		if (x < 9) { float f = 1 - x / 9; puff(glow, a.add(0, 2, 0), s.size * (.7F + x * .12F), WHITE, .9F * f); rays(glow, a.add(0, 2, 0), 16, s.size * (1 + x * .14), .35F * f, 90, f); } debris(a.add(0, 3, 0), x, L, s.size * 1.2, 8, 16, 180, glow, solid);
	}

	// ================================================================ ④ 영겁의 특이점: 시계판을 두른 검은 구멍
	private static void eternity(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float P = AeonArts.PULL;
		if (t < P + 5) {
			float in = outCubic(t / 10), shut = smooth((t - P + 5) / 10), r = s.size * in * (1 - .92F * shut) * (1 + .04F * Mth.sin(t * .8F)); Vec3 cam = a.normalize(); double sp = t * .16 + t * t * .0012; Pl q = Pl.flat(a, (float) s.b.x).tilt(.36).spin(sp * .3);
			ball(a, r, in, glow, solid); float beat = t < 6 ? 0 : Math.max(0, 1 - (t - 6) % 18 / 7F);
			java.util.function.Predicate<Vec3> hid = v -> { Vec3 m = v.subtract(a); double dp = m.dot(cam); return dp > 0 && m.subtract(cam.scale(dp)).length() < r * 1.04; };   // 구멍 뒤는 가림
			// 시계판 원반: 바깥은 금, 안쪽은 청록과 보라로 빨려듦
			for (int k = 0; k < 6; k++) for (int i = 0; i < 48; i++) { double a0 = i * TAU / 48, a1 = (i + 1) * TAU / 48, r0 = r * (1.3 + k * .45), r1 = r0 + r * .47; Vec3 p0 = q.at(Math.sin(a0) * r0, Math.cos(a0) * r0), p1 = q.at(Math.sin(a1) * r0, Math.cos(a1) * r0), p2 = q.at(Math.sin(a1) * r1, Math.cos(a1) * r1), p3 = q.at(Math.sin(a0) * r1, Math.cos(a0) * r1); if (hid.test(p0.add(p2).scale(.5))) continue;
				double sw = a0 * 3 + sp * (3.2 - k * .4) + k * 1.3; float b = (.22F + .6F * (float) Math.pow(.5 + .5 * Math.sin(sw), 2) + .2F * beat) * in * (1 - k * .13F); int col = k == 0 ? WHITE : k == 1 ? SHINE : k == 2 ? GOLD : k == 3 ? TEAL : VIOLET; quad(glow, p0, p1, p2, p3, col, b, b, b * .7F, b * .7F); if (k > 0) quad(solid, p0, p1, p2, p3, mix(DEEP, col, .35F), .4F * b, .4F * b, .2F * b, .2F * b); }
			for (int i = 0; i < 60; i++) { double an = i * TAU / 60; if (hid.test(q.at(Math.sin(an) * r * 3.6, Math.cos(an) * r * 3.6))) continue; boolean big = i % 5 == 0; ray(glow, q, an, r * (big ? 3.3 : 3.45), r * 3.65, r * (big ? .07 : .025), r * (big ? .07 : .025), .01, SHINE, in, in); if (big && !hid.test(q.at(Math.sin(an) * r * 3, Math.cos(an) * r * 3))) { roman(glow, q, i / 5, an, r * 3.0, r * .5, .02, WHITE, in); roman(solid, q, i / 5, an, r * 3.0, r * .5, 0, 0x7A4A10, .8F * in); } }
			for (int k = 0; k < 2; k++) { double an = k == 0 ? sp * 2.4 : sp * .4 + 2; Vec3 tip = q.at(Math.sin(an) * r * 2.2, Math.cos(an) * r * 2.2); if (!hid.test(tip)) for (int z = 0; z < 6; z++) { double r0 = r * (1.2 + z * .4 * (k == 0 ? 1 : .6)), r1 = r0 + r * .4 * (k == 0 ? 1 : .6); ray(glow, q, an, r0, r1, r * .13 * (1 - z / 7.0), r * .13 * (1 - (z + 1) / 7.0), .04, IVORY, in, in); } }
			for (int k = 0; k < 2; k++) { Pl w = new Pl(a, X, Y, Z).tilt(t * .03 + k * 1.5).spin(k); for (int i = 0; i < 40; i++) { double a0 = i * TAU / 40, a1 = (i + 1) * TAU / 40, rr = r * (1.55 + k * .35); Vec3 p0 = w.at(Math.sin(a0) * rr, Math.cos(a0) * rr), p1 = w.at(Math.sin(a1) * rr, Math.cos(a1) * rr); if (!hid.test(p0)) strip(glow, p0, p1, .07F, .07F, k == 0 ? VIOLET : TEAL, .8F * in, .8F * in); } }
			for (int i = 0; i < 34; i++) {   // 빨려드는 톱니·숫자·조각
				float x = (t * (.016F + .018F * h(i, 1)) + h(i, 2)) % 1; double an = h(i, 3) * TAU + x * x * 7, d = AeonArts.ETER_R * 1.05 * (1 - x) + r * .7; Vec3 p = a.add(Math.cos(an) * d, (h(i, 4) - .6) * 5 * (1 - x), Math.sin(an) * d); if (hid.test(p)) continue;
				if (i % 4 == 0) gear(solid, new Pl(p, X, Y, Z).tilt(t * .06 + i).spin(t * .1), .2 + .35 * h(i, 5) * (1 - x * .5), 8, .06, .08, 4, i % 8 == 0 ? 0x9AA6D8 : BRASS, SHINE, x * in); else if (i % 4 == 1) roman(glow, Pl.board(p).spin(t * .06 + i), i % 12, 0, 0, .55 * (1 - x * .4), 0, hue(i / 4), x * in); else if (i % 4 == 2) shard(glow, solid, p, .16F + .2F * h(i, 5), i, t, hue(i), x * in); else { Vec3 b = a.add(Math.cos(an - .16) * (d + .5), (h(i, 4) - .6) * 5 * (1 - x + .05), Math.sin(an - .16) * (d + .5)); strip(glow, b, p, .02F, .12F, hue(i / 4), 0, x * in); }
			}
			Pl g = Pl.flat(a.subtract(0, 3.4, 0), 0); shade(solid, g, 5 * in, VOID, .45F * in); for (int k = 0; k < 3; k++) { float x = 1 - (t * .035F + k / 3F) % 1; ring(glow, g, AeonArts.ETER_R * x * .9, AeonArts.ETER_R * x, .02, k == 1 ? GOLD : VIOLET, 0, .6F * (1 - x) * in, 0, TAU, 48); }
			return;
		}
		float x = t - P - 5, L = s.life - P - 5, u = x / L;
		if (x < 9) { float f = 1 - x / 9; puff(glow, a, 5.5F + x * 1.2F, WHITE, f); puff(glow, a, 12 + x * 1.4F, VIOLET, .9F * f); rays(glow, a, 26, 7 + x * 1.7, .6F * f, 70, f); clock(glow, Pl.board(a), 3 + x * 1.1, x * .8, GOLD, f, true); }
		if (x < 16) { float f = 1 - x / 16; Pl g = Pl.flat(a.subtract(0, 3.4, 0), 0); ring(glow, g, x * .85, x * .85 + 1.4, .03, TEAL, 0, f, 0, TAU, 56); for (int k = 0; k < 2; k++) { Pl w = new Pl(a, X, Y, Z).tilt(.5 + k * 1.3); ring(glow, w, x * .8, x * .8 + .5, 0, k == 0 ? GOLD : VIOLET, 0, f, 0, TAU, 48); } }
		shatter(a, 10F, 60, x, L, 71, TEAL, glow, solid); debris(a, x, L, 11, 14, 20, 210, glow, solid);
	}

	// ================================================================ ⑤ 평행세계의 나
	private static void selves(Fx1 s, Vec3 cam, float now, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (e == null) return; float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), in = Math.min(outCubic(t / 9F), Mth.clamp((s.life - t) / 9F, 0, 1)); Vec3 feet = e.getPosition(pt).subtract(cam); float yaw = e.getViewYRot(pt); double r = Math.toRadians(yaw); Vec3 f = new Vec3(-Math.sin(r), 0, Math.cos(r)); int n = (int) s.b.x;
		for (int k = 0; k < n; k++) {
			Vec3 c = AeonArts.beside(feet, f, k).add(0, .08 + .06 * Math.sin(now * .12 + k * 2), 0); int col = k == 0 ? MINT : k == 1 ? VIOLET : GOLD; float gl = h((int) (now / 3), k) > .9F ? .5F : 1;   // 가끔 다른 세계처럼 지직거림
			CombatFx.ghost(c, yaw, mix(col, 0, .35F), .85F * in * gl, solid); CombatFx.ghost(c, yaw, col, .5F * in * gl, glow); if (gl < 1) CombatFx.ghost(c.add(.12, 0, .05), yaw, WHITE, .25F * in, glow);
			Pl w = facing(c.add(0, 1.15, 0).subtract(f.scale(.55)), f.scale(-1)); double h0 = 1.45 * in, w0 = .85 * in; Vec3[] v = {w.at(-w0, -h0), w.at(w0, -h0), w.at(w0, h0), w.at(-w0, h0)}; quad(solid, v[0], v[1], v[2], v[3], mix(DEEP, col, .25F), .16F * in, .16F * in, 0, 0);   // 등 뒤로 열린 다른 세계의 문
			for (int j = 0; j < 4; j++) { strip(solid, v[j], v[(j + 1) % 4], .05F, .05F, WHITE, in, in); strip(glow, v[j], v[(j + 1) % 4], .15F, .15F, col, .7F * in, .7F * in); } clock(glow, w.move(0, h0 * .2, .02), .6 * in, now * (k % 2 == 0 ? .1 : -.1), col, .7F * in, false);
			ring(glow, Pl.flat(c.add(0, -.03, 0), 0), .5, .62, 0, col, .8F * in, .1F * in, 0, TAU, 24);
			if (t < 12) shatter(c.add(0, 1, 0), 1.6F, 8, t, 12, 30 + k * 9, col, glow, solid);
		}
		Pl g = Pl.flat(feet.add(0, .06, 0), 0); double R = 2.7 * in; ring(glow, g, R * .97, R, 0, TEAL, .8F * in, 40); for (int i = 0; i < 12; i++) ray(glow, g, i * TAU / 12 + now * .01, R * .86, R * .97, .06, .06, 0, SHINE, in, in); for (int k = 0; k < 2; k++) for (int i = 0; i < 4; i++) { double a0 = i * TAU / 4 + now * .02 * (k == 0 ? 1 : -1), a1 = a0 + TAU / 4; line(glow, g, Math.sin(a0) * R, Math.cos(a0) * R, Math.sin(a1) * R, Math.cos(a1) * R, .06, .06, .01, k == 0 ? VIOLET : GOLD, .6F * in, .6F * in); }
	}

	// ================================================================ 시공의 문: 네모 틈 + 시계 테
	private static void gate(Vec3 c, Vec3 dir, float R, float t, float life, int col, List<float[]> glow, List<float[]> solid) {
		portal(c, dir, R * .8F, t, life, col, glow, solid); float in = Math.min(outCubic(t / 6), Mth.clamp((life - t) / 5, 0, 1)); if (in <= .01F) return; Pl p = facing(c, dir).spin(t * .04); double r = R * 1.28 * in;
		ring(solid, p, r * .92, r, 0, BRASS, .9F * in, 30); ring(glow, p, r * .9, r * 1.03, .01, GOLD, .6F * in, 30); for (int i = 0; i < 12; i++) { ray(glow, p, i * TAU / 12, r * 1.02, r * (i % 3 == 0 ? 1.22 : 1.12), r * .05, r * .02, 0, i % 3 == 0 ? SHINE : col, in, .6F * in); if (i % 3 == 0) roman(glow, p, i, i * TAU / 12, r * 1.36, r * .2, 0, SHINE, in); }
	}

	// ================================================================ 시곗바늘: 날아가 꽂힘
	private static void needle(Fx1 s, Vec3 a, Vec3 b, float t, List<float[]> glow, List<float[]> solid) {
		Vec3 d = b.subtract(a); double D = d.length(); if (D < .05) return; d = d.scale(1 / D); float fly = Math.max(1, s.flags), L = 1.7F * s.size, x = t - fly; Vec3 u = d.cross(b.lengthSqr() < 1e-4 ? Y : b); u = u.lengthSqr() < 1e-6 ? X : u.normalize(); boolean big = s.size > 4;
		if (x < 0) {
			Vec3 tip = a.lerp(b, t / fly); Pl p = new Pl(tip.subtract(d.scale(L)), u, d, u.cross(d)); hand(glow, solid, p, L, big ? 1.1 : 1.6, IVORY, s.color, Math.min(1, t + .3F), .5F); hand(glow, null, p.move(0, 0, 0), L, big ? 1.5 : 2.2, s.color, s.color, 1, .35F);
			glowLine(glow, tip, a.lerp(b, Math.max(0, t - 3) / fly).subtract(d.scale(L)), .22F * s.size, s.color, .8F, true, false); return;
		}
		float al = 1 - smooth((x - 5) / 11F), sink = big ? .12F : .22F; if (al <= .01F) return; double shake = x < 5 ? Math.sin(x * 3) * .02 * (5 - x) : 0; Pl p = new Pl(b.subtract(d.scale(L * (1 - sink))), u, d, u.cross(d)).spin(shake); hand(glow, solid, p, L, big ? 1.1 : 1.6, IVORY, s.color, al, .3F * al);
		Pl g = big ? Pl.flat(b.add(0, .1, 0), 0) : Pl.board(b); double r = s.size * (big ? 1.25 : .8) * outCubic(x / 7F); ring(glow, g, r * .86, r, .02, s.color, .1F * al, al, 0, TAU, big ? 56 : 18); for (int i = 0; i < 12; i++) ray(glow, g, i * TAU / 12, r * .7, r * .86, r * .04, r * .04, .02, WHITE, al, al);
		if (big) { dial(glow, g, r * .98, x * .05, GOLD, al, .8F); shade(solid, g, r, VOID, .6F * al); for (int i = 0; i < 13; i++) { double an = i * TAU / 13; Vec3 v = null; for (int k = 0; k < 5; k++) { double rr = r * k / 4.2, an1 = an + (h(i, k + 60) - .5) * .5; Vec3 w = g.at(Math.sin(an1) * rr, Math.cos(an1) * rr, .04); if (v != null) strip(glow, v, w, .3F - k * .05F, .25F - k * .05F, i % 2 == 0 ? TEAL : VIOLET, al, al * .8F); v = w; } } if (x < 8) { puff(glow, b.add(0, 1, 0), 5 + x, WHITE, 1 - x / 8); rays(glow, b.add(0, .5, 0), 18, 6 + x * 1.5, .5F * (1 - x / 8), 77, 1 - x / 8); } debris(b.add(0, 1, 0), x, 16, 9, 8, 10, 240, glow, solid); }
		else if (x < 5) { puff(glow, b, .7F * s.size, WHITE, 1 - x / 5); for (int i = 0; i < 4; i++) { double an = h(i, (int) s.born) * TAU; Vec3 v = b.add(Math.cos(an) * x * .25, .1 + x * .16, Math.sin(an) * x * .25); strip(glow, b, v, .05F, .02F, s.color, 0, 1 - x / 5); } }
	}

	// ================================================================ 패시브
	private static void recur(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float u = t / s.life, al = 1 - smooth((u - .3F) / .7F); Fr q = Fr.of(a, s.b); Pl p = facing(a, s.b); double r = s.size * (.5 + .7 * outCubic(u * 2.4F)); clock(glow, p, r, -t * .9, GOLD, al, true); hand(glow, solid, p.move(0, 0, .1).spin(-t * .9), r * .8, 1.3, IVORY, BRASS, al, .4F * al);
		for (int k = 0; k < 3; k++) { double w = r * (.75 + .25 * k); Fr f = q.roll(k * .52 + u * .6).move(q.at(0, 0, .1 * k)); Vec3[] v = {f.at(-w, -w, 0), f.at(w, -w, 0), f.at(w, w, 0), f.at(-w, w, 0)}; quad(glow, v[0], v[1], v[2], v[3], k % 2 == 0 ? TEAL : VIOLET, .22F * al, .04F, .22F * al, .04F); for (int j = 0; j < 4; j++) glowLine(glow, v[j], v[(j + 1) % 4], .09F, k % 2 == 0 ? TEAL : VIOLET, al, false, false); }
		if (t < 5) puff(glow, a, 1.8F, WHITE, 1 - t / 5); shatter(a, 1.9F, 10, t, s.life, 33, TEAL, glow, solid);
	}
	/** 시공 공명: 몸을 도는 보석이 하나씩 늘고, 다 차면 금빛 고리로 터짐 */
	private static void chime(Fx1 s, Vec3 cam, float t, List<float[]> glow, List<float[]> solid) {
		Vec3 at = pos(s.flags, s.born + t); if (at == null) return; Vec3 c = at.subtract(cam); float u = t / s.life, al = 1 - smooth((u - .4F) / .6F);
		if (s.b.x > 0) { Pl g = Pl.flat(c.add(0, .08, 0), 0); double r = 1 + 3.4 * outCubic(u); clock(glow, g, r, u * 14, GOLD, al, true); for (int k = 0; k < 2; k++) for (int i = 0; i < 4; i++) { double a0 = i * TAU / 4 + u * 2 * (k == 0 ? 1 : -1), a1 = a0 + TAU / 4; line(glow, g, Math.sin(a0) * r * 1.2, Math.cos(a0) * r * 1.2, Math.sin(a1) * r * 1.2, Math.cos(a1) * r * 1.2, .1, .1, .01, k == 0 ? TEAL : VIOLET, al, al); } for (int i = 0; i < 18; i++) { double an = i * TAU / 18; Vec3 v = c.add(Math.cos(an) * 1.2, 2.6 * outCubic(u) * h(i, 5) + .1, Math.sin(an) * 1.2); strip(glow, v, v.add(0, .5, 0), .06F, .01F, hue(i), al, 0); } return; }
		int n = (int) s.b.y; for (int i = 0; i < n; i++) { double an = t * .16 + i * TAU / 4; Vec3 v = c.add(Math.cos(an) * .95, 1.1 + .12 * Math.sin(t * .3 + i), Math.sin(an) * .95); Fr q = Fr.of(v, X).spin(t * .2).pitch(.6); float z = i == n - 1 ? .16F + .14F * (1 - outCubic(u * 3)) : .15F; cube(q, z, .04F, n >= 4 ? GOLD : TEAL, al, DEEP, .3F * al, glow, solid); puff(glow, v, .32F, n >= 4 ? GOLD : TEAL, .8F * al); }
	}

	// ================================================================ ⑦ 영원의 종언
	/** 평행세계의 하늘빛 (아래, 위) */
	private static final int[][] SKY = {{0xFF9A4A, 0x5A2A7A}, {0x2A8AE0, 0x0A2A5A}, {0x58D890, 0x0E4A46}, {0xE0405A, 0x2A0A20}, {0xFFE08A, 0xB06A2A}, {0xB48CFF, 0x1A0E50}};
	private static void end(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float R = s.size, OP = AeonArts.OPEN, ST = AeonArts.STOP, FO = AeonArts.FOLD, BR = AeonArts.BREAK, yaw = (float) s.b.x, x = t - BR; int seed = (int) s.b.z; Pl g = Pl.flat(a.add(0, .09, 0), yaw); Vec3 heart = a.add(0, 9.5, 0);
		if (x >= 0) { ending(s, a, heart, x, s.life - BR, R, g, seed, glow, solid); return; }
		float q = t < ST ? t : ST + (t - ST) * .02F, in = outCubic(t / OP), up = outCubic((t - OP + 6) / 22F), fold = smooth((t - FO) / (BR - FO)), hush = smooth((t - ST) / 6F), k = 1 - fold * fold, wind = smooth((t - ST + 34) / 34F);   // q: 멈추면 거의 흐르지 않는 시간
		// 바닥: 시계판 + 엇갈려 도는 네모 격자
		double r = R * in * k; shade(solid, g, r * 1.03, 0x04051A, .86F); dial(glow, g, r, q * .02, mix(TEAL, 0xFFFFFF, .4F * hush), 1, .95F); ring(glow, g, r * .3, r, 0, 0x3060D8, .03F, .22F, 0, TAU, 56); ring(glow, g, r, r * 1.1, 0, TEAL, .6F, 0, 0, TAU, 72); ring(glow, g, r * 1.12, r * 1.15, 0, GOLD, .9F, 72);
		for (int z = 0; z < 3; z++) for (int i = 0; i < 4; i++) { double rr = r * (z == 0 ? 1.12 : z == 1 ? 1.12 : .6), a0 = i * TAU / 4 + (z == 1 ? TAU / 8 : 0) + q * .008 * (z % 2 == 0 ? 1 : -1), a1 = a0 + TAU / 4; line(glow, g, Math.sin(a0) * rr, Math.cos(a0) * rr, Math.sin(a1) * rr, Math.cos(a1) * rr, .14, .14, .03, z == 0 ? VIOLET : z == 1 ? GOLD : TEAL, .8F, .8F); }
		double mh = q * .05 * (1 - wind) - 2.2 * (1 - wind), mm = q * .3 * (1 - wind) + 2 * (1 - wind); hand(glow, solid, g.move(0, 0, .12).spin(mh), r * .52, 1.3, IVORY, BRASS, 1, .2F + .5F * hush); hand(glow, solid, g.move(0, 0, .2).spin(mm), r * .84, .95, IVORY, BRASS, 1, .2F + .5F * hush); ring(solid, g.move(0, 0, .28), 0, r * .035, 0, BRASS, 1, 16);
		// 하늘이 십자로 갈라짐
		if (t < OP + 16) { Fr f = Fr.look(heart, yaw, 0); float w = Math.min(t, 13 + Math.max(0, t - OP) * .2F); cut(heart, f.roll(.5), 26, Math.min(12, w * .9F), 18, TEAL, glow, solid); if (t > 5) cut(heart, f.roll(-.7), 22, Math.min(12, (t - 5) * .9F), 18, GOLD, glow, solid); if (t > 10) cut(heart, f.roll(1.5), 18, Math.min(12, (t - 10) * .9F), 18, VIOLET, glow, solid); }
		if (t > OP && t < OP + 9) { float f = 1 - (t - OP) / 9; puff(glow, heart, 9, WHITE, f); rays(glow, heart, 22, 9 + (t - OP) * 1.2, .5F * f, 80, f); }
		if (up <= 0) return;
		// 시공의 심장: 맞물려 도는 톱니 고리 셋 + 테서랙트
		double z = up * k; puff(glow, heart, (float) (11 * z), 0x5A48E0, .5F); puff(glow, heart, (float) (4.6 * z + 5 * fold), mix(TEAL, 0xFFFFFF, fold), .8F);
		for (int i = 0; i < 3; i++) { double rr = (3.9 + i * 1.45) * z; Pl w = Pl.wall(heart, yaw + 20).tilt(q * (.021 - i * .009) * (i % 2 == 0 ? 1 : -1) + i * 1.05 + .35).spin(q * .03 * (i % 2 == 0 ? 1 : -1)); cog(solid, w, rr, 24 + i * 8, .7 * z, .34 * z, i == 1 ? 0x8894D0 : BRASS, i == 1 ? 0xF4F6FF : SHINE); ring(glow, w, rr * 1.03, rr * 1.14, 0, i == 1 ? VIOLET : GOLD, .5F, 0, 0, TAU, 48); if (i == 2) for (int n = 0; n < 12; n++) for (int sd = -1; sd <= 1; sd += 2) { roman(solid, w, n, n * TAU / 12, rr * .955, .5 * z, sd * .2 * z, 0x2A1804, 1); roman(glow, w, n, n * TAU / 12, rr * .955, .5 * z, sd * .22 * z, TEAL, .8F); } }
		tesseract(heart, 3.3 * z, q * .045 + Math.pow(Math.max(0, q - 40) / 60.0, 2) * 2, .2F, 1, TEAL, PINK, glow, solid); if (fold > 0) ball(heart, 1.5F * fold, fold, glow, solid);
		// 둘레를 도는 평행세계의 창 여섯
		for (int i = 0; i < 6; i++) {
			float w = outCubic((t - OP - 4 - i * 4) / 12F); if (w <= 0) continue; double an = i * TAU / 6 + q * .012, rr = R * 1.02 * k, y = 5.6 + 1.2 * Math.sin(q * .05 + i * 1.7) + fold * 4; Vec3 c = a.add(Math.cos(an) * rr, y, Math.sin(an) * rr); Pl p = facing(c, new Vec3(-Math.cos(an), 0, -Math.sin(an))).spin(.12 * Math.sin(q * .03 + i)); if (c.lengthSqr() < heart.lengthSqr()) w *= 1 - .97F * smooth((float) (c.normalize().dot(heart.normalize()) - .86F) / .08F); if (w < .05F) continue;   // 보는 눈과 심장 사이를 막는 창은 접힘
			double W = 2.5 * w * k, H = 4 * w * k; int[] sky = SKY[i];
			Vec3[] v = {p.at(-W, -H * .8), p.at(0, -H * 1.1), p.at(W, -H * .8), p.at(W, H * .8), p.at(0, H * 1.1), p.at(-W, H * .8)}; quad(solid, v[0], v[1], v[4], v[5], mix(sky[0], sky[1], .3F), .95F); quad(solid, v[1], v[2], v[3], v[4], mix(sky[0], sky[1], .5F), .95F);
			for (int sd = -1; sd <= 1; sd += 2) { double zz = .03 * sd; quad(solid, p.at(-W, -H * .2, zz), p.at(W, -H * .2, zz), p.at(W, H * .8, zz), p.at(-W, H * .8, zz), sky[1], .25F, .25F, .95F, .95F); quad(glow, p.at(-W, -H * .8, zz), p.at(W, -H * .8, zz), p.at(W, -H * .1, zz), p.at(-W, -H * .1, zz), sky[0], .7F, .7F, .05F, .05F); for (int m = 0; m < 5; m++) { double x0 = -W + m * W * .4, hh = H * (.12 + .3 * h(i * 5 + m, 3)); quad(solid, p.at(x0, -H * .8, zz * 2), p.at(x0 + W * .4, -H * .8, zz * 2), p.at(x0 + W * .28, -H * .8 + hh, zz * 2), p.at(x0 + W * .14, -H * .8 + hh, zz * 2), mix(sky[1], 0, .55F), 1); } puff(glow, p.at(W * (h(i, 50) - .5), H * .25, zz * 2), (float) (W * .42), i % 2 == 0 ? SHINE : WHITE, .9F); }
			for (int j = 0; j < 6; j++) { strip(solid, v[j], v[(j + 1) % 6], .2F, .2F, BRASS, 1, 1); strip(glow, v[j], v[(j + 1) % 6], .5F, .5F, hue(i), .6F, .6F); } clock(glow, p.move(0, H * 1.1 + .5 * w, .05), .75 * w * k, q * .3 + i, SHINE, w, false); if (t < ST && (t + i * 9) % 40 < 9) glowLine(glow, c, heart, .3F, hue(i), 1 - (t + i * 9) % 40 / 9F, false, false);
		}
		// 허공을 가르는 균열 (멈추면 그대로 박제됨)
		for (int i = 0; i < 24; i++) { float y = t - OP - 6 - i * 4; if (y < 0) continue; float life = y > 15 && t < ST ? 99 : Math.min(y, 15); if (life > 15) continue; if (t > ST) { float b = ST - OP - 6 - i * 4; if (b < 0 || b > 15) continue; life = Math.min(8, b); } double an = h(i, seed + 1) * TAU, d = R * .75 * Math.sqrt(h(i, seed + 2)) * k; Vec3 c = a.add(Math.cos(an) * d, 1 + 5 * h(i, seed + 3), Math.sin(an) * d); cut(c, Fr.look(c, h(i, seed + 4) * 360, h(i, seed + 5) * 60 - 30).roll(h(i, seed + 6) * Math.PI), 7 + 5 * h(i, seed + 7), life, 15, hue(i), glow, solid); }
		// 떠오르는 돌과 숫자
		for (int i = 0; i < 44; i++) { double an = h(i, 101) * TAU + q * .005, d = R * (.25 + .85 * h(i, 102)) * k, y = (.6 + 9 * h(i, 103)) * smooth((t - OP - i * .4F) / 45F) + Math.sin(q * .05 + i) * .3; if (y < .1) continue; Vec3 c = a.add(Math.cos(an) * d, y + fold * (9 - y) * .8, Math.sin(an) * d); if (i % 2 == 0) rock(solid, c, (.14 + .34 * h(i, 104)) * k, q * .03 + i, i % 6 == 0 ? 0x8A7440 : 0x2C2A5C, 1); else roman(glow, Pl.board(c), i % 12, 0, 0, (.5 + .5 * h(i, 104)) * k, 0, hue(i / 2), .8F); }
		if (hush > 0 && t < FO) { float w = (t - ST) / (FO - ST); ring(glow, g, R * w * 1.2, R * w * 1.2 + 1.2, .05, WHITE, 0, .8F * (1 - w), 0, TAU, 72); Pl b = Pl.board(heart); for (int i = 0; i < 60; i++) ray(glow, b, i * TAU / 60, 8.4, i % 5 == 0 ? 9.8 : 9, .06, .06, 0, WHITE, hush, hush); ring(glow, b, 8.2, 8.35, 0, WHITE, hush, 64); for (int i = 0; i < 12; i++) roman(glow, b, i, i * TAU / 12, 10.6, 1.3, 0, i == 0 ? GOLD : WHITE, hush); }   // 모든 것이 멈춘 순간의 거대한 시계
		if (fold > 0) for (int i = 0; i < 50; i++) { double an = h(i, 111) * TAU, e = (h(i, 112) - .4) * 2.2, d0 = R * 1.3 * (1 - fold) + .5, d1 = d0 + 4 * (1 - fold); Vec3 dv = new Vec3(Math.cos(an) * Math.cos(e), Math.sin(e), Math.sin(an) * Math.cos(e)); strip(glow, heart.add(dv.scale(d1)), heart.add(dv.scale(d0)), .02F, .2F, hue(i), 0, fold); }
	}
	/** 속이 빈 톱니 고리 (두께 있음) */
	private static void cog(List<float[]> o, Pl p, double r, int teeth, double wide, double th, int col, int hi) {
		int seg = teeth * 2; double in = r - wide; for (int i = 0; i < seg; i++) {
			double a0 = TAU * i / seg, a1 = TAU * (i + 1) / seg, out = i % 2 == 0 ? r * 1.07 : r, s0 = Math.sin(a0), c0 = Math.cos(a0), s1 = Math.sin(a1), c1 = Math.cos(a1); int m = metal(col, Math.atan2(p.u().x * s0 + p.v().x * c0, p.u().y * s0 + p.v().y * c0), hi);
			for (int sd = -1; sd <= 1; sd += 2) { double z = sd * th / 2; quad(o, p.at(s0 * in, c0 * in, z), p.at(s1 * in, c1 * in, z), p.at(s1 * out, c1 * out, z), p.at(s0 * out, c0 * out, z), m, 1); quad(o, p.at(s0 * in, c0 * in, z * 1.3), p.at(s1 * in, c1 * in, z * 1.3), p.at(s1 * (in + wide * .22), c1 * (in + wide * .22), z * 1.3), p.at(s0 * (in + wide * .22), c0 * (in + wide * .22), z * 1.3), mix(m, hi, .5F), 1); }
			quad(o, p.at(s0 * out, c0 * out, -th / 2), p.at(s1 * out, c1 * out, -th / 2), p.at(s1 * out, c1 * out, th / 2), p.at(s0 * out, c0 * out, th / 2), mix(m, 0, .4F), 1); quad(o, p.at(s0 * in, c0 * in, -th / 2), p.at(s1 * in, c1 * in, -th / 2), p.at(s1 * in, c1 * in, th / 2), p.at(s0 * in, c0 * in, th / 2), mix(m, 0, .55F), 1);
		}
	}
	/** 터진 뒤: 땅에서 하늘까지 갈라진 시공의 틈과 흩어지는 모든 것 */
	private static void ending(Fx1 s, Vec3 a, Vec3 heart, float x, float L, float R, Pl g, int seed, List<float[]> glow, List<float[]> solid) {
		float out = 1 - smooth((x - L + 22) / 22F);
		if (x < 16) { float f = 1 - x / 16; puff(glow, heart, 9 + x * 2, WHITE, f); puff(glow, heart, 18 + x * 2, x < 6 ? GOLD : VIOLET, .9F * f); rays(glow, heart, 34, 12 + x * 2.4, .9F * f, 95, f); clock(glow, Pl.board(heart), 5 + x * 1.7, x, GOLD, f, true); }
		if (x < 26) { float f = 1 - x / 26, u = outCubic(x / 26F); ring(glow, g, R * (.2 + 1.5 * u), R * (.35 + 1.6 * u), .1, TEAL, 0, f, 0, TAU, 80); ring(glow, g, R * (.1 + 1.1 * u), R * (.2 + 1.2 * u), .12, GOLD, 0, f, 0, TAU, 80); for (int k = 0; k < 3; k++) { Pl w = Pl.wall(heart, (float) s.b.x).tilt(k * 1.05 + .3); ring(glow, w, R * 1.3 * u, R * 1.3 * u + .8, 0, hue(k), 0, f, 0, TAU, 64); } }
		shade(solid, g, R * out, 0x04051A, .8F * out); dial(glow, g, R * (1 + .15 * outCubic(x / 20F)), x * .04, TEAL, .8F * out, .8F);
		// 세로로 선 거대한 틈
		float w = outCubic(x / 5F) * out; if (w > .01F) { Vec3 m = a.add(0, 13, 0); Fr f = Fr.of(m, new Vec3(m.x, 0, m.z)).roll(Math.PI / 2); cut(m, f, 32 * w, Math.min(6, x + 1), 60, GOLD, glow, solid); cut(m, f.roll(.16), 26 * w, Math.min(6, x + 1), 60, TEAL, glow, solid); cut(m, f.roll(-.2), 22 * w, Math.min(6, x + 1), 60, VIOLET, glow, solid);
			for (int i = 0; i < 13; i++) { double an = i * TAU / 13 + .3; Vec3 v = null; for (int k = 0; k < 6; k++) { double rr = R * .9 * k / 5, an1 = an + (h(i, k + seed) - .5) * .5; Vec3 n = g.at(Math.sin(an1) * rr, Math.cos(an1) * rr, .15); if (v != null) strip(glow, v, n, .4F - k * .055F, .35F - k * .055F, hue(i), w, w * .8F); v = n; } } }
		shatter(heart, R * 1.5F, 110, x, L, seed, TEAL, glow, solid); debris(heart, x, L, R * 1.5, 26, 36, 300, glow, solid);
		for (int i = 0; i < 60; i++) { float y = 16 - (x * (.16F + .16F * h(i, 91)) + h(i, 92) * 6); if (y < .2F) y = .2F; double an = h(i, 93) * TAU, d = R * Math.sqrt(h(i, 94)); shard(glow, solid, a.add(Math.cos(an) * d, y, Math.sin(an) * d), .22F + .34F * h(i, 95), i + 300, y <= .2F ? 0 : x, hue(i), Math.min(1, x / 5) * out); }
	}
}
