// 자동 생성 파일 (tools/bossgen/bosses2.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class TwilightTwinsModel extends GenericBossModel {
	private static final String[][] PATHS = {
			{"body"},
			{"body", "twin1"},
			{"body", "twin1", "head1"},
			{"body", "twin1", "right_arm"},
			{"body", "twin1", "bob_1"},
			{"body", "twin1", "sway11"},
			{"body", "twin1", "sway11", "sway12"},
			{"body", "twin1", "sway11", "sway12", "sway13"},
			{"body", "twin2"},
			{"body", "twin2", "head2"},
			{"body", "twin2", "left_arm"},
			{"body", "twin2", "bob_2"},
			{"body", "twin2", "sway21"},
			{"body", "twin2", "sway21", "sway22"},
			{"body", "twin2", "sway21", "sway22", "sway23"},
			{"body", "ring"},
			{"body", "ring", "tw0"},
			{"body", "ring", "tw1"},
			{"body", "ring", "tw2"},
			{"body", "ring", "tw3"},
			{"body", "ring", "tws0"},
			{"body", "ring", "tws1"},
			{"body", "ring", "tws2"},
			{"body", "ring", "tws3"}
	};

	public TwilightTwinsModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(244, 92).addBox(-4F, -6F, -2F, 8F, 4F, 4F).texOffs(420, 76).addBox(-2F, -8F, -2F, 4F, 8F, 4F).texOffs(436, 76).addBox(-2F, -6F, -4F, 4F, 4F, 8F), PartPose.offsetAndRotation(0F, -12F, 0F, 0F, 0F, 0F));
		PartDefinition twin1 = body.addOrReplaceChild("twin1", CubeListBuilder.create().texOffs(224, 0).addBox(-8F, -37F, -3F, 16F, 22F, 6F).texOffs(0, 0).addBox(-5F, -40F, -3F, 10F, 28F, 6F).texOffs(32, 0).addBox(-5F, -37F, -6F, 10F, 22F, 12F).texOffs(204, 92).addBox(-4F, -40F, -7.4F, 8F, 8F, 2F).texOffs(492, 92).addBox(-2F, -38F, -8.2F, 4F, 4F, 2F), PartPose.offsetAndRotation(-12F, 0F, 0F, 0F, 0F, 0.1047F));
		twin1.addOrReplaceChild("head1", CubeListBuilder.create().texOffs(124, 76).addBox(-7F, -12F, -3F, 14F, 8F, 6F).texOffs(352, 0).addBox(-3F, -16F, -3F, 6F, 16F, 6F).texOffs(376, 0).addBox(-3F, -12F, -7F, 6F, 8F, 14F).texOffs(416, 0).addBox(-5F, -14F, -5F, 10F, 12F, 10F).texOffs(460, 76).addBox(-8F, -15F, 0F, 16F, 6F, 6F).texOffs(184, 56).addBox(-5F, -18F, 0F, 10F, 12F, 6F).texOffs(216, 56).addBox(-5F, -15F, -3F, 10F, 6F, 12F).texOffs(164, 76).addBox(-6F, -19F, -6F, 12F, 2F, 12F).texOffs(504, 92).addBox(-1F, -23F, -5F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -48F, 0F, 0F, 0F, 0F));
		twin1.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(268, 0).addBox(-5F, 0F, -2F, 6F, 24F, 4F).texOffs(152, 0).addBox(-4F, -1F, -2F, 4F, 26F, 4F).texOffs(168, 0).addBox(-4F, 0F, -3F, 4F, 24F, 6F).texOffs(268, 92).addBox(-6F, 26F, -4F, 8F, 4F, 4F).texOffs(0, 92).addBox(-4F, 24F, -4F, 4F, 8F, 4F).texOffs(16, 92).addBox(-4F, 26F, -6F, 4F, 4F, 8F), PartPose.offsetAndRotation(-12F, -42F, 0F, 0F, 0F, 0.3491F));
		twin1.addOrReplaceChild("bob_1", CubeListBuilder.create().texOffs(292, 92).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(40, 92).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(56, 92).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(20, 104).addBox(-6F, -1F, -1F, 12F, 2F, 2F).texOffs(212, 76).addBox(-1F, -6F, -1F, 2F, 12F, 2F), PartPose.offsetAndRotation(-20F, -52F, -8F, 0F, 0F, 0F));
		PartDefinition sway11 = twin1.addOrReplaceChild("sway11", CubeListBuilder.create().texOffs(220, 76).addBox(-9F, 3F, -4F, 18F, 6F, 8F).texOffs(0, 56).addBox(-6F, 0F, -4F, 12F, 12F, 8F).texOffs(40, 56).addBox(-6F, 3F, -7F, 12F, 6F, 14F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		PartDefinition sway12 = sway11.addOrReplaceChild("sway12", CubeListBuilder.create().texOffs(336, 56).addBox(-10F, 3F, -5F, 20F, 6F, 10F).texOffs(456, 0).addBox(-7F, 0F, -5F, 14F, 12F, 10F).texOffs(0, 34).addBox(-7F, 3F, -8F, 14F, 6F, 16F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		sway12.addOrReplaceChild("sway13", CubeListBuilder.create().texOffs(396, 56).addBox(-11F, 3F, -5F, 22F, 6F, 10F).texOffs(60, 34).addBox(-8F, 0F, -5F, 16F, 12F, 10F).texOffs(112, 34).addBox(-8F, 3F, -8F, 16F, 6F, 16F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition twin2 = body.addOrReplaceChild("twin2", CubeListBuilder.create().texOffs(288, 0).addBox(-8F, -37F, -3F, 16F, 22F, 6F).texOffs(76, 0).addBox(-5F, -40F, -3F, 10F, 28F, 6F).texOffs(108, 0).addBox(-5F, -37F, -6F, 10F, 22F, 12F).texOffs(224, 92).addBox(-4F, -40F, -7.4F, 8F, 8F, 2F).texOffs(0, 104).addBox(-2F, -38F, -8.2F, 4F, 4F, 2F), PartPose.offsetAndRotation(12F, 0F, 0F, 0F, 0F, -0.1047F));
		twin2.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(272, 76).addBox(-7F, -12F, -3F, 14F, 8F, 6F).texOffs(176, 34).addBox(-3F, -16F, -3F, 6F, 16F, 6F).texOffs(200, 34).addBox(-3F, -12F, -7F, 6F, 8F, 14F).texOffs(240, 34).addBox(-5F, -14F, -5F, 10F, 12F, 10F).texOffs(80, 92).addBox(-8F, -15F, 0F, 16F, 6F, 6F).texOffs(260, 56).addBox(-5F, -18F, 0F, 10F, 12F, 6F).texOffs(292, 56).addBox(-5F, -15F, -3F, 10F, 6F, 12F).texOffs(312, 76).addBox(-6F, -19F, -6F, 12F, 2F, 12F).texOffs(12, 104).addBox(-1F, -23F, -5F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -48F, 0F, 0F, 0F, 0F));
		twin2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(332, 0).addBox(-1F, 0F, -2F, 6F, 24F, 4F).texOffs(188, 0).addBox(0F, -1F, -2F, 4F, 26F, 4F).texOffs(204, 0).addBox(0F, 0F, -3F, 4F, 24F, 6F).texOffs(316, 92).addBox(-2F, 26F, -4F, 8F, 4F, 4F).texOffs(124, 92).addBox(0F, 24F, -4F, 4F, 8F, 4F).texOffs(140, 92).addBox(0F, 26F, -6F, 4F, 4F, 8F), PartPose.offsetAndRotation(12F, -42F, 0F, 0F, 0F, -0.3491F));
		twin2.addOrReplaceChild("bob_2", CubeListBuilder.create().texOffs(340, 92).addBox(-4F, -2F, -2F, 8F, 4F, 4F).texOffs(164, 92).addBox(-2F, -4F, -2F, 4F, 8F, 4F).texOffs(180, 92).addBox(-2F, -2F, -4F, 4F, 4F, 8F).texOffs(48, 104).addBox(-6F, -1F, -1F, 12F, 2F, 2F).texOffs(360, 76).addBox(-1F, -6F, -1F, 2F, 12F, 2F), PartPose.offsetAndRotation(20F, -52F, -8F, 0F, 0F, 0F));
		PartDefinition sway21 = twin2.addOrReplaceChild("sway21", CubeListBuilder.create().texOffs(368, 76).addBox(-9F, 3F, -4F, 18F, 6F, 8F).texOffs(92, 56).addBox(-6F, 0F, -4F, 12F, 12F, 8F).texOffs(132, 56).addBox(-6F, 3F, -7F, 12F, 6F, 14F), PartPose.offsetAndRotation(0F, -8F, 0F, 0F, 0F, 0F));
		PartDefinition sway22 = sway21.addOrReplaceChild("sway22", CubeListBuilder.create().texOffs(0, 76).addBox(-10F, 3F, -5F, 20F, 6F, 10F).texOffs(280, 34).addBox(-7F, 0F, -5F, 14F, 12F, 10F).texOffs(328, 34).addBox(-7F, 3F, -8F, 14F, 6F, 16F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		sway22.addOrReplaceChild("sway23", CubeListBuilder.create().texOffs(60, 76).addBox(-11F, 3F, -5F, 22F, 6F, 10F).texOffs(388, 34).addBox(-8F, 0F, -5F, 16F, 12F, 10F).texOffs(440, 34).addBox(-8F, 3F, -8F, 16F, 6F, 16F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
		PartDefinition ring = body.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("tw0", CubeListBuilder.create().texOffs(364, 92).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(30F, 0F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("tw1", CubeListBuilder.create().texOffs(380, 92).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(21.2132F, 0F, 21.2132F, 0F, 0.7854F, 0F));
		ring.addOrReplaceChild("tw2", CubeListBuilder.create().texOffs(396, 92).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 0F, 30F, 0F, 1.5708F, 0F));
		ring.addOrReplaceChild("tw3", CubeListBuilder.create().texOffs(412, 92).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-21.2132F, 0F, 21.2132F, 0F, 2.3562F, 0F));
		ring.addOrReplaceChild("tws0", CubeListBuilder.create().texOffs(428, 92).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(21.3274F, 0F, 21.0984F, 0F, 0F, 0F));
		ring.addOrReplaceChild("tws1", CubeListBuilder.create().texOffs(444, 92).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-21.0814F, 0F, 21.3442F, 0F, 0F, 0F));
		ring.addOrReplaceChild("tws2", CubeListBuilder.create().texOffs(460, 92).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-21.361F, 0F, -21.0644F, 0F, 0F, 0F));
		ring.addOrReplaceChild("tws3", CubeListBuilder.create().texOffs(476, 92).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(21.0474F, 0F, -21.3777F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
