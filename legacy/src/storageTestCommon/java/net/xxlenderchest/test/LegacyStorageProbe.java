package net.xxlenderchest.test;

import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.Items;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public final class LegacyStorageProbe {
    public static void verify(MinecraftServer server) throws IOException {
        if (System.getProperty("xxlenderchest.writePlayer") != null || System.getProperty("xxlenderchest.readPlayer") != null) {
            // The player data-fixer adapter is only compiled on the two migration targets.
            try {
                Class.forName("net.xxlenderchest.test.PlayerMigration").getMethod("verify", MinecraftServer.class)
                        .invoke(null, server);
            } catch (ReflectiveOperationException e) {
                throw new IOException("Player migration failed", e);
            }
        }
        var chest = new PlayerEnderChestContainer();
        require(chest.getContainerSize() == 54, "Expected 54 slots");
        for (int slot = 27; slot < 54; slot++) {
            chest.setItem(slot, LegacyEnderItems.stack(slot - 26, "Slot " + (slot + 1)));
        }

        var inventory = LegacyTestInventory.create();
        var reduced = new ChestMenu(MenuType.GENERIC_9x3, 1, inventory, chest, 3);
        require(reduced.getSlot(27).container == inventory, "Extra slots are visible in three-row menu");

        var data = LegacyEnderItems.save(chest, server);
        var bytes = new ByteArrayOutputStream();
        NbtIo.writeCompressed(data, bytes);
        var restored = new PlayerEnderChestContainer();
        LegacyEnderItems.load(restored, server, new ByteArrayInputStream(bytes.toByteArray()));

        var expanded = new ChestMenu(MenuType.GENERIC_9x6, 2, inventory, restored, 6);
        for (int slot = 27; slot < 54; slot++) {
            var stack = expanded.getSlot(slot).getItem();
            require(stack.is(Items.DIAMOND) && stack.getCount() == slot - 26
                            && stack.getHoverName().getString().equals("Slot " + (slot + 1)),
                    "Lost or moved item in slot " + slot);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    private LegacyStorageProbe() {
    }
}
