package net.xxlenderchest.legacy;

import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;

public final class LegacyCommandPermissions {
    public static final Predicate<CommandSourceStack> GAMEMASTER = Commands.hasPermission(Commands.LEVEL_GAMEMASTERS);

    private LegacyCommandPermissions() {
    }
}
