package com.elementalweapons.mixin.client;

import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 사람형 모형(플레이어·갑옷·좀비 등)의 팔·다리를 위/아래 두 마디로 나눔 → 팔꿈치·무릎 관절 */
@Mixin(LayerDefinition.class)
public abstract class LimbSplitMixin {
	@Inject(method = "create", at = @At("HEAD"), require = 0)
	private static void elementalweapons$split(MeshDefinition mesh, int w, int h, CallbackInfoReturnable<LayerDefinition> cir) {
		com.elementalweapons.client.anim.Joints.split(mesh);
	}
}
