package net.xxlenderchest.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.xxlenderchest.XXLEnderChest;
import net.xxlenderchest.command.XXLCommand;
import net.xxlenderchest.util.ModrinthUpdateChecker;

public final class XXLEnderChestFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        XXLEnderChest.initialize(new FabricPlatform());
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                XXLCommand.register(dispatcher, Commands.hasPermission(
                        new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER))));
        ServerLifecycleEvents.SERVER_STARTED.register(server -> ModrinthUpdateChecker.checkOnceAsync());
    }
}
