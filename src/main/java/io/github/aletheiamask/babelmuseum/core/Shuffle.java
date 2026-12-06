package io.github.aletheiamask.babelmuseum.core;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * The invertible shuffle P from docs/algorithm.md §3: four rounds of
 * {@code x <- (a*x + c) mod M} followed by reversing the digit order.
 *
 * <p>Both constants of every round are as long as the whole space. Short constants (say one 256-bit hash) only mix
 * a narrow window of digits, and neighbouring books would then look almost the same.
 */
public final class Shuffle {

    public static final int ROUNDS = 4;

    private static final BigInteger TWO = BigInteger.valueOf(2);

    private final BabelSpace space;
    private final BigInteger[] a;
    private final BigInteger[] aInverse;
    private final BigInteger[] c;

    /** @param label names the room; different labels give unrelated shuffles of the same space */
    public Shuffle(BabelSpace space, String label) {
        this.space = space;
        int bits = space.totalBits();
        this.a = new BigInteger[ROUNDS];
        this.aInverse = new BigInteger[ROUNDS];
        this.c = new BigInteger[ROUNDS];
        for (int i = 0; i < ROUNDS; i++) {
            // Odd means coprime with a power-of-two space, so the affine step can be undone.
            a[i] = derive("babel-museum/" + label + "/a/" + i, bits).setBit(0);
            aInverse[i] = inverseModPowerOfTwo(a[i], bits);
            BigInteger ci = derive("babel-museum/" + label + "/c/" + i, bits);
            c[i] = ci.signum() == 0 ? BigInteger.ONE : ci;
        }
    }

    public BabelSpace space() {
        return space;
    }

    /** Address to content. */
    public BigInteger forward(BigInteger x) {
        requireInSpace(x);
        BigInteger mask = space.mask();
        for (int i = 0; i < ROUNDS; i++) {
            x = a[i].multiply(x).add(c[i]).and(mask);
            x = space.reverseDigits(x);
        }
        return x;
    }

    /** Content to address: this is what search runs. */
    public BigInteger inverse(BigInteger y) {
        requireInSpace(y);
        BigInteger mask = space.mask();
        for (int i = ROUNDS - 1; i >= 0; i--) {
            y = space.reverseDigits(y);
            // and(mask) on a negative difference still gives the right residue (two's complement).
            y = y.subtract(c[i]).multiply(aInverse[i]).and(mask);
        }
        return y;
    }

    private void requireInSpace(BigInteger n) {
        if (!space.contains(n)) {
            throw new IllegalArgumentException("number outside the space");
        }
    }

    /** Concatenates SHA-256(label + "/" + k) for k = 0, 1, ... and keeps the top {@code bits} bits. */
    static BigInteger derive(String label, int bits) {
        MessageDigest sha;
        try {
            sha = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int k = 0; out.size() * 8L < bits; k++) {
            out.writeBytes(sha.digest((label + "/" + k).getBytes(StandardCharsets.UTF_8)));
        }
        return new BigInteger(1, out.toByteArray()).shiftRight(out.size() * 8 - bits);
    }

    /** Newton iteration for the inverse of an odd number modulo 2^bits; each step doubles the correct bits. */
    static BigInteger inverseModPowerOfTwo(BigInteger odd, int bits) {
        if (!odd.testBit(0)) {
            throw new IllegalArgumentException("only odd numbers have an inverse mod 2^k");
        }
        BigInteger x = BigInteger.ONE;
        int known = 1;
        while (known < bits) {
            known = Math.min(known * 2, bits);
            BigInteger m = BigInteger.ONE.shiftLeft(known).subtract(BigInteger.ONE);
            BigInteger ax = odd.and(m).multiply(x).and(m);
            x = x.multiply(TWO.subtract(ax)).and(m);
        }
        return x;
    }
}
