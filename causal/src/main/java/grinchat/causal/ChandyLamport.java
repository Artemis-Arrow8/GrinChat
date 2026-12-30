package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.Message;
import grinchat.commun.Transport;
import grinchat.commun.TypeMessage;

// HashSet : ensemble sans doublons
import java.util.HashSet;
import java.util.List;
import java.util.Set;
// Supplier : fonction qui ne prend rien et renvoie une valeur (ici l'état local)
import java.util.function.Supplier;

// Sauvegarde globale de l'état du groupe (algorithme de Chandy-Lamport).
// Hypothèse : canaux FIFO (les messages entre deux membres arrivent dans l'ordre d'envoi).
public class ChandyLamport {

    private String pseudo;                                // Pseudo du membre local
    private String groupe;                                // Groupe concerné
    private List<String> membres;                         // Liste des membres du groupe
    private Transport transport;                          // Couche d'envoi des messages
    private Supplier<EtatLocal> photo;                    // Callback pour prendre l'état local actuel

    private boolean enCours = false;                      // Indique si une sauvegarde est active
    private EtatLocal etat;                               // Cliché local enregistré
    private Set<String> canauxOuverts = new HashSet<>();   // Émetteurs dont on n'a pas encore reçu le marqueur

    // Initialise l'algorithme de sauvegarde pour un membre
    public ChandyLamport(String pseudo, String groupe, List<String> membres,
                         Transport transport, Supplier<EtatLocal> photo) {
        this.pseudo = pseudo;
        this.groupe = groupe;
        this.membres = membres;
        this.transport = transport;
        this.photo = photo;
    }

    // Prend sa photo locale, ouvre les canaux entrants et diffuse un marqueur
    public void demarrer() {
        if (enCours) {
            return;
        }
        enCours = true;
        etat = photo.get();
        canauxOuverts.addAll(membres);
        canauxOuverts.remove(pseudo);                     // Pas de canal entrant depuis soi-même
        Message marqueur = new Message("marqueur-" + pseudo, TypeMessage.MARQUEUR, pseudo, groupe, "");
        transport.diffuser(groupe, marqueur);
    }

    // Traite l'arrivée d'un marqueur : démarre la sauvegarde si besoin et ferme le canal associé
    public void recevoirMarqueur(Message marqueur) {
        // Premier marqueur reçu : on enregistre d'abord son propre état
        demarrer();
        canauxOuverts.remove(marqueur.getEmetteur());
        if (canauxOuverts.isEmpty()) {
            enCours = false;                              // Tous les marqueurs sont arrivés
        }
    }

    // Enregistre un message reçu pendant la sauvegarde sur un canal encore ouvert (message en transit)
    public void noterMessage(Message m) {
        if (enCours && canauxOuverts.contains(m.getEmetteur())) {
            etat.getEnTransit().add(m);
        }
    }

    // Vrai une fois la photo prise et tous les marqueurs reçus
    public boolean estTerminee() {
        return etat != null && !enCours;
    }

    // Retourne le cliché local collecté
    public EtatLocal getEtat() { return etat; }
}