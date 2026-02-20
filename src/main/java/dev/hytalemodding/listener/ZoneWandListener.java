package dev.hytalemodding.listener;

import dev.hytalemodding.config.ColonyConfig;
import dev.hytalemodding.service.SelectionManager;
import dev.hytalemodding.util.ApiReflection;

import javax.annotation.Nonnull;
import java.util.UUID;

public final class ZoneWandListener {

    private final ColonyConfig config;
    private final SelectionManager selectionManager;

    public ZoneWandListener(@Nonnull ColonyConfig config, @Nonnull SelectionManager selectionManager) {
        this.config = config;
        this.selectionManager = selectionManager;
    }

    public void handleInteraction(@Nonnull Object event) {
        Object player = ApiReflection.invokeNoArg(event, "getPlayer", "player");
        if (player == null) {
            return;
        }

        if (config.opOnly() && !ApiReflection.isOp(player)) {
            return;
        }

        if (!ApiReflection.isHoldingWand(player, config.wandItemId())) {
            ApiReflection.sendMessage(player, "Tu dois tenir une Tool_Hatchet_Wood pour sélectionner.");
            return;
        }

        UUID playerId = ApiReflection.resolvePlayerId(player);
        if (playerId == null) {
            return;
        }

        int x = resolveInteractionX(event, player);
        int z = resolveInteractionZ(event, player);
        String worldId = ApiReflection.resolveWorldId(player);

        if (ApiReflection.isLeftClick(event)) {
            selectionManager.setPosA(playerId, x, z, worldId);
            ApiReflection.sendMessage(player, "PosA définie: x=" + x + " z=" + z);
        } else if (ApiReflection.isRightClick(event)) {
            selectionManager.setPosB(playerId, x, z, worldId);
            ApiReflection.sendMessage(player, "PosB définie: x=" + x + " z=" + z);
        }
    }

    private int resolveInteractionX(@Nonnull Object event, @Nonnull Object player) {
        Object block = ApiReflection.invokeNoArg(event, "getBlock", "block", "getTargetBlock", "targetBlock");
        if (block != null) {
            return ApiReflection.resolveX(block);
        }
        return ApiReflection.resolveX(player);
    }

    private int resolveInteractionZ(@Nonnull Object event, @Nonnull Object player) {
        Object block = ApiReflection.invokeNoArg(event, "getBlock", "block", "getTargetBlock", "targetBlock");
        if (block != null) {
            return ApiReflection.resolveZ(block);
        }
        return ApiReflection.resolveZ(player);
    }
}
