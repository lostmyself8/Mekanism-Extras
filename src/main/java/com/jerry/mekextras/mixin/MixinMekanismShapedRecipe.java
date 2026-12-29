package com.jerry.mekextras.mixin;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.integration.mekaf.recipe.FactoryChemicalUpgrade;

import mekanism.common.recipe.WrappedShapedRecipe;
import mekanism.common.recipe.upgrade.MekanismShapedRecipe;
import mekanism.common.recipe.upgrade.RecipeUpgradeData;
import mekanism.common.recipe.upgrade.RecipeUpgradeType;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Select the factory's indexed tank transfer before Mekanism constructs the source item's tank handlers.
 */
@Mixin(value = MekanismShapedRecipe.class, remap = false)
public abstract class MixinMekanismShapedRecipe extends WrappedShapedRecipe {

    protected MixinMekanismShapedRecipe(ShapedRecipe internal) {
        super(internal);
    }

    @WrapOperation(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
                   at = @At(value = "INVOKE", target = "Lmekanism/common/recipe/upgrade/RecipeUpgradeData;getUpgradeData(Lmekanism/common/recipe/upgrade/RecipeUpgradeType;Lnet/minecraft/world/item/ItemStack;)Lmekanism/common/recipe/upgrade/RecipeUpgradeData;"))
    private @Nullable RecipeUpgradeData<?> mekextras$factoryTanks(RecipeUpgradeType type, ItemStack stack, Operation<RecipeUpgradeData<?>> original,
                                                                  CraftingInput inv, HolderLookup.Provider provider) {
        if (type == RecipeUpgradeType.CHEMICAL && MekanismExtras.hooks.mekmm.isLoaded()) {
            RecipeUpgradeData<?> transfer = FactoryChemicalUpgrade.forRecipe(inv, stack, getResultItem(provider));
            if (transfer != null) {
                return transfer;
            }
        }
        return original.call(type, stack);
    }
}
