package com.elementalweapons.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.elementalweapons.client.anim.SwingTracker;
import com.elementalweapons.client.anim.WeaponPoses;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;

/** 1인칭 무기 공격 동작: 바닐라 칼 휘두르기 대신 무기·콤보·속성마다 다른 손 동작 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonSwingMixin {
	@Inject(method = "swingArm", at = @At("HEAD"), cancellable = true, require = 0)
	private void elementalweapons$swing(float attack, PoseStack pose, int invert, HumanoidArm arm, CallbackInfo ci) {
		var mc = Minecraft.getInstance();
		var p = mc.player;
		if (p == null || arm != p.getMainArm()) return;
		var item = p.getMainHandItem().getItem();
		WeaponType type; Element el = null;
		if (item instanceof ElementalWeaponItem w) { type = w.type(); el = w.element(); }
		else if (item instanceof TrainingWeaponItem w) type = w.type();
		else return;
		float[] f = WeaponPoses.firstPerson(type, el, SwingTracker.step(p), attack, arm == HumanoidArm.RIGHT);
		if (f == null) return;
		pose.translate(f[0], f[1], f[2]);
		pose.rotateDegrees(Axis.YP, f[4]);
		pose.rotateDegrees(Axis.XP, f[3]);
		pose.rotateDegrees(Axis.ZP, f[5]);
		ci.cancel();
	}

	// ---- 권갑: 왼손 주먹도 함께 보여 줌 (오른손 그리기에 이어서 같은 모양을 왼쪽에)
	@org.spongepowered.asm.mixin.Unique private org.joml.Matrix4f elementalweapons$base;
	@org.spongepowered.asm.mixin.Unique private org.joml.Matrix3f elementalweapons$baseN;

	@Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0)
	private void elementalweapons$keepPose(net.minecraft.client.renderer.state.level.PlayerRenderState ps, net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState hs, float a, float b,
			net.minecraft.world.InteractionHand hand, float attack, net.minecraft.world.item.ItemStack stack, float drop, PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector c, int light, CallbackInfo ci) {
		if (hand != net.minecraft.world.InteractionHand.MAIN_HAND || !elementalweapons$gauntlet(stack)) { elementalweapons$base = null; return; }
		elementalweapons$base = new org.joml.Matrix4f(pose.last().pose());
		elementalweapons$baseN = new org.joml.Matrix3f(pose.last().normal());
	}

	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "submitArmWithItem", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"), require = 0)
	private void elementalweapons$secondFist(net.minecraft.client.renderer.item.ItemStackRenderState item, PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector c, int light, int overlay, int outline,
			com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> op,
			@com.llamalad7.mixinextras.sugar.Local(argsOnly = true, ordinal = 2) float attack, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true, ordinal = 3) float drop) {
		op.call(item, pose, c, light, overlay, outline);
		var p = Minecraft.getInstance().player;
		if (elementalweapons$base == null || p == null) return;
		boolean mainRight = p.getMainArm() == HumanoidArm.RIGHT;
		int inv = mainRight ? -1 : 1, st = SwingTracker.step(p);
		pose.pushPose();
		pose.last().pose().set(elementalweapons$base); pose.last().normal().set(elementalweapons$baseN);
		pose.translate(inv * 0.56F, -0.52F + drop * -0.6F, -0.72F);
		float[] f = WeaponPoses.firstPerson(WeaponType.GAUNTLET, null, st == 1 ? 2 : st == 2 ? 1 : st, attack, !mainRight);
		if (f != null) {
			pose.translate(f[0], f[1], f[2]);
			pose.rotateDegrees(Axis.YP, f[4]); pose.rotateDegrees(Axis.XP, f[3]); pose.rotateDegrees(Axis.ZP, f[5]);
		}
		op.call(item, pose, c, light, overlay, outline);
		pose.popPose();
		elementalweapons$base = null;
	}

	@org.spongepowered.asm.mixin.Unique
	private static boolean elementalweapons$gauntlet(net.minecraft.world.item.ItemStack st) {
		return st.getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.GAUNTLET || st.getItem() instanceof TrainingWeaponItem t && t.type() == WeaponType.GAUNTLET;
	}
}
