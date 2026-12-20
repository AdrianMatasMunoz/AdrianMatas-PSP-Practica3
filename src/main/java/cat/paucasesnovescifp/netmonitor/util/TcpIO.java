package cat.paucasesnovescifp.netmonitor.util;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;

// Classe d'utilitat per simplificar sockets
public class TcpIO implements Closeable {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public TcpIO(Socket socket) throws NullPointerException, IOException {
        if(socket == null) {
            throw new NullPointerException("El socket no pot ser null.");
        }

        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
        this.out = new PrintWriter(this.socket.getOutputStream(), true);
    }

    public void print(String msg) {
        out.println(msg);
    }

    public String read() throws IOException {
        return in.readLine();
    }

    public InetAddress getAddress() {
        return socket.getInetAddress();
    }

    public String getIP() {
        return getAddress().getHostAddress();
    }

    @Override
    public void close() throws IOException {
        out.close();
        in.close();
        socket.close();
    }

    public boolean isClosed() {
        return socket.isClosed();
    }
}
