#!/usr/bin/env python3
"""3D-модель поштового голуба для Altherra Drones: два положення крил (угору / вниз) для махання в польоті й іконка предмета.
Текстури — ванільні. Запуск із кореня репозиторію: python3 tools/make_pigeon_model.py"""
import json
import os

ASSETS = "src/main/resources/assets/altherra"
SIDES = ("north", "south", "east", "west", "up", "down")
TEX = {
    "particle": "minecraft:block/light_gray_wool",
    "body": "minecraft:block/light_gray_wool",
    "wing": "minecraft:block/gray_wool",
    "head": "minecraft:block/gray_concrete",
    "neck": "minecraft:block/cyan_terracotta",
    "neck2": "minecraft:block/purple_terracotta",
    "beak": "minecraft:block/black_concrete",
    "cere": "minecraft:block/white_concrete",
    "eye": "minecraft:block/orange_concrete",
    "tail": "minecraft:block/gray_concrete",
}


def cube(frm, to, tex, rotation=None):
    e = {"from": frm, "to": to, "faces": {f: {"texture": "#" + tex} for f in SIDES}}
    if rotation:
        e["rotation"] = rotation
    return e


def pigeon(wings):
    """Голуб уздовж Z, дзьоб — на північ. wings: 1 — крила вгору, −1 — вниз, 0 — розправлені (іконка)."""
    els = [
        cube([6, 6, 4], [10, 9.5, 12], "body"),             # тулуб
        cube([6.5, 6.5, 12], [9.5, 8.5, 13.5], "body"),
        cube([6.3, 8.2, 3], [9.7, 10.4, 5.2], "neck"),       # шия з відливом
        cube([6.4, 7.6, 3.4], [9.6, 8.6, 5], "neck2"),
        cube([6.6, 9.4, 1], [9.4, 12, 4], "head"),           # голова
        cube([7.5, 10, 0], [8.5, 10.8, 1], "beak"),          # дзьоб
        cube([7.4, 10.8, 0.6], [8.6, 11.3, 1.4], "cere"),    # біла восковиця
        cube([6.5, 10.6, 1.8], [6.6, 11.4, 2.6], "eye"),
        cube([9.4, 10.6, 1.8], [9.5, 11.4, 2.6], "eye"),
        cube([6.4, 7.6, 13.5], [9.6, 8.2, 17.5], "tail"),    # хвіст віялом
    ]
    angle = {1: 45, -1: -45, 0: 0}[wings]
    # ліве крило (x < 6) і праве (x > 10); обертання навколо осі Z біля плеча
    left = {"angle": -angle, "axis": "z", "origin": [6, 9, 8]} if angle else None
    right = {"angle": angle, "axis": "z", "origin": [10, 9, 8]} if angle else None
    els.append(cube([0, 8.6, 5], [6, 9.2, 11.5], "wing", left))
    els.append(cube([10, 8.6, 5], [16, 9.2, 11.5], "wing", right))
    els.append(cube([-1.5, 8.6, 7], [0, 9.2, 11], "wing", left))     # махові пера
    els.append(cube([16, 8.6, 7], [17.5, 9.2, 11], "wing", right))
    return els


DISPLAY = {
    "gui": {"rotation": [30, 135, 0], "translation": [0, 0, 0], "scale": [0.85, 0.85, 0.85]},
    "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "fixed": {"scale": [1, 1, 1]},
    "thirdperson_righthand": {"rotation": [0, 180, 0], "translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "thirdperson_lefthand": {"rotation": [0, 180, 0], "translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "firstperson_righthand": {"rotation": [0, 135, 0], "translation": [0, 2, 0], "scale": [0.55, 0.55, 0.55]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 2, 0], "scale": [0.55, 0.55, 0.55]},
}

models = {"pigeon": pigeon(0), "pigeon_up": pigeon(1), "pigeon_down": pigeon(-1)}
for name, els in models.items():
    with open(f"{ASSETS}/models/item/{name}.json", "w") as f:
        json.dump({"textures": TEX, "elements": els, "display": DISPLAY}, f, indent=1)
    with open(f"{ASSETS}/items/{name}.json", "w") as f:
        json.dump({"model": {"type": "minecraft:model", "model": f"altherra:item/{name}"}}, f, indent=1)
print("ok")
