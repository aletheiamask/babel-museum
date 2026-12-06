package io.github.aletheiamask.babelmuseum.core;

import java.math.BigInteger;

/**
 * Every string of {@code length} symbols drawn from {@code symbols} choices, numbered 0 .. symbols^length - 1.
 *
 * <p>Symbol 0 of a string is the least significant digit, so in a grid read left-to-right, top-to-bottom the
 * top-left cell changes fastest when counting (the same way Every Icon counts). The symbol count must be a power of
 * two: every digit is then a fixed group of bits and no big division is ever needed (see docs/algorithm.md §1).
 */
public final class BabelSpace {

    private final int symbols;
    private final int bitsPerSymbol;
    private final int length;
    private final BigInteger mask;

    public BabelSpace(int symbols, int length) {
        if (symbols < 2 || Integer.bitCount(symbols) != 1) {
            throw new IllegalArgumentException("symbols must be a power of two >= 2: " + symbols);
        }
        if (length < 1) {
            throw new IllegalArgumentException("length must be >= 1: " + length);
        }
        this.symbols = symbols;
        this.bitsPerSymbol = Integer.numberOfTrailingZeros(symbols);
        this.length = length;
        this.mask = BigInteger.ONE.shiftLeft(totalBits()).subtract(BigInteger.ONE);
    }

    public int symbols() {
        return symbols;
    }

    public int length() {
        return length;
    }

    public int bitsPerSymbol() {
        return bitsPerSymbol;
    }

    /** Bits needed to name one item: also the number of yes/no questions in the guessing game. */
    public int totalBits() {
        return bitsPerSymbol * length;
    }

    /** How many items the space holds: symbols^length. */
    public BigInteger size() {
        return mask.add(BigInteger.ONE);
    }

    /** All ones, {@code size() - 1}; {@code x.and(mask())} is x mod size. */
    public BigInteger mask() {
        return mask;
    }

    public boolean contains(BigInteger n) {
        return n.signum() >= 0 && n.bitLength() <= totalBits();
    }

    public BigInteger toNumber(int[] digits) {
        if (digits.length != length) {
            throw new IllegalArgumentException("expected " + length + " digits, got " + digits.length);
        }
        long[] w = new long[words()];
        for (int i = 0; i < length; i++) {
            int d = digits[i];
            if (d < 0 || d >= symbols) {
                throw new IllegalArgumentException("digit " + i + " out of range: " + d);
            }
            write(w, i * bitsPerSymbol, d);
        }
        return fromWords(w);
    }

    public int[] toDigits(BigInteger n) {
        long[] w = toWords(n);
        int[] digits = new int[length];
        for (int i = 0; i < length; i++) {
            digits[i] = read(w, i * bitsPerSymbol);
        }
        return digits;
    }

    /** Reverses the order of the {@code length} digits, keeping leading zeros. Its own inverse. */
    public BigInteger reverseDigits(BigInteger n) {
        long[] in = toWords(n);
        long[] out = new long[in.length];
        for (int i = 0, j = length - 1; i < length; i++, j--) {
            write(out, j * bitsPerSymbol, read(in, i * bitsPerSymbol));
        }
        return fromWords(out);
    }

    // Digits are moved as bit groups inside little-endian long words: linear time, no big division.

    private int words() {
        return (totalBits() + 63) >>> 6;
    }

    private long[] toWords(BigInteger n) {
        if (!contains(n)) {
            throw new IllegalArgumentException("number outside the space");
        }
        byte[] be = n.toByteArray();
        long[] w = new long[words()];
        for (int j = 0; j < be.length; j++) {
            int b = be[be.length - 1 - j] & 0xFF;
            if (b != 0) {
                w[j >>> 3] |= (long) b << ((j & 7) << 3);
            }
        }
        return w;
    }

    private static BigInteger fromWords(long[] w) {
        // One spare leading byte keeps the value positive.
        byte[] be = new byte[w.length * 8 + 1];
        for (int j = 0; j < w.length * 8; j++) {
            be[be.length - 1 - j] = (byte) (w[j >>> 3] >>> ((j & 7) << 3));
        }
        return new BigInteger(be);
    }

    private int read(long[] w, int pos) {
        int word = pos >>> 6;
        int off = pos & 63;
        long v = w[word] >>> off;
        if (off + bitsPerSymbol > 64) {
            v |= w[word + 1] << (64 - off);
        }
        return (int) (v & (symbols - 1));
    }

    private void write(long[] w, int pos, int value) {
        int word = pos >>> 6;
        int off = pos & 63;
        w[word] |= (long) value << off;
        if (off + bitsPerSymbol > 64) {
            w[word + 1] |= (long) value >>> (64 - off);
        }
    }
}
