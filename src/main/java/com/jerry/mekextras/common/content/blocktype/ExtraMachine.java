package com.jerry.mekextras.common.content.blocktype;

import mekanism.api.text.ILangEntry;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeEnergy;
import mekanism.common.block.attribute.AttributeFactoryType;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.tile.base.TileEntityMekanism;

import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.IntSupplier;
import java.util.function.LongUnaryOperator;
import java.util.function.Supplier;

public class ExtraMachine<TILE extends TileEntityMekanism> extends Machine<TILE> {

    protected ExtraMachine(Supplier<TileEntityTypeRegistryObject<TILE>> tileEntitySupplier, ILangEntry description) {
        super(tileEntitySupplier, description);
    }

    // BlockType indexes attributes by their concrete class. Both the item and the placed
    // machine ask for AttributeEnergy, even when the buffer scales with concurrent operations.
    @Override
    public boolean has(Class<? extends Attribute> type) {
        return type == AttributeEnergy.class && super.has(ScaledEnergy.class) || super.has(type);
    }

    @Override
    public <A extends Attribute> @Nullable A get(Class<A> type) {
        if (type == AttributeEnergy.class && super.has(ScaledEnergy.class)) {
            return type.cast(super.get(ScaledEnergy.class));
        }
        return super.get(type);
    }

    public static final class ScaledEnergy extends AttributeEnergy {

        private final LongUnaryOperator scale;

        public ScaledEnergy(IntSupplier usage, IntSupplier baseTicksRequired, LongUnaryOperator scale) {
            super(usage, baseTicksRequired);
            this.scale = scale;
        }

        @Override
        public long getMultiplier(int ticksRequired) {
            return scale.applyAsLong(super.getMultiplier(ticksRequired));
        }
    }

    public static class ExtraFactoryMachine<TILE extends TileEntityMekanism> extends ExtraMachine<TILE> {

        public ExtraFactoryMachine(Supplier<TileEntityTypeRegistryObject<TILE>> tileEntitySupplier, ILangEntry description, FactoryType factoryType) {
            super(tileEntitySupplier, description);
            add(new AttributeFactoryType(factoryType));
        }

        // public ExtraFactoryMachine(Supplier<TileEntityTypeRegistryObject<TILE>> tileEntitySupplier, ILangEntry
        // description, AdvancedFactoryType factoryType) {
        // super(tileEntitySupplier, description);
        // add(new AttributeAdvancedFactoryType(factoryType));
        // }

        // public ExtraFactoryMachine(Supplier<TileEntityTypeRegistryObject<TILE>> tileEntitySupplier, ILangEntry
        // description, MoreMachineFactoryType factoryType) {
        // super(tileEntitySupplier, description);
        // add(new MoreMachineAttributeFactoryType(factoryType));
        // }

        public FactoryType getFactoryType() {
            return Objects.requireNonNull(get(AttributeFactoryType.class)).getFactoryType();
        }

        // public AdvancedFactoryType getAdvancedFactoryType() {
        // return Objects.requireNonNull(get(AttributeAdvancedFactoryType.class)).getAdvancedFactoryType();
        // }

        // public MoreMachineFactoryType getMoreMachineFactoryType() {
        // return Objects.requireNonNull(get(MoreMachineAttributeFactoryType.class)).getMoreMachineFactoryType();
        // }
    }

    public static class ExtraMachineBuilder<MACHINE extends Machine<TILE>, TILE extends TileEntityMekanism, T extends ExtraMachineBuilder<MACHINE, TILE, T>> extends BlockTileBuilder<MACHINE, TILE, T> {

        protected ExtraMachineBuilder(MACHINE holder) {
            super(holder);
        }

        public static <TILE extends TileEntityMekanism> ExtraMachineBuilder<ExtraMachine<TILE>, TILE, ?> createExtraMachine(Supplier<TileEntityTypeRegistryObject<TILE>> tileEntityRegistrar, ILangEntry description) {
            return new ExtraMachineBuilder<>(new ExtraMachine<>(tileEntityRegistrar, description));
        }

        public static <TILE extends TileEntityMekanism> ExtraMachineBuilder<ExtraFactoryMachine<TILE>, TILE, ?> createExtraFactoryMachine(Supplier<TileEntityTypeRegistryObject<TILE>> tileEntityRegistrar,
                                                                                                                                          ILangEntry description, FactoryType factoryType) {
            return new ExtraMachineBuilder<>(new ExtraFactoryMachine<>(tileEntityRegistrar, description, factoryType));
        }

        // public static <TILE extends TileEntityMekanism> ExtraMachineBuilder<ExtraFactoryMachine<TILE>, TILE, ?>
        // createExtraAdvancedFactoryMachine(Supplier<TileEntityTypeRegistryObject<TILE>> tileEntityRegistrar,
        // ILangEntry description, AdvancedFactoryType factoryType) {
        // return new ExtraMachineBuilder<>(new ExtraFactoryMachine<>(tileEntityRegistrar, description, factoryType));
        // }

        // public static <TILE extends TileEntityMekanism> ExtraMachineBuilder<ExtraFactoryMachine<TILE>, TILE, ?>
        // createExtraMoreMachineFactoryMachine(Supplier<TileEntityTypeRegistryObject<TILE>> tileEntityRegistrar,
        // ILangEntry description, MoreMachineFactoryType factoryType) {
        // return new ExtraMachineBuilder<>(new ExtraFactoryMachine<>(tileEntityRegistrar, description, factoryType));
        // }
    }
}
