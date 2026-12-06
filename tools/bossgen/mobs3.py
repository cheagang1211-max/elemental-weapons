"""속성별 추가 몹 14종 HD 모델 (모서리 둥글리기 포함). 사용법: python3 tools/bossgen/mobs3.py <프로젝트 루트>"""
import math, sys, os
sys.path.insert(0, os.path.dirname(__file__))
from bossgen import Part, pack, paint, preview
from materials2 import M, FACE
from shapes import P, C, B, chain, bend_chain, spikes, wing, cape, ring_of, claws, teeth, R
from bosses2 import leg, arm, check_unique
from hd import hdify
from PIL import Image
HD = 2
SPECS = {}
def spec(fn): SPECS[fn.__name__] = fn; return fn


def quad_legs(y, x, zf, zb, thigh, shin, mat, foot=None, claw=None):
    return [leg("right_leg", (-x, y, zb), thigh, shin, mat, foot, claw), leg("left_leg", (x, y, zb), thigh, shin, mat, foot, claw),
            leg("front_right_leg", (-x, y, zf), thigh, shin, mat, foot, claw, knee_name="front_right_leg2"),
            leg("front_left_leg", (x, y, zf), thigh, shin, mat, foot, claw, knee_name="front_left_leg2")]


# ======================= 번개 =======================
@spec
def volt_hound():
    m = {"fur": M(0x1E2A5A, "fur"), "belly": M(0x3A4A8A, "fur"), "bolt": M(0x9FF3FF, glow_all=True), "claw": M(0xE8E4D0, "bone"), "metal": M(0xF0C040, "metal")}
    m["face"] = FACE(m["fur"], 0x9FF3FF, mode="two", brow=True)
    jaw = P("jaw", (0, 1.5, -4), (0, 0, 0), [C(0, 0.5, -2, 4, 1.5, 4, "fur"), *teeth(-1.5, 1.5, -0.5, -3.5, "claw", up=True)])
    ears = [C(-2.5, -4.5, -1, 1.5, 3, 1.5, "fur"), C(2.5, -4.5, -1, 1.5, 3, 1.5, "fur"), C(-2.5, -5, -1.6, 0.8, 2, 0.5, "bolt"), C(2.5, -5, -1.6, 0.8, 2, 0.5, "bolt")]
    head = P("head", (0, -2, -7), (0, 0, 0), [C(0, -1, -2, 6, 5, 6, "fur", {"front": m["face"]}), C(0, 0.5, -6, 4, 3, 4, "fur"), C(0, -0.8, -8.1, 1.5, 1, 0.5, "claw"), *ears], [jaw])
    tail = chain("tail", 3, (0, -2, 7), 3, 2.5, 1.5, "fur", axis="z", decor=lambda i, w, h, L: [C(0, -h / 2 - 0.5, L / 2, 1, 1, 2, "bolt")])
    tail.rot = (R(25), 0, 0)
    stripes = [C(0, -3.6, z, 7, 0.4, 1, "bolt") for z in (-4, -1, 2, 5)]
    body = P("body", (0, 13, 0), (0, 0, 0), [C(0, -1, 0, 7, 6, 14, "fur"), C(0, 2.2, 0, 5, 1, 11, "belly"), C(0, -2, -6, 8, 7, 4, "fur"), C(0, -1.5, -8, 8.5, 2, 1, "metal"), *stripes] +
             spikes(3, 0, 0, -4.5, -5, 4, 2, 3, "bolt", w=1), [head, tail])
    return [body] + quad_legs(15, 2.5, -5, 5, (2.5, 4.5), (2, 4.5), "fur", "belly", "claw"), m


@spec
def storm_caller():
    m = {"robe": M(0x1A2450, "robe", accent=0x3A5AAA), "trim": M(0xF0C040, "metal"), "skin": M(0x6A7AA0, "flesh"), "bolt": M(0x9FF3FF, glow_all=True),
         "wood": M(0x2A2030, "bark"), "orb": M(0xCFFFFF, "gem", glow=0x9FF3FF)}
    m["face"] = FACE(M(0x0A0A20, "plain"), 0x9FF3FF, mode="two")
    hood = [C(0, -4, 0.5, 8, 8, 8, "robe"), C(0, -8.5, 2.5, 4, 2, 4, "robe"), C(0, -0.5, -4.2, 8, 1, 0.5, "trim"), C(0, -8.6, -2, 1, 1, 1, "bolt")]
    head = P("head", (0, -10, 0), (0, 0, 0), [C(0, -3.5, -0.5, 6, 6, 6, "skin", {"front": m["face"]}), *hood])
    staff = [C(0, 4, -2, 1, 24, 1, "wood"), C(0, -9, -2, 3, 1, 3, "trim"), C(0, -11, -2, 3, 3, 3, "orb"), C(-1.5, -13.5, -2, 1, 3, 1, "bolt"), C(1.5, -13, -2, 1, 2, 1, "bolt")]
    ra = arm("right", (-5, -9, 0), (2.5, 6), (2.5, 6), "robe", "skin", shoulder="trim", extra_fore=staff)
    la = arm("left", (5, -9, 0), (2.5, 6), (2.5, 6), "robe", "skin", shoulder="trim", extra_fore=[C(0, 8, -1, 2, 2, 2, "bolt")])
    ring = P("ring", (0, -2, 0), (0, 0, 0), [], ring_of("sc", 6, 8, 1, "bolt", y=0, tilt=0.25))
    skirt = [C(0, 6, 0, 9, 8, 6, "robe"), C(0, 9.8, 0, 9.5, 0.6, 6.5, "trim")]
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -4, 0, 8, 12, 5, "robe"), C(0, -5, -2.7, 2, 10, 1, "trim"), C(0, -6, -2.9, 2, 2, 0.5, "bolt"), C(0, -9.5, 0, 9, 2, 6, "trim"), *skirt],
             [head, ra, la, ring])
    legs = [leg("right_leg", (-2, 2, 0), (3, 11), (3, 11), "robe", "wood"), leg("left_leg", (2, 2, 0), (3, 11), (3, 11), "robe", "wood")]
    return [body] + legs, m


# ======================= 불 =======================
@spec
def cinder_imp():
    m = {"skin": M(0xB8321C, "scale", accent=0x7A160C), "horn": M(0x2A1A16, "bone"), "fire": M(0xFFB040, glow_all=True), "belly": M(0xF08A3A, "plate"), "ash": M(0x3A2A24, "stone")}
    m["face"] = FACE(m["skin"], 0xFFE040, mode="two", mouth=0x2A0A05, teeth=True, brow=True)
    flame = chain("swayH", 3, (0, -6, 0), 2.5, 4, 1, "fire", axis="y", direction=-1, h0=4, h1=1)
    head = P("head", (0, -6, 0), (0, 0, 0), [C(0, -3, 0, 7, 6, 6, "skin", {"front": m["face"]}), C(-3, -6.5, 0.5, 1.5, 3, 1.5, "horn"), C(3, -6.5, 0.5, 1.5, 3, 1.5, "horn"),
             C(-4, -3.5, 0, 1.5, 2, 1, "skin"), C(4, -3.5, 0, 1.5, 2, 1, "skin")], [flame])
    ra = arm("right", (-4, -4.5, 0), (2, 3.5), (2, 3.5), "skin", None, extra_fore=claws(0, 4, -1, 3, "horn", spread=0.8, length=1.5))
    la = arm("left", (4, -4.5, 0), (2, 3.5), (2, 3.5), "skin", None, extra_fore=[C(0, 4.5, 0, 2.5, 2.5, 2.5, "fire")])
    tail = chain("tail", 3, (0, 2, 2), 3, 1.5, 1, "skin", axis="z")
    tail.rot = (R(30), 0, 0)
    t = tail
    while t.children: t = t.children[0]
    t.boxes.append(C(0, 0, 3, 2, 2, 2, "fire"))
    body = P("body", (0, 14, 0), (0, 0, 0), [C(0, -2, 0, 6, 7, 4, "skin"), C(0, -1.5, -2.2, 4, 5, 0.5, "belly"), C(0, 1.5, 0, 6.5, 1.5, 4.5, "ash")], [head, ra, la, tail])
    legs = [leg("right_leg", (-1.5, 15, 0), (2, 4), (2, 5), "skin", "ash"), leg("left_leg", (1.5, 15, 0), (2, 4), (2, 5), "skin", "ash")]
    return [body] + legs, m


@spec
def ember_bat():
    m = {"fur": M(0x3A1A14, "fur"), "wing": M(0x7A1E14, "veins", glow=0xFF9A30), "bone": M(0x2A1A16, "bone"), "fire": M(0xFFB040, glow_all=True), "fang": M(0xF4EEDC, "plain")}
    m["face"] = FACE(m["fur"], 0xFFC040, mode="two", mouth=0x1A0505, teeth=True)
    head = P("head", (0, -3, -3), (0, 0, 0), [C(0, -2, -1.5, 5, 5, 5, "fur", {"front": m["face"]}), C(-2, -5.5, -0.5, 1.5, 3, 1, "fur"), C(2, -5.5, -0.5, 1.5, 3, 1, "fur"),
             C(-2, -5.7, -1.1, 0.8, 2, 0.4, "fire"), C(2, -5.7, -1.1, 0.8, 2, 0.4, "fire")])
    rw = wing("right", (-2.5, -1.5, 0), "bone", "wing", span=16, depth=9, fingers=3, rot=(0, 0, R(-10)))
    lw = wing("left", (2.5, -1.5, 0), "bone", "wing", span=16, depth=9, fingers=3, rot=(0, 0, R(10)))
    body = P("body", (0, 14, 0), (0, 0, 0), [C(0, 0, 0, 5, 6, 5, "fur"), C(0, 0.5, -2.6, 3, 3, 0.5, "fire"), C(0, 3.5, 1, 3, 2, 3, "fur")], [head, rw, lw])
    legs = [leg("right_leg", (-1.2, 17, 0.5), (1, 2), (1, 2), "bone", None, "bone"), leg("left_leg", (1.2, 17, 0.5), (1, 2), (1, 2), "bone", None, "bone")]
    return [body] + legs, m


# ======================= 물 =======================
@spec
def reef_crab():
    m = {"shell": M(0xD04A3A, "plate"), "dark": M(0x7A2420, "plate"), "coral": M(0xFF8AC0, "crystal", glow=0xFFB0E0), "pearl": M(0xF4F0FF, "gem", glow=0xBFE8FF),
         "under": M(0xF0C8A0, "flesh"), "water": M(0x3FA0FF, glow_all=True)}
    m["face"] = FACE(m["shell"], 0x101010, mode="two", brow=False)
    eyes = [C(-2.5, -4.5, -5, 1, 3, 1, "dark"), C(2.5, -4.5, -5, 1, 3, 1, "dark"), C(-2.5, -6.5, -5, 1.6, 1.6, 1.6, "pearl"), C(2.5, -6.5, -5, 1.6, 1.6, 1.6, "pearl")]
    coral = [C(-4, -5.5, 1, 1, 4, 1, "coral"), C(-4.5, -7, 1, 2, 1, 1, "coral"), C(3, -5, 2, 1, 3, 1, "coral"), C(3.5, -6.5, 2, 2, 1, 1, "coral"), C(0, -4.5, 3.5, 2, 2, 2, "pearl")]
    pincer = lambda s: [C(0, 6, -1, 5, 3, 5, "shell"), C(s * 1, 8, -3.5, 2, 4, 2, "dark"), C(-s * 1.5, 7.5, -3.5, 1.5, 3, 1.5, "dark")]
    ra = arm("right", (-7, -1, -4), (3, 4), (4, 5), "dark", None, extra_fore=pincer(-1), rot=(R(-40), 0, 0))
    la = arm("left", (7, -1, -4), (3, 4), (4, 5), "dark", None, extra_fore=pincer(1), rot=(R(-40), 0, 0))
    body = P("body", (0, 16, 0), (0, 0, 0), [C(0, -1, 0, 13, 5, 11, "shell", {"front": m["face"]}), C(0, -3.8, 0, 11, 1.5, 9, "shell"), C(0, 2, 0, 11, 1.5, 9, "under"),
             C(0, -1, -5.7, 9, 1, 0.5, "water"), *eyes, *coral], [ra, la])
    legs = quad_legs(18, 5.5, -2, 3, (1.5, 3), (1.5, 3), "dark", None, "dark")
    for l in legs: l.rot = (0, 0, R(-25 if l.pivot[0] < 0 else 25))
    return [body] + legs, m


@spec
def tide_knight():
    m = {"a": M(0x2A6A9A, "plate"), "coral": M(0xFF8AC0, "crystal", glow=0xFFB0E0), "gold": M(0xE0C060, "metal"), "water": M(0x9FE0FF, glow_all=True),
         "shell": M(0xE8D8F0, "bone"), "cloth": M(0x1E3A5A, "cloth")}
    m["face"] = FACE(m["a"], 0x9FE0FF, mode="visor")
    fin = [C(0, -7, 1, 1, 3, 6, "coral"), C(0, -8.5, 3, 1, 2, 3, "coral")]
    head = P("head", (0, -10, 0), (0, 0, 0), [C(0, -3.5, 0, 7, 7, 7, "a", {"front": m["face"]}), C(0, -0.5, -3.8, 7.5, 1, 0.5, "gold"), *fin])
    lance = [C(0, 6, -2, 1, 26, 1, "gold"), C(0, -8, -2, 3, 2, 3, "shell"), C(0, -11, -2, 1, 5, 1, "water"), C(-1.5, -10, -2, 1, 3, 1, "water"), C(1.5, -10, -2, 1, 3, 1, "water")]
    ra = arm("right", (-5, -9, 0), (3, 6), (3, 6), "a", "gold", shoulder="shell", extra_fore=lance)
    la = arm("left", (5, -9, 0), (3, 6), (3, 6), "a", "gold", shoulder="shell", extra_fore=[C(2, 4, 0, 1, 9, 7, "shell"), C(2.6, 4, 0, 0.5, 3, 3, "water")])
    capeP = cape((0, -9, 2.8), 5, 8, 4, "cloth")
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -4, 0, 8, 12, 5, "a"), C(0, -6, -2.8, 3, 3, 0.5, "water"), C(0, 1.5, 0, 9, 2, 6, "gold"), C(0, -9.5, 0, 9, 2, 6, "shell")],
             [head, ra, la, capeP])
    legs = [leg("right_leg", (-2, 2, 0), (3, 11), (3, 11), "a", "gold", None, armor="shell"), leg("left_leg", (2, 2, 0), (3, 11), (3, 11), "a", "gold", None, armor="shell")]
    return [body] + legs, m


# ======================= 풀 =======================
@spec
def spore_shroom():
    m = {"cap": M(0xB83A5A, "plain"), "spot": M(0xFFE8F0, glow_all=True), "stem": M(0xF0E4C8, "bark"), "gill": M(0xD8B0A0, "cloth"), "moss": M(0x4A9A3A, "leaf"), "spore": M(0xC0FF7A, glow_all=True)}
    m["face"] = FACE(m["stem"], 0x2A6A1A, mode="two", mouth=0x3A2010)
    spots = [C(-4, -4.6, -2, 2, 0.5, 2, "spot"), C(3, -4.6, 1, 2.5, 0.5, 2.5, "spot"), C(-1, -4.6, 4, 2, 0.5, 2, "spot"), C(5.6, -2.5, -2, 0.5, 2, 2, "spot"),
             C(-5.6, -2.5, 2, 0.5, 2, 2, "spot"), C(1, -2.5, -5.6, 2, 2, 0.5, "spot")]
    cap = P("cap", (0, -4, 0), (0, 0, 0), [C(0, -2, 0, 11, 4, 11, "cap"), C(0, -4.2, 0, 7, 1, 7, "cap"), C(0, 0.3, 0, 9, 0.6, 9, "gill"), *spots,
            C(-2, -5, 0, 1, 1, 1, "spore"), C(2, -5.5, 1, 1, 1, 1, "spore")])
    ra = arm("right", (-3.5, -1, 0), (1.5, 3), (1.5, 3), "stem", "moss"); la = arm("left", (3.5, -1, 0), (1.5, 3), (1.5, 3), "stem", "moss")
    body = P("body", (0, 14, 0), (0, 0, 0), [C(0, 0, 0, 6, 8, 6, "stem", {"front": m["face"]}), C(0, 3.5, 0, 7, 1.5, 7, "moss")], [cap, ra, la])
    legs = [leg("right_leg", (-1.5, 18, 0), (2, 3), (2, 3), "stem", "moss"), leg("left_leg", (1.5, 18, 0), (2, 3), (2, 3), "stem", "moss")]
    return [body] + legs, m


@spec
def elder_treant():
    m = {"bark": M(0x4A3020, "bark"), "dark": M(0x2A1A10, "bark"), "leaf": M(0x2E6A2A, "leaf", accent=0x4A9A3A, glow=0xFF7AC0), "moss": M(0x5AAA4A, "leaf"),
         "glow": M(0xC0FF7A, glow_all=True), "petal": M(0xFF8AC0, glow_all=True)}
    m["face"] = FACE(m["bark"], 0xC0FF7A, mode="two", mouth=0x1A0A05, brow=True)
    crown = [C(0, -9, 0, 14, 6, 12, "leaf"), C(0, -13, 0, 10, 3, 9, "leaf"), C(-5, -11, -4, 2, 2, 2, "petal"), C(4, -12, 3, 2, 2, 2, "petal"), C(5, -8, -5, 2, 2, 2, "petal")]
    branches = [bend_chain("brL", (4, -6, 0), [(4, 1.5), (3, 1)], "bark", bend=(0, 0, R(30))), bend_chain("brR", (-4, -6, 0), [(4, 1.5), (3, 1)], "bark", bend=(0, 0, R(-30)))]
    head = P("head", (0, -11, 0), (0, 0, 0), [C(0, -3, 0, 8, 7, 7, "bark", {"front": m["face"]}), *crown], branches)
    fist = [C(0, 9, 0, 6, 5, 6, "dark"), C(0, 7, -3.2, 3, 2, 0.5, "glow"), C(-3, 10, 0, 1, 4, 1, "bark")]
    ra = arm("right", (-8, -9, 0), (4, 7), (4, 6), "bark", None, shoulder="moss", extra_fore=fist)
    la = arm("left", (8, -9, 0), (4, 7), (4, 6), "bark", None, shoulder="moss", extra_fore=fist)
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -4, 0, 12, 13, 8, "bark"), C(0, -5, -4.2, 4, 6, 0.5, "glow"), C(0, -10, 0, 13, 3, 9, "moss"), C(0, 2, 0, 12.5, 2, 8.5, "dark")] +
             spikes(3, -4, 4, -11, 2, 3, 2, 3, "leaf", w=2), [head, ra, la])
    root = lambda: claws(0, 11, -3, 3, "dark", spread=1.5, length=2)
    legs = [leg("right_leg", (-3.5, 2, 0), (5, 11), (5, 11), "bark", "dark"), leg("left_leg", (3.5, 2, 0), (5, 11), (5, 11), "bark", "dark")]
    for l in legs: l.children[0].boxes += root()
    return [body] + legs, m


# ======================= 바람 =======================
@spec
def storm_harpy():
    m = {"f": M(0xE8F4F2, "feather", accent=0x6AB8A0), "dark": M(0x3A7A74, "feather", accent=0x9FF3E8), "skin": M(0xD8C0A8, "flesh"), "gold": M(0xF0C040, "metal"),
         "tip": M(0xB8FFF0, glow_all=True), "talon": M(0x3A3A40, "metal")}
    m["face"] = FACE(m["skin"], 0x60FFE0, mode="two")
    hair = chain("swayH", 3, (0, -6, 3), 3, 6, 3, "dark", axis="y", h0=2, h1=1)
    head = P("head", (0, -10, 0), (0, 0, 0), [C(0, -3.5, 0, 6, 7, 6, "skin", {"front": m["face"]}), C(0, -7.2, 0.5, 7, 2, 7, "dark"), C(0, -6, -3.3, 6, 1, 0.5, "gold"),
             C(-3.6, -5, 1, 1, 3, 4, "f"), C(3.6, -5, 1, 1, 3, 4, "f")], [hair])
    rw = wing("right", (-3, -8, 2), "dark", "f", span=18, depth=10, fingers=3, rot=(R(10), R(-55), R(-35)))
    lw = wing("left", (3, -8, 2), "dark", "f", span=18, depth=10, fingers=3, rot=(R(10), R(55), R(35)))
    ra = arm("right", (-5, -9, 0), (2, 6), (2, 5), "f", "skin", extra_fore=[C(0, 8, -1, 1, 2, 3, "tip")])
    la = arm("left", (5, -9, 0), (2, 6), (2, 5), "f", "skin", extra_fore=[C(0, 8, -1, 1, 2, 3, "tip")])
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -4, 0, 7, 11, 4, "f"), C(0, -6, -2.2, 3, 3, 0.5, "tip"), C(0, 1.5, 0, 8, 3, 5, "dark")], [head, rw, lw, ra, la])
    legs = [leg("right_leg", (-2, 2, 0), (3, 10), (2, 12), "dark", "talon", "talon"), leg("left_leg", (2, 2, 0), (3, 10), (2, 12), "dark", "talon", "talon")]
    return [body] + legs, m


@spec
def zephyr_wolf():
    m = {"fur": M(0xDDEEF0, "fur"), "dark": M(0x6AB8A0, "fur"), "scarf": M(0x2A8A7A, "cloth"), "tip": M(0xB8FFF0, glow_all=True), "claw": M(0x3A3A40, "metal")}
    m["face"] = FACE(m["fur"], 0x40C0B0, mode="two", brow=True)
    jaw = P("jaw", (0, 1.5, -4), (0, 0, 0), [C(0, 0.5, -2, 4, 1.5, 4.5, "fur"), *teeth(-1.5, 1.5, -0.5, -4, "fur", up=True)])
    head = P("head", (0, -2, -7), (0, 0, 0), [C(0, -1, -2, 6, 5.5, 6, "fur", {"front": m["face"]}), C(0, 0.5, -6.5, 4, 3, 5, "fur"), C(0, -0.8, -9.1, 1.5, 1, 0.5, "claw"),
             C(-2.3, -5, -0.5, 1.6, 3.5, 1.5, "dark"), C(2.3, -5, -0.5, 1.6, 3.5, 1.5, "dark")], [jaw])
    tail = chain("tail", 3, (0, -2, 7), 3, 3.5, 2, "fur", axis="z", decor=lambda i, w, h, L: [C(0, 0, L, w * 0.7, h * 0.7, 1, "tip")] if i == 3 else [])
    tail.rot = (R(-15), 0, 0)
    scarf = chain("swayS", 3, (0, -2, -4), 2.5, 3, 2, "scarf", axis="z", h0=0.6, h1=0.5)
    scarf.rot = (R(-20), R(15), 0)
    body = P("body", (0, 13, 0), (0, 0, 0), [C(0, -1, 0, 7, 6.5, 13, "fur"), C(0, -1.5, -5.5, 8.5, 8, 5, "fur"), C(0, -1.5, -8, 9, 2.5, 1.5, "scarf"), C(0, -4.5, 2, 4, 1, 8, "dark")] +
             [C(-3.6, -1, z, 0.4, 1, 2, "tip") for z in (-1, 3)] + [C(3.6, -1, z, 0.4, 1, 2, "tip") for z in (-1, 3)], [head, tail, scarf])
    return [body] + quad_legs(16, 2.5, -5, 5, (2.5, 4), (2, 4), "fur", "dark", "claw"), m


# ======================= 어둠 =======================
@spec
def void_bat():
    m = {"fur": M(0x14101C, "fur"), "wing": M(0x2A1A3A, "veins", glow=0xB070FF), "bone": M(0x3A2A4A, "bone"), "v": M(0x9A3BEA, glow_all=True), "fang": M(0xE8E0F0, "plain")}
    m["face"] = FACE(m["fur"], 0xD080FF, mode="many", mouth=0x050008, teeth=True)
    head = P("head", (0, -3, -3), (0, 0, 0), [C(0, -2, -1.5, 5, 5, 5, "fur", {"front": m["face"]}), C(-2.2, -6, -0.5, 1.5, 4, 1, "fur"), C(2.2, -6, -0.5, 1.5, 4, 1, "fur"),
             C(0, -4.8, -1, 1, 1, 1, "v")])
    rw = wing("right", (-2.5, -1.5, 0), "bone", "wing", span=18, depth=10, fingers=4, rot=(0, 0, R(-10)))
    lw = wing("left", (2.5, -1.5, 0), "bone", "wing", span=18, depth=10, fingers=4, rot=(0, 0, R(10)))
    tail = chain("tail", 2, (0, 2, 2.5), 3, 1, 0.6, "bone", axis="z")
    body = P("body", (0, 14, 0), (0, 0, 0), [C(0, 0, 0, 5, 6, 5, "fur"), C(0, 0, -2.6, 2, 3, 0.5, "v"), C(0, 3.5, 1, 3, 2, 3, "fur")], [head, rw, lw, tail])
    legs = [leg("right_leg", (-1.2, 17, 0.5), (1, 2), (1, 2), "bone", None, "bone"), leg("left_leg", (1.2, 17, 0.5), (1, 2), (1, 2), "bone", None, "bone")]
    return [body] + legs, m


@spec
def bone_knight():
    m = {"a": M(0x2A2234, "plate"), "bone": M(0xD8D0C0, "bone"), "v": M(0x9A3BEA, glow_all=True), "cloth": M(0x3A1A4A, "cloth"), "blade": M(0x5A4A70, "metal"),
         "edge": M(0xB088FF, "crystal", glow=0xE0C0FF)}
    m["face"] = FACE(M(0x05000A, "plain"), 0xC060FF, mode="two")
    horns = [C(-4, -7, 0, 1, 3, 1, "bone"), C(-4.5, -9, -0.5, 1, 2, 1, "bone"), C(4, -7, 0, 1, 3, 1, "bone"), C(4.5, -9, -0.5, 1, 2, 1, "bone")]
    head = P("head", (0, -10, 0), (0, 0, 0), [C(0, -3.5, 0, 7, 7, 7, "a", {"front": m["face"]}), C(0, -1, -3.6, 5, 2, 0.5, "bone"), *horns])
    sword = [C(0, 9, -2, 1.5, 4, 1.5, "a"), C(0, 11.5, -2, 5, 1, 2, "bone"), C(0, 20, -2, 3, 16, 1, "blade"), C(0, 20, -2.6, 1, 16, 0.4, "edge")]
    ra = arm("right", (-5.5, -9, 0), (3, 6), (3, 6), "a", "bone", shoulder="bone", extra_fore=sword)
    la = arm("left", (5.5, -9, 0), (3, 6), (3, 6), "a", "bone", shoulder="bone")
    capeP = cape((0, -9, 2.8), 5, 8, 4, "cloth")
    ribs = [C(0, y, -2.7, 6, 0.6, 0.5, "bone") for y in (-7, -5.5, -4)]
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -4, 0, 8.5, 12, 5, "a"), C(0, -5.5, -2.9, 2, 2, 0.4, "v"), *ribs, C(0, 1.5, 0, 9, 2, 6, "bone")], [head, ra, la, capeP])
    legs = [leg("right_leg", (-2.2, 2, 0), (3, 11), (3, 11), "a", "bone", None, armor="bone"), leg("left_leg", (2.2, 2, 0), (3, 11), (3, 11), "a", "bone", None, armor="bone")]
    return [body] + legs, m


# ======================= 빛 =======================
@spec
def prism_golem():
    m = {"stone": M(0xF2F0E8, "stone"), "gold": M(0xE0B040, "metal"), "crys": M(0xFFF0A0, "crystal", glow=0xFFF4C0), "g": M(0xFFE27A, glow_all=True), "rune": M(0xF2F0E8, "rune", glow=0xFFE27A)}
    m["face"] = FACE(m["stone"], 0xFFE27A, mode="one")
    head = P("head", (0, -11, -1), (0, 0, 0), [C(0, -2.5, -1, 7, 6, 7, "stone", {"front": m["face"]}), C(0, -6, 0, 3, 3, 3, "crys"), C(-2.5, -6, 1, 1.5, 2.5, 1.5, "crys"), C(2.5, -6, 1, 1.5, 2.5, 1.5, "crys")])
    fist = [C(0, 10, 0, 7, 6, 7, "stone"), C(0, 8, -3.7, 4, 2, 0.5, "g"), C(-3, 12, -2, 2, 3, 2, "crys")]
    ra = arm("right", (-9, -9, 0), (5, 7), (5, 6), "rune", None, shoulder="gold", extra_fore=fist)
    la = arm("left", (9, -9, 0), (5, 7), (5, 6), "rune", None, shoulder="gold", extra_fore=fist)
    shards = [C(-4, -13, 2, 2, 5, 2, "crys"), C(0, -14, 3, 2, 6, 2, "crys"), C(4, -13, 2, 2, 5, 2, "crys"), C(-2, -12, 4, 1.5, 3, 1.5, "crys"), C(2, -12, 4, 1.5, 3, 1.5, "crys")]
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -4, 0, 14, 13, 9, "rune"), C(0, -5, -4.6, 4, 4, 0.5, "g"), C(0, 2.5, 0, 12, 3, 8, "gold"), *shards], [head, ra, la])
    legs = [leg("right_leg", (-3.5, 3, 0), (5, 10), (5, 11), "stone", "gold"), leg("left_leg", (3.5, 3, 0), (5, 10), (5, 11), "stone", "gold")]
    return [body] + legs, m


@spec
def seraph_wisp():
    m = {"core": M(0xFFF6D0, glow_all=True), "gold": M(0xE0B040, "metal"), "wing": M(0xF8F4E8, "feather", accent=0xFFE27A), "g": M(0xFFE27A, glow_all=True), "robe": M(0xF2F0E8, "cloth")}
    m["face"] = FACE(m["robe"], 0xFFC040, mode="visor")
    halo = P("halo", (0, -8, 1), (0, 0, 0), [], ring_of("sh", 6, 4, 1, "g"))
    head = P("head", (0, -7, 0), (0, 0, 0), [C(0, -3, 0, 6, 6, 6, "robe", {"front": m["face"]}), C(0, -6.4, 0, 6.5, 1, 6.5, "gold")], [halo])
    wings = [wing("right", (-3, -5, 2), "gold", "wing", span=16, depth=10, fingers=3, rot=(0, R(20), R(-25))),
             wing("left", (3, -5, 2), "gold", "wing", span=16, depth=10, fingers=3, rot=(0, R(-20), R(25))),
             wing("right2", (-2.5, 0, 2), "gold", "wing", span=10, depth=6, fingers=2, rot=(0, R(20), R(15))),
             wing("left2", (2.5, 0, 2), "gold", "wing", span=10, depth=6, fingers=2, rot=(0, R(-20), R(-15)))]
    ra = arm("right", (-4, -5, 0), (2, 4), (2, 4), "robe", "core"); la = arm("left", (4, -5, 0), (2, 4), (2, 4), "robe", "core")
    tail = chain("tail", 4, (0, 2, 0), 3, 5, 1, "robe", axis="y", h0=5, h1=1)
    ring = P("ring", (0, 2, 0), (0, 0, 0), [], ring_of("sr", 8, 7, 1, "g", y=0, tilt=0.2))
    body = P("body", (0, 8, 0), (0, 0, 0), [C(0, -2, 0, 7, 8, 5, "robe"), C(0, -2, -2.7, 3, 3, 0.5, "core"), C(0, -5.5, 0, 8, 1.5, 6, "gold")], [head, ra, la, tail, ring] + wings)
    return [body], m


SCALE = {"elder_treant": 1.3, "prism_golem": 1.3}

if __name__ == "__main__":
    from bosses import java_model, camel
    from rounding import round_model
    from ao import bake
    root_dir = sys.argv[1]
    jdir = f"{root_dir}/src/main/java/com/elementalweapons/client/boss/gen"; tdir = f"{root_dir}/src/main/resources/assets/elementalweapons/textures/entity"
    reg = []
    sheet = Image.new("RGBA", (5 * 260, 3 * 260), (34, 34, 46, 255))
    for i, (mid, fn) in enumerate(SPECS.items()):
        roots, mats = fn(); check_unique(roots); hdify(roots, HD)
        n0, n1 = round_model(roots)
        root = Part("root", children=roots, field=False)
        for tw in (128, 256, 512, 1024):
            try: pack(root, tw, tw); break
            except SystemExit: continue
        tex, glow = paint(root, tw, tw, mats, seed=sum(map(ord, mid)))
        tex = bake(root, tex, glow)
        tex.save(f"{tdir}/{mid}.png"); glow.save(f"{tdir}/{mid}_glow.png")
        cls = camel(mid) + "Model"
        open(f"{jdir}/{cls}.java", "w").write(java_model(cls, roots, tw, tw).replace("tools/bossgen/bosses.py", "tools/bossgen/mobs3.py"))
        reg.append((mid, cls))
        sheet.paste(preview(root, tex, size=260, yaw=-35, pitch=12, glow=glow), ((i % 5) * 260, (i // 5) * 260))
        print(mid, tw, f"boxes {n0}->{n1}")
    sheet.save("/tmp/mobs3_sheet.png")
    lines = []
    for mid, cls in reg:
        lines.append(f'		layer = new ModelLayerLocation(ElementalWeaponsMod.id("{mid}"), "main");\n		ModelLayerRegistry.registerModelLayer(layer, {cls}::createBodyLayer);\n		final ModelLayerLocation l_{mid} = layer;\n		EntityRenderers.register(ModMobs.MOBS.get("{mid}"), ctx -> new GenericBossRenderer<>(ctx, l_{mid}, {cls}::new, "{mid}", {SCALE.get(mid, 1.0) / HD}F, 0.5F));')
    imports = "\n".join(f"import com.elementalweapons.client.boss.gen.{c};" for _, c in reg)
    open(f"{root_dir}/src/main/java/com/elementalweapons/client/boss/GeneratedMobModels3.java", "w").write(f"""// 자동 생성 파일 (tools/bossgen/mobs3.py)
package com.elementalweapons.client.boss;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;

import com.elementalweapons.ElementalWeaponsMod;
import com.elementalweapons.mob.ModMobs;
{imports}

public final class GeneratedMobModels3 {{
	private GeneratedMobModels3() {{}}

	public static void register() {{
		ModelLayerLocation layer;
{chr(10).join(lines)}
	}}
}}
""")
    print("mobs3 ok")
