package com.jerry.mekextras.client.recipe_viewer.jei;

import com.jerry.mekextras.common.registries.ExtraBlocks;
import com.jerry.mekextras.common.tier.ExtraFactoryTier;

import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.util.MekanismUtils;

import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay;

import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;

import java.util.ArrayList;
import java.util.List;

final class ExtraCatalystRegistryHelper {

    private ExtraCatalystRegistryHelper() {}

    static void register(IRecipeCatalystRegistration registry, IRecipeViewerRecipeType<?> category, FactoryType... types) {
        register(registry, MekanismJEI.genericRecipeType(category), types);
    }

    static void register(IRecipeCatalystRegistration registry, IRecipeType<?> category, FactoryType... types) {
        for (FactoryType type : types) {
            List<SlotDisplay> factories = new ArrayList<>();
            for (ExtraFactoryTier tier : ExtraFactoryTier.VALUES) {
                factories.add(new ItemSlotDisplay(ExtraBlocks.getExtraFactory(tier, type).getItemHolder()));
            }
            registry.addCraftingStation(category, MekanismUtils.compactDisplay(factories));
        }
    }
}
