"""시공술사 전용 무기: 시공의 열쇠 — 시계 고리 속에 테서랙트가 갇힌 코등이, 갈라진 틈으로 된 칼날, 톱니와 시곗바늘로 된 열쇠 이 (단계 4개)"""
import math
from meshkit import *
from parts import *
from newarms import _horn
from spacearms import _bar, _frame

def aeonkey(m, pal, el, tier):
    xc = 32; cy = 37.0; R = (7.4, 7.8, 8.4, 8.8)[tier - 1]; top = (-1.5, -2.5, -4.5, -6.0)[tier - 1]
    # 자루와 끝장식: 감긴 손잡이 + 초승달에 안긴 작은 입방체
    lathe(m, [(cy + R - 0.6, 1.3), (48, 1.5), (58, 1.4), (59.4, 1.1)], "fit", 8, (xc, 0, 0)); gripwrap(m, xc, 48.4, 57.4, 1.8, pitch=1.3, seg=16)
    for y in (47.4, 58.2): superbox(m, (xc, y, 0), (4.8, 1.5, 4.8), "gold", e=0.15)
    pts = [(xc + math.cos(math.radians(205 - k * 230 / 16)) * 4.0, 62.0 + math.sin(math.radians(205 - k * 230 / 16)) * 3.6, 0) for k in range(17)]
    tube(m, pts, lambda t: 0.4 + 0.95 * math.sin(math.pi * t), "gold", seg=8); superbox(m, (xc, 62.0, 0), (3.2, 3.2, 3.2), "gem", e=0.12)
    # 코등이: 톱니 시계 고리 + 눈금 열둘 + 안에 갇힌 테서랙트
    torus(m, (xc, cy, 0), R, 1.15, "gold", 44, 10, axis="z"); torus(m, (xc, cy, 0), R - 1.9, 0.45, "glow", 36, 8, axis="z")
    for k in range(12):
        a = math.radians(k * 30 - 90); c, s = math.cos(a), math.sin(a)
        if k not in (0, 6): superbox(m, (xc + c * (R + 1.5), cy + s * (R + 1.5), 0), (1.9, 1.9, 1.7), "gold" if k % 3 else "fit", e=0.15)
        superbox(m, (xc + c * (R - 0.1), cy + s * (R - 0.1), 0), (1.0, 1.0, 2.9), "glow" if k % 3 == 0 else "steel", e=0.2)
    h = R * 0.40; _frame(m, (xc, cy, 0), h, 0.95, "steel"); superbox(m, (xc, cy, 0), (h * 0.95,) * 3, "orb", e=0.1)
    for a in (-1, 1):
        for b in (-1, 1):
            tube(m, [(xc + a * h, cy + b * h, 0), (xc + a * (R * 0.7), cy + b * (R * 0.7), 0)], 0.45, "gold", seg=6)
            for d in (-1, 1): tube(m, [(xc + a * h * 0.45, cy + b * h * 0.45, d * h * 0.45), (xc + a * h, cy + b * h, d * h)], 0.35, "glow", seg=5)
    # 손을 감싸는 두 날개: 왼쪽은 시곗바늘, 오른쪽은 각진 조각
    for sd in (-1, 1):
        _horn(m, (xc + sd * (R + 0.6), cy + 2, 0), (xc + sd * (R + 5.2 + tier * 0.5), cy - 6.5 - tier * 0.7, 0), 1.45, "fit", (sd * 1.8, 2.6, 0), 10, 9)
        if tier >= 2: _horn(m, (xc + sd * (R + 0.2), cy + 4, 0), (xc + sd * (R + 5.6), cy + 5.5, 0), 1.0, "gold", (0, 1.8, 0), 8, 8)
    # 날: 나란한 두 줄기 금속 사이로 시공의 틈이 빛남
    base = cy - R - 0.4; L = base - top; superbox(m, (xc, base - 0.6, 0), (7.4, 3.0, 4.6), "gold", e=0.2); gem(m, (xc, base - 0.6, 2.2), 1.6, "gem", axis="z", depth=1.0); gem(m, (xc, base - 0.6, -2.2), 1.6, "gem", axis="-z", depth=1.0)
    sp = lambda t: 2.7 - 0.7 * math.sin(math.pi * t)
    for sd in (-1, 1):
        p = [(xc + sd * sp(k / 14), base - 1.5 - (L - 7.5) * k / 14, 0) for k in range(15)]
        sweep(m, p, lambda i, t: [(math.cos(2 * math.pi * q / 8) * (1.45 - 0.35 * t), math.sin(2 * math.pi * q / 8) * 1.0) for q in range(8)], "steel" if sd < 0 else "fit", fixedN=(1, 0, 0))
    n = 7
    for k in range(n):   # 틈: 어긋난 빛 조각이 이어짐
        y0 = base - 2.5 - (L - 9) * k / n; off = 0.5 * (1 if k % 2 else -1); superbox(m, (xc + off, y0 - (L - 9) / n / 2, 0), (2.3, (L - 9) / n + 0.5, 1.1), "glow" if k % 2 else "orb", e=0.12)
    for t in (0.36, 0.72): superbox(m, (xc, base - 1.5 - (L - 7.5) * t, 0), (6.6, 1.3, 3.0), "gold", e=0.15)
    # 끝: 시곗바늘 꼴 칼끝
    W = [2.9, 3.7, 3.9, 3.2, 2.3, 1.5, 0.8, 0.12]; y1 = top + 6.4
    sweep(m, [(xc, y1 - 7.6 * k / 7, 0) for k in range(8)], lambda i, t: [(math.cos(2 * math.pi * q / 10) * W[i], math.sin(2 * math.pi * q / 10) * min(1.25, W[i])) for q in range(10)], "steel", fixedN=(1, 0, 0))
    gem(m, (xc, y1 - 1.6, 1.0), 1.3, "gem", axis="z", depth=0.8); gem(m, (xc, y1 - 1.6, -1.0), 1.3, "gem", axis="-z", depth=0.8)
    # 열쇠 이: 한쪽에 반쪽 톱니바퀴, 층층이 어긋난 네모 이
    ky = top + 11.5; torus(m, (xc + 5.6, ky, 0), 3.0, 0.85, "gold", 26, 8, axis="z"); superbox(m, (xc + 5.6, ky, 0), (2.3, 2.3, 2.3), "gem", e=0.12)
    for k in range(7):
        a = math.radians(-90 + k * 30); superbox(m, (xc + 5.6 + math.cos(a) * 4.4, ky + math.sin(a) * 4.4, 0), (1.8, 1.8, 1.8), "gold", e=0.15)
    if tier >= 2:
        for k, (w, y) in enumerate(((4.6, 6.3), (3.0, 8.7))): _bar(m, (xc + 2.6, ky + y, 0), (xc + 2.6 + w, ky + y, 0), 1.7, "steel"); superbox(m, (xc + 3.2 + w, ky + y, 0), (1.5, 1.5, 1.5), "glow", e=0.12)
    if tier >= 3:   # 반대쪽 칼깃
        for k in range(3): _horn(m, (xc - 2.6, ky + 1 + k * 3.4, 0), (xc - 7.6 + k * 1.0, ky - 3.6 + k * 3.4, 0), 1.05 - 0.12 * k, "steel" if k % 2 == 0 else "gold", (-0.6, 1.4, 0), 8, 8)
    if tier >= 4:   # 둘레를 도는 고리 조각과 떠 있는 입방체
        for q in range(4):
            arc = [(xc + math.cos(math.radians(q * 90 + 22 + k * 4.8)) * (R + 7.6), cy + math.sin(math.radians(q * 90 + 22 + k * 4.8)) * (R + 7.6), 0) for k in range(11)]
            if q in (0, 1): tube(m, arc, lambda t: 0.25 + 0.6 * math.sin(math.pi * t), "glow", seg=7)
        for k, (x, y, s) in enumerate(((-7.6, 1.5, 2.2), (7.0, 0.2, 1.8), (-10.5, 9.5, 1.7), (11.6, 7.4, 2.2), (-8.5, 20, 1.6), (9.5, 22.5, 1.5))): superbox(m, (xc + x, top + y, 0), (s,) * 3, "gem" if k % 2 else "glow", e=0.12)
