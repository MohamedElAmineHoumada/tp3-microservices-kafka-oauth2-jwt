package ma.fpl.etudiantservice.controller;

import jakarta.validation.Valid;
import ma.fpl.etudiantservice.dto.EtudiantRequest;
import ma.fpl.etudiantservice.dto.EtudiantResponse;
import ma.fpl.etudiantservice.service.EtudiantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService service;

    public EtudiantController(EtudiantService service) { this.service = service; }

    @GetMapping
    public List<EtudiantResponse> list() { return service.findAll(); }

    @GetMapping("/{id}")
    public EtudiantResponse get(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponse create(@Valid @RequestBody EtudiantRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public EtudiantResponse update(@PathVariable Long id, @Valid @RequestBody EtudiantRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}