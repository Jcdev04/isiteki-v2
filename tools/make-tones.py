"""Makes the sounds of Isiteki from nothing: no recording, no copy of another app.
   python tools/make-tones.py        writes android/app/src/main/res/raw/*.wav
"""
import math, struct, wave, os

RATE = 22050
OUT = os.path.join(os.path.dirname(__file__), "..", "android", "app", "src", "main", "res", "raw")
NOTE = {n: 440 * 2 ** (k / 12) for n, k in dict(G4=-2, C5=3, D5=5, E5=7, G5=10, A5=12, C6=15, D6=17, E6=19, G6=22).items()}


def bell(f, t, decay):       # soft bell: a little brightness that dies first
    return math.exp(-t * decay) * (math.sin(2 * math.pi * f * t) + 0.35 * math.exp(-t * 6) * math.sin(4 * math.pi * f * t) + 0.12 * math.exp(-t * 10) * math.sin(6 * math.pi * f * t))


def wood(f, t, decay):       # marimba: a short knock and a round body
    return math.exp(-t * decay) * math.sin(2 * math.pi * f * t) + 0.4 * math.exp(-t * 40) * math.sin(2 * math.pi * f * 3.9 * t)


def make(name, seconds, voice, decay, notes):
    size = int(RATE * seconds); mix = [0.0] * size
    for at, note in notes:
        first = int(at * RATE)
        for i in range(first, size):
            t = (i - first) / RATE
            if t * decay > 7: break
            mix[i] += voice(NOTE[note], t, decay) * min(1, t * 400)
    end = int(0.03 * RATE)   # silence at the edges: it loops without a click
    for i in range(end): mix[size - 1 - i] *= i / end
    top = max(map(abs, mix))
    with wave.open(os.path.join(OUT, name + ".wav"), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(v / top * 28000)) for v in mix))
    print(name, round(size * 2 / 1024), "KB")


os.makedirs(OUT, exist_ok=True)
# Three to choose from, for the hour of a task. They loop.
make("tono_impulso", 2.6, wood, 7, [(0, "C5"), (.16, "E5"), (.32, "G5"), (.48, "C6"), (.80, "G5"), (.96, "C6"), (1.28, "E6")])
make("tono_faro", 3.0, bell, 3.2, [(0, "G5"), (.28, "D6"), (.56, "C6"), (1.4, "G5"), (1.68, "E6")])
make("tono_firme", 2.2, wood, 10, [(0, "A5"), (.13, "A5"), (.26, "D6"), (.70, "A5"), (.83, "A5"), (.96, "E6")])
# The night one, and the two of the focus mode. They sound once, except the first.
make("tono_noche", 3.4, bell, 2.4, [(0, "C5"), (.45, "G5"), (.9, "E5"), (1.35, "C6")])
make("enfoque_descansa", 2.0, bell, 2.6, [(0, "G5"), (.22, "E5"), (.44, "C5")])
make("enfoque_vuelve", 1.6, wood, 7, [(0, "C5"), (.14, "G5"), (.28, "C6"), (.56, "C6")])
