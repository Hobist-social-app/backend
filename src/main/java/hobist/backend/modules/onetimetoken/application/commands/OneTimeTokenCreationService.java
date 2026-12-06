package hobist.backend.modules.onetimetoken.application.commands;

import hobist.backend.modules.onetimetoken.domain.OneTimeToken;
import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.onetimetoken.infrastructure.OneTimeTokenRepository;
import hobist.backend.modules.onetimetoken.infrastructure.TokenProvider;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@RequiredArgsConstructor
@Service
public class OneTimeTokenCreationService {

    private final OneTimeTokenRepository oneTimeTokenRepository;
    private final TokenProvider tokenProvider;

    @Transactional
    public String createToken(EntityId userId, Instant expiresAt, TokenType tokenType) {
        var rawToken = tokenProvider.generateToken();
        var hash = tokenProvider.hashToken(rawToken);
        var token = new OneTimeToken(userId, hash, expiresAt, tokenType);

        oneTimeTokenRepository.save(token);

        // TODO: event publisher for sending token over mail

        return rawToken;
    }
}
