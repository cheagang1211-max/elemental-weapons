package com.elementalweapons.client.growth;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.elementalweapons.trial.TrialTower;

/** 시련의 탑 창: 왼쪽에 탑 그림(시작 층 고르기), 오른쪽에 규칙·보상·순위 */
public class TowerScreen extends Screen {
	private static final int W = 320, H = 200;
	private static final int[] ZONE_COL = {0xFF7BD36B, 0xFFFF8A3D, 0xFF8FD8FF, 0xFF9FF3FF, 0xFFB070FF, 0xFFFFD37A};
	private final TrialTower.Open data;
	private int left, top, pick;

	public TowerScreen(TrialTower.Open data) { super(Component.literal("시련의 탑")); this.data = data; pick = Math.min(26, data.best() / 5 * 5 + 1); }

	@Override
	protected void init() {
		left = (width - W) / 2; top = (height - H) / 2;
		for (int i = 0; i < 6; i++) {
			int f = i * 5 + 1; boolean ok = TrialTower.canStart(data.best(), f);
			Button b = addRenderableWidget(Button.builder(Component.literal(f + "층부터"), x -> { pick = f; }).bounds(left + 78, top + H - 32 - i * 26, 54, 18).build());
			b.active = ok;
		}
		addRenderableWidget(Button.builder(Component.literal("⚔ 도전"), b -> { ClientPlayNetworking.send(new TrialTower.Start(pick)); onClose(); }).bounds(left + W - 98, top + H - 28, 88, 20).build());
		addRenderableWidget(Button.builder(Component.literal("닫기"), b -> onClose()).bounds(left + W - 44, top + 6, 38, 14).build());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractBackground(g, mx, my, pt);
		g.fillGradient(left, top, left + W, top + H, 0xF21C1830, 0xF20E0A1C);
		g.outline(left, top, W, H, 0xFFE0A84A); g.outline(left + 2, top + 2, W - 4, H - 4, 0x40FFE0A0);
		// 탑: 여섯 구역 × 다섯 층, 넘은 층은 빛남
		for (int i = 0; i < 6; i++) {
			int y = top + H - 38 - i * 26, w = 58 - i * 5, x = left + 42 - w / 2, col = ZONE_COL[i];
			if (pick == i * 5 + 1) g.fill(x - 3, y - 1, x + w + 3, y + 26, 0x50FFFFFF);
			g.fill(x, y, x + w, y + 25, 0xFF2A2438); g.fill(x - 2, y + 23, x + w + 2, y + 26, 0xFF6A5030);
			for (int k = 0; k < 5; k++) { boolean on = data.best() >= i * 5 + k + 1; int fx = x + 3 + k * (w - 6) / 5; g.fill(fx, y + 7, fx + (w - 6) / 5 - 2, y + 18, on ? col : 0xFF15121E); }
		}
		int tx = left + 42;
		for (int k = 0; k < 8; k++) g.fill(tx - k, top + 24 + k - 8, tx + k + 1, top + 25 + k - 8, 0xFFB87838);
		g.fillGradient(left + 142, top + 26, left + W - 10, top + 98, 0x90302848, 0x901A1430);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		g.text(font, "⌛ 시련의 탑", left + 142, top + 10, 0xFFFFD37A, true);
		g.text(font, "최고 " + data.best() + " / " + TrialTower.TOP + "층", left + 214, top + 10, 0xFFE0D8F0, false);
		int x = left + 148, y = top + 31, zone = (pick - 1) / 5;
		g.text(font, pick + "~" + (pick + 4) + "층  " + TrialTower.ZONE[zone], x, y, ZONE_COL[zone], true);
		for (int f = pick; f < pick + 5; f++) {
			TrialTower.Rule r = TrialTower.rule(f);
			g.text(font, f + "층", x, y + 12 + (f - pick) * 11, data.best() >= f ? 0xFF8AE08A : 0xFFB8B0D0, false);
			g.text(font, f % 5 == 0 ? r.ko + " · 수문장" : r.ko, x + 28, y + 12 + (f - pick) * 11, f % 5 == 0 ? 0xFFFFB060 : 0xFFE0D8F0, false);
		}
		g.text(font, "층마다 2분 · 쓰러져도 잃는 것 없음", left + 142, top + 102, 0xFF9A93B8, false);
		g.text(font, "♛ 순위", left + 142, top + 116, 0xFFFFD37A, true);
		if (data.ranks().isEmpty()) g.text(font, "아직 오른 사람이 없습니다", left + 142, top + 128, 0xFF8A83A8, false);
		for (int i = 0; i < Math.min(5, data.ranks().size()); i++) {
			String[] s = data.ranks().get(i).split("\\|");
			g.text(font, (i + 1) + ". " + s[0], left + 142, top + 128 + i * 9, i == 0 ? 0xFFFFE9B0 : 0xFFD0C8E0, false);
			g.text(font, s[s.length - 1] + "층", left + 250, top + 128 + i * 9, 0xFFFFD37A, false);
		}
	}

	@Override public boolean isPauseScreen() { return false; }
}
