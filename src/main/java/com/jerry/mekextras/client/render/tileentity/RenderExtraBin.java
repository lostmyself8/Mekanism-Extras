package com.jerry.mekextras.client.render.tileentity;

import com.jerry.mekextras.common.inventory.slot.ExtraBinInventorySlot;
import com.jerry.mekextras.common.tile.TileEntityExtraBin;

import mekanism.api.text.EnumColor;
import mekanism.api.text.TextComponentUtil;
import mekanism.client.render.tileentity.MekanismTileEntityRenderer;
import mekanism.client.render.tileentity.RenderBin;
import mekanism.client.render.tileentity.RenderBin.BinRenderState;
import mekanism.common.util.WorldUtils;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.LightCoordsUtil.BrightnessGetter;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class RenderExtraBin extends MekanismTileEntityRenderer<TileEntityExtraBin, BinRenderState> {

    private final ItemModelResolver itemModelResolver;
    private final RenderBin renderer;

    public RenderExtraBin(Context context) {
        this.renderer = new RenderBin(context);
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public BinRenderState createRenderState() {
        return new BinRenderState();
    }

    @Override
    public void extractRenderState(TileEntityExtraBin bin, BinRenderState state, float partialTick, Vec3 cameraPosition, @Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(bin, state, partialTick, cameraPosition, breakProgress);
        Level level = bin.getLevel();
        ExtraBinInventorySlot binSlot = bin.getBinSlot();
        if (level != null && (!binSlot.isEmpty() || binSlot.isLocked())) {
            state.facing = bin.getDirection();
            // position of the block covering the front side
            BlockPos coverPos = state.blockPos.relative(state.facing);
            // if the bin has an item stack and the face isn't covered by a solid side
            Optional<BlockState> blockState = WorldUtils.getBlockState(level, coverPos);
            if (blockState.isEmpty() || !blockState.get().canOcclude() || !blockState.get().isFaceSturdy(level, coverPos, state.facing.getOpposite())) {
                // Calculate lighting based on the light at the block the bin is facing, but using our own block state
                // similar to how BrushableBlockRenderer calculates the light coords
                state.lightCoords = LightCoordsUtil.getLightCoords(BrightnessGetter.DEFAULT, level, bin.getBlockState(), coverPos);
                // Copy from how the campfire renderer calculates the seed
                int seed = (int) state.blockPos.asLong();
                this.itemModelResolver.updateForTopItem(state.item, binSlot.getBinItemType().toStack(), ItemDisplayContext.GUI, level, null, seed);
                state.displayCount = TextComponentUtil.build(binSlot.amountAsInt());
                if (binSlot.isLocked()) {
                    state.displayColor = EnumColor.AQUA.getPackedColor();
                }
            } else {
                // but we should see if we can just put some of this stuff in the should render?
                state.facing = null;
            }
        }
    }

    @Override
    public void submit(BinRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState camera) {
        renderer.submit(state, poseStack, nodeCollector, camera);
    }
}
