"""어둠 마법사 궁극기용 바이올린 + 활 메쉬 (지팡이가 변하는 모습)
사용법: python3 tools/weapons/mesh/violin.py <프로젝트 루트>"""
import math, sys, os
import numpy as np
sys.path.insert(0, os.path.dirname(__file__))
from meshkit import *
from materials import Palette, make_shader, rgb, mix

XC = 32
def outline_hw(y):
    """몸통 반폭: 위 볼록(어깨) · 허리(C자) · 아래 볼록. 끝은 둥글게"""
    t = (y - 26) / 34.0
    hw = 4.9 + 3.0 * math.exp(-((t - 0.21) / 0.16) ** 2) + 4.6 * math.exp(-((t - 0.74) / 0.19) ** 2)
    cap = math.sqrt(max(0.0, 1 - abs(2 * t - 1) ** 10))
    return max(0.4, hw * cap)

def body(m):
    ys = np.linspace(26.2, 59.8, 46)
    outline = [(XC + outline_hw(y), y) for y in ys] + [(XC - outline_hw(y), y) for y in ys[::-1]]
    rim = 1.25
    rings = []
    def ring(s, z):
        return [(XC + (x - XC) * s, 43 + (y - 43) * (0.25 + 0.75 * s), z) for x, y in outline]
    levels = [0.12, 0.35, 0.6, 0.8, 0.93, 1.0]
    for s in levels:   # 앞판 (가운데가 솟은 아치)
        rings.append(ring(s, rim + 1.1 * (1 - s * s)))
    rings.append(ring(1.0, rim)); rings.append(ring(1.0, -rim))   # 옆판(리브)
    for s in levels[::-1]:   # 뒤판
        rings.append(ring(s, -rim - 0.9 * (1 - s * s)))
    m.grid(rings, "varnish", True, True, True)
    # f자 구멍 (앞판 위에 빛나는 선)
    for sd in (-1, 1):
        pts = []
        for k in range(14):
            t = k / 13
            pts.append((XC + sd * (3.3 + 0.9 * math.sin(t * math.pi * 1.6)), 36 + 13 * t, 0))
        top = lambda x, y: rim + 1.1 * (1 - ((abs(x - XC) / 9.0) ** 2)) * 0.9 + 0.12
        tube(m, [(x, y, top(x, y)) for x, y, _ in pts], 0.32, "glow", seg=6)
        for yy in (36, 49): sphere(m, (pts[0 if yy == 36 else -1][0], yy, top(pts[0][0], yy)), 0.55, "glow", 8, 6, sz=0.4)
    # 줄받침(브리지)
    extrude(m, [(XC - 3.6, 44.6), (XC + 3.6, 44.6), (XC + 3.2, 45.4), (XC - 3.2, 45.4)], rim + 1.6, rim + 3.6, "wood_light") if False else None
    superbox(m, (XC, 44.8, rim + 3.0), (7.2, 0.7, 2.4), "wood_light", e=0.3)
    # 줄걸이판(테일피스) + 턱받침
    lathe(m, [(46.5, 1.6), (54.5, 2.6), (56.5, 1.8)], "ebony", 14, (XC, 0, 0), ovalz=0.35) if False else None
    superbox(m, (XC, 51.5, rim + 2.0), (4.2, 10, 1.2), "ebony", e=0.35)
    superbox(m, (XC + 3.5, 57.8, rim + 1.2), (7.5, 4.2, 1.6), "ebony", e=0.35)

def neck(m):
    superbox(m, (XC, 18, 0.4), (3.4, 18, 2.6), "varnish", e=0.4)                 # 목
    superbox(m, (XC, 25, 2.2), (4.2, 32, 1.0), "ebony", e=0.3)                   # 지판 (몸통 위까지)
    superbox(m, (XC, 8.6, 0.2), (3.6, 7.5, 3.2), "varnish", e=0.35)             # 줄감개집
    for k, y in enumerate((6.6, 8.2, 9.8, 11.4)):                                # 줄감개
        sd = -1 if k % 2 == 0 else 1
        tube(m, [(XC + sd * 1.6, y, 0.2), (XC + sd * 4.2, y, 0.2)], lambda t: 0.55 - 0.15 * t, "ebony", seg=8)
        sphere(m, (XC + sd * 4.6, y, 0.2), 0.75, "ebony", 10, 6, sy=1.3, sz=0.5)
    # 스크롤 (소용돌이 머리)
    pts = []
    for k in range(40):
        a = k / 39 * math.pi * 2.6
        r = 2.6 * (1 - 0.6 * k / 39)
        pts.append((XC, 4.4 - math.cos(a) * r, 0.2 - math.sin(a) * r * 0.9))
    sweep(m, pts, circle_sec(lambda t: 1.3 - 0.6 * t, 10, 0.8), "varnish", fixedN=(1, 0, 0))
    # 줄 4개 (빛나는 보라)
    for k in range(4):
        x0 = XC - 1.2 + k * 0.8; x1 = XC - 2.4 + k * 1.6
        tube(m, [(x0, 11.5, 1.4), (x0 + (x1 - x0) * 0.6, 30, 2.9), (x1, 44.8, 4.3), (XC - 1.3 + k * 0.85, 47, 3.0)], 0.16, "glow", seg=5)

def bow(m):
    # 활대: 살짝 휜 막대 (아래 손잡이 → 위 끝)
    pts = [(XC + 0.6 * math.sin(math.pi * k / 30), 60 - k * 1.8, 0) for k in range(31)]
    sweep(m, pts, circle_sec(lambda t: 0.48 - 0.18 * t, 10), "ebony")
    superbox(m, (XC + 1.0, 56.5, 0), (2.4, 5.4, 1.6), "ebony", e=0.35)   # 프로그(손잡이 덩이)
    ring_ = lambda y: lathe(m, [(y - 0.4, 0.6), (y + 0.4, 0.6)], "gold", 10, (XC, 0, 0))
    ring_(59.0); ring_(54.0)
    superbox(m, (XC + 0.8, 6.0, 0), (1.6, 2.4, 1.0), "ebony", e=0.4)    # 활 머리
    # 활털 (빛나는 띠)
    extrude(m, [(XC + 1.6, 7.0), (XC + 2.2, 7.0), (XC + 2.2, 54.0), (XC + 1.6, 54.0)], -0.35, 0.35, "glow")

if __name__ == "__main__":
    root = sys.argv[1]; out = f"{root}/src/main/resources/assets/elementalweapons/meshes"
    pal = Palette("dark", 4); base = make_shader(pal)
    var = rgb(0x5A2050); eb = rgb(0x120A16)
    def shade(mat, p, n, a):
        if mat == "varnish":
            d = 0.5 + 0.5 * n[1]
            H = np.array([0.35, 0.55, 0.75]); H = H / np.linalg.norm(H)
            s1 = max(0.0, float(np.dot(n, H))) ** 8
            return np.clip(var * (0.7 + 0.6 * d) + np.array([0.85, 0.6, 1.0]) * s1 * 0.45, 0, 1), False
        if mat == "ebony":
            d = 0.5 + 0.5 * n[1]
            return np.clip(eb * (0.8 + 0.6 * d) + 0.04, 0, 1), False
        return base(mat, p, n, a)
    v = Mesh(); body(v); neck(v); save_wmsh(f"{out}/violin.wmsh", v, shade)
    b = Mesh(); bow(b); save_wmsh(f"{out}/violin_bow.wmsh", b, shade)
    print("violin", len(v.F), "bow", len(b.F))
    from PIL import Image
    im = Image.new("RGB", (900, 450)); im.paste(render(v, shade, 450, 30, 20, view=34), (0, 0)); im.paste(render(v, shade, 450, 90, 10, view=34), (450, 0)); im.save("/tmp/violin.png")
