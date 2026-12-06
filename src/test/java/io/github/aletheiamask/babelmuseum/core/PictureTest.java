package io.github.aletheiamask.babelmuseum.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;

class PictureTest {

    @Test
    void whiteIsZeroAndBlackIsTheLast() {
        byte[] cells = new byte[Picture.CELLS];
        assertEquals(BigInteger.ZERO, Picture.number(cells));
        Arrays.fill(cells, (byte) 15);
        assertEquals(Picture.count().subtract(BigInteger.ONE), Picture.number(cells));
        assertEquals("f".repeat(256), Picture.address(cells));
    }

    @Test
    void topLeftIsTheLowestDigit() {
        // Every Icon order: the top-left cell changes on every step, the next one every 16 steps.
        byte[] cells = new byte[Picture.CELLS];
        cells[0] = 1;
        assertEquals(BigInteger.ONE, Picture.number(cells));
        cells[0] = 0;
        cells[1] = 1;
        assertEquals(BigInteger.valueOf(16), Picture.number(cells));
        assertEquals("01" + "0".repeat(254), Picture.address(cells));
    }

    @Test
    void roundTripAndAddressLengthEqualsCells() {
        Random r = new Random(7);
        for (int i = 0; i < 200; i++) {
            byte[] cells = new byte[Picture.CELLS];
            for (int k = 0; k < cells.length; k++) {
                cells[k] = (byte) r.nextInt(16);
            }
            assertArrayEquals(cells, Picture.fromNumber(Picture.number(cells)));
            assertEquals(Picture.CELLS, Picture.address(cells).length());
        }
    }

    @Test
    void countMatchesTheSigns() {
        assertEquals("1.8×10^308", Fmt.approx(Picture.count()));
        assertThrows(IllegalArgumentException.class, () -> Picture.fromNumber(Picture.count()));
        assertThrows(IllegalArgumentException.class, () -> Picture.number(new byte[3]));
    }
}
