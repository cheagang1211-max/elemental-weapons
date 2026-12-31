package com.elementalweapons.client.skill;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.client.ui.Ui;
import com.elementalweapons.skill.AeonArts;
import com.elementalweapons.skill.SkillNet;

/** 시공술사 화면 표시: 조준점 옆 네모 속 시계. 테두리 = 영원회귀, 네 귀퉁이 보석 = 시공 공명, 아래 막대 = 평행세계의 나 */
public final class AeonClient {
	private AeonClient() {}
	private static long echo, heart, selves, leap; private static int res;

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(SkillNet.Aeon.TYPE, (p, ctx) -> { long now = ctx.player().level().getGameTime(); echo = now + p.echo(); heart = now + p.heart(); res = p.resonance(); selves = now + p.selves(); leap = now + p.leap(); });
		HudElementRegistry.addFirst(ElementalWeaponsMod.id("aeon_veil"), (g, dt) -> {
			Minecraft mc = Minecraft.getInstance(); if (mc.level == null) return;
			float[] v = com.elementalweapons.client.fx.AeonFx.veil(mc.gameRenderer.mainCamera().position(), mc.level.getGameTime() + dt.getGameTimeDeltaPartialTick(false)); if (v == null) return;
			if (v[0] > 0) g.fill(0, 0, g.guiWidth(), g.guiHeight(), (int) (255 * v[0]) << 24 | 0x02020E);
			if (v[1] > 0) g.fill(0, 0, g.guiWidth(), g.guiHeight(), (int) (255 * v[1]) << 24 | 0xFFF8E8);
		});
		HudElementRegistry.addLast(ElementalWeaponsMod.id("aeon_hud"), AeonClient::render);
	}

	/** 시공 도약의 닻이 남은 시간 비율 (0이면 없음) — 스킬 칸 Z에 '복귀'로 표시 */
	static float leap(float now) { float w = leap - now; return w <= 0 || w > AeonArts.LEAP_TIME ? 0 : w / AeonArts.LEAP_TIME; }

	private static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null || !AeonArts.holds(mc.player) || mc.player.isSpectator()) return;
		int cx = g.guiWidth() / 2 + 28, cy = g.guiHeight() / 2 + 18, n = 11; float now = mc.level.getGameTime() + dt.getGameTimeDeltaPartialTick(false), wait = echo - now, down = heart - now, own = selves - now;
		if (wait > AeonArts.ECHO) wait = 0; if (down > AeonArts.HEART) down = 0; if (own > AeonArts.SELF_TIME) own = 0;   // 다른 세계로 옮긴 뒤
		float u = 1 - Mth.clamp(wait / AeonArts.ECHO, 0, 1), s = .5F + .5F * Mth.sin(now * .25F); int side = n * 2, lit = Math.round(u * side * 4); boolean full = res >= AeonArts.FULL;
		for (int y = -n + 1; y < n; y++) g.fill(cx - n + 1, cy + y, cx + n, cy + y + 1, 0x70100C28);
		for (int i = 0; i < side * 4; i++) {   // 위에서 시계 방향으로 차오르는 네모 테두리
			int k = i % side, q = i / side, px = q == 0 ? k : q == 1 ? side : q == 2 ? side - k : 0, py = q == 0 ? 0 : q == 1 ? k : q == 2 ? side : side - k;
			g.fill(cx - n + px, cy - n + py, cx - n + px + 1, cy - n + py + 1, i < lit ? u >= 1 ? 0xFF7FE0E8 : 0xFF9A6CFF : 0x70302858);
		}
		for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6; int x = cx + (int) Math.round(Math.sin(a) * 7), y = cy - (int) Math.round(Math.cos(a) * 7); g.fill(x, y, x + 1, y + 1, down > 0 ? 0x905A5A70 : i % 3 == 0 ? 0xFFFFC860 : 0xFFD8F6FF); }   // 되감기가 준비되면 눈금이 켜짐
		double a = now * (full ? .5 : .06); for (int q = 0; q <= 5; q++) { int x = cx + (int) Math.round(Math.sin(a) * q), y = cy - (int) Math.round(Math.cos(a) * q); g.fill(x, y, x + 1, y + 1, 0xFFFFF4DC); }
		for (int q = 0; q <= 3; q++) { int x = cx + (int) Math.round(Math.sin(a / 12 + 2) * q), y = cy - (int) Math.round(Math.cos(a / 12 + 2) * q); g.fill(x, y, x + 1, y + 1, 0xFFFFC860); }
		for (int i = 0; i < 4; i++) {   // 공명 네 겹
			int x = cx + (i == 0 || i == 3 ? -n : n), y = cy + (i < 2 ? -n : n), c = i < res ? full ? (int) (170 + 85 * s) << 24 | 0xFFD860 : 0xFF7FF0D8 : 0xFF2A2450;
			g.fill(x - 1, y - 2, x + 2, y + 3, c); g.fill(x - 2, y - 1, x + 3, y + 2, c);
		}
		if (full) Ui.fit(g, "공명!", cx, cy + n + 5, (int) (170 + 85 * s) << 24 | 0xFFD860, 40, 1F, true);
		else if (wait > 0) Ui.fit(g, String.valueOf((int) Math.ceil(wait / 20)), cx, cy + n + 5, 0xFFC8B8FF, 20, .8F, true);
		if (own > 0) { g.fill(cx - n, cy + n + 14, cx + n + 1, cy + n + 16, 0x90141030); g.fill(cx - n, cy + n + 14, cx - n + Math.round((n * 2 + 1) * own / AeonArts.SELF_TIME), cy + n + 16, 0xFF74F2CE); }
	}
}
