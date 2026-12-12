package com.elementalweapons.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.fx.CombatFx;

/** 엑스칼리버: 안개(지평선) 색도 밤처럼 */
@Mixin(FogRenderer.class)
public abstract class NightFogMixin {
	@Inject(method = "computeFogColor", at = @At("TAIL"), require = 0)
	private void elementalweapons$night(Camera cam, float partial, ClientLevel level, int dist, float darken, Vector4f out, CallbackInfo ci) {
		float k = CombatFx.night(partial);
		if (k <= 0) return;
		float m = 1F - 0.85F * k;
		int tint = CombatFx.nightTint();
		if (tint != 0) {
			float r = ((tint >> 16) & 255) / 255F, g = ((tint >> 8) & 255) / 255F, b = (tint & 255) / 255F;
			out.set(out.x() * m + r * 0.5F * k, out.y() * m + g * 0.5F * k, out.z() * m + b * 0.5F * k, out.w());
		} else out.set(out.x() * m, out.y() * m, out.z() * (1F - 0.75F * k), out.w());
	}
}
