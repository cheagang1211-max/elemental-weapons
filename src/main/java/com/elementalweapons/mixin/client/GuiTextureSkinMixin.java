package com.elementalweapons.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import com.elementalweapons.client.ui.GuiSkin;

/** 가방·상자 같은 창 그림을 불러올 때 우리 색으로 */
@Mixin(TextureContents.class)
abstract class GuiTextureSkinMixin {
	@Inject(method = "load", at = @At("RETURN"))
	private static void ew$skin(ResourceManager rm, Identifier id, CallbackInfoReturnable<TextureContents> cir) { GuiSkin.texture(id, cir.getReturnValue().image()); }
}
