package com.elementalweapons.client.ui;

import java.util.function.BooleanSupplier;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.Screen;

import com.elementalweapons.client.fx.CombatFx;
import com.elementalweapons.item.ItemMagnet;

/** 연출·편의: 누르면 바로 바뀌고 저장됨 */
class PrefsScreen extends SubScreen {
	private boolean magnet;

	PrefsScreen(Screen back) { super("연출 · 편의", back); }

	private record Row(String name, String text, BooleanSupplier on, Runnable flip) {}
	private Row[] rows;

	@Override
	void build() {
		magnet = !minecraft.player.getAttachedOrElse(ItemMagnet.OFF, false);
		rows = new Row[]{
				new Row("화면 흔들림", "강한 공격이 맞을 때 화면이 흔들리고 잠깐 멈칫해요", () -> CombatFx.SHAKE, () -> CombatFx.SHAKE = !CombatFx.SHAKE),
				new Row("검기 궤적", "무기를 휘두른 자리에 빛이 남아요", () -> CombatFx.TRAILS, () -> CombatFx.TRAILS = !CombatFx.TRAILS),
				new Row("돌진 잔상", "빠르게 움직일 때 뒤에 모습이 남아요", () -> CombatFx.AFTERIMAGE, () -> CombatFx.AFTERIMAGE = !CombatFx.AFTERIMAGE),
				new Row("궁극기 카메라", "대형 기술을 쓰면 뒤에서 보는 시점으로 바뀌어요", () -> CombatFx.CINEMATIC, () -> CombatFx.CINEMATIC = !CombatFx.CINEMATIC),
				new Row("게임 전용 체력·아이템 칸", "끄면 마인크래프트 기본 하트와 아이템 칸으로 돌아가요", () -> CombatFx.HUD, () -> CombatFx.HUD = !CombatFx.HUD),
				new Row("튜토리얼 안내", "화면 오른쪽 위에 다음에 할 일을 보여 줘요", () -> CombatFx.GUIDE, () -> CombatFx.GUIDE = !CombatFx.GUIDE),
				new Row("아이템 자력", "가까이 떨어진 아이템이 저절로 끌려와요", () -> magnet, () -> { magnet = !magnet; ClientPlayNetworking.send(new ItemMagnet.Toggle(magnet)); })};
		int rh = Math.min(30, (h - 40) / rows.length);
		for (int i = 0; i < rows.length; i++) {
			Row r = rows[i];
			GameButton[] b = new GameButton[1];
			b[0] = new GameButton(left + 10, top + 30 + i * rh, w - 20, rh - 4, r.name, () -> { r.flip.run(); CombatFx.saveConfig(); b[0].badge(r.on.getAsBoolean() ? "켜짐" : "꺼짐").accent(r.on.getAsBoolean() ? 0x7CE08A : 0x8A88A0); });
			addRenderableWidget(b[0].sub(r.text).badge(r.on.getAsBoolean() ? "켜짐" : "꺼짐").accent(r.on.getAsBoolean() ? 0x7CE08A : 0x8A88A0));
		}
	}
}
