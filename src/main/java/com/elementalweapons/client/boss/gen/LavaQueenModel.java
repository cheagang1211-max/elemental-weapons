// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class LavaQueenModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "tail1"},
			{"body", "leg1"},
			{"body", "leg1", "leg1b"},
			{"body", "leg2"},
			{"body", "leg2", "leg2b"},
			{"body", "leg3"},
			{"body", "leg3", "leg3b"},
			{"body", "leg4"},
			{"body", "leg4", "leg4b"},
			{"body", "leg5"},
			{"body", "leg5", "leg5b"},
			{"body", "leg6"},
			{"body", "leg6", "leg6b"},
			{"body", "leg7"},
			{"body", "leg7", "leg7b"},
			{"body", "leg8"},
			{"body", "leg8", "leg8b"}
	};

	public LavaQueenModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(104, 82).addBox(-12F, -4F, -10F, 24F, 8F, 20F).texOffs(280, 0).addBox(-8F, -8F, -10F, 16F, 16F, 20F).texOffs(352, 0).addBox(-8F, -4F, -14F, 16F, 8F, 28F).texOffs(0, 46).addBox(-10F, -6F, -12F, 20F, 12F, 24F).texOffs(392, 46).addBox(-13F, 0F, -13F, 26F, 4F, 26F).texOffs(88, 46).addBox(-11F, -2F, -13F, 22F, 8F, 26F).texOffs(184, 46).addBox(-11F, 0F, -15F, 22F, 4F, 30F).texOffs(276, 82).addBox(-9F, -21F, -23F, 18F, 14F, 6F).texOffs(192, 82).addBox(-6F, -24F, -23F, 12F, 20F, 6F).texOffs(228, 82).addBox(-6F, -21F, -26F, 12F, 14F, 12F).texOffs(312, 112).addBox(-10F, -20F, -26F, 20F, 4F, 12F).texOffs(32, 112).addBox(-9F, -21F, -26F, 18F, 6F, 12F).texOffs(92, 112).addBox(-9F, -20F, -27F, 18F, 4F, 14F).texOffs(376, 112).addBox(-10F, -4F, -26F, 20F, 4F, 12F).texOffs(156, 112).addBox(-9F, -5F, -26F, 18F, 6F, 12F).texOffs(216, 112).addBox(-9F, -4F, -27F, 18F, 4F, 14F).texOffs(108, 170).addBox(-5F, 3F, -31F, 2F, 6F, 2F).texOffs(116, 170).addBox(3F, 3F, -31F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(216, 132).addBox(-7F, -9F, -3F, 14F, 6F, 6F).texOffs(324, 82).addBox(-3F, -13F, -3F, 6F, 14F, 6F).texOffs(348, 82).addBox(-3F, -9F, -7F, 6F, 6F, 14F).texOffs(388, 82).addBox(-5F, -11F, -5F, 10F, 10F, 10F).texOffs(428, 82).addBox(-8F, -16F, -8F, 16F, 4F, 16F).texOffs(124, 170).addBox(-7F, -22F, -7F, 2F, 6F, 2F).texOffs(132, 170).addBox(-3F, -22F, -7F, 2F, 6F, 2F).texOffs(140, 170).addBox(1F, -22F, -7F, 2F, 6F, 2F).texOffs(148, 170).addBox(5F, -22F, -7F, 2F, 6F, 2F).texOffs(352, 188).addBox(-1F, -24F, -7F, 2F, 4F, 2F).texOffs(0, 112).addBox(-6F, -12F, 7F, 12F, 16F, 4F), PartPose.offsetAndRotation(0F, -28F, -20F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(148, 132).addBox(-4F, 1F, -2F, 6F, 10F, 4F).texOffs(440, 112).addBox(-3F, 0F, -2F, 4F, 12F, 4F).texOffs(456, 112).addBox(-3F, 1F, -3F, 4F, 10F, 6F).texOffs(256, 132).addBox(-7F, -2F, -4F, 12F, 4F, 8F).texOffs(476, 112).addBox(-5F, -4F, -4F, 8F, 8F, 8F).texOffs(0, 132).addBox(-5F, -2F, -6F, 8F, 4F, 12F).texOffs(296, 132).addBox(-7F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(-10F, -20F, -20F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(280, 112).addBox(-2F, 0F, -2F, 4F, 14F, 4F).texOffs(144, 148).addBox(-1F, 12F, -3F, 2F, 8F, 2F).texOffs(328, 132).addBox(-3F, 14F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(168, 132).addBox(-2F, 1F, -2F, 6F, 10F, 4F).texOffs(40, 132).addBox(-1F, 0F, -2F, 4F, 12F, 4F).texOffs(56, 132).addBox(-1F, 1F, -3F, 4F, 10F, 6F).texOffs(352, 132).addBox(-5F, -2F, -4F, 12F, 4F, 8F).texOffs(76, 132).addBox(-3F, -4F, -4F, 8F, 8F, 8F).texOffs(108, 132).addBox(-3F, -2F, -6F, 8F, 4F, 12F).texOffs(392, 132).addBox(-1F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(10F, -20F, -20F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(296, 112).addBox(-2F, 0F, -2F, 4F, 14F, 4F).texOffs(152, 148).addBox(-1F, 12F, -3F, 2F, 8F, 2F).texOffs(424, 132).addBox(-3F, 14F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(1F, 12F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 82).addBox(-16F, -11F, 6F, 32F, 10F, 20F).texOffs(0, 0).addBox(-8F, -19F, 6F, 16F, 26F, 20F).texOffs(72, 0).addBox(-8F, -11F, -2F, 16F, 10F, 36F).texOffs(176, 0).addBox(-12F, -15F, 2F, 24F, 18F, 28F).texOffs(288, 46).addBox(-12F, -22F, 2F, 24F, 4F, 28F).texOffs(188, 132).addBox(-6F, -12F, 34F, 12F, 12F, 2F).texOffs(156, 170).addBox(-2F, -26F, 2F, 4F, 4F, 4F).texOffs(172, 170).addBox(-2F, -26.6667F, 10F, 4F, 4F, 4F).texOffs(160, 148).addBox(-2F, -27.3333F, 18F, 4F, 6F, 4F).texOffs(176, 148).addBox(-2F, -28F, 26F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, -2F, 12F, -0.2618F, 0F, 0F));
		PartDefinition leg1 = body.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(188, 170).addBox(-24F, -2F, -2F, 24F, 4F, 4F).texOffs(192, 148).addBox(-23F, -3F, -2F, 22F, 6F, 4F).texOffs(244, 148).addBox(-23F, -2F, -3F, 22F, 4F, 6F).texOffs(448, 132).addBox(-25F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-8F, 2F, -12F, 0F, 0.6981F, 0.5236F));
		leg1.addOrReplaceChild("leg1b", CubeListBuilder.create().texOffs(244, 170).addBox(-28F, -2F, -2F, 28F, 4F, 4F).texOffs(308, 170).addBox(-30F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-24F, 0F, 0F, 0F, 0F, -1.2217F));
		PartDefinition leg2 = body.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(324, 170).addBox(0F, -2F, -2F, 24F, 4F, 4F).texOffs(300, 148).addBox(1F, -3F, -2F, 22F, 6F, 4F).texOffs(352, 148).addBox(1F, -2F, -3F, 22F, 4F, 6F).texOffs(472, 132).addBox(19F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(8F, 2F, -12F, 0F, -0.6981F, -0.5236F));
		leg2.addOrReplaceChild("leg2b", CubeListBuilder.create().texOffs(380, 170).addBox(0F, -2F, -2F, 28F, 4F, 4F).texOffs(444, 170).addBox(26F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(24F, 0F, 0F, 0F, 0F, 1.2217F));
		PartDefinition leg3 = body.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 180).addBox(-24F, -2F, -2F, 24F, 4F, 4F).texOffs(408, 148).addBox(-23F, -3F, -2F, 22F, 6F, 4F).texOffs(0, 160).addBox(-23F, -2F, -3F, 22F, 4F, 6F).texOffs(0, 148).addBox(-25F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-8F, 2F, -4F, 0F, 0.2269F, 0.5236F));
		leg3.addOrReplaceChild("leg3b", CubeListBuilder.create().texOffs(56, 180).addBox(-28F, -2F, -2F, 28F, 4F, 4F).texOffs(120, 180).addBox(-30F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-24F, 0F, 0F, 0F, 0F, -1.2217F));
		PartDefinition leg4 = body.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(136, 180).addBox(0F, -2F, -2F, 24F, 4F, 4F).texOffs(56, 160).addBox(1F, -3F, -2F, 22F, 6F, 4F).texOffs(108, 160).addBox(1F, -2F, -3F, 22F, 4F, 6F).texOffs(24, 148).addBox(19F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(8F, 2F, -4F, 0F, -0.2269F, -0.5236F));
		leg4.addOrReplaceChild("leg4b", CubeListBuilder.create().texOffs(192, 180).addBox(0F, -2F, -2F, 28F, 4F, 4F).texOffs(256, 180).addBox(26F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(24F, 0F, 0F, 0F, 0F, 1.2217F));
		PartDefinition leg5 = body.addOrReplaceChild("leg5", CubeListBuilder.create().texOffs(272, 180).addBox(-24F, -2F, -2F, 24F, 4F, 4F).texOffs(164, 160).addBox(-23F, -3F, -2F, 22F, 6F, 4F).texOffs(216, 160).addBox(-23F, -2F, -3F, 22F, 4F, 6F).texOffs(48, 148).addBox(-25F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-8F, 2F, 4F, 0F, -0.2443F, 0.5236F));
		leg5.addOrReplaceChild("leg5b", CubeListBuilder.create().texOffs(328, 180).addBox(-28F, -2F, -2F, 28F, 4F, 4F).texOffs(392, 180).addBox(-30F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-24F, 0F, 0F, 0F, 0F, -1.2217F));
		PartDefinition leg6 = body.addOrReplaceChild("leg6", CubeListBuilder.create().texOffs(408, 180).addBox(0F, -2F, -2F, 24F, 4F, 4F).texOffs(272, 160).addBox(1F, -3F, -2F, 22F, 6F, 4F).texOffs(324, 160).addBox(1F, -2F, -3F, 22F, 4F, 6F).texOffs(72, 148).addBox(19F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(8F, 2F, 4F, 0F, 0.2443F, -0.5236F));
		leg6.addOrReplaceChild("leg6b", CubeListBuilder.create().texOffs(0, 188).addBox(0F, -2F, -2F, 28F, 4F, 4F).texOffs(64, 188).addBox(26F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(24F, 0F, 0F, 0F, 0F, 1.2217F));
		PartDefinition leg7 = body.addOrReplaceChild("leg7", CubeListBuilder.create().texOffs(80, 188).addBox(-24F, -2F, -2F, 24F, 4F, 4F).texOffs(380, 160).addBox(-23F, -3F, -2F, 22F, 6F, 4F).texOffs(432, 160).addBox(-23F, -2F, -3F, 22F, 4F, 6F).texOffs(96, 148).addBox(-25F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-8F, 2F, 12F, 0F, -0.7156F, 0.5236F));
		leg7.addOrReplaceChild("leg7b", CubeListBuilder.create().texOffs(136, 188).addBox(-28F, -2F, -2F, 28F, 4F, 4F).texOffs(200, 188).addBox(-30F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-24F, 0F, 0F, 0F, 0F, -1.2217F));
		PartDefinition leg8 = body.addOrReplaceChild("leg8", CubeListBuilder.create().texOffs(216, 188).addBox(0F, -2F, -2F, 24F, 4F, 4F).texOffs(0, 170).addBox(1F, -3F, -2F, 22F, 6F, 4F).texOffs(52, 170).addBox(1F, -2F, -3F, 22F, 4F, 6F).texOffs(120, 148).addBox(19F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(8F, 2F, 12F, 0F, 0.7156F, -0.5236F));
		leg8.addOrReplaceChild("leg8b", CubeListBuilder.create().texOffs(272, 188).addBox(0F, -2F, -2F, 28F, 4F, 4F).texOffs(336, 188).addBox(26F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(24F, 0F, 0F, 0F, 0F, 1.2217F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
