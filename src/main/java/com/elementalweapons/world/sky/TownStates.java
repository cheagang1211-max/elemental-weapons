package com.elementalweapons.world.sky;

import net.minecraft.world.level.block.state.BlockState;

/** 다른 꾸러미에서도 블록 이름으로 블록을 얻기 */
public final class TownStates {
	private TownStates() {}
	public static BlockState of(String id) { return TownModel.st(id); }
}
