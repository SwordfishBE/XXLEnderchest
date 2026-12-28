package net.xxlenderchest.test;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.io.InputStream;

final class LegacyEnderItems {
    static ItemStack stack(int count, String name) {
        var stack = new ItemStack(Items.DIAMOND, count);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return stack;
    }

    static CompoundTag save(PlayerEnderChestContainer chest, MinecraftServer server) {
        var data = new CompoundTag();
        data.put("EnderItems", chest.createTag(server.registryAccess()));
        return data;
    }

    static void load(PlayerEnderChestContainer chest, MinecraftServer server, InputStream bytes) throws IOException {
        var data = NbtIo.readCompressed(bytes, NbtAccounter.unlimitedHeap());
        chest.fromTag(data.getListOrEmpty("EnderItems"), server.registryAccess());
    }
}
