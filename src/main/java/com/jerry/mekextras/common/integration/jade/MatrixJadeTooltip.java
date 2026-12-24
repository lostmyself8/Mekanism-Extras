package com.jerry.mekextras.common.integration.jade;

import com.jerry.mekextras.common.integration.jade.MatrixJadeData.Energy;
import com.jerry.mekextras.common.util.text.ExtraEnergyDisplay;

import mekanism.client.render.MekanismRenderer;
import mekanism.common.integration.lookingat.LookingAtElement;
import mekanism.common.integration.lookingat.LookingAtUtils;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.Element;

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
            public ResourceLocation getID() {
                return LookingAtUtils.ENERGY;
            }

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
        if (energy != null) {
            tooltip.replace(LookingAtUtils.ENERGY, previous -> List.of(List.of(new MatrixJadeTooltip(energy))));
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
        bar.render(graphics, Mth.floor(x), Mth.floor(y) + 1);
    }
}
