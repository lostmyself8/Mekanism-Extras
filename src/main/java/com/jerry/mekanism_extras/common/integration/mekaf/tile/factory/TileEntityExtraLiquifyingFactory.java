package com.jerry.mekanism_extras.common.integration.mekaf.tile.factory;

import com.jerry.mekanism_extras.common.integration.mekaf.tile.factory.base.TileEntityExtraItemToFluidFactory;

import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.api.math.MathUtils;
import mekanism.api.providers.IBlockProvider;
import mekanism.api.recipes.ItemStackToFluidRecipe;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.recipes.cache.OneInputCachedRecipe;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.recipe.impl.NutritionalLiquifierIRecipe;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.util.MekanismUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import com.jerry.mekaf.common.upgrade.ItemToFluidUpgradeData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

public class TileEntityExtraLiquifyingFactory extends TileEntityExtraItemToFluidFactory<ItemStackToFluidRecipe> {

    private static final List<RecipeError> TRACKED_ERROR_TYPES = List.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_INPUT,
            RecipeError.NOT_ENOUGH_OUTPUT_SPACE,
            RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT);
    private static final Set<RecipeError> GLOBAL_ERROR_TYPES = Set.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_OUTPUT_SPACE);

    public TileEntityExtraLiquifyingFactory(IBlockProvider blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state, TRACKED_ERROR_TYPES, GLOBAL_ERROR_TYPES);
        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.FLUID);
    }

    @Override
    protected boolean isCachedRecipeValid(@Nullable CachedRecipe<ItemStackToFluidRecipe> cached, @NotNull ItemStack stack) {
        return cached != null && isValidInputItem(stack) && cached.getRecipe().getInput().testType(stack);
    }

    @Override
    @Nullable
    protected ItemStackToFluidRecipe findRecipe(int process, @NotNull ItemStack fallbackInput, @NotNull IExtendedFluidTank outputTank) {
        ItemStackToFluidRecipe recipe = getRecipe(fallbackInput);
        return recipe != null && (outputTank.isEmpty() || outputTank.isFluidEqual(recipe.getOutput(fallbackInput))) ? recipe : null;
    }

    @Override
    public boolean isValidInputItem(@NotNull ItemStack stack) {
        return getValidFood(stack) != null;
    }

    @Nullable
    private static FoodProperties getValidFood(@NotNull ItemStack stack) {
        if (stack.isEmpty() || !stack.getItem().isEdible()) {
            return null;
        }
        FoodProperties food = stack.getFoodProperties(null);
        return food != null && food.getNutrition() > 0 ? food : null;
    }

    protected int getNeededInput(ItemStackToFluidRecipe recipe, ItemStack inputStack) {
        return MathUtils.clampToInt(recipe.getInput().getNeededAmount(inputStack));
    }

    @NotNull
    public IMekanismRecipeTypeProvider<ItemStackToFluidRecipe, ?> getRecipeType() {
        return null;
    }

    @Nullable
    public ItemStackToFluidRecipe getRecipe(int cacheIndex) {
        return getRecipe(itemInputHandlers[cacheIndex].getInput());
    }

    @Nullable
    private ItemStackToFluidRecipe getRecipe(@NotNull ItemStack stack) {
        FoodProperties food = getValidFood(stack);
        if (food == null) {
            return null;
        }
        return new NutritionalLiquifierIRecipe(stack.getItem(), IngredientCreatorAccess.item().from(stack, 1),
                MekanismFluids.NUTRITIONAL_PASTE.getFluidStack(food.getNutrition() * 50));
    }

    @NotNull
    public CachedRecipe<ItemStackToFluidRecipe> createNewCachedRecipe(@NotNull ItemStackToFluidRecipe recipe, int cacheIndex) {
        return OneInputCachedRecipe.itemToFluid(recipe, recheckAllRecipeErrors[cacheIndex], itemInputHandlers[cacheIndex], fluidOutputHandlers[cacheIndex])
                .setErrorsChanged(errors -> errorTracker.onErrorsChanged(errors, cacheIndex))
                .setCanHolderFunction(() -> MekanismUtils.canFunction(this))
                .setActive(active -> setActiveState(active, cacheIndex))
                .setEnergyRequirements(energyContainer::getEnergyPerTick, energyContainer)
                .setRequiredTicks(this::getTicksRequired)
                .setOnFinish(this::markForSave)
                .setOperatingTicksChanged(operatingTicks -> progress[cacheIndex] = operatingTicks)
                .setBaselineMaxOperations(this::getBaselineMaxOperations);
    }

    @Nullable
    public ItemToFluidUpgradeData getUpgradeData() {
        return new ItemToFluidUpgradeData(redstone, getControlType(), getEnergyContainer(), progress, energySlot, inputItemSlots, outputFluidTanks, isSorting(), getComponents());
    }
}
