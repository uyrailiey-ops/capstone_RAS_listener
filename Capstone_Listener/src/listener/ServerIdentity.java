
package listener;

import java.net.InetAddress;

public class ServerIdentity {

    private final String hostname;
    private final String serverId;

    public ServerIdentity(String serverId) {

        this.serverId = serverId;
        this.hostname = resolveHostname();

    }

    private String resolveHostname() {

        // Windows hostname
        String computerName = System.getenv("COMPUTERNAME");

        if (computerName != null && !computerName.isBlank()) {
            return computerName.trim();
        }

        // Fallback
        try {

            return InetAddress.getLocalHost().getHostName();

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to resolve server hostname.", e
            );

        }
    }

    public String getHostname() {
        return hostname;
    }

    public String getServerId() {
        return serverId;
    }
}
