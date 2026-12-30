package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.AdvancedTier;

import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedLongValue;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import com.google.common.primitives.Ints;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntFunction;

public enum ExtraChemicalTankTier implements IAdvancedStorageTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 131_072_000, 65_536_000),// x16 1/2
    SUPREME(AdvancedTier.SUPREME, 4_194_304_000L, 2_097_150_000),// x32 1/2
    COSMIC(AdvancedTier.COSMIC, 268_435_456_000L, 134_217_728_000L),// x64 3/4
    INFINITE(AdvancedTier.INFINITE, 34_359_738_368_000L, 17_179_869_184_000L); // x128 3/4

    @Unmodifiable
    public static final List<ExtraChemicalTankTier> VALUES = List.of(values());
    public static final IntFunction<ExtraChemicalTankTier> BY_ID = ByIdMap.continuous(ExtraChemicalTankTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraChemicalTankTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraChemicalTankTier::ordinal);
    public static final Codec<ExtraChemicalTankTier> CODEC = StringRepresentable.fromEnum(ExtraChemicalTankTier::values);

    private final String serializedName;
    private final long advanceStorage;
    private final long advanceOutput;
    private final AdvancedTier advancedTier;
    @Nullable
    private CachedLongValue storageReference;
    @Nullable
    private CachedLongValue outputReference;

    ExtraChemicalTankTier(AdvancedTier tier, long storage, long output) {
        serializedName = name().toLowerCase(Locale.ROOT);
        advanceStorage = storage;
        advanceOutput = output;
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

    @Override
    public long getCapacity() {
        return storageReference == null ? getAdvanceStorage() : storageReference.getOrDefault();
    }

    @Override
    public int getTransferRate() {
        return Ints.saturatedCast(getOutput());
    }

    public long getOutput() {
        return outputReference == null ? getAdvanceOutput() : outputReference.getOrDefault();
    }

    public long getAdvanceStorage() {
        return advanceStorage;
    }

    public long getAdvanceOutput() {
        return advanceOutput;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        addCapacityTooltip(builder, MekanismLang.CAPACITY_MB);
    }

    public void setConfigReference(CachedLongValue storageReference, CachedLongValue outputReference) {
        this.storageReference = storageReference;
        this.outputReference = outputReference;
    }
}
