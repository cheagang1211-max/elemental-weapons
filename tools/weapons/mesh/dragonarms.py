"""용제 전용 무기: 용왕의 송곳니를 통째로 갈아 만든 용아검 (속성 없이 한 가지, 단계만 4개)"""
import math
from meshkit import *
from parts import *
from newarms import _horn

def fangblade(m, pal, el, tier):
    xc = 32; W = 6.6 if tier < 3 else 7.6; top = 2 if tier < 3 else -1
    # 날: 한쪽으로 크게 휜 송곳니 — 밑동이 굵고 끝이 날카로움
    def prof(e, t, w): return 6.5 * t ** 1.9 - 2.2 * math.sin(math.pi * t) , w * (1 - 0.62 * t ** 1.4) * (1 + 0.05 * math.sin(t * 16))
    blade(m, "dragon", xc, 45, top, W, th=3.6, tip=0.34, fuller=0.62, ricasso=0.06, inlay=tier >= 2, prof=prof)
    # 날등의 톱니 가시 (휘는 바깥쪽)
    for k in range(3 + tier):
        t = 0.1 + k * 0.62 / (2 + tier); c, hw = prof(0, t, W); y = 45 + (top - 45) * t; s = 1 - 0.5 * t
        _horn(m, (xc + c - hw * 0.8, y, 0), (xc + c - hw - 4.2 * s, y - 3.4 * s, 0), 1.5 * s, "fit", (0, 1.0, 0), 6, 8)
    # 코등이: 입을 벌린 용의 턱 — 위턱·아래턱이 날을 물고 있음
    superbox(m, (xc, 47.0, 0), (10.5, 5.0, 6.4), "fit", e=0.45); superbox(m, (xc, 49.6, 0), (7.2, 2.6, 5.4), "gold", e=0.4)
    for sd in (-1, 1):
        tube(m, [(xc + sd * 3.5, 47.6, 0), (xc + sd * 7.4, 46.0, 0), (xc + sd * 9.4, 42.2, 0), (xc + sd * 8.4, 37.8, 0)], lambda t: 2.3 - 1.5 * t, "fit", seg=10)
        for z in (-1.5, 1.5):
            for k in range(3): _horn(m, (xc + sd * (7.6 - k * 0.2 + 0.7), 44.4 - k * 2.3, z * 0.7), (xc + sd * (5.0 + 0.4 * k), 42.0 - k * 2.3, z * 0.8), 0.75, "steel", (0, 0, 0), 5, 7)
        _horn(m, (xc + sd * 6.0, 48.4, 0), (xc + sd * (13.5 + tier * 0.8), 54.5 - tier * 1.4, 0), 1.7, "gold", (sd * 1.0, 2.6, 0), 10, 9)     # 뒤로 젖힌 뿔
        if tier >= 3: _horn(m, (xc + sd * 5.0, 46.0, 0), (xc + sd * 14.5, 41.0, 0), 1.2, "gold", (0, 2.2, 0), 9, 8)
        gem(m, (xc + 0, 46.6, sd * 3.0), 1.9, "gem", axis="z" if sd > 0 else "-z", depth=1.2)
        for q in (-1, 1): sphere(m, (xc + q * 3.6, 45.4, sd * 3.0), 0.85, "glow", 8, 6)
    # 자루: 비늘 가죽 감기 + 발톱이 보주를 움켜쥔 끝장식
    gripwrap(m, xc, 51, 59.5, 1.9, pitch=1.3, seg=16); ring(m, xc, 51.0, 2.2, 0.9); ring(m, xc, 59.4, 2.2, 0.9)
    sphere(m, (xc, 63.0, 0), 2.3, "orb", 16, 10)
    for k in range(4):
        a = math.radians(45 + 90 * k); c, s = math.cos(a), math.sin(a); _horn(m, (xc + c * 1.4, 60.0, s * 1.4), (xc + c * 1.2, 65.8, s * 1.2), 0.95, "gold", (c * 2.2, 0, s * 2.2), 8, 7)
    if tier >= 4:   # 날을 휘감고 오르는 불꽃 용
        p = []
        for k in range(34):
            t = k / 33; c, hw = prof(0, t * 0.8, W); a = t * math.pi * 3.2; p.append((xc + c + math.cos(a) * (hw + 2.6), 43 + (top - 43) * t * 0.8, math.sin(a) * 4.2))
        tube(m, p, lambda t: 0.45 + 0.75 * math.sin(math.pi * min(1, t * 1.15 + 0.05)), "glow", seg=7)
