package com.elementalweapons.client.skill;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.skill.SkillNet;
import com.elementalweapons.skill.Slide;

/** 총사 슬라이딩: 키 판단 · 미끄러지는 움직임 · 1인칭 시야 낮추기 */
public final class SlideClient {
	private SlideClient() {}

	private static int age = -1, rest, ran = 99, want, tick;
	private static boolean shift, sprint;
	private static Vec3 dir = Vec3.ZERO;
	private static float low, low0;

	/** 낮아진 정도 0~1 */
	public static float amount(float partial) { return Mth.lerp(partial, low0, low); }

	public static void initialize() { ClientTickEvents.END_CLIENT_TICK.register(mc -> { if (!mc.isPaused()) tick(mc); }); }

	private static void tick(Minecraft mc) {
		LocalPlayer p = mc.player;
		low0 = low;
		if (p == null) { stop(); low = low0 = 0; return; }
		boolean s = mc.options.keyShift.isDown() && mc.gui.screen() == null, r = mc.options.keySprint.isDown() && mc.gui.screen() == null;
		ran = p.isSprinting() ? 0 : Math.min(99, ran + 1);
		if (rest > 0) rest--;
		if (want > 0) want--;
		// 달리다가 앉기, 또는 앉아서 걷다가 달리기 키. 공중에서 누르면 내려앉는 순간 시작
		if (s && !shift && (ran <= 3 || r) || s && r && !sprint) want = 12;
		if (!s) want = 0;
		shift = s; sprint = r;
		if (age < 0 && want > 0 && rest == 0 && p.onGround() && Slide.can(p) && ClientPlayNetworking.canSend(SkillNet.SlideStart.TYPE)) {
			Vec3 d = heading(p);
			if (d != null) { dir = d; age = 0; want = 0; Slide.local = true; ClientPlayNetworking.send(new SkillNet.SlideStart()); }
		}
		if (age >= 0) {
			Vec3 v = p.getDeltaMovement();
			boolean blocked = age > 0 && p.horizontalCollision && !p.minorHorizontalCollision, jumped = v.y > 0.2;
			if (blocked || jumped || age >= Slide.TICKS || !Slide.can(p)) stop();
			else {
				float u = age / (float) Slide.TICKS, speed = Mth.lerp(u * u, 0.68F, 0.24F);
				p.setDeltaMovement(dir.x * speed, v.y, dir.z * speed);
				age++;
			}
		}
		low += ((age >= 0 ? 1 : 0) - low) * (age >= 0 ? 0.45F : 0.35F);
		if (low < 0.005F) low = 0;
	}

	private static void stop() { if (age >= 0) rest = Slide.REST; age = -1; Slide.local = false; }

	/** 누른 방향키 쪽 (없으면 시작하지 않음) */
	private static Vec3 heading(LocalPlayer p) {
		var o = Minecraft.getInstance().options;
		double f = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0), l = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
		if (f == 0 && l == 0) return null;
		double a = Math.toRadians(p.getYRot()), sin = Math.sin(a), cos = Math.cos(a);
		return new Vec3(l * cos - f * sin, 0, f * cos + l * sin).normalize();
	}
}
