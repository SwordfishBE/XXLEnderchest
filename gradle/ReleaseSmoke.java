import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

/** Run outside Gradle's classpath so only the shipped mod can satisfy these checks. */
public class ReleaseSmoke {
    public static void main(String[] args) throws Exception {
        Path dir = Path.of(args[0]);
        try (var files = Files.list(dir)) {
            require(files.filter(f -> f.toString().endsWith(".jar")).count() == args.length - 2,
                    "Unexpected release count");
        }
        Path config = Files.createTempFile("xxl-release-", ".json");
        try {
            Files.writeString(config, "{\"rows\": 9, // clamp\n\"useLuckPerms\": true}");
            for (String target : Arrays.copyOfRange(args, 2, args.length)) {
                String[] parts = target.split(":");
                var versions = List.of(parts[1].split(","));
                String label = versions.size() > 1 ? versions.getFirst() + "-" + versions.getLast() : parts[1];
                String suffix = label.equals("current") ? "" : label + "-";
                var path = dir.resolve("xxlenderchest-" + parts[0] + "-" + suffix + args[1] + ".jar");
                try (var jar = new JarFile(path.toFile())) {
                    verifyMetadata(jar, parts[0], args[1], versions);
                    verifyConfig(path, config);
                }
                System.out.println("Release smoke passed: " + path.getFileName());
            }
        } finally {
            Files.deleteIfExists(config);
        }
    }

    private static String read(JarFile jar, String name) throws IOException {
        var entry = jar.getJarEntry(name);
        require(entry != null, jar.getName() + ": missing " + name);
        try (var input = jar.getInputStream(entry)) {
            return new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private static void verifyMetadata(JarFile jar, String loader, String version, List<String> targets)
            throws IOException {
        boolean current = targets.getFirst().equals("current");
        require(jar.stream().noneMatch(e -> e.getName().startsWith("net/xxlenderchest/test/")), jar.getName());
        var mixins = read(jar, "xxlenderchest.mixins.json");
        for (String mixin : List.of("PlayerEnderChestContainerMixin", "EnderChestBlockMixin")) {
            require(mixins.contains(mixin) && jar.getEntry("net/xxlenderchest/mixin/" + mixin + ".class") != null,
                    jar.getName() + ": missing " + mixin);
        }
        require(jar.getEntry("net/xxlenderchest/GuardedChestMenu.class") != null, jar.getName());
        if (loader.equals("fabric")) {
            var json = JsonParser.parseString(read(jar, "fabric.mod.json")).getAsJsonObject();
            require(json.get("version").getAsString().equals(version), jar.getName());
            var mc = json.getAsJsonObject("depends").get("minecraft");
            if (current) {
                require(mc.getAsString().equals(">=26.4-alpha.8 <=26.4.1"), jar.getName());
            } else {
                require(mc.getAsJsonArray().asList().stream().map(v -> v.getAsString()).toList().equals(targets),
                        jar.getName());
                var cloth = json.getAsJsonObject("custom").getAsJsonObject("xxlenderchest:minimum_cloth");
                require(cloth.keySet().containsAll(targets), jar.getName());
            }
        } else {
            String metadata = targets.getFirst().matches("1\\.20\\.[234]") ? "mods.toml" : "neoforge.mods.toml";
            String toml = read(jar, "META-INF/" + metadata);
            String range = current ? "[26.4,26.4.1]" : targets.stream().map(v -> "[" + v + "]")
                    .collect(Collectors.joining(","));
            require(toml.contains("version=\"" + version + "\"") && toml.contains("versionRange=\"" + range + "\""),
                    jar.getName());
        }
    }

    private static void verifyConfig(Path path, Path file) throws Exception {
        try (var loader = new URLClassLoader(new URL[]{path.toUri().toURL()})) {
            var type = loader.loadClass("net.xxlenderchest.config.XXLConfigManager");
            var constructor = type.getDeclaredConstructor(Path.class);
            constructor.setAccessible(true);
            var manager = constructor.newInstance(file);
            var config = ((Optional<?>) type.getMethod("readExisting").invoke(manager)).orElseThrow();
            require(config.getClass().getMethod("getRows").invoke(config).equals(6)
                    && config.getClass().getMethod("isUseLuckPerms").invoke(config).equals(true), path.toString());
        }
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new IllegalStateException(message);
    }
}
