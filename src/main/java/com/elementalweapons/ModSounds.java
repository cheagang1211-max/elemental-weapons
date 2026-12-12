package com.elementalweapons;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** 모드 효과음·배경음 */
public final class ModSounds {
	private ModSounds() {}

	/** 어둠 마법사 궁극기 '심연의 협주곡' 바이올린 곡 (tools/sound/symphony.py 로 직접 작곡·합성) */
	public static final SoundEvent DARK_SYMPHONY = register("dark_symphony");

	private static SoundEvent register(String name) {
		var id = ElementalWeaponsMod.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void initialize() {}
}
