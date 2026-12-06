package io.github.aletheiamask.babelmuseum.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.BitSet;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ShuffleTest {

    /** Room 4 book size used for the real-scale tests: 410 pages x 14 lines x 26 letters (docs/algorithm.md §5). */
    private static final int BOOK_LETTERS = Library.LETTERS;

    @Test
    void digitsRoundTrip() {
        BabelSpace space = new BabelSpace(32, 7);
        int[] digits = {31, 0, 5, 17, 0, 0, 1};
        assertArrayEquals(digits, space.toDigits(space.toNumber(digits)));
        assertEquals(BigInteger.valueOf(31 + 5 * 32 * 32), new BabelSpace(32, 3).toNumber(new int[] {31, 0, 5}));
    }

    @Test
    void wordBoundariesForEveryWidth() {
        Random rnd = new Random(5);
        for (int symbols : new int[] {2, 4, 8, 16, 32, 64, 1 << 20}) {
            BabelSpace space = new BabelSpace(symbols, 131);
            int[] d = new int[space.length()];
            for (int i = 0; i < d.length; i++) {
                d[i] = rnd.nextInt(symbols);
            }
            BigInteger n = space.toNumber(d);
            assertArrayEquals(d, space.toDigits(n));
            int[] r = space.toDigits(space.reverseDigits(n));
            for (int i = 0; i < d.length; i++) {
                assertEquals(d[i], r[d.length - 1 - i]);
            }
        }
    }

    @Test
    void reverseKeepsLeadingZeros() {
        BabelSpace space = new BabelSpace(2, 4);
        // 0001 read low-first is 1; reversed it becomes 1000, which is 8.
        assertEquals(BigInteger.valueOf(8), space.reverseDigits(BigInteger.ONE));
    }

    @Test
    void newtonInverse() {
        Random rnd = new Random(1);
        for (int bits : new int[] {1, 2, 9, 64, 1000, 4097}) {
            BigInteger a = new BigInteger(bits, rnd).setBit(0).and(BigInteger.ONE.shiftLeft(bits).subtract(BigInteger.ONE));
            BigInteger inv = Shuffle.inverseModPowerOfTwo(a, bits);
            BigInteger mask = BigInteger.ONE.shiftLeft(bits).subtract(BigInteger.ONE);
            assertEquals(BigInteger.ONE, a.multiply(inv).and(mask), "bits=" + bits);
        }
    }

    /** Every input maps to a different output, and back: a full proof of bijection on small spaces. */
    @Test
    void exhaustiveBijection() {
        assertBijection(new BabelSpace(2, 9));
        assertBijection(new BabelSpace(2, 16));
        assertBijection(new BabelSpace(32, 3));
        assertBijection(new BabelSpace(16, 4));
    }

    private static void assertBijection(BabelSpace space) {
        Shuffle p = new Shuffle(space, "test");
        int size = space.size().intValueExact();
        BitSet seen = new BitSet(size);
        for (int x = 0; x < size; x++) {
            BigInteger bx = BigInteger.valueOf(x);
            BigInteger y = p.forward(bx);
            int yi = y.intValueExact();
            assertTrue(yi >= 0 && yi < size);
            assertTrue(!seen.get(yi), "collision at " + x);
            seen.set(yi);
            assertEquals(bx, p.inverse(y));
        }
        assertEquals(size, seen.cardinality());
    }

    @Test
    void bookZeroIsNotBlank() {
        Shuffle p = new Shuffle(new BabelSpace(32, BOOK_LETTERS), "room4");
        assertNotEquals(BigInteger.ZERO, p.forward(BigInteger.ZERO));
    }

    @Test
    void realScaleRoundTrip() {
        BabelSpace space = new BabelSpace(32, BOOK_LETTERS);
        Shuffle p = new Shuffle(space, "room4");
        Random rnd = new Random(42);
        BigInteger[] samples = {
            BigInteger.ZERO, space.mask(), BigInteger.ONE,
            new BigInteger(space.totalBits(), rnd), new BigInteger(space.totalBits(), rnd),
        };
        for (BigInteger x : samples) {
            assertEquals(x, p.inverse(p.forward(x)));
        }
    }

    /**
     * Neighbouring books must differ almost everywhere. This is the test that fails if the round constants are short
     * (see docs/algorithm.md).
     */
    @Test
    void neighbouringBooksDifferEverywhere() {
        BabelSpace space = new BabelSpace(32, BOOK_LETTERS);
        Shuffle p = new Shuffle(space, "room4");
        Random rnd = new Random(7);
        double expected = space.length() * (1 - 1.0 / space.symbols());
        for (int t = 0; t < 4; t++) {
            BigInteger b = new BigInteger(space.totalBits() - 1, rnd);
            int[] x = space.toDigits(p.forward(b));
            int[] y = space.toDigits(p.forward(b.add(BigInteger.ONE)));
            int differ = 0;
            for (int i = 0; i < x.length; i++) {
                if (x[i] != y[i]) {
                    differ++;
                }
            }
            assertTrue(differ >= 0.95 * expected, "only " + differ + " of " + space.length() + " letters differ");
        }
    }

    @Test
    void realScaleSpeed() {
        BabelSpace space = new BabelSpace(32, BOOK_LETTERS);
        long t0 = System.nanoTime();
        Shuffle p = new Shuffle(space, "room4");
        long t1;
        System.out.printf("room4 setup=%.1fms%n", (System.nanoTime() - t0) / 1e6);
        BigInteger x = new BigInteger(space.totalBits(), new Random(3));
        for (int i = 0; i < 20; i++) {
            p.inverse(p.forward(x));
        }
        t1 = System.nanoTime();
        BigInteger y = null;
        for (int i = 0; i < 5; i++) {
            y = p.forward(x);
        }
        long t2 = System.nanoTime();
        for (int i = 0; i < 5; i++) {
            p.inverse(y);
        }
        long t3 = System.nanoTime();
        System.out.printf("room4 bits=%d after warm-up: forward=%.1fms inverse=%.1fms%n", space.totalBits(),
                (t2 - t1) / 5e6, (t3 - t2) / 5e6);
    }
}
