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

/** 용제 연출: 발톱 자국·숨결·날개·솟는 송곳니·하늘을 휘감는 용. 모두 색 사각형으로 그림 */
public final class DragonFx {
	private DragonFx() {}

	private record Fx1(int kind, Vec3 a, Vec3 b, float size, int color, float life, int flags, long born) {}
	private static final List<Fx1> LIVE = new ArrayList<>();
	private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
	private static final int SCALE = 0x5A1518, RIDGE = 0x2A0A10, BELLY = 0xE8B070, BONE = 0xF4E6C8, HORN = 0xFFE2A0, EMBER = 0xFF7A2E, CRIMSON = 0xFF3524, GOLD = 0xFFC94A, HOT = 0xFFF2C8, SMOKE = 0x2A1210;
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
	/** 네모꼴 통: 뒤(z0) 단면 → 앞(z1) 단면. 단면은 {반폭, 아래 y, 위 y} */
	private static void block(List<float[]> o, Fr q, double z0, double w0, double lo0, double hi0, double z1, double w1, double lo1, double hi1, int top, int side, int bot, float al) {
		Vec3 a = q.at(-w0, lo0, z0), b = q.at(w0, lo0, z0), c = q.at(w0, hi0, z0), d = q.at(-w0, hi0, z0), e = q.at(-w1, lo1, z1), f = q.at(w1, lo1, z1), g = q.at(w1, hi1, z1), h = q.at(-w1, hi1, z1);
		quad(o, d, c, g, h, top, al); quad(o, a, b, f, e, bot, al); quad(o, b, c, g, f, side, al); quad(o, a, d, h, e, side, al);
		quad(o, e, f, g, h, shade(side, .9F), al); quad(o, a, b, c, d, shade(side, .7F), al);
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

	// ================================================================ 용
	/** path(0) = 머리, path(i) = i번째 마디. 몸통·등지느러미·배 비늘·앞뒷발·꼬리 갈기 */
	private static void dragon(DoubleFunction<Vec3> path, int n, float k, float jaw, float al, float time, List<float[]> glow, List<float[]> solid) {
		Vec3[] p = new Vec3[n + 1]; for (int i = 0; i <= n; i++) p[i] = path.apply(i);
		final int M = 6; Vec3[] last = null; Fr lf = null;
		for (int i = 0; i <= n; i++) {
			Vec3 d = i == 0 ? p[0].subtract(p[1]) : i == n ? p[n - 1].subtract(p[n]) : p[i - 1].subtract(p[i + 1]); Fr q = Fr.of(p[i], d);
			float t = i / (float) n, r = k * (t < .12F ? .62F + t * 3.2F : 1F * (float) Math.pow(1 - (t - .12F) / .88F, .62F)) * .95F; if (i == n) r = .02F;
			Vec3[] c = new Vec3[M]; for (int j = 0; j < M; j++) { double a = j * TAU / M + Math.PI / 6; c[j] = q.at(Math.cos(a) * r * .92, Math.sin(a) * r, 0); }
			if (last != null) {
				boolean band = i % 2 == 0;
				for (int j = 0; j < M; j++) { int side = j == 0 || j == 1 ? shade(SCALE, band ? 1.12F : .9F) : j == 3 || j == 4 ? mix(BELLY, CRIMSON, band ? .12F : .34F) : shade(SCALE, band ? .72F : .56F); quad(solid, last[j], last[(j + 1) % M], c[(j + 1) % M], c[j], mix(side, EMBER, .12F * (1 - t)), al); }
				// 등지느러미와 이글거리는 등줄기
				double fh = r * (.75 + .35 * Math.sin(i * 1.9)); Vec3 b0 = lf.at(0, r * .92, 0), b1 = q.at(0, r * .92, 0), tip = b1.add(q.u.scale(fh * 1.25)).subtract(q.f.scale(r * .75));
				quad(solid, b0, b1, tip, tip, band ? 0xC23A1C : 0x8E1E18, al); strip(glow, b1, tip, .1F * k, .02F, GOLD, .75F * al, .3F * al);
				if (band) for (int sd = -1; sd <= 1; sd += 2) strip(glow, lf.at(sd * r * .86, -r * .32, 0), q.at(sd * r * .86, -r * .32, 0), .13F * k, .13F * k, EMBER, .55F * al, .55F * al);
				if (n > 20 && (i == n * 2 / 9 || i == n * 5 / 9)) for (int sd = -1; sd <= 1; sd += 2) {   // 앞발·뒷발: 뒤로 젖힌 다리 + 갈고리 셋
					Vec3 hip = q.at(sd * r * .8, -r * .4, 0), knee = q.at(sd * r * 1.9, -r * 1.1, -r * .9), paw = q.at(sd * r * 1.6, -r * 2.0, r * .2 + Math.sin(time * .2 + i) * r * .3);
					horn(solid, hip, knee.subtract(hip), Vec3.ZERO, knee.distanceTo(hip) * 1.5, r * .42, SCALE, 0x7A2018, al, 2); horn(solid, knee, paw.subtract(knee), Vec3.ZERO, paw.distanceTo(knee) * 1.35, r * .3, SCALE, 0x7A2018, al, 2);
					for (int f = -1; f <= 1; f++) horn(solid, paw, q.f.add(q.r.scale(f * .5)).add(q.u.scale(-.2)), q.u.scale(-.5), r * .85, r * .13, BONE, HOT, al, 2);
				}
			}
			last = c; lf = q;
		}
		Fr tail = Fr.of(p[n], p[n - 1].subtract(p[n])); for (int i = 0; i < 5; i++) { double a = (i - 2) * .38; strip(glow, p[n], tail.at(Math.sin(a) * k * 1.6, Math.sin(time * .3 + i) * .2 * k, -Math.cos(a) * k * 2.4), .55F * k, .02F, i % 2 == 0 ? EMBER : GOLD, .7F * al, .1F * al); }
		head(Fr.of(p[0], p[0].subtract(p[1])).move(0, k * .12, k * .5), k, jaw, al, time, glow, solid);
	}

	/** 용의 머리. k = 크기, jaw = 벌린 정도(0~1) */
	private static void head(Fr q, float k, float jaw, float al, float time, List<float[]> glow, List<float[]> solid) {
		int top = 0x7A1C1A, side = 0x5C1417, low = 0x9A3A22; Fr up = q.pitch(-jaw * .28);
		block(solid, up, -.7 * k, .62 * k, -.28 * k, .55 * k, .45 * k, .66 * k, -.12 * k, .62 * k, top, side, RIDGE, al);          // 뒤통수
		block(solid, up, .45 * k, .54 * k, -.12 * k, .52 * k, 1.75 * k, .33 * k, -.06 * k, .26 * k, shade(top, 1.1F), side, RIDGE, al);   // 주둥이
		block(solid, up, 1.45 * k, .36 * k, .1 * k, .4 * k, 1.86 * k, .27 * k, .06 * k, .32 * k, 0xA83420, top, RIDGE, al);           // 콧등
		Fr dn = q.move(0, -.14 * k, -.1 * k).pitch(jaw * .62);
		block(solid, dn, 0, .52 * k, -.3 * k, -.02 * k, 1.62 * k, .24 * k, -.16 * k, .02 * k, 0xC0402A, low, BELLY, al);
		if (jaw > .15F) puff(glow, q.at(0, -.05 * k, .7 * k), k * (.7F + .5F * jaw), EMBER, .8F * jaw * al);
		for (int sd = -1; sd <= 1; sd += 2) {
			for (int i = 0; i < 5; i++) { double z = (.62 + i * .24) * k, w = (.5 - i * .045) * k; horn(solid, up.at(sd * w, -.08 * k, z), up.u.scale(-1), up.f.scale(-.15), (i == 3 ? .36 : .22) * k, .07 * k, BONE, HOT, al, 1); if (i < 4) horn(solid, dn.at(sd * w * .86, .0, z), dn.u, dn.f.scale(-.15), (i == 3 ? .3 : .18) * k, .06 * k, BONE, HOT, al, 1); }
			// 눈썹뼈와 눈
			block(solid, up.move(sd * .5 * k, .5 * k, .5 * k), -.5 * k, .13 * k, -.05 * k, .2 * k, .32 * k, .1 * k, -.08 * k, .06 * k, 0xB04020, RIDGE, RIDGE, al);
			Vec3 eye = up.at(sd * .6 * k, .32 * k, .56 * k); puff(glow, eye, .34F * k, GOLD, al); puff(glow, eye, .16F * k, 0xFFFFFF, al); strip(glow, eye, up.at(sd * .95 * k, .5 * k, -.5 * k), .16F * k, .02F, GOLD, .6F * al, 0);
			// 큰 뿔 · 작은 뿔 · 볼 가시
			horn(solid, up.at(sd * .4 * k, .5 * k, -.35 * k), up.f.scale(-1).add(up.u.scale(.55)).add(up.r.scale(sd * .35)), up.u.scale(.42).add(up.f.scale(.12)), 1.9 * k, .2 * k, 0x8A5A34, HORN, al, 5);
			horn(solid, up.at(sd * .56 * k, .2 * k, -.5 * k), up.f.scale(-1).add(up.r.scale(sd * .7)), up.u.scale(.25), 1.05 * k, .14 * k, 0x8A5A34, HORN, al, 3);
			for (int i = 0; i < 3; i++) horn(solid, q.at(sd * .55 * k, (.05 - i * .17) * k, (-.35 - i * .06) * k), q.f.scale(-1).add(q.r.scale(sd * (.9 - i * .15))).add(q.u.scale(-.25 * i)), q.f.scale(-.2), (.8 - i * .15) * k, .11 * k, 0xA02A1C, EMBER, al, 2);
			Vec3 w0 = up.at(sd * .3 * k, .05 * k, 1.7 * k);   // 수염
			for (int i = 1; i <= 7; i++) { double z = i / 7.0; Vec3 w1 = up.at(sd * (.3 + z * 1.5 + .2 * Math.sin(time * .25 + i * .8)) * k, (.05 + .35 * Math.sin(time * .2 - i * .7) * z - z * .3) * k, (1.7 - z * z * 3.2) * k); strip(glow, w0, w1, .12F * k * (1.1F - (float) z), .1F * k * (1.1F - (float) z), GOLD, .8F * al, .7F * al); w0 = w1; }
		}
		for (int i = 0; i < 9; i++) { double a = (i - 4) * .34; Vec3 m = q.at(Math.sin(a) * .55 * k, Math.cos(a) * .55 * k, -.6 * k); strip(glow, m, m.add(q.r.scale(Math.sin(a) * 1.1 * k)).add(q.u.scale((Math.cos(a) * .9 + .15 * Math.sin(time * .35 + i * 1.7)) * k)).subtract(q.f.scale((1.7 + .3 * Math.sin(time * .3 + i)) * k)), .5F * k, .03F, i % 2 == 0 ? CRIMSON : EMBER, .75F * al, .05F * al); }   // 불꽃 갈기
	}

	// ================================================================ 좌클릭: 발톱 자국 셋
	private static void claw(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		Fr q = Fr.yaw(a, (float) s.b.x).pitch(Math.toRadians(s.b.y)); q = q.roll(Math.toRadians(s.b.z));
		int fly = s.flags; if (fly > 0) q = q.move(0, 0, Math.min(fly, t * 1.4));
		float R = s.size, open = fly > 0 ? 1 : outCubic(t / 3.2F), fade = fly > 0 ? Math.min(1, (s.life - t) / 5F) : 1 - smooth((t - 3) / (s.life - 3));
		for (int k = -1; k <= 1; k++) {
			double off = k * R * .34, rr = R * (k == 0 ? 1 : .86); int N = 14;
			Vec3 p = null; float lw = 0, le = 0;
			for (int i = 0; i <= N * open + .01; i++) {
				float u = i / (float) N; double th = (u - .5) * 2.3; Vec3 c = q.at(Math.sin(th) * rr, off + Math.cos(th) * .1 * R * k, Math.cos(th) * rr * .55 - .3 * R);
				float w = (float) Math.sin(Math.PI * Mth.clamp(u * .92F + .06F, 0, 1)) * .3F * R / 2.4F, e = fade * (fly > 0 ? 1 : .35F + .65F * u);
				if (p != null) {
					Vec3 v0 = q.u.scale(lw), v1 = q.u.scale(w);
					quad(solid, p.subtract(v0.scale(1.25)), p.add(v0.scale(1.25)), c.add(v1.scale(1.25)), c.subtract(v1.scale(1.25)), 0x5A0A08, .55F * le, .55F * le, .55F * e, .55F * e);
					quad(glow, p.subtract(v0.scale(1.8)), p.add(v0.scale(1.8)), c.add(v1.scale(1.8)), c.subtract(v1.scale(1.8)), CRIMSON, .4F * le, .4F * le, .4F * e, .4F * e);
					quad(glow, p.subtract(v0), p.add(v0), c.add(v1), c.subtract(v1), EMBER, .9F * le, .9F * le, .9F * e, .9F * e);
					quad(glow, p.subtract(v0.scale(.35)), p.add(v0.scale(.35)), c.add(v1.scale(.35)), c.subtract(v1.scale(.35)), HOT, le, le, e, e);
				}
				p = c; lw = w; le = e;
			}
			for (int i = 0; i < 5; i++) { double th = (h(i, k + 7) - .5) * 2.2, z = t * (.05 + .1 * h(i, k + 20)); puff(glow, q.at(Math.sin(th) * rr, off + (h(i, k + 40) - .5) * t * .12, Math.cos(th) * rr * .55 - .3 * R + z).add(0, t * .02, 0), .16F * R / 2.4F * fade, GOLD, fade); }
		}
	}

	// ================================================================ 숨결: 입 앞에서 뿜는 불 (서 있는 방향을 따라감)
	private static void flame(Fr m, float t, float end, float range, float spread, int n, float k, List<float[]> glow, List<float[]> solid) {
		for (int i = 0; i < n; i++) {
			float life = 11 + 4 * h(i, 1), period = life + 1, b = h(i, 2) * period; float x = t - b; if (x < 0) continue; int loop = (int) (x / period); x -= loop * period; if (t - x > end || x > life) continue;
			float u = x / life, z = range * outCubic(u * .75F) * 1.02F; double a = h(i + loop * 97, 3) * TAU, r = Math.sqrt(h(i + loop * 97, 4)) * spread * z;
			Vec3 p = m.at(Math.cos(a) * r, Math.sin(a) * r * .8 + u * u * .8, .3 + z); float sz = k * (.22F + 1.0F * u), al = 1 - smooth((u - .45F) / .55F);
			int c = u < .3F ? mix(HOT, GOLD, u / .3F) : u < .65F ? mix(GOLD, EMBER, (u - .3F) / .35F) : mix(EMBER, 0xC01808, (u - .65F) / .35F);
			puff(glow, p, sz * 1.5F, c, .62F * al); if (i % 3 == 0) puff(glow, p, sz * .6F, HOT, .6F * al * (1 - u)); if (i % 4 == 0 && u > .55F) puff(solid, p.add(0, .4, 0), sz * 1.1F, SMOKE, .35F * al);
		}
	}
	private static void breath(Fx1 s, Vec3 cam, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (e == null) return;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false); boolean own = e == mc.player && mc.options.getCameraType().isFirstPerson(); Vec3 d = e.getViewVector(pt);
		Fr m = Fr.of(e.getEyePosition(pt).subtract(cam).add(0, own ? -.45 : -.1, 0), d); float end = DragonArts.BREATHE, in = smooth(t / 6F), out = 1 - smooth((t - end) / 9F);
		for (int i = 0; i < 2; i++) { Fr r = m.move(0, 0, 1.0 + i * .7); float R = (.75F + i * .45F) * in * out; annulus(glow, r.c, r.r, r.u, R * .86F, R, i == 0 ? GOLD : EMBER, .8F, 20); for (int j = 0; j < 6; j++) { double a = j * TAU / 6 + t * (i == 0 ? .12 : -.09); strip(glow, r.at(Math.cos(a) * R, Math.sin(a) * R, 0), r.at(Math.cos(a) * R * 1.35, Math.sin(a) * R * 1.35, .15), .16F, .02F, GOLD, .9F, .2F); } }
		if (t < 7) { puff(glow, m.at(0, 0, 1), 1.4F * in, GOLD, .7F); for (int i = 0; i < 10; i++) { double a = h(i, 9) * TAU, r = 2.4 * (1 - t / 7); strip(glow, m.at(Math.cos(a) * r, Math.sin(a) * r, 1 + r * .4), m.at(Math.cos(a) * r * .7, Math.sin(a) * r * .7, 1), .08F, .02F, EMBER, .8F, .2F); } return; }
		flame(m.move(0, 0, .8), t - 6, end - 6, s.size, .4F, 150, 1.1F, glow, solid);
	}

	// ================================================================ 날개 (용혈 각성 · 비룡 강하)
	private static void wings(Fx1 s, Vec3 cam, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (!(e instanceof net.minecraft.world.entity.LivingEntity le) || e.isInvisible()) return;
		if (e == mc.player && mc.options.getCameraType().isFirstPerson()) return;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), in = outCubic(t / 9F) * (1 - smooth((t - s.life + 10) / 10F)); if (in <= .01F) return;
		Fr q = Fr.yaw(e.getPosition(pt).subtract(cam).add(0, e.isCrouching() ? 1.05 : 1.3, 0), Mth.rotLerp(pt, le.yBodyRotO, le.yBodyRot)).move(0, 0, -.2);
		boolean air = !e.onGround(); double beat = Math.sin(t * (air ? .55 : .14)) * (air ? .5 : .13); float k = s.size * (.35F + .65F * in);
		for (int sd = -1; sd <= 1; sd += 2) {
			double lift = .5 + beat + (1 - in) * .9; Vec3 sh = q.at(sd * .16, 0, 0), el = q.at(sd * .75 * k, (.55 * Math.sin(lift) + .15) * k, -.35 * k), wr = q.at(sd * (1.15 + .35 * Math.cos(lift)) * k, (.95 * Math.sin(lift) + .4) * k, -.3 * k);
			Vec3[] f = new Vec3[5];
			for (int i = 0; i < 5; i++) { double a = lift * .9 + .35 - i * .47, len = (2.0 - i * .16) * k; f[i] = wr.add(q.r.scale(sd * Math.cos(a) * len)).add(q.u.scale(Math.sin(a) * len - i * .05 * k)).add(q.f.scale((-.25 - i * .1) * k)); }
			Vec3 root = q.at(sd * .15, -.55 * k, -.25 * k);
			for (int i = 0; i < 5; i++) {   // 막: 손가락뼈 사이마다 안으로 파인 가장자리
				Vec3 a = f[i], b = i < 4 ? f[i + 1] : root, mid = a.add(b).scale(.5).add(wr.subtract(a.add(b).scale(.5)).scale(.24)); int c = mix(0xA81C14, 0x5A0C14, i / 5F);
				quad(solid, wr, a, mid, b, c, .9F * in, .78F * in, .82F * in, .78F * in); quad(glow, wr, a, mid, b, i % 2 == 0 ? EMBER : CRIMSON, .05F * in, .5F * in, .22F * in, .5F * in);
				strip(glow, a, mid, .05F * k, .04F * k, GOLD, .8F * in, .5F * in); strip(glow, mid, b, .04F * k, .05F * k, GOLD, .5F * in, .8F * in);
				horn(solid, wr, a.subtract(wr), Vec3.ZERO, a.distanceTo(wr), .055 * k, 0x8A2418, HORN, in, 1);
			}
			quad(solid, sh, el, wr, root, 0x7A1414, .9F * in); horn(solid, sh, el.subtract(sh), Vec3.ZERO, el.distanceTo(sh) * 1.25, .12 * k, SCALE, 0xA83020, in, 2); horn(solid, el, wr.subtract(el), Vec3.ZERO, wr.distanceTo(el) * 1.3, .1 * k, SCALE, 0xA83020, in, 2);
			horn(solid, wr, q.u.add(q.r.scale(sd * -.2)), q.f.scale(.5), .42 * k, .07 * k, BONE, HOT, in, 2);
			for (int i = 0; i < 4; i++) { float x = (t * .06F + h(i, sd + 3)) % 1; Vec3 p = f[i].add(0, -x * 1.2, 0); puff(glow, p, .14F * k * (1 - x), i % 2 == 0 ? GOLD : EMBER, .9F * in); }
		}
	}

	// ================================================================ 비룡 강하: 갈라진 땅과 불기둥
	private static void cracks(Vec3 c, float R, int n, float t, float fade, int seed, List<float[]> glow, List<float[]> solid) {
		float grow = outCubic(t / 5F);
		for (int i = 0; i < n; i++) {
			double a = (i + h(i, seed) * .6) * TAU / n; Vec3 p = c.add(Math.cos(a) * .4, 0, Math.sin(a) * .4); int seg = 5;
			for (int j = 1; j <= seg; j++) { float u = j / (float) seg; if (u > grow + .2F) break; a += (h(i * 7 + j, seed + 1) - .5) * .5; double r = R * (.75 + .35 * h(i, seed + 2)) * u; Vec3 q = c.add(Math.cos(a) * r, 0, Math.sin(a) * r); float w = .5F * (1 - u * .8F); flat(solid, p, q, w * 1.5F, 0x1A0606, .8F * fade); flat(glow, p, q, w, CRIMSON, .8F * fade); flat(glow, p.add(0, .01, 0), q.add(0, .01, 0), w * .4F, HOT, fade * fade); p = q; }
		}
	}
	private static void flat(List<float[]> o, Vec3 a, Vec3 b, float w, int col, float al) { Vec3 d = b.subtract(a), s = new Vec3(-d.z, 0, d.x); if (s.lengthSqr() < 1e-8) return; s = s.normalize().scale(w / 2); quad(o, a.subtract(s), a.add(s), b.add(s), b.subtract(s), col, al); }
	private static void pillar(Vec3 c, float x, float life, float h, float r, int seed, List<float[]> glow) {
		if (x < 0 || x > life) return; float u = x / life, up = outCubic(u * 2.2F), al = 1 - smooth((u - .35F) / .65F);
		for (int i = 0; i < 4; i++) { Vec3 a = c.add((h(i, seed) - .5) * r, 0, (h(i, seed + 1) - .5) * r); strip(glow, a, a.add((h(i, seed + 2) - .5) * r, h * up * (.6 + .4 * h(i, seed + 3)), (h(i, seed + 4) - .5) * r), r * (1.3F - .8F * u), .05F, i % 2 == 0 ? EMBER : GOLD, .75F * al, .05F); }
		for (int i = 0; i < 5; i++) { float q = (u + h(i, seed + 5)) % 1; puff(glow, c.add((h(i, seed + 6) - .5) * r * 1.6, h * up * q, (h(i, seed + 7) - .5) * r * 1.6), r * (.9F - .6F * q), mix(GOLD, CRIMSON, q), .8F * al); }
	}
	private static void slam(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		Vec3 c = a.add(0, .07, 0); float R = s.size, fade = 1 - smooth((t - 12) / (s.life - 12));
		cracks(c, R * 1.15F, 11, t, fade, 3, glow, solid);
		for (int i = 0; i < 3; i++) { float x = t - i * 2.5F; if (x < 0) continue; float r = R * (1.1F + i * .15F) * outCubic(x / 9F), al = 1 - smooth(x / 12F); gradRing(glow, c.add(0, .05 + i * .04, 0), X, Z, r * .72F, r, i == 1 ? GOLD : EMBER, 0, .85F * al, 40); }
		if (t < 8) { float u = t / 8; puff(glow, a.add(0, .8, 0), R * .75F * outCubic(u * 1.6F), GOLD, 1 - u); puff(glow, a.add(0, .8, 0), R * .35F, 0xFFFFFF, 1 - u); }
		for (int i = 0; i < 9; i++) { double q = i * TAU / 9 + .3; float x = t - 1 - 3 * h(i, 5); pillar(c.add(Math.cos(q) * R * .72, 0, Math.sin(q) * R * .72), x, 17, 3.6F + 2 * h(i, 6), .8F, i * 11, glow); }
		for (int i = 0; i < 26; i++) { double q = h(i, 11) * TAU; float v = .16F + .24F * h(i, 12), y = t * (.42F * h(i, 13) + .12F) - t * t * .018F; if (y < -.2F) continue; box(solid, a.add(Math.cos(q) * v * t * 1.3, y, Math.sin(q) * v * t * 1.3), .09F + .12F * h(i, 14), .09F, .1F, 0x3A2220, fade); }
	}

	// ================================================================ 용아 폭풍: 세 겹으로 솟는 이빨
	private static void sigil(Vec3 c, float R, float t, float al, List<float[]> glow) {   // 바닥 용 문양
		if (al <= .01F) return; Fr q = new Fr(c, Z, Y, X); double sp = t * .02;
		annulus(glow, c, X, Z, R * .96F, R, GOLD, .85F * al, 56); annulus(glow, c, X, Z, R * .88F, R * .9F, EMBER, .7F * al, 56); annulus(glow, c, X, Z, R * .5F, R * .53F, EMBER, .7F * al, 40); gradRing(glow, c, X, Z, 0, R * .96F, CRIMSON, .28F * al, .06F * al, 40);
		for (int i = 0; i < 12; i++) { double a = i * TAU / 12 + sp; Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)), e = new Vec3(-d.z, 0, d.x); Vec3 b0 = c.add(d.scale(R * .55)); quad(glow, b0.add(e.scale(R * .07)), b0.subtract(e.scale(R * .07)), c.add(d.scale(R * .86)).add(e.scale(R * .05)), c.add(d.scale(R * .86)).add(e.scale(R * .05)), i % 3 == 0 ? GOLD : CRIMSON, .8F * al); }
		for (int k = 0; k < 3; k++) for (int j = 0; j < 9; j++) { double a0 = k * TAU / 3 - sp * 2 + j * .24, a1 = a0 + .24, r0 = R * (.46 - j * .042), r1 = R * (.46 - (j + 1) * .042); flat(glow, c.add(Math.cos(a0) * r0, 0, Math.sin(a0) * r0), c.add(Math.cos(a1) * r1, 0, Math.sin(a1) * r1), R * .05F * (1 - j / 10F), GOLD, .8F * al); }   // 휘감긴 꼬리 셋
	}
	private static void fangs(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float bite = t - DragonArts.BITE, out = 1 - smooth((bite - 5) / 12F); Vec3 c = a.add(0, .06, 0);
		sigil(c, s.size * 1.08F * outCubic(t / 7F), t, Math.min(1, t / 4F) * out, glow);
		for (int k = 0; k < 3; k++) {
			float x = t - DragonArts.FANG_T[k] + 2; if (x < 0) continue; float up = outCubic(x / 4F), close = bite < -4 ? 0 : smooth((bite + 4) / 5F); int n = 7 + k * 5; double r = 2.6 * (k + 1), len = 2.5 + k * .95;
			for (int i = 0; i < n; i++) {
				double q = (i + k * .5) * TAU / n; Vec3 d = new Vec3(Math.cos(q), 0, Math.sin(q)); double L = len * (.8 + .35 * h(i, k)) * up; Vec3 b = c.add(d.scale(r)).add(0, -.3 - (1 - out) * 2.5, 0);
				Vec3 dir = Y.add(d.scale(.38 - close * .75)), bend = d.scale(-.35 - close * .45); horn(solid, b, dir, bend, L, .46 + k * .07, 0xA8764A, 0xFFF6E0, Math.min(1, out * 1.6F), 4);
				if (x < 8) { puff(glow, b.add(0, .5, 0), 1.3F * (1 - x / 8), EMBER, 1 - x / 8); strip(glow, b, b.add(dir.normalize().scale(L * 1.5)), .5F, .02F, GOLD, .7F * (1 - x / 8), 0); }
				strip(glow, b.add(0, .3, 0), b.add(d.scale(.1)).add(0, L * .55, 0), .22F, .02F, CRIMSON, .5F * out, 0);
			}
		}
		if (bite >= 0) { float u = bite / 12F; puff(glow, a.add(0, 2, 0), 6.5F * outCubic(u * 1.5F), GOLD, 1 - smooth(u)); puff(glow, a.add(0, 2, 0), 3F, 0xFFFFFF, 1 - smooth(u * 1.8F)); for (int i = 0; i < 18; i++) { double q = i * TAU / 18; double z = 3 + bite * .7; Vec3 d = new Vec3(Math.cos(q), .35 + .5 * h(i, 8), Math.sin(q)); strip(glow, a.add(0, 1.6, 0).add(d.scale(z)), a.add(0, 1.6, 0).add(d.scale(z + 2.6)), .24F, .02F, i % 2 == 0 ? HOT : EMBER, 1 - smooth(u), 0); } cracks(c, s.size, 9, bite, out, 9, glow, solid); }
	}

	// ================================================================ 용제 강림
	private static void descent(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		float R = s.size, x = t - DragonArts.HIT, end = 1 - smooth((t - DragonArts.DESCENT + 24) / 24F); Vec3 c = a.add(0, .08, 0);
		sigil(c, R * outCubic(t / 14F), t * (1 + smooth((t - 60) / 40F)), Math.min(1, t / 6F) * (x < 0 ? 1 : 1 - smooth(x / 14F)), glow);
		if (t < DragonArts.RISE + 12) { float u = smooth(t / DragonArts.RISE), o = 1 - smooth((t - DragonArts.RISE) / 12F); strip(glow, a, a.add(0, 34 * u, 0), 3.4F * o, 1.2F * o, EMBER, .8F, .1F); strip(glow, a, a.add(0, 34 * u, 0), 1.2F * o, .4F * o, HOT, 1, .2F); for (int i = 0; i < 24; i++) { float q = (t * .05F + h(i, 1)) % 1; double w = h(i, 2) * TAU + q * 2, r = R * .9 * (1 - q); puff(glow, a.add(Math.cos(w) * r, q * 6, Math.sin(w) * r), .32F, GOLD, .9F * o * q); } }
		if (t > DragonArts.RISE - 4 && x < 26) {
			float jaw = t > DragonArts.DIVE - 6 ? smooth((t - DragonArts.DIVE + 6) / 8F) : .25F + .2F * Mth.sin(t * .22F); final float ft = t;
			dragon(i -> a.add(DragonArts.head(ft - i * .56)), 46, 1.75F, jaw, 1, t, glow, solid);
			for (int i = 0; i < 34; i++) { float lag = i * .8F + (t * .7F) % .8F; if (t - lag < DragonArts.RISE) break; Vec3 p = a.add(DragonArts.head(t - lag)); float z = lag / 27F; puff(glow, p.add((h(i, 3) - .5) * 3, (h(i, 4) - .5) * 3 - z, (h(i, 5) - .5) * 3), 1.5F * (1 - z * .6F), i % 3 == 0 ? GOLD : i % 3 == 1 ? EMBER : CRIMSON, .5F * (1 - z)); }
			if (t > DragonArts.DIVE && x < 0) { Vec3 p = a.add(DragonArts.head(t)); puff(glow, p, 5.5F, EMBER, .8F); puff(glow, p, 2.6F, HOT, .9F); }
			if (x < 0 && t > DragonArts.RISE + 8) for (int k = 0; k < 3; k++) for (int j = 0; j < 12; j++) {   // 땅 위 불 소용돌이
				double w = k * TAU / 3 + t * .16 + j * .17, w1 = w + .17, r = R * (.92 - j * .035), r1 = r - R * .035; Vec3 p = a.add(Math.cos(w) * r, .3 + j * .16, Math.sin(w) * r), q = a.add(Math.cos(w1) * r1, .46 + j * .16, Math.sin(w1) * r1); float al = .7F * (1 - j / 12F); strip(glow, q, p, .9F * (1 - j / 13F), 1F * (1 - j / 13F), k == 0 ? GOLD : EMBER, al, al); }
		}
		if (x < 0) return;
		// 내리꽂힘: 화구 → 고리 → 불기둥 숲 → 갈라진 땅
		cracks(c, R * 1.25F, 18, x, end, 21, glow, solid);
		if (x < 22) { float u = x / 22F, r = R * .8F * outCubic(u * 1.8F), al = 1 - smooth(u); puff(glow, a.add(0, 3, 0), r * 1.5F, EMBER, al); puff(glow, a.add(0, 3, 0), r, GOLD, al); puff(glow, a.add(0, 3, 0), r * .5F, 0xFFFFFF, 1 - smooth(u * 1.7F)); dome(a, r * .95F, CRIMSON, .5F * al, glow); dome(a, r * .7F, GOLD, .5F * al, glow);
			strip(glow, a, a.add(0, 40, 0), 7F * (1 - u), 3F * (1 - u), EMBER, .8F * al, .1F); strip(glow, a, a.add(0, 40, 0), 2.6F * (1 - u), 1F * (1 - u), 0xFFFFFF, al, .2F); }
		for (int i = 0; i < 4; i++) { float q = x - i * 3; if (q < 0) continue; float r = R * (1.35F + i * .12F) * outCubic(q / 13F), al = 1 - smooth(q / 17F); gradRing(glow, c.add(0, .1 + i * .3, 0), X, Z, r * .74F, r, i % 2 == 0 ? GOLD : CRIMSON, 0, .8F * al, 56); }
		for (int i = 0; i < 26; i++) { float ring = i < 9 ? .35F : i < 17 ? .65F : .95F; double w = i * 2.4 + h(i, 7); pillar(c.add(Math.cos(w) * R * ring, 0, Math.sin(w) * R * ring), x - ring * 7 - 14 * h(i, 9) * (i % 2), 22, 6 + 5 * h(i, 10), 1.5F, i * 13 + 5, glow); }
		for (int i = 0; i < 44; i++) { double w = h(i, 31) * TAU; float v = .25F + .42F * h(i, 32), y = x * (.75F * h(i, 33) + .25F) - x * x * .02F; if (y < -.3F) continue; Vec3 p = a.add(Math.cos(w) * v * x, y, Math.sin(w) * v * x); box(solid, p, .16F + .22F * h(i, 34), .15F, .18F, 0x34201E, end); if (i % 2 == 0) puff(glow, p, .7F, EMBER, .6F * end); }
	}
	private static void dome(Vec3 c, float r, int col, float al, List<float[]> glow) {
		int N = 20, M = 5; for (int j = 0; j < M; j++) { double e0 = j * Math.PI / 2 / M, e1 = (j + 1) * Math.PI / 2 / M; for (int i = 0; i < N; i++) { double a0 = i * TAU / N, a1 = (i + 1) * TAU / N; float k = al * (1 - j / (float) M * .8F); quad(glow, sp(c, r, a0, e0), sp(c, r, a1, e0), sp(c, r, a1, e1), sp(c, r, a0, e1), col, k, k, k * .8F, k * .8F); } }
	}
	private static Vec3 sp(Vec3 c, double r, double a, double e) { return c.add(Math.cos(a) * Math.cos(e) * r, Math.sin(e) * r, Math.sin(a) * Math.cos(e) * r); }

	// ================================================================ V
	private static void twins(Fx1 s, Vec3 cam, float now, float t, List<float[]> glow, List<float[]> solid) {
		Minecraft mc = Minecraft.getInstance(); Entity e = mc.level == null ? null : mc.level.getEntity(s.flags); if (e == null) return;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), al = Math.min(1, Math.min(t / 10F, (s.life - t) / 10F)); Vec3 feet = e.getPosition(pt).subtract(cam); int n = Math.max(1, (int) s.b.x);
		for (int k = 0; k < n; k++) { final int fk = k; float fire = ((t + k * 6) % 14) / 14F; dragon(i -> DragonArts.orbit(feet, now - i * .95, fk, n), 15, .3F, fire > .8F || fire < .12F ? .9F : .12F, al, t + k * 9, glow, solid); }
	}
	private static void bolt(Fx1 s, Vec3 a, Vec3 b, float t, List<float[]> glow, List<float[]> solid) {
		float fly = s.flags; if (t < fly) { Vec3 d = b.subtract(a), p = a.add(d.scale(t / fly)), n = d.normalize(); puff(glow, p, .75F, s.color, .9F); puff(glow, p, .36F, HOT, 1); strip(glow, p, p.subtract(n.scale(Math.min(2.2, t * 1.8))), .6F, .02F, s.color, .8F, 0); return; }
		float x = (t - fly) / 10F; puff(glow, b, 2.1F * outCubic(x * 1.5F), s.color, 1 - x); puff(glow, b, 1.1F * outCubic(x * 1.5F), HOT, 1 - x); for (int i = 0; i < 8; i++) { Vec3 d = new Vec3(h(i, 1) - .5, h(i, 2) - .2, h(i, 3) - .5).normalize(); strip(glow, b.add(d.scale(.6 + x * 1.4)), b.add(d.scale(1.2 + x * 2)), .14F, .02F, GOLD, 1 - x, 0); }
	}
	private static void roar(Fx1 s, Vec3 a, float t, List<float[]> glow, List<float[]> solid) {
		if (s.flags == 1) { for (int i = 0; i < 3; i++) { float x = t - i * 3; if (x < 0) continue; float r = s.size * outCubic(x / 12F), al = 1 - smooth(x / 15F); dome(a.add(0, -1.3, 0), r, i == 1 ? GOLD : s.color, .2F * al, glow); gradRing(glow, a.add(0, -1.2 + i * .1, 0), X, Z, r * .75F, r * 1.15F, EMBER, 0, .8F * al, 40); } for (int i = 0; i < 20; i++) { float q = (t * .05F + h(i, 1)) % 1; double w = h(i, 2) * TAU; strip(glow, a.add(Math.cos(w) * 1.3, -1.3 + q * 5, Math.sin(w) * 1.3), a.add(Math.cos(w) * 1.2, -1.3 + q * 5 + 1.2, Math.sin(w) * 1.2), .16F, .02F, i % 2 == 0 ? GOLD : CRIMSON, .8F * (1 - t / s.life), 0); } return; }
		Fr q = Fr.yaw(a, (float) s.b.x); float in = outCubic(t / 6F), out = 1 - smooth((t - 29) / 11F), jaw = smooth((t - 4) / 4F) * out;
		float shake = t > 7 && t < 28 ? .06F * Mth.sin(t * 5.1F) : 0; Fr hd = q.move(shake, 1.1 + shake, .6 + in * 2.6);
		head(hd, 2.1F * (.5F + .5F * in), jaw, Math.min(1, out * 1.3F) * in, t, glow, solid);
		for (int i = 0; i < 6; i++) { double z = -1.6 - i * 1.0; puff(glow, hd.at(Math.sin(t * .2 + i) * .5, -.3 - i * .22, z), 2.4F - i * .25F, i % 2 == 0 ? CRIMSON : EMBER, .45F * out * in); }   // 불길로 흩어지는 목
		for (int k = 0; k < 3; k++) for (int j = 0; j < 3; j++) {   // 앞으로 밀려가는 소리 고리
			float x = t - 8 - k * 8 - j * 1.6F; if (x < 0 || x > 13) continue; float z = 2 + s.size * outCubic(x / 13F), r = 1 + z * .5F, al = (1 - x / 13F) * (k == 2 ? 1 : .7F); Fr w = hd.move(0, -.8, z); gradRing(glow, w.c, w.r, w.u, r * .78F, r, j == 0 ? HOT : j == 1 ? GOLD : CRIMSON, 0, .7F * al, 36);
			if (j == 0) for (int i = 0; i < 10; i++) { double g = i * TAU / 10 + k; strip(glow, w.at(Math.cos(g) * r, Math.sin(g) * r, 0), w.at(Math.cos(g) * r * .8, Math.sin(g) * r * .8, -3), .3F, .02F, EMBER, .7F * al, 0); }
		}
	}
}
