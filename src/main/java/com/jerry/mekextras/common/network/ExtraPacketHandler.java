package com.jerry.mekextras.common.network;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.network.to_server.ExtraPacketGuiInteract;
import com.jerry.mekextras.common.network.to_server.button.ExtraPacketTileButtonPress;

import com.jerry.genextras.common.network.to_server.PacketGenExtraGuiInteract;

import mekanism.common.lib.Version;
import mekanism.common.network.IMekanismPacket;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ExtraPacketHandler {

    public ExtraPacketHandler(IEventBus modEventBus, Version version) {
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> {
            PayloadRegistrar registrar = event.registrar(version.toString());
            registrar.playToServer(ExtraPacketGuiInteract.TYPE, ExtraPacketGuiInteract.STREAM_CODEC, IMekanismPacket::handle);
            registrar.playToServer(ExtraPacketTileButtonPress.TYPE, ExtraPacketTileButtonPress.STREAM_CODEC, IMekanismPacket::handle);
            if (MekanismExtras.hooks.mekanismGenerators.isLoaded()) {
                registrar.playToServer(PacketGenExtraGuiInteract.TYPE, PacketGenExtraGuiInteract.STREAM_CODEC, IMekanismPacket::handle);
            }
        });
    }
}
