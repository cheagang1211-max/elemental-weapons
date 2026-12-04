// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class LumielModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "halo"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"body", "swayS1"},
			{"body", "swayS1", "swayS2"},
			{"body", "swayS1", "swayS2", "swayS3"},
			{"body", "cape1"},
			{"body", "cape1", "cape2"},
			{"body", "cape1", "cape2", "cape3"},
			{"body", "cape1", "cape2", "cape3", "cape4"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public LumielModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(300, 124).addBox(-12F, -40F, -3F, 24F, 24F, 6F).texOffs(288, 46).addBox(-8F, -44F, -3F, 16F, 32F, 6F).texOffs(332, 46).addBox(-8F, -40F, -7F, 16F, 24F, 14F).texOffs(392, 46).addBox(-10F, -42F, -5F, 20F, 28F, 10F).texOffs(168, 274).addBox(-6F, -40F, -8.6F, 12F, 12F, 2F).texOffs(352, 306).addBox(-2F, -36F, -9.6F, 4F, 4F, 2F).texOffs(204, 236).addBox(-13F, -14F, -7F, 26F, 4F, 14F).texOffs(0, 236).addBox(-12F, -15F, -7F, 24F, 6F, 14F).texOffs(76, 236).addBox(-12F, -14F, -8F, 24F, 4F, 16F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(52, 274).addBox(-8F, -12F, -4F, 16F, 8F, 8F).texOffs(56, 188).addBox(-4F, -16F, -4F, 8F, 16F, 8F).texOffs(88, 188).addBox(-4F, -12F, -8F, 8F, 8F, 16F).texOffs(136, 188).addBox(-6F, -14F, -6F, 12F, 12F, 12F).texOffs(184, 188).addBox(-2F, -20F, -9F, 4F, 6F, 18F).texOffs(100, 274).addBox(-10F, -13F, -3F, 2F, 6F, 10F).texOffs(124, 274).addBox(8F, -13F, -3F, 2F, 6F, 10F).texOffs(96, 292).addBox(-12F, -18F, 2F, 2F, 8F, 4F).texOffs(108, 292).addBox(10F, -18F, 2F, 2F, 8F, 4F), PartPose.offsetAndRotation(0F, -48F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(456, 306).addBox(-12F, -13F, -1F, 24F, 2F, 2F).texOffs(0, 314).addBox(-12F, 11F, -1F, 24F, 2F, 2F).texOffs(296, 158).addBox(-13F, -12F, -1F, 2F, 24F, 2F).texOffs(304, 158).addBox(11F, -12F, -1F, 2F, 24F, 2F).texOffs(364, 306).addBox(-11F, -11F, -1F, 4F, 4F, 2F).texOffs(376, 306).addBox(7F, -11F, -1F, 4F, 4F, 2F).texOffs(388, 306).addBox(-11F, 7F, -1F, 4F, 4F, 2F).texOffs(400, 306).addBox(7F, 7F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -66F, 6F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(284, 236).addBox(-5F, 2F, -2F, 8F, 14F, 4F).texOffs(308, 188).addBox(-3F, 0F, -2F, 4F, 18F, 4F).texOffs(324, 188).addBox(-3F, 2F, -4F, 4F, 14F, 8F).texOffs(196, 274).addBox(-8F, -2F, -5F, 14F, 4F, 10F).texOffs(308, 236).addBox(-6F, -4F, -5F, 10F, 8F, 10F).texOffs(348, 236).addBox(-6F, -2F, -7F, 10F, 4F, 14F).texOffs(244, 274).addBox(-8F, -7F, -5F, 10F, 4F, 10F), PartPose.offsetAndRotation(-14F, -44F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(396, 236).addBox(-4F, 2F, -2F, 8F, 14F, 4F).texOffs(348, 188).addBox(-2F, 0F, -2F, 4F, 18F, 4F).texOffs(364, 188).addBox(-2F, 2F, -4F, 4F, 14F, 8F).texOffs(448, 292).addBox(-2F, 21F, -8F, 4F, 6F, 4F).texOffs(412, 306).addBox(-7F, 27F, -8F, 14F, 2F, 4F).texOffs(184, 0).addBox(-3F, 30F, -7F, 6F, 40F, 2F).texOffs(448, 306).addBox(-1F, 70F, -7F, 2F, 4F, 2F).texOffs(120, 292).addBox(-5F, 19F, -4F, 10F, 4F, 8F).texOffs(284, 274).addBox(-4F, 18F, -4F, 8F, 6F, 8F).texOffs(316, 274).addBox(-4F, 19F, -5F, 8F, 4F, 10F), PartPose.offsetAndRotation(-1F, 18F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(420, 236).addBox(-3F, 2F, -2F, 8F, 14F, 4F).texOffs(388, 188).addBox(-1F, 0F, -2F, 4F, 18F, 4F).texOffs(404, 188).addBox(-1F, 2F, -4F, 4F, 14F, 8F).texOffs(352, 274).addBox(-6F, -2F, -5F, 14F, 4F, 10F).texOffs(444, 236).addBox(-4F, -4F, -5F, 10F, 8F, 10F).texOffs(0, 256).addBox(-4F, -2F, -7F, 10F, 4F, 14F).texOffs(400, 274).addBox(-2F, -7F, -5F, 10F, 4F, 10F), PartPose.offsetAndRotation(14F, -44F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(48, 256).addBox(-4F, 2F, -2F, 8F, 14F, 4F).texOffs(428, 188).addBox(-2F, 0F, -2F, 4F, 18F, 4F).texOffs(444, 188).addBox(-2F, 2F, -4F, 4F, 14F, 8F).texOffs(328, 86).addBox(4F, 0F, -8F, 2F, 20F, 16F).texOffs(148, 274).addBox(5F, 6F, -4F, 2F, 8F, 8F).texOffs(156, 292).addBox(-5F, 19F, -4F, 10F, 4F, 8F).texOffs(440, 274).addBox(-4F, 18F, -4F, 8F, 6F, 8F).texOffs(472, 274).addBox(-4F, 19F, -5F, 8F, 4F, 10F), PartPose.offsetAndRotation(1F, 18F, 0F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 306).addBox(-40F, -2F, -2F, 40F, 4F, 4F).texOffs(368, 0).addBox(-40F, 0F, 2F, 10F, 2F, 38F).texOffs(360, 124).addBox(-30F, 0F, 2F, 10F, 2F, 28F).texOffs(436, 124).addBox(-20F, 0F, 2F, 10F, 2F, 28F).texOffs(0, 46).addBox(-10F, 0F, 2F, 10F, 2F, 38F), PartPose.offsetAndRotation(-8F, -40F, 8F, -0.1745F, -0.4363F, -0.6109F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(88, 306).addBox(-40F, -2F, -2F, 40F, 4F, 4F).texOffs(0, 0).addBox(-19.8F, 0F, 2F, 2F, 2F, 44F).texOffs(200, 0).addBox(-24.6F, 0F, 2F, 2F, 2F, 40F).texOffs(0, 86).addBox(-29.4F, 0F, 2F, 2F, 2F, 36F).texOffs(364, 86).addBox(-34.2F, 0F, 2F, 2F, 2F, 32F).texOffs(76, 86).addBox(-40F, 0.6F, 2F, 8F, 2F, 36F).texOffs(0, 158).addBox(-32F, 0.6F, 2F, 8F, 2F, 28F).texOffs(432, 86).addBox(-24F, 0.6F, 2F, 8F, 2F, 32F).texOffs(312, 158).addBox(-16F, 0.6F, 2F, 8F, 2F, 24F).texOffs(148, 124).addBox(-8F, 0.6F, 2F, 8F, 2F, 30F), PartPose.offsetAndRotation(-40F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(176, 306).addBox(0F, -2F, -2F, 40F, 4F, 4F).texOffs(96, 46).addBox(0F, 0F, 2F, 10F, 2F, 38F).texOffs(72, 158).addBox(10F, 0F, 2F, 10F, 2F, 28F).texOffs(148, 158).addBox(20F, 0F, 2F, 10F, 2F, 28F).texOffs(192, 46).addBox(30F, 0F, 2F, 10F, 2F, 38F), PartPose.offsetAndRotation(8F, -40F, 8F, -0.1745F, 0.4363F, 0.6109F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(264, 306).addBox(0F, -2F, -2F, 40F, 4F, 4F).texOffs(92, 0).addBox(17.8F, 0F, 2F, 2F, 2F, 44F).texOffs(284, 0).addBox(22.6F, 0F, 2F, 2F, 2F, 40F).texOffs(164, 86).addBox(27.4F, 0F, 2F, 2F, 2F, 36F).texOffs(0, 124).addBox(32.2F, 0F, 2F, 2F, 2F, 32F).texOffs(240, 86).addBox(0F, 0.6F, 2F, 8F, 2F, 36F).texOffs(224, 158).addBox(8F, 0.6F, 2F, 8F, 2F, 28F).texOffs(68, 124).addBox(16F, 0.6F, 2F, 8F, 2F, 32F).texOffs(376, 158).addBox(24F, 0.6F, 2F, 8F, 2F, 24F).texOffs(224, 124).addBox(32F, 0.6F, 2F, 8F, 2F, 30F), PartPose.offsetAndRotation(40F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition swayS1 = body.addOrReplaceChild("swayS1", CubeListBuilder.create().texOffs(72, 256).addBox(-12F, 2F, -6F, 24F, 6F, 12F).texOffs(0, 214).addBox(-10F, 0F, -6F, 20F, 10F, 12F).texOffs(64, 214).addBox(-10F, 2F, -8F, 20F, 6F, 16F), PartPose.offsetAndRotation(0F, -12F, -2F, 0F, 0F, 0F));
		PartDefinition swayS2 = swayS1.addOrReplaceChild("swayS2", CubeListBuilder.create().texOffs(144, 256).addBox(-12F, 2F, -6F, 24F, 6F, 12F).texOffs(136, 214).addBox(-10F, 0F, -6F, 20F, 10F, 12F).texOffs(200, 214).addBox(-10F, 2F, -8F, 20F, 6F, 16F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		swayS2.addOrReplaceChild("swayS3", CubeListBuilder.create().texOffs(216, 256).addBox(-11F, 2F, -6F, 22F, 6F, 12F).texOffs(272, 214).addBox(-9F, 0F, -6F, 18F, 10F, 12F).texOffs(332, 214).addBox(-9F, 2F, -8F, 18F, 6F, 16F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape1 = body.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(192, 292).addBox(-12F, 0F, -1F, 24F, 10F, 2F), PartPose.offsetAndRotation(0F, -40F, 9F, 0F, 0F, 0F));
		PartDefinition cape2 = cape1.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(244, 292).addBox(-12F, 0F, -1F, 24F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape3 = cape2.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(296, 292).addBox(-12F, 0F, -1F, 24F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape4 = cape3.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(348, 292).addBox(-12F, 0F, -1F, 24F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		cape4.addOrReplaceChild("cape5", CubeListBuilder.create().texOffs(400, 292).addBox(-11F, 0F, -1F, 22F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(400, 214).addBox(-5F, 2F, -3F, 10F, 16F, 6F).texOffs(440, 158).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(464, 158).addBox(-3F, 2F, -5F, 6F, 16F, 10F).texOffs(0, 292).addBox(-7F, 2F, -5F, 14F, 4F, 10F).texOffs(284, 256).addBox(-5F, 0F, -5F, 10F, 8F, 10F).texOffs(324, 256).addBox(-5F, 2F, -7F, 10F, 4F, 14F), PartPose.offsetAndRotation(-6F, -34F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(156, 236).addBox(-4F, 2F, -2F, 8F, 16F, 4F).texOffs(228, 188).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(244, 188).addBox(-2F, 2F, -4F, 4F, 16F, 8F).texOffs(372, 256).addBox(-6F, 16F, -10F, 12F, 4F, 14F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(432, 214).addBox(-5F, 2F, -3F, 10F, 16F, 6F).texOffs(0, 188).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(24, 188).addBox(-3F, 2F, -5F, 6F, 16F, 10F).texOffs(48, 292).addBox(-7F, 2F, -5F, 14F, 4F, 10F).texOffs(424, 256).addBox(-5F, 0F, -5F, 10F, 8F, 10F).texOffs(464, 256).addBox(-5F, 2F, -7F, 10F, 4F, 14F), PartPose.offsetAndRotation(6F, -34F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(180, 236).addBox(-4F, 2F, -2F, 8F, 16F, 4F).texOffs(268, 188).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(284, 188).addBox(-2F, 2F, -4F, 4F, 16F, 8F).texOffs(0, 274).addBox(-6F, 16F, -10F, 12F, 4F, 14F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
