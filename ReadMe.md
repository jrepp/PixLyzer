# PixLyzer

This tool acts like a minecraft jar mod. It generates all kind of data for versions after `1.14.4`. This is just the repository for the program, if you search for data, check here:
https://gitlab.bixilon.de/bixilon/pixlyzer-data

## Contributing

I'd be happy. Just make a PR and ensure, it is working for most versions (And please test with: `latest`, `1.16.5`, `1.16.2`, `1.15.2`, `1.14.4`). Also tell me, if I should regenerate the assets for older versions.


## Generated data

- All ids
- Entity data
    - Entity id, sizes, health, modifiers
    - Identifier, Inherits
    - Meta data
    - More
- Items
    - Diggable bloks
    - Spawn eggs tint colors
    - Dig speeds
    - Valid slots (for armor)
    - Way more!
- Dimensions
- Blocks
    - Models
    - States
    - Explosion resistance
    - Sound effects
    - Tint colors (for redstone, etc)
    - Speed and Jump modifiers
    - Way more!
- Biomes
    - Tint colors
    - Temperature, Scale, Downfall, etc
    - Sky, fog color, etc
- Biome categories
- Biome precipations
- Block entities
- Creative inventory tabs
- Enchantments
    - Min/Max Level
    - Categories
- Rarities
- Menu Types (aka inventories)
- Mob effects
    - Modifiers
- Motives
    - Sizes
- Sounds
- Villager data
    - Professions
    - Points of interest
    - Types
- Particles
    - Models
- Statistics
- General version information
  - Version name
  - Protocol version
  - Data version
- Block entities
- Sounds
  - Categories
  - Sounds

## Dependencies

- Maven
- [MC-Remapper](https://github.com/HeartPattern/MC-Remapper)
- [objenesis](https://github.com/easymock/objenesis)
- Kotlin
- [ujson](https://pypi.org/project/ujson/)
