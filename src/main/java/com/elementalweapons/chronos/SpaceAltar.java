package com.elementalweapons.chronos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Achieve;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.skill.SpaceArts;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;
import com.elementalweapons.trial.TrialTower;
import com.elementalweapons.world.ModBlocks;
import com.elementalweapons.world.sky.Topos;

/**
 * 공간의 제단: 공간의 조각 12개를 바치면 파수자 '테세온'이 깨어남. 쓰러뜨리면 레전더리 직업 '공간술사'가 열리고 보상을 받음.
 *  파수자의 기술 — 공간 붕괴(발밑의 틀에서 빠져나오기), 절단선(광장을 가르는 선에서 비켜서기), 특이점(가운데로 빨려듦), 점멸, 체력 60%·30%에서 관측안을 부름.
 *  지거나 자리를 비우면 조각을 돌려받음
 */
public final class SpaceAltar {
	private SpaceAltar() {}
	public static final int COST = 12, LIMIT = 20 * 300;
	private static final String TAG = "ew_topos_guard";
	private static Fight cur;
	private static ServerPlayer guest;   // 점검용
	public static boolean fighting() { return cur != null; }
	public static Item shard() { return ModBlocks.item("space_shard"); }

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(s -> cur = null);
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			BlockPos b = hit.getBlockPos(), a = Topos.ALTAR;
			if (!Topos.done || Math.abs(b.getX() - a.getX()) > 2 || Math.abs(b.getZ() - a.getZ()) > 2 || Math.abs(b.getY() - a.getY()) > 2) return InteractionResult.PASS;
			if (world.isClientSide()) return InteractionResult.SUCCESS;   // 제단 블록이 반응하지 않게
			if (!(player instanceof ServerPlayer p) || hand != InteractionHand.MAIN_HAND || p.level() != p.level().getServer().overworld()) return InteractionResult.PASS;
			offer(p); return InteractionResult.SUCCESS;
		});
		net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register((p, world, hand, pos, dir) -> Topos.done && pos.distManhattan(Topos.ALTAR) < 2 && !p.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel l = server.overworld();
			if (cur != null) { try { cur.tick(); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[TOPOS] 파수자 오류", t); cur.close(false); } if (cur.over) cur = null; }
			else if (Topos.done && server.getTickCount() % 100 == 31 && l.getNearestPlayer(Topos.CX, Topos.Y, Topos.CZ, 160, false) != null)   // 서버가 꺼졌다 켜져 남은 파수자
				for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(Topos.ALTAR).inflate(100, 60, 100), m -> m.entityTags().contains(TAG))) m.discard();
		});
	}

	/** 조각을 바침 */
	public static boolean offer(ServerPlayer p) {
		if (cur != null) { p.sendOverlayMessage(Component.literal("파수자가 이미 깨어 있습니다!").withStyle(ChatFormatting.RED)); return false; }
		int n = TimeLife.count(p, shard());
		if (n < COST && !p.isCreative()) { p.sendOverlayMessage(Component.literal("◈ 공간의 조각이 " + COST + "개 필요합니다 (지금 " + n + "개) — 섬의 원석과 몬스터에게서").withStyle(s -> s.withColor(0xC8A8FF))); return false; }
		if (!p.isCreative()) TimeLife.take(p, shard(), COST);
		cur = new Fight((ServerLevel) p.level(), p); return true;
	}

	private static final class Fight {
		final ServerLevel l; final UUID by; final boolean paid; final Vec3 c = Vec3.atBottomCenterOf(Topos.ALTAR).add(0, -1, 0); final double power; final int many;
		final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.literal("◈ 공간의 파수자 테세온"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
		final List<double[]> marks = new ArrayList<>(); final List<Mob> brood = new ArrayList<>(); final Map<UUID, Integer> there = new HashMap<>();
		Mob boss; int age, away, called; boolean over;
		Fight(ServerLevel l, ServerPlayer p) {
			this.l = l; by = p.getUUID(); paid = !p.isCreative(); List<ServerPlayer> in = near(); many = Math.max(0, in.size() - 1);
			power = Math.max(0, in.stream().mapToInt(q -> ModGrowth.get(q).level()).average().orElse(30) - 25) * .03;
			for (ServerPlayer q : in) { title(q, "공간의 파수자 테세온", "부서진 하늘을 홀로 붙들고 있는 자", 0xB48CFF); }
			Vfx.circle(l, c.add(0, .1, 0), 13, 0x9A6CFF, 80, false); Vfx.beam(l, c, c.add(0, 60, 0), 4, 0x9A6CFF, 80, Vfx.GROW); Fx.sound(l, c, SoundEvents.BEACON_ACTIVATE, 2F, .5F);
		}
		List<ServerPlayer> near() { List<ServerPlayer> r = new ArrayList<>(); for (ServerPlayer p : l.players()) if (p.isAlive() && !p.isSpectator() && p.position().distanceTo(c) < 60 && !Topos.camp(p.getX(), p.getZ())) r.add(p); if (guest != null) r.add(guest); return r; }
		void tick() {
			age++; List<ServerPlayer> in = near();
			for (ServerPlayer p : l.players()) if (in.contains(p)) bar.addPlayer(p); else bar.removePlayer(p);
			if (in.isEmpty()) { if (++away > 200) { say("파수자가 다시 잠들었습니다. 바친 조각이 돌아왔습니다."); close(true); } return; } away = 0;
			if (age < 60) { if (age % 4 == 0) Fx.ring(l, Fx.dust(0x9A6CFF, 2F), c.add(0, .3 + age * .06, 0), 12 - age * .15, 24, age * .1); if (age % 20 == 10) CombatFxNet.shake(l, c, 40, .4F + age * .01F); return; }
			if (age == 60) {
				for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(Topos.ALTAR).inflate(42, 24, 42), m -> m instanceof com.elementalweapons.mob.ElementalMob && !m.entityTags().contains(TAG))) m.discard();   // 들러리는 물러남
				boss = Foes.make(l, ModMobs.SPACE.get(2), c.add(0, .4, 7), 13 + power * 7 + many * 7, .45 + power * .3, 1.5, .12, "공간의 파수자 테세온"); if (boss == null) { close(true); return; } boss.addTag(TAG);
				Vfx.sun(l, boss.position().add(0, 3, 0), 7, 0x8FE4FF, 16); Vfx.rocks(l, boss.position(), 7, 26, 40); CombatFxNet.shake(l, c, 50, 1.2F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.8F, .5F); return;
			}
			for (ServerPlayer p : in) there.merge(p.getUUID(), 1, Integer::sum);
			if (Foes.gone(boss)) { if (boss.isDeadOrDying()) win(in); else close(true); return; }
			float hp = boss.getHealth() / boss.getMaxHealth(); int left = LIMIT - age;
			bar.setProgress(Mth.clamp(hp, 0, 1)); bar.setName(Component.literal("◈ 공간의 파수자 테세온  " + Math.max(0, left) / 1200 + ":" + String.format("%02d", Math.max(0, left) / 20 % 60)));
			if (left <= 0) { say("파수자가 지쳐 다시 잠들었습니다. 바친 조각이 돌아왔습니다."); close(true); return; }
			if (Math.hypot(boss.getX() - c.x, boss.getZ() - c.z) > 34 || boss.getY() < c.y - 12) boss.teleportTo(c.x, c.y + .5, c.z + 6);   // 제단을 떠나지 않음
			if (age % 20 == 0 && (boss.getTarget() == null || !boss.getTarget().isAlive())) boss.setTarget(in.get(l.getRandom().nextInt(in.size())));
			moves(in, hp);
			lines(in); pull(in);
			for (var it = marks.iterator(); it.hasNext(); ) { double[] q = it.next(); if (--q[4] > 0) continue; it.remove(); hit(in, new Vec3(q[0], q[1], q[2]), q[3], q[5]); }
			brood.removeIf(Foes::gone);
		}
		final List<double[]> cuts = new ArrayList<>(); int hole;
		void moves(List<ServerPlayer> in, float hp) {
			float dmg = (float) (9 + power * 7); int cycle = (age - 60) % 320;
			if (called < 2 && hp < (called == 0 ? .6F : .3F)) { called++; say("테세온이 공간을 접어 관측안을 부릅니다!"); Fx.sound(l, c, SoundEvents.PORTAL_TRIGGER, .8F, 1.4F); Vfx.ring(l, boss.position(), 1, 12, .5F, 1.4F, 0x9A6CFF, 18, true);
				for (int i = 0; i < 2 + many; i++) { Vec3 at = c.add(Math.cos(i * 2.4) * 10, 5, Math.sin(i * 2.4) * 10); fx(SpaceArts.PORTAL, at, new Vec3(0, 0, 1), 1.6F, 26); Mob m = Foes.make(l, ModMobs.SPACE.get(0), at, .3 + power, power * .2, .15, .1, null); if (m != null) { m.addTag(TAG); brood.add(m); } } }
			if (cycle == 70 || cycle == 96 && hp < .5F) for (ServerPlayer p : in) { mark(p.position(), 3.2, 24, dmg); fx(SpaceArts.CUBE, p.position().add(0, 1.6, 0), Vec3.ZERO, 3, SpaceArts.CRUSH + 14); }   // 공간 붕괴: 틀에 갇히기 전에 빠져나오기
			if (cycle == 140 || cycle == 154 || cycle == 168 && hp < .6F) for (ServerPlayer p : in) { double a = l.getRandom().nextDouble() * Math.PI; Vec3 q = new Vec3(p.getX(), floor(p.position()), p.getZ()), d = new Vec3(Math.cos(a), 0, Math.sin(a)); cuts.add(new double[]{q.x, q.y, q.z, d.x, d.z, 24, dmg}); Vfx.beam(l, q.subtract(d.scale(16)).add(0, .15, 0), q.add(d.scale(16)).add(0, .15, 0), .22F, 0xE070FF, 24, 0); Fx.sound(l, q, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, .6F); }   // 절단선: 광장을 가르는 선에서 비켜서기
			if (cycle == 215) { hole = 76; fx(SpaceArts.HOLE, c.add(0, 3, 0), Vec3.ZERO, 1.8F, SpaceArts.PULL + 26); say("광장 가운데로 빨려 들어갑니다. 바깥으로 달리세요!"); Fx.sound(l, c, SoundEvents.WARDEN_SONIC_CHARGE, 1.6F, .5F); }   // 특이점
			if (cycle == 300 && !in.isEmpty()) { ServerPlayer p = in.get(l.getRandom().nextInt(in.size())); Vec3 to = c.add(p.position().subtract(c).multiply(.7, 0, .7)).add(0, .5, 0); fx(SpaceArts.BLINK, boss.position().add(0, 2, 0), to.add(0, 2, 0), 1, 22); boss.teleportTo(to.x, to.y, to.z); Fx.sound(l, to, SoundEvents.PLAYER_TELEPORT, 1.4F, .6F); mark(to, 5, 16, dmg); }   // 점멸
		}
		void lines(List<ServerPlayer> in) {
			for (var it = cuts.iterator(); it.hasNext(); ) { double[] q = it.next(); if (--q[5] > 0) continue; it.remove(); Vec3 o = new Vec3(q[0], q[1], q[2]), d = new Vec3(q[3], 0, q[4]); float yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x));
				for (int i = -2; i <= 2; i++) fx(SpaceArts.CUT, o.add(d.scale(i * 6.4)).add(0, 1.3, 0), new Vec3(yaw, 0, i * 7), 7.4F, 16); Fx.sound(l, o, SoundEvents.GLASS_BREAK, 1.5F, .8F); CombatFxNet.shake(l, o, 16, .4F);
				for (ServerPlayer p : in) { Vec3 v = p.position().subtract(o); if (Math.abs(v.x * d.x + v.z * d.z) > 16.5 || Math.abs(v.x * d.z - v.z * d.x) > 1.2 || Math.abs(v.y) > 3) continue; p.hurtServer(l, l.damageSources().mobAttack(boss), (float) q[6]); Fx.launch(p, 0, .4, 0); } }
		}
		void pull(List<ServerPlayer> in) {
			if (hole <= 0) return; hole--; float dmg = (float) (9 + power * 7);
			for (ServerPlayer p : in) { Vec3 v = c.subtract(p.position()).multiply(1, 0, 1); double q = v.length(); if (q > 17 || q < .5) continue; if (hole > 8 && hole % 2 == 0) { Vec3 d = v.scale(.075 / q); p.push(d.x, 0, d.z); p.syncVelocity = true; } if (hole % 10 == 0 && q < 4) p.hurtServer(l, l.damageSources().mobAttack(boss), dmg * .4F); if (hole == 8 && q < 8) { p.hurtServer(l, l.damageSources().mobAttack(boss), dmg * 1.3F); Fx.launch(p, -v.x / q * 1.1, .6, -v.z / q * 1.1); } }
			if (hole == 8) { Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.6F, .6F); CombatFxNet.shake(l, c, 30, 1F); Vfx.ring(l, c.add(0, .3, 0), 1, 9, .6F, 1F, SpaceArts.CYAN, 14, true); }
		}
		void fx(int kind, Vec3 a, Vec3 b, float size, int life) { CombatFxNet.vfx(l, new CombatFxNet.Vfx(kind, (float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z, size, SpaceArts.VIOLET, life, 0, 0)); }
		void mark(Vec3 at, double r, int wait, double dmg) {
			Vec3 q = new Vec3(at.x, floor(at), at.z); marks.add(new double[]{q.x, q.y, q.z, r, wait, dmg});
			Vfx.circle(l, q.add(0, .08, 0), (float) r, 0xC060FF, wait + 2, false); Vfx.ring(l, q.add(0, .1, 0), (float) r, .3F, .1F, .35F, 0x8FE4FF, wait, true);
		}
		double floor(Vec3 v) { BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(Mth.floor(v.x), Mth.floor(v.y + .2), Mth.floor(v.z)); for (int i = 0; i < 12 && !l.getBlockState(b.below()).isSolid(); i++) b.move(0, -1, 0); return b.getY(); }
		void hit(List<ServerPlayer> in, Vec3 at, double r, double dmg) {
			Vfx.ring(l, at, .4F, (float) r * 1.3F, .5F, .7F, 0x8FE4FF, 12, true); CombatFxNet.vfx(l, new CombatFxNet.Vfx(SpaceArts.SHATTER, (float) at.x, (float) at.y + 1, (float) at.z, 0, 0, 0, (float) r, SpaceArts.VIOLET, 22, 20, 0));
			Fx.sound(l, at, SoundEvents.GENERIC_EXPLODE.value(), .8F, 1.1F); CombatFxNet.shake(l, at, 14, .35F);
			for (ServerPlayer p : in) { double d = Math.hypot(p.getX() - at.x, p.getZ() - at.z); if (d > r + .3 || Math.abs(p.getY() - at.y) > 3.5 || boss == null) continue;
				p.hurtServer(l, l.damageSources().mobAttack(boss), (float) dmg); Vec3 o = d < .1 ? new Vec3(1, 0, 0) : new Vec3((p.getX() - at.x) / d, 0, (p.getZ() - at.z) / d); Fx.launch(p, o.x * (r > 6 ? 1.2 : .3), r > 6 ? .55 : .62, o.z * (r > 6 ? 1.2 : .3)); }
		}
		void win(List<ServerPlayer> in) {
			Vfx.sun(l, boss.position().add(0, 3, 0), 6, 0x8FE4FF, 20); Vfx.beam(l, c, c.add(0, 90, 0), 6, 0x8FE4FF, 90, Vfx.GROW); CombatFxNet.shake(l, c, 60, 1.4F); Fx.sound(l, c, SoundEvents.GLASS_BREAK, 2F, .5F);
			for (ServerPlayer p : in) if (there.getOrDefault(p.getUUID(), 0) > 60) reward(p);
			close(false);
		}
		void say(String s) { for (ServerPlayer p : l.players()) if (Topos.inside(p.getX(), p.getZ())) p.sendSystemMessage(Component.literal("◈ " + s).withStyle(q -> q.withColor(0xC8A8FF))); }
		void close(boolean back) {
			over = true; bar.removeAllPlayers(); if (boss != null && !boss.isDeadOrDying()) boss.discard(); for (Mob m : brood) if (!Foes.gone(m)) m.discard();
			if (back && paid && l.getServer().getPlayerList().getPlayer(by) instanceof ServerPlayer p) TrialTower.give(p, List.of(new ItemStack(shard(), COST)));
		}
	}

	private static void title(ServerPlayer p, String a, String b, int color) {
		p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 60, 16)); p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(b).withStyle(ChatFormatting.GRAY)));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(a).withStyle(s -> s.withColor(color).withBold(true))));
	}
	/** 파수자를 쓰러뜨린 보상. 처음이면 공간술사가 열림 */
	public static void reward(ServerPlayer p) {
		boolean first = !TimeLife.space(p);
		String got = TrialTower.give(p, List.of(new ItemStack(shard(), first ? 24 : 14), new ItemStack(ModItems.ELEMENT_ESSENCE, 4), new ItemStack(ModItems.BLESS_STONE, 2), new ItemStack(ModBlocks.item("orichalcum_ingot"), 6)));
		ModGrowth.addXp(p, TimeLife.xp(p, first ? .6 : .25));
		p.sendSystemMessage(Component.literal("◈ 파수자 테세온을 쓰러뜨렸습니다! 받은 것: " + got).withStyle(ChatFormatting.GOLD));
		Achieve.grant(p, "space/guardian");
		if (!first) return;
		TimeLife.set(p, "spatialist", 1); Achieve.grant(p, "space/spatialist");
		title(p, "공간의 열쇠를 이어받다", "레전더리 직업 「공간술사」가 열렸습니다", 0x8FE4FF);
		p.sendSystemMessage(Component.literal("◈ 레전더리 직업 「공간술사」가 열렸습니다. 직업 선택 화면에서 고를 수 있어요.").withStyle(s -> s.withColor(0x8FE4FF).withBold(true)));
	}

	/** 점검: 조각이 모자라면 거절, 바치면 싸움이 시작되고, 쓰러뜨리면 공간술사가 열리는지 */
	public static String trial(ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); TimeLife.set(p, "spatialist", 0); p.getInventory().clearContent(); cur = null; guest = p; ((ServerLevel) p.level()).getChunk(Topos.ALTAR);
		var mode = p.gameMode(); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		p.getInventory().add(new ItemStack(shard(), COST - 1)); if (offer(p)) bar(bad, "공짜 도전");
		p.getInventory().add(new ItemStack(shard(), 3)); if (!offer(p) || TimeLife.count(p, shard()) != 2) bar(bad, "바치기");
		if (cur != null) { p.snapTo(Topos.ALTAR.getX() + 6.5, Topos.Y + 1, Topos.ALTAR.getZ() + .5, 0, 0);
			for (int i = 0; i < 62; i++) cur.tick(); Fight f = cur; if (f.boss == null) bar(bad, "파수자 없음"); else { if (f.boss.getMaxHealth() < 800) bar(bad, "체력 " + f.boss.getMaxHealth()); for (int i = 0; i < 80; i++) f.tick(); f.boss.setHealth(0); f.tick(); if (!f.over) bar(bad, "안 끝남"); } cur = null; }
		if (!TimeLife.space(p)) bar(bad, "공간술사 잠김"); if (TimeLife.count(p, shard()) < 20) bar(bad, "보상 " + TimeLife.count(p, shard()));
		guest = null; p.setGameMode(mode); p.getInventory().clearContent(); return bad.toString();
	}
	private static void bar(StringBuilder b, String s) { b.append(' ').append(s); }
}
