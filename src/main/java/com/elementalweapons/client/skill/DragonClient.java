package com.elementalweapons.client.skill;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.client.ui.Ui;
import com.elementalweapons.skill.DragonArts;
import com.elementalweapons.skill.SkillNet;

/** 용제 화면 표시: 조준점 옆 비늘 열 개(용혈). 가득 차면 타오르고, 각성 중에는 남은 시간이 줄어듦 */
public final class DragonClient {
	private DragonClient() {}
	private static int blood; private static long changed, until;

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(SkillNet.Blood.TYPE, (p, ctx) -> { if (p.stacks() > blood) changed = System.nanoTime(); blood = p.stacks(); until = ctx.player().level().getGameTime() + p.awake(); });
		HudElementRegistry.addLast(ElementalWeaponsMod.id("dragon_hud"), DragonClient::render);
	}

	private static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null || !DragonArts.holds(mc.player) || mc.player.isSpectator()) return;
		int cx = g.guiWidth() / 2 + 24, cy = g.guiHeight() / 2 + 14; float left = until - mc.level.getGameTime() - dt.getGameTimeDeltaPartialTick(false), pop = Math.max(0, 1 - (System.nanoTime() - changed) / 2.5E8F), s = .5F + .5F * Mth.sin(mc.player.tickCount * .3F); boolean full = blood >= DragonArts.MAX_BLOOD;
		for (int i = 0; i < DragonArts.MAX_BLOOD; i++) {   // 두 줄로 엇갈린 마름모 비늘
			int x = cx - 8 + i % 5 * 5 + (i / 5) * 2, y = cy - 4 + i / 5 * 6; boolean lit = i < blood; int c = !lit ? 0x80381418 : full ? 0xFF000000 | mix(0xFF5A28, 0xFFD24A, s) : i == blood - 1 && pop > .3F ? 0xFFFFF2C8 : 0xFFFF5A30;
			g.fill(x - 1, y - 2, x + 1, y + 3, c); g.fill(x - 2, y - 1, x + 2, y + 2, c); if (lit) g.fill(x - 1, y - 1, x, y, 0xFFFFE0A0);
		}
		if (left > 0) { int w = Math.round(26 * Math.min(1, left / DragonArts.AWAKE)); g.fill(cx - 11, cy + 8, cx + 16, cy + 10, 0x90200808); g.fill(cx - 11, cy + 8, cx - 11 + w, cy + 10, 0xFFFFC94A); }
		else if (full) Ui.fit(g, "용혈!", cx + 2, cy + 9, (int) (170 + 85 * s) << 24 | 0xFFB040, 40, 1F, true);
	}
	private static int mix(int a, int b, float t) { return (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255) << 16 | (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255) << 8 | (int) Mth.lerp(t, a & 255, b & 255); }
}
