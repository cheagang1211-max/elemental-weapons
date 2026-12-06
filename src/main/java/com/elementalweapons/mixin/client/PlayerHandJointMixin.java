package com.elementalweapons.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.anim.Joints;

/** 플레이어 모형은 손 위치 계산을 따로 하므로 여기서도 아래팔(팔꿈치) 회전을 적용 */
@Mixin(PlayerModel.class)
public abstract class PlayerHandJointMixin {
	@Inject(method = "translateToHand(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("TAIL"), require = 0)
	private void elementalweapons$handJoint(AvatarRenderState s, HumanoidArm arm, PoseStack ps, CallbackInfo ci) {
		if ((Object) this instanceof Joints.Holder h) Joints.toHand(h.elementalweapons$lowers(), arm, ps, s);
	}
}
