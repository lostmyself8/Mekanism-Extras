package com.jerry.mekextras.client.registries;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.client.render.item.block.RenderExtraEnergyCubeItem;

import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked;

public class ExtraSpecialModelRendererTypes {

    private ExtraSpecialModelRendererTypes() {}

    public static final DeferredMapCodecRegister<Unbaked<?>> RENDERER_TYPES = new DeferredMapCodecRegister<>(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, MekanismExtras.MOD_ID);

    public static final DeferredMapCodecHolder<Unbaked<?>, RenderExtraEnergyCubeItem.Unbaked> ENERGY_CUBE = RENDERER_TYPES.registerUnitCodec("energy_cube", () -> RenderExtraEnergyCubeItem.Unbaked.INSTANCE);
}
