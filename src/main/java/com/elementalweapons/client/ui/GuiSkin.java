package com.elementalweapons.client.ui;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/** 기본 창 그림(가방·상자·제작대·단추…)을 불러올 때 회색만 우리 게임 색으로 바꿈. 색이 있는 부분은 그대로 */
public final class GuiSkin {
	private GuiSkin() {}

	private static final int GOLD = 0xD9B25C;
	/** 창: 밝은 회색 판 → 남색, 칸 → 더 어두운 남색 */
	private static final int[][] WINDOW = {{0, 0x080914}, {0x37, 0x090B1A}, {0x55, 0x343C66}, {0x8B, 0x10132A}, {0xC6, 0x1E2447}, {0xFF, 0x56628F}};
	/** 단추·입력칸: 어두울수록 어둡게, 가장 밝은 테두리는 금빛 */
	private static final int[][] WIDGET = {{0, 0x070816}, {0x55, 0x191E3C}, {0x8B, 0x2A3260}, {0xC6, 0x5A6696}, {0xFF, 0xFFE2A0}};

	public static void texture(Identifier id, NativeImage img) {
		String p = id.getPath();
		if (id.getNamespace().equals("minecraft") && (p.startsWith("textures/gui/container/") || p.equals("textures/gui/recipe_book.png"))) paint(img, WINDOW);
	}

	public static void sprite(Identifier id, NativeImage img) {
		if (!id.getNamespace().equals("minecraft")) return;
		String p = id.getPath();
		if (p.startsWith("hud/experience_bar")) { xp(img); return; }
		if (p.contains("progress") || p.contains("highlight") && p.startsWith("container/")) return;
		if (p.startsWith("container/") || p.startsWith("recipe_book/")) paint(img, WINDOW);
		else if (p.startsWith("widget/")) paint(img, WIDGET);
	}

	/** 경험치 막대: 초록 → 보랏빛 파랑 */
	private static void xp(NativeImage img) {
		if (img.format() != NativeImage.Format.RGBA) return;
		for (int y = 0; y < img.getHeight(); y++) for (int x = 0; x < img.getWidth(); x++) {
			int c = img.getPixel(x, y), v = Math.max(ARGB.red(c), Math.max(ARGB.green(c), ARGB.blue(c)));
			if (ARGB.alpha(c) > 0) img.setPixel(x, y, c & 0xFF000000 | v * 55 / 100 << 16 | v * 62 / 100 << 8 | Math.min(255, v * 11 / 10));
		}
	}

	private static void paint(NativeImage img, int[][] map) {
		if (img.format() != NativeImage.Format.RGBA) return;
		int w = img.getWidth(), h = img.getHeight();
		int[] src = img.getPixels();
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
			int c = src[y * w + x], a = ARGB.alpha(c), r = ARGB.red(c), g = ARGB.green(c), b = ARGB.blue(c);
			if (a == 0 || Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) > 12) continue;
			int rgb = map == WINDOW && g < 16 && a == 255 && edge(src, w, h, x, y) ? GOLD : at(map, g);
			img.setPixel(x, y, a << 24 | rgb);
		}
	}

	/** 투명한 곳과 맞닿은 검은 점 = 창의 바깥 테두리 */
	private static boolean edge(int[] s, int w, int h, int x, int y) {
		for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
			int i = x + dx, j = y + dy;
			if (i < 0 || j < 0 || i >= w || j >= h || ARGB.alpha(s[j * w + i]) == 0) return true;
		}
		return false;
	}

	private static int at(int[][] m, int v) {
		for (int i = 1; i < m.length; i++) if (v <= m[i][0]) return Ui.mix(m[i - 1][1], m[i][1], Mth.clamp((v - m[i - 1][0]) / (float) (m[i][0] - m[i - 1][0]), 0, 1)) & 0xFFFFFF;
		return m[m.length - 1][1];
	}
}
