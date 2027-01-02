package com.jerry.mekanism_extras.common.integration.lookingat.theoneprobe;

import com.jerry.mekanism_extras.MekanismExtras;
import com.jerry.mekanism_extras.common.integration.lookingat.MatrixEnergyData;
import com.jerry.mekanism_extras.common.integration.lookingat.MatrixEnergyElement;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import mcjty.theoneprobe.api.IElement;
import mcjty.theoneprobe.api.IElementFactory;

/**
 * Uses a distinct TOP element ID so clients decode both matrix totals at full precision.
 */
final class MatrixTOPEnergyElement extends MatrixEnergyElement implements IElement {

    private static final ResourceLocation ID = MekanismExtras.rl("matrix_energy");

    MatrixTOPEnergyElement(MatrixEnergyData data) {
        super(data);
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public void toBytes(FriendlyByteBuf buffer) {
        getData().write(buffer);
    }

    static final class Factory implements IElementFactory {

        @Override
        public MatrixTOPEnergyElement createElement(FriendlyByteBuf buffer) {
            return new MatrixTOPEnergyElement(MatrixEnergyData.read(buffer));
        }

        @Override
        public ResourceLocation getId() {
            return ID;
        }
    }
}
