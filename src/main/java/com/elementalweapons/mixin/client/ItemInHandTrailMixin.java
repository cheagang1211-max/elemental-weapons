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
	@Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0)
	private void elementalweapons$begin(ArmedEntityRenderState s, ItemStackRenderState item, ItemStack stack, HumanoidArm arm, PoseStack ps, SubmitNodeCollector c, int light, CallbackInfo ci) {
		if (s instanceof com.elementalweapons.client.anim.SwingStep st) CombatFx.beginItem(st.elementalweapons$id(), stack);
	}

	@Inject(method = "submitArmWithItem", at = @At("TAIL"), require = 0)
	private void elementalweapons$end(ArmedEntityRenderState s, ItemStackRenderState item, ItemStack stack, HumanoidArm arm, PoseStack ps, SubmitNodeCollector c, int light, CallbackInfo ci) {
		CombatFx.endItem();
	}
}
