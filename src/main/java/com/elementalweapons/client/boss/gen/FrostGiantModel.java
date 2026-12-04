// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class FrostGiantModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "swayB1"},
			{"body", "head", "swayB1", "swayB2"},
			{"body", "head", "swayB1", "swayB2", "swayB3"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "cape1"},
			{"body", "cape1", "cape2"},
			{"body", "cape1", "cape2", "cape3"},
			{"body", "cape1", "cape2", "cape3", "cape4"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5", "cape6"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public FrostGiantModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(216, 0).addBox(-16F, -46F, -4F, 32F, 32F, 8F).texOffs(0, 0).addBox(-10F, -52F, -4F, 20F, 44F, 8F).texOffs(56, 0).addBox(-10F, -46F, -10F, 20F, 32F, 20F).texOffs(136, 0).addBox(-13F, -49F, -7F, 26F, 38F, 14F).texOffs(80, 140).addBox(-20F, -47F, -8F, 40F, 6F, 16F).texOffs(264, 52).addBox(-16F, -51F, -8F, 32F, 14F, 16F).texOffs(360, 52).addBox(-16F, -47F, -12F, 32F, 6F, 24F).texOffs(0, 84).addBox(-18F, -49F, -10F, 36F, 10F, 20F).texOffs(232, 84).addBox(-14F, -32F, -11.4F, 28F, 24F, 2F).texOffs(192, 140).addBox(-17F, -10F, -9F, 34F, 4F, 18F).texOffs(292, 84).addBox(-15F, -12F, -9F, 30F, 8F, 18F).texOffs(388, 84).addBox(-15F, -10F, -11F, 30F, 4F, 22F).texOffs(276, 238).addBox(-4F, -11F, -12.6F, 8F, 6F, 2F).texOffs(192, 238).addBox(-18F, -57F, -2F, 4F, 6F, 4F).texOffs(208, 238).addBox(-7.3333F, -57F, -2F, 4F, 6F, 4F).texOffs(224, 238).addBox(3.3333F, -57F, -2F, 4F, 6F, 4F).texOffs(240, 238).addBox(14F, -57F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, -32F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 238).addBox(-9F, -11F, -3F, 18F, 6F, 6F).texOffs(248, 114).addBox(-3F, -17F, -3F, 6F, 18F, 6F).texOffs(272, 114).addBox(-3F, -11F, -9F, 6F, 6F, 18F).texOffs(320, 114).addBox(-6F, -14F, -6F, 12F, 12F, 12F).texOffs(296, 238).addBox(-9F, -5F, -10F, 18F, 6F, 2F).texOffs(336, 238).addBox(-7F, -25F, -1F, 2F, 6F, 2F).texOffs(48, 238).addBox(-3F, -27F, -1F, 2F, 10F, 2F).texOffs(56, 238).addBox(1F, -27F, -1F, 2F, 10F, 2F).texOffs(344, 238).addBox(5F, -25F, -1F, 2F, 6F, 2F).texOffs(440, 164).addBox(-9F, -19F, -9F, 18F, 2F, 18F), PartPose.offsetAndRotation(0F, -64F, 0F, 0F, 0F, 0F));
		PartDefinition swayB1 = head.addOrReplaceChild("swayB1", CubeListBuilder.create().texOffs(64, 238).addBox(-8F, 0F, -2F, 16F, 8F, 4F), PartPose.offsetAndRotation(0F, 0F, -8F, 0F, 0F, 0F));
		PartDefinition swayB2 = swayB1.addOrReplaceChild("swayB2", CubeListBuilder.create().texOffs(104, 238).addBox(-6F, 0F, -2F, 12F, 8F, 4F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		swayB2.addOrReplaceChild("swayB3", CubeListBuilder.create().texOffs(256, 238).addBox(-4F, 0F, -1F, 8F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 114).addBox(-7F, 3F, -3F, 12F, 20F, 6F).texOffs(296, 0).addBox(-4F, 0F, -3F, 6F, 26F, 6F).texOffs(320, 0).addBox(-4F, 3F, -6F, 6F, 20F, 12F).texOffs(176, 186).addBox(-10F, -2F, -7F, 18F, 4F, 14F).texOffs(296, 140).addBox(-8F, -4F, -7F, 14F, 8F, 14F).texOffs(352, 140).addBox(-8F, -2F, -9F, 14F, 4F, 18F).texOffs(240, 186).addBox(-10F, -7F, -7F, 14F, 4F, 14F), PartPose.offsetAndRotation(-20F, -60F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(368, 114).addBox(-6F, 3F, -3F, 12F, 18F, 6F).texOffs(112, 84).addBox(-3F, 0F, -3F, 6F, 24F, 6F).texOffs(136, 84).addBox(-3F, 3F, -6F, 6F, 18F, 12F).texOffs(416, 140).addBox(-3F, 15F, -6F, 6F, 18F, 4F).texOffs(404, 114).addBox(-2F, 14F, -6F, 4F, 20F, 4F).texOffs(420, 114).addBox(-2F, 15F, -7F, 4F, 18F, 6F).texOffs(296, 186).addBox(-7F, 36F, -7F, 14F, 12F, 6F).texOffs(36, 114).addBox(-3F, 32F, -7F, 6F, 20F, 6F).texOffs(60, 114).addBox(-3F, 36F, -11F, 6F, 12F, 14F).texOffs(100, 114).addBox(-5F, 34F, -9F, 10F, 16F, 10F).texOffs(136, 238).addBox(-9F, 36F, -6F, 4F, 8F, 4F).texOffs(152, 238).addBox(5F, 42F, -6F, 4F, 8F, 4F).texOffs(168, 238).addBox(-3F, 50F, -7F, 6F, 6F, 6F).texOffs(284, 206).addBox(-7F, 5F, -5F, 14F, 6F, 10F).texOffs(0, 186).addBox(-5F, 3F, -5F, 10F, 10F, 10F).texOffs(40, 186).addBox(-5F, 5F, -7F, 10F, 6F, 14F).texOffs(332, 206).addBox(-7F, 25F, -6F, 14F, 4F, 12F).texOffs(336, 186).addBox(-6F, 24F, -6F, 12F, 6F, 12F).texOffs(384, 186).addBox(-6F, 25F, -7F, 12F, 4F, 14F), PartPose.offsetAndRotation(-1F, 26F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(140, 114).addBox(-5F, 3F, -3F, 12F, 20F, 6F).texOffs(356, 0).addBox(-2F, 0F, -3F, 6F, 26F, 6F).texOffs(380, 0).addBox(-2F, 3F, -6F, 6F, 20F, 12F).texOffs(436, 186).addBox(-8F, -2F, -7F, 18F, 4F, 14F).texOffs(436, 140).addBox(-6F, -4F, -7F, 14F, 8F, 14F).texOffs(0, 164).addBox(-6F, -2F, -9F, 14F, 4F, 18F).texOffs(0, 206).addBox(-4F, -7F, -7F, 14F, 4F, 14F), PartPose.offsetAndRotation(20F, -60F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(440, 114).addBox(-6F, 3F, -3F, 12F, 18F, 6F).texOffs(172, 84).addBox(-3F, 0F, -3F, 6F, 24F, 6F).texOffs(196, 84).addBox(-3F, 3F, -6F, 6F, 18F, 12F).texOffs(384, 206).addBox(-7F, 5F, -5F, 14F, 6F, 10F).texOffs(88, 186).addBox(-5F, 3F, -5F, 10F, 10F, 10F).texOffs(128, 186).addBox(-5F, 5F, -7F, 10F, 6F, 14F).texOffs(432, 206).addBox(-7F, 25F, -6F, 14F, 4F, 12F).texOffs(56, 206).addBox(-6F, 24F, -6F, 12F, 6F, 12F).texOffs(104, 206).addBox(-6F, 25F, -7F, 12F, 4F, 14F), PartPose.offsetAndRotation(1F, 26F, 0F, 0F, 0F, 0F));
		PartDefinition cape1 = body.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(0, 224).addBox(-18F, 0F, -2F, 36F, 10F, 4F), PartPose.offsetAndRotation(0F, -58F, 12F, 0F, 0F, 0F));
		PartDefinition cape2 = cape1.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(80, 224).addBox(-18F, 0F, -2F, 36F, 10F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape3 = cape2.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(160, 224).addBox(-18F, 0F, -2F, 36F, 10F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape4 = cape3.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(240, 224).addBox(-17F, 0F, -2F, 34F, 10F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape5 = cape4.addOrReplaceChild("cape5", CubeListBuilder.create().texOffs(316, 224).addBox(-17F, 0F, -2F, 34F, 10F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		cape5.addOrReplaceChild("cape6", CubeListBuilder.create().texOffs(392, 224).addBox(-17F, 0F, -2F, 34F, 10F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 140).addBox(-7F, 4F, -3F, 14F, 18F, 6F).texOffs(416, 0).addBox(-3F, 0F, -3F, 6F, 26F, 6F).texOffs(440, 0).addBox(-3F, 4F, -7F, 6F, 18F, 14F).texOffs(0, 52).addBox(-5F, 2F, -5F, 10F, 22F, 10F).texOffs(156, 206).addBox(-9F, 2F, -7F, 18F, 4F, 14F).texOffs(64, 164).addBox(-7F, 0F, -7F, 14F, 8F, 14F).texOffs(120, 164).addBox(-7F, 2F, -9F, 14F, 4F, 18F), PartPose.offsetAndRotation(-8F, -28F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(176, 114).addBox(-6F, 3F, -3F, 12F, 20F, 6F).texOffs(40, 52).addBox(-3F, 0F, -3F, 6F, 26F, 6F).texOffs(64, 52).addBox(-3F, 3F, -6F, 6F, 20F, 12F).texOffs(184, 164).addBox(-8F, 22F, -12F, 16F, 4F, 18F), PartPose.offsetAndRotation(0F, 26F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(40, 140).addBox(-7F, 4F, -3F, 14F, 18F, 6F).texOffs(100, 52).addBox(-3F, 0F, -3F, 6F, 26F, 6F).texOffs(124, 52).addBox(-3F, 4F, -7F, 6F, 18F, 14F).texOffs(164, 52).addBox(-5F, 2F, -5F, 10F, 22F, 10F).texOffs(220, 206).addBox(-9F, 2F, -7F, 18F, 4F, 14F).texOffs(252, 164).addBox(-7F, 0F, -7F, 14F, 8F, 14F).texOffs(308, 164).addBox(-7F, 2F, -9F, 14F, 4F, 18F), PartPose.offsetAndRotation(8F, -28F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(212, 114).addBox(-6F, 3F, -3F, 12F, 20F, 6F).texOffs(204, 52).addBox(-3F, 0F, -3F, 6F, 26F, 6F).texOffs(228, 52).addBox(-3F, 3F, -6F, 6F, 20F, 12F).texOffs(372, 164).addBox(-8F, 22F, -12F, 16F, 4F, 18F), PartPose.offsetAndRotation(0F, 26F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
