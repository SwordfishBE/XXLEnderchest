package net.xxlenderchest.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import net.xxlenderchest.fabric.FabricPlatform;

/**
 * Mod Menu integration entrypoint.
 *
 * <p>Cloth Config is optional. Missing or unsupported versions show a vanilla
 * notice instead of loading the Cloth Config screen.</p>
 */
public class XXLEnderChestModMenuIntegration implements ModMenuApi {
    private static final String MINIMUM = FabricLoader.getInstance().getModContainer("xxlenderchest")
            .orElseThrow().getMetadata().getCustomValue("xxlenderchest:minimum_cloth").getAsObject()
            .get(new FabricPlatform().minecraftVersion()).getAsString();

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            String installedVersion = FabricLoader.getInstance().getModContainer("cloth-config")
                    .map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse(null);
            return XXLConfigScreenFactory.create(parent, installedVersion,
                    isSupportedVersion(installedVersion), MINIMUM);
        };
    }

    public static boolean isSupportedVersion(String version) {
        if (version == null) {
            return false;
        }
        try {
            return VersionPredicate.parse(">=" + MINIMUM).test(Version.parse(version));
        } catch (VersionParsingException e) {
            return false;
        }
    }
}
