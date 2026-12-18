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
TAGS = os.path.join(DATA, "tags", "items")
for d in (BTEX, ITEX, BMOD, IMOD, BSTATE, LOOT, RECIPE, TAGS):
    os.makedirs(d, exist_ok=True)

T = (0, 0, 0, 0)
D = (26, 78, 122, 255)
B = (42, 112, 166, 255)
M = (72, 162, 214, 255)
L = (138, 214, 246, 255)
I = (204, 241, 255, 255)
W = (238, 251, 255, 255)
S = (168, 146, 126, 255)
s = (112, 94, 82, 255)
G = (255, 224, 146, 255)

NAMES = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"]
RGB = [0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52, 0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21]
DYES = ["white_dye", "orange_dye", "magenta_dye", "light_blue_dye", "yellow_dye", "lime_dye", "pink_dye", "gray_dye", "light_gray_dye", "cyan_dye", "purple_dye", "blue_dye", "brown_dye", "green_dye", "red_dye", "black_dye"]


def rgb(c):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255, 255)


def shade(c, f):
    r, g, b, a = rgb(c)
    return (max(0, min(255, int(r * f))), max(0, min(255, int(g * f))), max(0, min(255, int(b * f))), 255)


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


def pix(px, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        px[y][x] = c


def fill(px, x0, y0, x1, y1, c):
    for y in range(max(0, y0), min(16, y1 + 1)):
        for x in range(max(0, x0), min(16, x1 + 1)):
            px[y][x] = c


def petal_shape(px, base):
    for x, y in [(5, 4), (6, 4), (9, 3), (10, 4), (4, 6), (7, 5), (8, 5), (11, 6), (5, 7), (9, 7), (6, 8), (10, 8), (7, 9), (8, 9), (7, 6), (8, 6), (6, 6), (9, 5)]:
        pix(px, x, y, base)
    pix(px, 7, 6, shade(0xFFFFFF, 1.0))
    pix(px, 8, 6, shade(0xFFFFFF, 0.92))
    fill(px, 7, 10, 8, 13, S)
    pix(px, 7, 10, s)


for i, n in enumerate(NAMES):
    px = new()
    petal_shape(px, rgb(RGB[i]))
    write_png(os.path.join(ITEX, "petal_" + n + ".png"), px)
    write_json(os.path.join(IMOD, "petal_" + n + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:item/petal_" + n}})
    bx = new()
    base = rgb(RGB[i])
    for y in range(16):
        for x in range(16):
            v = ((x * 5 + y * 11) % 7) / 7.0
            bx[y][x] = shade(RGB[i], 0.72 + v * 0.42)
    for x, y in [(2, 2), (7, 3), (12, 5), (4, 9), (9, 11), (13, 12), (6, 13)]:
        fill(bx, x, y, x + 1, y + 1, shade(0xFFFFFF, 0.94))
        pix(bx, x, y, base)
    write_png(os.path.join(BTEX, "petal_block_" + n + ".png"), bx)
    write_json(os.path.join(BMOD, "petal_block_" + n + ".json"), {"parent": "minecraft:block/cube_all", "textures": {"all": "create_winter:block/petal_block_" + n}})
    write_json(os.path.join(IMOD, "petal_block_" + n + ".json"), {"parent": "create_winter:block/petal_block_" + n})
    write_json(os.path.join(BSTATE, "petal_block_" + n + ".json"), {"variants": {"": {"model": "create_winter:block/petal_block_" + n}}})
    write_json(os.path.join(LOOT, "petal_block_" + n + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "create_winter:petal_block_" + n}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]
    })
    write_json(os.path.join(RECIPE, "petal_" + n + "_to_dye.json"), {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [{"item": "create_winter:petal_" + n}],
        "result": {"item": "minecraft:" + DYES[i], "count": 1}
    })
    write_json(os.path.join(RECIPE, "petal_block_" + n + ".json"), {
        "type": "minecraft:crafting_shaped",
        "pattern": ["AAA", "AAA", "AAA"],
        "key": {"A": {"item": "create_winter:petal_" + n}},
        "result": {"item": "create_winter:petal_block_" + n, "count": 1}
    })
    write_json(os.path.join(RECIPE, "petal_block_" + n + "_uncraft.json"), {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [{"item": "create_winter:petal_block_" + n}],
        "result": {"item": "create_winter:petal_" + n, "count": 9}
    })

write_json(os.path.join(TAGS, "petals.json"), {
    "replace": False,
    "values": ["create_winter:petal_" + n for n in NAMES]
})

write_json(os.path.join(IMOD, "bouquet.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:block/bouquet"}})
px = new()
for x, y in [(7, 1), (8, 1), (6, 2), (9, 2), (5, 3), (10, 3), (4, 4), (11, 4), (4, 5), (11, 5), (5, 6), (10, 6), (6, 7), (9, 7), (7, 8), (8, 8), (7, 9), (8, 9), (6, 10), (9, 10), (5, 11), (10, 11), (5, 12), (10, 12), (6, 13), (9, 13), (7, 14), (8, 14), (7, 15), (8, 15)]:
    pix(px, x, y, W)
for x, y in [(6, 3), (9, 3), (5, 4), (10, 4), (6, 6), (9, 6), (6, 11), (9, 11), (6, 12), (9, 12)]:
    pix(px, x, y, I)
write_png(os.path.join(BTEX, "bouquet.png"), px)
write_json(os.path.join(BMOD, "bouquet.json"), {
    "ambientocclusion": False,
    "textures": {"particle": "create_winter:block/bouquet", "cross": "create_winter:block/bouquet"},
    "elements": [{
        "from": [0.8, 0, 8], "to": [15.2, 16, 8], "shade": False,
        "faces": {
            "north": {"uv": [0, 0, 16, 16], "texture": "#cross", "tintindex": 0},
            "south": {"uv": [0, 0, 16, 16], "texture": "#cross", "tintindex": 0}
        }
    }]
})

px = new()
fill(px, 4, 5, 11, 13, M)
fill(px, 5, 6, 10, 12, L)
fill(px, 5, 8, 10, 9, I)
fill(px, 6, 2, 9, 4, D)
fill(px, 7, 1, 8, 1, B)
pix(px, 6, 10, W)
pix(px, 9, 11, W)
write_png(os.path.join(ITEX, "premium_vodka.png"), px)
write_json(os.path.join(IMOD, "premium_vodka.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:item/premium_vodka"}})

px = new()
fill(px, 2, 5, 13, 13, L)
fill(px, 3, 6, 12, 12, I)
fill(px, 2, 5, 13, 5, B)
fill(px, 2, 13, 13, 13, B)
fill(px, 5, 7, 10, 10, M)
for x, y in [(4, 8), (11, 9), (7, 11), (9, 6)]:
    pix(px, x, y, W)
fill(px, 7, 2, 8, 4, D)
pix(px, 7, 1, M)
write_png(os.path.join(ITEX, "cold_chain_box.png"), px)
write_json(os.path.join(IMOD, "cold_chain_box.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "create_winter:item/cold_chain_box"}})

write_json(os.path.join(BSTATE, "bouquet.json"), {"variants": {
    "facing=north": {"model": "create_winter:block/bouquet"},
    "facing=east": {"model": "create_winter:block/bouquet", "y": 90},
    "facing=south": {"model": "create_winter:block/bouquet", "y": 180},
    "facing=west": {"model": "create_winter:block/bouquet", "y": 270}}})

OLD = ["bouquet", "wreath", "sachet", "incense", "firework_tube", "molotov", "gardener_part"]
for name in OLD:
    path = os.path.join(RECIPE, name + ".json")
    if not os.path.exists(path):
        continue
    obj = json.load(open(path, encoding="utf-8"))
    got = False
    for ing in obj.get("ingredients", []):
        if ing.get("item") == "create_winter:petal":
            ing.pop("item")
            ing["tag"] = "create_winter:petals"
            got = True
    if got:
        write_json(path, obj)

write_json(os.path.join(RECIPE, "petal_block_white_alt.json"), {
    "type": "minecraft:crafting_shapeless",
    "ingredients": [{"tag": "create_winter:petals"}, {"tag": "create_winter:petals"}, {"tag": "create_winter:petals"}, {"tag": "create_winter:petals"}],
    "result": {"item": "create_winter:petal_block_white", "count": 1}
})

write_json(os.path.join(RECIPE, "cold_chain_box.json"), {
    "type": "minecraft:crafting_shapeless",
    "ingredients": [
        {"item": "create_winter:frost_crystal"},
        {"item": "minecraft:chest"},
        {"item": "create:copper_sheet"},
        {"item": "create:fluid_pipe"}
    ],
    "result": {"item": "create_winter:cold_chain_box", "count": 1}
})

write_json(os.path.join(RECIPE, "premium_vodka.json"), {
    "type": "minecraft:crafting_shapeless",
    "ingredients": [
        {"item": "create_winter:chilled_vodka"},
        {"item": "create_winter:frost_crystal"}
    ],
    "result": {"item": "create_winter:premium_vodka", "count": 1}
})

ZH = {}
EN = {}
for i, n in enumerate(NAMES):
    ZH["item.create_winter.petal_" + n] = "花瓣（" + n + "）"
    EN["item.create_winter.petal_" + n] = "Petal (" + n + ")"
    ZH["block.create_winter.petal_block_" + n] = "花瓣块（" + n + "）"
    EN["block.create_winter.petal_block_" + n] = "Petal Block (" + n + ")"

ZH.update({
    "item.create_winter.premium_vodka": "极品冰镇伏特加",
    "item.create_winter.premium_vodka.desc": "陈酿三级冰镇而成，暖身抗寒极持久",
    "item.create_winter.cold_chain_box": "冷链箱",
    "item.create_winter.cold_chain_box.desc": "副手放入伏特加或花束，右键消耗冷气冰镇或封存",
    "tooltip.create_winter.cold_air": "冷气: %s/%s mB",
    "tooltip.create_winter.vodka.flavor.flower": "风味：花香",
    "tooltip.create_winter.vodka.flavor.berry": "风味：浆果",
    "tooltip.create_winter.vodka.flavor.apple": "风味：苹果",
    "create_winter.goggles.heat_on": "    热源: 有效",
    "create_winter.goggles.heat_off": "    热源: 无",
    "create_winter.goggles.heat_speed": "    蒸馏耗时: %s tick",
    "create_winter.goggles.input": "    输入酒醪: %s",
    "create_winter.goggles.output": "    输出伏特加: %s",
    "create_winter.goggles.bottles": "    酒桶存酒: %s / %s",
    "create_winter.goggles.aging": "    陈酿进度: %s%%",
    "create_winter.goggles.grade": "    最高品级: %s",
    "create_winter.goggles.petals": "    花瓣: %s / %s",
    "create_winter.goggles.bouquet": "    花束: %s",
    "create_winter.goggles.preserved": "    状态: 已封存",
    "create_winter.goggles.rot": "    凋萎进度: %s%%",
    "effect.create_winter.drunk": "醉步",
    "effect.create_winter.fragrance": "香氛",
})
EN.update({
    "item.create_winter.premium_vodka": "Premium Chilled Vodka",
    "item.create_winter.premium_vodka.desc": "Aged three levels then chilled; long-lasting warmth",
    "item.create_winter.cold_chain_box": "Cold Chain Box",
    "item.create_winter.cold_chain_box.desc": "Put vodka or a bouquet in the offhand, then right-click to chill or preserve",
    "tooltip.create_winter.cold_air": "Cold Air: %s/%s mB",
    "tooltip.create_winter.vodka.flavor.flower": "Flavor: Floral",
    "tooltip.create_winter.vodka.flavor.berry": "Flavor: Berry",
    "tooltip.create_winter.vodka.flavor.apple": "Flavor: Apple",
    "create_winter.goggles.heat_on": "    Heat: active",
    "create_winter.goggles.heat_off": "    Heat: none",
    "create_winter.goggles.heat_speed": "    Still time: %s ticks",
    "create_winter.goggles.input": "    Mash in: %s",
    "create_winter.goggles.output": "    Vodka out: %s",
    "create_winter.goggles.bottles": "    Bottles: %s / %s",
    "create_winter.goggles.aging": "    Aging: %s%%",
    "create_winter.goggles.grade": "    Best grade: %s",
    "create_winter.goggles.petals": "    Petals: %s / %s",
    "create_winter.goggles.bouquet": "    Bouquet: %s",
    "create_winter.goggles.preserved": "    State: preserved",
    "create_winter.goggles.rot": "    Withering: %s%%",
    "effect.create_winter.drunk": "Drunken Stagger",
    "effect.create_winter.fragrance": "Fragrance",
})

for lang, add in (("zh_cn.json", ZH), ("en_us.json", EN)):
    path = os.path.join(ASSETS, "lang", lang)
    obj = json.load(open(path, encoding="utf-8")) if os.path.exists(path) else {}
    obj.pop("item.create_winter.petal", None)
    obj.update(add)
    write_json(path, obj)

fx_dir = os.path.join(ASSETS, "textures", "mob_effect")
os.makedirs(fx_dir, exist_ok=True)
for nm, cols in (("drunk", (0xC86FC8, 0x8E3F8E, W)), ("fragrance", (0xE8A6CF, 0xC86FA8, W))):
    px2 = new()
    for y in range(16):
        for x in range(16):
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 40:
                px2[y][x] = rgb(cols[0])
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 22:
                px2[y][x] = rgb(cols[1])
    fill(px2, 7, 3, 8, 12, cols[2])
    fill(px2, 3, 7, 12, 8, cols[2])
    write_png(os.path.join(fx_dir, nm + ".png"), px2)

print("chapter2 expansion assets done")
