package com.elementalweapons.client.skill;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.client.fx.ChronoFx;
import com.elementalweapons.client.ui.Ui;
import com.elementalweapons.skill.ChronoArts;
import com.elementalweapons.skill.SkillNet;

/** 시간술사 화면 표시: 조준점 옆 작은 시계(열두 번 맞히면 정각), 궁극기의 암전과 한 줄기 빛 */
public final class ChronoClient {
	private ChronoClient() {}
	private static int hour; private static float shown; private static long changed;

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(SkillNet.Hour.TYPE, (p, ctx) -> { if (p.hour() < hour) shown = 0; hour = p.hour(); changed = System.nanoTime(); });
		HudElementRegistry.addFirst(ElementalWeaponsMod.id("chrono_veil"), ChronoClient::veil);
		HudElementRegistry.addLast(ElementalWeaponsMod.id("chrono_hud"), ChronoClient::render);
	}

	private static void veil(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance(); if (mc.level == null) return;
		var cam = mc.gameRenderer.mainCamera(); float[] v = ChronoFx.veil(cam.position(), mc.level.getGameTime() + dt.getGameTimeDeltaPartialTick(false)); if (v == null) return;
		int w = g.guiWidth(), h = g.guiHeight(), cx = w / 2;
		if (v[0] > 0) g.fill(0, 0, w, h, (int) (255 * v[0]) << 24 | 0x01060A);
		if (v[1] > 0) { int half = (int) (h / 2F * v[1]), y0 = h / 2 - half, y1 = h / 2 + half; for (int k = 9; k >= 1; k--) g.fill(cx - k, y0, cx + k + 1, y1, (int) (22 * v[1]) << 24 | 0x3CFFB4); g.fill(cx, y0, cx + 1, y1, 0xFFF4FFFA); }
		if (v[2] > 0) g.fill(0, 0, w, h, (int) (255 * v[2]) << 24 | 0xE8FFF6);
	}

	private static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance(); if (mc.player == null || !ChronoArts.holds(mc.player) || mc.player.isSpectator()) return;
		shown += (hour - shown) * Math.min(1, dt.getGameTimeDeltaTicks() * .4F);
		int cx = g.guiWidth() / 2 + 24, cy = g.guiHeight() / 2 + 14, R = 9; boolean full = hour >= 12; float pop = Math.max(0, 1 - (System.nanoTime() - changed) / 2.5E8F); int on = full ? 0xFFFFD34D : 0xFF74F2CE;
		for (int y = -R; y <= R; y++) { int k = (int) Math.sqrt(R * R - y * y); g.fill(cx - k, cy + y, cx + k + 1, cy + y + 1, 0x90081418); }
		for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6; int x = cx + (int) Math.round(Math.sin(a) * R), y = cy - (int) Math.round(Math.cos(a) * R); boolean lit = i == 0 ? full : i <= hour; g.fill(x - 1, y - 1, x + 1, y + 1, lit ? on : 0x705A6E78); }
		double a = shown * Math.PI / 6; for (int q = 0; q <= 6; q++) { int x = cx + (int) Math.round(Math.sin(a) * q), y = cy - (int) Math.round(Math.cos(a) * q); g.fill(x, y, x + 1, y + 1, pop > .4F ? on : 0xFFFFF4DC); }
		if (full) { float s = .5F + .5F * Mth.sin(mc.player.tickCount * .3F); g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFF4C0); Ui.fit(g, "정각!", cx + 1, cy + R + 4, (int) (170 + 85 * s) << 24 | 0xFFD34D, 40, 1F, true); }
	}
}
