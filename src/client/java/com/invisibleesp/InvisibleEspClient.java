
package com.invisibleesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class InvisibleEspClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("invisibleesp", "main")
    );

    private static final Set<UUID> MARKED = new HashSet<>();
    private static boolean enabled = true;
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.invisibleesp.toggle",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_N,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;

                if (client.player != null) {
                    client.gui.setOverlayMessage(
                            Component.literal("InvisibleESP: " + (enabled ? "ON" : "OFF")),
                            true
                    );
                }
            }

            if (client.level == null || client.player == null) {
                clearMarked();
                return;
            }

            Set<UUID> currentlyMarked = new HashSet<>();

            for (Player player : client.level.players()) {
                if (player == client.player) continue;

                if (enabled && player.isInvisible()) {
                    player.setGlowingTag(true);
                    currentlyMarked.add(player.getUUID());
                }
            }

            for (UUID oldId : MARKED) {
                if (!currentlyMarked.contains(oldId)) {
                    client.level.players().stream()
                            .filter(p -> p.getUUID().equals(oldId))
                            .findFirst()
                            .ifPresent(p -> p.setGlowingTag(false));
                }
            }

            MARKED.clear();
            MARKED.addAll(currentlyMarked);
        });
    }

    private static void clearMarked() {
        MARKED.clear();
    }
}

