# -*- coding: utf-8 -*-
"""Generates the datapack that builds the Pivomod test arena.

Run: python testbench/generate.py
The generated datapack is written to testbench/pivomod_testbench.
"""
import json
import os

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "pivomod_testbench")
G = -61  # top ground block of the superflat world
Y = -60  # standing block layer (machines, signs, chests)

cmds = []


def c(line):
    cmds.append(line)


def sign(x, z, y, rotation, lines):
    assert len(lines) == 4
    msgs = ",".join("'" + json.dumps({"text": line}, ensure_ascii=False) + "'" for line in lines)
    c(f'setblock {x} {y} {z} minecraft:oak_sign[rotation={rotation}]{{front_text:{{messages:[{msgs}]}}}}')


def chest(x, z, items):
    c(f"setblock {x} {Y} {z} minecraft:chest[facing=south]")
    for i, (item, count) in enumerate(items):
        if count and count > 1:
            c(f"item replace block {x} {Y} {z} container.{i} with {item} {count}")
        else:
            c(f"item replace block {x} {Y} {z} container.{i} with {item}")


# Multiblock footprints of the machines in their north-facing orientation:
# (width along +x, depth along +z) relative to the controller cell.
MACHINE_FOOTPRINTS = {
    "malthouse": (2, 2),
    "mill": (2, 1),
    "mash_tun": (2, 2),
    "kettle": (2, 2),
    "fermenter": (2, 2),
    "bottling_table": (2, 1),
}


def machine(x, y, z, kind, facing="north"):
    width, depth = MACHINE_FOOTPRINTS[kind]
    cells = []
    for dz in range(depth):
        for dx in range(width):
            cells.append((dx, dz))
    # Controller is part=0 at the station cell; the rest of the footprint extends +x/+z
    # (for facing=north). The blockstate rotation matches the game's 2x2/2x1 models.
    c(f"setblock {x} {y} {z} pivomod:{kind}[facing={facing},lit=false,part=0]")
    for part, (dx, dz) in enumerate(cells[1:], start=1):
        c(f"setblock {x + dx} {y} {z + dz} pivomod:{kind}[facing={facing},lit=false,part={part}]")


def station(x, z, kind, title, lines, items, facing_south=True):
    rotation = 0 if facing_south else 8
    sign(x - 2, z, Y, rotation, [title] + lines)
    if kind == "crafting":
        c(f"setblock {x} {Y} {z} minecraft:crafting_table")
    elif kind != "none":
        machine(x, Y, z, kind)
    chest(x + 2, z, items)


# --- item helpers -----------------------------------------------------------
def beer(style, count=1, spice=None, item="beer_bottle"):
    comps = [f'pivomod:beer_data={{style:"pivomod:{style}"' + (",volume:250" if item == "beer_glass" else "") + "}"]
    if spice:
        comps.append(f'pivomod:beer_spice="pivomod:{spice}"')
    suffix = "[" + ",".join(comps) + "]"
    return (f"pivomod:{item}{suffix}", count)


def wort(grain="malt"):
    return (f'pivomod:wort_bucket[pivomod:wort_data={{grains:{{"pivomod:{grain}":1}}}}]', 1)


def hopped(early=1, late=1, spice=None, grain="malt"):
    parts = [f'grains:{{"pivomod:{grain}":1}}']
    if early:
        parts.append(f'early_hops:{{"pivomod:hops":{early}}}')
    if late:
        parts.append(f'late_hops:{{"pivomod:hops":{late}}}')
    if spice:
        parts.append(f'spices:{{"pivomod:{spice}":1}}')
    return (f'pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={{{",".join(parts)}}}]', 1)


def green(bottom=False, juice=False, spoiled=False, early=1, late=1, spice=None, grain="malt"):
    wp = [f'grains:{{"pivomod:{grain}":1}}']
    if early:
        wp.append(f'early_hops:{{"pivomod:hops":{early}}}')
    if late:
        wp.append(f'late_hops:{{"pivomod:hops":{late}}}')
    if spice:
        wp.append(f'spices:{{"pivomod:{spice}":1}}')
    parts = [f'wort:{{{",".join(wp)}}}', f"bottom_fermentation:{1 if bottom else 0}b",
             f"orange_juice:{1 if juice else 0}b"]
    if spoiled:
        parts.append("spoiled:1b")
    return (f'pivomod:green_beer_bucket[pivomod:green_beer_data={{{",".join(parts)}}}]', 1)


def orange_juice(count=1):
    return ("pivomod:orange_juice", count)


# ============================================================================
# 1. Reset area: clear everything above the ground and restore grass
# ============================================================================
for y in range(Y, Y + 19):
    c(f"fill -36 {y} -30 36 {y} 30 minecraft:air")
c("fill -36 -61 -30 36 -61 30 minecraft:grass_block")
c("execute positioned 0 -60 0 run kill @e[type=minecraft:item,distance=..80]")

# ============================================================================
# 2. Floors and paths (ground y = -61)
# ============================================================================
# central plaza
c(f"fill -6 -61 -6 6 -61 6 minecraft:stone_bricks")
c(f"fill -5 -61 -5 5 -61 5 minecraft:polished_andesite")
c(f"setblock 0 -61 0 minecraft:gold_block")
for x, z in [(-4, -4), (4, -4), (-4, 4), (4, 4)]:
    c(f"setblock {x} -61 {z} minecraft:sea_lantern")
# kiosk pad
c("fill -18 -61 -5 18 -61 -3 minecraft:stone_bricks")
# promenades
c("fill -28 -61 -10 28 -61 -7 minecraft:polished_andesite")
c("fill -28 -61 7 28 -61 10 minecraft:polished_andesite")
# back paths
c("fill -30 -61 -15 30 -61 -14 minecraft:stone_bricks")
c("fill -30 -61 14 30 -61 15 minecraft:stone_bricks")
# station pads (north z=-12: pads 11..13? north pads z -13..-11; south pads z 11..13)
for x in (-21, -7, 7, 21):
    c(f"fill {x-2} -61 -13 {x+2} -61 -11 minecraft:stone_bricks")
    c(f"fill {x-2} -61 11 {x+2} -61 13 minecraft:stone_bricks")
# embedded lights along promenades and paths
for x in (-28, -14, 0, 14, 28):
    c(f"setblock {x} -61 -8 minecraft:sea_lantern")
    c(f"setblock {x} -61 8 minecraft:sea_lantern")
for x in (-20, 0, 20):
    c(f"setblock {x} -61 -14 minecraft:sea_lantern")
    c(f"setblock {x} -61 15 minecraft:sea_lantern")

# ============================================================================
# 3. Control kiosks along the north edge of the plaza
# ============================================================================
# command block at z=-5, standing sign on top at y=-59 (facing south), wall button at z=-4
KIOSKS = [
    (-16, "ВЕСНА", "season set mid_spring", "сезон: весна", "трава и тепло"),
    (-12, "ЛЕТО", "season set mid_summer", "сезон: лето", "жара и рост культур"),
    (-8, "ОСЕНЬ", "season set mid_autumn", "сезон: осень", "сбор урожая"),
    (-4, "ЗИМА", "season set mid_winter", "сезон: зима", "мороз и теплица"),
    (0, "ДЕНЬ", "time set day", "время 1000", "солнечный день"),
    (4, "НОЧЬ", "time set midnight", "время 18000", "тёмная ночь"),
    (8, "ЯСНО", "weather clear", "без осадков", "ясная погода"),
    (12, "ДОЖДЬ", "weather rain", "дождь: −3 °C", "проверка осадков"),
    (16, "СБРОС", "function pivomod_testbench:build", "сброс полигона", "пересобрать всё"),
]
for x, title, command, line2, note in KIOSKS:
    c(f'setblock {x} {Y} -5 minecraft:command_block[facing=south]{{Command:"{command}"}}')
    sign(x, -5, -59, 0, [title, line2, note, ""])
    c(f"setblock {x} {Y} -4 minecraft:oak_button[face=wall,facing=south]")

# ============================================================================
# 4. North row: malt house, mill, mash tun, kettle (z = -12)
# ============================================================================
station(-21, -12, "malthouse", "СОЛОДОВНЯ", [
    "Режим: Светлый,",
    "Тёмный, Жжёный",
    "Ячмень + вода + уголь",
], [
    ("pivomod:barley", 16),
    ("minecraft:water_bucket", 1),
    ("minecraft:water_bucket", 1),
    ("minecraft:water_bucket", 1),
    ("minecraft:coal", 16),
])

station(-7, -12, "mill", "МЕЛЬНИЦА", [
    "Любой солод →",
    "дроблёный солод",
    "3 сек, без топлива",
], [
    ("pivomod:malt", 8),
    ("pivomod:dark_malt", 8),
    ("pivomod:roasted_malt", 8),
])

station(7, -12, "mash_tun", "ЗАТОРНИК", [
    "Солод + вода + уголь",
    "Сам нагреется до 60 °C",
    "Сам осахарит и отфильтрует",
], [
    ("pivomod:crushed_malt", 8),
    ("pivomod:crushed_dark_malt", 8),
    ("pivomod:crushed_roasted_malt", 8),
    ("minecraft:water_bucket", 1),
    ("minecraft:water_bucket", 1),
    ("minecraft:water_bucket", 1),
    ("minecraft:coal", 16),
])

station(21, -12, "kettle", "КОТЁЛ", [
    "Сусло + топливо",
    "2 шишки — эль/лагер",
    "3 шишки — IPA; специя",
], [
    wort("malt"), wort("malt"), wort("malt"),
    wort("roasted_malt"), wort("roasted_malt"), wort("dark_malt"),
    ("pivomod:hops", 16),
    ("pivomod:coriander", 4),
    ("pivomod:orange_peel", 4),
    ("pivomod:juniper_berries", 4),
    ("minecraft:coal", 16),
])

# ============================================================================
# 5. South row: fermenter, bottling, crafting, tasting (z = 12)
# ============================================================================
station(-21, 12, "fermenter", "ФЕРМЕНТЕР", [
    "Дрожжи сверху — эль,",
    "снизу — лагер",
    "Сок → апельсиновое",
], [
    hopped(1, 1), hopped(1, 1),
    hopped(2, 1),                      # IPA
    hopped(1, 1, grain="roasted_malt"), # stout
    hopped(0, 0),                      # home brew
    hopped(1, 1, grain="dark_malt"),   # dark home brew
    hopped(1, 1, spice="coriander"),   # spiced pale ale
    hopped(1, 1, spice="juniper_berries", grain="roasted_malt"),  # juniper stout
    ("pivomod:ale_yeast", 8),
    orange_juice(4),
    ("pivomod:empty_bottle", 4),
])

station(-7, 12, "bottling_table", "СТОЛ РОЗЛИВА", [
    "Молодое + сахар",
    "+ 2 пустые бутылки",
    "Зреет 1,5 дня",
], [
    green(), green(),
    green(bottom=True),
    green(early=2, late=1),            # IPA
    green(grain="roasted_malt"),       # stout
    green(juice=True),                 # orange top
    green(bottom=True, juice=True),    # orange bottom
    green(spoiled=True),               # spoiled
    green(spice="coriander"),          # spiced pale ale
    green(juice=True, spice="orange_peel"),  # spiced orange beer
    green(early=0, late=0),            # home brew
    ("minecraft:sugar", 16),
    ("pivomod:empty_bottle", 16),
])

station(7, 12, "crafting", "ВЕРСТАК", [
    "5 апельсинов + бутылка",
    "= сок + 3 цедры",
    "Радлер: эль/лагер+сок",
], [
    ("pivomod:orange", 16),
    orange_juice(4),
    ("pivomod:empty_bottle", 8),
    ("pivomod:empty_glass", 8),
    beer("pale_ale", 4),
    beer("pale_lager", 2),
    beer("pale_ale", 1, spice="coriander"),
    beer("stout", 1),
    beer("ipa", 1),                    # should not work for radler
    ("pivomod:orange_sapling", 2),
    ("minecraft:sugar", 8),
])

station(21, 12, "none", "ДЕГУСТАЦИЯ", [
    "Готовые сорта и специи",
    "ПКМ — глоток, Shift — залп",
    "Бокал — перелив 250 мл",
], [
    beer("pale_ale", 2),
    beer("pale_lager", 2),
    beer("ipa", 2),
    beer("stout", 2),
    beer("orange_beer", 2),
    beer("radler", 2),
    beer("homebrew", 1),
    beer("spoiled", 1),
    beer("pale_ale", 1, spice="coriander"),
    beer("ipa", 1, spice="orange_peel"),
    beer("stout", 1, spice="juniper_berries"),
    beer("orange_beer", 1, spice="orange_peel"),
    beer("pale_ale", 1, item="beer_glass"),
    beer("stout", 1, item="beer_glass"),
    ("pivomod:empty_glass", 4),
    ("pivomod:empty_bottle", 4),
    orange_juice(2),
    ("minecraft:milk_bucket", 1),
])

# ============================================================================
# 6. Starter chest and sign on the plaza (west side)
# ============================================================================
chest(-4, 2, [
    ("pivomod:brewers_book", 1),
    ("pivomod:thermometer", 1),
    ("pivomod:heat_lamp", 4),
    ("pivomod:orange_sapling", 2),
    ("pivomod:barley_seeds", 8),
    ("pivomod:hop_rhizome", 4),
    ("pivomod:hop_seeds", 16),
    ("minecraft:bone_meal", 16),
    ("pivomod:empty_bottle", 8),
    ("pivomod:empty_glass", 4),
    ("pivomod:orange", 8),
])
sign(-4, 0, Y, 0, ["СТАРТ", "Книга, термометр,", "лампы, семена, саженцы", "Пульт: сезоны и сброс"])

# ============================================================================
# 7. Climate bays (north, z = -16..-25)
# ============================================================================
# --- cold bay (packed ice floor with blue ice patches) x -24..-9, z -24..-16
c("fill -24 -61 -24 -9 -61 -16 minecraft:packed_ice")
for x in range(-24, -8):
    for z in range(-24, -15):
        if (x + z) % 3 == 0:
            c(f"setblock {x} -61 {z} minecraft:blue_ice")
# cold mash tun
station(-20, -20, "mash_tun", "ХОЛОД: ЗАТОРНИК", [
    "Лёд вокруг — мороз",
    "Заторник сам",
    "нагреется и сварит",
], [
    ("pivomod:crushed_malt", 4),
    ("pivomod:crushed_roasted_malt", 4),
    ("minecraft:water_bucket", 1),
    ("minecraft:water_bucket", 1),
    ("minecraft:coal", 8),
], facing_south=True)
# cold fermenter
station(-13, -20, "fermenter", "ХОЛОД: ФЕРМЕНТЕР", [
    "Ферментер работает",
    "в любом климате",
    "Температура не важна",
], [
    hopped(1, 1), hopped(1, 1),
    ("pivomod:ale_yeast", 4),
], facing_south=True)

# --- hot bay: stone floor, magma ring, sunken lava pool under glass, campfires
c("fill 8 -61 -26 18 -61 -15 minecraft:stone_bricks")
# magma ring (Chebyshev distance 3 around 13,-20) at floor level
for x in range(10, 17):
    for z in range(-23, -16):
        if max(abs(x - 13), abs(z + 20)) == 3:
            c(f"setblock {x} -61 {z} minecraft:magma_block")
# sunken lava pool x 11..15 z -25..-24 at floor, covered by glass at y=-60
for x in range(11, 16):
    for z in (-25, -24):
        c(f"setblock {x} -61 {z} minecraft:lava[level=0]")
        c(f"setblock {x} {Y} {z} minecraft:glass")
# lit campfires at corners
for x, z in [(9, -23), (17, -23), (9, -17), (17, -17)]:
    c(f"setblock {x} {Y} {z} minecraft:campfire[lit=true]")
# hot fermenter
station(13, -20, "fermenter", "ЖАРА: ФЕРМЕНТЕР", [
    "Жара: сосуд >30 °C",
    "Через 100 с — скиснет",
    "Проверьте скисание",
], [
    hopped(1, 1), hopped(1, 1),
    hopped(1, 1, grain="roasted_malt"),
    ("pivomod:ale_yeast", 4),
], facing_south=True)
sign(13, -16, Y, 8, ["ОСТОРОЖНО", "магма и лава", "обжигают!", "не наступайте"])

# ============================================================================
# 8. Greenhouse (x -32..-16, z 17..25) and orchard (x 10..31, z 17..27)
# ============================================================================
# greenhouse floor frame and pillars
c("fill -32 -61 17 -16 -61 25 minecraft:stone_bricks")
for x, z in [(-32, 17), (-16, 17), (-32, 25), (-16, 25), (-32, 21), (-16, 21)]:
    c(f"fill {x} -60 {z} {x} -57 {z} minecraft:stone_bricks")
c("fill -32 -56 17 -16 -56 25 minecraft:glass")
# farms: left barley plot x -31..-25, right hop plot x -23..-17, water channels x=-28 and -20
for x in list(range(-31, -24)) + list(range(-23, -16)):
    for z in range(19, 24):
        if x in (-28, -20):
            c(f"setblock {x} -61 {z} minecraft:water[level=0]")
        else:
            c(f"setblock {x} -61 {z} minecraft:farmland[moisture=7]")
            crop = "barley_crop" if x < -24 else "hop_crop"
            c(f"setblock {x} {Y} {z} pivomod:{crop}[age=7]")
# heat lamps hanging from the glass ceiling above the plots: crops near one lamp get
# quality 1, between two lamps quality 2 (lamp at y=-57 is 3 blocks above the crops at y=-60)
for lx, lz in [(-30, 21), (-25, 21), (-22, 21), (-17, 21)]:
    c(f"setblock {lx} -57 {lz} pivomod:heat_lamp[facing=down]")
sign(-24, 16, Y, 8, ["ТЕПЛИЦА", "Грядки ячменя и хмеля", "Лампы: рост x2-x3, качество", "Крыша: рост зимой"])

# orchard: orange trees with the same rounded layered crown as OrangeTreeFeature
def orange_tree(cx, cz, variant=0):
    for y in range(Y, Y + 5):
        c(f"setblock {cx} {y} {cz} pivomod:orange_log[axis=y]")
    top = Y + 4

    def leaf(dx, y, dz):
        c(f"setblock {cx+dx} {y} {cz+dz} pivomod:orange_leaves[persistent=true]")

    # wide rounded crown: three 5x5 layers with clipped corners and a few loose edge leaves
    for layer_dy in (-2, -1, 0):
        y = top + layer_dy
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                if dx == 0 and dz == 0 and y <= top:
                    continue
                if abs(dx) == 2 and abs(dz) == 2:
                    continue
                if (abs(dx) == 2 or abs(dz) == 2) and ((dx * 3 + dz * 5 + layer_dy * 7 + variant * 11) % 13 == 0):
                    continue
                leaf(dx, y, dz)
    # 3x3 upper layer with clipped corners
    for dx in range(-1, 2):
        for dz in range(-1, 2):
            if abs(dx) == 1 and abs(dz) == 1 and (dx + dz + variant) % 2 == 0:
                continue
            leaf(dx, top + 1, dz)
    # rounded cap: plus shape plus one diagonal on even variants
    for dx, dz in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)]:
        leaf(dx, top + 2, dz)
    if variant % 2 == 0:
        dx, dz = [(1, 1), (-1, -1), (1, -1), (-1, 1)][variant % 4]
        leaf(dx, top + 2, dz)

for i, (cx, cz) in enumerate([(12, 20), (19, 20), (26, 20), (15, 25), (22, 25)]):
    orange_tree(cx, cz, i)
c(f"setblock 30 {Y} 25 pivomod:orange_sapling")
# juniper bushes east of the orchard: right-click to pick berries, they regrow over time
for bx, bz in [(34, 19), (34, 22), (34, 25)]:
    c(f"setblock {bx} {Y} {bz} pivomod:juniper_bush[berries=true]")
sign(18, 16, Y, 8, ["АПЕЛЬСИНОВАЯ РОЩА", "Ломайте листву:", "апельсины и саженцы", "5 апельсинов + бутылка"])
# spare heat lamps on the south path: two standing on the ground, one on a wall, one
# hanging from a ceiling block, so all mounting orientations can be tried right away
for lx in (-12, -6):
    c(f"setblock {lx} {Y} 15 pivomod:heat_lamp[facing=up]")
c(f"setblock -10 {Y} 16 minecraft:stone_bricks")
c(f"setblock -10 {Y} 15 pivomod:heat_lamp[facing=north]")
c(f"setblock 4 {Y + 1} 15 minecraft:stone")
c(f"setblock 4 {Y} 15 pivomod:heat_lamp[facing=down]")

# ============================================================================
# 9. World setup
# ============================================================================
c("gamerule doFireTick false")
c("gamerule doMobSpawning false")
c("time set day")
c("weather clear")
c("season set mid_spring")
c("setworldspawn 0 -60 0")
c("scoreboard players set #built pivomod_tb 1")
c("say Pivomod test arena is ready")

# ============================================================================
# Write datapack
# ============================================================================
os.makedirs(os.path.join(OUT, "data", "minecraft", "tags", "function"), exist_ok=True)
os.makedirs(os.path.join(OUT, "data", "pivomod_testbench", "function"), exist_ok=True)

def write(path, text):
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)

write(os.path.join(OUT, "pack.mcmeta"), json.dumps({
    "pack": {"pack_format": 48, "description": "Pivomod test arena builder"}
}, ensure_ascii=False, indent=2) + "\n")
write(os.path.join(OUT, "data", "minecraft", "tags", "function", "load.json"), json.dumps({
    "values": ["pivomod_testbench:load"]
}, indent=2) + "\n")
write(os.path.join(OUT, "data", "pivomod_testbench", "function", "load.mcfunction"), "\n".join([
    "scoreboard objectives add pivomod_tb dummy",
    "execute unless score #built pivomod_tb matches 1 run function pivomod_testbench:build",
]) + "\n")
write(os.path.join(OUT, "data", "pivomod_testbench", "function", "build.mcfunction"), "\n".join(cmds) + "\n")

print(f"generated {len(cmds)} commands -> {OUT}")
