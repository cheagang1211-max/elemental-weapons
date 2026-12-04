// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class PrimaModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "head"},
			{"body", "halo"},
			{"body", "ring"},
			{"body", "ring", "porbfire"},
			{"body", "ring", "porbwater"},
			{"body", "ring", "porbgrass"},
			{"body", "ring", "porbwind"},
			{"body", "ring", "porbdark"},
			{"body", "ring", "porblight"},
			{"body", "ring", "porbelec"},
			{"body", "swayR1"},
			{"body", "swayR1", "swayR2"},
			{"body", "swayR1", "swayR2", "swayR3"},
			{"body", "swayR1", "swayR2", "swayR3", "swayR4"},
			{"body", "cape1"},
			{"body", "cape1", "cape2"},
			{"body", "cape1", "cape2", "cape3"},
			{"body", "cape1", "cape2", "cape3", "cape4"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5"},
			{"body", "cape1", "cape2", "cape3", "cape4", "cape5", "cape6"},
			{"body", "right_arm"},
			{"body", "left_arm"},
			{"body", "swayP1"},
			{"body", "swayQ1"}
	};

	public PrimaModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(164, 0).addBox(-12F, -50F, -3F, 24F, 24F, 6F).texOffs(0, 0).addBox(-8F, -54F, -3F, 16F, 32F, 6F).texOffs(44, 0).addBox(-8F, -50F, -7F, 16F, 24F, 14F).texOffs(104, 0).addBox(-10F, -52F, -5F, 20F, 28F, 10F).texOffs(224, 130).addBox(-5F, -47F, -8.6F, 10F, 10F, 2F).texOffs(220, 90).addBox(-16F, -54F, -8F, 32F, 4F, 16F).texOffs(304, 66).addBox(-15F, -55F, -8F, 30F, 6F, 16F).texOffs(396, 66).addBox(-15F, -54F, -9F, 30F, 4F, 18F).texOffs(248, 130).addBox(-20F, -58F, -4F, 8F, 4F, 8F).texOffs(124, 112).addBox(-18F, -60F, -4F, 4F, 8F, 8F).texOffs(148, 112).addBox(-18F, -58F, -6F, 4F, 4F, 12F).texOffs(280, 130).addBox(12F, -58F, -4F, 8F, 4F, 8F).texOffs(180, 112).addBox(14F, -60F, -4F, 4F, 8F, 8F).texOffs(204, 112).addBox(14F, -58F, -6F, 4F, 4F, 12F).texOffs(316, 90).addBox(-13F, -26F, -8F, 26F, 4F, 16F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(236, 112).addBox(-8F, -12F, -4F, 16F, 8F, 8F).texOffs(404, 38).addBox(-4F, -16F, -4F, 8F, 16F, 8F).texOffs(436, 38).addBox(-4F, -12F, -8F, 8F, 8F, 16F).texOffs(0, 66).addBox(-6F, -14F, -6F, 12F, 12F, 12F).texOffs(400, 90).addBox(-9F, -19F, -9F, 18F, 2F, 18F).texOffs(208, 156).addBox(-9F, -25F, -9F, 2F, 6F, 2F).texOffs(216, 156).addBox(-5F, -25F, -9F, 2F, 6F, 2F).texOffs(224, 156).addBox(-1F, -25F, -9F, 2F, 6F, 2F).texOffs(232, 156).addBox(3F, -25F, -9F, 2F, 6F, 2F).texOffs(240, 156).addBox(7F, -25F, -9F, 2F, 6F, 2F).texOffs(464, 112).addBox(-9F, -17F, 4F, 18F, 10F, 4F).texOffs(472, 90).addBox(-7F, -19F, 4F, 14F, 14F, 4F).texOffs(0, 112).addBox(-7F, -17F, 2F, 14F, 10F, 8F), PartPose.offsetAndRotation(0F, -60F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(120, 168).addBox(-14F, -19F, -1F, 28F, 2F, 2F).texOffs(180, 168).addBox(-14F, 17F, -1F, 28F, 2F, 2F).texOffs(224, 0).addBox(-19F, -14F, -1F, 2F, 28F, 2F).texOffs(232, 0).addBox(17F, -14F, -1F, 2F, 28F, 2F).texOffs(248, 156).addBox(15F, -3F, -1F, 6F, 6F, 2F).texOffs(264, 156).addBox(8.2228F, 11.073F, -1F, 6F, 6F, 2F).texOffs(280, 156).addBox(-7.0054F, 14.5487F, -1F, 6F, 6F, 2F).texOffs(296, 156).addBox(-19.2174F, 4.8099F, -1F, 6F, 6F, 2F).texOffs(312, 156).addBox(-19.2174F, -10.8099F, -1F, 6F, 6F, 2F).texOffs(328, 156).addBox(-7.0054F, -20.5487F, -1F, 6F, 6F, 2F).texOffs(344, 156).addBox(8.2228F, -17.073F, -1F, 6F, 6F, 2F), PartPose.offsetAndRotation(0F, -72F, 10F, 0F, 0F, 0F));
		PartDefinition ring = body.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -32F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("porbfire", CubeListBuilder.create().texOffs(360, 156).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(312, 130).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(328, 130).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(284, 112).addBox(-2F, -6F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(36F, 0F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("porbwater", CubeListBuilder.create().texOffs(384, 156).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(352, 130).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(368, 130).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(300, 112).addBox(-2F, -6F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(22.4456F, 0F, 28.1459F, 0F, 0F, 0F));
		ring.addOrReplaceChild("porbgrass", CubeListBuilder.create().texOffs(408, 156).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(392, 130).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(408, 130).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(316, 112).addBox(-2F, -6F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(-8.0108F, 0F, 35.0974F, 0F, 0F, 0F));
		ring.addOrReplaceChild("porbwind", CubeListBuilder.create().texOffs(432, 156).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(432, 130).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(448, 130).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(332, 112).addBox(-2F, -6F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(-32.4349F, 0F, 15.6198F, 0F, 0F, 0F));
		ring.addOrReplaceChild("porbdark", CubeListBuilder.create().texOffs(456, 156).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(472, 130).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(488, 130).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(348, 112).addBox(-2F, -6F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(-32.4349F, 0F, -15.6198F, 0F, 0F, 0F));
		ring.addOrReplaceChild("porblight", CubeListBuilder.create().texOffs(480, 156).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(0, 144).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(16, 144).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(364, 112).addBox(-2F, -6F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(-8.0108F, 0F, -35.0974F, 0F, 0F, 0F));
		ring.addOrReplaceChild("porbelec", CubeListBuilder.create().texOffs(0, 168).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(40, 144).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(56, 144).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(380, 112).addBox(-2F, -6F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(22.4456F, 0F, -28.1459F, 0F, 0F, 0F));
		PartDefinition swayR1 = body.addOrReplaceChild("swayR1", CubeListBuilder.create().texOffs(396, 112).addBox(-12F, 3F, -5F, 24F, 6F, 10F).texOffs(0, 90).addBox(-9F, 0F, -5F, 18F, 12F, 10F).texOffs(56, 90).addBox(-9F, 3F, -8F, 18F, 6F, 16F), PartPose.offsetAndRotation(0F, -20F, 0F, 0F, 0F, 0F));
		PartDefinition swayR2 = swayR1.addOrReplaceChild("swayR2", CubeListBuilder.create().texOffs(44, 112).addBox(-14F, 3F, -6F, 28F, 6F, 12F).texOffs(48, 66).addBox(-11F, 0F, -6F, 22F, 12F, 12F).texOffs(116, 66).addBox(-11F, 3F, -9F, 22F, 6F, 18F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition swayR3 = swayR2.addOrReplaceChild("swayR3", CubeListBuilder.create().texOffs(124, 90).addBox(-16F, 3F, -8F, 32F, 6F, 16F).texOffs(0, 38).addBox(-13F, 0F, -8F, 26F, 12F, 16F).texOffs(84, 38).addBox(-13F, 3F, -11F, 26F, 6F, 22F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		swayR3.addOrReplaceChild("swayR4", CubeListBuilder.create().texOffs(196, 66).addBox(-18F, 3F, -9F, 36F, 6F, 18F).texOffs(240, 0).addBox(-15F, 0F, -9F, 30F, 12F, 18F).texOffs(336, 0).addBox(-15F, 3F, -12F, 30F, 6F, 24F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition cape1 = body.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(80, 144).addBox(-14F, 0F, -1F, 28F, 10F, 2F), PartPose.offsetAndRotation(0F, -54F, 9F, 0F, 0F, 0F));
		PartDefinition cape2 = cape1.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(140, 144).addBox(-14F, 0F, -1F, 28F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape3 = cape2.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(200, 144).addBox(-14F, 0F, -1F, 28F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape4 = cape3.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(260, 144).addBox(-14F, 0F, -1F, 28F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		PartDefinition cape5 = cape4.addOrReplaceChild("cape5", CubeListBuilder.create().texOffs(320, 144).addBox(-13F, 0F, -1F, 26F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		cape5.addOrReplaceChild("cape6", CubeListBuilder.create().texOffs(376, 144).addBox(-13F, 0F, -1F, 26F, 10F, 2F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(324, 38).addBox(-5F, 1F, -2F, 6F, 22F, 4F).texOffs(180, 38).addBox(-4F, 0F, -2F, 4F, 24F, 4F).texOffs(196, 38).addBox(-4F, 1F, -3F, 4F, 22F, 6F).texOffs(24, 168).addBox(-6F, 25F, -2F, 8F, 4F, 4F).texOffs(432, 144).addBox(-4F, 23F, -2F, 4F, 8F, 4F).texOffs(448, 144).addBox(-4F, 25F, -4F, 4F, 4F, 8F).texOffs(80, 156).addBox(-7F, 0F, -3F, 10F, 4F, 6F).texOffs(0, 130).addBox(-5F, -2F, -3F, 6F, 8F, 6F).texOffs(24, 130).addBox(-5F, 0F, -5F, 6F, 4F, 10F), PartPose.offsetAndRotation(-16F, -50F, 0F, 0F, 0F, 0.4363F));
		body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(344, 38).addBox(-1F, 1F, -2F, 6F, 22F, 4F).texOffs(216, 38).addBox(0F, 0F, -2F, 4F, 24F, 4F).texOffs(232, 38).addBox(0F, 1F, -3F, 4F, 22F, 6F).texOffs(48, 168).addBox(-2F, 25F, -2F, 8F, 4F, 4F).texOffs(472, 144).addBox(0F, 23F, -2F, 4F, 8F, 4F).texOffs(488, 144).addBox(0F, 25F, -4F, 4F, 4F, 8F).texOffs(112, 156).addBox(-3F, 0F, -3F, 10F, 4F, 6F).texOffs(56, 130).addBox(-1F, -2F, -3F, 6F, 8F, 6F).texOffs(80, 130).addBox(-1F, 0F, -5F, 6F, 4F, 10F), PartPose.offsetAndRotation(16F, -50F, 0F, 0F, 0F, -0.4363F));
		body.addOrReplaceChild("swayP1", CubeListBuilder.create().texOffs(364, 38).addBox(-5F, 1F, -2F, 6F, 22F, 4F).texOffs(252, 38).addBox(-4F, 0F, -2F, 4F, 24F, 4F).texOffs(268, 38).addBox(-4F, 1F, -3F, 4F, 22F, 6F).texOffs(72, 168).addBox(-6F, 25F, -2F, 8F, 4F, 4F).texOffs(0, 156).addBox(-4F, 23F, -2F, 4F, 8F, 4F).texOffs(16, 156).addBox(-4F, 25F, -4F, 4F, 4F, 8F).texOffs(144, 156).addBox(-7F, 0F, -3F, 10F, 4F, 6F).texOffs(112, 130).addBox(-5F, -2F, -3F, 6F, 8F, 6F).texOffs(136, 130).addBox(-5F, 0F, -5F, 6F, 4F, 10F), PartPose.offsetAndRotation(-16F, -36F, 0F, 0F, 0F, 0.9599F));
		body.addOrReplaceChild("swayQ1", CubeListBuilder.create().texOffs(384, 38).addBox(-1F, 1F, -2F, 6F, 22F, 4F).texOffs(288, 38).addBox(0F, 0F, -2F, 4F, 24F, 4F).texOffs(304, 38).addBox(0F, 1F, -3F, 4F, 22F, 6F).texOffs(96, 168).addBox(-2F, 25F, -2F, 8F, 4F, 4F).texOffs(40, 156).addBox(0F, 23F, -2F, 4F, 8F, 4F).texOffs(56, 156).addBox(0F, 25F, -4F, 4F, 4F, 8F).texOffs(176, 156).addBox(-3F, 0F, -3F, 10F, 4F, 6F).texOffs(168, 130).addBox(-1F, -2F, -3F, 6F, 8F, 6F).texOffs(192, 130).addBox(-1F, 0F, -5F, 6F, 4F, 10F), PartPose.offsetAndRotation(16F, -36F, 0F, 0F, 0F, -0.9599F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
