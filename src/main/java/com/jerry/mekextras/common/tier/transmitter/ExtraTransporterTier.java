package com.jerry.mekextras.common.tier.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.IAdvancedTier;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.tier.TransporterTier;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.TickRateManager;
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

public enum ExtraTransporterTier implements IAdvancedTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 128, 55),
    SUPREME(AdvancedTier.SUPREME, 256, 60),
    COSMIC(AdvancedTier.COSMIC, 512, 70),
    INFINITE(AdvancedTier.INFINITE, 1_024, 100);

    @Unmodifiable
    public static final List<ExtraTransporterTier> VALUES = List.of(values());
    public static final IntFunction<ExtraTransporterTier> BY_ID = ByIdMap.continuous(ExtraTransporterTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraTransporterTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraTransporterTier::ordinal);
    public static final Codec<ExtraTransporterTier> CODEC = StringRepresentable.fromEnum(ExtraTransporterTier::values);

    private final AdvancedTier advancedTier;
    private final int basePull;
    private final int baseSpeed;
    @Nullable
    private CachedIntValue pullAmountReference;
    @Nullable
    private CachedIntValue speedReference;

    ExtraTransporterTier(AdvancedTier tier, int pullAmount, int speed) {
        advancedTier = tier;
        basePull = pullAmount;
        baseSpeed = speed;
    }

    public static ExtraTransporterTier from(TransporterTier tier) {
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

    public int getPullAmount() {
        return pullAmountReference == null ? getBasePull() : pullAmountReference.getOrDefault();
    }

    public int getSpeed() {
        return speedReference == null ? getBaseSpeed() : speedReference.getOrDefault();
    }

    public int getBasePull() {
        return basePull;
    }

    public int getBaseSpeed() {
        return baseSpeed;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        float tickRate = Math.max(context.tickRate(), TickRateManager.MIN_TICKRATE);
        builder.accept(MekanismLang.SPEED.translateColored(EnumColor.INDIGO, EnumColor.GRAY, UnitDisplayUtils.roundDecimals(getSpeed() / (5 * SharedConstants.TICKS_PER_SECOND / tickRate))));
        builder.accept(MekanismLang.PUMP_RATE.translateColored(EnumColor.INDIGO, EnumColor.GRAY, UnitDisplayUtils.roundDecimals(getPullAmount() * tickRate / MekanismUtils.TICKS_PER_HALF_SECOND)));
        builder.accept(CommonComponents.EMPTY);
        builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
        builder.accept(MekanismLang.ITEMS.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.UNIVERSAL));
        builder.accept(MekanismLang.BLOCKS.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.UNIVERSAL));
    }

    public void setConfigReference(CachedIntValue pullAmountReference, CachedIntValue speedReference) {
        this.pullAmountReference = pullAmountReference;
        this.speedReference = speedReference;
    }
}
