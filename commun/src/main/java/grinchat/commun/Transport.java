package grinchat.commun;

// fonction qui prend un Message et ne renvoie rien 
import java.util.function.Consumer;

public interface Transport {

    // Envoie un message à un seul destinataire (par son pseudo)
    void envoyer(String pseudoDest, Message m);

    // Envoie un message à tout le groupe, sauf à soi-même
    void diffuser(String groupe, Message m);

    // Définit la fonction appelée automatiquement à chaque message reçu
    void surReception(Consumer<Message> traitant);
}