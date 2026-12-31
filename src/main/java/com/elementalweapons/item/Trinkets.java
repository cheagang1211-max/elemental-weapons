package com.elementalweapons.item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.fx.P;
import com.elementalweapons.spell.Fx;

/**
 * 장신구: 특산 광물 6 + 오리하르콘 주괴 2로 만듦. 가방에 지니기만 하면 효과가 나고, 서로 다른 것 두 개까지 (앞 칸부터).
 * 일곱 개를 모두 합친 목걸이는 하나로 전부의 효과.
 */
public final class Trinkets {
	private Trinkets() {}

	public static final String[] ID = {"amber_charm", "pearl_earring", "fulgurite_ring", "wind_feather", "flame_ring", "sun_pendant", "soul_charm", "seven_necklace"};
	public static final String[] KO = {"세계수 호박 부적", "심해 진주 귀걸이", "낙뢰 반지", "바람 깃털 장식", "화염 반지", "태양 펜던트", "영혼 부적", "일곱 원소의 목걸이"};
	private static final String[] TEXT = {"3초마다 체력을 조금씩 회복", "물속에서 숨을 쉬고 빠르게 헤엄침", "평타가 20% 확률로 주변 적 셋에게 번개를 튀김", "더 빨리 달리고 높이 뛰며, 공중에서 웅크리면 천천히 활강",
			"불과 용암에 다치지 않고, 평타가 적을 태움", "최대 체력 하트 두 칸, 해로운 효과를 5초마다 씻어 냄", "어둠 속을 보고, 적을 쓰러뜨리면 체력 10% 회복", "일곱 장신구의 효과를 모두 지님"};
	private static final int LIMIT = 2, ALL = 127;
	private static final Item[] ITEM = new Item[8];
	private static final Map<UUID, Integer> ON = new HashMap<>();

	/** 시간의 회중시계: 쓰러질 피해를 한 번 되돌림. 다른 장신구와 따로 셈 */
	public static Item WATCH;
	private static final int WATCH_COOL = 20 * 300;
	private static final net.fabricmc.fabric.api.attachment.v1.AttachmentType<Long> WATCH_AT = net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry.<Long>builder()
			.persistent(com.mojang.serialization.Codec.LONG).copyOnDeath().buildAndRegister(ElementalWeaponsMod.id("watch_ready"));

	public static Item get(int i) { return ITEM[i]; }

	public static void initialize() {
		for (int i = 0; i < 8; i++) {
			var how = i < 7 ? "가방에 지니면 효과 (서로 다른 것 두 개까지)" : "이것 하나만 지니면 됨";
			ITEM[i] = ModItems.register(ResourceKey.create(Registries.ITEM, ElementalWeaponsMod.id(ID[i])), Item::new, new Item.Properties().stacksTo(1).fireResistant()
					.rarity(i < 7 ? Rarity.RARE : Rarity.EPIC).component(DataComponents.LORE, new ItemLore(List.of(line(TEXT[i], ChatFormatting.AQUA), line(how, ChatFormatting.GRAY)))));
		}
		WATCH = ModItems.register(ResourceKey.create(Registries.ITEM, ElementalWeaponsMod.id("chrono_watch")), Item::new, new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)
				.component(DataComponents.LORE, new ItemLore(List.of(line("쓰러질 피해를 받으면 시간을 되돌려 체력 절반으로 버팀 (5분에 한 번)", ChatFormatting.AQUA), line("가방에 지니면 효과 · 다른 장신구와 함께 쓸 수 있음", ChatFormatting.GRAY)))));
		ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, amount) -> !(e instanceof ServerPlayer p) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !rewind(p));
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			int t = server.getTickCount();
			if (t % 10 == 3) for (ServerPlayer p : server.getPlayerList().getPlayers()) update(p, t / 10);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((h, server) -> ON.remove(h.getPlayer().getUUID()));
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, amount) -> {
			if (!(e instanceof ServerPlayer p)) return true;
			if (has(p, 4) && src.is(DamageTypeTags.IS_FIRE)) { p.clearFire(); return false; }
			return true;
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
			if (blocked || taken <= 0 || !(src.getEntity() instanceof ServerPlayer p) || src.getDirectEntity() != p || !src.is(DamageTypes.PLAYER_ATTACK) && !src.is(DamageTypes.MAGIC)) return;   // 마법으로 판정되는 평타도 포함
			if (has(p, 4)) e.igniteForSeconds(4);
			if (has(p, 2) && p.getRandom().nextFloat() < 0.2F) chain((ServerLevel) p.level(), p, e, taken * 0.5F);
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> {
			if (e instanceof Enemy && src.getEntity() instanceof ServerPlayer p && p != e && p.isAlive() && has(p, 6)) {
				p.heal(p.getMaxHealth() * 0.1F);
				Fx.burst((ServerLevel) p.level(), P.SOUL, p.position().add(0, 1, 0), 8, 0.4, 0.05);
			}
		});
	}
	/** 회중시계로 죽음을 되돌림. 되돌렸으면 true */
	private static boolean rewind(ServerPlayer p) {
		boolean own = false;
		for (int s = 0; s < p.getInventory().getContainerSize(); s++) own |= p.getInventory().getItem(s).is(WATCH);
		long now = p.level().getGameTime();
		if (!own || p.getAttachedOrElse(WATCH_AT, 0L) > now) return false;
		p.setAttached(WATCH_AT, now + WATCH_COOL);
		p.setHealth(p.getMaxHealth() * 0.5F);
		p.clearFire(); p.resetFallDistance();
		p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 3, true, false, true));
		ServerLevel l = (ServerLevel) p.level();
		Vec3 c = p.position().add(0, 1, 0);
		for (int k = 0; k < 3; k++) Fx.ring(l, Fx.dust(k == 1 ? 0x8FE8FF : 0xFFD37A, 1.6F), p.position().add(0, 0.2 + k * 0.8, 0), 1.6 + k * 0.4, 28, k);
		Fx.burst(l, P.END_ROD, c, 30, 0.6, 0.12);
		Fx.sound(l, c, SoundEvents.BELL_BLOCK, 1.5F, 0.6F); Fx.sound(l, c, SoundEvents.TOTEM_USE, 0.7F, 1.4F);
		p.sendOverlayMessage(Component.literal("⌛ 회중시계가 시간을 되돌렸습니다 (다시 쓰려면 5분)").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		return true;
	}
	/** 점검: 없으면 죽고, 지니면 한 번만 버팀 */
	public static String watchTrial(ServerLevel l, ServerPlayer p) {
		StringBuilder bad = new StringBuilder(); var ev = ServerLivingEntityEvents.ALLOW_DEATH.invoker(); var src = l.damageSources().generic();
		p.removeAttached(WATCH_AT);
		if (!ev.allowDeath(p, src, 99)) bad.append(" 시계없이버팀");
		p.getInventory().setItem(9, new ItemStack(WATCH)); p.setHealth(1);
		if (ev.allowDeath(p, src, 99) || p.getHealth() < p.getMaxHealth() * 0.49F) bad.append(" 못되돌림");
		if (!ev.allowDeath(p, src, 99)) bad.append(" 두번버팀");
		p.removeAttached(WATCH_AT); p.getInventory().clearContent(); p.removeAllEffects(); p.setHealth(p.getMaxHealth());
		return bad.toString();
	}
	private static Component line(String s, ChatFormatting c) { return Component.literal(s).withStyle(st -> st.withItalic(false).withColor(c)); }

	public static boolean has(ServerPlayer p, int i) { return (ON.getOrDefault(p.getUUID(), 0) >> i & 1) == 1; }

	/** 맞은 적 주변의 적 셋에게 번개 */
	private static void chain(ServerLevel l, ServerPlayer p, LivingEntity from, float amount) {
		Vec3 a = from.position().add(0, from.getBbHeight() * 0.6, 0);
		int n = 0;
		for (LivingEntity e : Fx.enemies(l, a, 6)) {
			if (e == from || e == p || n++ >= 3) continue;
			Fx.line(l, P.ELECTRIC_SPARK, a, e.position().add(0, e.getBbHeight() * 0.6, 0), 0.35);
			e.damageCooldownTime = 0;
			e.hurtServer(l, l.damageSources().indirectMagic(p, p), amount);
			e.damageCooldownTime = 0;
		}
		if (n > 0) Fx.sound(l, a, SoundEvents.TRIDENT_THUNDER, 0.35F, 1.9F);
	}

	/** 0.5초마다: 지닌 장신구를 살피고 효과를 유지. n = 몇 번째 0.5초인지 */
	public static void update(ServerPlayer p, int n) {
		int on = 0, count = 0;
		var inv = p.getInventory();
		if (p.isAlive() && !p.isSpectator()) for (int s = 0; s < inv.getContainerSize(); s++) {
			ItemStack it = inv.getItem(s);
			if (it.isEmpty()) continue;
			if (it.is(ITEM[7])) { on = ALL; break; }
			for (int i = 0; i < 7 && count < LIMIT; i++) if (it.is(ITEM[i]) && (on >> i & 1) == 0) { on |= 1 << i; count++; }
		}
		Integer was = on == 0 ? ON.remove(p.getUUID()) : ON.put(p.getUUID(), on);
		if (on != 0 && (was == null || was != on)) p.sendOverlayMessage(Component.literal("◈ 장신구: " + names(on)).withStyle(ChatFormatting.AQUA));
		var hp = p.getAttribute(Attributes.MAX_HEALTH);
		var id = ElementalWeaponsMod.id("sun_pendant");
		if (hp != null) {
			if ((on >> 5 & 1) == 1) { if (!hp.hasModifier(id)) hp.addOrUpdateTransientModifier(new AttributeModifier(id, 4, AttributeModifier.Operation.ADD_VALUE)); }
			else if (hp.hasModifier(id)) { hp.removeModifier(id); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth()); }
		}
		var sp = p.getAttribute(Attributes.MOVEMENT_SPEED);
		var wid = ElementalWeaponsMod.id("wind_feather");
		if (sp != null) {
			if ((on >> 3 & 1) == 1) { if (!sp.hasModifier(wid)) sp.addOrUpdateTransientModifier(new AttributeModifier(wid, 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); }
			else if (sp.hasModifier(wid)) sp.removeModifier(wid);
		}
		if (on == 0) return;
		if ((on & 1) == 1 && n % 6 == 0 && p.getHealth() < p.getMaxHealth()) p.heal(1);
		if ((on >> 1 & 1) == 1) { keep(p, MobEffects.WATER_BREATHING, 40); if (p.isInWater()) keep(p, MobEffects.DOLPHINS_GRACE, 40); }
		if ((on >> 3 & 1) == 1) { keep(p, MobEffects.JUMP_BOOST, 40); if (p.isShiftKeyDown() && !p.onGround()) keep(p, MobEffects.SLOW_FALLING, 20); }
		if ((on >> 5 & 1) == 1 && n % 10 == 0) for (MobEffectInstance e : List.copyOf(p.getActiveEffects())) if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) p.removeEffect(e.getEffect());
		if ((on >> 6 & 1) == 1) keep(p, MobEffects.NIGHT_VISION, 260);
	}
	private static void keep(ServerPlayer p, Holder<MobEffect> e, int ticks) { p.addEffect(new MobEffectInstance(e, ticks, 0, true, false, false)); }
	private static String names(int on) {
		if (on == ALL) return KO[7];
		StringBuilder s = new StringBuilder();
		for (int i = 0; i < 7; i++) if ((on >> i & 1) == 1) s.append(s.isEmpty() ? "" : " + ").append(KO[i]);
		return s.toString();
	}

	// ---------------- 점검 (DevSelfTest) ----------------
	public static String trial(ServerLevel l, ServerPlayer p) {
		StringBuilder bad = new StringBuilder();
		var inv = p.getInventory(); var ds = l.damageSources();
		var allow = ServerLivingEntityEvents.ALLOW_DAMAGE.invoker();
		inv.clearContent(); p.removeAllEffects(); update(p, 1);
		float max = p.getMaxHealth();
		p.setOnGround(false); p.setShiftKeyDown(true);
		double walk = p.getAttributeValue(Attributes.MOVEMENT_SPEED);
		if (!allow.allowDamage(p, ds.lava(), 4)) bad.append(" 없을때막힘");
		for (int i = 0; i < 8; i++) {
			inv.clearContent(); p.removeAllEffects(); inv.setItem(20, new ItemStack(ITEM[i])); update(p, 1);
			boolean all = i == 7;
			if (allow.allowDamage(p, ds.lava(), 4) == (all || i == 4)) bad.append(" 불").append(i);
			if (p.getAttributeValue(Attributes.MOVEMENT_SPEED) > walk * 1.01 != (all || i == 3) || p.hasEffect(MobEffects.SLOW_FALLING) != (all || i == 3)) bad.append(" 바람").append(i);
			if (p.hasEffect(MobEffects.WATER_BREATHING) != (all || i == 1) || p.hasEffect(MobEffects.JUMP_BOOST) != (all || i == 3) || p.hasEffect(MobEffects.NIGHT_VISION) != (all || i == 6)) bad.append(" 효과").append(i);
			if (p.getMaxHealth() != max + (all || i == 5 ? 4 : 0)) bad.append(" 체력").append(i);
			p.setHealth(5); p.addEffect(new MobEffectInstance(MobEffects.POISON, 200)); update(p, 30);
			if (p.getHealth() > 5 != (all || i == 0)) bad.append(" 회복").append(i);
			if (p.hasEffect(MobEffects.POISON) == (all || i == 5)) bad.append(" 정화").append(i);
			var z = new LivingEntity[2];
			for (int k = 0; k < 2; k++) { var m = net.minecraft.world.entity.EntityTypes.ZOMBIE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND); m.snapTo(20.5 + k * 2, 200, 24.5); l.addFreshEntity(m); z[k] = m; }
			boolean spark = false, fire = false;
			for (int k = 0; k < 80; k++) { z[0].setHealth(20); z[1].setHealth(20); z[0].damageCooldownTime = 0; z[0].hurtServer(l, ds.playerAttack(p), 4); spark |= z[1].getHealth() < 20; fire |= z[0].getRemainingFireTicks() > 0; }
			if (spark != (all || i == 2)) bad.append(" 번개").append(i);
			if (fire != (all || i == 4)) bad.append(" 점화").append(i);
			p.setHealth(5); z[0].damageCooldownTime = 0; z[0].hurtServer(l, ds.playerAttack(p), 1000);
			if (p.getHealth() > 5 != (all || i == 6)) bad.append(" 흡수").append(i);
			z[0].discard(); z[1].discard();
		}
		inv.clearContent(); for (int i = 0; i < 3; i++) inv.setItem(i, new ItemStack(ITEM[i])); update(p, 1);
		if (!has(p, 0) || !has(p, 1) || has(p, 2)) bad.append(" 두개까지");
		inv.clearContent(); update(p, 1);
		if (p.getMaxHealth() != max || has(p, 0)) bad.append(" 빼도남음");
		for (int i = 0; i < 8; i++) {
			java.util.List<ItemStack> g = new java.util.ArrayList<>();
			for (int k = 0; k < 9; k++) g.add(i == 7 ? new ItemStack(k < 7 ? ITEM[k] : ModItems.ELEMENT_ESSENCE) : k == 4 ? ItemStack.EMPTY : new ItemStack(k == 1 || k == 7 ? com.elementalweapons.world.ModBlocks.item("orichalcum_ingot") : TownGoods.mineral(i)));
			var r = l.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, net.minecraft.world.item.crafting.CraftingInput.of(3, 3, g), l);
			if (r.isEmpty() || !r.get().id().identifier().getPath().equals(ID[i])) bad.append(" 제작법").append(i);
		}
		p.removeAllEffects(); p.setShiftKeyDown(false); p.setHealth(p.getMaxHealth());
		return bad.toString();
	}
}
