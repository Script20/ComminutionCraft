package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.item.WrenchItem;
import com.script.comminutioncraft.common.item.WrenchMode;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Plain items (flat, one texture each) and the wrench. Block items' models come from {@link ModBlockStateProvider}.
 */
public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper files) {
        super(output, ComminutionCraft.MODID, files);
    }

    @Override
    protected void registerModels() {
        for (Item item : new Item[] {
                ModItems.ELECTRONIC_CIRCUIT.get(), ModItems.PLASMA_CIRCUIT.get(), ModItems.FUSION_CIRCUIT.get(),
                ModItems.ANTIMATTER_CIRCUIT.get(), ModItems.SINGULARITY_CIRCUIT.get(), ModItems.SINGULARITY_SHARD.get(),
                ModItems.SPEED_UPGRADE.get(), ModItems.ENERGY_UPGRADE.get(), ModItems.GAS_UPGRADE.get(), ModItems.LIQUID_UPGRADE.get(),
                ModItems.REACTOR_PLATING.get(), ModItems.FUSION_FUEL_PELLET.get(), ModItems.TINY_COAL.get(),
                ModItems.AIR_FILTER.get(), ModItems.ELECTRIC_FACTORY_KIT.get(), ModItems.PLASMA_FACTORY_KIT.get(), ModItems.FUSION_FACTORY_KIT.get(), ModItems.ANTIMATTER_FACTORY_KIT.get()}) {
            basicItem(item);
        }
        for (ProcessedMetal metal : ProcessedMetal.ALL) {
            basicItem(metal.granulated().get());
            basicItem(metal.washed().get());
            basicItem(metal.concentrate().get());
            basicItem(metal.purified().get());
        }
        wrench();
        // Purpleheart's own items and the spawn egg (26.1: the vanilla fox egg recoloured, drawn whole)
        for (Item item : new Item[] {ModItems.PURPLEHEART_DOOR.get(), ModItems.PURPLEHEART_SIGN.get(), ModItems.PURPLEHEART_HANGING_SIGN.get(),
                ModItems.PURPLEHEART_BOAT.get(), ModItems.PURPLEHEART_CHEST_BOAT.get(), ModItems.FENNEC_FOX_SPAWN_EGG.get()}) {
            basicItem(item);
        }
        // Tools: the bit is a flat item, everything you swing is held like a vanilla tool
        basicItem(ModItems.DRILL_BIT.get());
        handheldItem(ModItems.ORE_HAMMER.get());
        Stream.of(ModItems.DRILLS, ModItems.CHAINSAWS, ModItems.REACTOR_PLATING_TOOLS.all(), ModItems.SINGULARITY_TOOLS.all())
                .flatMap(List::stream).forEach(tool -> handheldItem(tool.get()));
        tankItem("fluid_tank");
        tankItem("containment_cell");
        // the Soaryn Chest item is drawn by SoarynChestItemRenderer, held like a vanilla chest
        // (1.21.1's chest items: parent item/chest, which is builtin/entity with the chest's display transforms)
        withExistingParent("soaryn_chest", mcLoc("item/chest"));
    }

    /**
     * A tank item drawn by TankItemRenderer (block model + inner walls + the fluid it holds): parent builtin/entity, with
     * the display transforms of minecraft:block/block (26.1: a composite item model with a special renderer).
     */
    private void tankItem(String name) {
        // builtin/entity is built in, not a file the existing-file check could find
        ItemModelBuilder builder = getBuilder(name).parent(new ModelFile.UncheckedModelFile("builtin/entity"))
                .guiLight(BlockModel.GuiLight.SIDE);
        builder.transforms()
                .transform(ItemDisplayContext.GUI).rotation(30, 225, 0).scale(0.625F).end()
                .transform(ItemDisplayContext.GROUND).translation(0, 3, 0).scale(0.25F).end()
                .transform(ItemDisplayContext.FIXED).scale(0.5F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.375F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 45, 0).scale(0.4F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0, 225, 0).scale(0.4F).end()
                .end();
    }

    private ItemModelBuilder handheld(String name) {
        return withExistingParent(name, mcLoc("item/handheld")).texture("layer0", modLoc("item/" + name));
    }

    /**
     * One texture per mode: copper grip (Rotate), blue (Cable), green (Configure); no component = Rotate. 26.1 picks
     * the model by the {@code wrench_mode} component; 1.21.1 by the {@code comminutioncraft:wrench_mode} item
     * property (the mode's ordinal, see ClientRegistries), the last override whose value is reached winning.
     */
    private void wrench() {
        ModelFile cable = handheld("wrench_cable");
        ModelFile configure = handheld("wrench_configure");
        handheld("wrench")
                .override().predicate(WrenchItem.MODE_PROPERTY, WrenchMode.CABLE.ordinal()).model(cable).end()
                .override().predicate(WrenchItem.MODE_PROPERTY, WrenchMode.CONFIGURE.ordinal()).model(configure).end();
    }
}
