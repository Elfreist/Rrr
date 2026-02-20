package dev.hytalemodding.service;

import dev.hytalemodding.model.Colony;
import dev.hytalemodding.model.Zone;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ColonyRegistry {
    private final Map<UUID, Colony> colonies = new ConcurrentHashMap<>();

    @Nonnull
    public Colony createColony(@Nonnull Zone zone, @Nonnull String familyId) {
        Colony colony = new Colony(UUID.randomUUID(), familyId, zone);
        colonies.put(colony.getId(), colony);
        return colony;
    }

    @Nonnull
    public Map<UUID, Colony> getColonies() {
        return Map.copyOf(colonies);
    }
}
