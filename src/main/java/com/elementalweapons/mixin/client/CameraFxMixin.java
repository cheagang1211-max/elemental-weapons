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
		var cam = (Camera) (Object) this;
		var mc = net.minecraft.client.Minecraft.getInstance();
		float slide = com.elementalweapons.client.skill.SlideClient.amount(dt.getGameTimeDeltaPartialTick(false));
		if (slide > 0 && mc.player != null && cam.entity() == mc.player && !cam.isDetached()) {   // 슬라이딩: 눈높이를 바닥 가까이
			double feet = net.minecraft.util.Mth.lerp(dt.getGameTimeDeltaPartialTick(false), mc.player.yOld, mc.player.getY()), drop = Math.max(0, cam.position().y - feet - 0.8) * slide;
			setPosition(cam.position().add(0, -drop, 0));
		}
		float[] s = CombatFx.cameraShake(dt.getGameTimeDeltaPartialTick(false));
		if (s != null) setRotation(yRot() + s[0], xRot() + s[1]);
		if (CombatFx.debugCamPos != null) { setPosition(CombatFx.debugCamPos); setRotation(CombatFx.debugCamYaw, CombatFx.debugCamPitch); }
	}

	/** 크로노스의 종언: 카메라가 부드럽게 물러남 */
	@org.spongepowered.asm.mixin.injection.ModifyVariable(method = "getMaxZoom", at = @At("HEAD"), argsOnly = true)
	private float elementalweapons$zoom(float far) {
		var mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.player == null || mc.level == null || ((Camera) (Object) this).entity() != mc.player) return far;
		return far + com.elementalweapons.client.fx.ChronoFx.zoom(mc.player.getId(), mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false))
				+ com.elementalweapons.client.fx.DragonFx.zoom(mc.player.getId(), mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false))
				+ com.elementalweapons.client.fx.SpaceFx.zoom(mc.player.getId(), mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false))
				+ com.elementalweapons.client.fx.AeonFx.zoom(mc.player.getId(), mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
	}

	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true, require = 0)
	private void elementalweapons$fov(float partial, CallbackInfoReturnable<Float> cir) {
		float m = CombatFx.fovMul() * (1 + 0.1F * com.elementalweapons.client.skill.SlideClient.amount(partial));
		if (m != 1F) cir.setReturnValue(cir.getReturnValue() * m);
	}
}
