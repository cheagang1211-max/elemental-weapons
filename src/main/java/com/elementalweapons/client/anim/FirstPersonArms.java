package com.elementalweapons.client.anim;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.elementalweapons.item.WeaponType;

/**
 * 1인칭에서 팔까지 함께 그리는 무기 (권갑 · 마총).
 * 주먹이 있을 자리(F)와 팔이 나오는 자리(S)를 화면 좌표(오른쪽 x, 위 y, 앞 -z)로 정하면 그 사이에 진짜 팔을 놓고 그 손에 무기를 끼움.
 */
public final class FirstPersonArms {
	private FirstPersonArms() {}

	private static final ItemStackRenderState ITEM = new ItemStackRenderState();
	private static final float[] CH = new float[Motion.SIZE];
	/** 지난 화면의 두 주먹 자리 (동작이 바뀔 때 튀지 않게 따라감) : [오른, 왼][F xyz, S xyz, 비틀기] */
	private static final float[][] CUR = new float[2][];
	private static long last;

	// 시각, 주먹 x y z, 팔 뿌리 x y z, 비틀기(도) — 오른손 기준, 왼손은 좌우를 뒤집어 씀
	private static final float[] GUARD = {0.40F, -0.36F, -0.74F, 0.62F, -1.0F, -0.12F, 0}, REST = {0.44F, -0.44F, -0.66F, 0.66F, -1.06F, -0.05F, 0};
	private static final float[][] STRAIGHT = {k(0, GUARD), {.12F, .46F, -.38F, -.56F, .66F, -.8F, .1F, 10}, {.2F, .47F, -.36F, -.5F, .66F, -.75F, .15F, 14}, {.35F, .06F, -.13F, -1.1F, .5F, -.62F, -.1F, -70},
			{.48F, .03F, -.11F, -1.18F, .46F, -.6F, -.16F, -78}, {.68F, .2F, -.24F, -.92F, .54F, -.8F, -.12F, -30}, k(1, GUARD)};
	private static final float[][] PULL = {k(0, GUARD), {.2F, .32F, -.28F, -.78F, .6F, -.95F, -.12F, 0}, {.36F, .5F, -.46F, -.54F, .66F, -1.0F, 0, 0}, {.6F, .48F, -.44F, -.58F, .66F, -1.0F, 0, 0}, k(1, GUARD)};
	private static final float[][] HOOK = {k(0, GUARD), {.12F, .66F, -.3F, -.6F, .8F, -.75F, .05F, 0}, {.2F, .74F, -.24F, -.6F, .85F, -.65F, .05F, 0}, {.35F, .06F, -.14F, -.98F, .85F, -.4F, -.38F, -60},
			{.47F, -.26F, -.18F, -.92F, .7F, -.4F, -.42F, -70}, {.7F, .02F, -.34F, -.8F, .64F, -.85F, -.2F, -30}, k(1, GUARD)};
	private static final float[][] BACKFIST = {k(0, GUARD), {.1F, -.1F, -.3F, -.62F, .55F, -.75F, -.2F, 0}, {.2F, .2F, -.2F, -.66F, .8F, -.6F, 0, 60}, {.3F, -.02F, -.1F, -1.06F, .74F, -.46F, -.3F, 90},
			{.42F, -.44F, -.14F, -.94F, .56F, -.46F, -.36F, 90}, {.58F, -.5F, -.36F, -.8F, .5F, -.7F, -.2F, 50}, {.8F, .3F, -.4F, -.7F, .62F, -1.0F, -.12F, 0}, k(1, GUARD)};
	private static final float[][] UPPER = {k(0, GUARD), {.1F, .36F, -.62F, -.5F, .5F, -1.2F, 0, 0}, {.17F, .3F, -.72F, -.56F, .42F, -1.36F, -.1F, 0}, {.25F, .1F, -.04F, -.84F, .3F, -.86F, -.56F, 0},
			{.4F, .08F, .16F, -.8F, .26F, -.68F, -.6F, 0}, {.62F, .12F, .1F, -.78F, .3F, -.72F, -.56F, 0}, {.8F, .3F, -.24F, -.74F, .5F, -.95F, -.25F, 0}, k(1, GUARD)};
	private static float[] k(float t, float[] p) { return new float[]{t, p[0], p[1], p[2], p[3], p[4], p[5], p[6]}; }

	private static float smooth(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

	private static float[] at(float[][] tr, float t) {
		float[] o = new float[7];
		int i = 0;
		while (i < tr.length - 2 && t > tr[i + 1][0]) i++;
		float[] a = tr[i], b = tr[i + 1];
		float u = smooth((t - a[0]) / (b[0] - a[0]));
		for (int c = 0; c < 7; c++) o[c] = Mth.lerp(u, a[c + 1], b[c + 1]);
		return o;
	}
	private static float[] mix(float[] a, float[] b, float u) { float[] o = new float[7]; for (int i = 0; i < 7; i++) o[i] = Mth.lerp(u, a[i], b[i]); return o; }

	/** 스킬 동작: 3인칭 몸동작의 어깨·팔꿈치 각도에서 주먹 자리를 얻음 */
	private static float[] fromBody(float rx, float ry, float re) {
		float ext = smooth(1 - Math.abs(re) / 1.7F), up = Mth.clamp((-rx - 1.55F) / 1.2F, -1.3F, 1F), pull = Mth.clamp((rx + .6F) / 1.2F, 0, 1);
		float[] o = mix(GUARD, new float[]{.08F, -.14F, -1.12F, .5F, -.64F, -.12F, -70}, ext);
		o[1] += up * (up > 0 ? .32F : .34F) * ext; o[2] += Math.abs(up) * .22F * ext;
		if (up > 0) { o[3] = Mth.lerp(up * ext, o[3], .3F); o[5] = Mth.lerp(up * ext, o[5], -.55F); }
		o[0] += pull * .1F - ry * .28F * (1 - ext * .4F) * -1; o[2] += pull * .28F; o[1] -= pull * .06F;
		o[0] = Mth.clamp(o[0], -.6F, .8F);
		return o;
	}

	/** 권갑: 두 팔과 두 주먹 */
	public static void gauntlets(AvatarRenderState av, ItemStack stack, float drop, float partial, PoseStack ps, SubmitNodeCollector c, int light) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		int step = SwingTracker.step(p);
		Motion.update(p, partial, step, CH);
		Motion.Live m = Motion.live(p);
		float w = CH[Motion.W];
		boolean mainRight = p.getMainArm() == HumanoidArm.RIGHT;
		float[] r, l;
		float age = p.tickCount + partial, breath = Mth.sin(age * 0.09F) * 0.008F;
		if (m == null || w <= 0.001F) { r = REST.clone(); l = REST.clone(); }
		else {
			float t = Mth.clamp(m.t(), 0, 1);
			if (m.swing()) switch (step) {
				case 1 -> { r = at(STRAIGHT, t); l = at(PULL, t); }
				case 2 -> { r = at(PULL, t); l = at(HOOK, t); }
				case 3 -> { r = at(BACKFIST, t); l = at(PULL, t); }
				case 5 -> { r = at(UPPER, t); l = at(PULL, t); }
				default -> { r = at(STRAIGHT, t); l = at(STRAIGHT, t); }
			} else { r = fromBody(CH[Motion.RX], CH[Motion.RY], CH[Motion.RE]); l = fromBody(CH[Motion.LX], -CH[Motion.LY], CH[Motion.LE]); }
			r = mix(REST, r, w); l = mix(REST, l, w);
		}
		r[1] += breath; l[1] -= breath;
		long now = System.nanoTime();
		float k = now - last > 300_000_000L ? 1 : 1 - (float) Math.exp(-(now - last) / 1.8E7);   // 18ms 만에 따라잡음
		last = now;
		for (int i = 0; i < 2; i++) { float[] v = i == 0 ? r : l; CUR[i] = CUR[i] == null || k >= 1 ? v : mix(CUR[i], v, k); }
		mc.getItemModelResolver().updateForLiving(ITEM, stack, mainRight ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, p);
		for (int i = 0; i < 2; i++) {
			boolean right = (i == 0) == mainRight;
			float[] v = CUR[i];
			float s = right ? 1 : -1;
			ps.pushPose();
			ps.translate(0, drop * -0.7F, 0);
			frame(ps, s * v[0], v[1], v[2], s * v[3], v[4], v[5], s * v[6], 0.82F);
			arm(av, ps, c, light, right);
			// 3인칭에서 손에 드는 자리와 똑같이 (팔 끝에 낌)
			ps.rotateDegrees(Axis.XP, -90F); ps.rotateDegrees(Axis.YP, 180F);
			ps.translate(0, 0.125F, 0);
			ITEM.submit(ps, c, light, OverlayTexture.NO_OVERLAY, 0);
			ps.popPose();
		}
	}

	private static final float K = 0.4F;   // 1인칭 총 크기

	/** 마총: 손에 쥔 총 + 반동 · 탄창 돌기 · 장전 */
	public static void gun(AvatarRenderState av, ItemStack stack, float drop, float partial, PoseStack ps, SubmitNodeCollector c, int light) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		Motion.update(p, partial, SwingTracker.step(p), CH);
		Motion.Live m = Motion.live(p);
		float s = p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1, age = p.tickCount + partial;
		// 반동: 확 튀었다가 살짝 지나쳐 돌아옴
		float a = com.elementalweapons.client.skill.GunClient.sinceShot(), big = com.elementalweapons.client.skill.GunClient.heavyShot() ? 1 : 0;
		float len = Mth.lerp(big, 6.5F, 13F), u = a / len, kick = u < 0 || u > 1 ? 0 : u < 0.12F ? smooth(u / 0.12F) : (1 - smooth((u - 0.12F) / 0.6F)) - 0.12F * Mth.sin(Mth.clamp((u - 0.6F) / 0.4F, 0, 1) * Mth.PI);
		float x = 0.38F, y = -0.33F + Mth.sin(age * 0.08F) * 0.006F, z = -0.66F, pitch = 4F, yaw = 1.5F, roll = 0;
		pitch += kick * Mth.lerp(big, 17, 27); z += kick * Mth.lerp(big, .12F, .15F); y += kick * Mth.lerp(big, .025F, .02F); roll += kick * Mth.lerp(big, 5, 12);
		if (p.isSprinting() && a > 14) { pitch -= 16; yaw += 14; y -= .03F; }
		// 스킬: 두 손으로 받쳐 들고 몸동작의 팔 높이를 따라감
		boolean skill = m != null && !m.swing() && !m.name().endsWith("장전") && !m.name().endsWith("슬라이딩");
		float w = skill ? CH[Motion.W] : 0;
		if (w > 0) { pitch += w * Mth.clamp((-CH[Motion.RX] - 1.52F) * 46F, -40, 60); x -= .1F * w; z += w * Mth.clamp(CH[Motion.RX] + 1.9F, 0, 1.2F) * .1F; roll += w * (float) Math.toDegrees(Mth.clamp(CH[Motion.RT] % Mth.TWO_PI, -7, 7)); }
		float sl = com.elementalweapons.client.skill.SlideClient.amount(partial);   // 슬라이딩: 총을 옆으로 살짝 눕힘
		roll -= sl * 20; yaw += sl * 3; x -= sl * .04F; y += sl * .03F;
		// 장전: 총을 눕혀 탄창을 열고 → 새 탄창을 밀어 넣어 돌린 뒤 → 탁 닫음
		float r = com.elementalweapons.client.skill.GunClient.reloading(), open = 0, tilt = 0;
		if (r >= 0) {
			tilt = smooth((r - .05F) / .17F) * (1 - smooth((r - .86F) / .14F)); open = smooth((r - .16F) / .12F) * (1 - smooth((r - .84F) / .06F));
			float snap = Mth.sin(Mth.clamp((r - .86F) / .12F, 0, 1) * Mth.PI), jolt = Mth.sin(Mth.clamp((r - .52F) / .12F, 0, 1) * Mth.PI);
			pitch += tilt * 34 - snap * 10; yaw += tilt * 14; roll += tilt * -38 + snap * 16; x -= tilt * .1F; y += tilt * .07F + jolt * .035F; z -= tilt * .02F;
		}
		ps.pushPose();
		ps.translate(0, drop * -0.7F, 0);
		// 오른팔
		ps.pushPose();
		frame(ps, s * (x + .015F), y - .015F, z + .05F, s * (x + .34F), y - .52F, z + .62F, s * (-20 - roll * .5F), 0.62F);
		arm(av, ps, c, light, s > 0);
		ps.popPose();
		// 왼손: 장전 때 새 탄창을 밀어 넣고, 스킬 때 총열을 받침
		float left = r >= 0 ? smooth((r - .22F) / .14F) * (1 - smooth((r - .8F) / .14F)) : 0;
		if (left > .01F || w > .01F) {
			float in = smooth((r - .36F) / .16F), k = Math.max(left, w);
			float lx = Mth.lerp(w, Mth.lerp(in, -.16F, x - .22F), x - .1F), ly = Mth.lerp(w, Mth.lerp(in, -.42F, y + .03F), y - .02F), lz = Mth.lerp(w, -.72F, z - .3F);
			ly -= (1 - k) * .5F;
			ps.pushPose();
			frame(ps, s * lx, ly, lz, s * (lx - .42F), ly - .6F, lz + .5F, s * 25, 0.62F);
			arm(av, ps, c, light, s < 0);
			ps.popPose();
		}
		// 총: 모형의 위(+Y)가 총구, +X 가 손잡이 쪽
		ps.translate(s * x, y, z);
		ps.rotateDegrees(Axis.YP, s * yaw); ps.rotateDegrees(Axis.XP, pitch); ps.rotateDegrees(Axis.ZP, -s * roll);
		Matrix3f b = new Matrix3f(new Vector3f(0, -1, 0), new Vector3f(0, 0, -1), new Vector3f(1, 0, 0));
		ps.last().pose().mul(new Matrix4f(b)); ps.last().normal().mul(b);
		ps.scale(K, K, K);
		ps.translate(-0.219F, 0.1875F, 0);
		mc.getItemModelResolver().updateForLiving(ITEM, stack, ItemDisplayContext.NONE, p);
		com.elementalweapons.client.mesh.WeaponMeshRenderer.drumSpin = com.elementalweapons.client.skill.GunClient.spin() + (skill ? age * 40F * w : 0);
		com.elementalweapons.client.mesh.WeaponMeshRenderer.drumOpen = open;
		try { ITEM.submit(ps, c, light, OverlayTexture.NO_OVERLAY, 0); }
		finally { com.elementalweapons.client.mesh.WeaponMeshRenderer.drumSpin = 0; com.elementalweapons.client.mesh.WeaponMeshRenderer.drumOpen = 0; }
		ps.popPose();
	}

	/** 팔 좌표계: 원점 = 주먹 끝, +Y = 어깨 → 주먹, 앞면이 위쪽 (3인칭 팔을 앞으로 든 것과 같은 방향) */
	private static void frame(PoseStack ps, float fx, float fy, float fz, float sx, float sy, float sz, float roll, float scale) {
		Vector3f y = new Vector3f(fx - sx, fy - sy, fz - sz).normalize(), up = new Vector3f(0, 1, 0.55F).normalize();
		Vector3f z = new Vector3f(up).sub(new Vector3f(y).mul(up.dot(y))).normalize().negate(), x = new Vector3f(y).cross(z);
		Matrix3f m = new Matrix3f(x, y, z);
		ps.translate(fx, fy, fz);
		ps.last().pose().mul(new Matrix4f(m)); ps.last().normal().mul(m);
		ps.rotateDegrees(Axis.YP, roll);
		ps.scale(scale, scale, scale);
	}

	/** 지금 자리(주먹 끝)에 맞춰 플레이어 팔을 그림 */
	private static void arm(AvatarRenderState av, PoseStack ps, SubmitNodeCollector c, int light, boolean right) {
		if (av.isInvisible) return;
		var ren = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(av);
		Identifier skin = av.skin.body().texturePath();
		float s = right ? 1 : -1;
		ps.pushPose();
		ps.scale(1, 1.25F, 1);                                // 팔 뿌리가 화면 안에 드러나지 않게 조금 길게
		ps.translate(s / 16F, -10 / 16F, 0);                    // 팔 상자 가운데 · 주먹 끝을 원점으로
		ps.rotateDegrees(Axis.ZP, (float) Math.toDegrees(-0.1) * s);
		ps.translate(s * 5 / 16F, -2 / 16F, 0);
		if (right) ren.renderRightHand(ps, c, light, skin, av.showRightSleeve); else ren.renderLeftHand(ps, c, light, skin, av.showLeftSleeve);
		ps.popPose();
	}

	public static boolean handles(ItemStack st) { return is(st, WeaponType.GAUNTLET) || is(st, WeaponType.GUN); }
	public static boolean is(ItemStack st, WeaponType type) {
		return st.getItem() instanceof com.elementalweapons.item.ElementalWeaponItem w && w.type() == type || st.getItem() instanceof com.elementalweapons.item.TrainingWeaponItem t && t.type() == type;
	}
}
