package io.github.aletheiamask.babelmuseum.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LibraryTest {

    @Test
    void alphabetHas32DistinctFlatLetters() {
        assertEquals(32, Alphabet.LETTERS.chars().distinct().count());
        assertEquals(' ', Alphabet.letter(0));
        for (char c : Alphabet.LETTERS.toCharArray()) {
            // No Thai mark that stacks above or below (Unicode category Mn): Minecraft would draw it in the wrong place.
            assertTrue(Character.getType(c) != Character.NON_SPACING_MARK, "stacking mark " + c);
        }
        assertEquals(Set.of('่', 'A'), Alphabet.missing("มา่A"));
        assertEquals("มาตา", Alphabet.decode(Alphabet.encode("มาตา"), 0, 4));
    }

    @Test
    void sizesMatchTheDocs() {
        assertEquals(149_240, Library.LETTERS);
        assertEquals(746_200, Library.space().totalBits());
        assertEquals(640, Library.PER_ROOM);
        // 2^746200 mod 640: divisible by 128 and 1 mod 5, so 256 books in the last room.
        assertEquals(256, Library.lastRoomBooks());
        assertEquals(149_239, Library.roomLetters());
        // The full address (room letters plus wall, shelf and volume) is as long as the book.
        double placeLetters = Math.log(Library.PER_ROOM) / Math.log(32);
        assertTrue(Math.abs(Library.roomLetters() + placeLetters - Library.LETTERS) < 1.2);
    }

    @Test
    void addressRoundTrip() {
        Random rnd = new Random(11);
        BigInteger last = Library.books().subtract(BigInteger.ONE);
        for (BigInteger b : new BigInteger[] {BigInteger.ZERO, BigInteger.valueOf(639), BigInteger.valueOf(640), last,
                new BigInteger(459_000, rnd)}) {
            Library.Address a = Library.address(b);
            assertEquals(b, a.book());
            assertTrue(a.exists());
        }
        Library.Address lastRoom = Library.address(last);
        assertEquals(Library.rooms().subtract(BigInteger.ONE), lastRoom.room());
        assertEquals(new Library.Address(lastRoom.room(), 1, 2, 31), lastRoom);
        assertFalse(new Library.Address(lastRoom.room(), 1, 3, 0).exists());
        assertThrows(IllegalArgumentException.class, () -> new Library.Address(Library.rooms(), 0, 0, 0));
    }

    @Test
    void roomsWrapRound() {
        BigInteger last = Library.rooms().subtract(BigInteger.ONE);
        assertEquals(BigInteger.ZERO, Library.roomAt(last, 1));
        assertEquals(last, Library.roomAt(BigInteger.ZERO, -1));
        BigInteger r = Library.randomRoom(new Random(3));
        assertTrue(r.signum() >= 0 && r.compareTo(Library.rooms()) < 0);
        assertEquals(Library.roomLetters(), Library.roomDigits(r).length);
    }

    @Test
    void searchLandsOnABookHoldingTheText() {
        int[] query = Alphabet.encode("มาหาเรา");
        Random rnd = new Random(1986);
        Library.Found a = Library.search(query, false, rnd);
        Library.Found b = Library.search(query, false, rnd);
        assertFalse(a.book().equals(b.book()), "another book with the same text");
        for (Library.Found f : new Library.Found[] {a, b}) {
            int[] text = Library.read(f.book());
            assertArrayEquals(query, Arrays.copyOfRange(text, f.at(), f.at() + query.length));
        }

        Library.Found exact = Library.search(query, true, rnd);
        int[] text = Library.read(exact.book());
        assertEquals(0, exact.at());
        assertArrayEquals(query, Arrays.copyOf(text, query.length));
        for (int i = query.length; i < text.length; i++) {
            assertEquals(0, text[i], "the rest of an exact book is spaces");
        }
    }

    @Test
    void countsAndOdds() {
        assertEquals(2, Library.count(Alphabet.encode("มามา"), Alphabet.encode("มา")));
        assertEquals(1, Library.count(Alphabet.encode("ๆๆๆ"), Alphabet.encode("ๆๆๆ")));
        // A 2-letter word: 1024 / 149,239 rounds down to 0, i.e. more than once per book.
        assertEquals(BigInteger.ZERO, Library.oneBookIn(2));
        assertEquals(BigInteger.valueOf(7), Library.oneBookIn(4));
    }
}
