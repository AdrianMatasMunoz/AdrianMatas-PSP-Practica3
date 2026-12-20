package cat.paucasesnovescifp.netmonitor.client;

import cat.paucasesnovescifp.netmonitor.util.TcpIO;
import cat.paucasesnovescifp.netmonitor.util.UdpIO;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class TcpClient {
    static final String HOST = "127.0.0.1";
    static final int PORT = 5000;

    public static final Object syncPrintObj = new Object();


    public static void main(String[] args) {
        try(TcpIO tcp = new TcpIO(new Socket(HOST, PORT));
            UdpIO udp = new UdpIO();
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in))) {
            int udpPort = udp.getPort();
            tcp.print("UDPPORT "+udpPort);
            if(tcp.read().equalsIgnoreCase("ERROR")) {
                System.err.println("No s'ha pogut conectar al servidor.");
            } else {
                System.out.println("Benvingut!");
                Thread udpBroadcast = new Thread(new UdpNotificationListener(udp));
                udpBroadcast.start();
                while(udpBroadcast.isAlive()) {
                    synchronized (syncPrintObj) {
                        System.out.println("""
                                COMANDES:
                                - TIME : Torna el temps actual.
                                - ECHO : Envia un missatge a tothom.
                                - COUNT : Torna la quantitat de clients conectats.
                                - BYE : Surt de la sessio actual.
                                - SHUTDOWN : [NOMÉS HOST] Atura el servidor.
                                """);
                        switch (keyboard.readLine().toUpperCase()) {
                            case "ECHO" -> {
                                System.out.print("Missatge: ");
                                String message = keyboard.readLine();
                                tcp.print("ECHO " + message);
                            }
                            case "BYE" -> {
                                // Espera al missatge de "bye" per part del servidor abans de sortir.
                                tcp.read();
                                return;
                            }

                            default -> System.out.println(tcp.read());
                        }
                    }
                }
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
