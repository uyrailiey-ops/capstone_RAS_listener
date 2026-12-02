
package listener;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class HandshakeServer implements Runnable {
    private final ServerIdentity identity;
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public HandshakeServer(ServerIdentity identity) {
        this.identity = identity;
    }

    @Override
    public void run() {
        try (ServerSocket listener = new ServerSocket(Protocol.HANDSHAKE_PORT)) {
            serverSocket = listener;

            while (running) {

                try {
                    Socket client = listener.accept();
                    Thread.ofVirtual().start(() -> handleClient(client));
                } catch (Exception e) {}
            }

        } catch (Exception e) {}
    }

    private void handleClient(Socket client) {
        try (client;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(
                             client.getInputStream(),
                             StandardCharsets.UTF_8
                     ));
             PrintWriter writer = new PrintWriter(
                     client.getOutputStream(),
                     true,
                     StandardCharsets.UTF_8
             )) {

            client.setSoTimeout(5000);
            
            String request = reader.readLine();
            if (request == null) {
                return;
            }

            String[] parts = request.split("\\|", -1);
            if (parts.length < 2 || !parts[0].equals(Protocol.HANDSHAKE_REQUEST)) {
                return;
            }

            String knownServerId = parts[1].trim();
            String currentServerId = identity.getServerId();
            String status;

            if (knownServerId.isEmpty()) {
                status = "FIRST_CONTACT";
            } else if (knownServerId.equals(currentServerId)) {
                status = "MATCH";
            } else {
                status = "IDENTITY_CHANGED";
            }

            String response =
                    Protocol.HANDSHAKE_RESPONSE + "|"
                    + identity.getHostname() + "|"
                    + currentServerId + "|"
                    + status;

            writer.println(response);
        } catch (Exception e) {}
    }

    public void stop() {
        running = false;
        try {

            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (Exception e) {}
    }
}
