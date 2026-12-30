package grinchat.commun;

// fonction qui prend un Message et ne renvoie rien
import java.util.function.Consumer;

public interface Transport {

    // Envoie un message Ã  un seul destinataire (par son pseudo)
    void envoyer(String pseudoDest, Message m);

    // Envoie un message Ã  tout le groupe, sauf Ã  soi-mÃªme
    void diffuser(String groupe, Message m);

    // DÃ©finit la fonction appelÃ©e automatiquement Ã  chaque message reÃ§u
    void surReception(Consumer<Message> traitant);
}
