# Tomes and Libs

A utility library for Minecraft NeoForge mods, specifically designed for **Dragon Magic and Relics** and **Factions and Curiosities**.

## Purpose
This library allows developers to create "Dragon Magic Items" within various mods without requiring *Dragon Magic and Relics* as a hard dependency. It eliminates the need for complex proxies or boilerplate code, providing a streamlined API for cross-mod compatibility.

## Features
- **API for Items:** Base classes and interfaces for creating magical tomes, scrolls, and other curiosities.
- **Curio Families:** `CurioRegistry` lets a mod define which curios cannot be worn together (e.g. the tiers of one item); the library checks it when a curio is equipped and adds the tooltip line.
- **Damage Adjustment:** `IDamageAdjustmentItem` lets curios scale the damage their wearer deals or takes; the library applies the adjustments itself.

## Related Mods
- [Dragon Magic and Relics](https://github.com/Joh0210/DragonMagicAndRelics)
- [Factions and Curiosities](https://github.com/Joh0210/FactionsAndCuriosities)
