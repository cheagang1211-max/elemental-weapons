package com.elementalweapons.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;

/** 바닐라는 공격할 때마다 1인칭 무기를 화면 아래로 내렸다 올림 → 우리 무기는 내리지 않아 휘두르는 동작이 처음부터 보임 */
@Mixin(FirstPersonHandsAndItems.class)
public abstract class HandDipMixin {
	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"), require = 0)
	private float elementalweapons$noDip(LocalPlayer p, float partial, Operation<Float> op) {
		var item = p.getMainHandItem().getItem();
		return item instanceof ElementalWeaponItem || item instanceof TrainingWeaponItem ? 1F : op.call(p, partial);
	}
}
