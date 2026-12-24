package com.jerry.mekextras.common.content.matrix;

import mekanism.api.annotations.NothingNullByDefault;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Exact energy aggregated across all cells. Each Mekanism container holds a signed long of whole joules,
 * but the matrix can hold more than one full container.
 *
 * @param units the non-negative energy in joules
 */
@NothingNullByDefault
public record MatrixEnergy(BigInteger units) implements Comparable<MatrixEnergy> {

    public static final MatrixEnergy ZERO = new MatrixEnergy(BigInteger.ZERO);

    public MatrixEnergy {
        if (units.signum() < 0) {
            throw new IllegalArgumentException("Matrix energy cannot be negative: " + units);
        }
    }

    public static MatrixEnergy of(long amount) {
        return amount == 0 ? ZERO : new MatrixEnergy(BigInteger.valueOf(amount));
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
     * Even 4,096 cells at Long.MAX_VALUE need only 75 bits on the wire.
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
        return new BigDecimal(units);
    }

    /**
     * Saturates only at a Mekanism API boundary. Internal arithmetic always uses the full amount.
     */
    public long toLong() {
        return units.bitLength() < Long.SIZE ? units.longValue() : Long.MAX_VALUE;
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
