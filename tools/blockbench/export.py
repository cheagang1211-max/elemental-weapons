"""
블록벤치(.bbmodel) 내보내기
 - 보스·몹 모델 (client/boss/gen/*.java) + 플레이어 모델
 - 지금 게임에 들어 있는 동작 64가지(BossClips / PlayerClips)를 블록벤치 애니메이션으로 변환해 같이 넣음
사용법: python3 tools/blockbench/export.py <프로젝트 루트> <출력 폴더>
 - <출력>/bbmodel/<id>.bbmodel : 블록벤치에서 여는 파일 (텍스처 포함)
 고친 .bbmodel 을 게임에 넣을 때: python3 tools/blockbench/import.py <프로젝트 루트> <고친.bbmodel...>
"""
import base64, json, math, os, re, sys, uuid

ROOT, OUT = sys.argv[1], sys.argv[2]
JAVA = f"{ROOT}/src/main/java/com/elementalweapons"
TEX = f"{ROOT}/src/main/resources/assets/elementalweapons/textures/entity"
ANIM_OUT = f"{ROOT}/src/main/resources/assets/elementalweapons/animations"
os.makedirs(f"{OUT}/bbmodel", exist_ok=True)

def uid(*k): return str(uuid.uuid5(uuid.NAMESPACE_URL, "ew/" + "/".join(map(str, k))))

# ------------------------------------------------------------------ 동작 클립 (Clip.java 그대로)
FRAMES = 64
def window(u, a, b):
    if u <= a or u >= b: return 0.0
    return math.sin((u - a) / (b - a) * math.pi)
def keys(shape, a, p, f):
    if shape == 'Q': return [(0, 0), (.12, a), (.28, p * 1.08), (.36, p), (.65, f), (1, 0)]
    if shape == 'H': return [(0, 0), (.32, a), (.5, p * 1.08), (.58, p), (.8, f), (1, 0)]
    if shape == 'I': return [(0, 0), (.28, a), (.55, p), (.8, f), (1, 0)]
    if shape == 'D': return [(0, 0), (.3, a), (.62, p), (1, f)]
    return [(0, 0), (.25, a), (.45, p * 1.06), (.52, p), (.78, f), (1, 0)]
def hermite(k, u):
    i = 0
    while i < len(k) - 2 and u > k[i + 1][0]: i += 1
    t0, v0 = k[i]; t1, v1 = k[i + 1]
    m0 = 0 if i == 0 else (k[i + 1][1] - k[i - 1][1]) / (k[i + 1][0] - k[i - 1][0])
    m1 = 0 if i + 2 >= len(k) else (k[i + 2][1] - k[i][1]) / (k[i + 2][0] - k[i][0])
    dt = t1 - t0
    s = 0 if dt <= 0 else min(1, max(0, (u - t0) / dt))
    s2, s3 = s * s, s * s * s
    return (2*s3 - 3*s2 + 1) * v0 + (s3 - 2*s2 + s) * m0 * dt + (-2*s3 + 3*s2) * v1 + (s3 - s2) * m1 * dt

def parse_specs(java_file):
    src = open(java_file, encoding="utf-8").read()
    body = src[src.index("SPECS = {"):]
    body = body[:body.index("};")]
    return re.findall(r'^\s*"((?:[^"\\]|\\.)*)"', body, re.M)

def mirror_spec(name, prev, mirror, neg):
    h = prev.split("|")
    parts = []
    for part in h[3].split(";"):
        tk = part.strip().split()
        if len(tk) < 2: continue
        spin = tk[0].endswith("!")
        c = tk[0][:-1] if spin else tk[0]
        vals = [(-float(x) if c in neg else float(x)) for x in tk[1:]]
        parts.append(mirror(c) + ("!" if spin else "") + " " + " ".join(str(v) for v in vals))
    return f"{name}|{h[1]}|{h[2]}|" + ";".join(parts)

def clips(java_file, chans, neg):
    def mirror(c):
        if len(c) == 2 and c[0] in "rl":
            o = ("l" if c[0] == "r" else "r") + c[1]
            if o in chans: return o
        return c
    out, prev = [], None
    for s in parse_specs(java_file):
        if s.startswith("~"): s = mirror_spec(s[1:], prev, mirror, neg)
        prev = s
        name, shape, ticks, body = s.split("|")
        shape = shape[0]; ticks = int(ticks)
        fr = [[0.0] * len(chans) for _ in range(FRAMES + 1)]
        for part in body.split(";"):
            tk = part.strip().split()
            if len(tk) < 2: continue
            spin = tk[0].endswith("!")
            c = chans.index(tk[0][:-1] if spin else tk[0])
            if spin:
                v = float(tk[1])
                for f in range(FRAMES + 1):
                    u = f / FRAMES; k = min(1, max(0, (u - .18) / .52))
                    fr[f][c] += v * k * k * (3 - 2 * k)
                continue
            a = float(tk[1]); p = float(tk[2]) if len(tk) > 2 else a; fo = float(tk[3]) if len(tk) > 3 else p
            kk = keys(shape, a, p, fo)
            for f in range(FRAMES + 1):
                u = f / FRAMES
                v = hermite(kk, u)
                if shape == 'R': v += math.sin(u * math.pi * 15) * .07 * abs(p) * window(u, .42, .82)
                if shape == 'P': v += math.sin(u * math.pi * 9) * .3 * abs(p) * window(u, .22, .86)
                fr[f][c] += v
        out.append({"name": name, "ticks": ticks, "hold": shape == 'D', "frames": fr})
    return out

def frame_at(clip, u):
    x = min(1, max(0, u)) * FRAMES
    i = min(int(x), FRAMES - 1); t = x - i
    F = clip["frames"]
    a, b, c, d = F[max(i - 1, 0)], F[i], F[i + 1], F[min(i + 2, FRAMES)]
    t2, t3 = t * t, t * t * t
    return [0.5 * (2*b[k] + (-a[k] + c[k]) * t + (2*a[k] - 5*b[k] + 4*c[k] - d[k]) * t2 + (-a[k] + 3*b[k] - 3*c[k] + d[k]) * t3) for k in range(len(b))]

BOSS_CH = "bx by bz y z hx hy hz rx ry rz lx ly lz re le rl ll rk lk w wy ty tx j h3".split()
PLAYER_CH = "bx by bz hx hy rx ry rz lx ly lz re le rl ll rk lk dip".split()
BOSS_CLIPS = clips(f"{JAVA}/client/anim/BossClips.java", BOSS_CH, {"by", "bz", "hy", "hz", "ry", "ly", "rz", "lz", "ty"})
PLAYER_CLIPS = clips(f"{JAVA}/client/anim/PlayerClips.java", PLAYER_CH, {"by", "bz", "hy", "ry", "ly", "rz", "lz"})
assert len(BOSS_CLIPS) == 64 and len(PLAYER_CLIPS) >= 64

# ------------------------------------------------------------------ 채널 → 뼈 (GenericBossModel.applyClip 그대로)
def boss_pose(names, c):
    C = dict(zip(BOSS_CH, c)); out = {}
    def add(n, r=(0, 0, 0), p=(0, 0, 0)):
        if n not in names: return
        o = out.setdefault(n, [[0, 0, 0], [0, 0, 0]])
        for i in range(3): o[0][i] += r[i]; o[1][i] += p[i]
    has_body = "body" in names
    add("body", (C["bx"], C["by"], C["bz"]), (0, C["y"], C["z"]))
    add("head", (C["hx"], C["hy"], C["hz"]))
    if not has_body: add("head", (C["bx"] * .5, C["by"], 0), (0, C["y"], C["z"]))
    add("right_arm", (C["rx"], C["ry"], C["rz"])); add("left_arm", (C["lx"], C["ly"], C["lz"]))
    add("right_arm2", (C["re"], 0, 0)); add("left_arm2", (C["le"], 0, 0))
    add("right_leg", (C["rl"], 0, 0)); add("left_leg", (C["ll"], 0, 0))
    add("front_right_leg", (C["ll"], 0, 0)); add("front_left_leg", (C["rl"], 0, 0))
    add("right_leg2", (C["rk"], 0, 0)); add("left_leg2", (C["lk"], 0, 0))
    for i in range(1, 9):
        n = f"leg{i}"
        if n not in names: break
        add(n, ((C["rl"] if i % 2 == 0 else C["ll"]) * .5, 0, (1 if i % 2 == 0 else -1) * (C["rk"] + C["lk"]) * .25))
    add("right_wing", (0, C["wy"], C["w"])); add("left_wing", (0, -C["wy"], -C["w"]))
    add("right_wing2", (0, 0, C["w"] * .5)); add("left_wing2", (0, 0, -C["w"] * .5))
    for i in range(1, 9):
        if f"tail{i}" not in names: break
        add(f"tail{i}", (C["tx"] * .3, C["ty"] * .35, 0))
    for i in range(1, 5):
        if f"neck{i}" not in names: break
        add(f"neck{i}", (C["hx"] * .25, C["hy"] * .2, 0))
    for i in range(1, 9):
        if f"cape{i}" not in names: break
        add(f"cape{i}", (-C["bx"] * .5 + abs(C["z"]) * .04, 0, 0))
    add("jaw", (C["j"], 0, 0))
    for i in range(1, 4): add(f"head{i}", (C["h3"] + C["hx"] * .6, C["hy"] * .6, 0))
    for i in range(1, 3): add(f"twin{i}", (C["bx"] * .6, 0, 0), (0, C["y"], 0))
    return out

def player_pose(names, c):
    C = dict(zip(PLAYER_CH, c)); d = C["dip"]
    return {
        "body": [[C["bx"], C["by"], C["bz"]], [0, d, 0]],
        "head": [[C["hx"], C["hy"], 0], [0, d, 0]],
        "right_arm": [[C["rx"], C["ry"] + C["by"], C["rz"]], [0, d, 0]],
        "left_arm": [[C["lx"], C["ly"] + C["by"], C["lz"]], [0, d, 0]],
        "right_forearm": [[C["re"], 0, 0], [0, 0, 0]], "left_forearm": [[C["le"], 0, 0], [0, 0, 0]],
        "right_leg": [[C["rl"], 0, 0], [0, 0, 0]], "left_leg": [[C["ll"], 0, 0], [0, 0, 0]],
        "right_shin": [[C["rk"], 0, 0], [0, 0, 0]], "left_shin": [[C["lk"], 0, 0], [0, 0, 0]],
    }

def r2(v): return round(v, 3)

def animations(model_id, clip_list, posefn, names, groups_uuid):
    """동작 → 블록벤치 애니메이션. 17개 키 (1/16마다), catmullrom 곡선"""
    out = []
    for idx, cl in enumerate(clip_list):
        length = cl["ticks"] / 20.0
        tracks = {}
        for k in range(17):
            u = k / 16
            pose = posefn(names, frame_at(cl, u))
            for bone, (rot, pos) in pose.items():
                tracks.setdefault(bone, []).append((u * length, rot, pos))
        animators = {}
        for bone, ks in tracks.items():
            if all(abs(v) < 1e-4 for _, r, p in ks for v in list(r) + list(p)): continue
            kfs = []
            use_pos = any(abs(v) > 1e-4 for _, _, p in ks for v in p)
            for i, (t, rot, pos) in enumerate(ks):
                # 게임(마인크래프트 모델) → 블록벤치: x·y 뒤집힘, 각도는 도
                kfs.append({"channel": "rotation", "data_points": [{"x": r2(-math.degrees(rot[0])), "y": r2(-math.degrees(rot[1])), "z": r2(math.degrees(rot[2]))}],
                            "uuid": uid(model_id, idx, bone, "r", i), "time": r2(t), "color": -1, "interpolation": "catmullrom"})
                if use_pos:
                    kfs.append({"channel": "position", "data_points": [{"x": r2(-pos[0]), "y": r2(-pos[1]), "z": r2(pos[2])}],
                                "uuid": uid(model_id, idx, bone, "p", i), "time": r2(t), "color": -1, "interpolation": "catmullrom"})
            animators[groups_uuid.get(bone, uid(model_id, "g", bone))] = {"name": bone, "type": "bone", "keyframes": kfs}
        out.append({"uuid": uid(model_id, "anim", idx), "name": f"{idx:02d}_{cl['name']}", "loop": "hold" if cl["hold"] else "once",
                    "override": False, "length": r2(length), "snapping": 20, "selected": False, "anim_time_update": "",
                    "blend_weight": "", "start_delay": "", "loop_delay": "", "animators": animators})
    return out

# ------------------------------------------------------------------ 모델 읽기 (gen/*.java)
LINE = re.compile(r'(?:PartDefinition (\w+) = )?(\w+)\.addOrReplaceChild\("(\w+)", CubeListBuilder\.create\(\)(.*?), PartPose\.offsetAndRotation\(([^)]*)\)\);')
def fl(s): return float(s.strip().rstrip("F"))

def read_java_model(path):
    src = open(path, encoding="utf-8").read()
    tw, th = map(int, re.search(r'LayerDefinition\.create\(mesh, (\d+), (\d+)\)', src).groups())
    var = {"root": None}; parts = {}; order = []
    for m in LINE.finditer(src):
        v, parent_var, name, cubes_s, pose = m.groups()
        parent = var.get(parent_var)
        pv = [fl(x) for x in pose.split(",")]
        cubes = []; u = vv = 0
        for tok in re.finditer(r'\.texOffs\((\d+), (\d+)\)|\.addBox\(([^)]*)\)', cubes_s):
            if tok.group(1) is not None: u, vv = int(tok.group(1)), int(tok.group(2))
            else:
                b = [fl(x) for x in tok.group(3).split(",")[:6]]
                cubes.append((u, vv, *b))
        parts[name] = {"parent": parent, "pivot": pv[:3], "rot": pv[3:6], "cubes": cubes}
        order.append(name)
        if v: var[v] = name
        var.setdefault(name, name)
    return tw, th, parts, order

def box_faces(u, v, w, h, d, tex_id=0):
    fl_ = [("north", (d, d), (w, h)), ("east", (0, d), (d, h)), ("south", (d * 2 + w, d), (w, h)), ("west", (d + w, d), (d, h)),
           ("up", (d + w, d), (-w, -d)), ("down", (d + w * 2, 0), (-w, d))]
    return {f: {"uv": [u + fr[0], v + fr[1], u + fr[0] + sz[0], v + fr[1] + sz[1]], "texture": tex_id} for f, fr, sz in fl_}

def build_bbmodel(model_id, tw, th, parts, order, tex_png, clip_list, posefn, fmt_note):
    absp = {}
    def abs_pivot(n):
        if n in absp: return absp[n]
        p = parts[n]; base = abs_pivot(p["parent"]) if p["parent"] else (0, 0, 0)
        absp[n] = tuple(base[i] + p["pivot"][i] for i in range(3)); return absp[n]
    elements, groups, guid = [], {}, {}
    for n in order:
        P = abs_pivot(n); p = parts[n]
        g = {"name": n, "origin": [r2(-P[0]), r2(24 - P[1]), r2(P[2])],
             "rotation": [r2(-math.degrees(p["rot"][0])), r2(-math.degrees(p["rot"][1])), r2(math.degrees(p["rot"][2]))],
             "color": 0, "uuid": uid(model_id, "g", n), "export": True, "mirror_uv": False, "isOpen": False, "locked": False,
             "visibility": True, "autouv": 0, "children": []}
        guid[n] = g["uuid"]
        for ci, (u, v, x, y, z, w, h, d) in enumerate(p["cubes"]):
            mn = (P[0] + x, P[1] + y, P[2] + z); mx = (mn[0] + w, mn[1] + h, mn[2] + d)
            e = {"name": f"{n}_{ci}", "box_uv": True, "rescale": False, "locked": False, "render_order": "default", "allow_mirror_modeling": True,
                 "from": [r2(-mx[0]), r2(24 - mx[1]), r2(mn[2])], "to": [r2(-mn[0]), r2(24 - mn[1]), r2(mx[2])],
                 "autouv": 0, "color": 0, "origin": g["origin"], "uv_offset": [u, v], "faces": box_faces(u, v, w, h, d),
                 "type": "cube", "uuid": uid(model_id, "c", n, ci)}
            elements.append(e); g["children"].append(e["uuid"])
        groups[n] = g
    outliner = []
    for n in order:
        par = parts[n]["parent"]
        (groups[par]["children"] if par else outliner).append(groups[n])
    textures = []
    if tex_png:
        textures.append({"path": "", "name": f"{model_id}.png", "folder": "", "namespace": "", "id": "0", "group": "", "width": tw, "height": th,
                         "uv_width": tw, "uv_height": th, "particle": False, "use_as_default": False, "layers_enabled": False,
                         "sync_to_project": "", "render_mode": "default", "render_sides": "auto", "frame_time": 1, "frame_order_type": "loop",
                         "frame_order": "", "frame_interpolate": False, "visible": True, "internal": True, "saved": False,
                         "uuid": uid(model_id, "tex"), "relative_path": f"{model_id}.png",
                         "source": "data:image/png;base64," + base64.b64encode(tex_png).decode()})
    anims = animations(model_id, clip_list, posefn, set(order), guid)
    bb = {"meta": {"format_version": "4.10", "model_format": "modded_entity", "box_uv": True},
          "name": model_id, "model_identifier": model_id, "modded_entity_entity_class": "", "modded_entity_version": "Official",
          "modded_entity_flip_y": True, "visible_box": [1, 1, 0], "variable_placeholders": "", "variable_placeholder_buttons": [],
          "timeline_setups": [], "unhandled_root_fields": {}, "resolution": {"width": tw, "height": th},
          "elements": elements, "outliner": outliner, "textures": textures, "animations": anims}
    return bb, anims

def write(model_id, bb, anims):
    json.dump(bb, open(f"{OUT}/bbmodel/{model_id}.bbmodel", "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))


def snake(camel): return re.sub(r'(?<!^)(?=[A-Z])', '_', camel).lower()

# ------------------------------------------------------------------ 보스·몹
gen = f"{JAVA}/client/boss/gen"
ids = []
for fn in sorted(os.listdir(gen)):
    if not fn.endswith("Model.java"): continue
    mid = snake(fn[:-len("Model.java")])
    tw, th, parts, order = read_java_model(f"{gen}/{fn}")
    tp = f"{TEX}/{mid}.png"
    png = open(tp, "rb").read() if os.path.exists(tp) else None
    bb, an = build_bbmodel(mid, tw, th, parts, order, png, BOSS_CLIPS, boss_pose, "boss")
    write(mid, bb, an); ids.append(mid)
    print(mid, len(order), "parts", len(an), "anims", "tex" if png else "no-tex")

# ------------------------------------------------------------------ 플레이어 (64x64 스킨 배치, 팔꿈치·무릎 나뉨)
P = {
    "head": {"parent": None, "pivot": [0, 0, 0], "rot": [0, 0, 0], "cubes": [(0, 0, -4, -8, -4, 8, 8, 8)]},
    "body": {"parent": None, "pivot": [0, 0, 0], "rot": [0, 0, 0], "cubes": [(16, 16, -4, 0, -2, 8, 12, 4)]},
    "right_arm": {"parent": None, "pivot": [-5, 2, 0], "rot": [0, 0, 0], "cubes": [(40, 16, -3, -2, -2, 4, 6, 4)]},
    "right_forearm": {"parent": "right_arm", "pivot": [0, 4, 0], "rot": [0, 0, 0], "cubes": [(40, 22, -3, 0, -2, 4, 6, 4)]},
    "left_arm": {"parent": None, "pivot": [5, 2, 0], "rot": [0, 0, 0], "cubes": [(32, 48, -1, -2, -2, 4, 6, 4)]},
    "left_forearm": {"parent": "left_arm", "pivot": [0, 4, 0], "rot": [0, 0, 0], "cubes": [(32, 54, -1, 0, -2, 4, 6, 4)]},
    "right_leg": {"parent": None, "pivot": [-1.9, 12, 0], "rot": [0, 0, 0], "cubes": [(0, 16, -2, 0, -2, 4, 6, 4)]},
    "right_shin": {"parent": "right_leg", "pivot": [0, 6, 0], "rot": [0, 0, 0], "cubes": [(0, 22, -2, 0, -2, 4, 6, 4)]},
    "left_leg": {"parent": None, "pivot": [1.9, 12, 0], "rot": [0, 0, 0], "cubes": [(16, 48, -2, 0, -2, 4, 6, 4)]},
    "left_shin": {"parent": "left_leg", "pivot": [0, 6, 0], "rot": [0, 0, 0], "cubes": [(16, 54, -2, 0, -2, 4, 6, 4)]},
}
ORDER = ["head", "body", "right_arm", "right_forearm", "left_arm", "left_forearm", "right_leg", "right_shin", "left_leg", "left_shin"]
# 기본 스킨 대신 부위별 단색 텍스처 (64x64)
from PIL import Image, ImageDraw
img = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); dr = ImageDraw.Draw(img)
for (x, y, w, h), col in [((0, 0, 32, 16), (224, 182, 150)), ((16, 16, 24, 16), (60, 110, 190)), ((40, 16, 16, 16), (224, 182, 150)),
                          ((32, 48, 16, 16), (224, 182, 150)), ((0, 16, 16, 16), (70, 60, 120)), ((16, 48, 16, 16), (70, 60, 120))]:
    dr.rectangle([x, y, x + w - 1, y + h - 1], fill=col + (255,))
dr.rectangle([8, 8, 15, 15], fill=(200, 160, 130, 255)); dr.rectangle([9, 11, 10, 12], fill=(40, 40, 60, 255)); dr.rectangle([13, 11, 14, 12], fill=(40, 40, 60, 255))
import io; buf = io.BytesIO(); img.save(buf, "PNG")
bb, an = build_bbmodel("player", 64, 64, P, ORDER, buf.getvalue(), PLAYER_CLIPS, player_pose, "player")
write("player", bb, an)
print("player", len(an), "anims")

