package net.xxlenderchest.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.xxlenderchest.XXLEnderChest;

public final class FabricStorageTest implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                LegacyStorageProbe.verify(server);
                XXLEnderChest.LOGGER.info("Legacy extra-slot storage regression passed");
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } finally {
                server.halt(false);
            }
        });
    }
}
