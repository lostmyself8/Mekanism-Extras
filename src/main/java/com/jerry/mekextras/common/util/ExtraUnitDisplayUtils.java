package com.jerry.mekextras.common.util;

import com.jerry.mekextras.common.content.matrix.MatrixEnergy;

import mekanism.api.text.TextComponentUtil;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;
import mekanism.common.util.UnitDisplayUtils.MeasurementUnit;

import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.function.Function;

/**
 * Formats matrix totals that can exceed the range of Mekanism's energy containers.
 */
public final class ExtraUnitDisplayUtils {

    private static final int PREFIX_STEP = 3;
    private static final BigDecimal NEXT_PREFIX = BigDecimal.ONE.scaleByPowerOfTen(PREFIX_STEP);
    // Keep 16 fractional places for repeating conversions from the double-valued config, regardless of the integer
    // part.
    private static final int REPEATING_SCALE = MathContext.DECIMAL64.getPrecision();

    private ExtraUnitDisplayUtils() {}

    /**
     * Capture the configured joules per unit once for both sides of a fraction. Converting one joule to a long would
     * lose fractional FE.
     */
    public static Function<MatrixEnergy, Component> energyFormatter(EnergyUnit unit, boolean exact) {
        BigDecimal joulesPerUnit = BigDecimal.valueOf(unit.getConversion());
        return energy -> display(energy.joules(), joulesPerUnit, unit, exact);
    }

    private static Component display(BigDecimal joules, BigDecimal joulesPerUnit, EnergyUnit unit, boolean exact) {
        if (exact || joules.signum() == 0) {
            return TextComponentUtil.build(fullValue(joules, joulesPerUnit).toPlainString() + " ", unit);
        }
        // Find the order of magnitude before dividing so even values just below a rollover are rounded only once.
        int exponent = joules.precision() - joules.scale() - joulesPerUnit.precision() + joulesPerUnit.scale();
        if (joules.compareTo(joulesPerUnit.scaleByPowerOfTen(exponent)) < 0) {
            exponent--;
        }
        BigIntegerMeasurementUnit prefix = BigIntegerMeasurementUnit.forExponent(exponent);
        BigDecimal value = prefix.process(joules).divide(joulesPerUnit, 2, RoundingMode.HALF_UP);
        if (value.compareTo(NEXT_PREFIX) >= 0 && prefix != BigIntegerMeasurementUnit.QUETTA) {
            prefix = BigIntegerMeasurementUnit.forExponent(prefix.exponent + PREFIX_STEP);
            value = BigDecimal.ONE;
        }
        BigDecimal stripped = value.stripTrailingZeros();
        if (stripped.scale() <= 0) {
            value = stripped;
        }
        return TextComponentUtil.build(value.toPlainString() + " " + prefix.getName(true), unit);
    }

    private static BigDecimal fullValue(BigDecimal joules, BigDecimal joulesPerUnit) {
        if (joules.signum() == 0 || joulesPerUnit.compareTo(BigDecimal.ONE) == 0) {
            return joules;
        }
        // A terminating quotient only has factors 2 and 5 in its reduced denominator.
        // The divisor's bit length bounds their exponents, so no finite decimal digits are lost.
        int scale = Math.max(REPEATING_SCALE, joulesPerUnit.unscaledValue().bitLength() - joulesPerUnit.scale());
        BigDecimal value = joules.divide(joulesPerUnit, scale, RoundingMode.HALF_UP);
        if (scale > REPEATING_SCALE && value.multiply(joulesPerUnit).compareTo(joules) != 0) {
            value = joules.divide(joulesPerUnit, REPEATING_SCALE, RoundingMode.HALF_UP);
        }
        return value.stripTrailingZeros();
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
