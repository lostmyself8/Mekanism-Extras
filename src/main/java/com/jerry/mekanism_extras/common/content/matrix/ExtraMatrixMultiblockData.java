package com.jerry.mekanism_extras.common.content.matrix;

import com.jerry.mekanism_extras.common.tile.multiblock.ExtraTileEntityInductionCell;
import com.jerry.mekanism_extras.common.tile.multiblock.ExtraTileEntityInductionProvider;
import com.jerry.mekanism_extras.common.tile.multiblock.TileEntityReinforcedInductionCasing;

import mekanism.common.integration.computer.BaseComputerHelper;
import mekanism.common.integration.computer.Convertable;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.lib.multiblock.MultiblockCache;
import mekanism.common.lib.multiblock.MultiblockData;

import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;

public class ExtraMatrixMultiblockData extends MultiblockData {

    public static final String STATS_TAB = "stats";
    static final String EXACT_ENERGY_DESCRIPTION = "Exact decimal value in J without a unit suffix.";
    static final String EXACT_RATE_DESCRIPTION = "Exact decimal value in J/t without a unit suffix.";

    @NotNull
    private final ExtraMatrixEnergyContainer energyContainer;

    // SyncMapper tracks the individual longs and writes updates into the array returned on the client.
    @ContainerSync(getter = "getLastOutputParts")
    private final long[] clientLastOutput = new long[2];
    @ContainerSync(getter = "getLastInputParts")
    private final long[] clientLastInput = new long[2];
    @ContainerSync(getter = "getEnergyParts")
    private final long[] clientEnergy = new long[2];
    @ContainerSync(tags = STATS_TAB, getter = "getTransferCapParts")
    private final long[] clientMaxTransfer = new long[2];
    @ContainerSync(getter = "getMaxEnergyParts")
    private final long[] clientMaxEnergy = new long[2];

    @ContainerSync(tags = STATS_TAB, getter = "getProviderCount")
    private int clientProviders;
    @ContainerSync(tags = STATS_TAB, getter = "getCellCount")
    private int clientCells;

    @NotNull
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getInputItem", docPlaceholder = "input slot")
    final EnergyInventorySlot energyInputSlot;
    @NotNull
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getOutputItem", docPlaceholder = "output slot")
    final EnergyInventorySlot energyOutputSlot;

    public ExtraMatrixMultiblockData(TileEntityReinforcedInductionCasing tile) {
        super(tile);
        energyContainers.add(energyContainer = new ExtraMatrixEnergyContainer(this));
        inventorySlots.add(energyInputSlot = EnergyInventorySlot.drain(energyContainer, this, 146, 21));
        inventorySlots.add(energyOutputSlot = EnergyInventorySlot.fillOrConvert(energyContainer, tile::getLevel, this, 146, 51));
        energyInputSlot.setSlotOverlay(SlotOverlay.PLUS);
        energyOutputSlot.setSlotOverlay(SlotOverlay.MINUS);
    }

    @Override
    protected int getMultiblockRedstoneLevel() {
        MatrixEnergy stored = getExactEnergy();
        MatrixEnergy capacity = getExactMaxEnergy();
        return stored.isZero() || capacity.isZero() ? 0 : 1 + stored.scale(14, capacity);
    }

    @Override
    protected boolean shouldCap(MultiblockCache.CacheSubstance<?, ?> type) {
        return type != MultiblockCache.CacheSubstance.ENERGY;
    }

    public void addCell(ExtraTileEntityInductionCell cell) {
        energyContainer.addCell(cell.getBlockPos(), cell);
    }

    public void addProvider(ExtraTileEntityInductionProvider provider) {
        energyContainer.addProvider(provider.getBlockPos(), provider);
    }

    @NotNull
    public ExtraMatrixEnergyContainer getEnergyContainer() {
        return energyContainer;
    }

    private static long[] writeParts(long[] parts, MatrixEnergy energy) {
        parts[0] = energy.high();
        parts[1] = energy.low();
        return parts;
    }

    public long[] getEnergyParts() {
        return isRemote() ? clientEnergy : writeParts(clientEnergy, energyContainer.getExactEnergy());
    }

    public long[] getMaxEnergyParts() {
        return isRemote() ? clientMaxEnergy : writeParts(clientMaxEnergy, energyContainer.getExactMaxEnergy());
    }

    public long[] getTransferCapParts() {
        return isRemote() ? clientMaxTransfer : writeParts(clientMaxTransfer, energyContainer.getExactTransferCap());
    }

    public long[] getLastInputParts() {
        return isRemote() ? clientLastInput : writeParts(clientLastInput, energyContainer.getExactLastInput());
    }

    public long[] getLastOutputParts() {
        return isRemote() ? clientLastOutput : writeParts(clientLastOutput, energyContainer.getExactLastOutput());
    }

    public MatrixEnergy getExactEnergy() {
        return isRemote() ? MatrixEnergy.fromParts(clientEnergy[0], clientEnergy[1]) : energyContainer.getExactEnergy();
    }

    public MatrixEnergy getExactMaxEnergy() {
        return isRemote() ? MatrixEnergy.fromParts(clientMaxEnergy[0], clientMaxEnergy[1]) : energyContainer.getExactMaxEnergy();
    }

    public MatrixEnergy getExactEnergyNeeded() {
        return isRemote() ? getExactEnergy().neededFor(getExactMaxEnergy()) : energyContainer.getExactEnergyNeeded();
    }

    public MatrixEnergy getExactTransferCap() {
        return isRemote() ? MatrixEnergy.fromParts(clientMaxTransfer[0], clientMaxTransfer[1]) : energyContainer.getExactTransferCap();
    }

    public MatrixEnergy getExactLastInput() {
        return isRemote() ? MatrixEnergy.fromParts(clientLastInput[0], clientLastInput[1]) : energyContainer.getExactLastInput();
    }

    public MatrixEnergy getExactLastOutput() {
        return isRemote() ? MatrixEnergy.fromParts(clientLastOutput[0], clientLastOutput[1]) : energyContainer.getExactLastOutput();
    }

    @Override
    public boolean tick(Level world) {
        boolean ret = super.tick(world);
        energyContainer.tick();
        // We tick the main energy container before adding/draining from the slots, so that we make sure
        // they get first "pickings" at attempting to get or give power, without having to worry about the
        // rate limit of the structure being used up by the ports
        energyInputSlot.drainContainer();
        energyOutputSlot.fillContainerOrConvert();
        if (!getExactLastInput().isZero() || !getExactLastOutput().isZero()) {
            // If the stored energy changed, update the comparator
            markDirtyComparator(world);
        }
        return ret;
    }

    @Override
    public void remove(Level world) {
        energyContainer.invalidate();
        super.remove(world);
    }

    private static Object convertEnergy(BaseComputerHelper helper, MatrixEnergy energy) {
        BigDecimal value = energy.joules().stripTrailingZeros();
        if (value.scale() <= 0 && value.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) <= 0) {
            return helper.convert(value.longValueExact());
        }
        return helper.convert(value.doubleValue());
    }

    private static String exactEnergyString(MatrixEnergy energy) {
        return energy.joules().stripTrailingZeros().toPlainString();
    }

    @ComputerMethod(nameOverride = "getEnergy", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetEnergy() {
        return Convertable.of(getExactEnergy(), ExtraMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactEnergy", methodDescription = EXACT_ENERGY_DESCRIPTION)
    String computerGetExactEnergy() {
        return exactEnergyString(getExactEnergy());
    }

    @ComputerMethod(nameOverride = "getMaxEnergy", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetMaxEnergy() {
        return Convertable.of(getExactMaxEnergy(), ExtraMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactMaxEnergy", methodDescription = EXACT_ENERGY_DESCRIPTION)
    String computerGetExactMaxEnergy() {
        return exactEnergyString(getExactMaxEnergy());
    }

    @ComputerMethod(nameOverride = "getEnergyNeeded", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetEnergyNeeded() {
        return Convertable.of(getExactEnergyNeeded(), ExtraMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactEnergyNeeded", methodDescription = EXACT_ENERGY_DESCRIPTION)
    String computerGetExactEnergyNeeded() {
        return exactEnergyString(getExactEnergyNeeded());
    }

    @ComputerMethod(nameOverride = "getTransferCap", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetTransferCap() {
        return Convertable.of(getExactTransferCap(), ExtraMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactTransferCap", methodDescription = EXACT_RATE_DESCRIPTION)
    String computerGetExactTransferCap() {
        return exactEnergyString(getExactTransferCap());
    }

    @ComputerMethod(nameOverride = "getLastInput", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetLastInput() {
        return Convertable.of(getExactLastInput(), ExtraMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactLastInput", methodDescription = EXACT_RATE_DESCRIPTION)
    String computerGetExactLastInput() {
        return exactEnergyString(getExactLastInput());
    }

    @ComputerMethod(nameOverride = "getLastOutput", possibleReturns = { long.class, double.class })
    Convertable<MatrixEnergy> computerGetLastOutput() {
        return Convertable.of(getExactLastOutput(), ExtraMatrixMultiblockData::convertEnergy);
    }

    @ComputerMethod(nameOverride = "getExactLastOutput", methodDescription = EXACT_RATE_DESCRIPTION)
    String computerGetExactLastOutput() {
        return exactEnergyString(getExactLastOutput());
    }

    @ComputerMethod(nameOverride = "getEnergyFilledPercentage")
    double computerGetEnergyFilledPercentage() {
        return getExactEnergy().ratio(getExactMaxEnergy());
    }

    @ComputerMethod(nameOverride = "getInstalledCells")
    public int getCellCount() {
        return isRemote() ? clientCells : energyContainer.getCells();
    }

    @ComputerMethod(nameOverride = "getInstalledProviders")
    public int getProviderCount() {
        return isRemote() ? clientProviders : energyContainer.getProviders();
    }
}
