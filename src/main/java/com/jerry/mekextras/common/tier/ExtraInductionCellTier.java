package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.IAdvancedTier;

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

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntFunction;

public enum ExtraInductionCellTier implements IAdvancedTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 32_768_000_000_000L),
    SUPREME(AdvancedTier.SUPREME, 262_144_000_000_000L),
    COSMIC(AdvancedTier.COSMIC, 2_097_152_000_000_000L),
    INFINITE(AdvancedTier.INFINITE, Long.MAX_VALUE);

    @Unmodifiable
    public static final List<ExtraInductionCellTier> VALUES = List.of(values());
    public static final IntFunction<ExtraInductionCellTier> BY_ID = ByIdMap.continuous(ExtraInductionCellTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraInductionCellTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraInductionCellTier::ordinal);
    public static final Codec<ExtraInductionCellTier> CODEC = StringRepresentable.fromEnum(ExtraInductionCellTier::values);

    private final String serializedName;
    private final long advanceMaxEnergy;
    private final AdvancedTier advancedTier;
    @Nullable
    private CachedLongValue storageReference;

    ExtraInductionCellTier(AdvancedTier tier, long max) {
        serializedName = name().toLowerCase(Locale.ROOT);
        advanceMaxEnergy = max;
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

    public long getMaxEnergy() {
        return storageReference == null ? getAdvanceMaxEnergy() : storageReference.getOrDefault();
    }

    public long getAdvanceMaxEnergy() {
        return advanceMaxEnergy;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        builder.accept(MekanismLang.CAPACITY.translateColored(getAdvanceTier().getTextColor(), EnumColor.GRAY, EnergyDisplay.of(getMaxEnergy(), flag.hasShiftDown())));
    }

    public void setConfigReference(CachedLongValue storageReference) {
        this.storageReference = storageReference;
    }
}
