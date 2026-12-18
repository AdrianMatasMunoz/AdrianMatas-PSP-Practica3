package cat.paucasesnovescifp.netmonitor.server;

import cat.paucasesnovescifp.netmonitor.util.TcpIO;
import cat.paucasesnovescifp.netmonitor.util.UdpIO;

import java.io.IOException;
import java.net.Socket;
import java.time.LocalTime;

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
            while(!shouldClose) {
                String cmd = tcp.read();
                String[] args = cmd.split(" ");
                if (udp == null && args[0].equalsIgnoreCase("UDPPORT")) {
                    try {
                        int udpPort = Integer.parseInt(args[1]);
                        if (udpPort < 1024 || udpPort > 49151) {
                            tcp.print("El port ha d'estar entre 1024 i 49151.");
                        } else {
                            udp = new UdpIO(tcp.socket.getInetAddress(), udpPort);
                            selfInfo = new ClientInfo(tcp.socket.getInetAddress(), udpPort);
                            ClientRegistry.instance.registrarClient(selfInfo);

                            UdpBroadcaster.instance.broadcast("NEW_CLIENT|" + tcp.getIP() + " s'ha connectat");
                            UdpBroadcaster.instance.broadcast("TOTAL|Actualment hi ha " + ClientRegistry.instance.getTotalClients() + " clients connectats");
                        }
                    } catch (NumberFormatException e) {
                        tcp.print("El port UDP ha de ser un valor numeric.");
                    }
                } else {
                    switch (args[0].toUpperCase()) {
                        case "TIME":
                            tcp.print(LocalTime.now().toString());
                            break;

                        case "ECHO":
                            String msg = cmd.substring(args[0].length() + 1);
                            tcp.print("OK");
                            UdpBroadcaster.instance.broadcast("MSG|" + tcp.getIP() + ": " + msg, selfInfo);
                            break;

                        case "COUNT":
                            tcp.print("CLIENTS|" + ClientRegistry.instance.getTotalClients());
                            break;

                        case "BYE":
                            tcp.print("BYE");
                            shouldClose = true;
                            break;

                        case "SHUTDOWN":
                            if(tcp.socket.getInetAddress().isLoopbackAddress()) {
                                UdpBroadcaster.instance.broadcast("SERVER_DOWN|El servidor s'apaga.");
                                TcpServer.shutdown();
                            } else {
                                tcp.print("ERROR|Permís denegat");
                            }
                            break;
                    }
                }
            }
        } catch(IOException ex) {
            ex.printStackTrace();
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
