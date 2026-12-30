package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.block.BlockExtraEnergyCube;
import com.jerry.mekextras.common.tile.TileEntityExtraEnergyCube;

import mekanism.common.block.BlockEnergyCube;
import mekanism.common.util.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockEnergyCube.class, remap = false)
public abstract class MixinBlockEnergyCube {

    // During an upgrade vanilla may query the old state after the replacement tile was installed.
    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void mekextras$upgradedCubeShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context,
                                             CallbackInfoReturnable<VoxelShape> cir) {
        if (WorldUtils.getTileEntity(level, pos) instanceof TileEntityExtraEnergyCube cube) {
            BlockState replacement = cube.getBlockState();
            if (replacement.getBlock() instanceof BlockExtraEnergyCube) {
                cir.setReturnValue(replacement.getShape(level, pos, context));
            }
        }
    }
}
