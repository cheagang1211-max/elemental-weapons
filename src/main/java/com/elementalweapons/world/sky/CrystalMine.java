package com.elementalweapons.world.sky;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.world.ModBlocks;

/**
 * 원소 결정 광산 — 속성 결정을 대량으로 캐는 던전.
 *  천공성 1층의 '결정 광산 입구'를 지나면 세계 먼 곳의 거대한 수정 동굴로 이동.
 *  동굴은 7구역(속성별)으로 나뉘고, 구역마다 그 속성 결정 원석이 빽빽이 박혀 있음.
 *  - 던전 안에서 원석을 캐면 결정이 추가로 2~4개 더 나옴
 *  - 캔 원석은 5분마다 다시 자라남
 *  - 구역마다 그 속성의 광산 수호 몹이 나오고, 잡으면 결정을 떨굼
 *  - 가운데 귀환 마법진에 서 있으면 천공성으로 돌아감
 */
public final class CrystalMine {
	private CrystalMine() {}

	public static final BlockPos C = new BlockPos(-30000, 100, 30000);
	public static final int R = 46, H = 22, HUB = 9;
	/** 천공성 1층 입구 (보스 관문·제작소 사이 남쪽) */
	public static final BlockPos ENTRY = new BlockPos(0, Capital.FY[0] + 1, 24);
	private static final int VERSION = 1;
	private static final String TAG = "ew_mine";

	public static final AttachmentType<Integer> BUILT = AttachmentRegistry.<Integer>builder()
			.persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("crystal_mine_built"));
	public static final AttachmentType<Integer> GATE_BUILT = AttachmentRegistry.<Integer>builder()
			.persistent(com.mojang.serialization.Codec.INT).buildAndRegister(ElementalWeaponsMod.id("crystal_mine_gate"));

	static final String[] ORE = {"storm_ore", "ember_ore", "tide_ore", "bloom_ore", "gale_ore", "umbral_ore", "radiant_ore"};
	static final String[] CRYSTAL = {"storm_crystal", "ember_crystal", "tide_crystal", "bloom_crystal", "gale_crystal", "umbral_crystal", "radiant_crystal"};
	static final String[] MOB = {"spark_wisp", "magma_brute", "tide_spirit", "thorn_beast", "gale_hawk", "shadow_stalker", "light_sentinel"};
	static final String[] NAME = {"뇌전", "불꽃", "조류", "개화", "질풍", "그림자", "광휘"};
	static final int[] COLOR = {0xFFE25A, 0xFF6A2A, 0x3AA8FF, 0x6BE36B, 0xBFF4FF, 0x9A55FF, 0xFFF4B0};
	static final String[] LIGHT = {"ochre_froglight", "shroomlight", "sea_lantern", "verdant_froglight", "sea_lantern", "pearlescent_froglight", "glowstone"};
	static final String[] STONE = {"deepslate_tiles", "blackstone", "dark_prismarine", "moss_block", "calcite", "obsidian", "smooth_quartz"};

	/** 원석 자리 (지을 때와 똑같이 다시 계산 → 다시 자라게 할 때 씀) */
	private static final List<long[]> ORES = new ArrayList<>();   // {packed pos, sector}
	private static final Map<UUID, Integer> WAIT = new HashMap<>();
	private static final Map<UUID, Long> LAST_IN = new HashMap<>();
	private static final Map<UUID, Integer> STAND = new HashMap<>();

	private static BlockState mc(String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("minecraft", id)).defaultBlockState(); }
	private static BlockState mod(String id) { return BuiltInRegistries.BLOCK.getValue(ElementalWeaponsMod.id(id)).defaultBlockState(); }
	private static Item crystal(int s) { return ModBlocks.item(CRYSTAL[s]); }
	private static void set(ServerLevel l, BlockPos p, BlockState s) { l.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }

	public static boolean inside(ServerLevel l, Vec3 p) {
		return l == l.getServer().overworld() && Math.abs(p.x - C.getX()) < R + 4 && Math.abs(p.z - C.getZ()) < R + 4 && p.y > C.getY() - 8 && p.y < C.getY() + H + 6;
	}

	/** 동굴 안 위치의 구역 (0..6), 가운데 광장은 -1 */
	public static int sector(double x, double z) {
		double dx = x - C.getX() - 0.5, dz = z - C.getZ() - 0.5;
		if (dx * dx + dz * dz < (HUB + 2) * (HUB + 2)) return -1;
		double a = Math.atan2(dz, dx) + Math.PI;   // 0..2π
		return Math.min(6, (int) (a / (Math.PI * 2 / 7)));
	}

	private static double sectorMid(int s) { return (s + 0.5) * Math.PI * 2 / 7 - Math.PI; }

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(CrystalMine::tick);
		// 처음 한 번 짓는 데 몇 초 걸리므로 서버가 켜질 때 미리 지어 둠 (게임 중 멈춤 방지)
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			try { if (ModSky.active(server.overworld())) ensureBuilt(server.overworld()); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[광산] 짓기 오류", ex); }
		});
		// 던전 안: 결정 원석만 캘 수 있고, 캐면 결정이 더 나옴
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) -> {
			if (!(level instanceof ServerLevel sl) || player.isCreative() || !inside(sl, Vec3.atCenterOf(pos))) return true;
			if (oreSector(state) >= 0) return true;
			player.sendOverlayMessage(Component.literal("광산의 벽은 단단해서 캘 수 없습니다 — 결정 원석만 캘 수 있어요").withStyle(ChatFormatting.GRAY));
			return false;
		});
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, be) -> {
			if (!(level instanceof ServerLevel sl) || !inside(sl, Vec3.atCenterOf(pos))) return;
			int s = oreSector(state);
			if (s < 0 || player.isCreative()) return;
			int n = 2 + sl.getRandom().nextInt(3);
			drop(sl, Vec3.atCenterOf(pos), new ItemStack(crystal(s), n));
			Fx.burst(sl, Fx.dust(COLOR[s], 1.2F), Vec3.atCenterOf(pos), 12, 0.4, 0.05);
		});
		// 광산 몹: 결정 + 원소 가루
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> {
			if (!(e.level() instanceof ServerLevel sl) || !e.entityTags().contains(TAG)) return;
			int s = -1;
			for (String t : e.entityTags()) if (t.startsWith(TAG + "_")) s = Integer.parseInt(t.substring(TAG.length() + 1));
			if (s < 0) return;
			drop(sl, e.position().add(0, 0.5, 0), new ItemStack(crystal(s), 2 + sl.getRandom().nextInt(4)));
			if (sl.getRandom().nextFloat() < 0.5F) drop(sl, e.position().add(0, 0.5, 0), new ItemStack(ModBlocks.item("element_dust"), 2 + sl.getRandom().nextInt(4)));
		});
	}

	private static void drop(ServerLevel l, Vec3 at, ItemStack st) {
		ItemEntity it = new ItemEntity(l, at.x, at.y, at.z, st);
		it.setDefaultPickUpDelay();
		l.addFreshEntity(it);
	}

	private static int oreSector(BlockState st) {
		for (int i = 0; i < 7; i++) if (st.is(mod(ORE[i]).getBlock())) return i;
		return -1;
	}

	// ------------------------------------------------------------------ 매 틱
	private static void tick(MinecraftServer server) {
		ServerLevel ow = server.overworld();
		if (!ModSky.active(ow)) return;
		int t = server.getTickCount();
		try {
			if (t % 40 == 23) {
				Integer g = ow.getAttached(GATE_BUILT);
				if ((g == null || g < VERSION) && ow.isLoaded(ENTRY) && ow.isLoaded(ENTRY.offset(6, 0, 4)) && ow.isLoaded(ENTRY.offset(-6, 0, -4))) {
					buildGate(ow); ow.setAttached(GATE_BUILT, VERSION);
					ElementalWeaponsMod.LOGGER.info("[광산] 천공성에 결정 광산 입구를 지었습니다");
				}
			}
			if (t % 100 == 41) BossGate.label(server, ow, ENTRY.offset(0, 9, 0), "ew_label_mine", "⛏ 원소 결정 광산", "#7FE6FF", "고리 안으로 걸어 들어가세요");
			if (t % 4 == 1) gateFx(ow, t);
			for (ServerPlayer p : ow.players()) handle(ow, p, t);
			if (t % 6000 == 77 && !ORES.isEmpty()) regrow(ow);
		} catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[광산] 오류", ex); }
	}

	private static void handle(ServerLevel ow, ServerPlayer p, int t) {
		UUID id = p.getUUID();
		Vec3 pos = p.position();
		// 입구 고리 통과 → 광산
		if (Math.abs(pos.x - ENTRY.getX() - 0.5) < 3.2 && Math.abs(pos.z - ENTRY.getZ() - 0.5) < 0.9 && pos.y >= ENTRY.getY() - 0.5 && pos.y < ENTRY.getY() + 6) {
			if (WAIT.getOrDefault(id, 0) > t) return;
			WAIT.put(id, t + 60);
			enter(ow, p);
			return;
		}
		if (!inside(ow, pos)) return;
		LAST_IN.put(id, (long) t);
		// 가운데 귀환 마법진 위 1초
		double dx = pos.x - C.getX() - 0.5, dz = pos.z - C.getZ() - 0.5;
		if (dx * dx + dz * dz < 1.6 * 1.6 && Math.abs(pos.y - C.getY() - 1) < 1.5) {
			int st = STAND.merge(id, 1, Integer::sum);
			if (st == 1) p.sendOverlayMessage(Component.literal("천공성으로 돌아갑니다...").withStyle(ChatFormatting.AQUA));
			if (st >= 20) {
				STAND.remove(id);
				Vec3 back = Vec3.atBottomCenterOf(ENTRY).add(0, 0, 4);
				Fx.burst(ow, com.elementalweapons.fx.P.PORTAL, pos.add(0, 1, 0), 30, 0.5, 0.3);
				p.teleportTo(ow, back.x, back.y, back.z, java.util.Set.of(), 0, 0, true);
				WAIT.put(id, t + 60);
				Fx.sound(ow, back, SoundEvents.ENDERMAN_TELEPORT, 1F, 1.2F);
			}
			return;
		}
		STAND.remove(id);
		// 광산 수호 몹
		if (t % 40 == (id.hashCode() & 31)) spawnNear(ow, p);
		// 구역 안내
		int s = sector(pos.x, pos.z);
		if (s >= 0 && t % 60 == 0) p.sendOverlayMessage(Component.literal("⛏ " + NAME[s] + " 광맥").withColor(COLOR[s]));
	}

	public static final Vec3 ARRIVE = Vec3.atBottomCenterOf(C).add(0, 1, HUB - 3);

	private static void enter(ServerLevel ow, ServerPlayer p) {
		ensureBuilt(ow);
		Vec3 at = ARRIVE;
		Fx.burst(ow, com.elementalweapons.fx.P.PORTAL, p.position().add(0, 1, 0), 40, 0.6, 0.4);
		p.teleportTo(ow, at.x, at.y, at.z, java.util.Set.of(), 180, 0, true);
		Fx.sound(ow, at, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F, 0.8F);
		p.sendSystemMessage(Component.literal("⛏ 원소 결정 광산에 들어왔습니다. ").withStyle(ChatFormatting.AQUA)
				.append(Component.literal("구역마다 다른 결정이 납니다 · 원석은 5분마다 다시 자람 · 가운데 마법진에 서면 귀환").withStyle(ChatFormatting.GRAY)));
		com.elementalweapons.growth.Achieve.grant(p, "explore/mine");
	}

	private static void spawnNear(ServerLevel l, ServerPlayer p) {
		int s = sector(p.getX(), p.getZ());
		if (s < 0) return;
		List<Mob> near = l.getEntitiesOfClass(Mob.class, new AABB(p.blockPosition()).inflate(26), m -> m.entityTags().contains(TAG));
		if (near.size() >= 5) return;
		if (l.getEntitiesOfClass(Mob.class, new AABB(C).inflate(R + 4, H, R + 4), m -> m.entityTags().contains(TAG)).size() >= 28) return;
		RandomSource r = l.getRandom();
		for (int tries = 0; tries < 8; tries++) {
			double a = r.nextDouble() * Math.PI * 2, d = 8 + r.nextDouble() * 6;
			double x = p.getX() + Math.cos(a) * d, z = p.getZ() + Math.sin(a) * d;
			if (sector(x, z) != s) continue;
			double rr = Math.hypot(x - C.getX(), z - C.getZ());
			if (rr > R - 6) continue;
			BlockPos bp = BlockPos.containing(x, C.getY() + 1, z);
			if (!l.getBlockState(bp).isAir() || !l.getBlockState(bp.above()).isAir()) continue;
			EntityType<?> type = ModMobs.sameElement(MOB[s], r);
			if (type == null || !(type.create(l, EntitySpawnReason.MOB_SUMMONED) instanceof Mob m)) return;
			m.snapTo(x, bp.getY(), z, r.nextFloat() * 360, 0);
			if (!com.elementalweapons.mob.SafeSpawn.place(l, m, m.position(), 3)) continue;   // 벽·천장에 끼지 않게
			int lv = com.elementalweapons.growth.ModGrowth.get(p).level();
			var hp = m.getAttribute(Attributes.MAX_HEALTH);
			if (hp != null) hp.addOrUpdateTransientModifier(new AttributeModifier(ElementalWeaponsMod.id("mine_hp"), 0.04 * lv, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			var atk = m.getAttribute(Attributes.ATTACK_DAMAGE);
			if (atk != null) atk.addOrUpdateTransientModifier(new AttributeModifier(ElementalWeaponsMod.id("mine_atk"), 0.02 * lv, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			m.setHealth(m.getMaxHealth());
			m.addTag(TAG); m.addTag(TAG + "_" + s);
			m.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
			m.setPersistenceRequired();
			m.setTarget(p);
			l.addFreshEntity(m);
			Fx.burst(l, Fx.dust(COLOR[s], 1.4F), m.position().add(0, 1, 0), 20, 0.5, 0.05);
			return;
		}
	}

	// ------------------------------------------------------------------ 짓기
	private static void ensureBuilt(ServerLevel l) {
		Integer v = l.getAttached(BUILT);
		if (v != null && v >= VERSION) { if (ORES.isEmpty()) layout(l.getSeed(), null); return; }
		build(l);
		l.setAttached(BUILT, VERSION);
	}

	private static void build(ServerLevel l) {
		long t0 = System.currentTimeMillis();
		for (int cx = (C.getX() - R - 6) >> 4; cx <= (C.getX() + R + 6) >> 4; cx++)
			for (int cz = (C.getZ() - R - 6) >> 4; cz <= (C.getZ() + R + 6) >> 4; cz++) l.getChunk(cx, cz);
		BlockState air = mc("air"), shell = mc("deepslate"), shell2 = mc("tuff"), floor = mc("polished_deepslate"), light = mc("light");
		for (int x = -R - 3; x <= R + 3; x++)
			for (int z = -R - 3; z <= R + 3; z++) {
				double r = Math.sqrt(x * x + z * z);
				if (r > R + 3) continue;
				int s = sector(C.getX() + x + 0.5, C.getZ() + z + 0.5);
				BlockState fl = s < 0 ? (((x + z) & 1) == 0 ? mc("polished_deepslate") : mc("deepslate_tiles")) : (h(x, z) % 5 == 0 ? mc(STONE[s]) : floor);
				// 돔 모양 천장 높이
				int ceil = r > R ? -1 : (int) Math.round(H * Math.sqrt(Math.max(0, 1 - (r / R) * (r / R))) * 0.6 + H * 0.4 * (1 - r / (R + 1)) + 4);
				for (int y = -4; y <= H + 6; y++) {
					BlockPos p = C.offset(x, y, z);
					BlockState st;
					if (r > R) st = y % 3 == 0 ? shell2 : shell;
					else if (y < 0) st = shell;
					else if (y == 0) st = fl;
					else if (y > ceil) st = (y == ceil + 1 && s >= 0 && h(x * 7, z * 3) % 13 == 0) ? mc(LIGHT[s]) : shell;
					else st = air;
					set(l, p, st);
				}
				// 보이지 않는 빛
				if (r <= R && (x % 6 == 0) && (z % 6 == 0)) set(l, C.offset(x, 3, z), light);
			}
		// 가운데 광장: 단 + 귀환 마법진 + 일곱 빛 기둥
		for (int x = -HUB; x <= HUB; x++) for (int z = -HUB; z <= HUB; z++) {
			double r = Math.sqrt(x * x + z * z);
			if (r > HUB + 0.5) continue;
			set(l, C.offset(x, 0, z), r > HUB - 1 ? mc("chiseled_deepslate") : r < 2 ? mc("crying_obsidian") : ((x + z) & 1) == 0 ? mc("calcite") : mc("smooth_quartz"));
		}
		set(l, C, mc("beacon"));
		set(l, C.below(), mc("iron_block"));
		for (int i = 0; i < 7; i++) {
			double a = sectorMid(i);
			int px = (int) Math.round(Math.cos(a) * (HUB - 2)), pz = (int) Math.round(Math.sin(a) * (HUB - 2));
			for (int y = 1; y <= 3; y++) set(l, C.offset(px, y, pz), y == 3 ? mod(ORE[i]) : mc("polished_deepslate_wall"));
			set(l, C.offset(px, 4, pz), mc(LIGHT[i]));
		}
		layout(l.getSeed(), l);
		ElementalWeaponsMod.LOGGER.info("[광산] 원소 결정 광산을 지었습니다 (원석 {}개, {}ms)", ORES.size(), System.currentTimeMillis() - t0);
	}

	private static int h(int x, int z) { int n = x * 73856093 ^ z * 19349663; n ^= n >>> 13; n *= 0x5bd1e995; return (n ^ n >>> 15) & 0x7fffffff; }

	/** 구역마다 수정 기둥(바닥·천장)과 벽 광맥 — l 이 null 이면 자리만 계산 */
	private static void layout(long seed, ServerLevel l) {
		ORES.clear();
		RandomSource r = RandomSource.create(seed ^ 0x5EED_C0DEL);
		for (int s = 0; s < 7; s++) {
			BlockState ore = mod(ORE[s]), base = mc(STONE[s]);
			double a0 = s * Math.PI * 2 / 7 - Math.PI, span = Math.PI * 2 / 7;
			// 바닥에서 솟은 수정 기둥
			for (int k = 0; k < 26; k++) {
				double a = a0 + span * (0.08 + 0.84 * r.nextDouble()), d = HUB + 5 + r.nextDouble() * (R - HUB - 9);
				int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d);
				int hgt = 2 + r.nextInt(4);
				if (l != null) set(l, C.offset(x, 1, z), base);
				for (int y = 2; y <= hgt + 1; y++) put(l, C.offset(x, y, z), ore, s);
				if (r.nextBoolean()) for (int y = 1; y <= hgt - 1; y++) put(l, C.offset(x + (r.nextBoolean() ? 1 : -1), y, z), ore, s);
				if (r.nextBoolean()) for (int y = 1; y <= hgt - 2; y++) put(l, C.offset(x, y, z + (r.nextBoolean() ? 1 : -1)), ore, s);
			}
			// 벽에 박힌 광맥 (바깥 벽 따라 덩어리)
			for (int k = 0; k < 22; k++) {
				double a = a0 + span * r.nextDouble();
				int x0 = (int) Math.round(Math.cos(a) * (R - 0.5)), z0 = (int) Math.round(Math.sin(a) * (R - 0.5)), y0 = 1 + r.nextInt(6);
				for (int n = 0; n < 7; n++) {
					BlockPos p = C.offset(x0 + r.nextInt(3) - 1, y0 + r.nextInt(3) - 1, z0 + r.nextInt(3) - 1);
					double rr = Math.hypot(p.getX() - C.getX(), p.getZ() - C.getZ());
					if (rr >= R - 1.5 && rr <= R + 1) put(l, p, ore, s);
				}
			}
			// 천장에 매달린 수정
			for (int k = 0; k < 12; k++) {
				double a = a0 + span * (0.1 + 0.8 * r.nextDouble()), d = HUB + 6 + r.nextDouble() * (R - HUB - 14);
				int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d);
				double rr = Math.sqrt(x * x + z * z);
				int ceil = (int) Math.round(H * Math.sqrt(Math.max(0, 1 - (rr / R) * (rr / R))) * 0.6 + H * 0.4 * (1 - rr / (R + 1)) + 4);
				int len = 2 + r.nextInt(3);
				for (int y = ceil; y > ceil - len && y > 6; y--) put(l, C.offset(x, y, z), ore, s);
			}
		}
	}

	private static void put(ServerLevel l, BlockPos p, BlockState ore, int s) {
		ORES.add(new long[]{p.asLong(), s});
		if (l != null) set(l, p, ore);
	}

	/** 캐낸 원석이 다시 자람 (5분마다) */
	private static void regrow(ServerLevel l) {
		if (!l.isLoaded(C)) return;
		int n = 0;
		for (long[] o : ORES) {
			BlockPos p = BlockPos.of(o[0]);
			if (l.getBlockState(p).isAir() && l.getEntitiesOfClass(ServerPlayer.class, new AABB(p)).isEmpty()) { set(l, p, mod(ORE[(int) o[1]])); n++; }
		}
		if (n > 0) for (ServerPlayer p : l.players()) if (inside(l, p.position()))
			p.sendSystemMessage(Component.literal("✦ 광산의 결정이 다시 자라났습니다 (" + n + "개)").withStyle(ChatFormatting.AQUA));
	}

	// ------------------------------------------------------------------ 천공성 입구
	private static void buildGate(ServerLevel l) {
		BlockPos c = ENTRY;
		for (int x = -5; x <= 5; x++) for (int z = -3; z <= 3; z++) {
			set(l, c.offset(x, -1, z), Math.abs(x) == 5 || Math.abs(z) == 3 ? mc("polished_deepslate") : ((x + z) & 1) == 0 ? mc("calcite") : mc("amethyst_block"));
			for (int y = 0; y <= 9; y++) set(l, c.offset(x, y, z), mc("air"));
		}
		for (double a = 0; a < Math.PI * 2; a += 0.05) {
			int x = (int) Math.round(Math.cos(a) * 3.6), y = (int) Math.round(Math.sin(a) * 3.6) + 3;
			if (y < 0) continue;
			int s = Math.floorMod((int) Math.round(a / (Math.PI * 2) * 7), 7);
			set(l, c.offset(x, y, 0), y % 2 == 0 ? mod(ORE[s]) : mc("amethyst_block"));
		}
		for (int x = -4; x <= 4; x += 8) { set(l, c.offset(x, 0, 2), mc("amethyst_cluster")); set(l, c.offset(x, 0, -2), mc("amethyst_cluster")); }
		set(l, c.offset(0, 7, 0), mc("sea_lantern"));
	}

	private static void gateFx(ServerLevel ow, int t) {
		Vec3 c = Vec3.atBottomCenterOf(ENTRY).add(0, 3, 0);
		if (ow.getNearestPlayer(c.x, c.y, c.z, 40, false) == null) return;
		for (int k = 0; k < 3; k++) {
			double a = t * 0.1 + k * Math.PI * 2 / 3, rr = 0.6 + (t % 30) / 30.0 * 2.6;
			Fx.at(ow, Fx.dust(COLOR[(t / 4 + k) % 7], 1.1F), c.add(Math.cos(a) * rr, Math.sin(a) * rr, 0));
		}
		// 광산 가운데 귀환 마법진
		if (ow.isLoaded(C) && t % 8 == 1) {
			Vec3 h = Vec3.atBottomCenterOf(C).add(0, 1.1, 0);
			if (ow.getNearestPlayer(h.x, h.y, h.z, 30, false) != null)
				for (int k = 0; k < 7; k++) { double a = t * 0.05 + k * Math.PI * 2 / 7; Fx.at(ow, Fx.dust(COLOR[k], 1.0F), h.add(Math.cos(a) * 1.4, 0, Math.sin(a) * 1.4)); }
		}
	}
}
