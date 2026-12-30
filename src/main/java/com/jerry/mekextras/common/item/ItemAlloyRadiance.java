package com.jerry.mekextras.common.item;

import com.jerry.mekextras.common.registries.ExtraBlocks;
import com.jerry.mekextras.common.tile.transmitter.TileEntityExtraTransmitter;
import com.jerry.mekextras.common.util.ExtraTransmitterUpgrade;
import com.jerry.mekextras.common.util.IExtraUpgradeableTransmitter;

import mekanism.api.IAlloyInteraction;
import mekanism.api.tier.BaseTier;
import mekanism.common.advancements.MekanismCriteriaTriggers;
import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.config.MekanismConfig;
import mekanism.common.content.network.transmitter.IUpgradeableTransmitter;
import mekanism.common.content.network.transmitter.Transmitter;
import mekanism.common.lib.transmitter.DynamicBufferedNetwork;
import mekanism.common.lib.transmitter.DynamicNetwork;
import mekanism.common.tile.transmitter.*;
import mekanism.common.util.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ItemAlloyRadiance extends Item {

    public ItemAlloyRadiance(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && MekanismConfig.general.transmitterAlloyUpgrade.get()) {
            Level world = context.getLevel();
            BlockPos pos = context.getClickedPos();
            IAlloyInteraction alloyInteraction = WorldUtils.getCapability(world, Capabilities.ALLOY_INTERACTION, pos, context.getClickedFace());

            if (alloyInteraction != null && world.getBlockEntity(pos) instanceof TileEntityTransmitter tile && !(tile instanceof TileEntityExtraTransmitter)) {
                if (!world.isClientSide()) {
                    onExtraAlloyInteraction(player, context.getItemInHand(), world, pos, tile);
                }
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return InteractionResult.PASS;
    }

    public void onExtraAlloyInteraction(Player player, ItemStack stack, Level level, BlockPos worldPosition, TileEntityTransmitter tileEntityTransmitter) {
        if (tileEntityTransmitter.getTransmitter().hasTransmitterNetwork()) {
            DynamicNetwork<?, ?, ?> transmitterNetwork = tileEntityTransmitter.getTransmitter().getTransmitterNetworkNN();
            List<Transmitter<?, ?, ?>> list = new ArrayList<>(transmitterNetwork.getTransmitters());
            list.sort(Comparator.comparingDouble(transmitter -> transmitter.getBlockPos().distSqr(worldPosition)));
            boolean sharesSet = false;
            int upgraded = 0;
            for (Transmitter<?, ?, ?> transmitter : list) {
                if (transmitter instanceof IUpgradeableTransmitter<?> upgradeableTransmitter && !(transmitter instanceof IExtraUpgradeableTransmitter<?>) && upgradeableTransmitter.getTier().getBaseTier() == BaseTier.ULTIMATE) {
                    TileEntityTransmitter transmitterTile = transmitter.getTransmitterTile();
                    BlockState state = transmitterTile.getBlockState();
                    Holder<Block> target = getUpgradeTarget(transmitterTile);
                    if (target == null) {
                        continue;
                    }
                    BlockState upgradeState = BlockStateHelper.copyStateData(state, target);
                    if (state == upgradeState) {
                        // Skip if it would not actually upgrade anything
                        continue;
                    }
                    if (!sharesSet) {
                        if (transmitterNetwork instanceof DynamicBufferedNetwork<?, ?, ?, ?> network) {
                            ExtraTransmitterUpgrade.saveShares(network, transmitter.getBlockPos(), level);
                        }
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

    private static @Nullable Holder<Block> getUpgradeTarget(TileEntityTransmitter transmitterTile) {
        return switch (transmitterTile) {
            case TileEntityPressurizedTube ignored -> ExtraBlocks.ABSOLUTE_PRESSURIZED_TUBE;
            case TileEntityUniversalCable ignored -> ExtraBlocks.ABSOLUTE_UNIVERSAL_CABLE;
            case TileEntityMechanicalPipe ignored -> ExtraBlocks.ABSOLUTE_MECHANICAL_PIPE;
            case TileEntityThermodynamicConductor ignored -> ExtraBlocks.ABSOLUTE_THERMODYNAMIC_CONDUCTOR;
            case TileEntityLogisticalTransporter ignored -> ExtraBlocks.ABSOLUTE_LOGISTICAL_TRANSPORTER;
            default -> null;
        };
    }
}
