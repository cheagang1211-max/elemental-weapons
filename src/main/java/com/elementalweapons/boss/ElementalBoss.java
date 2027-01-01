package com.elementalweapons.boss;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.item.Element;

/**
 * 모든 보스의 공통 기반.
 *
 *  - 큰 숫자 체력(long): 바닐라 체력은 항상 가득 채워 두고, 실제 체력은 bigHealth로 관리
 *  - 보스바: 이름 + "현재 체력 / 최대 체력" 숫자 표시
 *  - 페이즈: 체력 66% / 33% 아래로 내려가면 2, 3 페이즈
 *  - 패턴 실행기: 쉬는 시간 → 패턴 하나 골라 실행 → 쉬는 시간 ...
 *  - 공중에 떠서 대상 주위를 맴돌며 이동
 */
public abstract class ElementalBoss extends Monster {
	private static final EntityDataAccessor<Integer> ATTACK_POSE =
			SynchedEntityData.defineId(ElementalBoss.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ACTION =
			SynchedEntityData.defineId(ElementalBoss.class, EntityDataSerializers.INT);
	private int actionSeq;

	protected final ServerBossEvent bossBar;
	private long bigHealth;
	/** 도전한 일행에 맞춘 체력 배율 (1 이상) */
	private double vigor = 1;
	private int phase = 1;

	private BossPattern current = null;
	private BossPattern last = null;
	private int patternTick = 0;
	private int restTicks = 60;
	private boolean defeated = false;
	/** 진단용: AI가 몇 번 실행됐는지 */
	public int debugAiSteps = 0;
	public String debugState = "";
	/** 테스트 전용 강제 표적 (실제 게임에서는 항상 null) */
	public LivingEntity debugForcedTarget = null;

	protected ElementalBoss(EntityType<? extends ElementalBoss> type, Level level) {
		super(type, level);
		this.bossBar = new ServerBossEvent(UUID.randomUUID(), Component.literal(""), barColor(), BossEvent.BossBarOverlay.NOTCHED_10);
		this.bossBar.setDarkenScreen(true);
		this.bigHealth = maxBigHealth();
		this.setNoGravity(true);
		this.setPersistenceRequired();
		this.xpReward = 1000;
		updateBossBar();
	}

	// ===== 각 보스가 정하는 것 =====
	public abstract Element element();
	/** 두 번째 속성 (혼합 속성 보스). 없으면 null */
	public Element secondaryElement() { return null; }
	/** 기본 체력 (권장 레벨의 한 사람 기준) */
	public abstract long maxBigHealth();
	/** 권장 레벨 */
	public int recommendedLevel() { return 15; }
	/** 실제 최대 체력 = 기본 체력 x 일행 배율 */
	public long fullHealth() { return Math.round(maxBigHealth() * vigor); }
	/** 일행 배율: 권장 레벨을 넘긴 만큼의 1.5제곱 x 한 사람 늘 때마다 +60% */
	public static double vigorFor(int recommended, int level, int party) { return Math.max(1, Math.pow(level / (double) recommended, 1.5)) * (1 + .6 * (Math.max(1, party) - 1)); }
	/** 싸움 시작: 일행 가운데 가장 높은 레벨과 사람 수에 맞춰 체력을 정하고 가득 채움 */
	public void challenge(List<ServerPlayer> party) {
		int top = 1; for (ServerPlayer p : party) top = Math.max(top, com.elementalweapons.growth.ModGrowth.get(p).level());
		vigor = vigorFor(recommendedLevel(), top, party.size()); bigHealth = fullHealth(); updateBossBar();
	}
	public abstract Component bossName();
	protected abstract BossEvent.BossBarColor barColor();
	protected abstract List<BossPattern> patterns();
	/** 쓰러졌을 때 보상 */
	protected abstract void dropRewards(ServerLevel level);
	/** 페이즈가 바뀔 때 (연출, 대사 등) */
	protected void onPhaseChange(ServerLevel level, int newPhase) {}
	/** 패턴 사이 쉬는 시간 (틱) */
	protected int restTime(int phase) {
		return switch (phase) { case 1 -> 50; case 2 -> 35; default -> 22; };
	}
	/** 대상과 유지할 거리, 높이 */
	protected double hoverDistance() { return 7.0; }
	protected double hoverHeight() { return 3.5; }
	protected double moveSpeed() { return 0.28 + phase * 0.04; }

	// ===== 큰 숫자 체력 =====
	public long getBigHealth() { return bigHealth; }
	public int getPhase() { return phase; }

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.isDeadOrDying() || amount <= 0) return false;
		// /kill 같은 무조건 피해는 그대로
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.hurtServer(level, source, amount);
		}
		if (this.isInvulnerableTo(level, source)) return false;

		Entity attacker = source.getEntity();
		BigDamage.Result result = BigDamage.compute(this, attacker, amount, this.getRandom());
		if (BossFight.shielded(this)) {
			result = new BigDamage.Result(Math.max(1, result.damage() / 10), result.affinity(), result.attackElement());
			com.elementalweapons.spell.Fx.burst(level, ElementFx.dust(element(), 1.4F), this.position().add(0, this.getBbHeight() * 0.5, 0), 12, this.getBbWidth() * 0.6, 0.02);
		}

		// 바닐라 쪽은 맞는 연출/어그로만 (체력은 다시 가득)
		super.hurtServer(level, source, 0.01F);
		this.setHealth(this.getMaxHealth());

		bigHealth = Math.max(0, bigHealth - result.damage());
		if (attacker instanceof Player p) {
			p.sendOverlayMessage(BossFight.shielded(this)
					? BigDamage.hitMessage(result).copy().append(Component.literal("  🛡 수정 탑 보호막: 피해 -90%").withStyle(ChatFormatting.AQUA))
					: BigDamage.hitMessage(result));
		}
		updateBossBar();
		checkPhase(level);

		if (bigHealth <= 0) defeat(level, source);
		return true;
	}

	/** 체력 0: 보상을 직접 떨어뜨리고 쓰러짐 (바닐라 전리품 경로에 의존하지 않음) */
	private void defeat(ServerLevel level, DamageSource source) {
		if (defeated) return;
		defeated = true;
		dropRewards(level);
		com.elementalweapons.growth.ModGrowth.bossKilled(level, this);
		Component msg = Component.literal("☆ ").withStyle(ChatFormatting.GOLD)
				.append(bossName().copy())
				.append(Component.literal(" 을(를) 쓰러뜨렸다!").withStyle(ChatFormatting.GOLD));
		for (ServerPlayer p : level.players()) {
			if (p.distanceToSqr(this) < 128 * 128) p.sendSystemMessage(msg);
		}
		bossBar.removeAllPlayers();
		// 쓰러짐 연출: 거대한 결정 고리 두 겹 + 속성 폭발
		Vec3 g = com.elementalweapons.boss.BossFx.ground(level, getX(), getZ());
		if (Math.abs(g.y - getY()) > 6) g = position();
		com.elementalweapons.spell.VisualFx.spawn(level, 15, element(), g, 40, 2.2F);
		com.elementalweapons.spell.VisualFx.spawn(level, 15, element(), g, 30, 1.2F);
		ElementFx.impact(level, element(), g, 8);
		com.elementalweapons.spell.Fx.sphere(level, ElementFx.dust(element(), 2.4F), position().add(0, getBbHeight() * 0.5, 0), getBbHeight() * 0.7, 200);
		this.setHealth(0.0F);
		this.die(source);
	}

	/** 개발/테스트용: 플레이어 없이 큰 숫자 피해를 직접 줌 */
	public void debugDamage(ServerLevel level, long amount) {
		bigHealth = Math.max(0, bigHealth - amount);
		updateBossBar();
		checkPhase(level);
		if (bigHealth <= 0) defeat(level, level.damageSources().generic());
	}

	private void checkPhase(ServerLevel level) {
		double ratio = (double) bigHealth / fullHealth();
		int newPhase = ratio > 0.66 ? 1 : ratio > 0.33 ? 2 : 3;
		if (newPhase > phase) {
			phase = newPhase;
			playMotion(62);
			onPhaseChange(level, phase);
		}
	}

	protected void updateBossBar() {
		float progress = (float) ((double) bigHealth / fullHealth());
		bossBar.setProgress(Mth.clamp(progress, 0.0F, 1.0F));
		bossBar.setName(bossName().copy()
				.append(Component.literal("   " + BigDamage.big(bigHealth) + " / " + BigDamage.big(fullHealth()))
						.withStyle(ChatFormatting.WHITE)));
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossBar.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	// ===== 저장 =====
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putLong("BigHealth", bigHealth);
		output.putDouble("Vigor", vigor);
		output.putInt("Phase", phase);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		vigor = Math.max(1, input.getDoubleOr("Vigor", 1));
		bigHealth = Math.min(fullHealth(), input.getLongOr("BigHealth", fullHealth()));
		phase = input.getIntOr("Phase", 1);
		updateBossBar();
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	// ===== 애니메이션용 공격 자세 (클라이언트와 동기화) =====
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ATTACK_POSE, 0);
		builder.define(ACTION, 0);
	}

	public int getAttackPose() { return this.entityData.get(ATTACK_POSE); }
	protected void setAttackPose(int pose) {
		if (pose > 0 && pose != getAttackPose()) playMotion(pickMotion(pose));
		this.entityData.set(ATTACK_POSE, pose);
	}
	public int getMotionAction() { return this.entityData.get(ACTION); }
	/** 동작 재생 (번호는 client/anim/BossClips 참고) */
	public void playMotion(int id) { this.entityData.set(ACTION, (++actionSeq << 8) | (id & 255)); }
	/** 기술(패턴)·보스 종류·페이즈마다 다른 동작: 시전 0~15, 돌진 16~27, 방출 28~43 */
	private int pickMotion(int pose) {
		int key = (current == null ? 0 : current.name().hashCode()) * 31 + this.getType().toString().hashCode() + phase * 7 + (actionSeq % 2) * 3;
		key = Math.abs(key ^ (key >>> 13));
		return switch (pose) {
			case 1 -> key % 16;
			case 2 -> 16 + key % 12;
			default -> 28 + key % 16;
		};
	}

	// ===== AI =====
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 48.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		debugAiSteps++;
		LivingEntity target = debugForcedTarget != null ? debugForcedTarget : this.getTarget();
		debugState = (target == null ? "no-target" : target.isAlive() ? "target-ok" : "target-dead")
				+ " pattern=" + (current == null ? "-" : current.name()) + " rest=" + restTicks;

		if (target == null || !target.isAlive()
				|| (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
			if (current != null) endPattern();
			this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
			return;
		}

		faceTowards(target);

		if (current == null) {
			hoverAround(target);
			if (--restTicks <= 0) startPattern();
		} else {
			current.action().tick(level, target, patternTick);
			patternTick++;
			if (current != null && patternTick >= current.duration()) endPattern();
		}
	}

	private void startPattern() {
		List<BossPattern> usable = new ArrayList<>();
		int total = 0;
		for (BossPattern p : patterns()) {
			if (p.minPhase() <= phase && (p != last || patterns().size() == 1)) {
				usable.add(p);
				total += p.weight();
			}
		}
		if (usable.isEmpty()) { restTicks = 20; return; }
		int roll = this.getRandom().nextInt(total);
		for (BossPattern p : usable) {
			roll -= p.weight();
			if (roll < 0) { current = p; break; }
		}
		patternTick = 0;
	}

	protected void endPattern() {
		last = current;
		current = null;
		patternTick = 0;
		restTicks = restTime(phase);
		setAttackPose(0);
	}

	protected void faceTowards(Entity target) {
		Vec3 d = target.position().subtract(this.position());
		float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
		this.setYRot(yaw);
		this.setYHeadRot(yaw);
		this.setYBodyRot(yaw);
	}

	/** 대상 주위를 일정 거리/높이로 맴돌며 이동 */
	protected void hoverAround(LivingEntity target) {
		Vec3 me = this.position();
		Vec3 flat = new Vec3(me.x - target.getX(), 0, me.z - target.getZ());
		if (flat.lengthSqr() < 1.0E-3) flat = new Vec3(1, 0, 0);
		// 거리 유지 + 천천히 옆으로 돌기
		Vec3 dir = flat.normalize();
		double ang = 0.02;
		Vec3 orbit = new Vec3(dir.x * Math.cos(ang) - dir.z * Math.sin(ang), 0, dir.x * Math.sin(ang) + dir.z * Math.cos(ang));
		Vec3 wanted = target.position().add(orbit.scale(hoverDistance())).add(0, hoverHeight(), 0);
		moveTowards(wanted, moveSpeed());
	}

	protected void moveTowards(Vec3 wanted, double speed) {
		Vec3 delta = wanted.subtract(this.position());
		Vec3 vel = delta.lengthSqr() > speed * speed ? delta.normalize().scale(speed) : delta;
		this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(vel.scale(0.4)));
	}

	/** 패턴 중 제자리에 멈추기 */
	protected void hold() {
		this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	/** 도전 실패: 보상 없이 조용히 사라짐 */
	public void cancelFight() {
		bossBar.removeAllPlayers();
		discard();
	}
}
