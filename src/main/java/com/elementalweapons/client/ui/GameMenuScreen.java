package com.elementalweapons.client.ui;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.client.growth.GrowthClient;
import com.elementalweapons.client.growth.GrowthScreen;
import com.elementalweapons.client.growth.QuestScreen;
import com.elementalweapons.growth.Characters;
import com.elementalweapons.growth.Evolution;
import com.elementalweapons.growth.Growth;
import com.elementalweapons.growth.GrowthPayloads;
import com.elementalweapons.growth.Jobs;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.PlayerClass;
import com.elementalweapons.trial.DailyQuests;
import com.elementalweapons.world.sky.Chronos;

/** ESC 게임 메뉴: 왼쪽은 내 캐릭터, 오른쪽은 할 수 있는 일들 */
public class GameMenuScreen extends Screen {
	private static final int CARD = 122;
	private int left, top, w, h, accent;
	private boolean card;
	private float open;

	public GameMenuScreen() { super(Component.literal("게임 메뉴")); }

	/** 메뉴에서 캐릭터 변경을 누른 때 (서버가 거절하면 5초 뒤 저절로 잊음) */
	private static long change;
	public static boolean takeChange() { boolean b = System.currentTimeMillis() - change < 5000; change = 0; return b; }

	private static int element(net.minecraft.world.entity.player.Player p) { Integer e = p.getAttached(Evolution.ELEMENT); return e == null ? -1 : e; }
	static int accent(net.minecraft.world.entity.player.Player p) {
		int e = p == null ? -1 : element(p);
		return e >= 0 && e < Element.values().length ? 0xFF000000 | Element.values()[e].color : 0xFFFFD34D;
	}
	static ItemStack mod(String id) { return new ItemStack(BuiltInRegistries.ITEM.getValue(ElementalWeaponsMod.id(id))); }

	private void go(Screen s) { minecraft.gui.setScreen(s); }
	private void send(CustomPacketPayload m) { onClose(); ClientPlayNetworking.send(m); }
	private GameButton add(GameButton b) { return addRenderableWidget(b.accent(accent)); }

	@Override
	protected void init() {
		var p = minecraft.player;
		if (p == null) return;
		accent = accent(p);
		card = width >= 400;
		w = Math.min(card ? 430 : 300, width - 12); h = Math.min(228, height - 8);
		left = (width - w) / 2; top = (height - h) / 2;
		int x = left + 9 + (card ? CARD + 6 : 0), rw = left + w - 9 - x, half = (rw - 4) / 2, y = top + 26;
		add(new GameButton(x, y, rw, 20, "▶  게임으로 돌아가기", this::onClose).on(true));
		y += 24;
		int rh = Math.min(29, (top + h - 30 - y) / 5) - 3;
		var q = p.getAttached(DailyQuests.DATA);
		int ready = 0;
		for (int i = 0; q != null && i < q.count(); i++) if (q.done(i) && !q.claimed(i)) ready++;
		boolean evo = GrowthClient.current().level() >= Evolution.LEVEL && element(p) < 0;
		Object[][] t = {
				{"캐릭터 변경", "다른 캐릭터로 이어서 하기", new ItemStack(Items.PLAYER_HEAD), "", (Runnable) () -> { change = System.currentTimeMillis(); send(Characters.Change.INSTANCE); }},
				{"성장 · 직업", "능력치, 핵 강화, 초월", p.getMainHandItem().isEmpty() ? new ItemStack(Items.EXPERIENCE_BOTTLE) : p.getMainHandItem().copyWithCount(1), evo ? "전직!" : "", (Runnable) () -> go(new GrowthScreen())},
				{"오늘의 의뢰", ready > 0 ? "받을 보상이 있어요" : "날마다 새로운 의뢰 셋", new ItemStack(Items.WRITABLE_BOOK), ready > 0 ? "" + ready : "", (Runnable) () -> go(new QuestScreen())},
				{"천공성으로 귀환", "잠깐 멈춰 있으면 돌아가요", new ItemStack(Items.ENDER_PEARL), "", (Runnable) () -> send(new GrowthPayloads.GoHome(true))},
				{"휴대 제작대", "어디서나 아이템 만들기", new ItemStack(Items.CRAFTING_TABLE), "", (Runnable) () -> send(GrowthPayloads.OpenCraft.INSTANCE)},
				{"발전 과제", "이룬 일과 보상 보기", new ItemStack(Items.GOLDEN_APPLE), "", (Runnable) () -> go(new AdvancementsScreen(p.connection.getAdvancements(), this))},
				{"모험 안내", "조작법, 지역, 보스, 성장 순서", new ItemStack(Items.FILLED_MAP), "", (Runnable) () -> go(new GuideScreen(this))},
				{"문제 제기", "버그나 바라는 점 보내기", new ItemStack(Items.BELL), "", (Runnable) () -> go(new ReportScreen(this))},
				{"연출 · 편의", "흔들림, 카메라, 자력, 안내", mod("time_shard"), "", (Runnable) () -> go(new PrefsScreen(this))},
				{"게임 설정", "그래픽, 소리, 조작 키", new ItemStack(Items.REDSTONE), "", (Runnable) () -> go(new OptionsScreen(this, minecraft.options))}};
		for (int i = 0; i < t.length; i++) {
			Object[] o = t[i];
			add(new GameButton(x + i % 2 * (half + 4), y + i / 2 * (rh + 3), half, rh, (String) o[0], (Runnable) o[4]).sub((String) o[1]).icon((ItemStack) o[2]).badge((String) o[3]));
		}
		int by = top + h - 27;
		boolean local = minecraft.hasSingleplayerServer();
		add(new GameButton(x, by, half, 18, "마인크래프트 기본 메뉴", () -> go(new PauseScreen(true))));
		addRenderableWidget(new GameButton(x + half + 4, by, half, 18, local ? "저장하고 나가기" : "서버에서 나가기", () ->
				minecraft.getReportingContext().draftReportHandled(minecraft, this, () -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE), true)).accent(0xFF7A7A));
	}

	private String place() {
		var p = minecraft.player;
		if (p.getX() > 20000) return "봉인된 전투의 방";
		if (Chronos.inside(p.getX(), p.getZ()) && p.getY() > 100) { int i = Chronos.isle(p.getX(), p.getZ()); return i < 0 ? "크로노스" : Chronos.ISLE_KO[i]; }
		if (com.elementalweapons.world.sky.DragonGrave.inside(p.getX(), p.getZ()) && p.getY() > 100) return "용의 무덤";
		if (com.elementalweapons.world.sky.Topos.inside(p.getX(), p.getZ()) && p.getY() > 100) return "토포스";
		if (com.elementalweapons.world.sky.Aeon.inside(p.getX(), p.getZ()) && p.getY() > 100) return "에온";
		return minecraft.level.getBiome(p.blockPosition()).unwrapKey().map(k -> Component.translatable(k.identifier().toLanguageKey("biome")).getString()).orElse("알 수 없는 땅");
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractBackground(g, mx, my, pt);
		var p = minecraft.player;
		if (p == null) return;
		g.fillGradient(0, 0, width, height, 0x70080818, 0x90100820);
		open = Math.min(1, open + 0.12F);
		int hh = (int) (h * (0.6F + 0.4F * (1 - (1 - open) * (1 - open))));   // 위아래로 펼쳐짐
		Ui.panel(g, left, top + (h - hh) / 2, w, hh, accent);
		Ui.title(g, "게임 메뉴", left + w / 2, top + 9, accent, w / 2 - 14);
		if (!card) return;
		int x = left + 9, y = top + 26, ch = h - 35;
		g.fillGradient(x, y, x + CARD, y + ch, Ui.mix(0xC01C2240, accent, 0.18F), 0xC00E0B1C);
		Ui.frame(g, x, y, CARD, ch, 0xFF4A5478);
		int foot = y + ch - 98, cx = x + CARD / 2;
		g.fill(cx - 32, foot, cx + 32, foot + 2, accent); g.fill(cx - 25, foot + 2, cx + 25, foot + 4, accent & 0xFFFFFF | 0x60000000);
		InventoryScreen.extractEntityInInventoryFollowsMouse(g, x + 6, y + 4, x + CARD - 6, foot + 1, Math.max(16, (int) ((foot - y) * 0.4F)), 0.0625F, mx, my, p);
		Growth gr = GrowthClient.current();
		Jobs.Data d = p.getAttached(Jobs.DATA);
		int el = element(p), ty = foot + 8;
		String job = gr.cls() <= 0 ? "견습 모험가" : d == null ? PlayerClass.of(gr.cls()).koName : Jobs.title(gr.cls(), d.branch(), d.stage());
		Ui.fit(g, p.getGameProfile().name(), cx, ty, 0xFFFFFFFF, CARD - 12, 1F, true);
		Ui.fit(g, "Lv " + gr.level() + " · " + (el >= 0 && !PlayerClass.of(gr.cls()).special() ? PlayerClass.elementName(gr.cls(), el) + " " : "") + job, cx, ty + 11, accent, CARD - 10, 0.85F, true);
		boolean max = gr.level() >= Growth.MAX_LEVEL;
		float k = max ? 1 : Math.min(1, gr.xp() / (float) Growth.need(gr.level()));
		g.fill(x + 8, ty + 22, x + CARD - 8, ty + 27, 0xFF0A0A16);
		g.fillGradient(x + 8, ty + 22, x + 8 + (int) ((CARD - 16) * k), ty + 27, 0xFF46E0FF, 0xFF8A6CFF);
		Ui.frame(g, x + 7, ty + 21, CARD - 14, 7, 0xFF3A4060);
		String[][] info = {{"지금 있는 곳", place()}, {"좌표", p.getBlockX() + ", " + p.getBlockY() + ", " + p.getBlockZ()},
				{"함께하는 사람", p.connection.getListedOnlinePlayers().size() + "명"}, {"현실 시각", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))}};
		for (int i = 0; i < info.length; i++) {
			int iy = ty + 34 + i * 13;
			Ui.fit(g, info[i][0], x + 8, iy, 0xFF9A94BC, 46, 0.75F, false);
			int room = CARD - 64, iw = Math.min(room, (int) (font.width(info[i][1]) * 0.85F));
			Ui.fit(g, info[i][1], x + CARD - 8 - iw, iy, 0xFFF0ECFF, room, 0.85F, false);
		}
	}

	@Override public boolean isPauseScreen() { return true; }
}
