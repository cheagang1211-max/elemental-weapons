"""홍보 영상 배경음악 (2분, 120BPM, D단조) — 전부 합성, 외부 음원 없음
사용법: python3 tools/promo/music.py 출력.wav"""
import os, sys, wave
import numpy as np
from concurrent.futures import ProcessPoolExecutor
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "sound"))
from symphony import SR, hz, bowed
TOTAL = 121.0
B = 0.5   # 한 박
CH = [["D2","A2","D3","F3"], ["Bb1","F2","D3","F3"], ["F2","C3","F3","A3"], ["C2","G2","E3","G3"]]
MEL = [("A4",1.5),("D5",.5),("F5",1.5),("E5",.5),("D5",1.5),("F5",.5),("Bb5",1),("A5",1),
       ("A5",1.5),("G5",.5),("F5",1),("C5",1),("E5",1.5),("D5",.5),("C5",1),("E5",1)]
def env(n, a, r):
    t = np.arange(n)/SR; return np.minimum(1, t/a)*np.minimum(1, (n/SR-t)/r).clip(0)
def pad(f, d, amp):
    n = int((d+.8)*SR); t = np.arange(n)/SR; o = np.zeros(n)
    for det in (-.004, 0, .005):
        for k in range(1, 7): o += np.sin(2*np.pi*f*(1+det)*k*t + k*det*900)/k**1.7
    return o*env(n, .4, .8)*amp/3
def pluck(f, amp):
    n = int(.6*SR); t = np.arange(n)/SR
    return sum(np.sin(2*np.pi*f*k*t)*np.exp(-t*(5+3*k))/k for k in range(1, 6))*amp*np.minimum(1, t/.003)
def drum(kind, amp):
    r = np.random.default_rng(3)
    n = int({"boom": 2.2, "tom": .5, "hat": .06, "snare": .3, "rise": 2.0}[kind]*SR); t = np.arange(n)/SR
    if kind == "boom": return amp*(np.sin(2*np.pi*(42*t+9*(1-np.exp(-t*16))))*np.exp(-t*2.6)+.25*r.normal(size=n)*np.exp(-t*30))
    if kind == "tom": return amp*np.sin(2*np.pi*(75*t+5*(1-np.exp(-t*25))))*np.exp(-t*9)
    w = r.normal(size=n)
    if kind == "hat": return amp*np.diff(w, prepend=0)*np.exp(-t*80)
    if kind == "snare": return amp*(w*np.exp(-t*18)+np.sin(2*np.pi*185*t)*np.exp(-t*22))
    return amp*np.diff(w, prepend=0)*(t/2)**3
def note(a):
    kind, args, at, pan = a
    return at, pan, {"bow": lambda f, d, m: bowed(f, d, m, att=.06, rel=.25), "pad": pad, "pluck": pluck, "drum": drum}[kind](*args)
def score():
    ev = []; add = lambda k, a, t, p=0.: ev.append((k, a, t, p))
    for bar in range(0, 60, 2):          # 화음 하나 = 두 마디(4초)
        t = bar*2.0
        if t >= 116: break
        c = CH[(bar//2) % 4] if not 80 <= t < 88 else [["D2","A2","D3","G#3"], ["Bb1","F2","C#3","E3"]][(bar//2) % 2]
        big = t >= 88
        for i, n in enumerate(c): add("pad", (hz(n), 4.0, .20 if big else .15), t, (i-1.5)*.35)
        if t >= 12 and not 80 <= t < 88:   # 아르페지오
            seq = [c[1], c[2], c[3], c[2]]*4
            for i, n in enumerate(seq): add("pluck", (hz(n)*2, .13 if t >= 24 else .09), t+i*.25, .5 if i % 2 else -.5)
        if t >= 24 and not 80 <= t < 88:
            for i in range(8):
                add("drum", ("tom", .55 if i % 4 == 0 else .28), t+i*B)
                if t >= 40: add("drum", ("hat", .10), t+i*B+.25, .3)
                if i % 4 == 2 and t >= 56: add("drum", ("snare", .16), t+i*B)
                if big: add("drum", ("tom", .22), t+i*B+.375, -.2)
    def mel(t, amp, up=1., sh=0):
        for n, b in MEL:
            add("bow", (hz(n)*up, b*B*1.02, amp), t, sh); t += b*B
    mel(8.0, .30, .5)
    for t in (16.0, 40.0, 56.0): mel(t, .34, sh=.15)
    mel(72.0-8, .20, .5, -.3); mel(72.0, .36, sh=.1)
    for t in (88.0, 96.0, 104.0): mel(t, .40, sh=.15); mel(t, .26, .5, -.3)
    for t in (12, 16, 24, 32, 40, 48, 56, 64, 72, 80, 88, 92, 96, 100, 104, 108, 112): add("drum", ("boom", .9 if t in (16, 24, 88, 100, 112) else .5), t)
    for t in (16, 24, 88, 100, 112): add("drum", ("rise", .10), t-2)
    for n, a in (("D2", .4), ("D3", .3), ("A3", .3), ("D4", .3), ("F4", .2), ("D5", .3)): add("bow", (hz(n), 4.5, a), 112.0)
    return ev
if __name__ == "__main__":
    N = int(TOTAL*SR); mix = np.zeros((2, N))
    with ProcessPoolExecutor() as ex:
        for at, pan, s in ex.map(note, score(), chunksize=16):
            i = int(at*SR); s = s[:max(0, N-i)]
            mix[0, i:i+len(s)] += s*np.sqrt((1-pan)/2); mix[1, i:i+len(s)] += s*np.sqrt((1+pan)/2)
    n = int(2.4*SR); t = np.arange(n)/SR; L = 1 << (N+n).bit_length()
    for ch in range(2):                   # 잔향
        ir = np.random.default_rng(ch).normal(size=n)*np.exp(-t*2.6); ir /= np.sqrt((ir**2).sum())
        wet = np.fft.irfft(np.fft.rfft(mix[ch], L)*np.fft.rfft(ir, L), L)[:N]
        mix[ch] += .30*wet
    mix = np.tanh(mix/np.percentile(np.abs(mix), 99.7)*.95)*.89
    mix[:, :int(.5*SR)] *= np.linspace(0, 1, int(.5*SR))
    a = int(117.5*SR); mix[:, a:] *= np.linspace(1, 0, N-a)**1.5
    mix = mix[:, :120*SR]
    with wave.open(sys.argv[1], "wb") as w:
        w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR); w.writeframes((mix.T*32767).astype("<i2").tobytes())
