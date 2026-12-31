package com.elementalweapons.skill;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Evolution;

/** 스킬·속성 진화 통신 */
public final class SkillNet {
	private SkillNet() {}

	public record Cast(int slot) implements CustomPacketPayload {
		public static final Type<Cast> TYPE = new Type<>(ElementalWeaponsMod.id("skill_cast"));
		public static final StreamCodec<ByteBuf, Cast> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Cast::slot, Cast::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 좌클릭 휘두름 (콤보) */
	public record Swing() implements CustomPacketPayload {
		public static final Type<Swing> TYPE = new Type<>(ElementalWeaponsMod.id("combo_swing"));
		public static final StreamCodec<ByteBuf, Swing> CODEC = StreamCodec.unit(new Swing());
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 장전 중 좌클릭 (박자를 맞추면 완벽 장전) */
	public record QuickLoad() implements CustomPacketPayload {
		public static final Type<QuickLoad> TYPE = new Type<>(ElementalWeaponsMod.id("gun_quickload"));
		public static final StreamCodec<ByteBuf, QuickLoad> CODEC = StreamCodec.unit(new QuickLoad());
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 총사 슬라이딩 시작 */
	public record SlideStart() implements CustomPacketPayload {
		public static final Type<SlideStart> TYPE = new Type<>(ElementalWeaponsMod.id("gun_slide"));
		public static final StreamCodec<ByteBuf, SlideStart> CODEC = StreamCodec.unit(new SlideStart());
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 마총 상태: 무슨 일(kind), 남은 탄, 걸리는 시간, 강화 탄창인지 */
	public record Gun(int kind, int left, int ticks, boolean charged) implements CustomPacketPayload {
		public static final int STATE = 0, FIRE = 1, RELOAD = 2, MISS = 3, PERFECT = 4;
		public static final Type<Gun> TYPE = new Type<>(ElementalWeaponsMod.id("gun_state"));
		public static final StreamCodec<ByteBuf, Gun> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Gun::kind, ByteBufCodecs.VAR_INT, Gun::left, ByteBufCodecs.VAR_INT, Gun::ticks, ByteBufCodecs.BOOL, Gun::charged, Gun::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 시간술사: 지금 몇 시인지 (12 = 정각, 다음 기술 강화) */
	public record Hour(int hour) implements CustomPacketPayload {
		public static final Type<Hour> TYPE = new Type<>(ElementalWeaponsMod.id("chrono_hour"));
		public static final StreamCodec<ByteBuf, Hour> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Hour::hour, Hour::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 시공술사: 영원회귀가 다시 차기까지, 되감기(쓰러질 때)가 다시 차기까지, 공명 겹, 평행세계의 나 남은 시간, 도약 복귀 남은 시간 (틱) */
	public record Aeon(int echo, int heart, int resonance, int selves, int leap) implements CustomPacketPayload {
		public static final Type<Aeon> TYPE = new Type<>(ElementalWeaponsMod.id("aeon_state"));
		public static final StreamCodec<ByteBuf, Aeon> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Aeon::echo, ByteBufCodecs.VAR_INT, Aeon::heart, ByteBufCodecs.VAR_INT, Aeon::resonance, ByteBufCodecs.VAR_INT, Aeon::selves, ByteBufCodecs.VAR_INT, Aeon::leap, Aeon::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 공간술사: 굴절이 다시 차기까지, 거울 차원이 남은 시간 (틱) */
	public record Space(int refract, int mirror) implements CustomPacketPayload {
		public static final Type<Space> TYPE = new Type<>(ElementalWeaponsMod.id("space_state"));
		public static final StreamCodec<ByteBuf, Space> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Space::refract, ByteBufCodecs.VAR_INT, Space::mirror, Space::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** 용제: 끓어오른 피(0~10)와 남은 각성 시간 */
	public record Blood(int stacks, int awake) implements CustomPacketPayload {
		public static final Type<Blood> TYPE = new Type<>(ElementalWeaponsMod.id("dragon_blood"));
		public static final StreamCodec<ByteBuf, Blood> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Blood::stacks, ByteBufCodecs.VAR_INT, Blood::awake, Blood::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public record Cooldown(int slot, int ticks) implements CustomPacketPayload {
		public static final Type<Cooldown> TYPE = new Type<>(ElementalWeaponsMod.id("skill_cooldown"));
		public static final StreamCodec<ByteBuf, Cooldown> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Cooldown::slot, ByteBufCodecs.VAR_INT, Cooldown::ticks, Cooldown::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public record OpenEvolve() implements CustomPacketPayload {
		public static final OpenEvolve INSTANCE = new OpenEvolve();
		public static final Type<OpenEvolve> TYPE = new Type<>(ElementalWeaponsMod.id("open_evolve"));
		public static final StreamCodec<ByteBuf, OpenEvolve> CODEC = StreamCodec.unit(INSTANCE);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public record ChooseElement(int cls, int element) implements CustomPacketPayload {
		public static final Type<ChooseElement> TYPE = new Type<>(ElementalWeaponsMod.id("choose_element"));
		public static final StreamCodec<ByteBuf, ChooseElement> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ChooseElement::cls, ByteBufCodecs.VAR_INT, ChooseElement::element, ChooseElement::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(Cast.TYPE, Cast.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Swing.TYPE, Swing.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(QuickLoad.TYPE, QuickLoad.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SlideStart.TYPE, SlideStart.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Gun.TYPE, Gun.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Cooldown.TYPE, Cooldown.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OpenEvolve.TYPE, OpenEvolve.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ChooseElement.TYPE, ChooseElement.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Cast.TYPE, (p, ctx) -> Skills.cast(ctx.player(), p.slot()));
		ServerPlayNetworking.registerGlobalReceiver(Swing.TYPE, (p, ctx) -> Combo.swing(ctx.player()));
		ServerPlayNetworking.registerGlobalReceiver(QuickLoad.TYPE, (p, ctx) -> GunnerArts.quickLoad(ctx.player()));
		ServerPlayNetworking.registerGlobalReceiver(SlideStart.TYPE, (p, ctx) -> Slide.start(ctx.player()));
		ServerPlayNetworking.registerGlobalReceiver(ChooseElement.TYPE, (p, ctx) -> Evolution.choose(ctx.player(), p.cls(), p.element()));
		DaggerArts.initialize();
		LancerArts.initialize();
		SamuraiArts.initialize();
		BrawlerArts.initialize();
		GunnerArts.initialize();
		PayloadTypeRegistry.clientboundPlay().register(Hour.TYPE, Hour.CODEC);
		ChronoArts.initialize();
		PayloadTypeRegistry.clientboundPlay().register(Blood.TYPE, Blood.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Space.TYPE, Space.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Aeon.TYPE, Aeon.CODEC);
		DragonArts.initialize();
		ServerPlayConnectionEvents.DISCONNECT.register((h, server) -> { Skills.forget(h.getPlayer().getUUID()); Combo.forget(h.getPlayer().getUUID()); BrawlerArts.forget(h.getPlayer().getUUID()); ChronoArts.forget(h.getPlayer().getUUID()); DragonArts.forget(h.getPlayer().getUUID()); SpaceArts.forget(h.getPlayer().getUUID()); AeonArts.forget(h.getPlayer().getUUID()); GunnerArts.forget(h.getPlayer().getUUID()); Slide.forget(h.getPlayer().getUUID()); });
	}

	public static void sendCooldown(ServerPlayer p, int slot, int ticks) {
		if (ServerPlayNetworking.canSend(p, Cooldown.TYPE)) ServerPlayNetworking.send(p, new Cooldown(slot, ticks));
	}

	public static void openEvolve(ServerPlayer p) {
		if (ServerPlayNetworking.canSend(p, OpenEvolve.TYPE)) ServerPlayNetworking.send(p, OpenEvolve.INSTANCE);
	}
}
