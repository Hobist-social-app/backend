package hobist.backend.modules.onetimetoken.application.querys;

import hobist.backend.modules.onetimetoken.domain.enums.TokenType;
import hobist.backend.modules.onetimetoken.infrastructure.OneTimeTokenRepository;
import hobist.backend.modules.onetimetoken.infrastructure.TokenProvider;
import hobist.backend.shared.domain.exceptions.InvalidArgumentException;
import hobist.backend.shared.domain.valueobjects.EntityId;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@RequiredArgsConstructor
@Service
@Validated
public class OneTimeTokenFetchingService {

    private final OneTimeTokenRepository oneTimeTokenRepository;
    private final TokenProvider tokenProvider;

    @Transactional
    public boolean fetchToken(@NotBlank String rawToken,@NotNull TokenType expectedType) {// remove tokentype from this logic???

        var hash = tokenProvider.hashToken(rawToken);
        var tokens = oneTimeTokenRepository.findByHashAndTokenType(hash, expectedType);
        if (tokens.size() != 1) {
            return false;
        }

        var token = tokens.getFirst();
        try {
            token.consume(expectedUserId, expectedType);
        } catch (InvalidArgumentException exception) {
            return false;
        }

        return true;
    }
}
