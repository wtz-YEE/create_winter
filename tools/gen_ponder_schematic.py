import gzip, struct, os

DIR = r"D:\WTZ\create_winter\src\main\resources\assets\create_winter\ponder"
os.makedirs(DIR, exist_ok=True)


def s(tag, name, payload):
    b = name.encode("utf-8")
    return bytes([tag]) + struct.pack(">H", len(b)) + b + payload


def tag_int(name, v):
    return s(3, name, struct.pack(">i", v))


def tag_str(name, v):
    b = v.encode("utf-8")
    return s(8, name, struct.pack(">H", len(b)) + b)


def tag_list(name, elem_type, payloads):
    return s(9, name, bytes([elem_type]) + struct.pack(">i", len(payloads)) + b"".join(payloads))


def tag_compound(name, payload):
    return s(10, name, b"".join(payload) + b"\x00")


def int_payload(v):
    return struct.pack(">i", v)


def str_payload(v):
    b = v.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def compound_payload(items):
    return b"".join(items) + b"\x00"


def block(x, y, z, state):
    body = tag_list("pos", 3, [int_payload(x), int_payload(y), int_payload(z)]) + tag_int("state", state)
    return compound_payload([body])


def palette_entry(name, props=None):
    items = [tag_str("Name", name)]
    if props:
        items.append(tag_compound("Properties", [tag_str(k, v) for k, v in props.items()]))
    return compound_payload(items)


def write(name, sx, sy, sz, palette, blocks):
    root = tag_compound("", [
        tag_int("DataVersion", 3465),
        tag_list("size", 3, [int_payload(sx), int_payload(sy), int_payload(sz)]),
        tag_list("palette", 10, palette),
        tag_list("blocks", 10, blocks),
        tag_list("entities", 10, []),
    ])
    out = os.path.join(DIR, name)
    with gzip.GzipFile(out, "wb", mtime=0) as f:
        f.write(root)
    print("written", out, os.path.getsize(out))


def base_plate(sx, sz, y=0):
    return [block(x, y, z, 0) for x in range(sx) for z in range(sz)]


ice = palette_entry("minecraft:packed_ice")

palette = [
    ice,
    palette_entry("create_winter:frost_burner", {"blaze": "seething", "facing": "north"}),
]
blocks = base_plate(5, 5)
blocks.append(block(2, 1, 2, 1))
write("frost_burner.nbt", 5, 3, 5, palette, blocks)

palette = [
    ice,
    palette_entry("create_winter:frost_burner", {"blaze": "seething", "facing": "north"}),
    palette_entry("create_winter:cold_air_maker", {"facing": "up"}),
]
blocks = base_plate(5, 5)
blocks.append(block(2, 1, 2, 1))
blocks.append(block(2, 2, 2, 2))
write("cold_air_maker.nbt", 5, 4, 5, palette, blocks)

palette = [
    ice,
    palette_entry("create_winter:freezer", {"facing": "north"}),
]
blocks = base_plate(5, 5)
blocks.append(block(2, 1, 2, 1))
write("freezer.nbt", 5, 3, 5, palette, blocks)

palette = [
    ice,
    palette_entry("create_winter:cold_air_charger"),
]
blocks = base_plate(5, 5)
blocks.append(block(2, 1, 2, 1))
write("cold_air_charger.nbt", 5, 3, 5, palette, blocks)

write("exoskeleton.nbt", 5, 3, 5, [ice], base_plate(5, 5))

for name in ("exo_modules", "portable_cold_air_tank", "cold_air_gun", "cold_air_hovercraft", "ice_bottle"):
    write(name + ".nbt", 5, 3, 5, [ice], base_plate(5, 5))