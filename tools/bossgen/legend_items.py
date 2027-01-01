"""전설의 보스 5종: 핵·소환석 그림, 이름, 제작법   python legend_items.py <root>   (boss_items.py 의 그리기 함수를 빌려 씀)"""
import os, sys
root = sys.argv[1]
src = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "boss_items.py"), encoding="utf-8").read()
exec(compile(src[:src.index("ko = {}; en = {}")], "boss_items", "exec"))
NEW = {   # 아이디: (한국어, 영어, 핵 중심, 핵 바깥, 테두리, 룬)
 "valkar": ("적룡기사 발카르", "Valkar", 0xFFE0A0, 0xD02A20, 0xD8963C, 0xFF6048),
 "ossarion": ("뼈의 용왕 오사리온", "Ossarion", 0xE8FFF6, 0x1E9A80, 0xE2D6BC, 0x58FFD8),
 "mobius": ("뒤틀린 사도 뫼비우스", "Mobius", 0xF0E4FF, 0x6A3AC0, 0xB8B4D8, 0xB890FF),
 "penrose": ("무한 회랑 펜로즈", "Penrose", 0xFFFFFF, 0x4A7AD8, 0x8A84A8, 0x90E8FF),
 "aeterna": ("시공의 지배자 아이테르나", "Aeterna", 0xFFFFFF, 0xC070F0, 0xFFD060, 0xFFC8FF)}
ko, en = {}, {}
for i, (b, (k, e, ci, co, rim, rune)) in enumerate(NEW.items()):
    core(ci, co, rim).save(f"{A}/textures/item/{b}_core.png"); stone(rune, i + 31).save(f"{A}/textures/item/{b}_summon.png")
    for n in (f"{b}_core", f"{b}_summon"):
        w(f"{A}/models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"elementalweapons:item/{n}"}})
        w(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"elementalweapons:item/{n}"}})
    s = k.split(" ")[-1]
    ko.update({f"entity.elementalweapons.{b}": k, f"item.elementalweapons.{b}_core": f"{s}의 핵", f"item.elementalweapons.{b}_summon": f"{s}의 소환석"})
    en.update({f"entity.elementalweapons.{b}": e, f"item.elementalweapons.{b}_core": f"{e}'s Core", f"item.elementalweapons.{b}_summon": f"{e} Summoning Stone"})
for lang, d in (("ko_kr", ko), ("en_us", en)):
    p = f"{A}/lang/{lang}.json"; cur = json.load(open(p, encoding="utf-8")); cur.update(d); w(p, cur)
E_ = lambda n: f"elementalweapons:{n}"
def recipe(b, pat, **key): w(f"{D}/{b}_summon.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pat, "key": {k: E_(v) for k, v in key.items()}, "result": {"id": E_(f"{b}_summon"), "count": 1}})
recipe("valkar", ["SOS", "OCO", "SOS"], S="dragon_scale", O="orichalcum_ingot", C="ignis_core")
recipe("ossarion", ["SES", "ECE", "SNS"], S="dragon_scale", E="element_essence", C="valkar_core", N="nox_core")
recipe("mobius", ["SOS", "OCO", "SOS"], S="space_shard", O="orichalcum_ingot", C="nox_core")
recipe("penrose", ["SES", "ECE", "SNS"], S="space_shard", E="element_essence", C="mobius_core", N="crystal_golem_core")
recipe("aeterna", ["TOS", "ECE", "TPS"], T="time_shard", S="space_shard", E="element_essence", C="chrono_core", O="ossarion_core", P="penrose_core")
