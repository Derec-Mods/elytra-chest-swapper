package com.derex.chestelytraswapper.client;

import com.mojang.blaze3d.platform.InputConstants.Key;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class SwapKeyBinding extends KeyMapping {

    private boolean pressedBypass;

    public SwapKeyBinding(String name, int keyCode, KeyMapping.Category category) {
        super(name, keyCode, category);
    }

    public Key getKey() {
        return this.key;
    }

    @Override
    public void setDown(boolean pressed) {
        super.setDown(pressed);
        if (pressed) {
            ChestSwapper.swap(Minecraft.getInstance());
        }
    }

    public void setPressedBypass(boolean pressed) {
        boolean wasPressed = pressedBypass;
        pressedBypass = pressed;
        if (!pressed || wasPressed) return;

        try {
            Minecraft client = Minecraft.getInstance();
            var screen = client.gui.screen();
            if (screen instanceof InventoryScreen) {
                ChestSwapper.swap(client);
            } else if (screen instanceof CreativeModeInventoryScreen cis && cis.isInventoryOpen()) {
                ChestSwapper.swap(client);
            }
        } catch (LinkageError | Exception ignored) {
        }
    }
}
