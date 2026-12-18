import os, json, struct, zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "create_winter")
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "create_winter")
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

T = (0, 0, 0, 0)
D = (26, 78, 122, 255)
B = (42, 112, 166, 255)
M = (72, 162, 214, 255)
L = (138, 214, 246, 255)
I = (204, 241, 255, 255)
W = (238, 251, 255, 255)
P = (255, 170, 210, 255)
p = (255, 218, 238, 255)
G = (255, 224, 146, 255)
O = (246, 156, 96, 255)
R = (224, 104, 96, 255)
S = (168, 146, 126, 255)
s = (112, 94, 82, 255)
V = (136, 204, 160, 255)
v = (88, 160, 132, 255)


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


def add_item(name, px):
    write_png(os.path.join(ITEX, name + ".png"), px)
    write_json(os.path.join(IMOD, name + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:item/" + name}})


px = new()
ellipse(px, 7.5, 8.2, 6.2, 4.6, P)
for x in range(16):
    for y in range(16):
        if px[y][x] == P and px[y][x] != T:
            dx, dy = x - 7.5, y - 8.2
            if dx * dx / 38.0 + dy * dy / 21.0 > 0.66:
                px[y][x] = p
pix(px, 4, 7, W); pix(px, 5, 6, W); pix(px, 8, 10, p)


px = new()
rect(px, 6, 2, 9, 3, L, M)
rect(px, 5, 4, 10, 13, I, M)
fill(px, 6, 6, 9, 10, G)
fill(px, 7, 7, 8, 9, W)
pix(px, 6, 11, L); pix(px, 9, 11, L)
add_item("nectar", px)

px = new()
rect(px, 2, 8, 13, 13, I, M)
fill(px, 3, 7, 12, 9, G)
for x, y in [(4, 8), (6, 7), (8, 8), (10, 7), (11, 9), (7, 9)]:
    pix(px, x, y, p)
pix(px, 4, 9, S); pix(px, 9, 8, S)
add_item("mash", px)

px = new()
ellipse(px, 7.5, 9, 5.4, 4.8, L)
ellipse(px, 7.5, 9, 4.2, 3.6, I)
fill(px, 6, 2, 9, 4, P)
fill(px, 7, 3, 8, 3, p)
ellipse(px, 7.5, 7, 1.6, 1.6, W)
pix(px, 5, 9, P); pix(px, 9, 8, P); pix(px, 8, 11, V)
add_item("sachet", px)

px = new()
rect(px, 5, 4, 10, 14, L, B)
fill(px, 6, 5, 9, 13, M)
fill(px, 6, 7, 9, 8, P)
fill(px, 6, 11, 9, 11, I)
fill(px, 7, 2, 8, 3, O)
pix(px, 8, 1, G)
add_item("firework_tube", px)

px = new()
rect(px, 6, 3, 9, 4, M, B)
rect(px, 5, 5, 10, 13, I, M)
fill(px, 6, 7, 9, 10, O)
fill(px, 7, 6, 8, 6, G)
fill(px, 7, 1, 8, 2, P)
pix(px, 7, 0, O); pix(px, 8, 2, P)
add_item("molotov", px)

for name, chilled in (("vodka_bottle", False), ("chilled_vodka", True)):
    px = new()
    rect(px, 6, 1, 9, 3, L, M)
    rect(px, 5, 4, 10, 14, I, M)
    fill(px, 6, 6, 9, 11, L if not chilled else I)
    fill(px, 6, 8, 9, 9, W)
    pix(px, 6, 6, M); pix(px, 9, 6, M)
    if chilled:
        for x, y in [(3, 5), (12, 6), (4, 12), (11, 11), (13, 3)]:
            pix(px, x, y, W)
            pix(px, x, y + 1, I)
    add_item(name, px)

px = new()
rect(px, 4, 6, 11, 13, I, M)
fill(px, 5, 7, 10, 12, L)
ellipse(px, 7.5, 9.5, 2.0, 3.0, I)
fill(px, 7, 3, 8, 5, M)
pix(px, 7, 2, W); pix(px, 8, 2, W)
pix(px, 5, 11, W); pix(px, 10, 8, W)
add_item("flask_upgrade", px)

px = new()
fill(px, 3, 9, 12, 11, L)
fill(px, 4, 7, 6, 8, M)
fill(px, 5, 5, 8, 6, I)
ellipse(px, 10, 5, 2.2, 2.2, P)
pix(px, 10, 5, G)
fill(px, 11, 11, 13, 13, B)
fill(px, 8, 11, 10, 12, M)
pix(px, 3, 12, B); pix(px, 12, 12, I)
add_item("gardener_part", px)


def block_tex(name, kind):
    px = new()
    for y in range(16):
        for x in range(16):
            n = ((x * 7 + y * 13) % 5) - 2
            if kind == "flowerbed0":
                c = S if (y % 4) else s
                if n > 0: c = (180, 158, 138, 255)
                px[y][x] = c
            elif kind == "flowerbed1":
                c = (64, 132, 172, 255)
                px[y][x] = c
            elif kind == "flowerbed2":
                c = (54, 122, 164, 255)
                px[y][x] = c
            elif kind == "flowerstand":
                c = L if x % 5 else M
                px[y][x] = c if n >= 0 else (156, 224, 248, 255)
            elif kind in ("wreath",):
                c = V if (x + y) % 3 else v
                px[y][x] = c
            elif kind in ("incense", "incense_lit"):
                c = L if x % 4 else M
                px[y][x] = c
            elif kind in ("barrel_side", "vodka_side"):
                c = L if x % 4 else M
                px[y][x] = c if not (y in (2, 3, 12, 13)) else B
            elif kind in ("barrel_top", "vodka_top"):
                c = I if ((x + y) % 5) else L
                px[y][x] = c
            elif kind == "still_side":
                c = M if n >= 0 else L
                px[y][x] = c
                if y in (3, 12): px[y][x] = B
            elif kind == "still_top":
                c = L if (x + y) % 4 else I
                px[y][x] = c
            else:
                px[y][x] = L
    if kind in ("flowerbed0", "flowerbed1", "flowerbed2", "flowerstand", "incense", "incense_lit", "wreath"):
        fill(px, 0, 0, 15, 0, B)
        fill(px, 0, 15, 15, 15, B)
        fill(px, 0, 0, 0, 15, M)
        fill(px, 15, 0, 15, 15, M)
    if kind == "flowerbed0":
        for x, y in [(3, 4), (6, 7), (9, 5), (11, 10), (4, 11), (8, 12)]:
            pix(px, x, y, G)
    if kind == "flowerbed1":
        for x, y in [(3, 8), (7, 7), (11, 9), (5, 12)]:
            fill(px, x, y, x, y + 2, V)
            pix(px, x, y - 1, I)
    if kind == "flowerbed2":
        for x, y in [(3, 6), (6, 9), (9, 5), (12, 8), (4, 11)]:
            fill(px, x, y + 1, x, y + 4, V)
            ellipse(px, x, y, 1.6, 1.6, P if x % 2 else p)
            pix(px, x, y, G)
    if kind == "flowerstand":
        fill(px, 2, 5, 13, 5, B)
        fill(px, 2, 10, 13, 10, B)
        rect(px, 6, 2, 9, 4, I, M)
        fill(px, 7, 1, 8, 2, P)
    if kind == "wreath":
        for x, y in [(3, 3), (8, 2), (12, 4), (4, 9), (10, 11), (6, 13)]:
            ellipse(px, x, y, 1.5, 1.5, P if x % 2 else I)
    if kind == "incense":
        fill(px, 3, 4, 4, 12, S)
        fill(px, 7, 5, 8, 12, s)
        fill(px, 11, 4, 12, 12, S)
        pix(px, 4, 3, B); pix(px, 8, 4, B); pix(px, 12, 3, B)
    if kind == "incense_lit":
        fill(px, 3, 4, 4, 12, S)
        fill(px, 7, 5, 8, 12, s)
        fill(px, 11, 4, 12, 12, S)
        pix(px, 3, 2, O); pix(px, 4, 2, G); pix(px, 8, 3, O); pix(px, 12, 2, O); pix(px, 11, 2, G)
    if kind == "barrel_side":
        fill(px, 0, 2, 15, 3, B)
        fill(px, 0, 12, 15, 13, B)
        fill(px, 7, 4, 7, 11, M)
    if kind == "vodka_side":
        fill(px, 0, 2, 15, 3, B)
        fill(px, 0, 12, 15, 13, B)
        ellipse(px, 7.5, 8, 2.6, 2.6, I)
        ellipse(px, 7.5, 8, 1.2, 1.2, M)
    if kind == "still_side":
        for x in (2, 7, 12):
            for y in (5, 10):
                pix(px, x + 1, y, I)
        fill(px, 4, 14, 11, 14, B)
        ellipse(px, 7.5, 8, 2.0, 2.5, O)
        ellipse(px, 7.5, 8.4, 1.0, 1.3, G)
    if kind == "still_top":
        for x in (3, 8, 12):
            for y in (3, 7, 11):
                pix(px, x, y, B)
        ellipse(px, 7.5, 7.5, 3.2, 3.2, M)
        ellipse(px, 7.5, 7.5, 1.2, 1.2, I)
    if kind in ("barrel_top", "vodka_top"):
        ellipse(px, 7.5, 7.5, 6.0, 6.0, L)
        ellipse(px, 7.5, 7.5, 4.4, 4.4, I)
        for x in range(4, 12):
            pix(px, x, 7, M)
    write_png(os.path.join(BTEX, name + ".png"), px)


block_tex("flower_bed_0", "flowerbed0")
block_tex("flower_bed_1", "flowerbed1")
block_tex("flower_bed_2", "flowerbed2")
block_tex("flower_stand", "flowerstand")
block_tex("wreath", "wreath")
block_tex("incense", "incense")
block_tex("incense_lit", "incense_lit")
block_tex("fermenting_barrel_side", "barrel_side")
block_tex("fermenting_barrel_top", "barrel_top")
block_tex("fermenting_barrel_bottom", "barrel_top")
block_tex("fire_still_side", "still_side")
block_tex("fire_still_top", "still_top")
block_tex("fire_still_bottom", "still_top")
block_tex("vodka_barrel_side", "vodka_side")
block_tex("vodka_barrel_top", "vodka_top")
block_tex("vodka_barrel_bottom", "vodka_top")

px = new()
for x, y, c in [(7, 2, P), (8, 2, p), (6, 5, I), (7, 5, W), (8, 6, P), (4, 7, V), (3, 8, v), (11, 5, V), (12, 6, v), (9, 8, p), (10, 8, P), (7, 9, G), (6, 10, V), (9, 11, V), (5, 11, P), (7, 12, I), (8, 12, M), (7, 13, B), (8, 13, B)]:
    pix(px, x, y, c)
fill(px, 7, 11, 8, 14, M)
write_png(os.path.join(BTEX, "bouquet.png"), px)
add_item("bouquet", px)


def cube_all(model, tex):
    write_json(os.path.join(BMOD, model + ".json"), {"parent": "minecraft:block/cube_all", "textures": {"all": "create_winter:block/" + tex}})


def cube_col(model, side, top, bottom):
    write_json(os.path.join(BMOD, model + ".json"), {"parent": "minecraft:block/cube_bottom_top", "textures": {"side": "create_winter:block/" + side, "top": "create_winter:block/" + top, "bottom": "create_winter:block/" + bottom}})


cube_all("flower_bed_0", "flower_bed_0")
cube_all("flower_bed_1", "flower_bed_1")
cube_all("flower_bed_2", "flower_bed_2")
cube_all("flower_stand", "flower_stand")
cube_all("wreath", "wreath")
cube_all("incense", "incense")
cube_all("incense_lit", "incense_lit")
cube_col("fermenting_barrel", "fermenting_barrel_side", "fermenting_barrel_top", "fermenting_barrel_bottom")
cube_col("fire_still", "fire_still_side", "fire_still_top", "fire_still_bottom")
cube_col("vodka_barrel", "vodka_barrel_side", "vodka_barrel_top", "vodka_barrel_bottom")
write_json(os.path.join(BMOD, "bouquet.json"), {"parent": "minecraft:block/cross", "textures": {"cross": "create_winter:block/bouquet"}})

for name in ("flower_stand", "wreath", "incense", "fermenting_barrel", "fire_still", "vodka_barrel"):
    write_json(os.path.join(IMOD, name + ".json"), {"parent": "create_winter:block/" + name})
write_json(os.path.join(IMOD, "flower_bed.json"), {"parent": "create_winter:block/flower_bed_0"})

write_json(os.path.join(BSTATE, "flower_bed.json"), {"variants": {
    "age=0": {"model": "create_winter:block/flower_bed_0"},
    "age=1": {"model": "create_winter:block/flower_bed_1"},
    "age=2": {"model": "create_winter:block/flower_bed_2"}}})
write_json(os.path.join(BSTATE, "bouquet.json"), {"variants": {
    "facing=east": {"model": "create_winter:block/bouquet", "y": 90},
    "facing=north": {"model": "create_winter:block/bouquet"},
    "facing=south": {"model": "create_winter:block/bouquet", "y": 180},
    "facing=west": {"model": "create_winter:block/bouquet", "y": 270}}})
write_json(os.path.join(BSTATE, "incense.json"), {"variants": {
    "lit=false": {"model": "create_winter:block/incense"},
    "lit=true": {"model": "create_winter:block/incense_lit"}}})
for name in ("flower_stand", "wreath", "fermenting_barrel", "fire_still", "vodka_barrel"):
    write_json(os.path.join(BSTATE, name + ".json"), {"variants": {"": {"model": "create_winter:block/" + name}}})


def loot(name):
    write_json(os.path.join(LOOT, name + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "create_winter:" + name}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]
    })


for name in ("flower_bed", "flower_stand", "bouquet", "wreath", "incense", "fermenting_barrel", "fire_still", "vodka_barrel"):
    loot(name)


def shapeless(name, items, count=1):
    write_json(os.path.join(RECIPE, name + ".json"), {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [{"item": i} for i in items],
        "result": {"item": "create_winter:" + name, "count": count}
    })


def shapeless_tag(name, items, count=1):
    write_json(os.path.join(RECIPE, name + ".json"), {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [({"tag": i[4:]} if i.startswith("tag:") else {"item": i}) for i in items],
        "result": {"item": "create_winter:" + name, "count": count}
    })

shapeless("flower_bed", ["minecraft:oak_planks", "minecraft:oak_planks", "minecraft:dirt", "minecraft:dirt"])
shapeless("flower_stand", ["minecraft:oak_planks", "minecraft:oak_planks", "minecraft:stick", "minecraft:stick"])
shapeless_tag("bouquet", ["tag:create_winter:petals", "tag:create_winter:petals", "tag:create_winter:petals", "minecraft:stick"])
shapeless_tag("wreath", ["tag:create_winter:petals", "tag:create_winter:petals", "tag:create_winter:petals", "tag:create_winter:petals", "minecraft:oak_leaves"])
shapeless_tag("sachet", ["tag:create_winter:petals", "tag:create_winter:petals", "minecraft:string", "minecraft:paper"])
shapeless_tag("incense", ["tag:create_winter:petals", "create_winter:nectar", "minecraft:stick", "minecraft:charcoal"])
shapeless_tag("firework_tube", ["tag:create_winter:petals", "tag:create_winter:petals", "minecraft:paper", "minecraft:paper", "minecraft:gunpowder"])
shapeless_tag("molotov", ["minecraft:glass_bottle", "create_winter:nectar", "tag:create_winter:petals", "minecraft:string"])
shapeless("fermenting_barrel", ["minecraft:barrel", "create:andesite_alloy"])
shapeless("fire_still", ["minecraft:cauldron", "create:fluid_pipe", "create:fluid_pipe", "minecraft:glass"])
shapeless("vodka_barrel", ["minecraft:barrel", "create:brass_sheet"])
shapeless("flask_upgrade", ["create:brass_sheet", "create_winter:frost_crystal", "minecraft:glass_bottle", "create:fluid_pipe"])
shapeless_tag("gardener_part", ["create:brass_sheet", "create:andesite_alloy", "minecraft:shears", "tag:create_winter:petals"])

write_json(os.path.join(FREEZE, "vodka_to_chilled_vodka.json"), {
    "type": "create_winter:freezing",
    "ingredient": {"item": "create_winter:vodka_bottle"},
    "result": {"item": "create_winter:chilled_vodka"}
})

ZH = {
    "block.create_winter.flower_bed": "花圃",
    "block.create_winter.flower_stand": "花架",
    "block.create_winter.bouquet": "花束",
    "block.create_winter.wreath": "花环",
    "block.create_winter.incense": "熏香",
    "block.create_winter.fermenting_barrel": "发酵桶",
    "block.create_winter.fire_still": "明火蒸馏锅",
    "block.create_winter.vodka_barrel": "酒桶",
    
    "item.create_winter.nectar": "花蜜",
    "item.create_winter.mash": "酒醪",
    "item.create_winter.sachet": "香囊",
    "item.create_winter.sachet.desc": "戴在头上时释放香氛粒子",
    "item.create_winter.firework_tube": "花火筒",
    "item.create_winter.firework_tube.desc": "右键点燃发射彩色花火",
    "item.create_winter.molotov": "燃烧瓶",
    "item.create_winter.molotov.desc": "投掷后点燃小范围明火，可用冷气扑灭",
    "item.create_winter.vodka_bottle": "伏特加",
    "item.create_winter.vodka_bottle.desc": "饮用后短时暖身并留下空瓶",
    "item.create_winter.chilled_vodka": "冰镇伏特加",
    "item.create_winter.chilled_vodka.desc": "冰镇后暖身与抗寒效果更持久",
    "item.create_winter.flask_upgrade": "酒壶升级",
    "item.create_winter.gardener_part": "花匠机械臂部件",
    "module.create_winter.flask.desc": "外骨骼可携带伏特加，空手右键空气或潜行右键方块饮用",
    "tooltip.create_winter.vodka.aged": "陈酿等级：%s",
    "tooltip.create_winter.vodka.store": "潜行右键装入外骨骼酒壶",
    "effect.create_winter.warmth": "暖身",
    "effect.create_winter.cold_resist": "抗寒",
}
EN = {
    "block.create_winter.flower_bed": "Flower Bed",
    "block.create_winter.flower_stand": "Flower Stand",
    "block.create_winter.bouquet": "Bouquet",
    "block.create_winter.wreath": "Wreath",
    "block.create_winter.incense": "Incense",
    "block.create_winter.fermenting_barrel": "Fermenting Barrel",
    "block.create_winter.fire_still": "Fire Still",
    "block.create_winter.vodka_barrel": "Vodka Barrel",
    
    "item.create_winter.nectar": "Nectar",
    "item.create_winter.mash": "Mash",
    "item.create_winter.sachet": "Sachet",
    "item.create_winter.sachet.desc": "Releases fragrant particles while worn on the head",
    "item.create_winter.firework_tube": "Firework Tube",
    "item.create_winter.firework_tube.desc": "Right-click to launch colorful fireworks",
    "item.create_winter.molotov": "Molotov",
    "item.create_winter.molotov.desc": "Ignites a small area on impact; extinguishable with cold air",
    "item.create_winter.vodka_bottle": "Vodka",
    "item.create_winter.vodka_bottle.desc": "Warms you briefly and leaves an empty bottle",
    "item.create_winter.chilled_vodka": "Chilled Vodka",
    "item.create_winter.chilled_vodka.desc": "Longer-lasting warmth and cold resistance",
    "item.create_winter.flask_upgrade": "Flask Upgrade",
    "item.create_winter.gardener_part": "Gardener Arm Part",
    "module.create_winter.flask.desc": "Lets the exoskeleton carry vodka; right-click air empty-handed or sneak-right-click a block to drink",
    "tooltip.create_winter.vodka.aged": "Aging: %s",
    "tooltip.create_winter.vodka.store": "Sneak + right-click to fill the exoskeleton flask",
    "effect.create_winter.warmth": "Warmth",
    "effect.create_winter.cold_resist": "Cold Resistance",
}
fx_dir = os.path.join(ASSETS, "textures", "mob_effect")
os.makedirs(fx_dir, exist_ok=True)
for nm, cols in (("warmth", (G, O, W)), ("cold_resist", (L, M, W))):
    px2 = new()
    ellipse(px2, 7.5, 8, 6, 6, cols[0])
    ellipse(px2, 7.5, 8, 4.5, 4.5, cols[1])
    fill(px2, 7, 3, 8, 12, cols[2])
    fill(px2, 3, 7, 12, 8, cols[2])
    write_png(os.path.join(fx_dir, nm + ".png"), px2)
for lang, add in (("zh_cn.json", ZH), ("en_us.json", EN)):
    path = os.path.join(ASSETS, "lang", lang)
    obj = json.load(open(path, encoding="utf-8")) if os.path.exists(path) else {}
    obj.update(add)
    write_json(path, obj)
print("chapter2 assets done")

