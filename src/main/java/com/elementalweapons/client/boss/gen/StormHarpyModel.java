// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class StormHarpyModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "swayH1"},
			{"body", "head", "swayH1", "swayH2"},
			{"body", "head", "swayH1", "swayH2", "swayH3"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public StormHarpyModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(20, 28).addBox(-7F, -17F, -2F, 14F, 18F, 4F).texOffs(32, 0).addBox(-5F, -19F, -2F, 10F, 22F, 4F).texOffs(60, 0).addBox(-5F, -17F, -4F, 10F, 18F, 8F).texOffs(32, 134).addBox(-3F, -15F, -5.4F, 6F, 6F, 2F).texOffs(36, 120).addBox(-8F, 1F, -4F, 16F, 4F, 8F).texOffs(176, 90).addBox(-7F, 0F, -4F, 14F, 6F, 8F).texOffs(0, 106).addBox(-7F, 1F, -5F, 14F, 4F, 10F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(48, 106).addBox(-6F, -11F, -3F, 12F, 8F, 6F).texOffs(184, 28).addBox(-3F, -14F, -3F, 6F, 14F, 6F).texOffs(208, 28).addBox(-3F, -11F, -6F, 6F, 8F, 12F).texOffs(176, 52).addBox(-7F, -16.4F, -6F, 14F, 4F, 14F).texOffs(60, 144).addBox(-6F, -13F, -7.6F, 12F, 2F, 2F).texOffs(84, 106).addBox(-8.2F, -13F, -2F, 2F, 6F, 8F).texOffs(104, 106).addBox(6.2F, -13F, -2F, 2F, 6F, 8F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition swayH1 = head.addOrReplaceChild("swayH1", CubeListBuilder.create().texOffs(188, 120).addBox(-6F, 0F, -2F, 12F, 6F, 4F), PartPose.offsetAndRotation(0F, -12F, 6F, 0F, 0F, 0F));
		PartDefinition swayH2 = swayH1.addOrReplaceChild("swayH2", CubeListBuilder.create().texOffs(220, 120).addBox(-4F, 0F, -2F, 8F, 6F, 4F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		swayH2.addOrReplaceChild("swayH3", CubeListBuilder.create().texOffs(48, 134).addBox(-3F, 0F, -1F, 6F, 6F, 2F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(64, 134).addBox(-18F, -2F, -2F, 18F, 4F, 4F).texOffs(0, 52).addBox(-18F, 0F, 2F, 4F, 2F, 18F).texOffs(152, 72).addBox(-13.5F, 0F, 2F, 4F, 2F, 14F).texOffs(188, 72).addBox(-9F, 0F, 2F, 4F, 2F, 14F).texOffs(44, 52).addBox(-4.5F, 0F, 2F, 4F, 2F, 18F), PartPose.offsetAndRotation(-6F, -16F, 4F, 0.1745F, -0.9599F, -0.6109F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(108, 134).addBox(-18F, -2F, -2F, 18F, 4F, 4F).texOffs(96, 0).addBox(-10F, 0F, 2F, 2F, 2F, 24F).texOffs(56, 28).addBox(-12.7F, 0F, 2F, 2F, 2F, 20F).texOffs(0, 72).addBox(-15.4F, 0F, 2F, 2F, 2F, 16F).texOffs(36, 72).addBox(-18F, 0.6F, 2F, 4F, 2F, 16F).texOffs(124, 106).addBox(-13.5F, 0.6F, 2F, 4F, 2F, 12F).texOffs(0, 90).addBox(-9F, 0.6F, 2F, 4F, 2F, 14F).texOffs(84, 120).addBox(-4.5F, 0.6F, 2F, 4F, 2F, 10F), PartPose.offsetAndRotation(-18F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(152, 134).addBox(0F, -2F, -2F, 18F, 4F, 4F).texOffs(88, 52).addBox(0F, 0F, 2F, 4F, 2F, 18F).texOffs(36, 90).addBox(4.5F, 0F, 2F, 4F, 2F, 14F).texOffs(72, 90).addBox(9F, 0F, 2F, 4F, 2F, 14F).texOffs(132, 52).addBox(13.5F, 0F, 2F, 4F, 2F, 18F), PartPose.offsetAndRotation(6F, -16F, 4F, 0.1745F, 0.9599F, 0.6109F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(196, 134).addBox(0F, -2F, -2F, 18F, 4F, 4F).texOffs(148, 0).addBox(8F, 0F, 2F, 2F, 2F, 24F).texOffs(100, 28).addBox(10.7F, 0F, 2F, 2F, 2F, 20F).texOffs(76, 72).addBox(13.4F, 0F, 2F, 2F, 2F, 16F).texOffs(112, 72).addBox(0F, 0.6F, 2F, 4F, 2F, 16F).texOffs(156, 106).addBox(4.5F, 0.6F, 2F, 4F, 2F, 12F).texOffs(108, 90).addBox(9F, 0.6F, 2F, 4F, 2F, 14F).texOffs(112, 120).addBox(13.5F, 0.6F, 2F, 4F, 2F, 10F), PartPose.offsetAndRotation(18F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(144, 90).addBox(-3F, 0F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(-10F, -18F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(188, 106).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(0, 134).addBox(-1F, 14F, -5F, 2F, 4F, 6F).texOffs(140, 120).addBox(-3F, 10F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(160, 90).addBox(-1F, 0F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(10F, -18F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(204, 106).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(16, 134).addBox(-1F, 14F, -5F, 2F, 4F, 6F).texOffs(164, 120).addBox(-3F, 10F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(144, 28).addBox(-3F, 1F, -2F, 6F, 18F, 4F).texOffs(200, 0).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(216, 0).addBox(-2F, 1F, -3F, 4F, 18F, 6F), PartPose.offsetAndRotation(-4F, -20F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, 0F, -2F, 4F, 24F, 4F).texOffs(220, 106).addBox(-4F, 20F, -8F, 8F, 4F, 10F).texOffs(240, 134).addBox(-4F, 22F, -11F, 2F, 2F, 4F).texOffs(0, 144).addBox(-1F, 22F, -11F, 2F, 2F, 4F).texOffs(12, 144).addBox(2F, 22F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(164, 28).addBox(-3F, 1F, -2F, 6F, 18F, 4F).texOffs(236, 0).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(0, 28).addBox(-2F, 1F, -3F, 4F, 18F, 6F), PartPose.offsetAndRotation(4F, -20F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(16, 0).addBox(-2F, 0F, -2F, 4F, 24F, 4F).texOffs(0, 120).addBox(-4F, 20F, -8F, 8F, 4F, 10F).texOffs(24, 144).addBox(-4F, 22F, -11F, 2F, 2F, 4F).texOffs(36, 144).addBox(-1F, 22F, -11F, 2F, 2F, 4F).texOffs(48, 144).addBox(2F, 22F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
