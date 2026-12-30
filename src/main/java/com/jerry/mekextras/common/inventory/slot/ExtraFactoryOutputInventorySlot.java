package com.jerry.mekextras.common.inventory.slot;

import com.jerry.mekextras.common.tier.ExtraFactoryTier;

import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.resource.LargeResourceStack;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.container.slot.InventoryContainerResultSlot;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import mekanism.common.inventory.slot.BasicInventorySlot;
import mekanism.common.recipe.lookup.monitor.RecipeCacheLookupMonitor;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot.Section;
import net.neoforged.neoforge.transfer.item.ItemResource;

import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class ExtraFactoryOutputInventorySlot extends BasicInventorySlot {

    private final ExtraFactoryTier tier;

    public static ExtraFactoryOutputInventorySlot at(ExtraFactoryTier tier, @Nullable IContentsListener listener, int x, int y, @Nullable Section section) {
        return new ExtraFactoryOutputInventorySlot(tier, listener, x, y, section);
    }

    @Nullable
    private Consumer<ServerPlayer> onTakeCheck;
    @Nullable
    private Runnable onDecrease;

    private ExtraFactoryOutputInventorySlot(ExtraFactoryTier tier, @Nullable IContentsListener listener,
                                            int x, int y, @Nullable Section section) {
        super(ConstantPredicates.alwaysTrueBi(), ConstantPredicates.internalOnly(), ConstantPredicates.alwaysTrue(), null, null, listener, x, y, section);
        this.tier = tier;
        setSlotType(ContainerSlotType.OUTPUT);
    }

    public ExtraFactoryOutputInventorySlot setOnTakeCheck(RecipeCacheLookupMonitor<?> lookupMonitor) {
        return setOnTakeCheck(lookupMonitor::awardUsedRecipesAndPopExperience, lookupMonitor::outputDecreased);
    }

    public ExtraFactoryOutputInventorySlot setOnTakeCheck(Consumer<ServerPlayer> onTakeCheck, Runnable onDecrease) {
        this.onTakeCheck = onTakeCheck;
        this.onDecrease = onDecrease;
        return this;
    }

    @Nullable
    @Override
    public InventoryContainerSlot createContainerSlot(Player player) {
        if (isRecipeCraftingSlot()) {
            return new InventoryContainerResultSlot(this, getGuiX(), getGuiY(), getSlotType(), getSlotOverlay(), getWarningAdder(), player, onTakeCheck);
        }
        assert onTakeCheck == null;
        return super.createContainerSlot(player);
    }

    @Override
    protected void onContentsChanged(LargeResourceStack<ItemResource> originalState) {
        super.onContentsChanged(originalState);
        if (!originalState.isEmpty() && onDecrease != null) {
            ItemResource newType = resource();
            if (!originalState.matches(newType) || amountAsLong() < originalState.amount()) {
                // Amount went down
                onDecrease.run();
            }
        }
    }

    @Override
    public long capacityAsLong(ItemResource resource) {
        return super.capacityAsLong(resource) * (8L << tier.ordinal());
    }
}
