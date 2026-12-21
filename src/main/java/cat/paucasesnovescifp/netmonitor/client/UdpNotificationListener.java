package cat.paucasesnovescifp.netmonitor.client;

import cat.paucasesnovescifp.netmonitor.util.UdpIO;

import java.io.IOException;
import java.net.SocketException;

public class UdpNotificationListener implements Runnable {
    private UdpIO udp;

    public UdpNotificationListener(UdpIO udp) {
        this.udp = udp;
    }

    @Override
    public void run() {
        try {
            while (!udp.isClosed()) {
                String announcement = udp.read();
                System.out.println("\n[ALERTA UDP] " + announcement);
            }
        } catch(SocketException ex) {
            System.out.println("S'ha sortit de la sessió.");
        } catch(IOException ex) {
            ex.printStackTrace();
        }
    }
}
