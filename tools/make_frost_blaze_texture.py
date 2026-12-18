import sys, struct, zlib

SRC = sys.argv[1]
DST = sys.argv[2]


def read_png(path):
    d = open(path, "rb").read()
    assert d[:8] == b"\x89PNG\r\n\x1a\n"
    p = 8
    idat = b""
    w = h = bd = ct = 0
    while p < len(d):
        ln = struct.unpack(">I", d[p:p + 4])[0]
        tag = d[p + 4:p + 8]
        body = d[p + 8:p + 8 + ln]
        if tag == b"IHDR":
            w, h, bd, ct, _, _, _ = struct.unpack(">IIBBBBB", body)
        elif tag == b"IDAT":
            idat += body
        p += 12 + ln
    assert bd == 8 and ct == 6
    raw = zlib.decompress(idat)
    bpp = 4
    stride = w * bpp
    rows = []
    prev = bytearray(stride)
    for y in range(h):
        ft = raw[y * (stride + 1)]
        line = bytearray(raw[y * (stride + 1) + 1:(y + 1) * (stride + 1)])
        for i in range(stride):
            a = line[i - bpp] if i >= bpp else 0
            b = prev[i]
            c = prev[i - bpp] if i >= bpp else 0
            if ft == 1:
                line[i] = (line[i] + a) & 255
            elif ft == 2:
                line[i] = (line[i] + b) & 255
            elif ft == 3:
                line[i] = (line[i] + ((a + b) >> 1)) & 255
            elif ft == 4:
                pa = abs(b - c)
                pb = abs(a - c)
                pc = abs(a + b - 2 * c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pr) & 255
        rows.append(line)
        prev = line
    return w, h, rows


def write_png(path, w, h, rows):
    raw = b"".join(b"\x00" + bytes(r) for r in rows)

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    open(path, "wb").write(png)


w, h, rows = read_png(SRC)
out = []
for r in rows:
    nr = bytearray(r)
    for x in range(w):
        i = x * 4
        R, G, B, A = r[i], r[i + 1], r[i + 2], r[i + 3]
        if A == 0:
            continue
        t = (0.299 * R + 0.587 * G + 0.114 * B) / 255.0
        t = t ** 0.95
        nr[i] = min(255, int(12 + 130 * t))
        nr[i + 1] = min(255, int(34 + 200 * t))
        nr[i + 2] = min(255, int(72 + 183 * t))
    out.append(nr)
write_png(DST, w, h, out)
print("ok", DST)