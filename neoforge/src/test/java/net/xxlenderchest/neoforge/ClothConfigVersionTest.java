package net.xxlenderchest.neoforge;

import net.xxlenderchest.neoforge.client.XXLEnderChestNeoForgeClient;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClothConfigVersionTest {
    @ParameterizedTest
    @CsvSource({
            ", false",
            "26.1.153, false",
            "26.1.154-alpha.1, false",
            "26.1.154, false",
            "26.3.172, false",
            "26.4.172, false",
            "26.4.173, true",
            "unknown, false"
    })
    void supportsOnlyKnownMinimumOrNewer(String version, boolean compatible) {
        assertEquals(compatible, XXLEnderChestNeoForgeClient.isSupportedVersion(version));
    }
}
