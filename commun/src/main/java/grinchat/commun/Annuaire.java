package grinchat.commun;

// Interface RMI : permet d'appeler ces méthodes sur l'annuaire à distance
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface Annuaire extends Remote {

    // Enregistre un utilisateur (son IP, son port et son groupe) dans l'annuaire
    void inscrire(String pseudo, String ip, int port, String groupe) throws RemoteException;

    // Récupère l'adresse réseau d'un utilisateur à partir de son pseudo
    Adresse rechercher(String pseudo) throws RemoteException;

    // Retourne la liste des pseudos présents dans un groupe
    List<String> membres(String groupe) throws RemoteException;

    // Retire un utilisateur d'un groupe (déconnexion)
    void quitter(String pseudo, String groupe) throws RemoteException;
}