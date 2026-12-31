"""토포스: 몬스터 3종 (접힌 추적자 · 관측안 · 공허 거신)
   python spacemobs.py <root> [미리보기.png]"""
import math, sys
import chronos
from chronos import *
from bosses3 import *
from bosses3 import rounded, shard, stack

chronos.BOSS.clear(); chronos.MOB.clear(); MOB = chronos.MOB
def mob(fn): MOB[fn.__name__] = fn; return fn
def frame(cx, cy, cz, h, w, mat):
    out = []
    for s in (-1, 1):
        for t in (-1, 1): out += [C(cx, cy + s * h, cz + t * h, 2 * h + w, w, w, mat), C(cx + s * h, cy, cz + t * h, w, 2 * h - w, w, mat), C(cx + s * h, cy + t * h, cz, w, w, 2 * h - w, mat)]
    return out


@mob
def fold_stalker():
    """접힌 추적자: 토막 난 몸이 서로 닿지 않은 채 떠 있는 그림자. 두 팔이 긴 각진 칼날"""
    m = {"void": M(0x2A2350, "plate", trim=0x8A6CFF), "dark": M(0x131028, "plain"), "edge": M(0xCFC8F4, "metal"), "rift": M(0x8FE4FF, glow_all=True), "gem": M(0xB06CFF, "gem", glow=0xE0B8FF), "cloth": M(0x44348C, "cloth", trim=0xCFC8F4)}
    m["face"] = FACE(m["dark"], 0x8FE4FF, mode="two")
    head = P("head", (0, -11.4, 0), (0, 0, 0), [C(0, -3.4, 0, 6, 6, 6, "dark", {"front": m["face"]}), C(0, -7.4, 0, 6.6, 1.2, 6.6, "void"), C(-3.8, -4, 0, 1, 5, 5, "void"), C(3.8, -4, 0, 1, 5, 5, "void"), C(0, -10, 0, 2.6, 2.6, 2.6, "gem"), C(-3.4, -10.4, 1, 1.4, 1.4, 1.4, "rift"), C(3.4, -9.6, 1, 1.4, 1.4, 1.4, "rift")])
    blade_ = lambda: [C(0, 3, 0, 3.6, 5, 3.6, "void"), C(0, 7, 0, 4.4, 1.4, 4.4, "edge"), C(0, 13, -.6, 1.4, 10, 4, "edge"), C(0, 13, -2.8, 1, 9, 1, "rift"), C(0, 20, -1.2, 1.2, 5, 2.6, "edge"), C(0, 24, -1.8, 1, 3, 1.2, "rift")]
    ra = arm("right", (-6.6, -9.2, 0), (3, 5), (3, 5), "void", None, extra_upper=[C(-.6, -1.4, 0, 4.6, 3, 5, "edge"), C(-.6, -3.8, 0, 2, 1.4, 2, "rift")], extra_fore=blade_())
    la = arm("left", (6.6, -9.2, 0), (3, 5), (3, 5), "void", None, extra_upper=[C(.6, -1.4, 0, 4.6, 3, 5, "edge"), C(.6, -3.8, 0, 2, 1.4, 2, "rift")], extra_fore=blade_())
    halo = P("halo", (0, -7, 5), (0, 0, 0), [C(math.cos(i * math.pi / 4) * 7, math.sin(i * math.pi / 4) * 7, 0, 2 if i % 2 else 1.4, 2 if i % 2 else 1.4, 1.2, "gem" if i % 2 else "rift") for i in range(8)], field=False)
    skirt = [P(f"sway{c}1", (x, 4.2, z), (0, 0, 0), [C(0, 4, 0, 3, 8, .9, "cloth"), C(0, 9.4, 0, 1.6, 1.6, .9, "rift")], field=False) for c, x, z in (("A", 0, -2.8), ("B", -2.8, 2.4), ("C", 2.8, 2.4))]
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -7.4, 0, 9, 5, 5.4, "void"), C(0, -10.4, 0, 6, .8, 4, "edge"), C(0, -2.6, 0, 6.4, 3, 4.4, "dark"), C(0, -4.4, 0, 3, .8, 3, "rift"), C(0, 1.6, 0, 7.6, 3.4, 5, "void"), C(0, -.4, 0, 3, .8, 3, "rift"), C(0, -7.4, -3, 2.8, 2.8, .8, "gem"), C(0, 1.6, -2.8, 7.8, 1, .6, "edge")], [head, ra, la, halo] + skirt)
    return [body, leg("right_leg", (-2.2, 4, 0), (3, 10), (2.6, 10), "void", "edge", None), leg("left_leg", (2.2, 4, 0), (3, 10), (2.6, 10), "void", "edge", None)], m


@mob
def prism_eye():
    """관측안: 겹겹의 입방체 틀 속에 갇힌 눈. 틀이 저마다 다른 방향으로 돎"""
    m = {"edge": M(0xCFC8F4, "metal"), "void": M(0x2A2350, "plate", trim=0x8A6CFF), "white": M(0xEAE6FF, "plain"), "iris": M(0xB06CFF, "gem", glow=0xE0B8FF), "pupil": M(0x0A0818, "plain"), "rift": M(0x8FE4FF, glow_all=True)}
    outer = P("halo", (0, 0, 0), (R(18), R(24), 0), frame(0, 0, 0, 7, 1.3, "edge") + [C(a * 7, b * 7, c * 7, 2.4, 2.4, 2.4, "rift") for a in (-1, 1) for b in (-1, 1) for c in (-1, 1)], field=False)
    inner = P("ring", (0, 0, 0), (0, 0, R(45)), frame(0, 0, 0, 4.8, 1, "void"), field=False)
    head = P("head", (0, 0, 0), (0, 0, 0), rounded(0, 0, 0, 7, 7, 7, "white", 1) + [C(0, 0, -3.7, 4.6, 4.6, .8, "iris"), C(0, 0, -4.2, 2, 3.2, .6, "pupil"), C(-1.2, -1.2, -4.5, 1, 1, .4, "rift"), C(0, -4, 0, 7.6, 1.2, 7.6, "void"), C(0, 4, 0, 7.6, 1.2, 7.6, "void")])
    tail = chain("tail", 4, (0, 8, 0), 2.6, 2.4, 1, "void", axis="y", decor=lambda i, w, h, L: [C(0, L * .5, 0, w + .8, .8, w + .8, "edge")] + ([C(0, L + 1, 0, 1.6, 2, 1.6, "rift")] if i == 3 else []))
    wings = [P(f"sway{c}1", (x, 0, 2), (0, R(25 * (1 if x > 0 else -1)), 0), [C(x * .28, 0, 0, 5, 3, .8, "void"), C(x * .62, 0, 0, 1.4, 1.4, 1.4, "rift")], field=False) for c, x in (("A", -9), ("B", 9))]
    return [P("body", (0, 8, 0), (0, 0, 0), [C(0, 0, 3.4, 3, 3, 1, "edge")], [head, outer, inner, tail] + wings)], m


@mob
def void_colossus():
    """공허 거신: 무너진 신전 조각들이 검은 핵 둘레에 사람 꼴로 뭉친 것. 큐브 주먹으로 내리침"""
    m = {"stone": M(0xB8B2D8, "stone"), "slab": M(0x7A70B4, "plate", trim=0xE4DEFF), "void": M(0x17132C, "plate", trim=0x8A6CFF), "rift": M(0x8FE4FF, glow_all=True), "gem": M(0xB06CFF, "gem", glow=0xE0B8FF), "edge": M(0xE4DEFF, "metal")}
    m["face"] = FACE(m["void"], 0x8FE4FF, mode="two")
    head = P("head", (0, -23, -3), (0, 0, 0), [C(0, -3, 0, 8, 7, 7, "void", {"front": m["face"]}), C(0, -7.4, 0, 10, 2, 9, "slab"), C(-5.4, -3, 0, 2, 6, 6, "stone"), C(5.4, -3, 0, 2, 6, 6, "stone"), C(0, -10.4, 0, 3, 3, 3, "gem"), C(-4, -10, 0, 2, 2.4, 2, "stone"), C(4, -10, 0, 2, 2.4, 2, "stone")])
    fist = lambda: [C(0, 4, 0, 7, 6, 7, "stone"), C(0, 8, 0, 4, 1.4, 4, "rift"), C(0, 13, 0, 10, 9, 10, "slab"), C(0, 13, -5.4, 5, 5, .8, "void"), C(0, 13, -5.9, 2.6, 2.6, .6, "gem"), C(0, 18.4, 0, 8, 1.2, 8, "edge")]
    ra = arm("right", (-13, -19, 0), (6, 9), (5, 8), "stone", None, extra_upper=[C(-1, -2, 0, 11, 6, 11, "slab"), C(-1, -5.8, 0, 7, 1.4, 7, "edge"), C(-1, -9, 0, 4, 4, 4, "gem")], extra_fore=fist())
    la = arm("left", (13, -19, 0), (6, 9), (5, 8), "stone", None, extra_upper=[C(1, -2, 0, 11, 6, 11, "slab"), C(1, -5.8, 0, 7, 1.4, 7, "edge"), C(1, -9, 0, 4, 4, 4, "gem")], extra_fore=fist())
    core = P("halo", (0, -11, -4), (R(20), R(30), 0), frame(0, 0, 0, 4, 1, "edge"), field=False)
    halo = P("ring", (0, -20, 9), (0, 0, 0), [C(math.cos(i * math.pi / 5) * 13, math.sin(i * math.pi / 5) * 13, 0, 3.4 if i % 2 else 2.4, 3.4 if i % 2 else 2.4, 2, "slab" if i % 2 else "rift") for i in range(10)], field=False)
    body = P("body", (0, 2, 0), (0, 0, 0), [C(0, -18, 0, 20, 7, 11, "slab"), C(0, -21.8, 0, 12, 1.4, 8, "edge"), C(0, -11, 0, 12, 6, 7, "void"), C(0, -11, -3.8, 4, 4, 1.4, "rift"), C(-8, -11, 0, 3, 5, 6, "stone"), C(8, -11, 0, 3, 5, 6, "stone"), C(0, -4.6, 0, 15, 5, 9, "stone"), C(0, -7.6, 0, 8, .9, 6, "rift"), C(0, -4.6, -4.8, 4, 4, .8, "gem"), C(0, -1.4, 0, 12, 1.4, 8, "edge")], [head, ra, la, core, halo])
    return [body, leg("right_leg", (-5, 3, 0), (6, 10), (5.6, 10), "stone", "slab", None), leg("left_leg", (5, 3, 0), (6, 10), (5.6, 10), "stone", "slab", None)], m


if __name__ == "__main__":
    src = open(chronos.__file__, encoding="utf-8").read().split('if __name__ == "__main__":')[1]
    import textwrap
    BOSS = {}
    exec(compile(textwrap.dedent(src).replace("tools/bossgen/chronos.py", "tools/bossgen/spacemobs.py"), "main", "exec"))
