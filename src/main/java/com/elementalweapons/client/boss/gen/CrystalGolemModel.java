// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class CrystalGolemModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "pulse_core"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public CrystalGolemModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(148, 48).addBox(-22F, -40F, -6F, 44F, 20F, 12F).texOffs(0, 0).addBox(-14F, -48F, -6F, 28F, 36F, 12F).texOffs(80, 0).addBox(-14F, -40F, -14F, 28F, 20F, 28F).texOffs(192, 0).addBox(-18F, -44F, -10F, 36F, 28F, 20F).texOffs(156, 242).addBox(-8F, -38F, -16F, 16F, 16F, 2F).texOffs(432, 112).addBox(-12F, -42F, -15F, 24F, 24F, 2F).texOffs(224, 194).addBox(-16F, -13F, -9F, 32F, 6F, 18F).texOffs(260, 48).addBox(-13F, -16F, -9F, 26F, 12F, 18F).texOffs(348, 48).addBox(-13F, -13F, -12F, 26F, 6F, 24F).texOffs(0, 82).addBox(-24F, -50F, -13F, 48F, 4F, 26F).texOffs(304, 0).addBox(-22F, -52F, -13F, 44F, 8F, 26F).texOffs(0, 48).addBox(-22F, -50F, -15F, 44F, 4F, 30F).texOffs(192, 242).addBox(-15F, -65.4F, 6F, 6F, 14F, 4F).texOffs(48, 242).addBox(-14F, -66.4F, 6F, 4F, 16F, 4F).texOffs(64, 242).addBox(-14F, -65.4F, 5F, 4F, 14F, 6F).texOffs(144, 264).addBox(-9.4F, -60.6F, 8F, 6F, 10F, 4F).texOffs(56, 264).addBox(-8.4F, -61.6F, 8F, 4F, 12F, 4F).texOffs(72, 264).addBox(-8.4F, -60.6F, 7F, 4F, 10F, 6F).texOffs(432, 264).addBox(-18.2F, -58.2F, 4F, 4F, 8F, 4F).texOffs(360, 194).addBox(9F, -70.6F, 4F, 6F, 18F, 4F).texOffs(324, 194).addBox(10F, -71.6F, 4F, 4F, 20F, 4F).texOffs(340, 194).addBox(10F, -70.6F, 3F, 4F, 18F, 6F).texOffs(164, 264).addBox(15.4F, -63.4F, 6F, 6F, 10F, 4F).texOffs(92, 264).addBox(16.4F, -64.4F, 6F, 4F, 12F, 4F).texOffs(108, 264).addBox(16.4F, -63.4F, 5F, 4F, 10F, 6F).texOffs(184, 264).addBox(5.2F, -61.8F, 2F, 4F, 10F, 4F).texOffs(212, 242).addBox(-2F, -66.2F, 10F, 4F, 14F, 4F).texOffs(200, 264).addBox(2.8F, -61.8F, 12F, 4F, 10F, 4F).texOffs(448, 264).addBox(-5.6F, -59.6F, 8F, 4F, 8F, 4F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(228, 242).addBox(-10F, -10F, -7F, 20F, 8F, 10F).texOffs(0, 142).addBox(-6F, -14F, -7F, 12F, 16F, 10F).texOffs(44, 142).addBox(-6F, -10F, -11F, 12F, 8F, 18F).texOffs(104, 142).addBox(-8F, -12F, -9F, 16F, 12F, 14F).texOffs(380, 194).addBox(-12F, -17F, -9F, 24F, 4F, 18F).texOffs(128, 264).addBox(-2F, -28F, 0F, 4F, 12F, 4F).texOffs(464, 264).addBox(2F, -24F, 2F, 4F, 8F, 4F).texOffs(76, 282).addBox(-5F, -22F, -2F, 4F, 6F, 4F).texOffs(92, 282).addBox(-9F, -22.2F, 3F, 2F, 8F, 2F).texOffs(132, 282).addBox(-6.2F, -19.8F, 5F, 2F, 6F, 2F).texOffs(140, 282).addBox(-12.1F, -18.1F, 0F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, -54F, -10F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(464, 194).addBox(-9F, 4F, -4F, 16F, 14F, 8F).texOffs(148, 82).addBox(-5F, 0F, -4F, 8F, 22F, 8F).texOffs(180, 82).addBox(-5F, 4F, -8F, 8F, 14F, 16F).texOffs(228, 82).addBox(-7F, 2F, -6F, 12F, 18F, 12F).texOffs(288, 242).addBox(-5F, -20.8F, -2F, 6F, 14F, 4F).texOffs(84, 242).addBox(-4F, -21.8F, -2F, 4F, 16F, 4F).texOffs(100, 242).addBox(-4F, -20.8F, -3F, 4F, 14F, 6F).texOffs(480, 264).addBox(0.2F, -15.2F, 0F, 6F, 8F, 4F).texOffs(216, 264).addBox(1.2F, -16.2F, 0F, 4F, 10F, 4F).texOffs(232, 264).addBox(1.2F, -15.2F, -1F, 4F, 8F, 6F).texOffs(0, 282).addBox(-7.9F, -13.9F, -4F, 4F, 8F, 4F).texOffs(0, 220).addBox(-12F, -2F, -9F, 22F, 4F, 18F).texOffs(164, 142).addBox(-10F, -4F, -9F, 18F, 8F, 18F).texOffs(236, 142).addBox(-10F, -2F, -11F, 18F, 4F, 22F).texOffs(80, 220).addBox(-12F, -7F, -9F, 18F, 4F, 18F), PartPose.offsetAndRotation(-30F, -44F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(308, 242).addBox(-7F, 4F, -3F, 14F, 12F, 6F).texOffs(316, 142).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(340, 142).addBox(-3F, 4F, -7F, 6F, 12F, 14F).texOffs(380, 142).addBox(-5F, 2F, -5F, 10F, 16F, 10F).texOffs(348, 242).addBox(-9F, 24F, -5F, 18F, 8F, 10F).texOffs(420, 142).addBox(-5F, 20F, -5F, 10F, 16F, 10F).texOffs(0, 168).addBox(-5F, 24F, -9F, 10F, 8F, 18F).texOffs(56, 168).addBox(-7F, 22F, -7F, 14F, 12F, 14F).texOffs(252, 264).addBox(-9F, 35F, -9F, 18F, 4F, 10F).texOffs(308, 264).addBox(-8F, 10.2F, -2F, 4F, 10F, 4F).texOffs(100, 282).addBox(-4.8F, 13.8F, 0F, 4F, 6F, 4F).texOffs(156, 282).addBox(-10.4F, 15.6F, -4F, 4F, 4F, 4F), PartPose.offsetAndRotation(-1F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(152, 220).addBox(-7F, 4F, -4F, 16F, 14F, 8F).texOffs(276, 82).addBox(-3F, 0F, -4F, 8F, 22F, 8F).texOffs(308, 82).addBox(-3F, 4F, -8F, 8F, 14F, 16F).texOffs(356, 82).addBox(-5F, 2F, -6F, 12F, 18F, 12F).texOffs(404, 242).addBox(-1F, -20.8F, -2F, 6F, 14F, 4F).texOffs(120, 242).addBox(0F, -21.8F, -2F, 4F, 16F, 4F).texOffs(136, 242).addBox(0F, -20.8F, -3F, 4F, 14F, 6F).texOffs(16, 282).addBox(4.2F, -15.2F, 0F, 6F, 8F, 4F).texOffs(324, 264).addBox(5.2F, -16.2F, 0F, 4F, 10F, 4F).texOffs(340, 264).addBox(5.2F, -15.2F, -1F, 4F, 8F, 6F).texOffs(36, 282).addBox(-3.9F, -13.9F, -4F, 4F, 8F, 4F).texOffs(200, 220).addBox(-10F, -2F, -9F, 22F, 4F, 18F).texOffs(112, 168).addBox(-8F, -4F, -9F, 18F, 8F, 18F).texOffs(184, 168).addBox(-8F, -2F, -11F, 18F, 4F, 22F).texOffs(280, 220).addBox(-6F, -7F, -9F, 18F, 4F, 18F), PartPose.offsetAndRotation(30F, -44F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(424, 242).addBox(-7F, 4F, -3F, 14F, 12F, 6F).texOffs(264, 168).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(288, 168).addBox(-3F, 4F, -7F, 6F, 12F, 14F).texOffs(328, 168).addBox(-5F, 2F, -5F, 10F, 16F, 10F).texOffs(0, 264).addBox(-9F, 24F, -5F, 18F, 8F, 10F).texOffs(368, 168).addBox(-5F, 20F, -5F, 10F, 16F, 10F).texOffs(408, 168).addBox(-5F, 24F, -9F, 10F, 8F, 18F).texOffs(0, 194).addBox(-7F, 22F, -7F, 14F, 12F, 14F).texOffs(360, 264).addBox(-9F, 35F, -9F, 18F, 4F, 10F).texOffs(416, 264).addBox(4F, 10.2F, -2F, 4F, 10F, 4F).texOffs(116, 282).addBox(7.2F, 13.8F, 0F, 4F, 6F, 4F).texOffs(172, 282).addBox(1.6F, 15.6F, -4F, 4F, 4F, 4F), PartPose.offsetAndRotation(1F, 22F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("pulse_core", CubeListBuilder.create().texOffs(52, 282).addBox(-4F, -4F, -2F, 8F, 8F, 4F), PartPose.offsetAndRotation(0F, -30F, -16F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(352, 220).addBox(-8F, 4F, -4F, 16F, 14F, 8F).texOffs(404, 82).addBox(-4F, 0F, -4F, 8F, 22F, 8F).texOffs(436, 82).addBox(-4F, 4F, -8F, 8F, 14F, 16F).texOffs(0, 112).addBox(-6F, 2F, -6F, 12F, 18F, 12F), PartPose.offsetAndRotation(-12F, -20F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(400, 220).addBox(-8F, 4F, -4F, 16F, 14F, 8F).texOffs(48, 112).addBox(-4F, 0F, -4F, 8F, 22F, 8F).texOffs(80, 112).addBox(-4F, 4F, -8F, 8F, 14F, 16F).texOffs(128, 112).addBox(-6F, 2F, -6F, 12F, 18F, 12F).texOffs(56, 194).addBox(-10F, 18F, -14F, 20F, 4F, 22F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(448, 220).addBox(-8F, 4F, -4F, 16F, 14F, 8F).texOffs(176, 112).addBox(-4F, 0F, -4F, 8F, 22F, 8F).texOffs(208, 112).addBox(-4F, 4F, -8F, 8F, 14F, 16F).texOffs(256, 112).addBox(-6F, 2F, -6F, 12F, 18F, 12F), PartPose.offsetAndRotation(12F, -20F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(0, 242).addBox(-8F, 4F, -4F, 16F, 14F, 8F).texOffs(304, 112).addBox(-4F, 0F, -4F, 8F, 22F, 8F).texOffs(336, 112).addBox(-4F, 4F, -8F, 8F, 14F, 16F).texOffs(384, 112).addBox(-6F, 2F, -6F, 12F, 18F, 12F).texOffs(140, 194).addBox(-10F, 18F, -14F, 20F, 4F, 22F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
