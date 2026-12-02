
package listener;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class DiscoveryServer implements Runnable {
    private final ServerIdentity identity;
    private volatile boolean running = true;
    private DatagramSocket socket;

    public DiscoveryServer(ServerIdentity identity) {
        this.identity = identity;
    }

    @Override
    public void run() {
        try (DatagramSocket serverSocket = new DatagramSocket(null)) {
            socket = serverSocket;
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new InetSocketAddress(Protocol.DISCOVERY_PORT));
            serverSocket.setBroadcast(true);

            byte[] buffer = new byte[1024];
            while (running) {

                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    serverSocket.receive(packet);

                    String request = new String(
                            packet.getData(),
                            packet.getOffset(),
                            packet.getLength(),
                            StandardCharsets.UTF_8
                    ).trim();

                    if (request.equals(Protocol.DISCOVERY_REQUEST)) {
                        sendResponse(packet);
                    }
                } catch (Exception e) {}
            }

        } catch (Exception e) {}
    }

    private void sendResponse(DatagramPacket request) {
        try {
            String response =
                    Protocol.DISCOVERY_RESPONSE + "|"
                    + identity.getHostname() + "|"
                    + identity.getServerId() + "|"
                    + Protocol.HANDSHAKE_PORT;

            byte[] data = response.getBytes(StandardCharsets.UTF_8);
            DatagramPacket responsePacket =
                    new DatagramPacket(
                            data,
                            data.length,
                            request.getAddress(),
                            request.getPort()
                    );

            socket.send(responsePacket);
        } catch (Exception e) {}
    }

    public void stop() {
        running = false;

        if (socket != null) {
            socket.close();
        }
    }
}
