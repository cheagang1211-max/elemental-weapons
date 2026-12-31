// 자동 생성 파일 (tools/bossgen/dragons.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class ScaleGuardModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5"},
			{"body", "swayA1"},
			{"body", "swayB1"},
			{"body", "swayC1"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public ScaleGuardModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(124, 0).addBox(-8F, -18F, -3F, 16F, 20F, 6F).texOffs(44, 0).addBox(-6F, -20F, -3F, 12F, 24F, 6F).texOffs(80, 0).addBox(-6F, -18F, -5F, 12F, 20F, 10F).texOffs(120, 92).addBox(-9F, -18.4F, -6F, 18F, 4F, 12F).texOffs(88, 126).addBox(-9F, 0.8F, -5F, 18F, 4F, 10F).texOffs(16, 176).addBox(-2F, 0.8F, -7F, 4F, 4F, 2F).texOffs(96, 166).addBox(-3F, -13F, -6.8F, 6F, 6F, 2F).texOffs(28, 176).addBox(-2F, -12F, -7.6F, 4F, 4F, 2F).texOffs(144, 176).addBox(-7.2F, -5.8F, -6.4F, 4F, 2F, 2F).texOffs(156, 176).addBox(-7.2F, -2.2F, -6.4F, 4F, 2F, 2F).texOffs(168, 176).addBox(3.2F, -5.8F, -6.4F, 4F, 2F, 2F).texOffs(180, 176).addBox(3.2F, -2.2F, -6.4F, 4F, 2F, 2F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 142).addBox(-6F, -9.8F, -3F, 12F, 6F, 6F).texOffs(188, 66).addBox(-3F, -12.8F, -3F, 6F, 12F, 6F).texOffs(212, 66).addBox(-3F, -9.8F, -6F, 6F, 6F, 12F).texOffs(112, 166).addBox(-4F, -4.8F, -10.8F, 8F, 4F, 4F).texOffs(164, 154).addBox(-3F, -5.8F, -10.8F, 6F, 6F, 4F).texOffs(184, 154).addBox(-3F, -4.8F, -11.8F, 6F, 4F, 6F).texOffs(192, 176).addBox(-2F, -6.2F, -12.2F, 4F, 2F, 2F).texOffs(0, 92).addBox(-7F, -14.8F, -6.6F, 14F, 4F, 14F).texOffs(204, 176).addBox(-8F, -12.2F, -8.6F, 16F, 2F, 2F).texOffs(180, 92).addBox(-1F, -18.4F, -4.8F, 2F, 4F, 12F).texOffs(136, 166).addBox(-9.2F, -16F, 0.8F, 4F, 4F, 4F).texOffs(40, 176).addBox(-9.2F, -19F, 4.8F, 2F, 4F, 2F).texOffs(48, 176).addBox(-10.2F, -22F, 7.8F, 2F, 4F, 2F).texOffs(152, 166).addBox(5.2F, -16F, 0.8F, 4F, 4F, 4F).texOffs(56, 176).addBox(7.2F, -19F, 4.8F, 2F, 4F, 2F).texOffs(64, 176).addBox(8.2F, -22F, 7.8F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(144, 126).addBox(-4F, 1F, -2F, 6F, 10F, 4F).texOffs(208, 92).addBox(-3F, 0F, -2F, 4F, 12F, 4F).texOffs(224, 92).addBox(-3F, 1F, -3F, 4F, 10F, 6F).texOffs(36, 142).addBox(-7F, -2F, -4F, 12F, 4F, 8F).texOffs(0, 110).addBox(-5F, -4F, -4F, 8F, 8F, 8F).texOffs(32, 110).addBox(-5F, -2F, -6F, 8F, 4F, 12F).texOffs(76, 142).addBox(-7F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(-11.2F, -17.2F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(164, 126).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(72, 110).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(88, 110).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(0, 0).addBox(-1F, -16F, -5F, 2F, 64F, 2F).texOffs(168, 166).addBox(-3F, 47F, -7F, 6F, 2F, 6F).texOffs(56, 92).addBox(-1F, 48.8F, -8.2F, 2F, 12F, 6F).texOffs(208, 154).addBox(-1F, 59.8F, -8.8F, 2F, 6F, 4F).texOffs(192, 166).addBox(-1F, 50F, -1.6F, 2F, 4F, 4F).texOffs(204, 166).addBox(-2F, -18.8F, -6F, 4F, 4F, 4F).texOffs(220, 166).addBox(-2F, 48.8F, -6F, 4F, 4F, 4F).texOffs(220, 154).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(108, 142).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(132, 142).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(-1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(184, 126).addBox(-2F, 1F, -2F, 6F, 10F, 4F).texOffs(108, 110).addBox(-1F, 0F, -2F, 4F, 12F, 4F).texOffs(124, 110).addBox(-1F, 1F, -3F, 4F, 10F, 6F).texOffs(160, 142).addBox(-5F, -2F, -4F, 12F, 4F, 8F).texOffs(144, 110).addBox(-3F, -4F, -4F, 8F, 8F, 8F).texOffs(176, 110).addBox(-3F, -2F, -6F, 8F, 4F, 12F).texOffs(200, 142).addBox(-1F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(11.2F, -17.2F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(204, 126).addBox(-3F, 1F, -2F, 6F, 10F, 4F).texOffs(216, 110).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(232, 110).addBox(-2F, 1F, -3F, 4F, 10F, 6F).texOffs(8, 0).addBox(3F, -2.2F, -8F, 2F, 18F, 16F).texOffs(116, 66).addBox(4.2F, 0.8F, -5F, 2F, 12F, 10F).texOffs(236, 166).addBox(5.6F, 4.8F, -2F, 2F, 4F, 4F).texOffs(0, 176).addBox(4.2F, -3.8F, -3F, 2F, 2F, 6F).texOffs(72, 176).addBox(4.2F, 15F, -2F, 2F, 2F, 4F).texOffs(0, 166).addBox(-4F, 13F, -3F, 8F, 4F, 6F).texOffs(232, 142).addBox(-3F, 12F, -3F, 6F, 6F, 6F).texOffs(0, 154).addBox(-3F, 13F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(1F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(28, 166).addBox(-3F, -2F, 1F, 6F, 4F, 6F).texOffs(28, 154).addBox(-2F, -3F, 1F, 4F, 6F, 6F).texOffs(48, 154).addBox(-2F, -2F, 0F, 4F, 4F, 8F).texOffs(84, 176).addBox(-1F, -5.4F, 2F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 3.2F, 4.8F, -0.5585F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(52, 166).addBox(-3F, -2F, 1F, 6F, 4F, 6F).texOffs(72, 154).addBox(-2F, -3F, 1F, 4F, 6F, 6F).texOffs(92, 154).addBox(-2F, -2F, 0F, 4F, 4F, 8F).texOffs(96, 176).addBox(-1F, -4.9F, 2F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(116, 154).addBox(-2F, -2F, 0F, 4F, 4F, 8F).texOffs(108, 176).addBox(-1F, -4.4F, 2F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(140, 154).addBox(-2F, -2F, 0F, 4F, 4F, 8F).texOffs(120, 176).addBox(-1F, -3.9F, 2F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(76, 166).addBox(-1F, -1F, 0F, 2F, 2F, 8F).texOffs(132, 176).addBox(-1F, -3.4F, 2F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		body.addOrReplaceChild("swayA1", CubeListBuilder.create().texOffs(72, 92).addBox(-3F, 0F, -1F, 6F, 16F, 2F), PartPose.offsetAndRotation(0F, 3.2F, -5.6F, 0F, 0F, 0F));
		body.addOrReplaceChild("swayB1", CubeListBuilder.create().texOffs(88, 92).addBox(-3F, 0F, -1F, 6F, 16F, 2F), PartPose.offsetAndRotation(-5.6F, 3.2F, 4.8F, 0F, 0F, 0F));
		body.addOrReplaceChild("swayC1", CubeListBuilder.create().texOffs(104, 92).addBox(-3F, 0F, -1F, 6F, 16F, 2F), PartPose.offsetAndRotation(5.6F, 3.2F, 4.8F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(140, 66).addBox(-4F, 2F, -2F, 8F, 18F, 4F).texOffs(168, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(184, 0).addBox(-2F, 2F, -4F, 4F, 18F, 8F), PartPose.offsetAndRotation(-4.4F, -20F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(76, 66).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(208, 0).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(224, 0).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(0, 126).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(164, 66).addBox(-4F, 2F, -2F, 8F, 18F, 4F).texOffs(0, 66).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(16, 66).addBox(-2F, 2F, -4F, 4F, 18F, 8F), PartPose.offsetAndRotation(4.4F, -20F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(96, 66).addBox(-3F, 1F, -2F, 6F, 20F, 4F).texOffs(40, 66).addBox(-2F, 0F, -2F, 4F, 22F, 4F).texOffs(56, 66).addBox(-2F, 1F, -3F, 4F, 20F, 6F).texOffs(44, 126).addBox(-5F, 18F, -9F, 10F, 4F, 12F), PartPose.offsetAndRotation(0F, 22F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
