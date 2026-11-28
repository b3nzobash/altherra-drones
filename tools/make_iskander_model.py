#!/usr/bin/env python3
"""3D-моделі ракетного комплексу для Altherra Drones: пускова установка (порожня й заряджена) і ракета в польоті.
Текстури — ванільні. Запуск із кореня репозиторію: python3 tools/make_iskander_model.py"""
import json
import os

ASSETS = "src/main/resources/assets/altherra"
SIDES = ("north", "south", "east", "west", "up", "down")


def cube(frm, to, tex, rotation=None, faces=SIDES):
    e = {"from": frm, "to": to, "faces": {f: {"texture": "#" + (tex[f] if isinstance(tex, dict) else tex)} for f in faces}}
    if rotation:
        e["rotation"] = rotation
    return e


TEX = {
    "particle": "minecraft:block/green_terracotta",
    "olive": "minecraft:block/green_terracotta",
    "dark": "minecraft:block/black_concrete",
    "metal": "minecraft:block/iron_block",
    "glass": "minecraft:block/light_blue_stained_glass",
    "white": "minecraft:block/white_concrete",
    "gray": "minecraft:block/gray_concrete",
    "red": "minecraft:block/red_concrete",
}


def launcher(loaded):
    """Вантажівка-пускова (довжина 2 блоки, перед — на північ), рама вертикально ззаду."""
    els = [
        cube([2, 4, -8], [14, 7, 24], "olive"),                 # рама шасі
        cube([2, 7, -8], [14, 14, -1], "olive"),                # кабіна
        cube([3, 9.5, -8.3], [13, 13, -8], "glass", faces=("north",)),  # лобове скло
        cube([1.5, 7, 0], [14.5, 9, 14], "olive"),              # кузов під раму
        cube([5.5, 7, 14], [10.5, 9, 22], "metal"),             # опора рами
        cube([6.5, 9, 18], [9.5, 31, 20], "metal"),             # вертикальна рама
        cube([5, 9, 15], [11, 10, 21], "gray"),                 # поворотна площадка
    ]
    for z in (-6, 2, 12, 20):                                  # колеса
        els.append(cube([0, 0, z], [2, 4, z + 4], "dark"))
        els.append(cube([14, 0, z], [16, 4, z + 4], "dark"))
    if loaded:                                                  # ракета на рамі
        els += [
            cube([6.25, 10, 14.75], [9.75, 29, 18.25], "white"),
            cube([6.25, 20, 14.7], [9.75, 21, 18.3], "red"),
            cube([6.9, 29, 15.4], [9.1, 31, 17.6], "white"),
            cube([7.5, 31, 16], [8.5, 32, 17], "gray"),
            cube([5, 10, 16], [11, 13, 17], "gray"),            # стабілізатори
            cube([7.5, 10, 13.5], [8.5, 13, 19.5], "gray"),
        ]
    return els


def missile():
    """Ракета вздовж осі Z, ніс — на північ (напрямок польоту)."""
    return [
        cube([6, 6, -8], [10, 10, 20], "white"),
        cube([5.95, 5.95, 2], [10.05, 10.05, 3], "red"),
        cube([6.6, 6.6, -12], [9.4, 9.4, -8], "white"),
        cube([7.3, 7.3, -14], [8.7, 8.7, -12], "gray"),
        cube([6.5, 6.5, 20], [9.5, 9.5, 23], "dark"),          # сопло
        cube([3, 7.6, 15], [13, 8.4, 20], "gray"),             # стабілізатори
        cube([7.6, 3, 15], [8.4, 13, 20], "gray"),
    ]


DISPLAY_TRUCK = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, -2, 0], "scale": [0.4, 0.4, 0.4]},
    "ground": {"translation": [0, 2, 0], "scale": [0.3, 0.3, 0.3]},
    "fixed": {"scale": [1, 1, 1]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2, 0], "scale": [0.25, 0.25, 0.25]},
    "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2, 0], "scale": [0.25, 0.25, 0.25]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 2, 0], "scale": [0.3, 0.3, 0.3]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 2, 0], "scale": [0.3, 0.3, 0.3]},
}
DISPLAY_MISSILE = {
    "gui": {"rotation": [0, 90, -45], "scale": [0.5, 0.5, 0.5]},
    "ground": {"translation": [0, 2, 0], "scale": [0.4, 0.4, 0.4]},
    "fixed": {"scale": [1, 1, 1]},
    "thirdperson_righthand": {"rotation": [0, 90, 0], "translation": [0, 2, 0], "scale": [0.4, 0.4, 0.4]},
    "thirdperson_lefthand": {"rotation": [0, 90, 0], "translation": [0, 2, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_righthand": {"rotation": [0, 90, 25], "translation": [0, 2, 0], "scale": [0.45, 0.45, 0.45]},
    "firstperson_lefthand": {"rotation": [0, -90, 25], "translation": [0, 2, 0], "scale": [0.45, 0.45, 0.45]},
}

models = {
    "iskander_launcher": (launcher(False), DISPLAY_TRUCK),
    "iskander_launcher_loaded": (launcher(True), DISPLAY_TRUCK),
    "iskander_missile": (missile(), DISPLAY_MISSILE),
}
os.makedirs(f"{ASSETS}/models/item", exist_ok=True)
os.makedirs(f"{ASSETS}/items", exist_ok=True)
for name, (els, display) in models.items():
    with open(f"{ASSETS}/models/item/{name}.json", "w") as f:
        json.dump({"textures": TEX, "elements": els, "display": display}, f, indent=1)
    with open(f"{ASSETS}/items/{name}.json", "w") as f:
        json.dump({"model": {"type": "minecraft:model", "model": f"altherra:item/{name}"}}, f, indent=1)
print("ok")
