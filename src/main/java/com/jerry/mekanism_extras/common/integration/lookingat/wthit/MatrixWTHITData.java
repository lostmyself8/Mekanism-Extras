package com.jerry.mekanism_extras.common.integration.lookingat.wthit;

import com.jerry.mekanism_extras.common.integration.lookingat.MatrixEnergyData;

import net.minecraft.network.FriendlyByteBuf;

import mcp.mobius.waila.api.IData;

/**
 * Carries exact matrix totals alongside Mekanism's FloatingLong energy bar.
 */
record MatrixWTHITData(MatrixEnergyData energy) implements IData {

    static MatrixWTHITData read(FriendlyByteBuf buffer) {
        return new MatrixWTHITData(MatrixEnergyData.read(buffer));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        energy.write(buffer);
    }
}
