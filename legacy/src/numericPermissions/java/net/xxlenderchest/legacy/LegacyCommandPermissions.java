package net.xxlenderchest.legacy;

import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;

public final class LegacyCommandPermissions {
    public static final Predicate<CommandSourceStack> GAMEMASTER = source -> source.hasPermission(2);

    private LegacyCommandPermissions() {
    }
}
