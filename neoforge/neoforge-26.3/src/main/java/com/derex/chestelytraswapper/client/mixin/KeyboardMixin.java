package com.derex.chestelytraswapper.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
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
        if (boundKey == InputConstants.UNKNOWN.getValue() || boundKey != keyEvent.key()) return;

        if (action == 1) {
            ChestSwapper.swapKey.setPressedBypass(true);
        } else if (action == 0) {
            ChestSwapper.swapKey.setPressedBypass(false);
        }
    }
}
