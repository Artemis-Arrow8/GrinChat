package grinchat.commun;

public enum TypeMessage {
    CHAT,           // Message texte classique entre utilisateurs
    MARQUEUR,       // Déclenche la sauvegarde de l'état (Chandy-Lamport)
    JETON,          // Transmet le droit de parler (anneau de Le Lann)
    REQUETE_JETON   // Demande à récupérer le jeton
}