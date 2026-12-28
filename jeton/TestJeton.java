public class TestJeton {

    public static void main(String[] args) {

        GestionnaireJeton gestionnaire = new GestionnaireJeton();

        System.out.println("=== TEST DE L'ANNEAU À JETON ===");

        gestionnaire.modifierTitre("Membre 1", "Bienvenue sur GrinChat");

        gestionnaire.modifierTitre("Membre 2", "Nouveau titre");

        gestionnaire.passerJeton();

        gestionnaire.modifierTitre("Membre 2", "Nouveau titre");

        gestionnaire.epingler("Membre 2", "Message 123");

        gestionnaire.passerJeton();

        gestionnaire.modifierTitre("Membre 3", "Discussion du groupe");
    }
}