package co.onmind.hex.infrastructure.notification;

import co.onmind.hex.application.ports.out.EmailPort;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.List;

@ApplicationScoped
public class SmtpEmailAdapter implements EmailPort {

    private static final Logger logger = Logger.getLogger(SmtpEmailAdapter.class);

    public Mailer mailer;

    @ConfigProperty(name = "quarkus.mailer.from", defaultValue = "hex4q@localhost")
    String defaultFrom;

    public SmtpEmailAdapter(Mailer mailer) {
        this.mailer = mailer;
    }

    @Override
    public void send(String to, String subject, String body) {
        send(to, subject, body, null, defaultFrom, List.of());
    }

    @Override
    public void send(String to, String subject, String body, String from, List<String> cc) {
        send(to, subject, body, null, from, cc);
    }

    @Override
    public void send(String to, String subject, String text, String html, String from, List<String> cc) {
        logger.debugf("Sending email to=%s cc=%s subject=%s", to, cc, subject);
        
        Mail mail = Mail.withText(to, subject, text)
                .setFrom(from != null && !from.isBlank() ? from : defaultFrom);
        
        if (html != null && !html.isBlank()) {
            mail.setHtml(html);
        }
        
        if (cc != null && !cc.isEmpty()) {
            mail.addCc(cc.toArray(String[]::new));
        }
        
        mailer.send(mail);
        logger.debugf("Email sent successfully to=%s", to);
    }
}
