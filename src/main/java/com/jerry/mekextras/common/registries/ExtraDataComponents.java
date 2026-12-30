package com.jerry.mekextras.common.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.tier.ExtraBinTier;
import com.jerry.mekextras.common.tier.ExtraChemicalTankTier;
import com.jerry.mekextras.common.tier.ExtraEnergyCubeTier;
import com.jerry.mekextras.common.tier.ExtraFactoryTier;
import com.jerry.mekextras.common.tier.ExtraFluidTankTier;
import com.jerry.mekextras.common.tier.ExtraInductionCellTier;
import com.jerry.mekextras.common.tier.ExtraInductionProviderTier;
import com.jerry.mekextras.common.tier.RadioactiveWasteBarrelTier;
import com.jerry.mekextras.common.tier.transmitter.ExtraCableTier;
import com.jerry.mekextras.common.tier.transmitter.ExtraConductorTier;
import com.jerry.mekextras.common.tier.transmitter.ExtraPipeTier;
import com.jerry.mekextras.common.tier.transmitter.ExtraTransporterTier;
import com.jerry.mekextras.common.tier.transmitter.ExtraTubeTier;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.DataComponentDeferredRegister;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.tier.CableTier;
import mekanism.common.tier.ConductorTier;
import mekanism.common.tier.PipeTier;
import mekanism.common.tier.TransporterTier;
import mekanism.common.tier.TubeTier;
import mekanism.common.util.ItemTooltipUtils;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils;
import mekanism.common.util.text.EnergyDisplay;
import mekanism.common.util.text.TextUtils;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.TickRateManager;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;

public final class ExtraDataComponents {

    private static final DataComponentDeferredRegister DATA_COMPONENTS = new DataComponentDeferredRegister(MekanismExtras.MOD_ID);

    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraBinTier>> BIN_TIER = DATA_COMPONENTS.simple("tier/bin", ExtraBinTier.CODEC, ExtraBinTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraEnergyCubeTier>> ENERGY_CUBE_TIER = DATA_COMPONENTS.simple("tier/energy_cube", ExtraEnergyCubeTier.CODEC, ExtraEnergyCubeTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraChemicalTankTier>> CHEMICAL_TANK_TIER = DATA_COMPONENTS.simple("tier/chemical_tank", ExtraChemicalTankTier.CODEC, ExtraChemicalTankTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraFluidTankTier>> FLUID_TANK_TIER = DATA_COMPONENTS.simple("tier/fluid_tank", ExtraFluidTankTier.CODEC, ExtraFluidTankTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraInductionCellTier>> INDUCTION_CELL_TIER = DATA_COMPONENTS.simple("tier/induction_cell", ExtraInductionCellTier.CODEC, ExtraInductionCellTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraInductionProviderTier>> INDUCTION_PROVIDER_TIER = DATA_COMPONENTS.simple("tier/induction_provider", ExtraInductionProviderTier.CODEC, ExtraInductionProviderTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraFactoryTier>> FACTORY_TIER = DATA_COMPONENTS.simple("tier/factory", ExtraFactoryTier.CODEC, ExtraFactoryTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<RadioactiveWasteBarrelTier>> WASTE_BARREL_TIER = DATA_COMPONENTS.simple("tier/waste_barrel", RadioactiveWasteBarrelTier.CODEC, RadioactiveWasteBarrelTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<CableTier>> CABLE_TIER = DATA_COMPONENTS.simple("tier/cable", CableTier.CODEC, CableTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ConductorTier>> CONDUCTOR_TIER = DATA_COMPONENTS.simple("tier/conductor", ConductorTier.CODEC, ConductorTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<PipeTier>> PIPE_TIER = DATA_COMPONENTS.simple("tier/pipe", PipeTier.CODEC, PipeTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<TubeTier>> TUBE_TIER = DATA_COMPONENTS.simple("tier/tube", TubeTier.CODEC, TubeTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<TransporterTier>> TRANSPORTER_TIER = DATA_COMPONENTS.simple("tier/transporter", TransporterTier.CODEC, TransporterTier.STREAM_CODEC);

    private ExtraDataComponents() {}

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
        // NeoForge breaks tooltip ordering ties by registration order.
        // Register early so each Extras tier follows its matching Mekanism component immediately.
        bus.addListener(EventPriority.HIGH, RegisterTooltipAppendersEvent.class, ExtraDataComponents::registerTooltipAppenders);
    }

    private static void registerTooltipAppenders(RegisterTooltipAppendersEvent event) {
        event.registerComponentAppenderAfter(CABLE_TIER, MekanismDataComponents.CABLE_TIER.get(), ItemTooltipUtils.createSimpleAppender(CABLE_TIER, (_, tier, _, _, _, flag, builder) -> {
            builder.accept(MekanismLang.CAPACITY_PER_TICK.translateColored(EnumColor.INDIGO, EnumColor.GRAY, EnergyDisplay.of(ExtraCableTier.getCapacityAsLong(tier), flag.hasShiftDown())));
            builder.accept(CommonComponents.EMPTY);
            builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
            builder.accept(MekanismLang.GENERIC_TRANSFER.translateColored(EnumColor.GRAY, MekanismLang.ENERGY_FORGE, EnumColor.PURPLE, MekanismLang.FORGE));
        }));
        event.registerComponentAppenderAfter(CONDUCTOR_TIER, MekanismDataComponents.CONDUCTOR_TIER.get(), ItemTooltipUtils.createSimpleAppender(CONDUCTOR_TIER, (_, tier, _, _, _, _, builder) -> {
            builder.accept(MekanismLang.CONDUCTION.translateColored(EnumColor.INDIGO, EnumColor.GRAY, ExtraConductorTier.getConduction(tier)));
            builder.accept(MekanismLang.INSULATION.translateColored(EnumColor.INDIGO, EnumColor.GRAY, ExtraConductorTier.getConductionInsulation(tier)));
            builder.accept(MekanismLang.HEAT_CAPACITY.translateColored(EnumColor.INDIGO, EnumColor.GRAY, ExtraConductorTier.getHeatCapacity(tier)));
            builder.accept(CommonComponents.EMPTY);
            builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
            builder.accept(MekanismLang.HEAT.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.MEKANISM));
        }));
        event.registerComponentAppenderAfter(PIPE_TIER, MekanismDataComponents.PIPE_TIER.get(), ItemTooltipUtils.createSimpleAppender(PIPE_TIER, (_, tier, _, _, _, _, builder) -> {
            builder.accept(MekanismLang.CAPACITY_MB_PER_TICK.translateColored(EnumColor.INDIGO, EnumColor.GRAY, TextUtils.format(ExtraPipeTier.getPipeCapacity(tier))));
            builder.accept(MekanismLang.PUMP_RATE_MB.translateColored(EnumColor.INDIGO, EnumColor.GRAY, TextUtils.format(ExtraPipeTier.getPipePullAmount(tier))));
            builder.accept(CommonComponents.EMPTY);
            builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
            builder.accept(MekanismLang.FLUIDS.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.FORGE));
        }));
        event.registerComponentAppenderAfter(TUBE_TIER, MekanismDataComponents.TUBE_TIER.get(), ItemTooltipUtils.createSimpleAppender(TUBE_TIER, (_, tier, _, _, _, _, builder) -> {
            builder.accept(MekanismLang.CAPACITY_MB_PER_TICK.translateColored(EnumColor.INDIGO, EnumColor.GRAY, TextUtils.format(ExtraTubeTier.getTubeCapacity(tier))));
            builder.accept(MekanismLang.PUMP_RATE_MB.translateColored(EnumColor.INDIGO, EnumColor.GRAY, TextUtils.format(ExtraTubeTier.getTubePullAmount(tier))));
            builder.accept(CommonComponents.EMPTY);
            builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
            builder.accept(MekanismLang.CHEMICALS.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.MEKANISM));
        }));
        event.registerComponentAppenderAfter(TRANSPORTER_TIER, MekanismDataComponents.TRANSPORTER_TIER.get(), ItemTooltipUtils.createSimpleAppender(TRANSPORTER_TIER, (_, tier, context, _, _, _, builder) -> {
            float tickRate = Math.max(context.tickRate(), TickRateManager.MIN_TICKRATE);
            builder.accept(MekanismLang.SPEED.translateColored(EnumColor.INDIGO, EnumColor.GRAY, UnitDisplayUtils.roundDecimals(ExtraTransporterTier.getSpeed(tier) / (5 * SharedConstants.TICKS_PER_SECOND / tickRate))));
            builder.accept(MekanismLang.PUMP_RATE.translateColored(EnumColor.INDIGO, EnumColor.GRAY, UnitDisplayUtils.roundDecimals(ExtraTransporterTier.getPullAmount(tier) * tickRate / MekanismUtils.TICKS_PER_HALF_SECOND)));
            builder.accept(CommonComponents.EMPTY);
            builder.accept(MekanismLang.CAPABLE_OF_TRANSFERRING.translateColored(EnumColor.DARK_GRAY));
            builder.accept(MekanismLang.ITEMS.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.UNIVERSAL));
            builder.accept(MekanismLang.BLOCKS.translateColored(EnumColor.GRAY, EnumColor.PURPLE, MekanismLang.UNIVERSAL));
        }));
        event.registerComponentAppenderAfter(INDUCTION_PROVIDER_TIER, MekanismDataComponents.INDUCTION_PROVIDER_TIER.get(), ItemTooltipUtils.createComponentAppender(INDUCTION_PROVIDER_TIER));
        event.registerComponentAppenderAfter(INDUCTION_CELL_TIER, MekanismDataComponents.INDUCTION_CELL_TIER.get(), ItemTooltipUtils.createComponentAppender(INDUCTION_CELL_TIER));
        event.registerComponentAppenderAfter(ENERGY_CUBE_TIER, MekanismDataComponents.ENERGY_CUBE_TIER.get(), ItemTooltipUtils.createComponentAppender(ENERGY_CUBE_TIER));
        event.registerComponentAppenderAfter(WASTE_BARREL_TIER, MekanismDataComponents.WASTE_DECAY.get(), ItemTooltipUtils.createComponentAppender(WASTE_BARREL_TIER));
        event.registerComponentAppenderAfter(CHEMICAL_TANK_TIER, MekanismDataComponents.CHEMICAL_TANK_TIER.get(), ItemTooltipUtils.createComponentAppender(CHEMICAL_TANK_TIER));
        event.registerComponentAppenderAfter(FLUID_TANK_TIER, MekanismDataComponents.FLUID_TANK_TIER.get(), ItemTooltipUtils.createComponentAppender(FLUID_TANK_TIER));
        event.registerComponentAppenderAfter(BIN_TIER, MekanismDataComponents.BIN_TIER.get(), ItemTooltipUtils.createComponentAppender(BIN_TIER));
    }
}
