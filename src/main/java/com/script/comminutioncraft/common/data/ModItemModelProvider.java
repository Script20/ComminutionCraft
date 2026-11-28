package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.item.WrenchItem;
import com.script.comminutioncraft.common.item.WrenchMode;
import com.script.comminutioncraft.common.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Plain items (flat, one texture each) and the wrench. Block items' models come from {@link ModBlockStateProvider}.
 * <p>PORT: tools (7), Air Filter (3), factory kits (7), boats / spawn egg (7) and the tank items (3) come back with
 * their stages.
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
                ModItems.REACTOR_PLATING.get(), ModItems.FUSION_FUEL_PELLET.get(), ModItems.TINY_COAL.get()}) {
            basicItem(item);
        }
        for (ProcessedMetal metal : ProcessedMetal.ALL) {
            basicItem(metal.granulated().get());
            basicItem(metal.washed().get());
            basicItem(metal.concentrate().get());
            basicItem(metal.purified().get());
        }
        wrench();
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
