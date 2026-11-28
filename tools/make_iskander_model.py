#!/usr/bin/env python3
"""3D-моделі для Altherra Drones: пускова установка (порожня, з «Іскандером», з «Нептуном»), ракети й ППО «Гепард» і «Patriot».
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
    "green": "minecraft:block/green_concrete",
    "lime": "minecraft:block/lime_terracotta",
    "cyan": "minecraft:block/cyan_terracotta",
    "yellow": "minecraft:block/yellow_concrete",
}


def launcher(loaded, neptune=False):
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
    if neptune:                                                 # «Нептун» на рамі
        els += [
            cube([6.5, 10, 15], [9.5, 28, 18], "cyan"),
            cube([7, 28, 15.5], [9, 30.5, 17.5], "gray"),
            cube([7.6, 30.5, 16.1], [8.4, 31.5, 16.9], "dark"),
            cube([3, 18, 16.1], [13, 22, 16.9], "gray"),        # крила
            cube([5, 10, 16.1], [11, 12.5, 16.9], "gray"),      # хвостове оперення
            cube([7.6, 10, 13], [8.4, 12.5, 20], "gray"),
            cube([7, 14, 18], [9, 19, 19], "dark"),             # повітрозабірник
        ]
    elif loaded:                                                # ракета на рамі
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


def neptune():
    """Крилата ракета вздовж осі Z, ніс — на північ."""
    return [
        cube([6.5, 6.5, -9], [9.5, 9.5, 18], "cyan"),
        cube([7, 7, -12], [9, 9, -9], "gray"),
        cube([7.5, 7.5, -13], [8.5, 8.5, -12], "dark"),
        cube([0, 7.6, 1], [16, 8.4, 6], "gray"),                # крила
        cube([3.5, 7.6, 14], [12.5, 8.4, 18], "gray"),          # стабілізатори
        cube([7.6, 9.5, 13], [8.4, 13.5, 18], "gray"),
        cube([7, 5, 4], [9, 6.5, 12], "dark"),                  # повітрозабірник знизу
        cube([7, 7, 18], [9, 9, 20], "dark"),                   # сопло
        cube([6.45, 6.45, -3], [9.55, 9.55, -2], "yellow"),
    ]


def gepard():
    """ППО ближньої дії: гусенична машина з баштою, двома стволами й радаром. Перед — на північ."""
    els = [
        cube([1.5, 2, -8], [14.5, 7, 22], "olive"),             # корпус
        cube([0, 0, -7], [2, 4, 21], "dark"),                   # гусениці
        cube([14, 0, -7], [16, 4, 21], "dark"),
        cube([3.5, 7, 0], [12.5, 13, 12], "olive"),             # башта
        cube([5, 13, 9], [11, 14, 11], "gray"),
        cube([7.5, 14, 9.5], [8.5, 18, 10.5], "metal"),         # щогла радара
        cube([4, 17, 9.75], [12, 21, 10.25], "metal", rotation={"angle": -22.5, "axis": "x", "origin": [8, 17, 10]}),  # радар
        cube([1, 9, -6], [3.5, 12, 6], "olive"),                # бокові блоки гармат
        cube([12.5, 9, -6], [15, 12, 6], "olive"),
    ]
    for x in (1.75, 13.25):                                     # стволи, задрані вгору
        els.append(cube([x, 10, -16], [x + 1, 11, -6], "dark", rotation={"angle": 22.5, "axis": "x", "origin": [8, 10.5, -6]}))
    return els


def patriot():
    """ППО дальньої дії: тягач і пускова з чотирма контейнерами під кутом. Перед — на північ."""
    els = [
        cube([2, 4, -8], [14, 7, 24], "olive"),                 # рама
        cube([2, 7, -8], [14, 14, -2], "olive"),                # кабіна
        cube([3, 9.5, -8.3], [13, 13, -8], "glass", faces=("north",)),
        cube([3, 7, 16], [13, 9, 23], "gray"),                  # поворотна опора
    ]
    for z in (-6, 2, 14, 20):
        els.append(cube([0, 0, z], [2, 4, z + 4], "dark"))
        els.append(cube([14, 0, z], [16, 4, z + 4], "dark"))
    rot = {"angle": 45, "axis": "x", "origin": [8, 8, 22]}     # залп — уперед над кабіною
    for x0 in (2.5, 8.25):                                      # 2×2 контейнери
        for y0 in (8, 13.25):
            els.append(cube([x0, y0, 2], [x0 + 5.25, y0 + 5, 22], "lime", rotation=rot))
            els.append(cube([x0 + 0.5, y0 + 0.5, 1.8], [x0 + 4.75, y0 + 4.5, 2], "dark", rotation=rot, faces=("north",)))
    return els


def pac3():
    """Ракета-перехоплювач (предмет) вздовж Z, ніс на північ."""
    return [
        cube([6.5, 6.5, -10], [9.5, 9.5, 18], "white"),
        cube([7, 7, -13], [9, 9, -10], "white"),
        cube([7.5, 7.5, -14], [8.5, 8.5, -13], "dark"),
        cube([6.45, 6.45, -6], [9.55, 9.55, -5], "red"),
        cube([4, 7.6, 13], [12, 8.4, 18], "gray"),
        cube([7.6, 4, 13], [8.4, 12, 18], "gray"),
    ]


def javelin_tube():
    """Труба Javelin з блоком наведення (CLU) збоку. Вздовж Z, перед — на північ."""
    return [
        cube([6, 6, -10], [10, 10, 26], "olive"),               # труба
        cube([5.5, 5.5, -11], [10.5, 10.5, -9], "dark"),        # передній ковпак
        cube([5.5, 5.5, 25], [10.5, 10.5, 27], "dark"),         # задній ковпак
        cube([10, 5, 2], [15, 11, 10], "gray"),                 # блок наведення
        cube([10.5, 7, 1.6], [14.5, 10, 2], "glass", faces=("north",)),
        cube([11, 5.5, 10], [14, 9.5, 12], "dark"),             # окуляр
        cube([7, 3, 4], [9, 6, 8], "dark"),                     # руків'я
        cube([7.5, 10, 18], [8.5, 11.5, 20], "dark"),           # ремінь
    ]


def javelin_missile():
    """Ракета Javelin у польоті: вздовж Z, ніс на північ."""
    return [
        cube([6.75, 6.75, -6], [9.25, 9.25, 12], "olive"),
        cube([7.1, 7.1, -8], [8.9, 8.9, -6], "dark"),
        cube([4.5, 7.7, -2], [11.5, 8.3, 2], "gray"),           # передні крильця
        cube([7.7, 4.5, -2], [8.3, 11.5, 2], "gray"),
        cube([4, 7.7, 9], [12, 8.3, 12], "gray"),               # хвостові
        cube([7.7, 4, 9], [8.3, 12, 12], "gray"),
        cube([7.25, 7.25, 12], [8.75, 8.75, 13], "dark"),
    ]


# Труба Javelin довга (38 пікселів), тож масштаб малий: інакше в руці вона дістає до самої камери.
# Перша особа: гра ставить предмет у правий нижній кут (0.56, −0.52, −0.72) і центрує модель; ніс труби (північ) — уперед.
# Третя особа: «уперед від долоні» — це вісь Y предмета (тому ванільна підзорна труба змодельована вздовж Y).
# Поворот [90, 0, 0] кладе нашу трубу (вздовж Z) так само, як підзорну, а зсув [0, −2, 0] — як у неї.
DISPLAY_TUBE = {
    "gui": {"rotation": [30, 135, 0], "scale": [0.42, 0.42, 0.42]},
    "ground": {"translation": [0, 2, 0], "scale": [0.3, 0.3, 0.3]},
    "fixed": {"rotation": [0, 90, 0], "scale": [0.45, 0.45, 0.45]},
    "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [0, -2, 0], "scale": [0.45, 0.45, 0.45]},
    "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [0, -2, 0], "scale": [0.45, 0.45, 0.45]},
    "firstperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.3, 0.3, 0.3]},
    "firstperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.3, 0.3, 0.3]},
}


# Javelin у прицілі (затиснуто ПКМ): труба на плечі, ближче до центру й вище — «готове положення».
DISPLAY_TUBE_AIM = dict(DISPLAY_TUBE)
DISPLAY_TUBE_AIM.update({
    # на плечі: правіше від центру, трохи нижче очей, кінець труби — перед камерою, а не за нею
    "firstperson_righthand": {"rotation": [0, 0, 0], "translation": [-4, 6, 0], "scale": [0.34, 0.34, 0.34]},
    "firstperson_lefthand": {"rotation": [0, 0, 0], "translation": [4, 6, 0], "scale": [0.34, 0.34, 0.34]},
    "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [0, -2, 0], "scale": [0.45, 0.45, 0.45]},
    "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [0, -2, 0], "scale": [0.45, 0.45, 0.45]},
})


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
    "iskander_launcher_neptune": (launcher(False, True), DISPLAY_TRUCK),
    "neptune_missile": (neptune(), DISPLAY_MISSILE),
    "ad_gepard": (gepard(), DISPLAY_TRUCK),
    "ad_patriot": (patriot(), DISPLAY_TRUCK),
    "patriot_missile": (pac3(), DISPLAY_MISSILE),
    "javelin": (javelin_tube(), DISPLAY_TUBE),
    "javelin_aim": (javelin_tube(), DISPLAY_TUBE_AIM),
    "javelin_missile": (javelin_missile(), DISPLAY_MISSILE),
}
os.makedirs(f"{ASSETS}/models/item", exist_ok=True)
os.makedirs(f"{ASSETS}/items", exist_ok=True)
for name, (els, display) in models.items():
    with open(f"{ASSETS}/models/item/{name}.json", "w") as f:
        json.dump({"textures": TEX, "elements": els, "display": display}, f, indent=1)
    with open(f"{ASSETS}/items/{name}.json", "w") as f:
        json.dump({"model": {"type": "minecraft:model", "model": f"altherra:item/{name}"}}, f, indent=1)
# Javelin: поки використовується (ПКМ) — модель «у прицілі».
with open(f"{ASSETS}/items/javelin.json", "w") as f:
    json.dump({"model": {"type": "minecraft:condition", "property": "minecraft:using_item",
                         "on_true": {"type": "minecraft:model", "model": "altherra:item/javelin_aim"},
                         "on_false": {"type": "minecraft:model", "model": "altherra:item/javelin"}}}, f, indent=1)
if os.path.exists(f"{ASSETS}/items/javelin_aim.json"):
    os.remove(f"{ASSETS}/items/javelin_aim.json")
print("ok")
