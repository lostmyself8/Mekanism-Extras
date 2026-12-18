package com.jerry.mekanism_extras.api.tier;

import mekanism.api.SupportsColorMap;
import mekanism.api.math.MathUtils;

import net.minecraft.network.chat.TextColor;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.material.MapColor;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum AdvancedTier implements StringRepresentable, SupportsColorMap {

    ABSOLUTE("Absolute", new int[] { 237, 238, 70 }, MapColor.COLOR_LIGHT_GREEN),
    SUPREME("Supreme", new int[] { 166, 0, 2 }, MapColor.TERRACOTTA_PINK),
    COSMIC("Cosmic", new int[] { 231, 212, 255 }, MapColor.SNOW),
    INFINITE("Infinite", new int[] { 0, 217, 58 }, MapColor.EMERALD);

    private static final AdvancedTier[] TIERS = values();

    private final String name;
    @Getter
    private final MapColor mapColor;
    private TextColor textColor;
    private int[] rgbCode;

    AdvancedTier(String name, int[] rgbCode, MapColor mapColor) {
        this.name = name;
        this.mapColor = mapColor;
        setColorFromAtlas(rgbCode);
    }

    public String getSimpleName() {
        return name;
    }

    public String getLowerName() {
        return getSimpleName().toLowerCase(Locale.ROOT);
    }

    @Override
    public int[] getRgbCode() {
        return rgbCode;
    }

    @Override
    public void setColorFromAtlas(int[] color) {
        this.rgbCode = color;
        this.textColor = TextColor.fromRgb(rgbCode[0] << 16 | rgbCode[1] << 8 | rgbCode[2]);
    }

    public TextColor getColor() {
        return this.textColor;
    }

    @NotNull
    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static AdvancedTier byIndexStatic(int index) {
        return MathUtils.getByIndexMod(TIERS, index);
    }
}
