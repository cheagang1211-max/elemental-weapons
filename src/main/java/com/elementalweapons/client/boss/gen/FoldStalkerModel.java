// 자동 생성 파일 (tools/bossgen/spacemobs.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class FoldStalkerModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "halo"},
			{"body", "swayA1"},
			{"body", "swayB1"},
			{"body", "swayC1"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public FoldStalkerModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(204, 80).addBox(-9F, -17.8F, -3F, 18F, 6F, 6F).texOffs(192, 28).addBox(-7F, -19.8F, -3F, 14F, 10F, 6F).texOffs(0, 50).addBox(-7F, -17.8F, -5F, 14F, 6F, 10F).texOffs(76, 106).addBox(-6F, -21.8F, -4F, 12F, 2F, 8F).texOffs(116, 106).addBox(-6F, -7.2F, -3F, 12F, 4F, 6F).texOffs(0, 94).addBox(-5F, -8.2F, -3F, 10F, 6F, 6F).texOffs(32, 94).addBox(-5F, -7.2F, -4F, 10F, 4F, 8F).texOffs(32, 118).addBox(-3F, -9.8F, -3F, 6F, 2F, 6F).texOffs(68, 94).addBox(-8F, 1.2F, -4F, 16F, 4F, 8F).texOffs(0, 66).addBox(-7F, 0.2F, -4F, 14F, 6F, 8F).texOffs(44, 66).addBox(-7F, 1.2F, -5F, 14F, 4F, 10F).texOffs(56, 118).addBox(-3F, -1.8F, -3F, 6F, 2F, 6F).texOffs(80, 118).addBox(-3F, -17.8F, -7F, 6F, 6F, 2F).texOffs(0, 128).addBox(-8F, 2.2F, -6.6F, 16F, 2F, 2F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(116, 94).addBox(-6F, -9.8F, -3F, 12F, 6F, 6F).texOffs(84, 28).addBox(-3F, -12.8F, -3F, 6F, 12F, 6F).texOffs(108, 28).addBox(-3F, -9.8F, -6F, 6F, 6F, 12F).texOffs(48, 50).addBox(-7F, -15.8F, -7F, 14F, 2F, 14F).texOffs(20, 28).addBox(-8.6F, -13F, -5F, 2F, 10F, 10F).texOffs(44, 28).addBox(6.6F, -13F, -5F, 2F, 10F, 10F).texOffs(152, 94).addBox(-3F, -23F, -3F, 6F, 6F, 6F).texOffs(36, 128).addBox(-7.8F, -21.8F, 1F, 2F, 2F, 2F).texOffs(44, 128).addBox(5.8F, -20.2F, 1F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -22.8F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(176, 94).addBox(-4F, 1F, -2F, 6F, 8F, 4F).texOffs(92, 66).addBox(-3F, 0F, -2F, 4F, 10F, 4F).texOffs(108, 66).addBox(-3F, 1F, -3F, 4F, 8F, 6F).texOffs(196, 94).addBox(-6.2F, -4.8F, -4F, 10F, 4F, 8F).texOffs(128, 66).addBox(-5.2F, -5.8F, -4F, 8F, 6F, 8F).texOffs(160, 66).addBox(-5.2F, -4.8F, -5F, 8F, 4F, 10F).texOffs(112, 118).addBox(-3.2F, -8.6F, -2F, 4F, 2F, 4F), PartPose.offsetAndRotation(-13.2F, -18.4F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(232, 94).addBox(-3F, 1F, -2F, 6F, 8F, 4F).texOffs(196, 66).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(212, 66).addBox(-2F, 1F, -3F, 4F, 8F, 6F).texOffs(152, 106).addBox(-4F, 3F, -2F, 8F, 6F, 4F).texOffs(232, 66).addBox(-2F, 1F, -2F, 4F, 10F, 4F).texOffs(0, 80).addBox(-2F, 3F, -4F, 4F, 6F, 8F).texOffs(176, 106).addBox(-4F, 13F, -4F, 8F, 2F, 8F).texOffs(0, 0).addBox(-1F, 16F, -5.2F, 2F, 20F, 8F).texOffs(68, 28).addBox(-1F, 17F, -6.6F, 2F, 18F, 2F).texOffs(104, 50).addBox(-1F, 35F, -5.4F, 2F, 10F, 6F).texOffs(96, 118).addBox(-1F, 45F, -4.6F, 2F, 6F, 2F), PartPose.offsetAndRotation(-1F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 106).addBox(-2F, 1F, -2F, 6F, 8F, 4F).texOffs(24, 80).addBox(-1F, 0F, -2F, 4F, 10F, 4F).texOffs(40, 80).addBox(-1F, 1F, -3F, 4F, 8F, 6F).texOffs(20, 106).addBox(-3.8F, -4.8F, -4F, 10F, 4F, 8F).texOffs(60, 80).addBox(-2.8F, -5.8F, -4F, 8F, 6F, 8F).texOffs(92, 80).addBox(-2.8F, -4.8F, -5F, 8F, 4F, 10F).texOffs(128, 118).addBox(-0.8F, -8.6F, -2F, 4F, 2F, 4F), PartPose.offsetAndRotation(13.2F, -18.4F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(56, 106).addBox(-3F, 1F, -2F, 6F, 8F, 4F).texOffs(128, 80).addBox(-2F, 0F, -2F, 4F, 10F, 4F).texOffs(144, 80).addBox(-2F, 1F, -3F, 4F, 8F, 6F).texOffs(208, 106).addBox(-4F, 3F, -2F, 8F, 6F, 4F).texOffs(164, 80).addBox(-2F, 1F, -2F, 4F, 10F, 4F).texOffs(180, 80).addBox(-2F, 3F, -4F, 4F, 6F, 8F).texOffs(0, 118).addBox(-4F, 13F, -4F, 8F, 2F, 8F).texOffs(20, 0).addBox(-1F, 16F, -5.2F, 2F, 20F, 8F).texOffs(76, 28).addBox(-1F, 17F, -6.6F, 2F, 18F, 2F).texOffs(120, 50).addBox(-1F, 35F, -5.4F, 2F, 10F, 6F).texOffs(104, 118).addBox(-1F, 45F, -4.6F, 2F, 6F, 2F), PartPose.offsetAndRotation(1F, 10F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(52, 128).addBox(13F, -1F, -1F, 2F, 2F, 2F).texOffs(144, 118).addBox(7.8995F, 7.8995F, -1F, 4F, 4F, 2F).texOffs(60, 128).addBox(-1F, 13F, -1F, 2F, 2F, 2F).texOffs(156, 118).addBox(-11.8995F, 7.8995F, -1F, 4F, 4F, 2F).texOffs(68, 128).addBox(-15F, -1F, -1F, 2F, 2F, 2F).texOffs(168, 118).addBox(-11.8995F, -11.8995F, -1F, 4F, 4F, 2F).texOffs(76, 128).addBox(-1F, -15F, -1F, 2F, 2F, 2F).texOffs(180, 118).addBox(7.8995F, -11.8995F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -14F, 10F, 0F, 0F, 0F));
		body.addOrReplaceChild("swayA1", CubeListBuilder.create().texOffs(144, 28).addBox(-3F, 0F, -1F, 6F, 16F, 2F).texOffs(192, 118).addBox(-2F, 16.8F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, 8.4F, -5.6F, 0F, 0F, 0F));
		body.addOrReplaceChild("swayB1", CubeListBuilder.create().texOffs(160, 28).addBox(-3F, 0F, -1F, 6F, 16F, 2F).texOffs(204, 118).addBox(-2F, 16.8F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(-5.6F, 8.4F, 4.8F, 0F, 0F, 0F));
		body.addOrReplaceChild("swayC1", CubeListBuilder.create().texOffs(176, 28).addBox(-3F, 0F, -1F, 6F, 16F, 2F).texOffs(216, 118).addBox(-2F, 16.8F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(5.6F, 8.4F, 4.8F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(184, 0).addBox(-3F, 1F, -2F, 6F, 18F, 4F).texOffs(40, 0).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(56, 0).addBox(-2F, 1F, -3F, 4F, 18F, 6F), PartPose.offsetAndRotation(-4.4F, -16F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(204, 0).addBox(-3F, 1F, -2F, 6F, 18F, 4F).texOffs(76, 0).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(92, 0).addBox(-2F, 1F, -3F, 4F, 18F, 6F).texOffs(136, 50).addBox(-5F, 16F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(224, 0).addBox(-3F, 1F, -2F, 6F, 18F, 4F).texOffs(112, 0).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(128, 0).addBox(-2F, 1F, -3F, 4F, 18F, 6F), PartPose.offsetAndRotation(4.4F, -16F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(0, 28).addBox(-3F, 1F, -2F, 6F, 18F, 4F).texOffs(148, 0).addBox(-2F, 0F, -2F, 4F, 20F, 4F).texOffs(164, 0).addBox(-2F, 1F, -3F, 4F, 18F, 6F).texOffs(180, 50).addBox(-5F, 16F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 20F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
