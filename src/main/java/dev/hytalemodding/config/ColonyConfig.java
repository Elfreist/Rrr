package dev.hytalemodding.config;

import javax.annotation.Nonnull;

public record ColonyConfig(int minSizeXZ, @Nonnull String wandItemId, boolean opOnly) {

    public static ColonyConfig defaults() {
        return new ColonyConfig(16, "WOODEN_AXE", true);
    }
}
