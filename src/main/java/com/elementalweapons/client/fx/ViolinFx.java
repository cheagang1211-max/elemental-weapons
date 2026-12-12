package com.elementalweapons.client.fx;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;

/**
 * 어둠 마법사 궁극기 '심연의 협주곡': 지팡이가 서서히 바이올린으로 변했다가 끝나면 다시 지팡이로.
 * 엔티티마다 시작 시각을 기억하고, 그리는 쪽(손에 든 물건·팔 자세)에서 진행도를 물어봄.
 */
public final class ViolinFx {
	private ViolinFx() {}
	private record Run(long start, int ticks) {}
	private static final Map<Integer, Run> RUNS = new HashMap<>();
	public static final int MORPH = 30, BACK = 20;

	public static void start(int entity, int ticks) {
		var l = Minecraft.getInstance().level;
		if (l != null) RUNS.put(entity, new Run(l.getGameTime(), ticks));
	}

	/** 시작 후 경과 틱 (진행 중이 아니면 -1) */
	public static float age(int entity, float partial) {
		Run r = RUNS.get(entity);
		var l = Minecraft.getInstance().level;
		if (r == null || l == null) return -1;
		float a = l.getGameTime() - r.start + partial;
		if (a > r.ticks || a < 0) { if (a > r.ticks + 40) RUNS.remove(entity); return -1; }
		return a;
	}

	/** 0 = 지팡이, 1 = 바이올린 (변신 중에는 그 사이) */
	public static float morph(int entity, float partial) {
		float a = age(entity, partial);
		if (a < 0) return 0;
		Run r = RUNS.get(entity);
		if (a < MORPH) return smooth(a / MORPH);
		if (a > r.ticks - BACK) return smooth((r.ticks - a) / BACK);
		return 1;
	}

	/** 연주 자세가 얼마나 들어갔는지 (변신이 반쯤 되면 들기 시작) */
	public static float pose(int entity, float partial) {
		float m = morph(entity, partial);
		return smooth((m - 0.35F) / 0.65F);
	}

	private static float smooth(float x) { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); }
}
