import struct, zlib, os, json, math

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", "create_winter")
DATA = os.path.join(RES, "data", "create_winter")
BTEX = os.path.join(ASSETS, "textures", "block")
ITEX = os.path.join(ASSETS, "textures", "item")
BMOD = os.path.join(ASSETS, "models", "block")
IMOD = os.path.join(ASSETS, "models", "item")
BSTATE = os.path.join(ASSETS, "blockstates")
LOOT = os.path.join(DATA, "loot_tables", "blocks")
RECIPE = os.path.join(DATA, "recipes")
FREEZE = os.path.join(RECIPE, "freezing")

for d in (BTEX, ITEX, BMOD, IMOD, BSTATE, LOOT, RECIPE, FREEZE):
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


def write_json(path, obj):
    open(path, "w", encoding="utf-8").write(json.dumps(obj, ensure_ascii=False, indent=2) + "\n")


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


DEEP = (26, 78, 122, 255)
EDGE = (42, 112, 166, 255)
MID = (72, 162, 214, 255)
LIGHT = (138, 214, 246, 255)
ICE = (204, 241, 255, 255)
WHITE = (238, 251, 255, 255)

PAL = {
    ".": (0, 0, 0, 0),
    "D": DEEP,
    "B": EDGE,
    "M": MID,
    "L": LIGHT,
    "I": ICE,
    "W": WHITE,
}


def from_map(text, name):
    rows = [r.strip() for r in text.strip("\n").split("\n")]
    if len(rows) != 16 or any(len(r) != 16 for r in rows):
        raise ValueError(name + " map must be 16x16: " + str([len(r) for r in rows]))
    px = blank()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            put(px, x, y, PAL[ch])
    return px


def frame(px, x0=0, y0=0, x1=16, y1=16):
    for x in range(x0, x1):
        put(px, x, y0, DEEP)
        put(px, x, y1 - 1, DEEP)
        put(px, x, y0 + 1, EDGE)
        put(px, x, y1 - 2, EDGE)
    for y in range(y0, y1):
        put(px, x0, y, DEEP)
        put(px, x1 - 1, y, DEEP)
        put(px, x0 + 1, y, EDGE)
        put(px, x1 - 2, y, EDGE)


def rivets(px):
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        put(px, x, y, WHITE)
        put(px, x + (1 if x < 8 else -1), y, LIGHT)


def turbine_side():
    px = blank(16, 16, EDGE)
    frame(px)
    rect(px, 3, 3, 13, 13, DEEP)
    for y in range(3, 13):
        for x in range(3, 13):
            dx = x - 7.5
            dy = y - 7.5
            r = math.hypot(dx, dy)
            ang = math.atan2(dy, dx)
            if r > 4.9:
                c = EDGE
            elif r > 4.2:
                c = LIGHT
            elif r > 1.3:
                b = math.sin(ang * 4 + r * 1.1)
                c = lerp(EDGE, MID, 0.5 + b * 0.5)
                if b > 0.75:
                    c = ICE
            else:
                c = WHITE if r < 0.8 else LIGHT
            put(px, x, y, c)
    rivets(px)
    return px


def turbine_top():
    px = blank(16, 16, EDGE)
    frame(px)
    for y in range(2, 14):
        for x in range(2, 14):
            dx = x - 7.5
            dy = y - 7.5
            r = math.hypot(dx, dy)
            ang = math.atan2(dy, dx)
            if r > 6.1:
                c = EDGE
            elif r > 5.1:
                c = LIGHT
            elif r > 1.5:
                b = math.sin(ang * 6 + r * 0.7)
                c = lerp(MID, ICE, 0.5 + b * 0.5)
                if b > 0.8:
                    c = WHITE
                if int(r * 2) % 2 == 0 and r > 3.6:
                    c = lerp(c, EDGE, 0.28)
            else:
                c = WHITE if r < 0.8 else LIGHT
            put(px, x, y, c)
    return px


def turbine_bottom():
    px = blank(16, 16, EDGE)
    frame(px)
    rect(px, 3, 3, 13, 13, DEEP)
    for y in range(4, 12, 2):
        for x in range(4, 12):
            put(px, x, y, MID if (x + y) % 3 else LIGHT)
    for x in range(5, 11):
        put(px, x, 12, LIGHT)
    rivets(px)
    return px


def machine_side(accent):
    px = blank(16, 16, EDGE)
    frame(px)
    rect(px, 3, 3, 13, 13, DEEP)
    for y in range(4, 12):
        for x in range(4, 12):
            t = 1.0 - (abs(x - 7.5) + abs(y - 7.5)) / 12.0
            put(px, x, y, lerp(EDGE, accent, t * 0.9))
    for x in range(4, 12):
        put(px, x, 7, LIGHT)
        put(px, x, 8, MID)
    rivets(px)
    return px


def snow_front():
    px = blank(16, 16, EDGE)
    frame(px)
    rect(px, 3, 2, 13, 5, DEEP)
    rect(px, 4, 3, 12, 4, ICE)
    rect(px, 3, 6, 13, 14, DEEP)
    for y in range(7, 13):
        for x in range(4, 12):
            put(px, x, y, lerp(EDGE, MID, (y - 7) / 6.0))
    for x, y in ((7, 8), (8, 8), (6, 9), (9, 9), (5, 10), (10, 10), (7, 10), (8, 10), (7, 11), (8, 11)):
        put(px, x, y, WHITE if (x + y) % 2 else ICE)
    rivets(px)
    return px


def snow_top():
    px = blank(16, 16, EDGE)
    frame(px)
    for y in range(2, 14):
        for x in range(2, 14):
            c = lerp(ICE, WHITE, (x * 3 + y * 5) % 7 / 7.0)
            put(px, x, y, c)
    for x, y in ((4, 4), (9, 3), (11, 7), (6, 9), (3, 11), (10, 11)):
        put(px, x, y, LIGHT)
        put(px, x + 1, y, WHITE)
    return px


def ice_front():
    px = blank(16, 16, EDGE)
    frame(px)
    rect(px, 3, 3, 13, 13, DEEP)
    for by in range(4, 12, 4):
        for bx in range(4, 12, 4):
            rect(px, bx, by, bx + 3, by + 3, LIGHT)
            put(px, bx, by, WHITE)
            put(px, bx + 2, by + 2, MID)
    for x in range(4, 12):
        put(px, x, 12, MID)
    rivets(px)
    return px


def ice_top():
    px = blank(16, 16, MID)
    frame(px)
    for y in range(2, 14):
        for x in range(2, 14):
            t = ((x * 2 + y * 3) % 11) / 11.0
            put(px, x, y, lerp(MID, ICE, t))
    for i in range(3, 12, 3):
        put(px, i, 4, WHITE)
        put(px, i + 2, 9, LIGHT)
        put(px, 11, i, LIGHT)
    return px


def grower():
    px = blank(16, 16, EDGE)
    frame(px)
    rect(px, 3, 3, 13, 13, DEEP)
    for y in range(4, 12):
        for x in range(4, 12):
            put(px, x, y, lerp(DEEP, EDGE, 0.6 + 0.4 * math.sin(x * 0.7 + y * 0.4)))
    for x, y in ((7, 5), (8, 5), (7, 6), (8, 6), (6, 8), (9, 8), (7, 9), (8, 9), (5, 10), (10, 10)):
        put(px, x, y, LIGHT if (x + y) % 2 else ICE)
    put(px, 7, 4, WHITE)
    put(px, 8, 7, WHITE)
    rivets(px)
    return px


def lamp(on):
    px = blank(16, 16, EDGE)
    frame(px)
    for y in range(2, 14):
        for x in range(2, 14):
            dx = abs(x - 7.5)
            dy = abs(y - 7.5)
            d = dx + dy
            if d > 8.5:
                c = EDGE
            elif d > 6.5:
                c = MID
            elif d > 3.5:
                c = LIGHT if on else MID
            else:
                c = WHITE if on else LIGHT
            put(px, x, y, c)
    for i in (3, 12):
        put(px, i, 7, ICE)
        put(px, i, 8, ICE)
        put(px, 7, i, ICE)
        put(px, 8, i, ICE)
    put(px, 7, 7, WHITE)
    put(px, 8, 8, WHITE)
    return px


def bricks(frost):
    px = blank(16, 16, DEEP)
    for y in range(16):
        row = y // 4
        off = 0 if row % 2 == 0 else 4
        for x in range(16):
            bx = (x + off) % 8
            by = y % 4
            if by == 0 or bx == 0:
                c = DEEP
            elif by == 1:
                c = LIGHT if not frost else ICE
            elif by == 3:
                c = EDGE if not frost else MID
            else:
                c = MID if not frost else lerp(MID, LIGHT, 0.4)
                if frost and (x * 5 + y * 3) % 11 == 0:
                    c = WHITE
            put(px, x, y, c)
    return px


ITEM_MAPS = {}
ITEM_MAPS["frost_crystal"] = """
................
.......DD.......
......DLLD......
.....DLIIDD.....
....DLIWLLDD....
...DLIWILMLBD...
...DILWLMLMBD...
...DILMLLMBDD...
....DILMMBDD....
.....DILMBD.....
....DILMBDD.....
...DILMMBBDD....
...DILMMBBD.....
....DDDDDD......
................
................
"""
ITEM_MAPS["frost_turbine_blade"] = """
.......DD.......
......DLMD......
.....DLIWMD.....
....DLIWLLMD....
...DLIWLLMMBD...
...DLWLLMMBDD...
..DLIWLLMMBD....
..DLWLLMMBBD....
...DLLMMBBDD....
...DMMMBBDD.....
....DMBBDD......
.....DDDD.......
......DBD.......
......DBD.......
.....DDDDD......
................
"""
ITEM_MAPS["frost_grenade"] = """
................
.......DDD......
......DLLD......
.....DDDDDD.....
....DLIWLLMD....
...DLIWLLMMBD...
..DLIWLLMMMBBD..
..DLWLLMMMBBBD..
..DLMMLLMMBBBD..
..DLMMLMMMBBBD..
...DLMMMMBBBD...
...DMMMBBBBBD...
....DMMBBBDD....
.....DDDDDD.....
................
................
"""
ITEM_MAPS["ice_pickaxe"] = """
................
....DDDDDDDDD...
...DLIWLLMMBD...
..DLWLLMMBBDD...
...DDDDMMBBD....
......DWBD......
.....DWBD.......
....DWBD........
....DWBD........
...DWBD.........
...DWBD.........
..DWBD..........
..DWBD..........
.DWBD...........
.DDD............
................
"""
ITEM_MAPS["frost_coating"] = """
................
......DDDD......
.....DLWID......
.....DLLBD......
......DMD.......
.....DDDDD......
....DLIWLLD.....
...DLIWILMLD....
...DILWLMLBD....
...DILMLLMBD....
...DILMMLBD.....
...DIMLMBBD.....
....DIMBBD......
.....DDDD.......
................
................
"""
ITEM_MAPS["insulation_module"] = """
................
..DDDDDDDDDDDD..
..DIILLLLLLMMD..
..DILDDDDDDLMD..
..DLDIIIIIILBD..
..DLDILLLLIMBD..
..DLDILLILMMBD..
..DLDILLILMMBD..
..DLDILLLLIMBD..
..DLDIIIIIIMBD..
..DILDDDDDDMBD..
..DIMLLLLMMBBD..
..DDDDDDDDDDDD..
................
................
................
"""

for name, txt in ITEM_MAPS.items():
    write_png(os.path.join(ITEX, name + ".png"), from_map(txt, name))

write_png(os.path.join(BTEX, "cold_air_turbine_side.png"), turbine_side())
write_png(os.path.join(BTEX, "cold_air_turbine_top.png"), turbine_top())
write_png(os.path.join(BTEX, "cold_air_turbine_bottom.png"), turbine_bottom())
write_png(os.path.join(BTEX, "snow_maker_front.png"), snow_front())
write_png(os.path.join(BTEX, "snow_maker_side.png"), machine_side(ICE))
write_png(os.path.join(BTEX, "snow_maker_top.png"), snow_top())
write_png(os.path.join(BTEX, "ice_placer_front.png"), ice_front())
write_png(os.path.join(BTEX, "ice_placer_side.png"), machine_side(LIGHT))
write_png(os.path.join(BTEX, "ice_placer_top.png"), ice_top())
write_png(os.path.join(BTEX, "frost_crystal_grower.png"), grower())
write_png(os.path.join(BTEX, "frost_lamp_off.png"), lamp(False))
write_png(os.path.join(BTEX, "frost_lamp_on.png"), lamp(True))
write_png(os.path.join(BTEX, "ice_bricks.png"), bricks(False))
write_png(os.path.join(BTEX, "frost_bricks.png"), bricks(True))


def cube_all(name, texture):
    write_json(os.path.join(BMOD, name + ".json"), {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": "create_winter:block/" + texture}
    })


def item_generated(name, texture=None):
    write_json(os.path.join(IMOD, name + ".json"), {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "create_winter:item/" + (texture or name)}
    })


def block_item(name, parent=None):
    write_json(os.path.join(IMOD, name + ".json"), {"parent": "create_winter:block/" + (parent or name)})


write_json(os.path.join(BMOD, "cold_air_turbine.json"), {
    "parent": "minecraft:block/cube",
    "textures": {
        "particle": "create_winter:block/cold_air_turbine_side",
        "down": "create_winter:block/cold_air_turbine_bottom",
        "up": "create_winter:block/cold_air_turbine_top",
        "north": "create_winter:block/cold_air_turbine_side",
        "south": "create_winter:block/cold_air_turbine_side",
        "west": "create_winter:block/cold_air_turbine_side",
        "east": "create_winter:block/cold_air_turbine_side"
    }
})

write_json(os.path.join(BMOD, "snow_maker.json"), {
    "parent": "minecraft:block/orientable",
    "textures": {
        "top": "create_winter:block/snow_maker_top",
        "front": "create_winter:block/snow_maker_front",
        "side": "create_winter:block/snow_maker_side"
    }
})

write_json(os.path.join(BMOD, "ice_placer.json"), {
    "parent": "minecraft:block/orientable",
    "textures": {
        "top": "create_winter:block/ice_placer_top",
        "front": "create_winter:block/ice_placer_front",
        "side": "create_winter:block/ice_placer_side"
    }
})

cube_all("frost_crystal_grower", "frost_crystal_grower")
cube_all("frost_lamp", "frost_lamp_off")
cube_all("frost_lamp_on", "frost_lamp_on")
cube_all("ice_bricks", "ice_bricks")
cube_all("frost_bricks", "frost_bricks")

block_item("cold_air_turbine")
block_item("snow_maker")
block_item("ice_placer")
block_item("frost_crystal_grower")
block_item("frost_lamp")
block_item("ice_bricks")
block_item("frost_bricks")
for n in ("frost_crystal", "frost_grenade", "frost_coating", "insulation_module"):
    item_generated(n)
item_generated("frost_turbine_blade")
item_generated("tempered_turbine_blade", "frost_turbine_blade")
item_generated("cryo_turbine_blade", "frost_turbine_blade")
write_json(os.path.join(IMOD, "ice_pickaxe.json"), {
    "parent": "minecraft:item/handheld",
    "textures": {"layer0": "create_winter:item/ice_pickaxe"}
})

write_json(os.path.join(BSTATE, "cold_air_turbine.json"), {
    "variants": {
        "facing=down": {"model": "create_winter:block/cold_air_turbine", "x": 180},
        "facing=east": {"model": "create_winter:block/cold_air_turbine", "x": 90, "y": 90},
        "facing=north": {"model": "create_winter:block/cold_air_turbine", "x": 90},
        "facing=south": {"model": "create_winter:block/cold_air_turbine", "x": 90, "y": 180},
        "facing=up": {"model": "create_winter:block/cold_air_turbine"},
        "facing=west": {"model": "create_winter:block/cold_air_turbine", "x": 90, "y": 270}
    }
})

for name in ("snow_maker", "ice_placer"):
    write_json(os.path.join(BSTATE, name + ".json"), {
        "variants": {
            "facing=north": {"model": "create_winter:block/" + name},
            "facing=east": {"model": "create_winter:block/" + name, "y": 90},
            "facing=south": {"model": "create_winter:block/" + name, "y": 180},
            "facing=west": {"model": "create_winter:block/" + name, "y": 270}
        }
    })

write_json(os.path.join(BSTATE, "frost_crystal_grower.json"), {
    "variants": {"": {"model": "create_winter:block/frost_crystal_grower"}}
})
write_json(os.path.join(BSTATE, "frost_lamp.json"), {
    "variants": {
        "lit=false": {"model": "create_winter:block/frost_lamp"},
        "lit=true": {"model": "create_winter:block/frost_lamp_on"}
    }
})
for name in ("ice_bricks", "frost_bricks"):
    write_json(os.path.join(BSTATE, name + ".json"), {
        "variants": {"": {"model": "create_winter:block/" + name}}
    })

for name in ("cold_air_turbine", "snow_maker", "ice_placer", "frost_crystal_grower", "frost_lamp", "ice_bricks", "frost_bricks"):
    write_json(os.path.join(LOOT, name + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": "create_winter:" + name}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]
        }]
    })


def freezing(name, item, result, count=1):
    write_json(os.path.join(FREEZE, name + ".json"), {
        "type": "create_winter:freezing",
        "ingredient": {"item": item},
        "result": {"item": result, "count": count}
    })


freezing("ice_to_ice_bricks", "minecraft:ice", "create_winter:ice_bricks")
freezing("packed_ice_to_frost_bricks", "minecraft:packed_ice", "create_winter:frost_bricks")


def shaped(name, pattern, key, result, count=1):
    write_json(os.path.join(RECIPE, name + ".json"), {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": {k: {"item": v} for k, v in key.items()},
        "result": {"item": result, "count": count}
    })


def shapeless(name, items, result, count=1):
    write_json(os.path.join(RECIPE, name + ".json"), {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [{"item": v} for v in items],
        "result": {"item": result, "count": count}
    })


shaped("cold_air_turbine", ["AFA", " S ", "ABA"], {
    "A": "create:andesite_alloy",
    "F": "create_winter:frost_crystal",
    "S": "create:shaft",
    "B": "create:fluid_pipe"
}, "create_winter:cold_air_turbine")

shaped("snow_maker", [" I ", "IFI", " I "], {
    "I": "minecraft:iron_ingot",
    "F": "create_winter:frost_crystal"
}, "create_winter:snow_maker")

shaped("ice_placer", ["III", "IFI", " I "], {
    "I": "minecraft:iron_ingot",
    "F": "create_winter:frost_crystal"
}, "create_winter:ice_placer")

shaped("frost_crystal_grower", ["IGI", "GFG", "IGI"], {
    "I": "minecraft:iron_ingot",
    "G": "minecraft:glass",
    "F": "create_winter:frost_crystal"
}, "create_winter:frost_crystal_grower")

shaped("frost_lamp", [" G ", "GFG", " G "], {
    "G": "minecraft:glass",
    "F": "create_winter:frost_crystal"
}, "create_winter:frost_lamp", 2)

shaped("frost_turbine_blade", [" F ", "FIF", " F "], {
    "F": "create_winter:frost_crystal",
    "I": "minecraft:iron_ingot"
}, "create_winter:frost_turbine_blade")

shaped("tempered_turbine_blade", [" F ", "FIF", " F "], {
    "F": "create_winter:frost_crystal",
    "I": "create:brass_ingot"
}, "create_winter:tempered_turbine_blade")

shaped("cryo_turbine_blade", [" F ", "FIF", " F "], {
    "F": "create_winter:frost_crystal",
    "I": "create:sturdy_sheet"
}, "create_winter:cryo_turbine_blade")

shapeless("frost_grenade", [
    "create_winter:frost_crystal",
    "minecraft:snowball",
    "create_winter:cold_air_bucket"
], "create_winter:frost_grenade", 2)

shaped("ice_pickaxe", ["FFF", " S ", " S "], {
    "F": "create_winter:frost_crystal",
    "S": "minecraft:stick"
}, "create_winter:ice_pickaxe")

shapeless("frost_coating", [
    "create_winter:frost_crystal",
    "minecraft:snowball"
], "create_winter:frost_coating", 2)

shaped("insulation_module", [" L ", "LFL", " W "], {
    "L": "minecraft:leather",
    "F": "create_winter:frost_crystal",
    "W": "minecraft:white_wool"
}, "create_winter:insulation_module")


def update_lang(name, entries):
    path = os.path.join(ASSETS, "lang", name)
    data = json.load(open(path, encoding="utf-8"))
    data.update(entries)
    write_json(path, data)


update_lang("zh_cn.json", {
    "block.create_winter.cold_air_turbine": "冷气涡轮",
    "block.create_winter.snow_maker": "造雪机",
    "block.create_winter.ice_placer": "冰面铺设机",
    "block.create_winter.frost_crystal_grower": "霜晶生长器",
    "block.create_winter.frost_lamp": "冰霜灯",
    "block.create_winter.ice_bricks": "冰砖块",
    "block.create_winter.frost_bricks": "霜冻砖块",
    "item.create_winter.frost_crystal": "霜晶",
    "item.create_winter.frost_turbine_blade": "霜冻涡轮叶片",
    "item.create_winter.tempered_turbine_blade": "冷淬涡轮叶片",
    "item.create_winter.cryo_turbine_blade": "极寒涡轮叶片",
    "item.create_winter.frost_grenade": "霜冻手雷",
    "item.create_winter.ice_pickaxe": "冰镐",
    "item.create_winter.frost_coating": "霜冻涂层",
    "item.create_winter.insulation_module": "防寒内衬",
    "module.create_winter.insulation.desc": "外骨骼冷气消耗 -15%，免疫所有冰冻类型伤害",
    "tooltip.create_winter.cold_air_gun.tank": "冷气: %s/%s mB",
    "item.create_winter.cold_air_gun.desc": "右键喷射冷气（%s mB），冻结实体、水与岩浆，扑灭火焰并给方块上霜；可在充注站或冷气制造机补气，也可装备给机械臂",
    "item.create_winter.frost_grenade.desc": "投掷后释放冷气云，冻结水面、扑灭火焰并减速范围内的生物",
    "item.create_winter.ice_pickaxe.desc": "更快挖掘冰、浮冰、蓝冰与雪块；右键对准冰面可持续攀附，抬头向上爬",
    "item.create_winter.frost_coating.desc": "将冰镐与霜冻涂层放在主副手右键，涂抹后强化冰镐",
    "tooltip.create_winter.ice_pickaxe.coated": "已涂抹霜冻涂层：挖掘更快、攀附更稳",
    "tooltip.create_winter.ice_pickaxe.coat_hint": "副手拿霜冻涂层右键涂抹",
    "tooltip.create_winter.turbine_blade.tier": "%s 级涡轮叶片",
    "tooltip.create_winter.turbine_blade.desc": "右键装入冷气涡轮，决定涡轮等级、转速与效率",
    "create_winter.goggles.turbine_use": "    冷气消耗: %s mB/s",
    "create_winter.goggles.turbine_output": "    当前输出: %s SU (%s RPM)",
    "create_winter.goggles.turbine_heat": "    热源状态: %s",
    "create_winter.goggles.turbine_env": "    环境效率: %s%%",
    "create_winter.goggles.turbine_blade": "    涡轮叶片: %s 级",
    "create_winter.turbine.heat.0": "无热源",
    "create_winter.turbine.heat.1": "温暖",
    "create_winter.turbine.heat.2": "炽热",
    "create_winter.goggles.water": "    水: %s / %s mB",
    "create_winter.goggles.snow_charge": "    雪储备: %s",
    "create_winter.goggles.snow_maker_width": "    宽度: %s (%s)",
    "create_winter.goggles.ice_placer_width": "    宽度: %s",
    "message.create_winter.snow_maker": "造雪机宽度: %s，模式: %s",
    "message.create_winter.snow_maker.powder": "细雪",
    "message.create_winter.snow_maker.layer": "雪层",
    "message.create_winter.ice_placer": "冰面铺设机宽度: %s"
})

update_lang("en_us.json", {
    "block.create_winter.cold_air_turbine": "Cold Air Turbine",
    "block.create_winter.snow_maker": "Snow Maker",
    "block.create_winter.ice_placer": "Ice Paver",
    "block.create_winter.frost_crystal_grower": "Frost Crystal Grower",
    "block.create_winter.frost_lamp": "Frost Lamp",
    "block.create_winter.ice_bricks": "Ice Bricks",
    "block.create_winter.frost_bricks": "Frost Bricks",
    "item.create_winter.frost_crystal": "Frost Crystal",
    "item.create_winter.frost_turbine_blade": "Frost Turbine Blade",
    "item.create_winter.tempered_turbine_blade": "Tempered Turbine Blade",
    "item.create_winter.cryo_turbine_blade": "Cryo Turbine Blade",
    "item.create_winter.frost_grenade": "Frost Grenade",
    "item.create_winter.ice_pickaxe": "Ice Pickaxe",
    "item.create_winter.frost_coating": "Frost Coating",
    "item.create_winter.insulation_module": "Insulation Module",
    "module.create_winter.insulation.desc": "-15% exoskeleton cold air use, immune to all freezing damage",
    "tooltip.create_winter.cold_air_gun.tank": "Cold Air: %s/%s mB",
    "item.create_winter.cold_air_gun.desc": "Sprays cold air (%s mB) to freeze entities, water and lava, put out fire and frost blocks; refill at a Refill Station or Cold Air Maker. Can be equipped in an arm slot",
    "item.create_winter.frost_grenade.desc": "Throw to release a cold cloud that freezes water, puts out fire and slows entities",
    "item.create_winter.ice_pickaxe.desc": "Mines ice, packed ice, blue ice and snow faster; right-click ice to cling and climb while looking up",
    "item.create_winter.frost_coating.desc": "Right-click while holding an Ice Pickaxe with Frost Coating in the off hand to reinforce it",
    "tooltip.create_winter.ice_pickaxe.coated": "Frost Coated: faster mining and steadier climbing",
    "tooltip.create_winter.ice_pickaxe.coat_hint": "Hold Frost Coating in the off hand and right-click",
    "tooltip.create_winter.turbine_blade.tier": "Tier %s turbine blade",
    "tooltip.create_winter.turbine_blade.desc": "Right-click a Cold Air Turbine to install; sets tier, speed and efficiency",
    "create_winter.goggles.turbine_use": "    Cold Air Use: %s mB/s",
    "create_winter.goggles.turbine_output": "    Output: %s SU (%s RPM)",
    "create_winter.goggles.turbine_heat": "    Heat Source: %s",
    "create_winter.goggles.turbine_env": "    Environment Efficiency: %s%%",
    "create_winter.goggles.turbine_blade": "    Blade Tier: %s",
    "create_winter.turbine.heat.0": "None",
    "create_winter.turbine.heat.1": "Warm",
    "create_winter.turbine.heat.2": "Blazing",
    "create_winter.goggles.water": "    Water: %s / %s mB",
    "create_winter.goggles.snow_charge": "    Snow Charge: %s",
    "create_winter.goggles.snow_maker_width": "    Width: %s (%s)",
    "create_winter.goggles.ice_placer_width": "    Width: %s",
    "message.create_winter.snow_maker": "Snow Maker width: %s, mode: %s",
    "message.create_winter.snow_maker.powder": "Powder Snow",
    "message.create_winter.snow_maker.layer": "Snow Layer",
    "message.create_winter.ice_placer": "Ice Paver width: %s"
})

print("generated winter industry assets")