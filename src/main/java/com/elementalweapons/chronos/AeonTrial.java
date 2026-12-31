package com.elementalweapons.chronos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Achieve;
import com.elementalweapons.growth.Characters;
import com.elementalweapons.growth.Fusion;
import com.elementalweapons.growth.Jobs;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.skill.AeonArts;
import com.elementalweapons.skill.ChronoArts;
import com.elementalweapons.skill.SpaceArts;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;
import com.elementalweapons.world.sky.Aeon;

/**
 * 시공의 제단: 시공술사 전용 전직 시험. 혼자서 '시간의 그림자'와 '공간의 그림자' 둘을 함께 상대함.
 *  시간의 그림자 — 광장을 도는 시곗바늘(뛰어넘기), 멈춘 시각(발밑 시계에서 벗어나기)
 *  공간의 그림자 — 절단선, 공간 붕괴, 점멸
 *  하나가 쓰러지면 12초 안에 다른 하나도 쓰러뜨려야 함. 늦으면 시간을 되감아 다시 일어남
 *  지거나 떠나도 잃는 것은 없음. 이기면: 시간·공간술사는 합치기, 시공술사는 2차·3차 전직
 */
public final class AeonTrial {
	private AeonTrial() {}
	public static final int LIMIT = 20 * 360, REWIND = 240;
	private static final String TAG = "ew_aeon_shadow";
	private static Fight cur;
	public static boolean fighting() { return cur != null; }
	private static void say(ServerPlayer p, String s) { p.sendSystemMessage(Component.literal("∞ " + s).withStyle(q -> q.withColor(AeonArts.TEAL))); }

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(s -> cur = null);
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			BlockPos b = hit.getBlockPos(), a = Aeon.ALTAR;
			if (Math.abs(b.getX() - a.getX()) > 2 || Math.abs(b.getZ() - a.getZ()) > 2 || Math.abs(b.getY() - a.getY()) > 2) return InteractionResult.PASS;
			if (world.isClientSide()) return InteractionResult.SUCCESS;
			if (!(player instanceof ServerPlayer p) || hand != InteractionHand.MAIN_HAND || !Aeon.done || p.level() != p.level().getServer().overworld()) return InteractionResult.PASS;
			if (cur != null) p.sendOverlayMessage(Component.literal("시험이 진행 중입니다").withStyle(ChatFormatting.RED)); else Fusion.open(p);
			return InteractionResult.SUCCESS;
		});
		AttackBlockCallback.EVENT.register((p, world, hand, pos, dir) -> Aeon.done && pos.distManhattan(Aeon.ALTAR) < 3 && !p.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel l = server.overworld();
			if (cur != null) { try { cur.tick(); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[AEON] 시험 오류", t); cur.close(); } if (cur.over) cur = null; }
			else if (Aeon.done && server.getTickCount() % 100 == 71 && l.getNearestPlayer(Aeon.CX, Aeon.Y, Aeon.CZ, 160, false) != null) for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(Aeon.ALTAR).inflate(90, 60, 90), m -> m.entityTags().contains(TAG))) m.discard();
		});
	}

	/** 시험 시작 (제단 앞에서) */
	public static boolean start(ServerPlayer p) {
		int kind = Fusion.trialOf(p);
		if (cur != null) { say(p, "다른 사람이 시험을 치르고 있습니다. 잠시 기다려 주세요."); return false; }
		if (!Fusion.near(p) || !Aeon.done) { say(p, "에온의 제단 앞에서만 시작할 수 있습니다."); return false; }
		if (kind == 0) { say(p, "지금 치를 수 있는 시험이 없습니다."); return false; }
		cur = new Fight((ServerLevel) p.level(), p, kind); return true;
	}

	private static final class Fight {
		final ServerLevel l; final ServerPlayer p; final int kind; final double power; final Vec3 c = Vec3.atBottomCenterOf(Aeon.ALTAR).add(0, -1, 0);
		final ServerBossEvent[] bar = {new ServerBossEvent(UUID.randomUUID(), Component.literal("시간의 그림자"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_6), new ServerBossEvent(UUID.randomUUID(), Component.literal("공간의 그림자"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6)};
		final Mob[] boss = new Mob[2]; final List<double[]> marks = new ArrayList<>(), cuts = new ArrayList<>(); int age, down = -1, wait, hand; double ang; boolean over;
		Fight(ServerLevel l, ServerPlayer p, int kind) {
			this.l = l; this.p = p; this.kind = kind; power = Math.max(0, ModGrowth.get(p).level() - 25) * .03;
			title(p, "두 그림자의 시험", "12초 안에 둘 모두를 쓰러뜨리세요", AeonArts.TEAL); say(p, "하나가 쓰러지면 12초 안에 나머지도 쓰러뜨려야 합니다. 늦으면 시간을 되감아 다시 일어납니다.");
			Vfx.circle(l, c.add(0, .1, 0), 14, AeonArts.TEAL, 80, false); Vfx.beam(l, c, c.add(0, 60, 0), 4, AeonArts.TEAL, 80, Vfx.GROW); Fx.sound(l, c, SoundEvents.BELL_RESONATE, 2F, .6F);
		}
		void tick() {
			age++; if (p.isRemoved() || !p.isAlive() || p.level() != l || p.position().distanceTo(c) > 62 || p.isSpectator()) { if (!p.isRemoved()) say(p, "시험이 끝났습니다. 제단에서 언제든 다시 도전할 수 있습니다."); close(); return; }
			if (age < 60) { if (age % 4 == 0) { Fx.ring(l, Fx.dust(0xFFC860, 2F), c.add(0, .3 + age * .06, 0), 13 - age * .16, 20, age * .1); Fx.ring(l, Fx.dust(0x9A6CFF, 2F), c.add(0, .3 + age * .06, 0), 13 - age * .16, 20, .16 - age * .1); } return; }
			if (age == 60) {
				for (int i = 0; i < 2; i++) spawn(i, 1); if (boss[0] == null || boss[1] == null) { close(); return; }
				CombatFxNet.shake(l, c, 50, 1F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.6F, .6F); for (var b : bar) if (p.connection != null) b.addPlayer(p); return;
			}
			int left = LIMIT - age; if (left <= 0) { say(p, "그림자들이 물러갔습니다. 다시 도전해 주세요."); close(); return; }
			for (int i = 0; i < 2; i++) { boolean dead = Foes.gone(boss[i]); bar[i].setProgress(dead ? down == i ? Mth.clamp(1 - wait / (float) REWIND, 0, 1) * .4F : 0 : Mth.clamp(boss[i].getHealth() / boss[i].getMaxHealth(), 0, 1)); bar[i].setName(Component.literal((i == 0 ? "◷ 시간의 그림자" : "◈ 공간의 그림자") + (dead && down == i ? "  되감기까지 " + (wait / 20 + 1) + "초" : i == 0 ? "  " + left / 1200 + ":" + String.format("%02d", left / 20 % 60) : ""))); }
			boolean d0 = Foes.gone(boss[0]), d1 = Foes.gone(boss[1]);
			if (d0 && d1) { win(); return; }
			if (down < 0 && (d0 || d1)) { down = d0 ? 0 : 1; wait = REWIND; say(p, (d0 ? "시간" : "공간") + "의 그림자가 쓰러졌습니다! 12초 안에 나머지도 쓰러뜨리세요!"); Fx.sound(l, p.position(), SoundEvents.BELL_BLOCK, 1.6F, .7F); }
			if (down >= 0) { if (wait % 20 == 0) Fx.sound(l, p.position(), SoundEvents.UI_BUTTON_CLICK.value(), .8F, wait < 80 ? 2F : 1.4F); if (--wait <= 0) { int i = down; down = -1; spawn(i, .4F); say(p, (i == 0 ? "시간" : "공간") + "의 그림자가 시간을 되감아 다시 일어났습니다."); ChronoArts.face(l, boss[i] == null ? c : boss[i].position().add(0, 2, 0), 3, AeonArts.GOLD, 30, ChronoArts.BACK); if (boss[i] == null) { close(); return; } } }
			for (Mob m : boss) if (!Foes.gone(m)) { if (Math.hypot(m.getX() - c.x, m.getZ() - c.z) > 27 || m.getY() < c.y - 6) m.teleportTo(c.x, c.y + .5, c.z + 6); if (age % 20 == 0) m.setTarget(p); }
			if (!Foes.gone(boss[0])) time(); if (!Foes.gone(boss[1])) space();
			hands(); lines(); for (var it = marks.iterator(); it.hasNext(); ) { double[] q = it.next(); if (--q[4] > 0) continue; it.remove(); hit(new Vec3(q[0], q[1], q[2]), q[3], q[5]); }
		}
		void spawn(int i, float part) {
			Vec3 at = c.add(i == 0 ? -8 : 8, .4, -4); boss[i] = i == 0 ? Foes.make(l, ModMobs.TIME.get(0), at, 8.5 + power * 5, .3 + power * .25, .4, .1, "시간의 그림자") : Foes.make(l, ModMobs.SPACE.get(1), at, 6 + power * 3.8, .1 + power * .25, .4, .08, "공간의 그림자");
			if (boss[i] == null) return; boss[i].addTag(TAG); boss[i].setHealth(boss[i].getMaxHealth() * part); boss[i].setTarget(p); fx(AeonArts.BURST, at.add(0, 1.5, 0), Vec3.ZERO, 3.4F, i == 0 ? AeonArts.GOLD : AeonArts.VIOLET, 24);
		}
		float dmg() { return (float) (7 + power * 5.5) * (down >= 0 ? 1.25F : 1); }
		void time() {
			int t = (age - 60) % 300;
			if (t == 60) { hand = 110; ang = Math.atan2(p.getZ() - c.z, p.getX() - c.x) + 1.6; say(p, "시곗바늘이 광장을 돕니다. 바늘이 오면 뛰어넘으세요!"); for (int r = 5; r <= 17; r += 6) Vfx.circle(l, c.add(0, .1, 0), r, AeonArts.GOLD, 110, false); Fx.sound(l, c, SoundEvents.BELL_BLOCK, 2F, .5F); }
			if (t == 210 || t == 232 || t == 254) { mark(p.position(), 3.4, 26, dmg(), AeonArts.GOLD); ChronoArts.face(l, p.position().add(0, .15, 0), 3.4F, AeonArts.MINT, 26, ChronoArts.FLAT); }
		}
		void space() {
			int t = (age - 60) % 260; Vec3 at = p.position();
			if (t == 30 || t == 46 || t == 62) { double a = l.getRandom().nextDouble() * Math.PI; Vec3 q = new Vec3(at.x, c.y, at.z), d = new Vec3(Math.cos(a), 0, Math.sin(a)); cuts.add(new double[]{q.x, q.y, q.z, d.x, d.z, 24, dmg()}); Vfx.beam(l, q.subtract(d.scale(16)).add(0, .15, 0), q.add(d.scale(16)).add(0, .15, 0), .22F, 0xE070FF, 24, 0); Fx.sound(l, q, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, .6F); }
			if (t == 130 || t == 156) { mark(at, 3.2, 24, dmg(), AeonArts.VIOLET); fx(SpaceArts.CUBE, at.add(0, 1.6, 0), Vec3.ZERO, 3, SpaceArts.VIOLET, SpaceArts.CRUSH + 14); }
			if (t == 215) { Mob m = boss[1]; Vec3 to = new Vec3(at.x, c.y + .3, at.z).add(p.getLookAngle().multiply(-1, 0, -1).normalize().scale(2.5)); fx(SpaceArts.BLINK, m.position().add(0, 1.6, 0), to.add(0, 1.6, 0), 1, SpaceArts.VIOLET, 22); m.teleportTo(to.x, to.y, to.z); Fx.sound(l, to, SoundEvents.PLAYER_TELEPORT, 1.2F, .7F); mark(to, 3.6, 16, dmg(), AeonArts.VIOLET); }
		}
		/** 광장을 도는 바늘: 땅에 붙어 있어 뛰어넘을 수 있음 */
		void hands() {
			if (hand <= 0) return; hand--; double a0 = ang; ang += .045; Vec3 d = new Vec3(Math.cos(ang), 0, Math.sin(ang)); if (hand % 2 == 0) Vfx.beam(l, c.add(d.scale(3)).add(0, .35, 0), c.add(d.scale(17)).add(0, .35, 0), .3F, hand > 98 ? 0x806030 : 0xFFC860, 3, 0);
			if (hand % 14 == 0) Fx.sound(l, c, SoundEvents.UI_BUTTON_CLICK.value(), 1.4F, .6F); if (hand > 98) return;
			Vec3 v = p.position().subtract(c); double r = Math.hypot(v.x, v.z), da = Mth.wrapDegrees(Math.toDegrees(Math.atan2(v.z, v.x) - a0)); if (r > 2.5 && r < 17.3 && da >= -1.5 && da < Math.toDegrees(.045) + 1.5 && v.y < .55 && v.y > -1) hurt(dmg() * 1.1F, 0, .5, 0);
		}
		void lines() {
			for (var it = cuts.iterator(); it.hasNext(); ) { double[] q = it.next(); if (--q[5] > 0) continue; it.remove(); Vec3 o = new Vec3(q[0], q[1], q[2]), d = new Vec3(q[3], 0, q[4]), v = p.position().subtract(o); float yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x));
				for (int i = -2; i <= 2; i++) fx(SpaceArts.CUT, o.add(d.scale(i * 6.4)).add(0, 1.3, 0), new Vec3(yaw, 0, i * 7), 7.4F, SpaceArts.VIOLET, 16); Fx.sound(l, o, SoundEvents.GLASS_BREAK, 1.4F, .8F);
				if (Math.abs(v.x * d.x + v.z * d.z) < 16.5 && Math.abs(v.x * d.z - v.z * d.x) < 1.2 && Math.abs(v.y) < 3) hurt((float) q[6], 0, .4, 0); }
		}
		void mark(Vec3 at, double r, int w, double dmg, int color) { Vec3 q = new Vec3(at.x, c.y, at.z); marks.add(new double[]{q.x, q.y, q.z, r, w, dmg}); Vfx.circle(l, q.add(0, .08, 0), (float) r, color, w + 2, false); Vfx.ring(l, q.add(0, .1, 0), (float) r, .3F, .1F, .35F, 0x8FE4FF, w, true); }
		void hit(Vec3 at, double r, double dmg) {
			fx(AeonArts.BURST, at.add(0, .8, 0), Vec3.ZERO, (float) r, AeonArts.TEAL, 20); Vfx.ring(l, at, .4F, (float) r * 1.2F, .5F, .7F, AeonArts.TEAL, 12, true); Fx.sound(l, at, SoundEvents.GENERIC_EXPLODE.value(), .8F, 1.2F); CombatFxNet.shake(l, at, 14, .3F);
			double d = Math.hypot(p.getX() - at.x, p.getZ() - at.z); if (d < r + .3 && Math.abs(p.getY() - at.y) < 3.5) hurt((float) dmg, d < .1 ? 0 : (p.getX() - at.x) / d * .4, .5, d < .1 ? 0 : (p.getZ() - at.z) / d * .4);
		}
		void hurt(float n, double x, double y, double z) { Mob by = Foes.gone(boss[0]) ? boss[1] : boss[0]; if (Foes.gone(by)) return; p.hurtServer(l, l.damageSources().mobAttack(by), n); Fx.launch(p, x, y, z); }
		void fx(int kind, Vec3 a, Vec3 b, float size, int color, int life) { CombatFxNet.vfx(l, new CombatFxNet.Vfx(kind, (float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z, size, color, life, 0, 0)); }
		void win() {
			close(); Vfx.sun(l, c.add(0, 5, 0), 5, AeonArts.TEAL, 20); Vfx.beam(l, c, c.add(0, 90, 0), 5, AeonArts.GOLD, 80, Vfx.GROW); CombatFxNet.shake(l, c, 50, 1F); Fx.sound(l, c, SoundEvents.GLASS_BREAK, 2F, .6F); Fx.sound(l, c, SoundEvents.BELL_RESONATE, 2F, 1F);
			Achieve.grant(p, "aeon/root", "start"); Achieve.grant(p, "aeon/shadows"); Characters.calm(p); p.setHealth(p.getMaxHealth());
			if (kind >= 2) { Jobs.advance(p, kind, 1); if (kind == 3) Achieve.grant(p, "aeon/eternal"); return; }
			TimeLife.set(p, "aeonWon", 1); title(p, "두 그림자가 하나로", "제단에서 두 캐릭터를 합칠 수 있습니다", AeonArts.GOLD); say(p, "시험을 넘었습니다. 시공의 제단을 우클릭해 두 캐릭터를 합치세요. (나중에 와도 됩니다)");
		}
		void close() { over = true; for (var b : bar) b.removeAllPlayers(); for (Mob m : boss) if (m != null && !m.isDeadOrDying()) m.discard(); }
	}
	private static void title(ServerPlayer p, String a, String b, int color) {
		if (p.connection == null) return; p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 60, 16)); p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(b).withStyle(ChatFormatting.GRAY)));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(a).withStyle(s -> s.withColor(color).withBold(true))));
	}

	/** 점검: 시공술사 Lv 60으로 시험 → 하나만 쓰러뜨리면 되살아나고, 둘 다 쓰러뜨리면 2차 전직 */
	public static String trial(ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); ServerLevel l = (ServerLevel) p.level(); boolean was = Aeon.done; Aeon.done = true; cur = null; l.getChunk(Aeon.ALTAR); var mode = p.gameMode(); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.snapTo(Aeon.CX + 4.5, Aeon.Y + 1, Aeon.CZ + .5, 0, 0);
		ModGrowth.set(p, new com.elementalweapons.growth.Growth(60, 0, 0, 0, 0, 0, 0, com.elementalweapons.item.PlayerClass.AEONIST.ordinal())); p.setAttached(com.elementalweapons.growth.Evolution.ELEMENT, 6); p.setAttached(Jobs.DATA, Jobs.Data.DEFAULT);
		if (!start(p)) bad.append(" 시험 시작"); else { Fight f = cur; for (int i = 0; i < 62; i++) f.tick(); if (f.boss[0] == null || f.boss[1] == null) bad.append(" 그림자 없음"); else {
			if (f.boss[0].getMaxHealth() < 600 || f.boss[1].getMaxHealth() < 600) bad.append(" 체력 ").append(f.boss[0].getMaxHealth()).append('/').append(f.boss[1].getMaxHealth()); p.setPermanentlyInvulnerable(true); for (int i = 0; i < 260; i++) f.tick();
			f.boss[0].setHealth(0); for (int i = 0; i < REWIND + 2; i++) f.tick(); if (Foes.gone(f.boss[0]) || f.over) bad.append(" 되감기"); f.boss[0].setHealth(0); f.tick(); f.boss[1].setHealth(0); f.tick(); if (!f.over || Jobs.get(p).stage() != 2) bad.append(" 전직 ").append(Jobs.get(p).stage()); p.setPermanentlyInvulnerable(false); } }
		if (cur != null) cur.close(); cur = null; Aeon.done = was; p.setGameMode(mode); p.setAttached(Jobs.DATA, Jobs.Data.DEFAULT); return bad.toString();
	}
}
