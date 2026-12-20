package cat.paucasesnovescifp.netmonitor.util;

import java.io.Closeable;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

public class UdpIO implements Closeable {
    private final DatagramSocket socket;
    private InetAddress destinationAddress = null;
    private Integer destinationPort = null;

    public UdpIO(Integer port) throws SocketException {
        this.socket = (port == null)
                ? new DatagramSocket()
                : new DatagramSocket(port);
    }

    public UdpIO() throws SocketException {
        this.socket = new DatagramSocket();
    }

    public void print(String msg) throws NullPointerException, IOException {
        if(destinationAddress == null || destinationPort == null) {
            throw new NullPointerException("No hi ha destinatari definit.");
        }

        byte[] msgBytes = msg.getBytes();
        socket.send(new DatagramPacket(msgBytes, msgBytes.length, destinationAddress, destinationPort));
    }

    public String read() throws IOException {
        byte[] msgBytes = new byte[1024];
        DatagramPacket msgPacket = new DatagramPacket(msgBytes, msgBytes.length);
        socket.receive(msgPacket);
        return new String(msgPacket.getData(), 0, msgPacket.getLength());
    }

    public InetAddress getDestinationAddress() {
        return destinationAddress;
    }

    public Integer getDestinationPort() {
        return destinationPort;
    }

    public void setDestination(InetAddress address, Integer port) {
        destinationAddress = address;
        destinationPort = port;
    }

    public void setDestination() {
        setDestination(null, null);
    }

    public String getIP() {
        return socket.getLocalAddress().getHostAddress();
    }
    public int getPort() {
        return socket.getLocalPort();
    }

    public void setSoTimeout(int timeout) throws SocketException {
        socket.setSoTimeout(timeout);
    }

    @Override
    public void close() {
        socket.close();
    }

    public boolean isClosed() {
        return socket.isClosed();
    }
}
