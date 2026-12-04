// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class SphinxModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5"},
			{"halo"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"},
			{"front_right_leg"},
			{"front_right_leg", "front_right_leg2"},
			{"front_left_leg"},
			{"front_left_leg", "front_left_leg2"}
	};

	public SphinxModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 56).addBox(-14F, -4F, -16F, 28F, 8F, 32F).texOffs(0, 0).addBox(-6F, -12F, -16F, 12F, 24F, 32F).texOffs(88, 0).addBox(-6F, -4F, -24F, 12F, 8F, 48F).texOffs(208, 0).addBox(-10F, -8F, -20F, 20F, 16F, 40F).texOffs(0, 178).addBox(-14F, -15F, -25F, 28F, 14F, 6F).texOffs(0, 128).addBox(-11F, -18F, -25F, 22F, 20F, 6F).texOffs(56, 128).addBox(-11F, -15F, -28F, 22F, 14F, 12F).texOffs(168, 216).addBox(-12F, -15F, -27F, 24F, 6F, 6F).texOffs(172, 178).addBox(-9F, -18F, -27F, 18F, 12F, 6F).texOffs(220, 178).addBox(-9F, -15F, -30F, 18F, 6F, 12F).texOffs(404, 216).addBox(-4F, -16F, -31.4F, 8F, 8F, 2F).texOffs(328, 0).addBox(-10F, 12F, -20F, 20F, 2F, 40F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(324, 198).addBox(-8F, -12F, -6F, 16F, 8F, 8F).texOffs(252, 128).addBox(-4F, -16F, -6F, 8F, 16F, 8F).texOffs(284, 128).addBox(-4F, -12F, -10F, 8F, 8F, 16F).texOffs(332, 128).addBox(-6F, -14F, -8F, 12F, 12F, 12F).texOffs(424, 216).addBox(-2F, 0F, -11F, 4F, 8F, 2F).texOffs(228, 216).addBox(-11F, -13F, -1F, 22F, 6F, 6F).texOffs(380, 128).addBox(-5F, -19F, -1F, 10F, 18F, 6F).texOffs(412, 128).addBox(-5F, -13F, -7F, 10F, 6F, 18F).texOffs(0, 154).addBox(-8F, -16F, -4F, 16F, 12F, 12F).texOffs(56, 154).addBox(-13F, -6F, -6F, 4F, 16F, 8F).texOffs(80, 154).addBox(9F, -6F, -6F, 4F, 16F, 8F).texOffs(280, 178).addBox(-10F, -20F, -8F, 20F, 2F, 16F).texOffs(24, 230).addBox(-2F, -23F, -10F, 4F, 6F, 2F).texOffs(372, 198).addBox(-3F, 2F, 7F, 6F, 12F, 4F), PartPose.offsetAndRotation(0F, -20F, -26F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(36, 230).addBox(-32F, -2F, -2F, 32F, 4F, 4F).texOffs(408, 56).addBox(-32F, 0F, 2F, 8F, 2F, 30F).texOffs(104, 154).addBox(-24F, 0F, 2F, 8F, 2F, 22F).texOffs(164, 154).addBox(-16F, 0F, 2F, 8F, 2F, 22F).texOffs(0, 96).addBox(-8F, 0F, 2F, 8F, 2F, 30F), PartPose.offsetAndRotation(-12F, -12F, -8F, -0.3491F, -0.3491F, -0.8727F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(108, 230).addBox(-32F, -2F, -2F, 32F, 4F, 4F).texOffs(120, 56).addBox(-17F, 0F, 2F, 2F, 2F, 36F).texOffs(272, 56).addBox(-21.8F, 0F, 2F, 2F, 2F, 32F).texOffs(228, 96).addBox(-26.6F, 0F, 2F, 2F, 2F, 28F).texOffs(288, 96).addBox(-32F, 0.6F, 2F, 8F, 2F, 28F).texOffs(224, 154).addBox(-24F, 0.6F, 2F, 8F, 2F, 22F).texOffs(124, 128).addBox(-16F, 0.6F, 2F, 8F, 2F, 24F).texOffs(68, 178).addBox(-8F, 0.6F, 2F, 8F, 2F, 18F), PartPose.offsetAndRotation(-32F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(180, 230).addBox(0F, -2F, -2F, 32F, 4F, 4F).texOffs(76, 96).addBox(0F, 0F, 2F, 8F, 2F, 30F).texOffs(284, 154).addBox(8F, 0F, 2F, 8F, 2F, 22F).texOffs(344, 154).addBox(16F, 0F, 2F, 8F, 2F, 22F).texOffs(152, 96).addBox(24F, 0F, 2F, 8F, 2F, 30F), PartPose.offsetAndRotation(12F, -12F, -8F, -0.3491F, 0.3491F, 0.8727F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(252, 230).addBox(0F, -2F, -2F, 32F, 4F, 4F).texOffs(196, 56).addBox(15F, 0F, 2F, 2F, 2F, 36F).texOffs(340, 56).addBox(19.8F, 0F, 2F, 2F, 2F, 32F).texOffs(360, 96).addBox(24.6F, 0F, 2F, 2F, 2F, 28F).texOffs(420, 96).addBox(0F, 0.6F, 2F, 8F, 2F, 28F).texOffs(404, 154).addBox(8F, 0.6F, 2F, 8F, 2F, 22F).texOffs(188, 128).addBox(16F, 0.6F, 2F, 8F, 2F, 24F).texOffs(120, 178).addBox(24F, 0.6F, 2F, 8F, 2F, 18F), PartPose.offsetAndRotation(32F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(284, 216).addBox(-2F, -2F, 0F, 4F, 4F, 8F), PartPose.offsetAndRotation(0F, -4F, 24F, -0.5236F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(308, 216).addBox(-2F, -2F, 0F, 4F, 4F, 8F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(332, 216).addBox(-2F, -2F, 0F, 4F, 4F, 8F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(356, 216).addBox(-2F, -2F, 0F, 4F, 4F, 8F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(380, 216).addBox(-2F, -2F, 0F, 4F, 4F, 8F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		root.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(352, 178).addBox(-8F, -8F, -1F, 16F, 16F, 2F).texOffs(324, 230).addBox(12F, -2F, -1F, 4F, 4F, 2F).texOffs(336, 230).addBox(7.8995F, 7.8995F, -1F, 4F, 4F, 2F).texOffs(348, 230).addBox(-2F, 12F, -1F, 4F, 4F, 2F).texOffs(360, 230).addBox(-11.8995F, 7.8995F, -1F, 4F, 4F, 2F).texOffs(372, 230).addBox(-16F, -2F, -1F, 4F, 4F, 2F).texOffs(384, 230).addBox(-11.8995F, -11.8995F, -1F, 4F, 4F, 2F).texOffs(396, 230).addBox(-2F, -16F, -1F, 4F, 4F, 2F).texOffs(408, 230).addBox(7.8995F, -11.8995F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -76F, -18F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(392, 198).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(388, 178).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(412, 178).addBox(-3F, 2F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(-10F, 2F, 18F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(436, 216).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(424, 198).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(440, 198).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(444, 178).addBox(-6F, 6F, -10F, 12F, 4F, 14F).texOffs(420, 230).addBox(-4.2F, 8F, -13F, 2F, 2F, 4F).texOffs(432, 230).addBox(-1F, 8F, -13F, 2F, 2F, 4F).texOffs(444, 230).addBox(2.2F, 8F, -13F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(464, 198).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(0, 198).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(24, 198).addBox(-3F, 2F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(10F, 2F, 18F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(460, 216).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(496, 198).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(0, 216).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(56, 198).addBox(-6F, 6F, -10F, 12F, 4F, 14F).texOffs(456, 230).addBox(-4.2F, 8F, -13F, 2F, 2F, 4F).texOffs(468, 230).addBox(-1F, 8F, -13F, 2F, 2F, 4F).texOffs(480, 230).addBox(2.2F, 8F, -13F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition front_right_leg = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(24, 216).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(108, 198).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(132, 198).addBox(-3F, 2F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(-10F, 2F, -18F, 0F, 0F, 0F));
		front_right_leg.addOrReplaceChild("front_right_leg2", CubeListBuilder.create().texOffs(484, 216).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(56, 216).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(72, 216).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(164, 198).addBox(-6F, 6F, -10F, 12F, 4F, 14F).texOffs(492, 230).addBox(-4.2F, 8F, -13F, 2F, 2F, 4F).texOffs(0, 240).addBox(-1F, 8F, -13F, 2F, 2F, 4F).texOffs(12, 240).addBox(2.2F, 8F, -13F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition front_left_leg = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(96, 216).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(216, 198).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(240, 198).addBox(-3F, 2F, -5F, 6F, 8F, 10F), PartPose.offsetAndRotation(10F, 2F, -18F, 0F, 0F, 0F));
		front_left_leg.addOrReplaceChild("front_left_leg2", CubeListBuilder.create().texOffs(0, 230).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(128, 216).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(144, 216).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(272, 198).addBox(-6F, 6F, -10F, 12F, 4F, 14F).texOffs(24, 240).addBox(-4.2F, 8F, -13F, 2F, 2F, 4F).texOffs(36, 240).addBox(-1F, 8F, -13F, 2F, 2F, 4F).texOffs(48, 240).addBox(2.2F, 8F, -13F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
