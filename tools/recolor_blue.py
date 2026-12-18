import glob
import os
import struct
import zlib

ROOT = r"D:\WTZ\create_winter\src\main\resources\assets\create_winter\textures"
STOPS = [
    (0.0, (18, 66, 104)),
    (0.3, (34, 100, 148)),
    (0.6, (86, 165, 210)),
    (0.85, (160, 220, 248)),
    (1.0, (222, 247, 255)),
]


def read_png(path):
    data = open(path, "rb").read()
    pos = 8
    w = h = 0
    idat = b""
    while pos < len(data):
        ln, typ = struct.unpack(">I4s", data[pos:pos + 8])
        chunk = data[pos + 8:pos + 8 + ln]
        if typ == b"IHDR":
            w, h, bd, ct, comp, flt, inter = struct.unpack(">IIBBBBB", chunk)
            if bd != 8 or ct != 6 or inter != 0:
                raise ValueError("unsupported png: " + path)
        elif typ == b"IDAT":
            idat += chunk
        elif typ == b"IEND":
            break
        pos += 12 + ln
    raw = zlib.decompress(idat)
    stride = w * 4
    rows = []
    prev = bytearray(stride)
    p = 0
    for y in range(h):
        ft = raw[p]
        p += 1
        cur = bytearray(raw[p:p + stride])
        p += stride
        if ft == 1:
            for i in range(4, stride):
                cur[i] = (cur[i] + cur[i - 4]) & 255
        elif ft == 2:
            for i in range(stride):
                cur[i] = (cur[i] + prev[i]) & 255
        elif ft == 3:
            for i in range(stride):
                left = cur[i - 4] if i >= 4 else 0
                cur[i] = (cur[i] + ((left + prev[i]) >> 1)) & 255
        elif ft == 4:
            for i in range(stride):
                a = cur[i - 4] if i >= 4 else 0
                b = prev[i]
                c = prev[i - 4] if i >= 4 else 0
                pa = abs(b - c)
                pb = abs(a - c)
                pc = abs(a + b - 2 * c)
                pr = a if pa <= pb and pa <= pc else (b if pb <= pc else c)
                cur[i] = (cur[i] + pr) & 255
        rows.append(cur)
        prev = cur
    return w, h, rows


def write_png(path, w, h, rows):
    raw = bytearray()
    for row in rows:
        raw.append(0)
        raw.extend(row)
    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xFFFFFFFF)
    out = b"\x89PNG\r\n\x1a\n"
    out += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    out += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    out += chunk(b"IEND", b"")
    open(path, "wb").write(out)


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


def convert(path):
    w, h, rows = read_png(path)
    out = []
    lo = 999
    for row in rows:
        nr = bytearray(len(row))
        for x in range(w):
            r, g, b, a = row[x * 4:x * 4 + 4]
            if a < 8:
                nr[x * 4:x * 4 + 4] = bytes((18, 66, 104, 0))
                continue
            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            t = (lum - 0.06) / 0.88
            nr[x * 4:x * 4 + 4] = bytes((*color(t), a))
        out.append(nr)
    write_png(path, w, h, out)


if __name__ == "__main__":
    files = sorted(glob.glob(os.path.join(ROOT, "**", "*.png"), recursive=True))
    for f in files:
        convert(f)
    print("recolored", len(files))