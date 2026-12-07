package fr.banque.guichet.controller;

import fr.banque.guichet.dto.Dtos.ClientRequest;
import fr.banque.guichet.dto.Dtos.ClientResponse;
import fr.banque.guichet.dto.Dtos.CompteRequest;
import fr.banque.guichet.dto.Dtos.CompteResponse;
import fr.banque.guichet.dto.Dtos.MouvementRequest;
import fr.banque.guichet.dto.Dtos.OperationResponse;
import fr.banque.guichet.dto.Dtos.TableauDeBord;
import fr.banque.guichet.dto.Dtos.TypeCompteResponse;
import fr.banque.guichet.dto.Dtos.VirementRequest;
import fr.banque.guichet.service.GuichetService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4201")
public class GuichetController {

    private final GuichetService guichetService;

    public GuichetController(GuichetService guichetService) {
        this.guichetService = guichetService;
    }

    @GetMapping("/types-compte")
    public List<TypeCompteResponse> types() {
        return guichetService.types();
    }

    @GetMapping("/tableau")
    public TableauDeBord tableau() {
        return guichetService.tableau();
    }

    @GetMapping("/clients")
    public List<ClientResponse> clients(@RequestParam(required = false) String q) {
        return guichetService.clients(q);
    }

    @GetMapping("/clients/{id}")
    public ClientResponse client(@PathVariable Long id) {
        return guichetService.client(id);
    }

    @PostMapping("/clients")
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse creerClient(@Valid @RequestBody ClientRequest request) {
        return guichetService.creerClient(request);
    }

    @GetMapping("/comptes")
    public List<CompteResponse> comptes(@RequestParam(required = false) Long clientId) {
        return guichetService.comptes(clientId);
    }

    @PostMapping("/comptes")
    @ResponseStatus(HttpStatus.CREATED)
    public CompteResponse ouvrir(@Valid @RequestBody CompteRequest request) {
        return guichetService.ouvrirCompte(request);
    }

    @GetMapping("/comptes/{id}/operations")
    public List<OperationResponse> operations(@PathVariable Long id) {
        return guichetService.operations(id);
    }

    @PostMapping("/operations/depot")
    public OperationResponse depot(@Valid @RequestBody MouvementRequest request) {
        return guichetService.depot(request);
    }

    @PostMapping("/operations/retrait")
    public OperationResponse retrait(@Valid @RequestBody MouvementRequest request) {
        return guichetService.retrait(request);
    }

    @PostMapping("/operations/virement")
    public List<OperationResponse> virement(@Valid @RequestBody VirementRequest request) {
        return guichetService.virement(request);
    }
}
