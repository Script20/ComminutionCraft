<img width="1000" height="320" alt="Banner" src="https://github.com/user-attachments/assets/1cf815bc-254c-487b-a68b-bf64684e872b" />

# Comminution Craft

A tech mod about ore processing for NeoForge, on **Minecraft 26.1.2** and **1.21.1**. Grind, wash, float, purify and
finally crush your ore in a black hole's gravity, across six power tiers: from a coal-burning granulator that doubles
your ore to an endgame machine that turns one raw ore into five ingots. Along the way you build your own power, from
coal generators and water pulled out of the air to a fusion reactor, a particle accelerator ring and a contained black
hole that eats any item you throw at it. Item and fluid pipes, ore miners, powered drills and chainsaws, machine
upgrades and multi-lane factories keep it all moving.

Mod id `comminutioncraft`. License **MIT**.

## The Six Tiers

| # | Tier | Power | Ore output | Key machines |
|---|---|---|---|---|
| 1 | **Coal** | burns furnace fuel | 2x | Coal Granulator, Coal Smelter |
| 2 | **Electric** | FE from generators | 2x, faster | Electric Generator, Granulator, Smelter, Energy Battery |
| 3 | **Plasma** | FE; own chain: water from the air → hydrogen → plasma → FE | 3x | Ore Washer, Circuit Assembler, MHD Generator |
| 4 | **Fusion** | 3x3x3 Fusion Reactor burning fuel pellets | 3x + by-products | Fusion Reactor, Ore Purifier |
| 5 | **Antimatter** | antimatter from a Particle Accelerator ring | 4x | Particle Accelerator, Froth Flotation Cell, Annihilation Generator |
| 6 | **Singularity** | a contained black hole that eats any item | 5x + rare drops | Event Horizon Reactor, Singularity Processor |

**The ore chain**

| Tier | Chain | Ingots per raw ore |
|---|---|---|
| 1-2 | raw ore → **Granulator** → 2 granulated ore → smelt | 2 |
| 3 | raw ore or ore block → **Ore Washer** → 3 washed ore → Electric+ Granulator → granulated → smelt | 3 |
| 4 | washed ore + oxygen → **Ore Purifier** → purified ore (+ 20% by-product) → granulator → smelt | 3 + by-products |
| 5 | raw ore or ore block → **Froth Flotation Cell** → 4 concentrate → washer → purifier → granulator → smelt | 4 |
| 6 | raw ore or ore block → **Singularity Processor** → 5 ingots (+ rare drops) | 5 |

- **Every powered machine takes FE**, so generators, cables and batteries from other mods work too. Higher tiers add
  their own resource on top (plasma, fuel pellets, antimatter, a nearby black hole).
- **Other mods' metals are processed too:** tin, lead, silver, nickel, zinc, aluminum, osmium and uranium, as soon as an
  installed mod adds the metal (its `c:raw_materials/<metal>` and `c:ingots/<metal>` tags). They smelt into that mod's
  ingot. **Metals no mod provides stay hidden:** no recipes, nothing in the creative tab or JEI.
- Granulated ores are tagged `c:dusts/<metal>` and smelt in a furnace, a blast furnace or any of our smelters.
- Each tier's blocks carry a glowing seam in the tier's colour: orange, blue, magenta, green, icy white, gold.
- All numbers below are defaults; every one can be changed in the [config](#config). JEI shows every recipe and machine.

## Tier 1 - Coal

| Machine | Does | Speed | Fuel |
|---|---|---|---|
| Coal Granulator | raw ore → 2 granulated ore | 150 ticks | ~10.7 ores per coal |
| Coal Smelter | any smelting recipe | 100 ticks | 10 items per coal |

Both burn any furnace fuel and store smelting XP like a furnace. **Tiny Coal** (1 coal → 8) smelts one item each, so
no fuel is wasted. The **Coal Drill** mines with a replaceable Drill Bit, and the **Ore Hammer** breaks ore straight
into 2x granulated ore.

## Tier 2 - Electric

| Block | Numbers |
|---|---|
| Electric Generator | burns furnace fuel into 40 FE/t (32,000 FE per coal); pushes up to 400 FE/t out of every side |
| Electric Granulator | 75 ticks at 27 FE/t |
| Electric Smelter | 50 ticks at 40 FE/t |
| Energy Battery | 1,000,000 FE, 1,000 FE/t in and out; charges tools in its slot; comparators read it |
| Energy Cable | 1,000 FE/t per network, shared evenly between the machines on it |
| Item Pipe | moves 8 items every 10 ticks at 4 blocks a second |
| Electric Ore Miner | mines the ores of 3x3 chunks: 40 ticks and 1,600 FE per ore |

The **Electronic Circuit** (redstone + copper) goes into most tier-2 recipes. Machines pause without power and keep
their progress. The **Electric Drill** runs on FE.

## Tier 3 - Plasma

| Machine | Does | Numbers |
|---|---|---|
| Plasma Granulator | like the electric one, faster | 40 ticks at 60 FE/t |
| Plasma Smelter | like the electric one, faster | 25 ticks at 80 FE/t |
| Ore Washer | raw ore or ore block → 3 washed ore | 60 ticks at 80 FE/t + 250 mB water |
| Circuit Assembler | Electronic Circuit + 100 mB plasma → Plasma Circuit (later the fusion, antimatter and singularity parts) | 100 ticks at 20 FE/t |
| Plasma Ore Miner | 5x5 chunks, picks raw ore or the ore block, circuit filter | 20 ticks and 3,000 FE per ore |

The Ore Washer takes water from pipes, from water source blocks touching it, or a bucket poured in.

**Power chain:**
1. **Atmospheric Water Generator:** water from the air, no FE. 1 mB/t per side open to the air, times the biome's
   humidity (deserts ~5%, plains ~65%, rivers ~120%, jungles ~140%). An **Air Filter** doubles it.
2. **Electrolyser:** 2 water → 1 hydrogen + ½ oxygen, 10 FE per mB. Hydrogen leaves by Output faces, oxygen by
   By-product faces (keep it: tiers 4 and 5 use it).
3. **Plasma Generator:** hydrogen → plasma 1:1, 16 FE per mB.
4. **MHD Generator:** plasma → 60 FE per mB, up to 600 FE/t: about 34 FE net per mB of plasma.

**Logistics:** Fluid Pipe (any fluid, 1,000 mB per transfer), Plasma Cable (plasma only, 8,000 mB), Fluid Tank
(32,000 mB of any fluid, shows its contents), Plasma Energy Battery (8,000,000 FE, 8,000 FE/t). Plasma Drill and
Plasma Chainsaw.

## Tier 4 - Fusion

| Machine | Does | Numbers |
|---|---|---|
| Isotope Separator | 20 mB water → 1 mB deuterium | 1 mB/t, 50 FE per mB |
| Tritium Breeder | deuterium → tritium 1:1 | 1 mB/t, 400 FE per mB |
| Pellet Press | iron nugget + 100 mB deuterium + 100 mB tritium → Fusion Fuel Pellet | 100 ticks at 40 FE/t |
| Ore Purifier | washed ore → purified ore + 20% by-product | 60 ticks at 100 FE/t + 50 mB oxygen |
| Fusion Ore Miner | 7x7 chunks | 10 ticks and 6,000 FE per ore |

The Circuit Assembler forges **Reactor Plating** (2 from an iron block) and the **Fusion Circuit** (from a Plasma Circuit).

**Fusion Reactor**, a 3x3x3 multiblock:
- Reactor Casing (or a Reactor Port) on the edges and corners; Casing, Reactor Glass or a Port on the face centres;
  the **Fusion Reactor Controller** in one face centre; the middle block empty.
- A port is Input (takes pellets and plasma, green) or Output (gives FE and tritium, orange): switch it with the wrench.
- It heats up on plasma (10 mB/t, about 1,000 mB from cold), then burns a pellet every 10 seconds for 4,000 FE/t and
  breeds 60 mB of tritium back per pellet. That isn't enough to sustain itself: top it up from the breeder.

**By-products** follow real ores: iron gives nickel, copper gives gold, gold and lead give silver, and so on, as the
partner's purified ore. When the partner metal isn't in the pack, you get Purified Gold (from iron) or Purified Iron.

**Logistics:** Fusion Cable (32,000 FE/t per network), Fusion Energy Battery (64,000,000 FE, 32,000 FE/t), Fusion Item
Pipe (instant, 64 items every 10 ticks). Fusion Drill (3x3, switch to 1x1 with V), Fusion Chainsaw (fells whole
trees), Reactor Plating tools.

## Tier 5 - Antimatter

| Machine | Does | Numbers |
|---|---|---|
| Froth Flotation Cell | raw ore or ore block → 4 concentrate | 80 ticks at 200 FE/t + 500 mB water + 100 mB oxygen |
| Antimatter Granulator | fastest granulator | 20 ticks at 200 FE/t |
| Antimatter Smelter | fastest smelter | 12 ticks at 250 FE/t |
| Antimatter Washer | raw ore or ore block → 3 washed; concentrate → 1 washed | 30 ticks at 250 FE/t + 125 mB water |
| Antimatter Purifier | washed → purified (+ by-product) | 30 ticks at 300 FE/t + 25 mB oxygen |
| Annihilation Generator | 1 mB antimatter → 2,000,000 FE | up to 100,000 FE/t |
| Antimatter Ore Miner | 9x9 chunks | 5 ticks and 12,000 FE per ore |

**Particle Accelerator**, a ring multiblock:
- A hollow square ring of Accelerator Segments, 1 block high, side 5 to 15, with one **Particle Accelerator
  Controller** and Accelerator Ports in the ring.
- A port is Input (takes FE and hydrogen) or Output (gives antimatter): switch it with the wrench.
- It runs on 333 FE/t per ring block and 100 mB hydrogen per mB of antimatter. A 7x7 ring makes 1 mB a second for
  about 8,000 FE/t; bigger rings are faster.

**Antimatter** only goes into **Containment Cells** (4,000 mB) and **Magnetic Conduits**; ordinary tanks and pipes
refuse it. It's used for power and for the **Antimatter Circuit** (Fusion Circuit + 10 mB antimatter).

**Logistics:** Antimatter Cable (128,000 FE/t per network), Antimatter Energy Battery (512,000,000 FE, 128,000 FE/t).
Antimatter Drill (Fortune III built in) and Antimatter Chainsaw.

## Tier 6 - Singularity

| Machine | Does | Numbers |
|---|---|---|
| Event Horizon Reactor | a black hole that eats items for FE | 102,400 FE per mass, up to 512,000 FE/t |
| Singularity Processor | raw ore or ore block → 5 ingots + rare drops | 40 ticks at 5,000 FE/t, within 16 blocks of a black hole |
| Singularity Ore Miner | 11x11 chunks | 2 ticks and 24,000 FE per ore |

**Event Horizon Reactor**, a 7x7x7 cage:
- Containment Frame on all 12 edges, the **Event Horizon Controller** in the middle of a bottom edge facing out,
  Horizon Ports anywhere in the frame. The inner 5x5x5 must be empty; the faces' openings can hold anything (glass
  keeps people out).
- 1,000 mB of antimatter ignites a black hole in the middle. It eats any item by mass, up to 5 mass a tick: through
  Input ports, the controller's slot, or thrown in. Starved for 60 seconds, it collapses and needs igniting again.
- **While it runs, the inner 5x5x5 is a deadly field: anything that walks in dies, even in creative mode.** Switch the
  reactor off with redstone before going in: the black hole goes dormant until you switch it back on.
- Ports are Input (items and antimatter) or Output (FE, up to 512,000 FE/t each): switch them with the wrench.
- Item mass is the `comminutioncraft:matter_mass` data map, by rarity: 1 for plain items, 8 to 64 for metals (9x for
  storage blocks), 128 for diamonds, 2,048 for a Nether Star, 4,096 for the Dragon Egg.
- Just want to look at one? `/summon comminutioncraft:black_hole` spawns a harmless one.

**Singularity Processor drops:** diamond 3%, emerald 2%, Singularity Shard 2%, netherite scrap 0.5%, nether star 0.05%.
The **Singularity Shard** only comes from here and goes into the endgame recipes.

**Parts and logistics:** Singularity Circuit (Antimatter Circuit + 50 mB antimatter), Singularity Cable (512,000 FE/t
per network, exactly one reactor's output), Singularity Energy Battery (2,000,000,000 FE, 512,000 FE/t). Singularity
Drill (vein-mines ores on right-click), Singularity Chainsaw (clears a whole tree and replants it), Singularity tools.

## Using Machines

- **Side config** (the wrench tab in every GUI): the machine is drawn as a cube. Left-click a face to cycle **Input /
  Output / By-product / None**; drag with the right mouse button to turn it. Sides are relative to the front, so they
  turn with the machine. By default the bottom is Output and the rest Input. Right-click a Fluid Tank with an empty
  hand to set its sides.
- **Machines push** their results, fluids and power out of Output faces into whatever is there (another machine, a
  chest, a pipe), so you can chain them without hoppers.
- **Redstone** tab: **Ignore** (always runs), **High** (runs with a signal), **Low** (runs without one). Switched off,
  a machine pauses and keeps its progress, but finished output keeps flowing out.
- **Upgrades** tab: up to 8 each of **Speed** (+50% speed each, costs more FE), **Energy** (-16% FE each, bigger buffer),
  **Gas** and **Liquid** (-16% fluid cost each; only machines that use that kind of fluid take them). Crafting a machine
  into a better one gives its upgrade cards back.
- **Factories:** a **Factory Upgrade Kit** turns a placed machine into a factory with 2 to 4 lanes working side by side
  (Electric Smelter; Plasma Granulator / Smelter and Ore Purifier; the antimatter machines), keeping its contents.
- **Pipes:** each side of an Item Pipe, Fluid Pipe, Plasma Cable or Magnetic Conduit is **Insert**, **Extract** or
  **None** (right-click the pipe for its GUI). Extract needs a redstone signal by default. A circuit in a side opens a
  whitelist / blacklist filter (9 to 36 slots by circuit tier) and round robin. Item Pipes never drop items: anything
  with nowhere to go waits inside the pipe.
- **Wrench**: press **V** while holding it to switch mode (rebindable under Controls > Comminution Craft):
  - **Rotate:** right-click a block to turn it.
  - **Cables/Pipes:** right-click an arm to cut or restore it, or a pipe side to cycle its mode.
  - **Configure:** right-click a machine face to cycle its side mode, or a multiblock port to switch Input/Output.
- **Pickaxe vs wrench:** mining a machine drops a plain block that forgets everything. **Sneak + right-click with the
  wrench (Configure)** picks up any of our machines, tanks, pipes and other working blocks with their stored FE, settings and upgrades (tanks and washers
  keep their fluid too).
- All tooltips are behind **Shift**.

## Misc Blocks

- **Soaryn Chest:** a chest (chest + hopper) that empties your inventory into itself when you place it. Your hotbar
  stays, unless the config says otherwise.
- **Creative Energy Battery, Creative Fluid Tank, Creative Chest** (creative only): endless FE into every side, any fluid
  you pick, any item you pick.
- **Marble and Volcanic Basalt:** natural, cobbled, mossy cobbled, polished, smooth, bricks (cracked, mossy, chiseled),
  pillar, stairs, slabs, walls and a button, all stonecutter-friendly. Marble generates underground like granite;
  Volcanic Basalt forms a crust around underground lava.
- **Purpleheart wood:** a full wood set (planks, stairs, slabs, fences, doors, signs, boats...) from tall straight trees
  with flowering leaves in jungles. Purple heartwood inside.
- **Fennec Fox:** a skittish little desert fox. Sneak up and feed it raw rabbit to tame it; tamed foxes follow you, sit
  and breed.

## Mod Support

- **JEI:** a page for every machine and recipe type, fluid costs as fluid slots, and 3D views of the Fusion Reactor,
  Particle Accelerator and Event Horizon Reactor (rotate, zoom, step through the layers, see the blocks needed). Press U
  on a structure block to find its page; click a GUI's progress arrow to see its recipes.
- **Jade:** machine progress, stored FE and fluids, battery in/out, generator status and what's moving through pipes.
- **Patchouli:** a guide book covering getting started, all six tiers and the multiblocks (with 3D views). Every player
  gets one on first join; craft it from a book and a wrench.
- **Other mods:** their metals are processed (see [The Six Tiers](#the-six-tiers)); ore miners find ores that mods only
  tag as items (e.g. Allthemodium); Flux Networks Flux Points power our cables; Almost Unified recipe results load.

## Config

- **`comminutioncraft-server.toml`** (in `config/` on 26.1.2, in the world's `serverconfig/` folder on 1.21.1;
  synced to players so GUIs, tooltips and JEI match): about 180 values, one section per machine: process times, FE costs, buffers, tank sizes, fluid costs, generator outputs, cable and pipe
  rates, battery sizes, reactor, accelerator and black hole numbers, the water generator's humidity, tool FE use and
  ore miner speeds. Also editable from the Mods menu in game. A world that already has this file keeps its values when
  a new version changes a default: delete or edit it to get the new numbers.
- **`comminutioncraft-common.toml`:** whether the Soaryn Chest also takes your hotbar, and whether players get the
  guide book on first join.
- **`comminutioncraft-client.toml`:** machine sound volume.
- **Datapacks:** every recipe is a normal datapack recipe, so outputs, chances and by-products can be changed. Types:
  `granulating`, `washing`, `purifying`, `flotation`, `assembling`, `pressing`, `singularity_processing`, `tag_smelting`
  and `tag_blasting`. Black hole item masses come from the `comminutioncraft:matter_mass` item data map.

## Building

The 26.1.2 version is on the `main` branch, the 1.21.1 version on `1.21.1-NeoForge`. 26.1.2 builds with **Java 25**;
1.21.1 with **Java 21** (Gradle downloads it). Gradle itself has to start on Java 17 or newer, so point `JAVA_HOME` at a
modern JDK (on Windows, use `gradlew.bat`).

```
./gradlew build               # the jar ends up in build/libs/
./gradlew runClient           # a dev client with the mod (plus JEI, Jade and Patchouli)
./gradlew runData             # regenerate recipes, tags, models, loot tables and translations
./gradlew runGameTestServer   # run the automated in-game tests, then exit
```

Everything under `src/generated/resources` comes from datagen (`common/data/`). Don't edit it by hand: change the
providers and run `runData`.

## License

MIT, see [LICENSE](LICENSE). <img width="256" height="256" alt="AI-W" src="https://github.com/user-attachments/assets/13f460a4-b998-4976-a12c-4d2526007a6a" />
