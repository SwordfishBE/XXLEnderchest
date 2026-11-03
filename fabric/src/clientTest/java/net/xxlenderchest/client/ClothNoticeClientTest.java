package net.xxlenderchest.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.xxlenderchest.XXLEnderChest;

/** No Cloth imports: this test must also run with Cloth absent from the classpath. */
public final class ClothNoticeClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        var parent = context.computeOnClient(client -> new TitleScreen());
        context.runOnClient(client -> {
            assertVersion(null, false);
            assertVersion("26.1.154", false);
            assertVersion("26.3.999", false);
            assertVersion("26.4.0", true);
            assertVersion("26.4-alpha.1", true);
            assertVersion("unknown", false);

            var screen = new XXLEnderChestModMenuIntegration().getModConfigScreenFactory().create(parent);
            if (!(screen instanceof AlertScreen notice)) {
                throw new AssertionError("Missing or outdated Cloth Config must show a notice.");
            }
            String message = notice.getNarrationMessage().getString();
            if (!message.contains("config/xxlenderchest.json") || !message.contains("/xxlenderchest reload")) {
                throw new AssertionError("Notice must explain the manual configuration fallback.");
            }
            var cloth = FabricLoader.getInstance().getModContainer("cloth-config");
            if (cloth.isPresent()) {
                String installed = cloth.get().getMetadata().getVersion().getFriendlyString();
                if (!message.contains(installed) || !message.contains("too old")) {
                    throw new AssertionError("Notice must explain the installed version is unsupported.");
                }
            } else if (!message.contains("Install Cloth Config")) {
                throw new AssertionError("Missing Cloth Config must show installation instructions.");
            }
            client.setScreenAndShow(screen);
        });
        context.waitTicks(3);
        context.clickScreenButton("gui.back");
        context.runOnClient(client -> {
            if (client.gui.screen() != parent) {
                throw new AssertionError("Back must return to the parent screen.");
            }
        });
        XXLEnderChest.LOGGER.info("Cloth notice client regression passed: {}",
                FabricLoader.getInstance().isModLoaded("cloth-config") ? "outdated Cloth Config" : "missing Cloth Config");
    }

    private static void assertVersion(String version, boolean expected) {
        if (XXLEnderChestModMenuIntegration.isSupportedVersion(version) != expected) {
            throw new AssertionError("Incorrect compatibility result for Cloth Config " + version);
        }
    }
}
