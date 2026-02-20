package dev.hytalemodding.model;

import javax.annotation.Nonnull;
import java.util.UUID;

public final class Colony {
    @Nonnull
    private final UUID id;
    @Nonnull
    private final String familyId;
    @Nonnull
    private final Zone zone;

    public Colony(@Nonnull UUID id, @Nonnull String familyId, @Nonnull Zone zone) {
        this.id = id;
        this.familyId = familyId;
        this.zone = zone;
    }

    @Nonnull
    public UUID getId() {
        return id;
    }

    @Nonnull
    public String getFamilyId() {
        return familyId;
    }

    @Nonnull
    public Zone getZone() {
        return zone;
    }
}
