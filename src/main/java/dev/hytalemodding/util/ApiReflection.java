package dev.hytalemodding.util;

import com.hypixel.hytale.server.core.Message;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.UUID;

public final class ApiReflection {

    private ApiReflection() {
    }

    @Nullable
    public static Object invokeNoArg(@Nonnull Object target, @Nonnull String... methodNames) {
        for (String methodName : methodNames) {
            try {
                Method method = target.getClass().getMethod(methodName);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    @Nullable
    public static Object findPlayerFromContext(@Nonnull Object context) {
        return invokeNoArg(context, "getPlayer", "getSender", "getCommandSender", "source");
    }

    @Nullable
    public static UUID resolvePlayerId(@Nonnull Object player) {
        Object raw = invokeNoArg(player, "getUuid", "getUniqueId", "getId");
        if (raw instanceof UUID uuid) {
            return uuid;
        }
        if (raw instanceof String idString) {
            try {
                return UUID.fromString(idString);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return null;
    }

    public static boolean isOp(@Nonnull Object player) {
        Object op = invokeNoArg(player, "isOp", "isOperator", "isAdmin");
        return op instanceof Boolean b && b;
    }

    @Nonnull
    public static String resolveWorldId(@Nonnull Object player) {
        Object world = invokeNoArg(player, "getWorld", "world");
        if (world == null) {
            return "unknown_world";
        }

        Object worldId = invokeNoArg(world, "getId", "id", "getName", "name");
        if (worldId != null) {
            return String.valueOf(worldId);
        }
        return String.valueOf(world);
    }

    public static int resolveX(@Nonnull Object source) {
        Number n = resolveCoordinate(source, "X");
        return n == null ? 0 : (int) Math.floor(n.doubleValue());
    }

    public static int resolveZ(@Nonnull Object source) {
        Number n = resolveCoordinate(source, "Z");
        return n == null ? 0 : (int) Math.floor(n.doubleValue());
    }

    @Nullable
    private static Number resolveCoordinate(@Nonnull Object source, @Nonnull String axis) {
        Object value = invokeNoArg(source, "get" + axis, axis.toLowerCase(Locale.ROOT));
        if (value instanceof Number n) {
            return n;
        }

        Object pos = invokeNoArg(source, "getPosition", "position", "getBlockPosition", "getLocation", "location");
        if (pos != null) {
            Object nested = invokeNoArg(pos, "get" + axis, axis.toLowerCase(Locale.ROOT));
            if (nested instanceof Number n) {
                return n;
            }
        }
        return null;
    }

    public static boolean isHoldingWand(@Nonnull Object player, @Nonnull String expectedItemId) {
        Object item = invokeNoArg(player, "getHeldItem", "getMainHandItem", "getSelectedItem", "getItemInHand");
        if (item == null) {
            return false;
        }

        String value = resolveItemId(item);
        return expectedItemId.equalsIgnoreCase(value);
    }

    @Nonnull
    private static String resolveItemId(@Nonnull Object item) {
        Object direct = invokeNoArg(item, "getId", "id", "getIdentifier", "identifier", "getItemId");
        if (direct != null) {
            return String.valueOf(direct);
        }

        Object material = invokeNoArg(item, "getMaterial", "material", "getType", "type");
        if (material != null) {
            return String.valueOf(material);
        }

        return item.toString();
    }

    public static boolean isLeftClick(@Nonnull Object event) {
        Object left = invokeNoArg(event, "isLeftClick", "leftClick");
        if (left instanceof Boolean b) {
            return b;
        }

        String action = resolveActionName(event);
        return "LEFT_CLICK".equals(action) || "LEFT_CLICK_BLOCK".equals(action) || "ATTACK".equals(action);
    }

    public static boolean isRightClick(@Nonnull Object event) {
        Object right = invokeNoArg(event, "isRightClick", "rightClick");
        if (right instanceof Boolean b) {
            return b;
        }

        String action = resolveActionName(event);
        return "RIGHT_CLICK".equals(action) || "RIGHT_CLICK_BLOCK".equals(action) || "USE".equals(action);
    }

    @Nonnull
    private static String resolveActionName(@Nonnull Object event) {
        Object action = invokeNoArg(event, "getAction", "action", "getInteractionType", "interactionType");
        return action == null ? "" : String.valueOf(action).toUpperCase(Locale.ROOT);
    }

    public static void sendMessage(@Nonnull Object target, @Nonnull String content) {
        try {
            Method sendMessage = target.getClass().getMethod("sendMessage", Message.class);
            sendMessage.invoke(target, Message.raw(content));
            return;
        } catch (Throwable ignored) {
        }

        try {
            Method sendMessage = target.getClass().getMethod("sendMessage", String.class);
            sendMessage.invoke(target, content);
        } catch (Throwable ignored) {
        }
    }
}
