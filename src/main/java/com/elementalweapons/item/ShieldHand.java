package com.elementalweapons.item;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 방패는 항상 왼손:
 * - 오른손(주 손)에 방패를 들면 자동으로 왼손으로 옮김 (왼손에 있던 것은 오른손으로)
 * - 왼손에 방패가 있으면 우클릭(누르고 있기) = 막기. 짧게 톡 누르면 오른손 무기의 우클릭 기술
 * - 막는 중에 Shift = 방패의 속성 기술
 */
public final class ShieldHand {
	private ShieldHand() {}

	/** 오른손 무기의 기술을 직접 부를 때 '왼손 방패면 넘기기'를 건너뜀 */
	static boolean bypass;
	/** 이 틱 이하로 짧게 눌렀다 떼면 오른손 기술 */
	public static final int TAP = 5;

	public static boolean isShield(ItemStack s) {
		return (s.getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.SHIELD) || (s.getItem() instanceof TrainingWeaponItem t && t.type() == WeaponType.SHIELD);
	}

	/** 오른손 무기 use 첫머리: 왼손에 방패가 있으면 우클릭을 방패(막기)에 넘김 */
	public static boolean passToShield(Player user, InteractionHand hand) {
		return !bypass && hand == InteractionHand.MAIN_HAND && !user.isShiftKeyDown() && isShield(user.getOffhandItem());
	}

	/** 방패를 짧게 눌렀다 뗐으면 오른손 무기의 우클릭 기술 */
	public static void released(ItemStack shield, Level level, LivingEntity entity, int used) {
		if (!(entity instanceof ServerPlayer p) || used > TAP) return;
		if (p.getOffhandItem() != shield) return;
		ItemStack main = p.getMainHandItem();
		if (main.isEmpty() || isShield(main) || p.getCooldowns().isOnCooldown(main)) return;
		if (!(main.getItem() instanceof ElementalWeaponItem) && !(main.getItem() instanceof TrainingWeaponItem)) return;
		bypass = true;
		try { main.getItem().use(level, p, InteractionHand.MAIN_HAND); }
		finally { bypass = false; }
	}

	/** 막는 중 Shift → 방패 속성 기술 (한 번) */
	public static void blockingTick(ItemStack shield, Level level, LivingEntity entity, Element element) {
		if (element == null || !(entity instanceof ServerPlayer p) || !p.isShiftKeyDown() || !(level instanceof ServerLevel server)) return;
		if (p.getCooldowns().isOnCooldown(shield)) return;
		com.elementalweapons.spell.ElementSkills.cast(WeaponType.SHIELD, element, server, p);
		p.getCooldowns().addCooldown(shield, 160);
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				ItemStack main = p.getMainHandItem();
				if (!isShield(main) || p.isSpectator()) continue;
				ItemStack off = p.getOffhandItem();
				p.setItemInHand(InteractionHand.OFF_HAND, main);
				p.setItemInHand(InteractionHand.MAIN_HAND, off);
				p.sendOverlayMessage(Component.literal("🛡 방패는 왼손에 들어요 — 우클릭을 누르고 있으면 막기").withStyle(ChatFormatting.AQUA));
			}
		});
	}
}
