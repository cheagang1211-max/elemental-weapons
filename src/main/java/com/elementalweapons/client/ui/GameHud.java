package com.elementalweapons.client.ui;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.client.fx.CombatFx;

/** 아이템 칸과 체력·배고픔·방어·공기: 하트 대신 숫자가 보이는 막대 */
public final class GameHud {
	private GameHud() {}

	private static final int BAR = 81;
	private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/full"), FOOD = Identifier.withDefaultNamespace("hud/food_full"),
			ARMOR = Identifier.withDefaultNamespace("hud/armor_full"), AIR = Identifier.withDefaultNamespace("hud/air"), MOUNT = Identifier.withDefaultNamespace("hud/heart/vehicle_full");
	/** 방금 잃은 체력이 천천히 줄어드는 자국 */
	private static float ghost = -1;
	private static float slide = -1;

	public static void init() {
		swap(VanillaHudElements.HOTBAR, GameHud::hotbar);
		swap(VanillaHudElements.HEALTH_BAR, GameHud::health);
		swap(VanillaHudElements.ARMOR_BAR, GameHud::armor);
		swap(VanillaHudElements.FOOD_BAR, GameHud::food);
		swap(VanillaHudElements.AIR_BAR, GameHud::air);
		swap(VanillaHudElements.MOUNT_HEALTH, GameHud::mount);
	}
	private static void swap(Identifier id, HudElement ours) { HudElementRegistry.replaceElement(id, old -> (g, dt) -> (CombatFx.HUD ? ours : old).extractRenderState(g, dt)); }

	private static void hotbar(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		Player p = mc.player;
		if (p == null) return;
		int accent = GameMenuScreen.accent(p), x0 = g.guiWidth() / 2 - 91, y = g.guiHeight() - 22, sel = p.getInventory().getSelectedSlot();
		float d = dt.getGameTimeDeltaTicks();
		slide = slide < 0 || Math.abs(slide - sel) > 4 ? sel : Mth.lerp(Math.min(1, 0.7F * d), slide, sel);
		g.fillGradient(x0, y, x0 + 182, y + 22, 0xD81A2040, 0xE80C0A1A);
		Ui.frame(g, x0, y, 182, 22, 0xFF4A5478);
		for (int i = 0; i < 9; i++) {
			int x = x0 + 2 + i * 20;
			g.fill(x, y + 2, x + 18, y + 20, 0x70060814);
			Ui.frame(g, x, y + 2, 18, 18, 0x505A6696);
		}
		int sx = x0 + 1 + Math.round(slide * 20);
		g.fillGradient(sx, y + 1, sx + 20, y + 21, accent & 0xFFFFFF | 0x20000000, accent & 0xFFFFFF | 0x80000000);
		Ui.frame(g, sx - 1, y, 22, 22, accent); Ui.frame(g, sx, y + 1, 20, 20, 0xFFFFF2C8);
		g.fill(sx + 7, y - 2, sx + 13, y - 1, accent); g.fill(sx + 9, y - 3, sx + 11, y - 2, 0xFFFFF2C8);
		float pt = dt.getGameTimeDeltaPartialTick(false);
		for (int i = 0; i < 9; i++) slot(g, mc, p, p.getInventory().getItem(i), x0 + 3 + i * 20, y + 3, i + 1, pt);
		ItemStack off = p.getOffhandItem();
		if (!off.isEmpty()) {
			int x = x0 - 29;
			g.fillGradient(x, y, x + 22, y + 22, 0xD81A2040, 0xE80C0A1A);
			Ui.frame(g, x, y, 22, 22, 0xFFD9B25C);
			slot(g, mc, p, off, x + 3, y + 3, 10, pt);
		}
		if (mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
			float k = p.getAttackStrengthScale(0);
			if (k < 1) { g.fill(sx + 1, y + 19, sx + 19, y + 21, 0xFF05060E); g.fill(sx + 1, y + 19, sx + 1 + (int) (18 * k), y + 21, 0xFFFFF2C8); }
		}
	}

	private static void slot(GuiGraphicsExtractor g, Minecraft mc, Player p, ItemStack s, int x, int y, int seed, float pt) {
		if (s.isEmpty()) return;
		float pop = s.getPopTime() - pt;
		if (pop > 0) {
			float k = 1 + pop / 5;
			g.pose().pushMatrix(); g.pose().translate(x + 8, y + 12); g.pose().scale(1 / k, (k + 1) / 2); g.pose().translate(-(x + 8), -(y + 12));
		}
		g.item(p, s, x, y, seed);
		if (pop > 0) g.pose().popMatrix();
		g.itemDecorations(mc.font, s, x, y);
	}

	private static boolean hidden(Minecraft mc) { return mc.player == null || mc.gameMode == null || !mc.gameMode.canHurtPlayer(); }

	/** 그림 + 막대 + 숫자. ghost 는 뒤에 깔리는 밝은 자국 */
	private static void bar(GuiGraphicsExtractor g, Identifier icon, int x, int y, float k, float ghost, int hi, int lo, int edge, String text) {
		int bx = x + 10, w = BAR - 10;
		g.fill(bx, y, bx + w, y + 9, 0xE0080914);
		int in = w - 2, fw = Math.round(in * Mth.clamp(k, 0, 1)), gw = Math.round(in * Mth.clamp(ghost, 0, 1));
		if (gw > fw) g.fill(bx + 1 + fw, y + 1, bx + 1 + gw, y + 8, 0xFFFFE9C0);
		g.fillGradient(bx + 1, y + 1, bx + 1 + fw, y + 8, hi, lo);
		if (fw > 0) g.fill(bx + 1, y + 1, bx + 1 + fw, y + 3, 0x38FFFFFF);
		Ui.frame(g, bx, y, w, 9, edge);
		g.blitSprite(RenderPipelines.GUI_TEXTURED, icon, x, y, 9, 9);
		Ui.fit(g, text, bx + w / 2F, y + 1.5F, 0xFFFFFFFF, w - 4, 0.75F, true);
	}

	private static String num(float v) { return String.format("%,d", Mth.ceil(v)); }

	private static void health(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		if (hidden(mc)) return;
		Player p = mc.player;
		float hp = p.getHealth(), max = Math.max(1, p.getMaxHealth()), ab = p.getAbsorptionAmount(), k = hp / max;
		ghost = ghost < k ? k : Math.max(k, ghost - 0.02F * dt.getGameTimeDeltaTicks());
		int hi = 0xFFFF6B78, lo = 0xFFB4152F;
		if (p.hasEffect(MobEffects.POISON)) { hi = 0xFFB6D94C; lo = 0xFF5F7F12; }
		else if (p.hasEffect(MobEffects.WITHER)) { hi = 0xFF77707C; lo = 0xFF2A2630; }
		else if (p.isFullyFrozen()) { hi = 0xFFA8EBFF; lo = 0xFF3E93C9; }
		boolean low = k <= 0.25F && hp > 0;
		int edge = low && p.tickCount / 5 % 2 == 0 ? 0xFFFF5060 : ab > 0 ? 0xFFFFD34D : 0xFF5A6696;
		int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 39;
		bar(g, HEART, x, y, k, ghost, hi, lo, edge, num(hp) + " / " + num(max) + (ab > 0 ? "  +" + num(ab) : ""));
		if (ab > 0) g.fill(x + 11, y + 7, x + 11 + Math.round((BAR - 12) * Math.min(1, ab / max)), y + 8, 0xFFFFD34D);
	}

	private static LivingEntity ride(Player p) { return p.getVehicle() instanceof LivingEntity l && l.showVehicleHealth() ? l : null; }

	private static void food(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		if (hidden(mc) || ride(mc.player) != null) return;
		var f = mc.player.getFoodData();
		boolean sick = mc.player.hasEffect(MobEffects.HUNGER), low = f.getFoodLevel() <= 6;
		int x = g.guiWidth() / 2 + 10, y = g.guiHeight() - 39;
		bar(g, FOOD, x, y, f.getFoodLevel() / 20F, 0, sick ? 0xFFA9B95A : 0xFFFFB45A, sick ? 0xFF56611F : 0xFFB3591A, low && mc.player.tickCount / 8 % 2 == 0 ? 0xFFFF9040 : 0xFF5A6696, f.getFoodLevel() + " / 20");
		int sw = Math.round((BAR - 12) * Math.min(1, f.getSaturationLevel() / 20F));
		if (sw > 0) g.fill(x + 11, y + 7, x + 11 + sw, y + 8, 0xFFFFE680);
	}

	private static void mount(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		LivingEntity l = mc.player == null ? null : ride(mc.player);
		if (l == null) return;
		bar(g, MOUNT, g.guiWidth() / 2 + 10, g.guiHeight() - 39, l.getHealth() / Math.max(1, l.getMaxHealth()), 0, 0xFFFFA060, 0xFFA3481C, 0xFFD9B25C, num(l.getHealth()) + " / " + num(l.getMaxHealth()));
	}

	private static void armor(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		if (hidden(mc) || mc.player.getArmorValue() <= 0) return;
		int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 49;
		g.blitSprite(RenderPipelines.GUI_TEXTURED, ARMOR, x, y, 9, 9);
		Ui.fit(g, "방어 " + mc.player.getArmorValue(), x + 12, y + 1, 0xFFD6E4FF, 60, 0.75F, false);
	}

	private static void air(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		if (hidden(mc)) return;
		Player p = mc.player;
		int max = p.getMaxAirSupply(), a = Mth.clamp(p.getAirSupply(), 0, max);
		if (a >= max) return;
		bar(g, AIR, g.guiWidth() / 2 + 10, g.guiHeight() - 49, a / (float) max, 0, 0xFF9BE8FF, 0xFF2B7FC4, a < max / 4 && p.tickCount / 4 % 2 == 0 ? 0xFFFF5060 : 0xFF5A6696, Mth.ceil(a / 20F) + "초");
	}
}
