package com.jerry.genextras.client.registries;

import com.jerry.mekextras.MekanismExtras;

import com.jerry.genextras.client.gui.GuiNaquadahReactorController;
import com.jerry.genextras.client.gui.GuiNaquadahReactorFuel;
import com.jerry.genextras.client.gui.GuiNaquadahReactorHeat;
import com.jerry.genextras.client.gui.GuiNaquadahReactorLogicAdapter;
import com.jerry.genextras.client.gui.GuiNaquadahReactorStats;
import com.jerry.genextras.common.registries.GenExtraContainerTypes;
import com.jerry.genextras.common.tile.naquadah.TileEntityNaquadahReactorController;
import com.jerry.genextras.common.tile.naquadah.TileEntityNaquadahReactorLogicAdapter;

import mekanism.client.registration.MenuScreenDeferredRegister;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.MekanismDeferredHolder;

import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;

public class GenExtraMenuScreens {

    private GenExtraMenuScreens() {}

    public static final MenuScreenDeferredRegister SCREENS = new MenuScreenDeferredRegister(MekanismExtras.MOD_ID);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityNaquadahReactorController>, GuiNaquadahReactorController>> NAQUADAH_REACTOR_CONTROLLER = SCREENS.register(GenExtraContainerTypes.NAQUADAH_REACTOR_CONTROLLER, GuiNaquadahReactorController::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityNaquadahReactorController>, GuiNaquadahReactorFuel>> NAQUADAH_REACTOR_FUEL = SCREENS.register(GenExtraContainerTypes.NAQUADAH_REACTOR_FUEL, GuiNaquadahReactorFuel::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityNaquadahReactorController>, GuiNaquadahReactorHeat>> NAQUADAH_REACTOR_HEAT = SCREENS.register(GenExtraContainerTypes.NAQUADAH_REACTOR_HEAT, GuiNaquadahReactorHeat::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityNaquadahReactorLogicAdapter>, GuiNaquadahReactorLogicAdapter>> NAQUADAH_REACTOR_LOGIC_ADAPTER = SCREENS.register(GenExtraContainerTypes.NAQUADAH_REACTOR_LOGIC_ADAPTER, GuiNaquadahReactorLogicAdapter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityNaquadahReactorController>, GuiNaquadahReactorStats>> NAQUADAH_REACTOR_STATS = SCREENS.register(GenExtraContainerTypes.NAQUADAH_REACTOR_STATS, GuiNaquadahReactorStats::new);
}
