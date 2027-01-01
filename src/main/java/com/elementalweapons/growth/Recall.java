package com.elementalweapons.growth;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.spell.Fx;
import com.elementalweapons.chronos.HeartDefense;
import com.elementalweapons.trial.TrialTower;
import com.elementalweapons.world.sky.Aeon;
import com.elementalweapons.world.sky.BossGate;
import com.elementalweapons.world.sky.BossRooms;
import com.elementalweapons.world.sky.Capital;
import com.elementalweapons.world.sky.Chronos;
import com.elementalweapons.world.sky.CrystalMine;
import com.elementalweapons.world.sky.DragonGrave;
import com.elementalweapons.world.sky.Outposts;
import com.elementalweapons.world.sky.SkyLayout;
import com.elementalweapons.world.sky.Topos;

/**
 * B키 이동 (1초 뒤)
 *  천공성 밖: 지금 있는 맵의 시작 점으로. 이미 시작 점이면 천공성으로
 *  천공성 안: 1층 승강기 앞으로
 *  메뉴의 '천공성으로 귀환'은 어디서든 바로 천공성
 */
public final class Recall {
	private Recall() {}

	private static final class Wait { int left = 20; final boolean home; Wait(boolean home) { this.home = home; } }
	private static final Map<UUID, Wait> PENDING = new HashMap<>();
	/** 맵의 시작 점 */
	public record Spot(String name, Vec3 at, float yaw) {}
	private static final double NEAR = 6;

	/** 지금 있는 맵의 시작 점 (천공성이면 null) */
	public static Spot start(ServerPlayer p) {
		double x = p.getX(), z = p.getZ();
		int room = BossGate.roomAt(p.position());
		if (room >= 0) return BossGate.fighting(room) ? new Spot(BossRooms.NAMES[room], Vec3.atBottomCenterOf(BossRooms.entrance(room)), 180) : null;   // 이긴 뒤엔 천공성으로
		if (Chronos.inside(x, z) || TrialTower.inRoom(p) || HeartDefense.inRoom(p)) return new Spot("크로노스", Chronos.ARRIVE, 180);
		if (DragonGrave.inside(x, z)) return new Spot("용의 무덤", DragonGrave.ARRIVE, 180);
		if (Topos.inside(x, z)) return new Spot("토포스", Topos.ARRIVE, 180);
		if (Aeon.inside(x, z)) return new Spot("에온", Aeon.ARRIVE, 180);
		if (CrystalMine.inside((ServerLevel) p.level(), p.position())) return new Spot("원소 결정 광산", CrystalMine.ARRIVE, 180);
		int rg = Math.hypot(x, z) > 6000 ? -1 : SkyLayout.regionAt(x, z);
		return rg < 0 ? null : Outposts.start(rg);
	}

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (Iterator<Map.Entry<UUID, Wait>> it = PENDING.entrySet().iterator(); it.hasNext(); ) {
				var e = it.next();
				ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
				if (p == null || !p.isAlive()) { it.remove(); continue; }
				Wait w = e.getValue(); int left = --w.left;
				if (left > 0) {
					if (left % 4 == 0) Fx.burst((ServerLevel) p.level(), Fx.dust(0x9FE8FF, 1.2F), p.position().add(0, 1, 0), 8, 0.5, 0.05);
					continue;
				}
				it.remove();
				go(p, w.home);
			}
		});
	}

	/** 이번에 갈 곳 (null 이면 천공성) */
	private static Spot target(ServerPlayer p, boolean home) {
		if (home || p.level() != p.level().getServer().overworld()) return null;
		Spot s = start(p);
		return s == null || s.at.distanceTo(p.position()) < NEAR ? null : s;
	}

	public static void request(ServerPlayer p, boolean home) {
		if (PENDING.containsKey(p.getUUID()) || !p.isAlive()) return;
		PENDING.put(p.getUUID(), new Wait(home));
		Spot s = target(p, home);
		p.sendOverlayMessage(Component.literal(s != null ? "✦ 1초 뒤 " + s.name + "의 시작 점으로 갑니다 (거기서 한 번 더 누르면 천공성)" : "✦ 1초 뒤 천공성 1층 승강기 앞으로 귀환합니다").withStyle(ChatFormatting.AQUA));
		Fx.sound((ServerLevel) p.level(), p.position(), SoundEvents.BEACON_ACTIVATE, 0.8F, 1.6F);
	}

	private static void go(ServerPlayer p, boolean toCitadel) {
		ServerLevel home = p.level().getServer().overworld();
		Spot s = target(p, toCitadel);
		if (p.isPassenger()) p.stopRiding();
		if (s != null) {
			home.getChunkAt(net.minecraft.core.BlockPos.containing(s.at));
			p.teleportTo(s.at.x, s.at.y, s.at.z);
			p.setYRot(s.yaw); p.setYHeadRot(s.yaw); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance();
			p.connection.teleport(s.at.x, s.at.y, s.at.z, s.yaw, 0);
			Fx.sound(home, s.at, SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.2F);
			Fx.burst(home, Fx.dust(0x9FE8FF, 1.4F), s.at.add(0, 1, 0), 30, 0.6, 0.08);
			return;
		}
		double x = 0.5, y = Capital.FY[0] + 1, z = Capital.SHAFT_R + 3.5;   // 승강기 빛 기둥 바로 남쪽, 기둥을 바라봄
		if (p.level() != home) { p.sendOverlayMessage(Component.literal("이곳에서는 귀환할 수 없습니다").withStyle(ChatFormatting.RED)); return; }
		p.teleportTo(x, y, z);
		p.setYRot(180F); p.setYHeadRot(180F);
		p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance();
		Fx.sound(home, p.position(), SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.2F);
		Fx.burst(home, Fx.dust(0x9FE8FF, 1.4F), p.position().add(0, 1, 0), 30, 0.6, 0.08);
	}
}
