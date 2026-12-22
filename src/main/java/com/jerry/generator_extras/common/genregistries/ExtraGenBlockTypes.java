package com.jerry.generator_extras.common.genregistries;

import com.jerry.generator_extras.common.ExtraGenLang;
import com.jerry.generator_extras.common.tile.TileEntityLeadCoatedGlass;
import com.jerry.generator_extras.common.tile.naquadah.*;

import mekanism.common.block.attribute.AttributeMultiblock;
import mekanism.common.block.attribute.Attributes;
import mekanism.common.block.attribute.Attributes.AttributeMobSpawn;
import mekanism.common.block.attribute.Attributes.AttributeRedstoneEmitter;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.content.blocktype.BlockTypeTile.BlockTileBuilder;
import mekanism.generators.common.GeneratorsLang;
import mekanism.generators.common.registries.GeneratorsSounds;

public class ExtraGenBlockTypes {

    ///////////////////////////////////////////////////////////////////////////
    // Naquadah Reactor
    ///////////////////////////////////////////////////////////////////////////

    // Naquadah Reactor Controller
    public static final BlockTypeTile<TileEntityNaquadahReactorController> NAQUADAH_REACTOR_CONTROLLER = BlockTileBuilder
            .createBlock(() -> ExtraGenTileEntityTypes.NAQUADAH_REACTOR_CONTROLLER, ExtraGenLang.DESCRIPTION_NAQUADAH_REACTOR_CONTROLLER)
            .withGui(() -> ExtraGenContainerTypes.NAQUADAH_REACTOR_CONTROLLER, ExtraGenLang.NAQUADAH_REACTOR)
            .withSound(GeneratorsSounds.FUSION_REACTOR)
            .with(Attributes.ACTIVE, Attributes.INVENTORY)
            .externalMultiblock()
            .build();
    // Naquadah Reactor Port
    public static final BlockTypeTile<TileEntityNaquadahReactorPort> NAQUADAH_REACTOR_PORT = BlockTileBuilder
            .createBlock(() -> ExtraGenTileEntityTypes.NAQUADAH_REACTOR_PORT, ExtraGenLang.DESCRIPTION_NAQUADAH_REACTOR_PORT)
            .with(Attributes.ACTIVE)
            .externalMultiblock()
            .withComputerSupport("naquadahReactorPort")
            .build();
    // Collider Casing
    public static final BlockTypeTile<TileEntityNaquadahReactorCasing> NAQUADAH_REACTOR_CASING = BlockTileBuilder
            .createBlock(() -> ExtraGenTileEntityTypes.NAQUADAH_REACTOR_CASING, ExtraGenLang.DESCRIPTION_NAQUADAH_REACTOR_FRAME)
            .externalMultiblock()
            .build();
    // Naquadah Reactor Logic Adapter
    public static final BlockTypeTile<TileEntityNaquadahReactorLogicAdapter> NAQUADAH_REACTOR_LOGIC_ADAPTER = BlockTileBuilder
            .createBlock(() -> ExtraGenTileEntityTypes.NAQUADAH_REACTOR_LOGIC_ADAPTER, GeneratorsLang.DESCRIPTION_FUSION_REACTOR_LOGIC_ADAPTER)
            .withGui(() -> ExtraGenContainerTypes.NAQUADAH_REACTOR_LOGIC_ADAPTER)
            .with(new AttributeRedstoneEmitter<>(TileEntityNaquadahReactorLogicAdapter::getRedstoneLevel))
            .externalMultiblock()
            .withComputerSupport("naquadahReactorLogicAdapter")
            .build();
    // Reactor Glass
    public static final BlockTypeTile<TileEntityLeadCoatedGlass> LEAD_COATED_GLASS = BlockTileBuilder
            .createBlock(() -> ExtraGenTileEntityTypes.LEAD_COATED_GLASS, ExtraGenLang.DESCRIPTION_LEAD_COATED_GLASS)
            .with(AttributeMultiblock.STRUCTURAL, AttributeMobSpawn.NEVER)
            .build();
    // Laser Focus Matrix
    public static final BlockTypeTile<TileEntityLeadCoatedLaserFocusMatrix> LEAD_COATED_LASER_FOCUS_MATRIX = BlockTileBuilder
            .createBlock(() -> ExtraGenTileEntityTypes.LEAD_COATED_LASER_FOCUS_MATRIX, ExtraGenLang.DESCRIPTION_LEAD_COATED_LASER_FOCUS_MATRIX)
            .with(AttributeMultiblock.EXTERNAL, AttributeMobSpawn.NEVER)
            .build();
}
