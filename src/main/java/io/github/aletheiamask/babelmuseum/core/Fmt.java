package io.github.aletheiamask.babelmuseum.core;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** Number wording shown to players. Every figure on a sign comes through here, computed, never typed in. */
public final class Fmt {

    private static final BigInteger WRITE_OUT_LIMIT = BigInteger.TEN.pow(15);
    /** A Julian year, 365.25 days, the same year {@link #duration} uses. */
    private static final int HUGE_BITS = 4096;
    private static final BigInteger SECONDS_PER_YEAR = BigInteger.valueOf(31_557_600);

    private Fmt() {
    }

    /** 65536 → "65,536". */
    public static String grouped(long n) {
        return NumberFormat.getIntegerInstance(Locale.US).format(n);
    }

    /** 65536 → "65,536". Writes out every digit however long. */
    public static String grouped(BigInteger n) {
        return NumberFormat.getIntegerInstance(Locale.US).format(n);
    }

    /** Writes the number out when it is short, else "1.8×10^308" rounded to two significant figures. */
    public static String approx(BigInteger n) {
        if (n.abs().compareTo(WRITE_OUT_LIMIT) < 0) {
            return grouped(n);
        }
        if (n.bitLength() > HUGE_BITS) {
            return approxHuge(n.abs());
        }
        int exponent = n.abs().toString().length() - 1;
        BigDecimal mantissa = new BigDecimal(n).movePointLeft(exponent).round(new MathContext(2, RoundingMode.HALF_UP));
        if (mantissa.abs().compareTo(BigDecimal.TEN) >= 0) {
            mantissa = mantissa.movePointLeft(1);
            exponent++;
        }
        return mantissa.stripTrailingZeros().toPlainString() + "×10^" + grouped(exponent);
    }

    /**
     * Room 4's numbers have hundreds of thousands of digits; writing them in decimal just to read the first two is
     * slow. Their size comes from the top 62 bits instead: log10(n) = log10(top) + shifted·log10(2).
     */
    private static String approxHuge(BigInteger n) {
        int shifted = n.bitLength() - 62;
        double log = Math.log10(n.shiftRight(shifted).doubleValue()) + shifted * Math.log10(2);
        long exponent = (long) Math.floor(log);
        BigDecimal mantissa = BigDecimal.valueOf(Math.pow(10, log - exponent)).round(new MathContext(2, RoundingMode.HALF_UP));
        if (mantissa.compareTo(BigDecimal.TEN) >= 0) {
            mantissa = mantissa.movePointLeft(1);
            exponent++;
        }
        return mantissa.stripTrailingZeros().toPlainString() + "×10^" + grouped(exponent);
    }

    /** Seconds too many for a double, as "≈ 2.8×10^299 ปี". */
    public static String years(BigInteger seconds) {
        BigInteger years = seconds.divide(SECONDS_PER_YEAR);
        if (years.signum() == 0) {
            return duration(seconds.doubleValue());
        }
        return approx(years) + " ปี";
    }

    /** Seconds as Thai words, picking the largest sensible unit. */
    public static String duration(double seconds) {
        if (Double.isInfinite(seconds) || Double.isNaN(seconds)) {
            throw new IllegalArgumentException("use durationYears for numbers too large for a double");
        }
        if (seconds < 60) {
            return String.format(Locale.US, "%.1f วินาที", seconds);
        }
        if (seconds < 3600) {
            return String.format(Locale.US, "%.1f นาที", seconds / 60);
        }
        if (seconds < 86400 * 2) {
            return String.format(Locale.US, "%.1f ชั่วโมง", seconds / 3600);
        }
        if (seconds < 86400 * 365.25 * 2) {
            return String.format(Locale.US, "%.1f วัน", seconds / 86400);
        }
        return String.format(Locale.US, "%,.0f ปี", seconds / (86400 * 365.25));
    }
}
