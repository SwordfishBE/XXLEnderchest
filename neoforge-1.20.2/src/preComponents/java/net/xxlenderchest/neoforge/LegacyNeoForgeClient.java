package net.xxlenderchest.neoforge;

import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.xxlenderchest.client.XXLConfigScreenFactory;
import org.apache.maven.artifact.versioning.ComparableVersion;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Properties;

final class LegacyNeoForgeClient {
    private static final String MINIMUM = minimumVersion();

    private static String minimumVersion() {
        var properties = new Properties();
        try (var input = Objects.requireNonNull(LegacyNeoForgeClient.class
                .getResourceAsStream("/xxlenderchest-cloth.properties"))) {
            properties.load(input);
            return properties.getProperty("minimum");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static void register() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenFactory.class, () ->
                new ConfigScreenFactory((minecraft, parent) -> {
                    String installed = ModList.get().getModContainerById("cloth_config")
                            .map(mod -> mod.getModInfo().getVersion().toString()).orElse(null);
                    boolean supported = installed != null
                            && new ComparableVersion(installed).compareTo(new ComparableVersion(MINIMUM)) >= 0;
                    return XXLConfigScreenFactory.create(parent, installed, supported, MINIMUM);
                }));
    }

    private LegacyNeoForgeClient() {
    }
}
