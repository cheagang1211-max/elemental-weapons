package com.elementalweapons.client.ui;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import com.elementalweapons.client.growth.GrowthClient;
import com.elementalweapons.client.skill.SkillClient;
import com.elementalweapons.growth.Jobs;
import com.elementalweapons.item.Element;
import com.elementalweapons.world.sky.PlaceNames;

/** 모험 안내: 조작법 · 성장 순서 · 지역 · 도전 */
class GuideScreen extends SubScreen {
	private static final String[] TABS = {"조작법", "성장 순서", "지역", "도전", "크로노스", "레전더리"};
	private static int tab;

	GuideScreen(Screen back) { super("모험 안내", back); }

	private static String key(KeyMapping k) { return k.getTranslatedKeyMessage().getString(); }

	@Override
	void build() {
		int bw = (w - 20 - 15) / 6;
		for (int i = 0; i < 6; i++) { int k = i; addRenderableWidget(new GameButton(left + 10 + i * (bw + 3), top + 28, bw, 17, TABS[i], () -> { tab = k; rebuildWidgets(); }).accent(accent).on(i == tab)); }
	}

	private String[][] rows() {
		var o = minecraft.options;
		return switch (tab) {
			case 0 -> new String[][]{
					{key(o.keyAttack), "기본 공격. 이어서 누르면 동작이 바뀌고 마지막 한 방이 가장 강해요"},
					{key(o.keyUse), "무기의 특수 기술"},
					{key(o.keyShift) + " + " + key(o.keyUse), "속성마다 다른 대형 기술 (30초마다)"},
					{"달리다가 " + key(o.keyShift), "총사만: 낮게 미끄러지는 슬라이딩. 미끄러지면서도 쏠 수 있어요"},
					{key(SkillClient.KEYS[0]) + " · " + key(SkillClient.KEYS[1]) + " · " + key(SkillClient.KEYS[2]), "직업 스킬 셋. 뒤의 둘은 10레벨 전직 뒤에 열려요"},
					{key(SkillClient.KEYS[3]), "2차 전직 뒤에 쓰는 전직 기술"},
					{key(SkillClient.KEYS[4]) + " · " + key(SkillClient.KEYS[5]), "레전더리 직업의 추가 기술. 용제는 둘 다, 시공술사는 앞의 것을 써요"},
					{key(GrowthClient.OPEN_KEY), "성장 창: 능력치, 핵 강화, 초월"},
					{key(GrowthClient.QUEST_KEY), "오늘의 의뢰"},
					{key(GrowthClient.HOME_KEY), "지금 있는 맵의 시작 점으로. 거기서 한 번 더 누르면 천공성으로 가요"}};
			case 1 -> new String[][]{
					{"처음", "나무 무기로 싸우며 경험치를 모아요. 10레벨까지는 모든 무기를 써 볼 수 있어요"},
					{"10레벨", "직업과 속성을 골라 1차 전직. 속성 무기를 받아요"},
					{Jobs.LV2 + "레벨", "천공성 1층 훈련장의 전직 교관에게 2차 전직 시련을 받아요"},
					{Jobs.LV3 + "레벨", "마지막 3차 전직 시련"},
					{"장비", "에테르 → 오리하르콘 순서로 도구와 갑옷을 만들어요"},
					{"강화", "대장장이 작업대에서 강화석과 내 속성 결정으로. 최고 +30까지 올릴 수 있어요"},
					{"보스", "보스를 쓰러뜨려 얻은 핵으로 능력을 더 키워요"}};
			case 2 -> {
				String[][] r = new String[11][];
				Element[] e = {Element.GRASS, Element.WATER, Element.ELECTRIC, Element.WIND, Element.FIRE, Element.LIGHT, Element.DARK};
				for (int i = 0; i < 7; i++) r[i] = new String[]{PlaceNames.REGION[i], e[i].koName + " 속성의 땅. 마을 '" + PlaceNames.TOWN[i] + "'에 광산과 특산품이 있어요"};
				r[7] = new String[]{"크로노스", "하늘 끝의 시계 도시. 천공성 7층 동쪽 '시간의 문'으로 가요"};
				r[8] = new String[]{"용의 무덤", "용왕의 뼈가 누운 잿빛 섬. 천공성 7층 서쪽 '용의 문'으로 가요"};
				r[9] = new String[]{"토포스", "공간이 부서진 하늘. 천공성 7층 '공간의 문'으로 가요"};
				r[10] = new String[]{"에온", "시간과 공간이 맞닿은 섬. 전직 교관의 '시공술사 전직'에서만 갈 수 있어요"};
				yield r;
			}
			case 5 -> new String[][]{
					{"레전더리 직업", "속성에 매이지 않는 직업. 한 번 열면 계정의 모든 캐릭터가 고를 수 있어요"},
					{"남다른 능력치", com.elementalweapons.growth.Legend.STATS},
					{"시간술사", "크로노스 광장의 '멈춘 시계'를 되살리면 열려요. 강화 재료는 시간의 파편"},
					{"패시브 「멈춘 심장」", com.elementalweapons.growth.Legend.passiveText(com.elementalweapons.item.PlayerClass.CHRONOMANCER)},
					{"용제", "용의 무덤의 수호룡을 쓰러뜨리면 열려요. 강화 재료는 용의 비늘"},
					{"패시브 「용혈」", com.elementalweapons.growth.Legend.passiveText(com.elementalweapons.item.PlayerClass.DRAGONLORD)},
					{"공간술사", "토포스의 파수자 테세온을 쓰러뜨리면 열려요. 강화 재료는 공간의 조각"},
					{"패시브 「굴절」", com.elementalweapons.growth.Legend.passiveText(com.elementalweapons.item.PlayerClass.SPATIALIST)},
					{"시공술사", "시간술사와 공간술사 캐릭터를 하나로 합친 직업. 두 캐릭터를 키운 뒤 전직 교관을 찾아가세요"},
					{"합치면", "레벨은 더하고(200을 넘으면 초월로) 능력치는 처음부터. 두 계수를 모두 받아요. 되돌릴 수 없어요"},
					{"패시브 「" + com.elementalweapons.growth.Legend.passive(com.elementalweapons.item.PlayerClass.AEONIST) + "」", com.elementalweapons.growth.Legend.passiveText(com.elementalweapons.item.PlayerClass.AEONIST)},
					{"에온의 시험", "두 그림자를 12초 안에 함께 쓰러뜨리기. 시공술사의 2차·3차 전직도 여기서 해요"},
					{"용왕의 제단", "용의 무덤 갈비뼈 안. 원석과 몬스터에게서 얻은 용의 비늘 12개를 바치면 수호룡이 깨어나요"},
					{"공간의 제단", "토포스 한가운데. 원석과 몬스터에게서 얻은 공간의 조각 12개를 바치면 파수자가 깨어나요"}};
			case 4 -> new String[][]{
					{"테마 마을 셋", "광장 발판이나 성문 밖 다리로. 쉼터에서 10분 동안 힘을 얻어요"},
					{"안전한 마을", "몬스터는 마을 안에 나타나지도, 들어오지도 못해요"},
					{"종이 부르는 일", "게임 시각 0·6·12·18시, 들판에 균열·황금 태엽병·별똥별·거신이 나타나요"},
					{"태엽 심장 지키기", "지하 기관실. 열 물결을 막으며 물결마다 카드로 강해져요"},
					{"시간 경주", "광장 남동쪽. 달리기 · 시계탑 오르기 · 용 비행, 메달과 서버 순위"},
					{"별자리 관측대", "북동쪽 천문대. 별자리를 이으면 한 시간 동안 별의 축복"},
					{"시간의 화분", "북서쪽 온실. 게임을 꺼도 자라는 작물 셋"},
					{"태엽 각인대", "남동쪽 공방. 시간의 파편으로 계속 남는 능력을 새겨요"},
					{"열두 시각의 책", "남서쪽 도서관. 도시에 숨은 열두 조각과 크로노스 이야기"},
					{"시련의 탑", "시계탑 1층 제단. 30층까지"},
					{"멈춘 시계", "광장 남서쪽. 시간의 파편 12개로 되살리면 레전더리 직업 '시간술사'가 열려요"}};
			default -> new String[][]{
					{"보스", "소환석을 만들어 천공성의 보스 관문에서 사용해요. 모두 23종이고, 강한 일행이 갈수록 체력도 늘어나요"},
					{"보스방 다시 입장", "싸우다 나가졌다면 5분 안에 관문 고리로 들어가요. 보스 체력은 그대로예요"},
					{"원소 정수", "보스·수호자·의뢰·탑·균열, 그리고 몬스터와 이 세계의 광석에서도 가끔 나와요"},
					{"시련의 탑", "크로노스 시계탑 안 제단에서 도전하는 30층. 쓰러져도 잃는 것이 없어요"},
					{"오늘의 의뢰", "5레벨부터 날마다 셋. 이어서 하면 7일마다 큰 보상을 줘요"},
					{"원소 광산", "마을마다 하나씩. 그 마을에서만 나는 특산 광물이 있어요"},
					{"회중시계", "시간의 파편으로 만드는 장신구. 5분에 한 번 쓰러져도 다시 일어나요"}};
		};
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		String[][] r = rows();
		int rh = Math.min(22, (h - 60) / r.length), kw = 88;
		for (int i = 0; i < r.length; i++) {
			int y = top + 51 + i * rh;
			g.fill(left + 10, y, left + w - 10, y + rh - 2, i % 2 == 0 ? 0x40384878 : 0x28283050);
			g.fill(left + 10, y, left + 12, y + rh - 2, accent);
			Ui.fit(g, r[i][0], left + 17, y + (rh - 10) / 2F, 0xFFFFE9A8, kw - 6, 0.9F, false);
			Ui.fit(g, r[i][1], left + 17 + kw, y + (rh - 9) / 2F, 0xFFE8E4F8, w - 34 - kw, 0.85F, false);
		}
	}
}
