"""재질 색 굽기: 금속은 하늘·지평선이 비친 듯한 반사 띠, 가죽·나무는 무광, 보석은 면마다 반짝임"""
import math, colorsys
import numpy as np
import sys, os
sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))
from sprite_draw import PAL

def rgb(h): return np.array([((h >> 16) & 255) / 255, ((h >> 8) & 255) / 255, (h & 255) / 255])
def mix(a, b, t): return a * (1 - t) + b * t
def lum(c): return 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]

# 시간술사 무기: 상앗빛 + 금 + 민트빛
PAL = dict(PAL, aeon=dict(blade=0xEAFBFF, blade2=0x3A6AC8, metal=0x34307A, metal2=0xF0BE52, dark=0x100C2C, glow=0x7FF0F0, gem=0xA86CFF, grip=0x1E1A48),
           space=dict(blade=0xE4DCFF, blade2=0x5A3CC8, metal=0x2A2450, metal2=0xC8C4E8, dark=0x0E0A20, glow=0x8FE4FF, gem=0xB06CFF, grip=0x1C1838),
           dragon=dict(blade=0xF6E2C0, blade2=0xC23A1C, metal=0x8A2A22, metal2=0xE8A83C, dark=0x2A0C10, glow=0xFF9A3C, gem=0xFF4A2A, grip=0x3A1A1C),
           chrono=dict(blade=0xF4EAD0, blade2=0x2A7A70, metal=0xEFE4C8, metal2=0xE8B848, dark=0x12302E, glow=0x8CFFD8, gem=0x3CE8B8, grip=0x1E4A48))

# 속성별 칼날 강철 색 (실제 금속 느낌: 대부분 은회색에 속성 기운이 살짝)
STEEL = {"electric": 0xB8C8DC, "fire": 0x8E7672, "water": 0xD4E0EA, "grass": 0xB0B89A, "wind": 0xE2E8EA, "dark": 0x3A3444, "light": 0xE8E4D8, "wood": 0xB08A5A, "chrono": 0xF2E8D2, "dragon": 0xEFDCB8, "space": 0xDCD8F4, "aeon": 0xDCF0F6}

class Palette:
    def __init__(self, el, tier):
        p = PAL[el]; self.el = el; self.tier = tier
        self.steel = rgb(STEEL[el])
        self.blade_tint = rgb(p["blade"])
        self.fit = rgb(p["metal"]); self.gold = rgb(p["metal2"])
        self.grip = rgb(p["grip"]); self.dark = rgb(p["dark"])
        self.gemc = rgb(p["gem"]); self.glowc = rgb(p["glow"])
        self.wood = rgb(0x6A4428) if el != "wood" else rgb(0x9A6A3A)

def env(n, p, sharp=1.0):
    """가짜 환경 반사: 위는 하늘(밝음), 지평선 띠(가장 밝음), 아래는 땅(어두움)"""
    ny = n[1]
    sky = 0.55 + 0.25 * ny
    horizon = math.exp(-((ny - 0.12) / (0.16 / sharp)) ** 2)
    ground = max(0.0, -ny) * 0.45
    side = 0.18 * math.sin(p[1] * 0.37 + n[0] * 2.3 + p[0] * 0.21)   # 길이 방향 반사 무늬
    return sky + 0.55 * horizon - ground + side

def make_shader(pal):
    H1 = np.array([0.35, 0.55, 0.75]); H1 = H1 / np.linalg.norm(H1)
    H2 = np.array([-0.55, 0.35, -0.75]); H2 = H2 / np.linalg.norm(H2)
    H3 = np.array([0.0, 1.0, 0.0])
    def metal(base, n, p, a, gloss=1.0, warm=False):
        """광택 금속: 기본 음영 + 두 방향 하이라이트(경사면마다 밝기가 달라 날선이 보임) + 길이 방향 은은한 반사 띠"""
        d = 0.5 + 0.5 * n[1]
        g = 0.9 + 0.12 * math.sin(p[1] * 0.16 + 0.8)
        c = base * (0.52 + 0.45 * d) * g
        s1 = max(0.0, float(np.dot(n, H1))) ** (6 * gloss)
        s2 = max(0.0, float(np.dot(n, H2))) ** (5 * gloss)
        s3 = max(0.0, float(np.dot(n, H3))) ** 10
        spec = np.array([1.0, 0.94, 0.8]) if warm else np.array([0.96, 0.98, 1.0])
        tint = base * 0.5 + 0.5 if warm else spec
        c = c + tint * (0.55 * s1 + 0.25 * s2 + 0.25 * s3) * gloss + spec * a * 0.28
        return np.clip(c, 0, 1)
    def shade(mat, p, n, a):
        n = np.asarray(n)
        if mat == "steel":
            base = mix(pal.steel, pal.blade_tint, 0.18)
            return metal(base, n, p, a, 1.2), False
        if mat == "steel_dark":
            return metal(pal.steel * 0.55 + 0.05, n, p, a, 0.9), False
        if mat == "fit":
            return metal(pal.fit, n, p, a * 0.6, 0.8), False
        if mat == "gold":
            return metal(pal.gold, n, p, a * 0.6, 1.0, warm=True), False
        if mat == "iron":
            return metal(np.array([0.45, 0.46, 0.5]), n, p, a, 0.7), False
        if mat == "leather":
            v = 0.9 + 0.12 * n[1] + 0.22 * a
            return np.clip(pal.grip * v + 0.05, 0, 1), False
        if mat == "rope":
            v = 0.8 + 0.1 * n[1] + 0.25 * a
            return np.clip(np.array([0.78, 0.68, 0.48]) * v, 0, 1), False
        if mat == "wood":
            g = 0.88 + 0.08 * math.sin(p[1] * 0.6 + 2.5 * math.sin(p[0] * 0.9 + p[2] * 1.3)) + 0.06 * n[1]
            return np.clip(pal.wood * g, 0, 1), False
        if mat == "wood_light":
            g = 0.9 + 0.07 * math.sin(p[1] * 0.45 + 2.0 * math.sin(p[0] * 0.6 + p[2] * 0.9)) + 0.05 * n[1]
            return np.clip(rgb(0xC08A52) * g, 0, 1), False
        if mat == "gem":
            f = 1 - abs(n[2]) * 0.5
            up = max(0.0, n[1]) ** 3
            c = pal.gemc * (0.45 + 0.55 * f) + np.array([1, 1, 1]) * up * 0.45
            return np.clip(c, 0, 1), pal.tier >= 3
        if mat == "orb":
            f = abs(n[2])
            c = mix(pal.gemc * 0.7, mix(pal.glowc, np.array([1, 1, 1]), 0.35), f ** 2)
            return np.clip(c, 0, 1), True
        if mat == "glow":
            return np.clip(mix(pal.glowc, np.array([1, 1, 1]), 0.15), 0, 1), True
        if mat == "inlay":
            return np.clip(pal.glowc * 0.9 + 0.1, 0, 1), True
        if mat == "paper":
            return np.clip(np.array([0.95, 0.91, 0.82]) * (0.88 + 0.1 * n[1]) - a * 0.18, 0, 1), False
        if mat == "cover":
            return np.clip(pal.fit * (0.8 + 0.15 * n[1]) + 0.03 + a * 0.1, 0, 1), False
        if mat == "cloth":
            return np.clip(mix(pal.glowc, pal.gemc, 0.3) * (0.85 + 0.15 * n[1]), 0, 1), False
        if mat == "string":
            return np.clip(np.array([0.92, 0.9, 0.84]) * (0.85 + 0.1 * n[1]), 0, 1), False
        if mat == "feather":
            return np.clip(mix(pal.blade_tint, np.array([1, 1, 1]), 0.4) * (0.85 + 0.12 * n[1]), 0, 1), False
        if mat == "paint":
            return np.clip(mix(rgb(PAL[pal.el]["blade2"]), pal.blade_tint, 0.3) * (0.78 + 0.15 * n[1] + 0.12 * a), 0, 1), False
        return np.array([1.0, 0, 1.0]), False
    return shade
