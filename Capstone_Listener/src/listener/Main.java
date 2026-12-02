
package listener;

public class Main {

    public static void main(String[] args) {
        try {
            ServerIdentity identity = ConfigManager.loadServerIdentity();
            DiscoveryServer discoveryServer = new DiscoveryServer(identity);
            HandshakeServer handshakeServer = new HandshakeServer(identity);

            Thread discoveryThread = new Thread(
                    discoveryServer,
                    "EyeSee-Discovery-Listener"
            );

            Thread handshakeThread = new Thread(
                    handshakeServer,
                    "EyeSee-Handshake-Listener"
            );

            discoveryThread.start();
            handshakeThread.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                discoveryServer.stop();
                handshakeServer.stop();

            }));

            discoveryThread.join();
            handshakeThread.join();

        } catch (Exception e) {

            System.err.println("Listener startup failed:");
            e.printStackTrace();

        }
    }
}
