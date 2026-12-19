package co.onmind.hex.infrastructure.events;

import co.onmind.hex.application.ports.out.EventPublisherPort;
import io.quarkus.arc.properties.IfBuildProperty;
import io.smallrye.reactive.messaging.MutinyEmitter;
import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.jboss.logging.Logger;

@ApplicationScoped
@IfBuildProperty(name = "app.kafka.enabled", stringValue = "true")
public class KafkaEventPublisherAdapter implements EventPublisherPort {

    private static final Logger logger = Logger.getLogger(KafkaEventPublisherAdapter.class);

    @Inject
    @Channel("hex4q-out")
    MutinyEmitter<String> emitter;

    @Override
    public void publish(String topic, String key, String payload) {
        try {
            logger.debugf("Publishing to topic=%s, key=%s", topic, key);
            
            var metadata = OutgoingKafkaRecordMetadata.<String>builder()
                    .withTopic(topic)
                    .withKey(key)
                    .build();
            
            emitter.sendMessage(Message.of(payload).addMetadata(metadata))
                    .subscribe().with(
                        ok -> logger.debugf("Successfully published to topic=%s key=%s", topic, key),
                        err -> logger.errorf("Failed to publish to topic=%s key=%s: %s", topic, key, err.getMessage())
                    );
        } catch (Exception e) {
            logger.errorf("Kafka publish error topic=%s key=%s: %s", topic, key, e.getMessage());
        }
    }
}
