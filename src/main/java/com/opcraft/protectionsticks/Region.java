package com.opcraft.protectionsticks;

import org.bukkit.Location;
import org.bukkit.World;

/**
 * A simple axis-aligned cuboid protected region.
 */
public class Region {

    private final String name;
    private final String worldName;
    private final int minX, minY, minZ;
    private final int maxX, maxY, maxZ;

    public Region(String name, String worldName,
                  int x1, int y1, int z1,
                  int x2, int y2, int z2) {
        this.name = name;
        this.worldName = worldName;
        this.minX = Math.min(x1, x2);
        this.minY = Math.min(y1, y2);
        this.minZ = Math.min(z1, z2);
        this.maxX = Math.max(x1, x2);
        this.maxY = Math.max(y1, y2);
        this.maxZ = Math.max(z1, z2);
    }

    public String getName() {
        return name;
    }

    public String getWorldName() {
        return worldName;
    }

    public int getMinX() { return minX; }
    public int getMinY() { return minY; }
    public int getMinZ() { return minZ; }
    public int getMaxX() { return maxX; }
    public int getMaxY() { return maxY; }
    public int getMaxZ() { return maxZ; }

    /** Number of blocks contained in this region. */
    public long blockCount() {
        long dx = (long) (maxX - minX + 1);
        long dy = (long) (maxY - minY + 1);
        long dz = (long) (maxZ - minZ + 1);
        return dx * dy * dz;
    }

    public boolean contains(Location loc) {
        World w = loc.getWorld();
        if (w == null || !w.getName().equals(worldName)) {
            return false;
        }
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        return x >= minX && x <= maxX
                && y >= minY && y <= maxY
                && z >= minZ && z <= maxZ;
    }

    /** Whether this region overlaps another axis-aligned box (same world assumed checked by caller). */
    public boolean overlaps(String otherWorld, int ox1, int oy1, int oz1, int ox2, int oy2, int oz2) {
        if (!worldName.equals(otherWorld)) {
            return false;
        }
        int oMinX = Math.min(ox1, ox2), oMaxX = Math.max(ox1, ox2);
        int oMinY = Math.min(oy1, oy2), oMaxY = Math.max(oy1, oy2);
        int oMinZ = Math.min(oz1, oz2), oMaxZ = Math.max(oz1, oz2);

        return minX <= oMaxX && maxX >= oMinX
                && minY <= oMaxY && maxY >= oMinY
                && minZ <= oMaxZ && maxZ >= oMinZ;
    }
}
