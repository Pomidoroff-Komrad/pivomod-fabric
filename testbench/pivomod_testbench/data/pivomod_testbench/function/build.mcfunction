fill -36 -60 -30 36 -60 30 minecraft:air
fill -36 -59 -30 36 -59 30 minecraft:air
fill -36 -58 -30 36 -58 30 minecraft:air
fill -36 -57 -30 36 -57 30 minecraft:air
fill -36 -56 -30 36 -56 30 minecraft:air
fill -36 -55 -30 36 -55 30 minecraft:air
fill -36 -54 -30 36 -54 30 minecraft:air
fill -36 -53 -30 36 -53 30 minecraft:air
fill -36 -52 -30 36 -52 30 minecraft:air
fill -36 -51 -30 36 -51 30 minecraft:air
fill -36 -50 -30 36 -50 30 minecraft:air
fill -36 -49 -30 36 -49 30 minecraft:air
fill -36 -48 -30 36 -48 30 minecraft:air
fill -36 -47 -30 36 -47 30 minecraft:air
fill -36 -46 -30 36 -46 30 minecraft:air
fill -36 -45 -30 36 -45 30 minecraft:air
fill -36 -44 -30 36 -44 30 minecraft:air
fill -36 -43 -30 36 -43 30 minecraft:air
fill -36 -42 -30 36 -42 30 minecraft:air
fill -36 -61 -30 36 -61 30 minecraft:grass_block
execute positioned 0 -60 0 run kill @e[type=minecraft:item,distance=..80]
fill -6 -61 -6 6 -61 6 minecraft:stone_bricks
fill -5 -61 -5 5 -61 5 minecraft:polished_andesite
setblock 0 -61 0 minecraft:gold_block
setblock -4 -61 -4 minecraft:sea_lantern
setblock 4 -61 -4 minecraft:sea_lantern
setblock -4 -61 4 minecraft:sea_lantern
setblock 4 -61 4 minecraft:sea_lantern
fill -18 -61 -5 18 -61 -3 minecraft:stone_bricks
fill -28 -61 -10 28 -61 -7 minecraft:polished_andesite
fill -28 -61 7 28 -61 10 minecraft:polished_andesite
fill -30 -61 -15 30 -61 -14 minecraft:stone_bricks
fill -30 -61 14 30 -61 15 minecraft:stone_bricks
fill -23 -61 -13 -19 -61 -11 minecraft:stone_bricks
fill -23 -61 11 -19 -61 13 minecraft:stone_bricks
fill -9 -61 -13 -5 -61 -11 minecraft:stone_bricks
fill -9 -61 11 -5 -61 13 minecraft:stone_bricks
fill 5 -61 -13 9 -61 -11 minecraft:stone_bricks
fill 5 -61 11 9 -61 13 minecraft:stone_bricks
fill 19 -61 -13 23 -61 -11 minecraft:stone_bricks
fill 19 -61 11 23 -61 13 minecraft:stone_bricks
setblock -28 -61 -8 minecraft:sea_lantern
setblock -28 -61 8 minecraft:sea_lantern
setblock -14 -61 -8 minecraft:sea_lantern
setblock -14 -61 8 minecraft:sea_lantern
setblock 0 -61 -8 minecraft:sea_lantern
setblock 0 -61 8 minecraft:sea_lantern
setblock 14 -61 -8 minecraft:sea_lantern
setblock 14 -61 8 minecraft:sea_lantern
setblock 28 -61 -8 minecraft:sea_lantern
setblock 28 -61 8 minecraft:sea_lantern
setblock -20 -61 -14 minecraft:sea_lantern
setblock -20 -61 15 minecraft:sea_lantern
setblock 0 -61 -14 minecraft:sea_lantern
setblock 0 -61 15 minecraft:sea_lantern
setblock 20 -61 -14 minecraft:sea_lantern
setblock 20 -61 15 minecraft:sea_lantern
setblock -16 -60 -5 minecraft:command_block[facing=south]{Command:"season set mid_spring"}
setblock -16 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ВЕСНА"}','{"text": "сезон: весна"}','{"text": "трава и тепло"}','{"text": ""}']}}
setblock -16 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock -12 -60 -5 minecraft:command_block[facing=south]{Command:"season set mid_summer"}
setblock -12 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ЛЕТО"}','{"text": "сезон: лето"}','{"text": "жара и рост культур"}','{"text": ""}']}}
setblock -12 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock -8 -60 -5 minecraft:command_block[facing=south]{Command:"season set mid_autumn"}
setblock -8 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ОСЕНЬ"}','{"text": "сезон: осень"}','{"text": "сбор урожая"}','{"text": ""}']}}
setblock -8 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock -4 -60 -5 minecraft:command_block[facing=south]{Command:"season set mid_winter"}
setblock -4 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ЗИМА"}','{"text": "сезон: зима"}','{"text": "мороз и теплица"}','{"text": ""}']}}
setblock -4 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock 0 -60 -5 minecraft:command_block[facing=south]{Command:"time set day"}
setblock 0 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ДЕНЬ"}','{"text": "время 1000"}','{"text": "солнечный день"}','{"text": ""}']}}
setblock 0 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock 4 -60 -5 minecraft:command_block[facing=south]{Command:"time set midnight"}
setblock 4 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "НОЧЬ"}','{"text": "время 18000"}','{"text": "тёмная ночь"}','{"text": ""}']}}
setblock 4 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock 8 -60 -5 minecraft:command_block[facing=south]{Command:"weather clear"}
setblock 8 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ЯСНО"}','{"text": "без осадков"}','{"text": "ясная погода"}','{"text": ""}']}}
setblock 8 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock 12 -60 -5 minecraft:command_block[facing=south]{Command:"weather rain"}
setblock 12 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ДОЖДЬ"}','{"text": "дождь: −3 °C"}','{"text": "проверка осадков"}','{"text": ""}']}}
setblock 12 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock 16 -60 -5 minecraft:command_block[facing=south]{Command:"function pivomod_testbench:build"}
setblock 16 -59 -5 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "СБРОС"}','{"text": "сброс полигона"}','{"text": "пересобрать всё"}','{"text": ""}']}}
setblock 16 -60 -4 minecraft:oak_button[face=wall,facing=south]
setblock -23 -60 -12 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "СОЛОДОВНЯ"}','{"text": "Режим: Светлый,"}','{"text": "Тёмный, Жжёный"}','{"text": "Ячмень + вода + уголь"}']}}
setblock -21 -60 -12 pivomod:malthouse[facing=north,lit=false,part=0]
setblock -20 -60 -12 pivomod:malthouse[facing=north,lit=false,part=1]
setblock -21 -60 -11 pivomod:malthouse[facing=north,lit=false,part=2]
setblock -20 -60 -11 pivomod:malthouse[facing=north,lit=false,part=3]
setblock -19 -60 -12 minecraft:chest[facing=south]
item replace block -19 -60 -12 container.0 with pivomod:barley 16
item replace block -19 -60 -12 container.1 with minecraft:water_bucket
item replace block -19 -60 -12 container.2 with minecraft:water_bucket
item replace block -19 -60 -12 container.3 with minecraft:water_bucket
item replace block -19 -60 -12 container.4 with minecraft:coal 16
setblock -9 -60 -12 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "МЕЛЬНИЦА"}','{"text": "Любой солод →"}','{"text": "дроблёный солод"}','{"text": "3 сек, без топлива"}']}}
setblock -7 -60 -12 pivomod:mill[facing=north,lit=false,part=0]
setblock -6 -60 -12 pivomod:mill[facing=north,lit=false,part=1]
setblock -5 -60 -12 minecraft:chest[facing=south]
item replace block -5 -60 -12 container.0 with pivomod:malt 8
item replace block -5 -60 -12 container.1 with pivomod:dark_malt 8
item replace block -5 -60 -12 container.2 with pivomod:roasted_malt 8
setblock 5 -60 -12 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ЗАТОРНИК"}','{"text": "Солод + вода + уголь"}','{"text": "Сам нагреется до 60 °C"}','{"text": "Сам осахарит и отфильтрует"}']}}
setblock 7 -60 -12 pivomod:mash_tun[facing=north,lit=false,part=0]
setblock 8 -60 -12 pivomod:mash_tun[facing=north,lit=false,part=1]
setblock 7 -60 -11 pivomod:mash_tun[facing=north,lit=false,part=2]
setblock 8 -60 -11 pivomod:mash_tun[facing=north,lit=false,part=3]
setblock 9 -60 -12 minecraft:chest[facing=south]
item replace block 9 -60 -12 container.0 with pivomod:crushed_malt 8
item replace block 9 -60 -12 container.1 with pivomod:crushed_dark_malt 8
item replace block 9 -60 -12 container.2 with pivomod:crushed_roasted_malt 8
item replace block 9 -60 -12 container.3 with minecraft:water_bucket
item replace block 9 -60 -12 container.4 with minecraft:water_bucket
item replace block 9 -60 -12 container.5 with minecraft:water_bucket
item replace block 9 -60 -12 container.6 with minecraft:coal 16
setblock 19 -60 -12 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "КОТЁЛ"}','{"text": "Сусло + топливо"}','{"text": "2 шишки — эль/лагер"}','{"text": "3 шишки — IPA; специя"}']}}
setblock 21 -60 -12 pivomod:kettle[facing=north,lit=false,part=0]
setblock 22 -60 -12 pivomod:kettle[facing=north,lit=false,part=1]
setblock 21 -60 -11 pivomod:kettle[facing=north,lit=false,part=2]
setblock 22 -60 -11 pivomod:kettle[facing=north,lit=false,part=3]
setblock 23 -60 -12 minecraft:chest[facing=south]
item replace block 23 -60 -12 container.0 with pivomod:wort_bucket[pivomod:wort_data={grains:{"pivomod:malt":1}}]
item replace block 23 -60 -12 container.1 with pivomod:wort_bucket[pivomod:wort_data={grains:{"pivomod:malt":1}}]
item replace block 23 -60 -12 container.2 with pivomod:wort_bucket[pivomod:wort_data={grains:{"pivomod:malt":1}}]
item replace block 23 -60 -12 container.3 with pivomod:wort_bucket[pivomod:wort_data={grains:{"pivomod:roasted_malt":1}}]
item replace block 23 -60 -12 container.4 with pivomod:wort_bucket[pivomod:wort_data={grains:{"pivomod:roasted_malt":1}}]
item replace block 23 -60 -12 container.5 with pivomod:wort_bucket[pivomod:wort_data={grains:{"pivomod:dark_malt":1}}]
item replace block 23 -60 -12 container.6 with pivomod:hops 16
item replace block 23 -60 -12 container.7 with pivomod:coriander 4
item replace block 23 -60 -12 container.8 with pivomod:orange_peel 4
item replace block 23 -60 -12 container.9 with pivomod:juniper_berries 4
item replace block 23 -60 -12 container.10 with minecraft:coal 16
setblock -23 -60 12 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ФЕРМЕНТЕР"}','{"text": "Дрожжи сверху — эль,"}','{"text": "снизу — лагер"}','{"text": "Сок → апельсиновое"}']}}
setblock -21 -60 12 pivomod:fermenter[facing=north,lit=false,part=0]
setblock -20 -60 12 pivomod:fermenter[facing=north,lit=false,part=1]
setblock -21 -60 13 pivomod:fermenter[facing=north,lit=false,part=2]
setblock -20 -60 13 pivomod:fermenter[facing=north,lit=false,part=3]
setblock -19 -60 12 minecraft:chest[facing=south]
item replace block -19 -60 12 container.0 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block -19 -60 12 container.1 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block -19 -60 12 container.2 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":2},late_hops:{"pivomod:hops":1}}]
item replace block -19 -60 12 container.3 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:roasted_malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block -19 -60 12 container.4 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1}}]
item replace block -19 -60 12 container.5 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:dark_malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block -19 -60 12 container.6 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1},spices:{"pivomod:coriander":1}}]
item replace block -19 -60 12 container.7 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:roasted_malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1},spices:{"pivomod:juniper_berries":1}}]
item replace block -19 -60 12 container.8 with pivomod:ale_yeast 8
item replace block -19 -60 12 container.9 with pivomod:orange_juice 4
item replace block -19 -60 12 container.10 with pivomod:empty_bottle 4
setblock -9 -60 12 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "СТОЛ РОЗЛИВА"}','{"text": "Молодое + сахар"}','{"text": "+ 2 пустые бутылки"}','{"text": "Зреет 1,5 дня"}']}}
setblock -7 -60 12 pivomod:bottling_table[facing=north,lit=false,part=0]
setblock -6 -60 12 pivomod:bottling_table[facing=north,lit=false,part=1]
setblock -5 -60 12 minecraft:chest[facing=south]
item replace block -5 -60 12 container.0 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}},bottom_fermentation:0b,orange_juice:0b}]
item replace block -5 -60 12 container.1 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}},bottom_fermentation:0b,orange_juice:0b}]
item replace block -5 -60 12 container.2 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}},bottom_fermentation:1b,orange_juice:0b}]
item replace block -5 -60 12 container.3 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":2},late_hops:{"pivomod:hops":1}},bottom_fermentation:0b,orange_juice:0b}]
item replace block -5 -60 12 container.4 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:roasted_malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}},bottom_fermentation:0b,orange_juice:0b}]
item replace block -5 -60 12 container.5 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}},bottom_fermentation:0b,orange_juice:1b}]
item replace block -5 -60 12 container.6 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}},bottom_fermentation:1b,orange_juice:1b}]
item replace block -5 -60 12 container.7 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}},bottom_fermentation:0b,orange_juice:0b,spoiled:1b}]
item replace block -5 -60 12 container.8 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1},spices:{"pivomod:coriander":1}},bottom_fermentation:0b,orange_juice:0b}]
item replace block -5 -60 12 container.9 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1},spices:{"pivomod:orange_peel":1}},bottom_fermentation:0b,orange_juice:1b}]
item replace block -5 -60 12 container.10 with pivomod:green_beer_bucket[pivomod:green_beer_data={wort:{grains:{"pivomod:malt":1}},bottom_fermentation:0b,orange_juice:0b}]
item replace block -5 -60 12 container.11 with minecraft:sugar 16
item replace block -5 -60 12 container.12 with pivomod:empty_bottle 16
setblock 5 -60 12 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ВЕРСТАК"}','{"text": "5 апельсинов + бутылка"}','{"text": "= сок + 3 цедры"}','{"text": "Радлер: эль/лагер+сок"}']}}
setblock 7 -60 12 minecraft:crafting_table
setblock 9 -60 12 minecraft:chest[facing=south]
item replace block 9 -60 12 container.0 with pivomod:orange 16
item replace block 9 -60 12 container.1 with pivomod:orange_juice 4
item replace block 9 -60 12 container.2 with pivomod:empty_bottle 8
item replace block 9 -60 12 container.3 with pivomod:empty_glass 8
item replace block 9 -60 12 container.4 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:pale_ale"}] 4
item replace block 9 -60 12 container.5 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:pale_lager"}] 2
item replace block 9 -60 12 container.6 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:pale_ale"},pivomod:beer_spice="pivomod:coriander"]
item replace block 9 -60 12 container.7 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:stout"}]
item replace block 9 -60 12 container.8 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:ipa"}]
item replace block 9 -60 12 container.9 with pivomod:orange_sapling 2
item replace block 9 -60 12 container.10 with minecraft:sugar 8
setblock 19 -60 12 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ДЕГУСТАЦИЯ"}','{"text": "Готовые сорта и специи"}','{"text": "ПКМ — глоток, Shift — залп"}','{"text": "Бокал — перелив 250 мл"}']}}
setblock 23 -60 12 minecraft:chest[facing=south]
item replace block 23 -60 12 container.0 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:pale_ale"}] 2
item replace block 23 -60 12 container.1 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:pale_lager"}] 2
item replace block 23 -60 12 container.2 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:ipa"}] 2
item replace block 23 -60 12 container.3 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:stout"}] 2
item replace block 23 -60 12 container.4 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:orange_beer"}] 2
item replace block 23 -60 12 container.5 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:radler"}] 2
item replace block 23 -60 12 container.6 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:homebrew"}]
item replace block 23 -60 12 container.7 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:spoiled"}]
item replace block 23 -60 12 container.8 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:pale_ale"},pivomod:beer_spice="pivomod:coriander"]
item replace block 23 -60 12 container.9 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:ipa"},pivomod:beer_spice="pivomod:orange_peel"]
item replace block 23 -60 12 container.10 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:stout"},pivomod:beer_spice="pivomod:juniper_berries"]
item replace block 23 -60 12 container.11 with pivomod:beer_bottle[pivomod:beer_data={style:"pivomod:orange_beer"},pivomod:beer_spice="pivomod:orange_peel"]
item replace block 23 -60 12 container.12 with pivomod:beer_glass[pivomod:beer_data={style:"pivomod:pale_ale",volume:250}]
item replace block 23 -60 12 container.13 with pivomod:beer_glass[pivomod:beer_data={style:"pivomod:stout",volume:250}]
item replace block 23 -60 12 container.14 with pivomod:empty_glass 4
item replace block 23 -60 12 container.15 with pivomod:empty_bottle 4
item replace block 23 -60 12 container.16 with pivomod:orange_juice 2
item replace block 23 -60 12 container.17 with minecraft:milk_bucket
setblock -4 -60 2 minecraft:chest[facing=south]
item replace block -4 -60 2 container.0 with pivomod:brewers_book
item replace block -4 -60 2 container.1 with pivomod:thermometer
item replace block -4 -60 2 container.2 with pivomod:heat_lamp 4
item replace block -4 -60 2 container.3 with pivomod:orange_sapling 2
item replace block -4 -60 2 container.4 with pivomod:barley_seeds 8
item replace block -4 -60 2 container.5 with pivomod:hop_rhizome 4
item replace block -4 -60 2 container.6 with pivomod:hop_seeds 16
item replace block -4 -60 2 container.7 with minecraft:bone_meal 16
item replace block -4 -60 2 container.8 with pivomod:empty_bottle 8
item replace block -4 -60 2 container.9 with pivomod:empty_glass 4
item replace block -4 -60 2 container.10 with pivomod:orange 8
setblock -4 -60 0 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "СТАРТ"}','{"text": "Книга, термометр,"}','{"text": "лампы, семена, саженцы"}','{"text": "Пульт: сезоны и сброс"}']}}
fill -24 -61 -24 -9 -61 -16 minecraft:packed_ice
setblock -24 -61 -24 minecraft:blue_ice
setblock -24 -61 -21 minecraft:blue_ice
setblock -24 -61 -18 minecraft:blue_ice
setblock -23 -61 -22 minecraft:blue_ice
setblock -23 -61 -19 minecraft:blue_ice
setblock -23 -61 -16 minecraft:blue_ice
setblock -22 -61 -23 minecraft:blue_ice
setblock -22 -61 -20 minecraft:blue_ice
setblock -22 -61 -17 minecraft:blue_ice
setblock -21 -61 -24 minecraft:blue_ice
setblock -21 -61 -21 minecraft:blue_ice
setblock -21 -61 -18 minecraft:blue_ice
setblock -20 -61 -22 minecraft:blue_ice
setblock -20 -61 -19 minecraft:blue_ice
setblock -20 -61 -16 minecraft:blue_ice
setblock -19 -61 -23 minecraft:blue_ice
setblock -19 -61 -20 minecraft:blue_ice
setblock -19 -61 -17 minecraft:blue_ice
setblock -18 -61 -24 minecraft:blue_ice
setblock -18 -61 -21 minecraft:blue_ice
setblock -18 -61 -18 minecraft:blue_ice
setblock -17 -61 -22 minecraft:blue_ice
setblock -17 -61 -19 minecraft:blue_ice
setblock -17 -61 -16 minecraft:blue_ice
setblock -16 -61 -23 minecraft:blue_ice
setblock -16 -61 -20 minecraft:blue_ice
setblock -16 -61 -17 minecraft:blue_ice
setblock -15 -61 -24 minecraft:blue_ice
setblock -15 -61 -21 minecraft:blue_ice
setblock -15 -61 -18 minecraft:blue_ice
setblock -14 -61 -22 minecraft:blue_ice
setblock -14 -61 -19 minecraft:blue_ice
setblock -14 -61 -16 minecraft:blue_ice
setblock -13 -61 -23 minecraft:blue_ice
setblock -13 -61 -20 minecraft:blue_ice
setblock -13 -61 -17 minecraft:blue_ice
setblock -12 -61 -24 minecraft:blue_ice
setblock -12 -61 -21 minecraft:blue_ice
setblock -12 -61 -18 minecraft:blue_ice
setblock -11 -61 -22 minecraft:blue_ice
setblock -11 -61 -19 minecraft:blue_ice
setblock -11 -61 -16 minecraft:blue_ice
setblock -10 -61 -23 minecraft:blue_ice
setblock -10 -61 -20 minecraft:blue_ice
setblock -10 -61 -17 minecraft:blue_ice
setblock -9 -61 -24 minecraft:blue_ice
setblock -9 -61 -21 minecraft:blue_ice
setblock -9 -61 -18 minecraft:blue_ice
setblock -22 -60 -20 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ХОЛОД: ЗАТОРНИК"}','{"text": "Лёд вокруг — мороз"}','{"text": "Заторник сам"}','{"text": "нагреется и сварит"}']}}
setblock -20 -60 -20 pivomod:mash_tun[facing=north,lit=false,part=0]
setblock -19 -60 -20 pivomod:mash_tun[facing=north,lit=false,part=1]
setblock -20 -60 -19 pivomod:mash_tun[facing=north,lit=false,part=2]
setblock -19 -60 -19 pivomod:mash_tun[facing=north,lit=false,part=3]
setblock -18 -60 -20 minecraft:chest[facing=south]
item replace block -18 -60 -20 container.0 with pivomod:crushed_malt 4
item replace block -18 -60 -20 container.1 with pivomod:crushed_roasted_malt 4
item replace block -18 -60 -20 container.2 with minecraft:water_bucket
item replace block -18 -60 -20 container.3 with minecraft:water_bucket
item replace block -18 -60 -20 container.4 with minecraft:coal 8
setblock -15 -60 -20 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ХОЛОД: ФЕРМЕНТЕР"}','{"text": "Ферментер работает"}','{"text": "в любом климате"}','{"text": "Температура не важна"}']}}
setblock -13 -60 -20 pivomod:fermenter[facing=north,lit=false,part=0]
setblock -12 -60 -20 pivomod:fermenter[facing=north,lit=false,part=1]
setblock -13 -60 -19 pivomod:fermenter[facing=north,lit=false,part=2]
setblock -12 -60 -19 pivomod:fermenter[facing=north,lit=false,part=3]
setblock -11 -60 -20 minecraft:chest[facing=south]
item replace block -11 -60 -20 container.0 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block -11 -60 -20 container.1 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block -11 -60 -20 container.2 with pivomod:ale_yeast 4
fill 8 -61 -26 18 -61 -15 minecraft:stone_bricks
setblock 10 -61 -23 minecraft:magma_block
setblock 10 -61 -22 minecraft:magma_block
setblock 10 -61 -21 minecraft:magma_block
setblock 10 -61 -20 minecraft:magma_block
setblock 10 -61 -19 minecraft:magma_block
setblock 10 -61 -18 minecraft:magma_block
setblock 10 -61 -17 minecraft:magma_block
setblock 11 -61 -23 minecraft:magma_block
setblock 11 -61 -17 minecraft:magma_block
setblock 12 -61 -23 minecraft:magma_block
setblock 12 -61 -17 minecraft:magma_block
setblock 13 -61 -23 minecraft:magma_block
setblock 13 -61 -17 minecraft:magma_block
setblock 14 -61 -23 minecraft:magma_block
setblock 14 -61 -17 minecraft:magma_block
setblock 15 -61 -23 minecraft:magma_block
setblock 15 -61 -17 minecraft:magma_block
setblock 16 -61 -23 minecraft:magma_block
setblock 16 -61 -22 minecraft:magma_block
setblock 16 -61 -21 minecraft:magma_block
setblock 16 -61 -20 minecraft:magma_block
setblock 16 -61 -19 minecraft:magma_block
setblock 16 -61 -18 minecraft:magma_block
setblock 16 -61 -17 minecraft:magma_block
setblock 11 -61 -25 minecraft:lava[level=0]
setblock 11 -60 -25 minecraft:glass
setblock 11 -61 -24 minecraft:lava[level=0]
setblock 11 -60 -24 minecraft:glass
setblock 12 -61 -25 minecraft:lava[level=0]
setblock 12 -60 -25 minecraft:glass
setblock 12 -61 -24 minecraft:lava[level=0]
setblock 12 -60 -24 minecraft:glass
setblock 13 -61 -25 minecraft:lava[level=0]
setblock 13 -60 -25 minecraft:glass
setblock 13 -61 -24 minecraft:lava[level=0]
setblock 13 -60 -24 minecraft:glass
setblock 14 -61 -25 minecraft:lava[level=0]
setblock 14 -60 -25 minecraft:glass
setblock 14 -61 -24 minecraft:lava[level=0]
setblock 14 -60 -24 minecraft:glass
setblock 15 -61 -25 minecraft:lava[level=0]
setblock 15 -60 -25 minecraft:glass
setblock 15 -61 -24 minecraft:lava[level=0]
setblock 15 -60 -24 minecraft:glass
setblock 9 -60 -23 minecraft:campfire[lit=true]
setblock 17 -60 -23 minecraft:campfire[lit=true]
setblock 9 -60 -17 minecraft:campfire[lit=true]
setblock 17 -60 -17 minecraft:campfire[lit=true]
setblock 11 -60 -20 minecraft:oak_sign[rotation=0]{front_text:{messages:['{"text": "ЖАРА: ФЕРМЕНТЕР"}','{"text": "Жара: сосуд >30 °C"}','{"text": "Через 100 с — скиснет"}','{"text": "Проверьте скисание"}']}}
setblock 13 -60 -20 pivomod:fermenter[facing=north,lit=false,part=0]
setblock 14 -60 -20 pivomod:fermenter[facing=north,lit=false,part=1]
setblock 13 -60 -19 pivomod:fermenter[facing=north,lit=false,part=2]
setblock 14 -60 -19 pivomod:fermenter[facing=north,lit=false,part=3]
setblock 15 -60 -20 minecraft:chest[facing=south]
item replace block 15 -60 -20 container.0 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block 15 -60 -20 container.1 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block 15 -60 -20 container.2 with pivomod:cooled_wort_bucket[pivomod:hopped_wort_data={grains:{"pivomod:roasted_malt":1},early_hops:{"pivomod:hops":1},late_hops:{"pivomod:hops":1}}]
item replace block 15 -60 -20 container.3 with pivomod:ale_yeast 4
setblock 13 -60 -16 minecraft:oak_sign[rotation=8]{front_text:{messages:['{"text": "ОСТОРОЖНО"}','{"text": "магма и лава"}','{"text": "обжигают!"}','{"text": "не наступайте"}']}}
fill -32 -61 17 -16 -61 25 minecraft:stone_bricks
fill -32 -60 17 -32 -57 17 minecraft:stone_bricks
fill -16 -60 17 -16 -57 17 minecraft:stone_bricks
fill -32 -60 25 -32 -57 25 minecraft:stone_bricks
fill -16 -60 25 -16 -57 25 minecraft:stone_bricks
fill -32 -60 21 -32 -57 21 minecraft:stone_bricks
fill -16 -60 21 -16 -57 21 minecraft:stone_bricks
fill -32 -56 17 -16 -56 25 minecraft:glass
setblock -31 -61 19 minecraft:farmland[moisture=7]
setblock -31 -60 19 pivomod:barley_crop[age=7]
setblock -31 -61 20 minecraft:farmland[moisture=7]
setblock -31 -60 20 pivomod:barley_crop[age=7]
setblock -31 -61 21 minecraft:farmland[moisture=7]
setblock -31 -60 21 pivomod:barley_crop[age=7]
setblock -31 -61 22 minecraft:farmland[moisture=7]
setblock -31 -60 22 pivomod:barley_crop[age=7]
setblock -31 -61 23 minecraft:farmland[moisture=7]
setblock -31 -60 23 pivomod:barley_crop[age=7]
setblock -30 -61 19 minecraft:farmland[moisture=7]
setblock -30 -60 19 pivomod:barley_crop[age=7]
setblock -30 -61 20 minecraft:farmland[moisture=7]
setblock -30 -60 20 pivomod:barley_crop[age=7]
setblock -30 -61 21 minecraft:farmland[moisture=7]
setblock -30 -60 21 pivomod:barley_crop[age=7]
setblock -30 -61 22 minecraft:farmland[moisture=7]
setblock -30 -60 22 pivomod:barley_crop[age=7]
setblock -30 -61 23 minecraft:farmland[moisture=7]
setblock -30 -60 23 pivomod:barley_crop[age=7]
setblock -29 -61 19 minecraft:farmland[moisture=7]
setblock -29 -60 19 pivomod:barley_crop[age=7]
setblock -29 -61 20 minecraft:farmland[moisture=7]
setblock -29 -60 20 pivomod:barley_crop[age=7]
setblock -29 -61 21 minecraft:farmland[moisture=7]
setblock -29 -60 21 pivomod:barley_crop[age=7]
setblock -29 -61 22 minecraft:farmland[moisture=7]
setblock -29 -60 22 pivomod:barley_crop[age=7]
setblock -29 -61 23 minecraft:farmland[moisture=7]
setblock -29 -60 23 pivomod:barley_crop[age=7]
setblock -28 -61 19 minecraft:water[level=0]
setblock -28 -61 20 minecraft:water[level=0]
setblock -28 -61 21 minecraft:water[level=0]
setblock -28 -61 22 minecraft:water[level=0]
setblock -28 -61 23 minecraft:water[level=0]
setblock -27 -61 19 minecraft:farmland[moisture=7]
setblock -27 -60 19 pivomod:barley_crop[age=7]
setblock -27 -61 20 minecraft:farmland[moisture=7]
setblock -27 -60 20 pivomod:barley_crop[age=7]
setblock -27 -61 21 minecraft:farmland[moisture=7]
setblock -27 -60 21 pivomod:barley_crop[age=7]
setblock -27 -61 22 minecraft:farmland[moisture=7]
setblock -27 -60 22 pivomod:barley_crop[age=7]
setblock -27 -61 23 minecraft:farmland[moisture=7]
setblock -27 -60 23 pivomod:barley_crop[age=7]
setblock -26 -61 19 minecraft:farmland[moisture=7]
setblock -26 -60 19 pivomod:barley_crop[age=7]
setblock -26 -61 20 minecraft:farmland[moisture=7]
setblock -26 -60 20 pivomod:barley_crop[age=7]
setblock -26 -61 21 minecraft:farmland[moisture=7]
setblock -26 -60 21 pivomod:barley_crop[age=7]
setblock -26 -61 22 minecraft:farmland[moisture=7]
setblock -26 -60 22 pivomod:barley_crop[age=7]
setblock -26 -61 23 minecraft:farmland[moisture=7]
setblock -26 -60 23 pivomod:barley_crop[age=7]
setblock -25 -61 19 minecraft:farmland[moisture=7]
setblock -25 -60 19 pivomod:barley_crop[age=7]
setblock -25 -61 20 minecraft:farmland[moisture=7]
setblock -25 -60 20 pivomod:barley_crop[age=7]
setblock -25 -61 21 minecraft:farmland[moisture=7]
setblock -25 -60 21 pivomod:barley_crop[age=7]
setblock -25 -61 22 minecraft:farmland[moisture=7]
setblock -25 -60 22 pivomod:barley_crop[age=7]
setblock -25 -61 23 minecraft:farmland[moisture=7]
setblock -25 -60 23 pivomod:barley_crop[age=7]
setblock -23 -61 19 minecraft:farmland[moisture=7]
setblock -23 -60 19 pivomod:hop_crop[age=7]
setblock -23 -61 20 minecraft:farmland[moisture=7]
setblock -23 -60 20 pivomod:hop_crop[age=7]
setblock -23 -61 21 minecraft:farmland[moisture=7]
setblock -23 -60 21 pivomod:hop_crop[age=7]
setblock -23 -61 22 minecraft:farmland[moisture=7]
setblock -23 -60 22 pivomod:hop_crop[age=7]
setblock -23 -61 23 minecraft:farmland[moisture=7]
setblock -23 -60 23 pivomod:hop_crop[age=7]
setblock -22 -61 19 minecraft:farmland[moisture=7]
setblock -22 -60 19 pivomod:hop_crop[age=7]
setblock -22 -61 20 minecraft:farmland[moisture=7]
setblock -22 -60 20 pivomod:hop_crop[age=7]
setblock -22 -61 21 minecraft:farmland[moisture=7]
setblock -22 -60 21 pivomod:hop_crop[age=7]
setblock -22 -61 22 minecraft:farmland[moisture=7]
setblock -22 -60 22 pivomod:hop_crop[age=7]
setblock -22 -61 23 minecraft:farmland[moisture=7]
setblock -22 -60 23 pivomod:hop_crop[age=7]
setblock -21 -61 19 minecraft:farmland[moisture=7]
setblock -21 -60 19 pivomod:hop_crop[age=7]
setblock -21 -61 20 minecraft:farmland[moisture=7]
setblock -21 -60 20 pivomod:hop_crop[age=7]
setblock -21 -61 21 minecraft:farmland[moisture=7]
setblock -21 -60 21 pivomod:hop_crop[age=7]
setblock -21 -61 22 minecraft:farmland[moisture=7]
setblock -21 -60 22 pivomod:hop_crop[age=7]
setblock -21 -61 23 minecraft:farmland[moisture=7]
setblock -21 -60 23 pivomod:hop_crop[age=7]
setblock -20 -61 19 minecraft:water[level=0]
setblock -20 -61 20 minecraft:water[level=0]
setblock -20 -61 21 minecraft:water[level=0]
setblock -20 -61 22 minecraft:water[level=0]
setblock -20 -61 23 minecraft:water[level=0]
setblock -19 -61 19 minecraft:farmland[moisture=7]
setblock -19 -60 19 pivomod:hop_crop[age=7]
setblock -19 -61 20 minecraft:farmland[moisture=7]
setblock -19 -60 20 pivomod:hop_crop[age=7]
setblock -19 -61 21 minecraft:farmland[moisture=7]
setblock -19 -60 21 pivomod:hop_crop[age=7]
setblock -19 -61 22 minecraft:farmland[moisture=7]
setblock -19 -60 22 pivomod:hop_crop[age=7]
setblock -19 -61 23 minecraft:farmland[moisture=7]
setblock -19 -60 23 pivomod:hop_crop[age=7]
setblock -18 -61 19 minecraft:farmland[moisture=7]
setblock -18 -60 19 pivomod:hop_crop[age=7]
setblock -18 -61 20 minecraft:farmland[moisture=7]
setblock -18 -60 20 pivomod:hop_crop[age=7]
setblock -18 -61 21 minecraft:farmland[moisture=7]
setblock -18 -60 21 pivomod:hop_crop[age=7]
setblock -18 -61 22 minecraft:farmland[moisture=7]
setblock -18 -60 22 pivomod:hop_crop[age=7]
setblock -18 -61 23 minecraft:farmland[moisture=7]
setblock -18 -60 23 pivomod:hop_crop[age=7]
setblock -17 -61 19 minecraft:farmland[moisture=7]
setblock -17 -60 19 pivomod:hop_crop[age=7]
setblock -17 -61 20 minecraft:farmland[moisture=7]
setblock -17 -60 20 pivomod:hop_crop[age=7]
setblock -17 -61 21 minecraft:farmland[moisture=7]
setblock -17 -60 21 pivomod:hop_crop[age=7]
setblock -17 -61 22 minecraft:farmland[moisture=7]
setblock -17 -60 22 pivomod:hop_crop[age=7]
setblock -17 -61 23 minecraft:farmland[moisture=7]
setblock -17 -60 23 pivomod:hop_crop[age=7]
setblock -30 -57 21 pivomod:heat_lamp[facing=down]
setblock -25 -57 21 pivomod:heat_lamp[facing=down]
setblock -22 -57 21 pivomod:heat_lamp[facing=down]
setblock -17 -57 21 pivomod:heat_lamp[facing=down]
setblock -24 -60 16 minecraft:oak_sign[rotation=8]{front_text:{messages:['{"text": "ТЕПЛИЦА"}','{"text": "Грядки ячменя и хмеля"}','{"text": "Лампы: рост x2-x3, качество"}','{"text": "Крыша: рост зимой"}']}}
setblock 12 -60 20 pivomod:orange_log[axis=y]
setblock 12 -59 20 pivomod:orange_log[axis=y]
setblock 12 -58 20 pivomod:orange_log[axis=y]
setblock 12 -57 20 pivomod:orange_log[axis=y]
setblock 12 -56 20 pivomod:orange_log[axis=y]
setblock 10 -58 19 pivomod:orange_leaves[persistent=true]
setblock 10 -58 20 pivomod:orange_leaves[persistent=true]
setblock 10 -58 21 pivomod:orange_leaves[persistent=true]
setblock 11 -58 18 pivomod:orange_leaves[persistent=true]
setblock 11 -58 19 pivomod:orange_leaves[persistent=true]
setblock 11 -58 20 pivomod:orange_leaves[persistent=true]
setblock 11 -58 21 pivomod:orange_leaves[persistent=true]
setblock 11 -58 22 pivomod:orange_leaves[persistent=true]
setblock 12 -58 18 pivomod:orange_leaves[persistent=true]
setblock 12 -58 19 pivomod:orange_leaves[persistent=true]
setblock 12 -58 21 pivomod:orange_leaves[persistent=true]
setblock 12 -58 22 pivomod:orange_leaves[persistent=true]
setblock 13 -58 18 pivomod:orange_leaves[persistent=true]
setblock 13 -58 19 pivomod:orange_leaves[persistent=true]
setblock 13 -58 20 pivomod:orange_leaves[persistent=true]
setblock 13 -58 21 pivomod:orange_leaves[persistent=true]
setblock 13 -58 22 pivomod:orange_leaves[persistent=true]
setblock 14 -58 20 pivomod:orange_leaves[persistent=true]
setblock 14 -58 21 pivomod:orange_leaves[persistent=true]
setblock 10 -57 19 pivomod:orange_leaves[persistent=true]
setblock 10 -57 21 pivomod:orange_leaves[persistent=true]
setblock 11 -57 18 pivomod:orange_leaves[persistent=true]
setblock 11 -57 19 pivomod:orange_leaves[persistent=true]
setblock 11 -57 20 pivomod:orange_leaves[persistent=true]
setblock 11 -57 21 pivomod:orange_leaves[persistent=true]
setblock 12 -57 18 pivomod:orange_leaves[persistent=true]
setblock 12 -57 19 pivomod:orange_leaves[persistent=true]
setblock 12 -57 21 pivomod:orange_leaves[persistent=true]
setblock 12 -57 22 pivomod:orange_leaves[persistent=true]
setblock 13 -57 18 pivomod:orange_leaves[persistent=true]
setblock 13 -57 19 pivomod:orange_leaves[persistent=true]
setblock 13 -57 20 pivomod:orange_leaves[persistent=true]
setblock 13 -57 21 pivomod:orange_leaves[persistent=true]
setblock 13 -57 22 pivomod:orange_leaves[persistent=true]
setblock 14 -57 19 pivomod:orange_leaves[persistent=true]
setblock 14 -57 20 pivomod:orange_leaves[persistent=true]
setblock 14 -57 21 pivomod:orange_leaves[persistent=true]
setblock 10 -56 19 pivomod:orange_leaves[persistent=true]
setblock 10 -56 20 pivomod:orange_leaves[persistent=true]
setblock 10 -56 21 pivomod:orange_leaves[persistent=true]
setblock 11 -56 19 pivomod:orange_leaves[persistent=true]
setblock 11 -56 20 pivomod:orange_leaves[persistent=true]
setblock 11 -56 21 pivomod:orange_leaves[persistent=true]
setblock 11 -56 22 pivomod:orange_leaves[persistent=true]
setblock 12 -56 18 pivomod:orange_leaves[persistent=true]
setblock 12 -56 19 pivomod:orange_leaves[persistent=true]
setblock 12 -56 21 pivomod:orange_leaves[persistent=true]
setblock 12 -56 22 pivomod:orange_leaves[persistent=true]
setblock 13 -56 18 pivomod:orange_leaves[persistent=true]
setblock 13 -56 19 pivomod:orange_leaves[persistent=true]
setblock 13 -56 20 pivomod:orange_leaves[persistent=true]
setblock 13 -56 21 pivomod:orange_leaves[persistent=true]
setblock 14 -56 19 pivomod:orange_leaves[persistent=true]
setblock 14 -56 20 pivomod:orange_leaves[persistent=true]
setblock 14 -56 21 pivomod:orange_leaves[persistent=true]
setblock 11 -55 20 pivomod:orange_leaves[persistent=true]
setblock 12 -55 19 pivomod:orange_leaves[persistent=true]
setblock 12 -55 20 pivomod:orange_leaves[persistent=true]
setblock 12 -55 21 pivomod:orange_leaves[persistent=true]
setblock 13 -55 20 pivomod:orange_leaves[persistent=true]
setblock 12 -54 20 pivomod:orange_leaves[persistent=true]
setblock 13 -54 20 pivomod:orange_leaves[persistent=true]
setblock 11 -54 20 pivomod:orange_leaves[persistent=true]
setblock 12 -54 21 pivomod:orange_leaves[persistent=true]
setblock 12 -54 19 pivomod:orange_leaves[persistent=true]
setblock 13 -54 21 pivomod:orange_leaves[persistent=true]
setblock 19 -60 20 pivomod:orange_log[axis=y]
setblock 19 -59 20 pivomod:orange_log[axis=y]
setblock 19 -58 20 pivomod:orange_log[axis=y]
setblock 19 -57 20 pivomod:orange_log[axis=y]
setblock 19 -56 20 pivomod:orange_log[axis=y]
setblock 17 -58 19 pivomod:orange_leaves[persistent=true]
setblock 17 -58 20 pivomod:orange_leaves[persistent=true]
setblock 17 -58 21 pivomod:orange_leaves[persistent=true]
setblock 18 -58 18 pivomod:orange_leaves[persistent=true]
setblock 18 -58 19 pivomod:orange_leaves[persistent=true]
setblock 18 -58 20 pivomod:orange_leaves[persistent=true]
setblock 18 -58 21 pivomod:orange_leaves[persistent=true]
setblock 18 -58 22 pivomod:orange_leaves[persistent=true]
setblock 19 -58 19 pivomod:orange_leaves[persistent=true]
setblock 19 -58 21 pivomod:orange_leaves[persistent=true]
setblock 19 -58 22 pivomod:orange_leaves[persistent=true]
setblock 20 -58 18 pivomod:orange_leaves[persistent=true]
setblock 20 -58 19 pivomod:orange_leaves[persistent=true]
setblock 20 -58 20 pivomod:orange_leaves[persistent=true]
setblock 20 -58 21 pivomod:orange_leaves[persistent=true]
setblock 20 -58 22 pivomod:orange_leaves[persistent=true]
setblock 21 -58 19 pivomod:orange_leaves[persistent=true]
setblock 21 -58 20 pivomod:orange_leaves[persistent=true]
setblock 21 -58 21 pivomod:orange_leaves[persistent=true]
setblock 17 -57 19 pivomod:orange_leaves[persistent=true]
setblock 17 -57 20 pivomod:orange_leaves[persistent=true]
setblock 17 -57 21 pivomod:orange_leaves[persistent=true]
setblock 18 -57 18 pivomod:orange_leaves[persistent=true]
setblock 18 -57 19 pivomod:orange_leaves[persistent=true]
setblock 18 -57 20 pivomod:orange_leaves[persistent=true]
setblock 18 -57 21 pivomod:orange_leaves[persistent=true]
setblock 18 -57 22 pivomod:orange_leaves[persistent=true]
setblock 19 -57 18 pivomod:orange_leaves[persistent=true]
setblock 19 -57 19 pivomod:orange_leaves[persistent=true]
setblock 19 -57 21 pivomod:orange_leaves[persistent=true]
setblock 19 -57 22 pivomod:orange_leaves[persistent=true]
setblock 20 -57 18 pivomod:orange_leaves[persistent=true]
setblock 20 -57 19 pivomod:orange_leaves[persistent=true]
setblock 20 -57 20 pivomod:orange_leaves[persistent=true]
setblock 20 -57 21 pivomod:orange_leaves[persistent=true]
setblock 20 -57 22 pivomod:orange_leaves[persistent=true]
setblock 21 -57 19 pivomod:orange_leaves[persistent=true]
setblock 21 -57 20 pivomod:orange_leaves[persistent=true]
setblock 21 -57 21 pivomod:orange_leaves[persistent=true]
setblock 17 -56 20 pivomod:orange_leaves[persistent=true]
setblock 17 -56 21 pivomod:orange_leaves[persistent=true]
setblock 18 -56 18 pivomod:orange_leaves[persistent=true]
setblock 18 -56 19 pivomod:orange_leaves[persistent=true]
setblock 18 -56 20 pivomod:orange_leaves[persistent=true]
setblock 18 -56 21 pivomod:orange_leaves[persistent=true]
setblock 18 -56 22 pivomod:orange_leaves[persistent=true]
setblock 19 -56 18 pivomod:orange_leaves[persistent=true]
setblock 19 -56 19 pivomod:orange_leaves[persistent=true]
setblock 19 -56 21 pivomod:orange_leaves[persistent=true]
setblock 19 -56 22 pivomod:orange_leaves[persistent=true]
setblock 20 -56 18 pivomod:orange_leaves[persistent=true]
setblock 20 -56 19 pivomod:orange_leaves[persistent=true]
setblock 20 -56 20 pivomod:orange_leaves[persistent=true]
setblock 20 -56 21 pivomod:orange_leaves[persistent=true]
setblock 20 -56 22 pivomod:orange_leaves[persistent=true]
setblock 21 -56 19 pivomod:orange_leaves[persistent=true]
setblock 21 -56 20 pivomod:orange_leaves[persistent=true]
setblock 21 -56 21 pivomod:orange_leaves[persistent=true]
setblock 18 -55 19 pivomod:orange_leaves[persistent=true]
setblock 18 -55 20 pivomod:orange_leaves[persistent=true]
setblock 18 -55 21 pivomod:orange_leaves[persistent=true]
setblock 19 -55 19 pivomod:orange_leaves[persistent=true]
setblock 19 -55 20 pivomod:orange_leaves[persistent=true]
setblock 19 -55 21 pivomod:orange_leaves[persistent=true]
setblock 20 -55 19 pivomod:orange_leaves[persistent=true]
setblock 20 -55 20 pivomod:orange_leaves[persistent=true]
setblock 20 -55 21 pivomod:orange_leaves[persistent=true]
setblock 19 -54 20 pivomod:orange_leaves[persistent=true]
setblock 20 -54 20 pivomod:orange_leaves[persistent=true]
setblock 18 -54 20 pivomod:orange_leaves[persistent=true]
setblock 19 -54 21 pivomod:orange_leaves[persistent=true]
setblock 19 -54 19 pivomod:orange_leaves[persistent=true]
setblock 26 -60 20 pivomod:orange_log[axis=y]
setblock 26 -59 20 pivomod:orange_log[axis=y]
setblock 26 -58 20 pivomod:orange_log[axis=y]
setblock 26 -57 20 pivomod:orange_log[axis=y]
setblock 26 -56 20 pivomod:orange_log[axis=y]
setblock 24 -58 19 pivomod:orange_leaves[persistent=true]
setblock 24 -58 20 pivomod:orange_leaves[persistent=true]
setblock 24 -58 21 pivomod:orange_leaves[persistent=true]
setblock 25 -58 18 pivomod:orange_leaves[persistent=true]
setblock 25 -58 19 pivomod:orange_leaves[persistent=true]
setblock 25 -58 20 pivomod:orange_leaves[persistent=true]
setblock 25 -58 21 pivomod:orange_leaves[persistent=true]
setblock 25 -58 22 pivomod:orange_leaves[persistent=true]
setblock 26 -58 18 pivomod:orange_leaves[persistent=true]
setblock 26 -58 19 pivomod:orange_leaves[persistent=true]
setblock 26 -58 21 pivomod:orange_leaves[persistent=true]
setblock 26 -58 22 pivomod:orange_leaves[persistent=true]
setblock 27 -58 18 pivomod:orange_leaves[persistent=true]
setblock 27 -58 19 pivomod:orange_leaves[persistent=true]
setblock 27 -58 20 pivomod:orange_leaves[persistent=true]
setblock 27 -58 21 pivomod:orange_leaves[persistent=true]
setblock 27 -58 22 pivomod:orange_leaves[persistent=true]
setblock 28 -58 19 pivomod:orange_leaves[persistent=true]
setblock 28 -58 20 pivomod:orange_leaves[persistent=true]
setblock 28 -58 21 pivomod:orange_leaves[persistent=true]
setblock 24 -57 19 pivomod:orange_leaves[persistent=true]
setblock 24 -57 20 pivomod:orange_leaves[persistent=true]
setblock 24 -57 21 pivomod:orange_leaves[persistent=true]
setblock 25 -57 18 pivomod:orange_leaves[persistent=true]
setblock 25 -57 19 pivomod:orange_leaves[persistent=true]
setblock 25 -57 20 pivomod:orange_leaves[persistent=true]
setblock 25 -57 21 pivomod:orange_leaves[persistent=true]
setblock 25 -57 22 pivomod:orange_leaves[persistent=true]
setblock 26 -57 18 pivomod:orange_leaves[persistent=true]
setblock 26 -57 19 pivomod:orange_leaves[persistent=true]
setblock 26 -57 21 pivomod:orange_leaves[persistent=true]
setblock 26 -57 22 pivomod:orange_leaves[persistent=true]
setblock 27 -57 18 pivomod:orange_leaves[persistent=true]
setblock 27 -57 19 pivomod:orange_leaves[persistent=true]
setblock 27 -57 20 pivomod:orange_leaves[persistent=true]
setblock 27 -57 21 pivomod:orange_leaves[persistent=true]
setblock 27 -57 22 pivomod:orange_leaves[persistent=true]
setblock 28 -57 19 pivomod:orange_leaves[persistent=true]
setblock 28 -57 20 pivomod:orange_leaves[persistent=true]
setblock 24 -56 19 pivomod:orange_leaves[persistent=true]
setblock 24 -56 20 pivomod:orange_leaves[persistent=true]
setblock 24 -56 21 pivomod:orange_leaves[persistent=true]
setblock 25 -56 18 pivomod:orange_leaves[persistent=true]
setblock 25 -56 19 pivomod:orange_leaves[persistent=true]
setblock 25 -56 20 pivomod:orange_leaves[persistent=true]
setblock 25 -56 21 pivomod:orange_leaves[persistent=true]
setblock 25 -56 22 pivomod:orange_leaves[persistent=true]
setblock 26 -56 18 pivomod:orange_leaves[persistent=true]
setblock 26 -56 19 pivomod:orange_leaves[persistent=true]
setblock 26 -56 21 pivomod:orange_leaves[persistent=true]
setblock 26 -56 22 pivomod:orange_leaves[persistent=true]
setblock 27 -56 18 pivomod:orange_leaves[persistent=true]
setblock 27 -56 19 pivomod:orange_leaves[persistent=true]
setblock 27 -56 20 pivomod:orange_leaves[persistent=true]
setblock 27 -56 21 pivomod:orange_leaves[persistent=true]
setblock 27 -56 22 pivomod:orange_leaves[persistent=true]
setblock 28 -56 19 pivomod:orange_leaves[persistent=true]
setblock 28 -56 20 pivomod:orange_leaves[persistent=true]
setblock 28 -56 21 pivomod:orange_leaves[persistent=true]
setblock 25 -55 20 pivomod:orange_leaves[persistent=true]
setblock 26 -55 19 pivomod:orange_leaves[persistent=true]
setblock 26 -55 20 pivomod:orange_leaves[persistent=true]
setblock 26 -55 21 pivomod:orange_leaves[persistent=true]
setblock 27 -55 20 pivomod:orange_leaves[persistent=true]
setblock 26 -54 20 pivomod:orange_leaves[persistent=true]
setblock 27 -54 20 pivomod:orange_leaves[persistent=true]
setblock 25 -54 20 pivomod:orange_leaves[persistent=true]
setblock 26 -54 21 pivomod:orange_leaves[persistent=true]
setblock 26 -54 19 pivomod:orange_leaves[persistent=true]
setblock 27 -54 19 pivomod:orange_leaves[persistent=true]
setblock 15 -60 25 pivomod:orange_log[axis=y]
setblock 15 -59 25 pivomod:orange_log[axis=y]
setblock 15 -58 25 pivomod:orange_log[axis=y]
setblock 15 -57 25 pivomod:orange_log[axis=y]
setblock 15 -56 25 pivomod:orange_log[axis=y]
setblock 13 -58 24 pivomod:orange_leaves[persistent=true]
setblock 13 -58 26 pivomod:orange_leaves[persistent=true]
setblock 14 -58 23 pivomod:orange_leaves[persistent=true]
setblock 14 -58 24 pivomod:orange_leaves[persistent=true]
setblock 14 -58 25 pivomod:orange_leaves[persistent=true]
setblock 14 -58 26 pivomod:orange_leaves[persistent=true]
setblock 15 -58 23 pivomod:orange_leaves[persistent=true]
setblock 15 -58 24 pivomod:orange_leaves[persistent=true]
setblock 15 -58 26 pivomod:orange_leaves[persistent=true]
setblock 15 -58 27 pivomod:orange_leaves[persistent=true]
setblock 16 -58 23 pivomod:orange_leaves[persistent=true]
setblock 16 -58 24 pivomod:orange_leaves[persistent=true]
setblock 16 -58 25 pivomod:orange_leaves[persistent=true]
setblock 16 -58 26 pivomod:orange_leaves[persistent=true]
setblock 16 -58 27 pivomod:orange_leaves[persistent=true]
setblock 17 -58 24 pivomod:orange_leaves[persistent=true]
setblock 17 -58 25 pivomod:orange_leaves[persistent=true]
setblock 17 -58 26 pivomod:orange_leaves[persistent=true]
setblock 13 -57 24 pivomod:orange_leaves[persistent=true]
setblock 13 -57 25 pivomod:orange_leaves[persistent=true]
setblock 13 -57 26 pivomod:orange_leaves[persistent=true]
setblock 14 -57 24 pivomod:orange_leaves[persistent=true]
setblock 14 -57 25 pivomod:orange_leaves[persistent=true]
setblock 14 -57 26 pivomod:orange_leaves[persistent=true]
setblock 14 -57 27 pivomod:orange_leaves[persistent=true]
setblock 15 -57 23 pivomod:orange_leaves[persistent=true]
setblock 15 -57 24 pivomod:orange_leaves[persistent=true]
setblock 15 -57 26 pivomod:orange_leaves[persistent=true]
setblock 15 -57 27 pivomod:orange_leaves[persistent=true]
setblock 16 -57 23 pivomod:orange_leaves[persistent=true]
setblock 16 -57 24 pivomod:orange_leaves[persistent=true]
setblock 16 -57 25 pivomod:orange_leaves[persistent=true]
setblock 16 -57 26 pivomod:orange_leaves[persistent=true]
setblock 17 -57 24 pivomod:orange_leaves[persistent=true]
setblock 17 -57 25 pivomod:orange_leaves[persistent=true]
setblock 17 -57 26 pivomod:orange_leaves[persistent=true]
setblock 13 -56 24 pivomod:orange_leaves[persistent=true]
setblock 13 -56 25 pivomod:orange_leaves[persistent=true]
setblock 13 -56 26 pivomod:orange_leaves[persistent=true]
setblock 14 -56 23 pivomod:orange_leaves[persistent=true]
setblock 14 -56 24 pivomod:orange_leaves[persistent=true]
setblock 14 -56 25 pivomod:orange_leaves[persistent=true]
setblock 14 -56 26 pivomod:orange_leaves[persistent=true]
setblock 14 -56 27 pivomod:orange_leaves[persistent=true]
setblock 15 -56 23 pivomod:orange_leaves[persistent=true]
setblock 15 -56 24 pivomod:orange_leaves[persistent=true]
setblock 15 -56 26 pivomod:orange_leaves[persistent=true]
setblock 15 -56 27 pivomod:orange_leaves[persistent=true]
setblock 16 -56 24 pivomod:orange_leaves[persistent=true]
setblock 16 -56 25 pivomod:orange_leaves[persistent=true]
setblock 16 -56 26 pivomod:orange_leaves[persistent=true]
setblock 16 -56 27 pivomod:orange_leaves[persistent=true]
setblock 17 -56 24 pivomod:orange_leaves[persistent=true]
setblock 17 -56 26 pivomod:orange_leaves[persistent=true]
setblock 14 -55 24 pivomod:orange_leaves[persistent=true]
setblock 14 -55 25 pivomod:orange_leaves[persistent=true]
setblock 14 -55 26 pivomod:orange_leaves[persistent=true]
setblock 15 -55 24 pivomod:orange_leaves[persistent=true]
setblock 15 -55 25 pivomod:orange_leaves[persistent=true]
setblock 15 -55 26 pivomod:orange_leaves[persistent=true]
setblock 16 -55 24 pivomod:orange_leaves[persistent=true]
setblock 16 -55 25 pivomod:orange_leaves[persistent=true]
setblock 16 -55 26 pivomod:orange_leaves[persistent=true]
setblock 15 -54 25 pivomod:orange_leaves[persistent=true]
setblock 16 -54 25 pivomod:orange_leaves[persistent=true]
setblock 14 -54 25 pivomod:orange_leaves[persistent=true]
setblock 15 -54 26 pivomod:orange_leaves[persistent=true]
setblock 15 -54 24 pivomod:orange_leaves[persistent=true]
setblock 22 -60 25 pivomod:orange_log[axis=y]
setblock 22 -59 25 pivomod:orange_log[axis=y]
setblock 22 -58 25 pivomod:orange_log[axis=y]
setblock 22 -57 25 pivomod:orange_log[axis=y]
setblock 22 -56 25 pivomod:orange_log[axis=y]
setblock 20 -58 24 pivomod:orange_leaves[persistent=true]
setblock 20 -58 25 pivomod:orange_leaves[persistent=true]
setblock 20 -58 26 pivomod:orange_leaves[persistent=true]
setblock 21 -58 23 pivomod:orange_leaves[persistent=true]
setblock 21 -58 24 pivomod:orange_leaves[persistent=true]
setblock 21 -58 25 pivomod:orange_leaves[persistent=true]
setblock 21 -58 26 pivomod:orange_leaves[persistent=true]
setblock 21 -58 27 pivomod:orange_leaves[persistent=true]
setblock 22 -58 23 pivomod:orange_leaves[persistent=true]
setblock 22 -58 24 pivomod:orange_leaves[persistent=true]
setblock 22 -58 26 pivomod:orange_leaves[persistent=true]
setblock 22 -58 27 pivomod:orange_leaves[persistent=true]
setblock 23 -58 23 pivomod:orange_leaves[persistent=true]
setblock 23 -58 24 pivomod:orange_leaves[persistent=true]
setblock 23 -58 25 pivomod:orange_leaves[persistent=true]
setblock 23 -58 26 pivomod:orange_leaves[persistent=true]
setblock 23 -58 27 pivomod:orange_leaves[persistent=true]
setblock 24 -58 24 pivomod:orange_leaves[persistent=true]
setblock 24 -58 25 pivomod:orange_leaves[persistent=true]
setblock 24 -58 26 pivomod:orange_leaves[persistent=true]
setblock 20 -57 25 pivomod:orange_leaves[persistent=true]
setblock 20 -57 26 pivomod:orange_leaves[persistent=true]
setblock 21 -57 23 pivomod:orange_leaves[persistent=true]
setblock 21 -57 24 pivomod:orange_leaves[persistent=true]
setblock 21 -57 25 pivomod:orange_leaves[persistent=true]
setblock 21 -57 26 pivomod:orange_leaves[persistent=true]
setblock 21 -57 27 pivomod:orange_leaves[persistent=true]
setblock 22 -57 23 pivomod:orange_leaves[persistent=true]
setblock 22 -57 24 pivomod:orange_leaves[persistent=true]
setblock 22 -57 26 pivomod:orange_leaves[persistent=true]
setblock 22 -57 27 pivomod:orange_leaves[persistent=true]
setblock 23 -57 23 pivomod:orange_leaves[persistent=true]
setblock 23 -57 24 pivomod:orange_leaves[persistent=true]
setblock 23 -57 25 pivomod:orange_leaves[persistent=true]
setblock 23 -57 26 pivomod:orange_leaves[persistent=true]
setblock 23 -57 27 pivomod:orange_leaves[persistent=true]
setblock 24 -57 24 pivomod:orange_leaves[persistent=true]
setblock 24 -57 25 pivomod:orange_leaves[persistent=true]
setblock 24 -57 26 pivomod:orange_leaves[persistent=true]
setblock 20 -56 24 pivomod:orange_leaves[persistent=true]
setblock 20 -56 25 pivomod:orange_leaves[persistent=true]
setblock 20 -56 26 pivomod:orange_leaves[persistent=true]
setblock 21 -56 23 pivomod:orange_leaves[persistent=true]
setblock 21 -56 24 pivomod:orange_leaves[persistent=true]
setblock 21 -56 25 pivomod:orange_leaves[persistent=true]
setblock 21 -56 26 pivomod:orange_leaves[persistent=true]
setblock 21 -56 27 pivomod:orange_leaves[persistent=true]
setblock 22 -56 23 pivomod:orange_leaves[persistent=true]
setblock 22 -56 24 pivomod:orange_leaves[persistent=true]
setblock 22 -56 26 pivomod:orange_leaves[persistent=true]
setblock 22 -56 27 pivomod:orange_leaves[persistent=true]
setblock 23 -56 23 pivomod:orange_leaves[persistent=true]
setblock 23 -56 24 pivomod:orange_leaves[persistent=true]
setblock 23 -56 25 pivomod:orange_leaves[persistent=true]
setblock 23 -56 26 pivomod:orange_leaves[persistent=true]
setblock 23 -56 27 pivomod:orange_leaves[persistent=true]
setblock 24 -56 24 pivomod:orange_leaves[persistent=true]
setblock 24 -56 25 pivomod:orange_leaves[persistent=true]
setblock 24 -56 26 pivomod:orange_leaves[persistent=true]
setblock 21 -55 25 pivomod:orange_leaves[persistent=true]
setblock 22 -55 24 pivomod:orange_leaves[persistent=true]
setblock 22 -55 25 pivomod:orange_leaves[persistent=true]
setblock 22 -55 26 pivomod:orange_leaves[persistent=true]
setblock 23 -55 25 pivomod:orange_leaves[persistent=true]
setblock 22 -54 25 pivomod:orange_leaves[persistent=true]
setblock 23 -54 25 pivomod:orange_leaves[persistent=true]
setblock 21 -54 25 pivomod:orange_leaves[persistent=true]
setblock 22 -54 26 pivomod:orange_leaves[persistent=true]
setblock 22 -54 24 pivomod:orange_leaves[persistent=true]
setblock 23 -54 26 pivomod:orange_leaves[persistent=true]
setblock 30 -60 25 pivomod:orange_sapling
setblock 34 -60 19 pivomod:juniper_bush[berries=true]
setblock 34 -60 22 pivomod:juniper_bush[berries=true]
setblock 34 -60 25 pivomod:juniper_bush[berries=true]
setblock 18 -60 16 minecraft:oak_sign[rotation=8]{front_text:{messages:['{"text": "АПЕЛЬСИНОВАЯ РОЩА"}','{"text": "Ломайте листву:"}','{"text": "апельсины и саженцы"}','{"text": "5 апельсинов + бутылка"}']}}
setblock -12 -60 15 pivomod:heat_lamp[facing=up]
setblock -6 -60 15 pivomod:heat_lamp[facing=up]
setblock -10 -60 16 minecraft:stone_bricks
setblock -10 -60 15 pivomod:heat_lamp[facing=north]
setblock 4 -59 15 minecraft:stone
setblock 4 -60 15 pivomod:heat_lamp[facing=down]
gamerule doFireTick false
gamerule doMobSpawning false
time set day
weather clear
season set mid_spring
setworldspawn 0 -60 0
scoreboard players set #built pivomod_tb 1
say Pivomod test arena is ready
