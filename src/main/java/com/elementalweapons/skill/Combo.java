package com.elementalweapons.skill;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.Fx;

/**
 * 좌클릭 콤보: 연속으로 휘두르면 3번째에 무기마다 다른 마무리 기술.
 * 지팡이·마법서·활은 좌클릭마다 약한 원거리 공격, 3번째는 강한 공격.
 */
public final class Combo {
	private Combo() {}

	private static final Map<UUID, long[]> STATE = new HashMap<>();   // {마지막 휘두름 시각, 콤보 수}
	private static final int WINDOW = 30;
	/** 창 3타 돌진 경로 (4타 낙뢰가 이 경로를 따라 떨어짐) */
	private static final Map<UUID, java.util.List<Vec3>> PATH = new HashMap<>();

	private static int interval(WeaponType t) {
		return switch (t) {
			case DAGGER, GAUNTLET -> 6; case GUN -> 7; case KATANA -> 8; case SWORD, BOW, SPEAR, FANG, TESSERACT, KEY -> 9; case STAFF, BOOK, CLOCK -> 10; case SCYTHE, SHIELD -> 11; case GREATSWORD -> 13; case HAMMER -> 15;
		};
	}

	public static String finisherName(WeaponType t) {
		return switch (t) {
			case SWORD -> "회전 베기"; case DAGGER -> "난도질"; case GREATSWORD -> "대지 가르기"; case HAMMER -> "땅 울림";
			case SCYTHE -> "사신의 원무"; case SHIELD -> "방패 강타"; case STAFF -> "원소 폭발탄"; case BOOK -> "축복의 파동"; case BOW -> "삼연사"; case SPEAR -> "낙뢰 내리치기"; case KATANA -> "천참 결계"; case GAUNTLET -> "승천권"; case GUN -> "마지막 한 발"; case CLOCK -> "열두 시의 종"; case FANG -> "용의 발톱"; case TESSERACT -> "십자 절단"; case KEY -> "시공 절단";
		};
	}

	public static void swing(ServerPlayer p) {
		if (!p.isAlive() || p.isSpectator()) return;
		ItemStack held = p.getMainHandItem();
		WeaponType type; Element el = null;
		if (held.getItem() instanceof ElementalWeaponItem w) { type = w.type(); el = w.element(); }
		else if (held.getItem() instanceof TrainingWeaponItem t) type = t.type();
		else return;
		if (!ModGrowth.canUse(p, type)) return;
		if (type == WeaponType.KATANA) SamuraiArts.swung(p);
		ServerLevel l = (ServerLevel) p.level();
		long now = l.getGameTime();
		long[] s = STATE.computeIfAbsent(p.getUUID(), k -> new long[]{-999, 0});
		// 공격 속도에 맞춤: 무기를 다시 휘두를 수 있을 만큼(공격 쿨다운의 80%) 기다려야 다음 콤보로 이어짐
		if (type == WeaponType.GUN) { gunShot(l, p, el, now, s); return; }
		int gap = Math.max(3, Math.round(p.getCurrentItemAttackStrengthDelay() * 0.8F));
		if (now - s[0] < gap) return;          // 너무 빠른 연타는 무시
		s[1] = now - s[0] > WINDOW ? 1 : s[1] + 1;
		s[0] = now;
		int len = type == WeaponType.SPEAR || type == WeaponType.GAUNTLET ? 4 : 3;
		boolean fin = s[1] >= len;
		final int stepNo = (int) s[1];
		if (fin) s[1] = 0;
		if (fin && el != null) com.elementalweapons.growth.Jobs.flourish(p, el, false);
		if (fin && el != null) com.elementalweapons.growth.Achieve.grant(p, "journey/finisher");
		float m = el == null ? 0.8F : SkillInfo.tierMult(SkillInfo.tier(ModGrowth.get(p).level()));
		int rgb = el == null ? 0xFFF2DA : ElementFx.color(el);
		final Element fel = el; final WeaponType ft = type;
		Runnable act = () -> { try {
			switch (ft) {
				case STAFF -> staff(l, p, fel, rgb, m, fin);
				case FANG -> DragonArts.basic(l, p, stepNo, m, fin);
				case TESSERACT -> SpaceArts.basic(l, p, stepNo, m, fin);
				case KEY -> AeonArts.basic(l, p, stepNo, m, fin);
				case CLOCK -> ChronoArts.basic(l, p, stepNo, m, fin);
				case BOOK -> book(l, p, fel, rgb, m, fin);
				case BOW -> bow(l, p, m, fin);
				case KATANA -> {
					if (fin) {
						katanaCage(l, p, fel, rgb, m);
						if (fel != null) ElementMotion.finisher(l, p, fel, p.position().add(Fx.flatLook(p).scale(2)));
					} else katanaStep(l, p, stepNo, fel, rgb, m);
				}
				case GAUNTLET -> {
					if (fin) {
						BrawlerArts.rising(l, p, fel, rgb, m);
						if (fel != null) ElementMotion.finisher(l, p, fel, p.position().add(Fx.flatLook(p).scale(2)));
					} else BrawlerArts.step(l, p, stepNo, fel, rgb, m);
				}
				case SPEAR -> {
					if (fin) {
						spearThunder(l, p, fel, rgb, m);
						if (fel != null) ElementMotion.finisher(l, p, fel, p.position().add(Fx.flatLook(p).scale(2)));
					} else spearStep(l, p, stepNo, rgb, m);
				}
				default -> {
					if (ft == WeaponType.SCYTHE && !fin) crescent(l, p, rgb, m);
					if (fin) {
						melee(l, p, ft, fel, rgb, m);
						if (fel != null) ElementMotion.finisher(l, p, fel, p.position().add(Fx.flatLook(p).scale(2)));
					}
				}
			}
		} catch (Throwable t) {
			com.elementalweapons.ElementalWeaponsMod.LOGGER.error("[COMBO] 오류", t);
		} };
		// 휘두르는 동작의 '맞는 순간'(동작 길이의 40%)에 맞춰 터지게
		int impact = Math.round(swingTicks(p, held) * 0.4F);
		if (impact <= 0) act.run();
		else Skills.run(l, p, a -> { if (a >= impact) { act.run(); return true; } return false; });
		int shown = fin ? len : (int) s[1];
		p.sendOverlayMessage(Component.literal(fin ? "✦ " + finisherName(type) + "!" : "⚔ 콤보 " + shown + " / " + len)
				.withStyle(fin ? ChatFormatting.GOLD : ChatFormatting.WHITE));
	}

	/** 마총: 콤보 대신 탄창 (여섯 발째가 마무리) */
	private static void gunShot(ServerLevel l, ServerPlayer p, Element el, long now, long[] s) {
		int left = GunnerArts.trigger(p);
		if (left <= 0) return;
		s[0] = now;
		if (left == 1 && el != null) { com.elementalweapons.growth.Jobs.flourish(p, el, false); com.elementalweapons.growth.Achieve.grant(p, "journey/finisher"); }
		float m = el == null ? 0.8F : SkillInfo.tierMult(SkillInfo.tier(ModGrowth.get(p).level()));
		int rgb = el == null ? 0xFFF2DA : ElementFx.color(el);
		Skills.run(l, p, a -> { if (a < 1) return false; GunnerArts.shot(l, p, el, rgb, m * GunnerArts.power(p, left), left); return true; });
	}

	public static void forget(UUID id) { STATE.remove(id); PATH.remove(id); }

	// ---------------- 창 4단 콤보 ----------------
	/** 시선(위아래 포함) 방향 일직선에 있는 적 */
	private static java.util.List<LivingEntity> line(ServerLevel l, ServerPlayer p, Vec3 a, Vec3 b, double w) {
		java.util.List<LivingEntity> out = new java.util.ArrayList<>();
		Vec3 ab = b.subtract(a);
		for (LivingEntity e : Fx.enemies(l, a.add(ab.scale(0.5)), ab.length() * 0.5 + 2)) {
			Vec3 c = e.position().add(0, e.getBbHeight() * 0.5, 0);
			double k = Math.max(0, Math.min(1, c.subtract(a).dot(ab) / ab.lengthSqr()));
			if (c.distanceTo(a.add(ab.scale(k))) < w + e.getBbWidth() * 0.5) out.add(e);
		}
		return out;
	}

	/** 1타 찌르기 · 2타 퍼올리기 · 3타 찌르며 돌진 */
	private static void spearStep(ServerLevel l, ServerPlayer p, int step, int rgb, float m) {
		Vec3 look = p.getLookAngle(), eye = p.getEyePosition().add(0, -0.3, 0), flat = Fx.flatLook(p);
		switch (step) {
			case 1 -> {   // 찌르기: 창끝이 닿는 일직선을 꿰뚫음
				Vec3 b = eye.add(look.scale(4.5));
				for (LivingEntity e : line(l, p, eye, b, 0.9)) hurt(l, p, e, 3.5F * m);
				Fx.line(l, FxOptions.of(FxOptions.SHARD, rgb, 0.25F, 5), eye.add(look), b, 0.35);
				Fx.sound(l, eye, SoundEvents.TRIDENT_THROW.value(), 0.7F, 1.6F);
			}
			case 2 -> {   // 퍼올리기: 앞의 적을 창으로 걷어 올려 공중에 띄움
				Vec3 c = p.position().add(flat.scale(2.2)).add(0, 0.8, 0);
				for (LivingEntity e : Fx.enemies(l, c, 2.6)) { hurt(l, p, e, 3.5F * m); Fx.launch(e, flat.x * 0.15, 0.85, flat.z * 0.15); }
				Fx.at(l, FxOptions.of(FxOptions.SLASH, rgb, 2.0F, 7).facing(p.getYRot(), 90, 0), c);
				Fx.burst(l, FxOptions.of(FxOptions.SWIRL, rgb, 0.4F, 10).spin(20F), c, 6, 0.4, 0.15);
				Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 1.3F);
			}
			default -> {   // 찌르며 돌진: 바라보는 방향(공중 포함)으로 내달리며 꿰뚫음 → 지나간 길을 기억
				java.util.List<Vec3> path = new java.util.ArrayList<>();
				java.util.Set<LivingEntity> once = new java.util.HashSet<>();
				float sg = LancerArts.surge(p);
				path.add(p.position());
				PATH.put(p.getUUID(), path);
				p.damageCooldownTime = 8;
				Skills.run(l, p, a -> {
					if (a <= 4) Skills.launchSelf(p, look.scale(1.7));
					else p.resetFallDistance();
					Vec3 c = p.position().add(0, 1.0, 0);
					path.add(p.position());
					Fx.burst(l, FxOptions.of(FxOptions.SHARD, rgb, 0.3F, 6), c, 3, 0.25, 0.02);
					for (LivingEntity e : Fx.enemies(l, c.add(look), 2.2)) if (once.add(e)) { hurt(l, p, e, 5F * m * sg); Fx.launch(e, look.x * 0.5, 0.2, look.z * 0.5); }
					if (a == 5) com.elementalweapons.spell.Vfx.beam(l, path.get(0).add(0, 1.0, 0), c, 0.5F, rgb, 10, com.elementalweapons.spell.Vfx.DIAMOND);
					return a >= 5;
				});
				Skills.noFall(l, p, 40);
				Fx.sound(l, p.position(), SoundEvents.TRIDENT_RIPTIDE_1.value(), 1F, 1.3F);
			}
		}
	}

	// ---------------- 카타나 3단 콤보 ----------------
	/** 칼날 색: 속성 색을 하얗게 띄운 빛 */
	public static int edgeColor(int rgb) { return edge(rgb); }
	static int edge(int rgb) {
		// 카타나 칼빛: 맑은 청록빛에 속성 색을 30% 섞음
		int r = (int) (0x5A * 0.7F + (rgb >> 16 & 255) * 0.3F), g = (int) (0xE6 * 0.7F + (rgb >> 8 & 255) * 0.3F), b = (int) (0xFF * 0.7F + (rgb & 255) * 0.3F);
		return r << 16 | g << 8 | b;
	}

	/** 1타 일섬: 반 걸음 내디디며 사선으로 한 번에 벰 · 2타 돌진 연참: 앞으로 내달리며 지나간 길의 적을 여러 번 벰 (지나간 뒤 한 박자 늦게 베임) */
	private static void katanaStep(ServerLevel l, ServerPlayer p, int step, Element el, int rgb, float m) {
		Vec3 f = Fx.flatLook(p), pos = p.position();
		float yaw = p.getYRot();
		int cut = edge(rgb);
		if (step == 1) {
			Skills.launchSelf(p, new Vec3(f.x * 0.55, 0.02, f.z * 0.55));
			Vec3 c = pos.add(0, 1.15, 0).add(f.scale(0.6));
			com.elementalweapons.spell.Vfx.slash(l, c, yaw, 58, -95, 205, 2.5F, cut, 9, 0);
			com.elementalweapons.spell.Vfx.slash(l, c.add(0, 0.15, 0), yaw, 52, -85, 190, 2.1F, 0xFFFFFF, 7, 1);
			Vec3 a = c.add(f.scale(1.2)).add(new Vec3(-f.z, 0, f.x).scale(1.8)).add(0, 1.4, 0), b = c.add(f.scale(1.4)).add(new Vec3(f.z, 0, -f.x).scale(1.8)).add(0, -1.1, 0);
			com.elementalweapons.spell.Vfx.beam(l, a, b, 0.12F, cut, 7, com.elementalweapons.spell.Vfx.DIAMOND);
			for (LivingEntity e : Fx.enemies(l, pos.add(0, 1, 0).add(f.scale(1.6)), 3.0)) {
				Vec3 d = e.position().subtract(pos).multiply(1, 0, 1);
				if (d.lengthSqr() > 0.01 && d.normalize().dot(f) < 0.1) continue;
				hurt(l, p, e, 4.5F * m);
				Fx.burst(l, FxOptions.of(FxOptions.SHARD, cut, 0.25F, 6), e.position().add(0, e.getBbHeight() * 0.6, 0), 4, 0.25, 0.08);
			}
			Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 1.5F);
			return;
		}
		// 2타: 돌진 연참
		java.util.Set<LivingEntity> cut1 = new java.util.LinkedHashSet<>();
		Vec3 start = pos.add(0, 1.1, 0);
		p.damageCooldownTime = 10; p.setInvulnerableTime(10);
		Fx.sound(l, pos, SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8F, 1.7F);
		Skills.run(l, p, a -> {
			if (a <= 3) Skills.launchSelf(p, new Vec3(f.x * 1.55, 0.04, f.z * 1.55));
			Vec3 c = p.position().add(0, 1.1, 0);
			if (a <= 4) {
				var rnd = l.getRandom();
				for (int k = 0; k < 2; k++)
					com.elementalweapons.spell.Vfx.slash(l, c.add(f.scale(0.8)), yaw + (rnd.nextFloat() - 0.5F) * 50, (rnd.nextFloat() - 0.5F) * 140, -90 + rnd.nextFloat() * 40, (rnd.nextBoolean() ? 1 : -1) * 170, 1.6F + rnd.nextFloat() * 0.6F, k == 0 ? cut : 0xFFFFFF, 6, 0);
				for (LivingEntity e : Fx.enemies(l, c.add(f), 2.4)) if (cut1.add(e)) { hurt(l, p, e, 3.5F * m); e.setDeltaMovement(e.getDeltaMovement().scale(0.2)); }
			}
			if (a == 5) com.elementalweapons.spell.Vfx.beam(l, start, c, 0.22F, cut, 10, com.elementalweapons.spell.Vfx.DIAMOND);
			if (a == 8) {   // 한 박자 늦게: 지나온 길의 적이 X자로 베임
				for (LivingEntity e : cut1) {
					if (!e.isAlive()) continue;
					Vec3 ec = e.position().add(0, e.getBbHeight() * 0.55, 0);
					com.elementalweapons.spell.Vfx.slash(l, ec, yaw, 50, -70, 140, 1.3F, cut, 7, 0);
					com.elementalweapons.spell.Vfx.slash(l, ec, yaw, -50, -70, 140, 1.3F, 0xFFFFFF, 7, 1);
					hurt(l, p, e, 4.5F * m);
					Fx.launch(e, 0, 0.25, 0);
				}
				if (!cut1.isEmpty()) Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_CRIT, 1F, 1.4F);
				return true;
			}
			return false;
		});
	}

	/** 3타 천참 결계: 제자리에서 칼을 휘몰아 몸 둘레에 공 모양으로 참격을 겹겹이 그어 안의 적을 계속 벰 → 마지막에 크게 휘둘러 날려 보냄 */
	private static void katanaCage(ServerLevel l, ServerPlayer p, Element el, int rgb, float m) {
		int cut = edge(rgb);
		final float R = 2.9F;
		p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 24, 1, false, false));
		Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.7F);
		Skills.run(l, p, a -> {
			Vec3 c = p.position().add(0, 1.0, 0);
			if (a < 18) {
				com.elementalweapons.spell.Vfx.slashCage(l, c, R, 4, 0, cut, 10);
				if (a % 3 == 0) {
					for (LivingEntity e : Fx.enemies(l, c, R + 0.8)) {
						Vec3 d = c.subtract(e.position().add(0, e.getBbHeight() * 0.5, 0));
						if (d.lengthSqr() > 1.4) { Vec3 v = d.normalize().scale(0.18); e.setDeltaMovement(v.x, Math.max(0.02, v.y), v.z); }
						hurt(l, p, e, 2.2F * m);
					}
					Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.5F + a * 0.02F);
				}
				if (a % 6 == 0) com.elementalweapons.spell.Vfx.ring(l, c.add(0, -0.9, 0), R * 0.6F, R * 1.15F, 0, 0.18F, cut, 8, true);
				return false;
			}
			if (a == 18) {   // 마무리: 크게 한 바퀴 휘둘러 날려 보낸 뒤, 앞으로 박차고 나가며 긴 칼빛을 남김
				Vec3 fl = Fx.flatLook(p);
				Skills.launchSelf(p, new Vec3(fl.x * 1.25, 0.32, fl.z * 1.25));
				com.elementalweapons.spell.Vfx.slash(l, c.add(fl.scale(2.2)), p.getYRot(), 72, -150, 260, 2.6F, cut, 11, 2);
				com.elementalweapons.spell.Vfx.slash(l, c, p.getYRot(), 0, 0, 360, R + 1.3F, cut, 10, 0);
				com.elementalweapons.spell.Vfx.slash(l, c.add(0, 0.25, 0), p.getYRot() + 40, 8, 0, -360, R + 0.9F, 0xFFFFFF, 9, 1);
				com.elementalweapons.spell.Vfx.ring(l, c, 0.6F, R + 3.5F, 0.4F, 0, cut, 12, false);
				for (LivingEntity e : Fx.enemies(l, c, R + 1.6)) {
					hurt(l, p, e, 7F * m);
					Vec3 d = e.position().subtract(p.position()).multiply(1, 0, 1);
					d = d.lengthSqr() < 1e-3 ? Fx.flatLook(p) : d.normalize();
					Fx.launch(e, d.x * 1.1, 0.45, d.z * 1.1);
					if (el != null) com.elementalweapons.spell.ElementEffects.strike(el, l, p, e.position());
				}
				Fx.burst(l, FxOptions.of(FxOptions.STAR, cut, 0.4F, 10), c, 16, 1.2, 0.2);
				Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.3F, 0.8F);
				Fx.sound(l, c, SoundEvents.TRIDENT_RIPTIDE_3.value(), 0.7F, 1.6F);
				Skills.noFall(l, p, 40);
				return true;
			}
			return true;
		});
	}

	/** 4타 낙뢰 내리치기: 3타로 지나온 경로를 따라 하늘에서 낙뢰가 차례로 내리꽂힘 */
	private static void spearThunder(ServerLevel l, ServerPlayer p, Element el, int rgb, float m) {
		java.util.List<Vec3> raw = PATH.remove(p.getUUID());
		java.util.List<Vec3> pts = new java.util.ArrayList<>();
		if (raw != null && raw.size() >= 2 && raw.get(raw.size() - 1).distanceTo(p.position()) < 6) {
			Vec3 last = null;
			for (Vec3 v : raw) if (last == null || v.distanceTo(last) >= 1.6) { pts.add(v); last = v; }
			if (pts.size() < 3) pts.add(p.position().add(Fx.flatLook(p).scale(2)));
		} else {
			Vec3 f = Fx.flatLook(p);
			for (int i = 1; i <= 5; i++) pts.add(p.position().add(f.scale(i * 1.6)));
		}
		float sg = LancerArts.surge(p);
		int bolt = 0xBFF8FF;
		java.util.Set<LivingEntity> hitAny = new java.util.HashSet<>();
		Fx.sound(l, p.position(), SoundEvents.TRIDENT_THUNDER.value(), 0.9F, 1.2F);
		Skills.run(l, p, a -> {
			if (a % 2 == 0 && a / 2 < pts.size()) {
				Vec3 at = pts.get(a / 2);
				Vec3 g = com.elementalweapons.boss.BossFx.groundNear(l, at.x, at.z, at.y, 4);
				Vec3 hitAt = g != null ? g : at;
				com.elementalweapons.spell.Vfx.beam(l, hitAt.add(0, 16, 0), hitAt, 0.8F, bolt, 14, com.elementalweapons.spell.Vfx.GROW | com.elementalweapons.spell.Vfx.TAPER);
				com.elementalweapons.spell.Vfx.beam(l, hitAt.add(0, 16, 0), hitAt, 0.35F, rgb, 12, com.elementalweapons.spell.Vfx.TAPER);
				ElementFx.groundRing(l, rgb, hitAt, 1.8, 1.5F, 8);
				Fx.burst(l, FxOptions.of(FxOptions.SHARD, bolt, 0.35F, 8), hitAt.add(0, 0.5, 0), 6, 0.6, 0.12);
				for (LivingEntity e : Fx.enemies(l, hitAt.add(0, 1, 0), 2.4)) {
					hurt(l, p, e, 6F * m * sg);
					if (hitAny.add(e) && el != null) com.elementalweapons.spell.ElementEffects.strike(el, l, p, e.position());
				}
				Fx.sound(l, hitAt, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.6F, 1.4F + (a % 6) * 0.05F);
			}
			if (a == pts.size() * 2 + 1) {   // 마지막: 창을 내리쳐 주변 강타
				Vec3 at = p.position();
				ElementFx.impact(l, el == null ? Element.ELECTRIC : el, at, 3);
				for (LivingEntity e : Fx.enemies(l, at.add(0, 1, 0), 3.2)) { hurt(l, p, e, 5F * m * sg); Fx.launch(e, 0, 0.5, 0); }
				Fx.sound(l, at, SoundEvents.MACE_SMASH_GROUND, 1F, 1.1F);
				return true;
			}
			return false;
		});
	}

	/** 공격 동작 길이(틱): 무기 기본 길이, 단 공격 속도가 빠르면 그만큼 짧게 (SwingSpeedMixin 과 같은 규칙) */
	public static int swingTicks(net.minecraft.world.entity.player.Player p, ItemStack st) {
		var an = st.get(net.minecraft.core.component.DataComponents.ATTACK_ANIMATION);
		int base = an == null ? 6 : an.duration();
		return Math.max(4, Math.min(base, Math.round(p.getCurrentItemAttackStrengthDelay())));
	}

	// ---------------- 근접 마무리 ----------------
	private static void hurt(ServerLevel l, ServerPlayer p, LivingEntity e, float dmg) {
		Fx.hurt(l, p, e, dmg);
		e.damageCooldownTime = 0;   // 바로 이어지는 일반 공격도 들어가게
	}

	private static void melee(ServerLevel l, ServerPlayer p, WeaponType t, Element el, int rgb, float m) {
		Vec3 look = Fx.flatLook(p), pos = p.position(), front = pos.add(look.scale(2.0));
		switch (t) {
			case SPEAR -> {   // 관통 돌격: 앞으로 짧게 내달리며 일직선의 적을 모두 꿰뚫음
				Skills.launchSelf(p, new Vec3(look.x * 1.3, 0.05, look.z * 1.3));
				Vec3 a = pos.add(0, 1.1, 0), b = a.add(look.scale(6.5));
				for (LivingEntity e : Fx.enemies(l, pos.add(look.scale(3)), 4.5)) {
					Vec3 c = e.position().add(0, e.getBbHeight() * 0.5, 0);
					Vec3 ab = b.subtract(a); double k = Math.max(0, Math.min(1, c.subtract(a).dot(ab) / ab.lengthSqr()));
					if (c.distanceTo(a.add(ab.scale(k))) < 1.4) { hurt(l, p, e, 7.5F * m * LancerArts.surge(p)); Fx.launch(e, look.x * 0.6, 0.15, look.z * 0.6); }
				}
				Fx.line(l, FxOptions.of(FxOptions.SHARD, rgb, 0.3F, 6), a, b, 0.4);
				Fx.at(l, FxOptions.of(FxOptions.SLASH, rgb, 2.0F, 6).facing(p.getYRot() + 90, 0, 0), a.add(look.scale(2.5)));
				Fx.sound(l, pos, SoundEvents.TRIDENT_THROW.value(), 1.1F, 1.3F);
			}
			case SWORD -> {   // 회전 베기
				for (LivingEntity e : Fx.enemies(l, pos.add(0, 1, 0), 3.8)) hurt(l, p, e, 6 * m);
				for (int k = 0; k < 3; k++) Fx.ring(l, FxOptions.of(FxOptions.SLASH, rgb, 0.9F, 8).facing((float) (k * 120), 999, 0), pos.add(0, 1 + k * 0.2, 0), 2.6, 10, k);
				Fx.sound(l, pos, SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 0.8F);
			}
			case DAGGER -> {   // 난도질: 앞의 적을 0.4초 동안 네 번 찌르고 출혈 4중첩 (뒤에서면 급소)
				var es = Fx.enemies(l, front.add(0, 1, 0), 2.6);
				if (!es.isEmpty()) {
					LivingEntity e = es.get(0);
					Skills.run(l, p, a -> {
						if (a % 2 == 0 && e.isAlive()) {
							DaggerArts.strike(l, p, e, 4.5F * m, a == 6);
							DaggerArts.bleed(l, p, e, 1);
							Fx.at(l, FxOptions.of(FxOptions.SLASH, a % 4 == 0 ? rgb : 0xFFFFFF, 0.9F, 4).facing(p.getYRot() + 90, 0, a * 40 - 120), e.position().add(0, 1.1, 0));
							Fx.sound(l, e.position(), SoundEvents.PLAYER_ATTACK_STRONG, 0.7F, 1.6F + a * 0.05F);
						}
						return a >= 6;
					});
				}
				Fx.sound(l, pos, SoundEvents.PLAYER_ATTACK_CRIT, 1F, 1.4F);
			}
			case GREATSWORD -> {   // 대지 가르기: 앞으로 뻗는 충격파
				for (int d = 1; d <= 7; d++) {
					Vec3 c = pos.add(look.scale(d));
					Fx.at(l, FxOptions.of(FxOptions.RING, rgb, 0.8F, 12).grow(1.6F).flat(), c.add(0, 0.1, 0));
					for (LivingEntity e : Fx.enemies(l, c.add(0, 0.8, 0), 1.6)) { hurt(l, p, e, 8 * m); Fx.launch(e, look.x * 0.6, 0.35, look.z * 0.6); }
				}
				Fx.sound(l, pos, SoundEvents.GENERIC_EXPLODE, 0.6F, 1.4F);
			}
			case HAMMER -> {   // 땅 울림: 주변을 띄우고 느리게
				for (LivingEntity e : Fx.enemies(l, pos, 4.5)) {
					hurt(l, p, e, 7 * m);
					Fx.launch(e, 0, 0.6, 0);
					e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
				}
				ElementFx.groundRing(l, rgb, pos.add(0, 0.1, 0), 4.5, 2.2F, 14);
				Fx.sound(l, pos, SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
			}
			case SCYTHE -> {   // 사신의 원무: 주변을 끌어당기며 크게 한 바퀴, 맞힌 수만큼 크게 회복
				int n = 0;
				for (LivingEntity e : Fx.enemies(l, pos.add(0, 1, 0), 5.0)) {
					Vec3 d = pos.subtract(e.position()).multiply(1, 0, 1);
					if (d.lengthSqr() > 1) d = d.normalize().scale(0.6);
					hurt(l, p, e, 10 * m); n++;
					Fx.launch(e, d.x, 0.2, d.z);
					Fx.line(l, FxOptions.of(FxOptions.SWIRL, 0x9A60FF, 0.4F, 12), e.position().add(0, 1, 0), p.position().add(0, 1, 0), 0.6);
				}
				if (n > 0) p.heal(Math.min(6, n * 1.5F));
				for (int k = 0; k < 4; k++) Fx.ring(l, FxOptions.of(FxOptions.SLASH, k % 2 == 0 ? 0xB080FF : rgb, 1.2F, 9).facing((float) (p.getYRot() + k * 90), 999, 0), pos.add(0, 1 + k * 0.1, 0), 3.2, 12, k);
				Fx.sound(l, pos, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.5F);
				Fx.sound(l, pos, SoundEvents.WITHER_SHOOT, 0.3F, 1.6F);
			}
			case SHIELD -> {   // 방패 강타: 앞으로 크게 밀치고 잠깐 단단해짐
				for (LivingEntity e : Fx.enemies(l, front.add(0, 1, 0), 2.6)) { hurt(l, p, e, 5 * m); Fx.launch(e, look.x * 1.5, 0.4, look.z * 1.5); }
				p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 0));
				Fx.burst(l, FxOptions.of(FxOptions.STAR, rgb, 0.6F, 10), front.add(0, 1, 0), 8, 0.4, 0.1);
				Fx.sound(l, pos, SoundEvents.SHIELD_BLOCK, 1F, 0.7F);
			}
			default -> { }
		}
		if (el != null) ElementFx.impact(l, el, front.add(0, 0.6, 0), 1.6);
	}

	/** 낫 기본 휘두르기: 앞쪽 반원을 함께 베고 조금 흡혈 */
	private static void crescent(ServerLevel l, ServerPlayer p, int rgb, float m) {
		Vec3 pos = p.position(), look = Fx.flatLook(p);
		int n = 0;
		for (LivingEntity e : Fx.enemies(l, pos.add(0, 1, 0), 3.8)) {
			Vec3 d = e.position().subtract(pos).multiply(1, 0, 1);
			if (d.lengthSqr() > 0.01 && d.normalize().dot(look) < 0.15) continue;
			hurt(l, p, e, 3.5F * m); n++;
		}
		if (n > 0) p.heal(Math.min(2, n * 0.5F));
		Fx.at(l, FxOptions.of(FxOptions.SLASH, rgb, 1.5F, 7).facing(p.getYRot(), 90, 0), pos.add(look.scale(1.2)).add(0, 1.1, 0));
	}

	// ---------------- 원거리 좌클릭 ----------------
	/** 시선을 따라가며 처음 닿는 적 (벽에 막힘) */
	private static LivingEntity ray(ServerLevel l, ServerPlayer p, double range, Vec3[] end) {
		Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
		HitResult block = l.clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		double max = block.getType() == HitResult.Type.MISS ? range : block.getLocation().distanceTo(eye);
		for (double d = 1; d <= max; d += 0.5) {
			Vec3 c = eye.add(look.scale(d));
			var es = Fx.enemies(l, c, 1.1);
			if (!es.isEmpty()) { end[0] = c; return es.get(0); }
		}
		end[0] = eye.add(look.scale(max));
		return null;
	}

	private static void staff(ServerLevel l, ServerPlayer p, Element el, int rgb, float m, boolean fin) {
		Vec3[] end = new Vec3[1];
		LivingEntity e = ray(l, p, 18, end);
		Fx.line(l, FxOptions.of(FxOptions.ORB, rgb, fin ? 0.35F : 0.22F, 8), p.getEyePosition().add(0, -0.3, 0), end[0], 0.5);
		if (fin) {
			for (LivingEntity t : Fx.enemies(l, end[0], 2.8)) hurt(l, p, t, 6 * m);
			if (el != null) ElementFx.impact(l, el, end[0], 2.2);
			else Fx.burst(l, FxOptions.of(FxOptions.STAR, rgb, 0.7F, 12), end[0], 10, 0.6, 0.1);
			Fx.sound(l, end[0], SoundEvents.FIREWORK_ROCKET_BLAST, 1F, 1.2F);
		} else {
			if (e != null) hurt(l, p, e, 3 * m);
			Fx.burst(l, FxOptions.of(FxOptions.SPARK, rgb, 0.4F, 8), end[0], 5, 0.2, 0.08);
			Fx.sound(l, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 1.6F);
		}
	}

	private static void book(ServerLevel l, ServerPlayer p, Element el, int rgb, float m, boolean fin) {
		if (fin) {   // 축복의 파동: 나와 주변 아군 회복 + 주변 적 피해
			for (var ally : l.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, p.getBoundingBox().inflate(6))) Fx.supportHeal(p, ally, 0.06F);
			for (LivingEntity t : Fx.enemies(l, p.position(), 4.5)) hurt(l, p, t, 4 * m);
			ElementFx.groundRing(l, 0xFFF2A0, p.position().add(0, 0.1, 0), 5, 2.4F, 16);
			Fx.burst(l, FxOptions.of(FxOptions.PETAL, 0xFFF2A0, 0.4F, 18), p.position().add(0, 1.2, 0), 16, 1.2, 0.04);
			Fx.sound(l, p.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, 1F, 1.4F);
			return;
		}
		Vec3[] end = new Vec3[1];
		LivingEntity e = ray(l, p, 16, end);
		Fx.line(l, FxOptions.of(FxOptions.STAR, 0xFFF2A0, 0.2F, 8), p.getEyePosition().add(0, -0.3, 0), end[0], 0.7);
		if (e != null) { hurt(l, p, e, 2.5F * m); Fx.supportHeal(p, p, 0.02F); }
		Fx.sound(l, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 1.9F);
	}

	private static void bow(ServerLevel l, ServerPlayer p, float m, boolean fin) {
		int n = fin ? 3 : 1;
		for (int i = 0; i < n; i++) {
			Arrow a = new Arrow(l, p, new ItemStack(net.minecraft.world.item.Items.ARROW), p.getMainHandItem());
			a.pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.DISALLOWED;
			float spread = (i - (n - 1) / 2F) * 6F;
			a.shootFromRotation(p, p.getXRot(), p.getYRot() + spread, 0, 2.4F, 1.0F);
			a.setBaseDamage(1.2 * m);
			l.addFreshEntity(a);
		}
		Fx.sound(l, p.position(), SoundEvents.ARROW_SHOOT, 1F, fin ? 0.9F : 1.3F);
	}
}
