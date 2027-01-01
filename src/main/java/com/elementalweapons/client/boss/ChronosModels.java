package com.elementalweapons.client.boss;

import java.util.function.Function;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRenderers;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.BossDefs;
import com.elementalweapons.boss.ModEntities;
import com.elementalweapons.client.boss.gen.*;
import com.elementalweapons.mob.ModMobs;

/** 크로노스·전설의 보스 7종과 시간·용·공간의 몬스터 (모양은 tools/bossgen/chronos.py) */
final class ChronosModels {
	private ChronosModels() {}

	static void register() {
		boss("chrono", ChronoModel::createBodyLayer, ChronoModel::new);
		boss("escapel", EscapelModel::createBodyLayer, EscapelModel::new);
		boss("valkar", ValkarModel::createBodyLayer, ValkarModel::new);   // 전설의 보스 5종 (tools/bossgen/legends.py)
		boss("ossarion", OssarionModel::createBodyLayer, OssarionModel::new);
		boss("mobius", MobiusModel::createBodyLayer, MobiusModel::new);
		boss("penrose", PenroseModel::createBodyLayer, PenroseModel::new);
		boss("aeterna", AeternaModel::createBodyLayer, AeternaModel::new);
		mob("clock_soldier", ClockSoldierModel::createBodyLayer, ClockSoldierModel::new);
		mob("gear_drone", GearDroneModel::createBodyLayer, GearDroneModel::new);
		mob("time_wraith", TimeWraithModel::createBodyLayer, TimeWraithModel::new);
		mob("bone_drake", BoneDrakeModel::createBodyLayer, BoneDrakeModel::new);   // 용의 무덤 (tools/bossgen/dragons.py)
		mob("scale_guard", ScaleGuardModel::createBodyLayer, ScaleGuardModel::new);
		mob("grave_wyrm", GraveWyrmModel::createBodyLayer, GraveWyrmModel::new);
		mob("fold_stalker", FoldStalkerModel::createBodyLayer, FoldStalkerModel::new);   // 토포스 (tools/bossgen/spacemobs.py)
		mob("prism_eye", PrismEyeModel::createBodyLayer, PrismEyeModel::new);
		mob("void_colossus", VoidColossusModel::createBodyLayer, VoidColossusModel::new);
	}
	private static ModelLayerLocation layer(String id, Supplier<LayerDefinition> body) {
		var l = new ModelLayerLocation(ElementalWeaponsMod.id(id), "main");
		ModelLayerRegistry.registerModelLayer(l, body::get);
		return l;
	}
	private static void boss(String id, Supplier<LayerDefinition> body, Function<ModelPart, GenericBossModel> f) {
		var l = layer(id, body); var d = BossDefs.ALL.get(id);
		EntityRenderers.register(ModEntities.BOSSES.get(id), ctx -> new GenericBossRenderer<>(ctx, l, f, id, d.renderScale / 2F, d.shadow));
	}
	private static void mob(String id, Supplier<LayerDefinition> body, Function<ModelPart, GenericBossModel> f) {
		var l = layer(id, body);
		EntityRenderers.register(ModMobs.MOBS.get(id), ctx -> new GenericBossRenderer<>(ctx, l, f, id, 0.5F, 0.5F));
	}
}
