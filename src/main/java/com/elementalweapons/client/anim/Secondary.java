package com.elementalweapons.client.anim;

import java.util.function.Function;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * 따라 움직이는 부위 (2차 동작): 몸이 돌거나 멈추면 꼬리·목·망토·날개·아래팔·턱이 한 박자 늦게 따라오고 출렁이다 멈춤.
 * 부위마다 스프링(용수철)을 달아, 끝 마디일수록 더 늦고 크게 흔들림 → 동작 사이가 끊기지 않고 흐르듯 이어짐.
 */
public final class Secondary {
	private Secondary() {}

	private static final class Spring {
		float x, v;
		void step(float target, float omega, float zeta, float dt) {
			int n = Math.max(1, (int) Math.ceil(dt / 0.5F));
			float h = dt / n;
			for (int i = 0; i < n; i++) {
				float a = omega * omega * (target - x) - 2 * zeta * omega * v;
				v += a * h; x += v * h;
			}
			if (!Float.isFinite(x)) { x = 0; v = 0; }
		}
	}
	private static Spring[] springs(int n) { Spring[] s = new Spring[n]; for (int i = 0; i < n; i++) s[i] = new Spring(); return s; }

	private static final class Boss {
		float last = -1, yaw, bx, by, ra, la;
		final Spring[] tailY = springs(8), tailX = springs(8), neckY = springs(4), neckX = springs(4), cape = springs(8), heads = springs(3);
		final Spring wing = new Spring(), wing2 = new Spring(), ra2 = new Spring(), la2 = new Spring(), jaw = new Spring();
	}
	private static final Int2ObjectOpenHashMap<Boss> BOSS = new Int2ObjectOpenHashMap<>();

	private static float wrap(float rad) { return Mth.wrapDegrees(rad * 57.29578F) / 57.29578F; }

	/** 보스·몹 모델: 다른 동작을 모두 더한 뒤 마지막에 부름 */
	public static void boss(int id, float age, float bodyYawDeg, float vy, Function<String, ModelPart> p) {
		Boss q = BOSS.computeIfAbsent(id, k -> new Boss());
		if (BOSS.size() > 512) BOSS.clear();
		ModelPart body = p.apply("body"), rA = p.apply("right_arm"), lA = p.apply("left_arm");
		float bx = body != null ? body.xRot : 0, by = body != null ? body.y : 0;
		float yaw = bodyYawDeg * Mth.DEG_TO_RAD + (body != null ? body.yRot : 0);
		float ra = rA != null ? rA.xRot : 0, la = lA != null ? lA.xRot : 0;
		float dt = q.last < 0 || age - q.last > 10 || age < q.last ? 0 : age - q.last;
		if (q.last < 0 || age - q.last > 10) { q.yaw = yaw; q.bx = bx; q.by = by; q.ra = ra; q.la = la; }
		if (dt > 0) {
			float yawV = wrap(yaw - q.yaw) / dt, pitchV = (bx - q.bx) / dt, liftV = (by - q.by) / dt - vy * 16F;
			float raV = (ra - q.ra) / dt, laV = (la - q.la) / dt;
			for (int i = 0; i < 8; i++) {
				float om = 0.55F / (1 + 0.3F * i);
				q.tailY[i].step(Mth.clamp(-yawV * (2.2F + 0.6F * i), -0.9F, 0.9F), om, 0.35F, dt);
				q.tailX[i].step(Mth.clamp(-pitchV * 2F + liftV * 0.03F, -0.6F, 0.6F), om, 0.35F, dt);
				q.cape[i].step(Mth.clamp(liftV * 0.05F - pitchV * 1.5F + Math.abs(yawV) * 0.4F, -0.6F, 0.7F), 0.45F / (1 + 0.25F * i), 0.4F, dt);
			}
			for (int i = 0; i < 4; i++) {
				q.neckY[i].step(Mth.clamp(-yawV * 1.2F, -0.4F, 0.4F), 0.6F / (1 + 0.2F * i), 0.45F, dt);
				q.neckX[i].step(Mth.clamp(-pitchV * 1.0F, -0.35F, 0.35F), 0.6F / (1 + 0.2F * i), 0.45F, dt);
			}
			for (int i = 0; i < 3; i++) q.heads[i].step(Mth.clamp(-yawV * 1.5F, -0.5F, 0.5F), 0.5F + 0.12F * i, 0.35F, dt);
			q.wing.step(Mth.clamp(liftV * 0.05F, -0.5F, 0.5F), 0.5F, 0.35F, dt);
			q.wing2.step(q.wing.x * 1.2F, 0.35F, 0.4F, dt);
			q.ra2.step(Mth.clamp(-raV * 1.6F, -0.9F, 0.9F), 0.7F, 0.4F, dt);
			q.la2.step(Mth.clamp(-laV * 1.6F, -0.9F, 0.9F), 0.7F, 0.4F, dt);
			q.jaw.step(Mth.clamp(liftV * 0.04F + Math.abs(yawV) * 0.3F, 0F, 0.3F), 0.8F, 0.4F, dt);
		}
		q.last = age; q.yaw = yaw; q.bx = bx; q.by = by; q.ra = ra; q.la = la;
		for (int i = 0; i < 8; i++) { ModelPart t = p.apply("tail" + (i + 1)); if (t == null) break; t.yRot += q.tailY[i].x; t.xRot += q.tailX[i].x; }
		for (int i = 0; i < 8; i++) { ModelPart c = p.apply("cape" + (i + 1)); if (c == null) break; c.xRot += q.cape[i].x; }
		for (int i = 0; i < 4; i++) { ModelPart n = p.apply("neck" + (i + 1)); if (n == null) break; n.yRot += q.neckY[i].x; n.xRot += q.neckX[i].x; }
		for (int i = 0; i < 3; i++) { ModelPart h = p.apply("head" + (i + 1)); if (h != null) h.yRot += q.heads[i].x; }
		ModelPart rw = p.apply("right_wing"), lw = p.apply("left_wing"), rw2 = p.apply("right_wing2"), lw2 = p.apply("left_wing2");
		if (rw != null) rw.zRot += q.wing.x; if (lw != null) lw.zRot -= q.wing.x;
		if (rw2 != null) rw2.zRot += q.wing2.x; if (lw2 != null) lw2.zRot -= q.wing2.x;
		ModelPart r2 = p.apply("right_arm2"), l2 = p.apply("left_arm2"), jaw = p.apply("jaw");
		if (r2 != null) r2.xRot += q.ra2.x; if (l2 != null) l2.xRot += q.la2.x;
		if (jaw != null) jaw.xRot += Math.max(0, q.jaw.x);
	}

	// ------------------------------------------------------------------ 플레이어
	private static final class Ply {
		float last = -1, yaw, ra, la, by;
		final Spring re = new Spring(), le = new Spring(), lean = new Spring(), bob = new Spring(), head = new Spring();
	}
	private static final Int2ObjectOpenHashMap<Ply> PLY = new Int2ObjectOpenHashMap<>();

	/** 팔꿈치 채찍(위팔이 빨리 돌면 아래팔이 늦게 따라옴), 방향 틀 때 몸 기울기, 몸이 내려앉을 때 출렁임 */
	public static void player(int id, float age, float bodyYawDeg, float moving, float amount, ModelPart body, ModelPart head, ModelPart rA, ModelPart lA, ModelPart[] rLow, ModelPart[] lLow) {
		Ply q = PLY.computeIfAbsent(id, k -> new Ply());
		if (PLY.size() > 512) PLY.clear();
		float yaw = bodyYawDeg * Mth.DEG_TO_RAD + body.yRot, ra = rA.xRot, la = lA.xRot, by = body.y;
		float dt = q.last < 0 || age - q.last > 10 || age < q.last ? 0 : age - q.last;
		if (q.last < 0 || age - q.last > 10) { q.yaw = yaw; q.ra = ra; q.la = la; q.by = by; }
		if (dt > 0) {
			float yawV = wrap(yaw - q.yaw) / dt, raV = (ra - q.ra) / dt, laV = (la - q.la) / dt, byV = (by - q.by) / dt;
			q.re.step(Mth.clamp(-raV * 0.9F, -0.8F, 0.5F), 0.8F, 0.42F, dt);
			q.le.step(Mth.clamp(-laV * 0.9F, -0.8F, 0.5F), 0.8F, 0.42F, dt);
			q.lean.step(Mth.clamp(-yawV * 1.4F * Mth.clamp(moving * 2F, 0.25F, 1F), -0.22F, 0.22F), 0.45F, 0.5F, dt);
			q.bob.step(Mth.clamp(byV * 0.8F, -1.5F, 1.5F), 0.6F, 0.35F, dt);
			q.head.step(Mth.clamp(-yawV * 0.5F, -0.25F, 0.25F), 0.6F, 0.45F, dt);
		}
		q.last = age; q.yaw = yaw; q.ra = ra; q.la = la; q.by = by;
		for (ModelPart p : rLow) p.xRot += Math.min(0.15F, q.re.x) * amount;
		for (ModelPart p : lLow) p.xRot += Math.min(0.15F, q.le.x) * amount;
		float ln = q.lean.x * amount, bb = q.bob.x * amount;
		body.zRot += ln;
		head.zRot += ln * 0.4F;
		head.yRot += q.head.x * amount;
		rA.zRot += ln * 0.5F; lA.zRot += ln * 0.5F;
		head.y += bb * 0.4F;
		rA.y += bb * 0.25F; lA.y += bb * 0.25F;
	}
}
