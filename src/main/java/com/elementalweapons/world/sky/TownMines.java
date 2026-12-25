package com.elementalweapons.world.sky;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.fx.P;
import com.elementalweapons.item.TownGoods;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.world.ModBlocks;

/**
 * 일곱 마을 밑에 진짜로 파 놓은 광산과, 마을마다 하나씩 있는 기술 장치.
 *  - 광산의 광맥을 캐면 그 마을에서만 나는 특산 광물이 가끔 나옴 (섬세한 손길로는 안 나옴)
 *  - 캔 광맥은 5분마다 다시 자람
 *  - 기술 장치: 증류기(치유) · 수차(물속 활동) · 축전기(채굴 가속) · 발사대 · 제련로(주괴 절반 더) · 거울(정화) · 종(적 드러내기)
 */
public final class TownMines {
	private TownMines() {}

	static final String[] ORE = {"bloom_ore", "tide_ore", "storm_ore", "gale_ore", "ember_ore", "radiant_ore", "umbral_ore"};
	public static final String[] NAME = {"세계수 뿌리 광산", "심해 수정 광산", "축전 갱도", "풍혈 채석장", "용암 심층 갱", "태양 성소 광산", "망자의 납골 광산"};
	private static final String[] TOWN = {"엘프 수목 마을", "호수 마을", "피뢰 요새", "바람의 언덕", "용광로 요새", "빛의 신전 도시", "망령 마을"};
	private static final int[] COLOR = {0x7BD36B, 0x3FA0FF, 0xFFE25A, 0xBFF4FF, 0xFF7A1A, 0xFFE27A, 0xB060FF};
	private static final int REGROW = 6000, WAIT = 20 * 60;

	private record Info(int rg, int cx, int y, int cz, BlockPos device, BlockPos artisan, int[] lift, java.util.BitSet dug, Map<Long, BlockState> ores) {}
	private static final Info[] INFO = new Info[7];
	private static final Map<UUID, Integer> WHERE = new HashMap<>(), LAUNCH = new HashMap<>();
	private static final Map<UUID, int[]> READY = new HashMap<>();

	/** 설계가 끝난 마을의 광맥·장치 자리를 기억 */
	static void ready(TownModel m) {
		if (INFO[m.rg] != null) return;
		Map<Long, BlockState> ores = new HashMap<>();
		m.ores.forEach((c, s) -> { if (s.equals(m.get(TownModel.cellX(c), TownModel.cellY(c), TownModel.cellZ(c)))) ores.put(BlockPos.asLong(m.cx + TownModel.cellX(c), m.Y + TownModel.cellY(c), m.cz + TownModel.cellZ(c)), s); });
		INFO[m.rg] = new Info(m.rg, m.cx, m.Y, m.cz, m.device.offset(m.cx, m.Y, m.cz), m.artisan.offset(m.cx, m.Y, m.cz), m.lift, m.dug, ores);
	}

	/** 이 자리에 선 주인이 특산품 장인이면 그 마을 번호, 아니면 -1 */
	public static int artisanAt(BlockPos p) {
		if (p != null) for (Info i : INFO) if (i != null && Math.abs(p.getX() - i.artisan.getX()) <= 1 && Math.abs(p.getZ() - i.artisan.getZ()) <= 1 && Math.abs(p.getY() - i.artisan.getY()) <= 5) return i.rg;
		return -1;
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> { try { tick(server); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[마을 광산] 오류", t); } });
		ServerPlayConnectionEvents.DISCONNECT.register((h, server) -> { UUID id = h.getPlayer().getUUID(); WHERE.remove(id); LAUNCH.remove(id); });
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, be) -> { if (level instanceof ServerLevel l && l == l.getServer().overworld()) mined(l, player, pos, state); });
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			Info i = deviceAt(world, hit.getBlockPos());
			if (i == null || i.rg == 3) return InteractionResult.PASS;
			if (world.isClientSide()) return InteractionResult.PASS;
			if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) use((ServerLevel) world, p, i);
			return InteractionResult.SUCCESS;
		});
	}

	private static Info deviceAt(net.minecraft.world.level.Level w, BlockPos p) {
		if (!(w instanceof ServerLevel l) || !ModSky.active(l) || l != l.getServer().overworld()) return null;
		for (Info i : INFO) if (i != null && i.device.equals(p)) return i;
		return null;
	}

	// ---------------- 캐기 ----------------
	private static void mined(ServerLevel l, Player p, BlockPos pos, BlockState state) {
		if (p.isCreative()) return;
		for (Info i : INFO) {
			if (i == null || !state.equals(i.ores.get(pos.asLong()))) continue;
			ItemStack tool = p.getMainHandItem();
			if (!tool.isCorrectToolForDrops(state) || has(l, tool)) return;
			if (l.getRandom().nextFloat() < 0.3F) {
				Vec3 c = Vec3.atCenterOf(pos);
				ItemEntity e = new ItemEntity(l, c.x, c.y, c.z, new ItemStack(TownGoods.mineral(i.rg)));
				e.setDefaultPickUpDelay(); l.addFreshEntity(e);
				Fx.burst(l, Fx.dust(COLOR[i.rg], 1.3F), c, 14, 0.4, 0.06);
				Fx.sound(l, c, SoundEvents.AMETHYST_BLOCK_CHIME, 1F, 1.3F);
			}
			return;
		}
	}
	private static boolean has(ServerLevel l, ItemStack tool) {   // 섬세한 손길: 원석을 통째로 얻으므로 특산 광물은 없음 (놓고 캐기 반복 방지)
		return net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(l.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), tool) > 0;
	}

	private static void regrow(ServerLevel l) {
		for (Info i : INFO) {
			if (i == null || l.getNearestPlayer(i.cx, i.y, i.cz, 160, false) == null) continue;
			int n = 0;
			for (var o : i.ores.entrySet()) {
				BlockPos p = BlockPos.of(o.getKey());
				if (!l.isLoaded(p) || !l.getBlockState(p).isAir()) continue;
				Integer v = l.getChunkAt(p).getAttached(TownRebuild.BUILT);
				if (v == null || v < 2 || !l.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty()) continue;
				l.setBlock(p, o.getValue(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); n++;
			}
			if (n > 0) for (ServerPlayer p : l.players()) if (Integer.valueOf(i.rg).equals(WHERE.get(p.getUUID()))) p.sendSystemMessage(Component.literal("✦ " + NAME[i.rg] + "의 광맥이 다시 자라났습니다 (" + n + "개)").withColor(COLOR[i.rg]));
		}
	}

	// ---------------- 매 틱 ----------------
	private static void tick(MinecraftServer server) {
		ServerLevel l = server.overworld();
		if (!ModSky.active(l)) return;
		int t = server.getTickCount();
		if (t % REGROW == 311) regrow(l);
		for (ServerPlayer p : l.players()) {
			if (p.isSpectator()) continue;
			Info in = null;
			for (Info i : INFO) if (i != null && Math.abs(p.getX() - i.cx) < TownModel.S && Math.abs(p.getZ() - i.cz) < TownModel.S) { in = i; break; }
			if (in == null) { WHERE.remove(p.getUUID()); continue; }
			if (in.rg == 3) { wind(l, p, in, t); }
			if (t % 20 != 9) continue;
			int x = p.getBlockX() - in.cx, y = p.getBlockY() - in.y, z = p.getBlockZ() - in.cz;
			boolean under = y < -5 && y > TownModel.BOT && in.dug.get(TownModel.cell(x, y, z));
			if (!under) { if (y > -3) WHERE.remove(p.getUUID()); continue; }
			if (WHERE.put(p.getUUID(), in.rg) == null) {
				p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 45, 15));
				p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("특산 광물: " + TownGoods.MINERAL_KO[in.rg]).withStyle(ChatFormatting.GRAY)));
				int rg = in.rg;
				p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("⛏ " + NAME[rg]).withStyle(s -> s.withColor(COLOR[rg]).withBold(true))));
			}
		}
	}

	/** 질풍 고원: 광산 바람구멍의 상승기류와 발사대 */
	private static void wind(ServerLevel l, ServerPlayer p, Info i, int t) {
		double dx = p.getX() - i.cx - i.lift[0] - 0.5, dz = p.getZ() - i.cz - i.lift[1] - 0.5, y = p.getY() - i.y;
		if (dx * dx + dz * dz < 2.5 * 2.5 && y >= i.lift[2] && y < i.lift[3] + 2.5 && !p.getAbilities().flying) {
			p.resetFallDistance();
			if (p.isShiftKeyDown()) { p.removeEffect(MobEffects.LEVITATION); p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, false, false)); }
			else p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 6, 9, false, false));
			if (t % 6 == 0) Fx.at(l, P.GUST, p.position().add(0, -0.5, 0));
		}
		double ex = p.getX() - i.device.getX() - 0.5, ez = p.getZ() - i.device.getZ() - 0.5, h = p.getY() - i.device.getY() - 1;
		if (ex * ex + ez * ez < 1.7 * 1.7 && h > -0.5 && h < 1 && p.onGround() && !p.isShiftKeyDown() && LAUNCH.getOrDefault(p.getUUID(), 0) <= t) {
			LAUNCH.put(p.getUUID(), t + 40);
			Vec3 f = Fx.flatLook(p);
			p.setDeltaMovement(f.x * 0.15, 2.6, f.z * 0.15); p.syncVelocity = true; p.resetFallDistance();
			p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 20, 0, false, true));
			Fx.burst(l, P.GUST, p.position(), 12, 1.2, 0.1);
			Fx.sound(l, p.position(), SoundEvents.WIND_CHARGE_BURST, 1.2F, 0.8F);
			p.sendOverlayMessage(Component.literal("🌀 상승기류! 천천히 내려오며 활공하세요").withColor(COLOR[3]));
		}
	}

	// ---------------- 기술 장치 ----------------
	private static void use(ServerLevel l, ServerPlayer p, Info i) {
		Vec3 c = Vec3.atCenterOf(i.device);
		if (i.rg == 4) { smelt(l, p, c); return; }
		int now = l.getServer().getTickCount();
		int[] r = READY.computeIfAbsent(p.getUUID(), k -> new int[7]);
		if (r[i.rg] > now) { p.sendOverlayMessage(Component.literal("장치가 다시 힘을 모으는 중입니다 (" + ((r[i.rg] - now) / 20 + 1) + "초)").withStyle(ChatFormatting.GRAY)); return; }
		r[i.rg] = now + WAIT;
		String msg;
		switch (i.rg) {
			case 0 -> { p.heal(p.getMaxHealth()); give(p, MobEffects.REGENERATION, 40, 1); give(p, MobEffects.ABSORPTION, 180, 1); msg = "세계수의 치유 — 체력을 모두 회복했습니다"; Fx.sound(l, c, SoundEvents.HONEY_DRINK, 1F, 1F); }
			case 1 -> { give(p, MobEffects.WATER_BREATHING, 600, 0); give(p, MobEffects.DOLPHINS_GRACE, 600, 0); give(p, MobEffects.CONDUIT_POWER, 600, 0); msg = "바다의 가호 — 10분 동안 물속에서 자유롭습니다"; Fx.sound(l, c, SoundEvents.CONDUIT_ACTIVATE, 1F, 1.2F); }
			case 2 -> { give(p, MobEffects.HASTE, 600, 1); give(p, MobEffects.SPEED, 600, 0); msg = "번개 충전 — 10분 동안 빠르게 캐고 달립니다"; Fx.sound(l, c, SoundEvents.TRIDENT_THUNDER, 0.6F, 1.6F); }
			case 5 -> { for (MobEffectInstance e : List.copyOf(p.getActiveEffects())) if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) p.removeEffect(e.getEffect()); p.clearFire(); give(p, MobEffects.RESISTANCE, 300, 0); give(p, MobEffects.NIGHT_VISION, 600, 0); msg = "정화의 빛 — 해로운 효과를 씻고 몸이 단단해집니다"; Fx.sound(l, c, SoundEvents.BEACON_ACTIVATE, 1F, 1.4F); }
			default -> { int n = 0; for (LivingEntity e : Fx.enemies(l, c, 64)) { e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 45)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 45)); n++; } give(p, MobEffects.NIGHT_VISION, 600, 0); msg = "영혼의 울림 — 적 " + n + "마리가 드러나고 약해졌습니다"; Fx.sound(l, c, SoundEvents.BELL_BLOCK, 2F, 0.6F); Fx.sound(l, c, SoundEvents.BELL_RESONATE, 1.5F, 0.8F); }
		}
		p.sendOverlayMessage(Component.literal("◈ " + msg).withColor(COLOR[i.rg]));
		Fx.burst(l, Fx.dust(COLOR[i.rg], 1.5F), p.position().add(0, 1, 0), 40, 0.8, 0.06);
		Fx.burst(l, P.END_ROD, c.add(0, 1, 0), 16, 0.6, 0.12);
	}
	private static void give(ServerPlayer p, Holder<MobEffect> e, int sec, int amp) { p.addEffect(new MobEffectInstance(e, sec * 20, amp, false, true, true)); }

	/** 원석 → 주괴, 두 개마다 하나 더 */
	static Item ingot(ItemStack s) {
		if (s.is(ModBlocks.item("raw_aether"))) return ModBlocks.item("aether_ingot");
		if (s.is(ModBlocks.item("orichalcum_chunk"))) return ModBlocks.item("orichalcum_ingot");
		return s.is(Items.RAW_IRON) ? Items.IRON_INGOT : s.is(Items.RAW_GOLD) ? Items.GOLD_INGOT : s.is(Items.RAW_COPPER) ? Items.COPPER_INGOT : null;
	}
	private static void smelt(ServerLevel l, ServerPlayer p, Vec3 c) {
		ItemStack held = p.getMainHandItem();
		Item out = ingot(held);
		if (out == null) { p.sendOverlayMessage(Component.literal("에테르 원석이나 오리하르콘 덩어리를 손에 들고 우클릭하세요 (두 개마다 주괴 하나 더!)").withColor(COLOR[4])); return; }
		int n = held.getCount(), made = n + n / 2;
		held.shrink(n);
		for (int left = made; left > 0; left -= 64) { ItemStack s = new ItemStack(out, Math.min(64, left)); if (!p.getInventory().add(s)) p.spawnAtLocation(l, s); }
		p.sendOverlayMessage(Component.literal("🔥 원석 " + n + "개 → 주괴 " + made + "개").withColor(COLOR[4]));
		Fx.burst(l, P.LAVA, c.add(0, 1, 0), 24, 0.5, 0.1);
		Fx.sound(l, c, SoundEvents.LAVA_EXTINGUISH, 0.8F, 0.9F); Fx.sound(l, c, SoundEvents.ANVIL_USE, 0.7F, 1.1F);
	}

	// ---------------- 점검 ----------------
	public static void trialAt(ServerLevel l, int rg) { Outposts.town(rg); BlockPos p = BlockPos.of(INFO[rg].ores.keySet().iterator().next()); l.setChunkForced(p.getX() >> 4, p.getZ() >> 4, true); }
	/** 장치를 켜 보고, 광맥을 200번 캐 보고, 장인을 세워 봄. 다 되면 "ok"로 시작 */
	public static String trial(ServerLevel l, ServerPlayer p, int rg) {
		Info i = INFO[rg]; StringBuilder bad = new StringBuilder();
		p.removeAllEffects(); p.setHealth(4); READY.remove(p.getUUID());
		ItemStack raw = new ItemStack(ModBlocks.item("raw_aether"), 11);
		p.getInventory().clearContent(); p.setItemInHand(InteractionHand.MAIN_HAND, rg == 4 ? raw : ItemStack.EMPTY);
		var r = UseBlockCallback.EVENT.invoker().interact(p, l, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(i.device), net.minecraft.core.Direction.UP, i.device, false));
		if (rg == 4) { if (p.getInventory().countItem(ModBlocks.item("aether_ingot")) != 16 || !raw.isEmpty()) bad.append(" 제련"); }
		else if (rg != 3 && (r != InteractionResult.SUCCESS || p.getActiveEffects().isEmpty())) bad.append(" 장치");
		if (rg == 0 && p.getHealth() < p.getMaxHealth()) bad.append(" 치유");
		p.getInventory().clearContent(); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE));
		var o = i.ores.entrySet().iterator().next(); BlockPos at = BlockPos.of(o.getKey()); l.getChunk(at);
		int n = 0;
		for (int k = 0; k < 200; k++) { mined(l, p, at, o.getValue()); }
		for (ItemEntity e : l.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(3))) if (e.getItem().is(TownGoods.mineral(rg))) { n += e.getItem().getCount(); e.discard(); }
		if (n < 30 || n > 95) bad.append(" 특산광물").append(n);
		p.getInventory().clearContent();
		var m = com.elementalweapons.mob.ModMobs.MERCHANT.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		m.setPost(i.artisan); m.snapTo(i.artisan.getX() + 0.5, i.artisan.getY(), i.artisan.getZ() + 0.5); m.tick();
		if (m.getOffers().size() != 6 || !m.getOffers().get(0).getResult().is(TownGoods.food(rg))) bad.append(" 장인거래").append(m.getOffers().size());
		m.discard();
		return (bad.isEmpty() ? "ok" : "문제:" + bad) + " (특산 광물 200번 중 " + n + "개)";
	}
	/** 마을 길에서 걸어서(한 칸까지 뛰어) 광산 끝까지 갔다가 돌아올 수 있는지. {전체 광맥, 닿는 광맥, 장치 닿음, 되돌아올 수 있음, 가장 깊은 곳, 샌 구멍} */
	public static int[] check(int rg) {
		TownModel m = Outposts.town(rg);
		int gx = 0, gz = 0;
		for (int q = 60; q > 20 && gx == 0; q--) { int x = (int) Math.round(Math.cos(m.gates[0]) * q), z = (int) Math.round(Math.sin(m.gates[0]) * q); if (m.path[TownModel.col(x, z)] && stand(m, x, m.g(x, z) + 1, z) >= 0) { gx = x; gz = z; } }
		Map<Integer, Integer> seen = new HashMap<>(); java.util.ArrayDeque<int[]> q = new java.util.ArrayDeque<>();
		Map<Integer, java.util.List<Integer>> back = new HashMap<>();
		int[] s = {gx, m.g(gx, gz) + 1, gz}; q.add(s); int start = TownModel.cell(s[0], s[1], s[2]); seen.put(start, 0);
		int deep = 0;
		while (!q.isEmpty()) {
			int[] c = q.poll(); int k = TownModel.cell(c[0], c[1], c[2]); double h = c[1] + stand(m, c[0], c[1], c[2]); deep = Math.min(deep, c[1]);
			for (int d = 0; d < 4; d++) { int x = c[0] + (d == 0 ? 1 : d == 1 ? -1 : 0), z = c[2] + (d == 2 ? 1 : d == 3 ? -1 : 0); if (TownKit.r(x, z) > TownModel.RI) continue;
				for (int y = c[1] + 1; y >= c[1] - 4 && y > TownModel.BOT + 1; y--) { double t = stand(m, x, y, z); if (t < 0) { if (y <= c[1] && !open(m, x, y, z)) break; continue; } if (y + t - h > 1.2) continue;
					int n = TownModel.cell(x, y, z); back.computeIfAbsent(n, o -> new java.util.ArrayList<>()).add(k); if (seen.putIfAbsent(n, 1) == null) q.add(new int[]{x, y, z}); break; } }
		}
		int hit = 0;
		for (int o : m.ores.keySet()) { int x = TownModel.cellX(o), y = TownModel.cellY(o), z = TownModel.cellZ(o); near:
			for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) for (int e = -5; e <= 2; e++) if (a * a + b * b + (e + 1) * (e + 1) <= 18 && TownModel.inside(x + a, z + b) && y + e > TownModel.BOT && seen.containsKey(TownModel.cell(x + a, y + e, z + b))) { hit++; break near; } }
		java.util.Set<Integer> home = new java.util.HashSet<>(java.util.List.of(start)); java.util.ArrayDeque<Integer> w = new java.util.ArrayDeque<>(home);
		while (!w.isEmpty()) for (int n : back.getOrDefault(w.poll(), java.util.List.of())) if (home.add(n)) w.add(n);
		int stuck = 0; for (int n : seen.keySet()) if (!home.contains(n)) stuck++;
		boolean dev = false; BlockPos p = m.device; for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int y = -1; y <= 1; y++) if (seen.containsKey(TownModel.cell(p.getX() + a, p.getY() + y, p.getZ() + b))) dev = true;
		int leak = 0; for (int c : m.dug.stream().toArray()) { int x = TownModel.cellX(c), y = TownModel.cellY(c), z = TownModel.cellZ(c); float[] col = SkyLayout.column(m.cx + x, m.cz + z); double bot = 1e9; for (int i = 0; i < col.length; i += 2) bot = Math.min(bot, col[i]); if (m.Y + y < bot + 2) leak++; }
		return new int[]{m.ores.size(), hit, dev ? 1 : 0, stuck, deep, leak, seen.size()};
	}
	private static double top(BlockState s) { if (s == null) return 1; var v = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); return v.isEmpty() ? 0 : v.max(net.minecraft.core.Direction.Axis.Y); }
	private static BlockState at(TownModel m, int x, int y, int z) { BlockState s = m.get(x, y, z); return s == null && y > m.g(x, z) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : s; }
	private static boolean open(TownModel m, int x, int y, int z) { BlockState s = at(m, x, y, z); return s != null && (s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock || top(s) == 0) && s.getBlock() != net.minecraft.world.level.block.Blocks.LAVA; }
	/** 발이 이 칸에 있을 수 있으면 칸 안에서의 발 높이(0~0.6), 아니면 -1 */
	private static double stand(TownModel m, int x, int y, int z) {
		BlockState s = at(m, x, y, z); double t = open(m, x, y, z) ? 0 : s == null ? 1 : top(s);
		if (t > 0.6 || !open(m, x, y + 1, z) || t > 0.2 && !open(m, x, y + 2, z)) return -1;
		if (t == 0) { BlockState f = at(m, x, y - 1, z); double g = f == null ? 1 : top(f); if (g < 0.8 || g > 1) return -1; }
		return t;
	}
}
