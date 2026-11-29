package com.script.comminutioncraft.common.compat.jade;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.ElectricMachineBlockEntity;
import com.script.comminutioncraft.common.machine.FuelMachineBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;
import net.minecraft.world.phys.Vec2;

/**
 * Jade view for processing machines (both tiers), like Jade's own furnace view:
 * input (+ fuel for tier 1) -> progress arrow -> output. Energy is shown by Jade itself from the FE capability.
 */
public class MachineProvider implements StreamServerDataProvider<BlockAccessor, MachineProvider.Data> {
    public static final MachineProvider INSTANCE = new MachineProvider();
    public static final ResourceLocation UID = ComminutionCraft.id("machine");

    @Override
    public boolean shouldRequestData(BlockAccessor accessor) {
        return accessor.getBlockEntity() instanceof FuelMachineBlockEntity || accessor.getBlockEntity() instanceof ElectricMachineBlockEntity;
    }

    @Override
    public @Nullable Data streamData(BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof FuelMachineBlockEntity machine) {
            return new Data(List.of(machine.getProgress()), machine.getTotalProcessTime(), List.of(
                    machine.getItem(FuelMachineBlockEntity.SLOT_INPUT),
                    machine.getItem(FuelMachineBlockEntity.SLOT_FUEL),
                    machine.getItem(FuelMachineBlockEntity.SLOT_OUTPUT)));
        }
        if (accessor.getBlockEntity() instanceof ElectricMachineBlockEntity machine) {
            List<Integer> progress = new ArrayList<>();
            List<ItemStack> items = new ArrayList<>();
            for (int lane = 0; lane < machine.lanes(); lane++) {
                progress.add(machine.getLaneProgress(lane));
                items.add(machine.getItem(machine.inputSlot(lane)));
                items.add(machine.getItem(machine.outputSlot(lane)));
            }
            return new Data(progress, machine.getTotalProcessTime(), items);
        }
        return null;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    /**
     * One row per lane (a factory has 2-4): each row's progress, and the inventory row after row ([input, fuel, output]
     * for tier 1, [input, output] for the electric machines).
     */
    public record Data(List<Integer> progress, int total, List<ItemStack> inventory) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Data::progress,
                ByteBufCodecs.VAR_INT, Data::total,
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Data::inventory,
                Data::new);
    }

    public static class Client implements IBlockComponentProvider {
        public static final Client INSTANCE = new Client();

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            Data data = MachineProvider.INSTANCE.decodeFromData(accessor).orElse(null);
            if (data == null || data.inventory().stream().allMatch(ItemStack::isEmpty)) {
                return;
            }
            int rows = data.progress().size();
            int perRow = data.inventory().size() / Math.max(1, rows);
            for (int row = 0; row < rows; row++) {
                List<ItemStack> items = data.inventory().subList(row * perRow, (row + 1) * perRow);
                if (rows > 1 && items.stream().allMatch(ItemStack::isEmpty)) {
                    continue; // an idle factory lane
                }
                tooltip.add(IElementHelper.get().item(items.get(0)));
                for (ItemStack middle : items.subList(1, items.size() - 1)) {
                    tooltip.append(IElementHelper.get().item(middle));
                }
                float progress = data.total() == 0 ? 0 : (float) data.progress().get(row) / data.total();
                tooltip.append(IElementHelper.get().spacer(4, 0));
                tooltip.append(IElementHelper.get().progress(progress).translate(new Vec2(-2, 0)));
                tooltip.append(IElementHelper.get().item(items.get(items.size() - 1)));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}
