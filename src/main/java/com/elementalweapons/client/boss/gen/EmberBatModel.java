// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class EmberBatModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public EmberBatModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(136, 44).addBox(-5F, -4F, -3F, 10F, 8F, 6F).texOffs(128, 24).addBox(-3F, -6F, -3F, 6F, 12F, 6F).texOffs(152, 24).addBox(-3F, -4F, -5F, 6F, 8F, 10F).texOffs(52, 74).addBox(-3F, -2F, -6.2F, 6F, 6F, 2F).texOffs(28, 74).addBox(-3F, 5F, -1F, 6F, 4F, 6F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(128, 60).addBox(-5F, -7F, -6F, 10F, 6F, 6F).texOffs(184, 24).addBox(-3F, -9F, -6F, 6F, 10F, 6F).texOffs(208, 24).addBox(-3F, -7F, -8F, 6F, 6F, 10F).texOffs(68, 74).addBox(-6F, -14F, -2F, 4F, 6F, 2F).texOffs(80, 74).addBox(2F, -14F, -2F, 4F, 6F, 2F).texOffs(0, 86).addBox(-5F, -13.4F, -3.2F, 2F, 4F, 2F).texOffs(8, 86).addBox(3F, -13.4F, -3.2F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -6F, -6F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(92, 74).addBox(-16F, -2F, -2F, 16F, 4F, 4F).texOffs(96, 0).addBox(-16F, 0F, 2F, 4F, 2F, 18F).texOffs(168, 44).addBox(-12F, 0F, 2F, 4F, 2F, 12F).texOffs(200, 44).addBox(-8F, 0F, 2F, 4F, 2F, 12F).texOffs(140, 0).addBox(-4F, 0F, 2F, 4F, 2F, 18F), PartPose.offsetAndRotation(-5F, -3F, 0F, 0F, 0F, -0.1745F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(132, 74).addBox(-16F, -2F, -2F, 16F, 4F, 4F).texOffs(0, 0).addBox(-9F, 0F, 2F, 2F, 2F, 22F).texOffs(184, 0).addBox(-11.4F, 0F, 2F, 2F, 2F, 18F).texOffs(0, 44).addBox(-13.8F, 0F, 2F, 2F, 2F, 14F).texOffs(32, 44).addBox(-16F, 0.6F, 2F, 4F, 2F, 14F).texOffs(160, 60).addBox(-12F, 0.6F, 2F, 4F, 2F, 10F).texOffs(0, 60).addBox(-8F, 0.6F, 2F, 4F, 2F, 12F).texOffs(188, 60).addBox(-4F, 0.6F, 2F, 4F, 2F, 10F), PartPose.offsetAndRotation(-16F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(172, 74).addBox(0F, -2F, -2F, 16F, 4F, 4F).texOffs(0, 24).addBox(0F, 0F, 2F, 4F, 2F, 18F).texOffs(32, 60).addBox(4F, 0F, 2F, 4F, 2F, 12F).texOffs(64, 60).addBox(8F, 0F, 2F, 4F, 2F, 12F).texOffs(44, 24).addBox(12F, 0F, 2F, 4F, 2F, 18F), PartPose.offsetAndRotation(5F, -3F, 0F, 0F, 0F, 0.1745F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(212, 74).addBox(0F, -2F, -2F, 16F, 4F, 4F).texOffs(48, 0).addBox(7F, 0F, 2F, 2F, 2F, 22F).texOffs(88, 24).addBox(9.4F, 0F, 2F, 2F, 2F, 18F).texOffs(68, 44).addBox(11.8F, 0F, 2F, 2F, 2F, 14F).texOffs(100, 44).addBox(0F, 0.6F, 2F, 4F, 2F, 14F).texOffs(216, 60).addBox(4F, 0.6F, 2F, 4F, 2F, 10F).texOffs(96, 60).addBox(8F, 0.6F, 2F, 4F, 2F, 12F).texOffs(0, 74).addBox(12F, 0.6F, 2F, 4F, 2F, 10F), PartPose.offsetAndRotation(16F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 86).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-2.4F, 10F, 1F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(24, 86).addBox(-1F, 0F, -1F, 2F, 4F, 2F).texOffs(32, 86).addBox(-4F, 2F, -10F, 2F, 2F, 4F).texOffs(44, 86).addBox(-1F, 2F, -10F, 2F, 2F, 4F).texOffs(56, 86).addBox(2F, 2F, -10F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(68, 86).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(2.4F, 10F, 1F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(76, 86).addBox(-1F, 0F, -1F, 2F, 4F, 2F).texOffs(84, 86).addBox(-4F, 2F, -10F, 2F, 2F, 4F).texOffs(96, 86).addBox(-1F, 2F, -10F, 2F, 2F, 4F).texOffs(108, 86).addBox(2F, 2F, -10F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
