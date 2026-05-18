package client;

import server.IChatService;

import jakarta.xml.ws.Service;

import javax.xml.namespace.QName;
import java.net.URL;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

public class ChatClient {

    public static void main(String[] args) {

        try {
            URL url = new URL("http://localhost:8080/chat?wsdl");
            QName qname = new QName("http://server/", "ChatServiceService");
            Service service = Service.create(url, qname);
            IChatService chat = service.getPort(IChatService.class);

            Scanner sc = new Scanner(System.in);
            System.out.print("Pseudo : ");
            String pseudo = sc.nextLine();

            AtomicInteger lastIndex = new AtomicInteger(0);

            // Thread de polling : récupère les nouveaux messages toutes les secondes
            Thread poller = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        List<String> newMessages = chat.getMessagesFrom(lastIndex.get());
                        if (!newMessages.isEmpty()) {
                            System.out.println();
                            for (String m : newMessages) {
                                System.out.println(m);
                            }
                            lastIndex.addAndGet(newMessages.size());
                            System.out.print("> ");
                        }
                        Thread.sleep(1000);
                    } catch (Exception e) {
                        break;
                    }
                }
            });
            poller.setDaemon(true);
            poller.start();

            System.out.println("Chat démarré. Tapez vos messages :");
            System.out.print("> ");

            while (true) {
                String msg = sc.nextLine();
                if (!msg.isEmpty()) {
                    chat.postMessage(pseudo, msg);
                }
                System.out.print("> ");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
