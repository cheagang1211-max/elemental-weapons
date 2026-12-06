// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class StormCallerModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "ring"},
			{"body", "ring", "sc0"},
			{"body", "ring", "sc1"},
			{"body", "ring", "sc2"},
			{"body", "ring", "sc3"},
			{"body", "ring", "sc4"},
			{"body", "ring", "sc5"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public StormCallerModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(88, 0).addBox(-8F, -18F, -3F, 16F, 20F, 6F).texOffs(8, 0).addBox(-6F, -20F, -3F, 12F, 24F, 6F).texOffs(44, 0).addBox(-6F, -18F, -5F, 12F, 20F, 10F).texOffs(228, 50).addBox(-2F, -20F, -6.4F, 4F, 20F, 2F).texOffs(132, 142).addBox(-2F, -14F, -6.8F, 4F, 4F, 2F).texOffs(144, 76).addBox(-9F, -21F, -6F, 18F, 4F, 12F).texOffs(204, 76).addBox(-9F, 7F, -3F, 18F, 10F, 6F).texOffs(0, 76).addBox(-6F, 4F, -3F, 12F, 16F, 6F).texOffs(36, 76).addBox(-6F, 7F, -6F, 12F, 10F, 12F).texOffs(88, 114).addBox(-10F, 18.6F, -6F, 20F, 2F, 12F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(152, 114).addBox(-6F, -10F, -4F, 12F, 6F, 6F).texOffs(84, 76).addBox(-3F, -13F, -4F, 6F, 12F, 6F).texOffs(108, 76).addBox(-3F, -10F, -7F, 6F, 6F, 12F).texOffs(0, 98).addBox(-8F, -12F, -3F, 16F, 8F, 8F).texOffs(20, 50).addBox(-4F, -16F, -3F, 8F, 16F, 8F).texOffs(52, 50).addBox(-4F, -12F, -7F, 8F, 8F, 16F).texOffs(100, 50).addBox(-6F, -14F, -5F, 12F, 12F, 12F).texOffs(188, 114).addBox(-4F, -19F, 1F, 8F, 4F, 8F).texOffs(152, 142).addBox(-8F, -2F, -9.4F, 16F, 2F, 2F).texOffs(188, 142).addBox(-1F, -18.2F, -5F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(48, 98).addBox(-3F, 0F, -2F, 4F, 12F, 4F).texOffs(0, 130).addBox(-7F, -2F, -4F, 12F, 4F, 8F).texOffs(64, 98).addBox(-5F, -4F, -4F, 8F, 8F, 8F).texOffs(96, 98).addBox(-5F, -2F, -6F, 8F, 4F, 12F).texOffs(40, 130).addBox(-7F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(-10F, -18F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(136, 98).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(0, 0).addBox(-1F, -16F, -5F, 2F, 48F, 2F).texOffs(84, 142).addBox(-3F, -19F, -7F, 6F, 2F, 6F).texOffs(72, 130).addBox(-3F, -25F, -7F, 6F, 6F, 6F).texOffs(108, 142).addBox(-4F, -30F, -5F, 2F, 6F, 2F).texOffs(144, 142).addBox(2F, -28F, -5F, 2F, 4F, 2F).texOffs(28, 142).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(96, 130).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(120, 130).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(-1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(152, 98).addBox(-1F, 0F, -2F, 4F, 12F, 4F).texOffs(148, 130).addBox(-5F, -2F, -4F, 12F, 4F, 8F).texOffs(168, 98).addBox(-3F, -4F, -4F, 8F, 8F, 8F).texOffs(200, 98).addBox(-3F, -2F, -6F, 8F, 4F, 12F).texOffs(188, 130).addBox(-1F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(10F, -18F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(240, 98).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(116, 142).addBox(-2F, 14F, -4F, 4F, 4F, 4F).texOffs(56, 142).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(220, 130).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(0, 142).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition ring = body.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -4F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("sc0", CubeListBuilder.create().texOffs(196, 142).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(16F, 0F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("sc1", CubeListBuilder.create().texOffs(204, 142).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(8F, 3.4641F, 13.8564F, 0F, 1.0472F, 0F));
		ring.addOrReplaceChild("sc2", CubeListBuilder.create().texOffs(212, 142).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-8F, 3.4641F, 13.8564F, 0F, 2.0944F, 0F));
		ring.addOrReplaceChild("sc3", CubeListBuilder.create().texOffs(220, 142).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-16F, 0F, 0F, 0F, 3.1416F, 0F));
		ring.addOrReplaceChild("sc4", CubeListBuilder.create().texOffs(228, 142).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-8F, -3.4641F, -13.8564F, 0F, 4.1888F, 0F));
		ring.addOrReplaceChild("sc5", CubeListBuilder.create().texOffs(236, 142).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(8F, -3.4641F, -13.8564F, 0F, 5.236F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(148, 50).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(132, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(148, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F), PartPose.offsetAndRotation(-4F, -20F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(168, 50).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(168, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(184, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(0, 114).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(188, 50).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(204, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(220, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F), PartPose.offsetAndRotation(4F, -20F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(208, 50).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(240, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(0, 50).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(44, 114).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
