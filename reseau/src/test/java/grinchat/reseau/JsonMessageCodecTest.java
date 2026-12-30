package grinchat.reseau;

import grinchat.commun.Message;
import grinchat.commun.TypeMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonMessageCodecTest {

    @Test
    void encoderPuisDecoderDoitConserverLesInformations() throws Exception {

        Message original = new Message(
            "msg-001",
            TypeMessage.CHAT,
            "Mariam",
            "L3-GL",
            "Bonjour tout le monde !"
        );

        String json = JsonMessageCodec.encoder(original);

        assertNotNull(json);
        assertTrue(json.contains("Bonjour tout le monde"));

        Message resultat = JsonMessageCodec.decoder(json);

        assertEquals(original.getId(), resultat.getId());
        assertEquals(original.getType(), resultat.getType());
        assertEquals(original.getEmetteur(), resultat.getEmetteur());
        assertEquals(original.getGroupe(), resultat.getGroupe());
        assertEquals(original.getTexte(), resultat.getTexte());
    }
}
