package com.jerry.mekextras.common.tile.multiblock;

import com.jerry.mekextras.common.registries.ExtraBlocks;

import mekanism.api.IContentsListener;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.holder.single.ISingleContainerHolder;
import mekanism.common.capabilities.holder.single.ProxiedSingleContainerHolder;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.component.containers.type.IContainerType;
import mekanism.common.integration.computer.BoundMethodHolder;
import mekanism.common.integration.computer.MethodData;
import mekanism.common.integration.computer.MethodRestriction;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.lib.multiblock.MultiblockData.CapabilityOutputTarget;
import mekanism.common.util.text.BooleanStateDisplay.InputOutput;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

import org.jspecify.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TileEntityReinforcedInductionPort extends TileEntityReinforcedInductionCasing {

    private static final Set<String> MATRIX_ENERGY_METHODS = Set.of("getEnergy", "getMaxEnergy", "getEnergyNeeded", "getEnergyFilledPercentage");

    private final Map<Direction, BlockCapabilityCache<EnergyHandler, @Nullable Direction>> energyCapabilityCaches = new EnumMap<>(Direction.class);

    public TileEntityReinforcedInductionPort(BlockPos pos, BlockState state) {
        super(ExtraBlocks.REINFORCED_INDUCTION_PORT, pos, state);
        delaySupplier = NO_DELAY;
    }

    @Override
    protected ISingleContainerHolder<IEnergyContainer> getInitialEnergyContainer(IContentsListener listener) {
        // Don't allow inserting if we are on output mode, or extracting if we are on input mode
        return ProxiedSingleContainerHolder.energy(_ -> !getActive(), _ -> getActive(), _ -> getMultiblock().getEnergyContainer());
    }

    @Override
    public boolean persists(IContainerType<?, ?> type) {
        // Do not handle energy when it comes to syncing it/saving this tile to disk
        if (type == ContainerType.ENERGY) {
            return false;
        }
        return super.persists(type);
    }

    public void addEnergyTargetCapability(ServerLevel level, List<CapabilityOutputTarget<EnergyHandler>> outputTargets, Direction side) {
        BlockCapabilityCache<EnergyHandler, @Nullable Direction> cache = energyCapabilityCaches.get(side);
        if (cache == null) {
            cache = Capabilities.ENERGY.createCache(level, worldPosition.relative(side), side.getOpposite());
            energyCapabilityCaches.put(side, cache);
        }
        outputTargets.add(new CapabilityOutputTarget<>(cache, this::getActive));
    }

    @Override
    public InteractionResult onSneakRightClick(Level level, Player player) {
        boolean oldMode = getActive();
        setActive(!oldMode);
        player.sendOverlayMessage(MekanismLang.INDUCTION_PORT_MODE.translateColored(EnumColor.GRAY, InputOutput.of(oldMode, true)));
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public int getRedstoneLevel() {
        return getMultiblock().getCurrentRedstoneLevel();
    }

    // Methods relating to IComputerTile
    @Override
    public void getComputerMethods(BoundMethodHolder holder) {
        if (!getMultiblock().isFormed()) {
            super.getComputerMethods(holder);
            return;
        }
        // The formed matrix supplies these four queries using its full totals. Binding the inherited
        // long versions as well would make Mekanism reject the duplicate signatures.
        super.getComputerMethods(new BoundMethodHolder() {

            @Override
            public <T> void register(MethodData<T> method, @Nullable WeakReference<T> subject, boolean isHelpMethod) {
                // The destination already owns its help methods, which must reference its own method table.
                if (isHelpMethod || (method.restriction() == MethodRestriction.ENERGY && method.argumentNames().length == 0 && MATRIX_ENERGY_METHODS.contains(method.name()))) {
                    return;
                }
                holder.register(method, subject, false);
            }
        });
    }

    @ComputerMethod(methodDescription = "true -> output, false -> input.")
    boolean getMode() {
        return getActive();
    }

    @ComputerMethod(methodDescription = "true -> output, false -> input")
    void setMode(boolean output) {
        setActive(output);
    }
    // End methods IComputerTile
}
