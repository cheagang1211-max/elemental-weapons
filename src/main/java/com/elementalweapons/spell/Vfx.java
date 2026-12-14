package com.elementalweapons.spell;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** 대형 기술 도형 연출 보내기 (서버). 그리는 쪽은 client/fx/SkillVfx */
public final class Vfx {
	private Vfx() {}
	public static final int BEAM = 0, RING = 1, CIRCLE = 2, SWING = 3, TREE = 4, ROCKS = 5, RIBBON = 6, SUN = 7, WAVE = 8, SLASH = 9, FLAKE = 10, FLOWER = 11, ICESPEAR = 12;
	/** 빛줄기 옵션 */
	public static final int GROW = 1, TAPER = 2, DIAMOND = 4, DARK = 8, BILLBOARD = 16, FLAT = 32;

	public static final int GOLD = 0xFFC23A, GREEN = 0x5CFF6E, PURPLE = 0xB33CFF, RED = 0xFF2A2A, ORANGE = 0xFF9428, PINK = 0xFF9CCB, CYAN = 0x4FEFFF;

	private static void send(ServerLevel l, int kind, Vec3 a, Vec3 b, float size, int color, int life, int flags, int delay) {
		CombatFxNet.vfx(l, new CombatFxNet.Vfx(kind, (float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z, size, color, life, flags, delay));
	}
	/** a → b 빛줄기 (폭 w). GROW: a에서 b로 뻗어 나감, TAPER: b 쪽이 뾰족, DIAMOND: 양끝 뾰족, DARK: 검은 심 */
	public static void beam(ServerLevel l, Vec3 a, Vec3 b, float w, int color, int life, int flags) { send(l, BEAM, a, b, w, color, life, flags, 0); }
	public static void beam(ServerLevel l, Vec3 a, Vec3 b, float w, int color, int life, int flags, int delay) { send(l, BEAM, a, b, w, color, life, flags, delay); }
	/** 퍼지는 고리: 반지름 r0 → r1, 높이 h (FLAT이면 바닥 띠, w = 띠 폭) */
	public static void ring(ServerLevel l, Vec3 c, float r0, float r1, float h, float w, int color, int life, boolean flat) { send(l, RING, c, new Vec3(r0, r1, h), w, color, life, flat ? FLAT : 0, 0); }
	/** 마법진 (바닥에 눕거나 BILLBOARD면 화면을 봄) */
	public static void circle(ServerLevel l, Vec3 c, float r, int color, int life, boolean billboard) { send(l, CIRCLE, c, Vec3.ZERO, r, color, life, billboard ? BILLBOARD : FLAT, 0); }
	/** 거대한 빛의 검이 pivot에서 target으로 내려침 (길이 len) */
	public static void swing(ServerLevel l, Vec3 pivot, Vec3 target, float len, int color, int life) { send(l, SWING, pivot, target, len, color, life, 0, 0); }
	public static void swing(ServerLevel l, Vec3 pivot, Vec3 target, float len, int color, int life, int flags) { send(l, SWING, pivot, target, len, color, life, flags, 0); }
	/** 벚나무가 자라남 */
	public static void tree(ServerLevel l, Vec3 base, float height, int seed, int life) { send(l, TREE, base, new Vec3(seed, 0, 0), height, PINK, life, 0, 0); }
	/** 땅에서 튀어 오르는 바위 조각 */
	public static void rocks(ServerLevel l, Vec3 c, float spread, int count, int life) { send(l, ROCKS, c, new Vec3(count, l.getRandom().nextInt(10000), 0), spread, 0x6E6A70, life, 0, 0); }
	/** 빛 리본: 중심 둘레를 나선으로 감아 돌며 솟아오르는 빛의 띠 (반지름, 높이, 띠 폭) */
	public static void ribbon(ServerLevel l, Vec3 c, float radius, float height, float width, int color, int life, int seed) { send(l, RIBBON, c, new Vec3(radius, height, seed), width, color, life, 0, 0); }
	/** 태양처럼 빛나는 구슬 + 십자 빛번짐 (화면을 봄) */
	public static void sun(ServerLevel l, Vec3 c, float r, int color, int life) { send(l, SUN, c, Vec3.ZERO, r, color, life, BILLBOARD, 0); }
	/** 땅을 따라 a → b로 밀려가는 빛의 파도 (폭 w): 바닥 띠 + 세로 빛벽 + 기울어진 날개 + 앞머리 빛 */
	public static void wave(ServerLevel l, Vec3 a, Vec3 b, float w, int color, int life) { send(l, WAVE, a, b, w, color, life, 0, 0); }
	/**
	 * 초승달 모양 칼날 궤적 (참격): 중심 c, 반지름 r. 원판은 yaw(도)로 앞을 향한 수평면을 앞축으로 roll(도)만큼 기울인 면,
	 * start(도, 앞 = 0)에서 sweep(도)만큼 빠르게 그어지고 흐려짐
	 */
	public static void slash(ServerLevel l, Vec3 c, float yaw, float roll, float start, float sweep, float r, int color, int life, int delay) {
		int sw = Math.max(-2000, Math.min(2000, Math.round(sweep))) + 2048;
		send(l, SLASH, c, new Vec3(yaw, roll, start), r, color, life, sw << 8, delay);
	}
	/** 땅에 펼쳐지는 거대한 눈꽃 결정 (중심 c, 반지름 r) */
	public static void flake(ServerLevel l, Vec3 c, float r, int color, int life) { send(l, FLAKE, c, Vec3.ZERO, r, color, life, 0, 0); }
	/** 피어나는 얼음 꽃 (꽃받침 c, 꽃잎 길이 r): 꽃잎 3겹이 오므린 채 솟아 활짝 벌어짐 */
	public static void flower(ServerLevel l, Vec3 c, float r, int color, int life, int delay) { send(l, FLOWER, c, Vec3.ZERO, r, color, life, 0, delay); }
	/** 하늘에서 떨어져 꽂히는 거대한 얼음 창: from → to, 길이 len (수명 앞 35% 동안 떨어짐) */
	public static void iceSpear(ServerLevel l, Vec3 from, Vec3 to, float len, int color, int life) { send(l, ICESPEAR, from, to, len, color, life, 0, 0); }
	/** 공 모양 베기 결계: 중심 c 둘레에 방향이 제각각인 참격 n개를 dur 틱에 걸쳐 */
	public static void slashCage(ServerLevel l, Vec3 c, float r, int n, int dur, int color, int life) {
		var rnd = l.getRandom();
		for (int i = 0; i < n; i++) {
			float rr = r * (0.75F + rnd.nextFloat() * 0.45F);
			slash(l, c.add((rnd.nextDouble() - 0.5) * 0.6, (rnd.nextDouble() - 0.5) * 0.6, (rnd.nextDouble() - 0.5) * 0.6), rnd.nextFloat() * 360, rnd.nextFloat() * 180 - 90,
					rnd.nextFloat() * 360, (rnd.nextBoolean() ? 1 : -1) * (150 + rnd.nextFloat() * 120), rr, i % 3 == 0 ? 0xFFFFFF : color, 7 + rnd.nextInt(4), dur <= 0 ? 0 : i * dur / n);
		}
	}
}
