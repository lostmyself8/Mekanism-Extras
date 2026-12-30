package com.jerry.genextras.common.tile.naquadah;

import com.jerry.genextras.common.content.naquadah.NaquadahReactorMultiblockData;
import com.jerry.genextras.common.registries.GenExtraBlocks;
import com.jerry.genextras.common.registries.GenExtraDataComponents;
import com.jerry.genextras.common.tile.naquadah.TileEntityNaquadahReactorLogicAdapter.NaquadahReactorLogic;

import mekanism.api.SerializationConstants;
import mekanism.api.text.EnumColor;
import mekanism.api.text.IHasTranslationKey.IHasEnumNameTranslationKey;
import mekanism.api.text.ILangEntry;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.SyncableBoolean;
import mekanism.common.inventory.container.sync.SyncableEnum;
import mekanism.common.tile.interfaces.IHasMode;
import mekanism.generators.common.GeneratorsLang;
import mekanism.generators.common.base.IReactorLogic;
import mekanism.generators.common.base.IReactorLogicMode;
import mekanism.generators.common.registries.GeneratorsDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Redstone;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.event.EventHooks;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;

public class TileEntityNaquadahReactorLogicAdapter extends TileEntityNaquadahReactorCasing implements IReactorLogic<NaquadahReactorLogic>, IHasMode {

    private static final boolean DEFAULT_ACTIVE_COOLED = false;

    public NaquadahReactorLogic logicType = NaquadahReactorLogic.DISABLED;
    private boolean activeCooled = DEFAULT_ACTIVE_COOLED;
    private boolean prevOutputting;

    public TileEntityNaquadahReactorLogicAdapter(BlockPos pos, BlockState state) {
        super(GenExtraBlocks.NAQUADAH_REACTOR_LOGIC_ADAPTER, pos, state);
    }

    @Override
    protected boolean onUpdateServer(ServerLevel level, NaquadahReactorMultiblockData multiblock) {
        boolean needsPacket = super.onUpdateServer(level, multiblock);
        boolean outputting = checkMode();
        if (outputting != prevOutputting) {
            BlockState state = getBlockState();
            Direction side = multiblock.getOutsideSide(worldPosition);
            if (side == null) {
                // Not formed, just update all sides
                level.updateNeighbourForOutputSignal(getBlockPos(), state.getBlock());
            } else if (!EventHooks.onNeighborNotify(level, worldPosition, state, EnumSet.of(side), false).isCanceled()) {
                BlockPos toUpdate = worldPosition.relative(side);
                level.neighborChanged(toUpdate, state.getBlock(), null);
                level.updateNeighborsAtExceptFromFacing(toUpdate, state.getBlock(), side.getOpposite(), null);
            }
            prevOutputting = outputting;
        }
        return needsPacket;
    }

    public int getRedstoneLevel(@Nullable Direction side) {
        if (level != null && !level.isClientSide()) {
            if (side == null || getMultiblock().isPositionOutsideBounds(worldPosition.relative(side))) {
                if (checkMode()) {
                    return Redstone.SIGNAL_MAX;
                }
            }
        }
        return Redstone.SIGNAL_NONE;
    }

    public boolean checkMode() {
        if (level != null && level.isClientSide()) {
            return prevOutputting;
        }
        NaquadahReactorMultiblockData multiblock = getMultiblock();
        if (multiblock.isFormed()) {
            return switch (logicType) {
                case READY -> multiblock.getLastPlasmaTemp() >= multiblock.getIgnitionTemperature(activeCooled);
                case CAPACITY -> multiblock.getLastPlasmaTemp() >= multiblock.getMaxPlasmaTemperature(activeCooled);
                case DEPLETED -> {
                    if (multiblock.fuelTank.isEmpty()) {
                        int injectionPortion = multiblock.getInjectionRate() / 2;
                        // No fuel and no injection rate set, or no fuel and not enough of at least one component
                        yield injectionPortion == 0 || multiblock.naquadahTank.amountAsLong() < injectionPortion || multiblock.uraniumTank.amountAsLong() < injectionPortion;
                    }
                    yield false;
                }
                case DISABLED -> false;
            };
        }
        return false;
    }

    @Override
    public void readSustainedData(ValueInput input) {
        super.readSustainedData(input);
        this.logicType = input.read(SerializationConstants.LOGIC_TYPE, NaquadahReactorLogic.CODEC).orElse(NaquadahReactorLogic.DISABLED);
        activeCooled = input.getBooleanOr(SerializationConstants.ACTIVE_COOLED, DEFAULT_ACTIVE_COOLED);
    }

    @Override
    public void writeSustainedData(ValueOutput output) {
        super.writeSustainedData(output);
        output.store(SerializationConstants.LOGIC_TYPE, NaquadahReactorLogic.CODEC, logicType);
        output.putBoolean(SerializationConstants.ACTIVE_COOLED, activeCooled);
    }

    @Override
    protected void collectImplicitComponents(Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(GenExtraDataComponents.NAQUADAH_LOGIC_TYPE, logicType);
        builder.set(GeneratorsDataComponents.ACTIVE_COOLED, activeCooled);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter input) {
        super.applyImplicitComponents(input);
        logicType = input.getOrDefault(GenExtraDataComponents.NAQUADAH_LOGIC_TYPE, NaquadahReactorLogic.DISABLED);
        activeCooled = input.getOrDefault(GeneratorsDataComponents.ACTIVE_COOLED, DEFAULT_ACTIVE_COOLED);
    }

    @Override
    public void nextMode() {
        activeCooled = !activeCooled;
        markForSave();
    }

    @Override
    public void previousMode() {
        // We only have two modes just flip it
        nextMode();
    }

    @ComputerMethod(nameOverride = "isActiveCooledLogic")
    public boolean isActiveCooled() {
        return activeCooled;
    }

    @Override
    @ComputerMethod(nameOverride = "getLogicMode")
    public NaquadahReactorLogic getMode() {
        return logicType;
    }

    @Override
    @Unmodifiable
    public List<NaquadahReactorLogic> getModes() {
        return NaquadahReactorLogic.VALUES;
    }

    @ComputerMethod(nameOverride = "setLogicMode")
    public void setLogicTypeFromPacket(NaquadahReactorLogic logicType) {
        if (this.logicType != logicType) {
            this.logicType = logicType;
            markForSave();
        }
    }

    @Override
    public void addContainerTrackers(MekanismContainer container) {
        super.addContainerTrackers(container);
        container.track(SyncableEnum.create(NaquadahReactorLogic.BY_ID, NaquadahReactorLogic.DISABLED, this::getMode, value -> logicType = value));
        container.track(SyncableBoolean.create(this::isActiveCooled, value -> activeCooled = value));
        container.track(SyncableBoolean.create(() -> prevOutputting, value -> prevOutputting = value));
    }

    // Methods relating to IComputerTile
    @ComputerMethod
    void setActiveCooledLogic(boolean active) {
        if (activeCooled != active) {
            nextMode();
        }
    }
    // End methods IComputerTile

    public enum NaquadahReactorLogic implements IReactorLogicMode<NaquadahReactorLogic>, IHasEnumNameTranslationKey, StringRepresentable {

        DISABLED(GeneratorsLang.REACTOR_LOGIC_DISABLED, GeneratorsLang.DESCRIPTION_REACTOR_DISABLED, Items.GUNPOWDER),
        READY(GeneratorsLang.REACTOR_LOGIC_READY, GeneratorsLang.DESCRIPTION_REACTOR_READY, Items.REDSTONE),
        CAPACITY(GeneratorsLang.REACTOR_LOGIC_CAPACITY, GeneratorsLang.DESCRIPTION_REACTOR_CAPACITY, Items.REDSTONE),
        DEPLETED(GeneratorsLang.REACTOR_LOGIC_DEPLETED, GeneratorsLang.DESCRIPTION_REACTOR_DEPLETED, Items.REDSTONE);

        /// Cached value of [NaquadahReactorLogic#values()]
        @Unmodifiable
        public static final List<NaquadahReactorLogic> VALUES = List.of(values());
        public static final Codec<NaquadahReactorLogic> CODEC = StringRepresentable.fromEnum(NaquadahReactorLogic::values);
        public static final IntFunction<NaquadahReactorLogic> BY_ID = ByIdMap.continuous(NaquadahReactorLogic::ordinal, values(), OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, NaquadahReactorLogic> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, NaquadahReactorLogic::ordinal);

        private final ILangEntry name;
        private final ILangEntry description;
        private final ItemStackTemplate renderStack;
        private final String serializedName;

        NaquadahReactorLogic(ILangEntry name, ILangEntry description, Item item) {
            this.name = name;
            this.description = description;
            this.renderStack = new ItemStackTemplate(item);
            this.serializedName = name().toLowerCase(Locale.ROOT);
        }

        @Override
        public ItemStack getRenderStack() {
            return renderStack.create();
        }

        @Override
        public String getTranslationKey() {
            return name.getTranslationKey();
        }

        @Override
        public Component getDescription() {
            return description.translate();
        }

        @Override
        public EnumColor getColor() {
            return EnumColor.RED;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
