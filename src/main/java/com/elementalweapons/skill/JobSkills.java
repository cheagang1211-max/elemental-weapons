package com.elementalweapons.skill;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.boss.ElementalBoss;
import com.elementalweapons.growth.Evolution;
import com.elementalweapons.growth.Jobs;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.Element;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.MagicCircle;
import com.elementalweapons.spell.SpellManager;

/** 전직 기술 (V키): 2차 전직 갈래마다 하나, 3차에 '각성'으로 더 크고 강해짐 */
public final class JobSkills {
	private JobSkills() {}

	public static final int SLOT = 3;
	private static final Map<UUID, Long> READY = new HashMap<>();

	public static int cooldown(int stage) { return stage >= 3 ? 320 : 400; }

	/** 대기시간 초기화 (테스트·현자 초기화용) */
	public static void resetCooldown(UUID id) { READY.remove(id); }

	public static void cast(ServerPlayer p) {
		Jobs.Data d = Jobs.get(p);
		int cls = ModGrowth.get(p).cls();
		int el = Evolution.element(p);
		if (d.stage() < 2 || d.branch() == 0 || cls <= 0 || el < 0) {
			p.sendOverlayMessage(Component.literal("V 기술은 " + Jobs.LV2 + "레벨 2차 전직 후에 열립니다 (천공성 전직 교관)").withStyle(ChatFormatting.GOLD));
			return;
		}
		ServerLevel l = (ServerLevel) p.level();
		long now = l.getGameTime();
		Long r = READY.get(p.getUUID());
		if (r != null && r > now) {
			p.sendOverlayMessage(Component.literal(Jobs.skill(cls, d.branch(), d.stage()) + " 대기 " + String.format("%.1f", (r - now) / 20.0) + "초").withStyle(ChatFormatting.GRAY));
			return;
		}
		boolean awake = d.stage() >= 3;
		float m = SkillInfo.tierMult(SkillInfo.tier(ModGrowth.get(p).level())) * (awake ? 1.1F : 1F);   // 전직 단계 보너스는 Fx.hurt에서 곱해짐
		Element e = Element.values()[el];
		boolean ok;
		try { ok = run(l, p, cls, d.branch(), awake, e, m); }
		catch (Throwable t) { com.elementalweapons.ElementalWeaponsMod.LOGGER.error("[JOB] 기술 오류", t); ok = false; }
		if (!ok) return;
		int cd = (int) Math.round(cooldown(d.stage()) * (1 - ModGrowth.paragon(p).cooldownCut()));
		if (cls == 13) cd = ChronoArts.cut(p, cd);
		READY.put(p.getUUID(), now + cd);
		SkillNet.sendCooldown(p, SLOT, cd);
		p.sendOverlayMessage(Component.literal("✦ " + Jobs.skill(cls, d.branch(), d.stage())).withStyle(st -> st.withColor(com.elementalweapons.item.PlayerClass.elementColor(cls, el, 0xFFFFFF)).withBold(true)));
		com.elementalweapons.spell.WeaponVisual.announce(p, cls == 13 ? 453 : cls == 14 ? 463 : cls == 15 ? 473 : 200 + (cls + d.branch()) % 4);
	}

	/** 남은 대기시간을 k배로 줄임 (시간 가속) */
	static void hasten(ServerPlayer p, float k) {
		Long r = READY.get(p.getUUID()); long now = p.level().getGameTime();
		if (r != null && r > now) { int left = Math.round((r - now) * k); READY.put(p.getUUID(), now + left); SkillNet.sendCooldown(p, SLOT, left); }
	}

	private static void hurt(ServerLevel l, Player p, LivingEntity e, float dmg) { Fx.hurt(l, p, e, dmg); e.damageCooldownTime = 0; }

	private static int area(ServerLevel l, Player p, Vec3 c, double r, float dmg) {
		int n = 0;
		for (LivingEntity e : Fx.enemies(l, c, r)) { hurt(l, p, e, dmg); n++; }
		return n;
	}

	private static void circle(ServerLevel l, Player p, Element e, Vec3 c, double r, int dur, boolean awake) {
		if (awake) SpellManager.add(new MagicCircle(l, p, e, c.add(0, 0.1, 0), r, dur, true));
		else ElementFx.rune(l, ElementFx.color(e), c.add(0, 0.1, 0), r, Math.min(dur, 40), 4F);
	}

	private static boolean run(ServerLevel l, ServerPlayer p, int cls, int b, boolean awake, Element e, float m) {
		Vec3 pos = p.position(), look = Fx.flatLook(p), chest = pos.add(0, 1, 0);
		int c1 = ElementFx.color(e);
		switch (cls * 10 + b) {
			case 141, 142 -> { return DragonArts.job(l, p, b, awake, m); }
			case 151, 152 -> { return SpaceArts.job(l, p, b, awake, m); }
			case 131, 132 -> { return ChronoArts.job(l, p, b, awake, m); }
			case 11 -> {   // 원소술사: 원소 폭격 — 하늘에서 원소 덩어리가 연달아 떨어짐
				Vec3 tg = Fx.lookPoint(p, 30);
				SpellManager.add(new MagicCircle(l, p, e, tg.add(0, 12, 0), awake ? 8 : 6, 60, false));
				int n = awake ? 9 : 5;
				Skills.run(l, p, a -> {
					if (a % 6 == 0 && a / 6 < n) {
						var rnd = l.getRandom();
						Vec3 hitAt = tg.add((rnd.nextDouble() - 0.5) * 8, 0, (rnd.nextDouble() - 0.5) * 8);
						Fx.line(l, ElementFx.dust(e, 1.6F), hitAt.add(0, 12, 0), hitAt, 0.4);
						ElementFx.impact(l, e, hitAt, 3);
						area(l, p, hitAt.add(0, 1, 0), 3.5, 7 * m);
						Fx.sound(l, hitAt, SoundEvents.GENERIC_EXPLODE, 0.6F, 1.3F);
					}
					return a >= n * 6 + 2;
				});
			}
			case 12 -> {   // 소환술사: 원소 정령 소환 — 주위를 도는 정령이 적을 쏨
				int spirits = awake ? 4 : 2;
				if (awake) SpellManager.add(new MagicCircle(l, p, e, pos.add(0, 0.1, 0), 4, 40, false));
				Skills.run(l, p, a -> {
					Vec3 cc = p.position().add(0, 1.6, 0);
					for (int k = 0; k < spirits; k++) {
						double ang = a * 0.15 + k * Math.PI * 2 / spirits;
						Vec3 sp = cc.add(Math.cos(ang) * 1.6, Math.sin(a * 0.2 + k) * 0.3, Math.sin(ang) * 1.6);
						ElementFx.orb(l, e, sp, 0.3);
						if ((a + k * 4) % 14 == 0) {
							List<LivingEntity> es = Fx.enemies(l, sp, 14);
							if (!es.isEmpty()) {
								LivingEntity t = es.get(l.getRandom().nextInt(es.size()));
								Fx.line(l, ElementFx.dust(e, 0.8F), sp, t.position().add(0, t.getBbHeight() / 2, 0), 0.4);
								hurt(l, p, t, 3.5F * m);
							}
						}
					}
					return a >= 200;
				});
				Fx.sound(l, pos, SoundEvents.EVOKER_PREPARE_SUMMON, 1F, 1.3F);
			}
			case 21 -> {   // 광전사: 광폭화
				int dur = awake ? 240 : 160;
				p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, dur, awake ? 2 : 1));
				p.addEffect(new MobEffectInstance(MobEffects.SPEED, dur, 1));
				p.addEffect(new MobEffectInstance(MobEffects.HASTE, dur, 1));
				area(l, p, chest, 5, 5 * m);
				ElementFx.groundRing(l, c1, pos.add(0, 0.1, 0), 5, 2F, 14);
				Fx.burst(l, ElementFx.particle(e), chest, 40, 0.8, 0.2);
				Skills.run(l, p, a -> { if (a % 5 == 0) Fx.burst(l, ElementFx.dust(e, 1.0F), p.position().add(0, 1, 0), 4, 0.4, 0.03); return a >= dur; });
				Fx.sound(l, pos, SoundEvents.RAVAGER_ROAR, 1F, 1.2F);
			}
			case 22 -> {   // 검귀: 검기 폭풍 — 부채꼴로 검기를 연달아 날려 멀리까지 벰
				int waves = awake ? 3 : 2, lines = awake ? 7 : 5;
				circle(l, p, e, pos, 3, 30, awake);
				Set<LivingEntity> hitSet = new HashSet<>();
				Skills.run(l, p, a -> {
					int w = a / 6;
					if (a % 6 == 0 && w < waves) { hitSet.clear(); Fx.sound(l, pos, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.7F + w * 0.15F); }
					if (w < waves) {
						double d = 1.5 + (a % 6) * 2.6;
						for (int k = 0; k < lines; k++) {
							double ang = Math.atan2(look.z, look.x) + (k - (lines - 1) / 2.0) * 0.16 + (w % 2 == 0 ? 0 : 0.08);
							Vec3 at = chest.add(Math.cos(ang) * d, 0, Math.sin(ang) * d);
							Fx.at(l, ElementFx.dust(e, 1.5F), at);
							Fx.at(l, ElementFx.particle(e), at.add(0, 0.3, 0));
							for (LivingEntity t : Fx.enemies(l, at, 1.6)) if (hitSet.add(t)) { hurt(l, p, t, 8 * m); if (a % 6 == 5) com.elementalweapons.spell.ElementEffects.strike(e, l, p, t.position()); }
						}
					}
					return a >= waves * 6;
				});
			}
			case 91 -> {   // 질풍 창기병: 천공 쇄도 — 바라보는 방향(공중 포함)으로 연속 돌진 (돌진마다 시선을 다시 읽어 방향을 꺾을 수 있음) → 마지막에 거대한 창이 내리꽂힘
				int dashes = awake ? 4 : 3;
				Set<LivingEntity> hit = new HashSet<>();
				java.util.List<Vec3> trail = new java.util.ArrayList<>();
				trail.add(chest);
				Vec3[] dir = {p.getLookAngle()};
				p.setInvulnerableTime(dashes * 8 + 10); p.damageCooldownTime = dashes * 8 + 10;
				circle(l, p, e, pos, 3, 20, awake);
				Skills.run(l, p, a -> {
					int k = a / 8, t = a % 8;
					if (k < dashes) {
						if (t == 0) {
							dir[0] = p.getLookAngle(); hit.clear();
							Fx.sound(l, p.position(), k == dashes - 1 ? SoundEvents.TRIDENT_RIPTIDE_3.value() : SoundEvents.TRIDENT_RIPTIDE_1.value(), 1F, 1.1F + k * 0.15F);
						}
						if (t <= 4) Skills.launchSelf(p, dir[0].scale(2.0));
						else Skills.launchSelf(p, p.getDeltaMovement().scale(0.3));
						Vec3 c = p.position().add(0, 1.1, 0);
						Fx.burst(l, ElementFx.particle(e), c, 4, 0.35, 0.03);
						Fx.at(l, com.elementalweapons.fx.FxOptions.of(com.elementalweapons.fx.FxOptions.SLASH, c1, 1.6F, 4).facing(p.getYRot() + 90, 0, 0), c.add(dir[0]));
						for (LivingEntity tg : Fx.enemies(l, c.add(dir[0]), 2.6)) if (hit.add(tg)) { hurt(l, p, tg, 7 * m); Fx.launch(tg, dir[0].x * 0.5, 0.3, dir[0].z * 0.5); }
						if (t == 5) {
							Vec3 from = trail.get(trail.size() - 1);
							trail.add(c);
							com.elementalweapons.spell.Vfx.beam(l, from, c, awake ? 1.0F : 0.8F, 0x7FF0FF, 14, com.elementalweapons.spell.Vfx.DIAMOND);
							com.elementalweapons.spell.Vfx.beam(l, from, c, 0.35F, c1, 12, com.elementalweapons.spell.Vfx.DIAMOND);
						}
						return false;
					}
					if (a == dashes * 8 + 2) {
						Vec3 g = com.elementalweapons.boss.BossFx.groundNear(l, p.getX(), p.getZ(), p.getY(), 8);
						Vec3 at = g == null ? p.position() : g;
						double r = awake ? 5.5 : 4.5;
						com.elementalweapons.spell.Vfx.beam(l, at.add(0, 20, 0), at, awake ? 2.2F : 1.7F, 0x7FF0FF, 16, com.elementalweapons.spell.Vfx.GROW | com.elementalweapons.spell.Vfx.TAPER | com.elementalweapons.spell.Vfx.DIAMOND);
						com.elementalweapons.spell.Vfx.beam(l, at.add(0, 20, 0), at, 0.8F, c1, 14, com.elementalweapons.spell.Vfx.TAPER);
						com.elementalweapons.spell.Vfx.ring(l, at.add(0, 0.5, 0), 0.8F, (float) r + 2, 0.7F, 0, 0x7FF0FF, 14, false);
						ElementFx.impact(l, e, at, r);
						for (LivingEntity tg : Fx.enemies(l, at.add(0, 1, 0), r)) { hurt(l, p, tg, (awake ? 18 : 13) * m); Fx.launch(tg, 0, 0.8, 0); com.elementalweapons.spell.ElementEffects.strike(e, l, p, tg.position()); }
						// 지나온 길도 차례로 폭발
						for (int i = 1; i < trail.size(); i++) { Vec3 q = trail.get(i); ElementFx.impact(l, e, q.add(0, -1, 0), 2); area(l, p, q, 2.4, 5 * m); }
						com.elementalweapons.spell.CombatFxNet.shake(l, at, 16, 1.0F);
						Fx.sound(l, at, SoundEvents.TRIDENT_THUNDER.value(), 1.4F, 0.9F);
						p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 80, 1));
						return true;
					}
					return false;
				});
				Skills.noFall(l, p, dashes * 8 + 60);
			}
			case 92 -> {   // 잔상 기동병: 천창 난무 — 하늘에 잔상의 창들이 원을 그리며 늘어섰다가 소용돌이처럼 차례로 내리꽂히고, 마지막에 본체가 중심으로 꽂힘
				int n = awake ? 14 : 9;
				net.minecraft.world.phys.HitResult hr = p.pick(20, 1F, false);
				Vec3 aim = hr.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? pos.add(look.scale(10)) : hr.getLocation();
				Vec3 g0 = com.elementalweapons.boss.BossFx.groundNear(l, aim.x, aim.z, aim.y, 10);
				final Vec3 cen = g0 == null ? pos.add(look.scale(8)) : g0;
				double R = awake ? 6 : 5;
				com.elementalweapons.spell.Vfx.circle(l, cen, (float) R + 1, c1, 50, false);
				ElementFx.rune(l, 0x7FF0FF, cen.add(0, 0.1, 0), R, 50, 3F);
				Fx.sound(l, cen, SoundEvents.BEACON_ACTIVATE, 1F, 1.6F);
				Skills.run(l, p, a -> {
					// 0~9: 하늘에 창이 늘어섬 (빛 기둥 예고)
					if (a < 10 && a % 2 == 0) for (int k = 0; k < n; k++) {
						double ang = k * Math.PI * 2 / n;
						Vec3 top = cen.add(Math.cos(ang) * R, 9, Math.sin(ang) * R);
						Fx.burst(l, com.elementalweapons.fx.FxOptions.of(com.elementalweapons.fx.FxOptions.SHARD, 0x7FF0FF, 0.35F, 6), top, 1, 0.05, 0);
					}
					// 10~: 소용돌이 순서로 하나씩 내리꽂힘 (안쪽으로 감겨 들어감)
					if (a >= 10 && (a - 10) % 2 == 0 && (a - 10) / 2 < n) {
						int k = (a - 10) / 2;
						double ang = k * Math.PI * 2 / n, rr = R * (1 - 0.55 * k / n);
						Vec3 hit = cen.add(Math.cos(ang) * rr, 0, Math.sin(ang) * rr);
						Vec3 gg = com.elementalweapons.boss.BossFx.groundNear(l, hit.x, hit.z, cen.y, 4);
						if (gg != null) hit = gg;
						Vec3 top = hit.add(Math.cos(ang) * 2, 10, Math.sin(ang) * 2);
						com.elementalweapons.spell.Vfx.beam(l, top, hit, 0.6F, 0x7FF0FF, 10, com.elementalweapons.spell.Vfx.DIAMOND | com.elementalweapons.spell.Vfx.GROW);
						com.elementalweapons.spell.Vfx.beam(l, top, hit, 0.25F, c1, 9, com.elementalweapons.spell.Vfx.DIAMOND);
						ElementFx.groundRing(l, c1, hit, 1.6, 1.4F, 8);
						for (LivingEntity tg : Fx.enemies(l, hit.add(0, 1, 0), 2.4)) {
							hurt(l, p, tg, (awake ? 6.5F : 5) * m);
							Vec3 in = cen.subtract(tg.position()).multiply(1, 0, 1);
							if (in.lengthSqr() > 1) Fx.launch(tg, in.normalize().x * 0.35, 0.1, in.normalize().z * 0.35);   // 중심으로 몰아넣음
						}
						Fx.sound(l, hit, SoundEvents.TRIDENT_HIT, 0.8F, 1.2F + (k % 5) * 0.1F);
					}
					int end = 10 + n * 2 + 4;
					if (a == end - 4) { Vec3 up = cen.add(0, 6, 0); if (l.noCollision(p, p.getBoundingBox().move(up.subtract(p.position())))) { p.teleportTo(up.x, up.y, up.z); Skills.launchSelf(p, new Vec3(0, -2.5, 0)); } }
					if (a == end) {
						double r = awake ? 5.5 : 4.5;
						com.elementalweapons.spell.Vfx.beam(l, cen.add(0, 18, 0), cen, awake ? 2.0F : 1.6F, 0x7FF0FF, 16, com.elementalweapons.spell.Vfx.GROW | com.elementalweapons.spell.Vfx.TAPER | com.elementalweapons.spell.Vfx.DIAMOND);
						ElementFx.impact(l, e, cen, r);
						com.elementalweapons.spell.Vfx.rocks(l, cen, 3, 10, 30);
						for (LivingEntity tg : Fx.enemies(l, cen.add(0, 1, 0), r)) { hurt(l, p, tg, (awake ? 17 : 12) * m); Fx.launch(tg, 0, 0.7, 0); com.elementalweapons.spell.ElementEffects.strike(e, l, p, tg.position()); }
						com.elementalweapons.spell.CombatFxNet.shake(l, cen, 16, 1.1F);
						Fx.sound(l, cen, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4F, 1.0F);
						return true;
					}
					return false;
				});
				Skills.noFall(l, p, 10 + n * 2 + 60);
			}
			case 111, 112 -> { return BrawlerArts.job(l, p, b, awake, e, m); }
			case 121, 122 -> { return GunnerArts.job(l, p, b, awake, e, m); }
			case 101 -> {   // 발도술사: 섬광 발도 — 칼을 거두고 잠깐 기를 모은 뒤, 바라보는 쪽으로 한 줄기 빛이 되어 꿰뚫고 지나감 → 지나온 길 전체가 한 박자 늦게 베임 (각성: 왕복)
				int passes = awake ? 2 : 1;
				int cut = Combo.edgeColor(c1);
				p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 10, 5, false, false));
				com.elementalweapons.spell.Vfx.ring(l, chest.add(0, -0.9, 0), 3.0F, 0.4F, 0, 0.3F, cut, 10, true);
				Fx.sound(l, pos, SoundEvents.ARMOR_EQUIP_IRON, 1.2F, 1.4F);
				Set<LivingEntity> marked = new java.util.LinkedHashSet<>();
				final Vec3 dir0 = look;
				Skills.run(l, p, a -> {
					if (a >= 10 && (a - 10) % 6 == 0 && (a - 10) / 6 < passes) {
						int k = (a - 10) / 6;
						Vec3 dir = k % 2 == 0 ? dir0 : dir0.scale(-1);
						Vec3 from = p.position();
						Vec3 to = Skills.safeBlink(l, p, dir, awake ? 18 : 14);
						Vec3 a0 = from.add(0, 1, 0), b0 = to.add(0, 1, 0), ab = b0.subtract(a0);
						for (LivingEntity t : Fx.enemies(l, a0.add(ab.scale(0.5)), ab.length() * 0.5 + 3)) {
							Vec3 cp = t.position().add(0, t.getBbHeight() * 0.5, 0);
							double tt = ab.lengthSqr() < 1e-4 ? 0 : Math.max(0, Math.min(1, cp.subtract(a0).dot(ab) / ab.lengthSqr()));
							if (cp.distanceTo(a0.add(ab.scale(tt))) < 2.4 + t.getBbWidth() * 0.5) marked.add(t);
						}
						p.teleportTo(to.x, to.y, to.z); p.resetFallDistance(); p.setInvulnerableTime(12);
						com.elementalweapons.spell.Vfx.beam(l, a0, b0, 0.45F, cut, 16, com.elementalweapons.spell.Vfx.DIAMOND);
						com.elementalweapons.spell.Vfx.beam(l, a0, b0, 1.4F, c1, 10, com.elementalweapons.spell.Vfx.DIAMOND);
						Fx.sound(l, from, SoundEvents.TRIDENT_RIPTIDE_2.value(), 1.2F, 1.6F);
					}
					int last = 10 + (passes - 1) * 6 + 8;
					if (a == last) {
						float yaw = p.getYRot();
						for (LivingEntity t : marked) {
							if (!t.isAlive()) continue;
							Vec3 ec = t.position().add(0, t.getBbHeight() * 0.55, 0);
							com.elementalweapons.spell.Vfx.slashCage(l, ec, 1.7F, 5, 4, cut, 8);
							hurt(l, p, t, 22 * m); Fx.launch(t, 0, 0.5, 0);
							com.elementalweapons.spell.ElementEffects.strike(e, l, p, t.position());
						}
						Fx.sound(l, p.position(), SoundEvents.ARMOR_EQUIP_IRON, 1.4F, 1.9F);
						Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_CRIT, 1.4F, 0.9F);
						return true;
					}
					return false;
				});
			}
			case 102 -> {   // 이도류 검객: 천참 결계 — 바라본 곳에 거대한 베기 결계를 펼쳐 2초 동안 안의 모든 것을 끝없이 벰 (각성: 더 넓고 길게, 끝에 십자 대참격)
				int cut = Combo.edgeColor(c1);
				net.minecraft.world.phys.HitResult hr = p.pick(18, 1F, false);
				Vec3 aim = hr.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? pos.add(look.scale(8)) : hr.getLocation();
				Vec3 g0 = com.elementalweapons.boss.BossFx.groundNear(l, aim.x, aim.z, aim.y, 10);
				final Vec3 cen = (g0 == null ? pos.add(look.scale(7)) : g0).add(0, 1.6, 0);
				final float R = awake ? 6.5F : 5F;
				int dur = awake ? 50 : 40;
				com.elementalweapons.spell.Vfx.circle(l, cen.add(0, -1.5, 0), R + 0.5F, cut, dur + 10, false);
				Fx.sound(l, cen, SoundEvents.BEACON_ACTIVATE, 1F, 1.8F);
				Skills.run(l, p, a -> {
					if (a < dur) {
						com.elementalweapons.spell.Vfx.slashCage(l, cen, R, 3, 0, a % 2 == 0 ? cut : c1, 8);
						if (a % 4 == 0) {
							for (LivingEntity t : Fx.enemies(l, cen, R + 1)) {
								Vec3 d = cen.subtract(t.position().add(0, t.getBbHeight() * 0.5, 0));
								if (d.lengthSqr() > 2) { Vec3 v = d.normalize().scale(0.2); t.setDeltaMovement(v.x, Math.max(0.03, v.y), v.z); }
								hurt(l, p, t, 4.5F * m);
							}
							Fx.sound(l, cen, SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.2F + (a % 12) * 0.05F);
						}
						return false;
					}
					float yaw = p.getYRot();
					com.elementalweapons.spell.Vfx.slash(l, cen, yaw, 90, -90, 180, R + 2.5F, 0xFFFFFF, 12, 0);
					com.elementalweapons.spell.Vfx.slash(l, cen, yaw + 90, 90, -90, 180, R + 2.5F, cut, 12, 2);
					for (LivingEntity t : Fx.enemies(l, cen, R + 2)) {
						hurt(l, p, t, (awake ? 24 : 16) * m);
						Fx.launch(t, 0, 0.7, 0);
						com.elementalweapons.spell.ElementEffects.strike(e, l, p, t.position());
					}
					com.elementalweapons.spell.CombatFxNet.shake(l, cen, 18, 0.9F);
					Fx.sound(l, cen, SoundEvents.PLAYER_ATTACK_CRIT, 1.6F, 0.6F);
					return true;
				});
			}
			case 81 -> {   // 파쇄자: 지맥 파쇄 — 앞으로 땅이 갈라지며 적을 띄움
				int lines = awake ? 3 : 1;
				Set<LivingEntity> once = new HashSet<>();
				circle(l, p, e, pos, 3, 30, awake);
				Skills.run(l, p, a -> {
					if (a % 2 == 0 && a / 2 < 9) {
						double d = 2 + a / 2 * 1.4;
						for (int k = 0; k < lines; k++) {
							double ang = Math.atan2(look.z, look.x) + (k - (lines - 1) / 2.0) * 0.45;
							Vec3 at = pos.add(Math.cos(ang) * d, 0, Math.sin(ang) * d);
							ElementFx.impact(l, e, at, 1.5);
							for (LivingEntity t : Fx.enemies(l, at.add(0, 1, 0), 2.2)) if (once.add(t)) { hurt(l, p, t, 7 * m); Fx.launch(t, 0, 1.0, 0); }
						}
						Fx.sound(l, pos.add(look.scale(d)), SoundEvents.GENERIC_EXPLODE, 0.4F, 0.7F);
					}
					return a >= 18;
				});
			}
			case 31 -> {   // 성기사: 신성 결계
				double r = awake ? 9 : 6;
				Vec3 cc = pos;
				SpellManager.add(new MagicCircle(l, p, e, cc.add(0, 0.1, 0), r, 160, false));
				Skills.run(l, p, a -> {
					if (a % 20 == 0) {
						for (Player q : l.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(cc, cc).inflate(r))) {
							q.heal(2);
							q.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 30, awake ? 1 : 0));
						}
						area(l, p, cc.add(0, 1, 0), r, 2.5F * m);
					}
					return a >= 160;
				});
				Fx.sound(l, pos, SoundEvents.BEACON_ACTIVATE, 1.2F, 1.2F);
			}
			case 32 -> {   // 용기사: 용의 숨결 — 앞으로 2초 동안 원소의 숨결을 내뿜음 (각성: 더 넓고 길게, 끝에 폭발)
				int dur = awake ? 50 : 36;
				double width = awake ? 0.55 : 0.42, range = awake ? 11 : 8;
				Skills.run(l, p, a -> {
					Vec3 eye = p.getEyePosition().add(0, -0.2, 0), dir = p.getLookAngle();
					for (int k = 0; k < 5; k++) {
						double d = 1 + l.getRandom().nextDouble() * range;
						Vec3 side = dir.cross(new Vec3(0, 1, 0)).normalize().scale((l.getRandom().nextDouble() - 0.5) * d * width * 2);
						Vec3 at = eye.add(dir.scale(d)).add(side).add(0, (l.getRandom().nextDouble() - 0.5) * d * width, 0);
						Fx.at(l, ElementFx.particle(e), at);
						if (k < 2) Fx.at(l, ElementFx.dust(e, 1.6F), at);
					}
					if (a % 4 == 0) {
						for (LivingEntity t : Fx.enemies(l, eye.add(dir.scale(range / 2)), range / 2 + 1.5)) {
							Vec3 to = t.position().add(0, t.getBbHeight() / 2, 0).subtract(eye);
							double along = to.dot(dir);
							if (along > 0 && along < range && to.subtract(dir.scale(along)).length() < 1 + along * width) {
								hurt(l, p, t, 2.6F * m);
								if (a % 12 == 0) com.elementalweapons.spell.ElementEffects.strike(e, l, p, t.position());
							}
						}
						Fx.sound(l, eye, SoundEvents.FIRECHARGE_USE, 0.5F, 0.6F + l.getRandom().nextFloat() * 0.3F);
					}
					if (a == dur && awake) { Vec3 endp = Fx.lookPoint(p, (int) range); ElementFx.impact(l, e, endp, 4); area(l, p, endp.add(0, 1, 0), 4, 8 * m); }
					return a >= dur;
				});
				Fx.sound(l, pos, SoundEvents.ENDER_DRAGON_GROWL, 0.8F, 1.4F);
			}
			case 41 -> {   // 그림자: 그림자 분신 — 적 사이를 순간 이동하며 벰
				List<LivingEntity> es = Fx.enemies(l, chest, 12);
				if (es.isEmpty()) { p.sendOverlayMessage(Component.literal("주변에 적이 없습니다").withStyle(ChatFormatting.GRAY)); return false; }
				int hits = awake ? 7 : 4;
				Vec3 start = pos;
				Skills.run(l, p, a -> {
					if (a % 3 == 0 && a / 3 < hits) {
						List<LivingEntity> cur = Fx.enemies(l, start.add(0, 1, 0), 12);
						if (!cur.isEmpty()) {
							LivingEntity t = cur.get((a / 3) % cur.size());
							Vec3 from = p.position().add(0, 1, 0);
							Vec3 to = t.position().add(t.getLookAngle().multiply(1, 0, 1).scale(-1.2));
							p.teleportTo(to.x, t.getY(), to.z);
							Fx.line(l, ElementFx.dust(e, 1.1F), from, p.position().add(0, 1, 0), 0.4);
							hurt(l, p, t, 6 * m);
						}
					}
					if (a == hits * 3 + 1) { p.teleportTo(start.x, start.y, start.z); p.resetFallDistance(); return true; }
					return false;
				});
				Fx.sound(l, pos, SoundEvents.ENDERMAN_TELEPORT, 1F, 0.8F);
			}
			case 42 -> {   // 칼날무희: 칼날 폭풍
				double r = awake ? 5 : 4;
				p.addEffect(new MobEffectInstance(MobEffects.SPEED, 70, 2));
				circle(l, p, e, pos, r, 60, awake);
				Skills.run(l, p, a -> {
					Vec3 cc = p.position().add(0, 1, 0);
					for (int k = 0; k < 6; k++) {
						double ang = a * 0.5 + k * Math.PI / 3;
						Fx.at(l, ElementFx.dust(e, 1.0F), cc.add(Math.cos(ang) * r * 0.7, 0, Math.sin(ang) * r * 0.7));
					}
					if (a % 5 == 0) area(l, p, cc, r, (awake ? 3 : 2) * m);
					return a >= 60;
				});
				Fx.sound(l, pos, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.5F);
			}
			case 51 -> {   // 사제: 대치유
				SpellManager.add(new MagicCircle(l, p, e, pos.add(0, 0.1, 0), awake ? 8 : 6, 50, false));
				for (Player q : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(10))) {
					Fx.supportHeal(p, q, 0.35F);
					q.addEffect(new MobEffectInstance(MobEffects.REGENERATION, q == p ? 100 : 200, 1));
					q.removeEffect(MobEffects.POISON); q.removeEffect(MobEffects.WITHER); q.removeEffect(MobEffects.SLOWNESS); q.removeEffect(MobEffects.WEAKNESS);
					if (awake) q.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
					for (double y = 0; y < 4; y += 0.4) Fx.at(l, ElementFx.dust(e, 1.0F), q.position().add(0, y, 0));
				}
				Fx.sound(l, pos, SoundEvents.BEACON_POWER_SELECT, 1.2F, 1.6F);
			}
			case 52 -> {   // 음유시인: 전투의 노래
				int amp = awake ? 1 : 0;
				circle(l, p, e, pos, awake ? 10 : 8, 60, awake);
				for (Player q : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(12))) {
					q.addEffect(new MobEffectInstance(MobEffects.SPEED, 300, amp));
					q.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 300, amp));
					q.addEffect(new MobEffectInstance(MobEffects.HASTE, 300, amp));
				}
				for (LivingEntity t : Fx.enemies(l, chest, 8)) {
					t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 160, 1 + amp));
					t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, amp));
				}
				Skills.run(l, p, a -> { if (a % 4 == 0) Fx.ring(l, ElementFx.dust(e, 0.8F), p.position().add(0, 2.2, 0), 1.2, 6, a * 0.2); return a >= 60; });
				Fx.sound(l, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 1.2F);
			}
			case 61 -> {   // 영혼 수확자: 영혼 수확 — 끌어모아 베고 처형
				double r = awake ? 12 : 8;
				SpellManager.add(new MagicCircle(l, p, e, pos.add(0, 0.1, 0), r * 0.7, 30, false));
				for (LivingEntity t : Fx.enemies(l, chest, r)) {
					Vec3 dd = pos.subtract(t.position()).multiply(1, 0, 1);
					if (dd.lengthSqr() > 1) dd = dd.normalize().scale(Math.min(1.6, dd.length() * 0.25));
					Fx.launch(t, dd.x, 0.25, dd.z);
				}
				Skills.run(l, p, a -> {
					if (a == 10) {
						int n = 0;
						for (LivingEntity t : Fx.enemies(l, p.position().add(0, 1, 0), 5)) {
							if (awake && !(t instanceof ElementalBoss) && t.getHealth() < t.getMaxHealth() * 0.15F) t.kill(l);   // 각성: 처형
							else hurt(l, p, t, 9 * m);
							n++;
						}
						p.heal(Math.min(10, n * 2));
						Fx.ring(l, ElementFx.dust(e, 1.4F), p.position().add(0, 1, 0), 4, 36, 0);
						Fx.sound(l, p.position(), SoundEvents.WITHER_SHOOT, 0.6F, 0.7F);
						return true;
					}
					return false;
				});
			}
			case 62 -> {   // 저주술사: 재앙의 낙인
				List<LivingEntity> es = Fx.enemies(l, chest, 10);
				if (es.isEmpty()) { p.sendOverlayMessage(Component.literal("주변에 적이 없습니다").withStyle(ChatFormatting.GRAY)); return false; }
				circle(l, p, e, pos, 6, 40, awake);
				for (LivingEntity t : es) {
					t.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1));
					t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
					t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 120, 1));
				}
				Skills.run(l, p, a -> {
					if (a % 20 == 0) for (LivingEntity t : es) if (t.isAlive()) {
						hurt(l, p, t, 3 * m);
						Fx.ring(l, ElementFx.dust(e, 0.7F), t.position().add(0, t.getBbHeight() + 0.3, 0), 0.5, 8, a);
					}
					if (a == 120 && awake) for (LivingEntity t : es) if (t.isAlive()) { ElementFx.impact(l, e, t.position(), 2.5); area(l, p, t.position().add(0, 1, 0), 3, 6 * m); }
					return a >= 120;
				});
				Fx.sound(l, pos, SoundEvents.EVOKER_CAST_SPELL, 1F, 0.6F);
			}
			case 71 -> {   // 저격수: 관통 저격
				Vec3 eye = p.getEyePosition(), dir = p.getLookAngle();
				int rays = awake ? 3 : 1;
				for (int k = 0; k < rays; k++) {
					Vec3 dk = dir.yRot((float) ((k - (rays - 1) / 2.0) * 0.12));
					Vec3 end = eye.add(dk.scale(40));
					var hit = l.clip(new net.minecraft.world.level.ClipContext(eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
					end = hit.getLocation();
					Fx.line(l, ElementFx.dust(e, 1.3F), eye, end, 0.3);
					Set<LivingEntity> once = new HashSet<>();
					for (double d = 0; d < eye.distanceTo(end); d += 0.8)
						for (LivingEntity t : Fx.enemies(l, eye.add(dk.scale(d)), 1.2)) if (once.add(t)) hurt(l, p, t, (awake ? 16 : 12) * m);
					ElementFx.impact(l, e, end, 1.5);
				}
				Fx.sound(l, pos, SoundEvents.TRIDENT_THUNDER.value(), 0.7F, 1.8F);
			}
			case 72 -> {   // 사냥꾼: 화살비
				Vec3 tg = Fx.lookPoint(p, 30);
				double r = awake ? 7 : 5;
				int dur = awake ? 80 : 60;
				SpellManager.add(new MagicCircle(l, p, e, tg.add(0, 14, 0), r, dur, false));
				Skills.run(l, p, a -> {
					var rnd = l.getRandom();
					for (int k = 0; k < 4; k++) {
						double ang = rnd.nextDouble() * Math.PI * 2, rr = Math.sqrt(rnd.nextDouble()) * r;
						Vec3 at = tg.add(Math.cos(ang) * rr, 0, Math.sin(ang) * rr);
						Fx.line(l, ElementFx.dust(e, 0.6F), at.add(0, 6, 0), at, 0.7);
					}
					if (a % 5 == 0) area(l, p, tg.add(0, 1, 0), r, 2.5F * m);
					return a >= dur;
				});
				Fx.sound(l, tg, SoundEvents.ARROW_SHOOT, 1.5F, 0.6F);
			}
			case 82 -> {   // 철벽 거인: 거인의 갑주 — 단단해지고 주변 적을 도발, 충격파
				int dur = awake ? 200 : 140;
				p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, dur, awake ? 2 : 1));
				p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, dur, awake ? 3 : 2));
				for (LivingEntity t : Fx.enemies(l, chest, 12)) if (t instanceof net.minecraft.world.entity.Mob mob) mob.setTarget(p);
				circle(l, p, e, pos, 6, 40, awake);
				Skills.run(l, p, a -> {
					if (a % 10 == 0 && a <= 20) {
						double r = 3 + a / 10 * 2.5;
						ElementFx.groundRing(l, c1, pos.add(0, 0.1, 0), r, 2F, 12);
						ElementFx.impact(l, e, pos, r * 0.5);
						for (LivingEntity t : Fx.enemies(l, chest, r)) { hurt(l, p, t, 6 * m); Fx.launch(t, 0, 0.6, 0); }
						Fx.sound(l, pos, SoundEvents.ANVIL_LAND, 1F, 0.5F + a * 0.01F);
					}
					if (a % 5 == 0) Fx.burst(l, ElementFx.dust(e, 1.4F), chest, 6, 0.7, 0.02);
					return a >= 20;
				});
			}
			default -> { return false; }
		}
		return true;
	}
}
