package net.xxlenderchest.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.xxlenderchest.XXLEnderChest;

@Mod(value = XXLEnderChest.MOD_ID, dist = Dist.CLIENT)
public final class XXLEnderChestNeoForgeClient {
    public XXLEnderChestNeoForgeClient() {
        LegacyNeoForgeClient.register();
    }
}
