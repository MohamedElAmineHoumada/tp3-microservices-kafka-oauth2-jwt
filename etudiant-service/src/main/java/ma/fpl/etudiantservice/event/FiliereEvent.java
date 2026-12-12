package ma.fpl.etudiantservice.event;

public record FiliereEvent(
        String eventType,   // CREATED, UPDATED, DELETED
        Long id,
        String code,
        String libelle,
        String occurredAt
) {
}