package com.script.comminutioncraft.common.machine.control;

import com.script.comminutioncraft.common.registry.ModDataComponents;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A machine's player settings: its {@link RedstoneMode} and a {@link SideMode} per {@link RelativeSide}.
 * Saved with the block entity, synced to open GUIs through two menu data slots ({@link #packSides()} fits 6 sides
 * x 2 bits in one 16-bit slot), and changed from the GUI with menu button clicks ({@link #handleButton}).
 */
public final class MachineControls {
    /** Menu button ids: 0 cycles the redstone mode, 1..6 cycle {@code RelativeSide.values()[id - 1]}, 7 sets every side to None. */
    public static final int BUTTON_REDSTONE = 0;
    public static final int BUTTON_FIRST_SIDE = 1;
    public static final int BUTTON_CLEAR_SIDES = BUTTON_FIRST_SIDE + RelativeSide.values().length;

    /** The modes a face cycles through, in order. */
    public static final List<SideMode> STANDARD = List.of(SideMode.INPUT, SideMode.OUTPUT, SideMode.NONE);
    public static final List<SideMode> WITH_BYPRODUCT = List.of(SideMode.INPUT, SideMode.OUTPUT, SideMode.BYPRODUCT, SideMode.NONE);
    public static final List<SideMode> OUTPUT_ONLY = List.of(SideMode.OUTPUT, SideMode.NONE);

    private final EnumMap<RelativeSide, SideMode> defaults;
    private final EnumMap<RelativeSide, SideMode> sides;
    private final Runnable onChanged;
    private final List<SideMode> modes;
    private RedstoneMode redstone = RedstoneMode.IGNORE;

    /** @param onChanged called after any change (save the block entity, refresh hopper/pipe capabilities) */
    public MachineControls(Map<RelativeSide, SideMode> defaults, Runnable onChanged) {
        this(defaults, onChanged, STANDARD);
    }

    /** @param modes what faces can be set to: {@link #STANDARD}, {@link #WITH_BYPRODUCT} or {@link #OUTPUT_ONLY} */
    public MachineControls(Map<RelativeSide, SideMode> defaults, Runnable onChanged, List<SideMode> modes) {
        this.defaults = new EnumMap<>(defaults);
        this.sides = new EnumMap<>(defaults);
        this.onChanged = onChanged;
        this.modes = modes;
    }

    /** The usual layout: output at the bottom, input everywhere else. */
    public static Map<RelativeSide, SideMode> outputBelow() {
        EnumMap<RelativeSide, SideMode> map = new EnumMap<>(RelativeSide.class);
        for (RelativeSide side : RelativeSide.values()) {
            map.put(side, side == RelativeSide.BOTTOM ? SideMode.OUTPUT : SideMode.INPUT);
        }
        return map;
    }

    /** Every face gives, for blocks that take nothing in. */
    public static Map<RelativeSide, SideMode> outputEverywhere() {
        EnumMap<RelativeSide, SideMode> map = new EnumMap<>(RelativeSide.class);
        for (RelativeSide side : RelativeSide.values()) {
            map.put(side, SideMode.OUTPUT);
        }
        return map;
    }

    // ---- Redstone ----

    public RedstoneMode redstone() {
        return redstone;
    }

    public void setRedstone(RedstoneMode mode) {
        redstone = mode;
        onChanged.run();
    }

    public boolean canRun(Level level, BlockPos pos) {
        return redstone.allows(level.hasNeighborSignal(pos));
    }

    // ---- Sides ----

    public SideMode side(RelativeSide side) {
        return sides.get(side);
    }

    /** The mode of a world-facing side of a machine whose front points {@code facing}. */
    public SideMode side(Direction facing, Direction worldSide) {
        return sides.get(RelativeSide.of(facing, worldSide));
    }

    public void setSide(RelativeSide side, SideMode mode) {
        sides.put(side, mode);
        onChanged.run();
    }

    public SideMode cycleSide(RelativeSide side) {
        SideMode next = modes.get((modes.indexOf(sides.get(side)) + 1) % modes.size());
        setSide(side, next);
        return next;
    }

    /** Whether faces can be set to Input at all. */
    public boolean takesInput() {
        return modes.contains(SideMode.INPUT);
    }

    public int packSides() {
        int packed = 0;
        for (RelativeSide side : RelativeSide.values()) {
            packed |= sides.get(side).ordinal() << (side.ordinal() * 2);
        }
        return packed;
    }

    public static SideMode unpackSide(int packed, RelativeSide side) {
        return SideMode.byOrdinal((packed >> (side.ordinal() * 2)) & 0b11);
    }

    private void unpackSides(int packed) {
        for (RelativeSide side : RelativeSide.values()) {
            sides.put(side, unpackSide(packed, side));
        }
    }

    // ---- GUI buttons ----

    /** Applies a menu button click. Returns false for ids that aren't ours. */
    public boolean handleButton(int id) {
        if (id == BUTTON_REDSTONE) {
            setRedstone(redstone.next());
            return true;
        }
        if (id == BUTTON_CLEAR_SIDES) {
            for (RelativeSide side : RelativeSide.values()) {
                sides.put(side, SideMode.NONE);
            }
            onChanged.run();
            return true;
        }
        int sideIndex = id - BUTTON_FIRST_SIDE;
        if (sideIndex >= 0 && sideIndex < RelativeSide.values().length) {
            cycleSide(RelativeSide.values()[sideIndex]);
            return true;
        }
        return false;
    }

    /** For menus' {@code clickMenuButton}: on the server the menu's container is the machine itself. */
    public static boolean handleMenuButton(Container container, int id) {
        return container instanceof ControllableMachine machine && machine.getControls().handleButton(id);
    }

    // ---- Kept on the item when picked up with the wrench ----

    public MachineSettings settings() {
        return new MachineSettings(redstone, packSides());
    }

    public void saveTo(DataComponentMap.Builder components) {
        components.set(ModDataComponents.MACHINE_SETTINGS.get(), settings());
    }

    /** Restores the settings from the item the machine was placed from, if it has any. */
    public void loadFrom(DataComponentGetter components) {
        MachineSettings saved = components.get(ModDataComponents.MACHINE_SETTINGS.get());
        if (saved != null) {
            redstone = saved.redstone();
            unpackSides(saved.sides());
            onChanged.run();
        }
    }

    // ---- Saving ----

    public void save(ValueOutput output) {
        output.putInt("redstone_mode", redstone.ordinal());
        output.putInt("side_config", packSides());
    }

    public void load(ValueInput input) {
        redstone = RedstoneMode.byOrdinal(input.getIntOr("redstone_mode", 0));
        sides.putAll(defaults);
        input.getInt("side_config").ifPresent(this::unpackSides);
    }
}
