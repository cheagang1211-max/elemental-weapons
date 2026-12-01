package com.elementalweapons.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1인칭 맨손: 3인칭에서 굽혀 둔 팔꿈치가 남지 않도록 펴 줌 */
@Mixin(AvatarRenderer.class)
public abstract class FirstPersonArmJointMixin {
	@Inject(method = "renderHand", at = @At("HEAD"), require = 0)
	private void elementalweapons$straighten(PoseStack ps, SubmitNodeCollector c, int light, Identifier skin, ModelPart arm, boolean sleeve, CallbackInfo ci) {
		for (ModelPart p : arm.getAllParts()) p.resetPose();
	}
}
