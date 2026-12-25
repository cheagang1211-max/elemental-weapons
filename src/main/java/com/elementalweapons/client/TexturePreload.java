package com.elementalweapons.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import com.elementalweapons.ElementalWeaponsMod;

/** 갑옷 장식·무기 그림을 접속 전(메뉴 화면)에 조금씩 미리 올려 둠 → 접속 첫 화면에서 한꺼번에 읽느라 멈추지 않게 */
public final class TexturePreload {
	private TexturePreload() {}
	private static final int PER_TICK = 4;
	private static ArrayDeque<Identifier> queue;

	public static void initialize() { ClientTickEvents.END_CLIENT_TICK.register(TexturePreload::tick); }

	private static void tick(Minecraft mc) {
		if (mc.level != null || mc.gui.overlay() != null || (queue != null && queue.isEmpty())) return;
		if (queue == null) {
			List<Identifier> ids = new ArrayList<>(mc.getResourceManager().listResources("textures/entity/armor_deco",
					p -> p.getNamespace().equals(ElementalWeaponsMod.MOD_ID) && p.getPath().endsWith(".png")).keySet());
			Collections.sort(ids);
			queue = new ArrayDeque<>(ids);
			queue.addFirst(ElementalWeaponsMod.id("textures/entity/white_avatar.png"));
			queue.addFirst(com.elementalweapons.client.mesh.WeaponMeshRenderer.WHITE);
		}
		for (int i = 0; i < PER_TICK && !queue.isEmpty(); i++) mc.getTextureManager().getTexture(queue.poll());
	}
}