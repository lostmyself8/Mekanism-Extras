package com.jerry.mekextras.common.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.api.tier.IAdvancedTier;
import com.jerry.mekextras.common.attachments.containers.chemical.ExtraComponentBackedChemicalTankTank;
import com.jerry.mekextras.common.attachments.containers.energy.ExtraComponentBackedEnergyCubeContainer;
import com.jerry.mekextras.common.attachments.containers.fluid.ExtraComponentBackedFluidTankFluidTank;
import com.jerry.mekextras.common.attachments.containers.item.ExtraComponentBackedBinInventorySlot;
import com.jerry.mekextras.common.block.BlockExtraEnergyCube;
import com.jerry.mekextras.common.block.BlockExtraOre;
import com.jerry.mekextras.common.block.BlockLargeCapRadioactiveWasteBarrel;
import com.jerry.mekextras.common.block.attribute.ExtraAttributeTier;
import com.jerry.mekextras.common.block.basic.BlockExtraBin;
import com.jerry.mekextras.common.block.basic.BlockExtraFluidTank;
import com.jerry.mekextras.common.block.prefab.BlockExtraFactoryMachine.BlockExtraFactory;
import com.jerry.mekextras.common.config.ExtraConfig;
import com.jerry.mekextras.common.content.blocktype.ExtraFactory;
import com.jerry.mekextras.common.item.block.ItemBlockExtraBin;
import com.jerry.mekextras.common.item.block.ItemBlockExtraEnergyCube;
import com.jerry.mekextras.common.item.block.machine.ItemBlockExtraFluidTank;
import com.jerry.mekextras.common.resource.BlockExtraResourceInfo;
import com.jerry.mekextras.common.resource.ExtrasResource;
import com.jerry.mekextras.common.resource.ore.ExtraOreType;
import com.jerry.mekextras.common.tier.*;
import com.jerry.mekextras.common.tier.transmitter.*;
import com.jerry.mekextras.common.tile.*;
import com.jerry.mekextras.common.tile.factory.TileEntityExtraFactory;
import com.jerry.mekextras.common.tile.machine.TileEntityAdvancedElectricPump;
import com.jerry.mekextras.common.tile.multiblock.TileEntityExtraInductionCell;
import com.jerry.mekextras.common.tile.multiblock.TileEntityExtraInductionProvider;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionCasing;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionPort;
import com.jerry.mekextras.common.tile.transmitter.TileEntityExtraLogisticalTransporter;
import com.jerry.mekextras.common.tile.transmitter.TileEntityExtraMechanicalPipe;
import com.jerry.mekextras.common.tile.transmitter.TileEntityExtraPressurizedTube;
import com.jerry.mekextras.common.tile.transmitter.TileEntityExtraThermodynamicConductor;
import com.jerry.mekextras.common.tile.transmitter.TileEntityExtraUniversalCable;

import mekanism.common.block.BlockOre;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.prefab.BlockBasicMultiblock;
import mekanism.common.block.prefab.BlockTile;
import mekanism.common.block.prefab.BlockTile.BlockTileModel;
import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.block.transmitter.BlockLargeTransmitter;
import mekanism.common.block.transmitter.BlockSmallTransmitter;
import mekanism.common.component.component.AttachedEjector;
import mekanism.common.component.component.AttachedSideConfig;
import mekanism.common.component.containers.chemical.ChemicalTanksBuilder;
import mekanism.common.component.containers.energy.EnergyContainerBuilder;
import mekanism.common.component.containers.fluid.FluidTanksBuilder;
import mekanism.common.component.containers.item.ItemSlotsBuilder;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.config.MekanismConfig;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.item.block.MekanismBlockItem;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.DoubleItem;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.ItemChemical;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.resource.BlockResourceInfo;
import mekanism.common.resource.IResource;
import mekanism.common.resource.ore.OreBlockType;
import mekanism.common.resource.ore.OreType;
import mekanism.common.tier.CableTier;
import mekanism.common.tier.ConductorTier;
import mekanism.common.tier.PipeTier;
import mekanism.common.tier.TransporterTier;
import mekanism.common.tier.TubeTier;
import mekanism.common.tile.TileEntityChemicalTank.GasMode;
import mekanism.common.tile.machine.TileEntityMetallurgicInfuser;
import mekanism.common.tile.prefab.TileEntityAdvancedElectricMachine;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.transfer.item.ItemResource;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

public class ExtraBlocks {

    public static final BlockDeferredRegister EXTRA_BLOCKS = new BlockDeferredRegister(MekanismExtras.MOD_ID);

    public static final Map<IResource, BlockRegistryObject<?, ?>> PROCESSED_RESOURCE_BLOCKS = new LinkedHashMap<>();
    public static final Map<OreType, OreBlockType> ORES = new LinkedHashMap<>();

    private static final Table<ExtraFactoryTier, FactoryType, BlockRegistryObject<BlockExtraFactory<?>, MekanismBlockItem>> FACTORIES = HashBasedTable.create();

    static {
        // factories
        for (ExtraFactoryTier tier : ExtraFactoryTier.VALUES) {
            for (FactoryType type : FactoryType.VALUES) {
                // Evolved Mekanism reserves its alloying factory type.
                // if (MekanismExtras.hooks.evolvedMekanism.isLoaded() && type == EMFactoryType.ALLOYING) {
                // continue;
                // }
                FACTORIES.put(tier, type, registerFactory(ExtraBlockTypes.getAdvancedFactory(tier, type)));
            }
        }
        // resource blocks
        for (ExtrasResource resource : ExtrasResource.VALUES) {
            if (resource.getResourceBlockInfo() != null) {
                PROCESSED_RESOURCE_BLOCKS.put(resource, registerResourceBlock(resource.getResourceBlockInfo()));
            }
            BlockExtraResourceInfo rawResource = resource.getRawResourceBlockInfo();
            if (rawResource != null) {
                PROCESSED_RESOURCE_BLOCKS.put(rawResource, registerResourceBlock(rawResource));
            }
        }
        // ores
        for (OreType ore : OreType.VALUES) {
            if (ore == ExtraOreType.NAQUADAH) {
                OreBlockType blocks = registerOre(ore);
                ORES.put(ore, blocks);
                MekanismBlocks.ORES.put(ore, blocks);
            }
        }
    }

    private static <BLOCK extends Block, ITEM extends BlockItem> BlockRegistryObject<BLOCK, ITEM> registerTieredBlock(BlockType type, String suffix,
                                                                                                                      Function<Properties, ? extends BLOCK> blockCreator, BiFunction<BLOCK, Item.Properties, ITEM> itemCreator) {
        return registerTieredBlock(type.getOrThrow(ExtraAttributeTier.class).tier(), suffix, blockCreator, itemCreator);
    }

    private static <BLOCK extends Block, ITEM extends BlockItem> BlockRegistryObject<BLOCK, ITEM> registerTieredBlock(IAdvancedTier tier, String suffix,
                                                                                                                      Function<Properties, ? extends BLOCK> blockCreator, BiFunction<BLOCK, Item.Properties, ITEM> itemCreator) {
        return EXTRA_BLOCKS.register(tier.getAdvanceTier().getLowerName() + suffix, blockCreator, itemCreator)
                .forItemHolder(holder -> holder.setNameColor(tier.getAdvanceTier().getTextColor()));
    }

    public static final BlockRegistryObject<BlockExtraBin, ItemBlockExtraBin> ABSOLUTE_BIN = registerBin(ExtraBlockTypes.ABSOLUTE_BIN);
    public static final BlockRegistryObject<BlockExtraBin, ItemBlockExtraBin> SUPREME_BIN = registerBin(ExtraBlockTypes.SUPREME_BIN);
    public static final BlockRegistryObject<BlockExtraBin, ItemBlockExtraBin> COSMIC_BIN = registerBin(ExtraBlockTypes.COSMIC_BIN);
    public static final BlockRegistryObject<BlockExtraBin, ItemBlockExtraBin> INFINITE_BIN = registerBin(ExtraBlockTypes.INFINITE_BIN);

    public static final BlockRegistryObject<BlockBasicMultiblock<TileEntityReinforcedInductionCasing>, BlockItem> REINFORCED_INDUCTION_CASING = EXTRA_BLOCKS.register("reinforced_induction_casing", properties -> new BlockBasicMultiblock<>(ExtraBlockTypes.REINFORCED_INDUCTION_CASING, BlockBasicMultiblock.defaultProperties(properties).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final BlockRegistryObject<BlockBasicMultiblock<TileEntityReinforcedInductionPort>, BlockItem> REINFORCED_INDUCTION_PORT = EXTRA_BLOCKS.register("reinforced_induction_port", properties -> new BlockBasicMultiblock<>(ExtraBlockTypes.REINFORCED_INDUCTION_PORT, BlockBasicMultiblock.defaultProperties(properties).mapColor(MapColor.COLOR_LIGHT_GRAY)));

    public static final BlockRegistryObject<BlockTile<TileEntityExtraInductionCell, BlockTypeTile<TileEntityExtraInductionCell>>, BlockItem> ABSOLUTE_INDUCTION_CELL = registerInductionCell(ExtraBlockTypes.ABSOLUTE_INDUCTION_CELL);
    public static final BlockRegistryObject<BlockTile<TileEntityExtraInductionCell, BlockTypeTile<TileEntityExtraInductionCell>>, BlockItem> SUPREME_INDUCTION_CELL = registerInductionCell(ExtraBlockTypes.SUPREME_INDUCTION_CELL);
    public static final BlockRegistryObject<BlockTile<TileEntityExtraInductionCell, BlockTypeTile<TileEntityExtraInductionCell>>, BlockItem> COSMIC_INDUCTION_CELL = registerInductionCell(ExtraBlockTypes.COSMIC_INDUCTION_CELL);
    public static final BlockRegistryObject<BlockTile<TileEntityExtraInductionCell, BlockTypeTile<TileEntityExtraInductionCell>>, BlockItem> INFINITE_INDUCTION_CELL = registerInductionCell(ExtraBlockTypes.INFINITE_INDUCTION_CELL);

    public static final BlockRegistryObject<BlockTile<TileEntityExtraInductionProvider, BlockTypeTile<TileEntityExtraInductionProvider>>, BlockItem> ABSOLUTE_INDUCTION_PROVIDER = registerInductionProvider(ExtraBlockTypes.ABSOLUTE_INDUCTION_PROVIDER);
    public static final BlockRegistryObject<BlockTile<TileEntityExtraInductionProvider, BlockTypeTile<TileEntityExtraInductionProvider>>, BlockItem> SUPREME_INDUCTION_PROVIDER = registerInductionProvider(ExtraBlockTypes.SUPREME_INDUCTION_PROVIDER);
    public static final BlockRegistryObject<BlockTile<TileEntityExtraInductionProvider, BlockTypeTile<TileEntityExtraInductionProvider>>, BlockItem> COSMIC_INDUCTION_PROVIDER = registerInductionProvider(ExtraBlockTypes.COSMIC_INDUCTION_PROVIDER);
    public static final BlockRegistryObject<BlockTile<TileEntityExtraInductionProvider, BlockTypeTile<TileEntityExtraInductionProvider>>, BlockItem> INFINITE_INDUCTION_PROVIDER = registerInductionProvider(ExtraBlockTypes.INFINITE_INDUCTION_PROVIDER);

    public static final BlockRegistryObject<BlockExtraEnergyCube, ItemBlockExtraEnergyCube> ABSOLUTE_ENERGY_CUBE = registerEnergyCube(ExtraBlockTypes.ABSOLUTE_ENERGY_CUBE);
    public static final BlockRegistryObject<BlockExtraEnergyCube, ItemBlockExtraEnergyCube> SUPREME_ENERGY_CUBE = registerEnergyCube(ExtraBlockTypes.SUPREME_ENERGY_CUBE);
    public static final BlockRegistryObject<BlockExtraEnergyCube, ItemBlockExtraEnergyCube> COSMIC_ENERGY_CUBE = registerEnergyCube(ExtraBlockTypes.COSMIC_ENERGY_CUBE);
    public static final BlockRegistryObject<BlockExtraEnergyCube, ItemBlockExtraEnergyCube> INFINITE_ENERGY_CUBE = registerEnergyCube(ExtraBlockTypes.INFINITE_ENERGY_CUBE);

    public static final BlockRegistryObject<BlockExtraFluidTank, ItemBlockExtraFluidTank> ABSOLUTE_FLUID_TANK = registerFluidTank(ExtraBlockTypes.ABSOLUTE_FLUID_TANK);
    public static final BlockRegistryObject<BlockExtraFluidTank, ItemBlockExtraFluidTank> SUPREME_FLUID_TANK = registerFluidTank(ExtraBlockTypes.SUPREME_FLUID_TANK);
    public static final BlockRegistryObject<BlockExtraFluidTank, ItemBlockExtraFluidTank> COSMIC_FLUID_TANK = registerFluidTank(ExtraBlockTypes.COSMIC_FLUID_TANK);
    public static final BlockRegistryObject<BlockExtraFluidTank, ItemBlockExtraFluidTank> INFINITE_FLUID_TANK = registerFluidTank(ExtraBlockTypes.INFINITE_FLUID_TANK);

    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraUniversalCable>, BlockItem> ABSOLUTE_UNIVERSAL_CABLE = registerUniversalCable(ExtraBlockTypes.ABSOLUTE_UNIVERSAL_CABLE);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraUniversalCable>, BlockItem> SUPREME_UNIVERSAL_CABLE = registerUniversalCable(ExtraBlockTypes.SUPREME_UNIVERSAL_CABLE);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraUniversalCable>, BlockItem> COSMIC_UNIVERSAL_CABLE = registerUniversalCable(ExtraBlockTypes.COSMIC_UNIVERSAL_CABLE);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraUniversalCable>, BlockItem> INFINITE_UNIVERSAL_CABLE = registerUniversalCable(ExtraBlockTypes.INFINITE_UNIVERSAL_CABLE);

    public static final BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraMechanicalPipe>, BlockItem> ABSOLUTE_MECHANICAL_PIPE = registerMechanicalPipe(ExtraBlockTypes.ABSOLUTE_MECHANICAL_PIPE);
    public static final BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraMechanicalPipe>, BlockItem> SUPREME_MECHANICAL_PIPE = registerMechanicalPipe(ExtraBlockTypes.SUPREME_MECHANICAL_PIPE);
    public static final BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraMechanicalPipe>, BlockItem> COSMIC_MECHANICAL_PIPE = registerMechanicalPipe(ExtraBlockTypes.COSMIC_MECHANICAL_PIPE);
    public static final BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraMechanicalPipe>, BlockItem> INFINITE_MECHANICAL_PIPE = registerMechanicalPipe(ExtraBlockTypes.INFINITE_MECHANICAL_PIPE);

    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraPressurizedTube>, BlockItem> ABSOLUTE_PRESSURIZED_TUBE = registerPressurizedTube(ExtraBlockTypes.ABSOLUTE_PRESSURIZED_TUBE);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraPressurizedTube>, BlockItem> SUPREME_PRESSURIZED_TUBE = registerPressurizedTube(ExtraBlockTypes.SUPREME_PRESSURIZED_TUBE);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraPressurizedTube>, BlockItem> COSMIC_PRESSURIZED_TUBE = registerPressurizedTube(ExtraBlockTypes.COSMIC_PRESSURIZED_TUBE);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraPressurizedTube>, BlockItem> INFINITE_PRESSURIZED_TUBE = registerPressurizedTube(ExtraBlockTypes.INFINITE_PRESSURIZED_TUBE);

    public static final BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraLogisticalTransporter>, BlockItem> ABSOLUTE_LOGISTICAL_TRANSPORTER = registerLogisticalTransporter(ExtraBlockTypes.ABSOLUTE_LOGISTICAL_TRANSPORTER);
    public static final BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraLogisticalTransporter>, BlockItem> SUPREME_LOGISTICAL_TRANSPORTER = registerLogisticalTransporter(ExtraBlockTypes.SUPREME_LOGISTICAL_TRANSPORTER);
    public static final BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraLogisticalTransporter>, BlockItem> COSMIC_LOGISTICAL_TRANSPORTER = registerLogisticalTransporter(ExtraBlockTypes.COSMIC_LOGISTICAL_TRANSPORTER);
    public static final BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraLogisticalTransporter>, BlockItem> INFINITE_LOGISTICAL_TRANSPORTER = registerLogisticalTransporter(ExtraBlockTypes.INFINITE_LOGISTICAL_TRANSPORTER);

    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraThermodynamicConductor>, BlockItem> ABSOLUTE_THERMODYNAMIC_CONDUCTOR = registerThermodynamicConductor(ExtraBlockTypes.ABSOLUTE_THERMODYNAMIC_CONDUCTOR);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraThermodynamicConductor>, BlockItem> SUPREME_THERMODYNAMIC_CONDUCTOR = registerThermodynamicConductor(ExtraBlockTypes.SUPREME_THERMODYNAMIC_CONDUCTOR);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraThermodynamicConductor>, BlockItem> COSMIC_THERMODYNAMIC_CONDUCTOR = registerThermodynamicConductor(ExtraBlockTypes.COSMIC_THERMODYNAMIC_CONDUCTOR);
    public static final BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraThermodynamicConductor>, BlockItem> INFINITE_THERMODYNAMIC_CONDUCTOR = registerThermodynamicConductor(ExtraBlockTypes.INFINITE_THERMODYNAMIC_CONDUCTOR);

    public static final BlockRegistryObject<BlockTileModel<TileEntityExtraChemicalTank, Machine<TileEntityExtraChemicalTank>>, MekanismBlockItem> ABSOLUTE_CHEMICAL_TANK = registerChemicalTank(ExtraBlockTypes.ABSOLUTE_CHEMICAL_TANK);
    public static final BlockRegistryObject<BlockTileModel<TileEntityExtraChemicalTank, Machine<TileEntityExtraChemicalTank>>, MekanismBlockItem> SUPREME_CHEMICAL_TANK = registerChemicalTank(ExtraBlockTypes.SUPREME_CHEMICAL_TANK);
    public static final BlockRegistryObject<BlockTileModel<TileEntityExtraChemicalTank, Machine<TileEntityExtraChemicalTank>>, MekanismBlockItem> COSMIC_CHEMICAL_TANK = registerChemicalTank(ExtraBlockTypes.COSMIC_CHEMICAL_TANK);
    public static final BlockRegistryObject<BlockTileModel<TileEntityExtraChemicalTank, Machine<TileEntityExtraChemicalTank>>, MekanismBlockItem> INFINITE_CHEMICAL_TANK = registerChemicalTank(ExtraBlockTypes.INFINITE_CHEMICAL_TANK);

    public static final BlockRegistryObject<BlockLargeCapRadioactiveWasteBarrel, BlockItem> ABSOLUTE_RADIOACTIVE_WASTE_BARREL = registryWasteBarrel(ExtraBlockTypes.ABSOLUTE_RADIOACTIVE_WASTE_BARREL);
    public static final BlockRegistryObject<BlockLargeCapRadioactiveWasteBarrel, BlockItem> SUPREME_RADIOACTIVE_WASTE_BARREL = registryWasteBarrel(ExtraBlockTypes.SUPREME_RADIOACTIVE_WASTE_BARREL);
    public static final BlockRegistryObject<BlockLargeCapRadioactiveWasteBarrel, BlockItem> COSMIC_RADIOACTIVE_WASTE_BARREL = registryWasteBarrel(ExtraBlockTypes.COSMIC_RADIOACTIVE_WASTE_BARREL);
    public static final BlockRegistryObject<BlockLargeCapRadioactiveWasteBarrel, BlockItem> INFINITE_RADIOACTIVE_WASTE_BARREL = registryWasteBarrel(ExtraBlockTypes.INFINITE_RADIOACTIVE_WASTE_BARREL);

    public static final BlockRegistryObject<BlockTileModel<TileEntityAdvancedElectricPump, Machine<TileEntityAdvancedElectricPump>>, MekanismBlockItem> ADVANCED_ELECTRIC_PUMP = EXTRA_BLOCKS.registerMekItem("advanced_electric_pump",
            properties -> new BlockTileModel<>(ExtraBlockTypes.ADVANCED_ELECTRIC_PUMP, BlockTile.defaultProperties(properties).mapColor(BlockResourceInfo.STEEL.getMapColor())))
            .forItemHolder(holder -> holder
                    .addAttachmentOnlyContainers(ContainerType.FLUID, () -> FluidTanksBuilder.builder()
                            .addBasic(TileEntityAdvancedElectricPump.MAX_FLUID)
                            .build())
                    .addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                            .addFluidDrainSlot(0)
                            .addOutput()
                            .addEnergy()
                            .build())
                    .addAttachedContainerCapabilities(ContainerType.ENERGY, () -> EnergyContainerBuilder.upgradeableUsageStorageCreator(ExtraBlockTypes.ADVANCED_ELECTRIC_PUMP, false),
                            ExtraConfig.extraUsageConfig, ExtraConfig.extraStorageConfig, MekanismConfig.gear));

    private static BlockRegistryObject<Block, BlockItem> registerResourceBlock(BlockExtraResourceInfo resource) {
        return EXTRA_BLOCKS.registerSimple("block_" + resource.getRegistrySuffix(), resource::modifyProperties, properties -> resource.modifyProperties(properties, null));
    }

    public static OreBlockType registerOre(OreType ore) {
        String name = ore.getResource().getRegistrySuffix() + "_ore";
        BlockRegistryObject<BlockOre, BlockItem> stoneOre = EXTRA_BLOCKS.register(name, properties -> new BlockExtraOre(ore,
                BlockStateHelper.applyLightLevelAdjustments(properties).strength(3, 3).requiresCorrectToolForDrops().mapColor(MapColor.STONE)
                        .instrument(NoteBlockInstrument.BASEDRUM)));
        BlockRegistryObject<BlockOre, BlockItem> endOre = EXTRA_BLOCKS.register("end_" + name, () -> Properties.ofFullCopy(stoneOre.value()),
                properties -> new BlockExtraOre(ore, properties.mapColor(MapColor.SAND).strength(3, 9)), BlockItem::new);
        return new OreBlockType(stoneOre, endOre);
    }

    private static BlockRegistryObject<BlockExtraBin, ItemBlockExtraBin> registerBin(BlockTypeTile<TileEntityExtraBin> type) {
        ExtraBinTier tier = (ExtraBinTier) type.getOrThrow(ExtraAttributeTier.class).tier();
        return registerTieredBlock(tier, "_bin", properties -> new BlockExtraBin(type, BlockTile.defaultProperties(properties).mapColor(tier.getAdvanceTier().getMapColor())), ItemBlockExtraBin::new)
                .forItemHolder(holder -> holder.addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                        .addSlot(ExtraComponentBackedBinInventorySlot::create)
                        .build()));
    }

    private static BlockRegistryObject<BlockTile<TileEntityExtraInductionCell, BlockTypeTile<TileEntityExtraInductionCell>>, BlockItem> registerInductionCell(BlockTypeTile<TileEntityExtraInductionCell> type) {
        ExtraInductionCellTier tier = (ExtraInductionCellTier) type.getOrThrow(ExtraAttributeTier.class).tier();
        return registerTieredBlock(tier, "_induction_cell", properties -> new BlockTile<>(type, BlockTile.defaultProperties(properties).mapColor(tier.getAdvanceTier().getMapColor())),
                (block, properties) -> new BlockItem(block, properties.component(ExtraDataComponents.INDUCTION_CELL_TIER, tier)))
                .forItemHolder(holder -> holder.addAttachmentOnlyContainers(ContainerType.ENERGY, () -> EnergyContainerBuilder.basicCreator(tier::getMaxEnergy)));
    }

    private static BlockRegistryObject<BlockTile<TileEntityExtraInductionProvider, BlockTypeTile<TileEntityExtraInductionProvider>>, BlockItem> registerInductionProvider(BlockTypeTile<TileEntityExtraInductionProvider> type) {
        ExtraInductionProviderTier tier = (ExtraInductionProviderTier) type.getOrThrow(ExtraAttributeTier.class).tier();
        return registerTieredBlock(tier, "_induction_provider", properties -> new BlockTile<>(type, BlockTile.defaultProperties(properties).mapColor(tier.getAdvanceTier().getMapColor())),
                (block, properties) -> new BlockItem(block, properties.component(ExtraDataComponents.INDUCTION_PROVIDER_TIER, tier)));
    }

    private static BlockRegistryObject<BlockExtraEnergyCube, ItemBlockExtraEnergyCube> registerEnergyCube(Machine<TileEntityExtraEnergyCube> type) {
        ExtraEnergyCubeTier tier = (ExtraEnergyCubeTier) type.getOrThrow(ExtraAttributeTier.class).tier();
        return registerTieredBlock(tier, "_energy_cube", properties -> new BlockExtraEnergyCube(type, properties), ItemBlockExtraEnergyCube::new)
                .forItemHolder(holder -> holder.addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                        .addEnergy()
                        .addDrainEnergy()
                        .build())
                        .addAttachedContainerCapabilities(ContainerType.ENERGY, () -> EnergyContainerBuilder.creator(ExtraComponentBackedEnergyCubeContainer::create), ExtraConfig.extraTierConfig));
    }

    private static BlockRegistryObject<BlockExtraFluidTank, ItemBlockExtraFluidTank> registerFluidTank(Machine<TileEntityExtraFluidTank> type) {
        ExtraFluidTankTier tier = (ExtraFluidTankTier) type.getOrThrow(ExtraAttributeTier.class).tier();
        return registerTieredBlock(tier, "_fluid_tank", properties -> new BlockExtraFluidTank(type, properties), ItemBlockExtraFluidTank::new)
                .forItemHolder(holder -> holder
                        .addAttachedContainerCapabilities(ContainerType.FLUID, () -> FluidTanksBuilder.builder()
                                .addContainer(ExtraComponentBackedFluidTankFluidTank::create)
                                .build())
                        .addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                                .addFluidInputSlot(0)
                                .addOutput()
                                .build()));
    }

    private static BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraUniversalCable>, BlockItem> registerUniversalCable(BlockTypeTile<TileEntityExtraUniversalCable> type) {
        return registerTieredBlock(type, "_universal_cable", properties -> new BlockSmallTransmitter<>(type, properties),
                (block, properties) -> new BlockItem(block, properties
                        .component(ExtraDataComponents.CABLE_TIER, ExtraCableTier.from(Attribute.getTierNN(block, CableTier.class)))));
    }

    private static BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraMechanicalPipe>, BlockItem> registerMechanicalPipe(BlockTypeTile<TileEntityExtraMechanicalPipe> type) {
        return registerTieredBlock(type, "_mechanical_pipe", properties -> new BlockLargeTransmitter<>(type, properties),
                (block, properties) -> new BlockItem(block, properties
                        .component(ExtraDataComponents.PIPE_TIER, ExtraPipeTier.from(Attribute.getTierNN(block, PipeTier.class)))));
    }

    private static BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraPressurizedTube>, BlockItem> registerPressurizedTube(BlockTypeTile<TileEntityExtraPressurizedTube> type) {
        return registerTieredBlock(type, "_pressurized_tube", properties -> new BlockSmallTransmitter<>(type, properties),
                (block, properties) -> new BlockItem(block, properties
                        .component(ExtraDataComponents.TUBE_TIER, ExtraTubeTier.from(Attribute.getTierNN(block, TubeTier.class)))));
    }

    private static BlockRegistryObject<BlockLargeTransmitter<TileEntityExtraLogisticalTransporter>, BlockItem> registerLogisticalTransporter(BlockTypeTile<TileEntityExtraLogisticalTransporter> type) {
        return registerTieredBlock(type, "_logistical_transporter", properties -> new BlockLargeTransmitter<>(type, properties),
                (block, properties) -> new BlockItem(block, properties
                        .component(ExtraDataComponents.TRANSPORTER_TIER, ExtraTransporterTier.from(Attribute.getTierNN(block, TransporterTier.class)))));
    }

    private static BlockRegistryObject<BlockSmallTransmitter<TileEntityExtraThermodynamicConductor>, BlockItem> registerThermodynamicConductor(BlockTypeTile<TileEntityExtraThermodynamicConductor> type) {
        return registerTieredBlock(type, "_thermodynamic_conductor", properties -> new BlockSmallTransmitter<>(type, properties),
                (block, properties) -> new BlockItem(block, properties
                        .component(ExtraDataComponents.CONDUCTOR_TIER, ExtraConductorTier.from(Attribute.getTierNN(block, ConductorTier.class)))));
    }

    private static BlockRegistryObject<BlockTileModel<TileEntityExtraChemicalTank, Machine<TileEntityExtraChemicalTank>>, MekanismBlockItem> registerChemicalTank(Machine<TileEntityExtraChemicalTank> type) {
        ExtraChemicalTankTier tier = (ExtraChemicalTankTier) type.getOrThrow(ExtraAttributeTier.class).tier();
        return registerTieredBlock(tier, "_chemical_tank", properties -> new BlockTileModel<>(type, BlockTile.defaultProperties(properties).mapColor(tier.getAdvanceTier().getMapColor())),
                (block, properties) -> new MekanismBlockItem(block, properties
                        .component(ExtraDataComponents.CHEMICAL_TANK_TIER, tier)
                        .component(MekanismDataComponents.DUMP_MODE, GasMode.IDLE)
                        .component(MekanismDataComponents.EJECTOR, AttachedEjector.DEFAULT)
                        .component(MekanismDataComponents.SIDE_CONFIG, AttachedSideConfig.CHEMICAL_TANK)))
                .forItemHolder(holder -> holder
                        .addAttachedContainerCapabilities(ContainerType.CHEMICAL, () -> ChemicalTanksBuilder.builder()
                                .addContainer(ExtraComponentBackedChemicalTankTank::create).build())
                        .addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                                .addChemicalDrainSlot(0)
                                .addChemicalFillSlot(0)
                                .build()));
    }

    private static BlockRegistryObject<BlockLargeCapRadioactiveWasteBarrel, BlockItem> registryWasteBarrel(BlockTypeTile<TileEntityLargeCapRadioactiveWasteBarrel> type) {
        RadioactiveWasteBarrelTier tier = (RadioactiveWasteBarrelTier) type.getOrThrow(ExtraAttributeTier.class).tier();
        return registerTieredBlock(tier, "_radioactive_waste_barrel", properties -> new BlockLargeCapRadioactiveWasteBarrel(type, properties),
                (block, properties) -> new BlockItem(block, properties.component(ExtraDataComponents.WASTE_BARREL_TIER, tier)));
    }

    private static <TILE extends TileEntityExtraFactory<?>> BlockRegistryObject<BlockExtraFactory<?>, MekanismBlockItem> registerFactory(ExtraFactory<TILE> type) {
        ExtraFactoryTier tier = (ExtraFactoryTier) type.getOrThrow(ExtraAttributeTier.class).tier();
        FactoryType factoryType = type.getFactoryType();
        AttachedSideConfig sideConfig = switch (factoryType) {
            case SMELTING, ENRICHING, CRUSHING, SAWING -> AttachedSideConfig.ELECTRIC_MACHINE;
            case COMPRESSING, INFUSING -> AttachedSideConfig.ADVANCED_MACHINE;
            case COMBINING -> AttachedSideConfig.EXTRA_MACHINE;
            case PURIFYING, INJECTING -> AttachedSideConfig.ADVANCED_MACHINE_INPUT_ONLY;
        };
        BlockRegistryObject<BlockExtraFactory<?>, MekanismBlockItem> factory = registerTieredBlock(tier, "_" + factoryType.getSerializedName() + "_factory", properties -> new BlockExtraFactory<>(type, properties),
                (block, properties) -> new MekanismBlockItem(block, properties
                        .component(ExtraDataComponents.FACTORY_TIER, tier)
                        .component(MekanismDataComponents.FACTORY_TYPE, factoryType)
                        .component(MekanismDataComponents.SORTING, false)
                        .component(MekanismDataComponents.EJECTOR, AttachedEjector.DEFAULT)
                        .component(MekanismDataComponents.SIDE_CONFIG, sideConfig)));
        factory.forItemHolder(holder -> {
            int processes = tier.processes;
            Predicate<ItemResource> recipeInputPredicate = switch (factoryType) {
                case SMELTING -> s -> MekanismRecipeType.SMELTING.getInputCache().containsInput(null, s);
                case ENRICHING -> s -> MekanismRecipeType.ENRICHING.getInputCache().containsInput(null, s);
                case CRUSHING -> s -> MekanismRecipeType.CRUSHING.getInputCache().containsInput(null, s);
                case COMPRESSING -> s -> MekanismRecipeType.COMPRESSING.getInputCache().containsInputA(null, s);
                case COMBINING -> s -> MekanismRecipeType.COMBINING.getInputCache().containsInputA(null, s);
                case PURIFYING -> s -> MekanismRecipeType.PURIFYING.getInputCache().containsInputA(null, s);
                case INJECTING -> s -> MekanismRecipeType.INJECTING.getInputCache().containsInputA(null, s);
                case INFUSING -> s -> MekanismRecipeType.METALLURGIC_INFUSING.getInputCache().containsInputA(null, s);
                case SAWING -> s -> MekanismRecipeType.SAWING.getInputCache().containsInput(null, s);
            };
            switch (factoryType) {
                case SMELTING, ENRICHING, CRUSHING -> holder.addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                        .addBasicFactorySlots(processes, recipeInputPredicate)
                        .addEnergy()
                        .build());
                case COMPRESSING, INJECTING, PURIFYING -> holder
                        .addAttachmentOnlyContainers(ContainerType.CHEMICAL, () -> ChemicalTanksBuilder.builder()
                                .addBasic(256 * TileEntityAdvancedElectricMachine.MAX_GAS * processes, (IMekanismRecipeTypeProvider<?, ?, ?, ?, ? extends ItemChemical<?>>) switch (factoryType) {
                                    case COMPRESSING -> MekanismRecipeType.COMPRESSING;
                                    case INJECTING -> MekanismRecipeType.INJECTING;
                                    case PURIFYING -> MekanismRecipeType.PURIFYING;
                                    default -> throw new IllegalStateException("Factory type doesn't have a known gas recipe");
                                }, ItemChemical::containsInputB)
                                .build())
                        .addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                                .addBasicFactorySlots(processes, recipeInputPredicate)
                                .addChemicalFillOrConvertSlot(0)
                                .addEnergy()
                                .build());
                case COMBINING -> holder.addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                        .addBasicFactorySlots(processes, recipeInputPredicate)
                        .addInput(MekanismRecipeType.COMBINING, DoubleItem::containsInputB)
                        .addEnergy()
                        .build());
                case INFUSING -> holder
                        .addAttachmentOnlyContainers(ContainerType.CHEMICAL, () -> ChemicalTanksBuilder.builder()
                                .addBasic(256 * TileEntityMetallurgicInfuser.MAX_INFUSE * processes, MekanismRecipeType.METALLURGIC_INFUSING, ItemChemical::containsInputB)
                                .build())
                        .addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                                .addBasicFactorySlots(processes, recipeInputPredicate)
                                .addChemicalFillOrConvertSlot(0)
                                .addEnergy()
                                .build());
                case SAWING -> holder.addAttachmentOnlyContainers(ContainerType.ITEM, () -> ItemSlotsBuilder.builder()
                        .addBasicFactorySlots(processes, recipeInputPredicate, true)
                        .addEnergy()
                        .build());
            }
            holder.addAttachedContainerCapabilities(ContainerType.ENERGY, () -> EnergyContainerBuilder.upgradeableUsageStorageCreator(type, false), MekanismConfig.usage, MekanismConfig.gear);
        });
        return factory;
    }

    /**
     * Retrieves a Factory with a defined tier and recipe type.
     *
     * @param tier - tier to add to the Factory
     * @param type - recipe type to add to the Factory
     * @return factory with defined tier and recipe type
     */
    public static BlockRegistryObject<BlockExtraFactory<?>, MekanismBlockItem> getExtraFactory(ExtraFactoryTier tier, FactoryType type) {
        return FACTORIES.get(tier, type);
    }

    @SuppressWarnings("unchecked")
    public static BlockRegistryObject<BlockExtraFactory<?>, MekanismBlockItem>[] getExtraFactoryBlocks() {
        return FACTORIES.values().toArray(new BlockRegistryObject[0]);
    }

    public static void register(IEventBus eventBus) {
        EXTRA_BLOCKS.register(eventBus);
    }
}
