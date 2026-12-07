package fr.ecole.gestion.controller;

import fr.ecole.gestion.dto.ClasseResponse;
import fr.ecole.gestion.dto.EleveRequest;
import fr.ecole.gestion.dto.EleveResponse;
import fr.ecole.gestion.service.EcoleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class EcoleController {

    private final EcoleService ecoleService;

    public EcoleController(EcoleService ecoleService) {
        this.ecoleService = ecoleService;
    }

    @GetMapping("/classes")
    public List<ClasseResponse> classes() {
        return ecoleService.listerClasses();
    }

    @GetMapping("/eleves")
    public List<EleveResponse> eleves(
            @RequestParam(required = false) Long classeId,
            @RequestParam(required = false) String q
    ) {
        return ecoleService.rechercherEleves(classeId, q);
    }

    @GetMapping("/eleves/{id}")
    public EleveResponse eleve(@PathVariable Long id) {
        return ecoleService.obtenirEleve(id);
    }

    @PostMapping("/eleves")
    @ResponseStatus(HttpStatus.CREATED)
    public EleveResponse creer(@Valid @RequestBody EleveRequest request) {
        return ecoleService.creerEleve(request);
    }

    @PutMapping("/eleves/{id}")
    public EleveResponse modifier(@PathVariable Long id, @Valid @RequestBody EleveRequest request) {
        return ecoleService.modifierEleve(id, request);
    }

    @DeleteMapping("/eleves/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        ecoleService.supprimerEleve(id);
    }
}
