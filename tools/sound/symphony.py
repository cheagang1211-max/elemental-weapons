"""어둠 마법사 궁극기 '심연의 협주곡' 배경음 — 직접 작곡한 바이올린 곡을 합성 (외부 음원 없음)
사용법: python3 tools/sound/symphony.py <프로젝트 루트>  → assets/elementalweapons/sounds/dark_symphony.ogg"""
import numpy as np, sys, subprocess, os
SR = 44100
rng = np.random.default_rng(7)

def hz(n):
    names = {"C": 0, "C#": 1, "Db": 1, "D": 2, "D#": 3, "Eb": 3, "E": 4, "F": 5, "F#": 6, "Gb": 6, "G": 7, "G#": 8, "Ab": 8, "A": 9, "A#": 10, "Bb": 10, "B": 11}
    p, o = n[:-1], int(n[-1])
    return 440.0 * 2 ** ((names[p] + 12 * (o + 1) - 69) / 12)

def bowed(f, dur, amp=1.0, vib=0.006, att=0.08, rel=0.25, bright=1.0, cresc=0.0):
    """활로 켠 현 소리: 배음 + 몸통 공명 + 비브라토 + 활 잡음"""
    n = int((dur + rel) * SR); t = np.arange(n) / SR
    vdepth = vib * np.clip((t - 0.18) / 0.35, 0, 1)
    ph = 2 * np.pi * f * (t + vdepth / (2 * np.pi * 5.6) * np.sin(2 * np.pi * 5.6 * t) * (2 * np.pi * 5.6) / (2 * np.pi * 5.6) * 0)
    fm = f * (1 + vdepth * np.sin(2 * np.pi * 5.6 * t))
    phase = 2 * np.pi * np.cumsum(fm) / SR
    out = np.zeros(n)
    for k in range(1, 24):
        fk = f * k
        if fk > 12000: break
        body = 1.0 + 1.4 * np.exp(-((fk - 290) / 120) ** 2) + 0.9 * np.exp(-((fk - 2800) / 700) ** 2) + 0.5 * np.exp(-((fk - 1100) / 300) ** 2)
        out += np.sin(k * phase + rng.uniform(0, 6.28)) * (1.0 / k ** (1.15 / bright)) * body
    noise = rng.normal(0, 1, n)
    noise = np.convolve(noise, np.ones(8) / 8, mode="same")
    out += noise * 0.025
    env = np.ones(n)
    a = int(att * SR); r = int(rel * SR); d = int(dur * SR)
    env[:a] = np.linspace(0, 1, a) ** 1.5
    env[d:] = np.linspace(1, 0, n - d) ** 2
    env[a:d] *= (1 + cresc * np.linspace(0, 1, d - a))
    return out * env * amp

def pad(freqs, dur, amp=0.3, att=1.2, rel=1.5):
    n = int((dur + rel) * SR); t = np.arange(n) / SR; out = np.zeros(n)
    for f in freqs:
        for det in (-0.004, 0.0, 0.004):
            out += np.sin(2 * np.pi * f * (1 + det) * t) + 0.3 * np.sin(4 * np.pi * f * (1 + det) * t)
    env = np.clip(t / att, 0, 1) * np.clip((dur + rel - t) / rel, 0, 1)
    return out * env * amp / len(freqs)

def boom(dur=3.0, amp=1.0):
    n = int(dur * SR); t = np.arange(n) / SR
    f = 55 * np.exp(-t * 1.5) + 32
    low = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 1.6)
    nz = rng.normal(0, 1, n); nz = np.convolve(nz, np.ones(30) / 30, mode="same") * np.exp(-t * 3)
    return (low * 1.2 + nz * 0.8) * amp

def swell(dur=2.0, amp=0.4):
    n = int(dur * SR); t = np.arange(n) / SR
    nz = rng.normal(0, 1, n)
    nz = nz - np.convolve(nz, np.ones(4) / 4, mode="same")   # 밝은 잡음 (심벌 같은)
    return nz * (t / dur) ** 3 * amp

def place(buf, x, at):
    i = int(at * SR); j = min(len(buf), i + len(x)); buf[i:j] += x[:j - i]

def reverb(x, secs=2.4, mix=0.35):
    n = int(secs * SR); t = np.arange(n) / SR
    ir = rng.normal(0, 1, n) * np.exp(-t * 3.2)
    ir[0] = 0
    L = len(x) + n
    N = 1 << (L - 1).bit_length()
    y = np.fft.irfft(np.fft.rfft(x, N) * np.fft.rfft(ir, N), N)[:len(x)]
    y /= np.max(np.abs(y)) + 1e-9
    return x * (1 - mix) + y * mix * np.max(np.abs(x))

if __name__ == "__main__":
    root = sys.argv[1]
    total = 13.0
    buf = np.zeros(int(total * SR))
    beat = 0.5
    # 1) 지팡이가 바이올린으로 변하는 동안: 낮은 현이 부풀어 오름
    place(buf, bowed(hz("D3"), 1.6, 0.45, att=0.9, vib=0.003, cresc=0.6), 0.0)
    place(buf, bowed(hz("A3"), 1.4, 0.3, att=0.9, vib=0.003), 0.2)
    # 2) 선율 (D 단조, 직접 작곡)
    mel = [("A4", 1), ("D5", .5), ("E5", .5), ("F5", 1.5), ("E5", .5),
           ("D5", .5), ("C#5", .5), ("D5", 1), ("A4", 1),
           ("Bb4", 1), ("A4", .5), ("G4", .5), ("F4", 1), ("G4", .5), ("A4", .5),
           ("D5", 1), ("E5", .5), ("F5", .5), ("G5", .5), ("A5", 1.5),
           ("Bb5", 1), ("A5", .5), ("G5", .5), ("F5", .5), ("E5", .5), ("C#5", .5)]
    t = 1.6
    for i, (n, b) in enumerate(mel):
        d = b * beat
        place(buf, bowed(hz(n), d * 1.02, 0.55 + 0.25 * i / len(mel), att=0.05, rel=0.18, bright=1.0 + 0.4 * i / len(mel)), t)
        t += d
    climax = t
    # 3) 화음 바탕 (첼로·합창 느낌)
    chords = [(1.6, ["D2", "A2", "D3"]), (1.6 + 4 * beat * 1.0, ["Bb1", "F2", "D3"]), (1.6 + 7.5 * beat, ["G2", "D3", "Bb3"]), (1.6 + 11 * beat, ["A2", "E3", "C#4"])]
    for i, (st, ns) in enumerate(chords):
        end = chords[i + 1][0] if i + 1 < len(chords) else climax
        for n in ns: place(buf, bowed(hz(n), end - st + 0.1, 0.22, att=0.3, rel=0.4, vib=0.003, bright=0.7), st)
        place(buf, pad([hz(n) * 2 for n in ns], end - st, 0.16, att=0.6, rel=0.8), st)
    # 4) 절정: 높은 D 길게 + 큰 울림 + 심벌 부풂
    place(buf, swell(1.4, 0.18), climax - 1.4)
    for n, a in (("D5", 0.6), ("D6", 0.35), ("A5", 0.3), ("D4", 0.4), ("D3", 0.35), ("D2", 0.35)):
        place(buf, bowed(hz(n), 2.2, a, att=0.04, rel=1.2, cresc=-0.3), climax)
    place(buf, pad([hz("D4"), hz("F4"), hz("A4"), hz("D5")], 2.0, 0.35, att=0.05, rel=1.5), climax)
    place(buf, boom(3.0, 0.9), climax)
    out = reverb(buf, 2.6, 0.38)
    out = np.tanh(out / (np.max(np.abs(out)) + 1e-9) * 1.4) * 0.92
    fade = int(0.6 * SR); out[-fade:] *= np.linspace(1, 0, fade)
    os.makedirs(f"{root}/src/main/resources/assets/elementalweapons/sounds", exist_ok=True)
    wav = "/tmp/dark_symphony.wav"
    import wave
    with wave.open(wav, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((out * 32767).astype(np.int16).tobytes())
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", wav, "-c:a", "libvorbis", "-q:a", "5", f"{root}/src/main/resources/assets/elementalweapons/sounds/dark_symphony.ogg"], check=True)
    print(f"climax at {climax:.2f}s, total {total}s")
