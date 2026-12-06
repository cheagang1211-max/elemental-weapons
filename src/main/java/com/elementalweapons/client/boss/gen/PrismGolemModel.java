// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class PrismGolemModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public PrismGolemModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 68).addBox(-14F, -15F, -3F, 28F, 14F, 6F).texOffs(416, 0).addBox(-8F, -21F, -3F, 16F, 26F, 6F).texOffs(0, 36).addBox(-8F, -15F, -9F, 16F, 14F, 18F).texOffs(68, 36).addBox(-11F, -18F, -6F, 22F, 20F, 12F).texOffs(380, 126).addBox(-4F, -14F, -10.2F, 8F, 8F, 2F).texOffs(0, 108).addBox(-12F, 3F, -7F, 24F, 4F, 14F).texOffs(68, 68).addBox(-11F, 2F, -7F, 22F, 6F, 14F).texOffs(140, 68).addBox(-11F, 3F, -8F, 22F, 4F, 16F).texOffs(88, 126).addBox(-10F, -31F, 2F, 4F, 10F, 4F).texOffs(188, 108).addBox(-2F, -34F, 4F, 4F, 12F, 4F).texOffs(104, 126).addBox(6F, -31F, 2F, 4F, 10F, 4F).texOffs(400, 126).addBox(-6F, -27F, 6F, 4F, 6F, 4F).texOffs(416, 126).addBox(2F, -27F, 6F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(120, 126).addBox(-7F, -8F, -6F, 14F, 6F, 8F).texOffs(216, 68).addBox(-4F, -11F, -6F, 8F, 12F, 8F).texOffs(248, 68).addBox(-4F, -8F, -9F, 8F, 6F, 14F).texOffs(228, 126).addBox(-3F, -15F, -3F, 6F, 6F, 6F).texOffs(432, 126).addBox(-7F, -14F, 0F, 4F, 4F, 4F).texOffs(448, 126).addBox(3F, -14F, 0F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, -22F, -2F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(204, 108).addBox(-6F, 2F, -3F, 10F, 10F, 6F).texOffs(292, 68).addBox(-4F, 0F, -3F, 6F, 14F, 6F).texOffs(316, 68).addBox(-4F, 2F, -5F, 6F, 10F, 10F).texOffs(236, 108).addBox(-9F, -2F, -6F, 16F, 4F, 12F).texOffs(348, 68).addBox(-7F, -4F, -6F, 12F, 8F, 12F).texOffs(396, 68).addBox(-7F, -2F, -8F, 12F, 4F, 16F).texOffs(292, 108).addBox(-9F, -7F, -6F, 12F, 4F, 12F), PartPose.offsetAndRotation(-18F, -18F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(164, 126).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(76, 108).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(100, 108).addBox(-3F, 2F, -5F, 6F, 8F, 10F).texOffs(0, 88).addBox(-14F, 36F, -6F, 28F, 8F, 12F).texOffs(0, 0).addBox(-6F, 28F, -6F, 12F, 24F, 12F).texOffs(48, 0).addBox(-6F, 36F, -14F, 12F, 8F, 28F).texOffs(128, 0).addBox(-10F, 32F, -10F, 20F, 16F, 20F).texOffs(316, 126).addBox(-8F, 28F, -16.8F, 16F, 8F, 4F).texOffs(292, 126).addBox(-16F, 44F, -10F, 8F, 8F, 4F).texOffs(340, 108).addBox(-14F, 42F, -10F, 4F, 12F, 4F).texOffs(356, 108).addBox(-14F, 44F, -12F, 4F, 8F, 8F), PartPose.offsetAndRotation(-1F, 14F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(380, 108).addBox(-4F, 2F, -3F, 10F, 10F, 6F).texOffs(80, 88).addBox(-2F, 0F, -3F, 6F, 14F, 6F).texOffs(104, 88).addBox(-2F, 2F, -5F, 6F, 10F, 10F).texOffs(412, 108).addBox(-7F, -2F, -6F, 16F, 4F, 12F).texOffs(136, 88).addBox(-5F, -4F, -6F, 12F, 8F, 12F).texOffs(184, 88).addBox(-5F, -2F, -8F, 12F, 4F, 16F).texOffs(0, 126).addBox(-3F, -7F, -6F, 12F, 4F, 12F), PartPose.offsetAndRotation(18F, -18F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(196, 126).addBox(-5F, 2F, -3F, 10F, 8F, 6F).texOffs(132, 108).addBox(-3F, 0F, -3F, 6F, 12F, 6F).texOffs(156, 108).addBox(-3F, 2F, -5F, 6F, 8F, 10F).texOffs(240, 88).addBox(-14F, 36F, -6F, 28F, 8F, 12F).texOffs(208, 0).addBox(-6F, 28F, -6F, 12F, 24F, 12F).texOffs(256, 0).addBox(-6F, 36F, -14F, 12F, 8F, 28F).texOffs(336, 0).addBox(-10F, 32F, -10F, 20F, 16F, 20F).texOffs(316, 126).addBox(-8F, 28F, -16.8F, 16F, 8F, 4F).texOffs(356, 126).addBox(-16F, 44F, -10F, 8F, 8F, 4F).texOffs(48, 126).addBox(-14F, 42F, -10F, 4F, 12F, 4F).texOffs(64, 126).addBox(-14F, 44F, -12F, 4F, 8F, 8F), PartPose.offsetAndRotation(1F, 14F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(424, 36).addBox(-5F, 2F, -3F, 10F, 16F, 6F).texOffs(248, 36).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(272, 36).addBox(-3F, 2F, -5F, 6F, 16F, 10F), PartPose.offsetAndRotation(-7F, -18F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(360, 36).addBox(-5F, 2F, -3F, 10F, 18F, 6F).texOffs(136, 36).addBox(-3F, 0F, -3F, 6F, 22F, 6F).texOffs(160, 36).addBox(-3F, 2F, -5F, 6F, 18F, 10F).texOffs(320, 88).addBox(-7F, 18F, -11F, 14F, 4F, 16F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(456, 36).addBox(-5F, 2F, -3F, 10F, 16F, 6F).texOffs(304, 36).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(328, 36).addBox(-3F, 2F, -5F, 6F, 16F, 10F), PartPose.offsetAndRotation(7F, -18F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(392, 36).addBox(-5F, 2F, -3F, 10F, 18F, 6F).texOffs(192, 36).addBox(-3F, 0F, -3F, 6F, 22F, 6F).texOffs(216, 36).addBox(-3F, 2F, -5F, 6F, 18F, 10F).texOffs(380, 88).addBox(-7F, 18F, -11F, 14F, 4F, 16F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
