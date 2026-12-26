package com.elementalweapons.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** 우리 게임 모양의 단추: 그림(아이템) + 제목 + 설명. 마우스를 올리면 속성 빛이 번짐 */
public class GameButton extends AbstractButton {
	private final Runnable press;
	private ItemStack icon = ItemStack.EMPTY;
	private String sub = "", badge = "";
	int accent = 0xFFFFD34D;
	boolean on;
	private float glow;

	public GameButton(int x, int y, int w, int h, String title, Runnable press) { super(x, y, w, h, Component.literal(title)); this.press = press; }

	/** 기본 단추와 같은 방식으로 만들기 */
	public static Builder builder(Component title, java.util.function.Consumer<GameButton> press) { return new Builder(title, press); }
	public static final class Builder {
		private final Component title; private final java.util.function.Consumer<GameButton> press;
		private int x, y, w = 100, h = 20;
		private Builder(Component title, java.util.function.Consumer<GameButton> press) { this.title = title; this.press = press; }
		public Builder bounds(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; return this; }
		public GameButton build() {
			GameButton[] b = new GameButton[1];
			b[0] = new GameButton(x, y, w, h, title.getString(), () -> press.accept(b[0]));
			return b[0].accent(GameMenuScreen.accent(Minecraft.getInstance().player));
		}
	}

	public GameButton icon(ItemStack s) { icon = s; return this; }
	public GameButton sub(String s) { sub = s; return this; }
	public GameButton badge(String s) { badge = s; return this; }
	public GameButton accent(int c) { accent = 0xFF000000 | c; return this; }
	/** 골라진 단추 (탭) */
	public GameButton on(boolean b) { on = b; return this; }

	@Override public void onPress(InputWithModifiers in) { press.run(); }

	@Override
	protected void extractContents(GuiGraphicsExtractor g, int mx, int my, float pt) {
		var font = Minecraft.getInstance().font;
		boolean hot = active && isHoveredOrFocused();
		glow = Mth.lerp(0.25F, glow, hot || on ? 1 : 0);
		int x = getX(), y = getY(), w = getWidth(), h = getHeight();
		g.fillGradient(x, y, x + w, y + h, Ui.mix(0xE0232A48, accent, 0.22F * glow), Ui.mix(0xE0141226, accent, 0.10F * glow));
		if (!active) g.fill(x, y, x + w, y + h, 0x60000000);
		Ui.frame(g, x, y, w, h, active ? Ui.mix(0xFF4A5478, accent, glow) : 0xFF33384E);
		g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x18FFFFFF);
		int tx = x + 8, col = active ? 0xFFF4F0FF : 0xFF7C7A90;
		if (!icon.isEmpty()) { g.fakeItem(icon, x + 7, y + (h - 16) / 2); tx = x + 28; }
		int room = x + w - 5 - tx - (badge.isEmpty() ? 0 : font.width(badge) + 8);
		if (icon.isEmpty() && sub.isEmpty()) Ui.fit(g, getMessage().getString(), x + w / 2F, y + (h - 8) / 2F, col, w - 6, 1F, true);
		else if (sub.isEmpty() || h < 22) Ui.fit(g, getMessage().getString(), tx, y + (h - 8) / 2F, col, room, 1F, false);
		else {
			Ui.fit(g, getMessage().getString(), tx, y + h / 2F - 9, col, room, 1F, false);
			Ui.fit(g, sub, tx, y + h / 2F + 2, active ? 0xFFA9A4C8 : 0xFF66647A, room, 0.75F, false);
		}
		if (!badge.isEmpty()) {
			int bw = font.width(badge) + 6, bx = x + w - bw - 4, by = y + h / 2 - 6;
			g.fill(bx, by, bx + bw, by + 12, accent);
			g.text(font, badge, bx + 3, by + 2, 0xFF14101E, false);
		}
	}

	@Override protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
}
