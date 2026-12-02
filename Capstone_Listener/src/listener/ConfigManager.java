
package listener;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.UUID;

public class ConfigManager {

    private static final String CONFIG_FOLDER = "config";
    private static final String IDENTITY_FILE = "server_identity.txt";

    public static ServerIdentity loadServerIdentity() throws IOException {
        Path appDirectory = getApplicationDirectory();
        Path configDirectory = appDirectory.resolve(CONFIG_FOLDER);
        Files.createDirectories(configDirectory);
        Path identityPath = configDirectory.resolve(IDENTITY_FILE);
        String serverId;

        if (Files.exists(identityPath)) {
            Properties properties = new Properties();
            try (var reader = Files.newBufferedReader(identityPath, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }

            serverId = properties.getProperty("SERVER_ID", "").trim();
            if (serverId.isBlank()) {
                serverId = UUID.randomUUID().toString();
                saveIdentity(identityPath, serverId);
            }

        } else {
            serverId = UUID.randomUUID().toString();
            saveIdentity(identityPath, serverId);
        }
        return new ServerIdentity(serverId);
    }

    private static void saveIdentity(Path identityPath, String serverId) throws IOException {
        String content = "SERVER_ID=" + serverId;
        Files.writeString(
                identityPath,
                content,
                StandardCharsets.UTF_8
        );
    }

    private static Path getApplicationDirectory() {
        try {
            Path location = Path.of(
                    Main.class.getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI()
            );

            if (Files.isRegularFile(location)) {
                return location.getParent();
            }
        } catch (Exception e) {}
        return Path.of(System.getProperty("user.dir"));
    }
}
