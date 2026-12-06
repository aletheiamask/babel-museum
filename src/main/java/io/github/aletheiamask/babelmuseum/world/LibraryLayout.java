package io.github.aletheiamask.babelmuseum.world;

/**
 * The library world: hexagonal rooms in a row along x, joined by short hallways through their east and west sides,
 * as in the short story where two free sides of each hexagon open onto a passage. The other four sides are shelf
 * walls of five shelves each. The rooms are carved out of a solid band, so no wall has a diagonal crack.
 *
 * <p>Room q has its centre at x = q·PITCH, z = 0. Pure arithmetic, no Bukkit, so it is unit tested.
 */
public final class LibraryLayout {

    public static final String WORLD = "babel_library";
    public static final int FLOOR = 64;
    /** Shelf s (0 = bottom) is the row of bookshelf blocks at y = SHELF_Y + s. */
    public static final int SHELF_Y = FLOOR + 1;
    public static final int SHELVES = 5;
    public static final int CEILING = FLOOR + 9;
    public static final int HALL_TOP = FLOOR + 3;
    public static final int PITCH = 24;
    /** Distance from the centre to a corner of the hexagon (pointy ends north and south). */
    public static final double RADIUS = 10;
    /** Half width of the floor, from the centre to just inside a door side. */
    public static final int HALF_WIDTH = 7;
    /** The band the generator fills with solid blocks before carving the rooms out. */
    public static final int BAND = 12;
    public static final int DOOR_HALF = 1;

    private static final double SQRT3 = Math.sqrt(3);

    private LibraryLayout() {
    }

    public enum Cell { FLOOR, HALL, DOOR_SIDE, SHELF, SOLID, OUTSIDE }

    /** Which room a block column belongs to. */
    public static int roomOf(int x) {
        return Math.floorDiv(x + PITCH / 2, PITCH);
    }

    public static int centreX(int room) {
        return room * PITCH;
    }

    /** Inside a pointy-top hexagon of the given corner radius, measured from block centres. */
    static boolean inside(int dx, int dz, double radius, int halfWidth) {
        int ax = Math.abs(dx);
        return ax <= halfWidth && Math.abs(dz) + ax / SQRT3 <= radius;
    }

    /** Walkable floor of a room. */
    public static boolean interior(int dx, int dz) {
        return inside(dx, dz, RADIUS - 1, HALF_WIDTH);
    }

    public static Cell cellAt(int x, int z) {
        if (Math.abs(z) > BAND) {
            return Cell.OUTSIDE;
        }
        int dx = x - centreX(roomOf(x));
        if (interior(dx, z)) {
            return Cell.FLOOR;
        }
        if (Math.abs(z) <= DOOR_HALF) {
            return Math.abs(dx) == HALF_WIDTH + 1 ? Cell.DOOR_SIDE : Cell.HALL;
        }
        return touchesFloor(dx, z) ? Cell.SHELF : Cell.SOLID;
    }

    private static boolean touchesFloor(int dx, int dz) {
        return interior(dx + 1, dz) || interior(dx - 1, dz) || interior(dx, dz + 1) || interior(dx, dz - 1);
    }

    /**
     * Shelf wall of a wall block, or -1 for the two door sides and the two corner pillars: 0 north-east, 1 south-east, 2 south-west, 3 north-west,
     * clockwise as seen from above.
     */
    public static int wallAt(int x, int z) {
        if (cellAt(x, z) != Cell.SHELF) {
            return -1;
        }
        int dx = x - centreX(roomOf(x));
        // The north and south corners (dx = 0) belong to two walls at once: they stay plain pillars.
        if (dx == 0 || Math.abs(dx) > HALF_WIDTH) {
            return -1;
        }
        boolean east = dx > 0;
        if (z < 0) {
            return east ? 0 : 3;
        }
        return east ? 1 : 2;
    }

    /** Shelf at a block height, or -1. */
    public static int shelfAt(int y) {
        int s = y - SHELF_Y;
        return s >= 0 && s < SHELVES ? s : -1;
    }

    /** True where a shelf block faces south into the room (its floor neighbour is south of it). */
    public static boolean facesSouth(int x, int z) {
        int dx = x - centreX(roomOf(x));
        return interior(dx, z + 1);
    }
}
