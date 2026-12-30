package grinchat.historique_service.controller;

import grinchat.commun.Message;
import grinchat.historique_service.service.HistoriqueService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/historique")
public class HistoriqueController {

    private final HistoriqueService historiqueService;

    public HistoriqueController(HistoriqueService historiqueService) {
        this.historiqueService = historiqueService;
    }

    // Enregistrer un message
    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public void publier(@RequestBody Message message) {
        historiqueService.publier(message);
    }

    // Recuperer les messages apres un message deja recu
    @GetMapping("/messages")
    public List<Message> recuperer(
            @RequestParam String groupe,
            @RequestParam(required = false) String dernierIdRecu) {

        return historiqueService.depuis(groupe, dernierIdRecu);
    }

    // Recuperer les messages avec pagination
    @GetMapping("/messages/page")
    public Page<Message> recupererAvecPagination(
            @RequestParam String groupe,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {

        verifierPagination(page, taille);

        return historiqueService.rechercher(
                groupe,
                PageRequest.of(page, taille)
        );
    }

    // Rechercher les messages entre deux dates avec pagination
    @GetMapping("/messages/date")
    public Page<Message> rechercherParDate(
            @RequestParam String groupe,
            @RequestParam Instant debut,
            @RequestParam Instant fin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int taille) {

        verifierPagination(page, taille);

        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La date de debut doit preceder la date de fin."
            );
        }

        return historiqueService.rechercherParDate(
                groupe,
                debut,
                fin,
                PageRequest.of(page, taille)
        );
    }

    // Verifier les parametres de pagination
    private void verifierPagination(int page, int taille) {

        if (page < 0 || taille < 1 || taille > 100) {
            throw new IllegalArgumentException(
                    "Parametres de pagination invalides."
            );
        }
    }
}
