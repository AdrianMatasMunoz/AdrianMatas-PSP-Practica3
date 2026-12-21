package cat.paucasesnovescifp.netmonitor.client;

import cat.paucasesnovescifp.netmonitor.util.TcpIO;
import cat.paucasesnovescifp.netmonitor.util.UdpIO;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketException;
import java.util.LinkedList;
import java.util.Queue;

public class TcpClient {
    static final String HOST = "127.0.0.1";
    static final int PORT = 5000;
    public static final Queue<String> pendingBroadcasts = new LinkedList<>();

    public static void flushBroadcasts() {
        while(!pendingBroadcasts.isEmpty()) {
            System.out.println(pendingBroadcasts.poll());
        }
    }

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
                    flushBroadcasts();
                    System.out.println("""
                            COMANDES:
                            - TIME : Torna el temps actual.
                            - ECHO : Envia un missatge a tothom.
                            - COUNT : Torna la quantitat de clients conectats.
                            - BYE : Surt de la sessio actual.
                            - SHUTDOWN : [NOMÉS HOST] Atura el servidor.
                            """);

                    System.out.print("> ");
                    String command = keyboard.readLine().toUpperCase();
                    String response = null;
                    switch (command) {
                        case "ECHO" -> {
                            System.out.print("Missatge: ");
                            String message = keyboard.readLine();
                            tcp.print("ECHO " + message);
                            System.out.println(response = tcp.read()); // OK
                        }
                        case "BYE" -> {
                            // Espera al missatge de "bye" per part del servidor abans de sortir.
                            tcp.print("BYE");
                            tcp.read();
                            return;
                        }

                        default -> {
                            tcp.print(command);
                            response = tcp.read();
                            if(response != null)
                                System.out.println(response);
                        }
                    }

                    if(response == null) {
                        return;
                    }
                }
            }

        } catch (SocketException ex) {
            // Bye
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
