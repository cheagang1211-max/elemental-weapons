package com.elementalweapons.client.skill;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.elementalweapons.client.ui.GameButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import com.elementalweapons.boss.ElementFx;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ModItems;
import com.elementalweapons.item.PlayerClass;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.skill.SkillNet;

/** 10레벨 전직: 1단계 직업 고르기 → 2단계 속성 고르기 */
public class EvolveScreen extends Screen {
	private static final String[] DESC = {
			"번개 연쇄 · 빠른 마비", "불꽃 폭발 · 지속 화상", "물결 · 밀쳐내기와 둔화", "꽃잎 · 지속 피해와 치유",
			"돌풍 · 띄우기와 이동", "그림자 · 약화와 흡수", "성스러운 빛 · 기둥과 정화"};
	private static final String[] CLASS_DESC = {"",
			"원거리 마법 · 강한 한 방", "넓게 베기 · 높은 체력", "찌르기 · 방패로 막기", "돌진 · 빠른 연타",
			"치유 · 아군 지원", "주변 베기 · 흡수", "멀리서 화살 · 집중 사격", "땅 내리치기 · 가장 단단함", "질주 · 꿰뚫는 돌격", "발도 · 베기 결계", "연속 주먹 · 투기 폭발", "원거리 사격 · 마지막 한 발", "속성 없음 · 정지와 되감기", "속성 없음 · 발톱과 불꽃", "속성 없음 · 절단과 순간이동", "속성 없음 · 시간과 공간 모두"};
	private int CW = 56, CH = 128, cols = 7; private static final int GAP = 4;
	private int left, top;
	/** 0이면 직업 고르는 단계 */
	private int cls = 0;

	public EvolveScreen() { super(Component.literal("전직")); }

	private static WeaponType mainType(PlayerClass c) {
		for (WeaponType t : WeaponType.values()) if (t.playerClass() == c && t != WeaponType.SHIELD) return t;
		return WeaponType.SWORD;
	}

	private int count() { return cls == 0 ? PlayerClass.values().length - 1 : Element.values().length; }

	@Override
	protected void init() {
		int n = count();
		// 직업은 두 줄, 속성은 한 줄
		cols = cls == 0 ? (n + 1) / 2 : n; CH = cls == 0 ? 90 : 128;
		CW = Math.min(cls == 0 ? 92 : 56, (width - 8 - GAP * (cols - 1)) / cols);
		left = (width - (CW * cols + GAP * (cols - 1))) / 2;
		top = Math.max(38, (height - (cls == 0 ? CH * 2 + GAP : CH)) / 2 + (cls == 0 ? 16 : 8));
		for (int i = 0; i < n; i++) {
			final int idx = i;
			addRenderableWidget(GameButton.builder(Component.literal(locked(i) ? "잠김" : "선택"), b -> pick(idx))
					.bounds(cx(i) + 4, cy(i) + CH - (cls == 0 ? 17 : 22), CW - 8, cls == 0 ? 14 : 16).build());
		}
		if (cls != 0) addRenderableWidget(GameButton.builder(Component.literal("← 직업 다시 고르기"), b -> { cls = 0; clearWidgets(); init(); })
				.bounds(width / 2 - 60, top + CH + 6, 120, 18).build());
	}

	/** 아직 열지 않은 특수 직업인지 */
	private boolean locked(int i) { return cls == 0 && PlayerClass.of(i + 1).special() && !com.elementalweapons.chronos.TimeLife.open(minecraft.player, PlayerClass.of(i + 1)); }

	private int cx(int i) { return left + i % cols * (CW + GAP); }
	private int cy(int i) { return top + i / cols * (CH + GAP); }

	private void pick(int i) {
		if (cls == 0) {
			if (PlayerClass.of(i + 1).special()) {   // 특수 직업: 속성을 고르지 않음
				if (locked(i)) { minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.VILLAGER_NO, 1F)); return; }
				ClientPlayNetworking.send(new SkillNet.ChooseElement(i + 1, Element.LIGHT.ordinal())); onClose(); return;
			}
			cls = i + 1; clearWidgets(); init(); return;
		}
		ClientPlayNetworking.send(new SkillNet.ChooseElement(cls, Element.values()[i].ordinal()));
		onClose();
	}

	/** 사진 테스트용 */
	public void pickForTest(int i) { pick(i); }

	private int color(int i) {
		return cls == 0 ? (0xFF000000 | PlayerClass.of(i + 1).color) : (0xFF000000 | ElementFx.color(Element.values()[i]));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractBackground(g, mx, my, pt);
		for (int i = 0; i < count(); i++) {
			int x = cx(i), c = color(i), top = cy(i);
			boolean hover = mx >= x && mx < x + CW && my >= top && my < top + CH;
			g.fillGradient(x, top, x + CW, top + CH, 0xF0151A33, 0xF0160E28);
			g.fillGradient(x + 1, top + 1, x + CW - 1, top + 40, (c & 0x00FFFFFF) | 0x60000000, 0x00000000);
			g.outline(x, top, CW, CH, hover ? 0xFFFFFFFF : c);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		g.pose().pushMatrix();
		g.pose().translate(width / 2F, top - 32);
		g.pose().scale(2F, 2F);
		g.centeredText(font, cls == 0 ? "전직 1/2 · 직업" : "전직 2/2 · 속성", 0, 0, 0xFFFFD34D);
		g.pose().popMatrix();
		g.centeredText(font, cls == 0 ? "앞으로 쓸 직업을 고르세요 · 고른 직업의 무기만 쓸 수 있게 돼요"
				: PlayerClass.of(cls).koName + " 선택됨 · 속성을 고르면 나무 무기 대신 속성 무기를 받아요",
				width / 2, top - 12, 0xFFC9C2E6);
		for (int i = 0; i < count(); i++) {
			int x = cx(i), top = cy(i); boolean two = cls == 0;
			String name; ItemStack icon; String desc;
			if (cls == 0) {
				PlayerClass c = PlayerClass.of(i + 1);
				name = c.koName; icon = new ItemStack(ModItems.get(Element.values()[i % Element.values().length], mainType(c))); desc = (i + 1 < CLASS_DESC.length ? CLASS_DESC[i + 1] : "") + " · " + c.weapons;
				if (locked(i)) desc = c == PlayerClass.DRAGONLORD ? "용의 무덤에서 · 잠든 수호룡을 · 쓰러뜨리면 열려요" : c == PlayerClass.AEONIST ? "시간술사와 공간술사 · 두 캐릭터를 · 합치면 열려요" : c == PlayerClass.SPATIALIST ? "토포스에서 · 공간의 파수자를 · 쓰러뜨리면 열려요" : "크로노스의 · '멈춘 시계'를 · 되살리면 열려요";
			} else {
				Element e = Element.values()[i];
				name = e.koName; icon = new ItemStack(ModItems.get(e, mainType(PlayerClass.of(cls)))); desc = DESC[e.ordinal()];
			}
			g.pose().pushMatrix();
			g.pose().translate(x + CW / 2F, top + (two ? 4 : 6));
			g.pose().scale(1.3F, 1.3F);
			g.centeredText(font, name, 0, 0, color(i));
			g.pose().popMatrix();
			g.pose().pushMatrix();
			g.pose().translate(x + CW / 2F - 16, top + (two ? 15 : 24));
			g.pose().scale(2F, 2F);
			g.item(icon, 0, 0);
			g.pose().popMatrix();
			g.pose().pushMatrix();
			g.pose().translate(x + CW / 2F, top + (two ? 49 : 66));
			g.pose().scale(two ? 0.68F : 0.5F, two ? 0.68F : 0.5F);
			String[] parts = desc.split(" · ");
			for (int k = 0; k < parts.length; k++) g.centeredText(font, parts[k], 0, k * (two ? 10 : 11), 0xFFE9DDFF);
			g.pose().popMatrix();
		}
	}

	@Override
	public boolean isPauseScreen() { return false; }
}
