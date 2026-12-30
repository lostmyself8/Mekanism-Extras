package com.jerry.genextras.common.registries;

import com.jerry.genextras.common.GenExtraLang;
import com.jerry.genextras.common.tile.naquadah.*;

import mekanism.common.block.attribute.AttributeMultiblock;
import mekanism.common.block.attribute.Attributes;
import mekanism.common.block.attribute.Attributes.AttributeMobSpawn;
import mekanism.common.block.attribute.Attributes.AttributeRedstoneEmitter;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.content.blocktype.BlockTypeTile.BlockTileBuilder;
import mekanism.generators.common.GeneratorsLang;
import mekanism.generators.common.registries.GeneratorsSounds;

public class GenExtraBlockTypes {

    private GenExtraBlockTypes() {}

    // Naquadah Reactor Controller
    public static final BlockTypeTile<TileEntityNaquadahReactorController> NAQUADAH_REACTOR_CONTROLLER = BlockTileBuilder
            .createBlock(() -> GenExtraTileEntityTypes.NAQUADAH_REACTOR_CONTROLLER, GenExtraLang.DESCRIPTION_NAQUADAH_REACTOR_CONTROLLER)
            .withGui(() -> GenExtraContainerTypes.NAQUADAH_REACTOR_CONTROLLER, GenExtraLang.NAQUADAH_REACTOR)
            .withSound(GeneratorsSounds.FUSION_REACTOR)
            .with(Attributes.ACTIVE, Attributes.INVENTORY)
            .externalMultiblock()
            .build();
    // Naquadah Reactor Casing
    public static final BlockTypeTile<TileEntityNaquadahReactorCasing> NAQUADAH_REACTOR_CASING = BlockTileBuilder
            .createBlock(() -> GenExtraTileEntityTypes.NAQUADAH_REACTOR_CASING, GenExtraLang.DESCRIPTION_NAQUADAH_REACTOR_CASING)
            .externalMultiblock()
            .build();
    // Naquadah Reactor Port
    public static final BlockTypeTile<TileEntityNaquadahReactorPort> NAQUADAH_REACTOR_PORT = BlockTileBuilder
            .createBlock(() -> GenExtraTileEntityTypes.NAQUADAH_REACTOR_PORT, GenExtraLang.DESCRIPTION_NAQUADAH_REACTOR_PORT)
            .with(Attributes.ACTIVE)
            .externalMultiblock()
            .withComputerSupport("naquadahReactorPort")
            .build();
    // Naquadah Reactor Logic Adapter
    public static final BlockTypeTile<TileEntityNaquadahReactorLogicAdapter> NAQUADAH_REACTOR_LOGIC_ADAPTER = BlockTileBuilder
            .createBlock(() -> GenExtraTileEntityTypes.NAQUADAH_REACTOR_LOGIC_ADAPTER, GeneratorsLang.DESCRIPTION_FUSION_REACTOR_LOGIC_ADAPTER)
            .withGui(() -> GenExtraContainerTypes.NAQUADAH_REACTOR_LOGIC_ADAPTER)
            .with(new AttributeRedstoneEmitter<>(TileEntityNaquadahReactorLogicAdapter::getRedstoneLevel))
            .externalMultiblock()
            .withComputerSupport("naquadahReactorLogicAdapter")
            .build();
    // Lead Coated Laser Focus Matrix
    public static final BlockTypeTile<TileEntityLeadCoatedLaserFocusMatrix> LEAD_COATED_LASER_FOCUS_MATRIX = BlockTileBuilder
            .createBlock(() -> GenExtraTileEntityTypes.LEAD_COATED_LASER_FOCUS_MATRIX, GeneratorsLang.DESCRIPTION_LASER_FOCUS_MATRIX)
            .with(AttributeMultiblock.EXTERNAL, AttributeMobSpawn.NEVER)
            .build();
}
