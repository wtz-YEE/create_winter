import os
import struct
import zlib

OUT = r"D:\WTZ\create_winter\src\main\resources\assets\create_winter\textures\gui\exo_ice.png"
W = 112
H = 24
S = (18, 66, 104)
D = (42, 114, 166)
M = (76, 158, 209)
L = (128, 202, 238)
I = (184, 232, 253)
Wc = (242, 252, 255)


def write_png(path, w, h, px):
    raw = bytearray()
    for y in range(h):
        raw.append(0)
        for x in range(w):
            raw.extend(px[y][x])
    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xFFFFFFFF)
    out = b"\x89PNG\r\n\x1a\n"
    out += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    out += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    out += chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "wb").write(out)


def seg_dist(x, y, x0, y0, x1, y1):
    dx = x1 - x0
    dy = y1 - y0
    l2 = dx * dx + dy * dy
    if l2 == 0:
        return ((x - x0) ** 2 + (y - y0) ** 2) ** 0.5
    t = max(0.0, min(1.0, ((x - x0) * dx + (y - y0) * dy) / l2))
    px = x0 + t * dx
    py = y0 + t * dy
    return ((x - px) ** 2 + (y - py) ** 2) ** 0.5


def corner():
    px = [[(0, 0, 0, 0) for _ in range(24)] for _ in range(24)]
    shards = [
        (3, 2, 19, 11, 2.2, 0),
        (2, 3, 11, 19, 2.2, 0),
        (2, 2, 15, 15, 2.6, 0),
        (7, 1, 21, 4, 1.3, 1),
        (1, 7, 4, 21, 1.3, 1),
        (12, 15, 21, 15, 1.1, 1),
        (15, 12, 15, 21, 1.1, 1),
    ]
    for y in range(24):
        for x in range(24):
            best = None
            for x0, y0, x1, y1, rad, kind in shards:
                d = seg_dist(x, y, x0, y0, x1, y1)
                if d <= rad:
                    if best is None or d < best[0]:
                        best = (d, rad, kind)
            if best is None:
                continue
            d, rad, kind = best
            t = d / rad
            if kind == 0:
                if t > 0.78:
                    px[y][x] = (*M, 255)
                elif t > 0.5:
                    px[y][x] = (*L, 255)
                else:
                    px[y][x] = (*I, 230)
            else:
                if t > 0.65:
                    px[y][x] = (*D, 220)
                else:
                    px[y][x] = (*I, 230)
    for x, y in [(18, 8), (8, 18), (16, 18), (18, 16)]:
        for dy in range(-1, 2):
            for dx in range(-1, 2):
                if abs(dx) + abs(dy) <= 1:
                    px[y + dy][x + dx] = (*Wc, 255)
    for x, y in [(2, 2), (3, 2), (2, 3), (8, 3), (3, 8), (13, 10), (10, 13)]:
        px[y][x] = (*Wc, 255)
    return px


def flip(px, fx, fy):
    out = [[None] * 24 for _ in range(24)]
    for y in range(24):
        for x in range(24):
            sx = 23 - x if fx else x
            sy = 23 - y if fy else y
            out[y][x] = px[sy][sx]
    return out


def snowflake():
    rows = [
        "................",
        ".......WW.......",
        "..L....WW....L..",
        "...L...II...L...",
        "....L..II..L....",
        "......LIIL......",
        "...I..LWWL..I...",
        ".LIIWWWWWWWWIIL.",
        "......LWWL......",
        "......LIIL......",
        "...I..LIIL..I...",
        "....L..II..L....",
        "...L...II...L...",
        "..L....WW....L..",
        ".......WW.......",
        "................",
    ]
    mp = {"W": Wc, "I": I, "L": L, "M": M, ".": (0, 0, 0, 0)}
    px = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    for y in range(16):
        for x in range(16):
            c = mp[rows[y][x]]
            px[y][x] = (*c, 0 if c[3:] == (0, 0, 0, 0) else 255) if len(c) == 3 else c
    return px


def main():
    sheet = [[(0, 0, 0, 0) for _ in range(W)] for _ in range(H)]
    c = corner()
    frames = [c, flip(c, True, False), flip(c, False, True), flip(c, True, True)]
    for i, f in enumerate(frames):
        for y in range(24):
            for x in range(24):
                sheet[y][i * 24 + x] = f[y][x]
    s = snowflake()
    for y in range(16):
        for x in range(16):
            sheet[y][96 + x] = s[y][x]
    write_png(OUT, W, H, sheet)
    print("gui texture written", OUT)


if __name__ == "__main__":
    main()