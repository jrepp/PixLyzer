# PixLyzer

PixLyzer starts Minecraft's classes without a window or a server and writes down what it finds: ids, block states, shapes, hardness,
item properties, entity sizes and much more. [Minosoft](https://github.com/jrepp/Minosoft) reads this data.

This is a fork of [Bixilon's PixLyzer](https://gitlab.bixilon.de/bixilon/pixlyzer). The original runs on Yarn names and covers
Minecraft 1.14 to 1.20.4; it is unchanged on the `yarn` branch. This version runs on Mojang's names and covers 1.20.4 and 1.21.1.

## Usage

You need Java 21.

```sh
./gradlew generate -Pminecraft=1.21.1
```

Run one version at a time: two builds in the same folder disturb each other.

## Where the data is

The data is derived from Minecraft and is not published. It stays in one folder on your computer, `~/.local/share/pixlyzer`, or the one that
the environment variable `PIXLYZER_DATA` names. Both PixLyzer and Minosoft use it.

| Path | Content |
| --- | --- |
| `index.json` | The current file of every Minecraft version: `{"1.21.1": "<sha1>"}` |
| `hash/<first two characters>/<sha1>.mbf` | All data of a version in one file. This is what Minosoft loads. |
| `json/<version>/<topic>.json` | The same data to read and compare |

Refer to data by its Minecraft version, and to one exact state of it by the SHA-1. Equal input gives equal files, so anyone with the same commit
gets the same SHA-1. Minosoft pins it as `pixlyzer_hash` in `assets_properties.json`.

## Checking the data

Minecraft's own data generator knows the ids, block states and item properties too. Compare with its reports (1.21 and newer):

```sh
java -DbundlerMainClass=net.minecraft.data.Main -jar server.jar --reports
./gradlew generate checkReports -Pminecraft=1.21.1 -Preports=<directory with the reports>
```

## Adding a Minecraft version

1. Copy the newest folder in `src/` that starts with `mc` and name it after the version. `VersionData.kt` holds everything that differs
   between versions, the rest is shared.
2. Run `generate` and fix what does not compile. Reading a private field that no longer exists is an error, never a gap in the data.
3. Entity data that has no name yet is listed at the end. Add it to `src/main/resources/names.json`.

`names.json` also translates class names. They are part of the format, because Minosoft selects its block and item types by them, and
they are Yarn names for historical reasons. Classes that are not listed keep their Mojang name.

## Differences from the original data

The 1.20.4 data matches the original except for these corrections:

- Tint colors of block states are present. The original silently lost them.
- `is_collision_shape_full_block` is true for full blocks. It used to be a copy of `large_collision_shape`, which is true for walls and fences.
- `sound_type_pitch` is written whenever the pitch is not 1, not only when the volume is not 1.
- Decorated pots have their own sounds, and pitcher crops have an outline.
- `work_station` is gone. It was always -1.
- The names of a few sound groups are Mojang's.

Since 1.21 the server sends enchantments and paintings. The files contain those of a vanilla server, with the same ids.

## Generated data

- Blocks: states, shapes, hardness, explosion resistance, light, tints, sounds
- Items: stack size, durability, rarity, food, tools, armor, music discs, spawn eggs
- Entities: size, attributes, entity data with names, class hierarchy
- Fluids, particles, sounds and sound groups, status effects, potions, enchantments, paintings
- Block entities, container types, command argument types, statistics, villager professions and types, points of interest
- Fuel times, fire spread, map colors

Not included: biomes, dimensions and chat types, which the server sends, and models.
