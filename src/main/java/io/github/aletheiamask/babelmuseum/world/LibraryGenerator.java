package io.github.aletheiamask.babelmuseum.world;

import static io.github.aletheiamask.babelmuseum.world.LibraryLayout.CEILING;
import static io.github.aletheiamask.babelmuseum.world.LibraryLayout.FLOOR;

import java.util.List;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.ChiseledBookshelf;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

/**
 * Builds the endless row of hexagons from {@link LibraryLayout}. Every room is the same: which books a room holds
 * depends on who is looking (docs/algorithm.md §4), so the blocks never need to.
 */
public final class LibraryGenerator extends ChunkGenerator {

    private final BlockData[] south = shelves(BlockFace.SOUTH);
    private final BlockData[] north = shelves(BlockFace.NORTH);

    /** A few looks of a full-ish shelf block, so the walls are not one repeated texture. */
    private static BlockData[] shelves(BlockFace facing) {
        BlockData[] out = new BlockData[8];
        Random rnd = new Random(1941 + facing.ordinal());
        for (int i = 0; i < out.length; i++) {
            ChiseledBookshelf b = (ChiseledBookshelf) Material.CHISELED_BOOKSHELF.createBlockData();
            b.setFacing(facing);
            for (int slot = 0; slot < 6; slot++) {
                b.setSlotOccupied(slot, rnd.nextInt(6) != 0);
            }
            out[i] = b;
        }
        return out;
    }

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
        LibraryLayout.Cell cell = LibraryLayout.cellAt(x, z);
        if (cell == LibraryLayout.Cell.OUTSIDE) {
            return;
        }
        int dx = x - LibraryLayout.centreX(LibraryLayout.roomOf(x));
        switch (cell) {
            case FLOOR -> {
                d.setBlock(lx, FLOOR, lz, Math.abs(dx) <= 1 && Math.abs(z) <= 1
                        ? Material.CHISELED_STONE_BRICKS : Material.DARK_OAK_PLANKS);
                // Two lamps per hexagon, as in the story, and a few more because Minecraft is darker.
                boolean lamp = z == 0 && Math.abs(dx) == 4 || dx == 0 && Math.abs(z) == 5;
                d.setBlock(lx, CEILING, lz, lamp ? Material.OCHRE_FROGLIGHT : Material.DARK_OAK_PLANKS);
            }
            case HALL, DOOR_SIDE -> {
                d.setBlock(lx, FLOOR, lz, Material.STONE_BRICKS);
                fill(lx, lz, d, LibraryLayout.HALL_TOP + 1, CEILING, Material.DARK_OAK_PLANKS);
                if (cell == LibraryLayout.Cell.HALL && Math.abs(dx) == LibraryLayout.PITCH / 2 && z == 0) {
                    d.setBlock(lx, LibraryLayout.HALL_TOP + 1, lz, Material.OCHRE_FROGLIGHT);
                }
            }
            case SHELF -> {
                d.setBlock(lx, FLOOR, lz, Material.DARK_OAK_PLANKS);
                if (LibraryLayout.wallAt(x, z) < 0) {
                    fill(lx, lz, d, FLOOR + 1, CEILING, Material.BOOKSHELF);
                    return;
                }
                BlockData[] looks = LibraryLayout.facesSouth(x, z) ? south : north;
                for (int s = 0; s < LibraryLayout.SHELVES; s++) {
                    int y = LibraryLayout.SHELF_Y + s;
                    d.setBlock(lx, y, lz, looks[Math.floorMod(x * 31 + z * 17 + y * 7, looks.length)]);
                }
                d.setBlock(lx, LibraryLayout.SHELF_Y + LibraryLayout.SHELVES, lz, Material.DARK_OAK_SLAB);
                fill(lx, lz, d, LibraryLayout.SHELF_Y + LibraryLayout.SHELVES + 1, CEILING, Material.BOOKSHELF);
            }
            default -> fill(lx, lz, d, FLOOR, CEILING, Material.DARK_OAK_PLANKS);
        }
    }

    private static void fill(int lx, int lz, ChunkData d, int fromY, int toY, Material m) {
        for (int y = fromY; y <= toY; y++) {
            d.setBlock(lx, y, lz, m);
        }
    }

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

    /** The middle of room 0, facing the north-east wall. */
    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        return new Location(world, 0.5, FLOOR + 1, 0.5, 180, 0);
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
