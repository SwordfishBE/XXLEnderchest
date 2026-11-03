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

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            String installedVersion = FabricLoader.getInstance().getModContainer("cloth-config")
                    .map(container -> container.getMetadata().getVersion().getFriendlyString()).orElse(null);
            return XXLConfigScreenFactory.create(parent, installedVersion,
                    isSupportedVersion(installedVersion), "26.4");
        };
    }

    public static boolean isSupportedVersion(String version) {
        if (version == null) {
            return false;
        }
        try {
            return VersionPredicate.parse(">=26.4-").test(Version.parse(version));
        } catch (VersionParsingException e) {
            return false;
        }
    }
}
