package co.onmind.hex.infrastructure.events;

import co.onmind.hex.application.ports.out.EventPublisherPort;
import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.jboss.logging.Logger;

@ApplicationScoped
public class KafkaEventPublisherAdapter implements EventPublisherPort {

    private static final Logger logger = Logger.getLogger(KafkaEventPublisherAdapter.class);

    @Inject
    @Channel("hex4q-out")
    Emitter<String> emitter;

    @ConfigProperty(name = "app.kafka.enabled", defaultValue = "false")
    boolean enabled;

    @Override
    public void publish(String topic, String key, String payload) {
        if (!enabled) {
            logger.debugf("Kafka disabled, skipping publish to topic=%s, key=%s", topic, key);
            return;
        }

        logger.debugf("Publishing to topic=%s, key=%s", topic, key);
        
        var metadata = OutgoingKafkaRecordMetadata.<String>builder()
                .withTopic(topic)
                .withKey(key)
                .build();
        
        emitter.send(Message.of(payload).addMetadata(metadata));
    }
}
