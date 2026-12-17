package net.xxlenderchest.fabric;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import net.fabricmc.loader.impl.game.minecraft.McVersionLookup;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MinecraftCompatibilityTest {
    @Test
    void updateCheckerUsesMinecraftIdInsteadOfNormalizedLoaderVersion() {
        SharedConstants.tryDetectVersion();
        assertEquals("26.4", new FabricPlatform().minecraftVersion());
    }

    @ParameterizedTest
    @CsvSource({
            "26.3, false",
            "26.4-snapshot-0, false",
            "26.4-snapshot-5, false",
            "26.4-snapshot-6, false",
            "26.4-snapshot-7, false",
            "26.4-snapshot-8, true",
            "26.4-snapshot-10, true",
            "26.4-pre-1, true",
            "26.4-pre-2, true",
            "26.4-rc-1, true",
            "26.4, true",
            "26.4.1, true",
            "26.4.1-rc-1, true",
            "26.4.2, false",
            "26.4.2-pre-1, false",
            "26.5-snapshot-1, false",
            "26.5, false"
    })
    void supportsOnlySnapshotEightThroughFirstPatch(String version, boolean supported) throws Exception {
        try (var reader = new InputStreamReader(Objects.requireNonNull(
                getClass().getResourceAsStream("/fabric.mod.json")), StandardCharsets.UTF_8)) {
            String range = JsonParser.parseReader(reader).getAsJsonObject()
                    .getAsJsonObject("depends").get("minecraft").getAsString();
            String normalized = McVersionLookup.normalizeVersion(version, McVersionLookup.getRelease(version));
            assertEquals(supported, VersionPredicate.parse(range).test(Version.parse(normalized)), normalized);
        }
    }
}
