package co.onmind.hex.infrastructure.notification;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@QuarkusTest
class SmtpEmailAdapterTest {

    @Inject
    SmtpEmailAdapter adapter;

    @Test
    @DisplayName("send builds message with default from")
    void sendDefault() {
        Mailer mailer = mock(Mailer.class);
        SmtpEmailAdapter testAdapter = new SmtpEmailAdapter(mailer);
        testAdapter.defaultFrom = "hex4q@localhost";

        testAdapter.send("to@test.com", "subject", "body");

        ArgumentCaptor<Mail> captor = ArgumentCaptor.forClass(Mail.class);
        verify(mailer).send(captor.capture());
        Mail mail = captor.getValue();
        
        assertEquals("hex4q@localhost", mail.getFrom());
        assertTrue(mail.getTo().contains("to@test.com"));
        assertEquals("subject", mail.getSubject());
        assertEquals("body", mail.getText());
    }

    @Test
    @DisplayName("send honors custom from, cc and html")
    void sendCustom() {
        Mailer mailer = mock(Mailer.class);
        SmtpEmailAdapter testAdapter = new SmtpEmailAdapter(mailer);

        testAdapter.send("to@test.com", "subject", "text", "<h1>html</h1>", "custom@test.com", List.of("cc@test.com"));

        ArgumentCaptor<Mail> captor = ArgumentCaptor.forClass(Mail.class);
        verify(mailer).send(captor.capture());
        Mail mail = captor.getValue();
        
        assertEquals("custom@test.com", mail.getFrom());
        assertTrue(mail.getCc().contains("cc@test.com"));
        assertEquals("<h1>html</h1>", mail.getHtml());
    }
}
