import struct, zlib, math, os

ROOT = r"D:\WTZ\create_winter\src\main\resources\assets\create_winter\textures"
BLOCK = os.path.join(ROOT, "block")
ITEM = os.path.join(ROOT, "item")
os.makedirs(BLOCK, exist_ok=True)
os.makedirs(ITEM, exist_ok=True)


def write_png(path, px):
    w = len(px[0])
    h = len(px)
    raw = b"".join(b"\x00" + b"".join(bytes(px[y][x]) for x in range(w)) for y in range(h))

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    open(path, "wb").write(png)


def lerp(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(len(a)))


STEEL_DARK = (26, 33, 45)
STEEL_EDGE = (48, 62, 82)
STEEL_MID = (84, 106, 132)
STEEL_HI = (150, 178, 204)
ICE_DEEP = (24, 72, 110)
ICE_MID = (70, 170, 220)
ICE_BRIGHT = (196, 242, 255)
WHITE = (240, 253, 255)


def blank(c=(0, 0, 0, 255), w=16, h=16):
    return [[c for _ in range(w)] for _ in range(h)]


def put(px, x, y, c):
    h = len(px)
    w = len(px[0])
    if 0 <= x < w and 0 <= y < h:
        px[y][x] = c if len(c) == 4 else c + (255,)


def side():
    px = blank(STEEL_DARK)
    for y in range(16):
        for x in range(16):
            put(px, x, y, STEEL_DARK)
    for y in range(2, 14):
        for x in range(2, 14):
            t = 1.0 - abs(x - 7.5) / 7.0
            put(px, x, y, lerp(STEEL_EDGE, STEEL_MID, t * 0.8))
    for x in range(2, 14):
        put(px, x, 3, STEEL_HI if x % 3 else STEEL_EDGE)
        put(px, x, 12, STEEL_EDGE)
        put(px, x, 7, STEEL_EDGE)
        put(px, x, 8, STEEL_MID)
    for y in range(2, 14):
        put(px, 2, y, STEEL_HI if y % 3 == 0 else STEEL_EDGE)
        put(px, 13, y, STEEL_HI if y % 3 == 0 else STEEL_EDGE)
    for y in range(4, 12):
        for x in range(5, 11):
            dx = (x - 7.5) / 3.2
            dy = (y - 7.5) / 3.8
            d = min(1.0, (dx * dx + dy * dy) ** 0.5)
            put(px, x, y, lerp(ICE_MID, ICE_DEEP, d))
    for i in range(5, 11):
        put(px, i, 7, ICE_BRIGHT)
        put(px, i, 8, ICE_BRIGHT)
    put(px, 7, 5, WHITE)
    put(px, 8, 10, WHITE)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14), (1, 8), (14, 8)):
        put(px, x, y, STEEL_HI)
    for i in range(16):
        put(px, 0, i, STEEL_DARK)
        put(px, 15, i, STEEL_DARK)
        put(px, i, 0, STEEL_DARK)
        put(px, i, 15, STEEL_DARK)
        put(px, 1, i, STEEL_EDGE)
        put(px, 14, i, STEEL_EDGE)
        put(px, i, 1, STEEL_EDGE)
        put(px, i, 14, STEEL_EDGE)
    return px


def top():
    px = blank(STEEL_DARK)
    for y in range(16):
        for x in range(16):
            put(px, x, y, STEEL_DARK)
    for i in range(1, 15):
        put(px, i, 1, STEEL_EDGE)
        put(px, i, 14, STEEL_EDGE)
        put(px, 1, i, STEEL_EDGE)
        put(px, 14, i, STEEL_EDGE)
    for y in range(2, 14):
        for x in range(2, 14):
            dx = x - 7.5
            dy = y - 7.5
            r = (dx * dx + dy * dy) ** 0.5
            ang = math.atan2(dy, dx)
            if r > 6.2:
                c = STEEL_EDGE
            elif r > 5.2:
                c = STEEL_HI
            elif r > 1.4:
                blade = math.sin(ang * 4 + r * 0.9)
                c = lerp(ICE_DEEP, ICE_MID, 0.5 + blade * 0.5)
                if blade > 0.75:
                    c = ICE_BRIGHT
                if int(r * 2) % 2 == 0 and r > 3.4:
                    c = lerp(c, STEEL_EDGE, 0.35)
            else:
                c = WHITE if r < 0.8 else ICE_BRIGHT
            put(px, x, y, c)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        put(px, x, y, STEEL_HI)
    return px


def bottom():
    px = blank(STEEL_DARK)
    for y in range(16):
        for x in range(16):
            c = lerp(STEEL_EDGE, STEEL_DARK, 0.5) if (x + y) % 2 else lerp(STEEL_EDGE, STEEL_DARK, 0.75)
            put(px, x, y, c)
    for i in range(16):
        put(px, i, 0, STEEL_DARK)
        put(px, i, 15, STEEL_DARK)
        put(px, 0, i, STEEL_DARK)
        put(px, 15, i, STEEL_DARK)
        put(px, i, 1, STEEL_EDGE)
        put(px, 1, i, STEEL_EDGE)
        put(px, i, 14, STEEL_EDGE)
        put(px, 14, i, STEEL_EDGE)
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        put(px, x, y, STEEL_HI)
        put(px, x + 1, y, STEEL_EDGE)
        put(px, x, y + 1, STEEL_EDGE)
    for i in range(5, 11):
        put(px, i, 7, ICE_MID)
        put(px, i, 8, ICE_DEEP)
        put(px, 7, i, ICE_MID)
        put(px, 8, i, ICE_DEEP)
    return px


def fluid_still():
    frames = 16
    w = 16
    px = [[None] * w for _ in range(w * frames)]
    for f in range(frames):
        t = f / frames * math.tau
        for y in range(w):
            for x in range(w):
                v = math.sin(x * 0.65 + t) * math.cos(y * 0.55 - t) + math.sin((x + y) * 0.4 + t * 2) * 0.5
                u = max(0.0, min(1.0, 0.52 + v * 0.28))
                c = lerp(ICE_MID, ICE_BRIGHT, u)
                a = int(180 + u * 55)
                sw = math.sin((x * 1.7 + y * 0.9) * 0.7 + t * 3)
                if sw > 0.86:
                    c = WHITE
                    a = 235
                px[f * w + y][x] = c + (a,)
    write_png(os.path.join(BLOCK, "cold_air_still.png"), px)
    open(os.path.join(BLOCK, "cold_air_still.png.mcmeta"), "w").write('{"animation":{"frametime":2}}')


def fluid_flow():
    frames = 32
    w = 32
    px = [[None] * w for _ in range(w * frames)]
    for f in range(frames):
        t = f / frames * math.tau
        for y in range(w):
            for x in range(w):
                v = math.sin(x * 0.5 + t) * 0.5 + math.sin(x * 0.9 - y * 0.35 + t * 1.5) * 0.5
                u = max(0.0, min(1.0, 0.55 + v * 0.35))
                c = lerp(ICE_MID, ICE_BRIGHT, u)
                a = int(170 + u * 70)
                if math.sin(x * 1.1 + y * 0.25 + t * 2) > 0.9:
                    c = WHITE
                    a = 235
                px[f * w + y][x] = c + (a,)
    write_png(os.path.join(BLOCK, "cold_air_flow.png"), px)
    open(os.path.join(BLOCK, "cold_air_flow.png.mcmeta"), "w").write('{"animation":{"frametime":1}}')


def bucket():
    px = blank((0, 0, 0, 0))
    outline = (46, 58, 76, 255)
    steel = (176, 190, 206, 255)
    steel_d = (116, 132, 152, 255)
    steel_h = (226, 236, 246, 255)
    for y in range(5, 15):
        for x in range(3, 13):
            c = steel
            if y >= 12:
                c = steel_d
            if x == 4:
                c = steel_h
            if x >= 11:
                c = steel_d
            put(px, x, y, c)
    for y in range(5, 15):
        put(px, 2, y, outline)
        put(px, 13, y, outline)
    for x in range(2, 14):
        put(px, x, 4, outline)
        put(px, x, 14, outline)
    put(px, 3, 15, outline)
    put(px, 12, 15, outline)
    for x in range(4, 12):
        put(px, x, 13, steel_d)
    for x in range(4, 12):
        put(px, x, 5, ICE_BRIGHT + (255,))
        put(px, x, 6, ICE_BRIGHT + (255,))
    put(px, 5, 5, WHITE + (255,))
    put(px, 6, 6, WHITE + (255,))
    put(px, 9, 5, ICE_MID + (255,))
    put(px, 10, 6, ICE_MID + (255,))
    for x in range(0, 16):
        put(px, x, 0, (0, 0, 0, 0))
        put(px, x, 1, (0, 0, 0, 0))
    for x in range(5, 11):
        put(px, x, 2, outline)
    put(px, 4, 3, outline)
    put(px, 11, 3, outline)
    write_png(os.path.join(ITEM, "cold_air_bucket.png"), px)


write_png(os.path.join(BLOCK, "cold_air_maker_side.png"), side())
write_png(os.path.join(BLOCK, "cold_air_maker_top.png"), top())
write_png(os.path.join(BLOCK, "cold_air_maker_bottom.png"), bottom())
fluid_still()
fluid_flow()
bucket()
print("ok")