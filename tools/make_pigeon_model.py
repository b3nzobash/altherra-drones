#!/usr/bin/env python3
"""3D-модель поштового голуба для Altherra Drones. Сизий голуб: пухкі груди, зелено-фіолетовий відлив на шиї,
біла восковиця над дзьобом, помаранчеві очі, дві чорні смуги на крилах, темна смуга на хвості, червоні лапки.
pigeon — сидить (іконка, рука; дивиться на гравця), pigeon_up / pigeon_down — крила вгору/вниз для махання в польоті.
Текстури — ванільні. Запуск із кореня репозиторію: python3 tools/make_pigeon_model.py"""
import json

ASSETS = "src/main/resources/assets/altherra"
SIDES = ("north", "south", "east", "west", "up", "down")
TEX = {
    "particle": "minecraft:block/light_gray_wool",
    "body": "minecraft:block/light_gray_wool",
    "breast": "minecraft:block/light_gray_concrete_powder",
    "wing": "minecraft:block/gray_wool",
    "bar": "minecraft:block/black_wool",
    "head": "minecraft:block/gray_concrete",
    "neck": "minecraft:block/cyan_terracotta",
    "neck2": "minecraft:block/purple_terracotta",
    "beak": "minecraft:block/black_concrete",
    "cere": "minecraft:block/white_concrete",
    "eye": "minecraft:block/orange_concrete",
    "pupil": "minecraft:block/black_concrete",
    "tail": "minecraft:block/gray_concrete",
    "leg": "minecraft:block/red_terracotta",
}


def cube(frm, to, tex, rotation=None):
    e = {"from": frm, "to": to, "faces": {f: {"texture": "#" + tex} for f in SIDES}}
    if rotation:
        e["rotation"] = rotation
    return e


def body():
    """Тулуб, голова, хвіст — спільні для всіх положень. Дзьоб — на північ (−Z)."""
    return [
        cube([5.5, 5, 4], [10.5, 9.5, 11], "body"),          # тулуб
        cube([6, 4.6, 2.4], [10, 9.2, 4.6], "breast"),       # пухкі груди
        cube([6.3, 4.3, 3], [9.7, 5, 9], "breast"),          # черевце
        cube([6, 6, 11], [10, 9, 13], "body"),               # поперек
        cube([6.4, 8.4, 2], [9.6, 10.8, 4.6], "neck"),       # шия з відливом
        cube([6.3, 8, 3.6], [9.7, 9, 4.8], "neck2"),
        cube([6.75, 10.4, 0.8], [9.25, 13, 3.6], "head"),    # голова
        cube([7.4, 11.4, 0.2], [8.6, 12.1, 0.8], "cere"),    # біла восковиця
        cube([7.6, 10.9, -1], [8.4, 11.5, 0.8], "beak"),     # дзьоб
        cube([6.6, 11.7, 1.4], [6.75, 12.5, 2.2], "eye"),    # очі
        cube([6.55, 11.9, 1.6], [6.7, 12.3, 2], "pupil"),
        cube([9.25, 11.7, 1.4], [9.4, 12.5, 2.2], "eye"),
        cube([9.3, 11.9, 1.6], [9.45, 12.3, 2], "pupil"),
        cube([6.5, 7, 13], [9.5, 8, 16.2], "tail"),          # хвіст
        cube([6.5, 6.95, 16.2], [9.5, 8.05, 17.2], "bar"),   # темна смуга на кінці хвоста
    ]


def folded_wings():
    """Складені крила вздовж боків, з двома чорними смугами."""
    els = []
    for x0, x1 in ((5, 5.6), (10.4, 11)):
        els.append(cube([x0, 6.2, 4.2], [x1, 9.4, 13.5], "wing"))
        els.append(cube([x0 - 0.05, 6.8, 9.2], [x1 + 0.05, 7.4, 12], "bar"))
        els.append(cube([x0 - 0.05, 7.8, 9.6], [x1 + 0.05, 8.4, 12.6], "bar"))
    return els


def legs():
    return [
        cube([6.9, 2.2, 6], [7.6, 4.6, 6.7], "leg"),
        cube([8.4, 2.2, 6], [9.1, 4.6, 6.7], "leg"),
        cube([6.6, 2, 5], [7.9, 2.4, 7], "leg"),             # лапки
        cube([8.1, 2, 5], [9.4, 2.4, 7], "leg"),
    ]


def spread_wings(angle):
    """Розправлені крила зі смугами; angle: +45 угору, −45 униз, 0 — рівно (ковзання)."""
    left = {"angle": -angle, "axis": "z", "origin": [5.5, 9, 8]} if angle else None
    right = {"angle": angle, "axis": "z", "origin": [10.5, 9, 8]} if angle else None
    return [
        cube([-0.5, 8.6, 4.5], [5.5, 9.2, 12], "wing", left),
        cube([10.5, 8.6, 4.5], [16.5, 9.2, 12], "wing", right),
        cube([-2.5, 8.62, 7], [-0.5, 9.18, 12], "wing", left),      # махові пера
        cube([16.5, 8.62, 7], [18.5, 9.18, 12], "wing", right),
        cube([1, 8.55, 9], [5.5, 9.25, 9.8], "bar", left),          # смуги на крилах
        cube([1.5, 8.55, 10.6], [5.5, 9.25, 11.4], "bar", left),
        cube([10.5, 8.55, 9], [15, 9.25, 9.8], "bar", right),
        cube([10.5, 8.55, 10.6], [14.5, 9.25, 11.4], "bar", right),
    ]


# Сидячий голуб дивиться на гравця: у грі ніс моделі (північ) у руці й в інвентарі розвернуто до камери.
DISPLAY = {
    "gui": {"rotation": [20, 25, 0], "translation": [0, 0.5, 0], "scale": [0.95, 0.95, 0.95]},
    "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "fixed": {"scale": [1, 1, 1]},
    "head": {"translation": [0, 9, 0], "scale": [0.8, 0.8, 0.8]},
    "thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 1.5, -1], "scale": [0.5, 0.5, 0.5]},
    "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 1.5, -1], "scale": [0.5, 0.5, 0.5]},
    "firstperson_righthand": {"rotation": [0, 160, 0], "translation": [0, 2, 0], "scale": [0.6, 0.6, 0.6]},
    "firstperson_lefthand": {"rotation": [0, 200, 0], "translation": [0, 2, 0], "scale": [0.6, 0.6, 0.6]},
}

models = {
    "pigeon": body() + folded_wings() + legs(),
    "pigeon_up": body() + spread_wings(45),
    "pigeon_down": body() + spread_wings(-45),
    "pigeon_glide": body() + spread_wings(0),
}
for name, els in models.items():
    with open(f"{ASSETS}/models/item/{name}.json", "w") as f:
        json.dump({"textures": TEX, "elements": els, "display": DISPLAY}, f, indent=1)
    with open(f"{ASSETS}/items/{name}.json", "w") as f:
        json.dump({"model": {"type": "minecraft:model", "model": f"altherra:item/{name}"}}, f, indent=1)
print("ok")
