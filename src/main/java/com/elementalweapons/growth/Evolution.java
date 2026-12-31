package com.elementalweapons.growth;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.Enhancement;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.item.PlayerClass;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.skill.SkillInfo;
import com.elementalweapons.skill.SkillNet;
import com.elementalweapons.spell.Fx;

/** 10레벨 속성 진화: 7속성 중 하나를 골라 나무 무기 → 속성 무기. 무기 외형은 레벨 단계(1~4)에 따라 바뀜 */
public final class Evolution {
	private Evolution() {}

	public static final int LEVEL = 10;

	public static final AttachmentType<Integer> ELEMENT = AttachmentRegistry.<Integer>builder()
			.persistent(Codec.INT).copyOnDeath().initializer(() -> -1)
			.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
			.buildAndRegister(ElementalWeaponsMod.id("element"));

	public static int element(Player p) { Integer v = p.getAttached(ELEMENT); return v == null ? -1 : v; }

	public static boolean pending(Player p) {
		Growth g = ModGrowth.get(p);
		return g.level() >= LEVEL && element(p) < 0;
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 40 != 11) return;
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				updateTiers(p);
				if (pending(p) && server.getTickCount() % 1200 == 11)
					p.sendSystemMessage(Component.literal("✦ 속성 진화를 할 수 있습니다! [K] 성장 창 → '속성 진화'").withStyle(ChatFormatting.GOLD));
			}
		});
	}

	/** 레벨이 오르는 순간 / 직업을 고르는 순간 호출 */
	public static void check(ServerPlayer p) { if (pending(p)) SkillNet.openEvolve(p); }

	/** 10레벨 전직: 직업과 속성을 함께 정함 */
	public static void choose(ServerPlayer p, int cls, int el) {
		if (!pending(p) || el < 0 || el >= Element.values().length) return;
		if (cls <= 0 || cls >= PlayerClass.values().length) cls = ModGrowth.get(p).cls();
		if (cls <= 0) return;
		if (PlayerClass.of(cls).special()) {
			if (!com.elementalweapons.chronos.TimeLife.open(p, PlayerClass.of(cls))) { p.sendOverlayMessage(Component.literal(PlayerClass.of(cls) == PlayerClass.DRAGONLORD ? "용제는 용의 무덤의 수호룡을 쓰러뜨려야 고를 수 있습니다" : PlayerClass.of(cls) == PlayerClass.SPATIALIST ? "공간술사는 토포스의 파수자를 쓰러뜨려야 고를 수 있습니다" : PlayerClass.of(cls) == PlayerClass.AEONIST ? "시공술사는 시간술사와 공간술사 캐릭터를 하나로 합쳐야 될 수 있습니다" : "시간술사는 크로노스의 '멈춘 시계'를 되살려야 고를 수 있습니다").withStyle(ChatFormatting.RED)); return; }
			el = Element.LIGHT.ordinal();   // 속성이 없는 직업: 자리만 빌림
		}
		Element e = Element.values()[el];
		ModGrowth.set(p, ModGrowth.get(p).withClass(cls));
		PlayerClass c = PlayerClass.of(cls);
		p.setAttached(ELEMENT, el);
		// 나무 무기는 사라지고 속성 무기 지급
		var inv = p.getInventory();
		int taken = 0, carried = 0;
		// 같은 직업의 예전 속성 무기도 회수: 종류마다 가장 많이 강화한 것의 자리·강화·마법부여를 새 무기가 물려받음
		java.util.Map<WeaponType, ItemStack> old = new java.util.EnumMap<>(WeaponType.class);
		java.util.Map<WeaponType, Integer> slot = new java.util.EnumMap<>(WeaponType.class);
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack st = inv.getItem(i);
			var it = st.getItem();
			if (it instanceof TrainingWeaponItem) inv.setItem(i, ItemStack.EMPTY);
			else if (it instanceof ElementalWeaponItem w && w.type().playerClass() != c) { inv.setItem(i, ItemStack.EMPTY); taken++; }   // 예전 직업 무기 회수
			else if (it instanceof ElementalWeaponItem w) {
				ItemStack best = old.get(w.type());
				int d = best == null ? 1 : Enhancement.level(st) - Enhancement.level(best);
				if (d > 0 || d == 0 && Enhancement.fails(st) > Enhancement.fails(best)) { old.put(w.type(), st); slot.put(w.type(), i); }
				inv.setItem(i, ItemStack.EMPTY); taken++;
			}
		}
		for (ItemStack st : old.values()) if (Enhancement.level(st) > 0) carried++;
		if (taken > 0) p.sendSystemMessage(Component.literal("✦ 예전 무기 " + taken + "개를 회수했습니다." + (carried > 0 ? " (강화 단계는 새 무기로 옮겼습니다)" : "")).withStyle(ChatFormatting.GRAY));
		for (WeaponType t : WeaponType.values()) if (t.playerClass() == c) {
			ItemStack s = new ItemStack(ModItems.get(e, t));
			setTier(s, SkillInfo.tier(ModGrowth.get(p).level()));
			ItemStack from = old.get(t);
			if (from != null) {
				if (Enhancement.level(from) > 0 || Enhancement.fails(from) > 0) Enhancement.apply(s, Enhancement.level(from), Enhancement.fails(from));
				var ench = from.get(DataComponents.ENCHANTMENTS);
				if (ench != null && !ench.isEmpty()) s.set(DataComponents.ENCHANTMENTS, ench);
				var name = from.get(DataComponents.CUSTOM_NAME);
				if (name != null) s.set(DataComponents.CUSTOM_NAME, name);
				inv.setItem(slot.get(t), s);
			} else if (!inv.add(s)) p.spawnAtLocation((ServerLevel) p.level(), s);
		}
		ServerLevel l = (ServerLevel) p.level();
		ElementFx.impact(l, e, p.position(), 5);
		ElementFx.rune(l, ElementFx.color(e), p.position(), 3, 40, 6F);
		for (double y = 0; y < 8; y += 0.6) Fx.at(l, ElementFx.particle(e), p.position().add(0, y, 0));
		Fx.sound(l, p.position(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1F, 1.2F);
		p.sendSystemMessage(Component.literal("✦ 전직! " + (c.special() ? "속성에 매이지 않는 " : e.koName + " 속성의 ") + c.koName + "이(가) 되었습니다. (사용 무기: " + c.weapons + ") X·C 스킬이 열렸습니다.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		if (c.special()) { p.sendSystemMessage(Component.literal("★ 레전더리 직업 · " + Legend.STATS).withStyle(ChatFormatting.GOLD)); p.sendSystemMessage(Component.literal("★ 패시브 「" + Legend.passive(c) + "」 " + Legend.passiveText(c)).withStyle(ChatFormatting.YELLOW)); }
		Tutorial.evolved(p);
	}

	/** 운명의 현자 초기화 */
	public static void reset(ServerPlayer p) { p.setAttached(ELEMENT, -1); }

	public static void setTier(ItemStack s, int tier) {
		s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(java.util.List.of((float) tier), java.util.List.of(), java.util.List.of(), java.util.List.of()));
	}

	/** 가방 속 속성 무기의 외형 단계를 레벨에 맞춤 */
	private static void updateTiers(ServerPlayer p) {
		int tier = SkillInfo.tier(ModGrowth.get(p).level());
		var inv = p.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (!(s.getItem() instanceof ElementalWeaponItem)) continue;
			CustomModelData d = s.get(DataComponents.CUSTOM_MODEL_DATA);
			if (d == null || d.floats().isEmpty() || d.floats().get(0) != tier) setTier(s, tier);
		}
	}
}
