package com.jerry.mekextras.client.events;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.client.model.qiodrive.ExtraQIODriveModelCache;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = MekanismExtras.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class QIODriveModelEvents {
    private QIODriveModelEvents() {
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        ExtraQIODriveModelCache.INSTANCE.onRegisterAdditional(event);
    }

    @SubscribeEvent
    public static void onModelsBaked(ModelEvent.BakingCompleted event) {
        ExtraQIODriveModelCache.INSTANCE.onBakingCompleted(event);
    }
}
