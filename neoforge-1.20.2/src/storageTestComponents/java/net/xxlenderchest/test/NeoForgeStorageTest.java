package net.xxlenderchest.test;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.xxlenderchest.XXLEnderChest;

@EventBusSubscriber(modid = XXLEnderChest.MOD_ID)
public final class NeoForgeStorageTest {
    @SubscribeEvent
    public static void verify(ServerStartedEvent event) throws Exception {
        try {
            String expected = System.getProperty("xxlenderchest.expectedMinecraftVersion");
            if (expected != null && !expected.equals(XXLEnderChest.getPlatform().minecraftVersion())) {
                throw new IllegalStateException("Minecraft version lookup did not return " + expected);
            }
            LegacyStorageProbe.verify(event.getServer());
            XXLEnderChest.LOGGER.info("Legacy extra-slot storage regression passed");
        } finally {
            event.getServer().halt(false);
        }
    }
}
