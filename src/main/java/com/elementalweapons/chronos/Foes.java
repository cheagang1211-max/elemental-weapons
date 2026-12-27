package com.elementalweapons.chronos;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.mob.MobDef;
import com.elementalweapons.mob.ModMobs;
import com.elementalweapons.mob.SafeSpawn;
import com.elementalweapons.spell.Fx;

/** 크로노스 놀이에 나오는 적 만들기 */
final class Foes {
	private Foes() {}
	static Mob make(ServerLevel l, MobDef d, Vec3 at, double hp, double atk, double scale, double spd, String name) {
		if (!(ModMobs.MOBS.get(d.id()).create(l, EntitySpawnReason.MOB_SUMMONED) instanceof Mob m)) return null;
		m.snapTo(at.x, at.y, at.z, l.getRandom().nextFloat() * 360, 0);
		var op = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
		TimeLife.mod(m, Attributes.MAX_HEALTH, "foe_health", hp, op); TimeLife.mod(m, Attributes.ATTACK_DAMAGE, "foe_attack", atk, op); TimeLife.mod(m, Attributes.SCALE, "foe_scale", scale, op); TimeLife.mod(m, Attributes.MOVEMENT_SPEED, "foe_speed", spd, op);
		m.refreshDimensions(); SafeSpawn.place(l, m, at, 6); m.setHealth(m.getMaxHealth()); m.setPersistenceRequired(); m.addTag("ew_time_event");
		if (name != null) { m.setCustomName(Component.literal(name).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)); m.setCustomNameVisible(true); m.setGlowingTag(true); }
		l.addFreshEntity(m);
		Fx.burst(l, Fx.dust(0xFFD37A, 1.4F), m.position().add(0, 1, 0), 16, .5, .05);
		return m;
	}
	static boolean gone(LivingEntity m) { return m.isRemoved() || m.isDeadOrDying(); }
	static MobDef any(ServerLevel l) { return ModMobs.TIME.get(l.getRandom().nextInt(ModMobs.TIME.size())); }
}
