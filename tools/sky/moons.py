"""하늘의 큰 달 둘 그림 만들기: python tools/sky/moons.py .   (색은 미리 투명도를 곱한 값, 투명도 = 뒤의 별을 가리는 정도)"""
import sys, numpy as np
from PIL import Image
OUT = sys.argv[1] + "/src/main/resources/assets/elementalweapons/textures/environment/"
def grid(n, s): y, x = np.mgrid[0:n, 0:n]; return (x + .5 - n / 2) / (n / 2) / s, -(y + .5 - n / 2) / (n / 2) / s
def value(p, seed):
    i = np.floor(p).astype(np.int64); f = p - i; f = f * f * (3 - 2 * f); r = 0
    for c in range(8):
        o = np.array([c & 1, c >> 1 & 1, c >> 2]); q = i + o; h = (q[..., 0] * 374761393 + q[..., 1] * 668265263 + q[..., 2] * 2147483647 + seed * 974711) & 0xFFFFFFFF
        h = (h ^ h >> 13) * 1274126177 & 0xFFFFFFFF; h = (h ^ h >> 16) / 4294967295; r = r + h * np.prod(np.where(o, f, 1 - f), -1)
    return r
def fbm(p, seed, o=6): return sum(value(p * 2 ** k, seed + k) * .5 ** (k + 1) for k in range(o)) / (1 - .5 ** o)
def smooth(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)
def mix(a, b, t): return a + (b - a) * t[..., None]
def sphere(n, s):
    x, y = grid(n, s); r = np.hypot(x, y); z = np.sqrt(np.clip(1 - r * r, 0, 1)); return x, y, r, np.stack([x, y, z], -1)
def craters(v, num, seed, lo, hi):
    g = np.random.default_rng(seed); h = np.zeros(v.shape[:2]); ray = np.zeros_like(h)
    for _ in range(num):
        c = g.normal(size=3); c[2] = abs(c[2]); c /= np.linalg.norm(c); R = lo * (hi / lo) ** (g.random() ** 4); d = np.arccos(np.clip(v @ c, -1, 1)) / R
        h += R * np.where(d < 1, -.55 + .8 * d ** 4, .25 * np.exp(-(d - 1) * 5)) * (d < 2.6)
        if R > hi * .45: ray += .35 * np.exp(-d * .7) * (d > .9)
    return h, ray
def shade(h, v, L, k, amb=0.0):
    gy, gx = np.gradient(h); n = h.shape[0]; nn = v.copy(); nn[..., 0] -= gx * k * n; nn[..., 1] += gy * k * n; nn /= np.linalg.norm(nn, axis=-1, keepdims=True)
    return np.clip(nn @ L, 0, 1), smooth(-.06, .16, v @ L)
def save(name, rgb, a):
    a = np.maximum(a, (rgb.max(-1) > .004) * 2 / 255)   # 투명도 0 은 아예 안 그려지므로 빛무리에 아주 조금
    Image.fromarray((np.clip(np.concatenate([rgb, a[..., None]], -1), 0, 1) * 255 + .5).astype(np.uint8), "RGBA").save(OUT + name + ".png", optimize=True)
def norm(*l): l = np.array(l, float); return l / np.linalg.norm(l)
import os; os.makedirs(OUT, exist_ok=True)
C = lambda h: np.array([h >> 16, h >> 8 & 255, h & 255]) / 255

# 큰 달: 푸르스름한 얼음 바위, 검푸른 바다와 구덩이
N, S = 1024, .78; x, y, r, v = sphere(N, S); L = norm(-.62, .42, .52)
w = v + .35 * np.stack([fbm(v * 2 + 9, s, 4) for s in (3, 5, 7)], -1)
sea = smooth(.47, .56, fbm(w * 1.6 + 20, 11)); fine = fbm(v * 7 + 40, 31); ch, ray = craters(v, 300, 8, .009, .13)
h = ch * .9 + .05 * fine + .03 * sea; lit, day = shade(h, v, L, .3)
col = mix(C(0xE8F1F6), C(0x6F93AE), sea); col = mix(col, C(0xFFFFFF), np.clip(ray, 0, .6)); col = col * (.72 + .5 * fine[..., None])
crack = np.exp(-np.abs(fbm(w * 2.3 + 60, 51) - .5) * 90) * smooth(.3, .7, sea); col = mix(col, C(0x9FF0FF), crack * .5)
mask = smooth(1.003, .994, r); rgb = col * (lit ** .85 * day)[..., None] * 1.12 + C(0x0C1B30) * .55 + C(0x3FC8FF)[None, None] * (crack * (1 - day) * .35)[..., None]
rim = np.clip(r, 0, 1) ** 9 * smooth(-.5, .7, v @ L); rgb = rgb + C(0x8FD8FF) * (rim * .55)[..., None]
side = np.clip((x * L[0] + y * L[1]) / np.maximum(r, 1e-4) / np.hypot(L[0], L[1]) * .5 + .5, 0, 1) ** 1.5
halo = np.exp(-np.clip(r - 1, 0, 9) * 15) * (.12 + .5 * side) * (1 - mask) * smooth(1 / S, 1 / S - .12, r)
save("moon_big", rgb * mask[..., None] + C(0x7FC8FF) * halo[..., None], mask)

# 작은 달: 노을빛 달과 비스듬한 고리
N, S = 1024, .42; x, y, r, v = sphere(N, S); L = norm(-.62, .42, .62)
t = .36; ax = np.stack([v[..., 0] * np.cos(t) + v[..., 1] * np.sin(t), -v[..., 0] * np.sin(t) + v[..., 1] * np.cos(t), v[..., 2]], -1)
warp = fbm(ax * 3 + 5, 71); band = np.sin((ax[..., 1] + .16 * (warp - .5)) * 17 + 2 * warp) * .5 + .5; storm = np.exp(-((ax[..., 0] - .25) ** 2 / .03 + (ax[..., 1] + .3) ** 2 / .009))
lit, day = shade(.025 * warp, v, L, .4); col = mix(C(0xF6C58A), C(0xC4573F), band * .8); col = mix(col, C(0xFFE9C8), smooth(.55, .8, warp) * .55); col = mix(col, C(0x8E2F3A), storm * .85)
mask = smooth(1.006, .99, r); rgb = col * (lit ** .8 * day)[..., None] * 1.15 + C(0x2A0E1E) * .5 + C(0xFFB08A) * (np.clip(r, 0, 1) ** 8 * smooth(-.4, .7, v @ L) * .45)[..., None]
u, q = x * np.cos(t) + y * np.sin(t), -x * np.sin(t) + y * np.cos(t); tilt = .24; R = np.hypot(u, q / tilt); g = np.random.default_rng(4).random(400); tex = np.interp(R, np.linspace(1.2, 2.3, 400), np.convolve(g, np.ones(7) / 7, "same"))
ring = smooth(1.3, 1.36, R) * smooth(2.2, 2.1, R) * (1 - .85 * np.exp(-((R - 1.86) / .03) ** 2)) * (.3 + .9 * tex); ring = np.clip(ring, 0, 1)
band2 = mix(C(0xFFE0B8), C(0xC88AA8), smooth(1.4, 2.1, R)); P = np.stack([x, y, -q / tilt * np.sqrt(1 - tilt * tilt)], -1)
b = P @ L; dark = ((b < 0) & (np.linalg.norm(P - b[..., None] * L, axis=-1) < 1)) * .85; rc = band2 * (1 - dark)[..., None]
near = q < 0   # 앞쪽 고리는 달을 가리고, 뒤쪽은 달 뒤로
shadow = 1 - .45 * mask * np.exp(-((q - .16) / .07) ** 2); rgb = rgb * shadow[..., None]
ra = ring * np.where(near, 1, 1 - mask) * .9; halo = np.exp(-np.clip(r - 1, 0, 9) * 9) * .2 * (1 - mask)
base = rgb * mask[..., None] + C(0xFFA07A) * halo[..., None]; save("moon_ring", base * (1 - ra)[..., None] + rc * ra[..., None], np.clip(mask * (1 - ra) + ra * .85, 0, 1))
for n in ("moon_big", "moon_ring"): open(OUT + n + ".png.mcmeta", "w").write('{"texture": {"blur": true, "clamp": true}}\n')
