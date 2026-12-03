package hobist.backend.modules.onetimetoken.domain.enums;

import jakarta.persistence.EnumeratedValue;

public enum TokenType {
    PASSWORD_RESET("password_reset"),
    EMAIL_VERIFICATION("email_verification");

    @EnumeratedValue
    private final String dbValue;

    TokenType(String dbValue) {
        this.dbValue = dbValue;
    }
}
