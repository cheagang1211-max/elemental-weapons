package com.elementalweapons.spell;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.WeaponType;

/**
 * 무기 × 속성마다 서로 다른 궁극기 (Shift+우클릭). 번호 = 100 + 무기 순번*10 + 속성 순번.
 * 영상으로 따로 만든 것(엑스칼리버·빙창 낙하·빙하 절단·심연의 협주곡·빙화 만개 등)과
 * 무기마다 원래 있던 궁극기 하나는 GrandSkill 쪽에 그대로 두고, 나머지 속성을 여기서 채움.
 */
public final class ElementUlt extends Spell {
	public static final int BASE = 100;
	private final Element el;
	private final int kind;
	private final WeaponType wt;
	private final Vec3 f, side, t, home;
	private final int col, col2;
	// 기술마다 쓰는 상태
	private final List<LivingEntity> list = new ArrayList<>();
	private final Set<LivingEntity> once = new HashSet<>();
	private final List<Vec3> pts = new ArrayList<>();
	private Vec3 a, b;

	public ElementUlt(ServerLevel level, Player caster, Element el, int kind) {
		super(level, caster);
		this.el = el;
		this.kind = kind;
		this.wt = WeaponType.values()[(kind - BASE) / 10];
		Vec3 look = caster.getLookAngle();
		this.f = new Vec3(look.x, 0, look.z).lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : new Vec3(look.x, 0, look.z).normalize();
		this.side = new Vec3(-f.z, 0, f.x);
		this.home = caster.position();
		this.t = pick(level, caster, f);
		this.col = ElementFx.color(el);
		this.col2 = ElementFx.color2(el);
	}

	public static int id(WeaponType t, Element e) { return BASE + t.ordinal() * 10 + e.ordinal(); }

	/** 이 무기·속성에 여기서 만든 궁극기가 있으면 번호, 없으면 -1 */
	public static int kindFor(WeaponType t, Element e) {
		return name(id(t, e)) != null ? id(t, e) : -1;
	}

	public static String name(int k) {
		if (k < BASE) return null;
		WeaponType t = WeaponType.values()[(k - BASE) / 10];
		Element e = Element.values()[(k - BASE) % 10 < Element.values().length ? (k - BASE) % 10 : 0];
		return switch (t) {
			case SWORD -> switch (e) { case FIRE -> "홍련 검무"; case WATER -> "해일 일격"; case GRASS -> "가시덩굴 성채"; case WIND -> "질풍 검진"; case DARK -> "그림자 단두"; default -> null; };
			case GREATSWORD -> switch (e) { case ELECTRIC -> "뇌신 강림"; case FIRE -> "화산 분쇄"; case WATER -> "심해 강타"; case GRASS -> "대지의 분노"; case WIND -> "폭풍 회전참"; case DARK -> "심연 낙인"; default -> null; };
			case DAGGER -> switch (e) { case ELECTRIC -> "섬전 연살"; case FIRE -> "불꽃 무도"; case WATER -> "물그림자"; case GRASS -> "독가시 비"; case DARK -> "그림자 처형"; case LIGHT -> "천광 난무"; default -> null; };
			case BOW -> switch (e) { case ELECTRIC -> "뇌전 화살비"; case FIRE -> "유성 화살"; case WATER -> "빙결 화살비"; case GRASS -> "덩굴 화살"; case WIND -> "폭풍 화살"; case DARK -> "흑월 화살"; default -> null; };
			case SCYTHE -> switch (e) { case ELECTRIC -> "뇌전 수확"; case FIRE -> "지옥불 수확"; case WATER -> "조수의 낫"; case GRASS -> "생명 흡수"; case WIND -> "회오리 낫"; case LIGHT -> "심판의 낫"; default -> null; };
			case BOOK -> switch (e) { case ELECTRIC -> "뇌전 성서"; case FIRE -> "불새 강림"; case WATER -> "물의 성역"; case WIND -> "바람의 서"; case DARK -> "금단의 서"; case LIGHT -> "천사의 강림"; default -> null; };
			case HAMMER -> switch (e) { case ELECTRIC -> "뇌신의 망치"; case WATER -> "빙산 낙하"; case GRASS -> "대지 진동"; case WIND -> "폭풍 강타"; case DARK -> "중력 붕괴"; case LIGHT -> "성광 낙하"; default -> null; };
			case SPEAR -> switch (e) { case ELECTRIC -> "뇌창 투척"; case FIRE -> "화룡창"; case GRASS -> "천목창"; case DARK -> "흑창 난무"; case LIGHT -> "성창 심판"; default -> null; };
			case KATANA -> switch (e) { case ELECTRIC -> "뇌광 일섬"; case FIRE -> "염천참"; case GRASS -> "벚꽃 난무"; case WIND -> "풍신 삼연참"; case LIGHT -> "월광 천참"; default -> null; };
			case SHIELD -> switch (e) { case ELECTRIC -> "뇌전 결계"; case FIRE -> "화염 방벽"; case WATER -> "물의 장막"; case GRASS -> "가시 성벽"; case WIND -> "폭풍 방패"; case DARK -> "그림자 반격"; case LIGHT -> "성역의 방패"; };
			case GAUNTLET -> switch (e) { case ELECTRIC -> "뇌신 연권"; case FIRE -> "염룡 승천권"; case WATER -> "해신의 권"; case GRASS -> "대지모신의 주먹"; case WIND -> "천풍 백보신권"; case DARK -> "나락 붕권"; case LIGHT -> "여래신장"; };
			case KEY -> null;          // 시공술사는 GrandSkill.AEON
			case TESSERACT -> null;    // 공간술사는 GrandSkill.SPACE
			case FANG -> null;    // 용제는 GrandSkill.DRAGON
			case CLOCK -> null;   // 시간술사는 GrandSkill.CHRONO
			case GUN -> switch (e) { case ELECTRIC -> "초전자포"; case FIRE -> "유성 포격"; case WATER -> "절대영도 저격"; case GRASS -> "세계수의 씨앗"; case WIND -> "폭풍 개틀링"; case DARK -> "종말의 흑탄"; case LIGHT -> "성좌 일제사격"; };
			default -> null;
		};
	}

	// ================================================================ 도움 함수
	private static Vec3 pick(ServerLevel level, Player p, Vec3 fwd) {
		HitResult hit = p.pick(36, 0, false);
		Vec3 t = hit.getType() == HitResult.Type.MISS ? p.position().add(fwd.scale(16)) : hit.getLocation();
		Vec3 flat = t.subtract(p.position()).multiply(1, 0, 1);
		if (flat.length() < 8) t = p.position().add(fwd.scale(10)).add(0, t.y - p.getY(), 0);
		var foes = Fx.enemies(level, t, 8);
		if (!foes.isEmpty()) t = foes.get(0).position();
		return ground(level, t);
	}
	private static Vec3 ground(ServerLevel level, Vec3 v) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(Mth.floor(v.x), Mth.floor(v.y) + 5, Mth.floor(v.z));
		for (int i = 0; i < 40; i++) {
			if (!level.getBlockState(m).isAir() && level.getBlockState(m.above()).isAir()) return new Vec3(v.x, m.getY() + 1, v.z);
			m.move(0, -1, 0);
		}
		return v;
	}
	private Vec3 g(Vec3 v) { return ground(level, v); }
	private Vec3 me() { return caster.position(); }
	private Vec3 chest() { return caster.position().add(0, 1.2, 0); }
	private double rnd(double lo, double hi) { return lo + level.getRandom().nextDouble() * (hi - lo); }
	private Vec3 ringPt(Vec3 c, double r, double ang) { return c.add(Math.cos(ang) * r, 0, Math.sin(ang) * r); }
	private float yaw() { return (float) Math.toDegrees(Math.atan2(-f.x, f.z)); }

	private List<LivingEntity> foes(Vec3 c, double r) { List<LivingEntity> l = new ArrayList<>(Fx.enemies(level, c, r)); l.remove(caster); return l; }
	private void hit(LivingEntity e, float dmg) { Fx.hurt(level, caster, e, dmg); e.damageCooldownTime = 0; }
	private List<LivingEntity> hitAll(Vec3 c, double r, float dmg) { List<LivingEntity> l = foes(c, r); for (LivingEntity e : l) hit(e, dmg); return l; }
	private void strike(Vec3 p) { ElementEffects.strike(el, level, caster, p); }
	private void eff(LivingEntity e, Holder<MobEffect> m, int ticks, int amp) { e.addEffect(new MobEffectInstance(m, ticks, amp)); }
	private void self(Holder<MobEffect> m, int ticks, int amp) { caster.addEffect(new MobEffectInstance(m, ticks, amp, false, false)); }
	private void launch(LivingEntity e, Vec3 v) { Fx.launch(e, v.x, v.y, v.z); }
	private void away(LivingEntity e, Vec3 from, double h, double up) {
		Vec3 d = e.position().subtract(from).multiply(1, 0, 1);
		d = d.lengthSqr() < 1e-3 ? f : d.normalize();
		Fx.launch(e, d.x * h, up, d.z * h);
	}
	private void pull(LivingEntity e, Vec3 to, double s) {
		Vec3 d = to.subtract(e.position());
		if (d.lengthSqr() < 1.5) return;
		Vec3 v = d.normalize().scale(s);
		e.setDeltaMovement(v.x, Math.max(0.02, v.y * 0.5), v.z);
		e.needsSync = true;
	}
	private void moveSelf(Vec3 v) {
		caster.resetFallDistance();
		if (caster instanceof ServerPlayer sp) com.elementalweapons.skill.Skills.launchSelf(sp, v); else caster.setDeltaMovement(v);
	}
	private void tp(Vec3 to) {
		if (caster instanceof ServerPlayer sp) { sp.teleportTo(to.x, to.y, to.z); sp.resetFallDistance(); }
	}
	private void noFall(int max) { if (caster instanceof ServerPlayer sp) com.elementalweapons.skill.Skills.noFall(level, sp, max); }
	private void snd(Vec3 p, SoundEvent s, float v, float pitch) { Fx.sound(level, p, s, v, pitch); }
	private void snd(Vec3 p, Holder<SoundEvent> s, float v, float pitch) { Fx.sound(level, p, s, v, pitch); }
	private void shake(Vec3 c, float pw) { CombatFxNet.shake(level, c, 36, pw); }
	private void dust(Vec3 p, int n, double spread) { Fx.burst(level, ElementFx.dust(el, 1.8F), p, n, spread, 0.05); }
	private void parts(Vec3 p, int n, double spread) { Fx.burst(level, ElementFx.particle(el), p, n, spread, 0.06); }

	/** 바닥에서 솟는 뾰족한 결정/가시/불기둥 */
	private void spike(Vec3 base, double h, float w, int color, int life) {
		Vfx.beam(level, base, base.add(rnd(-0.4, 0.4) * h * 0.2, h, rnd(-0.4, 0.4) * h * 0.2), w, color, life, Vfx.TAPER | Vfx.GROW | Vfx.DIAMOND);
	}
	private void spikes(Vec3 c, double r0, double r1, int n, double h0, double h1, int life) {
		for (int i = 0; i < n; i++) {
			double ang = rnd(0, Math.PI * 2), d = rnd(r0, r1);
			spike(g(ringPt(c, d, ang)), rnd(h0, h1), (float) rnd(0.35, 0.9), i % 3 == 0 ? col2 : col, life + level.getRandom().nextInt(16));
		}
	}
	private void pillar(Vec3 base, double h, float w, int color, int life) {
		Vfx.beam(level, base, base.add(0, h, 0), w, color, life, Vfx.TAPER | Vfx.GROW);
		Vfx.beam(level, base, base.add(0, h, 0), w * 0.35F, 0xFFFFFF, life, Vfx.TAPER | Vfx.GROW);
	}
	/** 지그재그 번개 */
	private void bolt(Vec3 from, Vec3 to, float w, int life) {
		Vec3 prev = from;
		int n = 5;
		for (int i = 1; i <= n; i++) {
			Vec3 p = from.lerp(to, i / (double) n);
			if (i < n) p = p.add(rnd(-1, 1), rnd(-0.5, 0.5), rnd(-1, 1));
			Vfx.beam(level, prev, p, w, col, life, Vfx.DIAMOND);
			Vfx.beam(level, prev, p, w * 0.35F, 0xFFFFFF, life, Vfx.DIAMOND);
			prev = p;
		}
	}
	private void skyBolt(Vec3 ground, float w) { bolt(ground.add(rnd(-2, 2), 22, rnd(-2, 2)), ground, w, 6); level.sendParticles(ParticleTypes.ELECTRIC_SPARK, ground.x, ground.y + 0.5, ground.z, 14, 0.6, 0.4, 0.6, 0.3); }
	/** 큰 폭발: 섬광 + 충격파 + 흔들림 + 피해 + 속성 효과 */
	private List<LivingEntity> boom(Vec3 c, double r, float dmg) {
		Vfx.sun(level, c.add(0, 1, 0), (float) (r * 0.5), 0xFFFFFF, 10);
		Vfx.ring(level, c.add(0, 0.3, 0), 1F, (float) (r * 1.4), 0, 0.8F, col, 16, true);
		Vfx.ring(level, c.add(0, 1.2, 0), 1F, (float) r, 1.2F, 0, col2, 14, false);
		ElementFx.impact(level, el, c, Math.min(4, r * 0.4));
		shake(c, (float) Math.min(1.6, 0.4 + r * 0.1));
		snd(c, SoundEvents.GENERIC_EXPLODE, 1.6F, 0.9F);
		List<LivingEntity> l = hitAll(c, r, dmg);
		for (LivingEntity e : l) { strike(e.position()); away(e, c, 0.8, 0.5); }
		return l;
	}
	private void slashAt(Vec3 c, float yaw, float roll, float r, int color, int life, int delay) { Vfx.slash(level, c, yaw, roll, -90, 180, r, color, life, delay); }

	@Override
	protected boolean update() {
		if (!caster.isAlive() || caster.level() != level) return true;
		return switch (wt) {
			case SWORD -> sword(); case GREATSWORD -> greatsword(); case DAGGER -> dagger(); case BOW -> bow(); case SCYTHE -> scythe();
			case BOOK -> book(); case HAMMER -> hammer(); case SPEAR -> spear(); case KATANA -> katana(); case SHIELD -> shield(); case GAUNTLET -> gauntlet(); case GUN -> gun();
			default -> true;
		};
	}

	// ================================================================ 검 (기사)
	private boolean sword() {
		switch (el) {
			case FIRE -> {   // 홍련 검무: 불꽃 리본을 휘감고 세 번 솟구치는 불꽃 베기 → 앞으로 줄지어 터지는 불기둥
				if (age == 0) { self(MobEffects.RESISTANCE, 60, 2); snd(me(), SoundEvents.BLAZE_SHOOT, 1.5F, 0.6F); }
				if (age < 24 && age % 4 == 0) Vfx.ribbon(level, me(), 1.4F, 3F, 0.45F, age % 8 == 0 ? col : col2, 12, age);
				if (age == 10 || age == 18 || age == 26) {
					int k = (age - 10) / 8;
					Vfx.slash(level, chest().add(f.scale(1.5)), yaw(), 90 + (k - 1) * 25, -70, 160, 3.2F + k * 0.6F, k == 1 ? 0xFFFFFF : col, 10, 0);
					for (LivingEntity e : hitAll(chest().add(f.scale(3)), 4.5, 9)) { e.igniteForSeconds(5); launch(e, new Vec3(0, 0.45, 0)); }
					snd(me(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.8F + k * 0.15F);
				}
				if (age >= 30 && age < 52 && age % 2 == 0) {
					int k = (age - 30) / 2;
					Vec3 c = g(home.add(f.scale(3 + k * 1.6)));
					pillar(c, rnd(4, 7), 1.2F, col, 24);
					level.sendParticles(ParticleTypes.FLAME, c.x, c.y + 0.5, c.z, 16, 0.6, 1.2, 0.6, 0.08);
					for (LivingEntity e : hitAll(c, 2.6, 8)) { e.igniteForSeconds(6); launch(e, new Vec3(0, 0.6, 0)); }
					snd(c, SoundEvents.FIRECHARGE_USE, 1.2F, 0.7F);
				}
				return age >= 60;
			}
			case WATER -> {   // 해일 일격: 검을 높이 들어 물을 모은 뒤 내리쳐 앞으로 거대한 해일을 밀어 보냄
				if (age == 0) { self(MobEffects.RESISTANCE, 50, 2); snd(me(), SoundEvents.TRIDENT_RIPTIDE_3, 1.5F, 0.7F); }
				if (age < 20) { Vec3 c = chest().add(0, 1.5, 0); Fx.burst(level, ElementFx.dust(el, 2F), c, 6, 1.4, 0.02); level.sendParticles(ParticleTypes.SPLASH, c.x, c.y, c.z, 10, 1, 0.5, 1, 0.1); }
				if (age == 20) {
					Vfx.slash(level, chest(), yaw(), 90, -60, 200, 3.5F, 0xFFFFFF, 10, 0);
					Vfx.wave(level, me().add(f.scale(1)), me().add(f.scale(24)), 9F, col, 34);
					a = me().add(f.scale(1));
					shake(me(), 0.8F);
					snd(me(), SoundEvents.GENERIC_SPLASH, 2F, 0.5F);
				}
				if (age > 20 && age <= 44 && a != null) {
					Vec3 front = a.add(f.scale((age - 20) * 1.0));
					for (int i = -4; i <= 4; i++) {
						Vec3 q = g(front.add(side.scale(i * 1.1)));
						level.sendParticles(ParticleTypes.SPLASH, q.x, q.y + 1.5, q.z, 4, 0.3, 1.0, 0.3, 0.3);
					}
					Fx.burst(level, ElementFx.dust(el, 2.4F), front.add(0, 1.5, 0), 6, 4, 0.04);
					for (LivingEntity e : foes(front, 5.5)) if (once.add(e)) { hit(e, 26); launch(e, f.scale(1.5).add(0, 0.6, 0)); eff(e, MobEffects.SLOWNESS, 80, 2); strike(e.position()); }
				}
				return age >= 50;
			}
			case GRASS -> {   // 가시덩굴 성채: 목표 둘레에 덩굴 가시가 세 겹으로 솟아 가두고, 한가운데 꽃이 피며 터짐
				if (age == 0) { Vfx.circle(level, t.add(0, 0.05, 0), 8F, col, 70, false); snd(t, SoundEvents.ROOTED_DIRT_BREAK, 2F, 0.6F); }
				if (age == 6 || age == 14 || age == 22) {
					int k = (age - 6) / 8;
					double r = 8 - k * 2.2;
					for (int i = 0; i < 16; i++) spike(g(ringPt(t, r, i * Math.PI * 2 / 16 + k * 0.3)), rnd(2.5, 4.5) - k * 0.5, 0.7F, k == 1 ? col2 : col, 70 - age);
					for (LivingEntity e : foes(t, r + 1)) { pull(e, t, 0.5); eff(e, MobEffects.SLOWNESS, 60, 5); eff(e, MobEffects.POISON, 80, 1); hit(e, 6); }
					snd(t, SoundEvents.SWEET_BERRY_BUSH_BREAK, 2F, 0.6F);
				}
				if (age == 34) { Vfx.flower(level, t.add(0, 0.6, 0), 4.5F, col, 40, 0); Vfx.flower(level, t.add(0, 0.8, 0), 3F, 0xFF9FD0, 36, 3); }
				if (age == 48) { boom(t, 7, 26); level.sendParticles(ParticleTypes.CHERRY_LEAVES, t.x, t.y + 2, t.z, 80, 4, 2, 4, 0.1); }
				return age >= 70;
			}
			case WIND -> {   // 질풍 검진: 바람의 칼 여덟 자루가 몸 둘레를 돌다가 사방으로 날아가 베고 돌아옴
				if (age == 0) { self(MobEffects.SPEED, 80, 2); snd(me(), SoundEvents.BREEZE_WIND_CHARGE_BURST, 1.5F, 0.8F); }
				Vec3 c = chest();
				if (age < 24) {
					for (int i = 0; i < 8; i++) {
						double ang = age * 0.35 + i * Math.PI / 4;
						Vec3 p = c.add(Math.cos(ang) * 2.4, Math.sin(age * 0.2 + i) * 0.4, Math.sin(ang) * 2.4);
						Vfx.beam(level, p, p.add(Math.cos(ang + 1.57) * 1.3, 0, Math.sin(ang + 1.57) * 1.3), 0.25F, i % 2 == 0 ? col : 0xFFFFFF, 2, Vfx.DIAMOND);
					}
					if (age % 6 == 0) Vfx.ribbon(level, me(), 2.6F, 2.6F, 0.4F, col, 10, age);
				}
				if (age >= 24 && age < 44) {
					double r = 2.4 + (age - 24) * (age < 34 ? 1.4 : -1.4) + (age >= 34 ? 28 : 0);
					r = Math.max(2.4, age < 34 ? 2.4 + (age - 24) * 1.4 : 2.4 + (44 - age) * 1.4);
					for (int i = 0; i < 8; i++) {
						double ang = age * 0.35 + i * Math.PI / 4;
						Vec3 p = c.add(Math.cos(ang) * r, 0, Math.sin(ang) * r);
						Vfx.slash(level, p, (float) Math.toDegrees(ang) + 90, 0, -40, 80, 1.6F, col, 5, 0);
						for (LivingEntity e : foes(p, 2.2)) if (once.add(e)) { hit(e, 14); launch(e, new Vec3(0, 0.7, 0)); strike(e.position()); }
					}
					if (age == 34) once.clear();
					if (age % 4 == 0) snd(c, SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 1.6F);
				}
				return age >= 46;
			}
			case DARK -> {   // 그림자 단두: 세상이 어두워지고, 하늘에서 거대한 그림자 칼날이 목표 위로 떨어져 꽂힘
				if (age == 0) { CombatFxNet.night(level, t, 64, 60, 0x2A0A3A); Vfx.circle(level, t.add(0, 0.05, 0), 6F, col, 40, false); snd(t, SoundEvents.WITHER_AMBIENT, 1.5F, 0.6F); }
				if (age < 20) for (LivingEntity e : foes(t, 8)) { pull(e, t, 0.25); eff(e, MobEffects.SLOWNESS, 20, 4); }
				if (age == 16) Vfx.iceSpear(level, t.add(0, 28, 0), t.add(0, 0.5, 0), 16F, col, 44);
				if (age == 31) {
					Vfx.slash(level, t.add(0, 3, 0), yaw() + 90, 90, -90, 180, 7F, 0xFFFFFF, 10, 0);
					for (LivingEntity e : boom(t, 8, 40)) eff(e, MobEffects.WITHER, 100, 1);
					level.sendParticles(ParticleTypes.LARGE_SMOKE, t.x, t.y + 1, t.z, 60, 3, 1, 3, 0.05);
				}
				return age >= 60;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 대검 (전사)
	private boolean greatsword() {
		switch (el) {
			case ELECTRIC -> {   // 뇌신 강림: 높이 뛰어올라 내리찍으면 둘레에 낙뢰 여덟 줄기 → 가운데 거대한 번개 기둥
				if (age == 0) { moveSelf(new Vec3(f.x * 0.4, 1.3, f.z * 0.4)); self(MobEffects.RESISTANCE, 60, 3); snd(me(), SoundEvents.TRIDENT_THUNDER, 1.4F, 1.4F); }
				if (age > 2 && age < 14) { caster.resetFallDistance(); level.sendParticles(ParticleTypes.ELECTRIC_SPARK, me().x, me().y + 1, me().z, 6, 0.5, 0.8, 0.5, 0.2); }
				if (age == 14) moveSelf(new Vec3(0, -2.4, 0));
				if (age == 18) {
					a = g(me());
					for (int i = 0; i < 8; i++) skyBolt(g(ringPt(a, 6, i * Math.PI / 4)), 0.35F);
					boom(a, 9, 18);
					snd(a, SoundEvents.LIGHTNING_BOLT_THUNDER, 2F, 1F);
				}
				if (a != null && age >= 22 && age < 34 && age % 3 == 0) {
					bolt(a.add(0, 26, 0), a, 1.2F, 5);
					for (LivingEntity e : hitAll(a, 10, 6)) eff(e, MobEffects.SLOWNESS, 30, 3);
					snd(a, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.4F, 1.2F);
				}
				if (age == 18) noFall(60);
				return age >= 40;
			}
			case FIRE -> {   // 화산 분쇄: 내리친 자리에서 용암 균열이 사방으로 달려 나가고 균열 끝마다 불기둥이 터짐
				if (age == 0) { self(MobEffects.RESISTANCE, 60, 2); snd(me(), SoundEvents.BLAZE_AMBIENT, 1.5F, 0.5F); }
				if (age == 10) {
					a = g(me().add(f.scale(2)));
					Vfx.slash(level, chest(), yaw(), 90, -40, 160, 3F, col, 9, 0);
					boom(a, 4, 12);
					for (int i = 0; i < 7; i++) pts.add(ringPt(Vec3.ZERO, 1, i * Math.PI * 2 / 7 + rnd(-0.2, 0.2)));
				}
				if (a != null && age > 10 && age <= 26) {
					double r = (age - 10) * 0.9;
					for (Vec3 d : pts) {
						Vec3 p = g(a.add(d.scale(r)));
						Vfx.beam(level, g(a.add(d.scale(Math.max(0, r - 1.2)))).add(0, 0.08, 0), p.add(0, 0.08, 0), 0.5F, col, 30, Vfx.DIAMOND);
						level.sendParticles(ParticleTypes.LAVA, p.x, p.y + 0.2, p.z, 1, 0.2, 0, 0.2, 0);
						for (LivingEntity e : foes(p, 1.8)) if (once.add(e)) { hit(e, 8); e.igniteForSeconds(6); }
					}
				}
				if (a != null && age == 28) {
					for (Vec3 d : pts) for (int k = 1; k <= 3; k++) {
						Vec3 p = g(a.add(d.scale(k * 4.5)));
						pillar(p, 5 + k, 1.4F, col, 26 + k * 2);
						level.sendParticles(ParticleTypes.FLAME, p.x, p.y + 1, p.z, 20, 0.6, 2, 0.6, 0.1);
						for (LivingEntity e : hitAll(p, 2.6, 14)) { e.igniteForSeconds(8); launch(e, new Vec3(0, 0.9, 0)); }
					}
					shake(a, 1.4F);
					snd(a, SoundEvents.GENERIC_EXPLODE, 2F, 0.6F);
				}
				return age >= 56;
			}
			case WATER -> {   // 심해 강타: 물의 구체 속으로 적을 빨아들였다가 내리쳐 세 겹의 물보라로 날려 보냄
				if (age == 0) { a = g(me().add(f.scale(5))); Vfx.ring(level, a.add(0, 2, 0), 7, 1, 0, 0.6F, col, 24, false); snd(a, SoundEvents.CONDUIT_ACTIVATE, 2F, 0.7F); }
				if (age < 24) {
					Vfx.slashCage(level, a.add(0, 2, 0), 3.4F, 2, 0, col, 8);
					for (LivingEntity e : foes(a, 9)) { pull(e, a.add(0, 1, 0), 0.4); if (age % 6 == 0) hit(e, 3); }
					level.sendParticles(ParticleTypes.BUBBLE_POP, a.x, a.y + 2, a.z, 10, 2, 2, 2, 0.05);
				}
				if (age == 26) { Vfx.slash(level, chest(), yaw(), 90, -70, 200, 3.5F, 0xFFFFFF, 10, 0); }
				if (age == 28 || age == 34 || age == 40) {
					int k = (age - 28) / 6;
					Vfx.ring(level, a.add(0, 0.4, 0), 1, 6 + k * 4, 1.5F, 0, col, 14, false);
					Vfx.ring(level, a.add(0, 0.2, 0), 1, 8 + k * 4, 0, 0.8F, col2, 16, true);
					level.sendParticles(ParticleTypes.SPLASH, a.x, a.y + 1, a.z, 120, 4 + k * 2, 1, 4 + k * 2, 0.4);
					for (LivingEntity e : hitAll(a, 6 + k * 4, k == 0 ? 20 : 8)) { away(e, a, 0.7 + k * 0.3, 0.45); eff(e, MobEffects.SLOWNESS, 80, 2); }
					shake(a, 1F); snd(a, SoundEvents.GENERIC_SPLASH, 2F, 0.6F + k * 0.1F);
				}
				return age >= 50;
			}
			case GRASS -> {   // 대지의 분노: 땅을 내리치면 바위·나무뿌리가 앞으로 길게 솟구쳐 오름
				if (age == 0) { self(MobEffects.RESISTANCE, 50, 2); snd(me(), SoundEvents.ROOTED_DIRT_BREAK, 2F, 0.5F); }
				if (age == 8) { Vfx.slash(level, chest(), yaw(), 90, -50, 170, 3F, col, 9, 0); shake(me(), 1F); }
				if (age >= 10 && age < 34) {
					int k = age - 10;
					Vec3 c = g(home.add(f.scale(2 + k * 1.1)));
					if (k % 2 == 0) Vfx.rocks(level, c, 1.6F, 5, 40);
					spike(c.add(side.scale(rnd(-1.5, 1.5))), rnd(2, 4.5), 0.9F, k % 3 == 0 ? col2 : 0x7A5A3A, 40);
					for (LivingEntity e : foes(c, 2.6)) if (once.add(e)) { hit(e, 24); launch(e, new Vec3(0, 1.1, 0)); eff(e, MobEffects.SLOWNESS, 80, 3); strike(e.position()); }
					if (k % 3 == 0) snd(c, SoundEvents.STONE_BREAK, 1.5F, 0.6F);
				}
				if (age == 34) { Vfx.tree(level, g(home.add(f.scale(28))), 9F, level.getRandom().nextInt(1000), 70); }
				return age >= 44;
			}
			case WIND -> {   // 폭풍 회전참: 두 바퀴 휘돌며 회오리를 일으켜 적을 끌어모은 뒤 하늘로 날려 보냄
				if (age == 0) { self(MobEffects.RESISTANCE, 50, 2); snd(me(), SoundEvents.BREEZE_WIND_CHARGE_BURST, 2F, 0.6F); }
				if (age < 30) {
					if (age % 3 == 0) Vfx.slash(level, chest(), yaw() + age * 24, (float) rnd(-12, 12), 0, 200, 3.6F, age % 6 == 0 ? col : 0xFFFFFF, 7, 0);
					if (age % 5 == 0) Vfx.ribbon(level, me(), 3.5F + age * 0.08F, 6F, 0.6F, col, 14, age);
					for (LivingEntity e : foes(me(), 10)) { pull(e, me(), 0.35); if (age % 5 == 0) hit(e, 3); }
					if (age % 4 == 0) snd(me(), SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 0.7F + age * 0.02F);
				}
				if (age == 30) {
					for (LivingEntity e : hitAll(me(), 6, 24)) { launch(e, new Vec3(0, 1.6, 0)); strike(e.position()); }
					Vfx.ring(level, me().add(0, 1, 0), 1, 12, 3F, 0, col, 16, false);
					Vfx.ribbon(level, me(), 2F, 12F, 0.9F, 0xFFFFFF, 20, 7);
					shake(me(), 1F); snd(me(), SoundEvents.WIND_CHARGE_BURST, 2F, 0.6F);
				}
				return age >= 40;
			}
			case DARK -> {   // 심연 낙인: 목표 땅에 검은 낙인을 새기고, 거대한 어둠의 대검이 떨어져 박히며 심연이 터짐
				if (age == 0) { CombatFxNet.night(level, t, 64, 60, 0x30103A); snd(t, SoundEvents.WITHER_SPAWN, 1F, 1.4F); }
				if (age < 26) { if (age % 8 == 0) Vfx.circle(level, t.add(0, 0.05 + age * 0.002, 0), 4F + age * 0.15F, col, 40, false); for (LivingEntity e : foes(t, 9)) { eff(e, MobEffects.SLOWNESS, 10, 6); } }
				if (age == 12) Vfx.iceSpear(level, t.add(0, 30, 0), t.add(0, 1.5, 0), 20F, col, 50);
				if (age == 30) {
					for (LivingEntity e : boom(t, 9, 38)) { eff(e, MobEffects.WITHER, 100, 1); eff(e, MobEffects.DARKNESS, 60, 0); }
					spikes(t, 2, 9, 18, 1.5, 4, 36);
					level.sendParticles(ParticleTypes.SCULK_SOUL, t.x, t.y + 1, t.z, 40, 4, 1, 4, 0.05);
				}
				return age >= 60;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 단검
	private boolean dagger() {
		switch (el) {
			case ELECTRIC -> {   // 섬전 연살: 번개가 되어 적 사이를 여섯 번 튀어 다니며 벰
				if (age == 0) { a = me(); snd(me(), SoundEvents.TRIDENT_THUNDER, 1.2F, 1.8F); }
				if (age >= 2 && age <= 27 && (age - 2) % 5 == 0) {
					List<LivingEntity> fs = foes(t, 14);
					LivingEntity tg = null;
					for (LivingEntity e : fs) if (!list.contains(e)) { tg = e; break; }
					if (tg == null && !fs.isEmpty()) tg = fs.get(level.getRandom().nextInt(fs.size()));
					Vec3 to = tg != null ? tg.position().add(tg.position().subtract(a).multiply(1, 0, 1).normalize().scale(1.5)) : g(ringPt(t, 5, age));
					to = g(to);
					bolt(a.add(0, 1, 0), to.add(0, 1, 0), 0.4F, 8);
					tp(to); a = to;
					if (tg != null) { list.add(tg); hit(tg, 12); strike(tg.position()); Vfx.slash(level, tg.position().add(0, 1, 0), (float) rnd(0, 360), 40, -60, 140, 1.5F, col, 6, 0); }
					snd(to, SoundEvents.LIGHTNING_BOLT_IMPACT, 1F, 1.6F);
				}
				if (age == 32) { tp(home); for (LivingEntity e : list) if (e.isAlive()) skyBolt(e.position(), 0.6F); for (LivingEntity e : list) hit(e, 10); }
				return age >= 36;
			}
			case FIRE -> {   // 불꽃 무도: 불꽃 고리 위에서 휘돌며 춤추듯 베고, 마지막에 둘레가 폭발
				if (age == 0) { self(MobEffects.RESISTANCE, 50, 2); Vfx.circle(level, me().add(0, 0.05, 0), 5F, col, 46, false); snd(me(), SoundEvents.BLAZE_SHOOT, 1.5F, 1.2F); }
				if (age < 36) {
					if (age % 3 == 0) Vfx.slash(level, chest(), (float) rnd(0, 360), (float) rnd(-50, 50), 0, 160, 2.4F, age % 6 == 0 ? col : 0xFFDD66, 7, 0);
					double ang = age * 0.4;
					Vec3 fl = me().add(Math.cos(ang) * 5, 0.2, Math.sin(ang) * 5);
					level.sendParticles(ParticleTypes.FLAME, fl.x, fl.y, fl.z, 6, 0.2, 0.3, 0.2, 0.02);
					if (age % 6 == 0) for (LivingEntity e : hitAll(me(), 5, 4)) e.igniteForSeconds(4);
				}
				if (age == 38) { for (int i = 0; i < 12; i++) pillar(g(ringPt(me(), 5, i * Math.PI / 6)), 3.5, 0.8F, col, 20); boom(me(), 6, 22); }
				return age >= 46;
			}
			case WATER -> {   // 물그림자: 물로 된 분신 다섯이 사방에서 나타나 동시에 목표를 꿰뚫음
				if (age == 0) { snd(t, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 2F, 0.8F); for (int i = 0; i < 5; i++) pts.add(g(ringPt(t, 7, i * Math.PI * 2 / 5 + 0.4))); }
				if (age < 16) for (Vec3 p : pts) { Fx.burst(level, ElementFx.dust(el, 1.6F), p.add(0, 1, 0), 4, 0.4, 0.02); level.sendParticles(ParticleTypes.SPLASH, p.x, p.y + 1.6, p.z, 4, 0.2, 0.6, 0.2, 0.1); }
				if (age == 16) {
					for (Vec3 p : pts) { Vfx.beam(level, p.add(0, 1, 0), t.add(0, 1, 0), 0.5F, col, 12, Vfx.DIAMOND); Vfx.beam(level, p.add(0, 1, 0), t.add(0, 1, 0), 0.15F, 0xFFFFFF, 12, Vfx.DIAMOND); }
					Vfx.slashCage(level, t.add(0, 1, 0), 2.6F, 10, 6, col, 8);
					for (LivingEntity e : hitAll(t, 4, 30)) { eff(e, MobEffects.SLOWNESS, 80, 3); strike(e.position()); }
					level.sendParticles(ParticleTypes.SPLASH, t.x, t.y + 1, t.z, 80, 2, 1, 2, 0.4);
					snd(t, SoundEvents.PLAYER_ATTACK_CRIT, 1.5F, 1.2F); snd(t, SoundEvents.GENERIC_SPLASH, 1.5F, 1F);
				}
				return age >= 28;
			}
			case GRASS -> {   // 독가시 비: 하늘에서 독가시가 비처럼 쏟아지고 맞은 적은 독에 묶임
				if (age == 0) { Vfx.circle(level, t.add(0, 18, 0), 8F, col, 50, false); snd(t, SoundEvents.SWEET_BERRY_BUSH_BREAK, 2F, 0.5F); }
				if (age >= 8 && age < 44) {
					for (int i = 0; i < 2; i++) {
						Vec3 q = g(t.add(rnd(-8, 8), 0, rnd(-8, 8)));
						Vfx.iceSpear(level, q.add(rnd(-1, 1), 18, rnd(-1, 1)), q.add(0, 0.3, 0), 2.4F, i == 0 ? col : 0xB4FF5A, 22);
					}
					if (age % 4 == 0) for (LivingEntity e : hitAll(t, 9, 4)) { eff(e, MobEffects.POISON, 100, 2); eff(e, MobEffects.SLOWNESS, 30, 2); }
				}
				if (age == 46) { spikes(t, 0, 8, 20, 1.2, 2.5, 40); for (LivingEntity e : hitAll(t, 9, 12)) eff(e, MobEffects.SLOWNESS, 60, 6); }
				return age >= 54;
			}
			case DARK -> {   // 그림자 처형: 어둠 속으로 사라져 적마다 등 뒤에서 X자로 베고 나타남
				if (age == 0) { CombatFxNet.night(level, t, 48, 46, 0x1A0A26); self(MobEffects.INVISIBILITY, 40, 0); list.addAll(foes(t, 12)); snd(me(), SoundEvents.ENDERMAN_TELEPORT, 1.5F, 0.6F); level.sendParticles(ParticleTypes.LARGE_SMOKE, me().x, me().y + 1, me().z, 30, 0.5, 1, 0.5, 0.02); }
				if (age >= 8 && age < 38 && age % 4 == 0) {
					int k = (age - 8) / 4;
					if (k < list.size()) {
						LivingEntity e = list.get(k);
						Vec3 back = e.position().subtract(e.getLookAngle().multiply(1, 0, 1).normalize().scale(1.3));
						tp(g(back));
						Vec3 c = e.position().add(0, e.getBbHeight() * 0.5, 0);
						Vfx.slash(level, c, (float) rnd(0, 360), 45, -70, 140, 1.5F, col, 8, 0);
						Vfx.slash(level, c, (float) rnd(0, 360), -45, -70, 140, 1.5F, 0xFFFFFF, 8, 1);
						hit(e, 22); eff(e, MobEffects.WITHER, 80, 1); eff(e, MobEffects.BLINDNESS, 40, 0);
						snd(c, SoundEvents.PLAYER_ATTACK_CRIT, 1.2F, 0.7F);
					}
				}
				if (age == 40) { tp(home); caster.removeEffect(MobEffects.INVISIBILITY); }
				return age >= 42;
			}
			case LIGHT -> {   // 천광 난무: 빛의 구슬 여섯이 몸 둘레를 돌다가 적마다 빛줄기를 쏘아 꿰뚫음
				if (age == 0) snd(me(), SoundEvents.BEACON_POWER_SELECT, 1.5F, 1.6F);
				Vec3 c = chest();
				if (age < 50 && age % 2 == 0) for (int i = 0; i < 6; i++) {
					double ang = age * 0.15 + i * Math.PI / 3;
					Vec3 p = c.add(Math.cos(ang) * 2.2, 0.8 + Math.sin(age * 0.2 + i) * 0.4, Math.sin(ang) * 2.2);
					Vfx.sun(level, p, 0.35F, col, 3);
					if (age >= 16 && (age + i * 2) % 8 == 0) {
						List<LivingEntity> fs = foes(c, 14);
						if (!fs.isEmpty()) {
							LivingEntity e = fs.get(level.getRandom().nextInt(fs.size()));
							Vec3 q = e.position().add(0, e.getBbHeight() * 0.5, 0);
							Vfx.beam(level, p, q, 0.25F, col, 6, Vfx.DIAMOND); Vfx.beam(level, p, q, 0.08F, 0xFFFFFF, 6, Vfx.DIAMOND);
							hit(e, 5); eff(e, MobEffects.GLOWING, 80, 0);
							snd(q, SoundEvents.AMETHYST_BLOCK_CHIME, 1F, 1.8F);
						}
					}
				}
				if (age == 52) { for (LivingEntity e : foes(c, 14)) { Vfx.beam(level, e.position().add(0, 20, 0), e.position(), 0.9F, col, 12, Vfx.TAPER); hit(e, 14); strike(e.position()); } snd(c, SoundEvents.BEACON_ACTIVATE, 1.5F, 1.8F); }
				return age >= 60;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 활
	private boolean bow() {
		switch (el) {
			case ELECTRIC -> {   // 뇌전 화살비: 하늘로 쏜 화살이 먹구름 마법진이 되어 번개 화살을 퍼부음
				if (age == 0) { Vfx.beam(level, chest(), t.add(0, 20, 0), 0.2F, col, 10, Vfx.DIAMOND); snd(me(), SoundEvents.ARROW_SHOOT, 1.5F, 0.8F); }
				if (age == 8) { Vfx.circle(level, t.add(0, 20, 0), 9F, col, 50, false); snd(t, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5F, 1.4F); }
				if (age >= 12 && age < 50 && age % 2 == 0) {
					Vec3 q = g(t.add(rnd(-8, 8), 0, rnd(-8, 8)));
					bolt(q.add(0, 20, 0), q, 0.25F, 4);
					for (LivingEntity e : hitAll(q, 2.2, 6)) eff(e, MobEffects.SLOWNESS, 20, 3);
					if (age % 6 == 0) snd(q, SoundEvents.LIGHTNING_BOLT_IMPACT, 1F, 1.5F);
				}
				if (age == 52) { skyBolt(t, 1.4F); boom(t, 7, 18); }
				return age >= 58;
			}
			case FIRE -> {   // 유성 화살: 시위에 불을 모아 거대한 불화살 하나를 쏘아 목표를 불바다로
				if (age == 0) { self(MobEffects.SLOWNESS, 18, 3); snd(me(), SoundEvents.BLAZE_SHOOT, 1.5F, 0.5F); }
				if (age < 18) { Vec3 c = chest().add(f.scale(1)); Vfx.sun(level, c, 0.3F + age * 0.04F, col, 3); level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 6, 0.3, 0.3, 0.3, 0.05); }
				if (age == 18) { Vfx.iceSpear(level, chest().add(f.scale(1)), t.add(0, 1, 0), 6F, col, 24); snd(me(), SoundEvents.ARROW_SHOOT, 2F, 0.5F); }
				if (age == 27) {
					boom(t, 8, 32);
					for (int i = 0; i < 14; i++) pillar(g(ringPt(t, rnd(1, 7), rnd(0, Math.PI * 2))), rnd(2, 5), 0.9F, col, 40);
					for (LivingEntity e : foes(t, 9)) e.igniteForSeconds(10);
				}
				if (age > 27 && age < 70 && age % 10 == 0) for (LivingEntity e : hitAll(t, 7, 3)) e.igniteForSeconds(4);
				return age >= 70;
			}
			case WATER -> {   // 빙결 화살비: 얼음 화살이 쏟아져 꽂히고 땅이 눈꽃 모양으로 얼어붙음
				if (age == 0) { Vfx.beam(level, chest(), t.add(0, 18, 0), 0.2F, col, 10, Vfx.DIAMOND); snd(me(), SoundEvents.ARROW_SHOOT, 1.5F, 1.2F); }
				if (age == 8) Vfx.flake(level, t, 9F, col, 60);
				if (age >= 8 && age < 40) {
					Vec3 q = g(t.add(rnd(-8, 8), 0, rnd(-8, 8)));
					Vfx.iceSpear(level, q.add(rnd(-2, 2), 16, rnd(-2, 2)), q.add(0, 0.4, 0), 3F, col, 26);
					if (age % 4 == 0) for (LivingEntity e : hitAll(t, 9, 4)) { eff(e, MobEffects.SLOWNESS, 40, 4); e.setTicksFrozen(Math.max(e.getTicksFrozen(), 160)); }
					if (age % 5 == 0) snd(q, SoundEvents.GLASS_BREAK, 0.8F, 1.6F);
				}
				if (age == 42) { spikes(t, 0, 8, 18, 1.5, 3.5, 40); for (LivingEntity e : hitAll(t, 9, 16)) eff(e, MobEffects.SLOWNESS, 100, 6); snd(t, SoundEvents.GLASS_BREAK, 2F, 0.6F); }
				return age >= 52;
			}
			case GRASS -> {   // 덩굴 화살: 꽂힌 화살에서 거대한 나무가 자라나고 덩굴이 사방의 적을 끌어와 묶음
				if (age == 0) { Vfx.iceSpear(level, chest().add(f.scale(1)), t.add(0, 0.6, 0), 3F, col, 18); snd(me(), SoundEvents.ARROW_SHOOT, 1.5F, 0.9F); }
				if (age == 7) { Vfx.tree(level, t, 10F, level.getRandom().nextInt(1000), 80); snd(t, SoundEvents.ROOTED_DIRT_BREAK, 2F, 0.6F); }
				if (age >= 10 && age < 60 && age % 5 == 0) {
					for (LivingEntity e : foes(t, 12)) {
						Vfx.beam(level, t.add(0, 1, 0), e.position().add(0, 0.6, 0), 0.25F, col, 6, Vfx.TAPER);
						pull(e, t, 0.3); hit(e, 3); eff(e, MobEffects.SLOWNESS, 20, 4); eff(e, MobEffects.POISON, 60, 1);
					}
				}
				if (age == 60) { boom(t, 6, 20); level.sendParticles(ParticleTypes.CHERRY_LEAVES, t.x, t.y + 3, t.z, 60, 4, 3, 4, 0.1); }
				return age >= 70;
			}
			case WIND -> {   // 폭풍 화살: 화살이 꽂힌 자리에 거대한 회오리가 3초 동안 적을 빨아올림
				if (age == 0) { Vfx.iceSpear(level, chest().add(f.scale(1)), t.add(0, 0.6, 0), 3F, 0xFFFFFF, 16); snd(me(), SoundEvents.ARROW_SHOOT, 1.5F, 1.4F); }
				if (age >= 6 && age < 66) {
					if (age % 4 == 0) { Vfx.ribbon(level, t, 2.5F + (age % 12) * 0.2F, 12F, 0.8F, age % 8 == 0 ? col : 0xFFFFFF, 14, age); }
					level.sendParticles(ParticleTypes.CLOUD, t.x, t.y + rnd(0, 10), t.z, 3, 1.5, 0.5, 1.5, 0.05);
					for (LivingEntity e : foes(t, 11)) {
						Vec3 d = t.subtract(e.position()).multiply(1, 0, 1);
						Vec3 tan = new Vec3(-d.z, 0, d.x).normalize().scale(0.25);
						Vec3 v = d.lengthSqr() > 1 ? d.normalize().scale(0.25).add(tan) : tan;
						e.setDeltaMovement(v.x, 0.18, v.z); e.needsSync = true;
						if (age % 6 == 0) hit(e, 3);
					}
					if (age % 10 == 0) snd(t, SoundEvents.BREEZE_IDLE_GROUND, 2F, 0.6F);
				}
				if (age == 66) { for (LivingEntity e : hitAll(t, 10, 18)) { away(e, t, 1.4, 0.6); strike(e.position()); } Vfx.ring(level, t.add(0, 3, 0), 1, 14, 0, 1, col, 14, true); }
				return age >= 70;
			}
			case DARK -> {   // 흑월 화살: 쏘아 올린 화살들이 검은 달로 모여 적을 끌어당기고 터짐
				if (age == 0) snd(me(), SoundEvents.ARROW_SHOOT, 1.5F, 0.6F);
				Vec3 moon = t.add(0, 7, 0);
				if (age < 20 && age % 2 == 0) Vfx.beam(level, chest(), moon.add(rnd(-1, 1), rnd(-1, 1), rnd(-1, 1)), 0.12F, col, 8, Vfx.DIAMOND);
				if (age >= 16 && age < 56) {
					Vfx.sun(level, moon, 1.6F + Math.min(1.6F, (age - 16) * 0.05F), col, 3);
					Vfx.ring(level, moon, 5F, 1.6F, 0, 0.2F, col2, 4, false);
					for (LivingEntity e : foes(t, 13)) { pull(e, moon, 0.3); if (age % 8 == 0) { hit(e, 4); eff(e, MobEffects.WITHER, 40, 0); } }
					level.sendParticles(ParticleTypes.REVERSE_PORTAL, moon.x, moon.y, moon.z, 8, 3, 3, 3, 0.1);
				}
				if (age == 56) { for (LivingEntity e : hitAll(moon, 9, 34)) { away(e, moon, 1, 0.3); eff(e, MobEffects.DARKNESS, 60, 0); } Vfx.sun(level, moon, 5F, 0xFFFFFF, 10); Vfx.ring(level, moon, 1, 16, 0, 1.2F, col, 16, false); shake(moon, 1.3F); snd(moon, SoundEvents.GENERIC_EXPLODE, 2F, 0.6F); }
				return age >= 64;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 낫
	private boolean scythe() {
		switch (el) {
			case ELECTRIC -> {   // 뇌전 수확: 번개 두른 낫으로 세 바퀴 휘돌며 점점 넓게 거둠
				if (age == 0) snd(me(), SoundEvents.TRIDENT_THUNDER, 1.4F, 1.2F);
				if (age == 6 || age == 16 || age == 26) {
					int k = (age - 6) / 10;
					float r = 3.5F + k * 2.5F;
					Vfx.slash(level, chest(), yaw(), (float) rnd(-8, 8), 0, 360, r, col, 10, 0);
					Vfx.slash(level, chest().add(0, 0.2, 0), yaw() + 30, (float) rnd(-8, 8), 0, -360, r - 0.6F, 0xFFFFFF, 9, 1);
					for (LivingEntity e : hitAll(me(), r + 1, 10 + k * 4)) { skyBolt(e.position(), 0.3F); away(e, me(), 0.4, 0.3); }
					snd(me(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.7F + k * 0.15F);
				}
				return age >= 36;
			}
			case FIRE -> {   // 지옥불 수확: 둘레에 지옥불이 둥글게 솟고, 낫을 크게 휘둘러 불의 원을 거둬들임
				if (age == 0) { CombatFxNet.night(level, me(), 48, 50, 0x5A1A0A); snd(me(), SoundEvents.BLAZE_AMBIENT, 2F, 0.5F); }
				if (age < 30 && age % 3 == 0) {
					for (int i = 0; i < 4; i++) { Vec3 q = g(ringPt(me(), 8, rnd(0, Math.PI * 2))); Vfx.beam(level, q, q.add(0, rnd(2, 4), 0), 0.8F, 0x4AA0FF, 12, Vfx.TAPER | Vfx.GROW); level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, q.x, q.y + 0.4, q.z, 4, 0.3, 0.4, 0.3, 0.02); }
					for (LivingEntity e : foes(me(), 9)) { pull(e, me(), 0.2); e.igniteForSeconds(3); }
				}
				if (age == 32) {
					Vfx.slash(level, chest(), yaw(), 0, 0, 360, 8F, col, 12, 0);
					Vfx.slash(level, chest().add(0, 0.3, 0), yaw() + 40, 6, 0, 360, 7F, 0xFFAA33, 11, 1);
					for (LivingEntity e : hitAll(me(), 9, 34)) { e.igniteForSeconds(10); launch(e, new Vec3(0, 0.6, 0)); strike(e.position()); }
					shake(me(), 1F); snd(me(), SoundEvents.GENERIC_EXPLODE, 1.5F, 0.7F);
				}
				return age >= 46;
			}
			case WATER -> {   // 조수의 낫: 사방으로 초승달 물결 여덟 개를 날려 보냄 (두 번)
				if (age == 0) snd(me(), SoundEvents.TRIDENT_RIPTIDE_2, 1.5F, 0.9F);
				if (age == 6 || age == 20) {
					double off = age == 20 ? Math.PI / 8 : 0;
					for (int i = 0; i < 8; i++) {
						double ang = off + i * Math.PI / 4;
						Vec3 d = new Vec3(Math.cos(ang), 0, Math.sin(ang));
						Vfx.wave(level, me().add(d.scale(1.5)), me().add(d.scale(14)), 2.6F, col, 20);
						for (LivingEntity e : foes(me(), 14)) {
							Vec3 rel = e.position().subtract(me()).multiply(1, 0, 1);
							if (rel.lengthSqr() > 0.01 && rel.normalize().dot(d) > 0.93 && once.add(e)) { hit(e, 18); launch(e, d.scale(1.0).add(0, 0.35, 0)); eff(e, MobEffects.SLOWNESS, 60, 2); }
						}
					}
					once.clear();
					Vfx.slash(level, chest(), yaw(), 0, 0, 360, 3F, 0xFFFFFF, 9, 0);
					snd(me(), SoundEvents.GENERIC_SPLASH, 1.5F, 0.8F);
				}
				return age >= 34;
			}
			case GRASS -> {   // 생명 흡수: 덩굴이 주변 적을 붙잡아 생명을 빨아들여 자신을 치유
				if (age == 0) { Vfx.circle(level, me().add(0, 0.05, 0), 10F, col, 70, false); list.addAll(foes(me(), 11)); snd(me(), SoundEvents.SCULK_CATALYST_BLOOM, 2F, 0.8F); }
				if (age < 60 && age % 4 == 0) {
					for (LivingEntity e : list) {
						if (!e.isAlive()) continue;
						Vfx.beam(level, e.position().add(0, 1, 0), chest(), 0.2F, col, 5, Vfx.TAPER);
						eff(e, MobEffects.SLOWNESS, 10, 6);
						hit(e, 3);
						caster.heal(0.5F);
					}
					level.sendParticles(ParticleTypes.HAPPY_VILLAGER, me().x, me().y + 1, me().z, 6, 0.6, 0.8, 0.6, 0);
				}
				if (age == 60) { Vfx.flower(level, me().add(0, 0.3, 0), 3F, col, 30, 0); for (LivingEntity e : list) if (e.isAlive()) { hit(e, 16); strike(e.position()); } self(MobEffects.REGENERATION, 100, 1); }
				return age >= 66;
			}
			case WIND -> {   // 회오리 낫: 거대한 바람 낫을 앞으로 던져 회전하며 베고 되돌아옴
				if (age == 0) { a = chest(); snd(me(), SoundEvents.BREEZE_WIND_CHARGE_BURST, 1.5F, 0.9F); }
				if (age < 40) {
					double d = age < 20 ? age * 0.9 : (40 - age) * 0.9;
					Vec3 c = home.add(0, 1.2, 0).add(f.scale(d));
					Vfx.slash(level, c, yaw() + age * 50, (float) rnd(-6, 6), 0, 300, 2.8F, age % 2 == 0 ? col : 0xFFFFFF, 4, 0);
					if (age % 4 == 0) Vfx.ribbon(level, c.add(0, -1.2, 0), 2F, 3F, 0.4F, col, 8, age);
					for (LivingEntity e : foes(c, 3.2)) { if (age % 3 == 0) hit(e, 5); pull(e, c, 0.3); }
					if (age % 4 == 0) snd(c, SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 1.3F);
				}
				return age >= 40;
			}
			case LIGHT -> {   // 심판의 낫: 하늘에서 거대한 빛의 초승달이 내려와 목표를 세로로 가름
				if (age == 0) { Vfx.circle(level, t.add(0, 16, 0), 6F, col, 30, false); snd(t, SoundEvents.BEACON_ACTIVATE, 1.5F, 1.4F); }
				if (age < 20) for (LivingEntity e : foes(t, 8)) eff(e, MobEffects.SLOWNESS, 10, 5);
				if (age == 18) {
					Vfx.slash(level, t.add(0, 4, 0), yaw() + 90, 90, 90 - 120, 240, 9F, 0xFFFFFF, 14, 0);
					Vfx.slash(level, t.add(0, 4, 0), yaw() + 90, 90, 90 - 110, 220, 8F, col, 14, 1);
				}
				if (age == 22) { boom(t, 7, 36); pillar(t, 18, 1.8F, col, 24); for (LivingEntity e : foes(t, 8)) eff(e, MobEffects.GLOWING, 120, 0); }
				return age >= 44;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 마법서
	private boolean book() {
		switch (el) {
			case ELECTRIC -> {   // 뇌전 성서: 공중에 펼친 마법진이 적을 하나씩 겨눠 번개를 내리꽂음
				if (age == 0) { Vfx.circle(level, me().add(0, 6, 0), 5F, col, 64, false); snd(me(), SoundEvents.ENCHANTMENT_TABLE_USE, 2F, 0.8F); }
				if (age >= 10 && age < 60 && age % 5 == 0) {
					List<LivingEntity> fs = foes(me(), 16);
					if (!fs.isEmpty()) {
						LivingEntity e = fs.get(level.getRandom().nextInt(fs.size()));
						bolt(me().add(0, 6, 0), e.position().add(0, 1, 0), 0.4F, 5);
						hit(e, 8); eff(e, MobEffects.SLOWNESS, 20, 4);
						for (LivingEntity o : foes(e.position(), 4)) if (o != e) { Vfx.beam(level, e.position().add(0, 1, 0), o.position().add(0, 1, 0), 0.15F, col, 4, Vfx.DIAMOND); hit(o, 3); }
						snd(e.position(), SoundEvents.LIGHTNING_BOLT_IMPACT, 1F, 1.4F);
					}
				}
				return age >= 64;
			}
			case FIRE -> {   // 불새 강림: 불꽃 날개의 불새가 앞으로 날아가며 지나간 땅을 불태우고 끝에서 폭발
				if (age == 0) { a = chest().add(f.scale(1)); snd(me(), SoundEvents.BLAZE_SHOOT, 2F, 0.4F); }
				if (age < 30) {
					a = a.add(f.scale(0.9)).add(0, Math.sin(age * 0.3) * 0.05, 0);
					Vfx.sun(level, a, 1.2F, col, 4);
					for (int sd = -1; sd <= 1; sd += 2) {
						Vec3 w = a.add(side.scale(sd * 2.4)).add(0, Math.sin(age * 0.6) * 0.8, 0);
						Vfx.beam(level, a, w, 0.6F, col, 3, Vfx.TAPER);
						Vfx.beam(level, w, w.add(side.scale(sd * 1.4)).subtract(f.scale(1)), 0.4F, 0xFFAA33, 3, Vfx.TAPER);
					}
					Vfx.beam(level, a, a.subtract(f.scale(3)), 0.5F, 0xFFAA33, 3, Vfx.TAPER);
					Vec3 gr = g(a);
					level.sendParticles(ParticleTypes.FLAME, gr.x, gr.y + 0.3, gr.z, 8, 0.8, 0.2, 0.8, 0.02);
					for (LivingEntity e : foes(a, 3)) if (once.add(e)) { hit(e, 14); e.igniteForSeconds(8); }
				}
				if (age == 30) boom(a, 7, 24);
				return age >= 38;
			}
			case WATER -> {   // 물의 성역: 물의 결계를 펼쳐 안의 아군은 회복, 적은 물살에 휩쓸림
				if (age == 0) { Vfx.circle(level, me().add(0, 0.05, 0), 9F, col, 100, false); Vfx.flower(level, me().add(0, 0.1, 0), 4F, col, 90, 0); snd(me(), SoundEvents.CONDUIT_ACTIVATE, 2F, 1F); }
				if (age < 100 && age % 10 == 0) {
					Vfx.ring(level, me().add(0, 0.2, 0), 1, 9, 0, 0.5F, col2, 14, true);
					for (Player pl : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(9))) { pl.heal(2F); pl.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 1)); }
					for (LivingEntity e : foes(me(), 9)) { hit(e, 5); away(e, me(), 0.5, 0.2); eff(e, MobEffects.SLOWNESS, 30, 3); }
					level.sendParticles(ParticleTypes.SPLASH, me().x, me().y + 1, me().z, 40, 5, 0.5, 5, 0.2);
				}
				return age >= 100;
			}
			case WIND -> {   // 바람의 서: 책장이 회오리처럼 날려 적을 띄웠다가 한꺼번에 내리꽂음
				if (age == 0) { list.addAll(foes(me(), 12)); snd(me(), SoundEvents.BREEZE_WIND_CHARGE_BURST, 2F, 0.7F); }
				if (age < 30) {
					if (age % 4 == 0) Vfx.ribbon(level, me(), 4F, 7F, 0.5F, age % 8 == 0 ? col : 0xFFFFFF, 12, age);
					level.sendParticles(ParticleTypes.CLOUD, me().x, me().y + 3, me().z, 6, 4, 2, 4, 0.05);
					for (LivingEntity e : list) if (e.isAlive()) { e.setDeltaMovement(0, 0.35, 0); e.needsSync = true; }
				}
				if (age == 34) { for (LivingEntity e : list) if (e.isAlive()) { e.setDeltaMovement(0, -3, 0); e.needsSync = true; } }
				if (age == 38) { for (LivingEntity e : list) if (e.isAlive()) { hit(e, 28); Vfx.ring(level, e.position().add(0, 0.2, 0), 0.5F, 3F, 0, 0.4F, col, 10, true); strike(e.position()); } shake(me(), 1F); snd(me(), SoundEvents.MACE_SMASH_GROUND_HEAVY, 2F, 0.8F); }
				return age >= 44;
			}
			case DARK -> {   // 금단의 서: 적마다 발밑에 어둠의 문이 열리고 그림자 기둥이 솟구침
				if (age == 0) { CombatFxNet.night(level, me(), 48, 50, 0x200A30); list.addAll(foes(me(), 15)); snd(me(), SoundEvents.ENDER_DRAGON_GROWL, 1F, 1.6F); }
				if (age == 4) for (LivingEntity e : list) Vfx.circle(level, e.position().add(0, 0.05, 0), 2.2F, col, 30, false);
				if (age < 24) for (LivingEntity e : list) if (e.isAlive()) eff(e, MobEffects.SLOWNESS, 5, 6);
				if (age == 24) {
					for (LivingEntity e : list) if (e.isAlive()) { pillar(e.position(), 9, 1.4F, col, 24); hit(e, 30); eff(e, MobEffects.WITHER, 100, 1); launch(e, new Vec3(0, 1.0, 0)); }
					snd(me(), SoundEvents.WITHER_SHOOT, 1.5F, 0.6F);
				}
				return age >= 50;
			}
			case LIGHT -> {   // 천사의 강림: 빛의 날개를 펼치고 하늘에서 빛기둥 일곱 줄기가 쏟아져 아군을 치유
				if (age == 0) { self(MobEffects.RESISTANCE, 60, 2); snd(me(), SoundEvents.BEACON_ACTIVATE, 2F, 1.4F); }
				if (age < 50 && age % 4 == 0) for (int sd = -1; sd <= 1; sd += 2) {
					Vec3 c = chest().add(0, 0.4, 0).subtract(f.scale(0.3));
					for (int k = 0; k < 3; k++) Vfx.beam(level, c, c.add(side.scale(sd * (2.5 - k * 0.4))).add(0, 1.2 - k * 0.6, 0).subtract(f.scale(0.4)), 0.5F - k * 0.1F, col, 5, Vfx.TAPER);
				}
				if (age >= 10 && age < 45 && age % 5 == 0) {
					Vec3 q = g(me().add(rnd(-9, 9), 0, rnd(-9, 9)));
					List<LivingEntity> fs = foes(me(), 12);
					if (!fs.isEmpty() && level.getRandom().nextBoolean()) q = fs.get(level.getRandom().nextInt(fs.size())).position();
					pillar(q, 20, 1.6F, col, 14);
					for (LivingEntity e : hitAll(q, 2.8, 14)) eff(e, MobEffects.GLOWING, 100, 0);
					for (Player pl : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(10))) pl.heal(1.5F);
					snd(q, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 1.4F);
				}
				return age >= 52;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 망치
	private boolean hammer() {
		switch (el) {
			case ELECTRIC -> {   // 뇌신의 망치: 망치를 들어 올려 하늘의 번개를 받은 뒤 내리쳐, 거대한 번개 기둥과 연쇄 번개
				if (age == 0) { self(MobEffects.RESISTANCE, 50, 2); snd(me(), SoundEvents.TRIDENT_THUNDER, 2F, 0.8F); }
				if (age == 6) bolt(me().add(0, 24, 0), chest().add(0, 1.2, 0), 0.8F, 10);
				if (age < 18) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, me().x, me().y + 2.5, me().z, 8, 0.4, 0.4, 0.4, 0.3);
				if (age == 18) {
					a = g(me().add(f.scale(3)));
					bolt(a.add(0, 30, 0), a, 2F, 10);
					List<LivingEntity> l = boom(a, 8, 30);
					for (LivingEntity e : l) for (LivingEntity o : foes(e.position(), 6)) if (o != e && once.add(o)) { bolt(e.position().add(0, 1, 0), o.position().add(0, 1, 0), 0.25F, 6); hit(o, 10); }
					snd(a, SoundEvents.LIGHTNING_BOLT_THUNDER, 2F, 0.8F);
				}
				return age >= 30;
			}
			case WATER -> {   // 빙산 낙하: 하늘에서 커다란 빙산 다섯 덩이가 떨어져 부서짐
				if (age == 0) { Vfx.circle(level, t.add(0, 20, 0), 9F, col, 50, false); snd(t, SoundEvents.GLASS_BREAK, 1.5F, 0.4F); for (int i = 0; i < 5; i++) pts.add(g(i == 0 ? t : ringPt(t, 5, i * Math.PI / 2 + 0.4))); }
				for (int i = 0; i < pts.size(); i++) {
					int at = 6 + i * 6;
					Vec3 q = pts.get(i);
					if (age == at) Vfx.iceSpear(level, q.add(0, 22, 0), q.add(0, 2, 0), 7F, col, 30);
					if (age == at + 10) {
						Vfx.flake(level, q, 4F, col, 40);
						spikes(q, 0, 3, 8, 1, 2.5, 30);
						for (LivingEntity e : hitAll(q, 3.5, i == 0 ? 26 : 14)) { eff(e, MobEffects.SLOWNESS, 80, 4); e.setTicksFrozen(200); launch(e, new Vec3(0, 0.5, 0)); }
						shake(q, 0.9F); snd(q, SoundEvents.GLASS_BREAK, 2F, 0.6F);
					}
				}
				return age >= 56;
			}
			case GRASS -> {   // 대지 진동: 세 번 땅을 내리쳐 점점 넓게 퍼지는 지진과 바위 파편
				if (age == 0) self(MobEffects.RESISTANCE, 50, 2);
				if (age == 8 || age == 20 || age == 32) {
					int k = (age - 8) / 12;
					double r = 5 + k * 4;
					Vfx.ring(level, me().add(0, 0.2, 0), 1F, (float) r, 0, 1.2F, col, 16, true);
					Vfx.rocks(level, me(), (float) r * 0.6F, 10 + k * 6, 40);
					spikes(me(), r * 0.5, r, 8 + k * 4, 1, 2.5, 30);
					for (LivingEntity e : hitAll(me(), r, 10 + k * 3)) { launch(e, new Vec3(0, 0.8, 0)); eff(e, MobEffects.SLOWNESS, 60, 3); }
					shake(me(), 0.8F + k * 0.3F); snd(me(), SoundEvents.MACE_SMASH_GROUND_HEAVY, 2F, 0.7F - k * 0.1F);
				}
				return age >= 44;
			}
			case WIND -> {   // 폭풍 강타: 망치를 휘둘러 앞으로 굴러가는 거대한 회오리 충격파를 보냄
				if (age == 0) { a = me().add(f.scale(2)); snd(me(), SoundEvents.WIND_CHARGE_BURST, 2F, 0.6F); }
				if (age == 6) Vfx.slash(level, chest(), yaw(), 90, -60, 180, 3F, 0xFFFFFF, 9, 0);
				if (age >= 6 && age < 36) {
					a = g(a.add(f.scale(0.8)));
					if (age % 3 == 0) Vfx.ribbon(level, a, 2.6F, 5F, 0.7F, age % 6 == 0 ? col : 0xFFFFFF, 10, age);
					level.sendParticles(ParticleTypes.CLOUD, a.x, a.y + 1, a.z, 6, 1.4, 1.5, 1.4, 0.05);
					for (LivingEntity e : foes(a, 3.5)) if (once.add(e)) { hit(e, 26); launch(e, f.scale(1.2).add(0, 1.0, 0)); strike(e.position()); }
				}
				return age >= 38;
			}
			case DARK -> {   // 중력 붕괴: 목표에 검은 구멍이 열려 주변을 모두 빨아들이고 안으로 무너지며 터짐
				if (age == 0) { CombatFxNet.night(level, t, 48, 70, 0x14061E); snd(t, SoundEvents.WARDEN_SONIC_CHARGE, 2F, 0.6F); }
				Vec3 c = t.add(0, 2.5, 0);
				if (age >= 4 && age < 56) {
					Vfx.sun(level, c, 1.4F, 0x6A2AAA, 3);
					if (age % 4 == 0) Vfx.ring(level, c, 7F, 1.2F, 0, 0.25F, col, 8, true);
					level.sendParticles(ParticleTypes.REVERSE_PORTAL, c.x, c.y, c.z, 14, 4, 2, 4, 0.2);
					for (LivingEntity e : foes(t, 14)) { pull(e, c, 0.35); if (age % 8 == 0) hit(e, 3); }
				}
				if (age == 56) { for (LivingEntity e : boom(t, 7, 40)) eff(e, MobEffects.DARKNESS, 80, 0); Vfx.sun(level, c, 6F, 0xFFFFFF, 8); }
				return age >= 64;
			}
			case LIGHT -> {   // 성광 낙하: 빛의 거대한 망치가 하늘에서 떨어져 목표를 짓눌러 부숨
				if (age == 0) { Vfx.circle(level, t.add(0, 0.05, 0), 7F, col, 40, false); snd(t, SoundEvents.BEACON_ACTIVATE, 2F, 1F); }
				if (age < 26) { double h = 26 - age; Vec3 c = t.add(0, h, 0); Vfx.sun(level, c, 2.6F, col, 3); Vfx.beam(level, c, c.add(0, 4, 0), 1.6F, col, 3, Vfx.TAPER); }
				if (age == 26) { boom(t, 9, 38); pillar(t, 22, 2.4F, col, 20); spikes(t, 2, 8, 14, 1.5, 3, 30); for (LivingEntity e : foes(t, 10)) eff(e, MobEffects.GLOWING, 100, 0); }
				return age >= 44;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 창
	private boolean spear() {
		switch (el) {
			case ELECTRIC -> {   // 뇌창 투척: 번개를 모아 만든 거대한 창을 던져 일직선으로 꿰뚫고, 꿰뚫린 적 사이로 번개가 튐
				if (age == 0) { self(MobEffects.SLOWNESS, 14, 3); snd(me(), SoundEvents.TRIDENT_THUNDER, 1.5F, 1.3F); }
				if (age < 14) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, chest().x, chest().y + 0.8, chest().z, 10, 0.6, 0.3, 0.6, 0.3);
				if (age == 14) {
					Vec3 s0 = chest().add(f.scale(1)), e0 = s0.add(f.scale(30));
					Vfx.iceSpear(level, s0, e0, 6F, col, 18);
					bolt(s0, e0, 0.5F, 12);
					for (LivingEntity e : foes(s0.add(f.scale(15)), 16)) {
						Vec3 rel = e.position().add(0, 1, 0).subtract(s0);
						double along = rel.dot(f);
						if (along < 0 || along > 30 || rel.subtract(f.scale(along)).length() > 2.5) continue;
						list.add(e); hit(e, 28); launch(e, f.scale(0.8).add(0, 0.3, 0)); strike(e.position());
					}
					for (int i = 1; i < list.size(); i++) bolt(list.get(i - 1).position().add(0, 1, 0), list.get(i).position().add(0, 1, 0), 0.3F, 8);
					snd(me(), SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5F, 1.6F);
				}
				return age >= 26;
			}
			case FIRE -> {   // 화룡창: 창끝에서 나선을 그리는 불의 용이 뿜어져 나가 목표에서 폭발
				if (age == 0) { a = chest().add(f.scale(1)); snd(me(), SoundEvents.ENDER_DRAGON_SHOOT, 2F, 0.8F); }
				if (age < 24) {
					Vec3 head = a.add(f.scale(age * 1.0));
					double ang = age * 0.8;
					Vec3 off = side.scale(Math.cos(ang) * 1.2).add(0, Math.sin(ang) * 1.2, 0);
					Vfx.sun(level, head.add(off), 0.9F, col, 6);
					Vfx.beam(level, head.add(off), head.add(off).subtract(f.scale(2.5)), 0.9F, 0xFFAA33, 6, Vfx.TAPER);
					level.sendParticles(ParticleTypes.FLAME, head.x, head.y, head.z, 8, 0.6, 0.6, 0.6, 0.05);
					for (LivingEntity e : foes(head, 2.5)) if (once.add(e)) { hit(e, 14); e.igniteForSeconds(8); }
					if (age % 6 == 0) snd(head, SoundEvents.BLAZE_SHOOT, 1F, 0.8F);
				}
				if (age == 24) boom(a.add(f.scale(24)), 6, 24);
				return age >= 32;
			}
			case GRASS -> {   // 천목창: 땅속에서 나무 창들이 앞으로 줄지어 비스듬히 솟구쳐 꿰뚫음
				if (age == 0) { Vfx.slash(level, chest(), yaw(), 90, -40, 140, 2.5F, col, 8, 0); snd(me(), SoundEvents.ROOTED_DIRT_BREAK, 2F, 0.7F); }
				if (age >= 4 && age < 30) {
					int k = age - 4;
					for (int j = -1; j <= 1; j++) {
						Vec3 q = g(home.add(f.scale(2 + k * 0.9)).add(side.scale(j * 1.6 + rnd(-0.4, 0.4))));
						Vfx.beam(level, q, q.add(f.scale(1.4)).add(0, rnd(2.5, 4.5), 0), (float) rnd(0.5, 0.9), j == 0 ? 0x8A6A3A : col, 40, Vfx.TAPER | Vfx.GROW | Vfx.DIAMOND);
					}
					Vec3 c = g(home.add(f.scale(2 + k * 0.9)));
					for (LivingEntity e : foes(c, 2.8)) if (once.add(e)) { hit(e, 26); launch(e, new Vec3(0, 1.1, 0)); eff(e, MobEffects.POISON, 80, 1); }
					if (k % 3 == 0) snd(c, SoundEvents.WOOD_BREAK, 1.5F, 0.7F);
				}
				return age >= 34;
			}
			case DARK -> {   // 흑창 난무: 등 뒤 허공에 검은 창 열두 자루가 떠올라 차례로 목표에 쏟아짐
				if (age == 0) { snd(me(), SoundEvents.WITHER_SHOOT, 1.5F, 0.7F); for (int i = 0; i < 12; i++) pts.add(chest().subtract(f.scale(1.5)).add(side.scale((i - 5.5) * 0.7)).add(0, 1.8 + Math.abs(i - 5.5) * 0.3, 0)); }
				if (age < 18) for (Vec3 p : pts) Vfx.beam(level, p, p.add(t.add(0, 1, 0).subtract(p).normalize().scale(2.2)), 0.25F, col, 2, Vfx.DIAMOND);
				if (age >= 18 && age < 42 && (age - 18) % 2 == 0) {
					int k = (age - 18) / 2;
					if (k < pts.size()) {
						Vec3 p = pts.get(k), q = t.add(rnd(-2.5, 2.5), 0.6, rnd(-2.5, 2.5));
						Vfx.iceSpear(level, p, q, 3.5F, col, 12);
						for (LivingEntity e : hitAll(q, 2.4, 8)) eff(e, MobEffects.WITHER, 60, 1);
						snd(q, SoundEvents.TRIDENT_HIT, 1F, 0.7F);
					}
				}
				if (age == 44) { boom(t, 5, 16); level.sendParticles(ParticleTypes.LARGE_SMOKE, t.x, t.y + 1, t.z, 40, 2, 1, 2, 0.04); }
				return age >= 50;
			}
			case LIGHT -> {   // 성창 심판: 목표 둘레에 빛의 창 여덟 자루가 떠올라 한가운데로 동시에 꽂힘
				if (age == 0) { Vfx.circle(level, t.add(0, 0.05, 0), 7F, col, 40, false); snd(t, SoundEvents.BEACON_POWER_SELECT, 2F, 1.4F); for (int i = 0; i < 8; i++) pts.add(ringPt(t, 7, i * Math.PI / 4).add(0, 5, 0)); }
				if (age < 20) for (Vec3 p : pts) { Vec3 d = t.add(0, 1, 0).subtract(p).normalize(); Vfx.beam(level, p, p.add(d.scale(3)), 0.3F, col, 2, Vfx.DIAMOND); }
				if (age < 20) for (LivingEntity e : foes(t, 8)) eff(e, MobEffects.SLOWNESS, 5, 5);
				if (age == 20) for (Vec3 p : pts) Vfx.iceSpear(level, p, t.add(0, 1, 0), 4F, col, 14);
				if (age == 25) { boom(t, 7, 38); pillar(t, 16, 1.6F, col, 20); for (LivingEntity e : foes(t, 8)) eff(e, MobEffects.GLOWING, 100, 0); }
				return age >= 40;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 카타나
	private boolean katana() {
		switch (el) {
			case ELECTRIC -> {   // 뇌광 일섬: 번개가 되어 먼 거리를 한 번에 꿰뚫고, 지나온 길 위로 낙뢰가 줄지어 떨어짐
				if (age == 0) {
					a = me();
					b = caster instanceof ServerPlayer sp ? com.elementalweapons.skill.Skills.safeBlink(level, sp, f, 18) : g(me().add(f.scale(18)));
					bolt(a.add(0, 1, 0), b.add(0, 1, 0), 0.6F, 12);
					Vec3 ab = b.subtract(a);
					for (LivingEntity e : foes(a.add(ab.scale(0.5)), ab.length() * 0.5 + 3)) {
						Vec3 cp = e.position(); double tt = Mth.clamp(cp.subtract(a).dot(ab) / Math.max(1e-4, ab.lengthSqr()), 0, 1);
						if (cp.distanceTo(a.add(ab.scale(tt))) < 2.8) list.add(e);
					}
					tp(b);
					snd(a, SoundEvents.TRIDENT_THUNDER, 1.5F, 1.8F);
				}
				if (age >= 8 && age < 26 && age % 2 == 0 && a != null) {
					Vec3 q = g(a.lerp(b, (age - 8) / 18.0));
					skyBolt(q, 0.5F);
					for (LivingEntity e : foes(q, 3)) if (once.add(e)) { hit(e, 26); strike(e.position()); }
				}
				if (age == 8) for (LivingEntity e : list) { Vec3 c = e.position().add(0, 1, 0); Vfx.slash(level, c, yaw(), 45, -70, 140, 1.6F, col, 8, 0); Vfx.slash(level, c, yaw(), -45, -70, 140, 1.6F, 0xFFFFFF, 8, 1); hit(e, 12); }
				return age >= 30;
			}
			case FIRE -> {   // 염천참: 목표를 불꽃 베기 결계로 감싸 끝없이 벤 뒤, 칼을 거두면 불기둥이 치솟음
				if (age == 0) { snd(t, SoundEvents.BLAZE_SHOOT, 1.5F, 0.8F); }
				if (age < 30) {
					Vfx.slashCage(level, t.add(0, 1.4, 0), 4F, 3, 0, age % 2 == 0 ? col : 0xFFAA33, 8);
					if (age % 3 == 0) for (LivingEntity e : foes(t, 5)) { pull(e, t, 0.3); hit(e, 3); e.igniteForSeconds(4); }
					if (age % 4 == 0) snd(t, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.3F);
				}
				if (age == 34) { snd(me(), SoundEvents.ARMOR_EQUIP_IRON, 1.5F, 1.6F); }
				if (age == 38) { pillar(t, 14, 2.6F, col, 26); boom(t, 6, 30); for (LivingEntity e : foes(t, 7)) e.igniteForSeconds(10); }
				return age >= 50;
			}
			case GRASS -> {   // 벚꽃 난무: 벚꽃잎이 휘날리는 가운데 꽃잎처럼 흩어지는 참격이 넓게 몰아침
				if (age == 0) { Vfx.tree(level, g(me().subtract(f.scale(3))), 7F, level.getRandom().nextInt(1000), 60); snd(me(), SoundEvents.CHERRY_LEAVES_BREAK, 2F, 0.8F); }
				if (age < 40) {
					level.sendParticles(ParticleTypes.CHERRY_LEAVES, me().x, me().y + 3, me().z, 14, 7, 2, 7, 0.05);
					if (age % 2 == 0) { Vec3 c = g(me().add(rnd(-7, 7), 0, rnd(-7, 7))).add(0, 1.2, 0); Vfx.slash(level, c, (float) rnd(0, 360), (float) rnd(-60, 60), 0, 180, (float) rnd(1.4, 2.4), level.getRandom().nextBoolean() ? 0xFFB0D8 : 0xFFFFFF, 8, 0); }
					if (age % 5 == 0) for (LivingEntity e : hitAll(me(), 8, 5)) eff(e, MobEffects.SLOWNESS, 30, 2);
					if (age % 4 == 0) snd(me(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.6F);
				}
				if (age == 42) { Vfx.flower(level, me().add(0, 0.2, 0), 5F, 0xFFB0D8, 30, 0); for (LivingEntity e : hitAll(me(), 9, 16)) strike(e.position()); }
				return age >= 52;
			}
			case WIND -> {   // 풍신 삼연참: 세로로 선 거대한 바람의 참격 세 줄기를 앞으로 연달아 날림
				if (age == 0) snd(me(), SoundEvents.BREEZE_WIND_CHARGE_BURST, 1.5F, 1.2F);
				for (int k = 0; k < 3; k++) {
					int st = 4 + k * 8;
					if (age >= st && age < st + 18) {
						int s0 = age - st;
						Vec3 c = home.add(0, 2, 0).add(f.scale(2 + s0 * 1.3)).add(side.scale((k - 1) * 2.5));
						if (s0 % 2 == 0) Vfx.slash(level, c.subtract(f.scale(2.5)), yaw(), 90 + (k - 1) * 15, -60, 120, 3.6F, s0 % 4 == 0 ? col : 0xFFFFFF, 6, 0);
						level.sendParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 3, 0.4, 1.2, 0.4, 0.02);
						for (LivingEntity e : foes(c, 3)) if (once.add(e)) { hit(e, 18); launch(e, f.scale(0.9).add(0, 0.6, 0)); strike(e.position()); }
					}
					if (age == st) { snd(me(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.8F + k * 0.2F); if (k > 0) once.clear(); }
				}
				return age >= 44;
			}
			case LIGHT -> {   // 월광 천참: 하얀 달을 등지고 뛰어올라, 달빛의 초승달 참격을 목표 위로 내리꽂음
				if (age == 0) { moveSelf(new Vec3(0, 1.1, 0)); CombatFxNet.night(level, me(), 48, 50, 0x203060); snd(me(), SoundEvents.BEACON_POWER_SELECT, 1.5F, 0.6F); }
				if (age == 6) Vfx.sun(level, me().add(0, 6, 0).subtract(f.scale(4)), 2.8F, 0xEEF4FF, 34);
				if (age >= 6 && age < 18) { caster.setDeltaMovement(0, 0, 0); caster.resetFallDistance(); }
				if (age == 18) {
					Vfx.slash(level, t.add(0, 6, 0), yaw() + 90, 90, 180 + 20, 140, 9F, 0xFFFFFF, 12, 0);
					Vfx.slash(level, t.add(0, 6, 0), yaw() + 90, 90, 180 + 30, 120, 8F, col, 12, 2);
					noFall(80);
				}
				if (age == 22) { boom(t, 8, 40); pillar(t, 14, 1.4F, 0xEEF4FF, 20); }
				return age >= 40;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 방패 (왼손 방패 + 오른손 비었을 때 Shift+우클릭)
	private boolean shield() {
		Vec3 c = me();
		switch (el) {
			case ELECTRIC -> {   // 뇌전 결계: 번개 돔을 둘러, 닿는 적을 감전시키고 마지막에 방전
				if (age == 0) { self(MobEffects.RESISTANCE, 100, 2); snd(c, SoundEvents.BEACON_ACTIVATE, 1.5F, 1.6F); }
				if (age < 100) {
					if (age % 5 == 0) { Vfx.ring(level, c.add(0, 1.5, 0), 4.5F, 4.5F, 2.5F, 0, col, 6, false); Vfx.ring(level, c.add(0, 0.1, 0), 4.5F, 4.5F, 0, 0.3F, col2, 6, true); }
					if (age % 5 == 0) for (LivingEntity e : foes(c, 5.5)) { bolt(c.add(0, 1.5, 0), e.position().add(0, 1, 0), 0.25F, 4); hit(e, 5); away(e, c, 0.6, 0.2); }
				}
				if (age == 100) { for (int i = 0; i < 8; i++) skyBolt(g(ringPt(c, 6, i * Math.PI / 4)), 0.5F); boom(c, 7, 18); }
				return age >= 104;
			}
			case FIRE -> {   // 화염 방벽: 둘레에 불의 벽을 세워 다가오는 적을 태움
				if (age == 0) { self(MobEffects.RESISTANCE, 100, 1); self(MobEffects.FIRE_RESISTANCE, 120, 0); snd(c, SoundEvents.BLAZE_SHOOT, 2F, 0.5F); }
				if (age < 100 && age % 4 == 0) {
					for (int i = 0; i < 14; i++) { Vec3 q = g(ringPt(c, 5, i * Math.PI / 7 + age * 0.02)); Vfx.beam(level, q, q.add(0, rnd(2, 3.2), 0), 0.7F, i % 2 == 0 ? col : 0xFFAA33, 6, Vfx.TAPER | Vfx.GROW); }
					for (LivingEntity e : foes(c, 6)) { hit(e, 4); e.igniteForSeconds(5); away(e, c, 0.3, 0.1); }
				}
				if (age == 100) boom(c, 7, 20);
				return age >= 104;
			}
			case WATER -> {   // 물의 장막: 물방울 구체로 자신과 곁의 아군을 감싸 회복시키고 적의 발을 묶음
				if (age == 0) { self(MobEffects.RESISTANCE, 100, 2); self(MobEffects.ABSORPTION, 200, 2); snd(c, SoundEvents.CONDUIT_ACTIVATE, 2F, 1.2F); }
				if (age < 100 && age % 6 == 0) {
					Vfx.slashCage(level, c.add(0, 1, 0), 2.6F, 3, 0, col, 10);
					for (Player pl : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(6))) pl.heal(1.5F);
					for (LivingEntity e : foes(c, 7)) { eff(e, MobEffects.SLOWNESS, 20, 4); hit(e, 2); }
					level.sendParticles(ParticleTypes.SPLASH, c.x, c.y + 2, c.z, 20, 1.5, 1, 1.5, 0.1);
				}
				return age >= 100;
			}
			case GRASS -> {   // 가시 성벽: 둘레에 가시 덩굴 벽이 솟아 갇힌 적을 찌르고 가시가 되받아침
				if (age == 0) { self(MobEffects.RESISTANCE, 100, 2); for (int i = 0; i < 20; i++) spike(g(ringPt(c, 4.5, i * Math.PI / 10)), rnd(2.4, 3.6), 0.8F, i % 2 == 0 ? col : col2, 100); snd(c, SoundEvents.SWEET_BERRY_BUSH_BREAK, 2F, 0.5F); }
				if (age < 100 && age % 10 == 0) for (LivingEntity e : foes(c, 6)) { hit(e, 6); eff(e, MobEffects.POISON, 60, 1); away(e, c, 0.5, 0.2); }
				return age >= 100;
			}
			case WIND -> {   // 폭풍 방패: 몸 둘레에 회오리 방벽을 둘러 다가오는 적과 투사체를 밀어냄
				if (age == 0) { self(MobEffects.RESISTANCE, 100, 2); self(MobEffects.SPEED, 100, 1); snd(c, SoundEvents.BREEZE_WIND_CHARGE_BURST, 2F, 0.7F); }
				if (age < 100) {
					if (age % 5 == 0) Vfx.ribbon(level, c, 3F, 3.5F, 0.5F, age % 10 == 0 ? col : 0xFFFFFF, 10, age);
					for (LivingEntity e : foes(c, 5)) { away(e, c, 0.9, 0.3); if (age % 10 == 0) hit(e, 4); }
					for (var pr : level.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, caster.getBoundingBox().inflate(4))) if (pr.getOwner() != caster) { pr.setDeltaMovement(pr.getDeltaMovement().scale(-0.6)); pr.needsSync = true; }
				}
				return age >= 100;
			}
			case DARK -> {   // 그림자 반격: 3초 동안 받는 피해를 그림자가 삼켰다가, 삼킨 만큼 어둠의 폭발로 되돌려줌
				if (age == 0) { a = new Vec3(caster.getHealth(), 0, 0); self(MobEffects.RESISTANCE, 60, 4); snd(c, SoundEvents.WARDEN_HEARTBEAT, 2F, 1F); }
				if (age < 60) { if (age % 4 == 0) Vfx.ring(level, c.add(0, 1, 0), 2F, 1F, 1.5F, 0, col, 6, false); level.sendParticles(ParticleTypes.SQUID_INK, c.x, c.y + 1, c.z, 3, 0.6, 0.8, 0.6, 0.01); }
				if (age == 60) {
					float stored = (float) Math.max(0, a.x - caster.getHealth()) * 4 + 20;
					caster.heal((float) Math.max(0, a.x - caster.getHealth()) * 0.5F);
					for (LivingEntity e : boom(c, 8, Math.min(60, stored))) { eff(e, MobEffects.WITHER, 80, 1); eff(e, MobEffects.DARKNESS, 60, 0); }
				}
				return age >= 66;
			}
			case LIGHT -> {   // 성역의 방패: 황금빛 성역을 펼쳐 안의 아군은 거의 피해를 받지 않고 회복, 적은 빛에 타들어감
				if (age == 0) { Vfx.circle(level, c.add(0, 0.05, 0), 7F, col, 120, false); pillar(c, 12, 2F, col, 30); snd(c, SoundEvents.BEACON_ACTIVATE, 2F, 1.2F); }
				if (age < 120 && age % 10 == 0) {
					Vfx.ring(level, c.add(0, 2, 0), 7F, 7F, 3F, 0, col, 12, false);
					for (Player pl : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(7))) { pl.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 30, 3, false, false)); pl.heal(1F); }
					for (LivingEntity e : foes(c, 7)) { hit(e, 4); eff(e, MobEffects.GLOWING, 40, 0); }
				}
				return age >= 120;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 권갑 (격투가)
	/** 하늘·땅에서 날아드는 거대한 기 주먹 한 토막 */
	private void bigFist(Vec3 at, Vec3 dir, float s) {
		Vec3 up = Math.abs(dir.y) > 0.9 ? f : new Vec3(0, 1, 0), sd = dir.cross(up).normalize(), u2 = sd.cross(dir).normalize();
		Vfx.beam(level, at.subtract(dir.scale(3.2 * s)), at.add(dir.scale(0.6 * s)), 2.6F * s, col, 5, Vfx.TAPER);
		for (int k = -1; k <= 2; k++) {   // 손가락 네 마디
			Vec3 q = at.add(sd.scale((k - 0.5) * 0.62 * s)).add(dir.scale(0.5 * s));
			Vfx.beam(level, q.subtract(dir.scale(1.1 * s)), q.add(dir.scale(0.5 * s)), 0.7F * s, k % 2 == 0 ? 0xFFFFFF : col2, 4, Vfx.DIAMOND);
		}
		Vfx.sun(level, at.add(u2.scale(0.2 * s)), 1.1F * s, col2, 4);
	}
	private boolean gauntlet() {
		switch (el) {
			case ELECTRIC -> {   // 뇌신 연권: 번개가 되어 적 사이를 튀어 다니며 여덟 번 치고, 마지막에 하늘과 땅을 잇는 뇌전 주먹
				if (age == 0) { self(MobEffects.RESISTANCE, 70, 3); snd(me(), SoundEvents.TRIDENT_THUNDER, 1.6F, 1.6F); list.addAll(foes(t, 12)); if (list.isEmpty()) list.addAll(foes(me(), 12)); }
				if (age >= 4 && age < 36 && age % 4 == 0) {
					LivingEntity e = null; for (int k = 0; k < list.size() && e == null; k++) { LivingEntity x = list.get((age / 4 + k) % list.size()); if (x.isAlive()) e = x; }
					Vec3 to = e != null ? e.position() : t.add(rnd(-4, 4), 0, rnd(-4, 4)), from = chest();
					double an = rnd(0, 6.28); Vec3 land = to.add(Math.cos(an) * 1.8, 0.1, Math.sin(an) * 1.8);
					if (com.elementalweapons.skill.Skills.standable(level, BlockPos.containing(land))) tp(land);
					bolt(from, to.add(0, 1, 0), 0.5F, 8);
					com.elementalweapons.skill.BrawlerArts.impact(level, to.add(0, 1, 0), f, col, 1.6F);
					for (LivingEntity o : hitAll(to, 3, 8)) eff(o, MobEffects.SLOWNESS, 30, 6);
					snd(to, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.2F, 1.5F); a = to;
				}
				if (age == 40) { a = g(a == null ? t : a); noFall(40); Vfx.circle(level, a.add(0, 0.06, 0), 7F, col, 24, false); }
				if (age >= 44 && age < 50) bigFist(a.add(0, 22 - (age - 44) * 3.8, 0), new Vec3(0, -1, 0), 2.4F);
				if (age == 50) { for (int i = 0; i < 10; i++) skyBolt(g(ringPt(a, rnd(2, 8), rnd(0, 6.28))), 0.5F); pillar(a, 24, 3F, col, 14); boom(a, 9, 40); snd(a, SoundEvents.LIGHTNING_BOLT_THUNDER, 2F, 0.8F); }
				return age >= 56;
			}
			case FIRE -> {   // 염룡 승천권: 솟구치는 주먹을 따라 불의 용이 나선으로 휘감아 올라 하늘에서 터지고 불비가 내림
				if (age == 0) { self(MobEffects.RESISTANCE, 80, 3); self(MobEffects.FIRE_RESISTANCE, 160, 0); a = me().add(f.scale(3)); snd(me(), SoundEvents.ENDER_DRAGON_GROWL, 1.2F, 1.4F); }
				if (age == 8) { moveSelf(new Vec3(f.x * 0.5, 1.5, f.z * 0.5)); noFall(120); for (LivingEntity e : hitAll(a, 5, 14)) { launch(e, new Vec3(0, 1.25, 0)); e.igniteForSeconds(6); } boom(a, 5, 8); }
				if (age >= 8 && age < 34) {
					for (int k = 0; k < 2; k++) {
						double an = age * 0.52 + k * Math.PI, y = (age - 8) * 0.62, r = 2.6 + (age - 8) * 0.05;
						Vec3 p0 = a.add(Math.cos(an) * r, y, Math.sin(an) * r), p1 = a.add(Math.cos(an + 0.52) * r, y + 0.62, Math.sin(an + 0.52) * r);
						Vfx.beam(level, p0, p1, 1.5F, k == 0 ? col : col2, 22, Vfx.DIAMOND); Vfx.beam(level, p0, p1, 0.6F, 0xFFF0B0, 20, Vfx.DIAMOND);
						level.sendParticles(ParticleTypes.FLAME, p1.x, p1.y, p1.z, 5, 0.3, 0.3, 0.3, 0.05);
					}
					if (age % 4 == 0) for (LivingEntity e : foes(a.add(0, (age - 8) * 0.5, 0), 6)) { hit(e, 4); e.igniteForSeconds(6); launch(e, new Vec3(0, 0.35, 0)); }
				}
				if (age == 34) { Vec3 top = a.add(0, 17, 0); Vfx.sun(level, top, 7F, 0xFFF0B0, 14); Vfx.ring(level, top, 1F, 14F, 2F, 0, col, 20, false); snd(top, SoundEvents.GENERIC_EXPLODE, 2.5F, 0.6F); shake(a, 1.2F); }
				if (age > 36 && age < 66 && age % 2 == 0) {
					var es = foes(a, 11); Vec3 q = g(es.isEmpty() || age % 4 == 0 ? ringPt(a, rnd(0, 10), rnd(0, 6.28)) : es.get(age % es.size()).position());
					Vfx.beam(level, q.add(2, 16, 1), q, 0.9F, col, 8, Vfx.TAPER | Vfx.GROW); ElementFx.impact(level, el, q, 1.8);
					for (LivingEntity e : hitAll(q, 3, 7)) e.igniteForSeconds(5);
				}
				return age >= 70;
			}
			case WATER -> {   // 해신의 권: 땅에서 거대한 물의 손 둘이 솟아 적을 움켜쥐고, 가운데로 맞부딪쳐 물기둥
				if (age == 0) { self(MobEffects.RESISTANCE, 60, 2); Vfx.circle(level, t.add(0, 0.05, 0), 8F, col, 50, false); snd(t, SoundEvents.CONDUIT_ACTIVATE, 2F, 0.6F); }
				if (age >= 6 && age < 34) {
					double d = age < 22 ? 9 : 9 - (age - 22) * 0.75, h = Math.min(4.5, (age - 6) * 0.6);
					for (int sd = -1; sd <= 1; sd += 2) {
						Vec3 w = t.add(side.scale(sd * d));
						Vfx.beam(level, g(w), w.add(0, h, 0), 2.6F, col, 4, 0);
						for (int k = -2; k <= 2; k++) Vfx.beam(level, w.add(f.scale(k * 0.8)).add(0, h - 0.4, 0), w.add(f.scale(k * 0.95)).add(side.scale(-sd * 1.6)).add(0, h + 2.6 - Math.abs(k) * 0.4, 0), 0.9F, k % 2 == 0 ? col2 : col, 4, Vfx.TAPER);
						level.sendParticles(ParticleTypes.SPLASH, w.x, w.y + h, w.z, 12, 1, 1, 1, 0.2);
					}
					for (LivingEntity e : foes(t, 10)) { pull(e, t, 0.4); eff(e, MobEffects.SLOWNESS, 20, 4); if (age % 7 == 0) hit(e, 4); }
				}
				if (age == 34) { pillar(t, 18, 4F, col, 26); boom(t, 9, 42); Vfx.wave(level, t, t.add(f.scale(14)), 9F, col, 20); Vfx.wave(level, t, t.add(f.scale(-14)), 9F, col, 20); for (LivingEntity e : foes(t, 9)) launch(e, new Vec3(0, 1.1, 0)); snd(t, SoundEvents.GENERIC_SPLASH, 2.5F, 0.4F); }
				if (age > 34 && age % 3 == 0) level.sendParticles(ParticleTypes.FALLING_WATER, t.x, t.y + 9, t.z, 60, 5, 3, 5, 0);
				return age >= 60;
			}
			case GRASS -> {   // 대지모신의 주먹: 나무뿌리로 엮인 거대한 주먹이 목표 밑에서 솟아올라 쳐올리고, 꽃밭이 번지며 아군을 치유
				if (age == 0) { self(MobEffects.RESISTANCE, 60, 2); Vfx.rocks(level, t, 5F, 10, 30); snd(t, SoundEvents.ROOTED_DIRT_BREAK, 2.5F, 0.4F); }
				if (age < 16) { shake(t, 0.3F); for (LivingEntity e : foes(t, 8)) { pull(e, t, 0.3); eff(e, MobEffects.SLOWNESS, 20, 5); } }
				if (age >= 16 && age < 26) {
					double h = (age - 16) * 0.9;
					for (int k = 0; k < 8; k++) { double an = k * Math.PI / 4 + age * 0.1; Vec3 q = ringPt(t, 1.9, an); Vfx.beam(level, q, q.add(-Math.cos(an) * 0.7, h, -Math.sin(an) * 0.7), 1.0F, k % 2 == 0 ? 0x7A5230 : col, 40, Vfx.TAPER); }
					bigFist(t.add(0, h + 1.5, 0), new Vec3(0, 1, 0), 2.2F);
				}
				if (age == 17) for (LivingEntity e : boom(t, 8, 36)) launch(e, new Vec3(0, 1.4, 0));
				if (age == 30) for (int i = 0; i < 12; i++) Vfx.flower(level, g(ringPt(t, 2.5 + (i % 3) * 2.4, i * 0.9)).add(0, 0.2, 0), 1.6F, i % 2 == 0 ? col2 : 0xFF9FD0, 70, i);
				if (age >= 30 && age % 10 == 0) { for (LivingEntity e : foes(t, 9)) { hit(e, 5); eff(e, MobEffects.POISON, 60, 1); } for (Player pl : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(16))) pl.heal(pl.getMaxHealth() * 0.03F); }
				return age >= 92;
			}
			case WIND -> {   // 천풍 백보신권: 백 걸음 밖까지 닿는 바람의 주먹 — 자세를 잡고 세 번 내지르면 회오리 주먹이 끝까지 밀고 감
				if (age == 0) { self(MobEffects.RESISTANCE, 60, 2); a = new Vec3(caster.getLookAngle().x, Mth.clamp(caster.getLookAngle().y, -0.3, 0.4), caster.getLookAngle().z).normalize(); snd(me(), SoundEvents.BREEZE_INHALE, 2F, 0.6F); }
				if (age < 14 && age % 3 == 0) Vfx.ring(level, chest(), 5F - age * 0.25F, 0.8F, 0.4F, 0, col, 8, false);
				for (int k = 0; k < 3; k++) {
					int s0 = 14 + k * 9, q = age - s0;
					if (q == 0) { once.clear(); pts.add(chest().add(f.scale(1.5))); snd(me(), SoundEvents.BREEZE_WIND_CHARGE_BURST, 2F, 0.6F + k * 0.15F); shake(me(), 0.8F); }
					if (q >= 0 && q < 16 && pts.size() > k) {
						float sz = 1.5F + k * 0.7F; Vec3 c = pts.get(k).add(a.scale(q * 2.0));
						bigFist(c, a, sz);
						Vfx.ribbon(level, c.add(0, -1.2, 0), 1.6F * sz, 2.4F, 0.4F, 0xFFFFFF, 8, age);
						for (LivingEntity e : foes(c, 2.6 + sz)) { launch(e, a.scale(1.6).add(0, 0.35, 0)); if (q % 3 == 0) hit(e, 5 + k * 3); }
					}
				}
				return age >= 50;
			}
			case DARK -> {   // 나락 붕권: 시간이 멎은 듯 어두워지고, 한 주먹에 공간이 깨지며 적을 나락으로 끌어당겼다가 무너뜨림
				if (age == 0) { CombatFxNet.night(level, me(), 64, 80, 0x1A0628); self(MobEffects.RESISTANCE, 70, 3); snd(me(), SoundEvents.WARDEN_HEARTBEAT, 2.5F, 0.6F); }
				if (age < 20) { for (LivingEntity e : foes(t, 10)) { eff(e, MobEffects.SLOWNESS, 10, 9); e.setDeltaMovement(Vec3.ZERO); } if (age % 7 == 0) Vfx.ring(level, chest(), 7F, 0.6F, 0.8F, 0, col, 9, false); }
				if (age == 20) { bigFist(t.add(0, 1.6, 0), f, 2.6F); for (int i = 0; i < 16; i++) { Vec3 d = new Vec3(rnd(-1, 1), rnd(-0.4, 1), rnd(-1, 1)).normalize(); Vec3 q = t.add(0, 2, 0); Vfx.beam(level, q, q.add(d.scale(rnd(4, 9))), 0.3F, i % 3 == 0 ? 0xFFFFFF : col, 34, Vfx.TAPER); } hitAll(t, 8, 18); shake(t, 1.5F); snd(t, SoundEvents.GLASS_BREAK, 2.5F, 0.4F); }
				if (age > 22 && age < 50) { Vfx.sun(level, t.add(0, 2, 0), 1.2F + (age - 22) * 0.09F, 0x0A0410, 3); if (age % 5 == 0) Vfx.ring(level, t.add(0, 2, 0), 9F, 1F, 0.5F, 0, col, 9, false); for (LivingEntity e : foes(t, 12)) { pull(e, t.add(0, 1, 0), 0.55); if (age % 5 == 0) hit(e, 3); } }
				if (age == 52) { for (LivingEntity e : boom(t, 10, 36)) { eff(e, MobEffects.WITHER, 120, 2); eff(e, MobEffects.DARKNESS, 80, 0); } Vfx.slashCage(level, t.add(0, 2, 0), 7F, 14, 8, col, 10); snd(t, SoundEvents.WARDEN_SONIC_BOOM, 2F, 0.7F); }
				return age >= 66;
			}
			case LIGHT -> {   // 여래신장: 하늘을 가린 황금 손바닥이 천천히 내려와 온 땅을 누름
				if (age == 0) { self(MobEffects.RESISTANCE, 90, 3); Vfx.circle(level, t.add(0, 0.06, 0), 11F, col, 70, false); pillar(me(), 14, 1.6F, col, 30); snd(me(), SoundEvents.BELL_RESONATE, 2.5F, 0.7F); snd(me(), SoundEvents.BEACON_ACTIVATE, 2F, 0.8F); }
				if (age >= 10 && age < 48) {
					double h = age < 30 ? 22 : 22 - (age - 30) * 1.22; Vec3 c = t.add(0, h, 0);
					Vfx.sun(level, c, 3.4F, col, 4);
					Vfx.beam(level, c.subtract(f.scale(4)), c.add(f.scale(1)), 6.5F, col, 4, 0);
					for (int k = -2; k <= 1; k++) { Vec3 q = c.add(side.scale((k + 0.5) * 1.75)).add(f.scale(0.8)); Vfx.beam(level, q, q.add(f.scale(5.4 - Math.abs(k + 0.5) * 0.7)), 1.5F, k % 2 == 0 ? col : 0xFFF6D0, 4, 0); }
					Vec3 th = c.add(side.scale(-3.4)).subtract(f.scale(1.6)); Vfx.beam(level, th, th.add(side.scale(-2.2)).add(f.scale(2.4)), 1.6F, col, 4, 0);
					if (age % 6 == 0) Vfx.ring(level, c, 4F, 11F, 0.5F, 0, 0xFFF6D0, 12, false);
					if (age >= 30) for (LivingEntity e : foes(t, 11)) { eff(e, MobEffects.SLOWNESS, 20, 6); if (age % 6 == 0) hit(e, 4); }
				}
				if (age == 48) { for (LivingEntity e : boom(t, 11, 48)) eff(e, MobEffects.GLOWING, 120, 0); Vfx.ring(level, t.add(0, 0.2, 0), 2F, 18F, 0, 1.6F, col, 26, true); Vfx.rocks(level, t, 9F, 18, 36); shake(t, 1.6F); snd(t, SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.5F, 0.5F); for (Player pl : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(16))) pl.heal(pl.getMaxHealth() * 0.15F); }
				return age >= 64;
			}
			default -> { return true; }
		}
	}

	// ================================================================ 마총 (총사)
	private Vec3 mz() { return com.elementalweapons.skill.GunnerArts.muzzle(caster, 1); }
	private List<LivingEntity> onLine(Vec3 p0, Vec3 p1, double w) {
		List<LivingEntity> out = new ArrayList<>(); Vec3 ab = p1.subtract(p0);
		for (LivingEntity e : foes(p0.add(ab.scale(0.5)), ab.length() * 0.5 + 3)) {
			Vec3 c = e.position().add(0, e.getBbHeight() * 0.5, 0); double k = Mth.clamp(c.subtract(p0).dot(ab) / Math.max(1e-6, ab.lengthSqr()), 0, 1);
			if (c.distanceTo(p0.add(ab.scale(k))) < w + e.getBbWidth() * 0.5) out.add(e);
		}
		return out;
	}
	private boolean gun() {
		switch (el) {
			case ELECTRIC -> {   // 초전자포: 총구 앞에 전자 고리를 늘어세워 가속 → 눈부신 한 줄기가 벽까지 모두 꿰뚫음 → 잔류 전기가 튐
				if (age == 0) { self(MobEffects.SLOWNESS, 40, 5); self(MobEffects.RESISTANCE, 60, 2); snd(me(), SoundEvents.BEACON_POWER_SELECT, 2F, 0.5F); }
				Vec3 d = caster.getLookAngle(), m = mz();
				if (age < 30) { if (age % 5 == 0) for (int k = 0; k <= age / 5; k++) Vfx.ring(level, m.add(d.scale(1 + k * 1.3)).add(0, -0.6, 0), 0.9F + k * 0.1F, 0.6F, 1.2F, 0, k % 2 == 0 ? col : 0xFFFFFF, 7, false); if (age % 3 == 0) bolt(m.add(rnd(-2, 2), rnd(-1, 2), rnd(-2, 2)), m.add(d), 0.12F, 4); }
				if (age == 30) {
					var hr = level.clip(new net.minecraft.world.level.ClipContext(m, m.add(d.scale(60)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
					a = m; b = hr.getLocation();
					Vfx.beam(level, a, b, 3.2F, col, 18, 0); Vfx.beam(level, a, b, 1.5F, 0xFFFFFF, 16, 0);
					for (LivingEntity e : onLine(a, b, 2.4)) { hit(e, 52); launch(e, d.scale(1.4).add(0, 0.4, 0)); eff(e, MobEffects.SLOWNESS, 60, 6); strike(e.position()); }
					boom(b, 6, 18); shake(me(), 1.6F); moveSelf(f.scale(-1.0).add(0, 0.25, 0));
					snd(a, SoundEvents.LIGHTNING_BOLT_THUNDER, 2.5F, 1.4F); snd(a, SoundEvents.GENERIC_EXPLODE, 2F, 1.6F);
				}
				if (age > 32 && age < 52 && age % 2 == 0) { Vec3 q = a.lerp(b, rnd(0, 1)); bolt(q, q.add(rnd(-4, 4), rnd(-2, 2), rnd(-4, 4)), 0.25F, 5); for (LivingEntity e : foes(q, 4)) hit(e, 3); }
				return age >= 54;
			}
			case FIRE -> {   // 유성 포격: 하늘에 조명탄 → 불덩이 유성이 목표를 향해 연달아 떨어지고 마지막은 거대한 하나
				if (age == 0) { Vec3 m = mz(); Vfx.beam(level, m, m.add(0, 26, 0), 0.8F, col, 14, Vfx.TAPER | Vfx.GROW); snd(m, SoundEvents.FIREWORK_ROCKET_LAUNCH, 2F, 0.7F); Vfx.circle(level, t.add(0, 0.06, 0), 9F, col, 80, false); }
				if (age == 12) Vfx.sun(level, t.add(0, 24, 0), 4F, 0xFFE0A0, 50);
				if (age >= 18 && age < 56 && (age - 18) % 4 == 0) pts.add(g(foes(t, 9).isEmpty() || age % 8 == 2 ? ringPt(t, rnd(0, 8), rnd(0, 6.28)) : foes(t, 9).get(0).position()));
				for (int k = 0; k < pts.size(); k++) {
					int q = age - (18 + k * 4); Vec3 p = pts.get(k);
					if (q >= 0 && q < 6) { Vec3 c = p.add(5 - q * 0.85, 20 - q * 3.4, 3 - q * 0.5); Vfx.beam(level, c.add(2.6, 9, 1.4), c, 1.6F, col, 4, Vfx.TAPER); Vfx.sun(level, c, 1.1F, 0xFFD070, 3); }
					if (q == 6) { ElementFx.impact(level, el, p, 2.6); for (LivingEntity e : hitAll(p, 3.4, 9)) { e.igniteForSeconds(6); launch(e, new Vec3(0, 0.45, 0)); } snd(p, SoundEvents.GENERIC_EXPLODE, 1.3F, 0.9F); shake(p, 0.5F); }
				}
				if (age >= 60 && age < 70) { Vec3 c = t.add(9 - (age - 60) * 0.9, 34 - (age - 60) * 3.4, 0); Vfx.beam(level, c.add(6, 16, 0), c, 7F, col, 4, Vfx.TAPER); Vfx.sun(level, c, 4.6F, 0xFFC050, 4); }
				if (age == 70) { for (LivingEntity e : boom(t, 10, 42)) e.igniteForSeconds(8); Vfx.rocks(level, t, 8F, 18, 40); spikes(t, 2, 9, 14, 2, 5, 24); shake(t, 1.6F); }
				return age >= 84;
			}
			case WATER -> {   // 절대영도 저격: 숨을 죽이고 조준 → 온 전장의 적에게 하나씩 냉기 탄 → 모두 얼어붙었다가 한꺼번에 깨짐
				if (age == 0) { CombatFxNet.night(level, me(), 48, 60, 0x0A2A4A); self(MobEffects.SLOWNESS, 40, 4); self(MobEffects.RESISTANCE, 60, 2); list.addAll(foes(me(), 26)); if (list.size() > 14) list.subList(14, list.size()).clear(); snd(me(), SoundEvents.SPYGLASS_USE, 2F, 0.8F); }
				if (age >= 12 && age < 12 + Math.max(1, list.size()) * 2 && age % 2 == 0) {
					int k = (age - 12) / 2; Vec3 m = mz();
					LivingEntity e = k < list.size() ? list.get(k) : null; Vec3 q = e != null ? e.position().add(0, e.getBbHeight() * 0.5, 0) : t.add(0, 1, 0);
					Vfx.iceSpear(level, m, q, 2.4F, col, 12); Vfx.beam(level, m, q, 0.25F, 0xFFFFFF, 8, 0); snd(m, SoundEvents.FIREWORK_ROCKET_BLAST, 1.2F, 1.9F);
					if (e != null && e.isAlive()) { hit(e, 14); eff(e, MobEffects.SLOWNESS, 60, 9); Vfx.flake(level, q, 2.0F, col, 44 - k); for (int i = 0; i < 4; i++) spike(e.position().add(rnd(-0.7, 0.7), 0, rnd(-0.7, 0.7)), rnd(1.2, 2.4), 0.6F, i % 2 == 0 ? col : 0xFFFFFF, 44 - k); }
				}
				if (age > 12 && age < 54) for (LivingEntity e : list) if (e.isAlive()) { e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0); e.needsSync = true; }
				if (age == 54) { snd(me(), SoundEvents.GLASS_BREAK, 3F, 0.5F); shake(me(), 1.3F); for (LivingEntity e : list) if (e.isAlive()) { Vec3 q = e.position().add(0, 1, 0); hit(e, 34); ElementFx.impact(level, el, q, 2.2); Vfx.flake(level, q, 3.4F, 0xFFFFFF, 14); for (LivingEntity o : foes(q, 3)) hit(o, 5); } if (list.isEmpty()) boom(t, 7, 34); }
				return age >= 62;
			}
			case GRASS -> {   // 세계수의 씨앗: 씨앗 탄이 박힌 자리에서 순식간에 큰 나무가 자라 가지로 적을 묶고 잎사귀 탄환을 쏟아냄
				if (age == 0) { Vec3 m = mz(); Vfx.beam(level, m, t.add(0, 0.5, 0), 0.5F, col, 12, Vfx.TAPER); snd(m, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.6F, 0.8F); self(MobEffects.REGENERATION, 120, 1); }
				if (age == 8) { Vfx.tree(level, t, 13F, 77, 110); Vfx.circle(level, t.add(0, 0.05, 0), 10F, col, 110, false); boom(t, 6, 16); snd(t, SoundEvents.ROOTED_DIRT_BREAK, 2.5F, 0.5F); }
				if (age == 12) for (LivingEntity e : foes(t, 11)) { eff(e, MobEffects.SLOWNESS, 100, 7); for (int i = 0; i < 3; i++) spike(e.position().add(rnd(-0.8, 0.8), 0, rnd(-0.8, 0.8)), 2, 0.5F, 0x7A5230, 90); }
				if (age > 20 && age < 104 && age % 3 == 0) {
					var es = foes(t, 13); Vec3 from = t.add(rnd(-4, 4), rnd(8, 12), rnd(-4, 4)), to = es.isEmpty() ? g(ringPt(t, rnd(2, 10), rnd(0, 6.28))) : es.get((age / 3) % es.size()).position().add(0, 1, 0);
					Vfx.beam(level, from, to, 0.35F, age % 2 == 0 ? col : col2, 6, Vfx.TAPER); level.sendParticles(ParticleTypes.CHERRY_LEAVES, to.x, to.y, to.z, 6, 0.4, 0.4, 0.4, 0.05);
					for (LivingEntity e : hitAll(to, 1.8, 4.2F)) eff(e, MobEffects.POISON, 60, 1);
					if (age % 6 == 0) snd(from, SoundEvents.CROSSBOW_SHOOT, 0.7F, 1.6F);
				}
				if (age % 20 == 0) for (Player pl : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(14))) pl.heal(pl.getMaxHealth() * 0.03F);
				if (age == 106) { boom(t, 9, 20); for (int i = 0; i < 6; i++) Vfx.flower(level, g(ringPt(t, 5, i * 1.05)).add(0, 0.4, 0), 2.4F, col2, 24, i); }
				return age >= 114;
			}
			case WIND -> {   // 폭풍 개틀링: 총열 여섯 개가 돌아가는 바람의 기관포 — 3초 동안 앞을 휩쓸며 적을 밀어붙이고 회오리로 마무리
				if (age == 0) { self(MobEffects.RESISTANCE, 90, 2); self(MobEffects.SLOWNESS, 76, 1); snd(me(), SoundEvents.BREEZE_INHALE, 2F, 1.2F); }
				if (age >= 10 && age < 76) {
					Vec3 d = caster.getLookAngle(), m = mz(), sd = new Vec3(-d.z, 0, d.x), u = sd.cross(d);
					for (int k = 0; k < 2; k++) {
						double an = age * 0.9 + k * Math.PI; Vec3 s0 = m.add(sd.scale(Math.cos(an) * 0.35)).add(u.scale(Math.sin(an) * 0.35)), dd = d.add(rnd(-0.05, 0.05), rnd(-0.035, 0.035), rnd(-0.05, 0.05)).normalize();
						Vfx.beam(level, s0, s0.add(dd.scale(24)), 0.28F, k == 0 ? col : 0xFFFFFF, 4, Vfx.TAPER);
					}
					if (age % 2 == 0) { for (LivingEntity e : onLine(m, m.add(d.scale(24)), 1.5)) { hit(e, 2.6F); launch(e, new Vec3(d.x * 0.28, 0.06, d.z * 0.28)); } snd(m, SoundEvents.FIREWORK_ROCKET_BLAST, 1F, 1.5F + (age % 6) * 0.05F); }
					if (age % 8 == 0) { shake(me(), 0.25F); Vfx.ring(level, m.add(d), 0.4F, 1.8F, 0.3F, 0, 0xFFFFFF, 6, false); }
				}
				if (age == 78) { a = me().add(f.scale(4)); snd(me(), SoundEvents.BREEZE_WIND_CHARGE_BURST, 2.5F, 0.5F); }
				if (age >= 78 && age < 100) { Vec3 c = a.add(f.scale((age - 78) * 0.9)); Vfx.ribbon(level, g(c), 3.4F, 9F, 0.7F, age % 2 == 0 ? col : 0xFFFFFF, 8, age); for (LivingEntity e : foes(c, 5)) { Vec3 q = c.subtract(e.position()); launch(e, new Vec3(q.x * 0.2 - q.z * 0.12, 0.55, q.z * 0.2 + q.x * 0.12)); if (age % 5 == 0) hit(e, 6); } }
				return age >= 102;
			}
			case DARK -> {   // 종말의 흑탄: 낮이 밤이 되고, 쏘아 올린 검은 달이 떨어지며 모든 빛과 적을 삼킴
				if (age == 0) { CombatFxNet.night(level, t, 80, 110, 0x140420); Vec3 m = mz(); Vfx.beam(level, m, t.add(0, 24, 0), 0.9F, col, 14, Vfx.DARK | Vfx.TAPER); snd(m, SoundEvents.WITHER_SHOOT, 2F, 0.5F); }
				if (age >= 12 && age < 66) {
					double h = age < 40 ? 24 : 24 - (age - 40) * 0.82; float r = 2 + Math.min(4F, (age - 12) * 0.14F); Vec3 c = t.add(0, Math.max(3, h), 0);
					Vfx.sun(level, c, r, 0x07020C, 3); if (age % 3 == 0) Vfx.ring(level, c, r * 1.9F, r * 1.2F, 0.3F, 0, col, 6, false);
					if (age % 4 == 0) { Vec3 q = t.add(rnd(-9, 9), 0, rnd(-9, 9)); Vfx.beam(level, g(q), c, 0.22F, col, 9, Vfx.TAPER | Vfx.GROW); }
					for (LivingEntity e : foes(t, 14)) { pull(e, t, 0.22 + (age - 12) * 0.006); eff(e, MobEffects.SLOWNESS, 20, 3); if (age % 9 == 0) hit(e, 3.5F); }
				}
				if (age == 66) snd(t, SoundEvents.WARDEN_SONIC_CHARGE, 2.5F, 0.6F);
				if (age == 72) { Vfx.sun(level, t.add(0, 3, 0), 11F, 0xFFFFFF, 6); for (LivingEntity e : boom(t, 13, 54)) { eff(e, MobEffects.WITHER, 160, 2); eff(e, MobEffects.DARKNESS, 100, 0); } Vfx.ring(level, t.add(0, 0.3, 0), 2F, 22F, 0, 2F, col, 30, true); pillar(t, 30, 5F, col, 20); shake(t, 1.8F); snd(t, SoundEvents.WARDEN_SONIC_BOOM, 2.5F, 0.5F); }
				return age >= 90;
			}
			case LIGHT -> {   // 성좌 일제사격: 등 뒤 하늘에 별자리를 잇는 빛의 총열 열두 개 → 차례로, 마지막엔 한꺼번에 발사
				if (age == 0) { self(MobEffects.RESISTANCE, 90, 2); snd(me(), SoundEvents.BEACON_ACTIVATE, 2F, 1.4F); a = me().subtract(f.scale(3)).add(0, 5.5, 0); for (int k = 0; k < 12; k++) { double u = (k - 5.5) / 5.5; pts.add(a.add(side.scale(u * 9)).add(0, 3.2 - u * u * 3 + (k % 3) * 1.2, 0)); } }
				if (age < 24 && age % 2 == 0) { int k = age / 2; Vec3 q = pts.get(k); Vfx.sun(level, q, 0.8F, 0xFFFFFF, 90 - age); Vfx.circle(level, q, 1.3F, col, 86 - age, true); if (k > 0) Vfx.beam(level, pts.get(k - 1), q, 0.12F, col, 88 - age, 0); snd(q, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 0.8F + k * 0.08F); }
				if (age >= 28 && age < 76) {
					int k = (age * 5) % 12; var es = foes(t, 13); Vec3 to = es.isEmpty() ? g(ringPt(t, rnd(0, 8), rnd(0, 6.28))) : es.get(age % es.size()).position().add(0, 0.8, 0);
					Vfx.beam(level, pts.get(k), to, 0.4F, age % 2 == 0 ? col : 0xFFFFFF, 6, 0);
					if (age % 2 == 0) { hitAll(to, 2.2, 3.8F); snd(to, SoundEvents.FIREWORK_ROCKET_BLAST, 0.9F, 1.7F); Fx.burst(level, ElementFx.particle(el), to, 5, 0.3, 0.1); }
				}
				if (age == 84) { for (Vec3 q : pts) { Vfx.beam(level, q, t.add(0, 0.5, 0), 1.1F, col, 14, 0); Vfx.beam(level, q, t.add(0, 0.5, 0), 0.45F, 0xFFFFFF, 12, 0); } for (LivingEntity e : boom(t, 10, 42)) eff(e, MobEffects.GLOWING, 120, 0); pillar(t, 26, 4F, col, 24); shake(t, 1.5F); snd(t, SoundEvents.BEACON_DEACTIVATE, 2F, 1.6F); }
				return age >= 98;
			}
			default -> { return true; }
		}
	}
}
