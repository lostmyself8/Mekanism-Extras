package com.jerry.genextras.client.registries;

import com.jerry.mekextras.MekanismExtras;

import com.jerry.genextras.client.render.RenderNaquadahReactor;
import com.jerry.genextras.client.render.RenderNaquadahReactor.NaquadahRenderState;
import com.jerry.genextras.common.registries.GenExtraTileEntityTypes;
import com.jerry.genextras.common.tile.naquadah.TileEntityNaquadahReactorController;

import mekanism.client.registration.BlockEntityRendererDeferredRegister;
import mekanism.common.registration.MekanismDeferredHolder;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class GenExtraBlockEntityRenderers {

    private GenExtraBlockEntityRenderers() {}

    public static final BlockEntityRendererDeferredRegister RENDERERS = new BlockEntityRendererDeferredRegister(MekanismExtras.MOD_ID);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityNaquadahReactorController, NaquadahRenderState>> NAQUADAH_REACTOR_CONTROLLER = RENDERERS.registerSimple(GenExtraTileEntityTypes.NAQUADAH_REACTOR_CONTROLLER, RenderNaquadahReactor::new);
}
