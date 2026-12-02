
package listener;

public final class Protocol {
    private Protocol() {}
    public static final int DISCOVERY_PORT = 45821;
    public static final int HANDSHAKE_PORT = 45822;
    public static final String DISCOVERY_REQUEST = "DISCOVER_EYESEE_SERVER";
    public static final String DISCOVERY_RESPONSE = "EYESEE_SERVER";
    public static final String HANDSHAKE_REQUEST = "HANDSHAKE";
    public static final String HANDSHAKE_RESPONSE = "SERVER";
}
