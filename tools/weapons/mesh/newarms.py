"""5.0 새 무기: 권갑(격투가) · 마총(총사). weapons.py 의 BUILD 에서 씀"""
import math
from meshkit import *
from parts import *

def _horn(m, base, tip, r, mat="gold", bend=(0, 0, 0), n=10, seg=10):
    """밑동에서 끝으로 가늘어지는 뿔·가시 (bend: 가운데가 휘는 방향)"""
    pts = []
    for k in range(n + 1):
        t = k / n; b = math.sin(math.pi * t)
        pts.append(tuple(base[i] + (tip[i] - base[i]) * t + bend[i] * b for i in range(3)))
    tube(m, pts, lambda t: max(0.12, r * (1 - t) ** 0.8), mat, seg=seg)

def _mir(pts, xc, sd): return [(xc + sd * (x - xc), y) for x, y in pts]

# ======================= 권갑 =======================
# 주먹이 위(y 작은 쪽), 손목이 아래. +z = 손등
def gauntlet(m, pal, el, tier):
    xc = 32
    # 손목 가리개 (아래로 갈수록 넓어짐)
    lathe(m, [(34, 8.4), (36, 8.9), (45, 10.2), (52, 11.4), (54, 11.8), (55, 11.2)], "fit", 32, (xc, 0, 0), ovalz=0.95)
    for y, r in ((36.5, 9.4), (53.5, 12.2)): ring(m, xc, y, r, 1.6, "gold", seg=32, oval=0.95)
    lathe(m, [(29, 8.2), (34.5, 8.4)], "leather", 28, (xc, 0, 0), ovalz=0.95)
    # 손등 · 주먹
    superbox(m, (xc, 23, 0), (18.6, 15, 17.4), "leather", e=0.32)
    superbox(m, (xc, 23.5, 6.2), (16.6, 13.5, 6.4), "steel", e=0.3)          # 손등 판
    superbox(m, (xc, 24.5, 9.2), (9.0, 9.0, 1.6), "gold", e=0.4)
    superbox(m, (xc + 9.4, 24, -1.5), (4.6, 10, 7), "leather", e=0.4)         # 엄지
    superbox(m, (xc + 10.6, 22.5, -1.5), (3.2, 5.4, 6), "fit", e=0.35)
    # 너클 판 + 손가락 네 마디
    superbox(m, (xc, 15.2, 0.4), (20.0, 5.2, 17.6), "steel", e=0.25)
    superbox(m, (xc, 17.6, 0.6), (20.8, 1.4, 18.4), "gold", e=0.25)
    for k in range(4):
        x = xc - 7.3 + k * 4.87
        superbox(m, (x, 13.2, -4.2), (4.0, 3.0, 7.0), "fit", e=0.35)
        superbox(m, (x, 12.4, 4.4), (4.2, 3.4, 5.6), "steel", e=0.3)
        if tier >= 2: gem(m, (x, 10.8, 4.4), 1.5, "gem", axis="-y", depth=1.0)
    gem(m, (xc, 24.5, 10.2), 3.0 if tier >= 2 else 2.2, "gem", axis="z", depth=0.9)
    # 손목 앞판
    plate = [(xc - 5, 38), (xc + 5, 38), (xc + 6.5, 46), (xc, 52), (xc - 6.5, 46)]
    extrude(m, plate, 9.0, 11.2, "steel", side_mat="gold")
    if tier >= 3: extrude(m, [(xc - 1.2, 39.5), (xc + 1.2, 39.5), (xc + 1.6, 46), (xc, 49.5), (xc - 1.6, 46)], 11.0, 12.0, "inlay")
    # ---- 속성마다 다른 장식
    if el == "fire":       # 불꽃 뿔: 손목에서 뒤로 휘어 오르는 불길
        for sd in (-1, 1):
            for j, (y, L) in enumerate(((50, 13), (45, 10), (40, 7))[:1 + min(2, tier)]):
                _horn(m, (xc + sd * 9.5, y, 1), (xc + sd * (12 + L * .35), y - L, 1), 2.0 - j * .3, "gold" if j % 2 else "steel", (sd * 3.2, 0, 0))
        for k in range(4): _horn(m, (xc - 7.3 + k * 4.87, 12.5, 0), (xc - 7.3 + k * 4.87, 7.5, 2.5), 1.3, "gold")
    elif el == "electric":  # 번개 꼴 날개판
        z = [(xc + 9, 52), (xc + 17, 44), (xc + 13.5, 43), (xc + 19.5, 31), (xc + 12.5, 38), (xc + 14.5, 39.5), (xc + 9, 45)]
        for sd in (-1, 1): extrude(m, _mir(z, xc, sd), -1.4, 1.4, "gold", side_mat="gold")
        if tier >= 2:
            for sd in (-1, 1): tube(m, [(xc + sd * 5, 19, 9.6), (xc + sd * 7, 26, 9.6), (xc + sd * 5, 29, 9.6), (xc + sd * 7, 34, 9.4)], 0.7, "glow", seg=6)
        for k in (0, 3): _horn(m, (xc - 7.3 + k * 4.87, 12, 2), (xc - 7.3 + k * 4.87, 6.5, 2), 1.5, "gold")
    elif el == "water":    # 물결 비늘 + 지느러미
        for sd in (-1, 1):
            fin = [(xc + 9, 53), (xc + 15, 48), (xc + 18, 38), (xc + 17, 30), (xc + 14, 37), (xc + 14.5, 41), (xc + 11.6, 41), (xc + 9, 44)]
            extrude(m, _mir(fin, xc, sd), -1.0, 1.0, "cloth", side_mat="gold")
        for j in range(3): torus(m, (xc, 40 + j * 4.2, 0), 10.6 + j * .6, 0.7, "gold", 36, 6, axis="y", arc=(200, 340))
        for k in range(4): sphere(m, (xc - 7.3 + k * 4.87, 11.6, 1), 1.9, "gold", 12, 8)
    elif el == "grass":    # 나무껍질 가시 + 덩굴
        path = [(xc + math.cos(a) * 12.0, 54 - k * 0.95, math.sin(a) * 11.2) for k, a in enumerate([i * 0.42 for i in range(20)])]
        tube(m, path, 1.0, "cover", seg=8)
        for k in range(2, 20, 4 if tier < 3 else 3):
            p = path[k]; d = ((p[0] - xc) / 12, p[2] / 11.2)
            _horn(m, p, (p[0] + d[0] * 4.5, p[1] - 3, p[2] + d[1] * 4.5), 1.1, "gold")
        for k in range(4): _horn(m, (xc - 7.3 + k * 4.87, 12.5, 1), (xc - 7.3 + k * 4.87, 7, 1), 1.6, "cover")
        if tier >= 3:
            for a in range(5): sphere(m, (xc + math.cos(a * 1.257) * 3.8, 24.5 + math.sin(a * 1.257) * 3.8, 10.4), 1.6, "glow", 10, 6, sz=0.5)
    elif el == "wind":     # 깃털 날개
        n = 2 + tier
        for sd in (-1, 1):
            for j in range(min(5, n)):
                L = 19 - j * 3; y0 = 51 - j * 3.2
                pts = [(xc + 9.2, y0), (xc + 13 + j * .4, y0 - 2), (xc + 15.5 + j * .2, y0 - L), (xc + 12.2, y0 - L * .55), (xc + 9.2, y0 - 4)]
                extrude(m, _mir(pts, xc, sd), -1.8 + j * .8, -0.6 + j * .8, "feather", side_mat="gold")
        for k in range(4): _horn(m, (xc - 7.3 + k * 4.87, 12.5, 3), (xc - 7.3 + k * 4.87, 8.4, 4.6), 1.1, "gold")
    elif el == "dark":     # 짐승 발톱
        for k in range(4):
            x = xc - 7.3 + k * 4.87
            _horn(m, (x, 13, 5), (x, 1.5 - (k in (1, 2)) * 1.5, 0), 1.9, "steel_dark", (0, 0, 4.0))
            if tier >= 3: _horn(m, (x, 11, 7.4), (x, 3.5, 4.0), 0.7, "glow", (0, 0, 2.6))
        for sd in (-1, 1):
            for j in range(1 + min(2, tier)): _horn(m, (xc + sd * 10, 51 - j * 5, 0), (xc + sd * (17 - j), 43 - j * 5, -1), 1.8, "steel_dark")
    else:                  # 빛: 작은 날개 + 후광
        for sd in (-1, 1):
            w = [(xc + 9, 50), (xc + 14, 47), (xc + 19, 36), (xc + 18, 27), (xc + 15, 34), (xc + 14.6, 31), (xc + 12.4, 37), (xc + 12, 35), (xc + 9, 42)]
            extrude(m, _mir(w, xc, sd), -1.2, 1.2, "feather", side_mat="gold")
        for k in range(4): superbox(m, (xc - 7.3 + k * 4.87, 11.0, 1), (2.4, 3.4, 4.0), "gold", e=0.4)
        if tier >= 3: torus(m, (xc, 24.5, 10.8), 5.4, 0.7, "glow", 30, 6, axis="z")
    if tier >= 3:
        torus(m, (xc, 45, 0), 11.6, 0.6, "glow", 40, 6, axis="y")
    if tier >= 4:          # 주먹 둘레를 도는 빛 고리
        torus(m, (xc, 20.5, 0.4), 12.6, 0.7, "glow", 44, 6, axis="y")
        for a in range(4):
            aa = math.pi / 4 + a * math.pi / 2
            gem(m, (xc + math.cos(aa) * 12.8, 20.5, 0.4 + math.sin(aa) * 12.8), 1.7, "gem", axis="z", depth=1.4)

def wood_gauntlet(m, pal):
    xc = 32
    lathe(m, [(34, 8.4), (45, 9.8), (53, 11.2), (54, 10.8)], "wood_light", 28, (xc, 0, 0), ovalz=0.95)
    for y, r in ((37, 9.4), (52, 11.8)): ring(m, xc, y, r, 2.2, "rope", seg=28, oval=0.95)
    lathe(m, [(28, 8.4), (34.5, 8.6)], "rope", 26, (xc, 0, 0), ovalz=0.95)
    superbox(m, (xc, 23, 0), (18.6, 15, 17.4), "leather", e=0.32)
    superbox(m, (xc, 23.5, 6.4), (16, 12.5, 6), "wood_light", e=0.3)
    superbox(m, (xc + 9.6, 24, -1.5), (4.6, 10, 7), "leather", e=0.4)
    superbox(m, (xc, 15.2, 0.4), (20, 5.6, 17.6), "wood", e=0.25)
    for k in range(4): superbox(m, (xc - 7.3 + k * 4.87, 12.6, 0.4), (4.0, 3.6, 13.0), "wood_light", e=0.35)

# ======================= 마총 =======================
# ======================= 마총 =======================
# 총구가 위(y 작은 쪽), 손잡이는 오른쪽 아래. 총열 가운데 줄 x = GX, 탄창(회전 실린더)은 따로 만들어 돌아감
GX = 27.0
DRUM = {"electric": 5.6, "fire": 7.6, "water": 6.4, "grass": 6.6, "wind": 6.8, "dark": 6.8, "light": 6.2}   # 탄창 반지름

def _grip(m, mat="leather", trim="gold"):
    """비둘기 목처럼 휘어 내려가는 손잡이"""
    extrude(m, [(28.5, 47.0), (35.8, 44.6), (41.0, 49.0), (45.2, 55.0), (47.6, 61.5), (46.0, 65.0), (40.8, 65.6), (37.4, 60.0), (33.4, 54.4)], -2.8, 2.8, mat, side_mat=mat)
    for k in range(4):
        t = k / 3; superbox(m, (37.6 + 5.0 * t, 52.0 + 8.6 * t, 0), (6.6, 1.4, 7.0), trim if k % 3 == 0 else "cover", e=0.3)
    superbox(m, (43.6, 65.0, 0), (7.6, 3.4, 7.2), trim, e=0.4)

def _frame(m, el, tier, mat="fit"):
    """몸통: 탄창이 들어갈 창을 낸 틀 + 방아쇠울 + 공이치기"""
    r = DRUM.get(el, 6.4)
    superbox(m, (29.6, 45.6, 0), (12.6, 7.6, 7.6), mat, e=0.25)                     # 뒤틀
    superbox(m, (GX - r - 1.6, 36.5, 0), (3.2, 22.0, 5.0), mat, e=0.25)              # 윗다리
    superbox(m, (GX + r + 1.8, 36.0, 0), (3.2, 21.0, 5.0), mat, e=0.25)              # 아랫다리
    superbox(m, (GX, 27.6, 0), (2 * r + 5.0, 4.0, 8.4), "steel", e=0.25)             # 앞틀
    superbox(m, (GX - r - 1.8, 36.5, 0), (1.6, 14.0, 6.0), "gold", e=0.3)
    torus(m, (GX + r + 6.8, 45.0, 0), 4.0, 0.9, "gold", 26, 8, axis="z")
    tube(m, [(GX + r + 4.4, 43.4, 0), (GX + r + 7.0, 44.4, 0), (GX + r + 7.6, 46.8, 0)], 0.9, "steel", seg=8)
    _horn(m, (25.0, 48.0, 0), (17.6, 54.0, 0), 2.2, "gold", (-1.8, -1.4, 0))
    if tier >= 3:
        for sd in (-1, 1): superbox(m, (29.4, 45.6, sd * 4.2), (7.2, 1.8, 0.9), "inlay", e=0.4); 
    for sd in (-1, 1): gem(m, (31.6, 45.6, sd * 4.2), 1.7 if tier >= 2 else 1.2, "gem", axis="z" if sd > 0 else "-z", depth=0.8)

def gun_drum(m, pal, el, tier):
    """탄창: 가운데 축(GX, 0)을 도는 부분만"""
    r = DRUM[el]; c = (GX, 0, 0); bright = "gem" if tier < 3 else "orb"
    n = 5 if el == "wind" else 6
    if el == "electric":      # 전지 코일
        lathe(m, [(30.0, 2.6), (43.0, 2.6)], "steel_dark", 20, c)
        for k in range(5): ring(m, GX, 31.6 + k * 2.6, r - 0.4, 1.5, "gold" if k % 2 else "steel", seg=26)
        for k in range(n):
            a = k * 2 * math.pi / n; superbox(m, (GX + math.cos(a) * 4.0, 36.6, math.sin(a) * 4.0), (1.6, 13, 1.6), bright, e=0.4)
        return
    if el == "grass":         # 씨앗 꼬투리
        lathe(m, [(30.0, 3.0), (32.0, 4.4), (41.0, 4.4), (43.0, 3.0)], "wood", 20, c)
        for k in range(n):
            a = k * 2 * math.pi / n; sphere(m, (GX + math.cos(a) * (r - 2.0), 36.6, math.sin(a) * (r - 2.0)), 2.7, bright, 12, 8, sy=1.9)
        ring(m, GX, 31.0, r - .4, 1.4, "cover", seg=26); ring(m, GX, 42.0, r - .4, 1.4, "cover", seg=26)
        return
    lathe(m, [(30.0, r - 1.6), (31.0, r - 0.6), (42.0, r - 0.6), (43.0, r - 1.6)], "steel_dark" if el != "light" else "feather", 32, c)
    for k in range(n):
        a = k * 2 * math.pi / n
        lathe(m, [(30.4, 1.4), (31.4, 1.9), (41.6, 1.9), (42.6, 1.4)], bright, 12, (GX + math.cos(a) * (r - 0.9), 0, math.sin(a) * (r - 0.9)))
        b = a + math.pi / n; superbox(m, (GX + math.cos(b) * (r - .4), 36.5, math.sin(b) * (r - .4)), (1.4, 10, 1.4), "gold", e=0.4)
    ring(m, GX, 30.4, r - .2, 1.3, "gold", seg=30); ring(m, GX, 42.6, r - .2, 1.3, "gold", seg=30)
    if el == "wind":          # 탄창과 함께 도는 총열 다섯
        top = {1: 3, 2: -1, 3: -5, 4: -8}[tier]
        for k in range(n):
            a = k * 2 * math.pi / n; lathe(m, [(top, 1.2), (top + .8, 1.7), (30, 1.7)], "steel", 12, (GX + math.cos(a) * 3.6, 0, math.sin(a) * 3.6))
        for y in (top + 3, 6, 14, 22): ring(m, GX, y, 5.0, 1.4, "gold", seg=26)

def gun(m, pal, el, tier):
    xb = GX; top = {1: 3, 2: -1, 3: -5, 4: -8}[tier]; r = DRUM[el]
    _grip(m, "wood" if el == "grass" else "leather"); _frame(m, el, tier, "wood" if el == "grass" else "fit")
    c = (xb, 0, 0)
    if el == "fire":          # 용머리 포: 비늘 목 → 벌어진 아가리, 뒤로 휜 뿔, 이글거리는 목구멍
        lathe(m, [(top + 10, 5.4), (18, 5.0), (26, 5.8)], "steel_dark", 26, c)
        for k in range(5 + tier // 2):
            for q in range(7):
                a = q * 2 * math.pi / 7 + k * .45; superbox(m, (xb + math.cos(a) * 5.4, 24.7 - k * 2.8, math.sin(a) * 5.4), (2.8, 3.2, 2.8), "steel" if (k + q) % 2 else "fit", e=0.4)
        superbox(m, (xb - 5.0, top + 6.0, 0), (5.6, 14.0, 9.6), "steel", e=0.3)                  # 위턱
        superbox(m, (xb - 5.8, top + 0.8, 0), (4.6, 5.0, 7.0), "fit", e=0.35)
        extrude(m, [(xb + 3.4, top + 14.0), (xb + 8.6, top + 12.0), (xb + 10.4, top + 4.0), (xb + 8.4, top + 1.5), (xb + 5.4, top + 5.0)], -3.4, 3.4, "steel", side_mat="fit")   # 아래턱
        for sd in (-1, 1):
            for k in range(3):
                _horn(m, (xb - 2.4, top + 1.6 + k * 3.2, sd * 3.6), (xb + 1.2, top + 1.0 + k * 3.2, sd * 3.4), 1.3, "feather")
                _horn(m, (xb + 7.6 - k * .8, top + 3.6 + k * 2.8, sd * 2.8), (xb + 4.2 - k * .5, top + 2.6 + k * 2.8, sd * 2.8), 1.1, "feather")
            sphere(m, (xb - 6.0, top + 8.4, sd * 4.8), 1.7, "glow", 10, 8)
            _horn(m, (xb - 6.4, top + 12, sd * 3.4), (xb - 12.0 - tier, top + 25, sd * (6.0 + tier)), 2.4, "gold", (-2.4, 0, sd * 2.0))
            if tier >= 2: _horn(m, (xb - 3.0, top + 13, sd * 5), (xb - 3.0, top + 23, sd * 11.0), 1.7, "gold", (0, 0, sd * 2.4))
        sphere(m, (xb + 1.0, top + 8.6, 0), 4.2, "glow", 16, 12)
        for k in range(3 + tier): _horn(m, (xb - 6.6 - (k > 1) * .6, 14.0 + k * 3.6, 0), (xb - 11.4, 18.4 + k * 3.6, 0), 1.6, "gold")
        if tier >= 4: torus(m, (xb, top + 2, 0), 9.4, 0.7, "glow", 34, 6, axis="y")
    elif el == "electric":    # 레일포: 긴 레일 두 줄 · 코일 · 번개 날개
        for sd in (-1, 1):
            superbox(m, (xb + sd * 4.4, (26 + top) / 2 - 1, 0), (3.6, 28 - top, 6.4), "steel", e=0.18)
            superbox(m, (xb + sd * 6.6, (26 + top) / 2 + 1, 0), (1.4, 20 - top, 3.4), "gold", e=0.25)
            superbox(m, (xb + sd * 2.4, (26 + top) / 2 - 1, 0), (0.9, 25 - top, 3.0), "glow", e=0.3)
            extrude(m, [(xb + sd * 2.8, top - 1.0), (xb + sd * 6.4, top - 1.0), (xb + sd * 4.0, top - 5.5)], -2.4, 2.4, "steel", side_mat="gold")
        for k in range(4 + (tier > 2)):
            y = 24 - k * 5.6; ring(m, xb, y, 7.6, 2.0, "gold", seg=8); torus(m, (xb, y - 2.2, 0), 7.2, 0.8, "orb" if tier >= 3 else "gem", 24, 6, axis="y")
        extrude(m, [(xb - 7, 24), (xb - 14 - tier, 12), (xb - 10, 13.4), (xb - 13, 3 + top / 2), (xb - 6.4, 14.6), (xb - 9.8, 13.8), (xb - 6.6, 20)], -1.3, 1.3, "gem" if tier < 3 else "orb", side_mat="gold")
        if tier >= 4:
            for sd in (-1, 1): torus(m, (xb, 12, 0), 11.5, 0.7, "glow", 30, 6, axis="y", arc=(100 + 90 * sd, 160 + 90 * sd))
    elif el == "water":       # 해룡 작살포: 위의 물탱크 · 감아 오르는 물줄기 · 삼지창 총구 · 지느러미
        lathe(m, [(top + 5, 3.4), (26, 4.4)], "steel", 26, c)
        tube(m, [(xb + math.cos(k * .34) * 5.2, 26 - k * (20 - top) / 56, math.sin(k * .34) * 5.2) for k in range(57)], 1.1, "gold" if tier < 3 else "orb", seg=8)
        ring(m, xb, top + 5.4, 5.6, 2.4, "gold")
        for a in (0, 1, 2):
            aa = a * 2 * math.pi / 3 + math.pi; _horn(m, (xb + math.cos(aa) * 4.4, top + 5, math.sin(aa) * 4.4), (xb + math.cos(aa) * 4.2, top - 4.5, math.sin(aa) * 4.2), 1.8, "steel", (math.cos(aa) * 3, 0, math.sin(aa) * 3))
        sphere(m, (xb, top + 2.4, 0), 2.7, "orb", 14, 10)
        lathe(m, [(9, 0.0), (10, 2.8), (13, 4.2), (21, 4.2), (24, 2.8), (25, 0)], "gem" if tier < 3 else "orb", 22, (xb - 10.6, 0, 0))   # 물탱크
        for y in (10.6, 17, 23.4): ring(m, xb - 10.6, y, 4.0 if y != 17 else 4.9, 1.4, "gold", seg=22)
        for y in (12, 22): superbox(m, (xb - 6.0, y, 0), (4, 2, 3), "fit", e=0.3)
        for sd in (-1, 1): extrude(m, [(xb + 7, 27), (xb + 14 + tier, 17), (xb + 11, 18.4), (xb + 11.6, 10), (xb + 5.4, 16)], -.9 + sd * 2.2, .9 + sd * 2.2, "feather", side_mat="gold")
        if tier >= 4: torus(m, (xb, top + 1, 0), 9, 0.8, "glow", 34, 6, axis="y")
    elif el == "grass":       # 꽃나팔 총: 나무 나팔 총열 · 덩굴 · 활짝 핀 꽃 총구 · 잎 날개
        lathe(m, [(top + 4, 5.6), (top + 8, 4.0), (18, 4.0), (26, 5.0)], "wood", 24, c)
        tube(m, [(xb + math.cos(k * .3) * 5.0, 26 - k * .38, math.sin(k * .3) * 5.0) for k in range(int((22 - top) / .38))], 1.0, "cover", seg=7)
        for q in range(7):
            aa = q * 2 * math.pi / 7
            for lay, (rr, yy, mt) in enumerate(((10.4, top - 0.5, "gem" if tier < 3 else "orb"), (7.4, top - 3.6, "glow" if tier >= 2 else "gem"))):
                ab = aa + lay * .45; _horn(m, (xb + math.cos(ab) * 3.4, top + 5, math.sin(ab) * 3.4), (xb + math.cos(ab) * rr, yy, math.sin(ab) * rr), 2.9 - lay * .5, mt, (math.cos(ab) * 1.6, 1.8, math.sin(ab) * 1.6))
        sphere(m, (xb, top + 2.6, 0), 2.8, "gold", 14, 10)
        for k in range(2 + tier // 2):
            for sd in (-1, 1):
                b = (xb - 4, 25 - k * 5.4, sd * 2); _horn(m, b, (xb - 12.5, 21 - k * 5.4, sd * 7), 2.6, "cover", (-1, 2.0, 0)); 
        for sd in (-1, 1): sphere(m, (xb - 6.6, 24, sd * 3.4), 2.0, "gem", 12, 8)
        if tier >= 4: torus(m, (xb, top - 1, 0), 12.5, 0.7, "glow", 40, 6, axis="y")
    elif el == "wind":        # 회오리 기관총: 총열은 탄창과 함께 돌고(gun_drum), 여기엔 바람 터빈과 깃 날개
        ring(m, xb, 24.4, 8.2, 3.0, "gold", seg=30); ring(m, xb, 24.4, 6.6, 3.6, "steel", seg=30)
        for sd in (-1, 1):
            for j in range(2 + (tier >= 2) + (tier >= 4)):
                L = 13.5 + tier * 1.4 - j * 2.4; z = sd * 5.4
                extrude(m, [(xb - 5, 27 - j * 1.6), (xb - 5 - L, 34 + j * 3.4), (xb - 5 - L * .82, 28 + j * 3.2), (xb - 6, 21.6 + j * 1.2)], z - .8, z + .8, "feather", side_mat="gold", zfn=lambda x, y, sd=sd, j=j: sd * ((xb - 5 - x) * .42 + j * 1.3))
        superbox(m, (xb + 8.2, 17, 0), (3.2, 17, 4.4), "fit", e=0.3); superbox(m, (xb + 9.6, 14, 0), (3.2, 5, 5.0), "leather", e=0.35)
        superbox(m, (xb + 5.8, 10.4, 0), (4.4, 2.4, 3.6), "gold", e=0.3)
        torus(m, (xb, 10.4, 0), 6.6, 0.9, "steel", 30, 7, axis="y")
        if tier >= 3: torus(m, (xb, 16.4, 0), 9.2, 0.8, "glow", 34, 6, axis="y", arc=(20, 160)); torus(m, (xb, 16.4, 0), 9.2, 0.8, "glow", 34, 6, axis="y", arc=(200, 340))
        if tier >= 4: torus(m, (xb, top + 3, 0), 8.6, 0.7, "glow", 34, 6, axis="y")
    elif el == "dark":        # 해골 쌍열총: 갈비뼈가 감싼 두 총열 · 총구 위 해골 · 발톱 총검
        for sd in (-1, 1):
            lathe(m, [(top + 1, 2.2), (top + 2, 2.9), (26, 3.0)], "steel_dark", 18, (xb, 0, sd * 3.2)); lathe(m, [(top + .6, 0), (top + .6, 1.7), (top + 2, 1.7)], "glow", 12, (xb, 0, sd * 3.2))
        for k in range(5 + (tier > 2)):
            for sd in (-1, 1): tube(m, [(xb - 5.0, 23.5 - k * 3.6, 0), (xb - 4.2, 22.5 - k * 3.6, sd * 5.4), (xb, 21.7 - k * 3.6, sd * 7.4), (xb + 4.0, 21.4 - k * 3.6, sd * 5.6), (xb + 5.6, 21.0 - k * 3.6, sd * 2.6)], lambda t: 1.35 * (1 - .4 * t), "feather" if tier < 3 else "gold", seg=8)
        superbox(m, (xb - 5.6, (26 + top) / 2 + 1, 0), (2.4, 24 - top, 2.6), "feather" if tier < 3 else "gold", e=0.35)
        sphere(m, (xb - 9.4, 23.4, 0), 5.4, "feather", 18, 14, sy=1.05)                             # 해골
        superbox(m, (xb - 6.8, 18.0, 0), (5.0, 5.4, 6.8), "feather", e=0.35)
        for sd in (-1, 1):
            sphere(m, (xb - 9.6, 19.2, sd * 2.7), 1.9, "glow", 10, 8)
            _horn(m, (xb - 11.4, 26, sd * 3.6), (xb - 17.4 - tier, 19 + tier, sd * (8 + tier)), 2.0, "gold", (-2, 3, sd * 1.6))
        for sd in (-1, 1): _horn(m, (xb + 5.4, 17, sd * 2.0), (xb + 3.4, top - 4.5, sd * 2.0), 2.0, "steel", (4.2, 0, 0))
        if tier >= 4: torus(m, (xb, top + 4, 0), 10.0, 0.8, "glow", 36, 6, axis="y")
    else:                     # 성광 장총: 팔각 금빛 총열 · 양 날개 · 십자 · 총구 광륜
        lathe(m, [(top, 2.6), (top + 1, 3.6), (26, 4.2)], "feather", 8, c)
        for y in (top + 2.4, 7, 13, 19, 25): ring(m, xb, y, 5.0, 1.8, "gold", seg=8)
        lathe(m, [(top - .4, 0), (top - .4, 1.8), (top + 1, 1.8)], "glow", 12, c)
        for sd in (-1, 1):
            for j in range(3 + (tier >= 3)):
                L = 15 + tier * 1.6 - j * 3.0; z = sd * 5.0
                extrude(m, [(xb - 4, 25 - j * 2.0), (xb - 4 - L * .6, 27 + j * 2.6), (xb - 4 - L, 33 + j * 3.6), (xb - 4 - L * .5, 21.6 + j * 2.8), (xb - 4, 20 - j * 1.2)], z - .8, z + .8, "feather", side_mat="gold", zfn=lambda x, y, sd=sd, j=j: sd * ((xb - 4 - x) * .5 + j * 1.3))
        superbox(m, (xb - 8.0, 10.6, 0), (7.0, 2.0, 2.0), "gold", e=0.3); superbox(m, (xb - 9.0, 10.6, 0), (2.0, 9.0, 2.0), "gold", e=0.3); gem(m, (xb - 9.0, 10.6, 1.2), 1.7, "gem", axis="z", depth=.8)
        torus(m, (xb, top + 5.4, 0), 7.6 + tier * .5, 0.9, "glow" if tier >= 2 else "gold", 36, 7, axis="y")
        for q in range(4): superbox(m, (xb + math.cos(q * math.pi / 2) * 5.8, top + 5.4, math.sin(q * math.pi / 2) * 5.8), (3.0 if q % 2 == 0 else 1.2, 1.2, 1.2 if q % 2 == 0 else 3.0), "gold", e=0.3)
        if tier >= 4: torus(m, (xb, top + 11, 0), 11.0, 0.7, "glow", 40, 6, axis="y")
    if el != "wind": superbox(m, (xb + 5.6, 19.5, 0), (3.8, 11.0, 5.0), "wood" if el == "grass" else "fit", e=0.35)

def wood_gun(m, pal):
    xb = GX
    extrude(m, [(28.5, 47.0), (35.8, 44.6), (41.0, 49.0), (45.2, 55.0), (47.6, 61.5), (46.0, 65.0), (40.8, 65.6), (37.4, 60.0), (33.4, 54.4)], -2.8, 2.8, "wood", side_mat="wood")
    tube(m, [(35, 50, 0), (42.5, 60, 0)], 3.6, "rope", seg=14)
    superbox(m, (29.6, 45.6, 0), (12.6, 7.6, 7.6), "wood_light", e=0.25)
    for x in (GX - 7.6, GX + 7.8): superbox(m, (x, 36.0, 0), (3.2, 22.0, 5.0), "wood_light", e=0.25)
    superbox(m, (GX, 27.6, 0), (17, 4, 8.4), "iron", e=0.25)
    torus(m, (GX + 12.8, 45.0, 0), 4.0, 0.9, "iron", 24, 8, axis="z")
    lathe(m, [(2, 5.4), (3, 5.8), (9, 4.0), (26, 4.6)], "wood", 18, (xb, 0, 0))
    for y in (4, 13, 22): ring(m, xb, y, 5.8 if y == 4 else 5.0, 1.8, "iron")
    _horn(m, (25.0, 48.0, 0), (18.6, 53.0, 0), 2.0, "iron", (-1.8, -1.4, 0))

def wood_gun_drum(m, pal):
    lathe(m, [(30.0, 4.6), (31.0, 5.6), (42.0, 5.6), (43.0, 4.6)], "wood", 26, (GX, 0, 0))
    for k in range(6):
        a = k * math.pi / 3; lathe(m, [(30.4, 1.4), (31.4, 1.9), (41.6, 1.9), (42.6, 1.4)], "iron" if k % 2 else "gem", 12, (GX + math.cos(a) * 5.2, 0, math.sin(a) * 5.2))
