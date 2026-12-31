package com.jerry.mekextras.common.integration.lookingat.theoneprobe;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.integration.lookingat.MatrixEnergyData;

import mekanism.common.integration.lookingat.theoneprobe.TOPEnergyElement;
import mekanism.common.util.WorldUtils;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import mcjty.theoneprobe.api.IElement;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

/** Replaces only Mekanism's existing energy row, preserving the active probe mode and the other providers' elements. */
final class MatrixTOPProvider implements IProbeInfoProvider, Function<ITheOneProbe, @Nullable Void> {

    private static final Identifier ID = MekanismExtras.rl("matrix");

    @Override
    public @Nullable Void apply(ITheOneProbe probe) {
        probe.registerProvider(this);
        probe.registerElementFactory(new MatrixTOPEnergyElement.Factory());
        return null;
    }

    @Override
    public Identifier getID() {
        return ID;
    }

    @Override
    public void addProbeInfo(ProbeMode mode, IProbeInfo info, Player player, Level world, BlockState blockState, IProbeHitData hit) {
        List<IElement> elements = info.getElements();
        for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i) instanceof TOPEnergyElement) {
                MatrixEnergyData energy = MatrixEnergyData.from(WorldUtils.getTileEntity(world, hit.getPos()));
                if (energy != null) {
                    elements.set(i, new MatrixTOPEnergyElement(energy));
                }
                return;
            }
        }
    }
}
