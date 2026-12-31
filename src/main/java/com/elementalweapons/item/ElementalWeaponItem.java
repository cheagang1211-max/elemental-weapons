package com.elementalweapons.item;

import java.util.function.BiConsumer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.spell.ElementEffects;
import com.elementalweapons.spell.Spell;
import com.elementalweapons.spell.SpellManager;

/**
 * 모든 원소 무기 (속성 7종 x 종류 4종) 가 이 클래스 하나를 씁니다.
 *
 * 우클릭 능력:
 *  - 단검: 바라보는 방향으로 돌진
 *  - 검: 바라보는 곳(30블록)에 속성 공격 1회
 *  - 대검: 내 주위 6곳에 속성 공격
 *  - 지팡이: 속성별 대마법 (spell 패키지 참고)
 */
public class ElementalWeaponItem extends Item {
	private static final int DAGGER_COOLDOWN = 50;
	private static final int SWORD_COOLDOWN = 40;
	private static final int GREATSWORD_COOLDOWN = 120;

	/**
	 * 지팡이 시전 시 클라이언트에서 호출됩니다. (카메라 연출용)
	 * 클라이언트 초기화 코드(ElementalWeaponsClient)가 채워 넣으며, 서버에서는 항상 null입니다.
	 */
	public static BiConsumer<Element, Player> clientCastHook = null;

	private final Element element;
	private final WeaponType type;

	public ElementalWeaponItem(Item.Properties properties, Element element, WeaponType type) {
		super(properties);
		this.element = element;
		this.type = type;
	}

	/** 화면에 쓰는 대표색 (속성이 없는 무기는 직업 색) */
	public int hue() { return type.plain() ? type.playerClass().color & 0xFFFFFF : element.color; }
	public Element element() {
		return element;
	}

	public WeaponType type() {
		return type;
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		// 강화: 웅크리고 우클릭 + 왼손에 원소 정수
		if (hand == InteractionHand.MAIN_HAND && user.isShiftKeyDown() && user.getOffhandItem().is(ModItems.ELEMENT_ESSENCE)) {
			if (level instanceof ServerLevel server) {
				Enhancement.tryUpgrade(server, user, user.getItemInHand(hand), user.getOffhandItem());
			}
			return InteractionResult.SUCCESS;
		}
		// 직업 확인
		if (!com.elementalweapons.growth.ModGrowth.canUse(user, type)) {
			com.elementalweapons.growth.ModGrowth.denyMessage(user, type);
			return InteractionResult.FAIL;
		}
		// 왼손에 방패: 우클릭은 방패 막기로 (짧게 톡 누르면 이 무기의 기술 — ShieldHand)
		if (ShieldHand.passToShield(user, hand)) return InteractionResult.PASS;
		// 대형 기술: Shift + 우클릭 (지팡이는 그냥 우클릭이 대형 기술)
		if ((hand == InteractionHand.MAIN_HAND || type == WeaponType.SHIELD) && user.isShiftKeyDown() && type != WeaponType.STAFF && com.elementalweapons.spell.GrandSkill.kindFor(type, element) >= 0) {
			if (level instanceof ServerLevel server && user instanceof net.minecraft.server.level.ServerPlayer sp) {
				com.elementalweapons.spell.GrandSkill.tryCast(server, sp, element, type);
				com.elementalweapons.growth.Jobs.flourish(sp, element, true);
			}
			return InteractionResult.SUCCESS;
		}
		if (type == WeaponType.SHIELD) {
			// 방패: 왼손 전용 (오른손이면 ShieldHand가 옮김). Shift+우클릭(오른손이 비었을 때) = 속성 기술, 그냥 우클릭 = 막기, 막는 중 Shift = 속성 기술
			if (user.isShiftKeyDown()) {
				if (level instanceof ServerLevel server) {
					com.elementalweapons.spell.ElementSkills.cast(type, element, server, user);
					user.getCooldowns().addCooldown(user.getItemInHand(hand), 160);
				}
				return InteractionResult.SUCCESS;
			}
			return super.use(level, user, hand); // 방패 막기
		}
		if (type == WeaponType.BOW) { user.startUsingItem(hand); return InteractionResult.CONSUME; } // 활 당기기
		if (type == WeaponType.DAGGER) {
			// 단검: 속성마다 다른 몸놀림 (서버가 움직이고 동기화)
			if (level instanceof ServerLevel server && user instanceof net.minecraft.server.level.ServerPlayer sp) {
				com.elementalweapons.spell.ElementSkills.cast(type, element, server, sp);
				com.elementalweapons.growth.Tutorial.event(user, 1);
			}
			user.getCooldowns().addCooldown(user.getItemInHand(hand), DAGGER_COOLDOWN);
			return InteractionResult.SUCCESS;
		}

		if (!(level instanceof ServerLevel server)) {
			// 클라이언트(내 화면): 지팡이 시전 카메라 연출 시작
			if (type == WeaponType.STAFF && clientCastHook != null) {
				clientCastHook.accept(element, user);
			}
			return InteractionResult.PASS; // 실제 능력은 서버에서만 처리
		}

		// 속성 × 무기마다 다른 우클릭 기술 (ElementSkills)
		switch (type) {
			case SWORD, GREATSWORD, HAMMER, SCYTHE, BOOK, SPEAR, KATANA, GAUNTLET, GUN, CLOCK, FANG, TESSERACT, KEY -> {
				com.elementalweapons.spell.ElementSkills.cast(type, element, server, user);
				int cd = switch (type) {
					case SWORD -> SWORD_COOLDOWN; case GREATSWORD -> GREATSWORD_COOLDOWN; case HAMMER -> 100; case SCYTHE -> 45; case SPEAR -> 70; case KATANA -> 60; case GAUNTLET -> 60; case GUN -> 70; case CLOCK -> com.elementalweapons.skill.ChronoArts.cut(user, 150); case FANG -> 140; case TESSERACT -> 130; case KEY -> com.elementalweapons.skill.AeonArts.cut(user, 130);
					default -> (int) Math.round(300 * (com.elementalweapons.growth.ModGrowth.get(user).staffCooldownFactor() * (1 - com.elementalweapons.growth.ModGrowth.paragon(user).cooldownCut()) * com.elementalweapons.growth.CoreForge.cooldownFactor(user)));
				};
				user.getCooldowns().addCooldown(user.getItemInHand(hand), cd);
			}
			case STAFF -> {
				int gk = com.elementalweapons.spell.GrandSkill.kindFor(type, element);
				if (gk >= 0) {   // 빛(천국의 문) 말고는 속성별 대형 소환
					com.elementalweapons.spell.GrandSkill.cast(server, user, element, gk);
					user.getCooldowns().addCooldown(user.getItemInHand(hand), (int) Math.round(Math.max(element.staffCooldown, 260) * (com.elementalweapons.growth.ModGrowth.get(user).staffCooldownFactor() * (1 - com.elementalweapons.growth.ModGrowth.paragon(user).cooldownCut()) * com.elementalweapons.growth.CoreForge.cooldownFactor(user))));
					break;
				}
				Spell spell = ElementEffects.staffSpell(element, server, user);
				if (spell == null) return InteractionResult.PASS;
				SpellManager.add(spell);
				user.getCooldowns().addCooldown(user.getItemInHand(hand), (int) Math.round(element.staffCooldown * (com.elementalweapons.growth.ModGrowth.get(user).staffCooldownFactor() * (1 - com.elementalweapons.growth.ModGrowth.paragon(user).cooldownCut()) * com.elementalweapons.growth.CoreForge.cooldownFactor(user))));
			}
			default -> {
				return InteractionResult.PASS;
			}
		}
		com.elementalweapons.growth.Tutorial.classEvent(user, "skill");
		com.elementalweapons.growth.Tutorial.event(user, 1);
		if (user instanceof net.minecraft.server.level.ServerPlayer jp) com.elementalweapons.growth.Jobs.flourish(jp, element, type == WeaponType.STAFF);
		return InteractionResult.SUCCESS;
	}

	// ---------------- 활 ----------------
	@Override
	public net.minecraft.world.item.ItemUseAnimation getUseAnimation(net.minecraft.world.item.ItemStack stack) {
		return type == WeaponType.BOW ? net.minecraft.world.item.ItemUseAnimation.BOW : super.getUseAnimation(stack);
	}

	@Override
	public int getUseDuration(net.minecraft.world.item.ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
		return type == WeaponType.BOW ? 72000 : super.getUseDuration(stack, entity);
	}

	@Override
	public void onUseTick(Level level, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.item.ItemStack stack, int remaining) {
		super.onUseTick(level, entity, stack, remaining);
		if (type == WeaponType.SHIELD) ShieldHand.blockingTick(stack, level, entity, element);
	}

	@Override
	public boolean releaseUsing(net.minecraft.world.item.ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity, int timeLeft) {
		if (type == WeaponType.SHIELD) { ShieldHand.released(stack, level, entity, getUseDuration(stack, entity) - timeLeft); return super.releaseUsing(stack, level, entity, timeLeft); }
		if (type != WeaponType.BOW || !(entity instanceof Player p)) return super.releaseUsing(stack, level, entity, timeLeft);
		int used = getUseDuration(stack, entity) - timeLeft;
		float charge = Math.min(1.0F, used / 20.0F);
		if (charge < 0.15F) return false;
		if (level instanceof ServerLevel server) {
			SpellManager.add(new com.elementalweapons.spell.ElementArrowSpell(server, p, element, charge, stack));
			if (charge >= 1.0F) { com.elementalweapons.growth.Tutorial.classEvent(p, "full_volley"); com.elementalweapons.spell.WeaponVisual.start(server, p, element, type, null); com.elementalweapons.spell.ElementSkills.bowFull(element, server, p); }
			com.elementalweapons.growth.Tutorial.event(p, 1);
			p.getCooldowns().addCooldown(stack, charge >= 1.0F ? 30 : 8);
		}
		return true;
	}
}
