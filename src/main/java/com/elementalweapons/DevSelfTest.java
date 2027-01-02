package com.elementalweapons;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import com.elementalweapons.boss.ElementalBoss;
import com.elementalweapons.boss.ModEntities;

/**
 * 자동 테스트 (GitHub Actions 전용). 환경변수 EW_SELFTEST=1 일 때만 동작.
 * 모든 보스를 차례로 소환해 각각 약 10초씩 전투시키고, 페이즈 2/3 전환과 처치·보상까지 확인합니다.
 * 실제 게임에서는 아무 일도 하지 않습니다.
 */
public final class DevSelfTest {
	private DevSelfTest() {}

	private static final int PER_BOSS = 220;
	private static int tick = -1;
	private static final List<EntityType<? extends ElementalBoss>> TYPES = new ArrayList<>();
	private static ElementalBoss boss;
	private static LivingEntity dummy;
	private static final Set<String> patterns = new TreeSet<>();
	private static int failures = 0;

	public static void initialize() {
		if (!"1".equals(System.getenv("EW_SELFTEST"))) return;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] 활성화");
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			TYPES.add(ModEntities.VOLTRA);
			TYPES.addAll(ModEntities.BOSSES.values());
			tick = 0;
		});
		ServerTickEvents.END_SERVER_TICK.register(DevSelfTest::onTick);
	}

	private static void onTick(MinecraftServer server) {
		if (tick < 0) return;
		ServerLevel level = server.overworld();
		try {
			if (tick == 5) {
				for (int cx = -4; cx <= 4; cx++) for (int cz = -4; cz <= 4; cz++) level.setChunkForced(cx, cz, true);
			}
			if (tick == 15) checkWorld(level);
			if (tick == 16) checkMobs(level);
			if (tick == 17) checkGear();
			if (tick == 18) checkReclaim(level);
			if (tick == 19) { String t = com.elementalweapons.world.sky.TreeChange.check(level); if (!t.isEmpty()) failures++; ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} TREES 나무 7종{}", t.isEmpty() ? "OK  " : "FAIL", t); }
			if (tick >= 20 && tick <= 90) checkDragonMagnet(level, tick - 20);
			if (tick == 21) for (int rg = 0; rg < 7; rg++) com.elementalweapons.world.sky.TownMines.trialAt(level, rg);
			if (tick == 450) checkMines(level);
			if (tick == 451) checkTime(level);
			if (tick == 452) checkLegend(level);
			if (tick >= 20 && tick <= 440) checkChrono(level, tick - 20);
			if (tick >= 20 && tick <= 420) checkKatana(level, tick - 20);
			int idx = (tick - 20) / PER_BOSS;
			int k = (tick - 20) % PER_BOSS;
			if (tick >= 20 && idx >= TYPES.size()) {
				ElementalWeaponsMod.LOGGER.info(failures == 0 ? "[SELFTEST] PASS (보스 {}종)" : "[SELFTEST] FAIL ({}종 중 실패 " + failures + ")", TYPES.size());
				tick = -2;
				return;
			}
			if (tick >= 20) step(level, TYPES.get(idx), k);
		} catch (Exception e) {
			ElementalWeaponsMod.LOGGER.error("[SELFTEST] FAIL 예외", e);
			failures++;
			tick = -2;
			ElementalWeaponsMod.LOGGER.info("[SELFTEST] FAIL (예외)");
			return;
		}
		tick++;
	}

	/** 지형 생성 확인: 스폰 주변 블록 중 우리 모드 블록 개수 */
	private static void checkWorld(ServerLevel level) {
		java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
		net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
		for (int x = -64; x < 64; x++) for (int z = -64; z < 64; z++) for (int y = -64; y < 200; y++) {
			pos.set(x, y, z);
			net.minecraft.world.level.block.Block b = level.getBlockState(pos).getBlock();
			net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b);
			if (id.getNamespace().equals(ElementalWeaponsMod.MOD_ID)) counts.merge(id.getPath(), 1, Integer::sum);
		}
		String biome = level.getBiome(new net.minecraft.core.BlockPos(0, 64, 0)).getRegisteredName();
		boolean ok = counts.getOrDefault("aether_stone", 0) > 100000 && counts.keySet().stream().anyMatch(k -> k.endsWith("_ore"));
		if (!ok) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} WORLD 스폰 바이옴={} 블록={}", ok ? "OK  " : "FAIL", biome, counts);
	}

	/** 일반 몹/동물/상인: 소환 → 몇 틱 진행 → 상인 거래 목록 확인 */
	private static void checkGear() {
		net.minecraft.world.item.ItemStack w = new net.minecraft.world.item.ItemStack(com.elementalweapons.item.ModItems.WEAPONS.get(com.elementalweapons.item.Element.FIRE).get(com.elementalweapons.item.WeaponType.SWORD));
		double before = com.elementalweapons.item.Enhancement.multiplier(w);
		com.elementalweapons.item.Enhancement.apply(w, 3);
		double after = com.elementalweapons.item.Enhancement.multiplier(w);
		int gear = com.elementalweapons.item.ModGear.ITEMS.size();
		boolean ok = before == 1.0 && Math.abs(after - 2.2) < 1e-6 && gear == 18;
		if (!ok) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} GEAR 장비 {}종, 강화 배율 {} -> {}", ok ? "OK  " : "FAIL", gear, before, after);
	}

	/** 다시 전직할 때: 예전 무기는 남지 않고, 같은 직업이면 강화가 새 무기로 옮겨지는지 */
	private static void checkReclaim(ServerLevel level) {
		var el = com.elementalweapons.item.Element.values();
		var p = net.fabricmc.fabric.api.entity.FakePlayer.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("ew-reclaim".getBytes()), "ew_reclaim"));
		int bad = 0;
		StringBuilder out = new StringBuilder();
		for (var t : com.elementalweapons.item.WeaponType.values()) {
			var inv = p.getInventory();
			inv.clearContent();
			int cls = t.playerClass().ordinal();
			var other = t == com.elementalweapons.item.WeaponType.STAFF ? com.elementalweapons.item.WeaponType.BOW : com.elementalweapons.item.WeaponType.STAFF;
			com.elementalweapons.growth.ModGrowth.set(p, new com.elementalweapons.growth.Growth(20, 0, 0, 0, 0, 0, 0, 0));
			com.elementalweapons.growth.Evolution.reset(p);
			boolean time = t.plain(); String flag = t == com.elementalweapons.item.WeaponType.FANG ? "dragonlord" : t == com.elementalweapons.item.WeaponType.TESSERACT ? "spatialist" : t == com.elementalweapons.item.WeaponType.KEY ? "aeonist" : "chronomancer";   // 시간술사: 열지 않으면 고를 수 없고, 열면 속성 없이(빛 자리)
			var want = time ? com.elementalweapons.item.Element.LIGHT : el[2];
			if (time) { com.elementalweapons.chronos.TimeLife.set(p, flag, 0); com.elementalweapons.growth.Evolution.choose(p, cls, 2); if (com.elementalweapons.growth.ModGrowth.get(p).cls() == cls) { bad++; out.append(" 잠긴 레전더리 직업이 골라짐"); } com.elementalweapons.chronos.TimeLife.set(p, flag, 1); }
			var strong = new net.minecraft.world.item.ItemStack(com.elementalweapons.item.ModItems.get(el[1], t));
			com.elementalweapons.item.Enhancement.apply(strong, 7, 2);
			inv.setItem(3, new net.minecraft.world.item.ItemStack(com.elementalweapons.item.ModItems.get(el[0], t)));
			inv.setItem(5, strong);
			inv.setItem(12, new net.minecraft.world.item.ItemStack(com.elementalweapons.item.ModItems.get(el[1], other)));
			inv.setItem(20, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 9));
			com.elementalweapons.growth.Evolution.choose(p, cls, 2);
			int same = 0, wrong = 0, lv = -1;
			for (int i = 0; i < inv.getContainerSize(); i++) {
				var s = inv.getItem(i);
				if (!(s.getItem() instanceof com.elementalweapons.item.ElementalWeaponItem w)) continue;
				if (w.element() != want || w.type().playerClass() != t.playerClass()) wrong++;
				else if (w.type() == t) { same++; lv = com.elementalweapons.item.Enhancement.level(s); }
			}
			boolean ok = same == 1 && wrong == 0 && lv == 7 && inv.countItem(net.minecraft.world.item.Items.DIAMOND) == 9;
			if (!ok) { bad++; out.append(' ').append(t.id).append("(새 무기 ").append(same).append(", 남은 옛 무기 ").append(wrong).append(", 강화 ").append(lv).append(')'); }
		}
		p.getInventory().clearContent();
		if (bad > 0) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} RECLAIM 무기 {}종 다시 전직, 문제 {}종{}", bad == 0 ? "OK  " : "FAIL", com.elementalweapons.item.WeaponType.values().length, bad, out);
	}

	/** 용의 무덤 · 수호룡 · 마을 출입 금지 · 내 속성 결정 · +30 · 결투장 나뭇잎 · 레전더리 능력치 */
	private static void checkLegend(ServerLevel l) {
		var p = net.fabricmc.fabric.api.entity.FakePlayer.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("ew-legend".getBytes()), "ew_legend"));
		StringBuilder bad = new StringBuilder(com.elementalweapons.world.sky.DragonGrave.check());
		com.elementalweapons.growth.ModGrowth.set(p, new com.elementalweapons.growth.Growth(60, 0, 0, 0, 0, 0, 0, 0)); com.elementalweapons.growth.Evolution.reset(p);
		String al = com.elementalweapons.chronos.DragonAltar.trial(p); if (!al.isEmpty()) bad.append(" 제단:").append(al);
		bad.append(com.elementalweapons.world.sky.Topos.check()); com.elementalweapons.growth.Evolution.reset(p); al = com.elementalweapons.chronos.SpaceAltar.trial(p); if (!al.isEmpty()) bad.append(" 공간제단:").append(al);
		int tx = com.elementalweapons.world.sky.Topos.CX, tz = com.elementalweapons.world.sky.Topos.CZ;
		for (var i : com.elementalweapons.world.sky.SkyLayout.ISLANDS) if (Math.hypot(i.x - tx, i.z - tz) < i.r + 150) bad.append(" 토포스가 섬과 겹침 ").append((int) i.x).append(',').append((int) i.z);
		// 마을
		int cx = com.elementalweapons.world.sky.Chronos.CX, cz = com.elementalweapons.world.sky.Chronos.CZ, gx = com.elementalweapons.world.sky.DragonGrave.CX, gz = com.elementalweapons.world.sky.DragonGrave.CZ;
		double[][] in = {{0, 200, 0}, {cx, 172, cz}, {cx + 368, 180, cz}, {cx - 368, 168, cz}, {cx, 186, cz - 368}, {gx, 172, gz + 96}, {tx, 172, tz + 96}}, out = {{cx + 150, 172, cz}, {cx + 368, 180, cz + 90}, {gx, 172, gz - 14}, {tx, 172, tz - 14}, {500, 200, 500}};
		for (double[] q : in) if (!com.elementalweapons.world.sky.SafeTown.in(q[0], q[1], q[2])) bad.append(" 마을아님").append((int) q[0]).append(',').append((int) q[2]);
		for (double[] q : out) if (com.elementalweapons.world.sky.SafeTown.in(q[0], q[1], q[2])) bad.append(" 들판이마을").append((int) q[0]).append(',').append((int) q[2]);
		for (int i = 0; i < 2; i++) { var m = com.elementalweapons.mob.ModMobs.MOBS.get("scale_guard").create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND); double[] q = i == 0 ? in[0] : out[4]; m.setPos(q[0], q[1], q[2]); com.elementalweapons.world.sky.SafeTown.repel(m); if (m.isRemoved() != (i == 0)) bad.append(i == 0 ? " 마을에 남은 몹" : " 들판에서 사라진 몹"); m.discard(); }
		// 결정
		var all = com.elementalweapons.item.Element.values(); com.elementalweapons.growth.Evolution.choose(p, 1, 2); int see = 0;
		for (var e : all) if (com.elementalweapons.item.OwnCrystal.allowed(p, new net.minecraft.world.item.ItemStack(com.elementalweapons.item.Enhancement.crystalFor(e)))) { see++; if (e != all[2]) bad.append(" 남의결정").append(e); }
		if (see != 1) bad.append(" 내결정").append(see);
		if (!com.elementalweapons.item.OwnCrystal.allowed(p, new net.minecraft.world.item.ItemStack(com.elementalweapons.item.Enhancement.dust()))) bad.append(" 가루막힘");
		com.elementalweapons.growth.ModGrowth.applyStats(p); double hp = p.getMaxHealth(), ar = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
		com.elementalweapons.growth.Evolution.reset(p); com.elementalweapons.chronos.TimeLife.set(p, "dragonlord", 1); com.elementalweapons.growth.Evolution.choose(p, 14, 2); com.elementalweapons.growth.ModGrowth.applyStats(p);
		for (var e : all) if (com.elementalweapons.item.OwnCrystal.allowed(p, new net.minecraft.world.item.ItemStack(com.elementalweapons.item.Enhancement.crystalFor(e)))) bad.append(" 용제결정").append(e);
		if (p.getMaxHealth() < hp + 39 || p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) < ar + 9) bad.append(" 능력치 ").append(hp).append("->").append(p.getMaxHealth());
		var w = new net.minecraft.world.item.ItemStack(com.elementalweapons.item.ModItems.DRAGONFANG); com.elementalweapons.item.Enhancement.apply(w, com.elementalweapons.item.Enhancement.MAX);
		if (com.elementalweapons.item.Enhancement.level(w) != 30 || com.elementalweapons.item.Enhancement.crystalFor((com.elementalweapons.item.ElementalWeaponItem) w.getItem()) != com.elementalweapons.world.ModBlocks.item("dragon_scale") || com.elementalweapons.item.Enhancement.crystalFor((com.elementalweapons.item.ElementalWeaponItem) com.elementalweapons.item.ModItems.CLOCKHAND) != com.elementalweapons.world.ModBlocks.item("time_shard")) bad.append(" 강화");
		p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, w); float b0 = com.elementalweapons.skill.DragonArts.blood(p); for (int i = 0; i < 12; i++) com.elementalweapons.skill.DragonArts.boil(p, 5); if (com.elementalweapons.skill.DragonArts.blood(p) <= b0) bad.append(" 용혈 ").append(com.elementalweapons.skill.DragonArts.stacks(p));
		com.elementalweapons.growth.Evolution.reset(p); com.elementalweapons.chronos.TimeLife.set(p, "spatialist", 1); com.elementalweapons.growth.Evolution.choose(p, 15, 2); com.elementalweapons.growth.ModGrowth.applyStats(p);
		for (var e : all) if (com.elementalweapons.item.OwnCrystal.allowed(p, new net.minecraft.world.item.ItemStack(com.elementalweapons.item.Enhancement.crystalFor(e)))) bad.append(" 공간술사결정").append(e);
		if (com.elementalweapons.growth.ModGrowth.get(p).cls() != 15 || p.getMaxHealth() < hp + 39 || com.elementalweapons.item.Enhancement.crystalFor((com.elementalweapons.item.ElementalWeaponItem) com.elementalweapons.item.ModItems.TOPOS) != com.elementalweapons.world.ModBlocks.item("space_shard")) bad.append(" 공간술사 ").append(p.getMaxHealth());
		// 시공술사: 마법 판정, 힘·마력 두 계수를 모두 받음, 에온, 시험, 두 캐릭터 합치기
		bad.append(com.elementalweapons.world.sky.Aeon.check()).append(com.elementalweapons.chronos.AeonTrial.trial(p)).append(com.elementalweapons.growth.Fusion.trial(p));
		for (int c : new int[]{13, 15, 16}) {
			com.elementalweapons.growth.ModGrowth.set(p, new com.elementalweapons.growth.Growth(100, 0, 0, 0, 0, 0, 0, c)); float b1 = com.elementalweapons.growth.Legend.physical(p, false); double m1 = com.elementalweapons.growth.Legend.magical(p), g1 = com.elementalweapons.growth.Legend.bossGrowth(com.elementalweapons.growth.ModGrowth.get(p));
			com.elementalweapons.growth.ModGrowth.set(p, new com.elementalweapons.growth.Growth(100, 0, 0, 100, 100, 0, 0, c)); var gr = com.elementalweapons.growth.ModGrowth.get(p);
			if (!gr.playerClass().arcane() || com.elementalweapons.growth.Legend.physical(p, false) <= b1 || com.elementalweapons.growth.Legend.magical(p) <= m1 || Math.abs(com.elementalweapons.growth.Legend.bossGrowth(gr) - gr.meleeBossBonus() - gr.staffBossBonus()) > 1e-6 || Math.abs(g1 - 2) > 1e-6) bad.append(" 두계수").append(c);
		}
		for (var it : new net.minecraft.world.item.Item[]{com.elementalweapons.item.ModItems.CLOCKHAND, com.elementalweapons.item.ModItems.TOPOS, com.elementalweapons.item.ModItems.AEON_KEY}) { var dt = new net.minecraft.world.item.ItemStack(it).get(net.minecraft.core.component.DataComponents.DAMAGE_TYPE); if (dt == null) bad.append(" 물리판정 ").append(it); }
		bad.append(com.elementalweapons.world.sky.ArenaSweep.trial(l));
		if (bad.length() > 0) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} LEGEND 용의 무덤·수호룡·토포스·파수자·마을 출입·내 결정·+30·결투장·능력치{}", bad.length() == 0 ? "OK  " : "FAIL", bad);
	}

	/** 크로노스 설계 · 오늘의 의뢰 · 회중시계 · 새 제작법 */
	private static void checkTime(ServerLevel level) {
		var p = net.fabricmc.fabric.api.entity.FakePlayer.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("ew-time".getBytes()), "ew_time"));
		StringBuilder bad = new StringBuilder();
		var d = new com.elementalweapons.world.sky.ChronosDesign(); d.build();
		bad.append(com.elementalweapons.world.sky.Chronos.check(d));
		com.elementalweapons.growth.ModGrowth.set(p, new com.elementalweapons.growth.Growth(60, 0, 0, 0, 0, 0, 0, 0));
		String q = com.elementalweapons.trial.DailyQuests.trial(p); if (!q.isEmpty()) bad.append(" 의뢰:").append(q);
		String rp = com.elementalweapons.growth.Reports.trial(p); if (!rp.isEmpty()) bad.append(" 문제제기:").append(rp);
		String ch = com.elementalweapons.growth.Characters.trial(); if (!ch.isEmpty()) bad.append(" 캐릭터칸:").append(ch);
		p.getInventory().clearContent();
		String tl = com.elementalweapons.chronos.TimeLife.trial(level, p); if (!tl.isEmpty()) bad.append(" 놀이:").append(tl);
		bad.append(com.elementalweapons.item.Trinkets.watchTrial(level, p));
		for (String r : new String[]{"escapel_summon", "chrono_summon", "chrono_watch", "valkar_summon", "ossarion_summon", "mobius_summon", "penrose_summon", "aeterna_summon"}) {
			var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, ElementalWeaponsMod.id(r));
			if (level.getServer().getRecipeManager().byKey(key).isEmpty()) bad.append(" 제작법:").append(r);
		}
		if (bad.length() > 0) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} CHRONOS 도시·의뢰·회중시계·제작법·문제 제기·캐릭터 15칸{}", bad.length() == 0 ? "OK  " : "FAIL", bad);
	}

	/** 마을 광산: 걸어서 오갈 수 있는지, 장치·특산 광물·장인 거래가 되는지 */
	private static void checkMines(ServerLevel level) {
		var p = net.fabricmc.fabric.api.entity.FakePlayer.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("ew-mine".getBytes()), "ew_mine"));
		int bad = 0;
		StringBuilder out = new StringBuilder();
		for (int rg = 0; rg < 7; rg++) {
			int[] c = com.elementalweapons.world.sky.TownMines.check(rg);
			String t = com.elementalweapons.world.sky.TownMines.trial(level, p, rg);
			boolean ok = c[1] * 2 > c[0] && c[2] == 1 && c[4] <= -30 && c[5] == 0 && t.startsWith("ok");
			if (!ok) bad++;
			out.append("\n   ").append(com.elementalweapons.world.sky.TownMines.NAME[rg]).append(ok ? " ok" : " FAIL").append(" 광맥 ").append(c[1]).append('/').append(c[0]).append(", 깊이 ").append(c[4]).append(", ").append(t);
		}
		p.removeAllEffects();
		String tr = com.elementalweapons.item.Trinkets.trial(level, p);
		if (!tr.isEmpty()) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} TRINKETS 장신구 8종{}", tr.isEmpty() ? "OK  " : "FAIL", tr);
		if (bad > 0) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} MINES 문제 {}곳{}", bad == 0 ? "OK  " : "FAIL", bad, out);
	}

	/** 카타나 납도: 정해진 때에 거두고 뽑는지 (칸마다 한 틱) */
	private static final StringBuilder KATANA = new StringBuilder();
	private static void want(String what, boolean ok) { if (!ok) KATANA.append(' ').append(what); }
	private static void checkKatana(ServerLevel level, int t) {
		var p = net.fabricmc.fabric.api.entity.FakePlayer.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("ew-katana".getBytes()), "ew_katana"));
		var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
		var katana = new net.minecraft.world.item.ItemStack(com.elementalweapons.item.ModItems.get(com.elementalweapons.item.Element.WATER, com.elementalweapons.item.WeaponType.KATANA));
		if (t == 0) { p.setPos(20, 200, 20); p.setItemInHand(hand, katana); }
		p.tickCount = 5000 + t;
		if (t == 60 || t == 90 || t == 100 || t == 110) com.elementalweapons.skill.SamuraiArts.swung(p);   // 빗나감, 그리고 이어서 휘두름
		if (t == 170 || t == 230) {   // 170: 한 방에 쓰러뜨림, 230: 버티는 적을 때림
			var m = EntityTypes.IRON_GOLEM.create(level, EntitySpawnReason.COMMAND);
			m.snapTo(20.5, 200, 21.5); level.addFreshEntity(m);
			if (t == 170) m.setHealth(1);
			float before = m.getHealth();
			com.elementalweapons.skill.SamuraiArts.swung(p);
			m.hurtServer(level, level.damageSources().playerAttack(p), 10);
			if (t == 170) want("한방처치안됨", !m.isAlive()); else want("발도피해" + (before - m.getHealth()), Math.abs(before - m.getHealth() - 20) < 0.6);
			m.discard();
		}
		if (t == 290) { want("첫스킬배율", com.elementalweapons.skill.SamuraiArts.iai(p) == 1.5F); want("둘째스킬배율", com.elementalweapons.skill.SamuraiArts.iai(p) == 1F);
			com.elementalweapons.spell.SpellManager.add(new com.elementalweapons.spell.Spell(level, p) { @Override protected boolean update() { return age >= 60; } }); }
		if (t == 395) p.setItemInHand(hand, net.minecraft.world.item.ItemStack.EMPTY);
		if (t == 397) p.setItemInHand(hand, katana);
		boolean s = com.elementalweapons.skill.SamuraiArts.update(p);
		Boolean e = t < 38 ? Boolean.FALSE : t > 42 && t < 66 ? Boolean.TRUE : t > 70 && t < 148 ? Boolean.FALSE : t > 152 && t < 170 ? Boolean.TRUE
				: t >= 170 && t < 208 ? Boolean.FALSE : t > 212 && t < 230 ? Boolean.TRUE : t >= 230 && t < 268 ? Boolean.FALSE : t > 272 && t < 290 ? Boolean.TRUE
				: t >= 290 && t < 385 ? Boolean.FALSE : t > 392 && t < 395 ? Boolean.TRUE : t >= 395 ? Boolean.FALSE : null;
		if (e != null && e != s) KATANA.append(' ').append(t).append(s ? "틱에 거둠" : "틱에 뽑힘");
		if (t < 400) return;
		p.setItemInHand(hand, net.minecraft.world.item.ItemStack.EMPTY);
		if (KATANA.length() > 0) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} KATANA 납도·발도{}", KATANA.length() == 0 ? "OK  " : "FAIL", KATANA.length() > 400 ? KATANA.substring(0, 400) : KATANA);
	}

	private static com.elementalweapons.mob.SkyDragon dragon;
	private static final ItemEntity[] PULL = new ItemEntity[4];
	private static final StringBuilder DM = new StringBuilder();
	/** 용: 내리면 바로 둥지로. 자력: 가까운 것만 끌려와 주워지고, 먼 것·내가 버린 것·가방이 가득 찬 때는 그대로 */
	// ---------------- 시간술사
	private static net.minecraft.server.level.ServerPlayer CP; private static final StringBuilder CHRONO = new StringBuilder(); private static final List<net.minecraft.world.entity.Mob> CM = new ArrayList<>(); private static net.minecraft.world.entity.projectile.arrow.Arrow CA; private static float chp;
	private static void cwant(String what, boolean ok) { if (!ok) CHRONO.append(' ').append(what); }
	private static float csum() { float s = 0; for (var m : CM) s += m.getHealth(); return s; }
	private static void cmobs(ServerLevel l) {
		for (var m : CM) m.discard(); CM.clear();
		for (int i = -1; i <= 1; i++) { var m = EntityTypes.HUSK.create(l, EntitySpawnReason.COMMAND); m.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED); m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000); m.setHealth(1000); m.setPersistenceRequired(); m.snapTo(40.5 + i * 1.5, 291, 47.5); l.addFreshEntity(m); CM.add(m); }
		chp = csum();
	}
	/** 해금·평타·황금 시계·정지·모래시계·되감기·궁극기가 실제로 맞고, 멈춘 적이 다시 풀리는지 */
	private static void checkChrono(ServerLevel l, int t) {
		if (t == 0) {
			for (int x = 24; x <= 56; x++) for (int z = 30; z <= 62; z++) l.setBlock(new net.minecraft.core.BlockPos(x, 290, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
			CP = net.fabricmc.fabric.api.entity.FakePlayer.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("ew-chrono".getBytes()), "ew_chrono"));
			CP.setPos(40.5, 291, 40.5); CP.setYRot(0); CP.setXRot(4); CP.setOnGround(true);
			com.elementalweapons.growth.ModGrowth.set(CP, new com.elementalweapons.growth.Growth(60, 0, 0, 0, 0, 0, 0, 0)); com.elementalweapons.growth.Evolution.reset(CP); CP.getInventory().clearContent(); com.elementalweapons.chronos.TimeLife.set(CP, "chronomancer", 1);
			com.elementalweapons.growth.Evolution.choose(CP, 13, 2); cwant("전직", com.elementalweapons.growth.ModGrowth.get(CP).cls() == 13);
			CP.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.elementalweapons.item.ModItems.CLOCKHAND)); cmobs(l);
		}
		if (t > 420 || CP == null) return;
		if (t % 2 == 0 && t < 412) com.elementalweapons.skill.ChronoArts.remember(CP);
		if (t >= 4 && t < 60 && t % 11 == 4) com.elementalweapons.skill.Combo.swing(CP);
		if (t == 64) { cwant("평타(시각 " + com.elementalweapons.skill.ChronoArts.hour(CP) + ")", com.elementalweapons.skill.ChronoArts.hour(CP) >= 4 && csum() < chp); cmobs(l); com.elementalweapons.spell.ElementSkills.cast(com.elementalweapons.item.WeaponType.CLOCK, com.elementalweapons.item.Element.LIGHT, l, CP); }
		if (t == 152) {
			cwant("황금 시계", csum() < chp - 60); cmobs(l); CA = new net.minecraft.world.entity.projectile.arrow.Arrow(l, 40.5, 293, 48.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null); CA.setDeltaMovement(.05, 0, 0); l.addFreshEntity(CA);
			com.elementalweapons.skill.Skills.cast(CP, 2);
		}
		if (t == 166) cwant("정지(멈춤 " + com.elementalweapons.skill.ChronoArts.held() + ")", com.elementalweapons.skill.ChronoArts.held() == 3 && CM.stream().allMatch(net.minecraft.world.entity.Mob::isNoAi) && CA.isAlive() && CA.getDeltaMovement().lengthSqr() < 1e-6);
		if (t == 212) { for (var m : CM) m.discard(); CM.clear(); }                 // 멈춘 채 사라져도 문제없는지 (보스 점검이 이때 몹을 치움)
		if (t == 240) { cwant("정지 풀림 " + com.elementalweapons.skill.ChronoArts.held(), com.elementalweapons.skill.ChronoArts.held() == 0 && !CA.isAlive()); cmobs(l); com.elementalweapons.spell.GrandSkill.cast(l, CP, com.elementalweapons.item.Element.LIGHT, com.elementalweapons.spell.GrandSkill.CHRONO); }
		if (t == 300) cwant("궁극기 붙잡기", CM.stream().allMatch(net.minecraft.world.entity.Mob::isNoAi));
		if (t == 408) { cwant("궁극기 피해 " + (chp - csum()), csum() < chp - 300); CP.setHealth(6); com.elementalweapons.skill.Skills.cast(CP, 0); }
		if (t == 419) { cwant("되감기 회복 " + CP.getHealth(), CP.getHealth() > 8); com.elementalweapons.skill.Skills.cast(CP, 1); cwant("가속", CP.hasEffect(net.minecraft.world.effect.MobEffects.SPEED)); }
		if (t == 420) {
			boolean ok = CHRONO.isEmpty(); if (!ok) failures++;
			ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} CHRONO 시간술사 해금·평타·황금 시계·정지·궁극기·되감기·가속{}", ok ? "OK  " : "FAIL", ok ? "" : " 문제:" + CHRONO);
			for (var m : CM) m.discard(); for (int x = 24; x <= 56; x++) for (int z = 30; z <= 62; z++) l.removeBlock(new net.minecraft.core.BlockPos(x, 290, z), false);
		}
	}

	private static void checkDragonMagnet(ServerLevel level, int t) {
		var p = net.fabricmc.fabric.api.entity.FakePlayer.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("ew-magnet".getBytes()), "ew_magnet"));
		var nest = new net.minecraft.core.BlockPos(-30, 220, -30);
		var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
		if (t == 0) {
			for (int x = 0; x <= 24; x++) for (int z = -2; z <= 2; z++) level.setBlock(new net.minecraft.core.BlockPos(-40 + x, 299, 30 + z), stone, 3);
			level.setBlock(new net.minecraft.core.BlockPos(-37, 300, 30), stone, 3);   // 턱
			p.getInventory().clearContent();
			p.setPos(-39.5, 300, 30.5);
			dragon = com.elementalweapons.mob.ModMobs.SKY_DRAGON.create(level, EntitySpawnReason.COMMAND);
			dragon.snapTo(-20, 212, -10); dragon.setHome(nest); level.addFreshEntity(dragon);
			// 시험용 플레이어는 실제로 올라타지는 못해서, 주인만 정해지고 바로 내린 상태가 됨
			dragon.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
		}
		if (t == 7) DM.append(dragon.isRemoved() || dragon.blockPosition().distSqr(nest) < 9 ? "" : " 용이안돌아감" + dragon.blockPosition());
		if (t == 8) dragon.discard();
		var it = new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.DIAMOND, net.minecraft.world.item.Items.EMERALD, net.minecraft.world.item.Items.GOLD_INGOT, net.minecraft.world.item.Items.IRON_INGOT};
		if (t == 10) for (int i = 0; i < 3; i++) {   // 0: 턱 너머 4칸, 1: 12칸 밖, 2: 내가 버린 것
			PULL[i] = new ItemEntity(level, i == 1 ? -27.5 : -35.5, 300.2, 30.5, new net.minecraft.world.item.ItemStack(it[i], 3), 0, 0, 0);
			if (i == 2) PULL[i].setThrower(p);
			level.addFreshEntity(PULL[i]);
		}
		if (t == 50) {
			DM.append(p.getInventory().countItem(it[0]) == 3 ? "" : " 안끌려옴" + PULL[0].position()).append(PULL[1].isAlive() && PULL[1].getX() > -28 ? "" : " 먼것이끌려옴").append(PULL[2].isAlive() && PULL[2].getX() > -36 ? "" : " 버린것이끌려옴");
			for (int i = 0; i < 36; i++) p.getInventory().setItem(i, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 64));
			PULL[3] = new ItemEntity(level, -35.5, 300.2, 31.5, new net.minecraft.world.item.ItemStack(it[3], 1), 0, 0, 0);
			level.addFreshEntity(PULL[3]);
		}
		if (t >= 10) com.elementalweapons.item.ItemMagnet.pull(level, List.of(p));
		if (t < 70) return;
		DM.append(PULL[3].isAlive() && PULL[3].getX() > -36 ? "" : " 가득찼는데끌려옴");
		for (ItemEntity e : PULL) e.discard();
		p.getInventory().clearContent();
		if (DM.length() > 0) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} DRAGON 용 돌아가기·아이템 자력{}", DM.length() == 0 ? "OK  " : "FAIL", DM);
	}

	private static void checkMobs(ServerLevel level) {
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 20, 20);
		List<EntityType<? extends net.minecraft.world.entity.Mob>> types = new ArrayList<>(com.elementalweapons.mob.ModMobs.MOBS.values());
		types.add(com.elementalweapons.mob.ModMobs.FLUFFLE);
		types.add(com.elementalweapons.mob.ModMobs.HORNED_DEER);
		int ok = 0;
		for (EntityType<? extends net.minecraft.world.entity.Mob> t : types) {
			net.minecraft.world.entity.Mob m = t.create(level, EntitySpawnReason.COMMAND);
			m.snapTo(20.5, y + 1, 20.5);
			level.addFreshEntity(m);
			for (int i = 0; i < 40; i++) m.tick();
			m.kill(level);
			ok++;
		}
		com.elementalweapons.mob.ElementalMerchant merchant = com.elementalweapons.mob.ModMobs.MERCHANT.create(level, EntitySpawnReason.COMMAND);
		merchant.snapTo(22.5, y + 1, 22.5);
		level.addFreshEntity(merchant);
		int offers = merchant.getOffers().size();
		merchant.discard();
		boolean pass = ok == types.size() && offers >= 10;
		if (!pass) failures++;
		ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} MOBS 몹 {}종 소환/진행/처치, 상인 거래 {}개", pass ? "OK  " : "FAIL", ok, offers);
	}

	private static void step(ServerLevel level, EntityType<? extends ElementalBoss> type, int k) {
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0);
		if (k == 0) {
			patterns.clear();
			boss = type.create(level, EntitySpawnReason.COMMAND);
			boss.snapTo(0.5, y + 4, 0.5);
			level.addFreshEntity(boss);
			if (dummy == null || !dummy.isAlive()) {
				dummy = EntityTypes.HUSK.create(level, EntitySpawnReason.COMMAND);
				if (dummy != null) dummy.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				dummy.setPermanentlyInvulnerable(true);
				level.addFreshEntity(dummy);
			}
			dummy.snapTo(8.5, y, 0.5);
			boss.debugForcedTarget = dummy;
		}
		if (boss.isAlive()) {
			String st = boss.debugState;
			int i = st.indexOf("pattern=");
			if (i >= 0) {
				int end = st.indexOf(" rest=", i);
				String pn = st.substring(i + 8, end < 0 ? st.length() : end);
				if (!pn.equals("-")) patterns.add(pn);
			}
		}
		if (k == 70) boss.debugDamage(level, boss.getBigHealth() / 2);
		if (k == 140) boss.debugDamage(level, boss.getBigHealth() * 6 / 10);
		if (k == 200) boss.debugDamage(level, Long.MAX_VALUE / 4);
		if (k == 215) {
			AABB box = new AABB(-60, -64, -60, 60, 520, 60);
			List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, box);
			boolean ok = !boss.isAlive() && !drops.isEmpty() && boss.debugAiSteps > 100;
			if (!ok) failures++;
			ElementalWeaponsMod.LOGGER.info("[SELFTEST] {} {} | AI={} 페이즈={} 드롭={} 패턴={}", ok ? "OK  " : "FAIL",
					EntityType.getKey(type), boss.debugAiSteps, boss.getPhase(), drops.size(), patterns);
			for (ItemEntity it : drops) it.discard();
			// 소환된 부하 정리
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != dummy && !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
		}
	}
}
