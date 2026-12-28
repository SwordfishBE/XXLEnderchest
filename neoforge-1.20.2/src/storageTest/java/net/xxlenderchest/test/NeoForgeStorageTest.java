package net.xxlenderchest.test;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.xxlenderchest.XXLEnderChest;

@Mod.EventBusSubscriber(modid = XXLEnderChest.MOD_ID)
public final class NeoForgeStorageTest {
    @SubscribeEvent
    public static void verify(ServerStartedEvent event) throws Exception {
        if (Boolean.getBoolean("xxlenderchest.storageTest")) {
            LegacyStorageProbe.verify(event.getServer());
            XXLEnderChest.LOGGER.info("Legacy extra-slot storage regression passed");
            event.getServer().halt(false);
        }
    }
}
