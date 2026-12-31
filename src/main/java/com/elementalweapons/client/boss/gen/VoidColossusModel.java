// 자동 생성 파일 (tools/bossgen/spacemobs.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class VoidColossusModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "halo"},
			{"body", "ring"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public VoidColossusModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 104).addBox(-20F, -39F, -7F, 40F, 6F, 14F).texOffs(0, 0).addBox(-16F, -43F, -7F, 32F, 14F, 14F).texOffs(92, 0).addBox(-16F, -39F, -11F, 32F, 6F, 22F).texOffs(200, 0).addBox(-18F, -41F, -9F, 36F, 10F, 18F).texOffs(340, 124).addBox(-12F, -44.6F, -8F, 24F, 2F, 16F).texOffs(112, 162).addBox(-12F, -25F, -4F, 24F, 6F, 8F).texOffs(108, 104).addBox(-9F, -28F, -4F, 18F, 12F, 8F).texOffs(160, 104).addBox(-9F, -25F, -7F, 18F, 6F, 14F).texOffs(128, 178).addBox(-4F, -26F, -8.6F, 8F, 8F, 2F).texOffs(420, 124).addBox(-19F, -26F, -5F, 6F, 8F, 10F).texOffs(224, 104).addBox(-18F, -27F, -5F, 4F, 10F, 10F).texOffs(252, 104).addBox(-18F, -26F, -6F, 4F, 8F, 12F).texOffs(452, 124).addBox(13F, -26F, -5F, 6F, 8F, 10F).texOffs(284, 104).addBox(14F, -27F, -5F, 4F, 10F, 10F).texOffs(312, 104).addBox(14F, -26F, -6F, 4F, 8F, 12F).texOffs(344, 104).addBox(-15F, -12.2F, -7F, 30F, 6F, 14F).texOffs(96, 56).addBox(-13F, -14.2F, -7F, 26F, 10F, 14F).texOffs(176, 56).addBox(-13F, -12.2F, -9F, 26F, 6F, 18F).texOffs(176, 162).addBox(-8F, -16.2F, -6F, 16F, 2F, 12F).texOffs(148, 178).addBox(-4F, -13.2F, -10.6F, 8F, 8F, 2F).texOffs(0, 144).addBox(-12F, -3.8F, -8F, 24F, 2F, 16F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(432, 162).addBox(-8F, -9F, -3F, 16F, 6F, 6F).texOffs(432, 104).addBox(-4F, -13F, -3F, 8F, 14F, 6F).texOffs(460, 104).addBox(-4F, -9F, -7F, 8F, 6F, 14F).texOffs(0, 124).addBox(-6F, -11F, -5F, 12F, 10F, 10F).texOffs(0, 82).addBox(-10F, -16.8F, -9F, 20F, 4F, 18F).texOffs(264, 56).addBox(-12.8F, -12F, -6F, 4F, 12F, 12F).texOffs(296, 56).addBox(8.8F, -12F, -6F, 4F, 12F, 12F).texOffs(476, 162).addBox(-3F, -23.8F, -3F, 6F, 6F, 6F).texOffs(332, 178).addBox(-10F, -22F, -2F, 4F, 4F, 4F).texOffs(348, 178).addBox(6F, -22F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, -46F, -6F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(80, 144).addBox(-7F, 3F, -3F, 12F, 12F, 6F).texOffs(328, 56).addBox(-4F, 0F, -3F, 6F, 18F, 6F).texOffs(352, 56).addBox(-4F, 3F, -6F, 6F, 12F, 12F).texOffs(76, 82).addBox(-13F, -7F, -8F, 22F, 6F, 16F).texOffs(308, 0).addBox(-10F, -10F, -8F, 16F, 12F, 16F).texOffs(372, 0).addBox(-10F, -7F, -11F, 16F, 6F, 22F).texOffs(344, 144).addBox(-9F, -12.6F, -7F, 14F, 2F, 14F).texOffs(364, 178).addBox(-6F, -20F, -2F, 8F, 4F, 4F).texOffs(0, 178).addBox(-4F, -22F, -2F, 4F, 8F, 4F).texOffs(16, 178).addBox(-4F, -20F, -4F, 4F, 4F, 8F), PartPose.offsetAndRotation(-26F, -38F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(116, 144).addBox(-5F, 2F, -3F, 10F, 12F, 6F).texOffs(152, 82).addBox(-3F, 0F, -3F, 6F, 16F, 6F).texOffs(176, 82).addBox(-3F, 2F, -5F, 6F, 12F, 10F).texOffs(232, 162).addBox(-7F, 5F, -4F, 14F, 6F, 8F).texOffs(44, 124).addBox(-4F, 2F, -4F, 8F, 12F, 8F).texOffs(76, 124).addBox(-4F, 5F, -7F, 8F, 6F, 14F).texOffs(168, 178).addBox(-4F, 15F, -4F, 8F, 2F, 8F).texOffs(276, 162).addBox(-10F, 23F, -4F, 20F, 6F, 8F).texOffs(76, 28).addBox(-4F, 17F, -4F, 8F, 18F, 8F).texOffs(108, 28).addBox(-4F, 23F, -10F, 8F, 6F, 20F).texOffs(164, 28).addBox(-7F, 20F, -7F, 14F, 12F, 14F).texOffs(40, 178).addBox(-5F, 21F, -11.8F, 10F, 10F, 2F).texOffs(388, 178).addBox(-3F, 23F, -12.8F, 6F, 6F, 2F).texOffs(148, 144).addBox(-8F, 35.8F, -8F, 16F, 2F, 16F), PartPose.offsetAndRotation(-1F, 18F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(212, 144).addBox(-5F, 3F, -3F, 12F, 12F, 6F).texOffs(388, 56).addBox(-2F, 0F, -3F, 6F, 18F, 6F).texOffs(412, 56).addBox(-2F, 3F, -6F, 6F, 12F, 12F).texOffs(208, 82).addBox(-9F, -7F, -8F, 22F, 6F, 16F).texOffs(448, 0).addBox(-6F, -10F, -8F, 16F, 12F, 16F).texOffs(0, 28).addBox(-6F, -7F, -11F, 16F, 6F, 22F).texOffs(400, 144).addBox(-5F, -12.6F, -7F, 14F, 2F, 14F).texOffs(404, 178).addBox(-2F, -20F, -2F, 8F, 4F, 4F).texOffs(64, 178).addBox(0F, -22F, -2F, 4F, 8F, 4F).texOffs(80, 178).addBox(0F, -20F, -4F, 4F, 4F, 8F), PartPose.offsetAndRotation(26F, -38F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(248, 144).addBox(-5F, 2F, -3F, 10F, 12F, 6F).texOffs(284, 82).addBox(-3F, 0F, -3F, 6F, 16F, 6F).texOffs(308, 82).addBox(-3F, 2F, -5F, 6F, 12F, 10F).texOffs(332, 162).addBox(-7F, 5F, -4F, 14F, 6F, 8F).texOffs(120, 124).addBox(-4F, 2F, -4F, 8F, 12F, 8F).texOffs(152, 124).addBox(-4F, 5F, -7F, 8F, 6F, 14F).texOffs(200, 178).addBox(-4F, 15F, -4F, 8F, 2F, 8F).texOffs(376, 162).addBox(-10F, 23F, -4F, 20F, 6F, 8F).texOffs(220, 28).addBox(-4F, 17F, -4F, 8F, 18F, 8F).texOffs(252, 28).addBox(-4F, 23F, -10F, 8F, 6F, 20F).texOffs(308, 28).addBox(-7F, 20F, -7F, 14F, 12F, 14F).texOffs(104, 178).addBox(-5F, 21F, -11.8F, 10F, 10F, 2F).texOffs(428, 178).addBox(-3F, 23F, -12.8F, 6F, 6F, 2F).texOffs(280, 144).addBox(-8F, 35.8F, -8F, 16F, 2F, 16F), PartPose.offsetAndRotation(1F, 18F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(16, 190).addBox(-9F, -9F, -9F, 18F, 2F, 2F).texOffs(456, 144).addBox(-9F, -7F, -9F, 2F, 14F, 2F).texOffs(464, 144).addBox(-9F, -9F, -7F, 2F, 2F, 14F).texOffs(56, 190).addBox(-9F, -9F, 7F, 18F, 2F, 2F).texOffs(496, 144).addBox(-9F, -7F, 7F, 2F, 14F, 2F).texOffs(0, 162).addBox(-9F, 7F, -7F, 2F, 2F, 14F).texOffs(96, 190).addBox(-9F, 7F, -9F, 18F, 2F, 2F).texOffs(32, 162).addBox(7F, -7F, -9F, 2F, 14F, 2F).texOffs(40, 162).addBox(7F, -9F, -7F, 2F, 2F, 14F).texOffs(136, 190).addBox(-9F, 7F, 7F, 18F, 2F, 2F).texOffs(72, 162).addBox(7F, -7F, 7F, 2F, 14F, 2F).texOffs(80, 162).addBox(7F, 7F, -7F, 2F, 2F, 14F), PartPose.offsetAndRotation(0F, -22F, -8F, 0.3491F, 0.5236F, 0F));
		body.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(444, 178).addBox(24F, -2F, -2F, 4F, 4F, 4F).texOffs(232, 178).addBox(18.0344F, 12.2824F, -2F, 6F, 6F, 4F).texOffs(460, 178).addBox(6.0344F, 22.7275F, -2F, 4F, 4F, 4F).texOffs(252, 178).addBox(-11.0344F, 21.7275F, -2F, 6F, 6F, 4F).texOffs(476, 178).addBox(-23.0344F, 13.2824F, -2F, 4F, 4F, 4F).texOffs(272, 178).addBox(-29F, -3F, -2F, 6F, 6F, 4F).texOffs(492, 178).addBox(-23.0344F, -17.2824F, -2F, 4F, 4F, 4F).texOffs(292, 178).addBox(-11.0344F, -27.7275F, -2F, 6F, 6F, 4F).texOffs(0, 190).addBox(6.0344F, -26.7275F, -2F, 4F, 4F, 4F).texOffs(312, 178).addBox(18.0344F, -18.2824F, -2F, 6F, 6F, 4F), PartPose.offsetAndRotation(0F, -40F, 18F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(196, 124).addBox(-6F, 3F, -3F, 12F, 14F, 6F).texOffs(364, 28).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(388, 28).addBox(-3F, 3F, -6F, 6F, 14F, 12F), PartPose.offsetAndRotation(-10F, -18F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(232, 124).addBox(-6F, 3F, -3F, 12F, 14F, 6F).texOffs(424, 28).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(448, 28).addBox(-3F, 3F, -6F, 6F, 14F, 12F).texOffs(340, 82).addBox(-8F, 16F, -12F, 16F, 4F, 18F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(268, 124).addBox(-6F, 3F, -3F, 12F, 14F, 6F).texOffs(484, 28).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(0, 56).addBox(-3F, 3F, -6F, 6F, 14F, 12F), PartPose.offsetAndRotation(10F, -18F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(304, 124).addBox(-6F, 3F, -3F, 12F, 14F, 6F).texOffs(36, 56).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(60, 56).addBox(-3F, 3F, -6F, 6F, 14F, 12F).texOffs(408, 82).addBox(-8F, 16F, -12F, 16F, 4F, 18F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
