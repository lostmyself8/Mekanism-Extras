package com.jerry.mekanism_extras.common.integration.lookingat.wthit;

import com.jerry.mekanism_extras.MekanismExtras;
import com.jerry.mekanism_extras.common.integration.lookingat.MatrixEnergyData;
import com.jerry.mekanism_extras.common.integration.lookingat.MatrixEnergyElement;
import com.jerry.mekanism_extras.common.tile.multiblock.TileEntityReinforcedInductionCasing;
import com.jerry.mekanism_extras.mixin.WTHITLookingAtHelperAccessor;

import mekanism.common.integration.lookingat.EnergyElement;
import mekanism.common.integration.lookingat.wthit.WTHITLookingAtHelper;
import mekanism.common.tile.prefab.TileEntityStructuralMultiblock;

import net.minecraft.world.level.block.entity.BlockEntity;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataReader;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IRegistrar;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaPlugin;
import mcp.mobius.waila.api.TooltipPosition;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Provides exact reinforced matrix energy while retaining Mekanism's visibility settings and tooltip layout.
 */
@SuppressWarnings("deprecation") // Use the same WTHIT 8.x registration API as Mekanism 10.4.
public final class MatrixWTHITPlugin implements IWailaPlugin, IDataProvider<BlockEntity>, IBlockComponentProvider {

    @Override
    public void register(IRegistrar registration) {
        registration.addDataType(MekanismExtras.rl("matrix_energy"), MatrixWTHITData.class, MatrixWTHITData::read);
        registration.addBlockData(this, TileEntityReinforcedInductionCasing.class);
        registration.addBlockData(this, TileEntityStructuralMultiblock.class);
        // Block providers run before block entity providers in each phase. Replace the bar before Mekanism's BODY
        // phase.
        registration.addComponent(this, TooltipPosition.HEAD, TileEntityReinforcedInductionCasing.class);
        registration.addComponent(this, TooltipPosition.HEAD, TileEntityStructuralMultiblock.class);
    }

    @Override
    public void appendData(IDataWriter writer, IServerAccessor<BlockEntity> accessor, IPluginConfig config) {
        MatrixEnergyData energy = MatrixEnergyData.from(accessor.getTarget());
        if (energy != null) {
            writer.add(MatrixWTHITData.class, result -> result.add(new MatrixWTHITData(energy)));
        }
    }

    @Override
    public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        IDataReader reader = accessor.getData();
        replace(reader.get(WTHITLookingAtHelper.class), reader.get(MatrixWTHITData.class));
    }

    static void replace(@Nullable WTHITLookingAtHelper helper, @Nullable MatrixWTHITData data) {
        if (helper == null || data == null) {
            return;
        }
        List<Object> elements = ((WTHITLookingAtHelperAccessor) helper).mekanismExtras$getElements();
        for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i) instanceof EnergyElement element) {
                if (!(element instanceof MatrixEnergyElement matrix) || !matrix.getData().equals(data.energy())) {
                    elements.set(i, new MatrixEnergyElement(data.energy()));
                }
                return;
            }
        }
    }
}
