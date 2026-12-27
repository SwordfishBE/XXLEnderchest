package net.xxlenderchest.fabric;

import com.google.gson.JsonParser;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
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
    void updateCheckerUsesMinecraftId() {
        SharedConstants.tryDetectVersion();
        assertEquals("1.21.1", new FabricPlatform().minecraftVersion());
    }

    @ParameterizedTest
    @CsvSource({
            "1.21, false",
            "1.21.1-rc.1, false",
            "1.21.1, true",
            "1.21.2, false",
            "1.21.11, false"
    })
    void supportsOnlyMinecraft1211(String version, boolean supported) throws Exception {
        try (var reader = new InputStreamReader(Objects.requireNonNull(
                getClass().getResourceAsStream("/fabric.mod.json")), StandardCharsets.UTF_8)) {
            String range = JsonParser.parseReader(reader).getAsJsonObject()
                    .getAsJsonObject("depends").get("minecraft").getAsString();
            assertEquals(supported, VersionPredicate.parse(range).test(Version.parse(version)), version);
        }
    }
}
