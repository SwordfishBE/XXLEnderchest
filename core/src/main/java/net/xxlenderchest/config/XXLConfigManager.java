package net.xxlenderchest.config;

import net.xxlenderchest.XXLEnderChest;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonReader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.Optional;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;

/**
 * Manages reading and writing the {@link XXLConfig} JSON file.
 *
 * The config file is located at {@code <game_dir>/config/xxlenderchest.json}.
 * If the file does not exist it is created with sensible defaults plus inline comments
 * that explain each option.
 */
public class XXLConfigManager {

    private static final String CONFIG_FILE_NAME = "xxlenderchest.json";

    /** Pretty-printing Gson instance (bundled with Minecraft/Fabric). */
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final Path configPath;

    public XXLConfigManager() {
        this(XXLEnderChest.getPlatform()
                .configDirectory()
                .resolve(CONFIG_FILE_NAME));
    }

    XXLConfigManager(Path configPath) {
        this.configPath = configPath;
    }

    public XXLConfig load() {
        if (Files.notExists(configPath, LinkOption.NOFOLLOW_LINKS)) {
            XXLConfig defaults = new XXLConfig();
            if (save(defaults)) {
                return defaults;
            }
        }
        return readExisting().orElseGet(() -> {
            XXLConfig safe = new XXLConfig();
            safe.setRows(3);
            return safe;
        });
    }

    public Optional<XXLConfig> readExisting() {
        try (Reader reader = Files.newBufferedReader(configPath)) {
            JsonReader json = new JsonReader(reader);
            json.setLenient(true); // Generated files include inline comments.
            JsonObject object = GSON.fromJson(json, JsonObject.class);
            if (object == null || (!object.has("rows") && !object.has("useLuckPerms")
                    && !object.has("enabled") && !object.has("commandEnabled"))
                    || json.peek() != JsonToken.END_DOCUMENT) {
                throw new JsonParseException("Expected one non-empty configuration object");
            }
            for (String key : new String[]{"enabled", "useLuckPerms", "commandEnabled"}) {
                if (object.has(key) && !object.getAsJsonPrimitive(key).isBoolean()) {
                    throw new JsonParseException("Expected boolean for " + key);
                }
            }
            if (object.has("rows") && !object.getAsJsonPrimitive("rows").isNumber()) {
                throw new JsonParseException("Expected numeric rows");
            }
            XXLConfig config = GSON.fromJson(object, XXLConfig.class);
            config.validate();
            return Optional.of(config);
        } catch (IOException | RuntimeException e) {
            XXLEnderChest.LOGGER.error("Could not read {}; leaving the file untouched.", configPath, e);
            return Optional.empty();
        }
    }

    /**
     * Saves the given config to disk.
     *
     * @param config the config to save
     * @return {@code true} when the config was written successfully
     */
    public boolean save(XXLConfig config) {
        Path temporaryPath = null;
        try {
            // Replace the link's target, never the symbolic link itself.
            Path destination = Files.isSymbolicLink(configPath)
                    ? configPath.toRealPath() : configPath.toAbsolutePath();
            Files.createDirectories(destination.getParent());
            temporaryPath = Files.createTempFile(destination.getParent(), CONFIG_FILE_NAME, ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporaryPath)) {
                writer.write(buildConfigFileContents(config));
            }
            preserveAccessPermissions(destination, temporaryPath);
            Files.move(temporaryPath, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            XXLEnderChest.LOGGER.debug("{} Config saved to {}", XXLEnderChest.getLogPrefix(), configPath);
            return true;
        } catch (IOException e) {
            XXLEnderChest.LOGGER.error("{} Failed to save config file.", XXLEnderChest.getLogPrefix(), e);
            return false;
        } finally {
            if (temporaryPath != null) {
                try {
                    Files.deleteIfExists(temporaryPath);
                } catch (IOException e) {
                    XXLEnderChest.LOGGER.warn("{} Failed to remove temporary config file {}.",
                            XXLEnderChest.getLogPrefix(), temporaryPath, e);
                }
            }
        }
    }

    private static void preserveAccessPermissions(Path original, Path replacement) throws IOException {
        if (!Files.exists(original)) {
            return;
        }

        var posix = Files.getFileAttributeView(original, PosixFileAttributeView.class);
        if (posix != null) {
            var attributes = posix.readAttributes();
            var replacementView = Files.getFileAttributeView(replacement, PosixFileAttributeView.class);
            var replacementAttributes = replacementView.readAttributes();
            if (!attributes.owner().equals(replacementAttributes.owner())) {
                replacementView.setOwner(attributes.owner());
            }
            if (!attributes.group().equals(replacementAttributes.group())) {
                replacementView.setGroup(attributes.group());
            }
            replacementView.setPermissions(attributes.permissions());
        }

        var acl = Files.getFileAttributeView(original, AclFileAttributeView.class);
        if (acl != null) {
            var replacementView = Files.getFileAttributeView(replacement, AclFileAttributeView.class);
            if (!acl.getOwner().equals(replacementView.getOwner())) {
                replacementView.setOwner(acl.getOwner());
            }
            replacementView.setAcl(acl.getAcl());
        }
    }

    private String buildConfigFileContents(XXLConfig config) {
        return """
                {
                  "enabled": %s, // When false, the mod stays inactive and the ender chest remains vanilla.
                  "useLuckPerms": %s, // When true, XXL Enderchest checks LuckPerms row nodes if LuckPerms is installed.
                  "rows": %d, // Fallback row count from 3 to 6. Used when LuckPerms mode is off, or when LuckPerms is missing.
                  "commandEnabled": %s // Enables the /enderchest command. With LuckPerms mode on, players also need xxlenderchest.command.enderchest.
                }
                """.formatted(
                config.isEnabled(),
                config.isUseLuckPerms(),
                config.getRows(),
                config.isCommandEnabled()
        );
    }
}
