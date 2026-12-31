package com.elementalweapons.item;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.growth.Evolution;
import com.elementalweapons.growth.ModGrowth;

/**
 * 땅에 떨어진 원소 결정은 내 속성 것만 보이고 주워짐.
 * 다른 속성 결정은 그 사람 화면에서만 사라짐 (같은 자리의 다른 속성 플레이어에게는 그대로 보임).
 * 속성을 아직 고르지 않았으면 모두 보이고, 속성에 매이지 않는 직업은 하나도 보이지 않음.
 */
public final class OwnCrystal {
	private OwnCrystal() {}

	private static Map<Item, Element> of;

	/** 이 아이템이 결정이면 그 속성 */
	public static Element element(ItemStack s) {
		if (of == null) {
			Map<Item, Element> m = new IdentityHashMap<>();
			for (Element e : Element.values()) m.put(Enhancement.crystalFor(e), e);
			of = m;
		}
		return of.get(s.getItem());
	}

	/** 이 사람이 보고 주울 수 있는지 */
	public static boolean allowed(Player p, ItemStack s) {
		Element e = element(s);
		if (e == null) return true;
		int mine = Evolution.element(p);
		if (mine < 0) return true;
		return !ModGrowth.get(p).playerClass().special() && mine == e.ordinal();
	}
}
