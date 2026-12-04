// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class SteamColossusModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "spin_g920"},
			{"body", "spin_g921"},
			{"body", "bob_s1"},
			{"body", "bob_s2"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public SteamColossusModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(328, 0).addBox(-24F, -44F, -6F, 48F, 24F, 12F).texOffs(0, 0).addBox(-16F, -52F, -6F, 32F, 40F, 12F).texOffs(88, 0).addBox(-16F, -44F, -14F, 32F, 24F, 28F).texOffs(208, 0).addBox(-20F, -48F, -10F, 40F, 32F, 20F).texOffs(48, 220).addBox(-10F, -40F, -15.4F, 20F, 20F, 2F).texOffs(12, 302).addBox(-12F, -31F, -16.2F, 24F, 2F, 2F).texOffs(64, 302).addBox(-12F, -23F, -16.2F, 24F, 2F, 2F).texOffs(304, 86).addBox(-26F, -56F, -13F, 52F, 4F, 26F).texOffs(0, 52).addBox(-24F, -58F, -13F, 48F, 8F, 26F).texOffs(148, 52).addBox(-24F, -56F, -15F, 48F, 4F, 30F).texOffs(0, 172).addBox(-18F, -12F, -10F, 36F, 4F, 20F).texOffs(0, 118).addBox(-16F, -14F, -10F, 32F, 8F, 20F).texOffs(104, 118).addBox(-16F, -12F, -12F, 32F, 4F, 24F).texOffs(412, 284).addBox(-22F, -22F, -15.8F, 4F, 4F, 2F).texOffs(92, 220).addBox(-15F, -81F, 8F, 6F, 18F, 4F).texOffs(112, 172).addBox(-14F, -82F, 8F, 4F, 20F, 4F).texOffs(128, 172).addBox(-14F, -81F, 7F, 4F, 18F, 6F).texOffs(112, 220).addBox(9F, -81F, 8F, 6F, 18F, 4F).texOffs(148, 172).addBox(10F, -82F, 8F, 4F, 20F, 4F).texOffs(164, 172).addBox(10F, -81F, 7F, 4F, 18F, 6F).texOffs(300, 284).addBox(-16F, -84F, 6F, 8F, 2F, 8F).texOffs(332, 284).addBox(8F, -84F, 6F, 8F, 2F, 8F).texOffs(184, 172).addBox(-16F, -50F, 13F, 32F, 20F, 4F), PartPose.offsetAndRotation(0F, -32F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(144, 264).addBox(-10F, -12F, -5F, 20F, 8F, 10F).texOffs(424, 118).addBox(-6F, -16F, -5F, 12F, 16F, 10F).texOffs(0, 146).addBox(-6F, -12F, -9F, 12F, 8F, 18F).texOffs(60, 146).addBox(-8F, -14F, -7F, 16F, 12F, 14F).texOffs(12, 284).addBox(-6F, -20F, -6F, 12F, 4F, 12F).texOffs(60, 284).addBox(-14F, -12F, -4F, 4F, 8F, 8F).texOffs(84, 284).addBox(10F, -12F, -4F, 4F, 8F, 8F).texOffs(364, 284).addBox(-2F, -25F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, -60F, -4F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(372, 220).addBox(-8F, 4F, -3F, 14F, 14F, 6F).texOffs(216, 118).addBox(-4F, 0F, -3F, 6F, 22F, 6F).texOffs(240, 118).addBox(-4F, 4F, -7F, 6F, 14F, 14F).texOffs(280, 118).addBox(-6F, 2F, -5F, 10F, 18F, 10F).texOffs(412, 220).addBox(-11F, -2F, -8F, 20F, 4F, 16F).texOffs(256, 172).addBox(-9F, -4F, -8F, 16F, 8F, 16F).texOffs(320, 172).addBox(-9F, -2F, -10F, 16F, 4F, 20F).texOffs(0, 244).addBox(-11F, -7F, -8F, 16F, 4F, 16F), PartPose.offsetAndRotation(-28F, -54F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(204, 264).addBox(-7F, 4F, -3F, 14F, 12F, 6F).texOffs(120, 146).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(144, 146).addBox(-3F, 4F, -7F, 6F, 12F, 14F).texOffs(184, 146).addBox(-5F, 2F, -5F, 10F, 16F, 10F).texOffs(244, 264).addBox(-3F, 17F, -2F, 6F, 14F, 4F).texOffs(64, 244).addBox(-2F, 16F, -2F, 4F, 16F, 4F).texOffs(80, 244).addBox(-2F, 17F, -3F, 4F, 14F, 6F).texOffs(164, 284).addBox(-10F, 33F, -3F, 20F, 6F, 6F).texOffs(100, 244).addBox(-6F, 29F, -3F, 12F, 14F, 6F).texOffs(136, 244).addBox(-6F, 33F, -7F, 12F, 6F, 14F).texOffs(188, 244).addBox(-8F, 31F, -5F, 16F, 10F, 10F).texOffs(240, 244).addBox(-12F, 31F, -5F, 2F, 10F, 10F).texOffs(264, 244).addBox(10F, 31F, -5F, 2F, 10F, 10F).texOffs(264, 264).addBox(-9F, 4F, -7F, 18F, 4F, 14F).texOffs(132, 220).addBox(-7F, 2F, -7F, 14F, 8F, 14F).texOffs(188, 220).addBox(-7F, 4F, -9F, 14F, 4F, 18F), PartPose.offsetAndRotation(-1F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(288, 244).addBox(-6F, 4F, -3F, 14F, 14F, 6F).texOffs(320, 118).addBox(-2F, 0F, -3F, 6F, 22F, 6F).texOffs(344, 118).addBox(-2F, 4F, -7F, 6F, 14F, 14F).texOffs(384, 118).addBox(-4F, 2F, -5F, 10F, 18F, 10F).texOffs(328, 244).addBox(-9F, -2F, -8F, 20F, 4F, 16F).texOffs(392, 172).addBox(-7F, -4F, -8F, 16F, 8F, 16F).texOffs(0, 196).addBox(-7F, -2F, -10F, 16F, 4F, 20F).texOffs(400, 244).addBox(-5F, -7F, -8F, 16F, 4F, 16F), PartPose.offsetAndRotation(28F, -54F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(328, 264).addBox(-7F, 4F, -3F, 14F, 12F, 6F).texOffs(224, 146).addBox(-3F, 0F, -3F, 6F, 20F, 6F).texOffs(248, 146).addBox(-3F, 4F, -7F, 6F, 12F, 14F).texOffs(288, 146).addBox(-5F, 2F, -5F, 10F, 16F, 10F).texOffs(368, 264).addBox(-9F, 4F, -7F, 18F, 4F, 14F).texOffs(252, 220).addBox(-7F, 2F, -7F, 14F, 8F, 14F).texOffs(308, 220).addBox(-7F, 4F, -9F, 14F, 4F, 18F).texOffs(216, 284).addBox(-6F, 23F, -5F, 12F, 6F, 6F).texOffs(432, 264).addBox(-3F, 20F, -5F, 6F, 12F, 6F).texOffs(456, 264).addBox(-3F, 23F, -8F, 6F, 6F, 12F).texOffs(380, 284).addBox(-4F, 32F, -6F, 8F, 2F, 8F), PartPose.offsetAndRotation(1F, 22F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("spin_g920", CubeListBuilder.create().texOffs(108, 284).addBox(-6F, -6F, -1F, 12F, 12F, 2F).texOffs(424, 284).addBox(-8F, -2F, -1F, 16F, 4F, 2F).texOffs(492, 264).addBox(-2F, -8F, -1F, 4F, 16F, 2F).texOffs(460, 284).addBox(-2F, -2F, -2F, 4F, 4F, 2F), PartPose.offsetAndRotation(-18F, -40F, -15.2F, 0F, 0F, 0F));
		body.addOrReplaceChild("spin_g921", CubeListBuilder.create().texOffs(136, 284).addBox(-6F, -6F, -1F, 12F, 12F, 2F).texOffs(472, 284).addBox(-8F, -2F, -1F, 16F, 4F, 2F).texOffs(0, 284).addBox(-2F, -8F, -1F, 4F, 16F, 2F).texOffs(0, 302).addBox(-2F, -2F, -2F, 4F, 4F, 2F), PartPose.offsetAndRotation(18F, -42F, -15.2F, 0F, 0F, 0F));
		body.addOrReplaceChild("bob_s1", CubeListBuilder.create().texOffs(252, 284).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-12F, -88F, 10F, 0F, 0F, 0F));
		body.addOrReplaceChild("bob_s2", CubeListBuilder.create().texOffs(276, 284).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(12F, -90F, 10F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(72, 196).addBox(-8F, 4F, -4F, 16F, 16F, 8F).texOffs(304, 52).addBox(-4F, 0F, -4F, 8F, 24F, 8F).texOffs(336, 52).addBox(-4F, 4F, -8F, 8F, 16F, 16F).texOffs(384, 52).addBox(-6F, 2F, -6F, 12F, 20F, 12F).texOffs(0, 264).addBox(-10F, 2F, -8F, 20F, 4F, 16F).texOffs(120, 196).addBox(-8F, 0F, -8F, 16F, 8F, 16F).texOffs(184, 196).addBox(-8F, 2F, -10F, 16F, 4F, 20F), PartPose.offsetAndRotation(-12F, -24F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(256, 196).addBox(-8F, 4F, -4F, 16F, 16F, 8F).texOffs(432, 52).addBox(-4F, 0F, -4F, 8F, 24F, 8F).texOffs(464, 52).addBox(-4F, 4F, -8F, 8F, 16F, 16F).texOffs(0, 86).addBox(-6F, 2F, -6F, 12F, 20F, 12F).texOffs(328, 146).addBox(-10F, 20F, -14F, 20F, 4F, 22F), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(304, 196).addBox(-8F, 4F, -4F, 16F, 16F, 8F).texOffs(48, 86).addBox(-4F, 0F, -4F, 8F, 24F, 8F).texOffs(80, 86).addBox(-4F, 4F, -8F, 8F, 16F, 16F).texOffs(128, 86).addBox(-6F, 2F, -6F, 12F, 20F, 12F).texOffs(72, 264).addBox(-10F, 2F, -8F, 20F, 4F, 16F).texOffs(352, 196).addBox(-8F, 0F, -8F, 16F, 8F, 16F).texOffs(416, 196).addBox(-8F, 2F, -10F, 16F, 4F, 20F), PartPose.offsetAndRotation(12F, -24F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(0, 220).addBox(-8F, 4F, -4F, 16F, 16F, 8F).texOffs(176, 86).addBox(-4F, 0F, -4F, 8F, 24F, 8F).texOffs(208, 86).addBox(-4F, 4F, -8F, 8F, 16F, 16F).texOffs(256, 86).addBox(-6F, 2F, -6F, 12F, 20F, 12F).texOffs(412, 146).addBox(-10F, 20F, -14F, 20F, 4F, 22F), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
