package com.elementalweapons.mob;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.item.Element;

import static com.elementalweapons.mob.MobDef.Kind.*;

/** 일반 몹 21종 (속성별 3종) + 동물 2종 + 원소족 상인 등록 */
public final class ModMobs {
	private ModMobs() {}

	public static final List<MobDef> HOSTILE = List.of(
			new MobDef("spark_wisp", "스파크 정령", Element.ELECTRIC, FLYING, 22, 4, 0.30, 0.8F, 1.2F, 1.0F, "thunder_plateau"),
			new MobDef("magma_brute", "용암 거한", Element.FIRE, MELEE, 40, 7, 0.24, 1.2F, 2.2F, 1.2F, "volcanic_plains"),
			new MobDef("tide_spirit", "물의 정령", Element.WATER, RANGED, 26, 4, 0.26, 0.8F, 1.9F, 1.0F, "azure_forest"),
			new MobDef("thorn_beast", "가시 덩굴괴물", Element.GRASS, MELEE, 34, 5, 0.27, 1.0F, 1.6F, 1.0F, "blossom_forest"),
			new MobDef("gale_hawk", "질풍 매", Element.WIND, FLYING, 20, 5, 0.32, 1.0F, 0.9F, 1.0F, "gale_highlands"),
			new MobDef("shadow_stalker", "그림자 추적자", Element.DARK, STALKER, 30, 6, 0.30, 0.7F, 2.2F, 1.0F, "shadow_woods"),
			new MobDef("light_sentinel", "빛의 파수꾼", Element.LIGHT, RANGED, 30, 5, 0.25, 0.8F, 2.0F, 1.0F, "radiant_plains"),
			// ---- 속성별 추가 몹 (속성마다 2종씩) ----
			new MobDef("volt_hound", "번개 사냥개", Element.ELECTRIC, CHARGER, 26, 5, 0.33, 0.9F, 1.1F, 1.0F, "thunder_plateau"),
			new MobDef("storm_caller", "폭풍 주술사", Element.ELECTRIC, CASTER, 24, 6, 0.25, 0.7F, 2.0F, 1.0F, "thunder_plateau"),
			new MobDef("cinder_imp", "불씨 도깨비", Element.FIRE, MELEE, 16, 4, 0.36, 0.6F, 1.1F, 1.0F, "volcanic_plains"),
			new MobDef("ember_bat", "잿불 박쥐", Element.FIRE, FLYING, 18, 4, 0.32, 0.9F, 0.8F, 1.0F, "volcanic_plains"),
			new MobDef("reef_crab", "산호 집게", Element.WATER, SLAMMER, 44, 6, 0.22, 1.3F, 1.0F, 1.0F, "azure_forest"),
			new MobDef("tide_knight", "해류 기사", Element.WATER, CHARGER, 34, 6, 0.28, 0.8F, 2.1F, 1.0F, "azure_forest"),
			new MobDef("spore_shroom", "포자 버섯", Element.GRASS, CASTER, 22, 5, 0.24, 0.8F, 1.3F, 1.0F, "blossom_forest"),
			new MobDef("elder_treant", "고목 수호자", Element.GRASS, SLAMMER, 60, 8, 0.2, 1.3F, 2.8F, 1.3F, "blossom_forest"),
			new MobDef("storm_harpy", "바람 하피", Element.WIND, RANGED, 24, 5, 0.3, 0.8F, 1.9F, 1.0F, "gale_highlands"),
			new MobDef("zephyr_wolf", "질풍 늑대", Element.WIND, CHARGER, 26, 5, 0.35, 0.9F, 1.1F, 1.0F, "gale_highlands"),
			new MobDef("void_bat", "공허 박쥐", Element.DARK, FLYING, 20, 5, 0.32, 0.9F, 0.8F, 1.0F, "shadow_woods"),
			new MobDef("bone_knight", "망령 기사", Element.DARK, SLAMMER, 42, 7, 0.24, 0.8F, 2.2F, 1.0F, "shadow_woods"),
			new MobDef("prism_golem", "프리즘 골렘", Element.LIGHT, SLAMMER, 56, 7, 0.21, 1.3F, 2.7F, 1.3F, "radiant_plains"),
			new MobDef("seraph_wisp", "천상 정령", Element.LIGHT, CASTER, 24, 6, 0.26, 0.8F, 1.8F, 1.0F, "radiant_plains"));

	/** 크로노스에만 사는 시간의 몬스터 */
	public static final List<MobDef> TIME = List.of(
			new MobDef("clock_soldier", "태엽 병정", Element.LIGHT, CHARGER, 70, 9, 0.29, 0.8F, 2.2F, 1.0F, ""),
			new MobDef("gear_drone", "톱니 정찰기", Element.ELECTRIC, FLYING, 48, 8, 0.32, 1.0F, 1.0F, 1.0F, ""),
			new MobDef("time_wraith", "시간의 망령", Element.DARK, CASTER, 60, 10, 0.26, 0.8F, 2.1F, 1.0F, ""));

	/** 토포스에만 사는 몬스터 (0 관측안, 1 접힌 추적자, 2 공허 거신) */
	public static final List<MobDef> SPACE = List.of(
			new MobDef("prism_eye", "관측안", Element.LIGHT, FLYING, 70, 12, 0.32, 1.1F, 1.4F, 1.0F, ""),
			new MobDef("fold_stalker", "접힌 추적자", Element.LIGHT, CHARGER, 92, 12, 0.31, 0.8F, 2.2F, 1.0F, ""),
			new MobDef("void_colossus", "공허 거신", Element.LIGHT, SLAMMER, 130, 14, 0.23, 1.5F, 2.6F, 1.15F, ""));

	/** 용의 무덤에만 사는 몬스터 (0 뼈 비룡, 1 비늘 파수병, 2 무덤 지룡) */
	public static final List<MobDef> DRAGON = List.of(
			new MobDef("bone_drake", "뼈 비룡", Element.FIRE, FLYING, 66, 11, 0.32, 1.3F, 1.1F, 1.0F, ""),
			new MobDef("scale_guard", "비늘 파수병", Element.FIRE, CHARGER, 90, 11, 0.29, 0.8F, 2.2F, 1.0F, ""),
			new MobDef("grave_wyrm", "무덤 지룡", Element.FIRE, SLAMMER, 120, 13, 0.23, 1.5F, 1.6F, 1.2F, ""));

	/** 속성별 몹 id 목록 */
	public static java.util.List<String> idsFor(Element e) {
		java.util.List<String> r = new java.util.ArrayList<>();
		for (MobDef d : HOSTILE) if (d.element() == e) r.add(d.id());
		return r;
	}
	/** 같은 속성의 몹 중 무작위 하나 (원래 몹이 가장 자주 나옴) */
	public static EntityType<ElementalMob> sameElement(String id, net.minecraft.util.RandomSource r) {
		Element e = null;
		for (MobDef d : HOSTILE) if (d.id().equals(id)) e = d.element();
		if (e == null || r.nextInt(5) < 2) return MOBS.get(id);
		java.util.List<String> ids = idsFor(e);
		return MOBS.get(ids.get(r.nextInt(ids.size())));
	}

	public static final Map<String, EntityType<ElementalMob>> MOBS = new LinkedHashMap<>();
	public static EntityType<ElementalCreature> FLUFFLE;
	public static EntityType<ElementalCreature> HORNED_DEER;
	public static EntityType<ElementalMerchant> MERCHANT;
	public static EntityType<FateSage> SAGE;
	public static EntityType<Shopkeepers.Blacksmith> BLACKSMITH;
	public static EntityType<Shopkeepers.Enchanter> ENCHANTER;
	public static EntityType<Shopkeepers.Instructor> INSTRUCTOR;
	public static EntityType<com.elementalweapons.spell.HeavenVisual> HEAVEN_GATE, ARCHANGEL;
	public static EntityType<com.elementalweapons.spell.GrandVisual> GRAND;
	public static EntityType<Shopkeepers.Alchemist> ALCHEMIST;
	public static EntityType<SkyDragon> SKY_DRAGON;

	public static Item ELEMENTAL_MEAT, COOKED_ELEMENTAL_MEAT, FLUFF;

	private static <T extends Mob> EntityType<T> register(String id, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, ElementalWeaponsMod.id(id));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static Item item(String id, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ElementalWeaponsMod.id(id));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(props.setId(key)));
	}

	public static void initialize() {
		List<MobDef> all = new java.util.ArrayList<>(HOSTILE); all.addAll(TIME); all.addAll(DRAGON); all.addAll(SPACE);
		for (MobDef d : all) {
			EntityType<ElementalMob> type = register(d.id(), FabricEntityType.Builder.<ElementalMob>createMob(ElementalMob::new, MobCategory.MONSTER,
					mob -> mob.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules)
							.defaultAttributes(() -> ElementalMob.attributes(d)))
					.sized(d.width(), d.height()).clientTrackingRange(8));
			ElementalMob.DEFS.put(type, d);
			MOBS.put(d.id(), type);
		}
		FLUFFLE = register("fluffle", FabricEntityType.Builder.<ElementalCreature>createMob(ElementalCreature::new, MobCategory.CREATURE,
				mob -> mob.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules)
						.defaultAttributes(() -> ElementalCreature.attributes(8, 0.25)))
				.sized(0.8F, 0.8F).clientTrackingRange(8));
		HORNED_DEER = register("horned_deer", FabricEntityType.Builder.<ElementalCreature>createMob(ElementalCreature::new, MobCategory.CREATURE,
				mob -> mob.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules)
						.defaultAttributes(() -> ElementalCreature.attributes(14, 0.28)))
				.sized(1.0F, 1.6F).clientTrackingRange(10));
		MERCHANT = register("elemental_merchant", FabricEntityType.Builder.<ElementalMerchant>createMob(ElementalMerchant::new, MobCategory.CREATURE,
				mob -> mob.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules)
						.defaultAttributes(ElementalMerchant::attributes))
				.sized(0.6F, 1.95F).clientTrackingRange(10));

		SAGE = register("fate_sage", FabricEntityType.Builder.<FateSage>createMob(FateSage::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(FateSage::attributes))
				.sized(0.7F, 2.1F).clientTrackingRange(10));

		BLACKSMITH = register("blacksmith", FabricEntityType.Builder.<Shopkeepers.Blacksmith>createMob(Shopkeepers.Blacksmith::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(ElementalMerchant::attributes)).sized(0.7F, 2.0F).clientTrackingRange(10));
		ENCHANTER = register("enchanter", FabricEntityType.Builder.<Shopkeepers.Enchanter>createMob(Shopkeepers.Enchanter::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(ElementalMerchant::attributes)).sized(0.6F, 2.1F).clientTrackingRange(10));
		HEAVEN_GATE = register("heaven_gate", FabricEntityType.Builder.<com.elementalweapons.spell.HeavenVisual>createMob(com.elementalweapons.spell.HeavenVisual::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(com.elementalweapons.spell.HeavenVisual::attributes)).sized(1F, 1F).clientTrackingRange(16).updateInterval(1).noSave().fireImmune());
		ARCHANGEL = register("archangel", FabricEntityType.Builder.<com.elementalweapons.spell.HeavenVisual>createMob(com.elementalweapons.spell.HeavenVisual::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(com.elementalweapons.spell.HeavenVisual::attributes)).sized(1F, 1F).clientTrackingRange(16).updateInterval(1).noSave().fireImmune());
		GRAND = register("grand_visual", FabricEntityType.Builder.<com.elementalweapons.spell.GrandVisual>createMob(com.elementalweapons.spell.GrandVisual::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(com.elementalweapons.spell.HeavenVisual::attributes)).sized(1F, 1F).clientTrackingRange(16).updateInterval(1).noSave().fireImmune());
		INSTRUCTOR = register("job_instructor", FabricEntityType.Builder.<Shopkeepers.Instructor>createMob(Shopkeepers.Instructor::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(ElementalMerchant::attributes)).sized(0.6F, 2.1F).clientTrackingRange(10));
		ALCHEMIST = register("alchemist", FabricEntityType.Builder.<Shopkeepers.Alchemist>createMob(Shopkeepers.Alchemist::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(ElementalMerchant::attributes)).sized(0.6F, 1.95F).clientTrackingRange(10));
		SKY_DRAGON = register("sky_dragon", FabricEntityType.Builder.<SkyDragon>createMob(SkyDragon::new, MobCategory.MISC,
				mob -> mob.defaultAttributes(SkyDragon::attributes)).sized(2.6F, 2.4F).clientTrackingRange(16));

		ELEMENTAL_MEAT = item("elemental_meat", new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
		COOKED_ELEMENTAL_MEAT = item("cooked_elemental_meat", new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build()));
		FLUFF = item("fluff", new Item.Properties());
	}
}
