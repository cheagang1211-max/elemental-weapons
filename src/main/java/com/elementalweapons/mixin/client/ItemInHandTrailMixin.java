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
		// 어둠 마법사 궁극기: 지팡이 → 바이올린
		if (s instanceof com.elementalweapons.client.anim.SwingStep vst && s instanceof net.minecraft.client.renderer.entity.state.HumanoidRenderState vh
				&& com.elementalweapons.client.fx.ViolinFx.age(vst.elementalweapons$id(), 0F) >= 0) {
			elementalweapons$violin(vh, vst.elementalweapons$id(), item, arm, ps, c, light);
			if (arm == vh.mainArm) { CombatFx.endItem(); ci.cancel(); }
			return;
		}
		// 권갑: 한 켤레 — 반대쪽 주먹에도 똑같이 낌
		if (s instanceof net.minecraft.client.renderer.entity.state.HumanoidRenderState gh && arm == gh.mainArm && elementalweapons$gauntlet(stack) && !item.isEmpty()) {
			HumanoidArm other = arm == HumanoidArm.RIGHT ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
			@SuppressWarnings({"rawtypes", "unchecked"})
			net.minecraft.client.model.ArmedModel gm = (net.minecraft.client.model.ArmedModel) ((net.minecraft.client.renderer.entity.layers.RenderLayer<?, ?>) (Object) this).getParentModel();
			ps.pushPose();
			gm.translateToHand(gh, other, ps);
			ps.rotateDegrees(com.mojang.math.Axis.XP, -90F);
			ps.rotateDegrees(com.mojang.math.Axis.YP, 180F);
			ps.translate((other == HumanoidArm.LEFT ? -1 : 1) / 16F, 0.125F, -0.625F);
			item.submit(ps, c, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
			ps.popPose();
		}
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

	@org.spongepowered.asm.mixin.Unique
	private static boolean elementalweapons$gauntlet(ItemStack st) {
		return st.getItem() instanceof com.elementalweapons.item.ElementalWeaponItem w && w.type() == com.elementalweapons.item.WeaponType.GAUNTLET
				|| st.getItem() instanceof com.elementalweapons.item.TrainingWeaponItem t && t.type() == com.elementalweapons.item.WeaponType.GAUNTLET;
	}

	@org.spongepowered.asm.mixin.Unique
	private void elementalweapons$violin(net.minecraft.client.renderer.entity.state.HumanoidRenderState h, int id, ItemStackRenderState item, HumanoidArm arm, PoseStack ps, SubmitNodeCollector c, int light) {
		float m = com.elementalweapons.client.fx.ViolinFx.morph(id, 0F);
		var violin = com.elementalweapons.client.mesh.MeshLibrary.get("violin");
		var bow = com.elementalweapons.client.mesh.MeshLibrary.get("violin_bow");
		boolean main = arm == h.mainArm;
		@SuppressWarnings({"rawtypes", "unchecked"})
		net.minecraft.client.model.ArmedModel model = (net.minecraft.client.model.ArmedModel) ((net.minecraft.client.renderer.entity.layers.RenderLayer<?, ?>) (Object) this).getParentModel();
		float t = h.ageInTicks;
		if (m < 0.999F) {
			if (!main) return;
			// 변신 중: 손에서 지팡이가 작아지며 돌고, 그 자리에서 바이올린이 자라남
			ps.pushPose();
			model.translateToHand(h, arm, ps);
			ps.rotateDegrees(com.mojang.math.Axis.XP, -90F);
			ps.rotateDegrees(com.mojang.math.Axis.YP, 180F);
			ps.translate((arm == HumanoidArm.LEFT ? -1 : 1) / 16F, 0.125F, -0.625F);
			if (m < 0.98F && !item.isEmpty()) {
				ps.pushPose();
				float k = 1 - m;
				ps.rotateDegrees(com.mojang.math.Axis.YP, m * 540F);
				ps.scale(k, k, k);
				item.submit(ps, c, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
				ps.popPose();
			}
			if (violin != null && m > 0.02F) {
				ps.pushPose();
				ps.rotateDegrees(com.mojang.math.Axis.YP, (1 - m) * -540F);
				float k = 0.42F * m;
				ps.scale(k, k, k);
				ps.translate(-0.5F, -0.95F, -0.5F);
				c.submitCustomGeometry(ps, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(com.elementalweapons.client.mesh.WeaponMeshRenderer.WHITE),
						(pose, vc) -> violin.render(pose, vc, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY));
				ps.popPose();
			}
			ps.popPose();
			return;
		}
		if (!main) return;
		float sd = arm == HumanoidArm.LEFT ? -1F : 1F;
		if (bow != null) {
			// 연주 중: 오른손에 활
			ps.pushPose();
			model.translateToHand(h, arm, ps);
			ps.translate(0F, 0.6F, -0.05F);
			elementalweapons$orient(ps, new org.joml.Vector3f(sd * 0.96F, 0.05F, -0.28F), new org.joml.Vector3f(0F, 1F, 0F));
			ps.scale(0.5F, 0.5F, 0.5F);
			ps.translate(-0.531F, -0.234F, -0.5F);
			c.submitCustomGeometry(ps, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(com.elementalweapons.client.mesh.WeaponMeshRenderer.WHITE),
					(pose, vc) -> bow.render(pose, vc, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY));
			ps.popPose();
		}
		if (violin != null) {
			// 바이올린은 턱 밑 (몸 기준 고정), 반대쪽 앞으로 뻗음 — 왼손이 비어도 그려지도록 주 손 호출에서 그림
			ps.pushPose();
			ps.translate(-sd * 0.2F, 0.02F, -0.34F);
			elementalweapons$orient(ps, new org.joml.Vector3f(-sd * 0.55F, -0.16F, -0.82F), new org.joml.Vector3f(sd * 0.25F, -1F, -0.05F));
			ps.scale(0.55F, 0.55F, 0.55F);
			ps.translate(-0.609F, -0.194F, -0.575F);
			c.submitCustomGeometry(ps, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(com.elementalweapons.client.mesh.WeaponMeshRenderer.WHITE),
					(pose, vc) -> violin.render(pose, vc, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY));
			ps.popPose();
		}
	}

	/** 메쉬의 +Y(긴 축)를 dir로, +Z(윗면)를 up 쪽으로 돌림 */
	@org.spongepowered.asm.mixin.Unique
	private static void elementalweapons$orient(PoseStack ps, org.joml.Vector3f dir, org.joml.Vector3f up) {
		org.joml.Vector3f y = new org.joml.Vector3f(dir).normalize();
		org.joml.Vector3f z = new org.joml.Vector3f(up).sub(new org.joml.Vector3f(y).mul(up.dot(y))).normalize();
		org.joml.Vector3f x = new org.joml.Vector3f(y).cross(z).normalize();
		org.joml.Matrix3f r = new org.joml.Matrix3f(x, y, z);
		ps.last().pose().mul(new org.joml.Matrix4f(r));
		ps.last().normal().mul(r);
	}
}
