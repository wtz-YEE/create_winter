import os
import struct
import zipfile
import zlib

JAR = r"D:\WTZ\create_winter\local_maven\com\simibubi\create\create-1.20.1\6.0.8-291\create-1.20.1-6.0.8-291-slim.jar"
OUT = r"D:\WTZ\create_winter\src\main\resources\assets\create_winter"
STOPS = [
    (0.0, (18, 66, 104)),
    (0.3, (34, 100, 148)),
    (0.6, (86, 165, 210)),
    (0.85, (160, 220, 248)),
    (1.0, (222, 247, 255)),
]


def color(t):
    t = max(0.0, min(1.0, t))
    for i in range(len(STOPS) - 1):
        a, ca = STOPS[i]
        b, cb = STOPS[i + 1]
        if t <= b:
            k = (t - a) / (b - a) if b > a else 0.0
            return (
                int(ca[0] + (cb[0] - ca[0]) * k),
                int(ca[1] + (cb[1] - ca[1]) * k),
                int(ca[2] + (cb[2] - ca[2]) * k),
            )
    return STOPS[-1][1]


def decode_png(data):
    if isinstance(data, str):
        data = open(data, "rb").read()
    pos = 8
    w = h = bd = ct = 0
    idat = b""
    plte = b""
    trns = b""
    while pos < len(data):
        ln, typ = struct.unpack(">I4s", data[pos:pos + 8])
        chunk = data[pos + 8:pos + 8 + ln]
        if typ == b"IHDR":
            w, h, bd, ct, comp, flt, inter = struct.unpack(">IIBBBBB", chunk)
            if inter != 0:
                raise ValueError("interlaced png")
        elif typ == b"PLTE":
            plte = chunk
        elif typ == b"tRNS":
            trns = chunk
        elif typ == b"IDAT":
            idat += chunk
        elif typ == b"IEND":
            break
        pos += 12 + ln
    ch = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ct]
    bits = ch * bd
    stride = (w * bits + 7) // 8
    bpp = max(1, (bits + 7) // 8)
    raw = zlib.decompress(idat)
    rows = []
    prev = bytearray(stride)
    p = 0
    for y in range(h):
        ft = raw[p]
        p += 1
        cur = bytearray(raw[p:p + stride])
        p += stride
        if ft == 1:
            for i in range(bpp, stride):
                cur[i] = (cur[i] + cur[i - bpp]) & 255
        elif ft == 2:
            for i in range(stride):
                cur[i] = (cur[i] + prev[i]) & 255
        elif ft == 3:
            for i in range(stride):
                left = cur[i - bpp] if i >= bpp else 0
                cur[i] = (cur[i] + ((left + prev[i]) >> 1)) & 255
        elif ft == 4:
            for i in range(stride):
                a = cur[i - bpp] if i >= bpp else 0
                b = prev[i]
                c = prev[i - bpp] if i >= bpp else 0
                pa = abs(b - c)
                pb = abs(a - c)
                pc = abs(a + b - 2 * c)
                pr = a if pa <= pb and pa <= pc else (b if pb <= pc else c)
                cur[i] = (cur[i] + pr) & 255
        rows.append(cur)
        prev = cur
    out = []
    for y in range(h):
        row = rows[y]
        px = []
        if ct == 6 and bd == 8:
            for x in range(w):
                px.append((row[x * 4], row[x * 4 + 1], row[x * 4 + 2], row[x * 4 + 3]))
        elif ct == 2 and bd == 8:
            for x in range(w):
                px.append((row[x * 3], row[x * 3 + 1], row[x * 3 + 2], 255))
        elif ct == 3:
            for x in range(w):
                if bd == 8:
                    idx = row[x]
                else:
                    idx = (row[x // 2] >> (4 if x % 2 == 0 else 0)) & 15
                r = plte[idx * 3]
                g = plte[idx * 3 + 1]
                b = plte[idx * 3 + 2]
                a = trns[idx] if idx < len(trns) else 255
                px.append((r, g, b, a))
        else:
            raise ValueError("unsupported png format %s %s" % (ct, bd))
        out.append(px)
    return w, h, out


def write_png(path, w, h, rows):
    raw = bytearray()
    for row in rows:
        raw.append(0)
        for r, g, b, a in row:
            raw.extend((r, g, b, a))
    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xFFFFFFFF)
    out = b"\x89PNG\r\n\x1a\n"
    out += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    out += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    out += chunk(b"IEND", b"")
    open(path, "wb").write(out)


def recolor(src, dst):
    w, h, rows = decode_png(src)
    out = []
    for row in rows:
        nr = []
        for r, g, b, a in row:
            if a < 8:
                nr.append((18, 66, 104, 0))
            else:
                lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
                t = (lum - 0.06) / 0.88
                nr.append((*color(t), a))
        out.append(nr)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    write_png(dst, w, h, out)


def write_text(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w", encoding="utf-8").write(text)


def transform(text):
    text = text.replace("create:models/block/blaze_burner/", "create_winter:models/block/frost_burner/")
    text = text.replace("create:block/blaze_heater_brazier", "create_winter:block/frost_burner_brazier")
    text = text.replace("create:block/dark_metal_block", "create_winter:block/frost_burner_brazier")
    text = text.replace("create:block/blaze_active", "create_winter:block/frost_blaze_active")
    text = text.replace("create:block/blaze_super", "create_winter:block/frost_blaze_super")
    text = text.replace("create:block/blaze_idle", "create_winter:block/frost_blaze_idle")
    text = text.replace("create:block/blaze_inert", "create_winter:block/frost_blaze_inert")
    text = text.replace("create:block/blaze_super_active", "create_winter:block/frost_blaze_super_active")
    text = text.replace("create:block/blaze_burner_flame", "create_winter:block/frost_burner_flame")
    text = text.replace("create:block/hat_test", "create_winter:block/frost_hat_test")
    return text


def main():
    jar = zipfile.ZipFile(JAR)
    model_names = [
        "block.json",
        "block_with_blaze.json",
        "blaze/inert.json",
        "blaze/idle.json",
        "blaze/active.json",
        "blaze/super.json",
        "blaze/super_active.json",
        "flame.json",
        "rods_small.json",
        "rods_large.json",
        "superheated_rods_small.json",
        "superheated_rods_large.json",
        "goggles.json",
        "goggles_small.json",
    ]
    for name in model_names:
        raw = jar.read("assets/create/models/block/blaze_burner/" + name).decode("utf-8")
        write_text(os.path.join(OUT, "models", "block", "frost_burner", name), transform(raw))
    obj_names = [
        "blaze_cage.obj",
        "blaze_cage.mtl",
        "blaze_flame.obj",
        "blaze_flame.mtl",
        "blaze_rods_small.obj",
        "blaze_rods_large.obj",
        "blaze_rods.mtl",
        "item.obj",
        "item.mtl",
    ]
    for name in obj_names:
        data = jar.read("assets/create/models/block/blaze_burner/" + name)
        path = os.path.join(OUT, "models", "block", "frost_burner", name)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        open(path, "wb").write(data)
    write_text(os.path.join(OUT, "models", "item", "frost_burner.json"), '{\n  "parent": "create_winter:block/frost_burner/block_with_blaze"\n}\n')
    write_text(os.path.join(OUT, "blockstates", "frost_burner.json"), '{\n  "variants": {\n    "": {\n      "model": "create_winter:block/frost_burner/block"\n    }\n  }\n}\n')
    tex_map = {
        "blaze_active.png": "frost_blaze_active.png",
        "blaze_idle.png": "frost_blaze_idle.png",
        "blaze_inert.png": "frost_blaze_inert.png",
        "blaze_super.png": "frost_blaze_super.png",
        "blaze_super_active.png": "frost_blaze_super_active.png",
        "blaze_heater_brazier.png": "frost_burner_brazier.png",
        "blaze_burner_flame.png": "frost_burner_flame.png",
        "blaze_burner_flame_scroll.png": "frost_burner_flame_scroll.png",
        "blaze_burner_flame_superheated_scroll.png": "frost_burner_flame_superheated_scroll.png",
        "hat_test.png": "frost_hat_test.png",
    }
    tmp = os.path.join(os.environ.get("TEMP", "."), "_cwtex")
    os.makedirs(tmp, exist_ok=True)
    for src_name, dst_name in tex_map.items():
        src = os.path.join(tmp, src_name)
        open(src, "wb").write(jar.read("assets/create/textures/block/" + src_name))
        recolor(src, os.path.join(OUT, "textures", "block", dst_name))
    print("assets written")


if __name__ == "__main__":
    main()