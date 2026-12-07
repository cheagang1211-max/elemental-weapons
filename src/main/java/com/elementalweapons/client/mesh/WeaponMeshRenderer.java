package com.elementalweapons.client.mesh;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.elementalweapons.ElementalWeaponsMod;

/** 아이템 모델 "elementalweapons:mesh" — 매끄러운 무기 메쉬를 그림 (손·바닥·인벤토리 모두) */
public final class WeaponMeshRenderer implements SpecialModelRenderer<Void> {
	public static final Identifier WHITE = ElementalWeaponsMod.id("textures/item/mesh_white.png");
	private final String mesh;

	public WeaponMeshRenderer(String mesh) { this.mesh = mesh; }

	@Override
	public void submit(Void arg, PoseStack ps, SubmitNodeCollector c, int light, int overlay, boolean foil, int outline) {
		WeaponMesh m = MeshLibrary.get(mesh);
		if (m == null) return;
		c.submitCustomGeometry(ps, RenderTypes.entityCutout(WHITE), (pose, vc) -> m.render(pose, vc, light, overlay));
	}

	@Override
	public void getExtents(Consumer<Vector3fc> out) {
		WeaponMesh m = MeshLibrary.get(mesh);
		if (m == null) { out.accept(new Vector3f(-0.5F, -0.5F, -0.5F)); out.accept(new Vector3f(0.5F, 0.5F, 0.5F)); return; }
		for (int i = 0; i < 8; i++)
			out.accept(new Vector3f((i & 1) == 0 ? m.minX : m.maxX, (i & 2) == 0 ? m.minY : m.maxY, (i & 4) == 0 ? m.minZ : m.maxZ));
	}

	@Override
	public Void extractArgument(ItemStack stack) { return null; }

	public record Unbaked(String mesh) implements SpecialModelRenderer.Unbaked<Void> {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.fieldOf("mesh").forGetter(Unbaked::mesh)).apply(i, Unbaked::new));

		@Override
		public SpecialModelRenderer<Void> bake(SpecialModelRenderer.BakingContext ctx) { return new WeaponMeshRenderer(mesh); }

		@Override
		public MapCodec<Unbaked> type() { return MAP_CODEC; }
	}

	public static void initialize() {
		com.elementalweapons.mixin.client.SpecialModelRenderersAccessor.elementalweapons$idMapper().put(ElementalWeaponsMod.id("mesh"), Unbaked.MAP_CODEC);
	}
}
