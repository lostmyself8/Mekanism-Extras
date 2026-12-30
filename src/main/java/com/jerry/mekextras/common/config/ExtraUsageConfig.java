package com.jerry.mekextras.common.config;

import mekanism.common.config.BaseMekanismConfig;
import mekanism.common.config.value.CachedIntValue;

import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public class ExtraUsageConfig extends BaseMekanismConfig {

    private final ModConfigSpec configSpec;

    public final CachedIntValue advanceElectricPump;

    public ExtraUsageConfig() {
        Builder builder = new Builder();

        advanceElectricPump = CachedIntValue.wrap(this, ExtraConfigTranslations.ENERGY_USAGE_ADVANCED_PUMP.applyToBuilder(builder)
                .defineInRange("advancedElectricPump", 1_000, 1, Integer.MAX_VALUE));

        configSpec = builder.build();
    }

    @Override
    public String getFileName() {
        return "machine-usage";
    }

    @Override
    public String getTranslation() {
        return "Usage Config";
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
