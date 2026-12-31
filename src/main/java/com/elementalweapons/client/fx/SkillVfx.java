package com.elementalweapons.client.fx;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Vfx;

/**
 * 대형 기술 도형 연출 (클라이언트): 빛기둥·빛줄기·퍼지는 고리·마법진·거대한 빛의 검 휘두르기·벚나무·바위 조각.
 * 서버가 보낸 모양을 시간에 맞춰 키우고 흐리게 하며 그림. CombatFx.render 안에서 불림.
 */
public final class SkillVfx {
	private SkillVfx() {}

	private record Shape(int kind, Vec3 a, Vec3 b, float size, int color, int life, int flags, long born) {}
	private static final List<Shape> LIVE = new ArrayList<>();

	static void receive(CombatFxNet.Vfx v) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		if (LIVE.size() > 600) LIVE.remove(0);
		if (v.kind() >= com.elementalweapons.skill.AeonArts.RIFT) { AeonFx.receive(v, mc.level.getGameTime()); return; }
		if (v.kind() >= com.elementalweapons.skill.SpaceArts.CUT) { SpaceFx.receive(v, mc.level.getGameTime()); return; }
		if (v.kind() >= com.elementalweapons.skill.DragonArts.CLAW) { DragonFx.receive(v, mc.level.getGameTime()); return; }
		if (v.kind() >= com.elementalweapons.skill.ChronoArts.HAND) { ChronoFx.receive(v, mc.level.getGameTime()); return; }
		LIVE.add(new Shape(v.kind(), new Vec3(v.ax(), v.ay(), v.az()), new Vec3(v.bx(), v.by(), v.bz()), v.size(), v.color(), Math.max(1, v.life()), v.flags(), mc.level.getGameTime() + v.delay()));
	}

	static void tick(Minecraft mc) {
		if (mc.level == null) { LIVE.clear(); ChronoFx.clear(); DragonFx.clear(); SpaceFx.clear(); AeonFx.clear(); return; }
		long now = mc.level.getGameTime();
		ChronoFx.tick(mc, now); DragonFx.tick(now); SpaceFx.tick(now); AeonFx.tick(mc, now);
		LIVE.removeIf(s -> now > s.born + s.life + 1 || now < s.born - 200);
	}

	static float smooth(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }
	static float outCubic(float x) { x = Mth.clamp(x, 0, 1); float u = 1 - x; return 1 - u * u * u; }

	static void render(Vec3 cam, float now, List<float[]> glow, List<float[]> solid) {
		ChronoFx.render(cam, now, glow, solid); DragonFx.render(cam, now, glow, solid); SpaceFx.render(cam, now, glow, solid); AeonFx.render(cam, now, glow, solid);
		for (Iterator<Shape> it = LIVE.iterator(); it.hasNext(); ) {
			Shape s = it.next();
			float ticks = now - s.born;
			if (ticks < 0) continue;
			float u = ticks / s.life;
			if (u > 1) continue;
			Vec3 a = s.a.subtract(cam);
			switch (s.kind) {
				case Vfx.BEAM -> beam(s, a, s.b.subtract(cam), u, ticks, glow, solid);
				case Vfx.RING -> ring(s, a, u, glow);
				case Vfx.CIRCLE -> circle(s, a, u, ticks, glow);
				case Vfx.SWING -> swing(s, a, s.b.subtract(cam), u, glow);
				case Vfx.TREE -> tree(s, a, u, ticks, solid, glow);
				case Vfx.ROCKS -> rocks(s, a, ticks, u, solid);
				case Vfx.RIBBON -> ribbon(s, a, u, ticks, glow);
				case Vfx.SUN -> sun(s, a, u, ticks, glow);
				case Vfx.WAVE -> wave(s, a, s.b.subtract(cam), u, ticks, glow);
				case Vfx.SLASH -> slash(s, a, u, glow);
				case Vfx.FLAKE -> flake(s, a, u, ticks, glow);
				case Vfx.FLOWER -> flower(s, a, u, ticks, glow);
				case Vfx.ICESPEAR -> iceSpear(s, a, s.b.subtract(cam), u, glow);
				default -> {}
			}
		}
	}

	// ---------------------------------------------------------------- 그리기 도우미
	static void quad(List<float[]> out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int rgb, float aa, float ab, float ac, float ad) {
		float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, bl = (rgb & 255) / 255F;
		Vec3[] v = {a, b, c, d}; float[] al = {aa, ab, ac, ad};
		float[] q = new float[29];   // 29 = 앞뒤 두 면 (CombatFx.both)
		for (int i = 0; i < 4; i++) put(q, i, v[i], r, g, bl, al[i]);
		out.add(q);
	}
	static void quad(List<float[]> out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int rgb, float al) { quad(out, a, b, c, d, rgb, al, al, al, al); }
	private static void put(float[] q, int i, Vec3 v, float r, float g, float b, float a) {
		int o = i * 7;
		q[o] = (float) v.x; q[o + 1] = (float) v.y; q[o + 2] = (float) v.z; q[o + 3] = r; q[o + 4] = g; q[o + 5] = b; q[o + 6] = Mth.clamp(a, 0, 1);
	}
	static int mix(int c, int d, float t) {
		int r = (int) Mth.lerp(t, c >> 16 & 255, d >> 16 & 255), g = (int) Mth.lerp(t, c >> 8 & 255, d >> 8 & 255), b = (int) Mth.lerp(t, c & 255, d & 255);
		return r << 16 | g << 8 | b;
	}
	/** 화면을 향한 띠 (a→b, 폭 wa→wb) */
	static void strip(List<float[]> out, Vec3 a, Vec3 b, float wa, float wb, int rgb, float alA, float alB) {
		Vec3 dir = b.subtract(a);
		Vec3 mid = a.add(b).scale(0.5);
		Vec3 side = dir.cross(mid);
		if (side.lengthSqr() < 1e-8) side = dir.cross(new Vec3(0, 1, 0.01));
		side = side.normalize();
		Vec3 sa = side.scale(wa / 2), sb = side.scale(wb / 2);
		quad(out, a.subtract(sa), a.add(sa), b.add(sb), b.subtract(sb), rgb, alA, alA, alB, alB);
	}
	/** 빛줄기 한 겹: 바깥 색 번짐 + 하얀 심 */
	static void glowLine(List<float[]> glow, Vec3 a, Vec3 b, float w, int col, float al, boolean taperB, boolean diamond) {
		if (diamond) {
			Vec3 m = a.add(b).scale(0.5);
			strip(glow, a, m, 0.02F, w, col, al * 0.55F, al * 0.55F); strip(glow, m, b, w, 0.02F, col, al * 0.55F, al * 0.55F);
			int core = mix(col, 0xFFFFFF, 0.75F);
			strip(glow, a, m, 0.01F, w * 0.35F, core, al, al); strip(glow, m, b, w * 0.35F, 0.01F, core, al, al);
			return;
		}
		float wb = taperB ? 0.03F : 1F;
		strip(glow, a, b, w, w * wb, col, al * 0.5F, al * 0.5F);
		strip(glow, a, b, w * 1.8F, w * 1.8F * wb, col, al * 0.18F, al * 0.12F);
		strip(glow, a, b, w * 0.32F, w * 0.32F * wb, mix(col, 0xFFFFFF, 0.8F), al, al);
	}

	// ---------------------------------------------------------------- 빛줄기
	private static void beam(Shape s, Vec3 a, Vec3 b, float u, float ticks, List<float[]> glow, List<float[]> solid) {
		boolean grow = (s.flags & Vfx.GROW) != 0, taper = (s.flags & Vfx.TAPER) != 0, dia = (s.flags & Vfx.DIAMOND) != 0, dark = (s.flags & Vfx.DARK) != 0;
		if (grow) b = a.add(b.subtract(a).scale(outCubic(ticks / Math.max(2F, s.life * 0.22F))));
		float env = u < 0.08F ? u / 0.08F : 1 - smooth((u - 0.55F) / 0.45F);
		float w = s.size * (0.55F + 0.45F * env) * (u < 0.15F ? 1.25F - u : 1F);
		if (dark) {
			// 검게 갈라진 칼자국 + 바깥 보라 빛
			if (dia) { Vec3 m = a.add(b).scale(0.5); strip(solid, a, m, 0.02F, w * 0.55F, 0x12001C, 0.92F * env, 0.92F * env); strip(solid, m, b, w * 0.55F, 0.02F, 0x12001C, 0.92F * env, 0.92F * env); }
			else strip(solid, a, b, w * 0.55F, taper ? 0.02F : w * 0.55F, 0x12001C, 0.92F * env, 0.92F * env);
			glowLine(glow, a, b, w * 1.6F, s.color, 0.7F * env, taper, dia);
			return;
		}
		glowLine(glow, a, b, w, s.color, env, taper, dia);
	}

	// ---------------------------------------------------------------- 퍼지는 고리
	private static void ring(Shape s, Vec3 c, float u, List<float[]> glow) {
		float r = Mth.lerp(outCubic(u), (float) s.b.x, (float) s.b.y), h = (float) s.b.z;
		float al = (1 - u * u) * (u < 0.06F ? u / 0.06F : 1);
		int seg = Mth.clamp((int) (r * 5) + 24, 24, 128);
		int core = mix(s.color, 0xFFFFFF, 0.6F);
		boolean flat = (s.flags & Vfx.FLAT) != 0;
		for (int i = 0; i < seg; i++) {
			double a0 = i * Math.PI * 2 / seg, a1 = (i + 1) * Math.PI * 2 / seg;
			Vec3 d0 = new Vec3(Math.cos(a0), 0, Math.sin(a0)), d1 = new Vec3(Math.cos(a1), 0, Math.sin(a1));
			if (flat) {
				float w = s.size;
				Vec3 y = new Vec3(0, 0.06, 0);
				quad(glow, c.add(y).add(d0.scale(r - w / 2)), c.add(y).add(d1.scale(r - w / 2)), c.add(y).add(d1.scale(r + w / 2)), c.add(y).add(d0.scale(r + w / 2)), s.color, al * 0.25F, al * 0.25F, al * 0.8F, al * 0.8F);
				quad(glow, c.add(y).add(d0.scale(r + w * 0.35F)), c.add(y).add(d1.scale(r + w * 0.35F)), c.add(y).add(d1.scale(r + w / 2)), c.add(y).add(d0.scale(r + w / 2)), core, al);
			} else {
				Vec3 lo = new Vec3(0, -h * 0.5, 0), hi = new Vec3(0, h * 0.5, 0);
				quad(glow, c.add(d0.scale(r)).add(lo), c.add(d1.scale(r)).add(lo), c.add(d1.scale(r)).add(hi), c.add(d0.scale(r)).add(hi), s.color, al * 0.15F, al * 0.15F, al * 0.15F, al * 0.15F);
				Vec3 lo2 = new Vec3(0, -h * 0.18, 0), hi2 = new Vec3(0, h * 0.18, 0);
				quad(glow, c.add(d0.scale(r)).add(lo2), c.add(d1.scale(r)).add(lo2), c.add(d1.scale(r)).add(hi2), c.add(d0.scale(r)).add(hi2), core, al * 0.9F);
				// 안쪽으로 번지는 꼬리
				quad(glow, c.add(d0.scale(r)), c.add(d1.scale(r)), c.add(d1.scale(Math.max(0, r - 2.5F))), c.add(d0.scale(Math.max(0, r - 2.5F))), s.color, al * 0.5F, al * 0.5F, 0, 0);
			}
		}
	}

	// ---------------------------------------------------------------- 마법진
	private static void circle(Shape s, Vec3 c, float u, float ticks, List<float[]> glow) {
		float R = s.size * (u < 0.12F ? outCubic(u / 0.12F) : 1F);
		float al = u < 0.12F ? u / 0.12F : 1 - smooth((u - 0.75F) / 0.25F);
		Vec3 eu, ev;
		if ((s.flags & Vfx.BILLBOARD) != 0) {
			Vec3 toCam = c.scale(-1).normalize();
			eu = toCam.cross(new Vec3(0, 1, 0)); if (eu.lengthSqr() < 1e-6) eu = new Vec3(1, 0, 0); eu = eu.normalize();
			ev = eu.cross(toCam).normalize();
		} else { eu = new Vec3(1, 0, 0); ev = new Vec3(0, 0, 1); c = c.add(0, 0.08, 0); }
		float rot = ticks * 0.04F;
		int core = mix(s.color, 0xFFFFFF, 0.55F);
		annulus(glow, c, eu, ev, R * 0.9F, R, s.color, al * 0.85F, 48);
		annulus(glow, c, eu, ev, R * 0.95F, R * 0.985F, core, al, 48);
		annulus(glow, c, eu, ev, R * 0.66F, R * 0.71F, s.color, al * 0.8F, 40);
		annulus(glow, c, eu, ev, R * 0.33F, R * 0.37F, core, al * 0.8F, 28);
		// 눈금
		for (int i = 0; i < 16; i++) {
			double a = rot + i * Math.PI / 8;
			Vec3 d = eu.scale(Math.cos(a)).add(ev.scale(Math.sin(a)));
			Vec3 p0 = c.add(d.scale(R * 0.73F)), p1 = c.add(d.scale(R * (i % 2 == 0 ? 0.89F : 0.82F)));
			flatLine(glow, p0, p1, eu, ev, R * 0.025F, s.color, al * 0.8F, c);
		}
		// 육망성 (반대로 회전)
		for (int t = 0; t < 2; t++) for (int i = 0; i < 3; i++) {
			double a0 = -rot * 1.5 + t * Math.PI / 3 + i * Math.PI * 2 / 3, a1 = a0 + Math.PI * 2 / 3;
			Vec3 p0 = c.add(eu.scale(Math.cos(a0) * R * 0.66F)).add(ev.scale(Math.sin(a0) * R * 0.66F));
			Vec3 p1 = c.add(eu.scale(Math.cos(a1) * R * 0.66F)).add(ev.scale(Math.sin(a1) * R * 0.66F));
			flatLine(glow, p0, p1, eu, ev, R * 0.03F, core, al * 0.85F, c);
		}
	}
	static void annulus(List<float[]> out, Vec3 c, Vec3 eu, Vec3 ev, float r0, float r1, int col, float al, int seg) {
		for (int i = 0; i < seg; i++) {
			double a0 = i * Math.PI * 2 / seg, a1 = (i + 1) * Math.PI * 2 / seg;
			Vec3 d0 = eu.scale(Math.cos(a0)).add(ev.scale(Math.sin(a0))), d1 = eu.scale(Math.cos(a1)).add(ev.scale(Math.sin(a1)));
			quad(out, c.add(d0.scale(r0)), c.add(d1.scale(r0)), c.add(d1.scale(r1)), c.add(d0.scale(r1)), col, al);
		}
	}
	/** 마법진 평면 위의 선 */
	private static void flatLine(List<float[]> out, Vec3 p0, Vec3 p1, Vec3 eu, Vec3 ev, float w, int col, float al, Vec3 c) {
		Vec3 n = eu.cross(ev);
		Vec3 side = p1.subtract(p0).cross(n).normalize().scale(w / 2);
		quad(out, p0.subtract(side), p0.add(side), p1.add(side), p1.subtract(side), col, al);
	}

	// ---------------------------------------------------------------- 거대한 빛의 검 내려치기
	private static void swing(Shape s, Vec3 pivot, Vec3 target, float u, List<float[]> glow) {
		float L = s.size;
		Vec3 up = new Vec3(0, 1, 0);
		Vec3 h = target.subtract(pivot).multiply(1, 0, 1);
		h = h.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : h.normalize();
		double H = pivot.y - target.y;
		double end = Math.acos(Mth.clamp(-H / L, -1, 1));
		// 0~0.25 뒤로 크게 들어 올림 → 0.25~0.4 내려침 → 0.4~ 박힌 채 → 흐려짐
		double th, prev;
		float up0 = 0.25F, hit = 0.4F;
		if (u < up0) th = Mth.lerp(smooth(u / up0), 0.35, -0.7);
		else if (u < hit) { float k = (u - up0) / (hit - up0); th = -0.7 + (end + 0.7) * k * k * k; }
		else th = end;
		float al = u < 0.08F ? u / 0.08F : 1 - smooth((u - 0.7F) / 0.3F);
		int core = mix(s.color, 0xFFFFFF, 0.8F);
		Vec3 d = up.scale(Math.cos(th)).add(h.scale(Math.sin(th)));
		Vec3 hilt = pivot.add(d.scale(L * 0.1)), guard = pivot.add(d.scale(L * 0.18)), tip = pivot.add(d.scale(L));
		float bw = L * 0.11F;
		// 칼날 (넓은 빛 + 하얀 심), 날밑, 손잡이
		strip(glow, guard, tip, bw * 2.2F, 0.1F, s.color, al * 0.25F, al * 0.1F);
		strip(glow, guard, tip, bw, 0.05F, s.color, al * 0.75F, al * 0.7F);
		strip(glow, guard, tip, bw * 0.35F, 0.02F, core, al, al);
		Vec3 cross = d.cross(h.cross(up)).normalize();
		Vec3 g0 = guard.add(h.cross(up).normalize().scale(L * 0.14)), g1 = guard.subtract(h.cross(up).normalize().scale(L * 0.14));
		if ((s.flags & Vfx.DIAMOND) == 0) {   // DIAMOND: 날밑·손잡이 없이 빛의 칼날만 (엑스칼리버)
			strip(glow, g0, g1, L * 0.035F, L * 0.035F, core, al, al);
			strip(glow, pivot.subtract(d.scale(L * 0.05)), hilt.add(d.scale(L * 0.08)), L * 0.03F, L * 0.03F, s.color, al * 0.8F, al * 0.8F);
		}
		// 휘두른 궤적 (부채꼴로 남는 빛)
		if (u >= up0 && u < hit + 0.22F) {
			float k = Math.min(1, (u - up0) / (hit - up0));
			double from = -0.7, to = -0.7 + (end + 0.7) * k * k * k;
			float fade = u < hit ? 1 : 1 - (u - hit) / 0.22F;
			int n = 18;
			for (int i = 0; i < n; i++) {
				double t0 = Mth.lerp(i / (double) n, from, to), t1 = Mth.lerp((i + 1) / (double) n, from, to);
				float a0 = (float) i / n, a1 = (float) (i + 1) / n;
				Vec3 e0 = up.scale(Math.cos(t0)).add(h.scale(Math.sin(t0))), e1 = up.scale(Math.cos(t1)).add(h.scale(Math.sin(t1)));
				quad(glow, pivot.add(e0.scale(L * 0.45)), pivot.add(e1.scale(L * 0.45)), pivot.add(e1.scale(L)), pivot.add(e0.scale(L)), s.color, 0, 0, a1 * 0.55F * fade * al, a0 * 0.55F * fade * al);
				quad(glow, pivot.add(e0.scale(L * 0.9)), pivot.add(e1.scale(L * 0.9)), pivot.add(e1.scale(L)), pivot.add(e0.scale(L)), core, a0 * 0.8F * fade * al, a1 * 0.8F * fade * al, a1 * 0.8F * fade * al, a0 * 0.8F * fade * al);
			}
		}
	}

	// ---------------------------------------------------------------- 얼음: 눈꽃 결정 · 얼음 꽃 · 떨어지는 얼음 창
	private static final Vec3 UP = new Vec3(0, 1, 0);
	/** 수평면 위의 굵기 w 선 */
	private static void flatLine(List<float[]> out, Vec3 p, Vec3 q, float w, int rgb, float al) {
		Vec3 d = q.subtract(p); if (d.lengthSqr() < 1e-6) return;
		Vec3 n = new Vec3(-d.z, 0, d.x).normalize().scale(w * 0.5);
		quad(out, p.add(n), q.add(n.scale(0.25)), q.subtract(n.scale(0.25)), p.subtract(n), rgb, al);
	}
	private static void flake(Shape s, Vec3 c, float u, float ticks, List<float[]> glow) {
		float R = s.size, g = outCubic(u / 0.4F), al = u < 0.05F ? u / 0.05F : 1 - smooth((u - 0.7F) / 0.3F);
		if (al <= 0.01F) return;
		int core = mix(s.color, 0xFFFFFF, 0.8F);
		Vec3 o = c.add(0, 0.06, 0);
		float spin = ticks * 0.004F;
		// 바닥에 깔리는 얼음 빛 (안쪽이 밝음)
		int segs = 36; float rr = R * g;
		for (int i = 0; i < segs; i++) {
			double a0 = i * Math.PI * 2 / segs, a1 = (i + 1) * Math.PI * 2 / segs;
			float wob0 = 1 + 0.08F * Mth.sin(i * 2.7F), wob1 = 1 + 0.08F * Mth.sin((i + 1) * 2.7F);
			Vec3 p0 = o.add(Math.cos(a0) * rr * wob0, 0, Math.sin(a0) * rr * wob0), p1 = o.add(Math.cos(a1) * rr * wob1, 0, Math.sin(a1) * rr * wob1);
			quad(glow, o, o, p1, p0, s.color, al * 0.35F, al * 0.35F, al * 0.05F, al * 0.05F);
		}
		for (int k = 0; k < 6; k++) {
			double th = spin + k * Math.PI / 3;
			Vec3 dir = new Vec3(Math.cos(th), 0, Math.sin(th));
			float L = R * 0.95F * g;
			flatLine(glow, o, o.add(dir.scale(L)), R * 0.05F, s.color, al * 0.6F);
			flatLine(glow, o, o.add(dir.scale(L)), R * 0.018F, core, al);
			// 화살촉 끝
			Vec3 tip = o.add(dir.scale(L));
			for (int sd = -1; sd <= 1; sd += 2) {
				double tb = th + sd * 2.5;
				flatLine(glow, tip, tip.add(new Vec3(Math.cos(tb), 0, Math.sin(tb)).scale(R * 0.08F * g)), R * 0.015F, core, al);
			}
			// 가지 (V자)
			for (int b = 1; b <= 4; b++) {
				float t = 0.18F + b * 0.17F;
				if (t > g) break;
				Vec3 base = o.add(dir.scale(R * t));
				float bl = R * (0.26F - b * 0.04F) * Mth.clamp((g - t) * 4, 0, 1);
				for (int sd = -1; sd <= 1; sd += 2) {
					double tb = th + sd * 0.75;
					Vec3 e = base.add(new Vec3(Math.cos(tb), 0, Math.sin(tb)).scale(bl));
					flatLine(glow, base, e, R * 0.03F, s.color, al * 0.5F);
					flatLine(glow, base, e, R * 0.012F, core, al * 0.9F);
				}
			}
			// 안쪽 마름모 고리
			double th2 = th + Math.PI / 6;
			Vec3 m1 = o.add(dir.scale(R * 0.32F * g)), m2 = o.add(new Vec3(Math.cos(th2), 0, Math.sin(th2)).scale(R * 0.22F * g)), m3 = o.add(new Vec3(Math.cos(th + Math.PI / 3), 0, Math.sin(th + Math.PI / 3)).scale(R * 0.32F * g));
			flatLine(glow, m1, m2, R * 0.012F, core, al * 0.8F); flatLine(glow, m2, m3, R * 0.012F, core, al * 0.8F);
		}
	}

	private static void flower(Shape s, Vec3 c, float u, float ticks, List<float[]> glow) {
		float R = s.size, al = u < 0.06F ? u / 0.06F : 1 - smooth((u - 0.75F) / 0.25F);
		if (al <= 0.01F) return;
		float open = smooth((u - 0.05F) / 0.45F);
		int edge = mix(s.color, 0xFFFFFF, 0.75F);
		float spin = ticks * 0.006F;
		for (int layer = 2; layer >= 0; layer--) {
			int n = 6;
			float L = R * (1 - layer * 0.2F) * (0.35F + 0.65F * smooth(u / 0.3F));
			float elev = Mth.lerp(open, 0.12F, 1.0F - layer * 0.28F);   // 세로(0)에서 벌어짐
			for (int k = 0; k < n; k++) {
				double th = spin + k * Math.PI * 2 / n + layer * Math.PI / n;
				Vec3 out = new Vec3(Math.cos(th), 0, Math.sin(th)), side = new Vec3(-Math.sin(th), 0, Math.cos(th));
				int S = 9;
				Vec3 pc = c, pl = c, pr = c;
				for (int i = 1; i <= S; i++) {
					float t = i / (float) S;
					float e = elev + t * t * 0.45F * open;                 // 끝이 바깥으로 말림
					Vec3 cen = c.add(out.scale(Math.sin(e) * L * t)).add(UP.scale(Math.cos(e) * L * t));
					float w = L * 0.3F * Mth.sin((float) Math.PI * (float) Math.pow(t, 0.75)) ;
					Vec3 l = cen.add(side.scale(w)), r = cen.subtract(side.scale(w));
					float a0 = al * (0.42F - 0.12F * t), a1 = al * 0.9F;
					quad(glow, pl, l, cen, pc, s.color, a0, a0, a0, a0);
					quad(glow, pc, cen, r, pr, s.color, a0, a0, a0, a0);
					// 테두리 · 잎맥
					flatEdge(glow, pl, l, L * 0.02F, edge, a1);
					flatEdge(glow, pr, r, L * 0.02F, edge, a1);
					flatEdge(glow, pc, cen, L * 0.012F, edge, a1 * 0.7F);
					pc = cen; pl = l; pr = r;
				}
			}
		}
		// 꽃술 빛
		quad(glow, c.add(-R * 0.15, R * 0.1, 0), c.add(R * 0.15, R * 0.1, 0), c.add(R * 0.15, R * 0.4, 0), c.add(-R * 0.15, R * 0.4, 0), 0xFFFFFF, al * 0.6F);
	}
	/** 아무 방향 선 (카메라와 상관없이 위쪽 기준 굵기) */
	private static void flatEdge(List<float[]> out, Vec3 p, Vec3 q, float w, int rgb, float al) {
		Vec3 d = q.subtract(p); if (d.lengthSqr() < 1e-8) return;
		Vec3 n = d.cross(UP); if (n.lengthSqr() < 1e-8) n = d.cross(new Vec3(1, 0, 0));
		n = n.normalize().scale(w * 0.5);
		quad(out, p.add(n), q.add(n), q.subtract(n), p.subtract(n), rgb, al);
		Vec3 m = d.cross(n).normalize().scale(w * 0.5);
		quad(out, p.add(m), q.add(m), q.subtract(m), p.subtract(m), rgb, al);
	}

	private static void iceSpear(Shape s, Vec3 from, Vec3 to, float u, List<float[]> glow) {
		float L = s.size, fall = Mth.clamp(u / 0.35F, 0, 1);
		float k = fall * fall;
		Vec3 axis = to.subtract(from); if (axis.lengthSqr() < 1e-6) return;
		Vec3 dn = axis.normalize();
		Vec3 tip = from.add(axis.scale(k));
		float al = u > 0.35F ? 1 - smooth((u - 0.55F) / 0.45F) : 1;
		if (al <= 0.01F) return;
		Vec3 a = dn.cross(UP); if (a.lengthSqr() < 1e-6) a = new Vec3(1, 0, 0); a = a.normalize();
		Vec3 b = dn.cross(a).normalize();
		float W = L * 0.11F;
		Vec3 wide = tip.subtract(dn.scale(L * 0.22F)), tail = tip.subtract(dn.scale(L));
		int core = mix(s.color, 0xFFFFFF, 0.75F);
		for (int i = 0; i < 6; i++) {
			double t0 = i * Math.PI / 3, t1 = (i + 1) * Math.PI / 3;
			Vec3 r0 = a.scale(Math.cos(t0) * W).add(b.scale(Math.sin(t0) * W)), r1 = a.scale(Math.cos(t1) * W).add(b.scale(Math.sin(t1) * W));
			float shade = 0.55F + 0.45F * (float) Math.abs(Math.cos(t0 + 0.5));
			quad(glow, tip, tip, wide.add(r1), wide.add(r0), core, al * shade);
			quad(glow, wide.add(r0), wide.add(r1), tail.add(r1.scale(0.25)), tail.add(r0.scale(0.25)), s.color, al * 0.75F * shade, al * 0.75F * shade, al * 0.2F, al * 0.2F);
			// 바깥 빛
			quad(glow, tip, tip, wide.add(r1.scale(2.6)), wide.add(r0.scale(2.6)), s.color, al * 0.18F);
		}
		if (fall < 1) {   // 떨어지는 빛줄기
			Vec3 tr = tail.subtract(dn.scale(L * 1.5F));
			for (int i = 0; i < 2; i++) {
				Vec3 r = i == 0 ? a.scale(W * 0.5) : b.scale(W * 0.5);
				quad(glow, tail.add(r), tail.subtract(r), tr.subtract(r.scale(0.1)), tr.add(r.scale(0.1)), core, al * 0.5F, al * 0.5F, 0, 0);
			}
		}
	}

	// ---------------------------------------------------------------- 참격 (초승달 칼날 궤적)
	private static void slash(Shape s, Vec3 c, float u, List<float[]> glow) {
		double yaw = Math.toRadians(s.b.x), roll = Math.toRadians(s.b.y), start = Math.toRadians(s.b.z);
		double sweep = Math.toRadians(((s.flags >> 8) & 0xFFFF) - 2048);
		float R = s.size;
		Vec3 f = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
		Vec3 rt = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
		Vec3 up = new Vec3(0, 1, 0);
		Vec3 side = rt.scale(Math.cos(roll)).add(up.scale(Math.sin(roll)));
		// 머리(칼끝)는 빠르게 지나가고 꼬리가 뒤따라 줄어듦
		float hk = outCubic(u / 0.28F), tk = outCubic((u - 0.12F) / 0.6F);
		double head = start + sweep * hk, tail = start + sweep * tk * 0.92;
		float al = u < 0.06F ? u / 0.06F : 1 - smooth((u - 0.45F) / 0.55F);
		if (al <= 0.01F || Math.abs(head - tail) < 1e-3) return;
		int n = 26;
		int core = mix(s.color, 0xFFFFFF, 0.85F);
		float thick = Math.max(0.12F, R * 0.2F) * (1 - 0.35F * u);
		Vec3 p0 = null, q0 = null, c0 = null, d0 = null, g0 = null, h0 = null; float a0 = 0;
		for (int i = 0; i <= n; i++) {
			float k = i / (float) n;                 // 0 = 꼬리, 1 = 머리
			double th = Mth.lerp(k, tail, head);
			Vec3 dir = f.scale(Math.cos(th)).add(side.scale(Math.sin(th)));
			float w = thick * (float) Math.pow(Math.sin(Math.PI * Mth.clamp(k * 0.92F + 0.04F, 0, 1)), 0.7) * (0.35F + 0.65F * k);
			Vec3 outer = c.add(dir.scale(R + w * 0.25F)), inner = c.add(dir.scale(R - w));
			Vec3 co = c.add(dir.scale(R + w * 0.08F)), ci = c.add(dir.scale(R - w * 0.38F));
			Vec3 go = c.add(dir.scale(R + w * 0.9F)), gi = c.add(dir.scale(R - w * 1.8F));
			float a = al * (0.25F + 0.75F * k);
			if (p0 != null) {
				quad(glow, g0, go, gi, h0, s.color, a0 * 0.28F, a * 0.28F, a * 0.28F, a0 * 0.28F);
				quad(glow, p0, outer, inner, q0, s.color, a0 * 0.85F, a * 0.85F, a * 0.85F, a0 * 0.85F);
				quad(glow, c0, co, ci, d0, core, a0, a, a, a0);
			}
			p0 = outer; q0 = inner; c0 = co; d0 = ci; g0 = go; h0 = gi; a0 = a;
		}
	}

	// ---------------------------------------------------------------- 벚나무
	static void box(List<float[]> out, Vec3 c, float hx, float hy, float hz, int col, float al) {
		Vec3 x = new Vec3(hx, 0, 0), y = new Vec3(0, hy, 0), z = new Vec3(0, 0, hz);
		int top = mix(col, 0xFFFFFF, 0.12F), side1 = mix(col, 0x000000, 0.12F), side2 = mix(col, 0x000000, 0.25F), bot = mix(col, 0x000000, 0.4F);
		Vec3 p = c;
		quad(out, p.add(y).subtract(x).subtract(z), p.add(y).add(x).subtract(z), p.add(y).add(x).add(z), p.add(y).subtract(x).add(z), top, al);
		quad(out, p.subtract(y).subtract(x).subtract(z), p.subtract(y).add(x).subtract(z), p.subtract(y).add(x).add(z), p.subtract(y).subtract(x).add(z), bot, al);
		quad(out, p.subtract(x).subtract(y).subtract(z), p.subtract(x).add(y).subtract(z), p.subtract(x).add(y).add(z), p.subtract(x).subtract(y).add(z), side1, al);
		quad(out, p.add(x).subtract(y).subtract(z), p.add(x).add(y).subtract(z), p.add(x).add(y).add(z), p.add(x).subtract(y).add(z), side1, al);
		quad(out, p.subtract(z).subtract(y).subtract(x), p.subtract(z).add(y).subtract(x), p.subtract(z).add(y).add(x), p.subtract(z).subtract(y).add(x), side2, al);
		quad(out, p.add(z).subtract(y).subtract(x), p.add(z).add(y).subtract(x), p.add(z).add(y).add(x), p.add(z).subtract(y).add(x), side2, al);
	}
	private static final int[] PETAL = {0xF7B4CF, 0xF29AC0, 0xFAD3E3, 0xEE88B4};
	private static void tree(Shape s, Vec3 base, float u, float ticks, List<float[]> solid, List<float[]> glow) {
		RandomSource r = RandomSource.create((long) s.b.x);
		float H = s.size, grow = smooth(ticks / (s.life * 0.24F));
		float al = 1 - smooth((u - 0.88F) / 0.12F);
		float shrink = u > 0.88F ? 1 - smooth((u - 0.88F) / 0.12F) : 1;
		int bark = 0x3E2232, barkHi = 0x5E3550;
		// 줄기: 살짝 굽으며 올라감
		float tw = H * 0.045F;
		Vec3 top = base.add(H * 0.06, H * 0.42, -H * 0.03);
		int steps = 14;
		float trunkGrow = Math.min(1, grow * 1.6F);
		for (int i = 0; i < steps; i++) {
			float t = (i + 0.5F) / steps;
			if (t > trunkGrow) break;
			Vec3 p = base.add(top.subtract(base).scale(t)).add(Math.sin(t * 3) * H * 0.03, 0, 0);
			float w = tw * (1.15F - 0.35F * t) * shrink;
			box(solid, p, w, H * 0.42F / steps * 0.6F, w, i % 3 == 0 ? barkHi : bark, al);
		}
		// 가지 5개 + 꽃 덩어리
		int nb = 5;
		for (int b = 0; b < nb; b++) {
			double ang = b * Math.PI * 2 / nb + r.nextFloat() * 0.6;
			float len = H * (0.36F + r.nextFloat() * 0.16F), rise = H * (0.16F + r.nextFloat() * 0.16F);
			Vec3 end = top.add(Math.cos(ang) * len, rise, Math.sin(ang) * len);
			float bg = Mth.clamp((grow - 0.35F) / 0.4F, 0, 1);
			int bs = 8;
			for (int i = 0; i < bs; i++) {
				float t = (i + 0.5F) / bs;
				if (t > bg) break;
				Vec3 p = top.add(end.subtract(top).scale(t)).add(0, Math.sin(t * Math.PI) * H * 0.04, 0);
				float w = tw * (0.7F - 0.45F * t) * shrink;
				box(solid, p, w, w, w, bark, al);
			}
			// 꽃 덩어리 (분홍 큐브 여러 개)
			float fg = Mth.clamp((grow - 0.6F) / 0.35F, 0, 1) * shrink;
			if (fg <= 0) continue;
			int nc = 7;
			for (int k = 0; k < nc; k++) {
				Vec3 off = new Vec3((r.nextFloat() - 0.5F) * H * 0.34F, (r.nextFloat() - 0.2F) * H * 0.12F, (r.nextFloat() - 0.5F) * H * 0.34F);
				float cs = H * (0.08F + r.nextFloat() * 0.06F) * fg * (1 + 0.04F * Mth.sin(ticks * 0.15F + k));
				box(solid, end.add(off.scale(0.6 + 0.4 * fg)), cs, cs * 0.8F, cs, PETAL[(b + k) % PETAL.length], al);
			}
		}
		// 가운데 위 큰 꽃 덩어리
		float fg = Mth.clamp((grow - 0.7F) / 0.3F, 0, 1) * shrink;
		if (fg > 0) for (int k = 0; k < 6; k++) {
			Vec3 off = new Vec3((r.nextFloat() - 0.5F) * H * 0.3F, H * 0.22F + r.nextFloat() * H * 0.08F, (r.nextFloat() - 0.5F) * H * 0.3F);
			float cs = H * (0.09F + r.nextFloat() * 0.05F) * fg;
			box(solid, top.add(off), cs, cs * 0.8F, cs, PETAL[k % PETAL.length], al);
		}
	}

	// ---------------------------------------------------------------- 바위 조각
	private static void rocks(Shape s, Vec3 c, float ticks, float u, List<float[]> solid) {
		RandomSource r = RandomSource.create((long) s.b.y);
		int n = (int) s.b.x;
		float al = 1 - smooth((u - 0.8F) / 0.2F);
		for (int i = 0; i < n; i++) {
			double a = r.nextDouble() * Math.PI * 2, d = 0.5 + r.nextDouble() * s.size;
			double vh = 0.12 + r.nextDouble() * 0.25, vy = 0.35 + r.nextDouble() * 0.45;
			float t = ticks;
			double y = vy * t - 0.04 * t * t;
			if (y < -0.3) y = -0.3;
			Vec3 p = c.add(Math.cos(a) * (d * 0.4 + vh * t), y + 0.3, Math.sin(a) * (d * 0.4 + vh * t));
			float sz = 0.25F + r.nextFloat() * 0.45F;
			int col = mix(s.color, r.nextBoolean() ? 0x8E8890 : 0x4A464C, r.nextFloat());
			box(solid, p, sz, sz * 0.8F, sz, col, al);
		}
	}

	// ---------------------------------------------------------------- 빛 리본 (나선으로 감아 도는 빛의 띠)
	private static void ribbon(Shape s, Vec3 c, float u, float ticks, List<float[]> glow) {
		RandomSource r = RandomSource.create((long) s.b.z);
		float R0 = (float) s.b.x, H = (float) s.b.y, w = s.size;
		double start = r.nextDouble() * Math.PI * 2, dir = r.nextBoolean() ? 1 : -1;
		double tiltA = (r.nextDouble() - 0.5) * 0.9, tiltB = (r.nextDouble() - 0.5) * 0.9;
		float env = u < 0.12F ? u / 0.12F : 1 - smooth((u - 0.6F) / 0.4F);
		double head = start + dir * (u * Math.PI * 2.6);
		double span = Math.PI * (0.9 + r.nextDouble() * 0.6);
		float R = R0 * (1.15F - 0.45F * u);
		float y0 = H * (0.1F + 0.75F * u);
		int n = 26;
		int core = mix(s.color, 0xFFFFFF, 0.75F);
		Vec3 prevA = null, prevB = null, prevC = null, prevD = null; float prevAl = 0;
		for (int i = 0; i <= n; i++) {
			float t = i / (float) n;
			double th = head - dir * span * t;
			double x = Math.cos(th) * R, z = Math.sin(th) * R;
			double y = y0 - t * H * 0.25 + Math.sin(th * 2) * 0.25;
			// 기울기 (리본마다 다른 축)
			double y2 = y + x * tiltA + z * tiltB;
			Vec3 p = c.add(x, y2, z);
			float ww = w * (1 - t * 0.7F);
			Vec3 up = new Vec3(-tiltA * 0.3, 1, -tiltB * 0.3).normalize().scale(ww / 2);
			Vec3 A = p.subtract(up), B = p.add(up);
			Vec3 Cc = p.subtract(up.scale(0.3)), D = p.add(up.scale(0.3));
			float al = env * (1 - t) * (1 - t);
			if (prevA != null) {
				quad(glow, prevA, prevB, B, A, s.color, prevAl * 0.55F, prevAl * 0.55F, al * 0.55F, al * 0.55F);
				quad(glow, prevC, prevD, D, Cc, core, prevAl, prevAl, al, al);
			}
			prevA = A; prevB = B; prevC = Cc; prevD = D; prevAl = al;
		}
	}

	// ---------------------------------------------------------------- 태양 구슬 (화면을 보는 빛 + 십자 빛번짐)
	static void gradRing(List<float[]> out, Vec3 c, Vec3 eu, Vec3 ev, float r0, float r1, int col, float a0, float a1, int seg) {
		for (int i = 0; i < seg; i++) {
			double t0 = i * Math.PI * 2 / seg, t1 = (i + 1) * Math.PI * 2 / seg;
			Vec3 d0 = eu.scale(Math.cos(t0)).add(ev.scale(Math.sin(t0))), d1 = eu.scale(Math.cos(t1)).add(ev.scale(Math.sin(t1)));
			quad(out, c.add(d0.scale(r0)), c.add(d1.scale(r0)), c.add(d1.scale(r1)), c.add(d0.scale(r1)), col, a0, a0, a1, a1);
		}
	}
	private static void sun(Shape s, Vec3 c, float u, float ticks, List<float[]> glow) {
		Vec3 toCam = c.scale(-1).normalize();
		Vec3 eu = toCam.cross(new Vec3(0, 1, 0)); if (eu.lengthSqr() < 1e-6) eu = new Vec3(1, 0, 0); eu = eu.normalize();
		Vec3 ev = eu.cross(toCam).normalize();
		float env = u < 0.1F ? outCubic(u / 0.1F) : 1 - smooth((u - 0.55F) / 0.45F);
		float R = s.size * (0.6F + 0.4F * env) * (1 + 0.04F * Mth.sin(ticks * 0.5F));
		int core = mix(s.color, 0xFFFFFF, 0.85F);
		gradRing(glow, c, eu, ev, 0.001F, R * 0.5F, core, env, env * 0.95F, 40);
		gradRing(glow, c, eu, ev, R * 0.5F, R, s.color, env * 0.9F, env * 0.35F, 40);
		gradRing(glow, c, eu, ev, R, R * 2.4F, s.color, env * 0.35F, 0, 40);
		// 빛 고리 (번진 원)
		gradRing(glow, c, eu, ev, R * 2.6F, R * 2.75F, s.color, env * 0.4F, env * 0.15F, 48);
		// 십자 빛번짐 (가로 길게, 세로 짧게)
		float L = R * 7, Lv = R * 4, wd = R * 0.16F;
		Vec3 sx = ev.scale(wd / 2), sy = eu.scale(wd / 2);
		quad(glow, c.subtract(sx), c.add(sx), c.add(eu.scale(L)).add(sx.scale(0.1)), c.add(eu.scale(L)).subtract(sx.scale(0.1)), core, env, env, 0, 0);
		quad(glow, c.subtract(sx), c.add(sx), c.subtract(eu.scale(L)).add(sx.scale(0.1)), c.subtract(eu.scale(L)).subtract(sx.scale(0.1)), core, env, env, 0, 0);
		quad(glow, c.subtract(sy), c.add(sy), c.add(ev.scale(Lv)).add(sy.scale(0.1)), c.add(ev.scale(Lv)).subtract(sy.scale(0.1)), core, env, env, 0, 0);
		quad(glow, c.subtract(sy), c.add(sy), c.subtract(ev.scale(Lv)).add(sy.scale(0.1)), c.subtract(ev.scale(Lv)).subtract(sy.scale(0.1)), core, env, env, 0, 0);
		// 천천히 도는 빛살
		for (int i = 0; i < 10; i++) {
			double a = ticks * 0.02 + i * Math.PI / 5;
			Vec3 d = eu.scale(Math.cos(a)).add(ev.scale(Math.sin(a)));
			Vec3 side = eu.scale(-Math.sin(a)).add(ev.scale(Math.cos(a))).scale(R * 0.12F);
			float len = R * (1.8F + (i % 2) * 1.2F);
			quad(glow, c.add(d.scale(R * 0.6F)).subtract(side), c.add(d.scale(R * 0.6F)).add(side), c.add(d.scale(len)), c.add(d.scale(len)), s.color, env * 0.55F, env * 0.55F, 0, 0);
		}
	}

	// ---------------------------------------------------------------- 빛의 파도 (카메라 방향과 상관없이 입체로 보이게 여러 면)
	private static void wave(Shape s, Vec3 a, Vec3 b, float u, float ticks, List<float[]> glow) {
		Vec3 d = b.subtract(a);
		double L = d.length();
		if (L < 1e-3) return;
		Vec3 f = d.scale(1 / L);
		Vec3 side = f.cross(new Vec3(0, 1, 0));
		if (side.lengthSqr() < 1e-6) side = new Vec3(1, 0, 0);
		side = side.normalize();
		Vec3 up = side.cross(f).normalize();
		float grow = outCubic(ticks / Math.max(2F, s.life * 0.25F));
		float env = u < 0.05F ? u / 0.05F : 1 - smooth((u - 0.5F) / 0.5F);
		double cur = L * grow;
		float W = s.size;
		int core = mix(s.color, 0xFFFFFF, 0.85F);
		int n = Math.max(8, (int) (L / 2));
		for (int i = 0; i < n; i++) {
			double t0 = cur * i / n, t1 = cur * (i + 1) / n;
			float k0 = (float) (t0 / Math.max(1e-3, cur)), k1 = (float) (t1 / Math.max(1e-3, cur));
			// 앞머리 쪽이 가장 밝고 굵음
			float h0 = 0.55F + 0.45F * k0, h1 = 0.55F + 0.45F * k1;
			// 시작(시전자 쪽)은 흐리게 → 앞으로 갈수록 밝게 (카메라 바로 앞이 판처럼 보이지 않게)
			float al0 = env * smooth(k0 / 0.3F) * (0.5F + 0.5F * k0), al1 = env * smooth(k1 / 0.3F) * (0.5F + 0.5F * k1);
			Vec3 p0 = a.add(f.scale(t0)), p1 = a.add(f.scale(t1));
			// 바닥 띠 (가운데 흰 심 → 바깥 색 → 투명)
			for (int sd = -1; sd <= 1; sd += 2) {
				Vec3 s0 = side.scale(sd * W * 0.5 * h0), s1 = side.scale(sd * W * 0.5 * h1);
				quad(glow, p0, p1, p1.add(s1), p0.add(s0), s.color, al0 * 0.8F, al1 * 0.8F, 0, 0);
				quad(glow, p0, p1, p1.add(s1.scale(0.3)), p0.add(s0.scale(0.3)), core, al0, al1, al1 * 0.4F, al0 * 0.4F);
			}
			// 세로 빛벽 + 비스듬한 날개 둘 (어느 쪽에서 봐도 두께가 보임)
			Vec3[] dirs = {up, up.add(side.scale(0.9)).normalize(), up.subtract(side.scale(0.9)).normalize()};
			for (int q = 0; q < 3; q++) {
				float H = W * (q == 0 ? 0.55F : 0.4F);
				Vec3 v0 = dirs[q].scale(H * h0), v1 = dirs[q].scale(H * h1);
				quad(glow, p0, p1, p1.add(v1), p0.add(v0), s.color, al0 * 0.6F, al1 * 0.6F, 0, 0);
				quad(glow, p0, p1, p1.add(v1.scale(0.35)), p0.add(v0.scale(0.35)), core, al0 * 0.8F, al1 * 0.8F, 0, 0);
			}
		}
		// 앞머리 빛덩이 (화면을 봄)
		Vec3 head = a.add(f.scale(cur)).add(up.scale(W * 0.15));
		Vec3 toCam = head.scale(-1).normalize();
		Vec3 eu = toCam.cross(new Vec3(0, 1, 0)); if (eu.lengthSqr() < 1e-6) eu = new Vec3(1, 0, 0); eu = eu.normalize();
		Vec3 ev = eu.cross(toCam).normalize();
		gradRing(glow, head, eu, ev, 0.001F, W * 0.45F, core, env, env * 0.6F, 28);
		gradRing(glow, head, eu, ev, W * 0.45F, W * 1.1F, s.color, env * 0.6F, 0, 28);
	}
}
