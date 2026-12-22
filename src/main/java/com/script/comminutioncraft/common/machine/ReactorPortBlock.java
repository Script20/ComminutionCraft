package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.registry.ModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Fusion Reactor port, in the shell: Input (takes fuel pellets and plasma) or Output (gives FE and tritium), switched
 * with the wrench like the Accelerator Port (it shares that block's {@code output} property and toggle).
 */
public class ReactorPortBlock extends AcceleratorPortBlock {
    public ReactorPortBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<? extends BlockEntity> getBlockEntityType() {
        return ModBlockEntities.REACTOR_PORT.get();
    }
}
