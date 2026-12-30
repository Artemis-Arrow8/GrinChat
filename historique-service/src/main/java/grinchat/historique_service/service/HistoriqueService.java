package grinchat.historique_service.service;

import grinchat.commun.Message;
import grinchat.commun.ServiceHistorique;
import grinchat.historique_service.entity.MessageHistorique;
import grinchat.historique_service.repository.MessageHistoriqueRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class HistoriqueService implements ServiceHistorique {

    private final MessageHistoriqueRepository repository;

    public HistoriqueService(MessageHistoriqueRepository repository) {
        this.repository = repository;
    }

    // Enregistrer un message dans l'historique
    @Override
    public void publier(Message message) {
        MessageHistorique historique = new MessageHistorique();

        historique.setId(message.getId());
        historique.setGroupe(message.getGroupe());
        historique.setEmetteur(message.getEmetteur());
        historique.setType(message.getType());
        historique.setTexte(message.getTexte());
        historique.setReponseA(message.getReponseA());
        historique.setLamport(message.getLamport());
        historique.setHeureTelephone(message.getHeureTelephone());
        historique.setVecteur(message.getVecteur());
        historique.setDonnees(message.getDonnees());

        repository.save(historique);
    }

    // Recuperer les messages recus apres un message donne
    @Override
    @Transactional(readOnly = true)
    public List<Message> depuis(String groupe, String dernierIdRecu) {

        List<MessageHistorique> historiques =
                repository.findByGroupeOrderByHeureTelephoneAsc(
                        groupe, Pageable.unpaged()
                ).getContent();

        int position = -1;

        if (dernierIdRecu != null && !dernierIdRecu.isBlank()) {
            for (int i = 0; i < historiques.size(); i++) {
                if (historiques.get(i).getId().equals(dernierIdRecu)) {
                    position = i;
                    break;
                }
            }
        }

        return historiques.stream()
                .skip(position + 1L)
                .map(this::versMessage)
                .toList();
    }

    // Recuperer les messages avec pagination
    @Transactional(readOnly = true)
    public Page<Message> rechercher(String groupe, Pageable pageable) {

        return repository.findByGroupeOrderByHeureTelephoneAsc(
                groupe, pageable
        ).map(this::versMessage);
    }

    // Rechercher les messages d'un groupe entre deux dates
    @Transactional(readOnly = true)
    public Page<Message> rechercherParDate(
            String groupe,
            Instant debut,
            Instant fin,
            Pageable pageable
    ) {

        if (debut == null || fin == null) {
            throw new IllegalArgumentException(
                    "Les dates de debut et de fin sont obligatoires."
            );
        }

        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La date de debut doit preceder la date de fin."
            );
        }

        return repository
                .findByGroupeAndDateEnregistrementBetweenOrderByDateEnregistrementAsc(
                        groupe,
                        debut,
                        fin,
                        pageable
                )
                .map(this::versMessage);
    }

    // Convertir une entite en objet Message partage
    private Message versMessage(MessageHistorique historique) {

        Message message = new Message(
                historique.getId(),
                historique.getType(),
                historique.getEmetteur(),
                historique.getGroupe(),
                historique.getTexte()
        );

        message.setReponseA(historique.getReponseA());
        message.setLamport(historique.getLamport());
        message.setHeureTelephone(historique.getHeureTelephone());
        message.setVecteur(historique.getVecteur());
        message.setDonnees(historique.getDonnees());

        return message;
    }
}
