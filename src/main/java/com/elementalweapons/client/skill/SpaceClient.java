package com.elementalweapons.client.skill;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.client.ui.Ui;
import com.elementalweapons.skill.SkillNet;
import com.elementalweapons.skill.SpaceArts;

/** 공간술사 화면 표시: 조준점 옆 네모 틀(굴절). 테두리가 한 바퀴 다 차면 준비됨. 거울 차원의 남은 시간은 아래 막대 */
public final class SpaceClient {
	private SpaceClient() {}
	private static long ready, mirror;

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(SkillNet.Space.TYPE, (p, ctx) -> { long now = ctx.player().level().getGameTime(); ready = now + p.refract(); mirror = now + p.mirror(); });
		HudElementRegistry.addLast(ElementalWeaponsMod.id("space_hud"), SpaceClient::render);
	}

	private static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null || !SpaceArts.holds(mc.player) || mc.player.isSpectator()) return;
		int x = g.guiWidth() / 2 + 18, y = g.guiHeight() / 2 + 8, n = 14; float now = mc.level.getGameTime() + dt.getGameTimeDeltaPartialTick(false), wait = ready - now, left = mirror - now;
		if (wait > SpaceArts.REFRACT_CD) wait = 0; if (left > SpaceArts.MIRROR_TIME) left = 0;   // 다른 세계로 옮긴 뒤
		float u = 1 - Mth.clamp(wait / SpaceArts.REFRACT_CD, 0, 1), s = .5F + .5F * Mth.sin(now * .25F); int lit = Math.round(u * n * 4);
		for (int i = 0; i < n * 4; i++) {   // 위에서 시계 방향으로 차오르는 네모
			int k = i % n, q = i / n, px = q == 0 ? k : q == 1 ? n : q == 2 ? n - k : 0, py = q == 0 ? 0 : q == 1 ? k : q == 2 ? n : n - k;
			g.fill(x + px, y + py, x + px + 1, y + py + 1, i < lit ? u >= 1 ? 0xFF8FE4FF : 0xFF9A6CFF : 0x70201840);
		}
		int c = u >= 1 ? (int) (150 + 105 * s) << 24 | 0xD8F6FF : 0x80483A80; g.outline(x + 4, y + 4, 7, 7, c); if (u >= 1) { g.fill(x + 6, y + 6, x + 9, y + 9, c); for (int i = 1; i < 4; i++) { g.fill(x + i, y + i, x + i + 1, y + i + 1, c); g.fill(x + n - i, y + i, x + n - i + 1, y + i + 1, c); g.fill(x + i, y + n - i, x + i + 1, y + n - i + 1, c); g.fill(x + n - i, y + n - i, x + n - i + 1, y + n - i + 1, c); } }
		else Ui.fit(g, String.valueOf((int) Math.ceil(wait / 20)), x + 8, y + 4, 0xFFE6DEFF, 12, .9F, true);
		if (left > 0) { g.fill(x - 4, y + 18, x + 20, y + 20, 0x90141030); g.fill(x - 4, y + 18, x - 4 + Math.round(24 * left / SpaceArts.MIRROR_TIME), y + 20, 0xFFB48CFF); }
	}
}
