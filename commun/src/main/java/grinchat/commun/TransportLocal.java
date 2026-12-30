package grinchat.commun;

// Consumer : l'action à faire sur un message
import java.util.function.Consumer;

//la connexion d'un client au faux réseau
public class TransportLocal implements Transport {

    private String pseudo;
    private String groupe;
    private ReseauLocal reseau;
    private Consumer<Message> traitant = m -> { };

    public TransportLocal(String pseudo, String groupe, ReseauLocal reseau) {
        this.pseudo = pseudo;
        this.groupe = groupe;
        this.reseau = reseau;
        reseau.connecter(this);
    }

    @Override
    public void envoyer(String pseudoDest, Message m) {
        reseau.ajouter(pseudo, pseudoDest, m);
    }

    @Override
    public void diffuser(String groupe, Message m) {
        for (TransportLocal client : reseau.membres(groupe)) {
            if (!client.getPseudo().equals(pseudo)) {
                envoyer(client.getPseudo(), m);
            }
        }
    }

    @Override
    public void surReception(Consumer<Message> traitant) {
        this.traitant = traitant;
    }

    // Appelé par le réseau quand un message arrive
    void recevoir(Message m) {
        traitant.accept(m);
    }

    public String getPseudo() { return pseudo; }

    public String getGroupe() { return groupe; }
}