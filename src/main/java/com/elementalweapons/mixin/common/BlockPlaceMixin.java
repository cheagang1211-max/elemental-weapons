package com.elementalweapons.mixin.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 플레이어가 놓은 나무·꽃은 '자연 재생' 대상에서 빼기 위해 자리를 기록 */
@Mixin(BlockItem.class)
public abstract class BlockPlaceMixin {
	@Inject(method = "place", at = @At("RETURN"))
	private void elementalweapons$placed(BlockPlaceContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
		if (ctx.getLevel() instanceof ServerLevel sl && cir.getReturnValue().consumesAction())
			com.elementalweapons.world.sky.Regrow.onPlaced(sl, ctx.getClickedPos());
	}
}
