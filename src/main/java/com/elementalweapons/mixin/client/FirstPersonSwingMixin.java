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

	/** 권갑: 무기만 떠 있지 않게, 두 팔과 두 주먹을 직접 그림 */
	@Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true, require = 0)
	private void elementalweapons$arms(net.minecraft.client.renderer.state.level.PlayerRenderState ps, net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState hs, float a, float b,
			net.minecraft.world.InteractionHand hand, float attack, net.minecraft.world.item.ItemStack stack, float drop, PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector c, int light, CallbackInfo ci) {
		var p = Minecraft.getInstance().player;
		if (p == null || hs.isScoping) return;
		boolean main = hand == net.minecraft.world.InteractionHand.MAIN_HAND;
		if (main && com.elementalweapons.client.anim.FirstPersonArms.is(stack, WeaponType.GAUNTLET)) {
			com.elementalweapons.client.anim.FirstPersonArms.gauntlets(ps.avatarRenderState, stack, drop, elementalweapons$partial(), pose, c, light);
			ci.cancel();
		} else if (main && com.elementalweapons.client.anim.FirstPersonArms.is(stack, WeaponType.GUN)) {
			com.elementalweapons.client.anim.FirstPersonArms.gun(ps.avatarRenderState, stack, drop, elementalweapons$partial(), pose, c, light);
			ci.cancel();
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private static float elementalweapons$partial() { return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false); }
}
