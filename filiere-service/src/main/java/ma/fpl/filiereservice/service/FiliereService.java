package ma.fpl.filiereservice.service;

import ma.fpl.filiereservice.dto.FiliereRequest;
import ma.fpl.filiereservice.dto.FiliereResponse;
import ma.fpl.filiereservice.event.FiliereEvent;
import ma.fpl.filiereservice.model.Filiere;
import ma.fpl.filiereservice.repository.FiliereRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class FiliereService {

    private final FiliereRepository repository;
    private final ApplicationEventPublisher events;

    public FiliereService(FiliereRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<FiliereResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(FiliereResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public FiliereResponse findById(Long id) {
        return FiliereResponse.from(getOrThrow(id));
    }

    public FiliereResponse create(FiliereRequest request) {
        if (repository.existsByCode(request.code())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Une filière avec le code " + request.code() + " existe déjà"
            );
        }
        Filiere saved = repository.save(new Filiere(request.code(), request.libelle()));
        publish("CREATED", saved);
        return FiliereResponse.from(saved);
    }

    public FiliereResponse update(Long id, FiliereRequest request) {
        Filiere filiere = getOrThrow(id);
        if (repository.existsByCodeAndIdNot(request.code(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Une filière avec le code " + request.code() + " existe déjà"
            );
        }
        filiere.setCode(request.code());
        filiere.setLibelle(request.libelle());
        Filiere saved = repository.save(filiere);
        publish("UPDATED", saved);
        return FiliereResponse.from(saved);
    }

    public void delete(Long id) {
        Filiere filiere = getOrThrow(id);
        repository.delete(filiere);
        publish("DELETED", filiere);
    }

    private Filiere getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Filière introuvable : " + id
                ));
    }

    private void publish(String eventType, Filiere filiere) {
        events.publishEvent(new FiliereEvent(
                eventType,
                filiere.getId(),
                filiere.getCode(),
                filiere.getLibelle(),
                Instant.now().toString()
        ));
    }
}