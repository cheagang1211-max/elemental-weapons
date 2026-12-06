// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class TideKnightModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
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

	public TideKnightModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(120, 0).addBox(-8F, -18F, -3F, 16F, 20F, 6F).texOffs(40, 0).addBox(-6F, -20F, -3F, 12F, 24F, 6F).texOffs(76, 0).addBox(-6F, -18F, -5F, 12F, 20F, 10F).texOffs(172, 154).addBox(-3F, -15F, -6.6F, 6F, 6F, 2F).texOffs(28, 80).addBox(-9F, 1F, -6F, 18F, 4F, 12F).texOffs(88, 80).addBox(-9F, -21F, -6F, 18F, 4F, 12F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 130).addBox(-7F, -10F, -3F, 14F, 6F, 6F).texOffs(136, 54).addBox(-3F, -14F, -3F, 6F, 14F, 6F).texOffs(160, 54).addBox(-3F, -10F, -7F, 6F, 6F, 14F).texOffs(200, 54).addBox(-5F, -12F, -5F, 10F, 10F, 10F).texOffs(204, 154).addBox(-8F, -2F, -8.6F, 16F, 2F, 2F).texOffs(0, 80).addBox(-1F, -17F, -4F, 2F, 6F, 12F).texOffs(68, 142).addBox(-1F, -19F, 3F, 2F, 4F, 6F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(44, 114).addBox(-4F, 1F, -2F, 6F, 10F, 4F).texOffs(148, 80).addBox(-3F, 0F, -2F, 4F, 12F, 4F).texOffs(164, 80).addBox(-3F, 1F, -3F, 4F, 10F, 6F).texOffs(40, 130).addBox(-7F, -2F, -4F, 12F, 4F, 8F).texOffs(184, 80).addBox(-5F, -4F, -4F, 8F, 8F, 8F).texOffs(216, 80).addBox(-5F, -2F, -6F, 8F, 4F, 12F).texOffs(80, 130).addBox(-7F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(-10F, -18F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(64, 114).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(0, 98).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(16, 98).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(0, 0).addBox(-1F, -14F, -5F, 2F, 52F, 2F).texOffs(84, 142).addBox(-3F, -18F, -7F, 6F, 4F, 6F).texOffs(112, 130).addBox(-1F, -27F, -5F, 2F, 10F, 2F).texOffs(188, 154).addBox(-4F, -23F, -5F, 2F, 6F, 2F).texOffs(196, 154).addBox(2F, -23F, -5F, 2F, 6F, 2F).texOffs(108, 142).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(120, 130).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(144, 130).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(-1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(84, 114).addBox(-2F, 1F, -2F, 6F, 10F, 4F).texOffs(36, 98).addBox(-1F, 0F, -2F, 4F, 12F, 4F).texOffs(52, 98).addBox(-1F, 1F, -3F, 4F, 10F, 6F).texOffs(172, 130).addBox(-5F, -2F, -4F, 12F, 4F, 8F).texOffs(72, 98).addBox(-3F, -4F, -4F, 8F, 8F, 8F).texOffs(104, 98).addBox(-3F, -2F, -6F, 8F, 4F, 12F).texOffs(212, 130).addBox(-1F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(10F, -18F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(104, 114).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(144, 98).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(160, 98).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(8, 0).addBox(3F, -1F, -7F, 2F, 18F, 14F).texOffs(0, 142).addBox(4.2F, 5F, -3F, 2F, 6F, 6F).texOffs(136, 142).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(16, 142).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(40, 142).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition cape1 = body.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(164, 142).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, -18F, 5.6F, 0F, 0F, 0F));
		PartDefinition cape2 = cape1.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(200, 142).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition cape3 = cape2.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(0, 154).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition cape4 = cape3.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(36, 154).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		cape4.addOrReplaceChild("cape5", CubeListBuilder.create().texOffs(72, 154).addBox(-8F, 0F, -1F, 16F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(56, 54).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(164, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(180, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(108, 154).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(124, 114).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(148, 114).addBox(-3F, 2F, -5F, 6F, 4F, 10F), PartPose.offsetAndRotation(-4F, -20F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(76, 54).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(200, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(216, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(180, 98).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(96, 54).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(236, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(0, 54).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(140, 154).addBox(-5F, 2F, -3F, 10F, 4F, 6F).texOffs(180, 114).addBox(-3F, 0F, -3F, 6F, 8F, 6F).texOffs(204, 114).addBox(-3F, 2F, -5F, 6F, 4F, 10F), PartPose.offsetAndRotation(4F, -20F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(116, 54).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(20, 54).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(36, 54).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(0, 114).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
