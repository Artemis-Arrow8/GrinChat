package grinchat.annuaire;

import grinchat.commun.Adresse;
import grinchat.commun.Annuaire;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implémentation de l'annuaire distant de GrinChat.
 *
 * Cette classe permet de gérer les utilisateurs connectés
 * et leurs appartenances aux différents groupes.
 *
 * Elle hérite de UnicastRemoteObject afin de rendre ses méthodes
 * accessibles à distance grâce à Java RMI.
 */
public class AnnuaireImpl extends UnicastRemoteObject implements Annuaire {

    /**
     * Identifiant utilisé pour la sérialisation de l'objet distant.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Associe chaque pseudo à son adresse réseau.
     *
     * Exemple :
     * Mariam -> Adresse("127.0.0.1", 5001)
     */
    private final Map<String, Adresse> adresses = new ConcurrentHashMap<>();

    /**
     * Associe chaque groupe à l'ensemble de ses membres.
     *
     * Exemple :
     * L3-GL -> [Mariam, Kadiatou, Seydou]
     */
    private final Map<String, Set<String>> groupes = new ConcurrentHashMap<>();

    /**
     * Constructeur de l'annuaire.
     *
     * Le port 1100 est réservé à l'objet distant RMI.
     *
     * @throws RemoteException si l'exportation de l'objet échoue
     */
    public AnnuaireImpl() throws RemoteException {

        super(1100);
    }

    /**
     * Inscrit un utilisateur dans un groupe.
     *
     * L'annuaire enregistre son pseudo, son adresse IP,
     * son port TCP et son groupe.
     *
     * @param pseudo pseudo de l'utilisateur
     * @param ip adresse IP ou nom réseau de l'utilisateur
     * @param port port TCP de l'utilisateur
     * @param groupe groupe auquel il souhaite appartenir
     * @throws RemoteException si les informations sont invalides
     */
    @Override
    public synchronized void inscrire(
            String pseudo, String ip, int port, String groupe
    ) throws RemoteException {

        // Vérification des informations obligatoires.
        if (pseudo == null || pseudo.isBlank()
                || ip == null || ip.isBlank()
                || groupe == null || groupe.isBlank()) {

            throw new RemoteException(
                    "Informations d'inscription invalides."
            );
        }

        // Vérification de la validité du port TCP.
        if (port < 1 || port > 65535) {

            throw new RemoteException("Port invalide.");
        }

        // Enregistrement de l'adresse réseau de l'utilisateur.
        adresses.put(pseudo, new Adresse(ip, port));

        // Récupération du groupe ou création s'il n'existe pas.
        // L'ensemble utilisé évite les doublons de pseudos.
        groupes.computeIfAbsent(
                groupe,
                nom -> ConcurrentHashMap.newKeySet()
        ).add(pseudo);

        System.out.println(
                "Inscription : " + pseudo + " dans " + groupe
        );
    }

    /**
     * Recherche l'adresse réseau d'un utilisateur à partir de son pseudo.
     *
     * Cette méthode permet à un client de retrouver le port et
     * l'adresse IP nécessaires pour établir une connexion TCP.
     *
     * @param pseudo pseudo de l'utilisateur recherché
     * @return adresse réseau de l'utilisateur ou null s'il est absent
     * @throws RemoteException si le pseudo est invalide
     */
    @Override
    public Adresse rechercher(String pseudo) throws RemoteException {

        // Vérification du pseudo fourni.
        if (pseudo == null || pseudo.isBlank()) {

            throw new RemoteException("Pseudo invalide.");
        }

        // Retourne l'adresse associée au pseudo.
        return adresses.get(pseudo);
    }

    /**
     * Retourne la liste des utilisateurs appartenant à un groupe.
     *
     * Une nouvelle liste est créée afin de ne pas exposer directement
     * l'ensemble interne utilisé par l'annuaire.
     *
     * @param groupe nom du groupe recherché
     * @return liste des pseudos membres du groupe
     * @throws RemoteException si le nom du groupe est invalide
     */
    @Override
    public List<String> membres(String groupe) throws RemoteException {

        // Vérification du nom du groupe.
        if (groupe == null || groupe.isBlank()) {

            throw new RemoteException("Groupe invalide.");
        }

        // Recherche de l'ensemble des membres du groupe.
        Set<String> liste = groupes.get(groupe);

        // Si le groupe n'existe pas, retourne une liste vide.
        // Sinon, retourne une copie de ses membres.
        return liste == null ? new ArrayList<>() : new ArrayList<>(liste);
    }

    /**
     * Retire un utilisateur d'un groupe.
     *
     * Si l'utilisateur n'appartient plus à aucun groupe,
     * son adresse réseau est également supprimée de l'annuaire.
     *
     * @param pseudo pseudo de l'utilisateur qui quitte le groupe
     * @param groupe groupe qu'il souhaite quitter
     * @throws RemoteException si les informations sont invalides
     */
    @Override
    public synchronized void quitter(
            String pseudo, String groupe
    ) throws RemoteException {

        // Vérification des informations de déconnexion.
        if (pseudo == null || pseudo.isBlank()
                || groupe == null || groupe.isBlank()) {

            throw new RemoteException(
                    "Informations de déconnexion invalides."
            );
        }

        // Récupération des membres du groupe concerné.
        Set<String> liste = groupes.get(groupe);

        if (liste != null) {

            // Suppression de l'utilisateur du groupe.
            liste.remove(pseudo);

            // Suppression du groupe s'il ne contient plus personne.
            if (liste.isEmpty()) {
                groupes.remove(groupe);
            }
        }

        // Vérifie si l'utilisateur appartient encore à un autre groupe.
        boolean encorePresent = groupes.values()
                .stream()
                .anyMatch(membres -> membres.contains(pseudo));

        // Si l'utilisateur n'est présent dans aucun groupe,
        // son adresse réseau peut être supprimée.
        if (!encorePresent) {
            adresses.remove(pseudo);
        }

        System.out.println(
                "Déconnexion : " + pseudo + " de " + groupe
        );
    }
}