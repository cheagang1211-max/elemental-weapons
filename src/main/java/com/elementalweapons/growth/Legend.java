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

	public static String passive(PlayerClass c) { return switch (c) { case CHRONOMANCER -> "멈춘 심장"; case DRAGONLORD -> "용혈"; case SPATIALIST -> "굴절"; default -> ""; }; }
	public static String passiveText(PlayerClass c) {
		return switch (c) {
			case CHRONOMANCER -> "쓰러질 피해를 받으면 4초 전의 자리와 체력으로 돌아가요 (2분에 한 번)";
			case DRAGONLORD -> "때리고 맞을수록 강해져요. 한 겹마다 피해 +3%, 받는 피해 -1.5% (최대 열 겹)";
			case SPATIALIST -> "8초마다 한 번, 맞을 공격을 다른 공간으로 흘려 피해 없이 넘기고 때린 적에게 되돌려줘요";
			default -> "";
		};
	}

	public static void initialize() {
		ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, amount) -> !(e instanceof ServerPlayer p) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
				|| ModGrowth.get(p).playerClass() != PlayerClass.CHRONOMANCER || !ChronoArts.heart(p));
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
			if (taken <= 0) return;
			if (e instanceof ServerPlayer p) DragonArts.boil(p, 1);
			if (src.getEntity() instanceof ServerPlayer p && p != e) DragonArts.boil(p, 1);
		});
	}
}
