package io.github.aletheiamask.babelmuseum.room;

import io.github.aletheiamask.babelmuseum.ui.GuessGame;
import io.github.aletheiamask.babelmuseum.world.Layout;

/**
 * What one player is doing in the museum. Boards are per player and drawn with fake blocks, so a class of thirty
 * can share a room without overwriting each other. Nothing here is saved; only the notebook persists.
 */
public final class Visitor {

    public Layout.Region region;
    public GuessGame guess;
    /**
     * Server tick of the last board click, to ignore the repeats a held mouse button sends. Starts far enough back
     * that the first click counts; not Integer.MIN_VALUE, since {@code now - MIN_VALUE} overflows to a negative.
     */
    public int lastClickTick = -1_000_000;

    public int room1Board;
    public int room1Highlighted = -1;
    public boolean room1Matched;

    public int room2Board;
    public Race race;

    /** Room 3: the floor canvas, one colour 0-15 per cell, and the brush picked from the palette. */
    public final byte[] room3Canvas = new byte[256];
    public int room3Brush = 15;
    public int room3Pedestal;
    /** The neighbour picture is the canvas with one cell's colour moved on by a shift of 1-15; -1 = none yet. */
    public int room3NeighbourCell = -1;
    public int room3NeighbourShift;
    public boolean room3RedrawPending;
    public Room3.ColourQuiz colourQuiz;

    /** Room 4 foyer: the demo shelf of 16 patterns, in counting order or shuffled by P. */
    public boolean room4Shuffled;
    /** Room 5: which door the player came in by last, 1 "write it" or 2 "search", to say they meet. */
    public int room5Door;

    /** The library: room q of the row holds room number (base + q) mod rooms; null until loaded. */
    public java.math.BigInteger libraryBase;
    public int libraryRoom = Integer.MIN_VALUE;
    public org.bukkit.entity.TextDisplay libraryLabel;
    /** The last book opened, kept so turning to the next 41 pages does not recompute it. */
    public java.math.BigInteger openBook;
    public int[] openText;
    /** The last search result, highlighted in its book and marked on its shelf. */
    public io.github.aletheiamask.babelmuseum.core.Library.Found found;
    public String foundQuery;
    /** True while a book is being computed, so a burst of clicks does not queue many. */
    public boolean libraryBusy;

    public static final class Race {
        public enum Stage { WALK, BUILD, DONE }

        public final int target;
        public Stage stage = Stage.WALK;
        public long started = System.nanoTime();
        public double walkSeconds;

        public Race(int target) {
            this.target = target;
        }
    }
}
