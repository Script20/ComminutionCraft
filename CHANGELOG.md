# Changelog

## 0.12.0 - Minecraft 1.21.1 (2026-12-01)

### Added
- **Upgrade cards come back when you craft with a machine.** A machine picked up with the Wrench keeps its upgrades;
  crafting it into something else (the next tier's machine, a factory with a Factory Upgrade Kit, and so on) now leaves
  its Speed, Energy, Gas and Liquid upgrades in the crafting grid instead of using them up.

### Changed
- **Ore Miner:** pressing Start begins again from the first chunk, so a filter you change while it's stopped is used
  straight away.

### Fixed
- **Recipes in packs with Almost Unified (e.g. All The Mods):** every Singularity Processor recipe and the
  smelting/blasting of other mods' granulated metals (tin, lead, silver, nickel, zinc, aluminum, osmium, uranium)
  failed to load ("No key tag" in the log). With no recipes the Singularity Processor refused all ore, including from
  Item Pipes. They load again and give the unified item.
- **Pipes on Output faces:** a Plasma Cable or Fluid Pipe didn't connect to a Fluid Tank's (or machine's) Output face,
  so fluid couldn't be piped out of it.
- **Electrolyser, Isotope Separator, Tritium Breeder, Plasma Generator:** the Upgrades panel showed every upgrade as
  "Not used here". They now take their Speed, Energy and Gas / Liquid upgrades.
- **Fennec Fox:** the tail hangs down instead of pointing up, and a sitting fox no longer sinks into the ground.

## 0.11.0 - Minecraft 1.21.1 (2026-11-29)
- First release for Minecraft 1.21.1 / NeoForge 21.1: everything in Comminution Craft 0.11.0 for 26.1.
