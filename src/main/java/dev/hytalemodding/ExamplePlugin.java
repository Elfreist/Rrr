package dev.hytalemodding;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import dev.hytalemodding.command.ColonyCommand;
import dev.hytalemodding.config.ColonyConfig;
import dev.hytalemodding.listener.ZoneWandListener;
import dev.hytalemodding.service.ColonyRegistry;
import dev.hytalemodding.service.SelectionManager;

import javax.annotation.Nonnull;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;

public class ExamplePlugin extends JavaPlugin {

    public ExamplePlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        ColonyConfig config = ColonyConfig.defaults();
        SelectionManager selectionManager = new SelectionManager();
        ColonyRegistry colonyRegistry = new ColonyRegistry();

        this.getCommandRegistry().registerCommand(new ColonyCommand("colonie", "Gestion des colonies", config, selectionManager, colonyRegistry));

        ZoneWandListener wandListener = new ZoneWandListener(config, selectionManager);
        registerInteractionEvents(wandListener);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void registerInteractionEvents(ZoneWandListener wandListener) {
        Object eventRegistry = this.getEventRegistry();
        Consumer<Object> handler = wandListener::handleInteraction;

        List<String> candidates = List.of(
            "com.hypixel.hytale.server.core.event.events.player.PlayerInteractEvent",
            "com.hypixel.hytale.server.core.event.events.player.PlayerInteractionEvent",
            "com.hypixel.hytale.server.core.event.events.player.PlayerBlockInteractEvent"
        );

        for (String eventClassName : candidates) {
            try {
                Class<?> eventClass = Class.forName(eventClassName);
                Method registerGlobal = eventRegistry.getClass().getMethod("registerGlobal", Class.class, Consumer.class);
                registerGlobal.invoke(eventRegistry, eventClass, handler);
                break;
            } catch (Throwable ignored) {
                // Try next event shape available in the runtime API.
            }
        }
    }
}
