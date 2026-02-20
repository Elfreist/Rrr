package dev.hytalemodding.command;

import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import dev.hytalemodding.config.ColonyConfig;
import dev.hytalemodding.model.Colony;
import dev.hytalemodding.model.Zone;
import dev.hytalemodding.service.ColonyRegistry;
import dev.hytalemodding.service.SelectionManager;
import dev.hytalemodding.util.ApiReflection;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class ColonyCommand extends AbstractCommand {

    private final ColonyConfig config;
    private final SelectionManager selectionManager;
    private final ColonyRegistry colonyRegistry;

    public ColonyCommand(
        @Nonnull String name,
        @Nonnull String description,
        @Nonnull ColonyConfig config,
        @Nonnull SelectionManager selectionManager,
        @Nonnull ColonyRegistry colonyRegistry
    ) {
        super(name, description);
        this.config = config;
        this.selectionManager = selectionManager;
        this.colonyRegistry = colonyRegistry;
    }

    @Nullable
    @Override
    protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
        Object player = ApiReflection.findPlayerFromContext(context);
        if (player == null) {
            ApiReflection.sendMessage(context, "Permission insuffisante.");
            return CompletableFuture.completedFuture(null);
        }

        if (config.opOnly() && !ApiReflection.isOp(player)) {
            ApiReflection.sendMessage(player, "Permission insuffisante.");
            return CompletableFuture.completedFuture(null);
        }

        List<String> args = resolveArguments(context);
        if (args.size() < 2 || !"create".equalsIgnoreCase(args.get(0))) {
            ApiReflection.sendMessage(player, "Usage: /colonie create <familyId>");
            return CompletableFuture.completedFuture(null);
        }

        String familyId = args.get(1);
        UUID playerId = ApiReflection.resolvePlayerId(player);
        if (playerId == null) {
            return CompletableFuture.completedFuture(null);
        }

        if (!selectionManager.isComplete(playerId)) {
            ApiReflection.sendMessage(player, "Définis PosA (clic gauche) et PosB (clic droit) avant.");
            return CompletableFuture.completedFuture(null);
        }

        if (selectionManager.hasWorldMismatch(playerId)) {
            ApiReflection.sendMessage(player, "PosA et PosB doivent être dans le même monde.");
            return CompletableFuture.completedFuture(null);
        }

        Zone zone = selectionManager.getCompleteZone(playerId);
        if (zone == null) {
            ApiReflection.sendMessage(player, "Définis PosA (clic gauche) et PosB (clic droit) avant.");
            return CompletableFuture.completedFuture(null);
        }

        if (zone.getSizeX() < config.minSizeXZ() || zone.getSizeZ() < config.minSizeXZ()) {
            ApiReflection.sendMessage(player, "Zone trop petite. Minimum: " + config.minSizeXZ() + "x" + config.minSizeXZ() + ".");
            return CompletableFuture.completedFuture(null);
        }

        Colony colony = colonyRegistry.createColony(zone, familyId);
        selectionManager.clear(playerId);

        ApiReflection.sendMessage(
            player,
            "Colonie créée: id=" + colony.getId()
                + " famille=" + colony.getFamilyId()
                + " centre=(" + zone.getCenterX() + "," + zone.getCenterZ() + ")"
                + " taille=(" + zone.getSizeX() + "," + zone.getSizeZ() + ")"
        );

        return CompletableFuture.completedFuture(null);
    }

    @Nonnull
    private List<String> resolveArguments(@Nonnull CommandContext context) {
        Object raw = ApiReflection.invokeNoArg(context, "getArguments", "arguments", "args", "getArgs");
        if (raw instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        if (raw instanceof String[] array) {
            List<String> result = new ArrayList<>(array.length);
            for (String element : array) {
                result.add(element);
            }
            return result;
        }
        if (raw instanceof Collection<?> collection) {
            return collection.stream().map(String::valueOf).toList();
        }
        return List.of();
    }
}
