package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.upgrade.MachineUpgrades;
import com.script.comminutioncraft.common.registry.ModFluids;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/**
 * {@code #comminutioncraft:gases}: what the Gas Upgrade saves (everything else is a liquid for the Liquid Upgrade).
 * Datapack-editable, so packs can move other mods' gases in.
 */
public class ModFluidTagsProvider extends FluidTagsProvider {
    public ModFluidTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper files) {
        super(output, lookupProvider, ComminutionCraft.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(MachineUpgrades.GASES).add(
                ModFluids.HYDROGEN.get(), ModFluids.FLOWING_HYDROGEN.get(),
                ModFluids.OXYGEN.get(), ModFluids.FLOWING_OXYGEN.get(),
                ModFluids.PLASMA.get(), ModFluids.FLOWING_PLASMA.get(),
                ModFluids.DEUTERIUM.get(), ModFluids.FLOWING_DEUTERIUM.get(),
                ModFluids.TRITIUM.get(), ModFluids.FLOWING_TRITIUM.get());
    }
}
