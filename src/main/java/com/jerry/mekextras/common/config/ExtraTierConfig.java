package com.jerry.mekextras.common.config;

import com.jerry.mekextras.common.config.ExtraConfigTranslations.AdvancedTierTranslations;
import com.jerry.mekextras.common.tier.*;
import com.jerry.mekextras.common.tier.transmitter.*;

import mekanism.common.config.BaseMekanismConfig;
import mekanism.common.config.MekanismConfigTranslations;
import mekanism.common.config.value.CachedDoubleValue;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.config.value.CachedLongValue;

import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public class ExtraTierConfig extends BaseMekanismConfig {

    private final ModConfigSpec configSpec;

    ExtraTierConfig() {
        Builder builder = new Builder();

        addQIODriverCategory(builder);
        addBinCategory(builder);
        addInductionCategory(builder);
        addEnergyCubeCategory(builder);
        addFluidTankCategory(builder);
        addChemicalTankCategory(builder);
        addRadioactiveBarrelCategory(builder);
        addTransmittersCategory(builder);

        configSpec = builder.build();
    }

    private void addQIODriverCategory(Builder builder) {
        ExtraConfigTranslations.TIER_QIO_DRIVER.applyToBuilder(builder).push("qio_drivers");
        for (ExtraQIODriveTier tier : ExtraQIODriveTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue countReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Count", tier.getMaxCount(), 1, Long.MAX_VALUE));
            CachedIntValue typesReference = CachedIntValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "Type", tier.getMaxTypes(), 1, Integer.MAX_VALUE));
            tier.setConfigReference(countReference, typesReference);
        }
        builder.pop();
    }

    private void addBinCategory(Builder builder) {
        MekanismConfigTranslations.TIER_BIN.applyToBuilder(builder).push("bins");
        for (ExtraBinTier tier : ExtraBinTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue capacityReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Capacity", tier.getBaseCapacity(), 1, Long.MAX_VALUE));
            tier.setConfigReference(capacityReference);
        }
        builder.pop();
    }

    private void addInductionCategory(Builder builder) {
        MekanismConfigTranslations.TIER_INDUCTION.applyToBuilder(builder).push("induction");
        for (ExtraInductionCellTier tier : ExtraInductionCellTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue storageReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Capacity", tier.getBaseMaxEnergy(), 1, Long.MAX_VALUE));
            tier.setConfigReference(storageReference);
        }
        for (ExtraInductionProviderTier tier : ExtraInductionProviderTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue outputReference = CachedLongValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "Output", tier.getBaseOutput(), 1, Long.MAX_VALUE));
            tier.setConfigReference(outputReference);
        }
        builder.pop();
    }

    private void addEnergyCubeCategory(Builder builder) {
        MekanismConfigTranslations.TIER_ENERGY_CUBE.applyToBuilder(builder).push("energy_cubes");
        for (ExtraEnergyCubeTier tier : ExtraEnergyCubeTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue capacityReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Capacity", tier.getBaseCapacity(), 1, Long.MAX_VALUE));
            CachedIntValue transferRateReference = CachedIntValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "Output", tier.getBaseTransferRate(), 1, Integer.MAX_VALUE));
            tier.setConfigReference(capacityReference, transferRateReference);
        }
        builder.pop();
    }

    private void addFluidTankCategory(Builder builder) {
        MekanismConfigTranslations.TIER_FLUID_TANK.applyToBuilder(builder).push("fluid_tanks");
        for (ExtraFluidTankTier tier : ExtraFluidTankTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue capacityReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Capacity", tier.getBaseCapacity(), 1, Long.MAX_VALUE));
            CachedIntValue transferRateReference = CachedIntValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "Output", tier.getBaseTransferRate(), 1, Integer.MAX_VALUE));
            tier.setConfigReference(capacityReference, transferRateReference);
        }
        builder.pop();
    }

    private void addChemicalTankCategory(Builder builder) {
        MekanismConfigTranslations.TIER_CHEMICAL_TANK.applyToBuilder(builder).push("chemical_tanks");
        for (ExtraChemicalTankTier tier : ExtraChemicalTankTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue capacityReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Capacity", tier.getBaseCapacity(), 1, Long.MAX_VALUE));
            CachedLongValue transferRateReference = CachedLongValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "Output", tier.getBaseTransferRate(), 1, Long.MAX_VALUE));
            tier.setConfigReference(capacityReference, transferRateReference);
        }
        builder.pop();
    }

    private void addRadioactiveBarrelCategory(Builder builder) {
        ExtraConfigTranslations.TIER_RADIOACTIVE_BARREL.applyToBuilder(builder).push("radioactive_barrels");
        for (RadioactiveWasteBarrelTier tier : RadioactiveWasteBarrelTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue storageReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Storage", tier.getAdvanceStorage(), 1, Long.MAX_VALUE));
            CachedIntValue tickReference = CachedIntValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "ProcessTicks", tier.getAdvanceProcessTicks(), 1, Integer.MAX_VALUE));
            CachedLongValue amountReference = CachedLongValue.wrap(this, translations.third().applyToBuilder(builder)
                    .defineInRange(tierName + "DecayAmount", tier.getAdvanceDecayAmount(), 0, Long.MAX_VALUE));
            tier.setConfigReference(storageReference, tickReference, amountReference);
        }
        builder.pop();
    }

    private void addTransmittersCategory(Builder builder) {
        MekanismConfigTranslations.TIER_TRANSMITTERS.applyToBuilder(builder).push("transmitters");
        addUniversalCableCategory(builder);
        addMechanicalPipeCategory(builder);
        addPressurizedTubeCategory(builder);
        addLogisticalTransporterCategory(builder);
        addThermodynamicConductorCategory(builder);
        builder.pop();
    }

    private void addUniversalCableCategory(Builder builder) {
        MekanismConfigTranslations.TIER_TRANSMITTERS_ENERGY.applyToBuilder(builder).push("energy");
        for (ExtraCableTier tier : ExtraCableTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue capacityReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Capacity", tier.getBaseCapacity(), 1, Long.MAX_VALUE));
            tier.setConfigReference(capacityReference);
        }
        builder.pop();
    }

    private void addMechanicalPipeCategory(Builder builder) {
        MekanismConfigTranslations.TIER_TRANSMITTERS_FLUID.applyToBuilder(builder).push("fluid");
        for (ExtraPipeTier tier : ExtraPipeTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue capacityReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Capacity", tier.getBaseCapacity(), 1, Long.MAX_VALUE));
            CachedIntValue transferRateReference = CachedIntValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "PullAmount", tier.getBaseTransferRate(), 1, Integer.MAX_VALUE));
            tier.setConfigReference(capacityReference, transferRateReference);
        }
        builder.pop();
    }

    private void addPressurizedTubeCategory(Builder builder) {
        MekanismConfigTranslations.TIER_TRANSMITTERS_CHEMICAL.applyToBuilder(builder).push("chemical");
        for (ExtraTubeTier tier : ExtraTubeTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedLongValue capacityReference = CachedLongValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "Capacity", tier.getBaseCapacity(), 1, Long.MAX_VALUE));
            CachedIntValue transferRateReference = CachedIntValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "PullAmount", tier.getBaseTransferRate(), 1, Integer.MAX_VALUE));
            tier.setConfigReference(capacityReference, transferRateReference);
        }
        builder.pop();
    }

    private void addLogisticalTransporterCategory(Builder builder) {
        MekanismConfigTranslations.TIER_TRANSMITTERS_ITEM.applyToBuilder(builder).push("items");
        for (ExtraTransporterTier tier : ExtraTransporterTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedIntValue pullAmountReference = CachedIntValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "PullAmount", tier.getBasePull(), 1, Integer.MAX_VALUE));
            CachedIntValue speedReference = CachedIntValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "Speed", tier.getBaseSpeed(), 1, Integer.MAX_VALUE));
            tier.setConfigReference(pullAmountReference, speedReference);
        }
        builder.pop();
    }

    private void addThermodynamicConductorCategory(Builder builder) {
        MekanismConfigTranslations.TIER_TRANSMITTERS_HEAT.applyToBuilder(builder).push("heat");
        for (ExtraConductorTier tier : ExtraConductorTier.VALUES) {
            AdvancedTierTranslations translations = AdvancedTierTranslations.create(tier);
            String tierName = tier.getAdvanceTier().getLowerName();
            CachedDoubleValue conductionReference = CachedDoubleValue.wrap(this, translations.first().applyToBuilder(builder)
                    .defineInRange(tierName + "InverseConduction", tier.getBaseConduction(), 1, Double.MAX_VALUE));
            CachedDoubleValue heatCapacityReference = CachedDoubleValue.wrap(this, translations.second().applyToBuilder(builder)
                    .defineInRange(tierName + "HeatCapacity", tier.getBaseHeatCapacity(), 1, Double.MAX_VALUE));
            CachedDoubleValue insulationReference = CachedDoubleValue.wrap(this, translations.third().applyToBuilder(builder)
                    .defineInRange(tierName + "Insulation", tier.getBaseConductionInsulation(), 0, Double.MAX_VALUE));
            tier.setConfigReference(conductionReference, heatCapacityReference, insulationReference);
        }
        builder.pop();
    }

    @Override
    public String getFileName() {
        return "tiers";
    }

    @Override
    public String getTranslation() {
        return "Tier Config";
    }

    @Override
    public ModConfigSpec getConfigSpec() {
        return configSpec;
    }

    @Override
    public Type getConfigType() {
        return Type.SYNCED;
    }
}
