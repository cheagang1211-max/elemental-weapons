package com.elementalweapons.mixin.common;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.elementalweapons.skill.Slide;

/** 슬라이딩 중에는 앉기 키를 누르고 있어도 턱 끝에서 멈추지 않음 */
@Mixin(Player.class)
public abstract class SlideEdgeMixin {
	@Inject(method = "isStayingOnGroundSurface", at = @At("HEAD"), cancellable = true)
	private void elementalweapons$slide(CallbackInfoReturnable<Boolean> cir) { if (Slide.active((Player) (Object) this)) cir.setReturnValue(false); }
}
