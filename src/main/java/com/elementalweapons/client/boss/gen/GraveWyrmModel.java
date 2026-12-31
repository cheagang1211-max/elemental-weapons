// 자동 생성 파일 (tools/bossgen/dragons.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class GraveWyrmModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "jaw"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5"},
			{"body", "blade_back"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"},
			{"front_right_leg"},
			{"front_right_leg", "front_right_leg2"},
			{"front_left_leg"},
			{"front_left_leg", "front_left_leg2"}
	};

	public GraveWyrmModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(104, 84).addBox(-13F, -4.2F, -13F, 26F, 6F, 26F).texOffs(296, 0).addBox(-9F, -8.2F, -13F, 18F, 14F, 26F).texOffs(384, 0).addBox(-9F, -4.2F, -17F, 18F, 6F, 34F).texOffs(0, 44).addBox(-11F, -6.2F, -15F, 22F, 10F, 30F).texOffs(208, 84).addBox(-11F, -4.2F, -11F, 22F, 6F, 22F).texOffs(104, 44).addBox(-5F, -10.2F, -11F, 10F, 18F, 22F).texOffs(168, 44).addBox(-5F, -4.2F, -17F, 10F, 6F, 34F).texOffs(256, 44).addBox(-8F, -7.2F, -14F, 16F, 12F, 28F).texOffs(344, 44).addBox(-11F, -4.2F, -15F, 22F, 6F, 30F).texOffs(0, 0).addBox(-7F, -8.2F, -15F, 14F, 14F, 30F).texOffs(88, 0).addBox(-7F, -4.2F, -19F, 14F, 6F, 38F).texOffs(192, 0).addBox(-9F, -6.2F, -17F, 18F, 10F, 34F).texOffs(0, 84).addBox(-10F, 6F, -16F, 20F, 4F, 32F).texOffs(52, 138).addBox(-9F, -8.8F, -20.8F, 18F, 12F, 4F).texOffs(340, 84).addBox(-8F, -9.8F, -20.8F, 16F, 14F, 4F).texOffs(380, 84).addBox(-8F, -8.8F, -21.8F, 16F, 12F, 6F).texOffs(344, 156).addBox(-11F, -13.4F, -16F, 2F, 6F, 4F).texOffs(356, 156).addBox(-11F, -13.4F, 10.8F, 2F, 6F, 4F).texOffs(368, 156).addBox(9F, -13.4F, -16F, 2F, 6F, 4F).texOffs(380, 156).addBox(9F, -13.4F, 10.8F, 2F, 6F, 4F).texOffs(148, 170).addBox(-1F, -14F, -16.8F, 2F, 4F, 4F).texOffs(160, 170).addBox(-1F, -14F, 11.2F, 2F, 4F, 4F).texOffs(296, 84).addBox(-6F, -27.8F, 2F, 12F, 18F, 4F).texOffs(272, 170).addBox(-4F, -29.4F, 2F, 8F, 2F, 4F).texOffs(392, 156).addBox(-1F, -25.2F, 0.6F, 2F, 8F, 2F).texOffs(48, 180).addBox(-3F, -23.8F, 0.6F, 6F, 2F, 2F).texOffs(184, 156).addBox(-8F, -12.8F, 0F, 16F, 4F, 8F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(232, 156).addBox(-8F, -5F, -7F, 16F, 6F, 6F).texOffs(424, 84).addBox(-5F, -8F, -7F, 10F, 12F, 6F).texOffs(456, 84).addBox(-5F, -5F, -10F, 10F, 6F, 12F).texOffs(400, 156).addBox(-6F, -2F, -16.6F, 12F, 4F, 6F).texOffs(160, 138).addBox(-4F, -4F, -16.6F, 8F, 8F, 6F).texOffs(188, 138).addBox(-4F, -2F, -18.6F, 8F, 4F, 10F).texOffs(296, 170).addBox(-7.8F, -4.6F, -11.6F, 2F, 2F, 4F).texOffs(308, 170).addBox(5.8F, -4.6F, -11.6F, 2F, 2F, 4F).texOffs(436, 156).addBox(-2F, -8.6F, -17.2F, 4F, 6F, 4F).texOffs(320, 170).addBox(-1F, -11.2F, -17F, 2F, 4F, 2F).texOffs(64, 180).addBox(-4.2F, -4.2F, -19.8F, 2F, 2F, 2F).texOffs(72, 180).addBox(2.2F, -4.2F, -19.8F, 2F, 2F, 2F).texOffs(452, 156).addBox(-10.4F, -8.4F, -1.8F, 4F, 4F, 6F).texOffs(472, 156).addBox(-12.2F, -9.8F, 1.4F, 4F, 4F, 6F).texOffs(172, 170).addBox(-13F, -10.2F, 4.6F, 2F, 2F, 6F).texOffs(492, 156).addBox(6.4F, -8.4F, -1.8F, 4F, 4F, 6F).texOffs(0, 170).addBox(8.2F, -9.8F, 1.4F, 4F, 4F, 6F).texOffs(188, 170).addBox(11F, -10.2F, 4.6F, 2F, 2F, 6F).texOffs(80, 180).addBox(-6.2F, 3F, -18.2F, 2F, 2F, 2F).texOffs(88, 180).addBox(-6.2F, 3F, -14.6F, 2F, 2F, 2F).texOffs(96, 180).addBox(-6.2F, 3F, -11F, 2F, 2F, 2F).texOffs(104, 180).addBox(4.2F, 3F, -18.2F, 2F, 2F, 2F).texOffs(112, 180).addBox(4.2F, 3F, -14.6F, 2F, 2F, 2F).texOffs(120, 180).addBox(4.2F, 3F, -11F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -2F, -22F, 0F, 0F, 0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 120).addBox(-6F, -0.4F, -13F, 12F, 4F, 14F).texOffs(328, 170).addBox(-6.2F, -3.2F, -12.2F, 2F, 4F, 2F).texOffs(336, 170).addBox(-6.2F, -3.2F, -8.6F, 2F, 4F, 2F).texOffs(344, 170).addBox(-6.2F, -3.2F, -5F, 2F, 4F, 2F).texOffs(352, 170).addBox(4.2F, -3.2F, -12.2F, 2F, 4F, 2F).texOffs(360, 170).addBox(4.2F, -3.2F, -8.6F, 2F, 4F, 2F).texOffs(368, 170).addBox(4.2F, -3.2F, -5F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 3.6F, -6F, 0.1745F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(224, 138).addBox(-7F, -4F, 2F, 14F, 8F, 6F).texOffs(52, 120).addBox(-5F, -6F, 2F, 10F, 12F, 6F).texOffs(84, 120).addBox(-5F, -4F, 0F, 10F, 8F, 10F).texOffs(204, 170).addBox(-1F, -9.6F, 3F, 2F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 18F, -0.1745F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(276, 156).addBox(-6F, -3F, 2F, 12F, 6F, 6F).texOffs(96, 138).addBox(-4F, -5F, 2F, 8F, 10F, 6F).texOffs(124, 138).addBox(-4F, -3F, 0F, 8F, 6F, 10F).texOffs(216, 170).addBox(-1F, -8.6F, 3F, 2F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 10F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(20, 170).addBox(-5F, -2F, 2F, 10F, 4F, 6F).texOffs(264, 138).addBox(-3F, -4F, 2F, 6F, 8F, 6F).texOffs(288, 138).addBox(-3F, -2F, 0F, 6F, 4F, 10F).texOffs(228, 170).addBox(-1F, -7.6F, 3F, 2F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 10F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(312, 156).addBox(-4F, -2F, 1F, 8F, 4F, 8F).texOffs(320, 138).addBox(-3F, -3F, 1F, 6F, 6F, 8F).texOffs(348, 138).addBox(-3F, -2F, 0F, 6F, 4F, 10F).texOffs(240, 170).addBox(-1F, -6.6F, 3F, 2F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 10F, 0F, 0F, 0F));
		tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(380, 138).addBox(-2F, -2F, 0F, 4F, 4F, 10F).texOffs(252, 170).addBox(-1F, -5.6F, 3F, 2F, 4F, 4F).texOffs(376, 170).addBox(-6.4F, -1F, 8F, 4F, 2F, 4F).texOffs(392, 170).addBox(2.4F, -1F, 8F, 4F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 10F, 0F, 0F, 0F));
		body.addOrReplaceChild("blade_back", CubeListBuilder.create().texOffs(328, 84).addBox(-2F, -19F, -1F, 4F, 18F, 2F).texOffs(128, 180).addBox(-4F, -20.6F, -1F, 8F, 2F, 2F).texOffs(264, 170).addBox(-1F, -26.2F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(6.4F, -8F, -8F, -0.2443F, 0F, 0.2793F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(408, 138).addBox(-5F, 1.6F, -3F, 10F, 8F, 6F).texOffs(124, 120).addBox(-3F, -0.4F, -3F, 6F, 12F, 6F).texOffs(148, 120).addBox(-3F, 1.6F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(-10.8F, 4F, 12.8F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(52, 170).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(440, 138).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(456, 138).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(180, 120).addBox(-6F, 6F, -10F, 12F, 4F, 14F).texOffs(408, 170).addBox(-4.52F, 8F, -13.4F, 2F, 2F, 4F).texOffs(420, 170).addBox(-1F, 8F, -13.4F, 2F, 2F, 4F).texOffs(432, 170).addBox(2.52F, 8F, -13.4F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 11.2F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(480, 138).addBox(-5F, 1.6F, -3F, 10F, 8F, 6F).texOffs(232, 120).addBox(-3F, -0.4F, -3F, 6F, 12F, 6F).texOffs(256, 120).addBox(-3F, 1.6F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(10.8F, 4F, 12.8F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(76, 170).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(0, 156).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(16, 156).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(288, 120).addBox(-6F, 6F, -10F, 12F, 4F, 14F).texOffs(444, 170).addBox(-4.52F, 8F, -13.4F, 2F, 2F, 4F).texOffs(456, 170).addBox(-1F, 8F, -13.4F, 2F, 2F, 4F).texOffs(468, 170).addBox(2.52F, 8F, -13.4F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 11.2F, 0F, 0F, 0F, 0F));
		PartDefinition front_right_leg = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(40, 156).addBox(-5F, 1.6F, -3F, 10F, 8F, 6F).texOffs(340, 120).addBox(-3F, -0.4F, -3F, 6F, 12F, 6F).texOffs(364, 120).addBox(-3F, 1.6F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(-10.8F, 4F, -12.8F, 0F, 0F, 0F));
		front_right_leg.addOrReplaceChild("front_right_leg2", CubeListBuilder.create().texOffs(100, 170).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(72, 156).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(88, 156).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(396, 120).addBox(-6F, 6F, -10F, 12F, 4F, 14F).texOffs(480, 170).addBox(-4.52F, 8F, -13.4F, 2F, 2F, 4F).texOffs(492, 170).addBox(-1F, 8F, -13.4F, 2F, 2F, 4F).texOffs(0, 180).addBox(2.52F, 8F, -13.4F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 11.2F, 0F, 0F, 0F, 0F));
		PartDefinition front_left_leg = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(112, 156).addBox(-5F, 1.6F, -3F, 10F, 8F, 6F).texOffs(448, 120).addBox(-3F, -0.4F, -3F, 6F, 12F, 6F).texOffs(472, 120).addBox(-3F, 1.6F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(10.8F, 4F, -12.8F, 0F, 0F, 0F));
		front_left_leg.addOrReplaceChild("front_left_leg2", CubeListBuilder.create().texOffs(124, 170).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(144, 156).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(160, 156).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(0, 138).addBox(-6F, 6F, -10F, 12F, 4F, 14F).texOffs(12, 180).addBox(-4.52F, 8F, -13.4F, 2F, 2F, 4F).texOffs(24, 180).addBox(-1F, 8F, -13.4F, 2F, 2F, 4F).texOffs(36, 180).addBox(2.52F, 8F, -13.4F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 11.2F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
