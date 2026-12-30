package com.jerry.mekextras.common.item.block;

import com.jerry.mekextras.common.block.attribute.ExtraAttribute;
import com.jerry.mekextras.common.block.basic.BlockExtraBin;
import com.jerry.mekextras.common.registries.ExtraDataComponents;
import com.jerry.mekextras.common.tier.ExtraBinTier;

import mekanism.common.component.LockData;
import mekanism.common.item.interfaces.IDroppableContents.IDroppableAttachmentContents;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.util.InventoryUtils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class ItemBlockExtraBin extends BlockItem implements IDroppableAttachmentContents {

    public ItemBlockExtraBin(BlockExtraBin block, Properties properties) {
        super(block, properties
                .component(ExtraDataComponents.BIN_TIER, ExtraAttribute.getAdvancedTierNN(block, ExtraBinTier.class))
                .component(MekanismDataComponents.LOCK, LockData.EMPTY)
                // The bin appender shows the item and count in place of the generic inventory indicator.
                .component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(MekanismDataComponents.ATTACHED_ITEMS.get(), true)));
    }

    @Override
    public void onDestroyed(ItemEntity item, DamageSource damageSource) {
        InventoryUtils.dropItemContents(item, damageSource);
    }

    @Override
    public boolean canContentsDrop(ItemResource itemType) {
        return true;
    }
}
