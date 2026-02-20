package dev.hytalemodding.command;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.args.ArgTypes;
import com.hypixel.hytale.server.core.command.args.RequiredArg;
import com.hypixel.hytale.server.core.command.system.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.systems.EntityStore;
import com.hypixel.hytale.server.core.entity.systems.PlayerRef;
import com.hypixel.hytale.server.core.world.World;
import com.hypixel.hytale.server.utils.Ref;
import com.hypixel.hytale.server.utils.store.Store;
import dev.hytalemodding.config.ColonyConfig;
import dev.hytalemodding.model.Colony;
import dev.hytalemodding.model.Zone;
import dev.hytalemodding.service.ColonyRegistry;
import dev.hytalemodding.service.SelectionManager;

import javax.annotation.Nonnull;
import java.util.UUID;

public final class ColonyCommand extends AbstractPlayerCommand {

    private final ColonyConfig config;
    private final SelectionManager selectionManager;
    private final ColonyRegistry colonyRegistry;
    private final RequiredArg<String> actionArg;
    private final RequiredArg<String> familyIdArg;

    public ColonyCommand(
        @Nonnull ColonyConfig config,
        @Nonnull SelectionManager selectionManager,
        @Nonnull ColonyRegistry colonyRegistry
    ) {
        super("colonie", "Gestion des colonies");
        this.config = config;
        this.selectionManager = selectionManager;
        this.colonyRegistry = colonyRegistry;
        this.actionArg = this.withRequiredArg("action", "Action de la commande", ArgTypes.STRING);
        this.familyIdArg = this.withRequiredArg("familyId", "Identifiant de famille", ArgTypes.STRING);
    }

    @Override
    protected void execute(
        @Nonnull CommandContext context,
        @Nonnull Store<EntityStore> store,
        @Nonnull Ref<EntityStore> ref,
        @Nonnull PlayerRef playerRef,
        @Nonnull World world
    ) {
        Player player = store.getComponent(ref, Player.getComponentType());
        if (player == null) {
            context.sendMessage(Message.raw("Permission insuffisante."));
            return;
        }

        if (config.opOnly() && !player.isOp()) {
            player.sendMessage(Message.raw("Permission insuffisante."));
            return;
        }

        String action = actionArg.get(context);
        if (!"create".equalsIgnoreCase(action)) {
            player.sendMessage(Message.raw("Usage: /colonie create <familyId>"));
            return;
        }

        String familyId = familyIdArg.get(context);
        UUID playerId = player.getUuid();

        if (!selectionManager.isComplete(playerId)) {
            player.sendMessage(Message.raw("Définis PosA (clic gauche) et PosB (clic droit) avant."));
            return;
        }

        if (selectionManager.hasWorldMismatch(playerId)) {
            player.sendMessage(Message.raw("PosA et PosB doivent être dans le même monde."));
            return;
        }

        Zone zone = selectionManager.getCompleteZone(playerId);
        if (zone == null) {
            player.sendMessage(Message.raw("Définis PosA (clic gauche) et PosB (clic droit) avant."));
            return;
        }

        if (zone.getSizeX() < config.minSizeXZ() || zone.getSizeZ() < config.minSizeXZ()) {
            player.sendMessage(Message.raw("Zone trop petite. Minimum: " + config.minSizeXZ() + "x" + config.minSizeXZ() + "."));
            return;
        }

        Colony colony = colonyRegistry.createColony(zone, familyId);
        selectionManager.clear(playerId);

        player.sendMessage(
            Message.raw(
                "Colonie créée: id=" + colony.getId()
                    + " famille=" + colony.getFamilyId()
                    + " centre=(" + zone.getCenterX() + "," + zone.getCenterZ() + ")"
                    + " taille=(" + zone.getSizeX() + "," + zone.getSizeZ() + ")"
            )
        );
    }
}
