package ma.fpl.filiereservice.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class FiliereEventPublisher {

    public static final String TOPIC = "faculte.filieres.v1";

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public FiliereEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(FiliereEvent event) {
        try {
            String payload = mapper.writeValueAsString(event);
            kafka.send(TOPIC, String.valueOf(event.id()), payload);
        } catch (JacksonException ex) {
            throw new IllegalStateException("Sérialisation de l'événement impossible", ex);
        }
    }
}