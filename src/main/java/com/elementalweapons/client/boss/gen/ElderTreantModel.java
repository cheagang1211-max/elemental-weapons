// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class ElderTreantModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "brL1"},
			{"body", "head", "brL1", "brL2"},
			{"body", "head", "brR1"},
			{"body", "head", "brR1", "brR2"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public ElderTreantModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 66).addBox(-12F, -17F, -4F, 24F, 18F, 8F).texOffs(0, 0).addBox(-8F, -21F, -4F, 16F, 26F, 8F).texOffs(48, 0).addBox(-8F, -17F, -8F, 16F, 18F, 16F).texOffs(112, 0).addBox(-10F, -19F, -6F, 20F, 22F, 12F).texOffs(128, 134).addBox(-4F, -16F, -9.4F, 8F, 12F, 2F).texOffs(140, 92).addBox(-13F, -22F, -8F, 26F, 4F, 16F).texOffs(284, 66).addBox(-12F, -23F, -8F, 24F, 6F, 16F).texOffs(364, 66).addBox(-12F, -22F, -9F, 24F, 4F, 18F).texOffs(224, 92).addBox(-12F, 2F, -8F, 24F, 4F, 16F).texOffs(72, 152).addBox(-10F, -26F, 2F, 4F, 4F, 4F).texOffs(88, 152).addBox(-2F, -27F, 3F, 4F, 4F, 4F).texOffs(56, 152).addBox(6F, -28F, 4F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(372, 134).addBox(-8F, -9F, -3F, 16F, 6F, 6F).texOffs(304, 92).addBox(-4F, -13F, -3F, 8F, 14F, 6F).texOffs(332, 92).addBox(-4F, -9F, -7F, 8F, 6F, 14F).texOffs(376, 92).addBox(-6F, -11F, -5F, 12F, 10F, 10F).texOffs(64, 66).addBox(-14F, -21F, -9F, 28F, 6F, 18F).texOffs(72, 34).addBox(-11F, -24F, -9F, 22F, 12F, 18F).texOffs(152, 34).addBox(-11F, -21F, -12F, 22F, 6F, 24F).texOffs(420, 92).addBox(-10F, -28F, -8F, 20F, 4F, 16F).texOffs(0, 92).addBox(-9F, -29F, -8F, 18F, 6F, 16F).texOffs(68, 92).addBox(-9F, -28F, -9F, 18F, 4F, 18F).texOffs(104, 152).addBox(-12F, -24F, -10F, 4F, 4F, 4F).texOffs(120, 152).addBox(6F, -26F, 4F, 4F, 4F, 4F).texOffs(136, 152).addBox(8F, -18F, -12F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, -22F, 0F, 0F, 0F, 0F));
		PartDefinition brL1 = head.addOrReplaceChild("brL1", CubeListBuilder.create().texOffs(416, 134).addBox(-2F, -8F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(8F, -12F, 0F, 0F, 0F, 0F));
		brL1.addOrReplaceChild("brL2", CubeListBuilder.create().texOffs(152, 152).addBox(-1F, -6F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, -7F, 0F, 0F, 0F, 0.5236F));
		PartDefinition brR1 = head.addOrReplaceChild("brR1", CubeListBuilder.create().texOffs(432, 134).addBox(-2F, -8F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-8F, -12F, 0F, 0F, 0F, 0F));
		brR1.addOrReplaceChild("brR2", CubeListBuilder.create().texOffs(160, 152).addBox(-1F, -6F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, -7F, 0F, 0F, 0F, -0.5236F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(148, 134).addBox(-5F, 2F, -2F, 8F, 10F, 4F).texOffs(296, 114).addBox(-3F, 0F, -2F, 4F, 14F, 4F).texOffs(312, 114).addBox(-3F, 2F, -4F, 4F, 10F, 8F).texOffs(172, 134).addBox(-8F, -2F, -5F, 14F, 4F, 10F).texOffs(336, 114).addBox(-6F, -4F, -5F, 10F, 8F, 10F).texOffs(376, 114).addBox(-6F, -2F, -7F, 10F, 4F, 14F).texOffs(220, 134).addBox(-8F, -7F, -5F, 10F, 4F, 10F), PartPose.offsetAndRotation(-16F, -18F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(448, 134).addBox(-4F, 2F, -2F, 8F, 8F, 4F).texOffs(48, 134).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(64, 134).addBox(-2F, 2F, -4F, 4F, 8F, 8F).texOffs(0, 114).addBox(-12F, 32F, -6F, 24F, 8F, 12F).texOffs(176, 0).addBox(-6F, 26F, -6F, 12F, 20F, 12F).texOffs(224, 0).addBox(-6F, 32F, -12F, 12F, 8F, 24F).texOffs(296, 0).addBox(-9F, 29F, -9F, 18F, 14F, 18F).texOffs(24, 152).addBox(-6F, 24F, -14.8F, 12F, 8F, 4F).texOffs(160, 114).addBox(-14F, 32F, -2F, 4F, 16F, 4F), PartPose.offsetAndRotation(-1F, 14F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(260, 134).addBox(-3F, 2F, -2F, 8F, 10F, 4F).texOffs(424, 114).addBox(-1F, 0F, -2F, 4F, 14F, 4F).texOffs(440, 114).addBox(-1F, 2F, -4F, 4F, 10F, 8F).texOffs(284, 134).addBox(-6F, -2F, -5F, 14F, 4F, 10F).texOffs(464, 114).addBox(-4F, -4F, -5F, 10F, 8F, 10F).texOffs(0, 134).addBox(-4F, -2F, -7F, 10F, 4F, 14F).texOffs(332, 134).addBox(-2F, -7F, -5F, 10F, 4F, 10F), PartPose.offsetAndRotation(16F, -18F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(0, 152).addBox(-4F, 2F, -2F, 8F, 8F, 4F).texOffs(88, 134).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(104, 134).addBox(-2F, 2F, -4F, 4F, 8F, 8F).texOffs(88, 114).addBox(-12F, 32F, -6F, 24F, 8F, 12F).texOffs(368, 0).addBox(-6F, 26F, -6F, 12F, 20F, 12F).texOffs(416, 0).addBox(-6F, 32F, -12F, 12F, 8F, 24F).texOffs(0, 34).addBox(-9F, 29F, -9F, 18F, 14F, 18F).texOffs(24, 152).addBox(-6F, 24F, -14.8F, 12F, 8F, 4F).texOffs(160, 114).addBox(-14F, 32F, -2F, 4F, 16F, 4F), PartPose.offsetAndRotation(1F, 14F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(156, 66).addBox(-5F, 2F, -3F, 10F, 18F, 6F).texOffs(244, 34).addBox(-3F, 0F, -3F, 6F, 22F, 6F).texOffs(268, 34).addBox(-3F, 2F, -5F, 6F, 18F, 10F), PartPose.offsetAndRotation(-7F, -20F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(188, 66).addBox(-5F, 2F, -3F, 10F, 18F, 6F).texOffs(300, 34).addBox(-3F, 0F, -3F, 6F, 22F, 6F).texOffs(324, 34).addBox(-3F, 2F, -5F, 6F, 18F, 10F).texOffs(176, 114).addBox(-7F, 18F, -11F, 14F, 4F, 16F).texOffs(168, 152).addBox(-4F, 20F, -10F, 2F, 2F, 4F).texOffs(180, 152).addBox(-1F, 20F, -10F, 2F, 2F, 4F).texOffs(192, 152).addBox(2F, 20F, -10F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(220, 66).addBox(-5F, 2F, -3F, 10F, 18F, 6F).texOffs(356, 34).addBox(-3F, 0F, -3F, 6F, 22F, 6F).texOffs(380, 34).addBox(-3F, 2F, -5F, 6F, 18F, 10F), PartPose.offsetAndRotation(7F, -20F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(252, 66).addBox(-5F, 2F, -3F, 10F, 18F, 6F).texOffs(412, 34).addBox(-3F, 0F, -3F, 6F, 22F, 6F).texOffs(436, 34).addBox(-3F, 2F, -5F, 6F, 18F, 10F).texOffs(236, 114).addBox(-7F, 18F, -11F, 14F, 4F, 16F).texOffs(204, 152).addBox(-4F, 20F, -10F, 2F, 2F, 4F).texOffs(216, 152).addBox(-1F, 20F, -10F, 2F, 2F, 4F).texOffs(228, 152).addBox(2F, 20F, -10F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
