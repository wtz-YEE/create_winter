import json, os

OUT = r'D:\WTZ\create_winter\src\main\resources\data\create_winter\recipes'


def shaped(name, pattern, key, result, count=1):
    d = {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": {k: ({"item": v} if not v.startswith("tag:") else {"tag": v[4:]}) for k, v in key.items()},
        "result": {"item": result, "count": count},
    }
    write(name, d)


def shapeless(name, ingredients, result, count=1):
    d = {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [({"item": v} if not v.startswith("tag:") else {"tag": v[4:]}) for v in ingredients],
        "result": {"item": result, "count": count},
    }
    write(name, d)


def write(name, d):
    p = os.path.join(OUT, name + ".json")
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(d, f, ensure_ascii=False, indent=2)
        f.write('\n')


shaped("frost_burner", [" S ", "SCS", " A "], {"S": "minecraft:snow_block", "C": "create:andesite_casing", "A": "create:andesite_alloy"}, "create_winter:frost_burner")
shaped("cold_air_maker", [" C ", "CPC", " A "], {"C": "create:copper_casing", "P": "create:fluid_pipe", "A": "create:andesite_alloy"}, "create_winter:cold_air_maker")
shaped("cold_air_charger", [" C ", "CGC", " C "], {"C": "create:copper_sheet", "G": "create:fluid_pipe"}, "create_winter:cold_air_charger")
shaped("freezer", [" C ", "CMC", " S "], {"C": "create:copper_sheet", "M": "create:mechanical_press", "S": "create:shaft"}, "create_winter:freezer")

shaped("exoskeleton_andesite", [" A ", "ACA", "AAA"], {"A": "create:andesite_alloy", "C": "create:cogwheel"}, "create_winter:exoskeleton_andesite")
shaped("exoskeleton_brass", [" B ", "BEB", "BBB"], {"B": "create:brass_sheet", "E": "create_winter:exoskeleton_andesite"}, "create_winter:exoskeleton_brass")
shaped("exoskeleton_sturdy", [" S ", "SES", "SSS"], {"S": "create:sturdy_sheet", "E": "create_winter:exoskeleton_brass"}, "create_winter:exoskeleton_sturdy")

shaped("storage_module", [" C ", "CXC", " C "], {"C": "create:copper_sheet", "X": "minecraft:chest"}, "create_winter:storage_module")
shapeless("efficiency_module", ["create:electron_tube", "create:copper_sheet", "minecraft:redstone"], "create_winter:efficiency_module")
shapeless("capacity_module", ["create:fluid_pipe", "create:copper_sheet", "create:brass_sheet"], "create_winter:capacity_module")
shaped("reinforce_module", [" I ", "ICI", " I "], {"I": "minecraft:iron_ingot", "C": "create:copper_sheet"}, "create_winter:reinforce_module")
shapeless("portable_pump_upgrade", ["create:mechanical_pump", "create:copper_sheet"], "create_winter:portable_pump_upgrade")
shapeless("mobility_upgrade", ["create:cogwheel", "create:shaft", "minecraft:leather"], "create_winter:mobility_upgrade")
shapeless("jet_upgrade", ["create:propeller", "create:copper_sheet", "create:fluid_pipe"], "create_winter:jet_upgrade")
shapeless("fluid_tank_upgrade", ["create:fluid_tank", "create:copper_sheet"], "create_winter:fluid_tank_upgrade")
shapeless("auto_charge_upgrade", ["create:electron_tube", "create:copper_sheet", "create:fluid_pipe"], "create_winter:auto_charge_upgrade")
shapeless("pickup_upgrade", ["minecraft:hopper", "create:andesite_alloy", "create:cogwheel"], "create_winter:pickup_upgrade")

shaped("portable_cold_air_tank", [" C ", "CBC", " C "], {"C": "create:copper_sheet", "B": "minecraft:bucket"}, "create_winter:portable_cold_air_tank")
shaped("cold_air_gun", [" C ", "CTC", " I "], {"C": "create:copper_sheet", "T": "create:fluid_pipe", "I": "create:andesite_alloy"}, "create_winter:cold_air_gun")
shaped("cold_air_hovercraft", ["P P", "CCC", " C "], {"P": "create:propeller", "C": "create:copper_sheet"}, "create_winter:cold_air_hovercraft")

print("done")