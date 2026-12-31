package com.elementalweapons.item;

/** 직업: 직업마다 쓸 수 있는 무기가 정해져 있음 */
public enum PlayerClass {
	NONE("없음", "None", "", 0xFFAAAAAA),
	MAGE("마법사", "Mage", "지팡이", 0xFFB0A2FF),
	WARRIOR("전사", "Warrior", "대검", 0xFFFF8A6A),
	KNIGHT("기사", "Knight", "검 + 방패", 0xFF8AD0FF),
	ASSASSIN("암살자", "Assassin", "단검", 0xFF6AFFBA),
	SUPPORT("서포터", "Support", "마법서", 0xFFFFB0E0),
	REAPER("사신", "Reaper", "낫", 0xFFC27AFF),
	RANGER("궁수", "Ranger", "활", 0xFFB6F07A),
	BREAKER("파괴자", "Breaker", "망치", 0xFFFFB347),
	LANCER("기동전사", "Lancer", "창", 0xFF4FE3FF),
	SAMURAI("사무라이", "Samurai", "카타나", 0xFFFF5A6E),
	BRAWLER("격투가", "Brawler", "권갑", 0xFFFF9A3C),
	GUNNER("총사", "Gunner", "마총", 0xFFE8C46A),
	/** 특수 직업: 속성이 없고, 크로노스에서 열어야 고를 수 있음 */
	CHRONOMANCER("시간술사", "Chronomancer", "시계바늘", 0xFF74F2CE),
	/** 레전더리 직업: 속성이 없고, '용의 무덤'에서 열어야 고를 수 있음 */
	DRAGONLORD("용제", "Dragonlord", "용아검", 0xFFFF7A3C),
	/** 레전더리 직업: 속성이 없고, '토포스'에서 열어야 고를 수 있음 */
	SPATIALIST("공간술사", "Spatialist", "테서랙트", 0xFF9A6CFF),
	/** 레전더리 직업: 시간술사와 공간술사를 하나로 합쳐야만 될 수 있음 (growth/Fusion) */
	AEONIST("시공술사", "Aeonist", "시공의 열쇠", 0xFF7FE0E8);

	/** 속성에 매이지 않는 특수 직업인지 */
	public boolean special() { return this == CHRONOMANCER || this == DRAGONLORD || this == SPATIALIST || this == AEONIST; }
	/** 마법형 공격이면서 마법·물리 계수를 모두 받는 직업 (시간술사·공간술사·시공술사) */
	public boolean arcane() { return this == CHRONOMANCER || this == SPATIALIST || this == AEONIST; }
	/** 화면에 보일 속성 이름 (특수 직업은 '시간'·'용'·'공간'·'시공') */
	public static String elementName(int cls, int el) { return of(cls).special() ? of(cls) == DRAGONLORD ? "용" : of(cls) == SPATIALIST ? "공간" : of(cls) == AEONIST ? "시공" : "시간" : el >= 0 && el < Element.values().length ? Element.values()[el].koName : ""; }
	/** 화면에 쓸 속성 색 (속성이 없으면 fallback) */
	public static int elementColor(int cls, int el, int fallback) { return of(cls).special() ? of(cls).color & 0xFFFFFF : el >= 0 && el < Element.values().length ? Element.values()[el].color : fallback; }

	public final String koName, enName, weapons;
	public final int color;

	PlayerClass(String koName, String enName, String weapons, int color) {
		this.koName = koName; this.enName = enName; this.weapons = weapons; this.color = color;
	}

	public static PlayerClass of(int i) {
		PlayerClass[] v = values();
		return i >= 0 && i < v.length ? v[i] : NONE;
	}
}
