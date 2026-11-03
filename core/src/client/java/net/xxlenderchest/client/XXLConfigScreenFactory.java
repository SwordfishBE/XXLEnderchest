package net.xxlenderchest.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.xxlenderchest.XXLEnderChest;

/** Can be loaded without Cloth Config on the classpath. */
public final class XXLConfigScreenFactory {
    private XXLConfigScreenFactory() {
    }

    public static Screen create(Screen parent, String installedVersion, boolean compatible, String minimumVersion) {
        if (installedVersion == null) {
            return notice(parent, "Install Cloth Config " + minimumVersion
                    + " or newer for your Minecraft version to edit the configuration here. "
                    + "You can also edit config/xxlenderchest.json and run /xxlenderchest reload.");
        }
        if (!compatible) {
            return notice(parent, "Installed Cloth Config: " + installedVersion + ". This version is too old or incompatible. "
                    + "This configuration screen requires Cloth Config " + minimumVersion
                    + " or newer for your Minecraft version. Until then, edit config/xxlenderchest.json "
                    + "and run /xxlenderchest reload.");
        }
        return XXLEnderChestClothConfigScreen.create(parent);
    }

    private static Screen notice(Screen parent, String message) {
        return new AlertScreen(() -> Minecraft.getInstance().setScreenAndShow(parent),
                Component.literal(XXLEnderChest.MOD_NAME), Component.literal(message));
    }
}
