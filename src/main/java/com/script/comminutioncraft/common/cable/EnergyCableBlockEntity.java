package com.script.comminutioncraft.common.cable;

import com.script.comminutioncraft.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An empty block entity on every energy cable. It holds and does nothing (the FE capability stays on the block):
 * some mods only look for neighbours through {@code level.getBlockEntity(pos)}, e.g. Flux Networks' Flux Point,
 * which never sent power into a cable without one.
 */
public class EnergyCableBlockEntity extends BlockEntity {
    public EnergyCableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_CABLE.get(), pos, state);
    }
}
