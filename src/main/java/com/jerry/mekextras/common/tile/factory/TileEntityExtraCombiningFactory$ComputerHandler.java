package com.jerry.mekextras.common.tile.factory;

import mekanism.api.resource.LargeResourceStack;
import mekanism.common.integration.computer.BaseComputerHelper;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.ComputerMethodFactory;
import mekanism.common.integration.computer.MethodData;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.MethodFactory;

@MethodFactory(
               target = TileEntityExtraCombiningFactory.class)
public class TileEntityExtraCombiningFactory$ComputerHandler extends ComputerMethodFactory<TileEntityExtraCombiningFactory> {

    public TileEntityExtraCombiningFactory$ComputerHandler() {
        register(MethodData.builder("getSecondaryInput", TileEntityExtraCombiningFactory$ComputerHandler::extraSlot$getSecondaryInput).returnType(LargeResourceStack.class).methodDescription("Get the contents of the secondary input slot."));
    }

    public static Object extraSlot$getSecondaryInput(TileEntityExtraCombiningFactory subject,
                                                     BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.extraSlot));
    }
}
