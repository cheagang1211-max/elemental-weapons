package com.elementalweapons.mixin.client;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.fx.CombatFx;

/** 엑스칼리버: 바깥 햇빛을 줄여 땅도 밤처럼 어둡게 (연출 동안은 매 프레임 빛 지도를 새로 계산) */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class NightLightMixin {
	@Shadow private boolean needsUpdate;
	private static boolean elementalweapons$logged;

	@Inject(method = "extract", at = @At("HEAD"), require = 0)
	private void elementalweapons$force(LightmapRenderState st, float partial, CallbackInfo ci) {
		if (CombatFx.nightDirty()) this.needsUpdate = true;
	}

	@Inject(method = "extract", at = @At("TAIL"), require = 0)
	private void elementalweapons$night(LightmapRenderState st, float partial, CallbackInfo ci) {
		if (!CombatFx.nightDirty()) return;
		float k = CombatFx.night(partial);
		float m = 1F - 0.82F * k;
		st.skyFactor *= m;
		if (st.skyLightColor != null) st.skyLightColor = new org.joml.Vector3f(st.skyLightColor.x() * m, st.skyLightColor.y() * m, st.skyLightColor.z() * (1F - 0.7F * k));
		st.darknessEffectScale = Math.max(st.darknessEffectScale, 0.28F * k);
		st.needsUpdate = true;
		if (k > 0.9F && !elementalweapons$logged) { elementalweapons$logged = true; com.elementalweapons.ElementalWeaponsMod.LOGGER.info("[NIGHT] lightmap sky {} ", st.skyFactor); }
	}
}
