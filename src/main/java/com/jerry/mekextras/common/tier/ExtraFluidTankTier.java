package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.AdvancedTier;

import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedIntValue;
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

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntFunction;

public enum ExtraFluidTankTier implements IAdvancedStorageTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 4_096_000, 2_048_000),// x16
    SUPREME(AdvancedTier.SUPREME, 32_768_000, 16_384_000),// x8
    COSMIC(AdvancedTier.COSMIC, 262_144_000, 131_072_000),// x8
    INFINITE(AdvancedTier.INFINITE, 2_097_152_000, 1_048_576_000);// x8

    @Unmodifiable
    public static final List<ExtraFluidTankTier> VALUES = List.of(values());
    public static final IntFunction<ExtraFluidTankTier> BY_ID = ByIdMap.continuous(ExtraFluidTankTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraFluidTankTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraFluidTankTier::ordinal);
    public static final Codec<ExtraFluidTankTier> CODEC = StringRepresentable.fromEnum(ExtraFluidTankTier::values);

    private final String serializedName;
    private final long baseCapacity;
    private final int baseTransferRate;
    private final AdvancedTier advancedTier;
    @Nullable
    private CachedLongValue capacityReference;
    @Nullable
    private CachedIntValue transferRateReference;

    ExtraFluidTankTier(AdvancedTier tier, long capacity, int transferRate) {
        serializedName = name().toLowerCase(Locale.ROOT);
        baseCapacity = capacity;
        baseTransferRate = transferRate;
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
        return capacityReference == null ? getBaseCapacity() : capacityReference.getOrDefault();
    }

    @Override
    public int getTransferRate() {
        return transferRateReference == null ? getBaseTransferRate() : transferRateReference.getOrDefault();
    }

    public long getBaseCapacity() {
        return baseCapacity;
    }

    public int getBaseTransferRate() {
        return baseTransferRate;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        addCapacityTooltip(builder, MekanismLang.CAPACITY_MB);
    }

    public void setConfigReference(CachedLongValue capacityReference, CachedIntValue transferRateReference) {
        this.capacityReference = capacityReference;
        this.transferRateReference = transferRateReference;
    }
}
