package io.github.aletheiamask.babelmuseum.core;

import java.math.BigInteger;
import java.util.Random;

/**
 * Room 4: every book of {@link #LETTERS} Thai letters, shelved like the short story, four walls of five shelves of
 * 32 books per hexagon (docs/algorithm.md §4–6). A book's number B is shuffled by P into its text, so neighbouring
 * books look unrelated; search runs P backwards. Nothing is stored: every page is computed when it is opened.
 */
public final class Library {

    public static final int PAGES = 410;
    public static final int LINES = 14;
    /** Measured from the game font (unifont): Thai letters advance 2–4 px, so 26 fit the 114 px line with room to spare. */
    public static final int PER_LINE = 26;
    public static final int PAGE_LETTERS = LINES * PER_LINE;
    public static final int LETTERS = PAGES * PAGE_LETTERS;
    /** Borges' book: 410 pages x 40 lines x 80 characters. */
    public static final int ORIGINAL_LETTERS = 410 * 40 * 80;

    public static final int WALLS = 4;
    public static final int SHELVES = 5;
    public static final int VOLUMES = 32;
    public static final int PER_ROOM = WALLS * SHELVES * VOLUMES;

    private static final BabelSpace SPACE = new BabelSpace(Alphabet.SIZE, LETTERS);
    private static final BigInteger PER_ROOM_BIG = BigInteger.valueOf(PER_ROOM);
    private static final BigInteger ROOMS = ceilDiv(SPACE.size(), PER_ROOM_BIG);
    /** Room numbers are written in the same 32 letters, lowest digit first, like everything else in the museum. */
    private static final BabelSpace ROOM_SPACE = new BabelSpace(Alphabet.SIZE,
            Math.max(1, (ROOMS.subtract(BigInteger.ONE).bitLength() + 4) / 5));

    private Library() {
    }

    /** Built on first use: deriving the round constants takes a moment. */
    private static final class Holder {
        static final Shuffle P = new Shuffle(SPACE, "room4");
    }

    public static BabelSpace space() {
        return SPACE;
    }

    /** 32^149,240 = 2^746,200. */
    public static BigInteger books() {
        return SPACE.size();
    }

    public static BigInteger rooms() {
        return ROOMS;
    }

    /** How many letters it takes to write a room number. */
    public static int roomLetters() {
        return ROOM_SPACE.length();
    }

    /** Books in the very last room; the rest of its shelves are empty because 640 does not divide 2^746,200. */
    public static int lastRoomBooks() {
        int r = SPACE.size().mod(PER_ROOM_BIG).intValue();
        return r == 0 ? PER_ROOM : r;
    }

    /** Where a book stands. Walls, shelves and volumes count from 0. */
    public record Address(BigInteger room, int wall, int shelf, int volume) {

        public Address {
            if (room.signum() < 0 || room.compareTo(ROOMS) >= 0) {
                throw new IllegalArgumentException("no such room");
            }
            if (wall < 0 || wall >= WALLS || shelf < 0 || shelf >= SHELVES || volume < 0 || volume >= VOLUMES) {
                throw new IllegalArgumentException("no such place: " + wall + "/" + shelf + "/" + volume);
            }
        }

        /** B = ((H·4 + wall)·5 + shelf)·32 + volume. */
        public BigInteger book() {
            return room.multiply(PER_ROOM_BIG).add(BigInteger.valueOf((wall * SHELVES + shelf) * VOLUMES + volume));
        }

        /** False for the empty places at the end of the last room. */
        public boolean exists() {
            return book().compareTo(books()) < 0;
        }
    }

    public static Address address(BigInteger book) {
        if (!SPACE.contains(book)) {
            throw new IllegalArgumentException("no such book");
        }
        BigInteger[] qr = book.divideAndRemainder(PER_ROOM_BIG);
        int rest = qr[1].intValue();
        return new Address(qr[0], rest / (SHELVES * VOLUMES), rest / VOLUMES % SHELVES, rest % VOLUMES);
    }

    /** The room {@code steps} rooms along from {@code base}, wrapping round: the library repeats. */
    public static BigInteger roomAt(BigInteger base, long steps) {
        return base.add(BigInteger.valueOf(steps)).mod(ROOMS);
    }

    public static BigInteger randomRoom(Random rnd) {
        return new BigInteger(ROOMS.bitLength() + 64, rnd).mod(ROOMS);
    }

    /** The room number written out in letters, lowest digit first. */
    public static int[] roomDigits(BigInteger room) {
        return ROOM_SPACE.toDigits(room);
    }

    /** The text of a book, one letter digit per position. Takes tens of milliseconds: keep it off the main thread. */
    public static int[] read(BigInteger book) {
        return SPACE.toDigits(Holder.P.forward(book));
    }

    /** The book whose text is exactly {@code text}. */
    public static BigInteger find(int[] text) {
        return Holder.P.inverse(SPACE.toNumber(text));
    }

    /** A search result: the book, and where in it the searched text starts. */
    public record Found(BigInteger book, int at, int length) {
    }

    /**
     * Finds a book holding {@code query}. Exact: the query opens the book and every other letter is a space.
     * Otherwise the query sits at a random place among random letters, so each call lands on a different book that
     * also holds it.
     */
    public static Found search(int[] query, boolean exact, Random rnd) {
        if (query.length == 0 || query.length > LETTERS) {
            throw new IllegalArgumentException("query must be 1-" + LETTERS + " letters");
        }
        int[] text = new int[LETTERS];
        int at = 0;
        if (!exact) {
            for (int i = 0; i < LETTERS; i++) {
                text[i] = rnd.nextInt(Alphabet.SIZE);
            }
            at = rnd.nextInt(LETTERS - query.length + 1);
        }
        System.arraycopy(query, 0, text, at, query.length);
        return new Found(find(text), at, query.length);
    }

    /** How many times {@code word} appears in {@code text}, overlaps included. */
    public static int count(int[] text, int[] word) {
        int n = 0;
        outer:
        for (int i = 0; i + word.length <= text.length; i++) {
            for (int j = 0; j < word.length; j++) {
                if (text[i + j] != word[j]) {
                    continue outer;
                }
            }
            n++;
        }
        return n;
    }

    /** A specific run of {@code letters} letters turns up in about one book in this many: 32^k / (L − k + 1). */
    public static BigInteger oneBookIn(int letters) {
        return BigInteger.valueOf(Alphabet.SIZE).pow(letters).divide(BigInteger.valueOf(LETTERS - letters + 1L));
    }

    private static BigInteger ceilDiv(BigInteger a, BigInteger b) {
        BigInteger[] qr = a.divideAndRemainder(b);
        return qr[1].signum() == 0 ? qr[0] : qr[0].add(BigInteger.ONE);
    }
}
