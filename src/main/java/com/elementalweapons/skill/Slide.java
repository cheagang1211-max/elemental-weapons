package com.elementalweapons.skill;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.WeaponVisual;

/** 총사 슬라이딩: 달리다가 앉기를 누르면 낮게 미끄러짐. 움직임은 클라이언트가, 동작·소리·먼지는 서버가 */
public final class Slide {
	private Slide() {}

	public static final int TICKS = 15, REST = 14, MOTION = 441;
	private static final Map<UUID, Long> UNTIL = new HashMap<>();
	/** 내 캐릭터가 미끄러지는 중 (클라이언트가 채움) */
	public static boolean local;

	/** 미끄러지는 동안은 앉아 있어도 낭떠러지에서 멈추지 않음 */
	public static boolean active(Player p) {
		if (p.level().isClientSide()) return local && p.isLocalPlayer();
		Long t = UNTIL.get(p.getUUID());
		return t != null && p.level().getGameTime() < t;
	}
	public static boolean can(Player p) {
		return p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.isInWater() && !p.isInLava() && !p.isFallFlying() && !p.getAbilities().flying && !p.isUsingItem() && GunnerArts.holds(p);
	}
	public static void forget(UUID id) { UNTIL.remove(id); }

	static void start(ServerPlayer p) {
		long now = p.level().getGameTime();
		Long t = UNTIL.get(p.getUUID());
		if (!can(p) || t != null && now < t + REST - 10) return;   // 통신이 몰려 와도 넉넉하게
		UNTIL.put(p.getUUID(), now + TICKS + 3);
		ServerLevel l = (ServerLevel) p.level();
		WeaponVisual.announce(p, MOTION);
		Fx.sound(l, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F, 0.7F);
		Fx.sound(l, p.position(), SoundEvents.SAND_BREAK, 0.9F, 0.7F);
		Skills.run(l, p, a -> {
			if (!p.isAlive() || a >= TICKS || a > 2 && p.getKnownMovement().horizontalDistanceSqr() < 0.01) return true;
			if (!p.onGround()) return false;
			var ground = l.getBlockState(p.getOnPos());
			Vec3 at = p.position();
			if (!ground.isAir()) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.1, at.z, 5, 0.25, 0.05, 0.25, 0.1);
			if (a % 2 == 0) Fx.burst(l, FxOptions.of(FxOptions.SMOKE, 0xD8C8A8, 0.28F, 12).grow(1.5F), at.add(0, 0.12, 0), 2, 0.2, 0.02);
			if (a % 4 == 2) Fx.sound(l, at, ground.getSoundType().getHitSound(), 0.5F, 0.7F);
			return false;
		});
	}
}
