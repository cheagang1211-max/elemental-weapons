package com.elementalweapons.chronos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Achieve;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.mob.SkyDragon;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;
import com.elementalweapons.trial.DailyQuests;
import com.elementalweapons.world.sky.Chronos;

/** 시간 경주: 빛의 고리를 차례로 지남. 달리기(고리 길 한 바퀴) · 도약(고리가 다음 고리로 튕겨 줌) · 용 비행 */
public final class SkyRace {
	private SkyRace() {}

	public static final String[] NAME = {"고리 길 달리기", "대시계탑 오르기", "용의 하늘길"};
	public static final String[] DESC = {"성 안 고리 길을 한 바퀴. 고리를 지나면 빨라져요", "고리가 다음 고리로 튕겨 줘요. 방향을 잡으며 탑 꼭대기까지", "용을 타고 첫 고리를 지나면 시작. 섬 둘레를 한 바퀴"};
	/** 금·은·동 (초) */
	public static final int[][] MEDAL = {{68, 80, 110}, {24, 34, 60}, {32, 42, 65}};
	private static final int[] COLOR = {0x8FE8FF, 0xFFD37A, 0xFF9A7A};
	private static final double[] SIZE = {4, 3.8, 9};
	private static final Vec3[][] RINGS = new Vec3[3][];
	static {
		RINGS[0] = new Vec3[21]; for (int i = 0; i <= 20; i++) { double a = Math.PI / 2 + i * Math.PI / 10; RINGS[0][i] = new Vec3(Math.cos(a) * 92.5, 2.4, Math.sin(a) * 92.5); }
		RINGS[1] = new Vec3[17]; for (int i = 0; i <= 16; i++) { double a = -Math.PI / 2 + i * Math.PI / 4; RINGS[1][i] = new Vec3(Math.cos(a) * 27, 2.4 + i * 7, Math.sin(a) * 27); }
		RINGS[2] = new Vec3[21]; for (int i = 0; i <= 20; i++) { double a = Math.PI / 2 + i * Math.PI / 10; RINGS[2][i] = new Vec3(Math.cos(a) * 152, 46 + 16 * Math.sin(i * Math.PI / 5), Math.sin(a) * 152); }
	}
	private static Vec3 ring(int c, int i) { return RINGS[c][i].add(Chronos.CX + .5, Chronos.Y, Chronos.CZ + .5); }

	public record Rank(int course, String id, String name, int ticks) {
		static final Codec<Rank> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("course").forGetter(Rank::course), Codec.STRING.fieldOf("id").forGetter(Rank::id),
				Codec.STRING.fieldOf("name").forGetter(Rank::name), Codec.INT.fieldOf("ticks").forGetter(Rank::ticks)).apply(i, Rank::new));
	}
	private static final AttachmentType<List<Rank>> RANKS = AttachmentRegistry.<List<Rank>>builder().persistent(Rank.CODEC.listOf()).buildAndRegister(ElementalWeaponsMod.id("race_ranks"));
	private static final Map<UUID, Run> RUNS = new HashMap<>();

	static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(s -> RUNS.clear());
		ServerTickEvents.END_SERVER_TICK.register(s -> RUNS.values().removeIf(r -> { try { return r.tick(); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[CHRONOS] 경주 오류", t); return true; } }));
	}
	static void info(ServerLevel l, List<Integer> n, List<String> s) {
		int[] c = new int[3];
		for (Rank r : l.getServer().overworld().getAttachedOrElse(RANKS, List.of())) if (c[r.course]++ < 5) s.add(r.course + "|" + r.name + "|" + time(r.ticks));
	}
	public static String time(long ticks) { return String.format("%d:%02d.%02d", ticks / 1200, ticks / 20 % 60, ticks % 20 * 5); }
	/** 0 금, 1 은, 2 동, 3 없음 */
	public static int medal(int c, long ticks) { if (ticks <= 0) return 3; for (int i = 0; i < 3; i++) if (ticks <= MEDAL[c][i] * 20L) return i; return 3; }
	public static boolean racing(ServerPlayer p) { return RUNS.containsKey(p.getUUID()); }

	public static boolean start(ServerPlayer p, int c) {
		if (c < 0 || c > 2) return false;
		RUNS.put(p.getUUID(), new Run(p, c));
		return true;
	}

	private static final class Run {
		final UUID id; final ServerLevel l; final int c; int next, age, count, slow; Vec3 prev; ServerPlayer p;
		Run(ServerPlayer p, int c) {
			this.p = p; id = p.getUUID(); l = (ServerLevel) p.level(); this.c = c;
			if (c < 2) { count = 70; next = 1; hold(); } else { p.sendSystemMessage(Component.literal("⌛ 용을 타고 남쪽 하늘의 첫 고리를 지나면 시작합니다. (90초 안에)").withStyle(ChatFormatting.GOLD)); count = 1800; }
		}
		void hold() { put(ring(c, next - 1).add(0, -1.4, 0)); }
		void put(Vec3 v) {
			if (p.isPassenger()) p.stopRiding();
			Vec3 d = ring(c, next).subtract(v); float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
			p.teleportTo(v.x, v.y, v.z); p.connection.teleport(v.x, v.y, v.z, yaw, 0); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance(); prev = p.position();
		}
		void say(String s) { p.connection.send(new ClientboundSetTitlesAnimationPacket(0, 16, 6)); p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(s).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))); }
		boolean quit(String why) { p.sendSystemMessage(Component.literal("⌛ 경주를 그만둡니다: " + why).withStyle(ChatFormatting.GRAY)); return true; }
		boolean tick() {
			p = l.getServer().getPlayerList().getPlayer(id);
			if (p == null || p.level() != l || !p.isAlive() || p.isSpectator()) return true;
			if (!Chronos.inside(p.getX(), p.getZ())) return quit("크로노스를 벗어났습니다");
			marks();
			if (c < 2 && count > 0) {
				if (count % 20 == 0) { int k = count / 20; say(k > 0 ? "" + k : "출발!"); Fx.sound(l, p.position(), SoundEvents.NOTE_BLOCK_PLING, 1, k == 0 ? 1.6F : .9F); }
				if (--count > 0) { if (p.position().distanceTo(ring(c, 0).add(0, -1.4, 0)) > .8 && count % 4 == 0) hold(); return false; }
				say("출발!"); Fx.sound(l, p.position(), SoundEvents.NOTE_BLOCK_PLING, 1.2F, 1.8F); if (c == 1) launch(); else boost(); prev = p.position(); return false;
			}
			Vec3 now = p.position().add(0, c == 2 ? 0 : 1, 0), was = prev == null ? now : prev; prev = now;
			if (c == 2 && next == 0) {   // 용: 첫 고리를 지나야 시작
				if (--count <= 0) return quit("시간이 지났습니다");
				if (count % 10 == 0) p.sendOverlayMessage(Component.literal(ClockEvents.arrow(p, ring(2, 0)) + " 출발 고리까지 " + (int) now.distanceTo(ring(2, 0)) + "칸").withStyle(ChatFormatting.GOLD));
				if (p.getVehicle() instanceof SkyDragon && hit(was, now, ring(2, 0))) { next = 1; age = 0; say("출발!"); pass(0); }
				return false;
			}
			age++;
			if (c == 2 && !(p.getVehicle() instanceof SkyDragon)) return quit("용에서 내렸습니다");
			if (c < 2 && p.isPassenger()) return quit("탈것을 탔습니다");
			if (was.distanceTo(now) > 14) return quit("순간 이동했습니다");
			if (age > MEDAL[c][2] * 20 * 3) return quit("시간이 너무 오래 걸렸습니다");
			if (age % 2 == 0) p.sendOverlayMessage(Component.literal(ClockEvents.arrow(p, ring(c, next)) + "  " + time(age) + "   고리 " + next + "/" + (RINGS[c].length - 1)).withStyle(ChatFormatting.AQUA));
			if (hit(was, now, ring(c, next))) {
				pass(next); next++;
				if (next >= RINGS[c].length) { finish(); return true; }
				if (c == 1) launch(); else if (c == 0) boost();
			} else if (c == 1 && (now.y < ring(1, next).y - 11 || p.onGround() && ++slow > 30)) { slow = 0; hold(); launch(); }   // 떨어지면 지난 고리에서 다시
			return false;
		}
		boolean hit(Vec3 a, Vec3 b, Vec3 r) { Vec3 d = b.subtract(a); double t = d.lengthSqr() < 1e-6 ? 0 : Math.max(0, Math.min(1, r.subtract(a).dot(d) / d.lengthSqr())); return a.add(d.scale(t)).distanceTo(r) < SIZE[c]; }
		void boost() { p.addEffect(new MobEffectInstance(MobEffects.SPEED, 50, 1, true, false, false)); }
		/** 다음 고리 조금 앞까지 날아가는 속도 (공기 저항까지 셈) */
		void launch() {
			Vec3 v = throwTo(p.position().add(0, 1, 0), ring(1, next)); Fx.launch(p, v.x, v.y, v.z); p.resetFallDistance(); prev = null;
			Vfx.ring(l, p.position(), .4F, 3.5F, .3F, .6F, COLOR[1], 10, true); Fx.sound(l, p.position(), SoundEvents.FIREWORK_ROCKET_LAUNCH, .9F, 1.3F); p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 4, true, false, false));
		}
		void pass(int i) { Vec3 r = ring(c, i); Fx.sound(l, r, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, .7F + i * .05F); Fx.burst(l, Fx.dust(COLOR[c], 1.8F), r, 24, 1, .12); Vfx.circle(l, r, (float) SIZE[c] * 1.5F, 0xFFFFFF, 10, true); }
		void marks() {
			if ((age + count) % 10 != 0) return;
			for (int i = next; i < Math.min(RINGS[c].length, next + 2); i++) { Vec3 r = ring(c, i); Vfx.circle(l, r, (float) SIZE[c] * (i == next ? 1 : .7F), i == next ? COLOR[c] : 0x8088A0, 12, true); if (i == next) { Vfx.beam(l, r.add(0, SIZE[c] + 1, 0), r.add(0, SIZE[c] + 26, 0), .5F, COLOR[c], 12, 0); Fx.burst(l, Fx.dust(COLOR[c], 1.4F), r, 6, SIZE[c] * .35, .01); } }
		}
		void finish() {
			int m = medal(c, age); String[] ko = {"금메달", "은메달", "동메달", "완주"}; int[] col = {0xFFD34D, 0xD8E4F0, 0xE09A5A, 0xA0A8B8};
			say(time(age)); long best = TimeLife.get(p, "race" + c); int had = medal(c, best);
			if (best == 0 || age < best) { TimeLife.set(p, "race" + c, age); record(p, c, age); }
			List<ItemStack> get = new ArrayList<>(); int sh = 0; int[] first = {10, 6, 3, 2};
			if (best == 0 || m < had) { for (int i = m; i < (best == 0 ? 4 : had); i++) sh += first[i]; if (m == 0) get.add(new ItemStack(ModItems.BLESS_STONE)); get.add(new ItemStack(ModItems.ENHANCE_STONE, 4 - Math.min(3, m))); }
			else if (TimeLife.get(p, "raceDay" + c) != TimeLife.today()) sh = 3;
			TimeLife.set(p, "raceDay" + c, TimeLife.today());
			if (sh > 0) get.add(0, new ItemStack(TimeLife.shard(), sh));
			TimeLife.reward(p, NAME[c] + " " + time(age) + " — " + ko[m] + (best > 0 && age < best ? " (새 기록!)" : ""), TimeLife.xp(p, sh > 0 ? .12 : .03), get.toArray(ItemStack[]::new));
			Vfx.beam(l, p.position(), p.position().add(0, 20, 0), 2, col[m], 30, Vfx.GROW); Fx.sound(l, p.position(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1, 1.1F);
			if (c == 1) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300, 0, true, false, true));
			DailyQuests.add(p, DailyQuests.Kind.RACE, -1, 1); Achieve.grant(p, "time/race"); boolean gold = true; for (int i = 0; i < 3; i++) gold &= medal(i, TimeLife.get(p, "race" + i)) == 0; if (gold) Achieve.grant(p, "time/race_gold");
		}
	}
	private static final int FLY = 28;
	private static Vec3 throwTo(Vec3 a, Vec3 b) {
		double ay = 0, drop = 0, v = 0, g = 1; for (int i = 0; i < FLY; i++) { ay += g; g *= .98; drop += v; v = (v - .08) * .98; }
		double hz = (1 - Math.pow(.91, FLY)) / .09; Vec3 d = b.subtract(a), h = d.multiply(1, 0, 1); double len = Math.max(.1, h.length()); h = h.scale(Math.max(1, len - 4.5) / len / hz);
		return new Vec3(h.x, (d.y - drop) / ay, h.z);
	}
	private static void record(ServerPlayer p, int c, int t) {
		ServerLevel ow = p.level().getServer().overworld(); List<Rank> r = new ArrayList<>(ow.getAttachedOrElse(RANKS, List.of()));
		r.removeIf(x -> x.course == c && x.id.equals(p.getStringUUID())); r.add(new Rank(c, p.getStringUUID(), p.getName().getString(), t)); r.sort(Comparator.comparingInt(Rank::ticks));
		int[] n = new int[3]; r.removeIf(x -> n[x.course]++ >= 20); ow.setAttached(RANKS, List.copyOf(r));
	}

	static String trial(ServerLevel l, ServerPlayer p) {
		StringBuilder bad = new StringBuilder();
		// 던진 자리가 정말 다음 고리 가까이에 닿는지
		for (int i = 1; i < RINGS[1].length; i++) { Vec3 x = RINGS[1][i - 1].add(0, -.4, 0), v = throwTo(x, RINGS[1][i]); double near = 99; for (int t = 0; t < 45; t++) { x = x.add(v); v = new Vec3(v.x * .91, (v.y - .08) * .98, v.z * .91); near = Math.min(near, x.distanceTo(RINGS[1][i])); } if (near > 5.5 || near < 3) { bad.append(" 도약").append(i).append('=').append(String.format("%.1f", near)); break; } }
		if (medal(0, 0) != 3 || medal(0, 68 * 20) != 0 || medal(0, 68 * 20 + 1) != 1 || medal(0, 9999) != 3 || !time(1230).equals("1:01.50")) bad.append(" 메달");
		return bad.toString();
	}
}
