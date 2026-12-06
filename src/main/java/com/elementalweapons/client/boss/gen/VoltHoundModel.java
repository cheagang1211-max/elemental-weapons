// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class VoltHoundModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "jaw"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"},
			{"front_right_leg"},
			{"front_right_leg", "front_right_leg2"},
			{"front_left_leg"},
			{"front_left_leg", "front_left_leg2"}
	};

	public VoltHoundModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(132, 0).addBox(-7F, -5F, -11F, 14F, 6F, 22F).texOffs(0, 0).addBox(-4F, -8F, -11F, 8F, 12F, 22F).texOffs(60, 0).addBox(-4F, -5F, -14F, 8F, 6F, 28F).texOffs(0, 34).addBox(-5F, 3.4F, -11F, 10F, 2F, 22F).texOffs(208, 34).addBox(-8F, -9F, -14F, 16F, 10F, 4F).texOffs(64, 34).addBox(-6F, -11F, -14F, 12F, 14F, 4F).texOffs(96, 34).addBox(-6F, -9F, -16F, 12F, 10F, 8F).texOffs(48, 84).addBox(-8F, -5F, -17F, 16F, 4F, 2F).texOffs(60, 94).addBox(-7F, -8.2F, -9F, 14F, 2F, 2F).texOffs(92, 94).addBox(-7F, -8.2F, -3F, 14F, 2F, 2F).texOffs(124, 94).addBox(-7F, -8.2F, 3F, 14F, 2F, 2F).texOffs(156, 94).addBox(-7F, -8.2F, 9F, 14F, 2F, 2F).texOffs(84, 84).addBox(-1F, -13F, -11F, 2F, 4F, 2F).texOffs(92, 84).addBox(-1F, -14F, -2F, 2F, 4F, 2F).texOffs(40, 84).addBox(-1F, -15F, 7F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, 2F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 58).addBox(-6F, -5F, -8F, 12F, 6F, 8F).texOffs(136, 34).addBox(-4F, -7F, -8F, 8F, 10F, 8F).texOffs(168, 34).addBox(-4F, -5F, -10F, 8F, 6F, 12F).texOffs(160, 72).addBox(-4F, -1F, -15F, 8F, 4F, 6F).texOffs(184, 58).addBox(-3F, -2F, -15F, 6F, 6F, 6F).texOffs(208, 58).addBox(-3F, -1F, -16F, 6F, 4F, 8F).texOffs(188, 94).addBox(-2F, -2.6F, -17.2F, 4F, 2F, 2F).texOffs(188, 72).addBox(-7F, -12F, -4F, 4F, 6F, 4F).texOffs(204, 72).addBox(3F, -12F, -4F, 4F, 6F, 4F).texOffs(100, 84).addBox(-6F, -12F, -4.2F, 2F, 4F, 2F).texOffs(108, 84).addBox(4F, -12F, -4.2F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -4F, -14F, 0F, 0F, 0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 72).addBox(-4F, -1F, -8F, 8F, 4F, 8F).texOffs(116, 84).addBox(-3F, -5F, -7F, 2F, 4F, 2F).texOffs(124, 84).addBox(1F, -5F, -7F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 3F, -8F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(220, 72).addBox(-2F, -2F, 0F, 4F, 4F, 6F).texOffs(132, 84).addBox(-1F, -4.5F, 1F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, -4F, 14F, 0.4363F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 84).addBox(-2F, -2F, 0F, 4F, 4F, 6F).texOffs(144, 84).addBox(-1F, -4F, 1F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(20, 84).addBox(-2F, -2F, 0F, 4F, 4F, 6F).texOffs(156, 84).addBox(-1F, -3.5F, 1F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(32, 72).addBox(-2F, 0.5F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-5F, 6F, 10F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(48, 72).addBox(-2F, 0.5F, -2F, 4F, 8F, 4F).texOffs(40, 58).addBox(-4F, 5F, -8F, 8F, 4F, 10F).texOffs(168, 84).addBox(-4F, 7F, -11F, 2F, 2F, 4F).texOffs(180, 84).addBox(-1F, 7F, -11F, 2F, 2F, 4F).texOffs(192, 84).addBox(2F, 7F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(64, 72).addBox(-2F, 0.5F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(5F, 6F, 10F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(80, 72).addBox(-2F, 0.5F, -2F, 4F, 8F, 4F).texOffs(76, 58).addBox(-4F, 5F, -8F, 8F, 4F, 10F).texOffs(204, 84).addBox(-4F, 7F, -11F, 2F, 2F, 4F).texOffs(216, 84).addBox(-1F, 7F, -11F, 2F, 2F, 4F).texOffs(228, 84).addBox(2F, 7F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
		PartDefinition front_right_leg = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(96, 72).addBox(-2F, 0.5F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-5F, 6F, -10F, 0F, 0F, 0F));
		front_right_leg.addOrReplaceChild("front_right_leg2", CubeListBuilder.create().texOffs(112, 72).addBox(-2F, 0.5F, -2F, 4F, 8F, 4F).texOffs(112, 58).addBox(-4F, 5F, -8F, 8F, 4F, 10F).texOffs(240, 84).addBox(-4F, 7F, -11F, 2F, 2F, 4F).texOffs(0, 94).addBox(-1F, 7F, -11F, 2F, 2F, 4F).texOffs(12, 94).addBox(2F, 7F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
		PartDefinition front_left_leg = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(128, 72).addBox(-2F, 0.5F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(5F, 6F, -10F, 0F, 0F, 0F));
		front_left_leg.addOrReplaceChild("front_left_leg2", CubeListBuilder.create().texOffs(144, 72).addBox(-2F, 0.5F, -2F, 4F, 8F, 4F).texOffs(148, 58).addBox(-4F, 5F, -8F, 8F, 4F, 10F).texOffs(24, 94).addBox(-4F, 7F, -11F, 2F, 2F, 4F).texOffs(36, 94).addBox(-1F, 7F, -11F, 2F, 2F, 4F).texOffs(48, 94).addBox(2F, 7F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
