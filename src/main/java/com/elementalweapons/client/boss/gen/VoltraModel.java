// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class VoltraModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "halo"},
			{"body", "cape1"},
			{"body", "cape1", "cape2"},
			{"body", "cape1", "cape2", "cape3"},
			{"body", "cape1", "cape2", "cape3", "cape4"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5", "cape6"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public VoltraModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(172, 0).addBox(-12F, -42F, -3F, 24F, 24F, 6F).texOffs(8, 0).addBox(-8F, -46F, -3F, 16F, 32F, 6F).texOffs(52, 0).addBox(-8F, -42F, -7F, 16F, 24F, 14F).texOffs(112, 0).addBox(-10F, -44F, -5F, 20F, 28F, 10F).texOffs(320, 136).addBox(-6F, -41F, -8.6F, 12F, 10F, 2F).texOffs(328, 150).addBox(-2F, -39F, -9.4F, 4F, 6F, 2F).texOffs(112, 98).addBox(-13F, -16F, -7F, 26F, 4F, 14F).texOffs(200, 74).addBox(-12F, -17F, -7F, 24F, 6F, 14F).texOffs(276, 74).addBox(-12F, -16F, -8F, 24F, 4F, 16F).texOffs(328, 118).addBox(-12F, -9F, -4F, 24F, 6F, 8F).texOffs(356, 74).addBox(-9F, -12F, -4F, 18F, 12F, 8F).texOffs(408, 74).addBox(-9F, -9F, -7F, 18F, 6F, 14F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(280, 118).addBox(-8F, -12F, -4F, 16F, 8F, 8F).texOffs(232, 0).addBox(-4F, -16F, -4F, 8F, 16F, 8F).texOffs(264, 0).addBox(-4F, -12F, -8F, 8F, 8F, 16F).texOffs(312, 0).addBox(-6F, -14F, -6F, 12F, 12F, 12F).texOffs(472, 74).addBox(-2F, -19F, -8F, 4F, 4F, 16F).texOffs(192, 98).addBox(-11F, -17F, -2F, 2F, 10F, 8F).texOffs(212, 98).addBox(9F, -17F, -2F, 2F, 10F, 8F).texOffs(392, 118).addBox(-13F, -22F, 1F, 2F, 8F, 6F).texOffs(408, 118).addBox(11F, -22F, 1F, 2F, 8F, 6F).texOffs(452, 150).addBox(-4F, -5F, -9.6F, 8F, 2F, 2F), PartPose.offsetAndRotation(0F, -52F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(232, 98).addBox(-5F, 2F, -2F, 8F, 14F, 4F).texOffs(40, 74).addBox(-3F, 0F, -2F, 4F, 18F, 4F).texOffs(56, 74).addBox(-3F, 2F, -4F, 4F, 14F, 8F).texOffs(424, 118).addBox(-8F, -2F, -5F, 14F, 4F, 10F).texOffs(256, 98).addBox(-6F, -4F, -5F, 10F, 8F, 10F).texOffs(296, 98).addBox(-6F, -2F, -7F, 10F, 4F, 14F).texOffs(472, 118).addBox(-8F, -7F, -5F, 10F, 4F, 10F), PartPose.offsetAndRotation(-16F, -48F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(344, 98).addBox(-4F, 2F, -2F, 8F, 14F, 4F).texOffs(80, 74).addBox(-2F, 0F, -2F, 4F, 18F, 4F).texOffs(96, 74).addBox(-2F, 2F, -4F, 4F, 14F, 8F).texOffs(0, 0).addBox(-1F, -24F, -7F, 2F, 72F, 2F).texOffs(348, 136).addBox(-3F, -29F, -9F, 6F, 6F, 6F).texOffs(372, 136).addBox(-1F, -39F, -7F, 2F, 10F, 2F).texOffs(340, 150).addBox(-4F, -33F, -7F, 2F, 6F, 2F).texOffs(348, 150).addBox(2F, -33F, -7F, 2F, 6F, 2F).texOffs(380, 136).addBox(-5F, 19F, -4F, 10F, 4F, 8F).texOffs(0, 136).addBox(-4F, 18F, -4F, 8F, 6F, 8F).texOffs(32, 136).addBox(-4F, 19F, -5F, 8F, 4F, 10F), PartPose.offsetAndRotation(-1F, 18F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(368, 98).addBox(-3F, 2F, -2F, 8F, 14F, 4F).texOffs(120, 74).addBox(-1F, 0F, -2F, 4F, 18F, 4F).texOffs(136, 74).addBox(-1F, 2F, -4F, 4F, 14F, 8F).texOffs(68, 136).addBox(-6F, -2F, -5F, 14F, 4F, 10F).texOffs(392, 98).addBox(-4F, -4F, -5F, 10F, 8F, 10F).texOffs(432, 98).addBox(-4F, -2F, -7F, 10F, 4F, 14F).texOffs(116, 136).addBox(-2F, -7F, -5F, 10F, 4F, 10F), PartPose.offsetAndRotation(16F, -48F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(480, 98).addBox(-4F, 2F, -2F, 8F, 14F, 4F).texOffs(160, 74).addBox(-2F, 0F, -2F, 4F, 18F, 4F).texOffs(176, 74).addBox(-2F, 2F, -4F, 4F, 14F, 8F).texOffs(416, 136).addBox(-3F, 21F, -5F, 6F, 6F, 6F).texOffs(440, 136).addBox(-5F, 19F, -4F, 10F, 4F, 8F).texOffs(156, 136).addBox(-4F, 18F, -4F, 8F, 6F, 8F).texOffs(188, 136).addBox(-4F, 19F, -5F, 8F, 4F, 10F), PartPose.offsetAndRotation(1F, 18F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(356, 150).addBox(-3F, -3F, -1F, 6F, 6F, 2F).texOffs(372, 150).addBox(15F, -3F, -1F, 2F, 6F, 2F).texOffs(404, 150).addBox(9.3137F, 9.3137F, -1F, 4F, 4F, 2F).texOffs(380, 150).addBox(-1F, 13F, -1F, 2F, 6F, 2F).texOffs(416, 150).addBox(-13.3137F, 9.3137F, -1F, 4F, 4F, 2F).texOffs(388, 150).addBox(-17F, -3F, -1F, 2F, 6F, 2F).texOffs(428, 150).addBox(-13.3137F, -13.3137F, -1F, 4F, 4F, 2F).texOffs(396, 150).addBox(-1F, -19F, -1F, 2F, 6F, 2F).texOffs(440, 150).addBox(9.3137F, -13.3137F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -60F, 12F, 0F, 0F, 0F));
		PartDefinition cape1 = body.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(0, 150).addBox(-13F, 0F, -1F, 26F, 10F, 2F), PartPose.offsetAndRotation(0F, -44F, 9F, 0F, 0F, 0F));
		PartDefinition cape2 = cape1.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(56, 150).addBox(-13F, 0F, -1F, 26F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape3 = cape2.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(112, 150).addBox(-13F, 0F, -1F, 26F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape4 = cape3.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(168, 150).addBox(-13F, 0F, -1F, 26F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape5 = cape4.addOrReplaceChild("cape5", CubeListBuilder.create().texOffs(224, 150).addBox(-12F, 0F, -1F, 24F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		cape5.addOrReplaceChild("cape6", CubeListBuilder.create().texOffs(276, 150).addBox(-12F, 0F, -1F, 24F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 98).addBox(-5F, 2F, -3F, 10F, 14F, 6F).texOffs(360, 0).addBox(-3F, 0F, -3F, 6F, 18F, 6F).texOffs(384, 0).addBox(-3F, 2F, -5F, 6F, 14F, 10F).texOffs(224, 136).addBox(-7F, 2F, -5F, 14F, 4F, 10F).texOffs(0, 118).addBox(-5F, 0F, -5F, 10F, 8F, 10F).texOffs(40, 118).addBox(-5F, 2F, -7F, 10F, 4F, 14F), PartPose.offsetAndRotation(-6F, -32F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(32, 98).addBox(-4F, 2F, -2F, 8F, 16F, 4F).texOffs(416, 0).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(432, 0).addBox(-2F, 2F, -4F, 4F, 16F, 8F).texOffs(88, 118).addBox(-6F, 16F, -10F, 12F, 4F, 14F), PartPose.offsetAndRotation(0F, 18F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(56, 98).addBox(-5F, 2F, -3F, 10F, 14F, 6F).texOffs(456, 0).addBox(-3F, 0F, -3F, 6F, 18F, 6F).texOffs(480, 0).addBox(-3F, 2F, -5F, 6F, 14F, 10F).texOffs(272, 136).addBox(-7F, 2F, -5F, 14F, 4F, 10F).texOffs(140, 118).addBox(-5F, 0F, -5F, 10F, 8F, 10F).texOffs(180, 118).addBox(-5F, 2F, -7F, 10F, 4F, 14F), PartPose.offsetAndRotation(6F, -32F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(88, 98).addBox(-4F, 2F, -2F, 8F, 16F, 4F).texOffs(0, 74).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(16, 74).addBox(-2F, 2F, -4F, 4F, 16F, 8F).texOffs(228, 118).addBox(-6F, 16F, -10F, 12F, 4F, 14F), PartPose.offsetAndRotation(0F, 18F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
