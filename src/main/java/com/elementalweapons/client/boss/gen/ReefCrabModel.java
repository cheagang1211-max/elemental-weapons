// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class ReefCrabModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"},
			{"front_right_leg"},
			{"front_right_leg", "front_right_leg2"},
			{"front_left_leg"},
			{"front_left_leg", "front_left_leg2"}
	};

	public ReefCrabModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(168, 0).addBox(-13F, -5F, -9F, 26F, 6F, 18F).texOffs(0, 0).addBox(-11F, -7F, -9F, 22F, 10F, 18F).texOffs(80, 0).addBox(-11F, -5F, -11F, 22F, 6F, 22F).texOffs(0, 28).addBox(-11F, -9.6F, -9F, 22F, 4F, 18F).texOffs(80, 28).addBox(-11F, 2F, -9F, 22F, 4F, 18F).texOffs(48, 86).addBox(-9F, -3F, -12.4F, 18F, 2F, 2F).texOffs(80, 76).addBox(-6F, -12F, -11F, 2F, 6F, 2F).texOffs(88, 76).addBox(4F, -12F, -11F, 2F, 6F, 2F).texOffs(96, 76).addBox(-7F, -15F, -12F, 4F, 4F, 4F).texOffs(112, 76).addBox(3F, -15F, -12F, 4F, 4F, 4F).texOffs(72, 64).addBox(-9F, -15F, 1F, 2F, 8F, 2F).texOffs(88, 86).addBox(-11F, -15F, 1F, 4F, 2F, 2F).texOffs(128, 76).addBox(5F, -13F, 3F, 2F, 6F, 2F).texOffs(100, 86).addBox(5F, -14F, 3F, 4F, 2F, 2F).texOffs(136, 76).addBox(-2F, -11F, 5F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(80, 64).addBox(-4F, 1F, -2F, 6F, 6F, 4F).texOffs(144, 50).addBox(-3F, 0F, -2F, 4F, 8F, 4F).texOffs(160, 50).addBox(-3F, 1F, -3F, 4F, 6F, 6F), PartPose.offsetAndRotation(-14F, -2F, -8F, -0.6981F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(100, 64).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(160, 28).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(176, 28).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(180, 50).addBox(-5F, 10F, -6F, 10F, 4F, 8F).texOffs(200, 28).addBox(-4F, 9F, -6F, 8F, 6F, 8F).texOffs(0, 50).addBox(-4F, 10F, -7F, 8F, 4F, 10F).texOffs(216, 50).addBox(-4F, 12F, -9F, 4F, 8F, 4F).texOffs(124, 64).addBox(1F, 12F, -9F, 4F, 6F, 4F), PartPose.offsetAndRotation(-1F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(140, 64).addBox(-2F, 1F, -2F, 6F, 6F, 4F).texOffs(232, 50).addBox(-1F, 0F, -2F, 4F, 8F, 4F).texOffs(0, 64).addBox(-1F, 1F, -3F, 4F, 6F, 6F), PartPose.offsetAndRotation(14F, -2F, -8F, -0.6981F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(160, 64).addBox(-4F, 2F, -2F, 8F, 6F, 4F).texOffs(36, 50).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(52, 50).addBox(-2F, 2F, -4F, 4F, 6F, 8F).texOffs(20, 64).addBox(-5F, 10F, -6F, 10F, 4F, 8F).texOffs(76, 50).addBox(-4F, 9F, -6F, 8F, 6F, 8F).texOffs(108, 50).addBox(-4F, 10F, -7F, 8F, 4F, 10F).texOffs(56, 64).addBox(0F, 12F, -9F, 4F, 8F, 4F).texOffs(184, 64).addBox(-5F, 12F, -9F, 4F, 6F, 4F), PartPose.offsetAndRotation(1F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(200, 64).addBox(-2F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(-11F, 12F, 6F, 0F, 0F, -0.4363F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(216, 64).addBox(-2F, 0F, -2F, 4F, 6F, 4F).texOffs(152, 76).addBox(-4F, 4F, -10.5F, 2F, 2F, 4F).texOffs(164, 76).addBox(-1F, 4F, -10.5F, 2F, 2F, 4F).texOffs(176, 76).addBox(2F, 4F, -10.5F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(232, 64).addBox(-2F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(11F, 12F, 6F, 0F, 0F, 0.4363F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(0, 76).addBox(-2F, 0F, -2F, 4F, 6F, 4F).texOffs(188, 76).addBox(-4F, 4F, -10.5F, 2F, 2F, 4F).texOffs(200, 76).addBox(-1F, 4F, -10.5F, 2F, 2F, 4F).texOffs(212, 76).addBox(2F, 4F, -10.5F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition front_right_leg = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(16, 76).addBox(-2F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(-11F, 12F, -4F, 0F, 0F, -0.4363F));
		front_right_leg.addOrReplaceChild("front_right_leg2", CubeListBuilder.create().texOffs(32, 76).addBox(-2F, 0F, -2F, 4F, 6F, 4F).texOffs(224, 76).addBox(-4F, 4F, -10.5F, 2F, 2F, 4F).texOffs(236, 76).addBox(-1F, 4F, -10.5F, 2F, 2F, 4F).texOffs(0, 86).addBox(2F, 4F, -10.5F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition front_left_leg = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(48, 76).addBox(-2F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(11F, 12F, -4F, 0F, 0F, 0.4363F));
		front_left_leg.addOrReplaceChild("front_left_leg2", CubeListBuilder.create().texOffs(64, 76).addBox(-2F, 0F, -2F, 4F, 6F, 4F).texOffs(12, 86).addBox(-4F, 4F, -10.5F, 2F, 2F, 4F).texOffs(24, 86).addBox(-1F, 4F, -10.5F, 2F, 2F, 4F).texOffs(36, 86).addBox(2F, 4F, -10.5F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
