package com.elementalweapons.client.anim;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * 보스 동작 64가지. 모든 보스가 같은 이름 규칙의 부위(몸·머리·팔·다리·날개·꼬리·턱)를 쓰므로 모든 보스에 그대로 적용됨.
 *  0~15 시전 / 16~27 돌진 / 28~43 방출 (서버가 기술마다 골라 보냄)
 *  44~53 대기 / 54~57 맞음 / 58~59 쓰러짐 / 60~61 등장 / 62 광폭화 포효 / 63 도발
 */
public final class BossClips {
	private BossClips() {}

	public static final String[] CH = {"bx", "by", "bz", "y", "z", "hx", "hy", "hz", "rx", "ry", "rz", "lx", "ly", "lz", "re", "le", "rl", "ll", "rk", "lk", "w", "wy", "ty", "tx", "j", "h3"};
	public static final int BX = 0, BY = 1, BZ = 2, Y = 3, Z = 4, HX = 5, HY = 6, HZ = 7, RX = 8, RY = 9, RZ = 10, LX = 11, LY = 12, LZ = 13,
			RE = 14, LE = 15, RL = 16, LL = 17, RK = 18, LK = 19, W = 20, WY = 21, TY = 22, TX = 23, J = 24, H3 = 25, N = 26;
	private static final ChannelSet SET = new ChannelSet(CH, Set.of("by", "bz", "hy", "hz", "ry", "ly", "rz", "lz", "ty"));

	private static final String[] SPECS = {
		// ---- 시전 0~15
		"양팔 하늘로|H|34|bx .15 -.25 -.15;hx .2 -.5 -.3;rx .5 -2.8 -2.6;lx .5 -2.8 -2.6;rz 0 .35 .3;lz 0 -.35 -.3;w .2 .9 .6;j 0 .5 .3",
		"오른손 치켜들기|S|30|rx .6 -3.0 -2.7;rz 0 .2 .2;bz 0 -.12 -.1;hx 0 -.35 -.2;lx 0 .3 .2;by 0 .15 .1;re -.8 -.1 -.2",
		"~왼손 치켜들기",
		"양손 앞으로 내밀기|S|30|rx .4 -1.6 -1.5;lx .4 -1.6 -1.5;bx -.15 .18 .1;j 0 .45 .2;re -.6 0 -.2;le -.6 0 -.2;z 1 -1 -.6",
		"양팔 크게 벌리기|H|36|rz 0 1.4 1.2;lz 0 -1.4 -1.2;rx 0 -.4 -.3;lx 0 -.4 -.3;bx .1 -.2 -.1;hx .1 -.4 -.2;w 0 1.1 .8;wy 0 .4 .3;j 0 .6 .4",
		"가슴 앞 모았다 펼치기|S|32|rx -1.3 -.5 -.4;ry -.9 .3 .2;lx -1.3 -.5 -.4;ly .9 -.3 -.2;rz 0 1.2 1;lz 0 -1.2 -1;bx .25 -.2 -.1;y 1 -.5 0",
		"땅에 손 짚기|H|36|bx -.1 .7 .5;rx -.5 -1.2 -1.1;lx -.5 -1.2 -1.1;y 0 3 2;rk 0 .8 .6;lk 0 .8 .6;hx 0 -.5 -.4;rl 0 -.5 -.4;ll 0 -.5 -.4",
		"무릎 꿇고 기 모으기|H|38|y 0 3.5 3;rk 0 1.6 1.4;rl 0 -1.2 -1;ll 0 .3 .2;bx 0 .35 .3;rx 0 -.9 -.8;re 0 -1.2 -1;lx 0 -.4 -.3;hx 0 .3 .2",
		"뒤로 젖혀 포효|R|36|bx .1 -.45 -.3;hx .1 -.8 -.5;rz 0 .8 .6;lz 0 -.8 -.6;rx 0 .4 .3;lx 0 .4 .3;j 0 .9 .6;w 0 1.2 .8;tx 0 -.4 -.3",
		"몸 비틀어 충전|S|32|by .6 -.5 -.3;bz 0 .1 .05;rx .3 -1.8 -1.5;ry .6 -.6 -.4;lx 0 -.6 -.4;hy -.4 .3 .2;ty 0 .5 .3",
		"~반대로 비틀어 충전",
		"머리 위 두 손 맞잡기|S|32|rx 0 -2.9 -2.7;lx 0 -2.9 -2.7;rz 0 -.4 -.35;lz 0 .4 .35;re 0 -.6 -.5;le 0 -.6 -.5;bx 0 -.2 -.1;hx 0 -.6 -.4",
		"발 구르기|Q|26|rl 0 -1.1 .15;rk 0 1.2 0;y 0 -1.5 1.5;bx 0 -.15 .2;rz 0 .3 .2;lz 0 -.3 -.2;j 0 .4 .3",
		"한 손 땅 내려치기|H|34|rx -3.0 -.5 -.6;bx -.3 .6 .4;y 0 2 1.5;rk 0 .6 .4;hx -.3 .4 .3;bz 0 .1 .1;lx 0 .4 .3",
		"솟구치며 기 모으기|S|36|y 0 -6 -4;bx .2 -.3 -.2;rz 0 .9 .7;lz 0 -.9 -.7;rx 0 -1 -.8;lx 0 -1 -.8;w 0 1.4 1;rl 0 .5 .3;ll 0 .3 .2;rk 0 .9 .6;lk 0 .9 .6",
		"허공에 주문 그리기|P|36|rx -1.5 -1.2 -1.6;ry .8 -.8 .6;lx -.4 -.6 -.4;re -.8 -.3 -.7;hy .3 -.3 .2;by .2 -.2 .1",
		// ---- 돌진 16~27
		"어깨 들이밀기|Q|22|bx -.2 .55 .4;z 0 -3 -2;rx .3 .6 .5;lx .3 .6 .5;rz 0 .3 .2;lz 0 -.3 -.2;hx .2 -.3 -.2;rl 0 -.8 -.6;ll 0 .6 .5",
		"양팔 뒤로 질주|Q|22|bx -.1 .7 .6;rx .4 1.2 1.1;lx .4 1.2 1.1;rz 0 .4 .4;lz 0 -.4 -.4;hx 0 -.5 -.4;w 0 -.6 -.5;tx 0 .3 .3",
		"주먹 앞세워 돌진|Q|22|rx .8 -1.7 -1.6;lx 0 .7 .6;bx -.2 .4 .3;by .4 -.3 -.2;z 0 -2 -1.5",
		"웅크렸다 튀어나가기|H|24|y 0 2.5 -1;bx 0 .8 .5;rk 0 1.2 .2;lk 0 1.2 .2;rl 0 -.7 .4;ll 0 -.7 .4;rx 0 .5 .8;lx 0 .5 .8",
		"회전 돌진|S|26|by! 6.283;rz 0 1.3 1;lz 0 -1.3 -1;bx 0 .3 .2",
		"날개 접고 활공|Q|24|w 0 -1.1 -.9;wy 0 .8 .6;bx 0 .9 .7;y 0 -2 -1.5;rl 0 .6 .5;ll 0 .6 .5;hx 0 -.6 -.5",
		"머리 숙여 들이받기|Q|22|hx .3 .8 .7;bx -.3 .7 .5;j 0 .3 .2;rx .2 .5 .4;lx .2 .5 .4;tx 0 .4 .3",
		"팔 엇갈려 막으며 돌진|Q|22|rx 0 -1.5 -1.4;ry 0 -.7 -.6;lx 0 -1.5 -1.4;ly 0 .7 .6;bx 0 .4 .3;hx 0 .3 .2",
		"도약 돌진|H|26|y 0 -5 0;bx -.2 .6 .3;rk .8 1.4 .3;lk .8 1.4 .3;rx .6 -1.2 -.4;lx .6 -1.2 -.4",
		"낮게 미끄러지기|S|24|y 0 3.5 2.5;bx 0 .5 .4;rl 0 -1.3 -1;ll 0 .6 .5;lk 0 1.4 1.2;rx 0 .9 .7;lz 0 -.5 -.4",
		"꼬리 휘두르며 돌진|S|24|ty -.8 1.4 .8;tx 0 .4 .3;by .3 -.6 -.4;bx 0 .4 .3",
		"지그재그 돌진|S|24|bz -.3 .35 -.2;by -.3 .3 -.2;bx 0 .5 .4;z 0 -2 -1",
		// ---- 방출 28~43
		"양손 장풍|Q|26|rx -.6 -1.6 -1.5;lx -.6 -1.6 -1.5;re -1.4 0 -.2;le -1.4 0 -.2;bx -.25 .25 .15;z 1 -1.5 -1;j 0 .5 .3",
		"오른손 투척|S|26|rx .9 -2.2 -1.1;ry .4 -.3 -.2;by .7 -.6 -.4;bz 0 -.1 -.1;lx -.6 .4 .3",
		"~왼손 투척",
		"포효 방출|R|30|hx -.2 -.7 -.5;j 0 1 .7;bx .2 -.35 -.2;rz 0 1 .8;lz 0 -1 -.8;w 0 1.3 1;tx 0 -.5 -.3;y 0 -1 -.5;rl 0 -.3 -.2",
		"두 손 땅 내려찍기|H|30|rx -3.0 -.3 -.4;lx -3.0 -.3 -.4;bx -.4 .8 .6;y -1 3 2;rk 0 .9 .7;lk 0 .9 .7;hx -.3 .4 .3",
		"회전 방출|S|30|by! 6.283;rz 0 1.5 1.2;lz 0 -1.5 -1.2;w 0 1 .8",
		"하늘로 쏘아 올리기|S|28|rx .3 -3.0 -2.8;lx .3 -3.0 -2.8;hx .2 -.9 -.7;bx .2 -.3 -.2;y 1 -1.5 -1;j 0 .5 .4",
		"가슴 펴며 폭발|Q|26|rz 0 1.5 1.2;lz 0 -1.5 -1.2;rx -1 .4 .2;lx -1 .4 .2;bx .4 -.4 -.2;w -.5 1.5 1;y 1.5 -1 0",
		"부채꼴 휩쓸기|S|28|ry 1.1 -1.2 -.9;rx -1.4 -1.5 -1.4;by .7 -.8 -.5;hy .3 -.4 -.3;lx 0 .3 .2",
		"양손 아래로 누르기|H|30|rx -2.8 -.9 -.8;lx -2.8 -.9 -.8;re 0 -.5 -.4;le 0 -.5 -.4;bx -.2 .5 .4;y -1 2 1.5;rk 0 .7 .6;lk 0 .7 .6",
		"숨결 내뿜기|S|30|hx -.4 .35 .3;j 0 1 .9;bx -.2 .3 .3;z 1 -1 -1;w 0 .5 .5;h3 0 .4 .3",
		"주먹 연타|P|30|rx -.4 -1.6 -1.2;lx -1.6 -.4 -.8;by .3 -.3 .2;bx 0 .2 .1",
		"손가락 튕기기|Q|22|rx -1.2 -1.5 -1.4;re -1 -.2 -.4;ry 0 .3 .2;hx 0 .15 .1;by 0 .2 .15",
		"두 손 모아 광선|S|34|rx -1.4 -1.6 -1.6;lx -1.4 -1.6 -1.6;ry -.5 -.3 -.3;ly .5 .3 .3;re -1.3 -.1 -.1;le -1.3 -.1 -.1;bx .3 .15 .15;z 1 -1 -1;rl 0 -.4 -.4;ll 0 .4 .4",
		"날개 돌풍|P|30|w -.6 1.4 1;wy 0 .5 .4;bx .2 -.2 -.1;y 0 -2 -1",
		"꼬리 내리치기|H|28|tx -.8 1.2 .8;ty .4 -.2 0;bx .2 -.3 -.2;by .3 -.3 -.2",
		// ---- 대기 44~53
		"두리번거리기|I|80|hy .8 -.8 0;hx .1 .1 0;by .1 -.1 0",
		"기지개|I|70|rx -1.5 -2.9 -2.6;lx -1.5 -2.9 -2.6;rz .2 .4 .3;lz -.2 -.4 -.3;bx 0 -.3 -.2;hx 0 -.5 -.3;j 0 .6 .2;w 0 1 .4",
		"어깨 풀기|I|60|rx -.8 .6 -.4;lx .6 -.8 .4;bz .1 -.1 .05;hz .15 -.15 .1",
		"숨 고르기|I|60|bx .15 .25 .1;y .5 1 .5;hx .2 .3 .1;rz .1 .15 .1;lz -.1 -.15 -.1",
		"목 꺾기|I|50|hz .5 -.5 0;hx 0 .2 0",
		"발 구르며 위협|I|50|rl 0 -.8 0;rk 0 .9 0;y 0 -.6 0;j 0 .4 .1;hx 0 -.3 0",
		"날개·꼬리 정돈|I|70|w 0 .9 .5;wy 0 .5 .2;ty .6 -.6 .3",
		"주먹 쥐었다 펴기|I|60|rx -.5 -1.2 -.6;re -1 -1.5 -.5;hx .3 .4 .2;by 0 .2 .1",
		"고개 숙여 노려보기|I|70|hx .4 .5 .3;bx .2 .25 .2;rx .1 .2 .1;lx .1 .2 .1;j 0 .15 .1",
		"어깨 들썩 웃음|P|50|y -.5 -.8 -.5;hx -.2 -.3 -.1;j .2 .4 .2;bx -.1 -.15 -.1",
		// ---- 맞음 54~57
		"뒤로 젖혀짐|Q|12|bx -.4 -.15 0;hx -.5 -.2 0;rz .4 .2 0;lz -.4 -.2 0;z 1.5 .5 0",
		"왼쪽으로 휘청|Q|12|bz .35 .1 0;by .3 .1 0;hz .3 .1 0;rz .5 .2 0",
		"~오른쪽으로 휘청",
		"웅크림|Q|12|bx .4 .15 0;y 1.5 .5 0;hx .4 .1 0;rx -.9 -.3 0;lx -.9 -.3 0",
		// ---- 쓰러짐 58~59
		"무릎 꿇고 쓰러짐|D|40|y 1 4 6;bx .2 .6 1.2;rk .5 1.5 1.6;lk .5 1.5 1.6;rl -.3 -1.2 -1.4;ll -.3 -1.2 -1.4;hx -.4 .4 .8;rx -.5 .3 .6;lx -.5 .3 .6;w .5 -.4 -.9;j .6 .5 .3",
		"하늘 보며 무너짐|D|40|bx -.3 -.5 .4;hx -.7 -.9 .2;rz .8 1.2 .6;lz -.8 -1.2 -.6;y 0 2 6;j .9 .8 .4",
		// ---- 등장 60~61, 포효 62, 도발 63
		"등장 포효|H|50|bx .4 -.5 -.2;hx .4 -.9 -.3;rz 0 1.3 .4;lz 0 -1.3 -.4;w -.6 1.6 .4;j 0 1 .3;y 2 -1.5 0",
		"땅에서 일어서기|H|50|y 5 -1 0;bx .8 -.3 0;rk 1.4 0 0;lk 1.4 0 0;hx .5 -.4 0;rx -1 -1.5 0;lx -1 -1.5 0",
		"광폭화 포효|R|44|bx .2 -.55 -.3;hx .2 -1 -.4;rz 0 1.5 1;lz 0 -1.5 -1;rx 0 -.6 -.4;lx 0 -.6 -.4;j 0 1 .6;w 0 1.6 1;y 0 -1.5 -1;tx 0 -.6 -.4",
		"도발|S|36|rx 0 -1.5 -1.4;re 0 -1.8 -1.6;ry 0 -.6 -.6;hx 0 -.2 -.2;hz 0 .25 .2;by 0 -.3 -.25",
	};
	public static final List<Clip> ALL = Clip.parseAll(SPECS, SET);

	public static boolean DEBUG = false;
	private static final class State {
		final Clip.Playback pb = new Clip.Playback();
		int lastSeq = Integer.MIN_VALUE;
		float nextIdle = -1, lastHurt = -99;
		boolean seen, dying;
		float height = 2;
		final Random rnd = new Random();
	}
	private static final Map<LivingEntity, State> MAP = new WeakHashMap<>();

	private static boolean isIdle(int id) { return id >= 44 && id <= 53; }

	/** 매 프레임: 동작 고르기·재생. out[N] = 공격 동작 세기 */
	public static final int INFO = N + 1;   // out[INFO..INFO+4] = 현재 번호, 경과 틱, 이전 번호, 경과 틱, 이전 세기 (블록벤치 동작용)
	public static final int SIZE = N + 6;

	private static void play(State st, String model, int id, float now) {
		BbAnimations.Anim bb = BbAnimations.get(model, id);
		// 덩치가 클수록 묵직하게(느리게), 작을수록 날렵하게
		float tempo = Mth.clamp(0.8F + st.height * 0.07F, 0.85F, 1.3F);
		st.pb.play(ALL.get(id), id, now, bb != null ? bb.ticks : Math.round(ALL.get(id).ticks * tempo));
	}

	public static void sample(LivingEntity e, String model, float partial, int attackPose, int action, float walk, float[] out) {
		State st = MAP.computeIfAbsent(e, k -> new State());
		st.height = e.getBbHeight();
		float now = e.tickCount + partial;
		int seq = action >>> 8, id = action & 255;
		if (!st.seen) {
			st.seen = true; st.lastSeq = seq;
			st.nextIdle = now + 60 + st.rnd.nextInt(120);
			if (e.tickCount < 40 && e instanceof com.elementalweapons.boss.ElementalBoss) play(st, model, 60 + (e.getId() & 1), now);
		}
		if (seq != st.lastSeq) { if (DEBUG) com.elementalweapons.ElementalWeaponsMod.LOGGER.info("[CLIP] {} seq {} -> clip {}", e.getName().getString(), seq, id); st.lastSeq = seq; if (id < ALL.size()) play(st, model, id, now); }
		if (e.deathTime > 0 && !st.dying) { st.dying = true; if (e instanceof com.elementalweapons.boss.ElementalBoss) play(st, model, 58 + (e.getId() & 1), now); else st.pb.stop(now); }
		if (!st.dying && e.hurtTime >= 8 && now - st.lastHurt > 10 && (st.pb.done(now) || isIdle(st.pb.curId))) {
			st.lastHurt = now;
			play(st, model, 54 + st.rnd.nextInt(4), now);
		}
		if (isIdle(st.pb.curId) && (attackPose > 0 || walk > 0.25F)) st.pb.stop(now);
		if (!st.dying && st.pb.done(now) && attackPose == 0 && walk < 0.12F && now > st.nextIdle) {
			int pick = 44 + st.rnd.nextInt(10);
			play(st, model, pick, now);
			st.nextIdle = now + st.pb.curTicks + 80 + st.rnd.nextInt(160);
		}
		if (walk >= 0.12F || attackPose > 0) st.nextIdle = Math.max(st.nextIdle, now + 60);
		float[] info = new float[5];
		float w = st.pb.sample(now, out, i -> !BbAnimations.has(model, i), info);
		System.arraycopy(info, 0, out, INFO, 5);
		out[N] = isIdle(st.pb.curId) ? 0 : w;
	}
}
