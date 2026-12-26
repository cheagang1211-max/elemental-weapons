package com.elementalweapons.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.resources.Identifier;

import com.elementalweapons.client.ui.GuiSkin;

/** 단추·탭 같은 작은 창 그림도 같은 색으로 */
@Mixin(SpriteResourceLoader.class)
interface GuiSpriteSkinMixin {
	@ModifyExpressionValue(method = "lambda$create$0", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;read(Ljava/io/InputStream;)Lcom/mojang/blaze3d/platform/NativeImage;"))
	private static NativeImage ew$skin(NativeImage img, @Local(argsOnly = true) Identifier id) { GuiSkin.sprite(id, img); return img; }
}
