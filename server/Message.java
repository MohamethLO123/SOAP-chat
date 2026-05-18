package server;

public class Message {

    private String pseudo;
    private String contenu;

    public Message() {}

    public Message(String pseudo, String contenu) {
        this.pseudo = pseudo;
        this.contenu = contenu;
    }

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }
}