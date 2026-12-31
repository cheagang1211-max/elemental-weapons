// 자동 생성 파일 (tools/bossgen/spacemobs.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class PrismEyeModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "halo"},
			{"body", "ring"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "swayA1"},
			{"body", "swayB1"}
	};

	public PrismEyeModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(208, 68).addBox(-3F, -3F, 5.8F, 6F, 6F, 2F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(112, 68).addBox(-7F, -3F, -3F, 14F, 6F, 6F).texOffs(216, 48).addBox(-5F, -5F, -3F, 10F, 10F, 6F).texOffs(0, 68).addBox(-5F, -3F, -5F, 10F, 6F, 10F).texOffs(40, 68).addBox(-5F, -5F, -3F, 10F, 10F, 6F).texOffs(0, 28).addBox(-3F, -7F, -3F, 6F, 14F, 6F).texOffs(24, 28).addBox(-3F, -5F, -5F, 6F, 10F, 10F).texOffs(72, 68).addBox(-5F, -3F, -5F, 10F, 6F, 10F).texOffs(56, 28).addBox(-3F, -5F, -5F, 6F, 10F, 10F).texOffs(88, 28).addBox(-3F, -3F, -7F, 6F, 6F, 14F).texOffs(152, 68).addBox(-5F, -5F, -8.4F, 10F, 10F, 2F).texOffs(224, 68).addBox(-2F, -3F, -9.4F, 4F, 6F, 2F).texOffs(16, 92).addBox(-3.4F, -3.4F, -10F, 2F, 2F, 2F).texOffs(88, 48).addBox(-8F, -9F, -8F, 16F, 2F, 16F).texOffs(152, 48).addBox(-8F, 7F, -8F, 16F, 2F, 16F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(24, 92).addBox(-15F, -15F, -15F, 30F, 2F, 2F).texOffs(0, 0).addBox(-15F, -13F, -15F, 2F, 26F, 2F).texOffs(8, 0).addBox(-15F, -15F, -13F, 2F, 2F, 26F).texOffs(88, 92).addBox(-15F, -15F, 13F, 30F, 2F, 2F).texOffs(64, 0).addBox(-15F, -13F, 13F, 2F, 26F, 2F).texOffs(72, 0).addBox(-15F, 13F, -13F, 2F, 2F, 26F).texOffs(152, 92).addBox(-15F, 13F, -15F, 30F, 2F, 2F).texOffs(128, 0).addBox(13F, -13F, -15F, 2F, 26F, 2F).texOffs(136, 0).addBox(13F, -15F, -13F, 2F, 2F, 26F).texOffs(0, 98).addBox(-15F, 13F, 13F, 30F, 2F, 2F).texOffs(192, 0).addBox(13F, -13F, 13F, 2F, 26F, 2F).texOffs(200, 0).addBox(13F, 13F, -13F, 2F, 2F, 26F).texOffs(236, 68).addBox(-16F, -16F, -16F, 4F, 4F, 4F).texOffs(0, 84).addBox(-16F, -16F, 12F, 4F, 4F, 4F).texOffs(16, 84).addBox(-16F, 12F, -16F, 4F, 4F, 4F).texOffs(32, 84).addBox(-16F, 12F, 12F, 4F, 4F, 4F).texOffs(48, 84).addBox(12F, -16F, -16F, 4F, 4F, 4F).texOffs(64, 84).addBox(12F, -16F, 12F, 4F, 4F, 4F).texOffs(80, 84).addBox(12F, 12F, -16F, 4F, 4F, 4F).texOffs(96, 84).addBox(12F, 12F, 12F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.3142F, 0.4189F, 0F));
		body.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(64, 98).addBox(-11F, -10.6F, -10.6F, 22F, 2F, 2F).texOffs(128, 28).addBox(-10.6F, -9F, -10.6F, 2F, 18F, 2F).texOffs(136, 28).addBox(-10.6F, -10.6F, -9F, 2F, 2F, 18F).texOffs(112, 98).addBox(-11F, -10.6F, 8.6F, 22F, 2F, 2F).texOffs(176, 28).addBox(-10.6F, -9F, 8.6F, 2F, 18F, 2F).texOffs(184, 28).addBox(-10.6F, 8.6F, -9F, 2F, 2F, 18F).texOffs(160, 98).addBox(-11F, 8.6F, -10.6F, 22F, 2F, 2F).texOffs(224, 28).addBox(8.6F, -9F, -10.6F, 2F, 18F, 2F).texOffs(0, 48).addBox(8.6F, -10.6F, -9F, 2F, 2F, 18F).texOffs(208, 98).addBox(-11F, 8.6F, 8.6F, 22F, 2F, 2F).texOffs(40, 48).addBox(8.6F, -9F, 8.6F, 2F, 18F, 2F).texOffs(48, 48).addBox(8.6F, 8.6F, -9F, 2F, 2F, 18F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(176, 68).addBox(-2F, -0.4F, -2F, 4F, 6F, 4F).texOffs(112, 84).addBox(-3F, 1.6F, -3F, 6F, 2F, 6F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(192, 68).addBox(-2F, -0.4F, -2F, 4F, 6F, 4F).texOffs(136, 84).addBox(-3F, 1.6F, -3F, 6F, 2F, 6F), PartPose.offsetAndRotation(0F, 5.2F, 0F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(160, 84).addBox(-1F, -0.4F, -1F, 2F, 6F, 2F).texOffs(240, 84).addBox(-2F, 1.6F, -2F, 4F, 2F, 4F), PartPose.offsetAndRotation(0F, 5.2F, 0F, 0F, 0F, 0F));
		tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(168, 84).addBox(-1F, -0.4F, -1F, 2F, 6F, 2F).texOffs(0, 92).addBox(-2F, 1.6F, -2F, 4F, 2F, 4F).texOffs(176, 84).addBox(-2F, 5.2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 5.2F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("swayA1", CubeListBuilder.create().texOffs(192, 84).addBox(-10.04F, -3F, -1F, 10F, 6F, 2F).texOffs(0, 102).addBox(-12.16F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-18F, 0F, 4F, 0F, -0.4363F, 0F));
		body.addOrReplaceChild("swayB1", CubeListBuilder.create().texOffs(216, 84).addBox(0.04F, -3F, -1F, 10F, 6F, 2F).texOffs(8, 102).addBox(10.16F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(18F, 0F, 4F, 0F, 0.4363F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
