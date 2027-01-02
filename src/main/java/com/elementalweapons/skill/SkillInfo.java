package com.elementalweapons.skill;

import com.elementalweapons.item.WeaponType;

/** Z·X·C 스킬 이름과 재사용 대기시간(틱). 서버와 화면(HUD)이 같이 씀 */
public final class SkillInfo {
	private SkillInfo() {}

	public record Info(String name, int cooldown) {}

	/** 나무 무기: Z = 구르기, X·C 는 속성 진화 후 해금 */
	public static final Info[] WOOD = {new Info("구르기", 60), new Info("잠김 (10레벨 진화)", 0), new Info("잠김 (10레벨 진화)", 0)};

	/** 용제의 R·G (4·5번 칸). V(3번)는 전직 기술이라 비워 둠 */
	public static final Info[] DRAGON = {new Info("화룡 질주", 400), new Info("역린", 560)};
	public static Info extra(WeaponType t, int slot) { return t == WeaponType.FANG && slot >= 4 && slot < 4 + DRAGON.length ? DRAGON[slot - 4] : null; }

	public static Info[] of(WeaponType t) {
		return switch (t) {
			case SWORD -> new Info[]{new Info("질풍 찌르기", 100), new Info("십자 베기", 160), new Info("천검 낙하", 600)};
			case GREATSWORD -> new Info[]{new Info("올려베기", 140), new Info("삼단 베기", 200), new Info("검기 방출", 400)};
			case HAMMER -> new Info[]{new Info("지진", 200), new Info("망치 투척", 160), new Info("운석 낙하", 500)};
			case DAGGER -> new Info[]{new Info("그림자 걸음", 100), new Info("칼날 부채", 140), new Info("그림자 환영", 420)};
			case STAFF -> new Info[]{new Info("원소 화살", 80), new Info("순간 이동", 160), new Info("원소 폭풍", 600)};
			case BOOK -> new Info[]{new Info("치유의 빛", 200), new Info("수호의 막", 300), new Info("축복의 장", 700)};
			case SCYTHE -> new Info[]{new Info("망자의 사슬", 160), new Info("망령 질주", 140), new Info("사신의 낫", 600)};
			case BOW -> new Info[]{new Info("후퇴 사격", 120), new Info("폭렬 화살", 260), new Info("공중 난사", 500)};
			case SHIELD -> new Info[]{new Info("방패 돌진", 120), new Info("도발의 함성", 300), new Info("철벽", 600)};
			case SPEAR -> new Info[]{new Info("섬광 돌격", 100), new Info("질풍 연격", 160), new Info("유성 강하", 500)};
			case KATANA -> new Info[]{new Info("섬광 발도", 100), new Info("천 개의 칼날", 200), new Info("월하 일섬", 480)};
			case GAUNTLET -> new Info[]{new Info("순보 붕권", 100), new Info("백열권", 180), new Info("유성각", 480)};
			case GUN -> new Info[]{new Info("전술 구르기", 120), new Info("산탄 폭격", 160), new Info("마탄 포격", 500)};
			case FANG -> new Info[]{new Info("비룡 강하", 200), new Info("용혈 각성", 560), new Info("용아 폭풍", 520)};
			// R·G는 아래 extra에 따로
			case TESSERACT -> new Info[]{new Info("점멸", 130), new Info("거울 차원", 560), new Info("특이점", 520)};
			case KEY -> new Info[]{new Info("시공 도약", 150), new Info("정지된 차원", 560), new Info("영겁의 특이점", 520), new Info("평행세계의 나", 480), new Info("천 개의 시곗바늘", 600)};   // Z·X·C·V·R
			case CLOCK -> new Info[]{new Info("시간 되감기", 240), new Info("시간 가속", 440), new Info("시간 정지", 640)};
		};
	}

	/** 무기 단계(1~4): 레벨 10~29 / 30~59 / 60~99 / 100+ */
	public static int tier(int level) { return level >= 100 ? 4 : level >= 60 ? 3 : level >= 30 ? 2 : 1; }

	public static float tierMult(int tier) { return switch (tier) { case 4 -> 2.0F; case 3 -> 1.55F; case 2 -> 1.25F; default -> 1.0F; }; }
}
