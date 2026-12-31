package com.jerry.mekextras.common.tier.transmitter;

import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.IAdvancedTier;

import mekanism.api.heat.HeatAPI;
import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedDoubleValue;
import mekanism.common.tier.ConductorTier;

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

public enum ExtraConductorTier implements IAdvancedTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 10, HeatAPI.DEFAULT_HEAT_CAPACITY, 400_000),
    SUPREME(AdvancedTier.SUPREME, 15, HeatAPI.DEFAULT_HEAT_CAPACITY, 800_000),
    COSMIC(AdvancedTier.COSMIC, 20, HeatAPI.DEFAULT_HEAT_CAPACITY, 1_000_000),
    INFINITE(AdvancedTier.INFINITE, 25, HeatAPI.DEFAULT_HEAT_CAPACITY, 4_000_000);

    @Unmodifiable
    public static final List<ExtraConductorTier> VALUES = List.of(values());
    public static final IntFunction<ExtraConductorTier> BY_ID = ByIdMap.continuous(ExtraConductorTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraConductorTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraConductorTier::ordinal);
    public static final Codec<ExtraConductorTier> CODEC = StringRepresentable.fromEnum(ExtraConductorTier::values);

    private final AdvancedTier advancedTier;
    private final double baseConduction;
    private final double baseHeatCapacity;
    private final double baseConductionInsulation;
    @Nullable
    private CachedDoubleValue conductionReference;
    @Nullable
    private CachedDoubleValue heatCapacityReference;
    @Nullable
    private CachedDoubleValue insulationReference;

    ExtraConductorTier(AdvancedTier tier, double inverseConduction, double heatCapacity, double inverseConductionInsulation) {
        advancedTier = tier;
        baseConduction = inverseConduction;
        baseHeatCapacity = heatCapacity;
        baseConductionInsulation = inverseConductionInsulation;
    }

    public static ExtraConductorTier from(ConductorTier tier) {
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

    public double getInverseConduction() {
        return conductionReference == null ? getBaseConduction() : conductionReference.getOrDefault();
    }

    public double getHeatCapacity() {
        return heatCapacityReference == null ? getBaseHeatCapacity() : heatCapacityReference.getOrDefault();
    }

    public double getInverseConductionInsulation() {
        return insulationReference == null ? getBaseConductionInsulation() : insulationReference.getOrDefault();
    }

    public double getBaseConduction() {
        return baseConduction;
    }

    public double getBaseHeatCapacity() {
        return baseHeatCapacity;
    }

    public double getBaseConductionInsulation() {
        return baseConductionInsulation;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        builder.accept(MekanismLang.CONDUCTION.translateColored(EnumColor.INDIGO, EnumColor.GRAY, getInverseConduction()));
        builder.accept(MekanismLang.INSULATION.translateColored(EnumColor.INDIGO, EnumColor.GRAY, getInverseConductionInsulation()));
        builder.accept(MekanismLang.HEAT_CAPACITY.translateColored(EnumColor.INDIGO, EnumColor.GRAY, getHeatCapacity()));
        builder.accept(CommonComponents.EMPTY);
        builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
        builder.accept(MekanismLang.HEAT.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.MEKANISM));
    }

    public void setConfigReference(CachedDoubleValue conductionReference, CachedDoubleValue heatCapacityReference, CachedDoubleValue insulationReference) {
        this.conductionReference = conductionReference;
        this.heatCapacityReference = heatCapacityReference;
        this.insulationReference = insulationReference;
    }
}
