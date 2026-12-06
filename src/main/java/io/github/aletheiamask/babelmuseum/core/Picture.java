package io.github.aletheiamask.babelmuseum.core;

import java.math.BigInteger;

/**
 * Room 3's pictures: 16x16 cells, each one of the 16 wool colours (0 = white ... 15 = black, Minecraft's dye order).
 * The gallery hangs them in plain counting order with cell 0 (top-left) as the lowest base-16 digit, the cell that
 * changes fastest, as in Every Icon. No shuffle: the address is the picture itself, one character per cell.
 */
public final class Picture {

    public static final int SIDE = 16;
    public static final int CELLS = SIDE * SIDE;
    public static final int COLOURS = 16;
    private static final String DIGITS = "0123456789abcdef";

    private Picture() {
    }

    /** How many pictures there are: 16^256. */
    public static BigInteger count() {
        return BigInteger.valueOf(COLOURS).pow(CELLS);
    }

    /** The picture's place in counting order: the sum of colour(k) * 16^k. */
    public static BigInteger number(byte[] cells) {
        check(cells);
        StringBuilder hex = new StringBuilder(CELLS);
        for (int k = CELLS - 1; k >= 0; k--) {
            hex.append(DIGITS.charAt(cells[k]));
        }
        return new BigInteger(hex.toString(), 16);
    }

    public static byte[] fromNumber(BigInteger n) {
        if (n.signum() < 0 || n.compareTo(count()) >= 0) {
            throw new IllegalArgumentException("no picture has number " + n);
        }
        byte[] cells = new byte[CELLS];
        for (int k = 0; k < CELLS; k++) {
            cells[k] = (byte) (n.shiftRight(4 * k).intValue() & 15);
        }
        return cells;
    }

    /** The address card: one character per cell, in reading order, so it is the picture written out. */
    public static String address(byte[] cells) {
        check(cells);
        StringBuilder out = new StringBuilder(CELLS);
        for (byte c : cells) {
            out.append(digit(c));
        }
        return out.toString();
    }

    public static char digit(int colour) {
        return DIGITS.charAt(colour);
    }

    private static void check(byte[] cells) {
        if (cells.length != CELLS) {
            throw new IllegalArgumentException("a picture has " + CELLS + " cells, not " + cells.length);
        }
        for (byte c : cells) {
            if (c < 0 || c >= COLOURS) {
                throw new IllegalArgumentException("colour out of range: " + c);
            }
        }
    }
}
