package com.elementalweapons.skill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.ElementalBoss;
import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.PlayerClass;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Spell;
import com.elementalweapons.spell.SpellManager;
import com.elementalweapons.spell.Vfx;

/**
 * 공간술사 (속성이 없는 레전더리 직업).
 *  좌클릭: 멀리 있는 자리를 바로 베는 공간 절단, 세 번째는 십자로 갈라짐
 *  우클릭: 공간 붕괴 / Z: 점멸 / X: 거울 차원 / C: 특이점 / Shift+우클릭: 차원 붕괴
 *  V: 위성 큐브 · 만화경.  패시브 「굴절」: 8초마다 한 번, 맞을 공격을 다른 공간으로 흘려 되돌려줌
 * 모양은 client/fx/SpaceFx.
 */
public final class SpaceArts {
	private SpaceArts() {}

	// 연출 번호 (CombatFxNet.Vfx.kind)
	public static final int CUT = 80, CUBE = 81, BLINK = 82, MIRROR = 83, HOLE = 84, PORTAL = 85, SATELLITE = 86, COLLAPSE = 87, REFRACT = 88, SHATTER = 89;
	public static final int VIOLET = 0x9A6CFF, CYAN = 0x8FE4FF, INDIGO = 0x4A34C8, WHITE = 0xF0ECFF;
	public static final int REFRACT_CD = 160, MIRROR_TIME = 200;
	/** 공간 붕괴: 가두는 때 · 터지는 때 · 틀의 반 크기 / 특이점: 끌어당기는 동안 · 반지름 */
	public static final int LOCK = 8, CRUSH = 22, PULL = 64; public static final float CAGE = 3.6F, HOLE_R = 9;
	/** 궁극기: 길이, 갇히는 때, 멈추는 때, 깨지는 때, 반지름 */
	public static final int DIM = 170, SEAL = 18, HUSH = 96, BREAK = 112, R = 13;

	private static final class St { long refract, mirror, sat; }
	private static final Map<UUID, St> ST = new HashMap<>();
	private static St st(Player p) { return ST.computeIfAbsent(p.getUUID(), k -> new St()); }
	public static void forget(UUID id) { ST.remove(id); }
	private static boolean lord(Player p) { return ModGrowth.get(p).playerClass() == PlayerClass.SPATIALIST; }
	public static boolean holds(LivingEntity p) { return p.getMainHandItem().getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.TESSERACT; }
	public static boolean mirrored(Player p) { St s = ST.get(p.getUUID()); return s != null && s.mirror > p.level().getGameTime(); }
	public static boolean satellites(Player p) { St s = ST.get(p.getUUID()); return s != null && s.sat > p.level().getGameTime(); }

	private static void tell(ServerPlayer p, St s) {
		long now = p.level().getGameTime();
		if (ServerPlayNetworking.canSend(p, SkillNet.Space.TYPE)) ServerPlayNetworking.send(p, new SkillNet.Space((int) Math.max(0, s.refract - now), (int) Math.max(0, s.mirror - now)));
	}

	// ================================================================ 패시브: 굴절
	/** 맞기 직전. 흘려보냈으면 true (피해 없음) */
	public static boolean refract(ServerPlayer p, Entity by, float amount) {
		if (amount <= 0 || !(by instanceof LivingEntity foe) || foe == p || !lord(p) || p.getInvulnerableTime() > 10) return false;
		St s = st(p); ServerLevel l = (ServerLevel) p.level(); long now = l.getGameTime();
		if (s.refract > now) return false;
		s.refract = now + REFRACT_CD; tell(p, s);
		Vec3 c = p.position().add(0, p.getBbHeight() * .55, 0), d = mid(foe).subtract(c); d = d.lengthSqr() < 1e-4 ? p.getLookAngle() : d.normalize();
		send(l, REFRACT, c.add(d.scale(1.1)), d, 1.5F, CYAN, 18, 0);
		send(l, PORTAL, mid(foe).add(d.scale(1.6)), d.scale(-1), 1.3F, VIOLET, 20, 0);   // 등 뒤에 문이 열리고 그 공격이 튀어나옴
		Fx.sound(l, c, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 1.4F); Fx.sound(l, c, SoundEvents.PLAYER_TELEPORT, .6F, 1.7F);
		if (foe instanceof Player) return true;
		float back = Math.min(60, 4 + amount * 2.5F);
		Skills.run(l, p, a -> { if (a < 4) return false; if (foe.isAlive()) { Fx.hurt(l, p, foe, back); cut(l, mid(foe), p.getYRot(), 0, 35, 2.2F, 0); Fx.sound(l, foe.position(), SoundEvents.GLASS_BREAK, 1F, 1.2F); } return true; });
		return true;
	}

	// ================================================================ 도움
	private static void send(ServerLevel l, int kind, Vec3 a, Vec3 b, float size, int color, int life, int flags) { send(l, kind, a, b, size, color, life, flags, 0); }
	private static void send(ServerLevel l, int kind, Vec3 a, Vec3 b, float size, int color, int life, int flags, int delay) {
		CombatFxNet.vfx(l, new CombatFxNet.Vfx(kind, (float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z, size, color, life, flags, delay));
	}
	private static List<LivingEntity> foes(ServerLevel l, Player p, Vec3 c, double r) { List<LivingEntity> f = new ArrayList<>(Fx.enemies(l, c, r)); f.remove(p); return f; }
	private static Vec3 mid(LivingEntity e) { return e.position().add(0, e.getBbHeight() * .55, 0); }
	private static void hit(ServerLevel l, Player p, LivingEntity e, float dmg) { Fx.hurt(l, p, e, dmg); }
	private static void slow(LivingEntity e, int t, int k) { e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t, k, false, false)); }
	private static void away(LivingEntity e, Vec3 c, double out, double up) { if (e instanceof ElementalBoss) return; Vec3 d = e.position().subtract(c).multiply(1, 0, 1); d = d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize(); Fx.launch(e, d.x * out, up, d.z * out); }
	/** c로 끌어당김 (보스는 안 끌림) */
	private static void pull(LivingEntity e, Vec3 c, double k, double max) { if (e instanceof ElementalBoss) return; Vec3 d = c.subtract(mid(e)); double q = d.length(); if (q < .4) { Fx.launch(e, 0, .04, 0); return; } d = d.scale(Math.min(max, q * k) / q); Fx.launch(e, d.x, d.y + .06, d.z); }
	private static float yaw(Vec3 d) { return (float) Math.toDegrees(Math.atan2(-d.x, d.z)); }
	private static Vec3 ground(ServerLevel l, Vec3 v) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(Mth.floor(v.x), Mth.floor(v.y) + 2, Mth.floor(v.z));
		for (int i = 0; i < 24; i++) { if (!l.getBlockState(m).getCollisionShape(l, m).isEmpty() && l.getBlockState(m.above()).getCollisionShape(l, m.above()).isEmpty()) return new Vec3(v.x, m.getY() + 1, v.z); m.move(0, -1, 0); }
		return v;
	}
	private static Vec3 aim(ServerLevel l, ServerPlayer p, double range) { Vec3 end = Fx.lookPoint(p, range); var f = foes(l, p, end, 4); return ground(l, f.isEmpty() ? end : f.get(0).position()); }
	/** 공간이 갈라진 자국. 바라보는 방향에 수직인 면에서 roll만큼 기울어짐 */
	private static void cut(ServerLevel l, Vec3 c, float yaw, float pitch, float roll, float len, int delay) { send(l, CUT, c, new Vec3(yaw, pitch, roll), len, VIOLET, 15, 0, delay); }
	/** 바라보는 쪽에서 가장 가까운 적 */
	private static LivingEntity seen(ServerLevel l, ServerPlayer p, double range) {
		Vec3 eye = p.getEyePosition(), d = p.getLookAngle(); LivingEntity best = null; double bd = 1e9;
		for (LivingEntity e : foes(l, p, eye.add(d.scale(range / 2)), range / 2 + 2)) {
			Vec3 v = mid(e).subtract(eye); double q = v.dot(d), off = v.subtract(d.scale(q)).length() - e.getBbWidth() * .5;
			if (q < 0 || q > range + 1 || off > 1.1 + q * .12 || !p.hasLineOfSight(e)) continue;
			double w = q + off * 4; if (w < bd) { bd = w; best = e; }
		}
		return best;
	}

	// ================================================================ 좌클릭: 공간 절단
	static void basic(ServerLevel l, ServerPlayer p, int step, float m, boolean fin) {
		Vec3 d = p.getLookAngle(), eye = p.getEyePosition(); LivingEntity t = seen(l, p, 10);
		Vec3 at = t != null ? mid(t) : eye.add(d.scale(Math.min(5.5, Math.max(1.5, p.pick(5.5, 0, false).getLocation().distanceTo(eye) - .3))));
		float roll = fin ? 45 : step == 1 ? 24 : -32, len = fin ? 4.4F : 3.2F;
		cut(l, at, p.getYRot(), p.getXRot(), roll, len, 0); if (fin) { cut(l, at, p.getYRot(), p.getXRot(), -45, len, 1); send(l, SHATTER, at, new Vec3(0, 0, 0), 2.4F, CYAN, 20, 14, 2); }
		Set<LivingEntity> got = new HashSet<>(foes(l, p, at, fin ? 3.1 : 2.2)); got.addAll(foes(l, p, eye.add(d.scale(1.6)), 1.7));   // 코앞의 적도 놓치지 않음
		for (LivingEntity e : got) { hit(l, p, e, (fin ? 7F : 3.3F) * m); if (fin) away(e, p.position(), .35, .25); }
		Fx.sound(l, at, SoundEvents.PLAYER_ATTACK_SWEEP, .9F, fin ? 1.1F : 1.5F); Fx.sound(l, at, SoundEvents.AMETHYST_BLOCK_HIT, 1.2F, fin ? .7F : 1.1F + step * .15F);
		if (fin) { Fx.sound(l, at, SoundEvents.GLASS_BREAK, .8F, 1.3F); CombatFxNet.shake(l, at, 5, .28F); }
		if (mirrored(p)) reflect(l, p, at, d, m, fin);
	}
	/** 거울 차원: 벤 자리 뒤에서 문이 열리고 같은 공격이 한 번 더 */
	private static void reflect(ServerLevel l, ServerPlayer p, Vec3 at, Vec3 d, float m, boolean fin) {
		for (int s = -1; s <= (fin ? 1 : -1); s += 2) {
			double a = Math.toRadians(140 * s * (fin ? 1 : l.getRandom().nextBoolean() ? 1 : -1)); Vec3 q = new Vec3(d.x * Math.cos(a) - d.z * Math.sin(a), .25, d.x * Math.sin(a) + d.z * Math.cos(a)).normalize();
			send(l, PORTAL, at.add(q.scale(2.9)), q.scale(-1), 1.25F, CYAN, 16, 0); cut(l, at, yaw(q), 0, s * 30, fin ? 4 : 3, 5);
		}
		Skills.run(l, p, a -> { if (a < 5) return false; for (LivingEntity e : foes(l, p, at, 2.8)) hit(l, p, e, (fin ? 6F : 2.6F) * m); Fx.sound(l, at, SoundEvents.AMETHYST_BLOCK_HIT, 1F, 1.7F); return true; });
	}

	// ================================================================ 우클릭: 공간 붕괴
	public static void crush(ServerLevel l, ServerPlayer p, float m) {
		LivingEntity t = seen(l, p, 18); Vec3 c = (t != null ? t.position() : aim(l, p, 14)).add(0, 1.6, 0);
		send(l, CUBE, c, new Vec3(p.getYRot(), 0, 0), CAGE, VIOLET, CRUSH + 16, 0);
		Fx.sound(l, c, SoundEvents.BEACON_POWER_SELECT, 1F, 1.6F);
		Skills.run(l, p, a -> {
			if (a == LOCK) { for (LivingEntity e : foes(l, p, c, CAGE + .6)) { hit(l, p, e, 4 * m); slow(e, 30, 6); } Fx.sound(l, c, SoundEvents.IRON_TRAPDOOR_CLOSE, 1.2F, .6F); }
			if (a > LOCK && a < CRUSH) for (LivingEntity e : foes(l, p, c, CAGE + 1)) pull(e, c, .3, .5);
			if (a < CRUSH) return false;
			for (LivingEntity e : foes(l, p, c, CAGE + 1)) { hit(l, p, e, 19 * m); away(e, c, .3, .35); }
			Fx.sound(l, c, SoundEvents.GLASS_BREAK, 1.6F, .6F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1F, 1.5F); CombatFxNet.shake(l, c, 8, .6F);
			return true;
		});
	}

	// ================================================================ Z · X · C
	static boolean skill(ServerLevel l, ServerPlayer p, int slot, float m) { return switch (slot) { case 0 -> blink(l, p, m); case 1 -> mirror(l, p); default -> singularity(l, p, m); }; }

	/** 점멸: 바라보는 곳으로 순간이동. 지나온 길이 한꺼번에 베임 */
	private static boolean blink(ServerLevel l, ServerPlayer p, float m) {
		if (p.isPassenger()) { p.sendOverlayMessage(Component.literal("탄 채로는 점멸할 수 없습니다").withStyle(ChatFormatting.GRAY)); return false; }
		Vec3 from = p.position(), d = p.getLookAngle(), to = land(l, p, d, 18);
		if (to == null) to = land(l, p, Fx.flatLook(p).add(0, .12, 0).normalize(), 18);   // 땅을 보고 있으면 앞으로
		if (to == null) { p.sendOverlayMessage(Component.literal("앞이 막혀 있습니다").withStyle(ChatFormatting.GRAY)); return false; }
		Vec3 end = to, path = end.subtract(from); double len = path.length(); Vec3 dir = path.normalize(), up = new Vec3(0, 1, 0);
		send(l, BLINK, from.add(up), end.add(up), 1, VIOLET, 22, 0);
		p.teleportTo(end.x, end.y, end.z); p.setDeltaMovement(dir.x * .2, .1, dir.z * .2); p.syncVelocity = true; p.resetFallDistance(); p.setInvulnerableTime(12);
		int n = Math.max(3, (int) (len / 2.4));
		for (int i = 0; i < n; i++) cut(l, from.add(path.scale((i + .5) / n)).add(0, 1.1, 0), yaw(dir), 0, (i % 2 == 0 ? 1 : -1) * (30 + i * 17 % 40), 3.4F, 4 + i / 2);
		Fx.sound(l, from, SoundEvents.PLAYER_TELEPORT, 1F, 1.3F); Fx.sound(l, end, SoundEvents.PLAYER_TELEPORT, 1F, 1.7F);
		Skills.run(l, p, a -> {
			if (a < 6) return false;
			Set<LivingEntity> done = new HashSet<>();
			for (double q = 0; q <= len; q += 1.5) for (LivingEntity e : foes(l, p, from.add(dir.scale(q)).add(0, 1, 0), 2.4)) if (done.add(e)) { hit(l, p, e, 12 * m); slow(e, 30, 2); }
			for (LivingEntity e : foes(l, p, end.add(0, 1, 0), 3.2)) if (done.add(e)) hit(l, p, e, 12 * m);
			if (!done.isEmpty()) Fx.sound(l, from.add(path.scale(.5)), SoundEvents.GLASS_BREAK, 1.2F, 1.1F);
			return true;
		});
		return true;
	}
	private static Vec3 land(ServerLevel l, ServerPlayer p, Vec3 d, double range) {
		Vec3 from = p.position(), ok = null;
		for (double q = .5; q <= range; q += .5) {
			Vec3 v = from.add(d.scale(q)); if (!l.noCollision(p, p.getBoundingBox().move(d.scale(q)))) { Vec3 u = v.add(0, .6, 0); if (d.y > -.35 && l.noCollision(p, p.getBoundingBox().move(d.scale(q)).move(0, .6, 0))) { ok = u; continue; } break; }
			ok = v;
		}
		return ok == null || ok.distanceTo(from) < 1.5 ? null : ok;
	}

	/** 거울 차원: 10초 동안 거울이 맴돌며, 평타가 문 너머에서 한 번 더 나감 */
	private static boolean mirror(ServerLevel l, ServerPlayer p) {
		St s = st(p); long now = l.getGameTime(); s.mirror = now + MIRROR_TIME; s.refract = now; tell(p, s);   // 굴절도 바로 채워짐
		send(l, MIRROR, p.position(), Vec3.ZERO, 1, VIOLET, MIRROR_TIME, p.getId());
		p.addEffect(new MobEffectInstance(MobEffects.SPEED, MIRROR_TIME, 1, false, false, true)); p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, MIRROR_TIME, 0, false, false));
		for (LivingEntity e : foes(l, p, p.position().add(0, 1, 0), 5)) away(e, p.position(), .8, .35);
		Vfx.ring(l, p.position().add(0, .1, 0), .5F, 5, .3F, .7F, CYAN, 14, true);
		Fx.sound(l, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 2F, .6F); Fx.sound(l, p.position(), SoundEvents.BEACON_ACTIVATE, 1F, 1.7F);
		return true;
	}

	/** 특이점: 검은 구멍이 끌어당기다가 터짐 */
	private static boolean singularity(ServerLevel l, ServerPlayer p, float m) {
		LivingEntity near = seen(l, p, 20); Vec3 c = (near != null ? near.position() : aim(l, p, 16)).add(0, 3, 0);
		send(l, HOLE, c, new Vec3(p.getYRot(), 0, 0), 2.3F, VIOLET, PULL + 26, 0);
		Fx.sound(l, c, SoundEvents.WARDEN_SONIC_CHARGE, 1.4F, .5F);
		Skills.run(l, p, a -> {
			if (a >= 6 && a < PULL) {
				for (LivingEntity e : foes(l, p, c, HOLE_R)) { pull(e, c, .16, .55); if (a % 6 == 0) { hit(l, p, e, 2.5F * m); slow(e, 14, 3); } }
				if (a % 12 == 6) Fx.sound(l, c, SoundEvents.PORTAL_AMBIENT, .8F, .5F + a / 60F);
			}
			if (a < PULL + 4) return false;
			for (LivingEntity e : foes(l, p, c, HOLE_R - 1)) { hit(l, p, e, 26 * m); away(e, c, .9, .6); }
			Vfx.ring(l, c, .5F, HOLE_R + 2, .4F, 1.1F, CYAN, 16, true); Fx.burst(l, FxOptions.of(FxOptions.STAR, CYAN, .4F, 22), c, 30, 1.2, .3);
			Fx.sound(l, c, SoundEvents.WARDEN_SONIC_BOOM, 1.5F, .7F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1.6F, .6F); CombatFxNet.shake(l, c, 12, 1F);
			return true;
		});
		return true;
	}

	// ================================================================ Shift+우클릭: 차원 붕괴
	/** 넓은 공간을 거대한 테서랙트에 가두고, 허공을 마구 베어 금이 가게 한 뒤 통째로 깨뜨림 */
	public static final class Collapse extends Spell {
		private final Vec3 c; private final float m;
		public Collapse(ServerLevel l, Player p) {
			super(l, p);
			Vec3 f = Fx.flatLook(p); c = ground(l, p.position().add(f.scale(12)).add(0, 1, 0));
			m = SkillInfo.tierMult(SkillInfo.tier(ModGrowth.get(p).level()));
			send(l, COLLAPSE, c, new Vec3(yaw(f), p.getId(), l.getRandom().nextInt(1000)), R, VIOLET, DIM, 0);
			CombatFxNet.night(l, c, 70, DIM + 4, 0x120A38);
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, DIM, 4, false, false)); slow(p, 50, 5);
			Fx.sound(l, c, SoundEvents.BEACON_ACTIVATE, 2F, .5F); Fx.sound(l, c, SoundEvents.WARDEN_SONIC_CHARGE, 1.4F, .7F);
		}
		@Override protected boolean update() {
			int t = age;
			if (t == SEAL) { for (LivingEntity e : foes(level, caster, c.add(0, 2, 0), R)) { hit(level, caster, e, 6 * m); slow(e, 100, 6); } Fx.sound(level, c, SoundEvents.IRON_DOOR_CLOSE, 2F, .5F); CombatFxNet.shake(level, c, 16, .6F); }
			if (t > SEAL && t < HUSH) {
				for (LivingEntity e : foes(level, caster, c.add(0, 2, 0), R)) {
					if (!(e instanceof ElementalBoss) && t % 2 == 0) { double up = e.getY() < c.y + 2.2 + (e.getId() % 3) * .6 ? .1 : -.01; Vec3 d = c.subtract(e.position()).multiply(.02, 0, .02); Fx.launch(e, d.x, up, d.z); }   // 떠오름
					if (t % 6 == 0) hit(level, caster, e, 3.2F * m);
				}
				if (t % 6 == 0) { Fx.sound(level, c.add(0, 3, 0), SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, .7F + t / 160F); Fx.sound(level, c, SoundEvents.AMETHYST_BLOCK_HIT, 1.8F, .5F + t / 100F); CombatFxNet.shake(level, c, 14, .18F); }
			}
			if (t == HUSH) Fx.sound(level, c, SoundEvents.GLASS_HIT, 2F, .5F);
			if (t > HUSH && t < BREAK && t % 4 == 0) Fx.sound(level, c, SoundEvents.GLASS_HIT, 2F, .6F + (t - HUSH) * .04F);
			if (t == BREAK) {
				for (LivingEntity e : foes(level, caster, c.add(0, 2, 0), R + 1)) { hit(level, caster, e, 50 * m); away(e, c, .9, .7); }
				Vfx.ring(level, c.add(0, .3, 0), 1, R + 7, 2, 1.4F, CYAN, 20, true); Vfx.ring(level, c.add(0, 5, 0), 1, R + 3, .5F, 1F, VIOLET, 24, true);
				Fx.sound(level, c, SoundEvents.GLASS_BREAK, 3F, .5F); Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE, 3F, .6F); Fx.sound(level, c, SoundEvents.WARDEN_SONIC_BOOM, 2F, .6F); CombatFxNet.shake(level, c, 22, 1.1F);
			}
			if (t > BREAK && t <= BREAK + 24 && t % 6 == 0) for (LivingEntity e : foes(level, caster, c.add(0, 1.5, 0), R - 2)) hit(level, caster, e, 4 * m);   // 쏟아지는 조각
			return t >= DIM;
		}
	}

	// ================================================================ V: 전직 기술
	/** 위성 큐브 k가 맴도는 자리 (화면 쪽과 같이 씀) */
	public static Vec3 orbit(Vec3 feet, double now, int k, int n) { double a = -now * .09 + k * Math.PI * 2 / n; return feet.add(Math.cos(a) * 2.2, 1.9 + Math.sin(now * .1 + k * 1.7) * .4, Math.sin(a) * 2.2); }
	/** 만화경의 문 k가 열리는 자리: 몸 앞쪽 허공에 부채꼴로 */
	private static Vec3 fan(Vec3 feet, Vec3 f, int k, int n) { double a = Math.PI * (k + .5) / n; Vec3 r = new Vec3(-f.z, 0, f.x); return feet.add(r.scale(Math.cos(a) * 6.2)).add(0, 1.4 + Math.sin(a) * 4.4, 0).add(f.scale(1.5)); }

	static boolean job(ServerLevel l, ServerPlayer p, int branch, boolean awake, float m) {
		if (branch == 1) {   // 위성 큐브: 12초 동안 맴돌며 가까운 적에게 광선을 쏨
			int n = awake ? 4 : 3, t = 240; st(p).sat = l.getGameTime() + t;
			send(l, SATELLITE, p.position(), new Vec3(n, 0, 0), 1, CYAN, t, p.getId());
			Fx.sound(l, p.position(), SoundEvents.BEACON_POWER_SELECT, 1F, 1.8F);
			Skills.run(l, p, a -> {
				for (int k = 0; k < n; k++) if (a >= 12 && (a + k * 5) % 16 == 0) {
					Vec3 from = orbit(p.position(), l.getGameTime(), k, n); LivingEntity best = null; double bd = 16 * 16;
					for (LivingEntity e : foes(l, p, from, 16)) { double q = e.distanceToSqr(from); if (q < bd && p.hasLineOfSight(e)) { bd = q; best = e; } }
					if (best == null) continue;
					Vec3 to = mid(best); Vfx.beam(l, from, to, .3F, k % 2 == 0 ? CYAN : VIOLET, 9, 0); send(l, SHATTER, to, Vec3.ZERO, 1.2F, CYAN, 14, 7);
					for (LivingEntity e : foes(l, p, to, 1.4)) hit(l, p, e, 4.4F * m); Fx.sound(l, from, SoundEvents.AMETHYST_BLOCK_CHIME, .7F, 1.8F);
				}
				return a >= t;
			});
			return true;
		}
		int n = awake ? 9 : 7; Vec3 f = Fx.flatLook(p), feet = p.position(), c = (seen(l, p, 20) instanceof LivingEntity e ? e.position() : aim(l, p, 15)).add(0, 1, 0);   // 만화경: 머리 위에 문이 부채처럼 열리고 광선이 쏟아짐
		for (int k = 0; k < n; k++) { Vec3 a = fan(feet, f, k, n); send(l, PORTAL, a, c.subtract(a).normalize(), 1.15F, k % 2 == 0 ? VIOLET : CYAN, 58, 0, Math.abs(k - n / 2)); }
		Fx.sound(l, feet, SoundEvents.AMETHYST_BLOCK_CHIME, 2F, .7F); Fx.sound(l, feet, SoundEvents.PLAYER_TELEPORT, 1F, .6F);
		Skills.run(l, p, a -> {
			if (a >= 12 && a < 46 && a % 2 == 0) {
				int k = (a / 2 * 4) % n; Vec3 from = fan(feet, f, k, n), to = c.add((l.getRandom().nextDouble() - .5) * 5, (l.getRandom().nextDouble() - .5) * 1.4, (l.getRandom().nextDouble() - .5) * 5);
				Vfx.beam(l, from, to, .55F, k % 2 == 0 ? VIOLET : CYAN, 10, 0); send(l, SHATTER, to, Vec3.ZERO, 1.6F, k % 2 == 0 ? VIOLET : CYAN, 16, 8);
				for (LivingEntity e : foes(l, p, to, 3)) hit(l, p, e, 3.2F * m); if (a % 4 == 0) Fx.sound(l, to, SoundEvents.AMETHYST_BLOCK_HIT, 1.2F, 1.2F);
			}
			if (a < 50) return false;
			for (int k = 0; k < n; k++) Vfx.beam(l, fan(feet, f, k, n), c, .9F, k % 2 == 0 ? VIOLET : CYAN, 14, 0);
			for (LivingEntity e : foes(l, p, c, 5)) { hit(l, p, e, (awake ? 18 : 14) * m); away(e, c, .6, .5); }
			send(l, SHATTER, c, Vec3.ZERO, 5, CYAN, 30, 30); Fx.sound(l, c, SoundEvents.GLASS_BREAK, 1.8F, .7F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1.2F, 1.2F); CombatFxNet.shake(l, c, 10, .8F);
			return true;
		});
		return true;
	}
}
