"""매끄러운 무기 메쉬 도구: 회전체(lathe)·쓸기(sweep)·로프트·구·보석·둥근 상자 + 재질 색 굽기 + .wmsh 저장 + 미리보기 렌더러
좌표는 '디자인 좌표'(스프라이트와 같은 64칸, x 오른쪽, y 아래, z 앞뒤)로 만들고 저장할 때 모델 좌표로 바꿈."""
import math, struct
import numpy as np

def norm(v):
    v = np.asarray(v, float); n = np.linalg.norm(v)
    return v / n if n > 1e-9 else v

class Mesh:
    def __init__(self):
        self.V = []; self.M = []; self.F = []; self.A = []   # 위치, 재질, 삼각형, 부가값(가장자리 강조 등)
    def vert(self, p, mat, a=0.0):
        self.V.append(tuple(float(c) for c in p)); self.M.append(mat); self.A.append(a); return len(self.V) - 1
    def tri(self, a, b, c): self.F.append((a, b, c))
    def quad(self, a, b, c, d): self.F.append((a, b, c)); self.F.append((a, c, d))

    # ---- 고리들을 이어 표면 만들기 (같은 점을 두 번 넣으면 그 자리에서 각이 짐) ----
    def grid(self, rings, mat, closed=True, cap0=False, cap1=False, attr=None, flip=False, center=None):
        f0 = len(self.F)
        idx = []
        for i, ring in enumerate(rings):
            row = []
            for j, p in enumerate(ring):
                m = mat(i, j) if callable(mat) else mat
                a = attr(i, j) if attr else 0.0
                row.append(self.vert(p, m, a))
            idx.append(row)
        n = len(rings[0])
        for i in range(len(rings) - 1):
            for j in range(n if closed else n - 1):
                a, b = idx[i][j], idx[i][(j + 1) % n]
                c, d = idx[i + 1][(j + 1) % n], idx[i + 1][j]
                if flip: self.quad(a, b, c, d)
                else: self.quad(a, d, c, b)
        if center != "keep": self.orient(f0, center)
        if cap0 and len(rings) > 1: self.cap(rings[0], rings[1], mat)
        if cap1 and len(rings) > 1: self.cap(rings[-1], rings[-2], mat)
        return idx

    def cap(self, ring, nb, mat):
        """고리 끝을 막음: 이웃 고리 반대쪽을 보도록"""
        m = mat(0, 0) if callable(mat) else mat
        R = np.array(ring); c = R.mean(axis=0); away = c - np.array(nb).mean(axis=0)
        ci = self.vert(c, m)
        ids = [self.vert(p, m) for p in ring]
        n = len(ids)
        for j in range(n):
            a, b = ids[j], ids[(j + 1) % n]
            fn = np.cross(R[j] - c, R[(j + 1) % n] - c)
            if np.dot(fn, away) >= 0: self.tri(ci, a, b)
            else: self.tri(ci, b, a)

    def orient(self, f0, center=None):
        """f0번 이후 삼각형들이 바깥을 보도록 (가운데에서 멀어지는 쪽) 방향 맞춤"""
        if f0 >= len(self.F): return
        V = np.array(self.V); F = np.array(self.F[f0:])
        a, b, c = V[F[:, 0]], V[F[:, 1]], V[F[:, 2]]
        fn = np.cross(b - a, c - a); fc = (a + b + c) / 3
        ctr = np.array(center) if center is not None else fc.mean(axis=0)
        if np.sum(np.einsum("ij,ij->i", fn, fc - ctr)) < 0:
            self.F[f0:] = [(x, z, y) for (x, y, z) in self.F[f0:]]

    def merge(self, o):
        base = len(self.V)
        self.V += o.V; self.M += o.M; self.A += o.A
        self.F += [(a + base, b + base, c + base) for a, b, c in o.F]

    def transform(self, fn):
        self.V = [tuple(fn(np.array(p))) for p in self.V]; return self

    # ---- 법선: 면 법선을 넓이 가중 평균 (같은 꼭짓점을 공유하는 곳만 매끄럽게) ----
    def normals(self):
        V = np.array(self.V); N = np.zeros_like(V)
        F = np.array(self.F)
        a, b, c = V[F[:, 0]], V[F[:, 1]], V[F[:, 2]]
        fn = np.cross(b - a, c - a)
        for k in range(3): np.add.at(N, F[:, k], fn)
        L = np.linalg.norm(N, axis=1, keepdims=True); L[L < 1e-12] = 1
        return N / L

# ---------------- 기본 도형 ----------------
def lathe(m, profile, mat, seg=28, axis_pt=(32, 0, 0), rfn=None, cap0=True, cap1=True, ovalz=1.0, attr=None, twist=0.0):
    """세로축(y) 회전체. profile: [(y, r)] (y는 아래로 증가). rfn(theta, y, r) → 반지름 변형(감기 무늬 등)"""
    cx, _, cz = axis_pt
    rings = []
    for (y, r) in profile:
        ring = []
        for j in range(seg):
            th = 2 * math.pi * j / seg + twist * y
            rr = rfn(th, y, r) if rfn else r
            ring.append((cx + math.cos(th) * rr, y, cz + math.sin(th) * rr * ovalz))
        rings.append(ring)
    return m.grid(rings, mat, True, cap0 and profile[0][1] > 1e-3, cap1 and profile[-1][1] > 1e-3, attr=attr, flip=True)

def frames(path):
    """곡선을 따라 평행 이동 좌표계 (T, N, B)"""
    P = [np.array(p, float) for p in path]
    T = []
    for i in range(len(P)):
        d = P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]
        T.append(norm(d))
    up = np.array([0, 0, 1.0]) if abs(T[0][2]) < 0.9 else np.array([1.0, 0, 0])
    N = [norm(np.cross(up, T[0]))]
    for i in range(1, len(P)):
        n = N[-1] - T[i] * np.dot(N[-1], T[i]); N.append(norm(n))
    B = [norm(np.cross(T[i], N[i])) for i in range(len(P))]
    return P, T, N, B

def sweep(m, path, section, mat, cap0=True, cap1=True, attr=None, flip=False, fixedN=None):
    """path를 따라 단면(section(i, t) → [(u, v)]: u는 N방향, v는 B방향)을 쓸어 만든 관/날"""
    P, T, N, B = frames(path)
    if fixedN is not None:
        fN = norm(fixedN)
        N = [norm(fN - T[i] * np.dot(fN, T[i])) for i in range(len(P))]
        B = [norm(np.cross(T[i], N[i])) for i in range(len(P))]
    rings = []
    for i in range(len(P)):
        t = i / (len(P) - 1)
        rings.append([tuple(P[i] + N[i] * u + B[i] * v) for (u, v) in section(i, t)])
    return m.grid(rings, mat, True, cap0, cap1, attr=attr, flip=flip)

def circle_sec(r, seg=14, ovalv=1.0):
    return lambda i, t: [(math.cos(2 * math.pi * k / seg) * (r(t) if callable(r) else r), math.sin(2 * math.pi * k / seg) * (r(t) if callable(r) else r) * ovalv) for k in range(seg)]

def tube(m, path, r, mat, seg=14, cap0=True, cap1=True, ovalv=1.0):
    return sweep(m, path, circle_sec(r, seg, ovalv), mat, cap0, cap1)

def sphere(m, c, r, mat, seg=20, rings=12, sy=1.0, sz=1.0):
    cx, cy, cz = c
    prof = []
    for i in range(rings + 1):
        a = math.pi * i / rings
        prof.append((cy - math.cos(a) * r * sy, max(1e-4, math.sin(a) * r)))
    prof[0] = (prof[0][0], 0.0); prof[-1] = (prof[-1][0], 0.0)
    return lathe(m, prof, mat, seg, (cx, 0, cz), cap0=False, cap1=False, ovalz=sz)

def gem(m, c, r, mat, facets=8, depth=1.0, axis="z"):
    """깎은 보석 (면마다 각진 반사): 테이블 + 크라운 + 거들 + 파빌리온. axis = 보석 윗면이 향하는 방향"""
    cx, cy, cz = c
    crown = [(math.cos(2 * math.pi * (k + 0.5) / facets) * r * 0.62, math.sin(2 * math.pi * (k + 0.5) / facets) * r * 0.62, r * 0.42 * depth) for k in range(facets)]
    gird = [(math.cos(2 * math.pi * k / facets) * r, math.sin(2 * math.pi * k / facets) * r, r * 0.1 * depth) for k in range(facets)]
    tb = [(p[0] * 0.7, p[1] * 0.7, r * 0.5 * depth) for p in crown]
    cul = (0, 0, -r * 0.6 * depth)
    def X(p):
        x, y, z = p
        return {"z": (cx + x, cy + y, cz + z), "-z": (cx + x, cy + y, cz - z), "x": (cx + z, cy + y, cz + x), "-x": (cx - z, cy + y, cz + x),
                "-y": (cx + x, cy - z, cz + y), "y": (cx + x, cy + z, cz + y)}[axis]
    f0 = len(m.F)
    def face(ps):
        ids = [m.vert(X(p), mat) for p in ps]
        for k in range(1, len(ids) - 1): m.tri(ids[0], ids[k], ids[k + 1])
    face(tb)
    for k in range(facets):
        k2 = (k + 1) % facets
        face([tb[k], crown[k], crown[k2], tb[k2]])
        face([crown[k], gird[k2], crown[k2]])
        face([crown[k], gird[k], gird[k2]])
        face([gird[k], cul, gird[k2]])
    # 면마다 바깥 방향 맞춤
    ctr = np.array(X((0, 0, 0)))
    V = np.array(m.V)
    for i in range(f0, len(m.F)):
        a_, b_, c_ = m.F[i]
        fn = np.cross(V[b_] - V[a_], V[c_] - V[a_]); fc = (V[a_] + V[b_] + V[c_]) / 3
        if np.dot(fn, fc - ctr) < 0: m.F[i] = (a_, c_, b_)

def superbox(m, c, size, mat, e=0.25, seg=24, rings=16, attr=None):
    """둥근 모서리 상자 (초타원체). size=(가로,세로,깊이) 전체 길이, e 작을수록 각진 상자"""
    cx, cy, cz = c; ax, ay, az = size[0] / 2, size[1] / 2, size[2] / 2
    def sp(w, ex): return math.copysign(abs(w) ** ex, w)
    rs = []
    for i in range(rings + 1):
        v = -math.pi / 2 + math.pi * i / rings
        ring = []
        for j in range(seg):
            u = -math.pi + 2 * math.pi * j / seg
            x = ax * sp(math.cos(v), e) * sp(math.cos(u), e)
            z = az * sp(math.cos(v), e) * sp(math.sin(u), e)
            y = ay * sp(math.sin(v), e)
            ring.append((cx + x, cy + y, cz + z))
        rs.append(ring)
    return m.grid(rs, mat, True, False, False, attr=attr, flip=False)

# ---------------- 저장 ----------------
def to_model(p, S=1.0):
    x, y, z = p
    x = 32 + (x - 32) * S; y = 32 + (y - 32) * S; z = z * S
    return (8 + (x - 32) * 0.5, 32 - y * 0.5, 8 + z * 0.5)

def save_wmsh(path, m, shade, S=1.0):
    N = m.normals()
    V = [to_model(p, S) for p in m.V]
    # 디자인 좌표 y가 아래로 → 모델 y는 위로: 법선도 y 반전
    Nm = [(n[0], -n[1], n[2]) for n in N]
    if len(V) >= 65536: raise SystemExit(f"too many verts {len(V)}")
    out = bytearray(struct.pack("<4i", 0x48534D57, 1, len(V), len(m.F)))
    for i, (p, n) in enumerate(zip(V, Nm)):
        rgb, glow = shade(m.M[i], np.array(m.V[i]), np.array(n), m.A[i])
        q = [int(round(v * 256)) for v in p]
        out += struct.pack("<3h3bB3BB", *q, *[int(max(-127, min(127, round(v * 127)))) for v in n], 1 if glow else 0,
                           *[int(max(0, min(255, round(c * 255)))) for c in rgb], 0)
    for f in m.F: out += struct.pack("<3H", *f)
    open(path, "wb").write(out)
    return V, Nm

# ---------------- 미리보기 (마인크래프트와 비슷한 조명) ----------------
def render(m, shade, size=360, yaw=30, pitch=20, S=1.0, bg=(38, 40, 52), view=None):
    N = m.normals()
    V = np.array([to_model(p, S) for p in m.V]); Nm = N.copy(); Nm[:, 1] *= -1
    cols = np.zeros((len(V), 3)); gl = np.zeros(len(V), bool)
    for i in range(len(V)):
        rgb, g = shade(m.M[i], np.array(m.V[i]), Nm[i], m.A[i]); cols[i] = rgb; gl[i] = g
    L1, L2 = norm([0.2, 1.0, -0.7]), norm([-0.2, 1.0, 0.7])
    lit = np.clip(0.4 + 0.6 * (np.clip(Nm @ L1, 0, None) + np.clip(Nm @ L2, 0, None)), 0, 1)
    lit[gl] = 1.0
    C = np.clip(cols * lit[:, None], 0, 1)
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw)); cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    P = V - np.array([8, 16, 8])
    X = P[:, 0] * cy - P[:, 2] * sy; Z = P[:, 0] * sy + P[:, 2] * cy
    Y = P[:, 1] * cp - Z * sp; D = P[:, 1] * sp + Z * cp
    span = view or 36.0
    sx = size / 2 + X * size / span; syy = size / 2 - Y * size / span
    img = np.zeros((size, size, 3)); img[:] = np.array(bg) / 255; zb = np.full((size, size), 1e9)
    for (a, b, c) in m.F:
        xs = np.array([sx[a], sx[b], sx[c]]); ys = np.array([syy[a], syy[b], syy[c]])
        x0, x1 = max(0, int(xs.min())), min(size - 1, int(xs.max()) + 1); y0, y1 = max(0, int(ys.min())), min(size - 1, int(ys.max()) + 1)
        if x1 < x0 or y1 < y0: continue
        den = (ys[1] - ys[2]) * (xs[0] - xs[2]) + (xs[2] - xs[1]) * (ys[0] - ys[2])
        if abs(den) < 1e-9: continue
        gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
        w0 = ((ys[1] - ys[2]) * (gx - xs[2]) + (xs[2] - xs[1]) * (gy - ys[2])) / den
        w1 = ((ys[2] - ys[0]) * (gx - xs[2]) + (xs[0] - xs[2]) * (gy - ys[2])) / den
        w2 = 1 - w0 - w1
        ins = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
        if not ins.any(): continue
        dd = w0 * D[a] + w1 * D[b] + w2 * D[c]
        sub = zb[y0:y1 + 1, x0:x1 + 1]
        upd = ins & (-dd < sub)
        sub[upd] = -dd[upd]
        col = w0[..., None] * C[a] + w1[..., None] * C[b] + w2[..., None] * C[c]
        img[y0:y1 + 1, x0:x1 + 1][upd] = col[upd]
    from PIL import Image
    return Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8))

# ---------------- 다각형 돌출 (볼록·오목 모두: 귀 자르기 삼각분할) ----------------
def triangulate(pts):
    P = list(range(len(pts)))
    def area(poly): return sum(pts[poly[i]][0] * pts[poly[(i + 1) % len(poly)]][1] - pts[poly[(i + 1) % len(poly)]][0] * pts[poly[i]][1] for i in range(len(poly))) / 2
    if area(P) < 0: P = P[::-1]
    tris = []; guard = 0
    while len(P) > 3 and guard < 10000:
        guard += 1
        for i in range(len(P)):
            a, b, c = P[i - 1], P[i], P[(i + 1) % len(P)]
            ax, ay = pts[a]; bx, by = pts[b]; cx, cy = pts[c]
            if (bx - ax) * (cy - ay) - (by - ay) * (cx - ax) <= 1e-9: continue
            ok = True
            for q in P:
                if q in (a, b, c): continue
                px, py = pts[q]
                d1 = (bx - ax) * (py - ay) - (by - ay) * (px - ax); d2 = (cx - bx) * (py - by) - (cy - by) * (px - bx); d3 = (ax - cx) * (py - cy) - (ay - cy) * (px - cx)
                if d1 > 0 and d2 > 0 and d3 > 0: ok = False; break
            if ok: tris.append((a, b, c)); P.pop(i); break
        else: break
    if len(P) == 3: tris.append(tuple(P))
    return tris

def extrude(m, pts, z0, z1, mat, zfn=None, side_mat=None, bevel=0.0):
    """2D 다각형 (x, y)을 z0~z1 두께로 돌출. zfn(x, y)로 곡면 위에 얹을 수 있음"""
    zf = zfn or (lambda x, y: 0.0)
    n = len(pts); tris = triangulate(pts)
    top = [m.vert((x, y, z1 + zf(x, y)), mat) for x, y in pts]
    bot = [m.vert((x, y, z0 + zf(x, y)), mat) for x, y in pts]
    f0 = len(m.F)
    for a, b, c in tris:
        m.tri(top[a], top[c], top[b]); m.tri(bot[a], bot[b], bot[c])
    sm = side_mat or mat
    for i in range(n):
        j = (i + 1) % n
        (x0, y0), (x1, y1) = pts[i], pts[j]
        a = m.vert((x0, y0, z1 + zf(x0, y0)), sm); b = m.vert((x1, y1, z1 + zf(x1, y1)), sm)
        c = m.vert((x1, y1, z0 + zf(x1, y1)), sm); d = m.vert((x0, y0, z0 + zf(x0, y0)), sm)
        m.quad(a, b, c, d)
    # 위·아래·옆이 바깥을 보도록 각각 맞춤
    V = np.array(m.V); ctr = np.array([np.mean([p[0] for p in pts]), np.mean([p[1] for p in pts]), (z0 + z1) / 2])
    for i in range(f0, len(m.F)):
        a_, b_, c_ = m.F[i]
        fn = np.cross(V[b_] - V[a_], V[c_] - V[a_]); fc = (V[a_] + V[b_] + V[c_]) / 3
        fc2 = fc - ctr
        if np.dot(fn, fc2) < 0: m.F[i] = (a_, c_, b_)

def torus(m, c, R, r, mat, seg=32, rseg=10, axis="z", arc=(0, 360)):
    cx, cy, cz = c
    pts = []
    a0, a1 = arc
    full = (a1 - a0) >= 359.9
    nn = seg if full else seg + 1
    for k in range(nn + (1 if full else 0)):
        a = math.radians(a0 + (a1 - a0) * k / seg)
        x, y = math.cos(a) * R, math.sin(a) * R
        pts.append({"z": (cx + x, cy + y, cz), "y": (cx + x, cy, cz + y), "x": (cx, cy + y, cz + x)}[axis])
    if full: pts[-1] = pts[0]
    sweep(m, pts, circle_sec(r, rseg), mat, cap0=not full, cap1=not full)


# ---------------- 블록화 (마인크래프트 느낌): 매끄러운 메쉬 표면을 작은 정육면체로 다시 쌓음 ----------------
# 색은 원래 메쉬의 재질 음영(금속 반사 등)을 그대로 구워 넣고, 빛나는 부분은 빛나는 블록으로
def voxelize(m, sh, vs):
    V = np.array(m.V); N = m.normals(); Nm = N.copy(); Nm[:, 1] *= -1
    cols = []; glw = []
    for i in range(len(V)):
        c, g = sh(m.M[i], V[i], Nm[i], m.A[i]); cols.append(c); glw.append(g)
    cols = np.array(cols); glw = np.array(glw)
    acc = {}
    F = np.array(m.F)
    step = vs / 3.0
    for (a, b, c) in F:
        A, B, C = V[a], V[b], V[c]
        n = int(max(np.linalg.norm(B - A), np.linalg.norm(C - A), np.linalg.norm(C - B)) / step) + 1
        for i in range(n + 1):
            for j in range(n + 1 - i):
                u, v = i / n, j / n; w = 1 - u - v
                p = A * w + B * u + C * v
                k = tuple(np.floor(p / vs).astype(int))
                col = cols[a] * w + cols[b] * u + cols[c] * v
                e = acc.get(k)
                g = glw[a] or glw[b] or glw[c]
                if e is None: acc[k] = [col, 1, g]
                else: e[0] = e[0] + col; e[1] += 1; e[2] = e[2] or g
    return {k: (v[0] / v[1], v[2]) for k, v in acc.items()}, vs

def outside(vox):
    """바깥 공기 칸들 (겉에서 안 보이는 속면을 빼려고 바깥에서부터 채워 봄)"""
    ks = list(vox); lo = [min(k[i] for k in ks) - 1 for i in range(3)]; hi = [max(k[i] for k in ks) + 1 for i in range(3)]
    seen = {tuple(lo)}; st = [tuple(lo)]
    while st:
        x, y, z = st.pop()
        for q in ((x+1,y,z),(x-1,y,z),(x,y+1,z),(x,y-1,z),(x,y,z+1),(x,y,z-1)):
            if q in seen or q in vox or any(q[i] < lo[i] or q[i] > hi[i] for i in range(3)): continue
            seen.add(q); st.append(q)
    return seen

def cube_mesh(vox, vs, cull=False):
    m = Mesh(); store = {}
    air = outside(vox) if cull else None
    dirs = [((1,0,0),[(1,0,0),(1,1,0),(1,1,1),(1,0,1)]), ((-1,0,0),[(0,0,0),(0,0,1),(0,1,1),(0,1,0)]),
            ((0,1,0),[(0,1,0),(0,1,1),(1,1,1),(1,1,0)]), ((0,-1,0),[(0,0,0),(1,0,0),(1,0,1),(0,0,1)]),
            ((0,0,1),[(0,0,1),(1,0,1),(1,1,1),(0,1,1)]), ((0,0,-1),[(0,0,0),(0,1,0),(1,1,0),(1,0,0)])]
    for idx, (k, (col, g)) in enumerate(vox.items()):
        key = f"v{idx}"; store[key] = (col, g)
        for d, quad in dirs:
            nb = (k[0]+d[0], k[1]+d[1], k[2]+d[2])
            if nb in vox or (cull and nb not in air): continue
            ids = [m.vert(((k[0]+q[0])*vs, (k[1]+q[1])*vs, (k[2]+q[2])*vs), key) for q in quad]
            m.quad(*ids)
    def shade(mat, p, n, a): c, g = store[mat]; return c, g
    return m, shade


def blockify(m, sh, vs=1.0, cull=False):
    vox, _ = voxelize(m, sh, vs)
    return cube_mesh(vox, vs, cull)
