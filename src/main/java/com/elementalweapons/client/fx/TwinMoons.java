package com.elementalweapons.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import com.elementalweapons.ElementalWeaponsMod;

/**
 * 하늘에 늘 떠 있는 큰 달 둘: 푸른 얼음 달과 고리를 두른 노을빛 달 (그림은 tools/sky/moons.py).
 * 북쪽 하늘에 나란히 있어 해가 지나는 길과 겹치지 않음. 낮에는 옅게, 밤에는 또렷하게 보이고 뒤의 별을 가림.
 */
public final class TwinMoons {
	private TwinMoons() {}

	/** 그림, 방향(북쪽에서 동쪽으로, 도), 높이(도), 그림 절반 크기(거리 100 기준) */
	private record Moon(Identifier tex, float dir, float up, float size) {}
	private static final Moon[] MOONS = {
			new Moon(ElementalWeaponsMod.id("textures/environment/moon_big.png"), -20, 33, 47),
			new Moon(ElementalWeaponsMod.id("textures/environment/moon_ring.png"), 32, 39, 42)};

	/** 색에 투명도가 미리 곱해진 그림용 */
	private static final RenderPipeline PIPE = RenderPipelines.register(RenderPipeline.builder()
			.withBindGroupLayout(BindGroupLayouts.GLOBALS).withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withLocation(ElementalWeaponsMod.id("pipeline/twin_moons")).withVertexShader("core/position_tex").withFragmentShader("core/position_tex").withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)).withVertexBinding(0, DefaultVertexFormat.POSITION_TEX).withPrimitiveTopology(PrimitiveTopology.QUADS).build());
	private static GpuBuffer quad;

	private static GpuBuffer quad() {
		if (quad != null) return quad;
		try (var bytes = ByteBufferBuilder.exactlySized(4 * DefaultVertexFormat.POSITION_TEX.getVertexSize())) {
			BufferBuilder b = new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX);
			b.addVertex(-1, 0, -1).setUv(0, 1); b.addVertex(1, 0, -1).setUv(1, 1); b.addVertex(1, 0, 1).setUv(1, 0); b.addVertex(-1, 0, 1).setUv(0, 0);
			try (var m = b.buildOrThrow()) { quad = RenderSystem.getDevice().createBuffer(() -> "Twin moons", 32, m.vertexBuffer()); }
		}
		return quad;
	}

	/** 하늘을 그리기 전에 미리 불러 둠: 그리는 도중에는 그림이나 자료를 새로 올릴 수 없음 */
	public static void prepare() {
		quad();
		RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS).getBuffer(6);
		for (Moon m : MOONS) Minecraft.getInstance().getTextureManager().getTexture(m.tex);
	}

	/** star: 별 밝기 (낮 0, 한밤 0.5), clear: 맑음 1 ~ 비 0 */
	public static void draw(RenderPass pass, float star, float clear) {
		if (clear <= 0.01F) return;
		float night = Mth.clamp(star * 2.2F, 0, 1), light = Mth.lerp(night, 0.62F, 1F) * clear, hide = Mth.lerp(night, 0.3F, 1F) * clear;
		var index = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		var indices = index.getBuffer(6);
		pass.setPipeline(RenderSystem.getCompiledPipeline(PIPE));
		RenderSystem.bindDefaultUniforms(pass);
		pass.setVertexBuffer(0, quad().slice());
		pass.setIndexBuffer(indices, index.type());
		for (Moon m : MOONS) {
			// 머리 위의 판을 북쪽으로 눕힌 뒤 동서로 돌림
			Matrix4f at = new Matrix4f(RenderSystem.getModelViewStack()).rotateY((float) Math.toRadians(-m.dir)).rotateX((float) Math.toRadians(m.up - 90)).translate(0, 100, 0).scale(m.size, 1, m.size);
			var tex = Minecraft.getInstance().getTextureManager().getTexture(m.tex);
			pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(at, new Vector4f(light, light, light, hide)));
			pass.setUniform("Sampler0", tex.getTextureView(), tex.getSampler());
			pass.drawIndexed(6, 1, 0, 0, 0);
		}
	}
}
