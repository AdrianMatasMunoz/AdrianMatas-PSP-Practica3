package cat.paucasesnovescifp.netmonitor.server;

import java.io.Closeable;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class UdpBroadcaster implements Closeable {
    public static final UdpBroadcaster instance = new UdpBroadcaster();

    private DatagramSocket broadcaster;

    private UdpBroadcaster() {
        try {
            broadcaster = new DatagramSocket(6000);
        } catch (SocketException ex) {
            broadcaster = null;
            ex.printStackTrace();
        }
    }

    public synchronized void broadcast(String msg, ClientInfo excludeClient) throws IOException {
        byte[] msgBytes = msg.getBytes();

        for(ClientInfo client : ClientRegistry.instance.obtenirCopiaClients()) {
            if(excludeClient != null && excludeClient.address.equals(client.address) && excludeClient.udpPort == client.udpPort) {
                continue;
            }
            broadcaster.send(new DatagramPacket(msgBytes, msgBytes.length, client.address, client.udpPort));
        }

        System.out.println(msg);
    }

    public synchronized void broadcast(String msg) throws IOException {
        broadcast(msg, null);
    }

    @Override
    public void close() {
        broadcaster.close();
    }
}
