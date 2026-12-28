package grinchat.commun;

import java.util.List;

public interface HistoriqueLocal {

    // Sauvegarde un message dans l'historique local
    void ajouter(Message m);

    // Retourne tous les messages enregistrés pour un groupe donné
    List<Message> lister(String groupe);
}