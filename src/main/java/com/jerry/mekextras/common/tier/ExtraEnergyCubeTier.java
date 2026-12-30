package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.AdvancedTier;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedLongValue;
import mekanism.common.util.text.EnergyDisplay;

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

public enum ExtraEnergyCubeTier implements IAdvancedStorageTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 1_024_000_000, 1_024_000),
    SUPREME(AdvancedTier.SUPREME, 4_096_000_000L, 4_096_000),
    COSMIC(AdvancedTier.COSMIC, 16_384_000_000L, 16_384_000),
    INFINITE(AdvancedTier.INFINITE, 65_536_000_000L, 65_536_000);

    @Unmodifiable
    public static final List<ExtraEnergyCubeTier> VALUES = List.of(values());
    public static final IntFunction<ExtraEnergyCubeTier> BY_ID = ByIdMap.continuous(ExtraEnergyCubeTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraEnergyCubeTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraEnergyCubeTier::ordinal);
    public static final Codec<ExtraEnergyCubeTier> CODEC = StringRepresentable.fromEnum(ExtraEnergyCubeTier::values);

    private final String serializedName;
    private final long advanceMaxEnergy;
    private final long advanceOutput;
    private final AdvancedTier advancedTier;
    @Nullable
    private CachedLongValue storageReference;
    @Nullable
    private CachedLongValue outputReference;

    ExtraEnergyCubeTier(AdvancedTier tier, long max, long out) {
        serializedName = name().toLowerCase(Locale.ROOT);
        advanceMaxEnergy = max;
        advanceOutput = out;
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
        return storageReference == null ? getAdvanceMaxEnergy() : storageReference.getOrDefault();
    }

    @Override
    public int getTransferRate() {
        return Ints.saturatedCast(getOutput());
    }

    public long getOutput() {
        return outputReference == null ? getAdvanceOutput() : outputReference.getOrDefault();
    }

    public long getAdvanceMaxEnergy() {
        return advanceMaxEnergy;
    }

    public long getAdvanceOutput() {
        return advanceOutput;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        builder.accept(MekanismLang.CAPACITY.translateColored(getTextColor(), EnumColor.GRAY, EnergyDisplay.of(getCapacity(), flag.hasShiftDown())));
    }

    public void setConfigReference(CachedLongValue storageReference, CachedLongValue outputReference) {
        this.storageReference = storageReference;
        this.outputReference = outputReference;
    }
}
