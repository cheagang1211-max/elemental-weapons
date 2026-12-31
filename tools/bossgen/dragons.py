"""용의 무덤: 몬스터 3종 (뼈 비룡 · 비늘 파수병 · 무덤 지룡)
   python dragons.py <root> [미리보기.png]"""
import math, sys
import chronos
from chronos import *
from bosses3 import *
from bosses3 import rounded, shard, stack
from mobs3 import quad_legs

chronos.BOSS.clear(); chronos.MOB.clear(); MOB = chronos.MOB
def mob(fn): MOB[fn.__name__] = fn; return fn


@mob
def bone_drake():
    """뼈 비룡: 살이 사라진 용의 뼈대, 가슴에 꺼지지 않은 잉걸불, 찢긴 날개막"""
    m = {"bone": M(0xE6D8B8, "bone"), "old": M(0xB49C78, "bone"), "horn": M(0x5A3A30, "bone"), "web": M(0x7A2420, "leather", glow=0xFF7A2E), "fire": M(0xFF8A30, glow_all=True), "dark": M(0x2A1816, "plain")}
    neck = P("neck1", (0, -1, -5), (R(-18), 0, 0), [C(0, 0, -2, 2.4, 2.4, 4.4, "bone"), C(0, -1.8, -1, 1, 1.6, 1, "old"), C(0, -1.8, -3, 1, 1.6, 1, "old")],
             [P("neck2", (0, 0, -4), (R(22), 0, 0), [C(0, 0, -2, 2, 2, 4.2, "bone"), C(0, -1.6, -1.8, 1, 1.4, 1, "old")], [
                 P("head", (0, 0, -4), (0, 0, 0), [C(0, -1, -1.6, 5, 4, 4.6, "bone"), C(0, -.4, -5.6, 3.4, 2.4, 4.4, "bone"), C(-2.1, -1.2, -3, 1.2, 1.4, 1.6, "fire"), C(2.1, -1.2, -3, 1.2, 1.4, 1.6, "fire"), C(0, -1.8, -6.6, 1.6, .8, 1.4, "old"),
                                                   *[C(s * 1.5, 1.2, -7.2 + i * 1.4, .7, 1.3, .7, "old") for s in (-1, 1) for i in range(3)], *[C(s * 2, -3.6, 1.2 + i * 1.5, 1.2 - i * .3, 1.2, 2, "horn") for s in (-1, 1) for i in range(3)], *[C(s * 2.6, -.4, 1.2, .9, .9, 2.6, "horn") for s in (-1, 1)]],
                   [P("jaw", (0, 1.2, -1), (R(16), 0, 0), [C(0, .4, -3.2, 3, 1, 5.6, "old"), *[C(s * 1.2, -.5, -5.4 + i * 1.6, .6, 1, .6, "bone") for s in (-1, 1) for i in range(2)]])])])])
    ribs = [C(s * 3.1, .8, z, .9, 5 - abs(z) * .25, 1, "bone") for s in (-1, 1) for z in (-4, -2, 0, 2)] + [C(s * 2, 3.2, z, 2, .9, 1, "old") for s in (-1, 1) for z in (-4, -2, 0)]
    tail = chain("tail", 6, (0, 0, 5.4), 3.4, 2.2, 1, "bone", axis="z", decor=lambda i, w, h, L: [C(0, -h / 2 - .6, L / 2, .8, 1.4, 1, "old")] + ([C(0, 0, L + 1, 3.4, .8, 3, "fire")] if i == 5 else []))
    wings = [wing("right", (-2.6, -1.6, -2), "bone", "web", span=22, depth=13, fingers=3, rot=(0, R(8), R(-14))), wing("left", (2.6, -1.6, -2), "bone", "web", span=22, depth=13, fingers=3, rot=(0, R(-8), R(14)))]
    legs_ = [P(f"claw{i}", (s * 2, 2.6, 3), (R(28), 0, 0), [C(0, 2, 0, 1.3, 4, 1.3, "bone"), C(0, 4.2, -.8, 2, 1, 2.6, "old")], field=False) for i, s in enumerate((-1, 1))]
    body = P("body", (0, 9, 0), (0, 0, 0), [C(0, -1.4, 0, 2.6, 2.6, 11.4, "bone"), C(0, -1.2, -4, 6, 2.2, 3.4, "bone"), C(0, 1, -1, 3.4, 3.4, 5, "fire"), C(0, 0, 4, 4.6, 2.4, 2.6, "bone")] + ribs + [C(0, -3.2, z, .9, 1.8 - abs(z) * .1, 1.4, "old") for z in (-4, -1.6, .8, 3.2)], [neck, tail] + wings + legs_)
    return [body], m


@mob
def scale_guard():
    """비늘 파수병: 용의 피를 이은 창기병. 뿔 투구, 비늘 갑주, 언월도, 용꼬리"""
    m = {"scale": M(0x8A2428, "scale", trim=0x5A1A1C), "dark": M(0x34141A, "scale"), "gold": M(0xD8963C, "metal"), "horn": M(0xEBDCC0, "bone"), "cloth": M(0xB03A24, "cloth", trim=0xE8B050), "iron": M(0x4A3C44, "metal"), "blade": M(0xF0DEC0, "metal"), "fire": M(0xFF9A3C, glow_all=True)}
    m["face"] = FACE(m["dark"], 0xFFB040, mode="two")
    head = P("head", (0, -10, 0), (0, 0, 0), [C(0, -3.4, 0, 6.4, 6, 6, "dark", {"front": m["face"]}), C(0, -1.4, -4.4, 4, 2.6, 3.4, "scale"), C(0, -2.6, -5.6, 2, .8, 1, "gold"), C(0, -6.4, .2, 7.4, 2.2, 7.2, "scale"), C(0, -5.6, -3.8, 7.6, 1.2, .8, "gold"), C(0, -8.2, .6, 1, 2.4, 6, "cloth"),
                                                  *[C(s * (3.6 + i * .5), -7 - i * 1.5, 1.4 + i * 1.5, 1.7 - i * .4, 2.2, 1.7 - i * .4, "horn") for s in (-1, 1) for i in range(3)]])
    pole = [C(0, 8, -2, 1.2, 32, 1.2, "iron"), C(0, 24, -2, 2.6, 1.2, 2.6, "gold"), C(0, 27.4, -2.6, 1, 6, 3.4, "blade"), C(0, 31.4, -3.4, 1, 3, 2.4, "blade"), C(0, 26, .2, .8, 1.6, 2, "horn"), C(0, -8.4, -2, 1.8, 1.8, 1.8, "horn"), C(0, 25.4, -2, 1.6, 1.6, 1.6, "fire")]
    ra = arm("right", (-5.6, -8.6, 0), (3.2, 6), (3.2, 6), "scale", "horn", shoulder="gold", extra_fore=pole)
    la = arm("left", (5.6, -8.6, 0), (3.2, 6), (3.2, 6), "scale", "horn", shoulder="gold", extra_fore=[C(2, 3.4, 0, 1.2, 9, 8, "dark"), C(2.6, 3.4, 0, 1, 6.4, 5.4, "scale"), C(3.3, 3.4, 0, .8, 2.2, 2.2, "fire"), C(2.6, -1.4, 0, 1, 1.4, 3, "gold"), C(2.6, 8, 0, 1, 1.4, 2, "gold")])
    tail = chain("tail", 5, (0, 1.6, 2.4), 4, 3.4, 1.4, "scale", axis="z", decor=lambda i, w, h, L: [C(0, -h / 2 - .5, L / 2, .8, 1.2, 1.6, "cloth")]); tail.rot = (R(-32), 0, 0)
    skirt = [P(f"sway{c}1", (x, 1.6, z), (0, 0, 0), [C(0, 4, 0, 2.8, 8, .9, "cloth")], field=False) for c, x, z in (("A", 0, -2.8), ("B", -2.8, 2.4), ("C", 2.8, 2.4))]
    body = P("body", (0, 0, 0), (0, 0, 0), [C(0, -4, 0, 8.4, 12, 5, "scale"), C(0, -8.2, 0, 9, 2, 5.6, "gold"), C(0, 1.4, 0, 8.8, 1.8, 5.4, "iron"), C(0, 1.4, -3, 2.4, 2.2, .7, "gold"), C(0, -5, -2.9, 3, 3, .7, "gold"), C(0, -5, -3.3, 1.6, 1.6, .6, "fire"), *[C(s * 2.6, y, -2.7, 2, 1.4, .6, "dark") for s in (-1, 1) for y in (-2.4, -.6)]], [head, ra, la, tail] + skirt)
    return [body, leg("right_leg", (-2.2, 2, 0), (3.6, 11), (3.4, 11), "scale", "gold", None), leg("left_leg", (2.2, 2, 0), (3.6, 11), (3.4, 11), "scale", "gold", None)], m


@mob
def grave_wyrm():
    """무덤 지룡: 등에 묘비와 부러진 검을 인 채 기어 다니는 늙은 용. 앞발로 땅을 내리침"""
    m = {"hide": M(0x57423A, "scale", trim=0x8A5A34), "belly": M(0xA8845A, "plate", trim=0x5A3A28), "horn": M(0xE6D4AE, "bone"), "stone": M(0x7C7884, "stone"), "iron": M(0x8E93A4, "metal"), "gold": M(0xC8963C, "metal"), "fire": M(0xFF8A30, glow_all=True), "moss": M(0x6A7A3A, "fur")}
    jaw = P("jaw", (0, 1.8, -3), (R(10), 0, 0), [C(0, .8, -3, 6.4, 1.8, 7, "belly"), *[C(s * 2.6, -.6, -5.6 + i * 1.8, .9, 1.6, .9, "horn") for s in (-1, 1) for i in range(3)]])
    head = P("head", (0, -1, -11), (0, 0, 0), [C(0, -1, -2, 8, 6, 6.4, "hide"), C(0, 0, -6.8, 6.2, 4, 5, "hide"), C(-3.4, -1.8, -4.8, 1.4, 1.4, 1.8, "fire"), C(3.4, -1.8, -4.8, 1.4, 1.4, 1.8, "fire"), C(0, -2.8, -7.6, 2, 2.6, 2, "horn"), C(0, -4.6, -8, 1.2, 2, 1.2, "horn"),
                                                    *[C(s * 1.6, -1.6, -9.4, 1, .8, .5, "fire") for s in (-1, 1)], *[C(s * (4.2 + i * .9), -3.2 - i * .7, .6 + i * 1.6, 2 - i * .5, 2 - i * .4, 2.6, "horn") for s in (-1, 1) for i in range(3)], *[C(s * 2.6, 2, -8.6 + i * 1.8, .8, 1.4, .8, "horn") for s in (-1, 1) for i in range(3)]], [jaw])
    tail = chain("tail", 5, (0, 0, 9), 5, 7, 2.4, "hide", axis="z", h0=6, h1=2, decor=lambda i, w, h, L: [C(0, -h / 2 - .8, L / 2, 1.2, 1.8, 2, "horn")] + ([C(s * 2.2, 0, L, 2.4, 1, 1.6, "horn") for s in (-1, 1)] if i == 4 else [])); tail.rot = (R(-10), 0, 0)
    grave = [C(0, -9.4, 2, 6, 9, 2, "stone"), C(0, -14.2, 2, 4, 1.4, 2, "stone"), C(0, -10.6, .8, 1, 4, .5, "gold"), C(0, -11.4, .8, 3, 1, .5, "gold"), C(0, -5.4, 2, 8, 1.6, 4, "moss")]
    sword = P("blade_back", (3.2, -4, -4), (R(-14), 0, R(16)), [C(0, -5, 0, 1.6, 9, .7, "iron"), C(0, -9.8, 0, 4.4, 1.1, 1.2, "gold"), C(0, -11.6, 0, .9, 3, .9, "iron")], field=False)
    body = P("body", (0, 12, 0), (0, 0, 0), rounded(0, -.6, 0, 13, 9.4, 19, "hide", 1) + [C(0, 4, 0, 10, 1.6, 16, "belly"), C(0, -1.4, -9.4, 9, 7, 3, "hide")] + [C(s * 5, -5.2, z, 1.4, 2.6, 2, "horn") for s in (-1, 1) for z in (-7, 6.4)] + [C(0, -6, z, 1.4, 2.4, 2, "horn") for z in (-7.4, 6.6)] + grave, [head, tail, sword])
    return [body] + quad_legs(14, 5.4, -6.4, 6.4, (5, 5.6), (4.4, 5), "hide", "belly", "horn"), m


if __name__ == "__main__":
    src = open(chronos.__file__, encoding="utf-8").read().split('if __name__ == "__main__":')[1]
    import textwrap
    BOSS = {}
    exec(compile(textwrap.dedent(src).replace("tools/bossgen/chronos.py", "tools/bossgen/dragons.py"), "main", "exec"))
