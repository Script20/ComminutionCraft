package com.script.comminutioncraft.client.compat.jei;

import com.script.comminutioncraft.common.recipe.ItemProcessingRecipe;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

/**
 * One item in -> a stack out (granulating, assembling, washing, ...), with the time of each machine that can do it on a
 * line of its own under it, then any notes. Times and costs come from the machines, times the recipe's operations (9 for
 * a block of raw ore).
 * A category can also show a {@link SecondOutput} that only comes some of the time (the Ore Purifier's by-product),
 * and the fluids each operation uses ({@link #withFluids}) as fluid slots beside the item input. Fluid amounts and that
 * chance only show in the slots' tooltips.
 */
public class ProcessingCategory<R extends ItemProcessingRecipe> extends AbstractRecipeCategory<RecipeHolder<R>> {
    private static final int WIDTH = 178;
    private static final int SLOT_Y = 5;
    private static final int ARROW_W = 24;
    private static final int GAP = 6;
    /** An output slot's background is 26 wide, 5 out from the item on every side. */
    private static final int OUTPUT_W = 26;
    private static final int OUTPUT_BORDER = 5;
    private static final int TEXT_X = 2;
    private static final int TEXT_Y = 30;
    private static final int LINE_HEIGHT = 10;
    private static final int TEXT_COLOR = 0xFF404040;

    /** A machine that runs this category's recipes: its time line's translation key and its process time. */
    public record Station(String timeKey, int ticks) {}

    /** A result that only comes some of the time, with its chance (0-1) per operation. */
    public record Chance(ItemStackTemplate stack, float chance) {}

    /**
     * Results each recipe gives only some of the time (the Ore Purifier's by-product, the Singularity Processor's rare
     * drops). They share one output slot, which cycles through them; hovering shows the shown item's chance. Being in a
     * slot is what lets JEI find the recipe from the item (R on a Singularity Shard).
     */
    public record SecondOutput<R>(Function<R, List<Chance>> outputs) {
        public SecondOutput(Function<R, ItemStackTemplate> stack, Function<R, Float> chance) {
            this(recipe -> List.of(new Chance(stack.apply(recipe), chance.apply(recipe))));
        }
    }

    /** A fluid each operation uses, and how much (mB). */
    public record FluidCost(Fluid fluid, int amount) {}

    private final List<Component> notes;
    private final Function<R, List<Component>> recipeNotes;
    private final @Nullable SecondOutput<R> secondOutput;
    private List<FluidCost> fluids = List.of();
    private Function<R, List<FluidCost>> recipeFluids = recipe -> List.of();
    private Function<R, List<Station>> recipeStations;

    public ProcessingCategory(IGuiHelper guiHelper, IRecipeHolderType<R> type, Component title, ItemLike icon,
                              List<Station> stations, List<Component> notes) {
        this(guiHelper, type, title, icon, stations, notes, recipe -> List.of(), 0, null);
    }

    /**
     * {@code recipeNotes} adds lines for particular recipes (the Singularity Processor's drops); {@code noteLines} is the
     * most lines all notes take, as JEI fixes the height per category. With a {@code secondOutput}, the recipe gets a
     * second output slot to the right.
     */
    public ProcessingCategory(IGuiHelper guiHelper, IRecipeHolderType<R> type, Component title, ItemLike icon,
                              List<Station> stations, List<Component> notes, Function<R, List<Component>> recipeNotes,
                              int noteLines, @Nullable SecondOutput<R> secondOutput) {
        super(type, title, guiHelper.createDrawableItemLike(icon), WIDTH, TEXT_Y + (stations.size() + noteLines) * LINE_HEIGHT);
        recipeStations = recipe -> stations;
        this.notes = notes;
        this.recipeNotes = recipeNotes;
        this.secondOutput = secondOutput;
    }

    /** Shows these fluids as input slots beside the item input (they replace a "Uses X mB" note). */
    public ProcessingCategory<R> withFluids(FluidCost... costs) {
        fluids = List.of(costs);
        return this;
    }

    /** Adds fluid slots that only some recipes use (the Antimatter Circuit's antimatter), after the shared ones. */
    public ProcessingCategory<R> withRecipeFluids(Function<R, List<FluidCost>> costs) {
        recipeFluids = costs;
        return this;
    }

    /** For recipes that only some of the machines can do: lists just those. */
    public ProcessingCategory<R> withRecipeStations(Function<R, List<Station>> stations) {
        recipeStations = stations;
        return this;
    }

    private List<FluidCost> fluidsFor(R recipe) {
        List<FluidCost> all = new ArrayList<>(fluids);
        all.addAll(recipeFluids.apply(recipe));
        all.replaceAll(cost -> new FluidCost(cost.fluid(), cost.amount() * recipe.getOperations()));
        return all;
    }

    /** 0.2398 -> "24%", 0.0441 -> "4.4%", 0.0045 -> "0.45%" */
    public static String percent(float chance) {
        String pattern = chance >= 0.1F ? "0" : chance >= 0.01F ? "0.#" : "0.##";
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.ROOT)).format(chance * 100) + "%";
    }

    private static Component chanceText(float chance) {
        return Component.translatable("jei.comminutioncraft.chance", percent(chance));
    }

    private List<Chance> secondOutputs(R recipe) {
        return secondOutput == null ? List.of() : secondOutput.outputs().apply(recipe);
    }

    // ---- Layout: [item][fluids] -> [output][second output], centred ----

    private int inputX(R recipe) {
        int outputs = secondOutputs(recipe).isEmpty() ? 1 : 2;
        int width = 18 + fluidsFor(recipe).size() * 18 + GAP + ARROW_W + GAP + outputs * OUTPUT_W;
        return (WIDTH - width) / 2 + 1;
    }

    private int arrowX(R recipe) {
        return inputX(recipe) - 1 + 18 + fluidsFor(recipe).size() * 18 + GAP;
    }

    private int outputX(R recipe) {
        return arrowX(recipe) + ARROW_W + GAP + OUTPUT_BORDER;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<R> recipe, IFocusGroup focuses) {
        int inputX = inputX(recipe.value());
        int outputX = outputX(recipe.value());
        builder.addInputSlot(inputX, SLOT_Y)
                .setStandardSlotBackground()
                .add(recipe.value().getIngredient());
        builder.addOutputSlot(outputX, SLOT_Y)
                .setOutputSlotBackground()
                .add(recipe.value().getResult());
        List<FluidCost> fluids = fluidsFor(recipe.value());
        for (int i = 0; i < fluids.size(); i++) {
            FluidCost cost = fluids.get(i);
            builder.addInputSlot(inputX + (i + 1) * 18, SLOT_Y)
                    .setStandardSlotBackground()
                    .setFluidRenderer(cost.amount(), false, 16, 16)
                    .add(cost.fluid(), cost.amount());
        }
        List<Chance> outputs = secondOutputs(recipe.value());
        if (!outputs.isEmpty()) {
            var slot = builder.addOutputSlot(outputX + OUTPUT_W, SLOT_Y).setOutputSlotBackground();
            for (Chance output : outputs) {
                slot.add(output.stack());
            }
            slot.addRichTooltipCallback((view, tooltip) -> view.getDisplayedItemStack().ifPresent(shown -> outputs.stream()
                    .filter(output -> ItemStack.isSameItemSameComponents(output.stack().create(), shown))
                    .findFirst()
                    .ifPresent(output -> tooltip.add(chanceText(output.chance()).copy().withStyle(ChatFormatting.GOLD)))));
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<R> recipe, IFocusGroup focuses) {
        int operations = recipe.value().getOperations();
        List<Station> stations = recipeStations.apply(recipe.value());
        builder.addAnimatedRecipeArrowWidget(stations.getFirst().ticks() * operations).setPosition(arrowX(recipe.value()), SLOT_Y);
        List<FormattedText> lines = new ArrayList<>();
        for (Station station : stations) {
            lines.add(Component.translatable(station.timeKey(), seconds(station.ticks() * operations)));
        }
        lines.addAll(notes);
        lines.addAll(recipeNotes.apply(recipe.value()));
        builder.addText(lines, WIDTH - 2 * TEXT_X, getHeight() - TEXT_Y)
                .setPosition(TEXT_X, TEXT_Y)
                .setLineSpacing(LINE_HEIGHT - 9)
                .setColor(TEXT_COLOR);
    }

    /** 150 -> "7.5s", 75 -> "3.75s" */
    private static String seconds(int ticks) {
        return new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(ticks / 20.0) + "s";
    }
}
