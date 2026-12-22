# Changelog

## 0.17.0 - Minecraft 1.21.1 (2026-12-22)

### Added
- **Energy tab:** every machine that takes upgrades has a red bolt tab on the left of its GUI, showing the power it is
  using right now and the energy it has stored.
- **Blocks of raw ore in machines:** granulators, washers, the Froth Flotation Cell and the Singularity Processor take
  blocks of raw ore: nine times the result for nine times the time, power and fluids. This works for other mods' raw ore
  blocks too.
- **Antimatter Electrolyser:** makes hydrogen four times as fast as the Electrolyser (40 mB/t) and its tanks are four
  times as big (32,000 mB). Crafted from an Electrolyser, whose upgrade cards you get back.
- **Creative Energy Battery side config:** right-click it to choose which faces give power.

### Changed
- **Atmospheric Water Generator runs on water sources:** it now needs a water source block on its left and right, which
  it never uses up. With both it makes 256 mB/t in plains, more in humid biomes and less in dry ones, half with only one,
  and double with an Air Filter. **Generators you already placed stop until they have water beside them.**
- **Fusion Reactor Ports are Input or Output as a whole:** switch one with the Wrench; an Output port is orange. Input
  takes fuel pellets and plasma, Output gives power and tritium. **A port that did both becomes Output, so your reactor
  may need another Input port.**
- **The Circuit Assembler is now called the Assembler.**
- **New buttons:** the Item Pipe, Fluid Pipe and Ore Miner GUIs have new icons, and the miner's Fill and Drops buttons
  show the real blocks.
- **JEI:** each machine's time is written under its recipe instead of being cut off, fluid amounts and chances are shown
  when you hover, and generators have a new power icon.
- **Multiblock controllers match their casing:** the top lines up with the blocks around it whichever way it faces, and
  the controller lights up with the rest while running.
- **Cleaner looks:** simpler cable and conduit textures, and the creative blocks share one centred symbol.
- **Everyone needs the same version:** a player on a different version of the mod is now refused when joining, instead of
  crashing later.

### Fixed
- **Cables no longer lose power:** some of the power sent through a cable could vanish when the blocks on it couldn't take
  their full share. What is left over now goes to the machines that still need it.
- **Cables and pipes stay connected to multiblock ports:** they could let go of a Fusion Reactor or Event Horizon port
  when the world loaded, and of any multiblock's port after it was broken and repaired.
- **Item Pipes are see-through again:** their glass was drawn solid.

## 0.16.0 - Minecraft 1.21.1 (2026-12-17)

### Changed
- **The guide book is rewritten:** 48 entries in 8 chapters - Getting Started, one chapter per tier and Extras. Tier
  chapters unlock as you progress: Electric when you get an Electronic Circuit, Plasma with an Electric Generator,
  Fusion with a Plasma Circuit, Antimatter with a Fusion Circuit and Singularity with an Antimatter Circuit. Getting
  Started now covers the Ore Hammer, and the creative blocks section is gone.
- **Bigger pipe filters:** each circuit tier adds nine filter slots to Item and Fluid Pipes: Electronic 9, Plasma 18,
  Fusion 27 (was 24) and Antimatter 36 (was 32), which fills the whole grid. Filters already set up keep their entries.
- **The Event Horizon Reactor's field is easier to see:** its gold shimmer is about twice as strong.
- **Guide book look:** the six tier colours on the book's spine are now all the same length, on the item and down the
  middle of the open book.

## 0.15.0 - Minecraft 1.21.1 (2026-12-14)

### Changed
- **Event Horizon Reactor is about twice as strong:** each unit of mass now gives 102,400 FE (was 50,000), so at full
  burn it makes 512,000 FE/t, exactly what one Singularity Cable carries. Each Output port pushes up to 512,000 FE/t
  (was 250,000). These are config defaults: an existing `comminutioncraft-server.toml` keeps its old values, so set
  `energyPerMass = 102400` and `maxEnergyOutput = 512000` under `[event_horizon_reactor]` (or delete the file) to get
  the new numbers.

### Fixed
- **Flux Networks:** Flux Points now power our Energy, Fusion, Antimatter and Singularity Cables. Flux Points only send
  power to blocks with a block entity, which the cables didn't have.

## 0.14.0 - Minecraft 1.21.1 (2026-12-12)

### Changed
- **Cables, pipes and conduits can be waterlogged.** Place one in water and it fills like a slab or fence; flowing water
  and lava no longer wash them away. This covers every Energy Cable tier, the Fluid Pipe, Plasma Cable, Magnetic
  Conduit and both Item Pipes.

### Fixed
- **Ore Miner and mods that only tag their ores as items** (e.g. Allthemodium in All The Mods 10): those ores were never
  found. A block now counts as an ore if the block or its item is in `c:ores`, so Allthemodium, Vibranium and
  Unobtainium ore are mined.
- **Fennec Fox:** a sitting fox's head rests on its chest again instead of hanging in front of it.

## 0.13.1 - Minecraft 1.21.1 (2026-12-06)
- Rebuild of 0.13.0; no changes.

## 0.13.0 - Minecraft 1.21.1 (2026-12-06)

### Added
- **Fluid pipes extract and filter like Item Pipes.** On the Fluid Pipe, Plasma Cable and Magnetic Conduit, each side
  touching a block is Insert, Extract or None: cycle it with the Wrench (Cables/Pipes mode) or right-click the pipe for
  its GUI. An Extract side pulls the pipe's rate every tick into the nearest tank that takes it, or round robin; like the
  Item Pipe it needs a redstone signal by default (set it on the redstone tab). A circuit in a side opens a fluid filter,
  whitelist or blacklist, of 9 / 18 / 24 / 32 slots for an Electronic / Plasma / Fusion / Antimatter Circuit: click a
  slot with a bucket or tank, or drag a fluid in from JEI. Filters on Insert sides also apply to fluid machines push
  into the pipes. Extract sides show an orange plate.
- **Fluid Tank side config:** right-click a Fluid Tank or Containment Cell with an empty hand to set its faces. Buckets
  still fill and empty it.

### Changed
- **Singularity tools are a third stronger:** 5,320 uses, faster mining, enchantability 27 and about a third more damage
  (sword 12). The Singularity Drill and Chainsaw mine faster too.
- **Ore Miner whitelist:** any block named in the whitelist is mined, not only ores (e.g. glowstone). Blocks with
  contents and unbreakable blocks are never taken.
- **Item Pipe filter size follows the circuit:** an Electronic / Plasma / Fusion / Antimatter Circuit opens 9 / 18 / 24 /
  32 filter slots, on both Item Pipes. A side starts on closest first when a circuit goes in.
- **Wrench:** sneak-pickup only takes functional blocks; Marble, Volcanic Basalt and Purpleheart blocks are left alone.
- **Fusion and higher drills:** the 3x3 follows the face you mine: flat on a top or bottom face, upright on a side.

### Fixed
- **Item Pipe:** breaking one drops the circuits in its sides (they were lost).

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
