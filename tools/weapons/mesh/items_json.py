"""아이템 정의를 매끄러운 메쉬(elementalweapons:mesh)로 바꿈. 기존 3d 모델 JSON은 손·인벤토리 위치값(display)만 남김
사용법: python3 tools/weapons/mesh/items_json.py <프로젝트 루트>"""
import json, os, sys
root = sys.argv[1]; A = f"{root}/src/main/resources/assets/elementalweapons"
meshes = {f[:-5] for f in os.listdir(f"{A}/meshes") if f.endswith(".wmsh")}
def conv(o):
    if isinstance(o, dict):
        if o.get("type") == "minecraft:model" and o.get("model", "").startswith("elementalweapons:item/3d/"):
            name = o["model"].split("/")[-1]
            if name in meshes:
                return {"type": "minecraft:special", "base": o["model"], "model": {"type": "elementalweapons:mesh", "mesh": name}}
        return {k: conv(v) for k, v in o.items()}
    if isinstance(o, list): return [conv(v) for v in o]
    return o
n = 0
for f in os.listdir(f"{A}/items"):
    p = f"{A}/items/{f}"; s = json.load(open(p)); t = conv(s)
    if t != s: json.dump(t, open(p, "w"), indent="\t"); n += 1
# 기반 모델: 요소는 빼고 display·텍스처만
k = 0
for f in os.listdir(f"{A}/models/item/3d"):
    if f[:-5] in meshes:
        p = f"{A}/models/item/3d/{f}"; s = json.load(open(p))
        if s.get("elements"):
            s["elements"] = []; json.dump(s, open(p, "w")); k += 1
print("items", n, "base models stripped", k)
