import struct, zlib, os, json, math

ROOT = r"D:\WTZ\create_winter\src\main\resources"
A = os.path.join(ROOT, "assets", "create_winter")
BLOCK = os.path.join(A, "textures", "block")
ITEM = os.path.join(A, "textures", "item")
ARMOR = os.path.join(A, "textures", "models", "armor")
for d in (BLOCK, ITEM, ARMOR):
    os.makedirs(d, exist_ok=True)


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
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(4))


def blank(w=16, h=16, c=(0, 0, 0, 0)):
    return [[c for _ in range(w)] for _ in range(h)]


def put(px, x, y, c):
    h = len(px)
    w = len(px[0])
    if 0 <= x < w and 0 <= y < h:
        px[y][x] = c if len(c) == 4 else c + (255,)


def rect(px, x0, y0, x1, y1, c):
    for y in range(y0, y1):
        for x in range(x0, x1):
            put(px, x, y, c)


DARK = (24, 30, 40, 255)
EDGE = (52, 64, 82, 255)
MID = (92, 112, 136, 255)
HI = (160, 188, 210, 255)
ICE = (120, 208, 244, 255)


def frame_panel(px, x0, y0, x1, y1, base, hi, dark):
    rect(px, x0, y0, x1, y1, base)
    for x in range(x0, x1):
        put(px, x, y0, hi)
        put(px, x, y1 - 1, dark)
    for y in range(y0, y1):
        put(px, x0, y, hi)
        put(px, x1 - 1, y, dark)


def freezer_side():
    px = blank(16, 16, DARK)
    frame_panel(px, 1, 1, 15, 15, EDGE, MID, DARK)
    for y in range(3, 13):
        for x in range(3, 13):
            t = 1.0 - (abs(x - 7.5) + abs(y - 7.5)) / 12.0
            put(px, x, y, lerp(EDGE, ICE, t * 0.55))
    for i in range(3, 13):
        put(px, i, 7, HI if i % 2 else MID)
        put(px, i, 8, MID)
    for y in range(2, 14, 3):
        put(px, 2, y, HI)
        put(px, 13, y, HI)
    for y in range(3, 13, 2):
        put(px, 3, y, lerp(ICE, EDGE, 0.3))
        put(px, 12, y, lerp(ICE, EDGE, 0.3))
    return px


def freezer_top():
    px = blank(16, 16, DARK)
    frame_panel(px, 0, 0, 16, 16, EDGE, MID, DARK)
    frame_panel(px, 3, 3, 13, 13, lerp(EDGE, ICE, 0.3), HI, DARK)
    for y in range(5, 11):
        for x in range(5, 11):
            dx = x - 7.5
            dy = y - 7.5
            r = (dx * dx + dy * dy) ** 0.5
            put(px, x, y, lerp(ICE, HI, 1.0 - r / 4.0))
    rect(px, 6, 6, 10, 10, (220, 248, 255, 255))
    return px


def freezer_bottom():
    px = blank(16, 16, DARK)
    frame_panel(px, 0, 0, 16, 16, EDGE, MID, DARK)
    rect(px, 2, 2, 14, 14, lerp(EDGE, DARK, 0.4))
    for i in range(4, 12, 2):
        put(px, i, 7, MID)
        put(px, 7, i, MID)
    return px


def charger_side():
    px = blank(16, 16, DARK)
    frame_panel(px, 1, 0, 15, 16, EDGE, MID, DARK)
    rect(px, 4, 4, 12, 10, (20, 40, 56, 255))
    for y in range(5, 9):
        for x in range(5, 11):
            t = (y - 5) / 4.0
            put(px, x, y, lerp(ICE, (40, 90, 130, 255), t))
    put(px, 7, 4, HI)
    put(px, 8, 4, HI)
    for x in range(3, 13):
        put(px, x, 12, MID)
        put(px, x, 13, DARK)
    put(px, 7, 12, ICE)
    put(px, 8, 12, ICE)
    put(px, 3, 3, HI)
    put(px, 12, 3, HI)
    return px


def charger_top():
    px = blank(16, 16, DARK)
    frame_panel(px, 0, 0, 16, 16, EDGE, MID, DARK)
    frame_panel(px, 3, 3, 13, 13, (30, 56, 78, 255), HI, DARK)
    for y in range(5, 11):
        for x in range(5, 11):
            dx = x - 7.5
            dy = y - 7.5
            r = (dx * dx + dy * dy) ** 0.5
            if r < 3.6:
                put(px, x, y, lerp(ICE, HI, 1.0 - r / 3.6))
    put(px, 7, 7, (235, 250, 255, 255))
    put(px, 8, 8, (235, 250, 255, 255))
    return px


def charger_bottom():
    px = blank(16, 16, DARK)
    frame_panel(px, 0, 0, 16, 16, EDGE, MID, DARK)
    rect(px, 2, 2, 14, 14, lerp(EDGE, DARK, 0.5))
    for i in range(3, 13, 2):
        put(px, i, 8, MID)
    return px


def chest_item(base, hi, accent):
    px = blank(16, 16)
    for y in range(3, 14):
        for x in range(3, 13):
            put(px, x, y, base)
    for x in range(2, 5):
        for y in range(4, 8):
            put(px, x, y, base)
        for y in range(8, 12):
            put(px, x, y, lerp(base, DARK, 0.4))
    for x in range(11, 14):
        for y in range(4, 8):
            put(px, x, y, base)
        for y in range(8, 12):
            put(px, x, y, lerp(base, DARK, 0.4))
    for x in range(3, 13):
        put(px, x, 3, hi)
    for y in range(4, 14):
        put(px, 3, y, hi)
        put(px, 12, y, DARK)
    for x in range(4, 12):
        put(px, x, 13, DARK)
    rect(px, 6, 6, 10, 10, accent)
    rect(px, 7, 7, 9, 9, (225, 248, 255, 255))
    put(px, 7, 4, hi)
    put(px, 8, 4, hi)
    return px


def module_item(c1, c2, pattern):
    px = blank(16, 16)
    frame_panel(px, 2, 2, 14, 14, (40, 48, 60, 255), HI, DARK)
    rect(px, 4, 4, 12, 12, (22, 28, 36, 255))
    for (x, y) in pattern:
        put(px, x, y, c1)
        put(px, x + 1, y, c2)
    put(px, 3, 3, HI)
    put(px, 12, 3, HI)
    put(px, 3, 12, HI)
    put(px, 12, 12, HI)
    return px


def armor_layer(base, hi, accent):
    px = blank(64, 32)
    rect(px, 16, 16, 40, 32, base)
    for x in range(16, 40):
        put(px, x, 16, hi)
        put(px, x, 17, hi)
        put(px, x, 31, DARK)
    for y in range(16, 32):
        put(px, 16, y, hi)
        put(px, 39, y, DARK)
    for x in range(16, 40, 4):
        for y in range(18, 30):
            put(px, x, y, lerp(base, DARK, 0.35))
    rect(px, 24, 20, 32, 28, lerp(base, DARK, 0.5))
    rect(px, 25, 21, 31, 27, accent)
    rect(px, 27, 23, 29, 25, (225, 248, 255, 255))
    for x in range(18, 38, 3):
        put(px, x, 19, hi)
    return px


write_png(os.path.join(BLOCK, "freezer_side.png"), freezer_side())
write_png(os.path.join(BLOCK, "freezer_top.png"), freezer_top())
write_png(os.path.join(BLOCK, "freezer_bottom.png"), freezer_bottom())
write_png(os.path.join(BLOCK, "cold_air_charger_side.png"), charger_side())
write_png(os.path.join(BLOCK, "cold_air_charger_top.png"), charger_top())
write_png(os.path.join(BLOCK, "cold_air_charger_bottom.png"), charger_bottom())

tiers = {
    "andesite": ((92, 112, 136, 255), (170, 196, 216, 255), (70, 160, 210, 255)),
    "brass": ((186, 142, 62, 255), (240, 214, 130, 255), (80, 190, 230, 255)),
    "sturdy": ((70, 62, 96, 255), (150, 140, 190, 255), (130, 220, 250, 255)),
}
for name, (c1, c2, c3) in tiers.items():
    write_png(os.path.join(ITEM, "exoskeleton_" + name + ".png"), chest_item(c1, c2, c3))
    write_png(os.path.join(ARMOR, "exoskeleton_" + name + "_layer_1.png"), armor_layer(c1, c2, c3))

write_png(os.path.join(ITEM, "storage_module.png"), module_item(
    (120, 200, 240, 255), (200, 240, 255, 255),
    [(5, 5), (6, 5), (8, 5), (9, 5), (5, 7), (6, 7), (8, 7), (9, 7), (5, 9), (6, 9), (8, 9), (9, 9)]))
write_png(os.path.join(ITEM, "efficiency_module.png"), module_item(
    (130, 230, 150, 255), (210, 255, 220, 255),
    [(6, 5), (7, 5), (5, 6), (5, 7), (6, 8), (7, 8), (8, 8), (9, 7), (9, 6)]))
write_png(os.path.join(ITEM, "capacity_module.png"), module_item(
    (160, 150, 250, 255), (220, 215, 255, 255),
    [(5, 5), (6, 5), (8, 5), (9, 5), (5, 6), (9, 6), (5, 7), (9, 7), (5, 8), (6, 8), (8, 8), (9, 8), (5, 9), (9, 9)]))
write_png(os.path.join(ITEM, "reinforce_module.png"), module_item(
    (250, 190, 90, 255), (255, 230, 170, 255),
    [(6, 5), (7, 5), (5, 6), (8, 6), (5, 7), (8, 7), (6, 8), (7, 8), (6, 9), (7, 9)]))
write_png(os.path.join(ITEM, "portable_pump_upgrade.png"), module_item(
    (110, 210, 245, 255), (200, 245, 255, 255),
    [(5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (5, 6), (9, 6), (6, 7), (8, 7), (7, 8), (7, 9), (6, 10), (8, 10)]))
write_png(os.path.join(ITEM, "mobility_upgrade.png"), module_item(
    (140, 240, 160, 255), (220, 255, 225, 255),
    [(6, 5), (7, 5), (7, 6), (6, 7), (5, 8), (5, 9), (5, 10), (8, 8), (9, 9), (10, 10), (7, 8), (7, 9)]))

# blockstates
bs = json.load(open(os.path.join(A, "blockstates", "cold_air_maker.json")))
def make_bs(model):
    v = {}
    for facing, tr in bs["variants"].items():
        d = {"model": "create_winter:block/" + model}
        for k in ("x", "y"):
            if k in tr:
                d[k] = tr[k]
        v[facing] = d
    return {"variants": v}

json.dump(make_bs("freezer"), open(os.path.join(A, "blockstates", "freezer.json"), "w"), indent=2)
json.dump({"variants": {"": {"model": "create_winter:block/cold_air_charger"}}},
          open(os.path.join(A, "blockstates", "cold_air_charger.json"), "w"), indent=2)

# block models
freezer_model = {
    "parent": "minecraft:block/block",
    "textures": {
        "particle": "create_winter:block/freezer_side",
        "side": "create_winter:block/freezer_side",
        "top": "create_winter:block/freezer_top",
        "bottom": "create_winter:block/freezer_bottom"
    },
    "elements": [
        {"from": [1, 0, 1], "to": [15, 4, 15], "faces": {
            "down": {"uv": [0, 0, 16, 16], "texture": "#bottom"},
            "up": {"uv": [0, 0, 16, 16], "texture": "#top"},
            "north": {"uv": [0, 0, 16, 4], "texture": "#side"},
            "south": {"uv": [0, 0, 16, 4], "texture": "#side"},
            "west": {"uv": [0, 0, 16, 4], "texture": "#side"},
            "east": {"uv": [0, 0, 16, 4], "texture": "#side"}}},
        {"from": [1, 12, 1], "to": [15, 16, 15], "faces": {
            "down": {"uv": [0, 0, 16, 16], "texture": "#top"},
            "up": {"uv": [0, 0, 16, 16], "texture": "#top"},
            "north": {"uv": [0, 0, 16, 4], "texture": "#side"},
            "south": {"uv": [0, 0, 16, 4], "texture": "#side"},
            "west": {"uv": [0, 0, 16, 4], "texture": "#side"},
            "east": {"uv": [0, 0, 16, 4], "texture": "#side"}}},
        {"from": [1, 4, 1], "to": [3, 12, 3], "faces": {
            "north": {"uv": [0, 4, 2, 12], "texture": "#side"},
            "south": {"uv": [0, 4, 2, 12], "texture": "#side"},
            "west": {"uv": [0, 4, 2, 12], "texture": "#side"},
            "east": {"uv": [0, 4, 2, 12], "texture": "#side"}}},
        {"from": [13, 4, 1], "to": [15, 12, 3], "faces": {
            "north": {"uv": [14, 4, 16, 12], "texture": "#side"},
            "south": {"uv": [14, 4, 16, 12], "texture": "#side"},
            "west": {"uv": [14, 4, 16, 12], "texture": "#side"},
            "east": {"uv": [14, 4, 16, 12], "texture": "#side"}}},
        {"from": [1, 4, 13], "to": [3, 12, 15], "faces": {
            "north": {"uv": [0, 4, 2, 12], "texture": "#side"},
            "south": {"uv": [0, 4, 2, 12], "texture": "#side"},
            "west": {"uv": [0, 4, 2, 12], "texture": "#side"},
            "east": {"uv": [0, 4, 2, 12], "texture": "#side"}}},
        {"from": [13, 4, 13], "to": [15, 12, 15], "faces": {
            "north": {"uv": [14, 4, 16, 12], "texture": "#side"},
            "south": {"uv": [14, 4, 16, 12], "texture": "#side"},
            "west": {"uv": [14, 4, 16, 12], "texture": "#side"},
            "east": {"uv": [14, 4, 16, 12], "texture": "#side"}}}
    ]
}
json.dump(freezer_model, open(os.path.join(A, "models", "block", "freezer.json"), "w"), indent=2)

charger_model = {
    "parent": "minecraft:block/cube",
    "textures": {
        "particle": "create_winter:block/cold_air_charger_side",
        "down": "create_winter:block/cold_air_charger_bottom",
        "up": "create_winter:block/cold_air_charger_top",
        "north": "create_winter:block/cold_air_charger_side",
        "south": "create_winter:block/cold_air_charger_side",
        "west": "create_winter:block/cold_air_charger_side",
        "east": "create_winter:block/cold_air_charger_side"
    }
}
json.dump(charger_model, open(os.path.join(A, "models", "block", "cold_air_charger.json"), "w"), indent=2)

for name in ["freezer", "cold_air_charger"]:
    json.dump({"parent": "create_winter:block/" + name},
              open(os.path.join(A, "models", "item", name + ".json"), "w"), indent=2)

for name in ["exoskeleton_andesite", "exoskeleton_brass", "exoskeleton_sturdy",
             "storage_module", "efficiency_module", "capacity_module", "reinforce_module",
             "portable_pump_upgrade", "mobility_upgrade"]:
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:item/" + name}},
              open(os.path.join(A, "models", "item", name + ".json"), "w"), indent=2)

# loot tables
for name in ["freezer", "cold_air_charger"]:
    lt = {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": "create_winter:" + name}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]
        }]
    }
    json.dump(lt, open(os.path.join(ROOT, "data", "create_winter", "loot_tables", "blocks", name + ".json"), "w"), indent=2)

# recipes
RD = os.path.join(ROOT, "data", "create_winter", "recipes", "freezing")
os.makedirs(RD, exist_ok=True)
recipes = {
    "water_to_ice": ("minecraft:water_bucket", "minecraft:ice", 1),
    "ice_to_packed_ice": ("minecraft:ice", "minecraft:packed_ice", 1),
    "packed_ice_to_blue_ice": ("minecraft:packed_ice", "minecraft:blue_ice", 1),
    "magma_cream_to_slime": ("minecraft:magma_cream", "minecraft:slime_ball", 1),
    "rotten_flesh_to_leather": ("minecraft:rotten_flesh", "minecraft:leather", 1),
    "poisonous_potato_to_potato": ("minecraft:poisonous_potato", "minecraft:potato", 1)
}
for rid, (inp, out, cnt) in recipes.items():
    r = {"type": "create_winter:freezing", "ingredient": {"item": inp}, "result": {"item": out}}
    if cnt > 1:
        r["result"]["count"] = cnt
    json.dump(r, open(os.path.join(RD, rid + ".json"), "w"), indent=2)

write_png(os.path.join(ITEM, "jet_upgrade.png"), module_item(
    (255, 160, 90, 255), (255, 225, 170, 255),
    [(7, 4), (8, 4), (6, 5), (7, 5), (8, 5), (9, 5), (7, 6), (8, 6), (7, 7), (8, 7), (6, 8), (9, 8), (7, 9), (8, 9)]))
write_png(os.path.join(ITEM, "fluid_tank_upgrade.png"), module_item(
    (90, 190, 250, 255), (190, 240, 255, 255),
    [(6, 4), (7, 4), (8, 4), (9, 4), (5, 5), (10, 5), (5, 6), (10, 6), (5, 7), (10, 7), (5, 8), (10, 8), (5, 9), (10, 9), (6, 10), (7, 10), (8, 10), (9, 10), (7, 6), (8, 6), (7, 7), (8, 7)]))
write_png(os.path.join(ITEM, "auto_charge_upgrade.png"), module_item(
    (250, 230, 120, 255), (255, 250, 210, 255),
    [(8, 4), (7, 5), (6, 6), (7, 6), (8, 6), (8, 7), (7, 8), (6, 9), (6, 10), (7, 9), (8, 9), (9, 8)]))
write_png(os.path.join(ITEM, "pickup_upgrade.png"), module_item(
    (220, 120, 240, 255), (245, 205, 255, 255),
    [(5, 5), (6, 5), (9, 5), (10, 5), (5, 6), (6, 6), (9, 6), (10, 6), (5, 7), (6, 7), (9, 7), (10, 7), (5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8), (6, 9), (7, 9), (8, 9), (9, 9), (7, 10), (8, 10)]))

def tank_item():
    px = blank(16, 16)
    rect(px, 5, 2, 11, 4, HI)
    rect(px, 6, 1, 10, 2, MID)
    rect(px, 4, 4, 12, 13, EDGE)
    rect(px, 5, 5, 11, 12, (60, 120, 160, 255))
    for y in range(5, 11):
        put(px, 6, y, HI)
    rect(px, 5, 10, 11, 12, ICE)
    rect(px, 4, 13, 12, 14, DARK)
    put(px, 4, 4, HI)
    put(px, 11, 4, HI)
    put(px, 7, 7, (230, 250, 255, 255))
    put(px, 8, 7, (230, 250, 255, 255))
    return px

def gun_item():
    px = blank(16, 16)
    rect(px, 2, 6, 12, 9, EDGE)
    rect(px, 12, 7, 14, 8, HI)
    rect(px, 3, 5, 10, 6, MID)
    rect(px, 4, 9, 7, 13, DARK)
    rect(px, 7, 9, 9, 11, EDGE)
    rect(px, 9, 6, 12, 9, ICE)
    put(px, 10, 7, (235, 250, 255, 255))
    put(px, 11, 7, (235, 250, 255, 255))
    return px

def board_item():
    px = blank(16, 16)
    rect(px, 2, 9, 14, 12, EDGE)
    rect(px, 3, 8, 13, 9, MID)
    rect(px, 4, 7, 12, 8, HI)
    rect(px, 5, 10, 11, 11, ICE)
    rect(px, 2, 12, 5, 14, DARK)
    rect(px, 11, 12, 14, 14, DARK)
    rect(px, 3, 11, 5, 12, (60, 160, 220, 255))
    rect(px, 11, 11, 13, 12, (60, 160, 220, 255))
    put(px, 7, 9, (235, 250, 255, 255))
    put(px, 8, 9, (235, 250, 255, 255))
    return px

def bottle_item():
    px = blank(16, 16)
    rect(px, 6, 2, 10, 4, (200, 235, 250, 255))
    rect(px, 5, 4, 11, 13, (120, 190, 230, 255))
    rect(px, 6, 5, 10, 12, (170, 225, 250, 255))
    rect(px, 6, 9, 10, 12, ICE)
    rect(px, 6, 13, 10, 14, (80, 150, 200, 255))
    put(px, 6, 6, (240, 252, 255, 255))
    put(px, 7, 6, (240, 252, 255, 255))
    return px

write_png(os.path.join(ITEM, "portable_cold_air_tank.png"), tank_item())
write_png(os.path.join(ITEM, "cold_air_gun.png"), gun_item())
write_png(os.path.join(ITEM, "cold_air_hovercraft.png"), board_item())
write_png(os.path.join(ITEM, "ice_bottle.png"), bottle_item())

for name in ["jet_upgrade", "fluid_tank_upgrade", "auto_charge_upgrade", "pickup_upgrade",
             "portable_cold_air_tank", "cold_air_gun", "cold_air_hovercraft", "ice_bottle"]:
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:item/" + name}},
              open(os.path.join(A, "models", "item", name + ".json"), "w"), indent=2)

ENT = os.path.join(A, "textures", "entity")
os.makedirs(ENT, exist_ok=True)
px = blank(16, 16, (255, 255, 255, 255))
for y in range(16):
    for x in range(16):
        v = 235 - ((x * 7 + y * 13) % 30)
        put(px, x, y, (v, v, v, 255))
write_png(os.path.join(ENT, "exo_arms.png"), px)
px = blank(16, 16, (210, 235, 250, 255))
for y in range(16):
    for x in range(16):
        v = 200 - ((x * 5 + y * 11) % 40)
        put(px, x, y, (v - 40 if v > 180 else v, v - 10, v, 255))
write_png(os.path.join(ENT, "cold_air_hovercraft.png"), px)

json.dump({
    "type": "minecraft:crafting_shaped",
    "pattern": ["I  ", " I ", "  I"],
    "key": {"I": {"item": "minecraft:ice"}},
    "result": {"item": "create_winter:ice_bottle", "count": 3}
}, open(os.path.join(ROOT, "data", "create_winter", "recipes", "ice_bottle.json"), "w"), indent=2)

# lang
en_path = os.path.join(A, "lang", "en_us.json")
zh_path = os.path.join(A, "lang", "zh_cn.json")
en = json.load(open(en_path, encoding="utf-8"))
zh = json.load(open(zh_path, encoding="utf-8"))
en.pop("item.create_winter.adhesion_gripper", None)
en.pop("item.create_winter.adhesion_gripper.desc", None)
zh.pop("item.create_winter.adhesion_gripper", None)
zh.pop("item.create_winter.adhesion_gripper.desc", None)
en.update({
    "block.create_winter.freezer": "Freezer",
    "block.create_winter.cold_air_charger": "Cold Air Refill Station",
    "item.create_winter.exoskeleton_andesite": "Winter Exoskeleton (Andesite)",
    "item.create_winter.exoskeleton_brass": "Winter Exoskeleton (Brass)",
    "item.create_winter.exoskeleton_sturdy": "Winter Exoskeleton (Sturdy Sheet)",
    "item.create_winter.storage_module": "Storage Module",
    "item.create_winter.efficiency_module": "Efficiency Module",
    "item.create_winter.capacity_module": "Capacity Module",
    "item.create_winter.reinforce_module": "Reinforcement Module",
    "module.create_winter.storage.desc": "+9 storage slots",
    "module.create_winter.efficiency.desc": "-20% cold air consumption",
    "module.create_winter.capacity.desc": "+500 mB cold air capacity",
    "module.create_winter.reinforce.desc": "+2 armor, +1 toughness",
    "item.create_winter.portable_pump_upgrade": "Portable Pump Upgrade",
    "item.create_winter.mobility_upgrade": "Locomotion Upgrade",
    "module.create_winter.pump.desc": "Arms holding a Create Spout can store fluid in their arm tank and pump between the tank and fluid containers",
    "module.create_winter.mobility.desc": "+50% movement speed. With a Create Sticker in an arm slot, climb walls and ceilings",
    "gui.create_winter.exoskeleton.arm_fluid": "%s: %s / %s mB",
    "gui.create_winter.exoskeleton.empty": "Empty",
    "tooltip.create_winter.exoskeleton.tier": "%s mechanical arms, %s module slots",
    "tooltip.create_winter.exoskeleton.cold": "Cold Air: %s/%s mB (-%s mB/s)",
    "tooltip.create_winter.exoskeleton.key": "Press V to open the exoskeleton panel",
    "key.categories.create_winter": "Create: Winter",
    "key.create_winter.exoskeleton": "Open Exoskeleton Panel",
    "gui.create_winter.exoskeleton": "Winter Exoskeleton",
    "gui.create_winter.exoskeleton.arms": "Mechanical Arms (%s)",
    "gui.create_winter.exoskeleton.modules": "Modules (%s)",
    "gui.create_winter.exoskeleton.storage": "Storage (%s)",
    "hud.create_winter.exo.arm_mine": "Arm %s: %s -> mine %s",
    "hud.create_winter.exo.missing_tool": "Missing %s (mechanical arms)",
    "item.create_winter.portable_cold_air_tank": "Portable Cold Air Tank",
    "item.create_winter.cold_air_gun": "Cold Air Sprayer",
    "item.create_winter.cold_air_hovercraft": "Cold Air Hovercraft",
    "item.create_winter.ice_bottle": "Ice Bottle",
    "item.create_winter.jet_upgrade": "Jet Upgrade",
    "item.create_winter.fluid_tank_upgrade": "Fluid Tank Upgrade",
    "item.create_winter.auto_charge_upgrade": "Auto Charge Upgrade",
    "item.create_winter.pickup_upgrade": "Item Pickup Upgrade",
    "module.create_winter.jet.desc": "While airborne, hold Jump to consume cold air and fly upward",
    "module.create_winter.fluid_tank.desc": "+1000 mB fluid capacity per arm",
    "module.create_winter.auto_charge.desc": "Automatically draw up to 100 mB/s from nearby Cold Air Refill Stations",
    "module.create_winter.pickup.desc": "Mechanical arms pick up nearby dropped items into Storage slots",
    "item.create_winter.cold_air_gun.desc": "Sprays cold air (%s mB) to freeze entities, water and lava. Can be equipped in an arm slot",
    "item.create_winter.cold_air_hovercraft.desc": "Rideable. Fill with cold air for high speed and 1-block step climbing",
    "item.create_winter.ice_bottle.desc": "Fills like a glass bottle, can be drunk, and is consumed on use",
    "tooltip.create_winter.portable_tank.cold": "Cold Air: %s/%s mB",
    "tooltip.create_winter.portable_tank.help": "Right-click a fluid container to fill, sneak-right-click to charge worn exoskeleton",
    "key.create_winter.switch_arm": "Switch Selected Mechanical Arm",
    "hud.create_winter.exo.selected": "Arm %s: %s (%s/%s)",
    "hud.create_winter.exo.switch": " [Q]"
})
zh.update({
    "block.create_winter.freezer": "冷冻器",
    "block.create_winter.cold_air_charger": "冷气充注站",
    "item.create_winter.exoskeleton_andesite": "凛冬工业外骨骼（安山）",
    "item.create_winter.exoskeleton_brass": "凛冬工业外骨骼（黄铜）",
    "item.create_winter.exoskeleton_sturdy": "凛冬工业外骨骼（坚固板）",
    "item.create_winter.storage_module": "储存插件",
    "item.create_winter.efficiency_module": "节能插件",
    "item.create_winter.capacity_module": "扩容插件",
    "item.create_winter.reinforce_module": "强化插件",
    "module.create_winter.storage.desc": "+9 格储存空间",
    "module.create_winter.efficiency.desc": "-20% 冷气消耗",
    "module.create_winter.capacity.desc": "+500 mB 冷气容量",
    "module.create_winter.reinforce.desc": "+2 护甲，+1 韧性",
    "item.create_winter.portable_pump_upgrade": "便携泵升级",
    "item.create_winter.mobility_upgrade": "代步升级",
    "module.create_winter.pump.desc": "装有机械动力“注液器”的机械臂可在自身液体槽储存流体，并在液体槽与流体容器间抽注",
    "module.create_winter.mobility.desc": "移动速度 +50%；机械臂装有机械动力“黏着器”后可攀爬所有墙面与天花板",
    "gui.create_winter.exoskeleton.arm_fluid": "%s: %s / %s mB",
    "gui.create_winter.exoskeleton.empty": "空",
    "tooltip.create_winter.exoskeleton.tier": "%s 根机械臂，%s 个插件槽",
    "tooltip.create_winter.exoskeleton.cold": "冷气: %s/%s mB (-%s mB/s)",
    "tooltip.create_winter.exoskeleton.key": "按 V 打开外骨骼面板",
    "key.categories.create_winter": "机械动力：凛冬",
    "key.create_winter.exoskeleton": "打开外骨骼面板",
    "gui.create_winter.exoskeleton": "凛冬外骨骼",
    "gui.create_winter.exoskeleton.arms": "机械臂 (%s)",
    "gui.create_winter.exoskeleton.modules": "插件 (%s)",
    "gui.create_winter.exoskeleton.storage": "储存 (%s)",
    "hud.create_winter.exo.arm_mine": "机械臂%s: %s → 采集 %s",
    "hud.create_winter.exo.missing_tool": "缺少 %s（机械臂）",
    "item.create_winter.portable_cold_air_tank": "便携冷气罐",
    "item.create_winter.cold_air_gun": "冷气喷枪",
    "item.create_winter.cold_air_hovercraft": "冷气垫滑行器",
    "item.create_winter.ice_bottle": "冰瓶",
    "item.create_winter.jet_upgrade": "喷气升级",
    "item.create_winter.fluid_tank_upgrade": "储罐升级",
    "item.create_winter.auto_charge_upgrade": "自动充能升级",
    "item.create_winter.pickup_upgrade": "掉落物拾取升级",
    "module.create_winter.jet.desc": "腾空时按住跳跃键消耗冷气向上喷射飞行",
    "module.create_winter.fluid_tank.desc": "每根机械臂液体容量 +1000 mB",
    "module.create_winter.auto_charge.desc": "每秒自动从附近冷气充注站抽取至多 100 mB 冷气",
    "module.create_winter.pickup.desc": "机械臂自动拾取附近掉落物并存入储存槽",
    "item.create_winter.cold_air_gun.desc": "右键喷射冷气（%s mB），冻结实体、水与岩浆；可装备在机械臂上",
    "item.create_winter.cold_air_hovercraft.desc": "可骑乘载具，填入冷气后大幅提升移速并可翻越 1 格障碍",
    "item.create_winter.ice_bottle.desc": "与玻璃瓶一样可装水，也可饮用，饮用后销毁",
    "tooltip.create_winter.portable_tank.cold": "冷气: %s/%s mB",
    "tooltip.create_winter.portable_tank.help": "右键流体容器装气，潜行右键给穿戴的外骨骼充气",
    "key.create_winter.switch_arm": "切换选中的机械臂",
    "hud.create_winter.exo.selected": "机械臂%s: %s (%s/%s)",
    "hud.create_winter.exo.switch": " [Q切换]"
})
json.dump(en, open(en_path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
json.dump(zh, open(zh_path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("done")