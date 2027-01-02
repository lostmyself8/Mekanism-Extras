package com.jerry.mekanism_extras.common.integration.lookingat.jade;

import com.jerry.mekanism_extras.MekanismExtras;
import com.jerry.mekanism_extras.common.content.matrix.MatrixEnergy;
import com.jerry.mekanism_extras.common.integration.lookingat.MatrixEnergyData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.mojang.logging.LogUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * Sends the exact reinforced matrix totals alongside Mekanism's standard Jade data.
 */
public enum MatrixJadeData implements IServerDataProvider<BlockAccessor> {

    INSTANCE;

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation UID = MekanismExtras.rl("matrix_energy");
    private static final String KEY = UID.toString();

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        write(data, accessor.getBlockEntity());
    }

    static void write(CompoundTag data, @Nullable BlockEntity tile) {
        MatrixEnergyData energy = MatrixEnergyData.from(tile);
        if (energy != null) {
            MatrixEnergy stored = energy.stored();
            MatrixEnergy capacity = energy.capacity();
            data.putLongArray(KEY, new long[] { stored.high(), stored.low(), capacity.high(), capacity.low() });
        } else {
            data.remove(KEY);
        }
    }

    /**
     * Returns no overlay for absent or malformed data, leaving the rest of the tooltip untouched.
     */
    public static @Nullable MatrixEnergyData read(CompoundTag data) {
        Tag tag = data.get(KEY);
        if (tag == null) {
            return null;
        }
        if (!(tag instanceof LongArrayTag array) || array.size() != 4) {
            LOGGER.warn("Invalid Jade data for {}. Expected four longs for stored energy and capacity.", KEY);
            return null;
        }
        long[] parts = array.getAsLongArray();
        return new MatrixEnergyData(MatrixEnergy.fromParts(parts[0], parts[1]), MatrixEnergy.fromParts(parts[2], parts[3]));
    }
}
