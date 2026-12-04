// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class ZephyrosModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "swayC1"},
			{"body", "head", "swayC1", "swayC2"},
			{"body", "head", "swayC1", "swayC2", "swayC3"},
			{"body", "head", "swayC1", "swayC2", "swayC3", "swayC4"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public ZephyrosModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(196, 116).addBox(-12F, -4F, -10F, 24F, 8F, 20F).texOffs(0, 0).addBox(-4F, -12F, -10F, 8F, 24F, 20F).texOffs(56, 0).addBox(-4F, -4F, -18F, 8F, 8F, 36F).texOffs(144, 0).addBox(-8F, -8F, -14F, 16F, 16F, 28F).texOffs(276, 174).addBox(-10F, 5F, -13F, 20F, 6F, 10F).texOffs(168, 174).addBox(-7F, 2F, -13F, 14F, 12F, 10F).texOffs(216, 174).addBox(-7F, 5F, -16F, 14F, 6F, 16F).texOffs(0, 198).addBox(-8F, -10F, -20F, 16F, 12F, 2F).texOffs(500, 212).addBox(-2F, -6F, -21F, 4F, 4F, 2F).texOffs(420, 116).addBox(-10F, -14F, -8F, 20F, 2F, 24F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(336, 174).addBox(-8F, -10F, -10F, 16F, 8F, 8F).texOffs(416, 148).addBox(-4F, -14F, -10F, 8F, 16F, 8F).texOffs(448, 148).addBox(-4F, -10F, -14F, 8F, 8F, 16F).texOffs(0, 174).addBox(-6F, -12F, -12F, 12F, 12F, 12F).texOffs(436, 198).addBox(-3F, -4F, -22F, 6F, 4F, 8F).texOffs(36, 198).addBox(-2F, -5F, -22F, 4F, 6F, 8F).texOffs(60, 198).addBox(-2F, -4F, -23F, 4F, 4F, 10F).texOffs(104, 212).addBox(-2F, -1F, -24F, 4F, 6F, 2F).texOffs(48, 212).addBox(-6F, -16F, -10F, 12F, 2F, 8F).texOffs(0, 224).addBox(-2F, -19F, -11F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, -8F, -18F, 0F, 0F, 0F));
		PartDefinition swayC1 = head.addOrReplaceChild("swayC1", CubeListBuilder.create().texOffs(88, 198).addBox(-2F, -4F, 0F, 4F, 8F, 6F), PartPose.offsetAndRotation(0F, -12F, 4F, 0.5236F, 0F, 0F));
		PartDefinition swayC2 = swayC1.addOrReplaceChild("swayC2", CubeListBuilder.create().texOffs(464, 198).addBox(-2F, -3F, 0F, 4F, 6F, 6F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		PartDefinition swayC3 = swayC2.addOrReplaceChild("swayC3", CubeListBuilder.create().texOffs(484, 198).addBox(-1F, -3F, 0F, 2F, 6F, 6F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		swayC3.addOrReplaceChild("swayC4", CubeListBuilder.create().texOffs(88, 212).addBox(-1F, -2F, 0F, 2F, 4F, 6F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(116, 212).addBox(-44F, -2F, -2F, 44F, 4F, 4F).texOffs(76, 44).addBox(-44F, 0F, 2F, 12F, 2F, 34F).texOffs(0, 148).addBox(-33F, 0F, 2F, 12F, 2F, 24F).texOffs(72, 148).addBox(-22F, 0F, 2F, 12F, 2F, 24F).texOffs(168, 44).addBox(-11F, 0F, 2F, 12F, 2F, 34F), PartPose.offsetAndRotation(-12F, -10F, -4F, 0F, 0F, -0.1745F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(212, 212).addBox(-44F, -2F, -2F, 44F, 4F, 4F).texOffs(232, 0).addBox(-21.68F, 0F, 2F, 2F, 2F, 40F).texOffs(400, 0).addBox(-26.96F, 0F, 2F, 2F, 2F, 36F).texOffs(444, 44).addBox(-32.24F, 0F, 2F, 2F, 2F, 32F).texOffs(76, 116).addBox(-37.52F, 0F, 2F, 2F, 2F, 28F).texOffs(0, 82).addBox(-44F, 0.6F, 2F, 8F, 2F, 32F).texOffs(144, 148).addBox(-35.2F, 0.6F, 2F, 8F, 2F, 24F).texOffs(372, 82).addBox(-26.4F, 0.6F, 2F, 8F, 2F, 30F).texOffs(48, 174).addBox(-17.6F, 0.6F, 2F, 8F, 2F, 22F).texOffs(284, 116).addBox(-8.8F, 0.6F, 2F, 8F, 2F, 26F).texOffs(80, 82).addBox(-44F, 1F, 4F, 4F, 2F, 32F), PartPose.offsetAndRotation(-44F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(308, 212).addBox(0F, -2F, -2F, 44F, 4F, 4F).texOffs(260, 44).addBox(0F, 0F, 2F, 12F, 2F, 34F).texOffs(208, 148).addBox(11F, 0F, 2F, 12F, 2F, 24F).texOffs(280, 148).addBox(22F, 0F, 2F, 12F, 2F, 24F).texOffs(352, 44).addBox(33F, 0F, 2F, 12F, 2F, 34F), PartPose.offsetAndRotation(12F, -10F, -4F, 0F, 0F, 0.1745F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(404, 212).addBox(0F, -2F, -2F, 44F, 4F, 4F).texOffs(316, 0).addBox(19.68F, 0F, 2F, 2F, 2F, 40F).texOffs(0, 44).addBox(24.96F, 0F, 2F, 2F, 2F, 36F).texOffs(152, 82).addBox(30.24F, 0F, 2F, 2F, 2F, 32F).texOffs(136, 116).addBox(35.52F, 0F, 2F, 2F, 2F, 28F).texOffs(220, 82).addBox(0F, 0.6F, 2F, 8F, 2F, 32F).texOffs(352, 148).addBox(8.8F, 0.6F, 2F, 8F, 2F, 24F).texOffs(0, 116).addBox(17.6F, 0.6F, 2F, 8F, 2F, 30F).texOffs(108, 174).addBox(26.4F, 0.6F, 2F, 8F, 2F, 22F).texOffs(352, 116).addBox(35.2F, 0.6F, 2F, 8F, 2F, 26F).texOffs(300, 82).addBox(40F, 1F, 4F, 4F, 2F, 32F), PartPose.offsetAndRotation(44F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(108, 198).addBox(-10F, -1F, 0F, 20F, 2F, 12F).texOffs(172, 198).addBox(-4F, -1F, 0F, 8F, 2F, 12F), PartPose.offsetAndRotation(0F, 0F, 18F, 0F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(212, 198).addBox(-12F, -1F, 0F, 24F, 2F, 12F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(284, 198).addBox(-14F, -1F, 0F, 28F, 2F, 12F), PartPose.offsetAndRotation(0F, 0F, 12F, 0F, 0F, 0F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 212).addBox(-4F, 2F, -2F, 8F, 8F, 4F).texOffs(384, 174).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(400, 174).addBox(-2F, 2F, -4F, 4F, 8F, 8F), PartPose.offsetAndRotation(-6F, 0F, 4F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(424, 174).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(364, 198).addBox(-4F, 8F, -8F, 8F, 4F, 10F).texOffs(12, 224).addBox(-4F, 10F, -11F, 2F, 2F, 4F).texOffs(24, 224).addBox(-1F, 10F, -11F, 2F, 2F, 4F).texOffs(36, 224).addBox(2F, 10F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(24, 212).addBox(-4F, 2F, -2F, 8F, 8F, 4F).texOffs(440, 174).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(456, 174).addBox(-2F, 2F, -4F, 4F, 8F, 8F), PartPose.offsetAndRotation(6F, 0F, 4F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(480, 174).addBox(-2F, 0F, -2F, 4F, 12F, 4F).texOffs(400, 198).addBox(-4F, 8F, -8F, 8F, 4F, 10F).texOffs(48, 224).addBox(-4F, 10F, -11F, 2F, 2F, 4F).texOffs(60, 224).addBox(-1F, 10F, -11F, 2F, 2F, 4F).texOffs(72, 224).addBox(2F, 10F, -11F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
