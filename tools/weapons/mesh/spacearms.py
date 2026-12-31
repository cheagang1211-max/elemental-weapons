"""공간술사 전용 무기: 토포스의 테서랙트 — 두 갈래 가지 사이에 떠 있는 네 겹 차원의 입방체 (속성 없이 한 가지, 단계만 4개)"""
import math
from meshkit import *
from parts import *
from newarms import _horn

def _bar(m, a, b, w, mat):
    c = [(p + q) / 2 for p, q in zip(a, b)]; superbox(m, c, [abs(p - q) + w for p, q in zip(a, b)], mat, e=0.12)
def _frame(m, c, h, w, mat):
    for s in (-1, 1):
        for t in (-1, 1):
            _bar(m, (c[0] - h, c[1] + s * h, c[2] + t * h), (c[0] + h, c[1] + s * h, c[2] + t * h), w, mat)
            _bar(m, (c[0] + s * h, c[1] - h, c[2] + t * h), (c[0] + s * h, c[1] + h, c[2] + t * h), w, mat)
            _bar(m, (c[0] + s * h, c[1] + t * h, c[2] - h), (c[0] + s * h, c[1] + t * h, c[2] + h), w, mat)

def tesseract(m, pal, el, tier):
    xc = 32; cy = 17.5; H = (7.5, 8.0, 9.0, 9.5)[tier - 1]
    # 자루: 각진 흑요석 봉 + 은빛 마디
    lathe(m, [(33.5, 1.2), (36, 1.7), (40, 1.5), (52, 1.5), (56, 1.7), (58, 1.2)], "fit", 4, (xc, 0, 0)); gripwrap(m, xc, 42, 52, 1.8, pitch=1.5, seg=12)
    for y in (40.6, 53.2): superbox(m, (xc, y, 0), (5.0, 1.8, 5.0), "gold", e=0.12)
    superbox(m, (xc, 59.6, 0), (3.6, 3.6, 3.6), "gold", e=0.12); superbox(m, (xc, 62.6, 0), (2.0, 2.0, 2.0), "glow", e=0.12)
    # 받침: 비스듬히 벌어진 두 갈래 가지가 입방체를 감쌈 (닿지 않음)
    superbox(m, (xc, 34.2, 0), (7.0, 3.0, 5.4), "fit", e=0.15); gem(m, (xc, 34.2, 2.8), 1.8, "gem", axis="z", depth=1.1); gem(m, (xc, 34.2, -2.8), 1.8, "gem", axis="-z", depth=1.1)
    for s in (-1, 1):
        R = H + 4.2
        tube(m, [(xc + s * 2.5, 33.4, 0), (xc + s * (R - 2), cy + H + 2.8, 0), (xc + s * R, cy + H * 0.4, 0), (xc + s * R, cy - H * 0.35, 0)], lambda t: 1.75 - 0.75 * t, "fit", seg=6)
        _horn(m, (xc + s * R, cy - H * 0.3, 0), (xc + s * (R - 2.2), cy - H - 3.6, 0), 1.25, "gold", (s * 1.2, 0, 0), 10, 8)
        superbox(m, (xc + s * R, cy + H * 0.35, 0), (2.8, 3.2, 3.2), "gold", e=0.12); superbox(m, (xc + s * (R + 0.9), cy + H * 0.35, 0), (1.6, 1.6, 1.6), "glow", e=0.12)
        if tier >= 2: _horn(m, (xc + s * (R - 1.5), cy + H + 2.0, 0), (xc + s * (R + 4.2), cy + H + 6.0, 0), 1.0, "gold", (0, 1.2, 0), 8, 7)
    # 테서랙트: 바깥 틀 + 안쪽 빛나는 입방체 + 모서리를 잇는 살
    c = (xc, cy, 0); h = H * 0.42
    _frame(m, c, H - 1.0, 1.35, "gold" if tier < 3 else "steel"); superbox(m, c, (h * 2, h * 2, h * 2), "orb", e=0.1); _frame(m, c, h, 0.95, "glow")
    for a in (-1, 1):
        for b in (-1, 1):
            for d in (-1, 1): tube(m, [(xc + a * h, cy + b * h, d * h), (xc + a * (H - 1), cy + b * (H - 1), d * (H - 1))], 0.42, "glow", seg=5)
    if tier >= 3:   # 꼭짓점 보석
        for a in (-1, 1):
            for b in (-1, 1):
                for d in (-1, 1): superbox(m, (xc + a * (H - 1), cy + b * (H - 1), d * (H - 1)), (2.6, 2.6, 2.6), "gem", e=0.12)
    if tier >= 4:   # 떨어져 나와 떠도는 조각 입방체
        for k, (x, y, z, s) in enumerate(((-13.5, -13, 0, 2.6), (13.5, -15, 0, 3.2), (0, -15.5, 0, 3.6), (-7, -17.5, 3, 2.0), (7.5, -18.5, -3, 2.0))):
            superbox(m, (xc + x, cy + y + 2, z), (s, s, s), "glow" if k % 2 else "gem", e=0.12)
