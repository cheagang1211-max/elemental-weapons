package com.elementalweapons.client.fx;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.client.anim.SwingTracker;
import com.elementalweapons.client.anim.WeaponPoses;
import com.elementalweapons.item.Element;
import com.elementalweapons.item.ElementalWeaponItem;
import com.elementalweapons.item.TrainingWeaponItem;
import com.elementalweapons.item.WeaponType;
import com.elementalweapons.spell.CombatFxNet;

/**
 * 전투 연출 (클라이언트)
 *  ① 검기 궤적 — 휘두르는 칼끝이 지나간 자리에 빛의 띠 (속성 색 + 하얀 심)
 *  ② 잔상 — 순간 이동·빠른 돌진 때 지나온 자리에 빛나는 몸의 잔상
 *  ③ 타격감 — 내 공격이 맞는 순간 동작이 아주 짧게 멈칫(히트스톱) + 화면 흔들림 + 시야 펀치
 *  ④ 큰 충격 화면 흔들림 (서버 신호), 돌진할 때 시야가 살짝 넓어짐
 *  ⑤ 궁극기 연출 — 3인칭 카메라 (검은 띠·확대는 없음)
 *  설정: config/elementalweapons-client.properties (trails / afterimage / shake / cinematic = true/false)
 */
public final class CombatFx {
	/** 테스트 촬영용 고정 카메라 (평소 null) */
	public static net.minecraft.world.phys.Vec3 debugCamPos; public static float debugCamYaw, debugCamPitch;

	private CombatFx() {}

	// ---------------------------------------------------------------- 설정
	public static boolean DEBUG = false, DEBUG_TYPE = false, LOG = false;
	private static int dbgN;
	public static boolean TRAILS = true, AFTERIMAGE = true, SHAKE = true, CINEMATIC = true, GUIDE = true, HUD = true;

	private static void loadConfig() {
		Path f = FabricLoader.getInstance().getConfigDir().resolve("elementalweapons-client.properties");
		Properties p = new Properties();
		try {
			if (Files.exists(f)) try (Reader r = Files.newBufferedReader(f)) { p.load(r); }
			TRAILS = !"false".equals(p.getProperty("trails"));
			AFTERIMAGE = !"false".equals(p.getProperty("afterimage"));
			SHAKE = !"false".equals(p.getProperty("shake"));
			CINEMATIC = !"false".equals(p.getProperty("cinematic"));
			GUIDE = !"false".equals(p.getProperty("guide")); HUD = !"false".equals(p.getProperty("hud"));
			p.setProperty("trails", "" + TRAILS); p.setProperty("afterimage", "" + AFTERIMAGE);
			p.setProperty("shake", "" + SHAKE); p.setProperty("cinematic", "" + CINEMATIC); p.setProperty("guide", "" + GUIDE); p.setProperty("hud", "" + HUD);
			try (Writer w = Files.newBufferedWriter(f)) { p.store(w, "Elemental Weapons 연출 설정 (true = 켜기, false = 끄기) - trails 검기 궤적, afterimage 잔상, shake 화면 흔들림/히트스톱, cinematic 궁극기 영화 연출"); }
		} catch (IOException e) { ElementalWeaponsMod.LOGGER.warn("[연출] 설정 파일을 읽지 못함", e); }
	}

	/** 메뉴에서 바꾼 설정을 파일에 남김 */
	public static void saveConfig() {
		Properties p = new Properties();
		p.setProperty("trails", "" + TRAILS); p.setProperty("afterimage", "" + AFTERIMAGE); p.setProperty("shake", "" + SHAKE);
		p.setProperty("cinematic", "" + CINEMATIC); p.setProperty("guide", "" + GUIDE); p.setProperty("hud", "" + HUD);
		try (Writer w = Files.newBufferedWriter(FabricLoader.getInstance().getConfigDir().resolve("elementalweapons-client.properties"))) { p.store(w, "Elemental Weapons 연출 설정 (게임 메뉴 → 연출·편의)"); }
		catch (IOException e) { ElementalWeaponsMod.LOGGER.warn("[연출] 설정을 저장하지 못함", e); }
	}

	// ---------------------------------------------------------------- 무기 판별
	record Held(WeaponType type, Element el) {}

	static Held held(LivingEntity e) {
		ItemStack st = e.getMainHandItem();
		if (st.getItem() instanceof ElementalWeaponItem w) return new Held(w.type(), w.element());
		if (st.getItem() instanceof TrainingWeaponItem t) return new Held(t.type(), null);
		return null;
	}

	static boolean melee(WeaponType t) { return t != WeaponType.BOW && t != WeaponType.BOOK && t != WeaponType.SHIELD && t != WeaponType.GUN && t != WeaponType.CLOCK; }

	static int hue(Held h) { return h.type() == WeaponType.KEY ? com.elementalweapons.skill.AeonArts.TEAL : h.type() == WeaponType.TESSERACT ? com.elementalweapons.skill.SpaceArts.VIOLET : h.type() == WeaponType.FANG ? com.elementalweapons.skill.DragonArts.EMBER : color(h.el()); }
	static int color(Element el) { return el == null ? 0xFFF6E0 : el.color; }

	// ---------------------------------------------------------------- ③ 히트스톱
	private static boolean pendingHit;
	private static long freezeUntil;          // System.nanoTime
	private static float frozenT;
	private static int hitPower;              // 1 가벼움 ~ 3 무거움

	/** 지금 히트스톱으로 멈춰 있는지 */
	public static boolean frozen() { return System.nanoTime() < freezeUntil; }

	/** 내 캐릭터의 휘두르기 진행도에 히트스톱을 반영 */
	public static float adjust(LivingEntity e, float t) {
		Minecraft mc = Minecraft.getInstance();
		if (e != mc.player || !SHAKE) return t;
		long now = System.nanoTime();
		if (now < freezeUntil) return frozenT;
		if (pendingHit && t >= 0.4F && t < 0.75F) {
			pendingHit = false;
			frozenT = t;
			freezeUntil = now + (40L + hitPower * 30L) * 1_000_000L;
			shake(0.18F + hitPower * 0.1F, 5 + hitPower * 2);
			fovPunch = Math.max(fovPunch, 0.025F + hitPower * 0.012F);
			return t;
		}
		if (t <= 0 || t > 0.9F) pendingHit = false;
		return t;
	}

	// ---------------------------------------------------------------- ④ 흔들림·시야
	private static float shakePower; private static int shakeTicks, shakeTotal;
	private static float fovPunch;

	public static void shake(float power, int ticks) {
		if (!SHAKE) return;
		if (power * ticks >= shakePower * shakeTicks) { shakePower = power; shakeTicks = ticks; shakeTotal = ticks; }
	}

	/** 시야를 순간 넓힘 (총 반동 등) */
	public static void punch(float k) { if (SHAKE) fovPunch = Math.max(fovPunch, k); }

	/** Camera.update 끝에서 (mixin): 흔들림 각도 [yaw, pitch] */
	public static float[] cameraShake(float partial) {
		float[] kick = swingKick(partial);
		if (shakeTicks <= 0 || shakeTotal <= 0) return kick;
		float left = (shakeTicks - partial) / shakeTotal;
		if (left <= 0) return kick;
		float a = shakePower * left * left * 2.4F;
		double t = (System.nanoTime() / 1.0E9) * 38.0;
		return new float[]{(float) (Math.sin(t) * 0.7 + Math.sin(t * 2.3 + 1) * 0.3) * a + (kick == null ? 0 : kick[0]), (float) (Math.sin(t * 1.7 + 2) * 0.7 + Math.sin(t * 3.1) * 0.3) * a + (kick == null ? 0 : kick[1])};
	}

	/** 1인칭: 휘두르는 방향으로 화면이 살짝 따라감 [yaw, pitch] — 조준은 그대로 */
	private static float[] swingKick(float partial) {
		Minecraft mc = Minecraft.getInstance();
		if (!SHAKE || mc.player == null || !mc.options.getCameraType().isFirstPerson()) return null;
		Held h = held(mc.player);
		float t = h == null ? 0 : mc.player.getSwingAnimation(partial);
		if (t <= 0) return null;
		return WeaponPoses.cameraKick(h.type(), h.el(), SwingTracker.step(mc.player), adjust(mc.player, t));
	}

	/** Camera.calculateFov 결과에 곱함 (mixin) */
	public static float fovMul() {
		return 1F + fovPunch;
	}

	// ---------------------------------------------------------------- 밤처럼 어두워지는 하늘 (엑스칼리버)
	private static int nightTicks, nightTotal, nightAfter, nightTint;
	/** 밤하늘에 물들일 색 (0 = 없음) */
	public static int nightTint() { return nightTint; }
	/** 0~1: 하늘·안개·바깥빛을 얼마나 어둡게 할지 (천천히 들어가고 천천히 빠짐) */
	public static float night(float partial) {
		if (nightTicks <= 0 || nightTotal <= 0) return 0;
		float age = nightTotal - nightTicks + partial, left = nightTicks - partial;
		return smooth01(Math.min(1F, Math.min(age / 18F, left / 30F)));
	}
	/** 밤 연출이 끝난 직후 몇 틱은 빛 지도를 다시 계산하게 함 */
	public static boolean nightDirty() { return nightTicks > 0 || nightAfter > 0; }
	private static float smooth01(float x) { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); }

	// ---------------------------------------------------------------- ⑤ 궁극기 영화 연출
	private static int cineTicks;
	private static CameraType cinePrev;

	private static void startCine(int ticks) {
		if (!CINEMATIC) return;
		Minecraft mc = Minecraft.getInstance();
		if (cineTicks <= 0) cinePrev = mc.options.getCameraType();
		cineTicks = ticks;
		mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
	}

	// ---------------------------------------------------------------- ② 잔상
	private record Ghost(Vec3 pos, float yaw, int color, long born, int life) {}
	private static final List<Ghost> GHOSTS = new ArrayList<>();
	private static final Map<Integer, Vec3> LAST = new HashMap<>();

	private static void trackGhosts(Minecraft mc) {
		if (!AFTERIMAGE || mc.level == null) return;
		long now = mc.level.getGameTime();
		for (AbstractClientPlayer p : mc.level.players()) {
			Vec3 cur = p.position(), prev = LAST.put(p.getId(), cur);
			if (prev == null || p.isPassenger() || p.isSpectator()) continue;
			double d = cur.distanceTo(prev);
			Held h = held(p);
			int col = h == null ? 0xBFE8FF : hue(h);
			if (d > 2.2 && d < 40) {   // 순간 이동: 떠난 자리부터 도착 직전까지 잔상 여러 개
				int n = Math.min(5, (int) (d / 1.6));
				for (int i = 0; i < n; i++) GHOSTS.add(new Ghost(prev.lerp(cur, i / (double) (n + 0.5)), p.yBodyRot, col, now, 9 + i));
			} else if (d > 0.75 && (now & 1) == 0) {   // 빠른 돌진
				GHOSTS.add(new Ghost(prev, p.yBodyRot, col, now, 7));
			}
			// 내 캐릭터 돌진: 시야가 살짝 넓어짐
			if (p == mc.player && d > 0.75 && d < 2.2) fovPunch = Math.max(fovPunch, Math.min(0.09F, (float) (d - 0.6) * 0.06F));
		}
		GHOSTS.removeIf(g -> now - g.born > g.life);
		if (GHOSTS.size() > 120) GHOSTS.subList(0, GHOSTS.size() - 120).clear();
		if (LAST.size() > 200) LAST.clear();
	}

	// ---------------------------------------------------------------- 매 틱
	private static void tick(Minecraft mc) {
		if (shakeTicks > 0) shakeTicks--;
		fovPunch *= 0.8F;
		if (fovPunch < 0.002F) fovPunch = 0;
		if (nightTicks > 0) { nightTicks--; if (nightTicks == 0) nightAfter = 5; }
		else if (nightAfter > 0) nightAfter--;
		if (cineTicks > 0) {
			cineTicks--;
			if (cineTicks == 0 && cinePrev != null) { mc.options.setCameraType(cinePrev); cinePrev = null; }
		}
		trackGhosts(mc);
		SkillVfx.tick(mc);
		com.elementalweapons.client.anim.BbAnimations.clientTick();
	}

	public static void initialize() {
		com.elementalweapons.client.anim.BbAnimations.ensureDir();
		loadConfig();
		ClientTickEvents.END_CLIENT_TICK.register(CombatFx::tick);
		LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> {
			try { render(ctx.poseStack(), ctx.submitNodeCollector()); }
			catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[연출] 그리기 오류", t); TRAILS = false; AFTERIMAGE = false; }
		});
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity) {
				Held h = held(player);
				if (h != null && melee(h.type())) {
					pendingHit = true;
					hitPower = switch (h.type()) { case DAGGER -> 1; case GREATSWORD, HAMMER -> 3; default -> 2; };
				}
			}
			return InteractionResult.PASS;
		});
		ClientPlayNetworking.registerGlobalReceiver(CombatFxNet.Shake.TYPE, (p, ctx) -> shake(p.power(), p.ticks()));
		ClientPlayNetworking.registerGlobalReceiver(CombatFxNet.Cine.TYPE, (p, ctx) -> startCine(p.ticks()));
		ClientPlayNetworking.registerGlobalReceiver(CombatFxNet.Night.TYPE, (p, ctx) -> { nightTicks = p.ticks(); nightTotal = p.ticks(); nightTint = p.tint(); });
		ClientPlayNetworking.registerGlobalReceiver(CombatFxNet.Violin.TYPE, (p, ctx) -> com.elementalweapons.client.fx.ViolinFx.start(p.entity(), p.ticks()));
		ClientPlayNetworking.registerGlobalReceiver(CombatFxNet.Vfx.TYPE, (p, ctx) -> SkillVfx.receive(p));
	}

	// ================================================================ 그리기
	private static void render(PoseStack ps, net.minecraft.client.renderer.SubmitNodeCollector out) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		var cam = mc.gameRenderer.mainCamera();
		Vec3 c = cam.position();
		float partial = cam.getCameraEntityPartialTicks(mc.getDeltaTracker());
		List<float[]> quads = new ArrayList<>();   // 빛나는 것 (더하기 혼합) {x,y,z, r,g,b,a} × 4
		SOLID.clear();                              // 밝은 배경에서도 보이는 것 (반투명)
		if (TRAILS) for (AbstractClientPlayer p : mc.level.players()) {
			if (p.distanceToSqr(c) > 64 * 64 || p.isInvisible()) continue;
			boolean fp = p == mc.player && mc.options.getCameraType().isFirstPerson();
			if (fp) trail(p, partial, c, quads);
			else sampledTrail(p, c, quads);
		}
		if (AFTERIMAGE && !GHOSTS.isEmpty()) {
			float now = mc.level.getGameTime() + partial;
			for (Ghost g : GHOSTS) {
				float age = (now - g.born) / g.life;
				if (age < 0 || age > 1 || g.pos.add(0, 1, 0).distanceToSqr(c) < 9) continue;   // 화면을 덮는 바로 앞 잔상은 뺌
				ghost(g.pos.subtract(c), g.yaw, g.color, 0.55F * (1 - age) * (1 - age), SOLID);
				ghost(g.pos.subtract(c), g.yaw, g.color, 0.5F * (1 - age), quads);
			}
		}
		if (DEBUG) for (var en : SAMPLES.entrySet()) if (!en.getValue().isEmpty()) {   // 시험: 마지막 칼끝 표시
			Sample sm = en.getValue().peekLast();
			for (Vec3 pnt : new Vec3[]{sm.tip.subtract(c), sm.base.subtract(c)}) {
				quad(SOLID, pnt.add(-0.08, -0.08, 0), pnt.add(0.08, -0.08, 0), pnt.add(0.08, 0.08, 0), pnt.add(-0.08, 0.08, 0), ORIGIN == 0 ? 0xFF2020 : 0x20FF20, 1, 1, 1, 1);
				quad(SOLID, pnt.add(0, -0.08, -0.08), pnt.add(0, -0.08, 0.08), pnt.add(0, 0.08, 0.08), pnt.add(0, 0.08, -0.08), ORIGIN == 0 ? 0xFF2020 : 0x20FF20, 1, 1, 1, 1);
			}
		}
		if (DEBUG && false) {   // 시험: 카메라 앞 3칸에 빨간 사각형
			Vec3 f = Vec3.directionFromRotation(cam.xRot(), cam.yRot()).scale(3);
			quad(quads, f.add(-0.5, -0.5, 0), f.add(0.5, -0.5, 0), f.add(0.5, 0.5, 0), f.add(-0.5, 0.5, 0), 0xFF2020, 0.9F, 0.9F, 0.9F, 0.9F);
			if ((++dbgN % 60) == 0) ElementalWeaponsMod.LOGGER.info("[연출] 사각형 {}개, 잔상 {}", quads.size(), GHOSTS.size());
		}
		SkillVfx.render(c, mc.level.getGameTime() + partial, quads, SOLID);
		if (!SOLID.isEmpty()) {
			List<float[]> solid = new ArrayList<>(SOLID);
			out.submitCustomGeometry(ps, RenderTypes.debugQuads(), (pose, vc) -> { for (float[] q : solid) both(vc, pose, q); });
		}
		if (quads.isEmpty()) return;
		out.order(1).submitCustomGeometry(ps, DEBUG_TYPE ? RenderTypes.debugQuads() : RenderTypes.lightning(), (pose, vc) -> {
			for (float[] q : quads) both(vc, pose, q);
		});
	}

	private static final List<float[]> SOLID = new ArrayList<>();

	/** 길이가 29면 앞뒤 두 면을 한 배열로 (메모리 절반) */
	private static void both(VertexConsumer vc, PoseStack.Pose pose, float[] q) {
		for (int i = 0; i < 4; i++) vtx(vc, pose, q, i);
		if (q.length == 29) for (int i = 3; i >= 0; i--) vtx(vc, pose, q, i);
	}

	private static void vtx(VertexConsumer vc, PoseStack.Pose pose, float[] q, int i) {
		int o = i * 7;
		vc.addVertex(pose, q[o], q[o + 1], q[o + 2]).setColor(q[o + 3], q[o + 4], q[o + 5], q[o + 6]);
	}

	/** 사각형 하나 (앞뒤 두 면) */
	private static void quad(List<float[]> out, Vec3 a, Vec3 b, Vec3 cc, Vec3 d, int rgb, float aa, float ab, float ac, float ad) {
		float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, bl = (rgb & 255) / 255F;
		Vec3[] v = {a, b, cc, d}; float[] al = {aa, ab, ac, ad};
		float[] q = new float[28], q2 = new float[28];
		for (int i = 0; i < 4; i++) {
			put(q, i, v[i], r, g, bl, al[i]);
			put(q2, i, v[3 - i], r, g, bl, al[3 - i]);
		}
		out.add(q); out.add(q2);
	}

	private static void put(float[] q, int i, Vec3 v, float r, float g, float b, float a) {
		int o = i * 7;
		q[o] = (float) v.x; q[o + 1] = (float) v.y; q[o + 2] = (float) v.z; q[o + 3] = r; q[o + 4] = g; q[o + 5] = b; q[o + 6] = Mth.clamp(a, 0, 1);
	}

	// ---------------------------------------------------------------- ① 검기 궤적 — 실제 칼끝 따라가기
	/** 칼날 위 두 점 (아이템 모델 좌표, 1칸 = 16): [손잡이 쪽 y, 칼끝 y, 칼끝 x] — 낫은 휘어진 날 끝 */
	private static float[] bladePoints(WeaponType t) {
		return switch (t) {
			case SWORD -> new float[]{12, 28.5F, 8};
			case GREATSWORD -> new float[]{11, 29.5F, 8};
			case HAMMER -> new float[]{24, 31, 8};
			case DAGGER -> new float[]{12, 24, 8};
			case SCYTHE -> new float[]{24, 19, -2};
			case STAFF -> new float[]{24, 30.5F, 8};
			case SPEAR -> new float[]{22, 31.5F, 8};
			case KATANA -> new float[]{11.5F, 30F, 8};
			case FANG -> new float[]{11, 30F, 8};
			case TESSERACT -> new float[]{20, 28F, 8};
			case KEY -> new float[]{12, 32F, 9};
			default -> null;
		};
	}

	private record Sample(long nano, Vec3 base, Vec3 tip, float t) {}
	private static final Map<Integer, java.util.ArrayDeque<Sample>> SAMPLES = new HashMap<>();
	private static int curId = -1; private static WeaponType curType;
	/** 아이템 모델 원점 보정 (시험으로 확인한 값) */
	public static float ORIGIN = 0F;

	public static void beginItem(int id, ItemStack st) {
		curId = -1; curType = null;
		if (!TRAILS || id < 0) return;
		WeaponType t = st.getItem() instanceof ElementalWeaponItem w ? w.type() : st.getItem() instanceof TrainingWeaponItem tw ? tw.type() : null;
		if (t == null || bladePoints(t) == null) return;
		curId = id; curType = t;
	}

	public static void endItem() { curId = -1; curType = null; }

	public static void sampleItem(org.joml.Matrix4f m) {
		if (curId < 0) return;
		int id = curId; WeaponType t = curType;
		curId = -1;   // 겹친 모델층은 한 번만
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		var e = mc.level.getEntity(id);
		if (!(e instanceof LivingEntity le)) return;
		var cam = mc.gameRenderer.mainCamera();
		float partial = cam.getCameraEntityPartialTicks(mc.getDeltaTracker());
		float sw = le instanceof net.minecraft.world.entity.player.Player pl ? com.elementalweapons.client.anim.Motion.trail(pl) : le.getSwingAnimation(partial);
		java.util.ArrayDeque<Sample> q = SAMPLES.computeIfAbsent(id, k -> new java.util.ArrayDeque<>());
		long now = System.nanoTime();
		if (!q.isEmpty() && now - q.peekLast().nano < 2_000_000L) return;
		float[] b = bladePoints(t);
		Vec3 c = cam.position();
		Vec3 base = c.add(xf(m, b[2] == 8 ? 8 : (8 + b[2]) / 2, b[0], 8)), tip = c.add(xf(m, b[2], b[1], 8));
		q.addLast(new Sample(now, base, tip, sw));
		while (q.size() > 40 || (!q.isEmpty() && now - q.peekFirst().nano > 400_000_000L)) q.pollFirst();
		if (SAMPLES.size() > 100) SAMPLES.clear();
	}

	private static Vec3 xf(org.joml.Matrix4f m, float x, float y, float z) {
		org.joml.Vector4f v = new org.joml.Vector4f(x / 16F - ORIGIN, y / 16F - ORIGIN, z / 16F - ORIGIN, 1F).mul(m);
		return new Vec3(v.x, v.y, v.z);
	}

	private static Vec3 cat(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, double u) {
		double u2 = u * u, u3 = u2 * u;
		return p1.scale(2).add(p2.subtract(p0).scale(u)).add(p0.scale(2).subtract(p1.scale(5)).add(p2.scale(4)).subtract(p3).scale(u2))
				.add(p1.scale(3).subtract(p0).subtract(p2.scale(3)).add(p3).scale(u3)).scale(0.5);
	}

	/** 실제 칼끝 기록으로 그리는 궤적. 그린 게 없으면 false */
	private static boolean sampledTrail(AbstractClientPlayer p, Vec3 cam, List<float[]> out) {
		java.util.ArrayDeque<Sample> q = SAMPLES.get(p.getId());
		if (q == null || q.size() < 2) return false;
		Held h = held(p);
		if (h == null || !melee(h.type())) return false;
		long now = System.nanoTime();
		List<Sample> ss = new ArrayList<>();
		for (Sample s0 : q) if (now - s0.nano < 240_000_000L && s0.t > 0.2F && s0.t < 0.92F) ss.add(s0);
		if (ss.size() < 2) return ss.size() == 1 || !q.isEmpty() && now - q.peekLast().nano < 100_000_000L;
		int col = hue(h);
		List<Vec3> bs = new ArrayList<>(), ts = new ArrayList<>(); List<Float> al = new ArrayList<>();
		for (int i = 0; i < ss.size() - 1; i++) {
			Sample a0 = ss.get(Math.max(0, i - 1)), a1 = ss.get(i), a2 = ss.get(i + 1), a3 = ss.get(Math.min(ss.size() - 1, i + 2));
			int sub = 6;
			for (int k = 0; k < sub; k++) {
				double u = k / (double) sub;
				bs.add(cat(a0.base, a1.base, a2.base, a3.base, u).subtract(cam));
				ts.add(cat(a0.tip, a1.tip, a2.tip, a3.tip, u).subtract(cam));
				long nn = (long) Mth.lerp(u, a1.nano, a2.nano);
				al.add((float) Math.pow(Mth.clamp(1 - (now - nn) / 240_000_000.0, 0, 1), 1.6));
			}
		}
		Sample last = ss.get(ss.size() - 1);
		bs.add(last.base.subtract(cam)); ts.add(last.tip.subtract(cam)); al.add((float) Math.pow(Mth.clamp(1 - (now - last.nano) / 240_000_000.0, 0, 1), 1.6));
		ribbon(bs, ts, al, col, out);
		return true;
	}

	/** 칼날이 쓸고 간 띠 + 하얀 심 + 바깥 번짐 */
	private static void ribbon(List<Vec3> bs, List<Vec3> ts, List<Float> al, int col, List<float[]> out) {
		for (int i = 1; i < ts.size(); i++) {
			Vec3 pi = bs.get(i - 1), po = ts.get(i - 1), in = bs.get(i), o = ts.get(i);
			float a0 = al.get(i - 1), a1 = al.get(i);
			if (a0 <= 0.01F && a1 <= 0.01F) continue;
			Vec3 r0 = po.subtract(pi).normalize(), r1 = o.subtract(in).normalize();
			Vec3 pt = po.add(r0.scale(0.04)), tip = o.add(r1.scale(0.04));
			quad(out, pi, po, o, in, col, a0 * 0.1F, a0 * 0.85F, a1 * 0.85F, a1 * 0.1F);
			quad(SOLID, pi, po, o, in, col, 0, a0 * 0.4F, a1 * 0.4F, 0);
			Vec3 up0 = r0.cross(o.subtract(po)).normalize().scale(0.06), up1 = up0;
			if (!Double.isFinite(up0.x)) { up0 = new Vec3(0, 0.06, 0); up1 = up0; }
			quad(SOLID, pt.subtract(up0), pt.add(up0), tip.add(up1), tip.subtract(up1), 0xFFFFFF, a0 * 0.9F, a0 * 0.9F, a1 * 0.9F, a1 * 0.9F);
			quad(SOLID, pt.subtract(r0.scale(0.07)), pt.add(r0.scale(0.07)), tip.add(r1.scale(0.07)), tip.subtract(r1.scale(0.07)), 0xFFFFFF, a0 * 0.9F, a0 * 0.9F, a1 * 0.9F, a1 * 0.9F);
			quad(out, po, pt.add(r0.scale(0.2)), tip.add(r1.scale(0.2)), o, col, a0 * 0.5F, 0, 0, a1 * 0.5F);
		}
	}

	// ---------------------------------------------------------------- ① 검기 궤적 (1인칭: 계산된 호)
	/** 궤적 모양: mode 0 수평(roll 기울임) · 1 수직 · 2 찌르기, a0→a1(도), 반지름, 중심 높이 */
	private record Arc(int mode, float a0, float a1, float roll, float r, float cy) {}

	private static Arc arc(WeaponType t, int step) {
		if (step == 5) {
			if (t == WeaponType.SPEAR) return new Arc(1, 120, -45, 0, 2.8F, 1.3F);
			step = 3;
		}
		if (step == 4) {
			Arc sp = switch (t) {
				case SWORD -> new Arc(1, 115, -35, 0, 1.9F, 1.3F);
				case GREATSWORD -> new Arc(1, 115, -50, 0, 2.6F, 1.3F);
				case HAMMER -> new Arc(1, 120, -55, 0, 2.3F, 1.3F);
				case SCYTHE -> new Arc(0, -90, 630, 6, 2.6F, 0.85F);
				default -> null;
			};
			if (sp != null) return sp;
			step = 3;
		}
		return switch (t) {
			case SWORD -> step == 1 ? new Arc(0, 10, 175, 38, 1.75F, 1.25F) : step == 2 ? new Arc(0, 172, 8, 32, 1.75F, 1.15F) : new Arc(2, 0.45F, 2.3F, 0, 0, 1.3F);
			case GREATSWORD -> step == 1 ? new Arc(0, -25, 205, 18, 2.4F, 1.15F) : step == 2 ? new Arc(0, 205, -25, -16, 2.4F, 1.15F) : new Arc(1, 118, -45, 0, 2.5F, 1.3F);
			case HAMMER -> step == 1 ? new Arc(0, -15, 195, 14, 2.2F, 1.1F) : step == 2 ? new Arc(1, -55, 115, 0, 2.2F, 1.2F) : new Arc(1, 120, -50, 0, 2.3F, 1.3F);
			case DAGGER -> step == 1 ? new Arc(2, 0.4F, 1.6F, 0, 0, 1.3F) : step == 2 ? new Arc(0, 160, 15, -22, 1.25F, 1.25F) : new Arc(0, -90, 270, 0, 1.35F, 1.1F);
			case SCYTHE -> step == 1 ? new Arc(0, -35, 215, 16, 2.7F, 0.85F) : step == 2 ? new Arc(0, 200, -20, -42, 2.5F, 1.2F) : new Arc(0, -90, 270, 5, 2.7F, 0.95F);
			case STAFF -> step == 1 ? new Arc(2, 0.4F, 2.0F, 0, 0, 1.3F) : step == 2 ? new Arc(0, 25, 155, 14, 1.7F, 1.2F) : new Arc(1, 115, -25, 0, 1.9F, 1.3F);
			case SPEAR -> step == 1 ? new Arc(2, 0.5F, 2.8F, 0, 0, 1.3F) : step == 2 ? new Arc(1, -60, 115, 0, 2.5F, 1.2F) : new Arc(2, 0.4F, 3.2F, 0, 0, 1.3F);
			case KEY -> step == 1 ? new Arc(0, 150, -20, 40, 2.4F, 1.1F) : step == 2 ? new Arc(0, -30, 165, -18, 2.5F, 1.1F) : new Arc(0, 100, -80, 88, 2.8F, 1.1F);
			case TESSERACT -> step == 1 ? new Arc(0, 10, 165, 24, 1.7F, 1.2F) : step == 2 ? new Arc(0, 170, 15, -28, 1.7F, 1.2F) : new Arc(0, -60, 240, 0, 1.9F, 1.2F);
			case FANG -> step == 1 ? new Arc(0, -10, 195, 42, 2.1F, 1.2F) : step == 2 ? new Arc(0, 195, -10, 34, 2.1F, 1.15F) : new Arc(1, 125, -50, 0, 2.5F, 1.3F);
			case KATANA -> step == 1 ? new Arc(0, 15, 172, 52, 1.9F, 1.3F) : step == 2 ? new Arc(0, 190, -15, -8, 2.1F, 1.1F) : new Arc(0, -90, 630, 6, 2.2F, 1.0F);
			default -> null;
		};
	}

	private static float cubic(float x) { x = Mth.clamp(x, 0, 1); return x < 0.5F ? 4 * x * x * x : 1 - (float) Math.pow(-2 * x + 2, 3) / 2; }

	/** 궤적 위의 한 점 (몸 기준: x 오른쪽, y 위, z 앞) — rr 은 반지름 비율 */
	private static Vec3 local(Arc a, float s, float rr, boolean mirror) {
		double x, y, z;
		if (a.mode == 2) {   // 찌르기: 앞으로 뻗어 나가는 직선
			double reach = Mth.lerp(s, a.a0, a.a1);
			x = 0.12; y = a.cy + (rr - 0.8) * 0.5; z = reach * (0.55 + 0.45 * rr);
		} else if (a.mode == 1) {   // 수직: 머리 위 → 앞 아래
			double ph = Math.toRadians(Mth.lerp(s, a.a0, a.a1)), r = a.r * rr;
			x = 0.25; y = a.cy + Math.sin(ph) * r; z = 0.15 + Math.cos(ph) * r;
		} else {   // 수평(기울임): 0도 오른쪽, 90도 정면, 180도 왼쪽
			double th = Math.toRadians(Mth.lerp(s, a.a0, a.a1)), r = a.r * rr, roll = Math.toRadians(a.roll);
			double hx = Math.cos(th) * r, hz = Math.sin(th) * r;
			x = hx * Math.cos(roll); y = a.cy + hx * Math.sin(roll); z = 0.15 + hz;
		}
		return new Vec3(mirror ? -x : x, y, z);
	}

	private static void trail(AbstractClientPlayer p, float partial, Vec3 cam, List<float[]> out) {
		Held h = held(p);
		if (h == null || !melee(h.type())) return;
		float t0 = adjust(p, p.getSwingAnimation(partial));
		if (t0 <= 0) return;
		Arc a = arc(h.type(), SwingTracker.step(p));
		if (a == null) return;
		float t = WeaponPoses.time(h.el(), t0);
		// 진행도: 준비(0~0.25)에는 없음 → 빠른 타격(0.25~0.55) 동안 그려지며 → 이후 희미해짐
		if (t < 0.24F) return;
		float sNow = cubic((t - 0.25F) / 0.3F);
		float fade = t0 > 0.55F ? 1 - Mth.clamp((t0 - 0.55F) / 0.32F, 0, 1) : 1F;
		if (fade <= 0.01F) return;
		float sFrom = Math.max(0, sNow - (a.mode == 2 ? 0.7F : 0.62F));
		if (sNow - sFrom < 0.01F) return;
		if (LOG) ElementalWeaponsMod.LOGGER.info("[연출] 궤적 {} t0={} t={} s={}~{} fade={}", h.type(), t0, t, sFrom, sNow, fade);
		boolean mirror = h.el() == Element.DARK;
		float yaw = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot);
		if (h.el() == Element.WIND) yaw += t * 360F;
		double yr = Math.toRadians(yaw);
		Vec3 fwd = new Vec3(-Math.sin(yr), 0, Math.cos(yr)), right = new Vec3(-Math.cos(yr), 0, -Math.sin(yr));
		Vec3 base = new Vec3(Mth.lerp(partial, p.xo, p.getX()), Mth.lerp(partial, p.yo, p.getY()), Mth.lerp(partial, p.zo, p.getZ())).subtract(cam);
		int col = hue(h);
		float heavy = h.type() == WeaponType.GREATSWORD || h.type() == WeaponType.HAMMER || h.type() == WeaponType.SCYTHE ? 1.15F : 1F;
		int n = 24;
		Vec3 pi = null, po = null, pt = null;
		for (int i = 0; i <= n; i++) {
			float s = Mth.lerp(i / (float) n, sFrom, sNow);
			float k = i / (float) n;   // 0 오래된 쪽 → 1 칼끝
			// 칼날이 쓸고 간 면: 안쪽은 살짝 위로 들려 원뿔 모양 → 어느 각도에서 봐도 두께가 보임
			Vec3 lin = local(a, s, a.mode == 2 ? 0.7F : 0.45F, mirror).add(0, a.mode == 0 ? 0.32 : 0, 0);
			Vec3 in = toWorld(base, right, fwd, lin);
			Vec3 o = toWorld(base, right, fwd, local(a, s, 1.0F * heavy, mirror));
			Vec3 tip = toWorld(base, right, fwd, local(a, s, 1.03F * heavy, mirror));
			if (pi != null) {
				float k0 = (i - 1) / (float) n;
				float a0 = fade * k0 * k0, a1 = fade * k * k;
				// 속성 색 띠 (안쪽은 투명 → 칼끝 쪽 진하게)
				quad(out, pi, po, o, in, col, 0, a0 * 0.85F, a1 * 0.85F, 0);
				// 칼끝 자리를 따라가는 하얀 심: 위아래·안팎 두 방향 리본 (어느 각도든 보임)
				Vec3 rad0 = po.subtract(pi).normalize().scale(0.07), rad1 = o.subtract(in).normalize().scale(0.07);
				Vec3 up = new Vec3(0, 0.07, 0);
				quad(SOLID, pt.subtract(up), pt.add(up), tip.add(up), tip.subtract(up), 0xFFFFFF, a0 * 0.9F, a0 * 0.9F, a1 * 0.9F, a1 * 0.9F);
				quad(SOLID, pt.subtract(rad0), pt.add(rad0), tip.add(rad1), tip.subtract(rad1), 0xFFFFFF, a0 * 0.9F, a0 * 0.9F, a1 * 0.9F, a1 * 0.9F);
				// 밝은 하늘에서도 보이게: 속성 색 띠를 반투명으로 한 겹 더
				quad(SOLID, pi, po, o, in, col, 0, a0 * 0.4F, a1 * 0.4F, 0);
				// 바깥 번짐
				quad(out, po, pt.add(rad0.scale(3)), tip.add(rad1.scale(3)), o, col, a0 * 0.5F, 0, 0, a1 * 0.5F);
			}
			pi = in; po = o; pt = tip;
		}
	}

	private static Vec3 toWorld(Vec3 base, Vec3 right, Vec3 fwd, Vec3 l) {
		return base.add(right.scale(l.x)).add(0, l.y, 0).add(fwd.scale(l.z));
	}

	// ---------------------------------------------------------------- ② 잔상 (빛으로 된 몸 실루엣)
	private static final float[][] BOXES = {
			{-0.25F, 1.5F, -0.25F, 0.25F, 2.0F, 0.25F},      // 머리
			{-0.25F, 0.75F, -0.125F, 0.25F, 1.5F, 0.125F},   // 몸
			{-0.5F, 0.75F, -0.125F, -0.25F, 1.5F, 0.125F},   // 팔
			{0.25F, 0.75F, -0.125F, 0.5F, 1.5F, 0.125F},
			{-0.25F, 0F, -0.125F, 0F, 0.75F, 0.125F},        // 다리
			{0F, 0F, -0.125F, 0.25F, 0.75F, 0.125F}};

	static void ghost(Vec3 at, float yaw, int col, float alpha, List<float[]> out) {
		double yr = Math.toRadians(yaw);
		Vec3 fwd = new Vec3(-Math.sin(yr), 0, Math.cos(yr)), right = new Vec3(-Math.cos(yr), 0, -Math.sin(yr));
		for (float[] b : BOXES) {
			Vec3[] v = new Vec3[8];
			for (int i = 0; i < 8; i++) {
				float x = (i & 1) == 0 ? b[0] : b[3], y = (i & 2) == 0 ? b[1] : b[4], z = (i & 4) == 0 ? b[2] : b[5];
				v[i] = at.add(right.scale(x)).add(0, y, 0).add(fwd.scale(z));
			}
			int[][] faces = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
			for (int[] f : faces) {
				// 아래쪽은 옅게, 위로 갈수록 진하게
				float ab = alpha * (0.6F + 0.4F * (float) ((v[f[0]].y - at.y) / 2.0));
				out.add(quadArr(v[f[0]], v[f[1]], v[f[2]], v[f[3]], col, ab));
			}
		}
	}

	private static float[] quadArr(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int rgb, float al) {
		float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, bl = (rgb & 255) / 255F;
		float[] q = new float[28];
		put(q, 0, a, r, g, bl, al); put(q, 1, b, r, g, bl, al); put(q, 2, c, r, g, bl, al); put(q, 3, d, r, g, bl, al);
		return q;
	}

}
