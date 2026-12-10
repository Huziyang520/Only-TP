package com.onlytp.onlytpmod.event;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.serialization.MapCodec;
import com.onlytp.onlytpmod.config.OnlyTPConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;

import java.lang.reflect.Field;
import java.util.function.Predicate;

/**
 * Lets non-operators see and run {@code /tp} while the mod is in an allow-tp mode.
 *
 * <p>Since 26.4 a node requirement has to be a {@link PermissionProviderCheck}: the server converts the
 * command tree into its suggestion tree and the command packet, and rejects any other predicate with
 * {@code UnsupportedOperationException}. The config-driven grant therefore lives inside a
 * {@link PermissionCheck}, which only ever sees the caller's permission set.
 */
public class CommandRegistrationLogic {

    private static final Field REQUIREMENT_FIELD;

    static {
        try {
            REQUIREMENT_FIELD = CommandNode.class.getDeclaredField("requirement");
            REQUIREMENT_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException("Failed to find CommandNode.requirement field", e);
        }
    }

    public static void patch(CommandNode<CommandSourceStack> root) {
        patchNode(root, "tp");
        patchNode(root, "teleport");
    }

    @SuppressWarnings("unchecked")
    private static void patchNode(CommandNode<CommandSourceStack> root, String name) {
        CommandNode<CommandSourceStack> node = root.getChild(name);
        if (node == null) return;
        Predicate<CommandSourceStack> original = node.getRequirement();
        if (original instanceof PermissionProviderCheck<?> check && check.test() instanceof TpGrant) {
            return;
        }
        // Anything that is not a permission check is vanilla's always-true default (see CommandBox).
        PermissionCheck base = original instanceof PermissionProviderCheck<?> check
                ? check.test()
                : PermissionCheck.AlwaysPass.INSTANCE;
        try {
            REQUIREMENT_FIELD.set(node, (Predicate<CommandSourceStack>) (Predicate<?>) new PermissionProviderCheck<>(
                    new TpGrant(base)));
        } catch (IllegalAccessException ignored) {

        }
    }

    /** Vanilla permission or the mod's allow-tp mode; the mode is config-driven, not per player. */
    private record TpGrant(PermissionCheck base) implements PermissionCheck {

        @Override
        public boolean check(PermissionSet source) {
            if (base.check(source)) {
                return true;
            }
            return OnlyTPConfig.isAllowTpOnlyMode() || OnlyTPConfig.isBothMode();
        }

        /**
         * Never serialized: 26.4 sends command nodes with a {@code restricted} flag instead of the predicate.
         * Kept as the vanilla "always pass" codec so a debug dump cannot fail on this node.
         */
        @Override
        public MapCodec<? extends PermissionCheck> codec() {
            return PermissionCheck.AlwaysPass.MAP_CODEC;
        }
    }
}
