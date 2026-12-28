package net.xxlenderchest.legacy;

import net.xxlenderchest.XXLEnderChest;
import net.xxlenderchest.config.XXLConfig;
import net.xxlenderchest.permission.PermissionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.xxlenderchest.GuardedChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
/** Shared opener for the pre-1.21 ender chest block hooks. */
public final class LegacyEnderChestUse {
    private static final Component CONTAINER_TITLE = Component.translatable("container.enderchest");

    private LegacyEnderChestUse() {
    }

    /** Returns null if vanilla should handle the interaction. */
    public static InteractionResult open(Level level, BlockPos pos, Player player) {
        XXLConfig config = XXLEnderChest.getConfig();

        if (!config.isEnabled() || !(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) {
            return null;
        }

        int rows = PermissionHelper.resolveRows(serverPlayer, config);
        if (rows <= 3) {
            return null;
        }

        PlayerEnderChestContainer enderChest = player.getEnderChestInventory();
        if (enderChest == null || !(level.getBlockEntity(pos) instanceof EnderChestBlockEntity enderChestBE)) {
            return null;
        }

        // Check whether a solid block above prevents opening (vanilla parity)
        BlockPos abovePos = pos.above();
        if (level.getBlockState(abovePos).isRedstoneConductor(level, abovePos)) {
            return InteractionResult.SUCCESS;
        }

        if (level instanceof ServerLevel) {
            MenuType<?> menuType = rowsToMenuType(rows);

            // setActiveChest drives the lid animation, same as vanilla
            enderChest.setActiveChest(enderChestBE);
            player.openMenu(new SimpleMenuProvider(
                    (syncId, playerInv, p) -> new GuardedChestMenu(menuType, syncId, playerInv, enderChest, rows, false),
                    CONTAINER_TITLE
            ));
            player.awardStat(Stats.OPEN_ENDERCHEST);
            PiglinAi.angerNearbyPiglins(player, true);
        }

        return InteractionResult.SUCCESS;
    }

    private static MenuType<?> rowsToMenuType(int rows) {
        return switch (rows) {
            case 4  -> MenuType.GENERIC_9x4;
            case 5  -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
    }
}
