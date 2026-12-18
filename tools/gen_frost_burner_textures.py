import struct, zlib, random, os

OUT = r"D:\WTZ\create_winter\src\main\resources\assets\create_winter\textures\block"
os.makedirs(OUT, exist_ok=True)

def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))

def write_png(path, px):
    w = len(px[0]); h = len(px)
    raw = b"".join(b"\x00" + b"".join(bytes(px[y][x]) for x in range(w)) for y in range(h))
    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)
    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    open(path, "wb").write(png)

def blank(c=(0, 0, 0, 255)):
    return [[c for _ in range(16)] for _ in range(16)]

def put(px, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        px[y][x] = c if len(c) == 4 else c + (255,)

DARK = (24, 32, 44)
EDGE = (43, 56, 74)
HI = (86, 108, 132)
ICE_DEEP = (18, 58, 92)
ICE_MID = (63, 169, 214)
ICE_BRIGHT = (191, 243, 255)
WHITE = (236, 253, 255)

def side():
    px = blank(DARK)
    random.seed(20261216)
    for y in range(16):
        for x in range(16):
            put(px, x, y, DARK)
    for y in range(2, 14):
        for x in range(2, 14):
            dx = (x - 7.5) / 6.5
            dy = (y - 7.5) / 6.5
            d = min(1.0, (dx * dx + dy * dy) ** 0.5)
            t = 1.0 - d
            if t < 0.45:
                c = lerp(ICE_DEEP, ICE_MID, t / 0.45)
            else:
                c = lerp(ICE_MID, ICE_BRIGHT, (t - 0.45) / 0.55)
            if random.random() < 0.08:
                c = lerp(c, WHITE, 0.6)
            put(px, x, y, c)
    for y in range(2, 14):
        for x in (5, 10):
            put(px, x, y, HI if x == 5 else EDGE)
        put(px, 6, y, EDGE)
    for x in range(2, 14):
        put(px, x, 4, EDGE)
        put(px, x, 11, EDGE)
        put(px, x, 5, lerp(ICE_DEEP, ICE_MID, 0.4))
    for y in range(16):
        put(px, 0, y, DARK); put(px, 15, y, DARK)
        put(px, 1, y, EDGE if y % 4 else HI)
        put(px, 14, y, EDGE if y % 4 else HI)
    for x in range(16):
        put(px, x, 0, EDGE); put(px, x, 1, DARK)
        put(px, x, 14, DARK); put(px, x, 15, EDGE)
    for x in range(16):
        if x % 4 == 2:
            put(px, x, 0, HI); put(px, x, 15, HI)
    return px

def top():
    px = blank(DARK)
    for y in range(16):
        for x in range(16):
            put(px, x, y, DARK)
    for i in range(1, 15):
        put(px, i, 1, EDGE); put(px, i, 14, EDGE); put(px, 1, i, EDGE); put(px, 14, i, EDGE)
        put(px, i, 2, HI if i % 3 == 1 else EDGE); put(px, 2, i, HI if i % 3 == 1 else EDGE)
    for y in range(3, 13):
        for x in range(3, 13):
            dx = (x - 7.5) / 5.5
            dy = (y - 7.5) / 5.5
            d = min(1.0, (dx * dx + dy * dy) ** 0.5)
            t = 1.0 - d
            c = lerp(ICE_DEEP, ICE_BRIGHT, t)
            put(px, x, y, c)
    for i in range(4, 12):
        put(px, i, 7, WHITE); put(px, i, 8, WHITE)
        put(px, 7, i, WHITE); put(px, 8, i, WHITE)
    for k in range(2, 6):
        put(px, 7 - k, 7 - k, lerp(ICE_BRIGHT, WHITE, 0.7)); put(px, 8 + k, 8 + k, lerp(ICE_BRIGHT, WHITE, 0.7))
        put(px, 7 - k, 8 + k, lerp(ICE_BRIGHT, WHITE, 0.7)); put(px, 8 + k, 7 - k, lerp(ICE_BRIGHT, WHITE, 0.7))
    put(px, 7, 7, WHITE); put(px, 8, 8, WHITE); put(px, 7, 8, WHITE); put(px, 8, 7, WHITE)
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        put(px, x, y, HI)
    return px

def bottom():
    px = blank(DARK)
    for y in range(16):
        for x in range(16):
            c = lerp(EDGE, DARK, 0.5) if (x + y) % 2 else lerp(EDGE, DARK, 0.7)
            put(px, x, y, c)
    for i in range(16):
        put(px, i, 0, DARK); put(px, i, 15, DARK); put(px, 0, i, DARK); put(px, 15, i, DARK)
        put(px, i, 1, EDGE); put(px, 1, i, EDGE); put(px, i, 14, EDGE); put(px, 14, i, EDGE)
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        put(px, x, y, HI); put(px, x + 1, y, EDGE); put(px, x, y + 1, EDGE)
    for i in range(5, 11):
        put(px, i, 7, ICE_MID); put(px, i, 8, ICE_MID)
        put(px, 7, i, ICE_MID); put(px, 8, i, ICE_MID)
    for k in range(1, 4):
        put(px, 7 - k, 7 - k, ICE_DEEP); put(px, 8 + k, 8 + k, ICE_DEEP)
        put(px, 7 - k, 8 + k, ICE_DEEP); put(px, 8 + k, 7 - k, ICE_DEEP)
    return px

write_png(os.path.join(OUT, "frost_burner_side.png"), side())
write_png(os.path.join(OUT, "frost_burner_top.png"), top())
write_png(os.path.join(OUT, "frost_burner_bottom.png"), bottom())
print("ok")