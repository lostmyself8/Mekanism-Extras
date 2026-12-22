package com.jerry.mekanism_extras.common.tile.multiblock;

import com.jerry.mekanism_extras.common.content.matrix.ExtraMatrixMultiblockData;
import com.jerry.mekanism_extras.common.registries.ExtraBlocks;

import mekanism.api.IContentsListener;
import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.energy.ProxiedEnergyContainerHolder;
import mekanism.common.integration.computer.BoundMethodHolder;
import mekanism.common.integration.computer.MethodData;
import mekanism.common.integration.computer.MethodRestriction;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.lib.multiblock.IMultiblockEjector;
import mekanism.common.tile.base.SubstanceType;
import mekanism.common.util.CableUtils;
import mekanism.common.util.text.BooleanStateDisplay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;

public class TileEntityReinforcedInductionPort extends TileEntityReinforcedInductionCasing implements IMultiblockEjector {

    private static final Set<String> MATRIX_ENERGY_METHODS = Set.of("getEnergy", "getMaxEnergy", "getEnergyNeeded", "getEnergyFilledPercentage");

    private Set<Direction> outputDirections = Collections.emptySet();

    public TileEntityReinforcedInductionPort(BlockPos pos, BlockState state) {
        super(ExtraBlocks.REINFORCED_INDUCTION_PORT, pos, state);
        delaySupplier = NO_DELAY;
    }

    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener) {
        // Don't allow inserting if we are on output mode, or extracting if we are on input mode
        return ProxiedEnergyContainerHolder.create(side -> !getActive(), side -> getActive(), side -> getMultiblock().getEnergyContainers(side));
    }

    @Override
    protected boolean onUpdateServer(ExtraMatrixMultiblockData multiblock) {
        boolean needsPacket = super.onUpdateServer(multiblock);
        if (multiblock.isFormed() && getActive()) {
            CableUtils.emit(outputDirections, multiblock.getEnergyContainer(), this);
        }
        return needsPacket;
    }

    @Override
    public boolean persists(SubstanceType type) {
        // Do not handle energy when it comes to syncing it/saving this tile to disk
        if (type == SubstanceType.ENERGY) {
            return false;
        }
        return super.persists(type);
    }

    @Override
    public void setEjectSides(Set<Direction> sides) {
        outputDirections = sides;
    }

    @Override
    public InteractionResult onSneakRightClick(Player player) {
        if (!isRemote()) {
            boolean oldMode = getActive();
            setActive(!oldMode);
            player.displayClientMessage(MekanismLang.INDUCTION_PORT_MODE.translateColored(EnumColor.GRAY, BooleanStateDisplay.InputOutput.of(oldMode, true)), true);
        }
        return InteractionResult.SUCCESS;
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
        // FloatingLong versions as well would make Mekanism reject the duplicate signatures.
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
    // TODO change this to enum?
    boolean getMode() {
        return getActive();
    }

    @ComputerMethod(methodDescription = "true -> output, false -> input")
    void setMode(boolean output) {
        setActive(output);
    }
    // End methods IComputerTile
}
