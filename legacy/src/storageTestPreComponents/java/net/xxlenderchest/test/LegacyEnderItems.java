package net.xxlenderchest.test;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

final class LegacyEnderItems {
    static ItemStack stack(int count, String name) {
        return new ItemStack(Items.DIAMOND, count).setHoverName(Component.literal(name));
    }

    static CompoundTag save(PlayerEnderChestContainer chest, MinecraftServer server) {
        var data = new CompoundTag();
        data.put("EnderItems", chest.createTag());
        return data;
    }

    static void load(PlayerEnderChestContainer chest, MinecraftServer server, InputStream bytes) throws IOException {
        try (var input = new DataInputStream(new GZIPInputStream(bytes))) {
            chest.fromTag(NbtIo.read(input).getList("EnderItems", 10));
        }
    }
}
