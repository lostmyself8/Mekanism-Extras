package com.jerry.mekextras.common.capabilities;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.api.IExtraAlloyInteraction;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;

import org.jetbrains.annotations.Nullable;

public class ExtraCapabilities {

    private ExtraCapabilities() {}

    public static final BlockCapability<IExtraAlloyInteraction, @Nullable Direction> EXTRA_ALLOY_INTERACTION = BlockCapability.createSided(MekanismExtras.rl("extra_alloy_interaction"), IExtraAlloyInteraction.class);
}
