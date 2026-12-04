"""
보스 모델 둥글리기: 큰 상자를 모서리가 깎인 상자 묶음으로 바꿈.
 - 1단: 가로·세로·깊이 방향으로 하나씩 안쪽으로 들어간 상자 3개 → 모서리 12개가 계단식으로 깎임
 - 2단 (큰 상자): 4개 → 팔각형에 가까운 단면
겹치는 면은 바깥 상자 안에 숨으므로 깜빡임 없음. 얼굴(눈·입) 같은 면 그림은 그 면을 맡는 상자에만 넘김.
"""
from bossgen import Box, all_parts

def _box(src, x, y, z, w, h, d, faces):
    b = Box(x, y, z, max(1, int(w)), max(1, int(h)), max(1, int(d)), src.mat, faces)
    return b

def round_box(b):
    m = min(b.w, b.h, b.d)
    if m < 5 or max(b.w, b.h, b.d) < 7:
        return [b]
    F = b.faces or {}
    fx = {k: v for k, v in F.items() if k in ("right", "left")}     # x축 면
    fy = {k: v for k, v in F.items() if k in ("top", "bottom")}     # y축 면
    fz = {k: v for k, v in F.items() if k in ("front", "back")}     # z축 면
    x, y, z, w, h, d = b.x, b.y, b.z, b.w, b.h, b.d
    if m >= 14:
        s = max(1, round(m * 0.15))
        return [
            _box(b, x, y + 2 * s, z + 2 * s, w, h - 4 * s, d - 4 * s, fx),
            _box(b, x + 2 * s, y, z + 2 * s, w - 4 * s, h, d - 4 * s, fy),
            _box(b, x + 2 * s, y + 2 * s, z, w - 4 * s, h - 4 * s, d, fz),
            _box(b, x + s, y + s, z + s, w - 2 * s, h - 2 * s, d - 2 * s, {}),
        ]
    s = max(1, round(m * 0.22))
    return [
        _box(b, x, y + s, z + s, w, h - 2 * s, d - 2 * s, fx),
        _box(b, x + s, y, z + s, w - 2 * s, h, d - 2 * s, fy),
        _box(b, x + s, y + s, z, w - 2 * s, h - 2 * s, d, fz),
    ]

def round_model(roots):
    n0 = n1 = 0
    for r in roots:
        for p in all_parts(r):
            out = []
            for b in p.boxes:
                rb = round_box(b); out += rb
                n0 += 1; n1 += len(rb)
            p.boxes = out
    return n0, n1
