package com.elementalweapons.client.fx;

import static com.elementalweapons.client.fx.SkillVfx.*;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.skill.SpaceArts;
import com.elementalweapons.spell.CombatFxNet;

/** 공간술사 연출: 갈라진 허공·접히는 입방체·거울·검은 구멍·네 겹 차원의 테서랙트. 모두 색 사각형으로 그림 */
public final class SpaceFx {
	private SpaceFx() {}

	private record Fx1(int kind, Vec3 a, Vec3 b, float size, int color, float life, int flags, long born) {}
	private static final List<Fx1> LIVE = new ArrayList<>();
	private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
	private static final int VOID = 0x0A0620, DEEP = 0x1C1050, INDIGO = SpaceArts.INDIGO, VIOLET = SpaceArts.VIOLET, CYAN = SpaceArts.CYAN, WHITE = SpaceArts.WHITE, PINK = 0xF0A0FF;
	private static final float TAU = (float) Math.PI * 2;

	static void receive(CombatFxNet.Vfx v, long now) {
		if (LIVE.size() > 200) LIVE.remove(0);
		LIVE.add(new Fx1(v.kind(), new Vec3(v.ax(), v.ay(), v.az()), new Vec3(v.bx(), v.by(), v.bz()), v.size(), v.color(), Math.max(1, v.life()), v.flags(), now + v.delay()));
	}
	static void clear() { LIVE.clear(); }
	static void tick(long now) { LIVE.removeIf(s -> now > s.born + s.life + 1 || now < s.born - 200); }

	static void render(Vec3 cam, float now, List<float[]> glow, List<float[]> solid) {
		for (Fx1 s : LIVE) {
			float t = now - s.born; if (t < 0 || t > s.life) continue;
			Vec3 a = s.a.subtract(cam);
			switch (s.kind) {
				case SpaceArts.CUT -> cut(a, Fr.look(a, (float) s.b.x, (float) s.b.y).roll(Math.toRadians(s.b.z)), s.size, t, s.life, s.color, glow, solid);
				case SpaceArts.CUBE -> cage(s, a, t, glow, solid);
				case SpaceArts.BLINK -> blink(s, a, s.b.subtract(cam), t, glow, solid);
				case SpaceArts.MIRROR -> mirror(s, cam, now, t, glow, solid);
				case SpaceArts.HOLE -> hole(s, a, t, glow, solid);
				case SpaceArts.PORTAL -> portal(a, s.b, s.size, t, s.life, s.color, glow, solid);
				case SpaceArts.SATELLITE -> satellites(s, cam, now, t, glow, solid);
				case SpaceArts.COLLAPSE -> collapse(s, a, t, glow, solid);
				case SpaceArts.REFRACT -> refract(s, a, t, glow, solid);
				case SpaceArts.SHATTER -> shatter(a, s.size, Math.max(4, s.flags), t, s.life, (int) (s.born * 7 % 997), s.color, glow, solid);
				default -> { }
			}
		}
	}

	/** 차원 붕괴 동안 3인칭 카메라가 물러나는 거리 */
	public static float zoom(int me, float now) {
		for (Fx1 s : LIVE) if (s.kind == SpaceArts.COLLAPSE && (int) s.b.y == me) {
			float t = now - s.born, u = Mth.clamp(Math.min(t / 24F, (SpaceArts.DIM - 8 - t) / 20F), 0, 1);
			if (u > 0) return 8 * u * u * (3 - 2 * u);
		}
		return 0;
	}

	// ================================================================ 그리기 도구
	/** 앞(f) · 위(u) · 오른쪽(r) 을 가진 자리 */
	private record Fr(Vec3 c, Vec3 f, Vec3 u, Vec3 r) {
		static Fr of(Vec3 c, Vec3 f) { f = f.lengthSqr() < 1e-8 ? Z : f.normalize(); Vec3 r = f.cross(Y); r = r.lengthSqr() < 1e-5 ? X : r.normalize(); return new Fr(c, f, r.cross(f), r); }
		static Fr look(Vec3 c, float yaw, float pitch) { double q = Math.toRadians(yaw), w = Math.toRadians(pitch); return of(c, new Vec3(-Math.sin(q) * Math.cos(w), -Math.sin(w), Math.cos(q) * Math.cos(w))); }
		Vec3 at(double x, double y, double z) { return new Vec3(c.x + r.x * x + u.x * y + f.x * z, c.y + r.y * x + u.y * y + f.y * z, c.z + r.z * x + u.z * y + f.z * z); }
		Fr move(Vec3 to) { return new Fr(to, f, u, r); }
		Fr roll(double a) { double s = Math.sin(a), k = Math.cos(a); return new Fr(c, f, u.scale(k).add(r.scale(s)), r.scale(k).subtract(u.scale(s))); }
		Fr pitch(double a) { double s = Math.sin(a), k = Math.cos(a); return new Fr(c, f.scale(k).subtract(u.scale(s)), u.scale(k).add(f.scale(s)), r); }
		Fr spin(double a) { double s = Math.sin(a), k = Math.cos(a); return new Fr(c, f.scale(k).add(r.scale(s)), u, r.scale(k).subtract(f.scale(s))); }
	}
	private static float h(int i, int k) { int n = i * 374761393 + k * 668265263; n = (n ^ n >>> 13) * 1274126177; return ((n ^ n >>> 16) & 0xFFFF) / 65535F; }
	private static void puff(List<float[]> out, Vec3 c, float r, int col, float al) {
		if (al <= .01F) return; Vec3 n = c.lengthSqr() < 1e-6 ? Z : c.normalize(), u = Y.cross(n); u = u.lengthSqr() < 1e-6 ? X : u.normalize(); Vec3 v = n.cross(u), p = null;
		for (int i = 0; i <= 8; i += 2) { double a = i * Math.PI / 4; Vec3 q = c.add(u.scale(Math.cos(a) * r)).add(v.scale(Math.sin(a) * r)); if (p != null) { double b = (i - 1) * Math.PI / 4; quad(out, c, p, c.add(u.scale(Math.cos(b) * r)).add(v.scale(Math.sin(b) * r)), q, col, al, 0, 0, 0); } p = q; }
	}
	private static final int[][] CORNER = {{-1, -1, -1}, {1, -1, -1}, {1, 1, -1}, {-1, 1, -1}, {-1, -1, 1}, {1, -1, 1}, {1, 1, 1}, {-1, 1, 1}};
	private static final int[][] EDGE = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
	private static final int[][] FACE = {{0, 1, 2, 3}, {4, 5, 6, 7}, {0, 1, 5, 4}, {3, 2, 6, 7}, {0, 3, 7, 4}, {1, 2, 6, 5}};
	/** 빛나는 입방체 틀 + 유리 벽 */
	private static void cube(Fr q, double hs, float w, int col, float al, int glass, float ga, List<float[]> glow, List<float[]> solid) {
		Vec3[] v = new Vec3[8]; for (int i = 0; i < 8; i++) v[i] = q.at(CORNER[i][0] * hs, CORNER[i][1] * hs, CORNER[i][2] * hs);
		if (al > .01F) for (int[] e : EDGE) { strip(solid, v[e[0]], v[e[1]], w * .5F, w * .5F, mix(col, 0xFFFFFF, .55F), al * .9F, al * .9F); glowLine(glow, v[e[0]], v[e[1]], w, col, al * .8F, false, false); }
		if (ga > .01F) for (int[] f : FACE) { quad(solid, v[f[0]], v[f[1]], v[f[2]], v[f[3]], glass, ga, ga * .5F, ga, ga * .5F); quad(glow, v[f[0]], v[f[1]], v[f[2]], v[f[3]], col, ga * .5F, ga * .1F, ga * .5F, ga * .1F); }
	}
	/** 네 번째 축까지 도는 진짜 테서랙트 (열여섯 꼭짓점) */
	private static void tesseract(Vec3 c, double hs, double turn, float w, float al, int c0, int c1, List<float[]> glow, List<float[]> solid) {
		if (al <= .01F) return; Vec3[] v = new Vec3[16]; double a = turn, b = turn * .6 + .5, ca = Math.cos(a), sa = Math.sin(a), cb = Math.cos(b), sb = Math.sin(b);
		for (int i = 0; i < 16; i++) {
			double x = (i & 1) == 0 ? -1 : 1, y = (i & 2) == 0 ? -1 : 1, z = (i & 4) == 0 ? -1 : 1, q = (i & 8) == 0 ? -1 : 1;
			double x1 = x * ca - q * sa, q1 = x * sa + q * ca, y1 = y * cb - z * sb, z1 = y * sb + z * cb, k = 1.55 / (2.9 - q1); v[i] = c.add(x1 * k * hs, y1 * k * hs, z1 * k * hs);
		}
		for (int i = 0; i < 16; i++) for (int bit = 1; bit < 16; bit <<= 1) if ((i & bit) == 0) { int col = bit == 8 ? c1 : (i & 8) == 0 ? c0 : mix(c0, WHITE, .5F); strip(solid, v[i], v[i | bit], w * .45F, w * .45F, mix(col, 0xFFFFFF, .5F), al * .85F, al * .85F); glowLine(glow, v[i], v[i | bit], w, col, al * .8F, false, false); }
		for (Vec3 p : v) puff(glow, p, w * 2.6F, c1, al);
	}
	/** 돌며 날아가는 유리 조각 하나 */
	private static void shard(List<float[]> glow, List<float[]> solid, Vec3 c, float r, int seed, float turn, int col, float al) {
		if (al <= .01F) return; Fr q = Fr.look(c, h(seed, 1) * 360 + turn * 9 * (h(seed, 2) - .3F), h(seed, 3) * 160 - 80 + turn * 7 * (h(seed, 4) - .5F)).roll(h(seed, 5) * 6 + turn * .1);
		Vec3 a = q.at(-r * (.6 + .4 * h(seed, 6)), -r * .5, 0), b = q.at(r * .4, -r * (.7 + .3 * h(seed, 7)), 0), d = q.at(r * (.6 + .4 * h(seed, 8)), r * .5, 0), e = q.at(-r * .3, r * (.6 + .4 * h(seed, 9)), 0);
		int g = mix(DEEP, col, .55F); quad(solid, a, b, d, e, g, .62F * al, .3F * al, .7F * al, .3F * al); quad(glow, a, b, d, e, col, .5F * al, .05F * al, .3F * al, .05F * al);
		float w = Math.max(.02F, r * .07F); strip(glow, a, b, w, w, WHITE, al, al * .5F); strip(glow, d, e, w, w, col, al, al * .6F); strip(glow, b, d, w, w, col, al * .5F, al); strip(glow, e, a, w, w, WHITE, al * .4F, al * .8F);
	}
	private static void shatter(Vec3 c, float R, int n, float t, float life, int seed, int col, List<float[]> glow, List<float[]> solid) {
		float u = t / life, al = 1 - smooth((u - .45F) / .55F);
		for (int i = 0; i < n; i++) { double a = h(i, seed) * TAU, e = (h(i, seed + 1) - .4) * 2.4, r = R * (.25 + .9 * outCubic(u * 1.3F) * (.4 + .6 * h(i, seed + 2))); shard(glow, solid, c.add(Math.cos(a) * Math.cos(e) * r, Math.sin(e) * r - t * t * .006, Math.sin(a) * Math.cos(e) * r), (.1F + .16F * h(i, seed + 3)) * (float) Math.sqrt(R), i + seed, t, i % 3 == 0 ? PINK : i % 3 == 1 ? col : CYAN, al); }
		if (t < 5) puff(glow, c, R * (.4F + t * .1F), WHITE, .8F * (1 - t / 5));
	}

	// ================================================================ 공간 절단: 허공이 갈라져 속이 비침
	private static void cut(Vec3 c, Fr q, float len, float t, float life, int col, List<float[]> glow, List<float[]> solid) {
		float open = outCubic(t / 2.2F), shut = smooth((t - 5) / (life - 6)), w = len * .085F * (1 - shut) * (t < 2 ? 1.5F : 1), L = len * .5F * open; int seg = 8; Vec3 lu = null, ld = null, lm = null, llu = null, lld = null; float al = 1 - smooth((t - life + 4) / 4F);
		for (int i = 0; i <= seg; i++) {   // 가운데가 넓은 틈. 안쪽은 별이 뜬 밤하늘
			double x = (i / (double) seg * 2 - 1), k = 1 - x * x, bend = .12 * len * (1 - x * x) * .5; Vec3 up = q.at(x * L, bend + w * k, 0), dn = q.at(x * L, bend - w * k, 0), m = q.at(x * L, bend, 0);
			if (lu != null) {
				quad(solid, lu, up, dn, ld, i % 2 == 0 ? VOID : DEEP, .96F * al); strip(glow, lu, up, .1F, .1F, col, .95F * al, .95F * al); strip(glow, ld, dn, .1F, .1F, CYAN, .95F * al, .95F * al); quad(glow, lu, up, q.at(x * L, bend + w * k + len * .16 * k + .02, 0), llu, col, .42F * al, .42F * al, 0, 0); quad(glow, ld, dn, q.at(x * L, bend - w * k - len * .16 * k - .02, 0), lld, CYAN, .42F * al, .42F * al, 0, 0);
				if (t < 3.5F) strip(glow, lm, m, .16F, .16F, 0xFFFFFF, 1 - t / 3.5F, 1 - t / 3.5F);
			}
			lu = up; ld = dn; lm = m; llu = q.at(x * L, bend + w * k + len * .16 * k + .02, 0); lld = q.at(x * L, bend - w * k - len * .16 * k - .02, 0);
		}
		for (int i = 0; i < 5; i++) puff(glow, q.at((h(i, 31) * 1.5 - .75) * L, .06 * len * .7, -.02), .07F, WHITE, al * (.5F + .5F * Mth.sin(t + i * 2)) * (1 - shut));
		for (int i = 0; i < 8; i++) { double x = h(i, 40) * 1.7 - .85, s = i % 2 == 0 ? 1 : -1, g = (.15 + t * .055) * s * (.5 + h(i, 41)); shard(glow, solid, q.at(x * L, g * len * .32, (h(i, 42) - .5) * t * .14), len * (.03F + .035F * h(i, 43)), i + 90, t, i % 2 == 0 ? col : CYAN, al * (1 - t / life)); }
	}

	// ================================================================ 공간 붕괴: 틀이 조여 들어 한 점으로
	private static void cage(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float H = s.size, L = SpaceArts.LOCK, C = SpaceArts.CRUSH; Fr q = Fr.look(a, (float) s.b.x, 0);
		if (t < C) {
			float in = outCubic(t / L), press = smooth((t - L) / (C - L)); double hs = H * (1 + .8 * (1 - in)) * (1 - .93 * press * press); Fr k = q.spin((1 - in) * 1.2 + press * press * 2.6);
			cube(k, hs, .16F, VIOLET, in, INDIGO, .16F * in + .34F * press, glow, solid); cube(k.spin(-press * 3.4).pitch(press * 2.2), hs * .62, .09F, CYAN, in * .85F, DEEP, .12F * in, glow, solid);
			for (int i = 0; i < 8; i++) { int[] v = CORNER[i]; strip(glow, k.at(v[0] * hs, v[1] * hs, v[2] * hs), k.at(v[0] * hs * .3, v[1] * hs * .3, v[2] * hs * .3), .08F, .03F, PINK, .7F * in, .2F * in); }
			for (int f = 1; f < 4; f++) for (int sd = -1; sd <= 1; sd += 2) { double g = (f / 2.0 - 1) * hs; float al = .3F * in; strip(glow, k.at(-hs, g, sd * hs), k.at(hs, g, sd * hs), .04F, .04F, VIOLET, al, al); strip(glow, k.at(g, -hs, sd * hs), k.at(g, hs, sd * hs), .04F, .04F, VIOLET, al, al); strip(glow, k.at(sd * hs, g, -hs), k.at(sd * hs, g, hs), .04F, .04F, CYAN, al, al); strip(glow, k.at(sd * hs, -hs, g), k.at(sd * hs, hs, g), .04F, .04F, CYAN, al, al); }
			for (int i = 0; i < 14; i++) { float x = (t * .09F + h(i, 3)) % 1; double an = h(i, 4) * TAU, r = H * 1.9 * (1 - x); puff(glow, a.add(Math.cos(an) * r, (h(i, 5) - .5) * H * 1.6 * (1 - x), Math.sin(an) * r), .13F, i % 2 == 0 ? CYAN : VIOLET, x * in); }
			puff(glow, a, (float) (.4 + 1.8 * press), WHITE, press);
			return;
		}
		float x = t - C, u = x / (s.life - C);
		if (x < 6) { puff(glow, a, H * (.6F + x * .22F), WHITE, 1 - x / 6); puff(glow, a, H * (1 + x * .2F), VIOLET, .8F * (1 - x / 6)); for (int i = 0; i < 8; i++) { int[] v = CORNER[i]; Vec3 d = q.at(v[0], v[1], v[2]).subtract(a); glowLine(glow, a, a.add(d.scale(H * (.5 + x * .22))), .22F * (1 - x / 6), i % 2 == 0 ? CYAN : VIOLET, 1 - x / 6, true, false); } }
		cube(q.spin(u), H * (.3 + 1.2 * outCubic(u * 1.4F)), .12F * (1 - u), CYAN, 1 - smooth(u * 1.4F), DEEP, 0, glow, solid); shatter(a, H * 1.25F, 34, x, s.life - C, 17, VIOLET, glow, solid);
	}

	// ================================================================ 점멸: 토막 난 잔상과 이어진 틈
	private static void blink(Fx1 s, Vec3 a, Vec3 b, float t, List<float[]> glow, List<float[]> solid) {
		float u = t / s.life, al = 1 - smooth((u - .3F) / .7F);
		for (int e = 0; e < 2; e++) {
			Vec3 c = e == 0 ? a : b; Fr q = Fr.of(c, new Vec3(b.x - a.x, 0, b.z - a.z)); float k = e == 0 ? 1 - .75F * smooth(u * 1.5F) : .3F + .7F * outCubic(u * 3);
			for (int i = 0; i < 7; i++) { double y = -.85 + i * .29, off = (h(i, e + 3) - .5) * 2.6 * (e == 0 ? u : 1 - outCubic(u * 3)), w = .36 * k; Vec3 l0 = q.at(off - w, y, 0), r0 = q.at(off + w, y, 0), r1 = q.at(off + w, y + .24, 0), l1 = q.at(off - w, y + .24, 0); quad(solid, l0, r0, r1, l1, i % 2 == 0 ? DEEP : INDIGO, .7F * al); quad(glow, l0, r0, r1, l1, i % 2 == 0 ? VIOLET : CYAN, .55F * al); }   // 가로로 토막 난 사람 꼴
			cube(q.spin(t * .12 * (e == 0 ? 1 : -1)), 1.25 * (e == 0 ? 1.1 - .9 * outCubic(u * 1.6F) : .25 + 1.1 * outCubic(u * 1.6F)), .08F, e == 0 ? VIOLET : CYAN, al, INDIGO, .12F * al, glow, solid);
			shatter(c, 2.1F, 12, t, s.life, 50 + e * 20, e == 0 ? VIOLET : CYAN, glow, solid);
		}
		glowLine(glow, a, b, .3F * (1 - u) * (1 - u), CYAN, al, false, true);
	}

	// ================================================================ 거울 차원: 몸 둘레를 도는 거울 여섯
	private static void mirror(Fx1 s, Vec3 cam, float now, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (e == null) return;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), in = Math.min(outCubic(t / 10), Mth.clamp((s.life - t) / 12, 0, 1)); boolean own = e == mc.player && mc.options.getCameraType().isFirstPerson(); Vec3 c = e.getPosition(pt).subtract(cam);
		for (int i = 0; i < 6; i++) {
			double a = now * .035 + i * TAU / 6, r = 2.5 + .12 * Math.sin(now * .1 + i); Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)); Fr q = Fr.of(c.add(d.scale(r)).add(0, 1.15 + .14 * Math.sin(now * .08 + i * 2), 0), d).roll(.1 * Math.sin(now * .05 + i));
			double w = .52 * in, hh = 1.0 * in; float al = (own ? .35F : .8F) * in; if (e == mc.player && !own) al *= .28F + .72F * smooth((float) (d.dot(c.normalize()) + .55) / .7F);   /* 내 몸을 가리는 앞쪽 거울은 흐리게 */ Vec3 p0 = q.at(-w, -hh, 0), p1 = q.at(w, -hh * .86, 0), p2 = q.at(w * .9, hh, 0), p3 = q.at(-w * .84, hh * .9, 0);
			quad(solid, p0, p1, p2, p3, i % 2 == 0 ? INDIGO : DEEP, .3F * al, .55F * al, .3F * al, .5F * al); quad(glow, p0, p1, p2, p3, i % 2 == 0 ? VIOLET : CYAN, .35F * al, .06F * al, .4F * al, .08F * al);
			float x = (now * .025F + i * .31F) % 1.6F; if (x < 1) { double y = hh * (x * 2 - 1); strip(glow, q.at(-w, y - .22, 0), q.at(w, y + .22, 0), .22F, .22F, WHITE, .5F * al, .2F * al); }   // 스쳐 가는 빛
			Vec3[] k = {p0, p1, p2, p3}; for (int j = 0; j < 4; j++) { strip(solid, k[j], k[(j + 1) % 4], .05F, .05F, WHITE, al, al); strip(glow, k[j], k[(j + 1) % 4], .13F, .13F, i % 2 == 0 ? VIOLET : CYAN, .6F * al, .6F * al); }
		}
		Vec3 g = c.add(0, .06, 0); for (int k = 0; k < 2; k++) { double a = now * .03 * (k == 0 ? 1 : -1); Vec3 last = null; for (int j = 0; j <= 4; j++) { Vec3 p = g.add(Math.cos(a + j * TAU / 4) * 2.7 * in, 0, Math.sin(a + j * TAU / 4) * 2.7 * in); if (last != null) flat(glow, last, p, .09F, k == 0 ? VIOLET : CYAN, .8F * in); last = p; } }
	}
	private static void flat(List<float[]> o, Vec3 a, Vec3 b, float w, int col, float al) { Vec3 d = b.subtract(a), s = new Vec3(-d.z, 0, d.x); if (s.lengthSqr() < 1e-8) return; s = s.normalize().scale(w / 2); quad(o, a.subtract(s), a.add(s), b.add(s), b.subtract(s), col, al); }

	// ================================================================ 문: 겹겹의 네모 틀 속 밤하늘
	private static void portal(Vec3 c, Vec3 dir, float R, float t, float life, int col, List<float[]> glow, List<float[]> solid) {
		float in = Math.min(outCubic(t / 5), Mth.clamp((life - t) / 5, 0, 1)); if (in <= .01F) return; Fr q = Fr.of(c, dir); double r = R * in;
		for (int k = 0; k < 3; k++) { Fr f = q.roll(t * .05 + k * .22).move(q.at(0, 0, -.16 * k)); double w = r * (1 - k * .24); if (k == 0) quad(solid, f.at(-w, -w, 0), f.at(w, -w, 0), f.at(w, w, 0), f.at(-w, w, 0), VOID, .94F * in, .8F * in, .94F * in, .8F * in); Vec3 last = f.at(-w, w, .02); for (int j = 0; j < 4; j++) { Vec3 p = f.at(j < 2 ? -w * (j == 0 ? 1 : -1) : w * (j == 2 ? 1 : -1), j < 2 ? -w : w, .02); glowLine(glow, last, p, .16F - k * .04F, k % 2 == 0 ? col : CYAN, in, false, false); last = p; } }
		for (int i = 0; i < 9; i++) { double a = h(i, 60) * TAU + t * .04, d = r * .75 * h(i, 61); puff(glow, q.at(Math.cos(a) * d, Math.sin(a) * d, .04), .07F * R, i % 2 == 0 ? WHITE : col, in * (.4F + .6F * h(i, (int) (t / 3)))); }
		puff(glow, q.at(0, 0, .05), (float) r * .8F, col, .4F * in);
	}

	// ================================================================ 위성 큐브
	private static void satellites(Fx1 s, Vec3 cam, float now, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (e == null) return; int n = (int) s.b.x; Vec3 feet = e.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)); float in = Math.min(outCubic(t / 10), Mth.clamp((s.life - t) / 10, 0, 1));
		for (int k = 0; k < n; k++) {
			Vec3 c = SpaceArts.orbit(feet, now, k, n).subtract(cam); Fr q = Fr.of(c, X).spin(now * .08 + k).pitch(now * .06); int col = k % 2 == 0 ? CYAN : VIOLET; float beat = Math.max(0, 1 - ((t + k * 5) % 16) / 5F);
			cube(q, .34 * in, .06F, col, in, DEEP, .3F * in, glow, solid); box(solid, c, .11F * in, .11F * in, .11F * in, mix(col, 0xFFFFFF, .4F), in); puff(glow, c, .45F + .35F * beat, col, .6F * in);
			for (int j = 1; j < 7; j++) puff(glow, SpaceArts.orbit(feet, now - j * .9, k, n).subtract(cam), .17F * (1 - j / 8F), col, .6F * in * (1 - j / 7F));
		}
	}

	// ================================================================ 특이점: 검은 구멍
	private static void ball(Vec3 c, float r, float al, List<float[]> glow, List<float[]> solid) {   // 어느 쪽에서 봐도 새까만 공 + 빛 고리
		Vec3 n = c.normalize(), u = Y.cross(n).normalize(), v = n.cross(u), front = c.subtract(n.scale(r * .9));
		annulus(solid, front, u, v, 0, r, 0x020108, al, 28); gradRing(glow, front, u, v, r * .94F, r * 1.12F, WHITE, al, .5F * al, 40); gradRing(glow, front, u, v, r * 1.1F, r * 1.75F, VIOLET, .6F * al, 0, 40);
	}
	private static void hole(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float P = SpaceArts.PULL;
		if (t < P + 4) {
			float in = outCubic(t / 10), shut = smooth((t - P + 6) / 9), r = s.size * in * (1 - .9F * shut) * (1 + .04F * Mth.sin(t * .8F)), al = in; Fr q = Fr.look(a, (float) s.b.x, 0).pitch(.32).roll(.22); double sp = t * .2; Vec3 toCam = a.normalize(); ball(a, r, al, glow, solid);   // 공을 먼저 그려야 앞쪽 원반이 그 위에 겹침
			for (int k = 0; k < 5; k++) for (int i = 0; i < 36; i++) {   // 돌며 빨려드는 원반. 구멍 뒤로 가려지는 부분은 그리지 않음
				double a0 = i * TAU / 36, a1 = (i + 1) * TAU / 36, r0 = r * (1.35 + k * .52), r1 = r0 + r * .56; Vec3 p0 = q.at(Math.cos(a0) * r0, 0, Math.sin(a0) * r0), p1 = q.at(Math.cos(a1) * r0, 0, Math.sin(a1) * r0), p2 = q.at(Math.cos(a1) * r1, 0, Math.sin(a1) * r1), p3 = q.at(Math.cos(a0) * r1, 0, Math.sin(a0) * r1), m = p0.add(p2).scale(.5).subtract(a); double dp = m.dot(toCam);
				if (dp > 0 && m.subtract(toCam.scale(dp)).length() < r * 1.02) continue;
				double sw = a0 * 2 - sp * (3.4 - k * .4) + k * 1.1; float b = (.35F + .65F * (float) Math.pow(.5 + .5 * Math.sin(sw), 2)) * al * (1 - k * .17F); int col = k == 0 ? WHITE : k == 1 ? CYAN : k < 4 ? VIOLET : INDIGO; quad(glow, p0, p1, p2, p3, col, b, b, b * .7F, b * .7F); if (k > 0) quad(solid, p0, p1, p2, p3, mix(DEEP, col, .4F), .35F * b, .35F * b, .15F * b, .15F * b);
			}
			for (int i = 0; i < 26; i++) { float x = (t * (.018F + .02F * h(i, 1)) + h(i, 2)) % 1; double an = h(i, 3) * TAU + x * x * 7, d = SpaceArts.HOLE_R * 1.1 * (1 - x) + r * .7; Vec3 p = a.add(Math.cos(an) * d, (h(i, 4) - .55) * 4.5 * (1 - x), Math.sin(an) * d); if (i % 3 == 0) shard(glow, solid, p, .16F + .2F * h(i, 5), i, t, i % 2 == 0 ? CYAN : VIOLET, x * al); else { Vec3 b = a.add(Math.cos(an - .16) * (d + .5), (h(i, 4) - .55) * 4.5 * (1 - x + .05), Math.sin(an - .16) * (d + .5)); strip(glow, b, p, .02F, .1F, i % 2 == 0 ? CYAN : VIOLET, 0, x * al); } }
			for (int k = 0; k < 3; k++) { float x = 1 - (t * .035F + k / 3F) % 1; Vec3 g = a.subtract(0, 2.7, 0); gradRing(glow, g, X, Z, SpaceArts.HOLE_R * x * .85F, SpaceArts.HOLE_R * x, VIOLET, 0, .5F * (1 - x) * al, 48); }
			return;
		}
		float x = t - P - 4, L = s.life - P - 4, u = x / L;
		if (x < 7) { float f = 1 - x / 7; puff(glow, a, 4.5F + x * 1.2F, WHITE, f); puff(glow, a, 10 + x * 1.5F, VIOLET, .9F * f); gradRing(glow, a, X, Z, x * 1.3F, x * 1.7F + .4F, CYAN, 0, f, 48); for (int i = 0; i < 18; i++) { double an = i * TAU / 18, e = (h(i, 8) - .5) * 2; glowLine(glow, a, a.add(Math.cos(an) * Math.cos(e) * (6 + x * 1.6), Math.sin(e) * (6 + x * 1.6), Math.sin(an) * Math.cos(e) * (6 + x * 1.6)), .5F * f, i % 2 == 0 ? CYAN : PINK, f, true, false); } }
		shatter(a, 9F, 60, x, L, 71, CYAN, glow, solid);
	}

	// ================================================================ 굴절: 몸 앞에서 휘어지는 유리판
	private static void refract(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float u = t / s.life, al = 1 - smooth((u - .25F) / .75F); Fr q = Fr.of(a, s.b);
		for (int k = 0; k < 4; k++) { double w = s.size * (.35 + .28 * k) * (.6 + .5 * outCubic(u * 2)); Fr f = q.roll(k * .39 + u * .5).move(q.at(0, 0, .12 * k)); Vec3 p0 = f.at(-w, -w, 0), p1 = f.at(w, -w, 0), p2 = f.at(w, w, 0), p3 = f.at(-w, w, 0); quad(solid, p0, p1, p2, p3, INDIGO, .22F * al, .05F, .22F * al, .05F); quad(glow, p0, p1, p2, p3, k % 2 == 0 ? CYAN : VIOLET, .25F * al, .04F, .25F * al, .04F); Vec3[] v = {p0, p1, p2, p3}; for (int j = 0; j < 4; j++) glowLine(glow, v[j], v[(j + 1) % 4], .09F, k % 2 == 0 ? CYAN : VIOLET, al, false, false); }
		if (t < 5) puff(glow, a, 1.6F, WHITE, 1 - t / 5); shatter(a, 1.8F, 10, t, s.life, 33, CYAN, glow, solid);
	}

	// ================================================================ 차원 붕괴
	/** 깨지는 벽: 반구를 이루는 유리판. 금이 가다가 한꺼번에 날아감 */
	private static void collapse(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float R = s.size, SL = SpaceArts.SEAL, HU = SpaceArts.HUSH, BR = SpaceArts.BREAK; int seed = (int) s.b.z; Vec3 top = a.add(0, 7.5, 0);
		float in = outCubic(t / SL), out = 1 - smooth((t - BR - 30) / (s.life - BR - 30)), crack = smooth((t - SL) / (BR - SL)), burst = t - BR;
		// 바닥: 원근으로 가라앉은 네모 격자
		Vec3 g = a.add(0, .08, 0); float fl = in * (burst > 0 ? 1 - smooth(burst / 20) : 1);
		if (fl > .01F) { annulus(solid, g, X, Z, 0, R * in, VOID, .5F * fl, 40); for (int i = -6; i <= 6; i++) { double q = i * R / 6.5, w = Math.sqrt(Math.max(0, R * R - q * q)) * in; flat(glow, g.add(q, .03, -w), g.add(q, .03, w), .07F, i % 2 == 0 ? VIOLET : INDIGO, .7F * fl); flat(glow, g.add(-w, .03, q), g.add(w, .03, q), .07F, i % 2 == 0 ? VIOLET : INDIGO, .7F * fl); } gradRing(glow, g.add(0, .05, 0), X, Z, R * in * .95F, R * in, CYAN, .2F * fl, fl, 64); gradRing(glow, g.add(0, .05, 0), X, Z, R * in, R * in * 1.12F, VIOLET, .7F * fl, 0, 64); }
		// 벽: 유리판 반구
		int rows = 5, cols = 16;
		for (int j = 0; j < rows; j++) for (int i = 0; i < cols; i++) {
			int id = j * cols + i; double a0 = i * TAU / cols, a1 = (i + 1) * TAU / cols, e0 = j * Math.PI / 2 / rows, e1 = (j + 1) * Math.PI / 2 / rows; float show = Mth.clamp((in * rows * 1.4F - j) / 1.4F, 0, 1); if (show <= 0) continue;
			Vec3 p0 = dome(a, R, a0, e0), p1 = dome(a, R, a1, e0), p2 = dome(a, R, a1, e1), p3 = dome(a, R, a0, e1), m = p0.add(p2).scale(.5); int col = id % 3 == 0 ? CYAN : VIOLET;
			if (burst < 0) {
				float al = show * .55F, fl2 = .5F + .5F * Mth.sin(t * .15F + id * 1.7F); quad(glow, p0, p1, p2, p3, col, .1F * al, .22F * al * fl2, .05F * al, .22F * al * fl2); strip(glow, p0, p1, .07F, .07F, col, al, al); strip(glow, p0, p3, .07F, .07F, col, al, al);
				if (h(id, seed) < crack) { float k = Math.min(1, (crack - h(id, seed)) * 5); Vec3 z = m; for (int n = 0; n < 5; n++) { Vec3 to = switch (n) { case 0 -> p0.lerp(p1, h(id, 11)); case 1 -> p1.lerp(p2, h(id, 12)); case 2 -> p2.lerp(p3, h(id, 13)); case 3 -> p3.lerp(p0, h(id, 14)); default -> p0; }; strip(glow, z, z.lerp(to, k), .11F, .04F, WHITE, .95F * show, .7F * show); } quad(glow, p0, p1, p2, p3, WHITE, .06F * k); }
			} else { Vec3 d = m.subtract(a).normalize(); double v = .32 + .4 * h(id, 21); float al = 1 - smooth(burst / (26 + 20 * h(id, 22))); for (int n = 0; n < 2; n++) { Vec3 w = n == 0 ? m : p0.lerp(p1, .7); shard(glow, solid, w.add(d.scale(v * burst * (1 - burst * .006) * (n == 0 ? 1 : 1.3))).add(0, .05 * burst - .008 * burst * burst, 0), 1.35F - n * .5F, id * 2 + n, burst, col, al); } }
		}
		// 거대한 테서랙트
		if (burst < 0) { float up = outCubic((t - 6) / 26F), hush = smooth((t - HU) / (BR - HU)); double turn = t < HU ? t * .035 + Math.pow(Math.max(0, t - 30) / 60.0, 2) * 3 : HU * .035 + 3.63 + (t - HU) * .006; tesseract(top, 5.4 * up * (1 - .72 * hush * hush), turn, .22F, up, VIOLET, CYAN, glow, solid); puff(glow, top, 3 + 3 * hush, VIOLET, .5F * up); if (hush > 0) { ball(top, 1.4F * hush, hush, glow, solid); } }
		// 허공을 가르는 칼자국
		for (int i = 0; i < 26; i++) { float x = t - SL - i * 2.9F; if (x < 0 || x > 13 || t > BR) continue; double an = h(i, seed + 1) * TAU, d = R * .72 * Math.sqrt(h(i, seed + 2)); Vec3 c = a.add(Math.cos(an) * d, .8 + 5.5 * h(i, seed + 3), Math.sin(an) * d); cut(c, Fr.look(c, h(i, seed + 4) * 360, h(i, seed + 5) * 60 - 30).roll(h(i, seed + 6) * Math.PI), 6 + 5 * h(i, seed + 7), x, 13, i % 2 == 0 ? VIOLET : PINK, glow, solid); }
		// 깨진 뒤: 빛 폭발과 천천히 떨어지는 조각
		if (burst >= 0) {
			if (burst < 12) { float f = 1 - burst / 12; puff(glow, top, 5 + burst * 1.4F, WHITE, f); puff(glow, top, 10 + burst * 1.4F, VIOLET, .8F * f); for (int i = 0; i < 18; i++) { double an = i * TAU / 18, e = (h(i, 81) - .5) * 2.6; glowLine(glow, top, top.add(Math.cos(an) * Math.cos(e) * (8 + burst * 1.6), Math.sin(e) * (8 + burst * 1.6), Math.sin(an) * Math.cos(e) * (8 + burst * 1.6)), .5F * f, i % 3 == 0 ? CYAN : i % 3 == 1 ? PINK : VIOLET, f, true, false); } }
			tesseract(top, 2 + burst * 1.3, t * .06, .2F, 1 - smooth(burst / 16), CYAN, PINK, glow, solid);
			for (int i = 0; i < 46; i++) { float y = 13 - (burst * (.18F + .16F * h(i, 91)) + h(i, 92) * 5); if (y < .2F) y = .2F; double an = h(i, 93) * TAU, d = R * Math.sqrt(h(i, 94)); shard(glow, solid, a.add(Math.cos(an) * d, y, Math.sin(an) * d), .22F + .3F * h(i, 95), i + 300, y <= .2F ? 0 : burst, i % 2 == 0 ? CYAN : VIOLET, Math.min(1, burst / 5) * out); }
		}
	}
	private static Vec3 dome(Vec3 a, double R, double an, double e) { return a.add(Math.cos(an) * Math.cos(e) * R, Math.sin(e) * R * .95, Math.sin(an) * Math.cos(e) * R); }
}
