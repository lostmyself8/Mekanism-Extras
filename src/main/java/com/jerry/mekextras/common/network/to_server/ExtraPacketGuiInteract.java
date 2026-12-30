package com.jerry.mekextras.common.network.to_server;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.tile.factory.TileEntityExtraFactory;

import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.PacketUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import io.netty.buffer.ByteBuf;

import java.util.function.IntFunction;

public record ExtraPacketGuiInteract(ExtraGuiInteraction interaction, BlockPos pos) implements IMekanismPacket {

    public static final Type<ExtraPacketGuiInteract> TYPE = new Type<>(MekanismExtras.rl("gui_interact"));
    public static final StreamCodec<ByteBuf, ExtraPacketGuiInteract> STREAM_CODEC = StreamCodec.composite(
            ExtraGuiInteraction.STREAM_CODEC, ExtraPacketGuiInteract::interaction,
            BlockPos.STREAM_CODEC, ExtraPacketGuiInteract::pos,
            ExtraPacketGuiInteract::new);

    public ExtraPacketGuiInteract(ExtraGuiInteraction interaction, BlockEntity tile) {
        this(interaction, tile.getBlockPos());
    }

    @Override
    public Type<ExtraPacketGuiInteract> type() {
        return TYPE;
    }

    @Override
    public void handle(IPayloadContext context) {
        if (PacketUtils.blockEntity(context, pos) instanceof TileEntityExtraFactory<?> factory) {
            switch (interaction) {
                case AUTO_SORT_BUTTON -> factory.toggleSorting();
            }
        }
    }

    public enum ExtraGuiInteraction {

        AUTO_SORT_BUTTON;

        public static final IntFunction<ExtraGuiInteraction> BY_ID = ByIdMap.continuous(ExtraGuiInteraction::ordinal, values(), OutOfBoundsStrategy.WRAP);
        public static final StreamCodec<ByteBuf, ExtraGuiInteraction> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraGuiInteraction::ordinal);
    }
}
