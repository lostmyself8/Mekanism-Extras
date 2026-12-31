package com.jerry.genextras.common.config;

import com.jerry.mekextras.MekanismExtras;

import mekanism.common.config.IConfigTranslation;
import mekanism.common.config.TranslationPreset;

import org.jetbrains.annotations.Nullable;

public enum GenExtraConfigTranslations implements IConfigTranslation {

    SERVER_HOHLRAUM("server.hohlraum", "Naquadah Hohlraum", "Settings for configuring Naquadah Hohlraum", true),
    SERVER_HOHLRAUM_CAPACITY("server.hohlraum.capacity", "Capacity", "Naquadah Hohlraum capacity in mB."),
    SERVER_HOHLRAUM_FILL_RATE("server.hohlraum.fill_rate", "Fill Rate", "Rate in mB/t at which Naquadah Hohlraum can accept Nq-U Fuel."),

    SERVER_REACTOR("server.reactor", "Naquadah Reactor", "Settings for configuring Naquadah Reactors", "Edit Naquadah Reactor Settings"),
    SERVER_REACTOR_FUEL_ENERGY("server.reactor.fuel_energy", "Energy Per Nq-U Fuel",
            "Heat released per mB of Nq-U fuel. Affects the injection rate, maximum temperature and ignition temperature."),
    SERVER_REACTOR_FUEL_BURN_TEMP("server.reactor.fuel_burn_temp", "Fuel Burn Temperature (K)",
            "Plasma temperature in kelvin at which Nq-U fuel starts burning."),
    SERVER_REACTOR_JOULES_PER_ENERGY("server.reactor.joules_per_energy", "Joules per FE",
            "Heat in joules added to the plasma for each FE supplied by a laser."),
    SERVER_REACTOR_MAX_PASSIVE_GEN("server.reactor.max_passive_gen", "Maximum Passive Generation (FE/t)",
            "Baseline passive generation (FE/t) for a reactor using only air cooling at an injection rate of 98 with the default fuel energy and thermocouple efficiency. " + "Directly injecting more Nq-U Fuel can raise generation above this value."),
    SERVER_REACTOR_THERMOCOUPLE_EFFICIENCY("server.reactor.thermocouple_efficiency", "Thermocouple Efficiency",
            "Fraction of the heat lost from the casing to the air that contributes to passive power generation."),
    SERVER_REACTOR_THERMAL_CONDUCTIVITY("server.reactor.casing_thermal_conductivity", "Casing Thermal Conductivity",
            "The fraction of heat from the casing that can be transferred to all sources that are not water. Will impact max heat, heat transfer to " + "thermodynamic conductors, and power generation."),
    SERVER_REACTOR_HEATING_RATE("server.reactor.water_heating_ratio", "Water Heating Ratio",
            "The fraction of the heat from the casing that is dissipated to water when water cooling is in use. Will impact max heat, and steam generation."),
    SERVER_REACTOR_FUEL_CAPACITY("server.reactor.capacity.fuel", "Fuel Capacity", "Amount of fuel (mB) that the naquadah reactor can store."),
    SERVER_REACTOR_ENERGY_CAPACITY("server.reactor.capacity.energy", "Energy Capacity", "Energy capacity of the Naquadah Reactor in FE."),
    SERVER_REACTOR_WATER_INJECTION("server.reactor.injection.water", "Water Capacity per Injection Rate",
            "Water capacity in mB per unit of injection rate. Total capacity = injectionRate * waterPerInjection."),
    SERVER_REACTOR_STEAM_INJECTION("server.reactor.injection.steam", "Polonium Containing Steam Capacity per Injection Rate",
            "Polonium containing steam capacity in mB per unit of injection rate. Total capacity = injectionRate * steamPerInjection.");

    private final String key;
    private final String title;
    private final String tooltip;
    @Nullable
    private final String button;

    GenExtraConfigTranslations(TranslationPreset preset, String type) {
        this(preset.path(type), preset.title(type), preset.tooltip(type));
    }

    GenExtraConfigTranslations(String path, String title, String tooltip) {
        this(path, title, tooltip, false);
    }

    GenExtraConfigTranslations(String path, String title, String tooltip, boolean isSection) {
        this(path, title, tooltip, IConfigTranslation.getSectionTitle(title, isSection));
    }

    GenExtraConfigTranslations(String path, String title, String tooltip, @Nullable String button) {
        this.key = MekanismExtras.rl(path).toLanguageKey("configuration");
        this.title = title;
        this.tooltip = tooltip;
        this.button = button;
    }

    @Override
    public String title() {
        return title;
    }

    @Override
    public String tooltip() {
        return tooltip;
    }

    @Override
    public String getTranslationKey() {
        return key;
    }

    @Override
    public @Nullable String button() {
        return button;
    }
}
