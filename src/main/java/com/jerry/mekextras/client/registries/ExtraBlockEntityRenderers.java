package com.jerry.mekextras.client.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.client.render.tileentity.RenderExtraBin;
import com.jerry.mekextras.client.render.tileentity.RenderExtraEnergyCube;
import com.jerry.mekextras.client.render.tileentity.RenderExtraFluidTank;
import com.jerry.mekextras.common.registries.ExtraTileEntityTypes;
import com.jerry.mekextras.common.tile.TileEntityExtraBin;
import com.jerry.mekextras.common.tile.TileEntityExtraEnergyCube;
import com.jerry.mekextras.common.tile.TileEntityExtraFluidTank;

import mekanism.client.registration.BlockEntityRendererDeferredRegister;
import mekanism.client.render.tileentity.RenderBin.BinRenderState;
import mekanism.client.render.tileentity.RenderEnergyCube.EnergyCubeRenderState;
import mekanism.client.render.tileentity.RenderFluidTank.FluidTankRenderState;
import mekanism.client.render.transmitter.RenderLogisticalTransporter;
import mekanism.client.render.transmitter.RenderMechanicalPipe;
import mekanism.client.render.transmitter.RenderPressurizedTube;
import mekanism.client.render.transmitter.RenderThermodynamicConductor;
import mekanism.client.render.transmitter.RenderUniversalCable;
import mekanism.client.render.transmitter.TransmitterRenderState;
import mekanism.client.render.transmitter.TransmitterRenderState.PipeRenderState;
import mekanism.client.render.transmitter.TransmitterRenderState.TransporterRenderState;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.tile.transmitter.TileEntityLogisticalTransporterBase;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;
import mekanism.common.tile.transmitter.TileEntityPressurizedTube;
import mekanism.common.tile.transmitter.TileEntityThermodynamicConductor;
import mekanism.common.tile.transmitter.TileEntityUniversalCable;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class ExtraBlockEntityRenderers {

    private ExtraBlockEntityRenderers() {}

    public static final BlockEntityRendererDeferredRegister RENDERERS = new BlockEntityRendererDeferredRegister(MekanismExtras.MOD_ID);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraBin, BinRenderState>> ABSOLUTE_BIN = RENDERERS.register(ExtraTileEntityTypes.ABSOLUTE_BIN, RenderExtraBin::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraBin, BinRenderState>> SUPREME_BIN = RENDERERS.register(ExtraTileEntityTypes.SUPREME_BIN, RenderExtraBin::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraBin, BinRenderState>> COSMIC_BIN = RENDERERS.register(ExtraTileEntityTypes.COSMIC_BIN, RenderExtraBin::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraBin, BinRenderState>> INFINITE_BIN = RENDERERS.register(ExtraTileEntityTypes.INFINITE_BIN, RenderExtraBin::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraEnergyCube, EnergyCubeRenderState>> ABSOLUTE_ENERGY_CUBE = RENDERERS.registerSimple(ExtraTileEntityTypes.ABSOLUTE_ENERGY_CUBE, RenderExtraEnergyCube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraEnergyCube, EnergyCubeRenderState>> SUPREME_ENERGY_CUBE = RENDERERS.registerSimple(ExtraTileEntityTypes.SUPREME_ENERGY_CUBE, RenderExtraEnergyCube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraEnergyCube, EnergyCubeRenderState>> COSMIC_ENERGY_CUBE = RENDERERS.registerSimple(ExtraTileEntityTypes.COSMIC_ENERGY_CUBE, RenderExtraEnergyCube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraEnergyCube, EnergyCubeRenderState>> INFINITE_ENERGY_CUBE = RENDERERS.registerSimple(ExtraTileEntityTypes.INFINITE_ENERGY_CUBE, RenderExtraEnergyCube::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraFluidTank, FluidTankRenderState>> ABSOLUTE_FLUID_TANK = RENDERERS.registerSimple(ExtraTileEntityTypes.ABSOLUTE_FLUID_TANK, RenderExtraFluidTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraFluidTank, FluidTankRenderState>> SUPREME_FLUID_TANK = RENDERERS.registerSimple(ExtraTileEntityTypes.SUPREME_FLUID_TANK, RenderExtraFluidTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraFluidTank, FluidTankRenderState>> COSMIC_FLUID_TANK = RENDERERS.registerSimple(ExtraTileEntityTypes.COSMIC_FLUID_TANK, RenderExtraFluidTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityExtraFluidTank, FluidTankRenderState>> INFINITE_FLUID_TANK = RENDERERS.registerSimple(ExtraTileEntityTypes.INFINITE_FLUID_TANK, RenderExtraFluidTank::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> ABSOLUTE_LOGISTICAL_TRANSPORTER = RENDERERS.register(ExtraTileEntityTypes.ABSOLUTE_LOGISTICAL_TRANSPORTER, RenderLogisticalTransporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> SUPREME_LOGISTICAL_TRANSPORTER = RENDERERS.register(ExtraTileEntityTypes.SUPREME_LOGISTICAL_TRANSPORTER, RenderLogisticalTransporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> COSMIC_LOGISTICAL_TRANSPORTER = RENDERERS.register(ExtraTileEntityTypes.COSMIC_LOGISTICAL_TRANSPORTER, RenderLogisticalTransporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> INFINITE_LOGISTICAL_TRANSPORTER = RENDERERS.register(ExtraTileEntityTypes.INFINITE_LOGISTICAL_TRANSPORTER, RenderLogisticalTransporter::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityMechanicalPipe, PipeRenderState>> ABSOLUTE_MECHANICAL_PIPE = RENDERERS.registerSimple(ExtraTileEntityTypes.ABSOLUTE_MECHANICAL_PIPE, RenderMechanicalPipe::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityMechanicalPipe, PipeRenderState>> SUPREME_MECHANICAL_PIPE = RENDERERS.registerSimple(ExtraTileEntityTypes.SUPREME_MECHANICAL_PIPE, RenderMechanicalPipe::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityMechanicalPipe, PipeRenderState>> COSMIC_MECHANICAL_PIPE = RENDERERS.registerSimple(ExtraTileEntityTypes.COSMIC_MECHANICAL_PIPE, RenderMechanicalPipe::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityMechanicalPipe, PipeRenderState>> INFINITE_MECHANICAL_PIPE = RENDERERS.registerSimple(ExtraTileEntityTypes.INFINITE_MECHANICAL_PIPE, RenderMechanicalPipe::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPressurizedTube, TransmitterRenderState>> ABSOLUTE_PRESSURIZED_TUBE = RENDERERS.registerSimple(ExtraTileEntityTypes.ABSOLUTE_PRESSURIZED_TUBE, RenderPressurizedTube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPressurizedTube, TransmitterRenderState>> SUPREME_PRESSURIZED_TUBE = RENDERERS.registerSimple(ExtraTileEntityTypes.SUPREME_PRESSURIZED_TUBE, RenderPressurizedTube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPressurizedTube, TransmitterRenderState>> COSMIC_PRESSURIZED_TUBE = RENDERERS.registerSimple(ExtraTileEntityTypes.COSMIC_PRESSURIZED_TUBE, RenderPressurizedTube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPressurizedTube, TransmitterRenderState>> INFINITE_PRESSURIZED_TUBE = RENDERERS.registerSimple(ExtraTileEntityTypes.INFINITE_PRESSURIZED_TUBE, RenderPressurizedTube::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityUniversalCable, TransmitterRenderState>> ABSOLUTE_UNIVERSAL_CABLE = RENDERERS.registerSimple(ExtraTileEntityTypes.ABSOLUTE_UNIVERSAL_CABLE, RenderUniversalCable::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityUniversalCable, TransmitterRenderState>> SUPREME_UNIVERSAL_CABLE = RENDERERS.registerSimple(ExtraTileEntityTypes.SUPREME_UNIVERSAL_CABLE, RenderUniversalCable::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityUniversalCable, TransmitterRenderState>> COSMIC_UNIVERSAL_CABLE = RENDERERS.registerSimple(ExtraTileEntityTypes.COSMIC_UNIVERSAL_CABLE, RenderUniversalCable::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityUniversalCable, TransmitterRenderState>> INFINITE_UNIVERSAL_CABLE = RENDERERS.registerSimple(ExtraTileEntityTypes.INFINITE_UNIVERSAL_CABLE, RenderUniversalCable::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermodynamicConductor, TransmitterRenderState>> ABSOLUTE_THERMODYNAMIC_CONDUCTOR = RENDERERS.registerSimple(ExtraTileEntityTypes.ABSOLUTE_THERMODYNAMIC_CONDUCTOR, RenderThermodynamicConductor::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermodynamicConductor, TransmitterRenderState>> SUPREME_THERMODYNAMIC_CONDUCTOR = RENDERERS.registerSimple(ExtraTileEntityTypes.SUPREME_THERMODYNAMIC_CONDUCTOR, RenderThermodynamicConductor::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermodynamicConductor, TransmitterRenderState>> COSMIC_THERMODYNAMIC_CONDUCTOR = RENDERERS.registerSimple(ExtraTileEntityTypes.COSMIC_THERMODYNAMIC_CONDUCTOR, RenderThermodynamicConductor::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermodynamicConductor, TransmitterRenderState>> INFINITE_THERMODYNAMIC_CONDUCTOR = RENDERERS.registerSimple(ExtraTileEntityTypes.INFINITE_THERMODYNAMIC_CONDUCTOR, RenderThermodynamicConductor::new);
}
