// 자동 생성 파일 (tools/bossgen/chronos.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class TimeWraithModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "halo"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5"},
			{"body", "swayA1"},
			{"body", "swayA1", "swayA2"},
			{"body", "swayB1"},
			{"body", "swayB1", "swayB2"},
			{"body", "swayC1"},
			{"body", "swayC1", "swayC2"}
	};

	public TimeWraithModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(80, 0).addBox(-8F, -16F, -3F, 16F, 20F, 6F).texOffs(0, 0).addBox(-6F, -18F, -3F, 12F, 24F, 6F).texOffs(36, 0).addBox(-6F, -16F, -5F, 12F, 20F, 10F).texOffs(84, 30).addBox(-9F, -19.2F, -6F, 18F, 4F, 12F).texOffs(120, 104).addBox(-3F, -11.8F, -6.8F, 6F, 6F, 2F).texOffs(136, 50).addBox(-8F, 4.2F, -6F, 16F, 2F, 12F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 80).addBox(-6F, -9.8F, -3F, 12F, 6F, 6F).texOffs(24, 30).addBox(-3F, -12.8F, -3F, 6F, 12F, 6F).texOffs(48, 30).addBox(-3F, -9.8F, -6F, 6F, 6F, 12F).texOffs(192, 50).addBox(-8F, -11.2F, -1F, 16F, 8F, 6F).texOffs(124, 0).addBox(-4F, -15.2F, -1F, 8F, 16F, 6F).texOffs(152, 0).addBox(-4F, -11.2F, -5F, 8F, 8F, 14F).texOffs(196, 0).addBox(-6F, -13.2F, -3F, 12F, 12F, 10F).texOffs(144, 30).addBox(-6F, -18F, -2F, 12F, 4F, 12F).texOffs(188, 92).addBox(-3F, -20.8F, 3.8F, 6F, 4F, 6F).texOffs(72, 114).addBox(-7F, -15.4F, -6.6F, 14F, 2F, 2F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(36, 80).addBox(-4F, 1F, -2F, 6F, 8F, 4F).texOffs(236, 50).addBox(-3F, 0F, -2F, 4F, 10F, 4F).texOffs(0, 66).addBox(-3F, 1F, -3F, 4F, 8F, 6F), PartPose.offsetAndRotation(-10F, -17.2F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(20, 66).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(192, 30).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(208, 30).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(56, 80).addBox(-5F, 19F, -11F, 10F, 2F, 10F).texOffs(96, 80).addBox(-5F, 35F, -11F, 10F, 2F, 10F).texOffs(136, 80).addBox(-3F, 21F, -9F, 6F, 6F, 6F).texOffs(104, 114).addBox(-1F, 27F, -7F, 2F, 2F, 2F).texOffs(160, 80).addBox(-3F, 29F, -9F, 6F, 6F, 6F).texOffs(228, 30).addBox(-5F, 21F, -7F, 2F, 14F, 2F).texOffs(236, 30).addBox(3F, 21F, -7F, 2F, 14F, 2F).texOffs(212, 92).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(184, 80).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(208, 80).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(-1F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(236, 80).addBox(-2F, 1F, -2F, 6F, 8F, 4F).texOffs(40, 66).addBox(-1F, 0F, -2F, 4F, 10F, 4F).texOffs(56, 66).addBox(-1F, 1F, -3F, 4F, 8F, 6F), PartPose.offsetAndRotation(10F, -17.2F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(76, 66).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(0, 50).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(16, 50).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(0, 104).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(0, 92).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(24, 92).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(1F, 10F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(136, 104).addBox(13F, -3F, -1F, 6F, 6F, 2F).texOffs(224, 104).addBox(11.8564F, 6F, -1F, 4F, 4F, 2F).texOffs(236, 104).addBox(6F, 11.8564F, -1F, 4F, 4F, 2F).texOffs(152, 104).addBox(-3F, 13F, -1F, 6F, 6F, 2F).texOffs(0, 114).addBox(-10F, 11.8564F, -1F, 4F, 4F, 2F).texOffs(12, 114).addBox(-15.8564F, 6F, -1F, 4F, 4F, 2F).texOffs(168, 104).addBox(-19F, -3F, -1F, 6F, 6F, 2F).texOffs(24, 114).addBox(-15.8564F, -10F, -1F, 4F, 4F, 2F).texOffs(36, 114).addBox(-10F, -15.8564F, -1F, 4F, 4F, 2F).texOffs(184, 104).addBox(-3F, -19F, -1F, 6F, 6F, 2F).texOffs(48, 114).addBox(6F, -15.8564F, -1F, 4F, 4F, 2F).texOffs(60, 114).addBox(11.8564F, -10F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -18F, 10F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(96, 66).addBox(-8F, 1.4F, -5F, 16F, 4F, 10F).texOffs(36, 50).addBox(-7F, 0.4F, -5F, 14F, 6F, 10F).texOffs(84, 50).addBox(-7F, 1.4F, -6F, 14F, 4F, 12F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(52, 92).addBox(-6F, 1.4F, -4F, 12F, 4F, 8F).texOffs(148, 66).addBox(-5F, 0.4F, -4F, 10F, 6F, 8F).texOffs(184, 66).addBox(-5F, 1.4F, -5F, 10F, 4F, 10F), PartPose.offsetAndRotation(0F, 6.8F, 0F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(28, 104).addBox(-5F, 1.4F, -3F, 10F, 4F, 6F).texOffs(92, 92).addBox(-4F, 0.4F, -3F, 8F, 6F, 6F).texOffs(120, 92).addBox(-4F, 1.4F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(0F, 6.8F, 0F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(200, 104).addBox(-4F, 1.4F, -2F, 8F, 4F, 4F).texOffs(60, 104).addBox(-3F, 0.4F, -2F, 6F, 6F, 4F).texOffs(80, 104).addBox(-3F, 1.4F, -3F, 6F, 4F, 6F), PartPose.offsetAndRotation(0F, 6.8F, 0F, 0F, 0F, 0F));
		tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(104, 104).addBox(-2F, 0.4F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, 6.8F, 0F, 0F, 0F, 0F));
		PartDefinition swayA1 = body.addOrReplaceChild("swayA1", CubeListBuilder.create().texOffs(240, 0).addBox(-2F, -0.2F, -1F, 4F, 18F, 2F), PartPose.offsetAndRotation(-6.8F, 6F, -2F, 0F, 0F, 0.178F));
		swayA1.addOrReplaceChild("swayA2", CubeListBuilder.create().texOffs(152, 92).addBox(-2F, -0.2F, -1F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 17.2F, 0F, 0F, 0F, 0F));
		PartDefinition swayB1 = body.addOrReplaceChild("swayB1", CubeListBuilder.create().texOffs(0, 30).addBox(-2F, -0.2F, -1F, 4F, 18F, 2F), PartPose.offsetAndRotation(6.8F, 6F, -2F, 0F, 0F, -0.178F));
		swayB1.addOrReplaceChild("swayB2", CubeListBuilder.create().texOffs(164, 92).addBox(-2F, -0.2F, -1F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 17.2F, 0F, 0F, 0F, 0F));
		PartDefinition swayC1 = body.addOrReplaceChild("swayC1", CubeListBuilder.create().texOffs(12, 30).addBox(-2F, -0.2F, -1F, 4F, 18F, 2F), PartPose.offsetAndRotation(0F, 6F, 5.2F, 0F, 0F, 0F));
		swayC1.addOrReplaceChild("swayC2", CubeListBuilder.create().texOffs(176, 92).addBox(-2F, -0.2F, -1F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 17.2F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
