package com.jerry.mekextras.common.content.matrix;

import mekanism.api.resource.LargeResourceStack;
import mekanism.common.integration.computer.BaseComputerHelper;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.ComputerMethodFactory;
import mekanism.common.integration.computer.MethodData;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.MethodFactory;

@MethodFactory(target = ReinforcedMatrixMultiblockData.class)
public class ReinforcedMatrixMultiblockData$ComputerHandler extends ComputerMethodFactory<ReinforcedMatrixMultiblockData> {

    public ReinforcedMatrixMultiblockData$ComputerHandler() {
        register(MethodData.builder("getInputItem", ReinforcedMatrixMultiblockData$ComputerHandler::energyInputSlot$getInputItem).returnType(LargeResourceStack.class).methodDescription("Get the contents of the input slot."));
        register(MethodData.builder("getOutputItem", ReinforcedMatrixMultiblockData$ComputerHandler::energyOutputSlot$getOutputItem).returnType(LargeResourceStack.class).methodDescription("Get the contents of the output slot."));
        register(MethodData.builder("getEnergy", ReinforcedMatrixMultiblockData$ComputerHandler::getEnergy_0).returnType(Number.class));
        register(MethodData.builder("getExactEnergy", ReinforcedMatrixMultiblockData$ComputerHandler::getExactEnergy_0).returnType(String.class).methodDescription(ReinforcedMatrixMultiblockData.EXACT_ENERGY_DESCRIPTION));
        register(MethodData.builder("getMaxEnergy", ReinforcedMatrixMultiblockData$ComputerHandler::getMaxEnergy_0).returnType(Number.class));
        register(MethodData.builder("getExactMaxEnergy", ReinforcedMatrixMultiblockData$ComputerHandler::getExactMaxEnergy_0).returnType(String.class).methodDescription(ReinforcedMatrixMultiblockData.EXACT_ENERGY_DESCRIPTION));
        register(MethodData.builder("getEnergyNeeded", ReinforcedMatrixMultiblockData$ComputerHandler::getEnergyNeeded_0).returnType(Number.class));
        register(MethodData.builder("getExactEnergyNeeded", ReinforcedMatrixMultiblockData$ComputerHandler::getExactEnergyNeeded_0).returnType(String.class).methodDescription(ReinforcedMatrixMultiblockData.EXACT_ENERGY_DESCRIPTION));
        register(MethodData.builder("getTransferCap", ReinforcedMatrixMultiblockData$ComputerHandler::getTransferCap_0).returnType(Number.class));
        register(MethodData.builder("getExactTransferCap", ReinforcedMatrixMultiblockData$ComputerHandler::getExactTransferCap_0).returnType(String.class).methodDescription(ReinforcedMatrixMultiblockData.EXACT_RATE_DESCRIPTION));
        register(MethodData.builder("getLastInput", ReinforcedMatrixMultiblockData$ComputerHandler::getLastInput_0).returnType(Number.class));
        register(MethodData.builder("getExactLastInput", ReinforcedMatrixMultiblockData$ComputerHandler::getExactLastInput_0).returnType(String.class).methodDescription(ReinforcedMatrixMultiblockData.EXACT_RATE_DESCRIPTION));
        register(MethodData.builder("getLastOutput", ReinforcedMatrixMultiblockData$ComputerHandler::getLastOutput_0).returnType(Number.class));
        register(MethodData.builder("getExactLastOutput", ReinforcedMatrixMultiblockData$ComputerHandler::getExactLastOutput_0).returnType(String.class).methodDescription(ReinforcedMatrixMultiblockData.EXACT_RATE_DESCRIPTION));
        register(MethodData.builder("getEnergyFilledPercentage", ReinforcedMatrixMultiblockData$ComputerHandler::getEnergyFilledPercentage_0).returnType(double.class));
        register(MethodData.builder("getInstalledCells", ReinforcedMatrixMultiblockData$ComputerHandler::getInstalledCells_0).returnType(int.class));
        register(MethodData.builder("getInstalledProviders", ReinforcedMatrixMultiblockData$ComputerHandler::getInstalledProviders_0).returnType(int.class));
    }

    public static Object energyInputSlot$getInputItem(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.energyInputSlot));
    }

    public static Object energyOutputSlot$getOutputItem(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.energyOutputSlot));
    }

    public static Object getEnergy_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetEnergy());
    }

    public static Object getExactEnergy_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactEnergy());
    }

    public static Object getMaxEnergy_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetMaxEnergy());
    }

    public static Object getExactMaxEnergy_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactMaxEnergy());
    }

    public static Object getEnergyNeeded_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetEnergyNeeded());
    }

    public static Object getExactEnergyNeeded_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactEnergyNeeded());
    }

    public static Object getTransferCap_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetTransferCap());
    }

    public static Object getExactTransferCap_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactTransferCap());
    }

    public static Object getLastInput_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetLastInput());
    }

    public static Object getExactLastInput_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactLastInput());
    }

    public static Object getLastOutput_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetLastOutput());
    }

    public static Object getExactLastOutput_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetExactLastOutput());
    }

    public static Object getEnergyFilledPercentage_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.computerGetEnergyFilledPercentage());
    }

    public static Object getInstalledCells_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.getCellCount());
    }

    public static Object getInstalledProviders_0(ReinforcedMatrixMultiblockData subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(subject.getProviderCount());
    }
}
