package com.jerry.genextras.common.config;

import com.jerry.genextras.common.content.naquadah.NaquadahReactorMultiblockData;

import mekanism.common.config.BaseMekanismConfig;
import mekanism.common.config.value.CachedDoubleValue;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.config.value.CachedLongValue;

import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.fluids.FluidInstance;

public class ExtraGeneratorsConfig extends BaseMekanismConfig {

    public static final double DEFAULT_NAQUADAH_THERMOCOUPLE_EFFICIENCY = 0.1D;

    private static final String NAQUADAH_CATEGORY = "naquadah_reactor";
    private static final String HOHLRAUM_CATEGORY = "naquadah_hohlraum";

    private final ModConfigSpec configSpec;

    public final CachedIntValue energyPerReactorFuel;
    public final CachedDoubleValue reactorFuelBurnTemp;
    public final CachedDoubleValue reactorThermocoupleEfficiency;
    public final CachedDoubleValue reactorCasingThermalConductivity;
    public final CachedDoubleValue reactorWaterHeatingRatio;
    public final CachedLongValue reactorFuelCapacity;
    public final CachedLongValue reactorEnergyCapacity;
    public final CachedLongValue reactorWaterPerInjection;
    public final CachedLongValue reactorSteamPerInjection;
    public final CachedIntValue reactorJoulesPerEnergy;
    public final CachedIntValue naquaMaxPassiveGen;

    public final CachedLongValue hohlraumMaxGas;
    public final CachedIntValue hohlraumFillRate;

    public ExtraGeneratorsConfig() {
        Builder builder = new Builder();

        GenExtraConfigTranslations.SERVER_HOHLRAUM.applyToBuilder(builder).push(HOHLRAUM_CATEGORY);
        hohlraumMaxGas = CachedLongValue.wrap(this, GenExtraConfigTranslations.SERVER_HOHLRAUM_CAPACITY.applyToBuilder(builder)
                .defineInRange("capacity", 100, 1, Long.MAX_VALUE));
        hohlraumFillRate = CachedIntValue.wrap(this, GenExtraConfigTranslations.SERVER_HOHLRAUM_FILL_RATE.applyToBuilder(builder)
                .defineInRange("fillRate", 1, 1, Integer.MAX_VALUE));
        builder.pop();

        GenExtraConfigTranslations.SERVER_REACTOR.applyToBuilder(builder).push(NAQUADAH_CATEGORY);
        energyPerReactorFuel = CachedIntValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_FUEL_ENERGY.applyToBuilder(builder)
                .defineInRange("fuelEnergy", 10_000_000, 0, Integer.MAX_VALUE));
        reactorFuelBurnTemp = CachedDoubleValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_FUEL_BURN_TEMP.applyToBuilder(builder)
                .defineInRange("fuelBurnTemp", 400_000_000D, 1, Integer.MAX_VALUE));
        reactorThermocoupleEfficiency = CachedDoubleValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_THERMOCOUPLE_EFFICIENCY.applyToBuilder(builder)
                .defineInRange("thermocoupleEfficiency", DEFAULT_NAQUADAH_THERMOCOUPLE_EFFICIENCY, 0D, 1D));
        reactorCasingThermalConductivity = CachedDoubleValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_THERMAL_CONDUCTIVITY.applyToBuilder(builder)
                .defineInRange("casingThermalConductivity", 0.1D, 0.001D, 1D));
        reactorWaterHeatingRatio = CachedDoubleValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_HEATING_RATE.applyToBuilder(builder)
                .defineInRange("waterHeatingRatio", 0.3D, 0D, 1D));
        reactorFuelCapacity = CachedLongValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_FUEL_CAPACITY.applyToBuilder(builder)
                .defineInRange("fuelCapacity", FluidInstance.BUCKET_VOLUME, 2, 1_000L * FluidInstance.BUCKET_VOLUME));
        reactorEnergyCapacity = CachedLongValue.define(this, builder, GenExtraConfigTranslations.SERVER_REACTOR_ENERGY_CAPACITY,
                "energyCapacity", 10_000_000_000L, 1, Long.MAX_VALUE);
        long baseMaxWater = 1_000L * FluidInstance.BUCKET_VOLUME;
        reactorWaterPerInjection = CachedLongValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_WATER_INJECTION.applyToBuilder(builder)
                .defineInRange("waterPerInjection", baseMaxWater, 1, Long.MAX_VALUE / NaquadahReactorMultiblockData.MAX_INJECTION));
        reactorSteamPerInjection = CachedLongValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_STEAM_INJECTION.applyToBuilder(builder)
                .defineInRange("steamPerInjection", 100L * baseMaxWater, 1, Long.MAX_VALUE / NaquadahReactorMultiblockData.MAX_INJECTION));
        reactorJoulesPerEnergy = CachedIntValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_JOULES_PER_ENERGY.applyToBuilder(builder)
                .defineInRange("joulesPerEnergy", 1, 1, Integer.MAX_VALUE));
        naquaMaxPassiveGen = CachedIntValue.wrap(this, GenExtraConfigTranslations.SERVER_REACTOR_MAX_PASSIVE_GEN.applyToBuilder(builder)
                .defineInRange("maxPassiveGen", 5_000, 1, Integer.MAX_VALUE));
        builder.pop();

        this.configSpec = builder.build();
    }

    @Override
    public String getFileName() {
        return "generators";
    }

    @Override
    public String getTranslation() {
        return "General Config";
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
