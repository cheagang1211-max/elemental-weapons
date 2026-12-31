package com.elementalweapons.mob;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.BossFx;
import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.boss.PosedEntity;
import com.elementalweapons.item.Element;
import com.elementalweapons.spell.Fx;

/** 속성 적대 몹 (근접/원거리/비행/추적자) */
public class ElementalMob extends Monster implements PosedEntity {
	private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(ElementalMob.class, EntityDataSerializers.INT);
	public static final Map<EntityType<?>, MobDef> DEFS = new HashMap<>();

	private MobDef def;
	private Vec3 home;
	private int cooldown = 40;
	private static final class Orb { Vec3 pos, vel; int life; Orb(Vec3 p, Vec3 v) { pos = p; vel = v; life = 50; } }
	private final List<Orb> orbs = new ArrayList<>();
	private static final class Strike { final Vec3 pos; int t; Strike(Vec3 p) { pos = p; t = 22; } }
	private final List<Strike> strikes = new ArrayList<>();
	private int dashTicks, windup;
	private boolean dashHit;

	public ElementalMob(EntityType<? extends ElementalMob> type, Level level) {
		super(type, level);
		if (def().kind() == MobDef.Kind.FLYING) this.setNoGravity(true);
		this.xpReward = 10;
	}

	public static AttributeSupplier.Builder attributes(MobDef d) {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, d.health())
				.add(Attributes.ATTACK_DAMAGE, d.damage())
				.add(Attributes.MOVEMENT_SPEED, d.speed())
				.add(Attributes.FLYING_SPEED, 0.6)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	public MobDef def() {
		if (def == null) def = DEFS.get(this.getType());
		return def;
	}

	public Element element() { return def().element(); }

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(POSE, 0);
	}
	@Override public int getAttackPose() { return this.entityData.get(POSE); }
	@Override public boolean isFloatingBoss() { return def().kind() == MobDef.Kind.FLYING; }

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		if (def().kind() == MobDef.Kind.RANGED || def().kind() == MobDef.Kind.CASTER) {
			this.goalSelector.addGoal(2, new KeepDistanceGoal(this));   // 원거리: 거리를 두고 쏨 (붙으면 물러남)
			this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.9));
		} else if (def().kind() != MobDef.Kind.FLYING) {
			this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
			this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.9));
		}
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof Player p) ElementFx.onHit(element(), p);
		return hit;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.getTarget() != null && this.tickCount % 5 == 0 && com.elementalweapons.world.sky.SafeTown.in(this.getTarget())) this.setTarget(null);   // 마을로 들어간 상대는 쫓지 않음
		LivingEntity target = this.getTarget();
		if (cooldown > 0) cooldown--;
		if (this.tickCount % 10 == 0) this.entityData.set(POSE, 0);
		switch (def().kind()) {
			case FLYING -> fly(level, target);
			case RANGED -> {
				if (target != null && cooldown == 0 && this.distanceToSqr(target) < 16 * 16 && this.getSensing().hasLineOfSight(target)) {
					Vec3 from = this.position().add(0, getBbHeight() * 0.7, 0);
					Vec3 dir = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from).normalize();
					orbs.add(new Orb(from, dir.scale(0.6)));
					Fx.sound(level, from, SoundEvents.BLAZE_SHOOT, 0.8F, 1.6F);
					this.entityData.set(POSE, 1);
					cooldown = 45;
				}
			}
			case STALKER -> {
				if (target != null && cooldown == 0 && this.distanceToSqr(target) > 5 * 5 && this.distanceToSqr(target) < 20 * 20) {
					Vec3 look = target.getLookAngle();
					Vec3 flat = new Vec3(look.x, 0, look.z);
					Vec3 behind = target.position().subtract((flat.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : flat.normalize()).scale(2.0));
					// 대상 발 높이 근처의 안전한 땅에만 (허공·벽 속으로 순간이동하지 않음)
					Vec3 g = BossFx.groundNear(level, behind.x, behind.z, target.getY(), 3);
					if (g != null && !SafeSpawn.place(level, this, g, 1)) g = null;   // 몸이 들어갈 자리가 아니면 취소
					if (g != null) {
						Fx.burst(level, ElementFx.particle(element()), this.position().add(0, 1, 0), 20, 0.5, 0.05);
						this.teleportTo(getX(), getY(), getZ());
						this.getNavigation().stop();
						Fx.sound(level, g, SoundEvents.ENDERMAN_TELEPORT, 1.0F, 0.8F);
						cooldown = 100;
					} else cooldown = 20;
				}
			}
			case CHARGER -> charge(level, target);
			case SLAMMER -> slam(level, target);
			case CASTER -> {
				if (target != null && cooldown == 0 && this.distanceToSqr(target) < 18 * 18 && this.getSensing().hasLineOfSight(target)) {
					Vec3 g = BossFx.groundNear(level, target.getX(), target.getZ(), target.getY(), 3);
					strikes.add(new Strike(g != null ? g : target.position()));
					Fx.sound(level, position(), SoundEvents.EVOKER_PREPARE_ATTACK, 0.8F, 1.4F);
					this.entityData.set(POSE, 1);
					cooldown = 70;
				}
			}
			default -> { }
		}
	}

	/** 돌진 몹: 거리를 벌린 대상에게 빠르게 들이받음 */
	private void charge(ServerLevel level, LivingEntity target) {
		if (dashTicks > 0) {
			dashTicks--;
			this.entityData.set(POSE, 2);
			Fx.burst(level, ElementFx.particle(element()), position().add(0, getBbHeight() * 0.5, 0), 3, 0.3, 0.02);
			if (!dashHit && target != null && this.distanceToSqr(target) < 2.2 * 2.2) {
				dashHit = true;
				if (this.doHurtTarget(level, target)) {
					Vec3 d = target.position().subtract(position()).multiply(1, 0, 1);
					if (d.lengthSqr() > 1e-4) Fx.launch(target, d.normalize().x * 1.1, 0.35, d.normalize().z * 1.1);
				}
			}
			return;
		}
		if (target == null || cooldown > 0 || !onGround()) return;
		double d2 = this.distanceToSqr(target);
		if (d2 < 4 * 4 || d2 > 14 * 14 || !this.getSensing().hasLineOfSight(target)) return;
		Vec3 dir = target.position().subtract(position()).multiply(1, 0, 1).normalize();
		this.getNavigation().stop();
		this.setDeltaMovement(dir.x * 1.25, 0.28, dir.z * 1.25);
		float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F;
		setYRot(yaw); setYBodyRot(yaw); setYHeadRot(yaw);
		Fx.sound(level, position(), SoundEvents.RAVAGER_ROAR, 0.6F, 1.6F);
		dashTicks = 12; dashHit = false; cooldown = 90;
	}

	/** 내려찍기 몹: 가까이 오면 힘을 모았다가 주변을 강타 */
	private void slam(ServerLevel level, LivingEntity target) {
		if (windup > 0) {
			windup--;
			this.entityData.set(POSE, 2);
			this.getNavigation().stop();
			if (windup % 2 == 0) BossFx.warnRing(level, position().add(0, 0.1, 0), 4.0, BossFx.WARN_RED, tickCount * 0.3);
			if (windup == 0) {
				Vec3 c = position();
				ElementFx.impact(level, element(), c, 4);
				ElementFx.radial(level, ElementFx.particle(element()), c.add(0, 0.2, 0), 24, 0.35, 0.05);
				Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 1.3F);
				for (Player p : BossFx.players(level, c, 4.0)) {
					p.hurtServer(level, level.damageSources().mobAttack(this), (float) (def().damage() * 1.3));
					ElementFx.onHit(element(), p);
					Fx.launch(p, 0, 0.55, 0);
				}
				cooldown = 80;
			}
			return;
		}
		if (target != null && cooldown == 0 && onGround() && this.distanceToSqr(target) < 3.5 * 3.5) {
			windup = 16;
			Fx.sound(level, position(), SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.6F);
		}
	}

	/** 비행 몹: 대상 위를 맴돌다가 급강하 */
	private void fly(ServerLevel level, LivingEntity target) {
		Vec3 want;
		double speed = 0.3;
		if (target == null) {
			if (home == null) home = position();
			if (this.tickCount % 60 == 0 || this.getDeltaMovement().lengthSqr() < 1.0E-3) {
				// 땅이 있는 곳 위로만 떠다님 (하늘섬 밖 허공으로 내려가 떨어지지 않게). 집에서 너무 멀면 돌아옴
				Vec3 c = position().distanceToSqr(home) > 20 * 20 ? home : position();
				Vec3 dest = null;
				for (int i = 0; i < 6 && dest == null; i++) {
					Vec3 g = BossFx.groundNear(level, c.x + (getRandom().nextDouble() - 0.5) * 16, c.z + (getRandom().nextDouble() - 0.5) * 16, getY() - 5, 8);
					if (g != null) dest = g.add(0, 4 + getRandom().nextInt(4), 0);
				}
				if (dest == null) dest = home.add(0, 3, 0);
				this.setDeltaMovement(dest.subtract(position()).normalize().scale(0.15));
			}
			Vec3 v = getDeltaMovement();
			if (v.horizontalDistanceSqr() > 1.0E-4) { float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F; setYRot(yaw); setYBodyRot(yaw); }
			return;
		}
		if (cooldown > 15) {
			double a = this.tickCount * 0.05;
			want = target.position().add(Math.cos(a) * 5, 5, Math.sin(a) * 5);
		} else {
			want = target.position().add(0, 0.5, 0); // 급강하
			speed = 0.7;
			this.entityData.set(POSE, 2);
			if (this.distanceToSqr(target) < 2.5 * 2.5) {
				this.doHurtTarget(level, target);
				cooldown = 60;
			}
		}
		Vec3 d = want.subtract(position());
		Vec3 v = d.lengthSqr() > speed * speed ? d.normalize().scale(speed) : d;
		this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(v.scale(0.4)));
		float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
		this.setYRot(yaw);
		this.setYBodyRot(yaw);
	}

	private int stuckTicks;

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.tickCount % 4 == 0 && this.isAlive()) { com.elementalweapons.world.sky.SafeTown.repel(this); if (this.isRemoved()) return; }
		// 블록에 끼었으면 (소환 위치·순간이동·블록 설치 등) 가까운 빈 자리로 빼냄
		if (this.tickCount % 5 == 0 && this.isAlive()) {
			stuckTicks = SafeSpawn.stuck(level, this) ? stuckTicks + 5 : 0;
			if (stuckTicks >= 10) { SafeSpawn.place(level, this, this.position(), 4); stuckTicks = 0; }
		}
		strikes.removeIf(st -> {
			st.t--;
			BossFx.warnRing(level, st.pos.add(0, 0.1, 0), 2.5, BossFx.WARN_YELLOW, st.t * 0.4);
			if (st.t % 4 == 0) ElementFx.groundRing(level, ElementFx.color(element()), st.pos.add(0, 0.05, 0), 2.5, 0F, 6);
			if (st.t > 0) return false;
			ElementFx.impact(level, element(), st.pos, 2.5);
			for (double y = 0; y < 6; y += 0.5) Fx.at(level, ElementFx.particle(element()), st.pos.add(0, y, 0));
			Fx.sound(level, st.pos, SoundEvents.EVOKER_CAST_SPELL, 0.9F, 1.2F);
			for (Player p : BossFx.players(level, st.pos, 2.5)) {
				p.hurtServer(level, level.damageSources().mobAttack(this), (float) (def().damage() * 1.4));
				ElementFx.onHit(element(), p);
			}
			return true;
		});
		if (orbs.isEmpty()) return;
		orbs.removeIf(o -> {
			o.pos = o.pos.add(o.vel);
			o.life--;
			ElementFx.orb(level, element(), o.pos, 0.25);
			List<Player> hit = BossFx.players(level, o.pos, 1.0);
			BlockPos bp = BlockPos.containing(o.pos);
			boolean ground = !level.getBlockState(bp).getCollisionShape(level, bp).isEmpty();   // 풀·꽃·물은 통과
			if (!hit.isEmpty() || ground || o.life <= 0) {
				for (Player p : hit) {
					p.hurtServer(level, level.damageSources().mobAttack(this), (float) def().damage());
					ElementFx.onHit(element(), p);
				}
				Fx.burst(level, ElementFx.particle(element()), o.pos, 8, 0.3, 0.05);
				return true;
			}
			return false;
		});
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
		return def().kind() != MobDef.Kind.FLYING && super.causeFallDamage(distance, multiplier, source);
	}

	/** 원거리 몹: 대상과 6~12칸 거리 유지 (가까우면 물러나고, 멀면 다가감) */
	static final class KeepDistanceGoal extends net.minecraft.world.entity.ai.goal.Goal {
		private final ElementalMob mob;
		KeepDistanceGoal(ElementalMob mob) { this.mob = mob; this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK)); }
		@Override public boolean canUse() { return mob.getTarget() != null && mob.getTarget().isAlive(); }
		@Override public boolean canContinueToUse() { return canUse(); }
		@Override public boolean requiresUpdateEveryTick() { return true; }
		@Override public void stop() { mob.getNavigation().stop(); }
		@Override public void tick() {
			LivingEntity t = mob.getTarget();
			if (t == null) return;
			mob.getLookControl().setLookAt(t, 30, 30);
			double d = mob.distanceTo(t);
			if (d < 6) {
				Vec3 away = mob.position().subtract(t.position()).multiply(1, 0, 1);
				away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
				Vec3 dest = mob.position().add(away.scale(5));
				if (mob.tickCount % 10 == 0) mob.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.2);
			} else if (d > 12 || !mob.getSensing().hasLineOfSight(t)) {
				if (mob.tickCount % 10 == 0) mob.getNavigation().moveTo(t, 1.0);
			} else mob.getNavigation().stop();
		}
	}
}
