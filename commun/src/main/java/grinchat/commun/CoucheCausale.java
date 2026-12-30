package grinchat.commun;

// action à exécuter quand un message est prêt à être affiché/traité
import java.util.function.Consumer;

public interface CoucheCausale {

    // Fabrique un message et lui ajoute l'estampille causale (ex. horloge vectorielle)
    // L'appelant l'affiche chez lui, puis l'envoie aux autres
    Message preparer(String texte, String reponseA);

    // Reçoit un message : l'affiche tout de suite ou le garde en attente si un message précédent manque
    void recevoir(Message m);

    // Définit la fonction appelée à chaque fois qu'un message est délivré dans le bon ordre
    void surDelivrance(Consumer<Message> traitant);
}