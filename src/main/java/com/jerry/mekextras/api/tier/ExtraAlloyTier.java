package com.jerry.mekextras.api.tier;

import mekanism.api.tier.IAlloyTier;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.function.IntFunction;

public enum ExtraAlloyTier implements IAdvancedTier, IAlloyTier {

    THERMONUCLEAR("thermonuclear", AdvancedTier.SUPREME),
    SHINING("shining", AdvancedTier.COSMIC),
    SPECTRUM("spectrum", AdvancedTier.INFINITE);

    @Unmodifiable
    public static final List<ExtraAlloyTier> VALUES = List.of(values());
    public static final IntFunction<ExtraAlloyTier> BY_ID = ByIdMap.continuous(ExtraAlloyTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraAlloyTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraAlloyTier::ordinal);
    public static final Codec<ExtraAlloyTier> CODEC = StringRepresentable.fromEnum(ExtraAlloyTier::values);

    private final AdvancedTier advancedTier;
    private final String name;

    ExtraAlloyTier(String name, AdvancedTier tier) {
        advancedTier = tier;
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public AdvancedTier getAdvanceTier() {
        return advancedTier;
    }

    @Override
    public int getBaseTierLevel() {
        return IAdvancedTier.super.getBaseTierLevel();
    }
}
