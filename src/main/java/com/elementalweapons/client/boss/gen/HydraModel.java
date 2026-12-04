// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class HydraModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "neckh1x1"},
			{"body", "neckh1x1", "neckh1x2"},
			{"body", "neckh1x1", "neckh1x2", "neckh1x3"},
			{"body", "neckh1x1", "neckh1x2", "neckh1x3", "neckh1x4"},
			{"body", "neckh1x1", "neckh1x2", "neckh1x3", "neckh1x4", "head1"},
			{"body", "neckh1x1", "neckh1x2", "neckh1x3", "neckh1x4", "head1", "jawh1"},
			{"body", "neckh2x1"},
			{"body", "neckh2x1", "neckh2x2"},
			{"body", "neckh2x1", "neckh2x2", "neckh2x3"},
			{"body", "neckh2x1", "neckh2x2", "neckh2x3", "neckh2x4"},
			{"body", "neckh2x1", "neckh2x2", "neckh2x3", "neckh2x4", "head2"},
			{"body", "neckh2x1", "neckh2x2", "neckh2x3", "neckh2x4", "head2", "jawh2"},
			{"body", "neckh3x1"},
			{"body", "neckh3x1", "neckh3x2"},
			{"body", "neckh3x1", "neckh3x2", "neckh3x3"},
			{"body", "neckh3x1", "neckh3x2", "neckh3x3", "neckh3x4"},
			{"body", "neckh3x1", "neckh3x2", "neckh3x3", "neckh3x4", "head3"},
			{"body", "neckh3x1", "neckh3x2", "neckh3x3", "neckh3x4", "head3", "jawh3"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5", "tail6"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"},
			{"front_right_leg"},
			{"front_right_leg", "front_right_leg2"},
			{"front_left_leg"},
			{"front_left_leg", "front_left_leg2"}
	};

	public HydraModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(96, 60).addBox(-18F, -6F, -16F, 36F, 12F, 32F).texOffs(0, 0).addBox(-10F, -14F, -16F, 20F, 28F, 32F).texOffs(104, 0).addBox(-10F, -6F, -24F, 20F, 12F, 48F).texOffs(240, 0).addBox(-14F, -10F, -20F, 28F, 20F, 40F).texOffs(232, 60).addBox(-14F, 12F, -20F, 28F, 4F, 40F).texOffs(376, 0).addBox(-20F, -6F, -22F, 4F, 4F, 44F).texOffs(0, 60).addBox(16F, -6F, -22F, 4F, 4F, 44F).texOffs(212, 228).addBox(-2F, -20F, -18F, 4F, 6F, 4F).texOffs(228, 228).addBox(-2F, -20.5F, -9F, 4F, 6F, 4F).texOffs(452, 202).addBox(-2F, -21F, 0F, 4F, 8F, 4F).texOffs(468, 202).addBox(-2F, -21.5F, 9F, 4F, 8F, 4F).texOffs(484, 202).addBox(-2F, -22F, 18F, 4F, 8F, 4F).texOffs(372, 228).addBox(-14F, -16F, -10F, 4F, 4F, 4F).texOffs(388, 228).addBox(10F, -16F, 2F, 4F, 4F, 4F).texOffs(404, 228).addBox(-10F, -16F, 14F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, -4F, 0F, 0F, 0F, 0F));
		PartDefinition neckh1x1 = body.addOrReplaceChild("neckh1x1", CubeListBuilder.create().texOffs(0, 216).addBox(-6F, -9F, -3F, 12F, 6F, 6F).texOffs(180, 130).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(204, 130).addBox(-3F, -9F, -6F, 6F, 6F, 12F).texOffs(36, 216).addBox(-3F, -11F, 6F, 6F, 10F, 2F), PartPose.offsetAndRotation(-20F, -12F, -12F, -0.0873F, 0F, -0.5236F));
		PartDefinition neckh1x2 = neckh1x1.addOrReplaceChild("neckh1x2", CubeListBuilder.create().texOffs(52, 216).addBox(-6F, -9F, -3F, 12F, 6F, 6F).texOffs(240, 130).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(264, 130).addBox(-3F, -9F, -6F, 6F, 6F, 12F).texOffs(88, 216).addBox(-3F, -11F, 5.6667F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition neckh1x3 = neckh1x2.addOrReplaceChild("neckh1x3", CubeListBuilder.create().texOffs(172, 186).addBox(-5F, -10F, -3F, 10F, 8F, 6F).texOffs(300, 130).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(324, 130).addBox(-3F, -10F, -5F, 6F, 8F, 10F).texOffs(104, 216).addBox(-3F, -11F, 5.3333F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition neckh1x4 = neckh1x3.addOrReplaceChild("neckh1x4", CubeListBuilder.create().texOffs(204, 186).addBox(-5F, -10F, -3F, 10F, 8F, 6F).texOffs(356, 130).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(380, 130).addBox(-3F, -10F, -5F, 6F, 8F, 10F).texOffs(120, 216).addBox(-3F, -11F, 5F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition head1 = neckh1x4.addOrReplaceChild("head1", CubeListBuilder.create().texOffs(236, 186).addBox(-7F, -5F, -10F, 14F, 6F, 8F).texOffs(44, 108).addBox(-4F, -8F, -10F, 8F, 12F, 8F).texOffs(76, 108).addBox(-4F, -5F, -13F, 8F, 6F, 14F).texOffs(136, 216).addBox(-5F, -2F, -22F, 10F, 4F, 8F).texOffs(352, 168).addBox(-3F, -4F, -22F, 6F, 8F, 8F).texOffs(380, 168).addBox(-3F, -2F, -24F, 6F, 4F, 12F).texOffs(468, 228).addBox(-4F, 4F, -23F, 2F, 4F, 2F).texOffs(476, 228).addBox(0F, 4F, -23F, 2F, 4F, 2F).texOffs(172, 216).addBox(-1F, -11F, -8F, 2F, 4F, 8F).texOffs(484, 228).addBox(-10F, -10F, 2F, 4F, 4F, 2F).texOffs(496, 228).addBox(6F, -10F, 2F, 4F, 4F, 2F).texOffs(0, 240).addBox(-2F, -13F, 2F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -12F, -4F, 0F, 0F, 0F));
		head1.addOrReplaceChild("jawh1", CubeListBuilder.create().texOffs(120, 108).addBox(-6F, 0F, -16F, 12F, 4F, 16F).texOffs(12, 240).addBox(-5F, -4F, -15F, 2F, 4F, 2F).texOffs(20, 240).addBox(-1F, -4F, -15F, 2F, 4F, 2F).texOffs(28, 240).addBox(3F, -4F, -15F, 2F, 4F, 2F).texOffs(192, 216).addBox(-4F, -1F, -11F, 8F, 2F, 10F), PartPose.offsetAndRotation(0F, 4F, -4F, 0.2618F, 0F, 0F));
		PartDefinition neckh2x1 = body.addOrReplaceChild("neckh2x1", CubeListBuilder.create().texOffs(228, 216).addBox(-6F, -9F, -3F, 12F, 6F, 6F).texOffs(412, 130).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(436, 130).addBox(-3F, -9F, -6F, 6F, 6F, 12F).texOffs(264, 216).addBox(-3F, -11F, 6F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, -12F, -0.2618F, 0F, 0F));
		PartDefinition neckh2x2 = neckh2x1.addOrReplaceChild("neckh2x2", CubeListBuilder.create().texOffs(280, 216).addBox(-6F, -9F, -3F, 12F, 6F, 6F).texOffs(472, 130).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(0, 150).addBox(-3F, -9F, -6F, 6F, 6F, 12F).texOffs(316, 216).addBox(-3F, -11F, 5.6667F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition neckh2x3 = neckh2x2.addOrReplaceChild("neckh2x3", CubeListBuilder.create().texOffs(280, 186).addBox(-5F, -10F, -3F, 10F, 8F, 6F).texOffs(36, 150).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(60, 150).addBox(-3F, -10F, -5F, 6F, 8F, 10F).texOffs(332, 216).addBox(-3F, -11F, 5.3333F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition neckh2x4 = neckh2x3.addOrReplaceChild("neckh2x4", CubeListBuilder.create().texOffs(312, 186).addBox(-5F, -10F, -3F, 10F, 8F, 6F).texOffs(92, 150).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(116, 150).addBox(-3F, -10F, -5F, 6F, 8F, 10F).texOffs(348, 216).addBox(-3F, -11F, 5F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition head2 = neckh2x4.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(344, 186).addBox(-7F, -5F, -10F, 14F, 6F, 8F).texOffs(176, 108).addBox(-4F, -8F, -10F, 8F, 12F, 8F).texOffs(208, 108).addBox(-4F, -5F, -13F, 8F, 6F, 14F).texOffs(364, 216).addBox(-5F, -2F, -22F, 10F, 4F, 8F).texOffs(416, 168).addBox(-3F, -4F, -22F, 6F, 8F, 8F).texOffs(444, 168).addBox(-3F, -2F, -24F, 6F, 4F, 12F).texOffs(36, 240).addBox(-4F, 4F, -23F, 2F, 4F, 2F).texOffs(44, 240).addBox(0F, 4F, -23F, 2F, 4F, 2F).texOffs(400, 216).addBox(-1F, -11F, -8F, 2F, 4F, 8F).texOffs(52, 240).addBox(-10F, -10F, 2F, 4F, 4F, 2F).texOffs(64, 240).addBox(6F, -10F, 2F, 4F, 4F, 2F).texOffs(76, 240).addBox(-2F, -13F, 2F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -12F, -4F, 0F, 0F, 0F));
		head2.addOrReplaceChild("jawh2", CubeListBuilder.create().texOffs(252, 108).addBox(-6F, 0F, -16F, 12F, 4F, 16F).texOffs(88, 240).addBox(-5F, -4F, -15F, 2F, 4F, 2F).texOffs(96, 240).addBox(-1F, -4F, -15F, 2F, 4F, 2F).texOffs(104, 240).addBox(3F, -4F, -15F, 2F, 4F, 2F).texOffs(420, 216).addBox(-4F, -1F, -11F, 8F, 2F, 10F), PartPose.offsetAndRotation(0F, 4F, -4F, 0.2618F, 0F, 0F));
		PartDefinition neckh3x1 = body.addOrReplaceChild("neckh3x1", CubeListBuilder.create().texOffs(456, 216).addBox(-6F, -9F, -3F, 12F, 6F, 6F).texOffs(148, 150).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(172, 150).addBox(-3F, -9F, -6F, 6F, 6F, 12F).texOffs(492, 216).addBox(-3F, -11F, 6F, 6F, 10F, 2F), PartPose.offsetAndRotation(20F, -12F, -12F, -0.0873F, 0F, 0.5236F));
		PartDefinition neckh3x2 = neckh3x1.addOrReplaceChild("neckh3x2", CubeListBuilder.create().texOffs(0, 228).addBox(-6F, -9F, -3F, 12F, 6F, 6F).texOffs(208, 150).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(232, 150).addBox(-3F, -9F, -6F, 6F, 6F, 12F).texOffs(36, 228).addBox(-3F, -11F, 5.6667F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition neckh3x3 = neckh3x2.addOrReplaceChild("neckh3x3", CubeListBuilder.create().texOffs(388, 186).addBox(-5F, -10F, -3F, 10F, 8F, 6F).texOffs(268, 150).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(292, 150).addBox(-3F, -10F, -5F, 6F, 8F, 10F).texOffs(52, 228).addBox(-3F, -11F, 5.3333F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition neckh3x4 = neckh3x3.addOrReplaceChild("neckh3x4", CubeListBuilder.create().texOffs(420, 186).addBox(-5F, -10F, -3F, 10F, 8F, 6F).texOffs(324, 150).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(348, 150).addBox(-3F, -10F, -5F, 6F, 8F, 10F).texOffs(68, 228).addBox(-3F, -11F, 5F, 6F, 10F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition head3 = neckh3x4.addOrReplaceChild("head3", CubeListBuilder.create().texOffs(452, 186).addBox(-7F, -5F, -10F, 14F, 6F, 8F).texOffs(308, 108).addBox(-4F, -8F, -10F, 8F, 12F, 8F).texOffs(340, 108).addBox(-4F, -5F, -13F, 8F, 6F, 14F).texOffs(84, 228).addBox(-5F, -2F, -22F, 10F, 4F, 8F).texOffs(480, 168).addBox(-3F, -4F, -22F, 6F, 8F, 8F).texOffs(0, 186).addBox(-3F, -2F, -24F, 6F, 4F, 12F).texOffs(112, 240).addBox(-4F, 4F, -23F, 2F, 4F, 2F).texOffs(120, 240).addBox(0F, 4F, -23F, 2F, 4F, 2F).texOffs(120, 228).addBox(-1F, -11F, -8F, 2F, 4F, 8F).texOffs(128, 240).addBox(-10F, -10F, 2F, 4F, 4F, 2F).texOffs(140, 240).addBox(6F, -10F, 2F, 4F, 4F, 2F).texOffs(152, 240).addBox(-2F, -13F, 2F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -12F, -4F, 0F, 0F, 0F));
		head3.addOrReplaceChild("jawh3", CubeListBuilder.create().texOffs(384, 108).addBox(-6F, 0F, -16F, 12F, 4F, 16F).texOffs(164, 240).addBox(-5F, -4F, -15F, 2F, 4F, 2F).texOffs(172, 240).addBox(-1F, -4F, -15F, 2F, 4F, 2F).texOffs(180, 240).addBox(3F, -4F, -15F, 2F, 4F, 2F).texOffs(140, 228).addBox(-4F, -1F, -11F, 8F, 2F, 10F), PartPose.offsetAndRotation(0F, 4F, -4F, 0.2618F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(380, 150).addBox(-9F, -6F, 3F, 18F, 12F, 6F).texOffs(368, 60).addBox(-6F, -9F, 3F, 12F, 18F, 6F).texOffs(404, 60).addBox(-6F, -6F, 0F, 12F, 12F, 12F).texOffs(420, 228).addBox(-2F, -13F, 4F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 24F, 0F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(36, 186).addBox(-8F, -5F, 3F, 16F, 10F, 6F).texOffs(452, 60).addBox(-5F, -8F, 3F, 10F, 16F, 6F).texOffs(0, 108).addBox(-5F, -5F, 0F, 10F, 10F, 12F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(176, 228).addBox(-6F, -3F, 3F, 12F, 6F, 6F).texOffs(428, 150).addBox(-3F, -6F, 3F, 6F, 12F, 6F).texOffs(452, 150).addBox(-3F, -3F, 0F, 6F, 6F, 12F).texOffs(436, 228).addBox(-2F, -10.2F, 4F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(0, 202).addBox(-5F, -3F, 2F, 10F, 6F, 8F).texOffs(0, 168).addBox(-3F, -5F, 2F, 6F, 10F, 8F).texOffs(28, 168).addBox(-3F, -3F, 0F, 6F, 6F, 12F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition tail5 = tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(36, 202).addBox(-3F, -2F, 1F, 6F, 4F, 10F).texOffs(80, 186).addBox(-2F, -3F, 1F, 4F, 6F, 10F).texOffs(108, 186).addBox(-2F, -2F, 0F, 4F, 4F, 12F).texOffs(452, 228).addBox(-2F, -7.4F, 4F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		tail5.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(140, 186).addBox(-2F, -2F, 0F, 4F, 4F, 12F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(68, 202).addBox(-6F, 2F, -4F, 12F, 6F, 8F).texOffs(64, 168).addBox(-4F, 0F, -4F, 8F, 10F, 8F).texOffs(96, 168).addBox(-4F, 2F, -6F, 8F, 6F, 12F), PartPose.offsetAndRotation(-16F, 6F, 16F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(244, 228).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(108, 202).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(132, 202).addBox(-3F, 2F, -5F, 6F, 4F, 10F).texOffs(440, 108).addBox(-7F, 4F, -11F, 14F, 4F, 16F).texOffs(188, 240).addBox(-5F, 6F, -14F, 2F, 2F, 4F).texOffs(200, 240).addBox(-1F, 6F, -14F, 2F, 2F, 4F).texOffs(212, 240).addBox(3F, 6F, -14F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(164, 202).addBox(-6F, 2F, -4F, 12F, 6F, 8F).texOffs(136, 168).addBox(-4F, 0F, -4F, 8F, 10F, 8F).texOffs(168, 168).addBox(-4F, 2F, -6F, 8F, 6F, 12F), PartPose.offsetAndRotation(16F, 6F, 16F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(276, 228).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(204, 202).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(228, 202).addBox(-3F, 2F, -5F, 6F, 4F, 10F).texOffs(0, 130).addBox(-7F, 4F, -11F, 14F, 4F, 16F).texOffs(224, 240).addBox(-5F, 6F, -14F, 2F, 2F, 4F).texOffs(236, 240).addBox(-1F, 6F, -14F, 2F, 2F, 4F).texOffs(248, 240).addBox(3F, 6F, -14F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition front_right_leg = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(260, 202).addBox(-6F, 2F, -4F, 12F, 6F, 8F).texOffs(208, 168).addBox(-4F, 0F, -4F, 8F, 10F, 8F).texOffs(240, 168).addBox(-4F, 2F, -6F, 8F, 6F, 12F), PartPose.offsetAndRotation(-16F, 6F, -16F, 0F, 0F, 0F));
		front_right_leg.addOrReplaceChild("front_right_leg2", CubeListBuilder.create().texOffs(308, 228).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(300, 202).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(324, 202).addBox(-3F, 2F, -5F, 6F, 4F, 10F).texOffs(60, 130).addBox(-7F, 4F, -11F, 14F, 4F, 16F).texOffs(260, 240).addBox(-5F, 6F, -14F, 2F, 2F, 4F).texOffs(272, 240).addBox(-1F, 6F, -14F, 2F, 2F, 4F).texOffs(284, 240).addBox(3F, 6F, -14F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition front_left_leg = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(356, 202).addBox(-6F, 2F, -4F, 12F, 6F, 8F).texOffs(280, 168).addBox(-4F, 0F, -4F, 8F, 10F, 8F).texOffs(312, 168).addBox(-4F, 2F, -6F, 8F, 6F, 12F), PartPose.offsetAndRotation(16F, 6F, -16F, 0F, 0F, 0F));
		front_left_leg.addOrReplaceChild("front_left_leg2", CubeListBuilder.create().texOffs(340, 228).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(396, 202).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(420, 202).addBox(-3F, 2F, -5F, 6F, 4F, 10F).texOffs(120, 130).addBox(-7F, 4F, -11F, 14F, 4F, 16F).texOffs(296, 240).addBox(-5F, 6F, -14F, 2F, 2F, 4F).texOffs(308, 240).addBox(-1F, 6F, -14F, 2F, 2F, 4F).texOffs(320, 240).addBox(3F, 6F, -14F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
