package com.jerry.mekextras.common.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.api.tier.AdvancedTier;
import com.jerry.mekextras.api.tier.ExtraAlloyTier;
import com.jerry.mekextras.common.item.ItemAlloyRadiance;
import com.jerry.mekextras.common.item.ItemExtraAlloy;
import com.jerry.mekextras.common.item.ItemExtraTierInstaller;
import com.jerry.mekextras.common.resource.ExtrasResource;
import com.jerry.mekextras.common.tier.ExtraQIODriveTier;

import mekanism.common.component.qio.DriveContents;
import mekanism.common.component.qio.DriveMetadata;
import mekanism.common.component.qio.DriveMetadata.DriveCapacity;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.resource.IResource;
import mekanism.common.resource.ResourceType;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class ExtraItems {

    public static final ItemDeferredRegister EXTRA_ITEMS = new ItemDeferredRegister(MekanismExtras.MOD_ID);
    public static final Table<ResourceType, ExtrasResource, ItemRegistryObject<Item>> PROCESSED_RESOURCES = HashBasedTable.create();

    // QIO Drives
    public static final ItemRegistryObject<Item> COLLAPSE_QIO_DRIVE = registerQIODrive(ExtraQIODriveTier.COLLAPSE);
    public static final ItemRegistryObject<Item> GAMMA_QIO_DRIVE = registerQIODrive(ExtraQIODriveTier.GAMMA);
    public static final ItemRegistryObject<Item> BLACK_HOLE_QIO_DRIVE = registerQIODrive(ExtraQIODriveTier.BLACK_HOLE);
    public static final ItemRegistryObject<Item> SINGULARITY_QIO_DRIVE = registerQIODrive(ExtraQIODriveTier.SINGULARITY);

    public static final ItemRegistryObject<ItemExtraTierInstaller> ABSOLUTE_TIER_INSTALLER = registerInstaller(null, AdvancedTier.ABSOLUTE);
    public static final ItemRegistryObject<ItemExtraTierInstaller> SUPREME_TIER_INSTALLER = registerInstaller(AdvancedTier.ABSOLUTE, AdvancedTier.SUPREME);
    public static final ItemRegistryObject<ItemExtraTierInstaller> COSMIC_TIER_INSTALLER = registerInstaller(AdvancedTier.SUPREME, AdvancedTier.COSMIC);
    public static final ItemRegistryObject<ItemExtraTierInstaller> INFINITE_TIER_INSTALLER = registerInstaller(AdvancedTier.COSMIC, AdvancedTier.INFINITE);

    public static final ItemRegistryObject<Item> ABSOLUTE_CONTROL_CIRCUIT = registerCircuit(AdvancedTier.ABSOLUTE);
    public static final ItemRegistryObject<Item> SUPREME_CONTROL_CIRCUIT = registerCircuit(AdvancedTier.SUPREME);
    public static final ItemRegistryObject<Item> COSMIC_CONTROL_CIRCUIT = registerCircuit(AdvancedTier.COSMIC);
    public static final ItemRegistryObject<Item> INFINITE_CONTROL_CIRCUIT = registerCircuit(AdvancedTier.INFINITE);

    public static final ItemRegistryObject<Item> RADIANCE_ALLOY = EXTRA_ITEMS.registerItem("alloy_radiance", ItemAlloyRadiance::new);
    public static final ItemRegistryObject<ItemExtraAlloy> THERMONUCLEAR_ALLOY = registerAlloy(ExtraAlloyTier.THERMONUCLEAR, Rarity.UNCOMMON);
    public static final ItemRegistryObject<ItemExtraAlloy> SHINING_ALLOY = registerAlloy(ExtraAlloyTier.SHINING, Rarity.RARE);
    public static final ItemRegistryObject<ItemExtraAlloy> SPECTRUM_ALLOY = registerAlloy(ExtraAlloyTier.SPECTRUM, Rarity.EPIC);

    public static final ItemRegistryObject<Item> ENRICHED_OSMIUM = EXTRA_ITEMS.register("enriched_osmium");
    public static final ItemRegistryObject<Item> ENRICHED_LEAD = EXTRA_ITEMS.register("enriched_lead");
    public static final ItemRegistryObject<Item> ENRICHED_RADIANCE = EXTRA_ITEMS.register("enriched_radiance");
    public static final ItemRegistryObject<Item> ENRICHED_THERMONUCLEAR = EXTRA_ITEMS.register("enriched_thermonuclear", Rarity.UNCOMMON);
    public static final ItemRegistryObject<Item> ENRICHED_SHINING = EXTRA_ITEMS.register("enriched_shining", Rarity.RARE);
    public static final ItemRegistryObject<Item> ENRICHED_SPECTRUM = EXTRA_ITEMS.register("enriched_spectrum", Rarity.EPIC);

    public static final ItemRegistryObject<Item> DUST_RADIANCE = EXTRA_ITEMS.register("dust_radiance");

    static {
        for (ResourceType type : ResourceType.VALUES) {
            for (ExtrasResource resource : ExtrasResource.VALUES) {
                if (resource.has(type)) {
                    PROCESSED_RESOURCES.put(type, resource, registerResource(type, resource));
                }
            }
        }
    }

    private static ItemRegistryObject<Item> registerQIODrive(ExtraQIODriveTier tier) {
        return EXTRA_ITEMS.register("qio_drive_" + tier.getSerializedName(), tier.getAdvanceTier(), properties -> properties.stacksTo(1)
                .component(MekanismDataComponents.DRIVE_METADATA, new DriveMetadata(0, 0, new DriveCapacity(tier.getCount(), tier.getTypes())))
                .component(MekanismDataComponents.DRIVE_CONTENTS, DriveContents.EMPTY));
    }

    private static ItemRegistryObject<ItemExtraTierInstaller> registerInstaller(@Nullable AdvancedTier fromTier, AdvancedTier toTier) {
        // Ensure the name is lower case as with concatenating with values from enums it may not be
        return EXTRA_ITEMS.registerItem(toTier.getLowerName() + "_tier_installer", properties -> new ItemExtraTierInstaller(fromTier, toTier, properties))
                .setNameColor(toTier.getTextColor());
    }

    private static ItemRegistryObject<Item> registerCircuit(AdvancedTier tier) {
        return EXTRA_ITEMS.register(tier.getLowerName() + "_control_circuit", tier);
    }

    private static ItemRegistryObject<ItemExtraAlloy> registerAlloy(ExtraAlloyTier tier, Rarity rarity) {
        return EXTRA_ITEMS.registerItem("alloy_" + tier.getSerializedName(), properties -> new ItemExtraAlloy(tier, properties.rarity(rarity)));
    }

    public static ItemRegistryObject<Item> getProcessedResource(ResourceType resourceType, ExtrasResource resource) {
        return Objects.requireNonNull(PROCESSED_RESOURCES.get(resourceType, resource));
    }

    private static ItemRegistryObject<Item> registerResource(ResourceType type, IResource resource) {
        return EXTRA_ITEMS.registerSimple(type.getRegistryPrefix() + "_" + resource.getRegistrySuffix(), properties -> resource.modifyProperties(properties, type));
    }

    public static void register(IEventBus eventBus) {
        EXTRA_ITEMS.register(eventBus);
    }
}
