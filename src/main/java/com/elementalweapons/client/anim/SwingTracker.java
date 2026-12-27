package com.elementalweapons.client.anim;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.entity.LivingEntity;

/**
 * 엔티티마다 휘두르기가 새로 시작될 때를 잡아 콤보 단계(1→2→3→1)를 셈.
 * 서버 콤보와 같은 규칙: 1.5초 안에 다시 휘두르면 다음 단계.
 */
public final class SwingTracker {
	private SwingTracker() {}

	private static final class S { Object last; long start = -999; int step = 1, idx = 1, n; }
	private static final Map<Integer, S> MAP = new HashMap<>();
	/** 우클릭 특수 동작 예약: 엔티티 id → 받은 시각(ms) */
	private static final Map<Integer, Long> SPECIAL = new HashMap<>();

	public static void markSpecial(int id) { SPECIAL.put(id, System.currentTimeMillis()); }

	private static boolean isSpear(LivingEntity e) {
		var it = e.getMainHandItem().getItem();
		return it instanceof com.elementalweapons.item.ElementalWeaponItem w && w.type() == com.elementalweapons.item.WeaponType.SPEAR
				|| it instanceof com.elementalweapons.item.TrainingWeaponItem t && t.type() == com.elementalweapons.item.WeaponType.SPEAR
				|| com.elementalweapons.skill.BrawlerArts.holds(e);   // 권갑도 4단
	}

	/** 다음 타로 이어지기까지 기다려야 하는 시간 — Combo.swing 과 같은 규칙 */
	private static int gap(LivingEntity e) {
		if (!(e instanceof net.minecraft.world.entity.player.Player p)) return 0;
		var it = p.getMainHandItem().getItem();
		if (!(it instanceof com.elementalweapons.item.ElementalWeaponItem) && !(it instanceof com.elementalweapons.item.TrainingWeaponItem)) return 0;
		if (com.elementalweapons.skill.GunnerArts.holds(p)) return 0;
		return Math.max(3, Math.round(p.getCurrentItemAttackStrengthDelay() * 0.8F));
	}

	/** 지금까지 휘두른 횟수 (새로 휘둘렀는지 알아보는 용도) */
	public static int serial(LivingEntity e) { S s = MAP.get(e.getId()); return s == null ? 0 : s.n; }

	public static int step(LivingEntity e) {
		S s = MAP.computeIfAbsent(e.getId(), k -> new S());
		long now = e.tickCount;
		Object cur = e.isSwinging() ? e.getCurrentSwing() : null;   // 휘두를 때마다 새 기록이 생김
		// 서버가 받아 주지 않는 너무 빠른 연타는 동작도 새로 시작하지 않음 (단계가 어긋나거나 처음 자세만 되풀이되는 것 방지)
		if (cur != null && cur != s.last && !SPECIAL.containsKey(e.getId()) && now - s.start < gap(e)) { s.last = cur; return s.step; }
		if (cur != null && cur != s.last) {
			s.n++;
			Long sp = SPECIAL.remove(e.getId());
			if (sp != null && System.currentTimeMillis() - sp < 600) { s.step = 4; s.start = now - 99; }
			else {
				// 창은 4단 (찌르기 → 퍼올리기 → 돌진 찌르기 → 낙뢰 내리치기=5), 나머지는 3단
				int len = isSpear(e) ? 4 : 3;
				s.idx = now - s.start > 30 || s.step == 4 ? 1 : s.idx % len + 1;
				s.step = s.idx == 4 ? 5 : s.idx; s.start = now;
			}
		}
		s.last = cur;
		if (MAP.size() > 400) MAP.clear();
		return s.step;
	}
}
