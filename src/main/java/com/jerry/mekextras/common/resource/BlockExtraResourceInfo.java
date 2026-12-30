package com.jerry.mekextras.common.resource;

import mekanism.common.resource.IResource;
import mekanism.common.resource.ResourceType;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import org.jetbrains.annotations.Nullable;

public enum BlockExtraResourceInfo implements IResource {

    NAQUADAH("naquadah", 7.5F, 12, MapColor.COLOR_GREEN),
    RAW_NAQUADAH("raw_naquadah", 7.5F, 12, MapColor.COLOR_GREEN, NoteBlockInstrument.BASEDRUM);

    private final String registrySuffix;
    private final MapColor mapColor;
    private final PushReaction pushReaction;
    private final boolean portalFrame;
    private final boolean burnsInFire;
    private final NoteBlockInstrument instrument;
    private final float resistance;
    private final float hardness;
    private final int burnTime;
    // Number between 0 and 15
    private final int lightValue;

    BlockExtraResourceInfo(String registrySuffix, float hardness, float resistance, MapColor mapColor) {
        this(registrySuffix, hardness, resistance, mapColor, null);
    }

    BlockExtraResourceInfo(String registrySuffix, float hardness, float resistance, MapColor mapColor, @Nullable NoteBlockInstrument instrument) {
        this(registrySuffix, hardness, resistance, mapColor, instrument, -1);
    }

    BlockExtraResourceInfo(String registrySuffix, float hardness, float resistance, MapColor mapColor, @Nullable NoteBlockInstrument instrument, int burnTime) {
        this(registrySuffix, hardness, resistance, mapColor, instrument, burnTime, 0);
    }

    BlockExtraResourceInfo(String registrySuffix, float hardness, float resistance, MapColor mapColor, @Nullable NoteBlockInstrument instrument, int burnTime, int lightValue) {
        this(registrySuffix, hardness, resistance, mapColor, instrument, burnTime, lightValue, true, false, PushReaction.PUSH_PULL);
    }

    BlockExtraResourceInfo(String registrySuffix, float hardness, float resistance, MapColor mapColor, @Nullable NoteBlockInstrument instrument, int burnTime, int lightValue,
                           boolean burnsInFire, boolean portalFrame, PushReaction pushReaction) {
        this.registrySuffix = registrySuffix;
        this.pushReaction = pushReaction;
        this.portalFrame = portalFrame;
        this.burnsInFire = burnsInFire;
        this.burnTime = burnTime;
        this.lightValue = lightValue;
        this.resistance = resistance;
        this.hardness = hardness;
        this.instrument = instrument;
        this.mapColor = mapColor;
    }

    @Override
    public String getRegistrySuffix() {
        return registrySuffix;
    }

    public boolean isPortalFrame() {
        return portalFrame;
    }

    public int getBurnTime() {
        return burnTime;
    }

    public boolean burnsInFire() {
        return burnsInFire;
    }

    public MapColor getMapColor() {
        return mapColor;
    }

    @Override
    public Item.Properties modifyProperties(Item.Properties properties, @Nullable ResourceType resourceType) {
        return burnsInFire ? properties : properties.fireResistant();
    }

    public Properties modifyProperties(Properties properties) {
        if (instrument != null) {
            properties.instrument(instrument);
        }
        return properties.requiresCorrectToolForDrops().mapColor(mapColor).strength(hardness, resistance).lightLevel(state -> lightValue).pushReaction(pushReaction);
    }
}
