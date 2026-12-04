package com.elementalweapons.client.anim;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import com.elementalweapons.ElementalWeaponsMod;

/**
 * 블록벤치 동작 불러오기.
 *  1) config/elementalweapons/animations/<모델id>.bbmodel (블록벤치에서 저장한 파일 그대로 — 저장하면 게임에 바로 반영)
 *  2) 모드 안 assets/elementalweapons/animations/<모델id>.json (tools/blockbench/import.py 로 넣은 것 — 친구들도 보임)
 * 애니메이션 이름 앞 숫자(00~63)가 동작 번호. 그 번호의 동작은 코드 동작 대신 블록벤치 동작으로 재생됨.
 * 값은 지금 자세에 더해짐 (블록벤치 좌표: x·y 뒤집힘, 각도는 도).
 */
public final class BbAnimations {
	private BbAnimations() {}

	public static final class Anim {
		public final int ticks;
		public final boolean hold;
		final Map<String, float[][]> rot = new HashMap<>(), pos = new HashMap<>();   // [키][t, x, y, z, 보간(0 선형 1 곡선 2 계단 3 베지어)]
		Anim(int ticks, boolean hold) { this.ticks = ticks; this.hold = hold; }

		/** t: 경과 틱, w: 세기, parts: 뼈 이름 → 모델 부위들 */
		public void apply(Function<String, ModelPart[]> parts, float t, float w) {
			if (w <= 0) return;
			float sec = t / 20F;
			float[] v = new float[3];
			for (var e : rot.entrySet()) {
				ModelPart[] ps = parts.apply(e.getKey());
				if (ps == null || ps.length == 0) continue;
				eval(e.getValue(), sec, v);
				for (ModelPart p : ps) { p.xRot += -v[0] * Mth.DEG_TO_RAD * w; p.yRot += -v[1] * Mth.DEG_TO_RAD * w; p.zRot += v[2] * Mth.DEG_TO_RAD * w; }
			}
			for (var e : pos.entrySet()) {
				ModelPart[] ps = parts.apply(e.getKey());
				if (ps == null || ps.length == 0) continue;
				eval(e.getValue(), sec, v);
				for (ModelPart p : ps) { p.x += -v[0] * w; p.y += -v[1] * w; p.z += v[2] * w; }
			}
		}

		private static void eval(float[][] k, float t, float[] out) {
			int n = k.length;
			if (t <= k[0][0] || n == 1) { set(out, k[0]); return; }
			if (t >= k[n - 1][0]) { set(out, k[n - 1]); return; }
			int i = 0;
			while (i < n - 2 && t > k[i + 1][0]) i++;
			float[] a = k[i], b = k[i + 1];
			float dt = b[0] - a[0];
			float s = dt <= 0 ? 1 : (t - a[0]) / dt;
			int mode = (int) a[4];
			if (mode == 2) { set(out, a); return; }
			if (mode == 1 || (int) b[4] == 1) {
				float[] p0 = k[Math.max(i - 1, 0)], p3 = k[Math.min(i + 2, n - 1)];
				float s2 = s * s, s3 = s2 * s;
				for (int c = 1; c <= 3; c++)
					out[c - 1] = 0.5F * (2 * a[c] + (-p0[c] + b[c]) * s + (2 * p0[c] - 5 * a[c] + 4 * b[c] - p3[c]) * s2 + (-p0[c] + 3 * a[c] - 3 * b[c] + p3[c]) * s3);
				return;
			}
			if (mode == 3) s = s * s * (3 - 2 * s);
			for (int c = 1; c <= 3; c++) out[c - 1] = Mth.lerp(s, a[c], b[c]);
		}
		private static void set(float[] out, float[] k) { out[0] = k[1]; out[1] = k[2]; out[2] = k[3]; }
	}

	private static final Map<String, Map<Integer, Anim>> CACHE = new ConcurrentHashMap<>();
	private static final Map<String, Long> STAMP = new ConcurrentHashMap<>();
	private static final Map<Integer, Anim> NONE = Map.of();

	public static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("elementalweapons").resolve("animations"); }

	public static Anim get(String model, int id) {
		if (model == null || id < 0) return null;
		return CACHE.computeIfAbsent(model, BbAnimations::load).get(id);
	}
	public static boolean has(String model, int id) { return get(model, id) != null; }

	/** 0.5초마다 설정 폴더의 파일이 바뀌었는지 보고 다시 읽음 */
	private static int tick;
	public static void clientTick() {
		if (++tick % 10 != 0) return;
		try {
			Path d = dir();
			if (!Files.isDirectory(d)) return;
			try (var st = Files.list(d)) {
				for (Path p : (Iterable<Path>) st::iterator) {
					String fn = p.getFileName().toString();
					if (!fn.endsWith(".bbmodel") && !fn.endsWith(".json")) continue;
					String id = fn.substring(0, fn.lastIndexOf('.'));
					long m = Files.getLastModifiedTime(p).toMillis();
					Long old = STAMP.put(p.toString(), m);
					if (old != null && old != m) { CACHE.remove(id); ElementalWeaponsMod.LOGGER.info("[블록벤치] {} 동작 다시 읽음", id); }
				}
			}
		} catch (Exception ignored) {}
	}

	public static void ensureDir() {
		try {
			Path d = dir();
			Files.createDirectories(d);
			Path readme = d.resolve("README.txt");
			if (!Files.exists(readme)) Files.writeString(readme, """
					블록벤치 동작 폴더
					- 보스/플레이어 .bbmodel 파일을 이 폴더에 넣고 블록벤치에서 고쳐 저장하면 게임에 바로 반영됩니다.
					- 파일 이름 = 모델 이름 (예: ignis.bbmodel, player.bbmodel)
					- 애니메이션 이름 앞 숫자(00~63)가 동작 번호입니다. 번호는 그대로 두세요.
					- 여기 넣은 동작은 내 화면에만 보입니다. 친구들도 보게 하려면 파일을 모드에 넣어 배포해야 합니다.
					""", StandardCharsets.UTF_8);
		} catch (Exception ignored) {}
	}

	private static Map<Integer, Anim> load(String model) {
		Map<Integer, Anim> out = new HashMap<>();
		// 모드 안 기본 (친구들과 같이 보이는 동작)
		try (InputStream in = BbAnimations.class.getResourceAsStream("/assets/elementalweapons/animations/" + model + ".json")) {
			if (in != null) { parse(new InputStreamReader(in, StandardCharsets.UTF_8), out); ElementalWeaponsMod.LOGGER.info("[블록벤치] {} 기본 동작 {}개", model, out.size()); }
		} catch (Exception e) { ElementalWeaponsMod.LOGGER.warn("[블록벤치] {} 읽기 실패: {}", model, e.toString()); }
		// 내 설정 폴더 (덮어쓰기)
		for (String ext : new String[]{".json", ".bbmodel"}) {
			Path p = dir().resolve(model + ext);
			if (!Files.exists(p)) continue;
			try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
				parse(r, out);
				STAMP.put(p.toString(), Files.getLastModifiedTime(p).toMillis());
				ElementalWeaponsMod.LOGGER.info("[블록벤치] {} 동작 {}개 읽음 ({})", model, out.size(), p.getFileName());
			} catch (Exception e) { ElementalWeaponsMod.LOGGER.warn("[블록벤치] {} 읽기 실패: {}", p, e.toString()); }
		}
		return out.isEmpty() ? NONE : out;
	}

	private static int number(String name) {
		int i = 0;
		while (i < name.length() && Character.isDigit(name.charAt(i))) i++;
		if (i == 0) return -1;
		try { return Integer.parseInt(name.substring(0, i)); } catch (Exception e) { return -1; }
	}
	private static float num(JsonElement e) {
		if (e == null || e.isJsonNull()) return 0;
		try { return e.getAsFloat(); } catch (Exception ex) { try { return Float.parseFloat(e.getAsString().trim()); } catch (Exception ex2) { return 0; } }
	}
	private static float interp(String s) {
		if (s == null || s.isEmpty()) return 0;
		return switch (s.charAt(0)) { case 'c' -> 1; case 's' -> 2; case 'b' -> 3; default -> 0; };
	}

	/** 블록벤치 원본(.bbmodel)과 줄인 형식(.json) 둘 다 읽음 */
	private static void parse(Reader r, Map<Integer, Anim> out) {
		JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
		JsonArray anims = root.getAsJsonArray("animations");
		if (anims == null) return;
		for (JsonElement ae : anims) {
			JsonObject a = ae.getAsJsonObject();
			int id = number(a.has("name") ? a.get("name").getAsString() : "");
			if (id < 0) continue;
			float len = a.has("length") ? num(a.get("length")) : 1;
			boolean hold = a.has("loop") && "hold".equals(a.get("loop").getAsString());
			Anim an = new Anim(Math.max(1, Math.round(len * 20)), hold);
			Map<String, List<float[]>> rot = new HashMap<>(), pos = new HashMap<>();
			if (a.has("animators")) {
				for (var ent : a.getAsJsonObject("animators").entrySet()) {
					JsonObject o = ent.getValue().getAsJsonObject();
					if (o.has("type") && !"bone".equals(o.get("type").getAsString())) continue;
					String bone = o.get("name").getAsString();
					if (!o.has("keyframes")) continue;
					for (JsonElement ke : o.getAsJsonArray("keyframes")) {
						JsonObject k = ke.getAsJsonObject();
						String ch = k.has("channel") ? k.get("channel").getAsString() : "";
						if (!ch.equals("rotation") && !ch.equals("position")) continue;
						JsonObject dp = k.getAsJsonArray("data_points").get(0).getAsJsonObject();
						float[] row = {num(k.get("time")), num(dp.get("x")), num(dp.get("y")), num(dp.get("z")), interp(k.has("interpolation") ? k.get("interpolation").getAsString() : "")};
						(ch.equals("rotation") ? rot : pos).computeIfAbsent(bone, b -> new ArrayList<>()).add(row);
					}
				}
			} else if (a.has("bones")) {
				for (var ent : a.getAsJsonObject("bones").entrySet()) {
					JsonObject b = ent.getValue().getAsJsonObject();
					for (String ch : new String[]{"r", "p"}) {
						if (!b.has(ch)) continue;
						for (JsonElement re : b.getAsJsonArray(ch)) {
							JsonArray q = re.getAsJsonArray();
							float[] row = {num(q.get(0)), num(q.get(1)), num(q.get(2)), num(q.get(3)), q.size() > 4 ? interp(q.get(4).getAsString()) : 0};
							(ch.equals("r") ? rot : pos).computeIfAbsent(ent.getKey(), x -> new ArrayList<>()).add(row);
						}
					}
				}
			}
			for (var e : rot.entrySet()) { e.getValue().sort((x, y) -> Float.compare(x[0], y[0])); an.rot.put(e.getKey(), e.getValue().toArray(new float[0][])); }
			for (var e : pos.entrySet()) { e.getValue().sort((x, y) -> Float.compare(x[0], y[0])); an.pos.put(e.getKey(), e.getValue().toArray(new float[0][])); }
			out.put(id, an);
		}
	}
}
