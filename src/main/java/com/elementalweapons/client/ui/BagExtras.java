package com.elementalweapons.client.ui;

import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.ai.attributes.Attributes;

import com.elementalweapons.client.growth.GrowthClient;
import com.elementalweapons.client.growth.GrowthScreen;
import com.elementalweapons.client.growth.QuestScreen;
import com.elementalweapons.growth.GrowthPayloads;

/** 가방 화면에 덧붙는 바로가기 탭과 능력 줄 */
public final class BagExtras {
	private static final int H = 19;
	private final Minecraft mc = Minecraft.getInstance();
	private final List<GameButton> tabs;

	public BagExtras() {
		int accent = GameMenuScreen.accent(mc.player);
		tabs = List.of(
				tab("성장", () -> go(new GrowthScreen())),
				tab("의뢰", () -> go(new QuestScreen())),
				tab("제작대", () -> { mc.player.closeContainer(); ClientPlayNetworking.send(GrowthPayloads.OpenCraft.INSTANCE); }),
				tab("메뉴", () -> go(new GameMenuScreen())));
		tabs.forEach(b -> b.accent(accent));
	}
	private static GameButton tab(String name, Runnable r) { return new GameButton(0, 0, 42, H, name, r); }
	private void go(Screen s) { mc.player.closeContainer(); mc.gui.setScreen(s); }

	public List<GameButton> tabs() { return tabs; }

	/** 조합법 책을 열면 창이 옆으로 밀리므로 자리는 그릴 때마다 맞춤 */
	public void draw(GuiGraphicsExtractor g, int left, int top, int w, int h) {
		int tw = (w - 9) / 4;
		for (int i = 0; i < 4; i++) { GameButton b = tabs.get(i); b.setX(left + i * (tw + 3)); b.setY(top - H - 3); b.setWidth(tw); }
		var p = mc.player;
		if (p == null) return;
		int y = top + h + 3, accent = GameMenuScreen.accent(p);
		g.fillGradient(left, y, left + w, y + 16, 0xF01A2040, 0xF00D0A1C);
		Ui.frame(g, left, y, w, 16, accent);
		String[] t = {"Lv " + GrowthClient.current().level(), "체력 " + Math.round(p.getMaxHealth()), "방어 " + p.getArmorValue(), "공격 " + String.format("%.1f", p.getAttributeValue(Attributes.ATTACK_DAMAGE))};
		for (int i = 0; i < 4; i++) Ui.fit(g, t[i], left + w * (i + 0.5F) / 4, y + 4, i == 0 ? 0xFFFFE9A8 : 0xFFE8E4F8, w / 4 - 4, 0.9F, true);
	}
}
