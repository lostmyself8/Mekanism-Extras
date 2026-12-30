package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.IAdvancedTier;

import mekanism.common.config.value.CachedIntValue;
import mekanism.common.config.value.CachedLongValue;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;

public enum ExtraQIODriveTier implements IAdvancedTier {

    COLLAPSE(AdvancedTier.ABSOLUTE, 512_000_000_000L, 131_072),// x32 x16
    GAMMA(AdvancedTier.SUPREME, 65_536_000_000_000L, 2_097_152),// x128 x16
    BLACK_HOLE(AdvancedTier.COSMIC, 33_554_432_000_000_000L, 33_554_432),// x512 x16
    SINGULARITY(AdvancedTier.INFINITE, Long.MAX_VALUE, Integer.MAX_VALUE);

    @Unmodifiable
    public static final List<ExtraQIODriveTier> VALUES = List.of(values());
    public static final IntFunction<ExtraQIODriveTier> BY_ID = ByIdMap.continuous(ExtraQIODriveTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraQIODriveTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraQIODriveTier::ordinal);
    public static final Codec<ExtraQIODriveTier> CODEC = StringRepresentable.fromEnum(ExtraQIODriveTier::values);

    private final String serializedName;
    private final AdvancedTier advancedTier;
    private final long count;
    private final int types;
    @Nullable
    private CachedLongValue countReference;
    @Nullable
    private CachedIntValue typesReference;

    ExtraQIODriveTier(AdvancedTier tier, long count, int types) {
        serializedName = name().toLowerCase(Locale.ROOT);
        advancedTier = tier;
        this.count = count;
        this.types = types;
    }

    @Override
    public AdvancedTier getAdvanceTier() {
        return advancedTier;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public long getCount() {
        return countReference == null ? getMaxCount() : countReference.getOrDefault();
    }

    public int getTypes() {
        return typesReference == null ? getMaxTypes() : typesReference.getOrDefault();
    }

    public long getMaxCount() {
        return count;
    }

    public int getMaxTypes() {
        return types;
    }

    public void setConfigReference(CachedLongValue countReference, CachedIntValue typesReference) {
        this.countReference = countReference;
        this.typesReference = typesReference;
    }
}
