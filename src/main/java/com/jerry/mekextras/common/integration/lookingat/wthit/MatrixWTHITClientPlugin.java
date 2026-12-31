package com.jerry.mekextras.common.integration.lookingat.wthit;

import com.jerry.mekextras.common.integration.lookingat.MatrixEnergyElement;
import com.jerry.mekextras.common.tile.multiblock.TileEntityReinforcedInductionCasing;

import mekanism.common.integration.lookingat.EnergyElement;
import mekanism.common.integration.lookingat.wthit.WTHITLookingAtHelper;
import mekanism.common.tile.prefab.TileEntityStructuralMultiblock;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IDataReader;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import org.jspecify.annotations.Nullable;

/**
 * Updates Mekanism's decoded bar before its body provider applies the user's visibility settings.
 */
@SuppressWarnings("unused")// 在json中被使用
public final class MatrixWTHITClientPlugin implements IWailaClientPlugin {

    @Override
    public void register(IClientRegistrar registration) {
        // WTHIT runs block providers before block entity providers within each section.
        // Use the head phase so Mekanism's block body provider sees the exact totals.
        IBlockComponentProvider provider = new IBlockComponentProvider() {

            @Override
            public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
                IDataReader reader = accessor.getData();
                replace(reader.get(WTHITLookingAtHelper.TYPE), reader.get(MatrixWTHITData.TYPE));
            }
        };
        registration.head(provider, TileEntityReinforcedInductionCasing.class);
        registration.head(provider, TileEntityStructuralMultiblock.class);
    }

    static void replace(@Nullable WTHITLookingAtHelper helper, @Nullable MatrixWTHITData data) {
        if (helper == null || data == null) {
            return;
        }
        for (int i = 0; i < helper.elements.size(); i++) {
            if (helper.elements.get(i) instanceof EnergyElement element) {
                if (!(element instanceof MatrixEnergyElement matrix) || !matrix.getData().equals(data.energy())) {
                    helper.elements.set(i, new MatrixEnergyElement(data.energy()));
                }
                return;
            }
        }
    }
}
