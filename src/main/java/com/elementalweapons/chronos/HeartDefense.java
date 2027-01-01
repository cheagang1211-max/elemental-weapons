package com.elementalweapons.chronos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Achieve;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.mob.MobDef;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.mob.SafeSpawn;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;
import com.elementalweapons.trial.DailyQuests;
import com.elementalweapons.world.sky.Chronos;
import com.elementalweapons.world.sky.TownStates;

/** 태엽 심장 지키기: 지하 기관실의 신호등에서 시작. 네 문에서 몰려오는 적에게서 심장을 지키며, 물결마다 카드 한 장으로 강해짐. 열 물결 */
public final class HeartDefense {
	private HeartDefense() {}

	public static final int TOP = 10, R = 26;
	private static final int SLOTS = 4, Y = 150, Z0 = 62000;
	public static final String[] CARD = {"태엽 포탑", "심장 고치기", "날 선 시간", "가벼운 발", "단단한 껍질", "느려진 세계", "생명의 톱니", "연쇄 폭발", "파편 저금"};
	public static final String[] TEXT = {"적을 쏘는 포탑 하나를 세움 (넷까지)", "심장을 40% 고침", "모두의 공격력 +25%", "모두의 이동 속도 +15%", "심장의 최대 힘 +35%", "적의 걸음 -12%", "모두의 최대 체력 +20%, 모두 회복", "쓰러진 적이 터져 둘레 적에게 피해", "끝날 때 받는 파편 +30%"};
	public static final int[] TINT = {0xFFB060, 0xFF7A8A, 0xFF5A4A, 0x9CF0FF, 0xD8D0C0, 0x9A8AFF, 0x8AF08A, 0xFF9A3A, 0xFFD34D};

	public record Rank(String id, String name, int wave) {
		static final Codec<Rank> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("id").forGetter(Rank::id), Codec.STRING.fieldOf("name").forGetter(Rank::name), Codec.INT.fieldOf("wave").forGetter(Rank::wave)).apply(i, Rank::new));
	}
	private static final AttachmentType<List<Rank>> RANKS = AttachmentRegistry.<List<Rank>>builder().persistent(Rank.CODEC.listOf()).buildAndRegister(ElementalWeaponsMod.id("heart_ranks"));
	private static final Game[] RUN = new Game[SLOTS];

	static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(s -> java.util.Arrays.fill(RUN, null));
		ServerTickEvents.END_SERVER_TICK.register(s -> {
			for (int i = 0; i < SLOTS; i++) if (RUN[i] != null) {
				try { RUN[i].tick(); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[HEART] 오류", t); RUN[i].end(false); }
				if (RUN[i].over) RUN[i] = null;
			}
			if (s.getTickCount() % 40 == 19) for (ServerPlayer p : s.overworld().players()) if (inRoom(p) && run(p) == null && !p.isCreative()) home(p);
		});
		ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, n) -> { if (!(e instanceof ServerPlayer p)) return true; Game g = run(p); if (g == null || !inRoom(p)) return true; g.fallen(p); return false; });
	}
	public static boolean inRoom(ServerPlayer p) { return inRoom(p.position()); }
	public static boolean inRoom(net.minecraft.world.phys.Vec3 v) { return Math.abs(v.x - 30000) < 80 && v.z > Z0 - 80 && v.z < Z0 + SLOTS * 256; }
	private static ServerPlayer tester;   // 자동 점검용
	private static ServerPlayer find(ServerLevel l, UUID id) { return tester != null && tester.getUUID().equals(id) ? tester : l.getServer().getPlayerList().getPlayer(id); }
	private static Game run(ServerPlayer p) { for (Game g : RUN) if (g != null && g.who.contains(p.getUUID())) return g; return null; }
	static void info(ServerLevel l, List<String> s) { for (Rank r : l.getServer().overworld().getAttachedOrElse(RANKS, List.of())) if (s.size() < 6) s.add(r.name + "|" + r.wave); }

	public static boolean start(ServerPlayer p) {
		if (run(p) != null) return false;
		int slot = -1; for (int i = 0; i < SLOTS && slot < 0; i++) if (RUN[i] == null) slot = i;
		if (slot < 0) { TimeLife.say(p, "기관실이 꽉 찼습니다. 잠시 뒤에 다시 오세요", ChatFormatting.RED); return false; }
		ServerLevel l = (ServerLevel) p.level(); List<ServerPlayer> party = new ArrayList<>(List.of(p));
		for (ServerPlayer q : l.players()) if (q != p && q.isAlive() && !q.isSpectator() && q.distanceToSqr(p) < 8 * 8 && run(q) == null) party.add(q);
		RUN[slot] = new Game(l, slot, party);
		return true;
	}
	private static void home(ServerPlayer p) {
		if (p.isPassenger()) p.stopRiding();
		clean(p); BlockPos b = TimeLife.post(TimeLife.HEART); p.teleportTo(b.getX() + .5, b.getY(), b.getZ() + 4.5); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance(); p.clearFire();
	}
	private static void clean(ServerPlayer p) { for (var a : List.of(Attributes.ATTACK_DAMAGE, Attributes.MOVEMENT_SPEED, Attributes.MAX_HEALTH)) TimeLife.mod(p, a, "heart_card", 0, null); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth()); }
	static void pick(ServerPlayer p, int i) { Game g = run(p); if (g != null) g.choose(i, p); }

	/** 둥근 기관실: 톱니 바닥, 네 문, 가운데 심장 받침 */
	private static void room(ServerLevel l, BlockPos c) {
		for (int x = c.getX() - R - 4 >> 4; x <= c.getX() + R + 4 >> 4; x++) for (int z = c.getZ() - R - 4 >> 4; z <= c.getZ() + R + 4 >> 4; z++) l.getChunk(x, z);
		BlockState a = TownStates.of("deepslate_tiles"), b = TownStates.of("waxed_cut_copper"), g = TownStates.of("gold_block"), w = TownStates.of("polished_deepslate"), cu = TownStates.of("waxed_oxidized_cut_copper"), li = TownStates.of("ochre_froglight"), air = TownStates.of("air"), bar = TownStates.of("barrier"), lava = TownStates.of("orange_stained_glass"), glow = TownStates.of("shroomlight"), glass = TownStates.of("red_stained_glass");
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int x = -R - 3; x <= R + 3; x++) for (int z = -R - 3; z <= R + 3; z++) {
			double d = Math.hypot(x, z), t = Math.atan2(z, x); if (d > R + 3) continue;
			boolean lane = Math.min(Math.abs(x), Math.abs(z)) <= 2, edge = Math.min(Math.abs(x), Math.abs(z)) == 3, wall = d > R - .5, door = Math.min(Math.abs(x), Math.abs(z)) <= 3, post = Math.abs(Math.sin(t * 8)) * d < 1.6;
			boolean tooth = d > 15 && d < 17 + (Math.cos(t * 16) > 0 ? 1.8 : 0), vein = !lane && d > 7 && d < 14.4 && Math.abs(Math.sin(t * 4 + d * .16)) * d < 1;
			for (int y = -3; y <= 17; y++) {
				BlockState s;
				if (y < -1) s = w;
				else if (y == -1) s = vein ? glow : w;
				else if (y == 0) s = vein ? lava : d < 3.4 ? g : d < 5 ? cu : edge ? g : lane ? w : tooth ? b : Math.abs(d - 21) < .6 ? cu : a;
				else if (y == 17) s = bar;
				else if (wall) s = d > R + 1.8 ? bar : door ? y < 7 ? d > R + .6 ? li : air : y == 7 ? g : w : y > 12 ? post ? b : air : post ? y % 5 == 0 ? li : b : y % 6 == 0 ? cu : w;
				else if (y <= 7 && d < 2.6) s = y == 1 || y == 7 ? d < 2.3 ? g : cu : y == 2 || y == 6 ? d < 1.5 ? b : air : d < 1.2 ? glow : d < 2.3 ? glass : air;   // 놋쇠 틀 속 붉은 심장
				else s = air;
				if (y > 0 && d > R + .7 && s == air) s = bar;
				p.set(c.getX() + x, c.getY() + y, c.getZ() + z);
				if (l.getBlockState(p) != s) l.setBlock(p, s, 18);
			}
		}
	}

	private static final class Game {
		final ServerLevel l; final BlockPos block; final Vec3 c; final Set<UUID> who = new HashSet<>(); final List<Mob> mobs = new ArrayList<>(); final List<Vec3> guns = new ArrayList<>();
		final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.literal("태엽 심장"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
		final int[] have = new int[CARD.length]; int wave, age, pause = 80, toSpawn, deal; int[] cards; boolean over, fighting; double hp = 100, max = 100;
		Game(ServerLevel l, int slot, List<ServerPlayer> party) {
			this.l = l; block = new BlockPos(30000, Y, Z0 + slot * 256); c = Vec3.atBottomCenterOf(block).add(0, 1, 0); room(l, block);
			for (ServerPlayer p : party) { who.add(p.getUUID()); if (p.isPassenger()) p.stopRiding(); p.teleportTo(c.x + 5, c.y, c.z + 5); p.setYRot(135); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance(); bar.addPlayer(p); }
			title(party, "태엽 심장 지키기", "네 문에서 오는 적이 심장에 닿지 않게 하세요");
		}
		void title(List<ServerPlayer> ps, String a, String b) { for (ServerPlayer p : ps) { p.connection.send(new ClientboundSetTitlesAnimationPacket(6, 40, 10)); p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(b).withStyle(ChatFormatting.GRAY))); p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(a).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))); } }
		List<ServerPlayer> alive() { List<ServerPlayer> o = new ArrayList<>(); for (UUID id : who) { ServerPlayer p = find(l, id); if (p != null && p.isAlive() && p.level() == l && p.position().distanceToSqr(c) < 60 * 60) o.add(p); } return o; }
		int size() { return Math.min(26, 6 + wave * 2 + (who.size() - 1) * 3); }
		void tick() {
			age++; List<ServerPlayer> ps = alive();
			if (age > 5) for (UUID id : List.copyOf(who)) if (ps.stream().noneMatch(p -> p.getUUID().equals(id))) { who.remove(id); ServerPlayer p = find(l, id); if (p != null) { bar.removePlayer(p); clean(p); } }
			if (ps.isEmpty()) { end(false); return; }
			for (ServerPlayer p : ps) if (p.position().subtract(c).horizontalDistance() > R + 2 || p.getY() < c.y - 4) p.teleportTo(c.x + 4, c.y, c.z + 4);
			heart(); mobs.removeIf(m -> { if (!Foes.gone(m)) return false; if (have[7] > 0 && m.isDeadOrDying()) boom(m.position()); return true; });
			bar.setProgress((float) Mth.clamp(hp / max, 0, 1));
			if (cards != null) { bar.setName(Component.literal("♥ 태엽 심장 · 카드를 고르세요 " + Math.max(0, deal / 20))); if (--deal <= 0) choose(l.getRandom().nextInt(3), null); return; }
			if (!fighting) { bar.setName(Component.literal("♥ 태엽 심장 · " + (wave + 1) + "번째 물결까지 " + (pause / 20 + 1))); if (--pause <= 0) { wave++; fighting = true; toSpawn = size(); title(ps, wave + "번째 물결", wave == TOP ? "마지막! 거대한 태엽병이 옵니다" : wave % 5 == 0 ? "커다란 적이 섞여 있습니다" : "심장을 지키세요"); Fx.sound(l, c, SoundEvents.BELL_BLOCK, 1.6F, .6F); if (wave % 5 == 0) big(); } return; }
			bar.setName(Component.literal("♥ 태엽 심장 " + (int) Math.ceil(hp / max * 100) + "%  ·  물결 " + wave + "/" + TOP + "  ·  남은 적 " + (mobs.size() + toSpawn)));
			if (toSpawn > 0 && age % Math.max(8, 22 - wave) == 0 && mobs.size() < 18) { toSpawn--; spawn(); }
			for (Mob m : mobs) walk(m, ps);
			if (!guns.isEmpty() && age % 16 == 0) for (Vec3 g : guns) { Mob t = mobs.stream().filter(m -> !Foes.gone(m)).min(Comparator.comparingDouble(m -> m.position().distanceToSqr(c))).orElse(null); if (t == null) break; Vec3 h = t.position().add(0, t.getBbHeight() * .6, 0); Vfx.beam(l, g, h, .3F, 0xFFC060, 7, Vfx.TAPER); Fx.burst(l, Fx.dust(0xFFC060, 1.4F), h, 6, .15, .06); Fx.sound(l, g, SoundEvents.AMETHYST_BLOCK_HIT, .7F, 1.6F); t.hurtServer(l, l.damageSources().magic(), 7 + wave * 3.5F); }
			if (hp <= 0) { Vfx.sun(l, c.add(0, 3, 0), 7, 0xFF5A4A, 24); CombatFxNet.shake(l, c, 50, 1.4F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.6F, .5F); end(false); return; }
			if (toSpawn <= 0 && mobs.isEmpty()) cleared(ps);
		}
		void heart() {
			double beat = 1 - hp / max; int step = (int) (26 - beat * 14);
			if (age % step == 0) { Vfx.sun(l, c.add(0, 3.5, 0), 3.4F, hp < max * .35 ? 0xFF4A4A : 0xFF9A6A, 10); Vfx.ring(l, c.add(0, .1, 0), 1.4F, 4.4F, .2F, .5F, hp < max * .35 ? 0xFF4A4A : 0xFFB070, 14, true); Fx.sound(l, c, SoundEvents.WARDEN_HEARTBEAT, 1, .9F); }
			if (age % 8 == 0) for (Vec3 g : guns) Fx.burst(l, Fx.dust(0xFFB060, 1.6F), g, 3, .18, .01);
		}
		void walk(Mob m, List<ServerPlayer> ps) {
			double d = m.position().subtract(c).horizontalDistance();
			if (d > R + 1.5 || m.getY() < c.y - 3 || m.getY() > c.y + 14) m.teleportTo(c.x + 12, c.y + .5, c.z);
			boolean run = m.entityTags().contains("ew_runner");
			if (run) { m.setTarget(null); if (age % 10 == 0 && d > 3.8) m.getNavigation().moveTo(c.x + (m.getX() - c.x) / d * 3, c.y, c.z + (m.getZ() - c.z) / d * 3, 1.15); }
			else if (m.getTarget() == null || !m.getTarget().isAlive()) m.setTarget(ps.get(l.getRandom().nextInt(ps.size())));
			if (d < 4.6 && age % 20 == Math.floorMod(m.getId(), 20)) { hp -= m.entityTags().contains("ew_big") ? 8 : 3; Vfx.beam(l, m.position().add(0, 1, 0), c.add(0, 2, 0), .25F, 0xFF5A4A, 6, 0); Fx.sound(l, c, SoundEvents.ANVIL_LAND, .5F, 1.5F); m.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true); }
		}
		void spawn() {
			int g = l.getRandom().nextInt(wave < 3 ? 2 : 4); double a = g * Math.PI / 2; Vec3 at = c.add(Math.cos(a) * (R - 2.5), .2, Math.sin(a) * (R - 2.5));
			MobDef d = l.getRandom().nextInt(3) == 0 || wave < 2 ? Foes.any(l) : ModMobs.HOSTILE.get(l.getRandom().nextInt(ModMobs.HOSTILE.size())); boolean run = l.getRandom().nextInt(5) < 3;
			Mob m = Foes.make(l, d, at, .32 * wave + .15 * (who.size() - 1), .1 * wave, 0, -.12 * have[5], null); if (m == null) return;
			if (run) { m.addTag("ew_runner"); m.setGlowingTag(true); } mobs.add(m); Vfx.circle(l, at.add(0, 1.8, 0), 1.8F, 0xB070FF, 14, true);
		}
		void big() { Mob m = Foes.make(l, ModMobs.TIME.get(0), c.add(R - 4, .2, 0), .5 * wave + 7 + 3 * (who.size() - 1), .15 * wave + .3, wave == TOP ? 1.6 : 1, -.25 - .1 * have[5], wave == TOP ? "심장을 노리는 자" : "큰 태엽병"); if (m != null) { m.addTag("ew_runner"); m.addTag("ew_big"); mobs.add(m); } }
		boolean chain;
		void boom(Vec3 at) { if (chain) return; chain = true; Vfx.ring(l, at.add(0, .2, 0), .4F, 4, .4F, .8F, 0xFF9A3A, 10, true); Fx.burst(l, Fx.dust(0xFF9A3A, 2F), at.add(0, 1, 0), 14, .5, .12); for (Mob m : mobs) if (!Foes.gone(m) && m.position().distanceToSqr(at) < 16) m.hurtServer(l, l.damageSources().magic(), (6 + wave * 4) * have[7]); chain = false; }
		void cleared(List<ServerPlayer> ps) {
			fighting = false; pause = 70; Fx.sound(l, c, SoundEvents.PLAYER_LEVELUP, 1.2F, 1.1F); Vfx.ring(l, c.add(0, .2, 0), 2, R, .8F, 1.4F, 0xFFD37A, 24, true);
			for (ServerPlayer p : ps) { p.heal(p.getMaxHealth() * .3F); DailyQuests.add(p, DailyQuests.Kind.HEART, -1, 1); best(p, wave); }
			if (wave >= TOP) { end(true); return; }
			List<Integer> pool = new ArrayList<>(); for (int i = 0; i < CARD.length; i++) if (!(i == 0 && guns.size() >= 4 || i == 1 && hp > max * .85 || i == 5 && have[5] >= 4)) pool.add(i);
			java.util.Collections.shuffle(pool, new java.util.Random(l.getRandom().nextLong())); cards = new int[]{pool.get(0), pool.get(1), pool.get(2)}; deal = 20 * 15;
			for (ServerPlayer p : ps) if (ServerPlayNetworking.canSend(p, TimeLife.Open.TYPE)) ServerPlayNetworking.send(p, new TimeLife.Open(TimeLife.CARDS, List.of(cards[0], cards[1], cards[2], wave), List.of()));
		}
		void choose(int i, ServerPlayer by) {
			if (cards == null || i < 0 || i > 2) return;
			int k = cards[i]; cards = null; have[k]++; List<ServerPlayer> ps = alive();
			switch (k) { case 0 -> { double a = Math.PI / 4 + guns.size() * Math.PI / 2; Vec3 g = c.add(Math.cos(a) * 7.5, 0, Math.sin(a) * 7.5); BlockPos b = BlockPos.containing(g); l.setBlock(b, TownStates.of("waxed_chiseled_copper"), 18); l.setBlock(b.above(), TownStates.of("waxed_lightning_rod"), 18); guns.add(g.add(0, 2.2, 0)); }
				case 1 -> hp = Math.min(max, hp + max * .4); case 4 -> { max += 35; hp += 35; } default -> { } }
			for (ServerPlayer p : ps) { cardsOn(p); if (k == 6) p.setHealth(p.getMaxHealth()); p.sendSystemMessage(Component.literal("♠ " + (by == null ? "" : by.getName().getString() + "님이 고른 ") + "카드: " + CARD[k] + " — " + TEXT[k]).withStyle(s -> s.withColor(TINT[k]))); if (ServerPlayNetworking.canSend(p, TimeLife.Open.TYPE)) ServerPlayNetworking.send(p, new TimeLife.Open(TimeLife.CARDS, List.of(), List.of())); }
			Fx.sound(l, c, SoundEvents.ENCHANTMENT_TABLE_USE, 1.2F, 1.2F);
		}
		void cardsOn(ServerPlayer p) { var op = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL; TimeLife.mod(p, Attributes.ATTACK_DAMAGE, "heart_card", .25 * have[2], op); TimeLife.mod(p, Attributes.MOVEMENT_SPEED, "heart_card", .15 * have[3], op); TimeLife.mod(p, Attributes.MAX_HEALTH, "heart_card", .2 * have[6], op); }
		void best(ServerPlayer p, int w) {
			if (w <= TimeLife.get(p, "heart")) return; TimeLife.set(p, "heart", w);
			ServerLevel ow = l.getServer().overworld(); List<Rank> r = new ArrayList<>(ow.getAttachedOrElse(RANKS, List.of())); r.removeIf(x -> x.id.equals(p.getStringUUID())); r.add(new Rank(p.getStringUUID(), p.getName().getString(), w)); r.sort(Comparator.comparingInt((Rank x) -> -x.wave)); ow.setAttached(RANKS, List.copyOf(r.subList(0, Math.min(30, r.size()))));
		}
		void pay(ServerPlayer p, boolean win) {
			int w = win ? wave : fighting ? wave - 1 : wave; if (w <= 0) return;
			int sh = (int) Math.round((w * 1.3 + (win ? 5 : 0)) * (1 + .3 * have[8])); List<ItemStack> get = new ArrayList<>(List.of(new ItemStack(TimeLife.shard(), sh), new ItemStack(ModItems.ENHANCE_STONE, 1 + w / 2)));
			if (win) { get.add(new ItemStack(ModItems.ELEMENT_ESSENCE, 2)); if (TimeLife.get(p, "heartWin") == 0) { TimeLife.set(p, "heartWin", 1); get.add(new ItemStack(ModItems.BLESS_STONE, 3)); } }
			TimeLife.reward(p, win ? "태엽 심장을 끝까지 지켰습니다!" : w + "번째 물결까지 막았습니다", TimeLife.xp(p, .035 * w + (win ? .2 : 0)), get.toArray(ItemStack[]::new));
			Achieve.grant(p, "time/heart"); if (win) Achieve.grant(p, "time/heart10");
		}
		void fallen(ServerPlayer p) { who.remove(p.getUUID()); bar.removePlayer(p); home(p); p.removeAllEffects(); p.setHealth(p.getMaxHealth()); pay(p, false); if (who.isEmpty()) end(false); }
		void end(boolean win) {
			if (over) return; over = true; for (Mob m : mobs) m.discard(); mobs.clear();
			for (ServerPlayer p : alive()) { title(List.of(p), win ? "지켜냈다!" : "심장이 멈췄다…", win ? "도시의 태엽이 다시 힘차게 돕니다" : "다시 도전할 수 있습니다"); home(p); pay(p, win); if (ServerPlayNetworking.canSend(p, TimeLife.Open.TYPE)) ServerPlayNetworking.send(p, new TimeLife.Open(TimeLife.CARDS, List.of(), List.of())); }
			bar.removeAllPlayers();
		}
	}

	/** 점검: 열 물결을 카드까지 고르며 끝까지, 심장이 멈추는 경우도 */
	static String trial(ServerLevel l, ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); Vec3 back = p.position(); tester = p;
		if (!start(p)) return " 심장시작";
		Game g = run(p);
		for (int w = 1; w <= TOP && !g.over; w++) {
			g.pause = 1; g.tick(); if (g.wave != w || !g.fighting) { bad.append(" 물결").append(w).append("≠").append(g.wave); break; }
			while (g.toSpawn > 0) { g.toSpawn--; g.spawn(); }
			for (Mob m : g.mobs) if (SafeSpawn.stuck(l, m)) { bad.append(" 끼임").append(w); break; }
			if (g.mobs.size() < 6) bad.append(" 적적음").append(w);
			for (Mob m : g.mobs) m.discard();
			g.tick(); if (w < TOP) { if (g.cards == null) { bad.append(" 카드없음").append(w); break; } g.choose(w % 3, p); }
		}
		if (!g.over || TimeLife.get(p, "heart") != TOP || TimeLife.count(p, TimeLife.shard()) < 18) bad.append(" 심장끝");
		for (int i = 0; i < SLOTS; i++) if (RUN[i] != null && RUN[i].over) RUN[i] = null;
		if (inRoom(p)) bad.append(" 안돌아옴");
		if (!start(p)) bad.append(" 다시시작"); else { Game h = run(p); h.pause = 1; h.tick(); h.hp = 0; h.tick(); if (!h.over || inRoom(p)) bad.append(" 심장멈춤"); }
		for (int i = 0; i < SLOTS; i++) if (RUN[i] != null && RUN[i].over) RUN[i] = null;
		tester = null; clean(p); p.teleportTo(back.x, back.y, back.z); p.getInventory().clearContent();
		return bad.toString();
	}
}
