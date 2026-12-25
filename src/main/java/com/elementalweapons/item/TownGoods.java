package com.elementalweapons.item;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import com.elementalweapons.ElementalWeaponsMod;

/** 마을 특산품: 마을 광산에서만 나는 광물 일곱 가지와, 장인이 그것으로 만들어 파는 음식 일곱 가지 (순서는 지역 번호) */
public final class TownGoods {
	private TownGoods() {}

	public static final String[] MINERAL_ID = {"worldtree_amber", "abyssal_pearl", "fulgurite", "windstone", "flamestone", "sunstone", "soulstone"};
	public static final String[] MINERAL_KO = {"세계수 호박", "심해 진주", "낙뢰석", "바람 깃돌", "화염석", "태양석", "영혼석"};
	public static final String[] FOOD_ID = {"worldtree_honey", "mermaid_tea", "thunder_candy", "cloud_candy", "lava_skewer", "sun_bread", "soul_wine"};
	private static final Item[] MINERAL = new Item[7], FOOD = new Item[7];

	public static Item mineral(int rg) { return MINERAL[rg]; }
	public static Item food(int rg) { return FOOD[rg]; }

	private static MobEffectInstance fx(Holder<MobEffect> e, int sec, int amp) { return new MobEffectInstance(e, sec * 20, amp); }

	private static List<MobEffectInstance> effects(int rg) {
		return switch (rg) {
			case 0 -> List.of(fx(MobEffects.REGENERATION, 20, 1), fx(MobEffects.ABSORPTION, 180, 1));
			case 1 -> List.of(fx(MobEffects.WATER_BREATHING, 480, 0), fx(MobEffects.DOLPHINS_GRACE, 300, 0), fx(MobEffects.NIGHT_VISION, 480, 0));
			case 2 -> List.of(fx(MobEffects.SPEED, 240, 1), fx(MobEffects.HASTE, 300, 1));
			case 3 -> List.of(fx(MobEffects.JUMP_BOOST, 240, 2), fx(MobEffects.SLOW_FALLING, 240, 0), fx(MobEffects.SPEED, 240, 0));
			case 4 -> List.of(fx(MobEffects.FIRE_RESISTANCE, 480, 0), fx(MobEffects.STRENGTH, 180, 1));
			case 5 -> List.of(fx(MobEffects.HEALTH_BOOST, 300, 1), fx(MobEffects.RESISTANCE, 240, 0));
			default -> List.of(fx(MobEffects.INVISIBILITY, 120, 0), fx(MobEffects.NIGHT_VISION, 480, 0), fx(MobEffects.STRENGTH, 180, 0));
		};
	}

	public static void initialize() {
		int[] feed = {6, 4, 3, 3, 10, 9, 3};
		for (int i = 0; i < 7; i++) {
			MINERAL[i] = ModItems.register(key(MINERAL_ID[i]), Item::new, new Item.Properties().rarity(Rarity.RARE).component(net.minecraft.core.component.DataComponents.LORE,
					new net.minecraft.world.item.component.ItemLore(List.of(lore("이 마을 특산품 장인에게 가져가면 물건으로 바꿔 줌"), lore("6개 + 오리하르콘 주괴 2개 → " + Trinkets.KO[i])))));
			boolean drink = i == 0 || i == 1 || i == 6;
			FOOD[i] = ModItems.register(key(FOOD_ID[i]), Item::new, new Item.Properties().rarity(Rarity.RARE).stacksTo(16).food(
					new FoodProperties.Builder().nutrition(feed[i]).saturationModifier(0.8F).alwaysEdible().build(),
					(drink ? Consumables.defaultDrink() : Consumables.defaultFood()).onConsume(new ApplyStatusEffectsConsumeEffect(effects(i))).build()));
		}
	}

	private static net.minecraft.network.chat.Component lore(String s) { return net.minecraft.network.chat.Component.literal(s).withStyle(st -> st.withItalic(false).withColor(net.minecraft.ChatFormatting.GRAY)); }

	private static ResourceKey<Item> key(String id) { return ResourceKey.create(Registries.ITEM, ElementalWeaponsMod.id(id)); }
}
