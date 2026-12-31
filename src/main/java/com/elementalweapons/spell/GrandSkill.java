package com.elementalweapons.spell;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.mob.ModMobs;

/**
 * 대형 기술 (직업 × 속성 49종). 모양·동작은 직업(무기)이, 색·재질·맞았을 때 효과는 속성이 정함.
 *  기사(검) 비전 분쇄 / 전사(대검) 단죄의 대검 / 파괴자(망치) 천붕 폭격 / 암살자(단검) 천인참 / 궁수(활) 천궁 / 사신(낫) 명계의 대낫
 *  서포터(마법서) 벚꽃 성역 / 마법사(지팡이) 불 염제 · 전기 뇌신 · 물 리바이어던 · 풀 세계수 · 바람 폭풍의 대붕 · 어둠 심연의 문 · 빛 천국의 문
 */
public class GrandSkill extends Spell {
	public static final int SWORD = 0, AXE = 1, DAGGER = 2, BOW = 3, ARROW = 4, REAPER = 5, GODDESS = 6, TITAN = 7, LEVIATHAN = 8, TREE = 9, ROC = 10, ABYSS = 11, SHOCK_V = 15, BEAM_V = 20, GIANT_HAMMER = 21, THUNDER = 22, LANCE = 23, EXCALIBUR = 24, SYMPHONY = 25, MUSOU = 26, FROST_BLOOM = 27, GLACIER = 28, FROST_LANCE = 29;
	private static final Map<UUID, Long> COOL = new HashMap<>();
	public static final int COOLDOWN = 600, CHRONO = 60, DRAGON = 61, SPACE = 62, AEON = 63;
	/** 남은 대기시간을 k배로 줄임 (시간 가속) */
	public static void hasten(ServerPlayer p, float k) { long now = p.level().getGameTime(); COOL.computeIfPresent(p.getUUID(), (id, r) -> r > now ? now + Math.round((r - now) * k) : r); }

	private final Element el;
	private final int kind;
	private final Vec3 target, fwd;
	private final List<GrandVisual> vis = new ArrayList<>();
	private final Set<Integer> hitOnce = new HashSet<>();
	private final Vec3[] diveTo = new Vec3[12];
	private GrandVisual main;
	private float baseYaw;

	public GrandSkill(ServerLevel level, Player caster, Element el, int kind) {
		super(level, caster);
		this.el = el;
		this.kind = kind;
		Vec3 look = caster.getLookAngle();
		this.fwd = new Vec3(look.x, 0, look.z).lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : new Vec3(look.x, 0, look.z).normalize();
		this.target = pickTarget(level, caster, fwd);
	}

	/** 이 무기·속성의 대형 기술 종류 (-1: 없음) */
	public static int kindFor(WeaponType t, Element e) {
		if (t == WeaponType.CLOCK) return CHRONO;
		if (t == WeaponType.FANG) return DRAGON;
		if (t == WeaponType.TESSERACT) return SPACE;
		if (t == WeaponType.KEY) return AEON;
		int u = ElementUlt.kindFor(t, e);   // 무기×속성마다 다른 궁극기
		if (u > 0) return u;
		return switch (t) {
			case SWORD -> e == Element.LIGHT ? EXCALIBUR : SWORD;
			case GREATSWORD -> AXE;
			case HAMMER -> GIANT_HAMMER;
			case DAGGER -> DAGGER;
			case BOW -> BOW;
			case SCYTHE -> REAPER;
			case BOOK -> GODDESS;
			case SPEAR -> e == Element.WATER ? FROST_LANCE : LANCE;
			case KATANA -> e == Element.WATER ? GLACIER : MUSOU;
			case STAFF -> switch (e) {
				case FIRE -> TITAN; case ELECTRIC -> THUNDER; case WATER -> FROST_BLOOM; case GRASS -> TREE; case WIND -> ROC; case DARK -> SYMPHONY; case LIGHT -> -1;
			};
			default -> -1;
		};
	}
	public static String name(int kind, Element e) {
		if (kind >= ElementUlt.BASE) return ElementUlt.name(kind);
		return switch (kind) {
			case AEON -> "영원의 종언"; case SPACE -> "차원 붕괴"; case DRAGON -> "용제 강림"; case CHRONO -> "크로노스의 종언"; case FROST_BLOOM -> "빙화 만개"; case GLACIER -> "빙하 절단"; case FROST_LANCE -> "빙창 낙하";
			case MUSOU -> "무쌍 천참"; case SYMPHONY -> "심연의 협주곡"; case EXCALIBUR -> "엑스칼리버"; case LANCE -> "천공 질주"; case SWORD -> "비전 분쇄"; case AXE -> "단죄의 대검"; case DAGGER -> "천인참"; case BOW -> "천궁"; case REAPER -> "명계의 대낫"; case GODDESS -> "벚꽃 성역";
			case TITAN -> "염제 강림"; case GIANT_HAMMER -> "천붕 폭격"; case THUNDER -> "천뢰의 심판"; case LEVIATHAN -> "심해의 군주"; case TREE -> "세계수"; case ROC -> "폭풍의 대붕"; case ABYSS -> "심연의 문";
			default -> "천국의 문";
		};
	}

	/** Shift + 우클릭 대형 기술 (지팡이가 아닌 무기). 쿨타임이면 false */
	public static boolean tryCast(ServerLevel level, ServerPlayer p, Element el, WeaponType type) {
		int kind = kindFor(type, el);
		if (kind < 0) return false;
		long now = level.getGameTime();
		Long ready = COOL.get(p.getUUID());
		if (ready != null && ready > now) {
			p.sendOverlayMessage(Component.literal(String.format("대형 기술 재사용까지 %d초", (ready - now + 19) / 20)).withStyle(ChatFormatting.GRAY));
			return true;
		}
		double cut = com.elementalweapons.growth.ModGrowth.get(p).staffCooldownFactor() * (1 - com.elementalweapons.growth.ModGrowth.paragon(p).cooldownCut()) * com.elementalweapons.growth.CoreForge.cooldownFactor(p);
		COOL.put(p.getUUID(), now + Math.round(COOLDOWN * cut * (kind == AEON && com.elementalweapons.skill.AeonArts.full(p) ? .5 : 1)));
		cast(level, p, el, kind);
		com.elementalweapons.trial.DailyQuests.add(p, com.elementalweapons.trial.DailyQuests.Kind.GRAND, -1, 1);
		com.elementalweapons.growth.Achieve.grant(p, "journey/grand");
		return true;
	}

	public static void cast(ServerLevel level, Player p, Element el, int kind) {
		SpellManager.add(kind == CHRONO ? new com.elementalweapons.skill.ChronoArts.Doom(level, p) : kind == AEON ? new com.elementalweapons.skill.AeonArts.End(level, p) : kind == SPACE ? new com.elementalweapons.skill.SpaceArts.Collapse(level, p) : kind == DRAGON ? new com.elementalweapons.skill.DragonArts.Descent(level, p) : kind >= ElementUlt.BASE ? new ElementUlt(level, p, el, kind) : new GrandSkill(level, p, el, kind));
		if (p.getMainHandItem().getItem() instanceof com.elementalweapons.item.ElementalWeaponItem w) WeaponVisual.announce(p, 300 + w.type().ordinal());
		if (p instanceof ServerPlayer sp) {
			int hue = kind == CHRONO ? com.elementalweapons.skill.ChronoArts.MINT : kind == AEON ? com.elementalweapons.skill.AeonArts.TEAL : kind == SPACE ? com.elementalweapons.skill.SpaceArts.VIOLET : kind == DRAGON ? com.elementalweapons.skill.DragonArts.EMBER : ElementFx.color(el);
			CombatFxNet.cine(sp, kind == CHRONO ? com.elementalweapons.skill.ChronoArts.DOOM : kind == AEON ? com.elementalweapons.skill.AeonArts.DUR : kind == SPACE ? com.elementalweapons.skill.SpaceArts.DIM : kind == DRAGON ? com.elementalweapons.skill.DragonArts.DESCENT : 70, hue);
			sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(2, 24, 8));
			sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal("")));
			sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("✦ " + name(kind, el) + " ✦").withStyle(s -> s.withColor(hue).withBold(true))));
		}
		Fx.sound(level, p.position(), SoundEvents.BEACON_ACTIVATE, 1.2F, 0.7F);
	}

	// ---------------- 도움 함수 ----------------
	private static Vec3 pickTarget(ServerLevel level, Player p, Vec3 fwd) {
		HitResult hit = p.pick(40, 0, false);
		Vec3 t = hit.getType() == HitResult.Type.MISS ? p.position().add(fwd.scale(26)) : hit.getLocation();
		Vec3 flat = t.subtract(p.position()).multiply(1, 0, 1);
		if (flat.length() < 14) t = p.position().add(fwd.scale(14)).add(0, t.y - p.getY(), 0);   // 너무 가까우면 거대 모형이 화면을 가림
		var foes = Fx.enemies(level, t, 10);
		if (!foes.isEmpty()) t = foes.get(0).position();
		return ground(level, t);
	}
	private static Vec3 ground(ServerLevel level, Vec3 v) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(Mth.floor(v.x), Mth.floor(v.y) + 4, Mth.floor(v.z));
		for (int i = 0; i < 40; i++) {
			if (!level.getBlockState(m).isAir() && level.getBlockState(m.above()).isAir()) return new Vec3(v.x, m.getY() + 1, v.z);
			m.move(0, -1, 0);
		}
		return v;
	}
	private GrandVisual spawn(int k, Vec3 pos) {
		GrandVisual g = ModMobs.GRAND.create(level, EntitySpawnReason.MOB_SUMMONED);
		if (g == null) return null;
		g.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
		g.setKind(k); g.setElem(el.ordinal());
		g.snapTo(pos.x, pos.y, pos.z, 0, 0);
		level.addFreshEntity(g);
		vis.add(g);
		return g;
	}
	private static float yawOf(Vec3 dir) { return (float) Math.toDegrees(Math.atan2(-dir.x, dir.z)); }
	private static void place(GrandVisual g, Vec3 pos, float yaw) {
		if (g == null) return;
		g.setPos(pos.x, pos.y, pos.z);
		g.setYRot(yaw); g.setYBodyRot(yaw); g.setYHeadRot(yaw);
		g.life = 0;
	}
	private void strike(GrandVisual g, int side) { if (g != null) g.setStrike(g.tickCount * 2 + 2 + side); }
	private void hurt(Vec3 c, double r, float dmg) {
		for (LivingEntity e : Fx.enemies(level, c, r)) {
			if (e == caster) continue;
			Fx.hurt(level, caster, e, dmg);
		}
	}
	private List<LivingEntity> foes(double r) { return Fx.enemies(level, target, r); }
	private Vec3 randAround(Vec3 c, double r) {
		double a = level.getRandom().nextDouble() * Math.PI * 2, d = Math.sqrt(level.getRandom().nextDouble()) * r;
		return ground(level, c.add(Math.cos(a) * d, 0, Math.sin(a) * d));
	}
	private Vec3 foeOrRandom(double r) {
		var f = foes(r);
		return f.isEmpty() ? randAround(target, r * 0.7) : f.get(level.getRandom().nextInt(f.size())).position();
	}
	private void boom(Vec3 p, double r, float dmg) {
		ElementFx.impact(level, el, p, r);
		hurt(p, r, dmg);
		Fx.sound(level, p, SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.7F);
	}
	private static float ease(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

	@Override
	protected boolean update() {
		if (!caster.isAlive() || caster.level() != level) { end(); return true; }
		boolean done = switch (kind) {
			case SWORD -> sword(); case AXE -> axe(); case DAGGER -> dagger(); case BOW -> bow(); case REAPER -> reaper(); case GODDESS -> goddess();
			case FROST_BLOOM -> frostBloom(); case GLACIER -> glacier(); case FROST_LANCE -> frostLance();
			case MUSOU -> musou(); case SYMPHONY -> symphony(); case EXCALIBUR -> excalibur(); case LANCE -> lance(); case TITAN -> titan(); case GIANT_HAMMER -> hammer(); case THUNDER -> thunder(); case LEVIATHAN -> leviathan(); case TREE -> tree(); case ROC -> roc(); default -> abyss();
		};
		if (done) end();
		return done;
	}
	private void end() { for (GrandVisual g : vis) if (g != null && g.isAlive()) { Fx.burst(level, ElementFx.dust(el, 1.6F), g.position(), 30, 2, 0.05); g.discard(); } vis.clear(); }

	// ---------------- 공통 도움 ----------------
	private Vec3 right() { return new Vec3(-fwd.z, 0, fwd.x); }
	private double rnd(double a, double b) { return a + level.getRandom().nextDouble() * (b - a); }
	private final Map<Integer, Integer> hits = new HashMap<>();
	/** 같은 적에게 너무 많이 들어가지 않게 (max번까지) */
	private boolean allow(LivingEntity e, int max) { int n = hits.merge(e.getId(), 1, Integer::sum); return n <= max; }
	private static double segDist(Vec3 p, Vec3 a, Vec3 b) {
		Vec3 ab = b.subtract(a); double t = Mth.clamp(p.subtract(a).dot(ab) / Math.max(1e-6, ab.lengthSqr()), 0, 1);
		return p.distanceTo(a.add(ab.scale(t)));
	}
	private void smoke(Vec3 p, int n, double r) {
		level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.5, p.z, n, r, r * 0.6, r, 0.04);
		level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, p.x, p.y + 0.4, p.z, n, r * 0.8, r * 0.4, r * 0.8, 0.08);
	}

	// ---------------- 어둠 마법사: 심연의 협주곡 — 지팡이가 바이올린으로 변하고, 연주가 퍼질수록 땅에서 보랏빛 불꽃이 번져 하늘까지 물들인 뒤 거대한 보라 기둥으로 터짐 ----------------
	private static final int VP = 0xB45CFF, VL = 0xE6B8FF, VW = 0xFFF2FF;
	private static final int SYM_CLIMAX = 217, SYM_END = 262;   // 배경음 절정(10.85초)에 맞춤
	private boolean symphony() {
		Vec3 me = caster.position();
		if (age == 0) {
			if (caster instanceof ServerPlayer sp) CombatFxNet.cine(sp, SYM_END - 10, VP);
			CombatFxNet.violin(level, caster, SYM_END);
			level.playSound(null, me.x, me.y, me.z, com.elementalweapons.ModSounds.DARK_SYMPHONY, net.minecraft.sounds.SoundSource.PLAYERS, 3.0F, 1.0F);
			caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, SYM_CLIMAX + 10, 3, false, false));
			caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, SYM_END, 3, false, false));
		}
		// ① 변신: 지팡이 주변에 어둠이 감겨 듦
		if (age < 30) {
			double a = age * 0.6;
			for (int i = 0; i < 3; i++) {
				double aa = a + i * 2.1, r = 1.6 - age * 0.04;
				level.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, me.x + Math.cos(aa) * r, me.y + 1.0 + i * 0.3, me.z + Math.sin(aa) * r, 1, 0, 0, 0, 0);
			}
			if (age == 29) { Fx.burst(level, ElementFx.dust(el, 1.6F), me.add(0, 1.4, 0), 30, 0.6, 0.2); Fx.sound(level, me, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 0.6F); }
		}
		if (age == 36) CombatFxNet.night(level, me, 96, SYM_END - 30, 0x7A2AB0);
		double R = Math.min(24, 2 + Math.max(0, age - 30) * 22.0 / (SYM_CLIMAX - 30));
		// ② 연주: 음표 · 퍼져 나가는 보랏빛 불꽃 · 마법진 · 떠도는 넋빛
		if (age >= 30 && age < SYM_END - 20) {
			if (age % 3 == 0) {
				Vec3 v = me.add(rnd(-0.6, 0.6), 1.9 + rnd(0, 0.8), rnd(-0.6, 0.6));
				level.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, v.x, v.y, v.z, 0, 0.75 + rnd(0, 0.15), 0, 0, 1);
				Vec3 w = me.add(rnd(-R, R) * 0.7, rnd(1.5, 4), rnd(-R, R) * 0.7);
				level.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, w.x, w.y, w.z, 0, 0.8 + rnd(0, 0.1), 0, 0, 1);
			}
			int flames = age < SYM_CLIMAX ? 6 : 3;
			for (int i = 0; i < flames; i++) {
				double a = rnd(0, Math.PI * 2), d = R * Math.sqrt(rnd(i < 3 ? 0.7 : 0.05, 1.0));
				Vec3 g = ground(level, me.add(Math.cos(a) * d, 0, Math.sin(a) * d));
				double h = rnd(0.8, 2.2);
				Vfx.beam(level, g, g.add(rnd(-0.2, 0.2), h, rnd(-0.2, 0.2)), (float) rnd(0.35, 0.7), i % 3 == 0 ? VL : VP, 10 + level.getRandom().nextInt(8), Vfx.TAPER | Vfx.GROW);
				if (i == 0) level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, g.x, g.y + 0.2, g.z, 2, 0.3, 0.1, 0.3, 0.01);
			}
			if (age == 30) Vfx.circle(level, me.add(0, 0.05, 0), 7, VP, SYM_CLIMAX - 30, false);
			if (age == 110) Vfx.circle(level, me.add(0, 0.08, 0), 15, VL, SYM_CLIMAX - 110 + 20, false);
			if (age % 30 == 0) {   // 연주의 파동: 퍼지는 고리 + 피해 + 둔화
				Vfx.ring(level, me.add(0, 0.3, 0), 1.5F, (float) R, 0.4F, 0.8F, VL, 22, true);
				for (LivingEntity e : Fx.enemies(level, me, R)) {
					if (e == caster) continue;
					Fx.hurt(level, caster, e, 7); e.damageCooldownTime = 0;
					e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 40, 2));
					e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 60, 1));
					level.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, e.getX(), e.getY() + e.getBbHeight() + 0.4, e.getZ(), 0, 0.8, 0, 0, 1);
				}
				Fx.sound(level, me, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F, 0.5F + age * 0.003F);
			}
			if (age % 12 == 0) {   // 넋빛 (하얀 구슬이 숲 사이를 떠돔)
				Vec3 w = me.add(rnd(-R, R) * 0.8, rnd(1, 3), rnd(-R, R) * 0.8);
				Vfx.sun(level, w, 0.45F, VW, 34);
			}
		}
		// ③ 절정: 거대한 보라 기둥 + 섬광 + 사방으로 퍼지는 빛살
		if (age == SYM_CLIMAX - 12) Vfx.beam(level, me.add(0, 50, 0), me.add(0, 2, 0), 1.5F, VW, 14, Vfx.GROW);
		if (age == SYM_CLIMAX) {
			Vfx.beam(level, me.add(0, 60, 0), me, 18F, VP, 44, Vfx.TAPER);
			Vfx.beam(level, me.add(0, 60, 0), me, 8F, VL, 44, Vfx.TAPER);
			Vfx.beam(level, me.add(0, 60, 0), me, 3F, VW, 44, 0);
			Vfx.sun(level, me.add(0, 3, 0), 7, VP, 22);
			for (int i = 0; i < 22; i++) {
				double a = rnd(0, Math.PI * 2), up = rnd(-0.05, 0.6);
				Vec3 d = new Vec3(Math.cos(a), up, Math.sin(a)).normalize();
				Vfx.beam(level, me.add(0, 1.5, 0), me.add(0, 1.5, 0).add(d.scale(rnd(14, 26))), (float) rnd(0.5, 1.1), i % 2 == 0 ? VL : VW, 14, Vfx.DIAMOND | Vfx.GROW);
			}
			Vfx.ring(level, me.add(0, 0.3, 0), 2, 28, 0.6F, 1.6F, VP, 30, true);
			Vfx.ring(level, me.add(0, 6, 0), 2, 18, 0.8F, 1.0F, VL, 24, true);
			boom(me, 18, 26);
			for (LivingEntity e : Fx.enemies(level, me, 18)) if (e != caster) ElementEffects.strike(el, level, caster, e.position());
			CombatFxNet.shake(level, me, 22, 1.1F);
			Fx.sound(level, me, SoundEvents.WITHER_SPAWN, 1.0F, 1.4F);
		}
		if (age > SYM_CLIMAX && age < SYM_END - 10 && age % 3 == 0)
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE, me.x + rnd(-6, 6), me.y + rnd(2, 6), me.z + rnd(-6, 6), 0, 0.8, 0, 0, 1);
		return age >= SYM_END;
	}

	// ---------------- 빛 검사: 엑스칼리버 — 황금 리본이 모여 하늘을 찌르는 빛기둥이 되고, 밤이 된 하늘 아래 거대한 빛의 검을 내리쳐 땅을 가르는 빛의 파도를 쏟아냄 ----------------
	private static final int XG = 0xFFD45A, XW = 0xFFF6D8;
	private Vec3 xEnd;
	private boolean excalibur() {
		Vec3 me = caster.position();
		Vec3 tip = me.add(0, 3.2, 0);
		if (age == 0) {
			if (caster instanceof ServerPlayer sp) CombatFxNet.cine(sp, 205, XG);
			caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 112, 6, false, false));
			caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 200, 4, false, false));
			Vec3 e = ground(level, me.add(fwd.scale(40)));
			xEnd = Math.abs(e.y - me.y) > 12 ? new Vec3(e.x, me.y, e.z) : e;
			Fx.sound(level, me, SoundEvents.BEACON_POWER_SELECT, 2F, 0.6F);
		}
		if (age < 110 && caster instanceof ServerPlayer sp) { Vec3 v = sp.getDeltaMovement(); if (v.horizontalDistanceSqr() > 1e-4) com.elementalweapons.skill.Skills.launchSelf(sp, new Vec3(0, v.y, 0)); }
		// ① 모여드는 황금 리본 (0~44)
		if (age < 44) {
			if (age % 2 == 0) Vfx.ribbon(level, me.add(0, 0.1, 0), (float) rnd(2.2, 5.5), (float) rnd(2.2, 5.0), (float) rnd(0.35, 0.8), level.getRandom().nextInt(3) == 0 ? XW : XG, 24 + level.getRandom().nextInt(10), level.getRandom().nextInt(1 << 20));
			if (age % 2 == 1) {
				double a = rnd(0, Math.PI * 2), d = rnd(9, 15);
				Vfx.beam(level, me.add(Math.cos(a) * d, rnd(0.5, 7), Math.sin(a) * d), tip, 0.22F, XW, 7, Vfx.GROW | Vfx.TAPER);
			}
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, me.x, me.y + 1.5, me.z, 4, 2.5, 1.5, 2.5, 0.06);
			Fx.burst(level, ElementFx.dust(el, 1.4F), me.add(0, 1.2, 0), 6, 3, 0.04);
			if (age % 10 == 0) { Vfx.ring(level, me.add(0, 0.1, 0), 7, 1.2F, 0.6F, 0.7F, XG, 18, true); Fx.sound(level, me, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 0.6F + age * 0.025F); }
			if (age == 38) Vfx.sun(level, tip, 2.4F, XG, 12);
			if (age % 8 == 0) hurt(me, 6, 2);
		}
		// ② 하늘을 찌르는 빛기둥 (44~92)
		if (age == 40) CombatFxNet.night(level, me, 96, 205);
		if (age == 44) {
			Vfx.beam(level, me.add(0, 45, 0), me.add(0, 1, 0), 24F, 0xFFF0B0, 48, Vfx.TAPER);
			Vfx.beam(level, me.add(0, 45, 0), me.add(0, 1, 0), 15F, XG, 48, Vfx.TAPER);
			Vfx.beam(level, me.add(0, 45, 0), me.add(0, 1, 0), 6F, XW, 48, Vfx.TAPER);
			Vfx.ring(level, me.add(0, 0.2, 0), 1, 14, 0.6F, 1.2F, XW, 22, true);
			CombatFxNet.shake(level, me, 10, 0.9F);
			Fx.sound(level, me, SoundEvents.BEACON_ACTIVATE, 2.5F, 0.5F);
			Fx.sound(level, me, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5F, 1.4F);
			hurt(me, 6, 10);
		}
		if (age > 44 && age < 92) {
			if (age % 3 == 0) {
				double h = (age - 44) * 1.3 % 40;
				Vfx.ring(level, me.add(0, h + 2, 0), 1.5F, (float) (3 + h * 0.13), 1.0F, 0.5F, XW, 10, false);
			}
			if (age % 4 == 0) Vfx.ribbon(level, me, (float) rnd(1.6, 3.2), (float) rnd(10, 22), (float) rnd(0.6, 1.2), XW, 18, level.getRandom().nextInt(1 << 20));
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, me.x, me.y + 8, me.z, 10, 5, 8, 5, 0.12);
			if (age % 10 == 0) hurt(me, 6, 5);
			if (age >= 70 && age % 4 == 0) bolt(me.add(rnd(-9, 9), 0, rnd(-9, 9)));
		}
		// ③ 거대한 빛의 검을 치켜들었다 내리침 (92~)
		if (age == 92) {
			Vfx.beam(level, me.add(0, 40, 0), tip, 1.2F, XW, 18, 0);
			Vfx.swing(level, me.add(0, 1.4, 0), xEnd, 36, XG, 40, Vfx.DIAMOND);
			Fx.sound(level, me, SoundEvents.BEACON_DEACTIVATE, 2F, 0.6F);
		}
		// ④ 빛의 파도: 땅을 가르며 앞으로 쏟아짐 (108~)
		if (age == 108) {
			Vec3 a = me.add(fwd.scale(2)).add(0, 1.3, 0), b = xEnd.add(0, 1.6, 0);
			Vfx.wave(level, me.add(fwd.scale(1.5)).add(0, 0.15, 0), xEnd.add(0, 0.15, 0), 11F, XG, 56);
			CombatFxNet.shake(level, me, 18, 1.0F);
			Fx.sound(level, me, SoundEvents.TRIDENT_THUNDER.value(), 2.5F, 0.6F);
			Fx.sound(level, me, SoundEvents.GENERIC_EXPLODE.value(), 2F, 0.5F);
		}
		if (age >= 108 && age < 132) {
			double k = Math.min(1, (age - 108) / 10.0);
			Vec3 a = me.add(fwd.scale(2)), b = me.add(xEnd.subtract(me).scale(k));
			for (LivingEntity e : Fx.enemies(level, a.add(b).scale(0.5), a.distanceTo(b) / 2 + 5)) {
				if (e == caster || segDist(e.position(), a, b) > 5.0 || !allow(e, 1)) continue;
				Fx.hurt(level, caster, e, 30); e.damageCooldownTime = 0; Fx.launch(e, fwd.x * 1.2, 0.6, fwd.z * 1.2); ElementEffects.strike(el, level, caster, e.position());
			}
			if (age % 2 == 0) {   // 빛의 파도를 따라 흐르는 빛살
				Vec3 r = right();
				for (int i = 0; i < 3; i++) {
					double off = rnd(-5, 5), up = rnd(0.2, 4.5), st = rnd(0, 0.7);
					Vec3 p0 = me.add(xEnd.subtract(me).scale(st)).add(r.scale(off)).add(0, up, 0);
					Vfx.beam(level, p0, p0.add(fwd.scale(rnd(6, 12))), 0.3F, XW, 6, Vfx.GROW | Vfx.TAPER);
				}
				Vec3 q = me.add(xEnd.subtract(me).scale(k * rnd(0.2, 1)));
				level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, q.x, q.y + 1, q.z, 12, 3, 1.5, 3, 0.2);
			}
		}
		// ⑤ 끝에서 대폭발 → 빛의 회오리 (118~160)
		if (age == 118) {
			for (int i = 0; i < 26; i++) {
				double a = rnd(0, Math.PI * 2), up = rnd(-0.1, 1.2);
				Vec3 d = new Vec3(Math.cos(a), up, Math.sin(a)).normalize();
				Vfx.beam(level, xEnd.add(0, 1, 0), xEnd.add(0, 1, 0).add(d.scale(rnd(12, 24))), (float) rnd(0.6, 1.4), i % 3 == 0 ? XW : XG, 16, Vfx.DIAMOND | Vfx.GROW);
			}
			Vfx.sun(level, xEnd.add(0, 2, 0), 6, XG, 16);
			Vfx.ring(level, xEnd.add(0, 0.2, 0), 1, 18, 0.6F, 1.6F, XG, 22, true);
			Vfx.rocks(level, xEnd, 4, 18, 40);
			boom(xEnd, 9, 30);
			CombatFxNet.shake(level, xEnd, 16, 1.0F);
			Fx.sound(level, xEnd, SoundEvents.LIGHTNING_BOLT_IMPACT, 2.5F, 0.6F);
		}
		if (age == 122) { Vfx.beam(level, xEnd.add(0, 1, 0), xEnd.add(0, 30, 0), 6F, XG, 40, Vfx.GROW); Vfx.beam(level, xEnd.add(0, 1, 0), xEnd.add(0, 30, 0), 2.6F, XW, 40, Vfx.GROW); }
		if (age > 120 && age < 162) {
			if (age % 2 == 0) Vfx.ribbon(level, xEnd, (float) rnd(3, 6), (float) rnd(8, 16), (float) rnd(0.6, 1.3), level.getRandom().nextBoolean() ? XG : XW, 22, level.getRandom().nextInt(1 << 20));
			if (age % 6 == 0) Vfx.ring(level, xEnd.add(0, 17, 0), 2.5F, 9, 1.2F, 0.6F, XW, 14, false);
			if (age % 10 == 0) hurt(xEnd, 7, 6);
			if (age % 5 == 0) bolt(xEnd.add(rnd(-6, 6), 0, rnd(-6, 6)));
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, xEnd.x, xEnd.y + 5, xEnd.z, 8, 3, 5, 3, 0.1);
		}
		// ⑥ 태양 같은 빛 구슬 + 하늘로 번지는 고리 충격파 (166~)
		if (age == 166) {
			Vec3 c = xEnd.add(0, 5, 0);
			Vfx.sun(level, c, 7, XG, 64);
			Vfx.ring(level, c, 2, 32, 0.8F, 1.4F, XW, 34, true);
			Vfx.ring(level, c, 1, 22, 0.8F, 1.0F, XG, 28, true);
			Vfx.ring(level, xEnd.add(0, 0.2, 0), 2, 26, 0.6F, 1.8F, XG, 30, true);
			boom(xEnd, 14, 14);
			CombatFxNet.shake(level, xEnd, 20, 0.9F);
			Fx.sound(level, c, SoundEvents.BEACON_ACTIVATE, 3F, 1.6F);
			Fx.sound(level, c, SoundEvents.LIGHTNING_BOLT_THUNDER, 2F, 0.8F);
		}
		if (age > 166 && age < 228 && age % 3 == 0)
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, xEnd.x, xEnd.y + 6, xEnd.z, 6, 7, 4, 7, 0.03);
		return age >= 230;
	}
	/** 지그재그 번개 (하늘 → 땅) */
	private void bolt(Vec3 at) {
		Vec3 g = ground(level, at);
		Vec3 p = g.add(rnd(-2, 2), 26, rnd(-2, 2));
		for (int i = 0; i < 6; i++) {
			Vec3 n = i == 5 ? g : p.add(rnd(-1.8, 1.8), -26 / 6.0, rnd(-1.8, 1.8));
			Vfx.beam(level, p, n, 0.35F, 0xDDE8FF, 6, 0);
			p = n;
		}
	}

	// ---------------- 기동전사: 천공 질주 — 적 사이를 번개처럼 여덟 번 꿰뚫고 지나간 뒤, 하늘에서 거대한 빛의 창으로 내리꽂음 ----------------
	private Vec3 lastDash;
	// ================= 물 속성 궁극기 3종 (얼음) =================
	private static final int ICE = 0x7FD8FF, ICE2 = 0xBFF0FF, DEEP = 0x2A6AE0;
	private Vec3 ice0;
	private List<LivingEntity> around(Vec3 c, double r) { List<LivingEntity> l = new ArrayList<>(Fx.enemies(level, c, r)); l.remove(caster); return l; }
	private void freeze(LivingEntity e, int ticks) {
		e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, ticks, 6, false, true));
		e.setTicksFrozen(Math.max(e.getTicksFrozen(), 200));
	}

	/** 물 마법사: 빙화 만개 — 하늘로 떠올라 밤하늘 아래 거대한 눈꽃 결정을 펼치고, 솟구친 물기둥 끝에 얼음 꽃을 피워 모든 것을 얼림 */
	private boolean frostBloom() {
		final int END = 200;
		if (age == 0) {
			ice0 = ground(level, caster.position());
			if (caster instanceof ServerPlayer sp) CombatFxNet.cine(sp, END - 20, ICE);
			caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, END, 3, false, false));
			Fx.sound(level, ice0, SoundEvents.AMETHYST_BLOCK_RESONATE, 2F, 0.6F);
		}
		Vec3 c = ice0;
		// 떠오름: 6블록 위에 떠 있음
		if (age <= END - 20) {
			double hy = c.y + Math.min(6.0, age * 0.25);
			caster.resetFallDistance();
			Vec3 v = new Vec3((c.x - caster.getX()) * 0.2, (hy - caster.getY()) * 0.3 + 0.04, (c.z - caster.getZ()) * 0.2);
			if (caster instanceof ServerPlayer sp) com.elementalweapons.skill.Skills.launchSelf(sp, v); else caster.setDeltaMovement(v);
		}
		// ① 땅에서 몸으로 빨려 드는 빛줄기
		if (age < 34 && age % 2 == 0) {
			for (int i = 0; i < 3; i++) {
				double a = rnd(0, Math.PI * 2), d = rnd(4, 12);
				Vec3 g = ground(level, c.add(Math.cos(a) * d, 0, Math.sin(a) * d)).add(0, 0.1, 0);
				Vfx.beam(level, g, caster.position().add(0, 1, 0), 0.08F, ICE2, 10, Vfx.DIAMOND);
			}
		}
		if (age == 18) CombatFxNet.night(level, c, 96, END - 30, 0x1A4AA0);
		// ② 갈라지는 빛 → 눈꽃 결정
		if (age == 34) {
			for (int i = 0; i < 14; i++) {
				double a = i * Math.PI * 2 / 14 + rnd(-0.1, 0.1), d = rnd(6, 14);
				Vfx.beam(level, c.add(0, 0.1, 0), ground(level, c.add(Math.cos(a) * d, 0, Math.sin(a) * d)).add(0, 0.1, 0), 0.12F, ICE2, 14, Vfx.DIAMOND);
			}
			Vfx.sun(level, c.add(0, 1, 0), 3F, 0xFFFFFF, 10);
			Fx.sound(level, c, SoundEvents.GLASS_BREAK, 2F, 0.5F);
		}
		if (age == 40) {
			Vfx.flake(level, c, 17F, ICE, 120);
			Vfx.ring(level, c.add(0, 0.2, 0), 1F, 18F, 0, 0.8F, ICE2, 18, true);
			Fx.sound(level, c, SoundEvents.AMETHYST_CLUSTER_BREAK, 2F, 0.7F);
		}
		if (age >= 40 && age < 160 && age % 3 == 0) {
			Vec3 v = c.add(rnd(-16, 16), rnd(0.5, 6), rnd(-16, 16));
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, v.x, v.y, v.z, 3, 0.5, 0.5, 0.5, 0.02);
		}
		if (age >= 40 && age < 130 && age % 20 == 0) for (LivingEntity e : around(c, 17)) { Fx.hurt(level, caster, e, 5); e.damageCooldownTime = 0; freeze(e, 30); }
		// ③ 물기둥이 솟구침 (성운 같은 물안개)
		final double H = 13;
		if (age == 84) {
			Vfx.beam(level, c, c.add(0, H, 0), 1.6F, ICE, 100, Vfx.TAPER | Vfx.GROW);
			Vfx.beam(level, c, c.add(0, H, 0), 0.6F, 0xFFFFFF, 100, Vfx.TAPER | Vfx.GROW);
			Fx.sound(level, c, SoundEvents.TRIDENT_RIPTIDE_3.value(), 2F, 0.6F);
		}
		if (age >= 84 && age < 124) {
			Vec3 top = c.add(0, Math.min(H, (age - 84) * 0.5), 0);
			Fx.burst(level, ElementFx.dust(el, 2.2F), top, 6, 1.6, 0.04);
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, top.x, top.y, top.z, 8, 0.6, 0.3, 0.6, 0.2);
		}
		// ④ 번쩍 → 얼음 꽃 만개
		if (age == 124) { Vfx.sun(level, c.add(0, H, 0), 6F, 0xFFFFFF, 12); CombatFxNet.shake(level, c, 40, 0.8F); Fx.sound(level, c, SoundEvents.BEACON_ACTIVATE, 2F, 1.6F); }
		if (age == 128) {
			Vfx.flower(level, c.add(0, H, 0), 9F, ICE, 70, 0);
			for (int i = 0; i < 5; i++) {
				double a = i * Math.PI * 2 / 5 + 0.3;
				Vec3 g = ground(level, c.add(Math.cos(a) * 9, 0, Math.sin(a) * 9));
				Vfx.beam(level, g, g.add(0, 3.2, 0), 0.35F, ICE, 70, Vfx.TAPER | Vfx.GROW);
				Vfx.flower(level, g.add(0, 3.2, 0), 3.4F, ICE2, 66, 4 + i * 2);
			}
			// 얼음 가시가 사방으로 솟음
			for (int i = 0; i < 26; i++) {
				double a = rnd(0, Math.PI * 2), d = rnd(3, 17);
				Vec3 g = ground(level, c.add(Math.cos(a) * d, 0, Math.sin(a) * d));
				Vfx.beam(level, g, g.add(Math.cos(a) * rnd(0.3, 1.2), rnd(1.5, 4.5), Math.sin(a) * rnd(0.3, 1.2)), (float) rnd(0.3, 0.7), i % 3 == 0 ? ICE2 : ICE, 60 + level.getRandom().nextInt(20), Vfx.TAPER | Vfx.GROW | Vfx.DIAMOND);
			}
			for (LivingEntity e : around(c, 19)) {
				Fx.hurt(level, caster, e, 32); e.damageCooldownTime = 0;
				freeze(e, 100);
				ElementEffects.strike(el, level, caster, e.position());
			}
			CombatFxNet.shake(level, c, 30, 1.0F);
			Fx.sound(level, c, SoundEvents.GLASS_BREAK, 2F, 0.4F);
			Fx.sound(level, c, SoundEvents.AMETHYST_BLOCK_CHIME, 2F, 0.5F);
		}
		if (age == END - 20) com.elementalweapons.skill.Skills.noFall(level, caster, 120);
		return age >= END;
	}

	/** 물 카타나(사무라이): 빙하 절단 — 발밑에 빛의 눈꽃과 얼음 오라를 두르고 힘을 모은 뒤, 앞을 가로로 크게 베어 지평선까지 얼음 가시 벽을 세움 */
	private boolean glacier() {
		Vec3 me = caster.position();
		final int SLASH = 34;
		float yaw = caster.getYRot();
		Vec3 side = new Vec3(-fwd.z, 0, fwd.x);
		if (age == 0) {
			ice0 = me;
			caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, SLASH, 6, false, false));
			caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 80, 3, false, false));
			Vfx.flake(level, ground(level, me), 6F, ICE, SLASH + 20);
			Vfx.ring(level, me.add(0, 0.1, 0), 0.5F, 7F, 0, 0.3F, ICE2, 14, true);
			Fx.sound(level, me, SoundEvents.BEACON_POWER_SELECT, 1.5F, 1.4F);
		}
		// 오라: 몸을 감싸는 빛 리본 · 맴도는 얼음 조각 · 눈송이
		if (age < SLASH) {
			if (age % 6 == 0) Vfx.ribbon(level, me.add(0, 0.1, 0), 1.3F, 3.2F, 0.5F, ICE2, 14, age);
			for (int i = 0; i < 4; i++) {
				double a = age * 0.25 + i * Math.PI / 2, r = 2.0 + 0.3 * Math.sin(age * 0.3 + i);
				Vec3 p = me.add(Math.cos(a) * r, 1.2 + 0.6 * Math.sin(age * 0.2 + i * 1.7), Math.sin(a) * r);
				Vfx.beam(level, p, p.add(Math.cos(a + 1.2) * 0.5, 0.35, Math.sin(a + 1.2) * 0.5), 0.22F, ICE, 3, Vfx.DIAMOND);
			}
			if (age % 2 == 0) level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, me.x, me.y + 1.5, me.z, 4, 1.4, 1.0, 1.4, 0.02);
			if (age == SLASH - 6) Fx.sound(level, me, SoundEvents.TRIDENT_RIPTIDE_2.value(), 1.5F, 0.8F);
		}
		if (age == SLASH) {
			Vec3 c = me.add(0, 1.2, 0);
			Vfx.slash(level, c, yaw, -16, -85, 170, 9F, ICE, 14, 0);
			Vfx.slash(level, c.add(0, 0.4, 0), yaw, -8, -80, 160, 8.2F, 0xFFFFFF, 12, 1);
			Vfx.slash(level, c.add(0, -0.3, 0), yaw, 10, -75, 150, 10.5F, DEEP, 12, 2);
			Vec3 m = c.add(fwd.scale(12)).add(0, 0.6, 0);
			Vfx.beam(level, m.add(side.scale(-22)), m.add(side.scale(22)), 0.35F, 0xFFFFFF, 26, Vfx.DIAMOND);
			Vfx.beam(level, m.add(side.scale(-24)), m.add(side.scale(24)), 1.1F, ICE, 22, Vfx.DIAMOND);
			CombatFxNet.shake(level, me, 30, 1.2F);
			Fx.sound(level, me, SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.5F);
			Fx.sound(level, me, SoundEvents.GLASS_BREAK, 2F, 0.6F);
			for (LivingEntity e : around(me, 20)) {
				Vec3 d = e.position().subtract(me);
				double fd = d.dot(fwd);
				if (fd < -1 || Math.abs(d.dot(side)) > 22) continue;
				Fx.hurt(level, caster, e, 34); e.damageCooldownTime = 0;
				freeze(e, 80);
				Fx.launch(e, fwd.x * 0.8, 0.45, fwd.z * 0.8);
				ElementEffects.strike(el, level, caster, e.position());
			}
		}
		// 얼음 가시 벽: 가운데에서 양옆으로 번져 나감
		if (age > SLASH && age <= SLASH + 12) {
			int k = age - SLASH;
			for (int sd = -1; sd <= 1; sd += 2) for (int j = 0; j < 3; j++) {
				double sx = sd * (k * 1.8 + rnd(0, 1.8)), fx = rnd(7, 16);
				Vec3 g = ground(level, ice0.add(fwd.scale(fx)).add(side.scale(sx)));
				double h = rnd(3.0, 7.0) * (1 - k / 22.0);
				Vfx.beam(level, g, g.add(fwd.scale(rnd(-0.8, 1.2))).add(side.scale(rnd(-0.8, 0.8))).add(0, h, 0), (float) rnd(0.9, 1.6), j == 0 ? ICE2 : ICE, 50 + level.getRandom().nextInt(16), Vfx.TAPER | Vfx.GROW | Vfx.DIAMOND);
			}
			if (k % 3 == 0) Fx.sound(level, ice0.add(fwd.scale(10)), SoundEvents.GLASS_BREAK, 1.4F, 0.7F + k * 0.03F);
			Vec3 mist = ground(level, ice0.add(fwd.scale(11))).add(side.scale(rnd(-k * 2, k * 2)));
			Fx.burst(level, ElementFx.dust(el, 2F), mist.add(0, 1, 0), 6, 1.5, 0.03);
		}
		return age >= SLASH + 46;
	}

	/** 물 창기병: 빙창 낙하 — 하늘의 마법진에서 거대한 얼음 창을 떨어뜨려 꽂고, 얼음 폭발과 푸른 안개로 모든 것을 얼림 */
	private boolean frostLance() {
		Vec3 t = ground(level, target);
		final int FALL = 20, LIFE = 50, HIT = FALL + (int) (LIFE * 0.35F);
		Vec3 sky = t.add(0, 26, 0);
		if (age == 0) {
			ice0 = t;
			Vfx.circle(level, sky.add(0, -1, 0), 7F, ICE, HIT + 6, false);
			Vfx.circle(level, sky.add(0, -2, 0), 4F, ICE2, HIT + 6, false);
			Vfx.circle(level, t.add(0, 0.1, 0), 6F, ICE, HIT + 4, false);
			Fx.sound(level, caster.position(), SoundEvents.BEACON_POWER_SELECT, 1.6F, 1.2F);
			caster.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 70, 2, false, false));
		}
		t = ice0;
		if (age < FALL && age % 2 == 0) {   // 마법진에서 얼음 빛 부스러기
			Vec3 a = t.add(rnd(-6, 6), 25, rnd(-6, 6));
			Vfx.beam(level, a, a.add(0, -3, 0), 0.08F, ICE2, 8, Vfx.DIAMOND);
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, t.x, t.y + 22, t.z, 6, 4, 1, 4, 0.03);
		}
		if (age == FALL) {
			Vfx.iceSpear(level, sky, t.add(0, 0.5, 0), 14F, ICE, LIFE);
			Vfx.beam(level, sky, t, 0.2F, 0xFFFFFF, HIT - FALL + 4, Vfx.DIAMOND);
			Fx.sound(level, t, SoundEvents.TRIDENT_THUNDER.value(), 2F, 1.4F);
		}
		if (age == HIT) {
			Vfx.sun(level, t.add(0, 2, 0), 7F, 0xFFFFFF, 10);
			Vfx.ring(level, t.add(0, 0.3, 0), 1F, 16F, 0, 1F, ICE2, 16, true);
			Vfx.ring(level, t.add(0, 1.5, 0), 1F, 11F, 1.2F, 0, ICE, 14, false);
			Vfx.flake(level, t, 11F, ICE, 60);
			for (int i = 0; i < 22; i++) {   // 사방으로 터져 솟는 얼음 결정
				double a = rnd(0, Math.PI * 2), d = rnd(1.5, 8);
				Vec3 g = ground(level, t.add(Math.cos(a) * d, 0, Math.sin(a) * d));
				Vfx.beam(level, g, g.add(Math.cos(a) * rnd(0.8, 2.2), rnd(1.5, 4.5) * (1 - d / 12), Math.sin(a) * rnd(0.8, 2.2)), (float) rnd(0.4, 0.9), i % 3 == 0 ? ICE2 : ICE, 40 + level.getRandom().nextInt(20), Vfx.TAPER | Vfx.GROW | Vfx.DIAMOND);
			}
			for (LivingEntity e : around(t, 12)) {
				double d = e.position().distanceTo(t);
				Fx.hurt(level, caster, e, d < 6 ? 44 : 22); e.damageCooldownTime = 0;
				freeze(e, 90);
				Vec3 dir = e.position().subtract(t).multiply(1, 0, 1);
				dir = dir.lengthSqr() < 1e-3 ? fwd : dir.normalize();
				Fx.launch(e, dir.x * 0.9, 0.7, dir.z * 0.9);
				ElementEffects.strike(el, level, caster, e.position());
			}
			CombatFxNet.shake(level, t, 40, 1.6F);
			Fx.sound(level, t, SoundEvents.GENERIC_EXPLODE.value(), 2F, 1.1F);
			Fx.sound(level, t, SoundEvents.GLASS_BREAK, 2F, 0.5F);
		}
		if (age > HIT && age < HIT + 30 && age % 2 == 0) {   // 푸른 안개가 퍼짐
			double r = (age - HIT) * 0.45;
			for (int i = 0; i < 4; i++) {
				double a = rnd(0, Math.PI * 2);
				Vec3 p = t.add(Math.cos(a) * r, rnd(0.3, 2.5), Math.sin(a) * r);
				Fx.burst(level, ElementFx.dust(el, 2.5F), p, 3, 0.8, 0.02);
			}
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, t.x, t.y + 1.5, t.z, 10, r * 0.6, 1, r * 0.6, 0.05);
		}
		return age >= HIT + 34;
	}

	// ---------------- 사무라이: 무쌍 천참 — 시간이 멈춘 듯 어두워진 세상에서 적 사이를 일곱 번 스쳐 지나간 뒤, 칼을 거두는 순간 모든 것이 한꺼번에 베임 ----------------
	private final List<LivingEntity> marks = new ArrayList<>();
	private Vec3 home;
	private boolean musou() {
		int col = ElementFx.color(el), cut = com.elementalweapons.skill.Combo.edgeColor(col);
		float yaw0 = caster.getYRot();
		if (caster instanceof ServerPlayer sp) { sp.damageCooldownTime = 4; sp.resetFallDistance(); }
		if (age == 0) {
			home = caster.position();
			lastDash = home;
			CombatFxNet.night(level, target, 64, 70, 0x1A2450);
			Vfx.circle(level, target, 9F, cut, 80, false);
			for (LivingEntity e : foes(16)) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 60, 9, false, false));
			Fx.sound(level, caster.position(), SoundEvents.BEACON_POWER_SELECT, 1.5F, 0.5F);
		}
		if (age >= 6 && age <= 34 && (age - 6) % 4 == 0 && caster instanceof ServerPlayer sp) {
			int k = (age - 6) / 4;
			List<LivingEntity> fs = foes(16);
			LivingEntity tg = null;
			for (LivingEntity e : fs) if (!marks.contains(e)) { tg = e; break; }
			if (tg == null && !fs.isEmpty()) tg = fs.get(k % fs.size());
			Vec3 to;
			if (tg != null) {
				Vec3 d = tg.position().subtract(lastDash).multiply(1, 0, 1);
				d = d.lengthSqr() < 1e-3 ? fwd : d.normalize();
				to = tg.position().add(d.scale(2.0));
				if (!marks.contains(tg)) marks.add(tg);
			} else { double a = k * 2.2; to = target.add(Math.cos(a) * 6, 0, Math.sin(a) * 6); }
			Vec3 g = com.elementalweapons.boss.BossFx.groundNear(level, to.x, to.z, to.y, 6);
			if (g != null) to = g;
			Vec3 from = lastDash.add(0, 1.1, 0), dst = to.add(0, 1.1, 0);
			Vfx.beam(level, from, dst, 0.3F, 0xFFFFFF, 40 - k * 3, Vfx.DIAMOND);
			Vfx.beam(level, from, dst, 0.85F, cut, 30 - k * 2, Vfx.DIAMOND);
			float yaw = (float) Math.toDegrees(Math.atan2(-(dst.x - from.x), dst.z - from.z));
			Vfx.slash(level, dst.subtract(from).normalize().scale(-1.2).add(dst), yaw, (k % 2 == 0 ? 40 : -40), -80, 160, 1.8F, cut, 8, 0);
			sp.teleportTo(to.x, to.y, to.z);
			lastDash = to;
			Fx.burst(level, ElementFx.dust(el, 1.4F), dst, 10, 0.5, 0.08);
			Fx.sound(level, to, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.6F + k * 0.04F);
		}
		if (age == 40 && caster instanceof ServerPlayer sp && home != null) {
			sp.teleportTo(home.x, home.y, home.z);
			sp.setYRot(yaw0);
			Fx.sound(level, home, SoundEvents.ARMOR_EQUIP_IRON, 1.6F, 1.5F);   // 칼집에 넣는 '딸깍'
		}
		if (age == 46) {   // 한꺼번에 베임
			Vfx.slashCage(level, target.add(0, 1.5, 0), 9F, 26, 6, cut, 10);
			for (LivingEntity e : marks) if (e.isAlive()) Vfx.slashCage(level, e.position().add(0, e.getBbHeight() * 0.5, 0), 1.8F, 6, 3, cut, 8);
			Set<LivingEntity> hit = new HashSet<>(marks);
			hit.addAll(foes(11));
			for (LivingEntity e : hit) {
				if (!e.isAlive()) continue;
				Fx.hurt(level, caster, e, 42); e.damageCooldownTime = 0;
				Fx.launch(e, 0, 0.6, 0);
				ElementEffects.strike(el, level, caster, e.position());
			}
			Vfx.ring(level, target.add(0, 0.6, 0), 1, 18, 1F, 0, cut, 16, false);
			Vfx.ring(level, target, 1, 13, 0, 0.6F, col, 18, true);
			CombatFxNet.shake(level, target, 24, 1.3F);
			Fx.sound(level, target, SoundEvents.PLAYER_ATTACK_CRIT, 2F, 0.6F);
			Fx.sound(level, target, SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 1.3F);
		}
		return age >= 62;
	}

	private boolean lance() {
		if (caster instanceof ServerPlayer sp) { sp.damageCooldownTime = 4; sp.resetFallDistance(); }
		if (age == 0) {
			lastDash = caster.position();
			Vfx.circle(level, target, 7.5F, Vfx.CYAN, 90, false);
			SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 6, 85, false));
			Fx.sound(level, caster.position(), SoundEvents.TRIDENT_RIPTIDE_3.value(), 1.4F, 0.8F);
		}
		if (age >= 4 && age <= 50 && (age - 4) % 6 == 0 && caster instanceof ServerPlayer sp) {
			int k = (age - 4) / 6;
			List<LivingEntity> fs = foes(12);
			Vec3 to;
			LivingEntity tg = fs.isEmpty() ? null : fs.get(k % fs.size());
			if (tg != null) {
				Vec3 d = tg.position().subtract(lastDash).multiply(1, 0, 1);
				d = d.lengthSqr() < 1e-3 ? fwd : d.normalize();
				to = tg.position().add(d.scale(2.2));
			} else { double a = k * 2.4; to = target.add(Math.cos(a) * 6, 0, Math.sin(a) * 6); }
			Vec3 g = com.elementalweapons.boss.BossFx.groundNear(level, to.x, to.z, to.y, 6);
			if (g != null) to = g;
			Vec3 from = lastDash.add(0, 1.1, 0), dst = to.add(0, 1.1, 0);
			Vfx.beam(level, from, dst, 1.1F, Vfx.CYAN, 18, Vfx.DIAMOND | Vfx.GROW);
			Vfx.beam(level, from, dst, 0.45F, ElementFx.color(el), 16, Vfx.DIAMOND);
			for (LivingEntity e : fs) {
				Vec3 c = e.position().add(0, e.getBbHeight() * 0.5, 0);
				Vec3 ab = dst.subtract(from); double t = Math.max(0, Math.min(1, c.subtract(from).dot(ab) / Math.max(1e-6, ab.lengthSqr())));
				if (c.distanceTo(from.add(ab.scale(t))) < 1.8 || e == tg) { Fx.hurt(level, caster, e, 9); e.damageCooldownTime = 0; Fx.launch(e, 0, 0.35, 0); ElementEffects.strike(el, level, caster, e.position()); }
			}
			sp.teleportTo(to.x, to.y, to.z);
			lastDash = to;
			Fx.burst(level, ElementFx.dust(el, 1.6F), dst, 16, 0.6, 0.1);
			Fx.sound(level, to, SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.2F, 1.2F + k * 0.06F);
		}
		if (age == 58 && caster instanceof ServerPlayer sp) {
			sp.teleportTo(target.x, target.y + 9, target.z);
			Fx.sound(level, target, SoundEvents.BEACON_ACTIVATE, 1.8F, 1.4F);
		}
		if (age == 62) {
			Vfx.beam(level, target.add(0, 45, 0), target.add(0, -0.5, 0), 3.4F, Vfx.CYAN, 20, Vfx.GROW | Vfx.TAPER);
			Vfx.beam(level, target.add(0, 45, 0), target.add(0, -0.5, 0), 1.2F, ElementFx.color(el), 16, Vfx.GROW | Vfx.TAPER);
		}
		if (age == 66) {
			boom(target, 7.5, 45);
			Vfx.ring(level, target.add(0, 0.8, 0), 1, 16, 1F, 0, Vfx.CYAN, 16, false);
			Vfx.ring(level, target, 1, 12, 0, 0.8F, ElementFx.color(el), 18, true);
			Vfx.rocks(level, target, 5, 16, 40);
			for (LivingEntity e : foes(8)) Fx.launch(e, 0, 0.9, 0);
			if (caster instanceof ServerPlayer sp) sp.teleportTo(target.x, target.y, target.z);
		}
		return age >= 80;
	}

	// ---------------- 기사: 비전 분쇄 — 적을 조준한 뒤 거대한 빛의 검으로 내려쳐 수정 가시가 솟음 ----------------
	private boolean sword() {
		Vec3 h = target.subtract(caster.position()).multiply(1, 0, 1);
		h = h.lengthSqr() < 1e-4 ? fwd : h.normalize();
		float L = 24;
		if (age == 0) {
			SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 7, 70, false));
			for (LivingEntity e : foes(13)) Vfx.circle(level, e.position().add(0, e.getBbHeight() * 0.55, 0), 1.3F, Vfx.CYAN, 40, true);
			Vfx.circle(level, target.add(0, 1.2, 0), 2.4F, Vfx.CYAN, 40, true);
			Vfx.swing(level, target.subtract(h.scale(L * 0.75)).add(0, L * 0.66, 0), target, L, Vfx.CYAN, 60);
			Fx.sound(level, target, SoundEvents.BEACON_POWER_SELECT, 1.6F, 0.6F);
		}
		if (age == 24) {
			boom(target, 8, 50);
			for (LivingEntity e : foes(8)) Fx.launch(e, 0, 0.8, 0);
			// 수정 가시가 땅을 뚫고 사방으로 솟음
			for (int i = 0; i < 18; i++) {
				double a = rnd(0, Math.PI * 2), d = rnd(0.5, 6.5);
				Vec3 b = ground(level, target.add(Math.cos(a) * d, 0, Math.sin(a) * d)).add(0, -0.6, 0);
				Vec3 dir = new Vec3(Math.cos(a) * rnd(0.3, 0.9), 1, Math.sin(a) * rnd(0.3, 0.9)).normalize();
				Vfx.beam(level, b, b.add(dir.scale(rnd(3, 7.5))), (float) rnd(0.8, 1.6), Vfx.CYAN, 46, Vfx.GROW | Vfx.TAPER, i / 5);
			}
			// 하늘로 솟는 가는 빛줄기들
			for (int i = 0; i < 14; i++) {
				Vec3 b = randAround(target, 10);
				Vfx.beam(level, b, b.add(0, rnd(14, 24), 0), 0.18F, Vfx.CYAN, 22, Vfx.GROW, level.getRandom().nextInt(14));
			}
			Vfx.ring(level, target.add(0, 0.6, 0), 1, 14, 0.8F, 0, Vfx.CYAN, 14, false);
			Vfx.rocks(level, target, 4, 12, 36);
			for (LivingEntity e : foes(10)) ElementEffects.strike(el, level, caster, e.position());
			Fx.sound(level, target, SoundEvents.AMETHYST_BLOCK_BREAK, 2F, 0.5F);
			Fx.sound(level, target, SoundEvents.MACE_SMASH_GROUND_HEAVY, 2F, 0.7F);
		}
		if (age > 26 && age < 66 && age % 8 == 2) {   // 가시에 찔림
			hurt(target, 7, 7);
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, target.x, target.y + 1, target.z, 14, 4, 1.5, 4, 0.05);
		}
		return age >= 70;
	}

	// ---------------- 전사: 단죄의 대검 — 빛기둥과 함께 거대한 대검이 꽂히고 X자 참격, 바위가 튀고 황금 고리가 휩쓺 ----------------
	private final Set<Integer> wave2 = new HashSet<>();
	private boolean axe() {
		float yaw = yawOf(caster.position().subtract(target));
		if (age == 0) {
			SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 7, 95, false));
			main = spawn(SWORD, target.add(0, 60, 0));
			Vfx.beam(level, target.add(0, 70, 0), target.add(0, -1, 0), 4.2F, Vfx.GOLD, 22, 0);
			Fx.sound(level, target, SoundEvents.BEACON_ACTIVATE, 1.8F, 0.5F);
		}
		if (age <= 14) { float f = age / 14F; place(main, target.add(0, 60 * (1 - f * f) - 4 * f, 0), yaw); }
		if (age == 14) {
			boom(target, 8, 45);
			Vec3 r = right(), c = target.add(0, 2.6, 0);
			for (int k = -1; k <= 1; k += 2) {
				Vec3 d = r.scale(k).add(0, 0.85, 0).normalize().scale(7);
				Vfx.beam(level, c.subtract(d), c.add(d), 1.6F, Vfx.RED, 16, Vfx.DIAMOND | Vfx.GROW);
				Vfx.beam(level, c.subtract(d.scale(0.8)), c.add(d.scale(0.8)), 0.7F, Vfx.ORANGE, 16, Vfx.DIAMOND | Vfx.GROW, 1);
			}
			Vfx.rocks(level, target, 5, 16, 40);
			for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3; ElementEffects.strike(el, level, caster, ground(level, target.add(Math.cos(a) * 6, 0, Math.sin(a) * 6))); }
			Fx.sound(level, target, SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
		}
		// 황금 고리 두 번 휩쓸기
		if (age == 17) Vfx.ring(level, target.add(0, 1.3, 0), 1.5F, 22, 1.1F, 0, Vfx.GOLD, 18, false);
		if (age == 31) { Vfx.ring(level, target.add(0, 1.0, 0), 1.5F, 24, 0.8F, 0, Vfx.GOLD, 18, false); Fx.sound(level, target, SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.5F); }
		if (age == 17) Fx.sound(level, target, SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.6F);
		for (int w = 0; w < 2; w++) {
			int st = w == 0 ? 17 : 31;
			if (age > st && age <= st + 14) {
				double rr = 1.5 + 22 * (1 - Math.pow(1 - (age - st) / 18.0, 3));
				Set<Integer> once = w == 0 ? hitOnce : wave2;
				for (LivingEntity e : Fx.enemies(level, target, rr + 1)) if (e.position().distanceTo(target) > rr - 2.5 && once.add(e.getId())) { Fx.hurt(level, caster, e, w == 0 ? 14 : 10); e.push(0, 0.5, 0); }
			}
		}
		if (age > 14 && age < 80) {
			place(main, target.add(0, -4, 0), yaw);
			if (main != null) main.setPhase(Math.min(1, (age - 14) / 20F));
			if (age % 14 == 0) hurt(target, 6, 6);
		}
		if (age >= 80) place(main, target.add(0, -4 + (age - 80) * (age - 80) * 0.2, 0), yaw);
		return age >= 96;
	}

	// ---------------- 암살자: 천인참 — 어둠이 터진 뒤 검은 칼자국이 그물처럼 겹겹이 새겨짐 ----------------
	private boolean dagger() {
		if (age == 0) {
			Vfx.circle(level, target, 6.5F, Vfx.PURPLE, 70, false);
			Fx.sound(level, target, SoundEvents.ENDERMAN_TELEPORT, 1.5F, 0.5F);
		}
		if (age == 3) {   // 어둠 폭발
			Vec3 c = target.add(0, 1.2, 0);
			for (int i = 0; i < 20; i++) {
				Vec3 d = new Vec3(rnd(-1, 1), rnd(-0.2, 1), rnd(-1, 1));
				if (d.lengthSqr() < 0.05) continue;
				Vfx.beam(level, c, c.add(d.normalize().scale(rnd(4, 8))), (float) rnd(0.6, 1.2), Vfx.PURPLE, 12, Vfx.GROW | Vfx.TAPER | Vfx.DARK);
			}
			hurt(target, 4.5, 12);
			Fx.burst(level, Fx.dust(0xB33CFF, 2.5F), c, 40, 2.5, 0.2);
			Fx.sound(level, target, SoundEvents.WARDEN_SONIC_BOOM, 0.9F, 1.4F);
		}
		if (age >= 8 && age < 54 && age % 2 == 0) {   // 칼자국 그물
			for (int k = 0; k < 2; k++) {
				Vec3 c = target.add(rnd(-3, 3), rnd(0.6, 3.2), rnd(-3, 3));
				double yaw = rnd(0, Math.PI * 2), pit = rnd(-0.55, 0.55);
				Vec3 d = new Vec3(Math.cos(yaw) * Math.cos(pit), Math.sin(pit), Math.sin(yaw) * Math.cos(pit)).scale(rnd(8, 12));
				Vec3 a = c.subtract(d), b = c.add(d);
				Vfx.beam(level, a, b, (float) rnd(0.35, 0.6), Vfx.PURPLE, 30, Vfx.GROW | Vfx.DIAMOND | Vfx.DARK);
				for (LivingEntity e : foes(12)) if (segDist(e.position().add(0, e.getBbHeight() * 0.5, 0), a, b) < 1.4 && allow(e, 16)) Fx.hurt(level, caster, e, 3.5F);
			}
			if (age % 4 == 0) Fx.sound(level, target, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, (float) rnd(1.2, 1.8));
			if (age % 6 == 0) Fx.burst(level, Fx.dust(0x6A1AAA, 2F), target.add(0, 1.5, 0), 6, 3, 0.05);
		}
		if (age == 58) {
			boom(target, 8, 30);
			Vfx.ring(level, target.add(0, 0.2, 0), 1, 11, 0, 0.8F, Vfx.PURPLE, 16, true);
			Fx.burst(level, Fx.dust(0xB33CFF, 3F), target.add(0, 1.5, 0), 60, 4, 0.1);
			for (LivingEntity e : foes(8)) ElementEffects.strike(el, level, caster, e.position());
		}
		return age >= 70;
	}

	// ---------------- 궁수: 천궁 — 숲의 정령이 날개를 펴고, 거대한 초록 창살이 비스듬히 쏟아짐 ----------------
	private final List<Object[]> pending = new ArrayList<>();
	private boolean bow() {
		Vec3 r = right();
		if (age == 0) {
			SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 9, 90, false));
			Vec3 back = caster.position().add(0, 1.6, 0).subtract(fwd.scale(0.8));
			for (int sd = -1; sd <= 1; sd += 2) for (int k = 0; k < 6; k++) {
				double a = Math.toRadians(15 + k * 17);
				Vec3 tip = back.add(r.scale(sd * Math.cos(a) * (5.5 + k * 0.5))).add(0, Math.sin(a) * (4.5 + k * 0.4), 0).subtract(fwd.scale(1.2));
				Vfx.beam(level, back, tip, 0.8F - k * 0.06F, 0x2FAA48, 60, Vfx.GROW | Vfx.TAPER, k * 2);
			}
			for (LivingEntity e : foes(13)) Vfx.circle(level, e.position().add(0, e.getBbHeight() * 0.55, 0), 1.4F, Vfx.GREEN, 70, true);
			Vfx.circle(level, target, 7, Vfx.GREEN, 85, false);
			Fx.sound(level, caster.position(), SoundEvents.AZALEA_LEAVES_PLACE, 2F, 0.5F);
		}
		if (age >= 10 && age < 70 && age % 2 == 0) {
			Vec3 p = foeOrRandom(9).add(rnd(-1.2, 1.2), 0, rnd(-1.2, 1.2));
			Vec3 from = p.subtract(fwd.scale(rnd(9, 14))).add(r.scale(rnd(-5, 5))).add(0, rnd(22, 30), 0);
			Vfx.beam(level, from, p, (float) rnd(0.9, 1.3), Vfx.GREEN, 14, Vfx.GROW | Vfx.TAPER);
			pending.add(new Object[]{age + 3, p});
			if (age % 6 == 0) Fx.sound(level, p, SoundEvents.ARROW_SHOOT, 1.4F, 0.6F);
		}
		for (var it = pending.iterator(); it.hasNext(); ) {
			Object[] o = it.next();
			if ((int) o[0] != age) continue;
			Vec3 p = (Vec3) o[1];
			hurt(p, 1.8, 7);
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, p.x, p.y + 0.4, p.z, 8, 0.6, 0.3, 0.6, 0.1);
			if (level.getRandom().nextInt(3) == 0) ElementEffects.strike(el, level, caster, p);
			it.remove();
		}
		if (age == 74) {
			Vfx.beam(level, target.subtract(fwd.scale(16)).add(0, 42, 0), target, 2.6F, Vfx.GREEN, 20, Vfx.GROW | Vfx.TAPER);
			Fx.sound(level, target, SoundEvents.TRIDENT_THROW.value(), 2F, 0.5F);
		}
		if (age == 78) { boom(target, 7, 40); Vfx.ring(level, target, 1, 9, 0, 0.9F, Vfx.GREEN, 16, true); Vfx.rocks(level, target, 3, 10, 30); }
		return age >= 92;
	}

	// ---------------- 사신: 명계의 대낫 ----------------
	private boolean reaper() {
		if (age == 0) { main = spawn(REAPER, target.add(0, -44, 0)); SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 9, 125, false)); baseYaw = yawOf(caster.position().subtract(target)); }
		float y = age < 25 ? -44 + 44 * ease(age / 25F) : age > 100 ? -44 * ease((age - 100) / 25F) : 0;
		float yaw = baseYaw;
		if (age >= 35 && age < 55) yaw = baseYaw + (age - 35) / 20F * 360;
		if (age >= 70 && age < 90) yaw = baseYaw - (age - 70) / 20F * 360;
		place(main, target.add(0, y, 0), yaw);
		if (main != null) main.setPhase(age < 35 ? ease((age - 20) / 15F) : 1);
		if ((age >= 35 && age < 55) || (age >= 70 && age < 90)) {
			double ang = Math.toRadians(yaw) + Math.PI;
			for (int k = 0; k < 5; k++) Fx.burst(level, ElementFx.dust(el, 1.8F), target.add(Math.cos(ang) * (8 + k * 2.5), 3, Math.sin(ang) * (8 + k * 2.5)), 2, 0.4, 0.02);
			if (age == 45 || age == 80) { boom(target, 16, 30); for (LivingEntity e : foes(12)) ElementEffects.strike(el, level, caster, e.position()); Fx.sound(level, target, SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.4F); }
		}
		return age >= 128;
	}

	// ---------------- 서포터: 벚꽃 성역 — 분홍 빛기둥이 내려앉고 거대한 벚나무가 자라 꽃잎을 흩뿌리며 치유 ----------------
	private Vec3 stand;
	private boolean goddess() {
		if (age == 0) {
			stand = ground(level, caster.position().add(fwd.scale(14)));
			Vfx.beam(level, stand.add(0, 60, 0), stand.add(0, -1, 0), 3.2F, Vfx.PINK, 24, 0);
			Vfx.circle(level, stand, 7, Vfx.PINK, 175, false);
			SpellManager.add(new MagicCircle(level, caster, el, caster.position().add(0, 0.1, 0), 13, 175, false));
			Fx.sound(level, stand, SoundEvents.AMETHYST_BLOCK_RESONATE, 2F, 0.6F);
		}
		if (age == 8) { Vfx.tree(level, stand, 15, level.getRandom().nextInt(100000), 172); Fx.sound(level, stand, SoundEvents.CHERRY_LEAVES_PLACE, 2F, 0.5F); }
		if (age > 30 && age < 170 && age % 2 == 0)
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES, stand.x, stand.y + 12, stand.z, 14, 7, 3, 7, 0.02);
		if (age == 30) ElementEffects.supportAura(el, level, caster);
		if (age >= 40 && age <= 165 && age % 10 == 0) {
			Vec3 c = caster.position();
			for (Player p : level.getEntitiesOfClass(Player.class, caster.getBoundingBox().inflate(14))) Fx.supportHeal(caster, p, 0.05F);
			hurt(stand, 14, 6);
			if (age % 30 == 0) Vfx.ring(level, stand.add(0, 0.2, 0), 1, 14, 0, 0.7F, Vfx.PINK, 22, true);
			if (age % 20 == 0) { var f = Fx.enemies(level, stand, 14); if (!f.isEmpty()) ElementEffects.strike(el, level, caster, f.get(level.getRandom().nextInt(f.size())).position()); }
			level.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, c.x, c.y + 2, c.z, 2, 0.6, 0.4, 0.6, 0);
		}
		return age >= 180;
	}

	// ---------------- 마법사: 염제 / 뇌신 ----------------
	private boolean titan() {
		float yaw = yawOf(caster.position().subtract(target));
		Vec3 base = target.add(target.subtract(caster.position()).multiply(1, 0, 1).normalize().scale(12));
		if (age == 0) { main = spawn(TITAN, base.add(0, -40, 0)); SpellManager.add(new MagicCircle(level, caster, el, base.add(0, 0.1, 0), 10, 140, false)); }
		float y = age < 25 ? -40 + 40 * ease(age / 25F) : age > 130 ? -40 * ease((age - 130) / 10F) : 0;
		place(main, base.add(0, y, 0), yaw);
		if (main != null) main.setPhase(age < 112 ? 0.5F : Math.min(1, 0.5F + (age - 112) / 16F * 0.5F));
		int k = (age - 30) / 16;
		if (age >= 30 && age < 110 && (age - 30) % 16 == 0) { strike(main, k & 1); diveTo[k % 12] = foeOrRandom(14); }
		if (age >= 42 && age < 122 && (age - 42) % 16 == 0) {
			Vec3 p = diveTo[((age - 42) / 16) % 12];
			if (p != null) {
				if (el == Element.ELECTRIC) { for (int i = 0; i < 3; i++) ElectricStormSpell.bolt(level, caster, randAround(p, 2.5), 12F); }
				else { FireStormSpell.blast(level, caster, p); hurt(p, 4, 15); }
				Fx.sound(level, p, SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.8F);
			}
		}
		if (age == 128) {
			for (int i = 0; i < 10; i++) {
				Vec3 p = randAround(target, 10);
				if (el == Element.ELECTRIC) ElectricStormSpell.bolt(level, caster, p, 14F); else FireStormSpell.blast(level, caster, p);
			}
			boom(target, 10, 40);
		}
		return age >= 140;
	}

	// ---------------- 마법사(물): 리바이어던 ----------------
	private boolean leviathan() {
		float yaw = yawOf(caster.position().subtract(target));
		if (age == 0) { main = spawn(LEVIATHAN, target.add(0, -45, 0)); SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 10, 120, false)); }
		if (main == null) return true;
		if (age < 25) { place(main, target.add(0, -45 + 57 * ease(age / 25F), 0), yaw); main.setPitch(-70); if (age % 3 == 0) WaterOrbSpell.splash(level, caster, target, 0F, 2.5); }
		else if (age < 92) {
			place(main, target.add(Math.sin(age * 0.05) * 2, 12 + Math.sin(age * 0.1) * 1.2, 0), yaw); main.setPitch(-70 + (float) Math.sin(age * 0.08) * 8);
			if ((age - 25) % 20 == 0) {
				strike(main, 0);
				Fx.sound(level, main.position(), SoundEvents.ELDER_GUARDIAN_CURSE, 1.4F, 0.6F);
				for (LivingEntity e : foes(14)) WaterOrbSpell.splash(level, caster, e.position(), 12F, 3.5);
				for (int i = 0; i < 4; i++) WaterOrbSpell.splash(level, caster, randAround(target, 10), 6F, 3);
			}
		} else if (age < 108) {
			float f = (age - 92) / 16F;
			main.setPitch(-70 + 140 * ease(f));
			place(main, target.add(0, 12 + 12 * Mth.sin(f * Mth.PI) - 26 * f * f, 0), yaw);
		} else if (age == 108) {
			boom(target, 10, 40);
			for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; WaterOrbSpell.splash(level, caster, target.add(Math.cos(a) * 6, 0, Math.sin(a) * 6), 8F, 3.5); }
			main.discard(); vis.remove(main); main = null;
		}
		return age >= 112;
	}

	// ---------------- 마법사(풀): 세계수 ----------------
	private boolean tree() {
		if (age == 0) { main = spawn(TREE, target); SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 12, 170, false)); }
		place(main, target, yawOf(fwd));
		if (main != null) main.setPhase(age < 40 ? ease(age / 40F) : age > 150 ? 1 - ease((age - 150) / 20F) : 1);
		if (age < 40 && age % 4 == 0) Fx.burst(level, ElementFx.dust(el, 1.4F), target.add(0, 0.5, 0), 20, 4, 0.1);
		if (age >= 40 && age <= 150 && age % 15 == 0) {
			for (LivingEntity e : foes(12)) {
				Fx.hurt(level, caster, e, 7);
				e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 3));
				Fx.line(level, ElementFx.particle(el), target.add(0, 0.3, 0), e.position().add(0, 0.3, 0), 0.6);
			}
			for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(target, target).inflate(12))) Fx.supportHeal(caster, p, 0.03F);
			var f = foes(12);
			if (!f.isEmpty()) ElementEffects.strike(el, level, caster, f.get(0).position());
		}
		if (age == 150) { boom(target, 12, 35); Fx.burst(level, ElementFx.dust(el, 2F), target.add(0, 12, 0), 120, 8, 0.1); }
		return age >= 170;
	}

	// ---------------- 마법사(바람): 폭풍의 대붕 ----------------
	// ---------------- 파괴자(망치): 천붕 폭격 — 붉은 마법진 위로 불기둥이 연달아 떨어져 폭발하고, 마지막에 거대 망치가 내리침 ----------------
	private final List<GrandVisual> rings = new ArrayList<>();
	private boolean hammer() {
		if (age == 0) {
			Vfx.circle(level, target, 11, Vfx.RED, 140, false);
			Vfx.ring(level, target, 7, 7, 0, 0.35F, Vfx.RED, 140, true);
			Vfx.ring(level, target, 14.5F, 14.5F, 0, 0.45F, Vfx.RED, 140, true);
			Fx.sound(level, target, SoundEvents.WARDEN_SONIC_CHARGE, 1.5F, 0.5F);
		}
		// 불기둥 폭격 5발
		if (age >= 8 && age <= 56 && (age - 8) % 12 == 0) {
			Vec3 p = age == 8 ? target : foeOrRandom(11);
			Vfx.beam(level, p.add(0, 55, 0), p.add(0, -0.5, 0), 3.6F, Vfx.ORANGE, 16, Vfx.GROW);
			Vfx.beam(level, p.add(0, 55, 0), p.add(0, -0.5, 0), 1.4F, 0xFFE08A, 12, Vfx.GROW);
			pending.add(new Object[]{age + 3, p});
			Fx.sound(level, p, SoundEvents.FIRECHARGE_USE, 2F, 0.5F);
		}
		for (var it = pending.iterator(); it.hasNext(); ) {
			Object[] o = it.next();
			if ((int) o[0] != age) continue;
			Vec3 p = (Vec3) o[1];
			boom(p, 4.5, 16);
			smoke(p, 30, 1.8);
			Vfx.rocks(level, p, 3, 8, 30);
			Vfx.ring(level, p, 0.5F, 6, 0, 0.8F, Vfx.ORANGE, 14, true);
			it.remove();
		}
		if (age >= 50) {
			if (age == 80) { smoke(target, 60, 4); Vfx.rocks(level, target, 6, 18, 40); Vfx.beam(level, target.add(0, 50, 0), target, 5F, Vfx.ORANGE, 14, 0); }
			return hammerFinale(age - 50);
		}
		return false;
	}
	private boolean hammerFinale(int age) {
		float yaw = yawOf(caster.position().subtract(target));
		if (age == 0) {
			SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 9, 90, false));
			SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 34, 0), 7, 30, true));
			main = spawn(GIANT_HAMMER, target.add(0, 60, 0));
			Fx.sound(level, target, SoundEvents.WARDEN_SONIC_CHARGE, 1.5F, 0.5F);
		}
		// 0~22: 하늘에서 천천히 들어 올려졌다가 → 22~30: 가속하며 떨어짐
		if (age <= 30) {
			double y = age < 22 ? 60 - 18 * ease(age / 22F) : 42 * (1 - Math.pow((age - 22) / 8.0, 2));
			place(main, target.add(0, Math.max(0, y), 0), yaw);
			if (main != null) main.setPhase(age < 30 ? 0.1F : 0.35F);
			if (age > 22) Fx.burst(level, ElementFx.particle(el), target.add(0, Math.max(0, y) + 6, 0), 10, 2.5, 0.2);
		}
		if (age == 30) {
			boom(target, 11, 60);
			for (LivingEntity e : foes(11)) { Vec3 d = e.position().subtract(target).multiply(1, 0, 1); if (d.lengthSqr() > 0.01) d = d.normalize(); Fx.launch(e, d.x * 1.2, 1.1, d.z * 1.2); }
			for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6; ElementEffects.strike(el, level, caster, ground(level, target.add(Math.cos(a) * 7, 0, Math.sin(a) * 7))); }
			Fx.sound(level, target, SoundEvents.MACE_SMASH_GROUND_HEAVY, 2F, 0.4F);
			Fx.sound(level, target, SoundEvents.GENERIC_EXPLODE.value(), 2F, 0.5F);
		}
		// 충격파 세 겹이 차례로 퍼짐
		for (int k = 0; k < 3; k++) {
			int st = 30 + k * 7;
			if (age == st) { GrandVisual g = spawn(SHOCK_V, target.add(0, 0.05, 0)); if (g != null) { g.setPitch(2.2F + k * 1.8F); rings.add(g); } }
			if (age >= st && age < st + 24 && k < rings.size() && rings.get(k) != null) {
				rings.get(k).setPhase((age - st) / 24F);
				if (age == st + 4) { double r = 5 + k * 3.5; for (LivingEntity e : foes(r + 1.5)) if (e.distanceToSqr(target) > (r - 2.5) * (r - 2.5)) { hurtOne(e, 18); Fx.launch(e, 0, 0.5, 0); } }
			}
		}
		// 꽂힌 망치가 부르르 떨다가 땅속으로 가라앉음
		if (age > 30 && main != null) {
			main.setPhase(Math.min(1, 0.35F + (age - 30) / 50F));
			if (age > 70) place(main, target.add(0, -(age - 70) * 0.9, 0), yaw);
		}
		if (age == 92) { for (GrandVisual g : rings) if (g != null) g.discard(); }
		return age >= 95;
	}
	private void hurtOne(LivingEntity e, float dmg) { Fx.hurt(level, caster, e, dmg); }

	// ---------------- 마법사(전기): 천뢰의 심판 — 하늘의 마법진에서 벼락이 소용돌이치며 조여 오다 거대한 뇌주가 내리꽂힘 ----------------
	private boolean thunder() {
		if (age == 0) {
			SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 22, 0), 13, 100, true));
			SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 11, 100, false));
			Fx.sound(level, target, SoundEvents.TRIDENT_THUNDER.value(), 2F, 0.5F);
		}
		// 10~67: 바깥에서 안쪽으로 나선을 그리며 벼락 20발
		if (age >= 10 && age < 70 && (age - 10) % 3 == 0) {
			int i = (age - 10) / 3;
			double a = i * 0.95, r = 12 - i * 0.55;
			Vec3 p = ground(level, target.add(Math.cos(a) * r, 0, Math.sin(a) * r));
			ElectricStormSpell.bolt(level, caster, p, 10F);
		}
		// 70: 가운데에 거대한 뇌주
		if (age == 70) {
			Fx.sound(level, target, SoundEvents.LIGHTNING_BOLT_THUNDER, 2F, 0.6F);
		}
		if (age >= 70 && age < 90) {   // 하늘에서 땅까지 굵은 뇌주
			double w = age < 86 ? 1.6 : (90 - age) * 0.4;
			for (int k = 0; k < 6; k++) {
				double a = age * 0.7 + k * Math.PI / 3;
				Vec3 off = new Vec3(Math.cos(a) * w, 0, Math.sin(a) * w);
				Fx.line(level, ElementFx.dust(el, 2.4F), target.add(off).add(0, 22, 0), target.add(off), 0.7);
			}
			Fx.line(level, Fx.dust(0xFFFFFF, 2.6F), target.add(0, 22, 0), target, 0.5);
			if (age % 3 == 0) ElectricStormSpell.bolt(level, caster, randAround(target, 2), 0F);
		}
		if (age == 74) {
			boom(target, 10, 50);
			for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6; ElectricStormSpell.bolt(level, caster, ground(level, target.add(Math.cos(a) * 8, 0, Math.sin(a) * 8)), 12F); }
			for (LivingEntity e : foes(10)) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 80, 3));
		}
		if (age >= 74 && age < 90 && age % 4 == 2) for (LivingEntity e : foes(4)) hurtOne(e, 8);
		return age >= 94;
	}

	private boolean roc() {
		if (age == 0) { main = spawn(ROC, target.add(20, 24, 0)); SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 12, 140, false)); }
		double a = age * 0.09;
		Vec3 pos = target.add(Math.cos(a) * 20, 24 + Math.sin(age * 0.2) * 2, Math.sin(a) * 20);
		Vec3 vel = new Vec3(-Math.sin(a), 0, Math.cos(a));
		place(main, pos, yawOf(vel));
		if (main != null) main.setPitch(8);
		if (age >= 20 && age < 112 && (age - 20) % 18 == 0) {
			strike(main, 0);
			Vec3 p = foeOrRandom(14);
			Fx.line(level, ElementFx.particle(el), pos, p, 0.8);
			GaleSpell.gust(level, caster, p);
			hurt(p, 4, 12);
		}
		if (age >= 112 && age < 135) {
			for (LivingEntity e : foes(14)) {
				Vec3 d = target.subtract(e.position());
				e.setDeltaMovement(e.getDeltaMovement().add(d.normalize().scale(0.25)).add(0, 0.12, 0));
				e.needsSync = true;
				if (age % 5 == 0) Fx.hurt(level, caster, e, 4);
			}
			for (int i = 0; i < 6; i++) { double t2 = age * 0.5 + i; double rr = 2 + i * 1.4; Fx.at(level, ElementFx.dust(el, 1.5F), target.add(Math.cos(t2) * rr, i * 2.2, Math.sin(t2) * rr)); }
		}
		if (age == 135) boom(target, 10, 30);
		return age >= 140;
	}

	// ---------------- 마법사(어둠): 심연의 문 ----------------
	private boolean abyss() {
		float yaw = yawOf(caster.position().subtract(target));
		Vec3 pos = target.add(0, 14, 0);
		if (age == 0) { main = spawn(ABYSS, pos); SpellManager.add(new MagicCircle(level, caster, el, target.add(0, 0.1, 0), 10, 140, false)); Fx.sound(level, pos, SoundEvents.WITHER_SPAWN, 1F, 0.6F); }
		place(main, pos, yaw);
		if (main != null) main.setPhase(Math.min(1, age / 40F));
		int k = (age - 40) / 18;
		if (age >= 40 && age < 112 && (age - 40) % 18 == 0) { strike(main, k & 1); diveTo[k % 12] = foeOrRandom(12); }
		if (age >= 52 && age < 124 && (age - 52) % 18 == 0) {
			Vec3 p = diveTo[((age - 52) / 18) % 12];
			if (p != null) { DarkSwarmSpell.burst(level, caster, p); hurt(p, 4, 16); Fx.sound(level, p, SoundEvents.WARDEN_SONIC_BOOM, 0.8F, 0.6F); }
		}
		if (age >= 118 && age < 130) for (LivingEntity e : foes(12)) { Vec3 d = target.subtract(e.position()); e.setDeltaMovement(d.normalize().scale(0.4)); e.needsSync = true; }
		if (age == 130) { boom(target, 10, 40); for (LivingEntity e : foes(10)) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1)); }
		return age >= 140;
	}
}
