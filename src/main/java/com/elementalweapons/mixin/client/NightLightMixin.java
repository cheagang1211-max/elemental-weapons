package com.elementalweapons.mixin.client;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.fx.CombatFx;

/** 엑스칼리버: 바깥 햇빛을 줄여 땅도 밤처럼 어둡게 */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class NightLightMixin {
	@Inject(method = "extract", at = @At("TAIL"), require = 0)
	private void elementalweapons$night(LightmapRenderState st, float partial, CallbackInfo ci) {
		if (!CombatFx.nightDirty()) return;
		float k = CombatFx.night(partial);
		st.skyFactor *= 1F - 0.8F * k;
		st.needsUpdate = true;
	}
}
