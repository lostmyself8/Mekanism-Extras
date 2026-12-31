package com.jerry.mekextras.common;

import com.jerry.mekextras.common.registries.ExtraChemicals;

import com.jerry.genextras.common.registries.GenExtraChemicals;

import mekanism.api.chemical.Chemical;
import mekanism.common.base.IChemicalConstant;

import net.minecraft.resources.ResourceKey;

public enum ExtrasChemicalConstants implements IChemicalConstant {

    // 一定要加FF不然jei不会有流体贴图
    MOLTEN_THERMONUCLEAR(ExtraChemicals.MOLTEN_THERMONUCLEAR, 0xFF810C0C, 15, 6276.3F, 2_300),
    NAQUADAH_HEXAFLUORIDE(ExtraChemicals.NAQUADAH_HEXAFLUORIDE, 0xFFC8C8C8, 0, 100F, 4_690),
    FLUORINATED_NAQUADAH_URANIUM_FUEL(ExtraChemicals.FLUORINATED_NAQUADAH_URANIUM_FUEL, 0xFFB1B30C, 0, 500F, 6_520),
    NAQUADAH_URANIUM_FUEL(ExtraChemicals.NAQUADAH_URANIUM_FUEL, 0xFF837906, 0, 300F, 5_930),
    RICH_NAQUADAH_FUEL(ExtraChemicals.RICH_NAQUADAH_FUEL, 0xFFEFEFEF, 0, 83F, 4_450),
    RICH_URANIUM_FUEL(ExtraChemicals.RICH_URANIUM_FUEL, 0xFF6C864A, 0, 83F, 4_850),
    POLONIUM208(GenExtraChemicals.POLONIUM208, 0xFF1B9E7B, 0, 8532.8F, 4530);

    private final ResourceKey<Chemical> key;
    private final int color;
    private final int lightLevel;
    private final float temperature;
    private final float density;

    ExtrasChemicalConstants(ResourceKey<Chemical> key, int color, int lightLevel, float temperature, float density) {
        this.key = key;
        this.color = color;
        this.lightLevel = lightLevel;
        this.temperature = temperature;
        this.density = density;
    }

    @Override
    public ResourceKey<Chemical> key() {
        return key;
    }

    @Override
    public int color() {
        return color;
    }

    @Override
    public float temperature() {
        return temperature;
    }

    @Override
    public float density() {
        return density;
    }

    @Override
    public int lightLevel() {
        return lightLevel;
    }

    @Override
    public int viscosity() {
        // Preserve the standard viscosity used by these fluids before the registry migration.
        return 1_000;
    }
}
