package com.elementalweapons.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.joml.Vector4f;

import com.elementalweapons.ElementalWeaponsMod;

/**
 * 일부 그래픽 드라이버(인텔 Arc에서 확인)는 게임을 켠 뒤 화면 크기 텍스처를 처음 지울 때 딱 한 번 0.7초쯤 멈춤.
 * 보통은 접속 직후(메뉴 배경 흐림용 텍스처를 버릴 때) 걸리므로, 게임을 켤 때 메뉴 화면이 나온 직후 하나 만들고 지워 미리 끝내 둠.
 * (로딩 화면이 떠 있는 동안에는 너무 일러서 효과가 없음)
 */
public final class DriverWarmup {
	private DriverWarmup() {}
	private static final int WAIT = 5;
	private static RenderTarget target;
	private static int ticks;
	private static boolean done;

	public static void initialize() { ClientTickEvents.END_CLIENT_TICK.register(DriverWarmup::tick); }

	private static void tick(Minecraft mc) {
		if (done || mc.gui.overlay() != null) return;
		if (mc.level != null && target == null) { done = true; return; }   // 메뉴를 거치지 않고 바로 들어간 경우
		try {
			if (target == null) {
				RenderTarget main = mc.gameRenderer.mainRenderTarget();
				target = new TextureTarget("elementalweapons warmup", main.width, main.height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
				// 한 번 써야 드라이버가 실제로 메모리를 잡음
				RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), new Vector4f(), target.getDepthTexture(), 1.0);
			} else if (++ticks >= WAIT) {
				done = true;
				long t0 = System.nanoTime();
				target.destroyBuffers();
				target = null;
				ElementalWeaponsMod.LOGGER.info("[WARMUP] 그래픽 드라이버 준비 {}ms", (System.nanoTime() - t0) / 1_000_000);
			}
		} catch (Throwable e) {
			done = true;
			ElementalWeaponsMod.LOGGER.warn("[WARMUP] 건너뜀", e);
		}
	}
}