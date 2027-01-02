package com.elementalweapons.client.anim;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;

/**
 * 플레이어 동작 64가지 (몸·머리·어깨·팔꿈치·엉덩이·무릎·몸 낮추기).
 *  0~26 무기별 Z·X·C 스킬 (무기 순서 × 3) / 27~35 무기별 우클릭 기술 / 36~39 V(전직) 기술 / 40~48 무기별 궁극기
 *  49 점프 · 50 착지 · 51 세게 착지 · 52~53 맞음 · 54~61·63 대기 동작 · 62 회피 구르기
 * 서버 번호: 0~26 그대로, 100+무기 = 우클릭, 200+n = V 기술, 300+무기 = 궁극기, 62 = 회피
 */
public final class PlayerClips {
	private PlayerClips() {}

	public static final String[] CH = {"bx", "by", "bz", "hx", "hy", "rx", "ry", "rz", "lx", "ly", "lz", "re", "le", "rl", "ll", "rk", "lk", "dip"};
	public static final int BX = 0, BY = 1, BZ = 2, HX = 3, HY = 4, RX = 5, RY = 6, RZ = 7, LX = 8, LY = 9, LZ = 10, RE = 11, LE = 12, RL = 13, LL = 14, RK = 15, LK = 16, DIP = 17, N = 18;
	private static final ChannelSet SET = new ChannelSet(CH, Set.of("by", "bz", "hy", "ry", "ly", "rz", "lz"));

	private static final String[] SPECS = {
		// ---- Z·X·C (무기 순서: 단검 검 대검 지팡이 망치 방패 마법서 낫 활)
		"단검 그림자 걸음|Q|14|bx -.1 .5 .3;dip 0 2 1;rx .4 .8 .6;lx .4 .8 .6;rk 0 .6 .4;lk 0 .6 .4;hx 0 -.3 -.2;rl 0 -.6 -.4;ll 0 .5 .4",
		"단검 칼날 부채|S|16|rx .5 -1.8 -1.2;lx .5 -1.8 -1.2;ry .8 -.7 -.5;ly -.8 .7 .5;by .4 -.3 -.2;re -1.4 0 -.3;le -1.4 0 -.3",
		"단검 그림자 환영|S|20|by! 6.283;rx 0 -1.4 -1.2;rz 0 1.2 1;lx 0 -1.4 -1.2;lz 0 -1.2 -1;dip 0 1.5 1;rk 0 .5 .4;lk 0 .5 .4",
		"검 돌진 찌르기|Q|14|rx -.5 -1.6 -1.5;ry 0 -.15 -.1;bx -.2 .35 .25;by .5 -.25 -.2;rl 0 .4 .3;ll 0 -.9 -.7;lk 0 .5 .4;rk 0 .2 .1;dip 0 1.2 .8;lx 0 .6 .4",
		"검 회전 베기|S|18|by! 6.283;rx -.8 -1.5 -1.4;rz 0 .9 .7;lz 0 -.6 -.5;dip 0 1 .6",
		"검 하늘 가르기|H|24|rx -3.0 -.4 -.5;lx -2.8 -.5 -.6;bx -.3 .45 .3;hx -.4 .3 .2;dip -1 1.5 1;rk 0 .7 .5;lk 0 .4 .3;rl 0 -.5 -.4;ll 0 .4 .3",
		"대검 올려베기|S|18|rx .5 -2.9 -2.6;lx .5 -2.9 -2.6;bx .4 -.35 -.25;hx .3 -.4 -.3;dip 1.5 -.8 -.3;rk .7 0 0;lk .7 0 0",
		"대검 삼단 베기|P|24|ry .9 -1.0 -.8;rx -1.4 -1.5 -1.4;ly 1.2 -.8 -.6;lx -1.4 -1.5 -1.4;by .8 -.8 -.6;dip .5 1 .5",
		"대검 대지 분쇄|H|26|rx -3.1 -.5 -.6;lx -3.1 -.5 -.6;bx -.4 .7 .5;dip -.5 2.5 2;rk .3 1 .8;lk .3 1 .8;hx -.3 .4 .3;rl 0 -.6 -.4;ll 0 .5 .4",
		"지팡이 내리꽂기|S|18|rx -2.9 -1.2 -1.3;lx -2.4 -1.0 -1.1;bx -.2 .25 .2;dip 0 1.2 .8;rk 0 .5 .3;lk 0 .5 .3",
		"지팡이 원 그리기|P|22|rx -1.5 -1.7 -1.5;ry .8 -.8 .5;lx -.6 -.8 -.6;hy .2 -.2 .1;by .2 -.25 .15",
		"지팡이 하늘로|R|26|rx -1.2 -3.1 -2.9;lx -1.0 -2.9 -2.7;rz 0 .2 .2;lz 0 -.2 -.2;bx .1 -.3 -.25;hx .2 -.6 -.5;dip .8 -.5 -.4",
		"망치 휘둘러 치기|S|18|ry 1.2 -1.1 -.8;rx -1.0 -1.1 -1.0;ly 1.4 -.9 -.6;lx -1.0 -1.1 -1.0;by 1 -.9 -.6;dip .5 1 .6;rk 0 .5 .3",
		"망치 땅 울리기|H|22|rx -3.3 -.3 -.4;lx -3.3 -.3 -.4;bx -.5 .8 .6;dip -1 2.5 2;rk 0 1.1 .9;lk 0 1.1 .9;rl 0 -.7 -.5;ll 0 .6 .4",
		"망치 뛰어올라 치켜들기|H|26|dip 1.5 -1 1;rx .3 -3.3 -.4;lx .3 -3.3 -.4;bx .3 -.4 .7;hx .3 -.6 .4;rk 1 0 1;lk 1 0 1",
		"방패 밀치기|Q|14|lx -.6 -1.5 -1.4;ly .4 .2 .2;bx -.2 .4 .3;by -.4 .3 .2;dip .5 1 .7;ll 0 -.7 -.5;lk 0 .4 .3;rx .3 .5 .4",
		"방패 버티기|S|20|lx -1.2 -1.4 -1.4;ly .6 .6 .6;rx -.4 -.8 -.8;bx .1 .25 .25;dip .8 1.6 1.6;rk .4 .8 .8;lk .4 .8 .8;rl 0 -.4 -.4;ll 0 .3 .3",
		"방패 내려찍기|H|22|lx -3.0 -.5 -.6;rx -2.6 -.6 -.6;bx -.3 .6 .5;dip -.5 2 1.5;rk 0 .9 .7;lk 0 .9 .7",
		"마법서 펼쳐 밀기|S|16|lx -1.0 -1.7 -1.6;rx -1.0 -1.1 -1.0;ry -.3 -.4 -.3;bx -.1 .15 .1;by .2 -.2 -.15;le -1.2 0 -.2",
		"마법서 높이 들기|R|22|rx -1.0 -2.9 -2.7;lx -1.0 -2.9 -2.7;rz 0 -.3 -.25;lz 0 .3 .25;hx .2 -.6 -.5;bx .1 -.25 -.2",
		"마법서 축복|S|24|rz 0 1.3 1.1;lz 0 -1.3 -1.1;rx -1 -.6 -.5;lx -1 -.6 -.5;hx .3 -.4 -.3;bx .2 -.2 -.1;dip .8 -.6 -.3",
		"낫 사슬 던지기|S|16|rx .6 -1.8 -1.3;ry .5 -.4 -.3;by .6 -.5 -.3;lx 0 -.6 -.4;re -1.4 0 -.2",
		"낫 낮게 회전|S|20|by! 6.283;rx -1.3 -1.4 -1.3;rz 0 -1.0 -.9;lx -1.3 -1.4 -1.3;lz 0 .7 .6;dip 0 2 1.5;rk 0 .9 .7;lk 0 .9 .7",
		"낫 내려긋기|H|24|rx -3.0 -.6 -.7;lx -2.6 -.4 -.5;bx -.3 .55 .4;by .3 -.3 -.2;dip 0 1.5 1;rk 0 .6 .4",
		"활 물러나며 쏘기|Q|16|dip 0 2.5 1;bx 0 -.3 -.2;rl 0 .7 .4;ll 0 -.5 -.3;rk 0 1 .6;lk 0 1 .6;lx -1.4 -1.5 -1.5;rx -1.4 -1.5 -1.4;ry 0 .3 .3",
		"활 힘껏 당기기|S|20|lx -1.5 -1.6 -1.6;rx -1.4 -1.5 -1.4;ry -.2 .6 .4;re 0 -1.6 0;by .3 -.4 -.3;bz 0 -.1 -.05;hy 0 .2 .15;rl 0 .3 .2;ll 0 -.3 -.2",
		"활 하늘 난사|P|26|lx -2.0 -2.6 -2.4;rx -2.0 -2.5 -2.3;re -1.2 -.2 -.6;hx -.3 -.6 -.5;bx .1 -.25 -.2;dip 0 -1 -.5",
		// ---- 우클릭 27~35
		"단검 교차 베기|Q|14|rx -1.6 -.5 -.6;ry -.6 .8 .6;lx -1.6 -.5 -.6;ly .6 -.8 -.6;bx -.15 .2 .1",
		"검 치켜들어 긋기|H|22|rx -3.0 -.5 -.6;rz .3 -.2 -.1;bx -.2 .35 .2;hx -.35 .2 .1;rl 0 -.6 -.4;ll 0 .5 .3",
		"대검 땅에 꽂기|H|24|rx -3 -.7 -.7;lx -3 -.7 -.7;bx -.3 .7 .6;dip 0 2 1.8;rk 0 .9 .8;lk 0 .9 .8",
		"지팡이 휘돌리기|P|20|rx -1.2 -2.0 -1.6;ry .6 -.6 .4;lx -.4 -.6 -.5;by .3 -.3 .2",
		"망치 뛰어 내리찍기|H|26|dip 1 -1.5 2;rx -3.4 -.2 -.3;lx -3.4 -.2 -.3;bx -.5 .9 .7;rk .8 0 1;lk .8 0 1;hx -.4 .4 .3",
		"방패 돌진|Q|16|lx -1.4 -1.5 -1.5;bx 0 .5 .4;dip 0 1.5 1;rl 0 -.8 -.6;ll 0 .6 .5",
		"마법서 주문|S|20|rx -1.0 -3.0 -2.8;lx -1.0 -3.0 -2.8;bx .1 -.3 -.2;hx .1 -.55 -.4",
		"낫 두 바퀴|S|22|by! 12.566;rx -1.4 -1.4 -1.4;rz 0 -1.2 -1.1;lx -1.4 -1.4 -1.4;lz 0 .8 .7;dip 0 1 1",
		"활 정조준|S|18|lx -1.5 -1.6 -1.6;rx -1.4 -1.5 -1.5;re 0 -1.4 -1.2;hy 0 .15 .1",
		// ---- V 기술 36~39
		"기합|R|24|rz 0 .9 .7;lz 0 -.9 -.7;rx -.3 -.5 -.4;lx -.3 -.5 -.4;bx .2 -.3 -.2;hx .2 -.4 -.3;dip 1 -.5 0",
		"무기 겨누기|S|20|rx -.5 -1.6 -1.5;lx 0 -.8 -.7;le 0 -1.2 -1;by .3 -.4 -.3;bx 0 .15 .1;rl 0 .4 .3;ll 0 -.5 -.4",
		"회전 도약|S|22|by! 6.283;dip 1.2 -2 0;rk .9 1.3 .4;lk .9 1.3 .4;rz 0 .6 .4;lz 0 -.6 -.4",
		"땅 짚고 일어서기|H|24|dip 0 3 2;bx 0 .6 .4;lx 0 -1.2 -1;rk 0 1.6 1.2;lk 0 .6 .4;rl 0 -1 -.8;hx 0 -.4 -.3",
		// ---- 궁극기 40~48
		"단검 그림자 도약|H|30|dip 1.5 -2 0;by! 6.283;rx -.5 -2.5 -.8;lx -.5 -2.5 -.8;bx .4 -.4 .4;rk 1 1.4 .4;lk 1 1.4 .4",
		"검 빛의 검 소환|R|34|rx -1 -3.1 -2.9;rz 0 .2 .15;lx -.2 .4 .3;lz 0 -.6 -.5;hx .1 -.7 -.6;bx .1 -.3 -.25;dip .6 -.4 -.3",
		"대검 꽂고 버티기|H|32|rx -3.0 -1.0 -1.0;lx -3.0 -1.0 -1.0;bx -.3 .6 .6;dip -.5 2.2 2;rk 0 1 .9;lk 0 1 .9;hx -.4 -.2 -.2",
		"지팡이 세워 기도|I|34|rx -1.0 -1.8 -1.7;lx -1.0 -1.8 -1.7;ry 0 -.4 -.4;ly 0 .4 .4;hx .3 .5 .4;bx .1 .2 .2;dip .5 1 1;rk .2 .5 .4;lk .2 .5 .4",
		"망치 하늘로 치켜들기|R|34|rx -1 -3.3 -3.1;lx -1 -3.3 -3.1;bx .2 -.4 -.3;hx .2 -.7 -.5;dip 1 -.8 -.5",
		"방패 세워 막기|S|30|lx -1.2 -1.5 -1.5;ly .5 .6 .6;rx -1 -2.6 -2.4;bx .1 .2 .2;dip .5 1.4 1.3;rk .3 .7 .6;lk .3 .7 .6",
		"마법서 꽃 피우기|R|34|rz 0 1.4 1.2;lz 0 -1.4 -1.2;rx -.5 -1.2 -1;lx -.5 -1.2 -1;hx .2 -.6 -.4;bx .1 -.3 -.2;dip .5 -1 -.6",
		"낫 들어 강림|H|32|rx -.8 -3.0 -1.2;lx -.6 -2.6 -1;by .4 -.4 .2;bx .2 -.3 .4;dip 0 -.5 1",
		"활 하늘로 시위|R|34|lx -1.8 -2.8 -2.6;rx -1.8 -2.7 -2.5;re -.3 -1.2 -1;hx -.2 -.8 -.6;bx .1 -.35 -.3;rl 0 .3 .2;ll 0 -.4 -.3",
		// ---- 몸놀림 49~53
		"점프|Q|12|rx 0 -.6 -.2;lx 0 -.6 -.2;rz 0 .4 .2;lz 0 -.4 -.2;rk .3 .9 .4;lk .3 .9 .4;rl 0 -.5 -.2;bx 0 .15 .05",
		"착지|Q|10|dip 1.6 .6 0;rk 1.0 .4 0;lk 1.0 .4 0;rl -.4 -.1 0;ll -.4 -.1 0;bx .2 .1 0;rz .25 .1 0;lz -.25 -.1 0",
		"세게 착지|S|16|dip 3 2 0;rk 1.6 1.2 0;lk 1.6 1.2 0;rl -.9 -.6 0;ll -.9 -.6 0;bx .5 .35 0;hx .3 .2 0;rx -.6 -.3 0;lx -.6 -.3 0",
		"맞음 젖혀짐|Q|10|bx -.3 -.1 0;hx -.35 -.1 0;rz .3 .1 0;lz -.3 -.1 0;by .2 .05 0",
		"맞음 움츠림|Q|10|bx .35 .1 0;bz .2 .05 0;hx .3 .1 0;dip 1 .3 0;rx -.4 -.1 0",
		// ---- 대기 54~61
		"두리번|I|70|hy .7 -.7 0;by .15 -.15 0",
		"기지개|I|60|rx -2.4 -3.0 -1;lx -2.4 -3.0 -1;rz .2 .4 .1;lz -.2 -.4 -.1;bx 0 -.25 -.1;hx 0 -.4 -.1",
		"어깨 풀기|I|50|rx -.8 .5 -.3;lx .5 -.8 .3;bz .08 -.08 0",
		"무기 살피기|I|60|rx -.9 -1.0 -.4;ry -.5 -.6 -.2;re -.6 -.8 -.3;hx .4 .45 .1;hy -.3 -.35 -.1",
		"숨 고르기|I|50|bx .15 .25 .05;dip .4 .7 .2;hx .2 .25 .05;rz .1 .15 0;lz -.1 -.15 0",
		"목 풀기|I|40|bz .12 -.12 0;hx .2 0 0;hy .3 -.3 0",
		"발끝 두드리기|P|50|rk 0 .5 .2;rl 0 -.2 -.1",
		"무기 어깨에 걸치기|I|80|rx -2.4 -2.5 -2.4;ry -.6 -.7 -.6;re -1.4 -1.5 -1.4;hy .1 .15 .1",
		// ---- 62 회피, 63 무기 돌리기
		"회피 구르기|Q|14|dip 0 4 1;bx 0 .9 .3;rk 0 1.6 .6;lk 0 1.6 .6;rl 0 -1.2 -.5;ll 0 -1.2 -.5;rx 0 -1.2 -.5;lx 0 -1.2 -.5;hx 0 .5 .2",
		"무기 돌리기|P|50|ry .6 -.6 .3;re -.5 -.5 -.3;rx -.4 -.6 -.4",
		// ---- 창(기동전사) 64~68: Z·X·C, 우클릭, 궁극기
		"창 섬광 돌격|Q|14|bx -.15 .6 .45;dip 0 1.8 1.2;rx -.6 -1.55 -1.5;lx -.6 -1.45 -1.4;ly .3 .35 .3;rl 0 .7 .5;ll 0 -.9 -.6;lk 0 .6 .4;hx .2 -.3 -.2",
		"창 질풍 연격|P|18|rx -1.0 -1.6 -1.3;lx -1.0 -1.5 -1.2;ly .4 .35 .3;by .3 -.25 .2;bx 0 .25 .15;dip .5 1 .7;rl 0 -.5 -.4;ll 0 .4 .3",
		"창 유성 강하|H|30|dip 1.2 -1.5 2.2;rx .2 -3.1 -1.2;lx .2 -2.9 -1.1;bx .3 -.4 .7;hx .3 -.5 .4;rk 1 .3 1.2;lk 1 .3 1.2",
		"창 원소 투창|S|18|rx -3.0 -1.0 -.8;rz .2 -.1 0;lx -.4 -.6 -.5;lz -.3 .4 .3;by .4 -.4 -.3;bx -.25 .3 .2;rl .3 -.6 -.4;ll -.3 .5 .3",
		"창 천공 질주|R|34|rx -1 -1.6 -1.5;lx -1 -1.5 -1.4;bx .1 .45 .35;dip .5 1.4 1.2;rl 0 -.7 -.6;ll 0 .6 .5;lk .3 .8 .7;hx .1 -.3 -.25",
		// ---- 카타나(사무라이) 69~73: Z·X·C, 우클릭, 궁극기
		"카타나 섬광 발도|Q|14|bx -.1 .5 .4;dip 0 1.6 1;rx -.2 -1.4 -1.2;ry .6 -.8 -.6;lx -.2 -1.2 -1;by .6 -.6 -.4;rl 0 .6 .4;ll 0 -.8 -.6;lk 0 .6 .4",
		"카타나 천 개의 칼날|S|24|by! 12.566;rx -1.2 -1.5 -1.4;rz 0 1.1 .9;lx -1.2 -1.5 -1.4;lz 0 -.8 -.6;dip 0 1 .6",
		"카타나 월하 일섬|H|26|dip -1 1.8 1.2;rx -3.0 -.6 -.7;lx -2.8 -.6 -.7;ry -.5 .6 .5;bx -.3 .5 .35;hx -.3 .3 .2;rk 0 .8 .6;lk 0 .5 .4",
		"카타나 속성 발도|S|16|ry .7 -.9 -.7;rx -.4 -1.5 -1.3;lx -.3 -.6 -.5;by .6 -.7 -.5;dip 0 1.2 .8;rl 0 .5 .3;ll 0 -.6 -.4",
		"카타나 무쌍 천참|R|34|rx -1 -1.5 -1.4;ry .6 -.9 -.7;lx -.8 -1.3 -1.2;by .7 -.8 -.6;dip .5 1.6 1.2;rl 0 -.7 -.6;ll 0 .6 .5;lk .3 .8 .7",
		// ---- 권갑(격투가) 74~78: Z·X·C, 우클릭, 궁극기
		"권갑 순보 붕권|Q|14|bx 0 .5 .3;dip 0 1.6 1;rx .5 -1.6 -1.4;lx -1 .6 .4;by .5 -.6 -.4;rl 0 -.9 -.6;ll 0 .7 .5",
		"권갑 백열권|S|34|rx -1.4 -1.6 -1.4;lx -1.4 -1.6 -1.4;dip .5 1.4 1;bx 0 .3 .2;rl 0 -.6 -.4;ll 0 .6 .4",
		"권갑 유성각|H|30|dip 1 -2 2.4;rx -2.8 -2.4 -.4;lx .4 -2.2 -.4;bx .3 -.2 .7;rk 1 .3 1.3;lk 1 .3 1.3",
		"권갑 속성 권|S|16|rx .5 -1.6 -1.4;lx -1 .5 .3;by .5 -.6 -.4;dip 0 1.2 .8;rl 0 -.7 -.5;ll 0 .6 .4",
		"권갑 궁극기|R|34|rx .3 -1.6 -1.5;lx -.8 .6 .4;by .6 -.7 -.5;dip .5 1.8 1.4;rl 0 -.8 -.6;ll 0 .7 .5",
		// ---- 마총(총사) 79~83
		"마총 전술 구르기|Q|18|dip 0 4 1;bx 0 .9 .2;rk 0 1.6 .6;lk 0 1.6 .6;rl 0 -1.2 -.5;ll 0 -1.2 -.5;rx 0 -1.2 -1.5;lx 0 -1.2 -1.2",
		"마총 산탄|S|16|rx -.9 -1.6 -1.9;lx -.9 -1.5 -1.7;by .2 -.1 0;bx .1 -.1 -.25;dip 0 1 .6;rl 0 -.5 -.4;ll 0 .5 .4",
		"마총 포격|H|38|rx -1.2 -1.57 -1.5;lx -1.1 -1.5 -1.45;ly .3 .4 .4;bx 0 .12 .08;dip .3 1.4 1.2;rl 0 -.7 -.6;ll 0 .6 .5",
		"마총 속성탄|S|16|rx -1 -1.57 -1.9;lx -.4 -.6 -.5;by .3 -.3 -.1;dip 0 .8 .5;rl 0 -.4 -.3;ll 0 .4 .3",
		"마총 궁극기|R|36|rx -1 -1.57 -1.6;lx -1 -1.5 -1.45;ly .3 .4 .4;bx 0 .15 .1;dip .4 1.5 1.3;rl 0 -.7 -.6;ll 0 .6 .5",
		// ---- 시계바늘(시간술사) 86~91
		"시간 되감기|S|16|dip 0 1 .5;rx -1.2 -1.2 -1;lx -1.2 -1.2 -1;bx -.2 -.1 0",
		"시간 가속|S|18|rx -1 -2.9 -2.4;lx -.8 -2.6 -2;bx .2 -.3 -.1",
		"시간 정지|S|24|rx -.6 -1.5 -1.4;lx -.6 -1.55 -1.5;by -.6 .6 .4",
		"황금 시계|S|18|rx -2.6 -2.9 -1.6;lx -2.2 -2.4 -2;bx -.2 -.3 .1",
		"크로노스의 종언|R|186|rx -1.2 -2.6 -1;lx -1.2 -2.4 -.8;bx 0 -.2 .3",
		"과거의 나|S|18|rx -.8 -1.3 -1.2;lx -.8 -1.3 -1.2;bx .2 -.2 0",
		// ---- 용아검(용제) 92~97
		"비룡 강하|R|34|rx -2.6 -2.4 -.8;lx -.6 -.6 -.5;bx -.3 .2 .6",
		"용혈 각성|H|30|rx -.5 -.6 -.5;lx -.5 -.6 -.5;bx .7 -.4 -.3",
		"용아 폭풍|H|44|rx -2.6 -.8 -.8;lx -2.2 -.5 -.5;bx -.2 .5 .3",
		"용의 숨결|H|36|rx -.4 .5 .5;lx -.4 .5 .5;bx -.3 .4 .4",
		"용제 강림|R|132|rx -2.8 -.8 -2.8;lx -2.6 -.5 -2.8;bx -.3 .4 -.3",
		"용의 부름|S|24|rx -.6 -2.9 -2.8;lx -.5 -1.2 -2.4;bx .3 -.4 -.2",
		// ---- 테서랙트(공간술사) 98~103
		"점멸|S|14|rx -.6 -1.4 -1.2;lx -.4 .6 .3;bx .3 .5 .2",
		"거울 차원|R|26|rx -.6 -2.9 -1.5;lx -.6 -.6 -1.5;bx .3 -.3 -.2",
		"특이점|H|40|rx -2.6 -1.6 -1.5;lx -2.4 -1.6 -1.5;bx -.2 .3 .4",
		"공간 붕괴|S|28|rx -1.6 -1.5 -1.35;lx -1.6 -1.5 -1.35;bx -.2 .2 .4",
		"차원 붕괴|R|128|rx -2.8 -2.3 -1.4;lx -2.6 -2.3 -1.4;bx -.3 -.2 .4",
		"차원의 문|S|24|rx -1.3 -2.2 -2.1;lx -.4 -.5 -.5;bx .2 -.2 -.2",
		// ---- 시공의 열쇠(시공술사) 104~110
		"시공 도약|S|16|rx -.6 -1.4 -1.2;lx -.4 .6 .3;bx .3 .5 .2",
		"정지된 차원|S|30|rx -.6 -2.9 -.9;lx -.6 -2.7 -.8;bx .2 -.3 .4",
		"영겁의 특이점|H|42|rx -2.6 -1.6 -1.5;lx -2.4 -1.6 -1.5;bx -.2 .3 .4",
		"평행세계의 나|R|24|rx -.6 -1.5 -1.4;lx -.6 -1.5 -1.4;bx .3 -.2 -.1",
		"천 개의 시곗바늘|H|62|rx -.6 -2.9 -1.6;lx -.6 -1.6 -1.3;bx .2 -.2 .1",
		"시공 파열|S|28|rx -1.5 -1.5 -1.4;lx -.6 -.6 -1.2;bx .1 .1 -.1",
		"영원의 종언|R|200|rx -2.8 -2.3 -1.4;lx -2.6 -2.3 -1.4;bx -.3 -.2 .4",
		// ---- 용아검 R·G 111~112
		"화룡 질주|S|24|rx -2.4 -1.4 -1.3;lx -.4 .5 .4;bx -.2 .4 .3",
		"역린|H|40|rx -.8 -1.3 -.6;lx -.8 -1.3 -.6;bx .4 .4 -.3",
	};
	public static final List<Clip> ALL = Clip.parseAll(SPECS, SET);

	/** 서버 번호 → 동작 번호 */
	public static int map(int server) {
		if (server >= 480) return 104 + Math.min(4, server - 480);   // 시공의 열쇠 Z·X·C·V·R
		if (server == 116) return 109;                                // 시공의 열쇠 우클릭
		if (server == 316) return 110;                                // 시공의 열쇠 궁극기
		if (server >= 470) return server == 473 ? 103 : 98 + Math.min(2, server - 470);   // 테서랙트 Z·X·C·V
		if (server == 115) return 101;                                // 테서랙트 우클릭
		if (server == 315) return 102;                                // 테서랙트 궁극기
		if (server >= 460) return server == 464 ? 111 : server == 465 ? 112 : server == 463 ? 97 : 92 + Math.min(2, server - 460);   // 용아검 Z·X·C·V
		if (server == 114) return 95;                                 // 용아검 우클릭
		if (server == 314) return 96;                                 // 용아검 궁극기
		if (server == 453) return 91;                                 // 시계바늘 V
		if (server >= 450) return 86 + Math.min(2, server - 450);   // 시계바늘 Z·X·C
		if (server == 113) return 89;                                 // 시계바늘 우클릭
		if (server == 313) return 90;                                 // 시계바늘 궁극기
		if (server == 441) return 85;                                 // 마총 슬라이딩
		if (server == 440) return 84;                                 // 마총 장전
		if (server >= 430) return 79 + Math.min(2, server - 430);   // 마총 Z·X·C
		if (server >= 420) return 74 + Math.min(2, server - 420);   // 권갑 Z·X·C
		if (server == 111) return 77;                                 // 권갑 우클릭
		if (server == 311) return 78;                                 // 권갑 궁극기
		if (server == 112) return 82;                                 // 마총 우클릭
		if (server == 312) return 83;                                 // 마총 궁극기
		if (server >= 410) return 69 + Math.min(2, server - 410);   // 카타나 Z·X·C
		if (server >= 400) return 64 + Math.min(2, server - 400);   // 창 Z·X·C
		if (server == 110) return 72;                                 // 카타나 우클릭
		if (server == 310) return 73;                                 // 카타나 궁극기
		if (server == 109) return 67;                                 // 창 우클릭
		if (server == 309) return 68;                                 // 창 궁극기
		if (server >= 300) return 40 + Math.min(8, server - 300);
		if (server >= 200) return 36 + ((server - 200) & 3);
		if (server >= 100) return 27 + Math.min(8, server - 100);
		return server >= 0 && server < ALL.size() ? server : -1;
	}

	public static final int INFO = N + 1, SIZE = N + 6;
	private static void play(State st, int id, float now) {
		BbAnimations.Anim bb = BbAnimations.get("player", id);
		st.pb.play(ALL.get(id), id, now, bb != null ? bb.ticks : ALL.get(id).ticks);
	}

	private static final class State {
		final Clip.Playback pb = new Clip.Playback();
		boolean ground = true; int air; float lastVy, still, nextIdle = 200, lastHurt = -99, time;
		final Random rnd = new Random();
	}
	private static final Map<Player, State> MAP = new WeakHashMap<>();
	private static boolean skillClip(int id) { return id >= 0 && id <= 48 || id == 62 || id >= 64; }

	public static void start(Player p, int serverId) {
		int id = map(serverId);
		if (id < 0) return;
		State st = MAP.computeIfAbsent(p, k -> new State());
		float now = p.tickCount + net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		if (!BbAnimations.has("player", id) && Motion.skill(p, id, now)) st.pb.stop(now); else play(st, id, now);
		st.still = 0;
	}

	/** 지금 스킬 동작이 크게 재생 중인지 (평타 동작을 덮어쓸지) */
	public static boolean busy(Player p) {
		State st = MAP.get(p);
		return st != null && skillClip(st.pb.curId) && !st.pb.done(st.time);
	}

	public static void sample(Player p, float partial, float[] out) {
		State st = MAP.computeIfAbsent(p, k -> new State());
		float now = p.tickCount + partial;
		float dt = Math.max(0, now - st.time); st.time = now;
		boolean g = p.onGround();
		float vy = (float) p.getDeltaMovement().y;
		boolean free = (st.pb.done(now) || !skillClip(st.pb.curId)) && !Motion.busy(p);
		if (!p.isPassenger() && !p.isSwimming() && !p.isFallFlying() && !p.getAbilities().flying) {
			if (st.ground && !g && vy > 0.25F && free) play(st, 49, now);
			if (!st.ground && g && free) {
				if (st.lastVy < -0.75F) play(st, 51, now);
				else if (st.air > 6) play(st, 50, now);
			}
		}
		st.air = g ? 0 : st.air + 1;
		st.ground = g; st.lastVy = vy;
		if (p.hurtTime >= 8 && now - st.lastHurt > 10 && free) { st.lastHurt = now; int k = 52 + st.rnd.nextInt(2); play(st, k, now); }
		// 대기 동작: 가만히 서 있고 휘두르지 않을 때
		boolean idleOk = g && p.getDeltaMovement().horizontalDistanceSqr() < 0.0004 && !p.isSwinging() && !Motion.busy(p) && !p.isUsingItem() && !p.isShiftKeyDown();
		st.still = idleOk ? st.still + dt : 0;
		int cur = st.pb.curId;
		if (!idleOk && (cur >= 54 && cur <= 61 || cur == 63)) st.pb.stop(now);
		if (idleOk && st.pb.done(now) && st.still > st.nextIdle) {
			int[] pool = {54, 55, 56, 57, 58, 59, 60, 61, 63};
			int k = pool[st.rnd.nextInt(pool.length)];
			ItemStack h = p.getMainHandItem();
			boolean weapon = h.getItem() instanceof ElementalWeaponItem || h.getItem() instanceof TrainingWeaponItem;
			if (!weapon && (k == 57 || k == 61 || k == 63)) k = 54;
			if (weapon && h.getItem() instanceof ElementalWeaponItem w && w.type() == WeaponType.BOW && k == 63) k = 57;
			play(st, k, now);
			st.still = 0; st.nextIdle = 140 + st.rnd.nextInt(200);
		}
		float[] info = new float[5];
		float w = st.pb.sample(now, out, i -> !BbAnimations.has("player", i), info);
		System.arraycopy(info, 0, out, INFO, 5);
		out[N] = skillClip(st.pb.curId) ? w : 0;
	}
}
