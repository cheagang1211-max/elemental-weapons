// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class SilvaModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public SilvaModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(192, 0).addBox(-14F, -46F, -4F, 28F, 36F, 8F).texOffs(0, 0).addBox(-8F, -52F, -4F, 16F, 48F, 8F).texOffs(48, 0).addBox(-8F, -46F, -10F, 16F, 36F, 20F).texOffs(120, 0).addBox(-11F, -49F, -7F, 22F, 42F, 14F).texOffs(104, 262).addBox(-5F, -37F, -12F, 10F, 10F, 2F).texOffs(0, 174).addBox(-16F, -51F, -9F, 32F, 6F, 18F).texOffs(352, 56).addBox(-14F, -53F, -9F, 28F, 10F, 18F).texOffs(0, 94).addBox(-14F, -51F, -11F, 28F, 6F, 22F).texOffs(260, 174).addBox(-15F, -8F, -9F, 30F, 4F, 18F).texOffs(100, 94).addBox(-13F, -10F, -9F, 26F, 8F, 18F).texOffs(188, 94).addBox(-13F, -8F, -11F, 26F, 4F, 22F).texOffs(128, 262).addBox(-17F, -23F, -7F, 4F, 6F, 6F).texOffs(16, 280).addBox(9F, -14F, -12F, 6F, 4F, 2F).texOffs(252, 262).addBox(-10F, -59F, -2F, 4F, 6F, 4F).texOffs(268, 262).addBox(-2F, -59F, -2F, 4F, 6F, 4F).texOffs(284, 262).addBox(6F, -59F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, -16F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(140, 242).addBox(-12F, -9F, -6F, 24F, 6F, 12F).texOffs(284, 94).addBox(-8F, -13F, -6F, 16F, 14F, 12F).texOffs(340, 94).addBox(-8F, -9F, -10F, 16F, 6F, 20F).texOffs(412, 94).addBox(-10F, -11F, -8F, 20F, 10F, 16F).texOffs(0, 122).addBox(-22F, -25F, -4F, 44F, 6F, 20F).texOffs(264, 0).addBox(-16F, -31F, -4F, 32F, 18F, 20F).texOffs(368, 0).addBox(-16F, -25F, -10F, 32F, 6F, 32F).texOffs(0, 56).addBox(-19F, -28F, -7F, 38F, 12F, 26F).texOffs(200, 220).addBox(-26F, -35F, 1F, 20F, 6F, 14F).texOffs(128, 122).addBox(-23F, -38F, 1F, 14F, 12F, 14F).texOffs(184, 122).addBox(-23F, -35F, -2F, 14F, 6F, 20F).texOffs(356, 174).addBox(2F, -37F, -4F, 24F, 6F, 16F).texOffs(128, 56).addBox(6F, -41F, -4F, 16F, 14F, 16F).texOffs(192, 56).addBox(6F, -37F, -8F, 16F, 6F, 24F).texOffs(272, 56).addBox(4F, -39F, -6F, 20F, 10F, 20F).texOffs(436, 174).addBox(-10F, -43F, 0F, 20F, 6F, 16F).texOffs(252, 122).addBox(-8F, -45F, 0F, 16F, 10F, 16F).texOffs(316, 122).addBox(-8F, -43F, -2F, 16F, 6F, 20F).texOffs(268, 220).addBox(-23F, -18F, 2F, 10F, 8F, 12F).texOffs(100, 174).addBox(-21F, -20F, 2F, 6F, 12F, 12F).texOffs(136, 174).addBox(-21F, -18F, 0F, 6F, 8F, 16F).texOffs(312, 220).addBox(13F, -18F, 2F, 10F, 8F, 12F).texOffs(180, 174).addBox(15F, -20F, 2F, 6F, 12F, 12F).texOffs(216, 174).addBox(15F, -18F, 0F, 6F, 8F, 16F).texOffs(356, 262).addBox(-20F, -26F, -14F, 4F, 4F, 4F).texOffs(372, 262).addBox(10F, -40F, -12F, 4F, 4F, 4F).texOffs(388, 262).addBox(18F, -22F, -18F, 4F, 4F, 4F).texOffs(404, 262).addBox(-10F, -42F, 2F, 4F, 4F, 4F).texOffs(420, 262).addBox(-2F, -20F, -21F, 4F, 4F, 4F).texOffs(436, 262).addBox(-24F, -14F, 6F, 4F, 4F, 4F).texOffs(452, 262).addBox(-20F, -4F, -2F, 8F, 4F, 4F).texOffs(476, 262).addBox(12F, -4F, -2F, 8F, 4F, 4F), PartPose.offsetAndRotation(0F, -54F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(356, 220).addBox(-7F, 3F, -3F, 12F, 14F, 6F).texOffs(388, 122).addBox(-4F, 0F, -3F, 6F, 20F, 6F).texOffs(412, 122).addBox(-4F, 3F, -6F, 6F, 14F, 12F).texOffs(212, 242).addBox(-10F, -2F, -7F, 18F, 4F, 14F).texOffs(0, 198).addBox(-8F, -4F, -7F, 14F, 8F, 14F).texOffs(56, 198).addBox(-8F, -2F, -9F, 14F, 4F, 18F).texOffs(276, 242).addBox(-10F, -7F, -7F, 14F, 4F, 14F), PartPose.offsetAndRotation(-16F, -48F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(120, 198).addBox(-5F, 2F, -3F, 10F, 16F, 6F).texOffs(448, 122).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(472, 122).addBox(-3F, 2F, -5F, 6F, 16F, 10F).texOffs(40, 262).addBox(-6F, 22F, -2F, 4F, 12F, 4F).texOffs(72, 262).addBox(0F, 25F, -2F, 4F, 10F, 4F).texOffs(300, 262).addBox(-4F, 26F, -5F, 8F, 4F, 6F).texOffs(148, 262).addBox(-3F, 25F, -5F, 6F, 6F, 6F).texOffs(172, 262).addBox(-3F, 26F, -6F, 6F, 4F, 8F).texOffs(0, 280).addBox(-3F, 5F, -7F, 6F, 6F, 2F), PartPose.offsetAndRotation(-1F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(392, 220).addBox(-5F, 3F, -3F, 12F, 14F, 6F).texOffs(0, 148).addBox(-2F, 0F, -3F, 6F, 20F, 6F).texOffs(24, 148).addBox(-2F, 3F, -6F, 6F, 14F, 12F).texOffs(332, 242).addBox(-8F, -2F, -7F, 18F, 4F, 14F).texOffs(152, 198).addBox(-6F, -4F, -7F, 14F, 8F, 14F).texOffs(208, 198).addBox(-6F, -2F, -9F, 14F, 4F, 18F).texOffs(396, 242).addBox(-4F, -7F, -7F, 14F, 4F, 14F), PartPose.offsetAndRotation(16F, -48F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(272, 198).addBox(-5F, 2F, -3F, 10F, 16F, 6F).texOffs(60, 148).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(84, 148).addBox(-3F, 2F, -5F, 6F, 16F, 10F).texOffs(56, 262).addBox(2F, 22F, -2F, 4F, 12F, 4F).texOffs(88, 262).addBox(-4F, 25F, -2F, 4F, 10F, 4F).texOffs(328, 262).addBox(-4F, 26F, -5F, 8F, 4F, 6F).texOffs(200, 262).addBox(-3F, 25F, -5F, 6F, 6F, 6F).texOffs(224, 262).addBox(-3F, 26F, -6F, 6F, 4F, 8F), PartPose.offsetAndRotation(1F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(452, 242).addBox(-7F, 4F, -3F, 14F, 12F, 6F).texOffs(116, 148).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(140, 148).addBox(-3F, 4F, -7F, 6F, 12F, 14F).texOffs(180, 148).addBox(-5F, 2F, -5F, 10F, 16F, 10F).texOffs(428, 220).addBox(-9F, 4F, -8F, 18F, 4F, 16F).texOffs(304, 198).addBox(-8F, 3F, -8F, 16F, 6F, 16F).texOffs(368, 198).addBox(-8F, 4F, -9F, 16F, 4F, 18F), PartPose.offsetAndRotation(-8F, -16F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(0, 242).addBox(-6F, 3F, -3F, 12F, 14F, 6F).texOffs(220, 148).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(244, 148).addBox(-3F, 3F, -6F, 6F, 14F, 12F).texOffs(436, 198).addBox(-8F, 16F, -12F, 16F, 4F, 18F).texOffs(32, 280).addBox(-5.8F, 18F, -15F, 2F, 2F, 4F).texOffs(44, 280).addBox(-1F, 18F, -15F, 2F, 2F, 4F).texOffs(56, 280).addBox(3.8F, 18F, -15F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 262).addBox(-7F, 4F, -3F, 14F, 12F, 6F).texOffs(280, 148).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(304, 148).addBox(-3F, 4F, -7F, 6F, 12F, 14F).texOffs(344, 148).addBox(-5F, 2F, -5F, 10F, 16F, 10F).texOffs(36, 242).addBox(-9F, 4F, -8F, 18F, 4F, 16F).texOffs(0, 220).addBox(-8F, 3F, -8F, 16F, 6F, 16F).texOffs(64, 220).addBox(-8F, 4F, -9F, 16F, 4F, 18F), PartPose.offsetAndRotation(8F, -16F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(104, 242).addBox(-6F, 3F, -3F, 12F, 14F, 6F).texOffs(384, 148).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(408, 148).addBox(-3F, 3F, -6F, 6F, 14F, 12F).texOffs(132, 220).addBox(-8F, 16F, -12F, 16F, 4F, 18F).texOffs(68, 280).addBox(-5.8F, 18F, -15F, 2F, 2F, 4F).texOffs(80, 280).addBox(-1F, 18F, -15F, 2F, 2F, 4F).texOffs(92, 280).addBox(3.8F, 18F, -15F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
