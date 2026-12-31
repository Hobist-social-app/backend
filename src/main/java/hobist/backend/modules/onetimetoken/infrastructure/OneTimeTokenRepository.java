package hobist.backend.modules.onetimetoken.infrastructure;

import hobist.backend.modules.onetimetoken.domain.OneTimeToken;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface OneTimeTokenRepository extends JpaRepository<OneTimeToken, EntityId> {

    // Call inside a transaction and consume before committing to prevent concurrent reuse.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OneTimeToken> findByHashAndTokenType(String hash, TokenType tokenType);
}
