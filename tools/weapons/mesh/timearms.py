"""시간술사 전용 무기: 크로노스의 시계바늘 (속성 없이 한 가지, 단계만 4개)"""
import math
from meshkit import *
from parts import *

def clockhand(m, pal, el, tier):
    xc = 32; cy = 23.5
    # 자루: 아래로 갈수록 살짝 굵어지는 금빛 봉 + 상앗빛 마디
    lathe(m, [(29, 1.0), (32, 1.25), (38, 1.35), (39, 1.9), (40, 1.35), (52, 1.45), (53, 2.1), (54, 1.45), (58.5, 1.3)], "gold", 14, (xc, 0, 0))
    gripwrap(m, xc, 41, 51.5, 1.75, pitch=1.4, seg=16)
    # 아래 끝: 초승달 추 + 보석
    pts = []
    for k in range(17):
        a = math.radians(200 - k * 220 / 16 * 1.0); pts.append((xc + math.cos(a) * 4.0, 59.6 + math.sin(a) * 4.0 - 1.4, 0))
    tube(m, pts, lambda t: 0.35 + 1.0 * math.sin(math.pi * t), "fit", seg=8)
    gem(m, (xc, 59.4, 0.0), 1.7, "gem", axis="z", depth=1.2); gem(m, (xc, 59.4, 0.0), 1.7, "gem", axis="-z", depth=1.2)
    # 문자판: 금테 + 속이 비치는 상앗빛 고리 + 눈금 열두 개 + 톱니
    R = 7.2 if tier < 3 else 8.2
    torus(m, (xc, cy, 0), R, 0.95, "gold", 44, 10, axis="z")
    torus(m, (xc, cy, 0), R - 2.2, 0.38, "fit", 36, 8, axis="z")
    for k in range(12):
        a = math.radians(k * 30 - 90); c, s = math.cos(a), math.sin(a); big = k % 3 == 0
        superbox(m, (xc + c * (R - 1.4), cy + s * (R - 1.4), 0), (1.1 if big else 0.8, 1.1 if big else 0.8, 1.5), "glow" if big else "fit", e=0.2)
        if tier >= 2:   # 톱니
            superbox(m, (xc + c * (R + 1.35), cy + s * (R + 1.35), 0), (1.7, 1.7, 1.5), "gold", e=0.15)
    for k in range(4):   # 안쪽 살
        a = math.radians(45 + k * 90); c, s = math.cos(a), math.sin(a)
        tube(m, [(xc + c * 1.5, cy + s * 1.5, 0), (xc + c * (R - 2.2), cy + s * (R - 2.2), 0)], 0.34, "gold", seg=6)
    sphere(m, (xc, cy, 0), 2.2, "orb", 18, 12)
    torus(m, (xc, cy, 0), 2.5, 0.5, "fit", 22, 8, axis="z")
    # 분침 (무기의 몸): 문자판 위로 길게 뻗은 바늘 — 고리 하나를 지나 나뭇잎꼴 칼끝
    top = cy - R
    lathe(m, [(cy - 2.4, 0.8), (top - 1.5, 0.75)], "fit", 10, (xc, 0, 0))
    ry = top - 4.2
    torus(m, (xc, ry, 0), 2.9, 0.75, "fit", 28, 8, axis="z")
    gem(m, (xc, ry, 0.0), 1.35, "gem", axis="z", depth=1.0); gem(m, (xc, ry, 0.0), 1.35, "gem", axis="-z", depth=1.0)
    L = 14.5 if tier < 3 else 17
    W = [0.7, 0.9, 1.7, 2.9, 3.3, 2.9, 2.2, 1.6, 1.15, 0.8, 0.55, 0.35, 0.12]   # 바늘 윤곽: 잘록 → 하트꼴로 넓어짐 → 바늘 끝
    pts = [(xc, ry - 2.6 - L * k / 12, 0) for k in range(13)]
    sweep(m, pts, lambda i, t: [(math.cos(2 * math.pi * q / 10) * W[i], math.sin(2 * math.pi * q / 10) * min(0.95, W[i])) for q in range(10)], "steel", fixedN=(1, 0, 0))
    if tier >= 2: gem(m, (xc, ry - 2.6 - L * 0.33, 0.6), 1.25, "gem", axis="z", depth=0.8); gem(m, (xc, ry - 2.6 - L * 0.33, -0.6), 1.25, "gem", axis="-z", depth=0.8)
    for sd in (-1, 1):   # 칼끝 아래 소용돌이 장식
        sp = [(xc + sd * (0.9 + 2.6 * (k / 14) ** 0.7 + 0.9 * math.sin(k * 0.45)), ry - 2.6 - 2.6 * math.cos(k * 0.42) * (1 - k / 22), 0) for k in range(15)]
        tube(m, sp, lambda t: 0.55 - 0.3 * t, "gold", seg=7)
        # 문자판과 자루를 잇는 덩굴
        tube(m, [(xc + sd * 1.0, 38.0, 0), (xc + sd * 3.8, 35.4, 0), (xc + sd * 4.0, cy + R + 1.0, 0)], lambda t: 0.6 - 0.15 * t, "gold", seg=7)
    if tier >= 3:   # 시침: 문자판에 비스듬히 걸린 짧은 바늘
        a = math.radians(-35); c, s = math.cos(a), math.sin(a)
        path = [(xc - c * 3.5, cy - s * 3.5, 1.7), (xc + c * 5.0, cy + s * 5.0, 1.7), (xc + c * 7.2, cy + s * 7.2, 1.7), (xc + c * 12.5, cy + s * 12.5, 1.7)]
        sec = [0.6, 0.6, 1.5, 0.05]
        sweep(m, path, lambda i, t: [(math.cos(2 * math.pi * q / 8) * sec[i], math.sin(2 * math.pi * q / 8) * 0.45) for q in range(8)], "glow", fixedN=(0, 0, 1) if False else None)
    if tier >= 4:   # 떠 있는 바깥 고리 조각
        for q in range(4):
            arc = [(xc + math.cos(math.radians(q * 90 + 14 + k * 6.2)) * (R + 5), cy + math.sin(math.radians(q * 90 + 14 + k * 6.2)) * (R + 5), 0) for k in range(11)]
            tube(m, arc, lambda t: 0.25 + 0.55 * math.sin(math.pi * t), "glow", seg=7)
        for sd in (-1, 1): gem(m, (xc + sd * 6.6, ry - 6.5, 0), 1.2, "orb", axis="z")
