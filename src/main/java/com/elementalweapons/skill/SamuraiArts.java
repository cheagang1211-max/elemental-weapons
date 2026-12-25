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
 * - 납도: 2초 동안 칼을 쓰지 않으면 거둠 → 거둔 채로 치면 '발도 일섬' (피해 +100%, 큰 참격)
 *   빗나가거나 한 방에 쓰러뜨려도 칼은 뽑힌 것. 기술을 쓰는 동안과 막 손에 든 직후에는 거두지 않음
 * - 스킬에 쓰면 스킬 피해 +50% (거둔 칼을 뽑으며 시전)
 */
public final class SamuraiArts {
	private SamuraiArts() {}

	/** 칼을 거두기까지 가만히 있어야 하는 시간 / 휘두른 뒤 이 안에 맞아야 발도 일섬 (틱) */
	private static final int REST = 40, DRAW = 8;
	/** busy: 마지막으로 칼을 쓴 때, drawn: 거둔 칼을 뽑아 휘두른 때 (0 = 아직) */
	private static final class St { long busy, drawn; boolean sheathed; St(long now) { busy = now; } }
	private static final Map<UUID, St> ST = new HashMap<>();
	private static boolean inner;
	public static final int CUT = 0xCFF6FF;

	public static boolean holdsKatana(LivingEntity p) {
		var it = p.getMainHandItem().getItem();
		return (it instanceof ElementalWeaponItem w && w.type() == WeaponType.KATANA) || (it instanceof TrainingWeaponItem t && t.type() == WeaponType.KATANA);
	}

	private static long now(ServerPlayer p) { return p.level().getServer().getTickCount(); }
	private static St state(ServerPlayer p) { return ST.computeIfAbsent(p.getUUID(), k -> new St(now(p))); }
	private static void draw(St s, long now) { s.sheathed = false; s.drawn = 0; s.busy = now; }

	/** 휘두름 (콤보) — 거둔 칼이면 뽑음. 맞았는지는 조금 뒤에 정해지므로 DRAW 틱 기다렸다가 뽑힌 상태로 */
	public static void swung(ServerPlayer p) {
		St s = state(p);
		s.busy = now(p);
		if (s.sheathed && s.drawn == 0) s.drawn = s.busy;
	}

	/** 스킬 피해 배율: 거둔 칼을 뽑으며 쓰면 1.5배 (그리고 칼을 뽑은 상태로) */
	public static float iai(ServerPlayer p) {
		St s = ST.get(p.getUUID());
		if (s == null) return 1F;
		boolean was = s.sheathed;
		draw(s, now(p));
		if (!was) return 1F;
		ServerLevel l = (ServerLevel) p.level();
		Fx.burst(l, FxOptions.of(FxOptions.SPARK, CUT, 0.35F, 8), p.position().add(0, 1, 0), 10, 0.4, 0.12);
		Fx.sound(l, p.position(), SoundEvents.ARMOR_EQUIP_CHAIN, 1F, 1.6F);
		return 1.5F;
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(SamuraiArts::tick);
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (blocked || taken <= 0) return;
			ServerPlayer p = drawer(source);
			if (p == null) return;
			ServerLevel l = (ServerLevel) p.level();
			inner = true;
			try { entity.damageCooldownTime = 0; entity.hurtServer(l, l.damageSources().playerAttack(p), taken); } finally { inner = false; }
			flash(l, p, entity);
		});
		// 한 방에 쓰러뜨리면 AFTER_DAMAGE 가 오지 않으므로 따로 처리
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			ServerPlayer p = drawer(source);
			if (p != null) flash((ServerLevel) p.level(), p, entity);
		});
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((h, server) -> forget(h.getPlayer().getUUID()));
	}

	/** 거둔 카타나로 직접 친 사람이면 칼을 뽑고 돌려줌, 아니면 null */
	private static ServerPlayer drawer(net.minecraft.world.damagesource.DamageSource source) {
		if (inner || !(source.getEntity() instanceof ServerPlayer p) || source.getDirectEntity() != p || !holdsKatana(p)) return null;
		if (!source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return null;
		St s = ST.get(p.getUUID());
		if (s == null || !s.sheathed) return null;
		draw(s, now(p));
		return p;
	}

	/** 발도 일섬 연출 */
	private static void flash(ServerLevel l, ServerPlayer p, LivingEntity entity) {
		Vec3 c = entity.position().add(0, entity.getBbHeight() * 0.55, 0);
		Vec3 f = Fx.flatLook(p);
		Vfx.slash(l, p.position().add(0, 1.1, 0), p.getYRot(), 8, -100, 200, 2.8F, CUT, 9, 0);
		Vfx.beam(l, c.subtract(f.scale(2.2)).add(0, 0.4, 0), c.add(f.scale(2.2)).add(0, -0.4, 0), 0.25F, CUT, 10, Vfx.DIAMOND);
		Fx.launch(entity, f.x * 0.5, 0.2, f.z * 0.5);
		Fx.burst(l, FxOptions.of(FxOptions.STAR, 0xFFFFFF, 0.35F, 8), c, 8, 0.3, 0.15);
		Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_CRIT, 1.2F, 1.3F);
		Fx.sound(l, c, SoundEvents.TRIDENT_HIT, 0.8F, 1.6F);
		p.sendOverlayMessage(Component.literal("⚔ 발도 일섬!").withStyle(ChatFormatting.AQUA));
	}

	private static void tick(MinecraftServer server) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) update(p);
		if (ST.size() > 256) ST.clear();
	}

	/** 매 틱: 뽑을 때와 거둘 때를 정함. 지금 거둔 상태인지 돌려줌 */
	public static boolean update(ServerPlayer p) {
		if (!holdsKatana(p) || !p.isAlive() || p.isSpectator() || !ModGrowth.canUse(p, WeaponType.KATANA)) { ST.remove(p.getUUID()); return false; }
		St s = state(p);
		long now = now(p);
		if (com.elementalweapons.spell.SpellManager.acting(p)) s.busy = now;
		if (s.sheathed) {
			if (s.drawn > 0 && now - s.drawn >= DRAW) draw(s, now);   // 휘둘렀지만 빗나감
			return s.sheathed;
		}
		if (now - s.busy < REST || p.tickCount - p.getLastHurtMobTimestamp() < REST) return false;
		s.sheathed = true; s.drawn = 0;
		ServerLevel l = (ServerLevel) p.level();
		p.sendOverlayMessage(Component.literal("⚔ 납도 — 다음 일격은 발도 일섬").withStyle(ChatFormatting.AQUA));
		Fx.sound(l, p.position(), SoundEvents.ARMOR_EQUIP_IRON, 0.6F, 1.7F);
		return true;
	}

	public static void forget(UUID id) { ST.remove(id); }
}
