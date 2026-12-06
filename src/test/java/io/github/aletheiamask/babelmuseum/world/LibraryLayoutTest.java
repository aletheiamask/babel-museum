package io.github.aletheiamask.babelmuseum.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.aletheiamask.babelmuseum.world.LibraryLayout.Cell;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LibraryLayoutTest {

    @Test
    void roomsRepeatEveryPitch() {
        assertEquals(0, LibraryLayout.roomOf(0));
        assertEquals(0, LibraryLayout.roomOf(11));
        assertEquals(1, LibraryLayout.roomOf(12));
        assertEquals(0, LibraryLayout.roomOf(-12));
        assertEquals(-1, LibraryLayout.roomOf(-13));
        for (int x = -60; x < 60; x++) {
            for (int z = -14; z <= 14; z++) {
                assertEquals(LibraryLayout.cellAt(x, z), LibraryLayout.cellAt(x + LibraryLayout.PITCH * 7, z));
            }
        }
    }

    @Test
    void fourShelfWallsOfEqualSize() {
        int[] blocks = new int[4];
        for (int x = -12; x < 12; x++) {
            for (int z = -12; z <= 12; z++) {
                int w = LibraryLayout.wallAt(x, z);
                if (w >= 0) {
                    blocks[w]++;
                }
            }
        }
        for (int w = 0; w < 4; w++) {
            assertEquals(blocks[0], blocks[w], "wall " + w);
        }
        assertTrue(blocks[0] >= 7, "a wall should be wide enough to read as one: " + blocks[0]);
    }

    /** Flood fill the walkable floor and hallways from room 0: it must reach room 3 and never leave the band. */
    @Test
    void roomsJoinOnlyThroughTheHallways() {
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> todo = new ArrayDeque<>();
        todo.add(new int[] {0, 0});
        int limit = LibraryLayout.PITCH * 3;
        boolean reachedRoom3 = false;
        while (!todo.isEmpty()) {
            int[] at = todo.poll();
            int x = at[0];
            int z = at[1];
            if (Math.abs(x) > limit || !seen.add(((long) x << 32) ^ (z & 0xffffffffL))) {
                continue;
            }
            Cell c = LibraryLayout.cellAt(x, z);
            if (c != Cell.FLOOR && c != Cell.HALL && c != Cell.DOOR_SIDE) {
                continue;
            }
            assertTrue(Math.abs(z) < LibraryLayout.BAND, "walkable at the edge of the band: " + x + "," + z);
            reachedRoom3 |= LibraryLayout.roomOf(x) == 3 && c == Cell.FLOOR;
            todo.add(new int[] {x + 1, z});
            todo.add(new int[] {x - 1, z});
            todo.add(new int[] {x, z + 1});
            todo.add(new int[] {x, z - 1});
        }
        assertTrue(reachedRoom3);
    }

    /** A shelf block touches the floor straight north or south of it, so it can face the reader. */
    @Test
    void everyShelfFacesTheFloor() {
        for (int x = -12; x < 12; x++) {
            for (int z = -12; z <= 12; z++) {
                if (LibraryLayout.wallAt(x, z) < 0) {
                    continue;
                }
                boolean south = LibraryLayout.interior(x, z + 1);
                boolean north = LibraryLayout.interior(x, z - 1);
                assertTrue(south || north, "shelf at " + x + "," + z + " faces no floor");
                assertEquals(z < 0, LibraryLayout.facesSouth(x, z));
            }
        }
    }

    @Test
    void shelvesByHeight() {
        assertEquals(-1, LibraryLayout.shelfAt(LibraryLayout.FLOOR));
        assertEquals(0, LibraryLayout.shelfAt(LibraryLayout.SHELF_Y));
        assertEquals(4, LibraryLayout.shelfAt(LibraryLayout.SHELF_Y + 4));
        assertEquals(-1, LibraryLayout.shelfAt(LibraryLayout.SHELF_Y + 5));
    }
}
