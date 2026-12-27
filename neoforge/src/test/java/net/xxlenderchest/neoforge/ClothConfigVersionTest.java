package net.xxlenderchest.neoforge;

import net.xxlenderchest.neoforge.client.XXLEnderChestNeoForgeClient;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClothConfigVersionTest {
    @ParameterizedTest
    @CsvSource({
            ", false",
            "15.0.139, false",
            "15.0.140-alpha.1, false",
            "15.0.140, true",
            "15.0.141, true",
            "15.0.166, true",
            "unknown, false"
    })
    void supportsOnlyKnownMinimumOrNewer(String version, boolean compatible) {
        assertEquals(compatible, XXLEnderChestNeoForgeClient.isSupportedVersion(version));
    }
}
