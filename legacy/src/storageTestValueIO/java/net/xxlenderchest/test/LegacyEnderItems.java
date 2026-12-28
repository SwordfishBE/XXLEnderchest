package net.xxlenderchest.test;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import java.io.IOException;
import java.io.InputStream;

final class LegacyEnderItems {
    static ItemStack stack(int count, String name) {
        var stack = new ItemStack(Items.DIAMOND, count);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        return stack;
    }

    static CompoundTag save(PlayerEnderChestContainer chest, MinecraftServer server) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, server.registryAccess());
        chest.storeAsSlots(output.list("EnderItems", ItemStackWithSlot.CODEC));
        return output.buildResult();
    }

    static void load(PlayerEnderChestContainer chest, MinecraftServer server, InputStream bytes) throws IOException {
        var data = NbtIo.readCompressed(bytes, NbtAccounter.unlimitedHeap());
        var input = TagValueInput.create(ProblemReporter.DISCARDING, server.registryAccess(), data);
        chest.fromSlots(input.listOrEmpty("EnderItems", ItemStackWithSlot.CODEC));
    }
}
