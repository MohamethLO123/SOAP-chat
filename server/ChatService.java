package server;

import jakarta.jws.WebService;

import java.util.ArrayList;
import java.util.List;

@WebService(endpointInterface = "server.IChatService")
public class ChatService implements IChatService {

    private static List<String> messages =
        new ArrayList<>();

    @Override
    public String postMessage(
        String pseudo,
        String message
    ) {

        String msg =
            pseudo + " : " + message;

        messages.add(msg);

        return "Message reçu";
    }

    @Override
    public List<String> getMessages() {
        return messages;
    }

    @Override
    public List<String> getMessagesFrom(int fromIndex) {
        if (fromIndex >= messages.size()) return new ArrayList<>();
        return new ArrayList<>(messages.subList(fromIndex, messages.size()));
    }
}