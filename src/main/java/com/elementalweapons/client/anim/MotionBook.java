package com.elementalweapons.client.anim;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.elementalweapons.item.WeaponType;

/**
 * 동작 책: 자주 쓰는 자세(POSES)와, 그 자세를 이어 만든 동작(평타·우클릭·스킬·궁극기).
 * 동작 표기: "이름|틱|조준|시각 자세 자세 채널 값; 시각 ..." — 평타는 시각 0.4 가 맞는 순간, 1 이 끝.
 * 각도: 상체·골반 y + = 오른쪽 어깨를 뒤로, 오른팔 x - = 앞으로 들기, y - = 몸 앞을 가로질러 왼쪽, 무기 wx 0 = 팔과 직각, 1.57 = 팔의 연장선
 */
final class MotionBook {
	private MotionBook() {}

	private static final String[] POSES = {
		// ---- 다리·골반
		"N0: rl .18 ro .08 rk .3 ll -.3 lo -.08 lk .32 wy .12 pz 0 air 0",
		"LD: rl .42 ro .12 rk .85 ll -.6 lo -.1 lk .4 wy .35 pz -1.5 air 0",
		"LD2: rl .5 ro .15 rk 1.15 ll -.8 lo -.12 lk .65 wy .45 pz -2.5 air 0",
		"LDL: ll .42 lo -.12 lk .85 rl -.6 ro .1 rk .4 wy -.35 pz -1 air 0",
		"SR: rl -.95 ro .06 rk .8 ll .7 lo -.08 lk .3 wy -.28 pz 3 air 0",
		"SL: ll -.95 lo -.06 lk .8 rl .7 ro .08 rk .3 wy .28 pz 3 air 0",
		"DR: rl -1.25 ro .08 rk 1.15 ll .95 lo -.1 lk .35 wy -.35 pz 5 air 0",
		"DL: ll -1.25 lo -.08 lk 1.15 rl .95 ro .1 rk .35 wy .35 pz 5 air 0",
		"WD: rl -.3 ro .45 rk .65 ll -.3 lo -.45 lk .65 wy 0 pz 0 air 0",
		"WDD: rl -.6 ro .55 rk 1.2 ll -.6 lo -.55 lk 1.2 wy 0 pz 0 air 0",
		"CR: rl -1.0 ro .15 rk 1.5 ll -.6 lo -.15 lk 1.5 wy 0 pz 0 air 0",
		"KN: rl -1.5 ro .1 rk 1.5 ll -.05 lo -.1 lk 1.6 wy -.1 pz 0 air 0",
		"UP: rl .06 ro .06 rk .05 ll -.12 lo -.06 lk .1 wy 0 pz 0 air 0",
		"TK: rl -1.3 ro .1 rk 1.8 ll -.8 lo -.1 lk 1.7 wy 0 air 1",
		"LP: rl .35 ro .1 rk 1.0 ll -1.0 lo -.1 lk 1.1 wy 0 air 1",
		// ---- 상체
		"T0: bx .06 by .08 bz 0", "cR: bx .1 by .6 bz -.08", "cR2: bx .18 by .85 bz -.12", "cL: bx .12 by -.7 bz .08", "cL2: bx .18 by -.95 bz .12",
		"oL: bx .24 by -.5 bz .06", "oL2: bx .32 by -.8 bz .12", "oL3: bx .28 by -1.0 bz .15", "oR: bx .16 by .5 bz -.06", "oR2: bx .12 by .8 bz -.12",
		"bk: bx -.32 by .1 bz 0 hx -.12", "bk2: bx -.48 by .05 bz 0 hx -.3", "fd: bx .5 by -.1 bz 0 hx .05", "fd2: bx .8 by -.12 bz 0 hx .1",
		// ---- 한손: 오른팔
		"aG: rx -.7 ry .05 rz .08 re -.7 rt 0 wx .15",
		"aHR: rx -2.6 ry .3 rz .3 re -1.2 rt .4 wx -.3", "aHR2: rx -2.85 ry .4 rz .35 re -1.5 rt .5 wx -.5",
		"aMD: rx -1.5 ry -.15 rz 0 re -.1 rt 0 wx 1.2", "aLL: rx -.55 ry -.8 rz -.1 re -.3 rt -.25 wx 1.45", "aLL2: rx -.4 ry -1.0 rz -.15 re -.55 rt -.45 wx 1.4",
		"aLC: rx -.55 ry -1.05 rz -.1 re -1.0 rt -.9 wx 1.0", "aUR: rx -2.3 ry .5 rz .25 re -.2 rt .3 wx .9", "aUR2: rx -2.7 ry .7 rz .3 re -.55 rt .6 wx .5",
		"aCR: rx -.5 ry .5 rz .2 re -1.1 rt 1.7 wx -.1", "aFW: rx -1.45 ry -.05 rz 0 re -.08 rt .1 wx 1.5", "aCL: rx -1.35 ry -1.0 rz 0 re -.35 rt -1.1 wx .8",
		"aRO: rx -1.4 ry .75 rz .1 re -.1 rt 1.0 wx .9", "aCH: rx .6 ry -.8 rz .1 re -1.95 rt 0 wx 1.3", "aTH: rx -1.55 ry -.05 rz 0 re 0 rt 0 wx 1.55",
		"aTP: rx -2.95 ry .05 rz .1 re -1.0 rt 0 wx -.4", "aSM: rx -.85 ry -.1 rz 0 re -.1 rt 0 wx .85", "aUPR: rx -3.0 ry 0 rz .12 re -.1 rt 0 wx 1.4",
		// ---- 왼팔
		"oG: lx -.8 ly .35 lz -.1 le -1.3 lt 0", "oRE: lx -1.5 ly -.05 lz 0 le -.15 lt 0", "oBK: lx .75 ly 0 lz -.45 le -.5 lt 0", "oWD: lx -.5 ly 0 lz -1.15 le -.35 lt 0",
		"oUP: lx -2.7 ly 0 lz -.3 le -.3 lt 0", "oCH: lx -.4 ly .5 lz -.05 le -1.9 lt 0", "oDN: lx -.5 ly .1 lz -.15 le -.2 lt 0",
		// ---- 두손 (왼손은 자루를 따라감)
		"bG: rx -.75 ry -.3 rz 0 re -.75 rt 0 wx .1 g 1",
		"bHR: rx -2.3 ry -.2 rz .15 re -1.2 rt .4 wx -.2 g 1", "bHR2: rx -2.5 ry -.1 rz .2 re -1.45 rt .6 wx -.45 g 1",
		"bTP: rx -2.8 ry -.35 rz 0 re -.95 rt 0 wx -.35 g 1", "bTP2: rx -2.95 ry -.35 rz 0 re -1.3 rt 0 wx -.7 g 1",
		"bMD: rx -1.5 ry -.4 rz 0 re -.15 rt 0 wx 1.15 g 1", "bLL: rx -.55 ry -.7 rz 0 re -.3 rt -.3 wx 1.45 g 1", "bLL2: rx -.4 ry -.85 rz 0 re -.55 rt -.5 wx 1.4 g 1",
		"bCR: rx -.3 ry -.1 rz .1 re -1.3 rt 1.7 wx -.2 g 1", "bCR2: rx -.15 ry .05 rz .15 re -1.45 rt 2.0 wx -.35 g 1", "bFW: rx -1.3 ry -.4 rz 0 re -.25 rt .1 wx 1.5 g 1",
		"bCL: rx -1.0 ry -.9 rz 0 re -.55 rt -1.3 wx .4 g 1", "bCL2: rx -.9 ry -1.05 rz 0 re -.85 rt -1.7 wx .1 g 1",
		"bRE: rx -1.15 ry .25 rz 0 re -.4 rt 1.2 wx .5 g 1", "bRE2: rx -1.0 ry .45 rz .1 re -.7 rt 1.7 wx .2 g 1",
		"bTL: rx .25 ry -.15 rz .1 re -.55 rt .4 wx 2.1 g 1", "bUE: rx -2.5 ry -.3 rz 0 re -.2 rt 0 wx .7 g 1", "bUE2: rx -2.85 ry -.25 rz 0 re -.5 rt 0 wx .2 g 1",
		"bSM: rx -.9 ry -.4 rz 0 re -.15 rt 0 wx .95 g 1", "bSM2: rx -.75 ry -.4 rz 0 re -.2 rt 0 wx .5 g 1",
		"bHP: rx .15 ry -.35 rz 0 re -1.35 rt .5 wx 2.3 g 1",                                                          // 허리춤 납도 자리
		// ---- 권갑: 자세 / 오른·왼 주먹 내지르기 / 당기기 / 돌려치기 / 쳐올리기
		"gG: rx -.95 ry -.2 rz .05 re -1.75 rt 0 wx 0 lx -1.2 ly .3 lz -.05 le -1.55 lt 0",
		"gRC: rx .55 ry -.15 rz .25 re -2.0 rt 0 wx 0", "gRP: rx -1.55 ry -.1 rz 0 re 0 rt 0 wx 0", "gLC: lx .5 ly .15 lz -.25 le -2.0 lt 0", "gLP: lx -1.55 ly .1 lz 0 le 0 lt 0",
		"gRB: rx -.9 ry -.25 re -1.9 wx 0", "gLB: lx -.95 ly .3 lz 0 le -1.8",
		"gLA: lx -1.1 ly -.9 lz -.25 le -1.15 lt 0", "gLH: lx -1.5 ly .7 lz 0 le -1.05 lt 0", "gHX: rx -1.3 ry -.9 rz 0 re -1.7 wx 0", "gBF: rx -1.5 ry .85 rz .05 re -.05 wx 0",
		"gHC: rx -1.2 ry .9 rz .2 re -1.0 wx 0", "gHK: rx -1.45 ry -1.0 rz 0 re -.9 wx 0", "gUC: rx .7 ry -.1 rz .15 re -1.3 wx 0", "gUP: rx -2.85 ry -.1 rz .05 re -.35 wx 0",
		// ---- 마총: 한손 겨눔 / 반동 / 두손 겨눔 / 두손 반동 / 허리
		"pA: rx -1.52 ry -.06 rz 0 re 0 rt 0 wx 1.55", "pR: rx -1.68 ry -.04 rz .03 re -.12 rt 0 wx 1.5", "pB: rx -1.5 ry -.3 rz 0 re -.05 rt 0 wx 1.55 lx -1.45 ly .5 lz 0 le -.15 lt 0",
		"pBR: rx -1.62 ry -.27 rz 0 re -.14 rt 0 wx 1.5 lx -1.55 ly .5 lz 0 le -.24 lt 0", "pH: rx -.35 ry .1 rz .1 re -1.2 rt 0 wx 1.4",
		// ---- 창 곧게 찌르기: 허리에 당김 / 더 깊이 당김 / 맞는 순간 / 끝까지 뻗음 / 온몸으로 뻗음 / 거둬들임
		"sCH: rx .55 ry -.8 rz .05 re -1.8 rt 0 wx 1.2 g 1 st 1 sx -6.5 sy 9.5 sz 3.5 sp .04 sg 0", "sCD: rx .55 ry -.8 rz .05 re -1.8 rt 0 wx 1.2 g 1 st 1 sx -7 sy 9 sz 6 sp .06 sg 1",
		"sTH: rx -1.45 ry -.25 rz 0 re 0 rt 0 wx 1.45 g 1 st 1 sx -3.5 sy 5.5 sz -12.5 sp 0 sg -4", "sTX: rx -1.45 ry -.25 rz 0 re 0 rt 0 wx 1.45 g 1 st 1 sx -3 sy 5.2 sz -15.5 sp 0 sg -4.8",
		"sTD: rx -1.45 ry -.25 rz 0 re 0 rt 0 wx 1.45 g 1 st 1 sx -2.5 sy 6.5 sz -18 sp 0 sg -5", "sRC: rx -.9 ry -.4 rz 0 re -1.2 rt 0 wx 1.4 g 1 st 1 sx -5.5 sy 8 sz -4 sp -.03 sg -1",
	};

	// 평타: 무기마다 1·2·3타 (창은 5 = 4타)
	private static final String[] SWINGS = {
		// 검: 사선 내려베기 → 왼발 내디디며 올려베기 → 깊은 찌르기
		"SWORD1|10|.4|0 N0 T0 aG oG;.16 LD cR aHR oRE;.27 LD2 cR2 aHR2 oRE;.4 SR oL aMD oG;.52 SR oL2 aLL oBK;.66 DR oL3 aLL2 oBK;1 SR oL2 aLL oBK",
		"SWORD2|10|.4|0 SR oL2 aLL oBK;.18 LDL cL aLC oG;.28 LDL cL2 aLC oG;.4 SL T0 aMD oG;.52 SL oR aUR oWD;.66 SL oR2 aUR2 oWD pz 4;1 N0 oR aUR oWD",
		"SWORD3|10|1|0 N0 oR aUR oG;.18 LD cR aCH oRE;.29 LD2 cR2 aCH oRE rx .8;.4 DR oL aTH oBK pz 6;.5 DR oL2 aTH oBK pz 8;.7 DR oL aTH oBK pz 7;1 SR oL aFW oG",
		// 대검: 발로 땅을 밟고 온몸으로 휩쓸기 → 되돌려 휩쓸기 → 머리 위에서 내려찍기
		"GREATSWORD1|14|.2|0 N0 T0 bG;.16 LD cR bCR;.29 LD2 cR2 bCR2;.4 SR T0 bFW;.52 SR oL2 bCL;.66 DR oL3 bCL2;1 SR oL2 bCL",
		"GREATSWORD2|14|.2|0 SR oL2 bCL;.17 LDL cL bCL2;.29 LDL cL2 bCL2 pz -2;.4 SL T0 bFW;.52 SL oR bRE;.66 DL oR2 bRE2;1 SL oR bRE",
		"GREATSWORD3|14|.2|0 SL oR bRE;.15 UP T0 bUE;.28 UP bk2 bTP2 py 2;.4 WD fd bSM;.48 WDD fd2 bSM2;.6 WDD bx .72 bSM;.8 WDD fd2 bSM2;1 WD fd bSM",
		// 망치: 허리로 후려치기 → 땅에서 퍼올리기 → 까치발로 치켜들어 내리찍기
		"HAMMER1|15|.2|0 N0 T0 bG;.17 LD cR bTL;.3 LD2 cR2 bCR2;.4 SR T0 bFW;.53 DR oL2 bCL;.68 DR oL3 bCL2;1 SR oL2 bCL",
		"HAMMER2|15|.2|0 SR oL2 bCL;.18 CR cR bTL;.3 CR bx .5 by .7 bz -.1 bTL rx .5;.4 SL T0 bMD wx 1.4;.52 UP bk bUE py 1;.68 UP bk2 bUE2 py 2;1 N0 bk bUE",
		"HAMMER3|15|.2|0 N0 T0 bUE;.16 UP bk bTP;.3 UP bk2 bTP2 py 4;.4 WD fd bSM py 0;.48 WDD fd2 bSM2 py 0;.58 WDD bx .7 bSM;.75 WDD fd2 bSM2;1 WD fd bSM",
		// 단검: 몸을 던지는 찌르기 → 왼손 그어올리기 → 낮게 도는 양손 베기
		"DAGGER1|7|.8|0 N0 T0 aG oG;.2 LD cR2 aCH oRE;.3 LD2 cR2 aCH oRE;.4 DR oL2 aTH oCH;.55 DR oL3 aTH oBK pz 7;1 SR oL aFW oG",
		"DAGGER2|7|.4|0 SR oL2 aTH oCH;.2 LDL cL2 aCH oCH lx -.6 ly .9;.3 LDL cL2 aCH oCH ly 1.0;.4 SL T0 aG oRE;.55 DL oR2 aG oWD lx -1.5 lz -.9;1 SL oR aG oWD",
		"DAGGER3|7|0|0 SL oR aG oWD oy 0;.18 CR cR2 aCR oCH oy .5;.28 CR cR2 aCR oCH oy .4;.42 WD bx .3 by 0 bz 0 aRO oWD oy -2.8;.58 WDD bx .3 by -.2 bz 0 aCL oWD oy -5.4;.75 WDD oL aCL oWD oy -6.283;1 WD oL aLL oBK oy -6.283",
		// 낫: 땅을 훑는 큰 베기 → 아래에서 걷어올리기 → 온몸 회전
		"SCYTHE1|13|.1|0 N0 T0 bG;.17 LD cR bCR;.3 LD2 bx .35 by .95 bz -.15 bCR2;.4 WD bx .4 by 0 bz 0 bFW rx -1.0;.53 DR bx .45 by -.85 bz .1 bCL rx -.8;.68 DR bx .4 by -1.1 bz .15 bCL2 rx -.75;1 SR oL2 bCL",
		"SCYTHE2|13|.1|0 SR oL2 bCL;.17 CR bx .5 by -.8 bz .15 bLL2;.29 CR bx .55 by -1.0 bz .2 bLL2;.4 SL T0 bMD;.53 SL bx -.15 by .55 bz -.1 bUE;.68 UP bx -.3 by .8 bz -.15 bUE2 py 1.5;1 N0 oR bUE",
		"SCYTHE3|13|0|0 N0 oR bRE oy 0;.18 LD2 cR2 bCR2 oy .55;.28 LD2 cR2 bCR2 oy .4;.42 WDD bx .3 by 0 bz 0 bFW oy -2.6;.58 WD bx .3 by -.2 bz 0 bFW oy -5.2;.74 DR oL2 bCL oy -6.283;1 SR oL bCL oy -6.283",
		// 창: 두손 내지르기 → 퍼올리기 → 깊이 파고들기 → 치켜들어 내리치기
		"SPEAR1|9|1|0 N0 T0 sCH;.17 LD cR sCH;.3 LD2 cR2 sCD;.4 SR oL sTH pz 4;.5 DR oL2 sTX pz 7;.62 DR oL2 sTX pz 7;.82 SR oL sRC pz 3;1 SR bx .16 by -.2 bz .03 sRC pz 2",
		"SPEAR2|9|.3|0 SR bx .16 by -.2 bz .03 bG;.18 CR bx .5 by .4 bz 0 bTL;.29 CR bx .6 by .5 bz -.1 bTL;.4 SL T0 bMD;.52 UP bk bUE py 1;.68 UP bk2 bUE2 py 1.5;1 N0 bk bUE",
		"SPEAR3|9|1|0 N0 bk bUE;.16 LD2 cR sCH;.3 LD2 bx .3 by 1.1 bz -.1 sCD sz 7 pz -4;.4 DR oL2 sTH pz 8;.51 DR bx .5 by -.95 bz .1 sTD pz 12;.66 DR bx .5 by -.95 bz .1 sTD pz 12;.84 SR oL sRC pz 5;1 SR oL sRC pz 3",
		"SPEAR5|9|.2|0 SR oL bG;.14 UP bk bTP;.29 TK bk2 bTP2 py 5;.4 WD fd bSM py 0;.5 WDD fd2 bSM2 py 0;.62 WDD bx .7 bSM;.8 WDD fd2 bSM2;1 WD fd bSM",
		// 카타나: 어깨 위 사선 베기 → 파고드는 가로 베기 → 두 바퀴 난도
		"KATANA1|8|.3|0 N0 T0 bG;.17 LD cR bHR;.28 LD2 cR2 bHR2;.4 SR oL bMD;.53 SR oL2 bLL;.68 DR oL3 bLL2;1 SR oL2 bLL",
		"KATANA2|8|.3|0 SR oL2 bLL;.18 LDL cL bCL2;.29 LDL cL2 bCL2;.4 SL bx .2 by 0 bz 0 bFW pz 5;.53 DL oR bRE pz 7;.68 DL oR2 bRE2 pz 7;1 SL oR bRE",
		"KATANA3|8|0|0 SL oR bRE oy 0;.16 LD2 cR2 bCR2 oy .6;.25 LD2 cR2 bCR2 oy .5;.4 WD bx .25 by 0 bz 0 bFW oy -4;.6 WDD bx .3 by 0 bz 0 bFW oy -9.6;.78 DR oL2 bCL oy -12.566;1 SR oL2 bLL oy -12.566",
		// 권갑: 오른 곧은 주먹 → 왼 곧은 주먹 → 돌려 치기 → 승천권(4타)
		"GAUNTLET1|7|.9|0 N0 T0 gG;.12 LD cR gRC gLB;.2 LD2 cR2 gRC gLB pz -2;.35 DR oL2 gRP gLC pz 7;.5 DR oL3 gRP gLC pz 8;.72 SR oL gRP re -.6 gLC pz 4;1 N0 T0 gG",
		"GAUNTLET2|7|.8|0 SR oL gG;.12 LDL bx .15 by -.75 bz .06 gRB gLA;.2 LDL bx .22 by -1.0 bz .1 gRB gLA;.35 SL bx .16 by .6 bz -.06 gRC gLH pz 5;.5 SL bx .14 by 1.0 bz -.1 gRC gLH ly 1.0 pz 6;.72 SL oR gRB gLH le -1.6 pz 3;1 N0 T0 gG",
		"GAUNTLET3|7|.2|0 SR oR gG oy 0;.1 CR bx .3 by -.5 bz .08 gHX gLB oy .25;.2 WD bx .2 by .2 bz 0 gHX gLC oy -2.7;.3 WDD bx .1 by .35 bz -.08 gBF oWD oy -5.3;.44 WDD bx .12 by .6 bz -.1 gBF oWD oy -6.6;.62 WD oR gBF re -.5 oCH oy -6.6;.8 LD oR gG oy -6.283;1 N0 T0 gG oy -6.283",
		"GAUNTLET5|7|.2|0 SR oL gG oy 0;.1 CR fd gUC gLB py -1 oy .2;.17 CR bx .7 by .6 bz -.14 gUC gLB py -2 oy .35;.26 UP bk gUP gLC py 5 oy 0;.42 LP bk2 gUP gLC py 10 oy -2.6;.62 LP bk2 gUP oBK py 9 oy -5.6;.8 UP bk rx -2.0 ry -.1 re -1.2 oBK py 2 oy -6.283;1 N0 T0 gG py 0 oy -6.283",
		// 마총: 한손 사격 → 비스듬히 돌려 쏘기 → 두 손 사격
		"GUN1|7|1|0 SR oL pA oDN;.05 SR oL pA oDN;.17 SR bx -.16 by -.2 bz 0 pR rx -2.0 re -.3 oBK pz -1.5;.42 SR bx -.02 by -.35 bz 0 pR rx -1.75 oDN;.75 SR oL pA oDN;1 SR oL pA oDN",
		"GUN2|7|1|0 SR oL pA oDN;.05 WD bx .08 by .35 bz -.05 pA rt .3 oCH;.17 WD bx -.18 by .5 bz -.05 pR rx -2.0 re -.3 rt .5 oWD pz -1.5;.42 WD bx -.02 by .42 bz -.05 pR rx -1.75 rt .3 oCH;.75 WD bx .06 by .3 bz 0 pA oCH;1 SR oL pA oDN",
		"GUN3|7|1|0 SR oL pA oDN;.06 LD bx .2 by -.05 bz 0 pB;.18 SL bk2 pBR rx -2.2 lx -2.0 re -.4 pz -3;.45 SL bk pBR rx -1.8 pz -4;.75 SL bx -.05 by -.05 bz 0 pB pz -2;1 SR oL pA oDN",
		// 지팡이: 내밀어 쏘기 → 크게 원 그리기 → 들어올려 내려꽂기
		"STAFF1|11|1|0 N0 T0 aG oG;.18 LD cR aCH oRE;.3 LD2 cR aCH oRE;.4 SR oL aTH oBK wx .6;.55 SR oL2 aTH oBK wx .7;1 SR oL aFW oG wx .5",
		"STAFF2|11|.5|0 SR oL aFW oG wx .5;.16 LD cR aRO oG;.28 LD oR2 aUR2 oWD;.4 SL T0 aMD oRE;.55 SL oL2 aCL oWD;.7 SL oL2 aCL oWD;1 N0 oL aCL oWD",
		"STAFF3|11|.5|0 N0 T0 aG oG;.16 UP bk aTP oUP;.3 UP bk2 aUPR oUP py 2;.4 WD fd aSM oDN wx .9;.5 WDD fd2 aSM oDN wx .8;.7 WDD fd aSM oWD wx .8;1 WD T0 aSM oWD wx .6",
		// 시계바늘: 왼쪽 아래에서 그어 올림 → 되돌려 가로 긋기 → 한 바퀴 돌려 내려찍기
		// 용아검: 어깨 너머에서 긁어내리기 → 되돌려 할퀴기 → 몸을 돌려 뛰어올라 두 손으로 내리찍기
		"FANG1|10|.4|0 N0 T0 aG oG;.16 LD cR2 aHR2 oRE;.29 LD2 cR2 aHR2 oRE;.4 SR oL aMD oWD;.54 SR oL3 aLL2 oBK;.7 DR oL3 aLL2 oBK;1 SR oL2 aLL oBK",
		"FANG2|10|.4|0 SR oL2 aLL oBK;.18 LDL cL2 aLC oG;.29 LDL cL2 aLC oCH;.4 SL T0 aMD oG;.54 SL oR2 aUR2 oWD pz 4;.7 SL oR2 aUR2 oWD pz 4;1 N0 oR aUR oWD",
		"FANG3|12|.3|0 N0 oR aUR oG oy 0;.14 LD2 cR2 aHR2 oRE oy .5;.28 UP bk2 aUPR oUP oy -2.6 py 5;.4 WD fd aSM oWD oy -6.283 py 0;.5 WDD fd2 aSM oBK oy -6.283;.72 WDD fd aSM oBK oy -6.283;1 WD T0 aSM oBK oy -6.283",
		"TESSERACT1|10|.8|0 N0 T0 aG oG;.16 LD cL aCL oCH;.3 LD cL2 aLC oCH;.4 SR oR aFW oBK wx .9;.55 SR oR2 aRO oBK wx .8;.75 SR oR2 aRO oWD wx .7;1 SR oR aRO oG wx .5",
		"TESSERACT2|10|.8|0 SR oR aRO oG wx .5;.16 LDL cR aCR oRE;.3 LDL cR2 aHR oRE;.4 SL T0 aMD lx -1.5 ly .1 lz 0 le -.1 lt 0;.55 SL oL2 aCL lx -1.5 ly .1 lz 0 le -.1 lt 0;.75 SL oL2 aCL oWD;1 N0 oL aCL oG",
		"TESSERACT3|12|.4|0 N0 T0 aG oG;.14 CR fd rx -1.3 rz -.6 ry -.4 re -1.3 wx .4 lx -1.3 lz .6 ly .4 le -1.3;.29 CR fd2 rx -1.35 rz -.8 ry -.5 re -1.4 wx .4 lx -1.35 lz .8 ly .5 le -1.4;.42 WD bk rx -1.45 rz 1.0 ry .3 re -.1 wx 1.1 lx -1.45 lz -1.0 ly -.3 le -.1 py 1;.56 WD bk2 rx -1.4 rz 1.3 ry .3 re -.1 wx 1.1 lx -1.4 lz -1.3 ly -.3 le -.1 py 1;.78 WD bk rx -1.3 rz 1.2 re -.1 wx 1.0 lx -1.3 lz -1.2 le -.1;1 WD T0 aG oG py 0",
		// 시공의 열쇠: 어깨 너머에서 그어 내림 → 되돌려 넓게 가름 → 허공에서 한 바퀴 돌아 자물쇠를 열듯 내리꽂음
		"KEY1|10|.5|0 N0 T0 aG oG;.16 LD cR2 aHR2 oCH;.3 LD2 cR2 aHR2 oCH;.4 SR oL aMD oBK;.55 DR oL3 aLL2 oBK pz 4;.72 DR oL3 aLL2 oWD pz 4;1 SR oL2 aLL oBK",
		"KEY2|10|.5|0 SR oL2 aLL oBK;.16 LDL cL2 aLC oCH;.3 LDL cL2 aLC oCH;.4 SL T0 aMD oWD;.55 SL oR2 aRO oWD pz 5;.74 SL oR2 aUR2 oWD pz 4;1 N0 oR aUR oWD",
		"KEY3|12|.3|0 N0 oR aUR oG oy 0;.14 CR cR2 aCR oCH oy .5;.28 UP bk2 aUPR oWD oy -3.1 py 5;.38 UP bk aUPR oUP oy -6.283 py 6;.46 WD fd aSM oWD oy -6.283 py 0;.6 WDD fd2 aSM oBK oy -6.283;.8 WDD fd aSM oWD oy -6.283;1 WD T0 aSM oBK oy -6.283",
		"CLOCK1|11|.8|0 N0 T0 aG oG;.16 LD cL aCL oRE;.3 LD cL2 aLC oRE;.4 SR oR aFW oBK wx .9;.55 SR oR2 aRO oBK wx .8;.75 SR oR2 aUR oBK wx .6;1 SR oR aRO oG wx .5",
		"CLOCK2|11|.6|0 SR oR aRO oG wx .5;.16 LD cR aHR oRE;.3 LD cR2 aHR2 oRE;.4 SL T0 aMD oWD;.55 SL oL2 aLL oWD;.75 SL oL2 aCL oWD;1 N0 oL aCL oG",
		"CLOCK3|11|.4|0 N0 T0 aG oG oy 0;.14 CR fd aCR oCH oy .5;.28 UP bk2 aUPR oWD oy -3.1 py 4;.38 UP bk aUPR oWD oy -6.283 py 5;.47 WD fd aSM oWD oy -6.283 py 0;.6 WDD fd2 aSM oWD wx .8 oy -6.283;.8 WDD fd aSM oUP wx .8 oy -6.283;1 WD T0 aSM oUP wx .6 oy -6.283",
		// 마법서: 손바닥 밀기 → 쓸어내기 → 두 팔로 불러내기
		"BOOK1|11|1|0 N0 T0 aG oG;.18 LDL cL aG oCH;.3 LDL cL2 aG oCH lx .2;.4 SL oR aG oRE;.55 DL oR2 aG oRE rx -.5;1 SL oR aG oRE",
		"BOOK2|11|.6|0 SL oR aG oRE;.18 LD cL2 aG oCH ly 1.1;.3 LD cL2 aG oCH ly 1.2;.4 SL T0 aG oRE;.56 SL oR2 aG oWD lx -1.5;1 N0 oR aG oWD",
		"BOOK3|11|.4|0 N0 T0 aG oG;.18 CR bx .45 by 0 bz 0 aG oDN;.3 CR bx .55 by 0 bz 0 rx -.3 ry -.3 re -.9 oDN;.42 UP bk aUPR oUP wx .2 py 2;.6 UP bk2 rx -2.6 ry .3 rz .5 re -.2 oUP lz -.6 wx .1 py 3;.8 UP bk2 rx -2.6 rz .6 oUP lz -.7 py 2.4;1 UP bk rx -2.3 rz .5 oUP lz -.6 py 0",
		// 활: 당겨 놓기 / 젖히며 세 발
		"BOW1|9|1|0 N0 T0 oG aFW wx 0;.2 LD oR rx -1.5 ry .1 rz 0 re 0 rt 0 wx 0 lx -1.5 ly .3 lz 0 le -.6;.36 LD oR2 rx -1.55 ry -.45 rz 0 re 0 wx 0 lx -1.45 ly .9 lz -.2 le -1.9;.43 LD oR2 rx -1.4 ry -.45 re 0 wx -.15 oWD lx -1.2;.6 LD oR rx -1.5 ry -.4 re 0 wx 0 oWD;1 N0 oR rx -1.3 ry -.3 re -.1 wx 0 oWD",
		"BOW2|9|1|0 N0 oR oWD rx -1.3 ry -.3 re -.1 wx 0;.2 LDL oR rx -1.5 ry .1 rz 0 re 0 rt 0 wx 0 lx -1.5 ly .3 lz 0 le -.6;.36 LDL oR2 rx -1.55 ry -.45 re 0 wx 0 lx -1.45 ly .9 lz -.2 le -1.9;.43 LDL oR2 rx -1.4 ry -.45 re 0 wx -.15 oWD lx -1.2;.6 LDL oR rx -1.5 ry -.4 re 0 wx 0 oWD;1 N0 oR rx -1.3 ry -.3 re -.1 wx 0 oWD",
		"BOW3|9|1|0 N0 oR oWD rx -1.3 ry -.3 re -.1 wx 0;.2 LD2 bk rx -1.7 ry .1 rz 0 re 0 rt 0 wx 0 lx -1.6 ly .3 lz 0 le -.6;.36 LD2 bx -.4 by .8 bz -.1 rx -1.65 ry -.45 re 0 wx 0 lx -1.55 ly .9 lz -.2 le -2;.44 LD2 bx -.5 by .7 bz -.1 rx -1.45 ry -.4 re 0 wx -.3 oWD;.65 LD oR rx -1.5 ry -.4 re 0 wx 0 oWD;1 N0 oR rx -1.3 ry -.3 re -.1 wx 0 oWD",
		// 방패만 들었을 때
		"SHIELD1|10|.6|0 N0 T0 aG oG;.2 LD cR aCH oCH;.3 LD2 cR2 aCH oCH;.4 SL oR aG oRE;.55 DL oR2 aG oRE;1 SL oR aG oG",
	};

	// 스킬: 번호는 PlayerClips 와 같음 (0~26 Z·X·C, 27~35 우클릭, 36~39 전직, 40~48 궁극기, 62 회피, 64~73 창·카타나)
	private static final Map<Integer, String> SKILLS = new LinkedHashMap<>();
	private static void s(int id, String spec) { SKILLS.put(id, spec); }
	static {
		// ---- 단검
		s(0, "단검 그림자 걸음|14|.3|0 N0 T0 aG oG;.12 CR bx .5 by .3 bz 0 aCH oCH;.28 DR bx .7 by -.2 bz 0 rx .9 ry 0 rz .3 re -.2 wx 2 lx .9 lz -.35 le -.2 pz 6;.55 DR bx .75 by .2 bz 0 rx 1.0 rz .35 re -.2 wx 2 lx 1.0 lz -.4 le -.2 pz 7;.72 DL oL2 aLL oBK;1 SL oL aG oG");
		s(1, "단검 칼날 부채|16|.8|0 N0 T0 aG oG;.15 LD cR2 aCL rx -1.0 re -1.5 oCH ly .9;.32 LD2 bx .25 by .5 bz -.1 aCL rx -.9 ry -1.2 re -1.8 oCH ly 1.1 le -2.1;.47 WD bx .1 by 0 bz 0 aRO oWD lx -1.4 lz -.8;.6 WDD bx .3 by 0 bz 0 aRO ry 1.1 oWD lx -1.3 lz -1.1;1 WD T0 aRO oWD");
		s(2, "단검 그림자 환영|20|0|0 N0 T0 aG oG oy 0;.15 CR bx .5 by .6 bz 0 aCR oCH oy .5;.3 CR bx .4 by .3 bz 0 aRO oWD oy -1.2;.55 WDD bx .3 by 0 bz 0 aRO oWD oy -6.6;.72 WDD bx .4 by -.3 bz 0 aCL oWD oy -11.6;.85 KN bx .4 by -.5 bz .1 aLL oBK oy -12.566;1 KN bx .35 by -.4 bz 0 aLL oBK oy -12.566");
		// ---- 검
		s(3, "검 돌진 찌르기|14|.8|0 N0 T0 aG oG;.14 LD2 cR2 aCH oRE;.28 DR oL2 aTH oBK pz 7;.55 DR bx .5 by -.95 bz .1 aTH oBK pz 9;.72 DR oL2 aTH oBK;1 SR oL aFW oG");
		s(4, "검 회전 베기|18|0|0 N0 T0 aG oG oy 0;.16 LD2 cR2 aCR oRE oy .6;.28 LD2 cR2 aCR oRE oy .5;.45 WD bx .2 by 0 bz 0 aRO oWD oy -3.2;.62 WDD bx .25 by -.3 bz .05 aFW oWD oy -6.1;.76 DR oL2 aCL oBK oy -6.283;1 SR oL aLL oBK oy -6.283");
		s(5, "검 하늘 가르기|24|.2|0 N0 T0 aG oG;.16 CR fd aCH oDN;.34 LP bk2 aTP oUP py 6;.42 LP bk2 aTP oUP py 7;.52 WD fd aSM oBK py 0;.6 WDD fd2 aSM oBK rx -.75 wx .5 py 0;.72 WDD fd aSM oBK;1 KN fd aSM oBK");
		// ---- 대검
		s(6, "대검 올려베기|18|.2|0 N0 T0 bG;.16 LD cR bTL;.32 CR bx .55 by .7 bz -.1 bTL rx .45;.46 SL T0 bMD;.58 UP bk bUE py 3;.72 UP bk2 bUE2 py 4;1 N0 bk bUE py 0");
		s(7, "대검 삼단 베기|24|.2|0 N0 T0 bG;.1 LD2 cR2 bCR2;.22 SR T0 bFW;.3 SR oL2 bCL;.38 LDL cL2 bCL2;.48 SL T0 bFW;.56 SL oR bRE;.64 UP bk2 bTP2 py 2;.76 WD fd bSM py 0;.84 WDD fd2 bSM2;1 WD fd bSM");
		s(8, "대검 대지 분쇄|26|.1|0 N0 T0 bG;.14 CR fd bTL;.3 TK bk bTP py 6;.42 TK bk2 bTP2 py 9;.52 WD fd bSM py 0;.6 WDD fd2 bSM2 py 0;.68 WDD bx .7 bSM;.8 WDD fd2 bSM2;1 WD fd bSM");
		// ---- 지팡이
		s(9, "지팡이 내리꽂기|18|.3|0 N0 T0 aG oG;.18 UP bk aTP oUP;.32 UP bk2 aUPR oUP py 3;.47 WD fd aSM oDN wx .7 py 0;.56 WDD fd2 aSM oDN wx .7;.72 WDD fd aSM oWD wx .7;1 WD T0 aSM oWD wx .5");
		s(10, "지팡이 원 그리기|22|.5|0 N0 T0 aG oG;.16 LD cR2 aCR oRE;.3 LD oR aUR oWD;.42 WD bk aUPR oUP;.54 SL oL aCL oWD;.66 SL fd aLL oBK;.78 SR T0 aFW oBK wx .7;.88 SR oL aTH oBK wx .7;1 SR oL aFW oG wx .5");
		s(11, "지팡이 하늘로|26|.1|0 N0 T0 aG oG;.18 CR fd rx -.5 ry -.4 rz 0 re -1.1 rt 0 wx .3 oCH;.32 CR bx .5 by 0 bz 0 rx -.4 ry -.4 re -1.3 wx .3 oCH;.48 UP bk2 aUPR oUP py 5;.62 UP bk2 aUPR oWD lx -2.2 lz -.7 py 6;.82 UP bk2 aUPR oWD lx -2.2 lz -.8 py 5;1 UP bk aUPR oWD py 0");
		// ---- 망치
		s(12, "망치 휘둘러 치기|18|.1|0 N0 T0 bG;.16 LD cR bTL;.33 LD2 cR2 bCR2;.46 SR T0 bFW;.58 DR oL2 bCL;.72 DR oL3 bCL2;1 SR oL2 bCL");
		s(13, "망치 땅 울리기|22|.1|0 N0 T0 bG;.16 UP bk bTP;.38 UP bk2 bTP2 py 5;.5 WD fd bSM py 0;.57 WDD fd2 bSM2 py 0;.66 WDD bx .66 bSM;.76 WDD fd2 bSM2;1 WD fd bSM");
		s(14, "망치 뛰어올라 치켜들기|26|.1|0 N0 T0 bG;.16 CR fd2 bTL;.28 CR fd2 bTL rx .5;.44 LP bk bUE py 6;.56 TK bk2 bTP2 py 9;.7 TK bk2 bTP2 py 7;.8 WD fd bSM py 0;.88 WDD fd2 bSM2 py 0;1 WDD fd bSM");
		// ---- 방패 (왼손)
		s(15, "방패 밀치기|14|.4|0 N0 T0 aG oG;.14 LDL cL aG oCH;.24 LDL cL2 aG oCH lx .1;.34 DL oR2 aCH oRE pz 6;.5 DL bx .35 by .95 bz -.1 aCH oRE pz 8;.7 DL oR aCH oRE;1 SL oR aG oG");
		s(16, "방패 버티기|20|.2|0 N0 T0 aG oG;.2 UP bk aG oUP;.42 WDD bx .3 by .35 bz 0 aCR lx -1.35 ly .45 lz 0 le -.7;.5 WDD bx .42 by .4 bz 0 aCR lx -1.2 ly .5 lz 0 le -1.0;1 WDD bx .36 by .4 bz 0 aCR lx -1.25 ly .5 lz 0 le -.9");
		s(17, "방패 내려찍기|22|.1|0 N0 T0 aG oG;.18 CR fd aCR oCH;.4 LP bk2 aCR oUP py 7;.52 WD fd aCR oDN py 0;.6 KN fd2 aCR oDN lx -.6 py 0;.75 KN fd aCR oDN;1 KN fd aCR oDN");
		// ---- 마법서
		s(18, "마법서 펼쳐 밀기|16|.8|0 N0 T0 aG oG;.18 LDL cL aG oCH;.34 LDL cL2 aG oCH lx .3 le -2.1;.47 DL oR aG oRE pz 6;.6 DL oR2 aG oRE pz 7;1 SL oR aG oRE");
		s(19, "마법서 높이 들기|22|.1|0 N0 T0 aG oG;.18 CR fd rx -.4 ry -.35 rz 0 re -1.2 wx 0 oCH;.32 CR fd rx -.3 ry -.35 re -1.4 oCH;.48 UP bk2 aUPR oUP wx .2 py 5;.66 UP bk2 aUPR oUP wx .2 rz .35 lz -.5 py 6;1 UP bk aUPR oUP wx .2 py 0");
		s(20, "마법서 축복|24|0|0 N0 T0 aG oG;.18 CR bx .4 by 0 bz 0 rx -.9 ry -.6 rz 0 re -1.6 wx 0 lx -.9 ly .6 lz 0 le -1.7;.4 WD bk rx -1.2 ry .2 rz .9 re -.4 wx 0 oWD py 1;.52 UP bk2 rx -.9 ry 0 rz 1.45 re -.1 wx 0 lx -.9 lz -1.45 le -.1 py 4;.8 UP bk2 rx -1.1 rz 1.5 re -.1 wx 0 lx -1.1 lz -1.5 le -.1 py 5;1 UP bk rx -.9 rz 1.1 re -.2 wx 0 oWD py 0");
		// ---- 낫
		s(21, "낫 사슬 던지기|16|.8|0 N0 T0 aG oG g 0;.16 LD cR2 aUR2 oRE;.32 LD2 cR2 aHR2 oRE;.46 DR oL2 aTH oBK pz 5;.6 DR oL3 aTH oBK pz 6;.78 LD oR bRE rx -1.0;1 N0 oR bG");
		s(22, "낫 낮게 회전|20|0|0 N0 T0 bG oy 0;.16 LD2 cR2 bCR2 oy .6;.28 CR bx .5 by .7 bz -.1 bCR2 oy .5;.45 WDD bx .45 by 0 bz 0 bFW rx -.95 oy -3.3;.62 WDD bx .45 by -.2 bz 0 bFW rx -.95 oy -6;.76 DR bx .4 by -.8 bz .12 bCL oy -6.283;1 SR oL2 bCL oy -6.283");
		s(23, "낫 내려긋기|24|.1|0 N0 T0 bG;.18 LD cR bHR;.38 UP bk2 bTP2 py 5;.5 SR fd bMD py 0;.58 DR bx .75 by -.5 bz .15 bLL py 0;.7 DR bx .7 by -.7 bz .2 bLL2;1 SR oL2 bLL");
		// ---- 활
		s(24, "활 물러나며 쏘기|16|.8|0 N0 T0 aG oG;.12 CR fd rx -1.0 ry -.3 re -.4 wx 0 oCH;.26 LP bk rx -1.5 ry -.35 rz 0 re 0 wx 0 lx -1.45 ly .8 lz 0 le -1.9 py 5 pz -4;.38 LP bk2 rx -1.4 ry -.4 re 0 wx -.2 oWD py 6 pz -5;.6 LD2 bx .2 by .7 bz -.1 rx -1.5 ry -.4 re 0 wx 0 oWD py 0 pz -3;1 LD oR rx -1.4 ry -.3 re 0 wx 0 oWD");
		s(25, "활 힘껏 당기기|20|1|0 N0 T0 aG oG;.16 LD oR rx -1.5 ry .1 rz 0 re 0 wx 0 lx -1.5 ly .3 lz 0 le -.5;.46 LD2 bx -.08 by .95 bz -.08 rx -1.57 ry -.55 rz 0 re 0 wx 0 lx -1.45 ly 1.0 lz -.25 le -2.1;.52 LD2 bx .1 by .9 bz -.05 rx -1.35 ry -.5 re 0 wx -.35 lx -1.2 lz -1.3 le -.3;.7 LD2 oR rx -1.5 ry -.45 re 0 wx 0 oWD;1 LD oR rx -1.4 ry -.3 re 0 wx 0 oWD");
		s(26, "활 하늘 난사|26|.1|0 N0 T0 aG oG;.18 CR bk rx -1.9 ry -.1 rz 0 re 0 wx 0 lx -1.9 ly .4 lz 0 le -.8;.28 LD2 bk2 rx -2.4 ry -.3 re 0 wx 0 lx -2.2 ly .7 le -2;.34 LD2 bk rx -2.25 ry -.3 re 0 wx -.2 lx -1.8 ly .5 lz -.9 le -.5;.46 LD2 bk2 rx -2.4 ry -.3 re 0 wx 0 lx -2.2 ly .7 lz 0 le -2;.52 LD2 bk rx -2.25 re 0 wx -.2 lx -1.8 lz -.9 le -.5;.64 LD2 bk2 rx -2.4 ry -.3 re 0 wx 0 lx -2.2 ly .7 lz 0 le -2;.7 LD bk rx -2.2 re 0 wx -.3 lx -1.6 lz -1.2 le -.3;1 N0 T0 rx -1.4 ry -.2 re -.1 wx 0 oWD");
		// ---- 우클릭
		s(27, "단검 교차 베기|14|.3|0 N0 T0 aG oG;.18 LD bk rx -2.5 ry .5 rz .3 re -.9 wx 0 lx -2.5 ly -.5 lz -.3 le -.9;.28 LD2 bk2 rx -2.7 ry .6 rz .4 re -1.1 wx 0 lx -2.7 ly -.6 lz -.4 le -1.1;.4 DR fd rx -1.0 ry -.7 rz 0 re -.1 wx 1.2 lx -1.0 ly .7 lz 0 le -.1;.56 DR fd2 rx -.5 ry -1.0 re -.4 wx 1.0 lx -.5 ly 1.0 le -.4;1 SR fd rx -.6 ry -.8 re -.5 wx .9 lx -.6 ly .8 le -.5");
		s(28, "검 치켜들어 긋기|22|.2|0 N0 T0 aG oG;.18 LD cR aHR oRE;.38 UP bk2 aTP oUP py 4;.5 SR oL aSM oBK py 0;.58 DR fd2 aSM oBK rx -.75 wx .5;.72 DR fd aSM oBK;1 SR oL aLL oBK");
		s(29, "대검 땅에 꽂기|24|0|0 N0 T0 bG;.18 UP bk bTP;.38 LP bk2 rx -2.7 ry -.4 rz 0 re -.4 rt 0 wx 2.4 g 1 py 6;.52 WD fd rx -.95 ry -.45 rz 0 re -.35 rt 0 wx 2.5 g 1 py 0;.6 KN fd2 rx -.8 ry -.45 re -.5 rt 0 wx 2.4 g 1;1 KN fd rx -.9 ry -.45 re -.5 rt 0 wx 2.5 g 1");
		s(30, "지팡이 휘돌리기|20|.3|0 N0 T0 aG oG rt 0;.16 LD cR aRO oRE;.32 LD cR aUPR oG rt 1.6 wx .3;.48 WD T0 aUPR oWD rt 4.7 wx .2;.64 WD T0 aUPR oWD rt 7.9 wx .2;.76 SR oL aTH oBK rt 6.283 wx .6;1 SR oL aFW oG rt 6.283 wx .5");
		s(31, "망치 뛰어 내리찍기|26|.1|0 N0 T0 bG;.16 CR fd2 bTL;.34 LP bk bTP py 7;.44 TK bk2 bTP2 py 9;.52 WD fd bSM py 0;.6 WDD fd2 bSM2 py 0;.68 WDD bx .68 bSM;.8 WDD fd2 bSM2;1 WD fd bSM");
		s(32, "방패 돌진|16|.2|0 N0 T0 aG oG;.14 LD2 bx .3 by .3 bz 0 aCR oCH;.28 DL bx .55 by .65 bz -.05 aCR lx -1.35 ly .35 lz 0 le -.75 pz 6;.45 DR bx .6 by .7 bz -.05 aCR lx -1.4 ly .35 le -.6 pz 7;.64 DL bx .55 by .8 bz -.1 aCR lx -1.45 ly .3 le -.4 pz 8;1 SL oR aG oG");
		s(33, "마법서 주문|20|.2|0 N0 T0 aG oG;.2 CR fd rx -.4 ry -.35 rz 0 re -1.3 wx 0 oCH;.46 UP bk2 aUPR oUP wx .2 py 4;.56 UP bk2 aUPR oUP wx .2 rz .4 lz -.6 py 5;1 UP bk aUPR oUP wx .2 py 0");
		s(34, "낫 두 바퀴|22|0|0 N0 T0 bG oy 0;.14 LD2 cR2 bCR2 oy .7;.24 LD2 cR2 bCR2 oy .6;.42 WD bx .25 by 0 bz .1 bFW oy -4;.58 WDD bx .35 by 0 bz -.1 bFW rx -1.0 oy -8.6;.72 WDD bx .3 by -.3 bz 0 bCL oy -12.1;.82 DR oL2 bCL2 oy -12.566;1 SR oL2 bCL oy -12.566");
		s(35, "활 정조준|18|1|0 N0 T0 aG oG;.18 LD oR rx -1.5 ry .1 rz 0 re 0 wx 0 lx -1.5 ly .3 lz 0 le -.5;.45 LD2 bx 0 by .95 bz -.05 rx -1.57 ry -.55 re 0 wx 0 lx -1.45 ly 1.0 lz -.25 le -2.1;.54 LD bx .05 by .9 bz -.05 rx -1.4 ry -.5 re 0 wx -.3 lx -1.2 lz -1.2 le -.3;.75 LD oR rx -1.5 ry -.4 re 0 wx 0 oWD;1 N0 oR rx -1.3 ry -.3 re 0 wx 0 oWD");
		// ---- 전직 V
		s(36, "기합|24|0|0 N0 T0 aG oG;.2 CR bx .55 by 0 bz 0 rx -.9 ry -.5 rz 0 re -1.9 wx .3 oCH;.36 CR bx .65 by 0 bz 0 rx -.8 ry -.5 re -2.1 wx .3 oCH le -2.1;.48 WDD bk2 rx -.3 ry 0 rz .95 re -.9 wx .3 lx -.3 lz -.95 le -.9;.6 WDD bk2 rx -.35 rz 1.05 re -.8 wx .3 lx -.35 lz -1.05 le -.8;.85 WDD bk rx -.35 rz 1.0 re -.8 wx .3 lx -.35 lz -1.0 le -.8;1 WD T0 aG oG");
		s(37, "무기 겨누기|20|.8|0 N0 T0 aG oG;.2 LD cR2 aCR oG;.36 LD cR2 aHR oG;.48 SR oL aFW oCH;.6 SR oL2 aTH oCH;1 SR oL aTH oCH");
		s(38, "회전 도약|22|0|0 N0 T0 aG oG ox 0 oy 0;.18 CR fd aCR oCH oy .6;.36 TK bx .5 by 0 bz 0 aRO oWD oy -2.2 py 8;.56 TK bx .4 by 0 bz 0 aRO oWD oy -5.4 py 10;.72 WDD fd aCL oWD oy -6.283 py 0;1 WD T0 aG oWD oy -6.283");
		s(39, "땅 짚고 일어서기|24|0|0 N0 T0 aG oG;.2 CR fd aCR oDN;.42 KN bx .85 by -.3 bz 0 hx -.3 aRO rx -.2 lx -.7 ly .1 lz 0 le 0;.58 KN bx .9 by -.35 bz 0 hx -.4 aRO rx 0 lx -.65 le 0;.8 SR bx .4 by -.2 bz 0 hx -.1 aRO oDN;1 N0 T0 aG oG");
		// ---- 궁극기
		s(40, "단검 그림자 도약|30|0|0 N0 T0 aG oG oy 0;.16 CR fd2 aCR oCH;.34 LP bk2 rx -2.6 rz .4 ry .2 re -.8 wx .3 lx -2.6 lz -.4 ly 0 le -.8 oy -1.5 py 9;.48 TK bx .5 by 0 bz 0 rx -2.4 rz .5 re -1 wx .4 lx -2.4 lz -.5 le -1 oy -5 py 11;.58 WD fd rx -.8 ry -.6 rz 0 re -.1 wx 1.3 lx -.8 ly .6 lz 0 le -.1 oy -6.283 py 0;.68 KN fd2 rx -.4 ry -.8 re -.3 wx 1.2 lx -.4 ly .8 le -.3 oy -6.283;1 KN fd rx .5 rz .4 ry 0 re -.2 wx 1.6 oBK oy -6.283");
		s(41, "검 빛의 검 소환|34|0|0 N0 T0 aG oG;.16 KN fd rx -.7 ry -.35 rz 0 re -1.1 rt 0 wx 0 oCH;.34 KN fd rx -.6 ry -.35 re -1.3 wx 0 oCH;.5 UP bk2 aUPR oWD py 3;.62 UP bk2 aUPR oWD lz -1.3 py 5;.85 UP bk2 aUPR oWD lz -1.35 py 4;1 WD T0 aSM oBK py 0");
		s(42, "대검 꽂고 버티기|32|0|0 N0 T0 bG;.18 UP bk bTP;.4 LP bk2 rx -2.7 ry -.4 rz 0 re -.4 rt 0 wx 2.4 g 1 py 7;.52 WD fd rx -.95 ry -.45 re -.35 rt 0 wx 2.5 g 1 py 0;.6 WDD fd2 rx -.8 ry -.45 re -.5 rt 0 wx 2.4 g 1;.85 WDD fd rx -.85 ry -.45 re -.55 rt 0 wx 2.5 g 1;1 WD T0 rx -.85 ry -.45 re -.6 rt 0 wx 2.4 g 1");
		s(43, "지팡이 세워 기도|34|0|0 N0 T0 aG oG;.2 UP bk aUPR oWD;.42 KN bx .2 by 0 bz 0 rx -1.1 ry -.45 rz 0 re -.75 rt 0 wx .25 lx -1.1 ly .45 lz 0 le -.75 hx .3;.6 KN bx .35 by 0 bz 0 rx -1.15 ry -.45 re -.85 wx .4 lx -1.15 ly .45 le -.85 hx .4;.8 KN bx .25 rx -1.2 ry -.45 re -.8 wx .35 lx -1.2 ly .45 le -.8 hx .2;1 UP bk aUPR oWD hx -.2");
		s(44, "망치 하늘로 치켜들기|34|0|0 N0 T0 bG;.16 CR fd2 bTL;.32 CR fd2 bTL rx .5;.48 WD bk2 bUE wx 1.3 py 3;.6 WDD bk2 bUE rx -2.75 wx 1.4 py 0;.85 WDD bk2 bUE rx -2.75 wx 1.4;.93 WDD fd bSM;1 WDD fd2 bSM2");
		s(45, "방패 세워 막기|30|0|0 N0 T0 aG oG;.18 UP bk aUPR oUP;.42 KN bx .25 by .3 bz 0 aCR lx -1.45 ly .4 lz 0 le -.5;.52 KN bx .4 by .35 bz 0 aCR lx -1.3 ly .45 le -.9;.85 KN bx .35 by .35 bz 0 aCR lx -1.35 ly .45 le -.8;1 WD T0 aG oG");
		s(46, "마법서 꽃 피우기|34|0|0 N0 T0 aG oG oy 0;.2 CR bx .6 by 0 bz 0 rx -.7 ry -.6 rz 0 re -1.9 wx 0 lx -.7 ly .6 lz 0 le -2.0;.34 CR bx .65 by 0 bz 0 rx -.7 ry -.6 re -2 wx 0 lx -.7 ly .6 le -2.1 oy .3;.5 UP bk rx -1.6 rz .9 ry 0 re -.2 wx .1 lx -1.6 lz -.9 ly 0 le -.2 oy -3.2 py 5;.66 UP bk2 rx -2.1 rz 1.0 re -.1 wx .1 lx -2.1 lz -1.0 le -.1 oy -6.283 py 7;.85 UP bk2 rx -2.2 rz .9 re -.1 wx .1 lx -2.2 lz -.9 le -.1 oy -6.283 py 6;1 UP bk rx -1.6 rz .9 re -.2 wx .1 oWD oy -6.283 py 0");
		s(47, "낫 들어 강림|32|0|0 N0 T0 bG;.18 LD2 cR2 bCR2;.36 UP bk2 bUE2 py 6;.5 UP bk2 bUE wx .4 py 9;.7 TK bk2 bTP2 py 8;.8 SR fd bMD py 0;.88 DR bx .75 by -.5 bz .15 bLL py 0;1 DR oL3 bLL2");
		s(48, "활 하늘로 시위|34|0|0 N0 T0 aG oG;.18 CR T0 rx -1.4 ry 0 rz 0 re -.2 wx 0 lx -1.3 ly .4 lz 0 le -.9;.4 LD2 bk2 rx -2.4 ry -.35 re 0 wx 0 lx -2.2 ly .8 lz -.1 le -1.8;.58 LD2 bk2 bx -.55 rx -2.5 ry -.4 re 0 wx 0 lx -2.25 ly .95 lz -.2 le -2.2;.64 LD2 bk rx -2.25 ry -.35 re 0 wx -.35 lx -1.6 lz -1.3 le -.2;.85 LD bk rx -2.35 ry -.3 re 0 wx -.1 lx -1.5 lz -1.2 le -.2;1 N0 T0 rx -1.4 ry -.2 re -.1 wx 0 oWD");
		// ---- 회피: 어깨로 구르기
		s(62, "회피 구르기|14|0|0 CR fd aCH oCH ox 0;.14 CR fd2 rx -.8 ry -.3 rz 0 re -1.4 wx .6 lx -.8 ly .3 lz 0 le -1.4 ox .5 py -2;.34 TK bx .95 by 0 bz 0 hx .5 rx -.7 ry -.4 re -1.8 wx .6 lx -.7 ly .4 le -1.8 ox 2.4 py -4;.6 TK bx .95 by 0 bz 0 hx .5 rx -.7 ry -.4 re -1.8 wx .6 lx -.7 ly .4 le -1.8 ox 5.0 py -4;.8 CR fd hx 0 aCH oDN ox 6.283 py 0;1 SR oL aG oBK ox 6.283");
		// ---- 창
		s(64, "창 섬광 돌격|14|.8|0 N0 T0 sCH;.14 LD2 cR2 sCD;.28 DR oL2 sTX pz 9;.55 DR bx .5 by -.95 bz .1 sTD pz 12;.75 DR oL2 sTX pz 8;1 SR oL sRC pz 3");
		s(65, "창 질풍 연격|18|1|0 N0 T0 sCH;.1 LD2 cR2 sCD;.2 DR oL2 sTX;.3 LD cR sCH sy 8;.4 SR oL2 sTX sy 3 sp -.08;.5 LD cR sCH;.6 SR oL2 sTX sy 8 sp .1;.7 LD2 cR2 sCD sz 7;.82 DR oL3 sTD pz 11;1 SR oL sRC pz 4");
		s(66, "창 유성 강하|30|.1|0 N0 T0 bG;.14 CR fd2 bTL;.32 LP bk bUE py 8;.46 TK bk2 rx -2.7 ry -.3 rz 0 re -.7 rt 0 wx 2.5 g 1 py 11;.54 WD fd rx -1.0 ry -.4 re -.2 rt 0 wx 2.4 g 1 py 0;.62 KN fd2 rx -.8 ry -.4 re -.3 rt 0 wx 2.3 g 1;.8 KN fd rx -.85 ry -.4 re -.35 rt 0 wx 2.35 g 1;1 SR oL bG");
		s(67, "창 원소 투창|18|.8|0 N0 T0 aG oG g 0;.18 LD cR aHR oRE rx -2.2 wx 2.2;.36 LD2 bx -.25 by 1.0 bz -.12 rx -2.3 ry .6 rz .3 re -1.4 rt 0 wx 2.1 oRE;.47 SR oL2 aTH oBK pz 4;.6 DR fd2 aLL oBK pz 6;1 SR oL2 aLL oBK");
		s(68, "창 천공 질주|34|.3|0 N0 T0 sCH;.14 CR fd2 sCH;.3 LD2 cR2 sCD;.44 DR oL2 sTX pz 9;.7 DR bx .55 by -.85 bz .08 sTD pz 12;.88 DR bx .5 by -.8 bz .08 sTD pz 10;1 SR oL sRC");
		// ---- 카타나
		s(69, "카타나 섬광 발도|14|.2|0 N0 T0 bHP;.14 LD2 bx .5 by -.55 bz .05 bHP;.22 LD2 bx .55 by -.6 bz .05 bHP ry -.6;.32 DR bx .4 by .2 bz 0 aFW oCH g 0 pz 8;.44 DR bx .35 by .8 bz -.1 aRO oBK g 0 pz 10;.62 DR oR2 aRO oBK ry .95 g 0 pz 9;.82 KN fd aRO rx -.6 oCH g 0;1 N0 T0 bHP");
		s(70, "카타나 천 개의 칼날|24|0|0 N0 T0 bG oy 0;.12 LD2 cR2 bCR2 oy .6;.2 LD2 cR2 bCR2 oy .5;.34 WD bx .3 by 0 bz .12 bFW oy -4.2;.48 WDD bx .3 by 0 bz -.12 bUE rx -1.9 oy -8.4;.6 WDD bx .35 by -.4 bz .05 bCL oy -12.566;.7 LD cR bHR2 oy -12.566;.8 DR oL2 bMD oy -12.566;.88 DR oL3 bLL2 oy -12.566;1 SR oL2 bLL oy -12.566");
		s(71, "카타나 월하 일섬|26|.1|0 N0 T0 bG;.16 LD cR bHR;.4 LP bk2 bTP2 py 7;.5 SR fd bMD py 0;.57 DR bx .7 by -.6 bz .12 bLL pz 8;.72 DR bx .65 by -.8 bz .15 bLL2 pz 8;1 SR oL2 bLL");
		s(72, "카타나 속성 발도|16|.3|0 N0 T0 bHP;.18 LD2 bx .4 by -.6 bz .05 bHP;.32 LD2 bx .5 by -.7 bz .08 bHP ry -.65;.45 SR bx .2 by .1 bz 0 aFW oCH g 0 pz 4;.57 DR oR2 aRO oBK g 0 pz 5;.75 DR oR2 aUR oBK g 0;1 N0 T0 bHP");
		s(73, "카타나 무쌍 천참|34|.2|0 N0 T0 bHP;.14 KN bx .5 by -.5 bz 0 bHP;.34 KN bx .6 by -.6 bz 0 bHP ry -.6;.46 DR bx .3 by .2 bz 0 aFW oCH g 0 pz 7;.54 DR oR2 aRO oBK g 0 pz 9;.62 LD2 cR2 bHR2;.7 SR oL2 bLL;.76 LDL cL2 bCL2;.84 SL oR2 bRE2;.92 LD2 cR2 bTP2;1 DR oL3 bLL");
		// ---- 권갑
		s(74, "권갑 순보 붕권|14|.6|0 N0 T0 gG;.14 CR cR2 gRC gLB;.26 LD2 cR2 gRC gLB pz 3;.4 DR oL2 gRP gLC pz 10;.6 DR oL3 gRP gLC pz 12;.8 DR oL2 gRP gLC pz 8;1 SR oL gG");
		s(75, "권갑 백열권|34|.9|0 N0 T0 gG;.08 LD cR gRC gLB;.14 SR oL2 gRP gLC;.2 SR oR2 gRC gLP;.26 SR oL2 gRP gLC;.32 SR oR2 gRC gLP;.38 SR oL2 gRP gLC;.44 SR oR2 gRC gLP;.5 SR oL2 gRP gLC;.56 SR oR2 gRC gLP;.62 SR oL2 gRP gLC;.68 SR oR2 gRC gLP;.8 LD2 cR2 gRC gLC;.89 DR fd gRP gLP pz 8;1 SR fd gRP gLP pz 6");
		s(76, "권갑 유성각|30|0|0 N0 T0 gG;.12 CR fd2 gUC gLC;.26 LP bk2 gUP lx -2.6 lz -.3 le -.4 py 8;.42 TK bk aG gUP gLC py 9 ox 0;.52 TK fd gRC gLB ox 3.2;.62 WD fd2 gRP rx -.7 gLB ox 6.283 py 0;.74 KN fd2 gRP rx -.35 gLC ox 6.283;.88 KN fd gRP rx -.4 oBK ox 6.283;1 SR oL gG ox 6.283");
		s(77, "권갑 속성 권|16|.6|0 N0 T0 gG;.16 LD cR gRC gLB;.3 LD2 cR2 gRC gLB;.44 DR oL2 gRP gLC pz 6;.7 DR oL2 gRP gLC pz 6;1 SR oL gG");
		s(78, "권갑 궁극기|34|.2|0 N0 T0 gG;.12 WDD bk gRC gLC;.3 WDD bk2 gRC gLC lz -.8 rz .8;.42 LD2 cR2 gRC gLB;.52 DR oL3 gRP gLC pz 9;.68 DR oL2 gRP gLC pz 9;.8 LP bk gUP gLC py 5;1 SR oL gG py 0");
		// ---- 마총
		s(79, "마총 전술 구르기|18|.3|0 CR fd pH oCH ox 0;.14 CR fd2 rx -.8 ry -.3 rz 0 re -1.4 wx 1.2 lx -.8 ly .3 lz 0 le -1.4 ox .5 py -2;.32 TK bx .95 by 0 bz 0 hx .5 rx -.7 ry -.4 re -1.8 lx -.7 ly .4 le -1.8 ox 2.6 py -4;.52 TK bx .9 by 0 bz 0 hx .4 rx -.7 re -1.8 lx -.7 le -1.8 ox 5.4 py -3;.64 KN T0 hx 0 pB ox 6.283 py 0;.74 KN T0 pBR ox 6.283;.86 KN T0 pB ox 6.283;1 SR T0 pB ox 6.283");
		s(80, "마총 산탄|16|1|0 N0 T0 pB;.1 LD fd bx .25 pB;.2 WDD bk2 pBR rx -1.9 lx -1.8 pz -5;.45 WD bk pBR pz -7;.7 WD T0 pH oWD;1 N0 T0 pA oDN");
		s(81, "마총 포격|38|1|0 N0 T0 pB;.14 WDD bx .2 by -.15 bz 0 pB;.4 WDD bx .24 by -.18 bz 0 pB;.46 WDD bk pB rx -1.62 lx -1.58 pz -2;.7 WDD bx -.08 by -.1 bz .03 pB pz -3;.94 WDD bk pBR pz -4;1 WD T0 pB");
		s(82, "마총 속성탄|16|1|0 N0 T0 pH oDN;.14 LD cR pH oRE;.28 SR oL pA oBK;.36 SR bk pR rx -1.85 oBK pz -2;.6 SR bk pR oBK;1 SR T0 pA oDN");
		s(84, "마총 장전|17|.2|0 SR oL pA oDN;.14 WD bx .16 by -.1 bz 0 rx -1.15 ry -.35 rz 0 re -.9 rt -.7 wx 1.0 lx -.9 ly .5 lz 0 le -1.5;.32 WD bx .22 by -.1 bz 0 hx .25 rx -1.1 ry -.4 re -1.0 rt -.9 wx .9 lx .2 ly .2 lz -.2 le -1.6;.55 WD bx .2 by -.15 bz 0 hx .3 rx -1.1 ry -.4 re -1.0 rt -.9 wx .9 lx -1.15 ly .65 lz 0 le -1.2;.72 WD bx .12 by .1 bz 0 hx .1 rx -1.3 ry -.1 re -.8 rt .4 wx 1.2 lx -1.2 ly .7 le -1.2;.84 SR bx -.05 by -.25 bz 0 hx 0 rx -1.75 ry 0 re -.4 rt .1 wx 1.5 oBK;1 SR oL pA oDN");
		s(85, "마총 슬라이딩|17|1|0 SR fd pA oDN air 1 ox 0 py 0;.16 bx .55 by -.1 bz 0 hx .15 pR rx -1.32 oBK rl -.85 ro .08 rk .15 ll -1.0 lo -.35 lk 1.9 wy -.2 air 1 ox -.7 oz .08 py -6;.75 bx .5 by -.1 bz 0 hx .15 pA rx -1.22 lx .9 ly 0 lz -.6 le -.35 lt 0 rl -.9 ro .08 rk .05 ll -1.05 lo -.35 lk 1.95 wy -.2 air 1 ox -.75 oz .08 py -6.5;1 KN T0 pA oDN air 1 ox 0 oz 0 py -3");
		// ---- 시계바늘 (시간술사)
		s(86, "시간 되감기|16|0|0 N0 T0 aG oG oy 0;.2 CR bk aCR oUP oy 1.2;.45 TK bk rx -1.2 rz .9 ry 0 re -.4 wx .3 lx -1.2 lz -.9 ly 0 le -.4 oy 3.6 py 4;.7 TK bk rx -1.2 rz 1.0 re -.3 wx .3 lx -1.2 lz -1.0 le -.3 oy 6.283 py 4;.85 WD fd aSM oWD oy 6.283 py 0;1 N0 T0 aG oG oy 6.283");
		s(87, "시간 가속|18|0|0 N0 T0 aG oG;.18 CR bx .4 by 0 bz 0 aCR oCH;.4 UP bk2 aUPR oUP py 3;.55 UP bk2 aUPR oUP lz -.7 rt 3.1 py 4;.75 UP bk aUPR oWD rt 6.283 py 2;1 N0 T0 aG oG rt 6.283 py 0");
		s(88, "시간 정지|24|.2|0 N0 T0 aG oG;.16 LD cL2 aLC oCH;.32 LD2 cL2 aLC oCH;.42 DL oR2 rx -1.5 ry .5 rz .3 re -.1 wx 1.2 lx -1.55 ly .1 lz 0 le 0;.75 SL oR rx -1.5 ry .6 rz .3 re -.1 wx 1.2 lx -1.6 ly .1 lz 0 le 0;1 N0 T0 aG oRE");
		s(89, "황금 시계|18|.4|0 N0 T0 aG oG;.2 LD bk aTP oUP;.38 UP bk2 aUPR oUP py 3;.5 SR fd rx -1.7 ry .1 rz 0 re -.1 rt 0 wx 1.3 lx -2.2 lz -.5 le -.2 py 0;.75 SR oL rx -1.6 ry .1 re -.1 wx 1.3 lx -2.0 lz -.7 le -.2;1 N0 T0 aG oG");
		s(90, "크로노스의 종언|186|0|0 N0 T0 aG oG oy 0;.03 CR fd aCR oCH oy .4;.1 WD fd rx -1.2 rz .9 ry .2 re -.05 wx 1.4 oWD oy -6.283 py 0;.14 WD T0 rx -1.2 rz .9 re -.05 wx 1.4 oWD oy -6.283;.2 UP bk aUPR oWD oy -6.283 py 8;.3 UP bk2 rx -2.3 rz .9 ry 0 re -.1 wx .2 lx -2.3 lz -.9 ly 0 le -.1 oy -6.283 py 14;.5 UP bk rx -2.0 rz 1.1 re -.1 wx .2 lx -2.0 lz -1.1 le -.1 oy -6.283 py 16;.58 UP bk rx -2.1 rz .3 re -.1 wx .3 lx -1.6 lz -1.1 le -.1 oy -6.283 py 16;.7 UP bk2 aUPR oUP oy -6.283 py 18;.77 UP bk2 rx -2.9 rz .1 re -.6 wx -.4 lx -2.8 lz -.2 le -.6 oy -6.283 py 19;.8 WD fd2 aSM oWD oy -6.283 py 3;.84 WDD fd2 aSM oDN wx .9 oy -6.283 py 0;.94 WDD fd aSM oDN wx .8 oy -6.283;1 N0 T0 aG oG oy -6.283");
		s(91, "과거의 나|18|0|0 N0 T0 aG oG;.2 CR bx .35 by 0 bz 0 aCR oCH;.45 WD bk2 rx -1.3 rz 1.1 ry 0 re -.1 wx .3 lx -1.3 lz -1.1 ly 0 le -.1 py 3;.75 WD bk rx -1.2 rz 1.0 re -.1 wx .3 lx -1.2 lz -1.0 le -.1 py 1;1 N0 T0 aG oG py 0");
		// ---- 용아검 (용제)
		s(92, "비룡 강하|34|0|0 N0 T0 aG oG;.1 CR fd aCR oCH py -3;.2 TK bk2 aUPR oWD lx -.6 lz -1.5 py 3;.4 LP bk rx -2.4 rz 1.0 re -.1 wx .3 lx -.6 lz -1.7 le -.1 py 4;.55 TK fd2 aSM oWD lx .6 lz -1.0;.82 TK fd2 aSM oBK;.9 WDD fd2 aSM oWD py -2;1 WD T0 aG oG py 0");
		s(93, "용혈 각성|30|0|0 N0 T0 aG oG;.18 CR fd2 aCR oCH py -3;.36 CR fd2 aCR oCH py -4 hx .4;.48 WDD bk2 rx -.6 rz 1.35 ry .3 re -.5 wx .6 lx -.6 lz -1.35 ly -.3 le -.5 py 2 hx -.5;.8 WDD bk2 rx -.5 rz 1.3 ry .3 re -.6 wx .6 lx -.5 lz -1.3 ly -.3 le -.6 hx -.45;1 N0 T0 aG oG py 0");
		s(94, "용아 폭풍|44|0|0 N0 T0 aG oG;.1 LD bk aTP oUP py 2;.16 WDD fd2 aSM oWD py -3;.5 KN fd aSM oDN;.8 KN fd aSM oWD;.9 UP bk2 aUPR oUP py 2;.96 WD oL aLL oBK;1 N0 T0 aG oG");
		s(95, "용의 숨결|36|.3|0 N0 T0 aG oG;.12 WD bk2 aCR oCH hx -.4;.2 WDD bx .35 by .1 bz 0 hx -.1 rx .5 rz .5 re -.6 wx .8 lx .5 lz -.6 le -.6;.85 WDD bx .42 by -.1 bz 0 hx -.15 rx .5 rz .55 re -.6 wx .8 lx .5 lz -.65 le -.6;1 N0 T0 aG oG");
		s(96, "용제 강림|132|0|0 N0 T0 aG oG;.05 UP bk2 aUPR oUP py 4;.1 KN fd2 aSM oWD;.2 KN fd aSM oDN hx .2;.3 WD bk aUPR oWD;.45 WD bk2 rx -2.7 rz .5 ry 0 re -.1 wx .4 lx -2.7 lz -.5 le -.1 hx -.4;.76 WD bk2 rx -2.8 rz .35 re -.1 wx .4 lx -2.8 lz -.35 le -.1 hx -.45;.8 UP bk2 aUPR oUP py 4;.87 WDD fd2 aSM oBK py -2;.95 WDD fd aSM oWD;1 N0 T0 aG oG py 0");
		s(97, "용의 부름|24|0|0 N0 T0 aG oG;.2 CR fd aCR oCH;.42 WD bk2 aUPR oWD py 2;.7 WD bk aUPR oUP py 1;1 N0 T0 aG oG py 0");
		// ---- 테서랙트 (공간술사)
		s(98, "점멸|14|0|0 LD fd aCR oCH py -2 pz 3;.25 SR fd2 aFW oBK pz 5 py 0;.55 WDD fd aRO oWD pz 3 py -2;1 N0 T0 aG oG pz 0 py 0");
		s(99, "거울 차원|26|0|0 N0 T0 aG oG oy 0;.18 CR fd aCR oCH oy .6;.42 UP bk2 aUPR oWD oy -3.1 py 4;.62 UP bk rx -1.5 rz 1.3 re -.1 wx .5 lx -1.5 lz -1.3 le -.1 oy -6.283 py 5;.82 WD bk rx -1.4 rz 1.2 re -.1 wx .5 lx -1.4 lz -1.2 le -.1 oy -6.283 py 2;1 N0 T0 aG oG oy -6.283 py 0");
		s(100, "특이점|40|0|0 N0 T0 aG oG;.12 LD bk rx -2.6 rz .4 re -.8 wx .2 lx -2.4 lz -.4 le -.8;.24 SR fd rx -1.6 ry -.1 re -.1 wx 1.3 lx -1.6 ly .1 lz 0 le -.1;.7 WD fd rx -1.5 ry -.5 re -.9 wx 1.1 lx -1.5 ly .6 lz 0 le -.9;.86 WD fd2 rx -1.4 ry -.8 re -1.5 wx .9 lx -1.4 ly .9 lz 0 le -1.5;.93 WD bk2 rx -1.5 rz 1.3 ry .2 re -.1 wx .8 lx -1.5 lz -1.3 ly -.2 le -.1;1 N0 T0 aG oG");
		s(101, "공간 붕괴|28|.8|0 N0 T0 aG oG;.14 WD bk rx -1.6 rz .9 ry .2 re -.2 wx .8 lx -1.6 lz -.9 ly -.2 le -.2;.32 WD T0 rx -1.55 rz .8 ry .1 re -.2 wx .8 lx -1.55 lz -.8 ly -.1 le -.2;.7 WDD fd rx -1.5 ry -.5 rz -.1 re -.7 wx 1.1 lx -1.5 ly .6 lz .1 le -.8;.8 WDD fd2 rx -1.35 ry -.8 rz -.2 re -1.5 wx .9 lx -1.35 ly .9 lz .2 le -1.6;1 N0 T0 aG oG");
		s(102, "차원 붕괴|128|0|0 N0 T0 aG oG;.05 CR fd2 aCR oCH py -3;.12 UP bk2 aUPR oUP py 5;.2 UP bk rx -2.4 rz .8 re -.1 wx .3 lx -2.4 lz -.8 le -.1 py 9;.72 UP bk rx -2.2 rz 1.0 re -.1 wx .3 lx -2.2 lz -1.0 le -.1 py 11;.78 UP fd rx -1.6 ry -.4 rz 0 re -.6 wx 1.0 lx -1.6 ly .5 lz 0 le -.6 py 10;.86 CR fd2 rx -1.35 ry -.8 rz -.2 re -1.6 wx .8 lx -1.35 ly .9 lz .2 le -1.7 py 9;.885 WD bk2 rx -1.5 rz 1.4 ry .2 re -.05 wx .8 lx -1.5 lz -1.4 ly -.2 le -.05 py 9;.95 WD bk rx -1.2 rz 1.2 re -.1 wx .7 lx -1.2 lz -1.2 le -.1 py 3;1 N0 T0 aG oG py 0");
		s(103, "차원의 문|24|0|0 N0 T0 aG oG;.2 LD cL aCL oCH;.42 SR bk rx -2.2 ry .3 rz .8 re -.1 wx .7 oWD py 2;.75 SR bk rx -2.1 ry .3 rz .9 re -.1 wx .7 oWD py 1;1 N0 T0 aG oG py 0");
		// ---- 시공의 열쇠 (시공술사)
		s(104, "시공 도약|16|0|0 LD fd aCR oCH py -2 pz 3;.22 SR fd2 aLL2 oBK pz 6 py 0;.55 WDD fd aLL oWD pz 3 py -2;1 N0 T0 aG oG pz 0 py 0");
		s(105, "정지된 차원|30|0|0 N0 T0 aG oG;.18 CR fd2 aCR oCH py -2;.36 UP bk2 aUPR oUP py 5;.5 WD fd aSM oWD py 0;.78 WDD fd2 aSM oWD;1 N0 T0 aG oG");
		s(106, "영겁의 특이점|42|0|0 N0 T0 aG oG;.12 LD bk rx -2.6 rz .4 re -.8 wx .2 lx -2.4 lz -.4 le -.8;.24 SR fd rx -1.6 ry -.1 re -.1 wx 1.3 lx -1.6 ly .1 lz 0 le -.1;.7 WD fd rx -1.5 ry -.5 re -.9 wx 1.1 lx -1.5 ly .6 lz 0 le -.9;.86 WD fd2 rx -1.4 ry -.8 re -1.5 wx .9 lx -1.4 ly .9 lz 0 le -1.5;.93 WD bk2 rx -1.5 rz 1.3 ry .2 re -.1 wx .8 lx -1.5 lz -1.3 ly -.2 le -.1;1 N0 T0 aG oG");
		s(107, "평행세계의 나|24|0|0 N0 T0 aG oG oy 0;.2 CR fd aCR oCH oy .5;.45 UP bk2 rx -1.5 rz 1.3 re -.1 wx .6 lx -1.5 lz -1.3 le -.1 oy -3.1 py 4;.8 WD bk rx -1.4 rz 1.2 re -.1 wx .6 lx -1.4 lz -1.2 le -.1 oy -6.283 py 1;1 N0 T0 aG oG oy -6.283 py 0");
		s(108, "천 개의 시곗바늘|62|0|0 N0 T0 aG oG;.08 LD cL aCL oCH;.18 UP bk2 aUPR oUP py 3;.3 SR fd rx -1.6 ry -.1 re -.1 wx 1.3 oWD py 0;.72 SR fd rx -1.55 ry -.2 re -.1 wx 1.3 oWD;.82 UP bk2 aUPR oUP py 5;.9 WDD fd2 aSM oBK py 0;1 N0 T0 aG oG");
		s(109, "시공 파열|28|.8|0 N0 T0 aG oG;.16 SR fd rx -1.55 ry -.1 re -.1 wx 1.2 oCH;.3 SR fd rx -1.55 ry -.1 rt 1.2 re -.1 wx 1.2 oCH;.6 SR fd rx -1.5 ry -.2 rt 1.6 re -.2 wx 1.2 oWD;.76 WDD bk2 rx -1.5 rz 1.2 ry .2 re -.1 wx .9 oWD;1 N0 T0 aG oG");
		s(110, "영원의 종언|200|0|0 N0 T0 aG oG;.04 CR fd2 aCR oCH py -3;.09 UP bk2 aUPR oUP py 6;.16 UP bk rx -2.5 rz .8 re -.1 wx .3 lx -2.5 lz -.8 le -.1 py 10;.56 UP bk rx -2.2 rz 1.05 re -.1 wx .3 lx -2.2 lz -1.05 le -.1 py 13;.62 UP fd rx -1.6 ry -.1 re -.1 wx 1.25 lx -1.6 ly .5 lz 0 le -.6 py 13;.7 UP fd rx -1.6 ry -.1 rt 1.5 re -.1 wx 1.25 lx -1.6 ly .5 lz 0 le -.6 py 13;.735 WD bk2 rx -1.5 rz 1.4 ry .2 re -.05 wx .8 lx -1.5 lz -1.4 ly -.2 le -.05 py 12;.9 WD bk rx -1.2 rz 1.2 re -.1 wx .7 lx -1.2 lz -1.2 le -.1 py 3;1 N0 T0 aG oG py 0");
		s(111, "화룡 질주|24|0|0 N0 T0 aG oG;.14 LD cR2 aHR2 oCH;.3 SR oL fd2 aFW oWD pz 3;.62 SR fd2 aFW oWD pz 2;1 N0 T0 aG oG pz 0");
		s(112, "역린|40|0|0 N0 T0 aG oG;.12 CR fd2 aCR oCH py -3 hx .3;.74 CR fd2 aCR oCH py -3 hx .35;.82 WDD bk2 rx -.6 rz 1.35 ry .3 re -.4 wx .6 lx -.6 lz -1.35 ly -.3 le -.4 py 2 hx -.4;.93 WDD bk rx -.5 rz 1.2 re -.5 wx .6 lx -.5 lz -1.2 le -.5;1 N0 T0 aG oG py 0");
		s(83, "마총 궁극기|36|1|0 N0 T0 pH oDN;.16 WD T0 pH rt 3.1 oCH;.3 WD T0 pH rt 6.283 oCH;.42 WDD fd bx .2 pB rt 6.283;.7 WDD bx .2 by -.15 bz 0 pB rt 6.283;.84 WDD bk pBR rt 6.283 pz -3;1 WD T0 pB rt 6.283");
	}

	private static final Map<String, Motion.Move> SWING = new HashMap<>();
	private static final Map<Integer, Motion.Move> SKILL = new HashMap<>();
	static {
		Map<String, Map<Integer, Float>> poses = new HashMap<>();
		for (String p : POSES) {
			int i = p.indexOf(':');
			Map<Integer, Float> m = new LinkedHashMap<>();
			String[] w = p.substring(i + 1).trim().split("\\s+");
			for (int k = 0; k + 1 < w.length; k += 2) m.put(java.util.Arrays.asList(Motion.CH).indexOf(w[k]), Float.parseFloat(w[k + 1]));
			if (m.containsKey(-1)) throw new IllegalArgumentException("자세 " + p);
			poses.put(p.substring(0, i), m);
		}
		for (String sp : SWINGS) { Motion.Move m = Motion.parse(sp, poses); SWING.put(m.name, m); }
		for (var e : SKILLS.entrySet()) SKILL.put(e.getKey(), Motion.parse(e.getValue(), poses));
	}

	static Motion.Move skill(int id) { return SKILL.get(id); }

	static Motion.Move swing(WeaponType t, int step) {
		if (step == 4) {   // 우클릭 특수 동작
			int id = switch (t) { case SWORD -> 28; case GREATSWORD -> 29; case HAMMER -> 31; case SCYTHE -> 34; case BOOK -> 33; case STAFF -> 30; case SPEAR -> 67; case KATANA -> 72; case GAUNTLET -> 77; case GUN -> 82; case CLOCK -> 89; case FANG -> 95; case TESSERACT -> 101; case KEY -> 109; case DAGGER -> 27; case BOW -> 35; case SHIELD -> 32; };
			return SKILL.get(id);
		}
		Motion.Move m = SWING.get(t.name() + step);
		if (m == null) m = SWING.get(t.name() + "3");
		return m != null ? m : SWING.get(t.name() + "1");
	}

	static Motion.Move byName(String n) { return n.matches("\\d+") ? SKILL.get(Integer.parseInt(n)) : SWING.get(n); }
	static java.util.Set<String> names() { var s = new java.util.TreeSet<>(SWING.keySet()); for (int i : SKILL.keySet()) s.add(String.valueOf(i)); return s; }
}
