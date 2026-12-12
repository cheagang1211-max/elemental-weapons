package com.elementalweapons.skill;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.fx.FxOptions;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;

/**
 * 카타나(사무라이) 고유 능력
 * - 납도: 2초 동안 휘두르지 않으면 칼을 거둠 → 거둔 채로 치면 '발도 일섬' (피해 +100%, 큰 참격)
 * - 스킬에 쓰면 스킬 피해 +50% (거둔 칼을 뽑으며 시전)
 */
public final class SamuraiArts {
	private SamuraiArts() {}

	private static final class St { long lastSwing; boolean sheathed; }
	private static final Map<UUID, St> ST = new HashMap<>();
	private static boolean inner;
	public static final int CUT = 0xCFF6FF;

	public static boolean holdsKatana(LivingEntity p) {
		var it = p.getMainHandItem().getItem();
		return (it instanceof ElementalWeaponItem w && w.type() == WeaponType.KATANA) || (it instanceof TrainingWeaponItem t && t.type() == WeaponType.KATANA);
	}

	/** 휘두름 (콤보) — 칼을 뽑은 상태로 */
	public static void swung(ServerPlayer p) {
		St s = ST.computeIfAbsent(p.getUUID(), k -> new St());
		s.lastSwing = p.level().getGameTime();
	}

	/** 스킬 피해 배율: 거둔 칼을 뽑으며 쓰면 1.5배 (그리고 칼을 뽑은 상태로) */
	public static float iai(ServerPlayer p) {
		St s = ST.get(p.getUUID());
		if (s == null) return 1F;
		s.lastSwing = p.level().getGameTime();
		if (!s.sheathed) return 1F;
		s.sheathed = false;
		ServerLevel l = (ServerLevel) p.level();
		Fx.burst(l, FxOptions.of(FxOptions.SPARK, CUT, 0.35F, 8), p.position().add(0, 1, 0), 10, 0.4, 0.12);
		Fx.sound(l, p.position(), SoundEvents.ARMOR_EQUIP_CHAIN, 1F, 1.6F);
		return 1.5F;
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(SamuraiArts::tick);
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (inner || blocked || taken <= 0) return;
			if (!(source.getEntity() instanceof ServerPlayer p) || source.getDirectEntity() != p || !holdsKatana(p)) return;
			if (!source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
			St s = ST.get(p.getUUID());
			if (s == null || !s.sheathed) return;
			s.sheathed = false;
			s.lastSwing = p.level().getGameTime();
			ServerLevel l = (ServerLevel) p.level();
			inner = true;
			try { entity.damageCooldownTime = 0; entity.hurtServer(l, l.damageSources().playerAttack(p), taken); } finally { inner = false; }
			Vec3 c = entity.position().add(0, entity.getBbHeight() * 0.55, 0);
			Vec3 f = Fx.flatLook(p);
			Vfx.slash(l, p.position().add(0, 1.1, 0), p.getYRot(), 8, -100, 200, 2.8F, CUT, 9, 0);
			Vfx.beam(l, c.subtract(f.scale(2.2)).add(0, 0.4, 0), c.add(f.scale(2.2)).add(0, -0.4, 0), 0.25F, CUT, 10, Vfx.DIAMOND);
			Fx.launch(entity, f.x * 0.5, 0.2, f.z * 0.5);
			Fx.burst(l, FxOptions.of(FxOptions.STAR, 0xFFFFFF, 0.35F, 8), c, 8, 0.3, 0.15);
			Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.2F, 1.3F);
			Fx.sound(l, c, SoundEvents.TRIDENT_HIT, 0.8F, 1.6F);
			p.sendOverlayMessage(Component.literal("⚔ 발도 일섬!").withStyle(ChatFormatting.AQUA));
		});
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 5 != 0) return;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			boolean on = holdsKatana(p) && ModGrowth.canUse(p, WeaponType.KATANA) && p.isAlive() && !p.isSpectator();
			if (!on) { St s = ST.get(p.getUUID()); if (s != null) s.sheathed = false; continue; }
			St s = ST.computeIfAbsent(p.getUUID(), k -> new St());
			long now = p.level().getGameTime();
			if (!s.sheathed && now - s.lastSwing >= 40 && p.tickCount - p.getLastHurtMobTimestamp() >= 40) {
				s.sheathed = true;
				ServerLevel l = (ServerLevel) p.level();
				p.sendOverlayMessage(Component.literal("⚔ 납도 — 다음 일격은 발도 일섬").withStyle(ChatFormatting.AQUA));
				Fx.sound(l, p.position(), SoundEvents.ARMOR_EQUIP_IRON, 0.6F, 1.7F);
			}
		}
		if (ST.size() > 256) ST.clear();
	}

	public static void forget(UUID id) { ST.remove(id); }
}
