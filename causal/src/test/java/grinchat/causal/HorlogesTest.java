package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.GenerateurMessages;
import grinchat.commun.Message;
// JUnit 5 : annotations et assertions de test
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests unitaires vérifiant les horloges (Lamport et vectorielle) et la concurrence
public class HorlogesTest {

    // Vérifie la règle de mise à jour : max(locale, reçue) + 1
    @Test
    public void lamportPrendLeMaximumPlusUn() {
        HorlogeLamport h = new HorlogeLamport();
        assertEquals(1, h.avancer());
        assertEquals(6, h.recevoir(5));
        assertEquals(7, h.recevoir(2));
    }

    // Vérifie que l'ordre total (H, pseudo) départage deux messages à estampille égale
    @Test
    public void ordreTotalAvecLePseudoSiEgalite() {
        Message a = GenerateurMessages.generer("awa", "grin", 1).get(0);
        Message b = GenerateurMessages.generer("bako", "grin", 1).get(0);
        assertTrue(HorlogeLamport.comparer(a, b) < 0);
    }

    // Vérifie qu'une question et sa réponse ne sont pas concurrentes (lien causal)
    @Test
    public void questionEtReponseSontLiees() {
        List<Message> liste = GenerateurMessages.scenarioAwaBako();
        assertFalse(HorlogeVectorielle.concurrents(liste.get(0), liste.get(1)));
    }

    // Vérifie que deux réponses simultanées à une même question sont concurrentes
    @Test
    public void deuxReponsesEnMemeTempsSontConcurrentes() {
        Message question = GenerateurMessages.scenarioAwaBako().get(0);
        DelivranceCausale bako = new DelivranceCausale("bako", "grin");
        DelivranceCausale cheick = new DelivranceCausale("cheick", "grin");
        bako.recevoir(question.copie());                       // Copies séparées pour isoler chaque couche
        cheick.recevoir(question.copie());

        Message r1 = bako.preparer("OK", "awa-1");
        Message r2 = cheick.preparer("Non", "awa-1");
        assertTrue(HorlogeVectorielle.concurrents(r1, r2));
        assertFalse(HorlogeVectorielle.concurrents(question, r1));
    }
}