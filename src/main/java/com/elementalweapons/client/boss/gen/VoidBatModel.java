// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class VoidBatModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public VoidBatModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(216, 64).addBox(-5F, -4F, -3F, 10F, 8F, 6F).texOffs(132, 26).addBox(-3F, -6F, -3F, 6F, 12F, 6F).texOffs(156, 26).addBox(-3F, -4F, -5F, 6F, 8F, 10F).texOffs(12, 94).addBox(-2F, -3F, -6.2F, 4F, 6F, 2F).texOffs(216, 80).addBox(-3F, 5F, -1F, 6F, 4F, 6F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(184, 80).addBox(-5F, -7F, -6F, 10F, 6F, 6F).texOffs(116, 46).addBox(-3F, -9F, -6F, 6F, 10F, 6F).texOffs(140, 46).addBox(-3F, -7F, -8F, 6F, 6F, 10F).texOffs(240, 80).addBox(-6.4F, -16F, -2F, 4F, 8F, 2F).texOffs(0, 94).addBox(2.4F, -16F, -2F, 4F, 8F, 2F).texOffs(88, 104).addBox(-1F, -10.6F, -3F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -6F, -6F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(24, 94).addBox(-18F, -2F, -2F, 18F, 4F, 4F).texOffs(192, 0).addBox(-18F, 0F, 2F, 4F, 2F, 18F).texOffs(172, 46).addBox(-13.5F, 0F, 2F, 4F, 2F, 14F).texOffs(208, 46).addBox(-9F, 0F, 2F, 4F, 2F, 14F).texOffs(0, 26).addBox(-4.5F, 0F, 2F, 4F, 2F, 18F), PartPose.offsetAndRotation(-5F, -3F, 0F, 0F, 0F, -0.1745F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(68, 94).addBox(-18F, -2F, -2F, 18F, 4F, 4F).texOffs(0, 0).addBox(-9.46F, 0F, 2F, 2F, 2F, 24F).texOffs(104, 0).addBox(-11.62F, 0F, 2F, 2F, 2F, 20F).texOffs(188, 26).addBox(-13.78F, 0F, 2F, 2F, 2F, 16F).texOffs(0, 80).addBox(-15.94F, 0F, 2F, 2F, 2F, 12F).texOffs(0, 46).addBox(-18F, 0.6F, 2F, 4F, 2F, 16F).texOffs(28, 80).addBox(-14.4F, 0.6F, 2F, 4F, 2F, 12F).texOffs(0, 64).addBox(-10.8F, 0.6F, 2F, 4F, 2F, 14F).texOffs(60, 80).addBox(-7.2F, 0.6F, 2F, 4F, 2F, 12F).texOffs(36, 64).addBox(-3.6F, 0.6F, 2F, 4F, 2F, 14F), PartPose.offsetAndRotation(-18F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(112, 94).addBox(0F, -2F, -2F, 18F, 4F, 4F).texOffs(44, 26).addBox(0F, 0F, 2F, 4F, 2F, 18F).texOffs(72, 64).addBox(4.5F, 0F, 2F, 4F, 2F, 14F).texOffs(108, 64).addBox(9F, 0F, 2F, 4F, 2F, 14F).texOffs(88, 26).addBox(13.5F, 0F, 2F, 4F, 2F, 18F), PartPose.offsetAndRotation(5F, -3F, 0F, 0F, 0F, 0.1745F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(156, 94).addBox(0F, -2F, -2F, 18F, 4F, 4F).texOffs(52, 0).addBox(7.46F, 0F, 2F, 2F, 2F, 24F).texOffs(148, 0).addBox(9.62F, 0F, 2F, 2F, 2F, 20F).texOffs(40, 46).addBox(11.78F, 0F, 2F, 2F, 2F, 16F).texOffs(92, 80).addBox(13.94F, 0F, 2F, 2F, 2F, 12F).texOffs(76, 46).addBox(0F, 0.6F, 2F, 4F, 2F, 16F).texOffs(120, 80).addBox(3.6F, 0.6F, 2F, 4F, 2F, 12F).texOffs(144, 64).addBox(7.2F, 0.6F, 2F, 4F, 2F, 14F).texOffs(152, 80).addBox(10.8F, 0.6F, 2F, 4F, 2F, 12F).texOffs(180, 64).addBox(14.4F, 0.6F, 2F, 4F, 2F, 14F), PartPose.offsetAndRotation(18F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(200, 94).addBox(-1F, -1F, 0F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 4F, 5F, 0F, 0F, 0F));
		tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(216, 94).addBox(-1F, -1F, 0F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(232, 94).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-2.4F, 10F, 1F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(240, 94).addBox(-1F, 0F, -1F, 2F, 4F, 2F).texOffs(0, 104).addBox(-4F, 2F, -10F, 2F, 2F, 4F).texOffs(12, 104).addBox(-1F, 2F, -10F, 2F, 2F, 4F).texOffs(24, 104).addBox(2F, 2F, -10F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(36, 104).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(2.4F, 10F, 1F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(44, 104).addBox(-1F, 0F, -1F, 2F, 4F, 2F).texOffs(52, 104).addBox(-4F, 2F, -10F, 2F, 2F, 4F).texOffs(64, 104).addBox(-1F, 2F, -10F, 2F, 2F, 4F).texOffs(76, 104).addBox(2F, 2F, -10F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
