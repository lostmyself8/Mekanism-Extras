package com.jerry.mekanism_extras.common.content.matrix;

import mekanism.common.integration.computer.BaseComputerHelper;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.ComputerMethodFactory;
import mekanism.common.integration.computer.MethodData;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.MethodFactory;

import net.minecraft.world.item.ItemStack;

@MethodFactory(target = ExtraMatrixMultiblockData.class)
public class ExtraMatrixMultiblockData$ComputerHandler extends ComputerMethodFactory<ExtraMatrixMultiblockData> {

    public ExtraMatrixMultiblockData$ComputerHandler() {
        register(MethodData.builder("getInputItem", ExtraMatrixMultiblockData$ComputerHandler::energyInputSlot$getInputItem).returnType(ItemStack.class).methodDescription("Get the contents of the input slot."));
        register(MethodData.builder("getOutputItem", ExtraMatrixMultiblockData$ComputerHandler::energyOutputSlot$getOutputItem).returnType(ItemStack.class).methodDescription("Get the contents of the output slot."));
        register(MethodData.builder("getEnergy", ExtraMatrixMultiblockData$ComputerHandler::getEnergy_0).returnType(Number.class));
        register(MethodData.builder("getExactEnergy", ExtraMatrixMultiblockData$ComputerHandler::getExactEnergy_0).returnType(String.class).methodDescription(ExtraMatrixMultiblockData.EXACT_ENERGY_DESCRIPTION));
        register(MethodData.builder("getMaxEnergy", ExtraMatrixMultiblockData$ComputerHandler::getMaxEnergy_0).returnType(Number.class));
        register(MethodData.builder("getExactMaxEnergy", ExtraMatrixMultiblockData$ComputerHandler::getExactMaxEnergy_0).returnType(String.class).methodDescription(ExtraMatrixMultiblockData.EXACT_ENERGY_DESCRIPTION));
        register(MethodData.builder("getEnergyNeeded", ExtraMatrixMultiblockData$ComputerHandler::getEnergyNeeded_0).returnType(Number.class));
        register(MethodData.builder("getExactEnergyNeeded", ExtraMatrixMultiblockData$ComputerHandler::getExactEnergyNeeded_0).returnType(String.class).methodDescription(ExtraMatrixMultiblockData.EXACT_ENERGY_DESCRIPTION));
        register(MethodData.builder("getTransferCap", ExtraMatrixMultiblockData$ComputerHandler::getTransferCap_0).returnType(Number.class));
        register(MethodData.builder("getExactTransferCap", ExtraMatrixMultiblockData$ComputerHandler::getExactTransferCap_0).returnType(String.class).methodDescription(ExtraMatrixMultiblockData.EXACT_RATE_DESCRIPTION));
        register(MethodData.builder("getLastInput", ExtraMatrixMultiblockData$ComputerHandler::getLastInput_0).returnType(Number.class));
        register(MethodData.builder("getExactLastInput", ExtraMatrixMultiblockData$ComputerHandler::getExactLastInput_0).returnType(String.class).methodDescription(ExtraMatrixMultiblockData.EXACT_RATE_DESCRIPTION));
        register(MethodData.builder("getLastOutput", ExtraMatrixMultiblockData$ComputerHandler::getLastOutput_0).returnType(Number.class));
        register(MethodData.builder("getExactLastOutput", ExtraMatrixMultiblockData$ComputerHandler::getExactLastOutput_0).returnType(String.class).methodDescription(ExtraMatrixMultiblockData.EXACT_RATE_DESCRIPTION));
        register(MethodData.builder("getEnergyFilledPercentage", ExtraMatrixMultiblockData$ComputerHandler::getEnergyFilledPercentage_0).returnType(double.class));
        register(MethodData.builder("getInstalledCells", ExtraMatrixMultiblockData$ComputerHandler::getInstalledCells_0).returnType(Integer.TYPE));
        register(MethodData.builder("getInstalledProviders", ExtraMatrixMultiblockData$ComputerHandler::getInstalledProviders_0).returnType(Integer.TYPE));
    }

    public static Object energyInputSlot$getInputItem(ExtraMatrixMultiblockData subject,
                                                      BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.energyInputSlot));
    }

    public static Object energyOutputSlot$getOutputItem(ExtraMatrixMultiblockData subject,
                                                        BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.energyOutputSlot));
    }

    public static Object getEnergy_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetEnergy());
    }

    public static Object getExactEnergy_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactEnergy());
    }

    public static Object getMaxEnergy_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetMaxEnergy());
    }

    public static Object getExactMaxEnergy_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactMaxEnergy());
    }

    public static Object getEnergyNeeded_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetEnergyNeeded());
    }

    public static Object getExactEnergyNeeded_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactEnergyNeeded());
    }

    public static Object getTransferCap_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetTransferCap());
    }

    public static Object getExactTransferCap_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactTransferCap());
    }

    public static Object getLastInput_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetLastInput());
    }

    public static Object getExactLastInput_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactLastInput());
    }

    public static Object getLastOutput_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetLastOutput());
    }

    public static Object getExactLastOutput_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactLastOutput());
    }

    public static Object getEnergyFilledPercentage_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetEnergyFilledPercentage());
    }

    public static Object getInstalledCells_0(ExtraMatrixMultiblockData subject, BaseComputerHelper helper)
                                                                                                           throws ComputerException {
        return helper.convert(subject.getCellCount());
    }

    public static Object getInstalledProviders_0(ExtraMatrixMultiblockData subject,
                                                 BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.getProviderCount());
    }
}
