// 자동 생성 파일 (tools/bossgen/chronos.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class GearDroneModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "spin_big"},
			{"body", "swayL1"},
			{"body", "claw1"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"}
	};

	public GearDroneModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 60).addBox(-7F, -3F, -3F, 14F, 6F, 6F).texOffs(124, 26).addBox(-5F, -5F, -3F, 10F, 10F, 6F).texOffs(156, 26).addBox(-5F, -3F, -5F, 10F, 6F, 10F).texOffs(196, 26).addBox(-5F, -5F, -3F, 10F, 10F, 6F).texOffs(80, 0).addBox(-3F, -7F, -3F, 6F, 14F, 6F).texOffs(104, 0).addBox(-3F, -5F, -5F, 6F, 10F, 10F).texOffs(0, 44).addBox(-5F, -3F, -5F, 10F, 6F, 10F).texOffs(136, 0).addBox(-3F, -5F, -5F, 6F, 10F, 10F).texOffs(168, 0).addBox(-3F, -3F, -7F, 6F, 6F, 14F).texOffs(40, 60).addBox(-5F, -5F, -8.6F, 10F, 10F, 2F).texOffs(80, 60).addBox(-4F, -4F, -10.2F, 8F, 8F, 2F).texOffs(100, 60).addBox(-3F, -10.8F, -3F, 6F, 4F, 6F).texOffs(24, 72).addBox(-1F, -15.8F, -1F, 2F, 6F, 2F).texOffs(32, 72).addBox(-2F, -18.4F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("spin_big", CubeListBuilder.create().texOffs(0, 26).addBox(-12F, -8F, -1F, 24F, 16F, 2F).texOffs(0, 0).addBox(-8F, -12F, -1F, 16F, 24F, 2F).texOffs(36, 0).addBox(-10F, -10F, -1F, 20F, 20F, 2F).texOffs(20, 82).addBox(-2F, -2F, -2.2F, 4F, 4F, 2F).texOffs(32, 82).addBox(12F, -2F, -1F, 4F, 4F, 2F).texOffs(44, 82).addBox(10.1244F, 5F, -1F, 4F, 4F, 2F).texOffs(56, 82).addBox(5F, 10.1244F, -1F, 4F, 4F, 2F).texOffs(68, 82).addBox(-2F, 12F, -1F, 4F, 4F, 2F).texOffs(80, 82).addBox(-9F, 10.1244F, -1F, 4F, 4F, 2F).texOffs(92, 82).addBox(-14.1244F, 5F, -1F, 4F, 4F, 2F).texOffs(104, 82).addBox(-16F, -2F, -1F, 4F, 4F, 2F).texOffs(116, 82).addBox(-14.1244F, -9F, -1F, 4F, 4F, 2F).texOffs(128, 82).addBox(-9F, -14.1244F, -1F, 4F, 4F, 2F).texOffs(140, 82).addBox(-2F, -16F, -1F, 4F, 4F, 2F).texOffs(152, 82).addBox(5F, -14.1244F, -1F, 4F, 4F, 2F).texOffs(164, 82).addBox(10.1244F, -9F, -1F, 4F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, 2.4F, 0F, 0F, 0F));
		body.addOrReplaceChild("swayL1", CubeListBuilder.create().texOffs(64, 60).addBox(-1F, -0.2F, -1F, 2F, 10F, 2F).texOffs(176, 82).addBox(-1F, 9F, -3.2F, 2F, 2F, 4F), PartPose.offsetAndRotation(-4.8F, 8F, 0F, 0F, 0F, 0.3351F));
		body.addOrReplaceChild("claw1", CubeListBuilder.create().texOffs(72, 60).addBox(-1F, -0.2F, -1F, 2F, 10F, 2F).texOffs(188, 82).addBox(-1F, 9F, -3.2F, 2F, 2F, 4F), PartPose.offsetAndRotation(4.8F, 8F, 0F, 0F, 0F, -0.3351F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(48, 72).addBox(-14F, -2F, -2F, 14F, 4F, 4F).texOffs(40, 44).addBox(-14F, 0F, 2F, 4F, 2F, 12F).texOffs(124, 60).addBox(-10.5F, 0F, 2F, 4F, 2F, 8F).texOffs(148, 60).addBox(-7F, 0F, 2F, 4F, 2F, 8F).texOffs(72, 44).addBox(-3.5F, 0F, 2F, 4F, 2F, 12F), PartPose.offsetAndRotation(-8F, -6F, 4F, 0F, 0.1745F, -0.2618F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(84, 72).addBox(-14F, -2F, -2F, 14F, 4F, 4F).texOffs(52, 26).addBox(-8.7F, 0F, 2F, 2F, 2F, 16F).texOffs(104, 44).addBox(-11.5F, 0F, 2F, 2F, 2F, 12F).texOffs(172, 60).addBox(-14F, 0.6F, 2F, 4F, 2F, 8F).texOffs(120, 72).addBox(-9.3333F, 0.6F, 2F, 4F, 2F, 6F).texOffs(140, 72).addBox(-4.6667F, 0.6F, 2F, 4F, 2F, 6F), PartPose.offsetAndRotation(-14F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(160, 72).addBox(0F, -2F, -2F, 14F, 4F, 4F).texOffs(132, 44).addBox(0F, 0F, 2F, 4F, 2F, 12F).texOffs(196, 60).addBox(3.5F, 0F, 2F, 4F, 2F, 8F).texOffs(220, 60).addBox(7F, 0F, 2F, 4F, 2F, 8F).texOffs(164, 44).addBox(10.5F, 0F, 2F, 4F, 2F, 12F), PartPose.offsetAndRotation(8F, -6F, 4F, 0F, -0.1745F, 0.2618F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(196, 72).addBox(0F, -2F, -2F, 14F, 4F, 4F).texOffs(88, 26).addBox(6.7F, 0F, 2F, 2F, 2F, 16F).texOffs(196, 44).addBox(9.5F, 0F, 2F, 2F, 2F, 12F).texOffs(0, 72).addBox(0F, 0.6F, 2F, 4F, 2F, 8F).texOffs(232, 72).addBox(4.6667F, 0.6F, 2F, 4F, 2F, 6F).texOffs(0, 82).addBox(9.3333F, 0.6F, 2F, 4F, 2F, 6F), PartPose.offsetAndRotation(14F, 0F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
