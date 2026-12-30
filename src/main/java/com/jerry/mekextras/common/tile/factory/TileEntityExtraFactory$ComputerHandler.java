package com.jerry.mekextras.common.tile.factory;

import mekanism.api.resource.LargeResourceStack;
import mekanism.common.integration.computer.BaseComputerHelper;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.ComputerMethodFactory;
import mekanism.common.integration.computer.MethodData;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.MethodFactory;

@MethodFactory(
               target = TileEntityExtraFactory.class)
public class TileEntityExtraFactory$ComputerHandler extends ComputerMethodFactory<TileEntityExtraFactory> {

    private final String[] NAMES_process = new String[] { "process" };

    private final String[] NAMES_enabled = new String[] { "enabled" };

    private final Class[] TYPES_3db6c47 = new Class[] { boolean.class };

    private final Class[] TYPES_1980e = new Class[] { int.class };

    public TileEntityExtraFactory$ComputerHandler() {
        register(MethodData.builder("getEnergyItem", TileEntityExtraFactory$ComputerHandler::energySlot$getEnergyItem).returnType(LargeResourceStack.class).methodDescription("Get the contents of the energy slot."));
        register(MethodData.builder("isAutoSortEnabled", TileEntityExtraFactory$ComputerHandler::isAutoSortEnabled_0).returnType(boolean.class));
        register(MethodData.builder("getEnergyUsage", TileEntityExtraFactory$ComputerHandler::getEnergyUsage_0).returnType(long.class).methodDescription("Get the energy used in the last tick by the machine"));
        register(MethodData.builder("setAutoSort", TileEntityExtraFactory$ComputerHandler::setAutoSort_1).requiresPublicSecurity().arguments(NAMES_enabled, TYPES_3db6c47));
        register(MethodData.builder("getRecipeProgress", TileEntityExtraFactory$ComputerHandler::getRecipeProgress_1).returnType(int.class).arguments(NAMES_process, TYPES_1980e));
        register(MethodData.builder("getInput", TileEntityExtraFactory$ComputerHandler::getInputSlot$getInput).returnType(LargeResourceStack.class).methodDescription("Get the contents of the input slot.").arguments(NAMES_process, TYPES_1980e));
        register(MethodData.builder("getOutput", TileEntityExtraFactory$ComputerHandler::getOutputSlot$getOutput).returnType(LargeResourceStack.class).methodDescription("Get the contents of the output slot.").arguments(NAMES_process, TYPES_1980e));
    }

    public static Object energySlot$getEnergyItem(TileEntityExtraFactory subject,
                                                  BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.energySlot));
    }

    public static Object isAutoSortEnabled_0(TileEntityExtraFactory subject, BaseComputerHelper helper)
                                                                                                        throws ComputerException {
        return helper.convert(subject.isSorting());
    }

    public static Object getEnergyUsage_0(TileEntityExtraFactory subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.getLastUsage());
    }

    public static Object setAutoSort_1(TileEntityExtraFactory subject, BaseComputerHelper helper) throws ComputerException {
        subject.setAutoSort(helper.getBoolean(0));
        return helper.voidResult();
    }

    public static Object getRecipeProgress_1(TileEntityExtraFactory subject, BaseComputerHelper helper)
                                                                                                        throws ComputerException {
        return helper.convert(subject.getRecipeProgress(helper.getInt(0)));
    }

    public static Object getInputSlot$getInput(TileEntityExtraFactory subject, BaseComputerHelper helper)
                                                                                                          throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.getInputSlot(helper.getInt(0))));
    }

    public static Object getOutputSlot$getOutput(TileEntityExtraFactory subject, BaseComputerHelper helper)
                                                                                                            throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.getOutputSlot(helper.getInt(0))));
    }
}
