package cat.paucasesnovescifp.netmonitor.server;

import java.net.InetAddress;
import java.net.SocketException;

public class ClientInfo {
    public final InetAddress address;
    public final int udpPort;

    public ClientInfo(InetAddress address, int udpPort) throws SocketException {
        if(udpPort < 1024 || udpPort >= 49151) {
            throw new SocketException("El port es invalid.");
        }
        this.address = address;
        this.udpPort = udpPort;
    }
}
