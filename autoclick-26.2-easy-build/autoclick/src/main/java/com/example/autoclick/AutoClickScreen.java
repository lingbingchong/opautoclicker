package com.example.autoclick;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AutoClickScreen extends Screen {
    public AutoClickScreen() {
        super(Component.literal("Auto Click"));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(label(), button -> {
            AutoClickClient.toggle();
            button.setMessage(label());
        }).bounds(width / 2 - 100, height / 2 - 24, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(width / 2 - 100, height / 2 + 4, 200, 20).build());
    }

    private static Component label() {
        return Component.literal("Auto Right Click: " + (AutoClickClient.isEnabled() ? "ON" : "OFF"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
