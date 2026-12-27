package net.xxlenderchest.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

/**
 * Mod Menu integration entrypoint.
 *
 * <p>Cloth Config is optional. Missing or unsupported versions show a vanilla
 * notice instead of loading the Cloth Config screen.</p>
 */
public class XXLEnderChestModMenuIntegration implements ModMenuApi {
    private static final String MINIMUM_CLOTH_VERSION = "15.0.140";

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            String installedVersion = FabricLoader.getInstance().getModContainer("cloth-config")
                    .map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse(null);
            return XXLConfigScreenFactory.create(parent, installedVersion,
                    isSupportedVersion(installedVersion), MINIMUM_CLOTH_VERSION);
        };
    }

    public static boolean isSupportedVersion(String version) {
        if (version == null) {
            return false;
        }
        try {
            return VersionPredicate.parse(">=" + MINIMUM_CLOTH_VERSION).test(Version.parse(version));
        } catch (VersionParsingException e) {
            return false;
        }
    }
}
