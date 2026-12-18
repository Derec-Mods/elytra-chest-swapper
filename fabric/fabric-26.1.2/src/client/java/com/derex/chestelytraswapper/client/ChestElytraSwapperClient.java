package com.derex.chestelytraswapper.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class ChestElytraSwapperClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(ChestSwapper.createKey());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ChestSwapper.resetMemory());
    }
}
