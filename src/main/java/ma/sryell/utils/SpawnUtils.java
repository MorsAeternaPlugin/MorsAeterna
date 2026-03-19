package ma.sryell.utils;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.function.Predicate;

public final class SpawnUtils {

    private SpawnUtils() {}

    public static boolean defaultPassable(Block block) {
        Material m = block.getType();
        return !m.isSolid();
    }


    public static boolean isFreeSpace(Location loc, int size) {
        return !isSpaceFree(loc, size, size, size, SpawnUtils::defaultPassable);
    }

    public static boolean isSpaceFree(Location loc, int xSize, int ySize, int zSize,
                                      Predicate<Block> passablePredicate) {
        World world = loc.getWorld();
        if (world == null) return false;

        int centerX = loc.getBlockX();
        int baseY = loc.getBlockY();
        int centerZ = loc.getBlockZ();

        int halfXLeft = xSize / 2;
        int halfXRight = (xSize - 1) / 2;
        int minX = centerX - halfXLeft;
        int maxX = centerX + halfXRight;

        int minY = baseY;
        int maxY = baseY + ySize - 1;

        int halfZLeft = zSize / 2;
        int halfZRight = (zSize - 1) / 2;
        int minZ = centerZ - halfZLeft;
        int maxZ = centerZ + halfZRight;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Block block = world.getBlockAt(x, y, z);
                    if (!passablePredicate.test(block)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static Location findNearestFreeLocation(Location origin, int xSize, int ySize, int zSize, int radiusBlocks) {
        World world = origin.getWorld();
        if (world == null) return null;

        for (int r = 0; r <= radiusBlocks; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r && r != 0) continue;

                    Location cand = origin.clone().add(dx, 0, dz);
                    if (isSpaceFree(cand, xSize, ySize, zSize, SpawnUtils::defaultPassable)) {
                        return cand;
                    }
                }
            }
        }
        return null;
    }
}