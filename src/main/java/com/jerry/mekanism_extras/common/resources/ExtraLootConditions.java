package com.jerry.mekanism_extras.common.resources;

import net.minecraft.resources.ResourceLocation;

import com.google.gson.JsonElement;

import java.util.Map;

/**
 * Applies optional-mod conditions before Extras loot tables resolve their item registry entries.
 */
public interface ExtraLootConditions {

    /**
     * Removes only Extras loot tables whose explicit Forge conditions do not match the loaded mods.
     */
    void filter(Map<ResourceLocation, JsonElement> resources);
}
