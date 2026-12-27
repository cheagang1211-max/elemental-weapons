package com.elementalweapons.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

/** 게임 화면들이 함께 쓰는 모양 */
public final class Ui {
	private Ui() {}

	static int mix(int a, int b, float k) {
		int r = 0;
		for (int s = 0; s < 24; s += 8) r |= (int) Mth.lerp(k, a >> s & 255, b >> s & 255) << s;
		return a & 0xFF000000 | r;
	}

	/** 네 귀퉁이가 살짝 깎인 테두리 */
	static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
		g.fill(x + 1, y, x + w - 1, y + 1, c); g.fill(x + 1, y + h - 1, x + w - 1, y + h, c);
		g.fill(x, y + 1, x + 1, y + h - 1, c); g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
	}

	/** 큰 판: 바탕 + 두 겹 테두리 + 귀퉁이 마름모 장식 */
	static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int accent) {
		g.fill(x + 3, y + 4, x + w + 3, y + h + 4, 0x50000000);
		g.fillGradient(x, y, x + w, y + h, 0xF01A2040, 0xF00D0A1C);
		frame(g, x, y, w, h, accent);
		frame(g, x + 3, y + 3, w - 6, h - 6, accent & 0x00FFFFFF | 0x38000000);
		for (int i = 0; i < 4; i++) {
			int cx = (i & 1) == 0 ? x : x + w - 1, cy = i < 2 ? y : y + h - 1;
			for (int d = -3; d <= 3; d++) { int r = 3 - Math.abs(d); g.fill(cx - r, cy + d, cx + r + 1, cy + d + 1, d == 0 || r < 2 ? 0xFFFFF2C8 : accent); }
		}
	}

	/** 제목 줄: 큰 글씨와 양옆으로 옅어지는 선 */
	static void title(GuiGraphicsExtractor g, String t, int cx, int y, int accent, int half) {
		var font = Minecraft.getInstance().font;
		float s = 1.3F; int tw = (int) (font.width(t) * s / 2) + 8;
		fit(g, t, cx, y, 0xFFFFF2C8, 1000, s, true);
		for (int i = 0; i < 12; i++) {
			int a = 0xC0 * (12 - i) / 12, seg = Math.max(1, (half - tw) / 12), c = accent & 0xFFFFFF | a << 24;
			g.fill(cx + tw + i * seg, y + 5, cx + tw + (i + 1) * seg, y + 6, c); g.fill(cx - tw - (i + 1) * seg, y + 5, cx - tw - i * seg, y + 6, c);
		}
	}

	/** 칸보다 길면 글자를 줄여 맞춤 (가장 작게는 절반, 그래도 길면 …) */
	public static void fit(GuiGraphicsExtractor g, String t, float x, float y, int col, int room, float scale, boolean center) {
		var font = Minecraft.getInstance().font;
		float s = Mth.clamp(room / (float) Math.max(1, font.width(t)), 0.55F, scale);
		if (font.width(t) * s > room + 1) t = font.plainSubstrByWidth(t, (int) (room / s) - font.width("…")) + "…";
		g.pose().pushMatrix();
		g.pose().translate(x, y + (1 - s / scale) * 4 * scale);
		g.pose().scale(s, s);
		g.text(font, t, center ? -font.width(t) / 2 : 0, 0, col, true);
		g.pose().popMatrix();
	}
}
