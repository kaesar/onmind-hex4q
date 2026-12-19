package co.onmind.hex.application.dto;

import java.util.Base64;
import java.nio.charset.StandardCharsets;

public record AbcToken(String type, String token) {

    public static final String BEARER = "bearer";
    public static final String BASIC = "basic";
    public static final String NONE = "none";

    public AbcToken {
        if (type == null || type.isBlank()) type = NONE;
        if (token == null) token = "";
    }

    public static AbcToken none() {
        return new AbcToken(NONE, "");
    }

    public static AbcToken bearer(String jwt) {
        return new AbcToken(BEARER, jwt != null ? jwt : "");
    }

    public static AbcToken basic(String user, String pass) {
        String encoded = Base64.getEncoder()
            .encodeToString((user + ":" + pass).getBytes(StandardCharsets.UTF_8));
        return new AbcToken(BASIC, encoded);
    }

    public String toHeaderValue() {
        return switch (type) {
            case BEARER -> "Bearer " + token;
            case BASIC -> "Basic " + token;
            default -> "";
        };
    }
}
