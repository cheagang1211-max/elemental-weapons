package com.elementalweapons.spell;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;

/**
 * 연출 신호 (서버 → 클라이언트): 화면 흔들림, 궁극기 영화 연출.
 * 실제 표현은 client/fx/CombatFx.
 */
public final class CombatFxNet {
	private CombatFxNet() {}

	/** 화면 흔들림: 세기(0~1), 길이(틱) */
	public record Shake(float power, int ticks) implements CustomPacketPayload {
		public static final Type<Shake> TYPE = new Type<>(ElementalWeaponsMod.id("fx_shake"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Shake> CODEC = StreamCodec.composite(
				ByteBufCodecs.FLOAT, Shake::power, ByteBufCodecs.VAR_INT, Shake::ticks, Shake::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 궁극기 영화 연출: 길이(틱), 속성 색 */
	public record Cine(int ticks, int color) implements CustomPacketPayload {
		public static final Type<Cine> TYPE = new Type<>(ElementalWeaponsMod.id("fx_cine"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Cine> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Cine::ticks, ByteBufCodecs.INT, Cine::color, Cine::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(Shake.TYPE, Shake.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Cine.TYPE, Cine.CODEC);
	}

	/** 큰 충격 주변 플레이어 화면을 흔듦 (가까울수록 세게) */
	public static void shake(ServerLevel l, Vec3 at, double radius, float power) {
		double reach = radius * 3 + 6;
		for (ServerPlayer p : l.players()) {
			double d = p.position().distanceTo(at);
			if (d > reach) continue;
			float k = (float) (power * (1 - d / reach));
			if (k < 0.05F || !ServerPlayNetworking.canSend(p, Shake.TYPE)) continue;
			ServerPlayNetworking.send(p, new Shake(Math.min(1F, k), 6 + (int) (k * 10)));
		}
	}

	public static void cine(ServerPlayer p, int ticks, int color) {
		if (ServerPlayNetworking.canSend(p, Cine.TYPE)) ServerPlayNetworking.send(p, new Cine(ticks, color));
	}

}
