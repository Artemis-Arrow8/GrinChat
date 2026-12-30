package grinchat.reseau;

import grinchat.commun.Adresse;
import grinchat.commun.Annuaire;
import grinchat.commun.Message;
import grinchat.commun.TypeMessage;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class TransportTcpTest {

    @Test
    void deuxClientsDoiventPouvoirEchangerUnMessage() throws Exception {

        AnnuaireLocal annuaire = new AnnuaireLocal();

        int portMariam = portDisponible();
        int portKadi = portDisponible();

        CountDownLatch reception = new CountDownLatch(1);
        AtomicReference<Message> messageRecu = new AtomicReference<>();

        try (
            TransportTcp kadi = new TransportTcp(
                "Kadi", "127.0.0.1", portKadi, "L3-GL", annuaire
            );
            TransportTcp mariam = new TransportTcp(
                "Mariam", "127.0.0.1", portMariam, "L3-GL", annuaire
            )
        ) {
            kadi.surReception(message -> {
                messageRecu.set(message);
                reception.countDown();
            });

            kadi.demarrer();
            mariam.demarrer();

            Message message = new Message(
                "msg-002",
                TypeMessage.CHAT,
                "Mariam",
                "L3-GL",
                "Bonjour Kadi !"
            );

            mariam.envoyer("Kadi", message);

            assertTrue(
                reception.await(5, TimeUnit.SECONDS),
                "Kadi n'a pas reçu le message dans le délai prévu."
            );

            assertNotNull(messageRecu.get());
            assertEquals("Mariam", messageRecu.get().getEmetteur());
            assertEquals("Bonjour Kadi !", messageRecu.get().getTexte());
        }
    }

    private int portDisponible() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    static class AnnuaireLocal implements Annuaire {

        private final Map<String, Adresse> adresses =
            new ConcurrentHashMap<>();

        private final Map<String, Set<String>> groupes =
            new ConcurrentHashMap<>();

        @Override
        public void inscrire(String pseudo, String ip, int port, String groupe)
                throws RemoteException {
            adresses.put(pseudo, new Adresse(ip, port));
            groupes.computeIfAbsent(
                groupe, nom -> ConcurrentHashMap.newKeySet()
            ).add(pseudo);
        }

        @Override
        public Adresse rechercher(String pseudo) throws RemoteException {
            return adresses.get(pseudo);
        }

        @Override
        public List<String> membres(String groupe) throws RemoteException {
            return List.copyOf(
                groupes.getOrDefault(groupe, Set.of())
            );
        }

        @Override
        public void quitter(String pseudo, String groupe)
                throws RemoteException {
            Set<String> membres = groupes.get(groupe);
            if (membres != null) {
                membres.remove(pseudo);
            }
            adresses.remove(pseudo);
        }
    }
}
