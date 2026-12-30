package com.jerry.mekextras.common.tile.transmitter;

import com.jerry.mekextras.api.IExtraAlloyInteraction;
import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.ExtraAlloyTier;
import com.jerry.mekextras.common.util.ExtraTransmitterUpgrade;
import com.jerry.mekextras.common.util.IExtraUpgradeableTransmitter;

import mekanism.common.advancements.MekanismCriteriaTriggers;
import mekanism.common.content.network.transmitter.Transmitter;
import mekanism.common.lib.transmitter.DynamicBufferedNetwork;
import mekanism.common.lib.transmitter.DynamicNetwork;
import mekanism.common.tile.transmitter.TileEntityTransmitter;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/// Shares alloy upgrades across the five transmitter types while keeping Mekanism's
/// native resource handlers, network synchronization and per-tile computer methods.
public interface TileEntityExtraTransmitter extends IExtraAlloyInteraction {

    /// Returns the underlying network member so upgrades can start at the clicked block.
    Transmitter<?, ?, ?> getTransmitter();

    /// Maps the requested tier to the matching block and preserves the current side configuration.
    BlockState upgradeResult(BlockState current, AdvancedTier tier);

    /// Upgrades up to eight nearby network members using one alloy, transferring buffered resources.
    @Override
    default void onExtraAlloyInteraction(Player player, ItemStack stack, ExtraAlloyTier tier) {
        Level level = getTransmitter().getLevel();
        BlockPos pos = getTransmitter().getBlockPos();
        if (getTransmitter().hasTransmitterNetwork()) {
            DynamicNetwork<?, ?, ?> transmitterNetwork = getTransmitter().getTransmitterNetworkNN();
            List<Transmitter<?, ?, ?>> list = new ArrayList<>(transmitterNetwork.getTransmitters());
            list.sort(Comparator.comparingDouble(transmitter -> transmitter.getBlockPos().distSqr(pos)));
            boolean sharesSet = false;
            int upgraded = 0;
            for (Transmitter<?, ?, ?> transmitter : list) {
                if (transmitter instanceof IExtraUpgradeableTransmitter<?> upgradeableTransmitter && upgradeableTransmitter.canUpgrade(tier)) {
                    TileEntityTransmitter transmitterTile = transmitter.getTransmitterTile();
                    if (!(transmitterTile instanceof TileEntityExtraTransmitter extraTransmitter)) {
                        continue;
                    }
                    BlockState state = transmitterTile.getBlockState();
                    BlockState upgradeState = extraTransmitter.upgradeResult(state, tier.getAdvanceTier());
                    if (state == upgradeState) {
                        // Skip if it would not actually upgrade anything
                        continue;
                    }
                    if (!sharesSet && transmitterNetwork instanceof DynamicBufferedNetwork<?, ?, ?, ?> bufferedNetwork) {
                        ExtraTransmitterUpgrade.saveShares(bufferedNetwork, transmitter.getBlockPos(), level);
                        sharesSet = true;
                    }
                    if (ExtraTransmitterUpgrade.upgrade(transmitter, upgradeState, level) && ++upgraded == 8) {
                        break;
                    }
                }
            }
            if (upgraded > 0) {
                // Invalidate the network so that it properly has new references to everything
                transmitterNetwork.invalidate(null);
                stack.consume(1, player);
                if (player instanceof ServerPlayer serverPlayer) {
                    MekanismCriteriaTriggers.ALLOY_UPGRADE.value().trigger(serverPlayer);
                }
            }
        }
    }
}
