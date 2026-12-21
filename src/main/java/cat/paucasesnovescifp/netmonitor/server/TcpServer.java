package cat.paucasesnovescifp.netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class TcpServer {
    private static ServerSocket server;
    private static ExecutorService clientPool;
    private static ArrayList<Future<?>> futures;

    public static final int PORT = 5000;

    public static void shutdown() throws IOException {
        server.close();
        clientPool.shutdownNow();
    }

    public static boolean isShutdown() {
        return server.isClosed();
    }

    public static void main(String[] args) {
        futures = new ArrayList<>();
        try {
            server = new ServerSocket(PORT);
            clientPool = Executors.newCachedThreadPool();

            while(!server.isClosed()) {
                Socket client = server.accept();
                futures.add(clientPool.submit(new ClientHandler(client)));
            }
        } catch(SocketException ex) {
            System.out.println("Execució finalitzada.");
            clientPool.shutdownNow();
            for(Future<?> future : futures) {
                future.cancel(true);
            }
        } catch(IOException ex) {
            ex.printStackTrace();
        }
    }
}
