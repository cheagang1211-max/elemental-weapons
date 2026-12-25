package com.elementalweapons.item;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 자력: 땅에 떨어진 아이템이 가까운 플레이어에게 끌려와 저절로 주워짐.
 * 가방에 넣을 자리가 없거나, 내가 직접 버린 아이템이거나, 아직 주울 수 없는 아이템은 끌어오지 않음.
 */
public final class ItemMagnet {
	private ItemMagnet() {}

	/** 끌어오는 거리 (칸) */
	public static final double RANGE = 6;

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerLevel l : server.getAllLevels()) if (!l.players().isEmpty()) pull(l, l.players());
		});
	}

	/** 아이템마다 가장 가까운 플레이어 한 명에게 끌려감 */
	public static void pull(ServerLevel level, List<ServerPlayer> players) {
		Map<ItemEntity, ServerPlayer> near = new IdentityHashMap<>();
		for (ServerPlayer p : players) {
			if (!p.isAlive() || p.isSpectator()) continue;
			for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(RANGE), e -> wants(p, e))) {
				ServerPlayer q = near.get(e);
				if (q == null || p.distanceToSqr(e) < q.distanceToSqr(e)) near.put(e, p);
			}
		}
		near.forEach((e, p) -> {
			Vec3 d = p.position().add(0, p.getBbHeight() * 0.4, 0).subtract(e.position());
			double far = d.length();
			if (far > RANGE + 1) return;
			if (far < 1.3) { e.playerTouch(p); return; }
			Vec3 v = d.scale((0.25 + 0.35 * (1 - far / (RANGE + 1))) / far);
			if (e.horizontalCollision) v = new Vec3(v.x, 0.3, v.z);   // 턱에 걸리면 타고 넘음
			e.setDeltaMovement(v);
			e.needsSync = true;
		});
	}

	private static boolean wants(ServerPlayer p, ItemEntity e) {
		if (!e.isAlive() || e.hasPickUpDelay() || e.getOwner() == p) return false;
		var inv = p.getInventory();
		return inv.getFreeSlot() >= 0 || inv.getSlotWithRemainingSpace(e.getItem()) >= 0;
	}
}
