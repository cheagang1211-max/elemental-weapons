package com.elementalweapons.item;

/** 17가지 무기 종류 */
public enum WeaponType {
	DAGGER("dagger", "단검", "Dagger"),
	SWORD("sword", "검", "Sword"),
	GREATSWORD("greatsword", "대검", "Greatsword"),
	STAFF("staff", "지팡이", "Staff"),
	HAMMER("hammer", "망치", "Hammer"),
	SHIELD("shield", "방패", "Shield"),
	BOOK("book", "마법서", "Grimoire"),
	SCYTHE("scythe", "낫", "Scythe"),
	BOW("bow", "활", "Bow"),
	SPEAR("spear", "창", "Spear"),
	KATANA("katana", "카타나", "Katana"),
	GAUNTLET("gauntlet", "권갑", "Gauntlets"),
	GUN("gun", "마총", "Spellgun"),
	/** 시간술사 전용. 속성 없이 한 자루뿐 (코드에서는 빛 자리를 빌려 씀) */
	CLOCK("clockhand", "시계바늘", "Clock Hand"),
	/** 용제 전용. 속성 없이 한 자루뿐 (빛 자리를 빌려 씀) */
	FANG("fangblade", "용아검", "Dragon Fang"),
	/** 공간술사 전용. 속성 없이 한 자루뿐 (빛 자리를 빌려 씀) */
	TESSERACT("tesseract", "테서랙트", "Tesseract"),
	/** 시공술사 전용. 속성 없이 한 자루뿐 (빛 자리를 빌려 씀) */
	KEY("aeonkey", "시공의 열쇠", "Aeon Key");

	public final String id;
	public final String koName;
	public final String enName;

	/** 이 무기를 쓸 수 있는 직업 */
	public PlayerClass playerClass() {
		return switch (this) {
			case STAFF -> PlayerClass.MAGE;
			case GREATSWORD -> PlayerClass.WARRIOR;
			case HAMMER -> PlayerClass.BREAKER;
			case SWORD, SHIELD -> PlayerClass.KNIGHT;
			case DAGGER -> PlayerClass.ASSASSIN;
			case BOOK -> PlayerClass.SUPPORT;
			case SCYTHE -> PlayerClass.REAPER;
			case BOW -> PlayerClass.RANGER;
			case SPEAR -> PlayerClass.LANCER;
			case KATANA -> PlayerClass.SAMURAI;
			case GAUNTLET -> PlayerClass.BRAWLER;
			case GUN -> PlayerClass.GUNNER;
			case CLOCK -> PlayerClass.CHRONOMANCER;
			case FANG -> PlayerClass.DRAGONLORD;
			case TESSERACT -> PlayerClass.SPATIALIST;
			case KEY -> PlayerClass.AEONIST;
		};
	}

	/** 속성이 없는 무기 (레전더리 직업) */
	public boolean plain() { return this == CLOCK || this == FANG || this == TESSERACT || this == KEY; }
	/** 마법으로 판정되면서 마법·물리 계수를 모두 받는 무기 */
	public boolean arcane() { return playerClass().arcane(); }

	WeaponType(String id, String koName, String enName) {
		this.id = id;
		this.koName = koName;
		this.enName = enName;
	}
}
