package io.github.aletheiamask.babelmuseum.world;

import static io.github.aletheiamask.babelmuseum.world.Layout.FLOOR;

import java.util.List;
import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.data.BlockData;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

/**
 * Builds the whole museum from {@link Layout} as chunks load: nothing is placed by hand, so deleting the world and
 * restarting rebuilds it exactly. Everything outside the museum is void.
 */
public final class MuseumGenerator extends ChunkGenerator {

    private final BlockData rail = Bukkit.createBlockData("minecraft:rail[shape=east_west]");
    private final BlockData poweredRail = Bukkit.createBlockData("minecraft:powered_rail[shape=east_west,powered=true]");
    private final BlockData lever = Bukkit.createBlockData("minecraft:lever[face=floor,facing=north,powered=false]");

    @Override
    public void generateNoise(WorldInfo info, Random random, int chunkX, int chunkZ, ChunkData data) {
        int bx = chunkX << 4;
        int bz = chunkZ << 4;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                column(bx + lx, bz + lz, lx, lz, data);
            }
        }
    }

    private void column(int x, int z, int lx, int lz, ChunkData d) {
        int az = Math.abs(z);
        if (Math.abs(x) <= Layout.LOBBY_HALF && az <= Layout.LOBBY_HALF) {
            lobby(x, z, lx, lz, d);
        } else if (x > Layout.LOBBY_HALF && x < Layout.R1_MIN_X && az <= Layout.PASSAGE_HALF) {
            passage(z, lx, lz, d);
        } else if (x >= Layout.R1_MIN_X && x <= Layout.R1_MAX_X && z >= Layout.R1_MIN_Z && z <= Layout.R1_MAX_Z) {
            room1(x, z, lx, lz, d);
        } else if (x > Layout.R1_MAX_X && x < Layout.HALL_WALL_W && az <= Layout.PASSAGE_HALF) {
            passage(z, lx, lz, d);
        } else if (x >= Layout.HALL_WALL_W && x <= Layout.HALL_WALL_E
                && z >= Layout.HALL_WALL_N && z <= Layout.HALL_WALL_S) {
            hall(x, z, lx, lz, d);
        } else if (x >= Layout.COR_MIN_X && x <= Layout.COR_MAX_X + 1 && az <= Layout.COR_HALF) {
            corridor(x, z, lx, lz, d);
        } else if (z > Layout.HALL_WALL_S && z < Layout.R3_MIN_Z) {
            doorway(x, Layout.R3_DOOR_X0, Layout.R3_DOOR_X1, lx, lz, d);
        } else if (x >= Layout.R3_MIN_X && x <= Layout.R3_MAX_X && z >= Layout.R3_MIN_Z && z <= Layout.R3_MAX_Z) {
            room3(x, z, lx, lz, d);
        } else if (z > Layout.R3_MAX_Z && z < Layout.R4_MIN_Z) {
            doorway(x, Layout.R4_DOOR_X0, Layout.R4_DOOR_X1, lx, lz, d);
        } else if (x >= Layout.R4_MIN_X && x <= Layout.R4_MAX_X && z >= Layout.R4_MIN_Z && z <= Layout.R4_MAX_Z) {
            room4(x, z, lx, lz, d);
        } else if (z > Layout.R4_MAX_Z && z < Layout.R5_MIN_Z) {
            int w = Layout.R5_DOOR_WIDTH;
            doorway(x, Layout.R5_WRITE_X0, Layout.R5_WRITE_X0 + w - 1, lx, lz, d);
            doorway(x, Layout.R5_SEARCH_X0, Layout.R5_SEARCH_X0 + w - 1, lx, lz, d);
        } else if (x >= Layout.R5_MIN_X && x <= Layout.R5_MAX_X && z >= Layout.R5_MIN_Z && z <= Layout.R5_MAX_Z) {
            room5(x, z, lx, lz, d);
        }
    }

    /** A short north-south passage between two rooms, x0..x1 wide, with a wall on each side. */
    private static void doorway(int x, int x0, int x1, int lx, int lz, ChunkData d) {
        if (x < x0 - 1 || x > x1 + 1) {
            return;
        }
        d.setBlock(lx, FLOOR, lz, Material.POLISHED_ANDESITE);
        if (x < x0 || x > x1) {
            wall(lx, lz, d, 65, 67, Material.STONE_BRICKS);
        }
    }

    private void room4(int x, int z, int lx, int lz, ChunkData d) {
        Material floor = Material.DARK_OAK_PLANKS;
        int[] demo = Layout.room4DemoAt(x, z);
        if (demo != null) {
            floor = wool(Layout.bit(demo[0], demo[1]));
        } else if (x >= Layout.R4_DEMO_X0 - 1 && x <= Layout.R4_DEMO_X0 + 3 * Layout.R4_DEMO_PER_ROW - 1
                && z >= Layout.R4_DEMO_Z0 - 1 && z <= Layout.R4_DEMO_Z0 + 5) {
            floor = Material.POLISHED_BLACKSTONE;
        } else if (Math.abs(x - Layout.R4_GATE_X) <= 1 && Math.abs(z - Layout.R4_GATE_Z) <= 1) {
            floor = Material.CHISELED_STONE_BRICKS;
        }
        d.setBlock(lx, FLOOR, lz, floor);
        if (x == Layout.R4_LEVER_X && z == Layout.R4_LEVER_Z) {
            d.setBlock(lx, FLOOR + 1, lz, lever);
        }
        if (x == Layout.R4_GATE_X && z == Layout.R4_GATE_Z) {
            d.setBlock(lx, FLOOR + 1, lz, Material.LODESTONE);
        }

        boolean north = z == Layout.R4_MIN_Z;
        boolean south = z == Layout.R4_MAX_Z;
        if (!north && !south && x != Layout.R4_MIN_X && x != Layout.R4_MAX_X) {
            return;
        }
        boolean door = north && x >= Layout.R4_DOOR_X0 && x <= Layout.R4_DOOR_X1 || south && Layout.room5Door(x) != 0;
        wall(lx, lz, d, door ? 68 : 65, Layout.R4_WALL_HEIGHT, Material.BOOKSHELF);
        d.setBlock(lx, Layout.R4_WALL_HEIGHT + 1, lz, Material.DARK_OAK_SLAB);
    }

    private static void room5(int x, int z, int lx, int lz, ChunkData d) {
        d.setBlock(lx, FLOOR, lz, Material.SMOOTH_QUARTZ);
        boolean north = z == Layout.R5_MIN_Z;
        if (!north && z != Layout.R5_MAX_Z && x != Layout.R5_MIN_X && x != Layout.R5_MAX_X) {
            return;
        }
        boolean door = north && Layout.room5Door(x) != 0;
        wall(lx, lz, d, door ? 68 : 65, 70, Material.QUARTZ_BRICKS);
    }

    private void lobby(int x, int z, int lx, int lz, ChunkData d) {
        boolean centre = Math.abs(x) <= 1 && Math.abs(z) <= 1;
        d.setBlock(lx, FLOOR, lz, centre ? Material.CHISELED_STONE_BRICKS : Material.POLISHED_ANDESITE);
        if (Math.abs(x) == Layout.LOBBY_HALF || Math.abs(z) == Layout.LOBBY_HALF) {
            boolean door = x == Layout.LOBBY_HALF && Math.abs(z) <= Layout.DOOR_HALF;
            wall(lx, lz, d, door ? 68 : 65, 69, Material.BOOKSHELF);
        }
    }

    private void passage(int z, int lx, int lz, ChunkData d) {
        d.setBlock(lx, FLOOR, lz, Material.POLISHED_ANDESITE);
        if (Math.abs(z) == Layout.PASSAGE_HALF) {
            wall(lx, lz, d, 65, 67, Material.STONE_BRICKS);
        }
    }

    private void room1(int x, int z, int lx, int lz, ChunkData d) {
        Material floor = Material.SPRUCE_PLANKS;
        if (Layout.room1BoardCell(x, z) >= 0) {
            floor = Material.WHITE_WOOL;
        } else if (x >= Layout.R1_BOARD_X - 1 && x <= Layout.R1_BOARD_X + 2
                && z >= Layout.R1_BOARD_Z - 1 && z <= Layout.R1_BOARD_Z + 2) {
            floor = Material.POLISHED_BLACKSTONE;
        }
        d.setBlock(lx, FLOOR, lz, floor);

        boolean edge = x == Layout.R1_MIN_X || x == Layout.R1_MAX_X || z == Layout.R1_MIN_Z || z == Layout.R1_MAX_Z;
        if (!edge) {
            return;
        }
        boolean door = (x == Layout.R1_MIN_X || x == Layout.R1_MAX_X) && Math.abs(z) <= Layout.DOOR_HALF;
        wall(lx, lz, d, door ? 68 : 65, Layout.R1_WALL_HEIGHT, Material.DARK_OAK_PLANKS);
        for (int y = 65; y <= Layout.R1_WALL_HEIGHT; y++) {
            int[] at = Layout.room1WallAt(x, y, z);
            if (at != null) {
                d.setBlock(lx, y, lz, wool(Layout.bit(at[0], at[1])));
            }
        }
    }

    private void hall(int x, int z, int lx, int lz, ChunkData d) {
        boolean westOrEast = x == Layout.HALL_WALL_W || x == Layout.HALL_WALL_E;
        if (westOrEast || z == Layout.HALL_WALL_N || z == Layout.HALL_WALL_S) {
            d.setBlock(lx, FLOOR, lz, Material.STONE_BRICKS);
            boolean door = westOrEast && Math.abs(z) <= Layout.DOOR_HALF
                    || z == Layout.HALL_WALL_S && x >= Layout.R3_DOOR_X0 && x <= Layout.R3_DOOR_X1;
            if (!door) {
                wall(lx, lz, d, 65, 67, Material.STONE_BRICKS);
            }
            return;
        }
        int[] at = Layout.hallAt(x, z);
        Material floor;
        if (at != null) {
            floor = wool(Layout.bit(at[0], at[1]));
        } else if (Layout.room2BoardCell(x, z) >= 0 || Layout.room2TargetCell(x, z) >= 0) {
            floor = Material.WHITE_WOOL;
        } else {
            floor = Material.STONE_BRICKS;
        }
        d.setBlock(lx, FLOOR, lz, floor);
    }

    private void room3(int x, int z, int lx, int lz, ChunkData d) {
        Material floor = Material.BIRCH_PLANKS;
        if (Layout.room3CanvasCell(x, z) >= 0 || x == Layout.R3_PEDESTAL_X && z == Layout.R3_PEDESTAL_Z) {
            floor = Material.WHITE_WOOL;
        } else if (Layout.room3PaletteColour(x, z) >= 0) {
            floor = Palette.wool(Layout.room3PaletteColour(x, z));
        } else if (x >= Layout.R3_CANVAS_X0 - 1 && x <= Layout.R3_CANVAS_X0 + 16
                && z >= Layout.R3_CANVAS_Z0 - 1 && z <= Layout.R3_PALETTE_Z + 1) {
            floor = Material.POLISHED_BLACKSTONE;
        } else if (Math.abs(x - Layout.R3_PEDESTAL_X) <= 1 && Math.abs(z - Layout.R3_PEDESTAL_Z) <= 1) {
            floor = Material.POLISHED_BLACKSTONE;
        }
        d.setBlock(lx, FLOOR, lz, floor);

        boolean north = z == Layout.R3_MIN_Z;
        if (!north && x != Layout.R3_MIN_X && x != Layout.R3_MAX_X && z != Layout.R3_MAX_Z) {
            return;
        }
        boolean door = north && x >= Layout.R3_DOOR_X0 && x <= Layout.R3_DOOR_X1
                || z == Layout.R3_MAX_Z && x >= Layout.R4_DOOR_X0 && x <= Layout.R4_DOOR_X1;
        wall(lx, lz, d, door ? 68 : 65, Layout.R3_WALL_HEIGHT, Material.SMOOTH_SANDSTONE);
        if (!north) {
            return;
        }
        // Three dark frames on the north wall; the pictures inside start white (picture number 0).
        for (int x0 : new int[] {Layout.R3_MACHINE_X0, Layout.R3_MIRROR_X0, Layout.R3_NEIGHBOUR_X0}) {
            int dx = x - x0;
            if (dx < -1 || dx > 16) {
                continue;
            }
            for (int y = Layout.R3_PIC_TOP_Y - 16; y <= Layout.R3_PIC_TOP_Y + 1; y++) {
                boolean inside = dx >= 0 && dx < 16 && y <= Layout.R3_PIC_TOP_Y && y > Layout.R3_PIC_TOP_Y - 16;
                d.setBlock(lx, y, lz, inside ? Material.WHITE_WOOL : Material.DARK_OAK_LOG);
            }
        }
    }

    private void corridor(int x, int z, int lx, int lz, ChunkData d) {
        if (x == Layout.COR_MAX_X + 1) {
            wall(lx, lz, d, FLOOR, 68, Material.QUARTZ_BRICKS);
            return;
        }
        if (Math.abs(z) == Layout.COR_HALF) {
            d.setBlock(lx, FLOOR, lz, Material.SMOOTH_QUARTZ);
            wall(lx, lz, d, 65, 66, Material.GLASS);
            return;
        }
        int[] at = Layout.corridorAt(x, z);
        if (at != null) {
            d.setBlock(lx, FLOOR, lz, wool(Layout.bit(at[0], at[1])));
        } else if (z == Layout.COR_RAIL_Z && x > Layout.COR_MIN_X) {
            // A powered rail on a redstone block every 4 blocks keeps a minecart at full speed (8 blocks/s).
            boolean boost = x % 4 == 0;
            d.setBlock(lx, FLOOR, lz, boost ? Material.REDSTONE_BLOCK : Material.SMOOTH_QUARTZ);
            d.setBlock(lx, FLOOR + 1, lz, boost ? poweredRail : rail);
        } else {
            d.setBlock(lx, FLOOR, lz, Material.SMOOTH_QUARTZ);
        }
        if (x == Layout.COR_STATION_X && z == Layout.COR_STATION_Z) {
            d.setBlock(lx, FLOOR + 1, lz, Material.LODESTONE);
        }
    }

    private static void wall(int lx, int lz, ChunkData d, int fromY, int toY, Material m) {
        for (int y = fromY; y <= toY; y++) {
            d.setBlock(lx, y, lz, m);
        }
    }

    public static Material wool(boolean black) {
        return black ? Material.BLACK_WOOL : Material.WHITE_WOOL;
    }

    /** One biome everywhere: no overworld biome noise for a world that is almost all void. */
    @Override
    public BiomeProvider getDefaultBiomeProvider(WorldInfo info) {
        return new BiomeProvider() {
            @Override
            public Biome getBiome(WorldInfo worldInfo, int x, int y, int z) {
                return Biome.PLAINS;
            }

            @Override
            public List<Biome> getBiomes(WorldInfo worldInfo) {
                return List.of(Biome.PLAINS);
            }
        };
    }

    /** Facing east, toward the door to room 1. */
    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        return new Location(world, 0.5, FLOOR + 1, 0.5, -90, 0);
    }

    @Override
    public boolean shouldGenerateNoise() {
        return false;
    }

    @Override
    public boolean shouldGenerateSurface() {
        return false;
    }

    @Override
    public boolean shouldGenerateCaves() {
        return false;
    }

    @Override
    public boolean shouldGenerateDecorations() {
        return false;
    }

    @Override
    public boolean shouldGenerateMobs() {
        return false;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return false;
    }
}
