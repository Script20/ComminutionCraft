package com.script.comminutioncraft.client.compat.jei;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.client.gui.CoalGranulatorScreen;
import com.script.comminutioncraft.client.gui.CoalSmelterScreen;
import com.script.comminutioncraft.client.gui.CreativeChestScreen;
import com.script.comminutioncraft.client.gui.ElectricGeneratorScreen;
import com.script.comminutioncraft.client.gui.ElectricMachineScreen;
import com.script.comminutioncraft.client.gui.FactoryScreen;
import com.script.comminutioncraft.client.gui.FluidPipeScreen;
import com.script.comminutioncraft.client.gui.ItemPipeScreen;
import com.script.comminutioncraft.client.gui.MachineScreen;
import com.script.comminutioncraft.client.gui.OreMinerScreen;
import com.script.comminutioncraft.client.gui.PlasmaMachineScreen;
import com.script.comminutioncraft.common.cable.FluidPipeMenu;
import com.script.comminutioncraft.common.data.ProcessedMetal;
import com.script.comminutioncraft.common.machine.AnnihilationGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterElectrolyserBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterPurifierBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterWasherBlockEntity;
import com.script.comminutioncraft.common.machine.AtmosphericWaterGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.CircuitAssemblerBlockEntity;
import com.script.comminutioncraft.common.machine.CoalGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectrolyserBlockEntity;
import com.script.comminutioncraft.common.machine.FrothFlotationCellBlockEntity;
import com.script.comminutioncraft.common.machine.IsotopeSeparatorBlockEntity;
import com.script.comminutioncraft.common.machine.MhdGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.OrePurifierBlockEntity;
import com.script.comminutioncraft.common.machine.OreWasherBlockEntity;
import com.script.comminutioncraft.common.machine.PelletPressBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.SingularityProcessorBlockEntity;
import com.script.comminutioncraft.common.machine.TritiumBreederBlockEntity;
import com.script.comminutioncraft.common.machine.miner.OreMinerBlockEntity;
import com.script.comminutioncraft.common.machine.miner.OreMinerMenu;
import com.script.comminutioncraft.common.network.SetGhostFluidPayload;
import com.script.comminutioncraft.common.network.SetGhostItemPayload;
import com.script.comminutioncraft.common.pipe.ItemPipeMenu;
import com.script.comminutioncraft.common.recipe.AssemblingRecipe;
import com.script.comminutioncraft.common.recipe.FlotationRecipe;
import com.script.comminutioncraft.common.recipe.GranulatingRecipe;
import com.script.comminutioncraft.common.recipe.PressingRecipe;
import com.script.comminutioncraft.common.recipe.PurifyingRecipe;
import com.script.comminutioncraft.common.recipe.SingularityRecipe;
import com.script.comminutioncraft.common.recipe.WashingRecipe;
import com.script.comminutioncraft.common.registry.ModFluids;
import com.script.comminutioncraft.common.registry.ModItems;
import com.script.comminutioncraft.common.registry.ModMenus;
import com.script.comminutioncraft.common.registry.ModRecipes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * JEI: a Granulating category (both granulators), our smelters and the generator listed as smelting / fuel
 * stations, and clickable progress arrows and flames in our GUIs. Found by JEI through {@link JeiPlugin};
 * JEI is compileOnly, so none of this loads without it.
 */
@JeiPlugin
public class ComminutionJeiPlugin implements IModPlugin {
    public static final Supplier<RecipeType<RecipeHolder<GranulatingRecipe>>> GRANULATING =
            RecipeType.createFromDeferredVanilla(ModRecipes.GRANULATING_TYPE::get);
    public static final Supplier<RecipeType<RecipeHolder<AssemblingRecipe>>> ASSEMBLING =
            RecipeType.createFromDeferredVanilla(ModRecipes.ASSEMBLING_TYPE::get);
    public static final Supplier<RecipeType<RecipeHolder<WashingRecipe>>> WASHING =
            RecipeType.createFromDeferredVanilla(ModRecipes.WASHING_TYPE::get);
    public static final Supplier<RecipeType<RecipeHolder<FlotationRecipe>>> FLOTATION =
            RecipeType.createFromDeferredVanilla(ModRecipes.FLOTATION_TYPE::get);
    public static final Supplier<RecipeType<RecipeHolder<SingularityRecipe>>> SINGULARITY =
            RecipeType.createFromDeferredVanilla(ModRecipes.SINGULARITY_TYPE::get);
    public static final Supplier<RecipeType<RecipeHolder<PressingRecipe>>> PRESSING =
            RecipeType.createFromDeferredVanilla(ModRecipes.PRESSING_TYPE::get);
    public static final Supplier<RecipeType<RecipeHolder<PurifyingRecipe>>> PURIFYING =
            RecipeType.createFromDeferredVanilla(ModRecipes.PURIFYING_TYPE::get);

    // Positions match the GUI textures (see MachineScreen)
    private static final int ARROW_X = 79;
    private static final int ARROW_Y = 34;
    private static final int ARROW_W = 24;
    private static final int ARROW_H = 17;

    @Override
    public ResourceLocation getPluginUid() {
        return ComminutionCraft.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        List<ProcessingCategory.Station> granulators = List.of(
                new ProcessingCategory.Station("jei.comminutioncraft.time.coal_granulator", CoalGranulatorBlockEntity.PROCESS_TIME.get()),
                new ProcessingCategory.Station("jei.comminutioncraft.time.electric_granulator", ElectricGranulatorBlockEntity.PROCESS_TIME.get()),
                new ProcessingCategory.Station("jei.comminutioncraft.time.plasma_granulator", PlasmaGranulatorBlockEntity.PROCESS_TIME.get()),
                new ProcessingCategory.Station("jei.comminutioncraft.time.antimatter_granulator",
                        AntimatterGranulatorBlockEntity.PROCESS_TIME.get()));
        List<ProcessingCategory.Station> electricGranulators = granulators.subList(1, granulators.size());
        registration.addRecipeCategories(
                new ProcessingCategory<>(gui, GRANULATING.get(), Component.translatable("jei.comminutioncraft.granulating"),
                        ModItems.COAL_GRANULATOR.get(), granulators, List.of())
                        .withRecipeStations(recipe -> recipe.getMinTier() >= 2 ? electricGranulators : granulators),
                new ProcessingCategory<>(gui, ASSEMBLING.get(), Component.translatable("jei.comminutioncraft.assembling"),
                        ModItems.CIRCUIT_ASSEMBLER.get(), List.of(
                        new ProcessingCategory.Station("jei.comminutioncraft.time.circuit_assembler", CircuitAssemblerBlockEntity.PROCESS_TIME.get())),
                        List.of()).withFluids(
                        new ProcessingCategory.FluidCost(ModFluids.PLASMA.get(), CircuitAssemblerBlockEntity.PLASMA_PER_OPERATION.get()))
                        .withRecipeFluids(recipe -> recipe.getAntimatter() > 0
                                ? List.of(new ProcessingCategory.FluidCost(ModFluids.ANTIMATTER.get(), recipe.getAntimatter()))
                                : List.of()),
                new ProcessingCategory<>(gui, WASHING.get(), Component.translatable("jei.comminutioncraft.washing"),
                        ModItems.ORE_WASHER.get(), List.of(
                        new ProcessingCategory.Station("jei.comminutioncraft.time.ore_washer", OreWasherBlockEntity.PROCESS_TIME.get()),
                        new ProcessingCategory.Station("jei.comminutioncraft.time.antimatter_washer",
                                AntimatterWasherBlockEntity.PROCESS_TIME.get())),
                        List.of()).withFluids(new ProcessingCategory.FluidCost(Fluids.WATER, OreWasherBlockEntity.WATER_PER_OPERATION.get())),
                new ProcessingCategory<>(gui, PRESSING.get(), Component.translatable("jei.comminutioncraft.pressing"),
                        ModItems.PELLET_PRESS.get(), List.of(
                        new ProcessingCategory.Station("jei.comminutioncraft.time.pellet_press", PelletPressBlockEntity.PROCESS_TIME.get())),
                        List.of()).withFluids(
                        new ProcessingCategory.FluidCost(ModFluids.DEUTERIUM.get(), PelletPressBlockEntity.DEUTERIUM_PER_PELLET.get()),
                        new ProcessingCategory.FluidCost(ModFluids.TRITIUM.get(), PelletPressBlockEntity.TRITIUM_PER_PELLET.get())),
                new ProcessingCategory<>(gui, PURIFYING.get(), Component.translatable("jei.comminutioncraft.purifying"),
                        ModItems.ORE_PURIFIER.get(), List.of(
                        new ProcessingCategory.Station("jei.comminutioncraft.time.ore_purifier", OrePurifierBlockEntity.PROCESS_TIME.get()),
                        new ProcessingCategory.Station("jei.comminutioncraft.time.antimatter_purifier",
                                AntimatterPurifierBlockEntity.PROCESS_TIME.get())),
                        List.of(), recipe -> List.of(), 0,
                        new ProcessingCategory.SecondOutput<>(PurifyingRecipe::getByproduct, PurifyingRecipe::getChance)).withFluids(
                        new ProcessingCategory.FluidCost(ModFluids.OXYGEN.get(), OrePurifierBlockEntity.OXYGEN_PER_OPERATION.get())),
                new ProcessingCategory<>(gui, FLOTATION.get(), Component.translatable("jei.comminutioncraft.flotation"),
                        ModItems.FROTH_FLOTATION_CELL.get(), List.of(
                        new ProcessingCategory.Station("jei.comminutioncraft.time.froth_flotation_cell",
                                FrothFlotationCellBlockEntity.PROCESS_TIME.get())),
                        List.of()).withFluids(
                        new ProcessingCategory.FluidCost(Fluids.WATER, FrothFlotationCellBlockEntity.WATER_PER_OPERATION.get()),
                        new ProcessingCategory.FluidCost(ModFluids.OXYGEN.get(), FrothFlotationCellBlockEntity.OXYGEN_PER_OPERATION.get())),
                new ProcessingCategory<>(gui, SINGULARITY.get(), Component.translatable("jei.comminutioncraft.singularity"),
                        ModItems.SINGULARITY_PROCESSOR.get(), List.of(
                        new ProcessingCategory.Station("jei.comminutioncraft.time.singularity_processor",
                                SingularityProcessorBlockEntity.PROCESS_TIME.get())),
                        List.of(Component.translatable("jei.comminutioncraft.singularity.needs_hole",
                                SingularityProcessorBlockEntity.REACTOR_RANGE.get())),
                        recipe -> recipe.getByproducts().stream().map(b -> (Component) Component.translatable(
                                "jei.comminutioncraft.singularity.byproduct", b.item().getHoverName(),
                                ProcessingCategory.percent(recipe.chancePerItem(b)))).toList(), 7,
                        new ProcessingCategory.SecondOutput<SingularityRecipe>(recipe -> recipe.getByproducts().stream()
                                .map(b -> new ProcessingCategory.Chance(b.item(), recipe.chancePerItem(b))).toList())),
                new FusionReactorCategory(gui),
                new ParticleAcceleratorCategory(gui),
                new EventHorizonCategory(gui));
        for (FluidMachinePage page : fluidMachinePages()) {
            registration.addRecipeCategories(new FluidConversionCategory(gui, page.type(), page.machine()));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // 1.21.1 sends every recipe to the client, so JEI reads them from the client level's recipe manager
        registration.addRecipes(GRANULATING.get(), recipes(ModRecipes.GRANULATING_TYPE.get()));
        registration.addRecipes(ASSEMBLING.get(), recipes(ModRecipes.ASSEMBLING_TYPE.get()));
        registration.addRecipes(WASHING.get(), recipes(ModRecipes.WASHING_TYPE.get()));
        registration.addRecipes(PRESSING.get(), recipes(ModRecipes.PRESSING_TYPE.get()));
        registration.addRecipes(FLOTATION.get(), recipes(ModRecipes.FLOTATION_TYPE.get()));
        registration.addRecipes(SINGULARITY.get(), recipes(ModRecipes.SINGULARITY_TYPE.get()));
        // the Coal Drill's new-bit recipe is a special recipe JEI can't show: a plain shapeless stand-in for it
        registration.addRecipes(RecipeTypes.CRAFTING, List.of(new RecipeHolder<CraftingRecipe>(
                ComminutionCraft.id("coal_drill_new_bit_display"),
                new ShapelessRecipe("", CraftingBookCategory.EQUIPMENT, new ItemStack(ModItems.COAL_DRILL.get()),
                        NonNullList.of(Ingredient.EMPTY, Ingredient.of(ModItems.COAL_DRILL.get()), Ingredient.of(ModItems.DRILL_BIT.get()))))));
        registration.addRecipes(PURIFYING.get(), recipes(ModRecipes.PURIFYING_TYPE.get()));
        registration.addRecipes(FusionReactorCategory.TYPE, List.of(FusionReactorCategory.Structure.INSTANCE));
        registration.addRecipes(ParticleAcceleratorCategory.TYPE, List.of(ParticleAcceleratorCategory.Structure.INSTANCE));
        registration.addRecipes(EventHorizonCategory.TYPE, List.of(EventHorizonCategory.Structure.INSTANCE));
        for (FluidMachinePage page : fluidMachinePages()) {
            registration.addRecipes(page.type(), List.of(page.conversion()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(GRANULATING.get(),
                ModItems.COAL_GRANULATOR.get(), ModItems.ELECTRIC_GRANULATOR.get(), ModItems.PLASMA_GRANULATOR.get(),
                ModItems.PLASMA_GRANULATING_FACTORY.get(), ModItems.ANTIMATTER_GRANULATOR.get(), ModItems.ANTIMATTER_GRANULATING_FACTORY.get());
        registration.addRecipeCatalysts(RecipeTypes.SMELTING,
                ModItems.COAL_SMELTER.get(), ModItems.ELECTRIC_SMELTER.get(), ModItems.ELECTRIC_SMELTING_FACTORY.get(),
                ModItems.PLASMA_SMELTER.get(), ModItems.PLASMA_SMELTING_FACTORY.get(), ModItems.ANTIMATTER_SMELTER.get(),
                ModItems.ANTIMATTER_SMELTING_FACTORY.get());
        registration.addRecipeCatalysts(ASSEMBLING.get(), ModItems.CIRCUIT_ASSEMBLER.get());
        registration.addRecipeCatalysts(WASHING.get(), ModItems.ORE_WASHER.get(), ModItems.ANTIMATTER_WASHER.get(),
                ModItems.ANTIMATTER_WASHING_FACTORY.get());
        registration.addRecipeCatalysts(FLOTATION.get(), ModItems.FROTH_FLOTATION_CELL.get());
        registration.addRecipeCatalysts(SINGULARITY.get(), ModItems.SINGULARITY_PROCESSOR.get());
        registration.addRecipeCatalysts(PRESSING.get(), ModItems.PELLET_PRESS.get());
        registration.addRecipeCatalysts(PURIFYING.get(), ModItems.ORE_PURIFIER.get(), ModItems.PURIFYING_FACTORY.get(),
                ModItems.ANTIMATTER_PURIFIER.get(), ModItems.ANTIMATTER_PURIFYING_FACTORY.get());
        registration.addRecipeCatalysts(FusionReactorCategory.TYPE, ModItems.REACTOR_CONTROLLER.get());
        // the multiblocks' other blocks find their page through its hidden inputs (MultiblockCategory)
        registration.addRecipeCatalysts(EventHorizonCategory.TYPE, ModItems.HORIZON_CONTROLLER.get());
        registration.addRecipeCatalysts(ParticleAcceleratorCategory.TYPE, ModItems.ACCELERATOR_CONTROLLER.get());
        for (FluidMachinePage page : fluidMachinePages()) {
            registration.addRecipeCatalysts(page.type(), page.machine());
        }
        // Everything that burns furnace fuel
        registration.addRecipeCatalysts(RecipeTypes.FUELING,
                ModItems.COAL_GRANULATOR.get(), ModItems.COAL_SMELTER.get(), ModItems.ELECTRIC_GENERATOR.get());
    }

    private static <I extends RecipeInput, R extends Recipe<I>> List<RecipeHolder<R>> recipes(
            net.minecraft.world.item.crafting.RecipeType<R> type) { // (JEI's RecipeType has the short name here)
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? List.of() : level.getRecipeManager().getAllRecipesFor(type);
    }

    // ---- The fluid machines' pages (no recipes of their own: what they turn into what, per step) ----

    private record FluidMachinePage(RecipeType<FluidConversionCategory.Conversion> type, ItemLike machine,
                                    FluidConversionCategory.Conversion conversion) {}

    private static final Map<String, RecipeType<FluidConversionCategory.Conversion>> PAGE_TYPES = new HashMap<>();

    private static RecipeType<FluidConversionCategory.Conversion> pageType(String name) {
        return PAGE_TYPES.computeIfAbsent(name, n -> RecipeType.create(ComminutionCraft.MODID, n, FluidConversionCategory.Conversion.class));
    }

    private static FluidMachinePage page(String name, ItemLike machine, List<FluidConversionCategory.Amount> in,
                                         List<FluidConversionCategory.Amount> out, Component line) {
        return new FluidMachinePage(pageType(name), machine, new FluidConversionCategory.Conversion(in, out, line));
    }

    /** A generator's page: fluid in, FE out, with "X FE per mB" and its rate on two lines. */
    private static FluidMachinePage generatorPage(String name, ItemLike machine, List<FluidConversionCategory.Amount> in,
                                                  int energyPerMb, Component rate) {
        Component perMb = Component.translatable("jei.comminutioncraft.generator.per_mb", String.format(Locale.ROOT, "%,d", energyPerMb));
        return new FluidMachinePage(pageType(name), machine, new FluidConversionCategory.Conversion(in, List.of(), List.of(perMb, rate), true));
    }

    private static FluidMachinePage electrolyserPage(String name, ItemLike machine, int hydrogenPerTick) {
        return page(name, machine,
                List.of(new FluidConversionCategory.Amount(Fluids.WATER, ElectrolyserBlockEntity.WATER_PER_HYDROGEN.get() * 2)),
                List.of(new FluidConversionCategory.Amount(ModFluids.HYDROGEN.get(), 2),
                        new FluidConversionCategory.Amount(ModFluids.OXYGEN.get(), 1, Component.translatable("jei.comminutioncraft.byproduct_face"))),
                Component.translatable("jei.comminutioncraft.fe_per_mb", ElectrolyserBlockEntity.ENERGY_PER_HYDROGEN.get(), hydrogenPerTick));
    }

    private static List<FluidMachinePage> fluidMachinePages() {
        int plainsWater = AtmosphericWaterGeneratorBlockEntity.WATER_PER_SOURCE.get() * 2;
        return List.of(
                new FluidMachinePage(pageType("atmospheric_water_generator"), ModItems.ATMOSPHERIC_WATER_GENERATOR.get(),
                        new FluidConversionCategory.Conversion(List.of(),
                                List.of(new FluidConversionCategory.Amount(Fluids.WATER, plainsWater,
                                        Component.translatable("jei.comminutioncraft.water_generator.note"))),
                                List.of(Component.translatable("jei.comminutioncraft.water_generator.sources"),
                                        Component.translatable("jei.comminutioncraft.water_generator.rate", plainsWater)), false)),
                electrolyserPage("electrolyser", ModItems.ELECTROLYSER.get(), ElectrolyserBlockEntity.MAX_HYDROGEN_PER_TICK.get()),
                electrolyserPage("antimatter_electrolyser", ModItems.ANTIMATTER_ELECTROLYSER.get(),
                        AntimatterElectrolyserBlockEntity.HYDROGEN_PER_TICK.get()),
                page("plasma_generator", ModItems.PLASMA_GENERATOR.get(),
                        List.of(new FluidConversionCategory.Amount(ModFluids.HYDROGEN.get(), 1)),
                        List.of(new FluidConversionCategory.Amount(ModFluids.PLASMA.get(), 1)),
                        Component.translatable("jei.comminutioncraft.fe_per_mb", PlasmaGeneratorBlockEntity.ENERGY_PER_MB.get(),
                                PlasmaGeneratorBlockEntity.MAX_PLASMA_PER_TICK.get())),
                generatorPage("mhd_generator", ModItems.MHD_GENERATOR.get(),
                        List.of(new FluidConversionCategory.Amount(ModFluids.PLASMA.get(), 1)), MhdGeneratorBlockEntity.ENERGY_PER_MB.get(),
                        Component.translatable("jei.comminutioncraft.generator.up_to", String.format(Locale.ROOT, "%,d",
                                MhdGeneratorBlockEntity.ENERGY_PER_MB.get() * MhdGeneratorBlockEntity.MAX_PLASMA_PER_TICK.get()))),
                generatorPage("annihilation_generator", ModItems.ANNIHILATION_GENERATOR.get(),
                        List.of(new FluidConversionCategory.Amount(ModFluids.ANTIMATTER.get(), 1)),
                        AnnihilationGeneratorBlockEntity.ENERGY_PER_MB.get(),
                        Component.translatable("jei.comminutioncraft.generator.while_burning", String.format(Locale.ROOT, "%,d",
                                AnnihilationGeneratorBlockEntity.energyPerTick()))),
                page("isotope_separator", ModItems.ISOTOPE_SEPARATOR.get(),
                        List.of(new FluidConversionCategory.Amount(Fluids.WATER, IsotopeSeparatorBlockEntity.WATER_PER_MB.get())),
                        List.of(new FluidConversionCategory.Amount(ModFluids.DEUTERIUM.get(), 1)),
                        Component.translatable("jei.comminutioncraft.fe_per_mb", IsotopeSeparatorBlockEntity.ENERGY_PER_MB.get(),
                                IsotopeSeparatorBlockEntity.MAX_DEUTERIUM_PER_TICK.get())),
                page("tritium_breeder", ModItems.TRITIUM_BREEDER.get(),
                        List.of(new FluidConversionCategory.Amount(ModFluids.DEUTERIUM.get(), 1)),
                        List.of(new FluidConversionCategory.Amount(ModFluids.TRITIUM.get(), 1)),
                        Component.translatable("jei.comminutioncraft.fe_per_mb", TritiumBreederBlockEntity.ENERGY_PER_MB.get(),
                                TritiumBreederBlockEntity.MAX_TRITIUM_PER_TICK.get())));
    }

    /** Granulated and washed forms of other mods' metals that aren't in this pack stay out of the ingredient list. */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        List<ItemStack> unused = ProcessedMetal.ALL.stream()
                .filter(metal -> !metal.isAvailable())
                .flatMap(metal -> Stream.of(new ItemStack(metal.granulated().get()), new ItemStack(metal.washed().get()),
                        new ItemStack(metal.concentrate().get()),
                        new ItemStack(metal.purified().get())))
                .toList();
        if (!unused.isEmpty()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, unused);
        }
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        // Creative Chest: drop any item from JEI onto its slot to pick it
        registration.addGhostIngredientHandler(CreativeChestScreen.class, new IGhostIngredientHandler<>() {
            @Override
            public <I> List<Target<I>> getTargetsTyped(CreativeChestScreen screen, ITypedIngredient<I> ingredient, boolean doStart) {
                if (ingredient.getItemStack().isEmpty()) {
                    return List.of();
                }
                Rect2i area = new Rect2i(screen.slotScreenX(), screen.slotScreenY(), 16, 16);
                return List.of(new Target<>() {
                    @Override
                    public Rect2i getArea() {
                        return area;
                    }

                    @Override
                    public void accept(I dropped) {
                        ingredient.getItemStack().ifPresent(stack ->
                                PacketDistributor.sendToServer(new SetGhostItemPayload(0, stack.copyWithCount(1))));
                    }
                });
            }

            @Override
            public void onComplete() {}
        });
        registration.addGhostIngredientHandler(ItemPipeScreen.class, new IGhostIngredientHandler<>() {
            @Override
            public <I> List<Target<I>> getTargetsTyped(ItemPipeScreen screen, ITypedIngredient<I> ingredient, boolean doStart) {
                if (ingredient.getItemStack().isEmpty() || !screen.getMenu().hasCircuit()) {
                    return List.of();
                }
                List<Target<I>> targets = new ArrayList<>();
                for (int i = 0; i < screen.getMenu().filterSlots(); i++) {
                    int slot = ItemPipeMenu.FILTER_START + i;
                    Rect2i area = new Rect2i(screen.filterScreenX(i), screen.filterScreenY(i), 16, 16);
                    targets.add(new Target<>() {
                        @Override
                        public Rect2i getArea() {
                            return area;
                        }

                        @Override
                        public void accept(I dropped) {
                            ingredient.getItemStack().ifPresent(stack ->
                                    PacketDistributor.sendToServer(new SetGhostItemPayload(slot, stack.copyWithCount(1))));
                        }
                    });
                }
                return targets;
            }

            @Override
            public void onComplete() {}
        });

        // fluids (or a fluid's bucket) onto a fluid pipe's filter cells
        registration.addGhostIngredientHandler(FluidPipeScreen.class, new IGhostIngredientHandler<>() {
            @Override
            public <I> List<Target<I>> getTargetsTyped(FluidPipeScreen screen, ITypedIngredient<I> ingredient, boolean doStart) {
                FluidStack fluid = ingredient.getIngredient(NeoForgeTypes.FLUID_STACK).map(stack -> stack.copyWithAmount(1))
                        .orElseGet(() -> ingredient.getItemStack().map(FluidPipeMenu::fluidIn).orElse(FluidStack.EMPTY));
                if (fluid.isEmpty() || !screen.getMenu().hasCircuit()) {
                    return List.of();
                }
                List<Target<I>> targets = new ArrayList<>();
                for (int i = 0; i < screen.getMenu().filterSlots(); i++) {
                    int index = i;
                    Rect2i area = new Rect2i(screen.filterScreenX(i), screen.filterScreenY(i), 16, 16);
                    targets.add(new Target<>() {
                        @Override
                        public Rect2i getArea() {
                            return area;
                        }

                        @Override
                        public void accept(I dropped) {
                            PacketDistributor.sendToServer(new SetGhostFluidPayload(index, fluid));
                        }
                    });
                }
                return targets;
            }

            @Override
            public void onComplete() {}
        });

        registration.addGhostIngredientHandler(OreMinerScreen.class, new IGhostIngredientHandler<>() {
            @Override
            public <I> List<Target<I>> getTargetsTyped(OreMinerScreen screen, ITypedIngredient<I> ingredient, boolean doStart) {
                if (ingredient.getItemStack().isEmpty() || !screen.getMenu().hasCircuit()) {
                    return List.of();
                }
                List<Target<I>> targets = new ArrayList<>();
                for (int i = 0; i < OreMinerBlockEntity.FILTER_SLOTS; i++) {
                    int slot = OreMinerMenu.FILTER_START + i;
                    Rect2i area = new Rect2i(screen.filterScreenX(i), screen.filterScreenY(i), 16, 16);
                    targets.add(new Target<>() {
                        @Override
                        public Rect2i getArea() {
                            return area;
                        }

                        @Override
                        public void accept(I dropped) {
                            ingredient.getItemStack().ifPresent(stack ->
                                    PacketDistributor.sendToServer(new SetGhostItemPayload(slot, stack.copyWithCount(1))));
                        }
                    });
                }
                return targets;
            }

            @Override
            public void onComplete() {}
        });

        registration.addRecipeClickArea(CoalGranulatorScreen.class, ARROW_X, ARROW_Y, ARROW_W, ARROW_H, GRANULATING.get());
        registration.addRecipeClickArea(CoalSmelterScreen.class, ARROW_X, ARROW_Y, ARROW_W, ARROW_H, RecipeTypes.SMELTING);
        registration.addRecipeClickArea(CoalGranulatorScreen.class, 56, 36, 14, 14, RecipeTypes.FUELING);
        registration.addRecipeClickArea(CoalSmelterScreen.class, 56, 36, 14, 14, RecipeTypes.FUELING);
        registration.addRecipeClickArea(ElectricGeneratorScreen.class, 81, 34, 14, 14, RecipeTypes.FUELING);

        registration.addGuiContainerHandler(ItemPipeScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(ItemPipeScreen screen) {
                return screen.extraAreas();
            }
        });
        registration.addGuiContainerHandler(FluidPipeScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(FluidPipeScreen screen) {
                return screen.extraAreas();
            }
        });

        // The redstone / side config tabs stick out of the GUI's right edge.
        registration.addGenericGuiContainerHandler(MachineScreen.class, new IGuiContainerHandler<MachineScreen<?>>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(MachineScreen<?> screen) {
                return screen.getExtraAreas();
            }
        });

        // The FE machines (both granulators, both smelters, the washer) share one screen class, so pick the category from the menu type.
        registration.addGuiContainerHandler(ElectricMachineScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<IGuiClickableArea> getGuiClickableAreas(ElectricMachineScreen screen, double mouseX, double mouseY) {
                var menuType = screen.getMenu().getType();
                RecipeType<?> type;
                if (menuType == ModMenus.ELECTRIC_GRANULATOR.get() || menuType == ModMenus.PLASMA_GRANULATOR.get()
                        || menuType == ModMenus.ANTIMATTER_GRANULATOR.get()) {
                    type = GRANULATING.get();
                } else if (menuType == ModMenus.SINGULARITY_PROCESSOR.get()) {
                    type = SINGULARITY.get();
                } else if (menuType == ModMenus.FROTH_FLOTATION_CELL.get()) {
                    type = FLOTATION.get();
                } else if (menuType == ModMenus.ORE_WASHER.get() || menuType == ModMenus.ANTIMATTER_WASHER.get()) {
                    type = WASHING.get();
                } else if (menuType == ModMenus.PELLET_PRESS.get()) {
                    type = PRESSING.get();
                } else if (menuType == ModMenus.ORE_PURIFIER.get() || menuType == ModMenus.ANTIMATTER_PURIFIER.get()) {
                    type = PURIFYING.get();
                } else {
                    type = RecipeTypes.SMELTING;
                }
                return List.of(IGuiClickableArea.createBasic(ARROW_X, ARROW_Y, ARROW_W, ARROW_H, type));
            }
        });

        // Factories: each lane's progress bar shows the recipes of the factory's machine.
        registration.addGuiContainerHandler(FactoryScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<IGuiClickableArea> getGuiClickableAreas(FactoryScreen screen, double mouseX, double mouseY) {
                String block = screen.getMenu().layout().block();
                RecipeType<?> type = block.contains("smelting") ? RecipeTypes.SMELTING
                        : block.contains("granulating") ? GRANULATING.get()
                        : block.contains("washing") ? WASHING.get()
                        : PURIFYING.get();
                return screen.laneBars().stream()
                        .map(bar -> IGuiClickableArea.createBasic(bar.getX(), bar.getY(), bar.getWidth(), bar.getHeight(), type))
                        .toList();
            }
        });

        // The Assembler's screen (the only one with a plasma gauge).
        registration.addGuiContainerHandler(PlasmaMachineScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<IGuiClickableArea> getGuiClickableAreas(PlasmaMachineScreen screen, double mouseX, double mouseY) {
                return List.of(IGuiClickableArea.createBasic(ARROW_X, ARROW_Y, ARROW_W, ARROW_H, ASSEMBLING.get()));
            }
        });
    }
}
