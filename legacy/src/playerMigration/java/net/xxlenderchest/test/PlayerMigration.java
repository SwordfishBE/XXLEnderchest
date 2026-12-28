package net.xxlenderchest.test;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.xxlenderchest.XXLEnderChest;

public final class PlayerMigration {
    public static void verify(MinecraftServer server) throws IOException {
        var profile = new GameProfile(new UUID(0, 1234), "StorageTest");
        var player = new ServerPlayer(server, server.overworld(), profile, ClientInformation.createDefault());
        var chest = player.getEnderChestInventory();
        if (System.getProperty("xxlenderchest.writePlayer") != null) {
            var file = Path.of(System.getProperty("xxlenderchest.writePlayer"));
            Files.createDirectories(file.getParent());
            for (int i = 27; i < 54; i++) {
                chest.setItem(i, LegacyEnderItems.stack(i - 26, "Slot " + i));
            }
            var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, server.registryAccess());
            player.saveWithoutId(output);
            NbtIo.writeCompressed(NbtUtils.addCurrentDataVersion(output.buildResult()), file);
            XXLEnderChest.LOGGER.info("Migration player written");
            return;
        }
        var file = Path.of(System.getProperty("xxlenderchest.readPlayer"));
        var data = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
        int version = NbtUtils.getDataVersion(data);
        var upgraded = DataFixTypes.PLAYER.updateToCurrentVersion(server.getFixerUpper(), data, version);
        player.load(TagValueInput.create(ProblemReporter.DISCARDING, server.registryAccess(), upgraded));
        for (int i = 27; i < 54; i++) {
            var stack = chest.getItem(i);
            if (!stack.is(Items.DIAMOND) || stack.getCount() != i - 26
                    || !stack.getHoverName().getString().equals("Slot " + i)) {
                throw new IllegalStateException("Migration lost slot " + i);
            }
        }
        XXLEnderChest.LOGGER.info("Player migration passed from data version {}", version);
    }
}
