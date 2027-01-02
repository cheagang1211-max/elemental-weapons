package com.elementalweapons.skill;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.IntPredicate;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.growth.Tutorial;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.ElementArrowSpell;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Spell;
import com.elementalweapons.spell.SpellManager;

/** Z·X·C 스킬 실행 (서버). 무기 종류마다 3개, 나무 무기는 Z(구르기)만 */
public final class Skills {
	private Skills() {}

	private static final Map<UUID, long[]> READY = new HashMap<>();

	/** 여러 틱에 걸친 스킬 */
	private static final class Timed extends Spell {
		private final IntPredicate step;
		Timed(ServerLevel level, Player caster, IntPredicate step) { super(level, caster); this.step = step; }
		@Override protected boolean update() { return casterGone() || step.test(age); }
	}

	static void run(ServerLevel level, Player p, IntPredicate step) { SpellManager.add(new Timed(level, p, step)); }

	public static void cast(ServerPlayer p, int slot) {
		boolean aeon = p.getMainHandItem().getItem() instanceof ElementalWeaponItem kw && kw.type() == WeaponType.KEY;   // 시공술사는 V·R까지 무기 기술
		if (!aeon && slot == JobSkills.SLOT && p.isAlive() && !p.isSpectator()) { JobSkills.cast(p); return; }
		boolean fang = DragonArts.holds(p);   // 용제는 R·G 기술이 더 있음
		if (slot < 0 || slot > (aeon ? 4 : fang ? 5 : 2) || !p.isAlive() || p.isSpectator()) return;
		ServerLevel level = (ServerLevel) p.level();
		ItemStack held = p.getMainHandItem();
		WeaponType type; Element el = null; boolean wood = false;
		if (held.getItem() instanceof ElementalWeaponItem w) { type = w.type(); el = w.element(); }
		else if (held.getItem() instanceof TrainingWeaponItem t) { type = t.type(); wood = true; }
		else { p.sendOverlayMessage(Component.literal("스킬은 직업 무기를 손에 들고 써야 합니다").withStyle(ChatFormatting.GRAY)); return; }
		if (!ModGrowth.canUse(p, type)) { ModGrowth.denyMessage(p, type); return; }
		SkillInfo.Info more = wood ? null : SkillInfo.extra(type, slot), info = more != null ? more : wood && slot > 0 ? SkillInfo.WOOD[0] : (wood ? SkillInfo.WOOD : SkillInfo.of(type))[slot];
		if (wood && slot > 0) { p.sendOverlayMessage(Component.literal("X·C 스킬은 10레벨 속성 진화 후에 열립니다").withStyle(ChatFormatting.GOLD)); return; }
		long now = level.getGameTime();
		long[] ready = READY.computeIfAbsent(p.getUUID(), k -> new long[WeaponType.values().length * 3 + 6]);
		int key = wood || slot > 2 ? WeaponType.values().length * 3 + slot : type.ordinal() * 3 + slot;   // 무기 종류마다 따로 (시공술사의 V·R, 용제의 R·G는 끝 칸들)
		if (aeon && slot == 0 && AeonArts.comeBack(level, p)) return;   // 시공 도약을 한 번 더: 떠난 자리로
		if (ready[key] > now) {
			p.sendOverlayMessage(Component.literal(info.name() + " 대기 " + String.format("%.1f", (ready[key] - now) / 20.0) + "초").withStyle(ChatFormatting.GRAY));
			return;
		}
		int tier = SkillInfo.tier(ModGrowth.get(p).level());
		float m = SkillInfo.tierMult(tier);
		boolean ok;
		try {
			ok = wood ? dodge(level, p) : skill(level, p, type, el == null ? Element.FIRE : el, slot, m);
		} catch (Throwable t) {
			com.elementalweapons.ElementalWeaponsMod.LOGGER.error("[SKILL] 오류", t);
			ok = false;
		}
		if (!ok) return;
		com.elementalweapons.spell.WeaponVisual.announce(p, wood ? 62 : type == WeaponType.SPEAR ? 400 + slot : type == WeaponType.KATANA ? 410 + slot : type == WeaponType.GAUNTLET ? 420 + slot : type == WeaponType.GUN ? 430 + slot : type == WeaponType.CLOCK ? 450 + slot : type == WeaponType.FANG ? 460 + slot : type == WeaponType.TESSERACT ? 470 + slot : type == WeaponType.KEY ? 480 + slot : type.ordinal() * 3 + slot);   // 스킬마다 다른 동작
		int cd = (int) Math.round(info.cooldown() * (1 - ModGrowth.paragon(p).cooldownCut()));
		if (type == WeaponType.CLOCK) cd = ChronoArts.cut(p, cd);
		if (type == WeaponType.KEY) cd = AeonArts.cut(p, cd);
		ready[key] = now + cd;
		SkillNet.sendCooldown(p, slot, cd);
		Tutorial.skillUsed(p, slot);
		com.elementalweapons.trial.DailyQuests.add(p, com.elementalweapons.trial.DailyQuests.Kind.SKILL, -1, 1);
		if (!wood) com.elementalweapons.growth.Achieve.grant(p, "journey/skill");
		if (!wood) com.elementalweapons.growth.Jobs.flourish(p, el, slot == 2);
	}

	/** 이 무기의 남은 대기시간을 k배로 줄임 (시간 가속). except 칸은 그대로 */
	static void hasten(ServerPlayer p, WeaponType type, int except, float k) {
		long[] r = READY.get(p.getUUID()); if (r == null) return;
		long now = p.level().getGameTime();
		for (int s = 0; s < 3; s++) { int i = type.ordinal() * 3 + s; long left = r[i] - now; if (s != except && left > 0) { r[i] = now + Math.round(left * k); SkillNet.sendCooldown(p, s, (int) Math.round(left * k)); } }
		if (type == WeaponType.KEY) for (int s = 3; s < 5; s++) { int i = WeaponType.values().length * 3 + s; long left = r[i] - now; if (s != except && left > 0) { r[i] = now + Math.round(left * k); SkillNet.sendCooldown(p, s, (int) Math.round(left * k)); } }
	}

	public static void forget(UUID id) { READY.remove(id); }

	// ---------------- 공통 도구 ----------------
	public static void launchSelf(Player p, Vec3 v) { p.setDeltaMovement(v); p.syncVelocity = true; p.needsSync = true; p.resetFallDistance(); }
	/** 공중 돌진 뒤 땅에 닿을 때까지 낙하 피해 없음 */
	public static void noFall(ServerLevel l, Player p, int max) { run(l, p, a -> { p.resetFallDistance(); return a > 2 && p.onGround() || a >= max; }); }

	private static int hit(ServerLevel l, Player p, Vec3 c, double r, float dmg, Set<LivingEntity> once) {
		int n = 0;
		for (LivingEntity e : Fx.enemies(l, c, r)) {
			if (once != null && !once.add(e)) continue;
			Fx.hurt(l, p, e, dmg); n++;
		}
		return n;
	}

	private static FxOptions slash(int rgb, float size, int life) { return FxOptions.of(FxOptions.SLASH, rgb, size, life); }

	private static boolean dodge(ServerLevel l, ServerPlayer p) {
		Vec3 f = Fx.flatLook(p);
		launchSelf(p, new Vec3(f.x * 1.15, 0.28, f.z * 1.15));
		p.setInvulnerableTime(12); p.damageCooldownTime = 12;
		Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0xD8C8A8, 0.35F, 14).grow(1.6F), p.position().add(0, 0.2, 0), 6, 0.3, 0.02);
		Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_NODAMAGE, 1F, 1.4F);
		return true;
	}

	/** 몸(2칸)이 들어갈 빈 공간인지 */
	public static boolean standable(ServerLevel l, net.minecraft.core.BlockPos b) {
		return l.getBlockState(b).getCollisionShape(l, b).isEmpty() && l.getBlockState(b.above()).getCollisionShape(l, b.above()).isEmpty();
	}

	/** 바라보는 방향으로 최대 dist칸, 벽·땅에 박히지 않는 발 위치 */
	public static Vec3 safeBlink(ServerLevel l, ServerPlayer p, Vec3 look, double dist) {
		Vec3 feet = p.position();
		Vec3 best = feet;
		for (double d = 0.5; d <= dist; d += 0.5) {
			Vec3 c = feet.add(look.scale(d));
			net.minecraft.core.BlockPos b = net.minecraft.core.BlockPos.containing(c);
			if (standable(l, b)) { best = c; continue; }
			// 낮은 턱이면 한 칸 위로
			if (standable(l, b.above())) { best = new Vec3(c.x, b.getY() + 1, c.z); continue; }
			break;   // 벽 — 그 앞에서 멈춤
		}
		return best;
	}

	// ---------------- 속성 무기 스킬 27종 ----------------
	private static boolean skill(ServerLevel l, ServerPlayer p, WeaponType t, Element el, int s, float m) {
		int c1 = ElementFx.color(el), c2 = ElementFx.color2(el);
		Vec3 pos = p.position(), f = Fx.flatLook(p), look = p.getLookAngle();
		float yaw = p.getYRot();
		switch (t) {
			case SWORD -> {
				if (s == 0) {   // 질풍 찌르기
					launchSelf(p, new Vec3(f.x * 2.2, 0.12, f.z * 2.2));
					Set<LivingEntity> once = new HashSet<>();
					run(l, p, a -> {
						Fx.at(l, slash(c2, 1.2F, 5).facing(yaw + 90, 0, -90), p.position().add(0, 1.1, 0).add(f.scale(1.2)));
						Fx.burst(l, ElementFx.particle(el), p.position().add(0, 1, 0), 3, 0.3, 0.02);
						hit(l, p, p.position().add(0, 1, 0), 2.2, 9 * m, once);
						return a >= 7;
					});
					Fx.sound(l, pos, SoundEvents.TRIDENT_RIPTIDE_1.value(), 1F, 1.3F);
				} else if (s == 1) {   // 십자 베기
					Vec3 front = pos.add(f.scale(2.2)).add(0, 1.1, 0);
					Fx.at(l, slash(c1, 2.6F, 8).facing(yaw + 90, 0, 45), front);
					Fx.at(l, slash(c2, 2.4F, 8).facing(yaw + 90, 0, -45), front);
					ElementFx.impact(l, el, pos.add(f.scale(2.5)), 3);
					for (LivingEntity e : Fx.enemies(l, pos.add(f.scale(2)), 3.5)) Fx.hurt(l, p, e, 12 * m);
					Fx.sound(l, pos, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.7F);
				} else {   // 천검 낙하: 하늘에서 빛의 검 10자루가 차례로 주변 적에게 꽂힘
					List<LivingEntity> es = Fx.enemies(l, pos, 10);
					run(l, p, a -> {
						if (a % 3 == 0 && a / 3 < 10) {
							int i = a / 3;
							Vec3 at;
							if (!es.isEmpty()) { LivingEntity e = es.get(i % es.size()); at = e.isAlive() ? e.position() : pos.add(f.scale(4)); }
							else { double ang = i * 2.4; at = pos.add(Math.cos(ang) * (3 + i * 0.5), 0, Math.sin(ang) * (3 + i * 0.5)); }
							Fx.line(l, FxOptions.of(FxOptions.SHARD, c2, 0.35F, 6), at.add(0, 9, 0), at.add(0, 0.4, 0), 0.6);
							Fx.at(l, slash(c1, 2.2F, 6).facing(l.getRandom().nextFloat() * 360, 0, 90), at.add(0, 1, 0));
							ElementFx.groundRing(l, c1, at.add(0, 0.1, 0), 0.6, 1.8F, 8);
							hit(l, p, at.add(0, 1, 0), 2.2, 9 * m, null);
							Fx.sound(l, at, SoundEvents.TRIDENT_HIT, 1F, 1.3F + i * 0.03F);
						}
						return a >= 30;
					});
					ElementFx.rune(l, c1, pos, 3, 30, 2F);
					Fx.sound(l, pos, SoundEvents.BEACON_ACTIVATE, 1F, 1.6F);
				}
			}
			case GREATSWORD -> {
				if (s == 0) {   // 올려베기: 앞의 적들을 공중으로 띄워 올림
					run(l, p, a -> {
						if (a == 3) {
							Fx.at(l, slash(c2, 4.4F, 8).facing(yaw + 90, 0, -80), pos.add(f.scale(2)).add(0, 1.2, 0));
							Fx.at(l, slash(c1, 3.8F, 8).facing(yaw + 90, 0, -70), pos.add(f.scale(2.4)).add(0, 1.6, 0));
							for (LivingEntity e : Fx.enemies(l, pos.add(f.scale(2.5)).add(0, 1, 0), 3.4)) {
								Vec3 to = e.position().subtract(pos).multiply(1, 0, 1);
								if (to.lengthSqr() > 0.01 && to.normalize().dot(f) < 0.2) continue;   // 앞쪽만
								Fx.hurt(l, p, e, 13 * m); Fx.launch(e, f.x * 0.2, 1.25, f.z * 0.2);
								Fx.burst(l, ElementFx.particle(el), e.position().add(0, 1, 0), 8, 0.4, 0.1);
							}
							launchSelf(p, new Vec3(f.x * 0.3, 0.55, f.z * 0.3));
							Fx.sound(l, pos, SoundEvents.PLAYER_ATTACK_STRONG, 1.2F, 0.7F);
							return true;
						}
						return false;
					});
				} else if (s == 1) {   // 삼단 베기: 한 걸음씩 나아가며 세 번 크게 벰, 마지막은 내려찍기
					run(l, p, a -> {
						if (a % 6 == 0 && a <= 12) {
							int k = a / 6;
							Vec3 c = p.position().add(f.scale(2.2)).add(0, 1, 0);
							launchSelf(p, new Vec3(f.x * 0.55, 0.05, f.z * 0.55));
							Fx.at(l, slash(k == 1 ? c1 : c2, 3.8F + k * 0.6F, 7).facing(yaw + 90, 0, k == 0 ? 35 : k == 1 ? -35 : 90), c);
							hit(l, p, c, 2.8 + k * 0.4, (k == 2 ? 12 : 7) * m, null);
							if (k == 2) { ElementFx.impact(l, el, c.add(0, -1, 0), 3); for (LivingEntity e : Fx.enemies(l, c, 3.2)) Fx.launch(e, f.x * 0.8, 0.4, f.z * 0.8); }
							Fx.sound(l, c, k == 2 ? SoundEvents.MACE_SMASH_GROUND : SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 0.8F + k * 0.15F);
						}
						return a >= 12;
					});
				} else {   // 검기 방출
					Vec3 start = pos.add(0, 1.0, 0);
					Set<LivingEntity> once = new HashSet<>();
					run(l, p, a -> {
						Vec3 c = start.add(f.scale(1.3 * a));
						Fx.at(l, slash(c2, 2.8F, 5).facing(yaw, 90, 0), c);
						Fx.at(l, slash(c1, 3.2F, 6).facing(yaw + 90, 0, 0), c);
						Fx.burst(l, ElementFx.particle(el), c, 2, 0.6, 0.02);
						hit(l, p, c, 2.4, 18 * m, once);
						return a >= 14;
					});
					Fx.sound(l, pos, SoundEvents.WITHER_SHOOT, 0.7F, 1.6F);
				}
			}
			case HAMMER -> {
				if (s == 0) {   // 지진
					Vec3 c = pos;
					run(l, p, a -> {
						if (a % 8 == 0) {
							double r = 3 + a / 8 * 3;
							ElementFx.groundRing(l, c1, c, r * 0.42, 2.3F, 10);
							for (LivingEntity e : Fx.enemies(l, c, r + 1.5)) if (e.distanceToSqr(c) > (r - 1.5) * (r - 1.5)) { Fx.hurt(l, p, e, 8 * m); Fx.launch(e, 0, 0.45, 0); }
							Fx.sound(l, c, SoundEvents.MACE_SMASH_GROUND, 1.2F, 0.7F + a / 40F);
						}
						return a >= 16;
					});
				} else if (s == 1) {   // 망치 투척 (갔다가 돌아옴)
					Vec3 start = pos.add(0, 1.2, 0);
					Set<LivingEntity> out = new HashSet<>(), back = new HashSet<>();
					run(l, p, a -> {
						double d = a <= 10 ? a : 20 - a;
						Vec3 c = (a <= 10 ? start : p.position().add(0, 1.2, 0)).add(f.scale(d));
						Fx.at(l, FxOptions.of(FxOptions.SHARD, c2, 0.8F, 3).spin(60F), c);
						Fx.at(l, ElementFx.particle(el), c);
						hit(l, p, c, 1.9, 10 * m, a <= 10 ? out : back);
						return a >= 20;
					});
				} else {   // 운석 낙하: 높이 뛰어올라 세 겹 충격파로 내려찍음
					launchSelf(p, new Vec3(f.x * 0.4, 1.15, f.z * 0.4));
					run(l, p, a -> {
						if (a > 6 && (p.onGround() || a > 45)) {
							Vec3 c = p.position();
							for (int k = 0; k < 3; k++) ElementFx.groundRing(l, k == 1 ? 0xFFFFFF : c1, c, 1.2 + k * 1.6, 2.4F, 10 + k * 3);
							ElementFx.impact(l, el, c, 7);
							for (LivingEntity e : Fx.enemies(l, c, 7)) { Fx.hurt(l, p, e, 20 * m); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 3)); Fx.launch(e, 0, 0.7, 0); }
							Fx.sound(l, c, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.5F, 0.6F);
							p.fallDistance = 0;
							return true;
						}
						return false;
					});
				}
			}
			case DAGGER -> {
				if (s == 0) {   // 그림자 걸음: 가장 가까운 적 등 뒤로 순간 이동 → 확정 치명 + 출혈 2. 적이 없으면 앞으로 7칸 은신 이동
					List<LivingEntity> es = Fx.enemies(l, pos, 12);
					Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0x1A1024, 0.5F, 16).grow(1.6F), pos.add(0, 1, 0), 10, 0.4, 0.02);
					if (es.isEmpty()) {
						Vec3 to = safeBlink(l, p, f, 7);
						Fx.line(l, FxOptions.of(FxOptions.SMOKE, 0x2A2038, 0.35F, 10), pos.add(0, 1, 0), to.add(0, 1, 0), 0.5);
						p.teleportTo(to.x, to.y, to.z);
						p.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 1, false, false));
					} else {
						LivingEntity e = es.get(0);
						for (LivingEntity c : es) {   // 바라보는 쪽(앞 60도 안)의 적을 먼저
							Vec3 to = c.position().subtract(pos).multiply(1, 0, 1);
							if (to.lengthSqr() > 1.0E-4 && to.normalize().dot(f) > 0.5) { e = c; break; }
						}
						if (DaggerArts.DEBUG) com.elementalweapons.ElementalWeaponsMod.LOGGER.info("[DAGGER] Z 대상 {} {}", e.getType().toShortString(), e.position());
						final LivingEntity tgt = e;
						Vec3 back = e.position().subtract(Vec3.directionFromRotation(0, e.getYRot()).scale(1.2 + e.getBbWidth() * 0.5));
						if (!standable(l, net.minecraft.core.BlockPos.containing(back.x, e.getY(), back.z))) back = e.position();
						Fx.line(l, FxOptions.of(FxOptions.SMOKE, 0x2A2038, 0.35F, 10), pos.add(0, 1, 0), back.add(0, 1, 0), 0.5);
						p.teleportTo(back.x, e.getY(), back.z);
						Vec3 d = e.position().subtract(back);
						float ny = (float) (Math.toDegrees(Math.atan2(-d.x, d.z)));
						p.setYRot(ny); p.setYHeadRot(ny);
						p.connection.teleport(p.getX(), p.getY(), p.getZ(), ny, p.getXRot());
						run(l, p, a -> {
							if (a == 2 || a == 5) {
								if (tgt.isAlive()) { DaggerArts.strike(l, p, tgt, (a == 2 ? 11 : 7) * m, true); DaggerArts.bleed(l, p, tgt, 1); }
								Fx.at(l, slash(a == 2 ? c2 : c1, 1.5F, 5).facing(p.getYRot() + 90, 0, a == 2 ? 55 : -55), tgt.position().add(0, 1, 0));
							}
							return a >= 5;
						});
					}
					Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0x1A1024, 0.5F, 16).grow(1.6F), p.position().add(0, 1, 0), 10, 0.4, 0.02);
					Fx.sound(l, p.position(), SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.6F);
				} else if (s == 1) {   // 칼날 부채: 단검 9자루를 부채꼴로 연달아 던짐 (관통, 맞을 때마다 출혈)
					Set<LivingEntity> got = new HashSet<>();
					run(l, p, a -> {
						if (a % 2 == 0) {
							Vec3 eye = p.getEyePosition();
							int wave = a / 2;
							for (int k = -1; k <= 1; k++) {
								float ang = p.getYRot() + (k * 3 + (wave - 1)) * 7F;
								Vec3 dir = Vec3.directionFromRotation(p.getXRot(), ang);
								Vec3 end = eye.add(dir.scale(13));
								for (LivingEntity e : Fx.enemies(l, eye.add(dir.scale(6.5)), 7.5)) {
									Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
									double along = to.dot(dir);
									if (along > 0 && along < 13 && to.subtract(dir.scale(along)).length() < 1.1 + e.getBbWidth() * 0.5) {
										DaggerArts.strike(l, p, e, 5.5F * m, false);
										DaggerArts.bleed(l, p, e, 1);
										got.add(e);
									}
								}
								Fx.line(l, FxOptions.of(FxOptions.SHARD, k == 0 ? c2 : c1, 0.2F, 6).spin(50F), eye.add(dir), end, 0.9);
							}
							Fx.sound(l, p.position(), SoundEvents.TRIDENT_THROW.value(), 0.8F, 1.5F + wave * 0.1F);
						}
						return a >= 4;
					});
				} else {   // 그림자 환영: 그림자 분신 셋이 세 갈래로 적진을 꿰뚫고 지나가며 베고 출혈을 새김 (본체는 은신)
					p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 50, 0, false, false));
					p.addEffect(new MobEffectInstance(MobEffects.SPEED, 50, 1, false, false));
					Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0x1A1024, 0.7F, 20).grow(1.8F), pos.add(0, 1, 0), 18, 1.0, 0.03);
					List<Set<LivingEntity>> hitBy = List.of(new HashSet<>(), new HashSet<>(), new HashSet<>());
					Vec3 o = pos;
					float y0 = p.getYRot();
					run(l, p, a -> {
						for (int k = 0; k < 3; k++) {
							int tt = a - k * 4;
							if (tt < 0 || tt > 12) continue;
							Vec3 dir = Vec3.directionFromRotation(0, y0 + (k - 1) * 28);
							Vec3 at = o.add(dir.scale(1 + tt * 1.1)).add(0, 1, 0);
							Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0x241830, 0.45F, 10).grow(1.4F), at, 3, 0.25, 0.01);
							Fx.at(l, FxOptions.of(FxOptions.SHARD, 0x6A2AA0, 0.4F, 4).spin(40F), at.add(0, 0.3, 0));
							if (tt % 3 == 0) Fx.at(l, slash(tt % 6 == 0 ? c1 : c2, 1.6F, 4).facing(y0 + (k - 1) * 28 + 90, 0, tt * 30 - 60), at);
							for (LivingEntity e : Fx.enemies(l, at, 1.8)) if (hitBy.get(k).add(e)) {
								DaggerArts.strike(l, p, e, 9 * m, false);
								DaggerArts.bleed(l, p, e, 2);
								Fx.sound(l, at, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.5F + k * 0.1F);
							}
						}
						return a >= 20;
					});
					Fx.sound(l, pos, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.2F, 1.0F);
				}
			}
			case STAFF -> {
				if (s == 0) {   // 원소 화살 (최대 3마리 유도)
					List<LivingEntity> es = Fx.enemies(l, pos, 16);
					Vec3 eye = p.getEyePosition();
					for (int k = 0; k < 3; k++) {
						LivingEntity tg = es.isEmpty() ? null : es.get(k % es.size());
						Vec3 from = eye.add(Vec3.directionFromRotation(-20, yaw - 40 + k * 40).scale(1.2));
						Vec3 to = tg != null ? tg.position().add(0, tg.getBbHeight() / 2, 0) : eye.add(look.scale(16)).add(0, k - 1, 0);
						run(l, p, a -> {
							double tt = a / 10.0;
							Vec3 c = from.lerp(to, tt).add(0, Math.sin(tt * Math.PI) * 1.5, 0);
							ElementFx.orb(l, el, c, 0.35);
							if (a >= 10) { Vec3 hitAt = tg != null && tg.isAlive() ? tg.position().add(0, tg.getBbHeight() / 2, 0) : to; for (LivingEntity e2 : Fx.enemies(l, hitAt, 1.8)) Fx.hurt(l, p, e2, 8 * m); ElementFx.impact(l, el, hitAt, 1.4); return true; }
							return false;
						});
					}
					Fx.sound(l, pos, SoundEvents.EVOKER_CAST_SPELL, 1F, 1.5F);
				} else if (s == 1) {   // 순간 이동
					Vec3 to = safeBlink(l, p, look, 8);
					Fx.burst(l, ElementFx.particle(el), pos.add(0, 1, 0), 14, 0.4, 0.08);
					ElementFx.rune(l, c1, pos, 1.2, 12, 10F);
					p.teleportTo(to.x, to.y, to.z);
					p.fallDistance = 0;
					ElementFx.rune(l, c1, p.position(), 1.2, 12, -10F);
					Fx.burst(l, ElementFx.particle(el), p.position().add(0, 1, 0), 14, 0.4, 0.08);
					Fx.sound(l, p.position(), SoundEvents.ENDERMAN_TELEPORT, 1F, 1.2F);
				} else {   // 원소 폭풍
					Vec3 c = Fx.lookPoint(p, 24);
					com.elementalweapons.spell.SpellManager.add(new com.elementalweapons.spell.MagicCircle(l, p, el, c.add(0, 0.1, 0), 6, 105, false));
					run(l, p, a -> {
						if (a % 10 == 0) {
							for (LivingEntity e : Fx.enemies(l, c, 5)) Fx.hurt(l, p, e, 4 * m);
							ElementFx.impact(l, el, c.add((l.getRandom().nextDouble() - 0.5) * 6, 0, (l.getRandom().nextDouble() - 0.5) * 6), 2);
						}
						Fx.burst(l, ElementFx.particle(el), c.add(0, 3, 0), 3, 3, 0.05);
						return a >= 100;
					});
				}
			}
			case BOOK -> {
				if (s == 0) {   // 치유의 빛
					for (Player q : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(8))) {
						Fx.supportHeal(p, q, 0.15F);
						q.addEffect(new MobEffectInstance(MobEffects.REGENERATION, q == p ? 30 : 60, 1));
						for (double y = 0; y < 3; y += 0.5) Fx.at(l, FxOptions.of(FxOptions.STAR, 0xFFF4C0, 0.3F, 12).spin(10F), q.position().add(0, y, 0));
					}
					ElementFx.rune(l, 0xFFE27A, pos, 3, 20, 5F);
					Fx.sound(l, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 1F, 1.3F);
				} else if (s == 1) {   // 수호의 막
					for (Player q : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(8))) {
						q.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
						ElementFx.groundRing(l, c1, q.position(), 0.8, 1.6F, 14);
						Fx.at(l, FxOptions.of(FxOptions.RING, c2, 0.9F, 14).grow(1.4F).facing(0, 0, 0), q.position().add(0, 1, 0));
					}
					Fx.sound(l, pos, SoundEvents.ARMOR_EQUIP_DIAMOND.value(), 1F, 1.2F);
				} else {   // 축복의 장
					Vec3 c = pos;
					run(l, p, a -> {
						if (a % 20 == 0) {
							ElementFx.rune(l, c1, c, 7, 24, 2F);
							for (Player q : l.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(c, c).inflate(7))) {
								q.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40, 0));
								q.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 0));
							}
							for (LivingEntity e : Fx.enemies(l, c, 7)) { e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0)); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0)); }
						}
						if (a % 4 == 0) Fx.burst(l, ElementFx.particle(el), c.add(0, 0.5, 0), 3, 5, 0.01);
						return a >= 160;
					});
					Fx.sound(l, pos, SoundEvents.BEACON_POWER_SELECT, 1F, 1.5F);
				}
			}
			case GAUNTLET -> BrawlerArts.skill(l, p, el, s, m);
			case GUN -> GunnerArts.skill(l, p, el, s, m);
			case FANG -> { return DragonArts.skill(l, p, s, m); }
			case TESSERACT -> { return SpaceArts.skill(l, p, s, m); }
			case KEY -> { return AeonArts.skill(l, p, s, m); }
			case CLOCK -> { return ChronoArts.skill(l, p, s, m); }
			case KATANA -> {
				float iai = SamuraiArts.iai(p);
				int cut = Combo.edge(c1);
				if (s == 0) {   // 섬광 발도: 눈 깜짝할 새 앞으로 꿰뚫고 지나감 → 한 박자 뒤 지나온 길의 적이 모두 베임
					Vec3 from = pos;
					Vec3 to = safeBlink(l, p, f, 9);
					Set<LivingEntity> marked = new java.util.LinkedHashSet<>();
					Vec3 a0 = from.add(0, 1, 0), b0 = to.add(0, 1, 0), ab = b0.subtract(a0);
					for (LivingEntity e : Fx.enemies(l, a0.add(ab.scale(0.5)), ab.length() * 0.5 + 2.5)) {
						Vec3 cp = e.position().add(0, e.getBbHeight() * 0.5, 0);
						double t2 = ab.lengthSqr() < 1e-4 ? 0 : Math.max(0, Math.min(1, cp.subtract(a0).dot(ab) / ab.lengthSqr()));
						if (cp.distanceTo(a0.add(ab.scale(t2))) < 1.8 + e.getBbWidth() * 0.5) marked.add(e);
					}
					p.teleportTo(to.x, to.y, to.z);
					p.resetFallDistance(); p.setInvulnerableTime(10);
					com.elementalweapons.spell.Vfx.beam(l, a0, b0, 0.35F, cut, 12, com.elementalweapons.spell.Vfx.DIAMOND);
					com.elementalweapons.spell.Vfx.beam(l, a0, b0, 0.9F, c1, 8, com.elementalweapons.spell.Vfx.DIAMOND);
					Fx.burst(l, ElementFx.particle(el), a0, 10, 0.4, 0.05);
					Fx.sound(l, from, SoundEvents.TRIDENT_RIPTIDE_1.value(), 1F, 1.8F);
					run(l, p, a -> {
						if (a == 7) {
							for (LivingEntity e : marked) {
								if (!e.isAlive()) continue;
								Vec3 ec = e.position().add(0, e.getBbHeight() * 0.55, 0);
								com.elementalweapons.spell.Vfx.slash(l, ec, yaw, 45, -80, 160, 1.6F, cut, 8, 0);
								com.elementalweapons.spell.Vfx.slash(l, ec, yaw, -45, -80, 160, 1.6F, 0xFFFFFF, 8, 2);
								Fx.hurt(l, p, e, 12 * m * iai); e.damageCooldownTime = 0;
								Fx.launch(e, 0, 0.35, 0);
								Fx.burst(l, ElementFx.particle(el), ec, 8, 0.3, 0.05);
							}
							Fx.sound(l, p.position(), SoundEvents.ARMOR_EQUIP_IRON, 1F, 1.8F);   // 칼집에 넣는 소리
							Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_CRIT, 1.2F, 1.2F);
							return true;
						}
						return false;
					});
				} else if (s == 1) {   // 천 개의 칼날: 넓은 베기 결계를 펼쳐 안의 적을 끌어당기며 1.5초 동안 끝없이 벰 → 마지막에 폭발하듯 흩어지는 참격
					final float R = 4.6F;
					p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 34, 1, false, false));
					Fx.sound(l, pos, SoundEvents.BEACON_POWER_SELECT, 1F, 1.8F);
					run(l, p, a -> {
						Vec3 c = p.position().add(0, 1.0, 0);
						if (a < 30) {
							com.elementalweapons.spell.Vfx.slashCage(l, c, R, 3, 0, a % 2 == 0 ? cut : c1, 8);
							if (a % 10 == 0) com.elementalweapons.spell.Vfx.ring(l, c.add(0, -0.95, 0), R * 0.4F, R * 1.1F, 0, 0.25F, c1, 10, true);
							if (a % 3 == 0) {
								for (LivingEntity e : Fx.enemies(l, c, R + 1.5)) {
									Vec3 d = c.subtract(e.position().add(0, e.getBbHeight() * 0.5, 0));
									if (d.lengthSqr() > 2) { Vec3 v = d.normalize().scale(0.22); e.setDeltaMovement(v.x, Math.max(0.03, v.y), v.z); }
									Fx.hurt(l, p, e, 3.2F * m * iai); e.damageCooldownTime = 0;
								}
								Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.3F + (a % 9) * 0.06F);
							}
							return false;
						}
						com.elementalweapons.spell.Vfx.slashCage(l, c, R + 1.5F, 14, 3, 0xFFFFFF, 10);
						com.elementalweapons.spell.Vfx.ring(l, c, 0.8F, R + 5, 0.6F, 0, cut, 14, false);
						ElementFx.impact(l, el, c, 3.5);
						for (LivingEntity e : Fx.enemies(l, c, R + 2)) {
							Fx.hurt(l, p, e, 10 * m * iai); e.damageCooldownTime = 0;
							Vec3 d = e.position().subtract(p.position()).multiply(1, 0, 1);
							d = d.lengthSqr() < 1e-3 ? f : d.normalize();
							Fx.launch(e, d.x * 1.2, 0.5, d.z * 1.2);
						}
						com.elementalweapons.spell.CombatFxNet.shake(l, c, 12, 0.6F);
						Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.4F, 0.7F);
						return true;
					});
				} else {   // 월하 일섬: 뛰어올라 달빛 아래 멈춘 뒤, 거대한 초승달 참격을 앞으로 날려 길 위의 모든 것을 가름
					launchSelf(p, new Vec3(f.x * 0.2, 1.05, f.z * 0.2));
					com.elementalweapons.spell.CombatFxNet.night(l, pos, 48, 60, 0x2A3A80);
					Fx.sound(l, pos, SoundEvents.BEACON_POWER_SELECT, 1.2F, 0.6F);
					Set<LivingEntity> once = new HashSet<>();
					final Vec3[] wave = new Vec3[1];
					run(l, p, a -> {
						p.resetFallDistance();
						if (a >= 6 && a < 14) { p.setDeltaMovement(0, 0.0, 0); p.needsSync = true; }
						if (a == 6) com.elementalweapons.spell.Vfx.sun(l, p.position().add(f.scale(14)).add(0, 9, 0), 1.6F, 0xDDE8FF, 34);
						if (a == 12) {
							Vec3 c = p.position().add(0, 1.0, 0);
							com.elementalweapons.spell.Vfx.slash(l, c, yaw, 0, -100, 200, 3.4F, cut, 9, 0);
							Vec3 g1 = com.elementalweapons.boss.BossFx.groundNear(l, c.x + f.x * 2, c.z + f.z * 2, c.y, 12);
							wave[0] = g1 != null ? g1.add(0, 1.2, 0) : c.add(f.scale(1.5));
							com.elementalweapons.spell.Vfx.beam(l, c, wave[0], 0.3F, cut, 10, com.elementalweapons.spell.Vfx.DIAMOND);
							Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
							Fx.sound(l, c, SoundEvents.TRIDENT_RIPTIDE_3.value(), 1.0F, 1.5F);
						}
						if (a >= 12 && a <= 26 && wave[0] != null) {
							Vec3 w0 = wave[0];
							Vec3 g = com.elementalweapons.boss.BossFx.groundNear(l, w0.x, w0.z, w0.y, 6);
							Vec3 at = g != null ? new Vec3(w0.x, g.y + 1.2, w0.z) : w0;
							wave[0] = at.add(f.scale(1.4));
							if (a % 2 == 0) {
								Vec3 back = at.subtract(f.scale(2.8));
								com.elementalweapons.spell.Vfx.slash(l, back, yaw, 6, -70, 140, 4.4F, cut, 9, 0);
								com.elementalweapons.spell.Vfx.slash(l, back.add(0, 0.5, 0), yaw, -12, -60, 120, 3.9F, 0xFFFFFF, 8, 1);
								com.elementalweapons.spell.Vfx.slash(l, back.add(0, -0.4, 0), yaw, 18, -65, 130, 4.0F, c1, 8, 1);
							}
							Fx.burst(l, ElementFx.particle(el), at, 4, 1.2, 0.05);
							for (LivingEntity e : Fx.enemies(l, at, 3.8)) if (once.add(e)) {
								Fx.hurt(l, p, e, 18 * m * iai); e.damageCooldownTime = 0;
								Fx.launch(e, f.x * 0.9, 0.55, f.z * 0.9);
								com.elementalweapons.spell.ElementEffects.strike(el, l, p, e.position());
							}
						}
						return a >= 27;
					});
					noFall(l, p, 80);
				}
			}
			case SPEAR -> {
				float sg = LancerArts.surge(p);
				int cc = 0x7FF0FF;
				if (s == 0) {   // 섬광 돌격: 바라보는 쪽으로 번개처럼 내달려 길 위의 적을 모두 꿰뚫음
					Vec3 start = pos.add(0, 1.1, 0);
					Set<LivingEntity> once = new HashSet<>();
					p.setInvulnerableTime(10); p.damageCooldownTime = 10;
					final Vec3 dir = look;   // 바라보는 방향 그대로 (위·아래 포함 → 공중으로도 돌진)
					run(l, p, a -> {
						if (a <= 5) launchSelf(p, dir.scale(2.4));
						else p.resetFallDistance();
						Vec3 c = p.position().add(0, 1.1, 0);
						Fx.at(l, slash(c2, 1.4F, 4).facing(yaw + 90, 0, 0), c.add(dir.scale(1.0)));
						Fx.burst(l, ElementFx.particle(el), c, 3, 0.3, 0.02);
						for (LivingEntity e : Fx.enemies(l, c, 2.4)) if (once.add(e)) { Fx.hurt(l, p, e, 10 * m * sg); e.damageCooldownTime = 0; Fx.launch(e, dir.x * 0.4, 0.35, dir.z * 0.4); }
						if (a == 7) {
							com.elementalweapons.spell.Vfx.beam(l, start, p.position().add(0, 1.1, 0), 0.9F, cc, 14, com.elementalweapons.spell.Vfx.DIAMOND);
							com.elementalweapons.spell.Vfx.beam(l, start, p.position().add(0, 1.1, 0), 0.4F, c1, 12, com.elementalweapons.spell.Vfx.DIAMOND);
						}
						return a >= 8;
					});
					noFall(l, p, 60);
					Fx.sound(l, pos, SoundEvents.TRIDENT_RIPTIDE_3.value(), 1F, 1.4F);
				} else if (s == 1) {   // 질풍 연격: 한 걸음씩 파고들며 여섯 번 빠르게 찌르고, 마지막은 크게 꿰뚫어 날림
					run(l, p, a -> {
						if (a % 3 == 0 && a <= 15) {
							int k = a / 3;
							Vec3 ff = Fx.flatLook(p), base = p.position().add(0, 1.15, 0);
							Vec3 side = new Vec3(-ff.z, 0, ff.x).scale((k % 2 == 0 ? 1 : -1) * 0.35);
							Vec3 a0 = base.add(side), b0 = a0.add(ff.scale(k == 5 ? 7 : 5)).add(0, (k % 3 - 1) * 0.25, 0);
							launchSelf(p, new Vec3(ff.x * 0.35, 0, ff.z * 0.35));
							com.elementalweapons.spell.Vfx.beam(l, a0, b0, k == 5 ? 0.9F : 0.45F, k == 5 ? cc : c2, 6, com.elementalweapons.spell.Vfx.GROW | com.elementalweapons.spell.Vfx.TAPER);
							for (LivingEntity e : Fx.enemies(l, base.add(ff.scale(3)), 5)) {
								Vec3 cp = e.position().add(0, e.getBbHeight() * 0.5, 0);
								Vec3 ab = b0.subtract(a0); double t2 = Math.max(0, Math.min(1, cp.subtract(a0).dot(ab) / ab.lengthSqr()));
								if (cp.distanceTo(a0.add(ab.scale(t2))) > 1.5) continue;
								Fx.hurt(l, p, e, (k == 5 ? 9 : 4.5F) * m * sg); e.damageCooldownTime = 0;
								if (k == 5) Fx.launch(e, ff.x * 1.2, 0.45, ff.z * 1.2);
							}
							Fx.sound(l, base, k == 5 ? SoundEvents.TRIDENT_THROW.value() : SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 1.2F + k * 0.08F);
						}
						return a >= 16;
					});
				} else {   // 유성 강하: 높이 뛰어올라 바라본 곳으로 창을 앞세워 내리꽂음 → 충격파, 내려선 뒤 잠깐 더 빨라짐
					HitResult hr = p.pick(18, 1F, false);
					Vec3 aim = hr.getType() == HitResult.Type.MISS ? pos.add(look.scale(12)) : hr.getLocation();
					Vec3 tgt = com.elementalweapons.boss.BossFx.groundNear(l, aim.x, aim.z, aim.y, 10);
					final Vec3 land = tgt == null ? pos.add(f.scale(8)) : tgt;
					launchSelf(p, new Vec3(f.x * 0.3, 1.35, f.z * 0.3));
					Fx.sound(l, pos, SoundEvents.TRIDENT_RIPTIDE_2.value(), 1F, 0.9F);
					com.elementalweapons.spell.Vfx.circle(l, land, 4.5F, cc, 40, false);
					run(l, p, a -> {
						if (a < 9) return false;
						if (a == 9) { Vec3 d = land.subtract(p.position()); launchSelf(p, d.normalize().scale(Math.min(3.2, d.length() / 3 + 1.2))); }
						p.resetFallDistance();
						Fx.burst(l, ElementFx.particle(el), p.position().add(0, 1, 0), 4, 0.3, 0.02);
						if (a > 10 && (p.onGround() || p.position().distanceTo(land) < 1.6 || a >= 30)) {
							Vec3 at = p.position();
							ElementFx.impact(l, el, at, 4);
							com.elementalweapons.spell.Vfx.beam(l, at.add(0, 18, 0), at, 1.6F, cc, 14, com.elementalweapons.spell.Vfx.GROW | com.elementalweapons.spell.Vfx.TAPER);
							com.elementalweapons.spell.Vfx.ring(l, at.add(0, 0.6, 0), 0.8F, 7, 0.7F, 0, cc, 14, false);
							com.elementalweapons.spell.Vfx.rocks(l, at, 3, 10, 30);
							for (LivingEntity e : Fx.enemies(l, at, 5.5)) { Fx.hurt(l, p, e, 20 * m * sg); e.damageCooldownTime = 0; Fx.launch(e, 0, 0.7, 0); }
							p.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 1));
							com.elementalweapons.spell.CombatFxNet.shake(l, at, 16, 1.2F);
							Fx.sound(l, at, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4F, 0.9F);
							return true;
						}
						return false;
					});
				}
			}
			case SCYTHE -> {
				if (s == 0) {   // 망자의 사슬: 사슬을 던져 처음 걸린 적을 끌어당겨 묶고, 사슬이 지나간 적도 벰
					Vec3 eye = p.getEyePosition();
					LivingEntity caught = null; double best = 99;
					Set<LivingEntity> along = new HashSet<>();
					for (LivingEntity e : Fx.enemies(l, eye.add(look.scale(7)), 9)) {
						Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
						double tq = to.dot(look);
						if (tq > 0 && tq < 14 && to.subtract(look.scale(tq)).length() < 1.3 + e.getBbWidth() * 0.5) { along.add(e); if (tq < best) { best = tq; caught = e; } }
					}
					LivingEntity c = caught;
					double reach = c == null ? 14 : best;
					run(l, p, a -> {
						if (a <= 4) {
							Vec3 tip = eye.add(look.scale(reach * a / 4.0));
							Fx.line(l, FxOptions.of(FxOptions.SMOKE, c1, 0.2F, 6), eye.add(look), tip, 0.5);
							Fx.at(l, FxOptions.of(FxOptions.SHARD, c2, 0.5F, 4).spin(30F), tip);
						}
						if (a == 4) {
							for (LivingEntity e : along) Fx.hurt(l, p, e, (e == c ? 10 : 6) * m);
							if (c != null) {
								Vec3 d = pos.subtract(c.position()).multiply(1, 0, 1);
								if (d.lengthSqr() > 4) Fx.launch(c, d.x * 0.22, 0.35, d.z * 0.22);
								c.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 4));
								c.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1));
								Fx.sound(l, c.position(), SoundEvents.CHAIN_BREAK, 1.2F, 0.7F);
							}
						}
						if (a > 4 && a < 40 && c != null && c.isAlive() && a % 3 == 0)
							Fx.line(l, FxOptions.of(FxOptions.SMOKE, c1, 0.15F, 4), p.position().add(0, 1.2, 0), c.position().add(0, c.getBbHeight() * 0.6, 0), 0.7);
						return a >= 40;
					});
					Fx.sound(l, pos, SoundEvents.CHAIN_PLACE, 1.2F, 0.6F);
				} else if (s == 1) {   // 망령 질주
					launchSelf(p, new Vec3(f.x * 2.4, 0.1, f.z * 2.4));
					Set<LivingEntity> once = new HashSet<>();
					run(l, p, a -> {
						Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0x2A1838, 0.5F, 18).grow(1.6F), p.position().add(0, 1, 0), 3, 0.3, 0.01);
						Fx.at(l, FxOptions.of(FxOptions.FLAME, c2, 0.4F, 12).gravity(-0.02F), p.position().add(0, 1.2, 0));
						hit(l, p, p.position().add(0, 1, 0), 2.2, 10 * m, once);
						return a >= 8;
					});
					Fx.sound(l, pos, SoundEvents.PHANTOM_SWOOP, 1F, 1.2F);
				} else {   // 사신의 낫
					run(l, p, a -> {
						if (a % 2 == 0) Fx.at(l, slash(a % 4 == 0 ? c1 : c2, 7.5F, 6).facing(yaw + a * 36, 90, 0), p.position().add(0, 1.2, 0));
						if (a == 5 || a == 15) {
							int n = hit(l, p, p.position(), 7, 12 * m, null);
							p.heal(Math.min(10, n * 2));
							Fx.sound(l, p.position(), SoundEvents.WITHER_SHOOT, 0.8F, 0.6F);
						}
						return a >= 20;
					});
				}
			}
			case BOW -> {
				if (s == 0) {   // 후퇴 사격
					launchSelf(p, new Vec3(-f.x * 1.3, 0.5, -f.z * 1.3));
					SpellManager.add(new ElementArrowSpell(l, p, el, 0.6F, p.getMainHandItem()));
				} else if (s == 1) {   // 폭렬 화살: 박힌 뒤 1초 있다 터지며 파편이 사방으로 튐
					Vec3 eye = p.getEyePosition();
					var hr = l.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(look.scale(28)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
					Vec3 end = hr.getLocation();
					LivingEntity stuck = null; double best = eye.distanceTo(end);
					for (LivingEntity e : Fx.enemies(l, eye.add(look.scale(best / 2)), best / 2 + 2)) {
						Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye);
						double tq = to.dot(look);
						if (tq > 0 && tq < best && to.subtract(look.scale(tq)).length() < 1.0 + e.getBbWidth() * 0.5) { best = tq; stuck = e; }
					}
					LivingEntity st = stuck;
					Vec3 hitAt = eye.add(look.scale(best));
					Fx.line(l, FxOptions.of(FxOptions.SHARD, c2, 0.25F, 5), eye.add(look), hitAt, 0.8);
					if (st != null) Fx.hurt(l, p, st, 6 * m);
					run(l, p, a -> {
						Vec3 at = st != null && st.isAlive() ? st.position().add(0, st.getBbHeight() * 0.6, 0) : hitAt;
						if (a < 20 && a % 4 == 0) { Fx.at(l, FxOptions.of(FxOptions.RING, c1, 0.4F + a * 0.04F, 5).grow(1.5F), at); Fx.sound(l, at, SoundEvents.NOTE_BLOCK_HAT.value(), 0.8F, 1.2F + a * 0.04F); }
						if (a == 20) {
							ElementFx.impact(l, el, at, 4);
							for (int k = 0; k < 10; k++) {
								double ang = k * Math.PI / 5;
								Fx.line(l, FxOptions.of(FxOptions.SHARD, c2, 0.18F, 6), at, at.add(Math.cos(ang) * 5, 0.5, Math.sin(ang) * 5), 0.8);
							}
							for (LivingEntity e : Fx.enemies(l, at, 5)) {
								Fx.hurt(l, p, e, 16 * m);
								Vec3 d = e.position().subtract(at).multiply(1, 0, 1);
								if (d.lengthSqr() > 0.01) { d = d.normalize(); Fx.launch(e, d.x * 0.9, 0.45, d.z * 0.9); }
							}
							Fx.sound(l, at, SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 1.1F);
							return true;
						}
						return false;
					});
					Fx.sound(l, pos, SoundEvents.CROSSBOW_SHOOT, 1F, 0.8F);
				} else {   // 공중 난사: 높이 뛰어올라 떠 있는 동안 아래의 적들에게 화살을 퍼부음
					launchSelf(p, new Vec3(-f.x * 0.3, 1.25, -f.z * 0.3));
					run(l, p, a -> {
						if (a == 8) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
						if (a >= 8 && a < 32 && a % 2 == 0) {
							List<LivingEntity> es = Fx.enemies(l, p.position().add(0, -4, 0), 14);
							Vec3 from = p.position().add(0, 1.2, 0);
							Vec3 to = es.isEmpty() ? p.position().add(f.scale(6)).add((l.getRandom().nextDouble() - 0.5) * 6, -6, (l.getRandom().nextDouble() - 0.5) * 6)
									: es.get((a / 2) % es.size()).position().add(0, 1, 0);
							Fx.line(l, FxOptions.of(FxOptions.SHARD, (a / 2) % 2 == 0 ? c1 : c2, 0.2F, 5), from, to, 0.9);
							Fx.at(l, ElementFx.particle(el), to);
							if (!es.isEmpty()) Fx.hurt(l, p, es.get((a / 2) % es.size()), 7 * m);
							Fx.sound(l, from, SoundEvents.ARROW_SHOOT, 0.7F, 1.3F + (a % 6) * 0.05F);
						}
						return a >= 32;
					});
					Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0xFFFFFF, 0.5F, 12).grow(1.5F), pos.add(0, 0.2, 0), 10, 0.6, 0.05);
					Fx.sound(l, pos, SoundEvents.PHANTOM_FLAP, 1F, 1.2F);
				}
			}
			case SHIELD -> {
				if (s == 0) {   // 방패 돌진
					launchSelf(p, new Vec3(f.x * 1.7, 0.1, f.z * 1.7));
					Set<LivingEntity> once = new HashSet<>();
					run(l, p, a -> {
						for (LivingEntity e : Fx.enemies(l, p.position(), 2.2)) if (once.add(e)) { Fx.hurt(l, p, e, 6 * m); Fx.launch(e, f.x * 1.2, 0.4, f.z * 1.2); }
						Fx.at(l, FxOptions.of(FxOptions.RING, c2, 0.9F, 5).facing(yaw, 0, 0), p.position().add(0, 1, 0).add(f));
						return a >= 7;
					});
					Fx.sound(l, pos, SoundEvents.SHIELD_BLOCK.value(), 1F, 0.7F);
				} else if (s == 1) {   // 도발의 함성
					for (LivingEntity e : Fx.enemies(l, pos, 12)) if (e instanceof Mob mob) mob.setTarget(p);
					p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100, 0));
					for (int k = 0; k < 3; k++) ElementFx.groundRing(l, k == 1 ? 0xFFFFFF : c1, pos, 1 + k * 1.5, 2.5F, 12 + k * 3);
					Fx.sound(l, pos, SoundEvents.RAVAGER_ROAR, 0.7F, 1.4F);
				} else {   // 철벽
					p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 80, 2));
					p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1));
					ElementFx.rune(l, c1, pos, 2.5, 80, 4F);
					Fx.at(l, FxOptions.of(FxOptions.RING, c2, 1.4F, 20).grow(1.2F).facing(yaw, 0, 0), pos.add(0, 1, 0));
					Fx.sound(l, pos, SoundEvents.ANVIL_PLACE, 0.8F, 1.4F);
				}
			}
		}
		return true;
	}
}
