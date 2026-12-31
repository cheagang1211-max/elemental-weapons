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
import com.elementalweapons.skill.DragonArts;
import com.elementalweapons.spell.CombatFxNet;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;
import com.elementalweapons.trial.TrialTower;
import com.elementalweapons.world.ModBlocks;
import com.elementalweapons.world.sky.DragonGrave;

/**
 * 용왕의 제단: 용의 비늘 12개를 바치면 수호룡 '바르곤'이 깨어남. 쓰러뜨리면 레전더리 직업 '용제'가 열리고 보상을 받음.
 *  수호룡의 기술 — 솟는 엄니(발밑 표시 후), 꼬리 폭풍(가까이 있으면 밀려남), 불비, 체력 60%·30%에서 뼈 비룡을 부름.
 *  지거나 자리를 비우면 비늘을 돌려받음
 */
public final class DragonAltar {
	private DragonAltar() {}
	public static final int COST = 12, LIMIT = 20 * 300;
	private static final String TAG = "ew_grave_guard";
	private static Fight cur;
	private static ServerPlayer guest;   // 점검용
	public static boolean fighting() { return cur != null; }
	public static Item scale() { return ModBlocks.item("dragon_scale"); }

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(s -> cur = null);
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			BlockPos b = hit.getBlockPos(), a = DragonGrave.ALTAR;
			if (!DragonGrave.done || Math.abs(b.getX() - a.getX()) > 2 || Math.abs(b.getZ() - a.getZ()) > 2 || Math.abs(b.getY() - a.getY()) > 2) return InteractionResult.PASS;
			if (world.isClientSide()) return InteractionResult.SUCCESS;   // 알이 달아나지 않게
			if (!(player instanceof ServerPlayer p) || hand != InteractionHand.MAIN_HAND || p.level() != p.level().getServer().overworld()) return InteractionResult.PASS;
			offer(p); return InteractionResult.SUCCESS;
		});
		net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register((p, world, hand, pos, dir) -> DragonGrave.done && pos.distManhattan(DragonGrave.ALTAR) < 2 && !p.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel l = server.overworld();
			if (cur != null) { try { cur.tick(); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[DRAGON] 수호룡 오류", t); cur.close(false); } if (cur.over) cur = null; }
			else if (DragonGrave.done && server.getTickCount() % 100 == 31 && l.getNearestPlayer(DragonGrave.CX, DragonGrave.Y, DragonGrave.CZ, 160, false) != null)   // 서버가 꺼졌다 켜져 남은 수호룡
				for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(DragonGrave.ALTAR).inflate(100, 60, 100), m -> m.entityTags().contains(TAG))) m.discard();
		});
	}

	/** 비늘을 바침 */
	public static boolean offer(ServerPlayer p) {
		if (cur != null) { p.sendOverlayMessage(Component.literal("수호룡이 이미 깨어 있습니다!").withStyle(ChatFormatting.RED)); return false; }
		int n = TimeLife.count(p, scale());
		if (n < COST && !p.isCreative()) { p.sendOverlayMessage(Component.literal("🐉 용의 비늘이 " + COST + "개 필요합니다 (지금 " + n + "개) — 섬의 원석과 몬스터에게서").withStyle(s -> s.withColor(0xFF9A5A))); return false; }
		if (!p.isCreative()) TimeLife.take(p, scale(), COST);
		cur = new Fight((ServerLevel) p.level(), p); return true;
	}

	private static final class Fight {
		final ServerLevel l; final UUID by; final boolean paid; final Vec3 c = Vec3.atBottomCenterOf(DragonGrave.ALTAR).add(0, -1, 0); final double power; final int many;
		final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.literal("🐉 무덤의 수호룡 바르곤"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
		final List<double[]> marks = new ArrayList<>(); final List<Mob> brood = new ArrayList<>(); final Map<UUID, Integer> there = new HashMap<>();
		Mob boss; int age, away, called; boolean over;
		Fight(ServerLevel l, ServerPlayer p) {
			this.l = l; by = p.getUUID(); paid = !p.isCreative(); List<ServerPlayer> in = near(); many = Math.max(0, in.size() - 1);
			power = Math.max(0, in.stream().mapToInt(q -> ModGrowth.get(q).level()).average().orElse(30) - 25) * .03;
			for (ServerPlayer q : in) { title(q, "무덤의 수호룡 바르곤", "잠든 용왕을 지키는 마지막 파수꾼", 0xFF5A3A); }
			Vfx.circle(l, c.add(0, .1, 0), 13, 0xFF5A2A, 80, false); Vfx.beam(l, c, c.add(0, 60, 0), 4, 0xFF7A2E, 80, Vfx.GROW); Fx.sound(l, c, SoundEvents.ENDER_DRAGON_GROWL, 2F, .6F);
		}
		List<ServerPlayer> near() { List<ServerPlayer> r = new ArrayList<>(); for (ServerPlayer p : l.players()) if (p.isAlive() && !p.isSpectator() && p.position().distanceTo(c) < 60 && !DragonGrave.camp(p.getX(), p.getZ())) r.add(p); if (guest != null) r.add(guest); return r; }
		void tick() {
			age++; List<ServerPlayer> in = near();
			for (ServerPlayer p : l.players()) if (in.contains(p)) bar.addPlayer(p); else bar.removePlayer(p);
			if (in.isEmpty()) { if (++away > 200) { say("수호룡이 다시 잠들었습니다. 바친 비늘이 돌아왔습니다."); close(true); } return; } away = 0;
			if (age < 60) { if (age % 4 == 0) Fx.ring(l, Fx.dust(0xFF7A2E, 2F), c.add(0, .3 + age * .06, 0), 12 - age * .15, 24, age * .1); if (age % 20 == 10) CombatFxNet.shake(l, c, 40, .4F + age * .01F); return; }
			if (age == 60) {
				for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(DragonGrave.ALTAR).inflate(42, 24, 42), m -> m instanceof com.elementalweapons.mob.ElementalMob && !m.entityTags().contains(TAG))) m.discard();   // 들러리는 물러남
				boss = Foes.make(l, ModMobs.DRAGON.get(2), c.add(0, .4, 7), 13 + power * 7 + many * 7, .45 + power * .3, 1.5, .12, "무덤의 수호룡 바르곤"); if (boss == null) { close(true); return; } boss.addTag(TAG);
				Vfx.sun(l, boss.position().add(0, 3, 0), 7, 0xFF7A2E, 16); Vfx.rocks(l, boss.position(), 7, 26, 40); CombatFxNet.shake(l, c, 50, 1.2F); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.8F, .5F); return;
			}
			for (ServerPlayer p : in) there.merge(p.getUUID(), 1, Integer::sum);
			if (Foes.gone(boss)) { if (boss.isDeadOrDying()) win(in); else close(true); return; }
			float hp = boss.getHealth() / boss.getMaxHealth(); int left = LIMIT - age;
			bar.setProgress(Mth.clamp(hp, 0, 1)); bar.setName(Component.literal("🐉 무덤의 수호룡 바르곤  " + Math.max(0, left) / 1200 + ":" + String.format("%02d", Math.max(0, left) / 20 % 60)));
			if (left <= 0) { say("수호룡이 지쳐 다시 잠들었습니다. 바친 비늘이 돌아왔습니다."); close(true); return; }
			if (Math.hypot(boss.getX() - c.x, boss.getZ() - c.z) > 34 || boss.getY() < c.y - 12) boss.teleportTo(c.x, c.y + .5, c.z + 6);   // 제단을 떠나지 않음
			if (age % 20 == 0 && (boss.getTarget() == null || !boss.getTarget().isAlive())) boss.setTarget(in.get(l.getRandom().nextInt(in.size())));
			moves(in, hp);
			for (var it = marks.iterator(); it.hasNext(); ) { double[] q = it.next(); if (--q[4] > 0) continue; it.remove(); hit(in, new Vec3(q[0], q[1], q[2]), q[3], q[5]); }
			brood.removeIf(Foes::gone);
		}
		void moves(List<ServerPlayer> in, float hp) {
			float dmg = (float) (9 + power * 7); int cycle = (age - 60) % 300;
			if (called < 2 && hp < (called == 0 ? .6F : .3F)) { called++; say("바르곤이 뼈 비룡을 부릅니다!"); Fx.sound(l, c, SoundEvents.ENDER_DRAGON_GROWL, 2F, .9F); Vfx.ring(l, boss.position(), 1, 12, .5F, 1.4F, 0xFF5A2A, 18, true);
				for (int i = 0; i < 2 + many; i++) { Mob m = Foes.make(l, ModMobs.DRAGON.get(0), c.add(Math.cos(i * 2.4) * 10, 5, Math.sin(i * 2.4) * 10), .3 + power, power * .2, .15, .1, null); if (m != null) { m.addTag(TAG); brood.add(m); } } }
			if (cycle == 80 || cycle == 104 && hp < .5F) for (ServerPlayer p : in) mark(p.position(), 3.2, 26, dmg);   // 솟는 엄니
			if (cycle == 170) { mark(boss.position(), 8, 30, dmg * 1.2); Fx.sound(l, boss.position(), SoundEvents.ENDER_DRAGON_FLAP, 1.6F, .6F); }   // 꼬리 폭풍
			if (cycle >= 220 && cycle < 270 && cycle % 7 == 0) { ServerPlayer p = in.get(l.getRandom().nextInt(in.size())); var r = l.getRandom(); mark(p.position().add(r.nextGaussian() * 4, 0, r.nextGaussian() * 4), 2.6, 24, dmg * .7); }   // 불비
		}
		void mark(Vec3 at, double r, int wait, double dmg) {
			Vec3 q = new Vec3(at.x, floor(at), at.z); marks.add(new double[]{q.x, q.y, q.z, r, wait, dmg});
			Vfx.circle(l, q.add(0, .08, 0), (float) r, 0xFF3A20, wait + 2, false); Vfx.ring(l, q.add(0, .1, 0), (float) r, .3F, .1F, .35F, 0xFFB040, wait, true);
			if (r < 3) Vfx.beam(l, q.add(6, 26, 4), q, 1.1F, 0xFF7A2E, wait + 4, Vfx.GROW | Vfx.TAPER);
		}
		double floor(Vec3 v) { BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos(Mth.floor(v.x), Mth.floor(v.y + .2), Mth.floor(v.z)); for (int i = 0; i < 12 && !l.getBlockState(b.below()).isSolid(); i++) b.move(0, -1, 0); return b.getY(); }
		void hit(List<ServerPlayer> in, Vec3 at, double r, double dmg) {
			Vfx.sun(l, at.add(0, 1, 0), (float) r * .7F, 0xFF7A2E, 10); Vfx.ring(l, at, .4F, (float) r * 1.3F, .5F, .7F, 0xFFC94A, 12, true); Vfx.rocks(l, at, (float) r * .6F, 8, 24);
			if (r > 3) CombatFxNet.vfx(l, new CombatFxNet.Vfx(DragonArts.FANGS, (float) at.x, (float) at.y, (float) at.z, 0, 0, 0, (float) r, DragonArts.EMBER, 26, 0, 0));
			Fx.sound(l, at, SoundEvents.GENERIC_EXPLODE.value(), .8F, 1.1F); CombatFxNet.shake(l, at, 14, .35F);
			for (ServerPlayer p : in) { double d = Math.hypot(p.getX() - at.x, p.getZ() - at.z); if (d > r + .3 || Math.abs(p.getY() - at.y) > 3.5 || boss == null) continue;
				p.hurtServer(l, l.damageSources().mobAttack(boss), (float) dmg); Vec3 o = d < .1 ? new Vec3(1, 0, 0) : new Vec3((p.getX() - at.x) / d, 0, (p.getZ() - at.z) / d); Fx.launch(p, o.x * (r > 6 ? 1.2 : .3), r > 6 ? .55 : .62, o.z * (r > 6 ? 1.2 : .3)); }
		}
		void win(List<ServerPlayer> in) {
			Vfx.sun(l, boss.position().add(0, 3, 0), 6, 0xFFC94A, 20); Vfx.beam(l, c, c.add(0, 90, 0), 6, 0xFFC94A, 90, Vfx.GROW); CombatFxNet.shake(l, c, 60, 1.4F); Fx.sound(l, c, SoundEvents.ENDER_DRAGON_DEATH, 1.2F, 1.2F);
			for (ServerPlayer p : in) if (there.getOrDefault(p.getUUID(), 0) > 60) reward(p);
			close(false);
		}
		void say(String s) { for (ServerPlayer p : l.players()) if (DragonGrave.inside(p.getX(), p.getZ())) p.sendSystemMessage(Component.literal("🐉 " + s).withStyle(q -> q.withColor(0xFF9A5A))); }
		void close(boolean back) {
			over = true; bar.removeAllPlayers(); if (boss != null && !boss.isDeadOrDying()) boss.discard(); for (Mob m : brood) if (!Foes.gone(m)) m.discard();
			if (back && paid && l.getServer().getPlayerList().getPlayer(by) instanceof ServerPlayer p) TrialTower.give(p, List.of(new ItemStack(scale(), COST)));
		}
	}

	private static void title(ServerPlayer p, String a, String b, int color) {
		p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 60, 16)); p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(b).withStyle(ChatFormatting.GRAY)));
		p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(a).withStyle(s -> s.withColor(color).withBold(true))));
	}
	/** 수호룡을 쓰러뜨린 보상. 처음이면 용제가 열림 */
	public static void reward(ServerPlayer p) {
		boolean first = !TimeLife.dragon(p);
		String got = TrialTower.give(p, List.of(new ItemStack(scale(), first ? 24 : 14), new ItemStack(ModItems.ELEMENT_ESSENCE, 4), new ItemStack(ModItems.BLESS_STONE, 2), new ItemStack(ModBlocks.item("orichalcum_ingot"), 6)));
		ModGrowth.addXp(p, TimeLife.xp(p, first ? .6 : .25));
		p.sendSystemMessage(Component.literal("🐉 수호룡 바르곤을 쓰러뜨렸습니다! 받은 것: " + got).withStyle(ChatFormatting.GOLD));
		Achieve.grant(p, "dragon/guardian");
		if (!first) return;
		TimeLife.set(p, "dragonlord", 1); Achieve.grant(p, "dragon/dragonlord");
		title(p, "용왕의 피를 이어받다", "레전더리 직업 「용제」가 열렸습니다", 0xFFC94A);
		p.sendSystemMessage(Component.literal("🐉 레전더리 직업 「용제」가 열렸습니다. 직업 선택 화면에서 고를 수 있어요.").withStyle(s -> s.withColor(0xFFC94A).withBold(true)));
	}

	/** 점검: 비늘이 모자라면 거절, 바치면 싸움이 시작되고, 쓰러뜨리면 용제가 열리는지 */
	public static String trial(ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); TimeLife.set(p, "dragonlord", 0); p.getInventory().clearContent(); cur = null; guest = p; ((ServerLevel) p.level()).getChunk(DragonGrave.ALTAR);
		var mode = p.gameMode(); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		p.getInventory().add(new ItemStack(scale(), COST - 1)); if (offer(p)) bar(bad, "공짜 도전");
		p.getInventory().add(new ItemStack(scale(), 3)); if (!offer(p) || TimeLife.count(p, scale()) != 2) bar(bad, "바치기");
		if (cur != null) { p.snapTo(DragonGrave.ALTAR.getX() + 6.5, DragonGrave.Y + 1, DragonGrave.ALTAR.getZ() + .5, 0, 0);
			for (int i = 0; i < 62; i++) cur.tick(); Fight f = cur; if (f.boss == null) bar(bad, "수호룡 없음"); else { if (f.boss.getMaxHealth() < 800) bar(bad, "체력 " + f.boss.getMaxHealth()); for (int i = 0; i < 80; i++) f.tick(); f.boss.setHealth(0); f.tick(); if (!f.over) bar(bad, "안 끝남"); } cur = null; }
		if (!TimeLife.dragon(p)) bar(bad, "용제 잠김"); if (TimeLife.count(p, scale()) < 20) bar(bad, "보상 " + TimeLife.count(p, scale()));
		guest = null; p.setGameMode(mode); p.getInventory().clearContent(); return bad.toString();
	}
	private static void bar(StringBuilder b, String s) { b.append(' ').append(s); }
}
