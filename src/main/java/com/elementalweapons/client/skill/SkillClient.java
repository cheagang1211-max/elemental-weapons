package com.elementalweapons.client.skill;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.skill.SkillInfo;
import com.elementalweapons.skill.SkillNet;

/** Z·X·C 스킬 키 + 화면 오른쪽 아래 스킬바 */
public final class SkillClient {
	private SkillClient() {}

	public static final KeyMapping[] KEYS = new KeyMapping[6];
	private static final String[] LABEL = {"Z", "X", "C", "V", "R", "G"};
	private static final long[] READY = new long[6];
	private static final int[] TOTAL = new int[6];
	private static long clock;

	public static void initialize() {
		// 좌클릭 콤보: 직업 무기를 들고 공격 키를 누를 때마다 서버에 알림
		net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback.EVENT.register((client, player, clicks) -> {
			if (clicks > 0 && client.gui.screen() == null && !player.isSpectator()) {
				var it = player.getMainHandItem().getItem();
				if (com.elementalweapons.skill.GunnerArts.holds(player)) { GunClient.click(client); return true; }   // 마총은 휘두르지 않고 쏘기만
				if (it instanceof com.elementalweapons.item.ElementalWeaponItem || it instanceof com.elementalweapons.item.TrainingWeaponItem)
					net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new com.elementalweapons.skill.SkillNet.Swing());
			}
			return false;
		});
		GunClient.initialize();
		ChronoClient.initialize();
		DragonClient.initialize();
		SpaceClient.initialize();
		AeonClient.initialize();
		SlideClient.initialize();
		int[] codes = {InputConstants.KEY_Z, InputConstants.KEY_X, InputConstants.KEY_C, InputConstants.KEY_V, InputConstants.KEY_R, InputConstants.KEY_G};
		for (int i = 0; i < 6; i++)
			KEYS[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.elementalweapons.skill" + (i + 1), codes[i], KeyMapping.Category.GAMEPLAY));
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			clock++;
			if (mc.player == null) return;
			for (int i = 0; i < 6; i++) while (KEYS[i].consumeClick()) if (mc.gui.screen() == null) ClientPlayNetworking.send(new SkillNet.Cast(i));
		});
		ClientPlayNetworking.registerGlobalReceiver(SkillNet.Cooldown.TYPE, (p, ctx) -> { READY[p.slot()] = clock + p.ticks(); TOTAL[p.slot()] = Math.max(1, p.ticks()); });
		ClientPlayNetworking.registerGlobalReceiver(SkillNet.OpenEvolve.TYPE, (p, ctx) -> Minecraft.getInstance().gui.setScreen(new EvolveScreen()));
		HudElementRegistry.addLast(ElementalWeaponsMod.id("skill_bar"), SkillClient::render);
	}

	/** 스크린샷 테스트용 */
	public static void press(int slot) { ClientPlayNetworking.send(new SkillNet.Cast(slot)); }

	private static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		ItemStack held = mc.player.getMainHandItem();
		SkillInfo.Info[] infos; int color;
		if (held.getItem() instanceof ElementalWeaponItem w) { infos = SkillInfo.of(w.type()); color = 0xFF000000 | w.hue(); }
		else if (held.getItem() instanceof TrainingWeaponItem) { infos = SkillInfo.WOOD; color = 0xFFD8B27A; }
		else return;
		Font font = mc.font;
		int size = 22, gap = 4;
		int x0 = g.guiWidth() / 2 + 96, y0 = g.guiHeight() - size - 4;
		var jd = mc.player.getAttached(com.elementalweapons.growth.Jobs.DATA);
		boolean job = jd != null && jd.stage() >= 2 && held.getItem() instanceof ElementalWeaponItem;
		int own = infos.length, slots = own > 3 ? own : job ? 4 : 3;   // 시공술사는 다섯 칸
		boolean fang = held.getItem() instanceof ElementalWeaponItem fw && fw.type() == com.elementalweapons.item.WeaponType.FANG;
		int base = slots; if (fang) slots += SkillInfo.DRAGON.length;   // 용제는 R·G가 더 있음 (V는 전직한 뒤에 보임)
		if (slots > 4) { gap = 3; size = Math.clamp((g.guiWidth() - 2 - x0 - gap * (slots - 1)) / slots, 14, 22); y0 = g.guiHeight() - size - 4; }   // 좁은 화면에서도 다섯 칸이 들어오게
		for (int n = 0; n < slots; n++) {
			int i = n < base ? n : 4 + n - base, x = x0 + n * (size + gap);
			String nm = fang && i >= 4 ? SkillInfo.DRAGON[i - 4].name() : i < own ? infos[i].name() : com.elementalweapons.growth.Jobs.skill(com.elementalweapons.growth.ModGrowth.get(mc.player).cls(), jd.branch(), jd.stage());
			boolean locked = i < own && infos[i].cooldown() == 0;
			g.fillGradient(x, y0, x + size, y0 + size, 0xE0202438, 0xE0141626);
			g.outline(x, y0, size, size, locked ? 0xFF505468 : color);
			long left = READY[i] - clock;
			float back = i == 0 && own > 3 ? AeonClient.leap(mc.level.getGameTime()) : 0;
			if (back > 0) {   // 시공 도약: 한 번 더 누르면 되돌아옴
				g.fill(x + 1, y0 + size - 3, x + 1 + Math.round((size - 2) * back), y0 + size - 1, 0xFFFFC860); g.outline(x, y0, size, size, 0xFFFFC860); nm = "되돌아가기"; left = 0;
			}
			if (left > 0) {
				int h = (int) Math.ceil(size * left / (double) TOTAL[i]);
				g.fill(x + 1, y0 + size - h, x + size - 1, y0 + size - 1, 0xA0000000);
				String sec = left >= 20 ? String.valueOf((left + 19) / 20) : String.format("%.1f", left / 20.0);
				g.centeredText(font, sec, x + size / 2, y0 + (size - 8) / 2, 0xFFFFFFFF);
			} else {
				g.centeredText(font, LABEL[i], x + size / 2, y0 + (size - 8) / 2, locked ? 0xFF6A6E80 : 0xFFFFFFFF);
			}
			g.pose().pushMatrix();
			g.pose().translate(x + size / 2F, y0 - 7 - (slots > 4 && n % 2 == 1 ? 6 : 0));   // 이름이 겹치지 않게 엇갈림
			g.pose().scale(0.5F, 0.5F);
			g.centeredText(font, nm, 0, 0, locked ? 0xFF8A8EA0 : i == 3 ? 0xFFFFE08A : 0xFFE9DDFF);
			g.pose().popMatrix();
		}
	}
}
