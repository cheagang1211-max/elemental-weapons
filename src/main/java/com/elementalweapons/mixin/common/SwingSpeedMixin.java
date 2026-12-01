package com.elementalweapons.mixin.common;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 원소 무기 휘두르는 동작 길이를 공격 속도에 맞춤 (빠를수록 동작도 빨라짐) — Combo.swingTicks 와 같은 규칙 */
@Mixin(LivingEntity.class)
public abstract class SwingSpeedMixin {
	@Inject(method = "getModifiedSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
	private void elementalweapons$speed(SwingAnimation anim, CallbackInfoReturnable<Integer> cir) {
		if (!((Object) this instanceof Player p)) return;
		var it = p.getMainHandItem().getItem();
		if (!(it instanceof com.elementalweapons.item.ElementalWeaponItem) && !(it instanceof com.elementalweapons.item.TrainingWeaponItem)) return;
		int d = Math.round(p.getCurrentItemAttackStrengthDelay());
		if (d < cir.getReturnValueI()) cir.setReturnValue(Math.max(4, d));
	}
}
