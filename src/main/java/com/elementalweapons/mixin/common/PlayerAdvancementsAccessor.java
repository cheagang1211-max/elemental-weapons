package com.elementalweapons.mixin.common;

import java.nio.file.Path;

import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 캐릭터마다 도전과제 파일을 바꿔 끼우기 위해 저장 경로를 꺼냄 */
@Mixin(PlayerAdvancements.class)
public interface PlayerAdvancementsAccessor {
	@Accessor("playerSavePath")
	Path elementalweapons$path();
}
