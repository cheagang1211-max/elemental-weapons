package com.elementalweapons.client.mesh;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;

import com.elementalweapons.ElementalWeaponsMod;

/** 무기 메쉬 캐시 (assets/elementalweapons/meshes/<이름>.wmsh) */
public final class MeshLibrary {
	private MeshLibrary() {}
	private static final Map<String, Optional<WeaponMesh>> CACHE = new HashMap<>();

	public static synchronized WeaponMesh get(String name) {
		return CACHE.computeIfAbsent(name, n -> {
			try {
				Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(ElementalWeaponsMod.id("meshes/" + n + ".wmsh"));
				if (r.isEmpty()) { ElementalWeaponsMod.LOGGER.warn("[MESH] 없음: {}", n); return Optional.empty(); }
				try (InputStream in = r.get().open()) { return Optional.of(WeaponMesh.read(in)); }
			} catch (Exception e) {
				ElementalWeaponsMod.LOGGER.error("[MESH] 읽기 실패: {}", n, e);
				return Optional.empty();
			}
		}).orElse(null);
	}

	/** 리소스 다시 불러오기 때 비움 */
	public static synchronized void clear() { CACHE.clear(); }
}
