package com.elementalweapons.client;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.boss.ModEntities;
import com.elementalweapons.client.growth.GrowthScreen;
import com.elementalweapons.growth.Growth;
import com.elementalweapons.growth.ModGrowth;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ModGear;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.world.ModBlocks;

/**
 * 자동 스크린샷 (GitHub Actions 전용, 환경변수 EW_SHOTS=1).
 * 실제 게임 클라이언트로 세계에 들어가 HUD·성장 창·몹·보스 화면을 찍고 종료.
 */
public final class ShotHarness {
	private ShotHarness() {}

	private static int t = -1;
	private static double baseX, baseY, baseZ;
	private static final List<EntityType<?>> SUBJECTS = new ArrayList<>();
	private static Entity current;
	private static final int WEAP_START = 545, ENT_START = 1220, ENT_STEP = 70;
	private static final List<Entity> gallery = new ArrayList<>();

	public static void initialize() {
		if (!"1".equals(System.getenv("EW_SHOTS"))) return;
		ElementalWeaponsMod.LOGGER.info("[SHOTS] 활성화");
		ClientTickEvents.END_CLIENT_TICK.register(ShotHarness::tick);
	}

	private static void log(String s) { ElementalWeaponsMod.LOGGER.info("[SHOTS] " + s); }

	private static void shot(Minecraft mc, String name) {
		Screenshot.grab(mc.gameDirectory, name + ".png", mc.gameRenderer.mainRenderTarget(), 1, msg -> log(name + " -> " + msg.getString()));
	}

	/** v4.15 확인: 속성별 갑옷 색·장식 (3인칭 정면·뒤) */
	private static final int[][] GAL = {   // 종류, 속성, 앞뒤 기울기, 옆에서 보기
			{0, 1, 0, 0}, {1, 0, 0, 1}, {2, 5, 0, 0}, {3, 3, 0, 1}, {4, 4, 0, 1}, {5, 5, 0, 0}, {6, 2, 0, 0},
			{7, 1, 0, 0}, {7, 0, 0, 0}, {8, 2, -60, 1}, {9, 3, 0, 0}, {10, 4, 8, 0}, {11, 5, 0, 0}};
	private static final java.util.List<com.elementalweapons.spell.GrandVisual> GV = new java.util.ArrayList<>();
	private static void classTest(Minecraft mc, IntegratedServer server, int f) {
		if (f == 5) server.execute(() -> { try { ServerPlayer p = sp(server);
			p.getInventory().clearContent();
			for (int i = 0; i < 16; i++) { var it = com.elementalweapons.growth.CoreForge.core(i); if (it != null) p.getInventory().add(new ItemStack(it, i % 4 == 0 ? 20 : i % 3 + 1)); }
			double hp0 = p.getMaxHealth();
			for (int k = 0; k < 6; k++) com.elementalweapons.growth.CoreForge.upgradeForTest(p, 2);
			com.elementalweapons.growth.CoreForge.upgradeForTest(p, 0);
			com.elementalweapons.growth.CoreForge.upgradeForTest(p, 15);
			com.elementalweapons.growth.ModGrowth.applyStats(p);
			log("[CORE] 마리나 단계=" + com.elementalweapons.growth.CoreForge.level(p, 2) + " 체력 " + hp0 + " → " + p.getMaxHealth()
					+ " 남은 마리나 핵=" + com.elementalweapons.growth.CoreForge.count(p, com.elementalweapons.growth.CoreForge.core(2)));
			} catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 핵 강화 오류", ex); } });
		if (f == 20) mc.gui.setScreen(new com.elementalweapons.client.growth.GrowthScreen());
		if (f == 50) shot(mc, "92a_core_forge");
		if (f == 52) { com.elementalweapons.client.growth.GrowthScreen.coreMode = true; }
		if (f == 70) shot(mc, "92b_core_forge_open");
		if (f == 72) { com.elementalweapons.client.growth.GrowthScreen.coreMode = false; mc.gui.setScreen(null); }
	}

	private static long lastXp;

	private static ServerPlayer sp(IntegratedServer s) { return s.getPlayerList().getPlayers().get(0); }

	private static int idle = 0;

	private static void tick(Minecraft mc) {
		if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) {
			idle++;
			net.minecraft.client.gui.screens.Screen sc = mc.gui.screen();
			if (idle % 200 == 0) {
				StringBuilder sb = new StringBuilder();
				if (sc != null) for (var c : sc.children()) if (c instanceof net.minecraft.client.gui.components.AbstractWidget w) sb.append("[").append(w.getMessage().getString()).append("] ");
				log("대기 " + idle + " 화면=" + (sc == null ? "없음" : sc.getClass().getName()) + " 버튼=" + sb);
			}
			if (idle == 300 || idle == 1100) shot(mc, "00_debug_" + idle);
			if (idle % 100 == 50 && sc instanceof net.minecraft.client.gui.screens.BackupConfirmScreen) {
				int n = 0;
				for (var c : sc.children()) {
					if (c instanceof net.minecraft.client.gui.components.Button b && ++n == 2) {
						log("실험적 설정 경고 → '" + b.getMessage().getString() + "' 클릭");
						b.onPress(new net.minecraft.client.input.KeyEvent(257, 0, 0));
						break;
					}
				}
			}
			return;
		}
		IntegratedServer server = mc.getSingleplayerServer();
		t++;
		if (FOCUS && t > 60) {
			try { focus(mc, server, t - 60); } catch (Throwable e) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 오류 f=" + (t - 60), e); }
			return;
		}
		try {
			if (t == 40) {
				SUBJECTS.addAll(ModMobs.MOBS.values());
				SUBJECTS.add(ModMobs.FLUFFLE); SUBJECTS.add(ModMobs.HORNED_DEER); SUBJECTS.add(ModMobs.MERCHANT); SUBJECTS.add(ModMobs.SAGE);
				SUBJECTS.add(ModEntities.VOLTRA);
				SUBJECTS.addAll(ModEntities.BOSSES.values());
				server.execute(() -> setup(server));
			}
			if (t > 45 && t < 300) look(mc, 0, 6);
			if (t == 270 || t == 285) server.execute(() -> ModGrowth.addXp(sp(server), 25));
			if (t == 300) shot(mc, "01_hud");
			if (t == 320) server.execute(() -> ModGrowth.addXp(sp(server), Growth.need(24)));
			if (t == 334) shot(mc, "02_levelup");
			if (t == 400) mc.gui.setScreen(new GrowthScreen());
			if (t == 425) shot(mc, "03_growth_screen");
			if (t == 426) mc.gui.setScreen(new com.elementalweapons.client.skill.EvolveScreen());
			if (t == 442) shot(mc, "03b_class_select");
			if (t == 443) mc.gui.setScreen(new com.elementalweapons.client.growth.SageScreen());
			if (t == 445) shot(mc, "03c_sage");
			if (t == 448) {
				mc.gui.setScreen(null);
				server.execute(() -> {
					ServerPlayer p = sp(server);
					p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModGear.ITEMS.get("orichalcum_helmet")));
					p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModGear.ITEMS.get("orichalcum_chestplate")));
					p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModGear.ITEMS.get("orichalcum_leggings")));
					p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModGear.ITEMS.get("orichalcum_boots")));
				});
				mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			}
			if (t == 470) shot(mc, "04_player_armor_staff");
			if (t == 475) mc.options.setCameraType(CameraType.FIRST_PERSON);
			if (t == 480) server.execute(() -> sp(server).setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(WeaponType.GREATSWORD))));
			if (t == 500) shot(mc, "05_firstperson_greatsword");
			if (t == 505) server.execute(() -> sp(server).setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.LIGHT).get(WeaponType.STAFF))));
			if (t == 515) shot(mc, "06_firstperson_light_staff");
			if (t == 516) server.execute(() -> { ServerPlayer p = sp(server);
				p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.LIGHT).get(WeaponType.SWORD)));
				p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(WeaponType.SHIELD))); });
			if (t == 530) shot(mc, "06b_firstperson_sword_shield");
			if (t == 531) server.execute(() -> { ServerPlayer p = sp(server);
				p.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
				p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.WATER).get(WeaponType.BOOK))); });
			if (t == 543) shot(mc, "06c_firstperson_book");
			if (t == WEAP_START) server.execute(() -> showcase(server));
			if (t > WEAP_START && t < WEAP_START + 120) look(mc, 0, -14);

			if (t == WEAP_START + 80) shot(mc, "07_showcase_wall");
			if (t == WEAP_START + 85) server.execute(() -> sp(server).teleportTo(baseX, baseY + 2, baseZ + 5.5));
			if (t == WEAP_START + 110) shot(mc, "07b_showcase_close");
			if (t == WEAP_START + 111) server.execute(() -> sp(server).teleportTo(baseX + 12.5, baseY + 1.5, baseZ + 5.5));
			if (t > WEAP_START + 111 && t < WEAP_START + 130) look(mc, 0, -8);
			if (t == WEAP_START + 128) shot(mc, "07c_tier_wall");
			if (t == WEAP_START + 131) { server.execute(() -> { sp(server).teleportTo(baseX, baseY, baseZ); for (Entity e : gallery) e.discard(); gallery.clear(); }); }
			if (t >= 1020 && t < 1020 + 7 * 25) {
				int k = (t - 1020) / 25, ph = (t - 1020) % 25;
				Element el = Element.values()[k];
				if (ph == 0) server.execute(() -> sp(server).setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(el).get(k % 2 == 0 ? WeaponType.SWORD : WeaponType.GREATSWORD))));
				if (ph > 0) look(mc, 0, 25);
				if (ph == 22) shot(mc, "08_aura_" + el.name().toLowerCase());
			}
			if (t >= ENT_START) {
				int idx = (t - ENT_START) / ENT_STEP, k = (t - ENT_START) % ENT_STEP;
				if (idx >= SUBJECTS.size()) {
					int tt = t - (ENT_START + SUBJECTS.size() * ENT_STEP);
					townScenes(mc, server, tt);
					return;
				}
				EntityType<?> type = SUBJECTS.get(idx);
				if (k == 0) server.execute(() -> spawn(server, type));
				if (k > 0 && current != null) aim(mc, current);
				if (k == 50) shot(mc, String.format("%02d_%s", 10 + idx, BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()));
				if (k == 60) server.execute(() -> { if (current != null) current.discard(); current = null; });
			}
		} catch (Throwable e) {
			ElementalWeaponsMod.LOGGER.error("[SHOTS] 오류 t=" + t, e);
		}
	}

	// ================= v4.1: 천공성 · 용 · 가게 주인 · 지역 마을 =================
	private static final boolean FOCUS = true;
	private static SkyDragon_ ride;
	private record SkyDragon_(net.minecraft.world.entity.Entity e) {}

	private static double[] lotView(com.elementalweapons.world.sky.Capital.Kind kind, int floor, double off, double up) {
		for (var l : com.elementalweapons.world.sky.Capital.LOTS) if (l.kind() == kind && l.floor() == floor) {
			double d = Math.hypot(l.x(), l.z()), ux = -l.x() / d, uz = -l.z() / d;
			return new double[]{l.x() + ux * off - uz * 5, l.y() + up, l.z() + uz * off + ux * 5, l.x(), l.y() + 3, l.z(), 6000};
		}
		return new double[]{0, 200, 100, 0, 171, 0, 6000};
	}

	private static double[][] focusScenes() {
		var C = com.elementalweapons.world.sky.Capital.class;
		int[] FY = com.elementalweapons.world.sky.Capital.FY;
		java.util.List<double[]> L = new java.util.ArrayList<>();
		L.add(new double[]{100, 225, 115, 0, 212, 0, 6000});                        // 0 천공성 전경 (지형 불러오기용)
		L.add(new double[]{0, 200, 165, 0, 220, 0, 6000});                          // 1 남쪽 정면
		L.add(new double[]{14, FY[0] + 6, 46, 0, FY[0] + 8, 0, 6000});              // 2 1층 광장과 탑
		L.add(new double[]{0, FY[0] + 14, 66, 0, FY[0] + 1, 108, 6000});            // 3 용의 둥지
		L.add(lotView(com.elementalweapons.world.sky.Capital.Kind.MARKET, 0, 24, 8));  // 4
		L.add(lotView(com.elementalweapons.world.sky.Capital.Kind.SMITH, 0, 22, 7));   // 5
		L.add(new double[]{70, FY[0] + 4, 20, 20, FY[1] - 6, 0, 6000});             // 6 윗층 밑면 (매달린 등불)
		L.add(new double[]{0, FY[1] + 10, 84, 0, FY[1] + 2, 0, 6000});              // 7 2층 전경
		L.add(lotView(com.elementalweapons.world.sky.Capital.Kind.FORGE, 1, 22, 6));   // 8
		L.add(lotView(com.elementalweapons.world.sky.Capital.Kind.ALCHEMY, 1, 16, 5)); // 9
		L.add(lotView(com.elementalweapons.world.sky.Capital.Kind.ENCHANT, 2, 18, 8)); // 10
		L.add(new double[]{0, FY[2] + 9, 68, 0, FY[2] + 2, 0, 6000});               // 11 3층
		L.add(lotView(com.elementalweapons.world.sky.Capital.Kind.RIFT_GATE, 3, 14, 6)); // 12 4층
		L.add(new double[]{0, FY[4] + 12, 58, 0, FY[4] + 10, 0, 6000});             // 13 5층 왕성
		L.add(new double[]{-30, 262, -130, -20, 230, -55, 6000});                   // 14 서북쪽: 바깥 큰 계단
		L.add(new double[]{120, 225, 120, 0, 215, 0, 18000});                       // 15 밤의 천공성
		return L.toArray(new double[0][]);
	}

	private static int scene = -1;

	private static void focus(Minecraft mc, IntegratedServer server, int f) {
		if (f < 100) { charTest(mc, server, f); return; }
		f -= 100;
		if (FX_ONLY) { if (f >= 70) fxDemo(mc, server, f - 70); return; }
		if (ULT_PART >= 0) { if (f >= 260) ultDemo(mc, server, f - 260); return; }
		if (ICE_ONLY) { if (f >= 260) iceDemo(mc, server, f - 260); return; }
		if (SHIELD_ONLY) { if (f >= 260) shieldDemo(mc, server, f - 260); return; }
		if (KATANA_ONLY) { if (f >= 260) katanaDemo(mc, server, f - 260); return; }
		if (SYM_ONLY) { if (f >= 260) symDemo(mc, server, f - 260); return; }
		if (EXCAL_ONLY) { if (f >= 260) excalDemo(mc, server, f - 260); return; }
		if (STANCE_ONLY) { if (f >= 260) stanceDemo(mc, server, f - 260); return; }
		if (LANCER_ONLY) { if (f >= 260) lancerDemo(mc, server, f - 260); return; }
		if (MOB_ONLY) { if (f >= 260) mobDemo(mc, server, f - 260); return; }
		if (MOTION_ONLY) { if (f >= 260) motionDemo(mc, server, f - 260); return; }
		if (GRAND_ONLY) { if (f >= 260) grandDemo(mc, server, f - 260); return; }
		if (JOINT_ONLY) { if (f >= 140) jointDemo(mc, server, f - 140); return; }
		if (REGROW_ONLY) { if (f >= 40) regrowDemo(mc, server, f - 40); return; }
		if (MINE_ONLY) { if (f >= 40) mineDemo(mc, server, f - 40); return; }
		if (ZXC_ONLY) { if (f >= 60) zxcDemo(mc, server, f - 60); return; }
		if (BOW_ONLY) { if (f >= 60) bowDemo(mc, server, f - 60); return; }
		if (CHAR_ONLY) { if (f == 5) { log("DONE"); mc.stop(); } return; }
		if (SKILLS_ONLY) f += BOSS_T;
		if (f < BOSS_T) { bossGallery(mc, server, f); return; }
		f -= BOSS_T;
		if (f < RC_T) { rightClickDemo(mc, server, f); return; }
		f -= RC_T;
		if (SKILLS_ONLY && f >= 0) { if (f == 5) { log("DONE"); mc.stop(); } return; }
		if (f < PAT_T) { patternDemo(mc, server, f); return; }
		f -= PAT_T;
		if (f < 70) {
			if (f == 0) server.execute(() -> { ServerPlayer p = sp(server);
				if (current != null) current.discard();
				Entity e = ModEntities.BOSSES.get("frost_giant").create(p.level(), EntitySpawnReason.COMMAND);
				e.snapTo(RX, RY, RZ + 9, 180, 0);
				if (e instanceof Mob m) m.setNoAi(true);
				p.level().addFreshEntity(e); current = e;
				p.teleportTo(RX + 8, RY + 5, RZ - 12); });
			if (f > 2 && current != null) lookAt(mc, RX - 0.5, RY + 1.5, RZ + 9 - 0.5);
			if (f == 20) server.execute(() -> { if (current instanceof com.elementalweapons.boss.ElementalBoss b) b.debugDamage((ServerLevel) b.level(), Long.MAX_VALUE / 4); });
			if (f == 26 || f == 34 || f == 48) shot(mc, "d_death_" + f);
			return;
		}
		f -= 70;
		if (f == 5) { log("DONE"); mc.stop(); }
	}

	// ---------------- 캐릭터 슬롯 ----------------
	private static String charState(ServerPlayer p) {
		var g = com.elementalweapons.growth.ModGrowth.get(p);
		return "Lv" + g.level() + " cls" + g.cls() + " el" + com.elementalweapons.growth.Evolution.element(p) + " 다이아" + p.getInventory().countItem(net.minecraft.world.item.Items.DIAMOND)
				+ " 위치 " + (int) p.getX() + "," + (int) p.getY() + "," + (int) p.getZ() + " 도전과제 " + advDone(p);
	}

	private static int advDone(ServerPlayer p) {
		int n = 0;
		for (var h : p.level().getServer().getAdvancements().getAllAdvancements())
			if (h.id().getNamespace().equals("elementalweapons") && p.getAdvancements().getOrStartProgress(h).isDone()) n++;
		return n;
	}

	// ---------------- 전투 연출 ----------------
	private static final WeaponType[] FXT = {WeaponType.SWORD, WeaponType.GREATSWORD, WeaponType.HAMMER, WeaponType.DAGGER, WeaponType.SCYTHE};
	private static final Element[] FXE = {Element.LIGHT, Element.FIRE, Element.ELECTRIC, Element.DARK, Element.WATER};
	private static void fxDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 70, idx = f / per, k = f % per;
		if (idx < FXT.length) {
			WeaponType wt = FXT[idx];
			if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
				if (idx == 0) {
					for (int dx = -10; dx <= 10; dx++) for (int dz = -10; dz <= 10; dz++) {
						lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
						for (int dy = 0; dy < 5; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
					}
					server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "attribute " + p.getScoreboardName() + " minecraft:camera_distance base set 4.5");
				}
				p.getAbilities().flying = false; p.onUpdateAbilities();
				p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0);
				ModGrowth.set(p, ModGrowth.get(p).withClass(wt.playerClass().ordinal()));
				p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(FXE[idx]).get(wt))); });
			if (k == 2) { mc.options.setCameraType(idx % 2 == 0 ? CameraType.THIRD_PERSON_FRONT : CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
			if (k > 2) look(mc, 35, idx % 2 == 0 ? -12 : 14);
			if (k == 5) shot(mc, "x" + idx + "_" + wt.id + "_0idle");
			// 세 번 휘두름 (콤보 1·2·3)
			int dur = switch (wt) { case DAGGER -> 7; case SWORD -> 10; case GREATSWORD -> 14; case HAMMER -> 15; default -> 13; };
			for (int sw = 0; sw < 3; sw++) {
				int at = 6 + sw * (dur + 4);
				if (k == at) { var an = mc.player.getMainHandItem().get(net.minecraft.core.component.DataComponents.ATTACK_ANIMATION); mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, an == null ? net.minecraft.world.item.component.SwingAnimation.DEFAULT : an, true); }
				if (k == at + Math.round(dur * 0.62F)) shot(mc, "x" + idx + "_" + wt.id + "_" + (sw + 1));
			}
			return;
		}
		int g = f - FXT.length * per;
		if (g == 0) server.execute(() -> sp(server).teleportTo(RX, RY, RZ));
		if (g == 2) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		if (g > 2) look(mc, 90, 10);
		if (g == 10) server.execute(() -> sp(server).teleportTo(RX + 7, RY, RZ));   // 순간 이동 → 잔상
		if (g == 12) shot(mc, "x8_ghost");
		if (g == 30) server.execute(() -> { ServerPlayer p = sp(server); com.elementalweapons.spell.Fx.launch(p, -1.6, 0.1, 0); });
		if (g == 32) shot(mc, "x9_dash");
		if (g == 48 && mc.gui.hud.isHidden()) mc.gui.hud.toggle();
		if (g == 50) server.execute(() -> { ServerPlayer p = sp(server); p.teleportTo(RX, RY, RZ - 8); p.setYRot(0);
			com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, Element.FIRE, com.elementalweapons.spell.GrandSkill.GIANT_HAMMER); });
		if (g > 50) look(mc, 0, 12);
		if (g == 62) shot(mc, "x10_cine");
		if (g == 82) shot(mc, "x11_cine_impact");
		if (g == 150) { log("DONE"); mc.stop(); }
	}

	// ---------------- 일반 몹 점검 ----------------
	private static final String[] MOB_IDS = {"volt_hound", "storm_caller", "cinder_imp", "ember_bat", "reef_crab", "tide_knight", "spore_shroom", "elder_treant", "storm_harpy", "zephyr_wolf", "void_bat", "bone_knight", "prism_golem", "seraph_wisp"};
	private static Entity mobCur;
	private static float mobHp0;
	private static void mobDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 150, idx = f / per, k = f % per;
		if (f == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			for (int dx = -16; dx <= 16; dx++) for (int dz = -16; dz <= 16; dz++) {
				lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
				for (int dy = 0; dy < 12; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
			}
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode survival " + p.getScoreboardName());
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "effect give " + p.getScoreboardName() + " minecraft:resistance infinite 4 true");
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "effect give " + p.getScoreboardName() + " minecraft:regeneration infinite 4 true");
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set midnight");
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(10);
		});
		if (idx >= MOB_IDS.length) { if (k == 5) { log("DONE"); mc.stop(); } return; }
		String id = MOB_IDS[idx];
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			if (mobCur != null) mobCur.discard();
			for (int bx = -3; bx <= 4; bx++) for (int bz = 6; bz <= 12; bz++) for (int dy = 0; dy < 4; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + bx, (int) RY + dy, (int) Math.floor(RZ) + bz), Blocks.AIR.defaultBlockState(), 3);
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setHealth(p.getMaxHealth());
			var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(com.elementalweapons.ElementalWeaponsMod.id(id));
			Entity e = type.create(lv, EntitySpawnReason.COMMAND);
			e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
			// 일부러 돌덩이 속에 소환 → 스스로 빠져나오는지
			for (int bx = -1; bx <= 2; bx++) for (int bz = 8; bz <= 10; bz++) for (int dy = 0; dy < 3; dy++)
				lv.setBlock(new BlockPos((int) Math.floor(RX) + bx, (int) RY + dy, (int) Math.floor(RZ) + bz), dy == 2 ? Blocks.STONE.defaultBlockState() : Blocks.STONE.defaultBlockState(), 3);
			e.snapTo(RX + 1, RY, RZ + 9, 180, 0);
			lv.addFreshEntity(e); mobCur = e; mobHp0 = p.getHealth();
			log("[MOB] spawn " + id + " ok=" + (e != null));
		});
		if (k == 2) { mc.options.setCameraType(CameraType.FIRST_PERSON); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2 && k < 200) look(mc, 0, 8);
		if (k % 4 == 1 && k < 80) server.execute(() -> { Entity e = mobCur; if (e instanceof net.minecraft.world.entity.LivingEntity le)
			log(String.format("[MOBD] %s t=%d hp=%.1f removed=%s reason=%s src=%s noGrav=%s vel=%s inWall=%s", id, k, le.getHealth(), le.isRemoved(), le.getRemovalReason(), le.getLastDamageSource() == null ? "-" : le.getLastDamageSource().getMsgId(), le.isNoGravity(), le.getDeltaMovement(), !le.level().noCollision(le)) + String.format(" pos=%.1f,%.1f,%.1f", le.getX(), le.getY(), le.getZ())); });
		if (k % 20 == 10 && k < 200) server.execute(() -> { ServerPlayer p = sp(server); Entity e = mobCur; if (e == null) return;
			String t = e instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null ? m.getTarget().getName().getString() : "-";
			log(String.format("[MOB] %s t=%d pos=%.1f,%.1f,%.1f dy=%.1f ground=%s alive=%s target=%s dist=%.1f pose=%d playerHurt=%s",
				id, k, e.getX(), e.getY(), e.getZ(), e.getY() - RY, e.onGround(), e.isAlive(), t, e.distanceTo(p),
				e instanceof com.elementalweapons.boss.PosedEntity pe ? pe.getAttackPose() : -1, p.hurtTime > 0 || p.getHealth() < mobHp0)); });
		if (k == 50 || k == 110) shot(mc, "m" + idx + "_" + id + "_" + k);
		if (k == 140) server.execute(() -> { Entity e = mobCur; if (e instanceof net.minecraft.world.entity.LivingEntity le) { le.hurtServer((ServerLevel) le.level(), le.damageSources().magic(), 10000); } });
		if (k == 146) shot(mc, "m" + idx + "_" + id + "_die" + k);
	}

	// ---------------- 동작 64가지 (보스·플레이어) ----------------
	private static final int[] BM = {0, 8, 20, 32, 62};
	private static final int[] PM = {4, 8, 13, 22, 301, 304, 62, 36, 51, 55};
	private static final List<Entity> mBoss = new ArrayList<>();
	private static void motionDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 46;
		if (f == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			for (int dx = -14; dx <= 14; dx++) for (int dz = -8; dz <= 22; dz++) {
				lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
				for (int dy = 0; dy < 10; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
			}
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0);
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set noon");
			String[] ids = ModEntities.BOSSES.keySet().toArray(new String[0]);
			int[] pick = {0, ids.length / 3, ids.length * 2 / 3};
			for (int i = 0; i < 3; i++) {
				Entity e = ModEntities.BOSSES.get(ids[pick[i]]).create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i - 1) * 7, RY, RZ + 13, 180, 0);
				if (e instanceof net.minecraft.world.entity.Mob m) { m.setNoAi(true); m.setYHeadRot(180); m.setYBodyRot(180); }
				lv.addFreshEntity(e); mBoss.add(e);
				log("[MOTION] boss " + ids[pick[i]]);
			}
		});
		if (f == 2) { mc.options.setCameraType(CameraType.FIRST_PERSON); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		int bossEnd = 60 + BM.length * per;
		if (f > 2 && f < bossEnd) look(mc, 0, -8);
		if (f >= 60 && f < bossEnd) {
			int i = (f - 60) / per, k = (f - 60) % per;
			if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); var bs = p.level().getEntitiesOfClass(com.elementalweapons.boss.ElementalBoss.class, p.getBoundingBox().inflate(40)); if (i == 0) log("[MOTION] live bosses " + bs.size()); for (var b : bs) b.playMotion(BM[i]); });
			int ticks = com.elementalweapons.client.anim.BossClips.ALL.get(BM[i]).ticks;
			if ((BM[i] == 20 || BM[i] == 8) && k >= 2 && k % 2 == 0) shot(mc, "seq" + BM[i] + "_" + (k < 10 ? "0" : "") + k);
			if (k == 2 + Math.round(ticks * 0.5F)) {
				com.elementalweapons.client.anim.BossClips.DEBUG = true;
				for (Entity ce : mc.level.entitiesForRendering()) if (ce instanceof com.elementalweapons.boss.ElementalBoss b) log("[MOTION] client " + b.getName().getString() + " action=" + b.getMotionAction() + " pose=" + b.getAttackPose());
				shot(mc, "b" + i + "_" + BM[i]);
			}
		}
		if (f == bossEnd) server.execute(() -> { for (Entity e : mBoss) e.discard(); mBoss.clear();
			ServerPlayer p = sp(server); p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(WeaponType.SWORD))); });
		if (f == bossEnd + 2) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		if (f > bossEnd + 2) {
			look(mc, 0, 0); mc.player.yBodyRot = 0; mc.player.yBodyRotO = 0;
			double px = mc.player.getX(), py = mc.player.getY() + 1.0, pz = mc.player.getZ();
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(px - 2.6, py + 0.4, pz + 3.0);
			com.elementalweapons.client.fx.CombatFx.debugCamYaw = 220; com.elementalweapons.client.fx.CombatFx.debugCamPitch = 8;
			int g = f - bossEnd - 20;
			if (g >= 0) {
				int i = g / per, k = g % per;
				if (i >= PM.length) { if (k == 5) { log("DONE"); mc.stop(); } return; }
				if (k == 0) com.elementalweapons.client.anim.PlayerClips.start(mc.player, PM[i]);
				int id = com.elementalweapons.client.anim.PlayerClips.map(PM[i]);
				int ticks = com.elementalweapons.client.anim.PlayerClips.ALL.get(id).ticks;
				if (k == Math.round(ticks * 0.5F)) shot(mc, "p" + i + "_" + id);
			}
		}
	}

	// ---------------- 대형 기술 (영상 연출) ----------------
	private static final int[] GK = {com.elementalweapons.spell.GrandSkill.SWORD, com.elementalweapons.spell.GrandSkill.AXE, com.elementalweapons.spell.GrandSkill.DAGGER,
			com.elementalweapons.spell.GrandSkill.BOW, com.elementalweapons.spell.GrandSkill.GODDESS, com.elementalweapons.spell.GrandSkill.GIANT_HAMMER};
	private static final WeaponType[] GW = {WeaponType.SWORD, WeaponType.GREATSWORD, WeaponType.DAGGER, WeaponType.BOW, WeaponType.BOOK, WeaponType.HAMMER};
	private static final int[][] GT = {{12, 20, 26, 40}, {6, 15, 22, 34}, {4, 20, 40, 59}, {5, 30, 60, 79}, {6, 30, 60, 120}, {12, 22, 70, 82}};
	private static void grandDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 160, idx = f / per, k = f % per;
		if (idx >= GK.length) { if (f == GK.length * per + 5) { log("DONE"); mc.stop(); } return; }
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			if (idx == 0) {
				for (int dx = -22; dx <= 22; dx++) for (int dz = -10; dz <= 34; dz++) {
					lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
					for (int dy = 0; dy < 8; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				}
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "attribute " + p.getScoreboardName() + " minecraft:camera_distance base set 9");
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set midnight");
			}
			for (Entity e : dummies) e.discard(); dummies.clear();
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0); p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			ModGrowth.set(p, ModGrowth.get(p).withClass(GW[idx].playerClass().ordinal()));
			p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(GW[idx])));
			for (int i = 0; i < 5; i++) {
				var e = net.minecraft.world.entity.EntityTypes.HUSK.create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i - 2) * 2.2, RY, RZ + 15 + Math.abs(i - 2) * 1.2, 180, 0);
				e.setNoAi(true);
				e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(BIG); e.setHealth((float) BIG);
				lv.addFreshEntity(e); dummies.add(e);
			} });
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2 && k < 150) {
			look(mc, 0, 14);
			double cx = mc.player.getX() + 9, cy = mc.player.getY() + 5.5, cz = mc.player.getZ() + 2, tx = mc.player.getX(), ty = mc.player.getY() + 4, tz = mc.player.getZ() + 15;
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(cx, cy, cz);
			com.elementalweapons.client.fx.CombatFx.debugCamYaw = (float) Math.toDegrees(Math.atan2(-(tx - cx), tz - cz));
			com.elementalweapons.client.fx.CombatFx.debugCamPitch = (float) -Math.toDegrees(Math.atan2(ty - cy, Math.hypot(tx - cx, tz - cz)));
		}
		if (k == 150) com.elementalweapons.client.fx.CombatFx.debugCamPos = null;
		if (k == 10) server.execute(() -> { ServerPlayer p = sp(server); p.setXRot(14);
			com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, Element.FIRE, GK[idx]); });
		for (int j = 0; j < 4; j++) if (k == 10 + GT[idx][j]) shot(mc, "g" + idx + "_" + GW[idx].id + "_" + j);
		if (k == 155) server.execute(() -> { double dmg = 0; for (Entity e : dummies) if (e instanceof net.minecraft.world.entity.LivingEntity le) dmg += BIG - le.getHealth();
			log("[GRAND] " + GW[idx].id + " 총 피해 " + Math.round(dmg)); });
	}

	// ---------------- 기동전사(창) ----------------
	private static final String[] LN = {"warm", "combo", "zup", "v1", "v2"};
	private static final int[] LORDER = {0, 1, 4};
	private static final int[][] LS = {{}, {4, 18, 32, 46, 52}, {4, 8, 14}, {12, 22, 36}, {10, 24, 40}};
	private static void lancerDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 120, si = f / per, k = f % per;
		if (si >= LORDER.length) {
			int g = f - LORDER.length * per;
			if (g == 2) { log("DONE"); mc.stop(); return; }
			if (g == 1) { com.elementalweapons.client.fx.CombatFx.debugCamPos = null; for (Entity e : dummies) e.discard(); dummies.clear(); armorSet(server, "aether");
				server.execute(() -> { ServerPlayer p = sp(server); p.teleportTo(RX, RY, RZ); p.setYRot(180); ItemStack st = new ItemStack(ModItems.WEAPONS.get(Element.ELECTRIC).get(WeaponType.SPEAR));
					com.elementalweapons.growth.Evolution.setTier(st, 4); p.setItemSlot(EquipmentSlot.MAINHAND, st); }); }
			if (g == 3) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
			if (g > 3 && g < 40) look(mc, 180, 5);
			if (g == 30) shot(mc, "l5_outfit_front");
			if (g == 32) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			if (g > 32 && g < 60) look(mc, 140, 10);
			if (g == 50) shot(mc, "l6_outfit_back");
			if (g == 60) { if (mc.gui.hud.isHidden()) mc.gui.hud.toggle(); mc.gui.setScreen(new com.elementalweapons.client.growth.ClassSelectScreen()); }
			if (g == 75) shot(mc, "l7_class_screen");
			if (g == 80) mc.gui.setScreen(null);
			if (g == 84) mc.gui.setScreen(new com.elementalweapons.client.skill.EvolveScreen());
			if (g == 92) shot(mc, "l8_evolve_screen");
			if (g == 94) mc.gui.setScreen(null);
			if (g == 100) { log("DONE"); mc.stop(); }
			return;
		}
		final int idx = LORDER[si];
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			if (idx == 0) {
				for (int dx = -22; dx <= 22; dx++) for (int dz = -10; dz <= 34; dz++) {
					lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
					for (int dy = 0; dy < 10; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				}
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "attribute " + p.getScoreboardName() + " minecraft:camera_distance base set 7");
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set midnight");
			}
			for (Entity e : dummies) e.discard(); dummies.clear();
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0); p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			ModGrowth.set(p, ModGrowth.get(p).withClass(com.elementalweapons.item.PlayerClass.LANCER.ordinal()));
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(Element.ELECTRIC).get(WeaponType.SPEAR));
			com.elementalweapons.growth.Evolution.setTier(st, 4);
			p.setItemSlot(EquipmentSlot.MAINHAND, st);
			com.elementalweapons.skill.Skills.forget(p.getUUID());
			for (int i = 0; i < 5; i++) {
				var e = net.minecraft.world.entity.EntityTypes.HUSK.create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i - 2) * 2.0, RY, RZ + 7 + Math.abs(i - 2) * 1.2, 180, 0);
				e.setNoAi(true);
				e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(BIG); e.setHealth((float) BIG);
				lv.addFreshEntity(e); dummies.add(e);
			} });
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2 && k < 110) {
			look(mc, 0, idx == 2 ? -35 : 10);
			double cx = RX + 12, cy = RY + 6, cz = RZ - 1, tx = RX, ty = RY + (idx == 2 ? 5 : 2), tz = RZ + 8;
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(cx, cy, cz);
			com.elementalweapons.client.fx.CombatFx.debugCamYaw = (float) Math.toDegrees(Math.atan2(-(tx - cx), tz - cz));
			com.elementalweapons.client.fx.CombatFx.debugCamPitch = (float) -Math.toDegrees(Math.atan2(ty - cy, Math.hypot(tx - cx, tz - cz)));
		}
		if (idx == 1 && (k == 10 || k == 24 || k == 38 || k == 52)) { var an = mc.player.getMainHandItem().get(net.minecraft.core.component.DataComponents.ATTACK_ANIMATION); mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, an == null ? net.minecraft.world.item.component.SwingAnimation.DEFAULT : an, true); }
		if (idx == 1 && (k == 10 || k == 24 || k == 38 || k == 52)) server.execute(() -> { ServerPlayer p = sp(server);
			try { com.elementalweapons.skill.Combo.swing(p); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 창 콤보", ex); } });
		if (idx >= 3 && k == 5) server.execute(() -> { ServerPlayer p = sp(server); com.elementalweapons.skill.JobSkills.resetCooldown(p.getUUID());
			p.setAttached(com.elementalweapons.growth.Jobs.DATA, new com.elementalweapons.growth.Jobs.Data(2, idx - 2, 0, 0, 0));
			p.setAttached(com.elementalweapons.growth.Evolution.ELEMENT, Element.ELECTRIC.ordinal()); });
		if (k == 10 && idx == 2) com.elementalweapons.client.skill.SkillClient.press(0);
		if (k == 10 && idx >= 3) com.elementalweapons.client.skill.SkillClient.press(3);
		if (idx == 2 && k > 10 && k < 40 && k % 3 == 0) server.execute(() -> log(String.format("[ZUP] t=%d y=%.2f", k, sp(server).getY() - RY)));
		for (int j = 0; j < LS[idx].length; j++) if (k == 10 + LS[idx][j]) shot(mc, "l" + idx + "_" + LN[idx] + "_" + j);
		if (k == 115) server.execute(() -> { double dmg = 0; for (Entity e : dummies) if (e instanceof net.minecraft.world.entity.LivingEntity le) dmg += BIG - le.getHealth();
			log("[LANCER] " + LN[idx] + " 총 피해 " + Math.round(dmg)); });
	}

	// ---------------- 무기×속성 궁극기 전부 ----------------
	private static List<Integer> ultIds() {
		List<Integer> l = new ArrayList<>();
		for (WeaponType wt : WeaponType.values()) for (Element e : Element.values()) {
			int k = com.elementalweapons.spell.ElementUlt.kindFor(wt, e);
			if (k > 0) l.add(k);
		}
		int h = (l.size() + 1) / 2;
		return ULT_PART == 0 ? l.subList(0, h) : l.subList(h, l.size());
	}
	private static void ultDemo(Minecraft mc, IntegratedServer server, int f) {
		List<Integer> ids = ultIds();
		int per = 90, si = f / per - 1, k = f % per;
		if (si < 0) {
			if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
				for (int dx = -24; dx <= 24; dx++) for (int dz = -12; dz <= 36; dz++) {
					lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
					for (int dy = 0; dy < 12; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				}
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set noon");
				p.teleportTo(RX, RY, RZ); });
			return;
		}
		if (si >= ids.size()) { if (k == 5) { log("DONE"); mc.stop(); } return; }
		final int id = ids.get(si);
		final WeaponType wt = WeaponType.values()[(id - 100) / 10];
		final Element el = Element.values()[(id - 100) % 10];
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			for (Entity e : dummies) e.discard(); dummies.clear();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0); p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			p.removeAllEffects(); p.setHealth(p.getMaxHealth());
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(el).get(wt)); com.elementalweapons.growth.Evolution.setTier(st, 4);
			if (wt == WeaponType.SHIELD) { p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY); p.setItemSlot(EquipmentSlot.OFFHAND, st); }
			else { p.setItemSlot(EquipmentSlot.MAINHAND, st); p.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); }
			for (int i = 0; i < 5; i++) {
				var e = net.minecraft.world.entity.EntityTypes.HUSK.create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i - 2) * 2.2, RY, RZ + 10 + (i % 2) * 1.5, 180, 0);
				e.setNoAi(true);
				e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(BIG); e.setHealth((float) BIG);
				lv.addFreshEntity(e); dummies.add(e);
			} });
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2) {
			look(mc, 0, 5);
			double cx = RX + 11, cy = RY + 7, cz = RZ - 7, tx = RX, ty = RY + 2, tz = RZ + 8;
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(cx, cy, cz);
			com.elementalweapons.client.fx.CombatFx.debugCamYaw = (float) Math.toDegrees(Math.atan2(-(tx - cx), tz - cz));
			com.elementalweapons.client.fx.CombatFx.debugCamPitch = (float) -Math.toDegrees(Math.atan2(ty - cy, Math.hypot(tx - cx, tz - cz)));
		}
		if (k == 5) server.execute(() -> { ServerPlayer p = sp(server);
			try { com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, el, id); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] [ULT] 시전 오류 " + id, ex); } });
		if (k == 22 || k == 40) shot(mc, "u" + id + "_" + wt.id + "_" + el.name().toLowerCase() + "_" + k);
		if (k == 88) server.execute(() -> { double dmg = 0; for (Entity e : dummies) if (e instanceof net.minecraft.world.entity.LivingEntity le) dmg += BIG - le.getHealth();
			log("[ULT] " + id + " " + com.elementalweapons.spell.ElementUlt.name(id) + " 피해 " + Math.round(dmg)); });
	}

	// ---------------- 물 궁극기 3종 ----------------
	private static final String[] IN = {"bloom", "glacier", "lance"};
	private static final int[][] ISH = {{10, 30, 38, 46, 70, 100, 126, 132, 150, 175}, {6, 20, 33, 36, 40, 50, 70}, {10, 24, 32, 37, 40, 48, 60}};
	private static void iceDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 240, si = f / per - 1, k = f % per;
		if (si < 0) {
			if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
				for (int dx = -26; dx <= 26; dx++) for (int dz = -12; dz <= 40; dz++) {
					lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.SNOW_BLOCK.defaultBlockState(), 3);
					for (int dy = 0; dy < 12; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				}
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set noon");
				p.teleportTo(RX, RY, RZ); });
			return;
		}
		if (si >= IN.length) { if (k == 5) { log("DONE"); mc.stop(); } return; }
		final int idx = si;
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			for (Entity e : dummies) e.discard(); dummies.clear();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0); p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			var cls = idx == 0 ? com.elementalweapons.item.PlayerClass.MAGE : idx == 1 ? com.elementalweapons.item.PlayerClass.WARRIOR : com.elementalweapons.item.PlayerClass.LANCER;
			var wt = idx == 0 ? WeaponType.STAFF : idx == 1 ? WeaponType.GREATSWORD : WeaponType.SPEAR;
			ModGrowth.set(p, ModGrowth.get(p).withClass(cls.ordinal()));
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(Element.WATER).get(wt)); com.elementalweapons.growth.Evolution.setTier(st, 4);
			p.setItemSlot(EquipmentSlot.MAINHAND, st);
			for (int i = 0; i < 6; i++) {
				var e = net.minecraft.world.entity.EntityTypes.HUSK.create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i - 2.5) * 2.4, RY, RZ + 9 + (i % 2) * 2, 180, 0);
				e.setNoAi(true);
				e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(BIG); e.setHealth((float) BIG);
				lv.addFreshEntity(e); dummies.add(e);
			} });
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2 && k < 235) {
			look(mc, 0, 5);
			double cx, cy, cz, tx = RX, ty, tz;
			if (idx == 0) { boolean top = k >= 50 && k < 80; cx = RX + (top ? 0.5 : 18); cy = RY + (top ? 30 : 9); cz = RZ + (top ? 0 : -14); ty = RY + (k > 90 ? 9 : 3); tz = RZ; }
			else if (idx == 1) { boolean front = k < 30; cx = RX + (front ? 0.5 : 4); cy = RY + (front ? 2.5 : 4); cz = RZ + (front ? 5 : -7); ty = RY + 1.5; tz = RZ + (front ? 0 : 9); }
			else { cx = RX + 6; cy = RY + 3; cz = RZ - 9; ty = RY + (k < 38 ? 14 : 3); tz = RZ + 12; }
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(cx, cy, cz);
			com.elementalweapons.client.fx.CombatFx.debugCamYaw = (float) Math.toDegrees(Math.atan2(-(tx - cx), tz - cz));
			com.elementalweapons.client.fx.CombatFx.debugCamPitch = (float) -Math.toDegrees(Math.atan2(ty - cy, Math.hypot(tx - cx, tz - cz)));
		}
		if (k == 10) server.execute(() -> { ServerPlayer p = sp(server);
			int kind = idx == 0 ? com.elementalweapons.spell.GrandSkill.FROST_BLOOM : idx == 1 ? com.elementalweapons.spell.GrandSkill.GLACIER : com.elementalweapons.spell.GrandSkill.FROST_LANCE;
			try { com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, Element.WATER, kind); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 물 궁극기", ex); } });
		for (int j = 0; j < ISH[idx].length; j++) if (k == 10 + ISH[idx][j]) shot(mc, "w" + idx + "_" + IN[idx] + "_" + String.format("%03d", ISH[idx][j]));
		if (k == 230) server.execute(() -> { double dmg = 0; for (Entity e : dummies) if (e instanceof net.minecraft.world.entity.LivingEntity le) dmg += BIG - le.getHealth();
			log("[ICE] " + IN[idx] + " 피해 " + Math.round(dmg)); });
	}

	// ---------------- 방패 왼손 ----------------
	private static void shieldDemo(Minecraft mc, IntegratedServer server, int f) {
		int k = f - 140;
		if (f == 0 || f == 120) server.execute(() -> { ServerPlayer p = sp(server);
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0);
			ModGrowth.set(p, ModGrowth.get(p).withClass(com.elementalweapons.item.PlayerClass.KNIGHT.ordinal()));
			ItemStack sh = new ItemStack(ModItems.WEAPONS.get(Element.WATER).get(WeaponType.SHIELD)); com.elementalweapons.growth.Evolution.setTier(sh, 4);
			ItemStack sw = new ItemStack(ModItems.WEAPONS.get(Element.WATER).get(WeaponType.SWORD)); com.elementalweapons.growth.Evolution.setTier(sw, 4);
			p.setItemSlot(EquipmentSlot.MAINHAND, sh); p.setItemSlot(EquipmentSlot.OFFHAND, sw); });
		if (k < 0) return;
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2) look(mc, 0, 5);
		if (k == 5) server.execute(() -> { ServerPlayer p = sp(server); log("[SHIELD] 오른손=" + p.getMainHandItem().getItem() + " 왼손=" + p.getOffhandItem().getItem()); });
		if (k >= 10 && k < 24) mc.options.keyUse.setDown(true);
		if (k == 24) mc.options.keyUse.setDown(false);
		if (k == 10) { var r = mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND); var r2 = mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.OFF_HAND); log("[SHIELD] 우클릭 오른손=" + r + " 왼손=" + r2); }
		if (k == 22) { shot(mc, "sh_block"); server.execute(() -> log("[SHIELD] 막는 중=" + sp(server).isBlocking())); }
		if (k == 30) server.execute(() -> { var p = sp(server); log("[SHIELD] 꾹 누른 뒤 검 쿨타임=" + p.getCooldowns().isOnCooldown(p.getMainHandItem())); p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(p.getMainHandItem())); });
		if (k >= 40 && k < 42) mc.options.keyUse.setDown(true);
		if (k == 42) mc.options.keyUse.setDown(false);
		if (k == 46) { shot(mc, "sh_tap"); server.execute(() -> log("[SHIELD] 톡 → 검 쿨타임=" + sp(server).getCooldowns().isOnCooldown(sp(server).getMainHandItem()))); }
		if (k == 70) { log("DONE"); mc.stop(); }
	}

	// ---------------- 카타나 (사무라이) ----------------
	private static final String[] KN = {"combo", "z", "x", "c", "rclick", "ult", "v1", "v2"};
	private static final int[][] KSH = {{2, 5, 15, 17, 20, 28, 31, 33, 38, 44, 52, 60}, {1, 3, 9, 12}, {4, 12, 24, 33}, {6, 12, 16, 20, 26}, {2, 6, 10, 16}, {8, 20, 30, 38, 46, 50, 56}, {8, 12, 18, 24}, {6, 20, 40, 44}};
	private static void katanaDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 120, si = f / per - 1, k = f % per;
		if (si < 0) {   // 한 번 쉬고 시작 (첫 장면 순간이동 문제)
			if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
				for (int dx = -22; dx <= 22; dx++) for (int dz = -10; dz <= 34; dz++) {
					lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_ANDESITE.defaultBlockState(), 3);
					for (int dy = 0; dy < 10; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				}
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set noon");
				p.teleportTo(RX, RY, RZ); });
			return;
		}
		if (si >= KN.length) {
			int g = f - (KN.length + 1) * per;
			if (g == 1) { com.elementalweapons.client.fx.CombatFx.debugCamPos = null; for (Entity e : dummies) e.discard(); dummies.clear(); armorSet(server, "aether");
				server.execute(() -> { ServerPlayer p = sp(server); p.teleportTo(RX, RY, RZ); p.setYRot(180); ItemStack st = new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(WeaponType.KATANA));
					com.elementalweapons.growth.Evolution.setTier(st, 4); p.setItemSlot(EquipmentSlot.MAINHAND, st);
					p.setAttached(com.elementalweapons.growth.Evolution.ELEMENT, Element.FIRE.ordinal()); }); }
			if (g == 3) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
			if (g > 3 && g < 40) look(mc, 180, 5);
			if (g == 30) shot(mc, "k9_outfit_front");
			if (g == 32) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			if (g > 32 && g < 60) look(mc, 140, 10);
			if (g == 50) shot(mc, "k9_outfit_back");
			if (g == 52) mc.options.setCameraType(CameraType.FIRST_PERSON);
			if (g == 58) shot(mc, "k9_first_person");
			if (g == 60) { if (mc.gui.hud.isHidden()) mc.gui.hud.toggle(); mc.gui.setScreen(new com.elementalweapons.client.growth.ClassSelectScreen()); }
			if (g == 75) shot(mc, "k9_class_screen");
			if (g == 80) mc.gui.setScreen(null);
			if (g == 84) mc.gui.setScreen(new com.elementalweapons.client.skill.EvolveScreen());
			if (g == 92) shot(mc, "k9_evolve_screen");
			if (g == 94) mc.gui.setScreen(null);
			if (g == 100) { log("DONE"); mc.stop(); }
			return;
		}
		final int idx = si;
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			for (Entity e : dummies) e.discard(); dummies.clear();
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0); p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			ModGrowth.set(p, ModGrowth.get(p).withClass(com.elementalweapons.item.PlayerClass.SAMURAI.ordinal()));
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(Element.ELECTRIC).get(WeaponType.KATANA));
			com.elementalweapons.growth.Evolution.setTier(st, 4);
			p.setItemSlot(EquipmentSlot.MAINHAND, st);
			com.elementalweapons.skill.Skills.forget(p.getUUID());
			com.elementalweapons.skill.JobSkills.resetCooldown(p.getUUID());
			p.setAttached(com.elementalweapons.growth.Evolution.ELEMENT, Element.ELECTRIC.ordinal());
			if (idx >= 6) p.setAttached(com.elementalweapons.growth.Jobs.DATA, new com.elementalweapons.growth.Jobs.Data(2, idx - 5, 0, 0, 0));
			for (int i = 0; i < 5; i++) {
				var e = net.minecraft.world.entity.EntityTypes.HUSK.create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i - 2) * 1.8, RY, RZ + (idx == 0 ? 3.2 : 6.5) + Math.abs(i - 2) * 1.0, 180, 0);
				e.setNoAi(true);
				e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(BIG); e.setHealth((float) BIG);
				lv.addFreshEntity(e); dummies.add(e);
			} });
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2 && k < 110) {
			look(mc, 0, idx == 3 ? -5 : 5);
			boolean wide = idx == 5 || idx == 7;
			double cx = RX + (wide ? 15 : idx == 0 ? 6 : 9), cy = RY + (wide ? 8 : idx == 0 ? 3 : 4.5), cz = RZ + (wide ? 0 : 1), tx = RX, ty = RY + (idx == 3 ? 3 : 1.2), tz = RZ + (wide ? 8 : idx == 0 ? 3 : 5);
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(cx, cy, cz);
			com.elementalweapons.client.fx.CombatFx.debugCamYaw = (float) Math.toDegrees(Math.atan2(-(tx - cx), tz - cz));
			com.elementalweapons.client.fx.CombatFx.debugCamPitch = (float) -Math.toDegrees(Math.atan2(ty - cy, Math.hypot(tx - cx, tz - cz)));
		}
		if (idx == 0 && (k == 12 || k == 26 || k == 40)) { var an = mc.player.getMainHandItem().get(net.minecraft.core.component.DataComponents.ATTACK_ANIMATION); mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, an == null ? net.minecraft.world.item.component.SwingAnimation.DEFAULT : an, true); }
		if (idx == 0 && (k == 12 || k == 26 || k == 40)) server.execute(() -> { ServerPlayer p = sp(server);
			try { com.elementalweapons.skill.Combo.swing(p); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 카타나 콤보", ex); } });
		if (k == 10 && idx >= 1 && idx <= 3) com.elementalweapons.client.skill.SkillClient.press(idx - 1);
		if (k == 10 && idx == 4) server.execute(() -> { ServerPlayer p = sp(server);
			try { com.elementalweapons.spell.ElementSkills.cast(WeaponType.KATANA, Element.ELECTRIC, (ServerLevel) p.level(), p); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 카타나 우클릭", ex); } });
		if (k == 10 && idx == 5) server.execute(() -> { ServerPlayer p = sp(server);
			try { com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, Element.ELECTRIC, com.elementalweapons.spell.GrandSkill.MUSOU); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 무쌍", ex); } });
		if (k == 10 && idx >= 6) com.elementalweapons.client.skill.SkillClient.press(3);
		for (int j = 0; j < KSH[idx].length; j++) if (k == 10 + KSH[idx][j]) shot(mc, "k" + idx + "_" + KN[idx] + "_" + String.format("%02d", KSH[idx][j]));
		if (k == 115) server.execute(() -> { double dmg = 0; for (Entity e : dummies) if (e instanceof net.minecraft.world.entity.LivingEntity le) dmg += BIG - le.getHealth();
			log("[KATANA] " + KN[idx] + " 총 피해 " + Math.round(dmg)); });
	}

	// ---------------- 심연의 협주곡 ----------------
	private static final int[] SY = {4, 10, 16, 22, 28, 36, 50, 70, 90, 110, 150, 190, 220, 232};
	private static void symDemo(Minecraft mc, IntegratedServer server, int f) {
		int k = f - 140;
		if (f == 0 || f == 120) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			if (f == 0) for (int dx = -26; dx <= 26; dx++) for (int dz = -26; dz <= 26; dz++) {
				lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
				for (int dy = 0; dy < 12; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				if ((dx * 7 + dz * 13) % 37 == 0 && Math.abs(dx) > 4 && Math.abs(dz) > 4)
					for (int dy = 0; dy < 6; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.BIRCH_LOG.defaultBlockState(), 3);
			}
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set noon");
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0);
			ModGrowth.set(p, ModGrowth.get(p).withClass(com.elementalweapons.item.PlayerClass.MAGE.ordinal()));
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(Element.DARK).get(WeaponType.STAFF)); com.elementalweapons.growth.Evolution.setTier(st, 4);
			p.setItemSlot(EquipmentSlot.MAINHAND, st); });
		if (k < 0) return;
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2) look(mc, 0, 0);
		if (k == 10) server.execute(() -> { ServerPlayer p = sp(server);
			try { com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, Element.DARK, com.elementalweapons.spell.GrandSkill.SYMPHONY); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 협주곡", ex); } });
		int age = k - 10;
		if (k > 3) {
			double px = RX, py = RY, pz = RZ;
			double cx, cy, cz, tx, ty, tz;
			if (age < 60) { cx = px + 1.4; cy = py + 1.8; cz = pz + 3.0; tx = px; ty = py + 1.5; tz = pz; }
			else if (age < 120) { cx = px - 2.0; cy = py + 2.0; cz = pz + 2.6; tx = px; ty = py + 1.5; tz = pz; }
			else if (age < 200) { cx = px + 9; cy = py + 6; cz = pz + 12; tx = px; ty = py + 1; tz = pz; }
			else { cx = px + 16; cy = py + 9; cz = pz - 20; tx = px; ty = py + 8; tz = pz; }
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(cx, cy, cz);
			com.elementalweapons.client.fx.CombatFx.debugCamYaw = (float) Math.toDegrees(Math.atan2(-(tx - cx), tz - cz));
			com.elementalweapons.client.fx.CombatFx.debugCamPitch = (float) -Math.toDegrees(Math.atan2(ty - cy, Math.hypot(tx - cx, tz - cz)));
		}
		for (int s : SY) if (age == s) shot(mc, String.format("y%03d", s));
		if (age == 270) { com.elementalweapons.client.fx.CombatFx.debugCamPos = null; log("DONE"); mc.stop(); }
	}

	// ---------------- 엑스칼리버 ----------------
	private static final int[] XS = {14, 30, 46, 58, 76, 96, 104, 112, 118, 124, 134, 150, 170, 186, 210};
	private static void excalDemo(Minecraft mc, IntegratedServer server, int f) {
		int k = f - 140;   // 첫 장면 순간이동 문제를 피하려고 한 번 쉬고 시작
		if (f == 0 || f == 120) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			if (f == 0) for (int dx = -24; dx <= 24; dx++) for (int dz = -12; dz <= 56; dz++) {
				lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
				for (int dy = 0; dy < 12; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
			}
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set noon");
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0);
			ModGrowth.set(p, ModGrowth.get(p).withClass(com.elementalweapons.item.PlayerClass.WARRIOR.ordinal()));
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(Element.LIGHT).get(WeaponType.SWORD)); com.elementalweapons.growth.Evolution.setTier(st, 4);
			p.setItemSlot(EquipmentSlot.MAINHAND, st);
			for (Entity e : dummies) e.discard(); dummies.clear();
			for (int i = 0; i < 8; i++) {
				var e = net.minecraft.world.entity.EntityTypes.HUSK.create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i % 2 == 0 ? -2 : 2), RY, RZ + 10 + i * 4, 180, 0);
				e.setNoAi(true);
				e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(BIG); e.setHealth((float) BIG);
				lv.addFreshEntity(e); dummies.add(e);
			} });
		if (k < 0) return;
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2) look(mc, 0, 0);
		if (k == 10) server.execute(() -> { ServerPlayer p = sp(server);
			try { com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, Element.LIGHT, com.elementalweapons.spell.GrandSkill.EXCALIBUR); }
			catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 엑스칼리버", ex); } });
		int age = k - 10;
		if (k > 3) {
			double px = RX, py = RY, pz = RZ;
			double cx, cy, cz, tx, ty, tz;
			if (age < 44) { cx = px + 5.5; cy = py + 2.6; cz = pz - 6; tx = px; ty = py + 2.2; tz = pz; }
			else if (age < 92) { cx = px + 12; cy = py + 4; cz = pz - 16; tx = px; ty = py + 14; tz = pz; }
			else if (age < 128) { cx = px + 4; cy = py + 4.5; cz = pz - 9; tx = px; ty = py + 2; tz = pz + 18; }
			else { cx = px + 16; cy = py + 9; cz = pz - 6; tx = px; ty = py + 6; tz = pz + 38; }
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(cx, cy, cz);
			com.elementalweapons.client.fx.CombatFx.debugCamYaw = (float) Math.toDegrees(Math.atan2(-(tx - cx), tz - cz));
			com.elementalweapons.client.fx.CombatFx.debugCamPitch = (float) -Math.toDegrees(Math.atan2(ty - cy, Math.hypot(tx - cx, tz - cz)));
		}
		for (int s : XS) if (age == s) shot(mc, String.format("x%03d", s));
		if (age == 232) server.execute(() -> { double dmg = 0; for (Entity e : dummies) if (e instanceof net.minecraft.world.entity.LivingEntity le) dmg += BIG - le.getHealth(); log("[EXCAL] 피해 " + Math.round(dmg)); });
		if (age == 240) { com.elementalweapons.client.fx.CombatFx.debugCamPos = null; log("DONE"); mc.stop(); }
	}

	// ---------------- 무기별 대기 자세 ----------------
	private static final WeaponType[] STW = {WeaponType.SPEAR, WeaponType.SPEAR, WeaponType.SWORD, WeaponType.SHIELD, WeaponType.DAGGER, WeaponType.GREATSWORD, WeaponType.HAMMER, WeaponType.SCYTHE, WeaponType.BOOK, WeaponType.BOW, WeaponType.STAFF};
	private static void stanceDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 70, idx = f / per, k = f % per;
		if (idx >= STW.length) {
			com.elementalweapons.client.fx.CombatFx.debugCamPos = null;
			if (k == 1) server.execute(() -> { ServerPlayer p = sp(server);
				WeaponType[] hw = {WeaponType.SWORD, WeaponType.GREATSWORD, WeaponType.DAGGER, WeaponType.SPEAR, WeaponType.HAMMER, WeaponType.SCYTHE, WeaponType.STAFF, WeaponType.BOW, WeaponType.SHIELD};
				Element[] he = Element.values();
				for (int i = 0; i < 9; i++) { ItemStack st = new ItemStack(ModItems.WEAPONS.get(he[i % he.length]).get(hw[i])); com.elementalweapons.growth.Evolution.setTier(st, 1 + i % 4); p.getInventory().setItem(i, st); }
				p.getInventory().setSelectedSlot(0); });
			if (k == 3) { mc.options.setCameraType(CameraType.FIRST_PERSON); if (mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
			if (k > 3) look(mc, 30, 20);
			if (k == 30) shot(mc, "s99_hotbar_fp");
			if (k == 40) { log("DONE"); mc.stop(); }
			return;
		}
		WeaponType wt = STW[idx];
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			if (idx == 0) for (int dx = -10; dx <= 10; dx++) for (int dz = -10; dz <= 10; dz++) {
				lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
				for (int dy = 0; dy < 5; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
			}
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0);
			WeaponType main = wt == WeaponType.SHIELD ? WeaponType.SWORD : wt;
			ModGrowth.set(p, ModGrowth.get(p).withClass(main.playerClass().ordinal()));
			p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(main)));
			p.setItemSlot(EquipmentSlot.OFFHAND, wt == WeaponType.SHIELD ? new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(WeaponType.SHIELD)) : ItemStack.EMPTY); });
		if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2) {
			look(mc, 0, 0); mc.player.yBodyRot = 0; mc.player.yBodyRotO = 0;
			double px = mc.player.getX(), py = mc.player.getY() + 1.0, pz = mc.player.getZ();
			boolean front = k > 36;
			if (!front) { com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(px - 2.6, py + 0.2, pz + 0.3); com.elementalweapons.client.fx.CombatFx.debugCamYaw = -90; }
			else { com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(px - 1.8, py + 0.4, pz + 2.1); com.elementalweapons.client.fx.CombatFx.debugCamYaw = 220; }
			com.elementalweapons.client.fx.CombatFx.debugCamPitch = front ? 10 : 5;
		}
		if (k == 34) shot(mc, String.format("s%02d_%s_side", idx, wt.id));
		if (k == 66) shot(mc, String.format("s%02d_%s_front", idx, wt.id));
	}

	// ---------------- 관절 동작 ----------------
	private static final WeaponType[] JT = {WeaponType.SWORD, WeaponType.GREATSWORD, WeaponType.DAGGER, WeaponType.HAMMER};
	private static void jointDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 80, idx = f / per, k = f % per;
		if (idx < JT.length * 2) {
			WeaponType wt = JT[idx % JT.length];
			boolean front = idx >= JT.length;
			if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
				if (idx == 0) for (int dx = -10; dx <= 10; dx++) for (int dz = -10; dz <= 10; dz++) {
					lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
					for (int dy = 0; dy < 5; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				}
				p.getAbilities().flying = false; p.onUpdateAbilities();
				p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0);
				ModGrowth.set(p, ModGrowth.get(p).withClass(wt.playerClass().ordinal()));
				p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(wt))); });
			if (k == 2) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
			if (k > 2) {
				look(mc, 0, 0); mc.player.yBodyRot = 0; mc.player.yBodyRotO = 0;
				// 옆(오른쪽)에서 / 앞쪽 비스듬히
				double px = mc.player.getX(), py = mc.player.getY() + 1.0, pz = mc.player.getZ();
				if (!front) { com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(px - 3.6, py, pz); com.elementalweapons.client.fx.CombatFx.debugCamYaw = -90; }
				else { com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(px - 2.4, py + 0.3, pz + 2.8); com.elementalweapons.client.fx.CombatFx.debugCamYaw = 220; }
				com.elementalweapons.client.fx.CombatFx.debugCamPitch = front ? 10 : 5;
			}
			String nm = "j" + idx + "_" + wt.id + (front ? "_front" : "_side");
			if (k > 3 && k < 30) mc.player.walkAnimation.setSpeed(0);
			if (k == 30) shot(mc, nm + "_0stance");
			int dur = switch (wt) { case DAGGER -> 7; case SWORD -> 10; case GREATSWORD -> 14; case HAMMER -> 15; default -> 13; };
			int at = 34;
			if (k == at) { var an = mc.player.getMainHandItem().get(net.minecraft.core.component.DataComponents.ATTACK_ANIMATION); mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, an == null ? net.minecraft.world.item.component.SwingAnimation.DEFAULT : an, true); }
			if (k == at + Math.round(dur * 0.2F)) shot(mc, nm + "_1wind");
			if (k == at + Math.round(dur * 0.45F)) shot(mc, nm + "_2hit");
			if (k == at + Math.round(dur * 0.68F)) shot(mc, nm + "_3follow");
			return;
		}
		int g = f - JT.length * 2 * per;
		// 걷기 (옆에서)
		if (g == 0) server.execute(() -> sp(server).teleportTo(RX, RY, RZ - 6));
		if (g > 0 && g < 40) { look(mc, 0, 0); if (g == 1) { savedInput = mc.player.input; mc.player.input = new net.minecraft.client.player.ClientInput() { @Override public void tick() { this.moveVector = new net.minecraft.world.phys.Vec2(0, 1); } }; }
			com.elementalweapons.client.fx.CombatFx.debugCamPos = new net.minecraft.world.phys.Vec3(mc.player.getX() - 3.6, mc.player.getY() + 1, mc.player.getZ()); com.elementalweapons.client.fx.CombatFx.debugCamYaw = -90; }
		if (g == 20) shot(mc, "j9_walk_a");
		if (g == 24) shot(mc, "j9_walk_b");
		if (g == 40) { if (savedInput != null) mc.player.input = savedInput; com.elementalweapons.client.fx.CombatFx.debugCamPos = null; }
		if (g == 50) { log("DONE"); mc.stop(); }
	}

	// ---------------- 나무·꽃 재생 ----------------
	private static BlockPos rgLog, rgFlower;
	private static int countLeaves(ServerLevel l, BlockPos c) {
		int n = 0;
		for (BlockPos q : BlockPos.betweenClosed(c.offset(-3, 1, -3), c.offset(3, 8, 3))) if (l.getBlockState(q).is(net.minecraft.tags.BlockTags.LEAVES)) n++;
		return n;
	}
	private static int countLogs(ServerLevel l, BlockPos c) {
		int n = 0;
		for (BlockPos q : BlockPos.betweenClosed(c.offset(-4, -2, -4), c.offset(4, 10, 4)))
			if (l.getBlockState(q).is(net.minecraft.tags.BlockTags.LOGS) || l.getBlockState(q).is(net.minecraft.tags.BlockTags.LEAVES)) n++;
		return n;
	}
	private static void regrowDemo(Minecraft mc, IntegratedServer server, int f) {
		if (f == 0) server.execute(() -> { ServerPlayer p = sp(server); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(40, 160, 70); });
		if (f == 30) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel l = (ServerLevel) p.level();
			com.elementalweapons.world.sky.Regrow.SPEED = 60;
			BlockPos c = p.blockPosition();
			rgLog = null; rgFlower = null;
			for (BlockPos q : BlockPos.betweenClosed(c.offset(-60, -30, -60), c.offset(60, 30, 60))) {
				var st = l.getBlockState(q);
				if (rgLog == null && st.is(net.minecraft.tags.BlockTags.LOGS) && l.getBlockState(q.below()).is(net.minecraft.tags.BlockTags.DIRT) && countLeaves(l, q) > 20) rgLog = q.immutable();
				if (rgFlower == null && st.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS)) rgFlower = q.immutable();
				if (rgLog != null && rgFlower != null) break;
			}
			log("[REGROW] 나무 " + rgLog + " 꽃 " + rgFlower);
			if (rgLog != null) { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(rgLog.getX() + 0.5, rgLog.getY() + 3, rgLog.getZ() - 7.5); } });
		if (f == 2) { mc.options.setCameraType(CameraType.FIRST_PERSON); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (f > 31 && rgLog != null) lookAt(mc, rgLog.getX() + 0.5, rgLog.getY() + 3, rgLog.getZ() + 0.5);
		if (f == 50) shot(mc, "r0_before");
		if (f == 52) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel l = (ServerLevel) p.level();
			log("[REGROW] 베기 전 나무 블록 " + countLogs(l, rgLog));
			p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.DIAMOND_AXE));
			for (int y = 0; y < 8; y++) { BlockPos q = rgLog.above(y); if (l.getBlockState(q).is(net.minecraft.tags.BlockTags.LOGS)) p.gameMode.destroyBlock(q); }
			if (rgFlower != null) p.gameMode.destroyBlock(rgFlower);
			// 잎 시듦 빨리
			for (int i = 0; i < 40; i++) for (BlockPos q : BlockPos.betweenClosed(rgLog.offset(-4, 0, -4), rgLog.offset(4, 10, 4))) { var st = l.getBlockState(q); if (st.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) st.randomTick(l, q.immutable(), l.getRandom()); }
			log("[REGROW] 벤 뒤 나무 블록 " + countLogs(l, rgLog) + " 꽃 " + (rgFlower == null ? "-" : l.getBlockState(rgFlower).toString())); });
		if (f == 70) shot(mc, "r1_cut");
		if (f == 250) server.execute(() -> { ServerLevel l = (ServerLevel) sp(server).level();
			log("[REGROW] 9초 뒤 나무 블록 " + countLogs(l, rgLog) + " 꽃 " + (rgFlower == null ? "-" : l.getBlockState(rgFlower).toString())); });
		if (f == 255) shot(mc, "r2_regrown");
		if (f == 260) { log("DONE"); mc.stop(); }
	}

	// ---------------- 결정 광산 ----------------
	private static void mineDemo(Minecraft mc, IntegratedServer server, int f) {
		var E = com.elementalweapons.world.sky.CrystalMine.ENTRY; var C = com.elementalweapons.world.sky.CrystalMine.C;
		if (f == 0) server.execute(() -> { ServerPlayer p = sp(server);
			p.getAbilities().flying = true; p.onUpdateAbilities();
			p.teleportTo(E.getX() + 0.5, E.getY() + 22, E.getZ() - 14);
			log("[MINE] 시작 도전과제 " + advDone(p)); });
		if (f == 2) { mc.options.setCameraType(CameraType.FIRST_PERSON); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (f > 2 && f < 60) lookAt(mc, E.getX() + 0.5, E.getY(), E.getZ() + 2);
		if (f == 55) shot(mc, "m0_entry_top");
		if (f == 60) server.execute(() -> { ServerPlayer p = sp(server); p.getAbilities().flying = false; p.onUpdateAbilities(); p.teleportTo(E.getX() + 0.5, E.getY() + 1, E.getZ() - 11); p.setYRot(0); });
		if (f > 60 && f < 90) look(mc, 0, 5);
		if (f == 75) shot(mc, "m1_entry_front");
		if (f > 60 && f < 90 && f >= 76) {}
		if (f == 80) server.execute(() -> { ServerPlayer p = sp(server); p.teleportTo(E.getX() + 0.5, E.getY(), E.getZ() + 0.5); });
		if (f == 110) server.execute(() -> log("[MINE] 들어간 뒤 위치 " + sp(server).blockPosition() + " 도전과제 " + advDone(sp(server))));
		if (f > 100 && f < 200) look(mc, 180, 10);
		if (f == 195) shot(mc, "m2_hub");
		for (int s = 0; s < 7; s += 2) {
			int base = 210 + s * 30, ss = s;
			double a = (s + 0.5) * Math.PI * 2 / 7 - Math.PI;
			if (f == base) server.execute(() -> { ServerPlayer p = sp(server);
				p.teleportTo(C.getX() + 0.5 + Math.cos(a) * 14, C.getY() + 1, C.getZ() + 0.5 + Math.sin(a) * 14); });
			if (f > base && f < base + 29) lookAt(mc, C.getX() + 0.5 + Math.cos(a) * 40, C.getY() + 4, C.getZ() + 0.5 + Math.sin(a) * 40);
			if (f == base + 28) shot(mc, "m3_sector" + ss);
		}
		if (f == 420) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel l = (ServerLevel) p.level();
			// 가장 가까운 원석 하나 캐 보기
			BlockPos best = null;
			for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-12, -2, -12), p.blockPosition().offset(12, 8, 12)))
				if (BuiltInRegistries.BLOCK.getKey(l.getBlockState(q).getBlock()).getPath().endsWith("_ore")) { best = q.immutable(); break; }
			p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE));
			if (best != null) { boolean ok = p.gameMode.destroyBlock(best);
				int n = 0; for (var it : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(best).inflate(3))) n += it.getItem().getCount();
				log("[MINE] 원석 캐기 " + ok + " 떨어진 결정 " + n); }
			else log("[MINE] 원석 못 찾음");
			long mobs = l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(p.blockPosition()).inflate(30), m -> m.entityTags().contains("ew_mine")).size();
			log("[MINE] 광산 몹 " + mobs); });
		if (f == 440) shot(mc, "m4_mobs");
		if (f == 445) server.execute(() -> sp(server).teleportTo(C.getX() + 0.5, C.getY() + 1, C.getZ() + 0.5));
		if (f == 480) server.execute(() -> log("[MINE] 귀환 후 위치 " + sp(server).blockPosition()));
		if (f == 485) { log("DONE"); mc.stop(); }
	}

	private static void charTest(Minecraft mc, IntegratedServer server, int f) {
		if (f == 4) log("[CHAR] 첫 화면 = " + (mc.gui.screen() == null ? "없음" : mc.gui.screen().getClass().getSimpleName()));
		if (f == 5) shot(mc, "e0_select_first");
		if (f == 6) server.execute(() -> { ServerPlayer p = sp(server);
			com.elementalweapons.growth.ModGrowth.set(p, new com.elementalweapons.growth.Growth(77, 0, 0, 10, 10, 10, 10, com.elementalweapons.item.PlayerClass.REAPER.ordinal()));
			p.setAttached(com.elementalweapons.growth.Evolution.ELEMENT, com.elementalweapons.item.Element.DARK.ordinal());
			p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 5));
			p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.DARK).get(WeaponType.SCYTHE)));
			log("[CHAR] 슬롯1 상태: " + charState(p));
			com.elementalweapons.growth.Characters.open(p); });
		if (f == 20) shot(mc, "e1_select_used");
		if (f == 22) { ClientPlayNetworking.send(new com.elementalweapons.growth.Characters.Pick(3)); mc.gui.setScreen(null); }
		if (f == 40) server.execute(() -> log("[CHAR] 새 캐릭터(슬롯4): " + charState(sp(server))));
		if (f == 41) shot(mc, "e2_new_char");
		if (f == 42) server.execute(() -> com.elementalweapons.growth.Characters.open(sp(server)));
		if (f == 55) shot(mc, "e3_two_chars");
		if (f == 57) { ClientPlayNetworking.send(new com.elementalweapons.growth.Characters.Pick(0)); mc.gui.setScreen(null); }
		if (f == 75) server.execute(() -> log("[CHAR] 슬롯1로 복귀: " + charState(sp(server))));
		if (f == 76) shot(mc, "e4_back");
		if (f == 77) server.execute(() -> com.elementalweapons.growth.Characters.open(sp(server)));
		if (f == 90) shot(mc, "e5_select_again");
		if (f == 92) { ClientPlayNetworking.send(new com.elementalweapons.growth.Characters.Pick(0)); mc.gui.setScreen(null); }
	}

	// ---------------- 보스 전시 (하늘 위, 정면 3/4 + 뒤) ----------------
	private static final boolean SKILLS_ONLY = false;
	private static final boolean CHAR_ONLY = false;
	private static final boolean BOW_ONLY = false;
	private static final boolean ZXC_ONLY = false;
	private static final boolean MINE_ONLY = false;
	private static final boolean REGROW_ONLY = false;
	private static final boolean FX_ONLY = false;
	private static final boolean JOINT_ONLY = false;
	private static final boolean GRAND_ONLY = false;
	private static final boolean MOTION_ONLY = false;
	private static final boolean MOB_ONLY = false;
	private static final boolean LANCER_ONLY = false;
	private static final boolean STANCE_ONLY = false;
	private static final boolean EXCAL_ONLY = false;
	private static final boolean SYM_ONLY = false;
	private static final boolean KATANA_ONLY = false;
	private static final boolean SHIELD_ONLY = false;
	private static final boolean ICE_ONLY = false;
	private static final int ULT_PART = -1;   // -1: 끔, 0/1: 속성 궁극기 앞/뒤 절반 촬영
	private static final String[] BOSS_IDS = {"voltra", "ignis", "marina", "silva", "zephyros", "nox", "lumiel", "crystal_golem",
			"lava_queen", "frost_giant", "sphinx", "steam_colossus", "storm_wyvern", "twilight_twins", "hydra", "prima", "escapel", "chrono", "valkar", "ossarion", "mobius", "penrose", "aeterna"};
	private static final int BOSS_PER = 70, BOSS_T = 20 + BOSS_IDS.length * BOSS_PER;
	private static final double GX = 3000.5, GY = 230, GZ = 0.5;

	private static void bossGallery(Minecraft mc, IntegratedServer server, int f) {
		if (f == 1) server.execute(() -> { ServerPlayer p = sp(server);
			p.getAbilities().flying = true; p.getAbilities().mayfly = true; p.getAbilities().invulnerable = true; p.onUpdateAbilities();
			p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
			p.teleportTo(GX, GY, GZ + 12);
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set 6000");
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamerule advance_time false");
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "weather clear"); });
		if (f == 2) mc.options.setCameraType(CameraType.FIRST_PERSON);
		if (f < 20) return;
		int g = f - 20, idx = g / BOSS_PER, k = g % BOSS_PER;
		String id = BOSS_IDS[idx];
		if (k == 0) server.execute(() -> { try {
			ServerPlayer p = sp(server);
			if (current != null) current.discard();
			EntityType<?> type = id.equals("voltra") ? ModEntities.VOLTRA : ModEntities.BOSSES.get(id);
			Entity e = type.create(p.level(), EntitySpawnReason.COMMAND);
			e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
			e.snapTo(GX + idx * 40, GY, GZ, 0, 0);
			if (e instanceof Mob m) { m.setNoAi(true); m.setNoGravity(true); m.setYHeadRot(0); m.setYBodyRot(0); m.setPersistenceRequired(); }
			p.level().addFreshEntity(e); current = e;
			double h = e.getBbHeight(), w = e.getBbWidth();
			double dist = 3 + h * 1.25 + w * 0.8;
			p.teleportTo(GX + idx * 40 + dist * 0.6, GY + h * 0.5 - 1.2, GZ + dist * 0.8);
			log("보스 " + id + " 키 " + String.format("%.1f", h) + " 폭 " + String.format("%.1f", w));
			} catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 보스 " + id, ex); } });
		if (k > 2 && k < 40 && current != null) lookAt(mc, current.getX() - 0.5, current.getY() + current.getBbHeight() * 0.62, current.getZ() - 0.5);
		if (k == 36) shot(mc, String.format("a%02d_%s", idx, id));
		if (k == 40) server.execute(() -> { ServerPlayer p = sp(server); if (current == null) return;
			double h = current.getBbHeight(), w = current.getBbWidth(), dist = 3 + h * 1.25 + w * 0.8;
			p.teleportTo(current.getX() - dist * 0.75, GY + h * 0.6 - 1.2, GZ - dist * 0.65); });
		if (k > 42 && current != null) lookAt(mc, current.getX() - 0.5, current.getY() + current.getBbHeight() * 0.62, current.getZ() - 0.5);
		if (k == 66) shot(mc, String.format("a%02d_%s_back", idx, id));
		if (k == BOSS_PER - 1 && idx == BOSS_IDS.length - 1) server.execute(() -> { if (current != null) current.discard(); current = null; });
	}

	// ---------------- 보스 패턴 (운석·광선) ----------------
	private static final Object[][] PAT = {{"crystal_golem", com.elementalweapons.boss.PatternType.NOVA}, {"crystal_golem", com.elementalweapons.boss.PatternType.SLAM},
			{"nox", com.elementalweapons.boss.PatternType.MARK}};
	private static final int PAT_PER = 110, PAT_T = 10 + PAT.length * PAT_PER;

	private static void patternDemo(Minecraft mc, IntegratedServer server, int f) {
		if (f < 10) return;
		int g = f - 10, idx = g / PAT_PER, k = g % PAT_PER;
		String id = (String) PAT[idx][0]; var type = (com.elementalweapons.boss.PatternType) PAT[idx][1];
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server);
			for (Entity e : dummies) e.discard(); dummies.clear();
			if (current != null) current.discard();
			Entity e = ModEntities.BOSSES.get(id).create(p.level(), EntitySpawnReason.COMMAND);
			e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
			e.snapTo(RX, RY, RZ + 9, 180, 0);
			if (e instanceof Mob m) { m.setNoAi(true); m.setYBodyRot(180); }
			p.level().addFreshEntity(e); current = e;
			p.teleportTo(RX + 6, RY + 4, RZ - 10); });
		if (k == 2) mc.options.setCameraType(CameraType.FIRST_PERSON);
		if (k > 2 && current != null) lookAt(mc, current.getX() - 0.5, RY + 1, current.getZ() - 0.5);
		if (k >= 5 && k < 105) { int tt = k - 5; server.execute(() -> { if (current instanceof com.elementalweapons.boss.ConfiguredBoss cb) cb.debugRun(type, (ServerLevel) cb.level(), tt); }); }
		if (type == com.elementalweapons.boss.PatternType.MARK && k == 62) server.execute(() -> sp(server).teleportTo(RX + 13, RY, RZ - 13));
		if (type == com.elementalweapons.boss.PatternType.MARK && k > 62) lookAt(mc, RX + 6, RY + 5, RZ - 10);
		if (type == com.elementalweapons.boss.PatternType.MARK ? (k == 74 || k == 77 || k == 82 || k == 90) : (k == 35 || k == 50 || k == 70 || k == 48)) shot(mc, String.format("c%d_%s_%s_%d", idx, id, type.name().toLowerCase(), k));
	}

	// ---------------- 무기 우클릭 공격 ----------------
	private static final Object[][] RC = buildRc();
	private static Object[][] buildRc() {
		WeaponType[] ts = {WeaponType.DAGGER, WeaponType.SWORD, WeaponType.GREATSWORD, WeaponType.HAMMER, WeaponType.SCYTHE, WeaponType.BOOK, WeaponType.BOW, WeaponType.SHIELD};
		Object[][] r = new Object[ts.length * 7][];
		int i = 0;
		for (WeaponType t : ts) for (Element e : Element.values()) r[i++] = new Object[]{t, e};
		return r;
	}
	private static final int RC_PER = 50, RC_T = 30 + RC.length * RC_PER;
	private static final double RX = 3000.5, RY = 200, RZ = 300.5;

	// ---------------- 활 쏘기 동작 ----------------
	// ---------------- Z/X/C 스킬 점검 ----------------
	private static final WeaponType[] ZT = {WeaponType.HAMMER};
	private static final double BIG = 1_000_000;

	private static void zxcDemo(Minecraft mc, IntegratedServer server, int f) {
		int per = 45, idx = f / per, k = f % per;
		if (idx >= ZT.length * 3) {
			int g = f - ZT.length * 3 * per;
			if (g == 1) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			if (g > 1) look(mc, 0, 12);
			if (g == 2) server.execute(() -> { ServerPlayer p = sp(server); p.teleportTo(RX, RY, RZ - 10); p.setYRot(0);
				com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, Element.FIRE, com.elementalweapons.spell.GrandSkill.GIANT_HAMMER); });
			if (g == 18) shot(mc, "u0_hammer_fall");
			if (g == 33) shot(mc, "u1_hammer_impact");
			if (g == 44) shot(mc, "u2_hammer_rings");
			if (g == 110) server.execute(() -> { ServerPlayer p = sp(server);
				com.elementalweapons.spell.GrandSkill.cast((ServerLevel) p.level(), p, Element.ELECTRIC, com.elementalweapons.spell.GrandSkill.THUNDER); });
			if (g == 150) shot(mc, "u3_thunder_spiral");
			if (g == 184) shot(mc, "u4_thunder_beam");
			if (g == 190) shot(mc, "u5_thunder_beam");
			if (g == 230) { log("DONE"); mc.stop(); }
			return;
		}
		WeaponType wt = ZT[idx / 3]; int slot = idx % 3;
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			if (idx == 0) {
				for (int dx = -14; dx <= 14; dx++) for (int dz = -14; dz <= 14; dz++) {
					lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
					for (int dy = 0; dy < 5; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				}
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "attribute " + p.getScoreboardName() + " minecraft:camera_distance base set 7");
			}
			for (Entity e : dummies) e.discard(); dummies.clear();
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0); p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			ModGrowth.set(p, ModGrowth.get(p).withClass(wt.playerClass().ordinal()));
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(wt));
			p.setItemSlot(EquipmentSlot.MAINHAND, st);
			com.elementalweapons.skill.Skills.forget(p.getUUID());
			for (int i = 0; i < 5; i++) {
				var e = net.minecraft.world.entity.EntityTypes.HUSK.create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i - 2) * 1.6, RY, RZ + 3 + Math.abs(i - 2) * 0.8, 180, 0);
				e.setNoAi(true);
				e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(BIG); e.setHealth((float) BIG);
				lv.addFreshEntity(e); dummies.add(e);
			} });
		if (k == 1) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		if (k > 0 && k < 40) look(mc, 0, 8);
		// 방금 평타를 친 상황(무적 시간)까지 재현
		if (k == 6) server.execute(() -> { ServerPlayer p = sp(server); if (!dummies.isEmpty()) p.attack(dummies.get(2)); });
		if (k == 8) server.execute(() -> { ServerPlayer p = sp(server); net.minecraft.world.phys.Vec3 a = p.position();
			double b0 = 0; for (Entity e : dummies) if (e instanceof net.minecraft.world.entity.LivingEntity le) b0 += BIG - le.getHealth(); zxcBase = b0;
			com.elementalweapons.skill.Skills.cast(p, slot);
			server.execute(() -> {}); zxcPos = a; });
		String nm = String.format("z%02d_%s_%d", idx, wt.id, slot);
		if (k == 13) shot(mc, nm + "_a");
		if (k == 26) shot(mc, nm + "_b");
		if (k == 42) server.execute(() -> { ServerPlayer p = sp(server);
			double dmg = 0; int hitN = 0;
			for (Entity e : dummies) if (e instanceof net.minecraft.world.entity.LivingEntity le) { double d = BIG - le.getHealth(); dmg += d; if (d > 0) hitN++; }
			log(String.format("[ZXC] %-10s %d  적중 %d/5  스킬피해 %.0f  이동 %.1f", wt.id, slot, hitN, dmg - zxcBase, zxcPos == null ? 0 : p.position().distanceTo(zxcPos))); });
	}
	private static net.minecraft.world.phys.Vec3 zxcPos;
	private static double zxcBase;

	private static net.minecraft.world.entity.LivingEntity archer;

	private static void bowDemo(Minecraft mc, IntegratedServer server, int f) {
		int cyc = 80, c = f / cyc, k = f % cyc;
		if (c >= 3) { if (k == 2) { log("DONE"); mc.stop(); } return; }
		String[] cn = {"left", "right", "diag"};
		double ax = RX, ay = RY, az = RZ + 4;
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			if (c == 0) {
				for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 12; dz++) {
					lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
					for (int dy = 0; dy < 4; dy++) lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY + dy, (int) Math.floor(RZ) + dz), Blocks.AIR.defaultBlockState(), 3);
				}
			}
			p.getAbilities().flying = false; p.onUpdateAbilities();
			ModGrowth.set(p, ModGrowth.get(p).withClass(WeaponType.BOW.playerClass().ordinal()));
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(c == 1 ? Element.FIRE : Element.DARK).get(WeaponType.BOW));
			com.elementalweapons.growth.Evolution.setTier(st, c == 1 ? 4 : 1);
			if (true) {
				for (var old : lv.getEntitiesOfClass(net.minecraft.world.entity.decoration.Mannequin.class, new net.minecraft.world.phys.AABB(ax - 30, ay - 30, az - 30, ax + 30, ay + 30, az + 30))) old.discard();
				var m = net.minecraft.world.entity.EntityTypes.MANNEQUIN.create(lv, EntitySpawnReason.COMMAND);
				m.snapTo(ax, ay, az, 90, 0); m.setYHeadRot(90); m.setYBodyRot(90);
				m.setItemSlot(EquipmentSlot.MAINHAND, st.copy());
				lv.addFreshEntity(m); archer = m;
				// 옆(오른쪽)에서 / 비스듬히 앞에서 바라봄
				if (c == 0) p.teleportTo(ax + 0.3, ay, az + 2.9); else if (c == 1) p.teleportTo(ax + 0.3, ay, az - 2.9); else p.teleportTo(ax - 2.4, ay + 0.4, az - 1.9);
			}
		});
		if (k == 2) { mc.options.setCameraType(CameraType.FIRST_PERSON); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }
		if (k > 2 && k < 75) { lookAt(mc, ax, ay + 1.2, az); }
		Runnable start = () -> server.execute(() -> { if (archer != null) archer.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND); });
		Runnable stop = () -> server.execute(() -> { if (archer != null) archer.releaseUsingItem(); });
		int rel = 36;
		if (k == 8) shot(mc, "w" + c + "_" + cn[c] + "_0_idle");
		if (k == 10) start.run();
		String nm = "w" + c + "_" + cn[c];
		if (k == 13) shot(mc, nm + "_1_nock");
		if (k == 20) shot(mc, nm + "_2_half");
		if (k == rel - 1) shot(mc, nm + "_3_full");
		if (k == rel) stop.run();
		if (k == rel + 2) shot(mc, nm + "_4_release");
		if (k == rel + 4) shot(mc, nm + "_5_follow");
		if (k == rel + 8) shot(mc, nm + "_6_after");
		if (k == rel + 16) shot(mc, nm + "_7_back");
	}

	private static void rightClickDemo(Minecraft mc, IntegratedServer server, int f) {
		if (f == 1) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			for (int dx = -14; dx <= 14; dx++) for (int dz = -14; dz <= 14; dz++)
				lv.setBlock(new BlockPos((int) Math.floor(RX) + dx, (int) RY - 1, (int) Math.floor(RZ) + dz), (dx + dz) % 2 == 0 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
			p.getAbilities().flying = false; p.onUpdateAbilities();
			p.teleportTo(RX, RY, RZ);
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "attribute " + p.getScoreboardName() + " minecraft:camera_distance base set 7"); });
		if (f == 3) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		if (f < 30) return;
		int g = f - 30, idx = g / RC_PER, k = g % RC_PER;
		WeaponType wt = (WeaponType) RC[idx][0]; Element el = (Element) RC[idx][1];
		if (k == 0) server.execute(() -> { ServerPlayer p = sp(server); ServerLevel lv = (ServerLevel) p.level();
			for (Entity e : dummies) e.discard(); dummies.clear();
			p.teleportTo(RX, RY, RZ); p.setYRot(0); p.setXRot(0);
			ModGrowth.set(p, ModGrowth.get(p).withClass(wt.playerClass().ordinal()));
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(el).get(wt));
			com.elementalweapons.growth.Evolution.setTier(st, 4);
			p.setItemSlot(EquipmentSlot.MAINHAND, st);
			for (int i = 0; i < 5; i++) {
				Entity e = net.minecraft.world.entity.EntityTypes.HUSK.create(lv, EntitySpawnReason.COMMAND);
				if (e == null) continue;
				e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				e.snapTo(RX + (i - 2) * 2.2, RY, RZ + 6 + Math.abs(i - 2), 180, 0);
				if (e instanceof Mob m) { m.setNoAi(true); m.setHealth(m.getMaxHealth()); }
				lv.addFreshEntity(e); dummies.add(e);
			} });
		if (k == 1) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		if (k > 0 && k < 12) look(mc, 0, 12);
		if (k == 8) server.execute(() -> { ServerPlayer p = sp(server);
			try {
			if (wt == WeaponType.BOW) { com.elementalweapons.spell.SpellManager.add(new com.elementalweapons.spell.ElementArrowSpell((ServerLevel) p.level(), p, el, 1.0F, p.getMainHandItem()));
				com.elementalweapons.spell.WeaponVisual.start((ServerLevel) p.level(), p, el, wt, null); com.elementalweapons.spell.ElementSkills.bowFull(el, (ServerLevel) p.level(), p); }
			else com.elementalweapons.spell.ElementSkills.cast(wt, el, (ServerLevel) p.level(), p);
			} catch (Throwable ex) { ElementalWeaponsMod.LOGGER.error("[SHOTS] 기술 오류 " + wt + " " + el, ex); } });
		if (k == 8) mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
		String nm = String.format("b%02d_%s_%s", idx, wt.id, el.name().toLowerCase());
		if (k == 14) shot(mc, nm + "_1");
		if (k == 30) shot(mc, nm + "_2");
	}

	private static void focusOld(Minecraft mc, IntegratedServer server, int f) {
		double[][] sc = focusScenes();
		int per = 300;
		if (f < sc.length * per) {
			int idx = f / per, k = f % per;
			double[] c = sc[idx];
			if (k == 0) {
				mc.options.setCameraType(CameraType.FIRST_PERSON);
				server.execute(() -> { ServerPlayer p = sp(server);
					p.getAbilities().flying = true; p.getAbilities().mayfly = true; p.onUpdateAbilities();
					p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					p.teleportTo(c[0] + 0.5, c[1], c[2] + 0.5);
					server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set " + (long) c[6]); });
			}
			if (k > 0) { lookAt(mc, c[3], c[4], c[5]); mc.player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); }
			if (k == per - 40) server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set " + (long) c[6]));
			if (k == per - 10) shot(mc, String.format("9%02d_citadel", idx));
			if (k == per - 12) server.execute(() -> { ServerPlayer p = sp(server);
				log("장면 " + idx + " 상인 " + p.level().getEntitiesOfClass(com.elementalweapons.mob.ElementalMerchant.class, p.getBoundingBox().inflate(80)).size()
						+ " 용 " + p.level().getEntitiesOfClass(com.elementalweapons.mob.SkyDragon.class, p.getBoundingBox().inflate(120)).size()); });
			return;
		}
		f -= sc.length * per;
		// --- 가게 주인 · 천공룡 근접 사진 ---
		EntityType<?>[] who = {ModMobs.BLACKSMITH, ModMobs.ENCHANTER, ModMobs.ALCHEMIST, ModMobs.MERCHANT, ModMobs.SKY_DRAGON};
		int per2 = 60;
		if (f < who.length * per2) {
			int idx = f / per2, k = f % per2;
			if (k == 0) server.execute(() -> { ServerPlayer p = sp(server);
				p.getAbilities().flying = false; p.onUpdateAbilities();
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set 6000");
				p.teleportTo(0.5, com.elementalweapons.world.sky.Capital.FY[4] + 1, 22.5);
				if (current != null) current.discard();
				Entity e = who[idx].create(p.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
				double dist = idx == 4 ? 9 : 3.2;
				e.snapTo(0.5, com.elementalweapons.world.sky.Capital.FY[4] + 1, 22.5 + dist, 180, 0);
				p.level().addFreshEntity(e); current = e; });
			if (k > 2 && current != null) { mc.options.setCameraType(CameraType.FIRST_PERSON); lookAt(mc, current.getX() - 0.5, current.getY() + current.getBbHeight() * 0.55, current.getZ() - 0.5); }
			if (k == 39 && idx == 0) { mc.options.setCameraType(CameraType.FIRST_PERSON); }
			if (k == 40) shot(mc, String.format("95%d_%s", idx, BuiltInRegistries.ENTITY_TYPE.getKey(who[idx]).getPath()));
			if (k == 50 && idx < who.length - 1) server.execute(() -> { if (current != null) current.discard(); current = null; });
			return;
		}
		f -= who.length * per2;
		// --- 용 타고 날기 (W 누르기) ---
		if (f < 260) {
			if (f == 0) server.execute(() -> { ServerPlayer p = sp(server);
				if (current != null) { current.teleportTo(0.5, 200, 60.5); p.teleportTo(0.5, 202, 60.5); p.startRiding(current); } });
			if (f == 5) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			if (f == 20) { savedInput = mc.player.input; mc.player.input = new net.minecraft.client.player.ClientInput() { @Override public void tick() { this.moveVector = new net.minecraft.world.phys.Vec2(0, 1); } }; }
			if (f > 5 && f < 250) look(mc, f < 160 ? 180 : 150, f < 160 ? -8 : 10);
			if (f == 60) log("용 비행 시작 y=" + String.format("%.1f", mc.player.getY()) + " z=" + String.format("%.1f", mc.player.getZ()));
			if (f == 120) shot(mc, "960_dragon_flight");
			if (f == 150) log("용 비행 중 y=" + String.format("%.1f", mc.player.getY()) + " z=" + String.format("%.1f", mc.player.getZ()) + " 탑승=" + mc.player.isPassenger());
			if (f == 175) shot(mc, "961_dragon_flight_side");
			if (f == 250) { if (savedInput != null) mc.player.input = savedInput; server.execute(() -> { sp(server).stopRiding(); if (current != null) current.discard(); current = null; }); }
			return;
		}
		f -= 260;
		// --- 승강기 시험 ---
		if (f < 300) {
			if (f == 0) server.execute(() -> { ServerPlayer p = sp(server); p.getAbilities().flying = false; p.getAbilities().mayfly = false; p.onUpdateAbilities();
				p.teleportTo(0.5, com.elementalweapons.world.sky.Capital.FY[0] + 1, 0.5); });
			if (f == 2) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			if (f > 2) look(mc, 0, -20);
			if (f % 40 == 0) log("승강기 f=" + f + " y=" + String.format("%.1f", mc.player.getY()));
			if (f == 150) shot(mc, "962_lift");
			return;
		}
		f -= 300;
		// --- 스킬 이동 동기화 시험 (나무 단검 구르기) ---
		if (f < 80) {
			if (f == 0) server.execute(() -> { ServerPlayer p = sp(server);
				p.teleportTo(0.5, com.elementalweapons.world.sky.Capital.FY[0] + 1, 26.5);
				ModGrowth.set(p, ModGrowth.get(p).withClass(com.elementalweapons.item.PlayerClass.ASSASSIN.ordinal()));
				p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WOODEN.get(WeaponType.DAGGER))); });
			if (f > 0) look(mc, 0, 0);
			if (f == 30) { dodgeZ = mc.player.getZ(); com.elementalweapons.client.skill.SkillClient.press(0); }
			if (f == 40) log("구르기 이동 거리 = " + String.format("%.2f", mc.player.getZ() - dodgeZ) + " (0이면 동기화 실패)");
			return;
		}
		f -= 80;
		// --- 좌클릭 콤보 시험 (나무 단검 3연타 → 급소 찌르기) ---
		if (f < 90) {
			if (f == 0) server.execute(() -> { ServerPlayer p = sp(server);
				p.teleportTo(0.5, com.elementalweapons.world.sky.Capital.FY[4] + 1, 22.5);
				if (current != null) current.discard();
				Entity z = net.minecraft.world.entity.EntityTypes.ZOMBIE.create(p.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
				if (z != null) z.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
				z.snapTo(0.5, com.elementalweapons.world.sky.Capital.FY[4] + 1, 24.5, 0, 0);
				((net.minecraft.world.entity.Mob) z).setNoAi(true);
				p.level().addFreshEntity(z); current = z; });
			if (f > 2 && current != null) lookAt(mc, current.getX() - 0.5, current.getY() + 1, current.getZ() - 0.5);
			if (f == 10) comboHp = current instanceof net.minecraft.world.entity.LivingEntity le ? le.getHealth() : -1;
			if (f == 20 || f == 35 || f == 50) net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new com.elementalweapons.skill.SkillNet.Swing());
			if (f == 52) shot(mc, "963_combo_finisher");
			if (f == 70) { float hp = current instanceof net.minecraft.world.entity.LivingEntity le ? le.getHealth() : -1; log("콤보 시험: 좀비 체력 " + comboHp + " → " + hp); }
			if (f == 85) server.execute(() -> { if (current != null) current.discard(); current = null; });
			return;
		}
		f -= 90;
		// --- 튜토리얼 바닥 화살표 (3단계: 용의 둥지로) ---
		if (f < 80) {
			if (f == 0) server.execute(() -> { ServerPlayer p = sp(server);
				p.getAbilities().flying = false; p.onUpdateAbilities();
				var d = com.elementalweapons.growth.Tutorial.get(p);
				p.setAttached(com.elementalweapons.growth.Tutorial.DATA, new com.elementalweapons.growth.Tutorial.Data(3, 0, d.kits()));
				p.teleportTo(-14.5, com.elementalweapons.world.sky.Capital.FY[0] + 1, 40.5);
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set 13000"); });
			if (f == 3) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			if (f > 3) look(mc, -13, 30);
			if (f == 70) shot(mc, "964_tutorial_arrows");
			return;
		}
		f -= 80;
		// --- 큰 계단 검사: 구간마다 가서 걷는 칸이 막힘 없이 이어지는지 ---
		if (f < 4 * 80) {
			int k = 4 - f / 80, kk = f % 80;
			var C = com.elementalweapons.world.sky.Capital.class;
			double Rs = com.elementalweapons.world.sky.Capital.STAIR_R[k];
			double a0 = Math.toRadians(com.elementalweapons.world.sky.Capital.STAIR_START[k]);
			int[] FY = com.elementalweapons.world.sky.Capital.FY;
			int L = 2 * (FY[k] - FY[k - 1]);
			if (kk == 0) server.execute(() -> { ServerPlayer p = sp(server);
				p.getAbilities().flying = true; p.getAbilities().mayfly = true; p.onUpdateAbilities();
				double am = a0 + (L / 2.0) / Rs;
				p.teleportTo(Math.cos(am) * (Rs + 8), FY[k] + 6, Math.sin(am) * (Rs + 8)); });
			if (kk == 60) server.execute(() -> { ServerPlayer p = sp(server);
				var lv = p.level(); int bad = 0, first = -1;
				for (int si = 0; si <= L; si++) {
					double a = a0 + (si + 0.5) / Rs;
					int x = (int) Math.floor(Math.cos(a) * Rs), z = (int) Math.floor(Math.sin(a) * Rs), y = FY[k] - si / 2;
					var bp = new BlockPos(x, y, z);
					boolean ok = !lv.getBlockState(bp).isAir() && lv.getBlockState(bp.above()).getCollisionShape(lv, bp.above()).isEmpty() && lv.getBlockState(bp.above(2)).getCollisionShape(lv, bp.above(2)).isEmpty();
					if (!ok) { bad++; if (first < 0) first = si; }
				}
				log("큰 계단 " + k + "층→" + (k - 1) + "층: 칸 " + (L + 1) + "개 중 막힘/빈칸 " + bad + (first >= 0 ? " (처음 " + first + "번째)" : "")); });
			if (kk == 62 && k == 2) { lookAt(mc, 0, FY[2] - 10, 0); }
			if (kk == 70 && k == 2) shot(mc, "965_grand_stairs");
			return;
		}
		f -= 4 * 80;
		// --- 지역 마을 · 야영지 · 망루 · 유적 · 용의 둥지 ---
		java.util.List<double[]> rs = new java.util.ArrayList<>();
		for (int region = 0; region < 7; region++) for (int[] q : com.elementalweapons.world.sky.Outposts.pois(region)) if (q[0] == 0) {
			rs.add(new double[]{q[1] + 46, q[2] + 30, q[3] + 30, q[1], q[2] + 4, q[3], 6000});
			rs.add(new double[]{q[1] + 8, q[2] + 6, q[3] + 30, q[1], q[2] + 6, q[3], 6000});
			break;
		}
		for (int region : new int[]{4}) {
			boolean[] seen = new boolean[9];
			seen[0] = true;
			for (int[] q : com.elementalweapons.world.sky.Outposts.pois(region)) {
				if (seen[q[0]]) continue;
				seen[q[0]] = true;
				double off = q[0] == 0 ? 30 : 14;
				rs.add(new double[]{q[1] + off, q[2] + (q[0] == 0 ? 16 : 9), q[3] + off * 0.6, q[1], q[2] + 3, q[3], 6000});
			}
		}
		int[] ro = com.elementalweapons.world.sky.Outposts.roost(0);
		if (ro != null) rs.add(new double[]{ro[0] + 16, ro[1] + 10, ro[2] + 10, ro[0], ro[1] + 1, ro[2], 6000});
		double[] rc = com.elementalweapons.world.sky.SkyLayout.REGION_CENTER[0];
		rs.add(new double[]{rc[0] * 0.55, 240, rc[1] * 0.55, rc[0], 170, rc[1], 6000});
		int per3 = 320;
		if (f < rs.size() * per3) {
			int idx = f / per3, k = f % per3;
			double[] c = rs.get(idx);
			if (k == 0) server.execute(() -> { ServerPlayer p = sp(server);
				p.getAbilities().flying = true; p.getAbilities().mayfly = true; p.onUpdateAbilities();
				p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
				p.teleportTo(c[0] + 0.5, c[1], c[2] + 0.5);
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set 6000"); });
			if (k == 1) mc.options.setCameraType(CameraType.FIRST_PERSON);
			if (k > 0) { lookAt(mc, c[3], c[4], c[5]); mc.player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); }
			if (k == per3 - 10) shot(mc, String.format("97%02d_region", idx));
			return;
		}
		if (f == rs.size() * per3 + 5) { log("DONE"); mc.stop(); }
	}

	private static double dodgeZ;
	private static float comboHp;
	private static net.minecraft.client.player.ClientInput savedInput;

	private static BlockPos town;

	private static int groundY = 0;

	private static void tp(IntegratedServer server, double x, double y, double z) { server.execute(() -> sp(server).teleportTo(x, y, z)); }

	private static double[] lotScene(com.elementalweapons.world.sky.Capital.Kind kind) {
		for (var l : com.elementalweapons.world.sky.Capital.LOTS) if (l.kind() == kind) {
			double d = Math.hypot(l.x(), l.z()), ux = -l.x() / d, uz = -l.z() / d;
			double off = kind == com.elementalweapons.world.sky.Capital.Kind.HOUSE ? 16 : 26;
			return new double[]{l.x() + ux * off - uz * 6, 171 + (kind == com.elementalweapons.world.sky.Capital.Kind.HOUSE ? 6 : 10), l.z() + uz * off + ux * 6, l.x(), 174, l.z(), 6000};
		}
		return new double[]{0, 200, 100, 0, 171, 0, 6000};
	}

	/** 공중 세계 장면: {x, y, z, 바라볼 x, y, z} */
	private static double[][] scenes() {
		double a0 = com.elementalweapons.world.sky.SkyLayout.regionAngle(0);
		double dx = Math.cos(a0), dz = Math.sin(a0);
		double[] rc = com.elementalweapons.world.sky.SkyLayout.REGION_CENTER[0];
		double ta = com.elementalweapons.world.sky.SkyLayout.regionAngle(0) + Math.PI / 7;
		double tx = Math.cos(ta) * 246, tz = Math.sin(ta) * 246;
		return new double[][]{
				{0, 250, 360, 0, 215, 0, 6000},                              // 수도 전경 + 하늘 수정
				{0, 192, 112, 0, 238, -6, 6000},                             // 왕성 정면 + 마법진
				lotScene(com.elementalweapons.world.sky.Capital.Kind.INN), lotScene(com.elementalweapons.world.sky.Capital.Kind.SMITH),
				lotScene(com.elementalweapons.world.sky.Capital.Kind.MARKET), lotScene(com.elementalweapons.world.sky.Capital.Kind.SAGE_HALL),
				lotScene(com.elementalweapons.world.sky.Capital.Kind.RIFT_GATE), lotScene(com.elementalweapons.world.sky.Capital.Kind.HOUSE),
				{tx * 0.78 + tz * 0.12, 200, tz * 0.78 - tx * 0.12, tx, 210, tz, 6000},   // 원소 마법탑
				{330, 236, 60, 300, 222, -60, 6000},                          // 떠 있는 섬과 사슬
				{0, 230, 300, 0, 300, -150, 18000},                           // 밤의 수도와 별
				{60, 200, 60, -200, 420, -300, 18000},                        // 별이 가득한 밤하늘
				{dx * 420 - dz * 50, 168, dz * 420 + dx * 50, dx * 640, 162, dz * 640, 12600},   // 노을 무렵 대교
				{rc[0] - dx * 560 - dz * 120, 235, rc[1] - dz * 560 + dx * 120, rc[0], 165, rc[1], 6000}, // 지역 본섬 전경
				{rc[0] - dx * 150, com.elementalweapons.world.sky.SkyLayout.surfaceTop((int) (rc[0] - dx * 150), (int) (rc[1] - dz * 150)) + 6, rc[1] - dz * 150, rc[0] - dx * 120 + dz * 30, com.elementalweapons.world.sky.SkyLayout.surfaceTop((int) (rc[0] - dx * 150), (int) (rc[1] - dz * 150)), rc[1] - dz * 120 - dx * 30, 6000}, // 지역 땅 위: 몹 스폰 확인
		};
	}

	private static final List<Entity> dummies = new ArrayList<>();

	private static void armorSet(IntegratedServer server, String tier) {
		server.execute(() -> {
			ServerPlayer p = sp(server);
			p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModGear.ITEMS.get(tier + "_helmet")));
			p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModGear.ITEMS.get(tier + "_chestplate")));
			p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModGear.ITEMS.get(tier + "_leggings")));
			p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModGear.ITEMS.get(tier + "_boots")));
			p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY); p.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
		});
	}

	/** 갑옷(정면/옆) + 낫 회전 베기 + 활 당기기/연사 장면 */
	private static void demo(Minecraft mc, IntegratedServer server, int tt) {
		if (tt == 0) {
			server.execute(() -> {
				ServerPlayer p = sp(server);
				p.getAbilities().flying = false; p.onUpdateAbilities();
				p.teleportTo(0.5, 172, 50.5);
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set 6000");
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "attribute " + p.getScoreboardName() + " minecraft:camera_distance base set 2.6");
			});
			armorSet(server, "aether");
			mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
		}
		if (tt > 0 && tt < 45) look(mc, 0, 8);
		if (tt == 40) shot(mc, "60_armor_aether_front");
		if (tt >= 45 && tt < 75) look(mc, 40, 5);
		if (tt == 72) shot(mc, "61_armor_aether_side");
		if (tt >= 75 && tt < 105) look(mc, 200, 5);
		if (tt == 102) shot(mc, "61b_armor_aether_back");
		if (tt == 105) armorSet(server, "orichalcum");
		if (tt > 105 && tt < 135) look(mc, -25, 8);
		if (tt == 132) shot(mc, "62_armor_orichalcum");
		if (tt == 135) {
			armorSet(server, "aether");
			server.execute(() -> sp(server).setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.DARK).get(WeaponType.SCYTHE))));
			mc.options.setCameraType(CameraType.FIRST_PERSON);
		}
		if (tt > 135 && tt < 160) look(mc, 0, 5);
		if (tt == 158) shot(mc, "63_fp_scythe");
		if (tt == 160) {
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			server.execute(() -> {
				ServerPlayer p = sp(server);
				ServerLevel level = (ServerLevel) p.level();
				for (int i = 0; i < 6; i++) {
					Entity e = net.minecraft.world.entity.EntityTypes.HUSK.create(level, EntitySpawnReason.COMMAND);
					if (e != null) e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
					if (e == null) continue;
					double a = i * Math.PI / 3;
					e.snapTo(p.getX() + Math.cos(a) * 3.6, p.getY(), p.getZ() + Math.sin(a) * 3.6);
					if (e instanceof Mob m) m.setNoAi(true);
					level.addFreshEntity(e); dummies.add(e);
				}
			});
		}
		if (tt > 160 && tt < 200) look(mc, 0, 25);
		if (tt == 180) server.execute(() -> { ServerPlayer p = sp(server); com.elementalweapons.spell.SpellManager.add(new com.elementalweapons.spell.ReapSpell((ServerLevel) p.level(), p, Element.DARK, 1F)); });
		if (tt == 183) shot(mc, "64_reap_a");
		if (tt == 186) shot(mc, "64_reap_b");
		if (tt == 189) shot(mc, "64_reap_c");
		if (tt == 200) {
			server.execute(() -> { for (Entity e : dummies) e.discard(); dummies.clear();
				sp(server).setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(WeaponType.BOW))); });
			mc.options.setCameraType(CameraType.FIRST_PERSON);
		}
		if (tt > 200 && tt < 260) look(mc, 0, -4);
		if (tt == 210) mc.player.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
		if (tt == 228) shot(mc, "65_fp_bow_draw");
		if (tt == 229) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		if (tt == 238) shot(mc, "66_bow_draw_back");
		if (tt == 240) {
			mc.player.stopUsingItem();
			server.execute(() -> { ServerPlayer p = sp(server);
				com.elementalweapons.spell.SpellManager.add(new com.elementalweapons.spell.ElementArrowSpell((ServerLevel) p.level(), p, Element.FIRE, 1.0F, p.getMainHandItem())); });
		}
		if (tt == 244) shot(mc, "67_bow_volley");
		if (tt == 250) shot(mc, "67b_bow_volley");
		// 무기 동작 + 베기 궤적
		Object[][] seq = {{280, Element.FIRE, WeaponType.GREATSWORD, 3}, {330, Element.ELECTRIC, WeaponType.SWORD, 3}, {370, Element.WIND, WeaponType.HAMMER, 1},
				{390, Element.DARK, WeaponType.SCYTHE, 2}, {415, Element.LIGHT, WeaponType.DAGGER, 1}};
		for (Object[] q : seq) {
			int t0 = (Integer) q[0], n = (Integer) q[3];
			Element el = (Element) q[1]; WeaponType wt = (WeaponType) q[2];
			if (tt == t0) {
				server.execute(() -> { ServerPlayer p = sp(server); p.teleportTo(0.5, 172, 50.5);
					p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(el).get(wt))); });
				mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			}
			if (tt > t0 && tt < t0 + 8 + n * 10) look(mc, 25, 38);
			for (int i = 0; i < n; i++) {
				int ts = t0 + 6 + i * 10;
				if (tt == ts) mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
				if (tt == ts + (wt == WeaponType.SCYTHE ? 5 : wt == WeaponType.SWORD ? 3 : 4)) shot(mc, String.format("68_%s_%d", wt.id, i));
			}
		}
		if (tt == 427) { mc.options.setCameraType(CameraType.FIRST_PERSON); server.execute(() -> sp(server).setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(Element.FIRE).get(WeaponType.GREATSWORD)))); }
		if (tt > 427 && tt < 440) look(mc, 25, 10);
		if (tt == 431) mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
		if (tt == 434) shot(mc, "69_fp_greatsword_slash");
		if (tt == 438) armorSet(server, "orichalcum");
		// 초월 성장 창
		if (tt == 442) server.execute(() -> { ServerPlayer p = sp(server);
			com.elementalweapons.growth.Growth g = ModGrowth.get(p);
			ModGrowth.set(p, new com.elementalweapons.growth.Growth(100, 0, 0, g.str(), g.mag(), g.vit(), g.agi(), g.cls()));
			ModGrowth.addParagonXp(p, 900_000);
			ModGrowth.spendParagon(p, 0, 9); ModGrowth.spendParagon(p, 2, 6); ModGrowth.spendParagon(p, 3, 4);
			ModGrowth.setParagon(p, ModGrowth.paragon(p).withBest(12)); });
		if (tt == 455) { com.elementalweapons.client.growth.GrowthScreen.paragonMode = true; mc.gui.setScreen(new GrowthScreen()); }
		if (tt == 472) shot(mc, "70_paragon_screen");
		if (tt == 474) { mc.gui.setScreen(null); com.elementalweapons.client.growth.GrowthScreen.paragonMode = false; }
		// 원소 균열
		if (tt == 480) server.execute(() -> { ServerPlayer p = sp(server); p.teleportTo(0.5, 172, 50.5);
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode creative " + p.getScoreboardName());
			ModGrowth.setParagon(p, ModGrowth.paragon(p).withBest(7));
			com.elementalweapons.rift.RiftItems.open(p, false); });
		if (tt == 481) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		if (tt > 481 && tt < 600) look(mc, 0, 32);
		if (tt == 575) shot(mc, "71_rift");
		if (tt == 600) server.execute(() -> { for (var r : new ArrayList<>(com.elementalweapons.rift.RiftItems.ACTIVE)) r.fail("테스트 종료"); com.elementalweapons.rift.RiftItems.ACTIVE.clear(); });
		// 보스방 (화염 지역: 이그니스)
		var ar = com.elementalweapons.world.sky.Arenas.of("ignis");
		if (ar != null) {
			if (tt == 610) server.execute(() -> { ServerPlayer p = sp(server);
				p.getAbilities().flying = true; p.getAbilities().mayfly = true; p.onUpdateAbilities();
				p.teleportTo(ar.x() + 0.5, ar.floor() + 30, ar.z() + 50.5); });
			if (tt == 611) mc.options.setCameraType(CameraType.FIRST_PERSON);
			if (tt > 611 && tt < 820) { mc.player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); lookAt(mc, ar.x(), ar.floor(), ar.z()); }
			if (tt == 815) shot(mc, "72_arena_overview");
			if (tt == 820) server.execute(() -> { ServerPlayer p = sp(server);
				p.getAbilities().flying = false; p.onUpdateAbilities();
				p.teleportTo(ar.x() + 0.5, ar.floor() + 1, ar.z() + 15.5);
				ServerLevel level = (ServerLevel) p.level();
				var boss = com.elementalweapons.boss.ModEntities.BOSSES.get("ignis").create(level, EntitySpawnReason.COMMAND);
				boss.snapTo(ar.x() + 0.5, ar.floor() + 3, ar.z() + 0.5, 0, 0);
				level.addFreshEntity(boss);
				bossRef = boss;
				com.elementalweapons.boss.BossFight.start(level, boss, new net.minecraft.world.phys.Vec3(ar.x() + 0.5, ar.floor() + 1, ar.z() + 0.5), ar); });
			if (tt == 821) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			if (tt > 821 && tt < 920) lookAt(mc, ar.x(), ar.floor() + 4, ar.z());
			if (tt == 860) shot(mc, "73_arena_fight");
			if (tt == 865) server.execute(() -> { if (bossRef != null) bossRef.debugDamage((ServerLevel) bossRef.level(), (long) (bossRef.maxBigHealth() * 0.7)); });
			if (tt == 905) shot(mc, "74_arena_phase3");
			if (tt == 915) server.execute(() -> { if (bossRef != null) bossRef.discard(); bossRef = null; ServerPlayer p = sp(server);
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode survival " + p.getScoreboardName()); });
		}
		// 나무 무기 1인칭 + 스킬바 / 속성 진화 창 / 스킬 연출
		if (tt == 932) server.execute(() -> { ServerPlayer p = sp(server); p.teleportTo(0.5, 172, 48.5);
			ModGrowth.set(p, ModGrowth.get(p).withClass(com.elementalweapons.item.PlayerClass.KNIGHT.ordinal()));
			p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WOODEN.get(WeaponType.SWORD)));
			p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.WOODEN.get(WeaponType.SHIELD))); });
		if (tt == 933) mc.options.setCameraType(CameraType.FIRST_PERSON);
		if (tt > 933 && tt < 960) look(mc, 0, 4);
		if (tt == 955) shot(mc, "75_wooden_firstperson");
		if (tt == 958) server.execute(() -> sp(server).setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY));
		if (tt == 960) mc.gui.setScreen(new com.elementalweapons.client.skill.EvolveScreen());
		if (tt == 975) shot(mc, "76_evolve_screen");
		if (tt == 977) mc.gui.setScreen(null);
		if (tt >= 980 && tt < 980 + SKILL_SHOTS.length * 40) skillDemo(mc, server, tt - 980);
		if (tt == 1310) { mc.options.setCameraType(CameraType.FIRST_PERSON); armorSet(server, "orichalcum"); }
	}

	private static com.elementalweapons.boss.ElementalBoss bossRef;

	/** 스킬 연출 촬영: {무기 종류, 속성, 슬롯, 직업} */
	private static final Object[][] SKILL_SHOTS = {
			{WeaponType.GREATSWORD, Element.FIRE, 1, com.elementalweapons.item.PlayerClass.WARRIOR},
			{WeaponType.SCYTHE, Element.DARK, 2, com.elementalweapons.item.PlayerClass.REAPER},
			{WeaponType.STAFF, Element.LIGHT, 2, com.elementalweapons.item.PlayerClass.MAGE},
			{WeaponType.HAMMER, Element.WIND, 0, com.elementalweapons.item.PlayerClass.WARRIOR},
			{WeaponType.SWORD, Element.WATER, 1, com.elementalweapons.item.PlayerClass.KNIGHT},
			{WeaponType.BOW, Element.ELECTRIC, 2, com.elementalweapons.item.PlayerClass.RANGER},
			{WeaponType.BOOK, Element.GRASS, 2, com.elementalweapons.item.PlayerClass.SUPPORT},
			{WeaponType.DAGGER, Element.FIRE, 1, com.elementalweapons.item.PlayerClass.ASSASSIN},
	};

	private static void skillDemo(Minecraft mc, IntegratedServer server, int tt) {
		int idx = tt / 40, k = tt % 40;
		if (idx >= SKILL_SHOTS.length) return;
		Object[] q = SKILL_SHOTS[idx];
		WeaponType wt = (WeaponType) q[0]; Element el = (Element) q[1]; int slot = (Integer) q[2];
		var cls = (com.elementalweapons.item.PlayerClass) q[3];
		if (k == 0) {
			server.execute(() -> { ServerPlayer p = sp(server);
				ModGrowth.set(p, ModGrowth.get(p).withClass(cls.ordinal()));
				ItemStack st = new ItemStack(ModItems.WEAPONS.get(el).get(wt));
				com.elementalweapons.growth.Evolution.setTier(st, 4);
				p.setItemSlot(EquipmentSlot.MAINHAND, st);
				p.teleportTo(0.5, 172, 48.5); });
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		}
		if (k > 0) look(mc, 0, 22);
		if (k == 8) com.elementalweapons.client.skill.SkillClient.press(slot);
		if (k == 15) shot(mc, String.format("8%d_skill_%s_%d", idx, wt.id, slot));
		if (k == 26 && (wt == WeaponType.STAFF || wt == WeaponType.BOOK || wt == WeaponType.SCYTHE)) shot(mc, String.format("8%d_skill_%s_%d_b", idx, wt.id, slot));
	}

	private static void lookAt(Minecraft mc, double x, double y, double z) {
		double ddx = x + 0.5 - mc.player.getX(), ddz = z + 0.5 - mc.player.getZ(), ddy = y - mc.player.getEyeY();
		look(mc, (float) Math.toDegrees(Math.atan2(-ddx, ddz)), (float) -Math.toDegrees(Math.atan2(ddy, Math.hypot(ddx, ddz))));
	}

	private static void townScenes(Minecraft mc, IntegratedServer server, int tt) {
		if (tt < 1320) { demo(mc, server, tt); return; }
		tt -= 1320;
		double[][] sc = scenes();
		int per = 420;
		int idx = tt / per, k = tt % per;
		if (idx >= sc.length) { if (k == 5) { log("DONE"); mc.stop(); } return; }
		double[] c = sc[idx];
		if (k == 0) mc.options.setCameraType(CameraType.FIRST_PERSON);
		if (k == 0) server.execute(() -> {
			ServerPlayer p = sp(server);
			p.getAbilities().flying = true; p.getAbilities().mayfly = true; p.onUpdateAbilities();
			p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
			p.teleportTo(c[0] + 0.5, c[1], c[2] + 0.5);
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set " + (long) c[6]);
		});
		if (k == per - 40) server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set " + (long) c[6]));
		if (k > 0) {
			double ddx = c[3] - mc.player.getX(), ddz = c[5] - mc.player.getZ(), ddy = c[4] - mc.player.getEyeY();
			float yaw = (float) Math.toDegrees(Math.atan2(-ddx, ddz));
			float pitch = (float) -Math.toDegrees(Math.atan2(ddy, Math.hypot(ddx, ddz)));
			look(mc, yaw, pitch);
			mc.player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
		}
		if (k == per - 10) shot(mc, String.format("5%02d_sky_scene", idx));
		if (k == per - 12) server.execute(() -> { ServerPlayer p = sp(server);
			int n = p.level().getEntitiesOfClass(com.elementalweapons.mob.ElementalMob.class, p.getBoundingBox().inflate(64)).size();
			int cc = p.level().getEntitiesOfClass(com.elementalweapons.mob.ElementalCreature.class, p.getBoundingBox().inflate(64)).size();
			log("장면 " + idx + " 주변 몹 " + n + " / 동물 " + cc); });
	}

	private static void look(Minecraft mc, float yaw, float pitch) {
		mc.player.setYRot(yaw); mc.player.setXRot(pitch);
		mc.player.setYHeadRot(yaw);
	}

	private static void aim(Minecraft mc, Entity e) {
		double dy = e.getY() + e.getBbHeight() * 0.5 - (mc.player.getY() + 1.62);
		double dz = e.getZ() - mc.player.getZ();
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.max(1, dz)));
		look(mc, 0, pitch);
	}

	private static void setup(IntegratedServer server) {
		ServerPlayer p = sp(server);
		ServerLevel level = (ServerLevel) p.level();
		int bx = (int) Math.floor(p.getX()), bz = (int) Math.floor(p.getZ());
		int top = 0;
		for (int dx = -4; dx <= 4; dx++) for (int dz = -2; dz <= 40; dz++)
			top = Math.max(top, level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx + dx, bz + dz));
		BlockState floor = ModBlocks.BLOCKS.containsKey("blossom_grass") ? ModBlocks.BLOCKS.get("blossom_grass").defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
		for (int dx = -5; dx <= 5; dx++) for (int dz = -3; dz <= 42; dz++)
			level.setBlock(new BlockPos(bx + dx, top, bz + dz), floor, 3);
		baseX = bx + 0.5; baseY = top + 1; baseZ = bz + 0.5;
		p.setGameMode(GameType.SURVIVAL);
		p.getAbilities().invulnerable = true;
		p.onUpdateAbilities();
		p.teleportTo(baseX, baseY, baseZ);
		Item[] hot = {ModItems.WEAPONS.get(Element.ELECTRIC).get(WeaponType.STAFF), ModItems.WEAPONS.get(Element.FIRE).get(WeaponType.GREATSWORD),
				ModItems.WEAPONS.get(Element.LIGHT).get(WeaponType.SWORD), ModItems.WEAPONS.get(Element.DARK).get(WeaponType.DAGGER),
				ModGear.ITEMS.get("orichalcum_pickaxe"), ModItems.ELEMENT_ESSENCE, ModMobs.COOKED_ELEMENTAL_MEAT};
		for (int i = 0; i < hot.length; i++) if (hot[i] != null) p.getInventory().setItem(i, new ItemStack(hot[i], i == 5 ? 12 : 1));
		long xp = Math.round(Growth.need(23) * 0.68);
		ModGrowth.set(p, new Growth(23, xp, 3, 18, 10, 14, 10, 3));
		ModGrowth.applyStats(p);
		log("setup at " + baseX + "," + baseY + "," + baseZ);
	}

	/** 무기 진열 벽: 액자 7열 × 7행 (위에서부터 종류, 가로는 속성) */
	private static void showcase(IntegratedServer server) {
		ServerLevel level = (ServerLevel) sp(server).level();
		int wz = (int) Math.floor(baseZ) + 9, by = (int) Math.floor(baseY);
		WeaponType[] order = {WeaponType.STAFF, WeaponType.GREATSWORD, WeaponType.HAMMER, WeaponType.SWORD, WeaponType.SHIELD, WeaponType.DAGGER, WeaponType.BOOK, WeaponType.SCYTHE, WeaponType.BOW};
		BlockState wall = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
		for (int dx = -5; dx <= 5; dx++) for (int dy = -2; dy <= 9; dy++)
			level.setBlock(new BlockPos((int) Math.floor(baseX) + dx, by + dy, wz), dx == -5 || dx == 5 || dy == -2 || dy == 9 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : wall, 3);
		for (int c = 0; c < 9; c++) {   // 맨 아래 줄: 나무 무기
			BlockPos pos = new BlockPos((int) Math.floor(baseX) - 4 + c, by - 1, wz - 1);
			net.minecraft.world.entity.decoration.GlowItemFrame f = new net.minecraft.world.entity.decoration.GlowItemFrame(level, pos, net.minecraft.core.Direction.NORTH);
			f.setItem(new ItemStack(ModItems.WOODEN.get(WeaponType.values()[c])));
			level.addFreshEntity(f); gallery.add(f);
		}
		// 단계 벽: 1~4단계 (가로) × 대검·지팡이·낫·활 (세로)
		int tx = (int) Math.floor(baseX) + 12;
		WeaponType[] tw = {WeaponType.GREATSWORD, WeaponType.STAFF, WeaponType.SCYTHE, WeaponType.BOW};
		Element[] te = {Element.FIRE, Element.WATER, Element.DARK, Element.ELECTRIC};
		for (int dx = -3; dx <= 4; dx++) for (int dy = -1; dy <= 5; dy++)
			level.setBlock(new BlockPos(tx + dx, by + dy, wz), dx == -3 || dx == 4 || dy == -1 || dy == 5 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : wall, 3);
		for (int r = 0; r < 4; r++) for (int t = 0; t < 4; t++) {
			BlockPos pos = new BlockPos(tx - 2 + t * 2 - (t > 1 ? 1 : 0), by + 4 - r, wz - 1);
			net.minecraft.world.entity.decoration.GlowItemFrame f = new net.minecraft.world.entity.decoration.GlowItemFrame(level, pos, net.minecraft.core.Direction.NORTH);
			ItemStack st = new ItemStack(ModItems.WEAPONS.get(te[r]).get(tw[r]));
			com.elementalweapons.growth.Evolution.setTier(st, t + 1);
			f.setItem(st);
			level.addFreshEntity(f); gallery.add(f);
		}
		for (int r = 0; r < order.length; r++) {
			for (int c = 0; c < 7; c++) {
				BlockPos pos = new BlockPos((int) Math.floor(baseX) - 3 + c, by + 8 - r, wz - 1);
				net.minecraft.world.entity.decoration.GlowItemFrame f = new net.minecraft.world.entity.decoration.GlowItemFrame(level, pos, net.minecraft.core.Direction.NORTH);
				f.setItem(new ItemStack(ModItems.WEAPONS.get(Element.values()[c]).get(order[r])));
				level.addFreshEntity(f);
				gallery.add(f);
			}
		}
	}

	private static void gallery(IntegratedServer server, WeaponType wt) {
		ServerLevel level = (ServerLevel) sp(server).level();
		int i = 0;
		for (Element el : Element.values()) {
			Entity e = net.minecraft.world.entity.EntityTypes.HUSK.create(level, EntitySpawnReason.COMMAND);
			if (e != null) e.addTag(com.elementalweapons.world.VanillaPurge.ALLOWED);
			if (e == null) continue;
			e.snapTo(baseX + (i - 3) * 1.25, baseY, baseZ + 3.2);
			e.setYRot(180);
			if (e instanceof Mob m) {
				m.setNoAi(true); m.setYHeadRot(180); m.setYBodyRot(180);
				m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WEAPONS.get(el).get(wt)));
			}
			level.addFreshEntity(e);
			gallery.add(e);
			i++;
		}
	}

	private static void spawn(IntegratedServer server, EntityType<?> type) {
		ServerLevel level = (ServerLevel) sp(server).level();
		Entity e = type.create(level, EntitySpawnReason.COMMAND);
		if (e == null) { log("create failed " + type); return; }
		double dist = 5 + e.getBbWidth() * 1.6 + e.getBbHeight() * 0.7;
		e.snapTo(baseX, baseY, baseZ + dist);
		e.setYRot(215);
		if (e instanceof Mob m) { m.setNoAi(true); m.setYHeadRot(215); m.setYBodyRot(215); }
		level.addFreshEntity(e);
		current = e;
	}
}
