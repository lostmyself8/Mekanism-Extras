package com.jerry.mekextras.client.render.tileentity;

import com.jerry.mekextras.common.tier.TierColor;
import com.jerry.mekextras.common.tile.TileEntityExtraEnergyCube;

import mekanism.client.render.tileentity.MekanismTileEntityRenderer;
import mekanism.client.render.tileentity.RenderEnergyCube;
import mekanism.client.render.tileentity.RenderEnergyCube.EnergyCubeRenderState;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jspecify.annotations.Nullable;

public class RenderExtraEnergyCube extends MekanismTileEntityRenderer<TileEntityExtraEnergyCube, EnergyCubeRenderState> {

    private final RenderEnergyCube renderer = new RenderEnergyCube();

    @Override
    public EnergyCubeRenderState createRenderState() {
        return new EnergyCubeRenderState();
    }

    @Override
    public void extractRenderState(TileEntityExtraEnergyCube cube, EnergyCubeRenderState state, float partialTick, Vec3 cameraPosition,
                                   @Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(cube, state, partialTick, cameraPosition, breakProgress);
        state.coreTint = TierColor.getPackedColor(cube.getAdvanceTier(), cube.getEnergyScale());
        state.animationTime = getAnimationTime(cube, partialTick);
    }

    @Override
    public void submit(EnergyCubeRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState camera) {
        renderer.submit(state, poseStack, nodeCollector, camera);
    }

    @Override
    public boolean shouldRender(TileEntityExtraEnergyCube tile, Vec3 camera) {
        return tile.getEnergyScale() > 0 && super.shouldRender(tile, camera);
    }
}
