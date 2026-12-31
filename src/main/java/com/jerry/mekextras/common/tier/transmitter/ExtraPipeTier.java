package com.jerry.mekextras.common.tier.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.common.tier.IAdvancedStorageTier;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.config.value.CachedLongValue;
import mekanism.common.tier.PipeTier;
import mekanism.common.util.text.TextUtils;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.CommonComponents;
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
import java.util.function.Consumer;
import java.util.function.IntFunction;

public enum ExtraPipeTier implements IAdvancedStorageTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 1_024_000L, 256_000),
    SUPREME(AdvancedTier.SUPREME, 8_192_000L, 2_048_000),
    COSMIC(AdvancedTier.COSMIC, 65_536_000L, 16_384_000),
    INFINITE(AdvancedTier.INFINITE, 524_288_000L, 131_072_000);

    @Unmodifiable
    public static final List<ExtraPipeTier> VALUES = List.of(values());
    public static final IntFunction<ExtraPipeTier> BY_ID = ByIdMap.continuous(ExtraPipeTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraPipeTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraPipeTier::ordinal);
    public static final Codec<ExtraPipeTier> CODEC = StringRepresentable.fromEnum(ExtraPipeTier::values);

    private final AdvancedTier advancedTier;
    private final long baseCapacity;
    private final int baseTransferRate;
    @Nullable
    private CachedLongValue capacityReference;
    @Nullable
    private CachedIntValue transferRateReference;

    ExtraPipeTier(AdvancedTier tier, long capacity, int transferRate) {
        advancedTier = tier;
        baseCapacity = capacity;
        baseTransferRate = transferRate;
    }

    public static ExtraPipeTier from(PipeTier tier) {
        return VALUES.get(ExtraTransmitterTier.getAdvancedTier(tier).ordinal());
    }

    @Override
    public AdvancedTier getAdvanceTier() {
        return advancedTier;
    }

    @Override
    public String getSerializedName() {
        return advancedTier.getSerializedName();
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
        builder.accept(MekanismLang.CAPACITY_MB_PER_TICK.translateColored(EnumColor.INDIGO, EnumColor.GRAY, TextUtils.format(getCapacity())));
        builder.accept(MekanismLang.PUMP_RATE_MB.translateColored(EnumColor.INDIGO, EnumColor.GRAY, TextUtils.format(getTransferRate())));
        builder.accept(CommonComponents.EMPTY);
        builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
        builder.accept(MekanismLang.FLUIDS.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.FORGE));
    }

    public void setConfigReference(CachedLongValue capacityReference, CachedIntValue transferRateReference) {
        this.capacityReference = capacityReference;
        this.transferRateReference = transferRateReference;
    }
}
