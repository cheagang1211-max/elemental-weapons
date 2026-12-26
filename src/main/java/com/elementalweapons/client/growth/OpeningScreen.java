package com.elementalweapons.client.growth;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.elementalweapons.client.ui.GameButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.growth.Characters;
import com.elementalweapons.item.Element;
import com.elementalweapons.world.sky.PlaceNames;

/**
 * 접속하면 캐릭터 선택보다 먼저 나오는 오프닝.
 * 이야기(천공성 → 일곱 땅 → 보스) → 제목 화면 → 아무 키나 누르면 캐릭터 선택.
 * 이야기는 처음 한 번만 자동으로 나오고, 다음부터는 제목 화면에서 시작 ('오프닝 다시 보기'로 다시 볼 수 있음).
 */
public class OpeningScreen extends Screen {
	private static final int IW = 1280, IH = 720;
	private static final long FADE = 600;
	public static final Music MUSIC = new Music(SoundEvents.MUSIC_DISC_CREATOR, 0, 0, true);

	/** 장면: 그림, 길이(ms), 큰 글, 작은 글, 글자색 */
	private record Shot(String img, long len, String big, String small, int color, SoundEvent sound, float pitch, float volume) {}

	private static Shot land(String img, String big, String small, Element e, float pitch) {
		return new Shot(img, 2100, big, small, bright(e.color), SoundEvents.NOTE_BLOCK_CHIME.value(), pitch, 0.7F);
	}

	/** 어두운 색(어둠 등)도 잘 읽히게 흰색을 섞음 */
	private static int bright(int c) {
		int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
		return 0xFF000000 | (r + (255 - r) * 45 / 100) << 16 | (g + (255 - g) * 45 / 100) << 8 | (b + (255 - b) * 45 / 100);
	}

	private static final Shot[] STORY = {
			new Shot("castle", 5200, "구름 위에 떠 있는 성, 천공성", "일곱 원소의 힘이 이 하늘을 떠받치고 있었다", 0xFFFFE9B8, null, 1, 1),
			land("grass", PlaceNames.REGION[0], "세계수가 숨 쉬는 꽃의 땅", Element.GRASS, 0.75F),
			land("water", PlaceNames.REGION[1], "호수 위에 잠든 물의 땅", Element.WATER, 0.84F),
			land("electric", PlaceNames.REGION[2], "번개가 멈추지 않는 땅", Element.ELECTRIC, 0.94F),
			land("wind", PlaceNames.REGION[3], "바람이 태어나는 땅", Element.WIND, 1.12F),
			land("fire", PlaceNames.REGION[4], "용암이 지키는 불의 땅", Element.FIRE, 1.26F),
			land("light", PlaceNames.REGION[5], "황금 신전이 빛나는 땅", Element.LIGHT, 1.5F),
			land("dark", PlaceNames.REGION[6], "밤이 끝나지 않는 어둠의 땅", Element.DARK, 1.68F),
			new Shot("boss_ignis", 1700, "그러던 어느 날", "", 0xFFFFB08A, SoundEvents.ENDER_DRAGON_GROWL, 0.8F, 0.5F),
			new Shot("boss_nox", 1700, "잠들어 있던 힘이 깨어났다", "", 0xFFD0A8FF, null, 1, 1),
			new Shot("boss_prima", 4200, "하늘을 되찾을 자는 누구인가", "이제, 당신의 이야기가 시작된다", 0xFFFFFFFF, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.7F, 0.4F),
	};
	private static final String TITLE_IMG = "title";
	private static final Element[] RING = {Element.ELECTRIC, Element.FIRE, Element.WATER, Element.GRASS, Element.WIND, Element.DARK, Element.LIGHT};

	private final Characters.Open data;
	private final Map<String, Identifier> loaded = new HashMap<>();
	private boolean closed, title, leaving;
	private int shot;
	/** 지금 장면이 시작되고 흐른 시간 (화면이 잠깐 멈춰도 건너뛰지 않게 조금씩만 더함) */
	private long clock, last, leaveClock;
	private int lastKey = Integer.MIN_VALUE;
	private long lastKeyAt;
	private boolean struck;
	private GameButton replay;

	public OpeningScreen(Characters.Open data) {
		super(Component.literal("원소 무기"));
		this.data = data;
		this.title = seen();
		load(TITLE_IMG);
		if (!title) for (Shot s : STORY) load(s.img);
	}

	// ------------------------------------------------------------------ 처음 보는지
	private static Path marker() { return FabricLoader.getInstance().getConfigDir().resolve("elementalweapons_opening_seen.txt"); }
	private static boolean seen() { return Files.exists(marker()); }
	private static void markSeen() {
		try { if (!seen()) Files.writeString(marker(), "이 파일을 지우면 접속할 때 오프닝 이야기가 처음부터 다시 나옵니다.\n"); }
		catch (Exception e) { ElementalWeaponsMod.LOGGER.warn("[오프닝] 기록 실패: {}", e.toString()); }
	}

	// ------------------------------------------------------------------ 그림 (화면이 멈추지 않게 뒤에서 읽음)
	private void load(String name) {
		if (loaded.containsKey(name)) return;
		loaded.put(name, null);
		var mc = net.minecraft.client.Minecraft.getInstance();
		Util.backgroundExecutor().execute(() -> {
			NativeImage img;
			try (InputStream in = mc.getResourceManager().open(ElementalWeaponsMod.id("opening/" + name + ".jpg"))) {
				BufferedImage b = ImageIO.read(in);
				int w = b.getWidth(), h = b.getHeight();
				int[] px = b.getRGB(0, 0, w, h, null, 0, w);
				img = new NativeImage(w, h, false);
				for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) img.setPixel(x, y, 0xFF000000 | px[y * w + x]);
			} catch (Throwable t) {
				ElementalWeaponsMod.LOGGER.warn("[오프닝] 그림을 읽지 못함 {}: {}", name, t.toString());
				return;
			}
			mc.execute(() -> {
				if (closed) { img.close(); return; }
				Identifier id = ElementalWeaponsMod.id("opening_live/" + name);
				mc.getTextureManager().register(id, new Smooth(name, img));
				loaded.put(name, id);
			});
		});
	}

	private static final class Smooth extends DynamicTexture {
		Smooth(String name, NativeImage img) {
			super(() -> "opening " + name, img);
			sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
		}
	}

	@Override
	public void removed() {
		super.removed();
		closed = true;
		for (Identifier id : loaded.values()) if (id != null) minecraft.getTextureManager().release(id);
		loaded.clear();
	}

	// ------------------------------------------------------------------ 진행
	@Override
	protected void init() {
		replay = addRenderableWidget(GameButton.builder(Component.literal("오프닝 다시 보기"), b -> restart()).bounds(width - 116, height - 24, 110, 18).build());
		replay.visible = title && !leaving;
	}

	private void restart() {
		if (!title || leaving) return;
		for (Shot s : STORY) load(s.img);
		title = false; shot = 0; clock = 0; struck = false;
		replay.visible = false;
		setFocused(null);
		play(null, 1, 1);
	}

	private void toTitle() {
		title = true; clock = 0; struck = false;
		replay.visible = true;
		markSeen();
	}

	private void next() {
		if (leaving) return;
		if (!title) { toTitle(); return; }
		if (clock < 500) return;
		leaving = true; leaveClock = 0;
		replay.visible = false;
		play(SoundEvents.BEACON_ACTIVATE, 1.4F, 0.6F);
	}

	private void play(SoundEvent s, float pitch, float vol) {
		if (s != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol));
	}

	private void advance() {
		long now = Util.getMillis();
		long dt = last == 0 ? 0 : Math.min(60, now - last);
		last = now;
		if (leaving) {
			leaveClock += dt;
			if (leaveClock >= FADE) minecraft.gui.setScreen(new CharacterSelectScreen(data));
			return;
		}
		if (title) {
			clock += dt;
			if (!struck && clock > 1500) { struck = true; play(SoundEvents.TOTEM_USE, 0.9F, 0.35F); }
			return;
		}
		// 첫 그림이 준비될 때까지 잠깐 기다림 (못 읽어도 3초 뒤엔 그냥 시작)
		if (shot == 0 && clock == 0 && loaded.get(STORY[0].img) == null && (waited += dt) < 3000) return;
		if (clock == 0) play(STORY[shot].sound, STORY[shot].pitch, STORY[shot].volume);
		clock += Math.max(1, dt);
		if (clock >= STORY[shot].len) {
			clock = 0;
			if (++shot >= STORY.length) { shot = STORY.length - 1; toTitle(); }
		}
	}
	private long waited;

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
		if (super.mouseClicked(e, dbl)) return true;
		next();
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		int k = e.key();
		if (k >= InputConstants.KEY_F1 && k <= InputConstants.KEY_F12 || k == InputConstants.KEY_LALT || k == InputConstants.KEY_RALT || k == InputConstants.KEY_LGUI || k == InputConstants.KEY_TAB) return false;
		// 누르고 있는 키가 반복해서 들어오는 것은 무시
		long now = Util.getMillis();
		boolean held = k == lastKey && now - lastKeyAt < 550;
		lastKey = k; lastKeyAt = now;
		if (!held) next();
		return true;
	}

	@Override
	public boolean shouldCloseOnEsc() { return false; }

	@Override
	public boolean isPauseScreen() { return false; }

	@Override
	public Music getBackgroundMusic() { return MUSIC; }

	// ------------------------------------------------------------------ 그리기
	private static float clamp(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
	private static float ease(float t) { t = clamp(t); return t * t * (3 - 2 * t); }
	private static int alpha(int rgb, float a) { return ((int) (clamp(a) * 255) << 24) | (rgb & 0xFFFFFF); }

	/** 화면을 꽉 채우고 천천히 다가가는 그림 */
	private void picture(GuiGraphicsExtractor g, String name, float zoom, float dx, float dy, float a) {
		Identifier id = loaded.get(name);
		if (id == null || a <= 0.004F) return;
		float s = Math.max(width / (float) IW, height / (float) IH) * zoom;
		g.pose().pushMatrix();
		g.pose().translate(width / 2F + dx * width, height / 2F + dy * height);
		g.pose().scale(s, s);
		g.blit(RenderPipelines.GUI_TEXTURED, id, -IW / 2, -IH / 2, 0F, 0F, IW, IH, IW, IH, IW, IH, alpha(0xFFFFFF, a));
		g.pose().popMatrix();
	}

	private void words(GuiGraphicsExtractor g, String t, float x, float y, float scale, int rgb, float a) {
		if (t.isEmpty() || a < 0.03F) return;
		float s = Math.min(scale, (width - 16) / (float) Math.max(1, font.width(t)));
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(s, s);
		g.centeredText(font, t, 0, 0, alpha(rgb, a));
		g.pose().popMatrix();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
		advance();
		g.fill(0, 0, width, height, 0xFF05030C);
		if (title) drawTitle(g); else drawStory(g);
		if (leaving) g.fill(0, 0, width, height, alpha(0x0B0820, ease(leaveClock / (float) FADE)));
	}

	private void drawStory(GuiGraphicsExtractor g) {
		Shot s = STORY[shot];
		float t = clock / (float) s.len;
		boolean slow = s.len > 3000;
		float in = ease(clock / (slow ? 900F : 350F));
		if (shot > 0) picture(g, STORY[shot - 1].img, 1.12F, side(shot - 1), 0, 1 - in * 0.9F);
		picture(g, s.img, 1.03F + 0.09F * t, side(shot) * t, 0, in);
		if (shot == STORY.length - 1) g.fill(0, 0, width, height, alpha(0x000000, ease((clock - s.len + 700) / 700F)));
		// 글이 잘 보이게 아래쪽만 부드럽게 어둡게
		g.fillGradient(0, height * 55 / 100, width, height, 0x00000000, 0xC0000000);
		float show = ease((clock - (slow ? 700 : 150)) / 400F) * ease((s.len - clock) / 250F);
		float rise = (1 - ease((clock - 150) / 500F)) * 6;
		float big = Math.max(1.6F, height / 130F);
		float y = height * 0.76F + rise;
		words(g, s.big, width / 2F, y, big, s.color, show);
		words(g, s.small, width / 2F, y + big * 9 + 5, Math.max(1F, big * 0.5F), 0xF2EEFF, show * ease((clock - (slow ? 1300 : 350)) / 400F));
		g.text(font, "아무 키나 누르면 건너뛰기", 6, 6, alpha(0xFFFFFF, 0.55F));
	}
	private static float side(int i) { return (i % 2 == 0 ? 1 : -1) * 0.018F; }

	private void drawTitle(GuiGraphicsExtractor g) {
		float sec = clock / 1000F;
		float breathe = 1.30F + 0.02F * (float) Math.sin(sec * 0.25F);
		picture(g, TITLE_IMG, breathe, 0, 0.13F, ease(sec / 1.0F));
		g.fillGradient(0, 0, width, height / 2, 0x90060414, 0x20060414);
		g.fillGradient(0, height / 2, width, height, 0x20060414, 0xC0060414);

		float cx = width / 2F, cy = height * 0.21F;
		// 일곱 원소의 빛이 모여들어 제목이 됨 → 그 뒤에는 제목 둘레를 천천히 돎
		float gather = ease(sec / 1.5F);
		float rx = width * (0.62F - 0.30F * gather), ry = height * (0.55F - 0.38F * gather);
		for (int i = 0; i < RING.length; i++) {
			for (int k = 7; k >= 0; k--) {
				double a = i * Math.PI * 2 / RING.length + (sec - k * 0.045) * (0.45 + 2.2 * (1 - gather));
				float x = cx + (float) Math.cos(a) * rx, y = cy + (float) Math.sin(a) * ry;
				float r = (k == 0 ? 3.2F : 2.6F - k * 0.28F) * Math.max(1F, height / 270F);
				float al = clamp(sec / 0.5F) * (k == 0 ? 1F : 0.42F - k * 0.05F);
				if (k == 0) { dot(g, x, y, r * 2.6F, RING[i].color, al * 0.16F); dot(g, x, y, r * 1.7F, RING[i].color, al * 0.3F); }
				dot(g, x, y, r, RING[i].color, al);
				if (k == 0) dot(g, x, y, r * 0.45F, 0xFFFFFF, al);
			}
		}
		// 번쩍
		if (sec > 1.5F && sec < 2.1F) g.fill(0, 0, width, height, alpha(0xFFF6DC, 0.55F * (1 - (sec - 1.5F) / 0.6F)));
		float on = ease((sec - 1.5F) / 0.35F);
		float big = Math.min(height / 45F, width / (font.width("원소 무기") * 1.9F)) * (1 + 0.25F * (1 - on));
		words(g, "원소 무기", cx, cy - big * 5, big, 0xFFD34D, on);
		words(g, "ELEMENTAL  WEAPONS", cx, cy + big * 5, Math.max(1F, big * 0.32F), 0xF4EEFF, ease((sec - 1.9F) / 0.5F));
		if (!leaving) words(g, "아무 키나 누르면 시작합니다", cx, height * 0.78F, Math.max(1F, height / 220F), 0xFFFFFF, ease((sec - 2.3F) / 0.5F) * (0.8F + 0.2F * (float) Math.sin(sec * 3)));
	}

	/** 네모난 빛 (마인크래프트답게) */
	private static void dot(GuiGraphicsExtractor g, float x, float y, float r, int rgb, float a) {
		if (a <= 0.01F || r <= 0) return;
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(r / 8F, r / 8F);
		g.fill(-8, -8, 8, 8, alpha(rgb, a));
		g.pose().popMatrix();
	}
}
