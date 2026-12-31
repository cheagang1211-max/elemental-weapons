"""직업별 입체 복장 생성기 (v2)
상자마다 텍스처 자리를 따로 잡아(겹치지 않게) 면마다 음영·테두리·재질 무늬를 2배 해상도로 직접 그림.
출력: ClassArmorMesh.java (직업별 LayerDefinition), armor_deco/class/<직업>_<속성>(.png/_glow.png), 평면 갑옷 텍스처, 장비 JSON
"""
import json, math, os, random, sys
from PIL import Image

HERE = os.path.dirname(__file__)
ROOT = os.path.join(HERE, "..", "..", "src/main")
ASSETS = ROOT + "/resources/assets/elementalweapons"
T = ASSETS + "/textures/entity"
JAVA = ROOT + "/java/com/elementalweapons/client/armor/ClassArmorMesh.java"
S = 2              # 텍스처 배율 (모형 1칸 = 2픽셀)
ATLAS = 256        # 모형 단위 텍스처 크기

ELS = ["electric", "fire", "water", "grass", "wind", "dark", "light", "neutral"]
EL = {   # 주색, 짙은색, 빛
    "electric": ((62, 78, 168), (20, 24, 58), (255, 232, 84)),
    "fire":     ((168, 36, 28), (58, 12, 10), (255, 146, 46)),
    "water":    ((30, 96, 176), (8, 28, 64), (96, 214, 255)),
    "grass":    ((44, 124, 60), (14, 42, 20), (255, 164, 214)),
    "wind":     ((96, 182, 170), (30, 70, 68), (176, 255, 228)),
    "dark":     ((80, 34, 118), (22, 8, 36), (206, 96, 255)),
    "light":    ((236, 220, 170), (124, 100, 52), (255, 228, 112)),
    "neutral":  ((118, 120, 132), (40, 42, 50), (200, 222, 255)),
}
GOLD = (226, 178, 64)
SILVER = (196, 202, 214)
CLOTH_CLASSES = {"mage", "assassin", "support", "reaper", "ranger", "brawler", "gunner", "chronomancer", "dragonlord", "spatialist", "aeonist"}

def mix(a, b, t): return tuple(max(0, min(255, int(round(a[i] + (b[i] - a[i]) * t)))) for i in range(3))
def mul(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)

def palette(cls, el):
    m, d, g = EL[el]
    P = dict(glow=g, gem=g, gold=GOLD, metal=SILVER, bone=(226, 216, 190), leather=(108, 72, 42), fur=(132, 104, 76), feather=mix((210, 200, 180), m, 0.35))
    if cls == "mage":
        P.update(cloth=m, cloth2=mix(m, (240, 230, 210), 0.55), dark=d, trim=GOLD, leather=(86, 52, 34))
    elif cls == "support":
        P.update(cloth=(242, 240, 232), cloth2=m, dark=mix((210, 212, 222), m, 0.15), trim=GOLD, feather=(250, 246, 230))
    elif cls == "assassin":
        P.update(cloth=mix((30, 30, 38), m, 0.2), cloth2=m, dark=(14, 14, 18), trim=mix(SILVER, m, 0.3), leather=(44, 38, 40), metal=(176, 182, 196))
    elif cls == "reaper":
        P.update(cloth=mix((24, 20, 30), m, 0.16), cloth2=mix((40, 34, 46), m, 0.3), dark=(8, 6, 10), trim=mix((90, 84, 96), g, 0.35), metal=(110, 106, 118))
    elif cls == "ranger":
        P.update(cloth=mix((78, 100, 48), m, 0.35), cloth2=mix((120, 88, 52), m, 0.15), dark=(52, 36, 22), trim=mix((150, 108, 58), m, 0.15), feather=mix((176, 150, 110), m, 0.3))
    elif cls == "knight":
        P.update(cloth=m, cloth2=mix(m, (255, 255, 255), 0.6), dark=d, trim=GOLD, fur=(236, 234, 228))
    elif cls == "breaker":
        P.update(cloth=mix(m, (70, 60, 50), 0.4), cloth2=mix(m, (40, 40, 40), 0.5), dark=(40, 36, 34), trim=mix((180, 140, 70), m, 0.15), metal=mix((120, 122, 130), m, 0.12), leather=(70, 50, 34))
    elif cls == "lancer":
        P.update(cloth=mix(m, (232, 236, 246), 0.55), cloth2=m, dark=(28, 32, 44), trim=mix((236, 240, 250), m, 0.18), metal=mix((196, 204, 220), m, 0.18), leather=(52, 56, 70))
    elif cls == "samurai":
        P.update(cloth=mix((178, 34, 40), m, 0.35), cloth2=m, dark=(24, 20, 26), trim=GOLD, metal=mix((44, 40, 48), m, 0.25), leather=(60, 30, 28))
    elif cls == "brawler":
        P.update(cloth=mix(m, (226, 120, 40), 0.22), cloth2=mix(m, (250, 244, 230), 0.72), dark=mix(d, (30, 24, 24), 0.4), trim=GOLD, bone=(236, 226, 204), leather=(92, 58, 38), metal=mix((150, 146, 150), m, 0.2))
    elif cls == "gunner":
        P.update(cloth=mix((62, 46, 40), m, 0.28), cloth2=m, dark=(34, 26, 26), trim=mix(GOLD, m, 0.1), leather=(104, 64, 38), metal=mix((150, 152, 164), m, 0.15), feather=mix((240, 236, 226), g, 0.4))
    elif cls == "chronomancer":   # 속성 없음: 늘 같은 색 (짙은 청록 · 상아 · 금 · 민트빛)
        P.update(cloth=(24, 74, 76), cloth2=(238, 228, 204), dark=(14, 34, 42), trim=GOLD, leather=(84, 58, 44), metal=(206, 178, 116), glow=(140, 255, 216), gem=(70, 236, 190), feather=(238, 228, 204))
    elif cls == "spatialist":     # 속성 없음: 밤하늘 · 은빛 · 보랏빛 균열
        P.update(cloth=(40, 32, 84), cloth2=(104, 74, 190), dark=(16, 13, 36), trim=(196, 192, 230), leather=(46, 40, 76), metal=(70, 62, 124), glow=(143, 228, 255), gem=(176, 108, 255), bone=(214, 210, 240), fur=(130, 96, 220), feather=(104, 74, 190))
    elif cls == "aeonist":        # 속성 없음: 깊은 남색 · 상아 · 금 · 청록빛 틈
        P.update(cloth=(30, 30, 82), cloth2=(240, 232, 214), dark=(14, 12, 40), trim=(232, 186, 82), leather=(52, 42, 84), metal=(86, 82, 160), glow=(127, 240, 240), gem=(168, 108, 255), bone=(240, 232, 214), fur=(92, 70, 190), feather=(240, 232, 214))
    elif cls == "dragonlord":     # 속성 없음: 검붉은 비늘 · 뼈 · 금 · 잉걸불
        P.update(cloth=(112, 24, 26), cloth2=(196, 62, 34), dark=(38, 14, 20), trim=(222, 160, 66), leather=(66, 34, 30), metal=(94, 32, 34), glow=(255, 150, 52), gem=(255, 84, 40), bone=(238, 222, 190), fur=(214, 78, 34), feather=(178, 40, 30))
    elif cls == "warrior":
        P.update(cloth=mix(m, (100, 40, 20), 0.4), cloth2=mix(m, (60, 40, 30), 0.5), dark=(54, 34, 20), trim=(160, 118, 64), metal=(140, 140, 148))
    return P

# ------------------------------------------------------------------ 모양 정의
class Part:
    def __init__(self, bone, box, mat, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None, slot="c", anim="n", deco=None):
        self.bone, self.box, self.mat, self.pivot, self.rot, self.parent = bone, box, mat, pivot, rot, parent
        self.slot, self.anim, self.deco = slot, anim, deco or {}
        self.children = []; self.uv = None; self.name = None

class Outfit:
    def __init__(self, cls):
        self.cls = cls; self.parts = []
    def add(self, bone, box, mat, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None, slot="c", anim="n", **deco):
        p = Part(bone, box, mat, pivot, rot, parent, slot, anim, deco)
        if parent is not None: parent.children.append(p); p.slot = parent.slot
        self.parts.append(p); return p

def ring(o, bone, n, r, center, size, mat, slot, anim, plane="xy", phase=0.0, parent_pose=None, **deco):
    """빛 고리: 가운데 축 부위 하나에 조각 n개"""
    hub = o.add(bone, (0, 0, 0, 0, 0, 0), "none", center, (0, 0, 0), slot=slot, anim=anim)
    w, h, d = size
    for k in range(n):
        a = phase + 2 * math.pi * k / n
        if plane == "xy":
            o.add(bone, (-w / 2, -h / 2, -d / 2, w, h, d), mat, (math.cos(a) * r, math.sin(a) * r, 0), (0, 0, a + math.pi / 2), parent=hub, **deco)
        else:
            o.add(bone, (-w / 2, -h / 2, -d / 2, w, h, d), mat, (math.cos(a) * r, 0, math.sin(a) * r), (0, -a + math.pi / 2, 0), parent=hub, **deco)
    return hub

def robe_skirt(o, mat, trim, length, open_front=False, inner=None, slot="l", width=9.8):
    hw = width / 2
    if open_front:
        for s in (-1, 1):
            f = o.add("body", (-1.6, 0, -0.5, 3.2, length, 1), mat, (s * 3.2, 12, -2.95), slot=slot, anim="f", bands="bottom", side=s)
        if inner:
            o.add("body", (-1.7, 0, -0.4, 3.4, length - 1, 0.8), inner, (0, 12, -2.85), slot=slot, anim="f", bands="bottom")
    else:
        o.add("body", (-hw, 0, -0.5, width, length, 1), mat, (0, 12, -2.95), slot=slot, anim="f", bands="bottom", stripe=True)
    o.add("body", (-hw, 0, -0.5, width, length + 0.5, 1), mat, (0, 12, 2.95), slot=slot, anim="b", bands="bottom")
    for s in (-1, 1):
        o.add("body", (-0.5, 0, -2.9, 1, length, 5.8), mat, (s * 4.85, 12, 0), slot=slot, anim="n", bands="bottom")

def hood(o, cloth, rim, deep=0.0, peak=0.0, mat_in="dark"):
    g = deep + 0.7
    o.add("head", (-4.8 - g, -9.0 - g, -4.6 - g, 9.6 + 2 * g, 1.2, 9.6 + 2 * g), cloth, slot="h", bands="none")
    for s in (-1, 1):
        o.add("head", (-0.5, 0, -4.6 - g, 1, 8.6 + g, 9.6 + 2 * g), cloth, (s * (4.4 + g), -8.6 - g, 0), slot="h", folds=True)
    o.add("head", (-4.8 - g, -8.8 - g, 4.1 + g, 9.6 + 2 * g, 9.0 + g, 1), cloth, slot="h", bands="bottom")
    o.add("head", (-5.0 - g, -9.4 - g, -5.0 - g, 10 + 2 * g, 1.4, 1), rim, slot="h")
    for s in (-1, 1):
        o.add("head", (-0.6, 0, -0.5, 1.2, 8.6 + g, 1), rim, (s * (4.5 + g), -9.0 - g, -4.6 - g), slot="h")
    if peak:
        o.add("head", (-3, -0.6, -2.4, 6, 1.0, 2.6), cloth, (0, -9.2 - g, -4.7 - g), (-0.3, 0, 0), slot="h")
    t1 = o.add("head", (-2.4, -0.7, 0, 4.8, 1.4, 3.6), cloth, (0, -8.8 - g, 4.0 + g), (-0.9, 0, 0), slot="h")
    t2 = o.add("head", (-1.5, -0.6, 0, 3, 1.2, 3.2), cloth, (0, 0, 3.4), (-0.45, 0, 0), parent=t1)
    o.add("head", (-0.7, -0.5, 0, 1.4, 1.0, 2.4), cloth, (0, 0, 3.0), (-0.4, 0, 0), parent=t2)

def sleeve(o, mat, trim, flare=1.0, glow_ring=False):
    for s, bone, x0 in ((-1, "right_arm", -3.0), (1, "left_arm", -1.0)):
        cx = x0 + 2
        o.add(bone, (cx - 3.3 - 0.3 * flare, 3.5, -3.3 - 0.3 * flare, 6.6 + 0.6 * flare, 4, 6.6 + 0.6 * flare), mat, slot="c", folds=True)
        o.add(bone, (cx - 3.5 - 0.6 * flare, 7.3, -3.5 - 0.6 * flare, 7.0 + 1.2 * flare, 3.2, 7.0 + 1.2 * flare), mat, slot="c", bands="bottom")
        if glow_ring:
            o.add(bone, (cx - 3.15, 9.6, -3.15, 6.3, 0.7, 6.3), "glow", slot="c")

def boots(o, mat, cuff, curl=False):
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-3.2, 8.4, -3.2, 6.4, 1.4, 6.4), cuff, slot="f")
        o.add(bone, (-2.6, 10.9, -4.1, 5.2, 1.3, 1.2), mat, slot="f")
        if curl:
            c1 = o.add(bone, (-0.9, -1.0, -1.6, 1.8, 1.0, 1.8), mat, (0, 12.1, -4.1), (0.5, 0, 0), slot="f")
            o.add(bone, (-0.5, -1.2, -0.8, 1.0, 1.2, 1.0), "gold", (0, -1.0, -1.4), (0.9, 0, 0), parent=c1)

def build():
    outfits = {}

    # ===================== 마법사: 대마도사 =====================
    o = Outfit("mage")
    brim = o.add("head", (-6.8, -9.4, -6.8, 13.6, 1, 13.6), "cloth", slot="h", bands="edge")
    for s in (-1, 1):
        o.add("head", (-5.5, 0, -1.4, 11, 0.8, 1.6), "cloth", (0, -9.2, 6.6 * s), (0.28 * -s, 0, 0), parent=brim, bands="none")
    o.add("head", (-5.3, -11.4, -5.3, 10.6, 2.2, 10.6), "trim", parent=brim)
    o.add("head", (-1.1, -11.2, -5.8, 2.2, 1.8, 0.6), "gem", parent=brim)
    for s in (-1, 1):
        o.add("head", (-0.6, 0, -0.2, 1.2, 7, 0.4), "cloth2", (1.8 * s, -9.6, 5.4), (0.25, 0, 0.1 * s), parent=brim, anim="t", bands="bottom")
    c1 = o.add("head", (-4.1, -4, -4.1, 8.2, 4, 8.2), "cloth", (0, -11.2, 0.3), parent=brim, folds=True)
    c2 = o.add("head", (-3.1, -4, -3.1, 6.2, 4, 6.2), "cloth", (0, -4, 0), (-0.24, 0, 0), parent=c1, folds=True)
    c3 = o.add("head", (-2.1, -3.6, -2.1, 4.2, 3.6, 4.2), "cloth", (0, -3.8, 0), (-0.38, 0, 0.08), parent=c2, folds=True)
    c4 = o.add("head", (-1.2, -3.2, -1.2, 2.4, 3.2, 2.4), "cloth", (0, -3.4, 0), (-0.55, 0, 0.1), parent=c3)
    c5 = o.add("head", (-0.6, -2.4, -0.6, 1.2, 2.4, 1.2), "cloth", (0, -3.0, 0), (-0.7, 0, 0), parent=c4)
    o.add("head", (-0.75, -0.75, -0.75, 1.5, 1.5, 1.5), "glow", (0, -2.6, 0), (0.78, 0.78, 0), parent=c5)
    # 높은 깃 + 두 겹 어깨 망토 + 브로치
    o.add("body", (-4.6, -3.4, 0, 9.2, 3.6, 1.1), "trim", (0, 0.2, 1.6), (-0.22, 0, 0))
    for s in (-1, 1):
        o.add("body", (-0.55, -2.6, -1.8, 1.1, 2.8, 3.6), "trim", (s * 4.3, 0.1, 0.2), (0, 0, 0.18 * s))
    o.add("body", (-5.6, -0.8, -3.4, 11.2, 3.4, 6.8), "cloth", bands="bottom")
    o.add("body", (-6.0, 2.2, -3.6, 12.0, 2.1, 7.2), "dark", bands="bottom")
    for k in range(5):
        o.add("body", (-0.8, -0.8, -0.3, 1.6, 1.6, 0.6), "trim", (-4 + k * 2, 4.4, -3.6), (0, 0, 0.785))
    o.add("body", (-1.3, -1.3, -0.5, 2.6, 2.6, 0.8), "gold", (0, 1.4, -3.7), (0, 0, 0.785))
    o.add("body", (-0.7, -0.7, -0.4, 1.4, 1.4, 0.6), "gem", (0, 1.4, -4.1), (0, 0, 0.785))
    # 허리띠 + 마법서 + 물약
    o.add("body", (-5.2, 9.2, -3.2, 10.4, 1.4, 6.4), "leather", stitch=True)
    o.add("body", (-1.1, 8.9, -3.6, 2.2, 2.0, 0.6), "gold")
    book = o.add("body", (-1.6, 0, -0.9, 3.2, 4, 1.8), "leather", (-5.6, 10.2, -0.4), (0, 0, 0.12))
    o.add("body", (-1.7, 0.4, -1.0, 0.4, 3.2, 2.0), "gold", parent=book)
    o.add("body", (-0.9, 1.1, -1.0, 1.8, 1.8, 0.2), "glow", parent=book)
    for k in range(2):
        v = o.add("body", (-0.6, 0, -0.6, 1.2, 1.8, 1.2), "gem", (3.2 + k * 1.5, 10.4, -3.5), (0, 0, 0))
        o.add("body", (-0.4, -0.5, -0.4, 0.8, 0.5, 0.8), "leather", parent=v)
    # 겉옷 자락(앞이 트임) + 속 로브 + 긴 망토
    robe_skirt(o, "cloth", "trim", 11.2, open_front=True, inner="cloth2")
    cape = o.add("body", (-4.8, 0, 0, 9.6, 22, 0.8), "cloth", (0, 0.4, 3.2), anim="c", bands="bottom", runes=True)
    o.add("body", (-4.9, 0, -0.1, 9.8, 1.4, 1.0), "trim", parent=cape)
    # 시그니처: 등 뒤에서 도는 룬 고리 (안·바깥 두 겹)
    hub = ring(o, "body", 16, 8.0, (0, 5, 7.0), (2.8, 0.9, 0.6), "glow", "c", "r")
    ring(o, "body", 8, 5.2, (0, 5, 7.1), (1.4, 1.4, 0.6), "gem", "c", "R", phase=0.39)
    sleeve(o, "cloth", "trim", flare=1.3, glow_ring=True)
    boots(o, "dark", "trim", curl=True)
    outfits["mage"] = o

    # ===================== 서포터: 대사제 =====================
    o = Outfit("support")
    m = o.add("head", (-3.3, -15.2, -2.1, 6.6, 6.6, 4.2), "cloth", slot="h", bands="bottom")
    o.add("head", (-2.3, -2.3, -2.0, 4.6, 4.6, 4.0), "cloth", (0, -15.2, 0), (0, 0, 0.785), parent=m)
    for s in (-1, 1):
        o.add("head", (-0.4, -6.4, -2.3, 0.8, 6.6, 4.6), "gold", (3.3 * s, -8.8, 0), (0, 0, 0.12 * -s), parent=m)
    o.add("head", (-0.5, -14.6, -2.5, 1, 4.8, 0.5), "glow", parent=m)
    o.add("head", (-1.8, -13.3, -2.5, 3.6, 1, 0.5), "glow", parent=m)
    o.add("head", (-0.8, -17.6, -0.8, 1.6, 1.6, 1.6), "gem", (0, 0, 0), (0.78, 0.78, 0), parent=m)
    o.add("head", (-5.3, -8.8, -5.3, 10.6, 1.2, 10.6), "trim", slot="h")
    veil = o.add("head", (-4.4, 0, -0.3, 8.8, 9.5, 0.5), "cloth", (0, -8.2, 5.3), (0.12, 0, 0), slot="h", anim="t", bands="bottom")
    ring(o, "head", 18, 5.6, (0, -6, 6.4), (2.0, 0.6, 0.4), "glow", "h", "r")
    # 어깨 망토(물결 테), 제의(앞·뒤), 영대, 금 날개 장식
    o.add("body", (-5.6, -0.8, -3.4, 11.2, 4.6, 6.8), "cloth", bands="bottom")
    for k in range(6):
        o.add("body", (-0.8, -0.8, -0.3, 1.6, 1.6, 0.6), "trim", (-4.5 + k * 1.8, 4.0, -3.5), (0, 0, 0.785))
    ch = o.add("body", (-3.4, 0, -0.3, 6.8, 13, 0.5), "cloth2", (0, 3.0, -3.35), anim="n", bands="edge", cross=True)
    o.add("body", (-3.4, 0, -0.3, 6.8, 15, 0.5), "cloth2", (0, 3.0, 3.35), anim="c", bands="edge", cross=True)
    for s in (-1, 1):
        st = o.add("body", (-0.8, 0, -0.3, 1.6, 17, 0.5), "trim", (4.0 * s, 0, -3.6), anim="n")
        o.add("body", (-1.2, 15.6, -0.4, 2.4, 1.6, 0.6), "gold", parent=st)
    o.add("body", (-5.2, 9.4, -3.2, 10.4, 1.0, 6.4), "gold")
    for s in (-1, 1):
        w = o.add("body", (-0.4, -5, 0, 0.8, 5, 2.6), "metal", (1.6 * s, 3.5, 3.6), (-0.5, 0.75 * s, 0.6 * s), deco_feather=True)
        for k in range(3):
            o.add("body", (-0.3, -4 + k, 0, 0.6, 4 - k, 1.6), "feather", (0, 0, 1.8 + k * 1.2), (0.1 * k, 0, 0), parent=w)
    robe_skirt(o, "cloth", "trim", 11.4)
    sleeve(o, "cloth", "trim", flare=1.6)
    boots(o, "cloth", "trim")
    outfits["support"] = o

    # ===================== 암살자: 그림자 처형자 =====================
    o = Outfit("assassin")
    hood(o, "cloth", "dark", deep=0.2, peak=1)
    o.add("head", (-5.1, -4.6, -5.4, 10.2, 4.6, 0.6), "dark", slot="h", stitch=True)
    o.add("head", (-3.2, -5.4, -5.45, 6.4, 0.6, 0.4), "glow", slot="h")
    o.add("body", (-5.4, -1.4, -3.4, 10.8, 2.8, 6.8), "cloth2", folds=True)
    t1 = o.add("body", (-1.0, 0, 0, 2.0, 14, 0.4), "cloth2", (1.6, 0.8, 3.4), (0.12, 0, 0.1), anim="t", bands="bottom")
    o.add("body", (-1.0, 0, 0, 2.0, 10, 0.4), "cloth2", (-1.4, 0.8, 3.4), (0.12, 0, -0.08), anim="t", bands="bottom")
    for s in (-1, 1):   # 가슴 X자 벨트
        b = o.add("body", (-0.6, -7.2, -0.25, 1.2, 14.4, 0.5), "leather", (0, 5.0, -3.25), (0, 0, 0.62 * s), stitch=True)
    o.add("body", (-1.0, -1.0, -0.4, 2.0, 2.0, 0.6), "metal", (0, 5.0, -3.6), (0, 0, 0.785))
    for k in range(3):
        o.add("body", (-0.3, -1.4, -0.2, 0.6, 2.8, 0.3), "metal", (-2.4 + k * 0.9, 3.0 + k * 0.6, -3.65), (0, 0, 0.62))
    for s in (-1, 1):   # 등의 엇갈린 단검
        sh = o.add("body", (-0.8, -4, -0.5, 1.6, 7, 1.0), "leather", (0, 6, 3.7), (0, 0, 0.7 * s))
        o.add("body", (-1.3, -5.4, -0.7, 2.6, 0.7, 1.4), "metal", parent=sh)
        o.add("body", (-0.45, -8.5, -0.4, 0.9, 3.1, 0.8), "leather", parent=sh)
        o.add("body", (-0.15, 3, -0.55, 0.3, 3.8, 0.3), "glow", parent=sh)
    o.add("body", (-5.2, 9.0, -3.2, 10.4, 1.6, 6.4), "leather", stitch=True)
    o.add("body", (2.0, 9.6, -4.0, 2.2, 2.2, 1.0), "leather")
    for x, an in ((-2.4, "f"), (2.4, "f")):
        o.add("body", (-1.9, 0, -0.3, 3.8, 7, 0.6), "cloth", (x, 11.4, -2.95), slot="l", anim=an, bands="bottom")
    o.add("body", (-4.6, 0, -0.3, 9.2, 8.5, 0.6), "cloth", (0, 11.4, 2.95), slot="l", anim="b", bands="bottom")
    # 왼어깨 가죽 어깨갑 + 칼깃
    p = o.add("left_arm", (-2.2, -3.8, -3.5, 6.8, 3.4, 7.0), "leather", stitch=True)
    for k in range(3):
        o.add("left_arm", (-0.3, -3.5 + k * 0.5, -0.4, 0.6, 3.5 - k * 0.5, 0.8), "metal", (3.6 + k * 0.5, -3.6, -1.8 + k * 1.8), (0.3 - k * 0.3, 0, 0.6), parent=p)
    for bone, x0, s in (("right_arm", -3.0, -1), ("left_arm", -1.0, 1)):
        o.add(bone, (x0 - 1.3, 5.5, -3.3, 6.6, 4.4, 6.6), "leather", stitch=True)
        if bone == "right_arm":
            o.add(bone, (x0 - 1.7, 4.8, -0.3, 0.4, 7.0, 0.6), "glow")
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-2.4, 2.5, -3.1, 4.8, 4, 0.6), "leather", slot="l", stitch=True)
        o.add(bone, (-3.1, 7.6, -3.1, 6.2, 1, 6.2), "dark", slot="f")
    outfits["assassin"] = o

    # ===================== 궁수: 숲의 파수꾼 =====================
    o = Outfit("ranger")
    hood(o, "cloth", "trim", deep=0.1, peak=1)
    f = o.add("head", (-0.4, -5, -0.2, 0.8, 5, 0.4), "feather", (4.6, -9.0, 2.0), (-0.5, 0, 0.45), slot="h")
    o.add("head", (-0.3, -1.2, -0.25, 0.6, 1.2, 0.5), "glow", (0, -5, 0), parent=f)
    # 깃털 망토 (어깨부터 겹겹이)
    for row in range(3):
        n = 7 - row
        for k in range(n):
            x = -4.2 + k * (8.4 / max(1, n - 1)) if n > 1 else 0
            o.add("body", (-0.9, 0, -0.25, 1.8, 6 + row * 2.5, 0.5), "feather", (x, -0.2 + row * 2.6, 3.3 + row * 0.25), (0.08 + row * 0.04, 0, (x / 4.2) * 0.18), anim="c")
    for s in (-1, 1):
        o.add("body", (-1.0, 0, -0.25, 2.0, 5, 0.5), "feather", (s * 5.4, -0.4, 0.4), (0, 0, 0.35 * s), anim="t")
    o.add("body", (-5.5, -1.0, -3.4, 11, 2.8, 6.8), "cloth", bands="bottom")
    o.add("body", (-1.0, 0.2, -3.9, 2.0, 2.0, 0.6), "gem")
    # 잎사귀 어깨갑 (왼쪽)
    for k in range(3):
        o.add("left_arm", (-1.6, -0.4, -2.8, 3.2, 0.8, 5.6 - k), "cloth2", (2.6 + k * 0.9, -3.0 + k * 1.3, 0), (0, 0, 0.45), stitch=True)
    o.add("left_arm", (-0.3, -0.3, -2.0, 0.6, 0.6, 4.0), "glow", (3.2, -3.4, 0), (0, 0, 0.45))
    # 가슴끈 + 화살통
    o.add("body", (-0.6, -7.6, -0.25, 1.2, 15.2, 0.5), "leather", (0, 5.2, -3.25), (0, 0, 0.6), stitch=True)
    q = o.add("body", (-1.6, 0, -1.6, 3.2, 10.5, 3.2), "leather", (2.6, 0.2, 5.6), (0.12, 0, -0.5), stitch=True)
    o.add("body", (-1.8, 0.2, -1.8, 3.6, 1.0, 3.6), "trim", parent=q)
    o.add("body", (-1.8, 8.6, -1.8, 3.6, 1.0, 3.6), "trim", parent=q)
    for k in range(4):
        a = o.add("body", (-0.25, -4.2, -0.25, 0.5, 4.2, 0.5), "dark", (-0.9 + (k % 2) * 1.6, 0.4, -0.8 + (k // 2) * 1.6), (0.05 * k, 0, 0.1 - 0.06 * k), parent=q)
        o.add("body", (-0.6, -2.6, -0.1, 1.2, 2.6, 0.2), "feather", (0, -3.6, 0), (0, 0.5 * k, 0), parent=a)
        o.add("body", (-0.35, -1.0, -0.35, 0.7, 1.0, 0.7), "glow", (0, -4.2, 0), (0.78, 0, 0), parent=a)
    o.add("body", (-5.2, 9.0, -3.2, 10.4, 1.4, 6.4), "leather", stitch=True)
    o.add("body", (1.6, 9.5, -4.0, 2.2, 2.4, 1.0), "leather", stitch=True)
    hn = o.add("body", (-0.6, 0, -0.6, 1.2, 3.2, 1.2), "bone", (-4.0, 10.0, -3.6), (0, 0, -0.9))
    o.add("body", (-0.8, 3.0, -0.8, 1.6, 0.6, 1.6), "gold", parent=hn)
    for x in (-2.3, 2.3):
        o.add("body", (-2.0, 0, -0.3, 4.0, 6.5, 0.6), "cloth", (x, 11.2, -2.95), slot="l", anim="f", bands="bottom")
    for bone, x0 in (("right_arm", -3.0), ("left_arm", -1.0)):
        o.add(bone, (x0 - 1.3, 5.4, -3.3, 6.6, 4.6, 6.6), "leather", stitch=True)
        o.add(bone, (x0 - 1.4, 9.6, -3.4, 6.8, 0.8, 6.8), "trim")
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-3.3, 7.4, -3.3, 6.6, 1.8, 6.6), "fur", slot="f")
        o.add(bone, (-1.6, 3.2, -3.1, 3.2, 2.4, 0.6), "leather", slot="l", stitch=True)
    outfits["ranger"] = o

    # ===================== 사신: 영혼 수확자 =====================
    o = Outfit("reaper")
    hood(o, "cloth", "dark", deep=0.7, peak=0)
    o.add("head", (-6.2, 0, -2.0, 12.4, 2.4, 2.2), "cloth", (0, -10.6, -6.0), (-0.3, 0, 0), slot="h")
    for s in (-1, 1):
        o.add("head", (-0.7, -0.5, -0.3, 1.4, 1.0, 0.4), "glow", (1.9 * s, -4.6, -5.4), (0, 0, 0.25 * s), slot="h")
        h1 = o.add("head", (-0.9, -3.2, -0.9, 1.8, 3.2, 1.8), "dark", (3.2 * s, -10.6, -0.6), (-0.25, 0, 0.55 * s), slot="h")
        h2 = o.add("head", (-0.7, -3.0, -0.7, 1.4, 3.0, 1.4), "dark", (0, -3.0, 0), (-0.55, 0, -0.25 * s), parent=h1)
        h3 = o.add("head", (-0.5, -2.6, -0.5, 1.0, 2.6, 1.0), "bone", (0, -3.0, 0), (-0.6, 0, -0.2 * s), parent=h2)
        o.add("head", (-0.25, -1.4, -0.25, 0.5, 1.4, 0.5), "glow", (0, -2.6, 0), (-0.4, 0, 0), parent=h3)
    # 갈비뼈 흉갑 + 등뼈
    o.add("body", (-0.6, 0, -0.5, 1.2, 9, 0.8), "bone", (0, 0.8, -3.3))
    for k in range(4):
        for s in (-1, 1):
            L = 3.4 - k * 0.3
            o.add("body", ((0 if s > 0 else -L), -0.4, -0.35, L, 0.8, 0.7), "bone", (0.4 * s, 2.0 + k * 1.9, -3.3), (0, 0, (0.28 + k * 0.05) * s))
    for k in range(6):
        o.add("body", (-0.6, -0.6, -0.4, 1.2, 1.2, 0.9), "bone", (0, 1.0 + k * 1.8, 3.2), (0, 0, 0.785))
    # 찢어진 망토 두 겹 + 빛나는 끝
    lens = [19, 15, 21, 16, 20, 14, 18]
    for k, L in enumerate(lens):
        st = o.add("body", (-0.75, 0, 0, 1.5, L, 0.5), "cloth", (-4.5 + k * 1.5, 0.2, 3.6), (0.05, 0, (k - 3) * 0.04), anim="t", bands="bottom")
        o.add("body", (-0.5, L - 0.2, -0.05, 1.0, 1.0, 0.6), "glow", parent=st)
    for k, L in enumerate([12, 9, 13, 10, 12]):
        o.add("body", (-1.0, 0, 0, 2.0, L, 0.5), "cloth2", (-4 + k * 2, 0.0, 4.2), (0.12, 0, (k - 2) * 0.06), anim="t", bands="bottom")
    for s in (-1, 1):
        o.add("body", (-0.3, 0, -2.2, 0.6, 15, 4.4), "cloth", (5.3 * s, 0.4, 0.4), (0, 0, 0.05 * s), anim="t", bands="bottom")
    o.add("body", (-5.3, -1.2, -3.3, 10.6, 2.4, 6.6), "dark", folds=True)
    # 사슬 허리띠 + 영혼 등불
    for k in range(9):
        o.add("body", (-0.55, -0.4, -0.3, 1.1, 0.8, 0.6), "metal", (-4.0 + k, 9.6 + (0.3 if k % 2 else 0), -3.35))
    ln = o.add("body", (-0.15, 0, -0.15, 0.3, 1.6, 0.3), "metal", (-5.6, 10.2, -1.2), anim="t")
    lb = o.add("body", (-1.0, 1.6, -1.0, 2.0, 0.5, 2.0), "metal", parent=ln)
    o.add("body", (-0.8, 2.1, -0.8, 1.6, 2.2, 1.6), "glow", parent=ln)
    o.add("body", (-1.0, 4.3, -1.0, 2.0, 0.5, 2.0), "metal", parent=ln)
    for k in range(3):
        o.add("body", (-1.0, 0, -0.3, 2.0, 9 - k * 1.5 + (3 if k == 1 else 0), 0.6), "cloth", (-2.6 + k * 2.6, 11.6, -2.95), slot="l", anim="f", bands="bottom")
    # 해골 어깨갑 (왼쪽), 뼈 팔찌 (오른쪽), 찢어진 소매
    sk = o.add("left_arm", (-2.2, -3.9, -3.5, 6.8, 3.2, 7.0), "dark", stitch=True)
    skull = o.add("left_arm", (-1.9, -3.6, -1.9, 3.8, 3.6, 3.8), "bone", (2.2, -3.8, 0), (0, -0.5, 0.25), parent=sk)
    o.add("left_arm", (-1.4, 0, -2.0, 2.8, 1.0, 2.8), "bone", parent=skull)
    for s in (-1, 1):
        o.add("left_arm", (-0.5, -0.5, -0.2, 1.0, 1.0, 0.3), "glow", (0.85 * s, -1.9, -2.0), parent=skull)
    for bone, x0 in (("right_arm", -3.0), ("left_arm", -1.0)):
        o.add(bone, (-1.2, 0, -0.3, 2.4, 7, 0.5), "cloth", (x0 + 2, 5.5, 3.2), anim="t", bands="bottom")
    for k in range(4):
        o.add("right_arm", (-4.3, 6.0 + k * 1.1, -3.3, 6.6, 0.6, 6.6), "bone")
    # 몸 주위를 도는 영혼불
    hub = o.add("body", (0, 0, 0, 0, 0, 0), "none", (0, 6, 0), slot="c", anim="o")
    for k in range(3):
        a = k * 2 * math.pi / 3
        o.add("body", (-0.7, -0.7, -0.7, 1.4, 1.4, 1.4), "glow", (math.cos(a) * 8, -2 + k * 2.5, math.sin(a) * 8), (0.78, 0.6, 0), parent=hub)
        o.add("body", (-0.4, 0.6, -0.4, 0.8, 1.6, 0.8), "glow", (math.cos(a) * 8, -2 + k * 2.5, math.sin(a) * 8), parent=hub)
    boots(o, "dark", "bone")
    outfits["reaper"] = o

    # ===================== 기사: 성기사 단장 (판금 위) =====================
    o = Outfit("knight")
    cape = o.add("body", (-5.2, 0, 0, 10.4, 21, 0.8), "cloth", (0, -0.4, 4.4), anim="c", bands="bottom", crest=True)
    o.add("body", (-5.4, -0.2, -0.2, 10.8, 1.6, 1.2), "gold", parent=cape)
    for s in (-1, 1):
        o.add("body", (-1.3, -1.3, -1.0, 2.6, 2.6, 1.6), "gold", (4.4 * s, -0.8, 4.1), (0, 0, 0.785))
        o.add("body", (-0.6, -0.6, -1.3, 1.2, 1.2, 0.6), "gem", (4.4 * s, -0.8, 3.8), (0, 0, 0.785))
    o.add("body", (-6.0, -2.4, 2.4, 12, 2.6, 2.8), "fur")
    tab = o.add("body", (-2.7, 0, -0.3, 5.4, 10.5, 0.5), "cloth", (0, 10.6, -4.35), slot="l", anim="f", bands="bottom", crest=True)
    o.add("body", (-2.7, 0, -0.3, 5.4, 9.5, 0.5), "cloth", (0, 10.6, 4.3), slot="l", anim="b", bands="bottom")
    for k in range(3):
        o.add("head", (-0.6, -5, -0.5, 1.2, 5, 1.6), "cloth" if k != 1 else "fur", (-0.9 + k * 0.9, -10.6, -0.5 + k * 0.3), (-0.6 - k * 0.15, 0, (k - 1) * 0.15), slot="h", anim="t")
    outfits["knight"] = o

    # ===================== 전사: 전장의 군주 (판금 위) =====================
    o = Outfit("warrior")
    o.add("body", (-6.4, -2.0, -3.8, 12.8, 3.4, 7.6), "fur")
    o.add("body", (-5.6, -3.6, 1.6, 11.2, 3.6, 3.0), "fur")
    cl = o.add("body", (-5.4, 0, 0, 10.8, 14, 0.9), "fur", (0, 0.6, 4.2), anim="c", bands="none")
    for k in range(5):
        o.add("body", (-1.0, 0, -0.1, 2.0, 2.6 + (k % 2) * 1.4, 1.0), "fur", (-4.2 + k * 2.1, 13.6, 0), parent=cl)
    for s in (-1, 1):   # 쇠사슬 (어깨에서 허리로)
        for k in range(7):
            o.add("body", (-0.45, -0.55, -0.25, 0.9, 1.1, 0.5), "metal", (s * (3.6 - k * 0.55), 0.6 + k * 1.3, -3.9), (0, 0, 0.5 * s + (0.6 if k % 2 else 0)))
    o.add("body", (-5.0, 9.2, -3.1, 10, 2.2, 6.2), "leather", stitch=True)
    sk = o.add("body", (-1.6, -1.6, -1.6, 3.2, 3.0, 3.2), "bone", (0, 10.2, -4.4))
    o.add("body", (-1.1, 1.4, -1.6, 2.2, 0.9, 2.4), "bone", parent=sk)
    for s in (-1, 1):
        o.add("body", (-0.45, -0.45, -0.2, 0.9, 0.9, 0.3), "glow", (0.75 * s, -0.4, -1.7), parent=sk)
        hr = o.add("body", (-0.4, -1.8, -0.4, 0.8, 1.8, 0.8), "bone", (1.4 * s, -1.2, -0.6), (0, 0, 0.9 * s), parent=sk)
    o.add("body", (-2.2, 0, -0.3, 4.4, 9, 0.5), "cloth", (0, 11.8, -4.4), slot="l", anim="f", bands="bottom")
    o.add("body", (-2.6, 0, -0.3, 5.2, 8, 0.5), "cloth", (0, 11.8, 3.3), slot="l", anim="b", bands="bottom")
    o.add("right_arm", (-6.9, -0.6, -4.0, 3.2, 2.2, 8.0), "fur")
    o.add("left_arm", (3.7, -0.6, -4.0, 3.2, 2.2, 8.0), "fur")
    for bone in ("right_arm", "left_arm"):
        o.add(bone, (-2.6 if bone == "right_arm" else -0.6, 6.2, -2.6, 5.2, 3.2, 5.2), "leather", stitch=True)
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-2.8, 6.2, -2.8, 5.6, 1.8, 5.6), "fur", slot="f")
    outfits["warrior"] = o

    # ===================== 파괴자: 대지의 파괴자 (판금 위) =====================
    o = Outfit("breaker")
    # 얼굴 창살 + 투구 위 철판 볏
    for k in range(4):
        o.add("head", (-0.3, 0, -0.3, 0.6, 3.4, 0.6), "metal", (-1.8 + k * 1.2, -4.6, -5.4), slot="h")
    o.add("head", (-2.6, -0.4, -0.4, 5.2, 0.8, 0.8), "trim", (0, -4.8, -5.4), slot="h")
    o.add("head", (-0.7, -4, -4, 1.4, 4, 8), "metal", (0, -9.6, 0), slot="h")
    # 거대한 모루 어깨갑 (세 겹, 징)
    for bone, x0, s in (("right_arm", -7.4, -1), ("left_arm", 2.4, 1)):
        o.add(bone, (x0, -3.8, -4.2, 5.0, 3.0, 8.4), "metal")
        o.add(bone, (x0 + (0 if s < 0 else 0.4), -5.6, -3.4, 4.6, 1.9, 6.8), "metal")
        o.add(bone, (x0 + (0.6 if s < 0 else 0.2), -7.0, -2.4, 4.2, 1.5, 4.8), "trim")
        for k in range(3):
            o.add(bone, (-0.5, -0.5, -0.5, 1.0, 1.0, 1.0), "gold", (x0 + (0 if s < 0 else 5.0), -2.4, -2.8 + k * 2.8), (0.785, 0, 0.785))
        o.add(bone, (x0 + 0.2, 4.8, -3.2, 4.6, 4.2, 6.4), "leather", stitch=True)
    # 가슴 철판 + 쇠사슬 띠 + 등의 대지 문장 원반
    o.add("body", (-4.4, 0.6, -0.4, 8.8, 6.8, 0.8), "metal", (0, 0, -3.9))
    o.add("body", (-1.6, -1.6, -0.3, 3.2, 3.2, 0.6), "gem", (0, 3.6, -4.5), (0, 0, 0.785))
    for k in range(10):
        o.add("body", (-0.45, -0.55, -0.25, 0.9, 1.1, 0.5), "metal", (-4.4 + k * 0.98, 1.0 + k * 0.95, -4.4), (0, 0, -0.75 + (0.5 if k % 2 else 0)))
    disc = o.add("body", (-4.0, -4.0, -0.4, 8.0, 8.0, 0.8), "metal", (0, 5.0, 4.4))
    o.add("body", (-2.6, -2.6, -0.5, 5.2, 5.2, 1.0), "trim", parent=disc)
    o.add("body", (-1.2, -1.2, -0.7, 2.4, 2.4, 1.4), "gem", parent=disc)
    o.add("body", (-5.2, 9.0, -3.3, 10.4, 2.4, 6.6), "leather", stitch=True)
    o.add("body", (-1.8, 8.6, -3.9, 3.6, 3.2, 0.8), "metal")
    for k in range(3):   # 허리에 매단 사슬
        o.add("body", (-0.4, 0, -0.4, 0.8, 1.2, 0.8), "metal", (3.6, 11.0 + k * 1.2, -3.0), anim="t")
    o.add("body", (-2.8, 0, -0.3, 5.6, 9, 0.6), "leather", (0, 11.6, -4.2), slot="l", anim="f", bands="bottom", stitch=True)
    o.add("body", (-3.2, 0, -0.3, 6.4, 8, 0.6), "cloth", (0, 11.6, 3.4), slot="l", anim="b", bands="bottom")
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-3.0, 6.0, -3.0, 6.0, 2.0, 6.0), "metal", slot="f")
        o.add(bone, (-1.4, 2.6, -3.4, 2.8, 2.8, 0.8), "trim", slot="l")
    outfits["breaker"] = o

    # ===================== 기동전사: 추진기 달린 경량 장갑 =====================
    o = Outfit("lancer")
    # 투구: V자 뿔 + 빛나는 눈 띠 + 볏
    for s_ in (-1, 1):
        o.add("head", (-0.4, -4.6, -0.4, 0.8, 4.6, 0.8), "gold", (0.6 * s_, -6.6, -4.9), (0.15, 0, 0.75 * s_), slot="h")
    o.add("head", (-0.8, -0.8, -0.5, 1.6, 1.6, 1.0), "gem", (0, -6.6, -5.0), (0, 0, 0.785), slot="h")
    o.add("head", (-3.6, -0.5, -0.4, 7.2, 1.0, 0.8), "glow", (0, -4.4, -4.6), slot="h")
    o.add("head", (-0.6, -2.2, -4.2, 1.2, 2.2, 8.4), "metal", (0, -8.4, 0), slot="h")
    for s_ in (-1, 1):
        o.add("head", (-0.5, -2.6, -2.0, 1.0, 2.6, 4.0), "trim", (4.6 * s_, -4.0, 0.2), slot="h")
    # 어깨 장갑 + 추진구
    for bone, x0, s_ in (("right_arm", -7.2, -1), ("left_arm", 2.6, 1)):
        o.add(bone, (x0, -3.6, -3.4, 4.6, 3.4, 6.8), "metal")
        o.add(bone, (x0 + (0 if s_ < 0 else 0.6), -4.4, -2.4, 4.0, 1.2, 4.8), "trim")
        o.add(bone, (x0 + (0.8 if s_ < 0 else 1.2), -2.8, 3.2, 2.6, 2.0, 1.6), "dark")
        o.add(bone, (x0 + (1.1 if s_ < 0 else 1.5), -2.5, 4.6, 2.0, 1.4, 0.4), "glow")
        o.add(bone, (x0 + 0.4, 5.6, -2.8, 3.8, 3.4, 5.6), "metal")
        o.add(bone, (x0 + (0.2 if s_ < 0 else 3.8), 6.2, -1.4, 0.6, 2.2, 2.8), "glow")
    # 가슴판 + 환기구 + 코어
    o.add("body", (-4.4, 0.4, -0.4, 8.8, 6.2, 0.8), "metal", (0, 0, -3.8))
    for k in range(3):
        o.add("body", (-3.6, -0.2, -0.2, 2.6, 0.4, 0.4), "dark", (0, 1.8 + k * 1.1, -4.4))
        o.add("body", (1.0, -0.2, -0.2, 2.6, 0.4, 0.4), "dark", (0, 1.8 + k * 1.1, -4.4))
    o.add("body", (-1.3, -1.3, -0.3, 2.6, 2.6, 0.6), "gem", (0, 5.4, -4.4), (0, 0, 0.785))
    # 등 추진기 두 개 + 날개판
    for s_ in (-1, 1):
        th = o.add("body", (-1.5, -1.5, -1.6, 3.0, 7.0, 3.2), "metal", (2.4 * s_, 2.4, 4.2), (0.25, 0, 0.12 * s_))
        o.add("body", (-1.1, 5.5, -1.2, 2.2, 1.4, 2.4), "dark", parent=th)
        o.add("body", (-0.8, 6.9, -0.9, 1.6, 0.6, 1.8), "glow", parent=th)
        o.add("body", (-0.3, -0.5, -2.6, 0.6, 5.0, 5.2), "trim", (4.6 * s_, 1.2, 4.8), (0.5, 0.35 * s_, 0.25 * s_))
    o.add("body", (-5.0, 9.2, -3.1, 10, 2.0, 6.2), "dark")
    o.add("body", (-1.4, 8.8, -3.7, 2.8, 2.6, 0.7), "trim")
    # 허리 앞뒤 장갑판 (다리 따라 움직임)
    o.add("body", (-2.4, 0, -0.3, 4.8, 5, 0.6), "metal", (0, 11.4, -3.6), slot="l", anim="f")
    o.add("body", (-2.8, 0, -0.3, 5.6, 4.5, 0.6), "metal", (0, 11.4, 3.2), slot="l", anim="b")
    # 무릎 장갑 + 종아리 추진구
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-2.6, 3.2, -3.2, 5.2, 2.6, 1.2), "trim", slot="l")
        o.add(bone, (-2.8, 7.4, -3.0, 5.6, 3.6, 6.0), "metal", slot="f")
        o.add(bone, (-1.2, 8.0, 2.8, 2.4, 2.4, 1.0), "dark", slot="f")
        o.add(bone, (-0.8, 8.4, 3.7, 1.6, 1.6, 0.4), "glow", slot="f")
    outfits["lancer"] = o

    # ===================== 사무라이: 옻칠한 갑주 (투구 앞장식·어깨 소데·허리 쿠사즈리·칼집) =====================
    o = Outfit("samurai")
    # 투구 앞장식(초승달 뿔) + 가운데 보석
    for s_ in (-1, 1):
        o.add("head", (-0.35, -5.2, -0.35, 0.7, 5.2, 0.7), "gold", (0.9 * s_, -7.6, -4.9), (0.2, 0, 0.55 * s_), slot="h")
        o.add("head", (-0.3, -2.6, -0.3, 0.6, 2.6, 0.6), "gold", (3.6 * s_, -11.6, -5.6), (0.2, 0, 0.15 * s_), slot="h")
    o.add("head", (-1.0, -1.0, -0.5, 2.0, 2.0, 1.0), "gem", (0, -7.4, -5.1), (0, 0, 0.785), slot="h")
    o.add("head", (-4.8, -0.6, -4.8, 9.6, 1.2, 9.6), "metal", (0, -8.2, 0), slot="h")
    # 후키가에시 (투구 옆 젖혀진 날개)
    for s_ in (-1, 1):
        o.add("head", (-0.3, -1.6, -1.8, 0.6, 3.2, 3.6), "cloth", (4.9 * s_, -6.4, -3.4), (0, 0.6 * s_, 0.25 * s_), slot="h")
    # 시코로 (목 가리개 3겹)
    for k in range(3):
        o.add("head", (-4.8 - k * 0.6, 0, -0.35, 9.6 + k * 1.2, 1.3, 0.7), "metal" if k % 2 == 0 else "cloth", (0, -6.6 + k * 1.3, 4.6 + k * 0.45), (0.35, 0, 0), slot="h")
    # 소데 (큰 어깨판: 끈으로 묶은 4겹 미늘판)
    for bone, x0, s_ in (("right_arm", -7.6, -1), ("left_arm", 2.6, 1)):
        o.add(bone, (x0 + (0.4 if s_ < 0 else 0), -3.2, -3.2, 4.6, 1.2, 6.4), "trim")
        for k in range(4):
            o.add(bone, (x0 + (0.0 if s_ < 0 else 0.0) + (-0.2 * k if s_ < 0 else 0.2 * k), -2.2 + k * 1.6, -3.4, 5.0, 1.5, 6.8), "metal" if k % 2 == 0 else "cloth")
        o.add(bone, (x0 + (0.0 if s_ < 0 else 4.6), -2.0, -0.3, 0.4, 6.0, 0.6), "gold")
        o.add(bone, (x0 + 0.6, 5.4, -2.6, 3.6, 3.8, 5.2), "metal")   # 코테(팔 토시)
        o.add(bone, (x0 + 0.6, 6.4, -2.7, 3.6, 0.5, 5.4), "trim")
    # 도 (가슴판: 가로 미늘 띠 + 금 테 + 가운데 문장)
    o.add("body", (-4.4, 0.2, -0.4, 8.8, 7.6, 0.8), "metal", (0, 0, -3.8))
    for k in range(4):
        o.add("body", (-4.5, -0.15, -0.25, 9.0, 0.3, 0.5), "cloth", (0, 2.2 + k * 1.6, -4.3))
    o.add("body", (-4.5, -0.3, -0.3, 9.0, 0.6, 0.6), "trim", (0, 0.4, -4.3))
    o.add("body", (-1.2, -1.2, -0.3, 2.4, 2.4, 0.6), "gem", (0, 3.0, -4.5), (0, 0, 0.785))
    o.add("body", (-4.4, 0.2, -0.4, 8.8, 7.6, 0.8), "metal", (0, 0, 3.8))
    # 허리띠 (오비) + 왼쪽 허리의 칼집
    o.add("body", (-4.7, 8.2, -2.7, 9.4, 1.8, 5.4), "cloth2")
    o.add("body", (-0.8, 8.0, -3.1, 1.6, 2.2, 0.6), "trim")
    saya = o.add("body", (-0.55, -0.55, -0.5, 1.1, 1.1, 13.0), "dark", (4.4, 9.4, -6.0), (-0.42, 0.2, 0))
    o.add("body", (-0.7, -0.7, -0.2, 1.4, 1.4, 0.6), "trim", parent=saya)
    o.add("body", (-0.6, -0.6, 12.6, 1.2, 1.2, 0.6), "trim", parent=saya)
    # 쿠사즈리 (허리 아래 미늘 치마: 앞·뒤·옆, 다리 따라 움직임)
    o.add("body", (-2.6, 0, -0.35, 5.2, 4.8, 0.7), "metal", (0, 10.6, -3.3), slot="l", anim="f", bands="bottom")
    o.add("body", (-2.8, 0, -0.35, 5.6, 4.6, 0.7), "metal", (0, 10.6, 3.2), slot="l", anim="b", bands="bottom")
    for s_ in (-1, 1):
        o.add("body", (-0.35, 0, -2.6, 0.7, 4.4, 5.2), "metal", (4.6 * s_, 10.6, 0), (0, 0, 0.12 * s_), slot="l", bands="bottom")
    # 스네아테 (정강이 판) + 무릎
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-2.4, 4.6, -2.9, 4.8, 6.4, 0.8), "metal", slot="f")
        for k in range(3): o.add(bone, (-0.2, 5.2 + k * 2.0, -3.4, 0.4, 1.4, 0.4), "trim", slot="f")
        o.add(bone, (-2.5, 2.6, -3.1, 5.0, 2.0, 1.0), "cloth", slot="l")
    outfits["samurai"] = o

    # ===================== 격투가: 권성 도복 =====================
    o = Outfit("brawler")
    # 이마 띠 + 이마 보호대 + 뒤로 나부끼는 긴 매듭 끈
    o.add("head", (-4.8, -6.6, -4.8, 9.6, 1.7, 9.6), "cloth", slot="h")
    o.add("head", (-2.2, -7.0, -5.3, 4.4, 2.4, 0.7), "metal", slot="h")
    o.add("head", (-0.7, -0.7, -0.4, 1.4, 1.4, 0.8), "gem", (0, -5.8, -5.4), (0, 0, 0.785), slot="h")
    knot = o.add("head", (-1.0, -0.9, -0.5, 2.0, 1.8, 1.2), "cloth", (0, -5.8, 5.0), slot="h")
    for s, L in ((-1, 9.5), (1, 7.5)):
        t1 = o.add("head", (-0.9, 0, -0.2, 1.8, L, 0.4), "cloth", (0.9 * s, -5.6, 5.4), (0.55, 0, -0.28 * s), slot="h", anim="t", bands="bottom")
    # 도복 깃 (앞섶이 엇갈려 여며짐)
    for s in (-1, 1):
        o.add("body", (-1.0, -0.4, -0.3, 2.0, 9.6, 0.6), "cloth2", (2.7 * s, 0.0, -2.9 - (0.12 if s > 0 else 0)), (0, 0, 0.36 * s))
    o.add("body", (-3.4, -0.9, 1.9, 6.8, 1.8, 1.2), "cloth2")
    # 소매 없는 어깨: 뜯어진 천 + 왼쪽 어깨 징 박힌 가죽
    for bone, x0, s_ in (("right_arm", -3.5, -1), ("left_arm", -1.5, 1)):
        o.add(bone, (x0, -2.6, -2.6, 5.0, 3.2, 5.2), "cloth", bands="bottom")
    o.add("left_arm", (-1.8, -3.4, -3.0, 5.6, 2.8, 6.0), "leather", stitch=True)
    for k in range(3):
        o.add("left_arm", (-0.45, -2.0, -0.45, 0.9, 2.0, 0.9), "bone", (2.2, -3.0 + 0.3 * abs(k - 1), -1.9 + k * 1.9), (0, 0, 0.6))
    # 큰 염주 (목에서 가슴으로 늘어짐)
    for k in range(13):
        a = math.pi * (k / 12.0)
        x = -math.cos(a) * 4.0; y = 0.4 + math.sin(a) * 5.4
        big = k == 6
        r = 1.0 if big else 0.72
        o.add("body", (-r, -r, -r, 2 * r, 2 * r, 2 * r), "gem" if big else ("gold" if k % 4 == 2 else "dark"), (x, y, -3.3 - 0.3 * math.sin(a)), (0, 0, 0.785))
    for k in range(7):
        a = math.pi * (k / 6.0)
        o.add("body", (-0.72, -0.72, -0.72, 1.44, 1.44, 1.44), "dark", (-math.cos(a) * 4.0, 0.2 + math.sin(a) * 1.2, 2.6), (0, 0, 0.785))
    # 굵은 밧줄 허리띠 + 매듭 + 늘어진 끈
    o.add("body", (-4.9, 9.0, -3.0, 9.8, 2.0, 6.0), "bone", stitch=True)
    o.add("body", (-1.7, 8.7, -3.9, 3.4, 2.6, 1.4), "bone")
    for s, L in ((-1, 6.4), (1, 7.6)):
        r1 = o.add("body", (-0.6, 0, -0.4, 1.2, L, 0.9), "bone", (0.9 * s, 10.8, -3.6), (0, 0, -0.12 * s), slot="c", anim="f")
        o.add("body", (-0.85, L - 0.4, -0.6, 1.7, 1.4, 1.3), "trim", parent=r1)
    # 도복 자락 (앞뒤 짧은 갈래)
    for s in (-1, 1):
        o.add("body", (-2.0, 0, -0.35, 4.0, 5.6, 0.7), "cloth", (2.45 * s, 11.0, -2.9), (0, 0, -0.05 * s), slot="l", anim="f", bands="bottom")
    o.add("body", (-4.7, 0, -0.35, 9.4, 7.0, 0.7), "cloth", (0, 11.0, 2.9), slot="l", anim="b", bands="bottom", runes=True)
    # 등 뒤 투기 문양: 천천히 도는 빛 조각
    ring(o, "body", 8, 3.4, (0, 4.6, 3.4), (1.8, 0.7, 0.4), "glow", "c", "r")
    o.add("body", (-0.9, -0.9, -0.3, 1.8, 1.8, 0.6), "gem", (0, 4.6, 3.3), (0, 0, 0.785))
    # 팔 붕대 + 정강이 붕대 · 무릎 보호대
    for bone, x0 in (("right_arm", -3.0), ("left_arm", -1.0)):
        for k in range(2): o.add(bone, (x0 - 0.35, 3.2 + k * 1.3, -2.35, 4.7, 0.9, 4.7), "cloth2")
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-2.7, 4.0, -2.7, 5.4, 1.2, 5.4), "leather", slot="l", stitch=True)
        o.add(bone, (-1.6, 2.6, -3.2, 3.2, 3.0, 0.9), "metal", slot="l")
        for k in range(4): o.add(bone, (-2.45, 6.4 + k * 1.3, -2.45, 4.9, 0.9, 4.9), "cloth2", slot="f")
        o.add(bone, (-2.6, 11.0, -3.2, 5.2, 1.1, 5.8), "dark", slot="f")
    outfits["brawler"] = o

    # ===================== 총사: 마탄의 사수 =====================
    o = Outfit("gunner")
    # 챙 넓은 모자 (한쪽 챙이 접혀 올라감) + 깃털 + 보석 장식 + 고글
    brim = o.add("head", (-7.2, -8.9, -7.0, 14.4, 0.9, 14.0), "cloth", slot="h", bands="edge")
    o.add("head", (-0.45, -3.6, -5.4, 0.9, 3.8, 10.8), "cloth", (7.0, -8.6, 0), (0, 0, 0.42), parent=brim, bands="edge")
    o.add("head", (-0.45, -1.4, -5.0, 0.9, 1.6, 10.0), "cloth", (-7.1, -8.4, 0), (0, 0, -0.5), parent=brim)
    o.add("head", (-4.6, -12.8, -4.6, 9.2, 4.2, 9.2), "cloth", parent=brim, folds=True)
    o.add("head", (-3.6, -13.6, -3.8, 7.2, 1.0, 7.6), "cloth", parent=brim)
    o.add("head", (-4.9, -10.6, -4.9, 9.8, 1.7, 9.8), "cloth2", parent=brim)
    o.add("head", (-1.0, -1.0, -0.4, 2.0, 2.0, 0.8), "gem", (4.95, -9.9, -2.4), (0, 1.57, 0.785), parent=brim)
    for k, (L, a) in enumerate(((8.5, 0.95), (7.0, 1.2), (5.5, 1.5))):
        f = o.add("head", (-0.25, -L, -0.9, 0.5, L, 1.8), "feather", (5.0, -10.2, -1.6 + k * 0.5), (-a, 0, 0.22 + 0.1 * k), parent=brim, anim="t")
    for s in (-1, 1): o.add("head", (-1.3, -1.2, -0.6, 2.6, 2.4, 1.1), "metal", (2.0 * s, -7.4, -4.9), slot="h")
    for s in (-1, 1): o.add("head", (-0.8, -0.8, -0.3, 1.6, 1.6, 0.5), "glow", (2.0 * s, -7.4, -5.4), slot="h")
    o.add("head", (-4.7, -7.9, -4.7, 9.4, 0.9, 9.4), "leather", slot="h")
    # 높은 깃 + 어깨 망토
    o.add("body", (-4.4, -3.0, 0, 8.8, 3.4, 0.9), "cloth", (0, 0.4, 1.9), (-0.2, 0, 0), bands="edge")
    for s in (-1, 1):
        o.add("body", (-0.45, -2.4, -1.9, 0.9, 2.8, 3.8), "cloth", (4.2 * s, 0.2, 0.3), (0, 0, 0.22 * s), bands="edge")
        o.add("body", (-1.0, 0, -0.3, 2.0, 8.6, 0.6), "cloth2", (2.5 * s, 0.2, -2.8), (0, 0, 0.12 * s))
    o.add("body", (-5.4, -0.7, -3.2, 10.8, 3.0, 6.4), "cloth", bands="bottom")
    # 어깨에서 허리로 가로지르는 탄띠 (빛나는 마탄)
    bel = o.add("body", (-0.9, -7.2, -0.35, 1.8, 14.4, 0.7), "leather", (0, 5.0, -3.4), (0, 0, -0.62), stitch=True)
    for k in range(7):
        o.add("body", (-0.75, -6.1 + k * 1.75, -0.9, 1.5, 0.95, 0.8), "gem" if k % 2 else "gold", parent=bel)
    o.add("body", (-0.9, -7.2, -0.35, 1.8, 14.4, 0.7), "leather", (0, 5.0, 3.2), (0, 0, 0.62), stitch=True)
    # 어깨 견장 + 접어 올린 소매
    for bone, x0, s_ in (("right_arm", -4.0, -1), ("left_arm", -2.0, 1)):
        o.add(bone, (x0, -3.0, -3.0, 6.0, 1.2, 6.0), "trim")
        for k in range(4): o.add(bone, (x0 + (0 if s_ < 0 else 5.2), -1.8, -2.6 + k * 1.4, 0.8, 1.7, 0.8), "gold")
    for bone, x0 in (("right_arm", -3.0), ("left_arm", -1.0)):
        o.add(bone, (x0 - 0.9, 5.2, -2.9, 5.8, 2.6, 5.8), "cloth2", bands="edge")
        o.add(bone, (x0 - 0.5, 7.8, -2.5, 5.0, 2.4, 5.0), "leather", stitch=True)
    # 허리띠 · 큰 버클 · 양쪽 총집
    o.add("body", (-4.9, 9.0, -3.0, 9.8, 1.6, 6.0), "leather", stitch=True)
    o.add("body", (-1.3, 8.7, -3.6, 2.6, 2.2, 0.8), "gold")
    o.add("body", (-0.6, 9.2, -3.9, 1.2, 1.2, 0.5), "gem")
    for s in (-1, 1):
        h = o.add("body", (-0.9, 0, -1.4, 1.8, 6.4, 2.8), "leather", (5.2 * s, 10.0, -0.4), (0.12, 0, -0.16 * s), stitch=True)
        o.add("body", (-0.6, -2.2, -0.2, 1.2, 2.6, 2.0), "dark", (0, 0, 0.2), (-0.5, 0, 0), parent=h)
        o.add("body", (-1.05, 1.0, -1.55, 2.1, 0.8, 3.1), "trim", parent=h)
    # 긴 외투 자락 (앞이 트이고 뒤는 두 갈래)
    for s in (-1, 1):
        o.add("body", (-1.5, 0, -0.35, 3.0, 11.0, 0.7), "cloth", (3.5 * s, 11.0, -2.9), (0, 0, -0.07 * s), slot="l", anim="f", bands="bottom")
        o.add("body", (-2.5, 0, -0.35, 5.0, 12.2, 0.7), "cloth", (2.5 * s, 11.0, 2.95), (0, 0, -0.08 * s), slot="l", anim="b", bands="bottom", runes=True)
        o.add("body", (-0.35, 0, -2.8, 0.7, 11.2, 5.6), "cloth", (4.9 * s, 11.0, 0), (0, 0, -0.06 * s), slot="l", bands="bottom")
    # 긴 장화
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-2.9, 5.0, -2.9, 5.8, 1.6, 5.8), "leather", slot="f", stitch=True)
        o.add(bone, (-2.6, 6.6, -2.6, 5.2, 5.0, 5.2), "dark", slot="f")
        for k in range(2): o.add(bone, (-2.75, 7.6 + k * 1.8, -2.75, 5.5, 0.6, 5.5), "trim", slot="f")
    outfits["gunner"] = o

    # ===================== 시간술사: 크로노스의 시간술사 (속성 없음) =====================
    o = Outfit("chronomancer")
    # 머리: 뒤에 세운 시계 문자판 관 + 이마 톱니 + 외알 안경
    o.add("head", (-4.8, -7.6, -4.8, 9.6, 1.3, 9.6), "gold", slot="h")
    g0 = o.add("head", (-1.5, -1.5, -0.4, 3.0, 3.0, 0.8), "gold", (0, -7.6, -5.0), (0, 0, 0), slot="h")
    o.add("head", (-1.5, -1.5, -0.35, 3.0, 3.0, 0.7), "gold", (0, 0, 0), (0, 0, 0.785), parent=g0)
    o.add("head", (-0.8, -0.8, -0.7, 1.6, 1.6, 0.6), "gem", (0, 0, 0), (0, 0, 0.785), parent=g0)
    o.add("head", (-1.3, -1.3, -0.25, 2.6, 2.6, 0.5), "gold", (2.0, -3.9, -4.6), (0, 0, 0.785), slot="h")
    o.add("head", (-0.8, -0.8, -0.35, 1.6, 1.6, 0.5), "glow", (2.0, -3.9, -4.7), (0, 0, 0.785), slot="h")
    o.add("head", (-0.12, 0, -0.12, 0.25, 4.0, 0.25), "gold", (3.6, -3.2, -4.6), (0, 0, -0.25), slot="h", anim="t")
    crown = o.add("head", (0, 0, 0, 0, 0, 0), "none", (0, -9.4, 4.9), (-0.12, 0, 0), slot="h")
    for k in range(20):
        a = 2 * math.pi * k / 20
        o.add("head", (-1.0, -0.45, -0.35, 2.0, 0.9, 0.7), "gold", (math.cos(a) * 6.0, math.sin(a) * 6.0, 0), (0, 0, a + math.pi / 2), parent=crown)
    for k in range(12):
        a = 2 * math.pi * k / 12; b = k % 3 == 0
        o.add("head", (-0.3 if not b else -0.45, -0.6 if not b else -1.0, -0.3, 0.6 if not b else 0.9, 1.2 if not b else 2.0, 0.6), "glow" if b else "cloth2", (math.cos(a) * 4.7, math.sin(a) * 4.7, 0), (0, 0, a + math.pi / 2), parent=crown)
        if b: o.add("head", (-0.6, -1.6, -0.3, 1.2, 3.2, 0.6), "gold", (math.cos(a) * 7.6, math.sin(a) * 7.6, 0), (0, 0, a + math.pi / 2), parent=crown)
    o.add("head", (-0.35, -4.2, -0.45, 0.7, 4.6, 0.5), "glow", (0, 0, 0), (0, 0, -0.5), parent=crown)
    o.add("head", (-0.45, -3.0, -0.6, 0.9, 3.3, 0.5), "cloth2", (0, 0, 0), (0, 0, 0.95), parent=crown)
    # 높은 깃 + 두 겹 어깨 망토 + 목 회중시계
    o.add("body", (-4.7, -3.6, 0, 9.4, 4.0, 0.9), "cloth", (0, 0.4, 2.0), (-0.24, 0, 0), bands="edge")
    for s in (-1, 1):
        o.add("body", (-0.45, -3.0, -2.0, 0.9, 3.4, 4.0), "cloth", (4.4 * s, 0.2, 0.2), (0, 0, 0.26 * s), bands="edge")
    o.add("body", (-5.7, -0.8, -3.3, 11.4, 3.2, 6.6), "cloth2", bands="bottom")
    o.add("body", (-5.3, 1.6, -3.15, 10.6, 2.6, 6.3), "cloth", bands="bottom")
    for s in (-1, 1):
        o.add("body", (-0.15, 0, -0.15, 0.3, 4.4, 0.3), "gold", (1.9 * s, 0.8, -3.6), (0, 0, 0.42 * s))
    w = o.add("body", (-1.6, -1.6, -0.5, 3.2, 3.2, 0.9), "gold", (0, 6.0, -3.5), (0, 0, 0))
    o.add("body", (-1.6, -1.6, -0.45, 3.2, 3.2, 0.8), "gold", (0, 0, 0), (0, 0, 0.785), parent=w)
    o.add("body", (-1.2, -1.2, -0.75, 2.4, 2.4, 0.5), "cloth2", (0, 0, 0), (0, 0, 0.785), parent=w, bands="none")
    o.add("body", (-0.2, -1.2, -0.95, 0.4, 1.3, 0.3), "dark", parent=w); o.add("body", (-0.2, -0.9, -0.95, 0.4, 1.0, 0.3), "glow", (0, 0, 0), (0, 0, 1.9), parent=w)
    # 어깨 톱니바퀴 (왼쪽 큰 것, 오른쪽 작은 것) + 넓은 소매
    for bone, x, n, r in (("left_arm", 1.4, 10, 3.2), ("right_arm", -1.4, 8, 2.4)):
        s = 1 if x > 0 else -1
        hub = o.add(bone, (-0.6, -1.3, -1.3, 1.2, 2.6, 2.6), "gem", (x + s * 2.6, -1.6, 0), (0, 0, 0.35 * s))
        for k in range(n):
            a = 2 * math.pi * k / n
            o.add(bone, (-0.5, -0.8, -1.05, 1.0, 1.6, 2.1), "gold", (0, math.sin(a) * r * 0.72, math.cos(a) * r * 0.72), (a, 0, 0), parent=hub)
            o.add(bone, (-0.4, -0.45, -0.5, 0.8, 0.9, 1.0), "trim", (0, math.sin(a) * r, math.cos(a) * r), (-a, 0, 0), parent=hub)
    sleeve(o, "cloth", "trim", flare=0.9, glow_ring=True)
    # 허리: 넓은 띠 + 톱니 버클 + 모래시계
    o.add("body", (-5.0, 8.6, -3.1, 10.0, 2.4, 6.2), "cloth2", bands="edge")
    b = o.add("body", (-1.3, -1.3, -0.5, 2.6, 2.6, 0.8), "gold", (0, 9.8, -3.4)); o.add("body", (-1.3, -1.3, -0.45, 2.6, 2.6, 0.7), "gold", (0, 0, 0), (0, 0, 0.785), parent=b); o.add("body", (-0.6, -0.6, -0.8, 1.2, 1.2, 0.5), "gem", parent=b)
    hg = o.add("body", (-1.1, 0, -1.1, 2.2, 0.6, 2.2), "gold", (-5.7, 10.4, -0.6), (0, 0, 0.1), anim="t")
    for y, r in ((0.6, 0.9), (1.4, 0.55), (2.0, 0.55), (2.6, 0.9)): o.add("body", (-r, y, -r, 2 * r, 0.8, 2 * r), "glow", parent=hg)
    o.add("body", (-1.1, 3.4, -1.1, 2.2, 0.6, 2.2), "gold", parent=hg)
    # 외투 자락 (앞 트임, 상앗빛 안감) + 등 망토에 시계 고리
    robe_skirt(o, "cloth", "trim", 11.4, open_front=True, inner="cloth2")
    cape = o.add("body", (-5.0, 0, 0, 10.0, 21, 0.8), "cloth", (0, 0.4, 3.3), anim="c", bands="bottom")
    o.add("body", (-5.1, 0, -0.1, 10.2, 1.4, 1.0), "trim", parent=cape)
    for k in range(16):
        a = 2 * math.pi * k / 16
        o.add("body", (-0.8, -0.35, 0, 1.6, 0.7, 0.4), "gold", (math.cos(a) * 3.7, 9.0 + math.sin(a) * 3.7, 0.8), (0, 0, a + math.pi / 2), parent=cape)
    for k in range(12):
        a = 2 * math.pi * k / 12
        o.add("body", (-0.2, -0.5, 0, 0.4, 1.0, 0.35), "glow", (math.cos(a) * 2.7, 9.0 + math.sin(a) * 2.7, 0.8), (0, 0, a + math.pi / 2), parent=cape)
    o.add("body", (-0.25, -2.4, 0, 0.5, 2.6, 0.4), "glow", (0, 9.0, 0.85), (0, 0, -0.5), parent=cape)
    o.add("body", (-0.3, -1.7, 0, 0.6, 1.9, 0.4), "cloth2", (0, 9.0, 0.85), (0, 0, 1.1), parent=cape)
    # 등 뒤에서 도는 시각 고리
    ring(o, "body", 12, 9.0, (0, 5, 7.4), (0.7, 2.0, 0.5), "glow", "c", "r")
    boots(o, "dark", "trim")
    outfits["chronomancer"] = o

    # ===================== 용제: 용의 왕관과 비늘 갑주 (속성 없음) =====================
    o = Outfit("dragonlord")
    # 머리: 용 아가리 투구 — 위턱이 이마를 덮고, 큰 뿔 둘·작은 뿔 둘·등줄기 볏
    o.add("head", (-5.0, -9.2, -5.0, 10.0, 4.4, 10.0), "metal", slot="h", stitch=True)
    o.add("head", (-3.4, -8.6, -8.2, 6.8, 2.6, 3.6), "metal", slot="h"); o.add("head", (-2.4, -9.3, -7.6, 4.8, 1.0, 3.2), "cloth2", slot="h")
    for s in (-1, 1):
        for k in range(4): o.add("head", (-0.4, 0, -0.4, 0.8, 1.7 - 0.25 * k, 0.8), "bone", (s * 3.0, -6.1, -7.8 + k * 1.3), (0, 0, 0), slot="h")
        o.add("head", (-0.4, 0, -0.4, 0.8, 1.5, 0.8), "bone", (s * 1.2, -6.1, -7.9), (0, 0, 0), slot="h")
        o.add("head", (-1.0, -0.6, -1.2, 2.0, 1.2, 2.4), "gold", (s * 3.4, -8.4, -5.4), (0, 0.3 * s, 0.35 * s), slot="h"); o.add("head", (-0.35, -0.4, -0.9, 0.7, 0.8, 1.6), "glow", (s * 4.1, -7.6, -5.4), (0, 0.2 * s, 0.2 * s), slot="h")
        h1 = o.add("head", (-1.2, -4.2, -1.2, 2.4, 4.4, 2.4), "bone", (s * 4.0, -8.6, 1.0), (-0.75, 0, 0.5 * s), slot="h"); h2 = o.add("head", (-0.95, -4.0, -0.95, 1.9, 4.2, 1.9), "bone", (0, -4.0, 0), (-0.45, 0, -0.18 * s), parent=h1)
        h3 = o.add("head", (-0.65, -3.8, -0.65, 1.3, 4.0, 1.3), "bone", (0, -3.8, 0), (0.45, 0, -0.18 * s), parent=h2); o.add("head", (-0.35, -2.6, -0.35, 0.7, 2.8, 0.7), "gold", (0, -3.6, 0), (0.4, 0, 0), parent=h3)
        o.add("head", (-1.45, -1.0, -1.45, 2.9, 0.8, 2.9), "gold", (0, -1.0, 0), parent=h1)
        g1 = o.add("head", (-0.7, -3.4, -0.7, 1.4, 3.6, 1.4), "bone", (s * 4.8, -5.4, 2.4), (-0.95, 0, 0.95 * s), slot="h"); o.add("head", (-0.4, -2.4, -0.4, 0.8, 2.6, 0.8), "gold", (0, -3.2, 0), (0.4, 0, 0), parent=g1)
        o.add("head", (-0.5, 0, -2.4, 1.0, 5.0, 4.8), "metal", (s * 4.7, -5.2, -1.0), (0, 0, -0.08 * s), slot="h", stitch=True)
    for k in range(4): o.add("head", (-0.4, -2.6 + 0.3 * k, -0.9, 0.8, 2.8, 1.8), "cloth2", (0, -9.0 + k * 0.5, -2.6 + k * 2.5), (-0.55 - 0.18 * k, 0, 0), slot="h")
    for k in range(5): o.add("head", (-0.8, 0, -0.3, 1.6, 7.5 - abs(k - 2) * 1.3, 0.6), "fur", ((k - 2) * 1.7, -5.0, 5.0), (0.22 + 0.05 * (k % 2), 0, (k - 2) * -0.1), slot="h", anim="c")
    # 몸통: 가슴 비늘판 + 박동하는 용의 심장 + 갈비뼈 장식
    o.add("body", (-5.2, -0.6, -3.2, 10.4, 7.4, 6.4), "metal", stitch=True)
    for r in range(3):
        for k in range(4 - r % 2): o.add("body", (-1.2, 0, -0.35, 2.4, 2.4, 0.6), "cloth" if (r + k) % 2 else "cloth2", (-3.6 + (r % 2) * 1.2 + k * 2.4, 0.4 + r * 1.9, -3.5 - r * 0.05), (-0.16, 0, 0), bands="edge")
    c0 = o.add("body", (-1.7, -1.7, -0.6, 3.4, 3.4, 1.0), "gold", (0, 3.6, -3.9), (0, 0, 0.785)); o.add("body", (-1.1, -1.1, -1.0, 2.2, 2.2, 0.8), "gem", parent=c0)
    for s in (-1, 1):
        for k in range(3): o.add("body", (-0.45, -0.45, -0.4, 4.0 - k * 0.6, 0.9, 0.8), "bone", (s * 1.6, 2.4 + k * 1.7, -4.0), (0, 0 if s > 0 else math.pi, (0.35 - k * 0.12) * s))
    o.add("body", (-4.9, -3.4, 0, 9.8, 4.0, 0.9), "metal", (0, 0.4, 2.2), (-0.3, 0, 0), stitch=True)
    for k in range(5): o.add("body", (-0.5, -2.6 + abs(k - 2) * 0.5, -0.4, 1.0, 2.8, 0.8), "bone", ((k - 2) * 2.0, -2.7, 3.2), (-0.35, 0, (k - 2) * 0.16))
    # 어깨: 왼쪽 용머리, 오른쪽 겹비늘과 가시
    d0 = o.add("left_arm", (-2.6, -2.6, -3.4, 6.2, 3.6, 6.6), "metal", (1.6, -1.6, 0), (0, 0, 0.18), stitch=True)
    o.add("left_arm", (-1.6, -1.6, -3.4, 3.6, 2.6, 3.6), "metal", (0.8, -0.2, -3.0), (0.12, 0, 0), parent=d0); o.add("left_arm", (-1.3, 0, -2.6, 3.0, 0.9, 3.0), "cloth2", (0.8, 1.3, -3.0), (0.42, 0, 0), parent=d0)
    for s in (-1, 1):
        o.add("left_arm", (-0.3, 0, -0.3, 0.6, 1.1, 0.6), "bone", (0.9 + s * 1.3, 0.8, -6.0), parent=d0); o.add("left_arm", (-0.3, -0.4, -0.5, 0.6, 0.8, 1.0), "glow", (0.9 + s * 1.7, -1.0, -4.2), (0, 0.2 * s, 0), parent=d0)
        hh = o.add("left_arm", (-0.55, -2.8, -0.55, 1.1, 3.0, 1.1), "bone", (0.8 + s * 1.5, -2.2, 0.4), (-0.85, 0, 0.35 * s), parent=d0); o.add("left_arm", (-0.35, -2.2, -0.35, 0.7, 2.4, 0.7), "gold", (0, -2.6, 0), (-0.4, 0, 0), parent=hh)
    for k in range(3): o.add("right_arm", (-4.4 + k * 0.4, -0.4, -3.3 + k * 0.15, 5.6 - k * 0.5, 2.2, 6.6 - k * 0.3), "cloth" if k % 2 else "metal", (-0.6 - k * 0.35, -3.6 + k * 1.7, 0), (0, 0, -0.2 - 0.07 * k), bands="bottom")
    for k in range(3): o.add("right_arm", (-0.5, -3.0 + k * 0.5, -0.5, 1.0, 3.2, 1.0), "bone", (-3.2 - k * 0.5, -3.4 + k * 0.9, -1.6 + k * 1.6), (0.3 - k * 0.3, 0, -0.75))
    # 팔: 발톱 건틀릿
    for bone, x0, s in (("right_arm", -3.0, -1), ("left_arm", -1.0, 1)):
        o.add(bone, (x0 - 1.4, 4.8, -3.4, 6.8, 4.6, 6.8), "metal", stitch=True); o.add(bone, (x0 - 1.5, 4.4, -3.5, 7.0, 0.8, 7.0), "trim")
        for k in range(2): o.add(bone, (-0.4, -2.0, -0.6, 0.8, 2.2, 1.2), "bone", (x0 + 2 + s * 3.3, 5.6 + k * 1.9, 0), (0, 0, 0.9 * s))
        for k in range(3): o.add(bone, (-0.35, 0, -0.35, 0.7, 1.7, 0.7), "bone", (x0 + 2 + s * 1.6, 9.8, -1.6 + k * 1.6), (0, 0, 0.2 * s))
    # 허리와 다리: 비늘 치마 + 가운데 드림 + 정강이 발톱
    o.add("body", (-5.1, 8.8, -3.1, 10.2, 2.4, 6.2), "leather", stitch=True); b = o.add("body", (-1.6, -1.4, -0.5, 3.2, 2.8, 0.9), "gold", (0, 10.0, -3.5)); o.add("body", (-0.7, -0.7, -0.9, 1.4, 1.4, 0.6), "gem", (0, 0, 0), (0, 0, 0.785), parent=b)
    for s in (-1, 1): o.add("body", (-0.4, -1.8, -0.4, 0.8, 2.0, 0.8), "bone", (s * 1.7, 9.4, -3.7), (0, 0, 0.6 * s))
    o.add("body", (-1.5, 0, -0.35, 3.0, 9.6, 0.7), "cloth2", (0, 11.2, -3.2), slot="l", anim="f", bands="bottom")
    for s in (-1, 1): o.add("body", (-1.7, 0, -0.4, 3.4, 7.2, 0.8), "metal", (s * 3.3, 11.2, -2.95), (0, 0, -0.06 * s), slot="l", anim="f", stitch=True); o.add("body", (-0.5, 0, -2.9, 1, 7.6, 5.8), "metal", (s * 4.9, 11.2, 0), slot="l", bands="bottom", stitch=True)
    # 등: 찢긴 날개막 망토 둘 + 척추 가시 + 꼬리
    for s in (-1, 1):
        cp = o.add("body", (-2.6, 0, 0, 5.2, 19.5, 0.7), "cloth", (s * 2.5, 0.6, 3.4), (0, 0, -0.07 * s), anim="c", bands="bottom")
        for k in range(3): o.add("body", (-0.25, 0, 0, 0.5, 18.5 - k * 2.5, 0.5), "bone", ((k - 1) * 1.9, 0.4, 0.5), (0, 0, (k - 1) * 0.05), parent=cp)
    for k in range(5): o.add("body", (-0.5, -0.5, 0, 1.0, 1.2, 3.0 - 0.3 * k), "bone", (0, 0.6 + k * 2.1, 3.9), (0.55, 0, 0))
    t0 = o.add("body", (-1.6, 0, -1.4, 3.2, 6.5, 2.8), "metal", (0, 10.8, 3.6), (0.6, 0, 0), slot="l", anim="b", stitch=True); t1 = o.add("body", (-1.15, 0, -1.0, 2.3, 6.0, 2.0), "metal", (0, 6.2, 0), (0.35, 0, 0), parent=t0, stitch=True); t2 = o.add("body", (-0.7, 0, -0.6, 1.4, 5.4, 1.2), "cloth2", (0, 5.8, 0), (0.4, 0, 0), parent=t1); o.add("body", (-1.3, 0, -0.2, 2.6, 3.0, 0.4), "glow", (0, 4.8, 0), (0, 0, 0.785), parent=t2)
    for q, tp in ((0, t0), (1, t1)): o.add("body", (-0.4, 1.5, 1.0 - q * 0.3, 0.8, 1.6, 1.8), "bone", (0, 0, 0), (0.35, 0, 0), parent=tp)
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-1.9, 2.4, -3.2, 3.8, 3.6, 0.9), "metal", slot="l", stitch=True); o.add(bone, (-0.5, -1.6, -1.2, 1.0, 2.0, 1.6), "bone", (0, 4.6, -3.2), (0.7, 0, 0), slot="l")
        o.add(bone, (-3.2, 7.2, -3.2, 6.4, 4.2, 6.4), "metal", slot="f", stitch=True); o.add(bone, (-3.3, 6.9, -3.3, 6.6, 0.8, 6.6), "trim", slot="f")
        for k in range(3): o.add(bone, (-0.45, -0.5, -1.9, 0.9, 1.0, 2.0), "bone", ((k - 1) * 1.7, 11.4, -3.0), (0.25, 0, 0), slot="f")
    outfits["dragonlord"] = o

    # ===================== 공간술사: 접힌 공간을 두른 관측자 (속성 없음) =====================
    o = Outfit("spatialist")
    def cube(bone, c, h, w, mat, rot=(0, 0, 0), parent=None, slot="c", anim=None):   # 모서리만 남은 입방체
        kw = dict(slot=slot) if parent is None else dict(parent=parent)
        if anim and parent is None: kw["anim"] = anim
        r = o.add(bone, (0, 0, 0, 0, 0, 0), "none", c, rot, **kw)
        for s in (-1, 1):
            for t in (-1, 1):
                o.add(bone, (-h - w / 2, s * h - w / 2, t * h - w / 2, 2 * h + w, w, w), mat, parent=r); o.add(bone, (s * h - w / 2, -h - w / 2, t * h - w / 2, w, 2 * h + w, w), mat, parent=r); o.add(bone, (s * h - w / 2, t * h - w / 2, -h - w / 2, w, w, 2 * h + w), mat, parent=r)
        return r
    # 머리: 깊은 두건 + 한쪽 눈을 가린 각진 유리판 + 머리 뒤에 떠 있는 테서랙트 후광
    o.add("head", (-4.9, -8.9, -4.3, 9.8, 9.4, 9.4), "cloth", slot="h", bands="edge"); o.add("head", (-5.2, -9.4, -5.0, 10.4, 2.2, 2.0), "cloth2", slot="h", bands="edge")
    for s in (-1, 1): o.add("head", (-0.6, -7.4, -5.0, 1.2, 8.0, 2.0), "cloth2", (s * 4.8, 0, 0), (0, 0, 0.05 * s), slot="h")
    o.add("head", (-1.6, -9.0, 4.0, 3.2, 3.0, 3.4), "cloth", (0, 0, 0), (0.25, 0, 0), slot="h")
    o.add("head", (-1.9, -1.4, -0.3, 3.8, 2.8, 0.6), "glow", (-2.2, -4.2, -5.3), (0, 0, 0.0), slot="h"); o.add("head", (-2.2, -1.75, -0.2, 4.4, 0.5, 0.6), "trim", (-2.2, -4.2, -5.4), slot="h"); o.add("head", (-2.2, 1.25, -0.2, 4.4, 0.5, 0.6), "trim", (-2.2, -4.2, -5.4), slot="h")
    o.add("head", (-1.0, -1.0, -0.5, 2.0, 2.0, 1.0), "gem", (0, -8.3, -5.4), (0, 0, 0.785), slot="h")
    hl = cube("head", (0, -7.5, 9.2), 4.6, 0.7, "trim", (0.62, 0.785, 0), slot="h"); hi = cube("head", (0, 0, 0), 2.1, 0.6, "glow", (0.4, 0.4, 0), parent=hl); o.add("head", (-1.1, -1.1, -1.1, 2.2, 2.2, 2.2), "gem", parent=hi)
    for k, (x, y, z, w) in enumerate(((-7.6, -12.0, 5.0, 1.6), (7.8, -10.4, 6.2, 1.3), (5.6, -14.2, 8.0, 1.0), (-5.0, -15.4, 9.0, 1.2))): o.add("head", (-w / 2, -w / 2, -w / 2, w, w, w), "glow" if k % 2 else "gem", (x, y, z), (0.5, 0.6 * k, 0.3), slot="h")
    # 몸통: 비대칭으로 여민 긴 겉옷 + 별자리 가슴판 + 높은 깃
    o.add("body", (-5.0, -0.5, -3.0, 10.0, 11.8, 6.0), "cloth", bands="edge"); o.add("body", (-1.0, -0.3, -0.5, 6.0, 11.4, 1.0), "cloth2", (0, 0, -3.3), (0, 0, 0.1), bands="edge", runes=True)
    o.add("body", (-5.4, -0.9, -3.4, 10.8, 3.0, 6.8), "metal", bands="bottom", stitch=True)
    for s in (-1, 1): o.add("body", (-2.8, -4.4, -0.5, 5.6, 5.2, 1.0), "cloth2", (s * 3.0, 0.4, 2.6), (-0.3, -0.35 * s, 0.1 * s), bands="edge"); o.add("body", (-0.5, -3.4, -2.4, 1.0, 4.0, 4.6), "cloth2", (s * 4.9, 0.0, 0.2), (0, 0, 0.32 * s), bands="edge")
    b0 = cube("body", (0, 4.4, -4.2), 1.7, 0.55, "trim", (0.62, 0.785, 0)); o.add("body", (-0.9, -0.9, -0.9, 1.8, 1.8, 1.8), "glow", parent=b0)
    for s in (-1, 1): o.add("body", (-0.2, 0, -0.2, 0.4, 5.0, 0.4), "trim", (s * 3.6, 0.6, -3.6), (0, 0, 0.62 * s))
    # 어깨: 왼쪽 큰 테서랙트, 오른쪽 겹겹이 떠 있는 판
    q0 = cube("left_arm", (3.6, -3.6, 0), 2.9, 0.75, "trim", (0.3, 0.5, 0.2)); q1 = cube("left_arm", (0, 0, 0), 1.35, 0.55, "glow", (0.5, 0.3, 0), parent=q0); o.add("left_arm", (-0.8, -0.8, -0.8, 1.6, 1.6, 1.6), "gem", parent=q1)
    o.add("left_arm", (-1.6, -2.5, -2.8, 5.0, 2.4, 5.6), "metal", (0.2, 0, 0), (0, 0, 0.12), stitch=True)
    for k in range(3): o.add("right_arm", (-3.4, -0.35, -3.0 + 0.3 * k, 5.4 - 0.7 * k, 0.8, 6.0 - 0.6 * k), "metal" if k % 2 == 0 else "cloth2", (-1.6 - 0.7 * k, -2.6 - 1.5 * k, 0), (0, 0, -0.28 - 0.1 * k), bands="edge")
    o.add("right_arm", (-0.8, -0.8, -0.8, 1.6, 1.6, 1.6), "glow", (-4.4, -7.4, 0), (0.6, 0.6, 0))
    sleeve(o, "cloth", "trim", flare=1.0, glow_ring=True)
    # 허리와 자락: 네모 버클 띠 + 앞 드림 + 갈라진 뒷자락 (밑단에 떠 있는 조각)
    o.add("body", (-5.2, 8.8, -3.2, 10.4, 2.2, 6.4), "leather", stitch=True); o.add("body", (-1.7, -1.7, -0.4, 3.4, 3.4, 0.8), "trim", (0, 9.9, -3.6)); o.add("body", (-0.9, -0.9, -0.7, 1.8, 1.8, 0.6), "gem", (0, 9.9, -3.7), (0, 0, 0.785))
    o.add("body", (-1.7, 0, -0.35, 3.4, 11.0, 0.7), "cloth2", (-1.6, 11.0, -3.1), (0, 0, 0.05), slot="l", anim="f", bands="bottom", runes=True); o.add("body", (-1.6, 0, -0.35, 3.2, 8.0, 0.7), "cloth", (2.4, 11.0, -3.0), (0, 0, -0.06), slot="l", anim="f", bands="bottom")
    for s in (-1, 1):
        o.add("body", (-0.4, 0, -2.9, 0.8, 9.6, 5.8), "cloth", (s * 5.0, 11.0, 0), (0, 0, -0.07 * s), slot="l", bands="bottom"); cp = o.add("body", (-2.6, 0, 0, 5.2, 19.0, 0.7), "cloth", (s * 2.7, 1.0, 3.3), (0, 0, -0.06 * s), anim="c", bands="bottom")
        for k in range(3): o.add("body", (-0.6 + 0.1 * k, 0, -0.1, 1.2 - 0.2 * k, 1.2 - 0.2 * k, 0.9), "glow" if k % 2 else "cloth2", (s * (-1.6 + 1.5 * k), 19.6 + 1.3 * k, 0), (0, 0, 0.3 * k), parent=cp)
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-2.7, 0.2, -2.7, 5.4, 6.0, 5.4), "dark", slot="l"); o.add(bone, (-1.5, 3.8, -3.1, 3.0, 2.6, 0.8), "metal", slot="l", stitch=True)
        o.add(bone, (-2.9, 6.2, -2.9, 5.8, 5.2, 5.8), "leather", slot="f", stitch=True); o.add(bone, (-3.1, 6.0, -3.1, 6.2, 0.9, 6.2), "trim", slot="f"); o.add(bone, (-0.8, -0.8, -0.4, 1.6, 1.6, 0.8), "gem", (0, 7.9, -3.1), (0, 0, 0.785), slot="f")
    outfits["spatialist"] = o

    # ===================== 시공술사: 시계와 입방체를 함께 두른 시공의 군주 (속성 없음) =====================
    o = Outfit("aeonist")
    def dialring(bone, c, r, n, w, rot, slot="c", parent=None, big=3):   # 톱니 달린 시계 고리
        q = o.add(bone, (0, 0, 0, 0, 0, 0), "none", c, rot, **(dict(slot=slot) if parent is None else dict(parent=parent)))
        for k in range(n):
            a = 2 * math.pi * k / n; o.add(bone, (-math.pi * r / n - 0.15, -w / 2, -w / 2, 2 * math.pi * r / n + 0.3, w, w), "gold", (math.cos(a) * r, math.sin(a) * r, 0), (0, 0, a + math.pi / 2), parent=q)
        for k in range(12):
            a = 2 * math.pi * k / 12; b = k % big == 0; h = w * (1.7 if b else 1.0); o.add(bone, (-w * 0.4, -h / 2, -w * 0.4, w * 0.8, h, w * 0.8), "glow" if b else "cloth2", (math.cos(a) * r * 0.8, math.sin(a) * r * 0.8, 0), (0, 0, a + math.pi / 2), parent=q)
        return q
    # 머리: 시곗바늘 왕관 + 양 갈래 머리띠 + 뒤에 뜬 큰 시계와 그 안의 테서랙트
    o.add("head", (-4.8, -8.0, -4.8, 9.6, 1.6, 9.6), "gold", slot="h", stitch=True); o.add("head", (-4.6, -8.7, -4.6, 9.2, 0.9, 9.2), "cloth", slot="h")
    for k, (x, l) in enumerate(((0, 5.6), (-2.3, 4.0), (2.3, 4.0), (-4.2, 2.8), (4.2, 2.8))):   # 앞 가시 = 시곗바늘
        t = o.add("head", (-0.45, -l, -0.35, 0.9, l, 0.7), "gold", (x, -8.0, -4.7), (0.12, 0, x * 0.045), slot="h"); o.add("head", (-0.75, -0.75, -0.3, 1.5, 1.5, 0.6), "glow" if k == 0 else "cloth2", (0, -l * 0.6, 0), (0, 0, 0.785), parent=t)
    g0 = o.add("head", (-1.4, -1.4, -0.4, 2.8, 2.8, 0.8), "gold", (0, -7.3, -5.1), slot="h"); o.add("head", (-0.95, -0.95, -0.8, 1.9, 1.9, 0.7), "gem", (0, 0, 0), (0, 0, 0.785), parent=g0)
    for s in (-1, 1):
        o.add("head", (-0.5, -1.2, -2.0, 1.0, 5.6, 4.0), "cloth2", (s * 4.8, -5.4, 0.4), (0, 0, 0.04 * s), slot="h", bands="bottom"); o.add("head", (-0.55, -0.9, -0.9, 1.1, 1.8, 1.8), "gem" if s > 0 else "glow", (s * 5.1, -5.0, 0.4), (0.785, 0, 0), slot="h")
        o.add("head", (-0.35, -4.4, -0.8, 0.7, 5.0, 1.6), "gold", (s * 5.2, -5.6, 1.4), (-0.75, 0, 0.42 * s), slot="h")
    hd = dialring("head", (0, -9.6, 7.2), 7.0, 22, 0.85, (-0.1, 0, 0), slot="h")
    for a, l in ((-0.55, 5.2), (1.05, 3.6)): o.add("head", (-0.3, -l, -0.6, 0.6, l + 0.8, 0.5), "glow" if l > 4 else "cloth2", (0, 0, -0.3), (0, 0, a), parent=hd)
    for k in range(4): a = k * math.pi / 2; q = o.add("head", (-0.7, -1.9, -0.35, 1.4, 3.8, 0.7), "gold", (math.cos(a) * 8.4, math.sin(a) * 8.4, 0), (0, 0, a + math.pi / 2), parent=hd)
    hc = cube("head", (0, 0, 0.9), 2.6, 0.55, "trim", (0.62, 0.785, 0), parent=hd); o.add("head", (-1.0, -1.0, -1.0, 2.0, 2.0, 2.0), "gem", (0, 0, 0), (0.3, 0.4, 0), parent=hc)
    # 몸통: 남색 겉옷 + 상아 앞섶 + 가슴의 시계 심장 (입방체가 박힘)
    o.add("body", (-5.0, -0.5, -3.0, 10.0, 11.8, 6.0), "cloth", bands="edge"); o.add("body", (-2.1, -0.3, -0.5, 4.2, 11.4, 1.0), "cloth2", (0, 0, -3.2), bands="edge", runes=True)
    for s in (-1, 1): o.add("body", (-0.5, 0, -0.4, 1.0, 11.0, 1.0), "trim", (s * 2.4, 0, -3.3)); o.add("body", (-2.9, -4.8, -0.5, 5.8, 5.6, 1.0), "cloth2" if s < 0 else "cloth", (s * 3.0, 0.4, 2.7), (-0.32, -0.35 * s, 0.12 * s), bands="edge"); o.add("body", (-0.5, -3.6, -2.4, 1.0, 4.2, 4.6), "cloth" if s < 0 else "cloth2", (s * 4.9, 0.0, 0.2), (0, 0, 0.34 * s), bands="edge")
    o.add("body", (-5.5, -0.9, -3.4, 11.0, 2.8, 6.8), "metal", bands="bottom", stitch=True)
    ch = dialring("body", (0, 4.6, -4.0), 2.3, 12, 0.6, (0, 0, 0)); o.add("body", (-1.9, -1.9, 0.05, 3.8, 3.8, 0.4), "dark", (0, 0, 0), (0, 0, 0.785), parent=ch); cc = cube("body", (0, 0, -0.5), 0.85, 0.35, "trim", (0.62, 0.785, 0), parent=ch); o.add("body", (-0.6, -0.6, -0.6, 1.2, 1.2, 1.2), "glow", parent=cc)
    # 어깨: 왼쪽은 톱니 시계 방패, 오른쪽은 겹친 입방체
    sh = dialring("left_arm", (4.4, -1.6, 0), 3.6, 14, 0.9, (0, math.pi / 2, 0.0)); o.add("left_arm", (-1.3, -1.3, -0.7, 2.6, 2.6, 1.6), "gem", (0, 0, 0), (0, 0, 0.785), parent=sh); o.add("left_arm", (-0.3, -2.9, 0.4, 0.6, 3.0, 0.5), "glow", (0, 0, 0), (0, 0, -0.6), parent=sh)
    for k in range(3): o.add("left_arm", (-2.2, -0.4, -3.0 + 0.25 * k, 5.6 - 0.7 * k, 0.9, 6.0 - 0.5 * k), "cloth2" if k % 2 else "metal", (0.6 + 0.5 * k, -2.7 - 1.3 * k, 0), (0, 0, 0.2 + 0.1 * k), bands="edge")
    q0 = cube("right_arm", (-3.8, -3.9, 0), 2.8, 0.7, "trim", (0.3, 0.5, 0.2)); q1 = cube("right_arm", (0, 0, 0), 1.3, 0.5, "glow", (0.5, 0.3, 0), parent=q0); o.add("right_arm", (-0.8, -0.8, -0.8, 1.6, 1.6, 1.6), "gem", parent=q1); o.add("right_arm", (-3.4, -2.5, -2.9, 5.2, 2.4, 5.8), "metal", (-0.2, 0, 0), (0, 0, -0.14), stitch=True)
    sleeve(o, "cloth", "trim", flare=1.1, glow_ring=True)
    for bone, cx in (("right_arm", -1.0), ("left_arm", 1.0)): o.add(bone, (cx - 3.6, 5.2, -3.6, 7.2, 0.8, 7.2), "cloth2"); o.add(bone, (-0.9, -0.9, -0.4, 1.8, 1.8, 0.8), "gem", (cx, 8.6, -4.2), (0, 0, 0.785))
    # 허리: 상아 띠 + 톱니 버클 + 한쪽에 매단 열쇠 꾸러미
    o.add("body", (-5.2, 8.7, -3.2, 10.4, 2.4, 6.4), "leather", stitch=True); bk = o.add("body", (-1.6, -1.6, -0.5, 3.2, 3.2, 0.9), "gold", (0, 9.9, -3.7)); o.add("body", (-1.6, -1.6, -0.45, 3.2, 3.2, 0.8), "gold", (0, 0, 0), (0, 0, 0.785), parent=bk); o.add("body", (-0.8, -0.8, -0.9, 1.6, 1.6, 0.6), "glow", (0, 0, 0), (0, 0, 0.785), parent=bk)
    for k in range(3): ky = o.add("body", (-0.25, 0, -0.25, 0.5, 4.6 - k * 0.8, 0.5), "gold", (5.4 + 0.2 * k, 10.6, -2.0 + k * 1.0), (0.1 * (k - 1), 0, -0.12), slot="l", anim="t"); o.add("body", (-0.2, 3.0 - k * 0.8, -1.4, 0.4, 1.0, 1.4), "gold" if k % 2 else "glow", parent=ky)
    # 자락: 앞은 상아 드림 셋, 뒤는 길게 갈라진 두 폭 망토 (시계 무늬 / 균열 무늬)
    o.add("body", (-1.7, 0, -0.35, 3.4, 11.6, 0.7), "cloth2", (0, 11.0, -3.2), slot="l", anim="f", bands="bottom", runes=True)
    for s in (-1, 1):
        o.add("body", (-1.6, 0, -0.35, 3.2, 9.4, 0.7), "cloth", (s * 3.3, 11.0, -2.9), (0, 0, -0.05 * s), slot="l", anim="f", bands="bottom"); o.add("body", (-0.4, 0, -2.9, 0.8, 9.8, 5.8), "cloth", (s * 5.0, 11.0, 0), (0, 0, -0.07 * s), slot="l", bands="bottom")
        cp = o.add("body", (-2.8, 0, 0, 5.6, 20.5, 0.7), "cloth", (s * 2.8, 0.8, 3.3), (0, 0, -0.07 * s), anim="c", bands="bottom"); o.add("body", (-2.9, 0, -0.1, 5.8, 1.3, 0.9), "trim", parent=cp)
        for k in range(3): o.add("body", (-0.6 + 0.1 * k, 0, -0.1, 1.2 - 0.2 * k, 1.2 - 0.2 * k, 0.9), "glow" if k % 2 else "gem", (s * (-1.6 + 1.5 * k), 21.2 + 1.2 * k, 0), (0, 0, 0.3 * k), parent=cp)
        if s < 0:
            for k in range(14): a = 2 * math.pi * k / 14; o.add("body", (-0.55, -0.3, 0, 1.1, 0.6, 0.4), "gold", (math.cos(a) * 2.2, 9.0 + math.sin(a) * 2.2, 0.7), (0, 0, a + math.pi / 2), parent=cp)
            o.add("body", (-0.22, -1.7, 0, 0.45, 1.9, 0.4), "glow", (0, 9.0, 0.75), (0, 0, -0.5), parent=cp); o.add("body", (-0.22, -1.1, 0, 0.45, 1.3, 0.4), "cloth2", (0, 9.0, 0.75), (0, 0, 1.1), parent=cp)
        else:
            for k, (x, a, l) in enumerate(((-0.8, 0.5, 4.4), (0.6, -0.55, 3.8), (-0.4, 0.45, 3.6), (0.4, -0.4, 3.0))): o.add("body", (-0.22, 0, 0, 0.45, l, 0.4), "glow", (x, 3.6 + 3.1 * k, 0.7), (0, 0, a), parent=cp)
    ring(o, "body", 12, 9.6, (0, 5.5, 7.8), (0.7, 2.0, 0.5), "glow", "c", "r")
    for bone in ("right_leg", "left_leg"):
        o.add(bone, (-2.7, 0.2, -2.7, 5.4, 6.0, 5.4), "dark", slot="l"); o.add(bone, (-1.6, 3.6, -3.2, 3.2, 2.8, 0.9), "gold", slot="l", stitch=True); o.add(bone, (-0.7, -0.7, -0.4, 1.4, 1.4, 0.8), "glow", (0, 5.0, -3.4), (0, 0, 0.785), slot="l")
        o.add(bone, (-2.9, 6.2, -2.9, 5.8, 5.2, 5.8), "cloth", slot="f", stitch=True); o.add(bone, (-3.1, 6.0, -3.1, 6.2, 0.9, 6.2), "trim", slot="f"); o.add(bone, (-0.9, 7.0, -3.4, 1.8, 4.0, 0.7), "cloth2", slot="f"); o.add(bone, (-3.0, 10.9, -3.6, 6.0, 1.1, 1.6), "gold", slot="f")
    outfits["aeonist"] = o
    return outfits

# ------------------------------------------------------------------ 텍스처 자리 배정
def uvsize(p):
    x, y, z, w, h, d = p.box
    return math.ceil(2 * (w + d) + 0.01) + 1, math.ceil(d + h + 0.01) + 1

def pack(o):
    items = sorted([p for p in o.parts if p.mat != "none"], key=lambda p: -uvsize(p)[1])
    x = y = rowh = 0
    for p in items:
        w, h = uvsize(p)
        if x + w > ATLAS: x, y, rowh = 0, y + rowh, 0
        p.uv = (x, y); x += w; rowh = max(rowh, h)
    if y + rowh > ATLAS: raise SystemExit(f"{o.cls}: 텍스처 자리 부족 ({y + rowh})")

# ------------------------------------------------------------------ 칠하기
def faces(p):
    """면 목록: (이름, u, v, w, h) — 모형 단위"""
    x, y, z, w, h, d = p.box
    u, v = p.uv
    return [("top", u + d, v, w, d), ("bottom", u + d + w, v, w, d),
            ("side", u, v + d, d, h), ("front", u + d, v + d, w, h),
            ("side", u + d + w, v + d, d, h), ("back", u + 2 * d + w, v + d, w, h)]

def paint_face(px, gp, P, p, fname, u, v, w, h, rnd):
    X0, Y0 = int(round(u * S)), int(round(v * S)); W, H = max(1, int(round(w * S))), max(1, int(round(h * S)))
    mat = p.mat; dec = p.deco
    base = P.get(mat, P["cloth"]) if mat not in ("gold",) else P["gold"]
    glowing = mat in ("glow", "gem")
    for j in range(H):
        for i in range(W):
            X, Y = X0 + i, Y0 + j
            if X >= ATLAS * S or Y >= ATLAS * S: continue
            ty = j / max(1, H - 1)
            # 1) 재질 무늬
            if mat in ("cloth", "cloth2", "dark"):
                c = mul(base, 1.10 - 0.28 * ty if fname not in ("top", "bottom") else 1.0)
                if dec.get("folds", True) and fname in ("front", "back", "side") and W >= 6:
                    f = math.sin((i + 0.5) / W * math.pi * max(1, W // 6) * 2)
                    c = mul(c, 1 + 0.07 * f)
                c = mul(c, 1 + rnd.uniform(-0.035, 0.035))
                if (i + j) % 2 == 0: c = mul(c, 0.985)            # 직조
            elif mat in ("trim", "gold"):
                g = base
                c = mul(g, 1.18 - 0.4 * ty) if H > 2 else g
                if ((i // 2) + (j // 2)) % 3 == 0 and W > 3 and H > 3: c = mul(c, 0.78)   # 새김 무늬
                if i == 1 or j == 1: c = mix(c, (255, 250, 220), 0.35)
            elif mat == "metal":
                c = mul(base, 1.15 - 0.35 * ty)
                if j % 3 == 0: c = mul(c, 1.06)
                if W > 5 and H > 5 and (i in (1, W - 2)) and (j in (1, H - 2)): c = mix(c, (255, 255, 255), 0.5)   # 리벳
            elif mat == "leather":
                c = mul(base, 1.12 - 0.3 * ty)
                c = mul(c, 1 + rnd.uniform(-0.08, 0.08))
                if dec.get("stitch") and W > 5 and H > 5 and (i == 2 or i == W - 3 or j == 2 or j == H - 3) and (i + j) % 3 != 0:
                    c = mix(c, (220, 196, 150), 0.55)
            elif mat == "fur":
                streak = rnd.random()
                c = mul(base, 0.75 + 0.45 * (1 - ty) * (0.6 + 0.4 * streak))
                if (i * 7 + j * 3) % 5 == 0: c = mul(c, 0.8)
                if j > H * 0.7 and rnd.random() < 0.3: c = mix(c, (240, 232, 220), 0.35)
            elif mat == "feather":
                cxm = abs(i - W / 2) / max(1, W / 2)
                c = mul(base, 1.08 - 0.25 * ty - 0.15 * cxm)
                if abs(i - W // 2) < 1 and fname in ("front", "back"): c = mix(c, (255, 255, 240), 0.5)    # 깃대
                elif (i + j) % 3 == 0: c = mul(c, 0.88)                                                     # 깃가지
                if ty > 0.82: c = mix(c, P["glow"] if p.bone == "head" else mix(base, (255, 255, 255), 0.5), 0.45)
            elif mat == "bone":
                c = mul(base, 1.05 - 0.25 * ty)
                if rnd.random() < 0.05: c = mul(c, 0.75)
            elif mat == "glow":
                cx, cy = abs(i - (W - 1) / 2) / max(1, W / 2), abs(j - (H - 1) / 2) / max(1, H / 2)
                c = mix(base, (255, 255, 255), max(0, 0.7 - max(cx, cy)))
            elif mat == "gem":
                c = mul(base, 1.25 if (i < W / 2) == (j < H / 2) else 0.8)
                c = mix(c, (255, 255, 255), 0.3 if i == 1 and j == 1 else 0)
            else:
                c = base
            # 2) 천 띠 장식 (아래 끝단 / 가장자리 / 가운데 줄 / 룬 / 십자 / 문장)
            if mat in ("cloth", "cloth2", "dark", "fur") and fname in ("front", "back", "side"):
                band = dec.get("bands")
                bh = 2 * S
                if band in ("bottom", "edge") and j >= H - bh:
                    c = mul(P["trim"], 1.1 if (i // 2) % 2 == 0 else 0.85)
                    if j == H - bh: c = mul(P["trim"], 0.6)
                if band == "edge" and fname != "side" and (i < S or i >= W - S):
                    c = mul(P["trim"], 1.0)
                if dec.get("stripe") and fname == "front" and abs(i - W // 2) <= S // 2 + 0:
                    c = P["trim"]
                emb = None
                if dec.get("runes") and fname == "back" and 4 * S < j < H - 4 * S:
                    if rune(i, j, W): emb = P["glow"]
                if dec.get("cross") and fname in ("front", "back"):
                    cxp, cyp = W // 2, int(H * 0.38)
                    if (abs(i - cxp) <= S // 2 + 1 and abs(j - cyp) <= 3 * S) or (abs(j - cyp + S) <= S // 2 and abs(i - cxp) <= 2 * S): emb = P["glow"]
                if dec.get("crest") and fname in ("front", "back"):
                    cxp, cyp = W // 2, int(H * 0.3)
                    dx, dy = abs(i - cxp), j - cyp
                    if 0 <= dy < 6 * S and dx <= (3 * S if dy < 3 * S else max(0, 3 * S - (dy - 3 * S))):   # 방패
                        c = P["trim"] if dx > 3 * S - 2 or dy < 2 else P["cloth2"]
                        if dx <= 1 or abs(dy - 2 * S) <= 1: emb = P["glow"]
                if emb is not None:
                    c = emb; gp[X, Y] = emb + (255,)
            # 3) 면 음영 + 테두리
            if fname == "top": c = mul(c, 1.12)
            elif fname == "bottom": c = mul(c, 0.7)
            elif fname == "side": c = mul(c, 0.9)
            edge = i == 0 or j == 0 or i == W - 1 or j == H - 1
            if edge and not glowing and W > 2 and H > 2:
                c = mul(c, 0.62) if (j == H - 1 or i == W - 1) else mix(c, (255, 255, 255), 0.12)
            px[X, Y] = c + (255,)
            if glowing: gp[X, Y] = c + (255,)
            elif mat == "trim" and P["trim"] == GOLD and (i + j) % 7 == 0: gp[X, Y] = mix(c, (255, 240, 180), 0.3) + (110,)

RUNE = ["0110", "1001", "1111", "1001", "0110", "0000", "1110", "0100", "0100", "0111", "0000", "1011", "1010", "1110", "0010"]
def rune(i, j, W):
    gx, gy = (i // S) % 6, (j // S) % 17
    if gx >= 4 or gy >= len(RUNE): return False
    return RUNE[gy][gx] == "1" and (i // S) // 6 < 2

def textures(o, P):
    px_img = Image.new("RGBA", (ATLAS * S, ATLAS * S), (0, 0, 0, 0)); gl = Image.new("RGBA", (ATLAS * S, ATLAS * S), (0, 0, 0, 0))
    px, gp = px_img.load(), gl.load()
    rnd = random.Random(1234)
    for p in o.parts:
        if p.mat == "none": continue
        for fname, u, v, w, h in faces(p):
            if w <= 0 or h <= 0: continue
            paint_face(px, gp, P, p, fname, u, v, w, h, rnd)
    return px_img, gl

# ------------------------------------------------------------------ 평면 갑옷 (HD 2배, 64x32 배치)
def flat(cls, el):
    P = palette(cls, el)
    a = Image.new("RGBA", (64 * S, 32 * S), (0, 0, 0, 0)); b = Image.new("RGBA", (64 * S, 32 * S), (0, 0, 0, 0))
    pa, pb = a.load(), b.load()
    rnd = random.Random(99)
    def box(px, u, v, w, h, d, mat, deco=None, only=None):
        p = Part("x", (0, 0, 0, w, h, d), mat, deco=deco or {}); p.uv = (u, v)
        for fname, fu, fv, fw, fh in faces(p):
            if only and fname not in only: continue
            paint_face(px, DummyGlow(), P, p, fname, fu, fv, fw, fh, rnd)
    hooded = cls in ("assassin", "reaper", "ranger")
    # 머리
    if hooded:
        box(pa, 0, 0, 8, 8, 8, "cloth", {"bands": "none"})
        for y in range(8 * S, 16 * S):            # 얼굴 앞면 비움 (두건 모형이 테를 둘러줌)
            for x in range(8 * S, 16 * S): pa[x, y] = (0, 0, 0, 0)
        if cls == "reaper":
            for y in range(8 * S, 16 * S):
                for x in range(8 * S, 16 * S): pa[x, y] = (10, 8, 12, 255)
    else:
        box(pa, 0, 0, 8, 8, 8, "cloth2" if cls == "support" else "dark", {"bands": "none"})
        for y in range(0, 16 * S):              # 머리띠만 남김
            for x in range(0, 32 * S):
                if not (9 * S <= y < 11 * S and y >= 8 * S): pa[x, y] = (0, 0, 0, 0)
    # 몸통·팔
    box(pa, 16, 16, 8, 12, 4, "cloth", {"stripe": cls in ("mage", "support"), "bands": "none"})
    box(pa, 40, 16, 4, 12, 4, "cloth", {"bands": "bottom"})
    if cls == "brawler":                       # 맨팔: 어깨 쪽만 천
        for y in range(23 * S, 32 * S):
            for x in range(40 * S, 56 * S): pa[x, y] = (0, 0, 0, 0)
    # 신발
    box(pa, 0, 16, 4, 12, 4, "leather" if cls in ("ranger", "assassin") else "dark", {"stitch": True})
    for y in range(20 * S, 28 * S):
        for x in range(0, 16 * S): pa[x, y] = (0, 0, 0, 0)
    for y in range(16 * S, 20 * S):
        for x in range(4 * S, 8 * S): pa[x, y] = (0, 0, 0, 0)
    # 하의
    box(pb, 16, 16, 8, 12, 4, "cloth", {"bands": "none"})
    for y in range(16 * S, 27 * S):
        for x in range(16 * S, 40 * S): pb[x, y] = (0, 0, 0, 0) if y < 26 * S else pb[x, y]
    box(pb, 0, 16, 4, 12, 4, "cloth" if cls in ("mage", "support", "reaper") else "cloth2", {"bands": "bottom" if cls in ("mage", "support", "reaper") else "none"})
    return a, b

class DummyGlow:
    def __setitem__(self, k, v): pass

# ------------------------------------------------------------------ 자바 코드
def jf(v): return f"{v:.3f}F".replace(".000F", "F")

def java(outfits):
    L = []
    L.append("// 자동 생성 파일 (tools/armor/class3d.py) - 모양을 바꾸려면 생성기를 수정하세요.")
    L.append("package com.elementalweapons.client.armor;\n")
    L.append("import java.util.ArrayList;\nimport java.util.List;\n")
    L.append("import net.minecraft.client.model.geom.PartPose;\nimport net.minecraft.client.model.geom.builders.CubeListBuilder;\nimport net.minecraft.client.model.geom.builders.LayerDefinition;\nimport net.minecraft.client.model.geom.builders.MeshDefinition;\nimport net.minecraft.client.model.geom.builders.PartDefinition;\n")
    L.append("/** 직업별 입체 복장 (직업마다 따로 된 모형·텍스처). 부위 이름: 착용칸|움직임|번호 */")
    L.append("public final class ClassArmorMesh {\n\tprivate ClassArmorMesh() {}\n")
    L.append("\tpublic static final String[] CLASSES = {" + ", ".join(f'"{c}"' for c in outfits) + "};")
    L.append("\t/** 직업별 부위 목록: {뼈 이름, 부위 이름} */")
    L.append("\tpublic static final List<List<String[]>> PARTS = new ArrayList<>();")
    L.append("\tstatic { for (int i = 0; i < CLASSES.length; i++) PARTS.add(new ArrayList<>()); }\n")
    L.append("\tprivate static PartDefinition[] bones(MeshDefinition mesh) {\n\t\tPartDefinition r = mesh.getRoot();\n\t\tPartDefinition head = r.addOrReplaceChild(\"head\", CubeListBuilder.create(), PartPose.ZERO);\n\t\thead.addOrReplaceChild(\"hat\", CubeListBuilder.create(), PartPose.ZERO);\n\t\treturn new PartDefinition[]{head,\n\t\t\tr.addOrReplaceChild(\"body\", CubeListBuilder.create(), PartPose.ZERO),\n\t\t\tr.addOrReplaceChild(\"right_arm\", CubeListBuilder.create(), PartPose.offset(-5F, 2F, 0F)),\n\t\t\tr.addOrReplaceChild(\"left_arm\", CubeListBuilder.create(), PartPose.offset(5F, 2F, 0F)),\n\t\t\tr.addOrReplaceChild(\"right_leg\", CubeListBuilder.create(), PartPose.offset(-1.9F, 12F, 0F)),\n\t\t\tr.addOrReplaceChild(\"left_leg\", CubeListBuilder.create(), PartPose.offset(1.9F, 12F, 0F))};\n\t}\n")
    BI = {"head": 0, "body": 1, "right_arm": 2, "left_arm": 3, "right_leg": 4, "left_leg": 5}
    L.append("\tpublic static LayerDefinition create(int idx) {\n\t\tMeshDefinition mesh = new MeshDefinition();\n\t\tPartDefinition[] b = bones(mesh);\n\t\tList<String[]> out = PARTS.get(idx);\n\t\tout.clear();\n\t\tswitch (idx) {")
    for ci, (cls, o) in enumerate(outfits.items()):
        L.append(f"\t\t\tcase {ci} -> {cls}(b, out);")
    L.append("\t\t}\n\t\treturn LayerDefinition.create(mesh, " + str(ATLAS) + ", " + str(ATLAS) + ");\n\t}\n")
    for cls, o in outfits.items():
        L.append(f"\tprivate static void {cls}(PartDefinition[] b, List<String[]> out) {{")
        # 이름 붙이기
        n = 0
        for p in o.parts:
            if p.parent is None:
                p.name = f"{p.slot}|{p.anim}|{n}"; n += 1
            else:
                p.name = f"c{n}"; n += 1
        var = {}
        for k, p in enumerate(o.parts):
            x, y, z, w, h, d = p.box
            cubes = "CubeListBuilder.create()" if p.mat == "none" else f"CubeListBuilder.create().texOffs({p.uv[0]}, {p.uv[1]}).addBox({jf(x)}, {jf(y)}, {jf(z)}, {jf(w)}, {jf(h)}, {jf(d)})"
            pose = f"PartPose.offsetAndRotation({', '.join(jf(t) for t in p.pivot)}, {', '.join(jf(t) for t in p.rot)})"
            parent = f"b[{BI[p.bone]}]" if p.parent is None else var[id(p.parent)]
            vn = f"p{k}"; var[id(p)] = vn
            L.append(f"\t\tPartDefinition {vn} = {parent}.addOrReplaceChild(\"{p.name}\", {cubes}, {pose});")
            if p.parent is None:
                L.append(f"\t\tout.add(new String[]{{\"{p.bone}\", \"{p.name}\"}});")
        L.append("\t}\n")
    L.append("}")
    open(JAVA, "w").write("\n".join(L) + "\n")

def main():
    outfits = build()
    for o in outfits.values(): pack(o)
    java(outfits)
    os.makedirs(f"{T}/armor_deco/class", exist_ok=True)
    for cls, o in outfits.items():
        for el in ELS:
            if cls in ("chronomancer", "dragonlord", "spatialist", "aeonist") and el not in ("light", "neutral"): continue   # 속성이 없는 직업
            if len(sys.argv) > 1 and cls != sys.argv[1]: continue
            P = palette(cls, el)
            img, gl = textures(o, P)
            img.save(f"{T}/armor_deco/class/{cls}_{el}.png", optimize=True); gl.save(f"{T}/armor_deco/class/{cls}_{el}_glow.png", optimize=True)
            if cls in CLOTH_CLASSES:
                a, b = flat(cls, el)
                a.save(f"{T}/equipment/humanoid/cls_{cls}_{el}.png", optimize=True); b.save(f"{T}/equipment/humanoid_leggings/cls_{cls}_{el}.png", optimize=True)
            for tier in ("aether", "orichalcum"):
                tex = f"cls_{cls}_{el}" if cls in CLOTH_CLASSES else (tier if el == "neutral" else f"{tier}_{el}")
                json.dump({"layers": {"humanoid": [{"texture": f"elementalweapons:{tex}"}], "humanoid_leggings": [{"texture": f"elementalweapons:{tex}"}]}},
                          open(f"{ASSETS}/equipment/{tier}_{cls}_{el}.json", "w"), indent="\t")
    print("ok", {c: len(o.parts) for c, o in outfits.items()})

if __name__ == "__main__":
    main()
