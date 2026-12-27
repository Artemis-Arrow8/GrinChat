package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.GenerateurMessages;
import grinchat.commun.Message;
import grinchat.commun.ReseauLocal;
import grinchat.commun.TransportLocal;
// JUnit 5 : annotations et assertions de test
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests unitaires vérifiant la livraison causale, la déduplication et la dynamique de groupe
public class DelivranceCausaleTest {

    // Vérifie qu'une réponse reçue avant la question reste bloquée puis est délivrée dans l'ordre
    @Test
    public void laReponseAttendLaQuestion() {
        List<Message> messages = GenerateurMessages.scenarioAwaBako();
        List<String> ecran = new ArrayList<>();
        DelivranceCausale cheick = new DelivranceCausale("cheick", "grin");
        cheick.surDelivrance(m -> ecran.add(m.getTexte()));

        cheick.recevoir(messages.get(1));                      // Réponse reçue en avance : mise en attente
        assertTrue(ecran.isEmpty());
        cheick.recevoir(messages.get(0));                      // Question reçue : débloque la réponse
        assertEquals(List.of("Rendez-vous à 18 h", "OK"), ecran);
    }

    // Vérifie que la réception répétée d'un même message n'entraîne qu'un seul affichage
    @Test
    public void lesDoublonsSontIgnores() {
        Message question = GenerateurMessages.scenarioAwaBako().get(0);
        List<String> ecran = new ArrayList<>();
        DelivranceCausale cheick = new DelivranceCausale("cheick", "grin");
        cheick.surDelivrance(m -> ecran.add(m.getTexte()));

        cheick.recevoir(question.copie());
        cheick.recevoir(question.copie());                     // Doublon ignoré grâce à dejaVus
        assertEquals(1, ecran.size());
    }

    // Rejoue 100 fois l'échange Awa -> Bako -> Cheick avec désordre et duplication (30 %)
    @Test
    public void scenarioRejoueCentFois() {
        for (int i = 0; i < 100; i++) {
            ReseauLocal reseau = new ReseauLocal(true, 0.3);
            DelivranceCausale awa = new DelivranceCausale("awa", "grin");
            DelivranceCausale bako = new DelivranceCausale("bako", "grin");
            DelivranceCausale cheick = new DelivranceCausale("cheick", "grin");
            TransportLocal tAwa = new TransportLocal("awa", "grin", reseau);
            TransportLocal tBako = new TransportLocal("bako", "grin", reseau);
            TransportLocal tCheick = new TransportLocal("cheick", "grin", reseau);
            tAwa.surReception(m -> awa.recevoir(m));
            tBako.surReception(m -> bako.recevoir(m));
            tCheick.surReception(m -> cheick.recevoir(m));

            // Réponse automatique de Bako dès la délivrance du message d'Awa
            bako.surDelivrance(m -> {
                if (m.getEmetteur().equals("awa")) {
                    tBako.diffuser("grin", bako.preparer("OK", m.getId()));
                }
            });
            List<String> ecran = new ArrayList<>();
            cheick.surDelivrance(m -> ecran.add(m.getTexte()));

            tAwa.diffuser("grin", awa.preparer("Rendez-vous à 18 h", null));
            reseau.livrerTout();
            assertEquals(List.of("Rendez-vous à 18 h", "OK"), ecran);
        }
    }

    // Vérifie l'intégration d'un nouveau membre dans le vecteur puis son retrait propre
    @Test
    public void unMembrePeutArriverPuisPartir() {
        DelivranceCausale awa = new DelivranceCausale("awa", "grin");
        awa.preparer("Bonjour", null);

        DelivranceCausale dado = new DelivranceCausale("dado", "grin");
        dado.rejoindre(awa.getVecteur());
        awa.recevoir(dado.preparer("Je suis là", null));
        assertEquals(2, awa.getVecteur().size());

        assertTrue(awa.retirerMembre("dado"));
        assertEquals(1, awa.getVecteur().size());
    }
}