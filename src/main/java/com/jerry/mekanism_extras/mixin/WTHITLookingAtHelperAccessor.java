package com.jerry.mekanism_extras.mixin;

import mekanism.common.integration.lookingat.wthit.WTHITLookingAtHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/**
 * Mekanism exposes append operations only. Its WTHIT renderer reads the decoded elements directly.
 */
@Mixin(value = WTHITLookingAtHelper.class, remap = false)
public interface WTHITLookingAtHelperAccessor {

    /**
     * Returns the live list so the matrix energy bar can be replaced in place before the body is rendered.
     */
    @Accessor("elements")
    List<Object> mekanismExtras$getElements();
}
