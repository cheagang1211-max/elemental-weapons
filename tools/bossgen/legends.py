"""전설의 보스 5종: 용(발카르·오사리온) · 공간(뫼비우스·펜로즈) · 시공(아이테르나)
   python legends.py <root> [미리보기.png]"""
import math, sys
import chronos
from chronos import *
from bosses3 import *
from bosses3 import rounded, shard, stack, dragon_head

chronos.BOSS.clear(); chronos.MOB.clear(); BOSS = chronos.BOSS
def boss(fn): BOSS[fn.__name__] = fn; return fn
S2 = (-1, 1)


def horn3(s, x, y, z, dx, dy, dz, n, w, mat, tip=None):
    """작은 상자를 이어 만든 굽은 뿔"""
    out = []
    for i in range(n):
        u = i / max(1, n - 1); q = w * (1 - u * .7)
        out.append(C(s * (x + dx * i + .25 * i * i * (1 if dx > 0 else 0) * .2), y + dy * i - .12 * i * i, z + dz * i, q, abs(dy) + 1.2, max(q, abs(dz) + 1), tip if tip and i == n - 1 else mat))
    return out


def sq_ring(r, t, d, mat, corner=None, z=0):
    """네모 고리"""
    out = [C(0, -r, z, 2 * r + t, t, d, mat), C(0, r, z, 2 * r + t, t, d, mat), C(-r, 0, z, t, 2 * r - t, d, mat), C(r, 0, z, t, 2 * r - t, d, mat)]
    if corner: out += [C(a * r, b * r, z, t + 1.4, t + 1.4, d + 1, corner) for a in S2 for b in S2]
    return out


@boss
def valkar():
    """적룡기사 발카르: 용의 갑주를 통째로 두른 거구의 기사. 용머리 방패, 불붙은 용창, 등의 날개와 꼬리"""
    m = {"scale": M(0x7A1420, "scale", accent=0x3E0A14), "plate": M(0x2A1A22, "plate", trim=0xD8963C), "gold": M(0xD89A40, "metal"), "dark": M(0x160E14, "metal"), "horn": M(0xEAD8B0, "bone"), "web": M(0x6A1018, "veins", glow=0xFF7A2A),
         "fire": M(0xFFA238, glow_all=True), "hot": M(0xFFE29A, glow_all=True), "gem": M(0xFF4A28, "gem", glow=0xFFB060), "cloth": M(0x8A1A20, "robe", trim=0xD8963C, glow=0xFF9A40), "blade": M(0xE8D0B8, "crystal", glow=0xFF9A50), "teeth": M(0xF4E8CC, "plain")}
    m["face"] = FACE3(m["plate"], 0xFFB040, kind="visor", eye_y=0.5)
    snout = [C(0, -7.4, -6.4, 7, 3, 5, "scale"), C(0, -7, -9.4, 5, 2.4, 3, "scale"), C(0, -8.8, -8.6, 1.6, 2, 2, "horn"), *[C(s * 2, -5.4, -9.6 + i * 2, .9, 1.8, .9, "teeth") for s in S2 for i in range(3)], *[C(s * 3.3, -8.6, -6, 1, 1.4, 2, "fire") for s in S2]]
    horns = [b for s in S2 for b in horn3(s, 4.6, -9, 1.5, 1.5, -1.6, 1.7, 6, 3, "horn")] + [b for s in S2 for b in horn3(s, 5, -5, 2, 1.2, .1, 1.6, 4, 2, "horn")]
    head = P("head", (0, -33, -2), (0, 0, 0), rounded(0, -5, 0, 10, 10, 10, "plate", 1.5) + [C(0, -3.6, -5.2, 8, 6, 1, "plate", {"front": m["face"]}), C(0, 0.4, 0, 9, 1.6, 9, "gold"), C(0, -10.4, 1, 3, 2, 10, "scale"), *[C(0, -12 + i * .5, -2 + i * 3, 1.2, 3.4 - i * .5, 2, "fire") for i in range(4)]] + snout + horns,
             [chain("swayH", 4, (0, -9, 5), 4.6, 3, 1, "fire", h0=4, h1=1.5, rot=(R(-20), 0, 0))])
    lance = [C(0, 11, -1, 2.4, 46, 2.4, "dark"), C(0, -8, -1, 1.8, 10, 1.8, "gold"), C(0, -14, -1, 3, 3, 3, "gem"), C(0, 31, -1, 7, 3, 7, "gold"), C(0, 33, -1, 4.6, 3, 4.6, "scale")]
    lance += [C(0, 37.5 + i * 4.6, -1, 5.4 - i * 1.1, 5, 2, "blade") for i in range(5)] + [C(0, 44, -1, 1.2, 20, 2.8, "fire"), C(0, 59, -1, 1, 4, 1.2, "hot")] + [C(s * (4 + i * 1.3), 34 - i * 2.2, -1, 2, 3.4, 2, "horn") for s in S2 for i in range(3)]
    def pauld(s): return rounded(s * 1.5, -1.6, 0, 13, 8, 13, "plate", 1.5) + [C(s * 1.5, 2.8, 0, 13.6, 1.6, 13.6, "gold"), C(s * 2, -6.4, 0, 8, 2, 9, "scale")] + [C(s * (3 + i * 1.8), -8 - i * 1.8, -3 + i * .4, 2.4 - i * .5, 3, 2.4 - i * .5, "horn") for i in range(4)] + [C(s * (3 + i * 1.5), -7.6 - i * 1.4, 3, 2 - i * .4, 2.6, 2 - i * .4, "horn") for i in range(3)]
    ra = arm("right", (-14, -28, 0), (6.4, 12), (6.4, 11), "scale", None, extra_upper=pauld(-1), extra_fore=lance + [C(0, 3.5, 0, 8.6, 6, 8.6, "plate"), C(0, 7, 0, 9, 1.2, 9, "gold"), C(-5, 3, 0, 1.6, 6, 2, "horn")])
    sh = [C(6, 5, -1, 2.4, 22, 17, "plate"), C(6.4, 5, -1, 2, 25, 12, "scale"), C(7.4, -8, -1, 2, 2, 15, "gold"), C(7.4, 17.4, -1, 2, 2, 10, "gold"), C(8, 2, -1, 3.4, 9, 9, "scale"), C(10, 4, -1, 3, 6, 6.4, "scale"), C(10, 8, -1, 2.4, 2, 5.4, "fire"), C(9.4, 10.6, -1, 3, 2.4, 6, "scale")]
    sh += [C(9.8, 0, -1 + s * 3.4, 1.4, 1.6, 2, "hot") for s in S2] + [C(11, 6.8, -1 + s * 2, 1, 2, 1, "teeth") for s in S2] + [C(9 + i * .5, -3.6 - i * 1.8, -1 + s * (4 + i * 1.3), 1.8, 2.6, 1.8, "horn") for s in S2 for i in range(4)]
    la = arm("left", (14, -28, 0), (6.4, 12), (6.4, 11), "scale", None, extra_upper=pauld(1), extra_fore=sh + [C(0, 3.5, 0, 8.6, 6, 8.6, "plate"), C(0, 7, 0, 9, 1.2, 9, "gold")])
    torso = rounded(0, -18, 0, 22, 18, 13, "plate", 2) + [C(0, -24, -6.4, 17, 6, 2, "scale"), C(0, -18, -7, 10, 8, 1.6, "scale"), C(0, -18.6, -8, 5, 5, 1.4, "gem"), C(0, -28.6, 0, 24, 3, 13, "gold"), C(0, -31, 0, 12, 2.4, 9, "scale"), C(0, -7.4, 0, 16, 5, 11, "scale"), C(0, -4, 0, 19, 2.6, 13, "gold"), C(0, -4, -6.9, 5, 4.4, 1.6, "gem"), C(0, 0, 0, 16, 6, 10.4, "plate")]
    torso += [C(s * (4 + i * 2), -21 + i * 3, -7.4, 5, 1.2, 1, "gold") for s in S2 for i in range(3)] + [C(0, -27 + i * 5, 7.4, 2, 4, 3.4 - i * .4, "horn") for i in range(4)]
    wr = wing("right", (-5, -26, 7), "horn", "web", span=52, depth=27, fingers=4, mat_claw="horn", rot=(R(-58), R(14), R(20)))
    wl = wing("left", (5, -26, 7), "horn", "web", span=52, depth=27, fingers=4, mat_claw="horn", rot=(R(-58), R(-14), R(-20)))
    tail = chain("tail", 7, (0, -2, 6), 6, 6.4, 2, "scale", axis="z", decor=lambda i, w, h, L: [C(0, -h / 2 - 1, L / 2, 1.4, 2.4, 2.4, "horn")] + ([C(s * 2.4, 0, L, 4, 1.2, 4, "horn") for s in S2] + [C(0, 0, L + 3, 2, 1.4, 5, "fire")] if i == 6 else [])); tail.rot = (R(-34), 0, 0)
    skirt = [P(f"tass{i}", (x, 1, z), (rx, 0, rz), [C(0, 6, 0, w, 12, d, mt), C(0, 12, 0, w + .6, 1.4, d + .6, "gold")], field=False) for i, (x, z, rx, rz, w, d, mt) in enumerate(((0, -6, R(-7), 0, 8, 1, "cloth"), (0, 6, R(9), 0, 13, 1, "cloth"), (-9, 0, 0, R(11), 2, 9, "scale"), (9, 0, 0, R(-11), 2, 9, "scale")))]
    body = P("body", (0, -2, 0), (0, 0, 0), torso, [head, ra, la, wr, wl, tail] + skirt)
    def sl(name, x):
        l = leg(name, (x, 0, 0), (7.6, 12), (7.4, 12), "scale", None, None); l.boxes += [C(0, 5, -1, 8.6, 8, 8, "plate")]
        l.children[0].boxes += [C(0, 0, -4, 5, 5, 2.6, "gold"), C(0, -2.6, -5.4, 2, 4, 2, "horn"), C(0, 5, -.6, 8.6, 8, 8.4, "plate"), C(0, 10.2, -1.4, 9, 3.6, 12, "scale"), *[C(k * 2.8, 11, -8, 1.8, 2, 3, "horn") for k in (-1, 0, 1)]]
        return l
    return [body, sl("right_leg", -5.6), sl("left_leg", 5.6)], m


@boss
def ossarion():
    """뼈의 용왕 오사리온: 죽어서도 왕좌를 지키는 해골 용. 텅 빈 갈비뼈 속의 영혼불, 뿔의 왕관, 찢긴 날개"""
    m = {"bone": M(0xE2D6BC, "bone"), "old": M(0xA8946E, "bone"), "dark": M(0x3A2E34, "bone"), "horn": M(0x4A3438, "bone"), "web": M(0x1E3A40, "veins", glow=0x58FFD8), "soul": M(0x58FFD8, glow_all=True), "hot": M(0xDCFFF4, glow_all=True), "gold": M(0xC89A48, "metal"), "gem": M(0x40E8C0, "gem", glow=0xB0FFEC), "rag": M(0x342A4A, "robe", trim=0xC89A48, glow=0x58FFD8)}
    def vert(w, h, L, sg, k): return [C(0, -h / 2 - 2, sg * L / 2, 1.8, 4.4 * k, 2.6, "old"), C(0, -h / 2 - 4.6 * k, sg * L / 2 + 1, 1.2, 2.4, 1.8, "horn"), *[C(s * (w / 2 + .8), 0, sg * L / 2, 2.4, 1.6, 2, "old") for s in S2]]
    jaw = P("jaw", (0, 3, -3), (R(14), 0, 0), [C(s * 3.4, .6, -6, 1.8, 2, 14, "bone") for s in S2] + [C(0, .8, -12.4, 6, 2, 3, "bone"), C(0, 2.6, -12, 2, 3, 2, "horn")] + [C(s * 3.4, -1.2, -12.6 + i * 2.4, 1, 2.6 if i % 2 == 0 else 1.8, 1, "bone") for s in S2 for i in range(5)])
    head = P("head", (0, 0, -6), (0, 0, 0), rounded(0, -2, -2, 12, 8, 10, "bone", 1.5) + [C(0, -1.4, -9, 8.4, 5.4, 7, "bone"), C(0, -1, -14, 6.6, 4, 5, "bone"), C(0, -3.6, -11, 3, 1.6, 9, "old"), *[C(s * 4.6, -2.4, -6.4, 2.6, 3, 3.6, "dark") for s in S2], *[C(s * 5, -2.4, -6.6, 2.4, 1.8, 2, "soul") for s in S2], *[C(s * 1.8, -2.2, -16.6, 1.2, 1.4, 1, "dark") for s in S2],
             *[C(s * 3, 1.8, -15.6 + i * 2.2, 1.1, 3.4 if i == 0 else 2.2, 1.1, "bone") for s in S2 for i in range(5)], C(0, -6.6, 0, 11, 1.8, 7, "gold"), C(0, -7, -3.8, 2.6, 3, 1, "gem"), *[C(s * 5.8, .6, 1, 1.4, 4, 4, "old") for s in S2]]
             + [b for s in S2 for b in horn3(s, 4.6, -7, 2, 1.1, -1.9, 2.4, 8, 3.4, "horn", "soul")] + [b for s in S2 for b in horn3(s, 2, -8, 0, .5, -2.4, .9, 5, 2.4, "horn", "soul")] + [b for s in S2 for b in horn3(s, 6.4, -1, 3, 1.5, .6, 1.9, 5, 2.2, "old")], [jaw])
    neck = chain("neck", 4, (0, -5, -13), 6, 5.4, 4.4, "bone", axis="z", direction=-1, decor=lambda i, w, h, L: vert(w, h, L, -1, 1) + [C(0, 0, -L, w - 1, h - 1, 1.4, "soul")])
    n = neck
    while n.children: n = n.children[0]
    n.children.append(head); neck.rot = (R(-24), 0, 0)
    tail = chain("tail", 8, (0, -4, 13), 6.4, 5.4, 1.8, "bone", axis="z", decor=lambda i, w, h, L: vert(w, h, L, 1, 1 - i * .09) + ([C(0, 0, L + 3, 1.6, 7, 8, "old"), C(0, 0, L + 5, 7, 1.6, 8, "old"), C(0, 0, L + 9, 2, 2, 4, "soul")] if i == 7 else [])); tail.rot = (R(-6), 0, 0)
    ribs = []
    for i in range(6):
        z = -10 + i * 3.6; w = 8.6 - abs(i - 1.6) * .9
        for s in S2: ribs += [C(s * w * .55, -5, z, w * .9, 1.6, 1.6, "bone"), C(s * w, -1.4, z, 1.6, 6.4, 1.6, "bone"), C(s * (w - .5), 3.4, z - .6, 1.6, 4, 1.6, "old"), C(s * (w - 2.6), 6, z - 1, 3.6, 1.4, 1.4, "old")]
    body_b = [C(0, -6, 0, 5, 5, 27, "bone"), C(0, 6.4, -6, 4, 1.6, 12, "old"), *[C(0, -10 - 1.6 * math.sin(i / 7 * 3.14), -11 + i * 3.4, 1.6, 6, 2.2, "old") for i in range(8)], *[C(0, -14 - 2 * math.sin(i / 7 * 3.14), -10 + i * 3.4, 1.2, 3, 1.6, "horn") for i in range(8)], *rounded(0, -3, 11, 13, 6, 6, "bone", 1), *rounded(0, -5, -11, 15, 6, 5, "bone", 1)]
    fire = P("pulse_soul", (0, -.6, -3), (0, 0, 0), [C(0, 0, 0, 6, 6, 10, "soul"), C(0, 0, 0, 4, 7.4, 7, "soul"), C(0, 0, 0, 3, 3, 11, "hot")], field=False)
    def bw(side, s): return wing(side, (s * 6, -8, -8), "bone", "web", span=62, depth=27, fingers=4, mat_claw="horn", rot=(0, R(-s * 10), R(-s * 24)))
    rag = [P(f"sway{c}1", (x, -6, z), (0, 0, 0), [C(0, 6, 0, 1, 12, 6, "rag")], [P(f"sway{c}2", (0, 12, 0), (0, 0, 0), [C(0, 4, 0, 1, 8, 4, "rag")], field=False)], field=False) for c, x, z in (("A", -8.4, 9), ("B", 8.4, 9))]
    chains_ = [C(0, -8.6, z, 12, 1.2, 1.6, "gold") for z in (-6, 4)]
    body = P("body", (0, 6, 0), (0, 0, 0), body_b + ribs + chains_, [neck, tail, bw("right", -1), bw("left", 1), fire] + rag)
    def lg(name, x, z, kn=None):
        l = leg(name, (x, 9, z), (4, 8), (3.4, 7), "bone", "bone", "horn", **({"knee_name": kn} if kn else {})); l.boxes += [C(0, 0, 0, 5.4, 4, 5.4, "old"), C(0, 7.6, -1, 4.6, 3, 4.6, "old"), C(0, 4, 0, 1.4, 6, 4.6, "soul")]
        return l
    return [body, lg("right_leg", -7, 10), lg("left_leg", 7, 10), lg("front_right_leg", -7.4, -9, "front_right_leg2"), lg("front_left_leg", 7.4, -9, "front_left_leg2")], m


def strip_ring(name, R0, n, w, t, mats, pivot, rot=(0, 0, 0), half=1):
    """뫼비우스의 띠: 한 바퀴 도는 동안 반 바퀴 비틀리는 띠"""
    kids = []
    for i in range(n):
        a = i * 2 * math.pi / n
        kids.append(P(f"{name}s{i}", (math.cos(a) * R0, math.sin(a) * R0, 0), (0, 0, a), [], [P(f"{name}t{i}", (0, 0, 0), (0, a * half / 2, 0), [C(0, 0, 0, t, 2 * math.pi * R0 / n + .8, w, mats[0]), C(0, 0, w / 2, t + .6, 2 * math.pi * R0 / n + .6, 1, mats[1]), C(0, 0, -w / 2, t + .6, 2 * math.pi * R0 / n + .6, 1, mats[1])], field=False)], field=False))
    return P(name, pivot, rot, [], kids, field=False)


@boss
def mobius():
    """뒤틀린 사도 뫼비우스: 안과 밖이 이어진 띠를 두른 얼굴 없는 사제. 몸에서 떨어져 떠다니는 손, 뒤집힌 로브"""
    m = {"robe": M(0x1C1638, "robe", trim=0xC0A0FF, glow=0xA070FF), "robe2": M(0x3A2A6A, "cloth", trim=0xE8D8FF), "white": M(0xE8E4F6, "plain"), "silver": M(0xB8B4D8, "metal"), "violet": M(0xA070FF, glow_all=True), "cyan": M(0x7AE8FF, glow_all=True), "void": M(0x07050F, "plain"), "gem": M(0x9A60FF, "gem", glow=0xE0C8FF), "band": M(0x5A48A8, "crystal", glow=0xC8B0FF), "gold": M(0xD8C080, "metal")}
    m["face"] = FACE3(m["white"], 0xB080FF, kind="mask", eye_y=0.42, mark_col=0x5A48A8)
    head = P("head", (0, -31, -1), (0, 0, 0), rounded(0, -5, 0, 9, 10.5, 9, "void", 1.5) + [C(-2.2, -5, -4.9, 4.4, 9.4, 1.2, "white", {"front": m["face"]}), C(2.8, -4, -5.4, 4.2, 9.4, 1.2, "white"), C(2.8, -4.4, -6.1, 1, 5, .8, "violet"), C(0, -6, 2, 12, 13, 8, "robe"), C(0, -13, 3, 9, 3, 7, "robe"), C(0, -15, 5, 5, 2.4, 5, "robe"), C(0, -11.6, -2, 11, 1.4, 3, "gold"), *[C(s * 6.4, -5, -2, 1, 11, 2, "gold") for s in S2]])
    hat = P("spin_crown", (0, -47, 2), (0, 0, 0), sq_ring(6, 1.4, 1.4, "silver", "violet") + [C(0, 0, 0, 3, 3, 3, "gem")], field=False)
    def hand_(s):
        pal = [C(0, 10, 0, 7, 7, 3, "white"), C(0, 7, 0, 6, 1.4, 4, "gold"), C(0, 10, -1.8, 3, 3, .8, "violet"), *[C((k - 1.5) * 1.9, 16 + (1 if k in (1, 2) else 0), 0, 1.5, 6.4, 1.8, "white") for k in range(4)], *[C((k - 1.5) * 1.9, 20 + (1 if k in (1, 2) else 0), -.5, 1.1, 3, 1.3, "silver") for k in range(4)], C(-s * 4.4, 11.4, 0, 1.6, 5, 2, "white")]
        return pal
    def rob(side, s):
        return arm(side, (s * 9, -27, 0), (6, 9), (1, 2), "robe", None, extra_upper=rounded(s * 1, -1, 0, 9, 7, 9, "robe2", 1) + [C(0, 8, 0, 8.4, 5, 8.4, "robe"), C(0, 10.8, 0, 9, 1.4, 9, "gold"), C(0, 11.4, 0, 6, 1, 6, "violet")], extra_fore=hand_(s))
    def orbhand(name, s): return P(name, (s * 23, -36, 3), (0, 0, s * .7), [C(b.x + b.w / 2, b.y + b.h / 2 - 13, b.z + b.d / 2, b.w, b.h, b.d, b.mat) for b in hand_(s)] + [C(0, 8, 0, 3, 3, 3, "gem")], field=False)
    torso = rounded(0, -18, 0, 14, 17, 9, "robe", 1.5) + [C(0, -26, 0, 18, 3, 10, "gold"), C(0, -24, -4.6, 11, 3, 1.4, "robe2"), C(0, -17, -5, 1.2, 15, 1, "violet"), C(0, -19, -5.4, 5, 5, 1.4, "gem"), C(0, -9, 0, 12, 2.4, 9, "gold")]
    skirt = stack(0, -8, 9, 0, 12, 20, 9, 15, "robe", 5) + [C(0, 9.4, 0, 20.6, 1.4, 15.6, "gold")]
    rags = [P(f"sway{c}1", (x, 9, z), (0, 0, 0), [C(0, 4, 0, 5, 8, 1.2, "robe2")], [P(f"sway{c}2", (0, 8, 0), (0, 0, 0), [C(0, 3.4, 0, 3.4, 7, 1, "robe")], [P(f"sway{c}3", (0, 6.6, 0), (0, 0, 0), [C(0, 2, 0, 1.8, 4, .9, "violet")], field=False)], field=False)], field=False) for c, x, z in (("A", -7, -6), ("B", 0, -7), ("C", 7, -6), ("D", -6, 6), ("E", 6, 6))]
    band = strip_ring("halo", 25, 36, 8, 1.2, ("band", "violet"), (0, -22, 9)); band.rot = (0, 0, 0)
    ring = P("ring", (0, -2, 0), (0, 0, 0), [], ring_of("mq", 9, 19, 2.6, "cyan", tilt=.3))
    capeP = cape((0, -26, 5), 5, 15, 8, "robe")
    body = P("body", (0, -2, 0), (0, 0, 0), torso + skirt, [head, hat, rob("right", -1), rob("left", 1), orbhand("bob_h1", -1), orbhand("bob_h2", 1), band, ring, capeP] + rags)
    return [body], m


@boss
def penrose():
    """무한 회랑 펜로즈: 끝없이 이어지는 문틀과 불가능한 삼각형으로 이루어진 공간 그 자체. 한가운데의 눈이 지켜봄"""
    m = {"stone": M(0x8A84A8, "stone"), "dark": M(0x2A2440, "stone"), "white": M(0xE6E2F4, "plain"), "gold": M(0xD0B070, "metal"), "violet": M(0xB080FF, glow_all=True), "cyan": M(0x80ECFF, glow_all=True), "void": M(0x06040E, "plain"), "gem": M(0x7A50E0, "gem", glow=0xD8C0FF), "glass": M(0x6A8AE0, "crystal", glow=0xC0D8FF), "step": M(0xB4AECC, "stone")}
    eye = rounded(0, 0, 0, 13, 13, 10, "white", 3) + [C(0, 0, -5.4, 9, 9, 1.4, "gem"), C(0, 0, -6.2, 5, 8, 1, "violet"), C(0, 0, -6.8, 2.4, 6.6, 1, "void"), C(-2.4, -2.6, -6.9, 1.4, 1.4, .8, "white"), C(0, -7, -2, 15, 2.4, 9, "dark"), C(0, 7, -2, 15, 2.4, 9, "dark"), C(0, -8.4, -2, 11, 1.4, 7, "gold"), C(0, 8.4, -2, 11, 1.4, 7, "gold")]
    head = P("head", (0, -20, -2), (0, 0, 0), eye)
    gates = [P("spin_g1", (0, -20, 3), (0, 0, 0), sq_ring(14, 3, 4, "stone", "gold") + sq_ring(14, 1, 4.8, "violet"), field=False),
             P("halo", (0, -20, 8), (0, 0, R(45)), sq_ring(20, 3, 3.4, "dark", "gem") + sq_ring(20, 1, 4.2, "cyan"), field=False)]
    # 펜로즈 삼각형 (등 뒤)
    tri = []
    for k in range(3):
        a = k * 2 * math.pi / 3; tri.append(P(f"tri{k}", (0, 0, 0), (0, 0, a), [C(0, 17, 0, 58, 4, 3, "white"), C(3, 21, .6, 68, 4, 3, "stone"), C(-2, 13.4, -.6, 45, 3.4, 3, "dark"), C(0, 19, -1.8, 58, .9, .8, "violet")], field=False))
    triP = P("triangle", (0, -24, 14), (0, 0, 0), [], tri, field=False)
    # 계단 팔: 아래로 이어지다 손 대신 문으로 끝남
    def stair(side, s):
        up = [C(s * (1 + i * 2.2), -3 + i * 2.6, 0, 6, 2.6, 8 - i * .3, "step") for i in range(5)] + [C(s * (1 + i * 2.2), -4.6 + i * 2.6, 0, 6, .9, 8.4 - i * .3, "gold") for i in range(5)] + rounded(0, -4, 0, 10, 8, 11, "dark", 1.5) + [C(s * 1, -4, -5.8, 4, 4, 1, "gem")]
        lo = [C(s * (-i * 1.8), 2 + i * 2.6, 0, 6, 2.6, 7, "step") for i in range(4)] + [C(s * (-i * 1.8), .6 + i * 2.6, 0, 6, .9, 7.4, "gold") for i in range(4)]
        door = P(f"door_{side}", (s * -6, 18, 0), (0, 0, 0), [C(0, 0, 0, 9, 14, 1.4, "void"), C(-5, 0, 0, 2.4, 16, 3.6, "stone"), C(5, 0, 0, 2.4, 16, 3.6, "stone"), C(0, -8, 0, 13, 2.6, 4, "stone"), C(0, 8, 0, 13, 2.4, 4, "stone"), C(0, 0, -.9, 5, 9, .8, "violet"), C(0, 0, -1.3, 2.4, 5, .8, "cyan"), C(0, -10, 0, 4, 2, 4, "gold")], field=False)
        return P(f"{side}_arm", (s * 17, -26, 0), (0, 0, 0), up, [P(f"{side}_arm2", (s * 10, 10, 0), (0, 0, 0), lo, [door])])
    core = [C(0, -4, 0, 9, 8, 8, "dark"), C(0, -8, 0, 12, 2, 10, "gold"), C(0, 0, 0, 7, 2, 7, "gold")]
    # 아래: 거꾸로 선 계단 탑이 가늘어짐
    low = [P("bob_t1", (0, 4, 0), (0, R(20), 0), [C(0, 0, 0, 12, 4, 12, "step"), C(0, -2.4, 0, 13, 1, 13, "gold"), C(0, 2.6, 0, 8, 1.4, 8, "violet")], field=False), P("bob_t2", (0, 11, 0), (0, R(50), 0), [C(0, 0, 0, 9, 4, 9, "stone"), C(0, -2.4, 0, 10, 1, 10, "gold"), C(0, 2.6, 0, 5, 1.4, 5, "cyan")], field=False), P("bob_t3", (0, 18, 0), (0, R(80), 0), [C(0, 0, 0, 5, 4, 5, "dark"), C(0, 3.6, 0, 2.4, 4, 2.4, "gem")], field=False)]
    ring = P("ring", (0, -6, 0), (0, 0, 0), [], [P(f"rb{i}", (math.cos(i * math.pi / 4) * 25, (i % 2) * 4 - 2, math.sin(i * math.pi / 4) * 25), (0, i * .8, .5), [C(0, 0, 0, 5, 5, 5, "stone" if i % 2 else "dark"), C(0, 0, 0, 5.6, 1, 5.6, "violet")], field=False) for i in range(8)])
    top = [P("spin_top", (0, -43, 0), (0, 0, 0), sq_ring(4.6, 1.6, 2, "gold", "gem"), field=False)]
    body = P("body", (0, 0, 0), (0, 0, 0), core, [head, triP, stair("right", -1), stair("left", 1), ring] + gates + low + top)
    return [body], m


@boss
def aeterna():
    """시공의 지배자 아이테르나: 오른쪽은 흐르는 시간(금), 왼쪽은 접히는 공간(보라). 시계와 초입방체의 두 후광, 여섯 장의 결정 날개"""
    m = {"ivory": M(0xF2ECE0, "plain"), "gold": M(0xE0B458, "metal"), "navy": M(0x1E2450, "plate", trim=0xE0B458), "violet": M(0x5A2E9A, "plate", trim=0xD8C0FF), "gownT": M(0xE9DDC0, "robe", trim=0xE0B458, glow=0xFFE29A), "gownS": M(0x2C1A5C, "robe", trim=0xB090FF, glow=0xB080FF), "time": M(0xFFE08A, glow_all=True), "space": M(0xB084FF, glow_all=True), "hot": M(0xFFFFFF, glow_all=True),
         "gemT": M(0xFFC850, "gem", glow=0xFFF4C0), "gemS": M(0x8A50F0, "gem", glow=0xE0C8FF), "wT": M(0xFFE6A8, "crystal", glow=0xFFF6D0), "wS": M(0x9A70F0, "crystal", glow=0xE4D0FF), "hair": M(0xEDE8FA, "feather", accent=0xBCA8E8), "void": M(0x0A0818, "plain")}
    m["face"] = FACE3(m["ivory"], 0xC890FF, kind="human", eye_y=0.5)
    crown = [C(0, -10.4, 0, 10.4, 1.6, 10, "gold")]
    for i in range(12):
        a = i * math.pi / 6; hh = 9 if i == 9 else 6 if i % 3 == 0 else 3.4
        crown.append(C(math.cos(a) * 4.9, -11 - hh / 2, math.sin(a) * 4.7, 1.3, hh, 1.3, ("time" if math.cos(a) < -.01 else "space" if math.cos(a) > .01 else "hot") if i % 3 == 0 else "gold"))
    hairs = [P(f"sway{c}1", (x, -8, z), (0, 0, R(-x * 1.2)), [C(0, 6, 0, w, 12, 2.4, "hair")], [P(f"sway{c}2", (0, 12, 0), (0, 0, 0), [C(0, 6, 0, w * .8, 12, 2, "hair")], [P(f"sway{c}3", (0, 12, 0), (0, 0, 0), [C(0, 5, 0, w * .5, 10, 1.6, "hair")], field=False)], field=False)], field=False) for c, x, z, w in (("H", -4, 4, 4), ("I", 4, 4, 4), ("J", 0, 5, 6))]
    head = P("head", (0, -33, -1), (0, 0, 0), [C(0, -4.8, 0, 8, 9, 8, "ivory", {"front": m["face"]}), C(0, -8.4, .6, 9.4, 4, 9, "hair"), C(0, -4, 3.6, 9.4, 9, 2.4, "hair"), C(-4.6, -4.4, .6, 1.2, 9, 6, "hair"), C(4.6, -4.4, .6, 1.2, 9, 6, "hair"), C(0, -8.2, -4.4, 2, 2, 1, "hot"), C(0, .6, 0, 4, 3, 4, "ivory")] + crown, hairs)
    staff = [C(0, -8, -5, 1.8, 62, 1.8, "gold"), C(0, -16, -5, 3.4, 2, 3.4, "navy"), C(0, 4, -5, 3.4, 2, 3.4, "violet"), C(0, -39, -5, 4, 3, 4, "gemT"), C(0, 24, -5, 2.4, 4, 2.4, "gemS")]
    clockring = P("spin_staff", (0, -49, -5), (0, 0, 0), [C(math.cos(i * math.pi / 8) * 8, math.sin(i * math.pi / 8) * 8, 0, 3.4, 3.4, 1.4, "gold" if i % 4 else "time") for i in range(16)] + [C(0, 0, 0, 3.4, 3.4, 3.4, "gemS"), C(0, -3, 0, 1, 6, 1, "time"), C(2.4, 0, 0, 5, 1, 1, "space")], field=False)
    ra = arm("right", (-9.4, -27, 0), (4.2, 11), (4, 11), "ivory", None, extra_upper=rounded(-1, -1, 0, 9, 7, 9, "navy", 1) + [C(-1, 3, 0, 9.4, 1.2, 9.4, "gold"), C(-3, -5, 0, 2, 4, 4, "time"), C(-1, -1, -4.8, 3, 3, 1, "gemT")], extra_fore=staff + [C(0, 3, 0, 6, 6, 6, "navy"), C(0, 6.4, 0, 6.6, 1.2, 6.6, "gold")])
    ra.children[0].children.append(clockring)
    cube = P("spin_cube", (0, 20, -1), (R(20), R(30), 0), sq_ring(6, 1.2, 1.2, "space", "gemS", 6) + sq_ring(6, 1.2, 1.2, "space", "gemS", -6) + [C(a * 6, b * 6, 0, 1.2, 1.2, 11, "space") for a in S2 for b in S2] + [C(0, 0, 0, 5, 5, 5, "gemS"), C(0, 0, 0, 2.4, 2.4, 6, "hot")], field=False)
    la = arm("left", (9.4, -27, 0), (4.2, 11), (4, 11), "ivory", None, extra_upper=rounded(1, -1, 0, 9, 7, 9, "violet", 1) + [C(1, 3, 0, 9.4, 1.2, 9.4, "gold"), C(3, -5, 0, 2, 4, 4, "space"), C(1, -1, -4.8, 3, 3, 1, "gemS")], extra_fore=[C(0, 3, 0, 6, 6, 6, "violet"), C(0, 6.4, 0, 6.6, 1.2, 6.6, "gold")])
    la.children[0].children.append(cube)
    torso = [C(-3.6, -19, 0, 7.2, 15, 8, "navy"), C(3.6, -19, 0, 7.2, 15, 8, "violet"), C(0, -25.4, 0, 16, 3, 8.6, "gold"), C(0, -27.6, 0, 8, 2, 6, "ivory"), C(0, -21, -4.6, 5, 5, 1.4, "gemT"), C(0, -21, -5.4, 2.4, 2.4, 1, "hot"), C(-4, -16, -4.4, 4, 1, 1, "time"), C(4, -16, -4.4, 4, 1, 1, "space"), C(0, -14, -4.4, 1, 6, 1, "gold"), C(0, -11, 0, 12.6, 2.4, 8.8, "gold"), C(0, -11, -4.8, 4, 4, 1, "gemS")]
    gown = []
    for i in range(7):
        w, d, y = 13 + i * 2.8, 9 + i * 2.2, -8 + i * 4.4
        gown += [C(-w / 4, y, 0, w / 2, 4.6, d, "gownT"), C(w / 4, y, 0, w / 2, 4.6, d, "gownS")]
    gown += [C(-8, 21.4, 0, 16, 1.4, 23, "gold"), C(8, 21.4, 0, 16, 1.4, 23, "gold"), C(0, 7, -11, 1.6, 28, 1, "hot")]
    # 두 후광: 시계 고리와 그 안의 네모 고리
    hb = [C(math.cos(i * math.pi / 24) * 30, math.sin(i * math.pi / 24) * 30, 0, 4.6, 4.6, 1.4, "gold") for i in range(48)]
    for i in range(12):
        a = i * math.pi / 6; q = 5 if i % 3 == 0 else 3
        hb += [C(math.cos(a) * 25.4, math.sin(a) * 25.4, 0, q, q, 1.4, "time"), C(math.cos(a) * 34.4, math.sin(a) * 34.4, 0, 2.4, 2.4, 1.4, "time" if i % 2 else "space")]
    halo = P("halo", (0, -26, 12), (0, 0, 0), hb, field=False)
    sqh = P("spin_sq", (0, -26, 14), (0, 0, 0), sq_ring(15, 2, 1.6, "space", "gemS"), [P("sq45", (0, 0, .8), (0, 0, R(45)), sq_ring(15, 2, 1.6, "violet", "hot"), field=False)], field=False)
    # 결정 날개 여섯 장: 오른쪽은 시곗바늘, 왼쪽은 깨진 공간
    def feathers(s, k, L, mat, glow):
        out = []
        for j in range(4):
            q = L * (1 - j * .17); out.append(P(f"fw{'r' if s < 0 else 'l'}{k}{j}", (s * (3 + j * 2.4), j * 1.6, j * .6), (0, 0, s * R(16 + k * 42 + j * 12)), [C(0, -q / 2 - 3, 0, 4.6 - j * .4, q, 1.2, mat), C(0, -q / 2 - 3, 0, 1.2, q * .9, 1.8, glow), C(0, -q - 4.4, 0, 2.2, 3.4, 1, mat)], field=False))
        return out
    wings = []
    for side, s, mat, glow in (("right", -1, "wT", "time"), ("left", 1, "wS", "space")):
        w2 = P(f"{side}_wing2", (s * 5, 3, 0), (0, 0, 0), [C(s * 2, 0, 0, 5, 3, 2.4, "gold")], feathers(s, 1, 29, mat, glow) + [p for p in feathers(s, 2, 23, mat, glow)])
        wings.append(P(f"{side}_wing", (s * 5, -24, 8), (0, R(-s * 16), 0), [C(s * 3, 0, 0, 7, 4, 3, "gold"), C(s * 3, 0, 1.6, 3, 3, 1.4, "hot")], feathers(s, 0, 36, mat, glow) + [w2]))
    ring = P("ring", (0, 4, 0), (0, 0, 0), [], ring_of("aq", 12, 27, 2.4, "hot", tilt=.22))
    capeP = cape((0, -25, 6), 6, 15, 9, "gownS")
    body = P("body", (0, 0, 0), (0, 0, 0), torso + gown, [head, ra, la, halo, sqh, ring, capeP] + wings)
    return [body], m


if __name__ == "__main__":
    src = open(chronos.__file__, encoding="utf-8").read().split('if __name__ == "__main__":')[1]
    import textwrap
    MOB = {}
    only = sys.argv[3].split(",") if len(sys.argv) > 3 else None
    if only: BOSS = {k: v for k, v in BOSS.items() if k in only}
    exec(compile(textwrap.dedent(src).replace("tools/bossgen/chronos.py", "tools/bossgen/legends.py"), "main", "exec"))
