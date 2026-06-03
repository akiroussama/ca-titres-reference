package fr.formation.titres.ordres;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ordres")
public class OrdreController {

    private final OrdreService service;

    public OrdreController(OrdreService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrdreBourse> creer(@Valid @RequestBody CreerOrdreRequest req) {
        OrdreBourse ordre = new OrdreBourse(req.codeClient(), req.quantite(), req.coursLimite());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(ordre));
    }

    @PostMapping("/{id}/executer")
    public OrdreBourse executer(@PathVariable Long id) {
        return service.executerOrdre(id);
    }

    @GetMapping
    public List<OrdreBourse> lister(@RequestParam String client) {
        return service.listerParClient(client);
    }
}
