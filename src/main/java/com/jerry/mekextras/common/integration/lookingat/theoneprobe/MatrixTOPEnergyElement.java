package com.jerry.mekextras.common.integration.lookingat.theoneprobe;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.integration.lookingat.MatrixEnergyData;
import com.jerry.mekextras.common.integration.lookingat.MatrixEnergyElement;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

import mcjty.theoneprobe.api.IElement;
import mcjty.theoneprobe.api.IElementFactory;

/** TOP selects the full-precision codec by element ID before reading the matrix totals. */
final class MatrixTOPEnergyElement extends MatrixEnergyElement implements IElement {

    private static final Identifier ID = MekanismExtras.rl("matrix_energy");

    MatrixTOPEnergyElement(MatrixEnergyData data) {
        super(data);
    }

    @Override
    public Identifier getID() {
        return ID;
    }

    @Override
    public void toBytes(RegistryFriendlyByteBuf buffer) {
        MatrixEnergyData.STREAM_CODEC.encode(buffer, data);
    }

    static final class Factory implements IElementFactory {

        @Override
        public MatrixTOPEnergyElement createElement(RegistryFriendlyByteBuf buffer) {
            return new MatrixTOPEnergyElement(MatrixEnergyData.STREAM_CODEC.decode(buffer));
        }

        @Override
        public Identifier getId() {
            return ID;
        }
    }
}
