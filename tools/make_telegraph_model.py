#!/usr/bin/env python3
"""3D-модель телеграфного апарата для Altherra Drones: дерев'яна основа, ключ Морзе, мідні котушки, рулон стрічки.
Текстури — ванільні. Запуск із кореня репозиторію: python3 tools/make_telegraph_model.py"""
import json

ASSETS = "src/main/resources/assets/altherra"
SIDES = ("north", "south", "east", "west", "up", "down")
TEX = {
    "particle": "minecraft:block/dark_oak_planks",
    "wood": "minecraft:block/dark_oak_planks",
    "brass": "minecraft:block/gold_block",
    "copper": "minecraft:block/copper_block",
    "coil": "minecraft:block/cut_copper",
    "knob": "minecraft:block/black_concrete",
    "paper": "minecraft:block/white_wool",
    "iron": "minecraft:block/iron_block",
}


def cube(frm, to, tex):
    return {"from": frm, "to": to, "faces": {f: {"texture": "#" + tex} for f in SIDES}}


els = [
    cube([1, 0, 2], [15, 2, 14], "wood"),          # основа
    cube([2, 2, 3], [14, 2.5, 13], "wood"),
    cube([7, 2.5, 3], [9, 3.5, 11], "brass"),      # важіль ключа
    cube([6.5, 3.5, 3], [9.5, 5, 5.5], "knob"),    # ручка ключа
    cube([7.25, 2.5, 10.5], [8.75, 4.5, 12], "brass"),  # вісь
    cube([2.5, 2.5, 8], [5.5, 7, 11], "coil"),     # котушки звуковика
    cube([10.5, 2.5, 8], [13.5, 7, 11], "coil"),
    cube([2.5, 7, 8.5], [13.5, 8, 10.5], "copper"),  # якір
    cube([3.5, 2.5, 11.5], [12.5, 5, 13.5], "paper"),   # рулон стрічки
    cube([3, 3, 12], [3.5, 4.5, 13], "iron"),
    cube([12.5, 3, 12], [13, 4.5, 13], "iron"),
    cube([2, 2.5, 3], [3, 4, 4], "copper"),        # клеми для лінії
    cube([13, 2.5, 3], [14, 4, 4], "copper"),
]
display = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 2, 0], "scale": [0.8, 0.8, 0.8]},
    "ground": {"translation": [0, 2, 0], "scale": [0.4, 0.4, 0.4]},
    "fixed": {"scale": [1, 1, 1]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.4, 0.4, 0.4]},
    "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 2, 0], "scale": [0.45, 0.45, 0.45]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 2, 0], "scale": [0.45, 0.45, 0.45]},
}
with open(f"{ASSETS}/models/item/telegraph.json", "w") as f:
    json.dump({"textures": TEX, "elements": els, "display": display}, f, indent=1)
with open(f"{ASSETS}/items/telegraph.json", "w") as f:
    json.dump({"model": {"type": "minecraft:model", "model": "altherra:item/telegraph"}}, f, indent=1)
print("ok")
