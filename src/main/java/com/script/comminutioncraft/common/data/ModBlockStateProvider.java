package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.CableConnection;
import com.script.comminutioncraft.common.cable.ConduitBlock;
import com.script.comminutioncraft.common.machine.AcceleratorPortBlock;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlock;
import com.script.comminutioncraft.common.machine.MachineBlock;
import com.script.comminutioncraft.common.machine.miner.OreMinerBlock;
import com.script.comminutioncraft.common.pipe.ItemPipeBlock;
import com.script.comminutioncraft.common.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Block states, block models and the block items' models. Same JSON as 26.1's ModModelProvider made, written with
 * NeoForge's 1.21.1 builders (26.1's client item definitions in {@code assets/.../items} don't exist here: a block item's
 * model is {@code models/item/<id>.json}).
 * <p>PORT: factories, miners, stone and wood come back with
 * their stages (from {@code port/java/.../common/data/ModModelProvider.java}).
 */
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper files) {
        super(output, ComminutionCraft.MODID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        furnace(ModBlocks.COAL_GRANULATOR.get());
        furnace(ModBlocks.COAL_SMELTER.get());
        furnace(ModBlocks.ELECTRIC_GRANULATOR.get());
        furnace(ModBlocks.ELECTRIC_SMELTER.get());
        furnace(ModBlocks.ELECTRIC_GENERATOR.get());
        energyBattery(ModBlocks.ENERGY_BATTERY.get());
        conduit(ModBlocks.ENERGY_CABLE.get());

        // Tier 3
        furnace(ModBlocks.PLASMA_GENERATOR.get());
        furnace(ModBlocks.ATMOSPHERIC_WATER_GENERATOR.get());
        furnace(ModBlocks.ELECTROLYSER.get());
        furnace(ModBlocks.MHD_GENERATOR.get());
        furnace(ModBlocks.PLASMA_GRANULATOR.get());
        furnace(ModBlocks.PLASMA_SMELTER.get());
        furnace(ModBlocks.CIRCUIT_ASSEMBLER.get());
        furnace(ModBlocks.ORE_WASHER.get());
        energyBattery(ModBlocks.PLASMA_ENERGY_BATTERY.get());
        conduit(ModBlocks.PLASMA_CABLE.get());
        conduit(ModBlocks.FLUID_PIPE.get());
        tank(ModBlocks.FLUID_TANK.get());

        // Tier 4
        furnace(ModBlocks.ISOTOPE_SEPARATOR.get());
        furnace(ModBlocks.TRITIUM_BREEDER.get());
        furnace(ModBlocks.PELLET_PRESS.get());
        furnace(ModBlocks.ORE_PURIFIER.get());
        // Fusion Reactor: casing and ports glow while it burns (an _on texture); the glass is cutout; the controller is
        // a furnace-style block (front = the screen)
        litCube(ModBlocks.REACTOR_CASING.get());
        litCube(ModBlocks.REACTOR_PORT.get());
        ModelFile glass = models().cubeAll(name(ModBlocks.REACTOR_GLASS.get()), texture(ModBlocks.REACTOR_GLASS.get(), "")).renderType("cutout");
        simpleBlock(ModBlocks.REACTOR_GLASS.get(), glass);
        simpleBlockItem(ModBlocks.REACTOR_GLASS.get(), glass);
        furnace(ModBlocks.REACTOR_CONTROLLER.get());
        conduit(ModBlocks.FUSION_CABLE.get());
        energyBattery(ModBlocks.FUSION_ENERGY_BATTERY.get());

        // Tier 5
        tank(ModBlocks.CONTAINMENT_CELL.get());
        conduit(ModBlocks.MAGNETIC_CONDUIT.get());
        litColumn(ModBlocks.ACCELERATOR_SEGMENT.get());
        acceleratorPort(ModBlocks.ACCELERATOR_PORT.get());
        furnace(ModBlocks.ACCELERATOR_CONTROLLER.get());
        furnace(ModBlocks.ANTIMATTER_GRANULATOR.get());
        furnace(ModBlocks.ANTIMATTER_SMELTER.get());
        furnace(ModBlocks.FROTH_FLOTATION_CELL.get());
        furnace(ModBlocks.ANTIMATTER_WASHER.get());
        furnace(ModBlocks.ANTIMATTER_PURIFIER.get());
        furnace(ModBlocks.ANNIHILATION_GENERATOR.get());
        conduit(ModBlocks.ANTIMATTER_CABLE.get());
        energyBattery(ModBlocks.ANTIMATTER_ENERGY_BATTERY.get());

        // Tier 6: the frame lights up while the black hole lives; ports like the accelerator's
        litCube(ModBlocks.CONTAINMENT_FRAME.get());
        furnace(ModBlocks.HORIZON_CONTROLLER.get());
        acceleratorPort(ModBlocks.HORIZON_PORT.get());
        furnace(ModBlocks.SINGULARITY_PROCESSOR.get());
        conduit(ModBlocks.SINGULARITY_CABLE.get());
        energyBattery(ModBlocks.SINGULARITY_ENERGY_BATTERY.get());

        // Factories (32x32 fronts: the machine's front doubled, one window per lane)
        furnace(ModBlocks.ELECTRIC_SMELTING_FACTORY.get());
        furnace(ModBlocks.PLASMA_GRANULATING_FACTORY.get());
        furnace(ModBlocks.PLASMA_SMELTING_FACTORY.get());
        furnace(ModBlocks.PURIFYING_FACTORY.get());
        furnace(ModBlocks.ANTIMATTER_WASHING_FACTORY.get());
        furnace(ModBlocks.ANTIMATTER_PURIFYING_FACTORY.get());
        furnace(ModBlocks.ANTIMATTER_GRANULATING_FACTORY.get());
        furnace(ModBlocks.ANTIMATTER_SMELTING_FACTORY.get());

        // Ore Miners: the front shows its screen
        ModBlocks.ORE_MINERS.forEach(miner -> oreMiner(miner.get()));

        // Item Pipes, creative blocks, the Soaryn Chest
        itemPipe(ModBlocks.ITEM_PIPE.get());
        itemPipe(ModBlocks.FUSION_ITEM_PIPE.get());
        furnace(ModBlocks.CREATIVE_ENERGY_BATTERY.get());
        furnace(ModBlocks.CREATIVE_CHEST.get());
        tank(ModBlocks.CREATIVE_FLUID_TANK.get());
        simpleBlockItem(ModBlocks.CREATIVE_FLUID_TANK.get(), models().getExistingFile(modLoc("block/creative_fluid_tank")));
        // a chest: the block entity renderer draws it; the model only gives the breaking particles
        ModelFile chest = models().getBuilder("soaryn_chest").texture("particle", mcLoc("block/oak_planks"));
        getVariantBuilder(ModBlocks.SOARYN_CHEST.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(chest).build());
    }

    /**
     * Item Pipe: an even 6x6 see-through run, the 8x8 core only where it isn't straight (and always while stuffed, then
     * with the red ring), stubs to the core's edge whenever it shows, 10x10 plates on blocks. Textures: the pipe's own
     * (core 8x8 at (0,0), its middle 6x6 = the arm's end, tube strip 16x6 at (0,8)) and item_pipe_plate (the Insert plate).
     */
    private void itemPipe(ItemPipeBlock pipe) {
        String name = name(pipe);
        ResourceLocation texture = texture(pipe, "");
        ResourceLocation plateTexture = texture(ModBlocks.ITEM_PIPE.get(), "_plate");
        ModelFile core = conduitModel(name + "_core", texture)
                .element().from(4, 4, 4).to(12, 12, 12)
                .allFaces((dir, face) -> face.texture("#cable").uvs(0, 0, 8, 8)).end();
        ModelFile stuffedCore = conduitModel(name + "_core_stuffed", texture(pipe, "_stuffed")).texture("particle", texture)
                .element().from(4, 4, 4).to(12, 12, 12)
                .allFaces((dir, face) -> face.texture("#cable").uvs(0, 0, 8, 8)).end();
        ModelFile arm = pipeRun(name + "_arm", texture, 0, 8, 0, 8);
        ModelFile armFar = pipeRun(name + "_arm_far", texture, 8, 16, 8, 16);
        ModelFile stub = pipeRun(name + "_stub", texture, 0, 4, 0, 4);
        ModelFile stubFar = pipeRun(name + "_stub_far", texture, 12, 16, 12, 16);
        ModelFile plate = models().getBuilder(name + "_plate").texture("plate", plateTexture).texture("particle", texture)
                .element().from(3, 3, 0).to(13, 13, 1)
                .face(Direction.NORTH).texture("#plate").uvs(0, 0, 10, 10).cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).texture("#plate").uvs(0, 0, 10, 10).end()
                .face(Direction.EAST).texture("#plate").uvs(0, 0, 1, 10).end()
                .face(Direction.WEST).texture("#plate").uvs(0, 0, 1, 10).end()
                .face(Direction.UP).texture("#plate").uvs(0, 0, 10, 1).end()
                .face(Direction.DOWN).texture("#plate").uvs(0, 0, 10, 1).end()
                .end();
        ModelFile inventory = models().withExistingParent(name + "_inventory", mcLoc("block/block"))
                .texture("cable", texture).texture("particle", texture)
                .element().from(0, 5, 5).to(16, 11, 11)
                .face(Direction.NORTH).texture("#cable").uvs(0, 8, 16, 14).end()
                .face(Direction.SOUTH).texture("#cable").uvs(0, 8, 16, 14).end()
                .face(Direction.UP).texture("#cable").uvs(0, 8, 16, 14).end()
                .face(Direction.DOWN).texture("#cable").uvs(0, 8, 16, 14).end()
                .face(Direction.EAST).texture("#cable").uvs(1, 1, 7, 7).end()
                .face(Direction.WEST).texture("#cable").uvs(1, 1, 7, 7).end()
                .end();

        MultiPartBlockStateBuilder builder = getMultipartBuilder(pipe);
        builder.part().modelFile(core).addModel().condition(ConduitBlock.STRAIGHT, false).condition(ItemPipeBlock.STUFFED, false).end();
        builder.part().modelFile(stuffedCore).addModel().condition(ItemPipeBlock.STUFFED, true).end();
        for (Direction direction : Direction.values()) {
            var property = ConduitBlock.CONNECTIONS.get(direction);
            boolean near = direction == Direction.NORTH || direction == Direction.EAST || direction == Direction.UP;
            // straight and not stuffed: arms to the middle; otherwise stubs to the core's edge
            armPart(builder, direction, near ? arm : armFar).condition(property, CableConnection.CABLE, CableConnection.MACHINE)
                    .condition(ConduitBlock.STRAIGHT, true).condition(ItemPipeBlock.STUFFED, false).end();
            armPart(builder, direction, near ? stub : stubFar).condition(property, CableConnection.CABLE, CableConnection.MACHINE)
                    .condition(ConduitBlock.STRAIGHT, false).end();
            armPart(builder, direction, near ? stub : stubFar).condition(property, CableConnection.CABLE, CableConnection.MACHINE)
                    .condition(ConduitBlock.STRAIGHT, true).condition(ItemPipeBlock.STUFFED, true).end();
            ConfiguredModel.Builder<MultiPartBlockStateBuilder.PartBuilder> platePart = builder.part().modelFile(plate);
            switch (direction) {
                case EAST -> platePart.rotationY(90);
                case SOUTH -> platePart.rotationY(180);
                case WEST -> platePart.rotationY(270);
                case UP -> platePart.rotationX(270);
                case DOWN -> platePart.rotationX(90);
                default -> {}
            }
            platePart.addModel().condition(property, CableConnection.MACHINE).end();
        }
        simpleBlockItem(pipe, inventory);
    }

    /** A 6x6 piece of tube from z0 to z1 (no end faces), its sides showing texture columns u0..u1 of the strip. */
    private ModelFile pipeRun(String name, ResourceLocation texture, int z0, int z1, int u0, int u1) {
        return conduitModel(name, texture)
                .element().from(5, 5, z0).to(11, 11, z1)
                .face(Direction.EAST).texture("#cable").uvs(u0, 8, u1, 14).end()
                .face(Direction.WEST).texture("#cable").uvs(u0, 8, u1, 14).end()
                .face(Direction.UP).texture("#cable").uvs(u0, 8, u1, 14).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90).end()
                .face(Direction.DOWN).texture("#cable").uvs(u0, 8, u1, 14).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90).end()
                .end();
    }

    /** One arm part with the near / far half's turn (opposite arms share a turn so the stripes never flip). */
    private static MultiPartBlockStateBuilder.PartBuilder armPart(MultiPartBlockStateBuilder builder, Direction direction, ModelFile model) {
        ConfiguredModel.Builder<MultiPartBlockStateBuilder.PartBuilder> part = builder.part().modelFile(model);
        switch (direction) {
            case EAST, WEST -> part.rotationY(90);
            case UP, DOWN -> part.rotationX(270);
            default -> {}
        }
        return part.addModel();
    }

    /** A column block (<block>_side / <block>_top) with lit variants (<block>_side_on / <block>_top_on). */
    private void litColumn(Block block) {
        String name = name(block);
        ModelFile off = models().cubeColumn(name, texture(block, "_side"), texture(block, "_top"));
        ModelFile on = models().cubeColumn(name + "_on", texture(block, "_side_on"), texture(block, "_top_on"));
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(MachineBlock.LIT) ? on : off).build());
        simpleBlockItem(block, off);
    }

    /** The Accelerator Port: Input / Output sides (output = <block>_output_side), each with a lit variant. */
    private void acceleratorPort(Block block) {
        String name = name(block);
        ModelFile[] models = new ModelFile[4];
        String[] suffixes = {"", "_on", "_output", "_output_on"};
        for (int i = 0; i < 4; i++) {
            String side = (i >= 2 ? "_output_side" : "_side") + (i % 2 == 1 ? "_on" : "");
            String end = i % 2 == 1 ? "_top_on" : "_top";
            models[i] = models().cubeColumn(name + suffixes[i], texture(block, side), texture(block, end));
        }
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models[(state.getValue(MachineBlock.LIT) ? 1 : 0) + (state.getValue(AcceleratorPortBlock.OUTPUT) ? 2 : 0)])
                .build());
        simpleBlockItem(block, models[0]);
    }

    /** An Ore Miner: the front shows its screen (idle = _front, scanning = _front_scan, mining = _front_on, finished = _front_done). */
    private void oreMiner(OreMinerBlock miner) {
        String name = name(miner);
        ModelFile idle = models().orientable(name, texture(miner, "_side"), texture(miner, "_front"), texture(miner, "_top"));
        horizontalBlock(miner, state -> {
            OreMinerBlock.Screen screen = state.getValue(OreMinerBlock.SCREEN);
            if (screen == OreMinerBlock.Screen.IDLE) {
                return idle;
            }
            String front = switch (screen) {
                case SCANNING -> "_front_scan";
                case MINING -> "_front_on";
                default -> "_front_done";
            };
            return models().orientable(name + "_" + screen.getSerializedName(), texture(miner, "_side"), texture(miner, front), texture(miner, "_top"));
        });
        simpleBlockItem(miner, idle);
    }

    /** A cube (<block>) that swaps to <block>_on while LIT, whatever else its state holds (a port's facing). */
    private void litCube(Block block) {
        String name = name(block);
        ModelFile off = models().cubeAll(name, texture(block, ""));
        ModelFile on = models().cubeAll(name + "_on", texture(block, "_on"));
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(MachineBlock.LIT) ? on : off).build());
        simpleBlockItem(block, off);
    }

    /**
     * A tank: a column with see-through windows (rendered cutout; 26.1 finds that from the texture itself), the same in every
     * state; the contents and inner walls are FluidTankRenderer. Its item model is ModItemModelProvider's (a BEWLR).
     */
    private void tank(Block tank) {
        String name = name(tank);
        simpleBlock(tank, models().cubeColumn(name, texture(tank, "_side"), texture(tank, "_top")).renderType("cutout"));
    }

    private static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    private ResourceLocation texture(Block block, String suffix) {
        return modLoc("block/" + name(block) + suffix);
    }

    /** Front / side / top, the front swapped for {@code _front_on} while LIT; faces the way it was placed (vanilla furnace). */
    private void furnace(Block block) {
        String name = name(block);
        ModelFile off = models().orientable(name, texture(block, "_side"), texture(block, "_front"), texture(block, "_top"));
        ModelFile on = models().orientable(name + "_on", texture(block, "_side"), texture(block, "_front_on"), texture(block, "_top"));
        horizontalBlock(block, state -> state.getValue(MachineBlock.LIT) ? on : off);
        simpleBlockItem(block, off);
    }

    /**
     * One model per charge level, each with its own front (<block>_front_0 .. _front_6). The plain model, with the
     * full _front, is what the item (and the side config screen) shows.
     */
    private void energyBattery(EnergyBatteryBlock battery) {
        String name = name(battery);
        ModelFile item = models().orientable(name, texture(battery, "_side"), texture(battery, "_front"), texture(battery, "_top"));
        ModelFile[] charges = new ModelFile[EnergyBatteryBlock.CHARGE.getPossibleValues().size()];
        for (int charge = 0; charge < charges.length; charge++) {
            charges[charge] = models().orientable(name + "_charge_" + charge,
                    texture(battery, "_side"), texture(battery, "_front_" + charge), texture(battery, "_top"));
        }
        horizontalBlock(battery, state -> charges[state.getValue(EnergyBatteryBlock.CHARGE)]);
        simpleBlockItem(battery, item);
    }

    // ---- Cables and pipes ----
    // Energy cables: look B "Light strip"; pipes: look A "Glass channel". An even 6x6 run; arms reach the middle so two
    // opposite ones make a straight run, and the 8x8 node only shows where it isn't straight.
    // Sheet: node 8x8 at (0,0), plate 8x8 at (8,0), run 16x6 at (0,8).

    private BlockModelBuilder conduitModel(String name, ResourceLocation texture) {
        return models().getBuilder(name).texture("cable", texture).texture("particle", texture);
    }

    /** Cables and pipes: arms to the middle, the node only where it isn't straight ({@link ConduitBlock#STRAIGHT}), plates on blocks. */
    private void conduit(ConduitBlock cable) {
        String name = name(cable);
        ResourceLocation texture = texture(cable, "");

        ModelFile node = conduitModel(name + "_core", texture)
                .element().from(4, 4, 4).to(12, 12, 12)
                .allFaces((dir, face) -> face.texture("#cable").uvs(0, 0, 8, 8)).end();
        // The north half. No end face: an arm only ever ends at another conduit or under a plate (and see-through pipes would show it).
        ModelFile arm = conduitModel(name + "_arm", texture)
                .element().from(5, 5, 0).to(11, 11, 8)
                .face(Direction.EAST).texture("#cable").uvs(0, 8, 8, 14).end()
                .face(Direction.WEST).texture("#cable").uvs(0, 8, 8, 14).end()
                .face(Direction.UP).texture("#cable").uvs(0, 8, 8, 14).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90).end()
                .face(Direction.DOWN).texture("#cable").uvs(0, 8, 8, 14).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90).end()
                .end();
        // The south half: used (with the same turn as the north half) for the arm opposite it.
        ModelFile armFar = conduitModel(name + "_arm_far", texture)
                .element().from(5, 5, 8).to(11, 11, 16)
                .face(Direction.EAST).texture("#cable").uvs(8, 8, 16, 14).end()
                .face(Direction.WEST).texture("#cable").uvs(8, 8, 16, 14).end()
                .face(Direction.UP).texture("#cable").uvs(8, 8, 16, 14).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90).end()
                .face(Direction.DOWN).texture("#cable").uvs(8, 8, 16, 14).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90).end()
                .end();
        // Connector plate where a north arm meets a machine.
        ModelFile plate = conduitModel(name + "_plate", texture)
                .element().from(4, 4, 0).to(12, 12, 1)
                .face(Direction.NORTH).texture("#cable").uvs(8, 0, 16, 8).cullface(Direction.NORTH).end()
                .face(Direction.SOUTH).texture("#cable").uvs(8, 0, 16, 8).end()
                .face(Direction.EAST).texture("#cable").uvs(8, 0, 9, 8).end()
                .face(Direction.WEST).texture("#cable").uvs(8, 0, 9, 8).end()
                .face(Direction.UP).texture("#cable").uvs(8, 0, 16, 1).end()
                .face(Direction.DOWN).texture("#cable").uvs(8, 0, 16, 1).end()
                .end();
        ModelFile inventory = models().withExistingParent(name + "_inventory", mcLoc("block/block"))
                .texture("cable", texture).texture("particle", texture)
                .element().from(0, 5, 5).to(16, 11, 11)
                .face(Direction.NORTH).texture("#cable").uvs(0, 8, 16, 14).end()
                .face(Direction.SOUTH).texture("#cable").uvs(0, 8, 16, 14).end()
                .face(Direction.UP).texture("#cable").uvs(0, 8, 16, 14).end()
                .face(Direction.DOWN).texture("#cable").uvs(0, 8, 16, 14).end()
                .face(Direction.EAST).texture("#cable").uvs(1, 1, 7, 7).end()
                .face(Direction.WEST).texture("#cable").uvs(1, 1, 7, 7).end()
                .end();

        MultiPartBlockStateBuilder builder = getMultipartBuilder(cable);
        builder.part().modelFile(node).addModel().condition(ConduitBlock.STRAIGHT, false).end();
        for (Direction direction : Direction.values()) {
            var property = ConduitBlock.CONNECTIONS.get(direction);
            // Opposite arms use the north and the south half with the same turn, so the top stripes never flip.
            ConfiguredModel.Builder<MultiPartBlockStateBuilder.PartBuilder> armPart = builder.part()
                    .modelFile(switch (direction) {
                        case NORTH, EAST, UP -> arm;
                        case SOUTH, WEST, DOWN -> armFar;
                    });
            switch (direction) {
                case EAST, WEST -> armPart.rotationY(90);
                case UP, DOWN -> armPart.rotationX(270);
                default -> {}
            }
            armPart.addModel().condition(property, CableConnection.CABLE, CableConnection.MACHINE).end();

            ConfiguredModel.Builder<MultiPartBlockStateBuilder.PartBuilder> platePart = builder.part().modelFile(plate);
            switch (direction) {
                case EAST -> platePart.rotationY(90);
                case SOUTH -> platePart.rotationY(180);
                case WEST -> platePart.rotationY(270);
                case UP -> platePart.rotationX(270);
                case DOWN -> platePart.rotationX(90);
                default -> {}
            }
            platePart.addModel().condition(property, CableConnection.MACHINE).end();
        }
        simpleBlockItem(cable, inventory);
    }
}
