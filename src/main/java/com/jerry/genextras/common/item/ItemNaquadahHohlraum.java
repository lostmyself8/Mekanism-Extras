package com.jerry.genextras.common.item;

import com.jerry.mekextras.common.registries.ExtraChemicals;

import com.jerry.genextras.common.registries.GenExtraDataComponents;

import mekanism.api.chemical.Chemical;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.item.interfaces.IChemicalItem;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemNaquadahHohlraum extends Item implements IChemicalItem {

    public ItemNaquadahHohlraum(Properties properties) {
        super(properties.stacksTo(1).component(GenExtraDataComponents.NAQUADAH_REACTION_STARTER, Unit.INSTANCE));
    }

    @Override
    public ResourceKey<Chemical> getChemicalType() {
        return ExtraChemicals.NAQUADAH_URANIUM_FUEL;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return ContainerType.CHEMICAL.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return ContainerType.CHEMICAL.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return ContainerType.CHEMICAL.getRGBDurabilityForDisplay(stack);
    }
}
