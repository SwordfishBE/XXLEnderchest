package net.xxlenderchest;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.xxlenderchest.config.XXLConfig;
import net.xxlenderchest.permission.PermissionHelper;

public final class GuardedChestMenu extends ChestMenu {
    private final int rows;
    private final boolean command;
    private XXLConfig checked;
    private int lastCheck;

    public GuardedChestMenu(MenuType<?> type, int id, Inventory inventory,
                            PlayerEnderChestContainer chest, int rows, boolean command) {
        super(type, id, inventory, chest, rows);
        this.rows = rows;
        this.command = command;
    }

    @Override
    public boolean stillValid(Player player) {
        if (!super.stillValid(player)) {
            return false;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return true;
        }
        XXLConfig config = XXLEnderChest.getConfig();
        // A changed snapshot invalidates the cache immediately. Poll dynamic nodes once per second.
        if (checked != config || (config.isUseLuckPerms() && player.tickCount - lastCheck >= 20)) {
            if (!PermissionHelper.canKeepOpen(serverPlayer, config, rows, command)) {
                return false;
            }
            checked = config;
            lastCheck = player.tickCount;
        }
        return true;
    }
}
