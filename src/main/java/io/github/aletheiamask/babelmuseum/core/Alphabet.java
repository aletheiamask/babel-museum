package io.github.aletheiamask.babelmuseum.core;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Room 4's 32 Thai letters (docs/algorithm.md §5). Only characters that sit on the base line are used: Minecraft does
 * not shape Thai, so vowels and tone marks that stack above or below a consonant would float in the wrong place.
 * Letter 0 is the space, so an "exact" search pads the rest of the book with spaces.
 */
public final class Alphabet {

    /** 1 space + 22 consonants + 8 vowels + ๆ = 32. */
    public static final String LETTERS = " กขคงจชดตทนบปพฟมยรลวสหอาเแโไใะำๆ";
    public static final int SIZE = 32;

    private static final int[] INDEX = new int[0x10000];

    static {
        if (LETTERS.length() != SIZE) {
            throw new IllegalStateException("alphabet must have " + SIZE + " letters, has " + LETTERS.length());
        }
        java.util.Arrays.fill(INDEX, -1);
        for (int i = 0; i < SIZE; i++) {
            INDEX[LETTERS.charAt(i)] = i;
        }
    }

    private Alphabet() {
    }

    public static char letter(int digit) {
        return LETTERS.charAt(digit);
    }

    /** The digit of a character, or -1 if the library does not have it. */
    public static int digit(char c) {
        return INDEX[c];
    }

    /** Characters of {@code text} the library does not have, in order of first appearance. */
    public static Set<Character> missing(String text) {
        Set<Character> out = new LinkedHashSet<>();
        for (int i = 0; i < text.length(); i++) {
            if (digit(text.charAt(i)) < 0) {
                out.add(text.charAt(i));
            }
        }
        return out;
    }

    public static int[] encode(String text) {
        int[] out = new int[text.length()];
        for (int i = 0; i < out.length; i++) {
            out[i] = digit(text.charAt(i));
            if (out[i] < 0) {
                throw new IllegalArgumentException("not in the alphabet: " + text.charAt(i));
            }
        }
        return out;
    }

    public static String decode(int[] digits, int from, int to) {
        StringBuilder out = new StringBuilder(to - from);
        for (int i = from; i < to; i++) {
            out.append(letter(digits[i]));
        }
        return out.toString();
    }
}
