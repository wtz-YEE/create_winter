import os, json, struct, zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "create_winter")
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "create_winter")
ITEX = os.path.join(ASSETS, "textures", "item")
IMOD = os.path.join(ASSETS, "models", "item")
RECIPE = os.path.join(DATA, "recipes")
for d in (ITEX, IMOD, RECIPE):
    os.makedirs(d, exist_ok=True)

PAL = {
    ".": (0, 0, 0, 0),
    "D": (26, 78, 122, 255),
    "B": (42, 112, 166, 255),
    "M": (72, 162, 214, 255),
    "L": (138, 214, 246, 255),
    "I": (204, 241, 255, 255),
    "W": (238, 251, 255, 255),
    "R": (214, 76, 64, 255),
    "r": (255, 146, 118, 255),
}

MAPS = {
    "winter_goggles": """
................
................
..DDDD....DDDD..
.DLLLLDDDDLLLLD.
.DLIWLL..LLWILD.
.DLIWLL..LLWILD.
.DLLLLDDDDLLLLD.
..DDDD....DDDD..
...DD......DD...
................
................
................
................
................
................
................
""",
    "thermal_vision_upgrade": """
................
.....DDDDDD.....
....DLLLLLLD....
...DLIWIIWLLD...
...DLIRRRILLD...
...DLRrrrRLLD...
...DLIRRRILLD...
...DLIWIIWLLD...
....DLLLLLLD....
.....DDDDDD.....
.......DD.......
.......DD.......
......DDDD......
.....D....D.....
................
................
""",
}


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


for name, text in MAPS.items():
    rows = [r.strip() for r in text.strip("\n").split("\n")]
    if len(rows) != 16 or any(len(r) != 16 for r in rows):
        raise ValueError(name + " " + str([len(r) for r in rows]))
    px = [[PAL[ch] for ch in row] for row in rows]
    write_png(os.path.join(ITEX, name + ".png"), px)
    write_json(os.path.join(IMOD, name + ".json"), {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "create_winter:item/" + name}
    })

write_json(os.path.join(RECIPE, "winter_goggles.json"), {
    "type": "minecraft:crafting_shapeless",
    "ingredients": [
        {"item": "create:goggles"},
        {"item": "create_winter:frost_crystal"},
        {"item": "minecraft:glass"}
    ],
    "result": {"item": "create_winter:winter_goggles", "count": 1}
})

write_json(os.path.join(RECIPE, "thermal_vision_upgrade.json"), {
    "type": "minecraft:crafting_shaped",
    "pattern": [" R ", "FGF", " R "],
    "key": {
        "R": {"item": "minecraft:redstone"},
        "F": {"item": "create_winter:frost_crystal"},
        "G": {"item": "minecraft:glass"}
    },
    "result": {"item": "create_winter:thermal_vision_upgrade", "count": 1}
})


def update_lang(name, entries):
    path = os.path.join(ASSETS, "lang", name)
    data = json.load(open(path, encoding="utf-8"))
    data.update(entries)
    write_json(path, data)


update_lang("zh_cn.json", {
    "item.create_winter.winter_goggles": "凛冬全息护目镜",
    "item.create_winter.winter_goggles.desc": "拥有工程师护目镜的全部功能，最多可安装 3 个插件",
    "item.create_winter.thermal_vision_upgrade": "热成像升级",
    "item.create_winter.thermal_vision_upgrade.desc": "红色穿墙高亮附近热源",
    "item.create_winter.thermal_vision_upgrade.desc2": "蓝色穿墙高亮附近冷源",
    "tooltip.create_winter.goggles.upgrades": "已装插件: %s",
    "tooltip.create_winter.goggles.upgrades_none": "已装插件: 无",
    "tooltip.create_winter.goggles.upgrade_slots": "插件槽: %s/%s",
    "tooltip.create_winter.goggles.install_hint": "戴在头上后手持插件右键安装"
})

update_lang("en_us.json", {
    "item.create_winter.winter_goggles": "Winter Holo Goggles",
    "item.create_winter.winter_goggles.desc": "Has all Engineer's Goggles features and up to 3 upgrade slots",
    "item.create_winter.thermal_vision_upgrade": "Thermal Vision Upgrade",
    "item.create_winter.thermal_vision_upgrade.desc": "Red through-wall highlight for nearby heat sources",
    "item.create_winter.thermal_vision_upgrade.desc2": "Blue through-wall highlight for nearby cold sources",
    "tooltip.create_winter.goggles.upgrades": "Upgrades: %s",
    "tooltip.create_winter.goggles.upgrades_none": "Upgrades: None",
    "tooltip.create_winter.goggles.upgrade_slots": "Upgrade Slots: %s/%s",
    "tooltip.create_winter.goggles.install_hint": "Wear on head, then right-click with an upgrade to install"
})

print("generated goggles assets")