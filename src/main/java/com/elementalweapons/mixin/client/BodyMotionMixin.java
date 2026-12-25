package com.elementalweapons.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.anim.Motion;
import com.elementalweapons.client.anim.SwingStep;

/** 전투 동작 중 몸 전체의 움직임: 내딛기·떠오르기·제자리 돌기·구르기 (갑옷·무기·망토도 함께) */
@Mixin(AvatarRenderer.class)
public abstract class BodyMotionMixin {
	@Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"), require = 0)
	private void elementalweapons$body(AvatarRenderState s, PoseStack ps, float bodyRot, float scale, CallbackInfo ci) {
		if (!(s instanceof SwingStep st) || s.isPassenger || s.isVisuallySwimming || s.isFallFlying) return;
		float[] v = st.elementalweapons$move();
		float w = v[Motion.W];
		if (w <= 0.001F) return;
		// 돌고 난 뒤 풀릴 때 되감기지 않도록 한 바퀴를 뺀 각도로
		float yaw = w >= 0.999F ? v[Motion.OY] : (float) Math.IEEEremainder(v[Motion.OY], Math.PI * 2) * w;
		float roll = w >= 0.999F ? v[Motion.OX] : (float) Math.IEEEremainder(v[Motion.OX], Math.PI * 2) * w;
		float px = 0.9375F / 16F * w;
		if (yaw != 0) ps.rotateDegrees(Axis.YP, (float) -Math.toDegrees(yaw));
		ps.translate(v[Motion.PX] * px, v[Motion.PY] * px, -v[Motion.PZ] * px);
		if (roll != 0 || v[Motion.OZ] != 0) {
			ps.translate(0, 0.72F, 0);
			ps.rotateDegrees(Axis.XP, (float) -Math.toDegrees(roll));
			ps.rotateDegrees(Axis.ZP, (float) Math.toDegrees(v[Motion.OZ] * w));
			ps.translate(0, -0.72F, 0);
		}
	}
}
