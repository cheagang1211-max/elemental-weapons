package com.elementalweapons.client.anim;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;

/**
 * 플레이어 전투 동작 (평타·스킬·회피). 자세는 MotionBook 에 글로 적고, 여기서 시간에 따라 이어 붙임.
 *  · 한 동작은 6~8개의 자세: 준비 → 깊게 모으기 → 타격 → 휘둘러 넘김 → 지나침 → 여운
 *  · 골반·다리 → 상체 → 어깨 → 팔꿈치 → 무기 순으로 조금씩 늦게 따라와 채찍처럼 힘이 전해짐
 *  · 새 동작은 직전 동작의 '그 순간 자세'에서 이어짐 (콤보가 끊기지 않음), 끝나면 여운을 두고 천천히 풀림
 */
public final class Motion {
	private Motion() {}

	// 채널: 몸 전체(기울·돌기·구르기, 이동 px) · 골반 · 상체 · 머리 · 오른팔(어깨 xyz·팔꿈치·손목) · 왼팔 · 다리(앞뒤·벌림·무릎) · 무기(젖힘·날 돌림) · 공중 · 두손 쥐기
	static final String[] CH = {"ox", "oy", "oz", "px", "py", "pz", "wy", "bx", "by", "bz", "hx", "hy", "hz",
			"rx", "ry", "rz", "re", "rt", "lx", "ly", "lz", "le", "lt", "rl", "ro", "rk", "ll", "lo", "lk", "wx", "wz", "air", "g",
			"st", "sx", "sy", "sz", "sp", "sg"};   // 곧게 찌르기: 세기 · 뒷손 자리(px, 앞이 -z) · 창끝 숙임 · 앞손이 자루를 타고 미끄러진 거리
	public static final int OX = 0, OY = 1, OZ = 2, PX = 3, PY = 4, PZ = 5, WY = 6, BX = 7, BY = 8, BZ = 9, HX = 10, HY = 11, HZ = 12,
			RX = 13, RY = 14, RZ = 15, RE = 16, RT = 17, LX = 18, LY = 19, LZ = 20, LE = 21, LT = 22, RL = 23, RO = 24, RK = 25, LL = 26, LO = 27, LK = 28,
			WX = 29, WZ = 30, AIR = 31, G = 32, ST = 33, SX = 34, SY = 35, SZ = 36, SP = 37, SG = 38, N = 39;
	/** 렌더 상태에 실리는 값: 채널 N개 + 세기 + 조준 + 두손 간격 */
	public static final int W = N, AIM = N + 1, GRIP = N + 2, SIZE = N + 3;

	/** 채널마다 앞서거나 늦는 정도 (동작 길이에 대한 비율) */
	private static final float[] LAG = new float[N];
	static {
		for (int i = 0; i < N; i++) LAG[i] = 0;
		for (int i : new int[]{PX, PY, PZ, WY, RL, RO, RK, LL, LO, LK, AIR}) LAG[i] = 0.035F;
		for (int i : new int[]{BX, BY, BZ, OX, OY, OZ}) LAG[i] = 0.018F;
		for (int i : new int[]{HX, HY, HZ}) LAG[i] = 0.03F;
		for (int i : new int[]{RE, LE}) LAG[i] = -0.015F;
		for (int i : new int[]{RT, LT, WX, WZ}) LAG[i] = -0.03F;
	}

	/** 동작 하나: 채널마다 (시각, 값, 기울기) */
	static final class Move {
		final String name; final int ticks; final float aim;
		final float[][] t = new float[N][], v = new float[N][], m = new float[N][];
		Move(String name, int ticks, float aim) { this.name = name; this.ticks = ticks; this.aim = aim; }

		void sample(float u, float[] out) {
			for (int c = 0; c < N; c++) out[c] = t[c] == null ? c == G ? 0 : 0 : at(c, u + LAG[c]);
		}
		private float at(int c, float u) {
			float[] tt = t[c], vv = v[c], mm = m[c];
			int n = tt.length;
			if (u <= tt[0]) return vv[0];
			if (u >= tt[n - 1]) return vv[n - 1];
			int i = 0;
			while (u > tt[i + 1]) i++;
			float h = tt[i + 1] - tt[i], s = (u - tt[i]) / h, s2 = s * s, s3 = s2 * s;
			return (2 * s3 - 3 * s2 + 1) * vv[i] + (s3 - 2 * s2 + s) * h * mm[i] + (-2 * s3 + 3 * s2) * vv[i + 1] + (s3 - s2) * h * mm[i + 1];
		}
	}

	private static int channel(String n) { for (int i = 0; i < N; i++) if (CH[i].equals(n)) return i; return -1; }

	/** "이름|틱|조준|시각 자세 자세 채널 값 ...; 시각 ..." */
	static Move parse(String spec, Map<String, Map<Integer, Float>> poses) {
		String[] h = spec.split("\\|");
		Move mv = new Move(h[0], Integer.parseInt(h[1].trim()), Float.parseFloat(h[2].trim()));
		String[] keys = h[3].split(";");
		java.util.List<java.util.TreeMap<Float, Float>> tr = new java.util.ArrayList<>();
		for (int i = 0; i < N; i++) tr.add(new java.util.TreeMap<>());
		for (String k : keys) {
			String[] w = k.trim().split("\\s+");
			if (w.length < 2) continue;
			float time = Float.parseFloat(w[0]);
			for (int i = 1; i < w.length; i++) {
				var p = poses.get(w[i]);
				if (p != null) { for (var e : p.entrySet()) tr.get(e.getKey()).put(time, e.getValue()); continue; }
				int c = channel(w[i]);
				if (c < 0) throw new IllegalArgumentException("동작 '" + h[0] + "': 모르는 이름 " + w[i]);
				tr.get(c).put(time, Float.parseFloat(w[++i]));
			}
		}
		for (int c = 0; c < N; c++) {
			var m = tr.get(c);
			if (m.isEmpty()) continue;
			int n = m.size(), i = 0;
			float[] t = new float[n], v = new float[n], s = new float[n];
			for (var e : m.entrySet()) { t[i] = e.getKey(); v[i++] = e.getValue(); }
			// 단조 3차 곡선: 자세를 지나치지 않으면서 부드럽게
			for (i = 1; i < n - 1; i++) {
				float a = (v[i] - v[i - 1]) / (t[i] - t[i - 1]), b = (v[i + 1] - v[i]) / (t[i + 1] - t[i]);
				s[i] = a * b <= 0 ? 0 : 2 * a * b / (a + b);
			}
			mv.t[c] = t; mv.v[c] = v; mv.m[c] = s;
		}
		return mv;
	}

	// ------------------------------------------------------------------ 재생
	private static final class State {
		Move mv; boolean swing; WeaponType type; Element el; Object item;
		float last = Float.NaN, t, real, dur = 10, start, w, w0, fade = 1, out;
		int serial = -1; float skillAt = -99;
		final float[] v = new float[N], from = new float[N];
	}
	private static final Map<Player, State> MAP = new WeakHashMap<>();
	/** 시험용: 이 동작의 이 순간으로 고정 */
	public static String debugMove; public static float debugT;

	private static float smooth(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

	/** 스킬 동작 시작 (id: PlayerClips 번호). 새 동작이 있으면 true */
	public static boolean skill(Player p, int id, float now) {
		Move m = MotionBook.skill(id);
		if (m == null) return false;
		State s = MAP.computeIfAbsent(p, k -> new State());
		begin(s, m, false, m.ticks, 0);
		s.skillAt = now;
		held(p, s);
		return true;
	}

	private static void begin(State s, Move m, boolean swing, float dur, float t) {
		System.arraycopy(s.v, 0, s.from, 0, N);
		// 돌고 난 몸은 한 바퀴를 뺀 같은 방향으로 (되감기 방지)
		for (int c : new int[]{OX, OY, OZ}) s.from[c] = (float) Math.IEEEremainder(s.from[c], Math.PI * 2);
		s.w0 = s.w; s.mv = m; s.swing = swing; s.dur = Math.max(3, dur); s.t = s.real = t; s.start = t; s.out = 0;
		s.fade = Math.max(1.3F / s.dur, swing ? 0.17F : 0.12F);
	}

	private static void held(Player p, State s) {
		ItemStack st = p.getMainHandItem();
		s.item = st.getItem(); s.type = null; s.el = null;
		if (st.getItem() instanceof ElementalWeaponItem w) { s.type = w.type(); s.el = w.element(); }
		else if (st.getItem() instanceof TrainingWeaponItem w) s.type = w.type();
	}

	/** 지금 스킬 동작 중인지 (점프·착지·대기 동작을 막음) */
	public static boolean busy(Player p) { State s = MAP.get(p); return s != null && s.mv != null && s.w > 0.2F; }

	/** 지금 재생 중인 동작 (1인칭 팔이 따라 함) */
	public record Live(String name, boolean swing, float t, float w) {}
	public static Live live(Player p) { State s = MAP.get(p); return s == null || s.mv == null ? null : new Live(s.mv.name, s.swing, s.t, s.w); }

	/** 평타 동작을 휘두르기 시간보다 얼마나 길게 보여 줄지 (다음 타가 오면 그 자세에서 바로 이어짐) */
	private static float stretch(WeaponType t, int step) {
		if (t == WeaponType.GAUNTLET) return step == 5 ? 1.7F : step == 3 ? 1.35F : 1.15F;
		return 1;
	}

	/** 검기 궤적을 그릴 때인지: 0이면 아님 */
	public static float trail(Player p) {
		State s = MAP.get(p);
		if (s == null || s.mv == null) return 0;
		return s.swing ? s.t > 0.24F && s.t < 0.78F ? 0.5F : 0 : s.t > 0.12F && s.t < 0.9F ? 0.5F : 0;
	}

	/** 매 프레임: 채널 값을 out 에 */
	public static void update(Player p, float partial, int step, float[] out) {
		State s = MAP.computeIfAbsent(p, k -> new State());
		float now = p.tickCount + partial;
		float dt = Float.isNaN(s.last) ? 0 : Mth.clamp(now - s.last, 0, 5);
		s.last = now;
		if (debugMove != null) { debug(p, s, out); return; }
		// 새로 휘두름
		int ser = SwingTracker.serial(p);
		if (ser != s.serial) {
			boolean first = s.serial < 0;
			s.serial = ser;
			boolean skill = !first && now - s.skillAt < 3 || s.mv != null && !s.swing && s.t < 0.8F && s.w > 0.1F;
			if (!first && !skill) {
				held(p, s);
				Move m = s.type == null ? null : MotionBook.swing(s.type, variant(s.type, s.el, step));
				if (m != null) { float k = stretch(s.type, step); begin(s, m, true, com.elementalweapons.skill.Combo.swingTicks(p, p.getMainHandItem()) * k, p.getSwingAnimation(partial) / k); }
			}
		}
		out[W] = 0;
		if (s.mv == null) return;
		float d = dt / s.dur;
		s.real += d;
		boolean frozen = false;
		if (s.swing && p == Minecraft.getInstance().player && s.real < 1) {
			float a = com.elementalweapons.client.fx.CombatFx.adjust(p, Math.max(0.001F, s.real));
			frozen = com.elementalweapons.client.fx.CombatFx.frozen();
		}
		// 타격 순간 멈칫한 만큼은 그 뒤에 조금 빠르게 따라잡음
		if (!frozen) s.t = Math.min(s.real, s.t + d * 1.7F);
		boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.004 && p.onGround();
		boolean stop = p.isUsingItem() || p.getMainHandItem().getItem() != s.item || !p.isAlive();
		float hold = s.swing ? moving ? 0.05F : 2.5F / s.dur : 0.02F, tail = stop ? 2.5F : moving ? 5F : 8F;
		if (stop || s.t > 1 + hold) s.out = Math.min(1, s.out + dt / tail);
		float k = smooth((s.t - s.start) / s.fade);
		s.w = Mth.lerp(k, s.w0, 1F) * (1 - smooth(s.out));
		s.mv.sample(s.t, s.v);
		flavor(s);
		MotionRig.thrust(s.v);
		if (s.w0 > 0.02F && k < 1) for (int i = 0; i < N; i++) s.v[i] = Mth.lerp(k, s.from[i], s.v[i]);
		if (s.type == WeaponType.GAUNTLET) { s.v[WX] = 0; s.v[WZ] = 0; }   // 권갑은 팔에 낀 채로
		if (s.out >= 1) { s.mv = null; s.w = 0; java.util.Arrays.fill(s.v, 0); return; }
		System.arraycopy(s.v, 0, out, 0, N);
		out[W] = s.w; out[AIM] = s.mv.aim; out[GRIP] = grip(s.type) + s.v[SG];
	}

	/** 어둠: 반대 방향부터 벰 */
	private static int variant(WeaponType t, Element el, int step) {
		if (el == Element.DARK && step <= 2 && (t == WeaponType.SWORD || t == WeaponType.GREATSWORD || t == WeaponType.SCYTHE || t == WeaponType.KATANA)) return 3 - step;
		return step;
	}

	/** 속성마다 다른 맛 (평타만) */
	private static void flavor(State s) {
		if (!s.swing || s.el == null) return;
		float t = s.t, hit = Mth.sin(Mth.clamp((t - 0.2F) / 0.6F, 0, 1) * Mth.PI);
		float[] v = s.v;
		switch (s.el) {
			case FIRE -> { v[BX] *= 1.12F; v[BY] *= 1.12F; v[RX] *= 1.05F; v[PZ] += 1.2F * hit; }                         // 크고 거칠게
			case WATER -> { float a = Mth.sin(t * Mth.TWO_PI); v[RT] += 0.3F * a * hit; v[BZ] += 0.1F * a; v[PX] += 1.2F * a * hit; }   // 물결치듯
			case GRASS -> { v[RK] += 0.3F * hit; v[LK] += 0.3F * hit; v[RL] -= 0.15F * hit; v[LL] -= 0.15F * hit; }              // 낮게
			case ELECTRIC -> { float j = Mth.sin(Mth.clamp((t - 0.5F) / 0.26F, 0, 1) * Mth.TWO_PI); v[WX] += 0.55F * j; v[RE] -= 0.3F * Math.abs(j); }   // 한 번 더 튕김
			case WIND -> { if (v[OY] == 0 && s.type != WeaponType.BOW && s.type != WeaponType.BOOK && s.type != WeaponType.STAFF && s.type != WeaponType.GUN && s.type != WeaponType.GAUNTLET) v[OY] = -Mth.TWO_PI * smooth((t - 0.1F) / 0.5F); }   // 돌면서
			case LIGHT -> { v[PY] += 1.6F * hit; v[BX] -= 0.08F * hit; }                                                      // 가볍게 떠오름
			default -> {}
		}
	}

	/** 두손 무기: 무기를 따라 왼손이 떨어져 있는 거리 (px, + 가 날 쪽) */
	static float grip(WeaponType t) {
		if (t == null) return 0;
		return switch (t) { case KATANA -> -3.6F; case GREATSWORD -> -4.2F; case HAMMER -> -5F; case SCYTHE -> 6.5F; case SPEAR -> 7F; case STAFF -> 5F; default -> 0; };
	}

	private static void debug(Player p, State s, float[] out) {
		Move m = MotionBook.byName(debugMove);
		if (m == null) { out[W] = 0; return; }
		held(p, s);
		m.sample(debugT, s.v);
		MotionRig.thrust(s.v);
		System.arraycopy(s.v, 0, out, 0, N);
		out[W] = debugT < 0 ? 0 : 1; out[AIM] = m.aim; out[GRIP] = grip(s.type) + s.v[SG];
	}
}
