package server;

import jakarta.xml.ws.Endpoint;

public class ChatPublisher {

    public static void main(String[] args) {

        Endpoint.publish(
            "http://localhost:8080/chat",
            new ChatService()
        );

        System.out.println(
            "✅ Service SOAP démarré"
        );

        System.out.println(
            "WSDL : http://localhost:8080/chat?wsdl"
        );
    }
}