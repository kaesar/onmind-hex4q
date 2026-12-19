package co.onmind.hex.infrastructure.events;

import co.onmind.hex.application.ports.out.EventPublisherPort;
import io.quarkus.arc.DefaultBean;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

@ApplicationScoped
@DefaultBean
public class NoOpEventPublisherAdapter implements EventPublisherPort {

    private static final Logger logger = Logger.getLogger(NoOpEventPublisherAdapter.class);

    @Override
    public void publish(String topic, String key, String payload) {
        logger.debugf("Kafka disabled, dropping event topic=%s key=%s", topic, key);
    }
}
