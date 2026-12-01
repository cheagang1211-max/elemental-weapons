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
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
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
 *  ⑤ 궁극기 영화 연출 — 위아래 검은 띠 + 3인칭 카메라
 *  설정: config/elementalweapons-client.properties (trails / afterimage / shake / cinematic = true/false)
 */
public final class CombatFx {
	private CombatFx() {}

	// ---------------------------------------------------------------- 설정
	public static boolean DEBUG = false, DEBUG_TYPE = false, LOG = false;
	private static int dbgN;
	public static boolean TRAILS = true, AFTERIMAGE = true, SHAKE = true, CINEMATIC = true;

	private static void loadConfig() {
		Path f = FabricLoader.getInstance().getConfigDir().resolve("elementalweapons-client.properties");
		Properties p = new Properties();
		try {
			if (Files.exists(f)) try (Reader r = Files.newBufferedReader(f)) { p.load(r); }
			TRAILS = !"false".equals(p.getProperty("trails"));
			AFTERIMAGE = !"false".equals(p.getProperty("afterimage"));
			SHAKE = !"false".equals(p.getProperty("shake"));
			CINEMATIC = !"false".equals(p.getProperty("cinematic"));
			p.setProperty("trails", "" + TRAILS); p.setProperty("afterimage", "" + AFTERIMAGE);
			p.setProperty("shake", "" + SHAKE); p.setProperty("cinematic", "" + CINEMATIC);
			try (Writer w = Files.newBufferedWriter(f)) { p.store(w, "Elemental Weapons 연출 설정 (true = 켜기, false = 끄기) - trails 검기 궤적, afterimage 잔상, shake 화면 흔들림/히트스톱, cinematic 궁극기 영화 연출"); }
		} catch (IOException e) { ElementalWeaponsMod.LOGGER.warn("[연출] 설정 파일을 읽지 못함", e); }
	}

	// ---------------------------------------------------------------- 무기 판별
	record Held(WeaponType type, Element el) {}

	static Held held(LivingEntity e) {
		ItemStack st = e.getMainHandItem();
		if (st.getItem() instanceof ElementalWeaponItem w) return new Held(w.type(), w.element());
		if (st.getItem() instanceof TrainingWeaponItem t) return new Held(t.type(), null);
		return null;
	}

	static boolean melee(WeaponType t) { return t != WeaponType.BOW && t != WeaponType.BOOK && t != WeaponType.SHIELD; }

	static int color(Element el) { return el == null ? 0xFFF6E0 : el.color; }

	// ---------------------------------------------------------------- ③ 히트스톱
	private static boolean pendingHit;
	private static long freezeUntil;          // System.nanoTime
	private static float frozenT;
	private static int hitPower;              // 1 가벼움 ~ 3 무거움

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

	/** Camera.update 끝에서 (mixin): 흔들림 각도 [yaw, pitch] */
	public static float[] cameraShake(float partial) {
		if (shakeTicks <= 0 || shakeTotal <= 0) return null;
		float left = (shakeTicks - partial) / shakeTotal;
		if (left <= 0) return null;
		float a = shakePower * left * left * 2.4F;
		double t = (System.nanoTime() / 1.0E9) * 38.0;
		return new float[]{(float) (Math.sin(t) * 0.7 + Math.sin(t * 2.3 + 1) * 0.3) * a, (float) (Math.sin(t * 1.7 + 2) * 0.7 + Math.sin(t * 3.1) * 0.3) * a};
	}

	/** Camera.calculateFov 결과에 곱함 (mixin) */
	public static float fovMul() {
		float c = cineK();
		return 1F + fovPunch + c * 0.06F;
	}

	// ---------------------------------------------------------------- ⑤ 궁극기 영화 연출
	private static int cineTicks, cineTotal, cineColor;
	private static CameraType cinePrev;

	private static float cineK() {
		if (cineTicks <= 0 || cineTotal <= 0) return 0;
		int age = cineTotal - cineTicks;
		return Math.min(1F, Math.min(age / 8F, cineTicks / 10F));
	}

	private static void startCine(int ticks, int color) {
		if (!CINEMATIC) return;
		Minecraft mc = Minecraft.getInstance();
		if (cineTicks <= 0) cinePrev = mc.options.getCameraType();
		cineTicks = ticks; cineTotal = ticks; cineColor = color;
		mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
	}

	private static void hud(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.client.DeltaTracker dt) {
		float k = cineK();
		if (k <= 0) return;
		int h = (int) (g.guiHeight() * 0.11F * (k * k * (3 - 2 * k)));
		g.fill(0, 0, g.guiWidth(), h, 0xFF000000);
		g.fill(0, g.guiHeight() - h, g.guiWidth(), g.guiHeight(), 0xFF000000);
		int line = 0xFF000000 | cineColor;
		int a = (int) (k * 160) << 24;
		g.fill(0, h, g.guiWidth(), h + 1, a | (line & 0xFFFFFF));
		g.fill(0, g.guiHeight() - h - 1, g.guiWidth(), g.guiHeight() - h, a | (line & 0xFFFFFF));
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
			int col = h == null ? 0xBFE8FF : color(h.el());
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
		if (cineTicks > 0) {
			cineTicks--;
			if (cineTicks == 0 && cinePrev != null) { mc.options.setCameraType(cinePrev); cinePrev = null; }
		}
		trackGhosts(mc);
	}

	public static void initialize() {
		loadConfig();
		ClientTickEvents.END_CLIENT_TICK.register(CombatFx::tick);
		LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> {
			try { render(ctx.poseStack(), ctx.submitNodeCollector()); }
			catch (Throwable t) { ElementalWeaponsMod.LOGGER.error("[연출] 그리기 오류", t); TRAILS = false; AFTERIMAGE = false; }
		});
		HudElementRegistry.addLast(ElementalWeaponsMod.id("cinematic_bars"), CombatFx::hud);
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
		ClientPlayNetworking.registerGlobalReceiver(CombatFxNet.Cine.TYPE, (p, ctx) -> startCine(p.ticks(), p.color()));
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
			trail(p, partial, c, quads);
		}
		if (AFTERIMAGE && !GHOSTS.isEmpty()) {
			float now = mc.level.getGameTime() + partial;
			for (Ghost g : GHOSTS) {
				float age = (now - g.born) / g.life;
				if (age < 0 || age > 1) continue;
				ghost(g.pos.subtract(c), g.yaw, g.color, 0.55F * (1 - age) * (1 - age), SOLID);
				ghost(g.pos.subtract(c), g.yaw, g.color, 0.5F * (1 - age), quads);
			}
		}
		if (DEBUG) {   // 시험: 카메라 앞 3칸에 빨간 사각형
			Vec3 f = Vec3.directionFromRotation(cam.xRot(), cam.yRot()).scale(3);
			quad(quads, f.add(-0.5, -0.5, 0), f.add(0.5, -0.5, 0), f.add(0.5, 0.5, 0), f.add(-0.5, 0.5, 0), 0xFF2020, 0.9F, 0.9F, 0.9F, 0.9F);
			if ((++dbgN % 60) == 0) ElementalWeaponsMod.LOGGER.info("[연출] 사각형 {}개, 잔상 {}", quads.size(), GHOSTS.size());
		}
		if (!SOLID.isEmpty()) {
			List<float[]> solid = new ArrayList<>(SOLID);
			out.submitCustomGeometry(ps, RenderTypes.debugQuads(), (pose, vc) -> { for (float[] q : solid) for (int i = 0; i < 4; i++) vtx(vc, pose, q, i); });
		}
		if (quads.isEmpty()) return;
		out.submitCustomGeometry(ps, DEBUG_TYPE ? RenderTypes.debugQuads() : RenderTypes.lightning(), (pose, vc) -> {
			for (float[] q : quads)
				for (int i = 0; i < 4; i++) vtx(vc, pose, q, i);
		});
	}

	private static final List<float[]> SOLID = new ArrayList<>();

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

	// ---------------------------------------------------------------- ① 검기 궤적
	/** 궤적 모양: mode 0 수평(roll 기울임) · 1 수직 · 2 찌르기, a0→a1(도), 반지름, 중심 높이 */
	private record Arc(int mode, float a0, float a1, float roll, float r, float cy) {}

	private static Arc arc(WeaponType t, int step) {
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
		int col = color(h.el());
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

	private static void ghost(Vec3 at, float yaw, int col, float alpha, List<float[]> out) {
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
