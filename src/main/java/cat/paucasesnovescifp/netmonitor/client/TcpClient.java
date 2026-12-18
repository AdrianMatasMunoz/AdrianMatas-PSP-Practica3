package cat.paucasesnovescifp.netmonitor.client;

import cat.paucasesnovescifp.netmonitor.util.TcpIO;
import cat.paucasesnovescifp.netmonitor.util.UdpIO;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class TcpClient {
    static final String HOST = "127.0.0.1:5000";
    static final int PORT = 5000;

    static void main() {
        try(TcpIO tcp = new TcpIO(new Socket(HOST, PORT));
            UdpIO udp = new UdpIO();
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in))) {

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
