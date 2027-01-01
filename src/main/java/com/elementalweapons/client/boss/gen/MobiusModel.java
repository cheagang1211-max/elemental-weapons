// 자동 생성 파일 (tools/bossgen/legends.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class MobiusModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "spin_crown"},
			{"body", "right_arm"},
			{"body", "right_arm", "right_arm2"},
			{"body", "left_arm"},
			{"body", "left_arm", "left_arm2"},
			{"body", "bob_h1"},
			{"body", "bob_h2"},
			{"body", "halo"},
			{"body", "halo", "halos0"},
			{"body", "halo", "halos0", "halot0"},
			{"body", "halo", "halos1"},
			{"body", "halo", "halos1", "halot1"},
			{"body", "halo", "halos2"},
			{"body", "halo", "halos2", "halot2"},
			{"body", "halo", "halos3"},
			{"body", "halo", "halos3", "halot3"},
			{"body", "halo", "halos4"},
			{"body", "halo", "halos4", "halot4"},
			{"body", "halo", "halos5"},
			{"body", "halo", "halos5", "halot5"},
			{"body", "halo", "halos6"},
			{"body", "halo", "halos6", "halot6"},
			{"body", "halo", "halos7"},
			{"body", "halo", "halos7", "halot7"},
			{"body", "halo", "halos8"},
			{"body", "halo", "halos8", "halot8"},
			{"body", "halo", "halos9"},
			{"body", "halo", "halos9", "halot9"},
			{"body", "halo", "halos10"},
			{"body", "halo", "halos10", "halot10"},
			{"body", "halo", "halos11"},
			{"body", "halo", "halos11", "halot11"},
			{"body", "halo", "halos12"},
			{"body", "halo", "halos12", "halot12"},
			{"body", "halo", "halos13"},
			{"body", "halo", "halos13", "halot13"},
			{"body", "halo", "halos14"},
			{"body", "halo", "halos14", "halot14"},
			{"body", "halo", "halos15"},
			{"body", "halo", "halos15", "halot15"},
			{"body", "halo", "halos16"},
			{"body", "halo", "halos16", "halot16"},
			{"body", "halo", "halos17"},
			{"body", "halo", "halos17", "halot17"},
			{"body", "halo", "halos18"},
			{"body", "halo", "halos18", "halot18"},
			{"body", "halo", "halos19"},
			{"body", "halo", "halos19", "halot19"},
			{"body", "halo", "halos20"},
			{"body", "halo", "halos20", "halot20"},
			{"body", "halo", "halos21"},
			{"body", "halo", "halos21", "halot21"},
			{"body", "halo", "halos22"},
			{"body", "halo", "halos22", "halot22"},
			{"body", "halo", "halos23"},
			{"body", "halo", "halos23", "halot23"},
			{"body", "halo", "halos24"},
			{"body", "halo", "halos24", "halot24"},
			{"body", "halo", "halos25"},
			{"body", "halo", "halos25", "halot25"},
			{"body", "halo", "halos26"},
			{"body", "halo", "halos26", "halot26"},
			{"body", "halo", "halos27"},
			{"body", "halo", "halos27", "halot27"},
			{"body", "halo", "halos28"},
			{"body", "halo", "halos28", "halot28"},
			{"body", "halo", "halos29"},
			{"body", "halo", "halos29", "halot29"},
			{"body", "halo", "halos30"},
			{"body", "halo", "halos30", "halot30"},
			{"body", "halo", "halos31"},
			{"body", "halo", "halos31", "halot31"},
			{"body", "halo", "halos32"},
			{"body", "halo", "halos32", "halot32"},
			{"body", "halo", "halos33"},
			{"body", "halo", "halos33", "halot33"},
			{"body", "halo", "halos34"},
			{"body", "halo", "halos34", "halot34"},
			{"body", "halo", "halos35"},
			{"body", "halo", "halos35", "halot35"},
			{"body", "ring"},
			{"body", "ring", "mq0"},
			{"body", "ring", "mq1"},
			{"body", "ring", "mq2"},
			{"body", "ring", "mq3"},
			{"body", "ring", "mq4"},
			{"body", "ring", "mq5"},
			{"body", "ring", "mq6"},
			{"body", "ring", "mq7"},
			{"body", "ring", "mq8"},
			{"body", "cape1"},
			{"body", "cape1", "cape2"},
			{"body", "cape1", "cape2", "cape3"},
			{"body", "cape1", "cape2", "cape3", "cape4"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5"},
			{"body", "swayA1"},
			{"body", "swayA1", "swayA2"},
			{"body", "swayA1", "swayA2", "swayA3"},
			{"body", "swayB1"},
			{"body", "swayB1", "swayB2"},
			{"body", "swayB1", "swayB2", "swayB3"},
			{"body", "swayC1"},
			{"body", "swayC1", "swayC2"},
			{"body", "swayC1", "swayC2", "swayC3"},
			{"body", "swayD1"},
			{"body", "swayD1", "swayD2"},
			{"body", "swayD1", "swayD2", "swayD3"},
			{"body", "swayE1"},
			{"body", "swayE1", "swayE2"},
			{"body", "swayE1", "swayE2", "swayE3"}
	};

	public MobiusModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 106).addBox(-14F, -47F, -3F, 28F, 22F, 6F).texOffs(100, 0).addBox(-11F, -50F, -3F, 22F, 28F, 6F).texOffs(156, 0).addBox(-11F, -47F, -6F, 22F, 22F, 12F).texOffs(224, 0).addBox(-11F, -50F, -3F, 22F, 28F, 6F).texOffs(0, 0).addBox(-8F, -53F, -3F, 16F, 34F, 6F).texOffs(44, 0).addBox(-8F, -50F, -6F, 16F, 28F, 12F).texOffs(104, 262).addBox(-11F, -44F, -3F, 22F, 16F, 6F).texOffs(280, 0).addBox(-5F, -50F, -3F, 10F, 28F, 6F).texOffs(312, 0).addBox(-5F, -44F, -9F, 10F, 16F, 18F).texOffs(368, 0).addBox(-8F, -47F, -6F, 16F, 22F, 12F).texOffs(160, 262).addBox(-18F, -54F, -9F, 36F, 4F, 18F).texOffs(252, 212).addBox(-17F, -55F, -9F, 34F, 6F, 18F).texOffs(356, 212).addBox(-17F, -54F, -10F, 34F, 4F, 20F).texOffs(12, 436).addBox(-11F, -51F, -10.2F, 22F, 6F, 2F).texOffs(324, 40).addBox(-1F, -49F, -11F, 2F, 30F, 2F).texOffs(480, 384).addBox(-5F, -43F, -11.8F, 10F, 10F, 2F).texOffs(268, 262).addBox(-12F, -20F, -9F, 24F, 4F, 18F).texOffs(352, 262).addBox(-13F, -14.6F, -9F, 26F, 4F, 18F).texOffs(0, 238).addBox(-12F, -15.6F, -9F, 24F, 6F, 18F).texOffs(84, 238).addBox(-12F, -14.6F, -10F, 24F, 4F, 20F).texOffs(172, 238).addBox(-14F, -7.8F, -10F, 28F, 4F, 20F).texOffs(0, 134).addBox(-13F, -8.8F, -10F, 26F, 6F, 20F).texOffs(92, 134).addBox(-13F, -7.8F, -11F, 26F, 4F, 22F).texOffs(188, 134).addBox(-16F, -1F, -11F, 32F, 4F, 22F).texOffs(68, 106).addBox(-15F, -2F, -11F, 30F, 6F, 22F).texOffs(172, 106).addBox(-15F, -1F, -12F, 30F, 4F, 24F).texOffs(280, 106).addBox(-18F, 5.8F, -12F, 36F, 4F, 24F).texOffs(128, 74).addBox(-17F, 4.8F, -12F, 34F, 6F, 24F).texOffs(244, 74).addBox(-17F, 5.8F, -13F, 34F, 4F, 26F).texOffs(364, 74).addBox(-19F, 12.6F, -13F, 38F, 4F, 26F).texOffs(332, 40).addBox(-18F, 11.6F, -13F, 36F, 6F, 26F).texOffs(0, 74).addBox(-18F, 12.6F, -14F, 36F, 4F, 28F).texOffs(0, 40).addBox(-21F, 17.8F, -16F, 42F, 2F, 32F), PartPose.offsetAndRotation(0F, -28F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(72, 366).addBox(-9F, -15F, -3F, 18F, 10F, 6F).texOffs(440, 262).addBox(-6F, -18F, -3F, 12F, 16F, 6F).texOffs(0, 286).addBox(-6F, -15F, -6F, 12F, 10F, 12F).texOffs(304, 286).addBox(-6F, -17F, -3F, 12F, 14F, 6F).texOffs(296, 134).addBox(-3F, -20F, -3F, 6F, 20F, 6F).texOffs(320, 134).addBox(-3F, -17F, -6F, 6F, 14F, 12F).texOffs(48, 286).addBox(-6F, -15F, -6F, 12F, 10F, 12F).texOffs(400, 106).addBox(-3F, -18F, -6F, 6F, 16F, 12F).texOffs(436, 106).addBox(-3F, -15F, -9F, 6F, 10F, 18F).texOffs(340, 286).addBox(-8.4F, -19F, -10.8F, 8F, 18F, 2F).texOffs(360, 286).addBox(1.6F, -17F, -11.8F, 8F, 18F, 2F).texOffs(504, 384).addBox(4.6F, -13.8F, -13.2F, 2F, 10F, 2F).texOffs(356, 134).addBox(-12F, -21F, 0F, 24F, 18F, 8F).texOffs(148, 40).addBox(-8F, -25F, 0F, 16F, 26F, 8F).texOffs(196, 40).addBox(-8F, -21F, -4F, 16F, 18F, 16F).texOffs(260, 40).addBox(-10F, -23F, -2F, 20F, 22F, 12F).texOffs(120, 366).addBox(-9F, -28F, 0F, 18F, 4F, 12F).texOffs(72, 328).addBox(-8F, -29F, 0F, 16F, 6F, 12F).texOffs(128, 328).addBox(-8F, -28F, -1F, 16F, 4F, 14F).texOffs(280, 384).addBox(-5F, -32F, 5F, 10F, 4F, 10F).texOffs(60, 436).addBox(-11F, -24.2F, -7F, 22F, 2F, 6F).texOffs(420, 134).addBox(-13.8F, -21F, -6F, 2F, 22F, 4F).texOffs(432, 134).addBox(11.8F, -21F, -6F, 2F, 22F, 4F), PartPose.offsetAndRotation(0F, -62F, -2F, 0F, 0F, 0F));
		body.addOrReplaceChild("spin_crown", CubeListBuilder.create().texOffs(324, 436).addBox(-13F, -13F, -1F, 26F, 2F, 2F).texOffs(380, 436).addBox(-13F, 11F, -1F, 26F, 2F, 2F).texOffs(268, 238).addBox(-13F, -11F, -1F, 2F, 22F, 2F).texOffs(276, 238).addBox(11F, -11F, -1F, 2F, 22F, 2F).texOffs(216, 424).addBox(-15F, -15F, -2F, 6F, 6F, 4F).texOffs(236, 424).addBox(-15F, 9F, -2F, 6F, 6F, 4F).texOffs(256, 424).addBox(9F, -15F, -2F, 6F, 6F, 4F).texOffs(276, 424).addBox(9F, 9F, -2F, 6F, 6F, 4F).texOffs(0, 400).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, -94F, 4F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(188, 328).addBox(-7F, 3F, -3F, 12F, 12F, 6F).texOffs(284, 238).addBox(-4F, 0F, -3F, 6F, 18F, 6F).texOffs(308, 238).addBox(-4F, 3F, -6F, 6F, 12F, 12F).texOffs(180, 366).addBox(-11F, -5F, -5F, 18F, 6F, 10F).texOffs(380, 286).addBox(-9F, -7F, -5F, 14F, 10F, 10F).texOffs(428, 286).addBox(-9F, -5F, -7F, 14F, 6F, 14F).texOffs(24, 400).addBox(-9F, -5F, -3F, 14F, 6F, 6F).texOffs(484, 286).addBox(-5F, -9F, -3F, 6F, 14F, 6F).texOffs(0, 308).addBox(-5F, -5F, -7F, 6F, 6F, 14F).texOffs(40, 308).addBox(-7F, -7F, -5F, 10F, 10F, 10F).texOffs(80, 308).addBox(-9F, -5F, -7F, 14F, 6F, 14F).texOffs(344, 238).addBox(-7F, -7F, -7F, 10F, 10F, 14F).texOffs(392, 238).addBox(-7F, -5F, -9F, 10F, 6F, 18F).texOffs(224, 328).addBox(-8F, 13F, -6F, 16F, 6F, 12F).texOffs(96, 286).addBox(-6F, 11F, -6F, 12F, 10F, 12F).texOffs(144, 286).addBox(-6F, 13F, -8F, 12F, 6F, 16F).texOffs(136, 308).addBox(-9F, 20.6F, -9F, 18F, 2F, 18F).texOffs(320, 384).addBox(-6F, 21.8F, -6F, 12F, 2F, 12F), PartPose.offsetAndRotation(-18F, -54F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(308, 436).addBox(-1F, 0F, -1F, 2F, 4F, 2F).texOffs(236, 366).addBox(-7F, 14F, -2F, 14F, 12F, 4F).texOffs(280, 328).addBox(-6F, 13F, -2F, 12F, 14F, 4F).texOffs(312, 328).addBox(-6F, 14F, -3F, 12F, 12F, 6F).texOffs(296, 424).addBox(-6F, 13F, -4F, 12F, 2F, 8F).texOffs(116, 436).addBox(-3F, 17F, -4.6F, 6F, 6F, 2F).texOffs(272, 366).addBox(-7.7F, 26F, -2F, 4F, 12F, 4F).texOffs(288, 366).addBox(-3.9F, 28F, -2F, 4F, 12F, 4F).texOffs(304, 366).addBox(-0.1F, 28F, -2F, 4F, 12F, 4F).texOffs(320, 366).addBox(3.7F, 26F, -2F, 4F, 12F, 4F).texOffs(132, 436).addBox(-6.7F, 37F, -2F, 2F, 6F, 2F).texOffs(140, 436).addBox(-2.9F, 39F, -2F, 2F, 6F, 2F).texOffs(148, 436).addBox(0.9F, 39F, -2F, 2F, 6F, 2F).texOffs(156, 436).addBox(4.7F, 37F, -2F, 2F, 6F, 2F).texOffs(368, 384).addBox(6.8F, 17.8F, -2F, 4F, 10F, 4F), PartPose.offsetAndRotation(-1F, 18F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(348, 328).addBox(-5F, 3F, -3F, 12F, 12F, 6F).texOffs(448, 238).addBox(-2F, 0F, -3F, 6F, 18F, 6F).texOffs(472, 238).addBox(-2F, 3F, -6F, 6F, 12F, 12F).texOffs(336, 366).addBox(-7F, -5F, -5F, 18F, 6F, 10F).texOffs(208, 308).addBox(-5F, -7F, -5F, 14F, 10F, 10F).texOffs(256, 308).addBox(-5F, -5F, -7F, 14F, 6F, 14F).texOffs(64, 400).addBox(-5F, -5F, -3F, 14F, 6F, 6F).texOffs(312, 308).addBox(-1F, -9F, -3F, 6F, 14F, 6F).texOffs(336, 308).addBox(-1F, -5F, -7F, 6F, 6F, 14F).texOffs(376, 308).addBox(-3F, -7F, -5F, 10F, 10F, 10F).texOffs(416, 308).addBox(-5F, -5F, -7F, 14F, 6F, 14F).texOffs(0, 262).addBox(-3F, -7F, -7F, 10F, 10F, 14F).texOffs(48, 262).addBox(-3F, -5F, -9F, 10F, 6F, 18F).texOffs(384, 328).addBox(-8F, 13F, -6F, 16F, 6F, 12F).texOffs(200, 286).addBox(-6F, 11F, -6F, 12F, 10F, 12F).texOffs(248, 286).addBox(-6F, 13F, -8F, 12F, 6F, 16F).texOffs(0, 328).addBox(-9F, 20.6F, -9F, 18F, 2F, 18F).texOffs(384, 384).addBox(-6F, 21.8F, -6F, 12F, 2F, 12F), PartPose.offsetAndRotation(18F, -54F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(316, 436).addBox(-1F, 0F, -1F, 2F, 4F, 2F).texOffs(392, 366).addBox(-7F, 14F, -2F, 14F, 12F, 4F).texOffs(440, 328).addBox(-6F, 13F, -2F, 12F, 14F, 4F).texOffs(472, 328).addBox(-6F, 14F, -3F, 12F, 12F, 6F).texOffs(336, 424).addBox(-6F, 13F, -4F, 12F, 2F, 8F).texOffs(164, 436).addBox(-3F, 17F, -4.6F, 6F, 6F, 2F).texOffs(428, 366).addBox(-7.7F, 26F, -2F, 4F, 12F, 4F).texOffs(444, 366).addBox(-3.9F, 28F, -2F, 4F, 12F, 4F).texOffs(460, 366).addBox(-0.1F, 28F, -2F, 4F, 12F, 4F).texOffs(476, 366).addBox(3.7F, 26F, -2F, 4F, 12F, 4F).texOffs(180, 436).addBox(-6.7F, 37F, -2F, 2F, 6F, 2F).texOffs(188, 436).addBox(-2.9F, 39F, -2F, 2F, 6F, 2F).texOffs(196, 436).addBox(0.9F, 39F, -2F, 2F, 6F, 2F).texOffs(204, 436).addBox(4.7F, 37F, -2F, 2F, 6F, 2F).texOffs(432, 384).addBox(-10.8F, 17.8F, -2F, 4F, 10F, 4F), PartPose.offsetAndRotation(1F, 18F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("bob_h1", CubeListBuilder.create().texOffs(0, 384).addBox(-7F, -12F, -2F, 14F, 12F, 4F).texOffs(0, 348).addBox(-6F, -13F, -2F, 12F, 14F, 4F).texOffs(32, 348).addBox(-6F, -12F, -3F, 12F, 12F, 6F).texOffs(376, 424).addBox(-6F, -13F, -4F, 12F, 2F, 8F).texOffs(212, 436).addBox(-3F, -9F, -4.6F, 6F, 6F, 2F).texOffs(36, 384).addBox(-7.7F, 0F, -2F, 4F, 12F, 4F).texOffs(52, 384).addBox(-3.9F, 2F, -2F, 4F, 12F, 4F).texOffs(68, 384).addBox(-0.1F, 2F, -2F, 4F, 12F, 4F).texOffs(84, 384).addBox(3.7F, 0F, -2F, 4F, 12F, 4F).texOffs(228, 436).addBox(-6.7F, 11F, -2F, 2F, 6F, 2F).texOffs(236, 436).addBox(-2.9F, 13F, -2F, 2F, 6F, 2F).texOffs(244, 436).addBox(0.9F, 13F, -2F, 2F, 6F, 2F).texOffs(252, 436).addBox(4.7F, 11F, -2F, 2F, 6F, 2F).texOffs(448, 384).addBox(6.8F, -8.2F, -2F, 4F, 10F, 4F).texOffs(104, 400).addBox(-3F, 13F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-46F, -72F, 6F, 0F, 0F, -0.7F));
		body.addOrReplaceChild("bob_h2", CubeListBuilder.create().texOffs(100, 384).addBox(-7F, -12F, -2F, 14F, 12F, 4F).texOffs(68, 348).addBox(-6F, -13F, -2F, 12F, 14F, 4F).texOffs(100, 348).addBox(-6F, -12F, -3F, 12F, 12F, 6F).texOffs(416, 424).addBox(-6F, -13F, -4F, 12F, 2F, 8F).texOffs(260, 436).addBox(-3F, -9F, -4.6F, 6F, 6F, 2F).texOffs(136, 384).addBox(-7.7F, 0F, -2F, 4F, 12F, 4F).texOffs(152, 384).addBox(-3.9F, 2F, -2F, 4F, 12F, 4F).texOffs(168, 384).addBox(-0.1F, 2F, -2F, 4F, 12F, 4F).texOffs(184, 384).addBox(3.7F, 0F, -2F, 4F, 12F, 4F).texOffs(276, 436).addBox(-6.7F, 11F, -2F, 2F, 6F, 2F).texOffs(284, 436).addBox(-2.9F, 13F, -2F, 2F, 6F, 2F).texOffs(292, 436).addBox(0.9F, 13F, -2F, 2F, 6F, 2F).texOffs(300, 436).addBox(4.7F, 11F, -2F, 2F, 6F, 2F).texOffs(464, 384).addBox(-10.8F, -8.2F, -2F, 4F, 10F, 4F).texOffs(128, 400).addBox(-3F, 13F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(46F, -72F, 6F, 0F, 0F, 0.7F));
		PartDefinition halo = body.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -44F, 18F, 0F, 0F, 0F));
		PartDefinition halos0 = halo.addOrReplaceChild("halos0", CubeListBuilder.create(), PartPose.offsetAndRotation(50F, 0F, 0F, 0F, 0F, 0F));
		halos0.addOrReplaceChild("halot0", CubeListBuilder.create().texOffs(444, 134).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(152, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(164, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
		PartDefinition halos1 = halo.addOrReplaceChild("halos1", CubeListBuilder.create(), PartPose.offsetAndRotation(49.2404F, 8.6824F, 0F, 0F, 0F, 0.1745F));
		halos1.addOrReplaceChild("halot1", CubeListBuilder.create().texOffs(0, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(176, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(188, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.0873F, 0F));
		PartDefinition halos2 = halo.addOrReplaceChild("halos2", CubeListBuilder.create(), PartPose.offsetAndRotation(46.9846F, 17.101F, 0F, 0F, 0F, 0.3491F));
		halos2.addOrReplaceChild("halot2", CubeListBuilder.create().texOffs(36, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(200, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(212, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.1745F, 0F));
		PartDefinition halos3 = halo.addOrReplaceChild("halos3", CubeListBuilder.create(), PartPose.offsetAndRotation(43.3013F, 25F, 0F, 0F, 0F, 0.5236F));
		halos3.addOrReplaceChild("halot3", CubeListBuilder.create().texOffs(72, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(224, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(236, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.2618F, 0F));
		PartDefinition halos4 = halo.addOrReplaceChild("halos4", CubeListBuilder.create(), PartPose.offsetAndRotation(38.3022F, 32.1394F, 0F, 0F, 0F, 0.6981F));
		halos4.addOrReplaceChild("halot4", CubeListBuilder.create().texOffs(108, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(248, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(260, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.3491F, 0F));
		PartDefinition halos5 = halo.addOrReplaceChild("halos5", CubeListBuilder.create(), PartPose.offsetAndRotation(32.1394F, 38.3022F, 0F, 0F, 0F, 0.8727F));
		halos5.addOrReplaceChild("halot5", CubeListBuilder.create().texOffs(144, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(272, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(284, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.4363F, 0F));
		PartDefinition halos6 = halo.addOrReplaceChild("halos6", CubeListBuilder.create(), PartPose.offsetAndRotation(25F, 43.3013F, 0F, 0F, 0F, 1.0472F));
		halos6.addOrReplaceChild("halot6", CubeListBuilder.create().texOffs(180, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(296, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(308, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.5236F, 0F));
		PartDefinition halos7 = halo.addOrReplaceChild("halos7", CubeListBuilder.create(), PartPose.offsetAndRotation(17.101F, 46.9846F, 0F, 0F, 0F, 1.2217F));
		halos7.addOrReplaceChild("halot7", CubeListBuilder.create().texOffs(216, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(320, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(332, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.6109F, 0F));
		PartDefinition halos8 = halo.addOrReplaceChild("halos8", CubeListBuilder.create(), PartPose.offsetAndRotation(8.6824F, 49.2404F, 0F, 0F, 0F, 1.3963F));
		halos8.addOrReplaceChild("halot8", CubeListBuilder.create().texOffs(252, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(344, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(356, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.6981F, 0F));
		PartDefinition halos9 = halo.addOrReplaceChild("halos9", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 50F, 0F, 0F, 0F, 1.5708F));
		halos9.addOrReplaceChild("halot9", CubeListBuilder.create().texOffs(288, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(368, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(380, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
		PartDefinition halos10 = halo.addOrReplaceChild("halos10", CubeListBuilder.create(), PartPose.offsetAndRotation(-8.6824F, 49.2404F, 0F, 0F, 0F, 1.7453F));
		halos10.addOrReplaceChild("halot10", CubeListBuilder.create().texOffs(324, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(392, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(404, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.8727F, 0F));
		PartDefinition halos11 = halo.addOrReplaceChild("halos11", CubeListBuilder.create(), PartPose.offsetAndRotation(-17.101F, 46.9846F, 0F, 0F, 0F, 1.9199F));
		halos11.addOrReplaceChild("halot11", CubeListBuilder.create().texOffs(360, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(416, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(428, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.9599F, 0F));
		PartDefinition halos12 = halo.addOrReplaceChild("halos12", CubeListBuilder.create(), PartPose.offsetAndRotation(-25F, 43.3013F, 0F, 0F, 0F, 2.0944F));
		halos12.addOrReplaceChild("halot12", CubeListBuilder.create().texOffs(396, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(440, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(452, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.0472F, 0F));
		PartDefinition halos13 = halo.addOrReplaceChild("halos13", CubeListBuilder.create(), PartPose.offsetAndRotation(-32.1394F, 38.3022F, 0F, 0F, 0F, 2.2689F));
		halos13.addOrReplaceChild("halot13", CubeListBuilder.create().texOffs(432, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(464, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(476, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.1345F, 0F));
		PartDefinition halos14 = halo.addOrReplaceChild("halos14", CubeListBuilder.create(), PartPose.offsetAndRotation(-38.3022F, 32.1394F, 0F, 0F, 0F, 2.4435F));
		halos14.addOrReplaceChild("halot14", CubeListBuilder.create().texOffs(468, 160).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(488, 400).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(500, 400).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.2217F, 0F));
		PartDefinition halos15 = halo.addOrReplaceChild("halos15", CubeListBuilder.create(), PartPose.offsetAndRotation(-43.3013F, 25F, 0F, 0F, 0F, 2.618F));
		halos15.addOrReplaceChild("halot15", CubeListBuilder.create().texOffs(0, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(0, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(12, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.309F, 0F));
		PartDefinition halos16 = halo.addOrReplaceChild("halos16", CubeListBuilder.create(), PartPose.offsetAndRotation(-46.9846F, 17.101F, 0F, 0F, 0F, 2.7925F));
		halos16.addOrReplaceChild("halot16", CubeListBuilder.create().texOffs(36, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(24, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(36, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.3963F, 0F));
		PartDefinition halos17 = halo.addOrReplaceChild("halos17", CubeListBuilder.create(), PartPose.offsetAndRotation(-49.2404F, 8.6824F, 0F, 0F, 0F, 2.9671F));
		halos17.addOrReplaceChild("halot17", CubeListBuilder.create().texOffs(72, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(48, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(60, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.4835F, 0F));
		PartDefinition halos18 = halo.addOrReplaceChild("halos18", CubeListBuilder.create(), PartPose.offsetAndRotation(-50F, 0F, 0F, 0F, 0F, 3.1416F));
		halos18.addOrReplaceChild("halot18", CubeListBuilder.create().texOffs(108, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(72, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(84, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
		PartDefinition halos19 = halo.addOrReplaceChild("halos19", CubeListBuilder.create(), PartPose.offsetAndRotation(-49.2404F, -8.6824F, 0F, 0F, 0F, 3.3161F));
		halos19.addOrReplaceChild("halot19", CubeListBuilder.create().texOffs(144, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(96, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(108, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.6581F, 0F));
		PartDefinition halos20 = halo.addOrReplaceChild("halos20", CubeListBuilder.create(), PartPose.offsetAndRotation(-46.9846F, -17.101F, 0F, 0F, 0F, 3.4907F));
		halos20.addOrReplaceChild("halot20", CubeListBuilder.create().texOffs(180, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(120, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(132, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.7453F, 0F));
		PartDefinition halos21 = halo.addOrReplaceChild("halos21", CubeListBuilder.create(), PartPose.offsetAndRotation(-43.3013F, -25F, 0F, 0F, 0F, 3.6652F));
		halos21.addOrReplaceChild("halot21", CubeListBuilder.create().texOffs(216, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(144, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(156, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.8326F, 0F));
		PartDefinition halos22 = halo.addOrReplaceChild("halos22", CubeListBuilder.create(), PartPose.offsetAndRotation(-38.3022F, -32.1394F, 0F, 0F, 0F, 3.8397F));
		halos22.addOrReplaceChild("halot22", CubeListBuilder.create().texOffs(252, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(168, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(180, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.9199F, 0F));
		PartDefinition halos23 = halo.addOrReplaceChild("halos23", CubeListBuilder.create(), PartPose.offsetAndRotation(-32.1394F, -38.3022F, 0F, 0F, 0F, 4.0143F));
		halos23.addOrReplaceChild("halot23", CubeListBuilder.create().texOffs(288, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(192, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(204, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.0071F, 0F));
		PartDefinition halos24 = halo.addOrReplaceChild("halos24", CubeListBuilder.create(), PartPose.offsetAndRotation(-25F, -43.3013F, 0F, 0F, 0F, 4.1888F));
		halos24.addOrReplaceChild("halot24", CubeListBuilder.create().texOffs(324, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(216, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(228, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.0944F, 0F));
		PartDefinition halos25 = halo.addOrReplaceChild("halos25", CubeListBuilder.create(), PartPose.offsetAndRotation(-17.101F, -46.9846F, 0F, 0F, 0F, 4.3633F));
		halos25.addOrReplaceChild("halot25", CubeListBuilder.create().texOffs(360, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(240, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(252, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.1817F, 0F));
		PartDefinition halos26 = halo.addOrReplaceChild("halos26", CubeListBuilder.create(), PartPose.offsetAndRotation(-8.6824F, -49.2404F, 0F, 0F, 0F, 4.5379F));
		halos26.addOrReplaceChild("halot26", CubeListBuilder.create().texOffs(396, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(264, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(276, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.2689F, 0F));
		PartDefinition halos27 = halo.addOrReplaceChild("halos27", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -50F, 0F, 0F, 0F, 4.7124F));
		halos27.addOrReplaceChild("halot27", CubeListBuilder.create().texOffs(432, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(288, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(300, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.3562F, 0F));
		PartDefinition halos28 = halo.addOrReplaceChild("halos28", CubeListBuilder.create(), PartPose.offsetAndRotation(8.6824F, -49.2404F, 0F, 0F, 0F, 4.8869F));
		halos28.addOrReplaceChild("halot28", CubeListBuilder.create().texOffs(468, 186).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(312, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(324, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.4435F, 0F));
		PartDefinition halos29 = halo.addOrReplaceChild("halos29", CubeListBuilder.create(), PartPose.offsetAndRotation(17.101F, -46.9846F, 0F, 0F, 0F, 5.0615F));
		halos29.addOrReplaceChild("halot29", CubeListBuilder.create().texOffs(0, 212).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(336, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(348, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.5307F, 0F));
		PartDefinition halos30 = halo.addOrReplaceChild("halos30", CubeListBuilder.create(), PartPose.offsetAndRotation(25F, -43.3013F, 0F, 0F, 0F, 5.236F));
		halos30.addOrReplaceChild("halot30", CubeListBuilder.create().texOffs(36, 212).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(360, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(372, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.618F, 0F));
		PartDefinition halos31 = halo.addOrReplaceChild("halos31", CubeListBuilder.create(), PartPose.offsetAndRotation(32.1394F, -38.3022F, 0F, 0F, 0F, 5.4105F));
		halos31.addOrReplaceChild("halot31", CubeListBuilder.create().texOffs(72, 212).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(384, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(396, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.7053F, 0F));
		PartDefinition halos32 = halo.addOrReplaceChild("halos32", CubeListBuilder.create(), PartPose.offsetAndRotation(38.3022F, -32.1394F, 0F, 0F, 0F, 5.5851F));
		halos32.addOrReplaceChild("halot32", CubeListBuilder.create().texOffs(108, 212).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(408, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(420, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.7925F, 0F));
		PartDefinition halos33 = halo.addOrReplaceChild("halos33", CubeListBuilder.create(), PartPose.offsetAndRotation(43.3013F, -25F, 0F, 0F, 0F, 5.7596F));
		halos33.addOrReplaceChild("halot33", CubeListBuilder.create().texOffs(144, 212).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(432, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(444, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.8798F, 0F));
		PartDefinition halos34 = halo.addOrReplaceChild("halos34", CubeListBuilder.create(), PartPose.offsetAndRotation(46.9846F, -17.101F, 0F, 0F, 0F, 5.9341F));
		halos34.addOrReplaceChild("halot34", CubeListBuilder.create().texOffs(180, 212).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(456, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(468, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 2.9671F, 0F));
		PartDefinition halos35 = halo.addOrReplaceChild("halos35", CubeListBuilder.create(), PartPose.offsetAndRotation(49.2404F, -8.6824F, 0F, 0F, 0F, 6.1087F));
		halos35.addOrReplaceChild("halot35", CubeListBuilder.create().texOffs(216, 212).addBox(-1F, -5F, -8F, 2F, 10F, 16F).texOffs(480, 412).addBox(-2F, -5F, 7F, 4F, 10F, 2F).texOffs(492, 412).addBox(-2F, -5F, -9F, 4F, 10F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.0543F, 0F));
		PartDefinition ring = body.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -4F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("mq0", CubeListBuilder.create().texOffs(0, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(38F, 0F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("mq1", CubeListBuilder.create().texOffs(24, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(29.1097F, 7.3278F, 24.4259F, 0F, 0.6981F, 0F));
		ring.addOrReplaceChild("mq2", CubeListBuilder.create().texOffs(48, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(6.5986F, 11.2268F, 37.4227F, 0F, 1.3963F, 0F));
		ring.addOrReplaceChild("mq3", CubeListBuilder.create().texOffs(72, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-19F, 9.8727F, 32.909F, 0F, 2.0944F, 0F));
		ring.addOrReplaceChild("mq4", CubeListBuilder.create().texOffs(96, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-35.7083F, 3.899F, 12.9968F, 0F, 2.7925F, 0F));
		ring.addOrReplaceChild("mq5", CubeListBuilder.create().texOffs(120, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-35.7083F, -3.899F, -12.9968F, 0F, 3.4907F, 0F));
		ring.addOrReplaceChild("mq6", CubeListBuilder.create().texOffs(144, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(-19F, -9.8727F, -32.909F, 0F, 4.1888F, 0F));
		ring.addOrReplaceChild("mq7", CubeListBuilder.create().texOffs(168, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(6.5986F, -11.2268F, -37.4227F, 0F, 4.8869F, 0F));
		ring.addOrReplaceChild("mq8", CubeListBuilder.create().texOffs(192, 424).addBox(-3F, -3F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(29.1097F, -7.3278F, -24.4259F, 0F, 5.5851F, 0F));
		PartDefinition cape1 = body.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(136, 348).addBox(-15F, 0F, -1F, 30F, 16F, 2F), PartPose.offsetAndRotation(0F, -52F, 10F, 0F, 0F, 0F));
		PartDefinition cape2 = cape1.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(200, 348).addBox(-15F, 0F, -1F, 30F, 16F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		PartDefinition cape3 = cape2.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(264, 348).addBox(-15F, 0F, -1F, 30F, 16F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		PartDefinition cape4 = cape3.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(328, 348).addBox(-14F, 0F, -1F, 28F, 16F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		cape4.addOrReplaceChild("cape5", CubeListBuilder.create().texOffs(388, 348).addBox(-14F, 0F, -1F, 28F, 16F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		PartDefinition swayA1 = body.addOrReplaceChild("swayA1", CubeListBuilder.create().texOffs(448, 348).addBox(-5F, 0F, -1F, 10F, 16F, 2F), PartPose.offsetAndRotation(-14F, 18F, -12F, 0F, 0F, 0F));
		PartDefinition swayA2 = swayA1.addOrReplaceChild("swayA2", CubeListBuilder.create().texOffs(200, 384).addBox(-3F, -0.2F, -1F, 6F, 14F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		swayA2.addOrReplaceChild("swayA3", CubeListBuilder.create().texOffs(456, 424).addBox(-2F, 0F, -1F, 4F, 8F, 2F), PartPose.offsetAndRotation(0F, 13.2F, 0F, 0F, 0F, 0F));
		PartDefinition swayB1 = body.addOrReplaceChild("swayB1", CubeListBuilder.create().texOffs(472, 348).addBox(-5F, 0F, -1F, 10F, 16F, 2F), PartPose.offsetAndRotation(0F, 18F, -14F, 0F, 0F, 0F));
		PartDefinition swayB2 = swayB1.addOrReplaceChild("swayB2", CubeListBuilder.create().texOffs(216, 384).addBox(-3F, -0.2F, -1F, 6F, 14F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		swayB2.addOrReplaceChild("swayB3", CubeListBuilder.create().texOffs(468, 424).addBox(-2F, 0F, -1F, 4F, 8F, 2F), PartPose.offsetAndRotation(0F, 13.2F, 0F, 0F, 0F, 0F));
		PartDefinition swayC1 = body.addOrReplaceChild("swayC1", CubeListBuilder.create().texOffs(0, 366).addBox(-5F, 0F, -1F, 10F, 16F, 2F), PartPose.offsetAndRotation(14F, 18F, -12F, 0F, 0F, 0F));
		PartDefinition swayC2 = swayC1.addOrReplaceChild("swayC2", CubeListBuilder.create().texOffs(232, 384).addBox(-3F, -0.2F, -1F, 6F, 14F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		swayC2.addOrReplaceChild("swayC3", CubeListBuilder.create().texOffs(480, 424).addBox(-2F, 0F, -1F, 4F, 8F, 2F), PartPose.offsetAndRotation(0F, 13.2F, 0F, 0F, 0F, 0F));
		PartDefinition swayD1 = body.addOrReplaceChild("swayD1", CubeListBuilder.create().texOffs(24, 366).addBox(-5F, 0F, -1F, 10F, 16F, 2F), PartPose.offsetAndRotation(-12F, 18F, 12F, 0F, 0F, 0F));
		PartDefinition swayD2 = swayD1.addOrReplaceChild("swayD2", CubeListBuilder.create().texOffs(248, 384).addBox(-3F, -0.2F, -1F, 6F, 14F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		swayD2.addOrReplaceChild("swayD3", CubeListBuilder.create().texOffs(492, 424).addBox(-2F, 0F, -1F, 4F, 8F, 2F), PartPose.offsetAndRotation(0F, 13.2F, 0F, 0F, 0F, 0F));
		PartDefinition swayE1 = body.addOrReplaceChild("swayE1", CubeListBuilder.create().texOffs(48, 366).addBox(-5F, 0F, -1F, 10F, 16F, 2F), PartPose.offsetAndRotation(12F, 18F, 12F, 0F, 0F, 0F));
		PartDefinition swayE2 = swayE1.addOrReplaceChild("swayE2", CubeListBuilder.create().texOffs(264, 384).addBox(-3F, -0.2F, -1F, 6F, 14F, 2F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F));
		swayE2.addOrReplaceChild("swayE3", CubeListBuilder.create().texOffs(0, 436).addBox(-2F, 0F, -1F, 4F, 8F, 2F), PartPose.offsetAndRotation(0F, 13.2F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
