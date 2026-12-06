package io.github.aletheiamask.babelmuseum.world;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LayoutTest {

    @Test
    void room1WallRoundTripAndNoOverlap() {
        Set<String> used = new HashSet<>();
        for (int p = 0; p < 16; p++) {
            for (int c = 0; c < 4; c++) {
                int[] xyz = Layout.room1WallCell(p, c);
                assertArrayEquals(new int[] {p, c}, Layout.room1WallAt(xyz[0], xyz[1], xyz[2]));
                used.add(xyz[0] + "," + xyz[1] + "," + xyz[2]);
                assertEquals(Layout.Region.ROOM1, Layout.regionAt(xyz[0], xyz[2]));
            }
        }
        assertEquals(64, used.size());
    }

    @Test
    void room1WallMatchesTheFloorBoard() {
        // Facing north at the board: left is west (smaller x) on both, and the top row is higher on the wall.
        for (int p : new int[] {0, 8, 15}) {
            assertEquals(Layout.room1WallCell(p, 0)[0] + 1, Layout.room1WallCell(p, 1)[0]);
            assertEquals(Layout.room1WallCell(p, 0)[1] - 1, Layout.room1WallCell(p, 2)[1]);
            assertEquals(Layout.R1_MIN_Z, Layout.room1WallCell(p, 0)[2]);
        }
        assertTrue(Layout.room1WallCell(15, 3)[1] > Layout.FLOOR + 1);
        assertTrue(Layout.room1WallCell(0, 0)[1] < Layout.R1_WALL_HEIGHT);
    }

    @Test
    void hallRoundTripCoversAll512() {
        Set<String> used = new HashSet<>();
        for (int p = 0; p < 512; p++) {
            for (int c = 0; c < 9; c++) {
                int[] xz = Layout.hallCell(p, c);
                assertArrayEquals(new int[] {p, c}, Layout.hallAt(xz[0], xz[1]));
                assertEquals(Layout.Region.ROOM2, Layout.regionAt(xz[0], xz[1]));
                used.add(xz[0] + "," + xz[1]);
                int z = xz[1];
                assertTrue(z > Layout.HALL_WALL_N && z < Layout.HALL_WALL_S);
            }
        }
        assertEquals(512 * 9, used.size());
        assertNull(Layout.hallAt(Layout.HALL_X0 + 3, Layout.HALL_Z0));
    }

    @Test
    void corridorRoundTripAndEnds() {
        assertArrayEquals(new int[] {0, 0}, Layout.corridorAt(Layout.COR_X0, Layout.COR_Z0));
        int last = Layout.COR_COUNT - 1;
        int x = Layout.COR_X0 + Layout.COR_PITCH * last + 3;
        assertArrayEquals(new int[] {last, 15}, Layout.corridorAt(x, Layout.COR_Z0 + 3));
        assertNull(Layout.corridorAt(x + 1, Layout.COR_Z0));
        assertEquals(-1, Layout.corridorProgress(Layout.COR_X0 - 1));
        assertEquals(last, Layout.corridorProgress(Layout.COR_MAX_X));
        assertTrue(x < Layout.COR_MAX_X && Layout.COR_MAX_X < 29_999_984);
    }

    @Test
    void boards() {
        assertEquals(0, Layout.room1BoardCell(Layout.R1_BOARD_X, Layout.R1_BOARD_Z));
        assertEquals(3, Layout.room1BoardCell(Layout.R1_BOARD_X + 1, Layout.R1_BOARD_Z + 1));
        assertEquals(-1, Layout.room1BoardCell(Layout.R1_BOARD_X + 2, Layout.R1_BOARD_Z));
        assertEquals(8, Layout.room2BoardCell(Layout.R2_BOARD_X + 2, Layout.R2_BOARD_Z + 2));
        assertEquals(4, Layout.room2TargetCell(Layout.R2_TARGET_X + 1, Layout.R2_TARGET_Z + 1));
        // Board and target sample sit on the walkway, never on a hall pattern.
        for (int c = 0; c < 9; c++) {
            assertNull(Layout.hallAt(Layout.R2_BOARD_X + c % 3, Layout.R2_BOARD_Z + c / 3));
            assertNull(Layout.hallAt(Layout.R2_TARGET_X + c % 3, Layout.R2_TARGET_Z + c / 3));
        }
    }

    @Test
    void room3CanvasAndWallAgree() {
        Set<String> used = new HashSet<>();
        for (int cell = 0; cell < 256; cell++) {
            int x = Layout.R3_CANVAS_X0 + cell % 16;
            int z = Layout.R3_CANVAS_Z0 + cell / 16;
            assertEquals(cell, Layout.room3CanvasCell(x, z));
            assertEquals(Layout.Region.ROOM3, Layout.regionAt(x, z));
            int[] m = Layout.room3WallCell(Layout.R3_MIRROR_X0, cell);
            // Facing north: canvas west = wall left, canvas north row = wall top row.
            assertEquals(x, m[0]);
            assertEquals(Layout.R3_PIC_TOP_Y - (z - Layout.R3_CANVAS_Z0), m[1]);
            for (int x0 : new int[] {Layout.R3_MACHINE_X0, Layout.R3_MIRROR_X0, Layout.R3_NEIGHBOUR_X0}) {
                int[] w = Layout.room3WallCell(x0, cell);
                assertTrue(w[1] > Layout.FLOOR + 3 && w[1] < Layout.R3_WALL_HEIGHT);
                assertTrue(used.add(w[0] + "," + w[1]));
            }
        }
        assertEquals(-1, Layout.room3CanvasCell(Layout.R3_CANVAS_X0 + 16, Layout.R3_CANVAS_Z0));
        for (int k = 0; k < 16; k++) {
            assertEquals(k, Layout.room3PaletteColour(Layout.R3_CANVAS_X0 + k, Layout.R3_PALETTE_Z));
            assertEquals(-1, Layout.room3CanvasCell(Layout.R3_CANVAS_X0 + k, Layout.R3_PALETTE_Z));
        }
    }

    @Test
    void room3StaysClearOfTheHallTheCorridorAndItsOwnDoor() {
        // Pictures (with frames) end before the door; the room's north wall sits south of the hall's south wall.
        assertTrue(Layout.R3_NEIGHBOUR_X0 + 16 < Layout.R3_DOOR_X0);
        assertTrue(Layout.R3_MIN_Z > Layout.HALL_WALL_S + 1);
        assertTrue(Layout.R3_MIN_Z > Layout.COR_HALF);
        assertTrue(Layout.R3_DOOR_X1 < Layout.HALL_WALL_E && Layout.R3_DOOR_X0 > Layout.HALL_X0 + 4 * 31 + 2);
        assertEquals(Layout.Region.PASSAGE, Layout.regionAt(Layout.R3_DOOR_X0, Layout.HALL_WALL_S + 3));
        assertEquals(Layout.Region.ROOM2, Layout.regionAt(Layout.R3_DOOR_X0, Layout.HALL_WALL_S));
        assertEquals(Layout.Region.ROOM3, Layout.regionAt(Layout.R3_PEDESTAL_X, Layout.R3_PEDESTAL_Z));
        assertEquals(Layout.Region.CORRIDOR, Layout.regionAt(Layout.R3_DOOR_X0 + 10, 0));
    }
}
