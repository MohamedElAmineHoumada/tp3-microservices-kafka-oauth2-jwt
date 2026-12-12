package ma.fpl.etudiantservice.event;

import ma.fpl.etudiantservice.entities.FiliereSnapshot;
import ma.fpl.etudiantservice.repository.FiliereSnapshotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Component
public class FiliereEventListener {

    private static final Logger log = LoggerFactory.getLogger(FiliereEventListener.class);

    private final FiliereSnapshotRepository snapshots;
    private final ObjectMapper mapper;

    public FiliereEventListener(FiliereSnapshotRepository snapshots, ObjectMapper mapper) {
        this.snapshots = snapshots;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "faculte.filieres.v1", groupId = "etudiant-service-v2")
    @Transactional
    public void onMessage(String message) {
        FiliereEvent event = mapper.readValue(message, FiliereEvent.class);
        FiliereSnapshot snapshot = snapshots.findById(event.id())
                .orElseGet(() -> new FiliereSnapshot(event.id()));

        switch (event.eventType()) {
            case "CREATED", "UPDATED" -> {          // upsert idempotent
                snapshot.setCode(event.code());
                snapshot.setLibelle(event.libelle());
                snapshot.setActive(true);
            }
            case "DELETED" -> {                     // suppression logique
                snapshot.setCode(event.code());
                snapshot.setLibelle(event.libelle());
                snapshot.setActive(false);
            }
            default -> {
                log.warn("Type d'evenement inconnu : {}", event.eventType());
                return;
            }
        }
        snapshots.save(snapshot);
        log.info("Projection mise a jour : {} id={} code={}",
                event.eventType(), event.id(), event.code());
    }
}