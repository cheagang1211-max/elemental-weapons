package com.elementalweapons.world.sky;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;

import com.elementalweapons.ElementalWeaponsMod;

/**
 * 땅과 마을 이름 (순서: 풀·물·전기·바람·불·빛·어둠·심연).
 * 이미 만들어진 세계의 안내판도 옛 이름이면 새 이름으로 고쳐 씀.
 */
public final class PlaceNames {
	private PlaceNames() {}

	/** Fiorentia · Azzurelia · Fulminar · Ventalia · Inferna · Solaris · Tenebra · Abyssos */
	public static final String[] REGION = {"피오렌티아", "아주렐리아", "풀미나르", "벤탈리아", "인페르나", "솔라리스", "테네브라", "아비소스"};
	/** Arborea · Laguna · Tempesta · Altovento · Fornace · Aurea · Requiem */
	public static final String[] TOWN = {"아르보레아", "라구나", "템페스타", "알토벤토", "포르나체", "아우레아", "레퀴엠", "아비소스 전초기지"};

	private static final Map<String, String> OLD = Map.ofEntries(
			Map.entry("꽃의 숲", REGION[0]), Map.entry("푸른 숲", REGION[1]), Map.entry("뇌운 고원", REGION[2]), Map.entry("질풍 고원", REGION[3]),
			Map.entry("화산 평원", REGION[4]), Map.entry("광휘 평원", REGION[5]), Map.entry("그림자 숲", REGION[6]), Map.entry("원소의 심연", REGION[7]),
			Map.entry("엘프 수목 마을", TOWN[0]), Map.entry("호수 마을", TOWN[1]), Map.entry("피뢰 요새", TOWN[2]), Map.entry("바람의 언덕", TOWN[3]), Map.entry("바람의 언덕 마을", TOWN[3]),
			Map.entry("용광로 요새", TOWN[4]), Map.entry("빛의 신전 도시", TOWN[5]), Map.entry("망령 마을", TOWN[6]), Map.entry("심연의 전초기지", TOWN[7]));

	private static final ArrayDeque<BlockPos> SIGNS = new ArrayDeque<>();

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> SIGNS.clear());
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, isNew) -> {
			if (isNew || chunk.getBlockEntities().isEmpty() || !ModSky.active(level)) return;
			chunk.getBlockEntities().forEach((pos, be) -> { if (be instanceof SignBlockEntity s && renamed(lines(s)) != null) SIGNS.add(pos.immutable()); });
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (int n = 0; n < 8 && !SIGNS.isEmpty(); n++) rename(server.overworld(), SIGNS.poll());
		});
	}

	private static List<String> lines(SignBlockEntity s) { return s.getText(SignTextSlot.FRONT).getMessages(false).stream().map(Component::getString).toList(); }

	/** 모드가 세운 안내판이고 옛 이름이 있으면 새 글, 아니면 null (플레이어가 쓴 표지판은 건드리지 않음) */
	static List<String> renamed(List<String> t) {
		if (!t.contains("상인 · 대장장이") && !(t.contains("개척 마을") && t.contains("모닥불에서 쉬어 가세요"))) return null;
		List<String> out = new ArrayList<>();
		for (String l : t) out.add(OLD.getOrDefault(l, l));
		return out.equals(t) ? null : out;
	}

	private static void rename(ServerLevel lv, BlockPos pos) {
		var chunk = lv.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
		if (chunk == null || !(chunk.getBlockEntity(pos) instanceof SignBlockEntity s)) return;   // 다음에 불릴 때 다시 고침
		List<String> to = renamed(lines(s));
		if (to == null) return;
		List<Component> c = new ArrayList<>();
		for (String l : to) c.add(l.isEmpty() ? Component.empty() : Component.literal(l));
		SignText old = s.getText(SignTextSlot.FRONT);
		s.setText(new SignText(c, c, old.getColor(), old.hasGlowingText()), SignTextSlot.FRONT);
		ElementalWeaponsMod.LOGGER.info("[이름] 안내판을 새 이름으로 고침 {} {}", pos.toShortString(), to.get(0));
	}
}
