package com.elementalweapons.mixin.common;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.elementalweapons.item.OwnCrystal;

/** 내 속성이 아닌 원소 결정은 내 화면으로 보내지 않음 */
@Mixin(Entity.class)
public abstract class CrystalSeeMixin {
	@Inject(method = "broadcastToPlayer", at = @At("HEAD"), cancellable = true)
	private void elementalweapons$own(ServerPlayer p, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof ItemEntity e && !OwnCrystal.allowed(p, e.getItem())) cir.setReturnValue(false);
	}
}
