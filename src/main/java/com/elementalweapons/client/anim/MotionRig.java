package com.elementalweapons.client.anim;

import static com.elementalweapons.client.anim.Motion.*;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Motion 값을 몸에 입힘: 엉덩이를 축으로 상체를 숙이고 돌리면 어깨·머리·팔이 진짜로 따라가고,
 * 다리를 벌리거나 굽힌 만큼 몸이 내려앉아 발이 땅에 붙음. 두손 무기는 왼손이 자루를 찾아가 잡음.
 */
public final class MotionRig {
	private MotionRig() {}

	private static Quaternionf euler(float x, float y, float z) { return new Quaternionf().rotationZYX(z, y, x); }

	/** 지금 자세(q0)와 목표를 w 만큼 섞어 부위에 적용 */
	private static void put(ModelPart p, Vector3f pos, Quaternionf q, float w) {
		if (pos != null) { p.x = Mth.lerp(w, p.x, pos.x); p.y = Mth.lerp(w, p.y, pos.y); p.z = Mth.lerp(w, p.z, pos.z); }
		Quaternionf r = w >= 0.999F ? q : euler(p.xRot, p.yRot, p.zRot).slerp(q, w);
		// 회전을 x·y·z 각도로 (팔이 정확히 옆을 향할 때도 값이 깨지지 않게 직접 계산)
		float[] a = angles(r);
		p.xRot = a[0]; p.yRot = a[1]; p.zRot = a[2];
	}
	private static float[] angles(Quaternionf r) {
		r.normalize();
		float[] p = new float[3];
		float sy = Mth.clamp(2 * (r.w * r.y - r.z * r.x), -1, 1);
		p[1] = (float) Math.asin(sy);
		if (Math.abs(sy) > 0.9999F) { p[0] = 0; p[2] = (float) (-2 * Math.signum(sy) * Math.atan2(r.x, r.w)); }
		else { p[0] = (float) Math.atan2(2 * (r.w * r.x + r.y * r.z), 1 - 2 * (r.x * r.x + r.y * r.y)); p[2] = (float) Math.atan2(2 * (r.w * r.z + r.x * r.y), 1 - 2 * (r.y * r.y + r.z * r.z)); }
		return p;
	}

	/**
	 * 곧게 찌르기: 몸이 어떻게 돌아가 있든 뒷손을 (sx, sy, sz) 에 두고 창끝이 정면을 향하도록 오른팔·손목 각도를 구해 v 에 적음.
	 * 팔꿈치는 창과 같은 평면에서 뒤로 빠지므로 손목을 비틀 필요가 없음
	 */
	static void thrust(float[] v) {
		float k = Mth.clamp(v[ST], 0, 1);
		v[ST] = 0;
		if (k <= 0.001F) return;
		Quaternionf torso = euler(v[BX], v[BY] + v[WY], v[BZ]);
		Vector3f neck = torso.transform(new Vector3f(0, -12, 0)).add(0, 12, 0), sr = torso.transform(new Vector3f(-5, 2, 0)).add(neck);
		Vector3f dir = new Vector3f(0, Mth.sin(v[SP]), -Mth.cos(v[SP]));
		float[] e = new float[1];
		Quaternionf q = reach(new Vector3f(v[SX], v[SY], v[SZ]).sub(sr), new Vector3f(dir).negate(), e);
		float[] a = angles(new Quaternionf(torso).conjugate().mul(q));
		Vector3f d = new Quaternionf(q).rotateX(e[0]).conjugate().transform(new Vector3f(dir));
		float wx = (float) Math.atan2(d.y, -d.z);
		if (k >= 0.999F) { v[RX] = a[0]; v[RY] = a[1]; v[RZ] = a[2]; }
		else { float[] m = angles(euler(v[RX], v[RY], v[RZ]).slerp(new Quaternionf(torso).conjugate().mul(q), k)); v[RX] = m[0]; v[RY] = m[1]; v[RZ] = m[2]; }
		v[RE] = Mth.lerp(k, v[RE], e[0]); v[RT] = Mth.lerp(k, v[RT], 0); v[WX] = Mth.lerp(k, v[WX], wx);
	}

	/** low: [오른팔꿈치, 왼팔꿈치, 오른무릎, 왼무릎, 오른손목, 왼손목] — 이미 계산된 값에 섞어 돌려줌 */
	public static void apply(float[] v, float amt, float pitch, boolean armsOnly, ModelPart head, ModelPart body, ModelPart rA, ModelPart lA, ModelPart rL, ModelPart lL, float[] low) {
		float w = v[W];
		if (w <= 0.001F) return;
		float aim = pitch * v[AIM];
		Quaternionf torso = new Quaternionf();
		Vector3f neck = new Vector3f(0, 0, 0);
		// 걷는 중에는 다리는 걸음을 더 많이 따라감
		float lw = armsOnly ? 0 : w * (1 - 0.6F * Mth.clamp(amt, 0, 1) * (1 - v[AIR]));
		if (!armsOnly) {
			torso = euler(v[BX] + aim * 0.35F, v[BY] + v[WY], v[BZ]);
			neck = torso.transform(new Vector3f(0, -12, 0)).add(0, 12, 0);
		} else neck.set(body.x, body.y, body.z);
		Quaternionf qr = new Quaternionf(torso).mul(euler(v[RX] + aim * 0.65F, v[RY], v[RZ]));
		Vector3f sr = torso.transform(new Vector3f(-5, 2, 0)).add(neck), sl = torso.transform(new Vector3f(5, 2, 0)).add(neck);
		float re = Mth.clamp(v[RE], -2.3F, 0.05F), le = Mth.clamp(v[LE], -2.3F, 0.05F), lt = v[LT];
		Quaternionf ql = new Quaternionf(torso).mul(euler(v[LX] + aim * 0.65F, v[LY], v[LZ]));
		// 왼손이 자루를 잡음
		if (v[G] > 0.01F && v[GRIP] != 0) {
			Quaternionf fore = new Quaternionf(qr).rotateX(re).rotateY(v[RT]);
			Vector3f hand = qr.transform(new Vector3f(0, 4, 0)).add(new Quaternionf(qr).rotateX(re).transform(new Vector3f(0, 6, 0))).add(sr);
			Vector3f blade = fore.transform(new Vector3f(0, Mth.sin(v[WX]), -Mth.cos(v[WX])));
			Vector3f to = hand.fma(v[GRIP], blade).sub(sl);
			float[] e = new float[1];
			Quaternionf q = reach(to, torso.transform(new Vector3f(0.45F, 1F, 0.35F)), e);
			ql.slerp(q, v[G]);
			le = Mth.lerp(v[G], le, e[0]); lt *= 1 - v[G];
		}
		if (!armsOnly) {
			put(body, neck, torso, w);
			head.x = Mth.lerp(w, head.x, neck.x); head.y = Mth.lerp(w, head.y, neck.y); head.z = Mth.lerp(w, head.z, neck.z);
			head.xRot += v[HX] * w; head.yRot += v[HY] * w; head.zRot = Mth.lerp(w, head.zRot, v[HZ]);
		}
		put(rA, armsOnly ? null : sr, qr, w);
		put(lA, armsOnly ? null : sl, ql, w);
		low[0] = Mth.lerp(w, low[0], re); low[1] = Mth.lerp(w, low[1], le);
		low[4] = Mth.lerp(w, low[4], v[RT]); low[5] = Mth.lerp(w, low[5], lt);
		if (armsOnly) return;
		// 다리: 골반과 함께 돌고, 내려앉은 만큼 온몸이 낮아짐
		Quaternionf pel = new Quaternionf().rotationY(v[WY]);
		Quaternionf qR = euler(v[RL], v[WY], v[RO]), qL = euler(v[LL], v[WY], v[LO]);
		put(rL, pel.transform(new Vector3f(-1.9F, 0, 0)).add(0, 12, 0), qR, lw);
		put(lL, pel.transform(new Vector3f(1.9F, 0, 0)).add(0, 12, 0), qL, lw);
		low[2] = Mth.lerp(lw, low[2], v[RK]); low[3] = Mth.lerp(lw, low[3], v[LK]);
		float drop = Math.max(0, 12 - Math.max(foot(rL, low[2]), foot(lL, low[3]))) * (1 - v[AIR]) * w;
		for (ModelPart p : new ModelPart[]{head, body, rA, lA, rL, lL}) p.y += drop;
	}

	/** 엉덩이에서 발끝까지 수직 길이 */
	private static float foot(ModelPart leg, float knee) {
		Quaternionf q = euler(leg.xRot, leg.yRot, leg.zRot);
		float y = q.transform(new Vector3f(0, 6, 0)).y;
		return y + q.rotateX(knee).transform(new Vector3f(0, 6, 0)).y;
	}

	/** 어깨에서 to 까지 손을 뻗는 두 마디 팔 (윗마디 4, 아랫마디 6). pole: 팔꿈치가 향할 쪽 */
	private static Quaternionf reach(Vector3f to, Vector3f pole, float[] elbow) {
		float d = Mth.clamp(to.length(), 2.6F, 9.9F);
		float c = (d * d - 52) / 48;              // 4² + 6² + 2·4·6·cos
		float e = -(float) Math.acos(Mth.clamp(c, -1, 1));
		elbow[0] = Math.max(e, -2.3F);
		Vector3f h = new Vector3f(0, 4 + 6 * Mth.cos(e), 6 * Mth.sin(e)).normalize();
		Vector3f n = new Vector3f(0, 4, 0); n.fma(-n.dot(h), h);
		if (n.lengthSquared() < 1e-4F) n.set(0, 0, 1).fma(-h.z, h);
		n.normalize();
		Vector3f x = new Vector3f(n).cross(h);
		Vector3f wd = to.lengthSquared() < 1e-4F ? new Vector3f(0, 1, 0) : new Vector3f(to).normalize();
		Vector3f wn = new Vector3f(pole).fma(-pole.dot(wd), wd);
		if (wn.lengthSquared() < 1e-4F) wn.set(1, 0, 0).fma(-wd.x, wd);
		wn.normalize();
		Vector3f wx = new Vector3f(wn).cross(wd);
		Matrix3f r = new Matrix3f(wx, wn, wd).mul(new Matrix3f(x, n, h).transpose());
		return new Quaternionf().setFromNormalized(r);
	}
}
