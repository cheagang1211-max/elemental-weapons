package com.elementalweapons.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.fx.CombatFx;

/** 손에 든 무기를 그릴 때 그 엔티티를 표시 → 실제 칼끝 위치를 검기 궤적에 씀 */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandTrailMixin {
	@Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0, cancellable = true)
	private void elementalweapons$begin(ArmedEntityRenderState s, ItemStackRenderState item, ItemStack stack, HumanoidArm arm, PoseStack ps, SubmitNodeCollector c, int light, CallbackInfo ci) {
		if (s instanceof com.elementalweapons.client.anim.SwingStep st) CombatFx.beginItem(st.elementalweapons$id(), stack);
		// 대기 중인 지팡이: 손을 떠나 플레이어 주변 2블록 밖을 천천히 돌며 떠다님
		if (s instanceof net.minecraft.client.renderer.entity.state.HumanoidRenderState h && arm == h.mainArm
				&& stack.getItem() instanceof com.elementalweapons.item.ElementalWeaponItem w && w.type() == com.elementalweapons.item.WeaponType.STAFF
				&& com.elementalweapons.client.anim.Joints.stanceAmount(h) > 0.3F) {
			float t = h.ageInTicks;
			double ang = t * 0.035;   // 약 9초에 한 바퀴
			double R = 2.4 / 0.9375;  // 2블록 밖 (플레이어 모델 축소 보정)
			double wx = Math.cos(ang) * R, wz = Math.sin(ang) * R, wy = -0.35 + Math.sin(t * 0.09) * 0.12;
			double phi = Math.toRadians(-(180.0 - h.bodyRot));
			double x2 = wx * Math.cos(phi) + wz * Math.sin(phi), z2 = -wx * Math.sin(phi) + wz * Math.cos(phi);
			ps.pushPose();
			ps.translate(-x2, -wy, z2);
			ps.rotateDegrees(com.mojang.math.Axis.YP, (float) Math.toDegrees(-ang) + h.bodyRot);
			ps.rotateDegrees(com.mojang.math.Axis.XP, 180F);
			ps.rotateDegrees(com.mojang.math.Axis.ZP, (float) Math.sin(t * 0.05) * 8F);
			ps.translate(0, -0.35F, 0);
			item.submit(ps, c, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
			ps.popPose();
			CombatFx.endItem();
			ci.cancel();
		}
	}

	@Inject(method = "submitArmWithItem", at = @At("TAIL"), require = 0)
	private void elementalweapons$end(ArmedEntityRenderState s, ItemStackRenderState item, ItemStack stack, HumanoidArm arm, PoseStack ps, SubmitNodeCollector c, int light, CallbackInfo ci) {
		CombatFx.endItem();
	}
}
