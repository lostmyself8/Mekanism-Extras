package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.AdvancedTier;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.config.value.CachedLongValue;
import mekanism.common.util.UnitDisplayUtils;
import mekanism.common.util.text.TextUtils;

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

public enum RadioactiveWasteBarrelTier implements IAdvancedStorageTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 2_048_000, 20, 4),
    SUPREME(AdvancedTier.SUPREME, 8_192_000, 10, 16),
    COSMIC(AdvancedTier.COSMIC, 32_768_000, 5, 64),
    INFINITE(AdvancedTier.INFINITE, 131_072_000, 5, 256);

    @Unmodifiable
    public static final List<RadioactiveWasteBarrelTier> VALUES = List.of(values());
    public static final IntFunction<RadioactiveWasteBarrelTier> BY_ID = ByIdMap.continuous(RadioactiveWasteBarrelTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, RadioactiveWasteBarrelTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, RadioactiveWasteBarrelTier::ordinal);
    public static final Codec<RadioactiveWasteBarrelTier> CODEC = StringRepresentable.fromEnum(RadioactiveWasteBarrelTier::values);

    private final String serializedName;
    private final long advanceStorage;
    private final int processTicks;
    private final long decayAmount;
    private final AdvancedTier advancedTier;
    @Nullable
    private CachedLongValue storageReference;
    @Nullable
    private CachedIntValue tickReference;
    @Nullable
    private CachedLongValue amountReference;

    RadioactiveWasteBarrelTier(AdvancedTier tier, long storage, int ticks, long amount) {
        serializedName = name().toLowerCase(Locale.ROOT);
        advanceStorage = storage;
        processTicks = ticks;
        decayAmount = amount;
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
        return Integer.MAX_VALUE;
    }

    public int getProcessTicks() {
        return tickReference == null ? getAdvanceProcessTicks() : tickReference.getOrDefault();
    }

    public long getDecayAmount() {
        return amountReference == null ? getAdvanceDecayAmount() : amountReference.getOrDefault();
    }

    public long getAdvanceStorage() {
        return advanceStorage;
    }

    public int getAdvanceProcessTicks() {
        return processTicks;
    }

    public long getAdvanceDecayAmount() {
        return decayAmount;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        addCapacityTooltip(builder, MekanismLang.CAPACITY_MB);
        int ticks = getProcessTicks();
        long amount = getDecayAmount();
        if (amount == 0 || ticks == 1) {
            builder.accept(MekanismLang.WASTE_BARREL_DECAY_RATE.translateColored(EnumColor.INDIGO, EnumColor.GRAY, TextUtils.format(amount)));
        } else {
            builder.accept(MekanismLang.WASTE_BARREL_DECAY_RATE.translateColored(EnumColor.INDIGO, EnumColor.GRAY,
                    TextUtils.format(UnitDisplayUtils.roundDecimals(amount / (double) ticks, 4))));
            builder.accept(MekanismLang.WASTE_BARREL_DECAY_RATE_ACTUAL.translateColored(EnumColor.INDIGO, EnumColor.GRAY, TextUtils.format(amount),
                    EnumColor.GRAY, TextUtils.format(ticks)));
        }
    }

    public void setConfigReference(CachedLongValue storageReference, CachedIntValue tickReference, CachedLongValue amountReference) {
        this.storageReference = storageReference;
        this.tickReference = tickReference;
        this.amountReference = amountReference;
    }
}
