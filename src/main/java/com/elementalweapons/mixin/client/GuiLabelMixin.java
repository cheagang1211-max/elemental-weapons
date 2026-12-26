package com.elementalweapons.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/** 창이 어두워졌으니 진회색 글씨는 밝게 */
@Mixin(GuiGraphicsExtractor.class)
abstract class GuiLabelMixin {
	@ModifyVariable(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 2)
	private int ew$light(int color) { return color == 0xFF404040 && Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen ? 0xFFFFE9B8 : color; }
}
