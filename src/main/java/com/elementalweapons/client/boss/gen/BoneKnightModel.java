// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class BoneKnightModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "cape1"},
			{"body", "cape1", "cape2"},
			{"body", "cape1", "cape2", "cape3"},
			{"body", "cape1", "cape2", "cape3", "cape4"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public BoneKnightModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(104, 0).addBox(-8F, -18F, -3F, 16F, 20F, 6F).texOffs(24, 0).addBox(-6F, -20F, -3F, 12F, 24F, 6F).texOffs(60, 0).addBox(-6F, -18F, -5F, 12F, 20F, 10F).texOffs(8, 128).addBox(-2F, -13F, -6.8F, 4F, 4F, 2F).texOffs(88, 128).addBox(-6F, -15F, -6.4F, 12F, 2F, 2F).texOffs(116, 128).addBox(-6F, -12F, -6.4F, 12F, 2F, 2F).texOffs(144, 128).addBox(-6F, -9F, -6.4F, 12F, 2F, 2F).texOffs(0, 60).addBox(-9F, 1F, -6F, 18F, 4F, 12F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(132, 92).addBox(-7F, -10F, -3F, 14F, 6F, 6F).texOffs(116, 34).addBox(-3F, -14F, -3F, 6F, 14F, 6F).texOffs(140, 34).addBox(-3F, -10F, -7F, 6F, 6F, 14F).texOffs(180, 34).addBox(-5F, -12F, -5F, 10F, 10F, 10F).texOffs(20, 128).addBox(-5F, -4F, -8.2F, 10F, 4F, 2F).texOffs(244, 118).addBox(-9F, -17F, -1F, 2F, 6F, 2F).texOffs(44, 128).addBox(-10F, -20F, -2F, 2F, 4F, 2F).texOffs(0, 128).addBox(7F, -17F, -1F, 2F, 6F, 2F).texOffs(52, 128).addBox(8F, -20F, -2F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(196, 76).addBox(-4F, 1F, -2F, 6F, 10F, 4F).texOffs(60, 60).addBox(-3F, 0F, -2F, 4F, 12F, 4F).texOffs(76, 60).addBox(-3F, 1F, -3F, 4F, 10F, 6F).texOffs(172, 92).addBox(-7F, -2F, -4F, 12F, 4F, 8F).texOffs(96, 60).addBox(-5F, -4F, -4F, 8F, 8F, 8F).texOffs(128, 60).addBox(-5F, -2F, -6F, 8F, 4F, 12F).texOffs(212, 92).addBox(-7F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(-11F, -18F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(216, 76).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(168, 60).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(184, 60).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(0, 106).addBox(-2F, 14F, -6F, 4F, 8F, 4F).texOffs(60, 128).addBox(-5F, 22F, -6F, 10F, 2F, 4F).texOffs(0, 0).addBox(-3F, 24F, -5F, 6F, 32F, 2F).texOffs(16, 0).addBox(-1F, 24F, -6.2F, 2F, 32F, 2F).texOffs(192, 106).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(16, 106).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(40, 106).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(-1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(236, 76).addBox(-2F, 1F, -2F, 6F, 10F, 4F).texOffs(204, 60).addBox(-1F, 0F, -2F, 4F, 12F, 4F).texOffs(220, 60).addBox(-1F, 1F, -3F, 4F, 10F, 6F).texOffs(68, 106).addBox(-5F, -2F, -4F, 12F, 4F, 8F).texOffs(0, 76).addBox(-3F, -4F, -4F, 8F, 8F, 8F).texOffs(32, 76).addBox(-3F, -2F, -6F, 8F, 4F, 12F).texOffs(108, 106).addBox(-1F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(11F, -18F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(0, 92).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(72, 76).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(88, 76).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(220, 106).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(140, 106).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(164, 106).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition cape1 = body.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(0, 118).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, -18F, 5.6F, 0F, 0F, 0F));
		PartDefinition cape2 = cape1.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(36, 118).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition cape3 = cape2.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(72, 118).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition cape4 = cape3.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(108, 118).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		cape4.addOrReplaceChild("cape5", CubeListBuilder.create().texOffs(144, 118).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(36, 34).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(148, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(164, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(180, 118).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(20, 92).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(44, 92).addBox(-3F, 2F, -5F, 6F, 4F, 10F), PartPose.offsetAndRotation(-4.4F, -20F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(56, 34).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(184, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(200, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(108, 76).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(76, 34).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(220, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(236, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(212, 118).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(76, 92).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(100, 92).addBox(-3F, 2F, -5F, 6F, 4F, 10F), PartPose.offsetAndRotation(4.4F, -20F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(96, 34).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(0, 34).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(16, 34).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(152, 76).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
