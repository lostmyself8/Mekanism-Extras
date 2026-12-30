package com.jerry.mekextras.api;

import com.jerry.mekextras.api.tier.ExtraAlloyTier;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/// Exposes Extras alloy upgrades separately from Mekanism's alloy interactions on mixed networks.
public interface IExtraAlloyInteraction {

    /// Called on the server when a player uses an Extras alloy on this block.
    ///
    /// @param player the player using the alloy
    /// @param stack  the held stack to consume from after a successful upgrade
    /// @param tier   the alloy that determines the target tier
    void onExtraAlloyInteraction(Player player, ItemStack stack, ExtraAlloyTier tier);
}
