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

	/** 대형 기술 도형 연출 (빛기둥·고리·마법진·칼날·나무 등). 모양은 client/fx/SkillVfx */
	public record Vfx(int kind, float ax, float ay, float az, float bx, float by, float bz, float size, int color, int life, int flags, int delay) implements CustomPacketPayload {
		public static final Type<Vfx> TYPE = new Type<>(ElementalWeaponsMod.id("fx_vfx"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Vfx> CODEC = StreamCodec.of((buf, v) -> {
			buf.writeVarInt(v.kind); buf.writeFloat(v.ax); buf.writeFloat(v.ay); buf.writeFloat(v.az);
			buf.writeFloat(v.bx); buf.writeFloat(v.by); buf.writeFloat(v.bz); buf.writeFloat(v.size);
			buf.writeInt(v.color); buf.writeVarInt(v.life); buf.writeVarInt(v.flags); buf.writeVarInt(v.delay);
		}, buf -> new Vfx(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
				buf.readInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 하늘이 밤처럼 어두워짐 (길이 틱) — 엑스칼리버 등 */
	public record Night(int ticks, int tint) implements CustomPacketPayload {
		public static final Type<Night> TYPE = new Type<>(ElementalWeaponsMod.id("fx_night"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Night> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Night::ticks, ByteBufCodecs.INT, Night::tint, Night::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 지팡이 → 바이올린 변신 연출 (엔티티 번호, 길이 틱) */
	public record Violin(int entity, int ticks) implements CustomPacketPayload {
		public static final Type<Violin> TYPE = new Type<>(ElementalWeaponsMod.id("fx_violin"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Violin> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Violin::entity, ByteBufCodecs.VAR_INT, Violin::ticks, Violin::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(Night.TYPE, Night.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Violin.TYPE, Violin.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Shake.TYPE, Shake.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Cine.TYPE, Cine.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Vfx.TYPE, Vfx.CODEC);
	}

	/** 주변 플레이어 모두에게 도형 연출 전송 */
	public static void vfx(ServerLevel l, Vfx v) {
		Vec3 at = new Vec3(v.ax(), v.ay(), v.az());
		for (ServerPlayer p : l.players())
			if (p.position().distanceToSqr(at) < 160 * 160 && ServerPlayNetworking.canSend(p, Vfx.TYPE)) ServerPlayNetworking.send(p, v);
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

	/** 주변(반경 r) 플레이어 화면의 하늘을 잠시 밤처럼 */
	public static void night(ServerLevel l, Vec3 at, double r, int ticks) { night(l, at, r, ticks, 0); }
	/** tint: 하늘에 물들일 색 (0이면 그냥 밤) */
	public static void night(ServerLevel l, Vec3 at, double r, int ticks, int tint) {
		for (ServerPlayer p : l.players())
			if (p.position().distanceToSqr(at) < r * r && ServerPlayNetworking.canSend(p, Night.TYPE)) ServerPlayNetworking.send(p, new Night(ticks, tint));
	}

	/** 주변 플레이어에게: 이 엔티티의 지팡이가 바이올린으로 변함 */
	public static void violin(ServerLevel l, net.minecraft.world.entity.Entity e, int ticks) {
		for (ServerPlayer p : l.players())
			if (p.distanceToSqr(e) < 128 * 128 && ServerPlayNetworking.canSend(p, Violin.TYPE)) ServerPlayNetworking.send(p, new Violin(e.getId(), ticks));
	}

	public static void cine(ServerPlayer p, int ticks, int color) {
		if (ServerPlayNetworking.canSend(p, Cine.TYPE)) ServerPlayNetworking.send(p, new Cine(ticks, color));
	}

}
