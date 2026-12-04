package com.elementalweapons.mob;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 몹을 블록에 끼지 않는 자리에 놓기. 원하는 위치에서 가까운 순서로 둘레를 넓혀 가며
 * 몸통(히트박스)이 어떤 블록과도 겹치지 않고, (날지 않는 몹은) 발밑이 단단한 자리를 찾음.
 */
public final class SafeSpawn {
	private SafeSpawn() {}
	private static final int[] DY = {0, 1, -1, 2, -2, 3, -3, 4}, DY_FLY = {0, 1, 2, 3, 4, -1, -2, -3};   // 나는 몹은 위쪽 먼저

	private static boolean flying(Entity e) {
		return e instanceof ElementalMob m && m.def() != null && m.def().kind() == MobDef.Kind.FLYING;
	}

	/** 찾으면 그 자리로 옮기고 true, 못 찾으면 원래 자리 그대로 false */
	public static boolean place(ServerLevel l, Entity e, Vec3 want, int radius) {
		boolean fly = flying(e);
		double ox = e.getX(), oy = e.getY(), oz = e.getZ();
		int by = Mth.floor(want.y);
		for (int d = 0; d <= radius; d++) {
			for (int dx = -d; dx <= d; dx++) for (int dz = -d; dz <= d; dz++) {
				if (Math.max(Math.abs(dx), Math.abs(dz)) != d) continue;
				double x = Mth.floor(want.x) + dx + 0.5, z = Mth.floor(want.z) + dz + 0.5;
				if (d == 0) { x = want.x; z = want.z; }
				for (int dy : fly ? DY_FLY : DY) {
					double y = d == 0 && dy == 0 ? want.y : by + dy;
					e.setPos(x, y, z);
					if (!l.noCollision(e)) continue;
					BlockPos feet = BlockPos.containing(x, y + 0.01, z);
					if (!l.getFluidState(feet).isEmpty()) continue;
					if (!fly) {
						BlockPos below = BlockPos.containing(x, y - 0.5, z);
						if (l.getBlockState(below).getCollisionShape(l, below).isEmpty()) continue;
					}
					return true;
				}
			}
		}
		e.setPos(ox, oy, oz);
		return false;
	}

	/** 지금 블록과 겹쳐 있으면 (끼었으면) true */
	public static boolean stuck(ServerLevel l, Entity e) {
		return !l.noCollision(e);
	}
}
