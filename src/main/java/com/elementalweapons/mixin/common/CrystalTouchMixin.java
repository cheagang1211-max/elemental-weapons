package com.elementalweapons.mixin.common;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.item.OwnCrystal;

/** 내 속성이 아닌 원소 결정은 닿아도 줍지 않음 */
@Mixin(ItemEntity.class)
public abstract class CrystalTouchMixin {
	@Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
	private void elementalweapons$own(Player p, CallbackInfo ci) {
		if (!OwnCrystal.allowed(p, ((ItemEntity) (Object) this).getItem())) ci.cancel();
	}
}
