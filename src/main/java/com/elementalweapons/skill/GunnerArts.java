package com.elementalweapons.skill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.ElementEffects;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;

/**
 * 마총(총사) 고유 능력과 기술
 * - 마력 탄창 6발: 좌클릭마다 한 발. 여섯 번째 '마지막 한 발'은 2.5배로 터지고, 그 뒤 1.1초 동안 저절로 장전
 * - 원거리 명중: 멀리 있는 적일수록 최대 +30%
 * - 스킬 '전술 구르기'는 바로 장전
 */
public final class GunnerArts {
	private GunnerArts() {}

	public static final int MAG = 6, RELOAD = 22, GAP = 7;
	private static final class St { int left = MAG; long ready, last; boolean reloading; }
	private static final Map<UUID, St> ST = new HashMap<>();

	public static boolean holds(LivingEntity p) {
		var it = p.getMainHandItem().getItem();
		return (it instanceof ElementalWeaponItem w && w.type() == WeaponType.GUN) || (it instanceof TrainingWeaponItem t && t.type() == WeaponType.GUN);
	}
	public static int bullets(LivingEntity p) { St s = ST.get(p.getUUID()); return s == null ? MAG : s.left; }
	public static void forget(UUID id) { ST.remove(id); }

	private static void show(ServerPlayer p, St s) {
		StringBuilder b = new StringBuilder("🔫 ");
		for (int i = 0; i < MAG; i++) b.append(i < s.left ? "●" : "○");
		p.sendOverlayMessage(Component.literal(b.toString()).withStyle(s.left == 1 ? ChatFormatting.GOLD : ChatFormatting.WHITE));
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				St s = ST.get(p.getUUID());
				if (s == null) continue;
				long now = p.level().getGameTime();
				if (s.reloading && now >= s.ready) { s.left = MAG; s.reloading = false; if (holds(p)) { show(p, s); Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.CROSSBOW_LOADING_END.value(), 0.9F, 1.3F); } }
				else if (!s.reloading && s.left < MAG && now - s.last > 60) reload(p, s, now);   // 3초 쉬면 알아서 채움
			}
			if (ST.size() > 256) ST.clear();
		});
	}

	private static void reload(ServerPlayer p, St s, long now) {
		s.reloading = true; s.ready = now + RELOAD;
		if (!holds(p)) return;
		p.sendOverlayMessage(Component.literal("🔄 장전 중…").withStyle(ChatFormatting.GRAY));
		Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.CROSSBOW_LOADING_START.value(), 0.8F, 1.4F);
	}

	/** 바로 장전 */
	public static void fill(ServerPlayer p) { St s = ST.computeIfAbsent(p.getUUID(), k -> new St()); s.left = MAG; s.reloading = false; show(p, s); }

	/** 방아쇠: 쏠 수 있으면 남은 탄 수(쏘기 전), 아니면 0 */
	static int trigger(ServerPlayer p) {
		St s = ST.computeIfAbsent(p.getUUID(), k -> new St());
		long now = p.level().getGameTime();
		if (s.reloading || now - s.last < GAP) return 0;
		int n = s.left--;
		s.last = now;
		if (s.left <= 0) { s.reloading = true; s.ready = now + RELOAD; }
		show(p, s);
		if (s.left <= 0) Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 0.8F, 1.2F);
		return n;
	}

	// ================================================================ 도움
	private static void hurt(ServerLevel l, ServerPlayer p, LivingEntity e, float d) { Fx.hurt(l, p, e, d); e.damageCooldownTime = 0; }
	private static List<LivingEntity> foes(ServerLevel l, ServerPlayer p, Vec3 c, double r) { List<LivingEntity> f = new ArrayList<>(Fx.enemies(l, c, r)); f.remove(p); return f; }
	private static Vec3 mid(LivingEntity e) { return e.position().add(0, e.getBbHeight() * 0.55, 0); }
	/** 총구 자리 (오른손 앞) */
	public static Vec3 muzzle(net.minecraft.world.entity.player.Player p, int hand) {
		Vec3 k = p.getLookAngle(), f = Fx.flatLook(p), side = new Vec3(-f.z, 0, f.x);
		return p.getEyePosition().add(0, -0.28, 0).add(side.scale(0.34 * hand)).add(k.scale(1.1));
	}

	/** 곧게 나가는 탄: 맞은 적(들)과 끝점. pierce 면 끝까지 꿰뚫음 */
	private static Vec3 trace(ServerLevel l, ServerPlayer p, Vec3 from, Vec3 dir, double range, double w, boolean pierce, List<LivingEntity> out) {
		HitResult b = l.clip(new ClipContext(from, from.add(dir.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		double max = b.getType() == HitResult.Type.MISS ? range : b.getLocation().distanceTo(from);
		Vec3 end = from.add(dir.scale(max));
		record H(LivingEntity e, double d) {}
		List<H> hs = new ArrayList<>();
		for (LivingEntity e : foes(l, p, from.add(dir.scale(max / 2)), max / 2 + 3)) {
			Vec3 c = mid(e).subtract(from);
			double t = Math.max(0, Math.min(max, c.dot(dir)));
			double off = c.subtract(dir.scale(t)).length();
			if (off < w + Math.max(e.getBbWidth(), e.getBbHeight() * 0.8) * 0.5) hs.add(new H(e, t));
		}
		hs.sort(java.util.Comparator.comparingDouble(H::d));
		for (H h : hs) { out.add(h.e); if (!pierce) return from.add(dir.scale(h.d)); }
		return end;
	}

	/** 총구 불빛 + 고리 */
	private static void flash(ServerLevel l, Vec3 at, Vec3 dir, int c1, float s) {
		float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
		Fx.at(l, FxOptions.of(FxOptions.STAR, 0xFFFFFF, 0.55F * s, 3).grow(1.6F), at);
		Fx.at(l, FxOptions.of(FxOptions.RING, c1, 0.3F * s, 6).grow(3F).facing(yaw, 0, 0), at.add(dir.scale(0.3)));
		Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0xD8D8E0, 0.25F * s, 12).grow(1.6F), at, 2, 0.05, 0.02);
	}
	private static void tracer(ServerLevel l, Vec3 a, Vec3 b, int c, float w) {
		Vfx.beam(l, a, b, w, c, 5, Vfx.TAPER);
		Vfx.beam(l, a, b, w * 0.4F, 0xFFFFFF, 4, 0);
	}

	/** 한 발 쏘기 */
	private static void bullet(ServerLevel l, ServerPlayer p, Element el, int rgb, Vec3 from, Vec3 dir, float dmg, float w) {
		List<LivingEntity> hit = new ArrayList<>();
		Vec3 end = trace(l, p, from, dir, 32, 0.35, false, hit);
		tracer(l, from, end, rgb, w);
		Fx.burst(l, FxOptions.of(FxOptions.SPARK, rgb, 0.3F, 8), end, 6, 0.12, 0.16);
		for (LivingEntity e : hit) { float far = (float) Math.min(1, Math.max(0, e.distanceTo(p) - 6) / 14); hurt(l, p, e, dmg * (1 + 0.3F * far)); }
	}

	// ================================================================ 좌클릭
	static void shot(ServerLevel l, ServerPlayer p, Element el, int rgb, float m, int left) {
		Vec3 dir = p.getLookAngle(), at = muzzle(p, 1);
		if (left > 1) {
			flash(l, at, dir, rgb, 1F);
			// 시선이 닿는 곳으로 총구에서 곧게
			bullet(l, p, el, rgb, at, aimDir(l, p, at, 32), 4.2F * m, 0.16F);
			Fx.sound(l, at, SoundEvents.FIREWORK_ROCKET_BLAST, 0.8F, 1.75F);
			Fx.sound(l, at, SoundEvents.CROSSBOW_SHOOT, 0.7F, 1.6F);
			return;
		}
		// 마지막 한 발: 굵은 빛줄기가 꿰뚫고 끝에서 터짐
		Vec3 d = aimDir(l, p, at, 40);
		List<LivingEntity> hit = new ArrayList<>();
		Vec3 end = trace(l, p, at, d, 40, 0.6, true, hit);
		flash(l, at, dir, rgb, 2.2F);
		Vfx.beam(l, at, end, 0.7F, rgb, 10, 0); Vfx.beam(l, at, end, 0.28F, 0xFFFFFF, 9, 0);
		for (int k = 1; k <= 4; k++) Fx.at(l, FxOptions.of(FxOptions.RING, rgb, 0.35F, 9).grow(2.6F).facing(p.getYRot(), 0, 0), at.add(d.scale(k * 1.6)));
		for (LivingEntity e : hit) hurt(l, p, e, 10.5F * m);
		if (el != null) ElementFx.impact(l, el, end, 2.2); else Fx.burst(l, FxOptions.of(FxOptions.STAR, rgb, 0.6F, 10), end, 8, 0.4, 0.1);
		for (LivingEntity e : foes(l, p, end, 2.8)) if (!hit.contains(e)) hurt(l, p, e, 6 * m);
		if (el != null && !hit.isEmpty()) ElementEffects.strike(el, l, p, hit.get(0).position());
		Vec3 f = Fx.flatLook(p);
		p.push(-f.x * 0.35, 0.05, -f.z * 0.35); p.syncVelocity = true;
		CombatFxNet.shake(l, at, 8, 0.4F);
		Fx.sound(l, at, SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 1.7F);
		Fx.sound(l, at, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1F, 1.2F);
	}

	/** 화면 가운데가 가리키는 곳을 총구에서 향하는 방향 */
	private static Vec3 aimDir(ServerLevel l, ServerPlayer p, Vec3 from, double range) {
		List<LivingEntity> h = new ArrayList<>();
		Vec3 e = trace(l, p, p.getEyePosition(), p.getLookAngle(), range, 0.15, false, h);
		if (!h.isEmpty()) e = p.getEyePosition().add(p.getLookAngle().scale(Math.max(2, e.distanceTo(p.getEyePosition()))));
		Vec3 d = e.subtract(from);
		return d.lengthSqr() < 1 || d.normalize().dot(p.getLookAngle()) < 0.6 ? p.getLookAngle() : d.normalize();
	}

	private static Vec3 spread(ServerLevel l, Vec3 d, double s) {
		var r = l.getRandom();
		return d.add((r.nextDouble() - 0.5) * s, (r.nextDouble() - 0.5) * s, (r.nextDouble() - 0.5) * s).normalize();
	}

	// ================================================================ Z · X · C
	static void skill(ServerLevel l, ServerPlayer p, Element el, int s, float m) {
		final int c1 = ElementFx.color(el), c2 = ElementFx.color2(el);
		final Vec3 f = Fx.flatLook(p);
		if (s == 0) {   // 전술 구르기: 움직이던 쪽으로 구르며 바로 장전 → 일어서며 가까운 적에게 세 발
			Vec3 mv = p.getDeltaMovement().multiply(1, 0, 1);
			Vec3 d = p.getKnownMovement().multiply(1, 0, 1); if (d.lengthSqr() < 0.004) d = mv;
			d = d.lengthSqr() < 0.004 ? f.scale(-1) : d.normalize();
			Skills.launchSelf(p, new Vec3(d.x * 1.25, 0.22, d.z * 1.25));
			p.setInvulnerableTime(12);
			fill(p);
			Fx.sound(l, p.position(), SoundEvents.CROSSBOW_LOADING_END.value(), 1F, 1.5F);
			Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0xD8C8A8, 0.35F, 14).grow(1.6F), p.position().add(0, 0.2, 0), 6, 0.3, 0.02);
			Skills.run(l, p, a -> {
				if (a >= 8 && (a - 8) % 3 == 0) {
					Vec3 at = muzzle(p, 1); LivingEntity t = null; double best = 0.3;
					for (LivingEntity e : foes(l, p, p.position(), 18)) { double k = mid(e).subtract(at).normalize().dot(p.getLookAngle()); if (k > best && p.hasLineOfSight(e)) { best = k; t = e; } }
					Vec3 dir = t == null ? p.getLookAngle() : mid(t).subtract(at).normalize();
					flash(l, at, dir, c1, 1.1F); bullet(l, p, el, c1, at, dir, 5.5F * m, 0.2F);
					Fx.sound(l, at, SoundEvents.FIREWORK_ROCKET_BLAST, 0.9F, 1.6F);
				}
				return a >= 14;
			});
		} else if (s == 1) {   // 산탄 폭격: 바로 앞에 마력 산탄 열두 발 → 반동으로 뒤로 물러남
			Vec3 at = muzzle(p, 1), dir = p.getLookAngle();
			flash(l, at, dir, c1, 3F);
			Map<LivingEntity, Integer> n = new HashMap<>();
			for (int k = 0; k < 12; k++) {
				Vec3 d = spread(l, dir, 0.42); List<LivingEntity> h = new ArrayList<>();
				Vec3 end = trace(l, p, at, d, 11, 0.4, false, h);
				tracer(l, at, end, k % 3 == 0 ? c2 : c1, 0.22F);
				for (LivingEntity e : h) n.merge(e, 1, Integer::sum);
			}
			for (var en : n.entrySet()) { hurt(l, p, en.getKey(), 3.1F * en.getValue() * m); Fx.launch(en.getKey(), dir.x * 1.2, 0.35, dir.z * 1.2); ElementEffects.strike(el, l, p, en.getKey().position()); }
			Skills.launchSelf(p, new Vec3(-f.x * 0.95, 0.34, -f.z * 0.95)); Skills.noFall(l, p, 40);
			CombatFxNet.shake(l, at, 12, 0.7F);
			Fx.sound(l, at, SoundEvents.GENERIC_EXPLODE.value(), 1.1F, 1.4F); Fx.sound(l, at, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.2F, 0.8F);
		} else {   // 마탄 포격: 총구 앞에 마법진을 세 겹 펼쳐 힘을 모았다가 굵은 빛의 포를 1초 동안 쏟아냄
			p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 46, 4, false, false));
			Fx.sound(l, p.position(), SoundEvents.BEACON_ACTIVATE, 1F, 1.7F);
			Skills.run(l, p, a -> {
				Vec3 at = muzzle(p, 1), dir = p.getLookAngle();
				if (a < 16) {
					if (a % 5 == 0) for (int k = 0; k < 3; k++) Fx.at(l, FxOptions.of(FxOptions.RUNE, k == 1 ? 0xFFFFFF : c1, 0.7F + k * 0.45F, 7).spin(k % 2 == 0 ? 12F : -12F).facing(p.getYRot(), p.getXRot(), 0), at.add(dir.scale(0.6 + k * 0.8)));
					Fx.burst(l, FxOptions.of(FxOptions.SPARK, c2, 0.3F, 8), at.add(dir), 4, 0.8, 0.0);
					return false;
				}
				if (a < 38) {
					List<LivingEntity> h = new ArrayList<>();
					Vec3 end = trace(l, p, at, dir, 34, 1.3, true, h);
					Vfx.beam(l, at.add(dir.scale(0.6)), end, 1.9F, c1, 4, 0); Vfx.beam(l, at.add(dir.scale(0.6)), end, 0.9F, 0xFFFFFF, 4, 0);
					if (a % 3 == 1) {
						for (LivingEntity e : h) { hurt(l, p, e, 5.2F * m); Fx.launch(e, dir.x * 0.25, 0.08, dir.z * 0.25); }
						Fx.burst(l, ElementFx.particle(el), end, 8, 0.8, 0.1);
						Fx.sound(l, at, SoundEvents.BLAZE_SHOOT, 0.8F, 1.7F);
						Fx.at(l, FxOptions.of(FxOptions.RING, c2, 0.8F, 8).grow(3F).facing(p.getYRot(), 0, 0), at.add(dir));
					}
					if (a == 37) { ElementFx.impact(l, el, end, 3.6); for (LivingEntity e : foes(l, p, end, 4.2)) { hurt(l, p, e, 14 * m); ElementEffects.strike(el, l, p, e.position()); } CombatFxNet.shake(l, end, 20, 0.9F); Fx.sound(l, end, SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.9F); }
					if (a % 6 == 0) CombatFxNet.shake(l, at, 6, 0.25F);
					return false;
				}
				fill(p);
				return true;
			});
		}
	}

	// ================================================================ 전직 기술 (V)
	static boolean job(ServerLevel l, ServerPlayer p, int branch, boolean awake, Element el, float m) {
		final int c1 = ElementFx.color(el), c2 = ElementFx.color2(el);
		if (branch == 1) {   // 마탄술사: 유도 마탄 — 등 뒤에 빛의 마탄을 띄워 두었다가 스스로 적을 쫓아가 박힘 (각성: 두 배로, 박힌 자리마다 폭발)
			int n = awake ? 24 : 12;
			List<Vec3> at = new ArrayList<>(), vel = new ArrayList<>();
			boolean[] dead = new boolean[n];
			Fx.sound(l, p.position(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.2F, 1.4F);
			Skills.run(l, p, a -> {
				Vec3 f = Fx.flatLook(p), side = new Vec3(-f.z, 0, f.x);
				if (a < n / 2 + 1) for (int k = at.size(); k < Math.min(n, (a + 1) * 2); k++) {
					double an = Math.PI * (k + 0.5) / n;
					Vec3 q = p.getEyePosition().subtract(f.scale(0.8)).add(side.scale(Math.cos(an) * 2.8)).add(0, Math.sin(an) * 2.2, 0);
					at.add(q); vel.add(q.subtract(p.getEyePosition()).normalize().scale(0.25));
					Fx.at(l, FxOptions.of(FxOptions.RUNE, c1, 0.4F, 10).spin(14F).facing(p.getYRot(), 0, 0), q);
				}
				boolean any = false;
				var es = foes(l, p, p.position(), 26);
				for (int k = 0; k < at.size(); k++) {
					if (dead[k]) continue;
					any = true;
					Vec3 q = at.get(k), v = vel.get(k);
					if (a > 8 + k / 2) {
						LivingEntity t = null; double best = 1e9;
						for (int j = 0; j < es.size(); j++) { LivingEntity e = es.get(j); if (!e.isAlive()) continue; double d = mid(e).distanceToSqr(q) + ((j + k) % 3) * 30; if (d < best) { best = d; t = e; } }
						Vec3 want = t == null ? p.getLookAngle() : mid(t).subtract(q).normalize();
						v = v.scale(0.72).add(want.scale(0.42));
						if (v.length() > 1.3) v = v.normalize().scale(1.3);
						if (t != null && mid(t).distanceTo(q) < 1.3 + t.getBbWidth() * 0.5) {
							dead[k] = true; hurt(l, p, t, (awake ? 5.2F : 6.2F) * m);
							if (awake) ElementFx.impact(l, el, q, 1.2); else Fx.burst(l, FxOptions.of(FxOptions.STAR, c1, 0.5F, 9), q, 5, 0.2, 0.12);
							Fx.sound(l, q, SoundEvents.FIREWORK_ROCKET_BLAST, 0.7F, 1.5F + k * 0.02F); continue;
						}
					} else v = v.scale(0.8);
					Vec3 nx = q.add(v);
					if (a % 2 == 0 || v.length() > 0.5) Vfx.beam(l, q.subtract(v.scale(0.8)), nx, 0.28F, k % 2 == 0 ? c1 : c2, 4, Vfx.TAPER);
					at.set(k, nx); vel.set(k, v);
				}
				return a >= 90 || a > n / 2 + 2 && !any;
			});
		} else {   // 쌍권총사: 탄막의 춤 — 양손에 총을 들고 돌면서 사방의 적에게 탄을 쏟아부음 (각성: 더 길고, 끝에 하늘에서 탄막이 쏟아짐)
			int dur = awake ? 64 : 44;
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, dur, 2, false, false));
			p.addEffect(new MobEffectInstance(MobEffects.SPEED, dur, 1, false, false));
			Skills.run(l, p, a -> {
				if (a < dur) {
					Vec3 c = p.position().add(0, 1.2, 0);
					var es = foes(l, p, p.position(), 15);
					for (int h = 0; h < 2; h++) {
						double an = a * 0.55 + h * Math.PI;
						Vec3 d = new Vec3(Math.cos(an), -0.04, Math.sin(an)), from = c.add(d.scale(0.9));
						if (!es.isEmpty() && a % 2 == h) { LivingEntity t = es.get((a + h) % es.size()); d = mid(t).subtract(from).normalize(); }
						List<LivingEntity> hs = new ArrayList<>(); Vec3 end = trace(l, p, from, d, 15, 0.4, false, hs);
						tracer(l, from, end, h == 0 ? c1 : c2, 0.2F);
						Fx.at(l, FxOptions.of(FxOptions.STAR, 0xFFFFFF, 0.4F, 3), from);
						for (LivingEntity e : hs) hurt(l, p, e, 2.7F * m);
						Fx.burst(l, FxOptions.of(FxOptions.SPARK, c1, 0.25F, 7), end, 3, 0.1, 0.12);
					}
					if (a % 2 == 0) Fx.sound(l, c, SoundEvents.FIREWORK_ROCKET_BLAST, 0.7F, 1.5F + (a % 8) * 0.05F);
					if (a % 12 == 0) Vfx.ring(l, p.position().add(0, 0.1, 0), 1F, 4F, 0, 0.3F, c1, 12, true);
					return false;
				}
				if (!awake) { fill(p); return true; }
				int b = a - dur;
				if (b == 0) Vfx.circle(l, p.position().add(0, 11, 0), 7F, c1, 40, false);
				if (b >= 8 && b < 34) for (int k = 0; k < 3; k++) {
					var es = foes(l, p, p.position(), 9);
					double an = l.getRandom().nextDouble() * Math.PI * 2, r = Math.sqrt(l.getRandom().nextDouble()) * 8;
					Vec3 g = !es.isEmpty() && k == 0 ? es.get(b % es.size()).position() : p.position().add(Math.cos(an) * r, 0, Math.sin(an) * r);
					Vfx.beam(l, g.add(0, 11, 0), g, 0.35F, k == 0 ? 0xFFFFFF : c1, 6, Vfx.TAPER | Vfx.GROW);
					for (LivingEntity e : foes(l, p, g, 1.7)) hurt(l, p, e, 3.4F * m);
					if (b % 3 == 0) Fx.sound(l, g, SoundEvents.FIREWORK_ROCKET_BLAST, 0.8F, 1.1F);
				}
				if (b >= 36) { fill(p); return true; }
				return false;
			});
		}
		return true;
	}

	/** 나무 마총 우클릭: 모아 쏘기 */
	public static void wooden(ServerLevel l, ServerPlayer p) {
		Vec3 at = muzzle(p, 1), d = aimDir(l, p, at, 20);
		List<LivingEntity> h = new ArrayList<>(); Vec3 end = trace(l, p, at, d, 20, 0.5, false, h);
		flash(l, at, d, 0xFFF2DA, 1.4F); tracer(l, at, end, 0xFFE0A0, 0.3F);
		for (LivingEntity e : h) { Fx.hurt(l, p, e, 5F); Fx.launch(e, d.x * 0.6, 0.2, d.z * 0.6); }
		Fx.sound(l, at, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.9F, 1.4F);
	}

	// ================================================================ 속성 우클릭 기술 7가지
	private static boolean solid(ServerLevel l, Vec3 v) { BlockPos b = BlockPos.containing(v); return !l.getBlockState(b).getCollisionShape(l, b).isEmpty(); }

	public static void element(ServerLevel l, ServerPlayer p, Element el, float m) {
		final int c1 = ElementFx.color(el), c2 = ElementFx.color2(el);
		final Vec3 at = muzzle(p, 1), dir = aimDir(l, p, at, 32);
		flash(l, at, dir, c1, 2F);
		Fx.sound(l, at, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1F, 1.3F);
		switch (el) {
			case ELECTRIC -> {   // 뇌전탄: 맞은 적에게서 다음 적으로 번개가 여섯 번까지 튐
				List<LivingEntity> h = new ArrayList<>(); Vec3 end = trace(l, p, at, dir, 32, 0.6, false, h);
				tracer(l, at, end, c1, 0.4F);
				LivingEntity[] cur = {h.isEmpty() ? null : h.get(0)}; Vec3[] from = {end}; Set<LivingEntity> once = new HashSet<>();
				if (cur[0] == null) { ElementFx.impact(l, el, end, 1.6); return; }
				Skills.run(l, p, a -> {
					if (a % 3 != 0) return false;
					LivingEntity e = cur[0]; if (e == null || once.size() >= 6) return true;
					Vfx.beam(l, from[0], mid(e), 0.35F, c1, 9, Vfx.DIAMOND); Vfx.beam(l, from[0], mid(e), 0.14F, 0xFFFFFF, 9, Vfx.DIAMOND);
					hurt(l, p, e, 12 * m); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 5)); once.add(e); from[0] = mid(e);
					Fx.sound(l, e.position(), SoundEvents.LIGHTNING_BOLT_IMPACT, 0.7F, 1.6F);
					cur[0] = null; double best = 81;
					for (LivingEntity x : foes(l, p, e.position(), 9)) if (!once.contains(x) && x.distanceToSqr(e) < best) { best = x.distanceToSqr(e); cur[0] = x; }
					return false;
				});
			}
			case FIRE -> {   // 작열탄: 박힌 자리에 불씨가 남아 부풀다가 터지고, 둘레에 작은 불씨 넷이 다시 터짐
				List<LivingEntity> h = new ArrayList<>(); Vec3 end = trace(l, p, at, dir, 32, 0.6, false, h);
				tracer(l, at, end, c1, 0.45F);
				LivingEntity st = h.isEmpty() ? null : h.get(0);
				if (st != null) hurt(l, p, st, 6 * m);
				Skills.run(l, p, a -> {
					Vec3 c = st != null && st.isAlive() ? mid(st) : end;
					if (a < 14) { if (a % 3 == 0) Vfx.sun(l, c, 0.4F + a * 0.09F, a % 2 == 0 ? c1 : 0xFFFFFF, 4); return false; }
					if (a == 14) { ElementFx.impact(l, el, c, 3.2); for (LivingEntity e : foes(l, p, c, 4)) { hurt(l, p, e, 14 * m); e.igniteForSeconds(6); Fx.launch(e, 0, 0.45, 0); } Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 1F); CombatFxNet.shake(l, c, 14, 0.6F); }
					if (a > 14 && a % 4 == 0) { double an = a * 0.4; Vec3 q = c.add(Math.cos(an) * 3, 0, Math.sin(an) * 3); ElementFx.impact(l, el, q, 1.6); for (LivingEntity e : foes(l, p, q, 2.2)) hurt(l, p, e, 4 * m); }
					return a >= 30;
				});
			}
			case WATER -> {   // 빙결탄: 부채꼴로 냉기 파편 → 두 번 맞으면 꽁꽁 얼어 잠깐 멈춤
				Set<LivingEntity> hit = new HashSet<>();
				for (int k = -3; k <= 3; k++) {
					double an = k * 0.14; Vec3 d = new Vec3(dir.x * Math.cos(an) - dir.z * Math.sin(an), dir.y, dir.x * Math.sin(an) + dir.z * Math.cos(an));
					List<LivingEntity> h = new ArrayList<>(); Vec3 end = trace(l, p, at, d, 16, 0.6, true, h);
					Vfx.iceSpear(l, at, end, 1.6F, c1, 12); hit.addAll(h);
				}
				for (LivingEntity e : hit) { hurt(l, p, e, 13 * m); boolean deep = e.hasEffect(MobEffects.SLOWNESS); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, deep ? 50 : 90, deep ? 9 : 3)); Vfx.flake(l, mid(e), deep ? 1.8F : 1.0F, c2, 24); }
				Fx.sound(l, at, SoundEvents.GLASS_BREAK, 1.2F, 1.4F);
			}
			case GRASS -> {   // 포자탄: 떨어진 자리에 꽃이 피어 4초 동안 독 포자를 뿜고, 안에 선 아군은 낫게 함
				List<LivingEntity> h = new ArrayList<>(); Vec3 end = trace(l, p, at, dir, 26, 0.6, false, h);
				tracer(l, at, end, c1, 0.4F);
				Vec3 g0 = com.elementalweapons.boss.BossFx.groundNear(l, end.x, end.z, end.y, 6); Vec3 g = g0 == null ? end : g0;
				for (LivingEntity e : h) hurt(l, p, e, 7 * m);
				Vfx.flower(l, g.add(0, 0.3, 0), 2.8F, c2, 84, 0); Vfx.circle(l, g.add(0, 0.06, 0), 4.2F, c1, 84, false);
				Skills.run(l, p, a -> {
					if (a % 4 == 0) Fx.burst(l, FxOptions.of(FxOptions.PETAL, a % 8 == 0 ? c1 : c2, 0.3F, 24).gravity(-0.008F), g.add(0, 0.6, 0), 7, 2.4, 0.03);
					if (a % 10 == 0) {
						for (LivingEntity e : foes(l, p, g, 4.4)) { hurt(l, p, e, 2.6F * m); e.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 1)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0)); }
						for (var ally : l.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, new net.minecraft.world.phys.AABB(g, g).inflate(4.4))) ally.heal(ally.getMaxHealth() * 0.015F);
					}
					return a >= 80;
				});
			}
			case WIND -> {   // 관통 돌풍탄: 벽이 나올 때까지 모두 꿰뚫고, 지나간 자리로 적을 빨아들임
				List<LivingEntity> h = new ArrayList<>(); Vec3 end = trace(l, p, at, dir, 40, 1.2, true, h);
				Vfx.beam(l, at, end, 0.8F, c1, 14, Vfx.TAPER | Vfx.GROW);
				for (int k = 1; k < 9; k++) Fx.at(l, FxOptions.of(FxOptions.SWIRL, k % 2 == 0 ? 0xFFFFFF : c1, 0.8F, 14).spin(26F).facing(p.getYRot(), p.getXRot(), 0), at.add(dir.scale(k * 2.4)));
				for (LivingEntity e : h) hurt(l, p, e, 13 * m);
				for (LivingEntity e : foes(l, p, at.add(end).scale(0.5), at.distanceTo(end) / 2)) {
					Vec3 c = e.position().subtract(at); Vec3 near = at.add(dir.scale(Math.max(0, c.dot(dir)))); Vec3 d = near.subtract(e.position()).multiply(1, 0, 1);
					if (d.length() < 5) Fx.launch(e, d.x * 0.3, 0.42, d.z * 0.3);
				}
			}
			case DARK -> {   // 흑점탄: 느리게 날아가는 검은 구슬이 적을 끌어모으다 오그라들며 터짐
				Vec3[] q = {at};
				Skills.run(l, p, a -> {
					if (a < 26 && !solid(l, q[0].add(dir.scale(0.5)))) q[0] = q[0].add(dir.scale(a < 14 ? 0.75 : 0.12));
					Vfx.sun(l, q[0], 0.9F, 0x140820, 3); Vfx.sun(l, q[0], 1.3F, c1, 2);
					if (a % 4 == 0) Fx.at(l, FxOptions.of(FxOptions.SWIRL, c1, 1.8F, 9).spin(-30F).grow(0.4F), q[0]);
					for (LivingEntity e : foes(l, p, q[0], 5.5)) { Vec3 d = q[0].subtract(mid(e)); if (d.lengthSqr() > 0.6) { Vec3 v = d.normalize().scale(0.32); e.setDeltaMovement(v.x, Math.max(-0.05, v.y * 0.7), v.z); e.needsSync = true; } if (a % 6 == 0) hurt(l, p, e, 2.2F * m); }
					if (a >= 34) { ElementFx.impact(l, el, q[0], 3); Vfx.ring(l, q[0], 4F, 0.4F, 1F, 0, c1, 8, false); for (LivingEntity e : foes(l, p, q[0], 4)) { hurt(l, p, e, 11 * m); e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1)); } Fx.sound(l, q[0], SoundEvents.WITHER_BREAK_BLOCK, 0.8F, 1.3F); return true; }
					return false;
				});
			}
			case LIGHT -> {   // 섬광탄: 벽과 땅에 네 번까지 튕기며 지나는 곳의 적을 빛으로 태우고 눈부시게 함
				Vec3 a0 = at, d = dir; Set<LivingEntity> once = new HashSet<>();
				for (int k = 0; k < 5; k++) {
					List<LivingEntity> h = new ArrayList<>(); 
					var hr = l.clip(new ClipContext(a0, a0.add(d.scale(18)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
					Vec3 end = trace(l, p, a0, d, 18, 0.9, true, h);
					Vfx.beam(l, a0, end, 0.5F, k % 2 == 0 ? c1 : 0xFFFFFF, 14 + k * 3, 0, k * 2);
					for (LivingEntity e : h) if (once.add(e)) { hurt(l, p, e, 13 * m); e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1)); }
					Vfx.sun(l, end, 0.8F, 0xFFFFFF, 8);
					if (hr.getType() == HitResult.Type.MISS) break;
					var n = hr.getDirection(); Vec3 nn = new Vec3(n.getStepX(), n.getStepY(), n.getStepZ());
					d = d.subtract(nn.scale(2 * d.dot(nn))).normalize(); a0 = hr.getLocation().add(nn.scale(0.1));
				}
				Fx.sound(l, at, SoundEvents.BEACON_POWER_SELECT, 1F, 1.9F);
			}
		}
	}
}
