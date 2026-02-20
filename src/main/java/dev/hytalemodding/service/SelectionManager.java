package dev.hytalemodding.service;

import dev.hytalemodding.model.Zone;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SelectionManager {

    private final Map<UUID, SelectionData> selectionByPlayer = new ConcurrentHashMap<>();

    public void setPosA(@Nonnull UUID playerId, int x, int z, @Nonnull String worldId) {
        SelectionData data = selectionByPlayer.computeIfAbsent(playerId, ignored -> new SelectionData());
        data.ax = x;
        data.az = z;
        data.worldA = worldId;
    }

    public void setPosB(@Nonnull UUID playerId, int x, int z, @Nonnull String worldId) {
        SelectionData data = selectionByPlayer.computeIfAbsent(playerId, ignored -> new SelectionData());
        data.bx = x;
        data.bz = z;
        data.worldB = worldId;
    }

    @Nullable
    public Zone getCompleteZone(@Nonnull UUID playerId) {
        SelectionData data = selectionByPlayer.get(playerId);
        if (data == null || data.ax == null || data.az == null || data.bx == null || data.bz == null) {
            return null;
        }

        String worldA = data.worldA;
        String worldB = data.worldB;
        if (worldA == null || worldB == null || !worldA.equals(worldB)) {
            return null;
        }

        return Zone.from(data.ax, data.az, data.bx, data.bz, worldA);
    }

    public boolean hasWorldMismatch(@Nonnull UUID playerId) {
        SelectionData data = selectionByPlayer.get(playerId);
        if (data == null || data.worldA == null || data.worldB == null) {
            return false;
        }
        return !data.worldA.equals(data.worldB);
    }

    public boolean isComplete(@Nonnull UUID playerId) {
        SelectionData data = selectionByPlayer.get(playerId);
        return data != null && data.ax != null && data.az != null && data.bx != null && data.bz != null;
    }

    public void clear(@Nonnull UUID playerId) {
        selectionByPlayer.remove(playerId);
    }

    private static final class SelectionData {
        private Integer ax;
        private Integer az;
        private Integer bx;
        private Integer bz;
        private String worldA;
        private String worldB;
    }
}
