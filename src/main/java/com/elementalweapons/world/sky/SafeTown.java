package com.elementalweapons.world.sky;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** 몬스터가 들어오지 못하는 곳: 천공성, 지역 마을 일곱 곳, 크로노스 시내, 테마 마을 셋, 용의 무덤 야영지, 토포스 전망대. (땅속 광산과 기관실은 제외) */
public final class SafeTown {
	private SafeTown() {}

	/** 마을 안이면 {중심 x, 중심 z, 반지름}, 아니면 null */
	public static double[] at(double x, double y, double z) {
		if (x > 20000) return null;   // 봉인된 전투의 방
		if (x * x + z * z < 150 * 150) return y > 100 ? new double[]{0, 0, 150} : null;
		if (Topos.camp(x, z)) return y > Topos.Y - 14 ? Topos.CAMP : null;
		if (DragonGrave.camp(x, z)) return y > DragonGrave.Y - 14 ? DragonGrave.CAMP : null;
		double q = Math.hypot(x - Chronos.CX, z - Chronos.CZ);
		if (q < 600) {
			if (q < 121) return y > Chronos.Y - 20 ? new double[]{Chronos.CX, Chronos.CZ, 121} : null;
			for (int[] a : ThemeIsle.AT) if (Math.hypot(x - Chronos.CX - a[0], z - Chronos.CZ - a[2]) < 67 && y > Chronos.Y + a[1] - 12) return new double[]{Chronos.CX + a[0], Chronos.CZ + a[2], 67};
			return null;
		}
		for (int k = 0; k < 7; k++) { int[] v = Outposts.village(k); if (v != null && Math.hypot(x - v[0], z - v[2]) < TownModel.RI + 2 && y > v[1] - 8) return new double[]{v[0], v[2], TownModel.RI + 2}; }
		return null;
	}
	public static boolean in(double x, double y, double z) { return at(x, y, z) != null; }
	public static boolean in(Entity e) { return e.level() instanceof ServerLevel l && l == l.getServer().overworld() && ModSky.active(l) && in(e.getX(), e.getY(), e.getZ()); }

	/** 마을에 들어온 몬스터: 가장자리면 밖으로 밀어내고, 깊숙이 들어왔으면 사라짐 */
	public static void repel(net.minecraft.world.entity.Mob m) {
		if (!in(m)) return;
		double[] t = at(m.getX(), m.getY(), m.getZ()); Vec3 out = new Vec3(m.getX() - t[0], 0, m.getZ() - t[1]); double q = out.length();
		m.setTarget(null); m.getNavigation().stop();
		if (q < t[2] - 6) {
			com.elementalweapons.spell.Fx.burst((ServerLevel) m.level(), com.elementalweapons.spell.Fx.dust(0xBFEFFF, 1.4F), m.position().add(0, 1, 0), 18, .5, .05);
			m.discard(); return;
		}
		out = out.scale(1 / q); m.setDeltaMovement(out.x * .55, Math.max(.2, m.getDeltaMovement().y), out.z * .55); m.needsSync = true;
	}
}
