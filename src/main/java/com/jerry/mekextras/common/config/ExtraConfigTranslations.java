package com.jerry.mekextras.common.config;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.api.tier.IAdvancedTier;
import com.jerry.mekextras.common.tier.*;
import com.jerry.mekextras.common.tier.transmitter.*;

import mekanism.common.config.IConfigTranslation;
import mekanism.common.config.TranslationPreset;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public enum ExtraConfigTranslations implements IConfigTranslation {

    GENERAL_ADVANCED_PUMP_HEAVY_WATER("general.pump.heavy_water", "Heavy Water Amount",
            "Amount of Heavy Water in mB that is extracted per block of Water by the Advanced Electric Pump with a Filter Upgrade."),

    TIER_QIO_DRIVER("tier.qio", "QIO Drivers", "Settings for configuring QIO Drivers", true),
    TIER_RADIOACTIVE_BARREL("tier.radioactive.barrel", "Radioactive Waste Barrel", "Settings for configuring Radioactive Waste Barrels", true),

    ENERGY_STORAGE_ADVANCED_PUMP(TranslationPreset.ENERGY_STORAGE, "Advanced Electric Pump"),

    ENERGY_USAGE_ADVANCED_PUMP(TranslationPreset.ENERGY_USAGE, "Advanced Electric Pump");

    private final String key;
    private final String title;
    private final String tooltip;
    @Nullable
    private final String button;

    ExtraConfigTranslations(TranslationPreset preset, String type) {
        this(preset.path(type), preset.title(type), preset.tooltip(type));
    }

    ExtraConfigTranslations(TranslationPreset preset, String type, String tooltipSuffix) {
        this(preset.path(type), preset.title(type), preset.tooltip(type) + tooltipSuffix);
    }

    ExtraConfigTranslations(String path, String title, String tooltip) {
        this(path, title, tooltip, false);
    }

    ExtraConfigTranslations(String path, String title, String tooltip, boolean isSection) {
        this(path, title, tooltip, IConfigTranslation.getSectionTitle(title, isSection));
    }

    ExtraConfigTranslations(String path, String title, String tooltip, @Nullable String button) {
        this.key = MekanismExtras.rl(path).toLanguageKey("configuration");
        this.title = title;
        this.tooltip = tooltip;
        this.button = button;
    }

    @Override
    public String getTranslationKey() {
        return key;
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public String tooltip() {
        return tooltip;
    }

    @Nullable
    @Override
    public String button() {
        return button;
    }

    public record AdvancedTierTranslations(@Nullable IConfigTranslation first, @Nullable IConfigTranslation second, @Nullable IConfigTranslation third) {

        public AdvancedTierTranslations {
            if (first == null && second == null) {
                throw new IllegalArgumentException("Tier Translations must have at least a first, second, or third tooltip");
            }
        }

        public IConfigTranslation[] toArray() {
            return Stream.of(first, second, third).filter(Objects::nonNull).toArray(IConfigTranslation[]::new);
        }

        @Override
        public IConfigTranslation first() {
            if (first == null) {
                throw new IllegalStateException("This method should not be called when first is null. Define first");
            }
            return first;
        }

        @Override
        public IConfigTranslation second() {
            if (second == null) {
                throw new IllegalStateException("This method should not be called when storage is null. Define second");
            }
            return second;
        }

        @Override
        public IConfigTranslation third() {
            if (third == null) {
                throw new IllegalStateException("This method should not be called when third is null. Define third");
            }
            return third;
        }

        private static String getKey(String type, String tier, String path) {
            return MekanismExtras.rl("tier." + type + "." + tier + "." + path).toLanguageKey("configuration");
        }

        public static AdvancedTierTranslations create(IAdvancedTier tier, String type, @Nullable UnaryOperator<String> storageTooltip, @Nullable UnaryOperator<String> outputTooltip) {
            return create(tier, type, storageTooltip, outputTooltip, " Output Rate");
        }

        public static AdvancedTierTranslations create(IAdvancedTier tier, String type, @Nullable UnaryOperator<String> storageTooltip, @Nullable UnaryOperator<String> outputTooltip,
                                                      String rateSuffix) {
            String tierName = tier.getAdvanceTier().getSimpleName();
            String key = tierName.toLowerCase(Locale.ROOT);
            return new AdvancedTierTranslations(
                    storageTooltip == null ? null : new ConfigTranslation(getKey(type, key, "storage"), tierName + " Storage", storageTooltip.apply(tierName)),
                    outputTooltip == null ? null : new ConfigTranslation(getKey(type, key, "rate"), tierName + rateSuffix, outputTooltip.apply(tierName)),
                    null);
        }

        public static AdvancedTierTranslations create(ExtraEnergyCubeTier tier) {
            return create(tier, "energy_cube", name -> "Capacity of " + name + " energy cubes in FE.",
                    name -> "Output rate of " + name + " energy cubes in FE/t.");
        }

        public static AdvancedTierTranslations create(ExtraFluidTankTier tier) {
            return create(tier, "fluid_tank", name -> "Capacity of " + name + " fluid tanks in mB.",
                    name -> "Output rate of " + name + " fluid tanks in mB/t.");
        }

        public static AdvancedTierTranslations create(ExtraChemicalTankTier tier) {
            return create(tier, "chemical_tank", name -> "Capacity of " + name + " chemical tanks in mB.",
                    name -> "Output rate of " + name + " chemical tanks in mB/t.");
        }

        public static AdvancedTierTranslations create(ExtraBinTier tier) {
            return create(tier, "bin", name -> "The number of items " + name + " bins can store.", null);
        }

        public static AdvancedTierTranslations create(ExtraInductionCellTier tier) {
            return create(tier, "induction.cell", name -> "Capacity of " + name + " induction cells in FE.", null);
        }

        public static AdvancedTierTranslations create(ExtraInductionProviderTier tier) {
            return create(tier, "induction.provider", null, name -> "Maximum energy " + name + " induction providers can output or accept in FE/t.");
        }

        public static AdvancedTierTranslations create(ExtraCableTier tier) {
            return create(tier, "transmitter.energy", name -> "Capacity of " + name + " universal cables in FE.", null);
        }

        public static AdvancedTierTranslations create(ExtraPipeTier tier) {
            return create(tier, "transmitter.fluid", name -> "Capacity of " + name + " mechanical pipes in mB.",
                    name -> "Pump rate of " + name + " mechanical pipes in mB/t.", " Pull Rate");
        }

        public static AdvancedTierTranslations create(ExtraTubeTier tier) {
            return create(tier, "transmitter.chemical", name -> "Capacity of " + name + " pressurized tubes in mB.",
                    name -> "Pump rate of " + name + " pressurized tubes in mB/t.", " Pull Rate");
        }

        public static AdvancedTierTranslations create(ExtraTransporterTier tier) {
            String type = "transmitter.item";
            String tierName = tier.getAdvanceTier().getSimpleName();
            String key = tier.getAdvanceTier().getLowerName();
            return new AdvancedTierTranslations(new ConfigTranslation(getKey(type, key, "pull_rate"), tierName + " Pull Rate",
                    "Items pulled by " + tierName + " logistical transporters per half second at 20 ticks per second."),
                    new ConfigTranslation(getKey(type, key, "speed"), tierName + " Transfer Speed",
                            "Five times the travel speed in m/s of " + tierName + " logistical transporters at 20 ticks per second."),
                    null);
        }

        public static AdvancedTierTranslations create(ExtraConductorTier tier) {
            String type = "transmitter.heat";
            String tierName = tier.getAdvanceTier().getSimpleName();
            String key = tier.getAdvanceTier().getLowerName();
            return new AdvancedTierTranslations(new ConfigTranslation(getKey(type, key, "inverse_conduction"), tierName + " Inverse Conduction",
                    "Inverse conduction of " + tierName + " thermodynamic conductors."),
                    new ConfigTranslation(getKey(type, key, "heat_capacity"), tierName + " Heat Capacity",
                            "Heat capacity of " + tierName + " thermodynamic conductors."),
                    new ConfigTranslation(getKey(type, key, "insulation"), tierName + " Insulation",
                            "Insulation value of " + tierName + " thermodynamic conductors."));
        }

        public static AdvancedTierTranslations create(ExtraQIODriveTier tier) {
            String type = "qio";
            String tierName = tier.getAdvanceTier().getSimpleName();
            String key = tierName.toLowerCase(Locale.ROOT);
            return new AdvancedTierTranslations(new ConfigTranslation(getKey(type, key, "count"), tierName + " Count",
                    "The number of items that the " + tierName + " QIO Drive can store."),
                    new ConfigTranslation(getKey(type, key, "type"), tierName + " Types",
                            "The number of types that the " + tierName + " QIO Drive can store."),
                    null);
        }

        public static AdvancedTierTranslations create(RadioactiveWasteBarrelTier tier) {
            String type = "radioactive.barrel";
            String tierName = tier.getAdvanceTier().getSimpleName();
            String key = tierName.toLowerCase(Locale.ROOT);
            return new AdvancedTierTranslations(new ConfigTranslation(getKey(type, key, "storage"), tierName + " Storage",
                    "Chemical capacity of " + tierName + " radioactive waste barrels in mB."),
                    new ConfigTranslation(getKey(type, key, "process_ticks"), tierName + " Process Ticks",
                            "Number of ticks between decay cycles in " + tierName + " radioactive waste barrels."),
                    new ConfigTranslation(getKey(type, key, "decay_amount"), tierName + " Decay Amount",
                            "Amount of chemical that decays per cycle in " + tierName + " radioactive waste barrels in mB. Set to zero to disable decay. Chemicals in the mekanism:waste_barrel_decay_blacklist tag never decay."));
        }
    }
}
