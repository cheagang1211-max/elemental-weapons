"""무기 13종 × 속성 7 × 단계 4 (+ 나무 무기, 활 당김) 매끄러운 메쉬 생성
사용법: python3 tools/weapons/mesh/weapons.py <프로젝트 루트> [종류]
순서: weapons5.py (기반 모델·텍스처) → mesh/weapons.py (메쉬) → mesh/items_json.py (아이템을 메쉬로 연결)"""
import math, sys, os, json
import numpy as np
sys.path.insert(0, os.path.dirname(__file__))
from meshkit import *
from parts import *
from materials import Palette, make_shader
from newarms import gauntlet, gun, gun_drum, wood_gauntlet, wood_gun, wood_gun_drum

GLOWY = ("fire", "electric", "dark", "light")
SCALE = {1: 0.9, 2: 0.95, 3: 1.0, 4: 1.0}

# ======================= 검 종류 =======================
def sword(m, pal, el, tier):
    xc = 32
    blade(m, el, xc, 48, 3, 4.4, th=1.8, inlay=tier >= 3 and el in GLOWY)
    guard(m, pal, el, xc, 49.5, 22, 1.25, tier)
    gripwrap(m, xc, 51, 58, 1.6)
    ring(m, xc, 51.2, 1.8, 0.7); ring(m, xc, 57.8, 1.8, 0.7)
    pommel(m, pal, xc, 58.2, 1.05, 0, tier >= 2)

def dagger(m, pal, el, tier):
    xc = 32
    blade(m, el, xc, 46, 14, 4.0, th=1.7, tip=0.3, fuller=0.5, inlay=tier >= 3 and el in GLOWY)
    guard(m, pal, el, xc, 47.5, 16, 1.0, tier)
    gripwrap(m, xc, 49, 56.5, 1.45)
    ring(m, xc, 49.2, 1.65, 0.6); ring(m, xc, 56.3, 1.65, 0.6)
    pommel(m, pal, xc, 56.6, 0.9, 2, tier >= 2)

def greatsword(m, pal, el, tier):
    xc = 32
    blade(m, el, xc, 47, 1, 7.2, th=2.4, tip=0.16, fuller=0.7, ricasso=0.1, inlay=tier >= 3 and el in GLOWY)
    for sd in (-1, 1):   # 리카소 위 작은 돌기(패링 러그)
        lathe(m, [(41.8, 0.0), (42.2, 0.7), (43.0, 0.0)], "fit", 10, (xc + sd * 7.2, 0, 0)) if False else None
        sweep(m, [(xc + sd * 6.0, 42.4, 0), (xc + sd * 8.6, 41.6, 0), (xc + sd * 9.6, 40.6, 0)], circle_sec(lambda t: 0.75 - 0.5 * t, 10, 0.6), "fit")
    guard(m, pal, el, xc, 48.5, 32, 1.7, tier)
    gripwrap(m, xc, 50.5, 59, 1.9, pitch=1.6)
    ring(m, xc, 50.7, 2.15, 0.9); ring(m, xc, 54.8, 2.1, 0.7); ring(m, xc, 58.8, 2.15, 0.9)
    pommel(m, pal, xc, 59.2, 1.3, 1, tier >= 2)
    if tier >= 2:   # 날 위 보석
        for gy, r in ((40, 1.5), (33, 1.1)):
            gem(m, (xc, gy, 0.75), r, "gem", axis="z", depth=0.6); gem(m, (xc, gy, -0.75), r, "gem", axis="-z", depth=0.6)

# ======================= 창 =======================
def spear_head_prof(el, t, w):
    """창날: 잎사귀형 기본 + 속성별 변형"""
    base = w * (0.25 + 1.0 * math.sin(math.pi * min(1, t * 1.15)) ** 0.8) * (1 - 0.15 * t)
    if el == "fire": return 0.6 * math.sin(t * 9), base * (1 + 0.1 * math.sin(t * 16))
    if el == "water": return 2.0 * t * t, base * 0.9
    if el == "wind": return 1.6 * t ** 1.6, base * 0.75
    if el == "dark": return 0.0, base + (0.5 * ((t * 9) % 1.0) ** 2 if t < 0.75 else 0)
    if el == "light": return 0.0, base * 1.1
    if el == "grass": return 0.0, w * 1.3 * max(0.15, math.sin(math.pi * (0.06 + 0.94 * t))) ** 0.7
    return 0.0, base

def spear(m, pal, el, tier):
    xc = 32
    # 자루: 나무 (살짝 가늘어짐)
    lathe(m, [(19.5, 1.3), (30, 1.36), (45, 1.42), (60.2, 1.36)], "wood", 18, (xc, 0, 0))
    gripwrap(m, xc, 40.2, 51.8, 1.5, pitch=1.2, seg=18)
    for y in (30.5, 39.5, 52.3): ring(m, xc, y, 1.75, 0.9)
    # 물미(아래 쇠끝)
    lathe(m, [(59.6, 1.5), (60.0, 1.7), (61.6, 1.7), (62.2, 1.3), (64.0, 0.0)], "fit", 18, (xc, 0, 0))
    # 투겁(날을 끼우는 소켓) + 목깃
    lathe(m, [(24.5, 1.45), (23.4, 1.8), (21.5, 1.6), (19.4, 1.25), (18.4, 0.9)], "fit", 18, (xc, 0, 0))
    ring(m, xc, 22.6, 2.05, 0.8, "gold")
    blade(m, el, xc, 19.0, 1.0, 3.5, th=1.9, tip=0.36, fuller=0.0, rib=True, prof=spear_head_prof, n=56)
    if tier >= 2:
        gem(m, (xc, 21.8, 1.9), 1.15, "gem", axis="z"); gem(m, (xc, 21.8, -1.9), 1.15, "gem", axis="-z")
        for y in (30.5, 52.3): gem(m, (xc, y, 1.7), 0.75, "gem", axis="z", depth=0.6)
    if tier >= 3:   # 소켓 날개
        for sd in (-1, 1):
            sec = lambda i, t: [(math.cos(2 * math.pi * k / 12) * (0.95 - 0.7 * t), math.sin(2 * math.pi * k / 12) * (0.95 - 0.7 * t) * 0.35) for k in range(12)]
            sweep(m, [(xc + sd * 1.6, 21.0, 0), (xc + sd * 4.2, 19.6, 0), (xc + sd * 6.6, 17.0, 0), (xc + sd * 7.4, 15.4, 0)], sec, "fit", fixedN=(0, 1, 0))
    # 술 장식 (끈 다발)
    for k in range(6):
        a = math.pi * 2 * k / 6
        ox, oz = math.cos(a) * 1.0, math.sin(a) * 1.0
        tube(m, [(xc + ox, 23.4, oz), (xc + ox * 1.45, 25.5, oz * 1.45), (xc + ox * 1.6, 28.0 + (k % 2) * 0.8, oz * 1.6)], lambda t: 0.36 * (1 - 0.4 * t), "cloth", seg=8)
    if tier >= 4:
        sweep(m, [(xc, 17.6, 0), (xc, 6.0, 0)], circle_sec(0.18, 6), "inlay", fixedN=(1, 0, 0)) if False else None


# ======================= 카타나 =======================
def katana_blade(m, el, xc, y_bot, y_top, w, th=1.5, sori=3.6, n=80, mat="steel", glow_line=False):
    """외날 곡도: 칼날(-x 쪽, 얇음) · 시노기 능선 · 칼등(+x, 평평) · 끝(키사키)은 날 쪽이 둥글게 올라가 칼등과 만남"""
    rings = []; attrs = []
    tip = 0.13
    for i in range(n + 1):
        t = i / n
        c = sori * t * t
        hw = w * (1 - 0.28 * t)
        spine_x = c + hw
        if t > 1 - tip:
            k = (t - (1 - tip)) / tip
            hw2 = hw * math.sqrt(max(0.0, 1 - k ** 1.5))
            c = spine_x - hw2 * 1.0 - (hw - hw2) * 0.0 - hw2 * 0.0
            hw = max(hw2, 0.04)
            c = spine_x - hw
        thh = th * (1 - 0.4 * t) / 2
        if t > 1 - tip: thh *= max(0.2, 1 - ((t - (1 - tip)) / tip) ** 1.6 * 0.8)
        y = y_bot + (y_top - y_bot) * t; x = xc + c
        ridge = 0.38            # 시노기: 칼등 쪽 38% 지점
        top = [(-hw, 0.0), (-hw, 0.0), (hw * ridge, thh), (hw * ridge, thh), (hw * 0.92, thh * 0.82), (hw, thh * 0.5)]
        bottom = [(u, -v) for (u, v) in top[::-1]]
        sec = top + bottom
        rings.append([(x + u, y, v) for (u, v) in sec])
        attrs.append([1.0 if abs(u + hw) < 1e-6 else (0.5 if abs(u - hw * ridge) < 1e-6 else 0.0) for (u, v) in sec])
    m.grid(rings, mat, True, True, False, attr=lambda i, j: attrs[i][j])
    if glow_line:   # 빛나는 하몬(물결 무늬) 선
        pts = []
        for i in range(4, int(n * 0.86)):
            t = i / n
            c = sori * t * t; hw = w * (1 - 0.28 * t)
            u = -hw * (0.45 + 0.12 * math.sin(t * 38))
            pts.append((xc + c + u, y_bot + (y_top - y_bot) * t, 0.0))
        for zz in (1, -1):
            q = [(a, b, zz * (th * (1 - 0.4 * ((b - y_bot) / (y_top - y_bot))) / 2) * 0.55) for a, b, _ in pts]
            tube(m, q, 0.16, "glow", seg=6)

def katana(m, pal, el, tier):
    xc = 32
    katana_blade(m, el, xc, 44.0, 2.5, 2.3, glow_line=tier >= 3 and el in GLOWY)
    # 하바키 (칼날 밑동 금 고리)
    superbox(m, (xc + 0.1, 45.0, 0), (5.0, 2.2, 2.2), "gold", e=0.35)
    # 츠바 (둥근 날밑) — 속성마다 모양
    R = {"electric": 4.6, "fire": 5.0, "water": 5.2, "grass": 4.8, "wind": 4.4, "dark": 5.0, "light": 5.4}[el]
    def tsuba_r(th, y, rr):
        if el == "fire": return rr * (1 + 0.08 * math.sin(th * 7))
        if el == "grass": return rr * (0.88 + 0.12 * abs(math.cos(th * 2.5)))
        if el == "electric": return rr * (0.92 + 0.08 * (1 if int(th / (math.pi / 4)) % 2 else -1))
        if el == "wind": return rr * (0.9 + 0.1 * math.cos(th * 3))
        return rr
    lathe(m, [(46.4, 0.0), (46.4, R * 0.96), (46.6, R), (47.6, R), (47.8, R * 0.96), (47.8, 0.0)], "fit", 40, (xc, 0, 0), rfn=tsuba_r, ovalz=0.8)
    torus(m, (xc, 47.1, 0), R * 0.62, 0.22, "gold", 30, 6, axis="y") if False else None
    # 츠카 (손잡이): 상어가죽 위에 끈을 마름모로 감음
    prof = [(48.2 + (60.0 - 48.2) * k / 60, 1.7 * (1 + 0.05 * math.sin(math.pi * k / 60))) for k in range(61)]
    def diamond(th, y, rr):
        a = (y / 1.3 + th / (2 * math.pi) * 2) % 1.0; b = (y / 1.3 - th / (2 * math.pi) * 2) % 1.0
        g = min(abs(math.sin(math.pi * a)), abs(math.sin(math.pi * b)))
        return rr * (0.86 + 0.14 * g ** 0.4)
    lathe(m, prof, "cloth", 32, (xc, 0, 0), rfn=diamond, ovalz=0.74)
    ring(m, xc, 48.1, 1.85, 0.7, "gold", oval=0.75)
    lathe(m, [(60.0, 1.8), (61.0, 1.8), (61.6, 1.4), (61.9, 0.0)], "gold", 20, (xc, 0, 0), ovalz=0.75)   # 카시라
    for sd in (-1, 1): superbox(m, (xc, 53.5 + sd * 0.0, sd * 1.25), (1.4, 2.4, 0.5), "gold", e=0.4)    # 메누키
    if tier >= 2:
        gem(m, (xc, 47.1, 0.9), 0.8, "gem", axis="z", depth=0.6); gem(m, (xc, 47.1, -0.9), 0.8, "gem", axis="-z", depth=0.6)
        gem(m, (xc, 61.0, 1.35), 0.7, "gem", axis="z", depth=0.6)
    if tier >= 3:   # 사게오 (매듭 끈)
        tube(m, [(xc, 60.8, 0), (xc + 1.8, 62.6, 0.4), (xc + 3.2, 63.6, 0.2)], lambda t: 0.4 * (1 - 0.4 * t), "cloth", seg=8)
        tube(m, [(xc, 60.8, 0), (xc - 1.0, 62.8, -0.3), (xc - 0.6, 63.8, -0.2)], lambda t: 0.4 * (1 - 0.4 * t), "cloth", seg=8)
    if tier >= 4:   # 날밑 테두리에 빛나는 고리
        torus(m, (xc, 47.1, 0), R * 1.02, 0.28, "glow", 40, 6, axis="y")

# ======================= 망치 =======================
def hammer(m, pal, el, tier):
    xc = 32
    lathe(m, [(21, 1.35), (40, 1.45), (60.5, 1.5)], "wood", 18, (xc, 0, 0))
    gripwrap(m, xc, 41, 58.8, 1.6, pitch=1.4)
    ring(m, xc, 59.4, 1.9, 1.2, "fit")
    lathe(m, [(60.0, 1.9), (61.4, 1.9), (62.6, 1.2), (62.9, 0.0)], "fit", 18, (xc, 0, 0))
    S = 1.25; y = 14
    # 랑겟: 머리에서 자루로 내려오는 쇠띠
    for sd in (-1, 1): superbox(m, (xc, y + 10, sd * 1.35), (2.2, 10, 0.5), "fit", e=0.5)
    if el == "dark":   # 철퇴 (가시 달린 쇠공)
        sphere(m, (xc, y, 0), 8.0, "steel_dark", 28, 16)
        for k in range(14):
            phi = math.acos(1 - 2 * (k + 0.5) / 14); th = math.pi * (1 + 5 ** 0.5) * k
            d = np.array([math.sin(phi) * math.cos(th), math.cos(phi), math.sin(phi) * math.sin(th)])
            base = np.array([xc, y, 0]) + d * 7.2; tipp = np.array([xc, y, 0]) + d * 12.0
            sweep(m, [tuple(base), tuple(base + (tipp - base) * 0.5), tuple(tipp)], circle_sec(lambda t: 1.6 * (1 - t) + 0.02, 10), "steel", cap1=False)
        gem(m, (xc, y, 7.6), 2.6, "gem", axis="z"); gem(m, (xc, y, -7.6), 2.6, "gem", axis="-z")
        return
    W, H = (24, 13) if el != "wind" else (20, 10.5)
    W *= S; H *= S
    wood_head = el == "grass"
    body = "wood" if wood_head else "steel_dark"
    if el == "water":   # 가운데 몸통 + 종 모양으로 퍼지는 양쪽 타격면
        superbox(m, (xc, y, 0), (9 * S, 15 * S, 9 * S), "steel_dark", e=0.3)
        for sd in (-1, 1):
            prof = [(0, 3.4), (3, 3.0), (6.5, 4.8), (8.4, 5.6), (9.6, 5.6), (10.0, 0.0)]
            mm = Mesh(); lathe(mm, [(a, r) for a, r in prof], "steel", 26, (0, 0, 0))
            mm.transform(lambda q, sd=sd: np.array([xc + sd * (4.5 * S + q[1] * S * 0.5), y + q[2], q[0]]))
            m.merge(mm)
        gem(m, (xc, y, 4.6 * S), 3.0, "gem", axis="z"); gem(m, (xc, y, -4.6 * S), 3.0, "gem", axis="-z")
        return
    superbox(m, (xc, y, 0), (W - 4, H, H * 0.86), body, e=0.22)
    for sd in (-1, 1):   # 타격면 (두꺼운 쇠판) + 테
        superbox(m, (xc + sd * (W / 2 - 2.4), y, 0), (4.8, H + 1.6, H * 0.86 + 1.6), "fit" if not wood_head else "iron", e=0.2)
        superbox(m, (xc + sd * (W / 2 + 0.2), y, 0), (1.4, H - 1.0, H * 0.86 - 1.0), "steel", e=0.35)
        for yy in (-H / 2 + 1.6, H / 2 - 1.6):
            for zz in (-H * 0.43 + 0.2, H * 0.43 - 0.2):
                sphere(m, (xc + sd * (W / 2 - 4.6), y + yy, zz), 0.55, "gold", 10, 6)
    if tier >= 2:   # 위 가시
        lathe(m, [(y - H / 2 + 0.3, 1.8), (y - H / 2 - 1.0, 1.4), (y - H / 2 - 5.5, 0.0)], "steel", 16, (xc, 0, 0), cap1=False)
    if el == "fire":
        for k in range(4):
            x0 = xc - 9 + k * 6
            sweep(m, [(x0, y - H / 2 + 0.5, 0), (x0 + 0.8, y - H / 2 - 3, 0), (x0 + 2.4, y - H / 2 - 6 - (k % 2) * 2, 0)], circle_sec(lambda t: 1.4 * (1 - t) + 0.03, 10, 0.6), "glow", cap1=False)
    elif el == "electric":
        pts = [(xc - 2, y - H / 2 - 4), (xc + 2, y - 3), (xc - 2, y + 1), (xc + 3, y + H / 2 + 3)]
        for zz in (H * 0.43 + 0.15, -H * 0.43 - 0.15):
            sweep(m, [(px, py, zz) for px, py in pts], circle_sec(0.55, 8), "glow")
    elif el == "grass":
        for k in range(5): sphere(m, (xc - 9 + k * 4.5, y - H / 2, (k % 2 - 0.5) * 3), 2.1, "paint", 14, 8)
        for sd in (-1, 1): sphere(m, (xc + sd * 5, y - H / 2 - 1.6, 0), 1.2, "glow", 12, 8)
    elif el == "wind":
        for sd in (-1, 1):
            for k in range(3):
                a = math.radians(-20 - k * 24); L = 9 * (1 - k * 0.15)
                sec = lambda i, t: [(math.cos(2 * math.pi * q / 12) * (1.6 - 1.2 * t), math.sin(2 * math.pi * q / 12) * (1.6 - 1.2 * t) * 0.3) for q in range(12)]
                sweep(m, [(xc + sd * W / 2, y, 0), (xc + sd * (W / 2 + math.cos(a) * L * 0.5), y + math.sin(a) * L * 0.5, 0), (xc + sd * (W / 2 + math.cos(a) * L), y + math.sin(a) * L, 0)], sec, "fit", fixedN=(0, 0, 1) if False else (0, 1, 0))
    elif el == "light":
        for zz, ax in ((H * 0.43, "z"), (-H * 0.43, "-z")):
            torus(m, (xc, y, zz + (0.3 if ax == "z" else -0.3)), 4.2, 0.55, "glow", 28, 8, axis="z")
            gem(m, (xc, y, zz), 2.6, "gem", axis=ax, depth=0.7)
    if el not in ("light",):
        gem(m, (xc, y, H * 0.43), 2.6, "gem", axis="z", depth=0.7); gem(m, (xc, y, -H * 0.43), 2.6, "gem", axis="-z", depth=0.7)
    if tier >= 3:   # 양옆 뒤 가시
        for sd in (-1, 1):
            for zz in (-1, 1):
                pass

# ======================= 지팡이 =======================
def staff(m, pal, el, tier):
    xc = 32
    # 자루: 살짝 휘고 가늘어지는 나무
    path = [(xc + 0.25 * math.sin(k * 0.5), 24 + k * 2.4, 0) for k in range(17)]
    sweep(m, path, circle_sec(lambda t: 1.75 - 0.45 * t, 16), "wood")
    # 나선으로 감은 금속선
    helix = [(xc + math.cos(k * 0.55) * 1.85, 25 + k * 0.42, math.sin(k * 0.55) * 1.85) for k in range(86)]
    tube(m, helix, 0.26, "gold", seg=8)
    for y in (27, 44, 58):
        ring(m, xc, y + 0.75, 2.4, 1.6, "gold")
        gem(m, (xc, y + 0.75, 2.4), 0.85, "gem", axis="z", depth=0.6)
    lathe(m, [(62.2, 1.4), (63.0, 1.3), (64.2, 0.0)], "fit", 14, (xc, 0, 0))
    y = 13; S = 1.45
    # 받침 + 발톱(구슬을 감싸는 갈래)
    lathe(m, [(26.5, 1.9), (24.5, 2.6), (22.5, 2.9), (21.0, 2.3), (20.2, 1.6)], "fit", 20, (xc, 0, 0))
    R = 4.3 * S
    sphere(m, (xc, y, 0), R * 0.82, "orb", 30, 18)
    nprong = 4 if el not in ("grass",) else 6
    for k in range(nprong):
        a = 2 * math.pi * k / nprong + math.pi / 4
        pts = []
        for q in range(14):
            t = q / 13
            ang = -math.pi * 0.5 - 0.3 + t * (math.pi * 1.05 if el != "dark" else math.pi * 1.25)
            rr = R * (0.98 + (0.25 if el in ("fire", "dark") else 0.08) * t)
            px = math.cos(ang) * rr; py = -math.sin(ang) * rr
            pts.append((xc + math.cos(a) * px * 1.0 + 0.0, y + py, math.sin(a) * px))
        pts = [(xc + (p[0] - xc), p[1], p[2]) for p in pts]
        mat = "fit" if el not in ("fire",) else "gold"
        tube(m, pts, lambda t: 0.95 - 0.7 * t + 0.02, mat, seg=10, cap1=False)
    if el == "light" or tier >= 3:
        torus(m, (xc, y, 0), R * 1.35, 0.42, "glow", 40, 8, axis="z")
    if el == "water":
        torus(m, (xc, y, 0), R * 1.2, 0.6, "fit", 36, 10, axis="y")
        for k in range(6):
            a = k * math.pi / 3; sphere(m, (xc + math.cos(a) * R * 1.2, y, math.sin(a) * R * 1.2), 0.9, "glow", 12, 8)
    if el == "wind" or el == "light":
        for sd in (-1, 1):
            for k in range(4):
                a = math.radians(-15 - k * 22); L = 10 * (1 - k * 0.14)
                sec = lambda i, t: [(math.cos(2 * math.pi * q / 12) * (1.7 - 1.3 * t), math.sin(2 * math.pi * q / 12) * (1.7 - 1.3 * t) * 0.28) for q in range(12)]
                bx = xc + sd * 3.2
                sweep(m, [(bx, y + 4, -1.2), (bx + sd * math.cos(a) * L * 0.5, y + 4 + math.sin(a) * L * 0.5, -1.6), (bx + sd * math.cos(a) * L, y + 4 + math.sin(a) * L, -2.0)], sec, "gold" if el == "light" else "fit", fixedN=(0, 1, 0))
    if el == "electric":
        for sd in (-1, 1):
            pts = [(xc + sd * 2, y + 6, 0), (xc + sd * 7, y + 1, 0), (xc + sd * 5, y - 2, 0), (xc + sd * 9, y - 8, 0)]
            tube(m, pts, 0.45, "glow", seg=8)
    if el == "grass":
        for k in range(5):
            a = 2 * math.pi * k / 5
            sec = lambda i, t: [(math.cos(2 * math.pi * q / 12) * 1.8 * math.sin(math.pi * max(0.05, t)), math.sin(2 * math.pi * q / 12) * 0.25) for q in range(12)]
            sweep(m, [(xc + math.cos(a) * 2, y + 7, math.sin(a) * 2), (xc + math.cos(a) * 6, y + 6, math.sin(a) * 6), (xc + math.cos(a) * 9, y + 7.5, math.sin(a) * 9)], sec, "paint", fixedN=(0, 1, 0))
    if tier >= 2:   # 떠다니는 작은 수정
        for sd in (-1, 1): gem(m, (xc + sd * 11, 18, 0), 1.4, "orb", axis="z")

# ======================= 낫 =======================
def scythe(m, pal, el, tier):
    xc = 38
    shaft = [(xc + 0.6 * math.sin(k / 12 * 2.2) - 0.06 * k, 9 + k * 4.4, 0) for k in range(13)]
    sweep(m, shaft, circle_sec(lambda t: 1.65 - 0.2 * t, 16), "wood")
    for y in (28, 46): ring(m, xc + 0.4, y + 0.8, 2.15, 1.6, "gold")
    gripwrap(m, xc + 0.5, 32, 42, 1.85, pitch=1.4, seg=18)
    # 손잡이 돌기 (실제 낫처럼)
    tube(m, [(xc + 1.2, 37, 0), (xc + 3.0, 37.5, 1.2), (xc + 5.5, 38.2, 2.0)], lambda t: 0.85 - 0.15 * t, "wood", seg=12)
    lathe(m, [(61.0, 1.5), (62.0, 1.4), (65.5, 0.0)], "fit", 14, (xc - 0.7, 0, 0))
    # 날: 바깥 호(등, 두꺼움) → 안쪽 호(날, 얇음). 단면은 쐐기형
    OC, R0 = (xc + 1, 40), 28
    rings = []; attrs = []
    n = 60
    for i in range(n + 1):
        t = i / n
        a = math.radians(276 - 112 * t)
        w = 9.0 * (1 - t) ** 0.85 + 0.3
        thk = 1.25 * (1 - 0.75 * t) + 0.12
        ca, sa = math.cos(a), math.sin(a)
        def P(rr, z): return (OC[0] + ca * rr, OC[1] + sa * rr, z)
        spine = R0; edge = R0 - w; bev = R0 - w * 0.72
        sec = [P(spine, thk * 0.6), P(spine - 0.4, thk), P(bev, thk * 0.75), P(bev, thk * 0.75), P(edge, 0.0), P(edge, 0.0),
               P(bev, -thk * 0.75), P(bev, -thk * 0.75), P(spine - 0.4, -thk), P(spine, -thk * 0.6)]
        rings.append(sec); attrs.append([0, 0, 0.45, 0.45, 1, 1, 0.45, 0.45, 0, 0])
    m.grid(rings, "steel", True, True, True, attr=lambda i, j: attrs[i][j])
    if tier >= 3 or el in GLOWY:   # 날 가까이 빛나는 홈
        pts = []
        for i in range(4, 50):
            t = i / n; a = math.radians(276 - 112 * t); w = 9.0 * (1 - t) ** 0.85 + 0.3
            pts.append((OC[0] + math.cos(a) * (R0 - w * 0.45), OC[1] + math.sin(a) * (R0 - w * 0.45), 0))
        for zz in (1, -1):
            sweep(m, [(p[0], p[1], zz * (1.25 * (1 - 0.75 * (k / 60 + 4 / 60)) * 0.78)) for k, p in enumerate(pts)], circle_sec(0.32, 6, 0.4), "inlay")
    # 날과 자루를 잇는 쇠 받침 + 뒤 가시
    superbox(m, (xc + 0.3, 14.5, 0), (6.4, 8.5, 4.2), "fit", e=0.3)
    sweep(m, [(xc + 3, 12, 0), (xc + 7, 8.5, 0), (xc + 11, 5, 0)], circle_sec(lambda t: 1.3 * (1 - t) + 0.03, 10, 0.6), "steel", cap1=False)
    gem(m, (xc + 0.3, 14.5, 2.15), 1.6, "gem", axis="z"); gem(m, (xc + 0.3, 14.5, -2.15), 1.6, "gem", axis="-z")
    if el == "dark":
        for k in range(6):
            t = 0.08 + k * 0.13; a = math.radians(276 - 112 * t)
            p0 = (OC[0] + math.cos(a) * (R0 + 0.2), OC[1] + math.sin(a) * (R0 + 0.2), 0)
            p1 = (OC[0] + math.cos(a + 0.05) * (R0 + 3.2), OC[1] + math.sin(a + 0.05) * (R0 + 3.2), 0)
            sweep(m, [p0, ((p0[0] + p1[0]) / 2, (p0[1] + p1[1]) / 2, 0), p1], circle_sec(lambda t: 0.8 * (1 - t) + 0.02, 8, 0.5), "steel_dark", cap1=False)

# ======================= 활 =======================
PULL_DX = (3.5, 8.0, 12.5)
def bow(m, pal, el, tier, pull=-1):
    cx, cy, R = 54, 32, 33
    d = (0, 2.5, 5.5, 9.0)[pull + 1]
    R2 = R * math.sin(math.radians(42)) / math.sin(math.radians(42 + d)); cx2 = cx - R + R2
    def pt(a, r=R):
        am = 180 + (a - 180) * (42 + d) / 42
        return (cx2 + math.cos(math.radians(am)) * (r - R + R2), cy + math.sin(math.radians(am)) * (r - R + R2))
    # 활대: 가운데 두껍고 끝으로 갈수록 얇은 타원 단면 (층을 붙인 활)
    path = [(pt(a)[0], pt(a)[1], 0) for a in np.linspace(138, 222, 50)]
    def sec(i, t):
        q = abs(t - 0.5) * 2
        w = 2.3 - 1.35 * q; dz = 1.5 - 0.7 * q
        if q < 0.16: w += 0.9; dz += 0.5   # 손잡이 부분(라이저)
        return [(math.cos(2 * math.pi * k / 14) * w, math.sin(2 * math.pi * k / 14) * dz) for k in range(14)]
    sweep(m, path, sec, "paint", fixedN=(0, 0, 1))
    top, bot = pt(222), pt(138)
    gx, gy = pt(180)
    # 손잡이 가죽 감개 (활대를 따라)
    gp = [(pt(a)[0], pt(a)[1], 0) for a in np.linspace(171, 189, 14)]
    sweep(m, gp, circle_sec(lambda t: 2.2, 14, 1.25), "leather", fixedN=(0, 0, 1))
    for a in (170.5, 189.5):
        p = pt(a); torus(m, (p[0], p[1], 0), 0.01, 0.01, "gold", 4, 4) if False else None
    # 젖혀진 끝 + 끝 장식
    tips = []
    for sgn, e in ((-1, top), (1, bot)):
        p1 = (e[0] + 2.5, e[1] + sgn * 3, 0); p2 = (e[0] + 5, e[1] + sgn * 5, 0)
        tube(m, [(e[0], e[1], 0), p1, p2], lambda t: 0.85 - 0.35 * t, "fit", seg=10)
        gem(m, p2, 1.4, "gem", axis="z", depth=0.8)
        tips.append((e[0] + 3.5, e[1] + sgn * 3.0))
    gem(m, (gx - 2.8, gy, 1.8), 1.8, "gem", axis="z") if tier >= 2 else None
    # 속성 장식
    if el in ("wind", "light"):
        for a, up in ((158, False), (202, True)):
            x, y = pt(a, R + 1.5)
            for k in range(3):
                aa = math.radians((20 + k * 22) * (-1 if up else 1)); L = 8 * (1 - k * 0.15)
                s2 = lambda i, t: [(math.cos(2 * math.pi * q / 12) * (1.4 - 1.0 * t), math.sin(2 * math.pi * q / 12) * (1.4 - 1.0 * t) * 0.3) for q in range(12)]
                sweep(m, [(x, y, 0), (x - math.cos(aa) * L * 0.5, y + math.sin(aa) * L * 0.5, 0), (x - math.cos(aa) * L, y + math.sin(aa) * L, 0)], s2, "gold" if el == "light" else "fit", fixedN=(0, 0, 1))
    elif el == "fire":
        for a in (152, 166, 194, 208):
            x, y = pt(a, R + 1.2)
            sweep(m, [(x, y, 0), (x - 2.5, y, 0), (x - 4.8, y + (0.6 if a < 180 else -0.6), 0)], circle_sec(lambda t: 1.0 * (1 - t) + 0.02, 8, 0.5), "glow", cap1=False)
    elif el == "dark":
        for a in (150, 162, 198, 210):
            x, y = pt(a, R + 1.2)
            sweep(m, [(x, y, 0), (x - 2, y + (0.7 if a < 180 else -0.7), 0), (x - 4, y + (1.5 if a < 180 else -1.5), 0)], circle_sec(lambda t: 0.8 * (1 - t) + 0.02, 8, 0.6), "steel_dark", cap1=False)
    elif el == "electric":
        for a in (160, 200):
            x, y = pt(a, R + 1)
            tube(m, [(x, y, 0), (x - 3, y + 1.5, 0), (x - 1.5, y + 3, 0), (x - 5, y + 5, 0)], 0.4, "glow", seg=8)
    elif el == "grass":
        for a in (156, 204):
            x, y = pt(a, R + 1.2)
            s3 = lambda i, t: [(math.cos(2 * math.pi * q / 12) * 1.8 * math.sin(math.pi * max(0.05, t)), math.sin(2 * math.pi * q / 12) * 0.25) for q in range(12)]
            sweep(m, [(x, y, 0), (x - 3, y - 1.2, 0), (x - 6, y + 0.6, 0)], s3, "glow", fixedN=(0, 0, 1))
    else:
        for a in (155, 205):
            x, y = pt(a, R + 1.5); sphere(m, (x - 1.5, y, 0), 1.3, "glow", 12, 8)
    # 시위 + 화살
    a, b = tips[0], tips[1]
    my = (a[1] + b[1]) / 2
    if pull < 0:
        tube(m, [(a[0], a[1], 0), ((a[0] + b[0]) / 2, my, 0), (b[0], b[1], 0)], 0.28, "string", seg=6)
        return
    nx = max(a[0], b[0]) + PULL_DX[pull]
    tube(m, [(a[0], a[1], 0), (nx, my, 0)], 0.28, "string", seg=6)
    tube(m, [(nx, my, 0), (b[0], b[1], 0)], 0.28, "string", seg=6)
    L = 33; tip = nx - L
    tube(m, [(nx - 0.4, my, 0), (tip + 3.6, my, 0)], 0.5, "wood_light", seg=8)
    lathe(m, [(0, 0), (0, 0)], "gold", 4) if False else None
    # 화살촉 (넓적한 마름모)
    hm = Mesh(); blade(hm, "electric", 0, 0, -4.6, 1.5, th=0.9, tip=0.6, fuller=0.0, rib=True, n=10)
    hm.transform(lambda q: np.array([tip + 3.6 + q[1], my + (q[0] - 0) * 1.0, q[2]]))
    for i, mt in enumerate(hm.M): hm.M[i] = "glow" if el in GLOWY else "steel"
    m.merge(hm)
    for sd in (-1, 1):   # 깃
        extrude(m, [(nx - 1.0, my), (nx - 2.0, my + sd * 2.4), (nx - 6.8, my + sd * 2.2), (nx - 6.0, my)], -0.12, 0.12, "feather")

# ======================= 방패 =======================
def shield(m, pal, el, tier):
    xc = 32
    roundsh = el in ("water", "wind")
    if roundsh:
        outline = [(xc + math.cos(2 * math.pi * k / 48) * 23, 32 + math.sin(2 * math.pi * k / 48) * 23) for k in range(48)]
    else:
        outline = []
        def seg(p, q, n):
            for k in range(n): outline.append((p[0] + (q[0] - p[0]) * k / n, p[1] + (q[1] - p[1]) * k / n))
        def bez(p0, c, p1, n):
            for k in range(n):
                t = k / n; outline.append(((1 - t) ** 2 * p0[0] + 2 * (1 - t) * t * c[0] + t * t * p1[0], (1 - t) ** 2 * p0[1] + 2 * (1 - t) * t * c[1] + t * t * p1[1]))
        seg((xc - 22, 10), (xc + 22, 10), 16)
        seg((xc + 22, 10), (xc + 22, 30), 8)
        bez((xc + 22, 30), (xc + 21, 49), (xc, 58), 16)
        bez((xc, 58), (xc - 21, 49), (xc - 22, 30), 16)
        seg((xc - 22, 30), (xc - 22, 10), 8)
    bulge = lambda x, y: 2.6 * (1 - ((x - xc) / 24) ** 2) + (0.8 * (1 - ((y - 34) / 26) ** 2) if not roundsh else 1.6 * (1 - ((y - 32) / 24) ** 2))
    extrude(m, outline, -0.9, 0.9, "paint", zfn=bulge, side_mat="fit")
    # 테두리 (금속 관)
    loop = outline + [outline[0]]
    sweep(m, [(x, y, bulge(x, y)) for x, y in loop], circle_sec(1.15, 10, 1.3), "gold", cap0=False, cap1=False)
    # 문장 (앞면에 도드라지게)
    zf = lambda x, y: bulge(x, y) + 0.9
    def relief(pts, mat, h=0.6): extrude(m, pts, 0.0, h, mat, zfn=zf)
    if el == "fire":
        for k in range(3): relief([(xc - 7 + k * 7, 40), (xc - 5 + k * 7, 22 - (k % 2) * 6), (xc - 1 + k * 7, 40)], "glow")
    elif el == "electric":
        relief([(xc + 4, 15), (xc - 5, 31), (xc + 1, 31), (xc - 4, 47), (xc + 6, 28), (xc, 28)], "glow")
    elif el == "water":
        for r in (6, 11):
            pts = [(xc + math.cos(math.radians(a)) * r, 32 + math.sin(math.radians(a)) * r) for a in range(200, 520, 12)]
            sweep(m, [(x, y, zf(x, y) + 0.3) for x, y in pts], circle_sec(0.8, 8, 0.6), "glow")
        sphere(m, (xc, 32, zf(xc, 32) + 0.5), 4.2, "steel", 24, 12, sz=0.45)
        gem(m, (xc, 32, zf(xc, 32) + 1.7), 2.4, "gem", axis="z")
    elif el == "grass":
        relief([(xc, 16), (xc + 8, 30), (xc, 46), (xc - 8, 30)], "paint", 0.8)
        sweep(m, [(xc, 18, zf(xc, 18) + 0.8), (xc, 44, zf(xc, 44) + 0.8)], circle_sec(0.5, 6), "wood")
        sphere(m, (xc, 30, zf(xc, 30) + 1.0), 2.2, "glow", 14, 8, sz=0.5)
    elif el == "wind":
        for k in range(3):
            pts = [(xc + math.cos(math.radians(a)) * (6 + k * 4), 32 + math.sin(math.radians(a)) * (6 + k * 4)) for a in range(k * 60, k * 60 + 200, 10)]
            sweep(m, [(x, y, zf(x, y) + 0.3) for x, y in pts], circle_sec(0.8, 8, 0.6), "glow" if k == 0 else "fit")
        sphere(m, (xc, 32, zf(xc, 32) + 0.5), 3.4, "steel", 20, 10, sz=0.5)
    elif el == "dark":
        for sd in (-1, 1): relief([(xc, 26), (xc + sd * 14, 20), (xc + sd * 10, 28), (xc + sd * 14, 34), (xc, 32)], "steel_dark", 0.8)
        gem(m, (xc, 29, zf(xc, 29) + 1.0), 3.0, "gem", axis="z")
    else:
        relief([(xc - 1.6, 16), (xc + 1.6, 16), (xc + 1.6, 48), (xc - 1.6, 48)], "glow")
        relief([(xc - 9, 24), (xc + 9, 24), (xc + 9, 27.2), (xc - 9, 27.2)], "glow")
        gem(m, (xc, 25.6, zf(xc, 25.6) + 0.9), 2.6, "gem", axis="z")
    for (x, y) in ((xc - 18, 14), (xc + 18, 14), (xc - 18, 30), (xc + 18, 30), (xc - 9, 44), (xc + 9, 44)):
        if roundsh and math.hypot(x - xc, y - 32) > 21: continue
        sphere(m, (x, y, zf(x, y) - 0.2), 0.9, "gold", 10, 6, sz=0.6)
    # 뒤쪽 손잡이 끈
    tube(m, [(xc - 8, 32, -bulge(xc - 8, 32) * 0 - 0.9), (xc, 32, -3.2), (xc + 8, 32, -0.9)], 0.9, "leather", seg=10)

# ======================= 마법서 =======================
def book(m, pal, el, tier):
    xc = 32; yt, yb = 20, 46
    ang = math.radians(16)   # 펼친 표지가 앞으로 살짝 접힌 각도
    def cover(sd):
        mm = Mesh()
        superbox(mm, (13.0, (yt + yb) / 2, 0), (26.5, yb - yt + 3, 1.3), "cover", e=0.12)
        for (x, y) in ((25.2, yt - 0.6), (25.2, yb + 0.6)): pass
        for (x, y) in ((1.2, yt - 0.4), (1.2, yb + 0.4)):
            superbox(mm, (24.6, y, 0), (3.6, 3.6, 2.0), "gold", e=0.3)
        mm.transform(lambda q: np.array([xc + sd * (q[0] * math.cos(ang)), q[1], -q[0] * math.sin(ang) - 0.65]))
        m.merge(mm)
    for sd in (-1, 1): cover(sd)
    # 책등 (둥근)
    sweep(m, [(xc, yt - 1.2, -1.6), (xc, yb + 1.2, -1.6)], lambda i, t: [(math.cos(math.pi * (0.5 + k / 12)) * 1.6, math.sin(math.pi * (0.5 + k / 12)) * 1.6) for k in range(13)], "cover", fixedN=(1, 0, 0))
    # 페이지 묶음: 위면이 책등 쪽으로 말려 들어가는 곡면
    for sd in (-1, 1):
        rings = []; attrs = []
        nx_ = 22
        for i in range(nx_ + 1):
            u = i / nx_
            X = 0.4 + 21.5 * u
            lift = 2.6 * math.sin(math.pi * min(1, u * 1.4)) ** 0.7 * (1 - 0.35 * u)
            base_z = -X * math.sin(ang) + 0.2
            xx = xc + sd * X * math.cos(ang)
            ring_ = []
            ring_.append((xx, yt + 1.0, base_z)); ring_.append((xx, yt + 1.0, base_z + lift))
            ring_.append((xx, yb - 1.0, base_z + lift)); ring_.append((xx, yb - 1.0, base_z))
            rings.append(ring_)
        m.grid(rings, "paper", True, True, True, attr=lambda i, j: 0.0)
        # 글줄 (얇은 홈선 대신 어두운 선)
        for k in range(6):
            yy = yt + 4 + k * 3.4
            pts = []
            for i in range(3, 20):
                u = i / nx_; X = 0.4 + 21.5 * u
                lift = 2.6 * math.sin(math.pi * min(1, u * 1.4)) ** 0.7 * (1 - 0.35 * u)
                pts.append((xc + sd * X * math.cos(ang), yy, -X * math.sin(ang) + 0.2 + lift + 0.06))
            if sd < 0: sweep(m, pts, circle_sec(0.18, 4, 0.3), "fit")
    # 오른쪽 페이지 위 문장(빛나는 원 + 보석), 왼쪽 원
    px = xc + 13 * math.cos(ang); pz = -13 * math.sin(ang) + 0.2 + 2.6 * math.sin(math.pi * min(1, 13 / 21.5 * 1.4)) ** 0.7 * (1 - 0.35 * 13 / 21.5) + 0.3
    torus(m, (px, 32, pz), 4.6, 0.45, "glow", 36, 8, axis="z")
    gem(m, (px, 32, pz + 0.3), 2.2, "gem", axis="z")
    # 책갈피 끈
    extrude(m, [(xc - 1.1, 44), (xc + 1.1, 44), (xc + 1.1, 54), (xc, 52.4), (xc - 1.1, 54)], -0.12, 0.12, "cloth", zfn=lambda x, y: 0.4)
    if tier >= 2:
        for k in range(3): superbox(m, (xc - 16.8 + k * 4, 14.2 - k * 3, 2 + k), (2.2, 2.2, 0.6), "glow", e=0.5)
    if tier >= 3:
        for sd in (-1, 1):
            for k in range(3):
                aa = math.radians(-20 - k * 22); L = 9 * (1 - k * 0.15)
                s2 = lambda i, t: [(math.cos(2 * math.pi * q / 12) * (1.5 - 1.1 * t), math.sin(2 * math.pi * q / 12) * (1.5 - 1.1 * t) * 0.3) for q in range(12)]
                bx = xc + sd * 25.5 * math.cos(ang); bz = -25.5 * math.sin(ang)
                sweep(m, [(bx, 30, bz), (bx + sd * math.cos(aa) * L * 0.5, 30 + math.sin(aa) * L * 0.5, bz), (bx + sd * math.cos(aa) * L, 30 + math.sin(aa) * L, bz)], s2, "gold", fixedN=(0, 0, 1))
    if tier >= 4:
        torus(m, (xc, 18, 2), 10, 0.5, "glow", 30, 8, axis="z", arc=(200, 340))

# ======================= 나무 무기 =======================
def wood(m, pal, wt, pull=-1):
    xc = 32
    def wrap(y0, y1, r): gripwrap(m, xc, y0, y1, r, mat="rope", pitch=1.0, seg=16)
    if wt in ("sword", "greatsword", "dagger"):
        top, bot, w = {"sword": (6, 48, 3.8), "greatsword": (3, 46, 6.2), "dagger": (16, 46, 3.2)}[wt]
        prof = lambda el, t, ww: (0.0, ww)
        blade(m, "wood", xc, bot, top, w, th=2.2, tip=min(0.25, w * 1.8 / (bot - top)), fuller=0, rib=False, prof=prof, n=30)
        for i in range(len(m.M)): m.M[i] = "wood_light"
        superbox(m, (xc, bot + 1.3, 0), (2 * w + 8, 2.6, 3.0), "wood", e=0.35)
        lathe(m, [(bot + 2.6, 1.6), (bot + 12, 1.7)], "wood", 16, (xc, 0, 0)); wrap(bot + 3, bot + 11, 1.75)
        sphere(m, (xc, bot + 13, 0), 2.2, "wood", 16, 10)
    elif wt == "staff":
        path = [(xc + (1 if k % 2 else -1) * 0.8 * math.sin(k * 0.3), 62 - k * 3.2, 0) for k in range(16)]
        sweep(m, path, circle_sec(lambda t: 1.6 - 0.2 * t, 14), "wood")
        for sd in (-1, 1): tube(m, [path[-1], (xc + sd * 4, 7, 0), (xc + sd * 6, 1.5, 0)], lambda t: 1.1 - 0.6 * t, "wood", seg=12, cap1=True)
        sphere(m, (xc, 7.5, 0), 3.6, "gem", 22, 12)
        wrap(30, 38, 1.75)
    elif wt == "hammer":
        lathe(m, [(20, 1.6), (62, 1.6)], "wood", 16, (xc, 0, 0)); wrap(48, 58, 1.7)
        superbox(m, (xc, 15, 0), (24, 14, 13), "wood_light", e=0.3)
        for sd in (-1, 1): superbox(m, (xc + sd * 10.5, 15, 0), (3.2, 15.4, 14.2), "iron", e=0.3)
    elif wt == "shield":
        outline = [(xc + math.cos(2 * math.pi * k / 40) * 22, 32 + math.sin(2 * math.pi * k / 40) * 22) for k in range(40)]
        bul = lambda x, y: 1.4 * (1 - ((x - xc) / 23) ** 2)
        extrude(m, outline, -1.0, 1.0, "wood_light", zfn=bul, side_mat="wood")
        for yy in (21.5, 42.5): superbox(m, (xc, yy, bul(xc, yy) + 1.0), (40, 3, 0.8), "iron", e=0.4)
        sphere(m, (xc, 32, bul(xc, 32) + 1.0), 4.5, "iron", 20, 10, sz=0.5)
    elif wt == "book":
        superbox(m, (xc, 33, 0), (48, 26, 6), "leather", e=0.15)
        superbox(m, (xc + 1.2, 33, 0), (46, 24.6, 4.6), "paper", e=0.1)
    elif wt == "scythe":
        sweep(m, [(38, 8, 0), (39, 30, 0), (38, 50, 0), (37, 62, 0)], circle_sec(1.5, 14), "wood"); 
        gripwrap(m, 38.6, 30, 40, 1.65, mat="rope", pitch=1.0, seg=16)
        rings = []
        for i in range(31):
            t = i / 30; a = math.radians(276 - 112 * t); w = 8 * (1 - t) ** 0.85 + 0.3; th = 1.0 * (1 - 0.7 * t) + 0.15
            OC, R0 = (38, 38), 28
            P = lambda rr, z: (OC[0] + math.cos(a) * rr, OC[1] + math.sin(a) * rr, z)
            rings.append([P(R0, th * 0.6), P(R0 - w * 0.7, th * 0.6), P(R0 - w, 0), P(R0 - w * 0.7, -th * 0.6), P(R0, -th * 0.6)])
        m.grid(rings, "iron", True, True, True)
    elif wt == "spear":
        lathe(m, [(20, 1.4), (62, 1.4)], "wood", 16, (xc, 0, 0)); wrap(42, 50, 1.5)
        blade(m, "electric", xc, 21, 4, 3.2, th=1.6, tip=0.6, fuller=0.0, rib=True, n=24, prof=lambda el, t, ww: (0.0, ww * (1 - 0.3 * t)))
        for i in range(len(m.M)):
            if m.M[i] == "steel": m.M[i] = "iron"
        wrap(20, 25, 1.7)
    elif wt == "katana":   # 목검 (보쿠토)
        katana_blade(m, "wood", xc, 46.5, 4.0, 2.4, th=2.0, sori=3.0, n=40, mat="wood_light")
        lathe(m, [(46.2, 0.0), (46.2, 3.6), (47.6, 3.6), (47.6, 0.0)], "wood", 24, (xc, 0, 0), ovalz=0.8)
        lathe(m, [(47.6, 1.6), (60, 1.6), (61, 1.3), (61.4, 0)], "wood", 16, (xc, 0, 0), ovalz=0.75); wrap(49, 59, 1.7)
    elif wt == "gauntlet": wood_gauntlet(m, pal)
    elif wt == "gun": wood_gun(m, pal)
    elif wt == "gun_drum": wood_gun_drum(m, pal)
    elif wt == "bow":
        bow(m, pal, "wood", 1, pull)
    return m

BUILD = {"sword": sword, "dagger": dagger, "greatsword": greatsword, "spear": spear, "katana": katana, "hammer": hammer, "staff": staff,
         "scythe": scythe, "bow": bow, "shield": shield, "book": book, "gauntlet": gauntlet, "gun": gun, "gun_drum": gun_drum}
from timearms import clockhand
BUILD["clockhand"] = clockhand
from dragonarms import fangblade
BUILD["fangblade"] = fangblade
from spacearms import tesseract
BUILD["tesseract"] = tesseract
from aeonarms import aeonkey
BUILD["aeonkey"] = aeonkey
ELS = ["electric", "fire", "water", "grass", "wind", "dark", "light"]

def make(el, wt, tier, pull=-1):
    pal = Palette(el, tier); m = Mesh()
    if el == "wood": wood(m, pal, wt, pull)
    elif wt == "bow": bow(m, pal, el, tier, pull)
    else: BUILD[wt](m, pal, el, tier)
    return m, make_shader(pal), (0.95 if el == "wood" else SCALE[tier])

VOXEL = 1.0   # 블록 크기 (디자인 단위, 2 = 마크 픽셀 하나). 0이면 매끄러운 메쉬 그대로

def _build(arg):
    out, (name, el, wt, tier, pull) = arg
    m, sh, S = make(el, wt, tier, pull)
    if VOXEL: m, sh = blockify(m, sh, VOXEL, wt in ("gauntlet", "gun", "gun_drum"))
    if wt == "gun_drum": name = name.replace("_gun_drum", "_gun") + "_drum"   # fire_gun_t1_drum
    save_wmsh(f"{out}/{name}.wmsh", m, sh, S)
    return len(m.F)

if __name__ == "__main__":
    root = sys.argv[1]; only = sys.argv[2] if len(sys.argv) > 2 else None
    out = f"{root}/src/main/resources/assets/elementalweapons/meshes"; os.makedirs(out, exist_ok=True)
    total = 0
    jobs = []
    for wt in BUILD:
        if only and not (wt == only or only == "gun" and wt == "gun_drum"): continue
        if wt == "fangblade":
            for tier in (1, 2, 3, 4): jobs.append((f"dragon_fangblade_t{tier}", "dragon", wt, tier, -1))
            continue
        if wt == "aeonkey":
            for tier in (1, 2, 3, 4): jobs.append((f"aeon_key_t{tier}", "aeon", wt, tier, -1))
            continue
        if wt == "tesseract":
            for tier in (1, 2, 3, 4): jobs.append((f"topos_tesseract_t{tier}", "space", wt, tier, -1))
            continue
        if wt == "clockhand":
            for tier in (1, 2, 3, 4): jobs.append((f"chronos_clockhand_t{tier}", "chrono", wt, tier, -1))
            continue
        for el in ELS:
            for tier in (1, 2, 3, 4):
                jobs.append((f"{el}_{wt}_t{tier}", el, wt, tier, -1))
                if wt == "bow":
                    for k in (0, 1, 2): jobs.append((f"{el}_{wt}_t{tier}_pull{k}", el, wt, tier, k))
        jobs.append((f"wooden_{wt}", "wood", wt, 1, -1))
        if wt == "bow":
            for k in (0, 1, 2): jobs.append((f"wooden_{wt}_pull{k}", "wood", wt, 1, k))
    from multiprocessing import Pool
    with Pool(2) as pool:
        for n in pool.imap_unordered(_build, [(out, j) for j in jobs], chunksize=4): total += n
    print("meshes", len(jobs), "tris", total)
