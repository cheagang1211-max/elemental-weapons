package com.elementalweapons.client.ui;

import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.elementalweapons.growth.Reports;

/** 문제 제기: 쓰기 / 보낸 글 (관리자는 모두의 글과 처리 단추) */
public class ReportScreen extends SubScreen {
	private static final int[] STATUS_COLOR = {0xFFFFC860, 0xFF7FD8FF, 0xFF7CE08A};
	private static final int PER = 5;
	/** 쓰다 만 글은 창을 닫아도 남음 */
	private static String draft = "";
	private static int kind;
	private static boolean admin;
	private static List<Reports.Row> rows = List.of();

	private boolean listing;
	private int page, sel = -1, waiting;
	private String note = "";
	private GameButton send;

	ReportScreen(Screen back) { super("문제 제기", back); ClientPlayNetworking.send(Reports.Ask.INSTANCE); }

	public static void receive(Reports.Listing l) {
		admin = l.admin(); rows = l.rows();
		if (!(Minecraft.getInstance().gui.screen() instanceof ReportScreen s)) return;
		if (s.waiting > 0) { s.waiting = 0; draft = ""; s.listing = true; s.page = 0; s.sel = -1; s.note = "잘 접수했습니다. 고맙습니다!"; }
		s.rebuildWidgets();
	}

	private void turn(boolean list) { listing = list; page = 0; sel = -1; note = ""; if (list) ClientPlayNetworking.send(Reports.Ask.INSTANCE); rebuildWidgets(); }

	@Override
	void build() {
		int half = (w - 24) / 2;
		addRenderableWidget(new GameButton(left + 10, top + 28, half, 17, "새로 쓰기", () -> turn(false)).accent(accent).on(!listing));
		long fresh = rows.stream().filter(r -> r.status() == 0).count();
		addRenderableWidget(new GameButton(left + 14 + half, top + 28, half, 17, (admin ? "접수함" : "내가 보낸 글") + (rows.isEmpty() ? "" : " (" + (admin ? "새 글 " + fresh : "" + rows.size()) + ")"), () -> turn(true)).accent(accent).on(listing));
		if (listing) list(); else write();
	}

	private void write() {
		int n = Reports.KIND.length, bw = (w - 20 - (n - 1) * 3) / n;
		for (int i = 0; i < n; i++) { int k = i; addRenderableWidget(new GameButton(left + 10 + i * (bw + 3), top + 62, bw, 16, Reports.KIND[i], () -> { kind = k; rebuildWidgets(); }).accent(accent).on(i == kind)); }
		var box = MultiLineEditBox.builder().setX(left + 11).setY(top + 95).setShowBackground(false).setTextColor(0xFFF4F0FF).setCursorColor(0xFFFFE9A8)
				.setPlaceholder(Component.literal("무엇을 하다가 어떤 일이 생겼는지 적어 주세요")).build(font, w - 22, h - 95 - 44, Component.literal("내용"));
		box.setCharacterLimit(Reports.MAX_TEXT);
		box.setValue(draft);
		box.setValueListener(s -> { draft = s; if (send != null) send.active = ready(); });
		addRenderableWidget(box);
		setInitialFocus(box);
		send = addRenderableWidget(new GameButton(left + w - 110, top + h - 28, 100, 19, "✉ 보내기", () -> { waiting = 60; note = "보내는 중…"; send.active = false; ClientPlayNetworking.send(new Reports.Send(kind, draft)); }).accent(accent));
		send.active = ready();
	}
	private boolean ready() { return waiting == 0 && draft.strip().length() >= 5; }

	private void list() {
		int pages = Math.max(1, (rows.size() + PER - 1) / PER);
		page = Math.min(page, pages - 1);
		if (sel >= 0) {
			Reports.Row r = rows.stream().filter(q -> q.id() == sel).findFirst().orElse(null);
			if (r == null) { sel = -1; list(); return; }
			addRenderableWidget(new GameButton(left + 10, top + h - 28, 60, 19, "목록으로", () -> { sel = -1; rebuildWidgets(); }).accent(accent));
			if (admin) for (int i = 0; i < Reports.STATUS.length; i++) { int k = i; addRenderableWidget(new GameButton(left + w - 10 - (3 - i) * 63, top + h - 28, 60, 19, Reports.STATUS[i], () -> ClientPlayNetworking.send(new Reports.Mark(sel, k))).accent(STATUS_COLOR[i]).on(r.status() == i)); }
			return;
		}
		int rh = (h - 52 - 34) / PER;
		for (int i = page * PER; i < Math.min(rows.size(), page * PER + PER); i++) {
			Reports.Row r = rows.get(i);
			addRenderableWidget(new GameButton(left + 10, top + 52 + (i - page * PER) * rh, w - 20, rh - 3, r.text().replace('\n', ' '), () -> { sel = r.id(); note = ""; rebuildWidgets(); })
					.sub("#" + r.id() + " · " + Reports.KIND[r.kind()] + " · " + r.time() + (admin ? " · " + r.name() : "")).badge(Reports.STATUS[r.status()]).accent(STATUS_COLOR[r.status()]));
		}
		if (pages > 1) {
			addRenderableWidget(new GameButton(left + w - 76, top + h - 28, 32, 19, "‹", () -> { page--; rebuildWidgets(); }).accent(accent)).active = page > 0;
			addRenderableWidget(new GameButton(left + w - 42, top + h - 28, 32, 19, "›", () -> { page++; rebuildWidgets(); }).accent(accent)).active = page < pages - 1;
		}
	}

	@Override
	public void tick() {
		if (waiting > 0 && --waiting == 0) { note = "접수되지 않았어요. 창을 닫고 채팅의 안내를 확인해 주세요."; if (send != null) send.active = ready(); }
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractBackground(g, mx, my, pt);
		if (listing && sel < 0) return;
		int y = listing ? top + 76 : top + 93, b = listing ? top + h - 34 : top + h - 47;
		g.fillGradient(left + 10, y, left + w - 10, b, 0xD00A0C1A, 0xD0100C20);
		Ui.frame(g, left + 10, y, w - 20, b - y, 0xFF4A5478);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		int ny = top + h - 22;
		if (!listing) {
			Ui.fit(g, "어떤 이야기인가요?", left + 12, top + 50, 0xFFFFE9A8, 200, 0.9F, false);
			Ui.fit(g, "내용", left + 12, top + 82, 0xFFFFE9A8, 200, 0.9F, false);
			Ui.fit(g, note.isEmpty() ? "캐릭터 이름, 레벨, 지금 있는 곳이 함께 전달돼요" : note, left + 12, ny, note.isEmpty() ? 0xFF9A94BC : 0xFFFFC860, w - 130, 0.8F, false);
			return;
		}
		if (rows.isEmpty()) { Ui.fit(g, admin ? "접수된 글이 없습니다" : "아직 보낸 글이 없습니다", left + w / 2F, top + h / 2F, 0xFF9A94BC, w - 40, 1F, true); return; }
		if (sel < 0) { Ui.fit(g, note.isEmpty() ? "글을 누르면 자세히 볼 수 있어요" : note, left + 12, ny, note.isEmpty() ? 0xFF9A94BC : 0xFF7CE08A, w - 100, 0.8F, false); return; }
		for (Reports.Row r : rows) if (r.id() == sel) {
			Ui.fit(g, "#" + r.id() + "  " + Reports.KIND[r.kind()] + "  ·  " + r.name() + "  ·  " + r.time() + "  ·  " + Reports.STATUS[r.status()], left + 12, top + 51, 0xFFFFE9A8, w - 24, 0.9F, false);
			Ui.fit(g, r.where(), left + 12, top + 63, 0xFF9A94BC, w - 24, 0.8F, false);
			g.enableScissor(left + 12, top + 78, left + w - 12, top + h - 36);
			g.textWithWordWrap(font, Component.literal(r.text()), left + 16, top + 81, w - 32, 0xFFF4F0FF);
			g.disableScissor();
		}
	}
}
