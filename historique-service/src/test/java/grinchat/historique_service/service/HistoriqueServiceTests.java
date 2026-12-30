package grinchat.historique_service.service;

import grinchat.commun.Message;
import grinchat.commun.TypeMessage;
import grinchat.historique_service.entity.MessageHistorique;
import grinchat.historique_service.repository.MessageHistoriqueRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class HistoriqueServiceTests {

    @Autowired
    private HistoriqueService historiqueService;

    @Autowired
    private MessageHistoriqueRepository repository;

    @Test
    void doitEnregistrerUnMessage() {

        Message message = new Message(
                "MSG-001",
                TypeMessage.CHAT,
                "KADI",
                "G1",
                "Bonjour tout le monde"
        );

        historiqueService.publier(message);

        MessageHistorique resultat =
                repository.findById("MSG-001").orElseThrow();

        assertEquals("MSG-001", resultat.getId());
        assertEquals("G1", resultat.getGroupe());
        assertEquals("KADI", resultat.getEmetteur());
        assertEquals("Bonjour tout le monde", resultat.getTexte());
        assertNotNull(resultat.getDateEnregistrement());
    }

    @Test
    void doitRecupererLesMessagesApresUnIdentifiant() {

        historiqueService.publier(new Message(
                "MSG-002", TypeMessage.CHAT,
                "KADI", "G2", "Premier message"
        ));

        historiqueService.publier(new Message(
                "MSG-003", TypeMessage.CHAT,
                "ALI", "G2", "Deuxieme message"
        ));

        List<Message> messages =
                historiqueService.depuis("G2", "MSG-002");

        assertEquals(1, messages.size());
        assertEquals("MSG-003", messages.get(0).getId());
    }

    @Test
    void doitRechercherLesMessagesParDate() {

        Instant maintenant = Instant.now();

        Message message = new Message(
                "MSG-004",
                TypeMessage.CHAT,
                "KADI",
                "G3",
                "Message de test"
        );

        historiqueService.publier(message);

        var resultats = historiqueService.rechercherParDate(
                "G3",
                maintenant.minusSeconds(60),
                maintenant.plusSeconds(60),
                org.springframework.data.domain.PageRequest.of(0, 20)
        );

        assertEquals(1, resultats.getTotalElements());
        assertEquals("MSG-004", resultats.getContent().get(0).getId());
    }
}
