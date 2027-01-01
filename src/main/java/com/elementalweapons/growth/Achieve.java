package com.elementalweapons.growth;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.Enhancement;

/**
 * 이 세계 전용 도전과제 중 코드로 주는 것 (data/elementalweapons/advancement, tools/achievements/gen.py).
 * 상태로 판단하는 것은 2초마다 확인하고, 순간 행동(스킬·결투·보스 등)은 그 자리에서 줌.
 */
public final class Achieve {
	private Achieve() {}

	public static void grant(ServerPlayer p, String path) { grant(p, path, "done"); }

	public static void grant(ServerPlayer p, String path, String crit) {
		MinecraftServer s = p.level().getServer();
		if (s == null) return;
		AdvancementHolder h = s.getAdvancements().get(ElementalWeaponsMod.id(path));
		if (h == null) return;
		if (!p.getAdvancements().getOrStartProgress(h).isDone()) p.getAdvancements().award(h, crit);
	}

	/** 보스 처치 (보스 근처에 있던 모두) */
	public static void boss(ServerPlayer p, String id) {
		grant(p, "bosses/" + id);
		grant(p, "bosses/all", id);
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 40 != 7) return;
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				try { check(p); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[도전과제] 확인 오류", t); }
			}
		});
	}

	private static void check(ServerPlayer p) {
		if (Characters.choosing(p)) return;
		// 지역 도착
		var bk = p.level().getBiome(p.blockPosition()).unwrapKey();
		if (bk.isPresent() && bk.get().identifier().getNamespace().equals(ElementalWeaponsMod.MOD_ID)) {
			String b = bk.get().identifier().getPath();
			grant(p, "explore/" + b, "v");
			grant(p, "explore/all", b);
		}
		Growth g = ModGrowth.get(p);
		if (g.cls() > 0) grant(p, "journey/class");
		if (Evolution.element(p) >= 0) grant(p, "journey/evolve");
		int lv = g.level();
		if (lv >= 30) grant(p, "journey/lv30");
		if (lv >= 60) grant(p, "journey/lv60");
		if (lv >= 100) grant(p, "journey/lv100");
		if (lv >= 150) grant(p, "journey/lv150");
		if (lv >= Growth.MAX_LEVEL) grant(p, "journey/lv200");
		if (ModGrowth.paragon(p).level() >= 1) grant(p, "journey/paragon");
		int stage = Jobs.get(p).stage();
		if (stage >= 2) grant(p, "journey/job2");
		if (stage >= 3) grant(p, "journey/job3");
		Characters.Roster r = p.getAttached(Characters.ROSTER);
		if (r != null) {
			int used = 1;
			for (int i = 0; i < r.slots().size(); i++) if (i != r.active() && !r.slots().get(i).isEmpty()) used++;
			if (used >= 2) grant(p, "journey/second");
		}
		int best = 0;
		for (ItemStack st : p.getInventory()) if (st.getItem() instanceof ElementalWeaponItem) best = Math.max(best, Enhancement.level(st));
		if (best >= 5) grant(p, "craft/enh5");
		if (best >= 10) grant(p, "craft/enh10");
		if (best >= 15) grant(p, "craft/enh15");
		if (best >= Enhancement.MAX) grant(p, "craft/enh30");
		for (int i = 0; i < CoreForge.IDS.length; i++) if (CoreForge.level(p, i) > 0) { grant(p, "craft/core"); break; }
	}

	/**
	 * 도전과제 첫 달성 보상 — 테두리 모양(일반·목표·도전)에 따라
	 * 일반: 원소 가루 8 + 강화석 2 + 다음 레벨 경험치 15%
	 * 목표: 원소 가루 24 + 강화석 6 + 가호석 1 + 40%
	 * 도전: 원소 정수 1 + 강화석 12 + 가호석 3 + 한 레벨 분량
	 */
	public static void reward(ServerPlayer p, AdvancementHolder h) {
		if (!h.id().getNamespace().equals(ElementalWeaponsMod.MOD_ID)) return;
		var disp = h.value().display().orElse(null);
		if (disp == null || h.value().parent().isEmpty()) return;   // 탭 시작(루트)은 보상 없음
		var frame = disp.type();
		net.minecraft.world.item.Item dust = com.elementalweapons.world.ModBlocks.item("element_dust");
		java.util.List<ItemStack> items = new java.util.ArrayList<>();
		double xpPart;
		switch (frame) {
			case CHALLENGE -> { items.add(new ItemStack(com.elementalweapons.item.ModItems.ELEMENT_ESSENCE, 1));
				items.add(new ItemStack(com.elementalweapons.item.ModItems.ENHANCE_STONE, 12)); items.add(new ItemStack(com.elementalweapons.item.ModItems.BLESS_STONE, 3)); xpPart = 1.0; }
			case GOAL -> { items.add(new ItemStack(dust, 24)); items.add(new ItemStack(com.elementalweapons.item.ModItems.ENHANCE_STONE, 6));
				items.add(new ItemStack(com.elementalweapons.item.ModItems.BLESS_STONE, 1)); xpPart = 0.4; }
			default -> { items.add(new ItemStack(dust, 8)); items.add(new ItemStack(com.elementalweapons.item.ModItems.ENHANCE_STONE, 2)); xpPart = 0.15; }
		}
		Growth g = ModGrowth.get(p);
		long xp = Math.max(20, Math.round(Growth.need(Math.max(1, g.level())) * xpPart));
		StringBuilder sb = new StringBuilder();
		for (ItemStack st : items) {
			if (sb.length() > 0) sb.append(", ");
			sb.append(st.getHoverName().getString()).append(" ×").append(st.getCount());
			ItemStack c = st.copy(); p.getInventory().add(c); if (!c.isEmpty()) p.spawnAtLocation((net.minecraft.server.level.ServerLevel) p.level(), c);
		}
		ModGrowth.addXp(p, xp);
		net.minecraft.ChatFormatting col = switch (frame) { case CHALLENGE -> net.minecraft.ChatFormatting.LIGHT_PURPLE; case GOAL -> net.minecraft.ChatFormatting.GOLD; default -> net.minecraft.ChatFormatting.GREEN; };
		p.sendSystemMessage(net.minecraft.network.chat.Component.literal("🎁 [" + disp.title().getString() + "] 보상: ").withStyle(col)
				.append(net.minecraft.network.chat.Component.literal(sb + ", 경험치 +" + xp).withStyle(net.minecraft.ChatFormatting.WHITE)));
		p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, frame == net.minecraft.advancements.AdvancementType.TASK ? 1.6F : 1.1F);
	}

	/** 투기장 승리 (통산 n승) */
	public static void duelWin(ServerPlayer p, int wins) {
		grant(p, "journey/duel");
		if (wins >= 10) grant(p, "journey/duel10");
	}

}
