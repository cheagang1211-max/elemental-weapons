package com.elementalweapons.client.growth;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.elementalweapons.client.ui.GameButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.elementalweapons.trial.DailyQuests;

/** J키 오늘의 의뢰 창 */
public class QuestScreen extends Screen {
	private static final int W = 280, H = 176;
	private final GameButton[] claim = new GameButton[3];
	private int left, top;

	public QuestScreen() { super(Component.literal("오늘의 의뢰")); }

	private DailyQuests.Data data() { var p = minecraft.player; return p == null ? null : p.getAttached(DailyQuests.DATA); }

	@Override
	protected void init() {
		left = (width - W) / 2; top = (height - H) / 2;
		for (int i = 0; i < 3; i++) { int k = i; claim[i] = addRenderableWidget(GameButton.builder(Component.literal("받기"), b -> ClientPlayNetworking.send(new DailyQuests.Claim(k))).bounds(left + W - 54, top + 39 + i * 36, 42, 18).build()); }
		addRenderableWidget(GameButton.builder(Component.literal("닫기"), b -> onClose()).bounds(left + W - 44, top + 6, 38, 14).build());
		tick();
	}

	@Override
	public void tick() {
		var d = data();
		for (int i = 0; i < 3; i++) {
			boolean has = d != null && i < d.count();
			claim[i].visible = has; if (!has) continue;
			claim[i].active = d.done(i) && !d.claimed(i);
			claim[i].setMessage(Component.literal(d.claimed(i) ? "완료" : "받기"));
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractBackground(g, mx, my, pt);
		g.fillGradient(left, top, left + W, top + H, 0xF2182036, 0xF2100C20);
		g.outline(left, top, W, H, 0xFF7FD8FF);
		var d = data();
		for (int i = 0; d != null && i < d.count(); i++) {
			int y = top + 30 + i * 36;
			g.fillGradient(left + 8, y, left + W - 8, y + 33, 0xB02A3454, 0xB01C1A34);
			g.outline(left + 8, y, W - 16, 33, d.claimed(i) ? 0xFF4A5470 : d.done(i) ? 0xFFFFD34D : 0xFF3E4A70);
			int bw = W - 84;
			g.fill(left + 16, y + 21, left + 16 + bw, y + 26, 0xFF0C0C18);
			g.fill(left + 16, y + 21, left + 16 + (int) (bw * Math.min(1F, d.have(i) / (float) d.goal(i))), y + 26, d.done(i) ? 0xFF7CE08A : 0xFF6FC8FF);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		g.text(font, "✉ 오늘의 의뢰", left + 12, top + 10, 0xFF9FE7FF, true);
		var d = data();
		if (d == null || d.count() == 0) { g.text(font, "5레벨이 되면 날마다 의뢰 셋이 도착합니다.", left + 14, top + 40, 0xFFE0D8F0, false); return; }
		g.text(font, "이어서 " + d.streak() + "일째", left + 92, top + 10, 0xFFFFE08A, false);
		for (int i = 0; i < d.count(); i++) {
			int y = top + 30 + i * 36;
			g.text(font, d.text(i), left + 16, y + 6, d.claimed(i) ? 0xFF7A7A90 : 0xFFF0ECFF, false);
			String s = d.have(i) + "/" + d.goal(i);
			g.text(font, s, left + W - 64 - font.width(s), y + 11, 0xFFB8D8F0, false);
		}
		int y = top + 142;
		g.text(font, "하나마다: 강화석 2 · 원소 가루 10 · 경험치", left + 12, y, 0xFFB8B0D0, false);
		g.text(font, "셋 모두: 가호석 1 · 시간의 파편 4  (7일마다 원소 정수 2 · 열쇠 2)", left + 12, y + 12, 0xFFFFD34D, false);
	}

	@Override public boolean isPauseScreen() { return false; }
}
