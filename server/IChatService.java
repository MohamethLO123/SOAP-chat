package server;

import jakarta.jws.WebMethod;
import jakarta.jws.WebService;

import java.util.List;

@WebService
public interface IChatService {

    @WebMethod
    String postMessage(
        String pseudo,
        String message
    );

    @WebMethod
    List<String> getMessages();

    @WebMethod
    List<String> getMessagesFrom(int fromIndex);
}