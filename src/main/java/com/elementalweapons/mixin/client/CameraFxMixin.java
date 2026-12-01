package com.elementalweapons.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.elementalweapons.client.fx.CombatFx;

/** 화면 흔들림 · 시야 펀치 (CombatFx) */
@Mixin(Camera.class)
public abstract class CameraFxMixin {
	@Shadow public abstract float xRot();
	@Shadow public abstract float yRot();
	@Shadow protected abstract void setRotation(float yRot, float xRot);
	@Shadow protected abstract void setPosition(net.minecraft.world.phys.Vec3 pos);

	@Inject(method = "update", at = @At("TAIL"), require = 0)
	private void elementalweapons$shake(DeltaTracker dt, CallbackInfo ci) {
		float[] s = CombatFx.cameraShake(dt.getGameTimeDeltaPartialTick(false));
		if (s != null) setRotation(yRot() + s[0], xRot() + s[1]);
		if (CombatFx.debugCamPos != null) { setPosition(CombatFx.debugCamPos); setRotation(CombatFx.debugCamYaw, CombatFx.debugCamPitch); }
	}

	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true, require = 0)
	private void elementalweapons$fov(float partial, CallbackInfoReturnable<Float> cir) {
		float m = CombatFx.fovMul();
		if (m != 1F) cir.setReturnValue(cir.getReturnValue() * m);
	}
}
