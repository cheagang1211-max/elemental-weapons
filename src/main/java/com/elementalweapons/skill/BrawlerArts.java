package com.elementalweapons.skill;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.ElementEffects;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;

/**
 * 권갑(격투가) 고유 능력과 기술
 * - 투기: 주먹이 맞을 때마다 1씩(최대 10) 쌓이고, 쌓인 만큼 빨라짐. 4초 동안 못 때리면 서서히 식음
 * - 투기 폭발: 스킬을 쓰면 쌓인 투기를 모두 태워 피해 최대 +60%
 * - 4단 연속 공격: 오른 주먹 → 왼 주먹 → 돌려 치기 → 솟구치는 승천권
 */
public final class BrawlerArts {
	private BrawlerArts() {}

	public static final int MAX = 10;
	private static final Identifier SPEED = ElementalWeaponsMod.id("brawler_speed"), HASTE = ElementalWeaponsMod.id("brawler_haste");
	private static final class St { int ki; long last; }
	private static final Map<UUID, St> ST = new HashMap<>();

	public static boolean holds(LivingEntity p) {
		var it = p.getMainHandItem().getItem();
		return (it instanceof ElementalWeaponItem w && w.type() == WeaponType.GAUNTLET) || (it instanceof TrainingWeaponItem t && t.type() == WeaponType.GAUNTLET);
	}
	public static int ki(LivingEntity p) { St s = ST.get(p.getUUID()); return s == null ? 0 : s.ki; }

	public static void gain(ServerPlayer p, int n) {
		St s = ST.computeIfAbsent(p.getUUID(), k -> new St());
		boolean was = s.ki >= MAX;
		s.ki = Math.min(MAX, s.ki + n); s.last = p.level().getGameTime();
		if (!was && s.ki >= MAX) {
			ServerLevel l = (ServerLevel) p.level();
			p.sendOverlayMessage(Component.literal("🔥 투기 최고조 — 다음 스킬이 크게 강해집니다").withStyle(ChatFormatting.GOLD));
			Vfx.ring(l, p.position().add(0, 0.1, 0), 0.5F, 3F, 0, 0.4F, 0xFFB040, 12, true);
			Fx.sound(l, p.position(), SoundEvents.BLAZE_SHOOT, 0.7F, 1.5F);
		}
	}

	/** 스킬 피해 배율: 쌓인 투기를 모두 태움 (최대 1.6배) */
	public static float burn(ServerPlayer p) {
		St s = ST.get(p.getUUID());
		if (s == null || s.ki <= 0) return 1F;
		float m = 1F + 0.06F * s.ki;
		ServerLevel l = (ServerLevel) p.level();
		Fx.burst(l, FxOptions.of(FxOptions.FLAME, 0xFFB040, 0.4F, 12), p.position().add(0, 1, 0), 4 + s.ki * 2, 0.5, 0.12);
		s.ki = 0;
		return m;
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			int t = server.getTickCount();
			if (t % 5 != 0) return;
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				boolean on = holds(p) && ModGrowth.canUse(p, WeaponType.GAUNTLET) && p.isAlive() && !p.isSpectator();
				St s = ST.get(p.getUUID());
				long now = p.level().getGameTime();
				if (s != null && (!on || now - s.last > 80) && t % 10 == 0 && s.ki > 0) s.ki--;
				int k = on && s != null ? s.ki : 0;
				mod(p, Attributes.MOVEMENT_SPEED, SPEED, on ? 0.06 + 0.01 * k : 0);
				mod(p, Attributes.ATTACK_SPEED, HASTE, 0.02 * k);
				if (k >= MAX) Fx.burst((ServerLevel) p.level(), FxOptions.of(FxOptions.FLAME, 0xFFA030, 0.28F, 10).gravity(-0.02F), p.position().add(0, 0.9, 0), 3, 0.35, 0.02);
			}
			if (ST.size() > 256) ST.clear();
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (blocked || taken <= 0) return;
			if (source.getEntity() instanceof ServerPlayer p && source.getDirectEntity() == p && source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK) && holds(p)) gain(p, 1);
		});
	}

	private static void mod(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, Identifier id, double v) {
		var inst = p.getAttribute(a);
		if (inst == null) return;
		if (v == 0) { if (inst.getModifier(id) != null) inst.removeModifier(id); return; }
		var cur = inst.getModifier(id);
		if (cur != null && Math.abs(cur.amount() - v) < 1e-6) return;
		inst.addOrUpdateTransientModifier(new AttributeModifier(id, v, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
	}

	public static void forget(UUID id) { ST.remove(id); }

	// ================================================================ 도움
	private static void hurt(ServerLevel l, ServerPlayer p, LivingEntity e, float d) { Fx.hurt(l, p, e, d); e.damageCooldownTime = 0; }
	private static List<LivingEntity> foes(ServerLevel l, ServerPlayer p, Vec3 c, double r) { List<LivingEntity> f = new java.util.ArrayList<>(Fx.enemies(l, c, r)); f.remove(p); return f; }
	private static Vec3 mid(LivingEntity e) { return e.position().add(0, e.getBbHeight() * 0.55, 0); }
	private static void push(LivingEntity e, Vec3 d, double h, double up) { Fx.launch(e, d.x * h, up, d.z * h); }

	/** 주먹이 꽂힌 자리: 별 모양 섬광 + 앞으로 퍼지는 고리 */
	public static void impact(ServerLevel l, Vec3 at, Vec3 dir, int rgb, float size) {
		float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
		Fx.at(l, FxOptions.of(FxOptions.STAR, 0xFFFFFF, 0.9F * size, 5).grow(1.8F).spin(20F), at);
		Fx.at(l, FxOptions.of(FxOptions.RING, rgb, 0.7F * size, 8).grow(3.2F).facing(yaw, 0, 0), at);
		Fx.burst(l, FxOptions.of(FxOptions.SPARK, rgb, 0.3F * size, 9), at, (int) (7 * size), 0.15, 0.22);
	}

	/** 날아가는 커다란 기 주먹 한 토막 (빛 덩어리 + 꼬리 + 고리) */
	private static void fist(ServerLevel l, Vec3 at, Vec3 dir, int c1, int c2, float s) {
		Vfx.beam(l, at.subtract(dir.scale(2.4 * s)), at.add(dir.scale(0.7 * s)), 1.5F * s, c1, 5, Vfx.TAPER);
		Vfx.beam(l, at.subtract(dir.scale(1.2 * s)), at.add(dir.scale(0.6 * s)), 0.8F * s, 0xFFFFFF, 4, Vfx.DIAMOND);
		Vfx.sun(l, at, 0.7F * s, c2, 4);
	}

	// ================================================================ 4단 연속 공격
	static void step(ServerLevel l, ServerPlayer p, int step, Element el, int rgb, float m) {
		Vec3 look = p.getLookAngle(), flat = Fx.flatLook(p), side = new Vec3(-flat.z, 0, flat.x);
		if (step == 1 || step == 2) {   // 곧은 주먹: 짧은 풍압이 뻗어 나감
			Vec3 a = p.getEyePosition().add(0, -0.35, 0).add(side.scale(step == 1 ? 0.3 : -0.3)), b = a.add(look.scale(3.4));
			Vfx.beam(l, a.add(look.scale(0.6)), b, 0.5F, rgb, 5, Vfx.TAPER);
			impact(l, b.subtract(look.scale(0.6)), look, rgb, 0.8F);
			int n = 0;
			for (LivingEntity e : foes(l, p, a.add(look.scale(2.2)), 1.7)) { hurt(l, p, e, 1.6F * m); n++; }
			if (n > 0) gain(p, 1);
			Fx.sound(l, p.position(), n > 0 ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_NODAMAGE, 0.9F, step == 1 ? 1.25F : 1.4F);
		} else {   // 돌려 치기: 옆으로 크게 휘둘러 둘레를 침
			Vec3 c = p.position().add(0, 1.1, 0);
			Vfx.slash(l, c.add(flat.scale(0.6)), p.getYRot(), 6, 100, -210, 2.6F, rgb, 7, 0);
			int n = 0;
			for (LivingEntity e : foes(l, p, c.add(flat.scale(1.2)), 2.8)) { hurt(l, p, e, 2.4F * m); push(e, side, 0.45, 0.2); impact(l, mid(e), flat, rgb, 0.7F); n++; }
			if (n > 0) gain(p, 1);
			Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 0.95F);
		}
	}

	/** 마무리: 승천권 — 몸을 낮췄다 솟구치며 앞의 적을 하늘로 쳐올림 */
	static void rising(ServerLevel l, ServerPlayer p, Element el, int rgb, float m) {
		Vec3 flat = Fx.flatLook(p), c = p.position().add(flat.scale(1.4));
		int c2 = el == null ? 0xFFFFFF : ElementFx.color2(el);
		Skills.launchSelf(p, new Vec3(flat.x * 0.25, 0.62, flat.z * 0.25));
		Skills.noFall(l, p, 50);
		Vfx.beam(l, c.add(0, 0.1, 0), c.add(0, 6.5, 0), 1.6F, rgb, 12, Vfx.TAPER | Vfx.GROW);
		Vfx.beam(l, c.add(0, 0.1, 0), c.add(0, 5.5, 0), 0.6F, 0xFFFFFF, 10, Vfx.TAPER | Vfx.GROW);
		Vfx.ribbon(l, c, 1.2F, 4.5F, 0.4F, c2, 14, p.tickCount);
		Vfx.ring(l, c.add(0, 0.15, 0), 0.6F, 3.8F, 0, 0.5F, rgb, 12, true);
		for (LivingEntity e : foes(l, p, c.add(0, 0.8, 0), 2.9)) { hurt(l, p, e, 6.5F * m); Fx.launch(e, flat.x * 0.15, 0.85, flat.z * 0.15); impact(l, mid(e), new Vec3(0, 1, 0), rgb, 1.2F); }
		CombatFxNet.shake(l, c, 14, 0.35F);
		Fx.sound(l, c, SoundEvents.MACE_SMASH_AIR, 1F, 1.1F);
		Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.1F, 0.8F);
	}

	// ================================================================ Z · X · C
	static void skill(ServerLevel l, ServerPlayer p, Element el, int s, float m0) {
		final float m = m0 * burn(p);
		final int c1 = ElementFx.color(el), c2 = ElementFx.color2(el);
		final Vec3 f = Fx.flatLook(p), look = p.getLookAngle();
		if (s == 0) {   // 순보 붕권: 한걸음에 파고들어 배를 꿰뚫는 주먹 → 맞은 적은 날아가고, 벽에 부딪히면 한 번 더 아픔
			Skills.launchSelf(p, new Vec3(f.x * 2.1, 0.12, f.z * 2.1));
			p.setInvulnerableTime(8);
			Set<LivingEntity> once = new HashSet<>();
			Fx.sound(l, p.position(), SoundEvents.BREEZE_WIND_CHARGE_BURST, 1F, 1.3F);
			Skills.run(l, p, a -> {
				Vec3 c = p.position().add(0, 1, 0);
				if (a % 2 == 0) fist(l, c.add(f), f, c1, c2, 0.8F);
				for (LivingEntity e : foes(l, p, c.add(f.scale(0.9)), 2.1)) if (once.add(e)) {
					hurt(l, p, e, 12 * m); push(e, f, 1.9, 0.32); ElementEffects.strike(el, l, p, e.position());
					impact(l, mid(e), f, c1, 1.6F);
					for (int k = 1; k <= 3; k++) Fx.at(l, FxOptions.of(FxOptions.RING, k == 2 ? 0xFFFFFF : c1, 0.5F + k * 0.25F, 9).grow(2.6F).facing(p.getYRot(), 0, 0), mid(e).add(f.scale(k * 0.8)));
					Fx.sound(l, e.position(), SoundEvents.MACE_SMASH_GROUND, 1F, 1.3F);
					CombatFxNet.shake(l, e.position(), 12, 0.5F);
					Skills.run(l, p, b -> {
						if (!e.isAlive()) return true;
						if (b > 2 && e.horizontalCollision) { hurt(l, p, e, 8 * m); ElementFx.impact(l, el, e.position(), 1.6); Fx.sound(l, e.position(), SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 1.4F); return true; }
						return b >= 16;
					});
				}
				if (!once.isEmpty() && a > 1) { p.setDeltaMovement(p.getDeltaMovement().scale(0.2)); p.syncVelocity = true; return true; }
				return a >= 8;
			});
		} else if (s == 1) {   // 백열권: 눈에 안 보이는 속도로 앞을 두들김 → 마지막 두 주먹 내지르기
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 1, false, false));
			Skills.run(l, p, a -> {
				Vec3 fl = Fx.flatLook(p), lk = p.getLookAngle(), sd = new Vec3(-fl.z, 0, fl.x), eye = p.getEyePosition().add(0, -0.4, 0);
				if (a < 26) {
					for (int k = 0; k < 2; k++) {
						Vec3 off = sd.scale((l.getRandom().nextDouble() - 0.5) * 2.2).add(0, (l.getRandom().nextDouble() - 0.5) * 1.5, 0);
						Vec3 a0 = eye.add(lk.scale(0.9)).add(off.scale(0.5)), b0 = eye.add(lk.scale(3.6)).add(off);
						Vfx.beam(l, a0, b0, 0.55F, (a + k) % 3 == 0 ? 0xFFFFFF : c1, 4, Vfx.TAPER);
						if (k == 0) Fx.at(l, FxOptions.of(FxOptions.RING, c2, 0.5F, 6).grow(2.4F).facing(p.getYRot(), 0, 0), b0);
					}
					if (a % 2 == 0) {
						for (LivingEntity e : foes(l, p, eye.add(lk.scale(2.2)), 2.4)) { hurt(l, p, e, 1.9F * m); e.setDeltaMovement(e.getDeltaMovement().scale(0.15)); e.needsSync = true; }
						Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_STRONG, 0.8F, 1.3F + (a % 6) * 0.08F);
					}
					return false;
				}
				if (a == 30) {
					Vec3 at = eye.add(lk.scale(3));
					fist(l, at, lk, c1, c2, 1.8F);
					Vfx.ring(l, at, 0.8F, 4F, 0.6F, 0, c1, 12, false);
					for (LivingEntity e : foes(l, p, at, 3.4)) { hurt(l, p, e, 11 * m); push(e, fl, 1.7, 0.45); ElementEffects.strike(el, l, p, e.position()); impact(l, mid(e), fl, c1, 1.5F); }
					CombatFxNet.shake(l, at, 16, 0.7F);
					Fx.sound(l, at, SoundEvents.GENERIC_EXPLODE.value(), 1F, 1.3F);
					return true;
				}
				return false;
			});
		} else {   // 유성각: 하늘로 뛰어올라 바라보는 땅으로 유성처럼 내리꽂힘
			Skills.launchSelf(p, new Vec3(f.x * 0.35, 1.35, f.z * 0.35));
			Skills.noFall(l, p, 90);
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 2, false, false));
			for (LivingEntity e : foes(l, p, p.position().add(f.scale(1.5)), 3.4)) { Fx.launch(e, f.x * 0.2, 1.0, f.z * 0.2); hurt(l, p, e, 5 * m); }
			Vfx.beam(l, p.position(), p.position().add(0, 8, 0), 1.2F, c1, 12, Vfx.TAPER | Vfx.GROW);
			Fx.sound(l, p.position(), SoundEvents.MACE_SMASH_AIR, 1.2F, 0.8F);
			Skills.run(l, p, a -> {
				if (a == 13) {
					Vec3 fl = Fx.flatLook(p);
					Skills.launchSelf(p, new Vec3(fl.x * 1.1, -2.6, fl.z * 1.1));
					Fx.sound(l, p.position(), SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.3F, 0.6F);
				}
				if (a > 13) {
					Vec3 c = p.position().add(0, 0.8, 0);
					Vfx.beam(l, c.add(0, 5, 0).subtract(Fx.flatLook(p).scale(1.6)), c, 2.0F, a % 2 == 0 ? c1 : c2, 6, Vfx.TAPER);
				}
				if (a > 14 && (p.onGround() || a >= 40)) {
					Vec3 g = p.position();
					ElementFx.impact(l, el, g, 4);
					Vfx.ring(l, g.add(0, 0.2, 0), 1F, 9F, 0, 1.0F, c1, 18, true);
					Vfx.ring(l, g.add(0, 0.4, 0), 1F, 6.5F, 1.4F, 0, c2, 16, false);
					Vfx.rocks(l, g, 5F, 14, 34);
					for (int k = 0; k < 8; k++) { double an = k * Math.PI / 4; Vec3 d = new Vec3(Math.cos(an), 0, Math.sin(an)); Vfx.beam(l, g.add(d).add(0, 0.1, 0), g.add(d.scale(6)).add(0, 0.1, 0), 0.5F, c1, 26, Vfx.TAPER | Vfx.GROW); }
					for (LivingEntity e : foes(l, p, g, 6.5)) { hurt(l, p, e, 24 * m); Vec3 d = e.position().subtract(g).multiply(1, 0, 1); d = d.lengthSqr() < 0.01 ? f : d.normalize(); push(e, d, 0.7, 0.75); ElementEffects.strike(el, l, p, e.position()); }
					CombatFxNet.shake(l, g, 26, 1.3F);
					Fx.sound(l, g, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6F, 0.8F);
					Fx.sound(l, g, SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.7F);
					return true;
				}
				return a >= 60;
			});
		}
	}

	// ================================================================ 전직 기술 (V)
	static boolean job(ServerLevel l, ServerPlayer p, int branch, boolean awake, Element el, float m0) {
		final float m = m0 * burn(p);
		final int c1 = ElementFx.color(el), c2 = ElementFx.color2(el);
		final Vec3 f = Fx.flatLook(p), pos = p.position();
		if (branch == 1) {   // 권성: 천지붕쇄 — 등 뒤에 떠오른 거대한 기의 주먹들이 앞쪽 땅을 차례로 내려찍음 (각성: 다섯 번, 마지막은 두 배)
			int n = awake ? 5 : 3;
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 20 + n * 10, 2, false, false));
			Vfx.circle(l, pos.add(0, 0.05, 0), 3.4F, c1, 20 + n * 10, false);
			Fx.sound(l, pos, SoundEvents.BEACON_ACTIVATE, 1.2F, 0.7F);
			Skills.run(l, p, a -> {
				int k = (a - 10) / 10;
				if (a >= 10 && k < n) {
					double d = 4 + k * 2.6; boolean last = k == n - 1;
					Vec3 aim = pos.add(f.scale(d));
					Vec3 g0 = com.elementalweapons.boss.BossFx.groundNear(l, aim.x, aim.z, pos.y, 8);
					Vec3 g = g0 == null ? aim : g0;
					float sz = last ? 2.0F : 1.2F;
					int q = (a - 10) % 10;
					if (q == 0) { Vfx.circle(l, g.add(0, 0.06, 0), 2.4F * sz, c1, 12, false); Vfx.sun(l, g.add(0, 11, 0), 1.6F * sz, c2, 8); }
					if (q >= 2 && q <= 6) { Vec3 at = g.add(0, 11 - (q - 2) * 2.6, 0); fist(l, at, new Vec3(0, -1, 0), c1, c2, 1.8F * sz); }
					if (q == 7) {
						float r = 3.4F * sz;
						ElementFx.impact(l, el, g, Math.min(4, r));
						Vfx.ring(l, g.add(0, 0.2, 0), 0.8F, r * 1.6F, 0, 0.9F, c1, 14, true);
						Vfx.rocks(l, g, r * 0.8F, 8, 26);
						for (LivingEntity e : foes(l, p, g, r)) { hurt(l, p, e, (last ? 26 : 13) * m); Fx.launch(e, f.x * 0.25, 0.6, f.z * 0.25); ElementEffects.strike(el, l, p, e.position()); }
						CombatFxNet.shake(l, g, 24, last ? 1.4F : 0.7F);
						Fx.sound(l, g, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.3F, last ? 0.6F : 0.9F);
					}
				}
				return a >= 12 + n * 10;
			});
		} else {   // 무영객: 무영난무 — 그림자처럼 적들 사이를 옮겨 다니며 때림 → 한 박자 뒤 맞은 자리가 모두 터짐 (각성: 열두 번 + 큰 십자 충격)
			int n = awake ? 12 : 7;
			List<LivingEntity> ts = foes(l, p, pos, 13);
			if (ts.isEmpty()) { p.sendOverlayMessage(Component.literal("가까이에 적이 없습니다").withStyle(ChatFormatting.GRAY)); return false; }
			ts.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(p)));
			List<Vec3> marks = new java.util.ArrayList<>();
			p.setInvulnerableTime(n * 3 + 14);
			Skills.run(l, p, a -> {
				if (a < n * 3) {
					if (a % 3 != 0) return false;
					LivingEntity e = null;
					for (int k = 0; k < ts.size() && e == null; k++) { LivingEntity x = ts.get((a / 3 + k) % ts.size()); if (x.isAlive()) e = x; }
					if (e == null) { a = n * 3; return true; }
					double an = l.getRandom().nextDouble() * Math.PI * 2;
					Vec3 from = p.position().add(0, 1, 0), to = e.position().add(Math.cos(an) * (1.2 + e.getBbWidth() * 0.5), 0.1, Math.sin(an) * (1.2 + e.getBbWidth() * 0.5));
					if (Skills.standable(l, net.minecraft.core.BlockPos.containing(to))) {
						Vec3 d = e.position().subtract(to);
						p.teleportTo(l, to.x, to.y, to.z, java.util.Set.of(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 5F, false);
						p.resetFallDistance();
					}
					Vfx.beam(l, from, to.add(0, 1, 0), 0.8F, c1, 8, Vfx.DIAMOND);
					Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0x2A2030, 0.6F, 14).grow(1.4F), from, 4, 0.3, 0.02);
					hurt(l, p, e, 7 * m); impact(l, mid(e), e.position().subtract(p.position()).normalize(), c1, 1.2F);
					e.setDeltaMovement(Vec3.ZERO); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 5));
					marks.add(mid(e));
					Fx.sound(l, to, SoundEvents.PLAYER_ATTACK_CRIT, 0.9F, 1.1F + (a % 9) * 0.05F);
					return false;
				}
				if (a == n * 3 + 8) {
					for (Vec3 q : marks) {
						ElementFx.impact(l, el, q, 1.6); Vfx.slashCage(l, q, 1.6F, 3, 3, c1, 8);
						for (LivingEntity e : foes(l, p, q, 2.2)) hurt(l, p, e, 2.6F * m);
					}
					if (awake) for (LivingEntity e : foes(l, p, p.position(), 9)) { hurt(l, p, e, 16 * m); Fx.launch(e, 0, 0.8, 0); ElementEffects.strike(el, l, p, e.position()); }
					if (awake) for (int k = 0; k < 4; k++) { double an = k * Math.PI / 2 + Math.toRadians(p.getYRot()); Vec3 d = new Vec3(Math.cos(an), 0, Math.sin(an)); Vfx.beam(l, p.position().add(0, 1, 0), p.position().add(0, 1, 0).add(d.scale(9)), 2F, c1, 14, Vfx.TAPER | Vfx.GROW); }
					CombatFxNet.shake(l, p.position(), 22, 1F);
					Fx.sound(l, p.position(), SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 1F);
					return true;
				}
				return a > n * 3 + 10;
			});
		}
		return true;
	}

	/** 나무 권갑 우클릭: 짧게 파고드는 밀어치기 */
	public static void wooden(ServerLevel l, ServerPlayer p) {
		Vec3 f = Fx.flatLook(p);
		Skills.launchSelf(p, new Vec3(f.x * 0.9, 0.1, f.z * 0.9));
		Vec3 at = p.position().add(f.scale(1.8)).add(0, 1.1, 0);
		impact(l, at, f, 0xFFF2DA, 1.2F);
		for (LivingEntity e : foes(l, p, at, 2.2)) { Fx.hurt(l, p, e, 5F); push(e, f, 1.0, 0.25); }
		Fx.sound(l, at, SoundEvents.PLAYER_ATTACK_STRONG, 1F, 0.8F);
	}

	// ================================================================ 속성 우클릭 기술 7가지
	public static void element(ServerLevel l, ServerPlayer p, Element el, float m) {
		final int c1 = ElementFx.color(el), c2 = ElementFx.color2(el);
		final Vec3 f = Fx.flatLook(p), look = p.getLookAngle(), pos = p.position(), eye = p.getEyePosition().add(0, -0.4, 0), side = new Vec3(-f.z, 0, f.x);
		final Set<LivingEntity> once = new HashSet<>();
		switch (el) {
			case ELECTRIC -> {   // 뇌진권: 땅에 주먹을 박으면 번개가 앞으로 세 갈래로 기어가 닿은 적을 잇따라 감전
				impact(l, pos.add(f).add(0, 0.3, 0), new Vec3(0, 1, 0), c1, 1.6F);
				Fx.sound(l, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, 1F, 1.6F);
				Vec3[] prev = {pos, pos, pos};
				Skills.run(l, p, a -> {
					for (int k = 0; k < 3; k++) {
						double an = (k - 1) * 0.42, ca = Math.cos(an), sa = Math.sin(an);
						Vec3 d = new Vec3(f.x * ca - f.z * sa, 0, f.x * sa + f.z * ca);
						Vec3 q = pos.add(d.scale(1.5 + a * 1.1)).add(side.scale((a % 2 == 0 ? 0.5 : -0.5))).add(0, 0.25, 0);
						Vfx.beam(l, prev[k], q, 0.35F, a % 2 == 0 ? c1 : 0xFFFFFF, 9, Vfx.DIAMOND); prev[k] = q;
						for (LivingEntity e : foes(l, p, q, 1.9)) if (once.add(e)) { hurt(l, p, e, 11 * m); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 5)); Vfx.beam(l, e.position().add(0, 9, 0), e.position(), 0.5F, c1, 7, Vfx.DIAMOND); }
					}
					return a >= 10;
				});
			}
			case FIRE -> {   // 폭염권: 불타는 큰 주먹을 날려 첫 적(또는 벽)에서 폭발
				Vec3[] at = {eye.add(look)};
				Fx.sound(l, pos, SoundEvents.BLAZE_SHOOT, 1.2F, 0.7F);
				Skills.run(l, p, a -> {
					at[0] = at[0].add(look.scale(1.25));
					fist(l, at[0], look, c1, c2, 1.2F);
					Fx.burst(l, FxOptions.of(FxOptions.FLAME, c1, 0.6F, 14), at[0], 4, 0.4, 0.03);
					boolean wall = !l.getBlockState(net.minecraft.core.BlockPos.containing(at[0])).getCollisionShape(l, net.minecraft.core.BlockPos.containing(at[0])).isEmpty();
					if (wall || !foes(l, p, at[0], 1.7).isEmpty() || a >= 14) {
						ElementFx.impact(l, el, at[0], 3.2);
						for (LivingEntity e : foes(l, p, at[0], 4)) { hurt(l, p, e, 14 * m); e.igniteForSeconds(5); push(e, look, 0.5, 0.4); }
						Fx.sound(l, at[0], SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 1.1F); CombatFxNet.shake(l, at[0], 14, 0.6F);
						return true;
					}
					return false;
				});
			}
			case WATER -> {   // 파도밀치기: 두 손바닥으로 물결 벽을 밀어 보내 적을 통째로 떠밀고 둔하게
				Fx.sound(l, pos, SoundEvents.GENERIC_SPLASH, 1.4F, 0.8F);
				Vfx.wave(l, pos.add(f), pos.add(f.scale(13)), 5F, c1, 18);
				Skills.run(l, p, a -> {
					Vec3 q = pos.add(f.scale(1.5 + a * 0.75)).add(0, 0.9, 0);
					Fx.burst(l, FxOptions.of(FxOptions.DROP, c2, 0.3F, 14).gravity(0.04F), q, 8, 1.6, 0.12);
					for (LivingEntity e : foes(l, p, q, 2.7)) { if (once.add(e)) { hurt(l, p, e, 11 * m); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 2)); } push(e, f, 0.75, 0.14); }
					return a >= 15;
				});
			}
			case GRASS -> {   // 대지울림: 발을 굴러 둘레에 뿌리가 솟구쳐 묶고, 맞은 수만큼 체력을 돌려받음
				Vfx.ring(l, pos.add(0, 0.15, 0), 1F, 7F, 0, 0.7F, c1, 16, true);
				Vfx.flower(l, pos.add(0, 0.2, 0), 2.6F, c2, 26, 0);
				Fx.sound(l, pos, SoundEvents.ROOTED_DIRT_BREAK, 1.5F, 0.6F);
				Skills.run(l, p, a -> {
					if (a % 3 == 0 && a < 12) {
						double r = 2 + a * 0.45;
						for (int k = 0; k < 8 + a; k++) { double an = k * Math.PI * 2 / (8 + a) + a; Vec3 b = pos.add(Math.cos(an) * r, 0, Math.sin(an) * r); Vfx.beam(l, b, b.add(Math.cos(an) * 0.4, 1.8, Math.sin(an) * 0.4), 0.45F, k % 2 == 0 ? c1 : 0x7A5230, 24, Vfx.TAPER | Vfx.GROW); }
						for (LivingEntity e : foes(l, p, pos, r + 1.4)) if (once.add(e)) { hurt(l, p, e, 10 * m); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 6)); e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1)); if (once.size() <= 5) p.heal(p.getMaxHealth() * 0.02F); }
					}
					return a >= 12;
				});
			}
			case WIND -> {   // 선풍각: 떠올라 팽이처럼 돌며 앞으로 나아가 휘말린 적을 띄움
				Skills.launchSelf(p, new Vec3(f.x * 0.9, 0.42, f.z * 0.9)); Skills.noFall(l, p, 60);
				Skills.run(l, p, a -> {
					Vec3 c = p.position().add(0, 0.9, 0);
					Vfx.slash(l, c, p.getYRot() + a * 50, 4, 0, 200, 2.9F, a % 2 == 0 ? c1 : 0xFFFFFF, 6, 0);
					if (a < 14) { Vec3 v = p.getDeltaMovement(); Vec3 fl = Fx.flatLook(p); p.setDeltaMovement(fl.x * 0.62, Math.max(v.y, 0.0), fl.z * 0.62); p.syncVelocity = true; }
					if (a % 3 == 0) { for (LivingEntity e : foes(l, p, c, 3.2)) { hurt(l, p, e, 3.4F * m); Vec3 d = c.subtract(e.position()); Fx.launch(e, d.x * 0.12, 0.32, d.z * 0.12); } Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.4F); }
					return a >= 18;
				});
			}
			case DARK -> {   // 흑영연타: 그림자 분신 넷이 앞의 적을 에워싸고 잇따라 때리고 기운을 빨아옴
				Vec3 end = pos.add(f.scale(5));
				var ts = foes(l, p, end, 6);
				Vec3 c = ts.isEmpty() ? end : ts.get(0).position();
				Fx.sound(l, pos, SoundEvents.WARDEN_HEARTBEAT, 1.4F, 1.4F);
				Skills.run(l, p, a -> {
					if (a % 4 == 0 && a < 16) {
						double an = a / 4 * Math.PI / 2 + 0.6; Vec3 s0 = c.add(Math.cos(an) * 3.4, 1, Math.sin(an) * 3.4), s1 = c.add(0, 1, 0);
						Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0x180A24, 0.9F, 18).grow(1.5F), s0, 9, 0.35, 0.02);
						Vfx.beam(l, s0, s1.add(s1.subtract(s0).scale(0.5)), 1.1F, c1, 9, Vfx.TAPER | Vfx.DARK);
						int n = 0;
						for (LivingEntity e : foes(l, p, c, 3)) { hurt(l, p, e, 4.4F * m); e.addEffect(new MobEffectInstance(MobEffects.WITHER, 50, 0)); impact(l, mid(e), s1.subtract(s0).normalize(), c1, 1F); n++; }
						if (n > 0) p.heal(Math.min(3, n));
						Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_STRONG, 1F, 0.7F);
					}
					return a >= 16;
				});
			}
			case LIGHT -> {   // 광명권: 주먹에 모은 빛을 터뜨려 부채꼴로 퍼지는 빛살 다섯 줄기 → 곁의 아군 회복
				Vfx.sun(l, eye.add(f.scale(1.2)), 1.4F, 0xFFFFFF, 8);
				Fx.sound(l, pos, SoundEvents.BEACON_POWER_SELECT, 1.2F, 1.5F);
				for (int k = -2; k <= 2; k++) {
					double an = k * 0.26; Vec3 d = new Vec3(f.x * Math.cos(an) - f.z * Math.sin(an), look.y * 0.6, f.x * Math.sin(an) + f.z * Math.cos(an));
					Vfx.beam(l, eye.add(d), eye.add(d.scale(11)), 0.9F, k % 2 == 0 ? c1 : 0xFFFFFF, 14, Vfx.TAPER | Vfx.GROW);
					for (int q = 1; q <= 6; q++) for (LivingEntity e : foes(l, p, eye.add(d.scale(q * 1.8)), 1.5)) if (once.add(e)) { hurt(l, p, e, 13 * m); e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0)); push(e, d, 0.6, 0.3); }
				}
				for (var ally : l.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, p.getBoundingBox().inflate(6))) Fx.supportHeal(p, ally, 0.05F);
			}
		}
	}
}
