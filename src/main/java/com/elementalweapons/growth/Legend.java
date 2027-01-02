package com.elementalweapons.growth;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;

import com.elementalweapons.item.PlayerClass;
import com.elementalweapons.skill.ChronoArts;
import com.elementalweapons.skill.DragonArts;

/**
 * 레전더리 직업(속성에 매이지 않는 직업) 공통: 일반 직업보다 훨씬 높은 능력치와, 저마다 하나씩 있는 패시브 기술.
 *  시간술사 「멈춘 심장」: 쓰러질 피해를 받으면 4초 전으로 돌아감 (2분에 한 번)
 *  용제 「용혈」: 때리고 맞을수록 피가 끓어 강해짐 (최대 열 겹)
 *  공간술사 「굴절」: 8초마다 한 번, 맞을 공격을 다른 공간으로 흘려 되돌려줌
 *  시공술사 「영원회귀」·「시공 공명」 (AeonArts)
 */
public final class Legend {
	private Legend() {}

	/** 기술 피해 · 평타 피해 배율, 추가 체력 · 방어력 · 방어 강도, 받는 피해 배율 */
	public static final float SKILL = 1.9F, TAKEN = 0.6F;
	public static final double ATTACK = 0.7, HEALTH = 40, ARMOR = 10, TOUGHNESS = 8, STEADY = 0.4;
	public static final String STATS = "기술 피해 +90% · 평타 피해 +70% · 최대 체력 +40 · 방어력 +10 · 받는 피해 -40%";

	public static boolean is(Player p) { return p != null && ModGrowth.get(p).playerClass().special(); }

	/** 기술 피해 배율 (Fx.hurt) */
	public static float skill(Player p) { return is(p) ? SKILL * DragonArts.blood(p) : 1F; }
	/** 받는 피해 배율 */
	public static float taken(Player p) { return is(p) ? TAKEN * DragonArts.shell(p) : 1F; }

	// ---------------- 마법형 직업(시간술사·공간술사·시공술사): 마법·물리 계수를 모두 받음 ----------------
	public static boolean arcane(Player p) { return p != null && ModGrowth.get(p).playerClass().arcane(); }
	/** 보스 피해: 물리(힘) 계수와 마법(마력) 계수를 더함 — 둘을 고르게 키우면 한쪽만 받을 때의 두 배 */
	public static double bossGrowth(Growth g) { return g.meleeBossBonus() + g.staffBossBonus(); }
	/** 기술 피해에 더해지는 물리 계수. 보스는 bossGrowth 가 따로 곱해지므로 스탯은 보통 적에게만 */
	public static float physical(Player p, boolean boss) {
		if (!arcane(p)) return 1F; Growth g = ModGrowth.get(p);
		double core = (CoreForge.spellMult(p) + CoreForge.value(p, 1) + CoreForge.value(p, 16)) / CoreForge.spellMult(p);
		return (float) (core * (boss ? 1 : 1 + stats(g)));
	}
	private static double stats(Growth g) { return .005 * (g.str() + g.mag()); }
	/** 평타(공격력)에 더해지는 마법 계수 */
	public static double magical(Player p) { return arcane(p) ? ModGrowth.get(p).mag() * .01 + ModGrowth.paragon(p).arc() * .01 + CoreForge.value(p, 6) + CoreForge.value(p, 20) : 0; }

	public static String passive(PlayerClass c) { return switch (c) { case CHRONOMANCER -> "멈춘 심장"; case DRAGONLORD -> "용혈"; case SPATIALIST -> "굴절"; case AEONIST -> "영원회귀 · 시공 공명"; default -> ""; }; }
	public static String passiveText(PlayerClass c) {
		return switch (c) {
			case CHRONOMANCER -> "쓰러질 피해를 받으면 4초 전의 자리와 체력으로 돌아가요 (2분에 한 번)";
			case DRAGONLORD -> "때리고 맞을수록 강해져요. 한 겹마다 피해 +3%, 받는 피해 -1.5% (최대 열 겹)";
			case SPATIALIST -> "8초마다 한 번, 맞을 공격을 다른 공간으로 흘려 피해 없이 넘기고 때린 적에게 되돌려줘요";
			case AEONIST -> "영원회귀: 7초마다 맞을 공격을 되돌려주고, 쓰러질 피해는 4초 전으로 되감아요(2분). 시공 공명: 서로 다른 기술을 이으면 쌓이고, 네 겹이면 다음 기술이 1.5배 · 대기시간 절반";
			default -> "";
		};
	}

	public static void initialize() {
		ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, amount) -> !(e instanceof ServerPlayer p) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
				|| !(ModGrowth.get(p).playerClass() == PlayerClass.CHRONOMANCER ? ChronoArts.heart(p) : ModGrowth.get(p).playerClass() == PlayerClass.AEONIST && com.elementalweapons.skill.AeonArts.heart(p)));
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
			if (taken <= 0) return;
			if (e instanceof ServerPlayer p) { DragonArts.boil(p, 1); DragonArts.struck(p); }
			if (src.getEntity() instanceof ServerPlayer p && p != e) DragonArts.boil(p, 1);
		});
	}
}
