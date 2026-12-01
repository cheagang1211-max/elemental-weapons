package com.elementalweapons.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.fx.CombatFx;

/** 아이템 모델 변환이 끝난 순간의 행렬로 칼끝·칼날 위치를 계산 */
@Mixin(targets = "net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState")
public abstract class ItemLayerTransformMixin {
	@Inject(method = "applyTransform", at = @At("TAIL"), require = 0)
	private void elementalweapons$sample(PoseStack.Pose pose, CallbackInfo ci) {
		CombatFx.sampleItem(pose.pose());
	}
}
