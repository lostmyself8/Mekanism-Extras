package com.jerry.mekextras.common.integration.lookingat.wthit;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.integration.lookingat.MatrixEnergyData;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import io.netty.buffer.ByteBuf;
import mcp.mobius.waila.api.IData;

/**
 * Sends both words of each matrix total alongside Mekanism's long-only energy element.
 */
record MatrixWTHITData(MatrixEnergyData energy) implements IData {

    private static final Identifier ID = MekanismExtras.rl("matrix_energy");
    static final Type<MatrixWTHITData> TYPE = () -> ID;
    static final StreamCodec<ByteBuf, MatrixWTHITData> STREAM_CODEC = MatrixEnergyData.STREAM_CODEC.map(MatrixWTHITData::new, MatrixWTHITData::energy);

    @Override
    public Type<MatrixWTHITData> type() {
        return TYPE;
    }
}
