package com.elementalweapons.skill;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.Fx;

/**
 * 창(기동전사) 고유 능력
 * - 기동: 창을 들면 이동 속도 +15%, 공격 거리 +1.5칸
 * - 가속 일격: 빠르게 움직이면서 찌를수록 평타 피해 최대 +40%
 * - 돌격 게이지: 달리면 차오름(1.5초에 가득) → 가득 찬 채로 치면 피해 +80%·크게 밀침, 스킬에 쓰면 스킬 피해 +60%
 */
public final class LancerArts {
	private LancerArts() {}

	private static final Identifier SPEED = ElementalWeaponsMod.id("lancer_speed"), REACH = ElementalWeaponsMod.id("lancer_reach");
	private static final class St { Vec3 last; float speed, charge; boolean full; }
	private static final Map<UUID, St> ST = new HashMap<>();
	private static boolean inner;

	public static boolean holdsSpear(LivingEntity p) {
		var it = p.getMainHandItem().getItem();
		return (it instanceof ElementalWeaponItem w && w.type() == WeaponType.SPEAR) || (it instanceof TrainingWeaponItem t && t.type() == WeaponType.SPEAR);
	}

	/** 지금 돌격 게이지 (0~1) */
	public static float charge(ServerPlayer p) { St s = ST.get(p.getUUID()); return s == null ? 0 : s.charge; }

	/** 스킬·마무리 피해 배율: 돌격 게이지를 다 쓰고 최대 1.6배 */
	public static float surge(ServerPlayer p) {
		St s = ST.get(p.getUUID());
		if (s == null || s.charge < 0.2F) return 1F;
		float m = 1F + 0.6F * s.charge;
		s.charge = 0; s.full = false;
		ServerLevel l = (ServerLevel) p.level();
		Fx.burst(l, FxOptions.of(FxOptions.SPARK, 0x7FF0FF, 0.4F, 10), p.position().add(0, 1, 0), 14, 0.5, 0.15);
		return m;
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(LancerArts::tick);
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (inner || blocked || taken <= 0) return;
			if (!(source.getEntity() instanceof ServerPlayer p) || source.getDirectEntity() != p || !holdsSpear(p)) return;
			if (!source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
			St s = ST.get(p.getUUID());
			if (s == null) return;
			ServerLevel l = (ServerLevel) p.level();
			float speedBonus = Math.max(0F, Math.min(1F, (s.speed - 0.12F) / 0.22F)) * 0.4F;
			boolean burst = s.charge >= 0.999F;
			float extra = taken * (speedBonus + (burst ? 0.8F : 0F));
			if (extra > 0.01F) {
				inner = true;
				try { entity.damageCooldownTime = 0; entity.hurtServer(l, l.damageSources().playerAttack(p), extra); } finally { inner = false; }
			}
			if (burst) {
				s.charge = 0; s.full = false;
				Vec3 f = Fx.flatLook(p);
				Fx.launch(entity, f.x * 1.3, 0.35, f.z * 1.3);
				Vec3 c = entity.position().add(0, entity.getBbHeight() * 0.6, 0);
				Fx.at(l, FxOptions.of(FxOptions.SLASH, 0x7FF0FF, 2.2F, 6).facing(p.getYRot() + 90, 0, 0), c);
				Fx.burst(l, FxOptions.of(FxOptions.STAR, 0xBFF8FF, 0.4F, 10), c, 10, 0.4, 0.2);
				Fx.sound(l, c, SoundEvents.TRIDENT_HIT, 1.2F, 0.7F);
				p.sendOverlayMessage(Component.literal("⚡ 돌격 일격!").withStyle(ChatFormatting.AQUA));
			} else if (speedBonus > 0.2F) {
				Fx.burst(l, FxOptions.of(FxOptions.SPARK, 0x9FF4FF, 0.3F, 8), entity.position().add(0, entity.getBbHeight() * 0.6, 0), 4, 0.25, 0.1);
			}
		});
	}

	private static void mod(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, Identifier id, double v) {
		var inst = p.getAttribute(a);
		if (inst == null) return;
		if (v == 0) { if (inst.getModifier(id) != null) inst.removeModifier(id); return; }
		var cur = inst.getModifier(id);
		if (cur != null && cur.amount() == v) return;
		inst.addOrUpdateTransientModifier(new AttributeModifier(id, v, a == Attributes.MOVEMENT_SPEED ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE));
	}

	private static void tick(MinecraftServer server) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			boolean on = holdsSpear(p) && ModGrowth.canUse(p, WeaponType.SPEAR) && p.isAlive() && !p.isSpectator();
			if (server.getTickCount() % 10 == 0) {
				mod(p, Attributes.MOVEMENT_SPEED, SPEED, on ? 0.15 : 0);
				mod(p, Attributes.ENTITY_INTERACTION_RANGE, REACH, on ? 1.5 : 0);
			}
			if (!on) { ST.remove(p.getUUID()); continue; }
			St s = ST.computeIfAbsent(p.getUUID(), k -> new St());
			Vec3 pos = p.position();
			float sp = s.last == null || s.last.distanceToSqr(pos) > 25 ? 0 : (float) Math.sqrt(Math.pow(pos.x - s.last.x, 2) + Math.pow(pos.z - s.last.z, 2));
			s.last = pos;
			s.speed = s.speed * 0.6F + sp * 0.4F;
			boolean running = p.isSprinting() && s.speed > 0.15F;
			s.charge = Math.max(0F, Math.min(1F, s.charge + (running ? 1F / 30F : -1F / 40F)));
			ServerLevel l = (ServerLevel) p.level();
			if (s.charge >= 0.999F && !s.full) {
				s.full = true;
				p.sendOverlayMessage(Component.literal("⚡ 돌격 준비 — 다음 일격이 강해집니다").withStyle(ChatFormatting.AQUA));
				Fx.sound(l, pos, SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.6F, 1.6F);
			}
			if (s.charge < 0.5F) s.full = false;
			if (running && server.getTickCount() % 2 == 0)
				Fx.burst(l, FxOptions.of(FxOptions.SPARK, s.full ? 0x7FF0FF : 0xCFEFFF, 0.25F, 8), pos.add(0, 0.9, 0).subtract(Fx.flatLook(p).scale(0.6)), s.full ? 3 : 1, 0.2, 0.02);
		}
		if (ST.size() > 256) ST.clear();
	}

	public static void forget(UUID id) { ST.remove(id); }
}
