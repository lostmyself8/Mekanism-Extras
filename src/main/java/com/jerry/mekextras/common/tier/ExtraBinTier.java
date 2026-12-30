package com.jerry.mekextras.common.tier;

import com.jerry.mekextras.api.tier.AdvancedTier;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.util.text.TextUtils;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntFunction;

public enum ExtraBinTier implements IAdvancedStorageTier, TooltipProvider {

    ABSOLUTE(AdvancedTier.ABSOLUTE, 1_048_576),// x4
    SUPREME(AdvancedTier.SUPREME, 8_388_608),// x8
    COSMIC(AdvancedTier.COSMIC, 134_217_728),// x16
    INFINITE(AdvancedTier.INFINITE, Integer.MAX_VALUE); // x16

    @Unmodifiable
    public static final List<ExtraBinTier> VALUES = List.of(values());
    public static final IntFunction<ExtraBinTier> BY_ID = ByIdMap.continuous(ExtraBinTier::ordinal, values(), OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ExtraBinTier> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ExtraBinTier::ordinal);
    public static final Codec<ExtraBinTier> CODEC = StringRepresentable.fromEnum(ExtraBinTier::values);

    private final String serializedName;
    private final int advanceStorage;
    private final AdvancedTier advancedTier;
    @Nullable
    private CachedIntValue storageReference;

    ExtraBinTier(AdvancedTier advancedTier, int storage) {
        serializedName = name().toLowerCase(Locale.ROOT);
        this.advancedTier = advancedTier;
        this.advanceStorage = storage;
    }

    @Override
    public AdvancedTier getAdvanceTier() {
        return advancedTier;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    @Override
    public long getCapacity() {
        return storageReference == null ? getAdvanceStorage() : storageReference.getOrDefault();
    }

    @Override
    public int getTransferRate() {
        return Integer.MAX_VALUE;
    }

    public int getAdvanceStorage() {
        return advanceStorage;
    }

    @Override
    public void addToTooltip(TooltipContext context, Consumer<Component> builder, TooltipFlag flag, DataComponentGetter components) {
        var items = components.get(MekanismDataComponents.ATTACHED_ITEMS);
        if (items != null && items.hasNonEmptyContents()) {
            var contents = items.get(0);
            builder.accept(MekanismLang.STORING.translateColored(EnumColor.BRIGHT_GREEN, EnumColor.GRAY, contents.resource()));
            builder.accept(MekanismLang.ITEM_AMOUNT.translateColored(EnumColor.PURPLE, EnumColor.GRAY, TextUtils.format(contents.amount())));
        } else {
            builder.accept(MekanismLang.EMPTY.translateColored(EnumColor.DARK_RED));
        }
        addCapacityTooltip(builder, MekanismLang.CAPACITY_ITEMS);
    }

    public void setConfigReference(CachedIntValue storageReference) {
        this.storageReference = storageReference;
    }
}
