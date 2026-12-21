package cat.paucasesnovescifp.netmonitor.server;

import cat.paucasesnovescifp.netmonitor.util.TcpIO;
import cat.paucasesnovescifp.netmonitor.util.UdpIO;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClientHandler implements Runnable {
    private final TcpIO tcp;
    private UdpIO udp = null;
    private boolean shouldClose;
    private ClientInfo selfInfo = null;

    public ClientHandler(Socket clientSocket) throws NullPointerException, IOException {
        if(clientSocket == null) {
            throw new NullPointerException("El Socket del client no pot ser null.");
        }

        tcp = new TcpIO(clientSocket);
        shouldClose = false;
    }

    @Override
    public void run() {
        try(tcp) {
            while(!shouldClose && !TcpServer.isShutdown()) {
                String cmd = tcp.read();
                String[] args = cmd.split(" ");
                if (udp == null && args[0].equalsIgnoreCase("UDPPORT")) {
                    try {
                        int udpPort = Integer.parseInt(args[1]);
                        if (udpPort < 0 || udpPort > 65535) {
                            System.out.println(udpPort);
                            tcp.print("ERROR");
                            shouldClose = true;
                        } else {
                            udp = new UdpIO();
                            udp.setDestination(tcp.getAddress(), udpPort);
                            selfInfo = new ClientInfo(tcp.getAddress(), udpPort);
                            ClientRegistry.instance.registrarClient(selfInfo);

                            tcp.print("SUCCESS");
                            UdpBroadcaster.instance.broadcast("NEW_CLIENT|" + tcp.getIP() + " s'ha connectat");
                            UdpBroadcaster.instance.broadcast("TOTAL|Actualment hi ha " + ClientRegistry.instance.getTotalClients() + " clients connectats");
                        }
                    } catch (NumberFormatException e) {
                        tcp.print("ERROR");
                        shouldClose = true;
                    }
                } else {
                    switch (args[0].toUpperCase()) {
                        case "TIME" -> {
                            tcp.print(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
                        }

                        case "ECHO" -> {
                            String msg = cmd.substring(args[0].length() + 1);
                            tcp.print("OK");
                            UdpBroadcaster.instance.broadcast("MSG|" + tcp.getIP() + ": " + msg, selfInfo);
                        }

                        case "COUNT" -> tcp.print("CLIENTS|" + ClientRegistry.instance.getTotalClients());

                        case "BYE" -> {
                            tcp.print("BYE");
                            shouldClose = true;
                        }

                        case "SHUTDOWN" -> {
                            if (tcp.getAddress().isLoopbackAddress()) {
                                UdpBroadcaster.instance.broadcast("SERVER_DOWN|El servidor s'apaga.");
                                TcpServer.shutdown();
                            } else {
                                tcp.print("ERROR|Permís denegat");
                            }
                        }

                        default -> tcp.print("COMANDA DESCONEGUDA");
                    }
                }
            }
        } catch(IOException ex) {
            //ex.printStackTrace();
        } finally {
            if(udp != null) {
                ClientRegistry.instance.eliminarClient(selfInfo);
                try {
                    UdpBroadcaster.instance.broadcast("CLIENT_LEFT|"+udp.getIP()+" s'ha desconnectat.");
                    UdpBroadcaster.instance.broadcast("TOTAL|Actualment hi ha "+ClientRegistry.instance.getTotalClients()+" clients connectats");
                } catch (IOException e) {
                    // No s'ha pogut enviar el missatge de sortida.
                }
                udp.close();
            }
        }
    }
}
