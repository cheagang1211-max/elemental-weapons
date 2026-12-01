package com.elementalweapons.mixin.client;

import java.util.List;
import java.util.Map;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 팔·다리를 팔꿈치·무릎에서 나누기 위해 모형 정의 내부를 읽음 */
@Mixin(PartDefinition.class)
public interface PartDefinitionAccessor {
	@Accessor("cubes") List<CubeDefinition> elementalweapons$cubes();
	@Accessor("children") Map<String, PartDefinition> elementalweapons$children();
	@Accessor("partPose") PartPose elementalweapons$pose();
	@Invoker("<init>") static PartDefinition elementalweapons$create(List<CubeDefinition> cubes, PartPose pose) { throw new AssertionError(); }
}
