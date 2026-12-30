package grinchat.annuaire;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Point de démarrage du serveur RMI GrinChat.
 *
 * Cette classe crée le registre RMI et publie l'objet AnnuaireImpl.
 * Les clients peuvent ensuite rechercher cet objet distant
 * pour s'inscrire et retrouver les autres utilisateurs.
 */
public class ServeurAnnuaire {

    /**
     * Point d'entrée principal du serveur.
     *
     * Cette méthode :
     * 1. Définit le nom réseau annoncé aux clients.
     * 2. Démarre le registre RMI sur le port 1099.
     * 3. Crée l'implémentation de l'annuaire.
     * 4. Publie l'annuaire sous le nom "Annuaire".
     *
     * @param args arguments éventuels du programme
     */
    public static void main(String[] args) {

        try {

            // Récupération du nom réseau du serveur.
            // Si aucune variable d'environnement n'est définie,
            // localhost est utilisé par défaut.
            String hostname = System.getenv().getOrDefault(
                    "RMI_HOSTNAME",
                    "localhost"
            );

            // Indique à Java RMI quelle adresse IP ou quel nom
            // réseau doit être communiqué aux clients.
            System.setProperty("java.rmi.server.hostname", hostname);

            // Création du registre RMI sur le port 1099.
            // Ce registre permet aux clients de retrouver les objets distants.
            Registry registre = LocateRegistry.createRegistry(1099);

            // Création de l'objet qui implémente les opérations
            // de gestion de l'annuaire.
            AnnuaireImpl annuaire = new AnnuaireImpl();

            // Publication de l'objet distant dans le registre.
            // Les clients utiliseront le nom "Annuaire" pour le retrouver.
            registre.rebind("Annuaire", annuaire);

            // Affichage des informations de démarrage du serveur.
            System.out.println("=================================");
            System.out.println("   SERVEUR GRINCHAT DEMARRE");
            System.out.println("=================================");
            System.out.println("Registre RMI : port 1099");
            System.out.println("Objet distant : port 1100");
            System.out.println("Nom du service : Annuaire");
            System.out.println("Adresse annoncée : " + hostname);

        } catch (Exception e) {

            // Affichage de l'erreur si le démarrage du serveur échoue.
            System.err.println(
                    "Erreur au démarrage de l'annuaire : "
                            + e.getMessage()
            );

            // Affiche les détails techniques de l'erreur.
            e.printStackTrace();
        }
    }
}