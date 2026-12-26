package com.elementalweapons.client.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** 게임 메뉴에서 들어가는 화면: 같은 판과 제목, 뒤로 단추 */
abstract class SubScreen extends Screen {
	protected final Screen back;
	protected int left, top, w, h, accent;

	SubScreen(String title, Screen back) { super(Component.literal(title)); this.back = back; }

	@Override
	protected void init() {
		accent = GameMenuScreen.accent(minecraft.player);
		w = Math.min(360, width - 12); h = Math.min(226, height - 8);
		left = (width - w) / 2; top = (height - h) / 2;
		addRenderableWidget(new GameButton(left + 9, top + 7, 44, 15, "‹ 뒤로", this::onClose).accent(accent));
		build();
	}
	abstract void build();

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractBackground(g, mx, my, pt);
		g.fillGradient(0, 0, width, height, 0x70080818, 0x90100820);
		Ui.panel(g, left, top, w, h, accent);
		Ui.title(g, getTitle().getString(), left + w / 2, top + 9, accent, w / 2 - 60);
	}

	@Override public void onClose() { minecraft.gui.setScreen(back); }
	@Override public boolean isPauseScreen() { return false; }
}
