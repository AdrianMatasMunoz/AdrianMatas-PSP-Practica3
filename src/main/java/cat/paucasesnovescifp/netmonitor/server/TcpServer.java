package cat.paucasesnovescifp.netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpServer {
    private static ServerSocket server;
    private static ExecutorService clientPool;
    public static final int PORT = 5000;

    public static void shutdown() throws IOException {
        clientPool.close();
        server.close();
    }

    public static void main(String[] args) {
        try {
            server = new ServerSocket(PORT);
            clientPool = Executors.newCachedThreadPool();

            while(true) {
                Socket client = server.accept();
                clientPool.submit(new ClientHandler(client));
            }
        } catch(SocketException ex) {
            System.out.println("Execució finalitzada.");
        } catch(IOException ex) {
            ex.printStackTrace();
        }
    }
}
