import os, json, struct, zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "create_winter")
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "create_winter")
BTEX = os.path.join(ASSETS, "textures", "block")
ITEX = os.path.join(ASSETS, "textures", "item")
ETEX = os.path.join(ASSETS, "textures", "entity")
BMOD = os.path.join(ASSETS, "models", "block")
IMOD = os.path.join(ASSETS, "models", "item")
BSTATE = os.path.join(ASSETS, "blockstates")
LOOT = os.path.join(DATA, "loot_tables", "blocks")
RECIPE = os.path.join(DATA, "recipes")
for d in (BTEX, ITEX, ETEX, BMOD, IMOD, BSTATE, LOOT, RECIPE):
    os.makedirs(d, exist_ok=True)

T = (0, 0, 0, 0)
D = (26, 78, 122, 255)
B = (42, 112, 166, 255)
M = (72, 162, 214, 255)
L = (138, 214, 246, 255)
I = (204, 241, 255, 255)
W = (238, 251, 255, 255)


def write_png(path, px):
    w, h = len(px[0]), len(px)
    raw = b"".join(b"\x00" + b"".join(bytes(px[y][x]) for x in range(w)) for y in range(h))
    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xffffffff)
    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    open(path, "wb").write(png)


def write_json(path, obj):
    open(path, "w", encoding="utf-8").write(json.dumps(obj, ensure_ascii=False, indent=2) + "\n")


def new():
    return [[T for _ in range(16)] for _ in range(16)]


def fill(px, x0, y0, x1, y1, c):
    for y in range(max(0, y0), min(16, y1 + 1)):
        for x in range(max(0, x0), min(16, x1 + 1)):
            px[y][x] = c


def pix(px, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        px[y][x] = c


def rect(px, x0, y0, x1, y1, c, edge):
    fill(px, x0, y0, x1, y1, c)
    for x in range(x0, x1 + 1):
        pix(px, x, y0, edge)
        pix(px, x, y1, edge)
    for y in range(y0, y1 + 1):
        pix(px, x0, y, edge)
        pix(px, x1, y, edge)


def ellipse(px, cx, cy, rx, ry, c):
    for y in range(16):
        for x in range(16):
            if ((x - cx) / max(rx, 0.1)) ** 2 + ((y - cy) / max(ry, 0.1)) ** 2 <= 1.0:
                px[y][x] = c


def flake(px, cx, cy, c1, c2):
    for i in range(-4, 5):
        pix(px, cx + i, cy, c1)
        pix(px, cx, cy + i, c1)
    for i in range(-2, 3):
        pix(px, cx + i, cy - i, c2)
        pix(px, cx + i, cy + i, c2)
    pix(px, cx, cy, W)


def add_item(name, px):
    write_png(os.path.join(ITEX, name + ".png"), px)
    write_json(os.path.join(IMOD, name + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:item/" + name}})


def cube_all(model, tex):
    write_json(os.path.join(BMOD, model + ".json"), {"parent": "minecraft:block/cube_all", "textures": {"all": "create_winter:block/" + tex}})


def cube_col(model, side, top, bottom):
    write_json(os.path.join(BMOD, model + ".json"), {"parent": "minecraft:block/cube_bottom_top", "textures": {"side": "create_winter:block/" + side, "top": "create_winter:block/" + top, "bottom": "create_winter:block/" + bottom}})


def shade(name):
    p = new()
    fill(p, 0, 0, 15, 15, B)
    for y in (0, 1, 14, 15):
        fill(p, 0, y, 15, y, M)
    for x in (0, 1, 14, 15):
        fill(p, x, 0, x, 15, M)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        pix(p, x, y, L)
    fill(p, 4, 4, 11, 11, D)
    fill(p, 5, 5, 10, 10, B)
    flake(p, 7, 7, L, M)
    write_png(os.path.join(BTEX, name + ".png"), p)


def run(path, tag):
    p = new()
    if tag == "side":
        fill(p, 0, 0, 15, 15, M)
        fill(p, 0, 0, 15, 2, I)
        fill(p, 0, 3, 15, 3, L)
        for y in (10, 11):
            fill(p, 0, y, 15, y, L)
        fill(p, 0, 14, 15, 15, B)
        rect(p, 2, 5, 5, 8, I, B)
        rect(p, 10, 5, 13, 8, I, B)
        pix(p, 3, 6, W); pix(p, 11, 6, W)
        fill(p, 6, 4, 9, 9, B)
        flake(p, 7, 6, I, L)
    elif tag == "top":
        fill(p, 0, 0, 15, 15, M)
        fill(p, 0, 0, 15, 1, I)
        fill(p, 0, 0, 1, 15, I)
        fill(p, 14, 0, 15, 15, B)
        fill(p, 0, 14, 15, 15, B)
        fill(p, 3, 3, 12, 12, L)
        fill(p, 5, 5, 10, 10, I)
        ellipse(p, 7.5, 7.5, 2.4, 2.4, M)
        fill(p, 7, 7, 8, 8, W)
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            pix(p, x, y, W)
    elif tag == "bottom":
        fill(p, 0, 0, 15, 15, B)
        for y in range(0, 16, 2):
            for x in range(0, 16, 2):
                pix(p, x, y, D)
        fill(p, 0, 0, 15, 1, M)
        fill(p, 0, 0, 1, 15, M)
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            pix(p, x, y, L)
    write_png(os.path.join(BTEX, path + ".png"), p)


run("ice_outpost_side", "side")
run("ice_outpost_top", "top")
run("ice_outpost_bottom", "bottom")

shade("frost_route_board")
shade("ice_station_platform")
shade("drink_cart")


def plate(name, base, hi, low, motif):
    p = new()
    fill(p, 0, 0, 15, 15, base)
    fill(p, 0, 0, 15, 1, hi)
    fill(p, 0, 0, 1, 15, hi)
    fill(p, 14, 0, 15, 15, low)
    fill(p, 0, 14, 15, 15, low)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        pix(p, x, y, I)
    motif(p)
    write_png(os.path.join(BTEX, name + ".png"), p)


def m_beacon(p):
    fill(p, 4, 3, 11, 12, L)
    fill(p, 6, 5, 9, 10, I)
    flake(p, 7, 7, W, L)


plate("aurora_beacon_side", M, I, B, m_beacon)


def m_beacon_lit(p):
    fill(p, 3, 2, 12, 13, I)
    fill(p, 5, 4, 10, 11, W)
    flake(p, 7, 7, W, I)
    for x, y in ((2, 1), (13, 1), (2, 14), (13, 14), (7, 0), (8, 15)):
        pix(p, x, y, W)


plate("aurora_beacon_side_lit", L, W, M, m_beacon_lit)


def m_beacon_top(p):
    ellipse(p, 7.5, 7.5, 5.6, 5.6, L)
    ellipse(p, 7.5, 7.5, 3.6, 3.6, I)
    ellipse(p, 7.5, 7.5, 1.8, 1.8, M)
    pix(p, 7, 7, W); pix(p, 8, 8, W)


plate("aurora_beacon_top", M, I, B, m_beacon_top)


def m_beacon_top_lit(p):
    ellipse(p, 7.5, 7.5, 6.0, 6.0, W)
    ellipse(p, 7.5, 7.5, 4.0, 4.0, I)
    ellipse(p, 7.5, 7.5, 2.0, 2.0, L)
    flake(p, 7, 7, W, I)


plate("aurora_beacon_top_lit", L, W, M, m_beacon_top_lit)
plate("aurora_beacon_bottom", B, M, D, lambda p: flake(p, 7, 7, M, B))


def m_signal(p):
    ellipse(p, 7.5, 7.5, 5.2, 5.2, L)
    ellipse(p, 7.5, 7.5, 3.0, 3.0, M)
    pix(p, 7, 7, I)
plate("aurora_signal", I, W, L, m_signal)


def m_signal_lit(p):
    ellipse(p, 7.5, 7.5, 5.4, 5.4, W)
    ellipse(p, 7.5, 7.5, 3.4, 3.4, I)
    ellipse(p, 7.5, 7.5, 1.6, 1.6, W)
    for x, y in ((7, 1), (8, 14), (1, 7), (14, 8)):
        pix(p, x, y, W)
plate("aurora_signal_lit", L, W, M, m_signal_lit)


def m_port(p):
    fill(p, 3, 3, 12, 12, L)
    fill(p, 5, 5, 10, 10, I)
    ellipse(p, 7.5, 7.5, 2.2, 2.2, B)
    pix(p, 7, 7, W)
plate("station_cold_air_port_side", B, M, D, m_port)
plate("station_cold_air_port_top", M, I, B, lambda p: (
    ellipse(p, 7.5, 7.5, 5.2, 5.2, L), ellipse(p, 7.5, 7.5, 2.6, 2.6, B), fill(p, 7, 7, 8, 8, W)))
plate("station_cold_air_port_bottom", B, M, D, lambda p: flake(p, 7, 7, M, B))


def m_jet_side(p):
    fill(p, 0, 5, 15, 6, L)
    fill(p, 0, 9, 15, 10, B)
    ellipse(p, 3.5, 7.5, 2.6, 2.6, I)
    ellipse(p, 3.5, 7.5, 1.2, 1.2, B)
    for x in range(7, 14, 2):
        fill(p, x, 7, x, 8, L)
    pix(p, 14, 7, W)
plate("jet_locomotive_side", M, I, B, m_jet_side)
plate("jet_locomotive_top", L, W, M, lambda p: (
    fill(p, 3, 4, 12, 5, I), fill(p, 3, 10, 12, 11, I), ellipse(p, 7.5, 7.5, 2.4, 2.4, M), pix(p, 7, 7, W)))
plate("jet_locomotive_bottom", B, M, D, lambda p: fill(p, 4, 7, 11, 8, D))


def m_chain_side(p):
    fill(p, 0, 5, 15, 5, I)
    fill(p, 0, 10, 15, 10, I)
    flake(p, 7, 7, L, M)
plate("cold_chain_car_side", M, L, B, m_chain_side)
plate("cold_chain_car_top", L, W, M, lambda p: (
    rect(p, 2, 3, 6, 12, I, B), rect(p, 9, 3, 13, 12, I, B), flake(p, 4, 7, L, M), flake(p, 11, 7, L, M)))
plate("cold_chain_car_bottom", B, M, D, lambda p: fill(p, 0, 7, 15, 8, D))


def m_container_side(p):
    fill(p, 7, 1, 7, 14, D)
    fill(p, 8, 1, 8, 14, L)
    rect(p, 2, 3, 5, 11, I, M)
    rect(p, 10, 3, 13, 11, I, M)
    fill(p, 5, 7, 5, 9, W)
    fill(p, 10, 7, 10, 9, W)
    flake(p, 3, 7, L, M)
    flake(p, 11, 7, L, M)
plate("refrigerated_container_side", I, W, M, m_container_side)
plate("refrigerated_container_top", I, W, L, lambda p: fill(p, 2, 4, 13, 5, L) or fill(p, 2, 10, 13, 11, L))
plate("refrigerated_container_bottom", B, M, D, lambda p: fill(p, 3, 7, 12, 8, D))


def m_dining(p):
    fill(p, 0, 2, 15, 2, I)
    fill(p, 0, 13, 15, 14, B)
    for x in (3, 7, 11):
        rect(p, x, 5, x + 2, 11, L, M)
        fill(p, x + 1, 4, x + 1, 4, W)
    flake(p, 5, 8, W, I)
plate("dining_counter_side", L, I, M, m_dining)
plate("dining_counter_top", I, W, L, lambda p: (
    ellipse(p, 4, 5, 2.4, 2.4, W), ellipse(p, 11, 10, 2.4, 2.4, W), pix(p, 4, 5, L), pix(p, 11, 10, L)))
plate("dining_counter_bottom", B, M, D, lambda p: None)


p = new()
fill(p, 0, 0, 15, 15, L)
for y in range(0, 16, 4):
    for x in range(0, 16, 4):
        fill(p, x, y, x + 3, y, I)
        fill(p, x, y + 1, x + 3, y + 3, M if (x // 4 + y // 4) % 2 == 0 else I)
for x in range(0, 16, 4):
    fill(p, x, 0, x, 15, B)
for y in range(0, 16, 4):
    fill(p, 0, y, 15, y, B)
pix(p, 1, 1, W); pix(p, 11, 11, W)
write_png(os.path.join(BTEX, "ice_station_platform.png"), p)

p = new()
fill(p, 0, 0, 15, 15, I)
for x in range(16):
    pix(p, x, 0, M); pix(p, x, 15, M)
for y in range(16):
    pix(p, 0, y, M); pix(p, 15, y, M)
fill(p, 2, 3, 13, 4, B)
fill(p, 2, 6, 10, 7, L)
fill(p, 2, 9, 12, 10, L)
flake(p, 11, 11, M, L)
write_png(os.path.join(BTEX, "ice_station_sign.png"), p)

p = new()
fill(p, 0, 0, 15, 15, I)
for i in range(0, 16, 4):
    for x in range(16):
        pix(p, (x + i) % 16, i, L)
for y in range(16):
    pix(p, 0, y, M); pix(p, 1, y, M); pix(p, 14, y, M); pix(p, 15, y, M)
pix(p, 7, 7, W); pix(p, 8, 8, W)
write_png(os.path.join(BTEX, "drink_cart.png"), p)

p = new()
ellipse(p, 7.5, 7.5, 6.4, 6.4, M)
ellipse(p, 7.5, 7.5, 5.2, 5.2, I)
ellipse(p, 7.5, 7.5, 4.0, 4.0, W)
for i in range(-5, 6):
    pix(p, 7 + i, 7, D) if abs(i) > 1 else None
    pix(p, 8, 7 + i, D) if abs(i) > 1 else None
fill(p, 7, 7, 8, 8, B)
pix(p, 3, 3, W); pix(p, 4, 3, W); pix(p, 3, 4, I)
pix(p, 7, 0, I); pix(p, 8, 15, I)
add_item("frost_compass", p)

p = new()
fill(p, 1, 11, 12, 12, B)
fill(p, 2, 13, 13, 13, D)
fill(p, 13, 10, 14, 12, M)
fill(p, 1, 10, 12, 10, I)
fill(p, 2, 9, 3, 9, W)
fill(p, 4, 6, 5, 9, L)
fill(p, 5, 5, 7, 6, L)
fill(p, 6, 3, 8, 4, I)
fill(p, 3, 5, 4, 8, I)
fill(p, 12, 10, 14, 11, B)
pix(p, 0, 12, L); pix(p, 14, 13, L)
for x in (3, 6, 9):
    pix(p, x, 12, W)
add_item("ice_sled", p)

for nm, c1, c2, c3 in (("frost_nozzle", L, I, W), ("tempered_nozzle", M, L, I), ("cryo_nozzle", B, L, W)):
    p = new()
    fill(p, 2, 5, 6, 10, c1)
    fill(p, 3, 6, 5, 9, c2)
    fill(p, 7, 6, 9, 9, c1)
    fill(p, 10, 7, 11, 8, c2)
    fill(p, 12, 7, 13, 8, c3)
    pix(p, 14, 7, c3); pix(p, 14, 8, c3)
    fill(p, 1, 4, 1, 11, D)
    pix(p, 2, 6, W); pix(p, 8, 7, c3)
    if nm == "cryo_nozzle":
        pix(p, 6, 3, W); pix(p, 9, 12, W); pix(p, 12, 4, I); pix(p, 4, 13, I)
    add_item(nm, p)

p = new()
rect(p, 4, 2, 11, 14, L, B)
fill(p, 5, 3, 10, 12, I)
fill(p, 5, 5, 10, 5, M)
fill(p, 5, 9, 10, 9, M)
fill(p, 6, 1, 9, 2, M)
fill(p, 7, 0, 8, 1, W)
flake(p, 7, 7, W, L)
pix(p, 6, 13, W); pix(p, 9, 13, L)
add_item("locomotive_tank", p)

p = new()
rect(p, 1, 4, 14, 11, M, B)
fill(p, 0, 5, 1, 10, D)
fill(p, 14, 5, 15, 10, D)
rect(p, 3, 6, 7, 9, I, L)
rect(p, 8, 6, 12, 9, I, L)
pix(p, 3, 6, W); pix(p, 4, 6, W); pix(p, 8, 6, W)
fill(p, 7, 5, 8, 10, M)
pix(p, 6, 5, W); pix(p, 6, 6, W)
add_item("train_crew_goggles", p)

p = new()
rect(p, 2, 2, 13, 13, L, M)
fill(p, 3, 3, 12, 12, I)
for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
    pix(p, x, y, M)
flake(p, 7, 7, M, L)
for x, y in ((5, 5), (10, 5), (5, 10), (10, 10)):
    pix(p, x, y, W)
add_item("expedition_module", p)

p = new()
rect(p, 3, 2, 12, 13, L, M)
fill(p, 4, 3, 11, 11, I)
fill(p, 4, 3, 11, 5, M)
fill(p, 7, 2, 8, 3, D)
rect(p, 5, 8, 10, 10, L, M)
flake(p, 7, 7, W, I)
fill(p, 2, 4, 2, 11, D)
fill(p, 13, 4, 13, 11, D)
add_item("cold_chain_backpack", p)

p = new()
rect(p, 1, 4, 14, 11, I, L)
fill(p, 1, 6, 14, 6, L)
fill(p, 2, 5, 7, 5, W)
for x in range(3, 13, 2):
    pix(p, x, 9, M)
    pix(p, x, 10, L)
fill(p, 10, 4, 14, 11, W)
for y in (5, 7, 9):
    pix(p, 10, y, M)
rect(p, 11, 7, 13, 8, L, M)
add_item("train_ticket", p)

p = new()
rect(p, 5, 2, 10, 12, I, M)
fill(p, 6, 3, 9, 11, L)
fill(p, 7, 4, 8, 4, W)
fill(p, 7, 5, 8, 5, D)
flake(p, 7, 8, I, W)
fill(p, 4, 1, 11, 2, M)
pix(p, 7, 0, D); pix(p, 8, 0, D)
fill(p, 11, 1, 12, 1, L); pix(p, 12, 0, L); pix(p, 13, 1, L)
add_item("luggage_tag", p)

cube_col("ice_outpost", "ice_outpost_side", "ice_outpost_top", "ice_outpost_bottom")
cube_col("aurora_beacon", "aurora_beacon_side", "aurora_beacon_top", "aurora_beacon_bottom")
cube_col("aurora_beacon_lit", "aurora_beacon_side_lit", "aurora_beacon_top_lit", "aurora_beacon_bottom")
cube_all("aurora_signal", "aurora_signal")
cube_all("aurora_signal_lit", "aurora_signal_lit")
cube_all("frost_route_board", "frost_route_board")
cube_col("station_cold_air_port", "station_cold_air_port_side", "station_cold_air_port_top", "station_cold_air_port_bottom")
cube_col("jet_locomotive", "jet_locomotive_side", "jet_locomotive_top", "jet_locomotive_bottom")
cube_col("cold_chain_car", "cold_chain_car_side", "cold_chain_car_top", "cold_chain_car_bottom")
cube_col("refrigerated_container", "refrigerated_container_side", "refrigerated_container_top", "refrigerated_container_bottom")
cube_col("dining_counter", "dining_counter_side", "dining_counter_top", "dining_counter_bottom")
cube_all("ice_station_platform", "ice_station_platform")
cube_all("ice_station_sign", "ice_station_sign")
cube_all("drink_cart", "drink_cart")

BLOCKS = ["ice_outpost", "aurora_beacon", "aurora_signal", "frost_route_board", "station_cold_air_port", "jet_locomotive", "cold_chain_car", "refrigerated_container", "dining_counter", "ice_station_platform", "ice_station_sign", "drink_cart"]
for name in BLOCKS:
    write_json(os.path.join(IMOD, name + ".json"), {"parent": "create_winter:block/" + name})
    write_json(os.path.join(BSTATE, name + ".json"), {"variants": {"": {"model": "create_winter:block/" + name}}})
    write_json(os.path.join(LOOT, name + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "create_winter:" + name}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]
    })

write_json(os.path.join(BSTATE, "aurora_beacon.json"), {"variants": {
    "lit=false,tier=0": {"model": "create_winter:block/aurora_beacon"},
    "lit=false,tier=1": {"model": "create_winter:block/aurora_beacon"},
    "lit=false,tier=2": {"model": "create_winter:block/aurora_beacon"},
    "lit=true,tier=0": {"model": "create_winter:block/aurora_beacon_lit"},
    "lit=true,tier=1": {"model": "create_winter:block/aurora_beacon_lit"},
    "lit=true,tier=2": {"model": "create_winter:block/aurora_beacon_lit"}}})
write_json(os.path.join(BSTATE, "aurora_signal.json"), {"variants": {
    "lit=false": {"model": "create_winter:block/aurora_signal"},
    "lit=true": {"model": "create_winter:block/aurora_signal_lit"}}})

p = new()
fill(p, 0, 0, 15, 15, I)
for x in range(16):
    pix(p, x, 0, L); pix(p, x, 15, M)
for y in range(16):
    pix(p, 0, y, L); pix(p, 15, y, M)
fill(p, 3, 3, 12, 6, L)
write_png(os.path.join(ETEX, "ice_sled.png"), p)

for name in ("frost_compass", "ice_sled", "frost_nozzle", "tempered_nozzle", "cryo_nozzle", "locomotive_tank", "train_crew_goggles", "expedition_module", "cold_chain_backpack", "train_ticket", "luggage_tag"):
    write_json(os.path.join(IMOD, name + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:item/" + name}})


def shapeless(name, items, count=1):
    write_json(os.path.join(RECIPE, name + ".json"), {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [{"item": i} for i in items],
        "result": {"item": "create_winter:" + name, "count": count}
    })


shapeless("ice_outpost", ["create:brass_sheet", "create:andesite_casing", "create_winter:frost_bricks", "minecraft:chest"])
shapeless("aurora_beacon", ["create_winter:frost_crystal", "create_winter:frost_crystal", "minecraft:glass", "create:electron_tube"])
shapeless("aurora_signal", ["create_winter:frost_crystal", "minecraft:redstone", "minecraft:glass", "create:electron_tube"])
shapeless("frost_route_board", ["minecraft:oak_planks", "create_winter:frost_crystal", "minecraft:paper"])
shapeless("station_cold_air_port", ["create:copper_casing", "create:fluid_pipe", "create_winter:frost_bricks", "create:fluid_tank"])
shapeless("jet_locomotive", ["create:brass_casing", "create:propeller", "create:shaft", "create:fluid_tank"])
shapeless("cold_chain_car", ["create:andesite_casing", "create:fluid_tank", "minecraft:ice", "create:propeller"])
shapeless("refrigerated_container", ["create:fluid_tank", "minecraft:chest", "create_winter:frost_bricks"])
shapeless("dining_counter", ["minecraft:oak_planks", "minecraft:oak_planks", "minecraft:glass_bottle", "create_winter:frost_crystal"])
shapeless("ice_station_platform", ["create_winter:frost_bricks", "create_winter:frost_bricks", "create_winter:frost_bricks", "create_winter:frost_bricks"], 4)
shapeless("ice_station_sign", ["create_winter:ice_bricks", "create_winter:frost_crystal", "minecraft:stick"])
shapeless("drink_cart", ["minecraft:oak_planks", "minecraft:glass_bottle", "create_winter:frost_crystal", "create_winter:chilled_vodka"])
shapeless("frost_compass", ["create_winter:frost_crystal", "minecraft:compass", "create:brass_sheet"])
shapeless("ice_sled", ["create:propeller", "create:andesite_alloy", "create:andesite_alloy", "create_winter:ice_bricks"])
shapeless("frost_nozzle", ["create:copper_sheet", "create:propeller", "create_winter:frost_crystal"])
shapeless("tempered_nozzle", ["create:brass_sheet", "create_winter:frost_crystal", "create_winter:tempered_turbine_blade"])
shapeless("cryo_nozzle", ["create:sturdy_sheet", "create_winter:cryo_turbine_blade", "create_winter:frost_crystal", "create:precision_mechanism"])
shapeless("locomotive_tank", ["create:fluid_tank", "create:copper_sheet", "create_winter:frost_bricks"])
shapeless("train_crew_goggles", ["create_winter:winter_goggles", "create_winter:frost_crystal", "minecraft:leather"])
shapeless("expedition_module", ["create:brass_sheet", "minecraft:leather", "create_winter:frost_crystal", "minecraft:white_wool"])
shapeless("cold_chain_backpack", ["minecraft:leather", "minecraft:leather", "create_winter:frost_crystal", "minecraft:chest"])
shapeless("train_ticket", ["minecraft:paper", "create_winter:frost_crystal"])
shapeless("luggage_tag", ["minecraft:paper", "minecraft:string", "create:brass_sheet"])

ZH = {
    "block.create_winter.ice_outpost": "冰原前哨",
    "block.create_winter.aurora_beacon": "极光信标",
    "block.create_winter.aurora_signal": "极光信号灯",
    "block.create_winter.frost_route_board": "霜晶路线表",
    "block.create_winter.station_cold_air_port": "站台冷链接口",
    "block.create_winter.jet_locomotive": "冷气喷气机车",
    "block.create_winter.cold_chain_car": "冷链货运车厢",
    "block.create_winter.refrigerated_container": "冷藏货柜",
    "block.create_winter.dining_counter": "餐车柜台",
    "block.create_winter.ice_station_platform": "冰原站台",
    "block.create_winter.ice_station_sign": "冰原站牌",
    "block.create_winter.drink_cart": "酒水车",
    "item.create_winter.frost_compass": "霜晶罗盘",
    "item.create_winter.frost_compass.desc": "右键指向最近的霜晶生长器或冰原前哨",
    "item.create_winter.ice_sled": "冰橇",
    "item.create_winter.ice_sled.desc": "可填入冷气的冰橇，冰面移速更高",
    "item.create_winter.ice_sled.desc2": "手持箱子右键安装货箱，潜行空手取货",
    "item.create_winter.frost_nozzle": "霜冻喷口",
    "item.create_winter.tempered_nozzle": "冷淬喷口",
    "item.create_winter.cryo_nozzle": "极寒喷口",
    "item.create_winter.locomotive_tank": "机车冷气储罐",
    "item.create_winter.train_crew_goggles": "列车员护目镜",
    "item.create_winter.train_crew_goggles.desc": "戴在头上时提供工程师护目镜功能，并显示列车信息",
    "item.create_winter.train_crew_goggles.desc2": "显示机车与冷链车厢冷气、推力档位、方向与下一站",
    "item.create_winter.expedition_module": "远征插件",
    "item.create_winter.cold_chain_backpack": "冷链背包",
    "item.create_winter.train_ticket": "车票",
    "item.create_winter.luggage_tag": "行李标签",
    "module.create_winter.expedition.desc": "外骨骼插件：雪地与冰面移速提升 30%，寒冷环境冷气消耗降低 25%",
    "module.create_winter.cold_chain.desc": "外骨骼插件：扩展 6 格保鲜储存，拾取与存入的花束不会凋萎",
    "tooltip.create_winter.nozzle.none": "未安装",
    "tooltip.create_winter.nozzle.frost": "霜冻喷口",
    "tooltip.create_winter.nozzle.tempered": "冷淬喷口",
    "tooltip.create_winter.nozzle.cryo": "极寒喷口",
    "create_winter.goggles.outpost": "下次补给冷却：%s 秒",
    "create_winter.goggles.aurora": "极光信标 冷气：%s / %s mB  夜视半径：%s",
    "create_winter.goggles.jet_air": "机车冷气：%s / %s mB",
    "create_winter.goggles.jet_nozzle": "喷口：%s",
    "create_winter.goggles.jet_thrust": "推力：%s 格/秒，消耗 %s mB/秒",
    "create_winter.goggles.jet_tanks": "冷气储罐：%s / %s",
    "create_winter.goggles.port": "站台冷链接口：%s / %s mB",
    "create_winter.goggles.cold_chain_car": "冷链车厢冷气：%s / %s mB",
    "create_winter.goggles.container_cold": "冷藏货柜冷气：%s / %s mB",
    "create_winter.goggles.container_state": "状态：%s",
    "create_winter.goggles.container_fresh": "保鲜中",
    "create_winter.goggles.container_stale": "需补冷气",
    "create_winter.goggles.container_items": "储存物品：%s 件",
    "create_winter.goggles.dining_cold": "餐车柜台冷气：%s / %s mB",
    "create_winter.goggles.dining_cups": "可供应：%s 杯冰镇伏特加",
    "hud.create_winter.goggles.speed": "速度：%s 格/秒",
    "hud.create_winter.goggles.dir_fwd": "方向：正向",
    "hud.create_winter.goggles.dir_back": "方向：反向",
    "hud.create_winter.goggles.next": "下一站：%s",
    "hud.create_winter.goggles.at": "当前站：%s",
    "hud.create_winter.goggles.jet_cold": "机车冷气：%s / %s mB",
    "hud.create_winter.goggles.jet_nozzle": "喷口：%s",
    "hud.create_winter.goggles.nozzle.0": "未安装",
    "hud.create_winter.goggles.nozzle.1": "霜冻",
    "hud.create_winter.goggles.nozzle.2": "冷淬",
    "hud.create_winter.goggles.nozzle.3": "极寒",
    "hud.create_winter.goggles.chain_cold": "冷链车厢冷气：%s mB",
    "hud.create_winter.goggles.outpost": "最近前哨：%s %s 格",
    "message.create_winter.outpost.cooldown": "补给冷却中，还需 %s 秒",
    "message.create_winter.outpost.claimed": "已领取前哨补给",
    "message.create_winter.compass_none": "附近未探测到霜晶生长器或冰原前哨",
    "message.create_winter.compass_found": "最近目标：%s（%s，%s 格）",
    "message.create_winter.route_station": "最近车站：%s（%s，%s 格）",
    "message.create_winter.route_none": "附近未探测到已命名的列车站",
    "message.create_winter.route_outpost": "最近前哨：%s，%s 格",
    "message.create_winter.dir.north": "北",
    "message.create_winter.dir.south": "南",
    "message.create_winter.dir.east": "东",
    "message.create_winter.dir.west": "西",
    "message.create_winter.dir.northeast": "东北",
    "message.create_winter.dir.northwest": "西北",
    "message.create_winter.dir.southeast": "东南",
    "message.create_winter.dir.southwest": "西南",
    "message.create_winter.dir.here": "此处",
}
EN = {
    "block.create_winter.ice_outpost": "Ice Outpost",
    "block.create_winter.aurora_beacon": "Aurora Beacon",
    "block.create_winter.aurora_signal": "Aurora Signal",
    "block.create_winter.frost_route_board": "Frost Route Board",
    "block.create_winter.station_cold_air_port": "Station Cold Air Port",
    "block.create_winter.jet_locomotive": "Cold Air Jet Locomotive",
    "block.create_winter.cold_chain_car": "Cold Chain Car",
    "block.create_winter.refrigerated_container": "Refrigerated Container",
    "block.create_winter.dining_counter": "Dining Counter",
    "block.create_winter.ice_station_platform": "Ice Station Platform",
    "block.create_winter.ice_station_sign": "Ice Station Sign",
    "block.create_winter.drink_cart": "Drink Cart",
    "item.create_winter.frost_compass": "Frost Compass",
    "item.create_winter.frost_compass.desc": "Right-click to locate the nearest Frost Crystal Grower or Ice Outpost",
    "item.create_winter.ice_sled": "Ice Sled",
    "item.create_winter.ice_sled.desc": "A cold-air powered sled, faster on ice",
    "item.create_winter.ice_sled.desc2": "Right-click with a chest to add cargo; sneak right-click empty-handed to unload",
    "item.create_winter.frost_nozzle": "Frost Nozzle",
    "item.create_winter.tempered_nozzle": "Tempered Nozzle",
    "item.create_winter.cryo_nozzle": "Cryo Nozzle",
    "item.create_winter.locomotive_tank": "Locomotive Cold Air Tank",
    "item.create_winter.train_crew_goggles": "Train Crew Goggles",
    "item.create_winter.train_crew_goggles.desc": "Engineer goggles when worn, plus train readouts",
    "item.create_winter.train_crew_goggles.desc2": "Shows locomotive and cold chain car cold air, thrust tier, heading and next station",
    "item.create_winter.expedition_module": "Expedition Module",
    "item.create_winter.cold_chain_backpack": "Cold Chain Backpack",
    "item.create_winter.train_ticket": "Train Ticket",
    "item.create_winter.luggage_tag": "Luggage Tag",
    "module.create_winter.expedition.desc": "Exoskeleton module: +30% speed on snow and ice, -25% cold air use in cold biomes",
    "module.create_winter.cold_chain.desc": "Exoskeleton module: +6 preserved storage slots; stored bouquets never wither",
    "tooltip.create_winter.nozzle.none": "None",
    "tooltip.create_winter.nozzle.frost": "Frost Nozzle",
    "tooltip.create_winter.nozzle.tempered": "Tempered Nozzle",
    "tooltip.create_winter.nozzle.cryo": "Cryo Nozzle",
    "create_winter.goggles.outpost": "Next supply: %s s",
    "create_winter.goggles.aurora": "Aurora Beacon Cold Air: %s / %s mB  Vision: %s",
    "create_winter.goggles.jet_air": "Locomotive Cold Air: %s / %s mB",
    "create_winter.goggles.jet_nozzle": "Nozzle: %s",
    "create_winter.goggles.jet_thrust": "Thrust: %s blocks/s, %s mB/s",
    "create_winter.goggles.jet_tanks": "Tanks: %s / %s",
    "create_winter.goggles.port": "Station Cold Air Port: %s / %s mB",
    "create_winter.goggles.cold_chain_car": "Cold Chain Car: %s / %s mB",
    "create_winter.goggles.container_cold": "Container Cold Air: %s / %s mB",
    "create_winter.goggles.container_state": "State: %s",
    "create_winter.goggles.container_fresh": "Preserving",
    "create_winter.goggles.container_stale": "Needs Cold Air",
    "create_winter.goggles.container_items": "Stored items: %s",
    "create_winter.goggles.dining_cold": "Dining Counter Cold Air: %s / %s mB",
    "create_winter.goggles.dining_cups": "Chilled vodka servings: %s",
    "hud.create_winter.goggles.speed": "Speed: %s b/s",
    "hud.create_winter.goggles.dir_fwd": "Heading: Forward",
    "hud.create_winter.goggles.dir_back": "Heading: Reverse",
    "hud.create_winter.goggles.next": "Next stop: %s",
    "hud.create_winter.goggles.at": "At station: %s",
    "hud.create_winter.goggles.jet_cold": "Locomotive Cold Air: %s / %s mB",
    "hud.create_winter.goggles.jet_nozzle": "Nozzle: %s",
    "hud.create_winter.goggles.nozzle.0": "None",
    "hud.create_winter.goggles.nozzle.1": "Frost",
    "hud.create_winter.goggles.nozzle.2": "Tempered",
    "hud.create_winter.goggles.nozzle.3": "Cryo",
    "hud.create_winter.goggles.chain_cold": "Cold Chain Car Cold Air: %s mB",
    "hud.create_winter.goggles.outpost": "Nearest Outpost: %s %s blocks",
    "message.create_winter.outpost.cooldown": "Supply cooling down: %s s left",
    "message.create_winter.outpost.claimed": "Outpost supplies claimed",
    "message.create_winter.compass_none": "No Frost Crystal Grower or Ice Outpost nearby",
    "message.create_winter.compass_found": "Nearest: %s (%s, %s blocks)",
    "message.create_winter.route_station": "Nearest station: %s (%s, %s blocks)",
    "message.create_winter.route_none": "No named train station nearby",
    "message.create_winter.route_outpost": "Nearest outpost: %s, %s blocks",
    "message.create_winter.dir.north": "N",
    "message.create_winter.dir.south": "S",
    "message.create_winter.dir.east": "E",
    "message.create_winter.dir.west": "W",
    "message.create_winter.dir.northeast": "NE",
    "message.create_winter.dir.northwest": "NW",
    "message.create_winter.dir.southeast": "SE",
    "message.create_winter.dir.southwest": "SW",
    "message.create_winter.dir.here": "here",
}
for lang, add in (("zh_cn.json", ZH), ("en_us.json", EN)):
    path = os.path.join(ASSETS, "lang", lang)
    obj = json.load(open(path, encoding="utf-8")) if os.path.exists(path) else {}
    obj.update(add)
    write_json(path, obj)
print("chapter3 assets done")