package grinchat.commun;

import java.util.List;

public interface ServiceHistorique {

    // Envoie un message au service central pour l'archiver
    void publier(Message m);

    // Récupère les messages d'un groupe publiés après un identifiant donné
    List<Message> depuis(String groupe, String dernierIdRecu);
}