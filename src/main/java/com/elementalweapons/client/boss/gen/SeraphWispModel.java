// 자동 생성 파일 (tools/bossgen/mobs3.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class SeraphWispModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "head", "halo"},
			{"body", "head", "halo", "sh0"},
			{"body", "head", "halo", "sh1"},
			{"body", "head", "halo", "sh2"},
			{"body", "head", "halo", "sh3"},
			{"body", "head", "halo", "sh4"},
			{"body", "head", "halo", "sh5"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "tail1"},
			{"body", "tail1", "tail2"},
			{"body", "tail1", "tail2", "tail3"},
			{"body", "tail1", "tail2", "tail3", "tail4"},
			{"body", "ring"},
			{"body", "ring", "sr0"},
			{"body", "ring", "sr1"},
			{"body", "ring", "sr2"},
			{"body", "ring", "sr3"},
			{"body", "ring", "sr4"},
			{"body", "ring", "sr5"},
			{"body", "ring", "sr6"},
			{"body", "ring", "sr7"},
			{"body", "right_wing"},
			{"body", "right_wing", "right_wing2"},
			{"body", "left_wing"},
			{"body", "left_wing", "left_wing2"},
			{"body", "right2_wing"},
			{"body", "right2_wing", "right2_wing2"},
			{"body", "left2_wing"},
			{"body", "left2_wing", "left2_wing2"}
	};

	public SeraphWispModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 48).addBox(-7F, -10F, -3F, 14F, 12F, 6F).texOffs(104, 0).addBox(-5F, -12F, -3F, 10F, 16F, 6F).texOffs(136, 0).addBox(-5F, -10F, -5F, 10F, 12F, 10F).texOffs(172, 126).addBox(-3F, -7F, -6.4F, 6F, 6F, 2F).texOffs(72, 66).addBox(-8F, -13F, -6F, 16F, 4F, 12F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(200, 100).addBox(-6F, -9F, -3F, 12F, 6F, 6F).texOffs(40, 48).addBox(-3F, -12F, -3F, 6F, 12F, 6F).texOffs(64, 48).addBox(-3F, -9F, -6F, 6F, 6F, 12F).texOffs(108, 84).addBox(-6F, -13.8F, -6F, 12F, 2F, 12F), PartPose.offsetAndRotation(0F, -14F, 0F, 0F, 0F, 0F));
		PartDefinition halo = head.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -16F, 2F, 0F, 0F, 0F));
		halo.addOrReplaceChild("sh0", CubeListBuilder.create().texOffs(68, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 0F));
		halo.addOrReplaceChild("sh1", CubeListBuilder.create().texOffs(76, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(4F, 0F, 6.9282F, 0F, 1.0472F, 0F));
		halo.addOrReplaceChild("sh2", CubeListBuilder.create().texOffs(84, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-4F, 0F, 6.9282F, 0F, 2.0944F, 0F));
		halo.addOrReplaceChild("sh3", CubeListBuilder.create().texOffs(92, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 3.1416F, 0F));
		halo.addOrReplaceChild("sh4", CubeListBuilder.create().texOffs(100, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-4F, 0F, -6.9282F, 0F, 4.1888F, 0F));
		halo.addOrReplaceChild("sh5", CubeListBuilder.create().texOffs(108, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(4F, 0F, -6.9282F, 0F, 5.236F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(236, 100).addBox(-3F, 0F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(-8F, -10F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(0, 114).addBox(-2F, 0F, -2F, 4F, 8F, 4F).texOffs(16, 114).addBox(-3F, 8F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-1F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 114).addBox(-1F, 0F, -2F, 4F, 8F, 4F), PartPose.offsetAndRotation(8F, -10F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(56, 114).addBox(-2F, 0F, -2F, 4F, 8F, 4F).texOffs(72, 114).addBox(-3F, 8F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(1F, 8F, 0F, 0F, 0F, 0F));
		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(96, 114).addBox(-5F, 1F, -4F, 10F, 4F, 8F).texOffs(156, 84).addBox(-4F, 0F, -4F, 8F, 6F, 8F).texOffs(188, 84).addBox(-4F, 1F, -5F, 8F, 4F, 10F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 126).addBox(-4F, 1F, -3F, 8F, 4F, 6F).texOffs(132, 114).addBox(-3F, 0F, -3F, 6F, 6F, 6F).texOffs(156, 114).addBox(-3F, 1F, -4F, 6F, 4F, 8F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(28, 126).addBox(-2F, 0F, -2F, 4F, 6F, 4F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(188, 126).addBox(-1F, 0F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, 6F, 0F, 0F, 0F, 0F));
		PartDefinition ring = body.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("sr0", CubeListBuilder.create().texOffs(116, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(14F, 0F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("sr1", CubeListBuilder.create().texOffs(124, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(9.8995F, 1.9799F, 9.8995F, 0F, 0.7854F, 0F));
		ring.addOrReplaceChild("sr2", CubeListBuilder.create().texOffs(132, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 2.8F, 14F, 0F, 1.5708F, 0F));
		ring.addOrReplaceChild("sr3", CubeListBuilder.create().texOffs(140, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-9.8995F, 1.9799F, 9.8995F, 0F, 2.3562F, 0F));
		ring.addOrReplaceChild("sr4", CubeListBuilder.create().texOffs(148, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-14F, 0F, 0F, 0F, 3.1416F, 0F));
		ring.addOrReplaceChild("sr5", CubeListBuilder.create().texOffs(156, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(-9.8995F, -1.9799F, -9.8995F, 0F, 3.927F, 0F));
		ring.addOrReplaceChild("sr6", CubeListBuilder.create().texOffs(164, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -2.8F, -14F, 0F, 4.7124F, 0F));
		ring.addOrReplaceChild("sr7", CubeListBuilder.create().texOffs(172, 144).addBox(-1F, -1F, -1F, 2F, 2F, 2F), PartPose.offsetAndRotation(9.8995F, -1.9799F, -9.8995F, 0F, 5.4978F, 0F));
		PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(196, 126).addBox(-16F, -2F, -2F, 16F, 4F, 4F).texOffs(44, 26).addBox(-16F, 0F, 2F, 4F, 2F, 18F).texOffs(128, 66).addBox(-12F, 0F, 2F, 4F, 2F, 14F).texOffs(164, 66).addBox(-8F, 0F, 2F, 4F, 2F, 14F).texOffs(88, 26).addBox(-4F, 0F, 2F, 4F, 2F, 18F), PartPose.offsetAndRotation(-6F, -10F, 4F, 0F, 0.3491F, -0.4363F));
		right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(0, 136).addBox(-16F, -2F, -2F, 16F, 4F, 4F).texOffs(0, 0).addBox(-9F, 0F, 2F, 2F, 2F, 24F).texOffs(176, 0).addBox(-11.4F, 0F, 2F, 2F, 2F, 20F).texOffs(100, 48).addBox(-13.8F, 0F, 2F, 2F, 2F, 16F).texOffs(136, 48).addBox(-16F, 0.6F, 2F, 4F, 2F, 16F).texOffs(224, 84).addBox(-12F, 0.6F, 2F, 4F, 2F, 12F).texOffs(200, 66).addBox(-8F, 0.6F, 2F, 4F, 2F, 14F).texOffs(184, 114).addBox(-4F, 0.6F, 2F, 4F, 2F, 10F), PartPose.offsetAndRotation(-16F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(40, 136).addBox(0F, -2F, -2F, 16F, 4F, 4F).texOffs(132, 26).addBox(0F, 0F, 2F, 4F, 2F, 18F).texOffs(0, 84).addBox(4F, 0F, 2F, 4F, 2F, 14F).texOffs(36, 84).addBox(8F, 0F, 2F, 4F, 2F, 14F).texOffs(176, 26).addBox(12F, 0F, 2F, 4F, 2F, 18F), PartPose.offsetAndRotation(6F, -10F, 4F, 0F, -0.3491F, 0.4363F));
		left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(80, 136).addBox(0F, -2F, -2F, 16F, 4F, 4F).texOffs(52, 0).addBox(7F, 0F, 2F, 2F, 2F, 24F).texOffs(0, 26).addBox(9.4F, 0F, 2F, 2F, 2F, 20F).texOffs(176, 48).addBox(11.8F, 0F, 2F, 2F, 2F, 16F).texOffs(212, 48).addBox(0F, 0.6F, 2F, 4F, 2F, 16F).texOffs(0, 100).addBox(4F, 0.6F, 2F, 4F, 2F, 12F).texOffs(72, 84).addBox(8F, 0.6F, 2F, 4F, 2F, 14F).texOffs(212, 114).addBox(12F, 0.6F, 2F, 4F, 2F, 10F), PartPose.offsetAndRotation(16F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition right2_wing = body.addOrReplaceChild("right2_wing", CubeListBuilder.create().texOffs(120, 136).addBox(0F, -2F, -2F, 10F, 4F, 4F).texOffs(32, 100).addBox(0F, 0F, 2F, 2F, 2F, 12F).texOffs(44, 126).addBox(2.5F, 0F, 2F, 2F, 2F, 8F).texOffs(64, 126).addBox(5F, 0F, 2F, 2F, 2F, 8F).texOffs(60, 100).addBox(7.5F, 0F, 2F, 2F, 2F, 12F), PartPose.offsetAndRotation(-5F, 0F, 4F, 0F, 0.3491F, 0.2618F));
		right2_wing.addOrReplaceChild("right2_wing2", CubeListBuilder.create().texOffs(148, 136).addBox(0F, -2F, -2F, 10F, 4F, 4F).texOffs(0, 66).addBox(4.5F, 0F, 2F, 2F, 2F, 16F).texOffs(88, 100).addBox(6.5F, 0F, 2F, 2F, 2F, 12F).texOffs(84, 126).addBox(0F, 0.6F, 2F, 4F, 2F, 8F).texOffs(176, 136).addBox(3.3333F, 0.6F, 2F, 4F, 2F, 6F).texOffs(196, 136).addBox(6.6667F, 0.6F, 2F, 4F, 2F, 6F), PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition left2_wing = body.addOrReplaceChild("left2_wing", CubeListBuilder.create().texOffs(216, 136).addBox(0F, -2F, -2F, 10F, 4F, 4F).texOffs(116, 100).addBox(0F, 0F, 2F, 2F, 2F, 12F).texOffs(108, 126).addBox(2.5F, 0F, 2F, 2F, 2F, 8F).texOffs(128, 126).addBox(5F, 0F, 2F, 2F, 2F, 8F).texOffs(144, 100).addBox(7.5F, 0F, 2F, 2F, 2F, 12F), PartPose.offsetAndRotation(5F, 0F, 4F, 0F, -0.3491F, -0.2618F));
		left2_wing.addOrReplaceChild("left2_wing2", CubeListBuilder.create().texOffs(0, 144).addBox(0F, -2F, -2F, 10F, 4F, 4F).texOffs(36, 66).addBox(4.5F, 0F, 2F, 2F, 2F, 16F).texOffs(172, 100).addBox(6.5F, 0F, 2F, 2F, 2F, 12F).texOffs(148, 126).addBox(0F, 0.6F, 2F, 4F, 2F, 8F).texOffs(28, 144).addBox(3.3333F, 0.6F, 2F, 4F, 2F, 6F).texOffs(48, 144).addBox(6.6667F, 0.6F, 2F, 4F, 2F, 6F), PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
