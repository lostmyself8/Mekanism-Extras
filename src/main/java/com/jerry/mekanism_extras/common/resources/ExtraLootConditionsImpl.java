package com.jerry.mekanism_extras.common.resources;

import com.jerry.mekanism_extras.MekanismExtras;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition.IContext;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

public class ExtraLootConditionsImpl implements ExtraLootConditions {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void filter(Map<ResourceLocation, JsonElement> resources) {
        int skipped = 0;
        Iterator<Entry<ResourceLocation, JsonElement>> entries = resources.entrySet().iterator();
        while (entries.hasNext()) {
            Entry<ResourceLocation, JsonElement> entry = entries.next();
            if (!MekanismExtras.MOD_ID.equals(entry.getKey().getNamespace()) || !entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject table = entry.getValue().getAsJsonObject();
            if (!table.has("forge:conditions")) {
                continue;
            }
            final boolean matches;
            try {
                matches = CraftingHelper.processConditions(table, "forge:conditions", IContext.EMPTY);
            } catch (RuntimeException exception) {
                LOGGER.error("Invalid Forge conditions in Extras loot table {}", entry.getKey(), exception);
                throw exception;
            }
            if (!matches) {
                LOGGER.debug("Skipping optional Extras loot table {} because its Forge conditions did not match", entry.getKey());
                entries.remove();
                skipped++;
            }
        }
        if (skipped > 0) {
            LOGGER.info("Skipped {} optional Extras loot tables because their Forge conditions did not match", skipped);
        }
    }
}
