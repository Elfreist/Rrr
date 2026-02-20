package dev.hytalemodding.model;

import javax.annotation.Nonnull;

public final class Zone {
    private final int ax;
    private final int az;
    private final int bx;
    private final int bz;
    private final int minX;
    private final int maxX;
    private final int minZ;
    private final int maxZ;
    private final int centerX;
    private final int centerZ;
    @Nonnull
    private final String worldId;

    private Zone(int ax, int az, int bx, int bz, int minX, int maxX, int minZ, int maxZ, int centerX, int centerZ, @Nonnull String worldId) {
        this.ax = ax;
        this.az = az;
        this.bx = bx;
        this.bz = bz;
        this.minX = minX;
        this.maxX = maxX;
        this.minZ = minZ;
        this.maxZ = maxZ;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.worldId = worldId;
    }

    public static Zone from(int ax, int az, int bx, int bz, @Nonnull String worldId) {
        int minX = Math.min(ax, bx);
        int maxX = Math.max(ax, bx);
        int minZ = Math.min(az, bz);
        int maxZ = Math.max(az, bz);
        int centerX = (minX + maxX) / 2;
        int centerZ = (minZ + maxZ) / 2;
        return new Zone(ax, az, bx, bz, minX, maxX, minZ, maxZ, centerX, centerZ, worldId);
    }

    public int getAx() { return ax; }
    public int getAz() { return az; }
    public int getBx() { return bx; }
    public int getBz() { return bz; }
    public int getMinX() { return minX; }
    public int getMaxX() { return maxX; }
    public int getMinZ() { return minZ; }
    public int getMaxZ() { return maxZ; }
    public int getCenterX() { return centerX; }
    public int getCenterZ() { return centerZ; }
    @Nonnull public String getWorldId() { return worldId; }

    public int getSizeX() {
        return (maxX - minX) + 1;
    }

    public int getSizeZ() {
        return (maxZ - minZ) + 1;
    }
}
