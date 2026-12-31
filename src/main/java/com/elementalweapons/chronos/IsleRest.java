package com.elementalweapons.chronos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.growth.Achieve;
import com.elementalweapons.spell.Fx;
import com.elementalweapons.spell.Vfx;
import com.elementalweapons.world.sky.Chronos;

/** 테마 마을 셋의 쉼터(광장 가운데 우클릭: 체력을 채우고 10분 동안 힘을 얻음)와 마을에 들어설 때 뜨는 이름 */
public final class IsleRest {
	private IsleRest() {}
	public static final String[] NAME = {"✿ 새벽 이슬 샘", "🔥 노을 모닥불", "☾ 달빛 거울"}, SUB = {"우클릭: 회복 · 10분 최대 체력 +8, 재생", "우클릭: 회복 · 10분 공격력 증가", "우클릭: 회복 · 10분 이동 속도, 받는 피해 감소"};
	public static final String[][] SHOP = {{"새벽 꽃집", "해돋이 대장간"}, {"수확 장터", "단풍 대장간"}, {"별빛 상점", "달그림자 대장간"}};
	private static final int[] COLOR = {0xFFB7D0, 0xFFA040, 0xB58CFF};
	private static final Map<UUID, Integer> WHERE = new HashMap<>();
	private static final Map<UUID, Long> NEXT = new HashMap<>();

	static void initialize() {
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			if (!(player instanceof ServerPlayer p) || !Chronos.isles || p.level() != p.level().getServer().overworld() || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
			int i = Chronos.isle(hit.getBlockPos().getX(), hit.getBlockPos().getZ()); if (i < 0) return InteractionResult.PASS;
			BlockPos c = Chronos.onIsle(i, 0, 0, 0), b = hit.getBlockPos();
			if (Math.abs(b.getX() - c.getX()) > 3 || Math.abs(b.getZ() - c.getZ()) > 3 || b.getY() < c.getY() || b.getY() > c.getY() + 7) return InteractionResult.PASS;
			rest(p, i); return InteractionResult.SUCCESS;
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 14 || !Chronos.isles) return;
			for (ServerPlayer p : server.overworld().players()) {
				int i = Chronos.isle(p.getX(), p.getZ());
				if (WHERE.getOrDefault(p.getUUID(), -1) == i) continue;
				WHERE.put(p.getUUID(), i); if (i < 0 || p.isSpectator()) continue;
				String[] n = Chronos.ISLE_KO[i].split(" ");
				p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
				p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(n[0] + " " + n[1]).withStyle(ChatFormatting.GRAY)));
				p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(n[2]).withStyle(s -> s.withColor(COLOR[i]).withBold(true))));
				long seen = TimeLife.get(p, "isles") | 1L << i; TimeLife.set(p, "isles", seen); if (seen == 7) Achieve.grant(p, "time/isles");
			}
		});
	}

	public static void rest(ServerPlayer p, int i) {
		long now = p.level().getGameTime(); if (NEXT.getOrDefault(p.getUUID(), 0L) > now) return; NEXT.put(p.getUUID(), now + 20);
		switch (i) { case 0 -> { give(p, MobEffects.HEALTH_BOOST, 1); give(p, MobEffects.REGENERATION, 0); } case 1 -> give(p, MobEffects.STRENGTH, 0); default -> { give(p, MobEffects.SPEED, 0); give(p, MobEffects.RESISTANCE, 0); } }
		p.setHealth(p.getMaxHealth()); ServerLevel l = (ServerLevel) p.level(); Vec3 c = Vec3.atCenterOf(Chronos.onIsle(i, 0, 1, 0));
		Vfx.circle(l, p.position().add(0, .1, 0), 2.4F, COLOR[i], 40, false); Vfx.ring(l, c, 1, 7, .4F, .8F, COLOR[i], 24, true);
		Fx.burst(l, Fx.dust(COLOR[i], 1.5F), p.position().add(0, 1, 0), 30, .6, .06); Fx.sound(l, c, SoundEvents.BEACON_POWER_SELECT, .8F, 1.4F); Fx.sound(l, c, SoundEvents.AMETHYST_BLOCK_CHIME, 1, .9F + i * .2F);
		TimeLife.say(p, SUB[i].replace("우클릭: 회복 · ", "힘을 얻었습니다: "), ChatFormatting.GOLD);
	}
	private static void give(ServerPlayer p, Holder<MobEffect> e, int lv) { p.addEffect(new MobEffectInstance(e, 12000, lv, true, false, true)); }
}
