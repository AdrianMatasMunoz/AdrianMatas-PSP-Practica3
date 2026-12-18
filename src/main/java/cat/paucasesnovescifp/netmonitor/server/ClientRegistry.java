package cat.paucasesnovescifp.netmonitor.server;

import java.util.ArrayList;
import java.util.List;

public class ClientRegistry {
    public static final ClientRegistry instance = new ClientRegistry();

    private final List<ClientInfo> register;

    private ClientRegistry() {
        register = new ArrayList<>();
    }

    public synchronized void registrarClient(ClientInfo info) {
        if(!register.contains(info)) {
            register.add(info);
        }
    }

    public synchronized void eliminarClient(ClientInfo info) {
        register.remove(info);
    }

    public synchronized int getTotalClients() {
        return register.size();
    }

    public synchronized ArrayList<ClientInfo> obtenirCopiaClients() {
        return new ArrayList<>(register);
    }
}
