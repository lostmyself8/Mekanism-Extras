package com.jerry.mekextras.mixin;

import com.jerry.mekextras.common.item.ExtraItemQIODrive;
import com.jerry.mekextras.common.registries.ExtraItems;
import com.jerry.mekextras.common.tier.ExtraQIODriveTier;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.Arrays;
import mekanism.common.tile.qio.TileEntityQIODriveArray;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Encodes Mekanism Extras QIO drives into the native drive-status byte array so they get their own
 * tier models in a QIO Drive Array without adding ModelData properties that other QIO addons
 * could discard. Encoded values are positive multiples of five: Minecraft's BY_ID wrap maps them
 * to DriveStatus.NONE (skipping Mekanism's default grey model), while the Extras baked model
 * decodes the tier and real status from the same byte.
 */
@Mixin(value = TileEntityQIODriveArray.class, remap = false)
public abstract class MixinTileEntityQIODriveArray {
    @Shadow
    @Final
    private byte[] driveStatus;

    @Unique
    private byte[] mekExtra$lastEncoded = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];

    @ModifyReturnValue(method = "onUpdateServer", at = @At("RETURN"), remap = false)
    private boolean mekExtra$encodeDriveStatus(boolean originalChanged) {
        TileEntityQIODriveArray self = (TileEntityQIODriveArray) (Object) this;
        if (self.getLevel() == null || self.getLevel().isClientSide()
                || self.getLevel().getGameTime() % 10L != 0L) {
            return originalChanged;
        }
        byte[] encodedNow = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
        for (int i = 0; i < TileEntityQIODriveArray.DRIVE_SLOTS; i++) {
            ExtraQIODriveTier tier = mekExtra$tierOf(self.getDriveSlots().get(i).getStack());
            if (tier == null) {
                continue;
            }
            int status = driveStatus[i] & 0xFF;
            if (status < DriveStatus.OFFLINE.ordinal() || status > DriveStatus.FULL.ordinal()) {
                status = DriveStatus.OFFLINE.ordinal();
            }
            byte encoded = (byte) ((tier.ordinal() * 4 + status) * 5);
            driveStatus[i] = encoded;
            encodedNow[i] = encoded;
        }
        if (!Arrays.equals(mekExtra$lastEncoded, encodedNow)) {
            mekExtra$lastEncoded = encodedNow;
            return true;
        }
        return originalChanged;
    }

    @Unique
    @Nullable
    private static ExtraQIODriveTier mekExtra$tierOf(ItemStack stack) {
        if (!(stack.getItem() instanceof ExtraItemQIODrive)) {
            return null;
        }
        if (stack.is(ExtraItems.COLLAPSE_QIO_DRIVE.asItem())) {
            return ExtraQIODriveTier.COLLAPSE;
        } else if (stack.is(ExtraItems.GAMMA_QIO_DRIVE.asItem())) {
            return ExtraQIODriveTier.GAMMA;
        } else if (stack.is(ExtraItems.BLACK_HOLE_QIO_DRIVE.asItem())) {
            return ExtraQIODriveTier.BLACK_HOLE;
        } else if (stack.is(ExtraItems.SINGULARITY_QIO_DRIVE.asItem())) {
            return ExtraQIODriveTier.SINGULARITY;
        }
        return null;
    }
}
