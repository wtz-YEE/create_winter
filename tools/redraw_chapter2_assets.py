import os, json, math, random, glob
from PIL import Image, ImageDraw

ROOT = r'D:\WTZ\create_winter\src\main\resources'
ASSET = os.path.join(ROOT, 'assets', 'create_winter')
DATA = os.path.join(ROOT, 'data', 'create_winter')
ITEM_TEX = os.path.join(ASSET, 'textures', 'item')
BLOCK_TEX = os.path.join(ASSET, 'textures', 'block')
BMODEL = os.path.join(ASSET, 'models', 'block')
IMODEL = os.path.join(ASSET, 'models', 'item')
BSTATE = os.path.join(ASSET, 'blockstates')
for d in (ITEM_TEX, BLOCK_TEX, BMODEL, IMODEL, BSTATE):
    os.makedirs(d, exist_ok=True)

def hx(s):
    return tuple(int(s[i:i+2], 16) for i in (1, 3, 5))

PAL = {
    'sturdy': (hx('#3E454C'), hx('#7C868F'), hx('#C2CED8'), hx('#4A9FE0')),
    'brass': (hx('#7A5A20'), hx('#D6A84B'), hx('#FFE6A0'), hx('#3E8FD0')),
    'copper': (hx('#7A3F22'), hx('#C97B4A'), hx('#F5B88A'), hx('#3E8FD0')),
    'andesite': (hx('#555D64'), hx('#909AA2'), hx('#D2DBE2'), hx('#4A9FE0')),
    'ice': (hx('#3E7FA8'), hx('#8FD0F2'), hx('#E6F7FF'), hx('#2F6FA8')),
    'wood': (hx('#4A3420'), hx('#8C5E3A'), hx('#C08A55'), hx('#4A9FE0')),
    'frost': (hx('#2F6FA8'), hx('#7CC8F0'), hx('#E8FAFF'), hx('#BFE6FF')),
}

def palette(name):
    n = name.lower()
    for k in ('sturdy', 'brass', 'copper'):
        if k in n:
            return PAL[k]
    if any(k in n for k in ('frost', 'cryo', 'ice', 'snow', 'crystal', 'cold', 'turbine', 'aurora', 'freezer')):
        return PAL['ice']
    if any(k in n for k in ('sled', 'barrel', 'bouquet', 'sachet', 'mash', 'nectar', 'firework', 'molotov', 'petal')):
        return PAL['wood'] if 'petal' not in n else PAL['wood']
    if any(k in n for k in ('barrel_tap', 'brazier', 'fire_still', 'cocktail')):
        return PAL['copper']
    if any(k in n for k in ('goggles', 'ticket', 'tag')):
        return PAL['sturdy']
    if any(k in n for k in ('exoskeleton', 'module', 'upgrade', 'tank', 'nozzle', 'gun', 'grenade', 'compass', 'part', 'box')):
        return PAL['andesite']
    return PAL['andesite']

def new_img():
    return Image.new('RGBA', (16, 16), (0, 0, 0, 0))

def rect(d, x1, y1, x2, y2, c):
    d.rectangle([x1, y1, x2, y2], fill=c)

def outline_rect(d, x1, y1, x2, y2, pal):
    dk, md, lt, ac = pal
    rect(d, x1, y1, x2, y2, dk)
    if x2 - x1 > 2 and y2 - y1 > 2:
        rect(d, x1 + 1, y1 + 1, x2 - 1, y2 - 1, md)
        rect(d, x1 + 1, y1 + 1, x2 - 2, y1 + 1, lt)
        rect(d, x1 + 1, y1 + 1, x1 + 1, y2 - 1, lt)
        rect(d, x1 + 2, y2 - 1, x2 - 1, y2 - 1, dk)

def bottle_tex(name):
    img = new_img(); d = ImageDraw.Draw(img)
    if name == 'chilled_vodka':
        gd, gm, gl, cap = hx('#2F6FA8'), hx('#7CC8F0'), hx('#DFF6FF'), hx('#E8F4FA')
    elif name == 'premium_vodka':
        gd, gm, gl, cap = hx('#8A5A1A'), hx('#E0AE4E'), hx('#FFE9A8'), hx('#FFD45A')
    elif name == 'rectified_vodka':
        gd, gm, gl, cap = hx('#3A2F7A'), hx('#7666D8'), hx('#C8BEFF'), hx('#E0B04A')
    else:
        gd, gm, gl, cap = hx('#4E6E7A'), hx('#9FC4CC'), hx('#E6F6F8'), hx('#B8C8D0')
    rect(d, 6, 1, 9, 2, cap)
    rect(d, 6, 3, 9, 4, gm)
    rect(d, 4, 5, 11, 6, gm)
    outline_rect(d, 4, 6, 11, 14, (gd, gm, gl, cap))
    rect(d, 5, 7, 6, 12, gl)
    rect(d, 4, 9, 11, 11, PAL['brass'][1] if name != 'premium_vodka' else PAL['sturdy'][0])
    rect(d, 5, 10, 6, 10, PAL['ice'][1])
    rect(d, 8, 10, 10, 10, PAL['ice'][2])
    if name == 'premium_vodka' or name == 'rectified_vodka':
        rect(d, 8, 2, 8, 2, hx('#4A9FE0'))
        d.point((7, 7), fill=hx('#4A9FE0'))
    rect(d, 5, 13, 5, 13, hx('#2F6FA8'))
    return img

def flower_tex(name):
    img = new_img(); d = ImageDraw.Draw(img)
    petal_names = ['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black']
    rgb = {
        'white': (249,255,254), 'orange': (249,128,29), 'magenta': (199,78,189), 'light_blue': (58,179,218),
        'yellow': (254,216,61), 'lime': (128,199,31), 'pink': (243,139,170), 'gray': (71,79,82),
        'light_gray': (157,157,151), 'cyan': (22,156,156), 'purple': (137,50,184), 'blue': (60,68,170),
        'brown': (131,84,50), 'green': (94,124,22), 'red': (176,46,38), 'black': (40,40,46)
    }
    if name == 'frost_petal':
        c = (159, 224, 255); c2 = (232, 250, 255)
    elif name == 'flame_petal':
        c = (255, 122, 60); c2 = (255, 224, 120)
    else:
        c = rgb.get(name.replace('petal_', ''), (243, 139, 170)); c2 = tuple(min(255, v + 45) for v in c)
    for (x, y) in [(5, 4), (8, 2), (10, 5), (6, 7), (9, 8), (4, 7)]:
        d.ellipse([x-1, y-1, x+2, y+2], fill=c + (255,))
    rect(d, 7, 5, 8, 6, c2 + (255,))
    rect(d, 7, 9, 8, 14, hx('#3E7A3A'))
    rect(d, 8, 11, 10, 11, hx('#5FA85A'))
    d.point((5, 5), fill=c2 + (255,))
    return img

def generic_tex(name, pal):
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    outline_rect(d, 2, 3, 13, 12, pal)
    rect(d, 3, 4, 12, 4, lt)
    rect(d, 4, 6, 11, 7, dk)
    rect(d, 5, 8, 10, 9, ac)
    rect(d, 6, 10, 9, 10, lt)
    rect(d, 12, 5, 13, 10, dk)
    d.point((4, 3), fill=lt)
    return img

def pickaxe_tex(name):
    pal = PAL['ice'] if 'ice' in name else palette(name)
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    for i in range(7):
        rect(d, 4 + i, 11 - i, 5 + i, 12 - i, hx('#8C5E3A') if i % 2 == 0 else hx('#6A4528'))
    for x, y in [(3,3),(4,2),(5,1),(6,1),(7,1),(8,2),(9,2),(10,3),(10,4),(9,4),(8,3),(7,2),(6,2),(5,3),(4,4)]:
        rect(d, x, y, x+1, y+1, lt if (x + y) % 2 else md)
    rect(d, 6, 4, 6, 4, ac)
    rect(d, 3, 3, 3, 3, dk)
    return img

def armor_tex(name):
    pal = palette(name)
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    outline_rect(d, 4, 2, 11, 13, pal)
    rect(d, 2, 3, 4, 8, md); rect(d, 11, 3, 13, 8, md)
    rect(d, 2, 3, 4, 3, lt); rect(d, 11, 3, 13, 3, lt)
    rect(d, 5, 2, 10, 2, dk)
    rect(d, 6, 5, 9, 8, dk)
    rect(d, 7, 6, 8, 7, ac)
    rect(d, 5, 10, 10, 10, ac)
    rect(d, 5, 11, 5, 12, md); rect(d, 10, 11, 10, 12, md)
    rect(d, 3, 11, 3, 13, dk); rect(d, 12, 11, 12, 13, dk)
    return img

def chip_tex(name):
    pal = palette(name)
    if 'efficiency' in name: pal = PAL['brass']
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    outline_rect(d, 3, 3, 12, 12, pal)
    rect(d, 5, 5, 10, 10, dk)
    rect(d, 6, 6, 9, 9, ac)
    rect(d, 7, 7, 8, 8, lt)
    for i in (4, 6, 8, 10):
        rect(d, i, 1, i, 2, PAL['sturdy'][1]); rect(d, i, 13, i, 14, PAL['sturdy'][1])
        rect(d, 1, i, 2, i, PAL['sturdy'][1]); rect(d, 13, i, 14, i, PAL['sturdy'][1])
    return img

def goggles_tex(name):
    ice = PAL['ice']; st = PAL['sturdy']
    img = new_img(); d = ImageDraw.Draw(img)
    rect(d, 1, 6, 14, 7, hx('#4A3420'))
    for x in (2, 9):
        d.ellipse([x, 4, x+5, 10], fill=st[0] + (255,))
        d.ellipse([x+1, 5, x+4, 9], fill=ice[1] + (255,))
        d.ellipse([x+1, 5, x+2, 7], fill=ice[2] + (255,))
    rect(d, 7, 6, 9, 7, st[2])
    rect(d, 4, 10, 5, 10, ice[3]); rect(d, 11, 10, 12, 10, ice[3])
    return img

def snowflake_tex(name):
    ice = PAL['ice']; dk, md, lt, ac = ice
    img = new_img(); d = ImageDraw.Draw(img)
    for i in range(3, 13):
        rect(d, 8, i, 8, i, md); rect(d, i, 8, i, 8, md)
    for (x, y) in [(8,8),(7,7),(9,9),(7,9),(9,7),(6,4),(10,4),(6,12),(10,12),(4,6),(4,10),(12,6),(12,10)]:
        rect(d, x, y, x+1, y+1, lt)
    rect(d, 8, 3, 8, 3, lt); rect(d, 8, 13, 8, 13, lt)
    d.point((8, 8), fill=hx('#FFFFFF'))
    return img

def bucket_tex(name):
    ice = PAL['ice']
    img = new_img(); d = ImageDraw.Draw(img)
    outline_rect(d, 3, 4, 12, 13, PAL['andesite'])
    rect(d, 4, 4, 11, 6, ice[1])
    rect(d, 5, 5, 6, 5, ice[2])
    rect(d, 7, 2, 8, 3, PAL['andesite'][2])
    rect(d, 5, 9, 10, 10, ice[3])
    d.point((9, 11), fill=ice[2])
    return img

def gun_tex(name):
    pal = PAL['ice'] if 'cold' in name else palette(name)
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    rect(d, 2, 6, 12, 8, dk)
    rect(d, 3, 6, 11, 7, md)
    rect(d, 9, 8, 11, 12, dk)
    rect(d, 10, 9, 10, 11, hx('#6A4528'))
    rect(d, 3, 4, 7, 5, ac)
    rect(d, 4, 5, 5, 5, lt)
    rect(d, 12, 6, 14, 8, lt)
    rect(d, 13, 7, 14, 7, hx('#FFFFFF'))
    rect(d, 5, 8, 6, 8, ac)
    return img

def grenade_tex(name):
    pal = palette(name)
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    d.ellipse([3, 4, 12, 13], fill=dk + (255,))
    d.ellipse([4, 5, 11, 12], fill=md + (255,))
    d.ellipse([5, 6, 7, 8], fill=lt + (255,))
    rect(d, 6, 2, 9, 4, PAL['sturdy'][1])
    rect(d, 9, 3, 11, 3, PAL['brass'][1])
    rect(d, 5, 9, 10, 9, ac)
    rect(d, 6, 10, 6, 10, PAL['ice'][2]); rect(d, 9, 10, 9, 10, PAL['ice'][2])
    return img

def nozzle_tex(name):
    pal = palette(name)
    if 'cryo' in name: pal = PAL['ice']
    elif 'tempered' in name: pal = PAL['sturdy']
    elif 'frost' in name: pal = PAL['brass']
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    for i in range(5):
        rect(d, 4 - (i // 2), 2 + i, 11 + (i // 2), 3 + i, md if i % 2 == 0 else dk)
    rect(d, 4, 7, 11, 8, lt)
    rect(d, 6, 9, 9, 12, dk)
    rect(d, 7, 10, 8, 11, ac)
    rect(d, 5, 13, 10, 14, md)
    rect(d, 6, 3, 7, 4, ac)
    return img

def blade_tex(name):
    pal = PAL['ice'] if 'frost' in name or 'cryo' in name else PAL['sturdy']
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    for i in range(9):
        x = 3 + i; y = 11 - i
        rect(d, x, y, x+2, y+1, lt if i % 2 == 0 else md)
        rect(d, x+1, y+2, x+2, y+2, dk)
    rect(d, 3, 12, 5, 13, PAL['brass'][1])
    rect(d, 6, 9, 7, 10, ac)
    return img

def ticket_tex(name):
    st = PAL['sturdy']; ice = PAL['ice']
    img = new_img(); d = ImageDraw.Draw(img)
    outline_rect(d, 2, 4, 13, 11, (st[0], hx('#E8EEF4'), hx('#FFFFFF'), ice[1]))
    rect(d, 3, 5, 12, 5, ice[1])
    rect(d, 4, 7, 9, 7, st[1]); rect(d, 4, 9, 7, 9, hx('#8A98A4'))
    rect(d, 11, 8, 12, 9, ice[3])
    return img

def compass_tex(name):
    st = PAL['sturdy']; ice = PAL['ice']
    img = new_img(); d = ImageDraw.Draw(img)
    d.ellipse([2, 2, 13, 13], fill=st[0] + (255,))
    d.ellipse([3, 3, 12, 12], fill=ice[1] + (255,))
    d.ellipse([4, 4, 11, 11], fill=ice[2] + (255,))
    rect(d, 8, 5, 8, 10, hx('#B03030'))
    rect(d, 7, 8, 9, 8, hx('#FFFFFF'))
    return img

def sled_tex(name):
    st = PAL['sturdy']; ice = PAL['ice']
    img = new_img(); d = ImageDraw.Draw(img)
    for i in range(10):
        rect(d, 2 + i, 11 - (i // 3), 3 + i, 12 - (i // 3), PAL['wood'][1] if i % 2 == 0 else PAL['wood'][2])
    rect(d, 3, 7, 10, 8, st[1]); rect(d, 4, 5, 9, 6, st[2])
    rect(d, 11, 9, 12, 12, ice[1]); rect(d, 7, 8, 8, 10, st[0])
    rect(d, 5, 4, 6, 4, ice[3])
    return img

def hose_tex(name):
    pal = PAL['brass']
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    rect(d, 3, 10, 6, 13, dk); rect(d, 4, 9, 7, 12, md)
    rect(d, 6, 6, 9, 9, md); rect(d, 7, 5, 10, 8, lt)
    rect(d, 9, 3, 13, 7, dk); rect(d, 10, 4, 12, 6, ac)
    rect(d, 8, 8, 8, 8, lt)
    return img

def tank_tex(name):
    pal = palette(name)
    if 'cold' in name: pal = PAL['ice']
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    outline_rect(d, 4, 2, 11, 13, pal)
    rect(d, 5, 4, 5, 11, lt)
    rect(d, 6, 5, 9, 5, dk); rect(d, 6, 8, 9, 8, ac); rect(d, 6, 11, 9, 11, dk)
    rect(d, 6, 1, 9, 1, dk)
    return img

def bucketlike_tex(name):
    pal = PAL['ice'] if any(k in name for k in ('cold', 'ice')) else palette(name)
    dk, md, lt, ac = pal
    img = new_img(); d = ImageDraw.Draw(img)
    outline_rect(d, 3, 3, 12, 12, pal)
    d.ellipse([4, 5, 11, 11], fill=dk + (255,))
    d.ellipse([5, 6, 10, 10], fill=lt + (255,))
    rect(d, 6, 7, 7, 8, hx('#FFFFFF'))
    rect(d, 4, 4, 11, 4, ac)
    d.arc([4, 1, 11, 7], 180, 360, fill=dk + (255,))
    return img

def misc_tex(name):
    if 'vodka' in name and 'mug' not in name:
        return bottle_tex(name)
    if name == 'wine_mug':
        img = new_img(); d = ImageDraw.Draw(img)
        outline_rect(d, 3, 4, 11, 13, PAL['wood'])
        d.arc([9, 5, 14, 11], 270, 90, fill=PAL['wood'][0] + (255,))
        rect(d, 4, 5, 10, 6, PAL['brass'][2])
        rect(d, 4, 7, 10, 8, PAL['ice'][1])
        rect(d, 5, 9, 8, 9, PAL['brass'][1])
        return img
    if 'petal' in name and 'block' not in name:
        return flower_tex(name)
    if 'pickaxe' in name:
        return pickaxe_tex(name)
    if 'exoskeleton' in name:
        return armor_tex(name)
    if any(k in name for k in ('module', 'upgrade')):
        return chip_tex(name)
    if 'goggles' in name:
        return goggles_tex(name)
    if 'crystal' in name or 'frost_coating' in name:
        return snowflake_tex(name)
    if 'gun' in name:
        return gun_tex(name)
    if 'grenade' in name:
        return grenade_tex(name)
    if 'nozzle' in name:
        return nozzle_tex(name)
    if 'blade' in name:
        return blade_tex(name)
    if any(k in name for k in ('ticket', 'tag')):
        return ticket_tex(name)
    if 'compass' in name:
        return compass_tex(name)
    if 'sled' in name:
        return sled_tex(name)
    if 'gardener' in name:
        return hose_tex(name)
    if any(k in name for k in ('tank', 'bucket', 'bottle')):
        if 'water' in name or 'ice_bottle' in name or 'cold_air_bucket' in name:
            return bucketlike_tex(name)
        return tank_tex(name)
    if name == 'nectar':
        img = new_img(); d = ImageDraw.Draw(img)
        outline_rect(d, 3, 4, 12, 13, PAL['brass'])
        rect(d, 5, 2, 10, 3, PAL['wood'][1]); rect(d, 5, 5, 10, 6, hx('#FFF2A8'))
        rect(d, 6, 7, 9, 9, hx('#F2C030')); d.ellipse([7, 8, 8, 8], fill=hx('#E8A6CF') + (255,))
        return img
    if name == 'mash':
        img = new_img(); d = ImageDraw.Draw(img)
        d.ellipse([2, 6, 13, 14], fill=PAL['wood'][0] + (255,))
        d.ellipse([3, 6, 12, 12], fill=PAL['wood'][1] + (255,))
        d.ellipse([4, 7, 11, 11], fill=hx('#B08A5A') + (255,))
        rect(d, 6, 8, 9, 8, hx('#7A5AA8'))
        return img
    if name == 'firework_tube':
        img = new_img(); d = ImageDraw.Draw(img)
        outline_rect(d, 5, 3, 10, 14, (hx('#6A2222'), hx('#C8463A'), hx('#F28A7A'), PAL['brass'][1]))
        rect(d, 6, 5, 9, 5, PAL['brass'][2]); rect(d, 6, 9, 9, 9, PAL['ice'][1])
        rect(d, 7, 1, 8, 2, hx('#D8C8A0')); d.point((8, 0), fill=hx('#FFB040'))
        return img
    if name == 'molotov':
        return bottle_tex('vodka_bottle')
    if name == 'sachet':
        img = new_img(); d = ImageDraw.Draw(img)
        outline_rect(d, 3, 5, 12, 13, (hx('#8A6A4A'), hx('#D8B890'), hx('#F4E4C8'), PAL['ice'][1]))
        rect(d, 5, 3, 10, 4, PAL['brass'][1]); rect(d, 6, 8, 9, 9, PAL['ice'][1])
        return img
    if name == 'condenser_coil':
        img = new_img(); d = ImageDraw.Draw(img)
        for y in (4, 7, 10):
            d.rounded_rectangle([2, y, 13, y + 2], radius=1, fill=PAL['copper'][1] + (255,), outline=PAL['copper'][0] + (255,))
            rect(d, 3, y, 5, y, PAL['copper'][2])
        rect(d, 4, 2, 4, 12, PAL['copper'][0]); rect(d, 11, 2, 11, 12, PAL['copper'][0])
        rect(d, 7, 5, 8, 6, PAL['ice'][1])
        return img
    if name == 'firelighter':
        img = new_img(); d = ImageDraw.Draw(img)
        outline_rect(d, 6, 4, 9, 14, PAL['wood'])
        rect(d, 6, 2, 9, 4, hx('#3A4048')); rect(d, 7, 1, 8, 1, hx('#FF8A30'))
        rect(d, 7, 7, 8, 8, PAL['brass'][1]); rect(d, 8, 10, 8, 11, PAL['ice'][1])
        return img
    if name in ('cocktail_aurora', 'cocktail_flower', 'cocktail_berry', 'iced_tea'):
        img = new_img(); d = ImageDraw.Draw(img)
        colmap = {'cocktail_aurora': (0x7CC8F0, 0xBFE6FF, 0x3A6FA8), 'cocktail_flower': (0xF38BAA, 0xFFD0E0, 0xC85A88), 'cocktail_berry': (0xB05AA8, 0xE0A8F0, 0x6A3A88), 'iced_tea': (0xE0C070, 0xFFF0C0, 0xA07830)}
        a, b, c = colmap[name]
        d.polygon([(4, 6), (11, 6), (10, 13), (5, 13)], fill=hx('#%06X' % c) + (255,))
        d.polygon([(5, 7), (10, 7), (9, 12), (6, 12)], fill=hx('#%06X' % a) + (255,))
        d.ellipse([4, 5, 11, 7], fill=hx('#%06X' % b) + (255,))
        rect(d, 7, 1, 7, 5, hx('#E8F4FA')); rect(d, 8, 2, 9, 2, hx('#4A9FE0'))
        d.point((6, 8), fill=hx('#FFFFFF') + (255,))
        if name == 'cocktail_aurora':
            rect(d, 6, 9, 9, 10, hx('#FFFFFF')); rect(d, 7, 8, 8, 11, hx('#FFFFFF'))
        elif name == 'cocktail_flower':
            d.ellipse([6, 8, 9, 11], fill=hx('#FFE08A') + (255,))
        elif name == 'cocktail_berry':
            rect(d, 6, 9, 9, 9, hx('#7FD8F5')); d.point((7, 10), fill=hx('#3A2A5A') + (255,))
        else:
            rect(d, 6, 8, 9, 8, hx('#FFF2A8')); d.point((8, 10), fill=hx('#FFB3D1') + (255,))
        return img
    if name == 'pickled_snack':
        img = new_img(); d = ImageDraw.Draw(img)
        d.ellipse([2, 6, 13, 13], fill=PAL['brass'][0] + (255,))
        d.ellipse([3, 6, 12, 11], fill=PAL['brass'][1] + (255,))
        for (x, y, c) in [(5, 7, 0xF2C030), (8, 8, 0xE06A5A), (7, 7, 0x88C070), (9, 7, 0xF2C030)]:
            d.point((x, y), fill=hx('#%06X' % c) + (255,))
        rect(d, 5, 9, 9, 9, PAL['ice'][1])
        return img
    if name in ('cold_chain_box', 'cold_chain_backpack'):
        return bucketlike_tex(name)
    return generic_tex(name, palette(name))

existing_items = sorted(os.path.basename(f)[:-4] for f in glob.glob(os.path.join(ITEM_TEX, '*.png')))
new_items = ['barrel_tap', 'cocktail_station', 'brazier', 'firework_rack', 'pickle_barrel', 'wine_mug', 'firelighter', 'cocktail_aurora', 'cocktail_flower', 'cocktail_berry', 'iced_tea', 'pickled_snack', 'condenser_coil', 'rectified_vodka', 'frost_petal', 'flame_petal']
# block items don't need item textures unless generated; only non-block new items:
new_item_only = ['wine_mug', 'firelighter', 'cocktail_aurora', 'cocktail_flower', 'cocktail_berry', 'iced_tea', 'pickled_snack', 'condenser_coil', 'rectified_vodka', 'frost_petal', 'flame_petal']
for n in existing_items:
    misc_tex(n).save(os.path.join(ITEM_TEX, n + '.png'))
for n in new_item_only:
    misc_tex(n).save(os.path.join(ITEM_TEX, n + '.png'))
    json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': f'create_winter:item/{n}'}}, open(os.path.join(IMODEL, n + '.json'), 'w', encoding='utf-8'), indent=2)

# ---------------- block textures ----------------
def machine_palette(name):
    n = name.lower()
    if any(k in n for k in ('freezer', 'jet_locomotive', 'refrigerated', 'ice_outpost', 'aurora_beacon', 'station_cold_air_port')):
        return PAL['sturdy']
    if any(k in n for k in ('turbine', 'cocktail', 'dining', 'drink_cart', 'frozen_lamp')):
        return PAL['brass']
    if any(k in n for k in ('fire_still', 'brazier', 'frost_lamp', 'barrel_tap', 'incense')):
        return PAL['copper']
    if any(k in n for k in ('barrel', 'firework', 'flower_bed', 'flower_stand')):
        return PAL['wood']
    return PAL['andesite']

def deco(i):
    i = i * 37 + 11
    res = []
    for _ in range(6):
        i = (i * 1103515245 + 12345) & 0x7fffffff
        res.append((i >> 16) & 255)
    return res

def block_tex(name):
    pname = name
    for suf in ('_side_lit', '_top_lit', '_bottom_lit', '_front_lit', '_lit', '_on', '_off'):
        if pname.endswith(suf):
            pname = pname[:-len(suf)]
    part = 'side'
    for suf in ('_side', '_top', '_bottom', '_front'):
        if name.endswith(suf):
            part = suf[1:]
    base_pal = machine_palette(pname)
    ice = PAL['ice']
    dk, md, lt, ac = base_pal
    img = Image.new('RGBA', (16, 16), md)
    d = ImageDraw.Draw(img)
    rnd = deco(sum(ord(c) for c in name))
    lit = name.endswith('_lit') or name.endswith('_on') or 'lamp_on' in name
    if part == 'top':
        rect(d, 0, 0, 15, 15, md)
        rect(d, 0, 0, 15, 1, lt); rect(d, 0, 14, 15, 15, dk)
        rect(d, 2, 2, 13, 13, dk)
        rect(d, 3, 3, 12, 12, lt if pname in ('freezer', 'cold_air_turbine', 'frost_lamp', 'brazier') else md)
        if pname in ('freezer',):
            rect(d, 4, 4, 11, 11, ice[1]); rect(d, 6, 6, 9, 9, ice[2]); rect(d, 7, 7, 8, 8, hx('#FFFFFF'))
        elif pname in ('cold_air_turbine', 'cold_air_maker', 'snow_maker', 'ice_placer', 'frost_crystal_grower'):
            for x in range(4, 12, 3):
                rect(d, x, 4, x + 1, 11, dk)
            rect(d, 4, 7, 11, 8, ice[1])
        elif pname in ('brazier', 'incense'):
            rect(d, 4, 4, 11, 11, hx('#3A2E28')); rect(d, 6, 6, 9, 9, hx('#FF8A30') if lit or pname == 'brazier' else ice[1]); d.point((8, 8), fill=hx('#FFE08A') + (255,))
        else:
            rect(d, 5, 5, 10, 10, ice[1]); rect(d, 7, 7, 8, 8, ice[2])
        for (x, y) in [(1, 1), (14, 1), (1, 14), (14, 14)]:
            d.point((x, y), fill=lt + (255,))
    elif part == 'bottom':
        rect(d, 0, 0, 15, 15, dk)
        rect(d, 1, 1, 14, 14, md)
        rect(d, 2, 2, 13, 13, dk)
        rect(d, 4, 4, 11, 11, ice[3])
        rect(d, 5, 5, 10, 10, ice[1])
        for (x, y) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
            rect(d, x, y, x, y, lt)
    elif part == 'front':
        block_tex_side(d, img, dk, md, lt, ac, ice, pname, lit, rnd)
        rect(d, 4, 3, 11, 8, dk)
        rect(d, 5, 4, 10, 7, ice[1] if not lit else ice[2])
        rect(d, 6, 5, 7, 5, ice[2])
        rect(d, 5, 9, 10, 10, ac)
        rect(d, 7, 11, 8, 12, dk)
    else:
        block_tex_side(d, img, dk, md, lt, ac, ice, pname, lit, rnd)
    img.save(os.path.join(BLOCK_TEX, name + '.png'))

def block_tex_side(d, img, dk, md, lt, ac, ice, pname, lit, rnd):
    rect(d, 0, 0, 15, 15, md)
    rect(d, 0, 0, 15, 0, lt); rect(d, 0, 15, 15, 15, dk)
    rect(d, 0, 0, 0, 15, lt); rect(d, 15, 0, 15, 15, dk)
    rect(d, 1, 1, 14, 2, dk)
    rect(d, 1, 13, 14, 14, dk)
    for (x, y) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
        rect(d, x, y, x, y, lt)
    c = 3
    rect(d, 3, 4, 12, 9, dk)
    rect(d, 4, 5, 11, 8, md if rnd[0] % 2 else hx('#C0CCD6'))
    if any(k in pname for k in ('frost', 'cold', 'freezer', 'ice', 'snow', 'crystal', 'turbine', 'lamp', 'aurora')):
        rect(d, 4, 6, 11, 7, ice[1])
        rect(d, 5, 6, 6, 6, ice[2])
        if lit or 'lamp' in pname:
            rect(d, 5, 5, 10, 8, ice[2]); rect(d, 7, 6, 8, 7, hx('#FFFFFF'))
    elif any(k in pname for k in ('brazier', 'fire_still', 'incense', 'firework')):
        rect(d, 4, 6, 11, 7, hx('#F2A040'))
        rect(d, 6, 5, 9, 8, hx('#3A2E28')); rect(d, 7, 6, 8, 7, hx('#FFE08A'))
    else:
        rect(d, 4, 6, 11, 7, ac)
        rect(d, 5, 6, 6, 6, ice[2])
        rect(d, 6, 10, 9, 11, lt)
    rect(d, 3, 11, 12, 11, dk)
    rect(d, 7, 12, 8, 12, ac)

machine_names = ['cold_air_maker', 'freezer', 'cold_air_charger', 'cold_air_turbine', 'snow_maker', 'ice_placer', 'frost_crystal_grower', 'frost_lamp', 'fire_still', 'fermenting_barrel', 'vodka_barrel', 'cocktail_station', 'brazier', 'firework_rack', 'pickle_barrel', 'barrel_tap', 'flower_stand', 'flower_bed_0', 'flower_bed_1', 'flower_bed_2', 'incense', 'incense_lit', 'aurora_beacon', 'aurora_beacon_side_lit', 'aurora_beacon_top_lit', 'aurora_beacon_bottom_lit', 'ice_outpost', 'station_cold_air_port', 'jet_locomotive', 'cold_chain_car', 'refrigerated_container', 'dining_counter', 'drink_cart']
extra_parts = []
for m in ['cold_air_maker', 'freezer', 'cold_air_charger', 'cold_air_turbine', 'snow_maker', 'ice_placer', 'frost_crystal_grower', 'frost_lamp', 'fire_still', 'fermenting_barrel', 'vodka_barrel', 'aurora_beacon', 'ice_outpost', 'station_cold_air_port', 'jet_locomotive', 'cold_chain_car', 'refrigerated_container', 'dining_counter']:
    for suf in ('_side', '_top', '_bottom', '_front', '_side_lit', '_top_lit', '_bottom_lit', '_front_lit', '_lit', '_on', '_off'):
        extra_parts.append(m + suf)
for n in sorted(set(machine_names + extra_parts + ['drink_cart_side', 'drink_cart_top', 'drink_cart_bottom', 'frost_crystal_grower_side', 'frost_crystal_grower_top', 'frost_crystal_grower_bottom', 'ice_placer_bottom', 'snow_maker_bottom', 'cocktail_station_side', 'cocktail_station_top', 'cocktail_station_bottom', 'brazier', 'brazier_top', 'brazier_side', 'brazier_bottom', 'firework_rack_side', 'firework_rack_top', 'firework_rack_bottom', 'pickle_barrel_side', 'pickle_barrel_top', 'pickle_barrel_bottom', 'barrel_tap'])):
    # only generate if file exists or is essential new
    essential = any(n.startswith(k) for k in ('cocktail_station', 'brazier', 'firework_rack', 'pickle_barrel', 'barrel_tap', 'frost_crystal_grower', 'ice_placer', 'snow_maker', 'station_cold_air_port', 'ice_outpost', 'cold_chain_car', 'jet_locomotive', 'refrigerated_container', 'dining_counter', 'drink_cart')) or n in machine_names or os.path.exists(os.path.join(BLOCK_TEX, n + '.png'))
    if essential:
        block_tex(n)

# ---------------- models ----------------
def box(fr, to, texs):
    faces = {}
    for face in ('north', 'east', 'south', 'west', 'up', 'down'):
        if face in texs:
            faces[face] = {'uv': [0, 0, 16, 16], 'texture': texs[face]}
    return {'from': fr, 'to': to, 'faces': faces}

def write_model(name, elements, textures):
    d = {'credit': 'Create Winter Layout', 'textures': textures, 'elements': elements}
    json.dump(d, open(os.path.join(BMODEL, name + '.json'), 'w', encoding='utf-8'), indent=2, ensure_ascii=False)

def alltex(t):
    return {'north': t, 'south': t, 'east': t, 'west': t, 'up': t, 'down': t}

def cts(name, front=False):
    t = {'side': f'create_winter:block/{name}_side', 'top': f'create_winter:block/{name}_top', 'bottom': f'create_winter:block/{name}_bottom'}
    if front:
        t['front'] = f'create_winter:block/{name}_front'
        t['particle'] = t['front']
    else:
        t['particle'] = t['side']
    return t

def machine_model(name, style, front=False):
    t = cts(name, front)
    if front:
        side = {'north': '#front', 'south': '#side', 'east': '#side', 'west': '#side'}
    else:
        side = {'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side'}
    up = dict(side); up['up'] = '#top'; up['down'] = '#bottom'
    els = []
    if style == 'base':
        els.append(box([0, 0, 0], [16, 2, 16], up))
        els.append(box([1, 2, 1], [15, 13, 15], up))
        els.append(box([3, 13, 3], [13, 14, 13], up))
        els.append(box([5, 14, 5], [11, 15, 11], {'north': '#top', 'south': '#top', 'east': '#top', 'west': '#top', 'up': '#top'}))
        els.append(box([7, 15, 7], [9, 16, 9], alltex('#top')))
    elif style == 'tank':
        els.append(box([0, 0, 0], [16, 3, 16], up))
        els.append(box([2, 3, 2], [14, 13, 14], up))
        els.append(box([1, 4, 1], [15, 11, 15], {'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#top', 'down': '#bottom'}))
        els.append(box([6, 13, 6], [10, 14, 10], alltex('#top')))
        els.append(box([7, 14, 7], [9, 16, 9], alltex('#top')))
        els.append(box([13, 5, 6], [15, 7, 10], alltex('#side')))
    elif style == 'turret':
        els.append(box([0, 0, 0], [16, 3, 16], up))
        els.append(box([4, 3, 4], [12, 10, 12], up))
        els.append(box([2, 10, 2], [14, 12, 14], up))
        els.append(box([5, 12, 5], [11, 15, 11], alltex('#side')))
        els.append(box([6, 15, 6], [10, 16, 10], alltex('#top')))
        els.append(box([0, 5, 6], [4, 8, 10], alltex('#side')))
    elif style == 'still':
        els.append(box([0, 0, 0], [16, 2, 16], up))
        els.append(box([2, 2, 2], [14, 10, 14], up))
        els.append(box([4, 10, 4], [12, 13, 12], alltex('#top')))
        els.append(box([6, 13, 6], [10, 15, 10], alltex('#top')))
        els.append(box([11, 6, 0], [14, 9, 6], alltex('#side')))
        els.append(box([13, 4, 2], [15, 10, 4], alltex('#top')))
    return els

models_layout = {
    'cold_air_maker': ('tank', False), 'freezer': ('base', False), 'cold_air_charger': ('turret', False),
    'cold_air_turbine': ('tank', False), 'snow_maker': ('tank', True), 'ice_placer': ('base', True),
    'frost_crystal_grower': ('turret', False), 'fire_still': ('still', False),
    'station_cold_air_port': ('base', False), 'ice_outpost': ('tank', False), 'cold_chain_car': ('base', False),
    'jet_locomotive': ('tank', False), 'refrigerated_container': ('tank', False), 'dining_counter': ('base', False),
    'drink_cart': ('tank', False),
}
for m, (st, fr) in models_layout.items():
    write_model(m, machine_model(m, st, fr), cts(m, fr))

# new machine models
write_model('cocktail_station', [
    box([0, 0, 0], [16, 2, 16], alltex('#bottom')),
    box([1, 2, 1], [15, 11, 15], {'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#top', 'down': '#bottom'}),
    box([0, 11, 0], [16, 13, 16], {'north': '#top', 'south': '#top', 'east': '#top', 'west': '#top', 'up': '#top', 'down': '#side'}),
    box([2, 13, 2], [6, 16, 6], alltex('#top')),
    box([7, 13, 3], [9, 17, 5], alltex('#top')),
    box([10, 13, 9], [14, 16, 13], alltex('#top')),
    box([3, 13, 10], [6, 15, 13], alltex('#side'))
], {'side': 'create_winter:block/cocktail_station_side', 'top': 'create_winter:block/cocktail_station_top', 'bottom': 'create_winter:block/cocktail_station_bottom', 'particle': 'create_winter:block/cocktail_station_side'})

write_model('brazier', [
    box([2, 0, 2], [4, 6, 4], alltex('#side')),
    box([12, 0, 2], [14, 6, 4], alltex('#side')),
    box([2, 0, 12], [4, 6, 14], alltex('#side')),
    box([12, 0, 12], [14, 6, 14], alltex('#side')),
    box([1, 6, 1], [15, 11, 15], {'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#top', 'down': '#bottom'}),
    box([3, 11, 3], [13, 12, 13], alltex('#top'))
], {'side': 'create_winter:block/brazier_side', 'top': 'create_winter:block/brazier_top', 'bottom': 'create_winter:block/brazier_bottom', 'particle': 'create_winter:block/brazier_side'})
write_model('brazier_lit', [
    box([2, 0, 2], [4, 6, 4], alltex('#side')),
    box([12, 0, 2], [14, 6, 4], alltex('#side')),
    box([2, 0, 12], [4, 6, 14], alltex('#side')),
    box([12, 0, 12], [14, 6, 14], alltex('#side')),
    box([1, 6, 1], [15, 11, 15], {'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#top', 'down': '#bottom'}),
    box([3, 11, 3], [13, 12, 13], alltex('#top')),
    box([5, 12, 5], [11, 16, 11], alltex('#top'))
], {'side': 'create_winter:block/brazier_side', 'top': 'create_winter:block/brazier_top', 'bottom': 'create_winter:block/brazier_bottom', 'particle': 'create_winter:block/brazier_side'})

write_model('firework_rack', [
    box([0, 0, 0], [16, 2, 16], alltex('#bottom')),
    box([1, 2, 1], [3, 12, 3], alltex('#side')),
    box([13, 2, 1], [15, 12, 3], alltex('#side')),
    box([1, 2, 13], [3, 12, 15], alltex('#side')),
    box([13, 2, 13], [15, 12, 15], alltex('#side')),
    box([1, 10, 1], [15, 12, 15], {'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#top', 'down': '#bottom'}),
    box([4, 2, 4], [6, 10, 12], alltex('#side')),
    box([8, 2, 4], [10, 10, 12], alltex('#side')),
    box([11, 2, 4], [12, 10, 12], alltex('#side'))
], {'side': 'create_winter:block/firework_rack_side', 'top': 'create_winter:block/firework_rack_top', 'bottom': 'create_winter:block/firework_rack_bottom', 'particle': 'create_winter:block/firework_rack_side'})

write_model('pickle_barrel', [
    box([1, 0, 1], [15, 2, 15], alltex('#bottom')),
    box([1, 2, 1], [15, 12, 15], {'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#top', 'down': '#bottom'}),
    box([0, 4, 0], [16, 5, 16], alltex('#side')),
    box([0, 9, 0], [16, 10, 16], alltex('#side')),
    box([2, 12, 2], [14, 13, 14], alltex('#top')),
    box([6, 13, 6], [10, 14, 10], alltex('#top'))
], {'side': 'create_winter:block/pickle_barrel_side', 'top': 'create_winter:block/pickle_barrel_top', 'bottom': 'create_winter:block/pickle_barrel_bottom', 'particle': 'create_winter:block/pickle_barrel_side'})

write_model('barrel_tap', [
    box([5, 2, 5], [11, 8, 11], alltex('#top')),
    box([6, 4, 2], [10, 7, 5], alltex('#side')),
    box([7, 6, 0], [9, 8, 2], alltex('#bottom')),
    box([7, 0, 5], [9, 2, 7], alltex('#side'))
], {'side': 'create_winter:block/barrel_tap', 'top': 'create_winter:block/barrel_tap', 'bottom': 'create_winter:block/barrel_tap', 'particle': 'create_winter:block/barrel_tap'})

# item models for new block items
for n in ('barrel_tap', 'cocktail_station', 'brazier', 'firework_rack', 'pickle_barrel'):
    json.dump({'parent': f'create_winter:block/{n}'}, open(os.path.join(IMODEL, n + '.json'), 'w', encoding='utf-8'), indent=2)

# blockstates for new blocks
def write_bs(name, obj):
    json.dump(obj, open(os.path.join(BSTATE, name + '.json'), 'w', encoding='utf-8'), indent=2)

write_bs('barrel_tap', {'variants': {
    'facing=north': {'model': 'create_winter:block/barrel_tap', 'y': 0},
    'facing=east': {'model': 'create_winter:block/barrel_tap', 'y': 90},
    'facing=south': {'model': 'create_winter:block/barrel_tap', 'y': 180},
    'facing=west': {'model': 'create_winter:block/barrel_tap', 'y': 270}}})
write_bs('brazier', {'variants': {'lit=false': {'model': 'create_winter:block/brazier'}, 'lit=true': {'model': 'create_winter:block/brazier_lit'}}})
for n in ('cocktail_station', 'firework_rack', 'pickle_barrel'):
    write_bs(n, {'variants': {'': {'model': f'create_winter:block/{n}'}}})

# also blockstate existence check/generation for new blocks done

# ---------------- lang ----------------
zh_add = {
 'block.create_winter.barrel_tap': '酒桶龙头',
 'block.create_winter.cocktail_station': '调酒台',
 'block.create_winter.brazier': '火盆',
 'block.create_winter.firework_rack': '礼花发射架',
 'block.create_winter.pickle_barrel': '腌渍桶',
 'item.create_winter.wine_mug': '木酒杯',
 'item.create_winter.wine_mug.desc': '用酒桶龙头接酒；可重复使用，Shift右键可倒入外骨骼酒壶',
 'item.create_winter.firelighter': '火折子',
 'item.create_winter.firelighter.desc': '右键点燃火盆、熏香与篝火；Shift右键熄灭',
 'item.create_winter.cocktail_aurora': '极光鸡尾酒',
 'item.create_winter.cocktail.desc.0': '冰镇伏特加与花蜜调制，带来极光般的暖意与夜视',
 'item.create_winter.cocktail_flower': '花海鸡尾酒',
 'item.create_winter.cocktail.desc.1': '花香浓郁，恢复生命并留下持久余香',
 'item.create_winter.cocktail_berry': '莓果鸡尾酒',
 'item.create_winter.cocktail.desc.2': '酸甜浆果风味，提升采掘与力量',
 'item.create_winter.iced_tea': '冰镇花茶',
 'item.create_winter.iced_tea.desc': '清爽解酒，饮用后获得抗醉效果',
 'item.create_winter.pickled_snack': '腌渍下酒菜',
 'item.create_winter.pickled_snack.desc': '佐酒小菜，食用后立即解酒并短暂抗醉',
 'item.create_winter.condenser_coil': '冷凝管',
 'item.create_winter.condenser_coil.desc': '安装到蒸馏器上，将酒醪精馏为精馏伏特加',
 'item.create_winter.rectified_vodka': '精馏伏特加',
 'item.create_winter.rectified_vodka.desc': '经冷凝管精馏，暖意与抗寒效果更强',
 'item.create_winter.frost_petal': '霜花瓣',
 'item.create_winter.flame_petal': '焰花瓣',
 'tooltip.create_winter.vodka.flavor.frost': '霜花风味：极寒抗性与迅捷',
 'tooltip.create_winter.vodka.flavor.flame': '焰花风味：灼热抗性与持久暖意',
 'effect.create_winter.hangover': '宿醉',
 'effect.create_winter.sober': '解酒',
 'create_winter.goggles.bed_plants': '花圃：%s / %s 株',
 'create_winter.goggles.bed_growth': '生长进度：%s%%',
 'create_winter.goggles.bed_ready': '已可采收（可用漏斗/机械臂取出）',
 'create_winter.goggles.cocktail': '调酒台材料：%s / 4',
 'create_winter.goggles.rack': '礼花发射架：%s 发',
 'create_winter.goggles.pickle': '腌渍进度：%s%%',
 'create_winter.goggles.coil_on': '冷凝管：已安装（精馏模式）',
 'create_winter.goggles.coil_off': '冷凝管：未安装',
 'message.create_winter.mug_empty': '木酒杯是空的，用酒桶龙头接酒吧',
 'message.create_winter.tap_empty': '相连酒桶里没有酒',
 'message.create_winter.firelighter.use': '用火折子右键方块点火',
}
en_add = {
 'block.create_winter.barrel_tap': 'Barrel Tap',
 'block.create_winter.cocktail_station': 'Cocktail Station',
 'block.create_winter.brazier': 'Brazier',
 'block.create_winter.firework_rack': 'Firework Rack',
 'block.create_winter.pickle_barrel': 'Pickling Barrel',
 'item.create_winter.wine_mug': 'Wooden Mug',
 'item.create_winter.wine_mug.desc': 'Fill from a barrel tap; reusable. Shift-use to pour into exoskeleton flask',
 'item.create_winter.firelighter': 'Firelighter',
 'item.create_winter.firelighter.desc': 'Use to ignite braziers, incense and campfires; Shift-use to extinguish',
 'item.create_winter.cocktail_aurora': 'Aurora Cocktail',
 'item.create_winter.cocktail.desc.0': 'Chilled vodka and nectar; warming and night vision',
 'item.create_winter.cocktail_flower': 'Blossom Cocktail',
 'item.create_winter.cocktail.desc.1': 'Floral and regenerative with lasting fragrance',
 'item.create_winter.cocktail_berry': 'Berry Cocktail',
 'item.create_winter.cocktail.desc.2': 'Sweet berries; improves mining and strength',
 'item.create_winter.iced_tea': 'Iced Flower Tea',
 'item.create_winter.iced_tea.desc': 'Refreshing hangover cure',
 'item.create_winter.pickled_snack': 'Pickled Snack',
 'item.create_winter.pickled_snack.desc': 'Bar snack that cures hangovers',
 'item.create_winter.condenser_coil': 'Condenser Coil',
 'item.create_winter.condenser_coil.desc': 'Install on a Fire Still to distill rectified vodka',
 'item.create_winter.rectified_vodka': 'Rectified Vodka',
 'item.create_winter.rectified_vodka.desc': 'Distilled with a condenser coil; stronger warmth and cold resistance',
 'item.create_winter.frost_petal': 'Frost Petal',
 'item.create_winter.flame_petal': 'Flame Petal',
 'tooltip.create_winter.vodka.flavor.frost': 'Frost flavor: extreme cold resistance and speed',
 'tooltip.create_winter.vodka.flavor.flame': 'Flame flavor: fire resistance and lasting warmth',
 'effect.create_winter.hangover': 'Hangover',
 'effect.create_winter.sober': 'Sober',
 'create_winter.goggles.bed_plants': 'Flower Bed: %s / %s plants',
 'create_winter.goggles.bed_growth': 'Growth: %s%%',
 'create_winter.goggles.bed_ready': 'Harvest ready (hopper / arm extractable)',
 'create_winter.goggles.cocktail': 'Cocktail Station: %s / 4 ingredients',
 'create_winter.goggles.rack': 'Firework Rack: %s tubes',
 'create_winter.goggles.pickle': 'Pickling: %s%%',
 'create_winter.goggles.coil_on': 'Condenser Coil: installed (rectifying)',
 'create_winter.goggles.coil_off': 'Condenser Coil: none',
 'message.create_winter.mug_empty': 'The mug is empty. Fill it from a barrel tap',
 'message.create_winter.tap_empty': 'No vodka in the connected barrel',
 'message.create_winter.firelighter.use': 'Use the firelighter on a block to ignite it',
}
for fn, add in (('zh_cn.json', zh_add), ('en_us.json', en_add)):
    p = os.path.join(ASSET, 'lang', fn)
    d = json.load(open(p, encoding='utf-8'))
    d.update(add)
    json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)

# ---------------- recipes ----------------
def shapeless(name, items, count=1):
    json.dump({'type': 'minecraft:crafting_shapeless', 'ingredients': [{'item': i} for i in items], 'result': {'item': f'create_winter:{name}', 'count': count}}, open(os.path.join(DATA, 'recipes', name + '.json'), 'w', encoding='utf-8'), indent=2)

def shaped(name, pattern, key, count=1):
    json.dump({'type': 'minecraft:crafting_shaped', 'pattern': pattern, 'key': {k: {'item': v} for k, v in key.items()}, 'result': {'item': f'create_winter:{name}', 'count': count}}, open(os.path.join(DATA, 'recipes', name + '.json'), 'w', encoding='utf-8'), indent=2)

shapeless('barrel_tap', ['minecraft:copper_ingot', 'minecraft:copper_ingot', 'minecraft:stick', 'minecraft:iron_nugget'])
shapeless('wine_mug', ['minecraft:glass_pane', 'minecraft:glass_pane', 'minecraft:stick'])
shapeless('firelighter', ['minecraft:paper', 'minecraft:flint', 'minecraft:coal'])
shapeless('pickle_barrel', ['minecraft:barrel', 'minecraft:glass_bottle', 'create_winter:nectar'])
shapeless('condenser_coil', ['minecraft:copper_ingot', 'minecraft:copper_ingot', 'minecraft:glass', 'minecraft:iron_ingot'])
shaped('cocktail_station', [' I ', 'IGI', 'CCC'], {'I': 'minecraft:iron_ingot', 'G': 'minecraft:glass', 'C': 'minecraft:copper_ingot'})
shaped('brazier', ['I I', 'ICI', ' I '], {'I': 'minecraft:iron_ingot', 'C': 'minecraft:coal'})
shaped('firework_rack', ['I I', 'P P', 'PPP'], {'I': 'minecraft:iron_ingot', 'P': 'minecraft:oak_planks'})

# advancements (collection)
adv = {
 'root': ('机械动力：凛冬 · 第二章', '进入凛冬工业的调酒与园艺篇', 'create_winter:flower_bed', None),
 'first_flask': ('第一杯', '品尝任意伏特加', 'create_winter:vodka_bottle', 'root'),
 'cold_tap': ('开龙头', '制作酒桶龙头', 'create_winter:barrel_tap', 'root'),
 'cocktail_master': ('调酒大师', '调制极光鸡尾酒', 'create_winter:cocktail_aurora', 'cold_tap'),
 'floral_cure': ('解酒良方', '制作冰镇花茶或腌渍下酒菜', 'create_winter:iced_tea', 'first_flask'),
 'rectified': ('精馏工艺', '获得精馏伏特加', 'create_winter:rectified_vodka', 'first_flask'),
}
os.makedirs(os.path.join(DATA, 'advancements'), exist_ok=True)
for k, (title, desc, item, parent) in adv.items():
    d = {
      'display': {'icon': {'item': item}, 'title': {'translate': f'advancements.create_winter.{k}.title', 'fallback': title}, 'description': {'translate': f'advancements.create_winter.{k}.description', 'fallback': desc},
                  'frame': 'task' if parent else 'goal', 'background': 'minecraft:textures/block/blue_ice.png' if not parent else 'minecraft:textures/gui/advancements/backgrounds/stone.png',
                  'show_toast': True, 'announce_to_chat': True, 'hidden': False},
      'criteria': {'has': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': [item]}]}}},
      'requirements': [['has']]
    }
    if parent: d['parent'] = f'create_winter:{parent}'
    else: d['display'].pop('background')
    json.dump(d, open(os.path.join(DATA, 'advancements', k + '.json'), 'w', encoding='utf-8'), indent=2)
# add advancement lang
for fn, add in (('zh_cn.json', {}), ('en_us.json', {})):
    p = os.path.join(ASSET, 'lang', fn)
    d = json.load(open(p, encoding='utf-8'))
    for k, (title, desc, item, parent) in adv.items():
        if fn == 'zh_cn.json':
            d[f'advancements.create_winter.{k}.title'] = title
            d[f'advancements.create_winter.{k}.description'] = desc
        else:
            d[f'advancements.create_winter.{k}.title'] = title
            d[f'advancements.create_winter.{k}.description'] = desc
    json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)

print('done items', len(existing_items), 'new', len(new_item_only))