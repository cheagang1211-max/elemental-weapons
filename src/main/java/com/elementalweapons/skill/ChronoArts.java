package com.elementalweapons.skill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.ElementalBoss;
import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Spell;
import com.elementalweapons.spell.SpellManager;
import com.elementalweapons.spell.Vfx;

/**
 * 시간술사 (속성이 없는 특수 직업).
 *  좌클릭: 시계바늘 쏘기 — 맞힐 때마다 시각이 흐르고, 열두 시가 되면 다음 기술이 1.4배 · 대기시간 절반
 *  우클릭: 황금 시계 / Z: 시간 되감기 / X: 시간 가속 / C: 시간 정지 / Shift+우클릭: 크로노스의 종언
 *  V: 과거의 나 · 모래시계 붕괴
 * 모양은 client/fx/ChronoFx.
 */
public final class ChronoArts {
	private ChronoArts() {}

	// 연출 번호 (CombatFxNet.Vfx.kind)
	public static final int HAND = 40, GOLDEN = 41, ULT = 42, DOME = 43, FACE = 45, SHARDS = 46, HASTE = 47, GHOST = 48, GLASS = 49;
	/** FACE 옵션: 바닥에 눕힘, 바늘이 멈춤, 거꾸로 돎 */
	public static final int FLAT = 1, STILL = 2, BACK = 4;
	public static final int MINT = 0x74F2CE, GOLD = 0xFFC860, IVORY = 0xFFF4DC;
	/** 황금 시계: 첫 박자, 박자 간격, 횟수 */
	public static final int BEAT0 = 6, BEAT = 18, BEATS = 5;
	public static final int DOOM = 190, DOOM_R = 13;
	private static final String FROZEN = "ew_time_frozen";

	private record Snap(Vec3 pos, float hp) {}
	private static final class St {
		int hour; long spent = -99, echoEnd, heart; int echoes;
		final java.util.ArrayDeque<Snap> past = new java.util.ArrayDeque<>();   // 2틱마다, 최근 4초
		net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim;
	}
	private static final Map<UUID, St> ST = new HashMap<>();
	private static St st(Player p) { return ST.computeIfAbsent(p.getUUID(), k -> new St()); }
	public static void forget(UUID id) { ST.remove(id); }
	public static int hour(Player p) { St s = ST.get(p.getUUID()); return s == null ? 0 : s.hour; }

	public static boolean holds(LivingEntity p) { return p.getMainHandItem().getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.CLOCK; }

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 2 != 0) return;
			for (ServerPlayer p : server.getPlayerList().getPlayers()) if (holds(p) || AeonArts.holds(p)) remember(p);
		});
		// 멈춰 둔 채로 저장된 몬스터는 다시 불러올 때 풀어 줌
		ServerEntityEvents.ENTITY_LOAD.register((e, l) -> { if (e instanceof Mob m && m.entityTags().contains(FROZEN) && !HELD.contains(m.getUUID())) { m.setNoAi(false); m.removeTag(FROZEN); } });
	}

	/** 지금 자리와 체력을 되감기용으로 기억 */
	public static void remember(ServerPlayer p) {
		St s = st(p);
		if (!p.isAlive() || p.level().dimension() != s.dim || !s.past.isEmpty() && s.past.peekLast().pos.distanceToSqr(p.position()) > 14 * 14) { s.past.clear(); s.dim = p.level().dimension(); }
		if (!p.isAlive()) return;
		s.past.addLast(new Snap(p.position(), p.getHealth()));
		while (s.past.size() > 41) s.past.removeFirst();
	}

	/** 최근 4초의 자리와 체력 (오래된 것부터: x, y, z, 체력). 시공술사가 같이 씀 */
	static List<double[]> road(Player p, boolean clear) { St s = st(p); List<double[]> r = new ArrayList<>(); for (Snap q : s.past) r.add(new double[]{q.pos.x, q.pos.y, q.pos.z, q.hp}); if (clear) s.past.clear(); return r; }

	// ================================================================ 시각 (열두 번 맞히면 정각)
	private static void tell(ServerPlayer p, St s) { if (ServerPlayNetworking.canSend(p, SkillNet.Hour.TYPE)) ServerPlayNetworking.send(p, new SkillNet.Hour(s.hour)); }
	private static void pass(ServerPlayer p, int n) {
		St s = st(p); if (s.hour >= 12) return;
		s.hour = Math.min(12, s.hour + n); tell(p, s);
		if (s.hour == 12) { Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.BELL_BLOCK, 1F, 1.5F); face((ServerLevel) p.level(), p.position().add(0, .1, 0), 1.7F, GOLD, 18, FLAT); }
	}
	/** 정각이면 써 버리고 피해 배율을 돌려줌 */
	private static float strike(ServerPlayer p) {
		St s = st(p); if (s.hour < 12) return 1F;
		s.hour = 0; s.spent = p.level().getGameTime(); tell(p, s);
		Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.BELL_RESONATE, 1F, 1.3F);
		return 1.4F;
	}
	/** 방금 정각을 쓴 기술이면 대기시간을 절반으로 */
	public static int cut(Player p, int cd) { St s = ST.get(p.getUUID()); return s != null && s.spent == p.level().getGameTime() ? cd / 2 : cd; }

	// ================================================================ 도움
	private static void send(ServerLevel l, int kind, Vec3 a, Vec3 b, float size, int color, int life, int flags) {
		CombatFxNet.vfx(l, new CombatFxNet.Vfx(kind, (float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z, size, color, life, flags, 0));
	}
	public static void face(ServerLevel l, Vec3 at, float r, int color, int life, int flags) { send(l, FACE, at, Vec3.ZERO, r, color, life, flags); }
	private static List<LivingEntity> foes(ServerLevel l, Player p, Vec3 c, double r) { List<LivingEntity> f = new ArrayList<>(Fx.enemies(l, c, r)); f.remove(p); return f; }
	private static Vec3 mid(LivingEntity e) { return e.position().add(0, e.getBbHeight() * .55, 0); }
	private static int area(ServerLevel l, Player p, Vec3 c, double r, float dmg) { int n = 0; for (LivingEntity e : foes(l, p, c, r)) { Fx.hurt(l, p, e, dmg); n++; } return n; }
	private static void slow(LivingEntity e, int t, int k) { e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t, k, false, false)); }
	private static float yaw(Vec3 d) { return (float) Math.toDegrees(Math.atan2(-d.x, d.z)); }
	/** 바로 아래 땅 (멀면 그대로) */
	private static Vec3 ground(ServerLevel l, Vec3 v) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(Mth.floor(v.x), Mth.floor(v.y) + 2, Mth.floor(v.z));
		for (int i = 0; i < 24; i++) { if (!l.getBlockState(m).getCollisionShape(l, m).isEmpty() && l.getBlockState(m.above()).getCollisionShape(l, m.above()).isEmpty()) return new Vec3(v.x, m.getY() + 1, v.z); m.move(0, -1, 0); }
		return v;
	}
	/** 바라보는 곳: 시선 가까이에 적이 있으면 그 적, 없으면 닿은 땅 */
	private static Vec3 aim(ServerLevel l, ServerPlayer p, double range) {
		Vec3 from = p.getEyePosition(), dir = p.getLookAngle(), end = Fx.lookPoint(p, range);
		LivingEntity e = seek(l, p, from, dir, from.distanceTo(end) + .5, .9);
		return ground(l, e != null ? e.position() : end);
	}
	private static LivingEntity seek(ServerLevel l, ServerPlayer p, Vec3 from, Vec3 dir, double max, double w) {
		LivingEntity best = null; double bt = 1e9;
		for (LivingEntity e : foes(l, p, from.add(dir.scale(max / 2)), max / 2 + 3)) {
			Vec3 c = mid(e).subtract(from); double t = Mth.clamp(c.dot(dir), 0, max);
			if (c.subtract(dir.scale(t)).length() < w + Math.max(e.getBbWidth(), e.getBbHeight() * .8) * .5 && t < bt) { bt = t; best = e; }
		}
		return best;
	}

	// ================================================================ 좌클릭: 시계바늘
	static void basic(ServerLevel l, ServerPlayer p, int step, float m, boolean fin) {
		Vec3 f = Fx.flatLook(p), side = new Vec3(-f.z, 0, f.x), from = p.getEyePosition().add(0, -.35, 0).add(side.scale(step == 1 ? .5 : -.35)).add(p.getLookAngle().scale(.9));
		Vec3 to = shoot(l, p, from, m, fin, true);
		St s = st(p);
		if (l.getGameTime() < s.echoEnd) for (int k = 1; k <= s.echoes; k++) {   // 과거의 나도 조금 늦게 따라 쏨
			int kk = k;
			Skills.run(l, p, a -> { if (a < kk * 5) return false; Snap q = back(s, kk * 8); if (q != null) shootAt(l, p, q.pos.add(0, 1.4, 0), to, m * .5F, fin, false); return true; });
		}
		Fx.sound(l, p.position(), fin ? SoundEvents.BELL_BLOCK : SoundEvents.AMETHYST_BLOCK_CHIME, fin ? .7F : .8F, fin ? 1.9F : 1.2F + step * .2F);
	}
	private static Snap back(St s, int ticks) { int i = s.past.size() - 1 - ticks / 2; int k = 0; for (Snap q : s.past) if (k++ == Math.max(0, i)) return q; return null; }

	private static Vec3 shoot(ServerLevel l, ServerPlayer p, Vec3 from, float m, boolean fin, boolean count) {
		Vec3 eye = p.getEyePosition(), dir = p.getLookAngle();
		HitResult h = l.clip(new ClipContext(eye, eye.add(dir.scale(22)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		double max = h.getType() == HitResult.Type.MISS ? 22 : h.getLocation().distanceTo(eye);
		LivingEntity e = seek(l, p, eye, dir, max, .45);
		Vec3 to = e != null ? mid(e) : eye.add(dir.scale(max));
		shootAt(l, p, from, to, m, fin, count);
		return to;
	}
	private static void shootAt(ServerLevel l, ServerPlayer p, Vec3 from, Vec3 to, float m, boolean fin, boolean count) {
		int fly = Math.max(1, (int) Math.round(from.distanceTo(to) / 4.5));
		send(l, HAND, from, to, fin ? 1.5F : 1F, count ? MINT : 0x4FB8C8, fly + 12, fly | (fin ? 256 : 0));
		Skills.run(l, p, a -> {
			if (a < fly) return false;
			int n = area(l, p, to, fin ? 2.8 : .9, (fin ? 7.2F : 3.8F) * m);
			if (n > 0 && count) pass(p, fin ? 2 : 1);
			Fx.burst(l, FxOptions.of(FxOptions.SPARK, fin ? GOLD : MINT, .35F, 8), to, fin ? 14 : 6, .2, .12);
			if (fin) Fx.sound(l, to, SoundEvents.AMETHYST_CLUSTER_BREAK, 1F, .9F);
			return true;
		});
	}

	// ================================================================ 우클릭: 황금 시계
	public static void golden(ServerLevel l, ServerPlayer p, float m0) {
		float m = m0 * strike(p); Vec3 c = aim(l, p, 24); double r = 5.5;
		send(l, GOLDEN, c, new Vec3(yaw(Fx.flatLook(p)), 0, 0), (float) r, GOLD, BEAT0 + BEAT * BEATS + 8, 0);
		Fx.sound(l, c, SoundEvents.BELL_RESONATE, 1.2F, 1.6F);
		Skills.run(l, p, a -> {
			int k = (a - BEAT0) / BEAT;
			if (a % 3 == 0) Fx.at(l, FxOptions.of(FxOptions.SPARK, 0xFFE3A0, .2F, 14).gravity(.06F), c.add(0, 3, 0));
			if (a >= BEAT0 && (a - BEAT0) % BEAT == 0 && k < BEATS) {
				boolean last = k == BEATS - 1;
				for (LivingEntity e : foes(l, p, c.add(0, .8, 0), last ? r + .8 : r)) { Fx.hurt(l, p, e, (last ? 9F : 4.2F) * m); slow(e, 26, 2); if (last) Fx.launch(e, 0, .45, 0); }
				Fx.sound(l, c, last ? SoundEvents.BELL_BLOCK : SoundEvents.NOTE_BLOCK_HAT.value(), last ? 1.4F : 1.6F, last ? .7F : 1.1F + (k % 2) * .25F);
				Fx.sound(l, c, SoundEvents.AMETHYST_BLOCK_RESONATE, .8F, 1F + k * .12F);
				CombatFxNet.shake(l, c, last ? 7 : 4, last ? .6F : .22F);
				if (last) Fx.burst(l, FxOptions.of(FxOptions.STAR, GOLD, .5F, 18), c.add(0, .6, 0), 26, 2.2, .16);
			}
			return a >= BEAT0 + BEAT * (BEATS - 1);
		});
	}

	// ================================================================ Z · X · C
	static boolean skill(ServerLevel l, ServerPlayer p, int slot, float m) {
		return switch (slot) { case 0 -> rewind(l, p, m); case 1 -> haste(l, p); default -> { SpellManager.add(new Stop(l, p, m * strike(p))); yield true; } };
	}

	/** 4초 전 자리와 체력으로 돌아감. 떠난 자리에는 부서진 현재가 남아 터짐 */
	private static boolean rewind(ServerLevel l, ServerPlayer p, float m0) {
		St s = st(p);
		if (s.past.size() < 8 || p.isPassenger()) { p.sendOverlayMessage(Component.literal(p.isPassenger() ? "탄 채로는 시간을 되감을 수 없습니다" : "아직 되감을 시간이 없습니다").withStyle(ChatFormatting.GRAY)); return false; }
		float m = m0 * strike(p); List<Snap> road = new ArrayList<>(s.past); s.past.clear();
		Vec3 left = p.position(); float best = 0; for (Snap q : road) best = Math.max(best, q.hp);
		float heal = Math.min(best - p.getHealth(), p.getMaxHealth() * .4F); int n = 8;
		p.setInvulnerableTime(18); p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 18, 4, false, false));
		face(l, left.add(0, 1.2, 0), 1.8F, MINT, 16, BACK); face(l, left.add(0, .1, 0), 3.4F, MINT, 18, FLAT | BACK);
		Fx.sound(l, left, SoundEvents.ENDERMAN_TELEPORT, .8F, 1.7F); Fx.sound(l, left, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F, .6F);
		Skills.run(l, p, a -> {
			if (a < 1) return false;
			Vec3 q = road.get(Math.max(0, road.size() - 1 - (road.size() - 1) * a / n)).pos;
			p.teleportTo(q.x, q.y, q.z); p.setDeltaMovement(Vec3.ZERO); p.syncVelocity = true; p.resetFallDistance();
			Fx.burst(l, FxOptions.of(FxOptions.STAR, MINT, .25F, 14), q.add(0, 1, 0), 3, .3, .02);
			if (a == 5) {   // 버려진 현재가 터짐
				send(l, SHARDS, left.add(0, 1, 0), Vec3.ZERO, 3.5F, MINT, 22, 0); area(l, p, left.add(0, 1, 0), 3.6, 9 * m); Fx.sound(l, left, SoundEvents.GLASS_BREAK, 1.2F, .8F); CombatFxNet.shake(l, left, 4, .35F);
			}
			if (a < n) return false;
			if (heal > 0) p.heal(heal);
			face(l, q.add(0, .1, 0), 2.4F, GOLD, 16, FLAT); Fx.sound(l, q, SoundEvents.BELL_BLOCK, .8F, 1.7F);
			return true;
		});
		return true;
	}

	/** 패시브 「멈춘 심장」: 쓰러지는 순간 4초 전으로. 되돌렸으면 true */
	public static final int HEART = 2400;
	public static boolean heart(ServerPlayer p) {
		St s = st(p); ServerLevel l = (ServerLevel) p.level(); long now = l.getGameTime();
		if (s.heart > now) return false;
		s.heart = now + HEART;
		Vec3 left = p.position(); float best = p.getMaxHealth() * .4F; Snap to = null;
		for (Snap q : s.past) { if (to == null) to = q; best = Math.max(best, q.hp); }
		p.setHealth(Math.min(p.getMaxHealth(), Math.max(1, best))); p.clearFire(); p.resetFallDistance();
		p.setInvulnerableTime(40); p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 4, false, false));
		face(l, left.add(0, 1.2, 0), 3.4F, MINT, 30, BACK); send(l, SHARDS, left.add(0, 1, 0), Vec3.ZERO, 5, MINT, 26, 0);
		for (LivingEntity e : foes(l, p, left, 8)) slow(e, 60, 4);
		if (to != null && !p.isPassenger() && to.pos.distanceToSqr(left) < 60 * 60) { p.teleportTo(to.pos.x, to.pos.y, to.pos.z); p.setDeltaMovement(Vec3.ZERO); p.syncVelocity = true; }
		s.past.clear();
		face(l, p.position().add(0, .1, 0), 3.6F, GOLD, 40, FLAT | BACK);
		Fx.sound(l, p.position(), SoundEvents.BELL_RESONATE, 1.6F, .5F); Fx.sound(l, p.position(), SoundEvents.TOTEM_USE, .8F, 1.5F); Fx.sound(l, left, SoundEvents.GLASS_BREAK, 1.2F, .7F);
		p.sendOverlayMessage(Component.literal("⌛ 멈춘 심장: 쓰러지기 전으로 돌아왔습니다 (다시 쓰려면 2분)").withStyle(st -> st.withColor(MINT).withBold(true)));
		return true;
	}

	/** 내 시간만 빨리 흐르게: 이동·공격 속도, 다른 기술의 남은 대기시간 절반. 가까운 아군도 조금 */
	private static boolean haste(ServerLevel l, ServerPlayer p) {
		float k = strike(p) > 1 ? .3F : .5F; int t = 160;
		p.addEffect(new MobEffectInstance(MobEffects.SPEED, t, 2, false, false, true)); p.addEffect(new MobEffectInstance(MobEffects.HASTE, t, 2, false, false, true)); p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, t, 0, false, false, true));
		send(l, HASTE, p.position(), Vec3.ZERO, 1F, MINT, t, p.getId());
		for (Player o : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(8))) if (o != p && !o.isSpectator() && !com.elementalweapons.world.sky.ArenaDuel.opponents(p, o)) {
			o.addEffect(new MobEffectInstance(MobEffects.SPEED, t, 1, false, false, true)); o.addEffect(new MobEffectInstance(MobEffects.STRENGTH, t, 0, false, false, true));
			send(l, HASTE, o.position(), Vec3.ZERO, .8F, GOLD, t, o.getId());
		}
		Skills.hasten(p, WeaponType.CLOCK, 1, k); JobSkills.hasten(p, k); com.elementalweapons.spell.GrandSkill.hasten(p, .7F);
		face(l, p.position().add(0, .1, 0), 4, MINT, 24, FLAT);
		Fx.sound(l, p.position(), SoundEvents.BEACON_POWER_SELECT, 1F, 1.7F); Fx.sound(l, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 1.8F);
		return true;
	}

	// ---------------- 붙잡아 멈추기 (시간 정지·궁극기가 같이 씀) ----------------
	private static final Set<UUID> HELD = new HashSet<>();
	static final class Hold {
		private record One(LivingEntity e, Vec3 at, float hp, boolean ai) {}
		private final Map<UUID, One> in = new HashMap<>();
		/** 이 적을 멈춤. 보스와 사람은 느려지기만 함 */
		void grab(LivingEntity e) {
			if (e instanceof ElementalBoss || e instanceof Player || !(e instanceof Mob mob)) { slow(e, 12, 3); return; }
			if (in.containsKey(e.getUUID()) || HELD.contains(e.getUUID())) return;
			boolean ai = !mob.isNoAi(); HELD.add(e.getUUID());
			if (ai) { mob.addTag(FROZEN); mob.setNoAi(true); }
			in.put(e.getUUID(), new One(e, e.position(), e.getHealth(), ai));
		}
		void keep(double up) {
			for (One o : in.values()) if (o.e.isAlive()) {
				o.e.setDeltaMovement(Vec3.ZERO); o.e.resetFallDistance();
				if (up > 0 && o.e.level().noCollision(o.e, o.e.getBoundingBox().move(o.at.add(0, up, 0).subtract(o.e.position())))) o.e.teleportTo(o.at.x, o.at.y + up, o.at.z);
			}
		}
		float dealt(LivingEntity e) { One o = in.get(e.getUUID()); return o == null ? 0 : Math.max(0, o.hp - e.getHealth()); }
		void free() {
			for (One o : in.values()) { HELD.remove(o.e.getUUID()); if (o.ai && o.e instanceof Mob m) { m.setNoAi(false); m.removeTag(FROZEN); } }
			in.clear();
		}
	}

	/** 시간 정지: 둥근 막 안의 적과 적의 투사체가 멈추고, 풀릴 때 그동안 준 피해가 한꺼번에 터짐 */
	private static final class Stop extends Spell {
		private static final int DUR = 80; private static final double R = 7;
		private final Vec3 c; private final float m; private final Hold hold = new Hold();
		private final Map<Projectile, Vec3> shots = new HashMap<>();
		Stop(ServerLevel l, ServerPlayer p, float m) {
			super(l, p); this.m = m; c = aim(l, p, 14);
			send(l, DOME, c, new Vec3(yaw(Fx.flatLook(p)), 0, 0), (float) R, MINT, DUR + 10, DUR);
			Fx.sound(l, c, SoundEvents.BEACON_DEACTIVATE, 1.4F, 1.4F); Fx.sound(l, c, SoundEvents.BELL_RESONATE, 1.4F, .6F); CombatFxNet.shake(l, c, 6, .35F);
		}
		@Override protected boolean update() {
			if (age >= 4 && age < DUR) {
				for (LivingEntity e : foes(level, caster, c, R)) hold.grab(e);
				for (Projectile q : level.getEntitiesOfClass(Projectile.class, new AABB(c, c).inflate(R), q -> q.position().distanceTo(c) < R && !(q.getOwner() instanceof Player))) shots.putIfAbsent(q, q.position());
				for (var q : shots.entrySet()) if (q.getKey().isAlive()) { q.getKey().setNoGravity(true); q.getKey().setDeltaMovement(Vec3.ZERO); q.getKey().setPos(q.getValue()); q.getKey().needsSync = true; }
				hold.keep(0);
				if (age % 20 == 4) Fx.sound(level, c, SoundEvents.NOTE_BLOCK_HAT.value(), 1.2F, .7F);
			}
			if (age < DUR) return false;
			Map<LivingEntity, Float> stored = new HashMap<>();
			for (LivingEntity e : foes(level, caster, c, R + .5)) stored.put(e, Math.min(60 * m, hold.dealt(e) * .4F));
			hold.free();
			for (var e : stored.entrySet()) { Fx.hurt(level, caster, e.getKey(), 14 * m + e.getValue()); Vec3 d = e.getKey().position().subtract(c).multiply(1, 0, 1).normalize(); Fx.launch(e.getKey(), d.x * .5, .4, d.z * .5); }
			for (Projectile q : shots.keySet()) if (q.isAlive()) { Fx.burst(level, FxOptions.of(FxOptions.SPARK, MINT, .3F, 10), q.position(), 6, .1, .1); q.discard(); }
			shots.clear();
			send(level, SHARDS, c.add(0, 2, 0), Vec3.ZERO, (float) R, MINT, 26, 0); Vfx.ring(level, c.add(0, .3, 0), 1, (float) R + 3, 1.2F, .8F, MINT, 14, true);
			Fx.sound(level, c, SoundEvents.GLASS_BREAK, 1.8F, .6F); Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE, 1F, 1.5F); CombatFxNet.shake(level, c, 8, .7F);
			return true;
		}
		@Override protected void onEnd() { hold.free(); for (Projectile q : shots.keySet()) if (q.isAlive()) q.discard(); }
	}

	// ================================================================ Shift+우클릭: 크로노스의 종언
	/** 톱니가 도착하는 때 (ChronoFx와 같이 씀) */
	public static final int[] GEAR = {50, 59, 68, 77, 86, 95, 104};
	public static final int DARK0 = 138, BREAK = 152, RIFT = 184;

	public static final class Doom extends Spell {
		private final Vec3 c; private final float m; private final Hold hold = new Hold(); private final Set<LivingEntity> swept = new HashSet<>();
		public Doom(ServerLevel l, Player p) {
			super(l, p);
			Vec3 f = Fx.flatLook(p); c = ground(l, p.position().add(f.scale(9)).add(0, 1, 0));
			m = SkillInfo.tierMult(SkillInfo.tier(com.elementalweapons.growth.ModGrowth.get(p).level())) * (p instanceof ServerPlayer sp ? strike(sp) : 1);
			send(l, ULT, c, new Vec3(yaw(f), p.getId(), 0), DOOM_R, MINT, DOOM + 6, 0);
			CombatFxNet.night(l, c, 70, DOOM + 24, 0x0E3A38);
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, DOOM, 4, false, false)); slow(p, DOOM - 14, 5);
			Fx.sound(l, c, SoundEvents.BELL_RESONATE, 2F, .5F); Fx.sound(l, c, SoundEvents.WARDEN_SONIC_CHARGE, 1.2F, .7F);
		}
		@Override protected boolean update() {
			int t = age;
			if (t >= 6 && t <= 22 && t % 3 == 0) for (LivingEntity e : foes(level, caster, c, DOOM_R)) if (swept.add(e)) Fx.hurt(level, caster, e, 6 * m);
			if (t == 8) { Fx.sound(level, c, SoundEvents.PLAYER_ATTACK_SWEEP, 2F, .5F); CombatFxNet.shake(level, c, 13, .5F); }
			if (t >= 18 && t < BREAK) {
				if (t % 4 == 2) for (LivingEntity e : foes(level, caster, c.add(0, 1, 0), DOOM_R)) hold.grab(e);
				double u = Math.min(1, (t - 18) / 40.0); hold.keep(1.6 * u * u * (3 - 2 * u));
			}
			for (int i = 0; i < GEAR.length; i++) if (t == GEAR[i]) {
				Fx.sound(level, c, SoundEvents.ANVIL_LAND, .9F, .7F + i * .1F); Fx.sound(level, c, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, .7F + i * .12F);
				CombatFxNet.shake(level, c, 12, i == GEAR.length - 1 ? .6F : .3F); area(level, caster, c.add(0, 1.5, 0), DOOM_R, 3.2F * m);
			}
			if (t > 106 && t < DARK0 && (DARK0 - t) % Math.max(2, (DARK0 - t) / 5) == 0) Fx.sound(level, c, SoundEvents.NOTE_BLOCK_HAT.value(), 2F, t % 2 == 0 ? .8F : 1.1F);
			if (t == DARK0) Fx.sound(level, c, SoundEvents.BELL_BLOCK, 2.5F, .5F);
			if (t == BREAK) {
				hold.free();
				for (LivingEntity e : foes(level, caster, c.add(0, 1.5, 0), DOOM_R + 1)) { Fx.hurt(level, caster, e, 40 * m); Vec3 d = e.position().subtract(c).multiply(1, 0, 1).normalize(); Fx.launch(e, d.x * .9, .6, d.z * .9); }
				Fx.sound(level, c, SoundEvents.GLASS_BREAK, 2.5F, .5F); Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE, 2.5F, .6F); Fx.sound(level, c, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5F, .8F); CombatFxNet.shake(level, c, 20, 1F);
			}
			if (t > BREAK + 4 && t <= RIFT - 4 && t % 4 == 0) {
				for (LivingEntity e : foes(level, caster, c.add(0, 1.5, 0), DOOM_R)) { Fx.hurt(level, caster, e, 3.2F * m); if (!(e instanceof ElementalBoss)) { Vec3 d = c.subtract(e.position()).multiply(.08, 0, .08); Fx.launch(e, d.x, .05, d.z); } }
				Fx.sound(level, c, SoundEvents.WARDEN_HEARTBEAT, 2F, .6F);
			}
			return t >= DOOM;
		}
		@Override protected void onEnd() { hold.free(); }
	}

	// ================================================================ V: 전직 기술
	static boolean job(ServerLevel l, ServerPlayer p, int branch, boolean awake, float m0) {
		float m = m0 * strike(p); St s = st(p);
		if (branch == 1) {   // 과거의 나: 10초 동안 지나간 내가 따라다니며 평타를 함께 침
			int t = 200; s.echoes = awake ? 3 : 2; s.echoEnd = l.getGameTime() + t;
			send(l, GHOST, p.position(), new Vec3(s.echoes, 8, 0), 1, MINT, t, p.getId());
			face(l, p.position().add(0, 1.2, 0), 2, MINT, 20, BACK); area(l, p, p.position().add(0, 1, 0), 4.5, 8 * m);
			Fx.sound(l, p.position(), SoundEvents.ENDERMAN_TELEPORT, .8F, .7F); Fx.sound(l, p.position(), SoundEvents.BELL_RESONATE, 1.2F, 1.2F);
			return true;
		}
		Vec3 c = aim(l, p, 20); double r = awake ? 8.5 : 7; int pour = 60;   // 모래시계 붕괴
		send(l, GLASS, c, new Vec3(yaw(Fx.flatLook(p)), 0, 0), (float) r, GOLD, pour + 30, pour);
		Fx.sound(l, c, SoundEvents.BELL_RESONATE, 1.4F, .7F);
		Skills.run(l, p, a -> {
			if (a >= 8 && a < pour) {
				if (a % 6 == 2) Fx.sound(l, c, SoundEvents.SAND_FALL, 1.2F, .8F + a / 90F);
				if (a % 10 == 0) for (LivingEntity e : foes(l, p, c.add(0, 1, 0), r)) { Fx.hurt(l, p, e, 2.6F * m); slow(e, 16, 1 + a / 20); if (!(e instanceof ElementalBoss)) { Vec3 d = c.subtract(e.position()).multiply(1, 0, 1); if (d.length() > 1.5) { d = d.normalize().scale(.22); Fx.launch(e, d.x, .08, d.z); } } }
				return false;
			}
			if (a < pour) return false;
			for (LivingEntity e : foes(l, p, c.add(0, 1, 0), r)) { Fx.hurt(l, p, e, (awake ? 28 : 21) * m); Vec3 d = e.position().subtract(c).multiply(1, 0, 1).normalize(); Fx.launch(e, d.x * .7, .5, d.z * .7); }
			Vfx.ring(l, c.add(0, .3, 0), 1, (float) r + 2, 1.4F, .9F, GOLD, 16, true); Fx.burst(l, FxOptions.of(FxOptions.STAR, GOLD, .45F, 24).gravity(.03F), c.add(0, 3, 0), 40, 1.6, .24);
			Fx.sound(l, c, SoundEvents.GLASS_BREAK, 2F, .6F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1.4F, .9F); CombatFxNet.shake(l, c, 9, .8F);
			return true;
		});
		return true;
	}
	/** 과거의 나가 지금 함께 있는지 (자동 시험용) */
	public static int echoes(Player p) { St s = ST.get(p.getUUID()); return s != null && p.level().getGameTime() < s.echoEnd ? s.echoes : 0; }
	/** 지금 멈춰 있는 적 수 (자동 시험용) */
	public static int held() { return HELD.size(); }
}
