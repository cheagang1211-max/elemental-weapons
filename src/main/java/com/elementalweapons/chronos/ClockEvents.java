package com.elementalweapons.chronos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Achieve;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;
import com.elementalweapons.trial.DailyQuests;
import com.elementalweapons.world.sky.Chronos;

/**
 * 종이 부르는 일: 게임 시각으로 여섯 시간마다(약 5분) 크로노스에 사람이 있으면 들판 한 곳에서 일이 벌어짐.
 *  시간의 균열(셋 닫기) · 황금 태엽병(도망치는 넷 잡기) · 별똥별 밤(조각 줍기) · 거신의 그림자(큰 적)
 */
public final class ClockEvents {
	private ClockEvents() {}

	public enum Kind {
		RIFT("시간의 균열", "갈라진 시간 틈 셋을 닫으세요. 틈에서 나온 적을 쓰러뜨리면 닫힙니다", 0xB070FF, 20 * 300), GOLD("황금 태엽병", "도망치는 황금 태엽병 넷을 잡으세요", 0xFFD34D, 20 * 200),
		STARS("별똥별 밤", "떨어지는 별 조각 열둘을 주우세요. 떨어지는 자리는 피하세요", 0x8FD8FF, 20 * 180), GIANT("거신의 그림자", "들판에 나타난 거대한 그림자를 쓰러뜨리세요", 0xFF7A5A, 20 * 300);
		public final String ko, desc; public final int color, limit;
		Kind(String ko, String desc, int color, int limit) { this.ko = ko; this.desc = desc; this.color = color; this.limit = limit; }
	}
	private static final String[] SHORT = {"틈 셋을 닫으세요", "넷을 모두 잡으세요", "별 조각 열둘 줍기", "거신을 쓰러뜨리세요"};
	private static Event cur;
	private static int last = -1;

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(s -> cur = null);
		ServerLifecycleEvents.SERVER_STOPPING.register(s -> { if (cur != null) cur.close(); cur = null; });
		ServerTickEvents.END_SERVER_TICK.register(s -> {
			if (cur == null) return;
			try { cur.tick(); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[CHRONOS] 사건 오류", t); cur.close(); }
			if (cur.over) cur = null;
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> { if (cur != null && e instanceof Mob m) cur.died(m, e.getKillCredit() instanceof ServerPlayer p ? p : null); });
	}

	/** 시계탑이 정각을 칠 때마다 불림 */
	public static void strike(ServerLevel l, int hour) {
		if (hour % 6 != 0 || cur != null) return;
		List<ServerPlayer> in = visitors(l);
		if (in.isEmpty()) return;
		int k = l.getRandom().nextInt(Kind.values().length - 1); if (k >= last && last >= 0) k++;   // 바로 앞과 같은 일은 피함
		if (last < 0) k = l.getRandom().nextInt(Kind.values().length);
		begin(l, Kind.values()[k], in.get(l.getRandom().nextInt(in.size())));
	}
	private static List<ServerPlayer> visitors(ServerLevel l) { List<ServerPlayer> r = new ArrayList<>(); for (ServerPlayer p : l.players()) if (p.isAlive() && !p.isSpectator() && Chronos.inside(p.getX(), p.getZ())) r.add(p); return r; }

	public static boolean begin(ServerLevel l, Kind k, ServerPlayer near) {
		if (cur != null || !Chronos.done) return false;
		Vec3 c = spot(l, near.position()); if (c == null) return false;
		last = k.ordinal(); cur = new Event(l, k, c); cur.announce();
		return true;
	}

	/** 가까운 들판의 평평한 자리 */
	private static Vec3 spot(ServerLevel l, Vec3 from) {
		Vec3 best = null; double bd = 1e9; var r = l.getRandom();
		for (int i = 0; i < 60; i++) {
			double a = r.nextDouble() * Math.PI * 2, q = 138 + r.nextDouble() * 26; if (Math.abs(Math.sin(a * 2)) < .3) continue;
			double x = Chronos.CX + Math.cos(a) * q, z = Chronos.CZ + Math.sin(a) * q, d = Math.hypot(x - from.x, z - from.z);
			if (d > bd) continue;
			int y = top(l, x, z), lo = y, hi = y;
			for (int k = 0; k < 8; k++) for (int w = 4; w <= 12; w += 4) { int h = top(l, x + Math.cos(k * .785) * w, z + Math.sin(k * .785) * w); lo = Math.min(lo, h); hi = Math.max(hi, h); }
			if (hi - lo > (i < 40 ? 4 : 9) || y < Chronos.Y - 12) continue;
			best = new Vec3(x, y, z); bd = Math.max(d, 40);
		}
		return best;
	}
	private static int top(ServerLevel l, double x, double z) { int a = Mth.floor(x), b = Mth.floor(z); l.getChunk(a >> 4, b >> 4); return l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, a, b); }

	private static final String[] ARROW = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"}, DIR = {"북쪽", "북동쪽", "동쪽", "남동쪽", "남쪽", "남서쪽", "서쪽", "북서쪽"};
	/** 보는 방향 기준 화살표 */
	static String arrow(ServerPlayer p, Vec3 to) { double yaw = Math.toDegrees(Math.atan2(-(to.x - p.getX()), to.z - p.getZ())); return ARROW[Math.floorMod((int) Math.round(Mth.wrapDegrees(yaw - p.getYRot()) / 45), 8)]; }

	private static final class Event {
		final ServerLevel l; final Kind k; final Vec3 c; final List<Mob> mobs = new ArrayList<>(); final Map<UUID, Integer> there = new HashMap<>();
		final ServerBossEvent bar; final List<double[]> marks = new ArrayList<>(); final double power; final int extra;
		int age, got, need; boolean over; double slam = -1; Vec3 slamAt;
		Event(ServerLevel l, Kind k, Vec3 c) {
			this.l = l; this.k = k; this.c = c;
			List<ServerPlayer> in = visitors(l); double lv = in.stream().mapToInt(p -> ModGrowth.get(p).level()).average().orElse(30);
			power = Math.max(0, lv - 25) * .03; extra = Math.max(0, in.size() - 1);
			bar = new ServerBossEvent(UUID.randomUUID(), Component.literal("⌛ " + k.ko), k == Kind.GIANT ? BossEvent.BossBarColor.RED : k == Kind.GOLD ? BossEvent.BossBarColor.YELLOW : k == Kind.STARS ? BossEvent.BossBarColor.BLUE : BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
			switch (k) {
				case RIFT -> { need = 3; for (int i = 0; i < 3; i++) { double a = i * 2.094 + .5; Vec3 q = ground(c.add(Math.cos(a) * 11, 0, Math.sin(a) * 11)); marks.add(new double[]{q.x, q.y, q.z, 5 + extra * 2, 0}); } }
				case GOLD -> { need = 4; for (int i = 0; i < 4; i++) add(Foes.make(l, ModMobs.TIME.get(0), c.add(Math.cos(i * 1.57) * 5, .5, Math.sin(i * 1.57) * 5), power * .7 + .5, -.5, -.15, .55, "황금 태엽병")); }
				case STARS -> need = 12;
				case GIANT -> { need = 1; add(Foes.make(l, ModMobs.TIME.get(0), c.add(0, .5, 0), 12 + power * 6 + extra * 6, .4 + power * .3, 1.9, -.1, "거신의 그림자")); }
			}
		}
		void add(Mob m) { if (m != null) mobs.add(m); }
		Vec3 ground(Vec3 v) { return new Vec3(v.x, top(l, v.x, v.z), v.z); }
		void announce() {
			String dir = DIR[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(c.x - Chronos.CX, -(c.z - Chronos.CZ))) / 45), 8)];
			for (ServerPlayer p : visitors(l)) {
				p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 60, 14));
				p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(dir + " 들판 · " + SHORT[k.ordinal()]).withStyle(ChatFormatting.GRAY)));
				p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("⌛ " + k.ko).withStyle(s -> s.withColor(k.color).withBold(true))));
				p.sendSystemMessage(Component.literal("♪ 종이 울립니다! " + dir + " 들판에 '" + k.ko + "' — " + k.desc).withStyle(s -> s.withColor(k.color)));
				for (int i = 0; i < 3; i++) Fx.sound(l, p.position(), SoundEvents.BELL_BLOCK, 1.4F, .5F + i * .12F);
			}
			Vfx.beam(l, c, c.add(0, 70, 0), 3, k.color, 100, Vfx.GROW);
		}
		void tick() {
			age++;
			List<ServerPlayer> in = visitors(l);
			for (ServerPlayer p : l.players()) if (in.contains(p)) bar.addPlayer(p); else bar.removePlayer(p);
			if (in.isEmpty() && age % 40 == 0) { close(); return; }
			for (ServerPlayer p : in) {
				double d = p.position().distanceTo(c);
				if (d < 46) there.merge(p.getUUID(), 1, Integer::sum);
				else if (age % 10 == 0 && p.getY() > Chronos.Y - 20) p.sendOverlayMessage(Component.literal(arrow(p, c) + "  " + k.ko + "  " + (int) d + "칸").withStyle(s -> s.withColor(k.color).withBold(true)));
			}
			if (age % 90 == 0) Vfx.beam(l, c, c.add(0, 70, 0), 2.2F, k.color, 95, 0);
			if (age % 6 == 0) Fx.ring(l, Fx.dust(k.color, 1.3F), c.add(0, .3, 0), 16, 14, age * .05);
			switch (k) { case RIFT -> rift(in); case GOLD -> gold(in); case STARS -> stars(in); case GIANT -> giant(in); }
			mobs.removeIf(Foes::gone);
			if (over) return;
			int left = k.limit - age; boolean hp = k == Kind.GIANT && !mobs.isEmpty();
			bar.setName(Component.literal("⌛ " + k.ko + (k == Kind.GIANT ? "" : "  " + got + "/" + need) + "  " + Math.max(0, left) / 1200 + ":" + String.format("%02d", Math.max(0, left) / 20 % 60)));
			bar.setProgress(Mth.clamp(hp ? mobs.get(0).getHealth() / mobs.get(0).getMaxHealth() : got / (float) need, 0, 1));
			if (got >= need) win(); else if (left <= 0) { for (ServerPlayer p : in) p.sendSystemMessage(Component.literal("⌛ '" + k.ko + "'이(가) 시간 속으로 사라졌습니다.").withStyle(ChatFormatting.GRAY)); close(); }
		}
		// 틈: {x, y, z, 남은 처치 수, 닫힘}
		void rift(List<ServerPlayer> in) {
			for (int i = 0; i < marks.size(); i++) { double[] q = marks.get(i); if (q[4] > 0) continue; Vec3 m = new Vec3(q[0], q[1] + 2.4, q[2]);
				if (age % 40 == 1) { Vfx.circle(l, m, 2.2F, k.color, 44, true); Vfx.circle(l, m.add(0, -2.3, 0), 2.6F, 0x6FD8FF, 44, false); }
				if (age % 3 == 0) { double a = age * .2 + i; Fx.at(l, Fx.dust(k.color, 1.8F), m.add(Math.cos(a) * 1.6, Math.sin(a * 1.4) * 1.6, Math.sin(a) * 1.6)); }
				String tag = "ew_rift_" + i;
				if (age % 25 == i * 6 && in.stream().anyMatch(p -> p.position().distanceToSqr(m) < 34 * 34)) { long n = mobs.stream().filter(x -> x.entityTags().contains(tag)).count(); if (n < 3 && n < q[3]) { Mob x = Foes.make(l, Foes.any(l), m.add(0, -1.8, 0), power, power * .35, 0, .05, null); if (x != null) { x.addTag(tag); mobs.add(x); Fx.sound(l, m, SoundEvents.PORTAL_TRIGGER, .3F, 1.8F); } } }
			}
		}
		void died(Mob m, ServerPlayer by) {
			if (!mobs.contains(m)) return;
			if (k == Kind.RIFT) for (int i = 0; i < marks.size(); i++) if (m.entityTags().contains("ew_rift_" + i)) { double[] q = marks.get(i); if (q[4] == 0 && --q[3] <= 0) { q[4] = 1; got++; Vec3 at = new Vec3(q[0], q[1] + 2.4, q[2]);
				Vfx.sun(l, at, 3, k.color, 14); Vfx.ring(l, at.add(0, -2.2, 0), .5F, 8, .4F, 1, k.color, 16, true); CombatFxNet.shake(l, at, 24, .5F); Fx.sound(l, at, SoundEvents.GLASS_BREAK, 1.4F, .6F); Fx.sound(l, at, SoundEvents.BELL_BLOCK, 1.2F, 1.2F);
				for (Mob x : mobs) if (x != m && x.entityTags().contains("ew_rift_" + i)) x.discard(); } }
			if (k == Kind.GOLD) { got++; m.spawnAtLocation(l, new ItemStack(TimeLife.shard(), 2)); Fx.burst(l, Fx.dust(0xFFD34D, 2F), m.position().add(0, 1, 0), 40, .5, .15); Fx.sound(l, m.position(), SoundEvents.EXPERIENCE_ORB_PICKUP, 1, .7F); }
			if (k == Kind.GIANT && m == mobs.get(0)) { got = 1; Vfx.sun(l, m.position().add(0, 3, 0), 6, k.color, 20); CombatFxNet.shake(l, m.position(), 40, 1.1F); Fx.sound(l, m.position(), SoundEvents.GENERIC_EXPLODE.value(), 1.6F, .6F); }
		}
		void gold(List<ServerPlayer> in) {
			for (Mob m : mobs) { if (Foes.gone(m)) continue;
				m.setTarget(null);
				if (age % 5 == 0) Fx.burst(l, Fx.dust(0xFFD34D, 1.1F), m.position().add(0, 1, 0), 2, .3, .02);
				if (age % 8 != 0) continue;
				ServerPlayer p = null; for (ServerPlayer q : in) if (p == null || q.distanceToSqr(m) < p.distanceToSqr(m)) p = q;
				Vec3 away = p != null && p.distanceToSqr(m) < 14 * 14 ? m.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(9) : new Vec3(l.getRandom().nextGaussian() * 5, 0, l.getRandom().nextGaussian() * 5);
				Vec3 to = m.position().add(away); if (to.subtract(c).horizontalDistance() > 24) to = c.add(m.position().subtract(c).yRot(.9F).multiply(1, 0, 1).normalize().scale(16));   // 들판 한쪽을 빙빙 돎
				m.getNavigation().moveTo(to.x, top(l, to.x, to.z), to.z, 1.5);
			}
			if (got < need && mobs.stream().allMatch(Foes::gone)) got = need;   // 떨어져 사라진 것도 끝난 것으로
		}
		// 별: {x, y, z, 떨어질 때까지, 놓인 시간}
		void stars(List<ServerPlayer> in) {
			if (age % 24 == 5 && marks.size() < 9) { double a = l.getRandom().nextDouble() * 6.283, q = 3 + l.getRandom().nextDouble() * 21; Vec3 g = ground(c.add(Math.cos(a) * q, 0, Math.sin(a) * q)); marks.add(new double[]{g.x, g.y, g.z, 30, 0}); Vfx.circle(l, g.add(0, .1, 0), 2, 0xFF6A5A, 30, false); }
			marks.removeIf(m -> { Vec3 g = new Vec3(m[0], m[1], m[2]);
				if (m[3] > 0) { m[3]--; Vec3 h = g.add(m[3] * .35, m[3] * 1.1, m[3] * .2); Fx.burst(l, Fx.dust(0xCFF0FF, 2F), h, 3, .15, 0); Fx.at(l, Fx.dust(0x6FC8FF, 3F), h);
					if (m[3] == 0) { Vfx.ring(l, g.add(0, .1, 0), .4F, 4, .3F, .8F, k.color, 12, true); Vfx.sun(l, g.add(0, .8, 0), 1.6F, 0xCFF0FF, 10); Fx.sound(l, g, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.4F, .7F); CombatFxNet.shake(l, g, 9, .3F);
						for (ServerPlayer p : in) if (p.position().distanceToSqr(g) < 2.2 * 2.2) p.hurtServer(l, l.damageSources().magic(), 6); }
					return false; }
				m[4]++; if (age % 4 == 0) Fx.burst(l, Fx.dust(0x9FE4FF, 1.6F), g.add(0, .7 + Math.sin(age * .15) * .2, 0), 2, .2, .01); if ((int) m[4] % 20 == 1) Vfx.sun(l, g.add(0, .8, 0), .7F, 0x9FE4FF, 22);
				if (m[4] > 8) for (ServerPlayer p : in) if (p.position().distanceToSqr(g) < 2 * 2 && got < need) { got++; if (got % 2 == 0) com.elementalweapons.trial.TrialTower.give(p, List.of(new ItemStack(TimeLife.shard()))); Fx.sound(l, g, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, .8F + got * .06F); Fx.burst(l, Fx.dust(0xFFFFFF, 1.4F), g.add(0, .8, 0), 16, .3, .1); TimeLife.say(p, "✦ 별 조각 " + got + "/" + need, ChatFormatting.AQUA); return true; }
				return m[4] > 400;
			});
		}
		void giant(List<ServerPlayer> in) {
			if (mobs.isEmpty() || Foes.gone(mobs.get(0))) { if (got == 0) close(); return; }
			Mob g = mobs.get(0);
			if (g.position().subtract(c).horizontalDistance() > 30 || g.getY() < c.y - 14) g.teleportTo(c.x, c.y + 1, c.z);
			if (g.getTarget() == null || !g.getTarget().isAlive()) for (ServerPlayer p : in) if (!p.isCreative() && p.distanceToSqr(g) < 30 * 30) { g.setTarget(p); break; }
			boolean close = in.stream().anyMatch(p -> p.distanceToSqr(g) < 24 * 24);
			if (close && age % 110 == 60) { slam = 26; slamAt = ground((g.getTarget() != null ? g.getTarget() : g).position()); Vfx.circle(l, slamAt.add(0, .1, 0), 6.5F, 0xFF3A2A, 28, false); Fx.sound(l, slamAt, SoundEvents.WARDEN_SONIC_CHARGE, 1.4F, .8F); }
			if (slam > 0) { Fx.ring(l, com.elementalweapons.boss.BossFx.WARN_RED, slamAt.add(0, .2, 0), 6.5, 26, slam * .1);
				if (slam < 12) Fx.burst(l, Fx.dust(0xFFB060, 3F), slamAt.add(0, slam * 2, 0), 4, .6, 0);
				if (--slam <= 0) { Vfx.swing(l, slamAt.add(-9, .5, 0), slamAt, 14, 0xFF8A4A, 14); Vfx.ring(l, slamAt.add(0, .1, 0), 1, 11, .6F, 1.6F, 0xFF8A4A, 18, true); Vfx.rocks(l, slamAt, 4, 14, 24); CombatFxNet.shake(l, slamAt, 30, 1F); Fx.sound(l, slamAt, SoundEvents.ANVIL_LAND, 1.4F, .5F); Fx.sound(l, slamAt, SoundEvents.GENERIC_EXPLODE.value(), 1.2F, .7F);
					for (ServerPlayer p : in) if (p.position().subtract(slamAt).horizontalDistance() < 6.5 && Math.abs(p.getY() - slamAt.y) < 4) { p.hurtServer(l, l.damageSources().mobAttack(g), (float) (9 + power * 4)); Fx.launch(p, 0, .8, 0); } } }
			if (close && age % 260 == 200 && mobs.size() < 5) for (int i = 0; i < 2 + extra; i++) add(Foes.make(l, Foes.any(l), g.position().add(l.getRandom().nextGaussian() * 4, 1, l.getRandom().nextGaussian() * 4), power * .6, power * .25, -.1, 0, null));
		}
		void win() {
			Vfx.beam(l, c, c.add(0, 60, 0), 5, 0xFFE9A8, 40, Vfx.GROW); Vfx.circle(l, c.add(0, .1, 0), 10, k.color, 50, false); Fx.sound(l, c, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.4F, 1);
			for (ServerPlayer p : visitors(l)) if (there.getOrDefault(p.getUUID(), 0) >= 60) {
				long n = TimeLife.get(p, "event") + 1; TimeLife.set(p, "event", n);
				TimeLife.reward(p, "'" + k.ko + "' 해결!", TimeLife.xp(p, k == Kind.GIANT ? .3 : .2), new ItemStack(TimeLife.shard(), k == Kind.GIANT ? 8 : k == Kind.RIFT ? 6 : 4), new ItemStack(ModItems.ENHANCE_STONE, k == Kind.GIANT ? 5 : 3), k == Kind.GIANT ? new ItemStack(ModItems.ELEMENT_ESSENCE) : new ItemStack(TimeLife.dust(), 12));
				DailyQuests.add(p, DailyQuests.Kind.EVENT, -1, 1); Achieve.grant(p, "time/event"); if (n >= 10) Achieve.grant(p, "time/event10");
			}
			close();
		}
		void close() { over = true; for (Mob m : mobs) if (!Foes.gone(m)) { Fx.burst(l, Fx.dust(k.color, 1.4F), m.position().add(0, 1, 0), 14, .5, .05); m.discard(); } mobs.clear(); bar.removeAllPlayers(); }
	}

	/** 점검: 네 가지 일이 시작되고 끝나는지 */
	static String trial(ServerLevel l, ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); Vec3 back = p.position(), at = new Vec3(p.getX(), top(l, p.getX(), p.getZ()), p.getZ()); p.setPos(at);
		for (Kind k : Kind.values()) {
			Event e = new Event(l, k, at.add(0, 0, 6));
			for (int i = 0; i < 90 && !e.over; i++) { e.age++; List<ServerPlayer> in = List.of(p); switch (k) { case RIFT -> e.rift(in); case GOLD -> e.gold(in); case STARS -> e.stars(in); case GIANT -> e.giant(in); } }
			if (k == Kind.STARS ? e.marks.isEmpty() : e.mobs.isEmpty()) bad.append(" 빈사건:").append(k.ko);
			if (k == Kind.RIFT) for (int i = 0; i < 3; i++) for (int n = 0; n < 40 && e.marks.get(i)[4] == 0; n++) { Mob m = Foes.make(l, Foes.any(l), at, 0, 0, 0, 0, null); m.addTag("ew_rift_" + i); e.mobs.add(m); e.died(m, p); m.discard(); }
			if (k == Kind.GOLD || k == Kind.GIANT) for (Mob m : List.copyOf(e.mobs)) { e.died(m, p); if (k == Kind.GIANT) break; }
			if (k != Kind.STARS && e.got < e.need) bad.append(" 안끝남:").append(k.ko);
			e.close(); if (!e.mobs.isEmpty()) bad.append(" 남은적");
		}
		p.setPos(back); return bad.toString();
	}
}
