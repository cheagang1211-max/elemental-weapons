package com.elementalweapons.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.fx.TwinMoons;

/** 원래의 네모난 달 대신 큰 달 둘 */
@Mixin(SkyRenderer.class)
public abstract class TwinMoonsMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void elementalweapons$prepareMoons(CallbackInfo ci) { TwinMoons.prepare(); }

	@Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
	private void elementalweapons$noOldMoon(CallbackInfo ci) { ci.cancel(); }

	@Inject(method = "renderSunMoonAndStars", at = @At("TAIL"))
	private void elementalweapons$twinMoons(RenderPass pass, PoseStack ps, float sun, float moon, float stars, MoonPhase phase, float rain, float star, CallbackInfo ci) { TwinMoons.draw(pass, star, rain); }
}
