package com.jerry.mekanism_extras.common.integration.lookingat.jade;

import com.jerry.mekanism_extras.common.integration.lookingat.MatrixEnergyData;
import com.jerry.mekanism_extras.common.integration.lookingat.MatrixEnergyElement;

import mekanism.common.integration.lookingat.LookingAtUtils;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec2;

import com.mojang.blaze3d.vertex.PoseStack;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.IElement;

import java.util.List;

/**
 * Uses the original Mekanism bar layout while rendering both quantities from the same exact snapshot.
 */
public final class MatrixJadeTooltip extends Element {

    private final MatrixEnergyElement bar;

    private MatrixJadeTooltip(MatrixEnergyData energy) {
        tag(LookingAtUtils.ENERGY);
        bar = new MatrixEnergyElement(energy);
    }

    /**
     * Replacing only an existing energy element respects Mekanism's visibility setting and keeps the row in place.
     */
    public static void replace(ITooltip tooltip, CompoundTag serverData) {
        MatrixEnergyData energy = MatrixJadeData.read(serverData);
        if (energy == null) {
            return;
        }
        for (int row = 0; row < tooltip.size(); row++) {
            List<IElement> elements = tooltip.get(row, Align.LEFT);
            for (int index = 0; index < elements.size(); index++) {
                if (LookingAtUtils.ENERGY.equals(elements.get(index).getTag())) {
                    elements.set(index, new MatrixJadeTooltip(energy));
                    return;
                }
            }
        }
    }

    @Override
    public Vec2 getSize() {
        return new Vec2(bar.getWidth(), bar.getHeight() + 2);
    }

    @Override
    public String getMessage() {
        return bar.getText().getString();
    }

    @Override
    public void render(GuiGraphics graphics, float x, float y, float maxX, float maxY) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        try {
            pose.translate(x, y, 0);
            bar.render(graphics, 0, 1);
        } finally {
            pose.popPose();
        }
    }
}
