// 자동 생성 파일 (tools/bossgen/mobs3.py)
package com.elementalweapons.client.boss;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.client.boss.gen.VoltHoundModel;
import com.elementalweapons.client.boss.gen.StormCallerModel;
import com.elementalweapons.client.boss.gen.CinderImpModel;
import com.elementalweapons.client.boss.gen.EmberBatModel;
import com.elementalweapons.client.boss.gen.ReefCrabModel;
import com.elementalweapons.client.boss.gen.TideKnightModel;
import com.elementalweapons.client.boss.gen.SporeShroomModel;
import com.elementalweapons.client.boss.gen.ElderTreantModel;
import com.elementalweapons.client.boss.gen.StormHarpyModel;
import com.elementalweapons.client.boss.gen.ZephyrWolfModel;
import com.elementalweapons.client.boss.gen.VoidBatModel;
import com.elementalweapons.client.boss.gen.BoneKnightModel;
import com.elementalweapons.client.boss.gen.PrismGolemModel;
import com.elementalweapons.client.boss.gen.SeraphWispModel;

public final class GeneratedMobModels3 {
	private GeneratedMobModels3() {}

	public static void register() {
		ModelLayerLocation layer;
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("volt_hound"), "main");
		ModelLayerRegistry.registerModelLayer(layer, VoltHoundModel::createBodyLayer);
		final ModelLayerLocation l_volt_hound = layer;
		EntityRenderers.register(ModMobs.MOBS.get("volt_hound"), ctx -> new GenericBossRenderer<>(ctx, l_volt_hound, VoltHoundModel::new, "volt_hound", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("storm_caller"), "main");
		ModelLayerRegistry.registerModelLayer(layer, StormCallerModel::createBodyLayer);
		final ModelLayerLocation l_storm_caller = layer;
		EntityRenderers.register(ModMobs.MOBS.get("storm_caller"), ctx -> new GenericBossRenderer<>(ctx, l_storm_caller, StormCallerModel::new, "storm_caller", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("cinder_imp"), "main");
		ModelLayerRegistry.registerModelLayer(layer, CinderImpModel::createBodyLayer);
		final ModelLayerLocation l_cinder_imp = layer;
		EntityRenderers.register(ModMobs.MOBS.get("cinder_imp"), ctx -> new GenericBossRenderer<>(ctx, l_cinder_imp, CinderImpModel::new, "cinder_imp", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("ember_bat"), "main");
		ModelLayerRegistry.registerModelLayer(layer, EmberBatModel::createBodyLayer);
		final ModelLayerLocation l_ember_bat = layer;
		EntityRenderers.register(ModMobs.MOBS.get("ember_bat"), ctx -> new GenericBossRenderer<>(ctx, l_ember_bat, EmberBatModel::new, "ember_bat", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("reef_crab"), "main");
		ModelLayerRegistry.registerModelLayer(layer, ReefCrabModel::createBodyLayer);
		final ModelLayerLocation l_reef_crab = layer;
		EntityRenderers.register(ModMobs.MOBS.get("reef_crab"), ctx -> new GenericBossRenderer<>(ctx, l_reef_crab, ReefCrabModel::new, "reef_crab", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("tide_knight"), "main");
		ModelLayerRegistry.registerModelLayer(layer, TideKnightModel::createBodyLayer);
		final ModelLayerLocation l_tide_knight = layer;
		EntityRenderers.register(ModMobs.MOBS.get("tide_knight"), ctx -> new GenericBossRenderer<>(ctx, l_tide_knight, TideKnightModel::new, "tide_knight", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("spore_shroom"), "main");
		ModelLayerRegistry.registerModelLayer(layer, SporeShroomModel::createBodyLayer);
		final ModelLayerLocation l_spore_shroom = layer;
		EntityRenderers.register(ModMobs.MOBS.get("spore_shroom"), ctx -> new GenericBossRenderer<>(ctx, l_spore_shroom, SporeShroomModel::new, "spore_shroom", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("elder_treant"), "main");
		ModelLayerRegistry.registerModelLayer(layer, ElderTreantModel::createBodyLayer);
		final ModelLayerLocation l_elder_treant = layer;
		EntityRenderers.register(ModMobs.MOBS.get("elder_treant"), ctx -> new GenericBossRenderer<>(ctx, l_elder_treant, ElderTreantModel::new, "elder_treant", 0.65F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("storm_harpy"), "main");
		ModelLayerRegistry.registerModelLayer(layer, StormHarpyModel::createBodyLayer);
		final ModelLayerLocation l_storm_harpy = layer;
		EntityRenderers.register(ModMobs.MOBS.get("storm_harpy"), ctx -> new GenericBossRenderer<>(ctx, l_storm_harpy, StormHarpyModel::new, "storm_harpy", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("zephyr_wolf"), "main");
		ModelLayerRegistry.registerModelLayer(layer, ZephyrWolfModel::createBodyLayer);
		final ModelLayerLocation l_zephyr_wolf = layer;
		EntityRenderers.register(ModMobs.MOBS.get("zephyr_wolf"), ctx -> new GenericBossRenderer<>(ctx, l_zephyr_wolf, ZephyrWolfModel::new, "zephyr_wolf", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("void_bat"), "main");
		ModelLayerRegistry.registerModelLayer(layer, VoidBatModel::createBodyLayer);
		final ModelLayerLocation l_void_bat = layer;
		EntityRenderers.register(ModMobs.MOBS.get("void_bat"), ctx -> new GenericBossRenderer<>(ctx, l_void_bat, VoidBatModel::new, "void_bat", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("bone_knight"), "main");
		ModelLayerRegistry.registerModelLayer(layer, BoneKnightModel::createBodyLayer);
		final ModelLayerLocation l_bone_knight = layer;
		EntityRenderers.register(ModMobs.MOBS.get("bone_knight"), ctx -> new GenericBossRenderer<>(ctx, l_bone_knight, BoneKnightModel::new, "bone_knight", 0.5F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("prism_golem"), "main");
		ModelLayerRegistry.registerModelLayer(layer, PrismGolemModel::createBodyLayer);
		final ModelLayerLocation l_prism_golem = layer;
		EntityRenderers.register(ModMobs.MOBS.get("prism_golem"), ctx -> new GenericBossRenderer<>(ctx, l_prism_golem, PrismGolemModel::new, "prism_golem", 0.65F, 0.5F));
		layer = new ModelLayerLocation(ElementalWeaponsMod.id("seraph_wisp"), "main");
		ModelLayerRegistry.registerModelLayer(layer, SeraphWispModel::createBodyLayer);
		final ModelLayerLocation l_seraph_wisp = layer;
		EntityRenderers.register(ModMobs.MOBS.get("seraph_wisp"), ctx -> new GenericBossRenderer<>(ctx, l_seraph_wisp, SeraphWispModel::new, "seraph_wisp", 0.5F, 0.5F));
	}
}
