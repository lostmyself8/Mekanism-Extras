package com.jerry.mekextras.client.events;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.block.attribute.ExtraAttribute;
import com.jerry.mekextras.common.registries.ExtraBlocks;
import com.jerry.mekextras.common.registries.ExtraFluids;
import com.jerry.mekextras.common.tier.ExtraEnergyCubeTier;
import com.jerry.mekextras.common.tier.ExtraFluidTankTier;
import com.jerry.mekextras.common.tier.TierColor;

import com.jerry.genextras.common.registries.GenExtraBlocks;
import com.jerry.genextras.common.registries.GenExtraFluids;

import mekanism.client.ClientRegistrationUtil;
import mekanism.client.render.item.GenericBarDecorator;
import mekanism.client.render.item.TransmitterTypeDecorator;
import mekanism.common.tile.transmitter.LogisticalTransporterBlockTintSource;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.BlockTintSources;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Objects;

@EventBusSubscriber(modid = MekanismExtras.MOD_ID, value = Dist.CLIENT)
public class ClientRegistration {

    @SubscribeEvent
    public static void init(FMLClientSetupEvent event) {
        NeoForge.EVENT_BUS.register(new ClientTick());
    }

    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        ClientRegistrationUtil.registerFluidModels(event, ExtraFluids.EXTRA_FLUIDS);
        if (MekanismExtras.hooks.mekanismGenerators.isLoaded()) {
            ClientRegistrationUtil.registerFluidModels(event, GenExtraFluids.GEN_EXTRA_FLUIDS);
        }
    }

    @SubscribeEvent
    public static void registerBlockColorHandlers(BlockTintSources event) {
        ClientRegistrationUtil.registerBlockColorHandler(event, state -> TierColor.getPackedColor(Objects.requireNonNull(ExtraAttribute.getAdvancedTier(state.getBlock(), ExtraFluidTankTier.class))),
                ExtraBlocks.ABSOLUTE_FLUID_TANK, ExtraBlocks.SUPREME_FLUID_TANK, ExtraBlocks.COSMIC_FLUID_TANK, ExtraBlocks.INFINITE_FLUID_TANK);
        ClientRegistrationUtil.registerBlockColorHandler(event, state -> TierColor.getPackedColor(Objects.requireNonNull(ExtraAttribute.getAdvancedTier(state.getBlock(), ExtraEnergyCubeTier.class))),
                ExtraBlocks.ABSOLUTE_ENERGY_CUBE, ExtraBlocks.SUPREME_ENERGY_CUBE, ExtraBlocks.COSMIC_ENERGY_CUBE, ExtraBlocks.INFINITE_ENERGY_CUBE);
        ClientRegistrationUtil.registerBlockColorHandler(event, LogisticalTransporterBlockTintSource.INSTANCE,
                ExtraBlocks.ABSOLUTE_LOGISTICAL_TRANSPORTER, ExtraBlocks.SUPREME_LOGISTICAL_TRANSPORTER, ExtraBlocks.COSMIC_LOGISTICAL_TRANSPORTER,
                ExtraBlocks.INFINITE_LOGISTICAL_TRANSPORTER);
    }

    @SubscribeEvent
    public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        ClientRegistrationUtil.registerDecorators(event, GenericBarDecorator.builder().vertical().showChemical().build(),
                ExtraBlocks.ABSOLUTE_CHEMICAL_TANK, ExtraBlocks.SUPREME_CHEMICAL_TANK, ExtraBlocks.COSMIC_CHEMICAL_TANK, ExtraBlocks.INFINITE_CHEMICAL_TANK);
        ClientRegistrationUtil.registerDecorators(event, GenericBarDecorator.builder().vertical().showEnergy().build(),
                ExtraBlocks.ABSOLUTE_ENERGY_CUBE, ExtraBlocks.SUPREME_ENERGY_CUBE, ExtraBlocks.COSMIC_ENERGY_CUBE, ExtraBlocks.INFINITE_ENERGY_CUBE);
        TransmitterTypeDecorator.registerDecorators(event, ExtraBlocks.ABSOLUTE_PRESSURIZED_TUBE, ExtraBlocks.SUPREME_PRESSURIZED_TUBE,
                ExtraBlocks.COSMIC_PRESSURIZED_TUBE, ExtraBlocks.INFINITE_PRESSURIZED_TUBE, ExtraBlocks.ABSOLUTE_THERMODYNAMIC_CONDUCTOR,
                ExtraBlocks.SUPREME_THERMODYNAMIC_CONDUCTOR, ExtraBlocks.COSMIC_THERMODYNAMIC_CONDUCTOR, ExtraBlocks.INFINITE_THERMODYNAMIC_CONDUCTOR,
                ExtraBlocks.ABSOLUTE_UNIVERSAL_CABLE, ExtraBlocks.SUPREME_UNIVERSAL_CABLE, ExtraBlocks.COSMIC_UNIVERSAL_CABLE, ExtraBlocks.INFINITE_UNIVERSAL_CABLE);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        ClientRegistrationUtil.registerBlockExtensions(event, ExtraBlocks.EXTRA_BLOCKS);
        ClientRegistrationUtil.registerFluidExtensions(event, ExtraFluids.EXTRA_FLUIDS);
        if (MekanismExtras.hooks.mekanismGenerators.isLoaded()) {
            ClientRegistrationUtil.registerBlockExtensions(event, GenExtraBlocks.GEN_EXTRA_BLOCKS);
            ClientRegistrationUtil.registerFluidExtensions(event, GenExtraFluids.GEN_EXTRA_FLUIDS);
        }
    }
}
