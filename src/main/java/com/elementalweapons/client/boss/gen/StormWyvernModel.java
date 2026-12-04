// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class StormWyvernModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "neck1"},
			{"body", "neck1", "neck2"},
			{"body", "neck1", "neck2", "neck3"},
			{"body", "neck1", "neck2", "neck3", "head"},
			{"body", "neck1", "neck2", "neck3", "head", "jaw"},
			{"body", "neck1", "neck2", "neck3", "head", "hornWL1"},
			{"body", "neck1", "neck2", "neck3", "head", "hornWL1", "hornWL2"},
			{"body", "neck1", "neck2", "neck3", "head", "hornWR1"},
			{"body", "neck1", "neck2", "neck3", "head", "hornWR1", "hornWR2"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5", "tail6"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5", "tail6", "tail7"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public StormWyvernModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 140).addBox(-12F, -5F, -14F, 24F, 10F, 28F).texOffs(0, 0).addBox(-6F, -11F, -14F, 12F, 22F, 28F).texOffs(80, 0).addBox(-6F, -5F, -20F, 12F, 10F, 40F).texOffs(184, 0).addBox(-9F, -8F, -17F, 18F, 16F, 34F).texOffs(0, 178).addBox(-9F, 8F, -16F, 18F, 4F, 32F).texOffs(464, 318).addBox(-1F, -15F, -17F, 2F, 4F, 2F).texOffs(472, 318).addBox(-1F, -15.5F, -9F, 2F, 4F, 2F).texOffs(480, 318).addBox(-1F, -16F, -1F, 2F, 4F, 2F).texOffs(264, 304).addBox(-1F, -16.5F, 7F, 2F, 6F, 2F).texOffs(272, 304).addBox(-1F, -17F, 15F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		PartDefinition neck1 = body.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(192, 288).addBox(-6F, -4F, -8F, 12F, 8F, 6F).texOffs(156, 246).addBox(-4F, -6F, -8F, 8F, 12F, 6F).texOffs(184, 246).addBox(-4F, -4F, -10F, 8F, 8F, 10F).texOffs(280, 304).addBox(-1F, -10F, -7F, 2F, 4F, 4F), PartPose.offsetAndRotation(0F, -4F, -18F, -0.4363F, 0F, 0F));
		PartDefinition neck2 = neck1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(228, 288).addBox(-6F, -4F, -8F, 12F, 8F, 6F).texOffs(220, 246).addBox(-4F, -6F, -8F, 8F, 12F, 6F).texOffs(248, 246).addBox(-4F, -4F, -10F, 8F, 8F, 10F).texOffs(292, 304).addBox(-1F, -9.5F, -7F, 2F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, -10F, 0F, 0F, 0F));
		PartDefinition neck3 = neck2.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(104, 304).addBox(-5F, -3F, -8F, 10F, 6F, 6F).texOffs(200, 270).addBox(-3F, -5F, -8F, 6F, 10F, 6F).texOffs(224, 270).addBox(-3F, -3F, -10F, 6F, 6F, 10F).texOffs(304, 304).addBox(-1F, -9F, -7F, 2F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, -10F, 0F, 0F, 0F));
		PartDefinition head = neck3.addOrReplaceChild("head", CubeListBuilder.create().texOffs(256, 270).addBox(-8F, -5F, -11F, 16F, 6F, 10F).texOffs(64, 246).addBox(-5F, -8F, -11F, 10F, 12F, 10F).texOffs(104, 246).addBox(-5F, -5F, -14F, 10F, 6F, 16F).texOffs(264, 288).addBox(-6F, -2F, -25F, 12F, 4F, 10F).texOffs(284, 246).addBox(-4F, -4F, -25F, 8F, 8F, 10F).texOffs(320, 246).addBox(-4F, -2F, -27F, 8F, 4F, 14F).texOffs(488, 318).addBox(-5F, 4F, -26F, 2F, 4F, 2F).texOffs(496, 318).addBox(-1F, 4F, -26F, 2F, 4F, 2F).texOffs(504, 318).addBox(3F, 4F, -26F, 2F, 4F, 2F).texOffs(308, 288).addBox(-2F, -10F, -10F, 4F, 2F, 12F), PartPose.offsetAndRotation(0F, 0F, -10F, 0F, 0F, 0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 246).addBox(-6F, 0F, -20F, 12F, 4F, 20F).texOffs(0, 326).addBox(-5F, -4F, -19F, 2F, 4F, 2F).texOffs(8, 326).addBox(-1F, -4F, -19F, 2F, 4F, 2F).texOffs(16, 326).addBox(3F, -4F, -19F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 4F, -6F, 0F, 0F, 0F));
		PartDefinition hornWL1 = head.addOrReplaceChild("hornWL1", CubeListBuilder.create().texOffs(340, 288).addBox(-2F, -10F, -2F, 4F, 10F, 4F), PartPose.offsetAndRotation(6F, -6F, 2F, -1.0472F, 0F, 0F));
		hornWL1.addOrReplaceChild("hornWL2", CubeListBuilder.create().texOffs(248, 304).addBox(-1F, -8F, -1F, 2F, 8F, 2F), PartPose.offsetAndRotation(0F, -9F, 0F, -0.5236F, 0F, 0F));
		PartDefinition hornWR1 = head.addOrReplaceChild("hornWR1", CubeListBuilder.create().texOffs(356, 288).addBox(-2F, -10F, -2F, 4F, 10F, 4F), PartPose.offsetAndRotation(-6F, -6F, 2F, -1.0472F, 0F, 0F));
		hornWR1.addOrReplaceChild("hornWR2", CubeListBuilder.create().texOffs(256, 304).addBox(-1F, -8F, -1F, 2F, 8F, 2F), PartPose.offsetAndRotation(0F, -9F, 0F, -0.5236F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(136, 304).addBox(-6F, -3F, 3F, 12F, 6F, 6F).texOffs(364, 246).addBox(-3F, -6F, 3F, 6F, 12F, 6F).texOffs(388, 246).addBox(-3F, -3F, 0F, 6F, 6F, 12F).texOffs(316, 304).addBox(-1F, -8F, 3F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, -2F, 18F, 0F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(372, 288).addBox(-5F, -3F, 2F, 10F, 6F, 8F).texOffs(424, 246).addBox(-3F, -5F, 2F, 6F, 10F, 8F).texOffs(452, 246).addBox(-3F, -3F, 0F, 6F, 6F, 12F).texOffs(332, 304).addBox(-1F, -7.3333F, 3F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(408, 288).addBox(-5F, -3F, 2F, 10F, 6F, 8F).texOffs(0, 270).addBox(-3F, -5F, 2F, 6F, 10F, 8F).texOffs(28, 270).addBox(-3F, -3F, 0F, 6F, 6F, 12F).texOffs(348, 304).addBox(-1F, -6.6667F, 3F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(172, 304).addBox(-4F, -2F, 2F, 8F, 4F, 8F).texOffs(308, 270).addBox(-2F, -4F, 2F, 4F, 8F, 8F).texOffs(332, 270).addBox(-2F, -2F, 0F, 4F, 4F, 12F).texOffs(364, 304).addBox(-1F, -6F, 3F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail5 = tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(444, 288).addBox(-3F, -2F, 1F, 6F, 4F, 10F).texOffs(364, 270).addBox(-2F, -3F, 1F, 4F, 6F, 10F).texOffs(392, 270).addBox(-2F, -2F, 0F, 4F, 4F, 12F).texOffs(380, 304).addBox(-1F, -5.3333F, 3F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail6 = tail5.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(476, 288).addBox(-3F, -2F, 1F, 6F, 4F, 10F).texOffs(424, 270).addBox(-2F, -3F, 1F, 4F, 6F, 10F).texOffs(452, 270).addBox(-2F, -2F, 0F, 4F, 4F, 12F).texOffs(396, 304).addBox(-1F, -4.6667F, 3F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		tail6.addOrReplaceChild("tail7", CubeListBuilder.create().texOffs(0, 288).addBox(-2F, -2F, 0F, 4F, 4F, 12F).texOffs(412, 304).addBox(-1F, -4F, 3F, 2F, 2F, 6F).texOffs(204, 304).addBox(-6F, -1F, 7F, 12F, 2F, 10F).texOffs(64, 270).addBox(-1F, -8F, 7F, 2F, 8F, 10F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 318).addBox(-50F, -2F, -2F, 50F, 4F, 4F).texOffs(184, 50).addBox(-50F, 0F, 2F, 12F, 2F, 42F).texOffs(268, 178).addBox(-37.5F, 0F, 2F, 12F, 2F, 30F).texOffs(352, 178).addBox(-25F, 0F, 2F, 12F, 2F, 30F).texOffs(292, 50).addBox(-12.5F, 0F, 2F, 12F, 2F, 42F), PartPose.offsetAndRotation(-10F, -8F, -8F, 0F, 0.1745F, -0.4363F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(108, 318).addBox(-50F, -2F, -2F, 50F, 4F, 4F).texOffs(288, 0).addBox(-24.5F, 0F, 2F, 2F, 2F, 48F).texOffs(0, 50).addBox(-30.5F, 0F, 2F, 2F, 2F, 44F).texOffs(108, 96).addBox(-36.5F, 0F, 2F, 2F, 2F, 40F).texOffs(104, 140).addBox(-42.5F, 0F, 2F, 2F, 2F, 36F).texOffs(192, 96).addBox(-50F, 0.6F, 2F, 10F, 2F, 40F).texOffs(0, 214).addBox(-40F, 0.6F, 2F, 10F, 2F, 30F).texOffs(180, 140).addBox(-30F, 0.6F, 2F, 10F, 2F, 36F).texOffs(328, 214).addBox(-20F, 0.6F, 2F, 10F, 2F, 28F).texOffs(100, 178).addBox(-10F, 0.6F, 2F, 10F, 2F, 32F).texOffs(216, 318).addBox(-54F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-50F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(232, 318).addBox(0F, -2F, -2F, 50F, 4F, 4F).texOffs(400, 50).addBox(0F, 0F, 2F, 12F, 2F, 42F).texOffs(80, 214).addBox(12.5F, 0F, 2F, 12F, 2F, 30F).texOffs(164, 214).addBox(25F, 0F, 2F, 12F, 2F, 30F).texOffs(0, 96).addBox(37.5F, 0F, 2F, 12F, 2F, 42F), PartPose.offsetAndRotation(10F, -8F, -8F, 0F, -0.1745F, 0.4363F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(340, 318).addBox(0F, -2F, -2F, 50F, 4F, 4F).texOffs(388, 0).addBox(22.5F, 0F, 2F, 2F, 2F, 48F).texOffs(92, 50).addBox(28.5F, 0F, 2F, 2F, 2F, 44F).texOffs(292, 96).addBox(34.5F, 0F, 2F, 2F, 2F, 40F).texOffs(272, 140).addBox(40.5F, 0F, 2F, 2F, 2F, 36F).texOffs(376, 96).addBox(0F, 0.6F, 2F, 10F, 2F, 40F).texOffs(248, 214).addBox(10F, 0.6F, 2F, 10F, 2F, 30F).texOffs(348, 140).addBox(20F, 0.6F, 2F, 10F, 2F, 36F).texOffs(404, 214).addBox(30F, 0.6F, 2F, 10F, 2F, 28F).texOffs(184, 178).addBox(40F, 0.6F, 2F, 10F, 2F, 32F).texOffs(448, 318).addBox(50F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(50F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 304).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(88, 270).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(112, 270).addBox(-3F, 2F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(-10F, 0F, 10F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(32, 304).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(32, 288).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(48, 288).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(68, 288).addBox(-5F, 8F, -9F, 10F, 4F, 12F).texOffs(24, 326).addBox(-4F, 10F, -12F, 2F, 2F, 4F).texOffs(36, 326).addBox(-1F, 10F, -12F, 2F, 2F, 4F).texOffs(48, 326).addBox(2F, 10F, -12F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(52, 304).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(144, 270).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(168, 270).addBox(-3F, 2F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(10F, 0F, 10F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(84, 304).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(112, 288).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(128, 288).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(148, 288).addBox(-5F, 8F, -9F, 10F, 4F, 12F).texOffs(60, 326).addBox(-4F, 10F, -12F, 2F, 2F, 4F).texOffs(72, 326).addBox(-1F, 10F, -12F, 2F, 2F, 4F).texOffs(84, 326).addBox(2F, 10F, -12F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
