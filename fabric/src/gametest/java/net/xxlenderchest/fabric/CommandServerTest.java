package net.xxlenderchest.fabric;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.inventory.ChestMenu;
import net.xxlenderchest.XXLEnderChest;

public class CommandServerTest {
    @GameTest
    @SuppressWarnings("removal")
    public void commandAccess(GameTestHelper test) throws IOException {
        String expected = System.getProperty("xxlenderchest.expectedJar");
        if (expected != null) {
            var actual = XXLEnderChest.class.getProtectionDomain().getCodeSource().getLocation();
            test.assertTrue(actual.equals(java.nio.file.Path.of(expected).toFile().toURI().toURL()),
                    "Wrong mod origin: " + actual);
            XXLEnderChest.LOGGER.info("Release GameTest loaded {}", actual);
        }
        var server = test.getLevel().getServer();
        var commands = server.getCommands();
        var player = test.makeMockServerPlayerInLevel();
        var source = player.createCommandSourceStack().withPermission(PermissionSet.NO_PERMISSIONS);
        var gamemaster = source.withPermission(Permissions.COMMANDS_GAMEMASTER::equals);
        var original = XXLEnderChest.loadConfigForEditing();

        try {
            var buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                var codec = ClientboundCommandsPacket.STREAM_CODEC;
                codec.encode(buffer, commands.suggestionBox().toPacket(player));
                SuggestionBox.fromPacket(codec.decode(buffer));
            } finally {
                buffer.release();
            }

            for (String subcommand : new String[]{"info", "reload"}) {
                String command = "xxlenderchest " + subcommand;
                test.assertTrue(run(commands, source, command) != 1, "Non-gamemaster ran " + command);
                test.assertTrue(run(commands, gamemaster, command) == 1, "Gamemaster could not run " + command);
            }

            var edited = original.copy();
            edited.setRows(6);
            edited.setEnabled(true);
            edited.setUseLuckPerms(false);
            edited.setCommandEnabled(false);
            XXLEnderChest.applyEditedConfig(edited);
            test.assertTrue(run(commands, source, "enderchest") != 1, "Disabled command succeeded");
            test.assertTrue(player.containerMenu == player.inventoryMenu, "Denied command opened a menu");

            edited.setCommandEnabled(true);
            XXLEnderChest.applyEditedConfig(edited);
            test.assertTrue(run(commands, server.createCommandSourceStack(), "enderchest") != 1,
                    "Console ran a player-only command");
            test.assertTrue(run(commands, source, "enderchest") == 1, "Enabled command failed");
            test.assertTrue(player.containerMenu instanceof ChestMenu, "Allowed command did not open a chest");
            test.assertTrue(player.containerMenu.stillValid(player), "New menu rejected");
            edited.setRows(3);
            XXLEnderChest.applyEditedConfig(edited);
            test.assertTrue(!player.containerMenu.stillValid(player), "Reduced rows left menu accessible");

            var file = XXLEnderChest.getPlatform().configDirectory().resolve("xxlenderchest.json");
            Files.writeString(file, "{broken");
            test.assertTrue(run(commands, gamemaster, "xxlenderchest reload") == 0, "Invalid reload succeeded");
            test.assertTrue(XXLEnderChest.getConfig().getRows() == 3, "Failed reload changed rows");
            test.assertTrue(Files.readString(file).equals("{broken"), "Failed reload rewrote config");
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        } finally {
            player.closeContainer();
            server.getPlayerList().remove(player);
            XXLEnderChest.applyEditedConfig(original);
        }
        test.succeed();
    }

    @GameTest
    @SuppressWarnings("removal")
    public void playerPersistence(GameTestHelper test) throws IOException {
        var level = test.getLevel();
        var player = test.makeMockServerPlayerInLevel();
        var file = Files.createTempFile("xxl-player-", ".dat");
        try {
            for (int i = 27; i < 54; i++) {
                player.getEnderChestInventory().setItem(i, new ItemStack(Items.DIAMOND, i - 26));
            }
            var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
            player.saveWithoutId(output);
            NbtIo.writeCompressed(output.buildResult(), file);
            var loaded = new ServerPlayer(level.getServer(), level, player.getGameProfile(), player.clientInformation());
            loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(),
                    NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap())));
            var respawned = new ServerPlayer(level.getServer(), level, player.getGameProfile(), player.clientInformation());
            respawned.restoreFrom(loaded, false);
            for (int i = 27; i < 54; i++) {
                var stack = respawned.getEnderChestInventory().getItem(i);
                test.assertTrue(stack.is(Items.DIAMOND) && stack.getCount() == i - 26, "Lost slot " + i);
            }
        } finally {
            level.getServer().getPlayerList().remove(player);
            Files.deleteIfExists(file);
        }
        test.succeed();
    }

    private static int run(Commands commands, CommandSourceStack source, String command) {
        var result = new AtomicInteger();
        commands.performPrefixedCommand(source.withCallback((success, value) -> {
            if (success) {
                result.set(value);
            }
        }), command);
        return result.get();
    }
}
