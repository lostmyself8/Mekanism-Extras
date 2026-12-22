package com.jerry.mekanism_extras.common.integration.jade;

import com.jerry.mekanism_extras.common.integration.jade.MatrixJadeData.Energy;
import com.jerry.mekanism_extras.common.util.text.ExtraEnergyDisplay;

import mekanism.client.render.MekanismRenderer;
import mekanism.common.integration.lookingat.LookingAtElement;
import mekanism.common.integration.lookingat.LookingAtUtils;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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

    private final LookingAtElement bar;

    private MatrixJadeTooltip(Energy energy) {
        tag(LookingAtUtils.ENERGY);
        bar = new LookingAtElement(0xFF000000, 0xFFFFFF) {

            private final Component text = ExtraEnergyDisplay.of(energy.stored(), energy.capacity()).getTextComponent();

            @Override
            public int getScaledLevel(int level) {
                return energy.stored().scale(level, energy.capacity());
            }

            @Override
            public TextureAtlasSprite getIcon() {
                return MekanismRenderer.energyIcon;
            }

            @Override
            public Component getText() {
                return text;
            }
        };
    }

    /**
     * Replacing only an existing energy element respects Mekanism's visibility setting and keeps the row in place.
     */
    public static void replace(ITooltip tooltip, CompoundTag serverData) {
        Energy energy = MatrixJadeData.read(serverData);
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
