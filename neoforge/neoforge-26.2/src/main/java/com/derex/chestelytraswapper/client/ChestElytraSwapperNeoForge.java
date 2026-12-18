package com.derex.chestelytraswapper.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "chestelytraswapper", dist = Dist.CLIENT)
public class ChestElytraSwapperNeoForge {

    public ChestElytraSwapperNeoForge(IEventBus modBus) {
        modBus.addListener(this::registerKeyMappings);
        NeoForge.EVENT_BUS.addListener(this::onLoggingOut);
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(ChestSwapper.createKey());
    }

    private void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ChestSwapper.resetMemory();
    }
}
