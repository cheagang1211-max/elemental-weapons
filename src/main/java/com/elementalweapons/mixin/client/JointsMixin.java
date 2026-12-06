package com.elementalweapons.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.anim.Joints;

/** 관절 움직임: 팔꿈치·손목(아래팔 비틀기)·무릎을 공격·걷기·전투 자세에 맞춰 굽힘. 손에 든 무기도 아래팔 끝을 따라감 */
@Mixin(value = HumanoidModel.class, priority = 1200)
public abstract class JointsMixin<T extends HumanoidRenderState> implements Joints.Holder {
	@Shadow @Final public ModelPart head;
	@Shadow @Final public ModelPart body;
	@Shadow @Final public ModelPart rightArm;
	@Shadow @Final public ModelPart leftArm;
	@Shadow @Final public ModelPart rightLeg;
	@Shadow @Final public ModelPart leftLeg;

	@Unique private ModelPart[][] elementalweapons$lowers;

	@Override public ModelPart[][] elementalweapons$lowers() {
		if (elementalweapons$lowers == null)
			elementalweapons$lowers = new ModelPart[][]{Joints.lowers(rightArm, "right_sleeve"), Joints.lowers(leftArm, "left_sleeve"),
					Joints.lowers(rightLeg, "right_pants"), Joints.lowers(leftLeg, "left_pants")};
		return elementalweapons$lowers;
	}

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("HEAD"), require = 0)
	private void elementalweapons$resetJoints(T s, CallbackInfo ci) {
		for (ModelPart[] ls : elementalweapons$lowers()) for (ModelPart p : ls) p.resetPose();
	}

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"), require = 0)
	private void elementalweapons$joints(T s, CallbackInfo ci) {
		Joints.animate(s, head, body, rightArm, leftArm, rightLeg, leftLeg, elementalweapons$lowers());
	}

	@Inject(method = "translateToHand(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("TAIL"), require = 0)
	private void elementalweapons$handJoint(HumanoidRenderState s, HumanoidArm arm, PoseStack ps, CallbackInfo ci) {
		Joints.toHand(elementalweapons$lowers(), arm, ps, s);
	}
}
