package com.jerry.mekextras.mixin.client;

import com.jerry.mekextras.client.model.qiodrive.ExtraQIODriveModelCache;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.ArrayList;
import java.util.List;
import mekanism.client.model.BaseModelCache.JSONModelData;
import mekanism.client.model.baked.DriveArrayBakedModel;
import mekanism.client.model.baked.ExtensionBakedModel;
import mekanism.client.render.lib.Quad;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.tile.qio.TileEntityQIODriveArray;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Appends the tier-colored Mekanism Extras drive models to QIO Drive Array slots carrying them. */
@Mixin(value = ExtensionBakedModel.class, remap = false)
public abstract class MixinExtensionBakedModel {
    @Unique
    private static final float[][] mekExtra$PLACEMENTS = {
            {0, 6F / 16}, {-2F / 16, 6F / 16}, {-4F / 16, 6F / 16}, {-7F / 16, 6F / 16}, {-9F / 16, 6F / 16}, {-11F / 16, 6F / 16},
            {0, 0}, {-2F / 16, 0}, {-4F / 16, 0}, {-7F / 16, 0}, {-9F / 16, 0}, {-11F / 16, 0}
    };

    @ModifyReturnValue(
            method = "getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;",
            at = @At("RETURN"),
            remap = false
    )
    private List<BakedQuad> mekExtra$appendExtraDrives(List<BakedQuad> original, @Nullable BlockState state,
            @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        if (!((Object) this instanceof DriveArrayBakedModel) || state == null || side != null) {
            return original;
        }
        byte[] statuses = data.get(TileEntityQIODriveArray.DRIVE_STATUS_PROPERTY);
        if (statuses == null) {
            return original;
        }
        boolean any = false;
        for (byte b : statuses) {
            if (mekExtra$isEncoded(b)) {
                any = true;
                break;
            }
        }
        if (!any) {
            return original;
        }
        if (original == null) {
            return null;
        }
        List<BakedQuad> result = new ArrayList<>(original);
        QuadTransformation rotation = QuadTransformation.rotate(Attribute.getFacing(state));
        boolean added = false;
        JSONModelData[][] allModels = ExtraQIODriveModelCache.INSTANCE.DRIVES;
        for (int i = 0; i < Math.min(statuses.length, mekExtra$PLACEMENTS.length); i++) {
            int encoded = statuses[i] & 0xFF;
            if (!mekExtra$isEncoded(encoded)) {
                continue;
            }
            int packed = encoded / 5 - 1;
            int tierIndex = packed / 4;
            int statusIndex = packed % 4 + 1;
            if (tierIndex < 0 || tierIndex >= allModels.length) {
                continue;
            }
            JSONModelData[] models = allModels[tierIndex];
            if (statusIndex <= 0 || statusIndex >= models.length) {
                continue;
            }
            JSONModelData model = models[statusIndex];
            if (model == null || model.getBakedModel() == null) {
                continue;
            }
            float[] translation = mekExtra$PLACEMENTS[i];
            QuadTransformation transformation = QuadTransformation.translate(translation[0], translation[1], 0);
            for (BakedQuad bakedQuad : model.getQuads(state, side, rand, ModelData.EMPTY, renderType)) {
                Quad quad = new Quad(bakedQuad);
                if (quad.transform(transformation, rotation)) {
                    result.add(quad.bake());
                } else {
                    result.add(bakedQuad);
                }
                added = true;
            }
        }
        if (added) {
            return result;
        }
        return original;
    }

    @Unique
    private static boolean mekExtra$isEncoded(int value) {
        return value > 0 && value <= 80 && value % 5 == 0;
    }
}
