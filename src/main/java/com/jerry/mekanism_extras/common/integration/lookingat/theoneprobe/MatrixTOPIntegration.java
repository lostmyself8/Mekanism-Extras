package com.jerry.mekanism_extras.common.integration.lookingat.theoneprobe;

import com.jerry.mekanism_extras.MekanismExtras;

import mekanism.common.Mekanism;
import mekanism.common.integration.MekanismHooks;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;

/**
 * Defers TOP registration until Mekanism has sent its own provider during the parallel IMC event.
 */
@EventBusSubscriber(modid = MekanismExtras.MOD_ID, bus = Bus.MOD)
public final class MatrixTOPIntegration {

    private MatrixTOPIntegration() {}

    @SubscribeEvent
    public static void enqueue(InterModEnqueueEvent event) {
        if (Mekanism.hooks.TOPLoaded) {
            event.enqueueWork(() -> InterModComms.sendTo(MekanismExtras.MOD_ID, MekanismHooks.TOP_MOD_ID, "getTheOneProbe", MatrixTOPProvider::new));
        }
    }
}
