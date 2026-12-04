package com.elementalweapons.client.anim;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;

/**
 * 동작 하나 (애니메이션 클립). 몇 개의 핵심 자세(키)를 적어 두면 64칸으로 잘게 쪼개 굽고(베이크),
 * 재생할 때는 그 64칸 사이를 매 프레임 곡선으로 이어 부드럽게 움직임.
 *
 * 표기: "이름|모양|틱|채널 준비 정점 마무리;채널 ..."
 *  모양 S 보통 / Q 빠름 / H 묵직 / R 떨림(포효) / P 반복(연타·펄럭) / I 대기 동작 / D 쓰러짐(돌아오지 않음)
 *  채널 이름 뒤 ! = 회전(준비 없이 정점 값까지 한 방향으로 돌고 유지)
 *  줄 맨 앞 ~ = 바로 앞 동작의 좌우 반전
 */
public final class Clip {
	public static final int FRAMES = 64;

	public final String name;
	public final int ticks;
	public final boolean hold;
	private final float[][] frames;   // [FRAMES + 1][채널]

	private Clip(String name, int ticks, boolean hold, float[][] frames) {
		this.name = name; this.ticks = ticks; this.hold = hold; this.frames = frames;
	}

	/** out에 w배로 더함 (u: 0~1 진행도) */
	public void addTo(float u, float[] out, float w) {
		if (w <= 0) return;
		float x = Mth.clamp(u, 0, 1) * FRAMES;
		int i = Math.min((int) x, FRAMES - 1);
		float t = x - i;
		float[] a = frames[Math.max(i - 1, 0)], b = frames[i], c = frames[i + 1], d = frames[Math.min(i + 2, FRAMES)];
		float t2 = t * t, t3 = t2 * t;
		int n = Math.min(out.length, b.length);
		for (int k = 0; k < n; k++) {
			float v = 0.5F * (2 * b[k] + (-a[k] + c[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t2 + (-a[k] + 3 * b[k] - 3 * c[k] + d[k]) * t3);
			out[k] += v * w;
		}
	}

	// ------------------------------------------------------------------ 만들기
	public interface Channels { int index(String name); int count(); String mirror(String name); boolean negateOnMirror(String name); }

	/** 여러 줄을 한꺼번에 굽기 */
	public static List<Clip> parseAll(String[] specs, Channels ch) {
		List<Clip> out = new ArrayList<>();
		String prev = null;
		for (String sp : specs) {
			String s = sp;
			if (s.startsWith("~")) s = mirrorSpec(s.substring(1), prev, ch);
			out.add(parse(s, ch));
			prev = s;
		}
		return out;
	}

	private static String mirrorSpec(String name, String prev, Channels ch) {
		String[] h = prev.split("\\|");
		StringBuilder sb = new StringBuilder(name).append('|').append(h[1]).append('|').append(h[2]).append('|');
		for (String part : h[3].split(";")) {
			String[] tk = part.trim().split("\\s+");
			if (tk.length < 2) continue;
			boolean spin = tk[0].endsWith("!");
			String c = spin ? tk[0].substring(0, tk[0].length() - 1) : tk[0];
			boolean neg = ch.negateOnMirror(c);
			sb.append(ch.mirror(c)).append(spin ? "!" : "");
			for (int i = 1; i < tk.length; i++) sb.append(' ').append(neg ? -Float.parseFloat(tk[i]) : Float.parseFloat(tk[i]));
			sb.append(';');
		}
		return sb.toString();
	}

	public static Clip parse(String spec, Channels ch) {
		String[] h = spec.split("\\|");
		String name = h[0];
		char shape = h[1].charAt(0);
		int ticks = Integer.parseInt(h[2].trim());
		int n = ch.count();
		float[][] fr = new float[FRAMES + 1][n];
		for (String part : h[3].split(";")) {
			String[] tk = part.trim().split("\\s+");
			if (tk.length < 2) continue;
			boolean spin = tk[0].endsWith("!");
			int c = ch.index(spin ? tk[0].substring(0, tk[0].length() - 1) : tk[0]);
			if (c < 0) continue;
			if (spin) {
				float v = Float.parseFloat(tk[1]);
				for (int f = 0; f <= FRAMES; f++) {
					float u = f / (float) FRAMES;
					float k = Mth.clamp((u - 0.18F) / 0.52F, 0, 1);
					fr[f][c] += v * (k * k * (3 - 2 * k));
				}
				continue;
			}
			float a = Float.parseFloat(tk[1]), p = tk.length > 2 ? Float.parseFloat(tk[2]) : a, fo = tk.length > 3 ? Float.parseFloat(tk[3]) : p;
			float[][] keys = keys(shape, a, p, fo);
			for (int f = 0; f <= FRAMES; f++) {
				float u = f / (float) FRAMES;
				float v = hermite(keys, u);
				if (shape == 'R') v += Mth.sin(u * Mth.PI * 15) * 0.07F * Math.abs(p) * window(u, 0.42F, 0.82F);
				if (shape == 'P') v += Mth.sin(u * Mth.PI * 9) * 0.3F * Math.abs(p) * window(u, 0.22F, 0.86F);
				fr[f][c] += v;
			}
		}
		return new Clip(name, ticks, shape == 'D', fr);
	}

	private static float window(float u, float a, float b) {
		if (u <= a || u >= b) return 0;
		return Mth.sin((u - a) / (b - a) * Mth.PI);
	}

	/** 모양별 핵심 자세 시각 */
	private static float[][] keys(char shape, float a, float p, float f) {
		return switch (shape) {
			case 'Q' -> new float[][]{{0, 0}, {0.12F, a}, {0.28F, p * 1.08F}, {0.36F, p}, {0.65F, f}, {1, 0}};
			case 'H' -> new float[][]{{0, 0}, {0.32F, a}, {0.5F, p * 1.08F}, {0.58F, p}, {0.8F, f}, {1, 0}};
			case 'I' -> new float[][]{{0, 0}, {0.28F, a}, {0.55F, p}, {0.8F, f}, {1, 0}};
			case 'D' -> new float[][]{{0, 0}, {0.3F, a}, {0.62F, p}, {1, f}};
			default -> new float[][]{{0, 0}, {0.25F, a}, {0.45F, p * 1.06F}, {0.52F, p}, {0.78F, f}, {1, 0}};   // S·R·P
		};
	}

	/** 키 사이를 부드러운 3차 곡선으로 (기울기는 양옆 키로 계산) */
	private static float hermite(float[][] k, float u) {
		int i = 0;
		while (i < k.length - 2 && u > k[i + 1][0]) i++;
		float t0 = k[i][0], t1 = k[i + 1][0], v0 = k[i][1], v1 = k[i + 1][1];
		float m0 = i == 0 ? 0 : (k[i + 1][1] - k[i - 1][1]) / (k[i + 1][0] - k[i - 1][0]);
		float m1 = i + 2 >= k.length ? 0 : (k[i + 2][1] - k[i][1]) / (k[i + 2][0] - k[i][0]);
		float dt = t1 - t0;
		float s = dt <= 0 ? 0 : Mth.clamp((u - t0) / dt, 0, 1);
		float s2 = s * s, s3 = s2 * s;
		return (2 * s3 - 3 * s2 + 1) * v0 + (s3 - 2 * s2 + s) * m0 * dt + (-2 * s3 + 3 * s2) * v1 + (s3 - s2) * m1 * dt;
	}

	/** 재생 상태 (엔티티마다): 현재 동작 + 끝나지 않은 이전 동작을 0.25초 동안 섞어 넘김 */
	public static final class Playback {
		public Clip cur, prev;
		public float start, prevStart, fadeStart;
		public int curId = -1, prevId = -1, curTicks = 1, prevTicks = 1;

		public void play(Clip c, int id, float now) { play(c, id, now, c.ticks); }
		public void play(Clip c, int id, float now, int ticks) {
			if (cur != null && !done(now)) { prev = cur; prevId = curId; prevTicks = curTicks; prevStart = start; fadeStart = now; }
			cur = c; curId = id; start = now; curTicks = Math.max(1, ticks);
		}
		public void stop(float now) { if (cur != null) { prev = cur; prevId = curId; prevTicks = curTicks; prevStart = start; fadeStart = now; cur = null; curId = -1; } }
		public boolean done(float now) { return cur == null || (!cur.hold && now - start >= curTicks); }

		/**
		 * out을 채움 (channel이 참인 동작만 채널 값으로 더함 — 블록벤치 동작이 있는 번호는 모델 쪽에서 따로 그림).
		 * info: [현재 번호, 현재 경과 틱, 이전 번호, 이전 경과 틱, 이전 세기]. 반환: 현재 동작의 세기 (0~1)
		 */
		public float sample(float now, float[] out, java.util.function.IntPredicate channel, float[] info) {
			java.util.Arrays.fill(out, 0);
			float w = 0;
			if (info != null) { info[0] = -1; info[2] = -1; info[4] = 0; }
			if (cur != null) {
				float u = (now - start) / curTicks;
				if (u >= 1 && !cur.hold) { cur = null; curId = -1; }
				else {
					if (channel == null || channel.test(curId)) cur.addTo(Math.min(u, 1), out, 1);
					if (info != null) { info[0] = curId; info[1] = Math.min(now - start, curTicks); }
					w = cur.hold ? 1 : Math.min(1, Math.min(u / 0.1F, (1 - u) / 0.15F));
				}
			}
			if (prev != null) {
				float fw = 1 - (now - fadeStart) / 5F;
				if (fw <= 0) { prev = null; prevId = -1; }
				else {
					float pw = fw * fw * (3 - 2 * fw);
					if (channel == null || channel.test(prevId)) prev.addTo(Math.min(1, (now - prevStart) / prevTicks), out, pw);
					if (info != null) { info[2] = prevId; info[3] = Math.min(now - prevStart, prevTicks); info[4] = pw; }
				}
			}
			return Mth.clamp(w, 0, 1);
		}
		public float sample(float now, float[] out) { return sample(now, out, null, null); }
	}
}
