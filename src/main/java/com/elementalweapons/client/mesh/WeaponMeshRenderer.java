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

	/** 마총이면 따로 도는 탄창 모형 이름과 크기 배율 */
	private final String drum; private final float scale;
	/** 1인칭에서 그리는 동안만: 탄창이 돈 각도(도), 옆으로 열린 정도(0~1) */
	public static float drumSpin, drumOpen;

	public WeaponMeshRenderer(String mesh) {
		this.mesh = mesh;
		this.drum = mesh.contains("_gun_t") || mesh.equals("wooden_gun") ? mesh + "_drum" : null;
		this.scale = mesh.endsWith("_t1") ? 0.9F : mesh.endsWith("_t2") || mesh.startsWith("wooden") ? 0.95F : 1F;
	}

	@Override
	public void submit(Void arg, PoseStack ps, SubmitNodeCollector c, int light, int overlay, boolean foil, int outline) {
		WeaponMesh m = MeshLibrary.get(mesh);
		if (m == null) return;
		c.submitCustomGeometry(ps, RenderTypes.entityCutout(WHITE), (pose, vc) -> m.render(pose, vc, light, overlay));
		WeaponMesh d = drum == null ? null : MeshLibrary.get(drum);
		if (d == null) return;
		ps.pushPose();
		float x = (8 - 2.5F * scale) / 16F, hinge = x + 4.4F * scale / 16F;   // 총열 가운데 줄, 탄창이 매달린 아랫다리
		if (drumOpen > 0) { ps.translate(hinge, 0, 0.5F); ps.rotateDegrees(com.mojang.math.Axis.YP, -95F * drumOpen); ps.translate(-hinge, 0, -0.5F); }
		if (drumSpin != 0) { ps.translate(x, 0, 0.5F); ps.rotateDegrees(com.mojang.math.Axis.YP, drumSpin); ps.translate(-x, 0, -0.5F); }
		c.submitCustomGeometry(ps, RenderTypes.entityCutout(WHITE), (pose, vc) -> d.render(pose, vc, light, overlay));
		ps.popPose();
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
