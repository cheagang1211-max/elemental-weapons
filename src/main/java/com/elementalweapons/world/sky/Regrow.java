package com.elementalweapons.world.sky;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.spell.Fx;

/**
 * 섬의 나무·꽃·풀은 베거나 꺾어도 시간이 지나면 다시 자라남.
 *  - 꽃·풀·버섯·묘목: 3분 뒤 그 자리에
 *  - 나무: 통나무를 처음 벨 때 나무 전체(통나무+자연 잎)를 기억해 두었다가 8분 뒤 빈 자리만 되살림 (잎이 시들어 없어진 것도)
 *  - 플레이어가 직접 놓은 블록은 되살아나지 않음 (복사 방지), 농작물도 제외
 *  - 기다리는 목록은 세계에 저장되어 서버를 껐다 켜도 이어짐
 */
public final class Regrow {
	private Regrow() {}

	public static final int PLANT_DELAY = 20 * 60 * 3, TREE_DELAY = 20 * 60 * 8;
	/** 시험용 빨리 감기 */
	public static int SPEED = 1;

	public record Pending(long due, List<Long> pos, List<BlockState> states) {
		static final Codec<Pending> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.LONG.fieldOf("due").forGetter(Pending::due),
				Codec.LONG.listOf().fieldOf("pos").forGetter(Pending::pos),
				BlockState.CODEC.listOf().fieldOf("st").forGetter(Pending::states)).apply(i, Pending::new));
	}

	public static final AttachmentType<List<Pending>> PENDING = AttachmentRegistry.<List<Pending>>builder()
			.persistent(Pending.CODEC.listOf()).buildAndRegister(ElementalWeaponsMod.id("regrow_pending"));
	/** 플레이어가 놓은 자연 블록 자리 */
	public static final AttachmentType<List<Long>> PLACED = AttachmentRegistry.<List<Long>>builder()
			.persistent(Codec.LONG.listOf()).buildAndRegister(ElementalWeaponsMod.id("regrow_placed"));

	private static List<Pending> pending;          // 메모리 사본 (세계 첨부와 같은 내용)
	private static Set<Long> placed, queued;        // queued: 이미 되살릴 목록에 든 자리

	public static boolean natural(BlockState st) {
		if (st.isAir()) return false;
		if (st.getBlock() instanceof CropBlock) return false;
		if (st.is(BlockTags.LOGS)) return true;
		if (st.is(BlockTags.LEAVES)) return !st.getValueOrElse(LeavesBlock.PERSISTENT, false);
		return st.getBlock() instanceof VegetationBlock;
	}

	private static boolean active(ServerLevel l) { return l == l.getServer().overworld() && ModSky.active(l); }

	private static void load(ServerLevel ow) {
		if (pending != null) return;
		pending = new ArrayList<>(ow.getAttachedOrElse(PENDING, List.of()));
		placed = new HashSet<>(ow.getAttachedOrElse(PLACED, List.of()));
		queued = new HashSet<>();
		for (Pending p : pending) queued.addAll(p.pos());
	}

	private static void save(ServerLevel ow) {
		ow.setAttached(PENDING, List.copyOf(pending));
		if (placed.size() > 20000) { // 너무 커지면 오래된 것부터 정리 (순서 없는 집합이라 절반 비움)
			Iterator<Long> it = placed.iterator(); int n = placed.size() / 2;
			while (it.hasNext() && n-- > 0) { it.next(); it.remove(); }
		}
		ow.setAttached(PLACED, List.copyOf(placed));
	}

	/** 사람이 놓은 자연 블록인지 */
	static boolean isPlaced(ServerLevel l, BlockPos pos) { load(l); return placed.contains(pos.asLong()); }

	/** BlockItem 으로 블록을 놓았을 때 (mixin) */
	public static void onPlaced(ServerLevel l, BlockPos pos) {
		if (!active(l)) return;
		load(l);
		BlockState st = l.getBlockState(pos);
		if (!natural(st)) return;
		placed.add(pos.asLong());
		if (st.getBlock() instanceof DoublePlantBlock) placed.add(pos.above().asLong());
		save(l);
	}

	public static void initialize() {
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) -> {
			if (level instanceof ServerLevel sl && active(sl) && !player.isCreative() && natural(state)) {
				try { remember(sl, pos, state); } catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[재생] 오류", t); }
			}
			return true;
		});
		ServerTickEvents.END_SERVER_TICK.register(Regrow::tick);
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(s -> { pending = null; placed = null; queued = null; });
	}

	private static void remember(ServerLevel l, BlockPos pos, BlockState state) {
		load(l);
		if (ArenaSweep.inside(pos.getX(), pos.getY(), pos.getZ())) return;
		long key = pos.asLong();
		if (placed.remove(key)) { save(l); return; }   // 직접 놓은 것
		if (queued.contains(key)) return;
		List<Long> ps = new ArrayList<>();
		List<BlockState> ss = new ArrayList<>();
		long now = l.getGameTime();
		if (state.is(BlockTags.LOGS)) {
			// 나무 전체를 기억 (이어진 통나무 + 그 주변 자연 잎)
			ArrayDeque<BlockPos> q = new ArrayDeque<>();
			Set<Long> seen = new HashSet<>();
			q.add(pos); seen.add(key);
			while (!q.isEmpty() && ps.size() < 600) {
				BlockPos p = q.poll();
				BlockState st = p.equals(pos) ? state : l.getBlockState(p);
				if (!natural(st) || placed.contains(p.asLong()) || queued.contains(p.asLong())) continue;
				boolean log = st.is(BlockTags.LOGS);
				if (!log && !(st.is(BlockTags.LEAVES))) continue;
				ps.add(p.asLong()); ss.add(st);
				if (Math.abs(p.getX() - pos.getX()) > 9 || Math.abs(p.getZ() - pos.getZ()) > 9 || Math.abs(p.getY() - pos.getY()) > 24) continue;
				for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
					BlockPos n = p.offset(dx, dy, dz);
					if (seen.add(n.asLong())) {
						// 잎에서는 잎/통나무로만, 통나무에서는 어디로든 (가지 따라가기)
						BlockState ns = l.getBlockState(n);
						if (!log && !ns.is(BlockTags.LOGS) && !(ns.is(BlockTags.LEAVES))) continue;
						q.add(n);
					}
				}
			}
			add(l, new Pending(now + TREE_DELAY / SPEED, ps, ss));
		} else {
			ps.add(key); ss.add(state);
			if (state.getBlock() instanceof DoublePlantBlock) {   // 두 칸짜리 꽃·풀은 짝도
				BlockPos other = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
				BlockState os = l.getBlockState(other);
				if (os.is(state.getBlock())) { ps.add(other.asLong()); ss.add(os); }
			}
			add(l, new Pending(now + PLANT_DELAY / SPEED, ps, ss));
		}
	}

	/** 이 청크에서 되살아나길 기다리던 것들을 잊음 (땅을 새로 지을 때) */
	static void forget(ServerLevel l, int minX, int minZ) {
		load(l);
		boolean any = pending.removeIf(p -> {
			BlockPos b = BlockPos.of(p.pos().get(0));
			if (b.getX() < minX || b.getX() > minX + 15 || b.getZ() < minZ || b.getZ() > minZ + 15) return false;
			queued.removeAll(p.pos());
			return true;
		});
		if (any) save(l);
	}

	private static void add(ServerLevel l, Pending p) {
		if (p.pos().isEmpty()) return;
		pending.add(p);
		queued.addAll(p.pos());
		save(l);
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % (SPEED > 1 ? 10 : 100) != (SPEED > 1 ? 1 : 61)) return;
		ServerLevel ow = server.overworld();
		if (!active(ow)) return;
		load(ow);
		if (pending.isEmpty()) return;
		long now = ow.getGameTime();
		boolean changed = false;
		for (Iterator<Pending> it = pending.iterator(); it.hasNext(); ) {
			Pending p = it.next();
			if (p.due() > now) continue;
			BlockPos first = BlockPos.of(p.pos().get(0));
			if (!ow.isLoaded(first)) continue;   // 아무도 없는 곳은 사람이 올 때 자람
			// 누가 그 자리에 서 있으면 잠깐 미룸
			AABB box = null;
			for (Long l : p.pos()) { AABB b = new AABB(BlockPos.of(l)); box = box == null ? b : box.minmax(b); }
			if (!ow.getEntitiesOfClass(LivingEntity.class, box.inflate(0.2)).isEmpty()) continue;
			// 통나무 먼저, 그다음 잎 (잎이 바로 시들지 않게), 두 칸 식물은 아래부터
			for (int pass = 0; pass < 2; pass++)
				for (int i = 0; i < p.pos().size(); i++) {
					BlockState st = p.states().get(i);
					boolean leaf = st.is(BlockTags.LEAVES);
					if ((pass == 0) == leaf) continue;
					BlockPos bp = BlockPos.of(p.pos().get(i));
					if (ArenaSweep.inside(bp.getX(), bp.getY(), bp.getZ())) continue;   // 균열 결투장에는 자라지 않음
					BlockState now2 = ow.getBlockState(bp);
					if (!now2.isAir() && !now2.canBeReplaced()) continue;
					if (st.getBlock() instanceof VegetationBlock && !(st.getBlock() instanceof DoublePlantBlock && st.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER)
							&& !st.canSurvive(ow, bp)) continue;   // 밑 땅이 없어졌으면 건너뜀
					ow.setBlock(bp, st, Block.UPDATE_ALL);
				}
			Fx.burst(ow, Fx.dust(0x8CFF8C, 1.0F), net.minecraft.world.phys.Vec3.atCenterOf(first), 6, 0.6, 0.02);
			queued.removeAll(p.pos());
			it.remove();
			changed = true;
		}
		if (changed) save(ow);
	}

}
