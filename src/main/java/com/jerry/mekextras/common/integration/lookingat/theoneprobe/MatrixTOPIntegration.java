package com.jerry.mekextras.common.integration.lookingat.theoneprobe;

import com.jerry.mekextras.MekanismExtras;

import mekanism.common.Mekanism;
import mekanism.common.integration.MekanismHooks;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

@Mod(value = MekanismExtras.MOD_ID, depends = MekanismHooks.TOP_MOD_ID)
public class MatrixTOPIntegration {

    public MatrixTOPIntegration(IEventBus modEventBus) {
        // Mekanism sends its IMC during the event. Queue ours afterwards so its energy row is already present.
        modEventBus.addListener(InterModEnqueueEvent.class, event -> event.enqueueWork(() -> Mekanism.hooks.theOneProbe.sendImc("getTheOneProbe", MatrixTOPProvider::new)));
    }
}
