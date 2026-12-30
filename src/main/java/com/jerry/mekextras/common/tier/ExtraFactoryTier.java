package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.IAdvancedTier;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;

public enum ExtraFactoryTier implements IAdvancedTier {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 11),
    SUPREME(AdvancedTier.SUPREME, 13),
    COSMIC(AdvancedTier.COSMIC, 15),
    INFINITE(AdvancedTier.INFINITE, 17);

    @Unmodifiable
    public static final List<ExtraFactoryTier> VALUES = List.of(values());
    public static final IntFunction<ExtraFactoryTier> BY_ID = ByIdMap.continuous(ExtraFactoryTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraFactoryTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraFactoryTier::ordinal);
    public static final Codec<ExtraFactoryTier> CODEC = StringRepresentable.fromEnum(ExtraFactoryTier::values);

    private final String serializedName;
    public final int processes;
    private final AdvancedTier advancedTier;

    ExtraFactoryTier(AdvancedTier tier, int process) {
        serializedName = name().toLowerCase(Locale.ROOT);
        processes = process;
        advancedTier = tier;
    }

    @Override
    public AdvancedTier getAdvanceTier() {
        return advancedTier;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
