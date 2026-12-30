package com.jerry.mekextras.common.network.to_server.button;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.registries.ExtraContainerTypes;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionCasing;

import com.jerry.genextras.common.GenExtraLang;
import com.jerry.genextras.common.registries.GenExtraContainerTypes;
import com.jerry.genextras.common.tile.naquadah.TileEntityNaquadahReactorController;

import mekanism.common.MekanismLang;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeGui;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.PacketUtils;
import mekanism.common.tile.base.TileEntityMekanism;

import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import io.netty.buffer.ByteBuf;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;
import java.util.function.IntFunction;

/// Used for informing the server that a click happened in a GUI and the gui window needs to change
public record ExtraPacketTileButtonPress(ClickedTileButton buttonClicked, BlockPos pos) implements IMekanismPacket {

    public static final Type<ExtraPacketTileButtonPress> TYPE = new Type<>(MekanismExtras.rl("tile_button"));
    public static final StreamCodec<ByteBuf, ExtraPacketTileButtonPress> STREAM_CODEC = StreamCodec.composite(
            ClickedTileButton.STREAM_CODEC, ExtraPacketTileButtonPress::buttonClicked,
            BlockPos.STREAM_CODEC, ExtraPacketTileButtonPress::pos,
            ExtraPacketTileButtonPress::new);

    public ExtraPacketTileButtonPress(ClickedTileButton buttonClicked, BlockEntity tile) {
        this(buttonClicked, tile.getBlockPos());
    }

    @Override
    public Type<ExtraPacketTileButtonPress> type() {
        return TYPE;
    }

    @Override
    public void handle(IPayloadContext context) {
        Player player = context.player();
        if (PacketUtils.blockEntity(context, pos) instanceof TileEntityMekanism tile) {
            MenuProvider provider = buttonClicked.getProvider(tile);
            if (provider != null) {
                player.openMenu(provider);
            }
        }
    }

    public enum ClickedTileButton {

        BACK_BUTTON(tile -> {
            // Special handling to basically reset to the tiles default gui container
            AttributeGui attributeGui = Attribute.get(tile.getBlockHolder(), AttributeGui.class);
            return attributeGui == null ? null : attributeGui.getProvider(tile, false);
        }),
        TAB_MAIN(tile -> {
            if (tile instanceof TileEntityReinforcedInductionCasing) {
                return ExtraContainerTypes.REINFORCED_INDUCTION_MATRIX.getProvider(MekanismLang.MATRIX, tile);
            }
            return null;
        }),
        TAB_HEAT(tile -> tile instanceof TileEntityNaquadahReactorController ? GenExtraContainerTypes.NAQUADAH_REACTOR_HEAT.getProviderNoTileData(GenExtraLang.NAQUADAH_REACTOR, tile) : null),
        TAB_FUEL(tile -> tile instanceof TileEntityNaquadahReactorController ? GenExtraContainerTypes.NAQUADAH_REACTOR_FUEL.getProviderNoTileData(GenExtraLang.NAQUADAH_REACTOR, tile) : null),
        TAB_STATS(tile -> {
            if (tile instanceof TileEntityReinforcedInductionCasing) {
                return ExtraContainerTypes.REINFORCED_MATRIX_STATS.getProviderNoTileData(MekanismLang.MATRIX_STATS, tile);
            } else if (tile instanceof TileEntityNaquadahReactorController) {
                return GenExtraContainerTypes.NAQUADAH_REACTOR_STATS.getProviderNoTileData(GenExtraLang.NAQUADAH_REACTOR, tile);
            }
            return null;
        });

        public static final IntFunction<ClickedTileButton> BY_ID = ByIdMap.continuous(ClickedTileButton::ordinal, values(), OutOfBoundsStrategy.WRAP);
        public static final StreamCodec<ByteBuf, ClickedTileButton> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ClickedTileButton::ordinal);

        private final Function<TileEntityMekanism, @Nullable MenuProvider> providerFromTile;

        ClickedTileButton(Function<TileEntityMekanism, @Nullable MenuProvider> providerFromTile) {
            this.providerFromTile = providerFromTile;
        }

        @Nullable
        public MenuProvider getProvider(TileEntityMekanism tile) {
            return providerFromTile.apply(tile);
        }
    }
}
