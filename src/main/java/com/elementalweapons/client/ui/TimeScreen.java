package com.elementalweapons.client.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.chronos.HeartDefense;
import com.elementalweapons.chronos.SkyRace;
import com.elementalweapons.chronos.TimeLife;
import com.elementalweapons.world.ModBlocks;

/** 크로노스 장치 창들: 별자리 · 화분 · 각인 · 열두 시각의 책 · 경주 · 심장 · 카드 고르기 */
public final class TimeScreen extends Screen {
	private static final int[] ACCENT = {0xFFA8C8FF, 0xFF9CF08A, 0xFFFFB060, 0xFFE8C8FF, 0xFF8FE8FF, 0xFFFF8A7A, 0xFF74F2CE, 0xFFFFD37A};
	private final TimeLife.Open data; private final int kind, accent;
	private int left, top, w, h, tick, pick;

	private TimeScreen(TimeLife.Open d) { super(Component.literal(d.station() == TimeLife.CARDS ? "카드 한 장을 고르세요" : TimeLife.NAME[d.station()])); data = d; kind = d.station(); accent = ACCENT[kind]; if (kind == TimeLife.STAR) sky(d.nums().get(1)); }

	public static void receive(TimeLife.Open d) {
		Minecraft mc = Minecraft.getInstance();
		if (d.station() == TimeLife.CARDS && d.nums().isEmpty()) { if (mc.gui.screen() instanceof TimeScreen s && s.kind == TimeLife.CARDS) mc.gui.setScreen(null); return; }
		mc.gui.setScreen(new TimeScreen(d));
	}
	private void send(int a, int b) { ClientPlayNetworking.send(new TimeLife.Act(kind, a, b)); }
	private static void ding(float pitch) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, pitch, 1F)); }
	private long val(String k) { return minecraft.player == null ? 0 : TimeLife.get(minecraft.player, k); }
	private int shards() { return count(ModBlocks.item("time_shard")); }
	private int count(net.minecraft.world.item.Item it) { int n = 0; var v = minecraft.player.getInventory(); for (int i = 0; i < v.getContainerSize(); i++) if (v.getItem(i).is(it)) n += v.getItem(i).getCount(); return n; }

	@Override
	protected void init() {
		w = Math.min(kind == TimeLife.CARDS ? 330 : 350, width - 12); h = Math.min(kind == TimeLife.CARDS ? 184 : 220, height - 8); left = (width - w) / 2; top = (height - h) / 2;
		if (kind != TimeLife.CARDS) addRenderableWidget(new GameButton(left + w - 46, top + 7, 37, 15, "닫기", this::onClose).accent(accent));
		switch (kind) {
			case TimeLife.GARDEN -> { int cw = (w - 30) / 4; for (int i = 0; i < 4; i++) { int k = i; addRenderableWidget(new GameButton(left + 12 + i * (cw + 2), top + 120, cw, 18, "", () -> { long l = TimeLife.left(minecraft.player, k); if (l < 0 || l == 0 || val("crop" + k) > 1) send(k, pick); }).accent(accent)); }
				for (int i = 0; i < 3; i++) { int k = i; addRenderableWidget(new GameButton(left + 12, top + 146 + i * 21, w - 24, 19, "", () -> { pick = k; }).accent(accent)); } }
			case TimeLife.WORKSHOP -> { for (int i = 0; i < 6; i++) { int k = i; addRenderableWidget(new GameButton(left + w - 88, top + 34 + i * 29, 76, 20, "", () -> send(k, 0)).accent(accent)); } }
			case TimeLife.RACE -> { for (int i = 0; i < 3; i++) { int k = i; addRenderableWidget(new GameButton(left + 12, top + 30 + i * 22, 118, 20, SkyRace.NAME[i], () -> pick = k).accent(accent)); }
				addRenderableWidget(new GameButton(left + 12, top + h - 34, 118, 22, "출발", () -> { send(pick, 0); onClose(); }).accent(0xFFD34D)); }
			case TimeLife.HEART -> addRenderableWidget(new GameButton(left + 12, top + h - 34, 130, 22, "지키러 가기", () -> { send(0, 0); onClose(); }).accent(accent));
			case TimeLife.CLOCK -> { if (!TimeLife.chrono(minecraft.player)) addRenderableWidget(new GameButton(left + w - 176, top + h - 34, 164, 22, "되살리기 · 시간의 파편 " + TimeLife.WAKE, () -> { send(0, 0); onClose(); }).accent(accent)); }
			case TimeLife.CARDS -> { int cw = (w - 40) / 3; for (int i = 0; i < 3; i++) { int k = i; addRenderableWidget(new GameButton(left + 12 + i * (cw + 8), top + h - 44, cw, 20, "고르기", () -> { send(k, 0); onClose(); }).accent(HeartDefense.TINT[data.nums().get(i)])); } }
			default -> { }
		}
		refresh();
	}

	@Override
	public void tick() { tick++; if (kind == TimeLife.STAR) skyTick(); refresh(); }
	private static String clock(long s) { return s >= 3600 ? s / 3600 + "시간 " + s / 60 % 60 + "분" : s >= 60 ? s / 60 + "분 " + s % 60 + "초" : s + "초"; }
	private void refresh() {
		if (minecraft.player == null) return;
		List<GameButton> b = new ArrayList<>(); for (var c : children()) if (c instanceof GameButton g) b.add(g);
		if (kind == TimeLife.GARDEN) {
			for (int i = 0; i < 4; i++) { long l = TimeLife.left(minecraft.player, i); GameButton g = b.get(1 + i); g.setMessage(Component.literal(l < 0 ? "심기" : l == 0 ? "거두기" : val("crop" + i) > 1 ? "파편 1 → 15분" : "자라는 중")); g.active = l < 0 ? count(ModBlocks.item("element_dust")) >= TimeLife.SEED[pick] || minecraft.player.isCreative() : l == 0 || val("crop" + i) > 1 && shards() > 0; }
			for (int i = 0; i < 3; i++) { b.get(5 + i).setMessage(Component.literal(TimeLife.CROP[i] + "  ·  " + clock(TimeLife.GROW[i] * 60L).replace(" 0분", "").replace(" 0초", "") + "  ·  원소 가루 " + TimeLife.SEED[i] + "  →  " + TimeLife.FRUIT[i])); b.get(5 + i).on(pick == i); }
		}
		if (kind == TimeLife.WORKSHOP) for (int i = 0; i < 6; i++) { int lv = (int) val("eng" + i); GameButton g = b.get(1 + i); g.setMessage(Component.literal(lv >= TimeLife.MAX ? "다 새김" : "새기기 · " + TimeLife.cost(lv) + "개")); g.active = lv < TimeLife.MAX && (shards() >= TimeLife.cost(lv) || minecraft.player.isCreative()); }
		if (kind == TimeLife.RACE) for (int i = 0; i < 3; i++) b.get(1 + i).on(pick == i);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractBackground(g, mx, my, pt);
		g.fillGradient(0, 0, width, height, 0x50080818, 0x70100820);
		Ui.panel(g, left, top, w, h, accent);
		Ui.title(g, getTitle().getString(), left + w / 2, top + 9, accent, w / 2 - 54);
	}
	private void text(GuiGraphicsExtractor g, String s, float x, float y, int c, int room, float k) { Ui.fit(g, s, x, y, c, room, Math.max(1, k), false); }
	private void mid(GuiGraphicsExtractor g, String s, float x, float y, int c, int room, float k) { Ui.fit(g, s, x, y, c, room, Math.max(1, k), true); }
	/** 굵은 선 (점을 이어 그림) */
	private static void line(GuiGraphicsExtractor g, double x0, double y0, double x1, double y1, int c, int t) { int n = (int) Math.max(1, Math.hypot(x1 - x0, y1 - y0)); for (int i = 0; i <= n; i++) { int x = (int) Math.round(x0 + (x1 - x0) * i / n), y = (int) Math.round(y0 + (y1 - y0) * i / n); g.fill(x, y, x + t, y + t, c); } }
	private static void disc(GuiGraphicsExtractor g, int cx, int cy, int r, int c) { for (int y = -r; y <= r; y++) { int k = (int) Math.sqrt(r * r - y * y); g.fill(cx - k, cy + y, cx + k + 1, cy + y + 1, c); } }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		if (minecraft.player == null) return;
		switch (kind) { case TimeLife.STAR -> star(g, mx, my); case TimeLife.GARDEN -> garden(g); case TimeLife.WORKSHOP -> workshop(g); case TimeLife.LIBRARY -> library(g, mx, my); case TimeLife.RACE -> race(g); case TimeLife.CLOCK -> stopped(g); case TimeLife.HEART -> heart(g); default -> cards(g); }
	}

	// ---------------- 별자리: 반짝인 차례대로 누르기 ----------------
	private static final float[][][] SHAPE = {   // 태엽 사자, 은빛 고래, 바람 매, 달 토끼
			{{.16F, .34F}, {.26F, .18F}, {.40F, .26F}, {.42F, .46F}, {.62F, .44F}, {.82F, .38F}, {.86F, .70F}, {.46F, .76F}, {.24F, .54F}},
			{{.12F, .50F}, {.26F, .32F}, {.46F, .26F}, {.66F, .36F}, {.80F, .52F}, {.90F, .34F}, {.92F, .66F}, {.58F, .70F}, {.30F, .68F}},
			{{.10F, .24F}, {.28F, .30F}, {.44F, .44F}, {.50F, .22F}, {.56F, .44F}, {.72F, .30F}, {.90F, .24F}, {.60F, .68F}, {.40F, .68F}},
			{{.30F, .14F}, {.38F, .40F}, {.48F, .16F}, {.52F, .42F}, {.68F, .56F}, {.80F, .72F}, {.58F, .84F}, {.34F, .80F}, {.28F, .56F}}};
	private int[] order; private int round, at, show = -30, wrong; private boolean won; private final float[] glow = new float[9];
	private void sky(int seed) { Random r = new Random(seed); order = new int[2 + TimeLife.ROUNDS]; for (int i = 0; i < order.length; i++) do order[i] = r.nextInt(9); while (i > 0 && order[i] == order[i - 1]); round = 0; }
	private int len() { return 3 + round; }
	private boolean watching() { return show < len() * 11; }
	private int sx(int i) { return left + 20 + (int) (SHAPE[data.nums().get(0)][i][0] * (w - 40)); }
	private int sy(int i) { return top + 34 + (int) (SHAPE[data.nums().get(0)][i][1] * (h - 74)); }
	private void skyTick() {
		for (int i = 0; i < 9; i++) glow[i] *= .84F;
		if (wrong > 0 && --wrong == 0) { show = -10; at = 0; }
		if (won || wrong > 0) return;
		if (watching()) { show++; if (show >= 0 && show % 11 == 0 && show / 11 < len()) { int k = order[show / 11]; glow[k] = 1; ding(.6F + k * .13F); } }
	}
	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
		if (kind == TimeLife.STAR && !won && wrong == 0 && !watching()) for (int i = 0; i < 9; i++) if (Math.hypot(e.x() - sx(i), e.y() - sy(i)) < 11) {
			glow[i] = 1;
			if (order[at] == i) { ding(.6F + i * .13F); if (++at >= len()) { at = 0; show = -22; if (++round >= TimeLife.ROUNDS) { won = true; send(TimeLife.ROUNDS, 0); } } }
			else { wrong = 26; ding(.3F); }
			return true;
		}
		return super.mouseClicked(e, dbl);
	}
	private void star(GuiGraphicsExtractor g, int mx, int my) {
		int s = data.nums().get(0); Random r = new Random(7);
		for (int i = 0; i < 70; i++) { int x = left + 8 + r.nextInt(w - 16), y = top + 28 + r.nextInt(h - 60), a = 40 + (int) (50 * (1 + Math.sin(tick * .08 + i))); g.fill(x, y, x + 1, y + 1, a << 24 | 0xCFE0FF); }
		for (int i = 0; i < 9; i++) line(g, sx(i), sy(i), sx((i + 1) % 9), sy((i + 1) % 9), won ? 0xFFFFE9A8 : 0x50A8C8FF, 1);
		for (int i = 0; i < 9; i++) { int x = sx(i), y = sy(i); boolean hot = !watching() && wrong == 0 && Math.hypot(mx - x, my - y) < 11; int c = wrong > 0 ? 0xFF6A6A : 0xFFE9A8; float k = won ? .8F : glow[i];
			disc(g, x, y, 8, (int) (0x20 + 0x70 * k) << 24 | c); if (hot) disc(g, x, y, 9, 0x30FFFFFF); disc(g, x, y, 3, k > .1F ? 0xFF000000 | c : 0xFFA8C8FF); g.fill(x - 7, y, x + 8, y + 1, (int) (0x50 + 0x90 * k) << 24 | c); g.fill(x, y - 7, x + 1, y + 8, (int) (0x50 + 0x90 * k) << 24 | c); }
		String m = won ? "별자리 완성! 한 시간 동안 " + TimeLife.BLESS[s] : wrong > 0 ? "차례가 달라요. 이번 판을 다시 볼게요" : watching() ? "별이 반짝이는 차례를 기억하세요" : "반짝인 차례대로 누르세요  " + at + "/" + len();
		mid(g, "오늘의 별자리: " + TimeLife.SIGN[s] + "  ·  " + Math.min(round + 1, TimeLife.ROUNDS) + "/" + TimeLife.ROUNDS + "판", left + w / 2F, top + h - 32, 0xFFA8C8FF, w - 20, 1);
		mid(g, m, left + w / 2F, top + h - 18, wrong > 0 ? 0xFFFF8A8A : 0xFFF4F0FF, w - 20, 1);
	}

	// ---------------- 화분 ----------------
	private static final int[] PETAL = {0xFFE0A0, 0xE08A4A, 0xFF6A9A};
	private void garden(GuiGraphicsExtractor g) {
		int cw = (w - 30) / 4;
		for (int i = 0; i < 4; i++) {
			int x = left + 12 + i * (cw + 2), cx = x + cw / 2, y0 = top + 28, base = top + 96; long l = TimeLife.left(minecraft.player, i); int k = (int) val("crop" + i) - 1;
			g.fillGradient(x, y0, x + cw, top + 118, 0x60304830, 0x60182818); Ui.frame(g, x, y0, cw, 90, l == 0 ? 0xFFFFE08A : 0xFF4A6A4A);
			g.fill(cx - 13, base, cx + 14, base + 3, 0xFFE09A5A); for (int q = 0; q < 10; q++) g.fill(cx - 11 + q / 3, base + 3 + q, cx + 12 - q / 3, base + 4 + q, 0xFFB86A3A); g.fill(cx - 11, base - 1, cx + 12, base, 0xFF4A3020);
			if (k >= 0) {
				float grow = 1 - Mth.clamp(l / (TimeLife.GROW[k] * 60F), 0, 1); int hh = 6 + (int) (30 * grow); double sway = Math.sin(tick * .07 + i) * 2;
				if (k == 1) { int cap = 4 + (int) (12 * grow); g.fill(cx - 2, base - hh / 2 - 4, cx + 3, base, 0xFFF0E0C8); for (int q = 0; q <= cap * 2 / 3; q++) { int ww = (int) (cap * Math.sqrt(1 - Math.pow(q / (cap * .67 + .1), 2))); g.fill(cx - ww, base - hh / 2 - 4 - q, cx + ww + 1, base - hh / 2 - 3 - q, q % 4 == 1 ? 0xFFFFD08A : 0xFFE08A4A); } }
				else { line(g, cx, base, cx + sway, base - hh, 0xFF5AB04A, 2); if (grow > .3F) { line(g, cx, base - hh * .4, cx + 7, base - hh * .55, 0xFF6AC05A, 2); line(g, cx, base - hh * .55, cx - 7, base - hh * .7, 0xFF6AC05A, 2); }
					int r = 2 + (int) (5 * grow), fx = cx + (int) sway, fy = base - hh; for (int q = 0; q < 6; q++) disc(g, fx + (int) (Math.cos(q * 1.05 + (k == 0 ? tick * .03 : 0)) * r), fy + (int) (Math.sin(q * 1.05 + (k == 0 ? tick * .03 : 0)) * r), Math.max(1, r / 2 + 1), 0xFF000000 | PETAL[k]); disc(g, fx, fy, Math.max(1, r / 2), k == 0 ? 0xFFFFFFFF : 0xFFFFE08A); }
				g.fill(x + 6, top + 111, x + cw - 6, top + 114, 0xFF1A2418); g.fill(x + 6, top + 111, x + 6 + (int) ((cw - 12) * grow), top + 114, l == 0 ? 0xFFFFE08A : 0xFF9CF08A);
				if (l == 0) for (int q = 0; q < 5; q++) { int a = tick * 3 + q * 40; g.fill(cx - 16 + a * 7 % 33, y0 + 60 - a % 50, cx - 15 + a * 7 % 33, y0 + 61 - a % 50, 0xFFFFF0B0); }
			}
			mid(g, k < 0 ? "빈 화분" : TimeLife.CROP[k], cx, y0 + 5, 0xFFE8F8E0, cw - 6, .85F); mid(g, k < 0 ? "" : l == 0 ? "다 자랐어요!" : clock(l), cx, y0 + 15, l == 0 ? 0xFFFFE08A : 0xFFB0D0A8, cw - 6, .75F);
		}
		text(g, "가루 " + count(ModBlocks.item("element_dust")) + " · 파편 " + shards(), left + 14, top + 11, 0xFFB0D0A8, 100, 1);
	}

	// ---------------- 각인 ----------------
	private static final int[] TRACK = {0xFFFF7A5A, 0xFF8AF08A, 0xFFB8C8E0, 0xFF8FE8FF, 0xFFFFD34D, 0xFFE0A0FF};
	private void workshop(GuiGraphicsExtractor g) {
		g.fakeItem(new ItemStack(ModBlocks.item("time_shard")), left + 12, top + 9); text(g, "× " + shards(), left + 30, top + 13, 0xFFFFE9B0, 60, 1);
		for (int i = 0; i < 6; i++) {
			int y = top + 31 + i * 29, lv = (int) val("eng" + i), x = left + 26; g.fill(left + 10, y, left + w - 10, y + 27, i % 2 == 0 ? 0x40483828 : 0x28382818);
			for (int q = 0; q < 8; q++) { double a = q * Math.PI / 4 + tick * .02 * (i % 2 == 0 ? 1 : -1) * (lv > 0 ? 1 : 0); int px = x + (int) Math.round(Math.cos(a) * 9), py = y + 13 + (int) Math.round(Math.sin(a) * 9); g.fill(px - 1, py - 1, px + 2, py + 2, lv > 0 ? TRACK[i] : 0xFF5A5048); }
			disc(g, x, y + 13, 7, lv > 0 ? TRACK[i] : 0xFF5A5048); disc(g, x, y + 13, 4, 0xFF1C1820); mid(g, "" + lv, x + .5F, y + 9.5F, 0xFFFFFFFF, 14, .85F);
			double v = lv * TimeLife.STEP[i], n = TimeLife.STEP[i]; String num = v == Math.floor(v) ? "" + (int) v : String.format("%.1f", v);
			text(g, TimeLife.TRACK[i], left + 42, y + 3, TRACK[i], 80, 1); text(g, String.format(TimeLife.EFFECT[i], num) + (lv < TimeLife.MAX ? "   (한 칸에 +" + (n == Math.floor(n) ? "" + (int) n : "" + n) + ")" : ""), left + 42, y + 15, 0xFFE0D8E8, w - 138, .85F);
			for (int q = 0; q < TimeLife.MAX; q++) g.fill(left + 126 + q * 11, y + 5, left + 134 + q * 11, y + 9, q < lv ? TRACK[i] : 0xFF302838);
		}
	}

	// ---------------- 열두 시각의 책 ----------------
	private void library(GuiGraphicsExtractor g, int mx, int my) {
		long have = val("hours"); int cx = left + 92, cy = top + 118, R = 70, sel = pick;
		disc(g, cx, cy, R + 8, 0xFF6A4A2A); disc(g, cx, cy, R + 5, 0xFFE0B060); disc(g, cx, cy, R + 2, 0xFF1A1630);
		for (int i = 0; i < 60; i++) { double a = i * Math.PI / 30; int x = cx + (int) Math.round(Math.sin(a) * (R - 2)), y = cy - (int) Math.round(Math.cos(a) * (R - 2)); g.fill(x, y, x + 1, y + 1, 0x80FFE9B0); }
		for (int i = 0; i < 12; i++) { double a = (i + 1) * Math.PI / 6; int x = cx + (int) Math.round(Math.sin(a) * (R - 15)), y = cy - (int) Math.round(Math.cos(a) * (R - 15)); boolean on = (have >> i & 1) != 0; if (Math.hypot(mx - x, my - y) < 11) sel = pick = i;
			disc(g, x, y, 10, sel == i ? 0xFFFFFFFF : on ? 0xFFB07AE0 : 0xFF3A3450); disc(g, x, y, 9, on ? 0xFF6A3AA0 : 0xFF221E34); mid(g, "" + (i + 1), x + .5F, y - 3.5F, on ? 0xFFFFE9A8 : 0xFF7A748C, 18, 1); }
		double a = (sel + 1) * Math.PI / 6; line(g, cx, cy, cx + Math.sin(a) * 34, cy - Math.cos(a) * 34, 0xFFFFD37A, 2); double b = tick * .02; line(g, cx, cy, cx + Math.sin(b) * 40, cy - Math.cos(b) * 40, 0xFFE8C8FF, 1); disc(g, cx, cy, 3, 0xFFFFD37A);
		int x = left + 184, rw = w - 196; boolean on = (have >> sel & 1) != 0;
		g.fillGradient(x - 6, top + 32, left + w - 10, top + h - 34, 0x60402858, 0x60201430);
		text(g, (sel + 1) + "시의 조각", x, top + 38, on ? 0xFFFFE9A8 : 0xFFB0A8C8, rw, 1.1F); text(g, on ? "찾았어요" : "숨은 곳: ", x, top + 52, on ? 0xFF8AF08A : 0xFF9A93B8, rw, .85F);
		int y = top + 64; for (var l : font.split(Component.literal(on ? TimeLife.STORY[sel] : TimeLife.HINT[sel] + "\n\n가까이 가면 금빛으로 빛나는 조각이 보여요. 높은 곳은 용을 타면 쉬워요."), rw)) { g.text(font, l, x, y, on ? 0xFFF4ECFF : 0xFFD0C8E0, false); y += 11; }
		mid(g, "모은 조각 " + Long.bitCount(have) + "/12  ·  다 모으면 시간의 파편 30 · 가호석 3 · 원소 정수 5", left + w / 2F + 50, top + h - 22, 0xFFE8C8FF, w - 130, .85F);
	}

	// ---------------- 경주 ----------------
	private static final int[] MEDAL = {0xFFFFD34D, 0xFFD8E4F0, 0xFFE09A5A, 0xFF4A4660};
	private void race(GuiGraphicsExtractor g) {
		int x = left + 146, rw = w - 160, m = SkyRace.medal(pick, val("race" + pick)); long best = val("race" + pick);
		for (int i = 0; i < 3; i++) disc(g, left + 137, top + 40 + i * 22, 4, MEDAL[SkyRace.medal(i, val("race" + i))]);
		g.fillGradient(x - 2, top + 30, left + w - 12, top + h - 12, 0x60284858, 0x60141C30);
		text(g, SkyRace.NAME[pick], x + 6, top + 36, 0xFF8FE8FF, rw - 12, 1.15F); text(g, SkyRace.DESC[pick], x + 6, top + 51, 0xFFD8E8F0, rw - 12, .85F);
		for (int i = 0; i < 3; i++) { int cx = x + 6 + i * (rw / 3); disc(g, cx + 7, top + 74, 7, MEDAL[i]); disc(g, cx + 7, top + 74, 5, 0xFF2A2438); disc(g, cx + 7, top + 74, 3, MEDAL[i]); text(g, SkyRace.MEDAL[pick][i] + "초", cx + 18, top + 70, m <= i ? MEDAL[i] : 0xFF9A93B8, rw / 3 - 18, 1); }
		text(g, best == 0 ? "내 기록: 아직 없음" : "내 기록: " + SkyRace.time(best), x + 6, top + 90, 0xFFFFE9B0, rw - 12, 1); text(g, "♛ 서버 순위", x + 6, top + 106, 0xFFFFD37A, rw - 12, 1);
		int n = 0; for (String s : data.lines()) { String[] q = s.split("\\|"); if (!q[0].equals("" + pick)) continue; text(g, ++n + ". " + q[1], x + 6, top + 106 + n * 12, n == 1 ? 0xFFFFE9B0 : 0xFFD0D8E8, rw - 70, .9F); text(g, q[2], x + rw - 54, top + 106 + n * 12, 0xFF8FE8FF, 50, .9F); }
		if (n == 0) text(g, "첫 기록의 주인공이 되어 보세요", x + 6, top + 118, 0xFF8A93A8, rw - 12, .85F);
		int y = top + 104; for (String s : new String[]{"새 메달마다 시간의 파편", "금메달이면 가호석도", "날마다 첫 완주는 파편 3개"}) { text(g, "· " + s, left + 14, y, 0xFFB8C8D8, 118, .85F); y += 12; }
	}

	// ---------------- 심장 ----------------
	private void heart(GuiGraphicsExtractor g) {
		int cx = left + 77, cy = top + 82; float beat = (float) Math.pow(Math.max(0, Math.sin(tick * .16)), 6); int r = 22 + (int) (4 * beat);
		for (int q = 0; q < 12; q++) { double a = q * Math.PI / 6 + tick * .012; int px = cx + (int) (Math.cos(a) * 45), py = cy + (int) (Math.sin(a) * 45); disc(g, px, py, 5, 0xFFB87838); } disc(g, cx, cy, 43, 0xFFB87838); disc(g, cx, cy, 38, 0xFF1A1220); disc(g, cx, cy, r + 8, 0x40FF6A5A);
		for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x += 1) { double u = x / (r * .78), v = -y / (r * .78); if (Math.pow(u * u + v * v - 1, 3) - u * u * v * v * v <= 0) g.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, u + v > .9 ? 0xFFFF9A8A : 0xFFE8483C); }
		mid(g, "최고 기록: " + (val("heart") == 0 ? "아직 없음" : val("heart") + "번째 물결"), cx, top + 136, 0xFFFFE9B0, 130, 1); mid(g, "가까이 있는 사람과 함께 들어가요", cx, top + 150, 0xFFC8A8A8, 130, .8F);
		int x = left + 156, rw = w - 170; g.fillGradient(x - 4, top + 30, left + w - 12, top + h - 12, 0x60582830, 0x60301018); int y = top + 37;
		for (String s : new String[]{"네 문에서 오는 적이 심장을 노려요.", "빛나는 적은 사람을 보지 않고 심장으로 달려가요.", "물결을 막을 때마다 카드 한 장! 포탑을 세우거나 힘을 키울 수 있어요.", "열 물결을 모두 막으면 큰 보상. 쓰러져도 잃는 것은 없어요."}) for (var l : font.split(Component.literal(s), rw - 8)) { g.text(font, l, x + 2, y, 0xFFF0DCDC, false); y += 11; }
		y = Math.max(y + 5, top + 138); text(g, "♛ 가장 오래 지킨 사람", x + 2, y, 0xFFFFD37A, rw, 1); int n = 0; for (String s : data.lines()) { if (y + 12 + n * 11 > top + h - 22) break; String[] q = s.split("\\|"); text(g, (n + 1) + ". " + q[0], x + 2, y + 12 + n * 11, 0xFFE8D0D0, rw - 60, .9F); text(g, q[1] + "물결", x + rw - 46, y + 12 + n++ * 11, 0xFFFF9A8A, 40, .9F); }
		if (n == 0) text(g, "아직 아무도 지키지 못했어요", x + 2, y + 13, 0xFFA88A8A, rw, .85F);
	}

	// ---------------- 멈춘 시계 ----------------
	private static final String[] ART = {"좌클릭|시계바늘을 쏘고, 열두 번 맞히면 다음 기술이 강해져요", "우클릭|황금 시계가 다섯 번 울리며 적을 때려요", "Z|4초 전의 자리와 체력으로 되감아요", "X|내 시간이 빨라지고 다른 기술이 빨리 돌아와요", "C|둥근 막 안의 적과 화살을 멈춰요", "Shift+우|크로노스의 종언: 거대한 시계를 불러 시간을 부숴요"};
	private void stopped(GuiGraphicsExtractor g) {
		boolean on = TimeLife.chrono(minecraft.player); int cx = left + 80, cy = top + 104, R = 56; double k = on ? tick * .05 : 0;
		for (int q = 0; q < 12; q++) { double a = q * Math.PI / 6 + tick * (on ? .02 : 0); disc(g, cx + (int) Math.round(Math.cos(a) * (R + 6)), cy + (int) Math.round(Math.sin(a) * (R + 6)), 4, on ? 0xFFE0B060 : 0xFF6A6458); }
		disc(g, cx, cy, R + 5, on ? 0xFFE0B060 : 0xFF6A6458); disc(g, cx, cy, R + 1, 0xFF0E2426); disc(g, cx, cy, R - 2, on ? 0xFF164444 : 0xFF1C2A2C);
		for (int i = 0; i < 60; i++) { double a = i * Math.PI / 30; for (int q = 0; q < (i % 5 == 0 ? 7 : 2); q++) { int x = cx + (int) Math.round(Math.sin(a) * (R - 5 - q)), y = cy - (int) Math.round(Math.cos(a) * (R - 5 - q)); g.fill(x, y, x + 1, y + 1, on ? 0xFFBFFBE8 : 0xFF8A9A98); } }
		int hc = on ? 0xFFFFF4DC : 0xFFA8A498; line(g, cx, cy, cx + Math.sin(k * .1 - 1) * 28, cy - Math.cos(k * .1 - 1) * 28, hc, 3); line(g, cx, cy, cx + Math.sin(k + .7) * 42, cy - Math.cos(k + .7) * 42, hc, 2); disc(g, cx, cy, 4, on ? 0xFF74F2CE : 0xFF8A8478);
		if (!on) { line(g, cx + 12, cy - 50, cx + 20, cy - 22, 0xFF081416, 1); line(g, cx + 20, cy - 22, cx + 8, cy - 4, 0xFF081416, 1); line(g, cx + 20, cy - 22, cx + 44, cy - 14, 0xFF081416, 1); }
		mid(g, on ? "다시 움직이고 있어요" : "오래전에 멈춘 시계", cx, top + h0(), on ? 0xFF74F2CE : 0xFFA8B8B4, 140, 1);
		int x = left + 162, rw = w - 174, y = top + 62; g.fillGradient(x - 6, top + 30, left + w - 10, top + h1(), 0x60204848, 0x60101C28);
		text(g, "레전더리 직업 · 시간술사", x, top + 36, 0xFF74F2CE, rw, 1.15F); text(g, "불·물 같은 속성에 매이지 않아요", x, top + 50, 0xFFD8F0E8, rw, 1);
		for (String s : ART) { String[] q = s.split("\\|"); text(g, q[0], x, y, 0xFFFFD98A, 34, 1); for (var l : font.split(Component.literal(q[1]), rw - 38)) { g.text(font, l, x + 38, y, 0xFFC8D8D8, false); y += 10; } y += 4; }
		if (on) mid(g, "10레벨 전직 때 고를 수 있어요 · 이미 직업이 있으면 운명의 현자에게 초기화", left + w / 2F, top + h - 20, 0xFFFFE9B0, w - 20, 1);
		else mid(g, "가진 파편 " + shards(), left + 80, top + h - 26, shards() >= TimeLife.WAKE ? 0xFF8AF08A : 0xFFFF9A8A, 140, 1);
	}
	private int h0() { return 172; }
	private int h1() { return h - 38; }

	// ---------------- 카드 ----------------
	private void cards(GuiGraphicsExtractor g) {
		int cw = (w - 40) / 3;
		for (int i = 0; i < 3; i++) { int k = data.nums().get(i), x = left + 12 + i * (cw + 8), y = top + 30, c = 0xFF000000 | HeartDefense.TINT[k], ch = h - 78;
			g.fillGradient(x, y, x + cw, y + ch, Ui.mix(0xF0201828, c, .28F), 0xF0140E1C); Ui.frame(g, x, y, cw, ch, c); Ui.frame(g, x + 2, y + 2, cw - 4, ch - 4, c & 0xFFFFFF | 0x50000000);
			int cx = x + cw / 2, cy = y + 28; for (int q = 0; q < 8; q++) { double a = q * Math.PI / 4 + tick * .02; disc(g, cx + (int) (Math.cos(a) * 16), cy + (int) (Math.sin(a) * 16), 3, c); } disc(g, cx, cy, 14, c); disc(g, cx, cy, 11, 0xFF1C1424); mid(g, new String[]{"⌖", "♥", "⚔", "»", "⛨", "❄", "✚", "✸", "◆"}[k], cx + .5F, cy - 6, c, 22, 1.6F);
			mid(g, HeartDefense.CARD[k], cx, y + 52, 0xFFFFF4E0, cw - 8, 1); int ty = y + 66; for (var l : font.split(Component.literal(HeartDefense.TEXT[k]), cw - 10)) { g.text(font, l, cx - font.width(l) / 2, ty, 0xFFD8CCE0, false); ty += 10; } }
		mid(g, data.nums().get(3) + "번째 물결을 막았습니다 · 15초 안에 고르지 않으면 아무 카드나", left + w / 2F, top + h - 17, 0xFFB8B0D0, w - 20, .75F);
	}

	@Override public boolean isPauseScreen() { return false; }
}
