"""크로노스 (시간의 땅): 보스 2종 + 몹 3종
   python chronos.py <root> [미리보기.png]   모델·텍스처·GeneratedChronosModels.java 만 새로 씀 (다른 보스는 건드리지 않음)"""
import math, sys
import bosses3
from bosses3 import *
from bosses3 import rounded, shard, stack

BOSS, MOB = {}, {}
def boss(fn): BOSS[fn.__name__] = fn; return fn
def mob(fn): MOB[fn.__name__] = fn; return fn


def gear(name, x, y, z, r=4, m1="brass", m2="gold", hub="iron", rot=(0, 0, 0), t=1):
    n = 8 if r < 7 else 12
    teeth_ = [C(math.cos(i * 2 * math.pi / n) * r, math.sin(i * 2 * math.pi / n) * r, 0, 2, 2, t, m2) for i in range(n)]
    return P(name, (x, y, z), rot, [C(0, 0, 0, r * 1.7, r * 1.2, t, m1), C(0, 0, 0, r * 1.2, r * 1.7, t, m1), C(0, 0, 0, r * 1.5, r * 1.5, t, m1), C(0, 0, -0.6, 2.4, 2.4, t, hub)] + teeth_, field=True)


def dial(cx, cy, z, r, face, rim, tick):
    """시계판: 둥근 판 + 테 + 열두 눈금"""
    out = [C(cx, cy, z, r * 2, r * 1.1, 1, face), C(cx, cy, z, r * 1.1, r * 2, 1, face), C(cx, cy, z, r * 1.6, r * 1.6, 1, face)]
    for i in range(24):
        a = i * math.pi / 12
        out.append(C(cx + math.cos(a) * (r + .6), cy + math.sin(a) * (r + .6), z - .3, 1.8, 1.8, 2, rim))
    for i in range(12):
        a = i * math.pi / 6; q = 1.6 if i % 3 == 0 else 1
        out.append(C(cx + math.cos(a) * (r - 1.6), cy + math.sin(a) * (r - 1.6), z - .7, q, q, 1, tick))
    return out


def hand(name, x, y, z, L, w, mat, rot):
    return P(name, (x, y, z), (0, 0, rot), [C(0, -L / 2, 0, w, L, 1, mat), C(0, -L * .72, 0, w * 2.2, 1.4, 1, mat), C(0, -L - .6, 0, 1, 1.4, 1, mat), C(0, 0, 0, w * 2, w * 2, 1, mat)], field=False)


@boss
def chrono():
    """시계태엽 거신 크로노: 가슴이 커다란 시계, 등 뒤에 도는 열두 눈금 고리, 오른손에 시곗바늘 대검, 왼손에 흔들추"""
    m = {"gold": M(0xD8A848, "metal"), "brass": M(0xB07A34, "plate", trim=0x6A4418), "iron": M(0x34384C, "metal"), "dark": M(0x1C1E2C, "metal"), "ivory": M(0xEFE6D0, "plain"),
         "navy": M(0x26345E, "plate", trim=0xD8A848), "cloth": M(0x2A2E62, "robe", trim=0xD8A848, glow=0x8FE8FF), "time": M(0x8FE8FF, glow_all=True), "gem": M(0x60D0FF, "gem", glow=0xB0F4FF),
         "glass": M(0x8FD8F0, "crystal", glow=0xC8F8FF), "rivet": M(0xF4D68A, "plain"), "rune": M(0x242A48, "rune", glow=0x8FE8FF)}
    m["face"] = FACE3(m["ivory"], 0x60E0FF, kind="mask", eye_y=0.42, mark_col=0xD8A848)
    crown = [C(0, -10.4, 0, 12.5, 2, 11.5, "gold")]
    for i in range(12):
        a = i * math.pi / 6; hh = 7 if i == 9 else 5 if i % 3 == 0 else 3
        crown.append(C(math.cos(a) * 5.8, -11 - hh / 2, math.sin(a) * 5.2, 1.4, hh, 1.4, "time" if i % 3 == 0 else "gold"))
    head = P("head", (0, -34, -2), (0, 0, 0), rounded(0, -5, 0, 11, 10.5, 10, "navy", 1.5) + [C(0, -4.8, -5.2, 9, 9.5, 1, "ivory", {"front": m["face"]}), C(0, 0.6, 0, 10, 1.6, 10, "gold"),
             C(-6, -5, 0, 1.4, 5, 5, "gold"), C(6, -5, 0, 1.4, 5, 5, "gold"), C(-6.8, -5, 0, 1, 2.4, 2.4, "gem"), C(6.8, -5, 0, 1, 2.4, 2.4, "gem"), C(0, 2.2, -3.5, 4, 3.5, 2, "gold")] + crown)
    # 시곗바늘 대검
    sword = [C(0, 12.5, -1, 2.4, 9, 2.4, "dark"), C(0, 8, -1, 4, 2, 4, "gold"), C(0, 17.5, -1, 11, 2.4, 3.4, "gold"), C(0, 17.5, -3, 3.4, 3.4, 1, "gem"), C(-6.4, 17.5, -1, 2, 5, 2.4, "gold"), C(6.4, 17.5, -1, 2, 5, 2.4, "gold"),
             C(0, 28, -1, 5, 19, 1.4, "navy"), C(0, 28, -1, 1.6, 19, 2.2, "time"), C(0, 39.5, -1, 9, 3, 2, "gold"), C(0, 44, -1, 6, 6, 1.4, "navy"), C(0, 44, -1, 1.6, 6, 2.2, "time"), C(0, 48.5, -1, 3.4, 3.4, 1.4, "gold"), C(0, 51.5, -1, 1.4, 3, 1.2, "time")]
    ra = arm("right", (-15, -29, 0), (7, 12), (7, 11), "navy", None,
             extra_upper=rounded(-1.5, -1, 0, 13, 8, 12, "brass", 1.5) + [C(-1.5, -5.6, 0, 9, 1.6, 9, "gold"), C(-1.5, -7.5, 0, 3, 3, 3, "gem"), C(-1.5, 3.6, 0, 13.6, 1.4, 12.6, "gold")],
             extra_fore=sword + [C(0, 3.5, 0, 9, 5, 9, "brass"), C(0, 6.6, 0, 9.6, 1.2, 9.6, "gold"), C(0, 3.5, -4.9, 3, 3, 1, "gem")])
    la = arm("left", (15, -29, 0), (7, 12), (7, 11), "navy", None,
             extra_upper=rounded(1.5, -1, 0, 13, 8, 12, "brass", 1.5) + [C(1.5, -5.6, 0, 9, 1.6, 9, "gold"), C(1.5, -7.5, 0, 3, 3, 3, "gem"), C(1.5, 3.6, 0, 13.6, 1.4, 12.6, "gold")],
             extra_fore=[C(0, 3.5, 0, 9, 5, 9, "brass"), C(0, 6.6, 0, 9.6, 1.2, 9.6, "gold"), C(0, 12.5, 0, 6, 5, 6, "iron"), C(0, 3.5, -4.9, 3, 3, 1, "gem")])
    pend = P("swayP1", (0, 15, 0), (0, 0, 0), [C(0, 4, 0, 1, 8, 1, "gold")], [P("swayP2", (0, 8, 0), (0, 0, 0), [C(0, 4, 0, 1, 8, 1, "gold")] + [C(0, 11, 0, 9, 5.5, 3, "gold"), C(0, 11, 0, 5.5, 9, 3, "gold"), C(0, 11, -1.8, 4, 4, 1, "gem")], field=False)], field=False)
    la.children[0].children.append(pend)
    torso = rounded(0, -18, 0, 25, 19, 14, "navy", 2) + dial(0, -18.5, -7.4, 8, "ivory", "gold", "iron") + [
        C(0, -29, 0, 27, 4, 15, "brass"), C(0, -31.4, 0, 14, 2, 10, "gold"), C(0, -7, 0, 18, 4, 12, "iron"), C(0, -4, 0, 20, 2.4, 13.4, "gold"), C(0, -4, -7, 4, 4, 1.4, "gem"),
        C(0, 0, 0, 17, 7, 11, "brass")]
    torso += [C(s * 11.4, y, -7.2, 1.4, 1.4, 1, "rivet") for s in (-1, 1) for y in (-26, -21, -16, -11)]
    torso += [C(0, -20, 7.6, 14, 14, 2, "iron"), C(0, -20, 8.6, 6, 6, 2, "gem")]
    # 등 뒤 고리: 열두 눈금
    hb = []
    for i in range(36):
        a = i * math.pi / 18
        hb.append(C(math.cos(a) * 25, math.sin(a) * 25, 0, 4.6, 4.6, 1.4, "gold" if i % 3 else "brass"))
    for i in range(12):
        a = i * math.pi / 6; q = 5 if i % 3 == 0 else 3
        hb.append(C(math.cos(a) * 20.5, math.sin(a) * 20.5, 0, q, q, 1.4, "time" if i % 3 == 0 else "glass"))
        hb.append(C(math.cos(a) * 29, math.sin(a) * 29, 0, 3, 3, 1.4, "time" if i % 3 == 0 else "gold"))
    halo = P("halo", (0, -24, 13), (0, 0, 0), hb, field=False)
    skirt = [P(f"swayS{i + 1}" if False else f"skirt{i}", (x, 1, z), (rx, ry, 0), [C(0, 6.5, 0, 9, 14, 1, "cloth"), C(0, 13.8, 0, 9.4, 1.2, 1.4, "gold")], field=False)
             for i, (x, z, rx, ry) in enumerate(((0, -6.4, R(-8), 0), (-9.4, 0, 0, R(90)), (9.4, 0, 0, R(90)), (0, 6.4, R(8), 0)))]
    capeP = cape((0, -29, 8), 5, 24, 9, "cloth")
    body = P("body", (0, -4, 0), (0, 0, 0), torso, [head, ra, la, halo, capeP, hand("spin_h1", 0, -18.5, -8.8, 6, 1.2, "dark", 0), hand("hand_h", 0, -18.5, -9.3, 4, 1.6, "time", R(70)),
             gear("spin_g1", -9, -5, -7.2, 3.4), gear("spin_g2", 9, -5, -7.2, 3.4)] + skirt)
    def sl(name, x):
        l = leg(name, (x, 0, 0), (8, 12), (8, 12), "navy", None, None)
        l.boxes += rounded(0, 2.5, 0, 10, 6, 10, "brass", 1.5)
        l.children[0].boxes += [C(0, 0, -4.4, 6, 5, 2, "gold"), C(0, 0, -5.6, 2.4, 2.4, 1, "gem"), C(0, 9.4, -1, 11, 5, 13, "brass"), C(0, 11.6, -1, 12, 1.2, 14, "gold")]
        return l
    return [body, sl("right_leg", -6.5), sl("left_leg", 6.5)], m


@boss
def escapel():
    """태엽 기사단장 에스카펠: 날씬한 은빛 태엽 기사, 등에 태엽 열쇠, 분침·시침 쌍검, 짧은 어깨 망토"""
    m = {"steel": M(0xC6CCDC, "plate", trim=0x7C86A4), "gold": M(0xE0B050, "metal"), "dark": M(0x23263A, "metal"), "red": M(0x9A2436, "robe", trim=0xE0B050, glow=0xFFD070), "time": M(0xFFD070, glow_all=True),
         "gem": M(0xFFC850, "gem", glow=0xFFF0B0), "blade": M(0xDDE8F8, "crystal", glow=0xFFE9A0), "brass": M(0xB07A34, "metal"), "iron": M(0x3C4058, "metal"), "plume": M(0xB02A40, "feather", accent=0xE05060)}
    m["face"] = FACE3(m["steel"], 0xFFD070, kind="visor", eye_y=0.45)
    plume = chain("swayH", 4, (0, -10.5, 2), 4, 2.6, 1.6, "plume", h0=6, h1=3, rot=(R(-25), 0, 0))
    head = P("head", (0, -25, -1), (0, 0, 0), rounded(0, -4.6, 0, 8.4, 9, 8.6, "steel", 1) + [C(0, -4.6, -4.4, 7, 8, 1, "steel", {"front": m["face"]}), C(0, -9.6, 0, 2, 2, 9, "gold"), C(0, -1, -4.8, 2.4, 3.4, 1.4, "gold"),
             C(-4.8, -5, 0, 1.2, 4, 4, "gold"), C(4.8, -5, 0, 1.2, 4, 4, "gold"), C(-5.4, -8.5, 1.5, 1, 6, 2.4, "gold"), C(5.4, -8.5, 1.5, 1, 6, 2.4, "gold"), C(0, 0.4, 0, 7, 1.4, 7, "gold")], [plume])
    def blade(L):
        return [C(0, 10, -1, 1.6, 6, 1.6, "dark"), C(0, 13.4, -1, 7, 1.4, 2.4, "gold"), C(0, 13.4, -2.4, 2.4, 2.4, 1, "gem"), C(0, 14 + L / 2, -1, 2.8, L, 1, "blade"), C(0, 14 + L / 2, -1, 1, L, 1.6, "time"),
                C(0, 14 + L * .68, -1, 5.4, 2, 1.4, "gold"), C(0, 14 + L + 1.4, -1, 1.4, 3, 1, "blade")]
    def ar(side, s, L):
        return arm(side, (s * 9, -21, 0), (4.4, 9), (4.4, 9), "iron", None, extra_upper=rounded(s * 1, -1, 0, 8.4, 6, 8, "steel", 1) + [C(s * 1, 2.4, 0, 8.8, 1, 8.4, "gold"), C(s * 3, -4.4, 0, 1.6, 4, 5, "gold")],
                   extra_fore=[C(0, 3, 0, 6, 5, 6, "steel"), C(0, 5.8, 0, 6.6, 1, 6.6, "gold"), C(0, 8.4, 0, 4.4, 3, 4.4, "dark")] + blade(L))
    ra, la = ar("right", -1, 24), ar("left", 1, 16)
    torso = rounded(0, -15, 0, 14.5, 13, 9, "steel", 1.5) + dial(0, -15.4, -4.8, 3.6, "dark", "gold", "time") + [C(0, -21.4, 0, 16, 2.4, 9.4, "gold"), C(0, -7.4, 0, 10, 5, 7, "iron"), C(0, -4.4, 0, 12.4, 2, 8.6, "gold"), C(0, -4.4, -4.6, 3, 3, 1, "gem"),
             C(0, -1.4, 0, 11.4, 5, 7.6, "steel")]
    # 태엽 열쇠 (등)
    key = P("spin_key", (0, -14, 9.5), (0, 0, 0), [C(0, 0, -2.4, 2, 2, 5, "brass"), C(-4.6, 0, 1, 7, 6, 1.6, "gold"), C(4.6, 0, 1, 7, 6, 1.6, "gold"), C(-4.6, 0, 1, 3, 2.4, 2, "dark"), C(4.6, 0, 1, 3, 2.4, 2, "dark"), C(0, 0, 1, 3, 3, 2.4, "gem")], field=False)
    tas = [P(f"tasset{i}", (x, -1, z), (rx, 0, rz), [C(0, 4.4, 0, w, 9, 1.2 if z else d, "red" if z else "steel"), C(0, 8.8, 0, w + .6, 1, 1.6 if z else d + .6, "gold")], field=False)
           for i, (x, z, rx, rz, w, d) in enumerate(((0, -4.4, R(-8), 0, 6, 1), (0, 4.4, R(8), 0, 9, 1), (-6.2, 0, 0, R(12), 1.4, 7), (6.2, 0, 0, R(-12), 1.4, 7)))]
    capeP = cape((0, -21, 5.4), 4, 13, 7, "red")
    ring = P("ring", (0, -13, 0), (0, 0, 0), [], ring_of("tk", 12, 17, 1.6, "time", tilt=.18))
    body = P("body", (0, 0, 0), (0, 0, 0), torso, [head, ra, la, capeP, key, ring] + tas)
    def sl(name, x):
        l = leg(name, (x, 1, 0), (5, 11.5), (5, 11.5), "iron", None, None)
        l.boxes += [C(0, 5, -.6, 6, 7, 6, "steel")]
        l.children[0].boxes += [C(0, 0, -2.8, 4, 4, 2, "gold"), C(0, 5.4, 0, 6.2, 7, 6.2, "steel"), C(0, 9.8, -1, 6, 3, 8.4, "steel"), C(0, 11, -1, 6.4, 1, 9, "gold")]
        return l
    return [body, sl("right_leg", -3.4), sl("left_leg", 3.4)], m


# ======================= 몹 =======================
MM = {"steel": 0xAEB6CC, "gold": 0xD8A848, "dark": 0x23263A}

@mob
def clock_soldier():
    m = {"red": M(0x8E2638, "cloth", trim=0xD8A848), "gold": M(0xD8A848, "metal"), "iron": M(0x4A5068, "metal"), "ivory": M(0xEBDCC0, "plain"), "dark": M(0x20222E, "fur"), "blade": M(0xC8D4E8, "metal"), "time": M(0x8FE8FF, glow_all=True)}
    m["face"] = FACE(m["ivory"], 0x60D8FF, mode="two", mouth=0x5A3A28)
    head = P("head", (0, -10, 0), (0, 0, 0), [C(0, -3.2, 0, 6, 6, 6, "ivory", {"front": m["face"]}), C(0, -8.6, 0, 7, 6, 7, "dark"), C(0, -5.8, -1, 7.4, 1, 8.4, "gold"), C(0, -8.6, -3.8, 3, 3, .6, "gold"), C(0, -12.4, -2.6, 1.4, 3, 1.4, "time")])
    lance = [C(0, 8, -2, 1.2, 30, 1.2, "iron"), C(0, 24, -2, 3, 1.2, 3, "gold"), C(0, 27.5, -2, 2.4, 6, 1, "blade"), C(0, 31.4, -2, 1, 2, 1, "blade"), C(0, -7.4, -2, 2, 1.4, 2, "gold")]
    ra = arm("right", (-5.4, -8.6, 0), (3, 6), (3, 6), "red", "gold", shoulder="gold", extra_fore=lance)
    la = arm("left", (5.4, -8.6, 0), (3, 6), (3, 6), "red", "gold", shoulder="gold", extra_fore=[C(2, 4, 0, 1.2, 8, 8, "iron"), C(2.6, 4, 0, 1, 4, 4, "gold"), C(3.2, 4, 0, .6, 1.6, 1.6, "time")])
    key = P("spin_key", (0, -4.6, 4.6), (0, 0, 0), [C(0, 0, -1, 1, 1, 3, "iron"), C(-2.4, 0, .6, 3.6, 3, 1, "gold"), C(2.4, 0, .6, 3.6, 3, 1, "gold")], field=False)
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -4, 0, 8, 12, 4.6, "red"), C(0, -8.4, 0, 8.6, 1.4, 5, "gold"), C(0, 1.4, 0, 8.6, 1.6, 5.2, "iron"), C(0, 1.4, -2.8, 2, 2, .6, "gold"), *[C(s * 2, y, -2.5, 1, 1, .5, "gold") for s in (-1, 1) for y in (-6.4, -4, -1.6)]], [head, ra, la, key])
    legs = [leg("right_leg", (-2.1, 2, 0), (3.2, 11), (3.2, 11), "iron", "gold", None), leg("left_leg", (2.1, 2, 0), (3.2, 11), (3.2, 11), "iron", "gold", None)]
    return [body] + legs, m


@mob
def gear_drone():
    m = {"brass": M(0xB07A34, "metal"), "gold": M(0xE0B454, "metal"), "iron": M(0x3C4058, "metal"), "lens": M(0x60D8FF, "gem", glow=0xC0F8FF), "time": M(0x8FE8FF, glow_all=True), "foil": M(0xBFEFFF, "crystal", glow=0xE8FFFF)}
    m["eye"] = FACE(m["iron"], 0x60E0FF, mode="one")
    big = gear("spin_big", 0, 0, 1.2, 7, "brass", "gold")
    legs_ = [P(f"swayL{i + 1}" if i == 0 else f"claw{i}", (x, 4, 0), (0, 0, R(-x * 8)), [C(0, 2.4, 0, 1, 5, 1, "iron"), C(0, 5, -.6, 1, 1.4, 2, "gold")], field=False) for i, x in enumerate((-2.4, 2.4))]
    wings = [wing("right", (-4, -3, 2), "gold", "foil", span=14, depth=6, fingers=2, rot=(0, R(10), R(-15))), wing("left", (4, -3, 2), "gold", "foil", span=14, depth=6, fingers=2, rot=(0, R(-10), R(15)))]
    body = P("body", (0, 8, 0), (0, 0, 0), rounded(0, 0, 0, 7.4, 7.4, 7, "iron", 1) + [C(0, 0, -3.8, 5.4, 5.4, 1, "gold"), C(0, 0, -4.6, 3.6, 3.6, 1, "lens"), C(0, -4.4, 0, 3, 2, 3, "brass"), C(0, -6.4, 0, 1, 3, 1, "gold"), C(0, -8.2, 0, 2, 2, 2, "time")], [big] + legs_ + wings)
    return [body], m


@mob
def time_wraith():
    m = {"robe": M(0x2C2E58, "robe", trim=0xD8A848, glow=0x8FE8FF), "robe2": M(0x1C1D3A, "cloth"), "gold": M(0xD8A848, "metal"), "time": M(0x8FE8FF, glow_all=True), "void": M(0x06060E, "plain"), "sand": M(0xF0D890, glow_all=True), "glass": M(0x9FE0F4, "crystal", glow=0xD8FAFF), "bone": M(0xD8D0C0, "bone")}
    m["face"] = FACE(m["void"], 0x8FF0FF, mode="two")
    head = P("head", (0, -10, 0), (0, 0, 0), [C(0, -3.4, 0, 6, 6.4, 6, "void", {"front": m["face"]}), C(0, -3.6, 1, 8, 8, 7, "robe"), C(0, -8, 2, 6, 2, 6, "robe"), C(0, -9.4, 3.4, 3, 2, 3, "robe"), C(0, -7.2, -2.8, 7, 1, 1, "gold")])
    glass_ = [C(0, 10, -3, 5, 1, 5, "gold"), C(0, 18, -3, 5, 1, 5, "gold"), C(0, 12, -3, 3.4, 3, 3.4, "glass"), C(0, 14, -3, 1.4, 1.4, 1.4, "sand"), C(0, 16, -3, 3.4, 3, 3.4, "sand"), C(-2, 14, -3, .8, 7, .8, "gold"), C(2, 14, -3, .8, 7, .8, "gold")]
    ra = arm("right", (-5, -8.6, 0), (3, 5), (3.4, 6), "robe", "bone", extra_fore=glass_)
    la = arm("left", (5, -8.6, 0), (3, 5), (3.4, 6), "robe", "bone")
    dialp = P("halo", (0, -9, 5), (0, 0, 0), [C(math.cos(i * math.pi / 6) * 8, math.sin(i * math.pi / 6) * 8, 0, 1.6 if i % 3 else 2.6, 1.6 if i % 3 else 2.6, 1, "gold" if i % 3 else "time") for i in range(12)], field=False)
    tail = chain("tail", 5, (0, 3, 0), 3.4, 8, 2, "robe", axis="y", h0=6, h1=2)
    rag = [P(f"sway{c}1", (x, 3, z), (0, 0, R(-x * 3)), [C(0, 4.4, 0, 2.4, 9, 1, "robe2")], [P(f"sway{c}2", (0, 8.6, 0), (0, 0, 0), [C(0, 2.4, 0, 1.6, 5, 1, "robe2")], field=False)], field=False) for c, x, z in (("A", -3.4, -1), ("B", 3.4, -1), ("C", 0, 2.6))]
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -3, 0, 8, 12, 5.4, "robe"), C(0, -8.6, 0, 9.4, 2, 6.4, "gold"), C(0, -4.4, -2.9, 2.6, 2.6, .6, "time"), C(0, 2.6, 0, 8.4, 1.4, 5.8, "gold")], [head, ra, la, dialp, tail] + rag)
    return [body], m


if __name__ == "__main__":
    from PIL import Image
    from bosses import java_model, camel
    from bosses2 import HD, check_unique
    from hd import hdify
    from rounding import round_model
    from ao import bake
    from bossgen import preview, pack, paint, Part
    root_dir = sys.argv[1]
    jdir = f"{root_dir}/src/main/java/com/elementalweapons/client/boss/gen"; tdir = f"{root_dir}/src/main/resources/assets/elementalweapons/textures/entity"
    S = 460; sheet = Image.new("RGBA", (5 * S, 2 * S), (34, 34, 46, 255))
    for i, (mid, fn) in enumerate({**BOSS, **MOB}.items()):
        roots, mats = fn(); check_unique(roots); hdify(roots, HD)
        n0, n1 = round_model(roots)
        root = Part("root", children=roots, field=False)
        for tw in ((512, 1024, 2048) if mid in BOSS else (128, 256, 512, 1024)):
            try: pack(root, tw, tw); break
            except SystemExit: continue
        tex, glow = paint(root, tw, tw, mats, seed=sum(map(ord, mid)))
        tex = bake(root, tex, glow)
        tex.save(f"{tdir}/{mid}.png"); glow.save(f"{tdir}/{mid}_glow.png")
        cls = camel(mid) + "Model"
        open(f"{jdir}/{cls}.java", "w", encoding="utf-8", newline="\n").write(java_model(cls, roots, tw, tw).replace("tools/bossgen/bosses.py", "tools/bossgen/chronos.py"))
        for k, yaw in enumerate((-35, 145)):
            sheet.paste(preview(root, tex, size=S, yaw=yaw, pitch=10, glow=glow), (i * S, k * S))
        print(mid, tw, f"boxes {n0}->{n1}", flush=True)
    if len(sys.argv) > 2: sheet.convert("RGB").save(sys.argv[2])
