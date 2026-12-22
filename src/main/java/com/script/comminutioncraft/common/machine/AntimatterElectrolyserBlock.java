package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.registry.ModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class AntimatterElectrolyserBlock extends MachineBlock {
    public AntimatterElectrolyserBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<AntimatterElectrolyserBlockEntity> getBlockEntityType() {
        return ModBlockEntities.ANTIMATTER_ELECTROLYSER.get();
    }
}
