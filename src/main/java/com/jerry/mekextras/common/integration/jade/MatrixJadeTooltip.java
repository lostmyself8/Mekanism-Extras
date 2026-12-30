package com.jerry.mekextras.common.integration.jade;

import com.jerry.mekextras.common.integration.jade.MatrixJadeData.Energy;
import com.jerry.mekextras.common.util.text.ExtraEnergyDisplay;

import mekanism.common.integration.lookingat.EnergyElement;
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

    private final EnergyElement bar;

    private MatrixJadeTooltip(Energy snapshot) {
        tag(LookingAtUtils.ENERGY);
        bar = new EnergyElement(snapshot.stored().toLong(), snapshot.capacity().toLong()) {

            private final ExtraEnergyDisplay display = ExtraEnergyDisplay.of(snapshot.stored(), snapshot.capacity());

            @Override
            public int getScaledLevel(int level) {
                return snapshot.stored().scale(level, snapshot.capacity());
            }

            @Override
            public Component getText(boolean hasShiftDown) {
                return display.format(hasShiftDown);
            }
        };
        size(bar.getWidth(), bar.getHeight() + 2);
    }

    /**
     * Replacing only an existing energy element respects Mekanism's visibility setting and keeps the row in place.
     */
    public static void replace(ITooltip tooltip, CompoundTag serverData) {
        Energy energy = MatrixJadeData.read(serverData);
        if (energy != null) {
            tooltip.replace(LookingAtUtils.ENERGY, previous -> List.of(List.of(new MatrixJadeTooltip(energy))));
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
