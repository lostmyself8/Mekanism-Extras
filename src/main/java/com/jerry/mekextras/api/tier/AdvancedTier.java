package com.jerry.mekextras.api.tier;

import mekanism.api.SupportsColorMap;

import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.material.MapColor;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;

public enum AdvancedTier implements StringRepresentable, SupportsColorMap {

    ABSOLUTE("Absolute", 0xEDEE46, MapColor.COLOR_LIGHT_GREEN),
    SUPREME("Supreme", 0xA60002, MapColor.TERRACOTTA_PINK),
    COSMIC("Cosmic", 0xE7D4FF, MapColor.SNOW),
    INFINITE("Infinite", 0x00D93A, MapColor.EMERALD);

    @Unmodifiable
    public static final List<AdvancedTier> VALUES = List.of(values());
    public static final IntFunction<AdvancedTier> BY_ID = ByIdMap.continuous(AdvancedTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, AdvancedTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, AdvancedTier::ordinal);
    public static final Codec<AdvancedTier> CODEC = StringRepresentable.fromEnum(AdvancedTier::values);

    private final String serializedName;
    private final String name;
    private final MapColor mapColor;
    private TextColor textColor;
    private int[] rgbCode;
    private int argb;

    AdvancedTier(String name, int rgb, MapColor mapColor) {
        serializedName = name().toLowerCase(Locale.ROOT);
        this.name = name;
        this.mapColor = mapColor;
        setColorFromAtlas(new int[] { ARGB.red(rgb), ARGB.green(rgb), ARGB.blue(rgb) });
    }

    public MapColor getMapColor() {
        return mapColor;
    }

    public String getSimpleName() {
        return name;
    }

    public String getLowerName() {
        return serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    @Override
    public int getPackedColor() {
        return argb;
    }

    @Override
    public int[] getRgbCode() {
        return rgbCode;
    }

    @Override
    public void setColorFromAtlas(int[] color) {
        rgbCode = color;
        argb = ARGB.color(rgbCode[0], rgbCode[1], rgbCode[2]);
        textColor = TextColor.fromRgb(argb);
    }

    @Override
    public TextColor getTextColor() {
        return textColor;
    }
}
