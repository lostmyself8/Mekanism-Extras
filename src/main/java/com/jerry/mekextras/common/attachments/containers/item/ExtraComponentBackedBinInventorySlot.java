package com.jerry.mekextras.common.attachments.containers.item;

import com.jerry.mekextras.common.inventory.slot.ExtraBinInventorySlot;
import com.jerry.mekextras.common.registries.ExtraDataComponents;
import com.jerry.mekextras.common.tier.ExtraBinTier;

import mekanism.api.AutomationType;
import mekanism.api.SerializationConstants;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.resource.IResourceContainer;
import mekanism.api.resource.ResourceContainerWrapper;
import mekanism.common.component.LockData;
import mekanism.common.component.containers.item.ComponentBackedInventorySlot;
import mekanism.common.component.containers.resource.AttachedResources;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.util.ItemAccessUtils;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class ExtraComponentBackedBinInventorySlot extends ComponentBackedInventorySlot {

    public static ExtraComponentBackedBinInventorySlot create(ItemAccess attachedAccess, int tankIndex) {
        ExtraBinTier tier = attachedAccess.getResource().get(ExtraDataComponents.BIN_TIER);
        Objects.requireNonNull(tier, "Attached to should always have a bin tier defined");
        return new ExtraComponentBackedBinInventorySlot(attachedAccess, tankIndex, tier);
    }

    private ExtraComponentBackedBinInventorySlot(ItemAccess attachedAccess, int slotIndex, ExtraBinTier tier) {
        super(attachedAccess, slotIndex, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), ExtraBinInventorySlot.validator, false, tier::getCapacity);
    }

    @Override
    @Range(from = 0, to = Integer.MAX_VALUE)
    protected int insert(AttachedResources<ItemResource> attached, ItemResource currentType, @Range(from = 0, to = Long.MAX_VALUE) long currentAmount, long capacity,
                         ItemResource resource, @Range(from = 0, to = Integer.MAX_VALUE) int amount, TransactionContext transaction, AutomationType automationType) {
        if (currentType.isEmpty()) {
            ItemResource lockType = getLockType();
            if (!lockType.isEmpty() && !resource.equals(lockType)) {
                // When locked, we need to make sure the correct item type is being inserted
                return 0;
            }
        }
        return super.insert(attached, currentType, currentAmount, capacity, resource, amount, transaction, automationType);
    }

    private boolean setLockType(ItemResource lockType, @Nullable TransactionContext transaction) {
        // Note: The attached access should handle snapshotting the backing stack
        // If anything changed in the item access, that means it was able to perform the transfer, so return that things
        // changed from the call to setContents
        ItemResource resource = attachedAccess.getResource();
        if (resource.isEmpty()) {
            // If the backing item has become empty, just exit and return that we couldn't set the contents
            return false;
        }
        if (lockType.isEmpty()) {
            return ItemAccessUtils.exchange(attachedAccess, resource.without(MekanismDataComponents.LOCK), transaction);
        }
        return ItemAccessUtils.exchange(attachedAccess, resource.with(MekanismDataComponents.LOCK, LockData.create(lockType)), transaction);
    }

    public ItemResource getLockType() {
        return attachedAccess.getResource().getOrDefault(MekanismDataComponents.LOCK, LockData.EMPTY).lock();
    }

    @Override
    public void copyContents(IResourceContainer<ItemResource> other, @Nullable TransactionContext transaction) {
        if (other instanceof ResourceContainerWrapper<ItemResource, ?> wrapper) {
            other = wrapper.getInternal();
        }
        super.copyContents(other, transaction);
        if (other instanceof ExtraComponentBackedBinInventorySlot otherSlot) {
            setLockType(otherSlot.getLockType(), transaction);
        } else if (other instanceof ExtraBinInventorySlot otherSlot) {
            setLockType(otherSlot.getLockType(), transaction);
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        super.serialize(output);
        ItemResource lockType = getLockType();
        if (!lockType.isEmpty()) {
            output.store(SerializationConstants.LOCK_TYPE, ItemResource.CODEC, lockType);
        }
    }

    @Override
    public void deserialize(ValueInput input) {
        setLockType(input.read(SerializationConstants.LOCK_TYPE, ItemResource.CODEC).orElse(ItemResource.EMPTY), null);
        super.deserialize(input);
    }
}
