package com.jerry.mekextras.common.integration.lookingat.jade;

import com.jerry.mekextras.common.integration.lookingat.MatrixEnergyData;
import com.jerry.mekextras.common.integration.lookingat.MatrixEnergyElement;

import mekanism.common.integration.lookingat.LookingAtUtils;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.Element;

import java.util.List;

/**
 * Uses the original Mekanism bar layout while rendering both quantities from the same exact snapshot.
 */
public final class MatrixJadeTooltip extends Element {

    private final MatrixEnergyElement bar;

    private MatrixJadeTooltip(MatrixEnergyData snapshot) {
        bar = new MatrixEnergyElement(snapshot);
    }

    private static Element create(MatrixEnergyData snapshot) {
        MatrixJadeTooltip element = new MatrixJadeTooltip(snapshot);
        // Jade uses the wrapper returned by size() for layout and tag lookup.
        return element.size(element.bar.getWidth(), element.bar.getHeight() + 2).tag(LookingAtUtils.ENERGY);
    }

    /**
     * Replacing only an existing energy element respects Mekanism's visibility setting and keeps the row in place.
     */
    public static void replace(ITooltip tooltip, CompoundTag serverData) {
        MatrixEnergyData energy = MatrixJadeData.read(serverData);
        if (energy != null) {
            tooltip.replace(LookingAtUtils.ENERGY, _ -> List.of(List.of(create(energy))));
        }
    }

    @Override
    public Component getNarration() {
        return bar.getText(false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        bar.render(graphics, getX(), getY() + 1);
    }
}
