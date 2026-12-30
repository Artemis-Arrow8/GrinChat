package grinchat.annuaire;

import grinchat.commun.Adresse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.rmi.server.UnicastRemoteObject;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnnuaireImplTest {

    private AnnuaireImpl annuaire;

    @BeforeEach
    void initialiser() throws Exception {
        annuaire = new AnnuaireImpl();
    }

    @Test
    void inscrireEtRechercherUtilisateur() throws Exception {
        annuaire.inscrire("Mariam", "127.0.0.1", 5001, "Bamako");

        Adresse adresse = annuaire.rechercher("Mariam");

        assertNotNull(adresse);
        assertEquals("127.0.0.1", adresse.ip());
        assertEquals(5001, adresse.port());
    }

    @Test
    void retournerLesMembresDuGroupe() throws Exception {
        annuaire.inscrire("Mariam", "127.0.0.1", 5001, "Bamako");
        annuaire.inscrire("Aminata", "127.0.0.1", 5002, "Bamako");

        List<String> membres = annuaire.membres("Bamako");

        assertEquals(2, membres.size());
        assertTrue(membres.contains("Mariam"));
        assertTrue(membres.contains("Aminata"));
    }

    @Test
    void quitterUnGroupe() throws Exception {
        annuaire.inscrire("Mariam", "127.0.0.1", 5001, "Bamako");

        annuaire.quitter("Mariam", "Bamako");

        assertTrue(annuaire.membres("Bamako").isEmpty());
        assertNull(annuaire.rechercher("Mariam"));
    }

    @Test
    void eviterLesDoublonsDansUnGroupe() throws Exception {
        annuaire.inscrire("Mariam", "127.0.0.1", 5001, "Bamako");
        annuaire.inscrire("Mariam", "127.0.0.1", 5001, "Bamako");

        assertEquals(1, annuaire.membres("Bamako").size());
    }

    @Test
    void refuserUnPortInvalide() {
        assertThrows(
                java.rmi.RemoteException.class,
                () -> annuaire.inscrire(
                        "Mariam", "127.0.0.1", 70000, "Bamako"
                )
        );
    }
}
