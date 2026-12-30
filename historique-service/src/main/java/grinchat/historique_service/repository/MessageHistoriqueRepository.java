package grinchat.historique_service.repository;

import grinchat.historique_service.entity.MessageHistorique;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface MessageHistoriqueRepository
        extends JpaRepository<MessageHistorique, String> {

    // Recuperer les messages d'un groupe avec pagination
    Page<MessageHistorique> findByGroupeOrderByHeureTelephoneAsc(
            String groupe,
            Pageable pageable
    );

    // Rechercher les messages d'un groupe entre deux dates
    Page<MessageHistorique> findByGroupeAndDateEnregistrementBetweenOrderByDateEnregistrementAsc(
            String groupe,
            Instant debut,
            Instant fin,
            Pageable pageable
    );
}
