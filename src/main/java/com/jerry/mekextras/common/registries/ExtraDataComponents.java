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

import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.DataComponentDeferredRegister;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.util.ItemTooltipUtils;

import net.minecraft.core.component.DataComponentType;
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
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraCableTier>> CABLE_TIER = DATA_COMPONENTS.simple("tier/cable", ExtraCableTier.CODEC, ExtraCableTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraConductorTier>> CONDUCTOR_TIER = DATA_COMPONENTS.simple("tier/conductor", ExtraConductorTier.CODEC, ExtraConductorTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraPipeTier>> PIPE_TIER = DATA_COMPONENTS.simple("tier/pipe", ExtraPipeTier.CODEC, ExtraPipeTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraTubeTier>> TUBE_TIER = DATA_COMPONENTS.simple("tier/tube", ExtraTubeTier.CODEC, ExtraTubeTier.STREAM_CODEC);
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<ExtraTransporterTier>> TRANSPORTER_TIER = DATA_COMPONENTS.simple("tier/transporter", ExtraTransporterTier.CODEC, ExtraTransporterTier.STREAM_CODEC);

    private ExtraDataComponents() {}

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
        // NeoForge breaks tooltip ordering ties by registration order.
        // Register early so each Extras tier follows its matching Mekanism component immediately.
        bus.addListener(EventPriority.HIGH, RegisterTooltipAppendersEvent.class, ExtraDataComponents::registerTooltipAppenders);
    }

    private static void registerTooltipAppenders(RegisterTooltipAppendersEvent event) {
        event.registerComponentAppenderAfter(CABLE_TIER, MekanismDataComponents.CABLE_TIER.get(), ItemTooltipUtils.createComponentAppender(CABLE_TIER));
        event.registerComponentAppenderAfter(CONDUCTOR_TIER, MekanismDataComponents.CONDUCTOR_TIER.get(), ItemTooltipUtils.createComponentAppender(CONDUCTOR_TIER));
        event.registerComponentAppenderAfter(PIPE_TIER, MekanismDataComponents.PIPE_TIER.get(), ItemTooltipUtils.createComponentAppender(PIPE_TIER));
        event.registerComponentAppenderAfter(TUBE_TIER, MekanismDataComponents.TUBE_TIER.get(), ItemTooltipUtils.createComponentAppender(TUBE_TIER));
        event.registerComponentAppenderAfter(TRANSPORTER_TIER, MekanismDataComponents.TRANSPORTER_TIER.get(), ItemTooltipUtils.createComponentAppender(TRANSPORTER_TIER));
        event.registerComponentAppenderAfter(INDUCTION_PROVIDER_TIER, MekanismDataComponents.INDUCTION_PROVIDER_TIER.get(), ItemTooltipUtils.createComponentAppender(INDUCTION_PROVIDER_TIER));
        event.registerComponentAppenderAfter(INDUCTION_CELL_TIER, MekanismDataComponents.INDUCTION_CELL_TIER.get(), ItemTooltipUtils.createComponentAppender(INDUCTION_CELL_TIER));
        event.registerComponentAppenderAfter(ENERGY_CUBE_TIER, MekanismDataComponents.ENERGY_CUBE_TIER.get(), ItemTooltipUtils.createComponentAppender(ENERGY_CUBE_TIER));
        event.registerComponentAppenderAfter(WASTE_BARREL_TIER, MekanismDataComponents.WASTE_DECAY.get(), ItemTooltipUtils.createComponentAppender(WASTE_BARREL_TIER));
        event.registerComponentAppenderAfter(CHEMICAL_TANK_TIER, MekanismDataComponents.CHEMICAL_TANK_TIER.get(), ItemTooltipUtils.createComponentAppender(CHEMICAL_TANK_TIER));
        event.registerComponentAppenderAfter(FLUID_TANK_TIER, MekanismDataComponents.FLUID_TANK_TIER.get(), ItemTooltipUtils.createComponentAppender(FLUID_TANK_TIER));
        event.registerComponentAppenderAfter(BIN_TIER, MekanismDataComponents.BIN_TIER.get(), ItemTooltipUtils.createComponentAppender(BIN_TIER));
    }
}
