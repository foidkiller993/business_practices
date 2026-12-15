package ru.edu.pr08;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClientRepository {
    private final Map<String, Client> byInn = new LinkedHashMap<>();

    public void save(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("client is null");
        }
        byInn.put(client.inn(), client);
    }

    public Client findByInn(String inn) {
        return byInn.get(inn);
    }

    public int size() {
        return byInn.size();
    }

    public List<Client> findAll() {
        return List.copyOf(byInn.values());
    }
}
