package io.github.aletheiamask.babelmuseum.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class FmtTest {

    @Test
    void grouped() {
        assertEquals("65,536", Fmt.grouped(65536));
        assertEquals("327,680", Fmt.grouped(BigInteger.valueOf(327680)));
    }

    /** Room 4's shortcut through the top bits must agree with writing the number out in full. */
    @Test
    void approxOfHugeNumbersMatchesTheFullDecimal() {
        for (BigInteger n : new BigInteger[] {Library.books(), Library.rooms(), BigInteger.ONE.shiftLeft(5000).add(BigInteger.TEN)}) {
            String digits = n.toString();
            String expected = new java.math.BigDecimal(n).round(new java.math.MathContext(2, java.math.RoundingMode.HALF_UP))
                    .unscaledValue().toString();
            int exponent = digits.length() - 1;
            String mantissa = expected.charAt(0) + (expected.length() > 1 && expected.charAt(1) != '0' ? "." + expected.charAt(1) : "");
            if (expected.length() > 2 || expected.equals("10")) {
                continue; // rounding carried into a new digit; not the case for these numbers
            }
            assertEquals(mantissa + "×10^" + Fmt.grouped(exponent), Fmt.approx(n));
        }
        assertEquals("3.8×10^224,628", Fmt.approx(Library.books()));
    }

    @Test
    void demoShuffleKeepsAll16Patterns() {
        Shuffle p = new Shuffle(new BabelSpace(2, 4), "room4-demo");
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        int moved = 0;
        for (int i = 0; i < 16; i++) {
            int y = p.forward(BigInteger.valueOf(i)).intValue();
            seen.add(y);
            moved += y != i ? 1 : 0;
        }
        assertEquals(16, seen.size());
        org.junit.jupiter.api.Assertions.assertTrue(moved >= 12, "the lever should visibly move most patterns: " + moved);
    }

    @Test
    void approxRoundsInsteadOfTruncating() {
        // 2^1024 = 1.797...×10^308: the docs say ≈1.8×10^308, so the signs must too.
        assertEquals("1.8×10^308", Fmt.approx(BigInteger.ONE.shiftLeft(1024)));
        assertEquals("1×10^16", Fmt.approx(new BigInteger("9960000000000000")));
        assertEquals("6,095,689,385,410,816", Fmt.grouped(BigInteger.valueOf(94).pow(8)));
        assertEquals("6.1×10^15", Fmt.approx(BigInteger.valueOf(94).pow(8)));
        assertEquals("512", Fmt.approx(BigInteger.valueOf(512)));
    }

    @Test
    void durations() {
        assertEquals("11.4 ชั่วโมง", Fmt.duration(327680 / 8.0));
        assertEquals("30.0 วินาที", Fmt.duration(30));
    }

    @Test
    void yearsForNumbersPastADouble() {
        assertEquals("1 ปี", Fmt.years(BigInteger.valueOf(31_557_600)));
        assertEquals("0.0 วินาที", Fmt.years(BigInteger.ZERO));
        // The gallery's full run at 20 pictures a second: 16^256 / 20 seconds.
        assertEquals("2.8×10^299 ปี", Fmt.years(BigInteger.valueOf(16).pow(256).divide(BigInteger.valueOf(20))));
    }
}
