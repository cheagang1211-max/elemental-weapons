package com.elementalweapons.mixin.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.effect.MobEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 기술을 쓰는 동안 스스로 느려질 때(숨은 효과) 화면이 좁아져 확대되는 것을 막음. 적에게 걸린 느려짐·활 조준은 그대로 */
@Mixin(AbstractClientPlayer.class)
public abstract class CastFovMixin {
	@Unique private int elementalweapons$castSlow = -100;

	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void elementalweapons$noCastZoom(CallbackInfoReturnable<Float> cir) {
		AbstractClientPlayer p = (AbstractClientPlayer) (Object) this;
		var slow = p.getEffect(MobEffects.SLOWNESS);
		if (slow != null && !slow.isVisible()) elementalweapons$castSlow = p.tickCount;
		int ago = p.tickCount - elementalweapons$castSlow;
		// 효과가 풀린 직후 몇 틱은 속도 값이 늦게 돌아올 수 있음
		if (ago >= 0 && ago <= 5 && !p.isUsingItem() && !p.isScoping() && cir.getReturnValueF() < 1F) cir.setReturnValue(1F);
	}
}
