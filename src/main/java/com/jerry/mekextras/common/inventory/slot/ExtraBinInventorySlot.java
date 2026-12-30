package com.jerry.mekextras.common.inventory.slot;

import com.jerry.mekextras.common.attachments.containers.item.ExtraComponentBackedBinInventorySlot;
import com.jerry.mekextras.common.item.block.ItemBlockExtraBin;
import com.jerry.mekextras.common.tier.ExtraBinTier;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.SerializationConstants;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.resource.IResourceContainer;
import mekanism.api.resource.ResourceContainerWrapper;
import mekanism.common.inventory.slot.BasicInventorySlot;
import mekanism.common.item.block.ItemBlockBin;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Predicate;

public class ExtraBinInventorySlot extends BasicInventorySlot {

    public static final Predicate<ItemResource> validator = itemType -> !(itemType.getItem() instanceof ItemBlockBin) && !(itemType.getItem() instanceof ItemBlockExtraBin);

    public static ExtraBinInventorySlot create(@Nullable IContentsListener listener, ExtraBinTier tier) {
        Objects.requireNonNull(tier, "Bin tier cannot be null");
        return new ExtraBinInventorySlot(listener, tier);
    }

    private final LockTypeJournal lockTypeJournal = new LockTypeJournal();

    private ExtraBinInventorySlot(@Nullable IContentsListener listener, ExtraBinTier tier) {
        super(tier.getCapacity(), ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), validator, null, null, listener, 0, 0, null);
        obeyStackLimit = false;
    }

    @Override
    @Range(from = 0, to = Integer.MAX_VALUE)
    public int insert(ItemResource resource, @Range(from = 0, to = Integer.MAX_VALUE) int amount, TransactionContext transaction, AutomationType automationType) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0) {
            // "Fail quick" if there is nothing to add
            return 0;
        }
        if (isEmpty()) {
            if (isLocked() && !lockTypeJournal.lockType.equals(resource)) {
                // When locked, we need to make sure the correct item type is being inserted
                return 0;
            }
        }
        return super.insert(resource, amount, transaction, automationType);
    }

    /// Modifies the lock state of the slot.
    ///
    /// @param lock if the slot should be locked
    ///
    /// @return if the lock state was modified
    public boolean setLocked(boolean lock) {
        // Don't lock if:
        // - We already have the same state as the one we're supposed to switch to
        // - We were asked to lock, but we're empty
        if (isLocked() == lock || (lock && isEmpty())) {
            return false;
        }
        setLockType(lock ? resource() : ItemResource.EMPTY, null);
        return true;
    }

    /// For use by tier installers and parsing placement data, do not use this in place of [#setLocked(boolean)]
    public void setLockType(ItemResource lockType, @Nullable TransactionContext transaction) {
        lockTypeJournal.setLockType(lockType, transaction);
    }

    public boolean isLocked() {
        return !lockTypeJournal.lockType.isEmpty();
    }

    public ItemResource getBinItemType() {
        return isLocked() ? lockTypeJournal.lockType : resource();
    }

    public ItemResource getLockType() {
        return lockTypeJournal.lockType;
    }

    @Override
    public void copyContents(IResourceContainer<ItemResource> other, @Nullable TransactionContext transaction) {
        if (other instanceof ResourceContainerWrapper<ItemResource, ?> wrapper) {
            other = wrapper.getInternal();
        }
        super.copyContents(other, transaction);
        if (other instanceof ExtraBinInventorySlot otherSlot) {
            setLockType(otherSlot.getLockType(), transaction);
        } else if (other instanceof ExtraComponentBackedBinInventorySlot otherSlot) {
            setLockType(otherSlot.getLockType(), transaction);
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        // Note: While we are able to store this extra data for saving and stuff, when converting to an item we need to
        // have
        // the tile copy the lock stack as a component
        super.serialize(output);
        if (isLocked()) {
            output.store(SerializationConstants.LOCK_TYPE, ItemResource.CODEC, lockTypeJournal.lockType);
        }
    }

    @Override
    public void deserialize(ValueInput input) {
        setLockType(input.read(SerializationConstants.LOCK_TYPE, ItemResource.CODEC).orElse(ItemResource.EMPTY), null);
        super.deserialize(input);
    }

    private static class LockTypeJournal extends SnapshotJournal<ItemResource> {

        private ItemResource lockType = ItemResource.EMPTY;

        public void setLockType(ItemResource lockType, @Nullable TransactionContext transaction) {
            if (transaction != null) {
                updateSnapshots(transaction);
            }
            this.lockType = lockType;
        }

        @Override
        protected ItemResource createSnapshot() {
            return lockType;
        }

        @Override
        protected void revertToSnapshot(ItemResource snapshot) {
            lockType = snapshot;
        }
    }
}
