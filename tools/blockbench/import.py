"""
블록벤치에서 고친 .bbmodel → 게임 리소스 (동작만 뽑아 작게 저장)
사용법: python3 tools/blockbench/import.py <프로젝트 루트> <파일.bbmodel> [...]
결과: src/main/resources/assets/elementalweapons/animations/<모델id>.json
"""
import json, os, sys
root = sys.argv[1]
out = f"{root}/src/main/resources/assets/elementalweapons/animations"
os.makedirs(out, exist_ok=True)
for path in sys.argv[2:]:
    bb = json.load(open(path, encoding="utf-8"))
    mid = bb.get("model_identifier") or bb.get("name") or os.path.splitext(os.path.basename(path))[0]
    anims = []
    for a in bb.get("animations", []):
        bones = {}
        for an in a.get("animators", {}).values():
            if an.get("type", "bone") != "bone": continue
            for k in an.get("keyframes", []):
                ch = k.get("channel")
                if ch not in ("rotation", "position"): continue
                dp = (k.get("data_points") or [{}])[0]
                def num(v):
                    try: return round(float(v), 3)
                    except Exception: return 0.0
                bones.setdefault(an["name"], {}).setdefault(ch[0], []).append([round(float(k.get("time", 0)), 4), num(dp.get("x", 0)), num(dp.get("y", 0)), num(dp.get("z", 0)), k.get("interpolation", "linear")[0]])
        for b in bones.values():
            for ch in b.values(): ch.sort(key=lambda r: r[0])
        anims.append({"name": a.get("name", ""), "length": a.get("length", 1), "loop": a.get("loop", "once"), "bones": bones})
    json.dump({"model": mid, "animations": anims}, open(f"{out}/{mid}.json", "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))
    print(mid, len(anims), "anims ->", f"{out}/{mid}.json")
