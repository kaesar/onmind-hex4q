package co.onmind.hex.infrastructure.notification;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.Socket;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@QuarkusTest
@TestProfile(SmtpEmailAdapterXinIT.XinProfile.class)
class SmtpEmailAdapterXinIT {

    public static class XinProfile implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of(
                "quarkus.mailer.mock", "false",
                "quarkus.mailer.host", "localhost",
                "quarkus.mailer.port", "1025",
                "app.notification.email.endpoint-enabled", "true"
            );
        }
    }

    private static boolean xinAvailable() {
        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress("localhost", 1025), 1000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Test
    @DisplayName("sends email through XIN when available")
    void sendsViaXin() {
        assumeTrue(xinAvailable(), "OnMind-XIN not available at localhost:1025");
        
        given()
            .contentType("application/json")
            .body("{\"to\":\"integration@test.com\", \"subject\":\"Integration\", \"body\":\"hello from hex4q IT\"}")
        .when()
            .post("/api/v1/notifications/email")
        .then()
            .statusCode(200);
    }
}
