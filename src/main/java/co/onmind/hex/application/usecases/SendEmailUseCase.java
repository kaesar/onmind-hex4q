package co.onmind.hex.application.usecases;

import co.onmind.hex.application.dto.in.SendEmailRequestDto;
import co.onmind.hex.application.ports.in.SendEmailTrait;
import co.onmind.hex.application.ports.out.EmailPort;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.util.List;

@ApplicationScoped
public class SendEmailUseCase implements SendEmailTrait {

    private static final Logger logger = Logger.getLogger(SendEmailUseCase.class);

    private final EmailPort emailPort;

    public SendEmailUseCase(EmailPort emailPort) {
        this.emailPort = emailPort;
    }

    @Override
    public void sendEmail(SendEmailRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("SendEmailRequestDto cannot be null");
        }
        logger.debugf("Dispatching email to=%s", request.to());
        emailPort.send(
            request.to(),
            request.subject(),
            request.body(),
            request.html(),
            request.from(),
            request.cc() != null ? request.cc() : List.of());
    }
}
