package com.jerry.mekextras.client.model.qiodrive;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.tier.ExtraQIODriveTier;
import java.util.Locale;
import mekanism.client.model.BaseModelCache;
import mekanism.client.model.BaseModelCache.JSONModelData;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import net.neoforged.neoforge.client.event.ModelEvent;

/** Registers the sixteen Extras QIO drive casing models (four tiers, offline/ready/partial/full). */
public final class ExtraQIODriveModelCache extends BaseModelCache {
    public static final ExtraQIODriveModelCache INSTANCE = new ExtraQIODriveModelCache();

    /** Indexed by tier ordinal, then by {@link DriveStatus#ordinal()}. */
    public final JSONModelData[][] DRIVES = new JSONModelData[ExtraQIODriveTier.values().length][DriveStatus.values().length];

    private ExtraQIODriveModelCache() {
        super(MekanismExtras.MOD_ID);
        for (ExtraQIODriveTier tier : ExtraQIODriveTier.values()) {
            String name = tier.name().toLowerCase(Locale.ROOT);
            DRIVES[tier.ordinal()][DriveStatus.OFFLINE.ordinal()] = registerJSON("block/qio_drive/" + name + "_offline");
            DRIVES[tier.ordinal()][DriveStatus.READY.ordinal()] = registerJSON("block/qio_drive/" + name + "_empty");
            DRIVES[tier.ordinal()][DriveStatus.NEAR_FULL.ordinal()] = registerJSON("block/qio_drive/" + name + "_partial");
            DRIVES[tier.ordinal()][DriveStatus.FULL.ordinal()] = registerJSON("block/qio_drive/" + name + "_full");
        }
    }

    public void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        setup(event);
    }

    public void onBakingCompleted(ModelEvent.BakingCompleted event) {
        onBake(event);
    }
}
