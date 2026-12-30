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

public enum ExtraInductionProviderTier implements IAdvancedTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 1_048_576_000L),
    SUPREME(AdvancedTier.SUPREME, 8_388_608_000L),
    COSMIC(AdvancedTier.COSMIC, 67_108_864_000L),
    INFINITE(AdvancedTier.INFINITE, 536_870_912_000L);

    @Unmodifiable
    public static final List<ExtraInductionProviderTier> VALUES = List.of(values());
    public static final IntFunction<ExtraInductionProviderTier> BY_ID = ByIdMap.continuous(ExtraInductionProviderTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraInductionProviderTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraInductionProviderTier::ordinal);
    public static final Codec<ExtraInductionProviderTier> CODEC = StringRepresentable.fromEnum(ExtraInductionProviderTier::values);

    private final String serializedName;
    private final long advanceOutput;
    private final AdvancedTier advancedTier;
    @Nullable
    private CachedLongValue outputReference;

    ExtraInductionProviderTier(AdvancedTier tier, long out) {
        serializedName = name().toLowerCase(Locale.ROOT);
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

    public long getOutput() {
        return outputReference == null ? getAdvanceOutput() : outputReference.getOrDefault();
    }

    public long getAdvanceOutput() {
        return advanceOutput;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        builder.accept(MekanismLang.INDUCTION_PORT_OUTPUT_RATE.translateColored(getAdvanceTier().getTextColor(), EnumColor.GRAY, EnergyDisplay.of(getOutput(), flag.hasShiftDown())));
    }

    public void setConfigReference(CachedLongValue outputReference) {
        this.outputReference = outputReference;
    }
}
