package ma.fpl.filiereservice.controller;

import jakarta.validation.Valid;
import ma.fpl.filiereservice.dto.FiliereRequest;
import ma.fpl.filiereservice.dto.FiliereResponse;
import ma.fpl.filiereservice.service.FiliereService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/filieres")
public class FiliereController {

    private final FiliereService service;

    public FiliereController(FiliereService service) {
        this.service = service;
    }

    @GetMapping
    public List<FiliereResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public FiliereResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FiliereResponse create(@Valid @RequestBody FiliereRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public FiliereResponse update(@PathVariable Long id, @Valid @RequestBody FiliereRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}