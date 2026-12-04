// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class IgnisModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "neck1"},
			{"body", "neck1", "neck2"},
			{"body", "neck1", "neck2", "neck3"},
			{"body", "neck1", "neck2", "neck3", "head"},
			{"body", "neck1", "neck2", "neck3", "head", "jaw"},
			{"body", "neck1", "neck2", "neck3", "head", "hornL1"},
			{"body", "neck1", "neck2", "neck3", "head", "hornL1", "hornL2"},
			{"body", "neck1", "neck2", "neck3", "head", "hornL1", "hornL2", "hornL3"},
			{"body", "neck1", "neck2", "neck3", "head", "hornR1"},
			{"body", "neck1", "neck2", "neck3", "head", "hornR1", "hornR2"},
			{"body", "neck1", "neck2", "neck3", "head", "hornR1", "hornR2", "hornR3"},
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
			{"left_leg", "left_leg2"},
			{"front_right_leg"},
			{"front_right_leg", "front_right_leg2"},
			{"front_left_leg"},
			{"front_left_leg", "front_left_leg2"}
	};

	public IgnisModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 62).addBox(-16F, -5F, -18F, 32F, 10F, 36F).texOffs(0, 0).addBox(-8F, -13F, -18F, 16F, 26F, 36F).texOffs(104, 0).addBox(-8F, -5F, -26F, 16F, 10F, 52F).texOffs(240, 0).addBox(-12F, -9F, -22F, 24F, 18F, 44F).texOffs(376, 0).addBox(-12F, 10F, -22F, 24F, 4F, 44F).texOffs(0, 294).addBox(-14F, -15F, -25F, 28F, 4F, 14F).texOffs(0, 274).addBox(-13F, -16F, -25F, 26F, 6F, 14F).texOffs(80, 274).addBox(-13F, -15F, -26F, 26F, 4F, 16F).texOffs(64, 248).addBox(-18F, -10F, -22F, 8F, 12F, 12F).texOffs(224, 186).addBox(-16F, -12F, -22F, 4F, 16F, 12F).texOffs(256, 186).addBox(-16F, -10F, -24F, 4F, 12F, 16F).texOffs(104, 248).addBox(10F, -10F, -22F, 8F, 12F, 12F).texOffs(296, 186).addBox(12F, -12F, -22F, 4F, 16F, 12F).texOffs(328, 186).addBox(12F, -10F, -24F, 4F, 12F, 16F).texOffs(84, 108).addBox(-17F, 1F, -17F, 34F, 6F, 34F).texOffs(136, 62).addBox(-14F, -2F, -17F, 28F, 12F, 34F).texOffs(260, 62).addBox(-14F, 1F, -20F, 28F, 6F, 40F).texOffs(420, 346).addBox(-2F, -17F, -24F, 4F, 4F, 4F).texOffs(436, 346).addBox(-2F, -18F, -16.6667F, 4F, 4F, 4F).texOffs(340, 346).addBox(-2F, -19F, -9.3333F, 4F, 6F, 4F).texOffs(412, 330).addBox(-2F, -20F, -2F, 4F, 8F, 4F).texOffs(428, 330).addBox(-2F, -21F, 5.3333F, 4F, 8F, 4F).texOffs(444, 330).addBox(-2F, -22F, 12.6667F, 4F, 8F, 4F).texOffs(32, 330).addBox(-2F, -23F, 20F, 4F, 10F, 4F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		PartDefinition neck1 = body.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(216, 312).addBox(-8F, -5F, -9F, 16F, 10F, 6F).texOffs(144, 248).addBox(-5F, -8F, -9F, 10F, 16F, 6F).texOffs(176, 248).addBox(-5F, -5F, -12F, 10F, 10F, 12F).texOffs(412, 358).addBox(-1F, -12F, -3F, 2F, 4F, 2F).texOffs(420, 358).addBox(-1F, -12F, -11F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -6F, -24F, -0.2094F, 0F, 0F));
		PartDefinition neck2 = neck1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(48, 330).addBox(-7F, -4F, -9F, 14F, 8F, 6F).texOffs(164, 274).addBox(-4F, -7F, -9F, 8F, 14F, 6F).texOffs(192, 274).addBox(-4F, -4F, -12F, 8F, 8F, 12F).texOffs(428, 358).addBox(-1F, -11F, -3F, 2F, 4F, 2F).texOffs(436, 358).addBox(-1F, -11F, -11F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, -12F, 0F, 0F, 0F));
		PartDefinition neck3 = neck2.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(460, 330).addBox(-6F, -3F, -9F, 12F, 6F, 6F).texOffs(84, 294).addBox(-3F, -6F, -9F, 6F, 12F, 6F).texOffs(108, 294).addBox(-3F, -3F, -12F, 6F, 6F, 12F).texOffs(444, 358).addBox(-1F, -10F, -3F, 2F, 4F, 2F).texOffs(452, 358).addBox(-1F, -10F, -11F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, -12F, 0F, 0F, 0F));
		PartDefinition head = neck3.addOrReplaceChild("head", CubeListBuilder.create().texOffs(232, 274).addBox(-10F, -6F, -14F, 20F, 8F, 12F).texOffs(368, 186).addBox(-6F, -10F, -14F, 12F, 16F, 12F).texOffs(416, 186).addBox(-6F, -6F, -18F, 12F, 8F, 20F).texOffs(0, 220).addBox(-8F, -8F, -16F, 16F, 12F, 16F).texOffs(144, 294).addBox(-8F, -2F, -30F, 16F, 6F, 12F).texOffs(220, 248).addBox(-6F, -4F, -30F, 12F, 10F, 12F).texOffs(268, 248).addBox(-6F, -2F, -32F, 12F, 6F, 16F).texOffs(260, 312).addBox(-11F, -9F, -18F, 22F, 4F, 12F).texOffs(224, 366).addBox(-5F, -5F, -33F, 2F, 2F, 2F).texOffs(232, 366).addBox(3F, -5F, -33F, 2F, 2F, 2F).texOffs(88, 330).addBox(-12F, -1F, -10F, 2F, 6F, 8F).texOffs(108, 330).addBox(10F, -1F, -10F, 2F, 6F, 8F).texOffs(460, 358).addBox(-7F, 6F, -31F, 2F, 4F, 2F).texOffs(468, 358).addBox(-3F, 6F, -31F, 2F, 4F, 2F).texOffs(476, 358).addBox(1F, 6F, -31F, 2F, 4F, 2F).texOffs(484, 358).addBox(5F, 6F, -31F, 2F, 4F, 2F).texOffs(200, 294).addBox(-6F, 4F, -28F, 12F, 2F, 16F), PartPose.offsetAndRotation(0F, 0F, -12F, 0F, 0F, 0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(64, 220).addBox(-8F, 0F, -24F, 16F, 4F, 24F).texOffs(492, 358).addBox(-7F, -4F, -22F, 2F, 4F, 2F).texOffs(500, 358).addBox(-3F, -4F, -22F, 2F, 4F, 2F).texOffs(0, 366).addBox(1F, -4F, -22F, 2F, 4F, 2F).texOffs(8, 366).addBox(5F, -4F, -22F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 6F, -4F, 0F, 0F, 0F));
		PartDefinition hornL1 = head.addOrReplaceChild("hornL1", CubeListBuilder.create().texOffs(496, 330).addBox(-2F, -8F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(6F, -8F, 4F, -0.9599F, 0F, 0F));
		PartDefinition hornL2 = hornL1.addOrReplaceChild("hornL2", CubeListBuilder.create().texOffs(0, 346).addBox(-2F, -8F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(0F, -7F, 0F, -0.6109F, 0F, 0F));
		hornL2.addOrReplaceChild("hornL3", CubeListBuilder.create().texOffs(452, 346).addBox(-1F, -6F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, -7F, 0F, -0.6109F, 0F, 0F));
		PartDefinition hornR1 = head.addOrReplaceChild("hornR1", CubeListBuilder.create().texOffs(16, 346).addBox(-2F, -8F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-6F, -8F, 4F, -0.9599F, 0F, 0F));
		PartDefinition hornR2 = hornR1.addOrReplaceChild("hornR2", CubeListBuilder.create().texOffs(32, 346).addBox(-2F, -8F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(0F, -7F, 0F, -0.6109F, 0F, 0F));
		hornR2.addOrReplaceChild("hornR3", CubeListBuilder.create().texOffs(460, 346).addBox(-1F, -6F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, -7F, 0F, -0.6109F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(328, 312).addBox(-8F, -5F, 3F, 16F, 10F, 6F).texOffs(324, 248).addBox(-5F, -8F, 3F, 10F, 16F, 6F).texOffs(356, 248).addBox(-5F, -5F, 0F, 10F, 10F, 12F).texOffs(468, 346).addBox(-1F, -14F, 1F, 2F, 6F, 2F).texOffs(476, 346).addBox(-1F, -14F, 9F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, -4F, 24F, -0.1396F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(128, 330).addBox(-7F, -4F, 3F, 14F, 8F, 6F).texOffs(296, 274).addBox(-4F, -7F, 3F, 8F, 14F, 6F).texOffs(324, 274).addBox(-4F, -4F, 0F, 8F, 8F, 12F).texOffs(484, 346).addBox(-1F, -12.4F, 1F, 2F, 6F, 2F).texOffs(492, 346).addBox(-1F, -12.4F, 9F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(48, 346).addBox(-6F, -3F, 3F, 12F, 6F, 6F).texOffs(256, 294).addBox(-3F, -6F, 3F, 6F, 12F, 6F).texOffs(280, 294).addBox(-3F, -3F, 0F, 6F, 6F, 12F).texOffs(16, 366).addBox(-1F, -10.8F, 1F, 2F, 4F, 2F).texOffs(24, 366).addBox(-1F, -10.8F, 9F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(168, 330).addBox(-5F, -3F, 2F, 10F, 6F, 8F).texOffs(316, 294).addBox(-3F, -5F, 2F, 6F, 10F, 8F).texOffs(344, 294).addBox(-3F, -3F, 0F, 6F, 6F, 12F).texOffs(32, 366).addBox(-1F, -9.2F, 1F, 2F, 4F, 2F).texOffs(40, 366).addBox(-1F, -9.2F, 9F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail5 = tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(84, 346).addBox(-4F, -2F, 2F, 8F, 4F, 8F).texOffs(372, 312).addBox(-2F, -4F, 2F, 4F, 8F, 8F).texOffs(396, 312).addBox(-2F, -2F, 0F, 4F, 4F, 12F).texOffs(48, 366).addBox(-1F, -7.6F, 1F, 2F, 4F, 2F).texOffs(56, 366).addBox(-1F, -7.6F, 9F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail6 = tail5.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(204, 330).addBox(-3F, -2F, 1F, 6F, 4F, 10F).texOffs(428, 312).addBox(-2F, -3F, 1F, 4F, 6F, 10F).texOffs(456, 312).addBox(-2F, -2F, 0F, 4F, 4F, 12F).texOffs(64, 366).addBox(-1F, -6F, 1F, 2F, 4F, 2F).texOffs(72, 366).addBox(-1F, -6F, 9F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		tail6.addOrReplaceChild("tail7", CubeListBuilder.create().texOffs(0, 330).addBox(-2F, -2F, 0F, 4F, 4F, 12F).texOffs(240, 366).addBox(-1F, -4.4F, 1F, 2F, 2F, 2F).texOffs(248, 366).addBox(-1F, -4.4F, 9F, 2F, 2F, 2F).texOffs(0, 358).addBox(-5F, -2F, 10F, 10F, 4F, 4F).texOffs(116, 346).addBox(-3F, -4F, 10F, 6F, 8F, 4F).texOffs(136, 346).addBox(-3F, -2F, 8F, 6F, 4F, 8F).texOffs(164, 346).addBox(-3F, -7F, 13F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(28, 358).addBox(-34F, -2F, -2F, 34F, 4F, 4F).texOffs(372, 108).addBox(-34F, 0F, 2F, 8F, 2F, 34F).texOffs(144, 220).addBox(-25.5F, 0F, 2F, 8F, 2F, 24F).texOffs(208, 220).addBox(-17F, 0F, 2F, 8F, 2F, 24F).texOffs(0, 150).addBox(-8.5F, 0F, 2F, 8F, 2F, 34F), PartPose.offsetAndRotation(-12F, -12F, -12F, 0F, 0.1745F, -0.6981F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(104, 358).addBox(-34F, -2F, -2F, 34F, 4F, 4F).texOffs(396, 62).addBox(-18F, 0F, 2F, 2F, 2F, 40F).texOffs(220, 108).addBox(-23.1F, 0F, 2F, 2F, 2F, 36F).texOffs(252, 150).addBox(-28.2F, 0F, 2F, 2F, 2F, 32F).texOffs(320, 150).addBox(-34F, 0.6F, 2F, 8F, 2F, 32F).texOffs(272, 220).addBox(-25.5F, 0.6F, 2F, 8F, 2F, 24F).texOffs(80, 186).addBox(-17F, 0.6F, 2F, 8F, 2F, 28F).texOffs(400, 248).addBox(-8.5F, 0.6F, 2F, 8F, 2F, 20F).texOffs(180, 358).addBox(-38F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-34F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(196, 358).addBox(0F, -2F, -2F, 34F, 4F, 4F).texOffs(84, 150).addBox(0F, 0F, 2F, 8F, 2F, 34F).texOffs(336, 220).addBox(8.5F, 0F, 2F, 8F, 2F, 24F).texOffs(400, 220).addBox(17F, 0F, 2F, 8F, 2F, 24F).texOffs(168, 150).addBox(25.5F, 0F, 2F, 8F, 2F, 34F), PartPose.offsetAndRotation(12F, -12F, -12F, 0F, -0.1745F, 0.6981F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(272, 358).addBox(0F, -2F, -2F, 34F, 4F, 4F).texOffs(0, 108).addBox(16F, 0F, 2F, 2F, 2F, 40F).texOffs(296, 108).addBox(21.1F, 0F, 2F, 2F, 2F, 36F).texOffs(400, 150).addBox(26.2F, 0F, 2F, 2F, 2F, 32F).texOffs(0, 186).addBox(0F, 0.6F, 2F, 8F, 2F, 32F).texOffs(0, 248).addBox(8.5F, 0.6F, 2F, 8F, 2F, 24F).texOffs(152, 186).addBox(17F, 0.6F, 2F, 8F, 2F, 28F).texOffs(456, 248).addBox(25.5F, 0.6F, 2F, 8F, 2F, 20F).texOffs(348, 358).addBox(34F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(34F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(188, 346).addBox(-6F, 3F, -3F, 12F, 6F, 6F).texOffs(380, 294).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(404, 294).addBox(-3F, 3F, -6F, 6F, 6F, 12F), PartPose.offsetAndRotation(-12F, 4F, 18F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(356, 346).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(236, 330).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(260, 330).addBox(-3F, 2F, -5F, 6F, 4F, 10F).texOffs(364, 274).addBox(-7F, 4F, -11F, 14F, 4F, 16F).texOffs(80, 366).addBox(-5F, 6F, -14F, 2F, 2F, 4F).texOffs(92, 366).addBox(-1F, 6F, -14F, 2F, 2F, 4F).texOffs(104, 366).addBox(3F, 6F, -14F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(224, 346).addBox(-6F, 3F, -3F, 12F, 6F, 6F).texOffs(440, 294).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(464, 294).addBox(-3F, 3F, -6F, 6F, 6F, 12F), PartPose.offsetAndRotation(12F, 4F, 18F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(388, 346).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(292, 330).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(316, 330).addBox(-3F, 2F, -5F, 6F, 4F, 10F).texOffs(424, 274).addBox(-7F, 4F, -11F, 14F, 4F, 16F).texOffs(116, 366).addBox(-5F, 6F, -14F, 2F, 2F, 4F).texOffs(128, 366).addBox(-1F, 6F, -14F, 2F, 2F, 4F).texOffs(140, 366).addBox(3F, 6F, -14F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition front_right_leg = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(348, 330).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(0, 312).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(24, 312).addBox(-3F, 2F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(-12F, 4F, -16F, 0F, 0F, 0F));
		front_right_leg.addOrReplaceChild("front_right_leg2", CubeListBuilder.create().texOffs(364, 358).addBox(-4F, 2F, -2F, 8F, 4F, 4F).texOffs(260, 346).addBox(-2F, 0F, -2F, 4F, 8F, 4F).texOffs(276, 346).addBox(-2F, 2F, -4F, 4F, 4F, 8F).texOffs(56, 312).addBox(-6F, 4F, -10F, 12F, 4F, 14F).texOffs(152, 366).addBox(-4.2F, 6F, -13F, 2F, 2F, 4F).texOffs(164, 366).addBox(-1F, 6F, -13F, 2F, 2F, 4F).texOffs(176, 366).addBox(2.2F, 6F, -13F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition front_left_leg = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(380, 330).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(108, 312).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(132, 312).addBox(-3F, 2F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(12F, 4F, -16F, 0F, 0F, 0F));
		front_left_leg.addOrReplaceChild("front_left_leg2", CubeListBuilder.create().texOffs(388, 358).addBox(-4F, 2F, -2F, 8F, 4F, 4F).texOffs(300, 346).addBox(-2F, 0F, -2F, 4F, 8F, 4F).texOffs(316, 346).addBox(-2F, 2F, -4F, 4F, 4F, 8F).texOffs(164, 312).addBox(-6F, 4F, -10F, 12F, 4F, 14F).texOffs(188, 366).addBox(-4.2F, 6F, -13F, 2F, 2F, 4F).texOffs(200, 366).addBox(-1F, 6F, -13F, 2F, 2F, 4F).texOffs(212, 366).addBox(2.2F, 6F, -13F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
