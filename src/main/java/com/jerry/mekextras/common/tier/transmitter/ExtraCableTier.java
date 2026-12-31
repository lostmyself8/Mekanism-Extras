package com.jerry.mekextras.common.tier.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.IAdvancedTier;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedLongValue;
import mekanism.common.tier.CableTier;
import mekanism.common.util.text.EnergyDisplay;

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

public enum ExtraCableTier implements IAdvancedTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 65_536_000L),
    SUPREME(AdvancedTier.SUPREME, 524_288_000L),
    COSMIC(AdvancedTier.COSMIC, 4_194_304_000L),
    INFINITE(AdvancedTier.INFINITE, 33_554_432_000L);

    @Unmodifiable
    public static final List<ExtraCableTier> VALUES = List.of(values());
    public static final IntFunction<ExtraCableTier> BY_ID = ByIdMap.continuous(ExtraCableTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraCableTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraCableTier::ordinal);
    public static final Codec<ExtraCableTier> CODEC = StringRepresentable.fromEnum(ExtraCableTier::values);

    private final AdvancedTier advancedTier;
    private final long baseCapacity;
    @Nullable
    private CachedLongValue capacityReference;

    ExtraCableTier(AdvancedTier tier, long capacity) {
        advancedTier = tier;
        baseCapacity = capacity;
    }

    public static ExtraCableTier from(CableTier tier) {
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

    public long getCapacity() {
        return capacityReference == null ? getBaseCapacity() : capacityReference.getOrDefault();
    }

    public long getBaseCapacity() {
        return baseCapacity;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        builder.accept(MekanismLang.CAPACITY_PER_TICK.translateColored(EnumColor.INDIGO, EnumColor.GRAY, EnergyDisplay.of(getCapacity(), flag.hasShiftDown())));
        builder.accept(CommonComponents.EMPTY);
        builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
        builder.accept(MekanismLang.GENERIC_TRANSFER.translateColored(EnumColor.GRAY, MekanismLang.ENERGY_FORGE, EnumColor.PURPLE, MekanismLang.FORGE));
    }

    public void setConfigReference(CachedLongValue capacityReference) {
        this.capacityReference = capacityReference;
    }
}
