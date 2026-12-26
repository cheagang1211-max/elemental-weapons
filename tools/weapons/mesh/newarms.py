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
# 총구가 위(y 작은 쪽), 손잡이는 오른쪽 아래로 꺾임 (손을 뻗으면 총구가 앞, 손잡이가 아래)
def gun(m, pal, el, tier):
    xb = 27.0                                   # 총열 가운데 줄
    top = {1: 9, 2: 7, 3: 5, 4: 4}[tier]
    # 손잡이
    grip = [(29.5, 47.5), (35.5, 45.0), (43.5, 53.0), (47.0, 59.5), (43.0, 62.0), (38.0, 59.0), (33.5, 53.5)]
    extrude(m, grip, -2.6, 2.6, "leather", side_mat="leather")
    extrude(m, [(33.5, 49.5), (37.0, 49.0), (43.0, 56.0), (43.5, 59.0), (40.0, 58.0), (35.5, 53.0)], -3.3, 3.3, "cover", side_mat="gold")
    superbox(m, (45.0, 61.0, 0), (6.4, 4.2, 6.6), "gold", e=0.4)
    if tier >= 2:
        for sd in (1, -1): gem(m, (39.0, 54.0, sd * 3.4), 1.5, "gem", axis="z" if sd > 0 else "-z", depth=0.8)
    # 몸통 · 방아쇠울
    superbox(m, (28.4, 43.0, 0), (10.4, 15.0, 7.0), "fit", e=0.28)
    superbox(m, (28.4, 43.0, 0), (6.8, 11.0, 8.4), "steel", e=0.3)
    torus(m, (37.6, 42.8, 0), 4.0, 0.85, "gold", 26, 8, axis="z")
    tube(m, [(34.0, 41.6, 0), (37.2, 42.4, 0), (38.6, 44.6, 0)], 0.8, "steel", seg=8)
    _horn(m, (25.5, 49.5, 0), (21.5, 55.0, 0), 1.7, "gold", (-1.4, -0.6, 0))      # 공이치기
    # 마력 탄창 (회전 실린더)
    lathe(m, [(29.0, 5.6), (30.0, 6.4), (36.6, 6.4), (37.6, 5.6)], "steel_dark", 30, (xb + .8, 0, 0))
    for k in range(6):
        a = k * math.pi / 3 + math.pi / 6
        lathe(m, [(29.4, 1.2), (30.4, 1.7), (36.2, 1.7), (37.2, 1.2)], "gem" if tier < 3 else "orb", 10, (xb + .8 + math.cos(a) * 5.7, 0, math.sin(a) * 5.7))
    ring(m, xb + .8, 28.8, 6.0, 1.2, "gold", seg=30); ring(m, xb + .8, 37.8, 6.0, 1.2, "gold", seg=30)
    # 총열
    if el == "electric":    # 레일 두 줄 사이로 전류가 흐름
        for sd in (-1, 1): superbox(m, (xb + sd * 2.9, (28 + top) / 2, 0), (2.5, 28 - top, 5.4), "steel", e=0.2)
        tube(m, [(xb + (0.9 if k % 2 else -0.9), 28 - k * (28 - top - 1) / 9, 0) for k in range(10)], 0.7, "glow", seg=6)
        for y in (13, 20): superbox(m, (xb, y, 0), (9.8, 1.8, 6.4), "gold", e=0.25)
    elif el == "fire":      # 용 아가리처럼 벌어진 총구
        lathe(m, [(28, 3.2), (16, 3.0), (11, 3.3), (top + 1.5, 5.2), (top, 5.6), (top + .4, 4.2), (top + 4, 2.4)][::-1], "steel", 28, (xb, 0, 0))
        for a in range(6):
            aa = a * math.pi / 3
            _horn(m, (xb + math.cos(aa) * 4.8, top + 3, math.sin(aa) * 4.8), (xb + math.cos(aa) * 6.8, top - 2.4, math.sin(aa) * 6.8), 1.2, "gold", (math.cos(aa), 0, math.sin(aa)))
        for y in (15, 20, 25): ring(m, xb, y, 3.9, 1.3, "gold")
        lathe(m, [(top + 1.2, 0), (top + 1.2, 3.6), (top + 2.6, 3.0)], "glow", 18, (xb, 0, 0))
    elif el == "water":     # 물줄기가 감아 오르는 매끈한 총열
        lathe(m, [(top, 2.6), (top + 1, 3.1), (28, 3.1)], "steel", 26, (xb, 0, 0))
        N = 60
        tube(m, [(xb + math.cos(k * .42) * 3.9, 27.5 - k * (26 - top) / N, math.sin(k * .42) * 3.9) for k in range(N + 1)], 0.95, "gold" if tier < 3 else "orb", seg=8)
        sphere(m, (xb, top + .6, 0), 3.8, "gold", 20, 8, sy=0.45)
    elif el == "grass":     # 나무 총열 + 덩굴 + 꽃 총구
        lathe(m, [(top + 1, 3.2), (14, 3.0), (20, 3.4), (28, 3.7)], "wood", 22, (xb, 0, 0))
        tube(m, [(xb + math.cos(k * .36) * 3.9, 28 - k * .42, math.sin(k * .36) * 3.9) for k in range(44)], 0.75, "cover", seg=7)
        for a in range(6):
            aa = a * math.pi / 3
            _horn(m, (xb + math.cos(aa) * 2.6, top + 2.6, math.sin(aa) * 2.6), (xb + math.cos(aa) * 6.4, top - 1.6, math.sin(aa) * 6.4), 1.7, "glow" if tier >= 3 else "gem", (0, 1, 0))
        ring(m, xb, top + 3, 3.9, 1.4, "gold")
    elif el == "wind":      # 가늘고 긴 총열 + 뒤로 젖힌 깃
        t0 = top - 2
        lathe(m, [(t0, 2.0), (t0 + 1, 2.4), (28, 2.7)], "steel", 24, (xb, 0, 0))
        for j in range(3):
            for sd in (-1, 1):
                w = [(xb + 2, 15 + j * 5), (xb + 8.5 - j, 20 + j * 5), (xb + 2, 20 + j * 4.6)]
                extrude(m, _mir(w, xb, sd), -.8, .8, "feather", side_mat="gold")
        for y in (t0 + 1.4, 12): ring(m, xb, y, 3.1, 1.3, "gold")
    elif el == "dark":      # 가시 돋은 검은 총열 두 개
        for sd in (-1, 1): lathe(m, [(top, 1.7), (top + .8, 2.3), (28, 2.4)], "steel_dark", 18, (xb + sd * 2.2, 0, 0))
        for j in range(4):
            for sd in (-1, 1): _horn(m, (xb + sd * 3.8, 24 - j * 4.6, 0), (xb + sd * 8.2, 20 - j * 4.6, 0), 1.2, "gold")
        for sd in (-1, 1): lathe(m, [(top - .3, 0), (top - .3, 1.3), (top + 1, 1.3)], "glow", 12, (xb + sd * 2.2, 0, 0))
    else:                   # 빛: 팔각 총열 + 십자 가늠쇠
        lathe(m, [(top, 3.0), (top + .8, 3.5), (28, 3.5)], "gold", 8, (xb, 0, 0))
        for y in (12, 18, 24): ring(m, xb, y, 4.1, 1.3, "feather", seg=8)
        superbox(m, (xb - 5.2, top + 4, 0), (4.4, 1.5, 1.5), "gold", e=0.3); superbox(m, (xb - 5.6, top + 4, 0), (1.5, 5.4, 1.5), "gold", e=0.3)
    # 총열 밑받침
    superbox(m, (xb + 4.2, 23.5, 0), (3.4, 10.0, 4.4), "wood" if el == "grass" else "fit", e=0.35)
    if tier >= 2:           # 조준경 (보석 렌즈)
        lathe(m, [(24.5, 1.9), (25.2, 2.3), (39.0, 2.3), (39.8, 1.9)], "fit", 18, (xb - 8.2, 0, 0))
        for y in (24.6, 39.6): ring(m, xb - 8.2, y, 2.7, 1.1, "gold", seg=18)
        lathe(m, [(24.0, 0), (24.0, 1.8), (25, 1.8)], "gem", 14, (xb - 8.2, 0, 0))
        for y in (28.6, 36.0): superbox(m, (xb - 6.0, y, 0), (3.0, 1.8, 2.4), "gold", e=0.3)
    if tier >= 3:           # 빛나는 새김 줄
        for sd in (-1, 1): superbox(m, (28.4, 43, sd * 4.4), (1.4, 9.6, 0.8), "inlay", e=0.4)
    if tier >= 4:           # 총열을 도는 빛 고리
        for y, r in ((top + 4.5, 7.2), (top + 11, 8.0)): torus(m, (xb, y, 0), r, 0.6, "glow", 36, 6, axis="y")

def wood_gun(m, pal):
    xb = 27.0
    extrude(m, [(29.5, 47.5), (35.5, 45.0), (43.5, 53.0), (47.0, 59.5), (43.0, 62.0), (38.0, 59.0), (33.5, 53.5)], -2.8, 2.8, "wood", side_mat="wood")
    tube(m, [(34, 49, 0), (41, 57, 0)], 3.4, "rope", seg=14)
    superbox(m, (28.4, 41.0, 0), (10, 17, 7), "wood_light", e=0.28)
    torus(m, (37.0, 42.8, 0), 3.8, 0.85, "iron", 24, 8, axis="z")
    lathe(m, [(12, 2.6), (13, 3.2), (33, 3.4)], "wood", 18, (xb, 0, 0))
    for y in (14, 22, 31): ring(m, xb, y, 4.0, 1.8, "iron")
    sphere(m, (28.4, 40, 3.2), 2.2, "gem", 12, 8, sz=0.6)
