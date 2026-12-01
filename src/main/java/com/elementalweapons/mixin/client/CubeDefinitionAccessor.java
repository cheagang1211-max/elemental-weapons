package com.elementalweapons.mixin.client;

import java.util.Set;

import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.core.Direction;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CubeDefinition.class)
public interface CubeDefinitionAccessor {
	@Accessor("comment") String elementalweapons$comment();
	@Accessor("origin") Vector3fc elementalweapons$origin();
	@Accessor("dimensions") Vector3fc elementalweapons$dimensions();
	@Accessor("grow") CubeDeformation elementalweapons$grow();
	@Accessor("mirror") boolean elementalweapons$mirror();
	@Accessor("texCoord") UVPair elementalweapons$texCoord();
	@Accessor("texScale") UVPair elementalweapons$texScale();
	@Accessor("visibleFaces") Set<Direction> elementalweapons$visibleFaces();
}
