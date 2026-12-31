package com.elementalweapons.item;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.ModEntities;

public class ModItems {

	// ===== 무기 재질 (모든 원소 무기 공통) =====
	public static final ToolMaterial ELEMENTAL_MATERIAL = new ToolMaterial(
			BlockTags.INCORRECT_FOR_DIAMOND_TOOL, // 다이아 도구급
			2000,  // 내구도 (다이아 = 1561)
			8.0F,  // 채굴 속도
			4.0F,  // 추가 공격력 (다이아 = 3.0)
			15,    // 마법부여 잘 붙는 정도
			ItemTags.DIAMOND_TOOL_MATERIALS // 다이아몬드로 수리
	);

	/** WEAPONS.get(속성).get(종류) 로 꺼내 쓰세요 */
	public static final Map<Element, Map<WeaponType, Item>> WEAPONS = new EnumMap<>(Element.class);

	public static final ResourceKey<CreativeModeTab> TAB_KEY =
			ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), ElementalWeaponsMod.id("weapons"));

	/** 시간술사의 무기: 속성이 없어 한 자루뿐 */
	public static final Item CLOCKHAND = register(key("chronos_clockhand"), p -> new ElementalWeaponItem(p, Element.LIGHT, WeaponType.CLOCK),
			swing(WeaponType.CLOCK, stats(WeaponType.CLOCK, new Item.Properties().rarity(Rarity.EPIC).fireResistant()))
					.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE));

	/** 용제의 무기: 속성이 없어 한 자루뿐 */
	public static final Item DRAGONFANG = register(key("dragon_fangblade"), p -> new ElementalWeaponItem(p, Element.LIGHT, WeaponType.FANG),
			swing(WeaponType.FANG, stats(WeaponType.FANG, new Item.Properties().rarity(Rarity.EPIC).fireResistant()))
					.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE));

	/** 공간술사의 무기: 속성이 없어 한 자루뿐 */
	public static final Item TOPOS = register(key("topos_tesseract"), p -> new ElementalWeaponItem(p, Element.LIGHT, WeaponType.TESSERACT),
			swing(WeaponType.TESSERACT, stats(WeaponType.TESSERACT, new Item.Properties().rarity(Rarity.EPIC).fireResistant()))
					.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE));

	/** 시공술사의 무기: 속성이 없어 한 자루뿐 */
	public static final Item AEON_KEY = register(key("aeon_key"), p -> new ElementalWeaponItem(p, Element.LIGHT, WeaponType.KEY),
			swing(WeaponType.KEY, stats(WeaponType.KEY, new Item.Properties().rarity(Rarity.EPIC).fireResistant()))
					.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE));

	static {
		// 7속성 x 4종류 = 28개 자동 등록 (아이디 예: fire_greatsword)
		for (Element element : Element.values()) {
			Map<WeaponType, Item> byType = new EnumMap<>(WeaponType.class);
			for (WeaponType type : WeaponType.values()) {
				if (type == WeaponType.CLOCK) { byType.put(type, CLOCKHAND); continue; }
				if (type == WeaponType.FANG) { byType.put(type, DRAGONFANG); continue; }
				if (type == WeaponType.TESSERACT) { byType.put(type, TOPOS); continue; }
				if (type == WeaponType.KEY) { byType.put(type, AEON_KEY); continue; }
				Item.Properties props = swing(type, stats(type, new Item.Properties().rarity(Rarity.EPIC).fireResistant()))
						.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE);   // 내구도 무한
				Item item = register(key(element.id + "_" + type.id),
						p -> new ElementalWeaponItem(p, element, type), props);
				byType.put(type, item);
			}
			WEAPONS.put(element, byType);
		}
	}

	/** 나무 무기 (종류 → 아이템) */
	public static final Map<WeaponType, Item> WOODEN = new EnumMap<>(WeaponType.class);

	static {
		for (WeaponType type : WeaponType.values()) {
			if (type.plain()) continue;
			Item.Properties props = swing(type, woodStats(type, new Item.Properties()))
					.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE);
			WOODEN.put(type, register(key("wooden_" + type.id), p -> new TrainingWeaponItem(p, type), props));
		}
	}

	/** 공격 동작 길이(틱): 무거운 무기일수록 길고 묵직하게 */
	static Item.Properties swing(WeaponType type, Item.Properties props) {
		int d = switch (type) {
			case DAGGER -> 7; case SWORD -> 10; case GREATSWORD -> 14; case HAMMER -> 15; case SCYTHE -> 13;
			case STAFF -> 11; case BOOK -> 11; case BOW -> 9; case SPEAR -> 9; case KATANA -> 8; case GAUNTLET -> 7; case GUN -> 7; case CLOCK -> 11; case FANG -> 10; case TESSERACT -> 10; case KEY -> 10; default -> 0;
		};
		if (d == 0) return props;
		return props.component(net.minecraft.core.component.DataComponents.ATTACK_ANIMATION,
				new net.minecraft.world.item.component.SwingAnimation(net.minecraft.world.item.SwingAnimationType.WHACK, d));
	}

	private static Item.Properties woodStats(WeaponType type, Item.Properties props) {
		var W = net.minecraft.world.item.ToolMaterial.WOOD;
		return switch (type) {
			case DAGGER -> props.sword(W, 2.0F, -1.3F);
			case SWORD -> props.sword(W, 3.0F, -2.4F);
			case GREATSWORD -> props.sword(W, 5.0F, -3.0F);
			case HAMMER -> props.sword(W, 6.0F, -3.3F);
			case SCYTHE -> props.sword(W, 5.0F, -2.5F);
			case SPEAR -> props.sword(W, 3.5F, -2.2F);
			case KATANA -> props.sword(W, 3.0F, -2.1F);
			case GAUNTLET -> props.sword(W, 1.5F, -1.1F);
			case SHIELD -> props.durability(300).component(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS,
					new net.minecraft.world.item.component.BlocksAttacks(0.25F, 1.0F,
							java.util.List.of(new net.minecraft.world.item.component.BlocksAttacks.DamageReduction(90.0F, java.util.Optional.empty(), 0.0F, 1.0F)),
							new net.minecraft.world.item.component.BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
							java.util.Optional.empty(), java.util.Optional.of(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK), java.util.Optional.of(net.minecraft.sounds.SoundEvents.SHIELD_BREAK)));
			default -> props.stacksTo(1);
		};
	}

	// ===== 보스 관련 아이템 =====
	/** 뇌신의 핵: 볼트라 처치 보상. 전기 속성 무기 제작 재료 */
	public static final Item VOLTRA_CORE = register(key("voltra_core"), Item::new,
			new Item.Properties().rarity(Rarity.EPIC).fireResistant());
	/** 뇌신의 소환석: 우클릭하면 볼트라 소환 */
	public static final Item VOLTRA_SUMMON = register(key("voltra_summon"),
			p -> new BossSummonItem(p, () -> ModEntities.VOLTRA),
			new Item.Properties().rarity(Rarity.EPIC).stacksTo(16));

	/** 원소 정수: 혼합 속성/최종 보스 보상. 무기 강화 재료 */
	public static final Item ELEMENT_ESSENCE = register(key("element_essence"), Item::new,
			new Item.Properties().rarity(Rarity.EPIC).fireResistant());

	/** 강화석: 무기 강화 기본 재료 (몹·보스·상인·천상의 종) */
	public static final Item ENHANCE_STONE = register(key("enhance_stone"), Item::new, new Item.Properties().rarity(Rarity.RARE));
	/** 천상의 가호석: 강화 실패 때 단계가 내려가지 않게 지켜 줌 */
	public static final Item BLESS_STONE = register(key("bless_stone"), Item::new, new Item.Properties().rarity(Rarity.EPIC).fireResistant());

	/** 보스별 핵 / 소환석 (아이디 → 아이템). 볼트라는 위의 VOLTRA_CORE / VOLTRA_SUMMON */
	public static final Map<String, Item> BOSS_CORES = new java.util.LinkedHashMap<>();
	public static final Map<String, Item> BOSS_SUMMONS = new java.util.LinkedHashMap<>();

	static {
		for (com.elementalweapons.boss.BossDef def : com.elementalweapons.boss.BossDefs.ALL.values()) {
			String id = def.id;
			BOSS_CORES.put(id, register(key(id + "_core"), Item::new,
					new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
			BOSS_SUMMONS.put(id, register(key(id + "_summon"),
					p -> new BossSummonItem(p, () -> ModEntities.BOSSES.get(id)),
					new Item.Properties().rarity(Rarity.EPIC).stacksTo(16)));
		}
	}

	/** 무기 종류별 능력치 (공격력, 공격 속도) */
	private static Item.Properties stats(WeaponType type, Item.Properties props) {
		return switch (type) {
			case DAGGER -> props.sword(ELEMENTAL_MATERIAL, 3.0F, -1.2F);     // 빠르고 급소·출혈로 몰아침
			case SWORD -> props.sword(ELEMENTAL_MATERIAL, 3.0F, -2.4F);      // 바닐라 검과 같은 비율
			case GREATSWORD -> props.sword(ELEMENTAL_MATERIAL, 7.0F, -3.0F); // 강하지만 느림
			case STAFF -> props.stacksTo(1);                                  // 마법 전용
			case BOOK -> props.stacksTo(1);                                   // 지원 마법
			case SCYTHE -> props.sword(ELEMENTAL_MATERIAL, 7.5F, -2.5F);     // 넓게 베는 낫 (휘두를 때마다 앞쪽 반원을 함께 벰)
			case BOW -> props.stacksTo(1);                                    // 원거리 (당겨서 발사)
			case KATANA -> props.sword(ELEMENTAL_MATERIAL, 4.0F, -2.0F);     // 빠르고 날카로운 외날 곡도 (사무라이: 거둔 칼을 뽑으며 일섬)
			case GAUNTLET -> props.sword(ELEMENTAL_MATERIAL, 2.5F, -1.1F);   // 가장 빠른 맨손 연타 (격투가: 때릴수록 투기가 쌓임)
			case GUN -> props.stacksTo(1);                                    // 원거리 (좌클릭마다 한 발, 여섯 발마다 장전)
			case KEY -> props.sword(ELEMENTAL_MATERIAL, 8.0F, -2.3F).delayedHolderComponent(net.minecraft.core.component.DataComponents.DAMAGE_TYPE, net.minecraft.world.damagesource.DamageTypes.MAGIC);   // 시공을 여는 열쇠검 (시공술사: 베는 것도 마법으로 판정)
			case TESSERACT -> props.sword(ELEMENTAL_MATERIAL, 6.0F, -2.4F).delayedHolderComponent(net.minecraft.core.component.DataComponents.DAMAGE_TYPE, net.minecraft.world.damagesource.DamageTypes.MAGIC);  // 허공을 가르는 지팡이 (공간술사: 피해는 대부분 멀리서 나감)
			case FANG -> props.sword(ELEMENTAL_MATERIAL, 7.0F, -2.3F);       // 묵직하고 빠른 용의 송곳니 (용제: 세 줄기 발톱으로 벰)
			case CLOCK -> props.stacksTo(1).delayedHolderComponent(net.minecraft.core.component.DataComponents.DAMAGE_TYPE, net.minecraft.world.damagesource.DamageTypes.MAGIC);                                  // 시간 마법 전용
			case SPEAR -> props.sword(ELEMENTAL_MATERIAL, 5.0F, -2.1F);      // 빠르고 길게 찌르는 창 (기동전사: 달릴수록 강해짐)
			case HAMMER -> props.sword(ELEMENTAL_MATERIAL, 9.0F, -3.3F);     // 가장 강하고 가장 느림
			case SHIELD -> props.durability(3000).component(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS,
					new net.minecraft.world.item.component.BlocksAttacks(0.1F, 1.0F,
							java.util.List.of(new net.minecraft.world.item.component.BlocksAttacks.DamageReduction(120.0F, java.util.Optional.empty(), 0.0F, 1.0F)),
							new net.minecraft.world.item.component.BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
							java.util.Optional.empty(),
							java.util.Optional.of(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK),
							java.util.Optional.of(net.minecraft.sounds.SoundEvents.SHIELD_BREAK)));
		};
	}

	public static Item get(Element element, WeaponType type) {
		return WEAPONS.get(element).get(type);
	}

	private static ResourceKey<Item> key(String name) {
		return ResourceKey.create(Registries.ITEM, ElementalWeaponsMod.id(name));
	}

	public static Item register(ResourceKey<Item> itemKey, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
		Item item = itemFactory.apply(settings.setId(itemKey));
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		return item;
	}

	public static void initialize() {
		// 전용 크리에이티브 탭 "원소 무기"
		CreativeModeTab tab = FabricCreativeModeTab.builder()
				.icon(() -> new ItemStack(get(Element.LIGHT, WeaponType.STAFF)))
				.title(Component.translatable("itemGroup.elementalweapons.weapons"))
				.displayItems((params, output) -> {
					output.accept(VOLTRA_SUMMON);
					for (Item it : BOSS_SUMMONS.values()) output.accept(it);
					output.accept(VOLTRA_CORE);
					for (Item it : BOSS_CORES.values()) output.accept(it);
					output.accept(ELEMENT_ESSENCE);
					output.accept(ENHANCE_STONE);
					output.accept(BLESS_STONE);
					for (int i = 0; i < 7; i++) { output.accept(TownGoods.mineral(i)); output.accept(TownGoods.food(i)); }
					for (int i = 0; i < 8; i++) output.accept(Trinkets.get(i));
					for (Item it : WOODEN.values()) output.accept(it);
					output.accept(com.elementalweapons.rift.RiftItems.RIFT_KEY);
					for (Element element : Element.values()) {
						for (WeaponType type : WeaponType.values()) {
							if (!type.plain()) output.accept(get(element, type));
						}
					}
					output.accept(CLOCKHAND);
					output.accept(DRAGONFANG);
					output.accept(TOPOS);
					output.accept(AEON_KEY);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_KEY, tab);
	}
}
