package com.elementalweapons.client.growth;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.client.ui.GameButton;
import com.elementalweapons.growth.Evolution;
import com.elementalweapons.growth.Fusion;
import com.elementalweapons.growth.Growth;
import com.elementalweapons.growth.Jobs;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.item.PlayerClass;

/** 시공술사 전용 전직 창: 두 캐릭터를 나란히 보여 주고 에온으로 가기 → 시험 → 합치기 (두 번 눌러 확인) */
public class FusionScreen extends Screen {
	private static final int W = 320, H = 206, TEAL = 0xFF7FE0E8, GOLD = 0xFFFFC860, VIOLET = 0xFFB48CFF, TEXT = 0xFFE0D8F0, DIM = 0xFFB0A8CC;
	private final Fusion.State st;
	private int left, top, pick; private boolean sure; private float age;

	public FusionScreen(Fusion.State st) { super(Component.literal("시공술사 전직")); this.st = st; }

	private Growth me() { return GrowthClient.current(); }
	private boolean aeon() { return me().playerClass() == PlayerClass.AEONIST; }
	private Jobs.Data job() { var d = minecraft.player == null ? null : minecraft.player.getAttached(Jobs.DATA); return d == null ? Jobs.Data.DEFAULT : d; }
	private Fusion.Cand other() { return st.list().isEmpty() ? null : st.list().get(Math.min(pick, st.list().size() - 1)); }
	private int next() { return Math.max(1, job().stage()) + 1; }
	private boolean ready() { return aeon() ? job().stage() < 3 && me().level() >= (next() == 2 ? Jobs.LV2 : Jobs.LV3) : other() != null; }

	@Override
	protected void init() {
		left = (width - W) / 2; top = (height - H) / 2; clearWidgets();
		addRenderableWidget(new GameButton(left + W - 44, top + 6, 38, 14, "닫기", this::onClose).accent(TEAL));
		int by = top + H - 27, bw = 170, bx = left + (W - bw) / 2;
		if (!aeon() && st.list().size() > 1) addRenderableWidget(new GameButton(left + W / 2 + 14, top + 93, W / 2 - 24, 13, "다른 캐릭터 고르기 (" + (pick + 1) + "/" + st.list().size() + ")", () -> { pick = (pick + 1) % st.list().size(); sure = false; init(); }).accent(VIOLET));
		if (!ready()) return;
		if (!aeon() && st.won()) {
			if (st.here()) addRenderableWidget(new GameButton(bx, by, bw, 20, sure ? "정말 합칩니다 (되돌릴 수 없어요)" : "∞ 두 캐릭터 합치기", () -> { if (!sure) { sure = true; init(); } else { ClientPlayNetworking.send(new Fusion.Act(3, other().slot())); onClose(); } }).accent(sure ? 0xFFFF7A7A : GOLD));
			else go(bx, by, bw);
		} else if (st.here()) addRenderableWidget(new GameButton(bx, by, bw, 20, "두 그림자의 시험 시작", () -> { ClientPlayNetworking.send(new Fusion.Act(2, 0)); onClose(); }).accent(TEAL));
		else go(bx, by, bw);
	}
	private void go(int x, int y, int w) { addRenderableWidget(new GameButton(x, y, w, 20, "에온으로 가기", () -> { ClientPlayNetworking.send(new Fusion.Act(1, 0)); onClose(); }).accent(TEAL)); }

	@Override public boolean isPauseScreen() { return false; }

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractBackground(g, mx, my, pt); age += pt;
		g.fillGradient(left, top, left + W, top + H, 0xF4101C2C, 0xF4140C24);
		for (int i = 0; i < W; i++) { int c = i < W / 2 ? GOLD : VIOLET; g.fill(left + i, top, left + i + 1, top + 1, c); g.fill(left + i, top + H - 1, left + i + 1, top + H, c); }   // 반은 시간의 금빛, 반은 공간의 보랏빛
		g.fill(left, top, left + 1, top + H, GOLD); g.fill(left + W - 1, top, left + W, top + H, VIOLET);
		if (aeon()) return;
		card(g, left + 10, GOLD); card(g, left + W / 2 + 14, VIOLET);
		int cx = left + W / 2, cy = top + 62; for (int k = 0; k < 40; k++) { double a = k * Math.PI / 20 + age * .03, d = 1 + Math.sin(a) * Math.sin(a); int x = (int) Math.round(cx + Math.cos(a) * 9 / d), y = (int) Math.round(cy + Math.sin(a) * Math.cos(a) * 9 / d); g.fill(x, y, x + 1, y + 1, Math.cos(a) < 0 ? GOLD : VIOLET); }   // 도는 ∞
	}
	private void card(GuiGraphicsExtractor g, int x, int c) { int w = W / 2 - 24; g.fillGradient(x, top + 32, x + w, top + 90, 0x60000000 | c & 0x3F3F3F, 0x90100C20); g.outline(x, top + 32, w, 58, c); }

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		g.pose().pushMatrix(); g.pose().translate(left + 10, top + 8); g.pose().scale(1.4F, 1.4F); g.text(font, "∞ 시공술사 전직", 0, 0, TEAL, true); g.pose().popMatrix();
		Growth me = me(); int y = top + 112;
		if (aeon()) {
			y = top + 36; g.fakeItem(new ItemStack(ModItems.AEON_KEY), left + 12, y - 2); g.text(font, Jobs.title(me.cls(), job().branch(), job().stage()) + " · Lv " + me.level(), left + 34, y + 3, TEAL, false); y += 24;
			if (job().stage() >= 3) { line(g, "시간과 공간의 끝에 닿았습니다. 더 넘을 시험이 없습니다.", y, GOLD); return; }
			int n = next(), need = n == 2 ? Jobs.LV2 : Jobs.LV3;
			line(g, n + "차 전직: 「" + Jobs.title(me.cls(), 1, n) + "」", y, GOLD); line(g, ready() ? "에온의 제단에서 두 그림자의 시험을 넘으면 바로 전직합니다." : "Lv " + need + "부터 도전할 수 있습니다. (지금 Lv " + me.level() + ")", y + 14, TEXT); rules(g, y + 34); return;
		}
		Fusion.Cand o = other(); who(g, left + 10, "지금 캐릭터", Jobs.title(me.cls(), job().branch(), job().stage()), me.level(), me.cls(), st.slot());
		if (o == null) { int x = left + W / 2 + 14; PlayerClass want = me.playerClass() == PlayerClass.CHRONOMANCER ? PlayerClass.SPATIALIST : PlayerClass.CHRONOMANCER;
			g.text(font, want.koName, x + 8, top + 40, VIOLET, false); wrap(g, "아직 없어요. 다른 칸에 " + want.koName + "를 Lv " + Evolution.LEVEL + " 넘게 키워 주세요.", x + 8, top + 54, W / 2 - 40, DIM); line(g, "시간술사와 공간술사 캐릭터를 모두 가지면 둘을 하나로 합쳐 「시공술사」가 될 수 있습니다.", y, TEXT); return; }
		who(g, left + W / 2 + 14, "다른 캐릭터", o.job().isEmpty() ? PlayerClass.of(o.cls()).koName : o.job(), o.level(), o.cls(), o.slot());
		int[] lv = Fusion.levels(me.level(), o.level(), 0, 0);
		line(g, "→ 시공술사 Lv " + lv[0] + (lv[1] > 0 ? " · 초월 +" + lv[1] : "") + "   (레벨을 더함)", y, GOLD);
		line(g, "· 능력치는 처음으로 돌아가고 점수를 모두 돌려받아요", y + 12, TEXT); line(g, "· 강화는 높은 쪽을 잇고, 다른 캐릭터의 물건은 상자에 담아 드려요", y + 23, TEXT);
		line(g, "· 합친 뒤에는 두 캐릭터로 되돌릴 수 없고, " + (o.slot() + 1) + "번 칸은 비워져요", y + 34, 0xFFFFA0A0);
		if (!st.won()) line(g, "먼저 에온에서 두 그림자의 시험을 넘어야 합니다", y + 49, TEAL); else if (sure) line(g, "한 번 더 누르면 합칩니다", y + 49, 0xFFFF7A7A); else line(g, "시험을 넘었습니다. 이제 합칠 수 있어요", y + 49, TEAL);
	}
	private void rules(GuiGraphicsExtractor g, int y) { line(g, "시험: 시간의 그림자와 공간의 그림자를 12초 안에 함께 쓰러뜨리기. 혼자 치르며, 져도 잃는 것은 없습니다.", y, DIM); }
	private void who(GuiGraphicsExtractor g, int x, String head, String job, int lv, int cls, int slot) {
		boolean time = cls == PlayerClass.CHRONOMANCER.ordinal(); int c = time ? GOLD : VIOLET;
		g.fakeItem(new ItemStack(time ? ModItems.CLOCKHAND : ModItems.TOPOS), x + 8, top + 50); g.text(font, head + " · " + (slot + 1) + "번 칸", x + 8, top + 38, DIM, false); g.text(font, "Lv " + lv, x + 30, top + 50, 0xFFFFFFFF, true); g.text(font, job, x + 30, top + 61, c, false); g.text(font, PlayerClass.of(cls).koName, x + 8, top + 76, c, false);
	}
	private void line(GuiGraphicsExtractor g, String s, int y, int c) { wrap(g, s, left + 14, y, W - 28, c); }
	private void wrap(GuiGraphicsExtractor g, String s, int x, int y, int w, int c) { for (var l : font.split(Component.literal(s), w)) { g.text(font, l, x, y, c, false); y += 10; } }
}
