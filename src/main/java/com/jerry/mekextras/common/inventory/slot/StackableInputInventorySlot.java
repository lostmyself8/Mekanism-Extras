package com.jerry.mekextras.common.inventory.slot;

import com.jerry.mekextras.common.tier.ExtraFactoryTier;

import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.inventory.slot.InputInventorySlot;

import net.minecraft.world.inventory.Slot.Section;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.item.ItemResource;

import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

public class StackableInputInventorySlot extends InputInventorySlot {

    private final ExtraFactoryTier tier;

    public static StackableInputInventorySlot at(ExtraFactoryTier tier, Predicate<ItemResource> validator, @Nullable IContentsListener listener,
                                                 int x, int y, Section section) {
        return new StackableInputInventorySlot(tier, validator, listener, x, y, section);
    }

    private StackableInputInventorySlot(ExtraFactoryTier tier, Predicate<ItemResource> validator, @Nullable IContentsListener listener, int x, int y, Section section) {
        super(Item.ABSOLUTE_MAX_STACK_SIZE, ConstantPredicates.alwaysTrueBi(), validator, null, null, listener, x, y, section);
        this.tier = tier;
    }

    @Override
    public long capacityAsLong(ItemResource resource) {
        return super.capacityAsLong(resource) * (8L << tier.ordinal());
    }
}
