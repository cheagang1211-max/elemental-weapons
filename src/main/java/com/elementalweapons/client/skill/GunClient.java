package com.elementalweapons.client.skill;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.client.fx.CombatFx;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.skill.GunnerArts;
import com.elementalweapons.skill.SkillNet;

/** 마총: 누르고 있으면 연사, 장전 때 박자를 맞추면 완벽 장전, 조준점 둘레 탄창 표시, 1인칭 반동·장전 진행 */
public final class GunClient {
	private GunClient() {}

	private static int left = GunnerArts.MAG, total = GunnerArts.RELOAD, tick, sent = -99;
	private static float fired = -99, reload = -99, done = -99, flash = -99;
	private static boolean heavy, charged, missed, reloading;
	private static float spin, spinTo;                      // 탄창이 돌아간 각도

	private static float now() { return tick + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false); }
	/** 마지막으로 쏜 뒤 지난 틱 */
	public static float sinceShot() { return now() - fired; }
	public static boolean heavyShot() { return heavy; }
	/** 장전 진행 0~1, 장전 중이 아니면 -1 */
	public static float reloading() {
		float n = now();
		if (reloading) return Mth.clamp((n - reload) / total, 0, 0.98F);
		float u = (n - done) / 5F; return u >= 0 && u < 1 && done > 0 ? 0.86F + 0.14F * u : -1;    // 다 채우고 탄창을 닫는 마무리
	}
	public static float spin() {
		float k = Mth.clamp(sinceShot() / 4F, 0, 1); k = 1 - (1 - k) * (1 - k);
		return Mth.lerp(k, spin, spinTo) + (reloading ? (now() - reload) * 38F : 0);
	}

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(SkillNet.Gun.TYPE, (p, ctx) -> {
			left = p.left(); charged = p.charged(); float n = now();
			switch (p.kind()) {
				case SkillNet.Gun.FIRE -> {
					fired = n; heavy = p.left() == 0; spin = spinTo; spinTo += 60F; reloading = false;
					CombatFx.shake(heavy ? 0.55F : 0.16F, heavy ? 9 : 4); CombatFx.punch(heavy ? 0.07F : 0.02F);
				}
				case SkillNet.Gun.RELOAD -> { reload = n; total = Math.max(1, p.ticks()); reloading = true; missed = false; }
				case SkillNet.Gun.MISS -> missed = true;
				case SkillNet.Gun.PERFECT -> { reloading = false; done = n; flash = n; }
				default -> { if (reloading) done = n; reloading = false; }
			}
		});
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (!mc.isPaused()) tick++;
			if (mc.player == null || mc.gui.screen() != null || mc.player.isSpectator() || !GunnerArts.holds(mc.player)) return;
			// 누르고 있으면 계속 쏨
			if (mc.options.keyAttack.isDown() && !reloading && left > 0 && tick - sent >= GunnerArts.gap(mc.player)) trigger(mc);
		});
		HudElementRegistry.addLast(ElementalWeaponsMod.id("gun_hud"), GunClient::render);
	}

	/** 공격 키를 누른 순간 */
	public static void click(Minecraft mc) {
		if (reloading) { ClientPlayNetworking.send(new SkillNet.QuickLoad()); return; }
		if (tick - sent >= GunnerArts.gap(mc.player)) trigger(mc);
	}
	private static void trigger(Minecraft mc) {
		sent = tick;
		ClientPlayNetworking.send(new SkillNet.Swing());
		mc.player.swing(InteractionHand.MAIN_HAND, mc.player.getMainHandItem().getOrDefault(net.minecraft.core.component.DataComponents.ATTACK_ANIMATION, net.minecraft.world.item.component.SwingAnimation.DEFAULT), true);
	}

	private static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !GunnerArts.holds(mc.player) || mc.player.isSpectator()) return;
		ItemStack st = mc.player.getMainHandItem();
		int col = 0xFF000000 | (st.getItem() instanceof ElementalWeaponItem w ? ElementFx.color(w.element()) : 0xD8B27A);
		int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
		float n = now(), kick = Math.max(0, 1 - sinceShot() / 5F);
		// 조준점 오른쪽 아래를 감싸는 탄창 여섯 칸
		for (int i = 0; i < GunnerArts.MAG; i++) {
			double a = Math.toRadians(-52 + i * 21);
			int x = cx + (int) Math.round(Math.cos(a) * (19 + kick * 4)), y = cy + (int) Math.round(Math.sin(a) * (19 + kick * 4));
			boolean on = i >= GunnerArts.MAG - left; boolean last = i == GunnerArts.MAG - 1;
			g.fill(x - 2, y - 2, x + 3, y + 3, 0xB0080914);
			if (on) { g.fill(x - 1, y - 1, x + 2, y + 2, last ? 0xFFFFD34D : charged ? 0xFFFFF2C8 : col); g.fill(x - 1, y - 1, x, y, 0xFFFFFFFF); }
			else g.fill(x - 1, y - 1, x + 2, y + 2, 0x605A6696);
		}
		if (reloading) {
			int w = 62, x0 = cx - w / 2, y0 = cy + 27;
			float u = Mth.clamp((n - reload) / total, 0, 1), a = GunnerArts.WIN0 / (float) GunnerArts.RELOAD, b = GunnerArts.WIN1 / (float) GunnerArts.RELOAD;
			g.fill(x0 - 1, y0 - 1, x0 + w + 1, y0 + 5, 0xD0080914);
			g.fill(x0, y0, x0 + (int) (w * u), y0 + 4, missed ? 0xFF6A6E80 : 0xFF9AA6D0);
			if (!missed) g.fill(x0 + (int) (w * a), y0, x0 + (int) (w * b), y0 + 4, u >= a && u <= b ? 0xFFFFF6C0 : 0xFFFFB838);
			int m = x0 + (int) (w * u); g.fill(m - 1, y0 - 2, m + 1, y0 + 6, 0xFFFFFFFF);
			if (!missed) com.elementalweapons.client.ui.Ui.fit(g, "노란 칸에서 좌클릭: 완벽 장전", cx, y0 + 9, 0xFFFFE9A8, 130, 0.6F, true);
		} else if (n - flash < 14 && flash > 0) {
			float k = 1 - (n - flash) / 14F;
			com.elementalweapons.client.ui.Ui.fit(g, "완벽 장전!", cx, cy + 27 - (1 - k) * 6, (int) (255 * Math.min(1, k * 1.6F)) << 24 | 0xFFE27A, 90, 1F, true);
		}
	}
}
