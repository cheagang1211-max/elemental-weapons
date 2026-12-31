package com.elementalweapons.skill;

import static com.elementalweapons.skill.SpaceArts.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.boss.ElementalBoss;
import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.growth.Jobs;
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
 * 시공술사 (시간술사와 공간술사를 하나로 합친 레전더리 직업). 액티브 7 · 패시브 2
 *  좌클릭: 시공 절단 — 벤 자리에 시계가 박힌 틈이 벌어지고, 그 틈에서 시곗바늘이 튀어나옴
 *  우클릭: 시공 파열 / Z: 시공 도약(한 번 더 누르면 되돌아옴) / X: 정지된 차원 / C: 영겁의 특이점
 *  V: 평행세계의 나 / R: 천 개의 시곗바늘 / Shift+우클릭: 영원의 종언
 *  패시브 「영원회귀」: 7초마다 공격을 되돌려주고, 쓰러질 피해는 4초 전으로 되감음 (2분)
 *  패시브 「시공 공명」: 서로 다른 기술을 이을 때마다 한 겹. 네 겹이면 다음 기술 1.5배 · 대기시간 절반 · 나머지 대기 30% 감소
 * 모양은 client/fx/AeonFx.
 */
public final class AeonArts {
	private AeonArts() {}

	// 연출 번호 (CombatFxNet.Vfx.kind)
	public static final int RIFT = 100, BURST = 101, LEAP = 102, FIELD = 103, ETERNITY = 104, SELVES = 105, GATE = 106, NEEDLE = 107, END = 108, RECUR = 109, MARK = 110, CHIME = 111;
	public static final int TEAL = 0x7FE0E8, GOLD = 0xFFC860, MINT = 0x74F2CE, VIOLET = 0x9A6CFF, IVORY = 0xFFF4DC;
	public static final int ECHO = 140, HEART = 2400, FULL = 4, SELF_TIME = 240, LEAP_TIME = 80;
	/** 시공 파열: 시계가 치는 세 번 · 터지는 때 · 틀의 반 크기 */
	public static final int[] STRIKE = {8, 14, 20}; public static final int BREAK0 = 26; public static final float CAGE = 4;
	/** 정지된 차원: 동안 · 반지름 / 영겁의 특이점: 끌어당기는 동안 · 반지름 */
	public static final int HOLD = 72; public static final float FIELD_R = 8.5F; public static final int PULL = 72; public static final float ETER_R = 10.5F;
	/** 천 개의 시곗바늘: 쏟아지는 동안(시작·끝) · 마지막 바늘이 꽂히는 때 */
	public static final int RAIN0 = 12, RAIN1 = 58, GIANT = 72;
	/** 궁극기: 길이 · 펼쳐지는 때 · 멈추는 때 · 한 점으로 접히는 때 · 터지는 때 · 반지름 */
	public static final int DUR = 230, OPEN = 24, STOP = 128, FOLD = 150, BREAK = 162, R = 16;

	private static final class St { long echo, heart, selves, spent = -99, leapEnd; int n, res, last = -1; Vec3 leap; float hp; ResourceKey<Level> dim; }
	private static final Map<UUID, St> ST = new HashMap<>();
	private static St st(Player p) { return ST.computeIfAbsent(p.getUUID(), k -> new St()); }
	public static void forget(UUID id) { ST.remove(id); }
	private static boolean lord(Player p) { return ModGrowth.get(p).playerClass() == PlayerClass.AEONIST; }
	public static boolean holds(LivingEntity p) { return p.getMainHandItem().getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.KEY; }
	public static int selves(Player p) { St s = ST.get(p.getUUID()); return s != null && s.selves > p.level().getGameTime() ? s.n : 0; }
	public static int resonance(Player p) { St s = ST.get(p.getUUID()); return s == null ? 0 : s.res; }
	public static boolean full(Player p) { return resonance(p) >= FULL; }

	private static void tell(ServerPlayer p, St s) {
		long now = p.level().getGameTime();
		if (ServerPlayNetworking.canSend(p, SkillNet.Aeon.TYPE)) ServerPlayNetworking.send(p, new SkillNet.Aeon((int) Math.max(0, s.echo - now), (int) Math.max(0, s.heart - now), s.res, (int) Math.max(0, s.selves - now), s.leap == null ? 0 : (int) Math.max(0, s.leapEnd - now)));
	}

	// ================================================================ 패시브 ①: 영원회귀
	/** 맞기 직전. 되돌려보냈으면 true (피해 없음) */
	public static boolean recur(ServerPlayer p, Entity by, float amount) {
		if (amount <= 0 || !(by instanceof LivingEntity foe) || foe == p || !lord(p) || p.getInvulnerableTime() > 10) return false;
		St s = st(p); ServerLevel l = (ServerLevel) p.level(); long now = l.getGameTime();
		if (s.echo > now) return false;
		s.echo = now + ECHO; tell(p, s);
		Vec3 c = p.position().add(0, p.getBbHeight() * .55, 0), d = mid(foe).subtract(c); d = d.lengthSqr() < 1e-4 ? p.getLookAngle() : d.normalize(); Vec3 dir = d;
		send(l, RECUR, c.add(d.scale(1.2)), d, 1.5F, TEAL, 20, 0); send(l, GATE, mid(foe).add(d.scale(1.8)), d.scale(-1), 1.4F, VIOLET, 20, 0);
		Fx.sound(l, c, SoundEvents.BELL_BLOCK, 1F, 1.8F); Fx.sound(l, c, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 1.2F);
		if (foe instanceof Player) return true;
		float back = Math.min(90, 6 + amount * 3F);
		Skills.run(l, p, a -> { if (a < 4) return false; if (foe.isAlive()) { needle(l, mid(foe).add(dir.scale(1.8)), mid(foe), 1.2F, 2, TEAL); Fx.hurt(l, p, foe, back); slow(foe, 30, 3); Fx.sound(l, foe.position(), SoundEvents.GLASS_BREAK, 1F, 1.2F); } return true; });
		return true;
	}
	/** 쓰러지는 순간 4초 전으로. 되돌렸으면 true */
	public static boolean heart(ServerPlayer p) {
		St s = st(p); ServerLevel l = (ServerLevel) p.level(); long now = l.getGameTime();
		if (s.heart > now) return false;
		s.heart = now + HEART; s.echo = now; tell(p, s);
		Vec3 left = p.position(); List<double[]> road = ChronoArts.road(p, true); double best = p.getMaxHealth() * .5; for (double[] q : road) best = Math.max(best, q[3]);
		p.setHealth((float) Math.min(p.getMaxHealth(), best)); p.clearFire(); p.resetFallDistance(); p.setInvulnerableTime(50); p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 50, 4, false, false));
		ChronoArts.face(l, left.add(0, 1.2, 0), 3.6F, TEAL, 34, ChronoArts.BACK); send(l, SHATTER, left.add(0, 1, 0), Vec3.ZERO, 5, VIOLET, 34, 40);
		for (LivingEntity e : foes(l, p, left, 9)) { slow(e, 80, 5); away(e, left, .9, .4); }
		if (!road.isEmpty() && !p.isPassenger()) { double[] q = road.get(0); if (left.distanceToSqr(q[0], q[1], q[2]) < 60 * 60) jump(p, new Vec3(q[0], q[1], q[2])); }
		send(l, GATE, p.position().add(0, 1.1, 0), Fx.flatLook(p), 2, GOLD, 30, 0); ChronoArts.face(l, p.position().add(0, .1, 0), 3.8F, GOLD, 40, ChronoArts.FLAT | ChronoArts.BACK);
		Fx.sound(l, p.position(), SoundEvents.BELL_RESONATE, 1.6F, .5F); Fx.sound(l, p.position(), SoundEvents.TOTEM_USE, .8F, 1.5F); Fx.sound(l, left, SoundEvents.GLASS_BREAK, 1.4F, .6F);
		p.sendOverlayMessage(Component.literal("∞ 영원회귀: 쓰러지기 전의 시공으로 돌아왔습니다 (다시 쓰려면 2분)").withStyle(t -> t.withColor(TEAL).withBold(true)));
		return true;
	}

	// ================================================================ 패시브 ②: 시공 공명
	/** 기술 하나를 씀 (id: 0~4 Z·X·C·V·R, 5 우클릭, 6 궁극기, 7 마무리 평타). 돌려주는 값은 피해 배율 */
	private static float use(ServerPlayer p, int id) {
		St s = st(p); ServerLevel l = (ServerLevel) p.level(); float k = 1;
		if (s.res >= FULL && id != 7) {
			s.res = 0; s.spent = l.getGameTime(); k = 1.5F; Skills.hasten(p, WeaponType.KEY, id, .7F);
			send(l, CHIME, p.position(), new Vec3(1, 0, 0), 3, GOLD, 26, p.getId());
			Fx.sound(l, p.position(), SoundEvents.BELL_RESONATE, 1.2F, 1.2F); Fx.sound(l, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, .7F);
		} else if (s.last != id && s.res < FULL) {
			s.res++; send(l, CHIME, p.position(), new Vec3(0, s.res, 0), 1.6F, TEAL, 16, p.getId());
			Fx.sound(l, p.position(), SoundEvents.NOTE_BLOCK_CHIME.value(), .8F, .7F + s.res * .2F);
		}
		s.last = id; tell(p, s); return k;
	}
	/** 방금 공명을 쓴 기술이면 대기시간을 절반으로 */
	public static int cut(Player p, int cd) { St s = ST.get(p.getUUID()); return s != null && s.spent == p.level().getGameTime() ? cd / 2 : cd; }

	// ================================================================ 도움
	private static void jump(ServerPlayer p, Vec3 to) { p.teleportTo(to.x, to.y, to.z); p.setDeltaMovement(Vec3.ZERO); p.syncVelocity = true; p.resetFallDistance(); }
	/** 시곗바늘 하나가 a에서 b로 꽂힘 */
	private static void needle(ServerLevel l, Vec3 a, Vec3 b, float size, int fly, int color) { send(l, NEEDLE, a, b, size, color, fly + 16, fly); }
	private static void rift(ServerLevel l, Vec3 c, float yaw, float pitch, float roll, float len, int color, int delay) { send(l, RIFT, c, new Vec3(yaw, pitch, roll), len, color, 18, 0, delay); }
	private static Vec3 target(ServerLevel l, ServerPlayer p, double range) { LivingEntity t = seen(l, p, range); return t != null ? t.position() : aim(l, p, range * .75); }

	// ================================================================ 좌클릭: 시공 절단
	static void basic(ServerLevel l, ServerPlayer p, int step, float m, boolean fin) {
		Vec3 d = p.getLookAngle(), eye = p.getEyePosition(); LivingEntity t = seen(l, p, 13);
		Vec3 at = t != null ? mid(t) : eye.add(d.scale(Math.min(6.5, Math.max(1.5, p.pick(6.5, 0, false).getLocation().distanceTo(eye) - .3))));
		float roll = fin ? 48 : step == 1 ? 28 : -34, len = fin ? 5.4F : 3.9F;
		rift(l, at, p.getYRot(), p.getXRot(), roll, len, step == 2 ? GOLD : TEAL, 0); if (fin) { rift(l, at, p.getYRot(), p.getXRot(), -42, len, GOLD, 1); send(l, SHATTER, at, Vec3.ZERO, 2.6F, TEAL, 22, 16, 2); }
		Set<LivingEntity> got = new HashSet<>(foes(l, p, at, fin ? 3.7 : 2.6)); got.addAll(foes(l, p, eye.add(d.scale(1.8)), 2));   // 코앞의 적도 놓치지 않음
		for (LivingEntity e : got) { hit(l, p, e, (fin ? 9.5F : 4.4F) * m); if (fin) { slow(e, 20, 2); away(e, p.position(), .3, .25); } }
		Fx.sound(l, at, SoundEvents.PLAYER_ATTACK_SWEEP, 1F, fin ? .9F : 1.35F); Fx.sound(l, at, SoundEvents.AMETHYST_BLOCK_CHIME, 1F, 1F + step * .2F); if (fin) { Fx.sound(l, at, SoundEvents.BELL_BLOCK, .9F, 1.5F); CombatFxNet.shake(l, at, 6, .32F); }
		// 틈에서 시곗바늘이 한 박자 늦게 튀어나옴 (마무리는 세 자루)
		var rnd = l.getRandom(); int n = fin ? 3 : 1;
		for (int k = 0; k < n; k++) { double a = rnd.nextDouble() * Math.PI * 2; needle(l, at.add(Math.cos(a) * 3.2, 1.6 + rnd.nextDouble() * 1.8, Math.sin(a) * 3.2), at, fin ? 1.1F : .85F, 3 + k, k % 2 == 0 ? GOLD : VIOLET); }
		Skills.run(l, p, a -> { if (a < 4) return false; for (LivingEntity e : foes(l, p, at, 2)) hit(l, p, e, (fin ? 4.5F : 1.8F) * m); return true; });
		int own = selves(p); for (int k = 0; k < own; k++) echo(l, p, at, d, m, fin, k);
		if (fin && !got.isEmpty()) use(p, 7);
	}
	/** 평행세계의 나: 다른 방향에서 열린 문으로 같은 공격을 한 번 더 */
	private static void echo(ServerLevel l, ServerPlayer p, Vec3 at, Vec3 d, float m, boolean fin, int k) {
		double a = Math.toRadians(k == 0 ? 125 : k == 1 ? -125 : 180); Vec3 q = new Vec3(d.x * Math.cos(a) - d.z * Math.sin(a), .22, d.x * Math.sin(a) + d.z * Math.cos(a)).normalize(); int late = 4 + k * 3;
		send(l, GATE, at.add(q.scale(3.1)), q.scale(-1), 1.3F, k % 2 == 0 ? MINT : VIOLET, 16 + late, 0); rift(l, at, yaw(q), 0, k % 2 == 0 ? 32 : -32, fin ? 4.6F : 3.4F, k % 2 == 0 ? MINT : VIOLET, late);
		Skills.run(l, p, t -> { if (t < late) return false; for (LivingEntity e : foes(l, p, at, 2.8)) hit(l, p, e, (fin ? 5F : 2.3F) * m); Fx.sound(l, at, SoundEvents.AMETHYST_BLOCK_HIT, 1F, 1.5F); return true; });
	}

	// ================================================================ ① 우클릭: 시공 파열
	/** 여섯 면이 모두 시계판인 입방체에 가두고, 종이 세 번 친 뒤 시공째 터뜨림 */
	public static void burst(ServerLevel l, ServerPlayer p, float m0) {
		float m = m0 * use(p, 5); Vec3 c = target(l, p, 20).add(0, 1.9, 0);
		send(l, BURST, c, new Vec3(p.getYRot(), 0, 0), CAGE, TEAL, BREAK0 + 22, 0);
		Fx.sound(l, c, SoundEvents.BEACON_POWER_SELECT, 1F, 1.4F); Fx.sound(l, c, SoundEvents.BELL_RESONATE, 1F, 1.6F);
		Skills.run(l, p, a -> {
			for (int k = 0; k < STRIKE.length; k++) if (a == STRIKE[k]) {
				for (LivingEntity e : foes(l, p, c, CAGE + .8)) { hit(l, p, e, 4.5F * m); slow(e, 20, 6); }
				Fx.sound(l, c, SoundEvents.BELL_BLOCK, 1.4F, .8F + k * .25F); CombatFxNet.shake(l, c, 4, .2F);
			}
			if (a > STRIKE[0] && a < BREAK0) for (LivingEntity e : foes(l, p, c, CAGE + 1)) pull(e, c, .3, .5);
			if (a < BREAK0) return false;
			for (LivingEntity e : foes(l, p, c, CAGE + 1.4)) { hit(l, p, e, 25 * m); away(e, c, .35, .4); }
			Vfx.ring(l, c, .5F, CAGE + 3, .4F, 1F, GOLD, 14, true);
			Fx.sound(l, c, SoundEvents.GLASS_BREAK, 1.8F, .6F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 1.2F, 1.3F); CombatFxNet.shake(l, c, 9, .75F);
			return true;
		});
	}

	// ================================================================ ②~⑥ Z · X · C · V · R
	static boolean skill(ServerLevel l, ServerPlayer p, int slot, float m) {
		return switch (slot) {
			case 0 -> leap(l, p, m);
			case 1 -> { SpellManager.add(new Field(l, p, m * use(p, 1))); yield true; }
			case 2 -> eternity(l, p, m * use(p, 2));
			case 3 -> parallel(l, p, m * use(p, 3));
			default -> needles(l, p, m * use(p, 4));
		};
	}

	/** 시공 도약: 순간이동하며 지나온 길을 모두 가름. 떠난 자리에 시간의 닻이 4초 남음 */
	private static boolean leap(ServerLevel l, ServerPlayer p, float m0) {
		if (p.isPassenger()) { p.sendOverlayMessage(Component.literal("탄 채로는 도약할 수 없습니다").withStyle(ChatFormatting.GRAY)); return false; }
		Vec3 from = p.position(), d = p.getLookAngle(), to = land(l, p, d, 21);
		if (to == null) to = land(l, p, Fx.flatLook(p).add(0, .12, 0).normalize(), 21);
		if (to == null) { p.sendOverlayMessage(Component.literal("앞이 막혀 있습니다").withStyle(ChatFormatting.GRAY)); return false; }
		float m = m0 * use(p, 0); St s = st(p); Vec3 end = to, path = end.subtract(from), dir = path.normalize(); double len = path.length();
		s.leap = from; s.hp = p.getHealth(); s.leapEnd = l.getGameTime() + LEAP_TIME; s.dim = l.dimension(); tell(p, s);
		send(l, LEAP, from.add(0, 1, 0), end.add(0, 1, 0), 1, TEAL, 24, 0); send(l, MARK, from, new Vec3(p.getYRot(), 0, 0), 1, GOLD, LEAP_TIME, p.getId());
		jump(p, end); p.setDeltaMovement(dir.x * .2, .1, dir.z * .2); p.setInvulnerableTime(14);
		int n = Math.max(3, (int) (len / 2.4));
		for (int i = 0; i < n; i++) rift(l, from.add(path.scale((i + .5) / n)).add(0, 1.1, 0), yaw(dir), 0, (i % 2 == 0 ? 1 : -1) * (30 + i * 17 % 40), 3.6F, i % 2 == 0 ? TEAL : GOLD, 3 + i / 2);
		Fx.sound(l, from, SoundEvents.PLAYER_TELEPORT, 1F, 1.2F); Fx.sound(l, end, SoundEvents.PLAYER_TELEPORT, 1F, 1.6F); Fx.sound(l, end, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 1.5F);
		Skills.run(l, p, a -> { if (a < 5) return false; slice(l, p, from, end, 14 * m); return true; });
		return true;
	}
	private static void slice(ServerLevel l, ServerPlayer p, Vec3 from, Vec3 end, float dmg) {
		Set<LivingEntity> done = new HashSet<>(); Vec3 path = end.subtract(from); double len = path.length(); Vec3 dir = path.normalize();
		for (double q = 0; q <= len; q += 1.5) for (LivingEntity e : foes(l, p, from.add(dir.scale(q)).add(0, 1, 0), 2.6)) if (done.add(e)) { hit(l, p, e, dmg); slow(e, 30, 2); }
		for (LivingEntity e : foes(l, p, end.add(0, 1, 0), 3.4)) if (done.add(e)) hit(l, p, e, dmg);
		if (!done.isEmpty()) Fx.sound(l, from.add(path.scale(.5)), SoundEvents.GLASS_BREAK, 1.2F, 1.1F);
	}
	/** 도약한 지 4초 안에 Z를 한 번 더: 떠난 자리와 그때의 체력으로 되감음 */
	static boolean comeBack(ServerLevel l, ServerPlayer p) {
		St s = st(p); if (s.leap == null) return false;
		if (s.leapEnd < l.getGameTime() || s.dim != l.dimension() || p.isPassenger()) { s.leap = null; return false; }
		if (l.getGameTime() - (s.leapEnd - LEAP_TIME) < 6) return true;   // 너무 빨리 두 번 눌린 것은 무시
		Vec3 left = p.position(), to = s.leap; s.leap = null; tell(p, s); float m = SkillInfo.tierMult(SkillInfo.tier(ModGrowth.get(p).level()));
		send(l, LEAP, left.add(0, 1, 0), to.add(0, 1, 0), 1, GOLD, 24, 0); ChronoArts.face(l, left.add(0, 1.2, 0), 1.8F, GOLD, 16, ChronoArts.BACK);
		jump(p, to); p.setInvulnerableTime(14); if (s.hp > p.getHealth()) p.heal(Math.min(s.hp - p.getHealth(), p.getMaxHealth() * .5F));
		ChronoArts.face(l, to.add(0, .1, 0), 2.6F, GOLD, 18, ChronoArts.FLAT | ChronoArts.BACK);
		Fx.sound(l, to, SoundEvents.BELL_BLOCK, .9F, 1.6F); Fx.sound(l, left, SoundEvents.ENDERMAN_TELEPORT, .8F, 1.7F);
		com.elementalweapons.spell.WeaponVisual.announce(p, 480);
		Skills.run(l, p, a -> { if (a < 5) return false; for (LivingEntity e : foes(l, p, left.add(0, 1, 0), 4.2)) { hit(l, p, e, 14 * m); away(e, left, .4, .3); } send(l, SHATTER, left.add(0, 1, 0), Vec3.ZERO, 4, GOLD, 26, 26); Fx.sound(l, left, SoundEvents.GLASS_BREAK, 1.4F, .8F); CombatFxNet.shake(l, left, 6, .5F); return true; });
		return true;
	}

	/** 정지된 차원: 멈춘 시계와 테서랙트의 격자로 둘러싼 공간. 안의 적과 투사체가 멈춘 채 허공에서 베임 */
	private static final class Field extends Spell {
		private final Vec3 c; private final float m; private final ChronoArts.Hold hold = new ChronoArts.Hold(); private final Map<Projectile, Vec3> shots = new HashMap<>();
		Field(ServerLevel l, ServerPlayer p, float m) {
			super(l, p); this.m = m; c = ground(l, target(l, p, 18).add(0, .5, 0));
			send(l, FIELD, c, new Vec3(p.getYRot(), 0, 0), FIELD_R, TEAL, HOLD + 28, 0);
			Fx.sound(l, c, SoundEvents.BEACON_DEACTIVATE, 1.6F, 1.2F); Fx.sound(l, c, SoundEvents.BELL_RESONATE, 1.6F, .6F); CombatFxNet.shake(l, c, 8, .4F);
		}
		@Override protected boolean update() {
			if (age >= 4 && age < HOLD) {
				for (LivingEntity e : foes(level, caster, c, FIELD_R)) hold.grab(e);
				for (Projectile q : level.getEntitiesOfClass(Projectile.class, new AABB(c, c).inflate(FIELD_R), q -> q.position().distanceTo(c) < FIELD_R && !(q.getOwner() instanceof Player))) shots.putIfAbsent(q, q.position());
				for (var q : shots.entrySet()) if (q.getKey().isAlive()) { q.getKey().setNoGravity(true); q.getKey().setDeltaMovement(Vec3.ZERO); q.getKey().setPos(q.getValue()); q.getKey().needsSync = true; }
				hold.keep(Math.min(1.2, age * .03));
				if (age % 8 == 0) {
					var rnd = level.getRandom(); for (LivingEntity e : foes(level, caster, c, FIELD_R)) { hit(level, caster, e, 3.2F * m); if (rnd.nextInt(3) > 0) rift(level, mid(e), rnd.nextInt(360), rnd.nextInt(40) - 20, rnd.nextInt(180) - 90, 3.2F, rnd.nextBoolean() ? TEAL : GOLD, 0); }
					Fx.sound(level, c, SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, age % 16 == 0 ? .7F : 1F);
				}
			}
			if (age < HOLD) return false;
			Map<LivingEntity, Float> stored = new HashMap<>(); for (LivingEntity e : foes(level, caster, c, FIELD_R + 1)) stored.put(e, Math.min(80 * m, hold.dealt(e) * .4F));
			hold.free(); for (var e : stored.entrySet()) { hit(level, caster, e.getKey(), 22 * m + e.getValue()); away(e.getKey(), c, .5, .45); }
			for (Projectile q : shots.keySet()) if (q.isAlive()) q.discard(); shots.clear();
			Vfx.ring(level, c.add(0, .3, 0), 1, FIELD_R + 4, 1.4F, .9F, TEAL, 16, true);
			Fx.sound(level, c, SoundEvents.GLASS_BREAK, 2F, .5F); Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE, 1.4F, 1.2F); CombatFxNet.shake(level, c, 11, .9F);
			return true;
		}
		@Override protected void onEnd() { hold.free(); for (Projectile q : shots.keySet()) if (q.isAlive()) q.discard(); }
	}

	/** 영겁의 특이점: 시계판을 두른 검은 구멍. 돌 때마다 종이 치고, 삼킨 시간을 한꺼번에 토해냄 */
	private static boolean eternity(ServerLevel l, ServerPlayer p, float m) {
		Vec3 c = target(l, p, 21).add(0, 3.6, 0);
		send(l, ETERNITY, c, new Vec3(p.getYRot(), 0, 0), 2.4F, VIOLET, PULL + 32, 0); Fx.sound(l, c, SoundEvents.WARDEN_SONIC_CHARGE, 1.6F, .5F);
		Skills.run(l, p, a -> {
			if (a >= 6 && a < PULL) {
				for (LivingEntity e : foes(l, p, c, ETER_R)) { pull(e, c, .17, .6); if (a % 6 == 0) { hit(l, p, e, 3.1F * m); slow(e, 14, 4); } }
				if (a % 18 == 6) { for (LivingEntity e : foes(l, p, c, ETER_R)) hit(l, p, e, 5 * m); Fx.sound(l, c, SoundEvents.BELL_BLOCK, 1.6F, .6F + a * .008F); CombatFxNet.shake(l, c, 8, .3F); }
				if (a % 12 == 0) Fx.sound(l, c, SoundEvents.PORTAL_AMBIENT, .8F, .5F + a / 60F);
			}
			if (a < PULL + 5) return false;
			for (LivingEntity e : foes(l, p, c, ETER_R)) { hit(l, p, e, 36 * m); away(e, c, 1, .7); }
			Vfx.ring(l, c, .5F, ETER_R + 3, .5F, 1.3F, GOLD, 18, true); Fx.burst(l, FxOptions.of(FxOptions.STAR, GOLD, .45F, 24), c, 40, 1.4, .34);
			Fx.sound(l, c, SoundEvents.WARDEN_SONIC_BOOM, 1.6F, .6F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 2F, .6F); Fx.sound(l, c, SoundEvents.GLASS_BREAK, 1.6F, .5F); CombatFxNet.shake(l, c, 14, 1.1F);
			return true;
		});
		return true;
	}

	/** 평행세계의 나: 12초 동안 다른 세계의 나들이 함께 싸움 */
	private static boolean parallel(ServerLevel l, ServerPlayer p, float m) {
		St s = st(p); s.n = Jobs.get(p).stage() >= 3 ? 3 : 2; s.selves = l.getGameTime() + SELF_TIME; s.echo = l.getGameTime(); tell(p, s);   // 영원회귀도 바로 채워짐
		send(l, SELVES, p.position(), new Vec3(s.n, 0, 0), 1, TEAL, SELF_TIME, p.getId());
		p.addEffect(new MobEffectInstance(MobEffects.SPEED, SELF_TIME, 1, false, false, true)); p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, SELF_TIME, 0, false, false));
		for (LivingEntity e : foes(l, p, p.position().add(0, 1, 0), 5.5)) { hit(l, p, e, 11 * m); away(e, p.position(), .8, .35); }
		Fx.sound(l, p.position(), SoundEvents.ENDERMAN_TELEPORT, .9F, .7F); Fx.sound(l, p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 2F, .6F); Fx.sound(l, p.position(), SoundEvents.BELL_RESONATE, 1.2F, 1.2F);
		int n = s.n;
		Skills.run(l, p, a -> {
			for (int k = 0; k < n; k++) if (a >= 16 && (a + k * 9) % 26 == 0) {   // 저마다 가까운 적에게 시곗바늘을 던짐
				Vec3 from = beside(p.position(), Fx.flatLook(p), k).add(0, 1.4, 0); LivingEntity best = null; double bd = 17 * 17;
				for (LivingEntity e : foes(l, p, from, 17)) { double q = e.distanceToSqr(from); if (q < bd && p.hasLineOfSight(e)) { bd = q; best = e; } }
				if (best == null) continue; Vec3 to = mid(best); int fly = Math.max(2, (int) Math.round(from.distanceTo(to) / 4));
				needle(l, from, to, 1, fly, k % 2 == 0 ? MINT : VIOLET); Fx.sound(l, from, SoundEvents.AMETHYST_BLOCK_CHIME, .7F, 1.7F);
				Skills.run(l, p, t -> { if (t < fly) return false; for (LivingEntity e : foes(l, p, to, 1.8)) hit(l, p, e, 5.2F * m); return true; });
			}
			return a >= SELF_TIME;
		});
		return true;
	}
	/** 평행세계의 나 k가 서 있는 자리 (화면 쪽과 같이 씀) */
	public static Vec3 beside(Vec3 feet, Vec3 f, int k) { Vec3 r = new Vec3(-f.z, 0, f.x); return k == 2 ? feet.add(f.scale(-2.1)) : feet.add(r.scale(k == 0 ? 1.9 : -1.9)).add(f.scale(-.7)); }

	/** 천 개의 시곗바늘: 하늘에 문이 부채처럼 열려 바늘이 쏟아지고, 마지막에 거대한 바늘이 내리꽂힘 */
	private static boolean needles(ServerLevel l, ServerPlayer p, float m) {
		int n = 11; Vec3 f = Fx.flatLook(p), feet = p.position(), c = target(l, p, 23);
		for (int k = 0; k < n; k++) { Vec3 a = fan(feet, f, k, n); send(l, GATE, a, c.add(0, 1, 0).subtract(a).normalize(), 1.35F, k % 3 == 0 ? GOLD : k % 3 == 1 ? TEAL : VIOLET, RAIN1 + 10, 0, Math.abs(k - n / 2)); }
		ChronoArts.face(l, c.add(0, .1, 0), 6.4F, TEAL, GIANT, ChronoArts.FLAT);
		Fx.sound(l, feet, SoundEvents.AMETHYST_BLOCK_CHIME, 2F, .6F); Fx.sound(l, feet, SoundEvents.BELL_RESONATE, 1.4F, .8F);
		Skills.run(l, p, a -> {
			var rnd = l.getRandom();
			if (a >= RAIN0 && a < RAIN1) for (int q = 0; q < 2; q++) {
				Vec3 from = fan(feet, f, (a * 2 + q * 5) % n, n), to = c.add((rnd.nextDouble() - .5) * 8, .3 + rnd.nextDouble() * 1.2, (rnd.nextDouble() - .5) * 8);
				needle(l, from, to, .95F + rnd.nextFloat() * .4F, 4, (a + q) % 3 == 0 ? GOLD : (a + q) % 3 == 1 ? TEAL : VIOLET);
			}
			if (a >= RAIN0 + 4 && a < RAIN1 + 4 && a % 3 == 0) { for (LivingEntity e : foes(l, p, c.add(0, 1, 0), 5.6)) { hit(l, p, e, 4.4F * m); slow(e, 12, 3); } Fx.sound(l, c, SoundEvents.TRIDENT_HIT, .9F, 1.1F + rnd.nextFloat() * .5F); if (a % 6 == 0) { Fx.sound(l, c, SoundEvents.AMETHYST_BLOCK_HIT, 1.2F, 1.3F); CombatFxNet.shake(l, c, 8, .16F); } }
			if (a == GIANT - 8) { needle(l, c.add(f.scale(-7)).add(0, 26, 0), c, 7.5F, 8, GOLD); Fx.sound(l, c, SoundEvents.BELL_BLOCK, 2F, .5F); }
			if (a < GIANT) return false;
			for (LivingEntity e : foes(l, p, c.add(0, 1, 0), 6.8)) { hit(l, p, e, 34 * m); away(e, c, .7, .6); }
			send(l, SHATTER, c.add(0, 1.5, 0), Vec3.ZERO, 7, TEAL, 36, 46); Vfx.ring(l, c.add(0, .3, 0), 1, 11, 1.8F, 1.1F, GOLD, 18, true);
			Fx.sound(l, c, SoundEvents.GLASS_BREAK, 2F, .6F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE, 2F, .7F); Fx.sound(l, c, SoundEvents.ANVIL_LAND, .8F, .6F); CombatFxNet.shake(l, c, 13, 1.1F);
			return true;
		});
		return true;
	}
	/** 문 k가 열리는 자리: 머리 앞 허공에 두 겹 부채꼴 */
	private static Vec3 fan(Vec3 feet, Vec3 f, int k, int n) { double a = Math.PI * (k + .5) / n, q = k % 2 == 0 ? 1 : .72; Vec3 r = new Vec3(-f.z, 0, f.x); return feet.add(r.scale(Math.cos(a) * 7 * q)).add(0, 2.2 + Math.sin(a) * 4.4 * q, 0).add(f.scale(4.5)); }

	// ================================================================ ⑦ Shift+우클릭: 영원의 종언
	/** 하늘이 갈라져 톱니와 테서랙트로 된 '시공의 심장'이 내려오고, 평행세계의 창이 둘레를 돌며 바늘과 균열을 쏟아붓다가, 모든 것이 멈추고, 한 점으로 접힌 뒤 터짐 */
	public static final class End extends Spell {
		private final Vec3 c; private final float m; private final ChronoArts.Hold hold = new ChronoArts.Hold();
		public End(ServerLevel l, Player p) {
			super(l, p);
			Vec3 f = Fx.flatLook(p); c = ground(l, p.position().add(f.scale(13)).add(0, 1, 0));
			m = SkillInfo.tierMult(SkillInfo.tier(ModGrowth.get(p).level())) * (p instanceof ServerPlayer sp ? use(sp, 6) : 1);
			send(l, END, c, new Vec3(yaw(f), p.getId(), l.getRandom().nextInt(1000)), R, TEAL, DUR, 0);
			CombatFxNet.night(l, c, 80, DUR + 10, 0x0C1238);
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, DUR, 4, false, false)); slow(p, 60, 5);
			Fx.sound(l, c, SoundEvents.BELL_RESONATE, 2.5F, .5F); Fx.sound(l, c, SoundEvents.WARDEN_SONIC_CHARGE, 1.6F, .6F); Fx.sound(l, c, SoundEvents.BEACON_ACTIVATE, 2F, .5F);
		}
		private List<LivingEntity> all(double r) { return foes(level, caster, c.add(0, 2, 0), r); }
		@Override protected boolean update() {
			int t = age; var rnd = level.getRandom();
			if (t == OPEN) { for (LivingEntity e : all(R)) { hit(level, caster, e, 12 * m); slow(e, 120, 6); } Fx.sound(level, c, SoundEvents.GLASS_BREAK, 2.5F, .5F); Fx.sound(level, c, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.4F, .7F); CombatFxNet.shake(level, c, 20, .9F); }
			if (t > OPEN && t < BREAK) { if (t % 4 == 0) for (LivingEntity e : all(R)) hold.grab(e); double u = Math.min(1, (t - OPEN) / 50.0); hold.keep(2 * u * u * (3 - 2 * u)); }
			if (t > OPEN && t < STOP) {
				if (t % 5 == 0) for (LivingEntity e : all(R)) hit(level, caster, e, 4.2F * m);
				if (t % 2 == 0) { double a = rnd.nextDouble() * Math.PI * 2, r = R * .85 * Math.sqrt(rnd.nextDouble()), b = a + rnd.nextDouble() - .5; Vec3 to = c.add(Math.cos(a) * r, .2, Math.sin(a) * r); needle(level, c.add(Math.cos(b) * R * .9, 11 + rnd.nextDouble() * 3, Math.sin(b) * R * .9), to, 1.5F + rnd.nextFloat(), 5, t % 6 == 0 ? VIOLET : t % 4 == 0 ? GOLD : TEAL); }
				if (t % 6 == 0) { Fx.sound(level, c.add(0, 3, 0), SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, .6F + t / 200F); Fx.sound(level, c, SoundEvents.TRIDENT_HIT, 1.4F, .8F + rnd.nextFloat() * .5F); CombatFxNet.shake(level, c, 18, .2F); }
				if (t % 20 == 0) Fx.sound(level, c, SoundEvents.BELL_BLOCK, 2.4F, .5F + (t - OPEN) * .005F);
			}
			if (t == STOP) { Fx.sound(level, c, SoundEvents.BELL_RESONATE, 3F, .5F); Fx.sound(level, c, SoundEvents.BEACON_DEACTIVATE, 2.5F, .5F); }
			if (t > STOP && t < FOLD && t % 7 == 0) Fx.sound(level, c, SoundEvents.NOTE_BLOCK_HAT.value(), 3F, .6F);
			if (t == FOLD) { Fx.sound(level, c, SoundEvents.WARDEN_SONIC_CHARGE, 2F, 1.4F); Fx.sound(level, c, SoundEvents.GLASS_HIT, 3F, .5F); }
			if (t == BREAK) {
				hold.free(); for (LivingEntity e : all(R + 1.5)) { hit(level, caster, e, 85 * m); away(e, c, 1.1, .8); }
				Vfx.ring(level, c.add(0, .3, 0), 1, R + 9, 2.4F, 1.6F, GOLD, 22, true); Vfx.ring(level, c.add(0, 6, 0), 1, R + 5, .6F, 1.2F, TEAL, 26, true); Vfx.ring(level, c.add(0, 11, 0), 1, R, .4F, 1F, VIOLET, 28, true);
				Fx.sound(level, c, SoundEvents.GLASS_BREAK, 3F, .5F); Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE, 3F, .5F); Fx.sound(level, c, SoundEvents.WARDEN_SONIC_BOOM, 2.5F, .5F); Fx.sound(level, c, SoundEvents.LIGHTNING_BOLT_THUNDER, 2F, .6F); CombatFxNet.shake(level, c, 28, 1.4F);
			}
			if (t > BREAK && t <= BREAK + 36 && t % 6 == 0) { for (LivingEntity e : all(R - 2)) hit(level, caster, e, 6 * m); Fx.sound(level, c, SoundEvents.WARDEN_HEARTBEAT, 2F, .6F); }
			return t >= DUR;
		}
		@Override protected void onEnd() { hold.free(); }
	}
}
