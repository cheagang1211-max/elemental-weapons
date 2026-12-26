// 자동 생성 파일 (tools/bossgen/chronos.py) - 직접 수정하지 마세요
package com.elementalweapons.client.boss.gen;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.elementalweapons.client.boss.GenericBossModel;

public class EscapelModel extends GenericBossModel {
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
			{"body", "cape1"},
			{"body", "cape1", "cape2"},
			{"body", "cape1", "cape2", "cape3"},
			{"body", "cape1", "cape2", "cape3", "cape4"},
			{"body", "spin_key"},
			{"body", "ring"},
			{"body", "ring", "tk0"},
			{"body", "ring", "tk1"},
			{"body", "ring", "tk2"},
			{"body", "ring", "tk3"},
			{"body", "ring", "tk4"},
			{"body", "ring", "tk5"},
			{"body", "ring", "tk6"},
			{"body", "ring", "tk7"},
			{"body", "ring", "tk8"},
			{"body", "ring", "tk9"},
			{"body", "ring", "tk10"},
			{"body", "ring", "tk11"},
			{"body", "tasset0"},
			{"body", "tasset1"},
			{"body", "tasset2"},
			{"body", "tasset3"},
			{"right_leg"},
			{"right_leg", "right_leg2"},
			{"left_leg"},
			{"left_leg", "left_leg2"}
	};

	public EscapelModel(ModelPart root) {
		super(root, PATHS);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(80, 104).addBox(-14F, -37F, -3F, 28F, 14F, 6F).texOffs(452, 0).addBox(-11F, -40F, -3F, 22F, 20F, 6F).texOffs(0, 52).addBox(-11F, -37F, -6F, 22F, 14F, 12F).texOffs(68, 52).addBox(-12F, -40F, -3F, 24F, 20F, 6F).texOffs(56, 0).addBox(-9F, -43F, -3F, 18F, 26F, 6F).texOffs(104, 0).addBox(-9F, -40F, -6F, 18F, 20F, 12F).texOffs(124, 218).addBox(-12F, -34F, -3F, 24F, 8F, 6F).texOffs(128, 52).addBox(-6F, -40F, -3F, 12F, 20F, 6F).texOffs(164, 52).addBox(-6F, -34F, -9F, 12F, 8F, 18F).texOffs(224, 52).addBox(-9F, -37F, -6F, 18F, 14F, 12F).texOffs(364, 234).addBox(-7F, -34.8F, -10.6F, 14F, 8F, 2F).texOffs(144, 184).addBox(-4F, -37.8F, -10.6F, 8F, 14F, 2F).texOffs(184, 218).addBox(-6F, -36.8F, -10.6F, 12F, 12F, 2F).texOffs(472, 234).addBox(6.4F, -32.8F, -12.2F, 4F, 4F, 4F).texOffs(488, 234).addBox(6.1138F, -30.6259F, -12.2F, 4F, 4F, 4F).texOffs(0, 246).addBox(5.2746F, -28.6F, -12.2F, 4F, 4F, 4F).texOffs(16, 246).addBox(3.9397F, -26.8603F, -12.2F, 4F, 4F, 4F).texOffs(32, 246).addBox(2.2F, -25.5254F, -12.2F, 4F, 4F, 4F).texOffs(48, 246).addBox(0.1741F, -24.6862F, -12.2F, 4F, 4F, 4F).texOffs(64, 246).addBox(-2F, -24.4F, -12.2F, 4F, 4F, 4F).texOffs(80, 246).addBox(-4.1741F, -24.6862F, -12.2F, 4F, 4F, 4F).texOffs(96, 246).addBox(-6.2F, -25.5254F, -12.2F, 4F, 4F, 4F).texOffs(112, 246).addBox(-7.9397F, -26.8603F, -12.2F, 4F, 4F, 4F).texOffs(128, 246).addBox(-9.2746F, -28.6F, -12.2F, 4F, 4F, 4F).texOffs(144, 246).addBox(-10.1138F, -30.6259F, -12.2F, 4F, 4F, 4F).texOffs(160, 246).addBox(-10.4F, -32.8F, -12.2F, 4F, 4F, 4F).texOffs(176, 246).addBox(-10.1138F, -34.9741F, -12.2F, 4F, 4F, 4F).texOffs(192, 246).addBox(-9.2746F, -37F, -12.2F, 4F, 4F, 4F).texOffs(208, 246).addBox(-7.9397F, -38.7397F, -12.2F, 4F, 4F, 4F).texOffs(224, 246).addBox(-6.2F, -40.0746F, -12.2F, 4F, 4F, 4F).texOffs(240, 246).addBox(-4.1741F, -40.9138F, -12.2F, 4F, 4F, 4F).texOffs(256, 246).addBox(-2F, -41.2F, -12.2F, 4F, 4F, 4F).texOffs(272, 246).addBox(0.1741F, -40.9138F, -12.2F, 4F, 4F, 4F).texOffs(288, 246).addBox(2.2F, -40.0746F, -12.2F, 4F, 4F, 4F).texOffs(304, 246).addBox(3.9397F, -38.7397F, -12.2F, 4F, 4F, 4F).texOffs(320, 246).addBox(5.2746F, -37F, -12.2F, 4F, 4F, 4F).texOffs(336, 246).addBox(6.1138F, -34.9741F, -12.2F, 4F, 4F, 4F).texOffs(128, 254).addBox(2F, -32.8F, -12F, 4F, 4F, 2F).texOffs(404, 254).addBox(2.4641F, -29.8F, -12F, 2F, 2F, 2F).texOffs(412, 254).addBox(1F, -28.3359F, -12F, 2F, 2F, 2F).texOffs(140, 254).addBox(-2F, -28.8F, -12F, 4F, 4F, 2F).texOffs(420, 254).addBox(-3F, -28.3359F, -12F, 2F, 2F, 2F).texOffs(428, 254).addBox(-4.4641F, -29.8F, -12F, 2F, 2F, 2F).texOffs(152, 254).addBox(-6F, -32.8F, -12F, 4F, 4F, 2F).texOffs(436, 254).addBox(-4.4641F, -33.8F, -12F, 2F, 2F, 2F).texOffs(444, 254).addBox(-3F, -35.2641F, -12F, 2F, 2F, 2F).texOffs(164, 254).addBox(-2F, -36.8F, -12F, 4F, 4F, 2F).texOffs(452, 254).addBox(1F, -35.2641F, -12F, 2F, 2F, 2F).texOffs(460, 254).addBox(2.4641F, -33.8F, -12F, 2F, 2F, 2F).texOffs(64, 78).addBox(-16F, -44.8F, -9F, 32F, 4F, 18F).texOffs(164, 184).addBox(-10F, -17.8F, -5F, 20F, 6F, 10F).texOffs(148, 104).addBox(-8F, -19.8F, -5F, 16F, 10F, 10F).texOffs(200, 104).addBox(-8F, -17.8F, -7F, 16F, 6F, 14F).texOffs(164, 78).addBox(-12F, -10.8F, -9F, 24F, 4F, 18F).texOffs(352, 246).addBox(-3F, -11.8F, -10.2F, 6F, 6F, 2F).texOffs(256, 146).addBox(-11F, -5.8F, -6F, 22F, 6F, 12F).texOffs(248, 78).addBox(-9F, -7.8F, -6F, 18F, 10F, 12F).texOffs(308, 78).addBox(-9F, -5.8F, -8F, 18F, 6F, 16F), PartPose.offsetAndRotation(0F, -24F, 0F, 0F, 0F, 0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 234).addBox(-8F, -12.2F, -3F, 16F, 6F, 6F).texOffs(260, 104).addBox(-4F, -16.2F, -3F, 8F, 14F, 6F).texOffs(288, 104).addBox(-4F, -12.2F, -7F, 8F, 6F, 14F).texOffs(332, 104).addBox(-6F, -14.2F, -5F, 12F, 10F, 10F).texOffs(376, 104).addBox(-6F, -15.2F, -4F, 12F, 12F, 8F).texOffs(284, 52).addBox(-3F, -18.2F, -4F, 6F, 18F, 8F).texOffs(312, 52).addBox(-3F, -15.2F, -7F, 6F, 12F, 14F).texOffs(416, 104).addBox(-6F, -13.2F, -6F, 12F, 8F, 12F).texOffs(352, 52).addBox(-3F, -16.2F, -6F, 6F, 14F, 12F).texOffs(388, 52).addBox(-3F, -13.2F, -9F, 6F, 8F, 18F).texOffs(324, 146).addBox(-7F, -17.2F, -9.8F, 14F, 16F, 2F).texOffs(376, 78).addBox(-2F, -21.2F, -9F, 4F, 4F, 18F).texOffs(368, 246).addBox(-2F, -5F, -10.6F, 4F, 6F, 2F).texOffs(224, 184).addBox(-10.6F, -14F, -4F, 2F, 8F, 8F).texOffs(244, 184).addBox(8.6F, -14F, -4F, 2F, 8F, 8F).texOffs(264, 184).addBox(-11.8F, -23F, 1F, 2F, 12F, 4F).texOffs(276, 184).addBox(9.8F, -23F, 1F, 2F, 12F, 4F).texOffs(288, 184).addBox(-7F, -0.2F, -7F, 14F, 2F, 14F), PartPose.offsetAndRotation(0F, -50F, -2F, 0F, 0F, 0F));
		PartDefinition swayH1 = head.addOrReplaceChild("swayH1", CubeListBuilder.create().texOffs(344, 184).addBox(-3F, -5F, 1F, 6F, 10F, 6F).texOffs(356, 146).addBox(-2F, -6F, 1F, 4F, 12F, 6F).texOffs(376, 146).addBox(-2F, -5F, 0F, 4F, 10F, 8F), PartPose.offsetAndRotation(0F, -21F, 4F, -0.4363F, 0F, 0F));
		PartDefinition swayH2 = swayH1.addOrReplaceChild("swayH2", CubeListBuilder.create().texOffs(400, 146).addBox(-2F, -5F, 0F, 4F, 10F, 8F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		PartDefinition swayH3 = swayH2.addOrReplaceChild("swayH3", CubeListBuilder.create().texOffs(368, 184).addBox(-2F, -4F, 0F, 4F, 8F, 8F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		swayH3.addOrReplaceChild("swayH4", CubeListBuilder.create().texOffs(212, 218).addBox(-2F, -3F, 0F, 4F, 6F, 8F), PartPose.offsetAndRotation(0F, 0F, 8F, 0F, 0F, 0F));
		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(424, 146).addBox(-5F, 2F, -2F, 8F, 14F, 4F).texOffs(420, 78).addBox(-3F, 0F, -2F, 4F, 18F, 4F).texOffs(436, 78).addBox(-3F, 2F, -4F, 4F, 14F, 8F).texOffs(44, 234).addBox(-10F, -4F, -4F, 16F, 4F, 8F).texOffs(392, 184).addBox(-8F, -6F, -4F, 12F, 8F, 8F).texOffs(432, 184).addBox(-8F, -4F, -6F, 12F, 4F, 12F).texOffs(92, 234).addBox(-8F, -5F, -3F, 12F, 6F, 6F).texOffs(448, 146).addBox(-5F, -8F, -3F, 6F, 12F, 6F).texOffs(472, 146).addBox(-5F, -5F, -6F, 6F, 6F, 12F).texOffs(0, 202).addBox(-8F, -4F, -6F, 12F, 4F, 12F).texOffs(464, 104).addBox(-6F, -6F, -6F, 8F, 8F, 12F).texOffs(0, 126).addBox(-6F, -4F, -8F, 8F, 4F, 16F).texOffs(0, 166).addBox(-11F, 3.8F, -8F, 18F, 2F, 16F).texOffs(68, 166).addBox(-8F, -12.8F, -5F, 4F, 8F, 10F), PartPose.offsetAndRotation(-18F, -42F, 0F, 0F, 0F, 0F));
		right_arm.addOrReplaceChild("right_arm2", CubeListBuilder.create().texOffs(96, 166).addBox(-4F, 2F, -2F, 8F, 14F, 4F).texOffs(460, 78).addBox(-2F, 0F, -2F, 4F, 18F, 4F).texOffs(476, 78).addBox(-2F, 2F, -4F, 4F, 14F, 8F).texOffs(236, 218).addBox(-6F, 3F, -4F, 12F, 6F, 8F).texOffs(120, 166).addBox(-4F, 1F, -4F, 8F, 10F, 8F).texOffs(152, 166).addBox(-4F, 3F, -6F, 8F, 6F, 12F).texOffs(48, 202).addBox(-7F, 10.6F, -7F, 14F, 2F, 14F).texOffs(396, 234).addBox(-4F, 14.8F, -3F, 8F, 4F, 6F).texOffs(128, 234).addBox(-3F, 13.8F, -3F, 6F, 6F, 6F).texOffs(152, 234).addBox(-3F, 14.8F, -4F, 6F, 4F, 8F).texOffs(104, 202).addBox(-2F, 14F, -4F, 4F, 12F, 4F).texOffs(176, 254).addBox(-7F, 25.8F, -4F, 14F, 2F, 4F).texOffs(212, 254).addBox(-2F, 24.8F, -5.8F, 4F, 4F, 2F).texOffs(12, 0).addBox(-3F, 28F, -3F, 6F, 48F, 2F).texOffs(0, 0).addBox(-1F, 28F, -4F, 2F, 48F, 4F).texOffs(224, 254).addBox(-5F, 58.64F, -3F, 10F, 4F, 2F).texOffs(380, 246).addBox(-1F, 75.8F, -3F, 2F, 6F, 2F), PartPose.offsetAndRotation(-1F, 18F, 0F, 0F, 0F, 0F));
		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(192, 166).addBox(-3F, 2F, -2F, 8F, 14F, 4F).texOffs(0, 104).addBox(-1F, 0F, -2F, 4F, 18F, 4F).texOffs(16, 104).addBox(-1F, 2F, -4F, 4F, 14F, 8F).texOffs(180, 234).addBox(-6F, -4F, -4F, 16F, 4F, 8F).texOffs(120, 202).addBox(-4F, -6F, -4F, 12F, 8F, 8F).texOffs(160, 202).addBox(-4F, -4F, -6F, 12F, 4F, 12F).texOffs(228, 234).addBox(-4F, -5F, -3F, 12F, 6F, 6F).texOffs(216, 166).addBox(-1F, -8F, -3F, 6F, 12F, 6F).texOffs(240, 166).addBox(-1F, -5F, -6F, 6F, 6F, 12F).texOffs(208, 202).addBox(-4F, -4F, -6F, 12F, 4F, 12F).texOffs(48, 126).addBox(-2F, -6F, -6F, 8F, 8F, 12F).texOffs(88, 126).addBox(-2F, -4F, -8F, 8F, 4F, 16F).texOffs(276, 166).addBox(-7F, 3.8F, -8F, 18F, 2F, 16F).texOffs(344, 166).addBox(4F, -12.8F, -5F, 4F, 8F, 10F), PartPose.offsetAndRotation(18F, -42F, 0F, 0F, 0F, 0F));
		left_arm.addOrReplaceChild("left_arm2", CubeListBuilder.create().texOffs(372, 166).addBox(-4F, 2F, -2F, 8F, 14F, 4F).texOffs(40, 104).addBox(-2F, 0F, -2F, 4F, 18F, 4F).texOffs(56, 104).addBox(-2F, 2F, -4F, 4F, 14F, 8F).texOffs(276, 218).addBox(-6F, 3F, -4F, 12F, 6F, 8F).texOffs(396, 166).addBox(-4F, 1F, -4F, 8F, 10F, 8F).texOffs(428, 166).addBox(-4F, 3F, -6F, 8F, 6F, 12F).texOffs(256, 202).addBox(-7F, 10.6F, -7F, 14F, 2F, 14F).texOffs(424, 234).addBox(-4F, 14.8F, -3F, 8F, 4F, 6F).texOffs(264, 234).addBox(-3F, 13.8F, -3F, 6F, 6F, 6F).texOffs(288, 234).addBox(-3F, 14.8F, -4F, 6F, 4F, 8F).texOffs(312, 202).addBox(-2F, 14F, -4F, 4F, 12F, 4F).texOffs(248, 254).addBox(-7F, 25.8F, -4F, 14F, 2F, 4F).texOffs(284, 254).addBox(-2F, 24.8F, -5.8F, 4F, 4F, 2F).texOffs(40, 0).addBox(-3F, 28F, -3F, 6F, 32F, 2F).texOffs(28, 0).addBox(-1F, 28F, -4F, 2F, 32F, 4F).texOffs(296, 254).addBox(-5F, 47.76F, -3F, 10F, 4F, 2F).texOffs(388, 246).addBox(-1F, 59.8F, -3F, 2F, 6F, 2F), PartPose.offsetAndRotation(1F, 18F, 0F, 0F, 0F, 0F));
		PartDefinition cape1 = body.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(328, 202).addBox(-13F, 0F, -1F, 26F, 14F, 2F), PartPose.offsetAndRotation(0F, -42F, 10.8F, 0F, 0F, 0F));
		PartDefinition cape2 = cape1.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(384, 202).addBox(-13F, 0F, -1F, 26F, 14F, 2F), PartPose.offsetAndRotation(0F, 14F, 0F, 0F, 0F, 0F));
		PartDefinition cape3 = cape2.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(440, 202).addBox(-13F, 0F, -1F, 26F, 14F, 2F), PartPose.offsetAndRotation(0F, 14F, 0F, 0F, 0F, 0F));
		cape3.addOrReplaceChild("cape4", CubeListBuilder.create().texOffs(0, 218).addBox(-12F, 0F, -1F, 24F, 14F, 2F), PartPose.offsetAndRotation(0F, 14F, 0F, 0F, 0F, 0F));
		body.addOrReplaceChild("spin_key", CubeListBuilder.create().texOffs(316, 218).addBox(-2F, -2F, -9.8F, 4F, 4F, 10F).texOffs(52, 218).addBox(-16.2F, -6F, 0F, 14F, 12F, 4F).texOffs(88, 218).addBox(2.2F, -6F, 0F, 14F, 12F, 4F).texOffs(396, 246).addBox(-12.2F, -2F, 0F, 6F, 4F, 4F).texOffs(416, 246).addBox(6.2F, -2F, 0F, 6F, 4F, 4F).texOffs(452, 234).addBox(-3F, -3F, 0F, 6F, 6F, 4F), PartPose.offsetAndRotation(0F, -28F, 19F, 0F, 0F, 0F));
		PartDefinition ring = body.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -26F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("tk0", CubeListBuilder.create().texOffs(436, 246).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(34F, 0F, 0F, 0F, 0F, 0F));
		ring.addOrReplaceChild("tk1", CubeListBuilder.create().texOffs(452, 246).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(29.4449F, 3.06F, 17F, 0F, 0.5236F, 0F));
		ring.addOrReplaceChild("tk2", CubeListBuilder.create().texOffs(468, 246).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(17F, 5.3001F, 29.4449F, 0F, 1.0472F, 0F));
		ring.addOrReplaceChild("tk3", CubeListBuilder.create().texOffs(484, 246).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, 6.12F, 34F, 0F, 1.5708F, 0F));
		ring.addOrReplaceChild("tk4", CubeListBuilder.create().texOffs(0, 254).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-17F, 5.3001F, 29.4449F, 0F, 2.0944F, 0F));
		ring.addOrReplaceChild("tk5", CubeListBuilder.create().texOffs(16, 254).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-29.4449F, 3.06F, 17F, 0F, 2.618F, 0F));
		ring.addOrReplaceChild("tk6", CubeListBuilder.create().texOffs(32, 254).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-34F, 0F, 0F, 0F, 3.1416F, 0F));
		ring.addOrReplaceChild("tk7", CubeListBuilder.create().texOffs(48, 254).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-29.4449F, -3.06F, -17F, 0F, 3.6652F, 0F));
		ring.addOrReplaceChild("tk8", CubeListBuilder.create().texOffs(64, 254).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-17F, -5.3001F, -29.4449F, 0F, 4.1888F, 0F));
		ring.addOrReplaceChild("tk9", CubeListBuilder.create().texOffs(80, 254).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(0F, -6.12F, -34F, 0F, 4.7124F, 0F));
		ring.addOrReplaceChild("tk10", CubeListBuilder.create().texOffs(96, 254).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(17F, -5.3001F, -29.4449F, 0F, 5.236F, 0F));
		ring.addOrReplaceChild("tk11", CubeListBuilder.create().texOffs(112, 254).addBox(-2F, -2F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(29.4449F, -3.06F, -17F, 0F, 5.7596F, 0F));
		body.addOrReplaceChild("tasset0", CubeListBuilder.create().texOffs(136, 126).addBox(-6F, -0.2F, -1F, 12F, 18F, 2F).texOffs(320, 254).addBox(-7F, 16.6F, -2F, 14F, 2F, 4F), PartPose.offsetAndRotation(0F, -2F, -8.8F, -0.1396F, 0F, 0F));
		body.addOrReplaceChild("tasset1", CubeListBuilder.create().texOffs(164, 126).addBox(-9F, -0.2F, -1F, 18F, 18F, 2F).texOffs(356, 254).addBox(-10F, 16.6F, -2F, 20F, 2F, 4F), PartPose.offsetAndRotation(0F, -2F, 8.8F, 0.1396F, 0F, 0F));
		body.addOrReplaceChild("tasset2", CubeListBuilder.create().texOffs(164, 0).addBox(-1F, -0.2F, -7F, 2F, 18F, 14F).texOffs(468, 166).addBox(-2F, 16.6F, -8F, 4F, 2F, 16F), PartPose.offsetAndRotation(-12.4F, -2F, 0F, 0F, 0F, 0.2094F));
		body.addOrReplaceChild("tasset3", CubeListBuilder.create().texOffs(196, 0).addBox(-1F, -0.2F, -7F, 2F, 18F, 14F).texOffs(0, 184).addBox(-2F, 16.6F, -8F, 4F, 2F, 16F), PartPose.offsetAndRotation(12.4F, -2F, 0F, 0F, 0F, -0.2094F));
		PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(436, 52).addBox(-5F, 1.5F, -3F, 10F, 20F, 6F).texOffs(228, 0).addBox(-3F, -0.5F, -3F, 6F, 24F, 6F).texOffs(252, 0).addBox(-3F, 1.5F, -5F, 6F, 20F, 10F).texOffs(344, 218).addBox(-6F, 6F, -4.2F, 12F, 8F, 6F).texOffs(204, 126).addBox(-3F, 3F, -4.2F, 6F, 14F, 6F).texOffs(228, 126).addBox(-3F, 6F, -7.2F, 6F, 8F, 12F), PartPose.offsetAndRotation(-6.8F, -22F, 0F, 0F, 0F, 0F));
		right_leg.addOrReplaceChild("right_leg2", CubeListBuilder.create().texOffs(468, 52).addBox(-5F, 1.5F, -3F, 10F, 20F, 6F).texOffs(284, 0).addBox(-3F, -0.5F, -3F, 6F, 24F, 6F).texOffs(308, 0).addBox(-3F, 1.5F, -5F, 6F, 20F, 10F).texOffs(316, 234).addBox(-4F, -4F, -7.6F, 8F, 8F, 4F).texOffs(380, 218).addBox(-6F, 6.8F, -3F, 12F, 8F, 6F).texOffs(264, 126).addBox(-3F, 3.8F, -3F, 6F, 14F, 6F).texOffs(288, 126).addBox(-3F, 6.8F, -6F, 6F, 8F, 12F).texOffs(40, 184).addBox(-6F, 17.6F, -9F, 12F, 4F, 14F).texOffs(324, 126).addBox(-5F, 16.6F, -9F, 10F, 6F, 14F).texOffs(372, 126).addBox(-5F, 17.6F, -10F, 10F, 4F, 16F).texOffs(424, 126).addBox(-6F, 21F, -11F, 12F, 2F, 18F), PartPose.offsetAndRotation(0F, 23F, 0F, 0F, 0F, 0F));
		PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 78).addBox(-5F, 1.5F, -3F, 10F, 20F, 6F).texOffs(340, 0).addBox(-3F, -0.5F, -3F, 6F, 24F, 6F).texOffs(364, 0).addBox(-3F, 1.5F, -5F, 6F, 20F, 10F).texOffs(416, 218).addBox(-6F, 6F, -4.2F, 12F, 8F, 6F).texOffs(484, 126).addBox(-3F, 3F, -4.2F, 6F, 14F, 6F).texOffs(0, 146).addBox(-3F, 6F, -7.2F, 6F, 8F, 12F), PartPose.offsetAndRotation(6.8F, -22F, 0F, 0F, 0F, 0F));
		left_leg.addOrReplaceChild("left_leg2", CubeListBuilder.create().texOffs(32, 78).addBox(-5F, 1.5F, -3F, 10F, 20F, 6F).texOffs(396, 0).addBox(-3F, -0.5F, -3F, 6F, 24F, 6F).texOffs(420, 0).addBox(-3F, 1.5F, -5F, 6F, 20F, 10F).texOffs(340, 234).addBox(-4F, -4F, -7.6F, 8F, 8F, 4F).texOffs(452, 218).addBox(-6F, 6.8F, -3F, 12F, 8F, 6F).texOffs(36, 146).addBox(-3F, 3.8F, -3F, 6F, 14F, 6F).texOffs(60, 146).addBox(-3F, 6.8F, -6F, 6F, 8F, 12F).texOffs(92, 184).addBox(-6F, 17.6F, -9F, 12F, 4F, 14F).texOffs(96, 146).addBox(-5F, 16.6F, -9F, 10F, 6F, 14F).texOffs(144, 146).addBox(-5F, 17.6F, -10F, 10F, 4F, 16F).texOffs(196, 146).addBox(-6F, 21F, -11F, 12F, 2F, 18F), PartPose.offsetAndRotation(0F, 23F, 0F, 0F, 0F, 0F));
		return LayerDefinition.create(mesh, 512, 512);
	}
}
