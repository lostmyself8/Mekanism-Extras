package com.jerry.mekanism_extras.mixin;

import com.jerry.mekanism_extras.common.resources.ExtraLootConditions;
import com.jerry.mekanism_extras.common.resources.ExtraLootConditionsImpl;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Filters optional loot tables before their item registry entries are parsed. */
@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class MixinSimpleJsonResourceReloadListener {

    @Unique
    private static final ExtraLootConditions mekanismExtras$lootConditions = new ExtraLootConditionsImpl();

    @Inject(method = "scanDirectory", at = @At("TAIL"))
    private static void mekanismExtras$filterOptionalLoot(ResourceManager resourceManager, String name, Gson gson, Map<ResourceLocation, JsonElement> output, CallbackInfo ci) {
        if ("loot_tables".equals(name)) {
            mekanismExtras$lootConditions.filter(output);
        }
    }
}
