package com.elementalweapons.client.mesh;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;

import com.elementalweapons.ElementalWeaponsMod;

/** 무기 메쉬 캐시 (assets/elementalweapons/meshes/<이름>.wmsh). 게임을 켤 때 뒤에서 미리 읽어 두어 접속 순간에 멈추지 않게 함 */
public final class MeshLibrary {
	private MeshLibrary() {}
	private static final Map<String, Optional<WeaponMesh>> CACHE = new ConcurrentHashMap<>();

	public static void initialize() {
		ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
			Thread t = new Thread(() -> preload(mc), "elementalweapons-mesh-preload");
			t.setDaemon(true);
			t.setPriority(Thread.MIN_PRIORITY);
			t.start();
		});
	}

	private static void preload(Minecraft mc) {
		try {
			long t0 = System.nanoTime();
			int n = 0;
			for (var id : mc.getResourceManager().listResources("meshes", p -> p.getNamespace().equals(ElementalWeaponsMod.MOD_ID) && p.getPath().endsWith(".wmsh")).keySet()) {
				String p = id.getPath();
				get(p.substring("meshes/".length(), p.length() - ".wmsh".length()));
				n++;
			}
			ElementalWeaponsMod.LOGGER.info("[MESH] 무기 모델 {}개를 미리 읽음 ({}ms)", n, (System.nanoTime() - t0) / 1_000_000);
		} catch (Throwable e) {
			ElementalWeaponsMod.LOGGER.warn("[MESH] 미리 읽기 실패 (필요할 때 읽음)", e);
		}
	}

	public static WeaponMesh get(String name) {
		Optional<WeaponMesh> m = CACHE.get(name);
		return (m != null ? m : CACHE.computeIfAbsent(name, MeshLibrary::load)).orElse(null);
	}

	private static Optional<WeaponMesh> load(String n) {
		try {
			Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(ElementalWeaponsMod.id("meshes/" + n + ".wmsh"));
			if (r.isEmpty()) { ElementalWeaponsMod.LOGGER.warn("[MESH] 없음: {}", n); return Optional.empty(); }
			try (InputStream in = r.get().open()) { return Optional.of(WeaponMesh.read(in)); }
		} catch (Exception e) {
			ElementalWeaponsMod.LOGGER.error("[MESH] 읽기 실패: {}", n, e);
			return Optional.empty();
		}
	}

	/** 리소스 다시 불러오기 때 비움 */
	public static void clear() { CACHE.clear(); }
}