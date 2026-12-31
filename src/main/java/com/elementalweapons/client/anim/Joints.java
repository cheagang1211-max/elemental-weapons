package com.elementalweapons.client.anim;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;

import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.mixin.client.CubeDefinitionAccessor;
import com.elementalweapons.mixin.client.PartDefinitionAccessor;

/**
 * 관절 애니메이션.
 *  · 모형: 팔·다리(12칸)를 반으로 나눠 아래 마디(아래팔·정강이)를 자식으로 붙임 → 팔꿈치·무릎
 *  · 동작: 어깨(들썩임·앞뒤) → 팔꿈치(준비 때 접고 타격 때 폄) → 손목(아래팔 비틀기) → 허리·골반(상체 따라 엉덩이 회전)
 *         → 무릎(앞발 굽혀 체중 싣고 뒷발로 밀기)이 시간차로 이어져 채찍처럼 연결됨
 *  · 평소: 근접 무기를 들면 팔꿈치를 굽힌 전투 자세, 걸을 때 팔꿈치·무릎이 자연스럽게 굽혀짐
 */
public final class Joints {
	private Joints() {}

	public static final String LOWER = "ew_lower";
	private static final String[] LIMBS = {"right_arm", "left_arm", "right_leg", "left_leg"};
	private static final Set<String> SUB = Set.of("right_sleeve", "left_sleeve", "right_pants", "left_pants");

	/** 모형마다 아래 마디 목록: [오른팔, 왼팔, 오른다리, 왼다리] */
	public interface Holder { ModelPart[][] elementalweapons$lowers(); }

	// ------------------------------------------------------------------ 모형 나누기
	private static PartDefinitionAccessor acc(PartDefinition p) { return (PartDefinitionAccessor) (Object) p; }

	public static void split(MeshDefinition mesh) {
		try {
			PartDefinition root = mesh.getRoot();
			Map<String, PartDefinition> ch = acc(root).elementalweapons$children();
			if (!ch.containsKey("head") || !ch.containsKey("body")) return;
			for (String n : LIMBS) if (ch.containsKey(n)) splitPart(root, n, true);
		} catch (Throwable t) {
			com.elementalweapons.ElementalWeaponsMod.LOGGER.warn("[joints] split failed: {}", t.toString());
		}
	}

	private static void splitPart(PartDefinition parent, String name, boolean recurse) {
		PartDefinition p = acc(parent).elementalweapons$children().get(name);
		if (p == null) return;
		Map<String, PartDefinition> kids = acc(p).elementalweapons$children();
		if (kids.containsKey(LOWER)) return;
		Map<String, PartDefinition> oldKids = new LinkedHashMap<>(kids);
		List<CubeDefinition> cubes = acc(p).elementalweapons$cubes();
		if (cubes.size() == 1) {
			CubeDefinitionAccessor c = (CubeDefinitionAccessor) (Object) cubes.get(0);
			Vector3fc o = c.elementalweapons$origin(), d = c.elementalweapons$dimensions();
			if (Math.abs(d.y() - 12F) < 0.01F) {
				float h2 = d.y() / 2F, pivot = o.y() + h2;
				Set<Direction> vf = c.elementalweapons$visibleFaces();
				if (vf == null || vf.isEmpty()) vf = EnumSet.allOf(Direction.class);
				Set<Direction> up = EnumSet.noneOf(Direction.class), side = EnumSet.noneOf(Direction.class), down = EnumSet.noneOf(Direction.class);
				for (Direction dir : vf) {
					if (dir != Direction.DOWN) up.add(dir);
					if (dir.getAxis().isHorizontal()) side.add(dir);
					if (dir == Direction.DOWN) down.add(dir);
				}
				UVPair uv = c.elementalweapons$texCoord(), ts = c.elementalweapons$texScale();
				String cm = c.elementalweapons$comment();
				var grow = c.elementalweapons$grow();
				boolean mir = c.elementalweapons$mirror();
				CubeDefinition upper = new CubeDefinition(cm, uv.u(), uv.v(), o.x(), o.y(), o.z(), d.x(), h2, d.z(), grow, mir, ts.u(), ts.v(), up);
				List<CubeDefinition> low = new ArrayList<>();
				// 아래 마디 옆면: 텍스처에서 옆면 아래 절반 (윗면·밑면 줄은 그대로라 v만 h/2 내림)
				low.add(new CubeDefinition(cm, uv.u(), uv.v() + h2, o.x(), 0, o.z(), d.x(), h2, d.z(), grow, mir, ts.u(), ts.v(), side));
				// 손·발 밑면: 원래 텍스처 위치 그대로인 두께 0 상자
				if (!down.isEmpty()) low.add(new CubeDefinition(cm, uv.u(), uv.v(), o.x(), h2, o.z(), d.x(), 0, d.z(), grow, mir, ts.u(), ts.v(), down));
				List<CubeDefinition> ul = new ArrayList<>(); ul.add(upper);
				PartDefinition np = PartDefinitionAccessor.elementalweapons$create(ul, acc(p).elementalweapons$pose());
				parent.addOrReplaceChild(name, np);
				Map<String, PartDefinition> nk = acc(np).elementalweapons$children();
				for (var e : oldKids.entrySet()) if (!nk.containsKey(e.getKey())) np.addOrReplaceChild(e.getKey(), e.getValue());
				np.addOrReplaceChild(LOWER, PartDefinitionAccessor.elementalweapons$create(low, PartPose.offset(0, pivot, 0)));
				p = np;
			}
		}
		if (recurse && cubes.isEmpty()) hollow(p, name, oldKids);
		if (recurse) for (String k : oldKids.keySet()) if (SUB.contains(k)) splitPart(p, k, false);
	}

	/**
	 * 팔·다리 상자가 없는 모형(투구·망토·입체 장식·직업 복장)에도 빈 아래 마디를 넣어 몸과 똑같이 움직이게 하고,
	 * 팔꿈치·무릎 아래쪽 장식은 아래 마디로 옮겨 함께 굽혀지게 함. 어른 뼈대일 때만.
	 */
	private static void hollow(PartDefinition limb, String name, Map<String, PartDefinition> kids) {
		boolean arm = name.endsWith("arm");
		if (Math.abs(acc(limb).elementalweapons$pose().y() - (arm ? 2F : 12F)) > 0.6F) return;
		float pivot = arm ? 4F : 6F;
		PartDefinition low = PartDefinitionAccessor.elementalweapons$create(new ArrayList<>(), PartPose.offset(0, pivot, 0));
		for (var e : kids.entrySet()) {
			String n = e.getKey();
			if (!n.startsWith("deco_") && n.indexOf('|') < 0) continue;
			PartDefinition[] h = halve(e.getValue(), pivot);
			// 위쪽은 비어도 자리를 남겨 둠 (모형이 이름으로 찾음)
			acc(limb).elementalweapons$children().put(n, h[0]);   // addOrReplaceChild 은 옛 자식을 다시 복사해 넣음
			if (h[1] != null) {
				PartPose q = acc(h[1]).elementalweapons$pose();
				low.addOrReplaceChild(n, PartDefinitionAccessor.elementalweapons$create(acc(h[1]).elementalweapons$cubes(),
						PartPose.offsetAndRotation(q.x(), q.y() - pivot, q.z(), q.xRot(), q.yRot(), q.zRot())));
				for (var k : acc(h[1]).elementalweapons$children().entrySet()) low.getChild(n).addOrReplaceChild(k.getKey(), k.getValue());
			}
		}
		limb.addOrReplaceChild(LOWER, low);
	}

	/** 장식 하나를 관절 높이에서 [위, 아래]로 나눔 (상자마다 가운데 높이로 판단, 기울어진 장식은 통째로) */
	private static PartDefinition[] halve(PartDefinition p, float pivot) {
		PartPose q = acc(p).elementalweapons$pose();
		Map<String, PartDefinition> kids = acc(p).elementalweapons$children();
		if (q.xRot() != 0 || q.yRot() != 0 || q.zRot() != 0)
			return q.y() > pivot ? new PartDefinition[]{PartDefinitionAccessor.elementalweapons$create(new ArrayList<>(), q), p} : new PartDefinition[]{p, null};
		List<CubeDefinition> up = new ArrayList<>(), dn = new ArrayList<>();
		for (CubeDefinition c : acc(p).elementalweapons$cubes()) {
			CubeDefinitionAccessor a = (CubeDefinitionAccessor) (Object) c;
			(q.y() + a.elementalweapons$origin().y() + a.elementalweapons$dimensions().y() / 2F > pivot ? dn : up).add(c);
		}
		PartDefinition u = PartDefinitionAccessor.elementalweapons$create(up, q), d = PartDefinitionAccessor.elementalweapons$create(dn, q);
		for (var e : kids.entrySet()) (q.y() + acc(e.getValue()).elementalweapons$pose().y() > pivot ? d : u).addOrReplaceChild(e.getKey(), e.getValue());
		boolean none = dn.isEmpty() && acc(d).elementalweapons$children().isEmpty();
		return new PartDefinition[]{u, none ? null : d};
	}

	/** 이름이 같은 장식의 위·아래 조각 모두 */
	public static ModelPart[] pieces(ModelPart limb, String name) {
		ModelPart up = limb.getChild(name);
		if (limb.hasChild(LOWER) && limb.getChild(LOWER).hasChild(name)) return new ModelPart[]{up, limb.getChild(LOWER).getChild(name)};
		return new ModelPart[]{up};
	}

	/** 구워진 모형에서 아래 마디 찾기 (팔/다리 자신 + 소매·바지 겉옷) */
	public static ModelPart[] lowers(ModelPart limb, String sub) {
		List<ModelPart> out = new ArrayList<>(2);
		try {
			if (limb.hasChild(LOWER)) out.add(limb.getChild(LOWER));
			if (limb.hasChild(sub)) { ModelPart s = limb.getChild(sub); if (s.hasChild(LOWER)) out.add(s.getChild(LOWER)); }
		} catch (Throwable ignored) {}
		return out.toArray(new ModelPart[0]);
	}

	/** 손에 든 물건을 아래팔 끝으로 옮김 (팔꿈치 회전 적용) + 무기별 대기 자세의 무기 기울기 */
	public static void toHand(ModelPart[][] lowers, HumanoidArm arm, PoseStack ps) { toHand(lowers, arm, ps, null); }

	public static void toHand(ModelPart[][] lowers, HumanoidArm arm, PoseStack ps, HumanoidRenderState s) {
		ModelPart[] ls = lowers[arm == HumanoidArm.RIGHT ? 0 : 1];
		if (ls.length > 0) {
			ModelPart l = ls[0];
			if (l.xRot != 0 || l.yRot != 0 || l.zRot != 0) {
				l.translateAndRotate(ps);
				ps.translate(-l.x / 16F, -l.y / 16F, -l.z / 16F);
			}
		}
		// 주로 쓰는 손의 무기만 기울임 (손잡이를 중심으로)
		if (s instanceof SwingStep st && (arm == HumanoidArm.LEFT) == (s.mainArm == HumanoidArm.LEFT)) {
			float[] v = STANCE.get(st.elementalweapons$id());
			if (v != null && v.length > 2 && Math.abs(v[2]) > 0.001F) {
				ps.translate(0, 0.625F, 0);
				ps.rotateDegrees(com.mojang.math.Axis.XP, (float) Math.toDegrees(v[2]));
				if (Math.abs(v[3]) > 0.001F) ps.rotateDegrees(com.mojang.math.Axis.ZP, (float) Math.toDegrees(v[3] * (s.mainArm == HumanoidArm.LEFT ? -1 : 1)));
				ps.translate(0, -0.625F, 0);
			}
		}
	}

	/**
	 * 무기별 대기 자세 (값은 자세 100% 기준 라디안).
	 * 주팔 x/y/z · 보조팔 x/y/z · 주팔꿈치 · 보조팔꿈치 · 상체 숙임 · 상체 비틀기 · 무릎 · 앞발 · 뒷발 · 고개 · 무기 기울기(+ 끝이 아래) · 무기 옆 기울기
	 */
	/** 대기 자세가 얼마나 들어갔는지 (0~1) — 지팡이 공중 부유 판단용 */
	public static float stanceAmount(HumanoidRenderState s) {
		if (!(s instanceof SwingStep st)) return 0;
		float[] v = STANCE.get(st.elementalweapons$id());
		return v == null || v.length < 5 ? 0 : v[4];
	}

	private record Stance(float mx, float my, float mz, float ox, float oy, float oz, float me, float oe,
			float lean, float twist, float knee, float lead, float back, float head, float tilt, float roll) {}

	private static Stance stanceOf(WeaponType t) {
		return switch (t) {
			// 검: 한 손 중단 자세, 칼끝을 살짝 세움
			case SWORD -> new Stance(-0.25F, 0, 0.05F, -0.3F, 0.3F, -0.08F, -0.6F, -0.85F, 0.05F, 0.1F, 0.18F, -0.18F, 0.12F, 0, -0.25F, 0);
			// 단검: 낮게 웅크리고 역수로 쥔 칼날을 아래로
			case DAGGER -> new Stance(-0.55F, -0.2F, 0.15F, -0.75F, 0.35F, -0.2F, -1.1F, -1.2F, 0.22F, 0.2F, 0.45F, -0.35F, 0.25F, -0.2F, 2.3F, 0);
			// 대검: 두 손으로 어깨에 걸쳐 멤
			case GREATSWORD -> new Stance(-1.25F, -0.35F, 0.2F, -1.0F, 0.75F, 0, -1.6F, -1.5F, 0.02F, -0.15F, 0.15F, -0.2F, 0.15F, 0, 1.45F, 0.35F);
			// 망치: 머리를 땅 쪽으로 늘어뜨려 끌듯이 듦
			case HAMMER -> new Stance(-0.05F, 0, 0.1F, -0.35F, 0.6F, 0, -0.2F, -0.6F, 0.12F, 0.1F, 0.3F, -0.25F, 0.2F, -0.1F, 1.05F, 0);
			// 낫: 날을 등 뒤로 비스듬히 높게 치켜듦
			case SCYTHE -> new Stance(-0.9F, -0.3F, 0.25F, -0.55F, 0.6F, -0.1F, -0.9F, -1.0F, 0.06F, -0.25F, 0.22F, -0.25F, 0.15F, 0, -0.9F, 0.4F);
			// 지팡이: 옆에 곧게 세워 짚음
			case STAFF -> new Stance(-0.12F, 0, 0.14F, -0.12F, 0, -0.14F, -0.35F, -0.35F, 0, 0, 0.05F, -0.06F, 0.04F, 0.05F, 0, 0);   // 지팡이는 손을 떠나 주변을 떠다님 → 빈손으로 편히 섬
			// 마법서: 펼친 책을 가슴 앞에 받쳐 듦
			case BOOK -> new Stance(-0.85F, 0.35F, 0, -0.85F, -0.35F, 0, -0.9F, -0.9F, 0.04F, 0, 0.08F, -0.1F, 0.05F, 0.12F, 0, 0);
			// 활: 아래로 늘어뜨려 들고 반대 손은 화살통 쪽
			case BOW -> new Stance(-0.15F, 0.1F, 0.08F, 0.25F, 0, -0.1F, -0.35F, -0.3F, 0, 0.12F, 0.1F, -0.12F, 0.08F, 0, 0.35F, 0);
			// 방패(왼손): 방패를 앞에 세워 막는 자세
			case SHIELD -> new Stance(-0.25F, 0, 0.05F, -0.9F, 0.6F, -0.1F, -0.6F, -1.0F, 0.06F, 0.1F, 0.2F, -0.2F, 0.12F, 0, -0.2F, 0);
			// 창: 상체를 숙이고 두 손을 낮게, 창끝을 아래로 겨눔
			case SPEAR -> new Stance(-0.5F, -0.15F, 0.08F, -0.85F, 0.55F, 0, -0.35F, -0.9F, 0.36F, 0.2F, 0.45F, -0.4F, 0.25F, -0.35F, 1.5F, 0);
			// 카타나: 두 손 중단 자세 (칼끝을 상대 눈높이로 세움), 무릎을 굽혀 낮게
			case GAUNTLET -> new Stance(-0.95F, -0.2F, 0.05F, -1.2F, 0.3F, -0.05F, -1.7F, -1.5F, 0.14F, 0.2F, 0.4F, -0.35F, 0.25F, -0.08F, 0, 0);
			// 마총: 허리께에서 총구를 비스듬히 아래로
			case GUN -> new Stance(-0.5F, -0.1F, 0.1F, -0.15F, 0.1F, -0.12F, -0.75F, -0.35F, 0.02F, 0.12F, 0.14F, -0.16F, 0.12F, 0, 1.2F, 0);
			// 시계바늘: 오른손으로 옆에 곧게 세워 짚고, 왼손은 가볍게 든 채 섬
			case CLOCK -> new Stance(-0.62F, 0.1F, 0.2F, -0.25F, 0.25F, -0.1F, -0.75F, -0.95F, 0, 0.05F, 0.06F, -0.08F, 0.06F, 0.03F, 0, 0);
			// 테서랙트: 한 손으로 허리 옆에 낮게 띄워 들고 왼손은 허공을 짚음
			case TESSERACT -> new Stance(-0.2F, -0.15F, 0.36F, -0.35F, -0.5F, 0.1F, -0.6F, -0.7F, 0, 0.12F, 0.1F, -0.1F, 0.08F, 0F, 0.75F, 0);
			// 시공의 열쇠: 칼끝을 비스듬히 뒤로 늘어뜨리고, 왼손은 허공의 시계를 돌리듯
			case KEY -> new Stance(-0.28F, 0.12F, 0.3F, -0.35F, 0.35F, -0.3F, -0.55F, -0.75F, 0.02F, 0.14F, 0.2F, -0.2F, 0.12F, 0F, 0.95F, 0);
			// 용아검: 한 손으로 비스듬히 늘어뜨리고 왼손은 발톱처럼 벌림
			case FANG -> new Stance(-0.3F, 0.15F, 0.25F, -0.55F, 0.35F, -0.35F, -0.45F, -0.9F, 0.1F, 0.18F, 0.3F, -0.28F, 0.2F, -0.05F, 0.9F, 0);
			case KATANA -> new Stance(-0.85F, 0.3F, 0, -0.95F, -0.45F, 0, -0.55F, -0.6F, 0.12F, 0.15F, 0.35F, -0.3F, 0.2F, 0, -0.75F, 0);
		};
	}

	// ------------------------------------------------------------------ 동작
	private static final Int2ObjectOpenHashMap<float[]> STANCE = new Int2ObjectOpenHashMap<>();

	private static float smooth(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

	private static boolean twoHanded(WeaponType t) {
		return t == WeaponType.GREATSWORD || t == WeaponType.HAMMER || t == WeaponType.SCYTHE || t == WeaponType.STAFF || t == WeaponType.SPEAR || t == WeaponType.KATANA;
	}

	public static void animate(HumanoidRenderState s, ModelPart head, ModelPart body, ModelPart rA, ModelPart lA, ModelPart rL, ModelPart lL, ModelPart[][] lowers) {
		if (lowers[0].length == 0 && lowers[2].length == 0) return;
		SwingStep st = s instanceof SwingStep x ? x : null;
		boolean player = st != null && st.elementalweapons$motion() != null && st.elementalweapons$motion()[2] >= 0.5F;
		boolean crouch = s.isCrouching, ride = s.isPassenger, swim = s.isVisuallySwimming || s.isFallFlying;

		WeaponType type = null; Element el = null;
		ItemStack held = s.rightHandItemStack;
		if (held != null && held.getItem() instanceof ElementalWeaponItem w) { type = w.type(); el = w.element(); }
		else if (held != null && held.getItem() instanceof TrainingWeaponItem w) type = w.type();
		boolean melee = type != null && type != WeaponType.BOW && type != WeaponType.BOOK && type != WeaponType.CLOCK;
		boolean caster = type == WeaponType.STAFF || type == WeaponType.BOOK || type == WeaponType.CLOCK;

		float rE = 0, lE = 0, rK = 0, lK = 0, rTw = 0, lTw = 0;
		float amt = Mth.clamp(s.walkAnimationSpeed, 0F, 1F), ph = s.walkAnimationPos * 0.6662F;

		// 걷기: 앞으로 내딛는 다리의 무릎이 굽혀지고, 앞으로 나간 팔의 팔꿈치가 더 굽혀짐
		if (player && !swim && !ride) {
			rK += amt * (0.1F + 0.85F * Math.max(0F, Mth.sin(ph)));
			lK += amt * (0.1F + 0.85F * Math.max(0F, -Mth.sin(ph)));
			rE -= amt * (0.15F + 0.4F * Math.max(0F, Mth.cos(ph)));
			lE -= amt * (0.15F + 0.4F * Math.max(0F, -Mth.cos(ph)));
			if (crouch) { rK += 0.35F; lK += 0.35F; rE -= 0.25F; lE -= 0.25F; }
		}
		if (ride) { rK += 1.25F; lK += 1.25F; rE -= 0.3F; lE -= 0.3F; }

		// 공격 시간
		float t0 = s.swingAnimation;
		if (st != null && st.elementalweapons$local())
			t0 = com.elementalweapons.client.fx.CombatFx.adjust(net.minecraft.client.Minecraft.getInstance().player, t0);
		float[] mv = st != null ? st.elementalweapons$move() : null;
		float mw = mv == null ? 0 : mv[Motion.W];
		boolean attacking = type != null && t0 > 0 && type != WeaponType.BOW && (mv == null || mv[Motion.SIZE] < 0.5F);   // 플레이어는 Motion
		float aw = !attacking ? 0 : t0 < 0.12F ? smooth(t0 / 0.12F) : t0 > 0.85F ? 1 - smooth((t0 - 0.85F) / 0.15F) : 1F;

		// 무기별 대기 자세 (부드럽게 들어가고 빠짐)
		float stance = 0;
		WeaponType st0 = type;
		ItemStack lh = s.leftHandItemStack;
		if (type == WeaponType.SWORD && lh != null && lh.getItem() instanceof ElementalWeaponItem lw && lw.type() == WeaponType.SHIELD) st0 = WeaponType.SHIELD;   // 검+방패
		Stance sd0 = st0 != null ? stanceOf(st0) : null;
		float[] sv = null;
		if (st != null) {
			float target = sd0 != null && player && !swim && !ride && !s.isUsingItem ? 1F - 0.6F * amt : 0F;
			sv = STANCE.computeIfAbsent(st.elementalweapons$id(), k -> new float[]{0, Float.NaN, 0, 0, 0});
			float dt = Float.isNaN(sv[1]) ? 20F : Mth.clamp(s.ageInTicks - sv[1], 0F, 20F);
			sv[1] = s.ageInTicks;
			sv[0] = Smooth.follow(sv[0], target, 0.12F, dt);
			stance = sv[0] * (1F - aw);
			stance *= 1F - mw;
			sv[4] = stance;
			if (STANCE.size() > 1024) STANCE.clear();
		}
		boolean rightMain = s.mainArm != HumanoidArm.LEFT;
		ModelPart main = rightMain ? rA : lA, off = rightMain ? lA : rA;
		float side = rightMain ? 1F : -1F;
		if (sv != null) { sv[2] = 0; sv[3] = 0; }
		if (stance > 0.001F && !crouch && sd0 != null) {
			Stance k = sd0;
			float br = Mth.sin(s.ageInTicks * 0.08F) * 0.04F;   // 숨쉬기
			main.xRot += (k.mx() + br * 0.5F) * stance; main.yRot += side * k.my() * stance; main.zRot += side * k.mz() * stance;
			off.xRot += (k.ox() + br * 0.5F) * stance; off.yRot += side * k.oy() * stance; off.zRot += side * k.oz() * stance;
			if (rightMain) { rE += (k.me() - br) * stance; lE += (k.oe() - br) * stance; } else { lE += (k.me() - br) * stance; rE += (k.oe() - br) * stance; }
			// 상체 숙임: 어깨를 중심으로 숙이고 다리는 뒤로 빠짐, 무릎을 굽힌 만큼 몸이 낮아짐
			float lean = k.lean() * stance, dip = k.knee() * stance * 1.6F;
			body.xRot += lean; body.yRot += side * k.twist() * stance;
			head.xRot += k.head() * stance;
			rL.z += 11F * Mth.sin(lean); lL.z += 11F * Mth.sin(lean);
			body.y += dip; head.y += dip; rA.y += dip; lA.y += dip; rL.y += dip * 0.6F; lL.y += dip * 0.6F;
			if (Math.abs(k.twist()) > 0.001F) {
				float b = body.yRot;
				rA.x = -Mth.cos(b) * 5F; rA.z = Mth.sin(b) * 5F;
				lA.x = Mth.cos(b) * 5F; lA.z = -Mth.sin(b) * 5F;
			}
			ModelPart lead = rightMain ? lL : rL, back = rightMain ? rL : lL;
			lead.xRot += k.lead() * stance; back.xRot += k.back() * stance;
			rK += k.knee() * stance; lK += k.knee() * stance;
			sv[2] = k.tilt() * stance; sv[3] = k.roll() * stance;
		}

		// 공격: 어깨 → 팔꿈치 → 손목 → 골반 → 무릎 이 시간차로 이어지는 채찍 동작
		if (attacking && !crouch) {
			int step = st != null ? st.elementalweapons$step() : 1;
			float tt = WeaponPoses.time(el, t0);
			float wind = tt < 0.25F ? smooth(tt / 0.25F) : tt < 0.42F ? 1 - smooth((tt - 0.25F) / 0.17F) : 0;
			float strike = tt < 0.25F ? 0 : tt < 0.45F ? smooth((tt - 0.25F) / 0.2F) : 1 - smooth((tt - 0.45F) / 0.4F);
			float follow = tt < 0.45F ? 0 : tt < 0.62F ? smooth((tt - 0.45F) / 0.17F) : 1 - smooth((tt - 0.62F) / 0.38F);
			float heavy = type == WeaponType.GREATSWORD || type == WeaponType.HAMMER ? 1F : type == WeaponType.SCYTHE ? 0.85F : type == WeaponType.DAGGER ? 0.55F : caster ? 0.45F : 0.7F;
			boolean spin = (type == WeaponType.DAGGER || type == WeaponType.SCYTHE) && step == 3 || type == WeaponType.SCYTHE && step == 4;
			boolean mainRight = rightMain ^ (type == WeaponType.DAGGER && step == 2);
			ModelPart m = mainRight ? rA : lA;
			float sd = mainRight ? 1F : -1F;
			// 어깨: 준비 때 들썩 뒤로, 타격 때 앞으로 뻗어 나감
			m.y -= 1.1F * wind * aw;
			m.z += (0.9F * wind - 1.6F * strike) * aw;
			// 팔꿈치: 준비 때 크게 접었다가 타격 순간 쭉 펴고, 마무리에서 다시 살짝 접힘
			float elbow = spin ? -0.25F : -(1.25F * wind + 0.08F * strike + 0.5F * follow) * (caster ? 0.6F : 1F);
			// 손목: 아래팔을 비틀어 칼끝이 늦게 따라오게 (준비 때 젖히고, 마무리에서 반대로 꺾임)
			float wrist = (0.55F * wind - 0.45F * follow) * sd;
			float offE;
			if (twoHanded(type) || spin) offE = elbow * 0.9F;
			else offE = -(0.9F + 0.4F * strike);   // 반대 팔: 몸 앞에서 접어 균형·방어
			if (mainRight) { rE += elbow * aw; lE += offE * aw; rTw += wrist * aw; lTw += (twoHanded(type) ? wrist : 0) * aw; }
			else { lE += elbow * aw; rE += offE * aw; lTw += wrist * aw; rTw += (twoHanded(type) ? wrist : 0) * aw; }
			// 골반: 상체 회전의 일부를 엉덩이가 따라감
			if (!spin) {
				float hy = Mth.clamp((Mth.wrapDegrees(body.yRot * 57.29578F) / 57.29578F) * 0.35F, -0.45F, 0.45F) * aw;
				rL.yRot += hy; lL.yRot += hy;
				rL.x = -Mth.cos(hy) * 1.9F; rL.z += Mth.sin(hy) * 1.9F;
				lL.x = Mth.cos(hy) * 1.9F; lL.z -= Mth.sin(hy) * 1.9F;
				body.zRot += sd * 0.09F * (strike - 0.6F * wind) * aw;
			}
			// 무릎: 준비 때 뒷발에 체중, 타격 때 앞발 무릎을 굽혀 체중을 싣고 뒷발로 밀어냄
			boolean leadLeft = mainRight;
			float leadK = (0.25F * wind + 0.75F * strike + 0.35F * follow) * heavy * aw;
			float backK = (0.45F * wind + 0.3F * strike) * heavy * aw;
			if (spin) { leadK = 0.35F * aw; backK = 0.35F * aw; }
			if (leadLeft) { lK += leadK; rK += backK; } else { rK += leadK; lK += backK; }
			ModelPart backLeg = leadLeft ? rL : lL;
			backLeg.xRot += 0.2F * strike * heavy * aw;
		}

		// 동작 클립 (스킬·점프·착지·맞음·대기 동작 64가지)
		float[] c = st != null ? st.elementalweapons$clip() : null;
		if (c != null) {
			body.xRot += c[PlayerClips.BX]; body.yRot += c[PlayerClips.BY]; body.zRot += c[PlayerClips.BZ];
			head.xRot += c[PlayerClips.HX]; head.yRot += c[PlayerClips.HY];
			rA.xRot += c[PlayerClips.RX]; rA.yRot += c[PlayerClips.RY] + c[PlayerClips.BY]; rA.zRot += c[PlayerClips.RZ];
			lA.xRot += c[PlayerClips.LX]; lA.yRot += c[PlayerClips.LY] + c[PlayerClips.BY]; lA.zRot += c[PlayerClips.LZ];
			rE += c[PlayerClips.RE]; lE += c[PlayerClips.LE];
			rL.xRot += c[PlayerClips.RL]; lL.xRot += c[PlayerClips.LL];
			rK += c[PlayerClips.RK]; lK += c[PlayerClips.LK];
			float dip = c[PlayerClips.DIP];
			body.y += dip; head.y += dip; rA.y += dip; lA.y += dip;
			if (Math.abs(c[PlayerClips.BY]) > 0.001F) {
				float b = body.yRot;
				rA.x = -Mth.cos(b) * 5F; rA.z = Mth.sin(b) * 5F;
				lA.x = Mth.cos(b) * 5F; lA.z = -Mth.sin(b) * 5F;
			}
		}
		// 바이올린 연주 자세 (어둠 마법사 궁극기): 왼손은 목을 받치고 턱 밑에 끼움, 오른손은 활을 긋는 움직임
		float vp = st != null ? com.elementalweapons.client.fx.ViolinFx.pose(st.elementalweapons$id(), 0F) : 0F;
		if (vp > 0.001F) {
			boolean rm = s.mainArm != HumanoidArm.LEFT;
			ModelPart bowA = rm ? rA : lA, holdA = rm ? lA : rA;
			float sd = rm ? 1F : -1F;
			float stroke = Mth.sin(s.ageInTicks * 0.21F);   // 활을 밀고 당김
			holdA.xRot = Mth.lerp(vp, holdA.xRot, -1.35F); holdA.yRot = Mth.lerp(vp, holdA.yRot, sd * 0.62F); holdA.zRot = Mth.lerp(vp, holdA.zRot, -sd * 0.05F);
			bowA.xRot = Mth.lerp(vp, bowA.xRot, -0.95F + 0.08F * stroke); bowA.yRot = Mth.lerp(vp, bowA.yRot, -sd * (0.25F + 0.45F * stroke)); bowA.zRot = Mth.lerp(vp, bowA.zRot, sd * 0.25F);
			float bowE = -0.95F + 0.55F * stroke, holdE = -1.05F;
			if (rm) { rE = Mth.lerp(vp, rE, bowE); lE = Mth.lerp(vp, lE, holdE); } else { lE = Mth.lerp(vp, lE, bowE); rE = Mth.lerp(vp, rE, holdE); }
			head.zRot = Mth.lerp(vp, head.zRot, sd * 0.32F); head.xRot = Mth.lerp(vp, head.xRot, 0.28F); head.yRot = Mth.lerp(vp, head.yRot, sd * 0.15F);
			body.yRot = Mth.lerp(vp, body.yRot, sd * 0.12F * (1 + 0.3F * stroke));
		}
		if (mw > 0.001F) {
			float[] low = {rE, lE, rK, lK, rTw, lTw};
			MotionRig.apply(mv, amt, head.xRot, swim || ride, head, body, rA, lA, rL, lL, low);
			rE = low[0]; lE = low[1]; rK = low[2]; lK = low[3]; rTw = low[4]; lTw = low[5];
			if (sv != null) { sv[2] += mv[Motion.WX] * mw; sv[3] += mv[Motion.WZ] * mw; }
		}
		rE = Mth.clamp(rE, -2.3F, 0.05F); lE = Mth.clamp(lE, -2.3F, 0.05F);
		rK = Mth.clamp(rK, 0F, 2.1F); lK = Mth.clamp(lK, 0F, 2.1F);
		for (ModelPart p : lowers[0]) { p.xRot = rE; p.yRot = rTw; }
		for (ModelPart p : lowers[1]) { p.xRot = lE; p.yRot = lTw; }
		for (ModelPart p : lowers[2]) p.xRot = rK;
		for (ModelPart p : lowers[3]) p.xRot = lK;
		// 블록벤치로 만든 플레이어 동작 (있는 번호만)
		if (player && st != null) Secondary.player(st.elementalweapons$id(), s.ageInTicks, s.bodyRot, amt, 1F - mw, body, head, rA, lA, lowers[0], lowers[1]);
		if (c != null && player) {
			int ci = (int) c[PlayerClips.INFO], pi = (int) c[PlayerClips.INFO + 2];
			java.util.function.Function<String, ModelPart[]> parts = n -> switch (n) {
				case "head" -> new ModelPart[]{head}; case "body" -> new ModelPart[]{body};
				case "right_arm" -> new ModelPart[]{rA}; case "left_arm" -> new ModelPart[]{lA};
				case "right_leg" -> new ModelPart[]{rL}; case "left_leg" -> new ModelPart[]{lL};
				case "right_forearm" -> lowers[0]; case "left_forearm" -> lowers[1];
				case "right_shin" -> lowers[2]; case "left_shin" -> lowers[3];
				default -> null;
			};
			if (ci >= 0) { var a = BbAnimations.get("player", ci); if (a != null) a.apply(parts, c[PlayerClips.INFO + 1], 1); }
			if (pi >= 0) { var a = BbAnimations.get("player", pi); if (a != null) a.apply(parts, c[PlayerClips.INFO + 3], c[PlayerClips.INFO + 4]); }
		}
	}
}
