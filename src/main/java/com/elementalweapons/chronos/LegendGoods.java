package com.elementalweapons.chronos;

import com.elementalweapons.trial.TrialTower;
import com.elementalweapons.world.ModBlocks;
import com.elementalweapons.world.sky.Chronos;
import com.elementalweapons.world.sky.DragonGrave;
import com.elementalweapons.world.sky.Topos;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * 레전더리 직업의 재료는 저마다의 땅에서만 나옴
 *  시간의 파편: 크로노스 (테마 마을·시련의 탑·태엽 심장 포함) / 용의 비늘: 용의 무덤 / 공간의 조각: 토포스
 *  같은 몬스터가 균열이나 심연에 나타나도 거기서는 떨어뜨리지 않고, 옮겨 심은 원석은 원석 그대로 돌아옴
 */
public final class LegendGoods {
	private LegendGoods() {}

	private static final String[] GOODS = {"time_shard", "dragon_scale", "space_shard"}, ORE = {"chrono_ore", "dragon_ore", "topos_ore"};

	private static int kind(ItemStack s) { for (int i = 0; i < 3; i++) if (s.is(ModBlocks.item(GOODS[i]))) return i; return -1; }

	/** 이 자리에서 나와도 되는 재료인가 (0 시간, 1 용, 2 공간) */
	private static boolean home(int k, Vec3 at) {
		return switch (k) {
			case 0 -> Chronos.inside(at.x, at.z) || TrialTower.inRoom(at) || HeartDefense.inRoom(at);
			case 1 -> DragonGrave.inside(at.x, at.z);
			default -> Topos.inside(at.x, at.z);
		};
	}
	public static boolean timeHome(Vec3 at) { return home(0, at); }

	public static void initialize() {
		LootTableEvents.MODIFY_DROPS.register((table, ctx, drops) -> {
			Vec3 at = ctx.getOptional(LootContextParams.ORIGIN);
			if (at == null) return;
			boolean block = ctx.hasParameter(LootContextParams.BLOCK_STATE);
			for (int i = drops.size() - 1; i >= 0; i--) {
				int k = kind(drops.get(i)); if (k < 0 || ctx.getLevel() == ctx.getLevel().getServer().overworld() && home(k, at)) continue;
				Item ore = block ? ModBlocks.item(ORE[k]) : null;
				if (ore != null) drops.set(i, new ItemStack(ore)); else drops.remove(i);
			}
		});
	}
}
