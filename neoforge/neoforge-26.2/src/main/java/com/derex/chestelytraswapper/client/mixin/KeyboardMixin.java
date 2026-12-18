package com.derex.chestelytraswapper.client.mixin;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.derex.chestelytraswapper.client.ChestSwapper;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;

@Mixin(KeyboardHandler.class)
public class KeyboardMixin {

    @Inject(method = "keyPress", at = @At(value = "HEAD"))
    private void onKey(long window, int action, KeyEvent keyEvent, CallbackInfo ci) {
        if (ChestSwapper.swapKey == null) return;
        int boundKey = ChestSwapper.swapKey.getKey().getValue();
        if (boundKey == GLFW.GLFW_KEY_UNKNOWN || boundKey != keyEvent.key()) return;

        if (action == GLFW.GLFW_PRESS) {
            ChestSwapper.swapKey.setPressedBypass(true);
        } else if (action == GLFW.GLFW_RELEASE) {
            ChestSwapper.swapKey.setPressedBypass(false);
        }
    }
}
