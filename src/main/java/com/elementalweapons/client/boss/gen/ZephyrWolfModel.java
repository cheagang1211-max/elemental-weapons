// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class ZephyrWolfModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "jaw"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "swayS1"},
			{"body", "swayS1", "swayS2"},
			{"body", "swayS1", "swayS2", "swayS3"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"},
			{"front_right_leg"},
			{"front_right_leg", "front_right_leg2"},
			{"front_left_leg"},
			{"front_left_leg", "front_left_leg2"}
	};

	public ZephyrWolfModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(124, 0).addBox(-7F, -5F, -10F, 14F, 6F, 20F).texOffs(0, 0).addBox(-4F, -8F, -10F, 8F, 12F, 20F).texOffs(56, 0).addBox(-4F, -5F, -13F, 8F, 6F, 26F).texOffs(44, 32).addBox(-8F, -9F, -14F, 16F, 12F, 6F).texOffs(192, 0).addBox(-6F, -11F, -14F, 12F, 16F, 6F).texOffs(0, 32).addBox(-6F, -9F, -16F, 12F, 12F, 10F).texOffs(20, 80).addBox(-9F, -5F, -18F, 18F, 4F, 4F).texOffs(88, 32).addBox(-4F, -10F, -4F, 8F, 2F, 16F).texOffs(64, 80).addBox(-8.2F, -3F, -4F, 2F, 2F, 4F).texOffs(76, 80).addBox(-8.2F, -3F, 4F, 2F, 2F, 4F).texOffs(88, 80).addBox(6.2F, -3F, -4F, 2F, 2F, 4F).texOffs(100, 80).addBox(6.2F, -3F, 4F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 2F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(144, 54).addBox(-6F, -5F, -7F, 12F, 6F, 6F).texOffs(136, 32).addBox(-3F, -8F, -7F, 6F, 12F, 6F).texOffs(160, 32).addBox(-3F, -5F, -10F, 6F, 6F, 12F).texOffs(180, 54).addBox(-4F, -1F, -17F, 8F, 4F, 8F).texOffs(196, 32).addBox(-3F, -2F, -17F, 6F, 6F, 8F).texOffs(224, 32).addBox(-3F, -1F, -18F, 6F, 4F, 10F).texOffs(72, 90).addBox(-2F, -2.6F, -19.2F, 4F, 2F, 2F).texOffs(212, 54).addBox(-6.6F, -14F, -3F, 4F, 8F, 4F).texOffs(228, 54).addBox(2.6F, -14F, -3F, 4F, 8F, 4F), PartPose.offsetAndRotation(0F, -4F, -14F, 0F, 0F, 0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 68).addBox(-4F, -1F, -8F, 8F, 4F, 8F).texOffs(112, 80).addBox(-3F, -5F, -8F, 2F, 4F, 2F).texOffs(120, 80).addBox(1F, -5F, -8F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 3F, -8F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(228, 68).addBox(-4F, -3F, 1F, 8F, 6F, 4F).texOffs(32, 68).addBox(-3F, -4F, 1F, 6F, 8F, 4F).texOffs(52, 68).addBox(-3F, -3F, 0F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, -4F, 14F, -0.2618F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(76, 68).addBox(-3F, -3F, 0F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 80).addBox(-2F, -2F, 0F, 4F, 4F, 6F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		PartDefinition swayS1 = body.addOrReplaceChild("swayS1", CubeListBuilder.create().texOffs(128, 80).addBox(-3F, -1F, 0.5F, 6F, 2F, 4F), PartPose.offsetAndRotation(0F, -4F, -8F, -0.3491F, 0.2618F, 0F));
		PartDefinition swayS2 = swayS1.addOrReplaceChild("swayS2", CubeListBuilder.create().texOffs(148, 80).addBox(-2F, -1F, 0.5F, 4F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		swayS2.addOrReplaceChild("swayS3", CubeListBuilder.create().texOffs(164, 80).addBox(-2F, -1F, 0.5F, 4F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 5F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(100, 68).addBox(-2F, 0F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-5F, 8F, 10F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(116, 68).addBox(-2F, 0F, -2F, 4F, 8F, 4F).texOffs(0, 54).addBox(-4F, 4F, -8F, 8F, 4F, 10F).texOffs(180, 80).addBox(-4F, 6F, -11F, 2F, 2F, 4F).texOffs(192, 80).addBox(-1F, 6F, -11F, 2F, 2F, 4F).texOffs(204, 80).addBox(2F, 6F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(132, 68).addBox(-2F, 0F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(5F, 8F, 10F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(148, 68).addBox(-2F, 0F, -2F, 4F, 8F, 4F).texOffs(36, 54).addBox(-4F, 4F, -8F, 8F, 4F, 10F).texOffs(216, 80).addBox(-4F, 6F, -11F, 2F, 2F, 4F).texOffs(228, 80).addBox(-1F, 6F, -11F, 2F, 2F, 4F).texOffs(240, 80).addBox(2F, 6F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition front_right_leg = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(164, 68).addBox(-2F, 0F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-5F, 8F, -10F, 0F, 0F, 0F));
		front_right_leg.addOrReplaceChild("front_right_leg2", CubeListBuilder.create().texOffs(180, 68).addBox(-2F, 0F, -2F, 4F, 8F, 4F).texOffs(72, 54).addBox(-4F, 4F, -8F, 8F, 4F, 10F).texOffs(0, 90).addBox(-4F, 6F, -11F, 2F, 2F, 4F).texOffs(12, 90).addBox(-1F, 6F, -11F, 2F, 2F, 4F).texOffs(24, 90).addBox(2F, 6F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition front_left_leg = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(196, 68).addBox(-2F, 0F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(5F, 8F, -10F, 0F, 0F, 0F));
		front_left_leg.addOrReplaceChild("front_left_leg2", CubeListBuilder.create().texOffs(212, 68).addBox(-2F, 0F, -2F, 4F, 8F, 4F).texOffs(108, 54).addBox(-4F, 4F, -8F, 8F, 4F, 10F).texOffs(36, 90).addBox(-4F, 6F, -11F, 2F, 2F, 4F).texOffs(48, 90).addBox(-1F, 6F, -11F, 2F, 2F, 4F).texOffs(60, 90).addBox(2F, 6F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
