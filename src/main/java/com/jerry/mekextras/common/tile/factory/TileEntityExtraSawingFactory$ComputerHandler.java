package com.jerry.mekextras.common.tile.factory;

import mekanism.api.resource.LargeResourceStack;
import mekanism.common.integration.computer.BaseComputerHelper;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.ComputerMethodFactory;
import mekanism.common.integration.computer.MethodData;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.MethodFactory;

@MethodFactory(
               target = TileEntityExtraSawingFactory.class)
public class TileEntityExtraSawingFactory$ComputerHandler extends ComputerMethodFactory<TileEntityExtraSawingFactory> {

    private final String[] NAMES_process = new String[] { "process" };

    private final Class[] TYPES_1980e = new Class[] { int.class };

    public TileEntityExtraSawingFactory$ComputerHandler() {
        register(MethodData.builder("getSecondaryOutput", TileEntityExtraSawingFactory$ComputerHandler::getSecondaryOutputSlot$getSecondaryOutput).returnType(LargeResourceStack.class).methodDescription("Get the contents of the secondary output slot.").arguments(NAMES_process, TYPES_1980e));
    }

    public static Object getSecondaryOutputSlot$getSecondaryOutput(TileEntityExtraSawingFactory subject,
                                                                   BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.getSecondaryOutputSlot(helper.getInt(0))));
    }
}
