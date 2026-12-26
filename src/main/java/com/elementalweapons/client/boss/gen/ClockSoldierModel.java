// 자동 생성 파일 (tools/bossgen/chronos.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class ClockSoldierModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "spin_key"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public ClockSoldierModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(124, 0).addBox(-8F, -18F, -3F, 16F, 20F, 6F).texOffs(44, 0).addBox(-6F, -20F, -3F, 12F, 24F, 6F).texOffs(80, 0).addBox(-6F, -18F, -5F, 12F, 20F, 10F).texOffs(192, 122).addBox(-9F, -17.8F, -5F, 18F, 2F, 10F).texOffs(0, 122).addBox(-9F, 0.8F, -5F, 18F, 4F, 10F).texOffs(200, 148).addBox(-2F, 0.8F, -6.6F, 4F, 4F, 2F).texOffs(236, 148).addBox(-5F, -13.8F, -6F, 2F, 2F, 2F).texOffs(244, 148).addBox(-5F, -9F, -6F, 2F, 2F, 2F).texOffs(0, 160).addBox(-5F, -4.2F, -6F, 2F, 2F, 2F).texOffs(8, 160).addBox(3F, -13.8F, -6F, 2F, 2F, 2F).texOffs(16, 160).addBox(3F, -9F, -6F, 2F, 2F, 2F).texOffs(24, 160).addBox(3F, -4.2F, -6F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 136).addBox(-6F, -9.4F, -3F, 12F, 6F, 6F).texOffs(212, 62).addBox(-3F, -12.4F, -3F, 6F, 12F, 6F).texOffs(0, 88).addBox(-3F, -9.4F, -6F, 6F, 6F, 12F).texOffs(56, 122).addBox(-7F, -20.2F, -4F, 14F, 6F, 8F).texOffs(136, 62).addBox(-4F, -23.2F, -4F, 8F, 12F, 8F).texOffs(168, 62).addBox(-4F, -20.2F, -7F, 8F, 6F, 14F).texOffs(36, 88).addBox(-7F, -12.6F, -10F, 14F, 2F, 16F).texOffs(84, 148).addBox(-3F, -20.2F, -8.6F, 6F, 6F, 2F).texOffs(100, 148).addBox(-1F, -27.8F, -6.2F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(100, 122).addBox(-4F, 1F, -2F, 6F, 10F, 4F).texOffs(96, 88).addBox(-3F, 0F, -2F, 4F, 12F, 4F).texOffs(112, 88).addBox(-3F, 1F, -3F, 4F, 10F, 6F).texOffs(36, 136).addBox(-7F, -2F, -4F, 12F, 4F, 8F).texOffs(132, 88).addBox(-5F, -4F, -4F, 8F, 8F, 8F).texOffs(164, 88).addBox(-5F, -2F, -6F, 8F, 4F, 12F).texOffs(76, 136).addBox(-7F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(-10.8F, -17.2F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(120, 122).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(204, 88).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(220, 88).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(0, 0).addBox(-1F, -14F, -5F, 2F, 60F, 2F).texOffs(108, 148).addBox(-3F, 47F, -7F, 6F, 2F, 6F).texOffs(140, 122).addBox(-2F, 49F, -5F, 4F, 12F, 2F).texOffs(212, 148).addBox(-1F, 60.8F, -5F, 2F, 4F, 2F).texOffs(220, 148).addBox(-2F, -15.8F, -6F, 4F, 2F, 4F).texOffs(28, 148).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(108, 136).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(132, 136).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(-1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(152, 122).addBox(-2F, 1F, -2F, 6F, 10F, 4F).texOffs(240, 88).addBox(-1F, 0F, -2F, 4F, 12F, 4F).texOffs(0, 106).addBox(-1F, 1F, -3F, 4F, 10F, 6F).texOffs(160, 136).addBox(-5F, -2F, -4F, 12F, 4F, 8F).texOffs(20, 106).addBox(-3F, -4F, -4F, 8F, 8F, 8F).texOffs(52, 106).addBox(-3F, -2F, -6F, 8F, 4F, 12F).texOffs(200, 136).addBox(-1F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(10.8F, -17.2F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(172, 122).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(92, 106).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(108, 106).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(8, 0).addBox(3F, 0F, -8F, 2F, 16F, 16F).texOffs(128, 106).addBox(4.2F, 4F, -4F, 2F, 8F, 8F).texOffs(132, 148).addBox(5.4F, 6F, -2F, 2F, 4F, 4F).texOffs(56, 148).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(232, 136).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(0, 148).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(1F, 12F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("spin_key", CubeListBuilder.create().texOffs(144, 148).addBox(-1F, -1F, -5F, 2F, 2F, 6F).texOffs(160, 148).addBox(-8.8F, -3F, 0.2F, 8F, 6F, 2F).texOffs(180, 148).addBox(0.8F, -3F, 0.2F, 8F, 6F, 2F), PartPose.offsetAndRotation(0F, -9.2F, 9.2F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(56, 62).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(168, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(184, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F), PartPose.offsetAndRotation(-4.2F, -20F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(76, 62).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(204, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(220, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(148, 106).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(96, 62).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(240, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(0, 62).addBox(-2F, 1F, -3F, 4F, 20F, 6F), PartPose.offsetAndRotation(4.2F, -20F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(116, 62).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(20, 62).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(36, 62).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(192, 106).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
