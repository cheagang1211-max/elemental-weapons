// 자동 생성 파일 (tools/bossgen/dragons.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class BoneDrakeModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "neck1"},
			{"body", "neck1", "neck2"},
			{"body", "neck1", "neck2", "head"},
			{"body", "neck1", "neck2", "head", "jaw"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5", "tail6"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"body", "claw0"},
			{"body", "claw1"}
	};

	public BoneDrakeModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(120, 58).addBox(-3F, -4.8F, -10F, 6F, 4F, 20F).texOffs(0, 32).addBox(-2F, -5.8F, -10F, 4F, 6F, 20F).texOffs(48, 32).addBox(-2F, -4.8F, -11F, 4F, 4F, 22F).texOffs(188, 148).addBox(-6F, -4.4F, -11F, 12F, 4F, 6F).texOffs(68, 148).addBox(-3F, 0F, -6F, 6F, 4F, 8F).texOffs(168, 130).addBox(-2F, -1F, -6F, 4F, 6F, 8F).texOffs(192, 130).addBox(-2F, 0F, -7F, 4F, 4F, 10F).texOffs(224, 148).addBox(-5F, -2F, 5F, 10F, 4F, 6F).texOffs(0, 162).addBox(-7.2F, -2.4F, -9F, 2F, 8F, 2F).texOffs(8, 162).addBox(-7.2F, -2.4F, -5F, 2F, 8F, 2F).texOffs(96, 148).addBox(-7.2F, -3.4F, -1F, 2F, 10F, 2F).texOffs(16, 162).addBox(-7.2F, -2.4F, 3F, 2F, 8F, 2F).texOffs(24, 162).addBox(5.2F, -2.4F, -9F, 2F, 8F, 2F).texOffs(32, 162).addBox(5.2F, -2.4F, -5F, 2F, 8F, 2F).texOffs(104, 148).addBox(5.2F, -3.4F, -1F, 2F, 10F, 2F).texOffs(40, 162).addBox(5.2F, -2.4F, 3F, 2F, 8F, 2F).texOffs(148, 180).addBox(-6F, 5.4F, -9F, 4F, 2F, 2F).texOffs(160, 180).addBox(-6F, 5.4F, -5F, 4F, 2F, 2F).texOffs(172, 180).addBox(-6F, 5.4F, -1F, 4F, 2F, 2F).texOffs(184, 180).addBox(2F, 5.4F, -9F, 4F, 2F, 2F).texOffs(196, 180).addBox(2F, 5.4F, -5F, 4F, 2F, 2F).texOffs(208, 180).addBox(2F, 5.4F, -1F, 4F, 2F, 2F).texOffs(220, 180).addBox(-1F, -7.4F, -9F, 2F, 2F, 2F).texOffs(20, 180).addBox(-1F, -8.4F, -4.2F, 2F, 4F, 2F).texOffs(28, 180).addBox(-1F, -8.4F, 0.6F, 2F, 4F, 2F).texOffs(228, 180).addBox(-1F, -7.4F, 5.4F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0F));
		PartDefinition neck1 = body.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(112, 148).addBox(-2F, -2F, -8F, 4F, 4F, 8F).texOffs(36, 180).addBox(-1F, -5.6F, -3F, 2F, 4F, 2F).texOffs(44, 180).addBox(-1F, -5.6F, -7F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -2F, -10F, -0.3142F, 0F, 0F));
		PartDefinition neck2 = neck1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(136, 148).addBox(-2F, -2F, -8F, 4F, 4F, 8F).texOffs(236, 180).addBox(-1F, -4.2F, -4.6F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, -8F, 0.384F, 0F, 0F));
		PartDefinition head = neck2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(48, 162).addBox(-5F, -4F, -6.2F, 10F, 4F, 6F).texOffs(220, 130).addBox(-3F, -6F, -6.2F, 6F, 8F, 6F).texOffs(0, 148).addBox(-3F, -4F, -8.2F, 6F, 4F, 10F).texOffs(160, 148).addBox(-3F, -2.8F, -15.2F, 6F, 4F, 8F).texOffs(52, 180).addBox(-5.2F, -3.4F, -8F, 2F, 2F, 4F).texOffs(64, 180).addBox(3.2F, -3.4F, -8F, 2F, 2F, 4F).texOffs(244, 180).addBox(-2F, -4.6F, -14.2F, 4F, 2F, 2F).texOffs(0, 188).addBox(-4F, 1.4F, -15.4F, 2F, 2F, 2F).texOffs(8, 188).addBox(-4F, 1.4F, -12.6F, 2F, 2F, 2F).texOffs(16, 188).addBox(-4F, 1.4F, -9.8F, 2F, 2F, 2F).texOffs(24, 188).addBox(2F, 1.4F, -15.4F, 2F, 2F, 2F).texOffs(32, 188).addBox(2F, 1.4F, -12.6F, 2F, 2F, 2F).texOffs(40, 188).addBox(2F, 1.4F, -9.8F, 2F, 2F, 2F).texOffs(76, 180).addBox(-5F, -8.2F, 0.4F, 2F, 2F, 4F).texOffs(88, 180).addBox(-5F, -8.2F, 3.4F, 2F, 2F, 4F).texOffs(100, 180).addBox(-5F, -8.2F, 6.4F, 2F, 2F, 4F).texOffs(112, 180).addBox(3F, -8.2F, 0.4F, 2F, 2F, 4F).texOffs(124, 180).addBox(3F, -8.2F, 3.4F, 2F, 2F, 4F).texOffs(136, 180).addBox(3F, -8.2F, 6.4F, 2F, 2F, 4F).texOffs(156, 162).addBox(-6.2F, -1.8F, -0.6F, 2F, 2F, 6F).texOffs(172, 162).addBox(4.2F, -1.8F, -0.6F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, -8F, 0F, 0F, 0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(32, 148).addBox(-3F, -0.2F, -12.4F, 6F, 2F, 12F).texOffs(48, 188).addBox(-3.4F, -2F, -11.8F, 2F, 2F, 2F).texOffs(56, 188).addBox(-3.4F, -2F, -8.6F, 2F, 2F, 2F).texOffs(64, 188).addBox(1.4F, -2F, -11.8F, 2F, 2F, 2F).texOffs(72, 188).addBox(1.4F, -2F, -8.6F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 2.4F, -2F, 0.2793F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(80, 162).addBox(-2F, -2F, 0.4F, 4F, 4F, 6F).texOffs(80, 188).addBox(-1F, -4.4F, 2.4F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, 10.8F, 0F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(100, 162).addBox(-2F, -2F, 0.4F, 4F, 4F, 6F).texOffs(88, 188).addBox(-1F, -4.16F, 2.4F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, 6.8F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(120, 162).addBox(-2F, -2F, 0.4F, 4F, 4F, 6F).texOffs(96, 188).addBox(-1F, -3.92F, 2.4F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, 6.8F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(188, 162).addBox(-1F, -1F, 0.4F, 2F, 2F, 6F).texOffs(104, 188).addBox(-1F, -3.68F, 2.4F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, 6.8F, 0F, 0F, 0F));
		PartDefinition tail5 = tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(204, 162).addBox(-1F, -1F, 0.4F, 2F, 2F, 6F).texOffs(112, 188).addBox(-1F, -3.44F, 2.4F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, 6.8F, 0F, 0F, 0F));
		tail5.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(220, 162).addBox(-1F, -1F, 0.4F, 2F, 2F, 6F).texOffs(120, 188).addBox(-1F, -3.2F, 2.4F, 2F, 2F, 2F).texOffs(0, 172).addBox(-3F, -1F, 5.8F, 6F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 6.8F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(24, 172).addBox(-22F, -2F, -2F, 22F, 4F, 4F).texOffs(100, 32).addBox(-22F, 0F, 2F, 6F, 2F, 24F).texOffs(52, 108).addBox(-16.5F, 0F, 2F, 6F, 2F, 18F).texOffs(100, 108).addBox(-11F, 0F, 2F, 6F, 2F, 18F).texOffs(160, 32).addBox(-5.5F, 0F, 2F, 6F, 2F, 24F), PartPose.offsetAndRotation(-5.2F, -3.2F, -4F, 0F, 0.1396F, -0.2443F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(76, 172).addBox(-22F, -2F, -2F, 22F, 4F, 4F).texOffs(0, 0).addBox(-12F, 0F, 2F, 2F, 2F, 30F).texOffs(128, 0).addBox(-15.3F, 0F, 2F, 2F, 2F, 26F).texOffs(172, 58).addBox(-18.6F, 0F, 2F, 2F, 2F, 22F).texOffs(0, 84).addBox(-22F, 0.6F, 2F, 6F, 2F, 22F).texOffs(0, 130).addBox(-16.5F, 0.6F, 2F, 6F, 2F, 16F).texOffs(160, 84).addBox(-11F, 0.6F, 2F, 6F, 2F, 20F).texOffs(88, 130).addBox(-5.5F, 0.6F, 2F, 6F, 2F, 14F), PartPose.offsetAndRotation(-22F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(128, 172).addBox(0F, -2F, -2F, 22F, 4F, 4F).texOffs(0, 58).addBox(0F, 0F, 2F, 6F, 2F, 24F).texOffs(148, 108).addBox(5.5F, 0F, 2F, 6F, 2F, 18F).texOffs(196, 108).addBox(11F, 0F, 2F, 6F, 2F, 18F).texOffs(60, 58).addBox(16.5F, 0F, 2F, 6F, 2F, 24F), PartPose.offsetAndRotation(5.2F, -3.2F, -4F, 0F, -0.1396F, 0.2443F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(180, 172).addBox(0F, -2F, -2F, 22F, 4F, 4F).texOffs(64, 0).addBox(10F, 0F, 2F, 2F, 2F, 30F).texOffs(184, 0).addBox(13.3F, 0F, 2F, 2F, 2F, 26F).texOffs(56, 84).addBox(16.6F, 0F, 2F, 2F, 2F, 22F).texOffs(104, 84).addBox(0F, 0.6F, 2F, 6F, 2F, 22F).texOffs(44, 130).addBox(5.5F, 0.6F, 2F, 6F, 2F, 16F).texOffs(0, 108).addBox(11F, 0.6F, 2F, 6F, 2F, 20F).texOffs(128, 130).addBox(16.5F, 0.6F, 2F, 6F, 2F, 14F), PartPose.offsetAndRotation(22F, 0F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("claw0", CubeListBuilder.create().texOffs(140, 162).addBox(-1F, 0F, -1F, 2F, 8F, 2F).texOffs(232, 172).addBox(-2F, 7.4F, -4.6F, 4F, 2F, 6F), PartPose.offsetAndRotation(-4F, 5.2F, 6F, 0.4887F, 0F, 0F));
		body.addOrReplaceChild("claw1", CubeListBuilder.create().texOffs(148, 162).addBox(-1F, 0F, -1F, 2F, 8F, 2F).texOffs(0, 180).addBox(-2F, 7.4F, -4.6F, 4F, 2F, 6F), PartPose.offsetAndRotation(4F, 5.2F, 6F, 0.4887F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
