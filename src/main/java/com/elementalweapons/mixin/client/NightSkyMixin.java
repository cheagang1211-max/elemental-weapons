package com.elementalweapons.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.fx.CombatFx;

/** 엑스칼리버: 하늘을 밤처럼 (하늘색 어둡게, 별 보이게, 노을 지움) */
@Mixin(SkyRenderer.class)
public abstract class NightSkyMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
	private void elementalweapons$night(ClientLevel level, float partial, Camera cam, SkyRenderState st, CallbackInfo ci) {
		float k = CombatFx.night(partial);
		if (k <= 0) return;
		float m = 1F - 0.88F * k;
		if (st.skyColor != null) st.skyColor = new Vector3f(st.skyColor.x() * m, st.skyColor.y() * m, st.skyColor.z() * (1F - 0.8F * k));
		st.starBrightness = Math.max(st.starBrightness, 0.9F * k);
		if (st.sunriseAndSunsetColor != null) st.sunriseAndSunsetColor = new Vector4f(st.sunriseAndSunsetColor.x(), st.sunriseAndSunsetColor.y(), st.sunriseAndSunsetColor.z(), st.sunriseAndSunsetColor.w() * (1F - k));
	}
}
