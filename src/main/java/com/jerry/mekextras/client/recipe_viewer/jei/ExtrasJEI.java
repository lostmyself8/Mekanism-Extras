package com.jerry.mekextras.client.recipe_viewer.jei;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.ExtrasLang;
import com.jerry.mekextras.common.registries.ExtraBlocks;
import com.jerry.mekextras.common.registries.ExtraFluids;

import com.jerry.genextras.common.GenExtraLang;
import com.jerry.genextras.common.registries.GenExtraFluids;

import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mekanism.client.recipe_viewer.type.RecipeViewerRecipeType;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.display.SlotDisplay.Composite;
import net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay;
import net.neoforged.neoforge.fluids.FluidInstance;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import java.util.List;

@JeiPlugin
public class ExtrasJEI implements IModPlugin {

    @Override
    public Identifier getPluginUid() {
        return MekanismExtras.rl("jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(ExtraFluids.RICH_NAQUADAH_FUEL.asStack(FluidInstance.BUCKET_VOLUME), NeoForgeTypes.FLUID_STACK,
                ExtrasLang.RECIPE_VIEWER_INFO_RICH_NAQUADAH_FUEL.translate());
        registration.addIngredientInfo(ExtraFluids.RICH_URANIUM_FUEL.asStack(FluidInstance.BUCKET_VOLUME), NeoForgeTypes.FLUID_STACK,
                ExtrasLang.RECIPE_VIEWER_INFO_RICH_URANIUM_FUEL.translate());
        if (MekanismExtras.hooks.mekanismGenerators.isLoaded()) {
            registration.addIngredientInfo(GenExtraFluids.POLONIUM_CONTAINING_SOLUTION.asStack(FluidInstance.BUCKET_VOLUME), NeoForgeTypes.FLUID_STACK,
                    GenExtraLang.RECIPE_VIEWER_INFO_POLONIUM_CONTAINING_SOLUTION.translate());
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registry) {
        registry.addCraftingStation(MekanismJEI.genericRecipeType(RecipeViewerRecipeType.ENERGY_CONVERSION), new Composite(List.of(
                new ItemSlotDisplay(ExtraBlocks.ABSOLUTE_ENERGY_CUBE.getItemHolder()),
                new ItemSlotDisplay(ExtraBlocks.SUPREME_ENERGY_CUBE.getItemHolder()),
                new ItemSlotDisplay(ExtraBlocks.COSMIC_ENERGY_CUBE.getItemHolder()),
                new ItemSlotDisplay(ExtraBlocks.INFINITE_ENERGY_CUBE.getItemHolder()))));

        // More Machine catalysts depend on a 26.4.1 release.
        // if (MekanismExtras.hooks.mekmm.isLoaded()) {
        // ExtraMMCatalystRegistryHelper.register(registry, MoreMachineRecipeViewerRecipeType.RECYCLER,
        // MoreMachineRecipeViewerRecipeType.PLANTING_STATION,
        // MoreMachineRecipeViewerRecipeType.REPLICATOR, MoreMachineRecipeViewerRecipeType.STAMPING,
        // MoreMachineRecipeViewerRecipeType.LATHE,
        // MoreMachineRecipeViewerRecipeType.ROLLING_MILL, MoreMachineRecipeViewerRecipeType.PRESSING,
        // RecipeViewerRecipeType.CHEMICAL_CONVERSION);
        // ExtraAFCatalystRegistryHelper.register(registry, RecipeViewerRecipeType.OXIDIZING,
        // RecipeViewerRecipeType.DISSOLUTION, RecipeViewerRecipeType.WASHING, RecipeViewerRecipeType.CRYSTALLIZING,
        // RecipeViewerRecipeType.REACTION, RecipeViewerRecipeType.CENTRIFUGING,
        // RecipeViewerRecipeType.NUTRITIONAL_LIQUIFICATION, RecipeViewerRecipeType.PIGMENT_EXTRACTING,
        // RecipeViewerRecipeType.PAINTING, RecipeViewerRecipeType.CHEMICAL_CONVERSION);
        // }
    }
}
