package com.script.comminutioncraft.common.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A block entity with work to do when its block is broken or replaced (drop contents, stored XP, upgrades...).
 * Stands in for 26.1's {@code BlockEntity.preRemoveSideEffects}: {@link MachineBlock#onRemove} calls it while the
 * block entity is still there.
 */
public interface BlockRemoval {
    void preRemoveSideEffects(BlockPos pos, BlockState state);
}
