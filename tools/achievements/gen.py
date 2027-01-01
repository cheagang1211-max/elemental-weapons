"""이 세계 전용 도전과제 생성 (바닐라 도전과제는 AdvancementFilterMixin 이 없앰)
사용법: python3 tools/achievements/gen.py <프로젝트 루트>
코드에서 주는 것(trigger impossible)은 Achieve.java 가 criterion "done" 으로 줌."""
import sys, os, json, shutil
ROOT = sys.argv[1]; NS = "elementalweapons"
OUT = f"{ROOT}/src/main/resources/data/{NS}/advancement"
shutil.rmtree(OUT, ignore_errors=True)

def I(x): return x if ":" in x else f"{NS}:{x}"
CODE = {"done": {"trigger": "minecraft:impossible"}}
def adv(path, parent, icon, title, desc, crit=None, frame="task", bg=None, hidden=False, req=None, toast=True):
    if parent:   # 보상 안내 (Achieve.reward 와 같게)
        desc += {"task": "\n§a보상: 원소 가루 8 · 강화석 2 · 경험치", "goal": "\n§6보상: 원소 가루 24 · 강화석 6 · 가호석 1 · 경험치",
                 "challenge": "\n§d보상: 원소 정수 1 · 강화석 12 · 가호석 3 · 경험치 1레벨분"}[frame]
    d = {"display": {"icon": {"id": I(icon)}, "title": title, "description": desc, "frame": frame,
                     "show_toast": toast, "announce_to_chat": toast, "hidden": hidden}}
    if bg: d["display"]["background"] = bg
    if parent: d["parent"] = f"{NS}:{parent}"
    d["criteria"] = crit or CODE
    if req: d["requirements"] = req
    os.makedirs(os.path.dirname(f"{OUT}/{path}.json"), exist_ok=True)
    json.dump(d, open(f"{OUT}/{path}.json", "w"), ensure_ascii=False, indent="\t")

TICK = {"start": {"trigger": "minecraft:tick"}}
def has(*items): return {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": I(i)} for i in items]}}
def biome(b): return {"trigger": "minecraft:impossible"}   # 지역 도착은 Achieve.java 가 줌 (criterion = 바이옴 id 또는 "v")

# ───────────── 1. 원소의 여정 (성장) ─────────────
J = "journey"
adv(f"{J}/root", None, "fire_sword", "원소의 여정", "하늘 위 원소 세계에 첫발을 디뎠다", TICK, bg=f"{NS}:block/aether_stone", toast=False)
adv(f"{J}/class", f"{J}/root", "wooden_sword", "운명의 갈림길", "직업을 정한다")
adv(f"{J}/evolve", f"{J}/class", "electric_staff", "원소의 각성", "10레벨에 속성을 골라 무기를 진화시킨다")
adv(f"{J}/skill", f"{J}/evolve", "wind_dagger", "손끝의 기술", "Z·X·C 스킬을 처음 쓴다")
adv(f"{J}/finisher", f"{J}/skill", "fire_greatsword", "삼연격", "좌클릭 3연타로 마무리 기술을 터뜨린다")
adv(f"{J}/grand", f"{J}/finisher", "light_book", "천지를 가르는 일격", "Shift+우클릭 대형 기술을 쓴다", frame="goal")
adv(f"{J}/lv30", f"{J}/evolve", "experience_bottle".replace("experience_bottle", "minecraft:experience_bottle"), "숙련자", "30레벨에 이른다")
adv(f"{J}/lv60", f"{J}/lv30", "minecraft:experience_bottle", "베테랑", "60레벨에 이른다")
adv(f"{J}/lv100", f"{J}/lv60", "minecraft:nether_star", "영웅", "100레벨에 이른다", frame="goal")
adv(f"{J}/lv150", f"{J}/lv100", "minecraft:nether_star", "살아 있는 전설", "150레벨에 이른다", frame="goal")
adv(f"{J}/lv200", f"{J}/lv150", "element_essence", "원소의 화신", "최고 레벨 200에 이른다", frame="challenge")
adv(f"{J}/paragon", f"{J}/lv200", "element_essence", "한계 너머", "파라곤 레벨을 처음 올린다", frame="challenge")
adv(f"{J}/job2", f"{J}/lv60", "minecraft:writable_book", "두 갈래 길", "전직 교관의 시험을 통과해 2차 전직을 한다", frame="goal")
adv(f"{J}/job3", f"{J}/job2", "minecraft:enchanted_book", "정점에 선 자", "3차 전직을 마친다", frame="challenge")
adv(f"{J}/second", f"{J}/class", "minecraft:armor_stand", "또 다른 나", "두 번째 캐릭터를 키우기 시작한다")
adv(f"{J}/duel", f"{J}/class", "minecraft:iron_sword", "투기장의 첫 승리", "투기장 결투에서 이긴다")
adv(f"{J}/duel10", f"{J}/duel", "minecraft:golden_sword", "투기장의 패자", "투기장 결투에서 10번 이긴다", frame="challenge")

# ───────────── 2. 천공 탐험 ─────────────
E = "explore"
BIOMES = [("capital_gardens", "수도 정원", "minecraft:bell"), ("thunder_plateau", "뇌전 고원", "storm_crystal"), ("volcanic_plains", "화산 평원", "ember_crystal"),
          ("azure_forest", "청해의 숲", "tide_crystal"), ("blossom_forest", "꽃의 숲", "bloom_crystal"), ("gale_highlands", "바람의 고원", "gale_crystal"),
          ("shadow_woods", "그림자 숲", "umbral_crystal"), ("radiant_plains", "빛의 평원", "radiant_crystal"), ("elemental_ocean", "원소의 바다", "minecraft:heart_of_the_sea"),
          ("elemental_abyss", "원소의 심연", "minecraft:sculk")]
adv(f"{E}/root", None, "minecraft:feather", "천공 탐험", "끝없이 펼쳐진 하늘섬을 누빈다", TICK, bg=f"{NS}:block/radiant_grass_top", toast=False)
adv(f"{E}/capital_gardens", f"{E}/root", "minecraft:bell", "수도에 오다", "거점 수도의 정원에 들어선다", {"v": biome("capital_gardens")})
for b, name, icon in BIOMES[1:9]:
    adv(f"{E}/{b}", f"{E}/capital_gardens", icon, f"{name}에 발을 딛다", f"{name}에 간다", {"v": biome(b)})
adv(f"{E}/elemental_abyss", f"{E}/elemental_ocean", "minecraft:sculk", "심연을 들여다본 자", "멀리 떨어진 원소의 심연에 들어선다", {"v": biome("elemental_abyss")}, frame="goal")
adv(f"{E}/all", f"{E}/elemental_abyss", "minecraft:filled_map", "천공의 지도", "하늘 세계의 모든 지역을 밟는다",
    {b: biome(b) for b, _, _ in BIOMES}, frame="challenge", req=[[b] for b, _, _ in BIOMES])
adv(f"{E}/mine", f"{E}/capital_gardens", "aether_pickaxe", "결정 광맥", "천공성의 입구를 지나 원소 결정 광산에 들어간다")
adv(f"{E}/summit", f"{E}/capital_gardens", "minecraft:bell", "정상의 종", "정상의 종을 울려 오늘의 하사품을 받는다")

# ───────────── 3. 보스 토벌 ─────────────
B = "bosses"
BOSS = [("voltra", "뇌신 볼트라", "voltra_core", None),
        ("ignis", "화염룡 이그니스", "ignis_core", "voltra"), ("marina", "심해의 여왕 마리나", "marina_core", "voltra"), ("silva", "고대수 실바", "silva_core", "voltra"),
        ("zephyros", "폭풍새 제피로스", "zephyros_core", "voltra"), ("nox", "그림자 군주 녹스", "nox_core", "voltra"), ("lumiel", "성기사 루미엘", "lumiel_core", "voltra"),
        ("crystal_golem", "수정 골렘", "crystal_golem_core", "lumiel"), ("lava_queen", "용암 거미 여왕", "lava_queen_core", "ignis"),
        ("frost_giant", "얼음 거인", "frost_giant_core", "marina"), ("sphinx", "사막 스핑크스", "sphinx_core", "zephyros"),
        ("steam_colossus", "증기 거신", "steam_colossus_core", "lava_queen"), ("storm_wyvern", "뇌운 와이번", "storm_wyvern_core", "sphinx"),
        ("twilight_twins", "황혼의 쌍둥이", "twilight_twins_core", "nox"), ("hydra", "독꽃 히드라", "hydra_core", "silva"),
        ("escapel", "태엽 기사단장 에스카펠", "escapel_core", "storm_wyvern"), ("chrono", "시계태엽 거신 크로노", "chrono_core", "escapel"),
        ("valkar", "적룡기사 발카르", "valkar_core", "chrono"), ("ossarion", "뼈의 용왕 오사리온", "ossarion_core", "valkar"),
        ("mobius", "뒤틀린 사도 뫼비우스", "mobius_core", "chrono"), ("penrose", "무한 회랑 펜로즈", "penrose_core", "mobius")]
adv(f"{B}/root", None, "rift_key", "보스 토벌", "원소 세계를 지배하는 강대한 존재들에 맞선다", TICK, bg=f"{NS}:block/abyss_stone", toast=False)
for bid, name, icon, par in BOSS:
    fusion = bid in ("steam_colossus", "storm_wyvern", "twilight_twins", "hydra", "escapel", "chrono", "valkar", "ossarion", "mobius", "penrose")
    adv(f"{B}/{bid}", f"{B}/{par or 'root'}", icon, f"{name} 토벌", f"{name}을(를) 쓰러뜨린다", frame="goal" if fusion else "task")
adv(f"{B}/prima", f"{B}/twilight_twins", "prima_core", "근원에 닿다", "최종 보스 원소의 근원 프리마를 쓰러뜨린다", frame="challenge")
adv(f"{B}/aeterna", f"{B}/penrose", "aeterna_core", "영원 너머", "시공의 지배자 아이테르나를 쓰러뜨린다", frame="challenge")
ALL = [b[0] for b in BOSS] + ["prima", "aeterna"]
adv(f"{B}/all", f"{B}/prima", "element_essence", "원소 세계의 정복자", "모든 보스를 한 번 이상 쓰러뜨린다",
    {b: {"trigger": "minecraft:impossible"} for b in ALL}, frame="challenge", req=[[b] for b in ALL])

# ───────────── 4. 장인의 길 (재료·강화) ─────────────
C = "craft"
CRYST = ["storm_crystal", "ember_crystal", "tide_crystal", "bloom_crystal", "gale_crystal", "umbral_crystal", "radiant_crystal"]
adv(f"{C}/root", None, "aether_pickaxe", "장인의 길", "새로운 광물과 재료로 장비를 단련한다", TICK, bg=f"{NS}:block/orichalcum_ore", toast=False)
adv(f"{C}/dust", f"{C}/root", "element_dust", "반짝이는 가루", "원소 가루를 얻는다", {"v": has("element_dust")})
adv(f"{C}/crystal", f"{C}/dust", "radiant_crystal", "원소 결정", "원소 결정을 하나 얻는다", {c: has(c) for c in CRYST}, req=[CRYST])
adv(f"{C}/all_crystals", f"{C}/crystal", "umbral_crystal", "일곱 빛깔", "일곱 가지 원소 결정을 모두 모은다", {c: has(c) for c in CRYST}, frame="goal", req=[[c] for c in CRYST])
adv(f"{C}/aether", f"{C}/root", "aether_ingot", "하늘의 금속", "에테르 주괴를 얻는다", {"v": has("aether_ingot")})
adv(f"{C}/aether_armor", f"{C}/aether", "aether_chestplate", "에테르의 가호", "에테르 갑옷 한 벌을 모두 갖춘다",
    {"v": has("aether_helmet", "aether_chestplate", "aether_leggings", "aether_boots")})
adv(f"{C}/orichalcum", f"{C}/aether", "orichalcum_ingot", "전설의 금속", "오리하르콘 주괴를 얻는다", {"v": has("orichalcum_ingot")}, frame="goal")
adv(f"{C}/orichalcum_armor", f"{C}/orichalcum", "orichalcum_chestplate", "오리하르콘의 갑주", "오리하르콘 갑옷 한 벌을 모두 갖춘다",
    {"v": has("orichalcum_helmet", "orichalcum_chestplate", "orichalcum_leggings", "orichalcum_boots")}, frame="challenge")
adv(f"{C}/stone", f"{C}/root", "enhance_stone", "강화석", "강화석을 얻는다", {"v": has("enhance_stone")})
adv(f"{C}/enh5", f"{C}/stone", "enhance_stone", "날이 서다", "무기를 +5까지 강화한다")
adv(f"{C}/enh10", f"{C}/enh5", "bless_stone", "명검", "무기를 +10까지 강화한다", frame="goal")
adv(f"{C}/enh15", f"{C}/enh10", "bless_stone", "신의 무기", "무기를 +15까지 강화한다", frame="goal")
adv(f"{C}/enh30", f"{C}/enh15", "minecraft:nether_star", "끝에 닿은 날", "무기를 최대치 +30까지 강화한다", frame="challenge")
adv(f"{C}/core", f"{C}/stone", "nox_core", "핵의 힘", "보스의 핵으로 개인 강화를 처음 한다", frame="goal")
adv(f"{C}/essence", f"{C}/core", "element_essence", "원소의 정수", "원소 정수를 얻는다", {"v": has("element_essence")}, frame="goal")
adv(f"{C}/rift", f"{C}/root", "rift_key", "균열의 열쇠", "균열의 열쇠를 손에 넣는다", {"v": has("rift_key")})

# ───────────── 5. 시간의 끝 (크로노스·시련의 탑·의뢰) ─────────────
T = "time"
adv(f"{T}/root", None, "chrono_watch", "시간의 끝", "하늘 끝 시계 도시와 시련의 탑, 그리고 날마다 오는 의뢰", TICK, bg="minecraft:block/cut_copper", toast=False)
adv(f"{T}/arrive", f"{T}/root", "minecraft:clock", "멈춘 시간의 도시", "시간의 문을 지나 크로노스에 닿는다")
adv(f"{T}/shard", f"{T}/arrive", "time_shard", "부서진 시간", "시간의 파편을 얻는다", {"v": has("time_shard")})
adv(f"{T}/watch", f"{T}/shard", "chrono_watch", "되감는 손", "시간의 회중시계를 손에 넣는다", {"v": has("chrono_watch")}, frame="goal")
adv(f"{T}/tower", f"{T}/arrive", "minecraft:lodestone", "첫 계단", "시련의 탑 한 층을 넘는다")
adv(f"{T}/tower10", f"{T}/tower", "minecraft:copper_block", "얼어붙은 문 앞", "시련의 탑 10층을 넘는다", frame="goal")
adv(f"{T}/tower20", f"{T}/tower10", "minecraft:lightning_rod", "구름 위의 계단", "시련의 탑 20층을 넘는다", frame="goal")
adv(f"{T}/star", f"{T}/arrive", "minecraft:spyglass", "별을 잇는 손", "천문대에서 별자리를 완성한다", frame="task")
adv(f"{T}/chronomancer", f"{T}/shard", "chronos_clockhand", "시간의 주인", "멈춘 시계를 되살려 시간술사의 길을 연다", frame="goal")
adv(f"{T}/garden", f"{T}/arrive", "minecraft:flowering_azalea", "기다림의 열매", "시간의 화분에서 작물을 거둔다", frame="task")
adv(f"{T}/engrave", f"{T}/shard", "minecraft:smithing_table", "몸에 새긴 태엽", "태엽 각인 하나를 끝까지 새긴다", frame="goal")
adv(f"{T}/hours", f"{T}/arrive", "minecraft:lectern", "열두 시각의 이야기", "도시에 숨은 시각의 조각 열둘을 모두 찾는다", frame="challenge")
adv(f"{T}/event", f"{T}/arrive", "minecraft:bell", "종이 부르는 곳", "크로노스 들판의 사건을 해결한다", frame="task")
adv(f"{T}/event10", f"{T}/event", "minecraft:clock", "들판의 파수꾼", "크로노스 들판의 사건을 열 번 해결한다", frame="goal")
adv(f"{T}/race", f"{T}/arrive", "minecraft:target", "시간과 달리기", "시간 경주를 완주한다", frame="task")
adv(f"{T}/race_gold", f"{T}/race", "minecraft:gold_block", "시간보다 빠르게", "세 경주에서 모두 금메달을 딴다", frame="challenge")
adv(f"{T}/heart", f"{T}/arrive", "minecraft:beacon", "뛰는 심장", "태엽 심장 지키기에서 한 물결을 막는다", frame="task")
adv(f"{T}/heart10", f"{T}/heart", "minecraft:redstone_block", "멈추지 않는 도시", "태엽 심장을 열 물결 끝까지 지킨다", frame="challenge")
adv(f"{T}/tower30", f"{T}/tower20", "minecraft:gold_block", "시간의 꼭대기", "시련의 탑 30층을 넘는다", frame="challenge")
adv(f"{T}/isles", f"{T}/arrive", "minecraft:pink_petals", "새벽, 황혼, 자정", "크로노스에 이어진 테마 마을 셋을 모두 찾아간다", frame="goal")
adv(f"{T}/quest", f"{T}/root", "minecraft:paper", "첫 의뢰", "오늘의 의뢰 하나를 끝내고 보상을 받는다")
adv(f"{T}/quest7", f"{T}/quest", "minecraft:writable_book", "한결같은 사람", "이레 동안 날마다 의뢰를 모두 끝낸다", frame="challenge")

# ───────────── 6. 용의 무덤 ─────────────
D = "dragon"
adv(f"{D}/root", None, "dragon_fangblade", "용의 무덤", "마지막 용왕의 뼈가 누운 잿빛 섬", TICK, bg="minecraft:block/blackstone", toast=False)
adv(f"{D}/arrive", f"{D}/root", "minecraft:bone_block", "뼈가 이룬 산", "용의 문을 지나 용의 무덤에 닿는다")
adv(f"{D}/scale", f"{D}/arrive", "dragon_scale", "식지 않은 비늘", "용의 비늘을 얻는다", {"v": has("dragon_scale")})
adv(f"{D}/guardian", f"{D}/scale", "minecraft:dragon_egg", "무덤지기", "수호룡 바르곤을 쓰러뜨린다", frame="goal")
adv(f"{D}/dragonlord", f"{D}/guardian", "dragon_fangblade", "용왕의 피", "레전더리 직업 용제의 길을 연다", frame="challenge")

# ================================ 8. 토포스 (공간술사)
D = "space"
adv(f"{D}/root", None, "topos_tesseract", "토포스", "위와 아래가 부서진 공간의 하늘", TICK, bg="minecraft:block/purpur_block", toast=False)
adv(f"{D}/arrive", f"{D}/root", "minecraft:purpur_pillar", "거꾸로 선 도시", "공간의 문을 지나 토포스에 닿는다")
adv(f"{D}/shard", f"{D}/arrive", "space_shard", "모서리가 없는 조각", "공간의 조각을 얻는다", {"v": has("space_shard")})
adv(f"{D}/guardian", f"{D}/shard", "minecraft:lodestone", "부서진 하늘의 파수자", "공간의 파수자 테세온을 쓰러뜨린다", frame="goal")
adv(f"{D}/spatialist", f"{D}/guardian", "topos_tesseract", "공간의 열쇠", "레전더리 직업 공간술사의 길을 연다", frame="challenge")
# ================================ 9. 에온 (시공술사)
D = "aeon"
adv(f"{D}/root", None, "aeon_key", "에온", "시간과 공간이 맞닿은 곳", TICK, bg="minecraft:block/waxed_cut_copper", toast=False)
adv(f"{D}/shadows", f"{D}/root", "minecraft:lodestone", "두 그림자", "시간의 그림자와 공간의 그림자를 함께 쓰러뜨린다", frame="goal")
adv(f"{D}/fusion", f"{D}/shadows", "aeon_key", "하나가 된 두 길", "시간술사와 공간술사를 합쳐 시공술사가 된다", frame="challenge")
adv(f"{D}/eternal", f"{D}/fusion", "minecraft:nether_star", "영원의 끝", "시공술사로 마지막 전직을 마친다", frame="challenge")
n = sum(len(fs) for _, _, fs in os.walk(OUT))
print("advancements", n)
