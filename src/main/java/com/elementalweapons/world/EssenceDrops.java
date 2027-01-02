package com.elementalweapons.world;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import com.elementalweapons.item.ModItems;
import com.elementalweapons.mob.ElementalMob;

/**
 * 원소 정수를 평소 사냥과 채굴에서도 조금씩
 *  몬스터: 플레이어가 쓰러뜨리면 3% / 광석: 캐면 6% (섬세한 손길로 원석째 나오면 없음)
 */
public final class EssenceDrops {
	private EssenceDrops() {}

	public static final float MOB = .03F, ORE = .06F;

	public static void initialize() {
		LootTableEvents.MODIFY_DROPS.register((table, ctx, drops) -> {
			var state = ctx.getOptional(LootContextParams.BLOCK_STATE);
			float chance = 0;
			if (state != null) {
				var id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
				if (!id.getNamespace().equals("elementalweapons") || !id.getPath().endsWith("_ore") || drops.isEmpty() || !(ctx.getOptional(LootContextParams.THIS_ENTITY) instanceof net.minecraft.world.entity.player.Player)) return;
				for (ItemStack s : drops) if (s.is(state.getBlock().asItem())) return;
				chance = ORE;
			} else if (ctx.getOptional(LootContextParams.THIS_ENTITY) instanceof ElementalMob && ctx.getOptional(LootContextParams.LAST_DAMAGE_PLAYER) != null) chance = MOB;
			if (chance > 0 && ctx.getRandom().nextFloat() < chance) drops.add(new ItemStack(ModItems.ELEMENT_ESSENCE));
		});
	}
}
