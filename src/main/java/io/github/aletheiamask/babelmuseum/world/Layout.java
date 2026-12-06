package io.github.aletheiamask.babelmuseum.world;

/**
 * Where everything sits in the museum world. Pure arithmetic, no Bukkit, so it is unit tested.
 *
 * <p>Grids read like a page: cell 0 is top-left, then left to right, then the next row. Cell k is bit k of the
 * pattern number (bit set = black wool). On the floor "top" is north (smaller z) and "left" is west (smaller x); on
 * room 1's north wall, read facing north, top is up and left is west, so the floor board and the wall agree for a
 * player standing at the board looking at the wall. Walking east: lobby, room 1, room 2's hall, the 4x4 corridor.
 * Room 3 lies south of the hall, through a door in the hall's south wall near the corridor; room 3 follows the same
 * rule, with its floor canvas read facing north and copied upright onto the north wall.
 */
public final class Layout {

    public static final String WORLD = "babel_museum";
    public static final int FLOOR = 64;

    // Lobby
    public static final int LOBBY_HALF = 12;
    public static final int PASSAGE_HALF = 2;
    public static final int DOOR_HALF = 1;

    // Room 1: 2x2 patterns, all 16 on the north wall in two rows of eight
    public static final int R1_MIN_X = 16;
    public static final int R1_MAX_X = 46;
    public static final int R1_MIN_Z = -12;
    public static final int R1_MAX_Z = 12;
    public static final int R1_WALL_HEIGHT = 72;
    public static final int R1_BOARD_X = 30;
    public static final int R1_BOARD_Z = -1;
    public static final int R1_WALL_X0 = 19;
    public static final int R1_PER_ROW = 8;
    /** Top block of the first wall row; the second row starts three blocks lower. */
    public static final int R1_WALL_TOP_Y = 71;

    // Room 2: hall floor of all 512 3x3 patterns, 32 columns x 16 rows, one gap block between patterns
    public static final int HALL_WALL_W = 55;
    public static final int HALL_WALL_E = 191;
    public static final int HALL_WALL_N = -35;
    public static final int HALL_WALL_S = 34;
    public static final int HALL_X0 = 60;
    public static final int HALL_Z0 = -32;
    public static final int HALL_COLS = 32;
    public static final int HALL_PITCH = 4;
    public static final int HALL_COUNT = 1 << 9;
    public static final int R2_BOARD_X = 56;
    public static final int R2_BOARD_Z = -8;
    /** Race target sample on the floor beside the race guide, laid out like every hall pattern. */
    public static final int R2_TARGET_X = 56;
    public static final int R2_TARGET_Z = 5;

    // The 4x4 corridor: every one of the 65,536 patterns, in counting order, along +x
    public static final int COR_MIN_X = HALL_WALL_E + 1;
    public static final int COR_X0 = 196;
    public static final int COR_PITCH = 5;
    public static final int COR_COUNT = 1 << 16;
    public static final int COR_Z0 = -2;
    public static final int COR_HALF = 4;
    public static final int COR_RAIL_Z = 3;
    public static final int COR_MAX_X = COR_X0 + COR_PITCH * COR_COUNT + 1;
    /** The lodestone a player right-clicks to ride the corridor. */
    public static final int COR_STATION_X = 194;
    public static final int COR_STATION_Z = 2;

    // Room 3, the picture gallery: 16x16 pictures in the 16 wool colours
    public static final int R3_DOOR_X0 = 188;
    public static final int R3_DOOR_X1 = 190;
    public static final int R3_MIN_X = 130;
    public static final int R3_MAX_X = 200;
    public static final int R3_MIN_Z = 45;
    public static final int R3_MAX_Z = 90;
    public static final int R3_WALL_HEIGHT = 87;
    /** Top row of the three 16x16 pictures on the north wall. */
    public static final int R3_PIC_TOP_Y = 84;
    /** West edge of each picture on the north wall: the every-picture machine, yours, and your neighbour. */
    public static final int R3_MACHINE_X0 = 134;
    public static final int R3_MIRROR_X0 = 152;
    public static final int R3_NEIGHBOUR_X0 = 170;
    /** The floor canvas sits right under the mirror, so painting and reading line up. */
    public static final int R3_CANVAS_X0 = R3_MIRROR_X0;
    public static final int R3_CANVAS_Z0 = 60;
    /** The 16 wool colours on the floor, colour k at x0 + k; the brush mark is one block south. */
    public static final int R3_PALETTE_Z = 79;
    /** One wool block with 16 colours at the entrance: as many patterns as room 1's whole board. */
    public static final int R3_PEDESTAL_X = 185;
    public static final int R3_PEDESTAL_Z = 50;

    // Room 4's foyer, south of room 3 through a door in room 3's south wall. The library itself is its own world.
    public static final int R4_DOOR_X0 = 168;
    public static final int R4_DOOR_X1 = 170;
    public static final int R4_MIN_X = 150;
    public static final int R4_MAX_X = 190;
    public static final int R4_MIN_Z = 95;
    public static final int R4_MAX_Z = 124;
    public static final int R4_WALL_HEIGHT = 71;
    /** The "sorted / shuffled" demo: room 1's 16 patterns on the floor, two rows of eight, 2x2 each. */
    public static final int R4_DEMO_X0 = 157;
    public static final int R4_DEMO_Z0 = 100;
    public static final int R4_DEMO_PER_ROW = 8;
    public static final int R4_LEVER_X = 168;
    public static final int R4_LEVER_Z = 107;
    /** The lodestone that takes a player into the library world. */
    public static final int R4_GATE_X = 169;
    public static final int R4_GATE_Z = 118;

    // Room 5, the epilogue. Two doors in the foyer's south wall, "write it" and "search Babel", open into it.
    public static final int R5_WRITE_X0 = 156;
    public static final int R5_SEARCH_X0 = 180;
    public static final int R5_DOOR_WIDTH = 3;
    public static final int R5_MIN_X = 150;
    public static final int R5_MAX_X = 190;
    public static final int R5_MIN_Z = 128;
    public static final int R5_MAX_Z = 150;

    private Layout() {
    }

    public enum Region { LOBBY, ROOM1, ROOM2, CORRIDOR, ROOM3, ROOM4, ROOM5, PASSAGE }

    public static Region regionAt(int x, int z) {
        if (z > HALL_WALL_S) {
            if (x >= R3_MIN_X && x <= R3_MAX_X && z >= R3_MIN_Z && z <= R3_MAX_Z) {
                return Region.ROOM3;
            }
            if (x >= R4_MIN_X && x <= R4_MAX_X && z >= R4_MIN_Z && z <= R4_MAX_Z) {
                return Region.ROOM4;
            }
            if (x >= R5_MIN_X && x <= R5_MAX_X && z >= R5_MIN_Z && z <= R5_MAX_Z) {
                return Region.ROOM5;
            }
            return Region.PASSAGE;
        }
        if (x <= LOBBY_HALF) {
            return Region.LOBBY;
        }
        if (x >= R1_MIN_X && x <= R1_MAX_X) {
            return Region.ROOM1;
        }
        if (x >= HALL_WALL_W && x <= HALL_WALL_E) {
            return Region.ROOM2;
        }
        if (x >= COR_MIN_X) {
            return Region.CORRIDOR;
        }
        return Region.PASSAGE;
    }

    /** Room 1 board cell at a floor block, or -1. */
    public static int room1BoardCell(int x, int z) {
        return gridCell(x - R1_BOARD_X, z - R1_BOARD_Z, 2);
    }

    /** Room 2 board cell at a floor block, or -1. */
    public static int room2BoardCell(int x, int z) {
        return gridCell(x - R2_BOARD_X, z - R2_BOARD_Z, 3);
    }

    /** Room 2 race target sample cell at a floor block, or -1. */
    public static int room2TargetCell(int x, int z) {
        return gridCell(x - R2_TARGET_X, z - R2_TARGET_Z, 3);
    }

    private static int gridCell(int dx, int dz, int width) {
        if (dx < 0 || dz < 0 || dx >= width || dz >= width) {
            return -1;
        }
        return dz * width + dx;
    }

    /** Top block of the wall row holding a room 1 pattern. */
    public static int room1PatternTopY(int pattern) {
        return R1_WALL_TOP_Y - 3 * (pattern / R1_PER_ROW);
    }

    /** Room 1 wall cell as {x, y, z}: patterns three blocks apart along the north wall. */
    public static int[] room1WallCell(int pattern, int cell) {
        int x = R1_WALL_X0 + 3 * (pattern % R1_PER_ROW) + cell % 2;
        int y = room1PatternTopY(pattern) - cell / 2;
        return new int[] {x, y, R1_MIN_Z};
    }

    /** Room 1 wall pattern and cell at a wall block, as {pattern, cell}, or null. */
    public static int[] room1WallAt(int x, int y, int z) {
        if (z != R1_MIN_Z) {
            return null;
        }
        int d = x - R1_WALL_X0;
        if (d < 0 || d >= 3 * R1_PER_ROW || d % 3 == 2) {
            return null;
        }
        int fromTop = R1_WALL_TOP_Y - y;
        if (fromTop < 0 || fromTop > 4 || fromTop == 2) {
            return null;
        }
        int wallRow = fromTop / 3;
        int cellRow = fromTop % 3;
        return new int[] {wallRow * R1_PER_ROW + d / 3, cellRow * 2 + d % 3};
    }

    /** Room 2 hall cell as {x, z}. */
    public static int[] hallCell(int pattern, int cell) {
        int col = pattern % HALL_COLS;
        int row = pattern / HALL_COLS;
        return new int[] {HALL_X0 + HALL_PITCH * col + cell % 3, HALL_Z0 + HALL_PITCH * row + cell / 3};
    }

    /** Which hall pattern a floor block belongs to, as {pattern, cell}, or null for the gaps and walkways. */
    public static int[] hallAt(int x, int z) {
        int dx = x - HALL_X0;
        int dz = z - HALL_Z0;
        if (dx < 0 || dz < 0 || dx % HALL_PITCH == 3 || dz % HALL_PITCH == 3) {
            return null;
        }
        int col = dx / HALL_PITCH;
        int row = dz / HALL_PITCH;
        if (col >= HALL_COLS || row >= HALL_COUNT / HALL_COLS) {
            return null;
        }
        return new int[] {row * HALL_COLS + col, (dz % HALL_PITCH) * 3 + dx % HALL_PITCH};
    }

    /** Corridor pattern and cell at a floor block, as {pattern, cell}, or null. */
    public static int[] corridorAt(int x, int z) {
        int dx = x - COR_X0;
        int dz = z - COR_Z0;
        if (dx < 0 || dz < 0 || dz >= 4 || dx % COR_PITCH == 4) {
            return null;
        }
        int p = dx / COR_PITCH;
        if (p >= COR_COUNT) {
            return null;
        }
        return new int[] {p, dz * 4 + dx % COR_PITCH};
    }

    /** Pattern a player in the corridor has reached (a gap counts as the pattern before it), or -1 before the first. */
    public static int corridorProgress(int x) {
        if (x < COR_X0) {
            return -1;
        }
        return Math.min(COR_COUNT - 1, (x - COR_X0) / COR_PITCH);
    }

    /** A room 3 north-wall picture cell as {x, y, z}, for a picture whose west edge is x0. */
    public static int[] room3WallCell(int x0, int cell) {
        return new int[] {x0 + cell % 16, R3_PIC_TOP_Y - cell / 16, R3_MIN_Z};
    }

    /** Room 3 canvas cell at a floor block, or -1. */
    public static int room3CanvasCell(int x, int z) {
        return gridCell(x - R3_CANVAS_X0, z - R3_CANVAS_Z0, 16);
    }

    /** Palette colour at a floor block, or -1. */
    public static int room3PaletteColour(int x, int z) {
        int k = x - R3_CANVAS_X0;
        return z == R3_PALETTE_Z && k >= 0 && k < 16 ? k : -1;
    }

    /** Room 4 demo slot and cell at a floor block, as {slot, cell}, or null. Slots are three blocks apart. */
    public static int[] room4DemoAt(int x, int z) {
        int dx = x - R4_DEMO_X0;
        int dz = z - R4_DEMO_Z0;
        if (dx < 0 || dz < 0 || dx % 3 == 2 || dz % 3 == 2) {
            return null;
        }
        int col = dx / 3;
        int row = dz / 3;
        if (col >= R4_DEMO_PER_ROW || row >= 2) {
            return null;
        }
        return new int[] {row * R4_DEMO_PER_ROW + col, (dz % 3) * 2 + dx % 3};
    }

    /** Room 4 demo cell as {x, z}. */
    public static int[] room4DemoCell(int slot, int cell) {
        return new int[] {R4_DEMO_X0 + 3 * (slot % R4_DEMO_PER_ROW) + cell % 2,
            R4_DEMO_Z0 + 3 * (slot / R4_DEMO_PER_ROW) + cell / 2};
    }

    /** Which of room 5's doors an x lies in: 1 "write it", 2 "search Babel", 0 neither. */
    public static int room5Door(int x) {
        if (x >= R5_WRITE_X0 && x < R5_WRITE_X0 + R5_DOOR_WIDTH) {
            return 1;
        }
        return x >= R5_SEARCH_X0 && x < R5_SEARCH_X0 + R5_DOOR_WIDTH ? 2 : 0;
    }

    public static boolean bit(int pattern, int cell) {
        return (pattern >>> cell & 1) != 0;
    }
}
