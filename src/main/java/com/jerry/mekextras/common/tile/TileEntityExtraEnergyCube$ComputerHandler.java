package com.jerry.mekextras.common.tile;

import mekanism.api.resource.LargeResourceStack;
import mekanism.common.integration.computer.BaseComputerHelper;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.ComputerMethodFactory;
import mekanism.common.integration.computer.MethodData;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.MethodFactory;

@MethodFactory(
               target = TileEntityExtraEnergyCube.class)
public class TileEntityExtraEnergyCube$ComputerHandler extends ComputerMethodFactory<TileEntityExtraEnergyCube> {

    public TileEntityExtraEnergyCube$ComputerHandler() {
        register(MethodData.builder("getChargeItem", TileEntityExtraEnergyCube$ComputerHandler::chargeSlot$getChargeItem).returnType(LargeResourceStack.class).methodDescription("Get the contents of the charge slot."));
        register(MethodData.builder("getDischargeItem", TileEntityExtraEnergyCube$ComputerHandler::dischargeSlot$getDischargeItem).returnType(LargeResourceStack.class).methodDescription("Get the contents of the discharge slot."));
    }

    public static Object chargeSlot$getChargeItem(TileEntityExtraEnergyCube subject,
                                                  BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.chargeSlot));
    }

    public static Object dischargeSlot$getDischargeItem(TileEntityExtraEnergyCube subject,
                                                        BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.dischargeSlot));
    }
}
