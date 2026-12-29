package com.jerry.mekextras.common.integration.mekaf.recipe;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.integration.mekaf.item.block.machine.ItemBlockExtraAdvancedFactory;
import com.jerry.mekextras.common.integration.mekaf.registries.ExtraAdvancedFactoryBlocks;
import com.jerry.mekextras.common.tier.ExtraFactoryTier;
import com.jerry.mekextras.common.util.ExtraEnumUtils;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.attachments.containers.chemical.AttachedChemicals;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.recipe.upgrade.RecipeUpgradeData;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.tier.FactoryTier;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;

import com.jerry.mekaf.common.block.attribute.AttributeAdvancedFactoryType;
import com.jerry.mekaf.common.content.blocktype.AdvancedFactoryType;
import com.jerry.mekaf.common.registries.AdvancedFactoryBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Keeps factory inputs and outputs in their original process lanes when crafting the next tier.
 */
public final class FactoryChemicalUpgrade {

    private FactoryChemicalUpgrade() {}

    /**
     * Leave other recipes and multi-source merges to Mekanism, which normally combines equal chemicals.
     */
    public static @Nullable RecipeUpgradeData<?> forRecipe(CraftingInput input, ItemStack source, ItemStack result) {
        if (!(result.getItem() instanceof ItemBlockExtraAdvancedFactory factory) || result.getCount() != 1) {
            return null;
        }
        AdvancedFactoryType type = Attribute.getOrThrow(factory.getBlock().builtInRegistryHolder(), AttributeAdvancedFactoryType.class).getAdvancedFactoryType();
        if (type != AdvancedFactoryType.DISSOLVING && type != AdvancedFactoryType.WASHING && type != AdvancedFactoryType.CENTRIFUGING) {
            return null;
        }
        ExtraFactoryTier tier = factory.getAdvancedTier();
        Item previous;
        int oldProcesses;
        if (tier == ExtraFactoryTier.ABSOLUTE) {
            previous = AdvancedFactoryBlocks.getAdvancedFactory(FactoryTier.ULTIMATE, type).asItem();
            oldProcesses = FactoryTier.ULTIMATE.processes;
        } else {
            ExtraFactoryTier previousTier = ExtraEnumUtils.EXTRA_FACTORY_TIERS[tier.ordinal() - 1];
            previous = ExtraAdvancedFactoryBlocks.getExtraAdvancedFactory(previousTier, type).asItem();
            oldProcesses = previousTier.processes;
        }
        if (!source.is(previous) || !onlyChemicalSource(input, source)) {
            return null;
        }
        // Recipes that prefill the result need Mekanism's normal merge with those contents.
        for (ChemicalStack chemical : ContainerType.CHEMICAL.getOrEmpty(result).containers()) {
            if (!chemical.isEmpty()) {
                return null;
            }
        }
        // Block entities store their actual tank order here, even when the source item uses different tank filters.
        AttachedChemicals tanks = ContainerType.CHEMICAL.getOrEmpty(source);
        return tanks.isEmpty() ? null : new Transfer(type, tanks, oldProcesses, tier.processes);
    }

    private static boolean onlyChemicalSource(CraftingInput input, ItemStack source) {
        boolean found = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack ingredient = input.getItem(i);
            if (ingredient == source && !found) {
                found = true;
            } else if (!ingredient.isEmpty() && !ingredient.isComponentsPatchEmpty() && !ContainerType.CHEMICAL.getOrEmpty(ingredient).isEmpty()) {
                return false;
            }
        }
        return found;
    }

    private record Transfer(AdvancedFactoryType type, AttachedChemicals source, int oldProcesses,
                            int newProcesses)
            implements RecipeUpgradeData<Transfer> {

        @Override
        public @Nullable Transfer merge(Transfer other) {
            MekanismExtras.LOGGER.error("Cannot preserve {} factory tank positions across multiple chemical sources", type);
            return null;
        }

        @Override
        public boolean applyToStack(HolderLookup.Provider provider, ItemStack stack) {
            boolean dissolving = type == AdvancedFactoryType.DISSOLVING;
            int oldCount = dissolving ? oldProcesses + 1 : oldProcesses * 2;
            int newCount = dissolving ? newProcesses + 1 : newProcesses * 2;
            if (source.size() != oldCount || ContainerType.CHEMICAL.getContainerCount(stack) != newCount) {
                MekanismExtras.LOGGER.error("Invalid {} factory tank counts during upgrade: {} -> {}, expected {} -> {}", type,
                        source.size(), ContainerType.CHEMICAL.getContainerCount(stack), oldCount, newCount);
                return false;
            }
            List<ChemicalStack> upgraded = NonNullList.withSize(newCount, ChemicalStack.EMPTY);
            for (int i = 0; i < oldCount; i++) {
                ChemicalStack chemical = source.get(i);
                if (!chemical.isEmpty()) {
                    // Dissolving has one shared input after all outputs. Paired input/output indices stay unchanged.
                    int destination = dissolving && i == oldProcesses ? newProcesses : i;
                    IChemicalTank tank = ContainerType.CHEMICAL.createContainer(stack, destination);
                    if (!tank.isValid(chemical) || chemical.getAmount() > tank.getCapacity()) {
                        MekanismExtras.LOGGER.error("Cannot upgrade {} factory tank {} to tank {}: {} is invalid or exceeds capacity {}", type, i,
                                destination, chemical, tank.getCapacity());
                        return false;
                    }
                    upgraded.set(destination, chemical.copy());
                }
            }
            stack.set(MekanismDataComponents.ATTACHED_CHEMICALS, new AttachedChemicals(upgraded));
            return true;
        }
    }
}
