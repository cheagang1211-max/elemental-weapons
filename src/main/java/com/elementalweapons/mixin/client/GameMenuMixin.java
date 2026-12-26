package com.elementalweapons.mixin.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** ESC: 기본 일시정지 화면 대신 우리 게임 메뉴 (메뉴 없이 멈추기 F3+ESC 는 그대로) */
@Mixin(Gui.class)
public abstract class GameMenuMixin {
	@WrapOperation(method = "setPauseScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private void elementalweapons$menu(Gui gui, Screen screen, Operation<Void> original) {
		original.call(gui, screen instanceof PauseScreen p && p.showsPauseMenu() ? new com.elementalweapons.client.ui.GameMenuScreen() : screen);
	}
}
