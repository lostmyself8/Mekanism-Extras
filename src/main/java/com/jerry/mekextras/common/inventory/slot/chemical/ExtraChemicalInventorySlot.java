package com.jerry.mekextras.common.inventory.slot.chemical;

import com.jerry.mekextras.common.tier.ExtraFactoryTier;

import mekanism.api.IContentsListener;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.inventory.slot.ChemicalInventorySlot;

import net.minecraft.world.inventory.Slot.Section;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.item.ItemResource;

import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public class ExtraChemicalInventorySlot extends ChemicalInventorySlot {

    private final ExtraFactoryTier tier;

    public static ExtraChemicalInventorySlot fillOrConvert(ExtraFactoryTier tier, IChemicalTank tank, Supplier<@Nullable Level> levelSupplier,
                                                           @Nullable IContentsListener listener, int x, int y) {
        return new ExtraChemicalInventorySlot(tier, tank, levelSupplier, listener, x, y);
    }

    private ExtraChemicalInventorySlot(ExtraFactoryTier tier, IChemicalTank tank, Supplier<@Nullable Level> levelSupplier, @Nullable IContentsListener listener,
                                       int x, int y) {
        super(tank, levelSupplier, (itemType, automation) -> !automation.isExternal() || !canFillOrConvert(tank, levelSupplier, itemType),
                (itemType, automation) -> automation.isInternal() || canFillOrConvert(tank, levelSupplier, itemType), null, null, listener, x, y, Section.SECOND_INPUT);
        this.tier = tier;
    }

    @Override
    public long capacityAsLong(ItemResource resource) {
        long capacity = super.capacityAsLong(resource);
        if (!resource.isEmpty() && Capabilities.CHEMICAL.getQueryOnlyCapability(resource) != null) {
            return capacity;
        }
        return capacity * tier.processes * (8L << tier.ordinal());
    }
}
