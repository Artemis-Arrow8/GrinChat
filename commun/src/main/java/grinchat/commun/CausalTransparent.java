package grinchat.commun;

// Consumer : action à exécuter quand un message est délivré
import java.util.function.Consumer;

//  livre les messages immédiatement, sans vérifier l'ordre causal
public class CausalTransparent implements CoucheCausale {

    private String pseudo;                          // Pseudo de l'utilisateur local
    private String groupe;                          // Groupe actif
    private int compteur = 0;                       // Compteur simple pour fabriquer l'id du message
    private Consumer<Message> traitant = m -> { };  // Action par défaut (ne fait rien)

    // Initialise la couche causale pour un utilisateur et un groupe
    public CausalTransparent(String pseudo, String groupe) {
        this.pseudo = pseudo;
        this.groupe = groupe;
    }

    // Crée un message avec un id simple (ex. "alice-1"), sans horloge vectorielle
    @Override
    public synchronized Message preparer(String texte, String reponseA) {
        compteur++;
        Message m = new Message(pseudo + "-" + compteur, TypeMessage.CHAT, pseudo, groupe, texte);
        m.setReponseA(reponseA);
        return m;
    }

    // Passe directement le message reçu au traitant, sans mise en attente
    @Override
    public synchronized void recevoir(Message m) {
        traitant.accept(m);
    }

    // Enregistre la fonction appelée à chaque message délivré
    @Override
    public void surDelivrance(Consumer<Message> traitant) {
        this.traitant = traitant;
    }
}