package ma.fpl.etudiantservice.service;

import ma.fpl.etudiantservice.dto.EtudiantRequest;
import ma.fpl.etudiantservice.dto.EtudiantResponse;
import ma.fpl.etudiantservice.entities.Etudiant;
import ma.fpl.etudiantservice.entities.FiliereSnapshot;
import ma.fpl.etudiantservice.mapper.EtudiantMapper;
import ma.fpl.etudiantservice.repository.EtudiantRepository;
import ma.fpl.etudiantservice.repository.FiliereSnapshotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class EtudiantService {

    private final EtudiantRepository repository;
    private final FiliereSnapshotRepository snapshots;
    private final EtudiantMapper mapper;

    public EtudiantService(EtudiantRepository repository,
                           FiliereSnapshotRepository snapshots,
                           EtudiantMapper mapper) {
        this.repository = repository;
        this.snapshots = snapshots;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<EtudiantResponse> findAll() {
        return repository.findAll().stream().map(this::enrich).toList();
    }

    @Transactional(readOnly = true)
    public EtudiantResponse findById(Long id) {
        return enrich(get(id));
    }

    public EtudiantResponse create(EtudiantRequest request) {
        FiliereSnapshot filiere = activeFiliere(request.filiereId());
        Etudiant saved = repository.save(mapper.toEntity(request));
        return mapper.toDto(saved, mapper.toFiliereDto(filiere));
    }

    public EtudiantResponse update(Long id, EtudiantRequest request) {
        Etudiant etudiant = get(id);
        FiliereSnapshot filiere = activeFiliere(request.filiereId());
        mapper.updateEntity(etudiant, request);
        return mapper.toDto(repository.save(etudiant), mapper.toFiliereDto(filiere));
    }

    public void delete(Long id) {
        repository.delete(get(id));
    }

    private Etudiant get(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Etudiant introuvable : " + id));
    }

    private FiliereSnapshot activeFiliere(Long filiereId) {
        return snapshots.findById(filiereId)
                .filter(FiliereSnapshot::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Filiere inconnue ou inactive : " + filiereId));
    }

    // Enrichissement : on lit la projection même si la filière est inactive (historique conservé)
    private EtudiantResponse enrich(Etudiant e) {
        FiliereSnapshot f = snapshots.findById(e.getFiliereId()).orElse(null);
        return mapper.toDto(e, mapper.toFiliereDto(f));
    }
}