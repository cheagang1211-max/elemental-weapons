package com.elementalweapons.trial;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Achieve;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.mob.MobDef;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.mob.SafeSpawn;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.world.sky.Chronos;

/**
 * 시련의 탑: 크로노스 대시계탑 1층의 돌에서 시작하는 30층 도전.
 *  · 층마다 2분 안에 적을 모두 처치하면 다음 층. 5층마다 방 모습과 적의 속성이 바뀌고 '수문장'이 나옴
 *  · 층마다 다른 '탑의 규칙'이 하나씩 걸림
 *  · 5층을 넘을 때마다 다음에는 그 위층부터 시작할 수 있음. 최고 층은 서버 순위에 남음
 *  · 쓰러져도 잃는 것 없이 시계탑으로 돌아옴. 한 번에 네 무리까지 동시에 도전
 */
public final class TrialTower {
	private TrialTower() {}

	public static final int TOP = 30, R = 17;
	private static final int TIME = 20 * 120, SLOTS = 4, Y = 150;
	private static final Identifier HP = ElementalWeaponsMod.id("tower_health"), ATK = ElementalWeaponsMod.id("tower_attack"), SCALE = ElementalWeaponsMod.id("tower_scale"), SPD = ElementalWeaponsMod.id("tower_speed"),
			LOW = ElementalWeaponsMod.id("tower_gravity");
	public static final String[] ZONE = {"이끼 낀 태엽실", "불타는 화덕", "얼어붙은 시계방", "뇌운의 탑", "그림자 서고", "시간의 꼭대기"};
	private static final Element[][] FOES = {{Element.GRASS, Element.WIND}, {Element.FIRE}, {Element.WATER}, {Element.ELECTRIC, Element.WIND}, {Element.DARK}, {null}};
	/** 층마다 하나씩 걸리는 규칙 */
	public enum Rule {
		NONE("고요", "특별한 규칙이 없음"), HASTE("빨라진 시간", "적이 훨씬 빠르게 움직임"), GLASS("유리 몸", "적의 체력이 절반, 공격력은 1.6배"), MOON("가벼운 중력", "모두 높이 뛰고 천천히 떨어짐"),
		SWARM("끝없는 무리", "작고 약한 적이 두 배로 몰려옴"), GIANT("거인의 시간", "적이 크고 튼튼하며 느림"), BLAST("마지막 불꽃", "적이 쓰러진 자리가 잠시 뒤 폭발"), DARK("어둠", "앞이 잘 보이지 않음"),
		RAIN("떨어지는 태엽", "머리 위로 톱니가 떨어짐");
		public final String ko, desc;
		Rule(String ko, String desc) { this.ko = ko; this.desc = desc; }
	}
	private static final Rule[] RULES = {Rule.NONE, Rule.GLASS, Rule.SWARM, Rule.MOON, Rule.GIANT, Rule.HASTE, Rule.BLAST, Rule.RAIN, Rule.SWARM, Rule.HASTE, Rule.RAIN, Rule.GIANT, Rule.GLASS, Rule.BLAST, Rule.MOON,
			Rule.SWARM, Rule.HASTE, Rule.RAIN, Rule.GLASS, Rule.GIANT, Rule.DARK, Rule.BLAST, Rule.HASTE, Rule.SWARM, Rule.RAIN, Rule.GLASS, Rule.DARK, Rule.BLAST, Rule.HASTE, Rule.RAIN};
	public static Rule rule(int floor) { return RULES[Math.max(0, Math.min(TOP, floor) - 1)]; }
	public static String zone(int floor) { return ZONE[Math.max(0, Math.min(TOP, floor) - 1) / 5]; }

	/** 이 사람의 최고 층 (화면에도 보냄) */
	public static final AttachmentType<Integer> BEST = AttachmentRegistry.<Integer>builder().persistent(Codec.INT).copyOnDeath().initializer(() -> 0)
			.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly()).buildAndRegister(ElementalWeaponsMod.id("tower_best"));
	public record Rank(String id, String name, int floor, long at) {
		static final Codec<Rank> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("id").forGetter(Rank::id), Codec.STRING.fieldOf("name").forGetter(Rank::name),
				Codec.INT.fieldOf("floor").forGetter(Rank::floor), Codec.LONG.fieldOf("at").forGetter(Rank::at)).apply(i, Rank::new));
	}
	private static final AttachmentType<List<Rank>> RANKS = AttachmentRegistry.<List<Rank>>builder().persistent(Rank.CODEC.listOf()).buildAndRegister(ElementalWeaponsMod.id("tower_ranks"));

	/** 서버 → 클라: 탑 창 열기 (순위 줄) */
	public record Open(int best, List<String> ranks) implements CustomPacketPayload {
		public static final Type<Open> TYPE = new Type<>(ElementalWeaponsMod.id("tower_open"));
		public static final StreamCodec<ByteBuf, Open> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Open::best, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(20)), Open::ranks, Open::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}
	/** 클라 → 서버: floor층부터 도전 */
	public record Start(int floor) implements CustomPacketPayload {
		public static final Type<Start> TYPE = new Type<>(ElementalWeaponsMod.id("tower_start"));
		public static final StreamCodec<ByteBuf, Start> CODEC = ByteBufCodecs.VAR_INT.map(Start::new, Start::floor);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	private static final Climb[] RUN = new Climb[SLOTS];
	private static BlockPos center(int slot) { return new BlockPos(30000, Y, 60000 + slot * 256); }

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(Open.TYPE, Open.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Start.TYPE, Start.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Start.TYPE, (s, ctx) -> { ServerPlayer p = ctx.player(); if (nearAltar(p)) start(p, s.floor()); });
		ServerLifecycleEvents.SERVER_STARTED.register(s -> java.util.Arrays.fill(RUN, null));
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			BlockPos b = hit.getBlockPos();
			if (!Chronos.done || Math.abs(b.getX() - Chronos.ALTAR.getX()) > 1 || Math.abs(b.getZ() - Chronos.ALTAR.getZ()) > 1 || Math.abs(b.getY() - Chronos.ALTAR.getY()) > 2) return InteractionResult.PASS;
			if (world.isClientSide() || !(player instanceof ServerPlayer p) || hand != net.minecraft.world.InteractionHand.MAIN_HAND || p.level() != p.level().getServer().overworld()) return InteractionResult.PASS;
			ServerPlayNetworking.send(p, new Open(best(p), ranks((ServerLevel) world)));
			return InteractionResult.SUCCESS;
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (int i = 0; i < SLOTS; i++) if (RUN[i] != null) {
				try { RUN[i].tick(); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[TOWER] 오류", t); RUN[i].end("탑이 흔들려 도전이 끝났습니다", false); }
				if (RUN[i].over) RUN[i] = null;
			}
			// 서버가 꺼졌다 켜져 탑 안에 남은 사람은 시계탑으로
			if (server.getTickCount() % 40 == 17) for (ServerPlayer p : server.overworld().players()) if (inRoom(p) && run(p) == null && !p.isCreative()) home(p);
		});
		// 탑에서 쓰러지면 죽는 대신 시계탑으로
		ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, amount) -> {
			if (!(e instanceof ServerPlayer p)) return true;
			Climb c = run(p);
			if (c == null || !inRoom(p)) return true;
			c.fallen(p);
			return false;
		});
	}

	public static boolean inRoom(ServerPlayer p) { return inRoom(p.position()); }
	public static boolean inRoom(Vec3 v) { return Math.abs(v.x - 30000) < 60 && v.z > 59900 && v.z < 60000 + SLOTS * 256; }
	private static boolean nearAltar(ServerPlayer p) { return p.level() == p.level().getServer().overworld() && p.position().distanceToSqr(Vec3.atCenterOf(Chronos.ALTAR)) < 9 * 9; }
	public static int best(ServerPlayer p) { return p.getAttachedOrElse(BEST, 0); }
	/** 시작할 수 있는 층인지: 1층, 또는 이미 넘은 5의 배수 바로 위층 */
	public static boolean canStart(int best, int floor) { return floor >= 1 && floor <= TOP && floor % 5 == 1 && floor <= best + 1; }
	private static Climb run(ServerPlayer p) { for (Climb c : RUN) if (c != null && c.who.contains(p.getUUID())) return c; return null; }

	private static List<String> ranks(ServerLevel l) {
		List<String> out = new ArrayList<>();
		for (Rank r : l.getServer().overworld().getAttachedOrElse(RANKS, List.of())) if (out.size() < 7) out.add(r.name + "|" + r.floor);
		return out;
	}
	private static void record(ServerPlayer p, int floor) {
		if (floor <= best(p)) return;
		p.setAttached(BEST, floor);
		ServerLevel ow = p.level().getServer().overworld();
		List<Rank> l = new ArrayList<>(ow.getAttachedOrElse(RANKS, List.of()));
		l.removeIf(r -> r.id.equals(p.getStringUUID()));
		l.add(new Rank(p.getStringUUID(), p.getName().getString(), floor, System.currentTimeMillis()));
		l.sort(Comparator.comparingInt((Rank r) -> -r.floor).thenComparingLong(Rank::at));
		ow.setAttached(RANKS, List.copyOf(l.subList(0, Math.min(50, l.size()))));
	}

	public static boolean start(ServerPlayer p, int floor) {
		if (run(p) != null) return false;
		if (!canStart(best(p), floor)) { p.sendOverlayMessage(Component.literal("아직 그 층부터는 시작할 수 없습니다").withStyle(ChatFormatting.RED)); return false; }
		int slot = -1;
		for (int i = 0; i < SLOTS && slot < 0; i++) if (RUN[i] == null) slot = i;
		if (slot < 0) { p.sendOverlayMessage(Component.literal("탑이 꽉 찼습니다. 잠시 뒤에 다시 오세요").withStyle(ChatFormatting.RED)); return false; }
		ServerLevel l = (ServerLevel) p.level();
		List<ServerPlayer> party = new ArrayList<>();
		for (ServerPlayer q : l.players()) if (q.isAlive() && !q.isSpectator() && q.distanceToSqr(p) < 8 * 8 && run(q) == null && (q == p || canStart(best(q), floor))) party.add(q);
		RUN[slot] = new Climb(l, slot, floor, party);
		return true;
	}

	private static void home(ServerPlayer p) {
		if (p.isPassenger()) p.stopRiding();
		p.removeEffect(MobEffects.DARKNESS); p.removeEffect(MobEffects.SLOW_FALLING); p.removeEffect(MobEffects.JUMP_BOOST);
		p.teleportTo(Chronos.ALTAR.getX() + .5, Chronos.ALTAR.getY() - 1, Chronos.ALTAR.getZ() + 6.5);
		p.setYRot(180); p.setYHeadRot(180); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance(); p.clearFire();
	}

	/** 물건을 주고 "이름 ×개수, …"를 돌려줌 */
	public static String give(ServerPlayer p, List<ItemStack> items) {
		StringBuilder s = new StringBuilder();
		for (ItemStack i : items) {
			s.append(s.isEmpty() ? "" : ", ").append(i.getHoverName().getString()).append(" ×").append(i.getCount());
			ItemStack c = i.copy(); p.getInventory().add(c); if (!c.isEmpty()) p.spawnAtLocation((ServerLevel) p.level(), c);
		}
		return s.toString();
	}

	// ---------------- 방 ----------------
	private static final String[][] LOOK = {   // 바닥 둘, 벽, 기둥, 빛
			{"moss_block", "mossy_stone_bricks", "mossy_stone_bricks", "waxed_weathered_copper", "verdant_froglight"},
			{"blackstone", "polished_blackstone_bricks", "nether_bricks", "waxed_copper_block", "shroomlight"},
			{"packed_ice", "snow_block", "prismarine_bricks", "blue_ice", "sea_lantern"},
			{"waxed_oxidized_cut_copper", "polished_deepslate", "deepslate_bricks", "waxed_oxidized_copper", "pearlescent_froglight"},
			{"deepslate_tiles", "polished_blackstone", "deepslate_tiles", "crying_obsidian", "soul_lantern"},
			{"smooth_quartz", "gold_block", "quartz_bricks", "gold_block", "ochre_froglight"}};
	private static BlockState b(String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(id)).defaultBlockState(); }

	/** 태엽 모양 방. 5층마다 다시 꾸밈 */
	private static void room(ServerLevel l, BlockPos c, int zone) {
		for (int x = c.getX() - R - 3 >> 4; x <= c.getX() + R + 3 >> 4; x++) for (int z = c.getZ() - R - 3 >> 4; z <= c.getZ() + R + 3 >> 4; z++) l.getChunk(x, z);
		String[] k = LOOK[zone];
		BlockState f1 = b(k[0]), f2 = b(k[1]), wall = b(k[2]), post = b(k[3]), light = b(k[4]), air = b("air"), roof = b("barrier");
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		int teeth = 8 + zone * 2;
		for (int x = -R - 2; x <= R + 2; x++) for (int z = -R - 2; z <= R + 2; z++) {
			double d = Math.hypot(x, z), a = Math.atan2(z, x);
			if (d > R + 2) continue;
			boolean ring = d > 11 && d < 12.6 + (Math.cos(a * teeth) > 0 ? 1.6 : 0) || d > 4.2 && d < 5.6 || d < 11 && d > 5.6 && Math.abs(Math.sin(a * 3)) * d < 0.9;
			boolean lamp = d > 14.4 && d < 15.6 && Math.abs(Math.sin(a * 6)) * d < 0.6 || d < 0.5;
			boolean pillar = d > R - .8 && Math.abs(Math.sin(a * 6)) * d < 1.2;
			for (int y = -2; y <= 13; y++) {
				BlockState s = y < 0 ? wall : y == 0 ? lamp ? light : ring ? f2 : f1 : y == 13 ? roof : d > R - .8 ? pillar ? y == 6 ? light : post : y > 9 ? air : y == 5 || y == 6 ? air : wall : air;
				if (y > 0 && d > R + .6 && s.isAir()) s = roof;   // 창 바깥은 보이지 않는 벽
				p.set(c.getX() + x, c.getY() + y, c.getZ() + z);
				if (l.getBlockState(p) != s) l.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			}
		}
	}

	// ---------------- 한 번의 도전 ----------------
	private static final class Climb {
		final ServerLevel l; final int slot, from; final BlockPos block; final Vec3 c; final Set<UUID> who = new HashSet<>();
		final List<LivingEntity> mobs = new ArrayList<>(); final List<double[]> blasts = new ArrayList<>();
		final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.literal("시련의 탑"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
		int floor, age, pause = 60; boolean over, fighting;

		Climb(ServerLevel l, int slot, int floor, List<ServerPlayer> party) {
			this.l = l; this.slot = slot; this.floor = from = floor; block = center(slot); c = Vec3.atBottomCenterOf(block).add(0, 1, 0);
			room(l, block, (floor - 1) / 5);
			for (ServerPlayer p : party) { who.add(p.getUUID()); enter(p); }
			title(party);
		}
		void enter(ServerPlayer p) {
			if (p.isPassenger()) p.stopRiding();
			p.teleportTo(c.x, c.y, c.z + 10); p.setYRot(180); p.setYHeadRot(180); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance();
			bar.addPlayer(p);
		}
		void title(List<ServerPlayer> ps) {
			Rule r = rule(floor);
			for (ServerPlayer p : ps) {
				p.connection.send(new ClientboundSetTitlesAnimationPacket(6, 44, 10));
				p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(zone(floor) + (r == Rule.NONE ? "" : " · " + r.ko + ": " + r.desc)).withStyle(ChatFormatting.GRAY)));
				p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(floor + "층" + (floor % 5 == 0 ? " — 수문장" : "")).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
			}
			Fx.sound(l, c, SoundEvents.BELL_BLOCK, 1.4F, 0.7F);
		}
		List<ServerPlayer> alive() {
			List<ServerPlayer> out = new ArrayList<>();
			for (UUID id : who) { ServerPlayer p = l.getServer().getPlayerList().getPlayer(id); if (p != null && p.isAlive() && p.level() == l && p.position().distanceToSqr(c) < 40 * 40) out.add(p); }
			return out;
		}
		void tick() {
			age++;
			List<ServerPlayer> ps = alive();
			// 귀환하거나 나간 사람은 빠짐
			if (age > 5) for (UUID id : List.copyOf(who)) if (ps.stream().noneMatch(p -> p.getUUID().equals(id))) { who.remove(id); ServerPlayer p = l.getServer().getPlayerList().getPlayer(id); if (p != null) bar.removePlayer(p); }
			if (ps.isEmpty()) { end(null, false); return; }
			for (ServerPlayer p : ps) if (p.position().subtract(c).multiply(1, 0, 1).length() > R + 1 || p.getY() < c.y - 4) p.teleportTo(c.x, c.y, c.z);
			hazards(ps);
			if (!fighting) {
				bar.setName(Component.literal("⌛ 시련의 탑 " + floor + "층 · 준비")); bar.setProgress(Math.max(0, Math.min(1, pause / 60F)));
				if (--pause <= 0) { spawn(ps); fighting = true; age = 0; }
				return;
			}
			for (LivingEntity m : mobs) if ((m.isDeadOrDying() || m.isRemoved()) && rule(floor) == Rule.BLAST) blasts.add(new double[]{m.getX(), m.getY(), m.getZ(), 25});
			mobs.removeIf(m -> m.isDeadOrDying() || m.isRemoved());
			for (LivingEntity m : mobs) {
				if (m.position().subtract(c).multiply(1, 0, 1).length() > R || m.getY() < c.y - 3 || m.getY() > c.y + 11) m.teleportTo(c.x, c.y + 1, c.z);
				if (m instanceof Mob b && (b.getTarget() == null || !b.getTarget().isAlive())) b.setTarget(ps.get(l.getRandom().nextInt(ps.size())));
			}
			int left = TIME - age;
			bar.setName(Component.literal("⌛ 시련의 탑 " + floor + "층 · 남은 적 " + mobs.size() + " · " + left / 1200 + ":" + String.format("%02d", Math.max(0, left) / 20 % 60)));
			bar.setProgress(Math.max(0, left / (float) TIME));
			if (mobs.isEmpty()) { cleared(ps); return; }
			if (left <= 0) end("시간이 다 되었습니다", false);
		}
		void hazards(List<ServerPlayer> ps) {
			Rule r = rule(floor);
			if (age % 20 == 0) for (ServerPlayer p : ps) {
				if (r == Rule.MOON) { p.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 30, 3, true, false, true)); p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false, true)); }
				if (r == Rule.DARK) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, true, false, true));
			}
			if (r == Rule.RAIN && fighting && age % 30 == 0) for (ServerPlayer p : ps) blasts.add(new double[]{p.getX() + l.getRandom().nextGaussian(), c.y, p.getZ() + l.getRandom().nextGaussian(), 28});
			blasts.removeIf(b -> {
				Vec3 at = new Vec3(b[0], c.y + .1, b[2]);
				if (b[3] % 4 == 0) Fx.ring(l, com.elementalweapons.boss.BossFx.WARN_RED, at, 2.4, 22, b[3] * .2);
				if (r == Rule.RAIN && b[3] < 10) Fx.burst(l, Fx.dust(0xE8A050, 1.8F), at.add(0, b[3] * 1.1, 0), 5, .3, 0);
				if (--b[3] > 0) return false;
				Fx.burst(l, Fx.dust(0xFFB860, 2F), at.add(0, .4, 0), 26, 1, .1); Fx.sound(l, at, r == Rule.RAIN ? SoundEvents.ANVIL_LAND : SoundEvents.GENERIC_EXPLODE.value(), .6F, 1.4F);
				for (ServerPlayer p : ps) if (p.position().subtract(at).multiply(1, 0, 1).length() < 2.6 && Math.abs(p.getY() - at.y) < 2.5) p.hurtServer(l, l.damageSources().magic(), 5 + floor * .25F);
				return true;
			});
		}
		void spawn(List<ServerPlayer> ps) {
			Rule r = rule(floor); int zone = (floor - 1) / 5, extra = ps.size() - 1;
			List<MobDef> pool = new ArrayList<>();
			for (Element e : FOES[zone]) for (MobDef d : e == null ? ModMobs.TIME : ModMobs.HOSTILE) if (e == null || d.element() == e) pool.add(d);
			int n = 4 + floor / 6 + extra * 2; if (r == Rule.SWARM) n *= 2; if (r == Rule.GIANT) n = Math.max(2, n / 2);
			double hp = .22 * floor + .3 * extra, atk = .06 * floor, scale = 0, spd = 0;
			switch (r) { case GLASS -> { hp = hp * .5 - .5; atk = atk * 1.6 + .6; } case SWARM -> { hp = hp * .55 - .3; scale = -.3; } case GIANT -> { hp = hp * 1.8 + 1; scale = .6; spd = -.2; } case HASTE -> spd = .5; default -> { } }
			n = Math.min(16, n);
			for (int i = 0; i < n; i++) { double a = Math.PI * 2 * i / n + floor; add(pool.get(l.getRandom().nextInt(pool.size())), c.add(Math.cos(a) * 9, .5, Math.sin(a) * 9 - 2), hp, atk, scale, spd, null); }
			if (floor % 5 == 0) for (int i = 0; i < (floor == TOP ? pool.size() : 1); i++) {
				MobDef d = floor == TOP ? pool.get(i) : pool.get(l.getRandom().nextInt(pool.size()));
				add(d, c.add((i - (floor == TOP ? 1 : 0)) * 4, .5, -6), hp * 2 + 5 + floor * .15, atk * 1.2 + .3, floor == TOP ? 1.2 : .9, 0, floor == TOP ? "탑의 주인 · " + d.ko() : "수문장 · " + d.ko());
			}
			Fx.sound(l, c, SoundEvents.EVOKER_PREPARE_SUMMON, 1F, .8F);
		}
		void add(MobDef d, Vec3 at, double hp, double atk, double scale, double spd, String name) {
			if (!(ModMobs.MOBS.get(d.id()).create(l, EntitySpawnReason.MOB_SUMMONED) instanceof LivingEntity m)) return;
			m.snapTo(at.x, at.y, at.z, 0, 0);
			mod(m, Attributes.MAX_HEALTH, HP, hp); mod(m, Attributes.ATTACK_DAMAGE, ATK, atk); mod(m, Attributes.SCALE, SCALE, scale); mod(m, Attributes.MOVEMENT_SPEED, SPD, spd);
			m.refreshDimensions(); SafeSpawn.place(l, m, at, 5); m.setHealth(m.getMaxHealth());
			if (m instanceof Mob b) b.setPersistenceRequired();
			if (name != null) { m.setCustomName(Component.literal(name).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)); m.setCustomNameVisible(true); m.setGlowingTag(true); }
			l.addFreshEntity(m); mobs.add(m);
			Fx.burst(l, Fx.dust(0xFFD37A, 1.4F), m.position().add(0, 1, 0), 18, .5, .05);
		}
		static void mod(LivingEntity m, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, Identifier id, double v) {
			var i = m.getAttribute(a); if (i != null && v != 0) i.addOrUpdateTransientModifier(new AttributeModifier(id, v, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		}
		void cleared(List<ServerPlayer> ps) {
			for (ServerPlayer p : ps) {
				boolean first = floor > best(p);
				List<ItemStack> get = new ArrayList<>();
				var shard = com.elementalweapons.world.ModBlocks.item("time_shard");
				if (first) get.add(new ItemStack(shard, 1 + floor / 6)); else if (floor % 5 == 0) get.add(new ItemStack(shard, 1 + floor / 10));
				if (floor % 5 == 0) {
					get.add(new ItemStack(ModItems.ENHANCE_STONE, first ? 4 + floor / 5 : 2));
					if (first) { get.add(new ItemStack(ModItems.BLESS_STONE, 1 + floor / 10)); get.add(new ItemStack(ModItems.ELEMENT_ESSENCE, 1 + floor / 10)); } else get.add(new ItemStack(ModItems.ELEMENT_ESSENCE, floor >= 20 ? 2 : 1));
				}
				if (first && floor == TOP) get.add(new ItemStack(com.elementalweapons.item.Trinkets.WATCH));
				long xp = Math.round((first ? 220 : 90) * Math.pow(floor, 1.15));
				ModGrowth.addXp(p, xp); record(p, floor); DailyQuests.add(p, DailyQuests.Kind.TOWER, -1, 1);
				p.sendSystemMessage(Component.literal("⌛ " + floor + "층 돌파! " + (get.isEmpty() ? "" : give(p, get) + ", ") + "경험치 +" + xp).withStyle(ChatFormatting.GOLD));
				p.heal(p.getMaxHealth() * .4F);
				Achieve.grant(p, "time/tower"); if (floor >= 10) Achieve.grant(p, "time/tower10"); if (floor >= 20) Achieve.grant(p, "time/tower20"); if (floor >= TOP) Achieve.grant(p, "time/tower30");
			}
			blasts.clear();
			Fx.burst(l, Fx.dust(0xFFD37A, 2F), c.add(0, 1, 0), 80, 3, .15); Fx.sound(l, c, SoundEvents.PLAYER_LEVELUP, 1F, 1.2F);
			if (floor >= TOP) {
				for (ServerPlayer o : l.getServer().getPlayerList().getPlayers()) o.sendSystemMessage(Component.literal("⌛ " + String.join(", ", ps.stream().map(p -> p.getName().getString()).toList()) + "님이 시련의 탑 꼭대기에 올랐습니다!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
				Fx.sound(l, c, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1F, 1F);
				end("탑을 정복했습니다!", true); return;
			}
			int was = (floor - 1) / 5; floor++;
			if ((floor - 1) / 5 != was) { room(l, block, (floor - 1) / 5); for (ServerPlayer p : ps) p.teleportTo(c.x, c.y, c.z + 10); }
			fighting = false; pause = 60; age = 6; title(ps);
		}
		void fallen(ServerPlayer p) {
			who.remove(p.getUUID()); bar.removePlayer(p);
			p.setHealth(p.getMaxHealth()); p.removeAllEffects(); home(p);
			p.sendSystemMessage(Component.literal("⌛ " + floor + "층에서 쓰러져 시계탑으로 돌아왔습니다 (최고 " + best(p) + "층)").withStyle(ChatFormatting.RED));
			if (who.isEmpty()) end(null, false);
		}
		void end(String why, boolean win) {
			if (over) return; over = true;
			for (LivingEntity m : mobs) m.discard(); mobs.clear();
			for (ServerPlayer p : alive()) { if (why != null) p.sendSystemMessage(Component.literal("⌛ " + why + " (최고 " + best(p) + "층)").withStyle(win ? ChatFormatting.GOLD : ChatFormatting.RED)); home(p); }
			bar.removeAllPlayers();
		}
	}

	// ---------------- 점검 ----------------
	/** 자동 점검용: 지금 층의 적을 모두 없애고 다음 층까지 진행. 30층까지 문제 없으면 빈 글 */
	public static String trial(ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); ServerLevel l = (ServerLevel) p.level();
		int keep = best(p); p.setAttached(BEST, 0);
		if (canStart(0, 6) || canStart(4, 6) || !canStart(5, 6) || canStart(30, 31) || canStart(30, 2)) bad.append(" 시작층");
		if (!start(p, 1)) return bad + " 시작안됨";
		Climb c = run(p);
		for (int f = 1; f <= TOP && !c.over; f++) {
			if (c.floor != f) { bad.append(" 층").append(f).append("≠").append(c.floor); break; }
			c.pause = 1; c.tick();
			if (c.mobs.isEmpty()) { bad.append(" 적없음").append(f); break; }
			for (LivingEntity m : c.mobs) if (SafeSpawn.stuck(l, m)) bad.append(" 끼임").append(f);
			for (LivingEntity m : List.copyOf(c.mobs)) m.discard();
			c.tick();
			if (best(p) != f) { bad.append(" 기록").append(f); break; }
		}
		if (!c.over) { bad.append(" 안끝남"); c.end(null, false); }
		for (int i = 0; i < SLOTS; i++) if (RUN[i] != null && RUN[i].over) RUN[i] = null;
		if (inRoom(p)) bad.append(" 안돌아옴");
		p.getInventory().clearContent();
		if (!start(p, 26)) bad.append(" 26층시작");
		else { Climb d = run(p); d.pause = 1; d.tick(); p.setHealth(1); if (ServerLivingEntityEvents.ALLOW_DEATH.invoker().allowDeath(p, l.damageSources().generic(), 99)) bad.append(" 죽음"); if (inRoom(p) || run(p) != null || !d.over) bad.append(" 쓰러짐"); }
		for (int i = 0; i < SLOTS; i++) if (RUN[i] != null && RUN[i].over) RUN[i] = null;
		if (ranks(l).isEmpty()) bad.append(" 순위");
		p.setAttached(BEST, keep); p.getInventory().clearContent(); p.setHealth(p.getMaxHealth());
		return bad.toString();
	}
}
