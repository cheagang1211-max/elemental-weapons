// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class CinderImpModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "swayH1"},
			{"body", "head", "swayH1", "swayH2"},
			{"body", "head", "swayH1", "swayH2", "swayH3"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public CinderImpModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 18).addBox(-6F, -9F, -2F, 12F, 10F, 4F).texOffs(0, 0).addBox(-4F, -11F, -2F, 8F, 14F, 4F).texOffs(24, 0).addBox(-4F, -9F, -4F, 8F, 10F, 8F).texOffs(36, 32).addBox(-4F, -8F, -5.4F, 8F, 10F, 2F).texOffs(56, 32).addBox(-6F, 1F, -4F, 12F, 4F, 8F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 46).addBox(-7F, -9F, -3F, 14F, 6F, 6F).texOffs(56, 0).addBox(-4F, -12F, -3F, 8F, 12F, 6F).texOffs(84, 0).addBox(-4F, -9F, -6F, 8F, 6F, 12F).texOffs(48, 58).addBox(-8F, -16F, -1F, 4F, 6F, 4F).texOffs(64, 58).addBox(4F, -16F, -1F, 4F, 6F, 4F).texOffs(64, 70).addBox(-10F, -9F, -1F, 4F, 4F, 2F).texOffs(76, 70).addBox(6F, -9F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition swayH1 = head.addOrReplaceChild("swayH1", CubeListBuilder.create().texOffs(40, 46).addBox(-4F, -4.5F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition swayH2 = swayH1.addOrReplaceChild("swayH2", CubeListBuilder.create().texOffs(100, 58).addBox(-2F, -4.5F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F));
		swayH2.addOrReplaceChild("swayH3", CubeListBuilder.create().texOffs(88, 70).addBox(-1F, -4.5F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(72, 46).addBox(-3F, -0.5F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-8F, -9F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(88, 46).addBox(-2F, -0.5F, -2F, 4F, 8F, 4F).texOffs(96, 70).addBox(-2.6F, 6F, -5F, 2F, 2F, 4F).texOffs(108, 70).addBox(-1F, 6F, -5F, 2F, 2F, 4F).texOffs(0, 78).addBox(0.6F, 6F, -5F, 2F, 2F, 4F), PartPose.offsetAndRotation(-1F, 7F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(104, 46).addBox(-1F, -0.5F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(8F, -9F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(0, 58).addBox(-2F, -0.5F, -2F, 4F, 8F, 4F).texOffs(0, 70).addBox(-2F, 7F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(1F, 7F, 0F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(80, 58).addBox(-2F, -2F, 0F, 4F, 4F, 6F), PartPose.offsetAndRotation(0F, 4F, 4F, 0.5236F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(16, 70).addBox(-1F, -1F, 0F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(32, 70).addBox(-1F, -1F, 0F, 2F, 2F, 6F).texOffs(48, 70).addBox(-2F, -2F, 4F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 58).addBox(-2F, 0F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-3F, 6F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(32, 18).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(48, 18).addBox(-4F, 6F, -8F, 8F, 4F, 10F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(32, 58).addBox(-2F, 0F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(3F, 6F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(84, 18).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(0, 32).addBox(-4F, 6F, -8F, 8F, 4F, 10F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 128, 128);
	}
}
