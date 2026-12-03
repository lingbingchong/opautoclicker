package com.example.autoclick;

import com.example.autoclick.mixin.MinecraftAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class AutoClickClient implements ClientModInitializer {
    private static boolean enabled;
    private static boolean oldPauseOnLostFocus;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("autoclick", "main"));
        KeyMapping openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autoclick.open", InputConstants.Type.KEYSYM, InputConstants.KEY_J, category));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                client.gui.setScreen(new AutoClickScreen());
            }
            if (enabled) {
                holdRightClick(client);
            }
        });
    }

    private static void holdRightClick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null) return;

        client.options.keyUse.setDown(true);

        // With no screen open, the game sees the held key and does the rest.
        // With a screen open it ignores keys, so use the item ourselves.
        if (client.gui.screen() != null && !client.player.isUsingItem()) {
            MinecraftAccessor accessor = (MinecraftAccessor) client;
            if (accessor.autoclick$getRightClickDelay() == 0) {
                accessor.autoclick$startUseItem();
            }
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle() {
        Minecraft client = Minecraft.getInstance();
        enabled = !enabled;
        if (enabled) {
            // Stops the game opening the pause menu when you tab out.
            oldPauseOnLostFocus = client.options.pauseOnLostFocus;
            client.options.pauseOnLostFocus = false;
        } else {
            client.options.pauseOnLostFocus = oldPauseOnLostFocus;
            client.options.keyUse.setDown(false);
            if (client.player != null && client.gameMode != null && client.player.isUsingItem()) {
                client.gameMode.releaseUsingItem(client.player);
            }
        }
    }
}
