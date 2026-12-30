
public class TestJeton {

    public static void main(String[] args) {

        // Création du gestionnaire de jeton.
        GestionnaireJeton gestionnaire = new GestionnaireJeton();

        // ==========================================
        // PREMIER TEST : FONCTIONNEMENT DE L'ANNEAU
        // ==========================================

        System.out.println("=== TEST DE L'ANNEAU À JETON ===");

        gestionnaire.modifierTitre("Membre 1", "Bienvenue sur GrinChat");
        gestionnaire.modifierTitre("Membre 2", "Nouveau titre");
        gestionnaire.passerJeton();
        gestionnaire.modifierTitre("Membre 2", "Nouveau titre");
        gestionnaire.epingler("Membre 2", "Message 123");
        gestionnaire.passerJeton();
        gestionnaire.modifierTitre("Membre 3", "Discussion du groupe");
        gestionnaire.modifierTitre("Membre 4", "Titre du Membre 4");


        // ==========================================
        // DEUXIÈME TEST : DEMANDES SUCCESSIVES
        // ==========================================

        gestionnaire = new GestionnaireJeton();

        System.out.println("\n=== TEST DES DEMANDES DE JETON ===");

        gestionnaire.modifierTitre("Membre 2", "Titre du membre 2");
        gestionnaire.modifierTitre("Membre 3", "Titre du membre 3");
        gestionnaire.modifierTitre("Membre 4", "Titre du membre 4");

        System.out.println("=== FIN DES TESTS ===");


        // ==========================================
        // TROISIÈME TEST : DEMANDES SIMULTANÉES
        // ==========================================

        GestionnaireJeton gestionnaireSimultane = new GestionnaireJeton();

        System.out.println("\n=== TEST DES DEMANDES SIMULTANÉES ===");

        // Création de trois threads.
        Thread membre2 = new Thread(() ->
                gestionnaireSimultane.modifierTitre("Membre 2", "Titre simultané M2")
        );

        Thread membre3 = new Thread(() ->
                gestionnaireSimultane.modifierTitre("Membre 3", "Titre simultané M3")
        );

        Thread membre4 = new Thread(() ->
                gestionnaireSimultane.modifierTitre("Membre 4", "Titre simultané M4")
        );

        // Lancement des trois demandes.
        membre2.start();
        membre3.start();
        membre4.start();

        // Attente de la fin des trois threads.
        try {
            membre2.join();
            membre3.join();
            membre4.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("=== FIN DU TEST SIMULTANÉ ===");

        // ==========================================
// QUATRIÈME TEST : PERTE ET RÉGÉNÉRATION
// ==========================================

        GestionnaireJeton gestionnairePerte = new GestionnaireJeton();

        System.out.println("\n=== TEST DE PERTE DU JETON ===");

// Simuler la perte du jeton.
        gestionnairePerte.simulerPerteJeton();

// Attendre 3 secondes.
        try {
            Thread.sleep(3500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

// Vérifier la perte et régénérer le jeton.
        gestionnairePerte.verifierPerteJeton();

// Vérifier une deuxième fois.
        gestionnairePerte.verifierPerteJeton();

        System.out.println("=== FIN DU TEST DE PERTE ===");


        // ==========================================
// CINQUIÈME TEST : COMPARAISON DES MÉTHODES
// ==========================================

        System.out.println("\n=== COMPARAISON DES DEMANDES ===");

        // Première méthode : demande directe
        GestionnaireJeton gestionnaireDirect = new GestionnaireJeton();

        gestionnaireDirect.modifierTitre("Membre 2", "Test demande directe");

        System.out.println("Messages envoyés par demande directe : "
                + gestionnaireDirect.getNombreMessagesEnvoyes());

        // Deuxième méthode : diffusion
        GestionnaireJeton gestionnaireDiffusion = new GestionnaireJeton();

        gestionnaireDiffusion.demanderJetonParDiffusion("Membre 2");

        System.out.println("Messages envoyés par diffusion : "
                + gestionnaireDiffusion.getNombreMessagesEnvoyes());

        System.out.println("=== FIN DE LA COMPARAISON ===");
    }
}
