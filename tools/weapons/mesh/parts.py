"""무기 부품: 칼날·가드·손잡이·폼멜 (디자인 좌표: x 오른쪽, y 아래, z 앞뒤 / 칼끝이 위)"""
import math
import numpy as np
from meshkit import *

def smooth(t): t = max(0.0, min(1.0, t)); return t * t * (3 - 2 * t)

def blade_profile(el, t, w):
    """(중심 이동, 반폭) — 스프라이트 디자인을 실제 칼 모양으로 다듬음"""
    if el == "fire":     return 1.2 * math.sin(t * 9.5), w * (1 - 0.5 * t) * (1 + 0.16 * math.sin(t * 19 + 1))        # 불꽃 물결날(플람베르주)
    if el == "electric": return 0.0, w * (0.95 - 0.38 * t)                                                       # 곧은 양날검
    if el == "water":    return 4.0 * t * t, w * (0.85 + 0.3 * math.sin(t * 2.8))                                     # 휘어진 사브르
    if el == "grass":    return 0.0, w * 1.2 * max(0.14, math.sin(math.pi * (0.08 + 0.92 * t))) ** 0.75              # 잎사귀 날
    if el == "wind":     return 3.2 * t ** 1.7, w * 0.72 * (1 - 0.28 * t)                                             # 가늘게 휜 날
    if el == "dark":
        saw = 0.0
        if t < 0.82: saw = 0.7 * ((t * 14) % 1.0) ** 2                                                                # 톱니(세레이션)
        return 0.0, w * (1.02 - 0.34 * t) + saw
    return 0.0, w * (0.9 + 0.3 * min(t, 0.7))                                                                         # 빛: 넓어지는 성검

def blade(m, el, xc, y_bot, y_top, w, th=1.7, tip=0.2, fuller=0.62, inlay=False, ricasso=0.0, rib=False, n=72, prof=None):
    """칼날: 날 끝(각진 날선) · 경사면(베벨 선) · 가운데 홈(풀러) · 끝으로 갈수록 얇아짐"""
    rings = []; attrs = []; mats = []
    for i in range(n + 1):
        t = i / n
        c, hw = (prof or blade_profile)(el, t, w)
        if t > 1 - tip:
            k = (t - (1 - tip)) / tip
            hw *= math.sqrt(max(0.0, 1 - k ** 1.6)) if k < 1 else 0
        hw = max(hw, 0.05)
        thh = th * (1 - 0.55 * t) * (0.5 if t > 1 - tip * 0.3 else 1.0) / 2
        thh = max(thh, 0.06)
        if t > 1 - tip: thh *= max(0.25, 1 - ((t - (1 - tip)) / tip) ** 2 * 0.7)
        y = y_bot + (y_top - y_bot) * t; x = xc + c
        fd = 0.0 if t > fuller or ricasso > t else smooth(min((t - ricasso) / 0.06, (fuller - t) / 0.12, 1)) * 0.45
        bev = 0.6 if t >= ricasso else 0.92          # 리카소(날 없는 밑동)는 경사면이 좁음
        edge_th = 0.0 if t >= ricasso else thh * 0.55
        sp = thh if not rib else thh * 1.15
        # 단면 (오른쪽 날 → 위 → 왼쪽 날 → 아래), 날선·베벨선은 점을 두 번 넣어 각지게
        top = [(hw, edge_th), (hw, edge_th), (hw * bev, thh * 0.9), (hw * bev, thh * 0.9)]
        if rib: mid = [(0, sp)]
        else: mid = [(hw * 0.3, thh * 0.98), (hw * 0.18, thh * (1 - fd * 0.9)), (0, thh * (1 - fd)), (-hw * 0.18, thh * (1 - fd * 0.9)), (-hw * 0.3, thh * 0.98)]
        topL = [(-hw * bev, thh * 0.9), (-hw * bev, thh * 0.9), (-hw, edge_th), (-hw, edge_th)]
        half = top + mid + topL
        bottom = [(u, -v) for (u, v) in half[::-1]]
        sec = half + bottom[1:-1]
        rings.append([(x + u, y, v) for (u, v) in sec])
        attrs.append([1.0 if abs(abs(u) - hw) < 1e-6 else (0.45 if abs(abs(u) - hw * bev) < 1e-6 else 0.0) for (u, v) in sec])
        mats.append([("inlay" if inlay and abs(u) < hw * 0.2 and fd > 0.2 else "steel") for (u, v) in sec])
    m.grid(rings, lambda i, j: mats[i][j], True, True, False, attr=lambda i, j: attrs[i][j])

def gripwrap(m, xc, y0, y1, r, mat="leather", pitch=1.3, seg=20, oval=0.85):
    """가죽 끈을 비스듬히 감은 손잡이 (끈 사이 홈이 나선으로)"""
    prof = []; y = y0
    steps = max(8, int((y1 - y0) / 0.22))
    for k in range(steps + 1):
        yy = y0 + (y1 - y0) * k / steps
        bulge = 1 + 0.06 * math.sin(math.pi * k / steps)
        prof.append((yy, r * bulge))
    def rfn(th, y, rr):
        ph = (y / pitch + th / (2 * math.pi)) % 1.0
        groove = abs(math.sin(math.pi * ph)) ** 0.35
        return rr * (0.9 + 0.1 * groove)
    def attr(i, j): return 0.0
    lathe(m, prof, mat, seg, (xc, 0, 0), rfn=rfn, ovalz=oval)

def ring(m, xc, y, r, h, mat="gold", seg=22, oval=1.0):
    lathe(m, [(y - h / 2, r * 0.9), (y - h / 2, r), (y + h / 2, r), (y + h / 2, r * 0.9)], mat, seg, (xc, 0, 0), ovalz=oval)

def pommel(m, pal, xc, y, s=1.0, style=0, gemmed=False):
    """폼멜: 0=향병마개형, 1=원반형, 2=구슬형"""
    if style == 1:
        lathe(m, [(y, 0.0), (y, 1.2 * s), (y + 0.6 * s, 1.5 * s), (y + 1.6 * s, 2.6 * s), (y + 2.8 * s, 2.6 * s), (y + 3.8 * s, 1.5 * s), (y + 4.3 * s, 0.8 * s), (y + 4.6 * s, 0.0)], "gold", 26, (xc, 0, 0), ovalz=0.55)
        if gemmed:
            gem(m, (xc, y + 2.2 * s, 1.45 * s), 1.1 * s, "gem", axis="z"); gem(m, (xc, y + 2.2 * s, -1.45 * s), 1.1 * s, "gem", axis="-z")
    elif style == 2:
        lathe(m, [(y, 0.0), (y, 1.1 * s), (y + 0.8 * s, 1.0 * s)], "gold", 20, (xc, 0, 0), cap1=False)
        sphere(m, (xc, y + 2.4 * s, 0), 1.9 * s, "gold" if not gemmed else "gem", 22, 12)
    else:
        lathe(m, [(y, 0.0), (y, 1.1 * s), (y + 0.7 * s, 1.5 * s), (y + 1.6 * s, 2.2 * s), (y + 2.6 * s, 1.9 * s), (y + 3.4 * s, 1.0 * s), (y + 4.2 * s, 0.6 * s), (y + 4.8 * s, 0.0)], "gold", 24, (xc, 0, 0))
        if gemmed: gem(m, (xc, y + 1.9 * s, 0), 1.25 * s, "gem", axis="z", depth=0.9)

def quillon_path(el, xc, y, sd, L, n=16):
    """가드 날개(퀼론) 경로 — 속성별 휨"""
    pts = []
    for k in range(n + 1):
        t = k / n; x = xc + sd * L * t
        if el == "fire": dy = -2.8 * t ** 2.2                       # 칼끝 쪽으로 휘어 올라감
        elif el == "water": dy = 1.6 * math.sin(math.pi * t) * (1 - t) + 1.8 * t ** 3   # S자로 아래로
        elif el == "electric": dy = -1.2 * math.sin(t * 3 * math.pi) * t
        elif el == "dark": dy = -2.0 * t + 0.8 * t * t
        elif el == "wind": dy = 2.2 * t ** 1.5                      # 뒤로 젖혀진 날개
        elif el == "grass": dy = -0.8 * math.sin(math.pi * t)
        else: dy = -0.6 * t ** 3                                    # 빛: 곧고 끝이 넓게
        pts.append((x, y + dy, 0.0))
    return pts

def guard(m, pal, el, xc, y, w, big=1.0, tier=1):
    """십자 가드: 가운데 받침(보석) + 양쪽 퀼론 + 끝 장식"""
    h = w / 2
    superbox(m, (xc, y, 0), (5.4 * big, 3.0 * big, 3.2 * big), "fit", e=0.32)
    # 날 쪽 랑겟(날을 감싸는 작은 혀)
    superbox(m, (xc, y - 2.0 * big, 0), (3.6 * big, 2.2 * big, 2.4 * big), "fit", e=0.45)
    lathe(m, [(y + 1.2 * big, 1.6 * big), (y + 2.2 * big, 1.5 * big), (y + 2.6 * big, 1.1 * big)], "gold", 20, (xc, 0, 0), cap0=False)
    for sd in (-1, 1):
        L = h - 1.5 * big
        path = quillon_path(el, xc + sd * 2.0 * big, y, sd, L)
        if el in ("wind", "grass"):
            sec = lambda i, t: [(math.cos(2 * math.pi * k / 14) * (1.15 - 0.45 * t) * big, math.sin(2 * math.pi * k / 14) * (1.15 - 0.45 * t) * big * 0.45) for k in range(14)]
            sweep(m, path, sec, "fit", fixedN=(0, 1, 0))
        else:
            tube(m, path, lambda t: (1.0 - 0.32 * t) * big, "fit", seg=14)
        ex, ey, _ = path[-1]
        if el == "dark":
            lathe(m, [(ey - 0.0, 0.75 * big), (ey - 2.6 * big, 0.0)], "steel_dark", 12, (ex, 0, 0), cap1=False)
        elif el == "light":
            superbox(m, (ex + sd * 0.4 * big, ey, 0), (1.6 * big, 3.2 * big, 2.0 * big), "gold", e=0.4)
        else:
            sphere(m, (ex + sd * 0.4 * big, ey, 0), 1.05 * big, "gold", 16, 10)
        if tier >= 3:   # 소용돌이 고리
            torus(m, (xc + sd * h * 0.42, y + 1.9 * big, 0), 1.4 * big, 0.32 * big, "gold", 22, 8, axis="z")
        if tier >= 4:
            sweep(m, [(p[0], p[1] - 0.05, 0) for p in path[2:-2]], circle_sec(0.32 * big, 8), "glow", fixedN=(0, 0, 1))
    if tier >= 2:
        gem(m, (xc, y, 1.65 * big), 1.35 * big, "gem", axis="z"); gem(m, (xc, y, -1.65 * big), 1.35 * big, "gem", axis="-z")
