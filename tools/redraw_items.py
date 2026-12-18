import os
import struct
import zlib

ROOT = r"D:\WTZ\create_winter\src\main\resources\assets\create_winter\textures\item"
C = {
    ".": (18, 66, 104, 0),
    "D": (18, 66, 104, 255),
    "B": (34, 102, 150, 255),
    "M": (68, 148, 196, 255),
    "L": (120, 196, 234, 255),
    "I": (176, 230, 252, 255),
    "W": (236, 250, 255, 255),
}
MAPS = {}

MAPS["cold_air_bucket"] = """
................
.......DD.......
.....DD..DD.....
....D......D....
...DDDDDDDDDD...
...DLIWWIIWMD...
...DILWMBBMBD...
...DIMWIILMBD...
...DILMMBBMBD...
....DILMMMBD....
....DIMLLMBD....
....DILMMMBD....
.....DILMBD.....
.....DIMMBD.....
......DDDD......
................
"""

MAPS["portable_cold_air_tank"] = """
................
......DDDD......
.....DIWIMD.....
.....DLMMBD.....
....DDDDDDDD....
...DIIWLLMMBD...
...DIWLLLLMBID..
...DDDDDDDDDD...
...DIWWLLMMBD...
...DIWLMMMBBD...
...DIILMMMBBD...
...DIMLMMBBBD...
...DDDDDDDDDD...
....DMMMMBBD....
.....DDDDDD.....
................
"""

MAPS["cold_air_gun"] = """
................
....DDDD........
...DIWIMD.......
...DILMMD.......
...DMMBBDDDD....
..DLIMMBDLLMMMLD
..DIWMBBDILLMMIW
..DLMBBBDILMBDDD
..DMMBDDD.......
.DLMBD.DD.......
.DLMBD..D.......
DLMBD...........
DLMBD...........
DDDD............
................
................
"""

MAPS["cold_air_hovercraft"] = """
................
............DDD.
............DMD.
............DLD.
..........DDMMBD
..DDDDDDDILLMMBD
.DIIWLLLMMMBBBD.
.DILMMBBMMBBDD..
..DDMMMMBBBD....
..DDDDDDDDDD....
..DIIWLLMMBBD...
.DIWWLLMMMBBBD..
..DIIWLLMMBBD...
...DDIIWMMBD....
.....DDDDD......
................
"""

MAPS["ice_bottle"] = """
................
......DDDD......
.....DLWIMD.....
.....DMMBBD.....
......DILD......
......DILD......
.....DDILDD.....
....DIILILMD....
...DIWILILMMD...
...DILWILLMMD...
...DILWLIMMBD...
...DIMLLMMBBD...
...DIMLLMMBBD...
....DIMLMMBD....
.....DDDDDD.....
................
"""

MAPS["fluid_tank_upgrade"] = """
................
............DDD.
...........DIWID
...........DILID
..DDDDDDDDDDDD..
.DIILLMMMMBBBD..
.DIDDDDDDDDDID..
.DILWIWLWMMMBD..
.DILWIWLWMMBBD..
.DILWIWLWMMBBD..
.DDDDDDDDDDDDD..
..DMMMBBBBBDD...
...DDDDDDDDD....
................
................
................
"""

MAPS["mobility_upgrade"] = """
................
...DDDDDD.......
..DIIWLLLD......
...DIMMBD.......
...DIMMBD.......
LLLDIMMBD.......
...DIMMBD.......
...DIMBBD.......
...DIMBDDDDDD...
...DIWLILLMMBD..
..DILMMLLMMBBD..
LLDIMMLLMMBBBD..
..DIMLLLLMMBD...
...DDDDDDDDD....
................
................
"""

MAPS["auto_charge_upgrade"] = """
................
......DDDD......
.....DIWIMD.....
...DDDMMMMDDD...
..DIIWLLLMMMBD..
..DIDDDDLWWDBD..
..DIDDDLWWDDBD..
..DIDDLWWDDDBD..
..DIDLWWWLDDDBD.
..DIDDDLWWDDBD..
..DIDDDLLDDBD...
..DMMMMMBBBBBD..
...DDDDDDDDDD...
................
................
................
"""

MAPS["portable_pump_upgrade"] = """
................
...........DDD..
..........DIWID.
..........DILID.
...DDDDDD..DDD..
..DIIWLLDDDDD...
.DILMMBBMMBBD...
.DIMMIWWIMMBD...
.DIMMWWWWMMBD...
.DIMMIWWIMMBD...
.DILMMBBMMBD....
..DLLMMMBDD.....
...DDDDDD.......
................
................
................
"""

SYMMAPS = {}

SYMMAPS["pickup_upgrade"] = """
........
....DDDD
..DDIILL
.DIIWLLL
..DILD..
..DILD..
..DILD..
..DILD..
..DLMD..
..DIWD..
......I.
.....DDD
.....DWI
.....DIM
.....DDD
........
"""

SYMMAPS["jet_upgrade"] = """
........
...DD...
..DIWD..
..DLBD..
..DLBDDL
..DLBDDW
..DLBDDI
..DMBDDM
..DLBDDD
..DLBD..
.DLLMD..
.DIWMD..
..DIWI..
..DIW...
...DW...
....I...
"""

GLYPHS = {
    "storage_module": """
LLLLLL
LWWIIL
LIMMML
LLLLLL
LWIIML
LLLLLL
""",
    "efficiency_module": """
...LWW
..LWW.
.LWW..
LWWWL.
..LWW.
..LL..
""",
    "capacity_module": """
..LWL.
..WWI.
LWWWWM
LWWWWM
..WWI.
..LML.
""",
    "reinforce_module": """
LIIIIL
LWWWIL
LWWWIL
.LWIL.
.LWML.
..LM..
""",
}

ARMS = {
    "exoskeleton_andesite": """
........
........
........
........
........
DLMD....
DLMD....
DIMD....
DLMD....
DMMD....
DMLD....
DIID....
DLMD....
DWID....
.DD.....
........
""",
    "exoskeleton_brass": """
........
DW......
DLMD....
.DIMD...
..DLMD..
DLMD....
DLMD....
DIMD....
DLMD....
DMMD....
DIMD....
DLMD....
DIWD....
DWID....
.DD.....
........
""",
    "exoskeleton_sturdy": """
..DL....
.DWID...
.DLMD...
DDLMMD..
.DLMMD..
DLIMD...
DIMD....
DLMID...
DMIMD...
DLMMD...
DIWD....
DLWLD...
DWILD...
D.WID...
..DD....
........
""",
}


def blank():
    return [[C["."] for _ in range(16)] for _ in range(16)]


def put(px, x, y, ch):
    if 0 <= x < 16 and 0 <= y < 16:
        px[y][x] = C[ch]


def read_map(s):
    rows = s.strip("\n").split("\n")
    if len(rows) != 16:
        raise ValueError("rows=%d" % len(rows))
    px = blank()
    for y, r in enumerate(rows):
        if len(r) != 16:
            raise ValueError("row %d len %d: %r" % (y, len(r), r))
        for x, ch in enumerate(r):
            px[y][x] = C[ch]
    return px


def read_sym(s):
    rows = s.strip("\n").split("\n")
    if len(rows) != 16:
        raise ValueError("rows=%d" % len(rows))
    px = blank()
    for y, r in enumerate(rows):
        if len(r) != 8:
            raise ValueError("sym row %d len %d: %r" % (y, len(r), r))
        full = r + r[::-1]
        for x, ch in enumerate(full):
            px[y][x] = C[ch]
    return px


def chip(glyph):
    px = blank()
    def inside(x, y):
        if x < 1 or x > 14 or y < 1 or y > 14:
            return False
        if x in (1, 14) and y in (1, 2, 13, 14):
            return False
        if y in (1, 14) and x in (1, 2, 13, 14):
            return False
        return True
    for y in range(16):
        for x in range(16):
            if inside(x, y):
                px[y][x] = C["B"]
    for y in range(16):
        for x in range(16):
            if inside(x, y) and not (inside(x - 1, y) and inside(x + 1, y) and inside(x, y - 1) and inside(x, y + 1)):
                px[y][x] = C["D"]
    for x in range(3, 13):
        px[2][x] = C["M"]
        px[13][x] = C["D"]
    for x in range(5, 11):
        px[2][x] = C["L"]
    for y in range(3, 13):
        px[y][2] = C["M"]
        px[y][13] = C["D"]
    for y in range(4, 9):
        px[y][2] = C["L"]
    for x in range(4, 12):
        for y in range(4, 12):
            px[y][x] = C["D"]
    for x in range(4, 12):
        px[4][x] = C["B"]
    for y in range(4, 12):
        px[y][4] = C["B"]
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        px[y][x] = C["W"]
    g = glyph.strip("\n").split("\n")
    for y, r in enumerate(g):
        for x, ch in enumerate(r):
            if ch != ".":
                px[5 + y][5 + x] = C[ch]
    return px


def exo(tier):
    px = blank()
    arm_rows = ARMS["exoskeleton_" + tier].strip("\n").split("\n")
    for y, r in enumerate(arm_rows):
        if len(r) != 8:
            raise ValueError("arm row %d len %d: %r" % (y, len(r), r))
        for x, ch in enumerate(r):
            if ch != ".":
                put(px, x, y, ch)
                put(px, 15 - x, y, ch)
    spans = {
        1: (6, 9), 2: (5, 10), 3: (3, 12), 4: (2, 13), 5: (2, 13),
        6: (3, 12), 7: (3, 12), 8: (4, 11), 9: (4, 11), 10: (4, 11),
        11: (5, 10), 12: (6, 9), 13: (6, 9),
    }
    inside = set()
    for y, (x0, x1) in spans.items():
        for x in range(x0, x1 + 1):
            inside.add((x, y))
    for (x, y) in inside:
        t = ((x - 3) / 10.0) * 0.55 + ((y - 2) / 11.0) * 0.45
        if t < 0.16:
            ch = "I"
        elif t < 0.38:
            ch = "L"
        elif t < 0.66:
            ch = "M"
        else:
            ch = "B"
        put(px, x, y, ch)
    for (x, y) in inside:
        if (x - 1, y) not in inside or (x + 1, y) not in inside or (x, y - 1) not in inside or (x, y + 1) not in inside:
            put(px, x, y, "D")
    for (x, y) in inside:
        if (x, y - 1) not in inside and (x, y + 1) in inside:
            put(px, x, y, "L" if x < 9 else "I")
        if (x - 1, y) not in inside and (x + 1, y) in inside:
            put(px, x, y, "L")
    for x in range(4, 12):
        put(px, x, 9, "B")
    for x in range(5, 11):
        put(px, x, 11, "B")
    put(px, 4, 7, "W")
    put(px, 11, 7, "B")
    put(px, 4, 6, "I")
    put(px, 11, 6, "M")
    for y in range(4, 8):
        put(px, 3, y, "D")
        put(px, 12, y, "D")
    if tier == "brass":
        for x in range(4, 12):
            put(px, x, 4, "I")
        for y in range(5, 9):
            put(px, 2, y, "L")
            put(px, 13, y, "B")
    if tier == "sturdy":
        for x in range(3, 13):
            put(px, x, 3, "I")
            put(px, x, 12, "M")
        for y in range(4, 9):
            put(px, 2, y, "D")
            put(px, 13, y, "D")
    limit = {"andesite": 1, "brass": 2, "sturdy": 2}[tier]
    for y in range(20):
        if y >= 16:
            break
        for x in range(16):
            dx = abs(x - 7.5)
            dy = abs(y - 6.5)
            d = dx + dy
            if d <= limit:
                if d <= 1:
                    ch = "W"
                elif x <= 7 and y <= 6:
                    ch = "I"
                elif y >= 7:
                    ch = "L"
                else:
                    ch = "I"
                put(px, x, y, ch)
            elif d == limit + 1:
                put(px, x, y, "D")
    if tier == "sturdy":
        for x, y in ((4, 5), (11, 5), (4, 8), (11, 8)):
            put(px, x, y, "W")
    return px


def write_png(path, px):
    h = len(px)
    w = len(px[0])
    raw = b"".join(b"\x00" + b"".join(bytes(px[y][x]) for x in range(w)) for y in range(h))
    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)
    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    open(path, "wb").write(png)


def build():
    out = {}
    for k, v in MAPS.items():
        out[k] = read_map(v)
    for k, v in SYMMAPS.items():
        out[k] = read_sym(v)
    for k, v in GLYPHS.items():
        out[k] = chip(v)
    for t in ("andesite", "brass", "sturdy"):
        out["exoskeleton_" + t] = exo(t)
    return out


def preview(images):
    keys = sorted(images.keys())
    cols = 6
    rows = (len(keys) + cols - 1) // cols
    pad = 4
    cell = 16 * 10
    scale = 10
    w = cols * (cell + pad) + pad
    h = rows * (cell + pad) + pad
    bg = (10, 42, 68, 255)
    grid = (20, 62, 94, 255)
    px = [[grid for _ in range(w)] for _ in range(h)]
    for i, k in enumerate(keys):
        im = images[k]
        ox = pad + (i % cols) * (cell + pad)
        oy = pad + (i // cols) * (cell + pad)
        for y in range(cell):
            for x in range(cell):
                px[oy + y][ox + x] = bg
        for y in range(16):
            for x in range(16):
                c = im[y][x]
                if c[3] == 0:
                    continue
                for dy in range(scale):
                    for dx in range(scale):
                        px[oy + y * scale + dy][ox + x * scale + dx] = c
    write_png(os.path.join(os.path.dirname(__file__), "_preview_items.png"), px)
    print("order:", keys)


if __name__ == "__main__":
    images = build()
    for k, im in images.items():
        write_png(os.path.join(ROOT, k + ".png"), im)
    preview(images)
    print("wrote", len(images))