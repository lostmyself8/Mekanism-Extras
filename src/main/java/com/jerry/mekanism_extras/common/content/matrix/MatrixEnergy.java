package com.jerry.mekanism_extras.common.content.matrix;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.math.FloatingLong;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Immutable matrix energy in ten-thousandths of a joule. This preserves Mekanism's full precision even when
 * aggregating more than one unsigned 64-bit energy container.
 *
 * @param units the non-negative number of 0.0001 J units
 */
@NothingNullByDefault
public record MatrixEnergy(BigInteger units) implements Comparable<MatrixEnergy> {

    public static final MatrixEnergy ZERO = new MatrixEnergy(BigInteger.ZERO);
    private static final int DECIMAL_PLACES = 4;
    private static final int UNITS_PER_JOULE = 10_000;
    private static final BigInteger SCALE = BigInteger.valueOf(UNITS_PER_JOULE);
    private static final BigInteger MAX_FLOATING_UNITS = SCALE.shiftLeft(Long.SIZE).subtract(BigInteger.ONE);

    public MatrixEnergy {
        if (units.signum() < 0) {
            throw new IllegalArgumentException("Matrix energy cannot be negative: " + units);
        }
    }

    /**
     * Reads the unsigned integer bits directly. FloatingLong.longValue() would discard the high bit and fraction.
     */
    public static MatrixEnergy of(FloatingLong amount) {
        if (amount.isZero()) {
            return ZERO;
        }
        long whole = amount.getValue();
        short fraction = amount.getDecimal();
        if (whole >= 0 && whole <= (Long.MAX_VALUE - fraction) / UNITS_PER_JOULE) {
            return new MatrixEnergy(BigInteger.valueOf(whole * UNITS_PER_JOULE + fraction));
        }
        return new MatrixEnergy(unsigned(whole).multiply(SCALE).add(BigInteger.valueOf(fraction)));
    }

    private static BigInteger unsigned(long value) {
        return value < 0 ? BigInteger.valueOf(value & Long.MAX_VALUE).setBit(Long.SIZE - 1) : BigInteger.valueOf(value);
    }

    /**
     * Reassembles the unsigned high and low words sent by the matrix container trackers.
     */
    public static MatrixEnergy fromParts(long high, long low) {
        if (high == 0) {
            return low == 0 ? ZERO : new MatrixEnergy(unsigned(low));
        }
        return new MatrixEnergy(unsigned(high).shiftLeft(Long.SIZE).add(unsigned(low)));
    }

    /**
     * Even 4,096 cells at FloatingLong.MAX_VALUE need only 90 bits on the wire.
     */
    public long high() {
        if (units.bitLength() > 2 * Long.SIZE) {
            throw new ArithmeticException("Matrix energy exceeds the 128-bit synchronization format: " + units);
        }
        return units.shiftRight(Long.SIZE).longValue();
    }

    /**
     * The raw low 64 bits, including the sign bit of the Java long.
     */
    public long low() {
        return units.longValue();
    }

    public BigDecimal joules() {
        return new BigDecimal(units, DECIMAL_PLACES);
    }

    /**
     * Saturates only at a Mekanism API boundary. Internal arithmetic always uses the full amount.
     */
    public FloatingLong toFloatingLong() {
        if (isZero()) {
            return FloatingLong.ZERO;
        }
        if (units.bitLength() < Long.SIZE) {
            long value = units.longValue();
            return FloatingLong.create(value / UNITS_PER_JOULE, (short) (value % UNITS_PER_JOULE));
        }
        if (units.compareTo(MAX_FLOATING_UNITS) >= 0) {
            return FloatingLong.MAX_VALUE;
        }
        BigInteger[] parts = units.divideAndRemainder(SCALE);
        // The quotient fits an unsigned long, so preserve its bit pattern even when the sign bit is set.
        return FloatingLong.create(parts[0].longValue(), parts[1].shortValueExact());
    }

    /**
     * Integer division keeps an almost-full matrix one step below full, even at the largest capacity.
     */
    public int scale(int steps, MatrixEnergy capacity) {
        if (isZero() || capacity.isZero()) {
            return 0;
        }
        return compareTo(capacity) >= 0 ? steps : units.multiply(BigInteger.valueOf(steps)).divide(capacity.units).intValueExact();
    }

    /**
     * Continuous fill fraction for rendering. Discrete outputs use {@link #scale(int, MatrixEnergy)}.
     */
    public double ratio(MatrixEnergy capacity) {
        if (isZero() || capacity.isZero()) {
            return 0;
        }
        if (compareTo(capacity) >= 0) {
            return 1;
        }
        // A one-unit gap can be smaller than a double's precision. Reserve 1 for actually full matrices.
        return Math.min(Math.nextDown(1D), units.doubleValue() / capacity.units.doubleValue());
    }

    /**
     * A cell loaded after a capacity reduction can retain more energy than its new limit.
     */
    public MatrixEnergy neededFor(MatrixEnergy capacity) {
        return compareTo(capacity) >= 0 ? ZERO : capacity.subtract(this);
    }

    public boolean isZero() {
        return units.signum() == 0;
    }

    public MatrixEnergy add(MatrixEnergy other) {
        if (other.isZero()) {
            return this;
        }
        return isZero() ? other : new MatrixEnergy(units.add(other.units));
    }

    public MatrixEnergy subtract(MatrixEnergy other) {
        if (other.isZero()) {
            return this;
        }
        return equals(other) ? ZERO : new MatrixEnergy(units.subtract(other.units));
    }

    MatrixEnergy min(MatrixEnergy other) {
        return compareTo(other) <= 0 ? this : other;
    }

    @Override
    public int compareTo(MatrixEnergy other) {
        return units.compareTo(other.units);
    }
}
