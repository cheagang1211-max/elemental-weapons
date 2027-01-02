package com.elementalweapons.skill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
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
 * 용제 (속성이 없는 레전더리 직업).
 *  좌클릭: 용의 발톱 셋, 세 번째는 앞으로 날아가는 발톱 파도
 *  우클릭: 용의 숨결 / Z: 비룡 강하 / X: 용혈 각성 / C: 용아 폭풍 / Shift+우클릭: 용제 강림
 *  V: 쌍룡 소환 · 용왕의 포효.  패시브 「용혈」은 growth/Legend 참고
 * 모양은 client/fx/DragonFx.
 */
public final class DragonArts {
	private DragonArts() {}

	// 연출 번호 (CombatFxNet.Vfx.kind)
	public static final int CLAW = 60, BREATH = 61, SLAM = 62, WINGS = 63, FANGS = 64, DRAGON = 65, TWIN = 66, ROAR = 67, BOLT = 68, RUSH = 69, SCALES = 70;
	public static final int EMBER = 0xFF7A2E, CRIMSON = 0xFF3524, GOLD = 0xFFC94A;
	public static final int MAX_BLOOD = 10, AWAKE = 240, BREATHE = 34;
	/** 궁극기: 길이, 솟는 때, 내리꽂기 시작, 닿는 때, 반지름, 맴도는 높이 */
	public static final int DESCENT = 176, RISE = 16, DIVE = 104, HIT = 118, R = 13;

	private static final class St { int blood, struck; long last, gain, awake, guard; }
	private static final Map<UUID, St> ST = new HashMap<>();
	private static St st(Player p) { return ST.computeIfAbsent(p.getUUID(), k -> new St()); }
	public static void forget(UUID id) { ST.remove(id); }
	public static int stacks(Player p) { St s = ST.get(p.getUUID()); return s == null ? 0 : s.blood; }
	public static boolean awake(Player p) { St s = ST.get(p.getUUID()); return s != null && s.awake > p.level().getGameTime(); }
	private static boolean lord(Player p) { return ModGrowth.get(p).playerClass() == PlayerClass.DRAGONLORD; }
	public static boolean holds(LivingEntity p) { return p.getMainHandItem().getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.FANG; }

	// ================================================================ 패시브: 용혈
	/** 주는 피해 배율 */
	public static float blood(Player p) { return lord(p) ? (1 + .03F * stacks(p)) * (awake(p) ? 1.25F : 1) : 1; }
	/** 받는 피해 배율 */
	public static float shell(Player p) { return lord(p) ? (1 - .015F * stacks(p)) * (awake(p) ? .7F : 1) * (guarding(p) ? .15F : 1) : 1; }
	/** 때리거나 맞으면 피가 끓음 (0.2초에 한 겹까지) */
	public static void boil(ServerPlayer p, int n) {
		if (!lord(p)) return;
		St s = st(p); long now = p.level().getGameTime(); s.last = now;
		if (n == 1 && now - s.gain < 4 || s.blood >= MAX_BLOOD) return;
		s.gain = now; s.blood = Math.min(MAX_BLOOD, s.blood + n); tell(p, s);
		if (s.blood == MAX_BLOOD) { Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.ENDER_DRAGON_GROWL, .35F, 1.7F); Vfx.ring((ServerLevel) p.level(), p.position().add(0, .1, 0), .4F, 2.6F, .2F, .5F, CRIMSON, 14, true); }
	}
	private static void tell(ServerPlayer p, St s) { if (ServerPlayNetworking.canSend(p, SkillNet.Blood.TYPE)) ServerPlayNetworking.send(p, new SkillNet.Blood(s.blood, (int) Math.max(0, s.awake - p.level().getGameTime()))); }

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 6) return;
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				St s = ST.get(p.getUUID()); if (s == null || s.blood == 0) continue;
				if (!lord(p) || !p.isAlive()) { s.blood = 0; s.awake = 0; tell(p, s); continue; }
				pulse(p);
			}
		});
	}
	/** 1초마다: 가득 차 있으면 체력이 차고, 싸움이 끊기면 천천히 식음 */
	public static void pulse(ServerPlayer p) {
		St s = st(p); long now = p.level().getGameTime();
		if (s.blood >= MAX_BLOOD) { p.heal(p.getMaxHealth() * .02F); Fx.burst((ServerLevel) p.level(), FxOptions.of(FxOptions.SPARK, CRIMSON, .2F, 14).gravity(-.03F), p.position().add(0, .8, 0), 4, .35, .03); }
		if (now - s.last > 120 && s.awake < now) { s.blood--; tell(p, s); }
	}

	// ================================================================ 도움
	private static void send(ServerLevel l, int kind, Vec3 a, Vec3 b, float size, int color, int life, int flags) { send(l, kind, a, b, size, color, life, flags, 0); }
	private static void send(ServerLevel l, int kind, Vec3 a, Vec3 b, float size, int color, int life, int flags, int delay) {
		CombatFxNet.vfx(l, new CombatFxNet.Vfx(kind, (float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z, size, color, life, flags, delay));
	}
	private static List<LivingEntity> foes(ServerLevel l, Player p, Vec3 c, double r) { List<LivingEntity> f = new ArrayList<>(Fx.enemies(l, c, r)); f.remove(p); return f; }
	private static Vec3 mid(LivingEntity e) { return e.position().add(0, e.getBbHeight() * .55, 0); }
	private static void hit(ServerLevel l, Player p, LivingEntity e, float dmg) { Fx.hurt(l, p, e, dmg); if (p instanceof ServerPlayer sp) boil(sp, 1); }
	private static int area(ServerLevel l, Player p, Vec3 c, double r, float dmg) { int n = 0; for (LivingEntity e : foes(l, p, c, r)) { hit(l, p, e, dmg); n++; } return n; }
	private static void slow(LivingEntity e, int t, int k) { e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t, k, false, false)); }
	private static void away(LivingEntity e, Vec3 c, double out, double up) { if (e instanceof ElementalBoss) return; Vec3 d = e.position().subtract(c).multiply(1, 0, 1); d = d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize(); Fx.launch(e, d.x * out, up, d.z * out); }
	private static float yaw(Vec3 d) { return (float) Math.toDegrees(Math.atan2(-d.x, d.z)); }
	private static Vec3 ground(ServerLevel l, Vec3 v) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(Mth.floor(v.x), Mth.floor(v.y) + 2, Mth.floor(v.z));
		for (int i = 0; i < 24; i++) { if (!l.getBlockState(m).getCollisionShape(l, m).isEmpty() && l.getBlockState(m.above()).getCollisionShape(l, m.above()).isEmpty()) return new Vec3(v.x, m.getY() + 1, v.z); m.move(0, -1, 0); }
		return v;
	}
	/** 바라보는 땅 (너무 멀면 range 앞) */
	private static Vec3 aim(ServerLevel l, ServerPlayer p, double range) {
		Vec3 end = Fx.lookPoint(p, range); var f = foes(l, p, end, 4);
		return ground(l, f.isEmpty() ? end : f.get(0).position());
	}

	// ================================================================ 좌클릭: 용의 발톱
	static void basic(ServerLevel l, ServerPlayer p, int step, float m, boolean fin) {
		Vec3 d = p.getLookAngle(), eye = p.getEyePosition().add(0, -.35, 0), c = eye.add(d.scale(1.5));
		float roll = fin ? 0 : step == 1 ? 38 : -38;
		claw(l, c, p, roll, fin ? 3.1F : 2.5F, 0);
		if (fin) claw(l, c, p, 90, 2.8F, 0);
		for (LivingEntity e : foes(l, p, p.position().add(0, 1, 0).add(d.scale(2.2)), fin ? 3.4 : 2.7)) { hit(l, p, e, (fin ? 7.5F : 3.4F) * m); if (fin) away(e, p.position(), .5, .3); }
		if (fin || awake(p)) wave(l, p, eye, d, roll, (fin ? 6.5F : 3.6F) * m, fin ? 16 : 11);
		Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.1F, fin ? .6F : .8F + step * .12F);
		if (fin) { Fx.sound(l, p.position(), SoundEvents.ENDER_DRAGON_FLAP, .9F, 1.3F); CombatFxNet.shake(l, c, 5, .3F); }
	}
	private static void claw(ServerLevel l, Vec3 c, Player p, float roll, float r, int fly) { send(l, CLAW, c, new Vec3(p.getYRot(), p.getXRot(), roll), r, EMBER, 11 + fly, fly); }
	/** 앞으로 날아가는 발톱 자국. 지나는 적을 한 번씩 벰 */
	private static void wave(ServerLevel l, ServerPlayer p, Vec3 from, Vec3 d, float roll, float dmg, int range) {
		claw(l, from.add(d.scale(2)), p, roll, 2.4F, range); Set<LivingEntity> done = new HashSet<>();
		Skills.run(l, p, a -> {
			Vec3 at = from.add(d.scale(2 + a * 1.4));
			if (l.getBlockState(BlockPos.containing(at)).isSolid()) return true;
			for (LivingEntity e : foes(l, p, at, 2.2)) if (done.add(e)) { hit(l, p, e, dmg); Fx.burst(l, FxOptions.of(FxOptions.SPARK, GOLD, .3F, 10), mid(e), 7, .25, .14); }
			return a * 1.4 >= range - 2;
		});
	}

	// ================================================================ 우클릭: 용의 숨결
	public static void breath(ServerLevel l, ServerPlayer p, float m) {
		send(l, BREATH, p.position(), Vec3.ZERO, 11, EMBER, BREATHE + 10, p.getId());
		Fx.sound(l, p.position(), SoundEvents.ENDER_DRAGON_GROWL, .7F, 1.4F);
		Skills.run(l, p, a -> {
			if (a >= 6 && a < BREATHE && a % 3 == 0) {
				Vec3 eye = p.getEyePosition(), d = p.getLookAngle();
				for (LivingEntity e : foes(l, p, eye.add(d.scale(6)), 8)) {
					Vec3 v = mid(e).subtract(eye); double q = v.dot(d);
					if (q < 0 || q > 12 || v.subtract(d.scale(q)).length() > 1.2 + q * .34 + e.getBbWidth() * .5 || !p.hasLineOfSight(e)) continue;
					hit(l, p, e, 2.3F * m); e.igniteForSeconds(3);
				}
				if (a % 6 == 0) Fx.sound(l, p.position(), SoundEvents.BLAZE_SHOOT, .8F, .6F + a / 80F);
			}
			return a >= BREATHE;
		});
	}

	// ================================================================ Z · X · C
	static boolean skill(ServerLevel l, ServerPlayer p, int slot, float m) { return switch (slot) { case 0 -> swoop(l, p, m); case 1 -> awaken(l, p, m); case 2 -> fangs(l, p, m); case 4 -> rush(l, p, m); default -> scales(l, p, m); }; }

	/** 비룡 강하: 날개를 펴고 솟구쳤다가 바라보는 곳으로 내리꽂음 */
	private static boolean swoop(ServerLevel l, ServerPlayer p, float m) {
		if (p.isPassenger()) { p.sendOverlayMessage(Component.literal("탄 채로는 날아오를 수 없습니다").withStyle(ChatFormatting.GRAY)); return false; }
		Vec3 f = Fx.flatLook(p); Fx.launch(p, f.x * .55, 1.25, f.z * .55);
		p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 2, false, false));
		send(l, WINGS, p.position(), Vec3.ZERO, 1.1F, EMBER, 44, p.getId());
		area(l, p, p.position().add(0, 1, 0), 3, 5 * m); Vfx.ring(l, p.position().add(0, .1, 0), .5F, 4, .4F, .8F, GOLD, 12, true);
		Fx.sound(l, p.position(), SoundEvents.ENDER_DRAGON_FLAP, 1.4F, .9F);
		Vec3[] to = new Vec3[1];
		Skills.run(l, p, a -> {
			p.resetFallDistance();
			if (a == 13) {
				Vec3 g = aim(l, p, 20); Vec3 d = g.subtract(p.position()); if (d.length() < 1 || d.y > -.5) d = new Vec3(f.x * .6, -1, f.z * .6);
				to[0] = d.normalize().scale(1.9); Fx.sound(l, p.position(), SoundEvents.TRIDENT_RIPTIDE_3.value(), 1F, .8F);
			}
			if (a >= 13 && a < 40 && to[0] != null && !p.onGround()) { Fx.launch(p, to[0].x, to[0].y, to[0].z); Fx.burst(l, FxOptions.of(FxOptions.SPARK, EMBER, .2F, 10), p.position().add(0, .6, 0), 3, .3, .03); }
			if (a < 15 || !p.onGround() && a < 42) return false;
			Vec3 c = p.position(); send(l, SLAM, c, new Vec3(yaw(f), 0, 0), 6.5F, EMBER, 34, 0);
			p.setDeltaMovement(Vec3.ZERO); p.syncVelocity = true;
			for (LivingEntity e : foes(l, p, c.add(0, .8, 0), 6.5)) { hit(l, p, e, 17 * m); away(e, c, .55, .55); }
			Vfx.rocks(l, c, 4, 16, 26); CombatFxNet.shake(l, c, 11, .9F);
			Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1.4F, .7F); Fx.sound(l, c, SoundEvents.ANVIL_LAND, .8F, .5F);
			return true;
		});
		return true;
	}

	/** 용혈 각성: 피가 단번에 끓어올라 12초 동안 용의 날개와 비늘을 두름 */
	private static boolean awaken(ServerLevel l, ServerPlayer p, float m) {
		St s = st(p); s.awake = l.getGameTime() + AWAKE; s.last = l.getGameTime(); s.blood = MAX_BLOOD; tell(p, s);
		p.addEffect(new MobEffectInstance(MobEffects.SPEED, AWAKE, 1, false, false, true)); p.heal(p.getMaxHealth() * .25F);
		send(l, WINGS, p.position(), Vec3.ZERO, .95F, CRIMSON, AWAKE, p.getId()); send(l, ROAR, p.position().add(0, 1.4, 0), new Vec3(p.getYRot(), 0, 0), 5, CRIMSON, 24, 1);
		for (LivingEntity e : foes(l, p, p.position().add(0, 1, 0), 6)) { hit(l, p, e, 10 * m); away(e, p.position(), .9, .4); }
		Vfx.beam(l, p.position(), p.position().add(0, 16, 0), 1.6F, CRIMSON, 22, Vfx.GROW); CombatFxNet.shake(l, p.position(), 9, .7F);
		Fx.sound(l, p.position(), SoundEvents.ENDER_DRAGON_GROWL, 1.3F, .8F); Fx.sound(l, p.position(), SoundEvents.BEACON_POWER_SELECT, 1F, .6F);
		return true;
	}

	/** 용아 폭풍: 땅에서 용의 이빨이 세 겹으로 솟고, 마지막에 한꺼번에 다물림 */
	public static final int[] FANG_T = {6, 13, 20}; public static final int BITE = 40; private static final double[] FANG_R = {2.6, 5.2, 7.8};
	private static boolean fangs(ServerLevel l, ServerPlayer p, float m) {
		Vec3 c = aim(l, p, 16);
		send(l, FANGS, c, new Vec3(yaw(Fx.flatLook(p)), 0, 0), 8, EMBER, 58, 0); Fx.sound(l, c, SoundEvents.EVOKER_PREPARE_ATTACK, 1.4F, .6F);
		Skills.run(l, p, a -> {
			for (int i = 0; i < 3; i++) if (a == FANG_T[i]) {
				double r1 = FANG_R[i] + 1.4, r0 = i == 0 ? -1 : FANG_R[i] - 1.6;
				for (LivingEntity e : foes(l, p, c.add(0, .8, 0), r1)) { double q = e.position().subtract(c).horizontalDistance(); if (q < r0) continue; hit(l, p, e, 8 * m); if (!(e instanceof ElementalBoss)) Fx.launch(e, 0, .55, 0); slow(e, 30, 3); }
				Fx.sound(l, c, SoundEvents.EVOKER_FANGS_ATTACK, 1.6F, .6F + i * .1F); CombatFxNet.shake(l, c, 8, .3F);
			}
			if (a < BITE) return false;
			for (LivingEntity e : foes(l, p, c.add(0, 1, 0), 8.6)) { hit(l, p, e, 22 * m); if (!(e instanceof ElementalBoss)) { Vec3 d = c.subtract(e.position()).multiply(.14, 0, .14); Fx.launch(e, d.x, .3, d.z); } }
			Vfx.ring(l, c.add(0, .3, 0), 1, 10, 1.2F, .9F, GOLD, 16, true); Fx.burst(l, FxOptions.of(FxOptions.STAR, GOLD, .45F, 22), c.add(0, 1.5, 0), 34, 2, .2);
			Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1.5F, .7F); Fx.sound(l, c, SoundEvents.ENDER_DRAGON_GROWL, .7F, 1.5F); CombatFxNet.shake(l, c, 11, .9F);
			return true;
		});
		return true;
	}

	// ================================================================ R · G
	/** 화룡 질주: 땅을 뚫고 나온 용이 앞으로 내달리며 적을 물고 감. 속도(틱마다), 가장 먼 거리 */
	public static final double RUSH_V = 1.5, RUSH_L = 30;
	/** 용의 몸이 z만큼 나아간 자리 (화면 쪽과 같이 씀). to = 달려갈 방향 × 거리. 앞은 땅속에서 솟고, 끝에서는 땅속으로 파고듦 */
	public static Vec3 rush(Vec3 to, double z) {
		double len = Math.max(.1, to.length()); Vec3 d = to.scale(1 / len), s = new Vec3(-d.z, 0, d.x); s = s.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : s.normalize();
		double k = Mth.clamp(z, 0, len), e = Math.min(1, Math.min(k / 5, (len - k) / 4)); Vec3 p = d.scale(k).add(s.scale(Math.sin(k * .42) * 1.5 * e)).add(0, Math.sin(k * .3) * .5 * e, 0);
		return z < 0 ? p.add(d.scale(z * .55)).add(0, z * .85, 0) : z > len ? p.add(d.scale((z - len) * .45)).add(0, -(z - len) * .95, 0) : p;
	}
	private static boolean rush(ServerLevel l, ServerPlayer p, float m) {
		Vec3 d = p.getLookAngle(); d = new Vec3(d.x, Mth.clamp(d.y, -.3, .35), d.z); if (d.horizontalDistance() < .3) d = Fx.flatLook(p);
		Vec3 from = p.position().add(0, 1.3, 0); final Vec3 dir = d.normalize(); double len = 4;
		while (len < RUSH_L) { BlockPos b = BlockPos.containing(from.add(dir.scale(len + 1))); if (!l.getBlockState(b).getCollisionShape(l, b).isEmpty() && !l.getBlockState(b.above()).getCollisionShape(l, b.above()).isEmpty()) break; len++; }   // 벽 앞에서 멈춤
		final Vec3 to = dir.scale(len); final int end = (int) Math.ceil(len / RUSH_V); Set<LivingEntity> bit = new HashSet<>();
		send(l, RUSH, from, to, 1, EMBER, end + 46, 0);
		Fx.sound(l, from, SoundEvents.ENDER_DRAGON_GROWL, 1.3F, 1.1F); Fx.sound(l, from, SoundEvents.GENERIC_EXPLODE, .9F, 1.2F); CombatFxNet.shake(l, from, 8, .5F);
		Skills.run(l, p, a -> {
			if (a <= end) {
				Vec3 at = from.add(rush(to, a * RUSH_V));
				for (LivingEntity e : foes(l, p, at, 2.9)) {
					if (bit.add(e)) { hit(l, p, e, 15 * m); e.igniteForSeconds(4); Fx.burst(l, FxOptions.of(FxOptions.SPARK, GOLD, .35F, 12), mid(e), 12, .4, .18); Fx.sound(l, at, SoundEvents.PLAYER_ATTACK_CRIT, .9F, .7F); }
					if (!(e instanceof ElementalBoss)) Fx.launch(e, dir.x * 1.1, .12, dir.z * 1.1);   // 물고 달림
				}
				if (a % 5 == 2) Fx.sound(l, at, SoundEvents.ENDER_DRAGON_FLAP, 1F, .8F);
			}
			if (a == end) {
				Vec3 c = ground(l, from.add(to));
				for (LivingEntity e : foes(l, p, c.add(0, 1, 0), 5.5)) { hit(l, p, e, 22 * m); away(e, c, .5, .7); }
				Vfx.ring(l, c.add(0, .2, 0), .8F, 7, 1F, .9F, GOLD, 15, true); Vfx.rocks(l, c, 3, 14, 24);
				Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1.5F, .7F); CombatFxNet.shake(l, c, 11, .9F);
			}
			if (a > 6 && a % 10 == 0) {   // 지나간 자리에 남은 용염
				Set<LivingEntity> burnt = new HashSet<>();
				for (double z = 1; z < Math.min(to.length(), (a - 2) * RUSH_V); z += 2.5) for (LivingEntity e : foes(l, p, from.add(rush(to, z)).add(0, -.5, 0), 1.9)) if (burnt.add(e)) hit(l, p, e, 2.5F * m);
			}
			return a >= end + 38;
		});
		return true;
	}

	/** 역린: 비늘을 세워 1.6초 동안 공격을 버티고, 맞은 만큼 세게 비늘을 쏘아 냄 */
	public static final int GUARD = 32;
	public static boolean guarding(Player p) { St s = ST.get(p.getUUID()); return s != null && s.guard > p.level().getGameTime(); }
	/** 역린 중에 맞은 횟수를 셈 */
	public static void struck(ServerPlayer p) {
		if (!guarding(p)) return;
		St s = st(p); if (s.struck < 8) s.struck++;
		Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.ANVIL_LAND, .35F, 1.5F + s.struck * .06F); Fx.burst((ServerLevel) p.level(), FxOptions.of(FxOptions.SPARK, GOLD, .3F, 10), p.position().add(0, 1.1, 0), 8, .7, .12);
	}
	private static boolean scales(ServerLevel l, ServerPlayer p, float m) {
		St s = st(p); s.guard = l.getGameTime() + GUARD; s.struck = 0;
		send(l, SCALES, p.position(), Vec3.ZERO, 2.1F, GOLD, GUARD + 20, p.getId());
		Fx.sound(l, p.position(), SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 1.5F, .6F); Fx.sound(l, p.position(), SoundEvents.ENDER_DRAGON_GROWL, .6F, 1.6F);
		Skills.run(l, p, a -> {
			if (a < GUARD) return false;
			int n = s.struck; s.guard = 0; float r = 7 + n * .3F; Vec3 c = p.position();
			for (LivingEntity e : foes(l, p, c.add(0, 1, 0), r)) { hit(l, p, e, (14 + 5 * n) * m); slow(e, 40, 2); away(e, c, .9, .45); }
			p.heal(p.getMaxHealth() * .025F * n); boil(p, 3 + n);
			Vfx.ring(l, c.add(0, .2, 0), .8F, r + 1, 1F, 1F, GOLD, 15, true); CombatFxNet.shake(l, c, 9, .5F + n * .07F);
			Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1.2F, 1F); Fx.sound(l, c, SoundEvents.TRIDENT_THUNDER.value(), .6F + n * .1F, 1.2F);
			if (n > 0) p.sendOverlayMessage(Component.literal("역린! " + n + "번 막아 낸 만큼 되갚았습니다").withStyle(q -> q.withColor(GOLD)));
			return true;
		});
		return true;
	}

	// ================================================================ Shift+우클릭: 용제 강림
	/** 용의 머리가 t틱에 있는 자리 (c 기준, 화면 쪽과 같이 씀) */
	public static Vec3 head(double t) {
		if (t < DIVE) { double u = Math.max(0, (t - RISE) / (DIVE - RISE)), a = u * Math.PI * 5.2, r = 1.5 + 8.5 * Math.sin(Math.PI * Math.min(1, u * 1.15) * .86); return new Vec3(Math.cos(a) * r, -5 + 19 * (u * (1.5 - .5 * u)), Math.sin(a) * r); }
		Vec3 top = head(DIVE - .001), v = top.subtract(head(DIVE - 1)); double s = t - DIVE, k = Math.min(1, s / (HIT - DIVE));   // 잠깐 더 솟았다가 가운데로
		Vec3 go = top.add(v.scale(Math.min(s, 6) * (1 - Math.min(s, 6) / 14))); double q = k * k * (3 - 2 * k);
		return s <= HIT - DIVE ? go.lerp(Vec3.ZERO, q) : new Vec3(0, -(s - (HIT - DIVE)) * 2.1, 0);
	}

	public static final class Descent extends Spell {
		private final Vec3 c; private final float m;
		public Descent(ServerLevel l, Player p) {
			super(l, p);
			Vec3 f = Fx.flatLook(p); c = ground(l, p.position().add(f.scale(13)).add(0, 1, 0));
			m = SkillInfo.tierMult(SkillInfo.tier(ModGrowth.get(p).level()));
			send(l, DRAGON, c, new Vec3(yaw(f), p.getId(), 0), R, EMBER, DESCENT, 0);
			CombatFxNet.night(l, c, 70, DESCENT + 10, 0x3A100A);
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, DESCENT, 4, false, false)); slow(p, 60, 5);
			if (p instanceof ServerPlayer sp) boil(sp, MAX_BLOOD);
			Fx.sound(l, c, SoundEvents.ENDER_DRAGON_GROWL, 2.4F, .5F); Fx.sound(l, c, SoundEvents.WARDEN_SONIC_CHARGE, 1.4F, .6F);
		}
		@Override protected boolean update() {
			int t = age;
			if (t == RISE) { Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE, 1.6F, .6F); CombatFxNet.shake(level, c, 16, .7F); Vfx.rocks(level, c, 5, 18, 30); }
			if (t > RISE && t < DIVE) {
				if (t % 6 == 0) for (LivingEntity e : foes(level, caster, c.add(0, 2, 0), R)) {
					hit(level, caster, e, 3 * m);
					if (!(e instanceof ElementalBoss)) { Vec3 d = c.subtract(e.position()).multiply(1, 0, 1); double q = d.length(); if (q > 1) { d = d.scale(1 / q); Fx.launch(e, d.x * .3 - d.z * .28, .12, d.z * .3 + d.x * .28); } }   // 소용돌이에 끌려감
				}
				if (t % 16 == 4) Fx.sound(level, c.add(head(t)), SoundEvents.ENDER_DRAGON_FLAP, 2F, .6F);
			}
			if (t == DIVE - 4) Fx.sound(level, c, SoundEvents.ENDER_DRAGON_GROWL, 3F, .8F);
			if (t == HIT) {
				for (LivingEntity e : foes(level, caster, c.add(0, 1.5, 0), R + 1)) { hit(level, caster, e, 46 * m); away(e, c, .9, .7); }
				Vfx.rocks(level, c, 9, 34, 40); Vfx.ring(level, c.add(0, .3, 0), 1, R + 5, 2, 1.4F, GOLD, 20, true); Vfx.ring(level, c.add(0, .5, 0), 1, R, 3, 1F, CRIMSON, 26, true);
				Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE, 3F, .5F); Fx.sound(level, c, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.8F, .6F); CombatFxNet.shake(level, c, 22, 1.1F);
			}
			if (t > HIT && t <= HIT + 32 && t % 5 == 0) { area(level, caster, c.add(0, 1.5, 0), R - 3, 5 * m); Fx.sound(level, c, SoundEvents.BLAZE_SHOOT, 1.6F, .5F); }
			return t >= DESCENT;
		}
	}

	// ================================================================ V: 전직 기술
	private static final Map<UUID, Long> TWINS = new HashMap<>();
	public static boolean twins(Player p) { return TWINS.getOrDefault(p.getUUID(), 0L) > p.level().getGameTime(); }
	/** 새끼 용 k가 맴도는 자리 (화면 쪽과 같이 씀) */
	public static Vec3 orbit(Vec3 feet, double now, int k, int n) { double a = now * .11 + k * Math.PI * 2 / n; return feet.add(Math.cos(a) * 2.6, 2.2 + Math.sin(now * .09 + k * 2) * .5, Math.sin(a) * 2.6); }

	static boolean job(ServerLevel l, ServerPlayer p, int branch, boolean awake, float m) {
		if (branch == 1) {   // 쌍룡 소환: 12초 동안 새끼 용이 맴돌며 불덩이를 뱉음
			int n = awake ? 3 : 2, t = 240; TWINS.put(p.getUUID(), l.getGameTime() + t);
			send(l, TWIN, p.position(), new Vec3(n, 0, 0), 1, EMBER, t, p.getId());
			Vfx.circle(l, p.position().add(0, .1, 0), 3.4F, EMBER, 30, false); Fx.sound(l, p.position(), SoundEvents.ENDER_DRAGON_GROWL, .9F, 1.7F);
			Skills.run(l, p, a -> {
				for (int k = 0; k < n; k++) if (a >= 12 && (a + k * 6) % 14 == 0) {
					Vec3 from = orbit(p.position(), l.getGameTime(), k, n); LivingEntity best = null; double bd = 15 * 15;
					for (LivingEntity e : foes(l, p, from, 15)) { double q = e.distanceToSqr(from); if (q < bd && p.hasLineOfSight(e)) { bd = q; best = e; } }
					if (best == null) continue;
					Vec3 to = mid(best); int fly = Math.max(2, (int) Math.round(from.distanceTo(to) / 1.8));
					send(l, BOLT, from, to, 1, k == 1 ? CRIMSON : EMBER, fly + 10, fly); Fx.sound(l, from, SoundEvents.BLAZE_SHOOT, .5F, 1.3F);
					Skills.run(l, p, b -> { if (b < fly) return false; area(l, p, to, 1.9, 4.6F * m); Fx.sound(l, to, SoundEvents.GENERIC_EXPLODE, .5F, 1.6F); return true; });
				}
				return a >= t;
			});
			return true;
		}
		Vec3 eye = p.getEyePosition(), d = Fx.flatLook(p); float r = awake ? 17 : 14;   // 용왕의 포효: 용의 머리가 나타나 세 번 포효
		send(l, ROAR, p.position().add(0, 2.2, 0), new Vec3(yaw(d), 0, 0), r, EMBER, 40, 0); boil(p, 5);
		Fx.sound(l, p.position(), SoundEvents.ENDER_DRAGON_GROWL, 2F, .7F);
		Skills.run(l, p, a -> {
			if (a == 8 || a == 16 || a == 24) {
				boolean last = a == 24;
				for (LivingEntity e : foes(l, p, eye.add(d.scale(r / 2)), r / 2 + 3)) {
					Vec3 v = e.position().subtract(p.position()).multiply(1, 0, 1); double q = v.length(); if (q > r || q > 2 && v.dot(d) / q < .5) continue;
					hit(l, p, e, (last ? awake ? 18 : 14 : 7) * m); slow(e, 60, 3); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1, false, false)); away(e, p.position(), last ? 1.1 : .35, last ? .45 : .15);
				}
				Fx.sound(l, eye, SoundEvents.WARDEN_SONIC_BOOM, last ? 1.4F : .9F, last ? .7F : 1F); CombatFxNet.shake(l, eye, 9, last ? .9F : .45F);
			}
			return a >= 24;
		});
		return true;
	}
}
