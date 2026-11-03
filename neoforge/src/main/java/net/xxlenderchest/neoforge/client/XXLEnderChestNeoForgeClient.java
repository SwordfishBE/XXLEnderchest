package net.xxlenderchest.neoforge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.xxlenderchest.XXLEnderChest;
import net.xxlenderchest.client.XXLConfigScreenFactory;
import org.apache.maven.artifact.versioning.ComparableVersion;

@Mod(value = XXLEnderChest.MOD_ID, dist = Dist.CLIENT)
public final class XXLEnderChestNeoForgeClient {
    public XXLEnderChestNeoForgeClient(ModContainer container) {
        IConfigScreenFactory factory = (mod, parent) -> {
            String installedVersion = ModList.get().getModContainerById("cloth_config")
                    .map(cloth -> cloth.getModInfo().getVersion().toString()).orElse(null);
            return XXLConfigScreenFactory.create(parent, installedVersion,
                    isSupportedVersion(installedVersion), "26.1.154");
        };
        container.registerExtensionPoint(IConfigScreenFactory.class, factory);
    }

    public static boolean isSupportedVersion(String version) {
        return version != null
                && new ComparableVersion(version).compareTo(new ComparableVersion("26.1.154")) >= 0;
    }
}
