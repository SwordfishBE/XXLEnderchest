package net.xxlenderchest.neoforge;

import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.xxlenderchest.XXLEnderChest;
import net.xxlenderchest.command.XXLCommand;
import net.xxlenderchest.util.ModrinthUpdateChecker;

@Mod(XXLEnderChest.MOD_ID)
public final class XXLEnderChestNeoForge {
    public XXLEnderChestNeoForge() {
        XXLEnderChest.initialize(new NeoForgePlatform());
        NeoForge.EVENT_BUS.addListener(XXLEnderChestNeoForge::registerCommands);
        NeoForge.EVENT_BUS.addListener(XXLEnderChestNeoForge::serverStarted);
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        XXLCommand.register(event.getDispatcher(), Commands.hasPermission(
                new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)));
    }

    private static void serverStarted(ServerStartedEvent event) {
        ModrinthUpdateChecker.checkOnceAsync();
    }
}
