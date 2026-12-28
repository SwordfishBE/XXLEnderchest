package net.xxlenderchest.test;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import java.io.IOException;

public final class LegacyStorageTest implements FabricGameTest {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void extraSlotsSurviveStorage(GameTestHelper test) throws IOException {
        LegacyStorageProbe.verify(test.getLevel().getServer());
        test.succeed();
    }
}
