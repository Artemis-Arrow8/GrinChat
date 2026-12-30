
import grinchat.commun.ReseauLocal;
import grinchat.commun.Message;
import grinchat.commun.TypeMessage;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.LinkedList;
import java.util.Queue;

// Classe responsable de la gestion de l'anneau et du jeton.
// Elle contrôle quel membre peut modifier le titre ou épingler un message.
public class GestionnaireJeton {

    // Représente l'anneau contenant les différents membres du groupe.
    private Anneau anneau;

    // Représente le membre qui possède actuellement le jeton.
    private Noeud detenteur;

    // Représente la ressource partagée : le titre et le message épinglé.
    private RessourceGroupe ressource;

    // Représente le jeton qui donne le droit de modifier la ressource.
    private Jeton jeton;

    // Permet aux membres de communiquer entre eux.
    private ReseauLocal reseau;

    // Ensemble qui mémorise les messages déjà traités
    // pour éviter de traiter plusieurs fois le même message.
    private Set<String> messagesTraites = new HashSet<>();

    // File qui conserve les membres en attente du jeton.
    // Le premier membre ajouté sera normalement servi en premier.
    private Queue<String> fileAttente = new LinkedList<>();

    // Indique si le jeton est occupé.
    private boolean jetonOccupe = false;

    // Mémorise le moment où le jeton a été envoyé.
    // Cette information sert à détecter sa perte.
    private long dernierEnvoiJeton;

    // Durée maximale d'attente avant de considérer le jeton comme perdu.
    private static final long DELAI_TIMEOUT = 3000;

    // Numéro utilisé pour créer le prochain jeton.
    private int prochainNumeroJeton = 1;

    // Compteur du nombre de messages échangés pour les demandes et transmissions.
    private int nombreMessagesEnvoyes = 0;

    // Retourne le nombre de messages échangés.
    public int getNombreMessagesEnvoyes() {
        return nombreMessagesEnvoyes;
    }

    // Constructeur : initialise le réseau, l'anneau, les membres et le jeton.
    public GestionnaireJeton() {

        // Créer un réseau local sans perte artificielle de messages.
        reseau = new ReseauLocal(false, 0.0);

        // Créer l'anneau des membres.
        anneau = new Anneau();

        // Ajouter les quatre membres dans l'anneau.
        anneau.ajouterNoeud("Membre 1", "Groupe GrinChat", reseau);
        anneau.ajouterNoeud("Membre 2", "Groupe GrinChat", reseau);
        anneau.ajouterNoeud("Membre 3", "Groupe GrinChat", reseau);
        anneau.ajouterNoeud("Membre 4", "Groupe GrinChat", reseau);

        // Au démarrage, le premier membre possède le jeton.
        detenteur = anneau.getPremier();

        // Créer le premier jeton avec le numéro 1.
        jeton = new Jeton(1);

        // Créer la ressource partagée avec son titre initial.
        ressource = new RessourceGroupe("Groupe GrinChat");

        // Parcourir les membres de l'anneau pour enregistrer
        // une fonction qui sera appelée à chaque réception de message.
        Noeud courant = anneau.getPremier();

        do {
            Noeud noeud = courant;

            // Lorsqu'un membre reçoit un message,
            // la méthode traiterMessage sera exécutée.
            noeud.getTransport().surReception(
                    message -> traiterMessage(noeud, message)
            );

            courant = courant.getSuivant();

        } while (courant != anneau.getPremier());
    }

    // Traite les messages reçus par les membres de l'anneau.
    private void traiterMessage(Noeud receveur, Message message) {

        // Construire une clé unique pour éviter de traiter
        // plusieurs fois le même message par le même membre.
        String cle = message.getId() + "-" + receveur.getNom();

        if (!messagesTraites.add(cle)) {
            return;
        }

        // Vérifier si le message reçu est une demande de jeton.
        if (message.getType() == TypeMessage.REQUETE_JETON) {

            // Récupérer le nom du membre qui demande le jeton.
            String demandeur = message.getEmetteur();

            // Ajouter le demandeur à la file s'il n'y est pas déjà.
            if (!fileAttente.contains(demandeur)) {
                fileAttente.add(demandeur);
                System.out.println(demandeur + " ajouté à la file d'attente.");
            }

            // Si le membre qui reçoit la demande possède le jeton
            // et que celui-ci est disponible, il peut le transmettre.
            if (detenteur == receveur
                    && jeton.estDisponible()
                    && !jetonOccupe) {

                transmettreAuSuivant();
            }
        }

        // Vérifier si le message reçu contient un jeton.
        if (message.getType() == TypeMessage.JETON) {

            // Récupérer le numéro du jeton transmis.
            String numero = message.getDonnees().get("numeroJeton");

            // Accepter le jeton seulement si son numéro correspond
            // au jeton actuel, qu'il est valide et qu'aucun membre
            // n'est actuellement déclaré détenteur.
            if (numero != null
                    && Integer.parseInt(numero) == jeton.getNumero()
                    && jeton.estValide()
                    && detenteur == null) {

                // Le membre qui reçoit le message devient détenteur.
                detenteur = receveur;

                // Rendre le jeton disponible.
                jeton.liberer();

                // Réinitialiser le temps d'envoi.
                dernierEnvoiJeton = 0;

                System.out.println(
                        receveur.getNom() + " reçoit le jeton numéro " + numero
                );

            } else {
                // Refuser un ancien jeton ou un jeton non valide.
                System.out.println("Ancien jeton refusé : numéro " + numero);
            }
        }
    }

    // Recherche un membre dans l'anneau à partir de son nom.
    private Noeud trouverNoeud(String nom) {

        Noeud courant = anneau.getPremier();

        // Vérifier si l'anneau contient des membres.
        if (courant == null) {
            return null;
        }

        // Parcourir tous les membres de l'anneau.
        do {
            if (courant.getNom().equals(nom)) {
                return courant;
            }

            courant = courant.getSuivant();

        } while (courant != anneau.getPremier());

        // Retourner null si le membre n'existe pas.
        return null;
    }

    // Transmet le jeton d'un membre source vers un membre destinataire.
    private void envoyerJeton(Noeud source, Noeud destination) {

        // Vérifier que la source possède bien le jeton
        // et que celui-ci est disponible.
        if (detenteur != source || !jeton.estDisponible()) {
            return;
        }

        // Créer un message de type JETON.
        Message message = new Message(
                UUID.randomUUID().toString(),
                TypeMessage.JETON,
                source.getNom(),
                "Groupe GrinChat",
                "Transmission du jeton"
        );

        // Ajouter le numéro du jeton dans les données du message.
        // Cela permet de reconnaître le jeton reçu.
        message.getDonnees().put(
                "numeroJeton",
                String.valueOf(jeton.getNumero())
        );

        // Rendre le jeton indisponible pendant sa transmission.
        jeton.utiliser();

        // Mémoriser l'heure à laquelle le jeton a été envoyé.
        dernierEnvoiJeton = System.currentTimeMillis();

        // Aucun membre n'est détenteur tant que le jeton
        // n'a pas été reçu par le destinataire.
        detenteur = null;

        System.out.println(
                "Le jeton quitte " + source.getNom()
                        + " vers " + destination.getNom()
        );

        // Envoyer le message contenant le jeton au destinataire.
        source.getTransport().envoyer(
                destination.getNom(),
                message
        );

        // Augmenter le compteur des messages échangés.
        nombreMessagesEnvoyes++;
    }

    // Transmet le jeton au prochain membre qui attend dans la file.
    private synchronized void transmettreAuSuivant() {

        // Ne rien faire si la file est vide ou si personne
        // ne possède actuellement le jeton.
        if (fileAttente.isEmpty() || detenteur == null) {
            return;
        }

        // Vérifier que le jeton est disponible.
        if (!jeton.estDisponible()) {
            return;
        }

        // Récupérer le premier membre de la file d'attente.
        String nomSuivant = fileAttente.peek();

        // Rechercher ce membre dans l'anneau.
        Noeud suivant = trouverNoeud(nomSuivant);

        // Si le membre n'existe pas, retirer sa demande.
        if (suivant == null) {
            fileAttente.poll();
            return;
        }

        System.out.println(
                "Le prochain membre dans la file est : " + nomSuivant
        );

        // Envoyer le jeton au membre qui attend.
        envoyerJeton(detenteur, suivant);

        // Retirer le membre de la file après la transmission.
        fileAttente.poll();
    }

    // Permet à un membre de demander directement le jeton.
    private synchronized void demanderJeton(String membre) {

        // Rechercher le membre qui fait la demande.
        Noeud demandeur = trouverNoeud(membre);

        // Arrêter si le membre n'existe pas.
        if (demandeur == null) {
            return;
        }

        // Si le membre possède déjà le jeton disponible,
        // il n'a pas besoin de faire une nouvelle demande.
        if (detenteur == demandeur && jeton.estDisponible()) {
            return;
        }

        // Ajouter le membre à la file d'attente s'il n'y est pas.
        if (!fileAttente.contains(membre)) {
            fileAttente.add(membre);
            System.out.println(membre + " ajouté à la file d'attente.");
        }

        // Si le jeton est en cours de transmission,
        // conserver la demande dans la file d'attente.
        if (detenteur == null) {
            System.out.println("Jeton en transmission : demande conservée.");
            return;
        }

        // Créer un message de demande de jeton.
        Message demande = new Message(
                UUID.randomUUID().toString(),
                TypeMessage.REQUETE_JETON,
                membre,
                "Groupe GrinChat",
                "Demande du jeton"
        );

        // Envoyer la demande directement au détenteur actuel.
        demandeur.getTransport().envoyer(
                detenteur.getNom(),
                demande
        );

        // Livrer les messages en attente dans le réseau local.
        reseau.livrerTout();

        // Comptabiliser la demande envoyée.
        nombreMessagesEnvoyes++;
    }

    // Variante : permet de demander le jeton par diffusion
    // à tous les membres du groupe.
    public synchronized void demanderJetonParDiffusion(String membre) {

        // Rechercher le membre qui fait la demande.
        Noeud demandeur = trouverNoeud(membre);

        // Arrêter si le membre n'existe pas ou si le jeton
        // est actuellement en transmission.
        if (demandeur == null || detenteur == null) {
            return;
        }

        // Si le membre possède déjà le jeton disponible,
        // aucune demande supplémentaire n'est nécessaire.
        if (detenteur == demandeur && jeton.estDisponible()) {
            return;
        }

        // Ajouter le membre à la file d'attente.
        if (!fileAttente.contains(membre)) {
            fileAttente.add(membre);
        }

        // Créer un message de demande diffusée.
        Message demande = new Message(
                UUID.randomUUID().toString(),
                TypeMessage.REQUETE_JETON,
                membre,
                "Groupe GrinChat",
                "Demande du jeton par diffusion"
        );

        // Diffuser la demande aux autres membres du groupe.
        demandeur.getTransport().diffuser("Groupe GrinChat", demande);

        // Dans notre anneau de quatre membres,
        // la diffusion concerne les trois autres membres.
        nombreMessagesEnvoyes += 3;

        // Livrer les messages dans le réseau local.
        reseau.livrerTout();
    }

    // Permet à un membre de modifier le titre du groupe.
    public synchronized void modifierTitre(String membre, String nouveauTitre) {

        // Demander le jeton avant de modifier la ressource.
        demanderJeton(membre);

        // Vérifier que le membre possède effectivement le jeton.
        if (detenteur != null
                && detenteur.getNom().equals(membre)
                && jeton.estDisponible()) {

            // Autoriser la modification du titre.
            ressource.modifierTitre(nouveauTitre);

        } else {
            // Refuser la modification si le membre ne possède pas le jeton.
            System.out.println(membre + " ne possède pas le jeton.");
        }
    }

    // Permet à un membre d'épingler un message dans le groupe.
    public synchronized void epingler(String membre, String idMessage) {

        // Demander le jeton avant d'épingler le message.
        demanderJeton(membre);

        // Vérifier que le membre possède effectivement le jeton.
        if (detenteur != null
                && detenteur.getNom().equals(membre)
                && jeton.estDisponible()) {

            // Autoriser l'épinglage du message.
            ressource.epingler(idMessage);

        } else {
            // Refuser l'épinglage si le membre ne possède pas le jeton.
            System.out.println(membre + " ne possède pas le jeton.");
        }
    }

    // Permet de faire circuler le jeton vers le membre suivant
    // dans l'ordre de l'anneau.
    public synchronized void passerJeton() {

        // Vérifier que le jeton est disponible.
        if (detenteur == null || !jeton.estDisponible()) {
            System.out.println("Le jeton n'est pas disponible.");
            return;
        }

        // Récupérer le membre suivant dans l'anneau circulaire.
        Noeud suivant = detenteur.getSuivant();

        System.out.println(
                "Transmission du jeton vers : " + suivant.getNom()
        );

        // Envoyer le jeton au membre suivant.
        envoyerJeton(detenteur, suivant);

        // Livrer le message contenant le jeton.
        reseau.livrerTout();
    }

    // Vérifie si le jeton a disparu pendant sa transmission.
    public synchronized void verifierPerteJeton() {

        // Vérifier que le jeton est en transmission,
        // qu'il n'est plus disponible et qu'une heure d'envoi existe.
        if (detenteur == null
                && !jeton.estDisponible()
                && dernierEnvoiJeton > 0) {

            long maintenant = System.currentTimeMillis();

            // Comparer le temps écoulé avec le délai maximal autorisé.
            if (maintenant - dernierEnvoiJeton >= DELAI_TIMEOUT) {

                System.out.println("Le jeton est considéré comme perdu !");

                // Invalider l'ancien jeton.
                jeton.invalider();

                // Incrémenter le numéro pour créer un nouveau jeton.
                prochainNumeroJeton++;

                // Créer le nouveau jeton.
                jeton = new Jeton(prochainNumeroJeton);

                // Donner le nouveau jeton au premier membre de l'anneau.
                detenteur = anneau.getPremier();

                // Réinitialiser le temps d'envoi.
                dernierEnvoiJeton = 0;

                System.out.println(
                        "Nouveau jeton numéro " + jeton.getNumero()
                                + " créé pour " + detenteur.getNom()
                );
            }
        }
    }

    // Simule volontairement la perte du jeton pour tester
    // le mécanisme de détection et de régénération.
    public synchronized void simulerPerteJeton() {

        // Rendre le jeton indisponible.
        jeton.utiliser();

        // Indiquer qu'aucun membre ne possède le jeton.
        detenteur = null;

        // Enregistrer l'heure de la perte simulée.
        dernierEnvoiJeton = System.currentTimeMillis();

        System.out.println("Simulation : le jeton a été perdu !");
    }
}
