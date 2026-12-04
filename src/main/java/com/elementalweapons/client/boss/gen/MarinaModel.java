// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class MarinaModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "swayH1"},
			{"body", "head", "swayH1", "swayH2"},
			{"body", "head", "swayH1", "swayH2", "swayH3"},
			{"body", "head", "swayH1", "swayH2", "swayH3", "swayH4"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5"},
			{"body", "tail1", "tail2", "tail3", "tail4", "tail5", "tail6"},
			{"body", "ring"},
			{"body", "ring", "orb0"},
			{"body", "ring", "orb1"},
			{"body", "ring", "orb2"},
			{"body", "ring", "orb3"},
			{"body", "ring", "orb4"},
			{"body", "ring", "orb5"},
			{"body", "ring", "orb6"},
			{"body", "ring", "orb7"},
			{"body", "ring", "orb8"},
			{"body", "ring", "orb9"},
			{"body", "ring", "pearlo0"},
			{"body", "ring", "pearlo1"},
			{"body", "ring", "pearlo2"},
			{"body", "ring", "pearlo3"},
			{"body", "ring", "pearlo4"}
	};

	public MarinaModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(100, 0).addBox(-10F, -21F, -3F, 20F, 18F, 6F).texOffs(8, 0).addBox(-7F, -24F, -3F, 14F, 24F, 6F).texOffs(48, 0).addBox(-7F, -21F, -6F, 14F, 18F, 12F).texOffs(132, 100).addBox(-11F, -21F, -5F, 22F, 4F, 10F).texOffs(112, 62).addBox(-9F, -23F, -5F, 18F, 8F, 10F).texOffs(168, 62).addBox(-9F, -21F, -7F, 18F, 4F, 14F).texOffs(168, 128).addBox(-3F, -23F, -8F, 6F, 6F, 2F).texOffs(96, 82).addBox(-11F, 0F, -6F, 22F, 4F, 12F).texOffs(232, 62).addBox(-10F, -1F, -6F, 20F, 6F, 12F).texOffs(296, 62).addBox(-10F, 0F, -7F, 20F, 4F, 14F).texOffs(392, 128).addBox(-2F, 0F, -8.6F, 4F, 4F, 2F).texOffs(280, 0).addBox(-12F, -12F, -5F, 2F, 12F, 10F).texOffs(304, 0).addBox(10F, -12F, -5F, 2F, 12F, 10F), PartPose.offsetAndRotation(0F, -28F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(164, 82).addBox(-8F, -12F, -4F, 16F, 8F, 8F).texOffs(152, 0).addBox(-4F, -16F, -4F, 8F, 16F, 8F).texOffs(184, 0).addBox(-4F, -12F, -8F, 8F, 8F, 16F).texOffs(232, 0).addBox(-6F, -14F, -6F, 12F, 12F, 12F).texOffs(212, 82).addBox(-9F, -15F, -4F, 18F, 4F, 12F).texOffs(328, 0).addBox(-7F, -17F, -4F, 14F, 8F, 12F).texOffs(380, 0).addBox(-7F, -15F, -6F, 14F, 4F, 16F).texOffs(196, 100).addBox(-10F, -10F, -3F, 2F, 8F, 6F).texOffs(212, 100).addBox(8F, -10F, -3F, 2F, 8F, 6F).texOffs(440, 0).addBox(-9F, -20F, -9F, 18F, 2F, 18F).texOffs(184, 128).addBox(-7F, -26F, -9F, 2F, 6F, 2F).texOffs(192, 128).addBox(-1F, -26F, -9F, 2F, 6F, 2F).texOffs(200, 128).addBox(5F, -26F, -9F, 2F, 6F, 2F).texOffs(404, 128).addBox(-1F, -28F, -9F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -28F, 0F, 0F, 0F, 0F));
		PartDefinition swayH1 = head.addOrReplaceChild("swayH1", CubeListBuilder.create().texOffs(0, 116).addBox(-8F, 0F, -2F, 16F, 8F, 4F), PartPose.offsetAndRotation(0F, -12F, 8F, 0F, 0F, 0F));
		PartDefinition swayH2 = swayH1.addOrReplaceChild("swayH2", CubeListBuilder.create().texOffs(40, 116).addBox(-7F, 0F, -2F, 14F, 8F, 4F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition swayH3 = swayH2.addOrReplaceChild("swayH3", CubeListBuilder.create().texOffs(12, 128).addBox(-6F, 0F, -1F, 12F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		swayH3.addOrReplaceChild("swayH4", CubeListBuilder.create().texOffs(40, 128).addBox(-5F, 0F, -1F, 10F, 8F, 2F), PartPose.offsetAndRotation(0F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(272, 82).addBox(-4F, 1F, -2F, 6F, 12F, 4F).texOffs(364, 62).addBox(-3F, 0F, -2F, 4F, 14F, 4F).texOffs(380, 62).addBox(-3F, 1F, -3F, 4F, 12F, 6F).texOffs(76, 116).addBox(-7F, -2F, -4F, 12F, 4F, 8F).texOffs(292, 82).addBox(-5F, -4F, -4F, 8F, 8F, 8F).texOffs(324, 82).addBox(-5F, -2F, -6F, 8F, 4F, 12F).texOffs(116, 116).addBox(-7F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(-12F, -24F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(364, 82).addBox(-3F, 1F, -2F, 6F, 12F, 4F).texOffs(400, 62).addBox(-2F, 0F, -2F, 4F, 14F, 4F).texOffs(416, 62).addBox(-2F, 1F, -3F, 4F, 12F, 6F).texOffs(0, 0).addBox(-1F, -38F, -9F, 2F, 60F, 2F).texOffs(412, 128).addBox(-7F, -39F, -9F, 14F, 2F, 2F).texOffs(64, 128).addBox(-7F, -46F, -9F, 2F, 8F, 2F).texOffs(228, 100).addBox(-1F, -52F, -9F, 2F, 12F, 2F).texOffs(72, 128).addBox(5F, -46F, -9F, 2F, 8F, 2F).texOffs(148, 116).addBox(-3F, -39F, -11F, 6F, 6F, 6F).texOffs(80, 128).addBox(-4F, 15F, -3F, 8F, 4F, 6F).texOffs(172, 116).addBox(-3F, 14F, -3F, 6F, 6F, 6F).texOffs(196, 116).addBox(-3F, 15F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(-1F, 14F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(384, 82).addBox(-2F, 1F, -2F, 6F, 12F, 4F).texOffs(436, 62).addBox(-1F, 0F, -2F, 4F, 14F, 4F).texOffs(452, 62).addBox(-1F, 1F, -3F, 4F, 12F, 6F).texOffs(224, 116).addBox(-5F, -2F, -4F, 12F, 4F, 8F).texOffs(404, 82).addBox(-3F, -4F, -4F, 8F, 8F, 8F).texOffs(436, 82).addBox(-3F, -2F, -6F, 8F, 4F, 12F).texOffs(264, 116).addBox(-1F, -7F, -4F, 8F, 4F, 8F), PartPose.offsetAndRotation(12F, -24F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(476, 82).addBox(-3F, 1F, -2F, 6F, 12F, 4F).texOffs(472, 62).addBox(-2F, 0F, -2F, 4F, 14F, 4F).texOffs(488, 62).addBox(-2F, 1F, -3F, 4F, 12F, 6F).texOffs(208, 128).addBox(-4F, 16F, -6F, 8F, 4F, 4F).texOffs(296, 116).addBox(-2F, 14F, -6F, 4F, 8F, 4F).texOffs(312, 116).addBox(-2F, 16F, -8F, 4F, 4F, 8F).texOffs(108, 128).addBox(-4F, 15F, -3F, 8F, 4F, 6F).texOffs(336, 116).addBox(-3F, 14F, -3F, 6F, 6F, 6F).texOffs(360, 116).addBox(-3F, 15F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(1F, 14F, 0F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 100).addBox(-10F, 2F, -5F, 20F, 6F, 10F).texOffs(0, 62).addBox(-8F, 0F, -5F, 16F, 10F, 10F).texOffs(52, 62).addBox(-8F, 2F, -7F, 16F, 6F, 14F).texOffs(388, 116).addBox(-1F, 1F, 6F, 2F, 8F, 4F), PartPose.offsetAndRotation(0F, 4F, 0F, 0.1745F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(236, 100).addBox(-9F, 2F, -4F, 18F, 6F, 8F).texOffs(0, 82).addBox(-7F, 0F, -4F, 14F, 10F, 8F).texOffs(44, 82).addBox(-7F, 2F, -6F, 14F, 6F, 12F).texOffs(400, 116).addBox(-1F, 1F, 5F, 2F, 8F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(412, 116).addBox(-7F, 2F, -3F, 14F, 6F, 6F).texOffs(60, 100).addBox(-5F, 0F, -3F, 10F, 10F, 6F).texOffs(92, 100).addBox(-5F, 2F, -5F, 10F, 6F, 10F).texOffs(452, 116).addBox(-1F, 1F, 4F, 2F, 8F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(136, 128).addBox(-6F, 2F, -2F, 12F, 6F, 4F).texOffs(288, 100).addBox(-4F, 0F, -2F, 8F, 10F, 4F).texOffs(312, 100).addBox(-4F, 2F, -4F, 8F, 6F, 8F).texOffs(464, 116).addBox(-1F, 1F, 3F, 2F, 8F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition tail5 = tail4.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(476, 116).addBox(-4F, 1F, -2F, 8F, 8F, 4F).texOffs(344, 100).addBox(-3F, 0F, -2F, 6F, 10F, 4F).texOffs(364, 100).addBox(-3F, 1F, -3F, 6F, 8F, 6F).texOffs(500, 116).addBox(-1F, 1F, 2F, 2F, 8F, 4F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		tail5.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(388, 100).addBox(-3F, 0F, -2F, 6F, 10F, 4F).texOffs(0, 128).addBox(-1F, 1F, 1F, 2F, 8F, 4F).texOffs(408, 100).addBox(-16F, 4F, -1F, 16F, 12F, 2F).texOffs(444, 100).addBox(0F, 4F, -1F, 16F, 12F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition ring = body.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("orb0", CubeListBuilder.create().texOffs(232, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(26F, 0F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("orb1", CubeListBuilder.create().texOffs(248, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(21.0344F, 0F, 15.2824F, 0F, 0.6283F, 0F));
		ring.addOrReplaceChild("orb2", CubeListBuilder.create().texOffs(264, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(8.0344F, 0F, 24.7275F, 0F, 1.2566F, 0F));
		ring.addOrReplaceChild("orb3", CubeListBuilder.create().texOffs(280, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-8.0344F, 0F, 24.7275F, 0F, 1.885F, 0F));
		ring.addOrReplaceChild("orb4", CubeListBuilder.create().texOffs(296, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-21.0344F, 0F, 15.2824F, 0F, 2.5133F, 0F));
		ring.addOrReplaceChild("orb5", CubeListBuilder.create().texOffs(312, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-26F, 0F, 0F, 0F, 3.1416F, 0F));
		ring.addOrReplaceChild("orb6", CubeListBuilder.create().texOffs(328, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-21.0344F, 0F, -15.2824F, 0F, 3.7699F, 0F));
		ring.addOrReplaceChild("orb7", CubeListBuilder.create().texOffs(344, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-8.0344F, 0F, -24.7275F, 0F, 4.3982F, 0F));
		ring.addOrReplaceChild("orb8", CubeListBuilder.create().texOffs(360, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(8.0344F, 0F, -24.7275F, 0F, 5.0265F, 0F));
		ring.addOrReplaceChild("orb9", CubeListBuilder.create().texOffs(376, 128).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(21.0344F, 0F, -15.2824F, 0F, 5.6549F, 0F));
		ring.addOrReplaceChild("pearlo0", CubeListBuilder.create().texOffs(444, 128).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(18F, -6F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("pearlo1", CubeListBuilder.create().texOffs(452, 128).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(5.5623F, -6F, 17.119F, 0F, 1.2566F, 0F));
		ring.addOrReplaceChild("pearlo2", CubeListBuilder.create().texOffs(460, 128).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-14.5623F, -6F, 10.5801F, 0F, 2.5133F, 0F));
		ring.addOrReplaceChild("pearlo3", CubeListBuilder.create().texOffs(468, 128).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-14.5623F, -6F, -10.5801F, 0F, 3.7699F, 0F));
		ring.addOrReplaceChild("pearlo4", CubeListBuilder.create().texOffs(476, 128).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(5.5623F, -6F, -17.119F, 0F, 5.0265F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
