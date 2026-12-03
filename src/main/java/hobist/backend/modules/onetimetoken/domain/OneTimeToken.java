package hobist.backend.modules.onetimetoken.domain;

import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.shared.domain.exceptions.InvalidArgumentException;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "one_time_token")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OneTimeToken {

    @EmbeddedId
    private EntityId id;

    @Embedded
    @AttributeOverride(name = "id", column = @Column(name = "user_id", nullable = false))
    private EntityId userId;

    @Column(name = "hash", nullable = false, length = 255)
    private String hash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "token_type", nullable = false, columnDefinition = "token_type")
    private TokenType tokenType;

    public OneTimeToken(EntityId userId, String hash, Instant expiresAt, TokenType tokenType) {

        this.userId = Objects.requireNonNull(userId, "User ID is required.");

        this.tokenType = Objects.requireNonNull(tokenType, "Token type is required.");

        if (hash == null || hash.isBlank() || hash.length() > 255) {
            throw new IllegalArgumentException("Token hash must contain between 1 and 255 characters.");
        }
        if (expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("Token expiration must be in the future.");
        }
        this.id = EntityId.generate();
        this.usedAt = null;
        this.hash = hash;
        this.expiresAt = expiresAt;
    }

    public void ensureUsable(EntityId expectedUserId, TokenType expectedType, Instant now) {
        Objects.requireNonNull(now, "Current time is required.");
        if (!userId.equals(expectedUserId) || tokenType != expectedType) {
            throw new InvalidArgumentException("Token does not match the user or purpose.");
        }
        if (usedAt != null) {
            throw new  InvalidArgumentException("Token has already been used.");
        }
        if (!expiresAt.isAfter(now)) {
            throw new   InvalidArgumentException("Token has expired.");
        }
    }

    public void consume(EntityId expectedUserId, TokenType expectedType) {
        Instant now = Instant.now();
        ensureUsable(expectedUserId, expectedType, now);
        this.usedAt = now;
    }
}
