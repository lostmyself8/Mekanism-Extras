package com.jerry.mekextras.common.util;

import com.jerry.mekextras.common.content.matrix.MatrixEnergy;

import mekanism.api.text.TextComponentUtil;
import mekanism.common.MekanismLang;
import mekanism.common.util.UnitDisplayUtils.MeasurementUnit;

import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.Function;

/**
 * Formats matrix totals that can exceed the range of Mekanism's energy containers.
 */
public final class ExtraUnitDisplayUtils {

    private static final int PREFIX_STEP = 3;
    private static final BigDecimal NEXT_PREFIX = BigDecimal.ONE.scaleByPowerOfTen(PREFIX_STEP);

    private ExtraUnitDisplayUtils() {}

    public static Function<MatrixEnergy, Component> energyFormatter(boolean exact) {
        return amount -> display(new BigDecimal(amount.units()), exact);
    }

    private static Component display(BigDecimal energy, boolean exact) {
        if (exact || energy.signum() == 0) {
            return TextComponentUtil.build(energy.toPlainString() + " ", MekanismLang.ENERGY_FORGE);
        }
        int exponent = energy.precision() - energy.scale() - 1;
        BigIntegerMeasurementUnit prefix = BigIntegerMeasurementUnit.forExponent(exponent);
        BigDecimal value = prefix.process(energy).setScale(2, RoundingMode.HALF_UP);
        if (value.compareTo(NEXT_PREFIX) >= 0 && prefix != BigIntegerMeasurementUnit.QUETTA) {
            prefix = BigIntegerMeasurementUnit.forExponent(prefix.exponent + PREFIX_STEP);
            value = BigDecimal.ONE;
        }
        BigDecimal stripped = value.stripTrailingZeros();
        if (stripped.scale() <= 0) {
            value = stripped;
        }
        return TextComponentUtil.build(value.toPlainString() + " " + prefix.getName(true), MekanismLang.ENERGY_FORGE);
    }

    /**
     * SI prefixes for the matrix's BigInteger-backed amounts, ordered by increasing decimal exponent.
     */
    public enum BigIntegerMeasurementUnit {

        MILLI(MeasurementUnit.MILLI, -3),
        BASE(MeasurementUnit.BASE, 0),
        KILO(MeasurementUnit.KILO, 3),
        MEGA(MeasurementUnit.MEGA, 6),
        GIGA(MeasurementUnit.GIGA, 9),
        TERA(MeasurementUnit.TERA, 12),
        PETA(MeasurementUnit.PETA, 15),
        EXA(MeasurementUnit.EXA, 18),
        ZETTA(MeasurementUnit.ZETTA, 21),
        YOTTA(MeasurementUnit.YOTTA, 24),
        RONNA("Ronna", "R", 27),
        QUETTA("Quetta", "Q", 30);

        private static final BigIntegerMeasurementUnit[] UNITS = values();

        private final String name;
        private final String symbol;
        private final int exponent;

        BigIntegerMeasurementUnit(MeasurementUnit unit, int exponent) {
            this(unit.getName(false), unit.getName(true), exponent);
        }

        BigIntegerMeasurementUnit(String name, String symbol, int exponent) {
            this.name = name;
            this.symbol = symbol;
            this.exponent = exponent;
        }

        private static BigIntegerMeasurementUnit forExponent(int exponent) {
            BigIntegerMeasurementUnit selected = MILLI;
            for (BigIntegerMeasurementUnit unit : UNITS) {
                if (unit.exponent > exponent) {
                    break;
                }
                selected = unit;
            }
            return selected;
        }

        /**
         * Returns the SI symbol for compact labels or the full prefix name.
         */
        public String getName(boolean isShort) {
            return isShort ? symbol : name;
        }

        /**
         * Scales the base-unit amount exactly so rounding only happens when the label is formatted.
         */
        public BigDecimal process(BigDecimal value) {
            return value.scaleByPowerOfTen(-exponent);
        }
    }
}
