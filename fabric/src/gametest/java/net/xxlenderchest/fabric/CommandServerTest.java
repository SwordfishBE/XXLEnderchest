package net.xxlenderchest.fabric;

import io.netty.buffer.Unpooled;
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
    public void commandAccess(GameTestHelper test) {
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
        } finally {
            player.closeContainer();
            server.getPlayerList().remove(player);
            XXLEnderChest.applyEditedConfig(original);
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
