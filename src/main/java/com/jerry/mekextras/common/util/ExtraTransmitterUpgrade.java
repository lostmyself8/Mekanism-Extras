package com.jerry.mekextras.common.util;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.content.network.transmitter.ExtraLogisticalTransporter;
import com.jerry.mekextras.common.content.network.transmitter.ExtraMechanicalPipe;
import com.jerry.mekextras.common.content.network.transmitter.ExtraPressurizedTube;
import com.jerry.mekextras.common.content.network.transmitter.ExtraThermodynamicConductor;
import com.jerry.mekextras.common.content.network.transmitter.ExtraUniversalCable;

import mekanism.common.content.network.transmitter.BufferedTransmitter;
import mekanism.common.content.network.transmitter.IUpgradeableTransmitter;
import mekanism.common.content.network.transmitter.LogisticalTransporter;
import mekanism.common.content.network.transmitter.MechanicalPipe;
import mekanism.common.content.network.transmitter.PressurizedTube;
import mekanism.common.content.network.transmitter.ThermodynamicConductor;
import mekanism.common.content.network.transmitter.Transmitter;
import mekanism.common.content.network.transmitter.UniversalCable;
import mekanism.common.lib.transaction.TransactionHelper;
import mekanism.common.lib.transmitter.DynamicBufferedNetwork;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.upgrade.transmitter.TransmitterUpgradeData;
import mekanism.common.util.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Function;

/// Shared transfer for Mekanism's ultimate transmitters and higher Extras tiers.
public final class ExtraTransmitterUpgrade {

    private ExtraTransmitterUpgrade() {}

    public static <A, N extends DynamicBufferedNetwork<A, N, B, T>, B, T extends BufferedTransmitter<A, N, B, T>> void saveShares(
                                                                                                                                  DynamicBufferedNetwork<A, N, B, T> network, BlockPos trigger, Level level) {
        try (Transaction transaction = TransactionHelper.openTransactionSafe()) {
            network.validateSaveShares(Objects.requireNonNull(network.getTransmitter(trigger)), level, transaction);
            transaction.commit();
        }
    }

    // Preserve each transporter's payload type, including the distinct fluid and chemical resources.
    public static boolean upgrade(Transmitter<?, ?, ?> transmitter, BlockState upgradeState, Level level) {
        BlockPos pos = transmitter.getBlockPos();
        return switch (transmitter) {
            case UniversalCable cable -> transfer(cable, t -> t instanceof ExtraUniversalCable target ? target : null, pos, upgradeState, level);
            case MechanicalPipe pipe -> transfer(pipe, t -> t instanceof ExtraMechanicalPipe target ? target : null, pos, upgradeState, level);
            case PressurizedTube tube -> transfer(tube, t -> t instanceof ExtraPressurizedTube target ? target : null, pos, upgradeState, level);
            case ThermodynamicConductor conductor -> transfer(conductor, t -> t instanceof ExtraThermodynamicConductor target ? target : null, pos, upgradeState, level);
            case LogisticalTransporter transporter -> transfer(transporter, t -> t instanceof ExtraLogisticalTransporter target ? target : null, pos, upgradeState, level);
            default -> throw new IllegalArgumentException("Unsupported transmitter at " + pos + ": " + transmitter);
        };
    }

    private static <DATA extends TransmitterUpgradeData, SOURCE extends Transmitter<?, ?, ?> & IUpgradeableTransmitter<DATA>> boolean transfer(
                                                                                                                                               SOURCE source, Function<Transmitter<?, ?, ?>, @Nullable IExtraUpgradeableTransmitter<DATA>> targetType, BlockPos pos, BlockState upgradeState, Level level) {
        DATA data = source.getUpgradeData();
        if (data == null) {
            MekanismExtras.LOGGER.warn("No upgrade data supplied by transmitter at {} in {}", pos, level);
            return false;
        }
        source.startUpgrading();
        if (!level.setBlockAndUpdate(pos, upgradeState)) {
            MekanismExtras.LOGGER.error("Failed to place upgraded transmitter at {} in {}", pos, level);
            return false;
        }
        TileEntityTransmitter tile = WorldUtils.getTileEntity(TileEntityTransmitter.class, level, pos);
        IExtraUpgradeableTransmitter<DATA> target = tile == null ? null : targetType.apply(tile.getTransmitter());
        if (target == null) {
            MekanismExtras.LOGGER.error("Unexpected upgraded transmitter for {} at {} in {}", upgradeState, pos, level);
            return false;
        }
        try (Transaction transaction = TransactionHelper.openTransactionSafe()) {
            target.parseUpgradeData(data, transaction);
            transaction.commit();
        }
        return true;
    }
}
