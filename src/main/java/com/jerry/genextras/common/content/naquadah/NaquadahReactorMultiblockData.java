package com.jerry.genextras.common.content.naquadah;

import com.jerry.mekextras.common.registries.ExtraChemicals;

import com.jerry.genextras.common.GeneratorExtraTags.Chemicals;
import com.jerry.genextras.common.config.ExtraGeneratorsConfig;
import com.jerry.genextras.common.config.GeneratorsExtraConfig;
import com.jerry.genextras.common.registries.GenExtraChemicals;
import com.jerry.genextras.common.registries.GenExtraDataComponents;
import com.jerry.genextras.common.tile.naquadah.TileEntityNaquadahReactorCasing;
import com.jerry.genextras.common.tile.naquadah.TileEntityNaquadahReactorPort;

import mekanism.api.AutomationType;
import mekanism.api.SerializationConstants;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.fluid.IFluidTank;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.heat.HeatAPI;
import mekanism.api.heat.HeatAPI.HeatTransfer;
import mekanism.api.heat.IHeatCapacitor;
import mekanism.api.math.MathUtils;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.capabilities.energy.VariableCapacityEnergyContainer;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import mekanism.common.capabilities.heat.BasicHeatCapacitor;
import mekanism.common.capabilities.heat.ITileHeatHandler;
import mekanism.common.capabilities.heat.VariableHeatCapacitor;
import mekanism.common.capabilities.proxy.AutomatedResourceHandler;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerChemicalTankWrapper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerFluidTankWrapper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.SyntheticComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.BasicInventorySlot;
import mekanism.common.lib.multiblock.IValveHandler.ValveData;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.tile.prefab.TileEntityStructuralMultiblock;
import mekanism.common.util.ChemicalUtils;
import mekanism.common.util.EnergyUtils;
import mekanism.common.util.HeatUtils;
import mekanism.common.util.ItemAccessUtils;
import mekanism.common.util.ResourceUtils;
import mekanism.common.util.WorldUtils;
import mekanism.generators.common.registries.GeneratorsDamageTypes;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot.Section;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags.Fluids;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

public class NaquadahReactorMultiblockData extends MultiblockData {

    public static final String HEAT_TAB = "heat";
    public static final String FUEL_TAB = "fuel";
    public static final String STATS_TAB = "stats";

    public static final int DEFAULT_INJECTION_RATE = 2;
    public static final int MAX_INJECTION = 98;// The GUI allows only two digits.
    public static final boolean DEFAULT_BURNING = false;
    // Reaction characteristics
    private static final double BURN_RATIO = 1;
    // Thermal characteristics
    private static final long PLASMA_HEAT_CAPACITY = 100;
    private static final double CASE_HEAT_CAPACITY = 1;
    private static final double INVERSE_INSULATION = 100_000;
    // Heat transfer metrics
    private static final double PLASMA_CASE_CONDUCTIVITY = 0.2;
    // Equal default heat per fuel unit allows Mekanism's air-cooled baseline at injection rate 98.
    private static final double DEFAULT_AIR_COOL_MAX_THERMOCOUPLE_AT_98 = 980_000_001 * ExtraGeneratorsConfig.DEFAULT_NAQUADAH_THERMOCOUPLE_EFFICIENCY;

    private final List<CapabilityOutputTarget<EnergyHandler>> energyOutputTargets = new ArrayList<>();
    private final List<CapabilityOutputTarget<ResourceHandler<ChemicalResource>>> chemicalOutputTargets = new ArrayList<>();
    private final Set<ITileHeatHandler> heatHandlers = new ObjectOpenHashSet<>();

    @ContainerSync
    private boolean burning = DEFAULT_BURNING;

    @ContainerSync
    private final IEnergyContainer energyContainer;
    @ContainerSync
    private int lastPassiveGen;

    final BasicHeatCapacitor heatCapacitor;

    @ContainerSync(tags = HEAT_TAB)
    @WrappingComputerMethod(wrapper = ComputerFluidTankWrapper.class,
                            methodNames = { "getWater", "getWaterCapacity", "getWaterNeeded",
                                    "getWaterFilledPercentage" },
                            docPlaceholder = "water tank")
    public IFluidTank waterTank;
    @ContainerSync(tags = HEAT_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class,
                            methodNames = { "getSteam", "getSteamCapacity", "getSteamNeeded",
                                    "getSteamFilledPercentage" },
                            docPlaceholder = "steam tank")
    public IChemicalTank steamTank;

    private double biomeAmbientTemp;
    @ContainerSync(tags = HEAT_TAB)
    private double lastPlasmaTemperature;
    @ContainerSync
    private double lastCaseTemperature;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getEnvironmentalLoss")
    public double lastEnvironmentLoss;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getTransferLoss")
    public double lastTransferLoss;

    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class,
                            methodNames = { "getNaquadah", "getNaquadahCapacity", "getNaquadahNeeded",
                                    "getNaquadahFilledPercentage" },
                            docPlaceholder = "naquadah tank")
    public IChemicalTank naquadahTank;
    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class,
                            methodNames = { "getUranium", "getUraniumCapacity", "getUraniumNeeded",
                                    "getUraniumFilledPercentage" },
                            docPlaceholder = "uranium tank")
    public IChemicalTank uraniumTank;
    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class,
                            methodNames = { "getNqUFuel", "getNqUFuelCapacity", "getNqUFuelNeeded",
                                    "getNqUFuelFilledPercentage" },
                            docPlaceholder = "fuel tank")
    public IChemicalTank fuelTank;
    @ContainerSync(tags = { FUEL_TAB, HEAT_TAB, STATS_TAB }, getter = "getInjectionRate", setter = "setInjectionRate")
    private int injectionRate = DEFAULT_INJECTION_RATE;
    @ContainerSync(tags = { FUEL_TAB, HEAT_TAB, STATS_TAB })
    private int lastBurned;

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getHohlraum", docPlaceholder = "Hohlraum slot")
    final BasicInventorySlot reactorSlot;

    private final PlasmaJournal plasmaJournal = new PlasmaJournal();
    private boolean clientBurning;
    private double clientTemp;

    @Nullable
    private AABB deathZone;

    public NaquadahReactorMultiblockData(TileEntityNaquadahReactorCasing tile) {
        super(tile);
        // Default biome temp to the ambient temperature at the block we are at
        biomeAmbientTemp = HeatAPI.getAmbientTemp(tile.getLevel(), tile.getBlockPos());
        lastPlasmaTemperature = biomeAmbientTemp;
        lastCaseTemperature = biomeAmbientTemp;
        plasmaJournal.temperature = biomeAmbientTemp;
        chemicalTanks.add(naquadahTank = VariableCapacityChemicalTank.input(this, GeneratorsExtraConfig.extraGenerators.reactorFuelCapacity,
                chemical -> chemical.is(Chemicals.RICH_NAQUADAH_FUEL), this));
        chemicalTanks.add(uraniumTank = VariableCapacityChemicalTank.input(this, GeneratorsExtraConfig.extraGenerators.reactorFuelCapacity,
                chemical -> chemical.is(Chemicals.RICH_URANIUM_FUEL), this));
        chemicalTanks.add(fuelTank = VariableCapacityChemicalTank.input(this, GeneratorsExtraConfig.extraGenerators.reactorFuelCapacity,
                chemical -> chemical.is(Chemicals.NAQUADAH_URANIUM_FUEL), createSaveAndComparator()));
        chemicalTanks.add(steamTank = VariableCapacityChemicalTank.output(this, this::getMaxSteam, chemical -> chemical.is(GenExtraChemicals.POLONIUM_CONTAINING_STEAM), this));
        fluidTanks.add(waterTank = VariableCapacityFluidTank.input(this, this::getMaxWater, fluid -> fluid.is(Fluids.WATER), this));
        energyContainer = VariableCapacityEnergyContainer.output(GeneratorsExtraConfig.extraGenerators.reactorEnergyCapacity, this);
        heatCapacitor = VariableHeatCapacitor.create(CASE_HEAT_CAPACITY, NaquadahReactorMultiblockData::getInverseConductionCoefficient, () -> INVERSE_INSULATION, () -> biomeAmbientTemp, this);
        inventorySlots.add(reactorSlot = BasicInventorySlot.at(ConstantPredicates.notExternal(), (itemType, automationType) -> {
            if (automationType.isInternal()) {
                return true;
            }
            return isReadyForReaction(Capabilities.CHEMICAL.getCapability(ItemAccessUtils.sideEffectFreeAccess(itemType)));
        }, itemType -> itemType.has(GenExtraDataComponents.NAQUADAH_REACTION_STARTER), this, 85, 39, Section.FUEL));
    }

    @Contract("null -> false")
    public static boolean isReadyForReaction(@Nullable ResourceHandler<ChemicalResource> handler) {
        if (handler == null || !ResourceHandlerUtil.isFull(handler)) {
            return false;
        }
        for (int i = 0; i < handler.size(); i++) {
            if (handler.getAmountAsLong(i) > 0 && handler.getResource(i).is(ExtraChemicals.NAQUADAH_URANIUM_FUEL)) {
                return true;
            }
        }
        return false;
    }

    public static double burnTemperature() {
        return GeneratorsExtraConfig.extraGenerators.reactorFuelBurnTemp.get();
    }

    @Override
    public IEnergyContainer energyContainer() {
        return energyContainer;
    }

    @Override
    protected IHeatCapacitor heatCapacitor() {
        return heatCapacitor;
    }

    @Override
    public void onCreated(Level world, TransactionContext transaction) {
        super.onCreated(world, transaction);
        biomeAmbientTemp = calculateAverageAmbientTemperature(world);
        deathZone = AABB.encapsulatingFullBlocks(getMinPos().offset(1, 1, 1), getMaxPos().offset(-1, -1, -1));
    }

    @Override
    public boolean allowsStructuralGuiAccess(TileEntityStructuralMultiblock multiblock) {
        return false;
    }

    @Override
    public void readUpdateTag(ValueInput input) {
        super.readUpdateTag(input);
        lastPlasmaTemperature = input.getDoubleOr(SerializationConstants.PLASMA_TEMP, biomeAmbientTemp);
        setBurning(input.getBooleanOr(SerializationConstants.BURNING, DEFAULT_BURNING));
    }

    @Override
    public void writeUpdateTag(ValueOutput output) {
        super.writeUpdateTag(output);
        output.putDouble(SerializationConstants.PLASMA_TEMP, getLastPlasmaTemp());
        output.putBoolean(SerializationConstants.BURNING, isBurning());
    }

    public void addTemperatureFromEnergyInput(long energyAdded, TransactionContext transaction) {
        if (energyAdded > 0) {
            double joulesAdded = (double) energyAdded * GeneratorsExtraConfig.extraGenerators.reactorJoulesPerEnergy.get();
            plasmaJournal.updateSnapshots(transaction);
            if (isBurning()) {
                plasmaJournal.temperature += joulesAdded / PLASMA_HEAT_CAPACITY;
            } else {
                plasmaJournal.temperature += joulesAdded / PLASMA_HEAT_CAPACITY * 10;
            }
        }
    }

    @Override
    public boolean tick(ServerLevel world) {
        boolean needsPacket = super.tick(world);
        int fuelBurned = 0;
        try (Transaction transaction = Transaction.openRoot()) {
            RegistryAccess registryAccess = world.registryAccess();
            // Only thermal transfer happens unless we're hot enough to burn.
            if (getPlasmaTemp() >= burnTemperature()) {
                ChemicalResource reactorFuel = ChemicalUtils.getResource(registryAccess, ExtraChemicals.NAQUADAH_URANIUM_FUEL);
                if (!reactorFuel.isEmpty()) {
                    // If we're not burning, yet we need a hohlraum to ignite
                    if (!isBurning()) {
                        vaporiseHohlraum(transaction, reactorFuel);
                    }

                    // Only inject fuel if we're burning
                    if (isBurning()) {
                        injectFuel(transaction, reactorFuel);
                        fuelBurned = burnFuel(transaction);
                    }
                }
                if (fuelBurned == 0) {
                    setBurning(false);
                }
            } else {
                setBurning(false);
            }
            if (lastBurned != fuelBurned) {
                lastBurned = fuelBurned;
            }

            // Perform the heat transfer calculations
            transferHeat(registryAccess, transaction);

            if (!energyOutputTargets.isEmpty() && !energyContainer.isEmpty()) {
                EnergyUtils.emit(getActiveOutputs(energyOutputTargets), energyContainer, transaction);
            }

            if (!chemicalOutputTargets.isEmpty() && !steamTank.isEmpty()) {
                ResourceUtils.emit(getActiveOutputs(chemicalOutputTargets), steamTank, transaction);
            }
            transaction.commit();
        }
        // Now that the root commit has been made and the plasma temp is finalized, update the temperatures for this
        // tick
        updateTemperatures();

        if (isBurning()) {
            kill(world);
        }

        if (isBurning() != clientBurning || Math.abs(getLastPlasmaTemp() - clientTemp) > 1_000_000) {
            clientBurning = isBurning();
            clientTemp = getLastPlasmaTemp();
            needsPacket = true;
        }
        return needsPacket;
    }

    @Override
    protected void updateEjectors(ServerLevel level) {
        heatHandlers.clear();
        energyOutputTargets.clear();
        chemicalOutputTargets.clear();
        for (Entry<BlockPos, ValveData> entry : valves.entrySet()) {
            TileEntityNaquadahReactorPort tile = WorldUtils.getTileEntity(TileEntityNaquadahReactorPort.class, level, entry.getKey());
            if (tile != null) {
                heatHandlers.add(tile);
                Direction side = entry.getValue().side;
                tile.addEnergyTargetCapability(level, energyOutputTargets, side);
                tile.addChemicalTargetCapability(level, chemicalOutputTargets, side);
            }
        }
    }

    public void updateTemperatures() {
        lastPlasmaTemperature = getPlasmaTemp();
        lastCaseTemperature = heatCapacitor.getTemperature();
    }

    private void kill(ServerLevel world) {
        if (deathZone != null && world.getRandom().nextInt() % SharedConstants.TICKS_PER_SECOND == 0) {
            DamageSource damageSource = GeneratorsDamageTypes.FUSION.source(world, deathZone.getCenter());
            for (Entity entity : world.getEntitiesOfClass(Entity.class, deathZone)) {
                entity.hurtServer(world, damageSource, 50_000F);
            }
        }
    }

    private void vaporiseHohlraum(TransactionContext transaction, ChemicalResource fuelType) {
        if (reactorSlot.resource().has(GenExtraDataComponents.NAQUADAH_REACTION_STARTER)) {
            ResourceHandler<ChemicalResource> handler = AutomatedResourceHandler.manual(Capabilities.CHEMICAL.getCapability(reactorSlot.asItemAccess()));
            if (isReadyForReaction(handler)) {
                try (Transaction subTransaction = Transaction.open(transaction)) {
                    int needed = fuelTank.getNeededAsInt(ChemicalResource.EMPTY);
                    int availableFuel = needed == 0 ? 0 : handler.extract(fuelType, needed, subTransaction);
                    // A full reactor still requires the correct starter fuel, even though no fuel is transferred.
                    if (needed == 0 || availableFuel > 0 && fuelTank.insert(fuelType, availableFuel, subTransaction, AutomationType.INTERNAL) == availableFuel) {
                        ContainerType.ITEM.clearContents(reactorSlot, subTransaction);
                        setBurning(true);
                        subTransaction.commit();
                    }
                }
            }
        }
    }

    private void injectFuel(TransactionContext transaction, ChemicalResource fuelType) {
        int amountNeeded = fuelTank.getNeededAsInt(fuelType);
        int amountAvailable = 2 * Math.min(injectionRate / 2, Math.min(naquadahTank.amountAsInt(), uraniumTank.amountAsInt()));
        int amountToInject = Math.min(amountNeeded, Math.min(amountAvailable, injectionRate));
        amountToInject -= amountToInject % 2;
        int injectingAmount = amountToInject / 2;
        if (injectingAmount > 0) {
            try (Transaction subTransaction = Transaction.open(transaction)) {
                // Note: We don't have to validate if the naquadah or uranium resources are empty, as if either is, then
                // the injecting amount will be zero
                if (naquadahTank.extract(naquadahTank.resource(), injectingAmount, subTransaction, AutomationType.MANUAL) == injectingAmount &&
                        uraniumTank.extract(uraniumTank.resource(), injectingAmount, subTransaction, AutomationType.MANUAL) == injectingAmount &&
                        fuelTank.insert(fuelType, amountToInject, subTransaction, AutomationType.MANUAL) == amountToInject) {
                    // Only inject if we actually are able to transfer the proper amounts
                    subTransaction.commit();
                }
            }
        }
    }

    private int burnFuel(TransactionContext transaction) {
        ChemicalResource fuel = fuelTank.resource();
        if (fuel.isEmpty()) {
            // Nothing to burn
            return 0;
        }
        int fuelBurned = Math.clamp(MathUtils.clampToInt((getPlasmaTemp() - burnTemperature()) * BURN_RATIO), 0, fuelTank.amountAsInt());
        int fuelUsed = fuelTank.extract(fuel, fuelBurned, transaction, AutomationType.INTERNAL);
        if (fuelUsed < fuelBurned) {// Failed to actually burn anything
            return 0;
        }
        plasmaJournal.updateSnapshots(transaction);
        plasmaJournal.temperature += GeneratorsExtraConfig.extraGenerators.energyPerReactorFuel.getAsLong() * fuelBurned / (double) PLASMA_HEAT_CAPACITY;
        return fuelBurned;
    }

    private void transferHeat(RegistryAccess registryAccess, TransactionContext transaction) {
        // Transfer from plasma to casing
        double plasmaCaseHeat = PLASMA_CASE_CONDUCTIVITY * (getPlasmaTemp() - heatCapacitor.getTemperature());
        if (Math.abs(plasmaCaseHeat) > HeatAPI.EPSILON) {
            plasmaJournal.updateSnapshots(transaction);
            plasmaJournal.temperature -= plasmaCaseHeat / PLASMA_HEAT_CAPACITY;
            heatCapacitor.handleHeat(plasmaCaseHeat, transaction);
        }

        // Transfer from casing to water if necessary
        double lostToWater = 0;
        if (!waterTank.isEmpty()) {
            double caseWaterHeat = GeneratorsExtraConfig.extraGenerators.reactorWaterHeatingRatio.get() * (heatCapacitor.getTemperature() - biomeAmbientTemp);
            if (caseWaterHeat > HeatAPI.EPSILON) {
                ChemicalResource steam = ChemicalUtils.getResource(registryAccess, GenExtraChemicals.POLONIUM_CONTAINING_STEAM);
                if (!steam.isEmpty()) {// Validate a datapack didn't remove steam as a chemical
                    try (Transaction subTransaction = Transaction.open(transaction)) {
                        int waterToVaporize = (int) (HeatUtils.getSteamEnergyEfficiency() * caseWaterHeat / HeatUtils.getWaterThermalEnthalpy());
                        int vaporized = waterTank.extract(waterTank.resource(), Math.min(waterToVaporize, steamTank.getNeededAsInt(steam)), subTransaction, AutomationType.INTERNAL);
                        if (vaporized > 0) {
                            // Note: We don't validate the full amount could be inserted as we allow venting the excess
                            // steam
                            steamTank.insert(steam, vaporized, subTransaction, AutomationType.INTERNAL);
                            lostToWater = vaporized * HeatUtils.getWaterThermalEnthalpy() / HeatUtils.getSteamEnergyEfficiency();
                            heatCapacitor.handleHeat(-lostToWater, subTransaction);
                            subTransaction.commit();
                        }
                    }
                }
            }
        }

        lastTransferLoss = simulateAdjacent(transaction) + lostToWater;
        lastEnvironmentLoss = 0;

        // Passive energy generation
        double caseAirHeat = GeneratorsExtraConfig.extraGenerators.reactorCasingThermalConductivity.get() * (heatCapacitor.getTemperature() - biomeAmbientTemp);
        if (Math.abs(caseAirHeat) > HeatAPI.EPSILON) {
            heatCapacitor.handleHeat(-caseAirHeat, transaction);
            lastEnvironmentLoss = caseAirHeat;
            int powerGen = Math.max(0, calculatePassiveGen(caseAirHeat));
            lastPassiveGen = powerGen;
            if (powerGen > 0) {
                energyContainer.insert(powerGen, transaction, AutomationType.INTERNAL);
            }
        } else {
            lastPassiveGen = 0;
        }
    }

    private static int calculatePassiveGen(double lostToAir) {
        double thermocoupleHandledHeat = lostToAir * GeneratorsExtraConfig.extraGenerators.reactorThermocoupleEfficiency.get();
        double ratioTo98Burn = thermocoupleHandledHeat / DEFAULT_AIR_COOL_MAX_THERMOCOUPLE_AT_98;
        return MathUtils.clampToInt(ratioTo98Burn * GeneratorsExtraConfig.extraGenerators.naquaMaxPassiveGen.get());
    }

    public int getLastPassiveGen() {
        return lastPassiveGen;
    }

    @Override
    public HeatTransfer simulate(TransactionContext transaction) {
        throw new UnsupportedOperationException("I'm special");
    }

    @Override
    public double simulateAdjacent(TransactionContext transaction) {
        double adjacentTransfer = 0;
        for (ITileHeatHandler source : heatHandlers) {
            adjacentTransfer += source.simulateAdjacent(transaction);
        }
        return adjacentTransfer;
    }

    @ComputerMethod(nameOverride = "getPlasmaTemperature")
    public double getLastPlasmaTemp() {
        return lastPlasmaTemperature;
    }

    @ComputerMethod(nameOverride = "getCaseTemperature")
    public double getLastCaseTemp() {
        return lastCaseTemperature;
    }

    public double getPlasmaTemp() {
        return plasmaJournal.temperature;
    }

    public void setPlasmaTemp(double temp, TransactionContext transaction) {
        plasmaJournal.updateSnapshots(transaction);
        plasmaJournal.temperature = temp;
    }

    @ComputerMethod
    public int getInjectionRate() {
        return injectionRate;
    }

    // Note: This method is called by the container sync stuff
    public void setInjectionRate(int rate) {
        setInjectionRate(rate, null);
    }

    public void setInjectionRate(int rate, @Nullable TransactionContext transaction) {
        if (injectionRate != rate) {
            injectionRate = rate;
            if (!isClientSide()) {
                ContainerType.FLUID.clampContents(waterTank, transaction);
                ContainerType.CHEMICAL.clampContents(steamTank, transaction);
                markForSave();
            }
        }
    }

    private long getMaxWater() {
        return MathUtils.multiplyClamped(injectionRate, GeneratorsExtraConfig.extraGenerators.reactorWaterPerInjection.getOrDefault());
    }

    private long getMaxSteam() {
        return MathUtils.multiplyClamped(injectionRate, GeneratorsExtraConfig.extraGenerators.reactorSteamPerInjection.getOrDefault());
    }

    @ComputerMethod(nameOverride = "isIgnited", methodDescription = "Checks if a reaction is occurring.")
    public boolean isBurning() {
        return burning;
    }

    public void setBurning(boolean burn) {
        if (burning != burn) {
            burning = burn;
            markForSave();
        }
    }

    @Override
    protected int getMultiblockRedstoneLevel() {
        return ContainerType.CHEMICAL.getRedstoneSignalFromContainer(fuelTank);
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public int getMinInjectionRate(boolean active) {
        double k = active ? GeneratorsExtraConfig.extraGenerators.reactorWaterHeatingRatio.get() : 0;
        double caseAirConductivity = GeneratorsExtraConfig.extraGenerators.reactorCasingThermalConductivity.get();
        double aMin = burnTemperature() * BURN_RATIO * PLASMA_CASE_CONDUCTIVITY * (k + caseAirConductivity) /
                (GeneratorsExtraConfig.extraGenerators.energyPerReactorFuel.get() * BURN_RATIO * (PLASMA_CASE_CONDUCTIVITY + k + caseAirConductivity) -
                        PLASMA_CASE_CONDUCTIVITY * (k + caseAirConductivity));
        return 2 * Mth.ceil(aMin / 2D);
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getMaxPlasmaTemperature(boolean active) {
        double k = active ? GeneratorsExtraConfig.extraGenerators.reactorWaterHeatingRatio.get() : 0;
        double caseAirConductivity = GeneratorsExtraConfig.extraGenerators.reactorCasingThermalConductivity.get();
        int injectionRate = Math.max(this.injectionRate, lastBurned);
        return injectionRate * GeneratorsExtraConfig.extraGenerators.energyPerReactorFuel.getAsLong() / PLASMA_CASE_CONDUCTIVITY *
                (PLASMA_CASE_CONDUCTIVITY + k + caseAirConductivity) / (k + caseAirConductivity);
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getMaxCasingTemperature(boolean active) {
        double k = active ? GeneratorsExtraConfig.extraGenerators.reactorWaterHeatingRatio.get() : 0;
        int injectionRate = Math.max(this.injectionRate, lastBurned);
        return injectionRate * GeneratorsExtraConfig.extraGenerators.energyPerReactorFuel.getAsLong() / (k + GeneratorsExtraConfig.extraGenerators.reactorCasingThermalConductivity.get());
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getIgnitionTemperature(boolean active) {
        double k = active ? GeneratorsExtraConfig.extraGenerators.reactorWaterHeatingRatio.get() : 0;
        double caseAirConductivity = GeneratorsExtraConfig.extraGenerators.reactorCasingThermalConductivity.get();
        double energyPerReactorFuel = GeneratorsExtraConfig.extraGenerators.energyPerReactorFuel.get();
        return burnTemperature() * energyPerReactorFuel * BURN_RATIO * (PLASMA_CASE_CONDUCTIVITY + k + caseAirConductivity) /
                (energyPerReactorFuel * BURN_RATIO * (PLASMA_CASE_CONDUCTIVITY + k + caseAirConductivity) - PLASMA_CASE_CONDUCTIVITY * (k + caseAirConductivity));
    }

    @ComputerMethod(nameOverride = "getPassiveGeneration")
    public long getMaxPassiveGeneration(boolean active) {
        double temperature = getMaxCasingTemperature(active);

        double caseAirHeat = GeneratorsExtraConfig.extraGenerators.reactorCasingThermalConductivity.get() * (temperature - biomeAmbientTemp);

        return calculatePassiveGen(caseAirHeat);
    }

    public int getSteamPerTick(boolean current) {
        double temperature = current ? getLastCaseTemp() : getMaxCasingTemperature(true);
        return MathUtils.clampToInt(HeatUtils.getSteamEnergyEfficiency() * GeneratorsExtraConfig.extraGenerators.reactorWaterHeatingRatio.get() * temperature / HeatUtils.getWaterThermalEnthalpy());
    }

    private static double getInverseConductionCoefficient() {
        return 1 / GeneratorsExtraConfig.extraGenerators.reactorCasingThermalConductivity.get();
    }

    // Computer related methods
    @ComputerMethod(nameOverride = "setInjectionRate")
    void computerSetInjectionRate(int rate) throws ComputerException {
        if (rate < 0 || rate > MAX_INJECTION) {
            // Validate bounds even though we can clamp
            throw new ComputerException("Injection Rate '%d' is out of range must be an even number between 0 and %d. (Inclusive)", rate, MAX_INJECTION);
        } else if (rate % 2 != 0) {
            // Validate it is even
            throw new ComputerException("Injection Rate '%d' must be an even number between 0 and %d. (Inclusive)", rate, MAX_INJECTION);
        }
        setInjectionRate(rate);
    }

    @ComputerMethod
    long getProductionRate() {
        return getLastPassiveGen();
    }
    // End computer related methods

    private class PlasmaJournal extends SnapshotJournal<Double> {

        private double temperature;

        @Override
        protected Double createSnapshot() {
            return temperature;
        }

        @Override
        protected void revertToSnapshot(Double snapshot) {
            temperature = snapshot;
        }

        @Override
        protected void onRootCommit(Double originalState) {
            super.onRootCommit(originalState);
            if (!Mth.equal(originalState, temperature)) {
                markForSave();
            }
        }
    }
}
