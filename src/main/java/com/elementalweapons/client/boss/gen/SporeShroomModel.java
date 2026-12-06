// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class SporeShroomModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "cap"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public SporeShroomModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(208, 26).addBox(-6F, -5F, -3F, 12F, 10F, 6F).texOffs(152, 0).addBox(-3F, -8F, -3F, 6F, 16F, 6F).texOffs(176, 0).addBox(-3F, -5F, -6F, 6F, 10F, 12F).texOffs(152, 26).addBox(-7F, 5F, -7F, 14F, 4F, 14F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(0, 26).addBox(-11F, -6F, -9F, 22F, 4F, 18F).texOffs(0, 0).addBox(-9F, -8F, -9F, 18F, 8F, 18F).texOffs(72, 0).addBox(-9F, -6F, -11F, 18F, 4F, 22F).texOffs(0, 48).addBox(-7F, -9.4F, -7F, 14F, 2F, 14F).texOffs(80, 26).addBox(-9F, -0.4F, -9F, 18F, 2F, 18F).texOffs(56, 64).addBox(-10F, -10.2F, -6F, 4F, 2F, 4F).texOffs(72, 64).addBox(4F, -10.2F, 0F, 4F, 2F, 4F).texOffs(88, 64).addBox(-4F, -10.2F, 6F, 4F, 2F, 4F).texOffs(32, 64).addBox(10.2F, -7F, -6F, 2F, 4F, 4F).texOffs(44, 64).addBox(-12.2F, -7F, 2F, 2F, 4F, 4F).texOffs(104, 64).addBox(0F, -7F, -12.2F, 4F, 4F, 2F).texOffs(116, 64).addBox(-5F, -11F, -1F, 2F, 2F, 2F).texOffs(124, 64).addBox(3F, -12F, 1F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(128, 48).addBox(-3F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(-7F, -2F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(144, 48).addBox(-2F, 0F, -2F, 4F, 6F, 4F).texOffs(160, 48).addBox(-2F, 6F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(-1F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(176, 48).addBox(-1F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(7F, -2F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(192, 48).addBox(-2F, 0F, -2F, 4F, 6F, 4F).texOffs(208, 48).addBox(-2F, 6F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(1F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(224, 48).addBox(-2F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(-3F, 12F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(240, 48).addBox(-2F, 0F, -2F, 4F, 6F, 4F).texOffs(56, 48).addBox(-4F, 2F, -8F, 8F, 4F, 10F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 64).addBox(-2F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(3F, 12F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(16, 64).addBox(-2F, 0F, -2F, 4F, 6F, 4F).texOffs(92, 48).addBox(-4F, 2F, -8F, 8F, 4F, 10F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
