package com.elementalweapons.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;

import com.elementalweapons.client.ui.BagExtras;

/** 가방 화면: 위에 바로가기 탭, 아래에 내 능력 줄 */
@Mixin(InventoryScreen.class)
abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {
	@Unique private BagExtras ew$bag;
	private InventoryScreenMixin(InventoryMenu m, Inventory i, Component c) { super(m, i, c); }

	@Inject(method = "init", at = @At("TAIL"))
	private void ew$tabs(CallbackInfo ci) { ew$bag = new BagExtras(); ew$bag.tabs().forEach(this::addRenderableWidget); }

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void ew$frame(GuiGraphicsExtractor g, int mx, int my, float pt, CallbackInfo ci) { if (ew$bag != null) ew$bag.draw(g, leftPos, topPos, imageWidth, imageHeight); }
}
